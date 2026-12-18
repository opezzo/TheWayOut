package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.GameCatalog
import com.example.model.RangerBiographyCatalog
import com.example.model.RangerComboEntry
import com.example.model.RangerComboGroup
import com.example.model.RangerCombosSummary
import com.example.model.RangerDef
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.hd2d.Hd2dRangerSpritePreview
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicChrome
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Curated animation sequence order for Blade 4 Sprite Showcase playback & cycling.
 * Always starts on [RangerAnimCategory.IDLE] and preserves authentic timing in [Hd2dRangerSpritePreview].
 */
internal val SHOWCASE_ANIMATION_CATEGORIES: List<RangerAnimCategory> = listOf(
    RangerAnimCategory.IDLE,
    RangerAnimCategory.MOVEMENT,
    RangerAnimCategory.SELECTION,
    RangerAnimCategory.BASIC_ATTACK,
    RangerAnimCategory.SIGNATURE_ATTACK,
    RangerAnimCategory.WEAPON_ATTACK,
    RangerAnimCategory.DEFENSIVE_REACTION,
    RangerAnimCategory.DAMAGE_REACTION,
    RangerAnimCategory.VICTORY,
    RangerAnimCategory.DEFEAT,
)

/**
 * Returns the Profile Sprite Showcase category list for a Ranger.
 * For Classic MMPR Green (`mmpr_green` without a suit form override), omits [RangerAnimCategory.MOVEMENT]
 * and [RangerAnimCategory.SELECTION] because all three resolve to the exact same approved
 * [com.example.ui.hd2d.anim.HdRangerAnimState.BATTLE_IDLE] sequence. Metallic Green and all other
 * Rangers preserve [SHOWCASE_ANIMATION_CATEGORIES] unchanged.
 */
internal fun showcaseAnimationCategoriesFor(
    rangerId: String,
    suitFormId: String?,
): List<RangerAnimCategory> {
    if (rangerId == "mmpr_green" && suitFormId.isNullOrBlank()) {
        return SHOWCASE_ANIMATION_CATEGORIES.filterNot {
            it == RangerAnimCategory.MOVEMENT || it == RangerAnimCategory.SELECTION
        }
    }
    return SHOWCASE_ANIMATION_CATEGORIES
}

@Composable
internal fun RangerProfileBiographyAndShowcaseBlade(
    def: RangerDef,
    suitFormId: String?,
    equippedAlternateWeaponId: String? = null,
    modifier: Modifier = Modifier,
) {
    val bio = remember(def.id) { RangerBiographyCatalog.biographyFor(def) }
    val showcaseCategories = remember(def.id, suitFormId) {
        showcaseAnimationCategoriesFor(def.id, suitFormId)
    }
    var animIndex by remember(def.id, suitFormId) { mutableIntStateOf(0) }
    var playNonce by remember(def.id, suitFormId) { mutableIntStateOf(0) }
    var screenshotViewerOpen by remember(def.id) { mutableStateOf(false) }

    val safeIndex = animIndex.coerceIn(0, showcaseCategories.lastIndex)
    val selectedAnim = showcaseCategories[safeIndex]

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // 1. Expanded Live Sprite Showcase Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.3.dp, def.color.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ranger_profile_showcase_card_${def.id}"),
        ) {
            Column(
                modifier = Modifier.padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SPRITE SHOWCASE",
                            style = MaterialTheme.typography.titleSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Playing: ${selectedAnim.displayLabel} (authentic frame timing)",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    OutlinedButton(
                        onClick = { screenshotViewerOpen = true },
                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.85f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("profile_screenshot_mode_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = "Open Clean Screenshot View",
                            tint = MorphinGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "CLEAN VIEW",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                    }
                }

                // Clean Uncluttered Large Sprite Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianVoid,
                                    def.color.copy(alpha = 0.14f),
                                    CommandDeck,
                                ),
                            ),
                            RoundedCornerShape(12.dp),
                        )
                        .clickable { playNonce++ },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val horizonY = size.height * 0.78f
                        drawLine(
                            color = def.color.copy(alpha = 0.35f),
                            start = Offset(18f, horizonY),
                            end = Offset(size.width - 18f, horizonY),
                            strokeWidth = 1.6f,
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(def.color.copy(alpha = 0.22f), Color.Transparent),
                                center = Offset(size.width * 0.5f, size.height * 0.55f),
                                radius = size.width * 0.42f,
                            ),
                            radius = size.width * 0.42f,
                            center = Offset(size.width * 0.5f, size.height * 0.55f),
                        )
                    }

                    androidx.compose.runtime.key(selectedAnim, playNonce) {
                        Hd2dRangerSpritePreview(
                            rangerId = def.id,
                            rangerName = def.name,
                            fallbackDef = def,
                            suitFormId = suitFormId,
                            animCategory = selectedAnim,
                            interactiveTapFlourish = false,
                            equippedAlternateWeaponId = equippedAlternateWeaponId,
                            modifier = Modifier
                                .size(196.dp)
                                .testTag("profile_showcase_sprite_${def.id}"),
                        )
                    }
                }

                // Cycle Controls: Prev / Replay / Next + Animation Category Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = {
                            animIndex = if (safeIndex <= 0) showcaseCategories.lastIndex else safeIndex - 1
                            playNonce++
                        },
                        color = CommandDeck,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("profile_anim_prev"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous Animation",
                                tint = MorphinGold,
                            )
                        }
                    }

                    Surface(
                        onClick = { playNonce++ },
                        color = CommandDeck,
                        border = BorderStroke(1.dp, def.color.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("profile_anim_replay"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Replay Animation",
                                tint = def.color,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${selectedAnim.displayLabel.uppercase()} (${safeIndex + 1}/${showcaseCategories.size})",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            animIndex = (safeIndex + 1) % showcaseCategories.size
                            playNonce++
                        },
                        color = CommandDeck,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("profile_anim_next"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next Animation",
                                tint = MorphinGold,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    showcaseCategories.forEachIndexed { idx, cat ->
                        val isSelected = idx == safeIndex
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable(role = Role.Tab) {
                                    animIndex = idx
                                    playNonce++
                                }
                                .padding(vertical = 6.dp)
                                .testTag("profile_anim_chip_${cat.name.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                color = if (isSelected) def.color.copy(alpha = 0.24f) else CommandDeck,
                                border = BorderStroke(1.dp, if (isSelected) def.color else BorderSteel),
                                shape = RoundedCornerShape(7.dp),
                            ) {
                                Text(
                                    text = cat.shortBadge,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) TextPrimary else TextSecondary,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Concise Character Biography Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.dp, BorderSteel),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ranger_profile_bio_card_${def.id}"),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Text(
                    text = "CHARACTER DOSSIER",
                    style = MaterialTheme.typography.titleSmall,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )

                BiographyFactRow(label = "Civilian Name", value = bio.civilianName)
                BiographyFactRow(label = "Ranger Identity", value = "${bio.rangerIdentity} • ${bio.rangerColor}")
                BiographyFactRow(label = "Season", value = bio.seasonOfOrigin)
                BiographyFactRow(label = "Original Debut", value = bio.originalDebut)
                BiographyFactRow(label = "Series Origin", value = bio.seriesOrigin)

                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, def.color.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = bio.synopsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary.copy(alpha = 0.92f),
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
        }
    }

    if (screenshotViewerOpen) {
        CleanScreenshotShowcaseDialog(
            def = def,
            suitFormId = suitFormId,
            equippedAlternateWeaponId = equippedAlternateWeaponId,
            showcaseCategories = showcaseCategories,
            initialAnimIndex = safeIndex,
            onDismiss = { finalIdx ->
                animIndex = finalIdx
                screenshotViewerOpen = false
            },
        )
    }
}

@Composable
private fun BiographyFactRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "${label.uppercase()}:",
            style = MaterialTheme.typography.labelSmall,
            color = CyberCyan,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.width(102.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CleanScreenshotShowcaseDialog(
    def: RangerDef,
    suitFormId: String?,
    equippedAlternateWeaponId: String?,
    showcaseCategories: List<RangerAnimCategory>,
    initialAnimIndex: Int,
    onDismiss: (Int) -> Unit,
) {
    var animIdx by remember(def.id, suitFormId) { mutableIntStateOf(initialAnimIndex.coerceIn(0, showcaseCategories.lastIndex)) }
    var playNonce by remember { mutableIntStateOf(0) }
    var hideChrome by remember { mutableStateOf(false) }
    val safeIdx = animIdx.coerceIn(0, showcaseCategories.lastIndex)
    val anim = showcaseCategories[safeIdx]

    Dialog(
        onDismissRequest = { onDismiss(safeIdx) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BackHandler {
            if (hideChrome) {
                hideChrome = false
            } else {
                onDismiss(safeIdx)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF060811),
                            def.color.copy(alpha = 0.14f),
                            Color(0xFF060811),
                        ),
                    ),
                )
                .clickable { hideChrome = !hideChrome }
                .testTag("profile_screenshot_dialog"),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.runtime.key(anim, playNonce) {
                    Hd2dRangerSpritePreview(
                        rangerId = def.id,
                        rangerName = def.name,
                        fallbackDef = def,
                        suitFormId = suitFormId,
                        animCategory = anim,
                        interactiveTapFlourish = false,
                        equippedAlternateWeaponId = equippedAlternateWeaponId,
                        modifier = Modifier
                            .size(310.dp)
                            .testTag("profile_screenshot_sprite_${def.id}"),
                    )
                }
            }

            if (!hideChrome) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, MetallicChrome.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VisibilityOff,
                                contentDescription = null,
                                tint = MetallicSilver,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "TAP BACKGROUND TO HIDE HUD",
                                fontSize = 9.5.sp,
                                color = MetallicSilver,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Surface(
                        onClick = { onDismiss(safeIdx) },
                        color = ObsidianVoid.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, MorphinGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("profile_screenshot_exit_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Exit Clean View",
                                tint = MorphinGold,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = {
                            animIdx = if (safeIdx <= 0) showcaseCategories.lastIndex else safeIdx - 1
                            playNonce++
                        },
                        color = ObsidianVoid.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous Animation",
                                tint = MorphinGold,
                            )
                        }
                    }

                    Surface(
                        onClick = { playNonce++ },
                        color = ObsidianVoid.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, def.color),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                            Text(
                                text = "${def.name.uppercase()} • ${anim.displayLabel.uppercase()}",
                                fontFamily = PixelifySansFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            animIdx = (safeIdx + 1) % showcaseCategories.size
                            playNonce++
                        },
                        color = ObsidianVoid.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next Animation",
                                tint = MorphinGold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun RangerCombosDialog(
    def: RangerDef,
    summary: RangerCombosSummary,
    equippedSuits: Map<String, String>,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BackHandler(onBack = onDismiss)
        Surface(
            color = SteelSurface,
            border = BorderStroke(1.6.dp, MorphinGold.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 24.dp)
                .heightIn(max = 660.dp)
                .testTag("ranger_combos_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Group,
                            contentDescription = "Ranger Combinations",
                            tint = MorphinGold,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${def.name.uppercase()} • COMBOS",
                                fontFamily = PixelifySansFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${summary.totalCount} active data-supported combination(s)",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                            )
                        }
                    }
                    Surface(
                        onClick = onDismiss,
                        color = CommandDeck,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ranger_combos_close_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close Combos Modal",
                                tint = TextPrimary,
                            )
                        }
                    }
                }

                if (summary.totalCount == 0) {
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ranger_combos_empty_notice"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "NO COMBINATION ATTACKS LINKED YET",
                                style = MaterialTheme.typography.labelLarge,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "${def.name} currently operates as a solo faction representative (${def.season.label}) with no multi-Ranger combinations unlocked yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val grouped = listOf(
                            RangerComboGroup.TWO_RANGER to summary.twoRangerCombos,
                            RangerComboGroup.THREE_RANGER to summary.threeRangerCombos,
                            RangerComboGroup.TEAM to summary.teamCombos,
                        ).filter { it.second.isNotEmpty() }

                        grouped.forEach { (group, entries) ->
                            item(key = "header_${group.name}") {
                                Text(
                                    text = "${group.title.uppercase()} (${entries.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MorphinGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                            items(entries, key = { "${group.name}_${it.id}" }) { entry ->
                                RangerComboModalCard(
                                    entry = entry,
                                    equippedSuits = equippedSuits,
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MorphinGold,
                        contentColor = ObsidianVoid,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ranger_combos_done_button"),
                ) {
                    Text(
                        text = "CLOSE",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RangerComboModalCard(
    entry: RangerComboEntry,
    equippedSuits: Map<String, String>,
) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, entry.accentColor.copy(alpha = 0.72f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ranger_combo_entry_${entry.id}"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = entry.accentColor.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, entry.accentColor),
                    shape = RoundedCornerShape(5.dp),
                ) {
                    Text(
                        text = entry.badgeLabel,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = entry.accentColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            // Required / Qualifying Ranger Portraits
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                entry.requiredRangerIds.mapNotNull { GameCatalog.getRanger(it) }.forEach { member ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .background(SteelElevated, RoundedCornerShape(6.dp))
                            .padding(horizontal = 5.dp, vertical = 3.dp),
                    ) {
                        RangerPortraitThumbnail(
                            rangerId = member.id,
                            rangerName = member.name,
                            accentColor = member.color,
                            size = 22.dp,
                            suitFormId = equippedSuits[member.id],
                        )
                        Text(
                            text = member.name,
                            fontSize = 9.5.sp,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                }
            }

            Text(
                text = "Requirement: ${entry.requirementText}",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = entry.effectSummary,
                style = MaterialTheme.typography.labelSmall,
                color = DragonEmerald,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = entry.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
    }
}
