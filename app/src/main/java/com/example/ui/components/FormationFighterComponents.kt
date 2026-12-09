package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AdditiveStatPipeline
import com.example.model.BattlePassCatalog
import com.example.model.CombatStatType
import com.example.model.CombatStats
import com.example.model.ZordCombinationCatalog
import com.example.model.AuricConquerorRules
import com.example.model.GameCatalog
import com.example.model.MoveStyle
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.RangerDef
import com.example.model.RangerStarAndPrestigeCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.model.SquadSynergySummary
import com.example.model.TacticalGridEngine
import com.example.model.WeaponOverhaulCatalog
import com.example.model.ZordCombinationDef
import com.example.model.ZordDef
import com.example.model.ZordTransformationCatalog
import com.example.ui.hd2d.Hd2dRangerSpritePreview
import com.example.ui.hd2d.Hd2dSignatureWeaponSprite
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonEmerald
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.ArcadePixelOutline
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
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Comprehensive yet non-bloated fighting-game short-form stat readout for the focused Ranger.
 * Displays Power, Signature Weapon & Kit tags, and all 9 independent CombatStats with
 * archetype alignment arrows (▲/▼) and proportional pixel bars in ~86dp.
 */
@Composable
fun ShortFormRangerStatReadout(
    def: RangerDef,
    owned: OwnedRanger?,
    suitFormId: String?,
    synergy: SquadSynergySummary,
    assignedSlot: Int?,
    onInspectHold: () -> Unit,
    compact: Boolean = false,
    showInspectButton: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val computedStats = remember(def.id, owned, suitFormId, synergy) {
        AdditiveStatPipeline.computeRangerStats(
            rangerDef = def,
            owned = owned,
            synergy = synergy,
            suitFormId = suitFormId,
        )
    }
    val weapon = remember(def.id) { SignatureWeaponCatalog.weaponFor(def.id) }
    val weaponRank = (owned?.weaponRank ?: 1L).toInt()
    val meleeCount = remember(def.id) { def.moves.count { it.style == MoveStyle.MELEE } }
    val rangedCount = remember(def.id) { def.moves.count { it.style == MoveStyle.RANGED } }
    val supportCount = remember(def.id) { def.moves.count { it.style == MoveStyle.SUPPORT } }
    val kitSummary = remember(meleeCount, rangedCount, supportCount) {
        buildList {
            if (meleeCount > 0) add("${meleeCount}M")
            if (rangedCount > 0) add("${rangedCount}R")
            if (supportCount > 0) add("${supportCount}S")
        }.joinToString("/")
    }
    val suitDef = remember(suitFormId) { BattlePassCatalog.getSuitForm(suitFormId) }
    val positives = remember(def.id) { def.archetypeProfile.effectivePositiveAlignments.toSet() }
    val negatives = remember(def.id) { def.archetypeProfile.effectiveNegativeAlignments.toSet() }

    val statRows = remember(computedStats) {
        listOf(
            listOf(
                Triple(CombatStatType.HP, computedStats.hp, DragonEmerald),
                Triple(CombatStatType.SPEED, computedStats.speed, CyberCyan),
                Triple(CombatStatType.ACCURACY, computedStats.accuracy, MorphinGold),
            ),
            listOf(
                Triple(CombatStatType.ATTACK, computedStats.attack, RangerCrimson),
                Triple(CombatStatType.RANGED_ATTACK, computedStats.rangedAttack, CyberCyan),
                Triple(CombatStatType.SPECIAL_ATTACK, computedStats.specialAttack, ShadowViolet),
            ),
            listOf(
                Triple(CombatStatType.DEFENSE, computedStats.defense, MorphinGold),
                Triple(CombatStatType.RANGED_DEFENSE, computedStats.rangedDefense, DragonEmerald),
                Triple(CombatStatType.SPECIAL_DEFENSE, computedStats.specialDefense, Color(0xFF90CAF9)),
            ),
        )
    }

    ArcadePixelPanel(
        borderColor = def.color.copy(alpha = 0.85f),
        backgroundColor = ArcadePanelDeep,
        showCornerRivets = true,
        modifier = modifier
            .fillMaxWidth()
            .testTag("formation_short_stat_readout"),
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 8.dp,
                vertical = if (compact) 4.dp else 6.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 4.dp),
        ) {
            // Compact Identity + Weapon + Kit + Hold Info Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = def.name.uppercase(),
                        fontFamily = PixelifySansFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (suitDef != null) {
                        ArcadePixelBadge(
                            text = suitDef.name.substringBefore(" "),
                            accent = MorphinGold,
                            fontSize = 7.5.sp,
                        )
                    }
                    Text(
                        text = "• ${weapon.name} Rk.$weaponRank • $kitSummary",
                        fontSize = 9.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (assignedSlot != null) {
                        ArcadePixelBadge(
                            text = TacticalGridEngine.slotShortCode(assignedSlot),
                            accent = SuccessGreen,
                            fontSize = 8.sp,
                        )
                    }
                    if (showInspectButton) {
                        Surface(
                            onClick = onInspectHold,
                            color = SteelSurface,
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                            shape = ArcadePixelShapeSmall,
                            modifier = Modifier.testTag("formation_hold_info_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = "View Ranger stats and moves",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(11.dp),
                                )
                                Text(
                                    text = "HOLD: STATS",
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan,
                                )
                            }
                        }
                    }
                }
            }

            // Comprehensive 3x3 9-Stat Micro Matrix (Zero Bloat)
            val peakOff = computedStats.peakOffense.coerceAtLeast(100)
            val peakDef = maxOf(computedStats.defense, computedStats.rangedDefense, computedStats.specialDefense).coerceAtLeast(80)
            Column(verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 3.dp)) {
                statRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        row.forEach { (statType, value, accent) ->
                            val isPos = statType in positives
                            val isNeg = statType in negatives
                            val alignMark = when {
                                isPos && !isNeg -> "▲"
                                isNeg && !isPos -> "▼"
                                else -> ""
                            }
                            val labelColor = when {
                                isPos && !isNeg -> DragonEmerald
                                isNeg && !isPos -> DangerRed
                                else -> TextSecondary
                            }
                            val barMax = when (statType) {
                                CombatStatType.HP -> (computedStats.hp.coerceAtLeast(1200) * 1.15f)
                                CombatStatType.SPEED -> 220f
                                CombatStatType.ACCURACY -> 160f
                                CombatStatType.ATTACK,
                                CombatStatType.RANGED_ATTACK,
                                CombatStatType.SPECIAL_ATTACK,
                                -> peakOff * 1.1f
                                CombatStatType.DEFENSE,
                                CombatStatType.RANGED_DEFENSE,
                                CombatStatType.SPECIAL_DEFENSE,
                                -> peakDef * 1.1f
                            }
                            val progress = (value.toFloat() / barMax).coerceIn(0.12f, 1f)

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(CommandDeck.copy(alpha = 0.85f), ArcadePixelShapeSmall)
                                    .padding(
                                        horizontal = if (compact) 4.dp else 5.dp,
                                        vertical = if (compact) 1.dp else 2.dp,
                                    ),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (alignMark.isNotEmpty()) "${statType.shortLabel}$alignMark" else statType.shortLabel,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = labelColor,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = value.toString(),
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                        maxLines = 1,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.dp)
                                        .background(ObsidianVoid),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progress)
                                            .height(2.dp)
                                            .background(accent.copy(alpha = 0.88f)),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Detailed Hold-for-More-Info Fighter Tactical Briefing Modal.
 * Opens on long-press of any Ranger card/slot on the Formation screen.
 */
@Composable
fun FighterQuickInfoDialog(
    def: RangerDef,
    owned: OwnedRanger?,
    suitFormId: String?,
    synergy: SquadSynergySummary,
    assignedSlot: Int?,
    selectedTargetSlot: Int,
    onAssignToTargetSlot: () -> Unit,
    onOpenFullDossier: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val level = (owned?.level ?: 1L).toInt()
    val starPrestige = remember(owned) { RangerStarAndPrestigeCatalog.evaluateBonuses(owned) }
    val power = remember(def.id, owned) { GameCatalog.computeRangerPower(def, owned) }
    val equippedAltId = owned?.equippedAlternateWeaponId?.ifBlank { null }
    val weapon = remember(def.id, equippedAltId, owned?.selectedMachinePassiveId) {
        SignatureWeaponCatalog.weaponFor(def.id, equippedAltId, owned?.selectedMachinePassiveId?.ifBlank { null })
    }
    val weaponRank = (owned?.weaponRank ?: 1L).toInt().coerceIn(1, SignatureWeaponCatalog.MAX_WEAPON_RANK)
    val weaponStats = remember(weapon.id, weaponRank) { SignatureWeaponCatalog.computeStats(weapon, weaponRank) }
    val weaponAbility = remember(def.id, equippedAltId, suitFormId) {
        WeaponOverhaulCatalog.weaponAbilityFor(def.id, equippedAltId, suitFormId)
    }
    val ultimate = remember(def.id, equippedAltId, suitFormId) {
        WeaponOverhaulCatalog.ultimateFor(def.id, equippedAltId, suitFormId)
    }
    val suitDef = remember(suitFormId) { BattlePassCatalog.getSuitForm(suitFormId) }
    val cfg = com.example.model.ArchetypeMatchupEngine.defaultConfig

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )
            val maxDialogHeight = minOf(640.dp, maxHeight)
            ArcadePixelPanel(
                borderColor = def.color,
                backgroundColor = ArcadePanelDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .heightIn(max = maxDialogHeight)
                    .pointerInput(Unit) { detectTapGestures { } }
                    .testTag("fighter_quick_info_dialog"),
            ) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header: Live Option B Sprite + Identity + Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(def.color.copy(alpha = 0.35f), ObsidianVoid),
                                ),
                                ArcadePixelShapeSmall,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Hd2dRangerSpritePreview(
                            rangerId = def.id,
                            rangerName = def.name,
                            fallbackDef = def,
                            suitFormId = suitFormId,
                            animCategory = RangerAnimCategory.IDLE,
                            interactiveTapFlourish = true,
                            showPedestal = true,
                            modifier = Modifier.size(72.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = def.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("fighter_quick_info_close"),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Close info", tint = TextSecondary)
                            }
                        }
                        Text(
                            text = "${def.allSeasons.joinToString("/") { it.label }} • ${def.role}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ArcadePixelBadge(text = "PWR $power", accent = MorphinGold)
                            ArcadePixelBadge(
                                text = "LV.$level • ${starPrestige.stars}★" + if (starPrestige.prestigeLevel > 0) " P${starPrestige.prestigeLevel}" else "",
                                accent = DragonEmerald,
                            )
                            if (suitDef != null) {
                                ArcadePixelBadge(text = suitDef.name, accent = CyberCyan)
                            }
                        }
                        ArchetypeBadgeRow(profile = def.archetypeProfile, compact = false)
                    }
                }

                // Matchup Advantage & Drawback Summary
                val strongNames = def.archetypeProfile.advantagesAgainst.joinToString(" / ") { it.displayName }
                val weakNames = def.archetypeProfile.weaknessesAgainst.joinToString(" / ") { it.displayName }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = DragonEmerald.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, DragonEmerald.copy(alpha = 0.55f)),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(7.dp)) {
                            Text(
                                text = "▲ STRONG VS $strongNames",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DragonEmerald,
                            )
                            Text(
                                text = "+${(cfg.advantageDamageDealtDelta * 100).toInt()}% DMG • +${cfg.advantageCritChanceDeltaPct}% CRIT",
                                fontSize = 9.sp,
                                color = TextPrimary,
                            )
                        }
                    }
                    Surface(
                        color = DangerRed.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.55f)),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(7.dp)) {
                            Text(
                                text = "▼ WEAK VS $weakNames",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DangerRed,
                            )
                            Text(
                                text = "${(cfg.disadvantageDamageDealtDelta * 100).toInt()}% DMG • +${(cfg.disadvantageDamageReceivedDelta * 100).toInt()}% Taken",
                                fontSize = 9.sp,
                                color = TextPrimary,
                            )
                        }
                    }
                }

                // Comprehensive Short-Form 9-Stat Readout (Zero Bloat)
                ShortFormRangerStatReadout(
                    def = def,
                    owned = owned,
                    suitFormId = suitFormId,
                    synergy = synergy,
                    assignedSlot = assignedSlot,
                    onInspectHold = {},
                    compact = false,
                    showInspectButton = false,
                )

                // Signature Weapon & Special Kit Summary
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, weapon.accentColor.copy(alpha = 0.7f)),
                    shape = ArcadePixelShapeSmall,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(9.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Hd2dSignatureWeaponSprite(
                            rangerId = def.id,
                            size = 42.dp,
                            showArcadeFrame = true,
                            accentOverride = weapon.accentColor,
                            suitFormId = suitFormId,
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${weapon.name} (Rk.$weaponRank/${SignatureWeaponCatalog.MAX_WEAPON_RANK})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "+${weaponStats.atkBonus} ATK • +${weaponStats.hpBonus} HP • +${weaponStats.critBonusPercent}% CRIT • +${weaponStats.startEpBonus} EP",
                                fontSize = 9.5.sp,
                                color = DragonEmerald,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Passive: ${weapon.passiveTitle} • Wep Skill: ${weaponAbility.name} • Ult: ${ultimate.name}",
                                fontSize = 9.sp,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // 3 Bespoke Core Moves
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "CORE COMBAT MOVES",
                        fontFamily = PixelifySansFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan,
                    )
                    def.moves.forEach { move ->
                        val styleColor = when (move.style) {
                            MoveStyle.MELEE -> RangerCrimson
                            MoveStyle.RANGED -> CyberCyan
                            MoveStyle.SUPPORT -> DragonEmerald
                        }
                        Surface(
                            color = SteelSurface,
                            border = BorderStroke(1.dp, styleColor.copy(alpha = 0.55f)),
                            shape = ArcadePixelShapeSmall,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        ArcadePixelBadge(text = move.style.name, accent = styleColor, fontSize = 7.5.sp)
                                        Text(
                                            text = move.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = move.description,
                                        fontSize = 9.sp,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (move.multiplier > 0f) "${move.multiplier}x" else "SUP",
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MorphinGold,
                                    )
                                    Text(
                                        text = if (move.epCost > 0) "-${move.epCost} EP" else "+${move.epGain} EP",
                                        fontSize = 8.5.sp,
                                        color = if (move.epCost > 0) CyberCyan else DragonEmerald,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val alreadyInTarget = assignedSlot == selectedTargetSlot
                    Button(
                        onClick = {
                            onAssignToTargetSlot()
                            onDismiss()
                        },
                        enabled = !alreadyInTarget,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MorphinGold,
                            contentColor = ObsidianVoid,
                        ),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("fighter_quick_info_assign"),
                    ) {
                        Text(
                            text = if (alreadyInTarget) {
                                "IN ${TacticalGridEngine.slotShortCode(selectedTargetSlot)}"
                            } else {
                                "SET TO ${TacticalGridEngine.slotShortCode(selectedTargetSlot)}"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                        )
                    }
                    if (onOpenFullDossier != null) {
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenFullDossier()
                            },
                            border = BorderStroke(1.2.dp, CyberCyan),
                            shape = ArcadePixelShapeSmall,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("fighter_quick_info_full_dossier"),
                        ) {
                            Text(
                                text = "TRAIN / SUIT",
                                color = CyberCyan,
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

/**
 * Scrollable Zord & Combined Zord Selection Menu Modal for the current Formation Slot.
 */
@Composable
fun FormationZordMenuDialog(
    unlockedZords: List<ZordDef>,
    eligibleCombinations: List<ZordCombinationDef>,
    ownedZords: List<OwnedZord>,
    busyZordIds: Set<String>,
    selectedZordId: String,
    selectedCombinedZordId: String,
    onSelectZord: (String) -> Unit,
    onSelectCombinedZord: (String) -> Unit,
    onDismiss: () -> Unit,
    activeSquadIds: List<String> = emptyList(),
    selectedMultiZordIds: List<String> = emptyList(),
    formationSlotTitle: String = "Active Formation",
    onToggleMultiZord: ((String) -> Unit)? = null,
    conflictMessage: String? = null,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )
            ArcadePixelPanel(
                borderColor = ArcadeNeonCyan,
                backgroundColor = ArcadePanelDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .heightIn(max = minOf(580.dp, maxHeight))
                    .pointerInput(Unit) { detectTapGestures { } }
                    .testTag("formation_zord_menu_dialog"),
            ) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ZORDS & MULTI-ZORD TRIO",
                            fontFamily = PixelifySansFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArcadeNeonCyan,
                        )
                        Text(
                            text = "$formationSlotTitle • Saved independently per formation",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close Zord menu", tint = TextSecondary)
                    }
                }

                if (!conflictMessage.isNullOrBlank()) {
                    Surface(
                        color = RangerCrimson.copy(alpha = 0.22f),
                        border = BorderStroke(1.3.dp, RangerCrimson),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("formation_zord_conflict_banner"),
                    ) {
                        Text(
                            text = conflictMessage,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                // Per-Formation Multi-Zord Trio Summary Bar (Slots 1..3)
                if (onToggleMultiZord != null) {
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("formation_multi_zord_trio_strip"),
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                text = "FORMATION MULTI-ZORD TRIO (${selectedMultiZordIds.size}/3)",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                for (idx in 0 until 3) {
                                    val zId = selectedMultiZordIds.getOrNull(idx)
                                    val label = zId?.let { id ->
                                        GameCatalog.getZord(id)?.name ?: ZordCombinationCatalog.getCombination(id)?.name
                                    } ?: "Empty"
                                    Surface(
                                        color = if (zId != null) SteelElevated else ObsidianVoid,
                                        border = BorderStroke(1.dp, if (zId != null) CyberCyan else BorderSteel),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("formation_trio_slot_$idx"),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                        ) {
                                            Text(
                                                text = "Z${idx + 1}",
                                                fontSize = 7.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MorphinGold,
                                            )
                                            Text(
                                                text = label,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (zId != null) TextPrimary else TextSecondary,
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

                if (eligibleCombinations.isNotEmpty()) {
                    Text(
                        text = "RANK-100 COMBINED MEGAZORDS",
                        style = MaterialTheme.typography.labelSmall,
                        color = ArcadeNeonEmerald,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    eligibleCombinations.forEach { combo ->
                        val isSelected = selectedCombinedZordId == combo.id
                        val trioIndex = selectedMultiZordIds.indexOf(combo.id)
                        Surface(
                            onClick = {
                                onSelectCombinedZord(combo.id)
                                if (onToggleMultiZord == null) onDismiss()
                            },
                            color = if (isSelected) SteelElevated else SteelSurface,
                            border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) DragonEmerald else BorderSteel),
                            shape = ArcadePixelShapeSmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("formation_combo_${combo.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ZordPixelPortraitThumbnail(
                                    zordId = combo.id,
                                    zordName = combo.name,
                                    primaryColor = combo.primaryColor,
                                    accentColor = combo.accentColor,
                                    size = 46.dp,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "★ ${combo.name}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) DragonEmerald else MorphinGold,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = combo.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (onToggleMultiZord != null) {
                                    Surface(
                                        onClick = { onToggleMultiZord(combo.id) },
                                        color = if (trioIndex >= 0) DragonEmerald else CommandDeck,
                                        border = BorderStroke(1.dp, if (trioIndex >= 0) DragonEmerald else CyberCyan),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .heightIn(min = 36.dp)
                                            .testTag("formation_toggle_trio_${combo.id}"),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        ) {
                                            Text(
                                                text = if (trioIndex >= 0) "TRIO #${trioIndex + 1}" else "+ TRIO",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (trioIndex >= 0) ObsidianVoid else CyberCyan,
                                            )
                                        }
                                    }
                                } else if (isSelected) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = DragonEmerald)
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "UNLOCKED ZORDS (${unlockedZords.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )
                unlockedZords.forEach { zDef ->
                    val formationAvailable = AuricConquerorRules.isAvailableForFormation(zDef.id, activeSquadIds)
                    val unavailableReason = AuricConquerorRules.unavailabilityReason(zDef.id, activeSquadIds)
                    val selected = formationAvailable && selectedCombinedZordId.isBlank() && selectedZordId == zDef.id
                    val trioIndex = selectedMultiZordIds.indexOf(zDef.id)
                    val isBusy = zDef.id in busyZordIds
                    val owned = ownedZords.find { it.zordId == zDef.id }
                    val formSpec = ZordTransformationCatalog.activeFormFor(zDef.id, owned?.selectedFormId)
                    Surface(
                        onClick = {
                            if (formationAvailable) {
                                onSelectZord(zDef.id)
                                if (onToggleMultiZord == null) onDismiss()
                            }
                        },
                        enabled = formationAvailable,
                        color = when {
                            !formationAvailable -> ObsidianVoid.copy(alpha = 0.72f)
                            selected || trioIndex >= 0 -> SteelElevated
                            else -> SteelSurface
                        },
                        border = BorderStroke(
                            width = if (selected || trioIndex >= 0) 2.dp else 1.dp,
                            color = when {
                                !formationAvailable -> BorderSteel.copy(alpha = 0.45f)
                                selected -> MorphinGold
                                trioIndex >= 0 -> CyberCyan
                                else -> BorderSteel
                            },
                        ),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("formation_zord_${zDef.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ZordPixelPortraitThumbnail(
                                zordId = zDef.id,
                                zordName = zDef.name,
                                primaryColor = if (formationAvailable) zDef.color else BorderSteel,
                                accentColor = if (formationAvailable) (formSpec?.accentColor ?: zDef.accentColor) else TextSecondary,
                                formId = owned?.selectedFormId.orEmpty(),
                                size = 44.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = if (isBusy) "${zDef.name} (EXP)" else zDef.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = when {
                                            !formationAvailable -> TextSecondary
                                            selected -> MorphinGold
                                            else -> TextPrimary
                                        },
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    if (!formationAvailable) {
                                        ArcadePixelBadge(text = "UNAVAILABLE", accent = RangerCrimson, fontSize = 7.sp)
                                    } else if (zDef.isCharacterGiantForm) {
                                        ArcadePixelBadge(text = "GIANT LINK", accent = DragonEmerald, fontSize = 7.sp)
                                    }
                                }
                                Text(
                                    text = if (!formationAvailable && unavailableReason != null) {
                                        unavailableReason
                                    } else {
                                        buildString {
                                            append("Rk.${owned?.level ?: 1} • ${zDef.role}")
                                            if (formSpec != null) append(" • ${formSpec.shortLabel}")
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (!formationAvailable) RangerCrimson.copy(alpha = 0.9f) else TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (onToggleMultiZord != null && formationAvailable) {
                                Surface(
                                    onClick = { onToggleMultiZord(zDef.id) },
                                    color = if (trioIndex >= 0) CyberCyan else CommandDeck,
                                    border = BorderStroke(1.dp, if (trioIndex >= 0) MorphinGold else CyberCyan),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 36.dp)
                                        .testTag("formation_toggle_trio_${zDef.id}"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            text = if (trioIndex >= 0) "TRIO #${trioIndex + 1}" else "+ TRIO",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (trioIndex >= 0) ObsidianVoid else CyberCyan,
                                        )
                                    }
                                }
                            } else if (selected) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Selected", tint = MorphinGold)
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

/**
 * Scrollable Synergy & Equipped Weapons Menu Modal.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormationSynergyAndWeaponsDialog(
    synergy: SquadSynergySummary,
    draftSquadIds: List<String>,
    unlockedRangers: List<Pair<RangerDef, OwnedRanger>>,
    equippedSuits: Map<String, String>,
    onDismiss: () -> Unit,
) {
    val activeTier = synergy.primaryComboTier
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )
            ArcadePixelPanel(
                borderColor = ArcadeNeonGold,
                backgroundColor = ArcadePanelDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .heightIn(max = minOf(560.dp, maxHeight))
                    .pointerInput(Unit) { detectTapGestures { } }
                    .testTag("formation_synergy_modal"),
            ) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "TEAM SYNERGY & ARSENAL",
                        fontFamily = PixelifySansFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonGold,
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close Synergy menu", tint = TextSecondary)
                    }
                }

                // Tiered Season Combo
                Surface(
                    color = SteelSurface,
                    border = BorderStroke(1.dp, if (activeTier != null) MorphinGold else BorderSteel),
                    shape = ArcadePixelShapeSmall,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = if (activeTier != null) MorphinGold else TextSecondary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (activeTier != null) {
                                    "${activeTier.badgeLabel}: ${synergy.primaryCombo.name}"
                                } else {
                                    "TEAM COMBO: ${synergy.primaryCombo.name}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (activeTier != null) MorphinGold else TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = if (activeTier != null) {
                                    synergy.primaryCombo.effectSummary
                                } else {
                                    "Deploy 2+ Rangers from the same season to unlock Duo/Trio/Quad/Full-Team combos."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (activeTier != null) DragonEmerald else TextSecondary,
                            )
                        }
                    }
                }

                // Active Team Passives
                if (synergy.activePassives.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        synergy.activePassives.forEach { passive ->
                            Surface(
                                color = CommandDeck,
                                border = BorderStroke(1.dp, passive.accentColor.copy(alpha = 0.85f)),
                                shape = ArcadePixelShapeSmall,
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                                    Text(
                                        text = "${passive.category.badgeLabel} • ${passive.title}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = passive.accentColor,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = passive.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary,
                                    )
                                }
                            }
                        }
                    }
                    val notes = synergy.activePassives.flatMap { it.qualifyingNotes }.distinct()
                    if (notes.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            notes.forEach { note ->
                                Text(
                                    text = "• $note",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Pair 2+ Rangers from the same Season, Color, or iconic Partnership to activate Team Passives.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                    )
                }

                // Equipped Signature Weapons for Deployed Squad
                Text(
                    text = "EQUIPPED SIGNATURE WEAPONS (${draftSquadIds.size}/6)",
                    fontFamily = PixelifySansFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                )
                draftSquadIds.forEach { rId ->
                    val rDef = GameCatalog.getRanger(rId)
                    val weapon = SignatureWeaponCatalog.weaponFor(rId)
                    val owned = unlockedRangers.find { it.first.id == rId }?.second
                    val wRank = (owned?.weaponRank ?: 1L).toInt()
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Hd2dSignatureWeaponSprite(
                                rangerId = rId,
                                size = 34.dp,
                                showArcadeFrame = true,
                                accentOverride = weapon.accentColor,
                                suitFormId = equippedSuits[rId],
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${weapon.name} • Rk.$wRank",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MorphinGold,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = "${rDef?.name ?: rId} • ${weapon.passiveTitle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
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
}

/**
 * Formation Slot Settings Menu Modal: Rename Slot, Activate Preset, Swap Front/Back Rows, or Reset Draft.
 */
@Composable
fun FormationSlotOptionsDialog(
    editingSlotIndex: Int,
    activeSlotIndex: Int,
    slotHasSavedSquad: Boolean,
    draftName: String,
    hasChanges: Boolean,
    onDraftNameChange: (String) -> Unit,
    onActivateSlot: (() -> Unit)?,
    onSwapFrontBack: () -> Unit,
    onResetDraft: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )
            ArcadePixelPanel(
                borderColor = MorphinGold,
                backgroundColor = ArcadePanelDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .heightIn(max = minOf(520.dp, maxHeight))
                    .pointerInput(Unit) { detectTapGestures { } }
                    .testTag("formation_slot_options_dialog"),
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
                    Text(
                        text = "SLOT ${editingSlotIndex + 1} OPTIONS",
                        fontFamily = PixelifySansFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MorphinGold,
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close slot options", tint = TextSecondary)
                    }
                }

                OutlinedTextField(
                    value = draftName,
                    onValueChange = { if (it.length <= 24) onDraftNameChange(it) },
                    label = { Text("Formation Name", style = MaterialTheme.typography.labelSmall) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontWeight = FontWeight.Bold),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CommandDeck,
                        unfocusedContainerColor = CommandDeck,
                        focusedBorderColor = MorphinGold,
                        unfocusedBorderColor = BorderSteel,
                    ),
                    shape = ArcadePixelShapeSmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("formation_slot_name_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            onSwapFrontBack()
                            onDismiss()
                        },
                        border = BorderStroke(1.2.dp, CyberCyan),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("formation_swap_lines_button"),
                    ) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("SWAP F/B", color = CyberCyan, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold)
                    }

                    if (hasChanges) {
                        OutlinedButton(
                            onClick = {
                                onResetDraft()
                                onDismiss()
                            },
                            border = BorderStroke(1.2.dp, RangerCrimson),
                            shape = ArcadePixelShapeSmall,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("formation_reset_draft_button"),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = RangerCrimson, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("REVERT", color = RangerCrimson, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                if (editingSlotIndex != activeSlotIndex && slotHasSavedSquad && onActivateSlot != null) {
                    Button(
                        onClick = {
                            onActivateSlot()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SuccessGreen,
                            contentColor = ObsidianVoid,
                        ),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("activate_formation_slot_$editingSlotIndex"),
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "SET SLOT ${editingSlotIndex + 1} AS ACTIVE SQUAD",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
        }
    }
}
