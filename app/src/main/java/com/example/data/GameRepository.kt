package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ActiveExpeditionDeployment
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.CampaignCatalog
import com.example.model.CarrierZordCatalog
import com.example.model.Clan
import com.example.model.ClanMessage
import com.example.model.ColorCrystalTrialCatalog
import com.example.model.DailyMissionCatalog
import com.example.model.DailyMissionCategory
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.ExpeditionCatalog
import com.example.model.ExpeditionCompletionReport
import com.example.model.ExpeditionDifficulty
import com.example.model.ExpeditionEngine
import com.example.model.ExpeditionGrade
import com.example.model.PerformanceRatingConfig
import com.example.model.ExpeditionPassCatalog
import com.example.model.ExpeditionShopCatalog
import com.example.model.AuricConquerorRules
import com.example.model.GameCatalog
import com.example.model.GemColor
import com.example.model.GemTier
import com.example.model.LeaderboardEntry
import com.example.model.LeaderboardValidator
import com.example.model.LootPodEligibilityPolicy
import com.example.model.MaterialFarmingCatalog
import com.example.model.MoveProgressionCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.ProfileCatalog
import com.example.model.PvpLog
import com.example.model.PvpProfile
import com.example.model.PyramidasAcquisitionPolicy
import com.example.model.PyramidasDropSource
import com.example.model.RangerMasteryCatalog
import com.example.model.RangerSeason
import com.example.model.RangerStarAndPrestigeCatalog
import com.example.model.SavedCarrierConfiguration
import com.example.model.SavedFormationManager
import com.example.model.SavedFormationSlot
import com.example.model.SeasonPassTrackId
import com.example.model.SeasonalPodCatalog
import com.example.model.SecureRewardClaimEngine
import com.example.model.SignatureWeaponCatalog
import com.example.model.SpecialCampaignCatalog
import com.example.model.SpecialOpsCatalog
import com.example.model.SpecialOpsDifficulty
import com.example.model.SpecialOpsShopItemKind
import com.example.model.SpecialOpsWeaponCatalog
import com.example.model.StoryDifficulty
import com.example.model.StoryDifficultyEngine
import com.example.model.TacticalGridEngine
import com.example.model.TowerFloorRewards
import com.example.model.WeaponOverhaulCatalog
import com.example.model.CodexEnemyRecord
import com.example.model.CodexRewardSection
import com.example.model.CombatCodexEngine
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordComponentCatalog
import com.example.model.ZordDeploymentPolicy
import com.example.model.ZordMasteryCatalog
import com.example.model.ZordMaterialCatalog
import com.example.model.ZordMaterialId
import com.example.model.ZordStarAndPrestigeCatalog
import com.example.model.ZordTransformationCatalog
import com.example.model.ZordUpgradeKind
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.max
import kotlin.math.min

class GameRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) : GameDataRepository {
    override val isOfflineMode: Boolean = false

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun sanitizeCallsign(raw: String?): String {
        val cleaned = raw.orEmpty().trim().replace(Regex("[^a-zA-Z0-9_\\- ]"), "")
        return when {
            cleaned.length < 2 -> "RangerHero"
            cleaned.length > 24 -> cleaned.take(24)
            else -> cleaned
        }
    }

    private fun buildDailyProgressUpdate(
        profile: PlayerProfile,
        increments: Map<DailyMissionCategory, Long>,
        todayKey: String = DailyMissionCatalog.currentUtcDateKey(),
    ): Map<String, Any> {
        val baseProgress = if (profile.dailyResetKey == todayKey) {
            profile.dailyProgress.toMutableMap()
        } else {
            mutableMapOf()
        }
        increments.forEach { (category, delta) ->
            if (delta > 0L) {
                baseProgress[category.progressKey] = (baseProgress[category.progressKey] ?: 0L) + delta
                if (category == DailyMissionCategory.CAMPAIGN_WIN) {
                    baseProgress["battles_won"] = (baseProgress["battles_won"] ?: 0L) + delta
                }
            }
        }
        val updates = mutableMapOf<String, Any>(
            "dailyResetKey" to todayKey,
            "dailyProgress" to baseProgress,
        )
        if (profile.dailyResetKey != todayKey) {
            updates["claimedDailyMissionIds"] = emptyList<String>()
            updates["dailyCrystalTrialRuns"] = emptyMap<String, Long>()
        }
        return updates
    }

    private fun buildActivePassXpUpdates(profile: PlayerProfile, delta: Int): Map<String, Any> {
        val active = BattlePassCatalog.activeTrack(profile)
        val nextMap = profile.passXpByTrack.toMutableMap()
        if (!nextMap.containsKey(SeasonPassTrackId.GENERAL.id)) {
            nextMap[SeasonPassTrackId.GENERAL.id] = profile.passXp.coerceAtLeast(0L)
        }
        val nextTrackXp = (BattlePassCatalog.xpForTrack(profile, active) + delta).coerceAtLeast(0L)
        nextMap[active.id] = nextTrackXp
        val updates = mutableMapOf<String, Any>("passXpByTrack" to nextMap)
        if (active == SeasonPassTrackId.GENERAL) {
            updates["passXp"] = nextTrackXp
        }
        return updates
    }

    override fun observeLeaderboardEntries(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard_entries"
        emitAll(
            db.collection("leaderboard_entries")
                .whereEqualTo("leaderboardVisible", true)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    override fun observeProfile(userId: String): Flow<PlayerProfile?> = flow {
        val uid = requireUserId()
        if (uid != userId) throw IllegalStateException("Cross-user profile observation forbidden")
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(PlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                },
        )
    }

    override fun observeOwnedRangers(userId: String): Flow<List<OwnedRanger>> = flow {
        val uid = requireUserId()
        if (uid != userId) throw IllegalStateException("Cross-user ranger observation forbidden")
        val path = "users/$uid/rangers"
        emitAll(
            db.collection("users").document(uid).collection("rangers")
                .snapshots()
                .map { snap -> snap.toObjects(OwnedRanger::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    override fun observeOwnedZords(userId: String): Flow<List<OwnedZord>> = flow {
        val uid = requireUserId()
        if (uid != userId) throw IllegalStateException("Cross-user zord observation forbidden")
        val path = "users/$uid/zords"
        emitAll(
            db.collection("users").document(uid).collection("zords")
                .snapshots()
                .map { snap -> snap.toObjects(OwnedZord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    override fun observePvpProfiles(): Flow<List<PvpProfile>> = flow {
        val uid = requireUserId()
        val path = "pvp_profiles"
        emitAll(
            db.collection("pvp_profiles")
                .whereEqualTo("arenaOpen", true)
                .limit(25)
                .snapshots()
                .map { snap -> snap.toObjects(PvpProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    override fun observePvpLogs(userId: String): Flow<List<PvpLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/pvp_logs"
        emitAll(
            db.collection("users").document(uid).collection("pvp_logs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(15)
                .snapshots()
                .map { snap -> snap.toObjects(PvpLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    override fun observePublicClans(): Flow<List<Clan>> = flow {
        val uid = requireUserId()
        val path = "clans"
        emitAll(
            db.collection("clans")
                .whereEqualTo("isPublic", true)
                .limit(25)
                .snapshots()
                .map { snap -> snap.toObjects(Clan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    override fun observeClan(clanId: String): Flow<Clan?> = flow {
        val uid = requireUserId()
        if (clanId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "clans/$clanId"
        emitAll(
            db.collection("clans").document(clanId)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(Clan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                },
        )
    }

    override fun observeClanMessages(clanId: String): Flow<List<ClanMessage>> = flow {
        val uid = requireUserId()
        if (clanId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "clans/$clanId/messages"
        emitAll(
            db.collection("clans").document(clanId).collection("messages")
                .whereEqualTo("clanIsPublic", true)
                .limit(40)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ClanMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    override suspend fun ensurePlayerInitialized(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val userRef = db.collection("users").document(uid)
        return try {
            val existing = userRef.get().await()
            if (existing.exists()) {
                // Reconcile any newly added catalog Rangers / Zords (e.g., Alien team, Shogun Megazord)
                // without ever overwriting existing player documents or progression.
                val existingRangerSnap = userRef.collection("rangers").get().await()
                val existingRangerIds = existingRangerSnap.documents.map { it.id }.toSet()
                val existingZordSnap = userRef.collection("zords").get().await()
                val existingZordIds = existingZordSnap.documents.map { it.id }.toSet()
                val missingRangers = GameCatalog.rangers.filter { it.id !in existingRangerIds }
                val missingZords = GameCatalog.zords.filter { it.id !in existingZordIds }
                if (missingRangers.isNotEmpty() || missingZords.isNotEmpty()) {
                    val reconcileBatch = db.batch()
                    missingRangers.forEach { ranger ->
                        reconcileBatch.set(
                            userRef.collection("rangers").document(ranger.id),
                            mapOf(
                                "userId" to uid,
                                "rangerId" to ranger.id,
                                "unlocked" to false,
                                "shards" to if (ranger.id in LootPodEligibilityPolicy.excludedEventRangerIds) 0L else 5L,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "moveRanks" to emptyMap<String, Long>(),
                                "weaponRank" to 1L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                    missingZords.forEach { zord ->
                        val isEventZord = !LootPodEligibilityPolicy.isZordShardEligibleForLootPods(zord.id)
                        reconcileBatch.set(
                            userRef.collection("zords").document(zord.id),
                            mapOf(
                                "userId" to uid,
                                "zordId" to zord.id,
                                "unlocked" to false,
                                "shards" to if (isEventZord) 0L else 5L,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "reactorTier" to 1L,
                                "chassisTier" to 1L,
                                "passiveRanks" to emptyMap<String, Long>(),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                    reconcileBatch.commit().await()
                }
                val existingVersion = existing.getLong("masterProgressionResetVersion") ?: 0L
                if (existingVersion < com.example.model.TerraVentureCatalog.MASTER_OVERHAUL_RESET_VERSION) {
                    userRef.update(
                        mapOf(
                            "activeMasterId" to "",
                            "committedMasterIds" to emptyList<String>(),
                            "completedMasterIds" to emptyList<String>(),
                            "masterLevels" to emptyMap<String, Long>(),
                            "masterXp" to emptyMap<String, Long>(),
                            "completedMasterChallengeIds" to emptyList<String>(),
                            "activeMasterFocusNodes" to emptyMap<String, String>(),
                            "claimedMasterRewardIds" to emptyList<String>(),
                            "masterProgressionResetVersion" to com.example.model.TerraVentureCatalog.MASTER_OVERHAUL_RESET_VERSION,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    ).await()
                }
                val existingProfile = existing.toObject(PlayerProfile::class.java)
                val currentGridWeek = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey()
                if (existingProfile != null) {
                    val repairedProfile = com.example.model.SecureRewardClaimEngine.repairProfileIntegrity(existingProfile)
                    val resetProfile = if (repairedProfile.gridDungeonWeekKey != currentGridWeek) {
                        com.example.model.GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(
                            profile = repairedProfile,
                            weekKey = currentGridWeek,
                        )
                    } else {
                        repairedProfile
                    }
                    val needsIntegrityWrite =
                        existingProfile.rewardIntegrityRepairedVersion < com.example.model.SecureRewardClaimEngine.CURRENT_INTEGRITY_VERSION ||
                        repairedProfile.expeditionPassXp != existingProfile.expeditionPassXp ||
                        repairedProfile.claimedExpeditionPassLevels != existingProfile.claimedExpeditionPassLevels ||
                        repairedProfile.claimedRewardLedger != existingProfile.claimedRewardLedger ||
                        repairedProfile.activeExpeditions != existingProfile.activeExpeditions ||
                        repairedProfile.expeditionStats != existingProfile.expeditionStats ||
                        repairedProfile.specOpsMissionWeaponAssignments != existingProfile.specOpsMissionWeaponAssignments ||
                        repairedProfile.multiZordIds != existingProfile.multiZordIds
                    val needsGridWeekWrite = existingProfile.gridDungeonWeekKey != currentGridWeek
                    if (needsIntegrityWrite || needsGridWeekWrite) {
                        val updates = mutableMapOf<String, Any>(
                            "powerCoins" to resetProfile.powerCoins,
                            "morphinCrystals" to resetProfile.morphinCrystals,
                            "supplyKeys" to resetProfile.supplyKeys,
                            "upgradeCores" to resetProfile.upgradeCores,
                            "zordAlloys" to resetProfile.zordAlloys,
                            "gridCreds" to resetProfile.gridCreds,
                            "expeditionGems" to resetProfile.expeditionGems,
                            "specOpsCrystals" to resetProfile.specOpsCrystals,
                            "gridDungeonCredits" to resetProfile.gridDungeonCredits,
                            "passXp" to resetProfile.passXp,
                            "multiZordIds" to resetProfile.multiZordIds,
                            "activeExpeditions" to resetProfile.activeExpeditions,
                            "expeditionPassXp" to resetProfile.expeditionPassXp,
                            "claimedExpeditionPassLevels" to resetProfile.claimedExpeditionPassLevels,
                            "expeditionStats" to resetProfile.expeditionStats,
                            "claimedRewardLedger" to resetProfile.claimedRewardLedger,
                            "specOpsMissionWeaponAssignments" to resetProfile.specOpsMissionWeaponAssignments,
                            "rewardIntegrityRepairedVersion" to resetProfile.rewardIntegrityRepairedVersion,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                        if (needsGridWeekWrite) {
                            updates["gridDungeonWeekKey"] = resetProfile.gridDungeonWeekKey
                            updates["gridDungeonWeeklyItems"] = resetProfile.gridDungeonWeeklyItems
                            updates["gridDungeonSolvedPuzzles"] = resetProfile.gridDungeonSolvedPuzzles
                            updates["gridDungeonPermanentItems"] = resetProfile.gridDungeonPermanentItems
                            updates["gridDungeonDiscoveredSecrets"] = resetProfile.gridDungeonDiscoveredSecrets
                            updates["gridDungeonWeeklyClearedRooms"] = resetProfile.gridDungeonWeeklyClearedRooms
                            updates["gridDungeonShopPurchases"] = resetProfile.gridDungeonShopPurchases
                            updates["gridDungeonWeeklyMondoClearWeek"] = resetProfile.gridDungeonWeeklyMondoClearWeek
                        }
                        userRef.update(updates).await()
                    }
                }
                return Result.success(Unit)
            }

            // Pick 2 random starter Rangers from core seasonal roster (exclude Event Campaign & Tower exclusive Rangers)
            val starterRangers = GameCatalog.rangers
                .filter { it.id !in SpecialCampaignCatalog.eventRangerIds && it.id !in LootPodEligibilityPolicy.excludedEventRangerIds }
                .shuffled()
                .take(2)
            val starterIds = starterRangers.map { it.id }
            val callsign = sanitizeCallsign(auth.currentUser?.displayName?.substringBefore(" ") ?: "RangerHero")
            val starterZord = GameCatalog.zords.first()

            val batch = db.batch()
            val profilePayload = mapOf(
                "userId" to uid,
                "callsign" to callsign,
                "level" to 1L,
                "xp" to 0L,
                "powerCoins" to 650L,
                "morphinCrystals" to 180L,
                "supplyKeys" to 4L,
                "upgradeCores" to 6L,
                "zordAlloys" to 5L,
                "pvpRating" to 1000L,
                "pvpWins" to 0L,
                "passXp" to 100L,
                "passPremiumUnlocked" to false,
                "claimedPassTiers" to emptyList<String>(),
                "gridCreds" to 0L,
                "unlockedSuitIds" to emptyList<String>(),
                "equippedSuits" to emptyMap<String, String>(),
                "completedPassActs" to emptyList<String>(),
                "squadIds" to starterIds,
                "squadFormation" to TacticalGridEngine.normalizeFormation(starterIds, emptyMap()),
                "colorGems" to MoveProgressionCatalog.starterColorGems(),
                "activeZordId" to starterZord.id,
                "activeCombinedZordId" to "",
                "clanId" to "",
                "completedMissions" to 0L,
                "missionStars" to emptyMap<String, Long>(),
                "claimedChapterChests" to emptyList<String>(),
                "dailyResetKey" to DailyMissionCatalog.currentUtcDateKey(),
                "dailyProgress" to emptyMap<String, Long>(),
                "dailyCrystalTrialRuns" to emptyMap<String, Long>(),
                "claimedDailyMissionIds" to emptyList<String>(),
                "equippedTitleId" to "title_rookie",
                "equippedPlateId" to "plate_command_steel",
                "equippedInsigniaId" to "",
                "favoriteRangerId" to (starterIds.firstOrNull() ?: "mmpr_red"),
                "totalBattlesWon" to 0L,
                "raidAttacksToday" to 0L,
                "zordMaterials" to ZordMaterialCatalog.starterZordMaterials(),
                "towerProgress" to mapOf("standard_current" to "1", "advanced_current" to "1", "expert_zedd_current" to "1"),
                "claimedTowerMilestones" to emptyList<String>(),
                "activeSeasonPassId" to SeasonPassTrackId.GENERAL.id,
                "passXpByTrack" to mapOf(SeasonPassTrackId.GENERAL.id to 100L),
                "combatStats" to emptyMap<String, Long>(),
                "unlockedCosmeticIds" to emptyList<String>(),
                "equippedZordCosmeticId" to "",
                "equippedAbilityVfxId" to "",
                "friendUids" to emptyList<String>(),
                "leaderboardOptIn" to true,
                "activeFormationSlot" to 0L,
                "savedFormations" to emptyMap<String, String>(),
                "expeditionGems" to 0L,
                "activeExpeditions" to emptyMap<String, String>(),
                "completedExpeditionCounts" to emptyMap<String, Long>(),
                "expeditionPassXp" to 0L,
                "claimedExpeditionPassLevels" to emptyList<String>(),
                "expeditionStats" to emptyMap<String, Long>(),
                "missionSelectedDifficulties" to emptyMap<String, String>(),
                "missionDifficultyClears" to emptyList<String>(),
                "codexDiscoveries" to emptyMap<String, String>(),
                "claimedCodexRewards" to emptyList<String>(),
                "bossAdaptationMemory" to emptyMap<String, String>(),
                "activeMasterId" to "",
                "committedMasterIds" to emptyList<String>(),
                "completedMasterIds" to emptyList<String>(),
                "masterLevels" to emptyMap<String, Long>(),
                "masterXp" to emptyMap<String, Long>(),
                "completedMasterChallengeIds" to emptyList<String>(),
                "activeMasterFocusNodes" to emptyMap<String, String>(),
                "claimedMasterRewardIds" to emptyList<String>(),
                "masterProgressionResetVersion" to com.example.model.TerraVentureCatalog.MASTER_OVERHAUL_RESET_VERSION,
                "claimedBattlizerSelections" to emptyMap<String, String>(),
                "gridDungeonWeekKey" to com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(userRef, profilePayload)

            GameCatalog.rangers.forEach { ranger ->
                val isUnlocked = ranger.id in starterIds
                val docRef = userRef.collection("rangers").document(ranger.id)
                batch.set(
                    docRef,
                    mapOf(
                        "userId" to uid,
                        "rangerId" to ranger.id,
                        "unlocked" to isUnlocked,
                        "shards" to if (isUnlocked || ranger.id in SpecialCampaignCatalog.eventRangerIds || ranger.id in LootPodEligibilityPolicy.excludedEventRangerIds) 0L else 5L,
                        "level" to 1L,
                        "stars" to 1L,
                        "prestigeLevel" to 0L,
                        "moveRanks" to emptyMap<String, Long>(),
                        "weaponRank" to 1L,
                        "equippedWeaponEnhancements" to emptyList<String>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }

            GameCatalog.zords.forEach { zord ->
                val isUnlocked = zord.id == starterZord.id
                val isEventZord = !LootPodEligibilityPolicy.isZordShardEligibleForLootPods(zord.id)
                val docRef = userRef.collection("zords").document(zord.id)
                batch.set(
                    docRef,
                    mapOf(
                        "userId" to uid,
                        "zordId" to zord.id,
                        "unlocked" to isUnlocked,
                        "shards" to if (isUnlocked || isEventZord) 0L else 5L,
                        "level" to 1L,
                        "stars" to 1L,
                        "prestigeLevel" to 0L,
                        "reactorTier" to 1L,
                        "chassisTier" to 1L,
                        "passiveRanks" to emptyMap<String, Long>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }

            val squadPower = starterRangers.sumOf { GameCatalog.computeRangerPower(it, null) }.toLong()
            val zordPower = GameCatalog.computeZordPower(starterZord, null).toLong()
            batch.set(
                db.collection("pvp_profiles").document(uid),
                mapOf(
                    "userId" to uid,
                    "callsign" to callsign,
                    "level" to 1L,
                    "pvpRating" to 1000L,
                    "pvpWins" to 0L,
                    "squadIds" to starterIds,
                    "squadPower" to squadPower,
                    "activeZordId" to starterZord.id,
                    "activeZordPower" to zordPower,
                    "arenaOpen" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    override suspend fun syncPvpProfile(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val docRef = db.collection("pvp_profiles").document(uid)
        return try {
            val squadPower = profile.squadIds.sumOf { id ->
                val def = GameCatalog.getRanger(id) ?: return@sumOf 0
                val owned = ownedRangers.find { it.rangerId == id }
                GameCatalog.computeRangerPower(def, owned)
            }.toLong()
            val zordDef = GameCatalog.getZord(profile.activeZordId) ?: GameCatalog.zords.first()
            val ownedZord = ownedZords.find { it.zordId == zordDef.id }
            val zordPower = GameCatalog.computeZordPower(zordDef, ownedZord).toLong()

            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "callsign" to sanitizeCallsign(profile.callsign),
                        "level" to profile.level,
                        "pvpRating" to profile.pvpRating,
                        "pvpWins" to profile.pvpWins,
                        "squadIds" to profile.squadIds.take(TacticalGridEngine.MAX_SQUAD_SIZE).ifEmpty { listOf("mmpr_red") },
                        "squadPower" to squadPower,
                        "activeZordId" to zordDef.id,
                        "activeZordPower" to zordPower,
                        "arenaOpen" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "callsign" to sanitizeCallsign(profile.callsign),
                        "level" to profile.level,
                        "pvpRating" to profile.pvpRating,
                        "pvpWins" to profile.pvpWins,
                        "squadIds" to profile.squadIds.take(TacticalGridEngine.MAX_SQUAD_SIZE).ifEmpty { listOf("mmpr_red") },
                        "squadPower" to squadPower,
                        "activeZordId" to zordDef.id,
                        "activeZordPower" to zordPower,
                        "arenaOpen" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    override suspend fun updateSquadAndZord(squadIds: List<String>, activeZordId: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val cleanSquad = squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
        if (cleanSquad.isEmpty()) return Result.failure(IllegalArgumentException("Squad must have at least 1 Ranger"))
        val formationValidation = AuricConquerorRules.validateEquipAttempt(activeZordId, cleanSquad)
        if (formationValidation.isFailure) return formationValidation
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "squadIds" to cleanSquad,
                    "activeZordId" to activeZordId,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateSquadFormation(
        squadIds: List<String>,
        formation: Map<String, Int>,
        activeZordId: String,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val cleanSquad = squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
        if (cleanSquad.isEmpty()) return Result.failure(IllegalArgumentException("Squad must have at least 1 Ranger"))
        val normalized = TacticalGridEngine.normalizeFormation(cleanSquad, formation)
        val safeZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
            requestedZordId = activeZordId,
            activeSquadIds = cleanSquad,
            ownedZords = emptyList(),
        )
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "squadIds" to cleanSquad,
                    "squadFormation" to normalized,
                    "activeZordId" to safeZordId,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateMultiZordLoadout(multiZordIds: List<String>): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val cleaned = multiZordIds.filter { it.isNotBlank() }.distinct().take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)
        val path = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val currentProfile = snap.toObject(PlayerProfile::class.java) ?: PlayerProfile()
            val activeSlot = currentProfile.activeFormationSlot.toInt().coerceIn(0, SavedFormationManager.MAX_FORMATIONS - 1)
            var baseMap = currentProfile.savedFormations
            if (activeSlot != 0 && "0" !in baseMap) {
                val slot0 = SavedFormationManager.buildFromActiveProfile(currentProfile, emptyList(), emptyList(), slotIndex = 0)
                baseMap = SavedFormationManager.upsertSlot(baseMap, slot0)
            }
            val existingSlot = baseMap[activeSlot.toString()]?.let { SavedFormationManager.decode(it) }
                ?: SavedFormationManager.buildFromActiveProfile(currentProfile, emptyList(), emptyList(), slotIndex = activeSlot)
            val primaryZord = cleaned.firstOrNull() ?: existingSlot.activeZordId.ifBlank { currentProfile.activeZordId.ifBlank { "zord_dino_megazord" } }
            val nextCombined = if (primaryZord.startsWith("combo_")) primaryZord else existingSlot.activeCombinedZordId.takeIf { it == primaryZord }.orEmpty()
            val updatedSlot = existingSlot.copy(
                slotIndex = activeSlot,
                activeZordId = if (primaryZord.startsWith("combo_")) existingSlot.activeZordId.ifBlank { "zord_dino_megazord" } else primaryZord,
                activeCombinedZordId = nextCombined,
                multiZordIds = cleaned.ifEmpty { listOf(primaryZord) },
            )
            val nextSavedMap = SavedFormationManager.upsertSlot(baseMap, updatedSlot)

            val updates = mutableMapOf<String, Any>(
                "multiZordIds" to cleaned,
                "savedFormations" to nextSavedMap,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            cleaned.firstOrNull()?.let { primary ->
                updates["activeZordId"] = if (primary.startsWith("combo_")) updatedSlot.activeZordId else primary
                if (primary.startsWith("combo_")) {
                    updates["activeCombinedZordId"] = primary
                }
            }
            userRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun saveCarrierConfiguration(config: SavedCarrierConfiguration): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val currentProfile = snap.toObject(PlayerProfile::class.java) ?: PlayerProfile()
            val nextConfigs = CarrierZordCatalog.upsertConfiguration(currentProfile.carrierConfigurations, config)
            userRef.update(
                mapOf(
                    "carrierConfigurations" to nextConfigs,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun recordBattleRewards(
        profile: PlayerProfile,
        coinsDelta: Int,
        crystalsDelta: Int,
        keysDelta: Int,
        passXpDelta: Int,
        alloysDelta: Int,
        coresDelta: Int,
        playerXpDelta: Int,
        shardTargetId: String?,
        shardAmount: Int,
        isZordShard: Boolean,
        isMissionVictory: Boolean,
        isBattleVictory: Boolean,
        missionId: String?,
        starsEarned: Int,
        gemColor: GemColor?,
        gemTier: GemTier?,
        gemAmount: Int,
        bonusLowerTierGemAmount: Int,
        storyDifficulty: StoryDifficulty,
        gridCredsDelta: Int,
        materialXDelta: Int,
        materialYDelta: Int,
        materialZDelta: Int,
        performanceScore: Int,
        protectedAllyHpPct: Float?,
        usedModeChange: Boolean,
        secondaryShardTargetId: String?,
        secondaryShardAmount: Int,
        secondaryIsZordShard: Boolean,
    ): Result<String?> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val todayKey = DailyMissionCatalog.currentUtcDateKey()
            val postEventFarm = if (!missionId.isNullOrBlank()) MaterialFarmingCatalog.findPostEventFarm(missionId) else null
            val postEventUnlocked = postEventFarm == null || MaterialFarmingCatalog.isPostEventFarmUnlocked(postEventFarm, profile.missionStars)
            val zordShardFarmEvent = if (!missionId.isNullOrBlank()) SpecialCampaignCatalog.findZordEventByShardFarmMissionId(missionId) else null
            val zordShardFarmUnlocked = zordShardFarmEvent == null || SpecialCampaignCatalog.isZordEventFinalBossCleared(zordShardFarmEvent, profile.missionStars)
            if (zordShardFarmEvent != null && !zordShardFarmUnlocked) {
                return Result.failure(IllegalStateException("Clear ${zordShardFarmEvent.title} Final Stage to unlock repeatable ${zordShardFarmEvent.featuredZordName} shard farming!"))
            }
            val isDailyFarm = !missionId.isNullOrBlank() && MaterialFarmingCatalog.isDailyLimitedFarmingMission(missionId)
            val dailyFarmAllowed = (!isDailyFarm || MaterialFarmingCatalog.canRunToday(profile, missionId!!, todayKey)) && postEventUnlocked && zordShardFarmUnlocked

            val effCoins = if (dailyFarmAllowed) coinsDelta else 0
            val effCrystals = if (dailyFarmAllowed) crystalsDelta else 0
            val effKeys = if (dailyFarmAllowed) keysDelta else 0
            val effPassXp = if (dailyFarmAllowed) passXpDelta else 0
            val effAlloys = if (dailyFarmAllowed) alloysDelta else 0
            val effCores = if (dailyFarmAllowed) coresDelta else 0
            val effPlayerXp = if (dailyFarmAllowed) playerXpDelta else 0
            val effShards = if (dailyFarmAllowed) shardAmount else 0
            val effSecondaryShards = if (dailyFarmAllowed) secondaryShardAmount else 0
            val effGridCreds = if (dailyFarmAllowed) gridCredsDelta else 0
            val effMatX = if (dailyFarmAllowed) materialXDelta else 0
            val effMatY = if (dailyFarmAllowed) materialYDelta else 0
            val effMatZ = if (dailyFarmAllowed) materialZDelta else 0

            val newXp = profile.xp + effPlayerXp
            val levelGain = (newXp / 200L)
            val updatedLevel = min(200L, profile.level + levelGain)
            val remainingXp = newXp % 200L

            var bonusCoins = 0
            var bonusCrystals = 0
            var bonusCores = 0
            var bonusKeys = 0
            var bonusShards = 0
            var masteryMessage: String? = null
            var updatedMissionStars: Map<String, Long>? = null
            var updatedDifficultyClears: List<String>? = null
            var updatedActivityBestStars: Map<String, Long>? = null
            var updatedActivityBestScores: Map<String, Long>? = null
            var updatedClaimedStarMilestones: List<String>? = null
            var updatedCompletedActs: List<String>? = null
            var updatedClaimedActRewards: List<String>? = null
            var updatedCompletedActChallenges: List<String>? = null
            var actUnlockRangerId: String? = null
            var actUnlockZordId: String? = null

            if (isBattleVictory && !missionId.isNullOrBlank() && starsEarned > 0 && !isDailyFarm) {
                val isEarthPrimeMission = EarthPrimeCampaignCatalog.isActMissionId(missionId)
                val clampedStars = starsEarned.coerceIn(1, 3).toLong()
                val prevStars = profile.missionStars[missionId] ?: 0L
                val bestStars = max(prevStars, clampedStars)
                val nextMap = profile.missionStars.toMutableMap()
                nextMap[missionId] = bestStars
                updatedMissionStars = nextMap

                val fiveStarValue = starsEarned.coerceIn(1, PerformanceRatingConfig.MAX_STARS).toLong()
                val recordKey = PerformanceRatingConfig.storyRecordKey(missionId, storyDifficulty)
                val prevBestFiveStars = profile.activityBestStars[recordKey] ?: 0L
                val nextBestFiveStars = max(prevBestFiveStars, fiveStarValue)
                updatedActivityBestStars = profile.activityBestStars + (recordKey to nextBestFiveStars)

                if (performanceScore > 0) {
                    val prevBestScore = profile.activityBestScores[recordKey] ?: 0L
                    val nextBestScore = max(prevBestScore, performanceScore.coerceIn(0, PerformanceRatingConfig.MAX_SCORE).toLong())
                    updatedActivityBestScores = profile.activityBestScores + (recordKey to nextBestScore)
                }

                if (isEarthPrimeMission) {
                    val nextMilestones = profile.claimedStarMilestones.toMutableList()
                    PerformanceRatingConfig.missionStarMilestones.forEach { ms ->
                        val msKey = PerformanceRatingConfig.starMilestoneClaimKey(missionId, storyDifficulty, ms.milestoneStars)
                        if (nextBestFiveStars >= ms.milestoneStars.toLong() && msKey !in nextMilestones) {
                            nextMilestones += msKey
                            bonusCoins += ms.powerCoins
                            bonusCrystals += ms.morphinCrystals
                            bonusCores += ms.upgradeCores
                        }
                    }
                    updatedClaimedStarMilestones = nextMilestones.distinct()
                    if (missionId == EarthPrimeCampaignCatalog.ACT_1_M6 && (protectedAllyHpPct ?: 0f) >= 0.75f) {
                        updatedCompletedActChallenges = (profile.completedActChallenges + EarthPrimeCampaignCatalog.CHALLENGE_ACT1_PROTECT_PERFECT).distinct()
                    }
                    val actForChallenges = EarthPrimeCampaignCatalog.missionById(missionId)?.let {
                        EarthPrimeCampaignCatalog.actById(it.actId)
                    }
                    if (actForChallenges != null) {
                        val simulatedProfile = profile.copy(
                            missionStars = updatedMissionStars ?: profile.missionStars,
                            activityBestStars = updatedActivityBestStars ?: profile.activityBestStars,
                            completedActChallenges = updatedCompletedActChallenges ?: profile.completedActChallenges,
                        )
                        val newlyDone = actForChallenges.challenges
                            .filter { it.isCompleted(simulatedProfile) }
                            .map { it.id }
                        if (newlyDone.isNotEmpty()) {
                            val base = updatedCompletedActChallenges ?: profile.completedActChallenges
                            updatedCompletedActChallenges = (base + newlyDone).distinct()
                        }
                    }
                } else if (bestStars >= 3L && prevStars < 3L) {
                    val campaignMission = CampaignCatalog.findMissionById(missionId)
                    if (campaignMission != null) {
                        bonusCoins += campaignMission.firstThreeStarCoins
                        bonusCrystals += campaignMission.firstThreeStarCrystals
                        bonusShards += campaignMission.firstThreeStarShards
                        masteryMessage = "3★ Mastery Bonus! +$bonusCoins Coins, +$bonusCrystals Crystals & +$bonusShards Shards!"
                    }
                }

                // Record Story Difficulty clear & grant one-time Hard/Expert/Nightmare first-clear bonus
                val clearKey = StoryDifficultyEngine.clearKey(missionId, storyDifficulty)
                if (clearKey !in profile.missionDifficultyClears) {
                    val nextClears = (profile.missionDifficultyClears + clearKey).distinct()
                    updatedDifficultyClears = nextClears
                    if (storyDifficulty != StoryDifficulty.NORMAL) {
                        val campMission = CampaignCatalog.findMissionById(missionId)?.toMissionDef()
                            ?: GameCatalog.missions.firstOrNull { it.id == missionId }
                            ?: EarthPrimeCampaignCatalog.missionById(missionId)?.toMissionDef()
                        if (campMission != null) {
                            val preview = StoryDifficultyEngine.previewRewards(
                                baseMission = campMission,
                                difficulty = storyDifficulty,
                                alreadyClearedDifficulty = false,
                            )
                            bonusCoins += preview.firstClearBonusCoins
                            bonusCrystals += preview.firstClearBonusCrystals
                            bonusCores += preview.firstClearBonusCores
                            val diffMsg = "${storyDifficulty.label} First Clear! +${preview.firstClearBonusCoins} Coins, +${preview.firstClearBonusCrystals} Crystals & +${preview.firstClearBonusCores} Cores!"
                            masteryMessage = if (masteryMessage.isNullOrBlank()) diffMsg else "$masteryMessage • $diffMsg"
                        }
                    }
                }

                val actMission = EarthPrimeCampaignCatalog.missionById(missionId)
                if (actMission != null && actMission.isActFinale) {
                    val actDef = EarthPrimeCampaignCatalog.actById(actMission.actId)
                    if (actDef != null) {
                        val alreadyCompletedAct = actDef.id in profile.completedCampaignActs
                        updatedCompletedActs = (profile.completedCampaignActs + actDef.id).distinct()
                        if (!alreadyCompletedAct && actDef.id !in profile.claimedActCompletionRewards) {
                            updatedClaimedActRewards = (profile.claimedActCompletionRewards + actDef.id).distinct()
                            val pkg = actDef.completionPackage
                            bonusCoins += pkg.powerCoins
                            bonusCrystals += pkg.morphinCrystals
                            bonusKeys += pkg.supplyKeys
                            bonusCores += pkg.upgradeCores
                            actUnlockRangerId = pkg.permanentRangerId.takeIf { it.isNotBlank() }
                            actUnlockZordId = pkg.permanentZordId?.takeIf { it.isNotBlank() }
                            val unlockLabel = when {
                                !pkg.permanentZordId.isNullOrBlank() -> GameCatalog.getZord(pkg.permanentZordId)?.name ?: "Featured Megazord"
                                pkg.permanentRangerId.isNotBlank() -> GameCatalog.getRanger(pkg.permanentRangerId)?.name ?: "Featured Ranger"
                                else -> "Act Reward"
                            }
                            val actBanner = "${actDef.actNumeral} COMPLETE! Permanent $unlockLabel & Unrestricted Replay unlocked!"
                            masteryMessage = if (masteryMessage.isNullOrBlank()) actBanner else "$actBanner • $masteryMessage"
                        }
                    }
                }
            }

            val totalShards = effShards + bonusShards
            val batch = db.batch()
            val userUpdates = mutableMapOf<String, Any>(
                "level" to updatedLevel,
                "xp" to remainingXp,
                "powerCoins" to max(0L, profile.powerCoins + effCoins + bonusCoins),
                "morphinCrystals" to max(0L, profile.morphinCrystals + effCrystals + bonusCrystals),
                "supplyKeys" to max(0L, profile.supplyKeys + effKeys + bonusKeys),
                "zordAlloys" to max(0L, profile.zordAlloys + effAlloys),
                "upgradeCores" to max(0L, profile.upgradeCores + effCores + bonusCores),
                "gridCreds" to max(0L, profile.gridCreds + effGridCreds),
                "completedMissions" to if (isMissionVictory) profile.completedMissions + 1L else profile.completedMissions,
                "totalBattlesWon" to if (isBattleVictory) max(profile.totalBattlesWon, profile.completedMissions) + 1L else max(profile.totalBattlesWon, profile.completedMissions),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (effMatX > 0 || effMatY > 0 || effMatZ > 0) {
                val nextMats = profile.zordMaterials.toMutableMap()
                if (effMatX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + effMatX
                if (effMatY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + effMatY
                if (effMatZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + effMatZ
                userUpdates["zordMaterials"] = nextMats
            }
            userUpdates.putAll(buildActivePassXpUpdates(profile, effPassXp))
            val masterXpAward = if (dailyFarmAllowed) {
                com.example.model.TerraVentureCatalog.battleMasterXpReward(
                    isVictory = isBattleVictory,
                    starsEarned = starsEarned,
                    difficulty = storyDifficulty,
                )
            } else {
                0L
            }
            com.example.model.TerraVentureCatalog.applyMasterXp(profile, masterXpAward)?.let { mOut ->
                userUpdates["masterLevels"] = mOut.newLevelsMap
                userUpdates["masterXp"] = mOut.newXpMap
                userUpdates["completedMasterIds"] = mOut.newCompletedIds
            }
            if (updatedMissionStars != null) {
                userUpdates["missionStars"] = updatedMissionStars
            }
            if (updatedDifficultyClears != null) {
                userUpdates["missionDifficultyClears"] = updatedDifficultyClears
            }
            if (updatedActivityBestStars != null) {
                userUpdates["activityBestStars"] = updatedActivityBestStars
            }
            if (updatedActivityBestScores != null) {
                userUpdates["activityBestScores"] = updatedActivityBestScores
            }
            if (updatedClaimedStarMilestones != null) {
                userUpdates["claimedStarMilestones"] = updatedClaimedStarMilestones
            }
            if (updatedCompletedActs != null) {
                userUpdates["completedCampaignActs"] = updatedCompletedActs
            }
            if (updatedClaimedActRewards != null) {
                userUpdates["claimedActCompletionRewards"] = updatedClaimedActRewards
            }
            if (updatedCompletedActChallenges != null) {
                userUpdates["completedActChallenges"] = updatedCompletedActChallenges
            }
            if (isBattleVictory && isDailyFarm && !missionId.isNullOrBlank()) {
                val baseRuns = if (profile.dailyResetKey == todayKey) {
                    profile.dailyCrystalTrialRuns.toMutableMap()
                } else {
                    mutableMapOf()
                }
                if (!postEventUnlocked) {
                    masteryMessage = "Complete the Event Campaign first to unlock this permanent farming mission."
                } else if (dailyFarmAllowed) {
                    val nextRuns = (baseRuns[missionId] ?: 0L) + 1L
                    baseRuns[missionId] = nextRuns
                    userUpdates["dailyResetKey"] = todayKey
                    userUpdates["dailyCrystalTrialRuns"] = baseRuns
                    if (profile.dailyResetKey != todayKey) {
                        userUpdates["dailyProgress"] = emptyMap<String, Long>()
                        userUpdates["claimedDailyMissionIds"] = emptyList<String>()
                    }
                } else {
                    val maxRuns = MaterialFarmingCatalog.maxDailyRunsFor(missionId)
                    masteryMessage = "Daily farming limit ($maxRuns/day) reached — try again after UTC reset."
                }
            }
            if (gemColor != null && gemTier != null && gemAmount > 0 && dailyFarmAllowed) {
                val nextGems = profile.colorGems.toMutableMap()
                val primaryKey = gemColor.crystalKey(gemTier)
                nextGems[primaryKey] = (nextGems[primaryKey] ?: 0L) + gemAmount.toLong()
                val lowerTier = when (gemTier) {
                    GemTier.SMALL -> null
                    GemTier.MEDIUM -> GemTier.SMALL
                    GemTier.LARGE -> GemTier.MEDIUM
                    GemTier.SUPER_CHARGED -> GemTier.LARGE
                }
                var gemSummary = "+$gemAmount ${gemColor.label} ${gemTier.shortLabel} Crystals"
                if (lowerTier != null && bonusLowerTierGemAmount > 0) {
                    val lowerKey = gemColor.crystalKey(lowerTier)
                    nextGems[lowerKey] = (nextGems[lowerKey] ?: 0L) + bonusLowerTierGemAmount.toLong()
                    gemSummary += " & +$bonusLowerTierGemAmount ${lowerTier.shortLabel}"
                }
                userUpdates["colorGems"] = nextGems
                masteryMessage = if (masteryMessage.isNullOrBlank()) gemSummary else "$gemSummary • $masteryMessage"
            }
            if (isBattleVictory) {
                val increments = mutableMapOf(DailyMissionCategory.CAMPAIGN_WIN to 1L)
                if (starsEarned >= 3) {
                    increments[DailyMissionCategory.THREE_STAR_WIN] = 1L
                }
                val isBossMission = !missionId.isNullOrBlank() &&
                    (CampaignCatalog.findMissionById(missionId)?.hasBoss == true ||
                        GameCatalog.missions.find { it.id == missionId }?.giantBoss != null)
                if (isBossMission) {
                    increments[DailyMissionCategory.BOSS_CLEAR] = 1L
                }
                val dailyUpdates = buildDailyProgressUpdate(profile, increments, todayKey).toMutableMap()
                // Preserve crystal trial runs updated above for the same UTC day
                if (userUpdates.containsKey("dailyCrystalTrialRuns")) {
                    dailyUpdates.remove("dailyCrystalTrialRuns")
                }
                userUpdates.putAll(dailyUpdates)

                val weekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey()
                val nextCombatStats = profile.combatStats.toMutableMap()
                val wkBattlesKey = com.example.model.TerraVentureCatalog.weeklyStatKey("battles_won", weekKey)
                nextCombatStats[wkBattlesKey] = (nextCombatStats[wkBattlesKey] ?: 0L) + 1L
                if (starsEarned >= 3) {
                    nextCombatStats["flawless_wins"] = (nextCombatStats["flawless_wins"] ?: 0L) + 1L
                    val wkFlawlessKey = com.example.model.TerraVentureCatalog.weeklyStatKey("flawless_wins", weekKey)
                    nextCombatStats[wkFlawlessKey] = (nextCombatStats[wkFlawlessKey] ?: 0L) + 1L
                }
                if (isDailyFarm && dailyFarmAllowed && postEventUnlocked) {
                    nextCombatStats["crystal_trials_completed"] = (nextCombatStats["crystal_trials_completed"] ?: 0L) + 1L
                    val wkTrialKey = com.example.model.TerraVentureCatalog.weeklyStatKey("crystal_trials", weekKey)
                    nextCombatStats[wkTrialKey] = (nextCombatStats[wkTrialKey] ?: 0L) + 1L
                }
                userUpdates["combatStats"] = nextCombatStats
            }
            batch.update(userRef, userUpdates)

            val unlockedEvent = if (isBattleVictory && !missionId.isNullOrBlank()) {
                SpecialCampaignCatalog.findEventByFinalMissionId(missionId)
            } else {
                null
            }
            val unlockedZordEvent = if (isBattleVictory && !missionId.isNullOrBlank()) {
                SpecialCampaignCatalog.findZordEventByFinalMissionId(missionId)
            } else {
                null
            }

            if (!shardTargetId.isNullOrBlank() && totalShards > 0) {
                if (isZordShard) {
                    if (unlockedZordEvent == null || shardTargetId != unlockedZordEvent.featuredZordId) {
                        val zordRef = userRef.collection("zords").document(shardTargetId)
                        val zordSnap = zordRef.get().await()
                        if (zordSnap.exists()) {
                            batch.update(
                                zordRef,
                                mapOf(
                                    "shards" to FieldValue.increment(totalShards.toLong()),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                        } else {
                            batch.set(
                                zordRef,
                                mapOf(
                                    "userId" to uid,
                                    "zordId" to shardTargetId,
                                    "unlocked" to false,
                                    "shards" to totalShards.toLong(),
                                    "level" to 1L,
                                    "stars" to 1L,
                                    "prestigeLevel" to 0L,
                                    "reactorTier" to 1L,
                                    "chassisTier" to 1L,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                        }
                    }
                } else if (unlockedEvent == null || shardTargetId != unlockedEvent.featuredRangerId) {
                    val rangerRef = userRef.collection("rangers").document(shardTargetId)
                    val rangerSnap = rangerRef.get().await()
                    if (rangerSnap.exists()) {
                        batch.update(
                            rangerRef,
                            mapOf(
                                "shards" to FieldValue.increment(totalShards.toLong()),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        batch.set(
                            rangerRef,
                            mapOf(
                                "userId" to uid,
                                "rangerId" to shardTargetId,
                                "unlocked" to false,
                                "shards" to totalShards.toLong(),
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
            }
            if (!secondaryShardTargetId.isNullOrBlank() && effSecondaryShards > 0) {
                if (secondaryIsZordShard) {
                    val secZordRef = userRef.collection("zords").document(secondaryShardTargetId)
                    val secZordSnap = secZordRef.get().await()
                    if (secZordSnap.exists()) {
                        batch.update(
                            secZordRef,
                            mapOf(
                                "shards" to FieldValue.increment(effSecondaryShards.toLong()),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        batch.set(
                            secZordRef,
                            mapOf(
                                "userId" to uid,
                                "zordId" to secondaryShardTargetId,
                                "unlocked" to false,
                                "shards" to effSecondaryShards.toLong(),
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "reactorTier" to 1L,
                                "chassisTier" to 1L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                } else {
                    val secRangerRef = userRef.collection("rangers").document(secondaryShardTargetId)
                    val secRangerSnap = secRangerRef.get().await()
                    if (secRangerSnap.exists()) {
                        batch.update(
                            secRangerRef,
                            mapOf(
                                "shards" to FieldValue.increment(effSecondaryShards.toLong()),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        batch.set(
                            secRangerRef,
                            mapOf(
                                "userId" to uid,
                                "rangerId" to secondaryShardTargetId,
                                "unlocked" to false,
                                "shards" to effSecondaryShards.toLong(),
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
            }

            // Character Event Campaigns end in a guaranteed Base Character Unlock (Lv. 1, 1★, Prestige 0 — no upgrades)
            if (unlockedEvent != null) {
                val spec = unlockedEvent.baseUnlockSpec
                val targetRangerId = unlockedEvent.featuredRangerId
                val eventRangerRef = userRef.collection("rangers").document(targetRangerId)
                val eventRangerSnap = eventRangerRef.get().await()
                val alreadyUnlocked = eventRangerSnap.exists() && (eventRangerSnap.getBoolean("unlocked") == true)
                if (!alreadyUnlocked) {
                    if (eventRangerSnap.exists()) {
                        batch.update(
                            eventRangerRef,
                            mapOf(
                                "unlocked" to true,
                                "shards" to spec.startingShards,
                                "level" to spec.level,
                                "stars" to spec.stars,
                                "prestigeLevel" to 0L,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        batch.set(
                            eventRangerRef,
                            mapOf(
                                "userId" to uid,
                                "rangerId" to targetRangerId,
                                "unlocked" to true,
                                "shards" to spec.startingShards,
                                "level" to spec.level,
                                "stars" to spec.stars,
                                "prestigeLevel" to 0L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                    val pairedGiantZordId = AuricConquerorRules.giantFormForRanger(targetRangerId)
                    if (pairedGiantZordId != null) {
                        val giantRef = userRef.collection("zords").document(pairedGiantZordId)
                        val giantSnap = giantRef.get().await()
                        if (!giantSnap.exists() || giantSnap.getBoolean("unlocked") != true) {
                            if (giantSnap.exists()) {
                                batch.update(
                                    giantRef,
                                    mapOf(
                                        "unlocked" to true,
                                        "updatedAt" to FieldValue.serverTimestamp(),
                                    ),
                                )
                            } else {
                                batch.set(
                                    giantRef,
                                    mapOf(
                                        "userId" to uid,
                                        "zordId" to pairedGiantZordId,
                                        "unlocked" to true,
                                        "shards" to 0L,
                                        "level" to 1L,
                                        "stars" to 1L,
                                        "prestigeLevel" to 0L,
                                        "reactorTier" to 1L,
                                        "chassisTier" to 1L,
                                        "createdAt" to FieldValue.serverTimestamp(),
                                        "updatedAt" to FieldValue.serverTimestamp(),
                                    ),
                                )
                            }
                        }
                    }
                    val rangerLabel = GameCatalog.getRanger(targetRangerId)?.title ?: targetRangerId
                    val giantNote = pairedGiantZordId?.let { gid ->
                        GameCatalog.getZord(gid)?.name?.let { " + $it Giant Form unlocked!" }
                    }.orEmpty()
                    val postFarm = MaterialFarmingCatalog.postEventFarmForCampaign(unlockedEvent.id)
                    val farmNote = if (postFarm != null) " • Permanent ${postFarm.title} unlocked!" else ""
                    val unlockBanner = "BASE RANGER UNLOCKED: $rangerLabel (Lv.${spec.level} • ${spec.stars}★) joined your Roster!$giantNote$farmNote"
                    masteryMessage = if (masteryMessage.isNullOrBlank()) {
                        unlockBanner
                    } else {
                        "$unlockBanner • $masteryMessage"
                    }
                }
            }

            // Zord Event Campaigns end in a direct Base Zord Unlock (no shard assembly required) + unlock repeatable shard farming
            if (unlockedZordEvent != null) {
                val spec = unlockedZordEvent.baseUnlockSpec
                val targetZordId = unlockedZordEvent.featuredZordId
                val eventZordRef = userRef.collection("zords").document(targetZordId)
                val eventZordSnap = eventZordRef.get().await()
                val alreadyUnlocked = eventZordSnap.exists() && (eventZordSnap.getBoolean("unlocked") == true)
                if (!alreadyUnlocked) {
                    if (eventZordSnap.exists()) {
                        val existingShards = eventZordSnap.getLong("shards") ?: 0L
                        batch.update(
                            eventZordRef,
                            mapOf(
                                "unlocked" to true,
                                "shards" to max(existingShards, spec.startingShards),
                                "level" to max(eventZordSnap.getLong("level") ?: 1L, spec.level),
                                "stars" to max(eventZordSnap.getLong("stars") ?: 1L, spec.stars),
                                "prestigeLevel" to max(eventZordSnap.getLong("prestigeLevel") ?: 0L, spec.prestigeLevel),
                                "reactorTier" to max(eventZordSnap.getLong("reactorTier") ?: 1L, spec.reactorTier),
                                "chassisTier" to max(eventZordSnap.getLong("chassisTier") ?: 1L, spec.chassisTier),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        batch.set(
                            eventZordRef,
                            mapOf(
                                "userId" to uid,
                                "zordId" to targetZordId,
                                "unlocked" to true,
                                "shards" to spec.startingShards,
                                "level" to spec.level,
                                "stars" to spec.stars,
                                "prestigeLevel" to spec.prestigeLevel,
                                "reactorTier" to spec.reactorTier,
                                "chassisTier" to spec.chassisTier,
                                "passiveRanks" to emptyMap<String, Long>(),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                    val zordLabel = GameCatalog.getZord(targetZordId)?.name ?: unlockedZordEvent.featuredZordName
                    val unlockBanner = "ZORD UNLOCKED: $zordLabel (Rank ${spec.level} • ${spec.stars}★) assembled in your Hangar! • Repeatable ${unlockedZordEvent.shardFarmMission.title} unlocked!"
                    masteryMessage = if (masteryMessage.isNullOrBlank()) {
                        unlockBanner
                    } else {
                        "$unlockBanner • $masteryMessage"
                    }
                }
            }

            if (!actUnlockRangerId.isNullOrBlank()) {
                val actRangerRef = userRef.collection("rangers").document(actUnlockRangerId)
                val actRangerSnap = actRangerRef.get().await()
                val alreadyUnlocked = actRangerSnap.exists() && (actRangerSnap.getBoolean("unlocked") == true)
                if (!alreadyUnlocked) {
                    if (actRangerSnap.exists()) {
                        batch.update(
                            actRangerRef,
                            mapOf(
                                "unlocked" to true,
                                "level" to max(actRangerSnap.getLong("level") ?: 1L, 1L),
                                "stars" to max(actRangerSnap.getLong("stars") ?: 1L, 1L),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        batch.set(
                            actRangerRef,
                            mapOf(
                                "userId" to uid,
                                "rangerId" to actUnlockRangerId,
                                "unlocked" to true,
                                "shards" to 0L,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "weaponRank" to 1L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
            }

            if (!actUnlockZordId.isNullOrBlank()) {
                val actZordRef = userRef.collection("zords").document(actUnlockZordId)
                val actZordSnap = actZordRef.get().await()
                val alreadyUnlocked = actZordSnap.exists() && (actZordSnap.getBoolean("unlocked") == true)
                if (!alreadyUnlocked) {
                    if (actZordSnap.exists()) {
                        batch.update(
                            actZordRef,
                            mapOf(
                                "unlocked" to true,
                                "level" to max(actZordSnap.getLong("level") ?: 1L, 1L),
                                "stars" to max(actZordSnap.getLong("stars") ?: 1L, 1L),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        batch.set(
                            actZordRef,
                            mapOf(
                                "userId" to uid,
                                "zordId" to actUnlockZordId,
                                "unlocked" to true,
                                "shards" to 0L,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "reactorTier" to 1L,
                                "chassisTier" to 1L,
                                "passiveRanks" to emptyMap<String, Long>(),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
            }

            batch.commit().await()
            Result.success(masteryMessage)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimChapterStarChest(
        profile: PlayerProfile,
        chestId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val chest = CampaignCatalog.findChestById(chestId)
            ?: return Result.failure(IllegalArgumentException("Unknown chapter reward chest"))
        val chapter = CampaignCatalog.findChapterById(chest.chapterId)
            ?: return Result.failure(IllegalArgumentException("Unknown campaign chapter"))
        if (chest.id in profile.claimedChapterChests) {
            return Result.failure(IllegalStateException("Chapter Star Chest already claimed!"))
        }
        val earnedStars = CampaignCatalog.chapterEarnedStars(chapter, profile.missionStars)
        if (earnedStars < chest.requiredStars) {
            val scopeLabel = if (chapter.chapterNumber == 0) chapter.title else "Chapter ${chapter.chapterNumber}"
            return Result.failure(IllegalStateException("Earn ${chest.requiredStars}★ in $scopeLabel to unlock this chest!"))
        }

        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "claimedChapterChests" to (profile.claimedChapterChests + chest.id).distinct(),
                    "powerCoins" to profile.powerCoins + chest.powerCoins,
                    "morphinCrystals" to profile.morphinCrystals + chest.morphinCrystals,
                    "supplyKeys" to profile.supplyKeys + chest.supplyKeys,
                    "zordAlloys" to profile.zordAlloys + chest.zordAlloys,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            if (chest.shardAmount > 0 && chest.shardTargetId.isNotBlank()) {
                val targetRef = if (chest.isZordShard) {
                    userRef.collection("zords").document(chest.shardTargetId)
                } else {
                    userRef.collection("rangers").document(chest.shardTargetId)
                }
                val targetSnap = targetRef.get().await()
                if (targetSnap.exists()) {
                    batch.update(
                        targetRef,
                        mapOf(
                            "shards" to FieldValue.increment(chest.shardAmount.toLong()),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                } else if (chest.isZordShard) {
                    batch.set(
                        targetRef,
                        mapOf(
                            "userId" to uid,
                            "zordId" to chest.shardTargetId,
                            "unlocked" to false,
                            "shards" to chest.shardAmount.toLong(),
                            "level" to 1L,
                            "reactorTier" to 1L,
                            "chassisTier" to 1L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                } else {
                    batch.set(
                        targetRef,
                        mapOf(
                            "userId" to uid,
                            "rangerId" to chest.shardTargetId,
                            "unlocked" to false,
                            "shards" to chest.shardAmount.toLong(),
                            "level" to 1L,
                            "stars" to 1L,
                            "prestigeLevel" to 0L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }
            batch.commit().await()
            val shardName = if (chest.isZordShard) {
                GameCatalog.getZord(chest.shardTargetId)?.name
            } else {
                GameCatalog.getRanger(chest.shardTargetId)?.name
            }
            val shardNote = if (chest.shardAmount > 0 && shardName != null) " & +${chest.shardAmount} $shardName Shards" else ""
            Result.success("${chest.title} Claimed! +${chest.powerCoins} Coins, +${chest.morphinCrystals} Crystals$shardNote")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimAllChapterStarChests(
        profile: PlayerProfile,
        chapterId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val chapter = CampaignCatalog.findChapterById(chapterId)
            ?: return Result.failure(IllegalArgumentException("Unknown campaign chapter"))
        val earnedStars = CampaignCatalog.chapterEarnedStars(chapter, profile.missionStars)
        val claimable = chapter.starChests.filter { chest ->
            chest.id !in profile.claimedChapterChests && earnedStars >= chest.requiredStars
        }
        if (claimable.isEmpty()) {
            return Result.failure(IllegalStateException("No unlocked unclaimed Star Chests in ${chapter.title}."))
        }

        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            var totalCoins = 0L
            var totalCrystals = 0L
            var totalKeys = 0L
            var totalAlloys = 0L
            var totalShards = 0
            val rangerShards = mutableMapOf<String, Int>()
            val zordShards = mutableMapOf<String, Int>()
            claimable.forEach { chest ->
                totalCoins += chest.powerCoins
                totalCrystals += chest.morphinCrystals
                totalKeys += chest.supplyKeys
                totalAlloys += chest.zordAlloys
                if (chest.shardAmount > 0 && chest.shardTargetId.isNotBlank()) {
                    totalShards += chest.shardAmount
                    if (chest.isZordShard) {
                        zordShards[chest.shardTargetId] = (zordShards[chest.shardTargetId] ?: 0) + chest.shardAmount
                    } else {
                        rangerShards[chest.shardTargetId] = (rangerShards[chest.shardTargetId] ?: 0) + chest.shardAmount
                    }
                }
            }
            batch.update(
                userRef,
                mapOf(
                    "claimedChapterChests" to (profile.claimedChapterChests + claimable.map { it.id }).distinct(),
                    "powerCoins" to profile.powerCoins + totalCoins,
                    "morphinCrystals" to profile.morphinCrystals + totalCrystals,
                    "supplyKeys" to profile.supplyKeys + totalKeys,
                    "zordAlloys" to profile.zordAlloys + totalAlloys,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            zordShards.forEach { (zordId, amt) ->
                val targetRef = userRef.collection("zords").document(zordId)
                val targetSnap = targetRef.get().await()
                if (targetSnap.exists()) {
                    batch.update(
                        targetRef,
                        mapOf(
                            "shards" to FieldValue.increment(amt.toLong()),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                } else {
                    batch.set(
                        targetRef,
                        mapOf(
                            "userId" to uid,
                            "zordId" to zordId,
                            "unlocked" to false,
                            "shards" to amt.toLong(),
                            "level" to 1L,
                            "reactorTier" to 1L,
                            "chassisTier" to 1L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }
            rangerShards.forEach { (rangerId, amt) ->
                val targetRef = userRef.collection("rangers").document(rangerId)
                val targetSnap = targetRef.get().await()
                if (targetSnap.exists()) {
                    batch.update(
                        targetRef,
                        mapOf(
                            "shards" to FieldValue.increment(amt.toLong()),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                } else {
                    batch.set(
                        targetRef,
                        mapOf(
                            "userId" to uid,
                            "rangerId" to rangerId,
                            "unlocked" to false,
                            "shards" to amt.toLong(),
                            "level" to 1L,
                            "stars" to 1L,
                            "prestigeLevel" to 0L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }
            batch.commit().await()
            val parts = buildList {
                if (totalCoins > 0L) add("+$totalCoins Coins")
                if (totalCrystals > 0L) add("+$totalCrystals Crystals")
                if (totalKeys > 0L) add("+$totalKeys Keys")
                if (totalAlloys > 0L) add("+$totalAlloys Zord Alloys")
                if (totalShards > 0) add("+$totalShards Shards")
            }
            Result.success("Claimed ${claimable.size} ${chapter.title} Chest(s): ${parts.joinToString(" • ")}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimDailyMission(
        profile: PlayerProfile,
        missionId: String,
        todayKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val status = DailyMissionCatalog.evaluateDailyMissions(profile, todayKey)
            .find { it.mission.id == missionId }
            ?: return Result.failure(IllegalArgumentException("Daily mission is not active today."))
        if (status.isClaimed) {
            return Result.failure(IllegalStateException("Daily mission already claimed today!"))
        }
        if (!status.isCompleted) {
            return Result.failure(IllegalStateException("Progress ${status.currentCount}/${status.targetCount} — complete the objective first!"))
        }

        val def = status.mission
        val existingClaimed = if (profile.dailyResetKey == todayKey) profile.claimedDailyMissionIds else emptyList()
        val existingProgress = if (profile.dailyResetKey == todayKey) profile.dailyProgress else emptyMap()
        val userRef = db.collection("users").document(uid)
        return try {
            val updates = mutableMapOf<String, Any>(
                "dailyResetKey" to todayKey,
                "dailyProgress" to existingProgress,
                "claimedDailyMissionIds" to (existingClaimed + def.id).distinct(),
                "upgradeCores" to profile.upgradeCores + def.upgradeCoresReward,
                "zordAlloys" to profile.zordAlloys + def.zordAlloysReward,
                "powerCoins" to profile.powerCoins + def.powerCoinsReward,
                "supplyKeys" to profile.supplyKeys + def.supplyKeysReward,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            updates.putAll(buildActivePassXpUpdates(profile, def.passXpReward))
            userRef.update(updates).await()
            Result.success(
                "Daily Cleared! +${def.passXpReward} Pass XP, +${def.upgradeCoresReward} Cores & +${def.zordAlloysReward} Alloys",
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimDailyBonusCrate(
        profile: PlayerProfile,
        todayKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val status = DailyMissionCatalog.evaluateBonusCrate(profile, todayKey)
        if (status.isClaimed) {
            return Result.failure(IllegalStateException("Daily Bonus Crate already claimed today!"))
        }
        if (!status.isUnlocked) {
            return Result.failure(IllegalStateException("Claim ${status.requiredClaims} Daily Missions today to unlock the Bonus Crate!"))
        }

        val crate = status.crate
        val existingClaimed = if (profile.dailyResetKey == todayKey) profile.claimedDailyMissionIds else emptyList()
        val existingProgress = if (profile.dailyResetKey == todayKey) profile.dailyProgress else emptyMap()
        val userRef = db.collection("users").document(uid)
        return try {
            val updates = mutableMapOf<String, Any>(
                "dailyResetKey" to todayKey,
                "dailyProgress" to existingProgress,
                "claimedDailyMissionIds" to (existingClaimed + crate.id).distinct(),
                "upgradeCores" to profile.upgradeCores + crate.upgradeCoresReward,
                "zordAlloys" to profile.zordAlloys + crate.zordAlloysReward,
                "powerCoins" to profile.powerCoins + crate.powerCoinsReward,
                "supplyKeys" to profile.supplyKeys + crate.supplyKeysReward,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            updates.putAll(buildActivePassXpUpdates(profile, crate.passXpReward))
            userRef.update(updates).await()
            Result.success(
                "Daily Bonus Crate Claimed! +${crate.passXpReward} Pass XP, +${crate.upgradeCoresReward} Cores & +${crate.zordAlloysReward} Alloys!",
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimAllDailyRewards(
        profile: PlayerProfile,
        todayKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val missionStatuses = DailyMissionCatalog.evaluateDailyMissions(profile, todayKey)
        val claimableMissions = missionStatuses.filter { it.isCompleted && !it.isClaimed }
        val existingClaimed = if (profile.dailyResetKey == todayKey) profile.claimedDailyMissionIds else emptyList()
        val existingProgress = if (profile.dailyResetKey == todayKey) profile.dailyProgress else emptyMap()
        val updatedClaimed = (existingClaimed + claimableMissions.map { it.mission.id }).distinct().toMutableList()
        val tempProfileForCrate = profile.copy(
            dailyResetKey = todayKey,
            dailyProgress = existingProgress,
            claimedDailyMissionIds = updatedClaimed,
        )
        val bonusStatus = DailyMissionCatalog.evaluateBonusCrate(tempProfileForCrate, todayKey)
        val claimBonusCrate = bonusStatus.isUnlocked && !bonusStatus.isClaimed
        if (claimableMissions.isEmpty() && !claimBonusCrate) {
            return Result.failure(IllegalStateException("No completed unclaimed Daily Rewards available."))
        }

        var totalPassXp = 0
        var totalCores = 0L
        var totalAlloys = 0L
        var totalCoins = 0L
        var totalKeys = 0L
        claimableMissions.forEach { st ->
            totalPassXp += st.mission.passXpReward
            totalCores += st.mission.upgradeCoresReward
            totalAlloys += st.mission.zordAlloysReward
            totalCoins += st.mission.powerCoinsReward
            totalKeys += st.mission.supplyKeysReward
        }
        if (claimBonusCrate) {
            val crate = bonusStatus.crate
            updatedClaimed += crate.id
            totalPassXp += crate.passXpReward
            totalCores += crate.upgradeCoresReward
            totalAlloys += crate.zordAlloysReward
            totalCoins += crate.powerCoinsReward
            totalKeys += crate.supplyKeysReward
        }
        val userRef = db.collection("users").document(uid)
        return try {
            val updates = mutableMapOf<String, Any>(
                "dailyResetKey" to todayKey,
                "dailyProgress" to existingProgress,
                "claimedDailyMissionIds" to updatedClaimed.distinct(),
                "upgradeCores" to profile.upgradeCores + totalCores,
                "zordAlloys" to profile.zordAlloys + totalAlloys,
                "powerCoins" to profile.powerCoins + totalCoins,
                "supplyKeys" to profile.supplyKeys + totalKeys,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            updates.putAll(buildActivePassXpUpdates(profile, totalPassXp))
            userRef.update(updates).await()
            val countLabel = buildList {
                if (claimableMissions.isNotEmpty()) add("${claimableMissions.size} Daily Mission(s)")
                if (claimBonusCrate) add("Bonus Crate")
            }.joinToString(" + ")
            Result.success("Claimed $countLabel! +$totalPassXp Pass XP, +$totalCores Cores, +$totalAlloys Alloys")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun recordPvpResult(
        profile: PlayerProfile,
        opponentName: String,
        opponentRating: Long,
        victory: Boolean,
        zordUsedId: String,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val delta = if (victory) 28L else -12L
        val newRating = max(100L, profile.pvpRating + delta)
        val newWins = if (victory) profile.pvpWins + 1L else profile.pvpWins
        val coinsReward = if (victory) 240L else 90L
        val crystalsReward = if (victory) 25L else 5L
        val passXpGain = if (victory) 35L else 15L

        val userRef = db.collection("users").document(uid)
        val logRef = userRef.collection("pvp_logs").document()
        return try {
            val batch = db.batch()
            val pvpUserUpdates = mutableMapOf<String, Any>(
                "pvpRating" to newRating,
                "pvpWins" to newWins,
                "powerCoins" to profile.powerCoins + coinsReward,
                "morphinCrystals" to profile.morphinCrystals + crystalsReward,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            pvpUserUpdates.putAll(buildActivePassXpUpdates(profile, passXpGain.toInt()))
            pvpUserUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.PVP_MATCH to 1L)))
            if (victory) {
                com.example.model.TerraVentureCatalog.applyMasterXp(
                    profile,
                    com.example.model.TerraVentureCatalog.PVP_VICTORY_MASTER_XP,
                )?.let { mOut ->
                    pvpUserUpdates["masterLevels"] = mOut.newLevelsMap
                    pvpUserUpdates["masterXp"] = mOut.newXpMap
                    pvpUserUpdates["completedMasterIds"] = mOut.newCompletedIds
                }
            }
            batch.update(userRef, pvpUserUpdates)
            batch.set(
                logRef,
                mapOf(
                    "userId" to uid,
                    "opponentName" to opponentName.take(40).ifBlank { "Grid Rival" },
                    "opponentRating" to max(0L, opponentRating),
                    "victory" to victory,
                    "ratingDelta" to delta,
                    "zordUsedId" to zordUsedId,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, logRef.path)
            Result.failure(e)
        }
    }

    data class LootRewardItem(
        val category: String,
        val label: String,
        val amountText: String,
        val rarity: String,
    )

    data class LootBoxOutcome(
        val podName: String,
        val targetName: String,
        val isZord: Boolean,
        val shardsGranted: Int,
        val bonusCores: Int,
        val bonusAlloys: Int,
        val bonusCoins: Int,
        val seasonLabel: String = "",
        val colorCrystalSummary: String = "",
        val zordTargetName: String? = null,
        val zordShardsGranted: Int = 0,
        val weaponUpgradeSummary: String = "",
        val rewards: List<LootRewardItem> = emptyList(),
        val bonusGridCreds: Int = 0,
    )

    override suspend fun openSupplyPod(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        isMegaPod: Boolean,
    ): Result<LootBoxOutcome> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val keyCost = if (isMegaPod) 0L else 1L
        val crystalCost = if (isMegaPod) 60L else 0L
        if (!isMegaPod && profile.supplyKeys < keyCost) {
            return Result.failure(IllegalStateException("Not enough Supply Keys! Earn keys from Missions or Morphin Pass."))
        }
        if (isMegaPod && profile.morphinCrystals < crystalCost) {
            return Result.failure(IllegalStateException("Need 60 Morphin Crystals for a Mega-Grid Pod!"))
        }

        val userRef = db.collection("users").document(uid)
        return try {
            val rollZord = (0..99).random() < if (isMegaPod) 38 else 25
            val batch = db.batch()

            // Strictly 3 rewards per Loot Pod opening while preserving the full existing pool:
            // Reward 1 = Ranger or Zord Shards; Rewards 2 & 3 = 2 distinct draws from {Power Coins, Upgrade Cores, XAZord Crystals, Grid Creds}.
            val secondaryDraws = listOf("COINS", "CORES", "XAZORD", "GRID_CREDS").shuffled().take(2).toSet()
            val cores = if ("CORES" in secondaryDraws) {
                if (isMegaPod) (4..7).random() else (1..3).random()
            } else 0
            val alloys = if ("XAZORD" in secondaryDraws) {
                if (isMegaPod) (3..6).random() else (1..2).random()
            } else 0
            val coins = if ("COINS" in secondaryDraws) {
                if (isMegaPod) (180..320).random() else (80..150).random()
            } else 0
            val gridCreds = if ("GRID_CREDS" in secondaryDraws) {
                if (isMegaPod) (40..75).random() else (15..35).random()
            } else 0

            val podUserUpdates = mutableMapOf<String, Any>(
                "supplyKeys" to max(0L, profile.supplyKeys - keyCost),
                "morphinCrystals" to max(0L, profile.morphinCrystals - crystalCost),
                "upgradeCores" to profile.upgradeCores + cores,
                "zordAlloys" to profile.zordAlloys + alloys,
                "powerCoins" to profile.powerCoins + coins,
                "gridCreds" to profile.gridCreds + gridCreds,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            podUserUpdates.putAll(buildActivePassXpUpdates(profile, if (isMegaPod) 18 else 8))
            podUserUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.HANGAR_ACTION to 1L)))
            batch.update(userRef, podUserUpdates)

            val rewardItems = mutableListOf<LootRewardItem>()
            val targetName: String
            val shardsGranted: Int
            if (rollZord) {
                val eligibleZords = GameCatalog.zords.filter { LootPodEligibilityPolicy.isZordShardEligibleForLootPods(it.id) }
                val zord = (eligibleZords.ifEmpty { listOf(GameCatalog.zords.first()) }).random()
                val shards = if (isMegaPod) (10..18).random() else (5..10).random()
                targetName = zord.name
                shardsGranted = shards
                rewardItems += LootRewardItem(
                    category = "ZORD_SHARDS",
                    label = "${zord.name} Shards",
                    amountText = "+$shards Shards",
                    rarity = if (isMegaPod) "EPIC" else "RARE",
                )
                val current = ownedZords.find { it.zordId == zord.id }
                val zordRef = userRef.collection("zords").document(zord.id)
                if (current != null) {
                    batch.update(
                        zordRef,
                        mapOf(
                            "shards" to current.shards + shards,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                } else {
                    batch.set(
                        zordRef,
                        mapOf(
                            "userId" to uid,
                            "zordId" to zord.id,
                            "unlocked" to false,
                            "shards" to shards.toLong(),
                            "level" to 1L,
                            "reactorTier" to 1L,
                            "chassisTier" to 1L,
                            "passiveRanks" to emptyMap<String, Long>(),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            } else {
                val eligibleRangers = LootPodEligibilityPolicy.allEligibleRangers()
                val ranger = eligibleRangers.random()
                val shards = if (isMegaPod) (10..16).random() else (5..9).random()
                targetName = ranger.name
                shardsGranted = shards
                rewardItems += LootRewardItem(
                    category = "RANGER_SHARDS",
                    label = "${ranger.name} Shards",
                    amountText = "+$shards Shards",
                    rarity = if (isMegaPod) "EPIC" else "RARE",
                )
                val current = ownedRangers.find { it.rangerId == ranger.id }
                val rangerRef = userRef.collection("rangers").document(ranger.id)
                if (current != null) {
                    batch.update(
                        rangerRef,
                        mapOf(
                            "shards" to current.shards + shards,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                } else {
                    batch.set(
                        rangerRef,
                        mapOf(
                            "userId" to uid,
                            "rangerId" to ranger.id,
                            "unlocked" to false,
                            "shards" to shards.toLong(),
                            "level" to 1L,
                            "stars" to 1L,
                            "prestigeLevel" to 0L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }

            if (coins > 0) {
                rewardItems += LootRewardItem("POWER_COINS", "Power Coins", "+$coins", "COMMON")
            }
            if (cores > 0) {
                rewardItems += LootRewardItem("UPGRADE_CORES", "Upgrade Cores", "+$cores", "UNCOMMON")
            }
            if (alloys > 0) {
                rewardItems += LootRewardItem("XAZORD_CRYSTALS", "Zord Alloys", "+$alloys", "UNCOMMON")
            }
            if (gridCreds > 0) {
                rewardItems += LootRewardItem("GRID_CREDS", "Grid Creds", "+$gridCreds", "RARE")
            }

            val outcome = LootBoxOutcome(
                podName = if (isMegaPod) "Mega-Grid Pod" else "Morphin Supply Pod",
                targetName = targetName,
                isZord = rollZord,
                shardsGranted = shardsGranted,
                bonusCores = cores,
                bonusAlloys = alloys,
                bonusCoins = coins,
                rewards = rewardItems.take(3),
                bonusGridCreds = gridCreds,
            )

            batch.commit().await()
            Result.success(outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    private fun pickWeightedDistinctCategories(
        weightedPool: List<Pair<String, Int>>,
        count: Int,
    ): List<String> {
        val remaining = weightedPool.toMutableList()
        val chosen = mutableListOf<String>()
        repeat(count.coerceAtMost(remaining.size)) {
            val totalWeight = remaining.sumOf { it.second }.coerceAtLeast(1)
            var roll = (0 until totalWeight).random()
            var selectedIdx = 0
            for (i in remaining.indices) {
                roll -= remaining[i].second
                if (roll < 0) {
                    selectedIdx = i
                    break
                }
            }
            chosen += remaining.removeAt(selectedIdx).first
        }
        return chosen
    }

    override suspend fun openSeasonalSupplyPod(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        season: RangerSeason,
        useCrystals: Boolean,
    ): Result<LootBoxOutcome> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val pod = SeasonalPodCatalog.podDefinitionFor(season)
        if (!pod.enabled || !SeasonalPodCatalog.isPodEnabled(season)) {
            return Result.failure(IllegalStateException("${pod.name} is currently unavailable."))
        }
        val keyCost = if (useCrystals) 0L else pod.keyCost
        val crystalCost = if (useCrystals) pod.crystalCost else 0L
        if (!useCrystals && profile.supplyKeys < keyCost) {
            return Result.failure(IllegalStateException("Need ${pod.keyCost} Supply Key for ${pod.name}!"))
        }
        if (useCrystals && profile.morphinCrystals < crystalCost) {
            return Result.failure(IllegalStateException("Need ${pod.crystalCost} Morphin Crystals for ${pod.name}!"))
        }

        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            val eligibleRangers = SeasonalPodCatalog.eligibleRangersFor(season, ownedRangers)
            if (eligibleRangers.isEmpty()) {
                return Result.failure(IllegalStateException("No eligible Rangers are available in ${pod.name}."))
            }
            val ranger = eligibleRangers.random()
            val seasonZordCandidates = SeasonalPodCatalog.eligibleZordShardIdsForSeason(season)
                .mapNotNull { GameCatalog.getZord(it) }
                .filter { LootPodEligibilityPolicy.isZordShardEligibleForLootPods(it.id) }
            val zord = seasonZordCandidates.randomOrNull()
                ?: GameCatalog.getZord(pod.signatureZordId)
                    ?.takeIf { LootPodEligibilityPolicy.isZordShardEligibleForLootPods(it.id) }

            // Strictly 3 rewards per Seasonal Loot Pod opening, sampled from the ENTIRE existing seasonal pool
            // preserving all reward definitions, rarity tiers, and drop probabilities.
            val primaryPool = buildList {
                add("RANGER_SHARDS" to 72)
                if (zord != null) add("ZORD_SHARDS" to 28)
            }
            val slot1 = pickWeightedDistinctCategories(primaryPool, 1).first()
            val secondaryPool = buildList {
                if (slot1 != "RANGER_SHARDS") add("RANGER_SHARDS" to 20)
                if (zord != null && slot1 != "ZORD_SHARDS") add("ZORD_SHARDS" to 22)
                add("COLOR_CRYSTALS" to 28)
                add("WEAPON_UPGRADE" to if (useCrystals) 24 else 16)
                add("POWER_COINS" to 26)
                add("UPGRADE_CORES" to 18)
                add("XAZORD_CRYSTALS" to 20)
                add("GRID_CREDS" to 22)
            }
            val selectedCategories = (listOf(slot1) + pickWeightedDistinctCategories(secondaryPool, 2)).toSet()

            var rangerShards = 0
            var zordShards = 0
            var coins = 0
            var cores = 0
            var alloys = 0
            var gridCreds = 0
            var crystalSummary = ""
            var weaponSummary = ""
            var weaponUpgradedRangerId: String? = null
            val nextGems = profile.colorGems.toMutableMap()
            val rewardItems = mutableListOf<LootRewardItem>()

            if ("RANGER_SHARDS" in selectedCategories) {
                rangerShards = if (useCrystals) (9..14).random() else (5..9).random()
                rewardItems += LootRewardItem(
                    category = "RANGER_SHARDS",
                    label = "${ranger.name} Shards",
                    amountText = "+$rangerShards Shards",
                    rarity = if (useCrystals) "EPIC" else "RARE",
                )
            }

            if ("ZORD_SHARDS" in selectedCategories && zord != null) {
                zordShards = if (useCrystals) (6..10).random() else (3..6).random()
                rewardItems += LootRewardItem(
                    category = "ZORD_SHARDS",
                    label = "${zord.name} Shards",
                    amountText = "+$zordShards Shards",
                    rarity = "RARE",
                )
            }

            if ("COLOR_CRYSTALS" in selectedCategories) {
                val crystalColor = pod.crystalColors.random()
                val crystalTier = if (useCrystals) GemTier.MEDIUM else GemTier.SMALL
                val crystalAmt = if (useCrystals) 3L else 2L
                val cKey = crystalColor.crystalKey(crystalTier)
                nextGems[cKey] = (nextGems[cKey] ?: 0L) + crystalAmt
                crystalSummary = "+$crystalAmt ${crystalColor.label} ${crystalTier.shortLabel} Crystals"
                rewardItems += LootRewardItem(
                    category = "COLOR_CRYSTALS",
                    label = "${crystalColor.label} ${crystalTier.label} Crystals",
                    amountText = "+$crystalAmt",
                    rarity = if (useCrystals) "RARE" else "UNCOMMON",
                )
            }

            if ("WEAPON_UPGRADE" in selectedCategories) {
                val upgradeableWeaponCandidate = eligibleRangers
                    .mapNotNull { def ->
                        val owned = ownedRangers.find { it.rangerId == def.id }
                        if (owned != null && owned.unlocked && owned.weaponRank < SignatureWeaponCatalog.MAX_WEAPON_RANK) {
                            def to owned
                        } else null
                    }
                    .shuffled()
                    .firstOrNull()

                if (upgradeableWeaponCandidate != null) {
                    val (wDef, wOwned) = upgradeableWeaponCandidate
                    val weaponDef = SignatureWeaponCatalog.weaponFor(wDef.id)
                    val nextRank = (wOwned.weaponRank + 1L).coerceAtMost(SignatureWeaponCatalog.MAX_WEAPON_RANK.toLong())
                    weaponUpgradedRangerId = wDef.id
                    if (wDef.id != ranger.id || rangerShards == 0) {
                        batch.update(
                            userRef.collection("rangers").document(wDef.id),
                            mapOf(
                                "weaponRank" to nextRank,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                    weaponSummary = "${weaponDef.name} forged to Rank $nextRank!"
                    rewardItems += LootRewardItem(
                        category = "WEAPON_UPGRADE",
                        label = weaponDef.name,
                        amountText = "Rank $nextRank",
                        rarity = "EPIC",
                    )
                } else {
                    val forgeColor = ranger.gemColor
                    val forgeTier = if (useCrystals) GemTier.LARGE else GemTier.MEDIUM
                    val forgeKey = forgeColor.crystalKey(forgeTier)
                    nextGems[forgeKey] = (nextGems[forgeKey] ?: 0L) + 1L
                    val weaponDef = SignatureWeaponCatalog.weaponFor(ranger.id)
                    weaponSummary = "${weaponDef.name} Forge Cache (+1 ${forgeColor.label} ${forgeTier.shortLabel} Crystal)"
                    rewardItems += LootRewardItem(
                        category = "WEAPON_UPGRADE",
                        label = "${weaponDef.name} Forge Cache",
                        amountText = "+1 ${forgeColor.label} ${forgeTier.shortLabel}",
                        rarity = "RARE",
                    )
                }
            }

            if ("POWER_COINS" in selectedCategories) {
                coins = if (useCrystals) (200..340).random() else (110..185).random()
                rewardItems += LootRewardItem("POWER_COINS", "Power Coins", "+$coins", "COMMON")
            }

            if ("UPGRADE_CORES" in selectedCategories) {
                cores = if (useCrystals) (3..6).random() else (1..3).random()
                rewardItems += LootRewardItem("UPGRADE_CORES", "Upgrade Cores", "+$cores", "UNCOMMON")
            }

            if ("XAZORD_CRYSTALS" in selectedCategories) {
                alloys = if (useCrystals) (3..5).random() else (1..2).random()
                rewardItems += LootRewardItem("XAZORD_CRYSTALS", "Zord Alloys", "+$alloys", "UNCOMMON")
            }

            if ("GRID_CREDS" in selectedCategories) {
                gridCreds = if (useCrystals) (45..80).random() else (20..40).random()
                rewardItems += LootRewardItem("GRID_CREDS", "Grid Creds", "+$gridCreds", "RARE")
            }

            // Persist Season Ranger shards (plus weapon rank if rolled on the same Ranger)
            if (rangerShards > 0) {
                val existingRanger = ownedRangers.find { it.rangerId == ranger.id }
                val rangerRef = userRef.collection("rangers").document(ranger.id)
                if (existingRanger != null) {
                    val rUpdates = mutableMapOf<String, Any>(
                        "shards" to existingRanger.shards + rangerShards,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    if (weaponUpgradedRangerId == ranger.id) {
                        rUpdates["weaponRank"] = (existingRanger.weaponRank + 1L).coerceAtMost(SignatureWeaponCatalog.MAX_WEAPON_RANK.toLong())
                    }
                    batch.update(rangerRef, rUpdates)
                } else {
                    batch.set(
                        rangerRef,
                        mapOf(
                            "userId" to uid,
                            "rangerId" to ranger.id,
                            "unlocked" to false,
                            "shards" to rangerShards.toLong(),
                            "level" to 1L,
                            "stars" to 1L,
                            "prestigeLevel" to 0L,
                            "moveRanks" to emptyMap<String, Long>(),
                            "weaponRank" to 1L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }

            // Persist Signature Zord shards if rolled
            if (zordShards > 0 && zord != null) {
                val existingZord = ownedZords.find { it.zordId == zord.id }
                val zordRef = userRef.collection("zords").document(zord.id)
                if (existingZord != null) {
                    batch.update(
                        zordRef,
                        mapOf(
                            "shards" to existingZord.shards + zordShards,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                } else {
                    batch.set(
                        zordRef,
                        mapOf(
                            "userId" to uid,
                            "zordId" to zord.id,
                            "unlocked" to false,
                            "shards" to zordShards.toLong(),
                            "level" to 1L,
                            "reactorTier" to 1L,
                            "chassisTier" to 1L,
                            "passiveRanks" to emptyMap<String, Long>(),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }

            val userUpdates = mutableMapOf<String, Any>(
                "supplyKeys" to max(0L, profile.supplyKeys - keyCost),
                "morphinCrystals" to max(0L, profile.morphinCrystals - crystalCost),
                "upgradeCores" to profile.upgradeCores + cores,
                "zordAlloys" to profile.zordAlloys + alloys,
                "powerCoins" to profile.powerCoins + coins,
                "gridCreds" to profile.gridCreds + gridCreds,
                "colorGems" to nextGems,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userUpdates.putAll(buildActivePassXpUpdates(profile, if (useCrystals) 20 else 10))
            userUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.HANGAR_ACTION to 1L)))
            batch.update(userRef, userUpdates)
            batch.commit().await()

            val primaryIsZord = rangerShards == 0 && zordShards > 0 && zord != null
            Result.success(
                LootBoxOutcome(
                    podName = pod.name,
                    targetName = if (primaryIsZord) zord!!.name else ranger.name,
                    isZord = primaryIsZord,
                    shardsGranted = if (primaryIsZord) zordShards else rangerShards,
                    bonusCores = cores,
                    bonusAlloys = alloys,
                    bonusCoins = coins,
                    seasonLabel = season.label,
                    colorCrystalSummary = crystalSummary,
                    zordTargetName = if (zordShards > 0 && zord != null) zord.name else null,
                    zordShardsGranted = zordShards,
                    weaponUpgradeSummary = weaponSummary,
                    rewards = rewardItems.take(3),
                    bonusGridCreds = gridCreds,
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun unlockOrStarUpRanger(profile: PlayerProfile, owned: OwnedRanger, unlockShardsCost: Int): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val rangerRef = userRef.collection("rangers").document(owned.rangerId)
        return try {
            if (!owned.unlocked) {
                if (EarthPrimeCampaignCatalog.isAct3ReservedRanger(owned.rangerId)) {
                    return Result.failure(IllegalStateException("Reserved for Campaign Act III — not earnable elsewhere."))
                }
                com.example.model.TerraVentureCatalog.exclusiveMasterSourceForRanger(owned.rangerId)?.let { src ->
                    return Result.failure(IllegalStateException("Exclusive to ${src.master.masterName} in Terra Venture (unlocks at Master Level ${src.reward.requiredLevel})."))
                }
                if (owned.shards < unlockShardsCost) {
                    return Result.failure(IllegalStateException("Need $unlockShardsCost shards to unlock!"))
                }
                rangerRef.update(
                    mapOf(
                        "unlocked" to true,
                        "shards" to owned.shards - unlockShardsCost,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                val tierCost = RangerStarAndPrestigeCatalog.nextStarUpgradeCost(owned)
                    ?: return Result.failure(
                        IllegalStateException("Max ${RangerStarAndPrestigeCatalog.MAX_STARS}-Star Rank reached!"),
                    )
                if (owned.shards < tierCost.requiredShards) {
                    return Result.failure(
                        IllegalStateException("Need ${tierCost.requiredShards} shards to promote to ${tierCost.toStars}★!"),
                    )
                }
                if (profile.powerCoins < tierCost.requiredCoins) {
                    return Result.failure(
                        IllegalStateException("Need ${tierCost.requiredCoins} Power Coins to promote!"),
                    )
                }
                val batch = db.batch()
                batch.update(
                    rangerRef,
                    mapOf(
                        "stars" to tierCost.toStars.toLong(),
                        "shards" to owned.shards - tierCost.requiredShards,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                batch.update(
                    userRef,
                    mapOf(
                        "powerCoins" to profile.powerCoins - tierCost.requiredCoins,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, rangerRef.path)
            Result.failure(e)
        }
    }

    override suspend fun upgradeRangerMove(
        profile: PlayerProfile,
        owned: OwnedRanger,
        moveSlot: Int,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val rangerRef = userRef.collection("rangers").document(owned.rangerId)
        return try {
            if (!owned.unlocked) return Result.failure(IllegalStateException("Unlock Ranger first!"))
            val rangerDef = GameCatalog.getRanger(owned.rangerId)
                ?: return Result.failure(IllegalArgumentException("Unknown Ranger."))
            val moveDef = rangerDef.moves.getOrNull(moveSlot)
                ?: return Result.failure(IllegalArgumentException("Invalid move slot."))
            if (owned.stars < moveDef.unlockStars) {
                return Result.failure(
                    IllegalStateException("Promote ${rangerDef.name} to ${moveDef.unlockStars}★ to unlock ${moveDef.name}!"),
                )
            }
            val currentRank = (owned.moveRanks[moveSlot.toString()] ?: 1L).toInt().coerceIn(1, MoveProgressionCatalog.MAX_MOVE_RANK)
            val cost = MoveProgressionCatalog.costForNextRank(currentRank)
                ?: return Result.failure(IllegalStateException("${moveDef.name} is already at MAX Rank ${MoveProgressionCatalog.MAX_MOVE_RANK}!"))
            val gemKey = rangerDef.gemColor.crystalKey(cost.gemTier)
            val ownedGems = profile.colorGems[gemKey] ?: 0L
            if (profile.powerCoins < cost.powerCoins) {
                return Result.failure(IllegalStateException("Need ${cost.powerCoins} Power Coins to rank up ${moveDef.name}!"))
            }
            if (ownedGems < cost.gemAmount) {
                return Result.failure(
                    IllegalStateException(
                        "Need ${cost.gemAmount} ${rangerDef.gemColor.label} ${cost.gemTier.label} Crystals (have $ownedGems). Farm them in Events!",
                    ),
                )
            }
            val nextGems = profile.colorGems.toMutableMap()
            nextGems[gemKey] = max(0L, ownedGems - cost.gemAmount)
            val nextRank = currentRank + 1
            val nextMoveRanks = owned.moveRanks.toMutableMap()
            nextMoveRanks[moveSlot.toString()] = nextRank.toLong()

            val batch = db.batch()
            batch.update(
                rangerRef,
                mapOf(
                    "moveRanks" to nextMoveRanks,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val userUpdates = mutableMapOf<String, Any>(
                "powerCoins" to profile.powerCoins - cost.powerCoins,
                "colorGems" to nextGems,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.HANGAR_ACTION to 1L)))
            batch.update(userRef, userUpdates)
            batch.commit().await()
            Result.success("${moveDef.name} ranked up to Rank $nextRank!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, rangerRef.path)
            Result.failure(e)
        }
    }

    override suspend fun upgradeRangerWeapon(
        profile: PlayerProfile,
        owned: OwnedRanger,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val rangerRef = userRef.collection("rangers").document(owned.rangerId)
        return try {
            if (!owned.unlocked) return Result.failure(IllegalStateException("Unlock Ranger first!"))
            val rangerDef = GameCatalog.getRanger(owned.rangerId)
                ?: return Result.failure(IllegalArgumentException("Unknown Ranger."))
            val weaponDef = SignatureWeaponCatalog.weaponFor(owned.rangerId)
            val currentRank = owned.weaponRank.toInt().coerceIn(1, SignatureWeaponCatalog.MAX_WEAPON_RANK)
            val cost = SignatureWeaponCatalog.costForNextRank(currentRank)
                ?: return Result.failure(IllegalStateException("${weaponDef.name} is already at MAX Rank ${SignatureWeaponCatalog.MAX_WEAPON_RANK}!"))
            val gemKey = rangerDef.gemColor.crystalKey(cost.gemTier)
            val ownedGems = profile.colorGems[gemKey] ?: 0L
            if (profile.powerCoins < cost.powerCoins) {
                return Result.failure(IllegalStateException("Need ${cost.powerCoins} Power Coins to forge ${weaponDef.name}!"))
            }
            if (ownedGems < cost.gemAmount) {
                return Result.failure(
                    IllegalStateException(
                        "Need ${cost.gemAmount} ${rangerDef.gemColor.label} ${cost.gemTier.label} Crystals (have $ownedGems). Farm them in Events or Seasonal Pods!",
                    ),
                )
            }
            val nextGems = profile.colorGems.toMutableMap()
            nextGems[gemKey] = max(0L, ownedGems - cost.gemAmount)
            val nextRank = currentRank + 1
            val batch = db.batch()
            batch.update(
                rangerRef,
                mapOf(
                    "weaponRank" to nextRank.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val userUpdates = mutableMapOf<String, Any>(
                "powerCoins" to profile.powerCoins - cost.powerCoins,
                "colorGems" to nextGems,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.HANGAR_ACTION to 1L)))
            batch.update(userRef, userUpdates)
            batch.commit().await()
            Result.success("${weaponDef.name} forged to Rank $nextRank!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, rangerRef.path)
            Result.failure(e)
        }
    }

    override suspend fun updateProfileCustomization(
        profile: PlayerProfile,
        titleId: String,
        plateId: String,
        favoriteRangerId: String,
        insigniaId: String,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val cleanTitle = ProfileCatalog.getTitle(titleId).id
        val cleanPlate = ProfileCatalog.getPlate(plateId).id
        val cleanFav = GameCatalog.getRanger(favoriteRangerId)?.id ?: profile.favoriteRangerId.ifBlank { "mmpr_red" }
        val cleanInsignia = if (insigniaId.isBlank()) {
            ""
        } else {
            ProfileCatalog.getInsignia(insigniaId)?.id ?: profile.equippedInsigniaId
        }
        val userRef = db.collection("users").document(uid)
        return try {
            userRef.update(
                mapOf(
                    "equippedTitleId" to cleanTitle,
                    "equippedPlateId" to cleanPlate,
                    "equippedInsigniaId" to cleanInsignia,
                    "favoriteRangerId" to cleanFav,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun trainRangerLevel(profile: PlayerProfile, owned: OwnedRanger): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val rangerRef = userRef.collection("rangers").document(owned.rangerId)
        return try {
            if (!owned.unlocked) return Result.failure(IllegalStateException("Unlock Ranger first!"))
            if (owned.level >= RangerMasteryCatalog.MAX_RANGER_LEVEL.toLong()) {
                return Result.failure(IllegalStateException("Max Level ${RangerMasteryCatalog.MAX_RANGER_LEVEL} reached!"))
            }
            val coinCost = RangerMasteryCatalog.coinCostForNextLevel(owned.level.toInt())
            if (profile.powerCoins < coinCost) {
                return Result.failure(IllegalStateException("Need $coinCost Power Coins to train!"))
            }
            val batch = db.batch()
            batch.update(
                rangerRef,
                mapOf(
                    "level" to owned.level + 1L,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val trainUserUpdates = mutableMapOf<String, Any>(
                "powerCoins" to profile.powerCoins - coinCost,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            trainUserUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.HANGAR_ACTION to 1L)))
            batch.update(userRef, trainUserUpdates)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, rangerRef.path)
            Result.failure(e)
        }
    }

    override suspend fun prestigeRanger(profile: PlayerProfile, owned: OwnedRanger): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val rangerRef = userRef.collection("rangers").document(owned.rangerId)
        return try {
            val rangerName = GameCatalog.getRanger(owned.rangerId)?.name ?: "Ranger"
            if (!RangerStarAndPrestigeCatalog.canPrestige(owned)) {
                return Result.failure(
                    IllegalStateException("Reach ${RangerStarAndPrestigeCatalog.MAX_STARS}★ on $rangerName before activating Prestige!"),
                )
            }
            val coinCost = RangerStarAndPrestigeCatalog.prestigeCostCoins(owned)
            if (profile.powerCoins < coinCost) {
                return Result.failure(
                    IllegalStateException("Need $coinCost Power Coins to Prestige $rangerName!"),
                )
            }
            val nextPrestige = RangerStarAndPrestigeCatalog.effectivePrestige(owned) + 1
            val batch = db.batch()
            batch.update(
                rangerRef,
                mapOf(
                    "stars" to RangerStarAndPrestigeCatalog.MIN_STARS.toLong(),
                    "prestigeLevel" to nextPrestige.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val userUpdates = mutableMapOf<String, Any>(
                "powerCoins" to max(0L, profile.powerCoins - coinCost),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.HANGAR_ACTION to 1L)))
            batch.update(userRef, userUpdates)
            batch.commit().await()
            val badge = RangerStarAndPrestigeCatalog.prestigeBadgeText(nextPrestige)
            Result.success("$rangerName ascended to $badge! Stars reset to 1★ with permanent Prestige stat scaling!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, rangerRef.path)
            Result.failure(e)
        }
    }

    override suspend fun unlockOrUpgradeZord(
        profile: PlayerProfile,
        owned: OwnedZord,
        unlockShardsCost: Int,
        mode: String, // "unlock", "level", "reactor", "chassis"
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val zordRef = userRef.collection("zords").document(owned.zordId)
        return try {
            val batch = db.batch()
            when (mode) {
                "unlock" -> {
                    if (EarthPrimeCampaignCatalog.isAct3ReservedZord(owned.zordId)) {
                        return Result.failure(IllegalStateException("Reserved for the Astro Megaship Event (unlocked by completing Campaign Act III)."))
                    }
                    com.example.model.TerraVentureCatalog.exclusiveMasterSourceForZord(owned.zordId)?.let { src ->
                        return Result.failure(IllegalStateException("Exclusive to ${src.master.masterName} in Terra Venture (unlocks at Master Level ${src.reward.requiredLevel})."))
                    }
                    if (owned.shards < unlockShardsCost) {
                        return Result.failure(IllegalStateException("Need $unlockShardsCost Zord Shards to assemble!"))
                    }
                    batch.update(
                        zordRef,
                        mapOf(
                            "unlocked" to true,
                            "shards" to owned.shards - unlockShardsCost,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                "level" -> {
                    val cost = if (!owned.unlocked) null else ZordMasteryCatalog.rankUpgradeCost(owned.level.toInt())
                    if (cost == null) {
                        return Result.failure(IllegalStateException("Zord is locked or already at MAX Rank ${ZordMasteryCatalog.MAX_ZORD_RANK}!"))
                    }
                    if (profile.zordAlloys < cost.xazordCrystals || profile.powerCoins < cost.powerCoins) {
                        return Result.failure(
                            IllegalStateException("Need ${cost.xazordCrystals} Zord Alloys & ${cost.powerCoins} Coins"),
                        )
                    }
                    batch.update(
                        zordRef,
                        mapOf("level" to owned.level + 1L, "updatedAt" to FieldValue.serverTimestamp()),
                    )
                    val zordLvlUpdates = mutableMapOf<String, Any>(
                        "zordAlloys" to profile.zordAlloys - cost.xazordCrystals,
                        "powerCoins" to profile.powerCoins - cost.powerCoins,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    zordLvlUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.HANGAR_ACTION to 1L)))
                    batch.update(userRef, zordLvlUpdates)
                }
                else -> {
                    val upgradeKind = ZordUpgradeKind.entries.find { it.modeKey == mode } ?: ZordUpgradeKind.CHASSIS_ARMOR
                    val zordDef = GameCatalog.getZord(owned.zordId)
                        ?: return Result.failure(IllegalArgumentException("Unknown Zord"))
                    val preview = ZordMaterialCatalog.buildUpgradePreview(
                        def = zordDef,
                        owned = owned,
                        profile = profile,
                        squadIds = profile.squadIds,
                        kind = upgradeKind,
                    )
                    if (!preview.available) {
                        return Result.failure(IllegalStateException(preview.reasonIfUnavailable ?: "Upgrade unavailable"))
                    }
                    if (!preview.canAfford) {
                        val missingParts = buildList {
                            if (profile.powerCoins < preview.requiredCoins) add("${preview.requiredCoins} Coins")
                            if (profile.upgradeCores < preview.requiredCores) add("${preview.requiredCores} Cores")
                            preview.requiredMaterials.forEach { (mat, req) ->
                                if ((preview.ownedMaterials[mat] ?: 0L) < req) add("$req ${mat.code}")
                            }
                        }
                        return Result.failure(IllegalStateException("Need ${missingParts.joinToString(" + ")}"))
                    }

                    val zordPatch = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
                    when (upgradeKind) {
                        ZordUpgradeKind.REACTOR_OVERCLOCK -> zordPatch["reactorTier"] = owned.reactorTier + 1L
                        ZordUpgradeKind.CHASSIS_ARMOR -> zordPatch["chassisTier"] = owned.chassisTier + 1L
                        ZordUpgradeKind.INFUSE_X -> {
                            val next = owned.passiveRanks.toMutableMap()
                            val cur = ZordMaterialCatalog.infusionCount(owned, ZordMaterialId.X)
                            next["inf_x"] = (cur + 1).toLong()
                            zordPatch["passiveRanks"] = next
                        }
                        ZordUpgradeKind.INFUSE_Y -> {
                            val next = owned.passiveRanks.toMutableMap()
                            val cur = ZordMaterialCatalog.infusionCount(owned, ZordMaterialId.Y)
                            next["inf_y"] = (cur + 1).toLong()
                            zordPatch["passiveRanks"] = next
                        }
                        ZordUpgradeKind.INFUSE_Z -> {
                            val next = owned.passiveRanks.toMutableMap()
                            val cur = ZordMaterialCatalog.infusionCount(owned, ZordMaterialId.Z)
                            next["inf_z"] = (cur + 1).toLong()
                            zordPatch["passiveRanks"] = next
                        }
                        ZordUpgradeKind.RANK_UP -> Unit
                    }
                    batch.update(zordRef, zordPatch)

                    val nextMats = profile.zordMaterials.toMutableMap()
                    var nextAlloys = profile.zordAlloys
                    preview.requiredMaterials.forEach { (mat, req) ->
                        if (mat == ZordMaterialId.X_A) {
                            nextAlloys = max(0L, nextAlloys - req)
                        } else {
                            nextMats[mat.key] = max(0L, (nextMats[mat.key] ?: 0L) - req)
                        }
                    }

                    val userUpdates = mutableMapOf<String, Any>(
                        "powerCoins" to max(0L, profile.powerCoins - preview.requiredCoins),
                        "upgradeCores" to max(0L, profile.upgradeCores - preview.requiredCores),
                        "zordAlloys" to nextAlloys,
                        "zordMaterials" to nextMats,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    userUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.HANGAR_ACTION to 1L)))
                    batch.update(userRef, userUpdates)
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, zordRef.path)
            Result.failure(e)
        }
    }

    override suspend fun upgradeZordStar(
        profile: PlayerProfile,
        owned: OwnedZord,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val zordRef = userRef.collection("zords").document(owned.zordId)
        return try {
            if (!owned.unlocked) return Result.failure(IllegalStateException("Unlock or assemble this Zord first!"))
            val cost = ZordStarAndPrestigeCatalog.nextStarUpgradeCost(owned)
                ?: return Result.failure(IllegalStateException("Max ${ZordStarAndPrestigeCatalog.MAX_STARS}★ reached! Ready for Prestige."))
            val zordName = GameCatalog.getZord(owned.zordId)?.name ?: "Zord"
            if (owned.shards < cost.requiredShards) {
                return Result.failure(
                    IllegalStateException("Need ${cost.requiredShards} $zordName Shards to promote to ${cost.toStars}★ (have ${owned.shards})."),
                )
            }
            if (profile.powerCoins < cost.requiredCoins) {
                return Result.failure(
                    IllegalStateException("Need ${cost.requiredCoins} Power Coins to promote $zordName to ${cost.toStars}★!"),
                )
            }
            val batch = db.batch()
            batch.update(
                zordRef,
                mapOf(
                    "stars" to cost.toStars.toLong(),
                    "shards" to max(0L, owned.shards - cost.requiredShards),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val userUpdates = mutableMapOf<String, Any>(
                "powerCoins" to max(0L, profile.powerCoins - cost.requiredCoins),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.HANGAR_ACTION to 1L)))
            batch.update(userRef, userUpdates)
            batch.commit().await()
            Result.success("$zordName promoted to ${cost.toStars}★!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, zordRef.path)
            Result.failure(e)
        }
    }

    override suspend fun prestigeZord(
        profile: PlayerProfile,
        owned: OwnedZord,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val zordRef = userRef.collection("zords").document(owned.zordId)
        return try {
            val zordName = GameCatalog.getZord(owned.zordId)?.name ?: "Zord"
            if (!ZordStarAndPrestigeCatalog.canPrestige(owned)) {
                return Result.failure(
                    IllegalStateException("Reach ${ZordStarAndPrestigeCatalog.MAX_STARS}★ on $zordName before activating Prestige!"),
                )
            }
            val coinCost = ZordStarAndPrestigeCatalog.prestigeCostCoins(owned)
            if (profile.powerCoins < coinCost) {
                return Result.failure(
                    IllegalStateException("Need $coinCost Power Coins to Prestige $zordName!"),
                )
            }
            val nextPrestige = ZordStarAndPrestigeCatalog.effectivePrestige(owned) + 1
            val batch = db.batch()
            batch.update(
                zordRef,
                mapOf(
                    "stars" to ZordStarAndPrestigeCatalog.MIN_STARS.toLong(),
                    "prestigeLevel" to nextPrestige.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val userUpdates = mutableMapOf<String, Any>(
                "powerCoins" to max(0L, profile.powerCoins - coinCost),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.HANGAR_ACTION to 1L)))
            batch.update(userRef, userUpdates)
            batch.commit().await()
            val badge = ZordStarAndPrestigeCatalog.prestigeBadgeText(nextPrestige)
            Result.success("$zordName ascended to $badge! Stars reset to 1★ with permanent Prestige stat scaling!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, zordRef.path)
            Result.failure(e)
        }
    }

    override suspend fun upgradeZordPassive(
        profile: PlayerProfile,
        owned: OwnedZord,
        passiveSlot: Int,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val zordRef = userRef.collection("zords").document(owned.zordId)
        return try {
            if (!owned.unlocked) return Result.failure(IllegalStateException("Assemble this Zord first!"))
            val passiveDef = ZordMasteryCatalog.passivesFor(owned.zordId).getOrNull(passiveSlot)
                ?: return Result.failure(IllegalArgumentException("Invalid Zord passive slot."))
            if (owned.level < passiveDef.unlockRank.toLong()) {
                return Result.failure(
                    IllegalStateException("Reach Zord Rank ${passiveDef.unlockRank} to unlock ${passiveDef.name}!"),
                )
            }
            val currentTier = ZordMasteryCatalog.passiveTier(owned, passiveSlot)
            val cost = ZordMasteryCatalog.passiveUpgradeXazordCost(currentTier)
                ?: return Result.failure(IllegalStateException("${passiveDef.name} is already at MAX Tier ${ZordMasteryCatalog.MAX_PASSIVE_TIER}!"))
            if (profile.zordAlloys < cost) {
                return Result.failure(
                    IllegalStateException("Need $cost Zord Alloys to enhance ${passiveDef.name} (have ${profile.zordAlloys})."),
                )
            }
            val nextTier = currentTier + 1
            val nextPassives = owned.passiveRanks.toMutableMap()
            nextPassives[passiveSlot.toString()] = nextTier.toLong()

            val batch = db.batch()
            batch.update(
                zordRef,
                mapOf(
                    "passiveRanks" to nextPassives,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val userUpdates = mutableMapOf<String, Any>(
                "zordAlloys" to max(0L, profile.zordAlloys - cost),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.HANGAR_ACTION to 1L)))
            batch.update(userRef, userUpdates)
            batch.commit().await()
            Result.success("${passiveDef.name} empowered to Tier $nextTier!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, zordRef.path)
            Result.failure(e)
        }
    }

    override suspend fun upgradeZordComponent(
        profile: PlayerProfile,
        owned: OwnedZord,
        componentId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val zordRef = userRef.collection("zords").document(owned.zordId)
        return try {
            if (!owned.unlocked) return Result.failure(IllegalStateException("Assemble this Zord first!"))
            val preview = ZordComponentCatalog.previewComponentUpgrade(owned.zordId, componentId, owned, profile)
                ?: return Result.failure(IllegalArgumentException("Unknown Zord component."))
            if (preview.isMaxed) {
                return Result.failure(IllegalStateException("${preview.component.name} is already at MAX Level ${preview.component.maxLevel}!"))
            }
            if (!preview.canAfford) {
                val missing = buildList {
                    if (profile.powerCoins < preview.requiredCoins) add("${preview.requiredCoins} Coins")
                    if (profile.upgradeCores < preview.requiredCores) add("${preview.requiredCores} Cores")
                    preview.requiredMaterials.forEach { (mat, req) ->
                        if ((preview.ownedMaterials[mat] ?: 0L) < req) add("$req ${mat.code}")
                    }
                }
                return Result.failure(IllegalStateException("Need ${missing.joinToString(" + ")}"))
            }

            val nextCompLevels = owned.componentLevels.toMutableMap()
            nextCompLevels[componentId] = preview.nextLevel.toLong()

            val nextMats = profile.zordMaterials.toMutableMap()
            var nextAlloys = profile.zordAlloys
            preview.requiredMaterials.forEach { (mat, req) ->
                if (mat == ZordMaterialId.X_A) {
                    nextAlloys = max(0L, nextAlloys - req)
                } else {
                    nextMats[mat.key] = max(0L, (nextMats[mat.key] ?: 0L) - req)
                }
            }

            val batch = db.batch()
            batch.update(
                zordRef,
                mapOf(
                    "componentLevels" to nextCompLevels,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val userUpdates = mutableMapOf<String, Any>(
                "powerCoins" to max(0L, profile.powerCoins - preview.requiredCoins),
                "upgradeCores" to max(0L, profile.upgradeCores - preview.requiredCores),
                "zordAlloys" to nextAlloys,
                "zordMaterials" to nextMats,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.HANGAR_ACTION to 1L)))
            batch.update(userRef, userUpdates)
            batch.commit().await()
            Result.success("${preview.component.name} upgraded to Lv.${preview.nextLevel}!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, zordRef.path)
            Result.failure(e)
        }
    }

    override suspend fun setActiveCombinedZord(
        combinedZordId: String,
        ownedZords: List<OwnedZord>,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            if (combinedZordId.isBlank()) {
                userRef.update(
                    mapOf(
                        "activeCombinedZordId" to "",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
                return Result.success("Switched back to individual Active Zord.")
            }
            val combo = ZordCombinationCatalog.getCombination(combinedZordId)
                ?: return Result.failure(IllegalArgumentException("Unknown Zord Combination."))
            if (!ZordCombinationCatalog.isCombinationEligible(combo, ownedZords)) {
                return Result.failure(
                    IllegalStateException("Both compatible Zords must reach Rank ${combo.requiredRank} to unlock ${combo.name}!"),
                )
            }
            userRef.update(
                mapOf(
                    "activeCombinedZordId" to combo.id,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success("${combo.name} Combined Form engaged for combat!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun setActiveSeasonPass(profile: PlayerProfile, trackId: SeasonPassTrackId): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val nextXpMap = profile.passXpByTrack.toMutableMap()
        if (!nextXpMap.containsKey(SeasonPassTrackId.GENERAL.id)) {
            nextXpMap[SeasonPassTrackId.GENERAL.id] = profile.passXp.coerceAtLeast(0L)
        }
        return try {
            userRef.update(
                mapOf(
                    "activeSeasonPassId" to trackId.id,
                    "passXpByTrack" to nextXpMap,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimFreePassRank(
        profile: PlayerProfile,
        rank: Int,
        trackId: SeasonPassTrackId,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val rankDef = BattlePassCatalog.ranksForTrack(trackId).find { it.rank == rank }
            ?: return Result.failure(IllegalArgumentException("Invalid Season Pass rank"))
        val trackXp = BattlePassCatalog.xpForTrack(profile, trackId)
        if (trackXp < rankDef.requiredXp) {
            return Result.failure(IllegalStateException("Earn ${rankDef.requiredXp - trackXp} more Standing on ${trackId.shortLabel} to reach Rank $rank!"))
        }
        val key = trackId.rankClaimKey(rank)
        if (key in profile.claimedPassTiers) {
            return Result.failure(IllegalStateException("Rank $rank reward already claimed!"))
        }

        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            val updatedSuits = if (!rankDef.suitFormId.isNullOrBlank() && rankDef.suitFormId !in profile.unlockedSuitIds) {
                (profile.unlockedSuitIds + rankDef.suitFormId).distinct().take(150)
            } else {
                profile.unlockedSuitIds
            }
            val updatedCosmetics = if (!rankDef.cosmeticId.isNullOrBlank() && rankDef.cosmeticId !in profile.unlockedCosmeticIds) {
                (profile.unlockedCosmeticIds + rankDef.cosmeticId).distinct().take(120)
            } else {
                profile.unlockedCosmeticIds
            }
            val nextMats = profile.zordMaterials.toMutableMap()
            if (rankDef.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + rankDef.materialX
            if (rankDef.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + rankDef.materialY
            if (rankDef.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + rankDef.materialZ

            val nextGems = profile.colorGems.toMutableMap()
            if (rankDef.gemColor != null && rankDef.gemTier != null && rankDef.gemAmount > 0) {
                val gKey = rankDef.gemColor.crystalKey(rankDef.gemTier)
                nextGems[gKey] = (nextGems[gKey] ?: 0L) + rankDef.gemAmount.toLong()
            }

            batch.update(
                userRef,
                mapOf(
                    "claimedPassTiers" to (profile.claimedPassTiers + key).take(2500),
                    "powerCoins" to profile.powerCoins + rankDef.powerCoins,
                    "morphinCrystals" to profile.morphinCrystals + rankDef.morphinCrystals,
                    "supplyKeys" to profile.supplyKeys + rankDef.supplyKeys,
                    "upgradeCores" to profile.upgradeCores + rankDef.upgradeCores,
                    "zordAlloys" to profile.zordAlloys + rankDef.zordAlloys,
                    "zordMaterials" to nextMats,
                    "colorGems" to nextGems,
                    "gridCreds" to profile.gridCreds + rankDef.gridCreds,
                    "unlockedSuitIds" to updatedSuits,
                    "unlockedCosmeticIds" to updatedCosmetics,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            if (!rankDef.shardTargetId.isNullOrBlank() && rankDef.shardAmount > 0) {
                val subCol = if (rankDef.isZordShard) "zords" else "rangers"
                val ref = userRef.collection(subCol).document(rankDef.shardTargetId)
                val snap = ref.get().await()
                if (snap.exists()) {
                    batch.update(
                        ref,
                        mapOf(
                            "shards" to FieldValue.increment(rankDef.shardAmount.toLong()),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }
            if (!rankDef.unlockRangerId.isNullOrBlank()) {
                val rRef = userRef.collection("rangers").document(rankDef.unlockRangerId)
                val rSnap = rRef.get().await()
                val alreadyUnlocked = rSnap.exists() && rSnap.getBoolean("unlocked") == true
                if (!alreadyUnlocked) {
                    if (rSnap.exists()) {
                        batch.update(
                            rRef,
                            mapOf(
                                "unlocked" to true,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        batch.set(
                            rRef,
                            mapOf(
                                "userId" to uid,
                                "rangerId" to rankDef.unlockRangerId,
                                "unlocked" to true,
                                "shards" to 0L,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "moveRanks" to emptyMap<String, Long>(),
                                "weaponRank" to 1L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
            }
            if (!rankDef.unlockZordId.isNullOrBlank()) {
                val zRef = userRef.collection("zords").document(rankDef.unlockZordId)
                val zSnap = zRef.get().await()
                val alreadyUnlocked = zSnap.exists() && zSnap.getBoolean("unlocked") == true
                if (!alreadyUnlocked) {
                    if (zSnap.exists()) {
                        batch.update(
                            zRef,
                            mapOf(
                                "unlocked" to true,
                                "level" to max(zSnap.getLong("level") ?: 1L, 1L),
                                "stars" to max(zSnap.getLong("stars") ?: 1L, 1L),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        batch.set(
                            zRef,
                            mapOf(
                                "userId" to uid,
                                "zordId" to rankDef.unlockZordId,
                                "unlocked" to true,
                                "shards" to 0L,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "reactorTier" to 1L,
                                "chassisTier" to 1L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
            }
            batch.commit().await()
            Result.success(rankDef.title)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimPrestigeCredRank(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId,
    ): Result<Int> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val trackXp = BattlePassCatalog.xpForTrack(profile, trackId)
        val status = BattlePassCatalog.prestigeStatus(trackXp, profile.claimedPassTiers, trackId)
        val nextRank = status.nextClaimableRank
            ?: return Result.failure(IllegalStateException("Earn more Standing beyond Rank ${BattlePassCatalog.MAX_BASE_RANK} to unlock Prestige Grid Creds!"))
        if (profile.claimedPassTiers.size >= 2500) {
            return Result.failure(IllegalStateException("Max season Prestige ranks claimed!"))
        }
        val key = trackId.prestigeClaimKey(nextRank)
        val userRef = db.collection("users").document(uid)
        return try {
            userRef.update(
                mapOf(
                    "claimedPassTiers" to (profile.claimedPassTiers + key).take(2500),
                    "gridCreds" to profile.gridCreds + status.credRewardPerRank,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(nextRank)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimAllPassRewards(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val remainingCap = (2500 - profile.claimedPassTiers.size).coerceAtLeast(0)
        if (remainingCap <= 0) {
            return Result.failure(IllegalStateException("Max season pass claim entries reached!"))
        }
        val claimableBase = BattlePassCatalog.claimableBaseRanksForTrack(profile, trackId).take(remainingCap)
        val remainingAfterBase = (remainingCap - claimableBase.size).coerceAtLeast(0)
        val claimablePrestige = BattlePassCatalog.claimablePrestigeRanksForTrack(profile, trackId).take(remainingAfterBase)
        if (claimableBase.isEmpty() && claimablePrestige.isEmpty()) {
            return Result.failure(IllegalStateException("No unlocked rewards available to claim on ${trackId.shortLabel}!"))
        }

        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            val addedKeys = mutableListOf<String>()
            var coinsDelta = 0L
            var crystalsDelta = 0L
            var keysDelta = 0L
            var coresDelta = 0L
            var alloysDelta = 0L
            var credsDelta = 0L
            val nextMats = profile.zordMaterials.toMutableMap()
            val nextGems = profile.colorGems.toMutableMap()
            val nextSuits = profile.unlockedSuitIds.toMutableList()
            val nextCosmetics = profile.unlockedCosmeticIds.toMutableList()
            val rangerShardDeltas = mutableMapOf<String, Int>()
            val zordShardDeltas = mutableMapOf<String, Int>()
            val unlockRangerIds = mutableSetOf<String>()
            val unlockZordIds = mutableSetOf<String>()
            var totalShardsGranted = 0

            for (rankDef in claimableBase) {
                addedKeys += trackId.rankClaimKey(rankDef.rank)
                coinsDelta += rankDef.powerCoins
                crystalsDelta += rankDef.morphinCrystals
                keysDelta += rankDef.supplyKeys
                coresDelta += rankDef.upgradeCores
                alloysDelta += rankDef.zordAlloys
                credsDelta += rankDef.gridCreds
                if (rankDef.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + rankDef.materialX
                if (rankDef.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + rankDef.materialY
                if (rankDef.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + rankDef.materialZ
                if (rankDef.gemColor != null && rankDef.gemTier != null && rankDef.gemAmount > 0) {
                    val gKey = rankDef.gemColor.crystalKey(rankDef.gemTier)
                    nextGems[gKey] = (nextGems[gKey] ?: 0L) + rankDef.gemAmount.toLong()
                }
                if (!rankDef.suitFormId.isNullOrBlank() && rankDef.suitFormId !in nextSuits) {
                    nextSuits += rankDef.suitFormId
                }
                if (!rankDef.cosmeticId.isNullOrBlank() && rankDef.cosmeticId !in nextCosmetics) {
                    nextCosmetics += rankDef.cosmeticId
                }
                if (!rankDef.shardTargetId.isNullOrBlank() && rankDef.shardAmount > 0) {
                    totalShardsGranted += rankDef.shardAmount
                    if (rankDef.isZordShard) {
                        zordShardDeltas[rankDef.shardTargetId] = (zordShardDeltas[rankDef.shardTargetId] ?: 0) + rankDef.shardAmount
                    } else {
                        rangerShardDeltas[rankDef.shardTargetId] = (rangerShardDeltas[rankDef.shardTargetId] ?: 0) + rankDef.shardAmount
                    }
                }
                if (!rankDef.unlockRangerId.isNullOrBlank()) {
                    unlockRangerIds += rankDef.unlockRangerId
                }
                if (!rankDef.unlockZordId.isNullOrBlank()) {
                    unlockZordIds += rankDef.unlockZordId
                }
            }

            val prestigeCredPerRank = BattlePassCatalog.PRESTIGE_CRED_REWARD
            for (pRank in claimablePrestige) {
                addedKeys += trackId.prestigeClaimKey(pRank)
                credsDelta += prestigeCredPerRank
            }

            batch.update(
                userRef,
                mapOf(
                    "claimedPassTiers" to (profile.claimedPassTiers + addedKeys).distinct().take(2500),
                    "powerCoins" to profile.powerCoins + coinsDelta,
                    "morphinCrystals" to profile.morphinCrystals + crystalsDelta,
                    "supplyKeys" to profile.supplyKeys + keysDelta,
                    "upgradeCores" to profile.upgradeCores + coresDelta,
                    "zordAlloys" to profile.zordAlloys + alloysDelta,
                    "zordMaterials" to nextMats,
                    "colorGems" to nextGems,
                    "gridCreds" to profile.gridCreds + credsDelta,
                    "unlockedSuitIds" to nextSuits.distinct().take(150),
                    "unlockedCosmeticIds" to nextCosmetics.distinct().take(120),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )

            val allAffectedZords = (zordShardDeltas.keys + unlockZordIds).distinct()
            for (zordId in allAffectedZords) {
                val zRef = userRef.collection("zords").document(zordId)
                val zSnap = zRef.get().await()
                val delta = zordShardDeltas[zordId] ?: 0
                val shouldUnlock = zordId in unlockZordIds
                if (zSnap.exists()) {
                    val alreadyUnlocked = zSnap.getBoolean("unlocked") == true
                    val zUpdates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
                    if (delta > 0) {
                        zUpdates["shards"] = FieldValue.increment(delta.toLong())
                    }
                    if (shouldUnlock && !alreadyUnlocked) {
                        zUpdates["unlocked"] = true
                        zUpdates["level"] = max(zSnap.getLong("level") ?: 1L, 1L)
                        zUpdates["stars"] = max(zSnap.getLong("stars") ?: 1L, 1L)
                    }
                    batch.update(zRef, zUpdates)
                } else if (shouldUnlock) {
                    batch.set(
                        zRef,
                        mapOf(
                            "userId" to uid,
                            "zordId" to zordId,
                            "unlocked" to true,
                            "shards" to delta.toLong(),
                            "level" to 1L,
                            "stars" to 1L,
                            "prestigeLevel" to 0L,
                            "reactorTier" to 1L,
                            "chassisTier" to 1L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }

            val allAffectedRangers = (rangerShardDeltas.keys + unlockRangerIds).distinct()
            var unlockedRangerTitle: String? = null
            for (rangerId in allAffectedRangers) {
                val rRef = userRef.collection("rangers").document(rangerId)
                val rSnap = rRef.get().await()
                val shardDelta = rangerShardDeltas[rangerId] ?: 0
                val shouldUnlock = rangerId in unlockRangerIds
                if (rSnap.exists()) {
                    val alreadyUnlocked = rSnap.getBoolean("unlocked") == true
                    val rUpdates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
                    if (shardDelta > 0) {
                        rUpdates["shards"] = FieldValue.increment(shardDelta.toLong())
                    }
                    if (shouldUnlock && !alreadyUnlocked) {
                        rUpdates["unlocked"] = true
                        rUpdates["level"] = 1L
                        rUpdates["stars"] = 1L
                        rUpdates["prestigeLevel"] = 0L
                        unlockedRangerTitle = GameCatalog.getRanger(rangerId)?.title ?: rangerId
                    }
                    batch.update(rRef, rUpdates)
                } else if (shouldUnlock) {
                    unlockedRangerTitle = GameCatalog.getRanger(rangerId)?.title ?: rangerId
                    batch.set(
                        rRef,
                        mapOf(
                            "userId" to uid,
                            "rangerId" to rangerId,
                            "unlocked" to true,
                            "shards" to shardDelta.toLong(),
                            "level" to 1L,
                            "stars" to 1L,
                            "prestigeLevel" to 0L,
                            "moveRanks" to emptyMap<String, Long>(),
                            "weaponRank" to 1L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }

            batch.commit().await()
            val parts = buildList {
                if (claimableBase.isNotEmpty()) add("${claimableBase.size} Rank${if (claimableBase.size == 1) "" else "s"}")
                if (claimablePrestige.isNotEmpty()) add("${claimablePrestige.size} Prestige Rank${if (claimablePrestige.size == 1) "" else "s"}")
                if (coinsDelta > 0) add("+$coinsDelta Coins")
                if (crystalsDelta > 0) add("+$crystalsDelta Crystals")
                if (credsDelta > 0) add("+$credsDelta Grid Creds")
                if (totalShardsGranted > 0) add("+$totalShardsGranted Shards")
                if (unlockedRangerTitle != null) add("Unlocked $unlockedRangerTitle!")
            }
            Result.success("Claimed All (${trackId.shortLabel}): ${parts.joinToString(" • ")}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimSeasonPassBattlizerSelection(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId,
        battlizerId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val selectionDef = com.example.model.ColorSeasonPassCatalog.battlizerSelectionFor(trackId)
            ?: return Result.failure(IllegalArgumentException("This pass does not have a Battlizer Selection reward."))
        if (!com.example.model.ColorSeasonPassCatalog.isSelectionUnlocked(profile, trackId)) {
            return Result.failure(IllegalStateException("Reach Rank ${selectionDef.requiredRank} on ${trackId.title} to unlock the Battlizer Selection!"))
        }
        if (profile.claimedBattlizerSelections.containsKey(trackId.id)) {
            return Result.failure(IllegalStateException("Battlizer Selection for ${trackId.title} has already been claimed."))
        }
        val chosenSlot = selectionDef.implementedSlots.find { it.battlizerId == battlizerId }
            ?: return Result.failure(IllegalStateException("This Battlizer slot is reserved for a future release and cannot be claimed yet."))

        val userRef = db.collection("users").document(uid)
        val nextSelections = profile.claimedBattlizerSelections.toMutableMap().apply {
            put(trackId.id, chosenSlot.battlizerId)
        }
        val nextSuits = (profile.unlockedSuitIds + chosenSlot.battlizerId).distinct().take(200)
        return try {
            userRef.update(
                mapOf(
                    "claimedBattlizerSelections" to nextSelections,
                    "unlockedSuitIds" to nextSuits,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success("Unlocked ${chosenSlot.title} exclusively from ${trackId.title}!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimPassAct(
        profile: PlayerProfile,
        actId: String,
        rangers: List<OwnedRanger>,
        zords: List<OwnedZord>,
    ): Result<Int> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val act = BattlePassCatalog.acts.find { it.id == actId }
            ?: return Result.failure(IllegalArgumentException("Unknown Season Pass Challenge"))
        val progress = BattlePassCatalog.evaluateActProgress(act, profile, rangers, zords)
        if (progress.isClaimed) {
            return Result.failure(IllegalStateException("Challenge already claimed!"))
        }
        if (!progress.isCompleted) {
            return Result.failure(IllegalStateException("Complete objective (${progress.currentCount}/${progress.targetCount}) first!"))
        }
        val userRef = db.collection("users").document(uid)
        return try {
            val updates = mutableMapOf<String, Any>(
                "completedPassActs" to (profile.completedPassActs + act.id).distinct().take(150),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            updates.putAll(buildActivePassXpUpdates(profile, act.rewardXp))
            userRef.update(updates).await()
            Result.success(act.rewardXp)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimAllPassActs(
        profile: PlayerProfile,
        rangers: List<OwnedRanger>,
        zords: List<OwnedZord>,
    ): Result<Int> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val claimableActs = BattlePassCatalog.acts.filter { act ->
            val progress = BattlePassCatalog.evaluateActProgress(act, profile, rangers, zords)
            progress.isCompleted && !progress.isClaimed
        }
        if (claimableActs.isEmpty()) {
            return Result.failure(IllegalStateException("No completed unclaimed Pass Challenges available."))
        }
        val totalXp = claimableActs.sumOf { it.rewardXp }
        val userRef = db.collection("users").document(uid)
        return try {
            val updates = mutableMapOf<String, Any>(
                "completedPassActs" to (profile.completedPassActs + claimableActs.map { it.id }).distinct().take(150),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            updates.putAll(buildActivePassXpUpdates(profile, totalXp))
            userRef.update(updates).await()
            Result.success(totalXp)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun purchaseCredOffering(profile: PlayerProfile, offeringId: String): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val offering = BattlePassCatalog.credOfferings.find { it.id == offeringId }
            ?: return Result.failure(IllegalArgumentException("Unknown Cred Offering"))
        if (!offering.suitFormId.isNullOrBlank() && offering.suitFormId in profile.unlockedSuitIds) {
            return Result.failure(IllegalStateException("Alternate Suit Form already unlocked!"))
        }
        if (!offering.cosmeticId.isNullOrBlank() && offering.cosmeticId in profile.unlockedCosmeticIds) {
            return Result.failure(IllegalStateException("Cosmetic item already unlocked!"))
        }
        if (profile.gridCreds < offering.credCost) {
            return Result.failure(IllegalStateException("Need ${offering.credCost} Grid Creds! Earn Creds from Season Pass Ranks."))
        }
        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            val updatedSuits = if (!offering.suitFormId.isNullOrBlank()) {
                (profile.unlockedSuitIds + offering.suitFormId).distinct().take(150)
            } else {
                profile.unlockedSuitIds
            }
            val updatedCosmetics = if (!offering.cosmeticId.isNullOrBlank()) {
                (profile.unlockedCosmeticIds + offering.cosmeticId).distinct().take(120)
            } else {
                profile.unlockedCosmeticIds
            }
            val nextMats = profile.zordMaterials.toMutableMap()
            if (offering.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + offering.materialX
            if (offering.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + offering.materialY
            if (offering.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + offering.materialZ

            batch.update(
                userRef,
                mapOf(
                    "gridCreds" to max(0L, profile.gridCreds - offering.credCost),
                    "powerCoins" to profile.powerCoins + offering.powerCoins,
                    "morphinCrystals" to profile.morphinCrystals + offering.morphinCrystals,
                    "supplyKeys" to profile.supplyKeys + offering.supplyKeys,
                    "upgradeCores" to profile.upgradeCores + offering.upgradeCores,
                    "zordAlloys" to profile.zordAlloys + offering.zordAlloys,
                    "zordMaterials" to nextMats,
                    "unlockedSuitIds" to updatedSuits,
                    "unlockedCosmeticIds" to updatedCosmetics,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            if (!offering.shardTargetId.isNullOrBlank() && offering.shardAmount > 0) {
                val subCol = if (offering.isZordShard) "zords" else "rangers"
                batch.update(
                    userRef.collection(subCol).document(offering.shardTargetId),
                    mapOf(
                        "shards" to FieldValue.increment(offering.shardAmount.toLong()),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(offering.title)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun purchaseCredResourceExchange(
        profile: PlayerProfile,
        offerId: String,
        quantity: Int,
        paymentCurrency: com.example.model.CredExchangePaymentCurrency,
    ): Result<com.example.model.CredExchangeReceipt> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        // Fast client-side pre-validation before opening transaction
        com.example.model.CredResourceExchangeCatalog.applyExchange(
            profile = profile,
            offerId = offerId,
            quantity = quantity,
            paymentCurrency = paymentCurrency,
        ).onFailure { return Result.failure(it) }
        val userRef = db.collection("users").document(uid)
        return try {
            val receipt = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val liveProfile = snap.toObject(PlayerProfile::class.java) ?: profile
                val applied = com.example.model.CredResourceExchangeCatalog.applyExchange(
                    profile = liveProfile,
                    offerId = offerId,
                    quantity = quantity,
                    paymentCurrency = paymentCurrency,
                ).getOrThrow()
                val updated = applied.updatedProfile
                val updates = mutableMapOf<String, Any>(
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                when (paymentCurrency) {
                    com.example.model.CredExchangePaymentCurrency.GRID_CREDS ->
                        updates["gridCreds"] = updated.gridCreds
                    com.example.model.CredExchangePaymentCurrency.MORPHIN_CRYSTALS ->
                        updates["morphinCrystals"] = updated.morphinCrystals
                }
                val offer = applied.offer
                when {
                    offer.gemColor != null && offer.gemTier != null ->
                        updates["colorGems"] = updated.colorGems
                    offer.zordMaterialId != null ->
                        updates["zordMaterials"] = updated.zordMaterials
                    offer.id == "cred_ex_power_coins" ->
                        updates["powerCoins"] = updated.powerCoins
                    offer.id == "cred_ex_upgrade_cores" ->
                        updates["upgradeCores"] = updated.upgradeCores
                    offer.id == "cred_ex_morphin_crystals" ->
                        updates["morphinCrystals"] = updated.morphinCrystals
                    offer.id == "cred_ex_zord_alloys" ->
                        updates["zordAlloys"] = updated.zordAlloys
                    offer.id == "cred_ex_supply_keys" ->
                        updates["supplyKeys"] = updated.supplyKeys
                }
                tx.update(userRef, updates)
                applied
            }.await()
            Result.success(receipt)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun equipRangerSuit(
        profile: PlayerProfile,
        rangerId: String,
        suitFormId: String?,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val updatedMap = profile.equippedSuits.toMutableMap()
        val label: String
        if (suitFormId.isNullOrBlank()) {
            updatedMap.remove(rangerId)
            label = "Classic Ranger Suit"
        } else {
            val suitDef = BattlePassCatalog.getSuitForm(suitFormId)
                ?: return Result.failure(IllegalArgumentException("Unknown Suit Form"))
            if (suitDef.rangerId != rangerId) {
                return Result.failure(IllegalArgumentException("Suit Form belongs to a different Ranger"))
            }
            if (suitFormId !in profile.unlockedSuitIds) {
                return Result.failure(IllegalStateException("Unlock ${suitDef.name} in the Season Pass first!"))
            }
            updatedMap[rangerId] = suitFormId
            label = suitDef.name
        }
        val userRef = db.collection("users").document(uid)
        return try {
            userRef.update(
                mapOf(
                    "equippedSuits" to updatedMap,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(label)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun recordBattleTowerOutcome(
        profile: PlayerProfile,
        towerId: BattleTowerId,
        floor: Int,
        victory: Boolean,
        usedModifierIds: List<String>,
        hiddenZordTriggered: Boolean,
        hiddenZordDefeated: Boolean,
    ): Result<TowerFloorRewards?> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val clampedFloor = floor.coerceIn(1, towerId.maxFloor)
            val snapshot = BattleTowerCatalog.snapshotFor(profile, towerId)
            val nextProgress = profile.towerProgress.toMutableMap()
            nextProgress.remove("${towerId.key}_start_mods")

            if (!victory) {
                val resetFloor = if (towerId.checkpointInterval <= 0) {
                    1
                } else {
                    BattleTowerCatalog.checkpointFloorFor(towerId, snapshot.highestFloor)
                }
                nextProgress["${towerId.key}_current"] = resetFloor.toString()
                userRef.update(
                    mapOf(
                        "towerProgress" to nextProgress,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
                return Result.success(null)
            }

            val rewards = BattleTowerCatalog.previewFloorRewards(
                towerId = towerId,
                floor = clampedFloor,
                activeModifierIds = usedModifierIds,
                isFirstClearOfMilestone = false,
                hiddenZordCleared = hiddenZordTriggered && hiddenZordDefeated,
            )

            val nextCurrent = if (clampedFloor >= towerId.maxFloor) towerId.maxFloor else clampedFloor + 1
            val nextHighest = maxOf(snapshot.highestFloor, clampedFloor)
            val nextClears = if (clampedFloor == towerId.maxFloor) snapshot.clearCount + 1 else snapshot.clearCount
            nextProgress["${towerId.key}_current"] = nextCurrent.toString()
            nextProgress["${towerId.key}_highest"] = nextHighest.toString()
            nextProgress["${towerId.key}_clears"] = nextClears.toString()

            val nextClaimedMilestones = profile.claimedTowerMilestones

            val nextMats = profile.zordMaterials.toMutableMap()
            if (rewards.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + rewards.materialX
            if (rewards.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + rewards.materialY
            if (rewards.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + rewards.materialZ

            val nextGems = profile.colorGems.toMutableMap()
            if (rewards.gemColor != null && rewards.gemTier != null && rewards.gemAmount > 0) {
                val gKey = rewards.gemColor.crystalKey(rewards.gemTier)
                nextGems[gKey] = (nextGems[gKey] ?: 0L) + rewards.gemAmount.toLong()
            }

            val nextCosmetics = if (!rewards.unlockedCosmeticId.isNullOrBlank() && rewards.unlockedCosmeticId !in profile.unlockedCosmeticIds) {
                (profile.unlockedCosmeticIds + rewards.unlockedCosmeticId).distinct().take(120)
            } else {
                profile.unlockedCosmeticIds
            }

            val todayKey = DailyMissionCatalog.currentUtcDateKey()
            val weekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey()
            val nextCombatStats = profile.combatStats.toMutableMap()
            nextCombatStats["tower_floors_cleared"] = (nextCombatStats["tower_floors_cleared"] ?: 0L) + 1L
            val wkBattlesKey = com.example.model.TerraVentureCatalog.weeklyStatKey("battles_won", weekKey)
            nextCombatStats[wkBattlesKey] = (nextCombatStats[wkBattlesKey] ?: 0L) + 1L
            if (hiddenZordTriggered && hiddenZordDefeated) {
                nextCombatStats["tower_hidden_zord_clears"] = (nextCombatStats["tower_hidden_zord_clears"] ?: 0L) + 1L
            }
            val nextDailyProgress = if (profile.dailyResetKey == todayKey) {
                profile.dailyProgress.toMutableMap()
            } else {
                mutableMapOf()
            }
            nextDailyProgress["battles_won"] = (nextDailyProgress["battles_won"] ?: 0L) + 1L

            val batch = db.batch()
            val userUpdates = mutableMapOf<String, Any>(
                "towerProgress" to nextProgress,
                "claimedTowerMilestones" to nextClaimedMilestones,
                "powerCoins" to profile.powerCoins + rewards.coins,
                "morphinCrystals" to profile.morphinCrystals + rewards.morphinCrystals,
                "gridCreds" to profile.gridCreds + rewards.gridCreds,
                "upgradeCores" to profile.upgradeCores + rewards.upgradeCores,
                "zordAlloys" to profile.zordAlloys + rewards.xazordAlloys,
                "zordMaterials" to nextMats,
                "colorGems" to nextGems,
                "unlockedCosmeticIds" to nextCosmetics,
                "combatStats" to nextCombatStats,
                "dailyResetKey" to todayKey,
                "dailyProgress" to nextDailyProgress,
                "totalBattlesWon" to profile.totalBattlesWon + 1L,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (profile.dailyResetKey != todayKey) {
                userUpdates["claimedDailyMissionIds"] = emptyList<String>()
                userUpdates["dailyCrystalTrialRuns"] = emptyMap<String, Long>()
            }
            val activePassUpdates = buildActivePassXpUpdates(profile, rewards.passXp).toMutableMap()
            val towerPassTrack = BattlePassCatalog.battlePassForTower(towerId)
            if (towerPassTrack != null && BattlePassCatalog.activeTrack(profile) != towerPassTrack) {
                @Suppress("UNCHECKED_CAST")
                val existingMap = (activePassUpdates["passXpByTrack"] as? Map<String, Long>)
                    ?.toMutableMap() ?: profile.passXpByTrack.toMutableMap()
                val prevTowerXp = BattlePassCatalog.xpForTrack(profile, towerPassTrack)
                existingMap[towerPassTrack.id] = (prevTowerXp + rewards.passXp.toLong()).coerceAtLeast(0L)
                activePassUpdates["passXpByTrack"] = existingMap
            }
            userUpdates.putAll(activePassUpdates)
            val towerMasterXp = com.example.model.TerraVentureCatalog.towerMasterXpReward(
                modifierCount = usedModifierIds.size,
                hiddenZordDefeated = hiddenZordTriggered && hiddenZordDefeated,
            )
            com.example.model.TerraVentureCatalog.applyMasterXp(profile, towerMasterXp)?.let { mOut ->
                userUpdates["masterLevels"] = mOut.newLevelsMap
                userUpdates["masterXp"] = mOut.newXpMap
                userUpdates["completedMasterIds"] = mOut.newCompletedIds
            }
            batch.update(userRef, userUpdates)

            if (!rewards.featuredShardRangerId.isNullOrBlank() && rewards.featuredShardAmount > 0) {
                val rRef = userRef.collection("rangers").document(rewards.featuredShardRangerId)
                val rSnap = rRef.get().await()
                if (rSnap.exists()) {
                    batch.update(
                        rRef,
                        mapOf(
                            "shards" to FieldValue.increment(rewards.featuredShardAmount.toLong()),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                } else {
                    batch.set(
                        rRef,
                        mapOf(
                            "userId" to uid,
                            "rangerId" to rewards.featuredShardRangerId,
                            "unlocked" to false,
                            "shards" to rewards.featuredShardAmount.toLong(),
                            "level" to 1L,
                            "stars" to 1L,
                            "prestigeLevel" to 0L,
                            "moveRanks" to emptyMap<String, Long>(),
                            "weaponRank" to 1L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }
            batch.commit().await()
            Result.success(rewards)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun recordCombatTelemetry(
        profile: PlayerProfile,
        unitedAttacks: Int,
        specialAttacks: Int,
        statusApplied: Int,
        supportMoves: Int,
        hadSynergyWin: Boolean,
        usedZordWin: Boolean,
        bossesDefeated: Int,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val todayKey = DailyMissionCatalog.currentUtcDateKey()
        val weekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey()
        return try {
            db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java) ?: profile
                val next = live.combatStats.toMutableMap()
                val nextDaily = if (live.dailyResetKey == todayKey) {
                    live.dailyProgress.toMutableMap()
                } else {
                    mutableMapOf()
                }
                if (unitedAttacks > 0) {
                    next["united_attacks"] = (next["united_attacks"] ?: 0L) + unitedAttacks
                    next["combo_attacks_used"] = (next["combo_attacks_used"] ?: 0L) + unitedAttacks
                    nextDaily["combo_attacks"] = (nextDaily["combo_attacks"] ?: 0L) + unitedAttacks
                    val wkKey = com.example.model.TerraVentureCatalog.weeklyStatKey("combo_attacks", weekKey)
                    next[wkKey] = (next[wkKey] ?: 0L) + unitedAttacks
                }
                if (specialAttacks > 0) {
                    next["special_attacks"] = (next["special_attacks"] ?: 0L) + specialAttacks
                    nextDaily["special_attacks"] = (nextDaily["special_attacks"] ?: 0L) + specialAttacks
                    val wkKey = com.example.model.TerraVentureCatalog.weeklyStatKey("special_attacks", weekKey)
                    next[wkKey] = (next[wkKey] ?: 0L) + specialAttacks
                }
                if (statusApplied > 0) {
                    next["status_effects_applied"] = (next["status_effects_applied"] ?: 0L) + statusApplied
                    nextDaily["status_applied"] = (nextDaily["status_applied"] ?: 0L) + statusApplied
                    val wkKey = com.example.model.TerraVentureCatalog.weeklyStatKey("status_applied", weekKey)
                    next[wkKey] = (next[wkKey] ?: 0L) + statusApplied
                }
                if (supportMoves > 0) {
                    next["support_moves_used"] = (next["support_moves_used"] ?: 0L) + supportMoves
                    nextDaily["support_moves"] = (nextDaily["support_moves"] ?: 0L) + supportMoves
                    val wkKey = com.example.model.TerraVentureCatalog.weeklyStatKey("support_moves", weekKey)
                    next[wkKey] = (next[wkKey] ?: 0L) + supportMoves
                }
                if (hadSynergyWin) next["synergy_wins"] = (next["synergy_wins"] ?: 0L) + 1L
                if (usedZordWin) {
                    next["zord_battles_won"] = (next["zord_battles_won"] ?: 0L) + 1L
                    next["zord_deploys"] = (next["zord_deploys"] ?: 0L) + 1L
                    nextDaily["zord_deploys"] = (nextDaily["zord_deploys"] ?: 0L) + 1L
                    val wkKey = com.example.model.TerraVentureCatalog.weeklyStatKey("zord_deploys", weekKey)
                    next[wkKey] = (next[wkKey] ?: 0L) + 1L
                }
                if (bossesDefeated > 0) next["bosses_defeated"] = (next["bosses_defeated"] ?: 0L) + bossesDefeated

                val updates = mutableMapOf<String, Any>(
                    "combatStats" to next,
                    "dailyResetKey" to todayKey,
                    "dailyProgress" to nextDaily,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (live.dailyResetKey != todayKey) {
                    updates["claimedDailyMissionIds"] = emptyList<String>()
                    updates["dailyCrystalTrialRuns"] = emptyMap<String, Long>()
                }
                tx.update(userRef, updates)
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun publishLeaderboardEntry(
        profile: PlayerProfile,
        rangers: List<OwnedRanger>,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val entry = LeaderboardValidator.buildPlayerEntry(profile.copy(userId = uid), rangers)
        val docRef = db.collection("leaderboard_entries").document(uid)
        return try {
            docRef.set(entry.toWriteMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    override suspend fun updateLeaderboardSettings(
        profile: PlayerProfile,
        rangers: List<OwnedRanger>,
        friendUids: List<String>,
        leaderboardOptIn: Boolean,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val cleanFriends = friendUids.distinct().filter { it.isNotBlank() && it != uid }.take(50)
        val userRef = db.collection("users").document(uid)
        val entryRef = db.collection("leaderboard_entries").document(uid)
        return try {
            val updatedProfile = profile.copy(
                userId = uid,
                friendUids = cleanFriends,
                leaderboardOptIn = leaderboardOptIn,
            )
            val entry = LeaderboardValidator.buildPlayerEntry(updatedProfile, rangers)
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "friendUids" to cleanFriends,
                    "leaderboardOptIn" to leaderboardOptIn,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.set(entryRef, entry.toWriteMap())
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun updateCosmeticLoadout(
        profile: PlayerProfile,
        zordCosmeticId: String,
        abilityVfxId: String,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            userRef.update(
                mapOf(
                    "equippedZordCosmeticId" to zordCosmeticId.take(64),
                    "equippedAbilityVfxId" to abilityVfxId.take(64),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun updateRangerVfxLoadout(
        profile: PlayerProfile,
        targetRangerId: String?,
        abilityVfxId: String,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val cleanVfx = abilityVfxId.trim().take(64)
        return try {
            val updates = if (targetRangerId.isNullOrBlank()) {
                mapOf(
                    "equippedAbilityVfxId" to cleanVfx,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            } else {
                val nextMap = profile.equippedRangerVfx.toMutableMap()
                if (cleanVfx.isBlank() || cleanVfx == com.example.model.ProfileCatalog.DEFAULT_ABILITY_VFX_ID) {
                    nextMap.remove(targetRangerId)
                } else {
                    nextMap[targetRangerId] = cleanVfx
                }
                mapOf(
                    "equippedRangerVfx" to nextMap,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            }
            userRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun updateZordAuraLoadout(
        profile: PlayerProfile,
        targetZordId: String,
        auraId: String,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val cleanAura = auraId.trim().take(64)
        return try {
            val nextMap = profile.equippedZordAuras.toMutableMap()
            // Migrate any pre-existing legacy activeZordId aura into the per-Zord map on first write
            if (nextMap.isEmpty() &&
                profile.equippedZordCosmeticId.isNotBlank() &&
                profile.equippedZordCosmeticId != "none" &&
                profile.equippedZordCosmeticId != com.example.model.ProfileCatalog.DEFAULT_ZORD_AURA_ID
            ) {
                nextMap[profile.activeZordId] = profile.equippedZordCosmeticId
            }
            if (com.example.model.ProfileCatalog.isDefaultOrEmptyAuraId(cleanAura)) {
                nextMap[targetZordId] = "none"
            } else {
                nextMap[targetZordId] = cleanAura
            }
            val updates = mapOf<String, Any>(
                "equippedZordAuras" to nextMap,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun createClan(profile: PlayerProfile, name: String, tag: String): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val cleanName = name.trim()
        val cleanTag = tag.trim().uppercase().replace(Regex("[^A-Z0-9]"), "")
        if (cleanName.length !in 3..32) return Result.failure(IllegalArgumentException("Clan name must be 3–32 characters"))
        if (cleanTag.length !in 2..6) return Result.failure(IllegalArgumentException("Tag must be 2–6 alphanumeric letters"))

        val clanRef = db.collection("clans").document()
        val userRef = db.collection("users").document(uid)
        val msgRef = clanRef.collection("messages").document()
        return try {
            val batch = db.batch()
            batch.set(
                clanRef,
                mapOf(
                    "name" to cleanName,
                    "tag" to cleanTag,
                    "leaderId" to uid,
                    "memberUids" to listOf(uid),
                    "memberCount" to 1L,
                    "raidBossName" to "Goldar Colossus Mk-I",
                    "raidBossLevel" to 1L,
                    "raidBossHp" to 5000L,
                    "raidBossMaxHp" to 5000L,
                    "totalRaidDamage" to 0L,
                    "isPublic" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.update(
                userRef,
                mapOf(
                    "clanId" to clanRef.id,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()

            // Post initial War Room welcome after clan exists for exists() security rule check
            msgRef.set(
                mapOf(
                    "clanId" to clanRef.id,
                    "senderId" to uid,
                    "senderCallsign" to sanitizeCallsign(profile.callsign),
                    "text" to "Clan [$cleanTag] $cleanName deployed! Ready Zords for Raid Boss.",
                    "messageType" to "CHAT",
                    "damageDealt" to 0L,
                    "clanIsPublic" to true,
                    "memberUids" to listOf(uid),
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            ).await()

            Result.success(clanRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, clanRef.path)
            Result.failure(e)
        }
    }

    override suspend fun joinClan(clan: Clan): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (uid in clan.memberUids) return Result.success(Unit)
        if (clan.memberCount >= 30L) return Result.failure(IllegalStateException("Clan is full (30/30)."))
        val clanRef = db.collection("clans").document(clan.id)
        val userRef = db.collection("users").document(uid)
        return try {
            val newMembers = (clan.memberUids + uid).distinct()
            val batch = db.batch()
            batch.update(
                clanRef,
                mapOf(
                    "memberUids" to newMembers,
                    "memberCount" to newMembers.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.update(
                userRef,
                mapOf(
                    "clanId" to clan.id,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, clanRef.path)
            Result.failure(e)
        }
    }

    override suspend fun leaveClan(clan: Clan): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (clan.leaderId == uid) {
            return Result.failure(IllegalStateException("Clan leaders cannot leave while commanding the clan."))
        }
        val clanRef = db.collection("clans").document(clan.id)
        val userRef = db.collection("users").document(uid)
        return try {
            val newMembers = clan.memberUids.filter { it != uid }
            val batch = db.batch()
            batch.update(
                clanRef,
                mapOf(
                    "memberUids" to newMembers,
                    "memberCount" to newMembers.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.update(
                userRef,
                mapOf(
                    "clanId" to "",
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, clanRef.path)
            Result.failure(e)
        }
    }

    override suspend fun sendClanMessage(clan: Clan, profile: PlayerProfile, text: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val cleanText = text.trim()
        if (cleanText.isEmpty() || cleanText.length > 300) {
            return Result.failure(IllegalArgumentException("Message must be 1–300 characters"))
        }
        val msgRef = db.collection("clans").document(clan.id).collection("messages").document()
        return try {
            msgRef.set(
                mapOf(
                    "clanId" to clan.id,
                    "senderId" to uid,
                    "senderCallsign" to sanitizeCallsign(profile.callsign),
                    "text" to cleanText,
                    "messageType" to "CHAT",
                    "damageDealt" to 0L,
                    "clanIsPublic" to clan.isPublic,
                    "memberUids" to clan.memberUids,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    override suspend fun recordClanZordRaidStrike(
        clanId: String,
        profile: PlayerProfile,
        zordName: String,
        damageDealt: Long,
    ): Result<Boolean> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val clanRef = db.collection("clans").document(clanId)
        val userRef = db.collection("users").document(uid)
        val msgRef = clanRef.collection("messages").document()
        val effectiveDmg = max(50L, damageDealt)
        return try {
            var bossDefeatedNow = false
            var snapshotMembers = listOf(uid)
            var snapshotPublic = true
            var bossName = "Raid Titan"
            db.runTransaction { tx ->
                val snap = tx.get(clanRef)
                val currentHp = (snap.getLong("raidBossHp") ?: 0L)
                val totalDmg = (snap.getLong("totalRaidDamage") ?: 0L)
                val members = (snap.get("memberUids") as? List<*>)?.filterIsInstance<String>() ?: listOf(uid)
                snapshotMembers = members
                snapshotPublic = snap.getBoolean("isPublic") ?: true
                bossName = snap.getString("raidBossName") ?: "Raid Titan"

                if (currentHp > 0L) {
                    val newHp = max(0L, currentHp - effectiveDmg)
                    bossDefeatedNow = newHp == 0L
                    tx.update(
                        clanRef,
                        mapOf(
                            "raidBossHp" to newHp,
                            "totalRaidDamage" to totalDmg + effectiveDmg,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                null
            }.await()

            val rewardCoins = if (bossDefeatedNow) 450L else 180L
            val rewardAlloys = if (bossDefeatedNow) 5L else 2L
            val rewardPassXp = if (bossDefeatedNow) 50L else 25L

            val batch = db.batch()
            val raidUserUpdates = mutableMapOf<String, Any>(
                "powerCoins" to profile.powerCoins + rewardCoins,
                "zordAlloys" to profile.zordAlloys + rewardAlloys,
                "passXp" to profile.passXp + rewardPassXp,
                "raidAttacksToday" to profile.raidAttacksToday + 1L,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            raidUserUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.CLAN_ACTION to 1L)))
            batch.update(userRef, raidUserUpdates)
            batch.set(
                msgRef,
                mapOf(
                    "clanId" to clanId,
                    "senderId" to uid,
                    "senderCallsign" to sanitizeCallsign(profile.callsign),
                    "text" to if (bossDefeatedNow) {
                        "$zordName shattered $bossName for $effectiveDmg DMG! Clan victory!"
                    } else {
                        "$zordName struck $bossName for $effectiveDmg DMG!"
                    },
                    "messageType" to if (bossDefeatedNow) "BOSS_DEFEATED" else "RAID_STRIKE",
                    "damageDealt" to effectiveDmg,
                    "clanIsPublic" to snapshotPublic,
                    "memberUids" to snapshotMembers,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(bossDefeatedNow)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, clanRef.path)
            Result.failure(e)
        }
    }

    override suspend fun respawnClanRaidBoss(clan: Clan): Result<Unit> {
        try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (clan.raidBossHp > 0L) return Result.failure(IllegalStateException("Current Raid Boss is still active!"))
        val nextLevel = clan.raidBossLevel + 1L
        val nextMaxHp = 5000L + (nextLevel - 1L) * 2500L
        val bossNames = listOf(
            "Goldar Colossus",
            "Cyclopsis Dreadnought",
            "Mesogog Bio-Titan",
            "Venjix Orbital Mech",
            "Lord Drakkon Overlord",
        )
        val nextName = "${bossNames[(nextLevel.toInt() - 1) % bossNames.size]} Lv.$nextLevel"
        val clanRef = db.collection("clans").document(clan.id)
        return try {
            clanRef.update(
                mapOf(
                    "raidBossName" to nextName,
                    "raidBossLevel" to nextLevel,
                    "raidBossHp" to nextMaxHp,
                    "raidBossMaxHp" to nextMaxHp,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, clanRef.path)
            Result.failure(e)
        }
    }

    override suspend fun contributeToClanZord(
        clan: Clan,
        profile: PlayerProfile,
        useAlloy: Boolean,
    ): Result<Long> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val powerContribution = if (useAlloy) 250L else 100L
        val coinCost = if (useAlloy) 0L else 150L
        val alloyCost = if (useAlloy) 1L else 0L
        val passXpReward = if (useAlloy) 18L else 8L

        if (useAlloy && profile.zordAlloys < alloyCost) {
            return Result.failure(IllegalStateException("Need at least 1 Zord Alloy to supercharge the Clan Zord!"))
        }
        if (!useAlloy && profile.powerCoins < coinCost) {
            return Result.failure(IllegalStateException("Need 150 Power Coins to charge the Clan Zord!"))
        }

        val clanRef = db.collection("clans").document(clan.id)
        val userRef = db.collection("users").document(uid)
        val msgRef = clanRef.collection("messages").document()
        return try {
            var bossDefeatedNow = false
            var snapshotMembers = clan.memberUids.ifEmpty { listOf(uid) }
            var snapshotPublic = clan.isPublic
            var bossName = clan.raidBossName

            db.runTransaction { tx ->
                val snap = tx.get(clanRef)
                val currentHp = snap.getLong("raidBossHp") ?: 0L
                val totalDmg = snap.getLong("totalRaidDamage") ?: 0L
                val members = (snap.get("memberUids") as? List<*>)?.filterIsInstance<String>() ?: listOf(uid)
                snapshotMembers = members
                snapshotPublic = snap.getBoolean("isPublic") ?: true
                bossName = snap.getString("raidBossName") ?: "Raid Colossus"

                if (currentHp > 0L) {
                    val newHp = max(0L, currentHp - powerContribution)
                    bossDefeatedNow = newHp == 0L
                    tx.update(
                        clanRef,
                        mapOf(
                            "raidBossHp" to newHp,
                            "totalRaidDamage" to totalDmg + powerContribution,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                null
            }.await()

            val batch = db.batch()
            val userUpdates = mutableMapOf<String, Any>(
                "passXp" to profile.passXp + passXpReward,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (useAlloy) {
                userUpdates["zordAlloys"] = max(0L, profile.zordAlloys - alloyCost)
            } else {
                userUpdates["powerCoins"] = max(0L, profile.powerCoins - coinCost)
            }
            userUpdates.putAll(buildDailyProgressUpdate(profile, mapOf(DailyMissionCategory.CLAN_ACTION to 1L)))
            batch.update(userRef, userUpdates)

            val materialLabel = if (useAlloy) "1 Zord Alloy" else "150 Power Coins"
            batch.set(
                msgRef,
                mapOf(
                    "clanId" to clan.id,
                    "senderId" to uid,
                    "senderCallsign" to sanitizeCallsign(profile.callsign),
                    "text" to if (bossDefeatedNow) {
                        "Channeled $materialLabel (+$powerContribution Clan Zord Power) and shattered $bossName!"
                    } else {
                        "Contributed $materialLabel (+$powerContribution Power) to the Clan Zord Reactor!"
                    },
                    "messageType" to if (bossDefeatedNow) "BOSS_DEFEATED" else "RAID_STRIKE",
                    "damageDealt" to powerContribution,
                    "clanIsPublic" to snapshotPublic,
                    "memberUids" to snapshotMembers,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(powerContribution)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, clanRef.path)
            Result.failure(e)
        }
    }

    override suspend fun saveFormationSlot(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        slotIndex: Int,
        name: String,
        squadIds: List<String>,
        formation: Map<String, Int>,
        activeZordId: String,
        activeCombinedZordId: String,
        switchToSlot: Boolean,
        multiZordIds: List<String>,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val clampedSlot = slotIndex.coerceIn(0, SavedFormationManager.MAX_FORMATIONS - 1)
        val cleanSquad = squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
        if (cleanSquad.isEmpty()) {
            return Result.failure(IllegalArgumentException("Formation must contain at least 1 Ranger!"))
        }
        val unlockedIds = ownedRangers.filter { it.unlocked }.map { it.rangerId }.toSet()
        if (cleanSquad.any { it !in unlockedIds }) {
            return Result.failure(IllegalStateException("Only unlocked Rangers can be assigned to a Formation!"))
        }
        val normalized = TacticalGridEngine.normalizeFormation(cleanSquad, formation)
        var baseMap = profile.savedFormations
        val currentActiveSlot = profile.activeFormationSlot.toInt().coerceIn(0, SavedFormationManager.MAX_FORMATIONS - 1)
        if (clampedSlot != 0 && "0" !in baseMap) {
            val slot0 = SavedFormationManager.buildFromActiveProfile(profile, ownedRangers, ownedZords, slotIndex = 0)
            baseMap = SavedFormationManager.upsertSlot(baseMap, slot0)
        }
        if (clampedSlot != currentActiveSlot && currentActiveSlot.toString() !in baseMap) {
            val activeSnapshot = SavedFormationManager.buildFromActiveProfile(profile, ownedRangers, ownedZords, slotIndex = currentActiveSlot)
            baseMap = SavedFormationManager.upsertSlot(baseMap, activeSnapshot)
        }
        val existingSlot = baseMap[clampedSlot.toString()]?.let { SavedFormationManager.decode(it) }
        val resolvedPrimaryZord = activeZordId.ifBlank { profile.activeZordId.ifBlank { "zord_dino_megazord" } }
        val resolvedMultiZords = multiZordIds
            .filter { it.isNotBlank() }
            .distinct()
            .take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)
            .ifEmpty {
                existingSlot?.multiZordIds?.filter { it.isNotBlank() }?.distinct()?.take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)
                    ?: if (clampedSlot == currentActiveSlot && profile.multiZordIds.isNotEmpty()) {
                        profile.multiZordIds.filter { it.isNotBlank() }.distinct().take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)
                    } else {
                        listOf(activeCombinedZordId.ifBlank { resolvedPrimaryZord })
                    }
            }
        val updatedSlot = SavedFormationManager.recomputeSlotTelemetry(
            SavedFormationSlot(
                slotIndex = clampedSlot,
                name = name.trim().ifBlank { SavedFormationManager.defaultSlotName(clampedSlot) }.take(24),
                squadIds = cleanSquad,
                squadFormation = normalized,
                activeZordId = resolvedPrimaryZord,
                activeCombinedZordId = activeCombinedZordId,
                multiZordIds = resolvedMultiZords,
                equippedWeapons = cleanSquad.associateWith { SignatureWeaponCatalog.weaponFor(it).id },
            ),
            ownedRangers,
            ownedZords,
        )
        val nextSavedMap = SavedFormationManager.upsertSlot(baseMap, updatedSlot)
        val userRef = db.collection("users").document(uid)
        return try {
            val updates = mutableMapOf<String, Any>(
                "savedFormations" to nextSavedMap,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (switchToSlot) {
                updates["activeFormationSlot"] = clampedSlot.toLong()
                updates["squadIds"] = updatedSlot.squadIds
                updates["squadFormation"] = updatedSlot.squadFormation
                updates["activeZordId"] = updatedSlot.activeZordId
                updates["activeCombinedZordId"] = updatedSlot.activeCombinedZordId
                updates["multiZordIds"] = updatedSlot.multiZordIds
            }
            userRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun switchFormationSlot(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        slotIndex: Int,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val clampedSlot = slotIndex.coerceIn(0, SavedFormationManager.MAX_FORMATIONS - 1)
        val previousSlot = profile.activeFormationSlot.toInt().coerceIn(0, SavedFormationManager.MAX_FORMATIONS - 1)
        var baseMap = profile.savedFormations
        if ("0" !in baseMap) {
            val slot0 = SavedFormationManager.buildFromActiveProfile(profile, ownedRangers, ownedZords, slotIndex = 0)
            baseMap = SavedFormationManager.upsertSlot(baseMap, slot0)
        }
        if (previousSlot != clampedSlot && previousSlot.toString() !in baseMap) {
            val prevSnapshot = SavedFormationManager.buildFromActiveProfile(profile, ownedRangers, ownedZords, slotIndex = previousSlot)
            baseMap = SavedFormationManager.upsertSlot(baseMap, prevSnapshot)
        }
        val allSlots = SavedFormationManager.loadAllSlots(
            profile.copy(savedFormations = baseMap),
            ownedRangers,
            ownedZords,
        )
        val target = allSlots[clampedSlot]
        val targetMultiZords = SavedFormationManager.resolveEffectiveMultiZordIds(target, ownedZords)
        val userRef = db.collection("users").document(uid)
        return try {
            val updates = mutableMapOf<String, Any>(
                "activeFormationSlot" to clampedSlot.toLong(),
                "savedFormations" to baseMap,
                "multiZordIds" to targetMultiZords,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (target.squadIds.isNotEmpty()) {
                val safeZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
                    requestedZordId = target.activeZordId.ifBlank { profile.activeZordId },
                    activeSquadIds = target.squadIds,
                    ownedZords = ownedZords,
                )
                updates["squadIds"] = target.squadIds
                updates["squadFormation"] = target.squadFormation
                updates["activeZordId"] = safeZordId
                updates["activeCombinedZordId"] = target.activeCombinedZordId
            } else {
                updates["activeZordId"] = target.activeZordId.ifBlank { profile.activeZordId }
                updates["activeCombinedZordId"] = target.activeCombinedZordId
            }
            userRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun deployExpedition(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        expeditionId: String,
        difficulty: ExpeditionDifficulty,
        rangerId: String,
        zordId: String?,
        nowMs: Long,
    ): Result<ActiveExpeditionDeployment> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val def = ExpeditionCatalog.getExpedition(expeditionId)
            ?: return Result.failure(IllegalArgumentException("Unknown Expedition"))
        val ranger = ownedRangers.find { it.rangerId == rangerId }
        if (ranger == null || !ranger.unlocked) {
            return Result.failure(IllegalStateException("Select an unlocked Ranger to deploy!"))
        }
        val cleanZordId = zordId?.trim().orEmpty()
        if (cleanZordId.isNotBlank()) {
            val zord = ownedZords.find { it.zordId == cleanZordId }
            if (zord == null || !zord.unlocked) {
                return Result.failure(IllegalStateException("Selected Zord is not unlocked yet!"))
            }
        }
        val userRef = db.collection("users").document(uid)
        return try {
            val deployed = db.runTransaction { tx ->
                val rawLive = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val live = com.example.model.SecureRewardClaimEngine.repairProfileIntegrity(rawLive, nowMs)
                if (!ExpeditionCatalog.isExpeditionUnlocked(def, live)) {
                    val challenge = ExpeditionCatalog.challengeFor(def.unlockChallengeId)
                    val reason = if (def.isHiddenPrestige) {
                        "Reach Expedition Pass Lv. 500 to unlock ${def.title}!"
                    } else {
                        "Locked: ${challenge?.description ?: "Complete prerequisite challenge"}"
                    }
                    throw IllegalStateException(reason)
                }
                if (expeditionId in live.activeExpeditions) {
                    throw IllegalStateException("${def.title} already has an active deployment!")
                }
                if (rangerId in ExpeditionEngine.busyRangerIds(live)) {
                    val rName = GameCatalog.getRanger(rangerId)?.name ?: rangerId
                    throw IllegalStateException("$rName is already deployed on another active Expedition!")
                }
                if (cleanZordId.isNotBlank() && cleanZordId in ExpeditionEngine.busyZordIds(live)) {
                    val zName = GameCatalog.getZord(cleanZordId)?.name ?: cleanZordId
                    throw IllegalStateException("$zName is already deployed on another active Expedition!")
                }
                val deployment = ActiveExpeditionDeployment(
                    expeditionId = def.id,
                    rangerId = rangerId,
                    zordId = cleanZordId,
                    difficultyKey = difficulty.key,
                    startedAtMs = nowMs,
                    durationMs = difficulty.durationSeconds * 1000L,
                )
                val nextActive = live.activeExpeditions.toMutableMap().apply {
                    this[def.id] = ExpeditionEngine.encodeDeployment(deployment)
                }
                val deployUpdates = mutableMapOf<String, Any>(
                    "activeExpeditions" to nextActive,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (live != rawLive) {
                    deployUpdates["expeditionPassXp"] = live.expeditionPassXp
                    deployUpdates["claimedExpeditionPassLevels"] = live.claimedExpeditionPassLevels
                    deployUpdates["claimedRewardLedger"] = live.claimedRewardLedger
                    deployUpdates["expeditionStats"] = live.expeditionStats
                    deployUpdates["rewardIntegrityRepairedVersion"] = live.rewardIntegrityRepairedVersion
                }
                tx.update(userRef, deployUpdates)
                deployment
            }.await()
            Result.success(deployed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimExpedition(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        expeditionId: String,
        nowMs: Long,
    ): Result<ExpeditionCompletionReport> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val def = ExpeditionCatalog.getExpedition(expeditionId)
            ?: return Result.failure(IllegalArgumentException("Unknown Expedition"))
        val userRef = db.collection("users").document(uid)
        val firstClearRangerId = def.guaranteedFirstClearRangerId?.takeIf { it.isNotBlank() }
        val firstClearRangerRef = firstClearRangerId?.let { userRef.collection("rangers").document(it) }
        return try {
            var recoveredDuplicateReason: String? = null
            val reportOrNull = db.runTransaction { tx ->
                val rawLive = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val live = com.example.model.SecureRewardClaimEngine.repairProfileIntegrity(rawLive, nowMs)
                val rSnap = firstClearRangerRef?.let { tx.get(it) }
                val deployment = ExpeditionEngine.activeDeploymentFor(live, expeditionId)
                    ?: throw IllegalStateException("No active deployment found for ${def.title}!")
                if (!deployment.isReady(nowMs)) {
                    val left = ExpeditionEngine.formatCountdown(deployment.remainingMs(nowMs))
                    throw IllegalStateException("Expedition still in progress ($left remaining)!")
                }

                val deployClaimKey = ExpeditionEngine.deploymentClaimKey(def.id, deployment.startedAtMs)
                if (deployClaimKey in live.claimedRewardLedger) {
                    // Idempotent lockout recovery: reward was already awarded, so free the stale active slot cleanly.
                    val cleanedActive = live.activeExpeditions.toMutableMap().apply { remove(def.id) }
                    tx.update(
                        userRef,
                        mapOf(
                            "activeExpeditions" to cleanedActive,
                            "claimedExpeditionPassLevels" to live.claimedExpeditionPassLevels,
                            "claimedRewardLedger" to live.claimedRewardLedger,
                            "expeditionPassXp" to live.expeditionPassXp,
                            "rewardIntegrityRepairedVersion" to live.rewardIntegrityRepairedVersion,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    recoveredDuplicateReason = "Rewards for ${def.title} were already collected; cleared stale deployment slot."
                    return@runTransaction null
                }

                val difficulty = ExpeditionDifficulty.fromKey(deployment.difficultyKey)
                val preview = ExpeditionEngine.evaluateDeployment(
                    expedition = def,
                    difficulty = difficulty,
                    rangerId = deployment.rangerId,
                    zordId = deployment.zordId.takeIf { it.isNotBlank() },
                    ownedRangers = ownedRangers,
                    ownedZords = ownedZords,
                    profile = live,
                )

                val prevPassLevel = ExpeditionPassCatalog.computeSnapshot(live).currentLevel
                val clampedPassXp = preview.passXp.toLong().coerceIn(0L, SecureRewardClaimEngine.MAX_SINGLE_EXPEDITION_PASS_XP)
                val nextPassXp = live.expeditionPassXp + clampedPassXp
                val prevCount = live.completedExpeditionCounts[def.id] ?: 0L
                val nextCounts = live.completedExpeditionCounts.toMutableMap().apply {
                    this[def.id] = prevCount + 1L
                }
                val nextActive = live.activeExpeditions.toMutableMap().apply {
                    remove(def.id)
                }
                val nextStats = live.expeditionStats.toMutableMap().apply {
                    this[ExpeditionCatalog.STAT_TOTAL_COMPLETED] = (this[ExpeditionCatalog.STAT_TOTAL_COMPLETED] ?: 0L) + 1L
                    if (deployment.zordId.isNotBlank()) {
                        this[ExpeditionCatalog.STAT_ZORD_DEPLOYMENTS] = (this[ExpeditionCatalog.STAT_ZORD_DEPLOYMENTS] ?: 0L) + 1L
                    }
                    if (preview.projectedStars >= 3) {
                        this[ExpeditionCatalog.STAT_GRADE_B_PLUS] = (this[ExpeditionCatalog.STAT_GRADE_B_PLUS] ?: 0L) + 1L
                    }
                    if (preview.projectedStars >= 5) {
                        this[ExpeditionCatalog.STAT_GRADE_S] = (this[ExpeditionCatalog.STAT_GRADE_S] ?: 0L) + 1L
                    }
                    if (def.isFeaturedSeason) {
                        this[ExpeditionCatalog.STAT_TURBO_COMPLETED] = (this[ExpeditionCatalog.STAT_TURBO_COMPLETED] ?: 0L) + 1L
                    }
                }
                val expRecordKey = PerformanceRatingConfig.expeditionRecordKey(def.id, difficulty)
                val prevBestStars = (live.expeditionBestStars[expRecordKey] ?: 0L).toInt()
                val nextBestStars = live.expeditionBestStars + (expRecordKey to max(prevBestStars.toLong(), preview.projectedStars.toLong()))
                val prevBestScore = live.expeditionBestScores[expRecordKey] ?: 0L
                val nextBestScores = live.expeditionBestScores + (expRecordKey to max(prevBestScore, preview.projectedScore.toLong()))

                val nextColorGems = live.colorGems.toMutableMap()
                val crystalKey = preview.colorCrystalColor.crystalKey(GemTier.SMALL)
                nextColorGems[crystalKey] = (nextColorGems[crystalKey] ?: 0L) + preview.colorCrystalAmount.toLong()

                val nextMats = live.zordMaterials.toMutableMap()
                if (preview.materialX > 0) {
                    nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + preview.materialX.toLong()
                }

                // Track daily & weekly expedition completions cleanly for Terra Venture challenges
                val todayKey = DailyMissionCatalog.currentUtcDateKey(nowMs)
                val weekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey(nowMs)
                val nextDailyProgress = if (live.dailyResetKey == todayKey) {
                    live.dailyProgress.toMutableMap()
                } else {
                    mutableMapOf()
                }
                nextDailyProgress["expeditions_completed"] = (nextDailyProgress["expeditions_completed"] ?: 0L) + 1L
                val nextCombatStats = live.combatStats.toMutableMap()
                val weeklyExpKey = "wk_${weekKey.replace('-', '_')}_expeditions"
                nextCombatStats[weeklyExpKey] = (nextCombatStats[weeklyExpKey] ?: 0L) + 1L

                val profileUpdates = mutableMapOf<String, Any>(
                    "expeditionGems" to live.expeditionGems + preview.expeditionGems.toLong(),
                    "powerCoins" to live.powerCoins + preview.powerCoins.toLong(),
                    "morphinCrystals" to live.morphinCrystals + preview.morphinCrystals.toLong(),
                    "upgradeCores" to live.upgradeCores + preview.upgradeCores.toLong(),
                    "colorGems" to nextColorGems,
                    "zordMaterials" to nextMats,
                    "activeExpeditions" to nextActive,
                    "completedExpeditionCounts" to nextCounts,
                    "expeditionPassXp" to nextPassXp,
                    "claimedExpeditionPassLevels" to live.claimedExpeditionPassLevels,
                    "expeditionStats" to nextStats,
                    "expeditionBestStars" to nextBestStars,
                    "expeditionBestScores" to nextBestScores,
                    "claimedRewardLedger" to SecureRewardClaimEngine.appendToLedger(live.claimedRewardLedger, listOf(deployClaimKey)),
                    "rewardIntegrityRepairedVersion" to live.rewardIntegrityRepairedVersion,
                    "dailyResetKey" to todayKey,
                    "dailyProgress" to nextDailyProgress,
                    "combatStats" to nextCombatStats,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (live.dailyResetKey != todayKey) {
                    profileUpdates["claimedDailyMissionIds"] = emptyList<String>()
                    profileUpdates["dailyCrystalTrialRuns"] = emptyMap<String, Long>()
                }
                tx.update(userRef, profileUpdates)

                var unlockedRangerId: String? = null
                var unlockedShopRangerId: String? = null
                if (firstClearRangerId != null && firstClearRangerRef != null && rSnap != null && prevCount == 0L) {
                    unlockedShopRangerId = firstClearRangerId
                    val alreadyUnlocked = rSnap.exists() && rSnap.getBoolean("unlocked") == true
                    if (!alreadyUnlocked) {
                        unlockedRangerId = firstClearRangerId
                        if (rSnap.exists()) {
                            tx.update(
                                firstClearRangerRef,
                                mapOf(
                                    "unlocked" to true,
                                    "level" to max(1L, rSnap.getLong("level") ?: 1L),
                                    "stars" to (rSnap.getLong("stars") ?: 1L).coerceIn(1L, 5L),
                                    "prestigeLevel" to max(0L, rSnap.getLong("prestigeLevel") ?: 0L),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                        } else {
                            tx.set(
                                firstClearRangerRef,
                                mapOf(
                                    "userId" to uid,
                                    "rangerId" to firstClearRangerId,
                                    "unlocked" to true,
                                    "shards" to 0L,
                                    "level" to 1L,
                                    "stars" to 1L,
                                    "prestigeLevel" to 0L,
                                    "moveRanks" to emptyMap<String, Long>(),
                                    "weaponRank" to 1L,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                        }
                    } else {
                        tx.update(
                            firstClearRangerRef,
                            mapOf(
                                "shards" to FieldValue.increment(15L),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }

                val newPassLevel = ExpeditionPassCatalog.computeSnapshot(live.copy(expeditionPassXp = nextPassXp)).currentLevel
                ExpeditionCompletionReport(
                    expeditionId = def.id,
                    expeditionTitle = def.title,
                    difficulty = difficulty,
                    starsEarned = preview.projectedStars,
                    performanceScore = preview.projectedScore,
                    previousBestStars = prevBestStars,
                    isNewStarRecord = preview.projectedStars > prevBestStars,
                    performanceBreakdown = preview.performanceBreakdown,
                    grade = preview.projectedGrade,
                    partnershipActivated = preview.partnership.isActive,
                    partnershipName = preview.partnership.definition?.passiveName?.takeIf { preview.partnership.isActive },
                    expeditionGemsEarned = preview.expeditionGems,
                    powerCoinsEarned = preview.powerCoins,
                    morphinCrystalsEarned = preview.morphinCrystals,
                    upgradeCoresEarned = preview.upgradeCores,
                    colorCrystalColor = preview.colorCrystalColor,
                    colorCrystalAmount = preview.colorCrystalAmount,
                    materialXEarned = preview.materialX,
                    passXpEarned = preview.passXp,
                    previousPassLevel = prevPassLevel,
                    newPassLevel = newPassLevel,
                    unlockedRangerId = unlockedRangerId,
                    unlockedShopRangerId = unlockedShopRangerId,
                )
            }.await()
            if (reportOrNull != null) {
                Result.success(reportOrNull)
            } else {
                Result.failure(IllegalStateException(recoveredDuplicateReason ?: "Expedition rewards were already collected."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimAllCompletedExpeditions(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        nowMs: Long,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        // Pre-identify candidate first-clear ranger docs for read-before-write inside the transaction
        val candidateFirstClearIds = ExpeditionCatalog.allExpeditions
            .mapNotNull { it.guaranteedFirstClearRangerId?.takeIf { id -> id.isNotBlank() } }
            .distinct()
        return try {
            val resultMsg = db.runTransaction { tx ->
                val rawLive = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val live = com.example.model.SecureRewardClaimEngine.repairProfileIntegrity(rawLive, nowMs)
                val readyEntries = live.activeExpeditions.entries.mapNotNull { (expKey, raw) ->
                    val decoded = ExpeditionEngine.decodeDeployment(raw, fallbackExpeditionId = expKey)
                    if (decoded == null) {
                        Triple(expKey, null as ActiveExpeditionDeployment?, true)
                    } else if (decoded.isReady(nowMs)) {
                        Triple(expKey, decoded, false)
                    } else {
                        null
                    }
                }
                if (readyEntries.isEmpty()) {
                    throw IllegalStateException("No completed Expeditions are ready to claim.")
                }

                // Read any potentially relevant first-clear ranger docs BEFORE any transaction writes
                val neededRangerIds = readyEntries.mapNotNull { (expKey, dep, _) ->
                    val def = dep?.let { ExpeditionCatalog.getExpedition(it.expeditionId.ifBlank { expKey }) }
                    val fcId = def?.guaranteedFirstClearRangerId?.takeIf { it.isNotBlank() }
                    if (fcId != null && (live.completedExpeditionCounts[def.id] ?: 0L) == 0L && fcId in candidateFirstClearIds) {
                        fcId
                    } else {
                        null
                    }
                }.distinct()
                val rangerSnaps = neededRangerIds.associateWith { rId ->
                    tx.get(userRef.collection("rangers").document(rId))
                }

                var totalGems = 0L
                var totalCoins = 0L
                var totalCrystals = 0L
                var totalCores = 0L
                var totalPassXp = 0L
                var totalMatX = 0L
                val nextColorGems = live.colorGems.toMutableMap()
                val nextMats = live.zordMaterials.toMutableMap()
                val nextActive = live.activeExpeditions.toMutableMap()
                val nextCounts = live.completedExpeditionCounts.toMutableMap()
                val nextStats = live.expeditionStats.toMutableMap()
                val nextBestStars = live.expeditionBestStars.toMutableMap()
                val nextBestScores = live.expeditionBestScores.toMutableMap()
                val newlyClaimedLedgerKeys = mutableListOf<String>()
                val existingLedger = live.claimedRewardLedger.toMutableSet()
                val firstClearRangerIds = mutableListOf<String>()
                var claimedCount = 0
                var cleanedStaleCount = 0

                readyEntries.forEach { (expKey, deployment, corrupted) ->
                    if (corrupted || deployment == null) {
                        nextActive.remove(expKey)
                        cleanedStaleCount += 1
                        return@forEach
                    }
                    val def = ExpeditionCatalog.getExpedition(deployment.expeditionId.ifBlank { expKey })
                    if (def == null) {
                        nextActive.remove(expKey)
                        cleanedStaleCount += 1
                        return@forEach
                    }
                    val deployClaimKey = ExpeditionEngine.deploymentClaimKey(def.id, deployment.startedAtMs)
                    if (deployClaimKey in existingLedger) {
                        // Already collected earlier; clear stale slot cleanly without duplicating rewards
                        nextActive.remove(expKey)
                        nextActive.remove(def.id)
                        cleanedStaleCount += 1
                        return@forEach
                    }
                    existingLedger.add(deployClaimKey)
                    newlyClaimedLedgerKeys.add(deployClaimKey)

                    val difficulty = ExpeditionDifficulty.fromKey(deployment.difficultyKey)
                    val preview = ExpeditionEngine.evaluateDeployment(
                        expedition = def,
                        difficulty = difficulty,
                        rangerId = deployment.rangerId,
                        zordId = deployment.zordId.takeIf { it.isNotBlank() },
                        ownedRangers = ownedRangers,
                        ownedZords = ownedZords,
                        profile = live.copy(completedExpeditionCounts = nextCounts),
                    )
                    val clampedPassXp = preview.passXp.toLong().coerceIn(0L, SecureRewardClaimEngine.MAX_SINGLE_EXPEDITION_PASS_XP)
                    claimedCount += 1
                    totalGems += preview.expeditionGems.toLong()
                    totalCoins += preview.powerCoins.toLong()
                    totalCrystals += preview.morphinCrystals.toLong()
                    totalCores += preview.upgradeCores.toLong()
                    totalPassXp += clampedPassXp
                    totalMatX += preview.materialX.toLong()
                    val cKey = preview.colorCrystalColor.crystalKey(GemTier.SMALL)
                    nextColorGems[cKey] = (nextColorGems[cKey] ?: 0L) + preview.colorCrystalAmount.toLong()
                    if (preview.materialX > 0) {
                        nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + preview.materialX.toLong()
                    }
                    val prevCount = nextCounts[def.id] ?: 0L
                    nextCounts[def.id] = prevCount + 1L
                    nextActive.remove(expKey)
                    nextActive.remove(def.id)

                    val expRecordKey = PerformanceRatingConfig.expeditionRecordKey(def.id, difficulty)
                    nextBestStars[expRecordKey] = max(nextBestStars[expRecordKey] ?: 0L, preview.projectedStars.toLong())
                    nextBestScores[expRecordKey] = max(nextBestScores[expRecordKey] ?: 0L, preview.projectedScore.toLong())

                    nextStats[ExpeditionCatalog.STAT_TOTAL_COMPLETED] =
                        (nextStats[ExpeditionCatalog.STAT_TOTAL_COMPLETED] ?: 0L) + 1L
                    if (deployment.zordId.isNotBlank()) {
                        nextStats[ExpeditionCatalog.STAT_ZORD_DEPLOYMENTS] =
                            (nextStats[ExpeditionCatalog.STAT_ZORD_DEPLOYMENTS] ?: 0L) + 1L
                    }
                    if (preview.projectedStars >= 3) {
                        nextStats[ExpeditionCatalog.STAT_GRADE_B_PLUS] =
                            (nextStats[ExpeditionCatalog.STAT_GRADE_B_PLUS] ?: 0L) + 1L
                    }
                    if (preview.projectedStars >= 5) {
                        nextStats[ExpeditionCatalog.STAT_GRADE_S] =
                            (nextStats[ExpeditionCatalog.STAT_GRADE_S] ?: 0L) + 1L
                    }
                    if (def.isFeaturedSeason) {
                        nextStats[ExpeditionCatalog.STAT_TURBO_COMPLETED] =
                            (nextStats[ExpeditionCatalog.STAT_TURBO_COMPLETED] ?: 0L) + 1L
                    }
                    val firstClearRangerId = def.guaranteedFirstClearRangerId
                    if (!firstClearRangerId.isNullOrBlank() && prevCount == 0L) {
                        firstClearRangerIds += firstClearRangerId
                    }
                }

                if (claimedCount == 0 && cleanedStaleCount == 0) {
                    throw IllegalStateException("No completed Expeditions are ready to claim.")
                }

                if (claimedCount == 0) {
                    tx.update(
                        userRef,
                        mapOf(
                            "activeExpeditions" to nextActive,
                            "claimedExpeditionPassLevels" to live.claimedExpeditionPassLevels,
                            "claimedRewardLedger" to live.claimedRewardLedger,
                            "expeditionPassXp" to live.expeditionPassXp,
                            "rewardIntegrityRepairedVersion" to live.rewardIntegrityRepairedVersion,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    return@runTransaction "Cleared $cleanedStaleCount already-collected Expedition slot(s)."
                }

                val todayKey = DailyMissionCatalog.currentUtcDateKey(nowMs)
                val weekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey(nowMs)
                val nextDailyProgress = if (live.dailyResetKey == todayKey) {
                    live.dailyProgress.toMutableMap()
                } else {
                    mutableMapOf()
                }
                nextDailyProgress["expeditions_completed"] =
                    (nextDailyProgress["expeditions_completed"] ?: 0L) + claimedCount.toLong()
                val nextCombatStats = live.combatStats.toMutableMap()
                val weeklyExpKey = "wk_${weekKey.replace('-', '_')}_expeditions"
                nextCombatStats[weeklyExpKey] = (nextCombatStats[weeklyExpKey] ?: 0L) + claimedCount.toLong()

                val profileUpdates = mutableMapOf<String, Any>(
                    "expeditionGems" to live.expeditionGems + totalGems,
                    "powerCoins" to live.powerCoins + totalCoins,
                    "morphinCrystals" to live.morphinCrystals + totalCrystals,
                    "upgradeCores" to live.upgradeCores + totalCores,
                    "colorGems" to nextColorGems,
                    "zordMaterials" to nextMats,
                    "activeExpeditions" to nextActive,
                    "completedExpeditionCounts" to nextCounts,
                    "expeditionPassXp" to live.expeditionPassXp + totalPassXp,
                    "claimedExpeditionPassLevels" to live.claimedExpeditionPassLevels,
                    "expeditionStats" to nextStats,
                    "expeditionBestStars" to nextBestStars,
                    "expeditionBestScores" to nextBestScores,
                    "claimedRewardLedger" to SecureRewardClaimEngine.appendToLedger(live.claimedRewardLedger, newlyClaimedLedgerKeys),
                    "rewardIntegrityRepairedVersion" to live.rewardIntegrityRepairedVersion,
                    "dailyResetKey" to todayKey,
                    "dailyProgress" to nextDailyProgress,
                    "combatStats" to nextCombatStats,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (live.dailyResetKey != todayKey) {
                    profileUpdates["claimedDailyMissionIds"] = emptyList<String>()
                    profileUpdates["dailyCrystalTrialRuns"] = emptyMap<String, Long>()
                }
                tx.update(userRef, profileUpdates)

                firstClearRangerIds.distinct().forEach { firstClearRangerId ->
                    val rRef = userRef.collection("rangers").document(firstClearRangerId)
                    val rSnap = rangerSnaps[firstClearRangerId]
                    val alreadyUnlocked = rSnap != null && rSnap.exists() && rSnap.getBoolean("unlocked") == true
                    if (!alreadyUnlocked) {
                        if (rSnap != null && rSnap.exists()) {
                            tx.update(
                                rRef,
                                mapOf(
                                    "unlocked" to true,
                                    "level" to max(1L, rSnap.getLong("level") ?: 1L),
                                    "stars" to (rSnap.getLong("stars") ?: 1L).coerceIn(1L, 5L),
                                    "prestigeLevel" to max(0L, rSnap.getLong("prestigeLevel") ?: 0L),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                        } else {
                            tx.set(
                                rRef,
                                mapOf(
                                    "userId" to uid,
                                    "rangerId" to firstClearRangerId,
                                    "unlocked" to true,
                                    "shards" to 0L,
                                    "level" to 1L,
                                    "stars" to 1L,
                                    "prestigeLevel" to 0L,
                                    "moveRanks" to emptyMap<String, Long>(),
                                    "weaponRank" to 1L,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                        }
                    } else {
                        tx.update(
                            rRef,
                            mapOf(
                                "shards" to FieldValue.increment(15L),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
                val parts = buildList {
                    if (totalGems > 0L) add("+$totalGems Exp Gems")
                    if (totalCoins > 0L) add("+$totalCoins Coins")
                    if (totalCrystals > 0L) add("+$totalCrystals Crystals")
                    if (totalCores > 0L) add("+$totalCores Cores")
                    if (totalMatX > 0L) add("+$totalMatX Mat X")
                    if (totalPassXp > 0L) add("+$totalPassXp Exp Pass XP")
                }
                "Claimed $claimedCount Expedition(s): ${parts.joinToString(" • ")}"
            }.await()
            Result.success(resultMsg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun recallExpedition(
        profile: PlayerProfile,
        expeditionId: String,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            db.runTransaction { tx ->
                val rawLive = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val live = com.example.model.SecureRewardClaimEngine.repairProfileIntegrity(rawLive)
                if (expeditionId !in rawLive.activeExpeditions && expeditionId !in live.activeExpeditions) {
                    throw IllegalStateException("No active deployment to recall.")
                }
                val nextActive = live.activeExpeditions.toMutableMap().apply { remove(expeditionId) }
                tx.update(
                    userRef,
                    mapOf(
                        "activeExpeditions" to nextActive,
                        "rewardIntegrityRepairedVersion" to live.rewardIntegrityRepairedVersion,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimExpeditionPassLevel(
        profile: PlayerProfile,
        level: Int,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val levelDef = ExpeditionPassCatalog.getLevel(level)
            ?: return Result.failure(IllegalArgumentException("Invalid Expedition Pass level $level"))
        val userRef = db.collection("users").document(uid)
        return try {
            val resultMsg = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val rawLive = snap.toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val liveProfile = com.example.model.SecureRewardClaimEngine.repairProfileIntegrity(rawLive)
                val validation = com.example.model.SecureRewardClaimEngine.validateExpeditionPassLevelClaim(liveProfile, level)
                val claimId = when (validation) {
                    is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Eligible -> validation.claimId
                    is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Rejected ->
                        throw IllegalStateException(validation.reason)
                }
                val key = ExpeditionPassCatalog.levelClaimKey(level)
                val nextMats = liveProfile.zordMaterials.toMutableMap()
                if (levelDef.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + levelDef.materialX
                if (levelDef.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + levelDef.materialY
                if (levelDef.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + levelDef.materialZ
                val nextGems = liveProfile.colorGems.toMutableMap()
                if (levelDef.gemColor != null && levelDef.gemTier != null && levelDef.gemAmount > 0) {
                    val gKey = levelDef.gemColor.crystalKey(levelDef.gemTier)
                    nextGems[gKey] = (nextGems[gKey] ?: 0L) + levelDef.gemAmount.toLong()
                }
                val nextSuits = if (!levelDef.suitFormId.isNullOrBlank()) {
                    (liveProfile.unlockedSuitIds + levelDef.suitFormId).distinct()
                } else liveProfile.unlockedSuitIds
                val addedCosmetics = buildList {
                    if (!levelDef.cosmeticUnlockId.isNullOrBlank()) add(levelDef.cosmeticUnlockId)
                    if (level == ExpeditionPassCatalog.MAX_LEVEL) add("title_centurion_prime")
                }
                val nextCosmetics = if (addedCosmetics.isNotEmpty()) {
                    (liveProfile.unlockedCosmeticIds + addedCosmetics).distinct()
                } else liveProfile.unlockedCosmeticIds

                tx.update(
                    userRef,
                    mapOf(
                        "expeditionPassXp" to liveProfile.expeditionPassXp,
                        "claimedExpeditionPassLevels" to (liveProfile.claimedExpeditionPassLevels + key).distinct(),
                        "claimedRewardLedger" to com.example.model.SecureRewardClaimEngine.appendToLedger(liveProfile.claimedRewardLedger, listOf(claimId)),
                        "rewardIntegrityRepairedVersion" to liveProfile.rewardIntegrityRepairedVersion,
                        "expeditionGems" to liveProfile.expeditionGems + levelDef.expeditionGems.toLong(),
                        "powerCoins" to liveProfile.powerCoins + levelDef.powerCoins.toLong(),
                        "morphinCrystals" to liveProfile.morphinCrystals + levelDef.morphinCrystals.toLong(),
                        "upgradeCores" to liveProfile.upgradeCores + levelDef.upgradeCores.toLong(),
                        "zordAlloys" to liveProfile.zordAlloys + levelDef.zordAlloys.toLong(),
                        "zordMaterials" to nextMats,
                        "colorGems" to nextGems,
                        "unlockedSuitIds" to nextSuits,
                        "unlockedCosmeticIds" to nextCosmetics,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                "Lv. $level Claimed: ${levelDef.title}"
            }.await()
            Result.success(resultMsg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimExpeditionPassPrestige(
        profile: PlayerProfile,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val resultMsg = db.runTransaction { tx ->
                val rawLive = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val liveProfile = com.example.model.SecureRewardClaimEngine.repairProfileIntegrity(rawLive)
                val validation = com.example.model.SecureRewardClaimEngine.validateExpeditionPassPrestigeClaim(liveProfile)
                val claimId = when (validation) {
                    is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Eligible -> validation.claimId
                    is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Rejected ->
                        throw IllegalStateException(validation.reason)
                }
                val passSnap = ExpeditionPassCatalog.computeSnapshot(liveProfile)
                val nextClaimed = passSnap.prestigeClaimedCycles + 1
                val nextStats = liveProfile.expeditionStats.toMutableMap().apply {
                    this["prestige_claimed"] = nextClaimed.toLong()
                }
                val nextMats = liveProfile.zordMaterials.toMutableMap().apply {
                    this[ZordMaterialId.Z.key] = (this[ZordMaterialId.Z.key] ?: 0L) + ExpeditionPassCatalog.PRESTIGE_REWARD_MAT_Z.toLong()
                }
                tx.update(
                    userRef,
                    mapOf(
                        "expeditionPassXp" to liveProfile.expeditionPassXp,
                        "claimedExpeditionPassLevels" to liveProfile.claimedExpeditionPassLevels,
                        "claimedRewardLedger" to com.example.model.SecureRewardClaimEngine.appendToLedger(liveProfile.claimedRewardLedger, listOf(claimId)),
                        "rewardIntegrityRepairedVersion" to liveProfile.rewardIntegrityRepairedVersion,
                        "expeditionGems" to liveProfile.expeditionGems + ExpeditionPassCatalog.PRESTIGE_REWARD_EXPEDITION_GEMS.toLong(),
                        "morphinCrystals" to liveProfile.morphinCrystals + ExpeditionPassCatalog.PRESTIGE_REWARD_CRYSTALS.toLong(),
                        "powerCoins" to liveProfile.powerCoins + ExpeditionPassCatalog.PRESTIGE_REWARD_COINS.toLong(),
                        "zordMaterials" to nextMats,
                        "expeditionStats" to nextStats,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                "Prestige Cache #$nextClaimed: +${ExpeditionPassCatalog.PRESTIGE_REWARD_EXPEDITION_GEMS} Exp Gems • +${ExpeditionPassCatalog.PRESTIGE_REWARD_MAT_Z} Mat Z"
            }.await()
            Result.success(resultMsg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimAllExpeditionPassRewards(
        profile: PlayerProfile,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val resultMsg = db.runTransaction { tx ->
                val rawLive = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val liveProfile = com.example.model.SecureRewardClaimEngine.repairProfileIntegrity(rawLive)
                val passSnap = ExpeditionPassCatalog.computeSnapshot(liveProfile)
                val addedClaimIds = mutableListOf<String>()
                val claimableLevels = (1..passSnap.currentLevel)
                    .mapNotNull { lvl ->
                        val check = com.example.model.SecureRewardClaimEngine.validateExpeditionPassLevelClaim(liveProfile, lvl)
                        if (check is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Eligible) {
                            addedClaimIds += check.claimId
                            ExpeditionPassCatalog.getLevel(lvl)
                        } else null
                    }
                val eligiblePrestige = mutableListOf<Int>()
                for (offset in 1..passSnap.claimablePrestigeCycles) {
                    val cycleIdx = passSnap.prestigeClaimedCycles + offset
                    val pid = com.example.model.SecureRewardClaimEngine.expeditionPassPrestigeClaimId(cycleIdx)
                    if (pid !in liveProfile.claimedRewardLedger) {
                        eligiblePrestige += cycleIdx
                        addedClaimIds += pid
                    }
                }
                val claimablePrestige = eligiblePrestige.size
                if (claimableLevels.isEmpty() && claimablePrestige <= 0) {
                    throw IllegalStateException("No unlocked Expedition Pass rewards ready to claim!")
                }

                val addedKeys = mutableListOf<String>()
                var expGemsDelta = 0L
                var coinsDelta = 0L
                var crystalsDelta = 0L
                var coresDelta = 0L
                var alloysDelta = 0L
                val nextMats = liveProfile.zordMaterials.toMutableMap()
                val nextGems = liveProfile.colorGems.toMutableMap()
                val nextSuits = liveProfile.unlockedSuitIds.toMutableList()
                val nextCosmetics = liveProfile.unlockedCosmeticIds.toMutableList()

                for (lvl in claimableLevels) {
                    addedKeys += ExpeditionPassCatalog.levelClaimKey(lvl.level)
                    expGemsDelta += lvl.expeditionGems
                    coinsDelta += lvl.powerCoins
                    crystalsDelta += lvl.morphinCrystals
                    coresDelta += lvl.upgradeCores
                    alloysDelta += lvl.zordAlloys
                    if (lvl.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + lvl.materialX
                    if (lvl.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + lvl.materialY
                    if (lvl.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + lvl.materialZ
                    if (lvl.gemColor != null && lvl.gemTier != null && lvl.gemAmount > 0) {
                        val gKey = lvl.gemColor.crystalKey(lvl.gemTier)
                        nextGems[gKey] = (nextGems[gKey] ?: 0L) + lvl.gemAmount.toLong()
                    }
                    if (!lvl.suitFormId.isNullOrBlank() && lvl.suitFormId !in nextSuits) nextSuits += lvl.suitFormId
                    if (!lvl.cosmeticUnlockId.isNullOrBlank() && lvl.cosmeticUnlockId !in nextCosmetics) nextCosmetics += lvl.cosmeticUnlockId
                    if (lvl.level == ExpeditionPassCatalog.MAX_LEVEL && "title_centurion_prime" !in nextCosmetics) nextCosmetics += "title_centurion_prime"
                }

                val nextStats = liveProfile.expeditionStats.toMutableMap()
                if (claimablePrestige > 0) {
                    expGemsDelta += claimablePrestige.toLong() * ExpeditionPassCatalog.PRESTIGE_REWARD_EXPEDITION_GEMS
                    crystalsDelta += claimablePrestige.toLong() * ExpeditionPassCatalog.PRESTIGE_REWARD_CRYSTALS
                    coinsDelta += claimablePrestige.toLong() * ExpeditionPassCatalog.PRESTIGE_REWARD_COINS
                    nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) +
                        claimablePrestige.toLong() * ExpeditionPassCatalog.PRESTIGE_REWARD_MAT_Z
                    nextStats["prestige_claimed"] = (passSnap.prestigeClaimedCycles + claimablePrestige).toLong()
                }

                tx.update(
                    userRef,
                    mapOf(
                        "expeditionPassXp" to liveProfile.expeditionPassXp,
                        "claimedExpeditionPassLevels" to (liveProfile.claimedExpeditionPassLevels + addedKeys).distinct(),
                        "claimedRewardLedger" to com.example.model.SecureRewardClaimEngine.appendToLedger(liveProfile.claimedRewardLedger, addedClaimIds),
                        "rewardIntegrityRepairedVersion" to liveProfile.rewardIntegrityRepairedVersion,
                        "expeditionGems" to liveProfile.expeditionGems + expGemsDelta,
                        "powerCoins" to liveProfile.powerCoins + coinsDelta,
                        "morphinCrystals" to liveProfile.morphinCrystals + crystalsDelta,
                        "upgradeCores" to liveProfile.upgradeCores + coresDelta,
                        "zordAlloys" to liveProfile.zordAlloys + alloysDelta,
                        "zordMaterials" to nextMats,
                        "colorGems" to nextGems,
                        "unlockedSuitIds" to nextSuits.distinct(),
                        "unlockedCosmeticIds" to nextCosmetics.distinct(),
                        "expeditionStats" to nextStats,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                val parts = buildList {
                    if (claimableLevels.isNotEmpty()) add("${claimableLevels.size} Pass Lv.")
                    if (claimablePrestige > 0) add("$claimablePrestige Prestige")
                    if (expGemsDelta > 0) add("+$expGemsDelta Exp Gems")
                    if (coinsDelta > 0) add("+$coinsDelta Coins")
                    if (crystalsDelta > 0) add("+$crystalsDelta Crystals")
                }
                "Claimed All: ${parts.joinToString(" • ")}"
            }.await()
            Result.success(resultMsg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun purchaseExpeditionShopItem(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        listingId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val listing = ExpeditionShopCatalog.getListing(listingId)
            ?: return Result.failure(IllegalArgumentException("Unknown Expedition Shop item"))
        if (!ExpeditionShopCatalog.isListingUnlocked(listing, profile)) {
            return Result.failure(IllegalStateException(ExpeditionShopCatalog.lockReason(listing)))
        }
        if (profile.expeditionGems < listing.expeditionGemPrice) {
            return Result.failure(
                IllegalStateException("Need ${listing.expeditionGemPrice} Expedition Gems (have ${profile.expeditionGems})!"),
            )
        }
        val userRef = db.collection("users").document(uid)
        return try {
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "expeditionGems" to max(0L, profile.expeditionGems - listing.expeditionGemPrice),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            val summary: String
            if (listing.isZord) {
                val zRef = userRef.collection("zords").document(listing.targetId)
                val zSnap = zRef.get().await()
                val alreadyUnlocked = zSnap.exists() && zSnap.getBoolean("unlocked") == true
                if (listing.autoAssembleZordIfLocked && !alreadyUnlocked) {
                    if (zSnap.exists()) {
                        batch.update(
                            zRef,
                            mapOf(
                                "unlocked" to true,
                                "level" to 1L,
                                "stars" to 1L,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        batch.set(
                            zRef,
                            mapOf(
                                "userId" to uid,
                                "zordId" to listing.targetId,
                                "unlocked" to true,
                                "shards" to 0L,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "reactorTier" to 1L,
                                "chassisTier" to 1L,
                                "passiveRanks" to emptyMap<String, Long>(),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                    summary = "Assembled ${listing.title}!"
                } else {
                    if (zSnap.exists()) {
                        batch.update(
                            zRef,
                            mapOf(
                                "shards" to FieldValue.increment(listing.gemQuantity.toLong()),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        batch.set(
                            zRef,
                            mapOf(
                                "userId" to uid,
                                "zordId" to listing.targetId,
                                "unlocked" to false,
                                "shards" to listing.gemQuantity.toLong(),
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "reactorTier" to 1L,
                                "chassisTier" to 1L,
                                "passiveRanks" to emptyMap<String, Long>(),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                    summary = "Acquired +${listing.gemQuantity} ${listing.title} Gems!"
                }
            } else {
                val rRef = userRef.collection("rangers").document(listing.targetId)
                val rSnap = rRef.get().await()
                if (rSnap.exists()) {
                    batch.update(
                        rRef,
                        mapOf(
                            "shards" to FieldValue.increment(listing.gemQuantity.toLong()),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                } else {
                    batch.set(
                        rRef,
                        mapOf(
                            "userId" to uid,
                            "rangerId" to listing.targetId,
                            "unlocked" to false,
                            "shards" to listing.gemQuantity.toLong(),
                            "level" to 1L,
                            "stars" to 1L,
                            "prestigeLevel" to 0L,
                            "moveRanks" to emptyMap<String, Long>(),
                            "weaponRank" to 1L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                summary = "Acquired +${listing.gemQuantity} ${listing.title}!"
            }
            batch.commit().await()
            Result.success(summary)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun toggleWeaponEnhancement(
        owned: OwnedRanger,
        enhancementId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val rangerRef = db.collection("users").document(uid).collection("rangers").document(owned.rangerId)
        return try {
            if (!owned.unlocked) return Result.failure(IllegalStateException("Unlock this Ranger first."))
            val enh = WeaponOverhaulCatalog.enhancementsFor(owned.rangerId)
                .firstOrNull { it.id == enhancementId }
                ?: return Result.failure(IllegalArgumentException("Enhancement not found for this Ranger."))
            if (owned.weaponRank.toInt() < enh.unlockWeaponLevel) {
                return Result.failure(IllegalStateException("Requires Weapon Lv.${enh.unlockWeaponLevel} to unlock ${enh.title}."))
            }
            val current = owned.equippedWeaponEnhancements.toMutableList()
            val message: String
            if (enhancementId in current) {
                current.remove(enhancementId)
                message = "Unequipped ${enh.title}."
            } else {
                if (current.size >= WeaponOverhaulCatalog.MAX_EQUIPPED_ENHANCEMENTS) {
                    return Result.failure(
                        IllegalStateException("Maximum ${WeaponOverhaulCatalog.MAX_EQUIPPED_ENHANCEMENTS} weapon enhancements equipped. Unequip one first."),
                    )
                }
                current.add(enhancementId)
                message = "Equipped ${enh.title}!"
            }
            rangerRef.update(
                mapOf(
                    "equippedWeaponEnhancements" to current,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(message)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, rangerRef.path)
            Result.failure(e)
        }
    }

    override suspend fun setMissionSelectedDifficulty(
        profile: PlayerProfile,
        missionId: String,
        difficulty: StoryDifficulty,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            if (!StoryDifficultyEngine.isDifficultyUnlocked(
                    missionId = missionId,
                    difficulty = difficulty,
                    missionStars = profile.missionStars,
                    difficultyClears = profile.missionDifficultyClears,
                )
            ) {
                return Result.failure(IllegalStateException("${difficulty.label} difficulty is still locked for this mission."))
            }
            val nextMap = profile.missionSelectedDifficulties + (missionId to difficulty.id)
            userRef.update(
                mapOf(
                    "missionSelectedDifficulties" to nextMap,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun recordCodexBattleObservations(
        profile: PlayerProfile,
        codexDelta: Map<String, String>,
        bossAdaptationUpdates: Map<String, String>,
    ): Result<Unit> {
        if (codexDelta.isEmpty() && bossAdaptationUpdates.isEmpty()) return Result.success(Unit)
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val mergedCodex = profile.codexDiscoveries.toMutableMap()
            codexDelta.forEach { (enemyKey, encodedDelta) ->
                val existing = CodexEnemyRecord.decode(enemyKey, mergedCodex[enemyKey])
                val incoming = CodexEnemyRecord.decode(enemyKey, encodedDelta)
                mergedCodex[enemyKey] = existing.merge(incoming).encode()
            }
            val mergedBossMemory = profile.bossAdaptationMemory.toMutableMap()
            bossAdaptationUpdates.forEach { (bossKey, encoded) ->
                mergedBossMemory[bossKey] = encoded
            }
            userRef.update(
                mapOf(
                    "codexDiscoveries" to mergedCodex,
                    "bossAdaptationMemory" to mergedBossMemory,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimCodexReward(
        profile: PlayerProfile,
        rewardKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            if (rewardKey in profile.claimedCodexRewards) {
                return Result.failure(IllegalStateException("Codex reward already claimed."))
            }
            val reward = CombatCodexEngine.findRewardByKey(rewardKey)
                ?: return Result.failure(IllegalArgumentException("Unknown Codex reward."))
            val summary = CombatCodexEngine.buildSummary(
                codexDiscoveries = profile.codexDiscoveries,
                claimedCodexRewards = profile.claimedCodexRewards,
            )
            if (!CombatCodexEngine.isRewardEligible(rewardKey, summary, profile.claimedCodexRewards)) {
                return Result.failure(IllegalStateException("Research target not yet reached."))
            }
            val nextGems = profile.colorGems.toMutableMap()
            if (reward.gemColor != null && reward.gemTier != null && reward.gemAmount > 0) {
                val key = reward.gemColor.crystalKey(reward.gemTier)
                nextGems[key] = (nextGems[key] ?: 0L) + reward.gemAmount.toLong()
            }
            val nextSuits = if (!reward.suitFormId.isNullOrBlank()) {
                (profile.unlockedSuitIds + reward.suitFormId).distinct().take(150)
            } else {
                profile.unlockedSuitIds
            }
            val unlockedSuitName = reward.suitFormId?.let { BattlePassCatalog.getSuitForm(it)?.name }
            val updates = mutableMapOf<String, Any>(
                "powerCoins" to (profile.powerCoins + reward.coins.toLong()),
                "morphinCrystals" to (profile.morphinCrystals + reward.crystals.toLong()),
                "upgradeCores" to (profile.upgradeCores + reward.upgradeCores.toLong()),
                "zordAlloys" to (profile.zordAlloys + reward.zordAlloys.toLong()),
                "supplyKeys" to (profile.supplyKeys + reward.supplyKeys.toLong()),
                "colorGems" to nextGems,
                "unlockedSuitIds" to nextSuits,
                "claimedCodexRewards" to (profile.claimedCodexRewards + rewardKey).distinct(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userRef.update(updates).await()
            val suitSuffix = if (unlockedSuitName != null) " • Unlocked Suit: $unlockedSuitName!" else ""
            Result.success("Claimed ${reward.title}!$suitSuffix")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimAllCodexRewards(
        profile: PlayerProfile,
        section: CodexRewardSection,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val summary = CombatCodexEngine.buildSummary(
                codexDiscoveries = profile.codexDiscoveries,
                claimedCodexRewards = profile.claimedCodexRewards,
            )
            val claimableKeys = CombatCodexEngine.claimableRewardKeysForSection(
                summary = summary,
                claimedCodexRewards = profile.claimedCodexRewards,
                section = section,
            )
            if (claimableKeys.isEmpty()) {
                return Result.failure(IllegalStateException("No claimable Combat Codex ${section.label} rewards."))
            }
            var totalCoins = 0L
            var totalCrystals = 0L
            var totalCores = 0L
            var totalAlloys = 0L
            var totalKeys = 0L
            val nextGems = profile.colorGems.toMutableMap()
            val nextSuits = profile.unlockedSuitIds.toMutableList()
            val newlyUnlockedSuitNames = mutableListOf<String>()
            val claimedNow = mutableListOf<String>()
            claimableKeys.forEach { key ->
                val reward = CombatCodexEngine.findRewardByKey(key) ?: return@forEach
                claimedNow += key
                totalCoins += reward.coins.toLong()
                totalCrystals += reward.crystals.toLong()
                totalCores += reward.upgradeCores.toLong()
                totalAlloys += reward.zordAlloys.toLong()
                totalKeys += reward.supplyKeys.toLong()
                if (reward.gemColor != null && reward.gemTier != null && reward.gemAmount > 0) {
                    val cKey = reward.gemColor.crystalKey(reward.gemTier)
                    nextGems[cKey] = (nextGems[cKey] ?: 0L) + reward.gemAmount.toLong()
                }
                if (!reward.suitFormId.isNullOrBlank() && reward.suitFormId !in nextSuits) {
                    nextSuits += reward.suitFormId
                    BattlePassCatalog.getSuitForm(reward.suitFormId)?.name?.let { newlyUnlockedSuitNames += it }
                }
            }
            if (claimedNow.isEmpty()) {
                return Result.failure(IllegalStateException("No claimable Combat Codex ${section.label} rewards."))
            }
            val updates = mutableMapOf<String, Any>(
                "powerCoins" to (profile.powerCoins + totalCoins),
                "morphinCrystals" to (profile.morphinCrystals + totalCrystals),
                "upgradeCores" to (profile.upgradeCores + totalCores),
                "zordAlloys" to (profile.zordAlloys + totalAlloys),
                "supplyKeys" to (profile.supplyKeys + totalKeys),
                "colorGems" to nextGems,
                "unlockedSuitIds" to nextSuits.distinct().take(150),
                "claimedCodexRewards" to (profile.claimedCodexRewards + claimedNow).distinct(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userRef.update(updates).await()
            val parts = buildList {
                if (totalCoins > 0L) add("+$totalCoins Coins")
                if (totalCrystals > 0L) add("+$totalCrystals Crystals")
                if (totalCores > 0L) add("+$totalCores Cores")
                if (totalAlloys > 0L) add("+$totalAlloys Alloys")
                if (totalKeys > 0L) add("+$totalKeys Keys")
                if (newlyUnlockedSuitNames.isNotEmpty()) add("+${newlyUnlockedSuitNames.size} Alt Suit(s)")
            }
            Result.success("Claimed ${claimedNow.size} Codex ${section.label} Reward(s): ${parts.joinToString(" • ")}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun setZordForm(
        owned: OwnedZord,
        formId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (!owned.unlocked) return Result.failure(IllegalStateException("Unlock this Zord before transforming."))
        if (!ZordTransformationCatalog.isValidFormFor(owned.zordId, formId)) {
            return Result.failure(IllegalArgumentException("Invalid transformation mode for ${owned.zordId}."))
        }
        val spec = ZordTransformationCatalog.specFor(owned.zordId)
            ?: return Result.failure(IllegalArgumentException("This Zord does not have alternate transformation forms."))
        val formDef = spec.formById(formId)
        val zordRef = db.collection("users").document(uid).collection("zords").document(owned.zordId)
        return try {
            zordRef.update(
                mapOf(
                    "selectedFormId" to formDef.formId,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success("${GameCatalog.getZord(owned.zordId)?.name ?: owned.zordId} transformed to ${formDef.displayName}!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, zordRef.path)
            Result.failure(e)
        }
    }

    override suspend fun recordSpecialOpsResult(
        profile: PlayerProfile,
        operationId: String,
        difficulty: SpecialOpsDifficulty,
        weekKey: String,
        victory: Boolean,
        usedZordPhase: Boolean,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val op = SpecialOpsCatalog.operationById(operationId)
            ?: return Result.failure(IllegalArgumentException("Unknown Special Operation: $operationId"))
        val userRef = db.collection("users").document(uid)
        val sameWeek = profile.specOpsWeekKey == weekKey
        // Weekly rollover resets weekly clear/challenge counters while strictly preserving Spec Ops Crystals & lifetime unlocks!
        val baseWeeklyClears = if (sameWeek) profile.specOpsWeeklyClears.toMutableMap() else mutableMapOf()
        val baseDiffClears = if (sameWeek) profile.specOpsDifficultyClears.toMutableMap() else mutableMapOf()
        val baseChallengeProg = if (sameWeek) profile.specOpsChallengeProgress.toMutableMap() else mutableMapOf()
        val baseClaimedChallenges = if (sameWeek) profile.specOpsClaimedChallenges else emptyList()
        val baseShopPurchases = if (sameWeek) {
            profile.specOpsShopPurchases
        } else {
            profile.specOpsShopPurchases.filterKeys { it.startsWith("life_") }
        }

        return try {
            val batch = db.batch()
            if (!victory) {
                batch.update(
                    userRef,
                    mapOf(
                        "powerCoins" to (profile.powerCoins + 55L),
                        "passXp" to (profile.passXp + 25L),
                        "specOpsWeekKey" to weekKey,
                        "specOpsWeeklyClears" to baseWeeklyClears,
                        "specOpsDifficultyClears" to baseDiffClears,
                        "specOpsChallengeProgress" to baseChallengeProg,
                        "specOpsClaimedChallenges" to baseClaimedChallenges,
                        "specOpsShopPurchases" to baseShopPurchases,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                batch.commit().await()
                return Result.success("Consolation supplies recovered (+55 Coins).")
            }

            val clearKey = SpecialOpsCatalog.difficultyClearKey(weekKey, operationId, difficulty)
            val isFirstClear = (baseDiffClears[clearKey] ?: 0L) == 0L
            val arenaBonus = when (op.arenaMode) {
                com.example.model.SpecialOpsArenaMode.STANDARD_ARENA ->
                    if (isFirstClear) SpecialOpsCatalog.activeStandardArenaModifier(weekKey).crystalBonus else 10L
                com.example.model.SpecialOpsArenaMode.APEX_ARENA ->
                    if (isFirstClear) SpecialOpsCatalog.activeApexArenaModifier(weekKey).crystalBonus else 15L
                com.example.model.SpecialOpsArenaMode.ROTATING_OPERATION -> 0L
            }
            val crystalsEarned = (if (isFirstClear) difficulty.firstClearCrystals else difficulty.repeatClearCrystals) + arenaBonus
            val coinsEarned = (difficulty.bonusCoins + op.arenaTier * 120).toLong()
            val alloysEarned = (difficulty.bonusAlloys + (if (op.arenaMode != com.example.model.SpecialOpsArenaMode.ROTATING_OPERATION) 1 else 0)).toLong()
            val coresEarned = (difficulty.bonusCores + (if (op.arenaMode != com.example.model.SpecialOpsArenaMode.ROTATING_OPERATION) 1 else 0)).toLong()
            val passXpEarned = (110 + difficulty.ordinal * 45).toLong()
            val shardQty = (op.rewardShardAmount + difficulty.ordinal).toLong()

            baseWeeklyClears[operationId] = (baseWeeklyClears[operationId] ?: 0L) + 1L
            baseDiffClears[clearKey] = (baseDiffClears[clearKey] ?: 0L) + 1L
            baseChallengeProg["ops_clears"] = (baseChallengeProg["ops_clears"] ?: 0L) + 1L
            if (op.arenaMode == com.example.model.SpecialOpsArenaMode.STANDARD_ARENA) {
                baseChallengeProg["standard_arena_clears"] = (baseChallengeProg["standard_arena_clears"] ?: 0L) + 1L
            }
            if (op.arenaMode == com.example.model.SpecialOpsArenaMode.APEX_ARENA) {
                baseChallengeProg["apex_arena_clears"] = (baseChallengeProg["apex_arena_clears"] ?: 0L) + 1L
            }
            if (difficulty.ordinal >= SpecialOpsDifficulty.VETERAN.ordinal) {
                baseChallengeProg["veteran_plus_clears"] = (baseChallengeProg["veteran_plus_clears"] ?: 0L) + 1L
            }
            if (difficulty.ordinal >= SpecialOpsDifficulty.NIGHTFALL.ordinal) {
                baseChallengeProg["nightfall_clears"] = (baseChallengeProg["nightfall_clears"] ?: 0L) + 1L
            }
            if (difficulty == SpecialOpsDifficulty.MASTER) {
                baseChallengeProg["master_clears"] = (baseChallengeProg["master_clears"] ?: 0L) + 1L
            }
            if ((op.isZordOperation || usedZordPhase) && op.allowZords) {
                baseChallengeProg["zord_ops_clears"] = (baseChallengeProg["zord_ops_clears"] ?: 0L) + 1L
            }

            val permanentAssignments = SpecialOpsWeaponCatalog.ensureCompleteAssignments(profile.specOpsMissionWeaponAssignments)
            var nextUnlockedWeapons = profile.unlockedMachineWeaponIds
            var extraCrystalsFromDupWeapon = 0L
            var weaponDropBanner = ""
            if (difficulty == SpecialOpsDifficulty.MASTER && op.arenaMode == com.example.model.SpecialOpsArenaMode.ROTATING_OPERATION) {
                val assignedWeapon = SpecialOpsWeaponCatalog.assignedWeaponForMission(operationId, permanentAssignments)
                if (assignedWeapon != null && !assignedWeapon.isSoloArenaExclusive) {
                    val roll = kotlin.random.Random.nextInt(100)
                    if (roll < assignedWeapon.masterDropChancePct) {
                        if (assignedWeapon.id in nextUnlockedWeapons) {
                            extraCrystalsFromDupWeapon = 65L
                            weaponDropBanner = " • Duplicate ${assignedWeapon.name} (+65 Spec Ops Crystals)"
                        } else {
                            nextUnlockedWeapons = (nextUnlockedWeapons + assignedWeapon.id).distinct()
                            weaponDropBanner = " • EXCLUSIVE DROP: ${assignedWeapon.name}!"
                        }
                    }
                }
            }

            val todayKey = DailyMissionCatalog.currentUtcDateKey()
            val terraWeekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey()
            val nextDailyProgress = if (profile.dailyResetKey == todayKey) {
                profile.dailyProgress.toMutableMap()
            } else {
                mutableMapOf()
            }
            nextDailyProgress["battles_won"] = (nextDailyProgress["battles_won"] ?: 0L) + 1L
            val nextCombatStats = profile.combatStats.toMutableMap()
            val wkBattlesKey = com.example.model.TerraVentureCatalog.weeklyStatKey("battles_won", terraWeekKey)
            nextCombatStats[wkBattlesKey] = (nextCombatStats[wkBattlesKey] ?: 0L) + 1L
            if ((op.isZordOperation || usedZordPhase) && op.allowZords) {
                nextDailyProgress["zord_deploys"] = (nextDailyProgress["zord_deploys"] ?: 0L) + 1L
                nextCombatStats["zord_deploys"] = (nextCombatStats["zord_deploys"] ?: 0L) + 1L
                val wkZordKey = com.example.model.TerraVentureCatalog.weeklyStatKey("zord_deploys", terraWeekKey)
                nextCombatStats[wkZordKey] = (nextCombatStats[wkZordKey] ?: 0L) + 1L
            }

            val specOpsUpdates = mutableMapOf<String, Any>(
                "specOpsCrystals" to (profile.specOpsCrystals + crystalsEarned + extraCrystalsFromDupWeapon),
                "powerCoins" to (profile.powerCoins + coinsEarned),
                "zordAlloys" to (profile.zordAlloys + alloysEarned),
                "upgradeCores" to (profile.upgradeCores + coresEarned),
                "passXp" to (profile.passXp + passXpEarned),
                "totalBattlesWon" to (profile.totalBattlesWon + 1L),
                "dailyResetKey" to todayKey,
                "dailyProgress" to nextDailyProgress,
                "combatStats" to nextCombatStats,
                "specOpsWeekKey" to weekKey,
                "specOpsWeeklyClears" to baseWeeklyClears,
                "specOpsDifficultyClears" to baseDiffClears,
                "specOpsChallengeProgress" to baseChallengeProg,
                "specOpsClaimedChallenges" to baseClaimedChallenges,
                "specOpsShopPurchases" to baseShopPurchases,
                "specOpsMissionWeaponAssignments" to permanentAssignments,
                "unlockedMachineWeaponIds" to nextUnlockedWeapons,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (profile.dailyResetKey != todayKey) {
                specOpsUpdates["claimedDailyMissionIds"] = emptyList<String>()
                specOpsUpdates["dailyCrystalTrialRuns"] = emptyMap<String, Long>()
            }
            val specOpsMasterXp = com.example.model.TerraVentureCatalog.specOpsMasterXpReward(difficulty.ordinal)
            com.example.model.TerraVentureCatalog.applyMasterXp(profile, specOpsMasterXp)?.let { mOut ->
                specOpsUpdates["masterLevels"] = mOut.newLevelsMap
                specOpsUpdates["masterXp"] = mOut.newXpMap
                specOpsUpdates["completedMasterIds"] = mOut.newCompletedIds
            }
            batch.update(userRef, specOpsUpdates)

            if (shardQty > 0L && op.rewardShardTargetId.isNotBlank()) {
                if (op.isZordShardReward) {
                    val zRef = userRef.collection("zords").document(op.rewardShardTargetId)
                    val zSnap = zRef.get().await()
                    if (zSnap.exists()) {
                        batch.update(zRef, mapOf("shards" to FieldValue.increment(shardQty), "updatedAt" to FieldValue.serverTimestamp()))
                    } else {
                        batch.set(
                            zRef,
                            mapOf(
                                "userId" to uid,
                                "zordId" to op.rewardShardTargetId,
                                "unlocked" to false,
                                "shards" to shardQty,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "reactorTier" to 1L,
                                "chassisTier" to 1L,
                                "passiveRanks" to emptyMap<String, Long>(),
                                "componentLevels" to emptyMap<String, Long>(),
                                "selectedFormId" to "",
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                } else {
                    val rRef = userRef.collection("rangers").document(op.rewardShardTargetId)
                    val rSnap = rRef.get().await()
                    if (rSnap.exists()) {
                        batch.update(rRef, mapOf("shards" to FieldValue.increment(shardQty), "updatedAt" to FieldValue.serverTimestamp()))
                    } else {
                        batch.set(
                            rRef,
                            mapOf(
                                "userId" to uid,
                                "rangerId" to op.rewardShardTargetId,
                                "unlocked" to false,
                                "shards" to shardQty,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "moveRanks" to emptyMap<String, Long>(),
                                "weaponRank" to 1L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
            }
            batch.commit().await()
            val tag = if (isFirstClear) "First Clear" else "Repeat Clear"
            Result.success("${op.title} [${difficulty.label}] ($tag): +${crystalsEarned + extraCrystalsFromDupWeapon} Spec Ops Crystals • +$coinsEarned Coins$weaponDropBanner")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimSpecialOpsChallenge(
        profile: PlayerProfile,
        challengeId: String,
        weekKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val challenge = SpecialOpsCatalog.weeklyChallengesForWeek(weekKey)
            .firstOrNull { it.id == challengeId }
            ?: return Result.failure(IllegalArgumentException("Unknown Special Ops weekly challenge."))
        val sameWeek = profile.specOpsWeekKey == weekKey
        val progressMap = if (sameWeek) profile.specOpsChallengeProgress else emptyMap()
        val claimedList = if (sameWeek) profile.specOpsClaimedChallenges else emptyList()
        if (challengeId in claimedList) {
            return Result.failure(IllegalStateException("Weekly challenge already claimed."))
        }
        val progress = progressMap[challenge.metricKey] ?: 0L
        if (progress < challenge.targetCount) {
            return Result.failure(IllegalStateException("Progress $progress/${challenge.targetCount} — complete more Special Ops first."))
        }
        val userRef = db.collection("users").document(uid)
        return try {
            userRef.update(
                mapOf(
                    "specOpsCrystals" to (profile.specOpsCrystals + challenge.rewardCrystals),
                    "powerCoins" to (profile.powerCoins + challenge.bonusCoins.toLong()),
                    "specOpsWeekKey" to weekKey,
                    "specOpsClaimedChallenges" to (claimedList + challengeId).distinct(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success("Claimed ${challenge.title}: +${challenge.rewardCrystals} Spec Ops Crystals • +${challenge.bonusCoins} Coins!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun purchaseSpecialOpsShopItem(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        listingId: String,
        weekKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val listing = SpecialOpsCatalog.shopListingById(listingId)
            ?: return Result.failure(IllegalArgumentException("Unknown Special Ops Shop item."))
        val sameWeek = profile.specOpsWeekKey == weekKey
        val effectivePurchases = if (sameWeek) {
            profile.specOpsShopPurchases.toMutableMap()
        } else {
            profile.specOpsShopPurchases.filterKeys { it.startsWith("life_") }.toMutableMap()
        }
        val purchaseKey = SpecialOpsCatalog.shopPurchaseCountKey(listing, weekKey)
        val currentCount = (effectivePurchases[purchaseKey] ?: 0L).toInt()
        if (listing.weeklyLimit > 0 && currentCount >= listing.weeklyLimit) {
            return Result.failure(
                IllegalStateException(
                    if (listing.isOneTimeLifetimeUnlock) "Already purchased this one-time unlock." else "Weekly purchase limit reached (${listing.weeklyLimit}/${listing.weeklyLimit}).",
                ),
            )
        }
        if (profile.specOpsCrystals < listing.crystalCost) {
            return Result.failure(
                IllegalStateException("Need ${listing.crystalCost} Spec Ops Crystals (have ${profile.specOpsCrystals})."),
            )
        }
        effectivePurchases[purchaseKey] = (currentCount + 1).toLong()
        val userRef = db.collection("users").document(uid)

        return try {
            val batch = db.batch()
            val profileUpdates = mutableMapOf<String, Any>(
                "specOpsCrystals" to max(0L, profile.specOpsCrystals - listing.crystalCost),
                "specOpsWeekKey" to weekKey,
                "specOpsShopPurchases" to effectivePurchases,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            val summary: String
            when (listing.kind) {
                SpecialOpsShopItemKind.RANGER_UNLOCK -> {
                    val rRef = userRef.collection("rangers").document(listing.targetId)
                    val rSnap = rRef.get().await()
                    val alreadyUnlocked = rSnap.exists() && rSnap.getBoolean("unlocked") == true
                    if (alreadyUnlocked) {
                        batch.update(rRef, mapOf("shards" to FieldValue.increment(listing.duplicateRefundShards.toLong()), "updatedAt" to FieldValue.serverTimestamp()))
                        summary = "${listing.title} already owned — converted into +${listing.duplicateRefundShards} Shards!"
                    } else if (rSnap.exists()) {
                        batch.update(rRef, mapOf("unlocked" to true, "level" to max(1L, rSnap.getLong("level") ?: 1L), "stars" to max(1L, rSnap.getLong("stars") ?: 1L), "updatedAt" to FieldValue.serverTimestamp()))
                        summary = "Recruited ${listing.title} via Special Ops Shop!"
                    } else {
                        batch.set(
                            rRef,
                            mapOf(
                                "userId" to uid,
                                "rangerId" to listing.targetId,
                                "unlocked" to true,
                                "shards" to 0L,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "moveRanks" to emptyMap<String, Long>(),
                                "weaponRank" to 1L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                        summary = "Recruited ${listing.title} via Special Ops Shop!"
                    }
                }
                SpecialOpsShopItemKind.RANGER_SHARDS -> {
                    val rRef = userRef.collection("rangers").document(listing.targetId)
                    val rSnap = rRef.get().await()
                    if (rSnap.exists()) {
                        batch.update(rRef, mapOf("shards" to FieldValue.increment(listing.amount.toLong()), "updatedAt" to FieldValue.serverTimestamp()))
                    } else {
                        batch.set(
                            rRef,
                            mapOf(
                                "userId" to uid,
                                "rangerId" to listing.targetId,
                                "unlocked" to false,
                                "shards" to listing.amount.toLong(),
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "moveRanks" to emptyMap<String, Long>(),
                                "weaponRank" to 1L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                    summary = "Acquired +${listing.amount} ${listing.title}!"
                }
                SpecialOpsShopItemKind.ZORD_UNLOCK -> {
                    val zRef = userRef.collection("zords").document(listing.targetId)
                    val zSnap = zRef.get().await()
                    val alreadyUnlocked = zSnap.exists() && zSnap.getBoolean("unlocked") == true
                    if (alreadyUnlocked) {
                        batch.update(zRef, mapOf("shards" to FieldValue.increment(listing.duplicateRefundShards.toLong()), "updatedAt" to FieldValue.serverTimestamp()))
                        summary = "${listing.title} already assembled — converted into +${listing.duplicateRefundShards} Shards!"
                    } else if (zSnap.exists()) {
                        batch.update(zRef, mapOf("unlocked" to true, "level" to max(1L, zSnap.getLong("level") ?: 1L), "stars" to max(1L, zSnap.getLong("stars") ?: 1L), "updatedAt" to FieldValue.serverTimestamp()))
                        summary = "Commissioned ${listing.title} into your Zord Hangar!"
                    } else {
                        batch.set(
                            zRef,
                            mapOf(
                                "userId" to uid,
                                "zordId" to listing.targetId,
                                "unlocked" to true,
                                "shards" to 0L,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "reactorTier" to 1L,
                                "chassisTier" to 1L,
                                "passiveRanks" to emptyMap<String, Long>(),
                                "componentLevels" to emptyMap<String, Long>(),
                                "selectedFormId" to "",
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                        summary = "Commissioned ${listing.title} into your Zord Hangar!"
                    }
                }
                SpecialOpsShopItemKind.ZORD_SHARDS -> {
                    val zRef = userRef.collection("zords").document(listing.targetId)
                    val zSnap = zRef.get().await()
                    if (zSnap.exists()) {
                        batch.update(zRef, mapOf("shards" to FieldValue.increment(listing.amount.toLong()), "updatedAt" to FieldValue.serverTimestamp()))
                    } else {
                        batch.set(
                            zRef,
                            mapOf(
                                "userId" to uid,
                                "zordId" to listing.targetId,
                                "unlocked" to false,
                                "shards" to listing.amount.toLong(),
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "reactorTier" to 1L,
                                "chassisTier" to 1L,
                                "passiveRanks" to emptyMap<String, Long>(),
                                "componentLevels" to emptyMap<String, Long>(),
                                "selectedFormId" to "",
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                    summary = "Acquired +${listing.amount} ${listing.title}!"
                }
                SpecialOpsShopItemKind.SUPPLY_PACK -> {
                    when (listing.targetId) {
                        "upgrade_cores" -> {
                            profileUpdates["upgradeCores"] = profile.upgradeCores + listing.amount.toLong()
                            summary = "Acquired +${listing.amount} Tactical Upgrade Cores!"
                        }
                        "zord_alloys" -> {
                            profileUpdates["zordAlloys"] = profile.zordAlloys + listing.amount.toLong()
                            summary = "Acquired +${listing.amount} Spec Ops Zord Alloys!"
                        }
                        else -> {
                            profileUpdates["powerCoins"] = profile.powerCoins + (listing.amount * 50L)
                            summary = "Acquired ${listing.title}!"
                        }
                    }
                }
            }
            batch.update(userRef, profileUpdates)
            batch.commit().await()
            Result.success(summary)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun commitMaster(
        profile: PlayerProfile,
        masterId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val currentMasterObj = com.example.model.MasterId.fromIdOrNull(profile.activeMasterId)
        val completed = currentMasterObj == null ||
            com.example.model.TerraVentureCatalog.isMasterCompleted(currentMasterObj, profile)
        val targetMaster = com.example.model.TerraVentureCatalog.getMaster(masterId)
        val targetMasterId = targetMaster.id
        if (currentMasterObj != null && currentMasterObj != targetMaster && !completed) {
            return Result.failure(IllegalStateException("Complete 100% of your current Master's milestones before switching."))
        }
        val committed = (profile.committedMasterIds + targetMasterId).distinct()
        val currentLevels = profile.masterLevels.toMutableMap()
        val currentXp = profile.masterXp.toMutableMap()
        var updatedCompletedIds = profile.completedMasterIds
        if (currentMasterObj != null && completed) {
            updatedCompletedIds = (updatedCompletedIds + currentMasterObj.id).distinct()
            if ((currentLevels[currentMasterObj.id] ?: 0L) < com.example.model.TerraVentureCatalog.MAX_MASTER_LEVEL.toLong()) {
                currentLevels[currentMasterObj.id] = com.example.model.TerraVentureCatalog.MAX_MASTER_LEVEL.toLong()
                currentXp[currentMasterObj.id] = 0L
            }
        }
        if (!currentLevels.containsKey(targetMasterId)) {
            val targetEffective = com.example.model.TerraVentureCatalog.effectiveMasterLevel(targetMaster, profile)
            currentLevels[targetMasterId] = targetEffective.coerceAtLeast(1).toLong()
        }
        val userRef = db.collection("users").document(uid)
        return try {
            userRef.update(
                mapOf(
                    "activeMasterId" to targetMasterId,
                    "committedMasterIds" to committed,
                    "completedMasterIds" to updatedCompletedIds,
                    "masterLevels" to currentLevels,
                    "masterXp" to currentXp,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success("Committed to ${targetMaster.masterName}.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun completeMasterChallenge(
        profile: PlayerProfile,
        masterId: String,
        challengeId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val masterObj = com.example.model.MasterId.fromIdOrNull(masterId)
            ?: return Result.failure(IllegalArgumentException("Unknown Master."))
        val challenge = com.example.model.TerraVentureCatalog.challenges.find { it.id == challengeId && it.masterId == masterObj }
            ?: return Result.failure(IllegalArgumentException("Challenge not found."))
        val dayKey = com.example.model.TerraVentureCatalog.currentDailyKey()
        val weekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey()
        val userRef = db.collection("users").document(uid)
        return try {
            val message = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found.")
                val rejection = com.example.model.TerraVentureCatalog.validateChallengeClaim(
                    challenge = challenge,
                    profile = live,
                    dayKey = dayKey,
                    weekKey = weekKey,
                )
                if (rejection != null) {
                    throw IllegalStateException(rejection)
                }
                val completedChallenges = com.example.model.TerraVentureCatalog.recordChallengeClaim(
                    completedIds = live.completedMasterChallengeIds,
                    challenge = challenge,
                    dayKey = dayKey,
                    weekKey = weekKey,
                )
                val ledgerKey = com.example.model.TerraVentureCatalog.challengeLedgerKey(challenge, dayKey, weekKey)
                val nextLedger = (live.claimedRewardLedger + ledgerKey).distinct().takeLast(380)
                val outcome = com.example.model.TerraVentureCatalog.applyMasterXp(
                    profile = live.copy(completedMasterChallengeIds = completedChallenges),
                    xpDelta = challenge.xpAward,
                    extraCompletedChallengeIds = completedChallenges,
                )
                val crystalKey = com.example.model.TerraVentureCatalog.gemColorForMaster(masterObj)
                    .crystalKey(com.example.model.GemTier.SMALL)
                val newColorGems = live.colorGems.toMutableMap().apply {
                    if (challenge.rewardColorCrystalAmount > 0L) {
                        put(crystalKey, (this[crystalKey] ?: 0L) + challenge.rewardColorCrystalAmount)
                    }
                }
                val updates = mutableMapOf<String, Any>(
                    "completedMasterChallengeIds" to completedChallenges,
                    "claimedRewardLedger" to nextLedger,
                    "masterXp" to (outcome?.newXpMap ?: live.masterXp),
                    "masterLevels" to (outcome?.newLevelsMap ?: live.masterLevels),
                    "completedMasterIds" to (outcome?.newCompletedIds ?: live.completedMasterIds),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (challenge.rewardCoins > 0L) {
                    updates["powerCoins"] = live.powerCoins + challenge.rewardCoins
                }
                if (challenge.rewardCrystals > 0L) {
                    updates["morphinCrystals"] = live.morphinCrystals + challenge.rewardCrystals
                }
                if (challenge.rewardUpgradeCores > 0L) {
                    updates["upgradeCores"] = live.upgradeCores + challenge.rewardUpgradeCores
                }
                if (challenge.rewardColorCrystalAmount > 0L) {
                    updates["colorGems"] = newColorGems
                }
                tx.update(userRef, updates)
                val bonusSummary = buildList {
                    add("+${challenge.xpAward} Master XP")
                    if (challenge.rewardCoins > 0L) add("+${challenge.rewardCoins} Coins")
                    if (challenge.rewardCrystals > 0L) add("+${challenge.rewardCrystals} Crystals")
                    if (challenge.rewardUpgradeCores > 0L) add("+${challenge.rewardUpgradeCores} Cores")
                }.joinToString(", ")
                "Completed ${challenge.title} (${challenge.cadence.badgeLabel})! $bonusSummary"
            }.await()
            Result.success(message)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun completeTutorial(
        profile: PlayerProfile,
        tutorialId: String,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val updated = (profile.completedTutorialIds + tutorialId).distinct()
        val userRef = db.collection("users").document(uid)
        return try {
            userRef.update(
                mapOf(
                    "completedTutorialIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun markTutorialSectionVisited(
        profile: PlayerProfile,
        sectionId: String,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val updated = (profile.visitedTutorialSections + sectionId).distinct()
        val userRef = db.collection("users").document(uid)
        return try {
            userRef.update(
                mapOf(
                    "visitedTutorialSections" to updated,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun updateUserSettings(
        profile: PlayerProfile,
        brightness: Float,
        screenShake: Boolean,
        masterVolume: Float,
        musicVolume: Float,
        sfxVolume: Float,
        muted: Boolean,
        haptics: Boolean,
        reducedFlashes: Boolean,
        notifications: Boolean,
        fontSizeScale: Float,
        textFontFamily: String,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            userRef.update(
                mapOf(
                    "settingsBrightness" to brightness,
                    "settingsScreenShake" to screenShake,
                    "settingsMasterVolume" to masterVolume,
                    "settingsMusicVolume" to musicVolume,
                    "settingsSfxVolume" to sfxVolume,
                    "settingsMuted" to muted,
                    "settingsHaptics" to haptics,
                    "settingsReducedFlashes" to reducedFlashes,
                    "settingsNotifications" to notifications,
                    "settingsFontSizeScale" to fontSizeScale,
                    "settingsTextFontFamily" to textFontFamily,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun selectMasterFocusNode(
        profile: PlayerProfile,
        masterId: String,
        nodeId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val master = com.example.model.MasterId.fromIdOrNull(masterId)
            ?: return Result.failure(IllegalArgumentException("Unknown Master."))
        if (!master.matchesId(profile.activeMasterId)) {
            return Result.failure(IllegalStateException("Only your currently committed Master's Focus Tree can be active."))
        }
        val node = com.example.model.TerraVentureCatalog.findFocusNode(master, nodeId)
            ?: return Result.failure(IllegalArgumentException("Focus node not found."))
        val currentLvl = com.example.model.TerraVentureCatalog.effectiveMasterLevel(master, profile)
        if (currentLvl < node.requiredLevel) {
            return Result.failure(IllegalStateException("Reach ${master.masterName} Level ${node.requiredLevel} to unlock ${node.title}."))
        }
        val newNodes = profile.activeMasterFocusNodes.toMutableMap().apply { put(master.id, nodeId) }
        val userRef = db.collection("users").document(uid)
        return try {
            userRef.update(
                mapOf(
                    "activeMasterFocusNodes" to newNodes,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success("${node.title} Focus Passive active!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimMasterReward(
        profile: PlayerProfile,
        masterId: String,
        rewardId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val masterObj = com.example.model.MasterId.fromIdOrNull(masterId)
            ?: return Result.failure(IllegalArgumentException("Unknown Master."))
        val canonicalMasterId = masterObj.id
        val rewards = com.example.model.TerraVentureCatalog.rewardsByMaster[masterObj].orEmpty()
        val reward = rewards.find { it.id == rewardId }
            ?: return Result.failure(IllegalArgumentException("Reward not found."))
        val weaponRewardIds = rewards.filter { it.category == com.example.model.MasterRewardCategory.WEAPON }.map { it.id }.toSet()
        val userRef = db.collection("users").document(uid)
        val pairedRangerRef = if (reward.category == com.example.model.MasterRewardCategory.WEAPON &&
            GameCatalog.getRanger(masterObj.proposedRangerId) != null
        ) {
            userRef.collection("rangers").document(masterObj.proposedRangerId)
        } else {
            null
        }
        val exclusiveRangerRef = if (reward.isExclusiveRanger && GameCatalog.getRanger(reward.targetId) != null) {
            userRef.collection("rangers").document(reward.targetId)
        } else {
            null
        }
        val exclusiveZordRef = if (reward.isExclusiveZord && GameCatalog.getZord(reward.targetId) != null) {
            userRef.collection("zords").document(reward.targetId)
        } else {
            null
        }
        val dayKey = com.example.model.TerraVentureCatalog.currentDailyKey()
        val weekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey()

        return try {
            val resultMsg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found.")
                val pairedSnap = pairedRangerRef?.let { tx.get(it) }
                val exRangerSnap = exclusiveRangerRef?.let {
                    if (it.path == pairedRangerRef?.path) pairedSnap else tx.get(it)
                }
                val exZordSnap = exclusiveZordRef?.let { tx.get(it) }

                val isComplete = com.example.model.TerraVentureCatalog.isMasterCompleted(masterObj, live, dayKey, weekKey)
                val isUnlocked = com.example.model.TerraVentureCatalog.isRewardUnlocked(reward, live, dayKey, weekKey)
                if (!isUnlocked) {
                    if (reward.isLegacy) {
                        throw IllegalStateException("Achieve 100% Master Completion to claim Legacy Capstone.")
                    } else {
                        throw IllegalStateException("Reach Master Level ${reward.requiredLevel} to unlock this reward.")
                    }
                }
                val ledgerKey = com.example.model.TerraVentureCatalog.rewardLedgerKey(rewardId)
                if (rewardId in live.claimedMasterRewardIds || ledgerKey in live.claimedRewardLedger) {
                    throw IllegalStateException("${reward.title} has already been claimed.")
                }

                val newClaimed = (live.claimedMasterRewardIds + rewardId).distinct()
                val nextLedger = (live.claimedRewardLedger + ledgerKey).distinct().takeLast(380)
                val hasWeaponBlueprint = weaponRewardIds.any { it in newClaimed }
                val profileUpdates = mutableMapOf<String, Any>(
                    "claimedMasterRewardIds" to newClaimed,
                    "claimedRewardLedger" to nextLedger,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (isComplete) {
                    val healedCompleted = (live.completedMasterIds + canonicalMasterId).distinct()
                    if (healedCompleted != live.completedMasterIds) {
                        profileUpdates["completedMasterIds"] = healedCompleted
                    }
                    if ((live.masterLevels[canonicalMasterId] ?: 0L) < com.example.model.TerraVentureCatalog.MAX_MASTER_LEVEL.toLong()) {
                        val healedLevels = live.masterLevels.toMutableMap().apply {
                            put(canonicalMasterId, com.example.model.TerraVentureCatalog.MAX_MASTER_LEVEL.toLong())
                        }
                        val healedXp = live.masterXp.toMutableMap().apply {
                            put(canonicalMasterId, 0L)
                        }
                        profileUpdates["masterLevels"] = healedLevels
                        profileUpdates["masterXp"] = healedXp
                    }
                }
                var updatedCosmetics = live.unlockedCosmeticIds
                if (reward.category == com.example.model.MasterRewardCategory.TITLE ||
                    reward.category == com.example.model.MasterRewardCategory.INSIGNIA ||
                    reward.category == com.example.model.MasterRewardCategory.LEGACY ||
                    reward.category == com.example.model.MasterRewardCategory.WEAPON ||
                    reward.category == com.example.model.MasterRewardCategory.COSMETIC
                ) {
                    if (reward.targetId.isNotBlank()) {
                        updatedCosmetics = (updatedCosmetics + reward.targetId).distinct()
                    }
                }
                if (reward.isMasterVfx) {
                    val vfxId = reward.vfxCosmeticId.ifBlank { reward.targetId }
                    if (vfxId.isNotBlank()) {
                        updatedCosmetics = (updatedCosmetics + vfxId).distinct()
                    }
                }
                if (reward.isMasteredWeapon) {
                    val masteredWeaponId = reward.masteredWeaponId.ifBlank { reward.targetId }
                    if (masteredWeaponId.isNotBlank()) {
                        profileUpdates["unlockedMachineWeaponIds"] =
                            (live.unlockedMachineWeaponIds + masteredWeaponId).distinct()
                        updatedCosmetics = (updatedCosmetics + masteredWeaponId).distinct()
                    }
                }
                if (updatedCosmetics != live.unlockedCosmeticIds) {
                    profileUpdates["unlockedCosmeticIds"] = updatedCosmetics
                }
                if (reward.rewardCoins > 0L) {
                    profileUpdates["powerCoins"] = live.powerCoins + reward.rewardCoins
                }
                if (reward.rewardCrystals > 0L) {
                    profileUpdates["morphinCrystals"] = live.morphinCrystals + reward.rewardCrystals
                }
                if (reward.rewardGridCreds > 0L) {
                    profileUpdates["gridCreds"] = live.gridCreds + reward.rewardGridCreds
                }
                if (reward.rewardUpgradeCores > 0L) {
                    profileUpdates["upgradeCores"] = live.upgradeCores + reward.rewardUpgradeCores
                }
                if (reward.rewardZordAlloys > 0L) {
                    profileUpdates["zordAlloys"] = live.zordAlloys + reward.rewardZordAlloys
                }
                if (reward.rewardSupplyKeys > 0L) {
                    profileUpdates["supplyKeys"] = live.supplyKeys + reward.rewardSupplyKeys
                }
                if (reward.rewardColorCrystalKey.isNotBlank() && reward.rewardColorCrystalAmount > 0L) {
                    val updatedGems = live.colorGems.toMutableMap().apply {
                        put(
                            reward.rewardColorCrystalKey,
                            (this[reward.rewardColorCrystalKey] ?: 0L) + reward.rewardColorCrystalAmount,
                        )
                    }
                    profileUpdates["colorGems"] = updatedGems
                }
                if (reward.zordMaterials.isNotEmpty()) {
                    val updatedMats = live.zordMaterials.toMutableMap().apply {
                        reward.zordMaterials.forEach { (matKey, amt) ->
                            if (amt > 0L) {
                                put(matKey, (this[matKey] ?: 0L) + amt)
                            }
                        }
                    }
                    profileUpdates["zordMaterials"] = updatedMats
                }
                if (pairedRangerRef != null && pairedSnap != null && pairedSnap.exists() && pairedSnap.getBoolean("unlocked") == true) {
                    val curRank = (pairedSnap.getLong("weaponRank") ?: 1L).coerceIn(1L, 10L)
                    tx.update(
                        pairedRangerRef,
                        mapOf(
                            "weaponRank" to (curRank + 1L).coerceAtMost(10L),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                if (exclusiveRangerRef != null && exRangerSnap != null) {
                    val rangerId = reward.targetId
                    val minWeaponRank = if (hasWeaponBlueprint) 2L else 1L
                    if (exRangerSnap.exists()) {
                        val curRank = exRangerSnap.getLong("weaponRank") ?: 1L
                        val curShards = exRangerSnap.getLong("shards") ?: 0L
                        tx.update(
                            exclusiveRangerRef,
                            mapOf(
                                "unlocked" to true,
                                "shards" to (curShards + 20L),
                                "weaponRank" to maxOf(curRank, minWeaponRank),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        tx.set(
                            exclusiveRangerRef,
                            mapOf(
                                "userId" to uid,
                                "rangerId" to rangerId,
                                "unlocked" to true,
                                "shards" to 20L,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "weaponRank" to minWeaponRank,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
                if (exclusiveZordRef != null && exZordSnap != null) {
                    val zordId = reward.targetId
                    if (exZordSnap.exists()) {
                        val curShards = exZordSnap.getLong("shards") ?: 0L
                        tx.update(
                            exclusiveZordRef,
                            mapOf(
                                "unlocked" to true,
                                "shards" to (curShards + 25L),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        tx.set(
                            exclusiveZordRef,
                            mapOf(
                                "userId" to uid,
                                "zordId" to zordId,
                                "unlocked" to true,
                                "shards" to 25L,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "reactorTier" to 1L,
                                "chassisTier" to 1L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
                tx.update(userRef, profileUpdates)
                "Claimed ${reward.title}!"
            }.await()
            Result.success(resultMsg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimActMilestone(
        profile: PlayerProfile,
        actId: String,
        milestoneId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val act = EarthPrimeCampaignCatalog.actById(actId)
            ?: return Result.failure(IllegalArgumentException("Unknown Campaign Act: $actId"))
        val milestone = act.milestones.find { it.id == milestoneId }
            ?: return Result.failure(IllegalArgumentException("Unknown Act Milestone: $milestoneId"))
        if (milestoneId in profile.claimedActMilestones) {
            return Result.failure(IllegalStateException("Milestone already claimed."))
        }
        val earnedStars = EarthPrimeCampaignCatalog.earnedStarsForAct(profile, actId)
        val required = milestone.requiredStarsFor(act.maxStars)
        if (earnedStars < required) {
            return Result.failure(IllegalStateException("Need $required★ in ${act.actNumeral} to claim ${milestone.title} (currently $earnedStars★)."))
        }
        val userRef = db.collection("users").document(uid)
        return try {
            userRef.update(
                mapOf(
                    "powerCoins" to (profile.powerCoins + milestone.rewardCoins.toLong()),
                    "morphinCrystals" to (profile.morphinCrystals + milestone.rewardCrystals.toLong()),
                    "supplyKeys" to (profile.supplyKeys + milestone.rewardSupplyKeys.toLong()),
                    "zordAlloys" to (profile.zordAlloys + milestone.rewardZordAlloys.toLong()),
                    "claimedActMilestones" to (profile.claimedActMilestones + milestoneId).distinct(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success("Claimed ${milestone.title}: +${milestone.rewardCoins} Coins • +${milestone.rewardCrystals} Crystals • +${milestone.rewardSupplyKeys} Keys • +${milestone.rewardZordAlloys} Alloys!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimActChallenge(
        profile: PlayerProfile,
        actId: String,
        challengeId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val act = EarthPrimeCampaignCatalog.actById(actId)
            ?: return Result.failure(IllegalArgumentException("Unknown Campaign Act: $actId"))
        val challenge = act.challenges.find { it.id == challengeId }
            ?: return Result.failure(IllegalArgumentException("Unknown Act Challenge: $challengeId"))
        if (challengeId in profile.claimedActChallenges) {
            return Result.failure(IllegalStateException("Challenge reward already claimed."))
        }
        if (!challenge.isCompleted(profile)) {
            return Result.failure(IllegalStateException("Complete '${challenge.title}' before claiming its reward."))
        }
        val userRef = db.collection("users").document(uid)
        return try {
            userRef.update(
                mapOf(
                    "powerCoins" to (profile.powerCoins + challenge.rewardCoins.toLong()),
                    "morphinCrystals" to (profile.morphinCrystals + challenge.rewardCrystals.toLong()),
                    "upgradeCores" to (profile.upgradeCores + challenge.rewardCores.toLong()),
                    "completedActChallenges" to (profile.completedActChallenges + challengeId).distinct(),
                    "claimedActChallenges" to (profile.claimedActChallenges + challengeId).distinct(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success("Claimed ${challenge.title}: +${challenge.rewardCoins} Coins • +${challenge.rewardCrystals} Crystals • +${challenge.rewardCores} Cores!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimActMastery(
        profile: PlayerProfile,
        actId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val act = EarthPrimeCampaignCatalog.actById(actId)
            ?: return Result.failure(IllegalArgumentException("Unknown Campaign Act: $actId"))
        if (actId in profile.claimedActMasteryRewards) {
            return Result.failure(IllegalStateException("${act.actNumeral} Mastery already claimed."))
        }
        val snapshot = EarthPrimeCampaignCatalog.evaluateActProgress(profile, actId)
        if (!snapshot.masteryUnlocked) {
            return Result.failure(IllegalStateException("Reach ${act.mastery.requiredStarPercent}% Stars and ${act.mastery.requiredCompletedChallenges} Challenges in ${act.actNumeral} first."))
        }
        val m = act.mastery
        val userRef = db.collection("users").document(uid)
        return try {
            userRef.update(
                mapOf(
                    "powerCoins" to (profile.powerCoins + m.rewardCoins.toLong()),
                    "morphinCrystals" to (profile.morphinCrystals + m.rewardCrystals.toLong()),
                    "supplyKeys" to (profile.supplyKeys + m.rewardSupplyKeys.toLong()),
                    "claimedActMasteryRewards" to (profile.claimedActMasteryRewards + actId).distinct(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success("Claimed ${m.title}: +${m.rewardCoins} Coins • +${m.rewardCrystals} Crystals • +${m.rewardSupplyKeys} Keys!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    // --- Grid Dungeons (Machine Moon Base, Weapons & Shop) ---
    override suspend fun openGridDungeonChest(
        profile: PlayerProfile,
    ): Result<com.example.model.GridDungeonRewardBundle> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val bundle = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val resetLive = com.example.model.GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(live)
                val rolled = com.example.model.GridDungeonCatalog.rollDungeonChestRewards(
                    unlockedMachineWeaponIds = resetLive.unlockedMachineWeaponIds.toSet(),
                )
                val nextProfile = com.example.model.GridDungeonProgressionEngine.computeChestOpenMutation(
                    profile = resetLive,
                    bundle = rolled,
                ).getOrThrow()
                val zordSnaps = rolled.zordCrystalsEarned.filterValues { it > 0 }.keys.associateWith { zId ->
                    tx.get(userRef.collection("zords").document(zId))
                }
                tx.update(
                    userRef,
                    mapOf(
                        "gridDungeonCredits" to nextProfile.gridDungeonCredits,
                        "powerCoins" to nextProfile.powerCoins,
                        "unlockedMachineWeaponIds" to nextProfile.unlockedMachineWeaponIds,
                        "gridDungeonChestsOpened" to nextProfile.gridDungeonChestsOpened,
                        "zordMaterials" to nextProfile.zordMaterials,
                        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
                        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
                        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
                        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
                        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
                        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
                        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
                        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                rolled.zordCrystalsEarned.forEach { (zordId, shards) ->
                    if (shards > 0 && zordSnaps[zordId]?.exists() == true) {
                        tx.update(
                            userRef.collection("zords").document(zordId),
                            mapOf("shards" to FieldValue.increment(shards.toLong()), "updatedAt" to FieldValue.serverTimestamp()),
                        )
                    }
                }
                rolled
            }.await()
            Result.success(bundle)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun purchaseGridDungeonShopOffer(
        profile: PlayerProfile,
        offer: com.example.model.GridDungeonShopOfferDef,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val msg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, message) = com.example.model.GridDungeonProgressionEngine.computeShopPurchaseMutation(
                    profile = live,
                    offer = offer,
                ).getOrThrow()
                val targetRangerSnap = if (offer.rewardType == com.example.model.GridDungeonShopRewardType.RANGER_CRYSTALS) {
                    tx.get(userRef.collection("rangers").document(offer.targetId))
                } else null
                val targetZordSnap = if (offer.rewardType == com.example.model.GridDungeonShopRewardType.ZORD_CRYSTALS) {
                    tx.get(userRef.collection("zords").document(offer.targetId))
                } else null
                tx.update(
                    userRef,
                    mapOf(
                        "gridDungeonCredits" to nextProfile.gridDungeonCredits,
                        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
                        "unlockedMachineWeaponIds" to nextProfile.unlockedMachineWeaponIds,
                        "zordMaterials" to nextProfile.zordMaterials,
                        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
                        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
                        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
                        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
                        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
                        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
                        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                if (targetRangerSnap?.exists() == true) {
                    tx.update(
                        userRef.collection("rangers").document(offer.targetId),
                        mapOf("shards" to FieldValue.increment(offer.rewardAmount.toLong()), "updatedAt" to FieldValue.serverTimestamp()),
                    )
                }
                if (targetZordSnap?.exists() == true) {
                    tx.update(
                        userRef.collection("zords").document(offer.targetId),
                        mapOf("shards" to FieldValue.increment(offer.rewardAmount.toLong()), "updatedAt" to FieldValue.serverTimestamp()),
                    )
                }
                message
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun saveGridDungeonExploration(
        profile: PlayerProfile,
        exploredRoomIds: List<String>,
        solvedPuzzleIds: List<String>,
        weeklyClearedRoomIds: List<String>,
        unlockedWeeklyItemIds: List<String>,
        triggeredBossRoomIds: List<String>,
        checkpointFloorCoord: String?,
        clearCheckpoint: Boolean,
        puzzleEffectKeys: List<String>,
        unlockedSecretRoomIds: List<String>,
        completedTriumphIds: List<String>,
        weekKey: String,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val nextProfile = com.example.model.GridDungeonProgressionEngine.computeExplorationMutation(
                    profile = live,
                    exploredRoomIds = exploredRoomIds,
                    solvedPuzzleIds = solvedPuzzleIds,
                    weeklyClearedRoomIds = weeklyClearedRoomIds,
                    unlockedWeeklyItemIds = unlockedWeeklyItemIds,
                    triggeredBossRoomIds = triggeredBossRoomIds,
                    checkpointFloorCoord = checkpointFloorCoord,
                    clearCheckpoint = clearCheckpoint,
                    puzzleEffectKeys = puzzleEffectKeys,
                    unlockedSecretRoomIds = unlockedSecretRoomIds,
                    completedTriumphIds = completedTriumphIds,
                    weekKey = weekKey,
                )
                tx.update(
                    userRef,
                    mapOf(
                        "gridDungeonExploredRooms" to nextProfile.gridDungeonExploredRooms,
                        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
                        "gridDungeonDiscoveredPuzzles" to nextProfile.gridDungeonDiscoveredPuzzles,
                        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
                        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
                        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
                        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
                        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
                        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
                        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
                        "gridDungeonJournalEntries" to nextProfile.gridDungeonJournalEntries,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun solveGridDungeonPuzzle(
        profile: PlayerProfile,
        room: com.example.model.GridRoomDef,
        evalResult: com.example.model.GridDungeonPuzzleEngine.PuzzleEvaluationResult,
        weekKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val msg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, message) = com.example.model.GridDungeonProgressionEngine.computePuzzleSolveMutation(
                    profile = live,
                    room = room,
                    evalResult = evalResult,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(
                    userRef,
                    mapOf(
                        "gridDungeonCredits" to nextProfile.gridDungeonCredits,
                        "gridDungeonExploredRooms" to nextProfile.gridDungeonExploredRooms,
                        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
                        "gridDungeonDiscoveredPuzzles" to nextProfile.gridDungeonDiscoveredPuzzles,
                        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
                        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
                        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
                        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
                        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
                        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
                        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                message
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimGridDungeonRoomReward(
        profile: PlayerProfile,
        roomId: String,
        credits: Long,
        powerCoins: Long,
        morphinCrystals: Int,
        zordShards: Map<String, Int>,
        bonusMaterials: Map<com.example.model.ZordMaterialId, Int>,
        weeklyItemId: String?,
        weekKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val msg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, message) = com.example.model.GridDungeonProgressionEngine.computeRoomRewardClaimMutation(
                    profile = live,
                    roomId = roomId,
                    credits = credits,
                    powerCoins = powerCoins,
                    morphinCrystals = morphinCrystals,
                    bonusMaterials = bonusMaterials,
                    weeklyItemId = weeklyItemId,
                    weekKey = weekKey,
                ).getOrThrow()
                val zordSnaps = zordShards.filterValues { it > 0 }.keys.associateWith { zId ->
                    tx.get(userRef.collection("zords").document(zId))
                }
                tx.update(
                    userRef,
                    mapOf(
                        "gridDungeonCredits" to nextProfile.gridDungeonCredits,
                        "powerCoins" to nextProfile.powerCoins,
                        "morphinCrystals" to nextProfile.morphinCrystals,
                        "zordMaterials" to nextProfile.zordMaterials,
                        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
                        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
                        "gridDungeonDiscoveredPuzzles" to nextProfile.gridDungeonDiscoveredPuzzles,
                        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
                        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
                        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
                        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
                        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
                        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                zordShards.forEach { (zordId, shards) ->
                    if (shards > 0 && zordSnaps[zordId]?.exists() == true) {
                        tx.update(
                            userRef.collection("zords").document(zordId),
                            mapOf("shards" to FieldValue.increment(shards.toLong()), "updatedAt" to FieldValue.serverTimestamp()),
                        )
                    }
                }
                message
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun recordGridDungeonBossClear(
        profile: PlayerProfile,
        bossId: String,
        isFirstWeeklyClear: Boolean,
        rewards: com.example.model.GridDungeonRewardBundle,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val nextProfile = com.example.model.GridDungeonProgressionEngine.computeBossClearMutation(
                    profile = live,
                    bossId = bossId,
                    rewards = rewards,
                )
                val zordSnaps = rewards.zordCrystalsEarned.filterValues { it > 0 }.keys.associateWith { zId ->
                    tx.get(userRef.collection("zords").document(zId))
                }
                tx.update(
                    userRef,
                    mapOf(
                        "gridDungeonCredits" to nextProfile.gridDungeonCredits,
                        "powerCoins" to nextProfile.powerCoins,
                        "gridDungeonBossClears" to nextProfile.gridDungeonBossClears,
                        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
                        "unlockedMachineWeaponIds" to nextProfile.unlockedMachineWeaponIds,
                        "zordMaterials" to nextProfile.zordMaterials,
                        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
                        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
                        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
                        "gridDungeonDiscoveredPuzzles" to nextProfile.gridDungeonDiscoveredPuzzles,
                        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
                        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
                        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
                        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                rewards.zordCrystalsEarned.forEach { (zordId, shards) ->
                    if (shards > 0 && zordSnaps[zordId]?.exists() == true) {
                        tx.update(
                            userRef.collection("zords").document(zordId),
                            mapOf("shards" to FieldValue.increment(shards.toLong()), "updatedAt" to FieldValue.serverTimestamp()),
                        )
                    }
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun discoverGridDungeonSecret(
        profile: PlayerProfile,
        secretRoomId: String,
        weekKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val msg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, message) = com.example.model.GridDungeonProgressionEngine.computeSecretDiscoveryMutation(
                    profile = live,
                    secretRoomId = secretRoomId,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(
                    userRef,
                    mapOf(
                        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
                        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
                        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
                        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
                        "gridDungeonDiscoveredPuzzles" to nextProfile.gridDungeonDiscoveredPuzzles,
                        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
                        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
                        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
                        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                message
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun triggerGridScannerPing(
        profile: PlayerProfile,
        floorIndex: Int,
        weekKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val msg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, message) = com.example.model.GridDungeonProgressionEngine.computeGridScannerPingMutation(
                    profile = live,
                    floorIndex = floorIndex,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(
                    userRef,
                    mapOf(
                        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
                        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
                        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
                        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
                        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
                        "gridDungeonDiscoveredPuzzles" to nextProfile.gridDungeonDiscoveredPuzzles,
                        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
                        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
                        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                message
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun rechargeGridScannerAtCheckpoint(
        profile: PlayerProfile,
        floorIndex: Int,
        roomId: String,
        weekKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val msg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, message) = com.example.model.GridDungeonProgressionEngine.computeGridScannerRechargeMutation(
                    profile = live,
                    floorIndex = floorIndex,
                    roomId = roomId,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(
                    userRef,
                    mapOf(
                        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
                        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
                        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
                        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
                        "gridDungeonDiscoveredPuzzles" to nextProfile.gridDungeonDiscoveredPuzzles,
                        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
                        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
                        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
                        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                message
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun ascendGridDungeonFloor(
        profile: PlayerProfile,
        fromFloor: Int,
        toFloor: Int,
        weekKey: String,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val nextProfile = com.example.model.GridDungeonProgressionEngine.computeFloorTransitionMutation(
                    profile = live,
                    fromFloor = fromFloor,
                    toFloor = toFloor,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(
                    userRef,
                    mapOf(
                        "gridDungeonExploredRooms" to nextProfile.gridDungeonExploredRooms,
                        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
                        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
                        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
                        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
                        "gridDungeonDiscoveredPuzzles" to nextProfile.gridDungeonDiscoveredPuzzles,
                        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
                        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
                        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
                        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
                        "gridDungeonJournalEntries" to nextProfile.gridDungeonJournalEntries,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    private fun buildGridDungeonFoundationUpdateMap(nextProfile: PlayerProfile): Map<String, Any> = mapOf(
        "gridDungeonExploredRooms" to nextProfile.gridDungeonExploredRooms,
        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
        "gridDungeonDiscoveredPuzzles" to nextProfile.gridDungeonDiscoveredPuzzles,
        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
        "gridDungeonJournalEntries" to nextProfile.gridDungeonJournalEntries,
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    override suspend fun activateGridDungeonCheckpoint(
        profile: PlayerProfile,
        roomId: String,
        weekKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val msg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, message) = com.example.model.GridDungeonFoundationEngine.computeCheckpointActivationMutation(
                    profile = live,
                    roomId = roomId,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(userRef, buildGridDungeonFoundationUpdateMap(nextProfile))
                message
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun fastTravelGridDungeonCheckpoint(
        profile: PlayerProfile,
        fromFloor: Int,
        targetRoomId: String,
        weekKey: String,
    ): Result<com.example.model.GridRoomDef> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val target = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, targetRoom) = com.example.model.GridDungeonFoundationEngine.computeCheckpointFastTravelMutation(
                    profile = live,
                    fromFloor = fromFloor,
                    targetRoomId = targetRoomId,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(userRef, buildGridDungeonFoundationUpdateMap(nextProfile))
                targetRoom
            }.await()
            Result.success(target)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun completeGridDungeonCheckpointRecovery(
        profile: PlayerProfile,
        roomId: String,
        squadMaxHpByRangerId: Map<String, Int>,
        weekKey: String,
    ): Result<Map<String, Int>> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val hpMap = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, resultingHp) = com.example.model.GridDungeonFoundationEngine.computeCheckpointRecoveryCompletionMutation(
                    profile = live,
                    roomId = roomId,
                    squadMaxHpByRangerId = squadMaxHpByRangerId,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(userRef, buildGridDungeonFoundationUpdateMap(nextProfile))
                resultingHp
            }.await()
            Result.success(hpMap)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun persistGridDungeonRangerHp(
        profile: PlayerProfile,
        rangerHpById: Map<String, Int>,
        rangerMaxHpById: Map<String, Int>,
        weekKey: String,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val nextProfile = com.example.model.GridDungeonFoundationEngine.computePersistRangerHpMutation(
                    profile = live,
                    rangerHpById = rangerHpById,
                    rangerMaxHpById = rangerMaxHpById,
                    weekKey = weekKey,
                )
                tx.update(userRef, buildGridDungeonFoundationUpdateMap(nextProfile))
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun recordGridDungeonRoomEnvironmentChange(
        profile: PlayerProfile,
        roomId: String,
        kind: com.example.model.DungeonRoomStateChangeKind,
        objectId: String,
        weekKey: String,
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val nextProfile = com.example.model.GridDungeonFoundationEngine.recordRoomEnvironmentStateMutation(
                    profile = live,
                    roomId = roomId,
                    kind = kind,
                    objectId = objectId,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(userRef, buildGridDungeonFoundationUpdateMap(nextProfile))
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun discoverGridDungeonCrossFloorConnection(
        profile: PlayerProfile,
        connectionId: String,
        weekKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val msg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, message) = com.example.model.GridDungeonFoundationEngine.computeCrossFloorDiscoveryMutation(
                    profile = live,
                    connectionId = connectionId,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(userRef, buildGridDungeonFoundationUpdateMap(nextProfile))
                message
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun traverseGridDungeonCrossFloorConnection(
        profile: PlayerProfile,
        fromFloor: Int,
        connectionId: String,
        weekKey: String,
    ): Result<com.example.model.GridRoomDef> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val target = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, targetRoom) = com.example.model.GridDungeonFoundationEngine.computeCrossFloorTraversalMutation(
                    profile = live,
                    fromFloor = fromFloor,
                    connectionId = connectionId,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(userRef, buildGridDungeonFoundationUpdateMap(nextProfile))
                targetRoom
            }.await()
            Result.success(target)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    private fun buildGridDungeonEnvironmentalUpdateMap(nextProfile: PlayerProfile): Map<String, Any> =
        buildGridDungeonFoundationUpdateMap(nextProfile) + mapOf(
            "powerCoins" to nextProfile.powerCoins,
            "gridDungeonCredits" to nextProfile.gridDungeonCredits,
            "zordMaterials" to nextProfile.zordMaterials,
            "supplyKeys" to nextProfile.supplyKeys,
            "unlockedCosmeticIds" to nextProfile.unlockedCosmeticIds,
            "unlockedMachineWeaponIds" to nextProfile.unlockedMachineWeaponIds,
        )

    override suspend fun executeGridDungeonEnvInteraction(
        profile: PlayerProfile,
        ownedRangers: Map<String, OwnedRanger>,
        objectId: String,
        methodId: String,
        squadMaxHpByRangerId: Map<String, Int>,
        weekKey: String,
    ): Result<com.example.model.EnvObjectInteractionResult> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val res = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val result = com.example.model.MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
                    profile = live,
                    ownedRangers = ownedRangers,
                    objectId = objectId,
                    methodId = methodId,
                    squadMaxHpByRangerId = squadMaxHpByRangerId,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(userRef, buildGridDungeonEnvironmentalUpdateMap(result.updatedProfile))
                result
            }.await()
            Result.success(res)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun submitGridDungeonOptionalPuzzleStep(
        profile: PlayerProfile,
        puzzleId: String,
        stepIndex: Int,
        squadMaxHpByRangerId: Map<String, Int>,
        weekKey: String,
    ): Result<com.example.model.OptionalPuzzleAttemptResult> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val res = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val result = com.example.model.MachineMoonBaseEnvironmentEngine.submitOptionalSidePuzzleStep(
                    profile = live,
                    puzzleId = puzzleId,
                    stepIndex = stepIndex,
                    squadMaxHpByRangerId = squadMaxHpByRangerId,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(userRef, buildGridDungeonEnvironmentalUpdateMap(result.updatedProfile))
                result
            }.await()
            Result.success(res)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun submitGridDungeonCipherCode(
        profile: PlayerProfile,
        consoleId: String,
        enteredDigits: List<Int>,
        squadMaxHpByRangerId: Map<String, Int>,
        weekKey: String,
    ): Result<com.example.model.CipherSubmitResult> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        val zeoGoldRef = userRef.collection("rangers")
            .document(com.example.model.MachineMoonBaseEnvironmentalCatalog.ZEO_GOLD_RANGER_ID)
        return try {
            val res = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val zeoSnap = tx.get(zeoGoldRef)
                val result = com.example.model.MachineMoonBaseEnvironmentEngine.submitCipherConsoleCode(
                    profile = live,
                    consoleId = consoleId,
                    enteredDigits = enteredDigits,
                    squadMaxHpByRangerId = squadMaxHpByRangerId,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(userRef, buildGridDungeonEnvironmentalUpdateMap(result.updatedProfile))
                if (result.zeoGoldShardsGranted > 0L) {
                    if (zeoSnap.exists()) {
                        tx.update(
                            zeoGoldRef,
                            mapOf(
                                "shards" to FieldValue.increment(result.zeoGoldShardsGranted),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        tx.set(
                            zeoGoldRef,
                            mapOf(
                                "userId" to uid,
                                "rangerId" to com.example.model.MachineMoonBaseEnvironmentalCatalog.ZEO_GOLD_RANGER_ID,
                                "unlocked" to false,
                                "shards" to result.zeoGoldShardsGranted,
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
                result
            }.await()
            Result.success(res)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun placeGridDungeonWeaponPedestal(
        profile: PlayerProfile,
        pedestalId: String,
        weekKey: String,
    ): Result<com.example.model.PedestalPlacementResult> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val res = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val result = com.example.model.MachineMoonBaseEnvironmentEngine.placeWeaponOnPedestal(
                    profile = live,
                    pedestalId = pedestalId,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(userRef, buildGridDungeonEnvironmentalUpdateMap(result.updatedProfile))
                result
            }.await()
            Result.success(res)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimGridDungeonZeoCrystalAura(
        profile: PlayerProfile,
        weekKey: String,
    ): Result<com.example.model.ZeoSanctumClaimResult> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val res = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val result = com.example.model.MachineMoonBaseEnvironmentEngine.claimZeoCrystalPedestalAura(
                    profile = live,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(userRef, buildGridDungeonEnvironmentalUpdateMap(result.updatedProfile))
                result
            }.await()
            Result.success(res)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimGridDungeonZeoSanctumChest(
        profile: PlayerProfile,
        weekKey: String,
    ): Result<com.example.model.ZeoSanctumClaimResult> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val res = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val result = com.example.model.MachineMoonBaseEnvironmentEngine.claimZeoCrystalSanctumChest(
                    profile = live,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(userRef, buildGridDungeonEnvironmentalUpdateMap(result.updatedProfile))
                result
            }.await()
            Result.success(res)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun equipMachineWeapon(
        profile: PlayerProfile,
        rangerId: String,
        weaponId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val nextEquipped = com.example.model.WeaponEquipmentResolver
            .validateEquipWeapon(profile, rangerId, weaponId)
            .getOrElse { return Result.failure(it) }
        val passiveId = if (weaponId.isBlank()) {
            ""
        } else {
            com.example.model.WeaponEquipmentResolver.resolveSelectedPassiveId(weaponId, null, profile)
        }
        val userRef = db.collection("users").document(uid)
        val rRef = userRef.collection("rangers").document(rangerId)
        return try {
            val rSnap = rRef.get().await()
            val batch = db.batch()
            batch.update(userRef, mapOf("equippedMachineWeapons" to nextEquipped, "updatedAt" to FieldValue.serverTimestamp()))
            if (rSnap.exists()) {
                batch.update(
                    rRef,
                    mapOf(
                        "equippedAlternateWeaponId" to weaponId,
                        "selectedMachinePassiveId" to passiveId,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            } else {
                batch.set(
                    rRef,
                    mapOf(
                        "userId" to uid,
                        "rangerId" to rangerId,
                        "unlocked" to false,
                        "shards" to 0L,
                        "level" to 1L,
                        "stars" to 1L,
                        "prestigeLevel" to 0L,
                        "weaponRank" to 1L,
                        "moveRanks" to emptyMap<String, Long>(),
                        "equippedAlternateWeaponId" to weaponId,
                        "selectedMachinePassiveId" to passiveId,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            val weaponName = if (weaponId.isBlank()) {
                com.example.model.SignatureWeaponCatalog.weaponFor(rangerId).name
            } else {
                com.example.model.MachineWeaponCatalog.weaponById(weaponId)?.name
                    ?: com.example.model.InnateLoadoutWeaponCatalog.weaponById(weaponId)?.name
                    ?: weaponId
            }
            Result.success("Equipped $weaponName")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, rRef.path)
            Result.failure(e)
        }
    }

    override suspend fun selectMachineWeaponPassive(
        profile: PlayerProfile,
        rangerId: String,
        weaponId: String,
        passiveId: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val nextPassives = com.example.model.WeaponEquipmentResolver
            .validateSelectPassive(profile, rangerId, weaponId, passiveId)
            .getOrElse { return Result.failure(it) }
        val userRef = db.collection("users").document(uid)
        val rRef = userRef.collection("rangers").document(rangerId)
        return try {
            val rSnap = rRef.get().await()
            val batch = db.batch()
            batch.update(userRef, mapOf("selectedMachineWeaponPassives" to nextPassives, "updatedAt" to FieldValue.serverTimestamp()))
            if (rSnap.exists()) {
                batch.update(rRef, mapOf("selectedMachinePassiveId" to passiveId, "updatedAt" to FieldValue.serverTimestamp()))
            } else {
                val equippedAlt = profile.equippedMachineWeapons[rangerId].orEmpty()
                batch.set(
                    rRef,
                    mapOf(
                        "userId" to uid,
                        "rangerId" to rangerId,
                        "unlocked" to false,
                        "shards" to 0L,
                        "level" to 1L,
                        "stars" to 1L,
                        "prestigeLevel" to 0L,
                        "weaponRank" to 1L,
                        "moveRanks" to emptyMap<String, Long>(),
                        "equippedAlternateWeaponId" to equippedAlt,
                        "selectedMachinePassiveId" to passiveId,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success("Updated weapon passive configuration")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, rRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimTowerMilestone(
        profile: PlayerProfile,
        towerId: BattleTowerId,
        floor: Int,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val msg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val validation = com.example.model.SecureRewardClaimEngine.validateTowerMilestoneClaim(live, towerId, floor)
                val claimId = when (validation) {
                    is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Eligible -> validation.claimId
                    is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Rejected ->
                        throw IllegalStateException(validation.reason)
                }
                val milestone = BattleTowerCatalog.milestoneFor(towerId, floor)
                    ?: throw IllegalArgumentException("No milestone found for Floor $floor")
                val shardRangerId = milestone.shardRangerId?.takeIf { it.isNotBlank() && milestone.shardAmount > 0 }
                val rangerRef = shardRangerId?.let { userRef.collection("rangers").document(it) }
                val rangerSnap = rangerRef?.let { tx.get(it) }
                val nextMats = live.zordMaterials.toMutableMap()
                if (milestone.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + milestone.materialX
                if (milestone.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + milestone.materialY
                if (milestone.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + milestone.materialZ
                val nextColorGems = live.colorGems.toMutableMap()
                if (milestone.gemColor != null && milestone.gemAmount > 0) {
                    val gKey = milestone.gemColor.crystalKey(milestone.gemTier ?: GemTier.SMALL)
                    nextColorGems[gKey] = (nextColorGems[gKey] ?: 0L) + milestone.gemAmount
                }
                if (rangerRef != null && rangerSnap != null && shardRangerId != null) {
                    if (rangerSnap.exists()) {
                        tx.update(
                            rangerRef,
                            mapOf(
                                "shards" to FieldValue.increment(milestone.shardAmount.toLong()),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    } else {
                        tx.set(
                            rangerRef,
                            mapOf(
                                "userId" to uid,
                                "rangerId" to shardRangerId,
                                "unlocked" to false,
                                "shards" to milestone.shardAmount.toLong(),
                                "level" to 1L,
                                "stars" to 1L,
                                "prestigeLevel" to 0L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
                tx.update(
                    userRef,
                    mapOf(
                        "claimedTowerMilestones" to (live.claimedTowerMilestones + milestone.milestoneKey).distinct(),
                        "claimedRewardLedger" to SecureRewardClaimEngine.appendToLedger(live.claimedRewardLedger, listOf(claimId)),
                        "powerCoins" to live.powerCoins + milestone.coins,
                        "morphinCrystals" to live.morphinCrystals + milestone.morphinCrystals,
                        "zordAlloys" to live.zordAlloys + milestone.xazordAlloys,
                        "gridCreds" to live.gridCreds + milestone.gridCreds,
                        "colorGems" to nextColorGems,
                        "zordMaterials" to nextMats,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                "Claimed Floor $floor Milestone: ${milestone.title}"
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun selectChallengeWeaponPerks(
        profile: PlayerProfile,
        weaponId: String,
        perkIds: List<String>,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val weapon = com.example.model.GridDungeonChallengeCatalog.challengeWeaponById(weaponId)
            ?: return Result.failure(IllegalArgumentException("Unknown Challenge Weapon: $weaponId"))
        val validIds = weapon.selectablePerkPool.map { it.id }.toSet()
        val clean = perkIds.distinct().filter { it in validIds }.take(com.example.model.GridDungeonChallengeCatalog.SELECTABLE_PERK_SLOTS)
        val userRef = db.collection("users").document(uid)
        return try {
            val nextMap = profile.selectedChallengeWeaponPerks + (weaponId to clean)
            userRef.update(mapOf("selectedChallengeWeaponPerks" to nextMap, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success("Updated ${clean.size}/3 perks for ${weapon.name}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun recordGridDungeonChallengeClear(
        profile: PlayerProfile,
        dungeonId: String,
        bossId: String,
        selectedModifierIds: List<String>,
        rewards: com.example.model.GridDungeonRewardBundle,
        droppedChallengeWeaponId: String?,
        weekKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val msg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, message) = com.example.model.GridDungeonProgressionEngine.computeChallengeClearMutation(
                    profile = live,
                    dungeonId = dungeonId,
                    bossId = bossId,
                    selectedModifierIds = selectedModifierIds,
                    rewards = rewards,
                    droppedChallengeWeaponId = droppedChallengeWeaponId,
                    weekKey = weekKey,
                ).getOrThrow()
                val validatedZordRewards = rewards.zordCrystalsEarned.filter { (zordId, shards) ->
                    if (shards <= 0) return@filter false
                    if (zordId == PyramidasAcquisitionPolicy.PYRAMIDAS_ZORD_ID) {
                        PyramidasAcquisitionPolicy.isEligibleForPyramidasGemDrop(
                            source = PyramidasDropSource.GRID_DUNGEON_BOSS,
                            bossId = bossId,
                            isChallengeMode = true,
                        )
                    } else {
                        true
                    }
                }
                val zordSnaps = validatedZordRewards.keys.associateWith { zId ->
                    tx.get(userRef.collection("zords").document(zId))
                }
                tx.update(
                    userRef,
                    mapOf(
                        "gridDungeonCredits" to nextProfile.gridDungeonCredits,
                        "powerCoins" to nextProfile.powerCoins,
                        "morphinCrystals" to nextProfile.morphinCrystals,
                        "gridDungeonBossClears" to nextProfile.gridDungeonBossClears,
                        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
                        "gridDungeonChallengeClears" to nextProfile.gridDungeonChallengeClears,
                        "unlockedMachineWeaponIds" to nextProfile.unlockedMachineWeaponIds,
                        "unlockedCosmeticIds" to nextProfile.unlockedCosmeticIds,
                        "zordMaterials" to nextProfile.zordMaterials,
                        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
                        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
                        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
                        "gridDungeonDiscoveredPuzzles" to nextProfile.gridDungeonDiscoveredPuzzles,
                        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
                        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
                        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
                        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                validatedZordRewards.forEach { (zordId, shards) ->
                    val zRef = userRef.collection("zords").document(zordId)
                    if (zordSnaps[zordId]?.exists() == true) {
                        tx.update(
                            zRef,
                            mapOf("shards" to FieldValue.increment(shards.toLong()), "updatedAt" to FieldValue.serverTimestamp()),
                        )
                    } else if (zordId == PyramidasAcquisitionPolicy.PYRAMIDAS_ZORD_ID) {
                        tx.set(
                            zRef,
                            mapOf(
                                "userId" to uid,
                                "zordId" to zordId,
                                "unlocked" to false,
                                "shards" to shards.toLong(),
                                "level" to 1L,
                                "stars" to 1L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
                val pyramidasBonus = validatedZordRewards[PyramidasAcquisitionPolicy.PYRAMIDAS_ZORD_ID] ?: 0
                if (pyramidasBonus > 0) {
                    "$message • +$pyramidasBonus ${PyramidasAcquisitionPolicy.PYRAMIDAS_GEM_NAME}s!"
                } else {
                    message
                }
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimMachineMoonBaseTriumph(
        profile: PlayerProfile,
        triumphId: String,
        weekKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val msg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, message) = com.example.model.GridDungeonProgressionEngine.computeTriumphClaimMutation(
                    profile = live,
                    triumphId = triumphId,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(
                    userRef,
                    mapOf(
                        "gridDungeonCredits" to nextProfile.gridDungeonCredits,
                        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
                        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
                        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
                        "gridDungeonDiscoveredPuzzles" to nextProfile.gridDungeonDiscoveredPuzzles,
                        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
                        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
                        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
                        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
                        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                message
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimSecretHunterReward(
        profile: PlayerProfile,
        choice: com.example.model.SecretHunterRewardChoice,
        weekKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val msg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, message) = com.example.model.GridDungeonProgressionEngine.computeSecretHunterClaimMutation(
                    profile = live,
                    choice = choice,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(
                    userRef,
                    mapOf(
                        "gridDungeonCredits" to nextProfile.gridDungeonCredits,
                        "supplyKeys" to nextProfile.supplyKeys,
                        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
                        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
                        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
                        "gridDungeonDiscoveredPuzzles" to nextProfile.gridDungeonDiscoveredPuzzles,
                        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
                        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
                        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
                        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
                        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                message
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun claimChallengeModifierMastery(
        profile: PlayerProfile,
        weekKey: String,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val msg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val (nextProfile, message) = com.example.model.GridDungeonProgressionEngine.computeChallengeModifierMasteryClaimMutation(
                    profile = live,
                    weekKey = weekKey,
                ).getOrThrow()
                tx.update(
                    userRef,
                    mapOf(
                        "gridDungeonCredits" to nextProfile.gridDungeonCredits,
                        "gridDungeonChallengeClears" to nextProfile.gridDungeonChallengeClears,
                        "unlockedCosmeticIds" to nextProfile.unlockedCosmeticIds,
                        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
                        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
                        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
                        "gridDungeonDiscoveredPuzzles" to nextProfile.gridDungeonDiscoveredPuzzles,
                        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
                        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
                        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
                        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
                        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                message
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    override suspend fun recordEndlessArenaRunFinalization(
        profile: PlayerProfile,
        rewards: com.example.model.EndlessArenaFinalRewards,
    ): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val userRef = db.collection("users").document(uid)
        return try {
            val msg = db.runTransaction { tx ->
                val live = tx.get(userRef).toObject(PlayerProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                val claimId = com.example.model.SecureRewardClaimEngine.endlessArenaRunClaimId(rewards.runId)
                if (claimId in live.claimedRewardLedger) {
                    throw IllegalStateException("Endless Arena run rewards already finalized.")
                }
                val nextBest = live.endlessArenaBestWave.toMutableMap()
                val prevBest = nextBest[rewards.arenaKind.key] ?: 0L
                if (rewards.wavesCleared.toLong() > prevBest) {
                    nextBest[rewards.arenaKind.key] = rewards.wavesCleared.toLong()
                }
                val validWeaponDrops = rewards.earnedWeaponIds.filter { wId ->
                    if (com.example.model.SpecialOpsWeaponCatalog.isBlackSaba(wId)) {
                        rewards.arenaKind == com.example.model.EndlessArenaKind.SOLO
                    } else {
                        com.example.model.SpecialOpsWeaponCatalog.isSpecOpsWeapon(wId)
                    }
                }
                val nextWeapons = (live.unlockedMachineWeaponIds + validWeaponDrops).distinct()
                tx.update(
                    userRef,
                    mapOf(
                        "claimedRewardLedger" to com.example.model.SecureRewardClaimEngine.appendToLedger(live.claimedRewardLedger, listOf(claimId)),
                        "specOpsCrystals" to live.specOpsCrystals + rewards.specOpsCrystals,
                        "powerCoins" to live.powerCoins + rewards.powerCoins,
                        "upgradeCores" to live.upgradeCores + rewards.upgradeCores,
                        "zordAlloys" to live.zordAlloys + rewards.zordAlloys,
                        "passXp" to live.passXp + rewards.passXp,
                        "endlessArenaBestWave" to nextBest,
                        "unlockedMachineWeaponIds" to nextWeapons,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                val dropSuffix = if (validWeaponDrops.isNotEmpty()) {
                    " • NEW WEAPON(S): " + validWeaponDrops.mapNotNull { com.example.model.SpecialOpsWeaponCatalog.weaponById(it)?.name }.joinToString(", ")
                } else ""
                "${rewards.arenaKind.title} Complete (Wave ${rewards.wavesCleared}): +${rewards.specOpsCrystals} Spec Ops Crystals$dropSuffix"
            }.await()
            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }
}

