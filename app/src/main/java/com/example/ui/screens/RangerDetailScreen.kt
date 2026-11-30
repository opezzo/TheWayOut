package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.combat.RetroAbilityIconBadge
import com.example.model.Ability
import com.example.model.AbilityEffectType
import com.example.model.AdditiveStatPipeline
import com.example.model.AttackCategory
import com.example.model.BattlePassCatalog
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.model.MoveProgressionCatalog
import com.example.model.PlayerProfile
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
import com.example.model.SuitFormDef
import com.example.model.WeaponComputedStats
import com.example.model.WeaponOverhaulCatalog
import com.example.model.WeaponUpgradeCost
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.components.ArchetypeInspectionCard
import com.example.ui.components.CanonicalResourceKind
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
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData
import kotlin.math.roundToInt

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

    val owned = data.rangers.find { it.rangerId == def.id }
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
    val abilities = remember(def.id) { GameCatalog.abilitiesForRanger(def) }
    val pairCombo = remember(def.id) {
        GameCatalog.comboAttacks.firstOrNull { it.rangerAId == def.id || it.rangerBId == def.id }
    }
    val partnerDef = remember(firestoreRanger.comboPartnerId) {
        firestoreRanger.comboPartnerId?.let { GameCatalog.getRanger(it) }
    }

    val suitForms = remember(def.id) { BattlePassCatalog.equippableSuitsForRanger(def.id) }
    val modeChangeSpec = remember(def.id) { RangerModeChangeCatalog.specFor(def.id) }
    val equippedSuit = BattlePassCatalog.equippedSuitForRanger(data.profile, def.id)

    val weaponDef = remember(def.id) { SignatureWeaponCatalog.weaponFor(def.id) }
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("ranger_detail_screen"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Full-Bleed Hero Ranger Artwork Banner Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.8.dp, def.color),
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 11f),
                ) {
                    // HD-2D Helmet Diorama Backdrop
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
                                        0.0f to ObsidianVoid.copy(alpha = 0.58f),
                                        0.38f to Color.Transparent,
                                        0.70f to ObsidianVoid.copy(alpha = 0.52f),
                                        1.0f to ObsidianVoid.copy(alpha = 0.94f),
                                    ),
                                ),
                            ),
                    )
                    // Live Animated Option B Arcade Chibi Battle Sprite (tap to play Selection Flourish!)
                    Hd2dRangerSpritePreview(
                        rangerId = def.id,
                        rangerName = def.name,
                        fallbackDef = def,
                        suitFormId = equippedSuit?.id,
                        animCategory = RangerAnimCategory.IDLE,
                        interactiveTapFlourish = true,
                        modifier = Modifier
                            .size(122.dp)
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp, bottom = 14.dp)
                            .testTag("ranger_detail_live_sprite_${def.id}"),
                    )

                    // Top Navigation Row: Back + Squad Action
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = onBack,
                            color = ObsidianVoid.copy(alpha = 0.82f),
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

                        if (unlocked) {
                            Surface(
                                onClick = onToggleSquad,
                                color = ObsidianVoid.copy(alpha = 0.86f),
                                border = BorderStroke(1.2.dp, if (inSquad) SuccessGreen else DragonEmerald),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ranger_detail_squad_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    if (inSquad) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                        Text("IN SQUAD", style = MaterialTheme.typography.labelMedium, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                    } else {
                                        Text("ADD TO SQUAD", style = MaterialTheme.typography.labelMedium, color = DragonEmerald, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Identity & Badges Overlay
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomStart)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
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
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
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
        }

        // 2. Streamlined Ranger Progression: Leveling, 5-Star Shard Advancement & Prestige
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ranger_progression_card_${def.id}"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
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
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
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
                                            ownedAmount = data.profile.powerCoins,
                                            requiredAmount = nextLevelCoins,
                                        )
                                    }
                                }
                                Button(
                                    onClick = onTrainLevel,
                                    enabled = !isMaxLevel && data.profile.powerCoins >= nextLevelCoins,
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

                        // Pillars 2 & 3: Five-Star Advancement (Ranger Shards) & Uncapped Prestige Ascension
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
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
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
                                            text = if (prestige > 0) {
                                                "PRESTIGE P$prestige"
                                            } else {
                                                "PRESTIGE 0 • BASE"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (prestige > 0) starPrestige.badgeColor else TextSecondary,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }

                                // Current & Projected Numerical Stat Bonuses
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

                                // Ranger-specific shard bar & advancement action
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
                                            ownedAmount = data.profile.powerCoins,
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
                                    val canStar = RangerStarAndPrestigeCatalog.canUpgradeStar(owned, data.profile.powerCoins)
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
                                            ownedAmount = data.profile.powerCoins,
                                            requiredAmount = nextPrestigeCoins,
                                        )
                                    }
                                    val canPrestige = RangerStarAndPrestigeCatalog.canPrestige(owned, data.profile.powerCoins)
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

        // 2.25. Universal Combat Archetype & 3-Layer Support Breakdown
        item {
            ArchetypeInspectionCard(
                profile = def.archetypeProfile,
                supportKind = def.moves.firstOrNull { it.isSupport }?.supportKind,
            )
        }

        // 2.5. Ranger Level 100 Mastery Milestones & Unique Abilities (Lv.50 & Lv.100)
        item {
            RangerLevelMasteryCard(
                def = def,
                level = level,
                mastery = mastery,
            )
        }

        // 3. Pair Combo Partner Synergy Strip (only when Ranger has a signature partner)
        if (pairCombo != null && partnerDef != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RangerPortraitThumbnail(
                            rangerId = partnerDef.id,
                            rangerName = partnerDef.name,
                            accentColor = partnerDef.color,
                            size = 52.dp,
                            suitFormId = data.profile.equippedSuits[partnerDef.id],
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "PAIR COMBO WITH ${partnerDef.name.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = pairCombo.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = pairCombo.effectSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = DragonEmerald,
                            )
                        }
                    }
                }
            }
        }

        // 4. Alternate Suit Forms Armory (if Ranger has alternate suits)
        if (suitForms.isNotEmpty()) {
            item {
                AlternateSuitArmoryCard(
                    rangerDef = def,
                    suitForms = suitForms,
                    unlockedSuitIds = data.profile.unlockedSuitIds,
                    equippedSuitId = equippedSuit?.id,
                    onEquipSuit = onEquipSuit,
                )
            }
        }

        // 4.1 In-Battle Mode Change Showcase Card (Super Samurai Mode / Super Dino Mode)
        if (modeChangeSpec != null) {
            item {
                RangerModeChangeShowcaseCard(
                    spec = modeChangeSpec,
                    baseDef = def,
                )
            }
        }

        // 4.5. Signature Weapon Forging Card (Max Lv.50, Weapon Ability, Selectable Enhancements, Lv.50 Ultimate)
        item {
            SignatureWeaponArmoryCard(
                def = def,
                weapon = weaponDef,
                weaponRank = weaponRank,
                weaponStats = weaponStats,
                equippedEnhancementIds = owned?.equippedWeaponEnhancements.orEmpty(),
                unlocked = unlocked,
                profile = data.profile,
                suitFormId = equippedSuit?.id,
                onUpgradeWeapon = onUpgradeWeapon,
                onToggleWeaponEnhancement = onToggleWeaponEnhancement,
            )
        }

        // 5. 3-Core-Move Tactical Kit (2 Core Moves + Unique Grid Power) & Color Crystal Ranks
        item {
            val scaleMult = 1f + (level - 1) * 0.052f
            RangerMoveUpgradeSection(
                def = def,
                owned = owned,
                profile = data.profile,
                scaleMult = scaleMult,
                onUpgradeMove = onUpgradeMove,
            )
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
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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

            // 10-Level Milestone Strip (Lv.10 .. Lv.100)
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

            // Cumulative Milestone Bonus Summary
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

            // Two Unique Ranger Identity Abilities (Level 50 & Level 100)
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
    onUpgradeWeapon: () -> Unit,
    onToggleWeaponEnhancement: (String) -> Unit,
) {
    val nextCost: WeaponUpgradeCost? = SignatureWeaponCatalog.costForNextRank(weaponRank)
    val ownedGems = nextCost?.let { MoveProgressionCatalog.gemCount(profile, def.gemColor, it.gemTier) } ?: 0L
    val canForge = unlocked &&
        nextCost != null &&
        profile.powerCoins >= nextCost.powerCoins &&
        ownedGems >= nextCost.gemAmount

    val weaponAbility = remember(def.id) { WeaponOverhaulCatalog.weaponAbilityFor(def.id) }
    val weaponAbilityUnlocked = WeaponOverhaulCatalog.isWeaponAbilityUnlocked(weaponRank)
    val enhancements = remember(def.id) { WeaponOverhaulCatalog.enhancementsFor(def.id) }
    val activeEnhancementIds = remember(def.id, weaponRank, equippedEnhancementIds) {
        WeaponOverhaulCatalog.equippedEnhancementsFor(def.id, weaponRank, equippedEnhancementIds)
            .map { it.id }
            .toSet()
    }
    val ultimate = remember(def.id) { WeaponOverhaulCatalog.ultimateFor(def.id) }
    val ultimateUnlocked = WeaponOverhaulCatalog.isUltimateUnlocked(weaponRank)

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.4.dp, weapon.accentColor.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("signature_weapon_card_${def.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Hd2dSignatureWeaponSprite(
                        rangerId = def.id,
                        size = 48.dp,
                        showArcadeFrame = true,
                        accentOverride = weapon.accentColor,
                        suitFormId = suitFormId,
                        modifier = Modifier.testTag("signature_weapon_sprite_${def.id}"),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SIGNATURE WEAPON • MAX LV.${SignatureWeaponCatalog.MAX_WEAPON_RANK}",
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

            // Passive Lore + Bonus Stats Flow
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
                    verticalArrangement = Arrangement.spacedBy(4.dp),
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
                    Text(
                        text = weaponAbility.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (weaponAbilityUnlocked) TextPrimary.copy(alpha = 0.9f) else TextSecondary,
                    )
                    Text(
                        text = "Cooldown: ${weaponAbility.cooldownTurns}T • Scales at Weapon Lv.5 (Tier I), Lv.20 (Tier II), Lv.40 (Tier III)",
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
                        text = "Tap an unlocked enhancement to equip or unequip it (max 2 active; never auto-applied).",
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

            // Level 50 Ranger Ultimate Attack Showcase
            Surface(
                color = CommandDeck,
                border = BorderStroke(
                    width = if (ultimateUnlocked) 1.5.dp else 1.dp,
                    color = if (ultimateUnlocked) ultimate.role.accent else BorderSteel,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("weapon_ultimate_panel_${def.id}"),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = if (ultimateUnlocked) ultimate.role.accent else TextSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "LV.50 ULTIMATE • ${ultimate.name}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (ultimateUnlocked) ultimate.role.accent else TextSecondary,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        DossierBadge(
                            label = if (ultimateUnlocked) "UNLOCKED" else "LV.$weaponRank/50",
                            color = if (ultimateUnlocked) SuccessGreen else MorphinGold,
                        )
                    }
                    DossierBadge(ultimate.role.label.uppercase(), ultimate.role.accent)
                    Text(
                        text = ultimate.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (ultimateUnlocked) TextPrimary else TextSecondary,
                    )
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
private fun StatMetricBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = color,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AbilityDetailCard(
    ability: Ability,
    isCombo: Boolean,
    scaleMult: Float,
) {
    val category = ability.categoryEnum()
    val effect = ability.effectTypeEnum()
    val accent = when {
        isCombo -> MorphinGold
        category == AttackCategory.PHYSICAL -> DragonEmerald
        category == AttackCategory.MELEE -> MorphinGold
        else -> RangerCrimson
    }
    val scaledDamage = (ability.damageValue * scaleMult).roundToInt()

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ability_card_${ability.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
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
                    RetroAbilityIconBadge(
                        abilityName = ability.name,
                        accentOverride = accent,
                        badgeSize = 38.dp,
                        iconSize = 22.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ability.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = buildString {
                                append(if (isCombo) "PAIR COMBO" else category.name)
                                append(" • ")
                                append(if (ability.epCost > 0) "${ability.epCost} EP" else "+${ability.epGain} EP")
                                if (ability.isAoe) append(" • AoE")
                                if (effect != AbilityEffectType.DAMAGE) append(" • ${effect.label}")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = SteelElevated,
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = "$scaledDamage DMG",
                        style = MaterialTheme.typography.labelMedium,
                        color = MorphinGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            if (ability.description.isNotBlank()) {
                Text(
                    text = ability.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun AlternateSuitArmoryCard(
    rangerDef: RangerDef,
    suitForms: List<SuitFormDef>,
    unlockedSuitIds: List<String>,
    equippedSuitId: String?,
    onEquipSuit: (String?) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("alternate_suit_armory_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("ALTERNATE SUIT FORMS", style = MaterialTheme.typography.titleSmall, color = MorphinGold, fontWeight = FontWeight.ExtraBold)
                if (equippedSuitId != null) {
                    OutlinedButton(
                        onClick = { onEquipSuit(null) },
                        border = BorderStroke(1.dp, BorderSteel),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("equip_classic_suit_button"),
                    ) {
                        Text("CLASSIC SUIT", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }

            suitForms.forEach { suit ->
                val isUnlocked = suit.id in unlockedSuitIds
                val isEquipped = equippedSuitId == suit.id
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(
                        width = if (isEquipped) 1.5.dp else 1.dp,
                        color = when {
                            isEquipped -> SuccessGreen
                            isUnlocked -> suit.trimAccent.copy(alpha = 0.75f)
                            else -> BorderSteel
                        },
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Surface(
                            color = ObsidianVoid,
                            border = BorderStroke(1.dp, suit.trimAccent.copy(alpha = if (isUnlocked) 0.8f else 0.35f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(56.dp),
                        ) {
                            Hd2dRangerSpritePreview(
                                rangerId = rangerDef.id,
                                rangerName = suit.name,
                                fallbackDef = rangerDef,
                                suitFormId = suit.id,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = suit.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isUnlocked) TextPrimary else TextSecondary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = suit.statSummary(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (isUnlocked) suit.subtitle else suit.unlockSourceLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUnlocked) DragonEmerald else TextSecondary,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (isUnlocked) {
                            OutlinedButton(
                                onClick = { onEquipSuit(suit.id) },
                                enabled = !isEquipped,
                                border = BorderStroke(1.dp, if (isEquipped) SuccessGreen else MorphinGold),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("equip_suit_${suit.id}"),
                            ) {
                                Text(
                                    text = if (isEquipped) "ACTIVE" else "EQUIP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isEquipped) SuccessGreen else MorphinGold,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        } else {
                            Surface(
                                color = SteelElevated,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = "SEASON PASS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RangerModeChangeShowcaseCard(
    spec: RangerModeChangeSpec,
    baseDef: RangerDef,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ranger_mode_change_showcase_card"),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, spec.primaryAuraColor.copy(alpha = 0.85f)),
        colors = CardDefaults.cardColors(containerColor = CommandDeck),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Mode Change",
                        tint = spec.primaryAuraColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Column {
                        Text(
                            text = "IN-BATTLE MODE CHANGE",
                            style = MaterialTheme.typography.labelSmall,
                            color = spec.primaryAuraColor,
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
                    color = spec.primaryAuraColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, spec.primaryAuraColor.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = spec.shortBadgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = spec.primaryAuraColor,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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
                    modifier = Modifier.size(68.dp),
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
