package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MasterId
import com.example.model.MasterProgressSnapshot
import com.example.model.PlayerProfile
import com.example.model.TerraVentureCatalog
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.ArcadeSegmentedBar
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonEmerald
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal enum class MasterRoomTab(val label: String) {
    PROGRESSION("Progression"),
    FOCUS_TREE("Focus Tree"),
    CHALLENGES("Challenges"),
}

internal fun masterPlaceholderIcon(master: MasterId): ImageVector = when (master) {
    MasterId.ZORDON -> Icons.Filled.AutoAwesome
    MasterId.GOSEI -> Icons.Filled.Shield
    MasterId.PRINCESS_SHAYLA -> Icons.Filled.Spa
    MasterId.MASTER_KAKU -> Icons.Filled.SelfImprovement
    MasterId.CAPTAIN_MITCHELL -> Icons.Filled.Waves
    MasterId.DIMITRIA -> Icons.Filled.Visibility
}

/**
 * Individual Master Sanctuary Room — accessible for ALL 6 Masters at any time from the
 * external Terra Venture station view.
 *
 * Houses that Master's bespoke animated Environment Chamber plus their room-scoped:
 * 1. Progression (Levels 1..10 & Milestones)
 * 2. Focus Tree (PASSIVE EFFECTS ONLY — active only when committed to this Master)
 * 3. Challenges (Unique Master-specific objectives — completable when committed)
 */
@Composable
internal fun MasterSanctuaryRoomView(
    master: MasterId,
    profile: PlayerProfile,
    snapshot: MasterProgressSnapshot,
    activeCommittedMaster: MasterId?,
    onBack: () -> Unit,
    onCommitMaster: (String) -> Unit,
    onCompleteChallenge: (String, String) -> Unit,
    onSelectFocusNode: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var roomTab by remember(master.id) { mutableStateOf(MasterRoomTab.PROGRESSION) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("master_room_${master.id}"),
    ) {
        // Room Navigation & Commitment Header
        Surface(
            color = SteelSurface,
            border = BorderStroke(1.dp, master.accentColor.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    onClick = onBack,
                    color = CommandDeck,
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_back_to_station"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Return to Terra Venture exterior",
                            tint = ArcadeNeonCyan,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "STATION",
                            fontFamily = PixelifySansFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArcadeNeonCyan,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = master.masterName.uppercase(),
                        fontFamily = PixelifySansFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = master.roomTitle,
                        fontSize = 9.5.sp,
                        color = master.accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                when {
                    snapshot.isCommitted -> {
                        ArcadePixelBadge(
                            text = "ACTIVE MENTOR",
                            accent = ArcadeNeonEmerald,
                            fontSize = 8.5.sp,
                        )
                    }
                    snapshot.is100PercentComplete -> {
                        ArcadePixelBadge(
                            text = "100% MASTERED",
                            accent = ArcadeNeonGold,
                            fontSize = 8.5.sp,
                        )
                    }
                    snapshot.canSwitchMaster -> {
                        Button(
                            onClick = { onCommitMaster(master.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArcadeNeonGold,
                                contentColor = ObsidianVoid,
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_commit_${master.id}"),
                        ) {
                            Text(
                                text = "COMMIT",
                                fontFamily = PixelifySansFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    else -> {
                        ArcadePixelBadge(
                            text = "VISITING",
                            accent = ArcadeNeonCyan,
                            fontSize = 8.5.sp,
                        )
                    }
                }
            }
        }

        // Bespoke Animated Master Chamber Hero Banner
        MasterEnvironmentChamberHero(
            master = master,
            snapshot = snapshot,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        )

        // Commitment Status Guidance Strip when visiting an uncommitted Master
        if (!snapshot.isCommitted && !snapshot.is100PercentComplete) {
            val guidanceText = when {
                activeCommittedMaster == null ->
                    "NO ACTIVE MENTOR YET • EXPLORE FREELY OR TAP COMMIT TO TRAIN WITH ${master.masterName.uppercase()}"
                snapshot.canSwitchMaster ->
                    "${activeCommittedMaster.masterName.uppercase()} IS 100% MASTERED • TAP COMMIT TO BEGIN TRAINING WITH ${master.masterName.uppercase()}"
                else ->
                    "VISITING CHAMBER • COMMITTED TO ${activeCommittedMaster.masterName.uppercase()} (REACH 100% COMPLETION TO SWITCH)"
            }
            val stripColor = if (snapshot.canSwitchMaster) ArcadeNeonGold else ArcadeNeonCyan
            Surface(
                color = stripColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, stripColor.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 6.dp),
            ) {
                Text(
                    text = guidanceText,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = stripColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        // Room-Scoped 3-Tab Bar: Progression / Focus Tree / Challenges
        val selectedIndex = MasterRoomTab.entries.indexOf(roomTab).coerceAtLeast(0)
        TabRow(
            selectedTabIndex = selectedIndex,
            containerColor = CommandDeck,
            contentColor = master.accentColor,
            indicator = { tabPositions ->
                if (selectedIndex < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                        height = 3.dp,
                        color = master.accentColor,
                    )
                }
            },
        ) {
            MasterRoomTab.entries.forEach { tab ->
                val selected = roomTab == tab
                Tab(
                    selected = selected,
                    onClick = { roomTab = tab },
                    text = {
                        Text(
                            text = tab.label.uppercase(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) master.accentColor else TextSecondary,
                        )
                    },
                    modifier = Modifier.testTag("room_tab_${tab.name.lowercase()}"),
                )
            }
        }

        // Room Section Body
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            when (roomTab) {
                MasterRoomTab.PROGRESSION -> MasterProgressionRoomSection(
                    master = master,
                    snapshot = snapshot,
                )
                MasterRoomTab.FOCUS_TREE -> MasterFocusTreeRoomSection(
                    master = master,
                    profile = profile,
                    isCommitted = snapshot.isCommitted,
                    onSelectNode = { nodeId -> onSelectFocusNode(master.id, nodeId) },
                )
                MasterRoomTab.CHALLENGES -> MasterChallengesRoomSection(
                    master = master,
                    profile = profile,
                    isCommitted = snapshot.isCommitted,
                    onCompleteChallenge = { chId -> onCompleteChallenge(master.id, chId) },
                )
            }
        }
    }
}

/**
 * Bespoke Animated Environment Chamber Banner per Master.
 * Each Master has a distinct architectural layout, palette, lighting, and environmental animation.
 */
@Composable
private fun MasterEnvironmentChamberHero(
    master: MasterId,
    snapshot: MasterProgressSnapshot,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "env_anim_${master.id}")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ambient_pulse",
    )
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ambient_drift",
    )

    val roomPalette = remember(master) {
        when (master) {
            MasterId.ZORDON -> listOf(Color(0xFF07233B), Color(0xFF0B1626), ObsidianVoid)
            MasterId.GOSEI -> listOf(Color(0xFF2B210B), Color(0xFF17130C), ObsidianVoid)
            MasterId.PRINCESS_SHAYLA -> listOf(Color(0xFF092D26), Color(0xFF081B24), ObsidianVoid)
            MasterId.MASTER_KAKU -> listOf(Color(0xFF0A2E1E), Color(0xFF151E16), ObsidianVoid)
            MasterId.CAPTAIN_MITCHELL -> listOf(Color(0xFF082233), Color(0xFF1A1015), ObsidianVoid)
            MasterId.DIMITRIA -> listOf(Color(0xFF1E1038), Color(0xFF0F1329), ObsidianVoid)
        }
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.8.dp, master.accentColor.copy(alpha = pulse)),
        colors = CardDefaults.cardColors(containerColor = roomPalette.first()),
        modifier = modifier
            .height(if (master == MasterId.MASTER_KAKU) 226.dp else 196.dp)
            .testTag("master_environment_chamber_${master.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(roomPalette)),
        ) {
            // Bespoke Architectural Room Layout & Environmental Animation per Master
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val cx = w * 0.5f
                val cy = h * 0.48f
                when (master) {
                    MasterId.ZORDON -> {
                        val tubeW = w * 0.28f
                        drawRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, CyberCyan.copy(alpha = 0.26f * pulse), Color.Transparent),
                                startX = cx - tubeW * 0.6f,
                                endX = cx + tubeW * 0.6f,
                            ),
                            topLeft = Offset(cx - tubeW * 0.6f, 0f),
                            size = Size(tubeW * 1.2f, h),
                        )
                        drawLine(CyberCyan.copy(alpha = 0.48f), Offset(cx - tubeW * 0.45f, 0f), Offset(cx - tubeW * 0.45f, h), 2.5f)
                        drawLine(CyberCyan.copy(alpha = 0.48f), Offset(cx + tubeW * 0.45f, 0f), Offset(cx + tubeW * 0.45f, h), 2.5f)
                        for (i in 0 until 5) {
                            val y = h * 0.24f + i * (h * 0.11f)
                            val barLen = (w * 0.14f) * (0.5f + 0.5f * sin((drift * 2f * PI + i).toFloat()))
                            drawRect(MorphinGold.copy(alpha = 0.28f), Offset(14f, y), Size(barLen, 5f))
                            drawRect(CyberCyan.copy(alpha = 0.28f), Offset(w - 14f - barLen, y), Size(barLen, 5f))
                        }
                        for (i in 0 until 9) {
                            val py = h - ((drift * h + i * h * 0.12f) % h)
                            val px = cx + sin((i * 1.9f + drift * 6f).toDouble()).toFloat() * (tubeW * 0.25f)
                            drawCircle(Color.White.copy(alpha = 0.38f), radius = 2.8f, center = Offset(px, py))
                        }
                    }

                    MasterId.GOSEI -> {
                        val pillarW = w * 0.13f
                        drawRect(Color(0xFF3E3018).copy(alpha = 0.58f), Offset(0f, 0f), Size(pillarW, h))
                        drawRect(Color(0xFF3E3018).copy(alpha = 0.58f), Offset(w - pillarW, 0f), Size(pillarW, h))
                        for (row in 0 until 6) {
                            val ny = h * 0.14f + row * (h * 0.12f)
                            val glow = 0.25f + 0.35f * ((sin((drift * 2f * PI + row * 0.8f).toDouble()).toFloat() + 1f) * 0.5f)
                            drawRect(MorphinGold.copy(alpha = glow), Offset(pillarW * 0.28f, ny), Size(pillarW * 0.44f, 8f))
                            drawRect(DragonEmerald.copy(alpha = glow), Offset(w - pillarW * 0.72f, ny), Size(pillarW * 0.44f, 8f))
                        }
                        drawRect(
                            color = MorphinGold.copy(alpha = 0.24f * pulse),
                            topLeft = Offset(cx - w * 0.26f, h * 0.14f),
                            size = Size(w * 0.52f, h * 0.68f),
                            style = Stroke(width = 2.5f),
                        )
                    }

                    MasterId.PRINCESS_SHAYLA -> {
                        val fallX1 = w * 0.14f
                        val fallX2 = w * 0.86f
                        drawRect(
                            brush = Brush.verticalGradient(listOf(CyberCyan.copy(alpha = 0.30f), DragonEmerald.copy(alpha = 0.08f))),
                            topLeft = Offset(fallX1 - 12f, 0f),
                            size = Size(24f, h * 0.85f),
                        )
                        drawRect(
                            brush = Brush.verticalGradient(listOf(CyberCyan.copy(alpha = 0.30f), DragonEmerald.copy(alpha = 0.08f))),
                            topLeft = Offset(fallX2 - 12f, 0f),
                            size = Size(24f, h * 0.85f),
                        )
                        for (ring in 0 until 4) {
                            val progress = (drift + ring * 0.25f) % 1f
                            val rx = w * (0.12f + progress * 0.34f)
                            val ry = h * (0.06f + progress * 0.14f)
                            drawOval(
                                color = CyberCyan.copy(alpha = (1f - progress) * 0.42f),
                                topLeft = Offset(cx - rx, h * 0.78f - ry),
                                size = Size(rx * 2f, ry * 2f),
                                style = Stroke(width = 2f),
                            )
                        }
                        for (i in 0 until 7) {
                            val px = (w * 0.1f) + ((i * 0.14f + drift * 0.35f) % 0.8f) * w
                            val py = h * (0.20f + 0.58f * ((sin((i * 1.4f + drift * 5f).toDouble()).toFloat() + 1f) * 0.5f))
                            drawCircle(DragonEmerald.copy(alpha = 0.48f), radius = 3.5f, center = Offset(px, py))
                        }
                    }

                    MasterId.MASTER_KAKU -> {
                        val latticeAlpha = 0.18f
                        for (c in 1 until 6) {
                            val x = w * (c.toFloat() / 6f)
                            drawLine(Color(0xFFE5A93C).copy(alpha = latticeAlpha), Offset(x, 0f), Offset(x, h), 1.5f)
                        }
                        for (r in 1 until 6) {
                            val y = h * (r.toFloat() / 6f)
                            drawLine(Color(0xFFE5A93C).copy(alpha = latticeAlpha), Offset(0f, y), Offset(w, y), 1.5f)
                        }
                        val hexR = h * 0.34f
                        for (i in 0 until 6) {
                            val a1 = drift * 2.0 * PI + i * (PI / 3.0)
                            val a2 = drift * 2.0 * PI + (i + 1) * (PI / 3.0)
                            drawLine(
                                color = Color(0xFFE5A93C).copy(alpha = 0.48f * pulse),
                                start = Offset(cx + cos(a1).toFloat() * hexR, cy + sin(a1).toFloat() * hexR),
                                end = Offset(cx + cos(a2).toFloat() * hexR, cy + sin(a2).toFloat() * hexR),
                                strokeWidth = 2.5f,
                            )
                        }
                        drawCircle(Color(0xFF0D5C3A).copy(alpha = 0.28f * pulse), radius = hexR * 0.78f, center = Offset(cx, cy))
                        for (orb in 0 until 3) {
                            val oa = drift * 2.0 * PI + orb * (2.0 * PI / 3.0)
                            drawCircle(
                                Color(0xFFE5A93C).copy(alpha = 0.78f),
                                radius = 4.5f,
                                center = Offset(cx + cos(oa).toFloat() * (hexR * 0.92f), cy + sin(oa).toFloat() * (hexR * 0.92f)),
                            )
                        }
                    }

                    MasterId.CAPTAIN_MITCHELL -> {
                        val portR = minOf(w, h) * 0.44f
                        drawCircle(Color(0xFF0A3954).copy(alpha = 0.38f), radius = portR, center = Offset(cx, cy))
                        drawCircle(MetallicSilver.copy(alpha = 0.45f), radius = portR, center = Offset(cx, cy), style = Stroke(5f))
                        drawCircle(RangerCrimson.copy(alpha = 0.38f * pulse), radius = portR * 0.88f, center = Offset(cx, cy), style = Stroke(2f))
                        val sweepAngle = drift * 2.0 * PI
                        drawLine(
                            color = ArcadeNeonEmerald.copy(alpha = 0.58f),
                            start = Offset(cx, cy),
                            end = Offset(cx + cos(sweepAngle).toFloat() * portR * 0.86f, cy + sin(sweepAngle).toFloat() * portR * 0.86f),
                            strokeWidth = 2.8f,
                        )
                        for (b in 0 until 8) {
                            val by = h - ((drift * h * 1.1f + b * h * 0.14f) % h)
                            val bx = (w * 0.12f) + (b % 2) * (w * 0.76f) + sin((b + drift * 4f).toDouble()).toFloat() * 12f
                            drawCircle(CyberCyan.copy(alpha = 0.40f), radius = 3.5f + (b % 3) * 1.5f, center = Offset(bx, by), style = Stroke(1.5f))
                        }
                    }

                    MasterId.DIMITRIA -> {
                        for (beam in -2..2) {
                            val bx = cx + beam * (w * 0.17f)
                            drawRect(
                                brush = Brush.verticalGradient(listOf(ShadowViolet.copy(alpha = 0.26f * pulse), Color.Transparent)),
                                topLeft = Offset(bx - 7f, 0f),
                                size = Size(14f, h),
                            )
                        }
                        val rOuter = minOf(w, h) * 0.42f
                        val rInner = minOf(w, h) * 0.28f
                        drawCircle(ShadowViolet.copy(alpha = 0.48f), radius = rOuter, center = Offset(cx, cy), style = Stroke(2f))
                        drawCircle(CyberCyan.copy(alpha = 0.48f), radius = rInner, center = Offset(cx, cy), style = Stroke(2f))
                        for (i in 0 until 4) {
                            val a = drift * 2.0 * PI + i * (PI / 2.0)
                            drawCircle(
                                Color.White.copy(alpha = 0.68f),
                                radius = 4f,
                                center = Offset(cx + cos(a).toFloat() * rOuter, cy + sin(a).toFloat() * rOuter),
                            )
                            drawCircle(
                                CyberCyan.copy(alpha = 0.68f),
                                radius = 3.2f,
                                center = Offset(cx + cos(-a).toFloat() * rInner, cy + sin(-a).toFloat() * rInner),
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ArcadePixelBadge(
                        text = master.seasonName.uppercase(),
                        accent = master.secondaryAccent,
                        fontSize = 7.5.sp,
                    )
                    ArcadePixelBadge(
                        text = if (snapshot.currentLevel > 0) "LV.${snapshot.currentLevel}/10 • ${snapshot.completionPercent}%" else "UNCOMMITTED",
                        accent = if (snapshot.is100PercentComplete) ArcadeNeonEmerald else master.accentColor,
                        fontSize = 7.5.sp,
                    )
                }

                // Centerpiece Master Placeholder Emblem + Philosophy
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.88f),
                        border = BorderStroke(2.dp, master.accentColor),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .size(82.dp)
                            .scale(pulse),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = masterPlaceholderIcon(master),
                                    contentDescription = "${master.masterName} placeholder emblem",
                                    tint = master.accentColor,
                                    modifier = Modifier.size(32.dp),
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "MASTER",
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = master.accentColor,
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = master.title.uppercase(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = master.accentColor,
                        )
                        Text(
                            text = "\"${master.philosophyDescription}\"",
                            fontSize = 9.5.sp,
                            lineHeight = 13.sp,
                            color = TextPrimary,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Focus: ${master.specialization}",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ArcadeNeonGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (master == MasterId.MASTER_KAKU) {
                    Surface(
                        color = Color(0xFF0D5C3A).copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, Color(0xFFE5A93C)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            RangerPortraitThumbnail(
                                rangerId = "ranger_turtle",
                                rangerName = "Turtle Ranger",
                                accentColor = Color(0xFFE5A93C),
                                size = 28.dp,
                            )
                            Text(
                                text = "CONFIRMED PROTEGE: TURTLE RANGER • HERMES SHIELD • TOR",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFE5A93C),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                } else {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, master.accentColor.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "RANGER: ${master.pairingRangerTitle}",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = master.accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "ZORD: ${master.pairingZordTitle}",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcadeNeonGold,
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

/**
 * Room-Scoped Progression Tab for the visited Master.
 */
@Composable
private fun MasterProgressionRoomSection(
    master: MasterId,
    snapshot: MasterProgressSnapshot,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, master.accentColor),
            colors = CardDefaults.cardColors(containerColor = ArcadePanelDeep),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (snapshot.currentLevel > 0) {
                            "MASTER LEVEL ${snapshot.currentLevel}/10"
                        } else {
                            "UNCOMMITTED • LEVEL 0/10"
                        },
                        fontFamily = PixelifySansFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonGold,
                    )
                    Text(
                        text = "${snapshot.currentLevelXp}/${TerraVentureCatalog.XP_PER_LEVEL} XP",
                        fontSize = 10.sp,
                        color = ArcadeNeonCyan,
                        fontWeight = FontWeight.Bold,
                    )
                }
                ArcadeSegmentedBar(
                    progress = snapshot.progressFractionToNextLevel,
                    fillColor = master.accentColor,
                    segments = 10,
                    height = 8.dp,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Challenges: ${snapshot.completedChallengesCount}/${snapshot.totalChallengesCount}",
                        fontSize = 9.sp,
                        color = TextSecondary,
                    )
                    Text(
                        text = "Completion: ${snapshot.completionPercent}%",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (snapshot.is100PercentComplete) ArcadeNeonEmerald else TextPrimary,
                    )
                }
            }
        }

        Text(
            text = "${master.masterName.uppercase()} MILESTONES",
            fontFamily = PixelifySansFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = ArcadeNeonCyan,
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val milestones = listOf(
                2 to "Level 2: Novice Focus Tree Tier & Master Title Reward",
                4 to "Level 4: Adept Focus Tier & Signature Weapon Blueprint",
                6 to "Level 6: Master Insignia & High-Tier Passive Authorization",
                8 to "Level 8: Exclusive Zord Unlock (${master.pairingZordTitle})",
                10 to "Level 10: Exclusive Ranger (${master.pairingRangerTitle}) & 100% Legacy",
            )
            items(milestones) { (lvl, desc) ->
                val achieved = snapshot.currentLevel >= lvl
                Surface(
                    color = if (achieved) master.accentColor.copy(alpha = 0.16f) else SteelSurface,
                    border = BorderStroke(1.dp, if (achieved) master.accentColor else BorderSteel),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (achieved) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                            contentDescription = if (achieved) "Milestone reached" else "Milestone locked",
                            tint = if (achieved) ArcadeNeonEmerald else TextSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = desc,
                            fontSize = 9.5.sp,
                            fontWeight = if (achieved) FontWeight.Bold else FontWeight.Normal,
                            color = if (achieved) TextPrimary else TextSecondary,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Room-Scoped Focus Tree Tab for the visited Master.
 * Strictly PASSIVE EFFECTS ONLY. Interactive only for the currently committed Master.
 */
@Composable
private fun MasterFocusTreeRoomSection(
    master: MasterId,
    profile: PlayerProfile,
    isCommitted: Boolean,
    onSelectNode: (String) -> Unit,
) {
    val branches = remember(master) { TerraVentureCatalog.focusBranches[master].orEmpty() }
    val activeNodeId = profile.activeMasterFocusNodes[master.id].orEmpty()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            color = SteelSurface.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, if (isCommitted) ArcadeNeonGold.copy(alpha = 0.6f) else BorderSteel),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (isCommitted) {
                    "PASSIVE EFFECTS ONLY: Select an active passive node below. Only your committed Master's Focus Tree applies in combat."
                } else {
                    "PREVIEW MODE (PASSIVE EFFECTS ONLY): Only your currently committed Master's Focus Tree can be activated. Commit to ${master.masterName} to activate these passives."
                },
                fontSize = 8.8.sp,
                color = if (isCommitted) ArcadeNeonGold else ArcadeNeonCyan,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(branches, key = { it.id }) { branch ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = branch.branchName.uppercase(),
                        fontFamily = PixelifySansFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = master.accentColor,
                    )
                    Text(text = branch.description, fontSize = 8.5.sp, color = TextSecondary)

                    branch.nodes.forEach { node ->
                        val isSelected = activeNodeId == node.id
                        val isActiveInCombat = isSelected && isCommitted
                        Surface(
                            onClick = { if (isCommitted) onSelectNode(node.id) },
                            enabled = isCommitted,
                            color = if (isActiveInCombat) master.accentColor.copy(alpha = 0.22f) else SteelSurface,
                            border = BorderStroke(
                                width = if (isActiveInCombat) 1.8.dp else 1.dp,
                                color = if (isActiveInCombat) ArcadeNeonGold else BorderSteel,
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("focus_node_${node.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "T${node.tier}: ${node.name}",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCommitted) TextPrimary else TextPrimary.copy(alpha = 0.85f),
                                        )
                                        ArcadePixelBadge(text = "PASSIVE", accent = master.accentColor, fontSize = 7.sp)
                                    }
                                    Text(text = node.description, fontSize = 9.sp, color = TextSecondary)
                                }
                                Spacer(Modifier.width(6.dp))
                                when {
                                    isActiveInCombat -> ArcadePixelBadge(text = "ACTIVE", accent = ArcadeNeonEmerald, fontSize = 8.sp)
                                    isSelected -> ArcadePixelBadge(text = "SAVED", accent = TextSecondary, fontSize = 7.5.sp)
                                    !isCommitted -> Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Commit to activate passive",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(16.dp),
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
 * Room-Scoped Challenges Tab for the visited Master.
 * Previewable for all Masters; completable only when committed to this Master.
 */
@Composable
private fun MasterChallengesRoomSection(
    master: MasterId,
    profile: PlayerProfile,
    isCommitted: Boolean,
    onCompleteChallenge: (String) -> Unit,
) {
    val challenges = remember(master) {
        TerraVentureCatalog.challenges.filter { it.masterId == master }
    }
    val completedIds = profile.completedMasterChallengeIds

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!isCommitted) {
            Surface(
                color = SteelSurface.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "PREVIEWING ${master.masterName.uppercase()}'S CHALLENGES: Commit to ${master.masterName} to progress and claim Master XP.",
                    fontSize = 8.8.sp,
                    color = ArcadeNeonCyan,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(challenges, key = { it.id }) { ch ->
                val isDone = completedIds.contains(ch.id)
                val progress = ch.evaluateProgress(profile).coerceAtMost(ch.targetCount)
                Surface(
                    color = if (isDone) ArcadeNeonEmerald.copy(alpha = 0.12f) else SteelSurface,
                    border = BorderStroke(1.dp, if (isDone) ArcadeNeonEmerald else BorderSteel),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ch_item_${ch.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = ch.title,
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                )
                                ArcadePixelBadge(text = "+${ch.xpAward} XP", accent = master.accentColor, fontSize = 7.5.sp)
                            }
                            Text(text = ch.description, fontSize = 9.sp, color = TextSecondary)
                            Text(
                                text = "Progress: $progress / ${ch.targetCount} • ${ch.theme}",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDone) ArcadeNeonEmerald else ArcadeNeonCyan,
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        if (isDone) {
                            ArcadePixelBadge(text = "COMPLETED", accent = ArcadeNeonEmerald, fontSize = 8.sp)
                        } else {
                            Button(
                                onClick = { onCompleteChallenge(ch.id) },
                                enabled = isCommitted,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArcadeNeonGold,
                                    contentColor = ObsidianVoid,
                                    disabledContainerColor = CommandDeck,
                                    disabledContentColor = MetallicSilver,
                                ),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_complete_ch_${ch.id}"),
                            ) {
                                Text(
                                    text = if (isCommitted) "COMPLETE" else "LOCKED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
