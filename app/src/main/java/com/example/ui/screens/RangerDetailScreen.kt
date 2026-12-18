package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.AdditiveStatPipeline
import com.example.model.BattlePassCatalog
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.InnateLoadoutWeaponCatalog
import com.example.model.MachineAlternateWeaponDef
import com.example.model.MasteredWeaponCatalog
import com.example.model.MoveProgressionCatalog
import com.example.model.PlayerProfile
import com.example.model.RangerComboQueryEngine
import com.example.model.RangerDef
import com.example.model.RangerMasteryBonuses
import com.example.model.RangerMasteryCatalog
import com.example.model.RangerModeChangeCatalog
import com.example.model.RangerModeChangeSpec
import com.example.model.RangerStarAndPrestigeCatalog
import com.example.model.RangerUniqueAbilityDef
import com.example.model.SignatureWeaponCatalog
import com.example.model.SignatureWeaponDef
import com.example.model.SpecialCampaignCatalog
import com.example.model.SpecialOpsWeaponCatalog
import com.example.model.SuitFormDef
import com.example.model.WeaponComputedStats
import com.example.model.WeaponEquipmentResolver
import com.example.model.WeaponOverhaulCatalog
import com.example.model.WeaponUpgradeCost
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.components.ArchetypeInspectionCard
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.EarthPrimeBladeStyle
import com.example.ui.components.EarthPrimeBladesContainer
import com.example.ui.components.NineStatGridPanel
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.components.ResourceCostBadge
import com.example.ui.components.UniversalMaterialBannerFlow
import com.example.ui.hd2d.Hd2dRangerHelmetArtwork
import com.example.ui.hd2d.Hd2dRangerSpritePreview
import com.example.ui.hd2d.Hd2dSignatureWeaponSprite
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData
import kotlin.math.roundToInt

enum class RangerDetailBlade(
    val pillLabel: String,
    val headerTitle: String,
    val tagSuffix: String,
) {
    STATS("STATS", "Stats & Progression", "stats"),
    WEAPON("WEAPON", "Signature Weapon", "weapon"),
    MOVES("MOVES", "Ranger Moves", "moves"),
    PROFILE("PROFILE", "Profile & Showcase", "profile"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RangerDetailScreen(
    rangerId: String,
    data: GameDashboardData,
    onBack: () -> Unit,
    onToggleSquad: () -> Unit,
    onTrainLevel: () -> Unit,
    onUnlockOrStarUp: () -> Unit,
    onPrestige: () -> Unit = {},
    onUpgradeMove: (Int) -> Unit = {},
    onUpgradeWeapon: () -> Unit = {},
    onToggleWeaponEnhancement: (String) -> Unit = {},
    onEquipSuit: (String?) -> Unit = {},
    onEquipWeapon: (String) -> Unit = {},
    onSelectWeaponPassive: (weaponId: String, passiveId: String) -> Unit = { _, _ -> },
) {
    val def = remember(rangerId) { GameCatalog.getRanger(rangerId) }
    if (def == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Ranger Dossier Not Found", style = MaterialTheme.typography.titleLarge, color = RangerCrimson)
                Button(
                    onClick = onBack,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("RETURN TO ROSTER")
                }
            }
        }
        return
    }

    val rawOwned = data.rangers.find { it.rangerId == def.id }
    val owned = remember(rawOwned, data.profile) {
        rawOwned?.let { WeaponEquipmentResolver.reconcileOwnedRanger(it, data.profile) }
    }
    val unlocked = owned?.unlocked == true
    val isEventExclusive = def.id in SpecialCampaignCatalog.eventRangerIds
    val isAct3Reserved = EarthPrimeCampaignCatalog.isAct3ReservedRanger(def.id)
    val inSquad = def.id in data.profile.squadIds
    val level = (owned?.level ?: 1L).toInt().coerceIn(1, RangerMasteryCatalog.MAX_RANGER_LEVEL)
    val starPrestige = RangerStarAndPrestigeCatalog.evaluateBonuses(owned)
    val stars = starPrestige.stars
    val prestige = starPrestige.prestigeLevel
    val shards = (owned?.shards ?: 0L).toInt()
    val nextStarCost = RangerStarAndPrestigeCatalog.nextStarUpgradeCost(owned)
    val nextShardGoal = if (unlocked) {
        nextStarCost?.requiredShards?.toInt() ?: 0
    } else {
        def.unlockShards
    }
    val power = GameCatalog.computeRangerPower(def, owned)

    val firestoreRanger = remember(def.id) { GameCatalog.toFirestoreRanger(def) }
    val element = firestoreRanger.elementEnum()

    val suitForms = remember(def.id) { BattlePassCatalog.equippableSuitsForRanger(def.id) }
    val modeChangeSpecs = remember(def.id) { RangerModeChangeCatalog.specsFor(def.id) }
    val equippedSuit = BattlePassCatalog.equippedSuitForRanger(data.profile, def.id)

    val equippedAlternateWeaponId = remember(def.id, owned, data.profile) {
        WeaponEquipmentResolver.resolveEquippedAlternateWeaponId(def.id, owned, data.profile)
    }
    val selectedPassiveId = remember(equippedAlternateWeaponId, owned, data.profile) {
        WeaponEquipmentResolver.resolveSelectedPassiveId(equippedAlternateWeaponId, owned, data.profile)
    }
    val unlockedAltWeapons = remember(def.id, data.profile.unlockedMachineWeaponIds) {
        WeaponEquipmentResolver.unlockedEligibleAlternateWeapons(def.id, data.profile)
    }
    val weaponDef = remember(def.id, equippedAlternateWeaponId, selectedPassiveId) {
        SignatureWeaponCatalog.weaponFor(
            rangerId = def.id,
            equippedAlternateWeaponId = equippedAlternateWeaponId.ifBlank { null },
            selectedMachinePassiveId = selectedPassiveId.ifBlank { null },
        )
    }
    val weaponRank = (owned?.weaponRank ?: 1L).toInt().coerceIn(1, SignatureWeaponCatalog.MAX_WEAPON_RANK)
    val weaponStats = remember(weaponDef.id, weaponRank) {
        SignatureWeaponCatalog.computeStats(weaponDef, weaponRank)
    }

    val mastery = remember(def.id, level) {
        RangerMasteryCatalog.evaluate(def.id, level)
    }

    val computedStats = remember(def.id, owned, equippedSuit?.id) {
        AdditiveStatPipeline.computeRangerStats(
            rangerDef = def,
            owned = owned,
            synergy = null,
            suitFormId = equippedSuit?.id,
        )
    }

    val combosSummary = remember(def.id) {
        RangerComboQueryEngine.combosForRanger(def.id)
    }

    var selectedBladeIndex by remember(def.id) { mutableIntStateOf(0) }
    var showCombosModal by remember(def.id) { mutableStateOf(false) }
    var showWeaponSelectModal by remember(def.id) { mutableStateOf(false) }

    val blades = RangerDetailBlade.entries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("ranger_detail_screen"),
    ) {
        // 1. Preserved Hero Ranger Artwork Banner Card
        Card(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.8.dp, def.color),
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9.4f)
                    .heightIn(min = 186.dp, max = 220.dp),
            ) {
                Hd2dRangerHelmetArtwork(
                    rangerId = def.id,
                    rangerName = def.name,
                    fallbackDef = def,
                    locked = !unlocked,
                    animated = true,
                    compact = false,
                    suitFormId = equippedSuit?.id,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to ObsidianVoid.copy(alpha = 0.60f),
                                    0.38f to Color.Transparent,
                                    0.68f to ObsidianVoid.copy(alpha = 0.56f),
                                    1.0f to ObsidianVoid.copy(alpha = 0.95f),
                                ),
                            ),
                        ),
                )
                // Live Animated Option B Sprite (tap to play Selection Flourish)
                Hd2dRangerSpritePreview(
                    rangerId = def.id,
                    rangerName = def.name,
                    fallbackDef = def,
                    suitFormId = equippedSuit?.id,
                    animCategory = RangerAnimCategory.IDLE,
                    interactiveTapFlourish = true,
                    equippedAlternateWeaponId = equippedAlternateWeaponId.ifBlank { null },
                    modifier = Modifier
                        .size(116.dp)
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp, bottom = 12.dp)
                        .testTag("ranger_detail_live_sprite_${def.id}"),
                )

                // Top Navigation Row: Back + Combos Modal + Squad Action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onBack,
                        color = ObsidianVoid.copy(alpha = 0.84f),
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ranger_detail_back_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Roster",
                                tint = TextPrimary,
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = { showCombosModal = true },
                            color = ObsidianVoid.copy(alpha = 0.88f),
                            border = BorderStroke(
                                1.2.dp,
                                if (combosSummary.totalCount > 0) MorphinGold else BorderSteel,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("ranger_detail_combos_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Group,
                                    contentDescription = "Open Ranger Combos",
                                    tint = if (combosSummary.totalCount > 0) MorphinGold else TextSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (combosSummary.totalCount > 0) {
                                        "COMBOS (${combosSummary.totalCount})"
                                    } else {
                                        "COMBOS"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (combosSummary.totalCount > 0) MorphinGold else TextSecondary,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }

                        if (unlocked) {
                            Surface(
                                onClick = onToggleSquad,
                                color = ObsidianVoid.copy(alpha = 0.88f),
                                border = BorderStroke(1.2.dp, if (inSquad) SuccessGreen else DragonEmerald),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ranger_detail_squad_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    if (inSquad) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                        Text("IN SQUAD", style = MaterialTheme.typography.labelMedium, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                    } else {
                                        Text("ADD SQUAD", style = MaterialTheme.typography.labelMedium, color = DragonEmerald, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Identity & Badges Overlay (ID photo badge + title/name clear of right-side live sprite)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(start = 12.dp, end = 128.dp, top = 10.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RangerPortraitThumbnail(
                            rangerId = def.id,
                            rangerName = def.name,
                            accentColor = def.color,
                            size = 48.dp,
                            locked = !unlocked,
                            fallbackDef = def,
                            suitFormId = equippedSuit?.id,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "${def.title.uppercase()} • ${def.role.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = def.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        def.allSeasons.forEach { season ->
                            DossierBadge(season.badgeCode, season.accent)
                        }
                        ArchetypeBadgeRow(profile = def.archetypeProfile, compact = true)
                        DossierBadge(element.label.uppercase(), DragonEmerald)
                        DossierBadge("PWR $power", MorphinGold)
                        if (equippedSuit != null) {
                            DossierBadge(equippedSuit.name.uppercase(), equippedSuit.trimAccent)
                        }
                    }
                }
            }
        }

        // 2. Slim Unified 4-Blade Xbox 360 Navigation Directly Underneath Hero Banner
        EarthPrimeBladesContainer(
            items = blades,
            selectedIndex = selectedBladeIndex,
            onSelectIndex = { selectedBladeIndex = it },
            compactChrome = true,
            showSelectorPills = true,
            testTagPrefix = "ranger_detail",
            styleFor = { blade ->
                rangerDetailBladeStyle(
                    blade = blade,
                    def = def,
                    weaponRank = weaponRank,
                    level = level,
                    stars = stars,
                    prestige = prestige,
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 6.dp, vertical = 2.dp),
        ) { blade, _, contentModifier ->
            when (blade) {
                RangerDetailBlade.STATS -> {
                    Column(
                        modifier = contentModifier
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 2.dp)
                            .testTag("ranger_blade_stats_content"),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RangerProgressionAndStatsCard(
                            def = def,
                            owned = owned,
                            unlocked = unlocked,
                            isEventExclusive = isEventExclusive,
                            isAct3Reserved = isAct3Reserved,
                            level = level,
                            stars = stars,
                            prestige = prestige,
                            weaponRank = weaponRank,
                            shards = shards,
                            nextShardGoal = nextShardGoal,
                            starPrestige = starPrestige,
                            nextStarCost = nextStarCost,
                            computedStats = computedStats,
                            profile = data.profile,
                            onUnlockOrStarUp = onUnlockOrStarUp,
                            onTrainLevel = onTrainLevel,
                            onPrestige = onPrestige,
                        )

                        ArchetypeInspectionCard(
                            profile = def.archetypeProfile,
                            supportKind = def.moves.firstOrNull { it.isSupport }?.supportKind,
                        )

                        RangerLevelMasteryCard(
                            def = def,
                            level = level,
                            mastery = mastery,
                        )

                        modeChangeSpecs.forEachIndexed { index, spec ->
                            RangerModeChangeShowcaseCard(
                                spec = spec,
                                baseDef = def,
                                isUnlocked = RangerModeChangeCatalog.isSpecUnlocked(spec, data.profile),
                                cardTestTag = if (index == 0) {
                                    "ranger_mode_change_showcase_card"
                                } else {
                                    "ranger_mode_change_showcase_card_${spec.transformedSuitFormId}"
                                },
                            )
                        }
                    }
                }

                RangerDetailBlade.WEAPON -> {
                    Column(
                        modifier = contentModifier,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 2.dp)
                                .testTag("ranger_blade_weapon_content"),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SignatureWeaponArmoryCard(
                                def = def,
                                weapon = weaponDef,
                                weaponRank = weaponRank,
                                weaponStats = weaponStats,
                                equippedEnhancementIds = owned?.equippedWeaponEnhancements.orEmpty(),
                                unlocked = unlocked,
                                profile = data.profile,
                                suitFormId = equippedSuit?.id,
                                suitForms = suitForms,
                                unlockedSuitIds = data.profile.unlockedSuitIds,
                                onEquipSuit = onEquipSuit,
                                onUpgradeWeapon = onUpgradeWeapon,
                                onToggleWeaponEnhancement = onToggleWeaponEnhancement,
                                equippedAlternateWeaponId = equippedAlternateWeaponId,
                            )
                        }
                        RangerWeaponBottomSelectorBar(
                            rangerId = def.id,
                            activeWeaponName = weaponDef.name,
                            activeWeaponAccent = weaponDef.accentColor,
                            unlockedCount = 1 + unlockedAltWeapons.size,
                            isAlternateEquipped = equippedAlternateWeaponId.isNotBlank(),
                            enabled = unlocked,
                            onClick = { showWeaponSelectModal = true },
                        )
                    }
                }

                RangerDetailBlade.MOVES -> {
                    val scaleMult = 1f + (level - 1) * 0.052f
                    Column(
                        modifier = contentModifier
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 2.dp)
                            .testTag("ranger_blade_moves_content"),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RangerMoveUpgradeSection(
                            def = def,
                            owned = owned,
                            profile = data.profile,
                            scaleMult = scaleMult,
                            onUpgradeMove = onUpgradeMove,
                            weaponRank = weaponRank,
                            showQuickFilterBar = true,
                            showUltimateCard = true,
                            equippedAlternateWeaponId = equippedAlternateWeaponId.ifBlank { null },
                        )
                    }
                }

                RangerDetailBlade.PROFILE -> {
                    Column(
                        modifier = contentModifier
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 2.dp)
                            .testTag("ranger_blade_profile_content"),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RangerProfileBiographyAndShowcaseBlade(
                            def = def,
                            suitFormId = equippedSuit?.id,
                            equippedAlternateWeaponId = equippedAlternateWeaponId.ifBlank { null },
                        )
                    }
                }
            }
        }
    }

    if (showCombosModal) {
        RangerCombosDialog(
            def = def,
            summary = combosSummary,
            equippedSuits = data.profile.equippedSuits,
            onDismiss = { showCombosModal = false },
        )
    }

    if (showWeaponSelectModal) {
        RangerWeaponSelectionDialog(
            def = def,
            baseWeapon = SignatureWeaponCatalog.weaponFor(def.id),
            unlockedAltWeapons = unlockedAltWeapons,
            equippedAlternateWeaponId = equippedAlternateWeaponId,
            weaponRank = weaponRank,
            profile = data.profile,
            onSelectBaseWeapon = {
                onEquipWeapon("")
                showWeaponSelectModal = false
            },
            onSelectAlternateWeapon = { altWeaponId ->
                onEquipWeapon(altWeaponId)
                showWeaponSelectModal = false
            },
            onSelectPassive = { altWeaponId, passiveId ->
                onSelectWeaponPassive(altWeaponId, passiveId)
            },
            onDismiss = { showWeaponSelectModal = false },
        )
    }
}

private fun rangerDetailBladeStyle(
    blade: RangerDetailBlade,
    def: RangerDef,
    weaponRank: Int,
    level: Int,
    stars: Int,
    prestige: Int,
): EarthPrimeBladeStyle {
    return when (blade) {
        RangerDetailBlade.STATS -> EarthPrimeBladeStyle(
            tagSuffix = blade.tagSuffix,
            verticalTabLabel = blade.pillLabel,
            headerTitle = blade.headerTitle,
            headerBadge = if (prestige > 0) "LV.$level • ${stars}★ • P$prestige" else "LV.$level • ${stars}★",
            accentColor = MorphinGold,
            secondaryAccent = def.color,
            bodyTopColor = Color(0xFF141B2B),
            bodyMidColor = Color(0xFF0E1420),
            bodyBottomColor = ObsidianVoid,
        )
        RangerDetailBlade.WEAPON -> EarthPrimeBladeStyle(
            tagSuffix = blade.tagSuffix,
            verticalTabLabel = blade.pillLabel,
            headerTitle = blade.headerTitle,
            headerBadge = "WPN LV.$weaponRank/${SignatureWeaponCatalog.MAX_WEAPON_RANK}",
            accentColor = def.gemColor.accent,
            secondaryAccent = MorphinGold,
            bodyTopColor = Color(0xFF181929),
            bodyMidColor = Color(0xFF101320),
            bodyBottomColor = ObsidianVoid,
        )
        RangerDetailBlade.MOVES -> EarthPrimeBladeStyle(
            tagSuffix = blade.tagSuffix,
            verticalTabLabel = blade.pillLabel,
            headerTitle = blade.headerTitle,
            headerBadge = "3 CORE + ULT",
            accentColor = CyberCyan,
            secondaryAccent = def.color,
            bodyTopColor = Color(0xFF10202C),
            bodyMidColor = Color(0xFF0C1520),
            bodyBottomColor = ObsidianVoid,
        )
        RangerDetailBlade.PROFILE -> EarthPrimeBladeStyle(
            tagSuffix = blade.tagSuffix,
            verticalTabLabel = blade.pillLabel,
            headerTitle = blade.headerTitle,
            headerBadge = def.season.badgeCode,
            accentColor = ShadowViolet.copy(alpha = 0.95f).let { DragonEmerald },
            secondaryAccent = def.color,
            bodyTopColor = Color(0xFF13221F),
            bodyMidColor = Color(0xFF0D1719),
            bodyBottomColor = ObsidianVoid,
        )
    }
}

@Composable
private fun RangerProgressionAndStatsCard(
    def: RangerDef,
    owned: com.example.model.OwnedRanger?,
    unlocked: Boolean,
    isEventExclusive: Boolean,
    isAct3Reserved: Boolean,
    level: Int,
    stars: Int,
    prestige: Int,
    weaponRank: Int,
    shards: Int,
    nextShardGoal: Int,
    starPrestige: com.example.model.RangerStarPrestigeBonuses,
    nextStarCost: com.example.model.RangerStarTierCost?,
    computedStats: com.example.model.CombatStats,
    profile: PlayerProfile,
    onUnlockOrStarUp: () -> Unit,
    onTrainLevel: () -> Unit,
    onPrestige: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ranger_progression_card_${def.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "STATS & PROGRESSION",
                    style = MaterialTheme.typography.titleSmall,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )
                val prestigeLabel = if (prestige > 0) " • P$prestige" else ""
                Text(
                    text = "Lv.$level • ${stars}★$prestigeLabel • Wpn R$weaponRank",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (prestige > 0) starPrestige.starColor else DragonEmerald,
                    fontWeight = FontWeight.Bold,
                )
            }

            NineStatGridPanel(
                stats = computedStats,
                profile = def.archetypeProfile,
            )

            if (!unlocked && isEventExclusive) {
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Complete this Ranger's Character Event in the Events tab to unlock at Base Rank (Lv. 1 • 1★).",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan,
                        )
                    }
                }
            } else if (!unlocked && isAct3Reserved) {
                Surface(
                    color = CyberCyan.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, CyberCyan),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Reserved exclusively for Earth Prime Campaign Act III — not earnable from Loot Pods or Season Passes.",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan,
                        )
                    }
                }
            } else if (!unlocked && com.example.model.TerraVentureCatalog.exclusiveMasterSourceForRanger(def.id) != null) {
                val masterSource = com.example.model.TerraVentureCatalog.exclusiveMasterSourceForRanger(def.id)!!
                val currentMasterLevel = com.example.model.TerraVentureCatalog.effectiveMasterLevel(masterSource.master, profile)
                Surface(
                    color = MorphinGold.copy(alpha = 0.12f),
                    border = BorderStroke(1.2.dp, MorphinGold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ranger_master_exclusive_notice_${def.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(18.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${masterSource.master.masterName.uppercase()} MASTER-EXCLUSIVE REWARD (LV.${masterSource.reward.requiredLevel})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "Unlocks in Terra Venture (${masterSource.master.environmentName}) upon reaching Level ${masterSource.reward.requiredLevel} with ${masterSource.master.masterName} and claiming the reward (Current Level: $currentMasterLevel/${masterSource.reward.requiredLevel}).",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                            )
                        }
                    }
                }
            } else if (!unlocked) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    UniversalMaterialBannerFlow(
                        modifier = Modifier.testTag("ranger_unlock_material_banners_${def.id}"),
                    ) {
                        ResourceCostBadge(
                            kind = CanonicalResourceKind.RANGER_SHARD,
                            ownedAmount = shards.toLong(),
                            requiredAmount = nextShardGoal.toLong(),
                            labelOverride = "${def.name} Shards",
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (shards.toFloat() / nextShardGoal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        color = MorphinGold,
                        trackColor = ObsidianVoid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )
                    Button(
                        onClick = onUnlockOrStarUp,
                        enabled = shards >= def.unlockShards,
                        colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("detail_unlock_ranger_${def.id}"),
                    ) {
                        Text(
                            text = if (shards >= def.unlockShards) "MORPH & UNLOCK RANGER" else "NEED ${def.unlockShards - shards} MORE SHARDS",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            } else {
                // Pillar 1: Standard Leveling
                val isMaxLevel = level >= RangerMasteryCatalog.MAX_RANGER_LEVEL
                val nextLevelCoins = RangerMasteryCatalog.coinCostForNextLevel(level)
                val nextMilestone = RangerMasteryCatalog.levelMilestones.firstOrNull { it.levelRequired > level }
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "STANDARD LEVELING",
                                style = MaterialTheme.typography.labelMedium,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = if (nextMilestone != null) {
                                    "Lv.$level/${RangerMasteryCatalog.MAX_RANGER_LEVEL} • Next Milestone Lv.${nextMilestone.levelRequired}"
                                } else {
                                    "Lv.$level/${RangerMasteryCatalog.MAX_RANGER_LEVEL} • MAX"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isMaxLevel) SuccessGreen else TextSecondary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (level.toFloat() / RangerMasteryCatalog.MAX_RANGER_LEVEL.toFloat()).coerceIn(0f, 1f) },
                            color = if (isMaxLevel) SuccessGreen else MorphinGold,
                            trackColor = ObsidianVoid,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                        )
                        if (!isMaxLevel) {
                            UniversalMaterialBannerFlow(
                                modifier = Modifier.testTag("ranger_level_material_banners_${def.id}"),
                            ) {
                                ResourceCostBadge(
                                    kind = CanonicalResourceKind.POWER_COINS,
                                    ownedAmount = profile.powerCoins,
                                    requiredAmount = nextLevelCoins,
                                )
                            }
                        }
                        Button(
                            onClick = onTrainLevel,
                            enabled = !isMaxLevel && profile.powerCoins >= nextLevelCoins,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MorphinGold,
                                contentColor = ObsidianVoid,
                                disabledContainerColor = SteelElevated,
                                disabledContentColor = TextSecondary,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("detail_train_ranger_${def.id}"),
                        ) {
                            Text(
                                text = if (isMaxLevel) {
                                    "MAX LEVEL 100 REACHED"
                                } else {
                                    "TRAIN TO LV.${level + 1} • $nextLevelCoins COINS (+8% BASE STATS)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Pillars 2 & 3: Five-Star Advancement & Uncapped Prestige Ascension
                val starBonusPct = (starPrestige.starStatBonusPct * 100f).roundToInt()
                val prestigeBonusPct = (starPrestige.prestigeStatBonusPct * 100f).roundToInt()
                val totalBonusPct = (starPrestige.totalStatBonusPct * 100f).roundToInt()
                val nextStarProjectedPct = (((stars).coerceAtMost(RangerStarAndPrestigeCatalog.MAX_STARS - 1)) *
                    RangerStarAndPrestigeCatalog.STAR_STEP_STAT_PCT * 100f + prestigeBonusPct).roundToInt()
                val nextPrestigeCoins = RangerStarAndPrestigeCatalog.prestigeCostCoins(owned)
                val nextPrestigePct = ((prestige + 1) * RangerStarAndPrestigeCatalog.PRESTIGE_STAT_PCT_PER_LEVEL * 100f).roundToInt()
                val nextPrestigeSpd = (prestige + 1) * RangerStarAndPrestigeCatalog.PRESTIGE_SPD_PER_LEVEL

                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.2.dp, starPrestige.starColor.copy(alpha = 0.72f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ranger_star_prestige_panel_${def.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                (1..RangerStarAndPrestigeCatalog.MAX_STARS).forEach { idx ->
                                    val filled = idx <= stars
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = "Star $idx",
                                        tint = if (filled) starPrestige.starColor else BorderSteel.copy(alpha = 0.45f),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${stars}★",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = starPrestige.starColor,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            Surface(
                                color = if (prestige > 0) starPrestige.badgeColor.copy(alpha = 0.2f) else ObsidianVoid,
                                border = BorderStroke(1.dp, if (prestige > 0) starPrestige.badgeColor else BorderSteel),
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = if (prestige > 0) "PRESTIGE P$prestige" else "PRESTIGE 0 • BASE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (prestige > 0) starPrestige.badgeColor else TextSecondary,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }

                        Text(
                            text = "Active Star & Prestige Bonus: +$totalBonusPct% HP/ATK/DEF" +
                                (if (starPrestige.prestigeSpdBonus > 0) " • +${starPrestige.prestigeSpdBonus} SPD" else "") +
                                " (Stars +$starBonusPct% + Prestige +$prestigeBonusPct%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (nextStarCost != null) {
                                "Projected at ${nextStarCost.toStars}★: +$nextStarProjectedPct% HP/ATK/DEF" +
                                    (if (starPrestige.prestigeSpdBonus > 0) " • +${starPrestige.prestigeSpdBonus} SPD" else "")
                            } else {
                                "Projected at Prestige P${prestige + 1}: Permanent +$nextPrestigePct% HP/ATK/DEF & +$nextPrestigeSpd SPD (Stars reset to 1★, no Prestige cap)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = DragonEmerald,
                            fontWeight = FontWeight.SemiBold,
                        )

                        if (nextStarCost != null) {
                            UniversalMaterialBannerFlow(
                                modifier = Modifier.testTag("ranger_star_material_banners_${def.id}"),
                            ) {
                                ResourceCostBadge(
                                    kind = CanonicalResourceKind.RANGER_SHARD,
                                    ownedAmount = shards.toLong(),
                                    requiredAmount = nextStarCost.requiredShards,
                                    labelOverride = "${def.name} Shards",
                                )
                                ResourceCostBadge(
                                    kind = CanonicalResourceKind.POWER_COINS,
                                    ownedAmount = profile.powerCoins,
                                    requiredAmount = nextStarCost.requiredCoins,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (shards.toFloat() / nextStarCost.requiredShards.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                                color = starPrestige.starColor,
                                trackColor = ObsidianVoid,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                            )
                            val canStar = RangerStarAndPrestigeCatalog.canUpgradeStar(owned, profile.powerCoins)
                            Button(
                                onClick = onUnlockOrStarUp,
                                enabled = canStar,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = starPrestige.starColor,
                                    contentColor = ObsidianVoid,
                                    disabledContainerColor = SteelElevated,
                                    disabledContentColor = TextSecondary,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("detail_star_ranger_${def.id}"),
                            ) {
                                Text(
                                    text = "PROMOTE TO ${nextStarCost.toStars}★ • ${nextStarCost.requiredShards} SHARDS + ${nextStarCost.requiredCoins} COINS",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        } else {
                            Text(
                                text = "Excess ${def.name} Shards Held: $shards (retained for future Star Promotions after Prestige)",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                            UniversalMaterialBannerFlow(
                                modifier = Modifier.testTag("ranger_prestige_material_banners_${def.id}"),
                            ) {
                                ResourceCostBadge(
                                    kind = CanonicalResourceKind.POWER_COINS,
                                    ownedAmount = profile.powerCoins,
                                    requiredAmount = nextPrestigeCoins,
                                )
                            }
                            val canPrestige = RangerStarAndPrestigeCatalog.canPrestige(owned, profile.powerCoins)
                            Button(
                                onClick = onPrestige,
                                enabled = canPrestige,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DragonEmerald,
                                    contentColor = ObsidianVoid,
                                    disabledContainerColor = SteelElevated,
                                    disabledContentColor = TextSecondary,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("detail_prestige_ranger_${def.id}"),
                            ) {
                                Text(
                                    text = "PRESTIGE TO P${prestige + 1} • $nextPrestigeCoins COINS",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RangerLevelMasteryCard(
    def: RangerDef,
    level: Int,
    mastery: RangerMasteryBonuses,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.4.dp, MorphinGold.copy(alpha = 0.78f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ranger_level_mastery_card_${def.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CHARACTER LEVEL MASTERY",
                        style = MaterialTheme.typography.titleSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Passive milestones every 10 levels • Unique Abilities at Lv.50 & Lv.100",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, if (level >= 100) SuccessGreen else MorphinGold),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "LV.$level/${RangerMasteryCatalog.MAX_RANGER_LEVEL}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (level >= 100) SuccessGreen else MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (level.toFloat() / RangerMasteryCatalog.MAX_RANGER_LEVEL.toFloat()).coerceIn(0f, 1f) },
                color = MorphinGold,
                trackColor = ObsidianVoid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                RangerMasteryCatalog.levelMilestones.forEach { ms ->
                    val reached = level >= ms.levelRequired
                    val isUniqueNode = ms.levelRequired == 50 || ms.levelRequired == 100
                    Surface(
                        color = if (reached) {
                            if (isUniqueNode) MorphinGold.copy(alpha = 0.24f) else SuccessGreen.copy(alpha = 0.18f)
                        } else {
                            CommandDeck
                        },
                        border = BorderStroke(
                            width = if (isUniqueNode) 1.3.dp else 1.dp,
                            color = when {
                                reached && isUniqueNode -> MorphinGold
                                reached -> SuccessGreen
                                isUniqueNode -> CyberCyan.copy(alpha = 0.55f)
                                else -> BorderSteel
                            },
                        ),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = if (isUniqueNode) "Lv.${ms.levelRequired}★" else "Lv.${ms.levelRequired}",
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                reached && isUniqueNode -> MorphinGold
                                reached -> SuccessGreen
                                else -> TextSecondary
                            },
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            if (mastery.unlockedMilestones.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (mastery.totalHpBonusPct > 0f) DossierBadge("+${(mastery.totalHpBonusPct * 100f).roundToInt()}% HP", DragonEmerald)
                    if (mastery.totalAtkBonusPct > 0f) DossierBadge("+${(mastery.totalAtkBonusPct * 100f).roundToInt()}% ATK", RangerCrimson)
                    if (mastery.totalDefBonusPct > 0f) DossierBadge("+${(mastery.totalDefBonusPct * 100f).roundToInt()}% DEF", MorphinGold)
                    if (mastery.totalSpdBonus > 0) DossierBadge("+${mastery.totalSpdBonus} SPD", CyberCyan)
                    if (mastery.totalCritBonusPct > 0) DossierBadge("+${mastery.totalCritBonusPct}% CRIT", MorphinGold)
                    if (mastery.totalStartEpBonus > 0) DossierBadge("+${mastery.totalStartEpBonus} START EP", DragonEmerald)
                }
            } else {
                Text(
                    text = "Next Milestone at Lv.10: ${RangerMasteryCatalog.levelMilestones.first().title} (${RangerMasteryCatalog.levelMilestones.first().summary})",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            UniqueAbilityTierRow(
                ability = mastery.level50Ability,
                unlocked = mastery.isLevel50Unlocked,
            )
            UniqueAbilityTierRow(
                ability = mastery.level100Ability,
                unlocked = mastery.isLevel100Unlocked,
            )
        }
    }
}

@Composable
private fun UniqueAbilityTierRow(
    ability: RangerUniqueAbilityDef,
    unlocked: Boolean,
) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(
            width = if (unlocked) 1.4.dp else 1.dp,
            color = if (unlocked) ability.accentColor else BorderSteel,
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("unique_ability_${ability.id}"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = if (unlocked) ability.accentColor else TextSecondary,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = ability.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (unlocked) TextPrimary else TextSecondary,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    color = if (unlocked) SuccessGreen.copy(alpha = 0.2f) else ObsidianVoid,
                    border = BorderStroke(1.dp, if (unlocked) SuccessGreen else BorderSteel),
                    shape = RoundedCornerShape(5.dp),
                ) {
                    Text(
                        text = if (unlocked) "ACTIVE • LV.${ability.unlockLevel}" else "LOCKED • LV.${ability.unlockLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (unlocked) SuccessGreen else TextSecondary,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            Text(
                text = ability.tagline.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = if (unlocked) ability.accentColor else TextSecondary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = ability.description,
                style = MaterialTheme.typography.bodySmall,
                color = if (unlocked) TextPrimary.copy(alpha = 0.9f) else TextSecondary,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SignatureWeaponArmoryCard(
    def: RangerDef,
    weapon: SignatureWeaponDef,
    weaponRank: Int,
    weaponStats: WeaponComputedStats,
    equippedEnhancementIds: List<String>,
    unlocked: Boolean,
    profile: PlayerProfile,
    suitFormId: String? = null,
    suitForms: List<SuitFormDef> = emptyList(),
    unlockedSuitIds: List<String> = emptyList(),
    onEquipSuit: (String?) -> Unit = {},
    onUpgradeWeapon: () -> Unit,
    onToggleWeaponEnhancement: (String) -> Unit,
    equippedAlternateWeaponId: String = "",
) {
    val nextCost: WeaponUpgradeCost? = SignatureWeaponCatalog.costForNextRank(weaponRank)
    val ownedGems = nextCost?.let { MoveProgressionCatalog.gemCount(profile, def.gemColor, it.gemTier) } ?: 0L
    val canForge = unlocked &&
        nextCost != null &&
        profile.powerCoins >= nextCost.powerCoins &&
        ownedGems >= nextCost.gemAmount

    val weaponAbility = remember(def.id, equippedAlternateWeaponId) {
        WeaponOverhaulCatalog.weaponAbilityFor(def.id, equippedAlternateWeaponId.ifBlank { null })
    }
    val weaponAbilityUnlocked = WeaponOverhaulCatalog.isWeaponAbilityUnlocked(weaponRank)
    val enhancements = remember(def.id) { WeaponOverhaulCatalog.enhancementsFor(def.id) }
    val activeEnhancementIds = remember(def.id, weaponRank, equippedEnhancementIds) {
        WeaponOverhaulCatalog.equippedEnhancementsFor(def.id, weaponRank, equippedEnhancementIds)
            .map { it.id }
            .toSet()
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.4.dp, weapon.accentColor.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("signature_weapon_card_${def.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Hd2dSignatureWeaponSprite(
                        rangerId = def.id,
                        size = 58.dp,
                        showArcadeFrame = true,
                        accentOverride = weapon.accentColor,
                        suitFormId = suitFormId,
                        alternateWeaponId = equippedAlternateWeaponId.ifBlank { null },
                        modifier = Modifier.testTag("signature_weapon_sprite_${def.id}"),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        val eyebrow = if (equippedAlternateWeaponId.isNotBlank()) {
                            "EQUIPPED ALTERNATE WEAPON • MAX LV.${SignatureWeaponCatalog.MAX_WEAPON_RANK}"
                        } else {
                            "SIGNATURE WEAPON • MAX LV.${SignatureWeaponCatalog.MAX_WEAPON_RANK}"
                        }
                        Text(
                            text = eyebrow,
                            style = MaterialTheme.typography.labelSmall,
                            color = weapon.accentColor,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "${weapon.name} • ${weapon.archetype}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, MorphinGold),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "LV.$weaponRank/${SignatureWeaponCatalog.MAX_WEAPON_RANK}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            LinearProgressIndicator(
                progress = { weaponRank.toFloat() / SignatureWeaponCatalog.MAX_WEAPON_RANK.toFloat() },
                color = weapon.accentColor,
                trackColor = ObsidianVoid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
            )

            // Passive Lore + Weapon Statistics
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${weapon.passiveTitle.uppercase()} — ${weapon.passiveDescription}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DossierBadge("+${weaponStats.atkBonus} ATK", RangerCrimson)
                        DossierBadge("+${weaponStats.hpBonus} HP", DragonEmerald)
                        DossierBadge("+${weaponStats.defBonus} DEF", MorphinGold)
                        DossierBadge("+${weaponStats.spdBonus} SPD", CyberCyan)
                        DossierBadge("+${weaponStats.critBonusPercent}% CRIT", MorphinGold)
                        DossierBadge("+${weaponStats.startEpBonus} EP", DragonEmerald)
                    }
                }
            }

            // Independent Signature Weapon Ability (Unlocked Lv.5, Scales Lv.20 / Lv.40)
            val scaledPowerPct = (weaponAbility.multiplier * weaponAbility.potencyScale(weaponRank) * 100f).roundToInt()
            Surface(
                color = CommandDeck,
                border = BorderStroke(
                    width = if (weaponAbilityUnlocked) 1.2.dp else 1.dp,
                    color = if (weaponAbilityUnlocked) MorphinGold else BorderSteel,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("weapon_ability_panel_${def.id}"),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "WEAPON ABILITY • ${weaponAbility.name}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (weaponAbilityUnlocked) MorphinGold else TextSecondary,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f),
                        )
                        DossierBadge(
                            label = if (weaponAbilityUnlocked) weaponAbility.tierLabel(weaponRank) else "UNLOCK LV.5",
                            color = if (weaponAbilityUnlocked) SuccessGreen else TextSecondary,
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        DossierBadge("$scaledPowerPct% ATK (${weaponAbility.hitCount} HIT)", RangerCrimson)
                        DossierBadge("CD ${weaponAbility.cooldownTurns}T", CyberCyan)
                        DossierBadge("${weaponAbility.epCost} EP", MorphinGold)
                        DossierBadge(weaponAbility.range.label.uppercase(), DragonEmerald)
                        weaponAbility.statusEffect?.let { eff ->
                            DossierBadge("${eff.label.uppercase()} (${weaponAbility.statusDuration}T)", ShadowViolet)
                        }
                        if (weaponAbility.teamHealPercent > 0f) {
                            DossierBadge("HEAL ${(weaponAbility.teamHealPercent * 100f).roundToInt()}%", SuccessGreen)
                        }
                        if (weaponAbility.teamBarrierPercent > 0f) {
                            DossierBadge("SHIELD ${(weaponAbility.teamBarrierPercent * 100f).roundToInt()}%", CyberCyan)
                        }
                    }
                    Text(
                        text = weaponAbility.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (weaponAbilityUnlocked) TextPrimary.copy(alpha = 0.9f) else TextSecondary,
                    )
                    Text(
                        text = "Scales at Weapon Lv.5 (Tier I), Lv.20 (Tier II), Lv.40 (Tier III) • +${weaponAbility.bonusUltEnergy} Ult Energy",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                    )
                }
            }

            // Selectable Core Move Enhancements (Lv.10 / 20 / 30 / 40 • Max 2 Equipped, Never Auto-Applied)
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("weapon_enhancements_panel_${def.id}"),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "CORE MOVE ENHANCEMENTS",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        DossierBadge(
                            label = "EQUIPPED ${activeEnhancementIds.size}/${WeaponOverhaulCatalog.MAX_EQUIPPED_ENHANCEMENTS}",
                            color = MorphinGold,
                        )
                    }
                    Text(
                        text = "Distinct from Core Move ranks & Weapon Ability. Tap an unlocked enhancement to equip/unequip (max 2 active).",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                    enhancements.forEach { enh ->
                        val isEnhUnlocked = unlocked && weaponRank >= enh.unlockWeaponLevel
                        val isEquipped = enh.id in activeEnhancementIds
                        val targetMoveName = def.moves.getOrNull(enh.targetMoveSlot)?.name ?: "Move ${enh.targetMoveSlot + 1}"
                        Surface(
                            onClick = { if (isEnhUnlocked) onToggleWeaponEnhancement(enh.id) },
                            enabled = isEnhUnlocked,
                            color = when {
                                isEquipped -> DragonEmerald.copy(alpha = 0.18f)
                                isEnhUnlocked -> SteelElevated
                                else -> ObsidianVoid.copy(alpha = 0.65f)
                            },
                            border = BorderStroke(
                                width = if (isEquipped) 1.4.dp else 1.dp,
                                color = when {
                                    isEquipped -> DragonEmerald
                                    isEnhUnlocked -> CyberCyan.copy(alpha = 0.6f)
                                    else -> BorderSteel
                                },
                            ),
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("weapon_enhancement_toggle_${enh.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${enh.title} ($targetMoveName)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isEnhUnlocked) TextPrimary else TextSecondary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = when {
                                            isEquipped -> "EQUIPPED"
                                            isEnhUnlocked -> "TAP TO EQUIP"
                                            else -> "LV.${enh.unlockWeaponLevel}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when {
                                            isEquipped -> SuccessGreen
                                            isEnhUnlocked -> CyberCyan
                                            else -> TextSecondary
                                        },
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(start = 8.dp),
                                    )
                                }
                                Text(
                                    text = enh.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isEnhUnlocked) TextSecondary else TextSecondary.copy(alpha = 0.7f),
                                )
                            }
                        }
                    }
                }
            }

            if (nextCost == null) {
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, SuccessGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "MAX SIGNATURE FORGE REACHED (LV.${SignatureWeaponCatalog.MAX_WEAPON_RANK} • ULTIMATE UNLOCKED)",
                        style = MaterialTheme.typography.labelMedium,
                        color = SuccessGreen,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            } else {
                UniversalMaterialBannerFlow(
                    modifier = Modifier.testTag("weapon_upgrade_material_banners_${def.id}"),
                ) {
                    ResourceCostBadge(
                        kind = CanonicalResourceKind.COLOR_CRYSTAL,
                        gemColor = def.gemColor,
                        ownedAmount = ownedGems,
                        requiredAmount = nextCost.gemAmount,
                        labelOverride = "${def.gemColor.label} ${nextCost.gemTier.label}",
                    )
                    ResourceCostBadge(
                        kind = CanonicalResourceKind.POWER_COINS,
                        ownedAmount = profile.powerCoins,
                        requiredAmount = nextCost.powerCoins,
                    )
                }

                Button(
                    onClick = onUpgradeWeapon,
                    enabled = canForge,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = def.gemColor.accent,
                        contentColor = ObsidianVoid,
                        disabledContainerColor = SteelElevated,
                        disabledContentColor = TextSecondary,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("detail_upgrade_weapon_${def.id}"),
                ) {
                    Text(
                        text = if (!unlocked) {
                            "UNLOCK RANGER TO FORGE WEAPON"
                        } else {
                            "FORGE ${weapon.name.uppercase()} TO LV.${nextCost.targetRank}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun DossierBadge(label: String, color: Color) {
    Surface(
        color = ObsidianVoid.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.75f)),
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun RangerModeChangeShowcaseCard(
    spec: RangerModeChangeSpec,
    baseDef: RangerDef,
    isUnlocked: Boolean = true,
    cardTestTag: String = "ranger_mode_change_showcase_card",
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag(cardTestTag),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, spec.primaryAuraColor.copy(alpha = if (isUnlocked) 0.85f else 0.45f)),
        colors = CardDefaults.cardColors(containerColor = CommandDeck),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (isUnlocked) Icons.Default.AutoAwesome else Icons.Default.Lock,
                        contentDescription = if (isUnlocked) "Mode Change" else "Locked Mode Change",
                        tint = if (isUnlocked) spec.primaryAuraColor else MorphinGold,
                        modifier = Modifier.size(20.dp),
                    )
                    Column {
                        Text(
                            text = if (isUnlocked) {
                                "MODE CHANGES • IN-BATTLE TRANSFORMATION"
                            } else {
                                "MODE CHANGES • LOCKED ${spec.shortBadgeLabel}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isUnlocked) spec.primaryAuraColor else MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                        )
                        Text(
                            text = spec.modeName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Black,
                        )
                    }
                }
                Surface(
                    color = (if (isUnlocked) spec.primaryAuraColor else MorphinGold).copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, (if (isUnlocked) spec.primaryAuraColor else MorphinGold).copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = if (isUnlocked) spec.shortBadgeLabel else "LOCKED",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUnlocked) spec.primaryAuraColor else MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            val unlockHint = spec.unlockSourceHint
            if (!isUnlocked && !unlockHint.isNullOrBlank()) {
                Surface(
                    color = MorphinGold.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Unlock via $unlockHint",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SteelElevated.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(1.5.dp, spec.primaryAuraColor),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(64.dp),
                ) {
                    Hd2dRangerSpritePreview(
                        rangerId = baseDef.id,
                        rangerName = spec.modeName,
                        fallbackDef = baseDef,
                        suitFormId = spec.transformedSuitFormId,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spec.transformationTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MorphinGold,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "\"${spec.transformationCallout}!\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = spec.transformationChoreographyDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Surface(
                color = ObsidianVoid.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "9-STAT COMBAT SHIFT",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = spec.statSummaryLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = SuccessGreen,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Instant Surge: +${(spec.instantBarrierPctMaxHp * 100).toInt()}% Max HP Barrier & +${spec.instantEpRestore} EP on activation (Free Action, preserves turn).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            Text(
                text = "ENHANCED SIGNATURE MOVES",
                style = MaterialTheme.typography.labelSmall,
                color = MorphinGold,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8f.sp,
            )
            spec.alternateMoves.forEach { move ->
                Surface(
                    color = SteelElevated,
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = move.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (move.isGridPower) {
                                    Surface(
                                        color = CyberCyan.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(4.dp),
                                    ) {
                                        Text(
                                            text = "GRID POWER",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberCyan,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = move.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "${move.epCost} EP",
                            style = MaterialTheme.typography.labelMedium,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RangerWeaponBottomSelectorBar(
    rangerId: String,
    activeWeaponName: String,
    activeWeaponAccent: Color,
    unlockedCount: Int,
    isAlternateEquipped: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = CommandDeck,
        border = BorderStroke(1.4.dp, if (enabled) activeWeaponAccent.copy(alpha = 0.85f) else BorderSteel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("ranger_weapon_selector_button_$rangerId"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isAlternateEquipped) "ACTIVE ALTERNATE WEAPON" else "ACTIVE SIGNATURE WEAPON",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (enabled) activeWeaponAccent else TextSecondary,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = activeWeaponName,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (enabled) TextPrimary else TextSecondary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                color = if (enabled) MorphinGold else SteelElevated,
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = if (enabled) "SELECT WEAPON ($unlockedCount)" else "LOCKED",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (enabled) ObsidianVoid else TextSecondary,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RangerWeaponSelectionDialog(
    def: RangerDef,
    baseWeapon: SignatureWeaponDef,
    unlockedAltWeapons: List<MachineAlternateWeaponDef>,
    equippedAlternateWeaponId: String,
    weaponRank: Int,
    profile: PlayerProfile,
    onSelectBaseWeapon: () -> Unit,
    onSelectAlternateWeapon: (String) -> Unit,
    onSelectPassive: (weaponId: String, passiveId: String) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = SteelSurface,
            border = BorderStroke(1.8.dp, MorphinGold),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .testTag("ranger_weapon_selector_dialog_${def.id}"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SELECT WEAPON",
                            style = MaterialTheme.typography.titleMedium,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "${def.name} • Unlocked Armory (${1 + unlockedAltWeapons.size} Available)",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, BorderSteel),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ranger_weapon_selector_close_${def.id}"),
                    ) {
                        Text("CLOSE", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // 1. Always-Unlocked Base Signature Weapon
                    val isBaseEquipped = equippedAlternateWeaponId.isBlank()
                    val baseStats = remember(baseWeapon.id, weaponRank) {
                        SignatureWeaponCatalog.computeStats(baseWeapon, weaponRank)
                    }
                    Surface(
                        color = if (isBaseEquipped) DragonEmerald.copy(alpha = 0.14f) else CommandDeck,
                        border = BorderStroke(1.4.dp, if (isBaseEquipped) SuccessGreen else baseWeapon.accentColor.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("weapon_select_option_base_${def.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Hd2dSignatureWeaponSprite(
                                    rangerId = def.id,
                                    size = 50.dp,
                                    showArcadeFrame = true,
                                    accentOverride = baseWeapon.accentColor,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = baseWeapon.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = "Base Signature Weapon • ${baseWeapon.archetype}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = baseWeapon.accentColor,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Button(
                                    onClick = onSelectBaseWeapon,
                                    enabled = !isBaseEquipped,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MorphinGold,
                                        contentColor = ObsidianVoid,
                                        disabledContainerColor = SuccessGreen.copy(alpha = 0.25f),
                                        disabledContentColor = SuccessGreen,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("weapon_equip_btn_base_${def.id}"),
                                ) {
                                    Text(
                                        text = if (isBaseEquipped) "EQUIPPED" else "EQUIP",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                DossierBadge("+${baseStats.atkBonus} ATK", RangerCrimson)
                                DossierBadge("+${baseStats.hpBonus} HP", DragonEmerald)
                                DossierBadge("+${baseStats.defBonus} DEF", MorphinGold)
                                DossierBadge("+${baseStats.spdBonus} SPD", CyberCyan)
                            }
                        }
                    }

                    // 2. Unlocked, Eligible Alternate Weapons
                    unlockedAltWeapons.forEach { alt ->
                        val isEquipped = equippedAlternateWeaponId == alt.id
                        val isChallenge = GridDungeonChallengeCatalog.challengeWeaponById(alt.id) != null
                        val isSpecOps = SpecialOpsWeaponCatalog.byId(alt.id) != null
                        val isMastered = MasteredWeaponCatalog.weaponById(alt.id) != null
                        val isInnate = InnateLoadoutWeaponCatalog.weaponById(alt.id) != null
                        val categoryLabel = when {
                            isInnate -> "Innate Loadout Weapon"
                            isChallenge -> "Challenge Mode Exclusive"
                            isSpecOps -> "Special Ops Exclusive"
                            isMastered -> "Mastered Milestone Weapon"
                            else -> "Grid Dungeon Armament"
                        }
                        val activePassiveId = WeaponEquipmentResolver.resolveSelectedPassiveId(alt.id, null, profile)
                        val altSigStats = remember(alt.id, weaponRank, activePassiveId) {
                            SignatureWeaponCatalog.computeStats(alt.toSignatureWeaponDef(activePassiveId), weaponRank)
                        }

                        Surface(
                            color = if (isEquipped) DragonEmerald.copy(alpha = 0.14f) else CommandDeck,
                            border = BorderStroke(
                                1.4.dp,
                                when {
                                    isEquipped -> SuccessGreen
                                    isSpecOps -> alt.accentColor.copy(alpha = 0.80f)
                                    else -> alt.primaryColor.copy(alpha = 0.75f)
                                },
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("weapon_select_option_${alt.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Hd2dSignatureWeaponSprite(
                                        rangerId = def.id,
                                        size = 50.dp,
                                        showArcadeFrame = true,
                                        accentOverride = alt.accentColor,
                                        alternateWeaponId = alt.id,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = alt.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                        Text(
                                            text = "$categoryLabel • ${alt.subtitle}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = alt.accentColor,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Button(
                                        onClick = { onSelectAlternateWeapon(alt.id) },
                                        enabled = !isEquipped,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CyberCyan,
                                            contentColor = ObsidianVoid,
                                            disabledContainerColor = SuccessGreen.copy(alpha = 0.25f),
                                            disabledContentColor = SuccessGreen,
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("weapon_equip_btn_${alt.id}"),
                                    ) {
                                        Text(
                                            text = if (isEquipped) "EQUIPPED" else "EQUIP",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    DossierBadge("+${altSigStats.atkBonus} ATK", RangerCrimson)
                                    DossierBadge("+${altSigStats.hpBonus} HP", DragonEmerald)
                                    DossierBadge("+${altSigStats.defBonus} DEF", MorphinGold)
                                    DossierBadge("+${altSigStats.spdBonus} SPD", CyberCyan)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    listOf(alt.passiveOption1, alt.passiveOption2).forEach { passive ->
                                        val pSelected = activePassiveId == passive.id
                                        Surface(
                                            onClick = { onSelectPassive(alt.id, passive.id) },
                                            color = if (pSelected) MorphinGold.copy(alpha = 0.16f) else ObsidianVoid,
                                            border = BorderStroke(1.dp, if (pSelected) MorphinGold else BorderSteel),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("weapon_passive_btn_${alt.id}_${passive.id}"),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Text(
                                                    text = if (pSelected) "★ ${passive.name}" else passive.name,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (pSelected) MorphinGold else TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = passive.baseDescription,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontSize = 10.sp,
                                                    color = TextSecondary,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (unlockedAltWeapons.isEmpty()) {
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, BorderSteel),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Additional alternate weapons unlocked via Grid Dungeons, Challenge Mode, Special Ops, or Morphin Masters will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
