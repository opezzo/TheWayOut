package com.example.combat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EnemyVisualTier
import com.example.model.StatusEffectCategory
import com.example.model.StatusEffectRegistry
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.components.StatusEffectIconBadge
import com.example.ui.components.ZordPixelPortraitThumbnail
import com.example.ui.hd2d.Hd2dEnemyPixelPortrait
import com.example.ui.theme.ArcadeCabinetDark
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay

/**
 * Visual hierarchy tier for combat health bars so Standard Rangers/Enemies, Elites,
 * Bosses, and Colossal Zords/Megazords read with unmistakable instant clarity.
 */
enum class HealthBarVisualTier(
    val barHeightDp: Dp,
    val badgeBorderColor: Color,
    val badgeText: String,
    val tickCount: Int,
) {
    STANDARD(
        barHeightDp = 7.5.dp,
        badgeBorderColor = ArcadeNeonGold,
        badgeText = "HP",
        tickCount = 3,
    ),
    ELITE(
        barHeightDp = 8.5.dp,
        badgeBorderColor = CyberCyan,
        badgeText = "HP",
        tickCount = 3,
    ),
    BOSS(
        barHeightDp = 10.dp,
        badgeBorderColor = RangerCrimson,
        badgeText = "BOSS",
        tickCount = 7,
    ),
    COLOSSAL(
        barHeightDp = 10.dp,
        badgeBorderColor = MorphinGold,
        badgeText = "ZORD",
        tickCount = 7,
    );

    companion object {
        fun forUnit(unit: CombatUnit, inZordPhase: Boolean): HealthBarVisualTier = when {
            unit.isMegazord || unit.isZord || (inZordPhase && unit.isAlly) -> COLOSSAL
            unit.isGiant || unit.enemyVisualTier == EnemyVisualTier.BOSS -> BOSS
            unit.enemyVisualTier == EnemyVisualTier.MAJOR_ELITE ||
                unit.enemyVisualTier == EnemyVisualTier.LESSER_ELITE -> ELITE
            else -> STANDARD
        }
    }
}

/**
 * Lightweight, snapshot-free identifier for the combatant currently being inspected
 * via press-and-hold on the battlefield stage.
 *
 * Storing ONLY [unitId] + [isAlly] guarantees the inspection panel always reads live
 * authoritative HP, shields, buffs, debuffs, and status effects from [BattleState] and
 * auto-dismisses the instant the unit is defeated or removed.
 */
data class CombatantInspectionTarget(
    val unitId: String,
    val isAlly: Boolean,
)

/**
 * Categorized live combat effects for clear read-only presentation in the inspection panel.
 */
data class CategorizedCombatEffects(
    val buffs: List<ActiveStatus>,
    val debuffs: List<ActiveStatus>,
    val statusEffects: List<ActiveStatus>,
) {
    val isEmpty: Boolean get() = buffs.isEmpty() && debuffs.isEmpty() && statusEffects.isEmpty()
}

/**
 * Role/faction classification shown in the independent Combatant Inspection Panel.
 */
data class CombatantRoleClassification(
    val label: String,
    val accentColor: Color,
)

/**
 * Authoritative live state helpers for the third, independent Combatant Inspection Panel.
 */
object CombatantInspectionResolver {

    /**
     * Resolves the live [CombatUnit] from [state] for [target].
     * Returns `null` if the battle ended, the unit was removed, or the unit was defeated,
     * ensuring the inspection panel cleanly auto-dismisses without stale data.
     */
    fun resolveLiveUnit(
        state: BattleState,
        target: CombatantInspectionTarget?,
    ): CombatUnit? {
        if (target == null || state.result != null) return null
        val pool = if (target.isAlly) state.allies else state.enemies
        return pool.firstOrNull { it.id == target.unitId && it.isAlive }
    }

    /**
     * Classifies faction & combatant role using live unit metadata.
     */
    fun classifyRole(unit: CombatUnit): CombatantRoleClassification = when {
        unit.isAlly && unit.isMegazord -> CombatantRoleClassification("ALLY MEGAZORD", MorphinGold)
        unit.isAlly && unit.isZord -> CombatantRoleClassification("ALLY ZORD", CyberCyan)
        unit.isAlly -> CombatantRoleClassification("ALLY RANGER", DragonEmerald)
        unit.isGiant && unit.enemyVisualTier == EnemyVisualTier.BOSS ->
            CombatantRoleClassification("GIANT BOSS", RangerCrimson)
        unit.isGiant -> CombatantRoleClassification("GIANT KAIJU", RangerCrimson)
        unit.enemyVisualTier == EnemyVisualTier.BOSS ->
            CombatantRoleClassification("BOSS", RangerCrimson)
        unit.enemyVisualTier == EnemyVisualTier.MAJOR_ELITE ->
            CombatantRoleClassification("MAJOR ELITE", MorphinGold)
        unit.enemyVisualTier == EnemyVisualTier.LESSER_ELITE ->
            CombatantRoleClassification("ELITE ENEMY", WarningAmber)
        else -> CombatantRoleClassification("ENEMY", DangerRed)
    }

    /**
     * Separates live [ActiveStatus] entries into Buffs, Debuffs, and Status Effects
     * (DoT / Control / Special afflictions) using authoritative [StatusEffectRegistry].
     */
    fun categorizeEffects(statuses: List<ActiveStatus>): CategorizedCombatEffects {
        val buffs = mutableListOf<ActiveStatus>()
        val debuffs = mutableListOf<ActiveStatus>()
        val statusEffects = mutableListOf<ActiveStatus>()
        statuses.forEach { st ->
            when (StatusEffectRegistry.specFor(st.type).category) {
                StatusEffectCategory.BUFF -> buffs.add(st)
                StatusEffectCategory.DEBUFF -> debuffs.add(st)
                StatusEffectCategory.DOT,
                StatusEffectCategory.CONTROL,
                StatusEffectCategory.SPECIAL -> statusEffects.add(st)
            }
        }
        return CategorizedCombatEffects(
            buffs = buffs,
            debuffs = debuffs,
            statusEffects = statusEffects,
        )
    }
}

internal fun combatHpColor(hpFraction: Float): Color = when {
    hpFraction > 0.50f -> Color(0xFF22C55E)
    hpFraction > 0.20f -> Color(0xFFFACC15)
    else -> Color(0xFFEF4444)
}

internal fun combatHpHighlightColor(hpFraction: Float): Color = when {
    hpFraction > 0.50f -> Color(0xFF86EFAC)
    hpFraction > 0.20f -> Color(0xFFFEF08A)
    else -> Color(0xFFFCA5A5)
}

/**
 * Upgraded high-contrast 90s Arcade HD Pixel health bar with:
 * - Distinct visual hierarchy per [HealthBarVisualTier] (Standard, Elite, Boss, Colossal Zord)
 * - Smooth animated trailing damage-delta bar (amber/white catch-up trail when HP drops)
 * - High-contrast recessed missing-HP trough + crisp pixel ink frame
 * - Shield overlay bar and calibrated gauge ticks
 */
@Composable
fun CombatArcadeHealthBar(
    hpFraction: Float,
    shieldFraction: Float = 0f,
    tier: HealthBarVisualTier = HealthBarVisualTier.STANDARD,
    showBadge: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val safeTarget = hpFraction.coerceIn(0f, 1f)
    val animatedHp by animateFloatAsState(
        targetValue = safeTarget,
        animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing),
        label = "arcadeHpFill",
    )

    // Damage-delta trailing indicator: holds briefly at prior HP before catching down smoothly
    var trailingTarget by remember { mutableFloatStateOf(safeTarget) }
    LaunchedEffect(safeTarget) {
        if (safeTarget < trailingTarget) {
            delay(180L)
            trailingTarget = safeTarget
        } else {
            trailingTarget = safeTarget
        }
    }
    val trailingHp by animateFloatAsState(
        targetValue = trailingTarget,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "arcadeHpDamageTrail",
    )

    val clampedShield = shieldFraction.coerceIn(0f, 1f)
    val fillColor = combatHpColor(animatedHp)
    val highlightColor = combatHpHighlightColor(animatedHp)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (showBadge) {
            Surface(
                color = Color(0xFF05070C),
                border = BorderStroke(
                    width = if (tier == HealthBarVisualTier.BOSS || tier == HealthBarVisualTier.COLOSSAL) 1.1.dp else 0.85.dp,
                    color = tier.badgeBorderColor.copy(alpha = 0.90f),
                ),
                shape = ArcadePixelShapeSmall,
            ) {
                Text(
                    text = tier.badgeText,
                    fontFamily = PixelifySansFamily,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Black,
                    color = tier.badgeBorderColor,
                    modifier = Modifier.padding(horizontal = 3.5.dp, vertical = 0.5.dp),
                )
            }
        }
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(tier.barHeightDp),
        ) {
            val w = size.width
            val h = size.height
            val borderPx = if (tier == HealthBarVisualTier.BOSS || tier == HealthBarVisualTier.COLOSSAL) {
                1.4.dp.toPx()
            } else {
                1.1.dp.toPx()
            }

            // Outer ink-black arcade pixel frame + subtle metallic rim for Boss/Colossal
            drawRect(
                color = Color(0xFF05070C),
                topLeft = Offset.Zero,
                size = Size(w, h),
            )
            if (tier != HealthBarVisualTier.STANDARD) {
                drawRect(
                    color = tier.badgeBorderColor.copy(alpha = 0.42f),
                    topLeft = Offset(0.5f, 0.5f),
                    size = Size((w - 1f).coerceAtLeast(1f), (h - 1f).coerceAtLeast(1f)),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                )
            }

            val trackW = (w - borderPx * 2f).coerceAtLeast(1f)
            val trackH = (h - borderPx * 2f).coerceAtLeast(1f)

            // High-contrast recessed missing-HP track (clear dark crimson-slate trough)
            drawRect(
                color = Color(0xFF1A1E2E),
                topLeft = Offset(borderPx, borderPx),
                size = Size(trackW, trackH),
            )
            drawRect(
                color = Color(0xFF0A0D16),
                topLeft = Offset(borderPx, borderPx),
                size = Size(trackW, (trackH * 0.28f).coerceAtLeast(1f)),
            )

            // Damage-delta white/amber catch-up trail when unit recently lost HP
            if (trailingHp > animatedHp + 0.005f) {
                val trailW = (trackW * trailingHp).coerceAtLeast(2f)
                drawRect(
                    color = Color(0xFFFDE68A).copy(alpha = 0.88f),
                    topLeft = Offset(borderPx, borderPx),
                    size = Size(trailW, trackH),
                )
            }

            // Authoritative live HP fill + crisp upper specular shine
            if (animatedHp > 0f) {
                val fillW = (trackW * animatedHp).coerceAtLeast(2f)
                drawRect(
                    color = fillColor,
                    topLeft = Offset(borderPx, borderPx),
                    size = Size(fillW, trackH),
                )
                drawRect(
                    color = highlightColor.copy(alpha = 0.88f),
                    topLeft = Offset(borderPx, borderPx),
                    size = Size(fillW, (trackH * 0.34f).coerceAtLeast(1.2f)),
                )
            }

            // Active energy barrier / shield overlay along top edge
            if (clampedShield > 0f) {
                val shieldW = (trackW * clampedShield).coerceAtLeast(3f).coerceAtMost(trackW)
                drawRect(
                    color = CyberCyan.copy(alpha = 0.94f),
                    topLeft = Offset(borderPx, borderPx),
                    size = Size(shieldW, (trackH * 0.44f).coerceAtLeast(1.5f)),
                )
            }

            // Calibrated pixel gauge divisions
            val segments = tier.tickCount + 1
            for (i in 1..tier.tickCount) {
                val tx = borderPx + trackW * (i.toFloat() / segments.toFloat())
                val isMajor = segments == 8 && i % 2 == 0
                drawRect(
                    color = Color(0xFF05070C).copy(alpha = if (isMajor) 0.72f else 0.48f),
                    topLeft = Offset(tx - 0.5f, borderPx),
                    size = Size(if (isMajor) 1.4f else 1f, trackH),
                )
            }
        }
    }
}

/**
 * Third, independent contextual HUD panel displayed ONLY while the player presses and holds
 * any combatant on the battlefield (allied Ranger, enemy, elite, boss, individual Zord,
 * or Megazord).
 *
 * Strictly read-only & isolated:
 * - Anchored in a fixed, consistent HUD slot (never follows the finger, never covers the top
 *   Active Ranger & Targeted Enemy HUD bars).
 * - Never changes active Ranger, target enemy, turn, EP, speed, or triggers any combat action.
 * - Automatically updates live from [BattleState] and disappears immediately on release or defeat.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CombatantInspectionPanel(
    unit: CombatUnit?,
    inZordPhase: Boolean,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = unit != null,
        enter = fadeIn(tween(110)) + scaleIn(initialScale = 0.96f, animationSpec = tween(120)),
        exit = fadeOut(tween(90)) + scaleOut(targetScale = 0.97f, animationSpec = tween(90)),
        modifier = modifier,
    ) {
        if (unit != null) {
            val role = remember(unit.id, unit.isAlly, unit.isZord, unit.isMegazord, unit.isGiant, unit.enemyVisualTier) {
                CombatantInspectionResolver.classifyRole(unit)
            }
            val effects = remember(unit.statuses) {
                CombatantInspectionResolver.categorizeEffects(unit.statuses)
            }
            val hpFraction = (unit.hp.toFloat() / unit.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
            val shieldFraction = (unit.barrierShieldHp.toFloat() / unit.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
            val hpColor = combatHpColor(hpFraction)
            val barTier = HealthBarVisualTier.forUnit(unit, inZordPhase)

            Surface(
                color = ArcadeCabinetDark.copy(alpha = 0.95f),
                border = BorderStroke(1.8.dp, role.accentColor.copy(alpha = 0.92f)),
                shape = RoundedCornerShape(12.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("combatant_inspection_panel"),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // Header: Portrait + Name + Role/Faction Classification + Live HP
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        InspectionPortraitThumbnail(unit = unit)

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Text(
                                    text = unit.name.uppercase(),
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .testTag("inspection_panel_name"),
                                )
                                Surface(
                                    color = role.accentColor.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, role.accentColor.copy(alpha = 0.85f)),
                                    shape = ArcadePixelShapeSmall,
                                ) {
                                    Text(
                                        text = role.label,
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 7.5.sp,
                                        lineHeight = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = role.accentColor,
                                        maxLines = 1,
                                        modifier = Modifier
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                            .testTag("inspection_panel_role"),
                                    )
                                }
                                ArchetypeBadgeRow(
                                    profile = unit.archetypeProfile,
                                    compact = true,
                                )
                            }

                            // Live HP Numeric Readout + Shield/Stagger (when live on unit)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "HP ${unit.hp} / ${unit.maxHp}",
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = hpColor,
                                        modifier = Modifier.testTag("inspection_panel_hp_text"),
                                    )
                                    if (unit.barrierShieldHp > 0) {
                                        Text(
                                            text = "SHIELD +${unit.barrierShieldHp}",
                                            fontFamily = PixelifySansFamily,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CyberCyan,
                                            modifier = Modifier.testTag("inspection_panel_shield_text"),
                                        )
                                    }
                                }
                                if (inZordPhase && (unit.isGiant || unit.isZord) && unit.maxStagger > 0) {
                                    Text(
                                        text = if (unit.isStaggered) "STAGGERED" else "STAGGER ${unit.staggerMeter}%",
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (unit.isStaggered) MorphinGold else ArcadeNeonCyan,
                                    )
                                } else {
                                    Text(
                                        text = "HOLD TO INSPECT",
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextSecondary,
                                    )
                                }
                            }

                            CombatArcadeHealthBar(
                                hpFraction = hpFraction,
                                shieldFraction = shieldFraction,
                                tier = barTier,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("inspection_panel_hp_bar"),
                            )
                        }
                    }

                    // Active Buffs, Active Debuffs, & Active Status Effects (strictly live data)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ObsidianVoid.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                    ) {
                        if (effects.isEmpty) {
                            Text(
                                text = "NO ACTIVE BUFFS, DEBUFFS, OR STATUS EFFECTS",
                                fontFamily = PixelifySansFamily,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                modifier = Modifier.testTag("inspection_panel_no_effects"),
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (effects.buffs.isNotEmpty()) {
                                    InspectionEffectGroupRow(
                                        groupLabel = "BUFFS",
                                        labelColor = DragonEmerald,
                                        statuses = effects.buffs,
                                        groupTag = "inspection_panel_buffs",
                                    )
                                }
                                if (effects.debuffs.isNotEmpty()) {
                                    InspectionEffectGroupRow(
                                        groupLabel = "DEBUFFS",
                                        labelColor = DangerRed,
                                        statuses = effects.debuffs,
                                        groupTag = "inspection_panel_debuffs",
                                    )
                                }
                                if (effects.statusEffects.isNotEmpty()) {
                                    InspectionEffectGroupRow(
                                        groupLabel = "STATUS",
                                        labelColor = WarningAmber,
                                        statuses = effects.statusEffects,
                                        groupTag = "inspection_panel_statuses",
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

@Composable
private fun InspectionPortraitThumbnail(unit: CombatUnit) {
    when {
        unit.isZord || unit.isMegazord -> {
            ZordPixelPortraitThumbnail(
                zordId = unit.id,
                zordName = unit.name,
                primaryColor = unit.primaryColor,
                accentColor = unit.accentColor,
                formId = unit.zordFormId,
                size = 46.dp,
            )
        }
        unit.isAlly -> {
            RangerPortraitThumbnail(
                rangerId = unit.id,
                rangerName = unit.name,
                accentColor = unit.primaryColor,
                size = 46.dp,
                suitFormId = unit.suitFormId,
            )
        }
        else -> {
            val portraitKey = unit.codexKey.ifBlank { unit.id }
            Hd2dEnemyPixelPortrait(
                enemyKey = portraitKey,
                enemyName = unit.name,
                accentColor = unit.primaryColor,
                discovered = true,
                size = 46.dp,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InspectionEffectGroupRow(
    groupLabel: String,
    labelColor: Color,
    statuses: List<ActiveStatus>,
    groupTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(groupTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = groupLabel,
            fontFamily = PixelifySansFamily,
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Black,
            color = labelColor,
            maxLines = 1,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.weight(1f),
        ) {
            statuses.forEach { st ->
                val spec = StatusEffectRegistry.specFor(st.type)
                Surface(
                    color = spec.accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(0.9.dp, spec.accentColor.copy(alpha = 0.72f)),
                    shape = ArcadePixelShapeSmall,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        StatusEffectIconBadge(
                            type = st.type,
                            turnsRemaining = st.turnsRemaining,
                            stacks = st.stacks,
                            compact = true,
                        )
                        val stackSuffix = if (st.stacks > 1) " x${st.stacks}" else ""
                        Text(
                            text = "${st.type.label}$stackSuffix (${st.turnsRemaining}T)",
                            fontFamily = PixelifySansFamily,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
