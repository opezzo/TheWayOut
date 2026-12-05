package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.combat.ZordArtPreview
import com.example.model.GameCatalog
import com.example.model.MasterChallengeCadence
import com.example.model.MasterId
import com.example.model.MasterProgressSnapshot
import com.example.model.MasterRewardCategory
import com.example.model.MasteredWeaponCatalog
import com.example.model.PairingStatus
import com.example.model.PlayerProfile
import com.example.model.TerraVentureCatalog
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.ArcadeSegmentedBar
import com.example.ui.components.EarthPrimeBladeStyle
import com.example.ui.components.EarthPrimeBladesContainer
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.hd2d.Hd2dSignatureWeaponSprite
import com.example.ui.hd2d.MentorExpressionState
import com.example.ui.hd2d.MentorExpressiveSpritePreview
import com.example.ui.hd2d.MentorSpriteCatalog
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

private data class MasterMilestoneEntry(
    val level: Int,
    val title: String,
    val description: String,
)

private fun masterMilestonesFor(master: MasterId): List<MasterMilestoneEntry> {
    val masteredWeapons = MasteredWeaponCatalog.weaponsForMaster(master)
    val w1 = masteredWeapons.getOrNull(0)?.weapon?.name ?: "Mastered Weapon I"
    val w2 = masteredWeapons.getOrNull(1)?.weapon?.name ?: "Mastered Weapon II"
    val w3 = masteredWeapons.getOrNull(2)?.weapon?.name ?: "Mastered Weapon III"
    val vfxTitle = MasteredWeaponCatalog.uniqueVfxTitleForMaster(master)
    return listOf(
        MasterMilestoneEntry(
            level = 10,
            title = "Sanctuary Resonance (110% Passive)",
            description = "Focus Tree passive potency increases by +10% every 10 Master levels, reaching 200% at Level 100.",
        ),
        MasterMilestoneEntry(
            level = 20,
            title = "Novice Mastery & Initiate Title",
            description = "Unlocks ${master.masterName}'s initiate title and supply cache in the Reward Shop (120% passive potency).",
        ),
        MasterMilestoneEntry(
            level = 25,
            title = "Mastered Weapon I: $w1",
            description = "Unlocks $w1 (Modified Weapon with 2 selectable Master passives) + Crystal & Credit reward pack.",
        ),
        MasterMilestoneEntry(
            level = 40,
            title = "Adept Tier & Weapon Blueprint",
            description = "Unlocks Tier 2 Adept Focus passives and signature weapon blueprint authorization (140% potency).",
        ),
        MasterMilestoneEntry(
            level = 55,
            title = "Mastered Weapon II: $w2",
            description = "Unlocks $w2 (Modified Weapon with 2 selectable Master passives) + Mid-Track Crystal & Alloy pack.",
        ),
        MasterMilestoneEntry(
            level = 60,
            title = "Master Insignia & Signature Passives",
            description = "Awards ${master.masterName}'s insignia and unlocks Tier 3 Signature Focus Tree passives (160% potency).",
        ),
        MasterMilestoneEntry(
            level = 80,
            title = "Tier 4 Grandmaster Passives & Zord: ${master.pairingZordTitle}",
            description = "Unlocks Tier 4 Grandmaster Focus Tree passives and ${master.pairingZordTitle} in the Reward Shop (180% potency).",
        ),
        MasterMilestoneEntry(
            level = 85,
            title = "Mastered Weapon III: $w3",
            description = "Unlocks $w3 (Apex Modified Weapon with 2 selectable Master passives) + Apex Crystal & Core pack.",
        ),
        MasterMilestoneEntry(
            level = 90,
            title = "Unique Cosmetic VFX: $vfxTitle",
            description = "Unlocks ${master.masterName}'s signature strictly cosmetic Ability VFX in the Terra Venture Visual Effects Bay.",
        ),
        MasterMilestoneEntry(
            level = 100,
            title = "Exclusive Ranger: ${master.pairingRangerTitle}",
            description = "Unlocks ${master.pairingRangerTitle}, 200% Peak Focus potency, and completes ${master.masterName}'s Level 100 Legacy.",
        ),
    )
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
 * Houses that Master's bespoke animated Environment Chamber (scaled down cleanly so
 * Focus Tree & Challenges have generous, unobstructed scroll space) plus their room-scoped:
 * 1. Progression (Clickable Level Banner -> Milestones Popup Menu + Master Summary)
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
    onClaimReward: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var roomTab by remember(master.id) { mutableStateOf(MasterRoomTab.PROGRESSION) }
    var showMilestonesDialog by remember(master.id) { mutableStateOf(false) }
    var activeExpression by remember(master.id) { mutableStateOf(MentorExpressionState.DEFAULT_IDLE) }

    val compactChamberMode = roomTab != MasterRoomTab.PROGRESSION

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("master_room_${master.id}"),
    ) {
        // Compact Room Navigation & Commitment Header
        Surface(
            color = SteelSurface,
            border = BorderStroke(1.dp, master.accentColor.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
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
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Return to Terra Venture exterior",
                            tint = ArcadeNeonCyan,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "STATION",
                            fontFamily = PixelifySansFamily,
                            fontSize = 9.5.sp,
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
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = master.roomTitle,
                        fontSize = 9.sp,
                        color = master.accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                when {
                    snapshot.isCommitted -> {
                        ArcadePixelBadge(
                            text = "ACTIVE",
                            accent = ArcadeNeonEmerald,
                            fontSize = 8.sp,
                        )
                    }
                    snapshot.is100PercentComplete -> {
                        ArcadePixelBadge(
                            text = "100% MASTERED",
                            accent = ArcadeNeonGold,
                            fontSize = 8.sp,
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
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_commit_${master.id}"),
                        ) {
                            Text(
                                text = "COMMIT",
                                fontFamily = PixelifySansFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    else -> {
                        ArcadePixelBadge(
                            text = "VISITING",
                            accent = ArcadeNeonCyan,
                            fontSize = 8.sp,
                        )
                    }
                }
            }
        }

        // Compact, Tab-Adaptive Animated Master Chamber Hero Banner
        // Shrinks to a sleek 72dp strip on Focus Tree & Challenges so players have wide, unobstructed scrolling.
        MasterEnvironmentChamberHero(
            master = master,
            snapshot = snapshot,
            compactMode = compactChamberMode,
            expression = activeExpression,
            onSelectExpression = { activeExpression = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 10.dp,
                    vertical = if (compactChamberMode) 4.dp else 6.dp,
                ),
        )

        // Compact Commitment Status Guidance Strip (shown on Progression only; Focus Tree & Challenges
        // embed their contextual notice inside the scrollable list so it never crowds the viewport)
        if (!compactChamberMode && !snapshot.isCommitted && !snapshot.is100PercentComplete) {
            val guidanceText = when {
                activeCommittedMaster == null ->
                    "NO ACTIVE MENTOR • EXPLORE OR TAP COMMIT TO TRAIN WITH ${master.masterName.uppercase()}"
                snapshot.canSwitchMaster ->
                    "${activeCommittedMaster.masterName.uppercase()} 100% COMPLETE • TAP COMMIT TO TRAIN HERE"
                else ->
                    "VISITING • COMMITTED TO ${activeCommittedMaster.masterName.uppercase()} (REACH 100% TO SWITCH)"
            }
            val stripColor = if (snapshot.canSwitchMaster) ArcadeNeonGold else ArcadeNeonCyan
            Surface(
                color = stripColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, stripColor.copy(alpha = 0.50f)),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .padding(bottom = 4.dp),
            ) {
                Text(
                    text = guidanceText,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = stripColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        // Room-Scoped 3-Blade Navigator: Progression / Focus Tree / Challenges
        val roomTabs = MasterRoomTab.entries
        val selectedIndex = roomTabs.indexOf(roomTab).coerceAtLeast(0)
        EarthPrimeBladesContainer(
            items = roomTabs,
            selectedIndex = selectedIndex,
            onSelectIndex = { idx -> roomTab = roomTabs[idx] },
            compactChrome = true,
            showSelectorPills = true,
            pillTestTagFor = { tab -> "room_tab_${tab.name.lowercase()}" },
            testTagPrefix = "master_room",
            styleFor = { tab -> masterRoomBladeStyle(tab, master, snapshot) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 6.dp, vertical = 4.dp),
        ) { tab, _, contentModifier ->
            Box(modifier = contentModifier) {
                when (tab) {
                    MasterRoomTab.PROGRESSION -> MasterProgressionRoomSection(
                        master = master,
                        profile = profile,
                        snapshot = snapshot,
                        onOpenMilestones = { showMilestonesDialog = true },
                        onClaimReward = onClaimReward,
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

    if (showMilestonesDialog) {
        MasterMilestonesDialog(
            master = master,
            snapshot = snapshot,
            onDismiss = { showMilestonesDialog = false },
        )
    }
}

private fun masterRoomBladeStyle(
    tab: MasterRoomTab,
    master: MasterId,
    snapshot: MasterProgressSnapshot,
): EarthPrimeBladeStyle {
    return when (tab) {
        MasterRoomTab.PROGRESSION -> EarthPrimeBladeStyle(
            tagSuffix = tab.name.lowercase(),
            verticalTabLabel = "PROGRESS",
            headerTitle = "${master.masterName} • Progression",
            headerBadge = "LV.${snapshot.currentLevel}/${TerraVentureCatalog.MAX_MASTER_LEVEL}",
            accentColor = master.accentColor,
            secondaryAccent = MorphinGold,
            bodyTopColor = Color(0xFF141B2B),
            bodyMidColor = Color(0xFF0E1420),
            bodyBottomColor = ObsidianVoid,
        )
        MasterRoomTab.FOCUS_TREE -> EarthPrimeBladeStyle(
            tagSuffix = tab.name.lowercase(),
            verticalTabLabel = "FOCUS TREE",
            headerTitle = "${master.masterName} • Focus Tree",
            headerBadge = if (snapshot.isCommitted) "ACTIVE" else "PREVIEW",
            accentColor = ArcadeNeonCyan,
            secondaryAccent = master.accentColor,
            bodyTopColor = Color(0xFF10202C),
            bodyMidColor = Color(0xFF0C1520),
            bodyBottomColor = ObsidianVoid,
        )
        MasterRoomTab.CHALLENGES -> EarthPrimeBladeStyle(
            tagSuffix = tab.name.lowercase(),
            verticalTabLabel = "CHALLENGES",
            headerTitle = "${master.masterName} • Challenges",
            headerBadge = "${snapshot.completionPercent}%",
            accentColor = ArcadeNeonGold,
            secondaryAccent = master.accentColor,
            bodyTopColor = Color(0xFF1B1912),
            bodyMidColor = Color(0xFF121218),
            bodyBottomColor = ObsidianVoid,
        )
    }
}

/**
 * Bespoke Animated Environment Chamber Banner per Master.
 * Adapts cleanly between a streamlined Progression showcase (132-142dp) and a slim
 * atmospheric header strip (72dp) on Focus Tree & Challenges so lists remain completely unobstructed.
 */
@Composable
private fun MasterEnvironmentChamberHero(
    master: MasterId,
    snapshot: MasterProgressSnapshot,
    compactMode: Boolean,
    expression: MentorExpressionState,
    onSelectExpression: (MentorExpressionState) -> Unit,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "env_anim_${master.id}")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.90f,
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

    val targetHeight = when {
        compactMode -> 74.dp
        master == MasterId.MASTER_KAKU -> 178.dp
        else -> 168.dp
    }
    val animatedHeight by animateDpAsState(
        targetValue = targetHeight,
        animationSpec = spring(stiffness = 480f),
        label = "chamber_hero_height",
    )

    Card(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, master.accentColor.copy(alpha = pulse)),
        colors = CardDefaults.cardColors(containerColor = roomPalette.first()),
        modifier = modifier
            .height(animatedHeight)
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
                val cy = h * 0.5f
                when (master) {
                    MasterId.ZORDON -> {
                        val tubeW = w * 0.26f
                        drawRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, CyberCyan.copy(alpha = 0.24f * pulse), Color.Transparent),
                                startX = cx - tubeW * 0.6f,
                                endX = cx + tubeW * 0.6f,
                            ),
                            topLeft = Offset(cx - tubeW * 0.6f, 0f),
                            size = Size(tubeW * 1.2f, h),
                        )
                        drawLine(CyberCyan.copy(alpha = 0.45f), Offset(cx - tubeW * 0.45f, 0f), Offset(cx - tubeW * 0.45f, h), 2f)
                        drawLine(CyberCyan.copy(alpha = 0.45f), Offset(cx + tubeW * 0.45f, 0f), Offset(cx + tubeW * 0.45f, h), 2f)
                        for (i in 0 until 4) {
                            val y = h * 0.22f + i * (h * 0.16f)
                            val barLen = (w * 0.13f) * (0.5f + 0.5f * sin((drift * 2f * PI + i).toFloat()))
                            drawRect(MorphinGold.copy(alpha = 0.26f), Offset(12f, y), Size(barLen, 4f))
                            drawRect(CyberCyan.copy(alpha = 0.26f), Offset(w - 12f - barLen, y), Size(barLen, 4f))
                        }
                        for (i in 0 until 7) {
                            val py = h - ((drift * h + i * h * 0.15f) % h)
                            val px = cx + sin((i * 1.9f + drift * 6f).toDouble()).toFloat() * (tubeW * 0.24f)
                            drawCircle(Color.White.copy(alpha = 0.35f), radius = 2.4f, center = Offset(px, py))
                        }
                    }

                    MasterId.GOSEI -> {
                        val pillarW = w * 0.12f
                        drawRect(Color(0xFF3E3018).copy(alpha = 0.55f), Offset(0f, 0f), Size(pillarW, h))
                        drawRect(Color(0xFF3E3018).copy(alpha = 0.55f), Offset(w - pillarW, 0f), Size(pillarW, h))
                        for (row in 0 until 5) {
                            val ny = h * 0.14f + row * (h * 0.16f)
                            val glow = 0.25f + 0.32f * ((sin((drift * 2f * PI + row * 0.8f).toDouble()).toFloat() + 1f) * 0.5f)
                            drawRect(MorphinGold.copy(alpha = glow), Offset(pillarW * 0.28f, ny), Size(pillarW * 0.44f, 6f))
                            drawRect(DragonEmerald.copy(alpha = glow), Offset(w - pillarW * 0.72f, ny), Size(pillarW * 0.44f, 6f))
                        }
                        drawRect(
                            color = MorphinGold.copy(alpha = 0.22f * pulse),
                            topLeft = Offset(cx - w * 0.26f, h * 0.12f),
                            size = Size(w * 0.52f, h * 0.74f),
                            style = Stroke(width = 2f),
                        )
                    }

                    MasterId.PRINCESS_SHAYLA -> {
                        val fallX1 = w * 0.14f
                        val fallX2 = w * 0.86f
                        drawRect(
                            brush = Brush.verticalGradient(listOf(CyberCyan.copy(alpha = 0.28f), DragonEmerald.copy(alpha = 0.08f))),
                            topLeft = Offset(fallX1 - 10f, 0f),
                            size = Size(20f, h * 0.86f),
                        )
                        drawRect(
                            brush = Brush.verticalGradient(listOf(CyberCyan.copy(alpha = 0.28f), DragonEmerald.copy(alpha = 0.08f))),
                            topLeft = Offset(fallX2 - 10f, 0f),
                            size = Size(20f, h * 0.86f),
                        )
                        for (ring in 0 until 3) {
                            val progress = (drift + ring * 0.33f) % 1f
                            val rx = w * (0.12f + progress * 0.30f)
                            val ry = h * (0.07f + progress * 0.14f)
                            drawOval(
                                color = CyberCyan.copy(alpha = (1f - progress) * 0.38f),
                                topLeft = Offset(cx - rx, h * 0.76f - ry),
                                size = Size(rx * 2f, ry * 2f),
                                style = Stroke(width = 1.8f),
                            )
                        }
                        for (i in 0 until 6) {
                            val px = (w * 0.1f) + ((i * 0.15f + drift * 0.35f) % 0.8f) * w
                            val py = h * (0.18f + 0.60f * ((sin((i * 1.4f + drift * 5f).toDouble()).toFloat() + 1f) * 0.5f))
                            drawCircle(DragonEmerald.copy(alpha = 0.45f), radius = 3f, center = Offset(px, py))
                        }
                    }

                    MasterId.MASTER_KAKU -> {
                        val latticeAlpha = 0.16f
                        for (c in 1 until 6) {
                            val x = w * (c.toFloat() / 6f)
                            drawLine(Color(0xFFE5A93C).copy(alpha = latticeAlpha), Offset(x, 0f), Offset(x, h), 1.4f)
                        }
                        for (r in 1 until 5) {
                            val y = h * (r.toFloat() / 5f)
                            drawLine(Color(0xFFE5A93C).copy(alpha = latticeAlpha), Offset(0f, y), Offset(w, y), 1.4f)
                        }
                        val hexR = h * 0.36f
                        for (i in 0 until 6) {
                            val a1 = drift * 2.0 * PI + i * (PI / 3.0)
                            val a2 = drift * 2.0 * PI + (i + 1) * (PI / 3.0)
                            drawLine(
                                color = Color(0xFFE5A93C).copy(alpha = 0.45f * pulse),
                                start = Offset(cx + cos(a1).toFloat() * hexR, cy + sin(a1).toFloat() * hexR),
                                end = Offset(cx + cos(a2).toFloat() * hexR, cy + sin(a2).toFloat() * hexR),
                                strokeWidth = 2f,
                            )
                        }
                        drawCircle(Color(0xFF0D5C3A).copy(alpha = 0.25f * pulse), radius = hexR * 0.78f, center = Offset(cx, cy))
                        for (orb in 0 until 3) {
                            val oa = drift * 2.0 * PI + orb * (2.0 * PI / 3.0)
                            drawCircle(
                                Color(0xFFE5A93C).copy(alpha = 0.75f),
                                radius = 3.5f,
                                center = Offset(cx + cos(oa).toFloat() * (hexR * 0.92f), cy + sin(oa).toFloat() * (hexR * 0.92f)),
                            )
                        }
                    }

                    MasterId.CAPTAIN_MITCHELL -> {
                        val portR = minOf(w, h) * 0.42f
                        drawCircle(Color(0xFF0A3954).copy(alpha = 0.36f), radius = portR, center = Offset(cx, cy))
                        drawCircle(MetallicSilver.copy(alpha = 0.42f), radius = portR, center = Offset(cx, cy), style = Stroke(4f))
                        drawCircle(RangerCrimson.copy(alpha = 0.36f * pulse), radius = portR * 0.88f, center = Offset(cx, cy), style = Stroke(1.8f))
                        val sweepAngle = drift * 2.0 * PI
                        drawLine(
                            color = ArcadeNeonEmerald.copy(alpha = 0.55f),
                            start = Offset(cx, cy),
                            end = Offset(cx + cos(sweepAngle).toFloat() * portR * 0.84f, cy + sin(sweepAngle).toFloat() * portR * 0.84f),
                            strokeWidth = 2.4f,
                        )
                        for (b in 0 until 6) {
                            val by = h - ((drift * h * 1.1f + b * h * 0.17f) % h)
                            val bx = (w * 0.12f) + (b % 2) * (w * 0.76f) + sin((b + drift * 4f).toDouble()).toFloat() * 10f
                            drawCircle(CyberCyan.copy(alpha = 0.38f), radius = 3f + (b % 3) * 1.2f, center = Offset(bx, by), style = Stroke(1.3f))
                        }
                    }

                    MasterId.DIMITRIA -> {
                        for (beam in -2..2) {
                            val bx = cx + beam * (w * 0.17f)
                            drawRect(
                                brush = Brush.verticalGradient(listOf(ShadowViolet.copy(alpha = 0.24f * pulse), Color.Transparent)),
                                topLeft = Offset(bx - 6f, 0f),
                                size = Size(12f, h),
                            )
                        }
                        val rOuter = minOf(w, h) * 0.42f
                        val rInner = minOf(w, h) * 0.27f
                        drawCircle(ShadowViolet.copy(alpha = 0.45f), radius = rOuter, center = Offset(cx, cy), style = Stroke(1.8f))
                        drawCircle(CyberCyan.copy(alpha = 0.45f), radius = rInner, center = Offset(cx, cy), style = Stroke(1.8f))
                        for (i in 0 until 4) {
                            val a = drift * 2.0 * PI + i * (PI / 2.0)
                            drawCircle(
                                Color.White.copy(alpha = 0.65f),
                                radius = 3.2f,
                                center = Offset(cx + cos(a).toFloat() * rOuter, cy + sin(a).toFloat() * rOuter),
                            )
                            drawCircle(
                                CyberCyan.copy(alpha = 0.65f),
                                radius = 2.6f,
                                center = Offset(cx + cos(-a).toFloat() * rInner, cy + sin(-a).toFloat() * rInner),
                            )
                        }
                    }
                }
            }

            if (compactMode) {
                // Sleek 72dp chamber strip for Focus Tree & Challenges — maximizes scroll viewport!
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.88f),
                        border = BorderStroke(1.5.dp, master.accentColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(50.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            MentorExpressiveSpritePreview(
                                master = master,
                                expression = expression,
                                size = 46.dp,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = master.title.uppercase(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = master.accentColor,
                            maxLines = 1,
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

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        ArcadePixelBadge(
                            text = if (snapshot.currentLevel > 0) "LV.${snapshot.currentLevel}/${TerraVentureCatalog.MAX_MASTER_LEVEL}" else "LV.0/${TerraVentureCatalog.MAX_MASTER_LEVEL}",
                            accent = if (snapshot.is100PercentComplete) ArcadeNeonEmerald else master.accentColor,
                            fontSize = 7.5.sp,
                        )
                        Text(
                            text = "${snapshot.completionPercent}% COMPLETE",
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                        )
                    }
                }
            } else {
                // Compact Progression showcase (134dp / 144dp for Kaku) — rich atmosphere, zero bloat
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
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
                            fontSize = 7.sp,
                        )
                        ArcadePixelBadge(
                            text = if (snapshot.currentLevel > 0) "LV.${snapshot.currentLevel}/${TerraVentureCatalog.MAX_MASTER_LEVEL} • ${snapshot.completionPercent}%" else "UNCOMMITTED",
                            accent = if (snapshot.is100PercentComplete) ArcadeNeonEmerald else master.accentColor,
                            fontSize = 7.sp,
                        )
                    }

                    val mentorSpec = remember(master) { MentorSpriteCatalog.specFor(master) }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        // Slightly larger front-facing non-combat expressive Mentor sprite showcase
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.90f),
                            border = BorderStroke(1.8.dp, master.accentColor),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .size(70.dp)
                                .testTag("mentor_sprite_preview_${master.id}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                MentorExpressiveSpritePreview(
                                    master = master,
                                    expression = expression,
                                    size = 66.dp,
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "${master.title.uppercase()} • ${mentorSpec.personalityIdleTitle.uppercase()}",
                                fontFamily = PixelifySansFamily,
                                fontSize = 8.8.sp,
                                fontWeight = FontWeight.Bold,
                                color = master.accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "\"${master.philosophyDescription}\"",
                                fontSize = 8.6.sp,
                                lineHeight = 11.2.sp,
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            // Interactive front-facing expression preview strip (Default / Happy / Sad / Serious)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 2.dp),
                            ) {
                                listOf(
                                    MentorExpressionState.DEFAULT_IDLE,
                                    MentorExpressionState.HAPPY,
                                    MentorExpressionState.SAD,
                                    MentorExpressionState.SERIOUS,
                                ).forEach { state ->
                                    val selectedExpr = expression == state
                                    Surface(
                                        onClick = { onSelectExpression(state) },
                                        color = if (selectedExpr) master.accentColor.copy(alpha = 0.28f) else ObsidianVoid.copy(alpha = 0.78f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selectedExpr) ArcadeNeonGold else BorderSteel,
                                        ),
                                        shape = RoundedCornerShape(5.dp),
                                        modifier = Modifier.testTag("mentor_expr_${master.id}_${state.stateKey}"),
                                    ) {
                                        Text(
                                            text = state.shortChip,
                                            fontFamily = PixelifySansFamily,
                                            fontSize = 6.8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selectedExpr) ArcadeNeonGold else TextSecondary,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (master == MasterId.MASTER_KAKU) {
                        Surface(
                            color = Color(0xFF0D5C3A).copy(alpha = 0.48f),
                            border = BorderStroke(1.dp, Color(0xFFE5A93C)),
                            shape = RoundedCornerShape(7.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                RangerPortraitThumbnail(
                                    rangerId = "ranger_turtle",
                                    rangerName = "Turtle Ranger",
                                    accentColor = Color(0xFFE5A93C),
                                    size = 22.dp,
                                )
                                Text(
                                    text = "CONFIRMED PROTEGE: TURTLE RANGER • HERMES SHIELD • TOR",
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFE5A93C),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else if (master == MasterId.CAPTAIN_MITCHELL) {
                        Surface(
                            color = Color(0xFF1E293B).copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, MorphinGold),
                            shape = RoundedCornerShape(7.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                RangerPortraitThumbnail(
                                    rangerId = "ranger_titanium",
                                    rangerName = "Titanium Ranger",
                                    accentColor = MorphinGold,
                                    size = 22.dp,
                                )
                                GameCatalog.getZord("zord_max_solarzord")?.let { solarDef ->
                                    ZordArtPreview(
                                        zordId = solarDef.id,
                                        zordName = solarDef.name,
                                        primaryColor = solarDef.color,
                                        accentColor = solarDef.accentColor,
                                        formId = "warrior",
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Text(
                                    text = "CONFIRMED PROTEGE: TITANIUM RANGER • TITANIUM LASER • MAX SOLARZORD",
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else {
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, master.accentColor.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(7.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "RANGER: ${master.pairingRangerTitle}",
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = master.accentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "ZORD: ${master.pairingZordTitle}",
                                    fontSize = 7.5.sp,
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
}

/**
 * Room-Scoped Progression Tab for the visited Master.
 * Pressing the Master Level Banner opens the dedicated Milestones popup menu.
 */
@Composable
private fun MasterProgressionRoomSection(
    master: MasterId,
    profile: PlayerProfile,
    snapshot: MasterProgressSnapshot,
    onOpenMilestones: () -> Unit,
    onClaimReward: (String) -> Unit = {},
) {
    val milestones = remember(master) { masterMilestonesFor(master) }
    val unlockedMilestonesCount = milestones.count { snapshot.currentLevel >= it.level }
    val nextMilestone = milestones.firstOrNull { snapshot.currentLevel < it.level }

    val activeNodeId = profile.activeMasterFocusNodes[master.id].orEmpty()
    val activeNode = remember(master, activeNodeId) {
        TerraVentureCatalog.focusBranches[master]
            .orEmpty()
            .flatMap { it.nodes }
            .firstOrNull { it.id == activeNodeId }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Clickable Master Level Banner — Opens the Milestones Popup Menu
        item(key = "level_banner") {
            Card(
                onClick = onOpenMilestones,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.6.dp, master.accentColor),
                colors = CardDefaults.cardColors(containerColor = ArcadePanelDeep),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("master_level_banner_${master.id}"),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (snapshot.currentLevel > 0) {
                                "MASTER LEVEL ${snapshot.currentLevel}/${TerraVentureCatalog.MAX_MASTER_LEVEL}"
                            } else {
                                "UNCOMMITTED • LEVEL 0/${TerraVentureCatalog.MAX_MASTER_LEVEL}"
                            },
                            fontFamily = PixelifySansFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArcadeNeonGold,
                        )
                        Text(
                            text = if (snapshot.isMaxLevel) {
                                "MAX LEVEL"
                            } else {
                                "${snapshot.currentLevelXp}/${snapshot.xpForNextLevel} XP"
                            },
                            fontSize = 10.sp,
                            color = if (snapshot.isMaxLevel) ArcadeNeonEmerald else ArcadeNeonCyan,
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
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Permanent: ${snapshot.completedChallengesCount}/${snapshot.totalChallengesCount} • Daily: ${snapshot.completedDailyCount}/${snapshot.totalDailyCount} • Weekly: ${snapshot.completedWeeklyCount}/${snapshot.totalWeeklyCount}",
                            fontSize = 8.2.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (snapshot.is100PercentComplete) ArcadeNeonEmerald else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )

                        Surface(
                            color = master.accentColor.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, master.accentColor.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = "Open milestones",
                                    tint = ArcadeNeonGold,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "MILESTONES ($unlockedMilestonesCount/${milestones.size})",
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = master.accentColor,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Next Milestone Preview Card (also taps straight into Milestones Popup)
        item(key = "next_milestone_preview") {
            Surface(
                onClick = onOpenMilestones,
                color = SteelSurface,
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_open_milestones_preview_${master.id}"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (nextMilestone == null) Icons.Filled.CheckCircle else Icons.Filled.EmojiEvents,
                        contentDescription = "Next milestone status",
                        tint = if (nextMilestone == null) ArcadeNeonEmerald else ArcadeNeonGold,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = if (nextMilestone == null) {
                                "ALL MILESTONES UNLOCKED"
                            } else {
                                "NEXT MILESTONE • LEVEL ${nextMilestone.level}"
                            },
                            fontFamily = PixelifySansFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (nextMilestone == null) ArcadeNeonEmerald else ArcadeNeonCyan,
                        )
                        Text(
                            text = nextMilestone?.title ?: "${master.masterName}'s Legacy Rewards fully unlocked.",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "View all milestones",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Active Focus Passive Summary Card
        item(key = "active_focus_summary") {
            Surface(
                color = SteelSurface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (activeNode != null && snapshot.isCommitted) master.accentColor.copy(alpha = 0.7f) else BorderSteel,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "SELECTED FOCUS PASSIVE",
                            fontFamily = PixelifySansFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = master.accentColor,
                        )
                        ArcadePixelBadge(
                            text = when {
                                activeNode != null && snapshot.isCommitted -> "ACTIVE IN COMBAT"
                                activeNode != null -> "SAVED"
                                else -> "NONE SELECTED"
                            },
                            accent = if (activeNode != null && snapshot.isCommitted) ArcadeNeonEmerald else TextSecondary,
                            fontSize = 7.5.sp,
                        )
                    }
                    if (activeNode != null) {
                        val potencyPct = TerraVentureCatalog.passiveScalePercent(snapshot.currentLevel)
                        Text(
                            text = "T${activeNode.tier}: ${activeNode.name} • ${potencyPct}% Potency",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                        )
                        Text(
                            text = "${activeNode.description} (Base: ${activeNode.statSummary} • Scaled by Master Level 1–100)",
                            fontSize = 9.5.sp,
                            lineHeight = 13.5.sp,
                            color = TextSecondary,
                        )
                    } else {
                        Text(
                            text = "Open the Focus Tree tab to inspect and activate a passive effect for ${master.masterName}.",
                            fontSize = 9.5.sp,
                            lineHeight = 13.5.sp,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }

        // Master Signature Rewards Showcase & Direct Claim Controls
        item(key = "legacy_pairing_summary") {
            val masterRewards = remember(master) {
                TerraVentureCatalog.rewardsByMaster[master]
                    .orEmpty()
                    .filter {
                        it.category == MasterRewardCategory.WEAPON ||
                            it.isMasteredWeapon ||
                            it.isMasterVfx ||
                            it.isExclusiveZord ||
                            it.isExclusiveRanger ||
                            it.isLegacy
                    }
            }
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.2.dp, master.accentColor.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("master_signature_rewards_${master.id}"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${master.masterName.uppercase()} SIGNATURE REWARDS",
                            fontFamily = PixelifySansFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArcadeNeonGold,
                        )
                        ArcadePixelBadge(
                            text = if (master.pairingStatus == PairingStatus.CONFIRMED) "CONFIRMED" else "PROPOSED",
                            accent = if (master.pairingStatus == PairingStatus.CONFIRMED) ArcadeNeonEmerald else ArcadeNeonCyan,
                            fontSize = 7.sp,
                        )
                    }

                    masterRewards.forEach { rew ->
                        val isClaimed = profile.claimedMasterRewardIds.contains(rew.id)
                        val isUnlocked = if (rew.isLegacy) {
                            snapshot.is100PercentComplete
                        } else {
                            snapshot.is100PercentComplete || snapshot.currentLevel >= rew.requiredLevel
                        }
                        val canClaim = isUnlocked && !isClaimed
                        val rangerDef = if (rew.isExclusiveRanger) GameCatalog.getRanger(rew.targetId) else null
                        val zordDef = if (rew.isExclusiveZord) GameCatalog.getZord(rew.targetId) else null
                        val masteredWeaponDef = if (rew.isMasteredWeapon) {
                            MasteredWeaponCatalog.weaponById(rew.masteredWeaponId.ifBlank { rew.targetId })
                        } else {
                            null
                        }
                        val showWeaponArt = (rew.category == MasterRewardCategory.WEAPON &&
                            master.pairingStatus == PairingStatus.CONFIRMED &&
                            GameCatalog.getRanger(master.proposedRangerId) != null) ||
                            masteredWeaponDef != null

                        Surface(
                            color = if (isClaimed) ArcadeNeonEmerald.copy(alpha = 0.10f) else SteelSurface,
                            border = BorderStroke(
                                width = 1.dp,
                                color = when {
                                    isClaimed -> ArcadeNeonEmerald.copy(alpha = 0.65f)
                                    canClaim -> ArcadeNeonGold
                                    else -> BorderSteel
                                },
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("room_rew_item_${rew.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                when {
                                    rangerDef != null -> {
                                        RangerPortraitThumbnail(
                                            rangerId = rangerDef.id,
                                            rangerName = rangerDef.name,
                                            accentColor = master.secondaryAccent,
                                            size = 42.dp,
                                            locked = !isUnlocked && !isClaimed,
                                            fallbackDef = rangerDef,
                                        )
                                    }
                                    zordDef != null -> {
                                        Surface(
                                            color = ObsidianVoid,
                                            border = BorderStroke(1.dp, master.secondaryAccent.copy(alpha = 0.6f)),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.size(42.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                ZordArtPreview(
                                                    zordId = zordDef.id,
                                                    zordName = zordDef.name,
                                                    primaryColor = zordDef.color,
                                                    accentColor = zordDef.accentColor,
                                                    formId = if (zordDef.id == "zord_max_solarzord") "warrior" else "",
                                                    modifier = Modifier.size(38.dp),
                                                )
                                            }
                                        }
                                    }
                                    showWeaponArt -> {
                                        Hd2dSignatureWeaponSprite(
                                            rangerId = masteredWeaponDef?.rangerId ?: master.proposedRangerId,
                                            size = 40.dp,
                                            showArcadeFrame = true,
                                            accentOverride = masteredWeaponDef?.primaryColor ?: master.secondaryAccent,
                                            animateGlow = canClaim,
                                        )
                                    }
                                    rew.isMasterVfx -> {
                                        Surface(
                                            color = ObsidianVoid,
                                            border = BorderStroke(1.2.dp, master.accentColor),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.size(40.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.AutoAwesome,
                                                    contentDescription = rew.title,
                                                    tint = master.accentColor,
                                                    modifier = Modifier.size(22.dp),
                                                )
                                            }
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = rew.title,
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isUnlocked || isClaimed) TextPrimary else TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = if (rew.isLegacy) "100% Mastery • ${rew.description}" else "Master Lv.${rew.requiredLevel} • ${rew.description}",
                                        fontSize = 8.2.sp,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                if (isClaimed) {
                                    ArcadePixelBadge(
                                        text = "CLAIMED",
                                        accent = ArcadeNeonEmerald,
                                        fontSize = 7.5.sp,
                                    )
                                } else {
                                    Button(
                                        onClick = { onClaimReward(rew.id) },
                                        enabled = canClaim,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ArcadeNeonGold,
                                            contentColor = ObsidianVoid,
                                            disabledContainerColor = ObsidianVoid,
                                            disabledContentColor = MetallicSilver,
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("room_claim_rew_${rew.id}"),
                                    ) {
                                        Text(
                                            text = if (canClaim) "CLAIM" else if (rew.isLegacy) "100%" else "LV.${rew.requiredLevel}",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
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
}

/**
 * Dedicated Milestones Popup Menu opened by pressing the Level Banner in a Master's Progression tab.
 */
@Composable
private fun MasterMilestonesDialog(
    master: MasterId,
    snapshot: MasterProgressSnapshot,
    onDismiss: () -> Unit,
) {
    val milestones = remember(master) { masterMilestonesFor(master) }
    val unlockedCount = milestones.count { snapshot.currentLevel >= it.level }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.8.dp, master.accentColor),
            colors = CardDefaults.cardColors(containerColor = ArcadePanelDeep),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
                .heightIn(max = 560.dp)
                .testTag("master_milestones_dialog_${master.id}"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Dialog Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Master milestones",
                            tint = ArcadeNeonGold,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "${master.masterName.uppercase()} MILESTONES",
                                fontFamily = PixelifySansFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcadeNeonGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Level ${snapshot.currentLevel}/${TerraVentureCatalog.MAX_MASTER_LEVEL} • $unlockedCount/${milestones.size} Unlocked",
                                fontSize = 9.5.sp,
                                color = ArcadeNeonCyan,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_close_milestones_icon"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close milestones popup",
                            tint = TextSecondary,
                        )
                    }
                }

                ArcadeSegmentedBar(
                    progress = unlockedCount.toFloat() / milestones.size.coerceAtLeast(1).toFloat(),
                    fillColor = master.accentColor,
                    segments = milestones.size,
                    height = 8.dp,
                )

                // Spacious Scrollable Milestones List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .testTag("master_milestones_list_${master.id}"),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    items(milestones, key = { it.level }) { entry ->
                        val achieved = snapshot.currentLevel >= entry.level
                        Surface(
                            color = if (achieved) master.accentColor.copy(alpha = 0.16f) else SteelSurface,
                            border = BorderStroke(
                                width = if (achieved) 1.4.dp else 1.dp,
                                color = if (achieved) master.accentColor else BorderSteel,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("milestone_item_${master.id}_lv${entry.level}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    color = if (achieved) ArcadeNeonEmerald.copy(alpha = 0.2f) else CommandDeck,
                                    border = BorderStroke(
                                        1.dp,
                                        if (achieved) ArcadeNeonEmerald else BorderSteel,
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.size(width = 58.dp, height = 40.dp),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(
                                            text = "LV.${entry.level}",
                                            fontFamily = PixelifySansFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (achieved) ArcadeNeonEmerald else ArcadeNeonGold,
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = entry.title,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (achieved) TextPrimary else TextPrimary.copy(alpha = 0.85f),
                                    )
                                    Text(
                                        text = entry.description,
                                        fontSize = 9.5.sp,
                                        lineHeight = 13.sp,
                                        color = TextSecondary,
                                    )
                                }

                                Icon(
                                    imageVector = if (achieved) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                                    contentDescription = if (achieved) "Milestone reached" else "Milestone locked",
                                    tint = if (achieved) ArcadeNeonEmerald else TextSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                // Dismiss Button
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CommandDeck,
                        contentColor = ArcadeNeonCyan,
                    ),
                    border = BorderStroke(1.dp, ArcadeNeonCyan.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_close_milestones_dialog"),
                ) {
                    Text(
                        text = "CLOSE MILESTONES",
                        fontFamily = PixelifySansFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

/**
 * Room-Scoped Focus Tree Tab for the visited Master.
 * Strictly PASSIVE EFFECTS ONLY. Interactive only for the currently committed Master.
 * Contextual notice scrolls with the list so players have full, unobstructed space to browse every branch.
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
    val snapshot = remember(profile, master) { TerraVentureCatalog.computeSnapshot(master, profile) }
    val currentLevel = snapshot.currentLevel
    val potencyPct = TerraVentureCatalog.passiveScalePercent(currentLevel)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("focus_tree_list_${master.id}"),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "focus_tree_notice") {
            Surface(
                color = SteelSurface.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, if (isCommitted) ArcadeNeonGold.copy(alpha = 0.55f) else BorderSteel),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (isCommitted) {
                        "PASSIVE EFFECTS ONLY • POTENCY $potencyPct% (LV.$currentLevel/${TerraVentureCatalog.MAX_MASTER_LEVEL}): Tier 1 (Lv.1), Tier 2 (Lv.40), Tier 3 (Lv.60), Tier 4 Grandmaster (Lv.80). Potency scales +10% every 10 levels up to 200%."
                    } else {
                        "PREVIEW MODE (PASSIVE EFFECTS ONLY): Commit to ${master.masterName} to activate passives across Tiers 1–4 (Lv.1 / Lv.40 / Lv.60 / Lv.80; scales to 200% at Lv.100)."
                    },
                    fontSize = 9.sp,
                    lineHeight = 13.sp,
                    color = if (isCommitted) ArcadeNeonGold else ArcadeNeonCyan,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                )
            }
        }

        items(branches, key = { it.id }) { branch ->
            Surface(
                color = CommandDeck.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, master.accentColor.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = branch.branchName.uppercase(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = master.accentColor,
                        )
                        Text(
                            text = branch.description,
                            fontSize = 9.sp,
                            lineHeight = 13.sp,
                            color = TextSecondary,
                        )
                    }

                    branch.nodes.forEach { node ->
                        val isUnlockedForLevel = currentLevel >= node.requiredLevel
                        val isSelectable = isCommitted && isUnlockedForLevel
                        val isSelected = activeNodeId == node.id
                        val isActiveInCombat = isSelected && isSelectable
                        val tierAccent = if (node.tier >= 4) ArcadeNeonGold else master.accentColor
                        Surface(
                            onClick = { if (isSelectable) onSelectNode(node.id) },
                            enabled = isSelectable,
                            color = when {
                                isActiveInCombat -> tierAccent.copy(alpha = 0.22f)
                                node.tier >= 4 -> ArcadePanelDeep
                                else -> SteelSurface
                            },
                            border = BorderStroke(
                                width = if (isActiveInCombat || node.tier >= 4) 1.6.dp else 1.dp,
                                color = when {
                                    isActiveInCombat -> ArcadeNeonGold
                                    node.tier >= 4 && isUnlockedForLevel -> ArcadeNeonGold.copy(alpha = 0.70f)
                                    node.tier >= 4 -> ArcadeNeonGold.copy(alpha = 0.32f)
                                    else -> BorderSteel
                                },
                            ),
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("focus_node_${node.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = "T${node.tier}: ${node.name}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelectable) {
                                                if (node.tier >= 4) ArcadeNeonGold else TextPrimary
                                            } else {
                                                TextPrimary.copy(alpha = 0.72f)
                                            },
                                        )
                                        ArcadePixelBadge(
                                            text = when {
                                                node.tier >= 4 -> "T4 GRANDMASTER • LV.${node.requiredLevel}+"
                                                node.requiredLevel <= 1 -> "PASSIVE"
                                                else -> "LV.${node.requiredLevel}+"
                                            },
                                            accent = if (isUnlockedForLevel) tierAccent else TextSecondary,
                                            fontSize = 7.sp,
                                        )
                                    }
                                    Text(
                                        text = node.description,
                                        fontSize = 9.5.sp,
                                        lineHeight = 13.5.sp,
                                        color = TextSecondary,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                when {
                                    isActiveInCombat -> ArcadePixelBadge(
                                        text = "ACTIVE",
                                        accent = ArcadeNeonEmerald,
                                        fontSize = 8.sp,
                                    )
                                    isSelected -> ArcadePixelBadge(
                                        text = "SAVED",
                                        accent = TextSecondary,
                                        fontSize = 7.5.sp,
                                    )
                                    !isCommitted -> Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Commit to activate passive",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    !isUnlockedForLevel -> ArcadePixelBadge(
                                        text = "LV.${node.requiredLevel}",
                                        accent = TextSecondary,
                                        fontSize = 7.5.sp,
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
 * Supports Daily, Weekly, and Permanent mentor-specific challenges with cadence selector tabs.
 * Previewable for all Masters; completable only when committed to this Master.
 */
@Composable
private fun MasterChallengesRoomSection(
    master: MasterId,
    profile: PlayerProfile,
    isCommitted: Boolean,
    onCompleteChallenge: (String) -> Unit,
) {
    var selectedCadence by remember(master.id) { mutableStateOf(MasterChallengeCadence.DAILY) }
    val allMasterChallenges = remember(master) {
        TerraVentureCatalog.challengesFor(master)
    }
    val completedIds = profile.completedMasterChallengeIds
    val filteredChallenges = remember(allMasterChallenges, selectedCadence) {
        allMasterChallenges.filter { it.cadence == selectedCadence }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("challenges_list_${master.id}"),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "challenge_cadence_selector") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MasterChallengeCadence.entries.forEach { cadence ->
                    val group = allMasterChallenges.filter { it.cadence == cadence }
                    val doneCount = group.count { TerraVentureCatalog.isChallengeCompleted(it, completedIds) }
                    val isSelected = selectedCadence == cadence
                    val cadenceColor = when (cadence) {
                        MasterChallengeCadence.DAILY -> ArcadeNeonCyan
                        MasterChallengeCadence.WEEKLY -> ArcadeNeonGold
                        MasterChallengeCadence.PERMANENT -> master.accentColor
                    }
                    Surface(
                        onClick = { selectedCadence = cadence },
                        color = if (isSelected) cadenceColor.copy(alpha = 0.22f) else CommandDeck,
                        border = BorderStroke(
                            width = if (isSelected) 1.6.dp else 1.dp,
                            color = if (isSelected) cadenceColor else BorderSteel,
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_challenge_cadence_${cadence.name.lowercase()}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = cadence.badgeLabel,
                                fontFamily = PixelifySansFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) cadenceColor else TextSecondary,
                                maxLines = 1,
                            )
                            Text(
                                text = "$doneCount/${group.size}",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (doneCount >= group.size && group.isNotEmpty()) ArcadeNeonEmerald else TextPrimary,
                            )
                        }
                    }
                }
            }
        }

        item(key = "challenges_cadence_notice") {
            Surface(
                color = SteelSurface.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, if (isCommitted) master.accentColor.copy(alpha = 0.45f) else BorderSteel),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (!isCommitted) {
                        "PREVIEWING ${master.masterName.uppercase()}'S ${selectedCadence.badgeLabel} CHALLENGES (${selectedCadence.resetHint}): Commit to progress and claim Master XP."
                    } else {
                        when (selectedCadence) {
                            MasterChallengeCadence.DAILY -> "DAILY TRIALS (${selectedCadence.resetHint}): Repeatable daily Master XP tailored to ${master.masterName}'s doctrine."
                            MasterChallengeCadence.WEEKLY -> "WEEKLY TRIALS (${selectedCadence.resetHint}): High-yield weekly objectives aligned with ${master.specialization}."
                            MasterChallengeCadence.PERMANENT -> "PERMANENT LEGACY TRIALS: Complete all ${filteredChallenges.size} permanent challenges + Level 100 for 100% Master Completion."
                        }
                    },
                    fontSize = 8.8.sp,
                    lineHeight = 12.8.sp,
                    color = if (isCommitted) ArcadeNeonGold else ArcadeNeonCyan,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                )
            }
        }

        items(filteredChallenges, key = { it.id }) { ch ->
            val isDone = TerraVentureCatalog.isChallengeCompleted(ch, completedIds)
            val progress = TerraVentureCatalog.evaluateChallengeProgress(ch, profile)
            val isEligible = TerraVentureCatalog.isChallengeEligibleToClaim(ch, profile)
            val progressFraction = if (ch.targetCount > 0) {
                progress.toFloat() / ch.targetCount.toFloat()
            } else {
                0f
            }
            val cadenceAccent = when (ch.cadence) {
                MasterChallengeCadence.DAILY -> ArcadeNeonCyan
                MasterChallengeCadence.WEEKLY -> ArcadeNeonGold
                MasterChallengeCadence.PERMANENT -> master.accentColor
            }

            Surface(
                color = if (isDone) ArcadeNeonEmerald.copy(alpha = 0.12f) else SteelSurface,
                border = BorderStroke(
                    width = if (isDone || isEligible) 1.4.dp else 1.dp,
                    color = when {
                        isDone -> ArcadeNeonEmerald
                        isEligible -> ArcadeNeonGold
                        else -> BorderSteel
                    },
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ch_item_${ch.id}"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                ArcadePixelBadge(
                                    text = ch.cadence.badgeLabel,
                                    accent = cadenceAccent,
                                    fontSize = 6.8.sp,
                                )
                                ArcadePixelBadge(
                                    text = "+${ch.xpAward} XP",
                                    accent = master.accentColor,
                                    fontSize = 7.2.sp,
                                )
                                if (ch.rewardCoins > 0L) {
                                    ArcadePixelBadge(
                                        text = "+${ch.rewardCoins} COINS",
                                        accent = ArcadeNeonGold,
                                        fontSize = 6.8.sp,
                                    )
                                }
                                if (ch.rewardCrystals > 0L) {
                                    ArcadePixelBadge(
                                        text = "+${ch.rewardCrystals} CRYSTALS",
                                        accent = ArcadeNeonCyan,
                                        fontSize = 6.8.sp,
                                    )
                                }
                            }
                            Text(
                                text = ch.title,
                                fontFamily = PixelifySansFamily,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                            )
                            Text(
                                text = ch.description,
                                fontSize = 9.5.sp,
                                lineHeight = 13.5.sp,
                                color = TextSecondary,
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        if (isDone) {
                            ArcadePixelBadge(
                                text = when (ch.cadence) {
                                    MasterChallengeCadence.DAILY -> "CLAIMED TODAY"
                                    MasterChallengeCadence.WEEKLY -> "CLAIMED WEEK"
                                    MasterChallengeCadence.PERMANENT -> "COMPLETED"
                                },
                                accent = ArcadeNeonEmerald,
                                fontSize = 7.5.sp,
                            )
                        } else {
                            Button(
                                onClick = { onCompleteChallenge(ch.id) },
                                enabled = isEligible,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArcadeNeonGold,
                                    contentColor = ObsidianVoid,
                                    disabledContainerColor = CommandDeck,
                                    disabledContentColor = MetallicSilver,
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_complete_ch_${ch.id}"),
                            ) {
                                Text(
                                    text = when {
                                        !isCommitted -> "LOCKED"
                                        !isEligible -> "IN PROGRESS"
                                        else -> "CLAIM"
                                    },
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    // Clean visual progress track & readout
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        ArcadeSegmentedBar(
                            progress = if (isDone) 1f else progressFraction,
                            fillColor = if (isDone) ArcadeNeonEmerald else cadenceAccent,
                            segments = 10,
                            height = 5.dp,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${ch.theme} • ${ch.cadence.resetHint}",
                                fontSize = 8.sp,
                                color = TextSecondary,
                            )
                            Text(
                                text = "Progress: $progress / ${ch.targetCount}",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDone) ArcadeNeonEmerald else ArcadeNeonCyan,
                            )
                        }
                    }
                }
            }
        }
    }
}
