package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.ConduitFlowKind
import com.example.model.ConduitLinkDef
import com.example.model.EnvObjectVisualCondition
import com.example.model.PhysicalBattlefieldObject
import com.example.model.PhysicalEnvMounting
import com.example.model.PhysicalMachineryArchetype
import com.example.model.PhysicalObjectAnimState
import com.example.model.PhysicalRoomStageLayout
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Classic 90s Arcade Chibi — HD Pixel Art physical battlefield machinery renderer for
 * Machine Moon Base (used across both Exploration rooms and Combat / Boss arenas).
 *
 * Art & Readability Rules:
 * - Crisp `#05070C` ink outlines, 4-tone cel-shaded metallic plates, riveted mounting flanges,
 *   slate-blue contact shadows, and 3/4 perspective on wall/ceiling monitors.
 * - ZERO generic floating squares/circles; every object is mounted to walls, ceilings, or floors.
 * - ZERO glowing borders, floating icons, or pre-discovery markers on hidden or unselected objects.
 * - Visual state strictly reflects authoritative gameplay state (furnaces glow only when powered,
 *   conduits illuminate only when energized, Gold Zeo `王` crest displays only when pedestal lit).
 */
object MachineMoonBasePhysicalEnvRenderer {

    private val scratchConduitPath = Path()
    private val scratchMonitorPath = Path()

    internal val InkOutline = Color(0xFF05070C)
    internal val SteelShadow = Color(0xFF1A2233)
    internal val SteelBase = Color(0xFF334155)
    internal val SteelMid = Color(0xFF475569)
    internal val SteelHighlight = Color(0xFF94A3B8)
    internal val BrassShadow = Color(0xFF4A3718)
    internal val BrassMid = Color(0xFFA1782C)
    internal val BrassHighlight = Color(0xFFFDE047)
    internal val ScreenOffBg = Color(0xFF0B1018)
    internal val ScreenOnBg = Color(0xFF091B26)
    internal val ZeoPink = Color(0xFFEC4899)
    internal val ZeoYellow = Color(0xFFFACC15)
    internal val ZeoBlue = Color(0xFF3B82F6)
    internal val ZeoGreen = Color(0xFF22C55E)
    internal val ZeoRed = Color(0xFFEF4444)
    internal val FoundryEmber = Color(0xFFF97316)

    /**
     * Master stage render pass drawing:
     * 1. Connected wall pipes, power conduits, voltage cables, and optical waveguides.
     * 2. Physical battlefield objects sorted back-to-front by depth layer.
     * 3. Subtle crisp corner-bracket selection reticle ONLY for the currently selected object.
     */
    fun DrawScope.drawPhysicalStageLayout(
        layout: PhysicalRoomStageLayout,
        animClockSec: Float,
        renderCombatObjects: Boolean = true,
        renderArchitectureOnly: Boolean = false,
    ) {
        // 1. Connected Pipes, Conduits & Beams Network Pass
        layout.conduits.forEach { link ->
            drawConduitLink(link = link, clockSec = animClockSec)
        }

        // 2. Physical Machinery sorted back-to-front by depth layer
        layout.sortedForRender.forEach { obj ->
            if (renderArchitectureOnly && obj.isInteractive) return@forEach
            if (!renderCombatObjects && obj.combatEnvObjectId != null) return@forEach

            val bounds = obj.resolveVisualRectPx(size.width, size.height)
            drawMountingHardware(obj = obj, rect = bounds)
            drawArchetypeMachinery(obj = obj, rect = bounds, clockSec = animClockSec)

            // Crisp non-spoilery corner-bracket reticle ONLY when explicitly selected by the player
            if (obj.isSelected) {
                drawSelectionBrackets(
                    rect = bounds,
                    accentColor = obj.zeoMechanic?.accentColor ?: Color(0xFF38BDF8),
                    clockSec = animClockSec,
                )
            }
        }
    }

    /**
     * Draws a single physical object cleanly (used by CombatStageCanvas for exact layer ordering
     * of individual combat props alongside sprites).
     */
    fun DrawScope.drawSinglePhysicalObject(
        obj: PhysicalBattlefieldObject,
        bounds: Rect,
        animClockSec: Float,
    ) {
        drawMountingHardware(obj = obj, rect = bounds)
        drawArchetypeMachinery(obj = obj, rect = bounds, clockSec = animClockSec)
        if (obj.isSelected) {
            drawSelectionBrackets(
                rect = bounds,
                accentColor = obj.zeoMechanic?.accentColor ?: Color(0xFF38BDF8),
                clockSec = animClockSec,
            )
        }
    }

    internal fun DrawScope.drawConduitLink(
        link: ConduitLinkDef,
        clockSec: Float,
    ) {
        val p0 = Offset(size.width * link.fromX, size.height * link.fromY)
        val pEnd = Offset(size.width * link.toX, size.height * link.toY)
        val hasElbow = link.elbowX != null && link.elbowY != null
        val pMid = if (hasElbow) Offset(size.width * link.elbowX!!, size.height * link.elbowY!!) else null

        val pipeWidth = when (link.flowKind) {
            ConduitFlowKind.STEAM_PIPE -> 7.5f
            ConduitFlowKind.OPTICAL_BEAM -> 4.0f
            else -> 6.0f
        }
        val activeColor = when (link.flowKind) {
            ConduitFlowKind.STEAM_PIPE -> Color(0xFFF472B6)
            ConduitFlowKind.POWER_CONDUIT -> ZeoYellow
            ConduitFlowKind.TARGETING_LINK -> ZeoBlue
            ConduitFlowKind.VOLTAGE_CABLE -> ZeoGreen
            ConduitFlowKind.OPTICAL_BEAM -> ZeoRed
            ConduitFlowKind.ROYAL_CONDUIT -> BrassHighlight
        }

        scratchConduitPath.reset()
        scratchConduitPath.moveTo(p0.x, p0.y)
        if (pMid != null) scratchConduitPath.lineTo(pMid.x, pMid.y)
        scratchConduitPath.lineTo(pEnd.x, pEnd.y)

        // Outer ink casing + metallic pipe/conduit body
        if (link.flowKind != ConduitFlowKind.OPTICAL_BEAM) {
            drawPath(
                path = scratchConduitPath,
                color = InkOutline,
                style = Stroke(width = pipeWidth + 3f, cap = StrokeCap.Butt, join = StrokeJoin.Miter),
            )
            drawPath(
                path = scratchConduitPath,
                color = if (link.isDamaged) Color(0xFF27272A) else SteelShadow,
                style = Stroke(width = pipeWidth, cap = StrokeCap.Butt, join = StrokeJoin.Miter),
            )
            // Specular metallic top highlight
            drawPath(
                path = scratchConduitPath,
                color = SteelHighlight.copy(alpha = if (link.isDamaged) 0.16f else 0.35f),
                style = Stroke(width = pipeWidth * 0.30f, cap = StrokeCap.Butt, join = StrokeJoin.Miter),
            )
            // Riveted mounting flange collars grounding pipe endpoints & elbow into wall machinery
            drawCircle(color = InkOutline, radius = pipeWidth * 0.78f, center = p0)
            drawCircle(color = SteelMid, radius = pipeWidth * 0.50f, center = p0)
            drawCircle(color = InkOutline, radius = pipeWidth * 0.78f, center = pEnd)
            drawCircle(color = SteelMid, radius = pipeWidth * 0.50f, center = pEnd)
            if (pMid != null) {
                drawCircle(color = InkOutline, radius = pipeWidth * 0.85f, center = pMid)
                drawCircle(color = SteelMid, radius = pipeWidth * 0.58f, center = pMid)
            }
        }

        // Illuminated energy / steam / optical flow ONLY when authoritative gameplay confirms energized!
        if (link.isEnergized && !link.isDamaged) {
            val pulse = 0.62f + 0.38f * sin(clockSec * 5.2f)
            drawPath(
                path = scratchConduitPath,
                color = activeColor.copy(alpha = if (link.flowKind == ConduitFlowKind.OPTICAL_BEAM) 0.85f else 0.72f * pulse),
                style = Stroke(
                    width = if (link.flowKind == ConduitFlowKind.OPTICAL_BEAM) 3.2f else pipeWidth * 0.45f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
            // Animated traveling pulse node along the physical conduit path
            val t = (clockSec * 0.55f) % 1f
            val pulsePos = if (pMid != null) {
                if (t < 0.5f) {
                    val u = t * 2f
                    Offset(p0.x + (pMid.x - p0.x) * u, p0.y + (pMid.y - p0.y) * u)
                } else {
                    val u = (t - 0.5f) * 2f
                    Offset(pMid.x + (pEnd.x - pMid.x) * u, pMid.y + (pEnd.y - pMid.y) * u)
                }
            } else {
                Offset(p0.x + (pEnd.x - p0.x) * t, p0.y + (pEnd.y - p0.y) * t)
            }
            drawCircle(color = activeColor.copy(alpha = 0.92f), radius = pipeWidth * 0.52f, center = pulsePos)
            drawCircle(color = Color.White.copy(alpha = 0.80f), radius = pipeWidth * 0.24f, center = pulsePos)
        } else if (link.isDamaged) {
            // Subtle intermittent damage spark at midpoint
            val sparkPos = pMid ?: Offset((p0.x + pEnd.x) * 0.5f, (p0.y + pEnd.y) * 0.5f)
            if (sin(clockSec * 9f) > 0.65f) {
                drawCircle(color = FoundryEmber.copy(alpha = 0.8f), radius = 3.2f, center = sparkPos)
            }
        }
    }

    private fun DrawScope.drawMountingHardware(
        obj: PhysicalBattlefieldObject,
        rect: Rect,
    ) {
        when (obj.mounting) {
            PhysicalEnvMounting.CEILING_SUSPENDED -> {
                // Steel gantry struts anchoring cleanly to upper ceiling beam
                val leftStrutX = rect.left + rect.width * 0.22f
                val rightStrutX = rect.right - rect.width * 0.22f
                listOf(leftStrutX, rightStrutX).forEach { sx ->
                    drawLine(color = InkOutline, start = Offset(sx, 0f), end = Offset(sx, rect.top + 3f), strokeWidth = 5f)
                    drawLine(color = SteelMid, start = Offset(sx, 0f), end = Offset(sx, rect.top + 3f), strokeWidth = 2.6f)
                }
            }
            PhysicalEnvMounting.FLOOR_ANCHORED -> {
                // Grounded slate-blue floor contact shadow ellipse directly beneath pedestal/machinery
                drawOval(
                    color = Color(0xFF0A101D).copy(alpha = 0.58f),
                    topLeft = Offset(rect.left - rect.width * 0.08f, rect.bottom - rect.height * 0.14f),
                    size = Size(rect.width * 1.16f, rect.height * 0.24f),
                )
            }
            PhysicalEnvMounting.WALL_RECESSED,
            PhysicalEnvMounting.WALL_MOUNTED,
            PhysicalEnvMounting.CONSOLE_ANGLED,
            -> {
                // Subtle recessed wall drop shadow grounding the hardware into the wall architecture
                drawRoundRect(
                    color = InkOutline.copy(alpha = 0.45f),
                    topLeft = Offset(rect.left + 2.5f, rect.top + 3.5f),
                    size = Size(rect.width, rect.height),
                    cornerRadius = CornerRadius(4f, 4f),
                )
            }
            PhysicalEnvMounting.CONCEALED_PANEL -> {
                // Concealed seam blends flush with wall — NO drop shadow or glow before discovery
            }
        }
    }

    private fun DrawScope.drawArchetypeMachinery(
        obj: PhysicalBattlefieldObject,
        rect: Rect,
        clockSec: Float,
    ) {
        when (obj.archetype) {
            PhysicalMachineryArchetype.WALL_SWITCH -> drawWallSwitch(obj, rect, clockSec)
            PhysicalMachineryArchetype.MECHANICAL_LEVER -> drawMechanicalLever(obj, rect, clockSec)
            PhysicalMachineryArchetype.CONCEALED_PANEL -> drawConcealedPanel(obj, rect)
            PhysicalMachineryArchetype.PRESSURE_VALVE -> drawPressureValve(obj, rect, clockSec)
            PhysicalMachineryArchetype.STEAM_VENT -> drawSteamVent(obj, rect, clockSec)
            PhysicalMachineryArchetype.INDUSTRIAL_FURNACE -> drawIndustrialFurnace(obj, rect, clockSec)
            PhysicalMachineryArchetype.POWER_BUS_PANEL -> drawPowerBusPanel(obj, rect, clockSec)
            PhysicalMachineryArchetype.REACTOR_CORE -> drawReactorCore(obj, rect, clockSec)
            PhysicalMachineryArchetype.WALL_MONITOR,
            PhysicalMachineryArchetype.CEILING_MONITOR,
            -> drawFacilityMonitor(obj, rect, clockSec)
            // Delegated to companion machinery renderer for clean modularity
            else -> with(MachineMoonBaseMachineryPartsRenderer) {
                drawSpecializedMachinery(obj = obj, rect = rect, clockSec = clockSec)
            }
        }
    }

    internal fun DrawScope.drawCelMetalPanel(
        rect: Rect,
        baseColor: Color = SteelBase,
        highlightColor: Color = SteelHighlight,
        shadowColor: Color = SteelShadow,
        rivets: Boolean = true,
        cornerRadius: Float = 3.5f,
    ) {
        val cr = CornerRadius(cornerRadius, cornerRadius)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(highlightColor.copy(alpha = 0.72f), baseColor, shadowColor),
                startY = rect.top,
                endY = rect.bottom,
            ),
            topLeft = rect.topLeft,
            size = rect.size,
            cornerRadius = cr,
        )
        // Top bevel glint
        drawLine(
            color = highlightColor.copy(alpha = 0.65f),
            start = Offset(rect.left + 3f, rect.top + 2f),
            end = Offset(rect.right - 3f, rect.top + 2f),
            strokeWidth = 1.6f,
        )
        // Crisp 90s Arcade pixel-art ink outline
        drawRoundRect(
            color = InkOutline,
            topLeft = rect.topLeft,
            size = rect.size,
            cornerRadius = cr,
            style = Stroke(width = 2.2f),
        )
        if (rivets) {
            val inset = 5f
            listOf(
                Offset(rect.left + inset, rect.top + inset),
                Offset(rect.right - inset, rect.top + inset),
                Offset(rect.left + inset, rect.bottom - inset),
                Offset(rect.right - inset, rect.bottom - inset),
            ).forEach { rv ->
                drawCircle(color = InkOutline, radius = 1.9f, center = rv)
                drawCircle(color = highlightColor.copy(alpha = 0.8f), radius = 0.9f, center = Offset(rv.x - 0.4f, rv.y - 0.4f))
            }
        }
    }

    private fun DrawScope.drawWallSwitch(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isDestroyed = obj.animState == PhysicalObjectAnimState.DESTROYED
        val isActive = obj.visualCondition == EnvObjectVisualCondition.ACTIVE || obj.bossConditionCompleted
        val isSealed = obj.animState == PhysicalObjectAnimState.LOCKED_SEALED
        val accent = obj.zeoMechanic?.accentColor ?: Color(0xFF38BDF8)

        drawCelMetalPanel(
            rect = rect,
            baseColor = if (isDestroyed) Color(0xFF1F2937) else SteelBase,
            highlightColor = if (obj.floorIndex == 6) BrassHighlight else SteelHighlight,
        )
        // Recessed toggle cavity
        val cavity = Rect(
            rect.left + rect.width * 0.22f,
            rect.top + rect.height * 0.28f,
            rect.right - rect.width * 0.22f,
            rect.bottom - rect.height * 0.22f,
        )
        drawRect(color = InkOutline, topLeft = cavity.topLeft, size = cavity.size)
        // Rocker paddle position changes physically between OFF (down) and ON (up)
        val paddleTop = if (isActive) cavity.top + 2f else cavity.center.y
        val paddleColor = when {
            isDestroyed -> Color(0xFF374151)
            isActive -> ZeoGreen
            isSealed -> Color(0xFF4B5563)
            else -> accent
        }
        drawRect(
            color = paddleColor,
            topLeft = Offset(cavity.left + 2f, paddleTop),
            size = Size((cavity.width - 4f).coerceAtLeast(4f), (cavity.height * 0.48f).coerceAtLeast(4f)),
        )
        // Status LED indicator
        val ledCenter = Offset(rect.center.x, rect.top + rect.height * 0.16f)
        val ledColor = when {
            isDestroyed -> Color(0xFF374151)
            isActive -> ZeoGreen
            obj.bossConditionIsNextOrdered -> BrassHighlight
            isSealed -> ZeoRed.copy(alpha = 0.65f)
            else -> accent.copy(alpha = 0.55f + 0.35f * sin(clockSec * 3.5f))
        }
        drawCircle(color = InkOutline, radius = 4f, center = ledCenter)
        drawCircle(color = ledColor, radius = 2.6f, center = ledCenter)
    }

    private fun DrawScope.drawMechanicalLever(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isActive = obj.visualCondition == EnvObjectVisualCondition.ACTIVE || obj.bossConditionCompleted
        val isDestroyed = obj.animState == PhysicalObjectAnimState.DESTROYED
        drawCelMetalPanel(rect = rect, baseColor = SteelBase)

        // Vertical throw slot
        val slotW = (rect.width * 0.18f).coerceAtLeast(5f)
        drawRoundRect(
            color = InkOutline,
            topLeft = Offset(rect.center.x - slotW * 0.5f, rect.top + rect.height * 0.18f),
            size = Size(slotW, rect.height * 0.64f),
            cornerRadius = CornerRadius(2f, 2f),
        )
        if (!isDestroyed) {
            val pivot = Offset(rect.center.x, rect.center.y)
            val leverTip = if (isActive) {
                Offset(rect.center.x + rect.width * 0.24f, rect.top + rect.height * 0.22f)
            } else {
                Offset(rect.center.x - rect.width * 0.20f, rect.bottom - rect.height * 0.22f)
            }
            drawLine(color = InkOutline, start = pivot, end = leverTip, strokeWidth = 6f, cap = StrokeCap.Round)
            drawLine(color = SteelHighlight, start = pivot, end = leverTip, strokeWidth = 3f, cap = StrokeCap.Round)
            val gripColor = if (isActive) ZeoGreen else (obj.zeoMechanic?.accentColor ?: ZeoRed)
            drawCircle(color = InkOutline, radius = 6.2f, center = leverTip)
            drawCircle(color = gripColor, radius = 4.2f, center = leverTip)
            // Status lamp at top corner
            val lampPos = Offset(rect.right - 8f, rect.top + 8f)
            val lampAlpha = if (isActive) 0.95f else 0.45f + 0.3f * sin(clockSec * 4f)
            drawCircle(color = (if (isActive) ZeoGreen else FoundryEmber).copy(alpha = lampAlpha), radius = 2.8f, center = lampPos)
        }
    }

    private fun DrawScope.drawConcealedPanel(obj: PhysicalBattlefieldObject, rect: Rect) {
        if (!obj.isDiscovered) {
            // Blends naturally into wall architecture: faint flush plate seam + recessed rivets ONLY (zero glow!)
            drawRect(
                color = SteelShadow.copy(alpha = 0.55f),
                topLeft = rect.topLeft,
                size = rect.size,
            )
            drawRect(
                color = InkOutline.copy(alpha = 0.52f),
                topLeft = rect.topLeft,
                size = rect.size,
                style = Stroke(width = 1.4f),
            )
            // Faint hairline ventilation seam
            drawLine(
                color = SteelMid.copy(alpha = 0.35f),
                start = Offset(rect.left + 4f, rect.center.y),
                end = Offset(rect.right - 4f, rect.center.y),
                strokeWidth = 1f,
            )
        } else {
            // Sliding panel physically retracted open to reveal hidden compartment & manual release handle
            drawRect(color = Color(0xFF0A0F1A), topLeft = rect.topLeft, size = rect.size)
            drawRect(color = InkOutline, topLeft = rect.topLeft, size = rect.size, style = Stroke(width = 2.2f))
            // Retracted door plate slid to the left
            val slidDoor = Rect(rect.left - rect.width * 0.36f, rect.top, rect.left + rect.width * 0.22f, rect.bottom)
            drawCelMetalPanel(rect = slidDoor, rivets = false)
            // Exposed interior conduit & physical concealed release lever handle
            drawLine(
                color = BrassHighlight,
                start = Offset(rect.center.x, rect.top + 6f),
                end = Offset(rect.center.x, rect.bottom - 6f),
                strokeWidth = 2.4f,
            )
            drawLine(
                color = SteelHighlight,
                start = rect.center,
                end = Offset(rect.center.x + rect.width * 0.20f, rect.top + rect.height * 0.32f),
                strokeWidth = 2.4f,
                cap = StrokeCap.Round,
            )
            drawCircle(color = InkOutline, radius = 4.6f, center = Offset(rect.center.x + rect.width * 0.20f, rect.top + rect.height * 0.32f))
            drawCircle(color = Color(0xFF38BDF8), radius = 3.2f, center = Offset(rect.center.x + rect.width * 0.20f, rect.top + rect.height * 0.32f))
        }
    }

    private fun DrawScope.drawPressureValve(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isVented = obj.animState == PhysicalObjectAnimState.VENTING_STEAM ||
            obj.animState == PhysicalObjectAnimState.VALVE_TURNING ||
            obj.visualCondition == EnvObjectVisualCondition.ACTIVE ||
            obj.visualCondition == EnvObjectVisualCondition.UNLOCKED ||
            obj.bossConditionCompleted
        // Back flange plate + pipe collar
        drawCelMetalPanel(
            rect = Rect(rect.left + rect.width * 0.10f, rect.top + rect.height * 0.14f, rect.right - rect.width * 0.10f, rect.bottom - rect.height * 0.10f),
            baseColor = SteelShadow,
        )
        // Pressure gauge dial at top-right of valve block
        val gaugeCenter = Offset(rect.right - rect.width * 0.22f, rect.top + rect.height * 0.24f)
        val gaugeR = (rect.width * 0.14f).coerceAtLeast(5f)
        drawCircle(color = InkOutline, radius = gaugeR + 1.5f, center = gaugeCenter)
        drawCircle(color = Color(0xFFE2E8F0), radius = gaugeR, center = gaugeCenter)
        val needleAng = if (isVented) -2.1f else -0.45f + 0.12f * sin(clockSec * 5f)
        drawLine(
            color = if (isVented) ZeoGreen else ZeoRed,
            start = gaugeCenter,
            end = Offset(gaugeCenter.x + cos(needleAng) * gaugeR * 0.8f, gaugeCenter.y + sin(needleAng) * gaugeR * 0.8f),
            strokeWidth = 1.6f,
        )

        // Rotating circular wheel valve (Pink Zeo accent rim)
        val wheelCenter = Offset(rect.center.x - rect.width * 0.04f, rect.center.y + rect.height * 0.08f)
        val wheelR = (minOf(rect.width, rect.height) * 0.30f).coerceAtLeast(10f)
        val spinAngle = if (isVented) clockSec * 2.4f else 0.35f
        val wheelColor = if (isVented) ZeoPink else Color(0xFFBE185D)

        // Spokes
        for (i in 0 until 4) {
            val a = spinAngle + i * (PI.toFloat() / 2f)
            val dx = cos(a) * wheelR
            val dy = sin(a) * wheelR
            drawLine(color = InkOutline, start = Offset(wheelCenter.x - dx, wheelCenter.y - dy), end = Offset(wheelCenter.x + dx, wheelCenter.y + dy), strokeWidth = 5f)
            drawLine(color = wheelColor, start = Offset(wheelCenter.x - dx, wheelCenter.y - dy), end = Offset(wheelCenter.x + dx, wheelCenter.y + dy), strokeWidth = 2.6f)
        }
        drawCircle(color = InkOutline, radius = wheelR, center = wheelCenter, style = Stroke(width = 6.2f))
        drawCircle(color = wheelColor, radius = wheelR, center = wheelCenter, style = Stroke(width = 3.4f))
        drawCircle(color = InkOutline, radius = wheelR * 0.30f, center = wheelCenter)
        drawCircle(color = SteelHighlight, radius = wheelR * 0.18f, center = wheelCenter)

        // Directional steam exhaust puffs ONLY when vented / active
        if (isVented) {
            for (i in 0 until 3) {
                val p = (clockSec * 1.1f + i * 0.33f) % 1f
                val puffCenter = Offset(rect.center.x + (i - 1) * 5f, rect.top - p * 22f)
                drawCircle(
                    color = Color(0xFFFCE7F3).copy(alpha = (1f - p) * 0.55f),
                    radius = (4f + p * 6f),
                    center = puffCenter,
                )
            }
        }
    }

    private fun DrawScope.drawSteamVent(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isDestroyed = obj.animState == PhysicalObjectAnimState.DESTROYED
        val isVenting = obj.animState == PhysicalObjectAnimState.VENTING_STEAM || obj.visualCondition == EnvObjectVisualCondition.ACTIVE
        drawCelMetalPanel(
            rect = rect,
            baseColor = if (isDestroyed) Color(0xFF1F2937) else SteelShadow,
        )
        // Recessed horizontal exhaust louvers
        val louverCount = 4
        val innerL = rect.left + 6f
        val innerR = rect.right - 6f
        for (i in 0 until louverCount) {
            val ly = rect.top + rect.height * (0.22f + i * 0.18f)
            drawLine(color = InkOutline, start = Offset(innerL, ly), end = Offset(innerR, ly), strokeWidth = 4f)
            drawLine(
                color = if (isVenting) FoundryEmber.copy(alpha = 0.72f) else SteelMid,
                start = Offset(innerL + 1f, ly - 1f),
                end = Offset(innerR - 1f, ly - 1f),
                strokeWidth = 1.6f,
            )
        }
        // Directional steam/heat plumes rising directly from the actual vent opening
        if (isVenting && !isDestroyed) {
            for (i in 0 until 4) {
                val p = (clockSec * 1.3f + i * 0.25f) % 1f
                val px = rect.left + rect.width * (0.24f + (i % 3) * 0.26f)
                val py = rect.top - p * 26f
                drawCircle(
                    color = Color(0xFFE2E8F0).copy(alpha = (1f - p) * 0.52f),
                    radius = 4f + p * 7f,
                    center = Offset(px, py),
                )
            }
        }
    }

    private fun DrawScope.drawIndustrialFurnace(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isIgnited = obj.animState == PhysicalObjectAnimState.FURNACE_IGNITED
        val isWarming = obj.animState == PhysicalObjectAnimState.ACTIVATING
        // Heavy riveted furnace housing
        drawCelMetalPanel(rect = rect, baseColor = Color(0xFF28303E), highlightColor = Color(0xFF64748B))

        // Arched hearth firebox cavity
        val hearth = Rect(
            rect.left + rect.width * 0.16f,
            rect.top + rect.height * 0.26f,
            rect.right - rect.width * 0.16f,
            rect.bottom - rect.height * 0.16f,
        )
        drawRoundRect(color = InkOutline, topLeft = hearth.topLeft, size = hearth.size, cornerRadius = CornerRadius(6f, 6f))

        // CRITICAL VISUAL RULE: Furnace glows ONLY when powered/ignited! Cold dark hearth when powered off.
        if (isIgnited || isWarming) {
            val flicker = 0.72f + 0.28f * sin(clockSec * 8.5f)
            val glowAlpha = if (isIgnited) 0.90f * flicker else 0.42f * flicker
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        FoundryEmber.copy(alpha = glowAlpha * 0.7f),
                        Color(0xFFFB923C).copy(alpha = glowAlpha),
                        ZeoYellow.copy(alpha = glowAlpha),
                    ),
                    startY = hearth.top,
                    endY = hearth.bottom,
                ),
                topLeft = Offset(hearth.left + 2f, hearth.top + 2f),
                size = Size((hearth.width - 4f).coerceAtLeast(4f), (hearth.height - 4f).coerceAtLeast(4f)),
                cornerRadius = CornerRadius(4f, 4f),
            )
        } else {
            // Cold unlit ash bed
            drawRoundRect(
                color = Color(0xFF111827),
                topLeft = Offset(hearth.left + 2f, hearth.top + 2f),
                size = Size((hearth.width - 4f).coerceAtLeast(4f), (hearth.height - 4f).coerceAtLeast(4f)),
                cornerRadius = CornerRadius(4f, 4f),
            )
        }
        // Iron furnace grate bars over hearth
        for (i in 1..3) {
            val bx = hearth.left + hearth.width * (i / 4f)
            drawLine(color = InkOutline, start = Offset(bx, hearth.top), end = Offset(bx, hearth.bottom), strokeWidth = 2.6f)
        }
        // Built-in top flue collar + rising heat shimmer ONLY when furnace is ignited
        drawRect(
            color = SteelShadow,
            topLeft = Offset(rect.left + rect.width * 0.26f, rect.top - 5f),
            size = Size(rect.width * 0.48f, 6f),
        )
        drawRect(
            color = InkOutline,
            topLeft = Offset(rect.left + rect.width * 0.26f, rect.top - 5f),
            size = Size(rect.width * 0.48f, 6f),
            style = Stroke(width = 1.6f),
        )
        if (isIgnited) {
            val shimmer = 0.55f + 0.45f * sin(clockSec * 7.2f)
            drawOval(
                color = FoundryEmber.copy(alpha = 0.28f * shimmer),
                topLeft = Offset(rect.left + rect.width * 0.28f, rect.top - 15f),
                size = Size(rect.width * 0.44f, 10f),
            )
        }
    }

    private fun DrawScope.drawPowerBusPanel(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isActive = obj.animState == PhysicalObjectAnimState.POWER_ROUTING_FLOW ||
            obj.visualCondition == EnvObjectVisualCondition.ACTIVE ||
            obj.bossConditionCompleted
        drawCelMetalPanel(rect = rect, baseColor = SteelBase)

        // Authentic Yellow Zeo Double-Bar Bus Terminals
        val barW = rect.width * 0.62f
        val barH = (rect.height * 0.14f).coerceAtLeast(5f)
        val barX = rect.center.x - barW * 0.5f
        val pulse = 0.70f + 0.30f * sin(clockSec * 6f)
        listOf(rect.top + rect.height * 0.30f, rect.top + rect.height * 0.56f).forEach { by ->
            drawRoundRect(
                color = InkOutline,
                topLeft = Offset(barX - 1.5f, by - 1.5f),
                size = Size(barW + 3f, barH + 3f),
                cornerRadius = CornerRadius(barH * 0.5f, barH * 0.5f),
            )
            drawRoundRect(
                color = if (isActive) ZeoYellow.copy(alpha = pulse) else Color(0xFF715C1B),
                topLeft = Offset(barX, by),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barH * 0.5f, barH * 0.5f),
            )
        }
        // Flowing yellow power arc ONLY when power routing is active
        if (isActive) {
            drawLine(
                color = Color(0xFFFEF08A),
                start = Offset(barX + barW * 0.25f, rect.top + rect.height * 0.44f),
                end = Offset(barX + barW * 0.75f, rect.top + rect.height * 0.56f),
                strokeWidth = 2f,
            )
        }
    }

    private fun DrawScope.drawReactorCore(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        val isRunning = obj.animState == PhysicalObjectAnimState.POWER_ROUTING_FLOW ||
            obj.animState == PhysicalObjectAnimState.ACTIVE_RUNNING
        drawCelMetalPanel(rect = rect, baseColor = SteelShadow)

        // Cylindrical containment chamber
        val chamber = Rect(
            rect.left + rect.width * 0.22f,
            rect.top + rect.height * 0.18f,
            rect.right - rect.width * 0.22f,
            rect.bottom - rect.height * 0.18f,
        )
        drawRoundRect(color = InkOutline, topLeft = chamber.topLeft, size = chamber.size, cornerRadius = CornerRadius(6f, 6f))
        if (isRunning) {
            val pulse = 0.65f + 0.35f * sin(clockSec * 4.5f)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(ZeoYellow.copy(alpha = 0.85f * pulse), Color(0xFFCA8A04).copy(alpha = 0.75f), ZeoYellow.copy(alpha = 0.85f * pulse)),
                    startY = chamber.top,
                    endY = chamber.bottom,
                ),
                topLeft = Offset(chamber.left + 2f, chamber.top + 2f),
                size = Size((chamber.width - 4f).coerceAtLeast(4f), (chamber.height - 4f).coerceAtLeast(4f)),
                cornerRadius = CornerRadius(4f, 4f),
            )
        } else {
            drawRoundRect(
                color = Color(0xFF172030),
                topLeft = Offset(chamber.left + 2f, chamber.top + 2f),
                size = Size((chamber.width - 4f).coerceAtLeast(4f), (chamber.height - 4f).coerceAtLeast(4f)),
                cornerRadius = CornerRadius(4f, 4f),
            )
        }
        // Horizontal stabilizer bands
        listOf(0.36f, 0.64f).forEach { frac ->
            val y = rect.top + rect.height * frac
            drawLine(color = InkOutline, start = Offset(chamber.left - 3f, y), end = Offset(chamber.right + 3f, y), strokeWidth = 3.5f)
            drawLine(color = SteelHighlight, start = Offset(chamber.left - 2f, y - 0.8f), end = Offset(chamber.right + 2f, y - 0.8f), strokeWidth = 1.4f)
        }
    }

    private fun DrawScope.drawFacilityMonitor(obj: PhysicalBattlefieldObject, rect: Rect, clockSec: Float) {
        // Three-quarter perspective monitor chassis with side depth lip (zero per-frame Path allocation)
        val depthShift = 4f
        scratchMonitorPath.reset()
        scratchMonitorPath.moveTo(rect.left, rect.top)
        scratchMonitorPath.lineTo(rect.right, rect.top)
        scratchMonitorPath.lineTo(rect.right + depthShift, rect.top + depthShift)
        scratchMonitorPath.lineTo(rect.right + depthShift, rect.bottom + depthShift)
        scratchMonitorPath.lineTo(rect.left + depthShift, rect.bottom + depthShift)
        scratchMonitorPath.lineTo(rect.left, rect.bottom)
        scratchMonitorPath.close()
        drawPath(path = scratchMonitorPath, color = SteelShadow)
        drawPath(path = scratchMonitorPath, color = InkOutline, style = Stroke(width = 2.2f))

        drawCelMetalPanel(
            rect = rect,
            baseColor = if (obj.showsGoldZeoCrest) BrassShadow else SteelBase,
            highlightColor = if (obj.showsGoldZeoCrest) BrassHighlight else SteelHighlight,
            rivets = false,
            cornerRadius = 3f,
        )

        val screen = Rect(
            rect.left + 5f,
            rect.top + 5f,
            rect.right - 5f,
            rect.bottom - 5f,
        )
        drawRect(
            color = if (obj.isMonitorPowered || obj.showsGoldZeoCrest) ScreenOnBg else ScreenOffBg,
            topLeft = screen.topLeft,
            size = screen.size,
        )

        if (obj.showsGoldZeoCrest) {
            // Authentic Gold Zeo Ranger symbol (王) rendered directly on wall monitor screen!
            val glowAlpha = 0.24f + 0.10f * sin(clockSec * 3.2f)
            drawRect(color = BrassHighlight.copy(alpha = glowAlpha), topLeft = screen.topLeft, size = screen.size)
            drawGoldZeoCrestGlyph(
                cx = screen.center.x,
                cy = screen.center.y,
                radius = minOf(screen.width, screen.height) * 0.42f,
                withMedallionFrame = true,
            )
        } else if (obj.isMonitorPowered) {
            // Live CRT telemetry waveform & Zeo emblem
            val accent = obj.zeoMechanic?.accentColor ?: Color(0xFF38BDF8)
            val scanY = screen.top + ((clockSec * 18f) % screen.height.coerceAtLeast(1f))
            drawLine(
                color = accent.copy(alpha = 0.35f),
                start = Offset(screen.left, scanY),
                end = Offset(screen.right, scanY),
                strokeWidth = 1.5f,
            )
            // Small Zeo symbol readout on left + oscillating telemetry bar graph on right
            obj.zeoMechanic?.let { zm ->
                drawZeoSymbolGlyph(
                    digit = zm.digit,
                    cx = screen.left + screen.width * 0.30f,
                    cy = screen.center.y,
                    radius = minOf(screen.width, screen.height) * 0.28f,
                    withMedallionFrame = false,
                )
            }
            for (b in 0 until 3) {
                val barH = screen.height * (0.24f + 0.22f * ((sin(clockSec * 4f + b * 1.4f) + 1f) * 0.5f))
                val bx = screen.left + screen.width * (0.58f + b * 0.12f)
                drawRect(
                    color = accent.copy(alpha = 0.85f),
                    topLeft = Offset(bx, screen.bottom - 4f - barH),
                    size = Size(3.5f, barH),
                )
            }
        } else {
            // Powered-off glass screen with subtle diagonal reflection
            drawLine(
                color = Color.White.copy(alpha = 0.12f),
                start = Offset(screen.left + 3f, screen.bottom - 3f),
                end = Offset(screen.left + screen.width * 0.45f, screen.top + 3f),
                strokeWidth = 2f,
            )
        }
        drawRect(color = InkOutline, topLeft = screen.topLeft, size = screen.size, style = Stroke(width = 1.6f))
    }

    internal fun DrawScope.drawSelectionBrackets(
        rect: Rect,
        accentColor: Color,
        clockSec: Float,
    ) {
        val pad = 4f
        val arm = minOf(rect.width, rect.height) * 0.26f
        val alpha = 0.78f + 0.22f * sin(clockSec * 5f)
        val c = accentColor.copy(alpha = alpha)
        val l = rect.left - pad
        val t = rect.top - pad
        val r = rect.right + pad
        val b = rect.bottom + pad
        val w = 2.6f

        // Top-left
        drawLine(c, Offset(l, t), Offset(l + arm, t), strokeWidth = w)
        drawLine(c, Offset(l, t), Offset(l, t + arm), strokeWidth = w)
        // Top-right
        drawLine(c, Offset(r, t), Offset(r - arm, t), strokeWidth = w)
        drawLine(c, Offset(r, t), Offset(r, t + arm), strokeWidth = w)
        // Bottom-left
        drawLine(c, Offset(l, b), Offset(l + arm, b), strokeWidth = w)
        drawLine(c, Offset(l, b), Offset(l, b - arm), strokeWidth = w)
        // Bottom-right
        drawLine(c, Offset(r, b), Offset(r - arm, b), strokeWidth = w)
        drawLine(c, Offset(r, b), Offset(r, b - arm), strokeWidth = w)
    }
}
