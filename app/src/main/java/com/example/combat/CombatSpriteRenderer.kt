package com.example.combat

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.model.OpponentTier
import com.example.model.StatusEffectType
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.drawHd2dRangerBattleSprite
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Pure helper classifying any [CombatUnit] into a distinct animated sprite archetype
 * so Rangers, Minions, Generals, Boss Overlords, Megazords, and Giant Kaiju all read
 * immediately on the battlefield.
 */
enum class CombatSpriteArchetype {
    RANGER,
    ALLY_MEGAZORD,
    ENEMY_MINION,
    ENEMY_GENERAL,
    ENEMY_BOSS,
    ENEMY_GIANT_KAIJU,
}

fun resolveSpriteArchetype(unit: CombatUnit): CombatSpriteArchetype = when {
    unit.isAlly && unit.isZord -> CombatSpriteArchetype.ALLY_MEGAZORD
    unit.isAlly -> CombatSpriteArchetype.RANGER
    unit.isGiant || unit.isZord || unit.enemyTier == OpponentTier.GIANT_BOSS -> CombatSpriteArchetype.ENEMY_GIANT_KAIJU
    unit.enemyTier == OpponentTier.BOSS -> CombatSpriteArchetype.ENEMY_BOSS
    unit.enemyTier == OpponentTier.MAJOR -> CombatSpriteArchetype.ENEMY_GENERAL
    else -> CombatSpriteArchetype.ENEMY_MINION
}

/**
 * Draws the pulsing floor energy spotlight & subtle vertical beam beneath the currently
 * acting unit so turn ownership is unmistakable at a glance.
 */
fun DrawScope.drawActiveTurnSpotlight(
    center: Offset,
    isAlly: Boolean,
    isGiant: Boolean,
    pulsePhase: Float,
    rotationAngle: Float,
    scale: Float = 1f,
) {
    val s = scale.coerceIn(0.85f, 2.6f)
    val ringColor = if (isAlly) DragonEmerald else RangerCrimson
    val accentColor = if (isAlly) MorphinGold else Color(0xFFFF6E6E)
    val baseRadiusX = (if (isGiant) 64f else 42f) * s
    val baseRadiusY = (if (isGiant) 20f else 13f) * s
    val footY = center.y + (if (isGiant) 56f else 39f) * s

    // Vertical soft spotlight cone behind the unit
    val coneTopY = center.y - (if (isGiant) 92f else 64f) * s
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                ringColor.copy(alpha = 0.07f + pulsePhase * 0.06f),
                ringColor.copy(alpha = 0.20f + pulsePhase * 0.10f),
            ),
            startY = coneTopY,
            endY = footY + 6f * s,
        ),
        topLeft = Offset(center.x - baseRadiusX * 0.82f, coneTopY),
        size = Size(baseRadiusX * 1.64f, (footY + 6f * s) - coneTopY),
    )

    // Soft glowing floor fill
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                ringColor.copy(alpha = 0.42f + pulsePhase * 0.18f),
                accentColor.copy(alpha = 0.14f),
                Color.Transparent,
            ),
            center = Offset(center.x, footY),
            radius = baseRadiusX * 1.2f,
        ),
        topLeft = Offset(center.x - baseRadiusX * 1.2f, footY - baseRadiusY * 1.3f),
        size = Size(baseRadiusX * 2.4f, baseRadiusY * 2.6f),
    )

    // Crisp outer pulsing energy ring
    val expand = 1f + pulsePhase * 0.10f
    drawOval(
        color = accentColor.copy(alpha = 0.88f),
        topLeft = Offset(center.x - baseRadiusX * expand, footY - baseRadiusY * expand),
        size = Size(baseRadiusX * 2f * expand, baseRadiusY * 2f * expand),
        style = Stroke(width = 2.8f * s.coerceAtMost(1.6f)),
    )

    // 4 Orbiting Morphin energy pips around the floor ring
    for (i in 0 until 4) {
        val angle = rotationAngle + i * (PI / 2.0)
        val px = center.x + cos(angle).toFloat() * baseRadiusX * 1.06f
        val py = footY + sin(angle).toFloat() * baseRadiusY * 1.06f
        drawCircle(
            color = Color.White,
            radius = 3.2f * s.coerceAtMost(1.5f),
            center = Offset(px, py),
        )
    }
}

/**
 * Draws an animated golden target-lock floor & aura reticle around the selected enemy target
 * on the background layer so it never obscures the enemy sprite.
 */
fun DrawScope.drawTargetLockReticle(
    center: Offset,
    isGiant: Boolean,
    pulsePhase: Float,
    rotationAngle: Float,
    scale: Float = 1f,
) {
    val s = scale.coerceIn(0.85f, 2.6f)
    val radius = (if (isGiant) 62f else 44f) * s * (0.96f + pulsePhase * 0.08f)
    val targetY = center.y - (if (isGiant) 8f else 5f) * s

    // Outer rotating corner brackets behind target
    drawCircle(
        color = MorphinGold.copy(alpha = 0.42f),
        radius = radius,
        center = Offset(center.x, targetY),
        style = Stroke(width = 2f * s.coerceAtMost(1.5f)),
    )
    for (i in 0 until 4) {
        val baseAngle = rotationAngle * 0.8f + i * (PI / 2.0) + PI / 4.0
        val innerR = radius - 7f * s.coerceAtMost(1.5f)
        val outerR = radius + 6f * s.coerceAtMost(1.5f)
        drawLine(
            color = MorphinGold,
            start = Offset(
                center.x + cos(baseAngle).toFloat() * innerR,
                targetY + sin(baseAngle).toFloat() * innerR,
            ),
            end = Offset(
                center.x + cos(baseAngle).toFloat() * outerR,
                targetY + sin(baseAngle).toFloat() * outerR,
            ),
            strokeWidth = 3.5f * s.coerceAtMost(1.5f),
            cap = StrokeCap.Round,
        )
    }
}

/**
 * Draws an unobtrusive, low-profile floor pedestal HP/EP bar & status gems directly on the
 * tactical floor pad beneath a unit's feet (drawn BEFORE sprites so zero UI ever covers a sprite).
 */
fun DrawScope.drawUnitFloorPedestalBars(
    center: Offset,
    unit: CombatUnit,
    isHighlighted: Boolean,
    highlightColor: Color,
    scale: Float = 1f,
) {
    val s = scale.coerceIn(0.85f, 2.6f)
    val isGiant = unit.isGiant || unit.isZord
    val footY = center.y + (if (isGiant) 56f else 39f) * s
    val barWidth = (if (isGiant) 88f else 58f) * s.coerceIn(0.95f, 1.55f)
    val hpBarHeight = (if (isGiant) 6.5f else 5f) * s.coerceIn(0.95f, 1.35f)
    val epBarHeight = (if (isGiant) 4f else 3f) * s.coerceIn(0.95f, 1.35f)
    val barLeft = center.x - barWidth / 2f
    val barTop = footY + 4f * s.coerceIn(0.9f, 1.3f)

    val hpFraction = (unit.hp.toFloat() / unit.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val epFraction = (unit.ep.toFloat() / unit.maxEp.coerceAtLeast(1)).coerceIn(0f, 1f)

    // Sleek dark chassis backing on the floor pad rim
    val totalHeight = if (unit.isAlly) hpBarHeight + epBarHeight + 3f else hpBarHeight + 2f
    drawRoundRect(
        color = ObsidianVoid.copy(alpha = 0.82f),
        topLeft = Offset(barLeft - 2f, barTop - 1.5f),
        size = Size(barWidth + 4f, totalHeight + 3f),
        cornerRadius = CornerRadius(4f, 4f),
    )
    if (isHighlighted) {
        drawRoundRect(
            color = highlightColor.copy(alpha = 0.90f),
            topLeft = Offset(barLeft - 2f, barTop - 1.5f),
            size = Size(barWidth + 4f, totalHeight + 3f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 1.6f),
        )
    }

    // HP Fill
    val hpColor = when {
        !unit.isAlly -> DangerRed
        hpFraction > 0.45f -> Color(0xFF00E676)
        hpFraction > 0.22f -> MorphinGold
        else -> DangerRed
    }
    drawRoundRect(
        color = Color.White.copy(alpha = 0.14f),
        topLeft = Offset(barLeft, barTop),
        size = Size(barWidth, hpBarHeight),
        cornerRadius = CornerRadius(3f, 3f),
    )
    if (hpFraction > 0f) {
        drawRoundRect(
            color = hpColor,
            topLeft = Offset(barLeft, barTop),
            size = Size(barWidth * hpFraction, hpBarHeight),
            cornerRadius = CornerRadius(3f, 3f),
        )
    }

    // EP Fill for Ally Rangers & Megazord
    if (unit.isAlly) {
        val epTop = barTop + hpBarHeight + 1.5f
        drawRoundRect(
            color = Color.White.copy(alpha = 0.10f),
            topLeft = Offset(barLeft, epTop),
            size = Size(barWidth, epBarHeight),
            cornerRadius = CornerRadius(2f, 2f),
        )
        if (epFraction > 0f) {
            drawRoundRect(
                color = if (unit.isZord) MorphinGold else RangerYellow,
                topLeft = Offset(barLeft, epTop),
                size = Size(barWidth * epFraction, epBarHeight),
                cornerRadius = CornerRadius(2f, 2f),
            )
        }
    }

    // Compact status indicator pips along the floor pedestal edge
    if (unit.statuses.isNotEmpty()) {
        val pipRadius = 3.2f * s.coerceIn(0.95f, 1.3f)
        val pipSpacing = pipRadius * 2.5f
        val statuses = unit.statuses.take(4)
        val startX = center.x - ((statuses.size - 1) * pipSpacing) / 2f
        val pipY = barTop + totalHeight + pipRadius + 2.5f
        statuses.forEachIndexed { idx, st ->
            val pipColor = when (st.type) {
                StatusEffectType.STUN -> MorphinGold
                StatusEffectType.BURN -> Color(0xFFFF7043)
                StatusEffectType.ARMOR_BREAK -> DangerRed
                StatusEffectType.SHIELD -> CyberCyan
                StatusEffectType.SLEEP -> Color(0xFFB388FF)
                StatusEffectType.POISON -> Color(0xFF00E676)
                StatusEffectType.ATK_UP -> MorphinGold
                StatusEffectType.DEF_UP -> DragonEmerald
                StatusEffectType.WEAKEN -> Color(0xFFCE93D8)
            }
            val cx = startX + idx * pipSpacing
            drawCircle(
                color = ObsidianVoid,
                radius = pipRadius + 1.2f,
                center = Offset(cx, pipY),
            )
            drawCircle(
                color = pipColor,
                radius = pipRadius,
                center = Offset(cx, pipY),
            )
        }
    }
}

/**
 * Draws crisp translucent HD-2D pixel-block motion afterimages trailing behind a lunging unit.
 */
fun DrawScope.drawDashAfterimages(
    currentCenter: Offset,
    originCenter: Offset,
    accentColor: Color,
    isGiant: Boolean,
    scale: Float = 1f,
) {
    val dx = currentCenter.x - originCenter.x
    if (kotlin.math.abs(dx) < 12f) return
    val s = scale.coerceIn(0.85f, 2.4f)
    val halfW = (if (isGiant) 30f else 15f) * s
    val halfH = (if (isGiant) 44f else 24f) * s
    for (ghost in 1..3) {
        val frac = ghost / 4f
        val gx = currentCenter.x - dx * frac
        val gy = currentCenter.y - 4f * s
        val alpha = (0.38f - ghost * 0.09f).coerceAtLeast(0.08f)
        drawRect(
            color = accentColor.copy(alpha = alpha),
            topLeft = Offset(gx - halfW, gy - halfH),
            size = Size(halfW * 2f, halfH * 2f),
        )
        drawRect(
            color = Color.White.copy(alpha = alpha * 0.45f),
            topLeft = Offset(gx - halfW * 0.6f, gy - halfH * 0.85f),
            size = Size(halfW * 1.2f, halfH * 0.55f),
        )
    }
}

/**
 * Master entry point drawing any combat unit using its tailored sprite (HD-2D pixel-art
 * Rangers, articulated Villains, Megazords, and Giant Kaiju), idle/attack/hit animation
 * offsets, and active status effect auras.
 */
fun DrawScope.drawArticulatedCombatUnit(
    center: Offset,
    unit: CombatUnit,
    isActing: Boolean,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    scaleMultiplier: Float = 1f,
    rangerPose: Hd2dRangerAnimPose? = null,
) {
    val archetype = resolveSpriteArchetype(unit)
    val isColossal = archetype == CombatSpriteArchetype.ALLY_MEGAZORD || archetype == CombatSpriteArchetype.ENEMY_GIANT_KAIJU
    // Soft ground shadow scaled with unit size so it always sits cleanly beneath the boots
    val shadowW = (if (isColossal) 100f else 62f) * scaleMultiplier
    val shadowH = (if (isColossal) 18f else 13f) * scaleMultiplier.coerceIn(0.85f, 1.8f)
    val shadowY = center.y + (if (isColossal) 54f else 37f) * scaleMultiplier
    drawOval(
        color = Color.Black.copy(alpha = 0.52f),
        topLeft = Offset(center.x - shadowW / 2f, shadowY - shadowH * 0.35f),
        size = Size(shadowW, shadowH),
    )

    when (archetype) {
        CombatSpriteArchetype.RANGER -> drawHd2dRangerBattleSprite(
            center = center,
            rangerId = unit.id,
            isActing = isActing,
            isHit = isHit,
            isAttacking = isAttacking,
            idleWave = idleWave,
            scale = scaleMultiplier,
            pose = rangerPose,
            suitFormId = unit.suitFormId,
        )
        CombatSpriteArchetype.ALLY_MEGAZORD -> drawHeroicMegazord(
            center = center,
            unit = unit,
            isHit = isHit,
            isAttacking = isAttacking,
            idleWave = idleWave,
            scale = scaleMultiplier,
        )
        CombatSpriteArchetype.ENEMY_MINION -> drawVillainMinion(
            center = center,
            unit = unit,
            isHit = isHit,
            isAttacking = isAttacking,
            idleWave = idleWave,
            scale = scaleMultiplier,
        )
        CombatSpriteArchetype.ENEMY_GENERAL -> drawVillainGeneral(
            center = center,
            unit = unit,
            isHit = isHit,
            isAttacking = isAttacking,
            idleWave = idleWave,
            scale = scaleMultiplier,
        )
        CombatSpriteArchetype.ENEMY_BOSS -> drawVillainBossOverlord(
            center = center,
            unit = unit,
            isHit = isHit,
            isAttacking = isAttacking,
            idleWave = idleWave,
            scale = scaleMultiplier,
        )
        CombatSpriteArchetype.ENEMY_GIANT_KAIJU -> drawGiantKaijuBoss(
            center = center,
            unit = unit,
            isHit = isHit,
            isAttacking = isAttacking,
            idleWave = idleWave,
            scale = scaleMultiplier,
        )
    }

    // Impact sparks bursting off a struck fighter
    if (isHit) {
        drawHitImpactSparks(
            center = center,
            isGiant = unit.isGiant || unit.isZord,
            scale = scaleMultiplier,
        )
    }

    // Visual status auras right on the fighter
    drawUnitStatusAuras(
        center = center,
        unit = unit,
        idleWave = idleWave,
        isGiant = unit.isGiant || unit.isZord,
        scale = scaleMultiplier,
    )
}

private fun DrawScope.drawVillainMinion(
    center: Offset,
    unit: CombatUnit,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    scale: Float,
) {
    val s = scale * (if (isHit) 1.07f else 1f)
    val armor = if (isHit) Color.White else unit.primaryColor
    val darkSteel = if (isHit) Color.White else Color(0xFF282C36)
    val bob = cos(idleWave * PI).toFloat() * 3f * s
    val slashOffset = if (isAttacking) -16f * s else 0f

    // Hunched alien trooper legs
    drawLine(
        color = darkSteel,
        start = Offset(center.x - 8f * s, center.y + 8f * s + bob),
        end = Offset(center.x - 16f * s, center.y + 36f * s),
        strokeWidth = 9f * s,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = darkSteel,
        start = Offset(center.x + 10f * s, center.y + 8f * s + bob),
        end = Offset(center.x + 17f * s, center.y + 36f * s),
        strokeWidth = 9f * s,
        cap = StrokeCap.Round,
    )

    // Jagged Armored Torso
    val torso = Path().apply {
        moveTo(center.x - 20f * s, center.y - 16f * s + bob)
        lineTo(center.x + 18f * s, center.y - 19f * s + bob)
        lineTo(center.x + 13f * s, center.y + 12f * s + bob)
        lineTo(center.x - 14f * s, center.y + 12f * s + bob)
        close()
    }
    drawPath(torso, color = armor)
    drawPath(torso, color = ObsidianVoid.copy(alpha = 0.65f), style = Stroke(width = 1.8f * s))

    // Chest Emblem X-Harness
    drawLine(
        color = darkSteel,
        start = Offset(center.x - 14f * s, center.y - 14f * s + bob),
        end = Offset(center.x + 12f * s, center.y + 8f * s + bob),
        strokeWidth = 4f * s,
    )
    drawLine(
        color = darkSteel,
        start = Offset(center.x + 14f * s, center.y - 14f * s + bob),
        end = Offset(center.x - 12f * s, center.y + 8f * s + bob),
        strokeWidth = 4f * s,
    )

    // Spiky Shoulder Plate
    val spike = Path().apply {
        moveTo(center.x + 10f * s, center.y - 18f * s + bob)
        lineTo(center.x + 26f * s, center.y - 28f * s + bob)
        lineTo(center.x + 22f * s, center.y - 8f * s + bob)
        close()
    }
    drawPath(spike, color = darkSteel)

    // Alien Grunt Helmet + Glowing Red Eyes
    val head = Offset(center.x - 4f * s, center.y - 27f * s + bob)
    drawOval(
        color = armor,
        topLeft = Offset(head.x - 13f * s, head.y - 12f * s),
        size = Size(26f * s, 23f * s),
    )
    drawCircle(color = DangerRed, radius = 3.2f * s, center = Offset(head.x - 7f * s, head.y - 2f * s))
    drawCircle(color = DangerRed, radius = 3.2f * s, center = Offset(head.x - 1f * s, head.y - 2f * s))

    // Clawed Blade Arm facing left toward Rangers
    val clawStart = Offset(center.x - 16f * s, center.y - 8f * s + bob)
    val clawEnd = Offset(center.x - 36f * s + slashOffset, center.y - 14f * s + bob)
    drawLine(
        color = darkSteel,
        start = clawStart,
        end = Offset(center.x - 26f * s + slashOffset * 0.5f, center.y - 2f * s + bob),
        strokeWidth = 8f * s,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = Color(0xFFFF7043),
        start = Offset(center.x - 24f * s + slashOffset * 0.5f, center.y - 2f * s + bob),
        end = clawEnd,
        strokeWidth = 5f * s,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawVillainGeneral(
    center: Offset,
    unit: CombatUnit,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    scale: Float,
) {
    val s = scale * 1.12f * (if (isHit) 1.06f else 1f)
    val armor = if (isHit) Color.White else unit.primaryColor
    val trim = if (isHit) Color.White else MorphinGold
    val bob = sin(idleWave * PI).toFloat() * 3f * s
    val swing = if (isAttacking) -22f * s else 0f

    // Sweeping Warlord Wings / Dark Cape
    val wingFlutter = sin(idleWave * 2.0 * PI).toFloat() * 6f * s
    val wing = Path().apply {
        moveTo(center.x + 8f * s, center.y - 16f * s + bob)
        lineTo(center.x + 38f * s, center.y - 34f * s + wingFlutter)
        lineTo(center.x + 32f * s, center.y + 18f * s + wingFlutter * 0.5f)
        lineTo(center.x + 6f * s, center.y + 12f * s + bob)
        close()
    }
    drawPath(wing, color = if (isHit) Color.White else Color(0xFF3A1634).copy(alpha = 0.92f))
    drawPath(wing, color = trim.copy(alpha = 0.7f), style = Stroke(width = 1.6f * s))

    // Heavy Armored Legs
    drawLine(
        color = armor,
        start = Offset(center.x - 8f * s, center.y + 10f * s + bob),
        end = Offset(center.x - 16f * s, center.y + 38f * s),
        strokeWidth = 10f * s,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = armor,
        start = Offset(center.x + 9f * s, center.y + 10f * s + bob),
        end = Offset(center.x + 16f * s, center.y + 38f * s),
        strokeWidth = 10f * s,
        cap = StrokeCap.Round,
    )

    // Imposing Armored Torso + Gold Pauldrons
    drawRoundRect(
        color = armor,
        topLeft = Offset(center.x - 19f * s, center.y - 20f * s + bob),
        size = Size(38f * s, 32f * s),
        cornerRadius = CornerRadius(7f * s, 7f * s),
    )
    drawRoundRect(
        color = trim,
        topLeft = Offset(center.x - 24f * s, center.y - 22f * s + bob),
        size = Size(13f * s, 14f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
    )
    drawRoundRect(
        color = trim,
        topLeft = Offset(center.x + 11f * s, center.y - 22f * s + bob),
        size = Size(13f * s, 14f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
    )
    // Glowing Villain Core
    drawCircle(color = RangerCrimson, radius = 5.5f * s, center = Offset(center.x, center.y - 6f * s + bob))

    // Horned General Helm
    val head = Offset(center.x - 2f * s, center.y - 34f * s + bob)
    drawOval(
        color = trim,
        topLeft = Offset(head.x - 14f * s, head.y - 13f * s),
        size = Size(28f * s, 25f * s),
    )
    // Twin Swept Horns
    val hornL = Path().apply {
        moveTo(head.x - 10f * s, head.y - 8f * s)
        lineTo(head.x - 22f * s, head.y - 24f * s)
        lineTo(head.x - 2f * s, head.y - 12f * s)
        close()
    }
    val hornR = Path().apply {
        moveTo(head.x + 10f * s, head.y - 8f * s)
        lineTo(head.x + 22f * s, head.y - 24f * s)
        lineTo(head.x + 2f * s, head.y - 12f * s)
        close()
    }
    drawPath(hornL, color = Color(0xFF1A1D24))
    drawPath(hornR, color = Color(0xFF1A1D24))
    // Glowing Crimson Visor Slit
    drawRoundRect(
        color = DangerRed,
        topLeft = Offset(head.x - 12f * s, head.y - 4f * s),
        size = Size(16f * s, 5f * s),
        cornerRadius = CornerRadius(2f * s, 2f * s),
    )

    // Heavy Broadsword facing left
    val hand = Offset(center.x - 22f * s + swing * 0.4f, center.y - 2f * s + bob)
    val tip = Offset(hand.x - 26f * s + swing * 0.5f, hand.y - 28f * s)
    drawLine(color = RangerCrimson.copy(alpha = 0.5f), start = hand, end = tip, strokeWidth = 10f * s, cap = StrokeCap.Round)
    drawLine(color = Color(0xFFFFD54F), start = hand, end = tip, strokeWidth = 4.5f * s, cap = StrokeCap.Round)
}

private fun DrawScope.drawVillainBossOverlord(
    center: Offset,
    unit: CombatUnit,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    scale: Float,
) {
    val s = scale * 1.18f * (if (isHit) 1.06f else 1f)
    val hoverY = sin(idleWave * PI).toFloat() * 5.5f * s
    val body = if (isHit) Color.White else unit.primaryColor
    val darkAura = ShadowViolet.copy(alpha = 0.35f)

    // Menacing floating dark energy aura ring behind Boss
    drawCircle(
        color = darkAura,
        radius = 34f * s,
        center = Offset(center.x, center.y - 8f * s + hoverY),
    )
    drawCircle(
        color = RangerCrimson.copy(alpha = 0.65f),
        radius = 36f * s,
        center = Offset(center.x, center.y - 8f * s + hoverY),
        style = Stroke(width = 2.5f * s),
    )

    // Flowing Overlord Robe / Cloak
    val cloak = Path().apply {
        moveTo(center.x - 16f * s, center.y - 18f * s + hoverY)
        lineTo(center.x + 18f * s, center.y - 18f * s + hoverY)
        lineTo(center.x + 26f * s, center.y + 34f * s + hoverY * 0.4f)
        lineTo(center.x - 22f * s, center.y + 34f * s + hoverY * 0.4f)
        close()
    }
    drawPath(cloak, color = body)
    drawPath(cloak, color = Color(0xFF1A0F24), style = Stroke(width = 2f * s))

    // Chrome Rib-Plate Armor Accent (Lord Zedd / Overlord aesthetic)
    for (rib in 0..2) {
        val ry = center.y - 10f * s + rib * 8f * s + hoverY
        drawLine(
            color = Color(0xFFE0E6EE),
            start = Offset(center.x - 13f * s, ry),
            end = Offset(center.x + 13f * s, ry),
            strokeWidth = 3f * s,
            cap = StrokeCap.Round,
        )
    }

    // Crowned Overlord Head + Glowing Visor
    val head = Offset(center.x - 2f * s, center.y - 32f * s + hoverY)
    drawCircle(color = Color(0xFFD5DCE6), radius = 14f * s, center = head)
    val crown = Path().apply {
        moveTo(head.x - 14f * s, head.y - 8f * s)
        lineTo(head.x - 18f * s, head.y - 24f * s)
        lineTo(head.x - 5f * s, head.y - 14f * s)
        lineTo(head.x, head.y - 28f * s)
        lineTo(head.x + 6f * s, head.y - 14f * s)
        lineTo(head.x + 18f * s, head.y - 24f * s)
        lineTo(head.x + 14f * s, head.y - 8f * s)
        close()
    }
    drawPath(crown, color = MorphinGold)
    drawRect(
        color = DangerRed,
        topLeft = Offset(head.x - 12f * s, head.y - 3f * s),
        size = Size(16f * s, 5f * s),
    )

    // Iconic Z-Scepter / Dark Staff
    val staffX = center.x - 26f * s + if (isAttacking) -16f * s else 0f
    drawLine(
        color = Color(0xFFCFD8DC),
        start = Offset(staffX, center.y + 28f * s + hoverY),
        end = Offset(staffX - 4f * s, center.y - 34f * s + hoverY),
        strokeWidth = 4.5f * s,
        cap = StrokeCap.Round,
    )
    drawCircle(
        color = RangerCrimson.copy(alpha = 0.65f),
        radius = 11f * s,
        center = Offset(staffX - 4f * s, center.y - 36f * s + hoverY),
    )
    drawCircle(
        color = MorphinGold,
        radius = 5.5f * s,
        center = Offset(staffX - 4f * s, center.y - 36f * s + hoverY),
    )
}

private fun DrawScope.drawHeroicMegazord(
    center: Offset,
    unit: CombatUnit,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    scale: Float,
) {
    drawDetailedZordById(
        center = center,
        zordId = unit.id,
        primaryColor = unit.primaryColor,
        accentColor = unit.accentColor,
        isHit = isHit,
        isAttacking = isAttacking,
        idleWave = idleWave,
        scale = scale,
    )
}

internal fun DrawScope.drawDetailedZordById(
    center: Offset,
    zordId: String,
    primaryColor: Color,
    accentColor: Color,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    scale: Float,
) {
    val s = scale * (if (isHit) 1.05f else 1f)
    val body = if (isHit) Color.White else primaryColor
    val accent = if (isHit) Color.White else accentColor
    val darkArmor = if (isHit) Color.White else Color(0xFF1A202C)
    val steel = if (isHit) Color.White else Color(0xFFD8E1EC)
    val bob = sin(idleWave * PI).toFloat() * 3.2f * s
    val swing = if (isAttacking) 22f * s else 0f

    // Subtle reactor thruster exhaust glow behind Zord shoulders
    val auraAlpha = 0.22f + idleWave * 0.14f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = auraAlpha), Color.Transparent),
            center = Offset(center.x, center.y - 16f * s + bob),
            radius = 68f * s,
        ),
        radius = 68f * s,
        center = Offset(center.x, center.y - 16f * s + bob),
    )

    // Back-mounted iconic silhouettes per Zord
    when (zordId) {
        "zord_dragonzord" -> {
            // Articulated Drill Tail sweeping behind Dragonzord
            val tailPath = Path().apply {
                moveTo(center.x - 16f * s, center.y + 10f * s + bob)
                lineTo(center.x - 52f * s, center.y + 4f * s + bob)
                lineTo(center.x - 74f * s, center.y - 26f * s + bob)
                lineTo(center.x - 58f * s, center.y - 10f * s + bob)
                lineTo(center.x - 42f * s, center.y + 18f * s + bob)
                close()
            }
            drawPath(tailPath, color = body)
            drawPath(tailPath, color = MorphinGold, style = Stroke(width = 2.2f * s))
            // Metallic drill tip
            val drill = Path().apply {
                moveTo(center.x - 78f * s, center.y - 38f * s + bob)
                lineTo(center.x - 62f * s, center.y - 22f * s + bob)
                lineTo(center.x - 74f * s, center.y - 16f * s + bob)
                close()
            }
            drawPath(drill, color = steel)
        }
        "zord_solaris_titan" -> {
            // Sweeping golden-violet solar train wings
            val leftWing = Path().apply {
                moveTo(center.x - 24f * s, center.y - 24f * s + bob)
                lineTo(center.x - 72f * s, center.y - 54f * s + bob)
                lineTo(center.x - 58f * s, center.y - 4f * s + bob)
                close()
            }
            val rightWing = Path().apply {
                moveTo(center.x + 24f * s, center.y - 24f * s + bob)
                lineTo(center.x + 72f * s, center.y - 54f * s + bob)
                lineTo(center.x + 58f * s, center.y - 4f * s + bob)
                close()
            }
            drawPath(leftWing, color = MorphinGold.copy(alpha = 0.88f))
            drawPath(rightWing, color = MorphinGold.copy(alpha = 0.88f))
            drawPath(leftWing, color = Color.White.copy(alpha = 0.7f), style = Stroke(width = 1.6f * s))
            drawPath(rightWing, color = Color.White.copy(alpha = 0.7f), style = Stroke(width = 1.6f * s))
        }
        "zord_dino_megazord" -> {
            // Twin dorsal shoulder cannons
            drawRoundRect(
                color = darkArmor,
                topLeft = Offset(center.x - 32f * s, center.y - 62f * s + bob),
                size = Size(10f * s, 26f * s),
                cornerRadius = CornerRadius(3f * s, 3f * s),
            )
            drawRoundRect(
                color = darkArmor,
                topLeft = Offset(center.x + 22f * s, center.y - 62f * s + bob),
                size = Size(10f * s, 26f * s),
                cornerRadius = CornerRadius(3f * s, 3f * s),
            )
        }
        "zord_delta_squad" -> {
            // Overhead S.P.D. Patrol Lightbar (Red / Cyan flashing beacons)
            drawRoundRect(
                color = darkArmor,
                topLeft = Offset(center.x - 32f * s, center.y - 74f * s + bob),
                size = Size(64f * s, 10f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s),
            )
            drawCircle(
                color = RangerCrimson.copy(alpha = 0.75f + idleWave * 0.25f),
                radius = 5.5f * s,
                center = Offset(center.x - 20f * s, center.y - 69f * s + bob),
            )
            drawCircle(
                color = CyberCyan.copy(alpha = 1f - idleWave * 0.25f),
                radius = 5.5f * s,
                center = Offset(center.x + 20f * s, center.y - 69f * s + bob),
            )
        }
        "zord_shogun_megazord" -> {
            // Iconic Shogun Megazord golden samurai war-banner & pagoda back frame
            drawRoundRect(
                color = if (isHit) Color.White else Color(0xFF1E222E),
                topLeft = Offset(center.x - 42f * s, center.y - 68f * s + bob),
                size = Size(84f * s, 32f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s),
            )
            drawRect(
                color = MorphinGold,
                topLeft = Offset(center.x - 40f * s, center.y - 66f * s + bob),
                size = Size(80f * s, 5f * s),
            )
        }
        "combo_mega_dragonzord" -> {
            // Combined Dragonzord emerald-gold shoulder harness + dorsal twin cannons
            drawRoundRect(
                color = if (isHit) Color.White else DragonEmerald,
                topLeft = Offset(center.x - 48f * s, center.y - 68f * s + bob),
                size = Size(20f * s, 32f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s),
            )
            drawRoundRect(
                color = if (isHit) Color.White else DragonEmerald,
                topLeft = Offset(center.x + 28f * s, center.y - 68f * s + bob),
                size = Size(20f * s, 32f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s),
            )
            drawRect(color = MorphinGold, topLeft = Offset(center.x - 46f * s, center.y - 64f * s + bob), size = Size(16f * s, 6f * s))
            drawRect(color = MorphinGold, topLeft = Offset(center.x + 30f * s, center.y - 64f * s + bob), size = Size(16f * s, 6f * s))
        }
        "zord_white_falcon", "combo_shogun_megafalconzord" -> {
            // Majestic White & Gold Falconzord Pinions sweeping wide behind the chassis
            val wingSpan = if (zordId == "combo_shogun_megafalconzord") 94f else 86f
            val wingTopY = if (zordId == "combo_shogun_megafalconzord") -76f else -68f
            val leftWing = Path().apply {
                moveTo(center.x - 24f * s, center.y - 28f * s + bob)
                lineTo(center.x - wingSpan * s, center.y + wingTopY * s + bob)
                lineTo(center.x - (wingSpan - 12f) * s, center.y - 18f * s + bob)
                lineTo(center.x - 48f * s, center.y + 4f * s + bob)
                close()
            }
            val rightWing = Path().apply {
                moveTo(center.x + 24f * s, center.y - 28f * s + bob)
                lineTo(center.x + wingSpan * s, center.y + wingTopY * s + bob)
                lineTo(center.x + (wingSpan - 12f) * s, center.y - 18f * s + bob)
                lineTo(center.x + 48f * s, center.y + 4f * s + bob)
                close()
            }
            val wingFill = if (isHit) Color.White else Color(0xFFF8FAFC)
            drawPath(leftWing, color = wingFill)
            drawPath(rightWing, color = wingFill)
            drawPath(leftWing, color = MorphinGold, style = Stroke(width = 2.6f * s))
            drawPath(rightWing, color = MorphinGold, style = Stroke(width = 2.6f * s))
            // Crimson & Gold wingtip missile feather accents
            drawLine(
                color = RangerCrimson,
                start = Offset(center.x - 42f * s, center.y - 34f * s + bob),
                end = Offset(center.x - (wingSpan - 8f) * s, center.y + (wingTopY + 12f) * s + bob),
                strokeWidth = 3.5f * s,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = RangerCrimson,
                start = Offset(center.x + 42f * s, center.y - 34f * s + bob),
                end = Offset(center.x + (wingSpan - 8f) * s, center.y + (wingTopY + 12f) * s + bob),
                strokeWidth = 3.5f * s,
                cap = StrokeCap.Round,
            )
        }
    }

    // Heavy Articulated Zord Legs with Colored Greaves (Dino Megazord = Blue/Yellow, Shogun = Black Frog/Yellow Bear!)
    val leftLegColor = when (zordId) {
        "zord_dino_megazord", "combo_mega_dragonzord" -> RangerBlue
        "zord_delta_squad" -> Color(0xFF1E88E5)
        "zord_shogun_megazord", "combo_shogun_megafalconzord" -> Color(0xFF1E2430) // Black Frog Shogunzord
        "zord_white_falcon" -> Color(0xFFE2E8F0)
        else -> body.copy(alpha = 0.92f)
    }
    val rightLegColor = when (zordId) {
        "zord_dino_megazord", "combo_mega_dragonzord" -> RangerYellow
        "zord_delta_squad" -> RangerYellow
        "zord_shogun_megazord", "combo_shogun_megafalconzord" -> RangerYellow // Yellow Bear Shogunzord
        "zord_white_falcon" -> Color(0xFFE2E8F0)
        else -> body.copy(alpha = 0.92f)
    }
    drawRoundRect(
        color = if (isHit) Color.White else leftLegColor,
        topLeft = Offset(center.x - 31f * s, center.y + 12f * s),
        size = Size(23f * s, 42f * s),
        cornerRadius = CornerRadius(6f * s, 6f * s),
    )
    drawRoundRect(
        color = if (isHit) Color.White else rightLegColor,
        topLeft = Offset(center.x + 8f * s, center.y + 12f * s),
        size = Size(23f * s, 42f * s),
        cornerRadius = CornerRadius(6f * s, 6f * s),
    )
    // Armored Foot Clamps & Knee Caps
    drawRoundRect(color = darkArmor, topLeft = Offset(center.x - 34f * s, center.y + 46f * s), size = Size(28f * s, 10f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(color = darkArmor, topLeft = Offset(center.x + 6f * s, center.y + 46f * s), size = Size(28f * s, 10f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRect(color = accent, topLeft = Offset(center.x - 28f * s, center.y + 20f * s), size = Size(17f * s, 7f * s))
    drawRect(color = accent, topLeft = Offset(center.x + 11f * s, center.y + 20f * s), size = Size(17f * s, 7f * s))

    // Armored Waist & Belt Buckle
    drawRoundRect(
        color = darkArmor,
        topLeft = Offset(center.x - 28f * s, center.y + 2f * s + bob),
        size = Size(56f * s, 13f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
    )
    drawRect(
        color = MorphinGold,
        topLeft = Offset(center.x - 9f * s, center.y + 4f * s + bob),
        size = Size(18f * s, 9f * s),
    )

    // Towering Layered Mecha Torso
    drawRoundRect(
        color = body,
        topLeft = Offset(center.x - 37f * s, center.y - 38f * s + bob),
        size = Size(74f * s, 44f * s),
        cornerRadius = CornerRadius(10f * s, 10f * s),
    )
    drawRoundRect(
        color = ObsidianVoid.copy(alpha = 0.55f),
        topLeft = Offset(center.x - 37f * s, center.y - 38f * s + bob),
        size = Size(74f * s, 44f * s),
        cornerRadius = CornerRadius(10f * s, 10f * s),
        style = Stroke(width = 2.2f * s),
    )

    // Iconic Chest Emblem Plate per Zord
    when (zordId) {
        "zord_dino_megazord" -> {
            // Pink Pterodactyl Chest Plate + Tyrannosaurus Crest
            val pteraChest = Path().apply {
                moveTo(center.x - 26f * s, center.y - 32f * s + bob)
                lineTo(center.x + 26f * s, center.y - 32f * s + bob)
                lineTo(center.x + 16f * s, center.y - 10f * s + bob)
                lineTo(center.x, center.y - 4f * s + bob)
                lineTo(center.x - 16f * s, center.y - 10f * s + bob)
                close()
            }
            drawPath(pteraChest, color = if (isHit) Color.White else Color(0xFFFF4D94))
            drawPath(pteraChest, color = MorphinGold, style = Stroke(width = 2f * s))
        }
        "zord_dragonzord" -> {
            // Gold Armored Chest V-Shield with glowing emerald core
            val vPlate = Path().apply {
                moveTo(center.x - 28f * s, center.y - 34f * s + bob)
                lineTo(center.x, center.y - 6f * s + bob)
                lineTo(center.x + 28f * s, center.y - 34f * s + bob)
                lineTo(center.x + 16f * s, center.y - 34f * s + bob)
                lineTo(center.x, center.y - 18f * s + bob)
                lineTo(center.x - 16f * s, center.y - 34f * s + bob)
                close()
            }
            drawPath(vPlate, color = MorphinGold)
        }
        "zord_thundersaurus" -> {
            // Iconic T-Rex Jaw Crest on chest
            drawRoundRect(
                color = RangerYellow,
                topLeft = Offset(center.x - 22f * s, center.y - 30f * s + bob),
                size = Size(44f * s, 22f * s),
                cornerRadius = CornerRadius(5f * s, 5f * s),
            )
            drawRect(color = darkArmor, topLeft = Offset(center.x - 16f * s, center.y - 24f * s + bob), size = Size(32f * s, 10f * s))
        }
        "zord_delta_squad" -> {
            // S.P.D. Badge Chest Number "1" Shield
            drawRoundRect(
                color = steel,
                topLeft = Offset(center.x - 20f * s, center.y - 31f * s + bob),
                size = Size(40f * s, 26f * s),
                cornerRadius = CornerRadius(5f * s, 5f * s),
            )
            drawRect(color = RangerCrimson, topLeft = Offset(center.x - 4f * s, center.y - 27f * s + bob), size = Size(8f * s, 18f * s))
        }
        "zord_shogun_megazord", "combo_shogun_megafalconzord" -> {
            // Iconic Shogun Megazord crimson-gold samurai breastplate with golden temple kanji seal
            drawRoundRect(
                color = if (isHit) Color.White else Color(0xFFC62828),
                topLeft = Offset(center.x - 28f * s, center.y - 34f * s + bob),
                size = Size(56f * s, 30f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s),
            )
            drawRoundRect(
                color = MorphinGold,
                topLeft = Offset(center.x - 28f * s, center.y - 34f * s + bob),
                size = Size(56f * s, 30f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s),
                style = Stroke(width = 2.6f * s),
            )
            drawRect(color = MorphinGold, topLeft = Offset(center.x - 12f * s, center.y - 26f * s + bob), size = Size(24f * s, 4f * s))
            drawRect(color = MorphinGold, topLeft = Offset(center.x - 3f * s, center.y - 30f * s + bob), size = Size(6f * s, 20f * s))
            if (zordId == "combo_shogun_megafalconzord") {
                // Docked White Falconzord golden chest emblem & wing lock clamps across Shogun breastplate
                val falconCrest = Path().apply {
                    moveTo(center.x - 24f * s, center.y - 32f * s + bob)
                    lineTo(center.x, center.y - 10f * s + bob)
                    lineTo(center.x + 24f * s, center.y - 32f * s + bob)
                    lineTo(center.x + 12f * s, center.y - 32f * s + bob)
                    lineTo(center.x, center.y - 20f * s + bob)
                    lineTo(center.x - 12f * s, center.y - 32f * s + bob)
                    close()
                }
                drawPath(falconCrest, color = Color.White)
                drawPath(falconCrest, color = MorphinGold, style = Stroke(width = 1.8f * s))
            }
        }
        "zord_white_falcon" -> {
            // Aerodynamic White & Gold Falcon breastplate with crimson Ninja Coin core shield
            val falconBreast = Path().apply {
                moveTo(center.x - 28f * s, center.y - 34f * s + bob)
                lineTo(center.x + 28f * s, center.y - 34f * s + bob)
                lineTo(center.x + 18f * s, center.y - 8f * s + bob)
                lineTo(center.x, center.y - 2f * s + bob)
                lineTo(center.x - 18f * s, center.y - 8f * s + bob)
                close()
            }
            drawPath(falconBreast, color = if (isHit) Color.White else Color(0xFFF8FAFC))
            drawPath(falconBreast, color = MorphinGold, style = Stroke(width = 2.4f * s))
            drawRect(color = RangerCrimson, topLeft = Offset(center.x - 14f * s, center.y - 28f * s + bob), size = Size(28f * s, 5f * s))
        }
        "combo_mega_dragonzord" -> {
            // Mega Dragonzord golden Dragon Shield V-plate over Dino chest!
            val dragonChest = Path().apply {
                moveTo(center.x - 32f * s, center.y - 35f * s + bob)
                lineTo(center.x, center.y - 4f * s + bob)
                lineTo(center.x + 32f * s, center.y - 35f * s + bob)
                lineTo(center.x + 18f * s, center.y - 35f * s + bob)
                lineTo(center.x, center.y - 16f * s + bob)
                lineTo(center.x - 18f * s, center.y - 35f * s + bob)
                close()
            }
            drawPath(dragonChest, color = MorphinGold)
            drawPath(dragonChest, color = DragonEmerald, style = Stroke(width = 2f * s))
        }
        else -> {
            // Solaris Knight Runic Sun Crest
            drawCircle(color = ShadowViolet, radius = 15f * s, center = Offset(center.x, center.y - 16f * s + bob))
            drawCircle(color = MorphinGold, radius = 15f * s, center = Offset(center.x, center.y - 16f * s + bob), style = Stroke(width = 2.4f * s))
        }
    }

    // Glowing Reactor Chest Core
    drawCircle(color = accent.copy(alpha = 0.45f), radius = 12f * s, center = Offset(center.x, center.y - 16f * s + bob))
    drawCircle(color = MorphinGold, radius = 7.5f * s, center = Offset(center.x, center.y - 16f * s + bob))
    drawCircle(color = Color.White, radius = 3.5f * s, center = Offset(center.x, center.y - 16f * s + bob))

    // Heavy Pauldrons / Shoulder Armor (Shogun Megazord = White Crane Left + Blue Wolf Right!)
    val leftPauldronColor = when (zordId) {
        "zord_dino_megazord" -> darkArmor
        "combo_mega_dragonzord" -> DragonEmerald
        "zord_thundersaurus" -> RangerBlue
        "zord_shogun_megazord", "combo_shogun_megafalconzord", "zord_white_falcon" -> Color(0xFFF3F6FA)
        else -> accent
    }
    val rightPauldronColor = when (zordId) {
        "zord_dino_megazord" -> darkArmor
        "combo_mega_dragonzord" -> DragonEmerald
        "zord_thundersaurus" -> RangerBlue
        "zord_shogun_megazord", "combo_shogun_megafalconzord" -> RangerBlue
        "zord_white_falcon" -> Color(0xFFF3F6FA)
        else -> accent
    }
    drawRoundRect(
        color = if (isHit) Color.White else leftPauldronColor,
        topLeft = Offset(center.x - 50f * s, center.y - 42f * s + bob),
        size = Size(19f * s, 30f * s),
        cornerRadius = CornerRadius(5f * s, 5f * s),
    )
    drawRoundRect(
        color = if (isHit) Color.White else rightPauldronColor,
        topLeft = Offset(center.x + 31f * s, center.y - 42f * s + bob),
        size = Size(19f * s, 30f * s),
        cornerRadius = CornerRadius(5f * s, 5f * s),
    )
    drawRect(color = MorphinGold, topLeft = Offset(center.x - 48f * s, center.y - 36f * s + bob), size = Size(15f * s, 4f * s))
    drawRect(color = MorphinGold, topLeft = Offset(center.x + 33f * s, center.y - 36f * s + bob), size = Size(15f * s, 4f * s))

    // Distinctive Zord Helmet & Crown
    drawRoundRect(
        color = when (zordId) {
            "zord_dino_megazord", "combo_mega_dragonzord" -> darkArmor
            "zord_shogun_megazord", "combo_shogun_megafalconzord" -> Color(0xFFB71C1C)
            "zord_white_falcon" -> Color(0xFFF8FAFC)
            else -> body
        },
        topLeft = Offset(center.x - 19f * s, center.y - 64f * s + bob),
        size = Size(38f * s, 26f * s),
        cornerRadius = CornerRadius(6f * s, 6f * s),
    )
    // Crown Horns / Samurai Kabuto Crest
    if (zordId == "zord_shogun_megazord" || zordId == "combo_shogun_megafalconzord") {
        // Grand sweeping Golden Samurai Kabuto Crescent Crest (+ Falcon Wing Crown on combined form)
        val kabuto = Path().apply {
            moveTo(center.x - 32f * s, center.y - 80f * s + bob)
            lineTo(center.x - 10f * s, center.y - 64f * s + bob)
            lineTo(center.x, center.y - 76f * s + bob)
            lineTo(center.x + 10f * s, center.y - 64f * s + bob)
            lineTo(center.x + 32f * s, center.y - 80f * s + bob)
            lineTo(center.x + 14f * s, center.y - 58f * s + bob)
            lineTo(center.x - 14f * s, center.y - 58f * s + bob)
            close()
        }
        drawPath(kabuto, color = MorphinGold)
        drawPath(kabuto, color = Color(0xFFFFF59D), style = Stroke(width = 1.6f * s))
        if (zordId == "combo_shogun_megafalconzord") {
            drawCircle(color = Color.White, radius = 5.5f * s, center = Offset(center.x, center.y - 72f * s + bob))
        }
    } else if (zordId == "zord_white_falcon") {
        // Golden Falcon Beak Crest & Swept Wing Visor Crown
        val beakCrest = Path().apply {
            moveTo(center.x - 24f * s, center.y - 76f * s + bob)
            lineTo(center.x, center.y - 62f * s + bob)
            lineTo(center.x + 24f * s, center.y - 76f * s + bob)
            lineTo(center.x + 12f * s, center.y - 58f * s + bob)
            lineTo(center.x, center.y - 52f * s + bob)
            lineTo(center.x - 12f * s, center.y - 58f * s + bob)
            close()
        }
        drawPath(beakCrest, color = MorphinGold)
    } else {
        val leftHorn = Path().apply {
            moveTo(center.x - 14f * s, center.y - 58f * s + bob)
            lineTo(center.x - (if (zordId == "zord_dragonzord") 22f else 28f) * s, center.y - 82f * s + bob)
            lineTo(center.x - 5f * s, center.y - 62f * s + bob)
            close()
        }
        val rightHorn = Path().apply {
            moveTo(center.x + 14f * s, center.y - 58f * s + bob)
            lineTo(center.x + (if (zordId == "zord_dragonzord") 22f else 28f) * s, center.y - 82f * s + bob)
            lineTo(center.x + 5f * s, center.y - 62f * s + bob)
            close()
        }
        drawPath(leftHorn, color = MorphinGold)
        drawPath(rightHorn, color = MorphinGold)
    }
    // Center Forehead Crystal
    drawCircle(
        color = when (zordId) {
            "zord_dragonzord", "zord_shogun_megazord", "combo_shogun_megafalconzord", "zord_white_falcon" -> DangerRed
            "zord_delta_squad" -> CyberCyan
            "combo_mega_dragonzord" -> DragonEmerald
            else -> MorphinGold
        },
        radius = 4f * s,
        center = Offset(center.x, center.y - 60f * s + bob),
    )
    // Visor Eyes
    drawRoundRect(
        color = when (zordId) {
            "zord_dragonzord", "zord_shogun_megazord", "combo_shogun_megafalconzord" -> RangerYellow
            "zord_white_falcon" -> MorphinGold
            else -> CyberCyan
        },
        topLeft = Offset(center.x - 11f * s, center.y - 52f * s + bob),
        size = Size(22f * s, 6.5f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )

    // Left Arm Shield / Stabilizer
    when (zordId) {
        "zord_dino_megazord" -> {
            // Iconic Mastodon Shield
            val shield = Path().apply {
                moveTo(center.x - 58f * s, center.y - 16f * s + bob)
                lineTo(center.x - 36f * s, center.y - 20f * s + bob)
                lineTo(center.x - 38f * s, center.y + 12f * s + bob)
                lineTo(center.x - 50f * s, center.y + 20f * s + bob)
                lineTo(center.x - 62f * s, center.y + 8f * s + bob)
                close()
            }
            drawPath(shield, color = darkArmor)
            drawPath(shield, color = MorphinGold, style = Stroke(width = 2.6f * s))
            drawCircle(color = RangerCrimson, radius = 4.5f * s, center = Offset(center.x - 49f * s, center.y - 2f * s + bob))
        }
        "zord_thundersaurus" -> {
            // Dino Drill Right/Left Arm
            val drillCone = Path().apply {
                moveTo(center.x - 44f * s, center.y - 12f * s + bob)
                lineTo(center.x - 74f * s, center.y - 4f * s + bob)
                lineTo(center.x - 44f * s, center.y + 6f * s + bob)
                close()
            }
            drawPath(drillCone, color = RangerBlue)
            drawPath(drillCone, color = Color.White, style = Stroke(width = 1.8f * s))
        }
        else -> {
            drawRoundRect(
                color = darkArmor,
                topLeft = Offset(center.x - 52f * s, center.y - 12f * s + bob),
                size = Size(14f * s, 26f * s),
                cornerRadius = CornerRadius(5f * s, 5f * s),
            )
        }
    }

    // Right Arm Signature Weapon
    when (zordId) {
        "zord_delta_squad" -> {
            // Twin Delta Judgment Blaster Cannon
            val muzzleStart = Offset(center.x + 38f * s + swing * 0.35f, center.y - 10f * s + bob)
            drawRoundRect(
                color = darkArmor,
                topLeft = Offset(muzzleStart.x, muzzleStart.y - 8f * s),
                size = Size(34f * s, 16f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s),
            )
            drawRect(
                color = CyberCyan,
                topLeft = Offset(muzzleStart.x + 28f * s, muzzleStart.y - 5f * s),
                size = Size(8f * s, 10f * s),
            )
        }
        "zord_dragonzord" -> {
            // Clawed Finger-Missile Gauntlet
            val hand = Offset(center.x + 44f * s + swing * 0.4f, center.y - 8f * s + bob)
            drawCircle(color = darkArmor, radius = 11f * s, center = hand)
            for (finger in -1..1) {
                drawLine(
                    color = MorphinGold,
                    start = Offset(hand.x + 4f * s, hand.y + finger * 5f * s),
                    end = Offset(hand.x + 24f * s + swing * 0.3f, hand.y + finger * 7f * s),
                    strokeWidth = 3.5f * s,
                    cap = StrokeCap.Round,
                )
            }
        }
        "zord_shogun_megazord", "combo_shogun_megafalconzord" -> {
            // Blazing Shogun Fire Saber with crimson-gold flame aura (+ White Falcon wing cannons on combined form)!
            val swordBase = Offset(center.x + 42f * s + swing * 0.4f, center.y - 4f * s + bob)
            val swordTip = Offset(swordBase.x + 36f * s + swing * 0.55f, swordBase.y - 66f * s)
            drawLine(color = Color(0xFFFF5722).copy(alpha = 0.65f), start = swordBase, end = swordTip, strokeWidth = 18f * s, cap = StrokeCap.Round)
            drawLine(color = MorphinGold, start = swordBase, end = swordTip, strokeWidth = 9f * s, cap = StrokeCap.Round)
            drawLine(color = Color.White, start = swordBase, end = swordTip, strokeWidth = 3.2f * s, cap = StrokeCap.Round)
            drawLine(
                color = MorphinGold,
                start = Offset(swordBase.x - 10f * s, swordBase.y + 4f * s),
                end = Offset(swordBase.x + 14f * s, swordBase.y - 6f * s),
                strokeWidth = 7f * s,
                cap = StrokeCap.Round,
            )
        }
        "zord_white_falcon" -> {
            // Dual Wingtip Missile Launcher Gauntlet & Golden Talon
            val hand = Offset(center.x + 42f * s + swing * 0.4f, center.y - 8f * s + bob)
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(hand.x - 4f * s, hand.y - 10f * s),
                size = Size(26f * s, 18f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s),
            )
            drawRect(color = RangerCrimson, topLeft = Offset(hand.x + 16f * s, hand.y - 7f * s), size = Size(8f * s, 5f * s))
            drawRect(color = MorphinGold, topLeft = Offset(hand.x + 16f * s, hand.y + 1f * s), size = Size(8f * s, 5f * s))
        }
        else -> {
            // Giant Energized Power Sword / Solaris Spear / Tyranno Blade
            val swordBase = Offset(center.x + 42f * s + swing * 0.4f, center.y - 4f * s + bob)
            val swordTip = Offset(swordBase.x + 32f * s + swing * 0.5f, swordBase.y - 60f * s)
            drawLine(color = MorphinGold.copy(alpha = 0.55f), start = swordBase, end = swordTip, strokeWidth = 15f * s, cap = StrokeCap.Round)
            drawLine(color = steel, start = swordBase, end = swordTip, strokeWidth = 7f * s, cap = StrokeCap.Round)
            drawLine(color = Color.White, start = swordBase, end = swordTip, strokeWidth = 2.8f * s, cap = StrokeCap.Round)
            // Crossguard
            drawLine(
                color = MorphinGold,
                start = Offset(swordBase.x - 8f * s, swordBase.y + 4f * s),
                end = Offset(swordBase.x + 12f * s, swordBase.y - 6f * s),
                strokeWidth = 6f * s,
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * Live animated Zord showcase preview rendered on a holographic Hangar pedestal
 * for Zord Roster & Inspection cards.
 */
@Composable
fun ZordArtPreview(
    zordId: String,
    zordName: String,
    primaryColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "zordPreview_$zordId")
    val idleWave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "zordPreviewWave",
    )

    Canvas(
        modifier = modifier.semantics {
            contentDescription = "$zordName animated mecha sprite"
        },
    ) {
        val w = size.width
        val h = size.height
        val s = (min(w, h) / 172f).coerceIn(0.45f, 1.35f)
        val center = Offset(w * 0.50f, h * 0.57f)

        // Glowing hangar floor pad
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(accentColor.copy(alpha = 0.36f), Color.Transparent),
                center = Offset(center.x, center.y + 52f * s),
                radius = 66f * s,
            ),
            topLeft = Offset(center.x - 66f * s, center.y + 38f * s),
            size = Size(132f * s, 28f * s),
        )
        drawOval(
            color = accentColor.copy(alpha = 0.72f),
            topLeft = Offset(center.x - 52f * s, center.y + 44f * s),
            size = Size(104f * s, 16f * s),
            style = Stroke(width = 2f * s),
        )

        drawDetailedZordById(
            center = center,
            zordId = zordId,
            primaryColor = primaryColor,
            accentColor = accentColor,
            isHit = false,
            isAttacking = false,
            idleWave = idleWave,
            scale = s,
        )
    }
}

private fun DrawScope.drawGiantKaijuBoss(
    center: Offset,
    unit: CombatUnit,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    scale: Float,
) {
    val s = scale * (if (isHit) 1.05f else 1f)
    val hide = if (isHit) Color.White else unit.primaryColor
    val spikes = if (isHit) Color.White else Color(0xFF1F1629)
    val bob = cos(idleWave * PI).toFloat() * 3.5f * s
    val swipe = if (isAttacking) -22f * s else 0f

    // Jagged Dorsal Spines behind Kaiju
    for (i in 0..2) {
        val spY = center.y - 42f * s + i * 20f * s + bob
        val spine = Path().apply {
            moveTo(center.x + 24f * s, spY)
            lineTo(center.x + 52f * s, spY - 12f * s)
            lineTo(center.x + 28f * s, spY + 14f * s)
            close()
        }
        drawPath(spine, color = RangerCrimson)
    }

    // Massive Kaiju Legs
    drawRoundRect(
        color = spikes,
        topLeft = Offset(center.x - 32f * s, center.y + 12f * s),
        size = Size(24f * s, 42f * s),
        cornerRadius = CornerRadius(8f * s, 8f * s),
    )
    drawRoundRect(
        color = spikes,
        topLeft = Offset(center.x + 8f * s, center.y + 12f * s),
        size = Size(24f * s, 42f * s),
        cornerRadius = CornerRadius(8f * s, 8f * s),
    )

    // Hulking Kaiju Chest
    val bodyPath = Path().apply {
        moveTo(center.x - 42f * s, center.y - 34f * s + bob)
        lineTo(center.x + 38f * s, center.y - 38f * s + bob)
        lineTo(center.x + 30f * s, center.y + 18f * s + bob)
        lineTo(center.x - 30f * s, center.y + 18f * s + bob)
        close()
    }
    drawPath(bodyPath, color = hide)
    drawPath(bodyPath, color = ObsidianVoid, style = Stroke(width = 2.5f * s))

    // Glowing Magma Core
    drawCircle(color = DangerRed.copy(alpha = 0.55f), radius = 16f * s, center = Offset(center.x - 4f * s, center.y - 10f * s + bob))
    drawCircle(color = MorphinGold, radius = 8f * s, center = Offset(center.x - 4f * s, center.y - 10f * s + bob))

    // Monstrous Horned Head
    val head = Offset(center.x - 8f * s, center.y - 52f * s + bob)
    drawOval(
        color = hide,
        topLeft = Offset(head.x - 22f * s, head.y - 18f * s),
        size = Size(44f * s, 32f * s),
    )
    // Glowing Beast Eyes
    drawCircle(color = MorphinGold, radius = 4.5f * s, center = Offset(head.x - 11f * s, head.y - 3f * s))
    drawCircle(color = MorphinGold, radius = 4.5f * s, center = Offset(head.x + 1f * s, head.y - 3f * s))

    // Giant Clawed Fist Swiping Left
    val clawBase = Offset(center.x - 38f * s + swipe * 0.5f, center.y - 4f * s + bob)
    drawCircle(color = spikes, radius = 14f * s, center = clawBase)
    for (c in -1..1) {
        drawLine(
            color = MorphinGold,
            start = Offset(clawBase.x - 8f * s, clawBase.y + c * 6f * s),
            end = Offset(clawBase.x - 26f * s + swipe * 0.4f, clawBase.y + c * 10f * s),
            strokeWidth = 4f * s,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawHitImpactSparks(
    center: Offset,
    isGiant: Boolean,
    scale: Float = 1f,
) {
    val s = scale.coerceIn(0.85f, 2.4f)
    val span = (if (isGiant) 52f else 34f) * s
    for (i in 0 until 6) {
        val angle = (i * 60.0 + 15.0) * (PI / 180.0)
        drawLine(
            color = if (i % 2 == 0) MorphinGold else Color.White,
            start = Offset(
                center.x + cos(angle).toFloat() * (span * 0.35f),
                center.y - 8f * s + sin(angle).toFloat() * (span * 0.35f),
            ),
            end = Offset(
                center.x + cos(angle).toFloat() * span,
                center.y - 8f * s + sin(angle).toFloat() * span,
            ),
            strokeWidth = 3.5f * s.coerceAtMost(1.6f),
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawUnitStatusAuras(
    center: Offset,
    unit: CombatUnit,
    idleWave: Float,
    isGiant: Boolean,
    scale: Float = 1f,
) {
    if (unit.statuses.isEmpty()) return
    val s = scale.coerceIn(0.85f, 2.4f)
    val radius = (if (isGiant) 56f else 36f) * s
    unit.statuses.forEach { status ->
        when (status.type) {
            StatusEffectType.SHIELD -> {
                drawCircle(
                    color = CyberCyan.copy(alpha = 0.20f),
                    radius = radius,
                    center = Offset(center.x, center.y - 6f * s),
                )
                drawCircle(
                    color = CyberCyan.copy(alpha = 0.78f),
                    radius = radius,
                    center = Offset(center.x, center.y - 6f * s),
                    style = Stroke(width = 2.5f * s.coerceAtMost(1.5f)),
                )
            }
            StatusEffectType.BURN -> {
                val emberLift = idleWave * 14f * s
                drawCircle(
                    color = Color(0xFFFF7043).copy(alpha = 0.85f),
                    radius = 4.5f * s.coerceAtMost(1.5f),
                    center = Offset(center.x - 14f * s, center.y - 16f * s - emberLift),
                )
                drawCircle(
                    color = MorphinGold.copy(alpha = 0.85f),
                    radius = 3.5f * s.coerceAtMost(1.5f),
                    center = Offset(center.x + 15f * s, center.y - 8f * s - emberLift * 0.8f),
                )
            }
            StatusEffectType.STUN -> {
                val headY = center.y - (if (isGiant) 82f else 54f) * s
                drawOval(
                    color = MorphinGold.copy(alpha = 0.85f),
                    topLeft = Offset(center.x - 18f * s, headY - 5f * s),
                    size = Size(36f * s, 10f * s),
                    style = Stroke(width = 2.2f * s.coerceAtMost(1.5f)),
                )
                val starAngle = idleWave * 2.0 * PI
                drawCircle(
                    color = Color.White,
                    radius = 4f * s.coerceAtMost(1.5f),
                    center = Offset(
                        center.x + cos(starAngle).toFloat() * 18f * s,
                        headY + sin(starAngle).toFloat() * 5f * s,
                    ),
                )
            }
            StatusEffectType.ARMOR_BREAK -> {
                drawLine(
                    color = DangerRed,
                    start = Offset(center.x - 14f * s, center.y - 16f * s),
                    end = Offset(center.x + 14f * s, center.y + 8f * s),
                    strokeWidth = 2.8f * s.coerceAtMost(1.5f),
                    cap = StrokeCap.Round,
                )
            }
            StatusEffectType.SLEEP -> {
                val drift = idleWave * 16f * s
                val headY = center.y - (if (isGiant) 80f else 52f) * s
                drawCircle(
                    color = Color(0xFFB388FF).copy(alpha = 0.78f),
                    radius = 5.5f * s.coerceAtMost(1.5f),
                    center = Offset(center.x + 8f * s, headY - drift * 0.6f),
                )
                drawCircle(
                    color = Color(0xFFD1C4E9).copy(alpha = 0.65f),
                    radius = 3.5f * s.coerceAtMost(1.5f),
                    center = Offset(center.x + 18f * s, headY - 10f * s - drift),
                )
            }
            StatusEffectType.POISON -> {
                val lift = idleWave * 18f * s
                drawCircle(
                    color = Color(0xFF00E676).copy(alpha = 0.85f),
                    radius = 4.2f * s.coerceAtMost(1.5f),
                    center = Offset(center.x - 12f * s, center.y - 4f * s - lift),
                )
                drawCircle(
                    color = Color(0xFF76FF03).copy(alpha = 0.78f),
                    radius = 3.2f * s.coerceAtMost(1.5f),
                    center = Offset(center.x + 13f * s, center.y + 4f * s - lift * 0.7f),
                )
            }
            StatusEffectType.ATK_UP -> {
                val rise = idleWave * 16f * s
                drawCircle(
                    color = MorphinGold.copy(alpha = 0.24f),
                    radius = radius * 0.88f,
                    center = Offset(center.x, center.y - 6f * s),
                    style = Stroke(width = 2.2f * s.coerceAtMost(1.5f)),
                )
                drawLine(
                    color = MorphinGold.copy(alpha = 0.9f),
                    start = Offset(center.x - 14f * s, center.y + 8f * s - rise),
                    end = Offset(center.x - 14f * s, center.y - 6f * s - rise),
                    strokeWidth = 2.6f * s.coerceAtMost(1.5f),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = RangerCrimson.copy(alpha = 0.85f),
                    start = Offset(center.x + 14f * s, center.y + 4f * s - rise * 0.8f),
                    end = Offset(center.x + 14f * s, center.y - 10f * s - rise * 0.8f),
                    strokeWidth = 2.6f * s.coerceAtMost(1.5f),
                    cap = StrokeCap.Round,
                )
            }
            StatusEffectType.DEF_UP -> {
                drawCircle(
                    color = CyberCyan.copy(alpha = 0.16f),
                    radius = radius * 0.96f,
                    center = Offset(center.x, center.y - 6f * s),
                )
                drawCircle(
                    color = DragonEmerald.copy(alpha = 0.8f),
                    radius = radius * 0.96f,
                    center = Offset(center.x, center.y - 6f * s),
                    style = Stroke(width = 2.2f * s.coerceAtMost(1.5f)),
                )
            }
            StatusEffectType.WEAKEN -> {
                val sink = idleWave * 12f * s
                drawCircle(
                    color = Color(0xFFAB47BC).copy(alpha = 0.22f),
                    radius = radius * 0.86f,
                    center = Offset(center.x, center.y - 4f * s),
                    style = Stroke(width = 2.0f * s.coerceAtMost(1.5f)),
                )
                drawLine(
                    color = Color(0xFFCE93D8).copy(alpha = 0.88f),
                    start = Offset(center.x - 12f * s, center.y - 16f * s + sink),
                    end = Offset(center.x - 12f * s, center.y - 4f * s + sink),
                    strokeWidth = 2.4f * s.coerceAtMost(1.5f),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Color(0xFFCE93D8).copy(alpha = 0.88f),
                    start = Offset(center.x + 12f * s, center.y - 12f * s + sink),
                    end = Offset(center.x + 12f * s, center.y + sink),
                    strokeWidth = 2.4f * s.coerceAtMost(1.5f),
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}
