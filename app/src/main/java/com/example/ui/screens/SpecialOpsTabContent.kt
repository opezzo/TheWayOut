package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.EndlessArenaCatalog
import com.example.model.EndlessArenaKind
import com.example.model.GameCatalog
import com.example.model.MissionDef
import com.example.model.PlayerProfile
import com.example.model.SpecialOpsCatalog
import com.example.model.SpecialOpsDifficulty
import com.example.model.SpecialOpsMissionDef
import com.example.model.SpecialOpsShopItemKind
import com.example.model.SpecialOpsShopListing
import com.example.model.SpecialOpsWeaponCatalog
import com.example.model.SpecialOpsWeeklyChallengeDef
import com.example.model.StoryDifficulty
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.hd2d.Hd2dSignatureWeaponSprite
import com.example.ui.state.CombatHubUiTempState
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

@Composable
fun SpecialOpsTabContent(
    data: GameDashboardData,
    onLaunchSpecialOps: (SpecialOpsMissionDef, SpecialOpsDifficulty) -> Unit,
    onLaunchEndlessArena: (EndlessArenaKind) -> Unit = {},
    onClaimSpecialOpsChallenge: (String) -> Unit,
    onPurchaseSpecialOpsShopItem: (String) -> Unit,
    onLaunchLegacyMission: (MissionDef, StoryDifficulty) -> Unit,
    combatHubSession: CombatHubUiTempState? = null,
    onUpdateCombatHubSession: ((CombatHubUiTempState) -> CombatHubUiTempState) -> Unit = {},
) {
    val weekKey = remember { SpecialOpsCatalog.currentWeekKey() }
    val activeOperations = remember(weekKey) { SpecialOpsCatalog.activeOperationsForWeek(weekKey) }
    val weeklyChallenges = remember(weekKey) { SpecialOpsCatalog.weeklyChallengesForWeek(weekKey) }
    val isCurrentWeekSaved = data.profile.specOpsWeekKey == weekKey

    var localSection by remember { mutableIntStateOf(0) } // 0=Weekly Ops, 1=Challenges, 2=Shop
    val selectedSection = combatHubSession?.specialOpsSection ?: localSection
    val setSelectedSection: (Int) -> Unit = { sec ->
        localSection = sec
        onUpdateCombatHubSession { it.copy(specialOpsSection = sec) }
    }
    val selectedDifficultyByOp = remember(weekKey) { mutableStateMapOf<String, SpecialOpsDifficulty>() }
    var pendingPurchaseListing by remember { mutableStateOf<SpecialOpsShopListing?>(null) }

    val claimableChallengeCount = remember(weeklyChallenges, data.profile, isCurrentWeekSaved) {
        weeklyChallenges.count { ch ->
            val progress = if (isCurrentWeekSaved) (data.profile.specOpsChallengeProgress[ch.metricKey] ?: 0L) else 0L
            val claimed = isCurrentWeekSaved && ch.id in data.profile.specOpsClaimedChallenges
            !claimed && progress >= ch.targetCount
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("special_ops_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Command Header + Spec Ops Crystals Balance
        item(key = "specops_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.5.dp, CyberCyan.copy(alpha = 0.75f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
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
                                text = "SPECIAL OPS COMMAND",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberCyan,
                            )
                            Text(
                                text = "Weekly Rotation $weekKey • ${activeOperations.size} Active Operations + Standard & Apex Arenas",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.2.dp, CyberCyan),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("specops_crystal_balance_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                CanonicalResourceIcon(
                                    kind = CanonicalResourceKind.SPEC_OPS_CRYSTALS,
                                    size = 18.dp,
                                    contentDescription = "Spec Ops Crystals",
                                )
                                Column {
                                    Text(
                                        text = "${data.profile.specOpsCrystals}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextPrimary,
                                    )
                                    Text(
                                        text = "SPEC OPS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberCyan,
                                    )
                                }
                            }
                        }
                    }

                    // Section selector pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = selectedSection == 0,
                            onClick = { setSelectedSection(0) },
                            leadingIcon = {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = {
                                Text("WEEKLY OPS (${activeOperations.size})", fontWeight = FontWeight.Bold)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberCyan,
                                selectedLabelColor = ObsidianVoid,
                                selectedLeadingIconColor = ObsidianVoid,
                                containerColor = CommandDeck,
                                labelColor = TextPrimary,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("specops_tab_weekly_ops"),
                        )
                        FilterChip(
                            selected = selectedSection == 3,
                            onClick = { setSelectedSection(3) },
                            leadingIcon = {
                                Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = {
                                Text("ENDLESS 3-RANGER ARENA", fontWeight = FontWeight.Bold)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MorphinGold,
                                selectedLabelColor = ObsidianVoid,
                                selectedLeadingIconColor = ObsidianVoid,
                                containerColor = CommandDeck,
                                labelColor = TextPrimary,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("specops_tab_standard_arena"),
                        )
                        FilterChip(
                            selected = selectedSection == 4,
                            onClick = { setSelectedSection(4) },
                            leadingIcon = {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = {
                                Text("ENDLESS SOLO ARENA", fontWeight = FontWeight.Bold)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RangerCrimson,
                                selectedLabelColor = ObsidianVoid,
                                selectedLeadingIconColor = ObsidianVoid,
                                containerColor = CommandDeck,
                                labelColor = TextPrimary,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("specops_tab_apex_arena"),
                        )
                        FilterChip(
                            selected = selectedSection == 1,
                            onClick = { setSelectedSection(1) },
                            leadingIcon = {
                                Icon(Icons.Filled.MilitaryTech, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = {
                                Text(
                                    text = if (claimableChallengeCount > 0) "CHALLENGES ($claimableChallengeCount)" else "CHALLENGES",
                                    fontWeight = FontWeight.Bold,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MorphinGold,
                                selectedLabelColor = ObsidianVoid,
                                selectedLeadingIconColor = ObsidianVoid,
                                containerColor = CommandDeck,
                                labelColor = TextPrimary,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("specops_tab_challenges"),
                        )
                        FilterChip(
                            selected = selectedSection == 2,
                            onClick = { setSelectedSection(2) },
                            leadingIcon = {
                                Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = {
                                Text("SPEC OPS SHOP", fontWeight = FontWeight.Bold)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DragonEmerald,
                                selectedLabelColor = ObsidianVoid,
                                selectedLeadingIconColor = ObsidianVoid,
                                containerColor = CommandDeck,
                                labelColor = TextPrimary,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("specops_tab_shop"),
                        )
                    }

                    // Contextual Black-Ops Prefix Weapons inspection toggle bar (always visible without horizontal scroll)
                    val specOpsWeapons = remember { com.example.model.PrefixWeaponPolicyRegistry.specialOpsWeapons() }
                    val ownedSpecOpsWeaponCount = remember(specOpsWeapons, data.profile.unlockedMachineWeaponIds) {
                        specOpsWeapons.count { it.id in data.profile.unlockedMachineWeaponIds }
                    }
                    Surface(
                        onClick = { setSelectedSection(if (selectedSection == 5) 0 else 5) },
                        color = if (selectedSection == 5) CyberCyan else CommandDeck,
                        border = BorderStroke(1.2.dp, if (selectedSection == 5) MorphinGold else CyberCyan.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("specops_tab_weapons"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Filled.Diamond,
                                    contentDescription = "Special Ops Black-Ops Weapons",
                                    tint = if (selectedSection == 5) ObsidianVoid else CyberCyan,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "BLACK-OPS PREFIX WEAPONS ($ownedSpecOpsWeaponCount/${specOpsWeapons.size} OWNED)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selectedSection == 5) ObsidianVoid else CyberCyan,
                                )
                            }
                            Text(
                                text = if (selectedSection == 5) "CLOSE COLLECTION" else "VIEW COLLECTION",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selectedSection == 5) ObsidianVoid else MorphinGold,
                            )
                        }
                    }
                }
            }
        }

        when (selectedSection) {
            0 -> {
                items(activeOperations, key = { it.id }) { op ->
                    val difficulty = selectedDifficultyByOp[op.id] ?: SpecialOpsDifficulty.OPERATIVE
                    SpecialOpsMissionCard(
                        operation = op,
                        difficulty = difficulty,
                        profile = data.profile,
                        weekKey = weekKey,
                        onSelectDifficulty = { selectedDifficultyByOp[op.id] = it },
                        onDeploy = { onLaunchSpecialOps(op, difficulty) },
                    )
                }
            }

            3 -> {
                item(key = "specops_endless_trio_arena") {
                    val bestWave = data.profile.endlessArenaBestWave[EndlessArenaKind.THREE_RANGER.key] ?: 0L
                    val squadNames = data.profile.squadIds.take(3).mapNotNull { GameCatalog.getRanger(it)?.name }
                    EndlessArenaLaunchCard(
                        kind = EndlessArenaKind.THREE_RANGER,
                        bestWave = bestWave,
                        squadSummary = if (squadNames.isEmpty()) "Active 3-Ranger Squad" else squadNames.joinToString(" • "),
                        accent = MorphinGold,
                        rulesBullets = listOf(
                            "Continuous roguelite survival — new enemy waves teleport directly into the same battle without resetting HP, EP, or buffs.",
                            "Escalating Enemy Power Rating with Elite Waves every 3rd wave and Boss Waves every 5th wave.",
                            "Pause every 2 waves to pick 1 of 3 randomized Three-Ranger Synergy Perks that stack across the run.",
                            "Depth-scaled Spec Ops Crystals, Power Coins & Upgrade Cores finalized once when the run ends.",
                            "Qualifying milestones (Waves 4, 6, 8+) roll percentage drops from the 18-weapon Black-Ops Collection.",
                        ),
                        exclusiveNote = null,
                        onLaunch = { onLaunchEndlessArena(EndlessArenaKind.THREE_RANGER) },
                    )
                }
            }

            4 -> {
                item(key = "specops_endless_solo_arena") {
                    val bestWave = data.profile.endlessArenaBestWave[EndlessArenaKind.SOLO.key] ?: 0L
                    val leadRangerName = data.profile.squadIds.firstOrNull()?.let { GameCatalog.getRanger(it)?.name } ?: "Lead Ranger"
                    val ownsBlackSaba = SpecialOpsWeaponCatalog.BLACK_SABA_ID in data.profile.unlockedMachineWeaponIds
                    EndlessArenaLaunchCard(
                        kind = EndlessArenaKind.SOLO,
                        bestWave = bestWave,
                        squadSummary = "Lead Ranger Solo: $leadRangerName (Zords Disabled)",
                        accent = RangerCrimson,
                        rulesBullets = listOf(
                            "Continuous 1-Ranger Solo roguelite survival — seamless wave teleports preserve active HP, EP, and buffs.",
                            "Escalating Enemy Power Rating with Elite Waves every 3rd wave and Solo Boss Milestones every 5th wave.",
                            "Pause every 2 waves to pick 1 of 3 randomized Solo Survival Perks (sustain, evasion, counter-burst, crit surge).",
                            "Depth-scaled rewards finalized once upon defeat or extraction.",
                            "Qualifying milestones roll percentage drops from the general Special Ops Weapon Collection PLUS an independent Solo-Only Black Saba roll!",
                        ),
                        exclusiveNote = if (ownsBlackSaba) {
                            "BLACK SABA OWNED! Equip on White Tiger MMPR Ranger to automatically transform White Tiger Megazord into Black Tiger Megazord."
                        } else {
                            "SOLO ARENA EXCLUSIVE DROP: Black Saba (extended black-metallic Saba) drops ONLY here on its own percentage chance — automatically unlocks Black Tiger Megazord transformation when equipped on White Tiger MMPR Ranger!"
                        },
                        onLaunch = { onLaunchEndlessArena(EndlessArenaKind.SOLO) },
                    )
                }
            }

            1 -> {
                items(weeklyChallenges, key = { it.id }) { challenge ->
                    val progress = if (isCurrentWeekSaved) {
                        data.profile.specOpsChallengeProgress[challenge.metricKey] ?: 0L
                    } else {
                        0L
                    }
                    val claimed = isCurrentWeekSaved && challenge.id in data.profile.specOpsClaimedChallenges
                    SpecialOpsChallengeCard(
                        challenge = challenge,
                        progress = progress,
                        claimed = claimed,
                        onClaim = { onClaimSpecialOpsChallenge(challenge.id) },
                    )
                }
            }

            5 -> {
                val specOpsWeapons = com.example.model.PrefixWeaponPolicyRegistry.specialOpsWeapons()
                val ownedCount = specOpsWeapons.count { it.id in data.profile.unlockedMachineWeaponIds }
                item(key = "specops_weapons_header") {
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.2.dp, CyberCyan.copy(alpha = 0.75f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("specops_weapons_collection_header"),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "SPECIAL OPS BLACK-OPS WEAPON COLLECTION",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CyberCyan,
                                )
                                Surface(
                                    color = ObsidianVoid,
                                    border = BorderStroke(1.dp, MorphinGold),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = "$ownedCount/${specOpsWeapons.size} ACQUIRED",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MorphinGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            Text(
                                text = "Inspect all prefix weapons obtainable exclusively through Special Ops Master Difficulty operations and Endless Spec Ops Arena milestones. These tactical weapons are earned through combat drops only and cannot be purchased.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }

                items(specOpsWeapons, key = { it.id }) { weapon ->
                    SpecialOpsPrefixWeaponInspectionCard(
                        weapon = weapon,
                        data = data,
                    )
                }
            }

            else -> {
                item(key = "specops_shop_info") {
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, DragonEmerald.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "SPECIAL OPS REQUISITION ARMORY",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = DragonEmerald,
                            )
                            Text(
                                text = "Exchange Spec Ops Crystals for the Green Samurai Ranger, Samurai Star Zord, unassigned Megazords (Dragonzord Battle Mode, Mega Thunder, Delta Squad, Shogun Megazord), and weekly supplies.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }

                items(SpecialOpsCatalog.shopListings, key = { it.id }) { listing ->
                    val purchaseKey = SpecialOpsCatalog.shopPurchaseCountKey(listing, weekKey)
                    val purchasedCount = if (listing.isOneTimeLifetimeUnlock || isCurrentWeekSaved) {
                        (data.profile.specOpsShopPurchases[purchaseKey] ?: 0L).toInt()
                    } else {
                        0
                    }
                    val alreadyOwned = when (listing.kind) {
                        SpecialOpsShopItemKind.RANGER_UNLOCK -> data.rangers.any { it.rangerId == listing.targetId && it.unlocked }
                        SpecialOpsShopItemKind.ZORD_UNLOCK -> data.zords.any { it.zordId == listing.targetId && it.unlocked }
                        else -> false
                    }
                    SpecialOpsShopCard(
                        listing = listing,
                        crystalBalance = data.profile.specOpsCrystals,
                        purchasedCount = purchasedCount,
                        alreadyOwned = alreadyOwned,
                        onRequestPurchase = { pendingPurchaseListing = listing },
                    )
                }
            }
        }
    }

    pendingPurchaseListing?.let { listing ->
        val alreadyOwned = when (listing.kind) {
            SpecialOpsShopItemKind.RANGER_UNLOCK -> data.rangers.any { it.rangerId == listing.targetId && it.unlocked }
            SpecialOpsShopItemKind.ZORD_UNLOCK -> data.zords.any { it.zordId == listing.targetId && it.unlocked }
            else -> false
        }
        AlertDialog(
            onDismissRequest = { pendingPurchaseListing = null },
            containerColor = SteelSurface,
            title = {
                Text(
                    text = "Confirm Requisition",
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = listing.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    if (alreadyOwned && listing.isOneTimeLifetimeUnlock) {
                        Text(
                            text = "Already owned: purchasing converts into +${listing.duplicateRefundShards} Shards.",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "Cost: ${listing.crystalCost} Spec Ops Crystals (Balance: ${data.profile.specOpsCrystals})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPurchaseSpecialOpsShopItem(listing.id)
                        pendingPurchaseListing = null
                    },
                    enabled = data.profile.specOpsCrystals >= listing.crystalCost,
                    colors = ButtonDefaults.buttonColors(containerColor = DragonEmerald, contentColor = ObsidianVoid),
                    modifier = Modifier.testTag("specops_shop_confirm_purchase"),
                ) {
                    Text("CONFIRM", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingPurchaseListing = null },
                    modifier = Modifier.testTag("specops_shop_cancel_purchase"),
                ) {
                    Text("CANCEL", color = TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun SpecialOpsMissionCard(
    operation: SpecialOpsMissionDef,
    difficulty: SpecialOpsDifficulty,
    profile: PlayerProfile,
    weekKey: String,
    onSelectDifficulty: (SpecialOpsDifficulty) -> Unit,
    onDeploy: () -> Unit,
) {
    val preview = remember(operation.id, difficulty, profile.specOpsDifficultyClears, weekKey) {
        SpecialOpsCatalog.previewRewards(operation, difficulty, profile, weekKey)
    }
    val shardTargetName = remember(operation.rewardShardTargetId, operation.isZordShardReward) {
        if (operation.isZordShardReward) {
            GameCatalog.getZord(operation.rewardShardTargetId)?.name ?: "Zord"
        } else {
            GameCatalog.getRanger(operation.rewardShardTargetId)?.name ?: "Ranger"
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.5.dp, operation.accentColor.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("specop_card_${operation.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = operation.accentColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = if (operation.isZordOperation) "${operation.codeName} • ZORD OP" else operation.codeName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = operation.accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = "REC LV ${preview.recommendedLevel} • PWR ${preview.recommendedPower}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                )
            }

            Text(
                text = operation.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
            )
            Text(
                text = "${operation.sector} • ${operation.primaryObjective}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            // Mission Hazard Intel Box
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, difficulty.badgeColor.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = difficulty.badgeColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "HAZARD: ${operation.hazardTitle}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = difficulty.badgeColor,
                        )
                        Text(
                            text = "${operation.hazardDescription} ${difficulty.tacticalSummary}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }

            // Escalating 4-Tier Difficulty Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SpecialOpsDifficulty.entries.forEach { tier ->
                    val selected = tier == difficulty
                    val tierClearKey = SpecialOpsCatalog.difficultyClearKey(weekKey, operation.id, tier)
                    val cleared = (profile.specOpsDifficultyClears[tierClearKey] ?: 0L) > 0L
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectDifficulty(tier) },
                        label = {
                            Text(
                                text = if (cleared) "${tier.label} ✓" else tier.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = tier.badgeColor,
                            selectedLabelColor = ObsidianVoid,
                            containerColor = CommandDeck,
                            labelColor = tier.badgeColor,
                        ),
                        modifier = Modifier.testTag("specop_diff_${operation.id}_${tier.key}"),
                    )
                }
            }

            // Master Difficulty Weekly Debuff Callout (Special Ops Rotating Missions ONLY)
            val weeklyMasterDebuff = remember(operation.id, weekKey, difficulty) {
                if (difficulty == SpecialOpsDifficulty.MASTER) {
                    SpecialOpsCatalog.weeklyMasterDebuffFor(operation.id, weekKey)
                } else null
            }
            val assignedSpecOpsWeapon = remember(operation.id, profile.specOpsMissionWeaponAssignments) {
                SpecialOpsWeaponCatalog.assignedWeaponForMission(operation.id, profile.specOpsMissionWeaponAssignments)
            }
            if (weeklyMasterDebuff != null) {
                Surface(
                    color = RangerCrimson.copy(alpha = 0.14f),
                    border = BorderStroke(1.2.dp, weeklyMasterDebuff.accentColor),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("specop_master_debuff_${operation.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Weekly Master Debuff",
                            tint = weeklyMasterDebuff.accentColor,
                            modifier = Modifier.size(16.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "WEEKLY MASTER DEBUFF ($weekKey): ${weeklyMasterDebuff.name.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = weeklyMasterDebuff.accentColor,
                            )
                            Text(
                                text = weeklyMasterDebuff.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                            )
                        }
                    }
                }
            }

            // Permanently Assigned Exclusive Black-Ops Weapon Drop Info
            if (assignedSpecOpsWeapon != null) {
                val ownsAssigned = assignedSpecOpsWeapon.id in profile.unlockedMachineWeaponIds
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(
                        1.dp,
                        if (difficulty == SpecialOpsDifficulty.MASTER) MorphinGold else BorderSteel,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("specop_assigned_weapon_${operation.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Hd2dSignatureWeaponSprite(
                            rangerId = assignedSpecOpsWeapon.rangerId,
                            size = 40.dp,
                            showArcadeFrame = true,
                            accentOverride = assignedSpecOpsWeapon.accentColor,
                            alternateWeaponId = assignedSpecOpsWeapon.id,
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "ASSIGNED BLACK-OPS DROP: ${assignedSpecOpsWeapon.name}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (ownsAssigned) SuccessGreen else MorphinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (ownsAssigned) {
                                    "OWNED • Permanent Mission Assignment • Unique Skill & Ult"
                                } else {
                                    "${(SpecialOpsWeaponCatalog.MASTER_MISSION_DROP_CHANCE * 100).toInt()}% Master Difficulty Drop Chance (Non-Guaranteed) • Permanent Assignment"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }

            // Reward Preview Strip
            Surface(
                color = ObsidianVoid,
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = if (preview.isFirstClear) {
                            "FIRST-CLEAR BONUS: +${preview.specOpsCrystals} Spec Ops Crystals"
                        } else {
                            "REPEAT CLEAR: +${preview.specOpsCrystals} Spec Ops Crystals"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberCyan,
                    )
                    Text(
                        text = "+${preview.coins} Coins • +${preview.alloys} Alloys • +${preview.cores} Cores • ${preview.shardAmount}x $shardTargetName Shards",
                        style = MaterialTheme.typography.labelSmall,
                        color = DragonEmerald,
                    )
                }
            }

            Button(
                onClick = onDeploy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = difficulty.badgeColor,
                    contentColor = ObsidianVoid,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("launch_specop_${operation.id}"),
            ) {
                Icon(
                    imageVector = if (operation.isZordOperation) Icons.Filled.Shield else Icons.Filled.PlayArrow,
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (operation.isZordOperation) {
                        "DEPLOY ZORD • ${difficulty.label.uppercase()}"
                    } else {
                        "DEPLOY STRIKE • ${difficulty.label.uppercase()}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
private fun SpecialOpsChallengeCard(
    challenge: SpecialOpsWeeklyChallengeDef,
    progress: Long,
    claimed: Boolean,
    onClaim: () -> Unit,
) {
    val clampedProgress = progress.coerceAtMost(challenge.targetCount)
    val frac = if (challenge.targetCount > 0L) (clampedProgress.toFloat() / challenge.targetCount.toFloat()).coerceIn(0f, 1f) else 1f
    val ready = !claimed && progress >= challenge.targetCount

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(
            width = if (ready) 1.6.dp else 1.dp,
            color = when {
                claimed -> SuccessGreen.copy(alpha = 0.6f)
                ready -> MorphinGold
                else -> BorderSteel
            },
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("specop_challenge_${challenge.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = challenge.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    color = CyberCyan.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, CyberCyan),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "+${challenge.rewardCrystals} SPEC OPS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = challenge.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            LinearProgressIndicator(
                progress = { frac },
                color = if (claimed) SuccessGreen else MorphinGold,
                trackColor = CommandDeck,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Progress: $clampedProgress / ${challenge.targetCount} • +${challenge.bonusCoins} Coins",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
                if (claimed) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Claimed",
                            tint = SuccessGreen,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "CLAIMED",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = SuccessGreen,
                        )
                    }
                } else {
                    Button(
                        onClick = onClaim,
                        enabled = ready,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MorphinGold,
                            contentColor = ObsidianVoid,
                            disabledContainerColor = CommandDeck,
                            disabledContentColor = TextSecondary,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("claim_specop_challenge_${challenge.id}"),
                    ) {
                        Text(if (ready) "CLAIM" else "IN PROGRESS", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecialOpsShopCard(
    listing: SpecialOpsShopListing,
    crystalBalance: Long,
    purchasedCount: Int,
    alreadyOwned: Boolean,
    onRequestPurchase: () -> Unit,
) {
    val limitReached = listing.weeklyLimit > 0 && purchasedCount >= listing.weeklyLimit
    val canAfford = crystalBalance >= listing.crystalCost
    val canPurchase = !limitReached && canAfford

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.4.dp, listing.accentColor.copy(alpha = if (limitReached) 0.35f else 0.8f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("specop_shop_item_${listing.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = listing.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = listing.accentColor,
                    )
                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, if (limitReached) BorderSteel else CyberCyan),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = when {
                            listing.isOneTimeLifetimeUnlock && limitReached -> "CLAIMED"
                            listing.isOneTimeLifetimeUnlock && alreadyOwned -> "OWNED • SHARDS"
                            listing.weeklyLimit > 0 -> "$purchasedCount/${listing.weeklyLimit} USED"
                            else -> "UNLIMITED"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (limitReached) TextSecondary else CyberCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = listing.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    CanonicalResourceIcon(
                        kind = CanonicalResourceKind.SPEC_OPS_CRYSTALS,
                        size = 16.dp,
                        contentDescription = "Spec Ops Crystals",
                    )
                    Text(
                        text = "${listing.crystalCost} Spec Ops Crystals",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (canAfford) CyberCyan else RangerCrimson,
                    )
                }

                if (limitReached) {
                    OutlinedButton(
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("LIMIT REACHED", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onRequestPurchase,
                        enabled = canPurchase,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = listing.accentColor,
                            contentColor = ObsidianVoid,
                            disabledContainerColor = CommandDeck,
                            disabledContentColor = TextSecondary,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("buy_specop_shop_${listing.id}"),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (canAfford) "PURCHASE" else "NEED CRYSTALS",
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegacyMissionArchiveCard(
    mission: MissionDef,
    onDeploy: () -> Unit,
) {
    val accent: Color = when {
        mission.isEvent -> RangerCrimson
        mission.isZordMission -> MorphinGold
        else -> DragonEmerald
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(mission.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text("REC PWR ${mission.recommendedPower}", style = MaterialTheme.typography.labelSmall, color = MorphinGold)
            }
            Text(mission.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Button(
                onClick = onDeploy,
                colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("launch_mission_${mission.id}"),
            ) {
                Icon(if (mission.isZordMission) Icons.Filled.Shield else Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (mission.isZordMission) "DEPLOY MEGAZORD" else "START MISSION", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun EndlessArenaLaunchCard(
    kind: EndlessArenaKind,
    bestWave: Long,
    squadSummary: String,
    accent: Color,
    rulesBullets: List<String>,
    exclusiveNote: String?,
    onLaunch: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.6.dp, accent.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("endless_arena_card_${kind.key}"),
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (kind == EndlessArenaKind.SOLO) "SOLO ENDLESS ROGUELITE" else "THREE-RANGER ENDLESS ROGUELITE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                    )
                    Text(
                        text = kind.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                    )
                }
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = if (bestWave > 0L) "BEST WAVE $bestWave" else "NEW RUN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Active Squad",
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = squadSummary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                rulesBullets.forEach { bullet ->
                    Text(
                        text = "• $bullet",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            if (exclusiveNote != null) {
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(1.3.dp, MorphinGold.copy(alpha = 0.85f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("endless_solo_black_saba_callout"),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        com.example.ui.hd2d.Hd2dSignatureWeaponSprite(
                            rangerId = "mmpr_white",
                            alternateWeaponId = SpecialOpsWeaponCatalog.BLACK_SABA_ID,
                            size = 44.dp,
                            accentOverride = MorphinGold,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "BLACK SABA • SOLO ARENA EXCLUSIVE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                            )
                            Text(
                                text = exclusiveNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onLaunch,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = ObsidianVoid,
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("launch_endless_arena_${kind.key}"),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (kind == EndlessArenaKind.SOLO) "START SOLO ENDLESS RUN" else "START TRIO ENDLESS RUN",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
private fun SpecialOpsPrefixWeaponInspectionCard(
    weapon: com.example.model.SpecOpsExclusiveWeaponDef,
    data: GameDashboardData,
) {
    val profile = data.profile
    val rangerDef = remember(weapon.rangerId) { GameCatalog.getRanger(weapon.rangerId) }
    val assignedOp = remember(weapon.assignedOperationId) {
        weapon.assignedOperationId?.let { opId ->
            SpecialOpsCatalog.allRotatingOperations.firstOrNull { it.id == opId }
        }
    }
    val isOwned = weapon.id in profile.unlockedMachineWeaponIds
    val ownedRanger = data.rangers.find { it.rangerId == weapon.rangerId && it.unlocked }
    val isEquipped = profile.equippedMachineWeapons[weapon.rangerId] == weapon.id ||
        ownedRanger?.equippedAlternateWeaponId == weapon.id
    val prefixBadge = if (weapon.isSoloArenaExclusive) "BLACK SABA • SOLO ARENA EXCLUSIVE" else "BLACK-OPS PREFIX • ${weapon.tacticalProfile.label.uppercase()}"

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(
            width = if (weapon.isSoloArenaExclusive || isEquipped) 1.6.dp else 1.2.dp,
            color = when {
                isEquipped -> SuccessGreen
                weapon.isSoloArenaExclusive -> MorphinGold
                isOwned -> CyberCyan
                else -> weapon.accentColor.copy(alpha = 0.7f)
            },
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("specops_weapon_card_${weapon.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Hd2dSignatureWeaponSprite(
                    rangerId = weapon.rangerId,
                    size = 54.dp,
                    showArcadeFrame = true,
                    accentOverride = weapon.accentColor,
                    alternateWeaponId = weapon.id,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = prefixBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (weapon.isSoloArenaExclusive) MorphinGold else weapon.accentColor,
                    )
                    Text(
                        text = weapon.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Ranger: ${rangerDef?.name ?: weapon.rangerId} • Base: ${weapon.originalWeaponName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }

                Surface(
                    color = when {
                        isEquipped -> SuccessGreen.copy(alpha = 0.22f)
                        isOwned -> MorphinGold.copy(alpha = 0.2f)
                        else -> CommandDeck
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            isEquipped -> SuccessGreen
                            isOwned -> MorphinGold
                            else -> BorderSteel
                        },
                    ),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = when {
                            isEquipped -> "EQUIPPED"
                            isOwned -> "OWNED"
                            else -> "DROP ONLY"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = when {
                            isEquipped -> SuccessGreen
                            isOwned -> MorphinGold
                            else -> TextSecondary
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            // Stat Strip
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "STATS: ATK +${weapon.attackBonus} • HP +${weapon.hpBonus} • DEF +${weapon.defenseBonus} • SPD +6 • CRIT +${weapon.critBonusPercent}% • START EP +${weapon.startEpBonus}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyberCyan,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }

            // Visual & Tactical Description
            Text(
                text = weapon.visualSummary,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
            )

            // Replacement Weapon Skill & Ultimate
            Surface(
                color = ObsidianVoid,
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "WEAPON SKILL: ${weapon.weaponAbility.name} (${weapon.weaponAbility.hitCount}x • ${(weapon.weaponAbility.multiplier * 100).toInt()}% ATK)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = weapon.accentColor,
                    )
                    Text(
                        text = weapon.weaponAbility.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "ULTIMATE: ${weapon.ultimate.name} (${weapon.ultimate.hitCount}x • ${(weapon.ultimate.multiplier * 100).toInt()}% ATK)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                    )
                    Text(
                        text = weapon.ultimate.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            // Acquisition Source Callout (No purchasing)
            Surface(
                color = ObsidianVoid,
                border = BorderStroke(
                    1.dp,
                    if (weapon.isSoloArenaExclusive) MorphinGold else DragonEmerald.copy(alpha = 0.7f),
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = if (weapon.isSoloArenaExclusive) {
                            "ACQUISITION: Endless Solo Spec Ops Arena Qualifying Milestone Drop Exclusive (Not Purchasable)"
                        } else {
                            "ACQUISITION: Master Difficulty (${assignedOp?.title ?: "Assigned Special Ops Mission"} • ${weapon.masterDropChancePct}% Drop) & Endless Arena Milestones"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (weapon.isSoloArenaExclusive) MorphinGold else DragonEmerald,
                    )
                    if (weapon.isSoloArenaExclusive) {
                        Text(
                            text = "MEGAZORD SYNERGY: Equipping Black Saba on White Tiger MMPR Ranger automatically transforms White Tiger Megazord into Black Tiger Megazord.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                        )
                    }
                }
            }
        }
    }
}


