package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.combat.RetroAbilityIconBadge
import com.example.model.GemTier
import com.example.model.MoveProgressionCatalog
import com.example.model.MoveStyle
import com.example.model.OwnedRanger
import com.example.model.PlayerProfile
import com.example.model.RangerDef
import com.example.model.RangerMoveDef
import com.example.model.StatusEffectType
import com.example.model.SupportKind
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.ResourceCostBadge
import com.example.ui.components.UniversalMaterialBannerFlow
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
import kotlin.math.roundToInt

/**
 * Displays a Ranger's 5-Move tactical kit (Melee/Ranged attacks + Support Buff/Debuff move),
 * color-aligned crystal inventory (Small/Medium/Large/Super Charged), shard star-rank move unlocks,
 * rank-unlocked Support team-alignment affixes (Ranks 5/10/15/20), and Move Rank-Up controls (Rank 1..20).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RangerMoveUpgradeSection(
    def: RangerDef,
    owned: OwnedRanger?,
    profile: PlayerProfile,
    scaleMult: Float,
    onUpgradeMove: (Int) -> Unit,
) {
    val gemColor = def.gemColor
    val unlocked = owned?.unlocked == true
    val stars = (owned?.stars ?: 1L).toInt()
    val meleeCount = def.moves.count { it.style == MoveStyle.MELEE }
    val rangedCount = def.moves.count { it.style == MoveStyle.RANGED }
    val supportCount = def.moves.count { it.style == MoveStyle.SUPPORT }
    val kitSummary = buildString {
        append("2 CORE MOVES + 1 UNIQUE GRID POWER")
        if (supportCount > 0) append(" • SUPPORT")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ranger_move_upgrade_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Color Crystal Alignment & Inventory Header Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.2.dp, gemColor.accent.copy(alpha = 0.8f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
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
                            text = "3 CORE MOVES & CRYSTAL RANKS (MAX R${MoveProgressionCatalog.MAX_MOVE_RANK})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "$kitSummary • All 3 Core Moves available at 1★",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = gemColor.accent.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, gemColor.accent),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            com.example.ui.components.CanonicalResourceIcon(
                                kind = com.example.ui.components.CanonicalResourceKind.COLOR_CRYSTAL,
                                gemColor = gemColor,
                                size = 14.dp,
                            )
                            Text(
                                text = gemColor.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = gemColor.accent,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }

                // 4-Tier Color Crystal Inventory Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GemTier.entries.forEach { tier ->
                        val count = MoveProgressionCatalog.gemCount(profile, gemColor, tier)
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, if (count > 0L) gemColor.accent.copy(alpha = 0.65f) else BorderSteel),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    com.example.ui.components.CanonicalResourceIcon(
                                        kind = com.example.ui.components.CanonicalResourceKind.COLOR_CRYSTAL,
                                        gemColor = gemColor,
                                        size = 11.dp,
                                    )
                                    Text(
                                        text = tier.shortLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = gemColor.accent,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                                Text(
                                    text = count.toString(),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (count > 0L) TextPrimary else TextSecondary,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Individual Move Cards (including Slot 4 Support Move) with Rank 1..20 Controls
        def.moves.forEach { move ->
            val currentRank = MoveProgressionCatalog.moveRank(owned, move.slotIndex)
            val rankMult = MoveProgressionCatalog.rankMultiplier(currentRank)
            val nextCost = MoveProgressionCatalog.costForNextRank(currentRank)
            val isMoveUnlocked = unlocked && stars >= move.unlockStars
            val scaledDmg = (def.baseAtk * scaleMult * move.multiplier * rankMult).roundToInt()
            val isSupport = move.isSupport

            val accent = when {
                !isMoveUnlocked -> TextSecondary
                move.isGridPower -> def.color
                isSupport && move.supportKind == SupportKind.ALLY_BUFF -> DragonEmerald
                isSupport && move.supportKind == SupportKind.ENEMY_DEBUFF -> ShadowViolet
                move.style == MoveStyle.MELEE -> MorphinGold
                else -> CyberCyan
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(if (move.isGridPower || isSupport) 1.5.dp else 1.dp, accent.copy(alpha = 0.78f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ranger_move_card_${move.id}"),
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
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            RetroAbilityIconBadge(
                                abilityName = move.name,
                                accentOverride = accent,
                                badgeSize = 40.dp,
                                iconSize = 22.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = move.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isMoveUnlocked) TextPrimary else TextSecondary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    Surface(
                                        color = CommandDeck,
                                        border = BorderStroke(1.dp, if (isMoveUnlocked) MorphinGold else BorderSteel),
                                        shape = RoundedCornerShape(5.dp),
                                    ) {
                                        Text(
                                            text = "R$currentRank/${MoveProgressionCatalog.MAX_MOVE_RANK}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isMoveUnlocked) MorphinGold else TextSecondary,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(top = 3.dp),
                                ) {
                                    if (move.isGridPower) {
                                        MoveTagPill("GRID POWER", def.color)
                                    }
                                    MoveTagPill(move.style.shortLabel, accent)
                                    move.supportKind?.let { kind ->
                                        MoveTagPill(kind.shortBadge, accent)
                                    }
                                    MoveTagPill(move.range.label.uppercase(), DragonEmerald)
                                    MoveTagPill(
                                        if (move.epCost > 0) "${move.epCost} EP" else "+${move.epGain} EP",
                                        if (move.epCost > 0) RangerCrimson else SuccessGreen,
                                    )
                                    if (move.hitCount > 1) {
                                        MoveTagPill("${move.hitCount}x HIT", MorphinGold)
                                    }
                                    move.statusEffect?.let { status ->
                                        MoveTagPill(statusLabel(status), statusColor(status))
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = SteelElevated,
                            border = BorderStroke(1.dp, if (isSupport) accent.copy(alpha = 0.7f) else BorderSteel),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            val metricText = when {
                                isSupport && scaledDmg <= 0 -> "${(rankMult * 100f).roundToInt()}% EFF"
                                isSupport -> "$scaledDmg DMG"
                                else -> "$scaledDmg DMG"
                            }
                            Text(
                                text = metricText,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSupport) accent else MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Text(
                        text = move.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )

                    // Support Move Rank-Unlocked Team-Alignment Affixes Panel
                    if (isSupport && move.supportAffixes.isNotEmpty()) {
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("support_affixes_panel_${move.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Text(
                                    text = "TEAM-ALIGNMENT AFFIXES • TARGET ANY UNIT, BONUS ON ${def.season.label.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                move.supportAffixes.forEach { affix ->
                                    val affixActive = isMoveUnlocked && currentRank >= affix.unlockRank
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Surface(
                                            color = if (affixActive) SuccessGreen.copy(alpha = 0.2f) else ObsidianVoid,
                                            border = BorderStroke(1.dp, if (affixActive) SuccessGreen else BorderSteel),
                                            shape = RoundedCornerShape(4.dp),
                                        ) {
                                            Text(
                                                text = "R${affix.unlockRank}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (affixActive) SuccessGreen else TextSecondary,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                            )
                                        }
                                        Text(
                                            text = "${affix.title}: ${affix.summary.substringAfter(": ")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (affixActive) TextPrimary else TextSecondary,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Upgrade / Unlock Control Row
                    when {
                        !unlocked -> {
                            LockedMoveNotice("Unlock ${def.name} first to train this move.")
                        }
                        stars < move.unlockStars -> {
                            LockedMoveNotice("Promote ${def.name} to ${move.unlockStars}★ with Shards to unlock this move.")
                        }
                        nextCost == null -> {
                            val maxPct = ((MoveProgressionCatalog.rankMultiplier(MoveProgressionCatalog.MAX_MOVE_RANK) - 1f) * 100f).roundToInt()
                            Surface(
                                color = SuccessGreen.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, SuccessGreen),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "MAX MOVE RANK REACHED (R${MoveProgressionCatalog.MAX_MOVE_RANK} • +$maxPct% POWER)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                        }
                        else -> {
                            val ownedGems = MoveProgressionCatalog.gemCount(profile, gemColor, nextCost.gemTier)
                            val canAfford = profile.powerCoins >= nextCost.powerCoins && ownedGems >= nextCost.gemAmount
                            UniversalMaterialBannerFlow(
                                modifier = Modifier.testTag("move_upgrade_material_banners_${move.id}"),
                            ) {
                                ResourceCostBadge(
                                    kind = CanonicalResourceKind.COLOR_CRYSTAL,
                                    gemColor = gemColor,
                                    ownedAmount = ownedGems,
                                    requiredAmount = nextCost.gemAmount,
                                    labelOverride = "${gemColor.label} ${nextCost.gemTier.label}",
                                )
                                ResourceCostBadge(
                                    kind = CanonicalResourceKind.POWER_COINS,
                                    ownedAmount = profile.powerCoins,
                                    requiredAmount = nextCost.powerCoins,
                                )
                            }
                            Button(
                                onClick = { onUpgradeMove(move.slotIndex) },
                                enabled = canAfford,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = gemColor.accent,
                                    contentColor = ObsidianVoid,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("upgrade_move_slot_${move.slotIndex}"),
                            ) {
                                Icon(Icons.Filled.Upgrade, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "RANK UP -> R${nextCost.targetRank} • ${nextCost.powerCoins}c + ${nextCost.gemAmount} ${gemColor.label} ${nextCost.gemTier.shortLabel} ($ownedGems owned)",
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

@Composable
private fun MoveTagPill(label: String, color: Color) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, color.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(5.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
        )
    }
}

@Composable
private fun LockedMoveNotice(text: String) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(14.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private fun statusLabel(status: StatusEffectType): String = status.label.uppercase()

private fun statusColor(status: StatusEffectType): Color = when (status) {
    StatusEffectType.BURN -> RangerCrimson
    StatusEffectType.STUN -> MorphinGold
    StatusEffectType.SLEEP -> Color(0xFFB388FF)
    StatusEffectType.POISON -> DragonEmerald
    StatusEffectType.ARMOR_BREAK -> Color(0xFFFF8A65)
    StatusEffectType.SHIELD -> CyberCyan
    StatusEffectType.ATK_UP -> MorphinGold
    StatusEffectType.DEF_UP -> CyberCyan
    StatusEffectType.WEAKEN -> ShadowViolet
    StatusEffectType.ACCURACY_DOWN -> Color(0xFFFF8A65)
    StatusEffectType.EVASION_UP -> DragonEmerald
    StatusEffectType.ENERGY_DISRUPTION -> Color(0xFFFF7043)
    StatusEffectType.GRID_SUPPRESSION -> RangerCrimson
    StatusEffectType.MORPH_DISRUPTION -> ShadowViolet
    StatusEffectType.ENERGY_DRAIN -> Color(0xFFE040FB)
    StatusEffectType.COMBAT_LOCKDOWN -> Color(0xFFFF5252)
    StatusEffectType.CORRUPTION -> Color(0xFFAB47BC)
}
