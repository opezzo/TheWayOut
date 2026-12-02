package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val callsign: String = "RookieRanger",
    val level: Long = 1L,
    val xp: Long = 0L,
    val powerCoins: Long = 600L,
    val morphinCrystals: Long = 150L,
    val supplyKeys: Long = 3L,
    val upgradeCores: Long = 6L,
    val zordAlloys: Long = 4L,
    val pvpRating: Long = 1000L,
    val pvpWins: Long = 0L,
    val passXp: Long = 0L,
    val passPremiumUnlocked: Boolean = false,
    val claimedPassTiers: List<String> = emptyList(),
    val gridCreds: Long = 0L,
    val unlockedSuitIds: List<String> = emptyList(),
    val equippedSuits: Map<String, String> = emptyMap(),
    val completedPassActs: List<String> = emptyList(),
    val squadIds: List<String> = emptyList(),
    val squadFormation: Map<String, Int> = emptyMap(),
    val colorGems: Map<String, Long> = emptyMap(),
    val activeZordId: String = "zord_dino_megazord",
    val multiZordIds: List<String> = emptyList(),
    val activeCombinedZordId: String = "",
    val clanId: String = "",
    val completedMissions: Long = 0L,
    val missionStars: Map<String, Long> = emptyMap(),
    val claimedChapterChests: List<String> = emptyList(),
    val dailyResetKey: String = "",
    val dailyProgress: Map<String, Long> = emptyMap(),
    val claimedDailyMissionIds: List<String> = emptyList(),
    val dailyCrystalTrialRuns: Map<String, Long> = emptyMap(),
    val equippedTitleId: String = "title_rookie",
    val equippedPlateId: String = "plate_command_steel",
    val equippedInsigniaId: String = "",
    val favoriteRangerId: String = "",
    val totalBattlesWon: Long = 0L,
    val raidAttacksToday: Long = 0L,
    val zordMaterials: Map<String, Long> = emptyMap(),
    val towerProgress: Map<String, String> = emptyMap(),
    val claimedTowerMilestones: List<String> = emptyList(),
    val activeSeasonPassId: String = "general",
    val passXpByTrack: Map<String, Long> = emptyMap(),
    val combatStats: Map<String, Long> = emptyMap(),
    val unlockedCosmeticIds: List<String> = emptyList(),
    val equippedZordCosmeticId: String = "",
    val equippedAbilityVfxId: String = "",
    val equippedRangerVfx: Map<String, String> = emptyMap(),
    val friendUids: List<String> = emptyList(),
    val leaderboardOptIn: Boolean = true,
    val activeFormationSlot: Long = 0L,
    val savedFormations: Map<String, String> = emptyMap(),
    val expeditionGems: Long = 0L,
    val activeExpeditions: Map<String, String> = emptyMap(),
    val completedExpeditionCounts: Map<String, Long> = emptyMap(),
    val expeditionPassXp: Long = 0L,
    val claimedExpeditionPassLevels: List<String> = emptyList(),
    val expeditionStats: Map<String, Long> = emptyMap(),
    val missionSelectedDifficulties: Map<String, String> = emptyMap(),
    val missionDifficultyClears: List<String> = emptyList(),
    val codexDiscoveries: Map<String, String> = emptyMap(),
    val claimedCodexRewards: List<String> = emptyList(),
    val bossAdaptationMemory: Map<String, String> = emptyMap(),
    val specOpsCrystals: Long = 0L,
    val specOpsWeekKey: String = "",
    val specOpsWeeklyClears: Map<String, Long> = emptyMap(),
    val specOpsDifficultyClears: Map<String, Long> = emptyMap(),
    val specOpsChallengeProgress: Map<String, Long> = emptyMap(),
    val specOpsClaimedChallenges: List<String> = emptyList(),
    val specOpsShopPurchases: Map<String, Long> = emptyMap(),
    val activeMasterId: String = "",
    val committedMasterIds: List<String> = emptyList(),
    val completedMasterIds: List<String> = emptyList(),
    val masterLevels: Map<String, Long> = emptyMap(),
    val masterXp: Map<String, Long> = emptyMap(),
    val completedMasterChallengeIds: List<String> = emptyList(),
    val activeMasterFocusNodes: Map<String, String> = emptyMap(),
    val claimedMasterRewardIds: List<String> = emptyList(),
    val masterProgressionResetVersion: Long = 0L,
    val claimedBattlizerSelections: Map<String, String> = emptyMap(),
    // Earth Prime Campaign Overhaul, Shared 5-Star Performance & Expedition 5-Star Persistence
    val activityBestStars: Map<String, Long> = emptyMap(),
    val activityBestScores: Map<String, Long> = emptyMap(),
    val completedCampaignActs: List<String> = emptyList(),
    val claimedActCompletionRewards: List<String> = emptyList(),
    val claimedActMilestones: List<String> = emptyList(),
    val completedActChallenges: List<String> = emptyList(),
    val claimedActChallenges: List<String> = emptyList(),
    val claimedActMasteryRewards: List<String> = emptyList(),
    val claimedStarMilestones: List<String> = emptyList(),
    val expeditionBestStars: Map<String, Long> = emptyMap(),
    val expeditionBestScores: Map<String, Long> = emptyMap(),
    val expeditionLegacyGrades: Map<String, String> = emptyMap(),
    // Machine Moon Base Grid Dungeon, Machine Empire Alternate Weapons & Grid Dungeon Shop
    val gridDungeonCredits: Long = 0L,
    val unlockedMachineWeaponIds: List<String> = emptyList(),
    val equippedMachineWeapons: Map<String, String> = emptyMap(),
    val selectedMachineWeaponPassives: Map<String, String> = emptyMap(),
    val gridDungeonBossClears: Map<String, Long> = emptyMap(),
    val gridDungeonWeeklyMondoClearWeek: String = "",
    val gridDungeonChestsOpened: Long = 0L,
    val gridDungeonShopPurchases: Map<String, Long> = emptyMap(),
    val gridDungeonExploredRooms: List<String> = emptyList(),
    val gridDungeonSolvedPuzzles: List<String> = emptyList(),
    val gridDungeonWeeklyItems: List<String> = emptyList(),
    val gridDungeonWeeklyClearedRooms: Map<String, String> = emptyMap(),
    val completedTutorialIds: List<String> = emptyList(),
    val visitedTutorialSections: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class OwnedRanger(
    @DocumentId val id: String = "",
    val userId: String = "",
    val rangerId: String = "",
    val unlocked: Boolean = false,
    val shards: Long = 0L,
    val level: Long = 1L,
    val stars: Long = 1L,
    val prestigeLevel: Long = 0L,
    val weaponRank: Long = 1L,
    val moveRanks: Map<String, Long> = emptyMap(),
    val equippedWeaponEnhancements: List<String> = emptyList(),
    val equippedAlternateWeaponId: String = "",
    val selectedMachinePassiveId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class OwnedZord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val zordId: String = "",
    val unlocked: Boolean = false,
    val shards: Long = 0L,
    val level: Long = 1L,
    val stars: Long = 1L,
    val prestigeLevel: Long = 0L,
    val reactorTier: Long = 1L,
    val chassisTier: Long = 1L,
    val passiveRanks: Map<String, Long> = emptyMap(),
    val componentLevels: Map<String, Long> = emptyMap(),
    val selectedFormId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PvpProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val callsign: String = "",
    val level: Long = 1L,
    val pvpRating: Long = 1000L,
    val pvpWins: Long = 0L,
    val squadIds: List<String> = emptyList(),
    val squadPower: Long = 0L,
    val activeZordId: String = "zord_dino_megazord",
    val activeZordPower: Long = 0L,
    val arenaOpen: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PvpLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val opponentName: String = "",
    val opponentRating: Long = 1000L,
    val victory: Boolean = false,
    val ratingDelta: Long = 0L,
    val zordUsedId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Clan(
    @DocumentId val id: String = "",
    val name: String = "",
    val tag: String = "",
    val leaderId: String = "",
    val memberUids: List<String> = emptyList(),
    val memberCount: Long = 1L,
    val raidBossName: String = "Goldar Colossus",
    val raidBossLevel: Long = 1L,
    val raidBossHp: Long = 5000L,
    val raidBossMaxHp: Long = 5000L,
    val totalRaidDamage: Long = 0L,
    @get:PropertyName("isPublic") @PropertyName("isPublic")
    val isPublic: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ClanMessage(
    @DocumentId val id: String = "",
    val clanId: String = "",
    val senderId: String = "",
    val senderCallsign: String = "",
    val text: String = "",
    val messageType: String = "CHAT",
    val damageDealt: Long = 0L,
    val clanIsPublic: Boolean = true,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
)
