package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArchetypeMatchupEngine
import com.example.model.ArchetypeModifierConfig
import com.example.model.ArchetypeProfile
import com.example.model.CombatArchetype
import com.example.model.CombatStatType
import com.example.model.CombatStats
import com.example.model.MatchupResolution
import com.example.model.MatchupVerdict
import com.example.model.SupportKind
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextSecondary

fun CombatArchetype.iconVector(): ImageVector = when (this) {
    CombatArchetype.VANGUARD -> Icons.Filled.Shield
    CombatArchetype.CONDUIT -> Icons.Filled.Bolt
    CombatArchetype.MARKSMAN -> Icons.Filled.GpsFixed
    CombatArchetype.INFILTRATOR -> Icons.Filled.Visibility
    CombatArchetype.SENTINEL -> Icons.Filled.Security
    CombatArchetype.ENGINEER -> Icons.Filled.Build
}

/**
 * Compact, non-crowding Archetype badge showing Priority (and optional ordered Secondary)
 * for Ranger Cards, Squad Slots, and Combat HUD readouts.
 */
@Composable
fun ArchetypeBadgeRow(
    profile: ArchetypeProfile,
    compact: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.testTag("archetype_badge_${profile.compactLabel}"),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ArchetypePill(
            archetype = profile.primary,
            isPriority = true,
            compact = compact,
        )
        profile.secondary?.let { sec ->
            ArchetypePill(
                archetype = sec,
                isPriority = false,
                compact = compact,
            )
        }
    }
}

@Composable
fun ArchetypePill(
    archetype: CombatArchetype,
    isPriority: Boolean = true,
    compact: Boolean = true,
) {
    // Both archetypes of a Dual-Archetype Ranger display with equal visual prominence
    val borderColor = archetype.color
    val bgColor = archetype.color.copy(alpha = 0.22f)
    Surface(
        color = bgColor,
        shape = ArcadePixelShapeSmall,
        border = BorderStroke(1.5.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 5.dp else 8.dp,
                vertical = if (compact) 2.dp else 3.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = archetype.iconVector(),
                contentDescription = "${archetype.displayName} archetype",
                tint = archetype.color,
                modifier = Modifier.size(if (compact) 11.dp else 13.dp),
            )
            Text(
                text = if (compact) archetype.shortCode else archetype.displayName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 9.sp else 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                color = Color.White,
                maxLines = 1,
            )
        }
    }
}

/**
 * Live combat matchup pill showing Advantage (▲), Disadvantage (▼), or Contested (◆).
 */
@Composable
fun ArchetypeMatchupChip(
    matchup: MatchupResolution,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (matchup.verdict == MatchupVerdict.NEUTRAL) return
    val (bg, accent, label) = when (matchup.verdict) {
        MatchupVerdict.ADVANTAGE -> Triple(
            DragonEmerald.copy(alpha = 0.20f),
            DragonEmerald,
            if (compact) "▲ ADV" else "▲ ADVANTAGE (+${(matchup.damageDealtMultiplier * 100f - 100f).toInt()}% DMG)",
        )
        MatchupVerdict.DISADVANTAGE -> Triple(
            DangerRed.copy(alpha = 0.22f),
            DangerRed,
            if (compact) "▼ DIS" else "▼ DISADVANTAGE (${(matchup.damageDealtMultiplier * 100f - 100f).toInt()}% DMG)",
        )
        MatchupVerdict.MIXED -> Triple(
            MorphinGold.copy(alpha = 0.20f),
            MorphinGold,
            if (compact) "◆ MIX" else "◆ CONTESTED (P-ADV / S-DIS)",
        )
        MatchupVerdict.NEUTRAL -> Triple(Color.Transparent, Color.White, "")
    }
    Surface(
        modifier = modifier.testTag("archetype_matchup_chip"),
        color = bg,
        shape = ArcadePixelShapeSmall,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.85f)),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = if (compact) 5.dp else 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (compact) 9.sp else 10.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = accent,
            maxLines = 1,
        )
    }
}

/**
 * Detailed Archetype & 3-Layer Support breakdown card shown in Ranger Character Inspection.
 */
@Composable
fun ArchetypeInspectionCard(
    profile: ArchetypeProfile,
    supportKind: SupportKind?,
    modifier: Modifier = Modifier,
) {
    val priority = profile.primary
    val beats = priority.strongAgainst
    val beatenBy = priority.weakAgainst
    val secondary = profile.secondary
    val cfg = ArchetypeMatchupEngine.defaultConfig
    val supportBonus = supportKind?.let {
        ArchetypeMatchupEngine.evaluateSupportArchetypeLayer(profile, it)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("archetype_inspection_card"),
        color = SteelSurface,
        shape = ArcadePixelShapeSmall,
        border = BorderStroke(1.5.dp, priority.color.copy(alpha = 0.72f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "COMBAT ARCHETYPE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                )
                ArchetypeBadgeRow(profile = profile, compact = false)
            }

            Spacer(Modifier.height(8.dp))

            // Matchup Advantages & Drawbacks breakdown
            val strongTargets = profile.advantagesAgainst.joinToString(" & ") { it.displayName }
            val weakTargets = profile.weaknessesAgainst.joinToString(" & ") { it.displayName }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    color = DragonEmerald.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, DragonEmerald.copy(alpha = 0.45f)),
                ) {
                    Column(modifier = Modifier.padding(9.dp)) {
                        Text(
                            text = "▲ STRONG VS ${strongTargets.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = DragonEmerald,
                        )
                        Text(
                            text = "+${(cfg.advantageDamageDealtDelta * 100).toInt()}% DMG • +${cfg.advantageAccuracyDeltaPct}% ACC • +${cfg.advantageCritChanceDeltaPct}% CRIT • ${((cfg.advantageDamageReceivedDelta) * 100).toInt()}% Taken",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    color = DangerRed.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.45f)),
                ) {
                    Column(modifier = Modifier.padding(9.dp)) {
                        Text(
                            text = "▼ WEAK VS ${weakTargets.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = DangerRed,
                        )
                        Text(
                            text = "${(cfg.disadvantageDamageDealtDelta * 100).toInt()}% DMG • ${cfg.disadvantageAccuracyDeltaPct}% ACC • +${(cfg.disadvantageDamageReceivedDelta * 100).toInt()}% Taken",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }
            }

            // Individualized Additive Stat Alignments (+10%/-8% single, +9%/-7% dual)
            Spacer(Modifier.height(8.dp))
            val posPctLabel = if (profile.isDual) 9 else 10
            val negPctLabel = if (profile.isDual) 7 else 8
            val posLabels = profile.effectivePositiveAlignments.joinToString(" & ") { "+$posPctLabel% ${it.displayName}" }
            val negLabels = profile.effectiveNegativeAlignments.joinToString(" & ") { "-$negPctLabel% ${it.displayName}" }
            Surface(
                color = ObsidianVoid.copy(alpha = 0.72f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BorderSteel),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("archetype_stat_alignments"),
            ) {
                Column(
                    modifier = Modifier.padding(9.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = if (secondary != null) {
                            "DUAL-ARCHETYPE ALIGNMENTS (${priority.displayName.uppercase()} / ${secondary.displayName.uppercase()})"
                        } else {
                            "ARCHETYPE STAT ALIGNMENTS (${priority.displayName.uppercase()})"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                    )
                    Text(
                        text = "▲ $posLabels",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = DragonEmerald,
                    )
                    Text(
                        text = "▼ $negLabels",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = DangerRed,
                    )
                }
            }

            if (secondary != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Dual Archetype: Gains matchup bonuses from both ${priority.displayName} & ${secondary.displayName}; matchup drawbacks apply exclusively from ${secondary.displayName}.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.78f),
                )
            }

            if (supportBonus != null) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = CyberCyan.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(priority.color),
                        )
                        Text(
                            text = "${supportBonus.badgeTitle} (Layer 2): ${supportBonus.description}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.SemiBold,
                            color = CyberCyan,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact enemy archetype preview strip for Mission Briefings & Event Stage Cards,
 * highlighting Special Phase Bosses when present.
 */
@Composable
fun EnemyArchetypePreviewRow(
    profiles: List<ArchetypeProfile>,
    hasSpecialPhaseBoss: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (profiles.isEmpty()) return
    val distinctProfiles = profiles.distinctBy { it.compactLabel }.take(3)
    Row(
        modifier = modifier.testTag("enemy_archetype_preview_row"),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "FOES:",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = Color.White.copy(alpha = 0.65f),
        )
        distinctProfiles.forEach { prof ->
            ArchetypeBadgeRow(profile = prof, compact = true)
        }
        if (hasSpecialPhaseBoss) {
            Surface(
                color = MorphinGold.copy(alpha = 0.18f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.8f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = "Special Phase Boss",
                        tint = MorphinGold,
                        modifier = Modifier.size(10.dp),
                    )
                    Text(
                        text = "PHASE BOSS",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.ExtraBold),
                        color = MorphinGold,
                    )
                }
            }
        }
    }
}

/**
 * Compact 3x3 Nine-Stat Combat Telemetry Grid displaying all 9 independent stats with
 * optional archetype alignment indicators (▲ positive / ▼ negative) for 1:1 parity with combat.
 */
@Composable
fun NineStatGridPanel(
    stats: CombatStats,
    profile: ArchetypeProfile? = null,
    modifier: Modifier = Modifier,
) {
    val positives = profile?.effectivePositiveAlignments?.toSet().orEmpty()
    val negatives = profile?.effectiveNegativeAlignments?.toSet().orEmpty()
    val rows = listOf(
        listOf(
            Triple(CombatStatType.HP, stats.hp.toString(), DragonEmerald),
            Triple(CombatStatType.SPEED, stats.speed.toString(), CyberCyan),
            Triple(CombatStatType.ACCURACY, stats.accuracy.toString(), MorphinGold),
        ),
        listOf(
            Triple(CombatStatType.ATTACK, stats.attack.toString(), RangerCrimson),
            Triple(CombatStatType.DEFENSE, stats.defense.toString(), MorphinGold),
            Triple(CombatStatType.RANGED_ATTACK, stats.rangedAttack.toString(), CyberCyan),
        ),
        listOf(
            Triple(CombatStatType.RANGED_DEFENSE, stats.rangedDefense.toString(), DragonEmerald),
            Triple(CombatStatType.SPECIAL_ATTACK, stats.specialAttack.toString(), ShadowViolet),
            Triple(CombatStatType.SPECIAL_DEFENSE, stats.specialDefense.toString(), Color(0xFF90CAF9)),
        ),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nine_stat_grid_panel"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rowItems.forEach { (statType, value, accent) ->
                    val isPos = statType in positives
                    val isNeg = statType in negatives
                    val alignTag = when {
                        isPos && !isNeg -> "▲"
                        isNeg && !isPos -> "▼"
                        else -> ""
                    }
                    val borderAccent = when {
                        isPos && !isNeg -> DragonEmerald.copy(alpha = 0.75f)
                        isNeg && !isPos -> DangerRed.copy(alpha = 0.70f)
                        else -> BorderSteel
                    }
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.5.dp, borderAccent),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = if (alignTag.isNotEmpty()) "${statType.shortLabel} $alignTag" else statType.shortLabel,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    isPos && !isNeg -> DragonEmerald
                                    isNeg && !isPos -> DangerRed
                                    else -> TextSecondary
                                },
                                maxLines = 1,
                            )
                            Text(
                                text = value,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
