package com.example.data

import java.io.IOException

/**
 * Explicit recoverable failure surfaced when one-time migration from legacy SharedPreferences
 * (`ranger_saga_offline_save_v1`) to [AtomicFileOfflineStorage] cannot complete safely.
 * Original legacy data is guaranteed untouched whenever this exception is thrown.
 */
class OfflineSaveMigrationException(
    message: String,
    cause: Throwable? = null,
) : IOException(message, cause)

/**
 * One-time, idempotent, non-destructive migrator from legacy `SharedPreferences`
 * (`ranger_saga_offline_save_v1`) into independent atomic file storage (`filesDir/ranger_saga_saves/`).
 *
 * Safety invariants (Phase 1F-2):
 * 1. Legacy SharedPreferences data is NEVER deleted, cleared, overwritten, or invalidated.
 * 2. Once `migration_state.json` records verified completion (`COMPLETED` or `NO_LEGACY_DATA`),
 *    [legacyStorageProvider] is never even invoked on subsequent startups.
 * 3. Every migrated save is verified by independently reopening [AtomicFileOfflineStorage],
 *    validating the envelope, SHA-256 checksum, generation, and authoritative slot selection,
 *    and deserializing + semantically validating the full player profile snapshot.
 * 4. Interrupted migrations (before slot commit OR after slot commit but before marker write)
 *    are safely resumed and completed on the next startup without downgrading newer target files.
 * 5. Corrupt or unsupported legacy saves fail closed and never trigger starter profile creation.
 */
internal class OfflineSaveLegacyMigrator<T : Any>(
    private val targetStorage: AtomicFileOfflineStorage,
    private val legacyStorageProvider: () -> KeyValueOfflineStorage,
    private val decodeSnapshot: (String) -> T,
    private val validateSnapshotSemantics: (T) -> Boolean,
    private val clockMs: () -> Long = { System.currentTimeMillis() },
) {
    sealed class Outcome {
        data object AlreadyMigrated : Outcome()
        data object NoLegacyData : Outcome()
        data class Migrated(
            val authoritativeSlot: OfflineSaveSlot,
            val authoritativeGeneration: Long,
            val legacyRetained: Boolean = true,
        ) : Outcome()

        data class CorruptedLegacy(
            val state: OfflineSaveRecoveryState.CorruptedAllSlots,
        ) : Outcome()

        data class UnsupportedLegacyVersion(
            val state: OfflineSaveRecoveryState.UnsupportedVersion,
        ) : Outcome()

        data class MissingMigratedFiles(
            val state: OfflineSaveRecoveryState.CorruptedAllSlots,
        ) : Outcome()
    }

    private sealed class InspectedSlot<out T : Any> {
        data object Empty : InspectedSlot<Nothing>()
        data class Valid<T : Any>(
            val slot: OfflineSaveSlot,
            val raw: String,
            val envelope: OfflineSaveEnvelope,
            val snapshot: T,
        ) : InspectedSlot<T>()

        data class UnsupportedVersion(
            val slot: OfflineSaveSlot,
            val foundVersion: Int,
        ) : InspectedSlot<Nothing>()

        data class Corrupt(
            val slot: OfflineSaveSlot,
            val raw: String,
            val reason: String,
        ) : InspectedSlot<Nothing>()
    }

    fun migrateIfNeeded(): Outcome {
        // 1. Fast path: once verified migration marker exists, never reopen legacy SharedPreferences.
        val existingMarker = targetStorage.readMigrationMarker()
        if (existingMarker != null) {
            when (existingMarker.status) {
                OfflineSaveMigrationMarker.STATUS_NO_LEGACY_DATA -> return Outcome.AlreadyMigrated
                OfflineSaveMigrationMarker.STATUS_COMPLETED -> {
                    if (existingMarker.authoritativeGeneration > 0L && !targetStorage.hasAnySlotFiles()) {
                        return Outcome.MissingMigratedFiles(
                            OfflineSaveRecoveryState.CorruptedAllSlots(
                                reason = "Migrated offline save files are missing from ${AtomicFileOfflineStorage.DIRECTORY_NAME}; refusing to create a starter profile.",
                                quarantinedKeys = emptySet(),
                            ),
                        )
                    }
                    return Outcome.AlreadyMigrated
                }
            }
        }

        // 2. Marker missing or incomplete -> read-only inspection of legacy SharedPreferences and target files.
        val legacy = try {
            legacyStorageProvider()
        } catch (e: Exception) {
            throw OfflineSaveMigrationException("Failed to open legacy offline save storage for migration: ${e.message}", e)
        }

        val legacyRawA = tryReadKey(legacy, OfflineSaveKeys.KEY_SLOT_A, "legacy slot A")
        val legacyRawB = tryReadKey(legacy, OfflineSaveKeys.KEY_SLOT_B, "legacy slot B")
        val legacyRawV1 = tryReadKey(legacy, OfflineSaveKeys.KEY_SAVE_JSON, "legacy v1 payload")
        val legacyActiveHint = OfflineSaveSlot.fromIdOrNull(
            runCatching { legacy.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT) }.getOrNull(),
        )
        val legacyLastGenHint = safeGenerationHint(
            runCatching { legacy.readKey(OfflineSaveKeys.KEY_LAST_GENERATION)?.toLongOrNull() }.getOrNull(),
        )

        val targetRawA = tryReadKey(targetStorage, OfflineSaveKeys.KEY_SLOT_A, "target slot A")
        val targetRawB = tryReadKey(targetStorage, OfflineSaveKeys.KEY_SLOT_B, "target slot B")
        val targetActiveHint = OfflineSaveSlot.fromIdOrNull(
            runCatching { targetStorage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT) }.getOrNull(),
        )
        val targetLastGenHint = safeGenerationHint(
            runCatching { targetStorage.readKey(OfflineSaveKeys.KEY_LAST_GENERATION)?.toLongOrNull() }.getOrNull(),
        )

        val hasAnyLegacySave = legacyRawA != null || legacyRawB != null || legacyRawV1 != null
        val hasAnyTargetSave = targetRawA != null || targetRawB != null

        // 3. Fresh install: no legacy saves and no target slot files.
        if (!hasAnyLegacySave && !hasAnyTargetSave) {
            copyLegacyQuarantineBestEffort(legacy)
            targetStorage.writeMigrationMarker(
                OfflineSaveMigrationMarker(
                    status = OfflineSaveMigrationMarker.STATUS_NO_LEGACY_DATA,
                    completedAtEpochMs = clockMs(),
                    legacyRetained = true,
                ),
            )
            return Outcome.NoLegacyData
        }

        // 4. Validate legacy and target slots read-only.
        val legA = inspectSlot(OfflineSaveSlot.A, legacyRawA)
        val legB = inspectSlot(OfflineSaveSlot.B, legacyRawB)
        val tgtA = inspectSlot(OfflineSaveSlot.A, targetRawA)
        val tgtB = inspectSlot(OfflineSaveSlot.B, targetRawB)

        // Check unsupported future versions in legacy or target first (fail closed, touch nothing).
        val unsupportedSlots = LinkedHashSet<OfflineSaveSlot>()
        var highestUnsupportedVersion = 0
        fun recordUnsupported(s: InspectedSlot<T>) {
            if (s is InspectedSlot.UnsupportedVersion) {
                unsupportedSlots.add(s.slot)
                if (s.foundVersion > highestUnsupportedVersion) highestUnsupportedVersion = s.foundVersion
            }
        }
        recordUnsupported(legA)
        recordUnsupported(legB)
        recordUnsupported(tgtA)
        recordUnsupported(tgtB)
        if (legacyRawV1 != null) {
            val v1Peek = OfflineSaveIntegrity.peekFormatVersion(legacyRawV1)
            if (v1Peek != null && v1Peek > OfflineSaveKeys.CURRENT_FORMAT_VERSION) {
                if (v1Peek > highestUnsupportedVersion) highestUnsupportedVersion = v1Peek
            }
        }
        if (highestUnsupportedVersion > OfflineSaveKeys.CURRENT_FORMAT_VERSION) {
            return Outcome.UnsupportedLegacyVersion(
                OfflineSaveRecoveryState.UnsupportedVersion(
                    foundVersion = highestUnsupportedVersion,
                    maxSupportedVersion = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
                    affectedSlots = unsupportedSlots,
                ),
            )
        }

        val validLegA = legA as? InspectedSlot.Valid
        val validLegB = legB as? InspectedSlot.Valid
        val validTgtA = tgtA as? InspectedSlot.Valid
        val validTgtB = tgtB as? InspectedSlot.Valid
        val validLegV1Snapshot = legacyRawV1?.let { parseLegacyV1SnapshotOrNull(it) }

        val hasAnyValidDualSlot = validLegA != null || validLegB != null || validTgtA != null || validTgtB != null

        // 5. If all existing legacy/target save data is corrupt, fail closed and preserve legacy untouched.
        if (!hasAnyValidDualSlot && validLegV1Snapshot == null) {
            val reasons = buildList {
                if (legA is InspectedSlot.Corrupt) add("Legacy Slot A: ${legA.reason}")
                if (legB is InspectedSlot.Corrupt) add("Legacy Slot B: ${legB.reason}")
                if (legacyRawV1 != null) add("Legacy v1 payload failed JSON or semantic validation")
                if (tgtA is InspectedSlot.Corrupt) add("Target Slot A: ${tgtA.reason}")
                if (tgtB is InspectedSlot.Corrupt) add("Target Slot B: ${tgtB.reason}")
            }
            val quarantined = archiveCorruptLegacyBestEffort(legacy, legA, legB, legacyRawV1)
            return Outcome.CorruptedLegacy(
                OfflineSaveRecoveryState.CorruptedAllSlots(
                    reason = reasons.joinToString("; ").ifBlank { "Legacy offline save data is corrupted." },
                    quarantinedKeys = quarantined,
                ),
            )
        }

        // 6. Non-destructively copy/reconcile slots into targetStorage using atomic file writes.
        // Never downgrade a newer valid slot already present in targetStorage (idempotent retry!).
        var expectedAuthSlot: OfflineSaveSlot
        var expectedAuthGen: Long
        var expectedAuthSha256: String

        if (hasAnyValidDualSlot) {
            // Reconcile Slot A
            reconcileSlotIntoTarget(OfflineSaveSlot.A, legA, tgtA)
            // Reconcile Slot B
            reconcileSlotIntoTarget(OfflineSaveSlot.B, legB, tgtB)

            // Determine expected authoritative valid slot across reconciled target state.
            val finalA = pickNewerValid(validLegA, validTgtA)
            val finalB = pickNewerValid(validLegB, validTgtB)
            val authWinner = selectAuthoritativeWinner(finalA, finalB, legacyActiveHint ?: targetActiveHint)
                ?: throw OfflineSaveMigrationException("No authoritative valid slot remained after reconciliation.")

            expectedAuthSlot = authWinner.slot
            expectedAuthGen = authWinner.envelope.generation
            expectedAuthSha256 = authWinner.envelope.payloadSha256

            // Preserve metadata hints safely (keep damaged-slot active hint if newer corrupt slot existed
            // so Phase 1D RecoveredFromBackup detection remains accurate; otherwise point to authWinner).
            val hasCorruptNewerSlot = (finalA != null && legB is InspectedSlot.Corrupt) ||
                (finalB != null && legA is InspectedSlot.Corrupt)
            val metaActiveSlot = if (hasCorruptNewerSlot && legacyActiveHint != null) {
                legacyActiveHint
            } else {
                authWinner.slot
            }
            val metaLastGen = maxOf(authWinner.envelope.generation, legacyLastGenHint, targetLastGenHint)
            val metaOk = targetStorage.writeBatchSync(
                mapOf(
                    OfflineSaveKeys.KEY_ACTIVE_SLOT to metaActiveSlot.id,
                    OfflineSaveKeys.KEY_LAST_GENERATION to metaLastGen.toString(),
                ),
            )
            if (!metaOk) {
                throw OfflineSaveMigrationException("Failed to atomically commit metadata.json during legacy migration.")
            }
        } else {
            // Valid v1 single-payload legacy save -> upgrade into Version 2 SHA-256 envelope in Slot A.
            val cleanV1Payload = OfflineSaveIntegrity.unwrapLegacyPayloadIfEnvelope(legacyRawV1!!)
            val sha256 = OfflineSaveIntegrity.sha256Hex(cleanV1Payload)
            val gen = maxOf(1L, legacyLastGenHint)
            val envelope = OfflineSaveEnvelope(
                formatVersion = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
                generation = gen,
                slot = OfflineSaveSlot.A.id,
                savedAtEpochMs = clockMs(),
                checksumAlgorithm = OfflineSaveKeys.CHECKSUM_ALGORITHM_SHA256,
                payloadSha256 = sha256,
                payloadJson = cleanV1Payload,
            )
            val encoded = OfflineSaveIntegrity.encodeEnvelope(envelope)
            if (!targetStorage.writeKeySync(OfflineSaveKeys.KEY_SLOT_A, encoded)) {
                throw OfflineSaveMigrationException("Failed to atomically write migrated v1 save to slot_a.json.")
            }
            val metaOk = targetStorage.writeBatchSync(
                mapOf(
                    OfflineSaveKeys.KEY_ACTIVE_SLOT to OfflineSaveSlot.A.id,
                    OfflineSaveKeys.KEY_LAST_GENERATION to gen.toString(),
                ),
            )
            if (!metaOk) {
                throw OfflineSaveMigrationException("Failed to atomically commit metadata.json for migrated v1 save.")
            }
            expectedAuthSlot = OfflineSaveSlot.A
            expectedAuthGen = gen
            expectedAuthSha256 = sha256
        }

        // Preserve any prior legacy quarantine records alongside the new storage.
        copyLegacyQuarantineBestEffort(legacy)

        // 7. Mandatory independent reopen & full verification (envelope, SHA-256, generation,
        //    authoritative slot selection, AND full player profile load).
        verifyIndependentlyReopenedTarget(
            expectedSlot = expectedAuthSlot,
            expectedGeneration = expectedAuthGen,
            expectedPayloadSha256 = expectedAuthSha256,
        )

        // 8. Atomically persist verified migration completion marker (with disk read-back).
        val marker = OfflineSaveMigrationMarker(
            status = OfflineSaveMigrationMarker.STATUS_COMPLETED,
            completedAtEpochMs = clockMs(),
            migratedFromPrefs = OfflineSaveKeys.PREFS_NAME,
            authoritativeSlot = expectedAuthSlot.id,
            authoritativeGeneration = expectedAuthGen,
            authoritativePayloadSha256 = expectedAuthSha256,
            legacyRetained = true,
        )
        if (!targetStorage.writeMigrationMarker(marker)) {
            throw OfflineSaveMigrationException(
                "Migrated save files were verified, but committing migration_state.json failed; legacy data retained untouched.",
            )
        }

        // Legacy SharedPreferences ("ranger_saga_offline_save_v1") is intentionally retained untouched.
        return Outcome.Migrated(
            authoritativeSlot = expectedAuthSlot,
            authoritativeGeneration = expectedAuthGen,
            legacyRetained = true,
        )
    }

    /**
     * Pure read-only inspection of legacy SharedPreferences without creating or modifying files.
     */
    fun peekLegacySnapshotReadOnly(): T? {
        val legacy = runCatching { legacyStorageProvider() }.getOrNull() ?: return null
        val legacyRawA = runCatching { legacy.readKey(OfflineSaveKeys.KEY_SLOT_A) }.getOrNull()
        val legacyRawB = runCatching { legacy.readKey(OfflineSaveKeys.KEY_SLOT_B) }.getOrNull()
        val legacyRawV1 = runCatching { legacy.readKey(OfflineSaveKeys.KEY_SAVE_JSON) }.getOrNull()
        val activeHint = OfflineSaveSlot.fromIdOrNull(
            runCatching { legacy.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT) }.getOrNull(),
        )
        val validA = inspectSlot(OfflineSaveSlot.A, legacyRawA) as? InspectedSlot.Valid
        val validB = inspectSlot(OfflineSaveSlot.B, legacyRawB) as? InspectedSlot.Valid
        val winner = selectAuthoritativeWinner(validA, validB, activeHint)
        if (winner != null) return winner.snapshot
        return legacyRawV1?.let { parseLegacyV1SnapshotOrNull(it) }
    }

    /**
     * Pure read-only inspection of the highest generation present in legacy SharedPreferences
     * so an import committed prior to first-time migration supersedes legacy generations cleanly.
     */
    fun peekLegacyGenerationFloor(): Long {
        val legacy = runCatching { legacyStorageProvider() }.getOrNull() ?: return 0L
        var maxGen = safeGenerationHint(
            runCatching { legacy.readKey(OfflineSaveKeys.KEY_LAST_GENERATION)?.toLongOrNull() }.getOrNull(),
        )
        listOf(OfflineSaveKeys.KEY_SLOT_A, OfflineSaveKeys.KEY_SLOT_B).forEach { key ->
            val raw = runCatching { legacy.readKey(key) }.getOrNull()
            val gen = safeGenerationHint(raw?.let { OfflineSaveIntegrity.peekGeneration(it) })
            if (gen > maxGen) maxGen = gen
        }
        return maxGen
    }

    /**
     * Records verified completion in `migration_state.json` after an imported save has been
     * read-back verified, preventing an older legacy SharedPreferences save from overwriting it
     * on the next cold start.
     */
    fun markMigrationCompletedFromImport(
        authoritativeSlot: OfflineSaveSlot,
        authoritativeGeneration: Long,
        authoritativePayloadSha256: String?,
    ) {
        val existing = targetStorage.readMigrationMarker()
        if (existing?.status == OfflineSaveMigrationMarker.STATUS_COMPLETED) return
        targetStorage.writeMigrationMarker(
            OfflineSaveMigrationMarker(
                status = OfflineSaveMigrationMarker.STATUS_COMPLETED,
                completedAtEpochMs = clockMs(),
                migratedFromPrefs = OfflineSaveKeys.PREFS_NAME,
                authoritativeSlot = authoritativeSlot.id,
                authoritativeGeneration = authoritativeGeneration,
                authoritativePayloadSha256 = authoritativePayloadSha256,
                legacyRetained = true,
            ),
        )
    }

    private fun reconcileSlotIntoTarget(
        slot: OfflineSaveSlot,
        leg: InspectedSlot<T>,
        tgt: InspectedSlot<T>,
    ) {
        when (leg) {
            is InspectedSlot.Valid -> {
                val shouldWrite = when (tgt) {
                    is InspectedSlot.Valid -> leg.envelope.generation > tgt.envelope.generation
                    else -> true
                }
                if (shouldWrite) {
                    val ok = targetStorage.writeKeySync(slot.storageKey, leg.raw)
                    if (!ok) {
                        throw OfflineSaveMigrationException(
                            "Failed to atomically write migrated slot ${slot.id} (gen ${leg.envelope.generation}).",
                        )
                    }
                }
            }
            is InspectedSlot.Corrupt -> {
                // Preserve damaged slot only when target slot is empty so backup recovery state matches legacy.
                if (tgt is InspectedSlot.Empty) {
                    val ok = targetStorage.writeKeySync(slot.storageKey, leg.raw)
                    if (!ok) {
                        throw OfflineSaveMigrationException(
                            "Failed to copy damaged slot ${slot.id} for quarantine preservation during migration.",
                        )
                    }
                }
            }
            else -> Unit
        }
    }

    private fun verifyIndependentlyReopenedTarget(
        expectedSlot: OfflineSaveSlot,
        expectedGeneration: Long,
        expectedPayloadSha256: String,
    ) {
        val reopened = try {
            targetStorage.reopen()
        } catch (e: Exception) {
            throw OfflineSaveMigrationException("Failed to independently reopen atomic file storage: ${e.message}", e)
        }

        val reopenedA = tryReadKey(reopened, OfflineSaveKeys.KEY_SLOT_A, "reopened slot A")
        val reopenedB = tryReadKey(reopened, OfflineSaveKeys.KEY_SLOT_B, "reopened slot B")
        val reopenedActiveHint = OfflineSaveSlot.fromIdOrNull(
            runCatching { reopened.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT) }.getOrNull(),
        )

        val validA = inspectSlot(OfflineSaveSlot.A, reopenedA) as? InspectedSlot.Valid
        val validB = inspectSlot(OfflineSaveSlot.B, reopenedB) as? InspectedSlot.Valid
        val reopenedWinner = selectAuthoritativeWinner(validA, validB, reopenedActiveHint)
            ?: throw OfflineSaveMigrationException(
                "Independent reopen verification failed: no valid checksummed save found in ${targetStorage.saveDir.name}.",
            )

        if (reopenedWinner.slot != expectedSlot) {
            throw OfflineSaveMigrationException(
                "Independent reopen authoritative slot mismatch: expected ${expectedSlot.id}, found ${reopenedWinner.slot.id}.",
            )
        }
        if (reopenedWinner.envelope.generation != expectedGeneration) {
            throw OfflineSaveMigrationException(
                "Independent reopen generation mismatch: expected $expectedGeneration, found ${reopenedWinner.envelope.generation}.",
            )
        }
        if (!reopenedWinner.envelope.payloadSha256.equals(expectedPayloadSha256, ignoreCase = true)) {
            throw OfflineSaveMigrationException(
                "Independent reopen SHA-256 mismatch on slot ${expectedSlot.id}.",
            )
        }
        if (!validateSnapshotSemantics(reopenedWinner.snapshot)) {
            throw OfflineSaveMigrationException(
                "Independent reopen profile failed semantic validation on slot ${expectedSlot.id}.",
            )
        }
    }

    private fun copyLegacyQuarantineBestEffort(legacy: KeyValueOfflineStorage) {
        val quarantineKeys = listOf(
            OfflineSaveKeys.KEY_QUARANTINE_SLOT_A,
            OfflineSaveKeys.KEY_QUARANTINE_SLOT_B,
            OfflineSaveKeys.KEY_QUARANTINE_LEGACY,
            OfflineSaveKeys.KEY_QUARANTINE_META,
            OfflineSaveKeys.KEY_QUARANTINE_HISTORY,
        )
        for (key in quarantineKeys) {
            val raw = runCatching { legacy.readKey(key) }.getOrNull() ?: continue
            val existing = runCatching { targetStorage.readKey(key) }.getOrNull()
            if (existing == null) {
                runCatching { targetStorage.writeKeySync(key, raw) }
            }
        }
    }

    private fun archiveCorruptLegacyBestEffort(
        legacy: KeyValueOfflineStorage,
        legA: InspectedSlot<T>,
        legB: InspectedSlot<T>,
        legacyRawV1: String?,
    ): Set<String> {
        copyLegacyQuarantineBestEffort(legacy)
        val keys = LinkedHashSet<String>()
        if (legA is InspectedSlot.Corrupt) {
            if (runCatching { targetStorage.writeKeySync(OfflineSaveKeys.KEY_QUARANTINE_SLOT_A, legA.raw) }.getOrDefault(false)) {
                keys.add(OfflineSaveKeys.KEY_QUARANTINE_SLOT_A)
            }
        }
        if (legB is InspectedSlot.Corrupt) {
            if (runCatching { targetStorage.writeKeySync(OfflineSaveKeys.KEY_QUARANTINE_SLOT_B, legB.raw) }.getOrDefault(false)) {
                keys.add(OfflineSaveKeys.KEY_QUARANTINE_SLOT_B)
            }
        }
        if (legacyRawV1 != null) {
            if (runCatching { targetStorage.writeKeySync(OfflineSaveKeys.KEY_QUARANTINE_LEGACY, legacyRawV1) }.getOrDefault(false)) {
                keys.add(OfflineSaveKeys.KEY_QUARANTINE_LEGACY)
            }
        }
        return keys
    }

    private fun pickNewerValid(
        a: InspectedSlot.Valid<T>?,
        b: InspectedSlot.Valid<T>?,
    ): InspectedSlot.Valid<T>? = when {
        a != null && b != null -> if (b.envelope.generation >= a.envelope.generation) b else a
        a != null -> a
        else -> b
    }

    private fun selectAuthoritativeWinner(
        validA: InspectedSlot.Valid<T>?,
        validB: InspectedSlot.Valid<T>?,
        activeHint: OfflineSaveSlot?,
    ): InspectedSlot.Valid<T>? = when {
        validA != null && validB != null -> when {
            validB.envelope.generation > validA.envelope.generation -> validB
            validA.envelope.generation > validB.envelope.generation -> validA
            activeHint == OfflineSaveSlot.B -> validB
            else -> validA
        }
        validA != null -> validA
        validB != null -> validB
        else -> null
    }

    private fun inspectSlot(slot: OfflineSaveSlot, raw: String?): InspectedSlot<T> {
        if (raw == null) return InspectedSlot.Empty
        if (raw.isBlank()) return InspectedSlot.Corrupt(slot, raw, "Slot payload is blank")

        val peekedVersion = OfflineSaveIntegrity.peekFormatVersion(raw)
        if (peekedVersion != null && peekedVersion > OfflineSaveKeys.CURRENT_FORMAT_VERSION) {
            return InspectedSlot.UnsupportedVersion(slot, peekedVersion)
        }

        val envelope = OfflineSaveIntegrity.decodeEnvelopeOrNull(raw)
            ?: return InspectedSlot.Corrupt(slot, raw, "Envelope JSON failed deserialization")

        if (envelope.formatVersion > OfflineSaveKeys.CURRENT_FORMAT_VERSION) {
            return InspectedSlot.UnsupportedVersion(slot, envelope.formatVersion)
        }
        if (envelope.formatVersion != OfflineSaveKeys.CURRENT_FORMAT_VERSION) {
            return InspectedSlot.Corrupt(slot, raw, "Invalid envelope formatVersion=${envelope.formatVersion}")
        }
        if (envelope.generation < 1L) {
            return InspectedSlot.Corrupt(slot, raw, "Invalid non-positive generation=${envelope.generation}")
        }
        if (envelope.slot != slot.id) {
            return InspectedSlot.Corrupt(slot, raw, "Slot mismatch: expected ${slot.id}, found ${envelope.slot}")
        }
        if (envelope.checksumAlgorithm != OfflineSaveKeys.CHECKSUM_ALGORITHM_SHA256) {
            return InspectedSlot.Corrupt(slot, raw, "Unsupported checksum algorithm: ${envelope.checksumAlgorithm}")
        }
        val actualSha = OfflineSaveIntegrity.sha256Hex(envelope.payloadJson)
        if (!actualSha.equals(envelope.payloadSha256, ignoreCase = true)) {
            return InspectedSlot.Corrupt(slot, raw, "SHA-256 checksum mismatch")
        }
        if (!OfflineSaveIntegrity.isStructurallyValidSnapshotObject(envelope.payloadJson)) {
            return InspectedSlot.Corrupt(slot, raw, "Snapshot missing required root fields")
        }
        val snapshot = runCatching { decodeSnapshot(envelope.payloadJson) }.getOrNull()
            ?: return InspectedSlot.Corrupt(slot, raw, "Snapshot payload failed deserialization")
        if (!validateSnapshotSemantics(snapshot)) {
            return InspectedSlot.Corrupt(slot, raw, "Snapshot failed semantic validation")
        }
        return InspectedSlot.Valid(slot = slot, raw = raw, envelope = envelope, snapshot = snapshot)
    }

    private fun parseLegacyV1SnapshotOrNull(rawLegacy: String): T? {
        if (rawLegacy.isBlank()) return null
        val unwrapped = OfflineSaveIntegrity.unwrapLegacyPayloadIfEnvelope(rawLegacy)
        if (!OfflineSaveIntegrity.isStructurallyValidSnapshotObject(unwrapped)) return null
        val snapshot = runCatching { decodeSnapshot(unwrapped) }.getOrNull() ?: return null
        return snapshot.takeIf { validateSnapshotSemantics(it) }
    }

    private fun tryReadKey(storage: KeyValueOfflineStorage, key: String, label: String): String? {
        return try {
            storage.readKey(key)
        } catch (e: Exception) {
            throw OfflineSaveMigrationException("Failed reading $label during legacy migration: ${e.message}", e)
        }
    }

    private fun safeGenerationHint(rawGen: Long?): Long {
        if (rawGen == null || rawGen <= 0L) return 0L
        return rawGen.coerceAtMost(Long.MAX_VALUE - 1_000L)
    }
}
