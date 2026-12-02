package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.combat.RetroAbilityIconBadge
import com.example.model.GemTier
import com.example.model.MoveProgressionCatalog
import com.example.model.MoveStyle
import com.example.model.OwnedRanger
import com.example.model.PlayerProfile
import com.example.model.RangerDef
import com.example.model.RangerUltimateDef
import com.example.model.SignatureWeaponCatalog
import com.example.model.StatusEffectType
import com.example.model.SupportKind
import com.example.model.WeaponOverhaulCatalog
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
 * Displays a Ranger's 3-Core-Move tactical kit (2 Core Moves + 1 Unique Grid Power),
 * color-aligned crystal inventory (Small/Medium/Large/Super Charged), Move Rank-Up controls (Rank 1..20),
 * optional quick-filter bar (All / Move 1 / Move 2 / Grid Power / Ultimate), and Lv.50 Ultimate showcase.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RangerMoveUpgradeSection(
    def: RangerDef,
    owned: OwnedRanger?,
    profile: PlayerProfile,
    scaleMult: Float,
    onUpgradeMove: (Int) -> Unit,
    weaponRank: Int = (owned?.weaponRank ?: 1L).toInt().coerceIn(1, SignatureWeaponCatalog.MAX_WEAPON_RANK),
    showQuickFilterBar: Boolean = false,
    showUltimateCard: Boolean = false,
    equippedAlternateWeaponId: String? = owned?.equippedAlternateWeaponId,
) {
    val gemColor = def.gemColor
    val unlocked = owned?.unlocked == true
    val stars = (owned?.stars ?: 1L).toInt()
    val supportCount = def.moves.count { it.isSupport }
    val kitSummary = buildString {
        append("2 CORE MOVES + 1 UNIQUE GRID POWER")
        if (supportCount > 0) append(" • SUPPORT")
    }
    // 0 = All, 1 = Move 1, 2 = Move 2, 3 = Grid Power (Slot 2), 4 = Ultimate
    var selectedFilter by remember(def.id) { mutableIntStateOf(0) }
    val ultimate = remember(def.id, equippedAlternateWeaponId) {
        WeaponOverhaulCatalog.ultimateFor(def.id, equippedAlternateWeaponId)
    }
    val ultimateUnlocked = unlocked && WeaponOverhaulCatalog.isUltimateUnlocked(weaponRank)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ranger_move_upgrade_section"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Color Crystal Alignment & Inventory Header Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.2.dp, gemColor.accent.copy(alpha = 0.8f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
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
                            CanonicalResourceIcon(
                                kind = CanonicalResourceKind.COLOR_CRYSTAL,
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
                                modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    CanonicalResourceIcon(
                                        kind = CanonicalResourceKind.COLOR_CRYSTAL,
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

                if (showQuickFilterBar) {
                    val filterOptions = buildList {
                        add(0 to "ALL")
                        add(1 to "MOVE 1")
                        add(2 to "MOVE 2")
                        add(3 to "GRID PWR")
                        if (showUltimateCard) add(4 to "ULTIMATE")
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        filterOptions.forEach { (idx, label) ->
                            val isSelected = selectedFilter == idx
                            val chipAccent = if (idx == 4) ultimate.role.accent else gemColor.accent
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable(role = Role.Tab) { selectedFilter = idx }
                                    .padding(vertical = 6.dp)
                                    .testTag("moves_filter_chip_$idx"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Surface(
                                    color = if (isSelected) chipAccent.copy(alpha = 0.22f) else CommandDeck,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) chipAccent else BorderSteel,
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isSelected) chipAccent else TextSecondary,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val visibleMoves = when (selectedFilter) {
            1 -> def.moves.filter { it.slotIndex == 0 }
            2 -> def.moves.filter { it.slotIndex == 1 }
            3 -> def.moves.filter { it.slotIndex == 2 }
            4 -> emptyList()
            else -> def.moves
        }

        // Individual Move Cards with Rank 1..20 Controls & Next-Rank Preview
        visibleMoves.forEach { move ->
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
                            val nextRankMult = MoveProgressionCatalog.rankMultiplier(nextCost.targetRank)
                            val nextScaledDmg = (def.baseAtk * scaleMult * move.multiplier * nextRankMult).roundToInt()
                            val nextEffPct = (nextRankMult * 100f).roundToInt()
                            Text(
                                text = if (isSupport && nextScaledDmg <= 0) {
                                    "Progress: R$currentRank/${MoveProgressionCatalog.MAX_MOVE_RANK} • Next Rank R${nextCost.targetRank}: $nextEffPct% Potency"
                                } else {
                                    "Progress: R$currentRank/${MoveProgressionCatalog.MAX_MOVE_RANK} • Next Rank R${nextCost.targetRank}: $nextScaledDmg DMG ($nextEffPct%)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.SemiBold,
                            )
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

        // Ranger's Lv.50 Ultimate Ability Showcase (shown in Blade 3 when All or Ultimate selected)
        if (showUltimateCard && (selectedFilter == 0 || selectedFilter == 4)) {
            RangerUltimateShowcaseCard(
                rangerId = def.id,
                ultimate = ultimate,
                weaponRank = weaponRank,
                ultimateUnlocked = ultimateUnlocked,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RangerUltimateShowcaseCard(
    rangerId: String,
    ultimate: RangerUltimateDef,
    weaponRank: Int,
    ultimateUnlocked: Boolean,
) {
    val accent = if (ultimateUnlocked) ultimate.role.accent else BorderSteel
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(if (ultimateUnlocked) 1.5.dp else 1.dp, accent),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weapon_ultimate_panel_$rangerId"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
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
                        contentDescription = "Ultimate Ability",
                        tint = if (ultimateUnlocked) ultimate.role.accent else MorphinGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "RANGER ULTIMATE ABILITY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = ultimate.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (ultimateUnlocked) TextPrimary else TextSecondary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, if (ultimateUnlocked) SuccessGreen else MorphinGold),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = if (ultimateUnlocked) "UNLOCKED" else "REQ WPN LV.50 ($weaponRank/50)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (ultimateUnlocked) SuccessGreen else MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (weaponRank.toFloat() / SignatureWeaponCatalog.MAX_WEAPON_RANK.toFloat()).coerceIn(0f, 1f) },
                color = if (ultimateUnlocked) SuccessGreen else ultimate.role.accent,
                trackColor = ObsidianVoid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
            )

            Text(
                text = "\"${ultimate.tagline}\"",
                style = MaterialTheme.typography.labelSmall,
                color = ultimate.primaryColor,
                fontWeight = FontWeight.Bold,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MoveTagPill(ultimate.role.label.uppercase(), ultimate.role.accent)
                MoveTagPill(ultimate.range.label.uppercase(), DragonEmerald)
                MoveTagPill("${(ultimate.multiplier * 100f).roundToInt()}% PWR", MorphinGold)
                MoveTagPill("${ultimate.hitCount}x HIT", CyberCyan)
                MoveTagPill("+${ultimate.critBonusPct}% CRIT", MorphinGold)
                ultimate.statusEffect?.let { st ->
                    MoveTagPill("${statusLabel(st)} ${ultimate.statusDuration}T", statusColor(st))
                }
                if (ultimate.teamHealPercent > 0f) {
                    MoveTagPill("+${(ultimate.teamHealPercent * 100f).roundToInt()}% HEAL", SuccessGreen)
                }
                if (ultimate.teamBarrierPercent > 0f) {
                    MoveTagPill("+${(ultimate.teamBarrierPercent * 100f).roundToInt()}% BARRIER", CyberCyan)
                }
                if (ultimate.cleanseTeamDebuffs) {
                    MoveTagPill("CLEANSE", SuccessGreen)
                }
                if (ultimate.teamEpRestore > 0) {
                    MoveTagPill("+${ultimate.teamEpRestore} TEAM EP", DragonEmerald)
                }
            }

            Text(
                text = ultimate.description,
                style = MaterialTheme.typography.bodySmall,
                color = if (ultimateUnlocked) TextPrimary else TextSecondary,
            )

            Text(
                text = "Activation: Reach Signature Weapon Lv.50, then charge Ultimate Energy to 100/100 in combat.",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan,
            )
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
