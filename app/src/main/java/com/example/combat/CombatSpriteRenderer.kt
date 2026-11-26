package com.example.combat

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.model.OpponentTier
import com.example.model.StatusEffectRegistry
import com.example.model.StatusEffectType
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.OptionBEnemyRenderer
import com.example.ui.hd2d.OptionBSpriteBitmapCache
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.RangerAnimationCatalog
import com.example.ui.hd2d.drawHd2dGiantBossSprite
import com.example.ui.hd2d.drawHd2dRangerBattleSprite
import com.example.ui.hd2d.drawHd2dZordSprite
import com.example.ui.hd2d.drawOptionBPixelBitmap
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
    val barrierFraction = (unit.barrierShieldHp.toFloat() / unit.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val epFraction = (unit.ep.toFloat() / unit.maxEp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val showStaggerBar = !unit.isAlly && (unit.isGiant || unit.isZord) && unit.maxStagger > 0
    val staggerFraction = (unit.staggerMeter.toFloat() / unit.maxStagger.coerceAtLeast(1)).coerceIn(0f, 1f)

    // Sleek dark chassis backing on the floor pad rim
    val totalHeight = when {
        unit.isAlly -> hpBarHeight + epBarHeight + 3f
        showStaggerBar -> hpBarHeight + epBarHeight + 3f
        else -> hpBarHeight + 2f
    }
    drawRoundRect(
        color = ObsidianVoid.copy(alpha = 0.88f),
        topLeft = Offset(barLeft - 2f, barTop - 1.5f),
        size = Size(barWidth + 4f, totalHeight + 3f),
        cornerRadius = CornerRadius(4f, 4f),
    )
    if (isHighlighted) {
        drawRoundRect(
            color = highlightColor.copy(alpha = 0.92f),
            topLeft = Offset(barLeft - 2f, barTop - 1.5f),
            size = Size(barWidth + 4f, totalHeight + 3f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 1.6f),
        )
    }

    // High-contrast missing HP track + vibrant HP Fill
    val hpColor = when {
        !unit.isAlly -> DangerRed
        hpFraction > 0.45f -> DragonEmerald
        hpFraction > 0.22f -> MorphinGold
        else -> DangerRed
    }
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.70f),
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
    // Crisp cyan shield barrier overlay when barrierShieldHp > 0
    if (barrierFraction > 0f) {
        val shieldWidth = (barWidth * barrierFraction).coerceAtLeast(4f).coerceAtMost(barWidth)
        drawRoundRect(
            color = CyberCyan.copy(alpha = 0.92f),
            topLeft = Offset(barLeft, barTop),
            size = Size(shieldWidth, (hpBarHeight * 0.42f).coerceAtLeast(2f)),
            cornerRadius = CornerRadius(2f, 2f),
        )
    }

    // EP / EN Fill for Ally Rangers & Zords, or Stagger Bar for Giant Kaiju Bosses
    if (unit.isAlly) {
        val epTop = barTop + hpBarHeight + 1.5f
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.55f),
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
        if (!unit.isZord && unit.ultimateEnergy >= 100) {
            drawCircle(
                color = MorphinGold,
                radius = 3.2f,
                center = Offset(barLeft + barWidth + 4.5f, barTop + totalHeight * 0.5f),
            )
        }
    } else if (showStaggerBar) {
        val staggerTop = barTop + hpBarHeight + 1.5f
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.55f),
            topLeft = Offset(barLeft, staggerTop),
            size = Size(barWidth, epBarHeight),
            cornerRadius = CornerRadius(2f, 2f),
        )
        if (staggerFraction > 0f || unit.isStaggered) {
            drawRoundRect(
                color = if (unit.isStaggered) MorphinGold else CyberCyan,
                topLeft = Offset(barLeft, staggerTop),
                size = Size(if (unit.isStaggered) barWidth else barWidth * staggerFraction, epBarHeight),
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
            val pipColor = StatusEffectRegistry.specFor(st.type).accentColor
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
    animCategory: RangerAnimCategory? = null,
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
        CombatSpriteArchetype.RANGER -> {
            val statusReaction = RangerAnimationCatalog.statusVisualReactionFrom(
                unit.statuses.map { it.type },
            )
            drawHd2dRangerBattleSprite(
                center = center,
                rangerId = unit.id,
                isActing = isActing,
                isHit = isHit,
                isAttacking = isAttacking,
                idleWave = idleWave,
                scale = scaleMultiplier,
                pose = rangerPose,
                suitFormId = unit.suitFormId,
                animCategory = animCategory,
                statusReaction = statusReaction,
            )
        }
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

private fun DrawScope.drawOptionBEnemyUnitSprite(
    center: Offset,
    unit: CombatUnit,
    tierScale: Float,
    isBossVisual: Boolean,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    scale: Float,
) {
    val s = scale * tierScale * (if (isHit) 1.06f else 1f)
    val stepFrame = ((idleWave * 4f).toInt()).coerceIn(0, 3)
    val spriteSizePx = 94f * s
    val lungePx = if (isAttacking) -10f * s else 0f
    val hoverPx = if (isBossVisual) sin(idleWave * PI).toFloat() * 3.5f * s else 0f
    val spriteCenter = Offset(center.x + lungePx, center.y - 4f * s - hoverPx)

    // Menacing Option B Arcade Boss / Elite Backlight Halo
    val auraColor = when {
        isHit -> Color.White
        isBossVisual -> RangerCrimson
        else -> unit.primaryColor
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                auraColor.copy(alpha = if (isBossVisual) 0.42f else 0.24f),
                ShadowViolet.copy(alpha = if (isBossVisual) 0.16f else 0.06f),
                Color.Transparent,
            ),
            center = spriteCenter,
            radius = (if (isBossVisual) 54f else 40f) * s,
        ),
        radius = (if (isBossVisual) 54f else 40f) * s,
        center = spriteCenter,
    )

    val cacheKey = buildString(64) {
        append("optB_e96:")
        append(unit.id)
        append(':')
        append(unit.primaryColor.toArgb())
        append(':')
        append(if (isBossVisual) 1 else 0)
        append(':')
        append(if (isHit) 1 else 0)
        append(':')
        append(if (isAttacking) 1 else 0)
        append(':')
        append(stepFrame)
    }

    val bitmap = OptionBSpriteBitmapCache.getOrRender(cacheKey) {
        OptionBEnemyRenderer.renderEnemyBattleCanvas(
            enemyKey = unit.id,
            enemyName = unit.name,
            primaryColor = unit.primaryColor,
            accentColor = unit.accentColor,
            isBoss = isBossVisual,
            isHit = isHit,
            isAttacking = isAttacking,
            stepFrame = stepFrame,
        )
    }

    drawOptionBPixelBitmap(
        bitmap = bitmap,
        center = spriteCenter,
        drawWidthPx = spriteSizePx,
        drawHeightPx = spriteSizePx,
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
    drawOptionBEnemyUnitSprite(
        center = center,
        unit = unit,
        tierScale = 0.98f,
        isBossVisual = false,
        isHit = isHit,
        isAttacking = isAttacking,
        idleWave = idleWave,
        scale = scale,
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
    drawOptionBEnemyUnitSprite(
        center = center,
        unit = unit,
        tierScale = 1.09f,
        isBossVisual = true,
        isHit = isHit,
        isAttacking = isAttacking,
        idleWave = idleWave,
        scale = scale,
    )
}

private fun DrawScope.drawVillainBossOverlord(
    center: Offset,
    unit: CombatUnit,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    scale: Float,
) {
    drawOptionBEnemyUnitSprite(
        center = center,
        unit = unit,
        tierScale = 1.18f,
        isBossVisual = true,
        isHit = isHit,
        isAttacking = isAttacking,
        idleWave = idleWave,
        scale = scale,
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
        formId = unit.zordFormId,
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
    formId: String = "",
) {
    drawHd2dZordSprite(
        center = center,
        zordId = zordId,
        primaryColor = primaryColor,
        accentColor = accentColor,
        isHit = isHit,
        isAttacking = isAttacking,
        idleWave = idleWave,
        scale = scale,
        formId = formId,
    )
}

/**
 * Live animated Zord showcase preview rendered on a holographic Hangar pedestal
 * for Zord Roster, Collection, Combination previews, Events & Battle Tower cards.
 */
@Composable
fun ZordArtPreview(
    zordId: String,
    zordName: String,
    primaryColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
    formId: String = "",
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    remember(context) { com.example.ui.hd2d.ApprovedRangerBitmapStore.init(context) }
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

    val scope = rememberCoroutineScope()
    var flourishActive by remember(zordId, formId) { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    Canvas(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    scope.launch {
                        flourishActive = true
                        delay(520)
                        flourishActive = false
                    }
                },
            )
            .semantics {
                contentDescription = "$zordName animated Option B mecha sprite"
            },
    ) {
        val w = size.width
        val h = size.height
        val s = (min(w, h) / 172f).coerceIn(0.45f, 1.35f)
        val center = Offset(w * 0.50f, h * 0.57f)

        // Glowing hangar floor pad
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(accentColor.copy(alpha = if (flourishActive) 0.55f else 0.36f), Color.Transparent),
                center = Offset(center.x, center.y + 52f * s),
                radius = 66f * s,
            ),
            topLeft = Offset(center.x - 66f * s, center.y + 38f * s),
            size = Size(132f * s, 28f * s),
        )
        drawOval(
            color = accentColor.copy(alpha = if (flourishActive) 0.95f else 0.72f),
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
            isAttacking = flourishActive,
            idleWave = idleWave,
            scale = s,
            formId = formId,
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
    drawHd2dGiantBossSprite(
        center = center,
        unit = unit,
        isHit = isHit,
        isAttacking = isAttacking,
        idleWave = idleWave,
        scale = scale,
    )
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
            StatusEffectType.ACCURACY_DOWN -> {
                drawCircle(
                    color = Color(0xFFFF8A65).copy(alpha = 0.72f),
                    radius = radius * 0.72f,
                    center = Offset(center.x, center.y - 10f * s),
                    style = Stroke(width = 2.0f * s.coerceAtMost(1.5f)),
                )
            }
            StatusEffectType.EVASION_UP -> {
                val shift = (idleWave - 0.5f) * 14f * s
                drawCircle(
                    color = CyberCyan.copy(alpha = 0.45f),
                    radius = radius * 0.90f,
                    center = Offset(center.x + shift, center.y - 6f * s),
                    style = Stroke(width = 1.8f * s.coerceAtMost(1.5f)),
                )
            }
            StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.ENERGY_DRAIN -> {
                val pulse = 0.75f + 0.25f * idleWave
                drawCircle(
                    color = Color(0xFF7C4DFF).copy(alpha = 0.55f * pulse),
                    radius = radius * 0.92f,
                    center = Offset(center.x, center.y - 6f * s),
                    style = Stroke(width = 2.4f * s.coerceAtMost(1.5f)),
                )
            }
            StatusEffectType.GRID_SUPPRESSION, StatusEffectType.MORPH_DISRUPTION, StatusEffectType.COMBAT_LOCKDOWN -> {
                val ringColor = when (status.type) {
                    StatusEffectType.GRID_SUPPRESSION -> DangerRed
                    StatusEffectType.MORPH_DISRUPTION -> Color(0xFFE040FB)
                    else -> Color(0xFFFF5252)
                }
                drawCircle(
                    color = ringColor.copy(alpha = 0.20f),
                    radius = radius * 1.02f,
                    center = Offset(center.x, center.y - 6f * s),
                )
                drawLine(
                    color = ringColor.copy(alpha = 0.85f),
                    start = Offset(center.x - 16f * s, center.y - 18f * s),
                    end = Offset(center.x + 16f * s, center.y + 10f * s),
                    strokeWidth = 2.4f * s.coerceAtMost(1.5f),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = ringColor.copy(alpha = 0.85f),
                    start = Offset(center.x + 16f * s, center.y - 18f * s),
                    end = Offset(center.x - 16f * s, center.y + 10f * s),
                    strokeWidth = 2.4f * s.coerceAtMost(1.5f),
                    cap = StrokeCap.Round,
                )
            }
            StatusEffectType.CORRUPTION -> {
                val lift = idleWave * 16f * s
                drawCircle(
                    color = Color(0xFFAA00FF).copy(alpha = 0.26f),
                    radius = radius * 0.95f,
                    center = Offset(center.x, center.y - 6f * s),
                )
                drawCircle(
                    color = Color(0xFFE040FB).copy(alpha = 0.85f),
                    radius = 4.5f * s.coerceAtMost(1.5f),
                    center = Offset(center.x - 13f * s, center.y - 4f * s - lift),
                )
                drawCircle(
                    color = DangerRed.copy(alpha = 0.80f),
                    radius = 3.8f * s.coerceAtMost(1.5f),
                    center = Offset(center.x + 13f * s, center.y + 2f * s - lift * 0.8f),
                )
            }
        }
    }
}
