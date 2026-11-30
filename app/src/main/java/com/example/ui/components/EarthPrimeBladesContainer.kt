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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
    compactChrome: Boolean = false,
    showSelectorPills: Boolean = true,
    alwaysShowSelectorPills: Boolean = false,
    pillTestTagFor: ((T) -> String)? = null,
    navBarAtBottom: Boolean = false,
    onCenterIndicatorClick: (() -> Unit)? = null,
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
    val flankWidth = if (compactChrome) 18.dp else 20.dp
    val showPillsInBar = showSelectorPills && (items.size <= 5 || alwaysShowSelectorPills)

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("${testTagPrefix}_blades_root"),
        verticalArrangement = Arrangement.spacedBy(if (compactChrome) 3.dp else 4.dp),
    ) {
        if (!navBarAtBottom) {
            BladeNavigationBar(
                items = items,
                safeIndex = safeIndex,
                activeStyle = activeStyle,
                styleFor = styleFor,
                testTagPrefix = testTagPrefix,
                compactChrome = compactChrome,
                showPillsInBar = showPillsInBar,
                alwaysShowSelectorPills = alwaysShowSelectorPills,
                pillTestTagFor = pillTestTagFor,
                onSelectIndex = onSelectIndex,
                onCenterIndicatorClick = onCenterIndicatorClick,
            )
        }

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
                                .width(flankWidth)
                                .testTag("${testTagPrefix}_blade_tab_${st.tagSuffix}"),
                        )
                    }
                }
            }

            // ACTIVE CENTRAL BLADE PANEL (Distinct per-activity gradient, chrome bevels)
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
                        compactChrome = compactChrome,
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
                                .width(flankWidth)
                                .testTag("${testTagPrefix}_blade_tab_${st.tagSuffix}"),
                        )
                    }
                }
            }
        }

        if (navBarAtBottom) {
            BladeNavigationBar(
                items = items,
                safeIndex = safeIndex,
                activeStyle = activeStyle,
                styleFor = styleFor,
                testTagPrefix = testTagPrefix,
                compactChrome = compactChrome,
                showPillsInBar = showPillsInBar,
                alwaysShowSelectorPills = alwaysShowSelectorPills,
                pillTestTagFor = pillTestTagFor,
                onSelectIndex = onSelectIndex,
                onCenterIndicatorClick = onCenterIndicatorClick,
            )
        }
    }
}

@Composable
private fun <T> BladeNavigationBar(
    items: List<T>,
    safeIndex: Int,
    activeStyle: EarthPrimeBladeStyle,
    styleFor: (T) -> EarthPrimeBladeStyle,
    testTagPrefix: String,
    compactChrome: Boolean,
    showPillsInBar: Boolean,
    alwaysShowSelectorPills: Boolean,
    pillTestTagFor: ((T) -> String)?,
    onSelectIndex: (Int) -> Unit,
    onCenterIndicatorClick: (() -> Unit)?,
) {
    // Slim Unified Xbox 360-Inspired Metallic Blade Navigation Bar (strict 48.dp bar height)
    Surface(
        color = CommandDeck.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, activeStyle.accentColor.copy(alpha = 0.72f)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("${testTagPrefix}_blade_nav_bar"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 3.dp),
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

            if (showPillsInBar) {
                val useScroll = alwaysShowSelectorPills && items.size > 5
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 3.dp)
                        .let { base ->
                            if (useScroll) {
                                base.horizontalScroll(rememberScrollState())
                            } else {
                                base
                            }
                        },
                    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEachIndexed { idx, item ->
                        val st = styleFor(item)
                        val selected = idx == safeIndex
                        val pillTag = pillTestTagFor?.invoke(item)
                            ?: "${testTagPrefix}_nav_pill_${st.tagSuffix}"
                        Box(
                            modifier = Modifier
                                .then(if (useScroll) Modifier else Modifier.weight(1f))
                                .fillMaxHeight()
                                .heightIn(min = 48.dp)
                                .clickable(role = Role.Tab) { onSelectIndex(idx) }
                                .padding(vertical = 7.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(
                                    if (selected) {
                                        st.accentColor.copy(alpha = 0.24f)
                                    } else {
                                        ObsidianVoid.copy(alpha = 0.55f)
                                    },
                                )
                                .border(
                                    width = if (selected) 1.2.dp else 0.8.dp,
                                    color = if (selected) st.accentColor else MetallicChrome.copy(alpha = 0.28f),
                                    shape = RoundedCornerShape(7.dp),
                                )
                                .padding(horizontal = if (useScroll) 9.dp else 4.dp)
                                .testTag(pillTag),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                if (st.hasAlertDot) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(st.accentColor),
                                    )
                                }
                                Text(
                                    text = st.verticalTabLabel.uppercase(),
                                    fontFamily = PixelifySansFamily,
                                    fontSize = if (compactChrome) 9.sp else 9.5.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                    color = if (selected) TextPrimary else MetallicSilver.copy(alpha = 0.82f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            } else {
                // Compact Pips (sliding window up to 11 pips) + Active Label Indicator for 6+ blade lists
                val maxVisiblePips = 11
                val pipRange = remember(items.size, safeIndex) {
                    if (items.size <= maxVisiblePips) {
                        0..items.lastIndex
                    } else {
                        val start = (safeIndex - maxVisiblePips / 2)
                            .coerceIn(0, (items.size - maxVisiblePips).coerceAtLeast(0))
                        val end = (start + maxVisiblePips - 1).coerceAtMost(items.lastIndex)
                        start..end
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .let { base ->
                            if (onCenterIndicatorClick != null) {
                                base
                                    .clickable(
                                        role = Role.Button,
                                        onClickLabel = "Browse All Blades",
                                        onClick = onCenterIndicatorClick,
                                    )
                                    .testTag("${testTagPrefix}_blade_center_jump")
                            } else {
                                base
                            }
                        }
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (idx in pipRange) {
                            val st = styleFor(items[idx])
                            val selected = idx == safeIndex
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        if (selected) st.accentColor else MetallicChrome.copy(alpha = 0.35f),
                                    )
                                    .size(width = if (selected) 16.dp else 6.dp, height = 5.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = buildString {
                            append("${safeIndex + 1}/${items.size} • ${activeStyle.verticalTabLabel.uppercase()}")
                            if (onCenterIndicatorClick != null) append(" ▾")
                        },
                        fontFamily = PixelifySansFamily,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MetallicSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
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

@Composable
private fun ActiveXboxBladeFrame(
    style: EarthPrimeBladeStyle,
    compactChrome: Boolean,
    testTagName: String,
    modifier: Modifier = Modifier,
    animatedBackdrop: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable (Modifier) -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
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
                width = 1.6.dp,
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
        // Optional Full-Bleed Animated Blade Backdrop
        animatedBackdrop?.invoke(this)

        // Xbox 360 Glossy Top Metallic Arch & Subtle Curved Side Bezel Sheen
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            val topArchHeight = (h * (if (compactChrome) 0.10f else 0.12f)).coerceIn(30f, 58f)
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
                        style.accentColor.copy(alpha = 0.42f),
                        style.accentColor.copy(alpha = 0.12f),
                        Color.Transparent,
                    ),
                    startY = 0f,
                    endY = topArchHeight * 1.15f,
                ),
            )
            val archLine = Path().apply {
                moveTo(0f, topArchHeight * 0.72f)
                quadraticTo(w * 0.5f, topArchHeight * 1.16f, w, topArchHeight * 0.72f)
            }
            drawPath(
                path = archLine,
                color = Color.White.copy(alpha = 0.22f),
                style = Stroke(width = 1.4f),
            )

            val curveInset = 7f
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
                style = Stroke(width = 2.0f),
            )
            drawPath(
                path = rightEdge,
                color = MetallicChrome.copy(alpha = 0.35f),
                style = Stroke(width = 2.0f),
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        style.accentColor.copy(alpha = 0.14f),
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
                .padding(
                    horizontal = if (compactChrome) 7.dp else 9.dp,
                    vertical = if (compactChrome) 5.dp else 6.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(if (compactChrome) 4.dp else 5.dp),
        ) {
            // Slim Blade Metallic Header Strip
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
                    Box(
                        modifier = Modifier
                            .width(3.5.dp)
                            .height(if (compactChrome) 13.dp else 15.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(style.accentColor),
                    )
                    Text(
                        text = style.headerTitle.uppercase(),
                        fontFamily = PixelifySansFamily,
                        fontSize = if (compactChrome) 11.5.sp else 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (style.headerBadge.isNotBlank()) {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.80f),
                        border = BorderStroke(1.dp, style.accentColor.copy(alpha = 0.85f)),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = style.headerBadge,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = style.accentColor,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp),
                        )
                    }
                }
            }

            // Content Slot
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
    Box(
        modifier = modifier
            .size(width = 48.dp, height = 48.dp)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick,
            )
            .padding(horizontal = 3.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = if (enabled) ObsidianVoid else ObsidianVoid.copy(alpha = 0.45f),
            border = BorderStroke(
                1.dp,
                if (enabled) accent.copy(alpha = 0.85f) else MetallicChrome.copy(alpha = 0.25f),
            ),
            shape = RoundedCornerShape(7.dp),
            modifier = Modifier.fillMaxSize(),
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
                    modifier = Modifier.size(20.dp),
                )
            }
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
            maxHeight = constraints.maxWidth.coerceAtLeast(18),
        ),
    )
    layout(placeable.height, placeable.width) {
        placeable.place(
            x = -(placeable.width / 2 - placeable.height / 2),
            y = -(placeable.height / 2 - placeable.width / 2),
        )
    }
}
