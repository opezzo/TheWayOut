package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.combat.CarrierBattleEngine
import com.example.model.CarrierValidationResult
import com.example.model.CarrierZordCatalog
import com.example.model.CarrierZordMode
import com.example.model.CarrierZordSpec
import com.example.model.GameCatalog
import com.example.model.SavedCarrierConfiguration
import com.example.model.SpecialOpsWeaponCatalog
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.hd2d.ZordArtworkSpec
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

/**
 * Dedicated Carrier Zord Configuration Menu accessible from any Carrier Zord's
 * hangar / equipment screen.
 *
 * Allows players to:
 * - Preview Carrier Mode, Warrior Mode, and configured Max Carrier Mode.
 * - Assign canonical compatible Zords to their exact Carrier bay positions.
 * - Inspect predefined formation bonuses (incomplete & complete), deployable Zord,
 *   deployment requirements, and Carrier-Assisted Ultimate.
 * - Review live cross-team equipment conflicts across all 3 Team Formations before saving.
 * - Cancel cleanly to preserve the previous saved configuration.
 */
@Composable
fun CarrierConfigurationDialog(
    spec: CarrierZordSpec,
    data: GameDashboardData,
    onValidateConfig: (SavedCarrierConfiguration) -> CarrierValidationResult,
    onSaveConfig: (SavedCarrierConfiguration) -> Unit,
    onDismiss: () -> Unit,
) {
    val savedMap = remember(data.profile.carrierConfigurations) {
        CarrierZordCatalog.loadAllConfigurations(data.profile.carrierConfigurations)
    }
    val initialConfig = remember(spec.carrierZordId, savedMap) {
        savedMap[spec.carrierZordId] ?: SavedCarrierConfiguration(carrierZordId = spec.carrierZordId)
    }
    var draftAssignments by remember(spec.carrierZordId, initialConfig) {
        mutableStateOf(initialConfig.slotAssignments)
    }
    var previewMode by remember(spec.carrierZordId) {
        mutableStateOf(CarrierZordMode.MAX_CARRIER)
    }

    val ownedUnlockedIds = remember(data.zords) {
        data.zords.filter { it.unlocked }.map { it.zordId }.toSet()
    }
    val draftConfig = remember(spec.carrierZordId, draftAssignments) {
        SavedCarrierConfiguration(
            carrierZordId = spec.carrierZordId,
            slotAssignments = draftAssignments,
        )
    }
    val validation = remember(draftConfig, data.profile.savedFormations, data.profile.activeZordId, data.profile.multiZordIds) {
        onValidateConfig(draftConfig)
    }
    val validAssignedCount = remember(draftConfig, ownedUnlockedIds) {
        draftConfig.slotAssignments.count { (slotId, zordId) ->
            spec.isSlotCompatible(slotId, zordId) && zordId in ownedUnlockedIds
        }
    }
    val activeBonus = remember(spec, validAssignedCount) {
        spec.evaluateBonus(validAssignedCount)
    }
    val canDeployApproved = remember(spec, draftConfig, ownedUnlockedIds) {
        spec.canDeployWith(draftConfig) && draftConfig.assignedZordIds.all { it in ownedUnlockedIds }
    }
    val blackTigerSecretActive = remember(spec.carrierZordId, data.profile, data.rangers) {
        spec.carrierZordId == CarrierZordCatalog.TOR_ID &&
            SpecialOpsWeaponCatalog.shouldActivateBlackTigerMegazord(
                zordId = "zord_white_tiger_megazord",
                squadIds = data.profile.squadIds,
                ownedRangers = data.rangers,
                profile = data.profile,
            )
    }
    val previewFormId = when (previewMode) {
        CarrierZordMode.CARRIER -> spec.carrierFormId
        CarrierZordMode.WARRIOR -> spec.warriorFormId
        CarrierZordMode.MAX_CARRIER -> if (validAssignedCount > 0) {
            CarrierBattleEngine.resolveLoadedMaxCarrierFormId(spec.carrierZordId, blackTigerSecretActive)
        } else {
            CarrierBattleEngine.MAX_CARRIER_EMPTY_FORM_ID
        }
    }
    val previewArtwork: ZordArtworkSpec? = remember(spec.carrierZordId, previewFormId) {
        OverhaulPipelineCatalog.resolveForZord(spec.carrierZordId, previewFormId)
            ?: OverhaulPipelineCatalog.resolveForZord(spec.carrierZordId)
    }
    val hasChanges = draftConfig.slotAssignments != initialConfig.slotAssignments

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = ObsidianVoid,
            border = BorderStroke(1.5.dp, spec.accentColor.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 18.dp)
                .widthIn(max = 560.dp)
                .testTag("carrier_configuration_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${spec.displayName.uppercase()} • CARRIER CONFIGURATION",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Black,
                            color = MorphinGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Universal configuration shared across all 3 Team Formations • $validAssignedCount/${spec.slots.size} Bays Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("carrier_config_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close Carrier Configuration",
                            tint = TextPrimary,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // 1. Live Carrier Formation Mode Preview Stage
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, spec.accentColor.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(168.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                spec.accentColor.copy(alpha = 0.22f),
                                                ObsidianVoid,
                                            ),
                                        ),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                val resId = previewArtwork?.spriteDrawableRes
                                if (resId != null) {
                                    Image(
                                        painter = painterResource(id = resId),
                                        contentDescription = "${spec.displayName} ${previewMode.label} preview",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .height(156.dp)
                                            .fillMaxWidth()
                                            .padding(6.dp),
                                    )
                                }
                                Surface(
                                    color = ObsidianVoid.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, spec.accentColor),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(6.dp),
                                ) {
                                    Text(
                                        text = when {
                                            previewMode == CarrierZordMode.MAX_CARRIER && validAssignedCount == 0 -> "MAX CARRIER (BAYS EMPTY)"
                                            previewMode == CarrierZordMode.MAX_CARRIER && blackTigerSecretActive -> "MAX CARRIER (BLACK TIGER)"
                                            else -> previewMode.label.uppercase()
                                        },
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MorphinGold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                CarrierZordMode.entries.forEach { mode ->
                                    val isSelected = previewMode == mode
                                    Surface(
                                        onClick = { previewMode = mode },
                                        color = if (isSelected) spec.accentColor.copy(alpha = 0.24f) else SteelSurface,
                                        border = BorderStroke(1.dp, if (isSelected) MorphinGold else BorderSteel),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("carrier_preview_mode_${mode.formId}"),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                        ) {
                                            Text(
                                                text = mode.label.replace(" Mode", "").uppercase(),
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isSelected) MorphinGold else TextSecondary,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Live Cross-Team Conflict Validation Banner (Blocks Save until resolved)
                    if (!validation.isValid) {
                        Surface(
                            color = RangerCrimson.copy(alpha = 0.16f),
                            border = BorderStroke(1.4.dp, DangerRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("carrier_config_conflict_banner"),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = "Equipment conflict warning",
                                        tint = DangerRed,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "TEAM EQUIPMENT CONFLICTS (${validation.conflicts.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Black,
                                        color = DangerRed,
                                    )
                                }
                                validation.conflicts.forEach { conflict ->
                                    Text(
                                        text = "• [${conflict.affectedTeamName}] ${conflict.message}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary,
                                        fontSize = 11.sp,
                                    )
                                }
                                Text(
                                    text = "Resolve every affected team conflict before saving. Existing team lineups are never modified silently.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MorphinGold,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    // 3. Canonical Compatible Carried Zord Bay Assignments
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "CANONICAL CARRIER BAYS",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Black,
                                    color = CyberCyan,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val autoMap = mutableMapOf<String, String>()
                                            spec.slots.forEach { slot ->
                                                val ownedCompat = slot.allowedZordIds.firstOrNull { it in ownedUnlockedIds }
                                                if (ownedCompat != null) {
                                                    autoMap[slot.slotId] = ownedCompat
                                                }
                                            }
                                            draftAssignments = autoMap
                                            previewMode = CarrierZordMode.MAX_CARRIER
                                        },
                                        border = BorderStroke(1.dp, CyberCyan),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("carrier_autofill_bays_button"),
                                    ) {
                                        Text("AUTO-FILL", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = CyberCyan)
                                    }
                                    OutlinedButton(
                                        onClick = { draftAssignments = emptyMap() },
                                        border = BorderStroke(1.dp, TextMuted),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("carrier_clear_bays_button"),
                                    ) {
                                        Text("CLEAR", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = TextSecondary)
                                    }
                                }
                            }

                            spec.slots.forEach { slot ->
                                val assignedId = draftAssignments[slot.slotId]
                                val primaryCompatibleId = slot.allowedZordIds.firstOrNull().orEmpty()
                                val compatDef = GameCatalog.getZord(primaryCompatibleId)
                                val isOwned = primaryCompatibleId in ownedUnlockedIds
                                val isAssigned = assignedId == primaryCompatibleId && assignedId.isNotBlank()

                                Surface(
                                    color = if (isAssigned) spec.accentColor.copy(alpha = 0.14f) else SteelSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            isAssigned -> SuccessGreen
                                            !isOwned -> BorderSteel.copy(alpha = 0.6f)
                                            else -> BorderSteel
                                        },
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = slot.label.uppercase(),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = CyberCyan,
                                            )
                                            Text(
                                                text = compatDef?.name ?: primaryCompatibleId,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isOwned) TextPrimary else TextMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${slot.positionHint} • ${if (isOwned) "Unlocked" else "Locked in Hangar"}",
                                                fontSize = 10.sp,
                                                color = if (isOwned) TextSecondary else RangerCrimson,
                                            )
                                        }

                                        if (isOwned) {
                                            Button(
                                                onClick = {
                                                    val next = draftAssignments.toMutableMap()
                                                    if (isAssigned) {
                                                        next.remove(slot.slotId)
                                                    } else {
                                                        next[slot.slotId] = primaryCompatibleId
                                                    }
                                                    draftAssignments = next
                                                    previewMode = CarrierZordMode.MAX_CARRIER
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isAssigned) SuccessGreen else MorphinGold,
                                                    contentColor = ObsidianVoid,
                                                ),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("carrier_slot_toggle_${slot.slotId}"),
                                            ) {
                                                Text(
                                                    text = if (isAssigned) "ASSIGNED" else "ASSIGN",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Black,
                                                )
                                            }
                                        } else {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Lock,
                                                    contentDescription = "Locked compatible Zord",
                                                    tint = TextMuted,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                                Text(
                                                    text = "LOCKED",
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextMuted,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Saving does not globally reserve component Zords. Conflicts apply only when ${spec.displayName} is equipped in an active team.",
                                fontSize = 10.sp,
                                color = TextSecondary,
                            )
                        }
                    }

                    // 4. Predefined Formation Bonuses & Deployable Zord / Carrier-Assisted Ultimate
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "Predefined formation bonuses",
                                    tint = MorphinGold,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "PREDEFINED FORMATION BONUSES (TEMP BATTLE EFFECT)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MorphinGold,
                                )
                            }

                            spec.formationBonuses.forEach { tier ->
                                val isCurrent = activeBonus?.tierId == tier.tierId
                                Surface(
                                    color = if (isCurrent) DragonEmerald.copy(alpha = 0.16f) else SteelSurface,
                                    border = BorderStroke(1.dp, if (isCurrent) DragonEmerald else BorderSteel),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = tier.title,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isCurrent) DragonEmerald else TextPrimary,
                                            )
                                            if (isCurrent) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "Active formation tier",
                                                    tint = DragonEmerald,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            text = tier.summaryText,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MorphinGold,
                                        )
                                        Text(
                                            text = tier.description,
                                            fontSize = 10.sp,
                                            color = TextSecondary,
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = BorderSteel)

                            // Deployment & Carrier-Assisted Ultimate Preview
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = "Deployable Zord and Carrier Ultimate",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "DEPLOYABLE ZORD: ${spec.deployableDisplayName.uppercase()}",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (canDeployApproved) SuccessGreen else CyberCyan,
                                )
                            }
                            Text(
                                text = "Requirement: ${spec.deploymentRequirementText}",
                                fontSize = 10.sp,
                                color = TextSecondary,
                            )
                            Surface(
                                color = ObsidianVoid,
                                border = BorderStroke(1.dp, spec.carrierAssistedUltimate.primaryColor.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "CARRIER-ASSISTED ULTIMATE: ${spec.carrierAssistedUltimate.name}",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MorphinGold,
                                    )
                                    Text(
                                        text = "${spec.carrierAssistedUltimate.energyCost} EN • Unlocked alongside normal Ultimates while ${spec.deployableDisplayName} is deployed.",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberCyan,
                                    )
                                    Text(
                                        text = spec.carrierAssistedUltimate.description,
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                    )
                                }
                            }
                        }
                    }
                }

                // Footer Actions: Cancel (preserves saved) / Save Configuration (blocked on conflicts)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("carrier_config_cancel_button"),
                    ) {
                        Text(
                            text = "CANCEL",
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                        )
                    }
                    Button(
                        onClick = {
                            onSaveConfig(draftConfig)
                            onDismiss()
                        },
                        enabled = validation.isValid && hasChanges,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (validation.isValid) MorphinGold else BorderSteel,
                            contentColor = ObsidianVoid,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .heightIn(min = 48.dp)
                            .testTag("carrier_config_save_button"),
                    ) {
                        Text(
                            text = when {
                                !validation.isValid -> "RESOLVE CONFLICTS"
                                !hasChanges -> "SAVED"
                                else -> "SAVE CONFIGURATION"
                            },
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
