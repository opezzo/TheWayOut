package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CurrencyType
import com.example.model.GameCatalog
import com.example.model.GemColor
import com.example.model.GemTier
import com.example.model.MoveProgressionCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerInventory
import com.example.model.PlayerProfile
import com.example.model.SavedFormationManager
import com.example.model.SignatureWeaponCatalog
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePixelOutline
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CommandYellowDim
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicAlloy
import com.example.ui.theme.MetallicChrome
import com.example.ui.theme.MetallicGunmetal
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

data class CommandNavItem(
    val tag: String,
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val onClick: () -> Unit,
    val compactLabel: String = label,
)

/**
 * 1990s Command Center Top Console Header with hybrid resource display:
 * - Permanent top bar: Power Coins, Morphin Crystals, Supply Keys, and XAZord Crystals.
 * - Expandable resource drawer: Upgrade Cores, Grid Creds (Morphin Wave Pass), and all
 *   color-aligned Ranger Crystals organized by color & tier.
 */
@Composable
fun CommandCenterTopHeader(
    profile: PlayerProfile?,
    rangers: List<OwnedRanger> = emptyList(),
    zords: List<OwnedZord> = emptyList(),
    onSignOut: () -> Unit,
    onOpenBattlePass: (() -> Unit)? = null,
    onOpenExpeditions: (() -> Unit)? = null,
    onOpenProfile: (() -> Unit)? = null,
    onOpenCombatCodex: (() -> Unit)? = null,
    isCodexActive: Boolean = false,
    isOfflineMode: Boolean = false,
    onSignInFromOffline: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var resourcesExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ObsidianVoid,
                        MetallicGunmetal,
                        CommandDeck,
                    ),
                ),
            )
            .testTag("command_center_top_bar"),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
            val isCompactWidth = maxWidth < 480.dp
            if (isCompactWidth) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CommandBrandPlate(
                            isOfflineMode = isOfflineMode,
                            onClick = onOpenProfile,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            if (profile != null && onOpenCombatCodex != null) {
                                CommandCodexHeaderButton(
                                    active = isCodexActive,
                                    onClick = onOpenCombatCodex,
                                )
                            }
                            if (profile != null) {
                                ResourceDrawerToggleButton(
                                    expanded = resourcesExpanded,
                                    onClick = { resourcesExpanded = !resourcesExpanded },
                                )
                            }
                            if (isOfflineMode) {
                                CommandOfflineSignInButton(onSignIn = onSignInFromOffline)
                            } else {
                                CommandSignOutButton(onSignOut = onSignOut)
                            }
                        }
                    }
                    if (profile != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            CommandCurrencyReadout(
                                resourceKind = CanonicalResourceKind.POWER_COINS,
                                label = "COINS",
                                value = profile.powerCoins.toString(),
                                modifier = Modifier.weight(1f),
                            )
                            CommandCurrencyReadout(
                                resourceKind = CanonicalResourceKind.MORPHIN_CRYSTALS,
                                label = "CRYS",
                                value = profile.morphinCrystals.toString(),
                                modifier = Modifier.weight(1f),
                            )
                            CommandCurrencyReadout(
                                resourceKind = CanonicalResourceKind.SUPPLY_KEYS,
                                label = "KEYS",
                                value = profile.supplyKeys.toString(),
                                modifier = Modifier.weight(1f),
                            )
                            CommandCurrencyReadout(
                                resourceKind = CanonicalResourceKind.ZORD_ALLOY_XA,
                                label = "XAZORD",
                                value = profile.zordAlloys.toString(),
                                onClick = { resourcesExpanded = !resourcesExpanded },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("top_bar_xazord_readout"),
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CommandBrandPlate(
                        isOfflineMode = isOfflineMode,
                        onClick = onOpenProfile,
                    )

                    if (profile != null) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CommandCurrencyReadout(
                                resourceKind = CanonicalResourceKind.POWER_COINS,
                                label = "COINS",
                                value = profile.powerCoins.toString(),
                            )
                            CommandCurrencyReadout(
                                resourceKind = CanonicalResourceKind.MORPHIN_CRYSTALS,
                                label = "CRYS",
                                value = profile.morphinCrystals.toString(),
                            )
                            CommandCurrencyReadout(
                                resourceKind = CanonicalResourceKind.SUPPLY_KEYS,
                                label = "KEYS",
                                value = profile.supplyKeys.toString(),
                            )
                            CommandCurrencyReadout(
                                resourceKind = CanonicalResourceKind.ZORD_ALLOY_XA,
                                label = "XAZORD",
                                value = profile.zordAlloys.toString(),
                                onClick = { resourcesExpanded = !resourcesExpanded },
                                modifier = Modifier.testTag("top_bar_xazord_readout"),
                            )
                            if (onOpenCombatCodex != null) {
                                CommandCodexHeaderButton(
                                    active = isCodexActive,
                                    onClick = onOpenCombatCodex,
                                )
                            }
                            ResourceDrawerToggleButton(
                                expanded = resourcesExpanded,
                                onClick = { resourcesExpanded = !resourcesExpanded },
                            )
                        }
                    }

                    if (isOfflineMode) {
                        CommandOfflineSignInButton(onSignIn = onSignInFromOffline)
                    } else {
                        CommandSignOutButton(onSignOut = onSignOut)
                    }
                }
            }
        }

        // Expandable Hybrid Team Overview, Materials, Supply Vault & Color Crystals Drawer
        if (profile != null) {
            AnimatedVisibility(
                visible = resourcesExpanded,
                enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(150)),
            ) {
                ExpandableResourceDrawer(
                    profile = profile,
                    rangers = rangers,
                    zords = zords,
                    onOpenBattlePass = {
                        resourcesExpanded = false
                        onOpenBattlePass?.invoke()
                    },
                    onOpenExpeditions = {
                        resourcesExpanded = false
                        onOpenExpeditions?.invoke()
                    },
                )
            }
        }

        // Brushed metallic chrome & yellow Command Center trim line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MetallicChrome.copy(alpha = 0.55f),
                            MorphinGold.copy(alpha = 0.90f),
                            MetallicChrome.copy(alpha = 0.55f),
                        ),
                    ),
                ),
        )
    }
}

@Composable
private fun ResourceDrawerToggleButton(
    expanded: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (expanded) CommandYellowDim else MetallicAlloy,
        border = BorderStroke(1.5.dp, if (expanded) ArcadeNeonGold else MetallicChrome),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("top_bar_expand_resources_button"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Diamond,
                contentDescription = if (expanded) "Collapse material inventory" else "Expand material inventory",
                tint = MorphinGold,
                modifier = Modifier.size(15.dp),
            )
            Icon(
                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = MorphinGold,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun ExpandableResourceDrawer(
    profile: PlayerProfile,
    rangers: List<OwnedRanger>,
    zords: List<OwnedZord>,
    onOpenBattlePass: (() -> Unit)?,
    onOpenExpeditions: (() -> Unit)?,
) {
    val teamPower = remember(profile.squadIds, profile.activeZordId, profile.activeCombinedZordId, rangers, zords) {
        SavedFormationManager.computeTeamPower(
            squadIds = profile.squadIds,
            activeZordId = profile.activeZordId,
            activeCombinedZordId = profile.activeCombinedZordId,
            ownedRangers = rangers,
            ownedZords = zords,
        )
    }
    val inventory = remember(profile, rangers, zords) {
        PlayerInventory.fromDashboardState(profile = profile, rangers = rangers, zords = zords)
    }
    val squadMembers = remember(profile.squadIds, rangers) {
        profile.squadIds.distinct().mapNotNull { id ->
            val def = GameCatalog.getRanger(id) ?: return@mapNotNull null
            val owned = rangers.find { it.rangerId == id }
            def to owned
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 420.dp)
            .background(ObsidianVoid.copy(alpha = 0.96f))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("top_bar_resource_drawer"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HorizontalDivider(color = BorderSteel.copy(alpha = 0.7f))

        // Section 1: Active Team Overview (Cumulative Team Power + Rangers & Equipped Weapons)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(Icons.Filled.Groups, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(14.dp))
                Text(
                    text = "ACTIVE SQUAD OVERVIEW",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                    letterSpacing = 0.8.sp,
                )
            }
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("header_drawer_team_power"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(12.dp))
                    Text(
                        text = "TEAM PWR $teamPower",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                    )
                }
            }
        }

        if (squadMembers.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                squadMembers.forEach { (def, owned) ->
                    val power = GameCatalog.computeRangerPower(def, owned)
                    val weapon = SignatureWeaponCatalog.weaponFor(def.id)
                    val weaponRank = (owned?.weaponRank ?: 1L).toInt().coerceIn(1, SignatureWeaponCatalog.MAX_WEAPON_RANK)
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, def.color.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            RangerPortraitThumbnail(
                                rangerId = def.id,
                                rangerName = def.name,
                                accentColor = def.color,
                                size = 34.dp,
                                suitFormId = profile.equippedSuits[def.id],
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = def.name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${weapon.name} • R$weaponRank",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = weapon.accentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Surface(
                                color = ObsidianVoid,
                                border = BorderStroke(1.dp, def.color.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = "PWR $power",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Command Materials & Battle Pass Resources
        Text(
            text = "COMMAND MATERIALS & PASS",
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MorphinGold,
            letterSpacing = 0.8.sp,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DrawerMaterialPill(
                resourceKind = CanonicalResourceKind.UPGRADE_CORES,
                label = "CORES",
                value = profile.upgradeCores.toString(),
                modifier = Modifier.weight(1f),
            )
            DrawerMaterialPill(
                resourceKind = CanonicalResourceKind.GRID_CREDS,
                label = "PASS CREDS",
                value = profile.gridCreds.toString(),
                onClick = onOpenBattlePass,
                modifier = Modifier
                    .weight(1f)
                    .testTag("top_bar_battle_pass_button"),
            )
            DrawerMaterialPill(
                resourceKind = CanonicalResourceKind.EXPEDITION_GEMS,
                label = "EXP GEMS",
                value = profile.expeditionGems.toString(),
                onClick = onOpenExpeditions,
                modifier = Modifier
                    .weight(1f)
                    .testTag("top_bar_expedition_gems_button"),
            )
            DrawerMaterialPill(
                resourceKind = CanonicalResourceKind.SPEC_OPS_CRYSTALS,
                label = "SPEC OPS",
                value = profile.specOpsCrystals.toString(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("top_bar_spec_ops_crystals_readout"),
            )
        }

        // Section 3: Grid Supply Vault Inventory (kept distinct from Ranger Color Crystals)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(Icons.Filled.Inventory2, contentDescription = null, tint = DragonEmerald, modifier = Modifier.size(13.dp))
            Text(
                text = "GRID SUPPLY VAULT",
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DragonEmerald,
                letterSpacing = 0.8.sp,
            )
        }
        val vaultItems = listOf(
            Triple(CanonicalResourceKind.POWER_COINS, "COINS", inventory.currencyBalance(CurrencyType.POWER_COINS).toString()),
            Triple(CanonicalResourceKind.MORPHIN_CRYSTALS, "CRYSTALS", inventory.currencyBalance(CurrencyType.MORPHIN_CRYSTALS).toString()),
            Triple(CanonicalResourceKind.SUPPLY_KEYS, "KEYS", inventory.currencyBalance(CurrencyType.SUPPLY_KEYS).toString()),
            Triple(CanonicalResourceKind.ZORD_ALLOY_XA, "X-A ALLOY", inventory.currencyBalance(CurrencyType.ZORD_ALLOYS).toString()),
            Triple(CanonicalResourceKind.ZORD_MAT_X, "MAT X", (profile.zordMaterials["x"] ?: 0L).toString()),
            Triple(CanonicalResourceKind.ZORD_MAT_Y, "MAT Y", (profile.zordMaterials["y"] ?: 0L).toString()),
            Triple(CanonicalResourceKind.ZORD_MAT_Z, "MAT Z", (profile.zordMaterials["z"] ?: 0L).toString()),
            Triple(CanonicalResourceKind.EXPEDITION_GEMS, "EXP GEMS", profile.expeditionGems.toString()),
            Triple(CanonicalResourceKind.SPEC_OPS_CRYSTALS, "SPEC OPS", inventory.currencyBalance(CurrencyType.SPEC_OPS_CRYSTALS).toString()),
            Triple(CanonicalResourceKind.UPGRADE_CORES, "CORES", inventory.currencyBalance(CurrencyType.UPGRADE_CORES).toString()),
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.testTag("header_drawer_supply_vault"),
        ) {
            vaultItems.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    pair.forEach { (kind, label, valueText) ->
                        val accent = kind.accentColor
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    CanonicalResourceIcon(
                                        kind = kind,
                                        size = 15.dp,
                                        contentDescription = label,
                                    )
                                    Text(
                                        text = label,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accent,
                                    )
                                }
                                Text(
                                    text = valueText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 4: Ranger Color Crystals (Preserved in existing dedicated location, separate from Supply Vault)
        Text(
            text = "RANGER COLOR CRYSTALS (SM • MD • LG • SC)",
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = CyberCyan,
            letterSpacing = 0.8.sp,
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.testTag("header_drawer_color_crystals"),
        ) {
            GemColor.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    pair.forEach { color ->
                        val sm = MoveProgressionCatalog.gemCount(profile, color, GemTier.SMALL)
                        val md = MoveProgressionCatalog.gemCount(profile, color, GemTier.MEDIUM)
                        val lg = MoveProgressionCatalog.gemCount(profile, color, GemTier.LARGE)
                        val sc = MoveProgressionCatalog.gemCount(profile, color, GemTier.SUPER_CHARGED)
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, color.accent.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    CanonicalResourceIcon(
                                        kind = CanonicalResourceKind.COLOR_CRYSTAL,
                                        gemColor = color,
                                        size = 14.dp,
                                        contentDescription = color.label,
                                    )
                                    Text(
                                        text = color.label.take(3).uppercase(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = color.accent,
                                    )
                                }
                                Text(
                                    text = "$sm/$md/$lg/$sc",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sm + md + lg + sc > 0L) TextPrimary else TextSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerMaterialPill(
    resourceKind: CanonicalResourceKind,
    label: String,
    value: String,
    accent: Color = resourceKind.accentColor,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            CanonicalResourceIcon(
                kind = resourceKind,
                accentOverride = accent,
                size = 16.dp,
                contentDescription = label,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    maxLines = 1,
                )
            }
        }
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            color = CommandDeck,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
            shape = RoundedCornerShape(8.dp),
            modifier = modifier.heightIn(min = 48.dp),
            content = content,
        )
    } else {
        Surface(
            color = CommandDeck,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(8.dp),
            modifier = modifier.heightIn(min = 48.dp),
            content = content,
        )
    }
}

@Composable
private fun CommandBrandPlate(
    isOfflineMode: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = if (onClick != null) {
            Modifier
                .clip(ArcadePixelShapeSmall)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(end = 4.dp)
                .testTag("top_bar_profile_button")
        } else {
            Modifier
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Surface(
            color = ObsidianVoid,
            border = BorderStroke(1.5.dp, if (isOfflineMode) ArcadeNeonCyan else ArcadeNeonGold),
            shape = ArcadePixelShapeSmall,
            modifier = Modifier.size(32.dp),
        ) {
            Box(
                modifier = Modifier.background(
                    Brush.verticalGradient(
                        listOf(
                            if (isOfflineMode) CyberCyan.copy(alpha = 0.35f) else CommandYellowDim.copy(alpha = 0.85f),
                            ObsidianVoid,
                        ),
                    ),
                ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isOfflineMode) Icons.Filled.OfflineBolt else Icons.Filled.Bolt,
                    contentDescription = "Command Center Emblem",
                    tint = if (isOfflineMode) CyberCyan else MorphinGold,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "RANGER SAGA",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MorphinGold,
                letterSpacing = 1.2.sp,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isOfflineMode) CyberCyan else RangerYellow),
                )
                Text(
                    text = if (isOfflineMode) "OFFLINE MODE • LOCAL SAVE" else "COMMAND CENTER CONSOLE",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOfflineMode) CyberCyan else MetallicSilver,
                    letterSpacing = 0.9.sp,
                )
            }
        }
    }
}

@Composable
private fun CommandOfflineSignInButton(onSignIn: () -> Unit) {
    Surface(
        onClick = onSignIn,
        color = MetallicAlloy,
        border = BorderStroke(1.5.dp, ArcadeNeonCyan),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("offline_sign_in_button"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Login,
                contentDescription = "Sign in with Google",
                tint = ArcadeNeonCyan,
                modifier = Modifier.size(17.dp),
            )
            Text(
                text = "SIGN IN",
                fontFamily = PixelifySansFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ArcadeNeonCyan,
            )
        }
    }
}

@Composable
private fun CommandSignOutButton(onSignOut: () -> Unit) {
    Surface(
        onClick = onSignOut,
        color = MetallicAlloy,
        border = BorderStroke(1.5.dp, MetallicChrome),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .size(48.dp)
            .testTag("sign_out_button"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = "Sign out",
                tint = ArcadeNeonGold,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun CommandCurrencyReadout(
    resourceKind: CanonicalResourceKind,
    label: String,
    value: String,
    accent: Color = resourceKind.accentColor,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val border = BorderStroke(
        width = 1.5.dp,
        color = if (onClick != null) ArcadeNeonGold.copy(alpha = 0.80f) else MetallicChrome.copy(alpha = 0.65f),
    )
    if (onClick != null) {
        Surface(
            onClick = onClick,
            color = ObsidianVoid.copy(alpha = 0.94f),
            border = border,
            shape = ArcadePixelShapeSmall,
            modifier = modifier,
        ) {
            CurrencyReadoutRow(resourceKind = resourceKind, label = label, value = value, accent = accent)
        }
    } else {
        Surface(
            color = ObsidianVoid.copy(alpha = 0.94f),
            border = border,
            shape = ArcadePixelShapeSmall,
            modifier = modifier,
        ) {
            CurrencyReadoutRow(resourceKind = resourceKind, label = label, value = value, accent = accent)
        }
    }
}

@Composable
private fun CurrencyReadoutRow(
    resourceKind: CanonicalResourceKind,
    label: String,
    value: String,
    accent: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 5.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CanonicalResourceIcon(
            kind = resourceKind,
            accentOverride = accent,
            size = 14.dp,
            contentDescription = label,
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CommandCodexHeaderButton(
    active: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (active) ArcadeNeonCyan.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.5.dp, if (active) ArcadeNeonCyan else ArcadeNeonCyan.copy(alpha = 0.65f)),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("main_nav_open_combat_codex_button"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.MenuBook,
                contentDescription = "Open Combat Codex",
                tint = ArcadeNeonCyan,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = "CODEX",
                fontFamily = PixelifySansFamily,
                fontSize = 11.sp,
                color = if (active) TextPrimary else ArcadeNeonCyan,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/**
 * 1990s Command Center Bottom Navigation Console Deck (compact / portrait layout).
 * Features matte black chassis, brushed metallic gray bevels, and illuminated command yellow active buttons.
 */
@Composable
fun CommandCenterBottomNavBar(
    items: List<CommandNavItem>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MetallicGunmetal,
                        CommandDeck,
                        ObsidianVoid,
                    ),
                ),
            )
            .testTag("command_center_bottom_nav"),
    ) {
        // Metallic chrome & yellow top console conduit strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MetallicChrome.copy(alpha = 0.5f),
                            MorphinGold,
                            MetallicChrome.copy(alpha = 0.5f),
                        ),
                    ),
                ),
        )

        val isDenseBar = items.size >= 6
        val isUltraDenseBar = items.size >= 7
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = if (isUltraDenseBar) 4.dp else if (isDenseBar) 5.dp else 8.dp, vertical = 7.dp),
        ) {
            val useCompactLabels = maxWidth < 430.dp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (isUltraDenseBar) 3.dp else if (isDenseBar) 4.dp else 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    CommandConsoleNavKey(
                        item = item,
                        dense = isDenseBar,
                        ultraDense = isUltraDenseBar,
                        useCompactLabel = useCompactLabels,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/**
 * Adaptive 1990s Command Center Navigation Rail for wide/tablet viewports.
 */
@Composable
fun CommandCenterNavRail(
    items: List<CommandNavItem>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxHeight()
            .width(92.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        ObsidianVoid,
                        CommandDeck,
                        MetallicGunmetal,
                    ),
                ),
            )
            .testTag("command_center_nav_rail"),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items.forEach { item ->
                CommandConsoleNavKey(
                    item = item,
                    dense = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(2.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MetallicChrome.copy(alpha = 0.5f),
                            MorphinGold,
                            MetallicChrome.copy(alpha = 0.5f),
                        ),
                    ),
                ),
        )
    }
}

@Composable
private fun CommandConsoleNavKey(
    item: CommandNavItem,
    dense: Boolean = false,
    ultraDense: Boolean = false,
    useCompactLabel: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (item.selected) CommandYellowDim else MetallicAlloy.copy(alpha = 0.62f),
        animationSpec = tween(durationMillis = 180),
        label = "navKeyContainer",
    )
    val borderColor by animateColorAsState(
        targetValue = if (item.selected) MorphinGold else MetallicChrome.copy(alpha = 0.45f),
        animationSpec = tween(durationMillis = 180),
        label = "navKeyBorder",
    )
    val contentTint by animateColorAsState(
        targetValue = if (item.selected) MorphinGold else MetallicSilver,
        animationSpec = tween(durationMillis = 180),
        label = "navKeyTint",
    )

    val shape = ArcadePixelShapeSmall
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = if (item.selected) {
                        listOf(containerColor, ObsidianVoid.copy(alpha = 0.94f))
                    } else {
                        listOf(containerColor, CommandDeck)
                    },
                ),
            )
            .border(
                width = if (item.selected) 2.dp else 1.dp,
                color = borderColor,
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = ArcadeNeonGold),
                role = Role.Tab,
                onClick = item.onClick,
            )
            .padding(horizontal = if (dense) 2.dp else 4.dp, vertical = 5.dp)
            .testTag("nav_tab_${item.tag}"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            // Classic 90s Arcade cabinet backlit status LED strip
            Box(
                modifier = Modifier
                    .width(if (item.selected) 22.dp else 10.dp)
                    .height(2.5.dp)
                    .background(if (item.selected) ArcadeNeonGold else MetallicChrome.copy(alpha = 0.45f)),
            )
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = contentTint,
                modifier = Modifier.size(if (ultraDense) 18.dp else if (dense) 19.dp else 20.dp),
            )
            val displayLabel = if (useCompactLabel) item.compactLabel else item.label
            Text(
                text = displayLabel.uppercase(),
                fontFamily = PixelifySansFamily,
                fontSize = if (ultraDense) 8.sp else if (dense) 8.5.sp else 9.5.sp,
                fontWeight = if (item.selected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentTint,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                letterSpacing = if (ultraDense) 0.sp else 0.2.sp,
            )
        }
    }
}

/**
 * Command Center themed Snackbar host (matte black chassis, metallic gray bevel, command yellow copy).
 */
@Composable
fun CommandCenterSnackbarHost(hostState: SnackbarHostState) {
    SnackbarHost(hostState = hostState) { data ->
        Snackbar(
            snackbarData = data,
            containerColor = MetallicGunmetal,
            contentColor = ArcadeNeonGold,
            actionColor = RangerYellow,
            shape = ArcadePixelShapeSmall,
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .border(2.dp, ArcadeNeonGold, ArcadePixelShapeSmall),
        )
    }
}

/**
 * Command Center themed sync error panel matching the 1990s arcade console theme.
 */
@Composable
fun CommandCenterErrorPanel(
    message: String,
    onRetry: () -> Unit,
    onPlayOffline: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MetallicGunmetal,
        border = BorderStroke(2.dp, ArcadeNeonGold.copy(alpha = 0.9f)),
        shape = ArcadePixelShapeSmall,
        modifier = modifier
            .padding(24.dp)
            .fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = MorphinGold,
                modifier = Modifier.size(28.dp),
            )
            Text(
                text = "MORPHIN GRID SYNC ERROR",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MorphinGold,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MetallicSilver,
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MorphinGold,
                    contentColor = ObsidianVoid,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("retry_grid_connection_button"),
            ) {
                Text(
                    text = "RETRY CONNECTION",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            if (onPlayOffline != null) {
                OutlinedButton(
                    onClick = onPlayOffline,
                    border = BorderStroke(1.2.dp, CyberCyan),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("fallback_play_offline_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.OfflineBolt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "PLAY OFFLINE INSTEAD",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}
