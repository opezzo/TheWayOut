package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FreePassRankDef
import com.example.model.GemColor
import com.example.model.PassRewardCategory
import com.example.model.RewardCardVisualKind
import com.example.model.ZordMaterialId
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonEmerald
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadeNeonMagenta
import com.example.ui.theme.ArcadeNeonOrange
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Single authoritative visual registry for every currency, crystal, Zord material, shard, and XP
 * badge across Ranger Saga. Ensures the exact same sprite and accent color appear everywhere:
 * Top Header, Vault Drawer, Inventory, Zord Upgrades/Materials, Seasonal Pods, Credits Exchange,
 * Battle Pass, Expeditions, Daily Missions, Special Ops, and Global Reward Overlays.
 */
enum class CanonicalResourceKind(
    val displayName: String,
    val shortName: String,
    val accentColor: Color,
) {
    POWER_COINS("Power Coins", "Coins", MorphinGold),
    MORPHIN_CRYSTALS("Morphin Crystals", "Crystals", CyberCyan),
    GRID_CREDS("Grid Creds", "Creds", ArcadeNeonGold),
    SPEC_OPS_CRYSTALS("Spec Ops Crystals", "Spec Ops", ArcadeNeonOrange),
    EXPEDITION_GEMS("Expedition Gems", "Exp Gems", ArcadeNeonCyan),
    SUPPLY_KEYS("Supply Vault Keys", "Keys", ArcadeNeonMagenta),
    UPGRADE_CORES("Upgrade Cores", "Cores", DragonEmerald),
    ZORD_ALLOY_XA("X-A Crystal Alloy", "X-A Alloy", MorphinGold),
    ZORD_MAT_X("Zord Material X", "Mat X", CyberCyan),
    ZORD_MAT_Y("Zord Material Y", "Mat Y", DragonEmerald),
    ZORD_MAT_Z("Zord Material Z", "Mat Z", ShadowViolet),
    COLOR_CRYSTAL("Color Crystal", "Crystal", CyberCyan),
    PASS_XP("Season Standing", "Pass XP", ArcadeNeonEmerald),
    RANGER_SHARD("Ranger Shards", "Shards", DragonEmerald),
    ZORD_SHARD("Zord Shards", "Z-Shards", MorphinGold),
    COSMETIC("Cosmetic", "Cosmetic", ArcadeNeonCyan),
    INFO("Info", "Info", CyberCyan),
    ERROR("Notice", "Blocked", DangerRed),
}

object CanonicalResourceCatalog {

    fun fromZordMaterial(mat: ZordMaterialId): CanonicalResourceKind = when (mat) {
        ZordMaterialId.X -> CanonicalResourceKind.ZORD_MAT_X
        ZordMaterialId.Y -> CanonicalResourceKind.ZORD_MAT_Y
        ZordMaterialId.Z -> CanonicalResourceKind.ZORD_MAT_Z
        ZordMaterialId.X_A -> CanonicalResourceKind.ZORD_ALLOY_XA
    }

    fun fromZordMaterialCode(code: String): CanonicalResourceKind = when (code.trim().uppercase()) {
        "X" -> CanonicalResourceKind.ZORD_MAT_X
        "Y" -> CanonicalResourceKind.ZORD_MAT_Y
        "Z" -> CanonicalResourceKind.ZORD_MAT_Z
        else -> CanonicalResourceKind.ZORD_ALLOY_XA
    }

    fun fromRewardVisualKind(
        kind: RewardCardVisualKind,
        materialCode: String = "",
    ): CanonicalResourceKind = when (kind) {
        RewardCardVisualKind.POWER_COINS -> CanonicalResourceKind.POWER_COINS
        RewardCardVisualKind.MORPHIN_CRYSTALS -> CanonicalResourceKind.MORPHIN_CRYSTALS
        RewardCardVisualKind.GRID_CREDS -> CanonicalResourceKind.GRID_CREDS
        RewardCardVisualKind.SPEC_OPS_CRYSTALS -> CanonicalResourceKind.SPEC_OPS_CRYSTALS
        RewardCardVisualKind.EXPEDITION_GEMS -> CanonicalResourceKind.EXPEDITION_GEMS
        RewardCardVisualKind.SUPPLY_KEYS -> CanonicalResourceKind.SUPPLY_KEYS
        RewardCardVisualKind.UPGRADE_CORES -> CanonicalResourceKind.UPGRADE_CORES
        RewardCardVisualKind.ZORD_ALLOYS -> CanonicalResourceKind.ZORD_ALLOY_XA
        RewardCardVisualKind.COLOR_CRYSTAL -> CanonicalResourceKind.COLOR_CRYSTAL
        RewardCardVisualKind.ZORD_MATERIAL -> fromZordMaterialCode(materialCode)
        RewardCardVisualKind.PASS_XP -> CanonicalResourceKind.PASS_XP
        RewardCardVisualKind.RANGER -> CanonicalResourceKind.RANGER_SHARD
        RewardCardVisualKind.ZORD -> CanonicalResourceKind.ZORD_SHARD
        RewardCardVisualKind.COSMETIC -> CanonicalResourceKind.COSMETIC
        RewardCardVisualKind.ERROR -> CanonicalResourceKind.ERROR
        RewardCardVisualKind.WEAPON,
        RewardCardVisualKind.INFO,
        -> CanonicalResourceKind.INFO
    }

    fun accentFor(
        kind: RewardCardVisualKind,
        gemColor: GemColor? = null,
        materialCode: String = "",
    ): Color {
        if (kind == RewardCardVisualKind.COLOR_CRYSTAL && gemColor != null) return gemColor.accent
        return fromRewardVisualKind(kind, materialCode).accentColor
    }

    fun resolvePassRankVisual(rankDef: FreePassRankDef): Pair<CanonicalResourceKind, GemColor?> {
        val text = "${rankDef.title} ${rankDef.subtitle}".lowercase()
        val gem = GemColor.entries.firstOrNull { g ->
            text.contains("${g.label.lowercase()} ") || text.contains("${g.key.lowercase()} ")
        }
        val kind = when (rankDef.category) {
            PassRewardCategory.GRID_CREDS -> CanonicalResourceKind.GRID_CREDS
            PassRewardCategory.SUPPLY_KEYS -> CanonicalResourceKind.SUPPLY_KEYS
            PassRewardCategory.RANGER_SHARDS -> CanonicalResourceKind.RANGER_SHARD
            PassRewardCategory.ZORD_SHARDS -> CanonicalResourceKind.ZORD_SHARD
            PassRewardCategory.ZORD_MATERIALS -> when {
                text.contains("mat x") || text.contains("material x") -> CanonicalResourceKind.ZORD_MAT_X
                text.contains("mat y") || text.contains("material y") -> CanonicalResourceKind.ZORD_MAT_Y
                text.contains("mat z") || text.contains("material z") -> CanonicalResourceKind.ZORD_MAT_Z
                else -> CanonicalResourceKind.ZORD_ALLOY_XA
            }
            PassRewardCategory.CRYSTALS -> when {
                gem != null -> CanonicalResourceKind.COLOR_CRYSTAL
                text.contains("spec ops") -> CanonicalResourceKind.SPEC_OPS_CRYSTALS
                text.contains("expedition") -> CanonicalResourceKind.EXPEDITION_GEMS
                else -> CanonicalResourceKind.MORPHIN_CRYSTALS
            }
            PassRewardCategory.CURRENCY -> when {
                text.contains("core") -> CanonicalResourceKind.UPGRADE_CORES
                text.contains("key") -> CanonicalResourceKind.SUPPLY_KEYS
                text.contains("alloy") || text.contains("xazord") -> CanonicalResourceKind.ZORD_ALLOY_XA
                text.contains("crystal") -> CanonicalResourceKind.MORPHIN_CRYSTALS
                else -> CanonicalResourceKind.POWER_COINS
            }
            PassRewardCategory.COSMETICS,
            PassRewardCategory.SUIT_FORM,
            -> CanonicalResourceKind.COSMETIC
        }
        return kind to gem
    }
}

/**
 * Crisp 16x16 HD2D pixel-art icon for every canonical resource & material in Ranger Saga.
 */
@Composable
fun CanonicalResourceIcon(
    kind: CanonicalResourceKind,
    size: Dp = 20.dp,
    gemColor: GemColor? = null,
    accentOverride: Color? = null,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
) {
    val accent = accentOverride ?: if (kind == CanonicalResourceKind.COLOR_CRYSTAL && gemColor != null) {
        gemColor.accent
    } else {
        kind.accentColor
    }

    val desc = contentDescription ?: if (kind == CanonicalResourceKind.COLOR_CRYSTAL && gemColor != null) {
        "${gemColor.label} Crystal"
    } else {
        kind.displayName
    }

    Canvas(
        modifier = modifier
            .size(size)
            .semantics {
                this.contentDescription = desc
            },
    ) {
        val px = minOf(this.size.width, this.size.height) / 16f
        val outline = Color(0xFF0A0D14)
        val bright = Color(0xFFF8FAFC)

        fun p(x: Int, y: Int, w: Int = 1, h: Int = 1, c: Color) {
            drawRect(
                color = c,
                topLeft = Offset(x * px, y * px),
                size = Size(w * px + 0.35f, h * px + 0.35f),
            )
        }

        when (kind) {
            CanonicalResourceKind.POWER_COINS -> {
                p(4, 2, 8, 12, outline); p(2, 4, 12, 8, outline)
                p(4, 3, 8, 10, accent); p(3, 4, 10, 8, accent)
                p(5, 4, 6, 8, Color(0xFFFFE082))
                p(8, 4, 2, 3, outline); p(6, 7, 4, 2, outline); p(7, 9, 2, 3, outline)
                p(8, 4, 1, 3, bright); p(7, 7, 2, 1, bright); p(7, 9, 1, 3, bright)
            }
            CanonicalResourceKind.GRID_CREDS -> {
                p(3, 2, 10, 12, outline); p(2, 4, 12, 8, outline)
                p(4, 3, 8, 10, Color(0xFF182238)); p(3, 4, 10, 8, Color(0xFF182238))
                p(4, 3, 8, 1, accent); p(4, 12, 8, 1, accent)
                p(5, 5, 6, 6, accent)
                p(6, 6, 4, 4, Color(0xFFFFF59D))
                p(7, 7, 2, 2, outline)
            }
            CanonicalResourceKind.MORPHIN_CRYSTALS -> {
                p(6, 1, 4, 14, outline); p(4, 3, 8, 10, outline)
                p(6, 2, 4, 12, accent); p(5, 4, 6, 8, accent)
                p(6, 3, 2, 7, bright.copy(alpha = 0.9f))
                p(7, 7, 2, 4, Color(0xFF0E7490))
            }
            CanonicalResourceKind.SPEC_OPS_CRYSTALS -> {
                p(4, 2, 8, 12, outline); p(2, 4, 12, 8, outline)
                p(3, 5, 10, 6, Color(0xFF1E2430))
                p(5, 3, 6, 10, accent); p(4, 5, 8, 6, accent)
                p(6, 5, 4, 4, Color(0xFFFFEDD5))
                p(2, 6, 2, 4, accent); p(12, 6, 2, 4, accent)
            }
            CanonicalResourceKind.EXPEDITION_GEMS -> {
                p(5, 2, 6, 12, outline); p(2, 5, 12, 6, outline); p(3, 3, 10, 10, outline)
                p(5, 3, 6, 10, Color(0xFFFFC83D)); p(3, 5, 10, 6, Color(0xFFFFC83D))
                p(5, 4, 6, 8, accent); p(4, 5, 8, 6, accent)
                p(7, 4, 2, 8, bright); p(5, 7, 6, 2, bright)
            }
            CanonicalResourceKind.COLOR_CRYSTAL -> {
                p(3, 4, 5, 11, outline); p(8, 2, 5, 13, outline)
                p(4, 5, 3, 9, accent); p(9, 3, 3, 11, accent)
                p(4, 5, 2, 5, bright.copy(alpha = 0.85f))
                p(9, 4, 2, 6, bright.copy(alpha = 0.9f))
            }
            CanonicalResourceKind.SUPPLY_KEYS -> {
                p(2, 4, 6, 6, outline); p(3, 5, 4, 4, accent); p(4, 6, 2, 2, outline)
                p(7, 6, 7, 3, outline); p(8, 7, 5, 1, bright)
                p(11, 8, 2, 3, outline); p(11, 9, 1, 2, accent)
                p(13, 8, 2, 2, outline); p(13, 9, 1, 1, accent)
            }
            CanonicalResourceKind.UPGRADE_CORES -> {
                p(3, 3, 10, 10, outline)
                p(4, 4, 8, 8, Color(0xFF1F2B3E))
                p(5, 5, 6, 6, accent)
                p(6, 6, 4, 4, bright)
                p(2, 7, 2, 2, accent); p(12, 7, 2, 2, accent)
                p(7, 2, 2, 2, accent); p(7, 12, 2, 2, accent)
            }
            CanonicalResourceKind.ZORD_ALLOY_XA -> {
                p(2, 4, 12, 8, outline)
                p(3, 5, 10, 6, Color(0xFF94A3B8))
                p(4, 5, 8, 2, bright)
                p(4, 8, 8, 2, accent)
                p(3, 10, 10, 1, Color(0xFF475569))
                p(6, 6, 4, 2, accent)
            }
            CanonicalResourceKind.ZORD_MAT_X -> {
                p(2, 2, 12, 12, outline)
                p(3, 3, 10, 10, Color(0xFF142130))
                p(3, 3, 10, 2, accent); p(3, 11, 10, 2, accent)
                p(5, 5, 2, 2, bright); p(9, 5, 2, 2, bright)
                p(7, 7, 2, 2, accent)
                p(5, 9, 2, 2, bright); p(9, 9, 2, 2, bright)
            }
            CanonicalResourceKind.ZORD_MAT_Y -> {
                p(2, 2, 12, 12, outline)
                p(3, 3, 10, 10, Color(0xFF122820))
                p(3, 3, 10, 2, accent); p(3, 11, 10, 2, accent)
                p(5, 5, 2, 2, bright); p(9, 5, 2, 2, bright)
                p(6, 7, 4, 2, accent)
                p(7, 9, 2, 2, bright)
            }
            CanonicalResourceKind.ZORD_MAT_Z -> {
                p(2, 2, 12, 12, outline)
                p(3, 3, 10, 10, Color(0xFF211635))
                p(3, 3, 10, 2, accent); p(3, 11, 10, 2, accent)
                p(5, 5, 6, 2, bright)
                p(8, 7, 2, 1, accent); p(6, 8, 2, 1, accent)
                p(5, 9, 6, 2, bright)
            }
            CanonicalResourceKind.PASS_XP -> {
                p(6, 2, 4, 12, outline); p(2, 6, 12, 4, outline); p(4, 4, 8, 8, outline)
                p(6, 3, 4, 10, accent); p(3, 6, 10, 4, accent)
                p(6, 6, 4, 4, bright)
            }
            CanonicalResourceKind.RANGER_SHARD -> {
                p(4, 2, 8, 12, outline); p(3, 4, 10, 8, outline)
                p(5, 3, 6, 10, accent); p(4, 5, 8, 6, accent)
                p(5, 6, 6, 2, outline)
                p(6, 6, 4, 1, bright)
            }
            CanonicalResourceKind.ZORD_SHARD -> {
                p(2, 4, 12, 8, outline); p(4, 2, 8, 12, outline)
                p(3, 5, 10, 6, Color(0xFF334155)); p(5, 3, 6, 10, accent)
                p(6, 6, 4, 4, bright)
                p(7, 7, 2, 2, outline)
            }
            CanonicalResourceKind.ERROR -> {
                p(6, 2, 4, 12, outline); p(4, 4, 8, 8, outline); p(2, 6, 12, 4, outline)
                p(6, 3, 4, 10, DangerRed); p(4, 5, 8, 6, DangerRed)
                p(7, 5, 2, 4, bright); p(7, 10, 2, 2, bright)
            }
            CanonicalResourceKind.COSMETIC,
            CanonicalResourceKind.INFO,
            -> {
                p(4, 4, 8, 8, outline)
                p(5, 5, 6, 6, accent)
                p(6, 6, 4, 4, bright)
            }
        }
    }
}

/**
 * Universal horizontal material-banner layout container used across Ranger upgrades, Zord upgrades,
 * weapon forging, move rank-ups, and material displays.
 * Arranges material banners horizontally side by side and wraps into additional rows automatically
 * when insufficient horizontal screen width exists.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UniversalMaterialBannerFlow(
    modifier: Modifier = Modifier,
    maxItemsInEachRow: Int = Int.MAX_VALUE,
    content: @Composable () -> Unit,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = maxItemsInEachRow,
    ) {
        content()
    }
}

/**
 * Standard rectangular Material/Currency requirement banner used across Zord Upgrades, Component Upgrades,
 * Ranger Leveling, Star Promotions, Move Ranks, and Weapon Forging so the player sees:
 *  - the actual canonical resource sprite alongside its name
 *  - clearly formatted `Owned / Required` quantities
 *  - clear red deficit state + "NEED X" badge when materials are insufficient.
 */
@Composable
fun ResourceCostBadge(
    kind: CanonicalResourceKind,
    requiredAmount: Long,
    ownedAmount: Long,
    gemColor: GemColor? = null,
    labelOverride: String? = null,
    modifier: Modifier = Modifier,
) {
    val isSufficient = ownedAmount >= requiredAmount
    val deficit = (requiredAmount - ownedAmount).coerceAtLeast(0L)
    val accent = if (kind == CanonicalResourceKind.COLOR_CRYSTAL && gemColor != null) {
        gemColor.accent
    } else {
        kind.accentColor
    }
    val statusColor = if (isSufficient) SuccessGreen else DangerRed
    val title = labelOverride ?: if (kind == CanonicalResourceKind.COLOR_CRYSTAL && gemColor != null) {
        "${gemColor.label} Crystal"
    } else {
        kind.displayName
    }

    Surface(
        color = if (isSufficient) CommandDeck else DangerRed.copy(alpha = 0.12f),
        border = BorderStroke(1.1.dp, if (isSufficient) accent.copy(alpha = 0.65f) else DangerRed.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(9.dp),
        modifier = modifier
            .widthIn(min = 136.dp)
            .heightIn(min = 44.dp)
            .testTag("resource_cost_${kind.name.lowercase()}"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CanonicalResourceIcon(
                kind = kind,
                gemColor = gemColor,
                size = 20.dp,
            )
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "$ownedAmount / $requiredAmount",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor,
                    )
                    if (!isSufficient) {
                        Surface(
                            color = DangerRed.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(4.dp),
                        ) {
                            Text(
                                text = "NEED $deficit",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFFB4AB),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            )
                        }
                    } else {
                        Text(
                            text = "READY",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }
    }
}

