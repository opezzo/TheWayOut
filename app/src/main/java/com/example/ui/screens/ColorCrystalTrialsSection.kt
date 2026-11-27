package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArchetypeCatalog
import com.example.model.ColorCrystalTrialCatalog
import com.example.model.ColorCrystalTrialDef
import com.example.model.GemColor
import com.example.model.GemTier
import com.example.model.MissionDef
import com.example.model.MoveProgressionCatalog
import com.example.model.PlayerProfile
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.EnemyArchetypePreviewRow
import com.example.ui.components.UniversalMaterialBannerFlow
import com.example.ui.state.ColorCrystalTrialsUiTempState
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicChrome
import com.example.ui.theme.MetallicGunmetal
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Earmarked Color-Aligned Crystal Trial missions hosted inside the Events tab.
 * Covers all 6 Color Alignments × 4 Crystal Purity Tiers (Small, Medium, Large, Super Charged).
 */
@Composable
fun ColorCrystalTrialsSection(
    profile: PlayerProfile,
    onLaunchMission: (MissionDef) -> Unit,
    colorCrystalsSession: ColorCrystalTrialsUiTempState? = null,
    onUpdateColorCrystalsSession: ((ColorCrystalTrialsUiTempState) -> ColorCrystalTrialsUiTempState) -> Unit = {},
) {
    var localColor by remember { mutableStateOf(GemColor.RED) }
    val selectedColor = colorCrystalsSession?.selectedColor ?: localColor
    val setSelectedColor: (GemColor) -> Unit = { c ->
        localColor = c
        onUpdateColorCrystalsSession { it.copy(selectedColor = c) }
    }
    val trialsForSelectedColor = remember(selectedColor) {
        ColorCrystalTrialCatalog.trialsForColor(selectedColor)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("color_crystal_trials_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.weight(1f),
            ) {
                CanonicalResourceIcon(
                    kind = CanonicalResourceKind.COLOR_CRYSTAL,
                    gemColor = selectedColor,
                    size = 18.dp,
                )
                Text(
                    text = "COLOR CRYSTAL TRIALS",
                    fontFamily = PixelifySansFamily,
                    fontSize = 15.sp,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, selectedColor.accent.copy(alpha = 0.75f)),
                shape = ArcadePixelShapeSmall,
            ) {
                Text(
                    text = "${ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL}/DAY • UTC RESET",
                    style = MaterialTheme.typography.labelSmall,
                    color = selectedColor.accent,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        Text(
            text = "Earmarked 6v6 tactical trials awarding color-aligned Small, Medium, Large & Super Charged Crystals, Power Coins, Morphin Crystals, Upgrade Cores & Pass XP. Limit ${ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL} runs per trial daily.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )

        // 6 Color Alignment Selector Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(GemColor.entries, key = { it.key }) { color ->
                val isSelected = color == selectedColor
                Surface(
                    onClick = { setSelectedColor(color) },
                    color = if (isSelected) color.accent.copy(alpha = 0.22f) else SteelSurface,
                    border = BorderStroke(
                        width = if (isSelected) 1.8.dp else 1.dp,
                        color = if (isSelected) color.accent else BorderSteel,
                    ),
                    shape = ArcadePixelShapeSmall,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("crystal_color_tab_${color.key}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CanonicalResourceIcon(
                            kind = CanonicalResourceKind.COLOR_CRYSTAL,
                            gemColor = color,
                            size = 15.dp,
                            contentDescription = color.label,
                        )
                        Text(
                            text = color.label.uppercase(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 11.sp,
                            color = if (isSelected) color.accent else TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        // Owned Inventory Strip for Selected Color
        Card(
            colors = CardDefaults.cardColors(containerColor = CommandDeck),
            border = BorderStroke(1.dp, selectedColor.accent.copy(alpha = 0.65f)),
            shape = ArcadePixelShapeSmall,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("color_crystal_vault_strip"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                GemTier.entries.forEach { tier ->
                    val ownedCount = MoveProgressionCatalog.gemCount(profile, selectedColor, tier)
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            CanonicalResourceIcon(
                                kind = CanonicalResourceKind.COLOR_CRYSTAL,
                                gemColor = selectedColor,
                                size = 12.dp,
                            )
                            Text(
                                text = "${selectedColor.label.take(3).uppercase()} ${tier.shortLabel}",
                                fontSize = 9.5.sp,
                                color = selectedColor.accent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                        Text(
                            text = ownedCount.toString(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 14.sp,
                            color = if (ownedCount > 0L) TextPrimary else TextSecondary,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        // 4 Earmarked Tier Mission Cards (Small, Medium, Large, Super Charged)
        trialsForSelectedColor.forEach { trial ->
            val runsRemaining = ColorCrystalTrialCatalog.runsRemainingToday(profile, trial.missionDef.id)
            CrystalTrialMissionCard(
                trial = trial,
                profile = profile,
                runsRemaining = runsRemaining,
                onDeploy = { onLaunchMission(trial.missionDef) },
            )
        }
    }
}

@Composable
private fun CrystalTrialMissionCard(
    trial: ColorCrystalTrialDef,
    profile: PlayerProfile,
    runsRemaining: Int,
    onDeploy: () -> Unit,
) {
    val maxRuns = ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL
    val canDeploy = runsRemaining > 0
    val accent = trial.color.accent
    val m = trial.missionDef
    val bonusLowerTier = when (trial.tier) {
        GemTier.SMALL -> null
        GemTier.MEDIUM -> GemTier.SMALL
        GemTier.LARGE -> GemTier.MEDIUM
        GemTier.SUPER_CHARGED -> GemTier.LARGE
    }
    val foeArchetypes = remember(m.id) {
        m.enemies.map { foe -> ArchetypeCatalog.profileForEnemy(foe.id, foe.name, foe.tier) }
    }
    val hasPhaseBoss = remember(m.id) {
        m.enemies.any { foe -> ArchetypeCatalog.isSpecialPhaseBoss(foe.id, foe.name) }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.5.dp, accent.copy(alpha = if (canDeploy) 0.85f else 0.35f)),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("crystal_trial_card_${trial.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(1.3.dp, accent),
                    shape = ArcadePixelShapeSmall,
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CanonicalResourceIcon(
                                kind = CanonicalResourceKind.COLOR_CRYSTAL,
                                gemColor = trial.color,
                                size = 18.dp,
                                contentDescription = "${trial.color.label} ${trial.tier.label}",
                            )
                            Text(
                                text = trial.tier.shortLabel,
                                fontSize = 9.sp,
                                color = accent,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ArcadePixelBadge(
                            text = "${trial.color.label.uppercase()} ${trial.tier.shortLabel}",
                            accent = accent,
                            fontSize = 8.5.sp,
                        )
                        ArcadePixelBadge(
                            text = "LV.${m.recommendedLevel} • PWR ${m.recommendedPower}",
                            accent = CyberCyan,
                            fontSize = 8.5.sp,
                        )
                    }
                    Text(
                        text = trial.title,
                        fontFamily = PixelifySansFamily,
                        fontSize = 14.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = trial.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, if (canDeploy) MorphinGold else RangerCrimson),
                    shape = ArcadePixelShapeSmall,
                ) {
                    Text(
                        text = "$runsRemaining/$maxRuns LEFT",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (canDeploy) MorphinGold else RangerCrimson,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }
            }

            EnemyArchetypePreviewRow(
                profiles = foeArchetypes,
                hasSpecialPhaseBoss = hasPhaseBoss,
            )

            // Guaranteed Canonical Rewards
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, BorderSteel.copy(alpha = 0.7f)),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "GUARANTEED TRIAL REWARDS",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                    )
                    UniversalMaterialBannerFlow(
                        modifier = Modifier.testTag("crystal_trial_rewards_${trial.id}"),
                    ) {
                        val primaryOwned = MoveProgressionCatalog.gemCount(profile, trial.color, trial.tier)
                        CrystalTrialRewardChip(
                            kind = CanonicalResourceKind.COLOR_CRYSTAL,
                            gemColor = trial.color,
                            label = "+${trial.primaryGemAmount} ${trial.color.label} ${trial.tier.shortLabel}",
                            vaultBalance = primaryOwned,
                            accent = accent,
                        )
                        if (bonusLowerTier != null && trial.bonusLowerTierAmount > 0) {
                            val lowerOwned = MoveProgressionCatalog.gemCount(profile, trial.color, bonusLowerTier)
                            CrystalTrialRewardChip(
                                kind = CanonicalResourceKind.COLOR_CRYSTAL,
                                gemColor = trial.color,
                                label = "+${trial.bonusLowerTierAmount} ${trial.color.label} ${bonusLowerTier.shortLabel}",
                                vaultBalance = lowerOwned,
                                accent = accent,
                            )
                        }
                        if (m.rewardCoins > 0) {
                            CrystalTrialRewardChip(
                                kind = CanonicalResourceKind.POWER_COINS,
                                label = "+${m.rewardCoins} Coins",
                                vaultBalance = profile.powerCoins,
                            )
                        }
                        if (m.rewardCrystals > 0) {
                            CrystalTrialRewardChip(
                                kind = CanonicalResourceKind.MORPHIN_CRYSTALS,
                                label = "+${m.rewardCrystals} Crystals",
                                vaultBalance = profile.morphinCrystals,
                            )
                        }
                        if (m.rewardCores > 0) {
                            CrystalTrialRewardChip(
                                kind = CanonicalResourceKind.UPGRADE_CORES,
                                label = "+${m.rewardCores} Cores",
                                vaultBalance = profile.upgradeCores,
                            )
                        }
                        if (m.rewardPassXp > 0) {
                            CrystalTrialRewardChip(
                                kind = CanonicalResourceKind.PASS_XP,
                                label = "+${m.rewardPassXp} Pass XP",
                                vaultBalance = null,
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onDeploy,
                enabled = canDeploy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = ObsidianVoid,
                    disabledContainerColor = MetallicGunmetal,
                    disabledContentColor = MetallicChrome,
                ),
                shape = ArcadePixelShapeSmall,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("deploy_crystal_trial_${trial.id}"),
            ) {
                if (canDeploy) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "DEPLOY ${trial.color.label.uppercase()} ${trial.tier.shortLabel} TRIAL ($runsRemaining/$maxRuns)",
                        fontFamily = PixelifySansFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Text(
                        text = "DAILY LIMIT REACHED (0/$maxRuns)",
                        fontFamily = PixelifySansFamily,
                        fontSize = 12.sp,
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
private fun CrystalTrialRewardChip(
    kind: CanonicalResourceKind,
    label: String,
    vaultBalance: Long?,
    gemColor: GemColor? = null,
    accent: Color = kind.accentColor,
) {
    Surface(
        color = ObsidianVoid,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
        shape = ArcadePixelShapeSmall,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CanonicalResourceIcon(
                kind = kind,
                gemColor = gemColor,
                size = 15.dp,
                contentDescription = kind.displayName,
            )
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                    maxLines = 1,
                )
                if (vaultBalance != null) {
                    Text(
                        text = "Vault: $vaultBalance",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

