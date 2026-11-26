package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.BattlePassCatalog
import com.example.model.CredOfferingDef
import com.example.model.FreePassRankDef
import com.example.model.GameCatalog
import com.example.model.PassActProgress
import com.example.model.PassRewardCategory
import com.example.model.PlayerProfile
import com.example.model.PrestigeCredStatus
import com.example.ui.components.CanonicalResourceCatalog
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.components.ZordPixelPortraitThumbnail
import com.example.ui.hd2d.Hd2dRangerSpritePreview
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
internal fun categoryAccent(category: PassRewardCategory): Color = when (category) {
    PassRewardCategory.SUIT_FORM -> MorphinGold
    PassRewardCategory.RANGER_SHARDS -> DragonEmerald
    PassRewardCategory.ZORD_SHARDS -> RangerCrimson
    PassRewardCategory.GRID_CREDS -> RangerYellow
    PassRewardCategory.CURRENCY -> MorphinGold
    PassRewardCategory.SUPPLY_KEYS -> RangerCrimson
    PassRewardCategory.ZORD_MATERIALS -> com.example.ui.theme.CyberCyan
    PassRewardCategory.CRYSTALS -> DragonEmerald
    PassRewardCategory.COSMETICS -> MorphinGold
}

internal fun categoryIcon(category: PassRewardCategory): ImageVector = when (category) {
    PassRewardCategory.SUIT_FORM -> Icons.Filled.AutoAwesome
    PassRewardCategory.RANGER_SHARDS -> Icons.Filled.Shield
    PassRewardCategory.ZORD_SHARDS -> Icons.Filled.Bolt
    PassRewardCategory.GRID_CREDS -> Icons.Filled.Stars
    PassRewardCategory.CURRENCY -> Icons.Filled.Bolt
    PassRewardCategory.SUPPLY_KEYS -> Icons.Filled.Inventory2
    PassRewardCategory.ZORD_MATERIALS -> Icons.Filled.Shield
    PassRewardCategory.CRYSTALS -> Icons.Filled.AutoAwesome
    PassRewardCategory.COSMETICS -> Icons.Filled.Stars
}

internal fun categoryToCanonicalKind(category: PassRewardCategory): CanonicalResourceKind = when (category) {
    PassRewardCategory.SUIT_FORM -> CanonicalResourceKind.COSMETIC
    PassRewardCategory.RANGER_SHARDS -> CanonicalResourceKind.RANGER_SHARD
    PassRewardCategory.ZORD_SHARDS -> CanonicalResourceKind.ZORD_SHARD
    PassRewardCategory.GRID_CREDS -> CanonicalResourceKind.GRID_CREDS
    PassRewardCategory.CURRENCY -> CanonicalResourceKind.POWER_COINS
    PassRewardCategory.SUPPLY_KEYS -> CanonicalResourceKind.SUPPLY_KEYS
    PassRewardCategory.ZORD_MATERIALS -> CanonicalResourceKind.ZORD_ALLOY_XA
    PassRewardCategory.CRYSTALS -> CanonicalResourceKind.COLOR_CRYSTAL
    PassRewardCategory.COSMETICS -> CanonicalResourceKind.COSMETIC
}

@Composable
internal fun PassRewardThumbnail(
    category: PassRewardCategory,
    accent: Color,
    size: Dp = 46.dp,
    unlockRangerId: String? = null,
    shardTargetId: String? = null,
    isZordShard: Boolean = false,
    suitFormId: String? = null,
    rankDef: FreePassRankDef? = null,
    offering: CredOfferingDef? = null,
) {
    val suitDef = suitFormId?.let { BattlePassCatalog.getSuitForm(it) }
    val targetRangerId = unlockRangerId ?: shardTargetId?.takeIf { !isZordShard }
    val rangerDef = targetRangerId?.let { GameCatalog.getRanger(it) }
    val zordDef = shardTargetId?.takeIf { isZordShard }?.let { GameCatalog.getZord(it) }
    val resolvedVisual: Pair<CanonicalResourceKind, com.example.model.GemColor?>? = when {
        rankDef != null -> CanonicalResourceCatalog.resolvePassRankVisual(rankDef)
        offering != null -> categoryToCanonicalKind(offering.category) to null
        else -> null
    }

    when {
        suitDef != null -> {
            Surface(
                color = ObsidianVoid,
                border = BorderStroke(1.dp, suitDef.trimAccent.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(size),
            ) {
                Hd2dRangerSpritePreview(
                    rangerId = suitDef.rangerId,
                    rangerName = suitDef.name,
                    suitFormId = suitDef.id,
                    interactiveTapFlourish = false,
                    showPedestal = false,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        rangerDef != null -> {
            RangerPortraitThumbnail(
                rangerId = rangerDef.id,
                rangerName = rangerDef.name,
                accentColor = rangerDef.color,
                size = size,
                fallbackDef = rangerDef,
            )
        }
        zordDef != null -> {
            ZordPixelPortraitThumbnail(
                zordId = zordDef.id,
                zordName = zordDef.name,
                primaryColor = zordDef.color,
                accentColor = zordDef.accentColor,
                size = size,
            )
        }
        else -> {
            val kind = resolvedVisual?.first ?: categoryToCanonicalKind(category)
            val gemColor = resolvedVisual?.second
            val resolvedAccent = gemColor?.accent ?: resolvedVisual?.first?.accentColor ?: accent
            Surface(
                color = ObsidianVoid,
                border = BorderStroke(1.dp, resolvedAccent.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(size),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CanonicalResourceIcon(
                        kind = kind,
                        gemColor = gemColor,
                        size = size * 0.62f,
                    )
                }
            }
        }
    }
}

@Composable
fun FreePassRankCard(
    rankDef: FreePassRankDef,
    profile: PlayerProfile,
    onClaimRank: () -> Unit,
    onEquipSuit: (String, String) -> Unit,
) {
    val reached = profile.passXp >= rankDef.requiredXp
    val claimed = "F_${rankDef.rank}" in profile.claimedPassTiers
    val accent = categoryAccent(rankDef.category)
    val suitDef = BattlePassCatalog.getSuitForm(rankDef.suitFormId)
    val suitUnlocked = suitDef != null && suitDef.id in profile.unlockedSuitIds
    val suitEquipped = suitDef != null && profile.equippedSuits[suitDef.rangerId] == suitDef.id

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(
            width = if (rankDef.category == PassRewardCategory.SUIT_FORM || (reached && !claimed)) 1.5.dp else 1.dp,
            color = when {
                claimed -> SuccessGreen.copy(alpha = 0.55f)
                reached -> accent
                rankDef.category == PassRewardCategory.SUIT_FORM -> MorphinGold.copy(alpha = 0.5f)
                else -> BorderSteel
            },
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("free_pass_rank_card_${rankDef.rank}"),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = if (reached) accent else CommandDeck,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "RANK ${rankDef.rank}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (reached) ObsidianVoid else accent,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        color = accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = rankDef.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }

                Text(
                    text = "${rankDef.requiredXp} XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (reached) SuccessGreen else TextSecondary,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PassRewardThumbnail(
                    category = rankDef.category,
                    accent = accent,
                    size = 44.dp,
                    unlockRangerId = rankDef.unlockRangerId,
                    shardTargetId = rankDef.shardTargetId,
                    isZordShard = rankDef.isZordShard,
                    suitFormId = rankDef.suitFormId,
                    rankDef = rankDef,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = rankDef.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                    Text(
                        text = rankDef.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    if (suitDef != null) {
                        Text(
                            text = "FORM BONUS: ${suitDef.statSummary()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // Action row (Reward Claim + Instant Equip for Alternate Suit Forms)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    claimed -> {
                        Surface(
                            color = SuccessGreen.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Claimed",
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "REWARD CLAIMED",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen,
                                )
                            }
                        }

                        if (suitDef != null && suitUnlocked) {
                            OutlinedButton(
                                onClick = { onEquipSuit(suitDef.rangerId, suitDef.id) },
                                enabled = !suitEquipped,
                                border = BorderStroke(1.dp, if (suitEquipped) SuccessGreen else MorphinGold),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("pass_equip_suit_${suitDef.id}"),
                            ) {
                                Text(
                                    text = if (suitEquipped) "EQUIPPED" else "EQUIP SUIT",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (suitEquipped) SuccessGreen else MorphinGold,
                                )
                            }
                        }
                    }

                    reached -> {
                        Button(
                            onClick = onClaimRank,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = if (accent == RangerCrimson) Color.White else ObsidianVoid,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("claim_free_tier_${rankDef.rank}"),
                        ) {
                            Text(
                                text = "CLAIM REWARD",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }

                    else -> {
                        val remaining = (rankDef.requiredXp - profile.passXp).coerceAtLeast(0L)
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, BorderSteel),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "NEED $remaining MORE STANDING",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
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
fun PrestigeCredBannerCard(
    status: PrestigeCredStatus,
    onClaimPrestige: () -> Unit,
) {
    val canClaim = status.nextClaimableRank != null
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelElevated),
        border = BorderStroke(1.5.dp, if (canClaim) MorphinGold else BorderSteel),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prestige_cred_card"),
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
                    text = "PRESTIGE CRED RANKS (RANK 201+)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                )
                Text(
                    text = "+${status.credRewardPerRank} CREDS / RANK",
                    style = MaterialTheme.typography.labelSmall,
                    color = DragonEmerald,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = "Every 100 Standing earned past Rank ${BattlePassCatalog.MAX_BASE_RANK} grants +${status.credRewardPerRank} Grid Creds for the Cred Exchange.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            if (canClaim) {
                Button(
                    onClick = onClaimPrestige,
                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("claim_prestige_rank_button"),
                ) {
                    Text(
                        text = "CLAIM PRESTIGE RANK ${status.nextClaimableRank} (+${status.credRewardPerRank} CREDS)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            } else {
                Text(
                    text = if (status.unlockedPrestigeRanks > 0) {
                        "Prestige Ranks Earned: ${status.unlockedPrestigeRanks} • All Prestige Creds claimed!"
                    } else {
                        "Reach ${BattlePassCatalog.MAX_BASE_XP + BattlePassCatalog.XP_PER_RANK} Standing to unlock your first Prestige Cred Rank."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }
        }
    }
}

@Composable
fun PassActCard(
    progress: PassActProgress,
    onClaimAct: () -> Unit,
) {
    val act = progress.act
    val accent = act.cadence.accent
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(
            width = if (progress.isCompleted && !progress.isClaimed) 1.5.dp else 1.dp,
            color = when {
                progress.isClaimed -> SuccessGreen.copy(alpha = 0.55f)
                progress.isCompleted -> accent
                else -> BorderSteel
            },
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pass_act_card_${act.id}"),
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
                Surface(
                    color = accent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = act.cadence.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = "+${act.rewardXp} STANDING",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                )
            }

            Text(
                text = act.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
            )
            Text(
                text = act.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("OBJECTIVE PROGRESS", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(
                        text = "${progress.currentCount} / ${progress.targetCount}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (progress.isCompleted) SuccessGreen else MorphinGold,
                    )
                }
                LinearProgressIndicator(
                    progress = { progress.progressFraction },
                    color = if (progress.isCompleted) SuccessGreen else accent,
                    trackColor = ObsidianVoid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                )
            }

            when {
                progress.isClaimed -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Act completed",
                            tint = SuccessGreen,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "ACT COMPLETED & STANDING CLAIMED",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                progress.isCompleted -> {
                    Button(
                        onClick = onClaimAct,
                        colors = ButtonDefaults.buttonColors(containerColor = DragonEmerald, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("claim_act_${act.id}"),
                    ) {
                        Text(
                            text = "CLAIM +${act.rewardXp} STANDING",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                else -> {
                    Text(
                        text = "Complete this Act in gameplay to claim Standing.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
fun CredOfferingCard(
    offering: CredOfferingDef,
    profile: PlayerProfile,
    onPurchase: () -> Unit,
    onEquipSuit: (String, String) -> Unit,
) {
    val accent = categoryAccent(offering.category)
    val suitDef = BattlePassCatalog.getSuitForm(offering.suitFormId)
    val suitOwned = suitDef != null && suitDef.id in profile.unlockedSuitIds
    val suitEquipped = suitDef != null && profile.equippedSuits[suitDef.rangerId] == suitDef.id
    val canAfford = profile.gridCreds >= offering.credCost

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.dp, if (suitOwned) SuccessGreen.copy(alpha = 0.6f) else accent.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cred_offering_${offering.id}"),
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
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = offering.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, RangerYellow.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        CanonicalResourceIcon(kind = CanonicalResourceKind.GRID_CREDS, size = 13.dp)
                        Text(
                            text = "${offering.credCost} GRID CREDS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = RangerYellow,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PassRewardThumbnail(
                    category = offering.category,
                    accent = accent,
                    size = 42.dp,
                    shardTargetId = offering.shardTargetId,
                    isZordShard = offering.isZordShard,
                    suitFormId = offering.suitFormId,
                    offering = offering,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = offering.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = offering.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            if (suitOwned && suitDef != null) {
                OutlinedButton(
                    onClick = { onEquipSuit(suitDef.rangerId, suitDef.id) },
                    enabled = !suitEquipped,
                    border = BorderStroke(1.dp, if (suitEquipped) SuccessGreen else MorphinGold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("cred_equip_suit_${suitDef.id}"),
                ) {
                    Text(
                        text = if (suitEquipped) "SUIT FORM EQUIPPED" else "EQUIP SUIT FORM",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (suitEquipped) SuccessGreen else MorphinGold,
                    )
                }
            } else {
                Button(
                    onClick = onPurchase,
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MorphinGold,
                        contentColor = ObsidianVoid,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("buy_cred_offering_${offering.id}"),
                ) {
                    Text(
                        text = if (canAfford) "EXCHANGE ${offering.credCost} CREDS" else "NEED ${offering.credCost - profile.gridCreds} MORE CREDS",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}
