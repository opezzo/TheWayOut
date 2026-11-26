package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.filled.Visibility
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameRepository
import com.example.model.GameCatalog
import com.example.model.OwnedRanger
import com.example.model.RangerSeason
import com.example.model.SeasonalPodCatalog
import com.example.model.SeasonalPodDef
import com.example.model.SignatureWeaponCatalog
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

/**
 * Renders all 7 Season-Specific Supply Pods (including the Alien Aquitar Pod), strictly awarding
 * 3 rewards per pod from that season's eligible pool (Ranger Gems, Color-Aligned Crystals,
 * Currency, Signature Zord Shards, and Signature Weapon Upgrades). Event-exclusive Rangers
 * (Ninjor & In Space Silver) are strictly excluded from all Loot Pods.
 */
@Composable
fun SeasonalSupplyPodsSection(
    data: GameDashboardData,
    onOpenSeasonalPod: (RangerSeason, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("seasonal_pods_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Balance Summary Strip
        Card(
            colors = CardDefaults.cardColors(containerColor = CommandDeck),
            border = BorderStroke(1.2.dp, MorphinGold.copy(alpha = 0.7f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Filled.Inventory2, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "SEASONAL SUPPLY PODS",
                            style = MaterialTheme.typography.titleSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            CanonicalResourceIcon(kind = CanonicalResourceKind.SUPPLY_KEYS, size = 14.dp)
                            Text("${data.profile.supplyKeys} KEYS", style = MaterialTheme.typography.labelSmall, color = RangerCrimson, fontWeight = FontWeight.ExtraBold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            CanonicalResourceIcon(kind = CanonicalResourceKind.MORPHIN_CRYSTALS, size = 14.dp)
                            Text("${data.profile.morphinCrystals} CRYS", style = MaterialTheme.typography.labelSmall, color = DragonEmerald, fontWeight = FontWeight.ExtraBold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            CanonicalResourceIcon(kind = CanonicalResourceKind.GRID_CREDS, size = 14.dp)
                            Text("${data.profile.gridCreds} CREDS", style = MaterialTheme.typography.labelSmall, color = MorphinGold, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                Text(
                    text = "Each Season Pod grants strictly 3 rewards sampled from eligible Ranger Shards, Signature Zord Shards, Signature Weapons, Color Crystals, Upgrade Materials, Coins, and Grid Creds. Event-Exclusive Rangers never drop from Pods.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }

        SeasonalPodCatalog.pods.forEach { pod ->
            SeasonalPodCard(
                pod = pod,
                ownedRangers = data.rangers,
                equippedSuits = data.profile.equippedSuits,
                keysOwned = data.profile.supplyKeys,
                crystalsOwned = data.profile.morphinCrystals,
                onOpenWithKey = { onOpenSeasonalPod(pod.season, false) },
                onOpenWithCrystals = { onOpenSeasonalPod(pod.season, true) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeasonalPodCard(
    pod: SeasonalPodDef,
    ownedRangers: List<OwnedRanger>,
    equippedSuits: Map<String, String>,
    keysOwned: Long,
    crystalsOwned: Long,
    onOpenWithKey: () -> Unit,
    onOpenWithCrystals: () -> Unit,
) {
    val zordDef = GameCatalog.getZord(pod.signatureZordId)
    val zordName = zordDef?.name ?: "Signature Zord"
    val eligibleRangers = remember(pod.season, ownedRangers) {
        SeasonalPodCatalog.eligibleRangersFor(pod.season, ownedRangers)
    }
    val weaponExamples = remember(eligibleRangers) {
        eligibleRangers.take(3).map { SignatureWeaponCatalog.weaponFor(it.id).name }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.4.dp, pod.accentColor.copy(alpha = 0.78f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("seasonal_pod_card_${pod.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pod.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = pod.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = pod.accentColor.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, pod.accentColor),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = pod.season.badgeCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = pod.accentColor,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            // Visual Reward Preview Panel (shows real eligible rewards without invented % odds)
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, pod.accentColor.copy(alpha = 0.42f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pod_reward_preview_${pod.id}"),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Visibility,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "REWARD PREVIEW",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Text(
                            text = "3 REWARDS PER POD",
                            fontSize = 9.sp,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }

                    // Example Eligible Ranger Shards Strip
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        items(eligibleRangers.take(5), key = { "prev_${pod.id}_${it.id}" }) { r ->
                            Surface(
                                color = SteelSurface,
                                border = BorderStroke(1.dp, r.color.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    RangerPortraitThumbnail(
                                        rangerId = r.id,
                                        rangerName = r.name,
                                        accentColor = r.color,
                                        size = 24.dp,
                                        suitFormId = equippedSuits[r.id],
                                    )
                                    Column {
                                        Text(
                                            text = r.name,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = "Shards",
                                            fontSize = 8.sp,
                                            color = r.color,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Signature Zord, Weapons, Upgrade Materials & Currencies Preview Chips
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PodLootTag("Zord: $zordName Shards", MorphinGold)
                        if (weaponExamples.isNotEmpty()) {
                            PodLootTag("Weapons: ${weaponExamples.joinToString(", ")}", RangerCrimson)
                        }
                        PodLootTag("Crystals: ${pod.crystalColors.joinToString(" • ") { it.label }}", CyberCyan)
                        PodLootTag("Materials: Cores & X-A Alloys", DragonEmerald)
                        PodLootTag("Currencies: Power Coins & Grid Creds", MorphinGold)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onOpenWithKey,
                    enabled = keysOwned >= pod.keyCost,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DragonEmerald,
                        contentColor = ObsidianVoid,
                        disabledContainerColor = SteelElevated,
                        disabledContentColor = TextSecondary,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("open_pod_key_${pod.id}"),
                ) {
                    CanonicalResourceIcon(kind = CanonicalResourceKind.SUPPLY_KEYS, size = 16.dp)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("${pod.keyCost} KEY", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                }

                OutlinedButton(
                    onClick = onOpenWithCrystals,
                    enabled = crystalsOwned >= pod.crystalCost,
                    border = BorderStroke(1.2.dp, if (crystalsOwned >= pod.crystalCost) MorphinGold else BorderSteel),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("open_pod_crys_${pod.id}"),
                ) {
                    CanonicalResourceIcon(kind = CanonicalResourceKind.MORPHIN_CRYSTALS, size = 16.dp)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${pod.crystalCost} CRYS (MEGA)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (crystalsOwned >= pod.crystalCost) MorphinGold else TextSecondary,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun PodLootTag(label: String, color: Color) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}

/**
 * Rich multi-category unboxing modal showing all 5 Seasonal Supply Pod drops cleanly.
 */
@Composable
fun SeasonalLootOutcomeDialog(
    outcome: GameRepository.LootBoxOutcome,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.86f)),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(2.dp, MorphinGold),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .padding(22.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Filled.Inventory2, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(44.dp))
                Text(
                    text = "${outcome.podName.uppercase()} OPENED!",
                    style = MaterialTheme.typography.titleLarge,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )
                if (!outcome.seasonLabel.isNullOrBlank()) {
                    Text(
                        text = outcome.seasonLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = "${if (outcome.rewards.isNotEmpty()) outcome.rewards.take(3).size else 3} REWARDS DRAWN FROM LOOT POOL",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                if (outcome.rewards.isNotEmpty()) {
                    outcome.rewards.take(3).forEachIndexed { idx, reward ->
                        val (resourceKind, accent) = when {
                            reward.category.contains("CRED", ignoreCase = true) -> CanonicalResourceKind.GRID_CREDS to MorphinGold
                            reward.category.contains("ZORD", ignoreCase = true) -> CanonicalResourceKind.ZORD_SHARD to DragonEmerald
                            reward.category.contains("CRYSTAL", ignoreCase = true) -> CanonicalResourceKind.COLOR_CRYSTAL to CyberCyan
                            reward.category.contains("WEAPON", ignoreCase = true) -> CanonicalResourceKind.INFO to RangerCrimson
                            reward.category.contains("RANGER", ignoreCase = true) -> CanonicalResourceKind.RANGER_SHARD to MorphinGold
                            reward.label.contains("Core", ignoreCase = true) -> CanonicalResourceKind.UPGRADE_CORES to CyberCyan
                            reward.label.contains("XA", ignoreCase = true) || reward.label.contains("Alloy", ignoreCase = true) -> CanonicalResourceKind.ZORD_ALLOY_XA to DragonEmerald
                            else -> CanonicalResourceKind.POWER_COINS to MorphinGold
                        }
                        val rarityAccent = when (reward.rarity.uppercase()) {
                            "LEGENDARY" -> MorphinGold
                            "EPIC" -> RangerCrimson
                            "RARE" -> CyberCyan
                            else -> DragonEmerald
                        }
                        val matchedWeaponRangerId = if (reward.category.contains("WEAPON", ignoreCase = true)) {
                            com.example.model.SignatureWeaponCatalog.allWeapons.firstOrNull { w ->
                                reward.label.contains(w.name, ignoreCase = true)
                            }?.rangerId
                        } else {
                            null
                        }
                        OutcomeRewardRow(
                            resourceKind = resourceKind,
                            label = "${reward.category} • ${reward.rarity.uppercase()}",
                            value = "${reward.amountText} ${reward.label}",
                            accent = accent,
                            rarityAccent = rarityAccent,
                            weaponRangerId = matchedWeaponRangerId,
                            modifier = Modifier.testTag("loot_reward_item_$idx"),
                        )
                    }
                } else {
                    OutcomeRewardRow(
                        resourceKind = if (outcome.isZord) CanonicalResourceKind.ZORD_SHARD else CanonicalResourceKind.RANGER_SHARD,
                        label = if (outcome.isZord) "ZORD GEMS" else "RANGER GEMS",
                        value = "+${outcome.shardsGranted}x ${outcome.targetName}",
                        accent = MorphinGold,
                    )
                    if (!outcome.zordTargetName.isNullOrBlank() && outcome.zordShardsGranted > 0L) {
                        OutcomeRewardRow(
                            resourceKind = CanonicalResourceKind.ZORD_SHARD,
                            label = "SIGNATURE ZORD GEMS",
                            value = "+${outcome.zordShardsGranted}x ${outcome.zordTargetName}",
                            accent = DragonEmerald,
                        )
                    }
                    if (!outcome.colorCrystalSummary.isNullOrBlank()) {
                        OutcomeRewardRow(
                            resourceKind = CanonicalResourceKind.COLOR_CRYSTAL,
                            label = "COLOR CRYSTALS",
                            value = outcome.colorCrystalSummary,
                            accent = CyberCyan,
                        )
                    }
                    if (!outcome.weaponUpgradeSummary.isNullOrBlank()) {
                        val legacyWeaponRangerId = com.example.model.SignatureWeaponCatalog.allWeapons.firstOrNull { w ->
                            outcome.weaponUpgradeSummary.contains(w.name, ignoreCase = true)
                        }?.rangerId
                        OutcomeRewardRow(
                            resourceKind = CanonicalResourceKind.INFO,
                            label = "SIGNATURE WEAPON",
                            value = outcome.weaponUpgradeSummary,
                            accent = RangerCrimson,
                            weaponRangerId = legacyWeaponRangerId,
                        )
                    }
                    OutcomeRewardRow(
                        resourceKind = CanonicalResourceKind.POWER_COINS,
                        label = "CURRENCY & MATERIALS",
                        value = buildString {
                            append("+${outcome.bonusCoins} Coins • +${outcome.bonusCores} Cores • +${outcome.bonusAlloys} XAZord")
                            if (outcome.bonusGridCreds > 0) append(" • +${outcome.bonusGridCreds} Grid Creds")
                        },
                        accent = DragonEmerald,
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("dismiss_loot_outcome_button"),
                ) {
                    Text("COLLECT REWARDS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun OutcomeRewardRow(
    resourceKind: CanonicalResourceKind,
    label: String,
    value: String,
    accent: Color,
    rarityAccent: Color = accent,
    weaponRangerId: String? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, rarityAccent.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!weaponRangerId.isNullOrBlank()) {
                com.example.ui.hd2d.Hd2dSignatureWeaponSprite(
                    rangerId = weaponRangerId,
                    size = 34.dp,
                    showArcadeFrame = true,
                    accentOverride = rarityAccent,
                    animateGlow = false,
                )
            } else {
                CanonicalResourceIcon(
                    kind = resourceKind,
                    size = 24.dp,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = rarityAccent, fontWeight = FontWeight.ExtraBold)
                Text(value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}
