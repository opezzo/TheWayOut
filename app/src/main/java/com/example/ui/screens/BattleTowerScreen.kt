package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.model.PlayerProfile
import com.example.model.SeasonPassTrackId
import com.example.model.ZordCombinationCatalog
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.EarthPrimeBladeStyle
import com.example.ui.components.EarthPrimeBladesContainer
import com.example.ui.components.TowerBladeAmbientBackdrop
import com.example.ui.components.TowerBladeAnimatedWindow
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicGunmetal
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

/**
 * Earth Prime — Battle Towers section redesigned with an Xbox 360 Blades-inspired
 * horizontal dashboard. Each Tower occupies its own distinct single-page, non-scrolling
 * Blade with its associated Battle Pass banner embedded directly inside the Tower UI.
 */
@Composable
fun BattleTowerScreen(
    data: GameDashboardData,
    selectedTowerId: BattleTowerId,
    selectedModifierIds: List<String>,
    onSelectTower: (BattleTowerId) -> Unit,
    onToggleModifier: (String) -> Unit,
    onLaunchTower: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenAdvisor: () -> Unit,
    onClaimTowerPassRank: (Int, SeasonPassTrackId) -> Unit = { _, _ -> },
    onClaimTowerPassPrestige: (SeasonPassTrackId) -> Unit = {},
    onClaimAllTowerPass: (SeasonPassTrackId) -> Unit = {},
    onClaimTowerMilestone: (BattleTowerId, Int) -> Unit = { _, _ -> },
    onEquipSuit: (String, String) -> Unit = { _, _ -> },
) {
    val profile = data.profile
    val towers = BattleTowerId.entries
    val selectedIndex = towers.indexOf(selectedTowerId).coerceAtLeast(0)
    val towerScore = remember(profile.towerProgress, profile.combatStats) {
        BattleTowerCatalog.computeBattleTowerScore(profile)
    }

    var activeBattlePassModalTrack by remember { mutableStateOf<SeasonPassTrackId?>(null) }
    var showMilestonesDialogFor by remember { mutableStateOf<BattleTowerId?>(null) }
    var showExpertModifiersDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("battle_tower_hub_screen"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Slim Top Tower Utility Bar (Score + Leaderboards + Alpha 5)
        Surface(
            color = CommandDeck,
            border = BorderStroke(1.dp, selectedTowerId.accentColor.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "Tower Score",
                        tint = MorphinGold,
                        modifier = Modifier.size(16.dp),
                    )
                    Column {
                        Text(
                            text = "TOWER SCORE",
                            fontSize = 7.5.sp,
                            color = MetallicSilver,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "$towerScore",
                            fontFamily = PixelifySansFamily,
                            fontSize = 12.sp,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onOpenLeaderboard,
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.8f)),
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tower_open_leaderboard_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Leaderboard,
                            contentDescription = "Leaderboards",
                            tint = CyberCyan,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "RANKS",
                            fontSize = 9.5.sp,
                            color = CyberCyan,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenAdvisor,
                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.8f)),
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tower_open_advisor_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Alpha 5 Advisor",
                            tint = MorphinGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ALPHA 5",
                            fontSize = 9.5.sp,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        val activeTowerSnap = remember(profile, selectedTowerId) {
            BattleTowerCatalog.snapshotFor(profile, selectedTowerId)
        }
        com.example.ui.components.ActivityBriefStrip(
            tag = "tower_activity_brief",
            title = "${selectedTowerId.title} • Floor ${activeTowerSnap.currentFloor}/${selectedTowerId.maxFloor}",
            summaryLine = "Highest F${activeTowerSnap.highestFloor} • ${selectedModifierIds.size} Active Modifiers • Score $towerScore",
            accentColor = selectedTowerId.accentColor,
            details = listOf(
                "Floor Progression" to "Winning a floor saves progress immediately and unlocks Next Tower Floor directly from the Victory panel.",
                "Modifiers" to "Enabling tactical modifiers increases enemy difficulty in exchange for higher Tower Score and milestone credit.",
                "Rewards" to "Earns Tower Pass XP, Zord Materials X/Y/Z, Upgrade Cores, and Leaderboard ranking points.",
            ),
        )

        // Xbox 360 Blades Horizontal Container (Standard Tower | Advanced Tower | Expert Tower)
        EarthPrimeBladesContainer(
            items = towers,
            selectedIndex = selectedIndex,
            onSelectIndex = { idx -> onSelectTower(towers[idx]) },
            styleFor = { tower -> towerBladeStyle(tower, profile) },
            testTagPrefix = "tower",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            animatedBackdrop = { tower, style ->
                TowerBladeAmbientBackdrop(
                    tower = tower,
                    style = style,
                    modifier = Modifier.matchParentSize(),
                )
            },
        ) { tower, style, contentModifier ->
            TowerSinglePageBladeContent(
                tower = tower,
                style = style,
                data = data,
                selectedModifierIds = selectedModifierIds,
                onOpenTowerBattlePass = { passTrack -> activeBattlePassModalTrack = passTrack },
                onOpenMilestones = { showMilestonesDialogFor = tower },
                onOpenModifiers = { showExpertModifiersDialog = true },
                onLaunchTower = onLaunchTower,
                modifier = contentModifier,
            )
        }
    }

    // Tower Battle Pass Modal (accessed directly from its associated Tower Blade's Battle Pass button)
    activeBattlePassModalTrack?.let { passTrack ->
        TowerBattlePassModal(
            trackId = passTrack,
            towerId = passTrack.associatedTowerId,
            profile = profile,
            onClaimRank = onClaimTowerPassRank,
            onClaimPrestige = onClaimTowerPassPrestige,
            onClaimAll = onClaimAllTowerPass,
            onClaimTowerMilestone = onClaimTowerMilestone,
            onEquipSuit = onEquipSuit,
            onDismiss = { activeBattlePassModalTrack = null },
        )
    }

    // One-Time Floor Milestones Modal (used by Towers without an associated Battle Pass)
    showMilestonesDialogFor?.let { tower ->
        TowerMilestonesDialog(
            tower = tower,
            profile = profile,
            onClaimTowerMilestone = onClaimTowerMilestone,
            onDismiss = { showMilestonesDialogFor = null },
        )
    }

    // Expert Tower Modifiers Modal (toggle up to 3 Lord Zedd modifiers for Hidden Floor 50 Boss)
    if (showExpertModifiersDialog) {
        ExpertTowerModifiersDialog(
            selectedModifierIds = selectedModifierIds,
            onToggleModifier = onToggleModifier,
            onDismiss = { showExpertModifiersDialog = false },
        )
    }
}

private fun towerBladeStyle(
    tower: BattleTowerId,
    profile: PlayerProfile,
): EarthPrimeBladeStyle {
    val associatedPass = BattlePassCatalog.battlePassForTower(tower)
    val hasClaimablePass = associatedPass != null &&
        BattlePassCatalog.countClaimableRewardsForTrackOnly(profile, associatedPass) > 0
    return when (tower) {
        BattleTowerId.STANDARD -> EarthPrimeBladeStyle(
            tagSuffix = tower.key,
            verticalTabLabel = "STANDARD",
            headerTitle = tower.title,
            headerBadge = "100 FL • NO CHECKPOINT",
            accentColor = ShadowViolet,
            secondaryAccent = CyberCyan,
            bodyTopColor = Color(0xFF281947),
            bodyMidColor = Color(0xFF161329),
            bodyBottomColor = Color(0xFF0D0B18),
            hasAlertDot = hasClaimablePass,
        )
        BattleTowerId.ADVANCED -> EarthPrimeBladeStyle(
            tagSuffix = tower.key,
            verticalTabLabel = "ADVANCED",
            headerTitle = tower.title,
            headerBadge = "100 FL • CP EVERY 10",
            accentColor = MorphinGold,
            secondaryAccent = CyberCyan,
            bodyTopColor = Color(0xFF3E2D0C),
            bodyMidColor = Color(0xFF1F1910),
            bodyBottomColor = Color(0xFF100D08),
            hasAlertDot = hasClaimablePass,
        )
        BattleTowerId.EXPERT_LORD_ZEDD -> EarthPrimeBladeStyle(
            tagSuffix = tower.key,
            verticalTabLabel = "EXPERT ZEDD",
            headerTitle = tower.title,
            headerBadge = "50 FL • CP EVERY 5",
            accentColor = RangerCrimson,
            secondaryAccent = MorphinGold,
            bodyTopColor = Color(0xFF441118),
            bodyMidColor = Color(0xFF210D13),
            bodyBottomColor = Color(0xFF10070B),
            hasAlertDot = false,
        )
        BattleTowerId.GALAXY_STRATOFORCE -> {
            val unlocked = BattleTowerCatalog.isTowerUnlocked(tower, profile)
            EarthPrimeBladeStyle(
                tagSuffix = tower.key,
                verticalTabLabel = "GALAXY T4",
                headerTitle = tower.title,
                headerBadge = if (unlocked) "100 FL • CP EVERY 10" else "LOCKED • CLEAR ACT II",
                accentColor = CyberCyan,
                secondaryAccent = MorphinGold,
                bodyTopColor = Color(0xFF0E2944),
                bodyMidColor = Color(0xFF0A1A2D),
                bodyBottomColor = Color(0xFF060E18),
                hasAlertDot = unlocked && hasClaimablePass,
            )
        }
        BattleTowerId.AQUITAR_RED_SPIRE -> EarthPrimeBladeStyle(
            tagSuffix = tower.key,
            verticalTabLabel = "AQUITAR RED",
            headerTitle = tower.title,
            headerBadge = "100 FL • CP EVERY 10",
            accentColor = RangerCrimson,
            secondaryAccent = CyberCyan,
            bodyTopColor = Color(0xFF3A1024),
            bodyMidColor = Color(0xFF1F0C1A),
            bodyBottomColor = Color(0xFF0D0710),
            hasAlertDot = hasClaimablePass,
        )
        BattleTowerId.AQUITAR_BLACK_ABYSS -> EarthPrimeBladeStyle(
            tagSuffix = tower.key,
            verticalTabLabel = "AQUITAR BLK",
            headerTitle = tower.title,
            headerBadge = "100 FL • CP EVERY 10",
            accentColor = ShadowViolet,
            secondaryAccent = CyberCyan,
            bodyTopColor = Color(0xFF1A1638),
            bodyMidColor = Color(0xFF100E24),
            bodyBottomColor = Color(0xFF080712),
            hasAlertDot = hasClaimablePass,
        )
        BattleTowerId.OVERDRIVE_BLUE_GYRO_SPIRE -> EarthPrimeBladeStyle(
            tagSuffix = tower.key,
            verticalTabLabel = "OVERDRIVE T7",
            headerTitle = tower.title,
            headerBadge = "100 FL • CP EVERY 10",
            accentColor = RangerBlue,
            secondaryAccent = MorphinGold,
            bodyTopColor = Color(0xFF0D2344),
            bodyMidColor = Color(0xFF081428),
            bodyBottomColor = Color(0xFF040A14),
            hasAlertDot = hasClaimablePass,
        )
        BattleTowerId.ASTRO_SPACE_SPIRE -> {
            val unlocked = BattleTowerCatalog.isTowerUnlocked(tower, profile)
            EarthPrimeBladeStyle(
                tagSuffix = tower.key,
                verticalTabLabel = "ASTRO T8",
                headerTitle = tower.title,
                headerBadge = if (unlocked) "100 FL • CP EVERY 10" else "LOCKED • CLEAR ACT III",
                accentColor = Color(0xFFF472B6),
                secondaryAccent = MorphinGold,
                bodyTopColor = Color(0xFF2B133B),
                bodyMidColor = Color(0xFF170B26),
                bodyBottomColor = Color(0xFF090514),
                hasAlertDot = unlocked && hasClaimablePass,
            )
        }
    }
}

@Composable
private fun TowerSinglePageBladeContent(
    tower: BattleTowerId,
    style: EarthPrimeBladeStyle,
    data: GameDashboardData,
    selectedModifierIds: List<String>,
    onOpenTowerBattlePass: (SeasonPassTrackId) -> Unit,
    onOpenMilestones: () -> Unit,
    onOpenModifiers: () -> Unit,
    onLaunchTower: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = data.profile
    val snapshot = remember(profile.towerProgress, tower) {
        BattleTowerCatalog.snapshotFor(profile, tower)
    }
    val associatedBattlePass = remember(tower) {
        BattlePassCatalog.battlePassForTower(tower)
    }
    val effectiveMods = if (tower == BattleTowerId.EXPERT_LORD_ZEDD) selectedModifierIds else emptyList()
    val floorPreviewRewards = remember(tower, snapshot.currentFloor, effectiveMods, profile.claimedTowerMilestones) {
        val milestone = BattleTowerCatalog.milestoneFor(tower, snapshot.currentFloor)
        val isFirstClear = milestone != null && milestone.milestoneKey !in profile.claimedTowerMilestones
        BattleTowerCatalog.previewFloorRewards(
            towerId = tower,
            floor = snapshot.currentFloor,
            activeModifierIds = effectiveMods,
            isFirstClearOfMilestone = isFirstClear,
            hiddenZordCleared = tower == BattleTowerId.EXPERT_LORD_ZEDD &&
                snapshot.currentFloor == 50 &&
                BattleTowerCatalog.hasAllThreeModifiers(effectiveMods),
        )
    }
    val milestones = remember(tower) {
        BattleTowerCatalog.milestones.filter { it.towerId == tower }
    }
    val claimedMilestoneCount = remember(milestones, profile.claimedTowerMilestones) {
        milestones.count { it.milestoneKey in profile.claimedTowerMilestones }
    }

    val showcaseRanger = remember(tower, profile.favoriteRangerId, data.rangers) {
        tower.featuredRangerId?.let { GameCatalog.getRanger(it) }
            ?: GameCatalog.getRanger(profile.favoriteRangerId)
            ?: data.rangers.firstOrNull { it.unlocked }?.let { GameCatalog.getRanger(it.rangerId) }
            ?: GameCatalog.rangers.first()
    }
    val showcaseSuitFormId = remember(showcaseRanger.id, profile.equippedSuits) {
        profile.equippedSuits[showcaseRanger.id]
    }
    val companionShowcaseRanger = remember(tower) {
        tower.companionFeaturedRangerId?.let { GameCatalog.getRanger(it) }
    }
    val companionShowcaseSuitFormId = remember(companionShowcaseRanger?.id, profile.equippedSuits) {
        companionShowcaseRanger?.id?.let { profile.equippedSuits[it] }
    }
    val activeCombo = remember(profile.activeCombinedZordId, profile.activeZordId, data.zords) {
        val candidateId = profile.activeCombinedZordId.ifBlank { profile.activeZordId }
        ZordCombinationCatalog.getCombination(candidateId)
            ?.takeIf { ZordCombinationCatalog.isCombinationEligible(it, data.zords) }
    }
    val equippedZordDef = remember(profile.activeZordId, activeCombo) {
        if (activeCombo != null) null else GameCatalog.getZord(profile.activeZordId) ?: GameCatalog.zords.first()
    }
    val zName = activeCombo?.name ?: equippedZordDef?.name ?: "Dino Megazord"
    val zPrimary = activeCombo?.primaryColor ?: equippedZordDef?.color ?: RangerCrimson
    val zAccent = activeCombo?.accentColor ?: equippedZordDef?.accentColor ?: MorphinGold
    val zId = activeCombo?.requiredZordIds?.firstOrNull() ?: equippedZordDef?.id ?: "zord_dino_megazord"

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // 1. Bespoke Animated Ranger & Tower Diorama Window
            //    (Incorporates live Ranger animation, Tower VFX, Zord Ready Pod, Milestones button,
            //     and illuminated Floor Progress Bar + Checkpoint telemetry)
            TowerBladeAnimatedWindow(
                tower = tower,
                style = style,
                snapshot = snapshot,
                showcaseRanger = showcaseRanger,
                showcaseSuitFormId = showcaseSuitFormId,
                activeZordId = zId,
                activeZordName = zName,
                activeZordPrimary = zPrimary,
                activeZordAccent = zAccent,
                claimedMilestoneCount = claimedMilestoneCount,
                totalMilestoneCount = milestones.size,
                selectedModifierIds = selectedModifierIds,
                onOpenMilestones = onOpenMilestones,
                onOpenModifiers = onOpenModifiers,
                companionShowcaseRanger = companionShowcaseRanger,
                companionShowcaseSuitFormId = companionShowcaseSuitFormId,
            )

            // 2. Floor Reward Projection Strip
            Surface(
                color = ObsidianVoid.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, style.accentColor.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
            Column(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "FLOOR ${snapshot.currentFloor} REWARDS",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyberCyan,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (floorPreviewRewards.coins > 0) {
                        TowerRewardChip(kind = CanonicalResourceKind.POWER_COINS, text = "+${floorPreviewRewards.coins}")
                    }
                    if (floorPreviewRewards.morphinCrystals > 0) {
                        TowerRewardChip(kind = CanonicalResourceKind.MORPHIN_CRYSTALS, text = "+${floorPreviewRewards.morphinCrystals}")
                    }
                    if (floorPreviewRewards.passXp > 0) {
                        TowerRewardChip(kind = CanonicalResourceKind.PASS_XP, text = "+${floorPreviewRewards.passXp} XP")
                    }
                    if (floorPreviewRewards.materialX > 0) {
                        TowerRewardChip(kind = CanonicalResourceKind.ZORD_MAT_X, text = "+${floorPreviewRewards.materialX}X")
                    }
                    if (floorPreviewRewards.materialY > 0) {
                        TowerRewardChip(kind = CanonicalResourceKind.ZORD_MAT_Y, text = "+${floorPreviewRewards.materialY}Y")
                    }
                    if (floorPreviewRewards.materialZ > 0) {
                        TowerRewardChip(kind = CanonicalResourceKind.ZORD_MAT_Z, text = "+${floorPreviewRewards.materialZ}Z")
                    }
                    if (floorPreviewRewards.xazordAlloys > 0) {
                        TowerRewardChip(kind = CanonicalResourceKind.ZORD_ALLOY_XA, text = "+${floorPreviewRewards.xazordAlloys} Zord Alloy")
                    }
                    if (floorPreviewRewards.gridCreds > 0) {
                        TowerRewardChip(kind = CanonicalResourceKind.GRID_CREDS, text = "+${floorPreviewRewards.gridCreds}")
                    }
                    if (floorPreviewRewards.gemColor != null && floorPreviewRewards.gemAmount > 0) {
                        TowerRewardChip(
                            kind = CanonicalResourceKind.COLOR_CRYSTAL,
                            text = "+${floorPreviewRewards.gemAmount} ${floorPreviewRewards.gemColor.label}",
                        )
                    }
                    if (floorPreviewRewards.featuredShardAmount > 0 && floorPreviewRewards.featuredShardRangerId != null) {
                        val rName = GameCatalog.getRanger(floorPreviewRewards.featuredShardRangerId)?.name ?: "Shard"
                        TowerRewardChip(
                            kind = CanonicalResourceKind.RANGER_SHARD,
                            text = "+${floorPreviewRewards.featuredShardAmount} $rName",
                        )
                    }
                }
            }
        }

        // 4. Tower-Specific Feature Card:
        //    - Towers with a Battle Pass access it cleanly via the single bottom Battle Pass button below
        //      (no duplicate embedded banner).
        //    - Expert Tower (no Battle Pass): Compact Lord Zedd Modifiers & Hidden Serpentera Boss Control Card.
        if (associatedBattlePass == null) {
            val allThreeArmed = BattleTowerCatalog.hasAllThreeModifiers(selectedModifierIds)
            Surface(
                onClick = onOpenModifiers,
                color = ObsidianVoid.copy(alpha = 0.86f),
                border = BorderStroke(
                    width = if (allThreeArmed) 1.6.dp else 1.2.dp,
                    color = if (allThreeArmed) MorphinGold else RangerCrimson.copy(alpha = 0.85f),
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("expert_tower_modifiers_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    RangerCrimson.copy(alpha = 0.22f),
                                    ObsidianVoid.copy(alpha = 0.90f),
                                ),
                            ),
                        )
                        .padding(horizontal = 9.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = RangerCrimson.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, if (allThreeArmed) MorphinGold else RangerCrimson),
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = "Configure Expert Modifiers",
                                tint = if (allThreeArmed) MorphinGold else RangerCrimson,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "ZEDD MODIFIERS (${selectedModifierIds.size}/3 ACTIVE)",
                            fontFamily = PixelifySansFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (allThreeArmed) MorphinGold else RangerCrimson,
                        )
                        Text(
                            text = if (allThreeArmed) {
                                "HIDDEN FLOOR 50 SERPENTERA TITAN ARMED!"
                            } else {
                                "Tap to toggle Modifiers • Arm all 3 for Hidden Zord Boss"
                            },
                            fontSize = 8.5.sp,
                            color = if (allThreeArmed) MorphinGold else TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        color = if (allThreeArmed) MorphinGold else RangerCrimson.copy(alpha = 0.24f),
                        shape = RoundedCornerShape(7.dp),
                    ) {
                        Text(
                            text = "EDIT",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (allThreeArmed) ObsidianVoid else TextPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
        }

        // 5. Tower Battle Pass (or Milestones on Towers without a Battle Pass) & Launch Actions
        val isTowerUnlocked = BattleTowerCatalog.isTowerUnlocked(tower, profile)
        if (associatedBattlePass != null) {
            val passSnapshot = remember(profile, associatedBattlePass) {
                BattlePassCatalog.computeProgressSnapshot(profile, associatedBattlePass)
            }
            val claimablePassCount = remember(profile, associatedBattlePass) {
                BattlePassCatalog.countClaimableRewardsForTrackOnly(profile, associatedBattlePass)
            }
            val claimableMilestoneCount = remember(milestones, snapshot.highestFloor, profile.claimedTowerMilestones) {
                milestones.count { snapshot.highestFloor >= it.floor && it.milestoneKey !in profile.claimedTowerMilestones }
            }
            val totalClaimable = claimablePassCount + claimableMilestoneCount
            OutlinedButton(
                onClick = { onOpenTowerBattlePass(associatedBattlePass) },
                border = BorderStroke(
                    width = if (totalClaimable > 0) 1.5.dp else 1.2.dp,
                    color = if (totalClaimable > 0) SuccessGreen else associatedBattlePass.accentColor.copy(alpha = 0.9f),
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("tower_battle_pass_button_${tower.key}"),
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = "Battle Pass",
                    tint = if (totalClaimable > 0) SuccessGreen else associatedBattlePass.accentColor,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (totalClaimable > 0) {
                        "BATTLE PASS • RK ${passSnapshot.baseRank} ($totalClaimable READY)"
                    } else {
                        "BATTLE PASS • RANK ${passSnapshot.baseRank}/${BattlePassCatalog.MAX_BASE_RANK}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (totalClaimable > 0) SuccessGreen else associatedBattlePass.accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            OutlinedButton(
                onClick = onOpenMilestones,
                border = BorderStroke(1.2.dp, MorphinGold.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("tower_challenges_button_${tower.key}"),
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = "Tower Floor Milestones",
                    tint = MorphinGold,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "FLOOR MILESTONES ($claimedMilestoneCount/${milestones.size})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Button(
            onClick = { if (isTowerUnlocked) onLaunchTower() },
            enabled = isTowerUnlocked,
            colors = ButtonDefaults.buttonColors(
                containerColor = style.accentColor,
                contentColor = if (tower == BattleTowerId.ADVANCED || tower == BattleTowerId.GALAXY_STRATOFORCE) ObsidianVoid else TextPrimary,
                disabledContainerColor = MetallicGunmetal,
                disabledContentColor = TextSecondary,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("launch_battle_tower_button"),
        ) {
            Icon(
                imageVector = if (isTowerUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                contentDescription = null,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = when {
                    !isTowerUnlocked -> when (tower.requiredCompletedActId) {
                        EarthPrimeCampaignCatalog.ACT_3_ID -> "LOCKED • COMPLETE CAMPAIGN ACT III TO UNLOCK"
                        else -> "LOCKED • COMPLETE CAMPAIGN ACT II TO UNLOCK"
                    }
                    tower == BattleTowerId.EXPERT_LORD_ZEDD && snapshot.currentFloor == 50 ->
                        "CHALLENGE LORD ZEDD • FLOOR 50"
                    else ->
                        "LAUNCH ${tower.difficultyLabel} FLOOR ${snapshot.currentFloor}"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TowerMilestonesDialog(
    tower: BattleTowerId,
    profile: PlayerProfile,
    onClaimTowerMilestone: (BattleTowerId, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val milestones = remember(tower) {
        BattleTowerCatalog.milestones.filter { it.towerId == tower }
    }
    val snapshot = remember(profile.towerProgress, tower) {
        BattleTowerCatalog.snapshotFor(profile, tower)
    }
    val associatedPass = remember(tower) {
        BattlePassCatalog.battlePassForTower(tower)
    }
    val passRanks = remember(associatedPass) {
        associatedPass?.let { BattlePassCatalog.ranksForTrack(it) }.orEmpty()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MetallicGunmetal,
        titleContentColor = tower.accentColor,
        title = {
            Text(
                text = "${tower.title.uppercase()} • FLOOR MILESTONES",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = tower.accentColor,
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .testTag("tower_milestones_dialog_${tower.key}"),
            ) {
                Text(
                    text = "ONE-TIME FLOOR MILESTONES (HIGHEST FLOOR: ${snapshot.highestFloor})",
                    fontFamily = PixelifySansFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                )
                if (milestones.isEmpty()) {
                    Text(
                        text = "No one-time milestones configured for this tower.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                } else {
                    milestones.forEach { m ->
                        val claimed = m.milestoneKey in profile.claimedTowerMilestones
                        val unlocked = snapshot.highestFloor >= m.floor
                        val claimable = unlocked && !claimed
                        Surface(
                            color = when {
                                claimed -> SuccessGreen.copy(alpha = 0.14f)
                                claimable -> MorphinGold.copy(alpha = 0.14f)
                                else -> CommandDeck
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    claimed -> SuccessGreen
                                    claimable -> MorphinGold
                                    else -> BorderSteel
                                },
                            ),
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (claimed) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                                    contentDescription = if (claimed) "Claimed" else if (claimable) "Unlocked" else "Locked",
                                    tint = if (claimed) SuccessGreen else if (claimable) MorphinGold else TextSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${m.title} (Floor ${m.floor})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (claimed) SuccessGreen else TextPrimary,
                                    )
                                    Text(
                                        text = m.rewardLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                    )
                                }
                                if (claimable) {
                                    Button(
                                        onClick = { onClaimTowerMilestone(tower, m.floor) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MorphinGold, contentColor = ObsidianVoid),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("claim_tower_milestone_${tower.key}_${m.floor}"),
                                    ) {
                                        Text("CLAIM", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                }

                if (passRanks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "TOWER BATTLE PASS REWARD TRACK & DROPS",
                        fontFamily = PixelifySansFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MorphinGold,
                    )
                    passRanks.forEach { rankDef ->
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, BorderSteel),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Rank ${rankDef.rank} • ${rankDef.title}",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MorphinGold,
                                    )
                                    Text(
                                        text = "${rankDef.requiredXp} XP",
                                        fontSize = 8.sp,
                                        color = MetallicSilver,
                                    )
                                }
                                Text(
                                    text = rankDef.subtitle,
                                    fontSize = 8.5.sp,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("CLOSE", color = MorphinGold, fontWeight = FontWeight.ExtraBold)
            }
        },
    )
}

@Composable
private fun ExpertTowerModifiersDialog(
    selectedModifierIds: List<String>,
    onToggleModifier: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val allThreeLocked = BattleTowerCatalog.hasAllThreeModifiers(selectedModifierIds)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MetallicGunmetal,
        titleContentColor = RangerCrimson,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "LORD ZEDD CHALLENGE MODIFIERS",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = RangerCrimson,
                )
                Text(
                    text = if (allThreeLocked) {
                        "ALL 3 ARMED • HIDDEN FLOOR 50 SERPENTERA TITAN ACTIVE"
                    } else {
                        "Active: ${selectedModifierIds.size}/3 • Arm all 3 for Hidden Zord Boss"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (allThreeLocked) MorphinGold else MetallicSilver,
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("expert_modifiers_dialog"),
            ) {
                BattleTowerCatalog.modifiers.forEach { mod ->
                    val isActive = mod.id in selectedModifierIds
                    Surface(
                        color = if (isActive) mod.accentColor.copy(alpha = 0.14f) else CommandDeck,
                        border = BorderStroke(1.dp, if (isActive) mod.accentColor else BorderSteel),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleModifier(mod.id) }
                            .testTag("tower_modifier_${mod.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mod.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) mod.accentColor else TextPrimary,
                                )
                                Text(
                                    text = mod.summary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                            }
                            Switch(
                                checked = isActive,
                                onCheckedChange = { onToggleModifier(mod.id) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianVoid,
                                    checkedTrackColor = mod.accentColor,
                                ),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("DONE", color = MorphinGold, fontWeight = FontWeight.ExtraBold)
            }
        },
    )
}

@Composable
private fun TowerRewardChip(
    kind: CanonicalResourceKind,
    text: String,
) {
    Surface(
        color = SteelSurface,
        border = BorderStroke(1.dp, kind.accentColor.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(7.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            CanonicalResourceIcon(kind = kind, size = 14.dp)
            Text(
                text = text,
                fontSize = 9.5.sp,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
