package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.MetallicChrome
import com.example.ui.theme.MetallicGunmetal
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.TextPrimary

/**
 * Distinct per-activity visual identity for a single Blade inside the Earth Prime
 * Xbox 360 Blades-inspired dashboard.
 */
data class EarthPrimeBladeStyle(
    val tagSuffix: String,
    val verticalTabLabel: String,
    val headerTitle: String,
    val headerBadge: String,
    val accentColor: Color,
    val secondaryAccent: Color,
    val bodyTopColor: Color,
    val bodyMidColor: Color,
    val bodyBottomColor: Color,
    val hasAlertDot: Boolean = false,
)

/**
 * Xbox 360 Blades-inspired horizontal dashboard container for Earth Prime sections
 * (Towers and Expeditions — kept completely separate).
 *
 * Features:
 * - Curved brushed-chrome metallic vertical blades flanking the left & right edges
 * - Distinct per-activity color gradient, glossy top arc header, and metallic chrome trim
 * - Horizontal left-and-right swipe gesture, tappable flanking edge blades, and bottom arrow controls
 * - Single-page non-scrolling active viewport (`Modifier.fillMaxSize()`)
 */
@Composable
fun <T> EarthPrimeBladesContainer(
    items: List<T>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    styleFor: (T) -> EarthPrimeBladeStyle,
    testTagPrefix: String,
    modifier: Modifier = Modifier,
    animatedBackdrop: (@Composable BoxScope.(item: T, style: EarthPrimeBladeStyle) -> Unit)? = null,
    bladeContent: @Composable (item: T, style: EarthPrimeBladeStyle, modifier: Modifier) -> Unit,
) {
    if (items.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val activeItem = items[safeIndex]
    val activeStyle = styleFor(activeItem)

    // Show up to 2 curved metallic blades per side so mobile viewports stay spacious
    val leftIndices = remember(items.size, safeIndex) {
        val start = (safeIndex - 2).coerceAtLeast(0)
        (start until safeIndex).toList()
    }
    val rightIndices = remember(items.size, safeIndex) {
        val end = (safeIndex + 2).coerceAtMost(items.lastIndex)
        ((safeIndex + 1)..end).toList()
    }
    val hiddenLeftCount = (safeIndex - 2).coerceAtLeast(0)
    val hiddenRightCount = (items.lastIndex - (safeIndex + 2)).coerceAtLeast(0)

    var dragAccum by remember(safeIndex) { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("${testTagPrefix}_blades_root"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Main Horizontal Blades Stage (Flanking Left Chrome Blades + Active Curved Blade + Flanking Right Chrome Blades)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(safeIndex, items.size) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragAccum = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            dragAccum += dragAmount
                        },
                        onDragEnd = {
                            if (dragAccum <= -48f && safeIndex < items.lastIndex) {
                                onSelectIndex(safeIndex + 1)
                            } else if (dragAccum >= 48f && safeIndex > 0) {
                                onSelectIndex(safeIndex - 1)
                            }
                            dragAccum = 0f
                        },
                    )
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // LEFT STACKED METALLIC BLADES (Previous Activities)
            if (leftIndices.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    leftIndices.forEachIndexed { pos, idx ->
                        val st = styleFor(items[idx])
                        CurvedFlankBladeTab(
                            label = st.verticalTabLabel,
                            accentColor = st.accentColor,
                            isLeftSide = true,
                            hasAlertDot = st.hasAlertDot,
                            overflowBadge = if (pos == 0 && hiddenLeftCount > 0) "+$hiddenLeftCount" else null,
                            onClick = { onSelectIndex(idx) },
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(24.dp)
                                .testTag("${testTagPrefix}_blade_tab_${st.tagSuffix}"),
                        )
                    }
                }
            }

            // ACTIVE CENTRAL BLADE PANEL (Distinct per-activity gradient, chrome bevels, zero vertical scroll)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 2.dp),
            ) {
                AnimatedContent(
                    targetState = safeIndex,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { width -> width / 2 } + fadeIn()) togetherWith
                                (slideOutHorizontally { width -> -width / 2 } + fadeOut())
                        } else {
                            (slideInHorizontally { width -> -width / 2 } + fadeIn()) togetherWith
                                (slideOutHorizontally { width -> width / 2 } + fadeOut())
                        }.using(SizeTransform(clip = true))
                    },
                    label = "${testTagPrefix}_blade_slide",
                    modifier = Modifier.fillMaxSize(),
                ) { targetIdx ->
                    val item = items[targetIdx.coerceIn(0, items.lastIndex)]
                    val st = styleFor(item)
                    ActiveXboxBladeFrame(
                        style = st,
                        testTagName = "${testTagPrefix}_active_blade_${st.tagSuffix}",
                        modifier = Modifier.fillMaxSize(),
                        animatedBackdrop = animatedBackdrop?.let { renderer ->
                            { renderer(item, st) }
                        },
                    ) { contentModifier ->
                        bladeContent(item, st, contentModifier)
                    }
                }
            }

            // RIGHT STACKED METALLIC BLADES (Next Activities)
            if (rightIndices.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    rightIndices.forEachIndexed { pos, idx ->
                        val st = styleFor(items[idx])
                        CurvedFlankBladeTab(
                            label = st.verticalTabLabel,
                            accentColor = st.accentColor,
                            isLeftSide = false,
                            hasAlertDot = st.hasAlertDot,
                            overflowBadge = if (pos == rightIndices.lastIndex && hiddenRightCount > 0) "+$hiddenRightCount" else null,
                            onClick = { onSelectIndex(idx) },
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(24.dp)
                                .testTag("${testTagPrefix}_blade_tab_${st.tagSuffix}"),
                        )
                    }
                }
            }
        }

        // Xbox 360-Inspired Metallic Horizontal Navigation Guide Footer
        Surface(
            color = CommandDeck.copy(alpha = 0.94f),
            border = BorderStroke(1.2.dp, activeStyle.accentColor.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BladeArrowButton(
                    isLeft = true,
                    enabled = safeIndex > 0,
                    accent = activeStyle.accentColor,
                    contentDescription = "Previous Blade",
                    onClick = { if (safeIndex > 0) onSelectIndex(safeIndex - 1) },
                    modifier = Modifier.testTag("${testTagPrefix}_blade_prev"),
                )

                // Center Indicator Pips + Counter
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        items.forEachIndexed { idx, item ->
                            val st = styleFor(item)
                            val selected = idx == safeIndex
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (selected) st.accentColor else MetallicChrome.copy(alpha = 0.35f),
                                    )
                                    .clickable { onSelectIndex(idx) }
                                    .size(width = if (selected) 18.dp else 7.dp, height = 6.dp),
                            )
                        }
                    }
                    Text(
                        text = "${safeIndex + 1} / ${items.size} • SWIPE OR TAP BLADES",
                        fontFamily = PixelifySansFamily,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MetallicSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                BladeArrowButton(
                    isLeft = false,
                    enabled = safeIndex < items.lastIndex,
                    accent = activeStyle.accentColor,
                    contentDescription = "Next Blade",
                    onClick = { if (safeIndex < items.lastIndex) onSelectIndex(safeIndex + 1) },
                    modifier = Modifier.testTag("${testTagPrefix}_blade_next"),
                )
            }
        }
    }
}

@Composable
private fun ActiveXboxBladeFrame(
    style: EarthPrimeBladeStyle,
    testTagName: String,
    modifier: Modifier = Modifier,
    animatedBackdrop: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable (Modifier) -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        style.bodyTopColor,
                        style.bodyMidColor,
                        style.bodyBottomColor,
                    ),
                ),
            )
            .border(
                width = 1.8.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        style.accentColor,
                        MetallicChrome.copy(alpha = 0.72f),
                        style.secondaryAccent.copy(alpha = 0.85f),
                    ),
                ),
                shape = shape,
            )
            .testTag(testTagName),
    ) {
        // Optional Full-Bleed Animated Blade Backdrop (e.g. Ranger + Tower themed parallax diorama)
        animatedBackdrop?.invoke(this)

        // Xbox 360 Glossy Top Metallic Arch & Subtle Curved Side Bezel Sheen
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // Glossy header arc band (iconic Xbox 360 curved top sheen)
            val topArchHeight = (h * 0.14f).coerceIn(42f, 76f)
            val archPath = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, topArchHeight * 0.72f)
                quadraticTo(w * 0.5f, topArchHeight * 1.18f, 0f, topArchHeight * 0.72f)
                close()
            }
            drawPath(
                path = archPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        style.accentColor.copy(alpha = 0.44f),
                        style.accentColor.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                    startY = 0f,
                    endY = topArchHeight * 1.15f,
                ),
            )
            // Specular highlight curve underneath the header arch
            val archLine = Path().apply {
                moveTo(0f, topArchHeight * 0.72f)
                quadraticTo(w * 0.5f, topArchHeight * 1.16f, w, topArchHeight * 0.72f)
            }
            drawPath(
                path = archLine,
                color = Color.White.copy(alpha = 0.22f),
                style = Stroke(width = 1.6f),
            )

            // Left & right inward curved metallic blade contours
            val curveInset = 8f
            val leftEdge = Path().apply {
                moveTo(0f, 0f)
                quadraticTo(curveInset, h * 0.5f, 0f, h)
            }
            val rightEdge = Path().apply {
                moveTo(w, 0f)
                quadraticTo(w - curveInset, h * 0.5f, w, h)
            }
            drawPath(
                path = leftEdge,
                color = MetallicChrome.copy(alpha = 0.35f),
                style = Stroke(width = 2.2f),
            )
            drawPath(
                path = rightEdge,
                color = MetallicChrome.copy(alpha = 0.35f),
                style = Stroke(width = 2.2f),
            )

            // Ambient radial glow behind the center of the blade
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        style.accentColor.copy(alpha = 0.15f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, h * 0.38f),
                    radius = w * 0.65f,
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.5f, h * 0.38f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Blade Metallic Header Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(18.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(style.accentColor),
                    )
                    Text(
                        text = style.headerTitle.uppercase(),
                        fontFamily = PixelifySansFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, style.accentColor.copy(alpha = 0.85f)),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = style.headerBadge,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = style.accentColor,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            // Single-Page Non-Scrolling Content Slot
            content(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }
    }
}

@Composable
private fun CurvedFlankBladeTab(
    label: String,
    accentColor: Color,
    isLeftSide: Boolean,
    hasAlertDot: Boolean,
    overflowBadge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clickable(role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        // Curved brushed-chrome Xbox 360 edge blade silhouette
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val bow = 6f

            val bladePath = if (isLeftSide) {
                Path().apply {
                    moveTo(2f, 4f)
                    lineTo(w - 1f, 0f)
                    quadraticTo(w + bow, h * 0.5f, w - 1f, h)
                    lineTo(2f, h - 4f)
                    quadraticTo(bow * 0.7f, h * 0.5f, 2f, 4f)
                    close()
                }
            } else {
                Path().apply {
                    moveTo(1f, 0f)
                    lineTo(w - 2f, 4f)
                    quadraticTo(w - bow * 0.7f, h * 0.5f, w - 2f, h - 4f)
                    lineTo(1f, h)
                    quadraticTo(-bow, h * 0.5f, 1f, 0f)
                    close()
                }
            }

            drawPath(
                path = bladePath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MetallicGunmetal,
                        Color(0xFF394356),
                        Color(0xFF222938),
                        MetallicGunmetal,
                    ),
                ),
            )
            // Colored energy rib along inner curve edge
            val ribPath = if (isLeftSide) {
                Path().apply {
                    moveTo(w - 2.5f, 8f)
                    quadraticTo(w + bow - 3f, h * 0.5f, w - 2.5f, h - 8f)
                }
            } else {
                Path().apply {
                    moveTo(2.5f, 8f)
                    quadraticTo(-bow + 3f, h * 0.5f, 2.5f, h - 8f)
                }
            }
            drawPath(
                path = ribPath,
                color = accentColor.copy(alpha = 0.88f),
                style = Stroke(width = 2.6f),
            )
            drawPath(
                path = bladePath,
                color = MetallicChrome.copy(alpha = 0.55f),
                style = Stroke(width = 1.1f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            if (hasAlertDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                )
            } else {
                Spacer(modifier = Modifier.size(6.dp))
            }

            // Vertical rotated blade title (classic Xbox 360 side tab typography)
            Text(
                text = label.uppercase(),
                fontFamily = PixelifySansFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary.copy(alpha = 0.90f),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                modifier = Modifier
                    .verticalLayoutMeasure()
                    .rotate(if (isLeftSide) -90f else 90f),
            )

            if (overflowBadge != null) {
                Text(
                    text = overflowBadge,
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    maxLines = 1,
                )
            } else {
                Spacer(modifier = Modifier.size(6.dp))
            }
        }
    }
}

@Composable
private fun BladeArrowButton(
    isLeft: Boolean,
    enabled: Boolean,
    accent: Color,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = if (enabled) ObsidianVoid else ObsidianVoid.copy(alpha = 0.45f),
        border = BorderStroke(
            1.dp,
            if (enabled) accent.copy(alpha = 0.85f) else MetallicChrome.copy(alpha = 0.25f),
        ),
        shape = RoundedCornerShape(9.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .width(56.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isLeft) {
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft
                } else {
                    Icons.AutoMirrored.Filled.KeyboardArrowRight
                },
                contentDescription = contentDescription,
                tint = if (enabled) accent else MetallicSilver.copy(alpha = 0.35f),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

/**
 * Swaps width/height measurement constraints so rotated vertical text fits cleanly inside
 * narrow flanking metallic blades without clipping.
 */
private fun Modifier.verticalLayoutMeasure(): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(
        constraints.copy(
            minWidth = 0,
            maxWidth = constraints.maxHeight.coerceAtMost(240),
            minHeight = 0,
            maxHeight = constraints.maxWidth.coerceAtLeast(24),
        ),
    )
    layout(placeable.height, placeable.width) {
        placeable.place(
            x = -(placeable.width / 2 - placeable.height / 2),
            y = -(placeable.height / 2 - placeable.width / 2),
        )
    }
}
