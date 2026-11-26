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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ColorCrystalTrialCatalog
import com.example.model.ColorCrystalTrialDef
import com.example.model.GemColor
import com.example.model.GemTier
import com.example.model.MissionDef
import com.example.model.MoveProgressionCatalog
import com.example.model.PlayerProfile
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.state.ColorCrystalTrialsUiTempState
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelElevated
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
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CanonicalResourceIcon(
                    kind = CanonicalResourceKind.COLOR_CRYSTAL,
                    gemColor = selectedColor,
                    size = 18.dp,
                )
                Text(
                    text = "COLOR CRYSTAL TRIALS",
                    style = MaterialTheme.typography.titleMedium,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, selectedColor.accent.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(8.dp),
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
            text = "Earmarked 6v6 missions awarding color-aligned Small, Medium, Large, and Super Charged crystals to rank up Ranger moves & Signature Weapons. Limit ${ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL} runs per trial daily.",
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
                    shape = RoundedCornerShape(10.dp),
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
                        )
                        Text(
                            text = color.label.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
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
            border = BorderStroke(1.dp, selectedColor.accent.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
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
                                style = MaterialTheme.typography.labelSmall,
                                color = selectedColor.accent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                        Text(
                            text = ownedCount.toString(),
                            style = MaterialTheme.typography.titleSmall,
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
                runsRemaining = runsRemaining,
                onDeploy = { onLaunchMission(trial.missionDef) },
            )
        }
    }
}

@Composable
private fun CrystalTrialMissionCard(
    trial: ColorCrystalTrialDef,
    runsRemaining: Int,
    onDeploy: () -> Unit,
) {
    val maxRuns = ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL
    val canDeploy = runsRemaining > 0
    val accent = trial.color.accent
    val bonusLowerTier = when (trial.tier) {
        GemTier.SMALL -> null
        GemTier.MEDIUM -> GemTier.SMALL
        GemTier.LARGE -> GemTier.MEDIUM
        GemTier.SUPER_CHARGED -> GemTier.LARGE
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("crystal_trial_card_${trial.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                color = accent.copy(alpha = 0.18f),
                border = BorderStroke(1.2.dp, accent),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CanonicalResourceIcon(
                            kind = CanonicalResourceKind.COLOR_CRYSTAL,
                            gemColor = trial.color,
                            size = 18.dp,
                        )
                        Text(
                            text = trial.tier.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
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
                Text(
                    text = trial.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = trial.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildString {
                        append("+${trial.primaryGemAmount} ${trial.color.label} ${trial.tier.shortLabel}")
                        if (bonusLowerTier != null && trial.bonusLowerTierAmount > 0) {
                            append(" • +${trial.bonusLowerTierAmount} ${bonusLowerTier.shortLabel}")
                        }
                        append(" • +${trial.missionDef.rewardCoins}c")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = DragonEmerald,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Daily Runs Left: $runsRemaining/$maxRuns",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (canDeploy) MorphinGold else RangerCrimson,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Button(
                onClick = onDeploy,
                enabled = canDeploy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = ObsidianVoid,
                    disabledContainerColor = SteelElevated,
                    disabledContentColor = TextSecondary,
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("deploy_crystal_trial_${trial.id}"),
            ) {
                if (canDeploy) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("DEPLOY", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                } else {
                    Text("LIMIT 0/$maxRuns", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
