package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameCatalog
import com.example.model.GemColor
import com.example.model.RewardCardVisualKind
import com.example.model.RewardNotificationEvent
import com.example.model.RewardToastItem
import com.example.ui.hd2d.Hd2dSignatureWeaponSprite
import com.example.ui.theme.ArcadeCabinetDark
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePixelShapeMedium
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Global, centered, semi-transparent, strictly non-obstructive Reward Collection Overlay.
 *
 * Placed above the app scaffold without intercepting pointer events so bottom controls
 * (Cred Shop, Battle Pass, Credits Resource Exchange, Nav Bar) remain 100% visible
 * and clickable even while reward cards animate!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlobalRewardNotificationOverlay(
    event: RewardNotificationEvent?,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        contentAlignment = BiasAlignment(0f, -0.12f),
    ) {
        AnimatedVisibility(
            visible = event != null,
            enter = fadeIn(tween(150)) + scaleIn(
                initialScale = 0.88f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            ),
            exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.94f, animationSpec = tween(200)),
        ) {
            val active = event ?: return@AnimatedVisibility
            val borderAccent = if (active.isError) DangerRed else ArcadeNeonGold

            Surface(
                color = ObsidianVoid.copy(alpha = 0.80f),
                border = BorderStroke(2.dp, borderAccent.copy(alpha = 0.92f)),
                shape = ArcadePixelShapeMedium,
                modifier = Modifier
                    .widthIn(min = 210.dp, max = 360.dp)
                    .testTag("global_reward_notification_overlay")
                    .semantics {
                        liveRegion = LiveRegionMode.Polite
                        contentDescription = "${active.title}: ${active.subtitle}"
                    },
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Text(
                        text = active.title.uppercase(),
                        fontFamily = PixelifySansFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = borderAccent,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (active.items.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                            maxItemsInEachRow = 3,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            active.items.forEach { item ->
                                DynamicRewardCardTile(item = item)
                            }
                        }
                    }

                    if (active.subtitle.isNotBlank()) {
                        Text(
                            text = active.subtitle,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (active.isError) Color(0xFFFFB4AB) else TextPrimary.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DynamicRewardCardTile(
    item: RewardToastItem,
) {
    Surface(
        color = ArcadeCabinetDark.copy(alpha = 0.88f),
        border = BorderStroke(1.4.dp, item.accentColor.copy(alpha = 0.9f)),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .width(86.dp)
            .testTag("reward_card_${item.kind.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center,
            ) {
                when (item.kind) {
                    RewardCardVisualKind.RANGER -> {
                        val def = GameCatalog.getRanger(item.entityId)
                        if (def != null) {
                            RangerPortraitThumbnail(
                                rangerId = def.id,
                                rangerName = def.name,
                                accentColor = def.color,
                                size = 36.dp,
                                fallbackDef = def,
                            )
                        } else {
                            PixelRewardResourceIcon(kind = item.kind, accent = item.accentColor, size = 34.dp)
                        }
                    }
                    RewardCardVisualKind.ZORD -> {
                        val zord = GameCatalog.getZord(item.entityId)
                        if (zord != null) {
                            ZordPixelPortraitThumbnail(
                                zordId = zord.id,
                                zordName = zord.name,
                                primaryColor = zord.color,
                                accentColor = zord.color,
                                size = 36.dp,
                            )
                        } else {
                            PixelRewardResourceIcon(kind = item.kind, accent = item.accentColor, size = 34.dp)
                        }
                    }
                    RewardCardVisualKind.WEAPON -> {
                        if (item.entityId.isNotBlank()) {
                            Hd2dSignatureWeaponSprite(
                                rangerId = item.entityId,
                                size = 36.dp,
                                showArcadeFrame = false,
                                accentOverride = item.accentColor,
                                animateGlow = false,
                            )
                        } else {
                            PixelRewardResourceIcon(kind = item.kind, accent = item.accentColor, size = 34.dp)
                        }
                    }
                    else -> {
                        PixelRewardResourceIcon(
                            kind = item.kind,
                            accent = item.accentColor,
                            size = 34.dp,
                            gemColor = item.gemColor,
                            materialCode = item.materialCode,
                        )
                    }
                }
            }

            if (item.quantityText.isNotBlank()) {
                Text(
                    text = item.quantityText,
                    fontFamily = PixelifySansFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = item.accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Text(
                text = item.label.uppercase(),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Crisp 16x16 HD 2D pixel-art icon renderer for every game currency and upgrade resource
 * (shared across Global Reward Notifications and the Credits Resource Exchange).
 */
@Composable
fun PixelRewardResourceIcon(
    kind: RewardCardVisualKind,
    accent: Color,
    size: Dp = 32.dp,
    gemColor: GemColor? = null,
    materialCode: String = "",
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val px = minOf(this.size.width, this.size.height) / 16f
        val outline = Color(0xFF0A0D14)
        val bright = Color(0xFFF8FAFC)

        fun p(x: Int, y: Int, w: Int = 1, h: Int = 1, c: Color) {
            drawRect(
                color = c,
                topLeft = Offset(x * px, y * px),
                size = Size(w * px + 0.3f, h * px + 0.3f),
            )
        }

        when (kind) {
            RewardCardVisualKind.POWER_COINS -> {
                // Iconic golden Power Coin with lightning bolt center
                p(4, 2, 8, 12, outline); p(2, 4, 12, 8, outline)
                p(4, 3, 8, 10, accent); p(3, 4, 10, 8, accent)
                p(5, 4, 6, 8, Color(0xFFFFE082))
                // Lightning bolt
                p(8, 4, 2, 3, outline); p(6, 7, 4, 2, outline); p(7, 9, 2, 3, outline)
                p(8, 4, 1, 3, bright); p(7, 7, 2, 1, bright); p(7, 9, 1, 3, bright)
            }
            RewardCardVisualKind.GRID_CREDS -> {
                // Glowing neon hexagonal Arcade Grid Cred token
                p(3, 2, 10, 12, outline); p(2, 4, 12, 8, outline)
                p(4, 3, 8, 10, Color(0xFF182238)); p(3, 4, 10, 8, Color(0xFF182238))
                p(4, 3, 8, 1, accent); p(4, 12, 8, 1, accent)
                p(5, 5, 6, 6, accent)
                p(6, 6, 4, 4, Color(0xFFFFF59D))
                p(7, 7, 2, 2, outline)
            }
            RewardCardVisualKind.MORPHIN_CRYSTALS,
            RewardCardVisualKind.SPEC_OPS_CRYSTALS,
            RewardCardVisualKind.EXPEDITION_GEMS,
            RewardCardVisualKind.COLOR_CRYSTAL,
            -> {
                val crystalColor = gemColor?.accent ?: accent
                // Faceted diamond prism crystal
                p(6, 1, 4, 14, outline); p(4, 3, 8, 10, outline); p(3, 5, 10, 6, outline)
                p(6, 2, 4, 12, crystalColor); p(5, 4, 6, 8, crystalColor); p(4, 6, 8, 4, crystalColor)
                p(6, 3, 2, 5, bright.copy(alpha = 0.85f))
                p(8, 7, 2, 5, crystalColor.copy(alpha = 0.55f))
            }
            RewardCardVisualKind.SUPPLY_KEYS -> {
                // Neon Grid Supply Vault Key
                p(2, 4, 6, 6, outline); p(3, 5, 4, 4, accent); p(4, 6, 2, 2, outline)
                p(7, 6, 7, 3, outline); p(8, 7, 5, 1, bright)
                p(11, 8, 2, 3, outline); p(11, 9, 1, 2, accent)
                p(13, 8, 2, 2, outline); p(13, 9, 1, 1, accent)
            }
            RewardCardVisualKind.UPGRADE_CORES -> {
                // Glowing octagonal Morphin Upgrade Core
                p(3, 3, 10, 10, outline)
                p(4, 4, 8, 8, Color(0xFF1F2B3E))
                p(5, 5, 6, 6, accent)
                p(6, 6, 4, 4, bright)
                p(2, 7, 2, 2, accent); p(12, 7, 2, 2, accent)
                p(7, 2, 2, 2, accent); p(7, 12, 2, 2, accent)
            }
            RewardCardVisualKind.ZORD_ALLOYS -> {
                // Heavy beveled metallic Zord X-A Alloy ingot
                p(2, 4, 12, 8, outline)
                p(3, 5, 10, 6, Color(0xFF94A3B8))
                p(4, 5, 8, 2, bright)
                p(4, 8, 8, 2, accent)
                p(3, 10, 10, 1, Color(0xFF475569))
            }
            RewardCardVisualKind.ZORD_MATERIAL -> {
                // Armored X/Y/Z Zord Component Crate with energy core
                p(2, 2, 12, 12, outline)
                p(3, 3, 10, 10, Color(0xFF1E293B))
                p(3, 3, 10, 2, accent); p(3, 11, 10, 2, accent)
                p(5, 6, 6, 4, accent)
                p(6, 7, 4, 2, bright)
                if (materialCode == "X") {
                    p(5, 5, 2, 2, bright); p(9, 9, 2, 2, bright)
                } else if (materialCode == "Y") {
                    p(7, 9, 2, 2, bright)
                }
            }
            RewardCardVisualKind.PASS_XP -> {
                // Star chevron standing emblem
                p(6, 2, 4, 12, outline); p(2, 6, 12, 4, outline); p(4, 4, 8, 8, outline)
                p(6, 3, 4, 10, accent); p(3, 6, 10, 4, accent)
                p(6, 6, 4, 4, bright)
            }
            RewardCardVisualKind.ERROR -> {
                // Sharp warning diamond
                p(6, 2, 4, 12, outline); p(4, 4, 8, 8, outline); p(2, 6, 12, 4, outline)
                p(6, 3, 4, 10, DangerRed); p(4, 5, 8, 6, DangerRed)
                p(7, 5, 2, 4, bright); p(7, 10, 2, 2, bright)
            }
            else -> {
                // Default arcade badge star
                p(4, 4, 8, 8, outline)
                p(5, 5, 6, 6, accent)
                p(6, 6, 4, 4, ArcadeNeonCyan)
            }
        }
    }
}
