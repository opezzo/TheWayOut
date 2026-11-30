package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonEmerald
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadeNeonMagenta
import com.example.ui.theme.ArcadeNeonOrange
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet

enum class RewardCardVisualKind {
    RANGER,
    ZORD,
    WEAPON,
    POWER_COINS,
    MORPHIN_CRYSTALS,
    GRID_CREDS,
    SPEC_OPS_CRYSTALS,
    EXPEDITION_GEMS,
    SUPPLY_KEYS,
    UPGRADE_CORES,
    ZORD_ALLOYS,
    COLOR_CRYSTAL,
    ZORD_MATERIAL,
    PASS_XP,
    COSMETIC,
    INFO,
    ERROR,
}

data class RewardToastItem(
    val kind: RewardCardVisualKind,
    val label: String,
    val quantityText: String = "",
    val entityId: String = "",
    val accentColor: Color = ArcadeNeonGold,
    val gemColor: GemColor? = null,
    val materialCode: String = "",
)

data class RewardNotificationEvent(
    val id: Long,
    val title: String,
    val subtitle: String = "",
    val items: List<RewardToastItem> = emptyList(),
    val isError: Boolean = false,
    val durationMs: Long = 2400L,
)

/**
 * Converts both structured reward grants and legacy status-banner strings across
 * Cred Shop, Battle Pass, Missions, Challenges, Expeditions, Special Ops, Codex,
 * Loot Pods, and Credits Resource Exchange into crisp visual [RewardNotificationEvent]s.
 */
object RewardNotificationParser {

    private val numberAmountRegex = Regex("""\+?(\d[\d,]*)\s*(x\s*)?""", RegexOption.IGNORE_CASE)

    private val lockedWordRegex = Regex("""\blocked\b""")
    private val zordMaterialRegex = Regex("""\+?(\d[\d,]*)\s*(?:(?:zord\s*)?mat(?:erial)?\s*([XYZxyz])|(?:zord\s+)?([XYZ]))\b""")

    fun isLikelyError(message: String): Boolean {
        val lower = message.lowercase()
        return lower.startsWith("need ") ||
            lower.startsWith("insufficient") ||
            lower.startsWith("unlock ") ||
            lower.contains("failed") ||
            lower.contains("could not") ||
            lower.contains("cannot ") ||
            lower.contains("no claimable") ||
            lower.contains("no rewards ready") ||
            lower.contains("already unlocked") ||
            lower.contains("not yet unlocked") ||
            lower.contains("not yet completed") ||
            lower.contains("not yet met") ||
            lower.contains("not enough") ||
            lower.contains("invalid ") ||
            lockedWordRegex.containsMatchIn(lower) ||
            lower.contains("required")
    }

    fun fromBannerMessage(
        message: String,
        id: Long = System.nanoTime(),
    ): RewardNotificationEvent {
        val clean = message.trim()
        if (isLikelyError(clean)) {
            return RewardNotificationEvent(
                id = id,
                title = "COMMAND NOTICE",
                subtitle = clean,
                items = listOf(
                    RewardToastItem(
                        kind = RewardCardVisualKind.ERROR,
                        label = "ACTION BLOCKED",
                        quantityText = "!",
                        accentColor = DangerRed,
                    ),
                ),
                isError = true,
                durationMs = 2400L,
            )
        }

        // Check if this came from a Cred Shop offering acquisition so we display every reward item inside it!
        val credPrefix = "Cred Offering Acquired:"
        if (clean.startsWith(credPrefix, ignoreCase = true)) {
            val offeringTitle = clean.substringAfter(":").trim().trimEnd('!')
            val matchedOffering = BattlePassCatalog.credOfferings.find {
                it.title.equals(offeringTitle, ignoreCase = true)
            }
            if (matchedOffering != null) {
                return fromCredOffering(matchedOffering, id)
            }
        }

        val items = mutableListOf<RewardToastItem>()
        val lower = clean.lowercase()

        // 1. Check for Signature Weapon forged/upgraded (longest name first to avoid prefix collisions)
        val matchedWeapon = SignatureWeaponCatalog.allWeapons
            .sortedByDescending { it.name.length }
            .firstOrNull { w -> lower.contains(w.name.lowercase()) }
        if (matchedWeapon != null) {
            val lvMatch = Regex("""(?:lv\.?|rank\s*)(\d+)""", RegexOption.IGNORE_CASE).find(clean)
            items += RewardToastItem(
                kind = RewardCardVisualKind.WEAPON,
                label = matchedWeapon.name,
                quantityText = lvMatch?.let { "LV.${it.groupValues[1]}" } ?: "FORGED",
                entityId = matchedWeapon.rangerId,
                accentColor = matchedWeapon.accentColor,
            )
        }

        // 2. Check for Ranger reference (unlock, shards, level, milestone, prestige, suit)
        val matchedRanger = GameCatalog.rangers
            .sortedByDescending { it.name.length }
            .firstOrNull { r -> lower.contains(r.name.lowercase()) }
        if (matchedRanger != null && matchedWeapon == null) {
            val shardMatch = Regex("""\+(\d+)\s*shards?""", RegexOption.IGNORE_CASE).find(clean)
            val lvMatch = Regex("""lv\.?\s*(\d+)""", RegexOption.IGNORE_CASE).find(clean)
            items += RewardToastItem(
                kind = RewardCardVisualKind.RANGER,
                label = matchedRanger.name,
                quantityText = when {
                    shardMatch != null -> "+${shardMatch.groupValues[1]}"
                    lvMatch != null -> "LV.${lvMatch.groupValues[1]}"
                    lower.contains("morphed & unlocked") -> "UNLOCKED"
                    else -> "READY"
                },
                entityId = matchedRanger.id,
                accentColor = matchedRanger.color,
            )
        }

        // 3. Check for Zord reference
        val matchedZord = GameCatalog.zords
            .sortedByDescending { it.name.length }
            .firstOrNull { z -> lower.contains(z.name.lowercase()) }
        if (matchedZord != null) {
            val shardMatch = Regex("""\+(\d+)\s*shards?""", RegexOption.IGNORE_CASE).find(clean)
            items += RewardToastItem(
                kind = RewardCardVisualKind.ZORD,
                label = matchedZord.name,
                quantityText = shardMatch?.let { "+${it.groupValues[1]}" } ?: "ZORD",
                entityId = matchedZord.id,
                accentColor = matchedZord.color,
            )
        }

        // 4. Parse currency & resource quantities cleanly
        fun extractAmt(pattern: String): String? {
            val m = Regex(pattern, RegexOption.IGNORE_CASE).find(clean) ?: return null
            return "+${m.groupValues[1]}"
        }

        extractAmt("""\+?(\d[\d,]*)\s*(?:power\s*)?coins?""")?.let { qty ->
            items += RewardToastItem(RewardCardVisualKind.POWER_COINS, "Power Coins", qty, accentColor = MorphinGold)
        }
        extractAmt("""\+?(\d[\d,]*)\s*spec\s*ops\s*crystals?""")?.let { qty ->
            items += RewardToastItem(RewardCardVisualKind.SPEC_OPS_CRYSTALS, "Spec Ops", qty, accentColor = ArcadeNeonOrange)
        }
        extractAmt("""\+?(\d[\d,]*)\s*(?:morphin\s*)?crystals?""")?.let { qty ->
            if (!lower.contains("spec ops crystal") || lower.contains("morphin crystal")) {
                items += RewardToastItem(RewardCardVisualKind.MORPHIN_CRYSTALS, "Morphin", qty, accentColor = CyberCyan)
            }
        }
        extractAmt("""\+?(\d[\d,]*)\s*(?:grid\s*)?creds?""")?.let { qty ->
            items += RewardToastItem(RewardCardVisualKind.GRID_CREDS, "Grid Creds", qty, accentColor = ArcadeNeonGold)
        }
        extractAmt("""\+?(\d[\d,]*)\s*(?:exp(?:edition)?\s*)gems?""")?.let { qty ->
            items += RewardToastItem(RewardCardVisualKind.EXPEDITION_GEMS, "Exp Gems", qty, accentColor = ArcadeNeonCyan)
        }
        extractAmt("""\+?(\d[\d,]*)\s*(?:supply\s*)?keys?""")?.let { qty ->
            items += RewardToastItem(RewardCardVisualKind.SUPPLY_KEYS, "Supply Keys", qty, accentColor = ArcadeNeonMagenta)
        }
        extractAmt("""\+?(\d[\d,]*)\s*(?:upgrade\s*)?cores?""")?.let { qty ->
            items += RewardToastItem(RewardCardVisualKind.UPGRADE_CORES, "Cores", qty, accentColor = DragonEmerald)
        }
        extractAmt("""\+?(\d[\d,]*)\s*(?:zord\s*(?:x-a\s*)?)?alloys?""")?.let { qty ->
            items += RewardToastItem(RewardCardVisualKind.ZORD_ALLOYS, "Zord Alloys", qty, accentColor = MorphinGold)
        }
        extractAmt("""\+?(\d[\d,]*)\s*(?:season\s*standing|pass\s*xp|standing)""")?.let { qty ->
            items += RewardToastItem(RewardCardVisualKind.PASS_XP, "Standing", qty, accentColor = ArcadeNeonEmerald)
        }

        // Zord X / Y / Z Materials
        zordMaterialRegex
            .findAll(clean)
            .forEach { m ->
                val amt = m.groupValues[1]
                val code = (m.groupValues[2].ifEmpty { m.groupValues[3] }).uppercase()
                val matAccent = when (code) {
                    "X" -> CyberCyan
                    "Y" -> DragonEmerald
                    else -> ShadowViolet
                }
                items += RewardToastItem(
                    kind = RewardCardVisualKind.ZORD_MATERIAL,
                    label = "Mat $code",
                    quantityText = "+$amt",
                    accentColor = matAccent,
                    materialCode = code,
                )
            }

        // Color Crystals
        GemColor.entries.forEach { gem ->
            val colorMatch = Regex(
                """\+?(\d[\d,]*)\s*(?:${gem.label}|${gem.key})\s*(?:small|medium|large|super\s*charged)?\s*(?:crystal|gem)s?""",
                RegexOption.IGNORE_CASE,
            ).find(clean)
            if (colorMatch != null) {
                items += RewardToastItem(
                    kind = RewardCardVisualKind.COLOR_CRYSTAL,
                    label = "${gem.label} Crystal",
                    quantityText = "+${colorMatch.groupValues[1]}",
                    accentColor = gem.accent,
                    gemColor = gem,
                )
            }
        }

        val isMilestoneUnlock = lower.contains("milestone") || lower.contains("unique ability unlocked")
        val isRangerLevelUp = matchedRanger != null && lower.contains("trained to lv.")
        val isRangerUnlock = matchedRanger != null && lower.contains("morphed & unlocked")

        val isRewardContext = items.isNotEmpty() ||
            lower.contains("claimed") ||
            lower.contains("acquired") ||
            lower.contains("unlocked") ||
            lower.contains("earned") ||
            lower.contains("exchanged") ||
            lower.contains("reward") ||
            lower.contains("complete")

        val title = when {
            isMilestoneUnlock -> "MILESTONE UNLOCKED"
            isRangerLevelUp -> "RANGER LEVEL UP"
            isRangerUnlock -> "RANGER UNLOCKED"
            items.isNotEmpty() -> "REWARD COLLECTED"
            isRewardContext -> "GRID REWARD"
            else -> "COMMAND UPDATE"
        }

        return RewardNotificationEvent(
            id = id,
            title = title,
            subtitle = clean,
            items = items.distinctBy { "${it.kind}_${it.label}_${it.entityId}_${it.materialCode}" }.take(6),
            isError = false,
            durationMs = if (isMilestoneUnlock || items.size >= 3) 2700L else 2250L,
        )
    }

    fun fromCredOffering(
        offering: CredOfferingDef,
        id: Long = System.nanoTime(),
    ): RewardNotificationEvent {
        val items = mutableListOf<RewardToastItem>()
        if (!offering.shardTargetId.isNullOrBlank() && offering.shardAmount > 0) {
            if (offering.isZordShard) {
                val zord = GameCatalog.getZord(offering.shardTargetId)
                items += RewardToastItem(
                    kind = RewardCardVisualKind.ZORD,
                    label = zord?.name ?: offering.title,
                    quantityText = "+${offering.shardAmount}",
                    entityId = offering.shardTargetId,
                    accentColor = zord?.color ?: CyberCyan,
                )
            } else {
                val ranger = GameCatalog.getRanger(offering.shardTargetId)
                items += RewardToastItem(
                    kind = RewardCardVisualKind.RANGER,
                    label = ranger?.name ?: offering.title,
                    quantityText = "+${offering.shardAmount}",
                    entityId = offering.shardTargetId,
                    accentColor = ranger?.color ?: MorphinGold,
                )
            }
        }
        if (!offering.suitFormId.isNullOrBlank()) {
            val suit = BattlePassCatalog.getSuitForm(offering.suitFormId)
            items += RewardToastItem(
                kind = RewardCardVisualKind.RANGER,
                label = suit?.name ?: offering.title,
                quantityText = "SUIT",
                entityId = suit?.rangerId.orEmpty(),
                accentColor = ArcadeNeonGold,
            )
        }
        if (!offering.cosmeticId.isNullOrBlank()) {
            items += RewardToastItem(
                kind = RewardCardVisualKind.COSMETIC,
                label = offering.title,
                quantityText = "UNLOCKED",
                accentColor = ArcadeNeonCyan,
            )
        }
        if (offering.powerCoins > 0) {
            items += RewardToastItem(RewardCardVisualKind.POWER_COINS, "Power Coins", "+${offering.powerCoins}", accentColor = MorphinGold)
        }
        if (offering.morphinCrystals > 0) {
            items += RewardToastItem(RewardCardVisualKind.MORPHIN_CRYSTALS, "Morphin", "+${offering.morphinCrystals}", accentColor = CyberCyan)
        }
        if (offering.supplyKeys > 0) {
            items += RewardToastItem(RewardCardVisualKind.SUPPLY_KEYS, "Supply Keys", "+${offering.supplyKeys}", accentColor = ArcadeNeonMagenta)
        }
        if (offering.upgradeCores > 0) {
            items += RewardToastItem(RewardCardVisualKind.UPGRADE_CORES, "Cores", "+${offering.upgradeCores}", accentColor = DragonEmerald)
        }
        if (offering.zordAlloys > 0) {
            items += RewardToastItem(RewardCardVisualKind.ZORD_ALLOYS, "Zord Alloys", "+${offering.zordAlloys}", accentColor = MorphinGold)
        }
        if (offering.materialX > 0) {
            items += RewardToastItem(RewardCardVisualKind.ZORD_MATERIAL, "Mat X", "+${offering.materialX}", accentColor = CyberCyan, materialCode = "X")
        }
        if (offering.materialY > 0) {
            items += RewardToastItem(RewardCardVisualKind.ZORD_MATERIAL, "Mat Y", "+${offering.materialY}", accentColor = DragonEmerald, materialCode = "Y")
        }
        if (offering.materialZ > 0) {
            items += RewardToastItem(RewardCardVisualKind.ZORD_MATERIAL, "Mat Z", "+${offering.materialZ}", accentColor = ShadowViolet, materialCode = "Z")
        }

        return RewardNotificationEvent(
            id = id,
            title = "CRED SHOP ACQUIRED",
            subtitle = offering.title,
            items = items.take(6),
            isError = false,
            durationMs = 2400L,
        )
    }
}
