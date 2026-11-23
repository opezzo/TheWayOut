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
import androidx.compose.material.icons.filled.GpsFixed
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
import com.example.model.MatchupResolution
import com.example.model.MatchupVerdict
import com.example.model.SupportKind
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SteelSurface

fun CombatArchetype.iconVector(): ImageVector = when (this) {
    CombatArchetype.VANGUARD -> Icons.Filled.Shield
    CombatArchetype.CONDUIT -> Icons.Filled.Bolt
    CombatArchetype.MARKSMAN -> Icons.Filled.GpsFixed
    CombatArchetype.INFILTRATOR -> Icons.Filled.Visibility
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
    val borderColor = if (isPriority) archetype.color else archetype.color.copy(alpha = 0.55f)
    val bgColor = if (isPriority) {
        archetype.color.copy(alpha = 0.22f)
    } else {
        ObsidianVoid.copy(alpha = 0.78f)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(if (isPriority) 1.dp else 0.75.dp, borderColor),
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
                text = if (compact) {
                    if (isPriority) archetype.shortCode else "2:${archetype.shortCode}"
                } else {
                    if (isPriority) "${archetype.displayName} (Priority)" else "${archetype.displayName} (2nd)"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 9.sp else 11.sp,
                    fontWeight = if (isPriority) FontWeight.ExtraBold else FontWeight.SemiBold,
                ),
                color = if (isPriority) Color.White else Color.White.copy(alpha = 0.82f),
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
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.8f)),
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
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, priority.color.copy(alpha = 0.55f)),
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

            // Priority vs Secondary rule explanation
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
                            text = "▲ STRONG VS ${beats.displayName.uppercase()}",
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
                        val weakTargets = buildList<String> {
                            add(beatenBy.displayName)
                            if (secondary != null && secondary.weakAgainst != beatenBy) {
                                add(secondary.weakAgainst.displayName)
                            }
                        }.joinToString(" & ")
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

            if (secondary != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Dual-Archetype Order: ${priority.displayName} (Priority) grants full bonuses & penalties; ${secondary.displayName} (Secondary) applies weakness penalties only.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.72f),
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
