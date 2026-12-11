package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.EnvObjectVisualCondition
import com.example.model.PhysicalBattlefieldObject
import com.example.model.PhysicalMachineryArchetype
import com.example.model.PhysicalObjectAnimState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Companion HD Pixel Art machinery part renderers for specialized Machine Moon Base fixtures:
 * - Targeting assemblies & surveillance cameras (Floor 3 / Blue Zeo)
 * - Voltage capacitors & high-tension circuit breakers (Floor 4 / Green Zeo)
 * - Optical emitters & prism relays (Floor 5 / Red Zeo)
 * - Ornate Weapon Pedestals & Floor 6 Zeo Crystal Sanctum Altar
 * - Retro 5-digit CRT Cipher Consoles
 * - Destructible casings, hydraulic bulkheads, ceiling turrets, Clockwork Toy Bombs,
 *   5-symbol Convergence Couplers, Checkpoint Monuments, and Optional Multi-Node Puzzle Arrays.
 */
object MachineMoonBaseMachineryPartsRenderer {

    private val Ink = MachineMoonBasePhysicalEnvRenderer.InkOutline
    private val SteelShadow = MachineMoonBasePhysicalEnvRenderer.SteelShadow
    private val SteelBase = MachineMoonBasePhysicalEnvRenderer.SteelBase
    private val SteelMid = MachineMoonBasePhysicalEnvRenderer.SteelMid
    private val SteelHighlight = MachineMoonBasePhysicalEnvRenderer.SteelHighlight
    private val BrassShadow = MachineMoonBasePhysicalEnvRenderer.BrassShadow
    private val BrassMid = MachineMoonBasePhysicalEnvRenderer.BrassMid
    private val BrassHighlight = MachineMoonBasePhysicalEnvRenderer.BrassHighlight
    private val ZeoBlue = MachineMoonBasePhysicalEnvRenderer.ZeoBlue
    private val ZeoGreen = MachineMoonBasePhysicalEnvRenderer.ZeoGreen
    private val ZeoRed = MachineMoonBasePhysicalEnvRenderer.ZeoRed
    private val ZeoYellow = MachineMoonBasePhysicalEnvRenderer.ZeoYellow
    private val FoundryEmber = MachineMoonBasePhysicalEnvRenderer.FoundryEmber

    fun DrawScope.drawSpecializedMachinery(
        obj: PhysicalBattlefieldObject,
        rect: Rect,
        clockSec: Float,
    ) {
        when (obj.archetype) {
            PhysicalMachineryArchetype.TARGETING_ASSEMBLY -> drawTargetingAssembly(obj, rect, clockSec)
            PhysicalMachineryArchetype.SURVEILLANCE_CAMERA -> drawSurveillanceCamera(obj, rect, clockSec)
            PhysicalMachineryArchetype.VOLTAGE_CAPACITOR -> drawVoltageCapacitor(obj, rect, clockSec)
            PhysicalMachineryArchetype.CIRCUIT_BREAKER -> drawCircuitBreaker(obj, rect, clockSec)
            PhysicalMachineryArchetype.OPTICAL_EMITTER,
            PhysicalMachineryArchetype.PRISM_RELAY,
            -> drawOpticalEmitter(obj, rect, clockSec)
            PhysicalMachineryArchetype.WEAPON_PEDESTAL -> drawWeaponPedestal(obj, rect, clockSec)
            PhysicalMachineryArchetype.ZEO_CRYSTAL_ALTAR -> drawZeoCrystalAltar(obj, rect, clockSec)
            PhysicalMachineryArchetype.RETRO_CRT_CONSOLE -> drawRetroCrtConsole(obj, rect, clockSec)
            PhysicalMachineryArchetype.DESTRUCTIBLE_CASING -> drawDestructibleCasing(obj, rect)
            PhysicalMachineryArchetype.HYDRAULIC_BULKHEAD -> drawHydraulicBulkhead(obj, rect)
            PhysicalMachineryArchetype.CEILING_TURRET -> drawCeilingTurret(obj, rect, clockSec)
            PhysicalMachineryArchetype.CLOCKWORK_BOMB -> drawClockworkBomb(obj, rect, clockSec)
            PhysicalMachineryArchetype.CONVERGENCE_COUPLER -> drawConvergenceCoupler(obj, rect, clockSec)
            PhysicalMachineryArchetype.CHECKPOINT_STATION -> drawCheckpointStation(obj, rect, clockSec)
            PhysicalMachineryArchetype.OPTIONAL_PUZZLE_ARRAY -> drawOptionalPuzzleArray(obj, rect, clockSec)
            else -> Unit
        }
    }

    private fun DrawScope.drawTargetingAssembly(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isActive = obj.animState == PhysicalObjectAnimState.TARGET_TRACKING ||
            obj.visualCondition == EnvObjectVisualCondition.ACTIVE ||
            obj.bossConditionCompleted
        with(MachineMoonBasePhysicalEnvRenderer) {
            drawCelMetalPanel(rect = rect, baseColor = SteelShadow)
        }
        // Articulated gimbal dish with rotating blue optical sensor
        val cx = rect.center.x
        val cy = rect.center.y
        val r = minOf(rect.width, rect.height) * 0.34f
        drawCircle(color = Ink, radius = r + 2f, center = Offset(cx, cy))
        drawCircle(color = SteelMid, radius = r, center = Offset(cx, cy))

        val sweepAngle = if (isActive) sin(clockSec * 2.4f) * 0.65f else 0.15f
        val lensOffset = Offset(cx + sin(sweepAngle) * r * 0.32f, cy + cos(sweepAngle) * r * 0.14f)
        drawCircle(color = Ink, radius = r * 0.50f, center = lensOffset)
        drawCircle(
            color = if (isActive) Color(0xFF60A5FA) else ZeoBlue.copy(alpha = 0.65f),
            radius = r * 0.36f,
            center = lensOffset,
        )
        drawCircle(color = Color.White.copy(alpha = 0.85f), radius = r * 0.12f, center = Offset(lensOffset.x - 2f, lensOffset.y - 2f))

        // Blue Zeo triangle crest on housing top
        drawZeoSymbolGlyph(
            digit = 3,
            cx = rect.center.x,
            cy = rect.top + rect.height * 0.16f,
            radius = minOf(rect.width, rect.height) * 0.12f,
            withMedallionFrame = false,
        )
        // Acquisition laser sightline when actively tracking
        if (isActive) {
            drawLine(
                color = Color(0xFF38BDF8).copy(alpha = 0.55f),
                start = lensOffset,
                end = Offset(lensOffset.x + sin(sweepAngle) * 34f, rect.bottom + 24f),
                strokeWidth = 1.6f,
            )
        }
    }

    private fun DrawScope.drawSurveillanceCamera(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isDisabled = obj.animState == PhysicalObjectAnimState.DESTROYED || obj.animState == PhysicalObjectAnimState.POWERED_OFF
        val body = Rect(rect.left + rect.width * 0.14f, rect.top + rect.height * 0.24f, rect.right - rect.width * 0.14f, rect.bottom - rect.height * 0.20f)
        with(MachineMoonBasePhysicalEnvRenderer) {
            drawCelMetalPanel(rect = body, baseColor = SteelBase, rivets = false)
        }
        val lens = Offset(body.right - 4f, body.center.y)
        drawCircle(color = Ink, radius = 6.5f, center = lens)
        drawCircle(color = if (isDisabled) Color(0xFF374151) else ZeoBlue, radius = 4.2f, center = lens)
        if (!isDisabled) {
            val blink = sin(clockSec * 5f) > 0f
            drawCircle(
                color = if (blink) ZeoRed else Color(0xFF7F1D1D),
                radius = 2.2f,
                center = Offset(body.left + 7f, body.top + 6f),
            )
        }
    }

    private fun DrawScope.drawVoltageCapacitor(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isSurging = obj.animState == PhysicalObjectAnimState.VOLTAGE_SURGING ||
            obj.visualCondition == EnvObjectVisualCondition.ACTIVE ||
            obj.bossConditionCompleted
        val isDestroyed = obj.animState == PhysicalObjectAnimState.DESTROYED

        // Base plinth & upper cap
        val baseRect = Rect(rect.left + 4f, rect.bottom - rect.height * 0.24f, rect.right - 4f, rect.bottom)
        val capRect = Rect(rect.left + 6f, rect.top, rect.right - 6f, rect.top + rect.height * 0.20f)
        with(MachineMoonBasePhysicalEnvRenderer) {
            drawCelMetalPanel(rect = baseRect, rivets = false)
            drawCelMetalPanel(rect = capRect, rivets = false)
        }
        // Glass high-voltage containment tube
        val tube = Rect(rect.left + rect.width * 0.22f, capRect.bottom - 1f, rect.right - rect.width * 0.22f, baseRect.top + 1f)
        drawRect(color = Ink, topLeft = tube.topLeft, size = tube.size)
        drawRect(
            color = when {
                isDestroyed -> Color(0xFF1F2937)
                isSurging -> ZeoGreen.copy(alpha = 0.72f)
                else -> Color(0xFF14532D).copy(alpha = 0.85f)
            },
            topLeft = Offset(tube.left + 2f, tube.top + 2f),
            size = Size((tube.width - 4f).coerceAtLeast(4f), (tube.height - 4f).coerceAtLeast(4f)),
        )
        // Animated electric discharge coil inside glass tube
        if (isSurging && !isDestroyed) {
            val zig = Path().apply {
                moveTo(tube.center.x, tube.top + 2f)
                val step = (tube.height - 4f) / 4f
                for (i in 1..3) {
                    val jitter = sin(clockSec * 14f + i * 2.1f) * (tube.width * 0.30f)
                    lineTo(tube.center.x + jitter, tube.top + 2f + step * i)
                }
                lineTo(tube.center.x, tube.bottom - 2f)
            }
            drawPath(path = zig, color = Color(0xFFBBF7D0), style = Stroke(width = 2.2f))
        }
    }

    private fun DrawScope.drawCircuitBreaker(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isActive = obj.animState == PhysicalObjectAnimState.VOLTAGE_SURGING ||
            obj.visualCondition == EnvObjectVisualCondition.ACTIVE ||
            obj.bossConditionCompleted
        with(MachineMoonBasePhysicalEnvRenderer) {
            drawCelMetalPanel(rect = rect, baseColor = SteelBase)
        }
        // Three vertical breaker knife switches
        for (i in 0 until 3) {
            val bx = rect.left + rect.width * (0.24f + i * 0.26f)
            val topY = rect.top + rect.height * 0.26f
            val botY = rect.bottom - rect.height * 0.24f
            drawLine(color = Ink, start = Offset(bx, topY), end = Offset(bx, botY), strokeWidth = 5f)
            val knobY = if (isActive) topY + 4f else botY - 4f
            drawRect(
                color = if (isActive) ZeoGreen else Color(0xFF64748B),
                topLeft = Offset(bx - 4f, knobY - 3f),
                size = Size(8f, 6f),
            )
        }
        if (isActive && sin(clockSec * 12f) > 0.3f) {
            drawCircle(color = Color(0xFF86EFAC), radius = 3.2f, center = Offset(rect.center.x, rect.top + 7f))
        }
    }

    private fun DrawScope.drawOpticalEmitter(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isSynced = obj.animState == PhysicalObjectAnimState.OPTICAL_SYNCING ||
            obj.visualCondition == EnvObjectVisualCondition.ACTIVE ||
            obj.bossConditionCompleted
        // Pedestal base
        val base = Rect(rect.left + rect.width * 0.14f, rect.bottom - rect.height * 0.28f, rect.right - rect.width * 0.14f, rect.bottom)
        with(MachineMoonBasePhysicalEnvRenderer) {
            drawCelMetalPanel(rect = base, baseColor = SteelShadow, rivets = false)
        }
        // Faceted optical prism crystal
        val cx = rect.center.x
        val cy = rect.top + rect.height * 0.42f
        val pw = rect.width * 0.32f
        val ph = rect.height * 0.34f
        val prism = Path().apply {
            moveTo(cx, cy - ph)
            lineTo(cx + pw, cy)
            lineTo(cx, cy + ph)
            lineTo(cx - pw, cy)
            close()
        }
        val glow = if (isSynced) 0.78f + 0.22f * sin(clockSec * 5f) else 0.45f
        drawPath(
            path = prism,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFCA5A5).copy(alpha = glow), ZeoRed.copy(alpha = glow), Color(0xFF7F1D1D)),
                startY = cy - ph,
                endY = cy + ph,
            ),
        )
        drawPath(path = prism, color = Ink, style = Stroke(width = 2.2f))
        if (isSynced) {
            // Rotating optical alignment ring
            drawCircle(
                color = Color(0xFFFCA5A5).copy(alpha = 0.75f),
                radius = pw * 1.18f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.6f),
            )
            drawZeoSymbolGlyph(digit = 5, cx = cx, cy = cy, radius = pw * 0.46f, withMedallionFrame = false)
        }
    }

    private fun DrawScope.drawWeaponPedestal(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isLit = obj.showsGoldZeoCrest || obj.visualCondition == EnvObjectVisualCondition.PEDESTAL_RESONATING
        // Ornate stepped metallic stanchion / plinth
        val step1 = Rect(rect.left + 2f, rect.bottom - rect.height * 0.22f, rect.right - 2f, rect.bottom)
        val column = Rect(rect.left + rect.width * 0.24f, rect.top + rect.height * 0.36f, rect.right - rect.width * 0.24f, step1.top + 1f)
        val cradle = Rect(rect.left + rect.width * 0.12f, rect.top + rect.height * 0.22f, rect.right - rect.width * 0.12f, column.top + 3f)

        with(MachineMoonBasePhysicalEnvRenderer) {
            drawCelMetalPanel(
                rect = step1,
                baseColor = if (isLit) BrassMid else SteelShadow,
                highlightColor = if (isLit) BrassHighlight else SteelHighlight,
                rivets = false,
            )
            drawCelMetalPanel(
                rect = column,
                baseColor = if (isLit) BrassShadow else SteelBase,
                highlightColor = if (isLit) BrassHighlight else SteelHighlight,
                rivets = false,
            )
            drawCelMetalPanel(
                rect = cradle,
                baseColor = if (isLit) BrassMid else SteelMid,
                highlightColor = if (isLit) BrassHighlight else SteelHighlight,
                rivets = false,
            )
        }
        // Recessed weapon-cradle glow & placed golden relic silhouette ONLY when activated!
        if (isLit) {
            val pulse = 0.72f + 0.28f * sin(clockSec * 3.5f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(BrassHighlight.copy(alpha = 0.65f * pulse), Color.Transparent),
                    center = Offset(rect.center.x, cradle.top - 4f),
                    radius = rect.width * 0.68f,
                ),
                radius = rect.width * 0.68f,
                center = Offset(rect.center.x, cradle.top - 4f),
            )
            // Mounted golden Zeo weapon gleam above cradle
            drawLine(
                color = BrassHighlight,
                start = Offset(rect.left + rect.width * 0.22f, cradle.top - 4f),
                end = Offset(rect.right - rect.width * 0.22f, cradle.top - 10f),
                strokeWidth = 4.2f,
                cap = StrokeCap.Round,
            )
            drawGoldZeoCrestGlyph(
                cx = rect.center.x,
                cy = column.center.y,
                radius = minOf(column.width, column.height) * 0.36f,
                withMedallionFrame = false,
            )
        }
    }

    private fun DrawScope.drawZeoCrystalAltar(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val unlocked = obj.showsGoldZeoCrest || obj.visualCondition == EnvObjectVisualCondition.PEDESTAL_RESONATING
        // Grand circular tiered dais
        val baseRect = Rect(rect.left, rect.bottom - rect.height * 0.28f, rect.right, rect.bottom)
        with(MachineMoonBasePhysicalEnvRenderer) {
            drawCelMetalPanel(
                rect = baseRect,
                baseColor = if (unlocked) BrassMid else SteelShadow,
                highlightColor = if (unlocked) BrassHighlight else SteelHighlight,
                rivets = false,
            )
        }
        val medallionCenter = Offset(rect.center.x, rect.top + rect.height * 0.42f)
        val medallionR = minOf(rect.width, rect.height) * 0.36f
        if (unlocked) {
            val pulse = 0.7f + 0.3f * sin(clockSec * 3f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(BrassHighlight.copy(alpha = 0.55f * pulse), Color.Transparent),
                    center = medallionCenter,
                    radius = medallionR * 1.6f,
                ),
                radius = medallionR * 1.6f,
                center = medallionCenter,
            )
        }
        drawZeoCrystalInsigniaGlyph(
            cx = medallionCenter.x,
            cy = medallionCenter.y,
            radius = medallionR,
            unlocked = unlocked,
        )
    }

    private fun DrawScope.drawRetroCrtConsole(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isSolved = obj.visualCondition == EnvObjectVisualCondition.ACTIVE
        // Angled console pedestal + chunky retro CRT bezel
        val pedestal = Rect(rect.left + rect.width * 0.16f, rect.bottom - rect.height * 0.30f, rect.right - rect.width * 0.16f, rect.bottom)
        val bezel = Rect(rect.left + 2f, rect.top, rect.right - 2f, pedestal.top + 3f)
        with(MachineMoonBasePhysicalEnvRenderer) {
            drawCelMetalPanel(rect = pedestal, baseColor = SteelShadow, rivets = false)
            drawCelMetalPanel(rect = bezel, baseColor = Color(0xFF2D3748), rivets = true)
        }
        val crt = Rect(bezel.left + 6f, bezel.top + 6f, bezel.right - 6f, bezel.bottom - 10f)
        drawRoundRect(color = Color(0xFF071A18), topLeft = crt.topLeft, size = crt.size, cornerRadius = CornerRadius(3f, 3f))
        val phosphor = if (isSolved) ZeoGreen else Color(0xFF38BDF8)
        // Five Zeo phosphor slot pips across the retro terminal screen
        for (i in 0 until 5) {
            val sx = crt.left + crt.width * (0.14f + i * 0.18f)
            val glow = if (isSolved) 0.92f else 0.45f + 0.35f * sin(clockSec * 3.5f + i)
            drawRect(
                color = phosphor.copy(alpha = glow),
                topLeft = Offset(sx - 2f, crt.center.y - 3.5f),
                size = Size(4f, 7f),
            )
        }
        drawRoundRect(color = Ink, topLeft = crt.topLeft, size = crt.size, cornerRadius = CornerRadius(3f, 3f), style = Stroke(width = 1.6f))
    }

    private fun DrawScope.drawDestructibleCasing(obj: PhysicalBattlefieldObject, rect: Rect) {
        val isDestroyed = obj.animState == PhysicalObjectAnimState.DESTROYED
        if (isDestroyed) {
            // Shattered blast casing rubble on floor
            drawRect(color = Color(0xFF1F2937).copy(alpha = 0.65f), topLeft = Offset(rect.left + 4f, rect.bottom - 10f), size = Size(rect.width - 8f, 10f))
            drawLine(color = Ink, start = Offset(rect.left + 6f, rect.bottom - 9f), end = Offset(rect.right - 6f, rect.bottom - 3f), strokeWidth = 2f)
            return
        }
        with(MachineMoonBasePhysicalEnvRenderer) {
            drawCelMetalPanel(rect = rect, baseColor = Color(0xFF3F4756), highlightColor = BrassHighlight.copy(alpha = 0.6f))
        }
        // Diagonal industrial caution brace
        drawLine(
            color = BrassMid.copy(alpha = 0.85f),
            start = Offset(rect.left + 5f, rect.top + 5f),
            end = Offset(rect.right - 5f, rect.bottom - 5f),
            strokeWidth = 3f,
        )
        // Progressive structural crack lines when damaged
        if (obj.hpFraction < 0.75f || obj.animState == PhysicalObjectAnimState.DAMAGED) {
            drawLine(
                color = Ink,
                start = Offset(rect.right - 6f, rect.top + 6f),
                end = Offset(rect.center.x, rect.center.y),
                strokeWidth = 2.4f,
            )
            drawLine(
                color = FoundryEmber,
                start = Offset(rect.center.x, rect.center.y),
                end = Offset(rect.left + 8f, rect.bottom - 8f),
                strokeWidth = 1.8f,
            )
        }
    }

    private fun DrawScope.drawHydraulicBulkhead(obj: PhysicalBattlefieldObject, rect: Rect) {
        val isOpen = obj.visualCondition == EnvObjectVisualCondition.UNLOCKED || obj.animState == PhysicalObjectAnimState.PANEL_OPENING
        with(MachineMoonBasePhysicalEnvRenderer) {
            drawCelMetalPanel(rect = rect, baseColor = SteelShadow)
        }
        if (isOpen) {
            drawRect(
                color = Color(0xFF090D16),
                topLeft = Offset(rect.left + rect.width * 0.22f, rect.top + 5f),
                size = Size(rect.width * 0.56f, rect.height - 10f),
            )
        } else {
            // Interlocking center hydraulic blast seam + heavy piston lock
            drawLine(color = Ink, start = Offset(rect.center.x, rect.top + 3f), end = Offset(rect.center.x, rect.bottom - 3f), strokeWidth = 3f)
            drawCircle(color = FoundryEmber, radius = 4f, center = rect.center)
        }
    }

    private fun DrawScope.drawCeilingTurret(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isDestroyed = obj.animState == PhysicalObjectAnimState.DESTROYED
        val rail = Rect(rect.left, rect.top, rect.right, rect.top + rect.height * 0.24f)
        with(MachineMoonBasePhysicalEnvRenderer) {
            drawCelMetalPanel(rect = rail, baseColor = SteelShadow, rivets = false)
        }
        val hub = Offset(rect.center.x, rect.top + rect.height * 0.52f)
        val hubR = minOf(rect.width, rect.height) * 0.26f
        drawCircle(color = Ink, radius = hubR + 2f, center = hub)
        drawCircle(color = if (isDestroyed) Color(0xFF27272A) else SteelMid, radius = hubR, center = hub)
        if (!isDestroyed) {
            // Articulated twin mechanical barrels angled downward-left toward Ranger formation
            val sweep = sin(clockSec * 1.8f) * 0.14f
            val dirX = -0.78f + sweep
            val dirY = 0.62f
            val bLen = rect.width * 0.48f
            val end = Offset(hub.x + dirX * bLen, hub.y + dirY * bLen)
            val px = -dirY * 3f
            val py = dirX * 3f
            drawLine(color = Ink, start = Offset(hub.x + px, hub.y + py), end = Offset(end.x + px, end.y + py), strokeWidth = 5f)
            drawLine(color = SteelHighlight, start = Offset(hub.x + px, hub.y + py), end = Offset(end.x + px, end.y + py), strokeWidth = 2.5f)
            drawLine(color = Ink, start = Offset(hub.x - px, hub.y - py), end = Offset(end.x - px, end.y - py), strokeWidth = 5f)
            drawLine(color = SteelHighlight, start = Offset(hub.x - px, hub.y - py), end = Offset(end.x - px, end.y - py), strokeWidth = 2.5f)

            // Charge core + radial arc
            val coreColor = if (obj.chargeFraction >= 0.9f) BrassHighlight else ZeoRed
            drawCircle(color = coreColor, radius = hubR * 0.45f, center = hub)
            drawArc(
                color = if (obj.chargeFraction >= 0.9f) BrassHighlight else Color(0xFF38BDF8),
                startAngle = -90f,
                sweepAngle = 360f * obj.chargeFraction.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(hub.x - hubR * 1.25f, hub.y - hubR * 1.25f),
                size = Size(hubR * 2.5f, hubR * 2.5f),
                style = Stroke(width = 2.4f),
            )
        }
    }

    private fun DrawScope.drawClockworkBomb(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val c = rect.center
        val r = minOf(rect.width, rect.height) * 0.34f
        val pulse = 1f + 0.08f * sin(clockSec * 9f)
        // Clockwork wind-up key on side
        drawLine(color = BrassMid, start = Offset(c.x + r * 0.8f, c.y), end = Offset(c.x + r * 1.45f, c.y), strokeWidth = 3f)
        drawCircle(color = BrassHighlight, radius = 3.5f, center = Offset(c.x + r * 1.45f, c.y - 3f), style = Stroke(width = 1.8f))
        drawCircle(color = BrassHighlight, radius = 3.5f, center = Offset(c.x + r * 1.45f, c.y + 3f), style = Stroke(width = 1.8f))
        // Spherical dark iron casing with red danger stripe
        drawCircle(color = Ink, radius = r * pulse + 2f, center = c)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF4B5563), Color(0xFF1F2937), Color(0xFF090D16)),
                center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                radius = r * 1.2f,
            ),
            radius = r * pulse,
            center = c,
        )
        drawCircle(color = ZeoRed, radius = r * 0.36f, center = c)
        // Sparking fuse at top
        val fuseTip = Offset(c.x + sin(clockSec * 6f) * 3f, c.y - r * 1.42f)
        drawLine(color = Color(0xFFD6D3D1), start = Offset(c.x, c.y - r), end = fuseTip, strokeWidth = 2.4f)
        drawCircle(color = FoundryEmber, radius = 4.2f, center = fuseTip)
        drawCircle(color = BrassHighlight, radius = 2.2f, center = fuseTip)
    }

    private fun DrawScope.drawConvergenceCoupler(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isActive = obj.visualCondition == EnvObjectVisualCondition.ACTIVE || obj.bossConditionCompleted
        with(MachineMoonBasePhysicalEnvRenderer) {
            drawCelMetalPanel(rect = rect, baseColor = BrassShadow, highlightColor = BrassHighlight)
        }
        // Five Zeo socket nodes arranged in an imperial pentagon
        val r = minOf(rect.width, rect.height) * 0.32f
        for (digit in 1..5) {
            val ang = (-90.0 + (digit - 1) * 72.0) * PI / 180.0
            val nx = rect.center.x + (cos(ang) * r).toFloat()
            val ny = rect.center.y + (sin(ang) * r).toFloat()
            drawZeoSymbolGlyph(
                digit = digit,
                cx = nx,
                cy = ny,
                radius = r * 0.32f,
                withMedallionFrame = false,
                hollow = !isActive,
            )
        }
        if (isActive) {
            drawCircle(
                color = BrassHighlight.copy(alpha = 0.55f + 0.35f * sin(clockSec * 4f)),
                radius = r * 0.35f,
                center = rect.center,
            )
        }
    }

    private fun DrawScope.drawCheckpointStation(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isActive = obj.visualCondition == EnvObjectVisualCondition.ACTIVE
        val base = Rect(rect.left + 2f, rect.bottom - rect.height * 0.24f, rect.right - 2f, rect.bottom)
        val pillar = Rect(rect.left + rect.width * 0.24f, rect.top + rect.height * 0.16f, rect.right - rect.width * 0.24f, base.top + 1f)
        with(MachineMoonBasePhysicalEnvRenderer) {
            drawCelMetalPanel(rect = base, baseColor = SteelShadow, rivets = false)
            drawCelMetalPanel(rect = pillar, baseColor = SteelBase, rivets = false)
        }
        val beacon = Offset(rect.center.x, rect.top + rect.height * 0.16f)
        val glow = if (isActive) 0.72f + 0.28f * sin(clockSec * 4f) else 0.30f
        drawCircle(color = Ink, radius = 8f, center = beacon)
        drawCircle(color = (if (isActive) Color(0xFF38BDF8) else SteelMid).copy(alpha = glow), radius = 5.5f, center = beacon)
    }

    private fun DrawScope.drawOptionalPuzzleArray(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isSolved = obj.visualCondition == EnvObjectVisualCondition.ACTIVE
        val isLocked = obj.visualCondition == EnvObjectVisualCondition.SEALED
        val accent = obj.zeoMechanic?.accentColor ?: Color(0xFF38BDF8)

        with(MachineMoonBasePhysicalEnvRenderer) {
            drawCelMetalPanel(rect = rect, baseColor = SteelBase)
        }
        // Multi-node physical switches/dials row mounted across the panel face
        val nodes = obj.subNodeCount.coerceIn(2, 5)
        for (i in 0 until nodes) {
            val nx = rect.left + rect.width * ((i + 1f) / (nodes + 1f))
            val ny = rect.center.y + rect.height * 0.08f
            val nodeOn = isSolved || i < obj.subNodesActivated
            drawCircle(color = Ink, radius = 6.2f, center = Offset(nx, ny))
            drawCircle(
                color = when {
                    isLocked -> ZeoRed.copy(alpha = 0.65f)
                    nodeOn -> ZeoGreen
                    else -> accent.copy(alpha = 0.55f + 0.25f * sin(clockSec * 3f + i))
                },
                radius = 4.2f,
                center = Offset(nx, ny),
            )
        }
        // Zeo emblem plate centered at top
        obj.zeoMechanic?.let { zm ->
            drawZeoSymbolGlyph(
                digit = zm.digit,
                cx = rect.center.x,
                cy = rect.top + rect.height * 0.22f,
                radius = minOf(rect.width, rect.height) * 0.16f,
                withMedallionFrame = false,
            )
        }
    }
}
