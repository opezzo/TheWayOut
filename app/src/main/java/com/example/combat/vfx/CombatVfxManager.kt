package com.example.combat.vfx

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.model.ComboVfxStyle
import com.example.model.EnemyFaction
import com.example.model.EnemyVisualTier
import com.example.model.GridPowerVfxStyle
import com.example.model.StatusEffectType
import com.example.ui.hd2d.Hd2dWeaponStyle
import com.example.ui.hd2d.RangerEnergyMotif
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.roundToInt

/**
 * Runtime diagnostics for verifying Android performance budgets, fallback safety, and lifecycle cleanup.
 */
data class VfxRuntimeMetrics(
    val activeCount: Int = 0,
    val peakConcurrentCount: Int = 0,
    val totalTriggered: Long = 0L,
    val totalCompleted: Long = 0L,
    val totalFallbacksUsed: Long = 0L,
    val totalEvictedLowPriority: Long = 0L,
    val lastTriggeredEffectId: String? = null,
)

/**
 * Centralized Combat VFX Manager (Art Bible Section 4 & Section 11).
 *
 * Strictly presentation-only:
 * - Reacts to authoritative combat events ([CombatVfxEvent]) without modifying HP, EP, stats,
 *   cooldowns, turn order, status durations, or progression.
 * - Enforces Android performance budgets (max concurrent effects, priority eviction, particle scaling).
 * - Guarantees automatic termination & cleanup so zero particles or overlays leak across turns or battles.
 */
class CombatVfxManager(
    initialQuality: VfxQualityPreset = VfxQualityPreset.HIGH,
) {
    private val nextInstanceId = AtomicLong(1L)
    private val instances = mutableListOf<ActiveVfxInstance>()

    var qualityPreset: VfxQualityPreset = initialQuality
        private set

    private var peakConcurrent: Int = 0
    private var totalTriggered: Long = 0L
    private var totalCompleted: Long = 0L
    private var totalFallbacksUsed: Long = 0L
    private var totalEvictedLowPriority: Long = 0L
    private var lastTriggeredEffectId: String? = null

    fun setQualityPreset(preset: VfxQualityPreset) {
        qualityPreset = preset
        enforceConcurrencyBudget()
    }

    fun activeInstances(): List<ActiveVfxInstance> = instances.toList()

    fun activeInstancesForLayer(layer: VfxRenderLayer): List<ActiveVfxInstance> =
        instances.filter { layer in it.spec.activeLayers }

    fun metrics(): VfxRuntimeMetrics = VfxRuntimeMetrics(
        activeCount = instances.size,
        peakConcurrentCount = peakConcurrent,
        totalTriggered = totalTriggered,
        totalCompleted = totalCompleted,
        totalFallbacksUsed = totalFallbacksUsed,
        totalEvictedLowPriority = totalEvictedLowPriority,
        lastTriggeredEffectId = lastTriggeredEffectId,
    )

    /**
     * Dispatches a combat presentation event, resolving 3-layer visual identity, triggering the
     * primary effect, and spawning bounded secondary layers (e.g., critical impact burst or
     * localized battlefield residue) within the active [VfxQualityPreset] budget.
     */
    fun dispatch(event: CombatVfxEvent): List<ActiveVfxInstance> {
        val identity = CombatVfxRegistry.resolveIdentityContext(event)
        val (spec, usedFallback) = CombatVfxRegistry.resolveSpecForEvent(event, identity)

        val spawned = mutableListOf<ActiveVfxInstance>()
        val scaleBoost = when {
            event.isMegazord -> 1.24f
            event.isZord -> 1.14f
            event.isCrit -> 1.12f
            else -> 1.0f
        }

        val resolvedOriginAnchors = when {
            event.originAnchors.isNotEmpty() -> event.originAnchors
            event.originAnchor != null -> listOf(event.originAnchor)
            else -> emptyList()
        }

        val primary = createAndEnqueue(
            spec = spec,
            identity = identity,
            eventType = event.eventType,
            attackerId = event.attackerId,
            targetIds = event.targetIds,
            scaleMultiplier = spec.scale * scaleBoost,
            isCrit = event.isCrit,
            hitCount = event.hitCount,
            isTeamScope = event.isTeamScope || event.targetIds.size > 1,
            usedFallback = usedFallback,
            syncedExternalEventId = event.eventId,
            participatingUnitIds = event.participatingUnitIds,
            originAnchors = resolvedOriginAnchors,
        )
        if (primary != null) spawned.add(primary)

        // Weapon Summon Flash (VFX 08) reserved for signature or Ultimate abilities (single-effect default for ordinary attacks)
        val isSignatureOrHeavy = event.eventType == CombatVfxEventType.WEAPON_ABILITY_ACTIVATED &&
            (spec.category == VfxCategory.VFX_09_ULTIMATE_ATTACKS || spec.category == VfxCategory.VFX_04_WEAPON_EFFECTS)
        if (isSignatureOrHeavy &&
            !event.isZord &&
            !event.isMegazord &&
            spec.pattern != VfxRenderPattern.WEAPON_SUMMON_FLASH &&
            instances.size < qualityPreset.maxConcurrentEffects
        ) {
            val (summonSpec, summonFallback) = CombatVfxRegistry.resolveOrFallback("vfx_summon_weapon_flash")
            createAndEnqueue(
                spec = summonSpec,
                identity = identity,
                eventType = CombatVfxEventType.WEAPON_ABILITY_ACTIVATED,
                attackerId = event.attackerId,
                targetIds = event.targetIds,
                scaleMultiplier = summonSpec.scale * scaleBoost,
                isCrit = false,
                hitCount = 1,
                isTeamScope = false,
                usedFallback = summonFallback,
                syncedExternalEventId = event.eventId,
            )?.let { spawned.add(it) }
        }

        // Optional crisp critical-hit secondary flare reserved for Ultimates or heavy crits
        val isHeavyCrit = event.isCrit && spec.category == VfxCategory.VFX_09_ULTIMATE_ATTACKS
        if (isHeavyCrit && event.targetIds.isNotEmpty() && instances.size < qualityPreset.maxConcurrentEffects) {
            val (critSpec, critFallback) = CombatVfxRegistry.resolveOrFallback("vfx_core_crit_impact")
            createAndEnqueue(
                spec = critSpec,
                identity = identity,
                eventType = CombatVfxEventType.CRITICAL_HIT,
                attackerId = event.attackerId,
                targetIds = event.targetIds,
                scaleMultiplier = 1.15f,
                isCrit = true,
                hitCount = event.hitCount,
                isTeamScope = false,
                usedFallback = critFallback,
                syncedExternalEventId = event.eventId,
            )?.let { spawned.add(it) }
        }

        // Controlled battlefield environmental residue (VFX 13) reserved for Zord, Megazord, or Ultimates
        val shouldSpawnResidue = qualityPreset.enableBattlefieldResidue &&
            event.targetIds.isNotEmpty() &&
            (event.isZord || event.isMegazord || spec.category == VfxCategory.VFX_09_ULTIMATE_ATTACKS || spec.category == VfxCategory.VFX_12_MEGAZORD_COMBAT)
        if (shouldSpawnResidue && spec.category != VfxCategory.VFX_13_BATTLEFIELD_EFFECTS && instances.size < qualityPreset.maxConcurrentEffects) {
            val residueId = if (event.isZord || event.isMegazord || spec.particleConfig.includeDustGroundPuff) {
                "vfx_env_ground_fracture"
            } else {
                "vfx_env_aftermath_smoke"
            }
            val (residueSpec, residueFallback) = CombatVfxRegistry.resolveOrFallback(residueId)
            createAndEnqueue(
                spec = residueSpec,
                identity = identity,
                eventType = event.eventType,
                attackerId = event.attackerId,
                targetIds = event.targetIds.take(3),
                scaleMultiplier = if (event.isMegazord) 1.30f else if (event.isZord) 1.16f else 0.95f,
                isCrit = false,
                hitCount = 1,
                isTeamScope = false,
                usedFallback = residueFallback,
                syncedExternalEventId = null,
            )?.let { spawned.add(it) }
        }

        return spawned
    }

    /**
     * Direct trigger by registry effect ID (supports custom registered effects and safe fallback).
     */
    fun triggerById(
        effectId: String,
        attackerId: String,
        targetIds: List<String>,
        primaryColor: Color? = null,
        secondaryColor: Color? = null,
        eventType: CombatVfxEventType = CombatVfxEventType.ATTACK_CONNECTED,
        isCrit: Boolean = false,
        statusEffect: StatusEffectType? = null,
        hitCount: Int = 1,
        weaponStyle: Hd2dWeaponStyle? = null,
        comboStyle: ComboVfxStyle? = null,
        energyMotif: RangerEnergyMotif? = null,
        gridPowerStyle: GridPowerVfxStyle? = null,
        participatingUnitIds: List<String> = emptyList(),
        originAnchors: List<Offset> = emptyList(),
        equippedAlternateWeaponId: String? = null,
        isZord: Boolean? = null,
        isMegazord: Boolean? = null,
        zordOrMegazordId: String? = null,
        enemyFaction: EnemyFaction? = null,
        enemyTier: EnemyVisualTier? = null,
        suitFormId: String? = null,
        vfxKind: com.example.combat.VfxKind? = null,
    ): ActiveVfxInstance? {
        val (spec, usedFallback) = CombatVfxRegistry.resolveOrFallback(effectId)
        val inferredMegazord = isMegazord ?: (spec.category == VfxCategory.VFX_12_MEGAZORD_COMBAT)
        val inferredZord = isZord ?: (inferredMegazord || spec.category == VfxCategory.VFX_11_ZORD_COMBAT || spec.pattern == VfxRenderPattern.ZORD_SUMMON_BEACON)
        val inferredZordId = zordOrMegazordId ?: spec.zordOrMegazordId ?: if (inferredZord || inferredMegazord) attackerId else null
        val inferredFaction = enemyFaction ?: spec.enemyFaction
        val syntheticEvent = CombatVfxEvent(
            eventId = nextInstanceId.get(),
            eventType = eventType,
            attackerId = attackerId,
            targetIds = targetIds,
            primaryColor = primaryColor ?: spec.defaultPrimaryColor,
            secondaryColor = secondaryColor ?: spec.defaultSecondaryColor,
            vfxKind = vfxKind,
            explicitEffectId = spec.id,
            statusEffect = statusEffect,
            weaponStyle = weaponStyle,
            comboStyle = comboStyle,
            energyMotif = energyMotif,
            gridPowerStyle = gridPowerStyle,
            enemyFaction = inferredFaction,
            enemyTier = enemyTier,
            isCrit = isCrit,
            hitCount = hitCount,
            isZord = inferredZord,
            isMegazord = inferredMegazord,
            zordOrMegazordId = inferredZordId,
            participatingUnitIds = participatingUnitIds,
            originAnchors = originAnchors,
            equippedAlternateWeaponId = equippedAlternateWeaponId,
            preferResolvedWeaponPalette = (primaryColor == null && secondaryColor == null && !equippedAlternateWeaponId.isNullOrBlank()),
            suitFormId = suitFormId,
        )
        val baseIdentity = CombatVfxRegistry.resolveIdentityContext(syntheticEvent)
        val identity = baseIdentity.copy(
            element = if (spec.element != VfxElementType.NONE) spec.element else baseIdentity.element,
            weaponFamily = spec.weaponFamily ?: baseIdentity.weaponFamily,
            enemyFaction = inferredFaction ?: baseIdentity.enemyFaction,
            enemyTier = enemyTier ?: baseIdentity.enemyTier,
            isZord = inferredZord || baseIdentity.isZord,
            isMegazord = inferredMegazord || baseIdentity.isMegazord,
            zordOrMegazordId = inferredZordId ?: baseIdentity.zordOrMegazordId,
            suitFormId = suitFormId ?: baseIdentity.suitFormId,
            vfxKind = vfxKind ?: baseIdentity.vfxKind,
        )
        return createAndEnqueue(
            spec = spec,
            identity = identity,
            eventType = eventType,
            attackerId = attackerId,
            targetIds = targetIds,
            scaleMultiplier = spec.scale,
            isCrit = isCrit,
            hitCount = hitCount,
            isTeamScope = targetIds.size > 1,
            usedFallback = usedFallback,
            syncedExternalEventId = null,
            participatingUnitIds = participatingUnitIds,
            originAnchors = originAnchors,
        )
    }

    /**
     * Advances all active VFX timelines by [deltaMs] and automatically terminates & removes finished instances.
     */
    fun advanceTime(deltaMs: Long) {
        if (deltaMs <= 0L || instances.isEmpty()) return
        val iterator = instances.listIterator()
        while (iterator.hasNext()) {
            val current = iterator.next()
            val updated = current.copy(elapsedMs = current.elapsedMs + deltaMs)
            if (updated.isComplete) {
                iterator.remove()
                totalCompleted++
            } else {
                iterator.set(updated)
            }
        }
    }

    /**
     * Keeps effects linked to an external Compose [CombatVfxState] timeline locked to [normalizedProgress].
     */
    fun syncExternalProgress(externalEventId: Long, normalizedProgress: Float) {
        val clamped = normalizedProgress.coerceIn(0f, 1f)
        val iterator = instances.listIterator()
        while (iterator.hasNext()) {
            val current = iterator.next()
            if (current.syncedExternalEventId == externalEventId) {
                val targetElapsed = (clamped * current.durationMs).toLong()
                val updated = current.copy(elapsedMs = targetElapsed)
                if (clamped >= 0.995f) {
                    iterator.remove()
                    totalCompleted++
                } else {
                    iterator.set(updated)
                }
            }
        }
    }

    fun terminate(instanceId: Long): Boolean {
        val removed = instances.removeAll { it.instanceId == instanceId }
        if (removed) totalCompleted++
        return removed
    }

    fun clearAll() {
        totalCompleted += instances.size
        instances.clear()
    }

    /**
     * Scales a spec's particle count cleanly according to the current Android [VfxQualityPreset].
     */
    fun effectiveParticleCount(spec: VfxEffectSpec): Int {
        val scaled = (spec.particleConfig.count * qualityPreset.particleBudgetScale).roundToInt()
        return scaled.coerceIn(2, 32)
    }

    private fun createAndEnqueue(
        spec: VfxEffectSpec,
        identity: VfxIdentityContext,
        eventType: CombatVfxEventType,
        attackerId: String,
        targetIds: List<String>,
        scaleMultiplier: Float,
        isCrit: Boolean,
        hitCount: Int,
        isTeamScope: Boolean,
        usedFallback: Boolean,
        syncedExternalEventId: Long?,
        participatingUnitIds: List<String> = emptyList(),
        originAnchors: List<Offset> = emptyList(),
    ): ActiveVfxInstance? {
        if (instances.size >= qualityPreset.maxConcurrentEffects) {
            val evicted = evictLowestPriorityIfPossible(incomingPriority = spec.performancePriority)
            if (!evicted) return null
        }

        val instance = ActiveVfxInstance(
            instanceId = nextInstanceId.getAndIncrement(),
            spec = spec,
            identity = identity,
            eventType = eventType,
            attackerId = attackerId,
            targetIds = targetIds,
            elapsedMs = 0L,
            durationMs = spec.timing.totalDurationMs.coerceAtLeast(160L),
            scaleMultiplier = scaleMultiplier.coerceIn(0.6f, 2.0f),
            isCrit = isCrit,
            hitCount = hitCount.coerceAtLeast(1),
            isTeamScope = isTeamScope,
            usedFallback = usedFallback,
            syncedExternalEventId = syncedExternalEventId,
            participatingUnitIds = participatingUnitIds,
            originAnchors = originAnchors,
        )
        instances.add(instance)
        totalTriggered++
        if (usedFallback) totalFallbacksUsed++
        lastTriggeredEffectId = spec.id
        if (instances.size > peakConcurrent) {
            peakConcurrent = instances.size
        }
        return instance
    }

    private fun evictLowestPriorityIfPossible(incomingPriority: VfxPerformancePriority): Boolean {
        val candidate = instances
            .filter { it.spec.performancePriority.weight <= incomingPriority.weight }
            .minWithOrNull(compareBy<ActiveVfxInstance> { it.spec.performancePriority.weight }.thenByDescending { it.progress })
            ?: return false
        instances.remove(candidate)
        totalEvictedLowPriority++
        totalCompleted++
        return true
    }

    private fun enforceConcurrencyBudget() {
        while (instances.size > qualityPreset.maxConcurrentEffects) {
            val lowest = instances.minWithOrNull(
                compareBy<ActiveVfxInstance> { it.spec.performancePriority.weight }.thenByDescending { it.progress },
            ) ?: break
            instances.remove(lowest)
            totalEvictedLowPriority++
            totalCompleted++
        }
    }
}
