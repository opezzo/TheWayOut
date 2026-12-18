package com.example.combat

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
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
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.hd2d.ApprovedRangerBitmapStore
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.OptionBEnemyRenderer
import com.example.ui.hd2d.OptionBSpriteBitmapCache
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.RangerAnimationCatalog
import com.example.ui.hd2d.anim.CharacterAnimationStateMachine
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdZordAnimState
import com.example.ui.hd2d.anim.drawHdAnimatedSpriteFrame
import com.example.ui.hd2d.anim.drawHdSpriteVfxCue
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.ui.hd2d.drawApprovedPixelAsset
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
    val isGiant = unit.isGiant || unit.isZord || unit.isMegazord
    val isBossTier = !unit.isAlly && (unit.isGiant || unit.enemyVisualTier == com.example.model.EnemyVisualTier.BOSS)
    val isEliteTier = !unit.isAlly && (
        unit.enemyVisualTier == com.example.model.EnemyVisualTier.MAJOR_ELITE ||
            unit.enemyVisualTier == com.example.model.EnemyVisualTier.LESSER_ELITE
        )
    val isHeavyRanger = com.example.model.AuricConquerorRules.isAuricRanger(unit.id)
    val footY = center.y + (if (isGiant) 56f else 39f) * s
    val baseW = when {
        isGiant -> 92f
        isBossTier -> 74f
        isHeavyRanger -> 72f
        isEliteTier -> 65f
        else -> 58f
    }
    val barWidth = baseW * s.coerceIn(0.95f, 1.55f)
    val hpBarHeight = (if (isGiant || isBossTier) 7.2f else if (isEliteTier) 6.0f else 5.2f) * s.coerceIn(0.95f, 1.35f)
    val epBarHeight = (if (isGiant) 4.2f else 3.2f) * s.coerceIn(0.95f, 1.35f)
    val barLeft = center.x - barWidth / 2f
    val barTop = footY + 4f * s.coerceIn(0.9f, 1.3f)

    val hpFraction = (unit.hp.toFloat() / unit.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val barrierFraction = (unit.barrierShieldHp.toFloat() / unit.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val epFraction = (unit.ep.toFloat() / unit.maxEp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val showStaggerBar = !unit.isAlly && (unit.isGiant || unit.isZord) && unit.maxStagger > 0
    val staggerFraction = (unit.staggerMeter.toFloat() / unit.maxStagger.coerceAtLeast(1)).coerceIn(0f, 1f)

    // Option B 90s Arcade beveled dark chassis plate on the floor pad rim
    val totalHeight = when {
        unit.isAlly -> hpBarHeight + epBarHeight + 3f
        showStaggerBar -> hpBarHeight + epBarHeight + 3f
        else -> hpBarHeight + 2f
    }
    // Outer ink-black pixel outline (#05070C)
    drawRect(
        color = Color(0xFF05070C),
        topLeft = Offset(barLeft - 3f, barTop - 2.5f),
        size = Size(barWidth + 6f, totalHeight + 5f),
    )
    // Inner dark slate cabinet plate (#0A0E17)
    drawRect(
        color = Color(0xFF0A0E17).copy(alpha = 0.96f),
        topLeft = Offset(barLeft - 1.5f, barTop - 1f),
        size = Size(barWidth + 3f, totalHeight + 2f),
    )
    val rimColor = when {
        isHighlighted -> highlightColor.copy(alpha = 0.98f)
        isBossTier -> RangerCrimson.copy(alpha = 0.85f)
        unit.isMegazord || unit.isZord -> MorphinGold.copy(alpha = 0.82f)
        isEliteTier -> MorphinGold.copy(alpha = 0.65f)
        unit.isAlly -> CyberCyan.copy(alpha = 0.52f)
        else -> MorphinGold.copy(alpha = 0.45f)
    }
    drawRect(
        color = rimColor,
        topLeft = Offset(barLeft - 1.5f, barTop - 1f),
        size = Size(barWidth + 3f, totalHeight + 2f),
        style = Stroke(width = if (isHighlighted || isBossTier || isGiant) 1.7f else 1.1f),
    )

    // Pokémon-style color-shifting HP bar for ALL entities (Green >50%, Amber 21%..50%, Red <=20%)
    val hpColor = when {
        hpFraction > 0.50f -> Color(0xFF22C55E)
        hpFraction > 0.20f -> Color(0xFFFACC15)
        else -> Color(0xFFEF4444)
    }
    val hpHighlightColor = when {
        hpFraction > 0.50f -> Color(0xFF86EFAC)
        hpFraction > 0.20f -> Color(0xFFFEF08A)
        else -> Color(0xFFFCA5A5)
    }
    // High-contrast recessed missing-HP trough
    drawRect(
        color = Color(0xFF1A1E2E),
        topLeft = Offset(barLeft, barTop),
        size = Size(barWidth, hpBarHeight),
    )
    drawRect(
        color = Color(0xFF0B0E18),
        topLeft = Offset(barLeft, barTop),
        size = Size(barWidth, (hpBarHeight * 0.28f).coerceAtLeast(1f)),
    )
    if (hpFraction > 0f) {
        val fillWidth = (barWidth * hpFraction).coerceAtLeast(2f)
        drawRect(
            color = hpColor,
            topLeft = Offset(barLeft, barTop),
            size = Size(fillWidth, hpBarHeight),
        )
        // Top 1px arcade specular highlight strip
        drawRect(
            color = hpHighlightColor.copy(alpha = 0.88f),
            topLeft = Offset(barLeft, barTop),
            size = Size(fillWidth, (hpBarHeight * 0.34f).coerceAtLeast(1.2f)),
        )
    }
    // Crisp pixel gauge notches (more granular on Boss / Colossal units)
    val notches = if (isBossTier || isGiant) 7 else 3
    val segments = notches + 1
    for (notch in 1..notches) {
        val nx = barLeft + barWidth * (notch.toFloat() / segments.toFloat())
        drawRect(
            color = Color(0xFF05070C).copy(alpha = 0.62f),
            topLeft = Offset(nx - 0.5f, barTop),
            size = Size(1f, hpBarHeight),
        )
    }
    // Crisp cyan shield barrier overlay when barrierShieldHp > 0
    if (barrierFraction > 0f) {
        val shieldWidth = (barWidth * barrierFraction).coerceAtLeast(4f).coerceAtMost(barWidth)
        drawRect(
            color = CyberCyan.copy(alpha = 0.94f),
            topLeft = Offset(barLeft, barTop),
            size = Size(shieldWidth, (hpBarHeight * 0.42f).coerceAtLeast(2f)),
        )
    }

    // EP / EN Fill for Ally Rangers & Zords, or Stagger Bar for Giant Kaiju Bosses
    if (unit.isAlly) {
        val epTop = barTop + hpBarHeight + 1.5f
        drawRect(
            color = Color(0xFF141B2D),
            topLeft = Offset(barLeft, epTop),
            size = Size(barWidth, epBarHeight),
        )
        if (epFraction > 0f) {
            drawRect(
                color = if (unit.isZord) MorphinGold else RangerYellow,
                topLeft = Offset(barLeft, epTop),
                size = Size(barWidth * epFraction, epBarHeight),
            )
        }
        if (!unit.isZord && unit.ultimateEnergy >= 100) {
            drawCircle(
                color = MorphinGold,
                radius = 3.2f,
                center = Offset(barLeft + barWidth + 4.5f, barTop + totalHeight * 0.5f),
            )
        }
        if (!unit.isZord && (unit.isModeChanged || unit.modeChangeCharge >= 100)) {
            val modeColor = if (unit.isModeChanged) DragonEmerald else CyberCyan
            drawCircle(
                color = ObsidianVoid,
                radius = 4.2f,
                center = Offset(barLeft - 4.5f, barTop + totalHeight * 0.5f),
            )
            drawCircle(
                color = modeColor,
                radius = 3.2f,
                center = Offset(barLeft - 4.5f, barTop + totalHeight * 0.5f),
            )
        }
    } else if (showStaggerBar) {
        val staggerTop = barTop + hpBarHeight + 1.5f
        drawRect(
            color = Color(0xFF141B2D),
            topLeft = Offset(barLeft, staggerTop),
            size = Size(barWidth, epBarHeight),
        )
        if (staggerFraction > 0f || unit.isStaggered) {
            drawRect(
                color = if (unit.isStaggered) MorphinGold else CyberCyan,
                topLeft = Offset(barLeft, staggerTop),
                size = Size(if (unit.isStaggered) barWidth else barWidth * staggerFraction, epBarHeight),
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
 * Master entry point drawing any combat unit using its tailored sprite (HD-2D pixel-art
 * Rangers, articulated Villains, Megazords, and Giant Kaiju) driven by the 12-state
 * [CharacterAnimationStateMachine]. All hit sparks, status indicators, and combat VFX render
 * exclusively through the centralized HD Pixel VFX Framework ([com.example.combat.vfx.HdPixelVfxCanvasRenderer]).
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
    hdRangerAnimState: com.example.ui.hd2d.anim.HdRangerAnimState? = null,
    hdZordAnimState: com.example.ui.hd2d.anim.HdZordAnimState? = null,
    hdEnemyAnimState: com.example.ui.hd2d.anim.HdEnemyAnimState? = null,
    alpha: Float = 1f,
    isBlockingOrParrying: Boolean = false,
    isDodgingOrEvading: Boolean = false,
    attackProgress: Float = idleWave,
    hdStateKeyOverride: String? = null,
) {
    val archetype = resolveSpriteArchetype(unit)
    val isColossal = archetype == CombatSpriteArchetype.ALLY_MEGAZORD || archetype == CombatSpriteArchetype.ENEMY_GIANT_KAIJU
    val isHeavyRanger = com.example.model.AuricConquerorRules.isAuricRanger(unit.id)
    // Soft ground shadow scaled with unit size so it always sits cleanly beneath the boots
    val shadowW = (if (isColossal) 100f else if (isHeavyRanger) 80f else 62f) * scaleMultiplier
    val shadowH = (if (isColossal) 18f else if (isHeavyRanger) 16f else 13f) * scaleMultiplier.coerceIn(0.85f, 1.8f)
    val shadowY = center.y + (if (isColossal) 54f else if (isHeavyRanger) 49f else 39f) * scaleMultiplier
    drawOval(
        color = Color.Black.copy(alpha = 0.52f * alpha),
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
                hdRangerAnimState = hdRangerAnimState,
                alpha = alpha,
                inCombatScene = true,
                isBlockingOrParrying = isBlockingOrParrying,
                isDodgingOrEvading = isDodgingOrEvading,
                attackProgress = attackProgress,
                equippedAlternateWeaponId = unit.equippedAlternateWeaponId.ifBlank { null },
                hdStateKeyOverride = hdStateKeyOverride,
            )
            val altWeaponId = unit.equippedAlternateWeaponId
            val hasDedicatedHandWeaponOverlay =
                unit.id == com.example.ui.hd2d.anim.MmprGreenWeaponOverlay.CLASSIC_MMPR_GREEN_ID &&
                    altWeaponId == com.example.ui.hd2d.anim.MmprGreenWeaponOverlay.MACHINE_DRAGON_DAGGER_ID &&
                    unit.suitFormId.isNullOrBlank()
            if (altWeaponId.isNotBlank() && !hasDedicatedHandWeaponOverlay) {
                val challengeWeapon = com.example.model.GridDungeonChallengeCatalog.challengeWeaponById(altWeaponId)
                val specOpsWeapon = com.example.model.SpecialOpsWeaponCatalog.byId(altWeaponId)
                val weaponScale = if (isHeavyRanger) scaleMultiplier * com.example.model.AuricConquerorRules.RANGER_SCALE_MULTIPLIER else scaleMultiplier
                val px = (3f * weaponScale).coerceAtLeast(2f)
                val pulse = 0.5f + 0.5f * sin(idleWave * 2.0 * PI).toFloat()
                if (challengeWeapon != null) {
                    val aura1 = challengeWeapon.auraStyle.primaryColor
                    val aura2 = challengeWeapon.auraStyle.secondaryColor
                    val weaponX = center.x + (if (isAttacking) 26f else 18f) * weaponScale
                    val weaponY = center.y - 10f * weaponScale
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                aura1.copy(alpha = (if (isAttacking) 0.52f else 0.28f + 0.14f * pulse) * alpha),
                                aura2.copy(alpha = 0.14f * alpha),
                                Color.Transparent,
                            ),
                            center = Offset(weaponX, weaponY),
                            radius = (if (isAttacking) 30f else 22f) * weaponScale,
                        ),
                        radius = (if (isAttacking) 30f else 22f) * weaponScale,
                        center = Offset(weaponX, weaponY),
                    )
                    val offsetPx = (pulse * 5f * weaponScale)
                    drawRect(aura2.copy(alpha = 0.9f * alpha), Offset(weaponX - 6f * weaponScale, weaponY - 12f * weaponScale - offsetPx), Size(px, px))
                    drawRect(aura1.copy(alpha = 0.9f * alpha), Offset(weaponX + 8f * weaponScale, weaponY - 4f * weaponScale + offsetPx), Size(px, px))
                    drawRect(Color.White.copy(alpha = 0.9f * alpha), Offset(weaponX + 2f * weaponScale, weaponY - 16f * weaponScale), Size(px * 0.9f, px * 0.9f))
                } else if (specOpsWeapon != null) {
                    val weaponX = center.x + (if (isAttacking) 26f else 18f) * weaponScale
                    val weaponY = center.y - 10f * weaponScale
                    val obsidianTint = Color(0xFF141821)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                specOpsWeapon.accentColor.copy(alpha = (if (isAttacking) 0.45f else 0.22f + 0.1f * pulse) * alpha),
                                obsidianTint.copy(alpha = 0.26f * alpha),
                                Color.Transparent,
                            ),
                            center = Offset(weaponX, weaponY),
                            radius = (if (isAttacking) 28f else 20f) * weaponScale,
                        ),
                        radius = (if (isAttacking) 28f else 20f) * weaponScale,
                        center = Offset(weaponX, weaponY),
                    )
                    drawRect(Color(0xFF0A0D14).copy(alpha = 0.85f * alpha), Offset(weaponX + 2f * weaponScale, weaponY - 13f * weaponScale), Size(px * 1.4f, px * 3.8f))
                    drawRect(specOpsWeapon.accentColor.copy(alpha = 0.95f * alpha), Offset(weaponX + 2.4f * weaponScale, weaponY - 13f * weaponScale), Size(px * 0.7f, px * 3.2f))
                    if (isAttacking || pulse > 0.55f) {
                        drawRect(specOpsWeapon.secondaryAccentColor.copy(alpha = 0.9f * alpha), Offset(weaponX - 5f * weaponScale, weaponY - 15f * weaponScale), Size(px, px))
                    }
                }
            }
        }
        CombatSpriteArchetype.ALLY_MEGAZORD -> {
            if (unit.isBlackTigerMegazord) {
                val pulse = 0.5f + 0.5f * sin(idleWave * 2.0 * PI).toFloat()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF090B12).copy(alpha = 0.65f * alpha),
                            MorphinGold.copy(alpha = (0.28f + 0.16f * pulse) * alpha),
                            Color.Transparent,
                        ),
                        center = Offset(center.x, center.y - 12f * scaleMultiplier),
                        radius = 78f * scaleMultiplier,
                    ),
                    radius = 78f * scaleMultiplier,
                    center = Offset(center.x, center.y - 12f * scaleMultiplier),
                )
            }
            drawHeroicMegazord(
                center = center,
                unit = unit,
                isHit = isHit,
                isAttacking = isAttacking,
                idleWave = idleWave,
                scale = scaleMultiplier,
                hdZordAnimState = hdZordAnimState,
                alpha = alpha,
            )
            if (unit.isBlackTigerMegazord) {
                val px = (3.5f * scaleMultiplier).coerceAtLeast(2.2f)
                val sparkLift = sin(idleWave * 2.0 * PI).toFloat() * 6f * scaleMultiplier
                drawRect(MorphinGold.copy(alpha = 0.92f * alpha), Offset(center.x - 42f * scaleMultiplier, center.y - 46f * scaleMultiplier - sparkLift), Size(px, px))
                drawRect(RangerCrimson.copy(alpha = 0.88f * alpha), Offset(center.x + 40f * scaleMultiplier, center.y - 34f * scaleMultiplier + sparkLift), Size(px, px))
                drawRect(Color.White.copy(alpha = 0.9f * alpha), Offset(center.x + 44f * scaleMultiplier, center.y - 52f * scaleMultiplier), Size(px, px))
            }
        }
        CombatSpriteArchetype.ENEMY_MINION -> drawVillainMinion(
            center = center,
            unit = unit,
            isHit = isHit,
            isAttacking = isAttacking,
            idleWave = idleWave,
            scale = scaleMultiplier,
            hdEnemyAnimState = hdEnemyAnimState,
            alpha = alpha,
            isBlockingOrParrying = isBlockingOrParrying,
            isDodgingOrEvading = isDodgingOrEvading,
            attackProgress = attackProgress,
        )
        CombatSpriteArchetype.ENEMY_GENERAL -> drawVillainGeneral(
            center = center,
            unit = unit,
            isHit = isHit,
            isAttacking = isAttacking,
            idleWave = idleWave,
            scale = scaleMultiplier,
            hdEnemyAnimState = hdEnemyAnimState,
            alpha = alpha,
            isBlockingOrParrying = isBlockingOrParrying,
            isDodgingOrEvading = isDodgingOrEvading,
            attackProgress = attackProgress,
        )
        CombatSpriteArchetype.ENEMY_BOSS -> drawVillainBossOverlord(
            center = center,
            unit = unit,
            isHit = isHit,
            isAttacking = isAttacking,
            idleWave = idleWave,
            scale = scaleMultiplier,
            hdEnemyAnimState = hdEnemyAnimState,
            alpha = alpha,
            isBlockingOrParrying = isBlockingOrParrying,
            isDodgingOrEvading = isDodgingOrEvading,
            attackProgress = attackProgress,
        )
        CombatSpriteArchetype.ENEMY_GIANT_KAIJU -> drawGiantKaijuBoss(
            center = center,
            unit = unit,
            isHit = isHit,
            isAttacking = isAttacking,
            idleWave = idleWave,
            scale = scaleMultiplier,
            hdZordAnimState = hdZordAnimState,
            hdEnemyAnimState = hdEnemyAnimState,
            alpha = alpha,
        )
    }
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
    hdEnemyAnimState: com.example.ui.hd2d.anim.HdEnemyAnimState? = null,
    alpha: Float = 1f,
    isBlockingOrParrying: Boolean = false,
    isDodgingOrEvading: Boolean = false,
    attackProgress: Float = idleWave,
) {
    val s = scale * tierScale * (if (isHit) 1.05f else 1f)
    val motionArchetype = CharacterAnimationStateMachine.resolveMotionArchetype(
        unitId = unit.id,
        isAlly = false,
        isZord = unit.isZord,
        isGiant = unit.isGiant,
        enemyTier = unit.enemyTier,
    )
    val animState = CharacterAnimationStateMachine.resolveState(
        inCombatScene = true,
        isAlive = unit.isAlive,
        isVictory = false,
        isAttacking = isAttacking,
        isSpecialOrUltimate = isAttacking && isBossVisual,
        isHit = isHit,
        isBlockingOrParrying = isBlockingOrParrying,
        isDodgingOrEvading = isDodgingOrEvading,
        attackProgress = attackProgress,
    )
    val poseSample = CharacterAnimationStateMachine.evaluatePoseSample(
        state = animState,
        archetype = motionArchetype,
        idleWave = idleWave,
        attackProgress = attackProgress,
        activeStatuses = unit.statuses.map { it.type },
    )
    val stepFrame = ((poseSample.mappedSheetPhase * 4f).toInt()).coerceIn(0, 3)
    val spriteSizePx = 94f * s
    val shiftX = poseSample.bodyShiftXPx * 0.72f * s
    val shiftY = poseSample.bodyShiftYPx * 0.68f * s
    val hoverPx = if (isBossVisual) sin(idleWave * PI).toFloat() * 2.2f * s else 0f
    val spriteCenter = Offset(center.x + shiftX, center.y - 4f * s + shiftY - hoverPx)

    // Menacing Option B Arcade Boss / Elite Backlight Halo
    val auraColor = when {
        isDodgingOrEvading -> CyberCyan
        isBlockingOrParrying -> MorphinGold
        isHit -> Color.White
        isBossVisual -> RangerCrimson
        else -> unit.primaryColor
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                auraColor.copy(alpha = (if (isBossVisual) 0.42f else 0.24f) * alpha),
                ShadowViolet.copy(alpha = (if (isBossVisual) 0.16f else 0.06f) * alpha),
                Color.Transparent,
            ),
            center = spriteCenter,
            radius = (if (isBossVisual) 54f else 40f) * s,
        ),
        radius = (if (isBossVisual) 54f else 40f) * s,
        center = spriteCenter,
    )

    // Priority 1: Unified HD Sprite-Sheet Animation Framework (Wave 2-4 Machine Moon Base enemies & bosses)
    val hdEnemyPkg = com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveEnemyPackage(
        enemyId = unit.id,
        enemyName = unit.name,
        codexKey = unit.codexKey,
        machineRole = unit.machineRole,
        isGiant = unit.isGiant,
        cogRole = unit.cogRole,
    )
    if (hdEnemyPkg != null) {
        val resolvedState = hdEnemyAnimState ?: com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveEnemyState(
            isAlive = unit.isAlive,
            isHit = isHit,
            isAttacking = isAttacking,
            isGiant = unit.isGiant,
            isBoss = isBossVisual,
            isExposed = unit.isExposed,
            isStaggered = unit.isStaggered,
            isGuarding = unit.isGuarding || isBlockingOrParrying,
            activeIntentType = unit.activeIntent?.type,
            enemyAnimCue = unit.enemyAnimCue,
        )
        val seq = hdEnemyPkg.sequenceFor(resolvedState)
        val atlasBitmap = com.example.ui.hd2d.anim.HdSpriteAtlasStore.loadAtlas(seq.atlas.drawableRes)
        if (atlasBitmap != null) {
            val samplePhase = if (seq.looping) idleWave else attackProgress
            val sample = com.example.ui.hd2d.anim.HdSpriteAnimController.sampleNormalized(seq, samplePhase)
            val hdSpanPx = 124f * s * hdEnemyPkg.pivot.referenceScale
            val groundCenter = Offset(spriteCenter.x, center.y + 42f * s)
            val enemyFilter = when {
                isHit -> ColorFilter.tint(Color.White.copy(alpha = 0.56f), BlendMode.SrcAtop)
                isBlockingOrParrying || resolvedState == com.example.ui.hd2d.anim.HdEnemyAnimState.GUARD_SHIELD ->
                    ColorFilter.tint(MorphinGold.copy(alpha = 0.22f), BlendMode.SrcAtop)
                else -> null
            }
            drawHdAnimatedSpriteFrame(
                atlasBitmap = atlasBitmap,
                pkg = hdEnemyPkg,
                sample = sample,
                groundCenter = groundCenter,
                drawWidthPx = hdSpanPx,
                drawHeightPx = hdSpanPx,
                alpha = alpha,
                colorFilter = enemyFilter,
            )
            drawHdSpriteVfxCue(
                sample = sample,
                pkg = hdEnemyPkg,
                groundCenter = groundCenter,
                drawWidthPx = hdSpanPx,
                drawHeightPx = hdSpanPx,
                primaryColor = unit.primaryColor,
                accentColor = unit.accentColor,
            )
            return
        }
    }

    val approvedEnemyBitmap = OverhaulPipelineCatalog
        .resolveForEnemy(unit.id, unit.name)
        ?.let { ApprovedRangerBitmapStore.loadDrawable(it.spriteDrawableRes) }

    if (approvedEnemyBitmap != null) {
        val approvedSpanPx = 112f * s
        val footPivot = Offset(spriteCenter.x, center.y + 39f * s)
        if (isDodgingOrEvading) {
            drawApprovedPixelAsset(
                bitmap = approvedEnemyBitmap,
                centerX = spriteCenter.x - 14f * s,
                centerY = spriteCenter.y - 2f * s,
                drawWidthPx = approvedSpanPx,
                drawHeightPx = approvedSpanPx,
                alpha = 0.32f * alpha,
                colorFilter = ColorFilter.tint(CyberCyan.copy(alpha = 0.65f), BlendMode.SrcAtop),
            )
        }
        val enemyFilter = when {
            isHit -> ColorFilter.tint(Color.White.copy(alpha = 0.62f), BlendMode.SrcAtop)
            isBlockingOrParrying -> ColorFilter.tint(MorphinGold.copy(alpha = 0.26f), BlendMode.SrcAtop)
            else -> null
        }
        withTransform({
            rotate(degrees = poseSample.torsoTiltDeg, pivot = footPivot)
            scale(scaleX = poseSample.scaleX, scaleY = poseSample.scaleY, pivot = footPivot)
        }) {
            drawApprovedPixelAsset(
                bitmap = approvedEnemyBitmap,
                centerX = spriteCenter.x,
                centerY = spriteCenter.y - 2f * s,
                drawWidthPx = approvedSpanPx,
                drawHeightPx = approvedSpanPx,
                alpha = alpha,
                colorFilter = enemyFilter,
            )
        }
        return
    }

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

    val footPivot = Offset(spriteCenter.x, center.y + 39f * s)
    withTransform({
        rotate(degrees = poseSample.torsoTiltDeg * 0.6f, pivot = footPivot)
        scale(scaleX = poseSample.scaleX, scaleY = poseSample.scaleY, pivot = footPivot)
    }) {
        drawOptionBPixelBitmap(
            bitmap = bitmap,
            center = spriteCenter,
            drawWidthPx = spriteSizePx,
            drawHeightPx = spriteSizePx,
            alpha = alpha,
        )
    }
}

private fun DrawScope.drawVillainMinion(
    center: Offset,
    unit: CombatUnit,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    scale: Float,
    hdEnemyAnimState: com.example.ui.hd2d.anim.HdEnemyAnimState? = null,
    alpha: Float = 1f,
    isBlockingOrParrying: Boolean = false,
    isDodgingOrEvading: Boolean = false,
    attackProgress: Float = idleWave,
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
        hdEnemyAnimState = hdEnemyAnimState,
        alpha = alpha,
        isBlockingOrParrying = isBlockingOrParrying,
        isDodgingOrEvading = isDodgingOrEvading,
        attackProgress = attackProgress,
    )
}

private fun DrawScope.drawVillainGeneral(
    center: Offset,
    unit: CombatUnit,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    scale: Float,
    hdEnemyAnimState: com.example.ui.hd2d.anim.HdEnemyAnimState? = null,
    alpha: Float = 1f,
    isBlockingOrParrying: Boolean = false,
    isDodgingOrEvading: Boolean = false,
    attackProgress: Float = idleWave,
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
        hdEnemyAnimState = hdEnemyAnimState,
        alpha = alpha,
        isBlockingOrParrying = isBlockingOrParrying,
        isDodgingOrEvading = isDodgingOrEvading,
        attackProgress = attackProgress,
    )
}

private fun DrawScope.drawVillainBossOverlord(
    center: Offset,
    unit: CombatUnit,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    scale: Float,
    hdEnemyAnimState: com.example.ui.hd2d.anim.HdEnemyAnimState? = null,
    alpha: Float = 1f,
    isBlockingOrParrying: Boolean = false,
    isDodgingOrEvading: Boolean = false,
    attackProgress: Float = idleWave,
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
        hdEnemyAnimState = hdEnemyAnimState,
        alpha = alpha,
        isBlockingOrParrying = isBlockingOrParrying,
        isDodgingOrEvading = isDodgingOrEvading,
        attackProgress = attackProgress,
    )
}

private fun DrawScope.drawHeroicMegazord(
    center: Offset,
    unit: CombatUnit,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    scale: Float,
    hdZordAnimState: com.example.ui.hd2d.anim.HdZordAnimState? = null,
    alpha: Float = 1f,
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
        hdZordAnimState = hdZordAnimState,
        alpha = alpha,
        isStaggered = unit.isStaggered,
        isBracing = unit.isBracing,
        isDefeat = !unit.isAlive,
        inCombat = true,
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
    hdZordAnimState: com.example.ui.hd2d.anim.HdZordAnimState? = null,
    alpha: Float = 1f,
    isStaggered: Boolean = false,
    isBracing: Boolean = false,
    isMoving: Boolean = false,
    isVictory: Boolean = false,
    isDefeat: Boolean = false,
    inCombat: Boolean = false,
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
        isStaggered = isStaggered,
        isBracing = isBracing,
        formId = formId,
        hdZordAnimState = hdZordAnimState,
        alpha = alpha,
        isMoving = isMoving,
        isVictory = isVictory,
        isDefeat = isDefeat,
        inCombat = inCombat,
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
    val hdZordPkg = remember(zordId, formId) {
        HdSpriteAnimationRegistry.resolveZordPackage(zordId, formId)
    }
    val hdIdleMs = remember(hdZordPkg) {
        hdZordPkg?.sequenceFor(HdZordAnimState.IDLE_MECHANICAL)?.totalDurationMs?.coerceIn(900, 2200) ?: 1410
    }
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
    val hdIdleWave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(hdIdleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "zordHdPreviewWave",
    )

    val scope = rememberCoroutineScope()
    var flourishActive by remember(zordId, formId) { mutableStateOf(false) }
    var flourishCycleIdx by remember(zordId, formId) { mutableIntStateOf(0) }
    var activeHdFlourishState by remember(zordId, formId) { mutableStateOf<HdZordAnimState?>(null) }
    val flourishAnim = remember(zordId, formId) { Animatable(0f) }
    val interactionSource = remember { MutableInteractionSource() }

    Canvas(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    scope.launch {
                        if (hdZordPkg != null) {
                            val cycle = listOf(
                                HdZordAnimState.DRILL_ATTACK,
                                HdZordAnimState.TAIL_ATTACK,
                                HdZordAnimState.BASIC_ATTACK,
                                HdZordAnimState.SPECIAL_ATTACK,
                                HdZordAnimState.VICTORY,
                            )
                            val nextState = cycle[flourishCycleIdx % cycle.size]
                            flourishCycleIdx++
                            activeHdFlourishState = nextState
                            flourishActive = true
                            flourishAnim.snapTo(0f)
                            val dur = hdZordPkg.sequenceFor(nextState).totalDurationMs
                            flourishAnim.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(durationMillis = dur, easing = LinearEasing),
                            )
                            flourishActive = false
                            activeHdFlourishState = null
                        } else {
                            activeHdFlourishState = null
                            flourishActive = true
                            delay(520)
                            flourishActive = false
                        }
                    }
                },
            )
            .semantics {
                contentDescription = "$zordName animated Option B mecha sprite"
            },
    ) {
        val w = size.width
        val h = size.height
        val s = (min(w, h) / 184f).coerceIn(0.45f, 3.2f)
        val center = Offset(w * 0.50f, h * 0.55f)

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

        val resolvedWave = if (hdZordPkg != null) {
            if (flourishActive) flourishAnim.value else hdIdleWave
        } else {
            idleWave
        }
        val resolvedHdState = if (hdZordPkg != null) {
            activeHdFlourishState ?: HdZordAnimState.IDLE_MECHANICAL
        } else {
            null
        }
        drawDetailedZordById(
            center = center,
            zordId = zordId,
            primaryColor = primaryColor,
            accentColor = accentColor,
            isHit = false,
            isAttacking = flourishActive && activeHdFlourishState != HdZordAnimState.VICTORY,
            idleWave = resolvedWave,
            scale = s,
            formId = formId,
            hdZordAnimState = resolvedHdState,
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
    hdZordAnimState: HdZordAnimState? = null,
    hdEnemyAnimState: com.example.ui.hd2d.anim.HdEnemyAnimState? = null,
    alpha: Float = 1f,
) {
    drawHd2dGiantBossSprite(
        center = center,
        unit = unit,
        isHit = isHit,
        isAttacking = isAttacking,
        idleWave = idleWave,
        scale = scale,
        hdZordAnimState = hdZordAnimState,
        hdEnemyAnimState = hdEnemyAnimState,
        alpha = alpha,
    )
}


