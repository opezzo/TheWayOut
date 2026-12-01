package com.example.ui.screens

import com.example.model.Clan
import com.example.model.ClanMessage
import com.example.model.GameCatalog
import com.example.model.PlayerProfile
import com.example.model.PvpProfile

data class ClanMemberDisplay(
    val uid: String,
    val callsign: String,
    val isLeader: Boolean,
    val isCurrentUser: Boolean,
    val level: Long?,
    val pvpRating: Long?,
    val activeZordName: String?,
    val zordContribution: Long,
)

data class ClanZordProgress(
    val tier: Int,
    val tierTitle: String,
    val currentPower: Long,
    val tierFloor: Long,
    val nextMilestone: Long,
    val progressToNextTier: Float,
    val activePerkLabel: String,
)

private data class ZordTierMilestone(
    val tier: Int,
    val floor: Long,
    val nextTarget: Long,
    val title: String,
    val perk: String,
)

private val clanZordMilestones = listOf(
    ZordTierMilestone(1, 0L, 2_500L, "Dino Megazord Frame", "+5% Clan Raid Output"),
    ZordTierMilestone(2, 2_500L, 7_500L, "Dragonzord Battle Mode", "+10% Raid & +1 Alloy Drop"),
    ZordTierMilestone(3, 7_500L, 15_000L, "Mega Dragonzord Link", "+18% Clan Zord Finisher"),
    ZordTierMilestone(4, 15_000L, 30_000L, "Titanus Carrier Sync", "+25% Team Morphin Shield"),
    ZordTierMilestone(5, 30_000L, 60_000L, "Mighty Morphin Ultrazord", "MAX TIER • +35% All Raid DMG"),
)

fun computeClanZordProgress(totalPower: Long): ClanZordProgress {
    val safePower = totalPower.coerceAtLeast(0L)
    val milestone = clanZordMilestones.lastOrNull { safePower >= it.floor } ?: clanZordMilestones.first()
    val span = (milestone.nextTarget - milestone.floor).coerceAtLeast(1L)
    val progress = if (milestone.tier == clanZordMilestones.last().tier && safePower >= milestone.nextTarget) {
        1f
    } else {
        ((safePower - milestone.floor).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }
    return ClanZordProgress(
        tier = milestone.tier,
        tierTitle = milestone.title,
        currentPower = safePower,
        tierFloor = milestone.floor,
        nextMilestone = milestone.nextTarget,
        progressToNextTier = progress,
        activePerkLabel = milestone.perk,
    )
}

fun buildClanMemberDisplays(
    clan: Clan,
    messages: List<ClanMessage>,
    currentProfile: PlayerProfile,
    pvpProfiles: List<PvpProfile>,
    currentUserId: String,
): List<ClanMemberDisplay> {
    val pvpByUid = pvpProfiles.associateBy { it.userId }
    val contributionsByUid = mutableMapOf<String, Long>()
    val callsignFromMessages = mutableMapOf<String, String>()

    messages.forEach { msg ->
        if (msg.senderCallsign.isNotBlank()) {
            callsignFromMessages[msg.senderId] = msg.senderCallsign
        }
        if (msg.damageDealt > 0L) {
            contributionsByUid[msg.senderId] = (contributionsByUid[msg.senderId] ?: 0L) + msg.damageDealt
        }
    }

    val allUids = clan.memberUids.ifEmpty { listOf(currentUserId) }.distinct()
    return allUids.map { uid ->
        val isCurrent = uid == currentUserId
        val pvp = pvpByUid[uid]
        val callsign = when {
            isCurrent -> currentProfile.callsign.ifBlank { "Ranger Commander" }
            pvp != null && pvp.callsign.isNotBlank() -> pvp.callsign
            callsignFromMessages[uid] != null -> callsignFromMessages[uid]!!
            else -> "Ranger ${uid.take(6).uppercase()}"
        }
        val activeZordId = when {
            isCurrent -> currentProfile.activeZordId
            pvp != null -> pvp.activeZordId
            else -> null
        }
        ClanMemberDisplay(
            uid = uid,
            callsign = callsign,
            isLeader = uid == clan.leaderId,
            isCurrentUser = isCurrent,
            level = if (isCurrent) currentProfile.level else pvp?.level,
            pvpRating = if (isCurrent) currentProfile.pvpRating else pvp?.pvpRating,
            activeZordName = activeZordId?.let { GameCatalog.getZord(it)?.name },
            zordContribution = contributionsByUid[uid] ?: 0L,
        )
    }.sortedWith(
        compareByDescending<ClanMemberDisplay> { it.zordContribution }
            .thenByDescending { it.isLeader }
            .thenByDescending { it.isCurrentUser }
            .thenBy { it.callsign.lowercase() },
    )
}
