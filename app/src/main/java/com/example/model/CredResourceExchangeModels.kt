package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonMagenta
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet

enum class CredExchangeCategory(val label: String) {
    RANGER_MATERIALS("RANGER MATS"),
    ZORD_MATERIALS("ZORD MATS"),
    COLOR_CRYSTALS("CRYSTALS"),
    SUPPLIES("SUPPLIES"),
}

data class CredExchangeOfferDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: CredExchangeCategory,
    val credPricePerUnit: Long,
    val rewardUnitAmount: Long,
    val maxQuantityPerPurchase: Int = 10,
    val visualKind: RewardCardVisualKind,
    val accentColor: Color,
    val gemColor: GemColor? = null,
    val gemTier: GemTier? = null,
    val zordMaterialId: ZordMaterialId? = null,
)

data class CredExchangeReceipt(
    val offer: CredExchangeOfferDef,
    val quantity: Int,
    val totalCredsSpent: Long,
    val totalResourceGranted: Long,
    val updatedProfile: PlayerProfile,
) {
    fun toNotificationEvent(id: Long = System.nanoTime()): RewardNotificationEvent {
        val label = when {
            offer.gemColor != null && offer.gemTier != null ->
                "${offer.gemColor.label} ${offer.gemTier.shortLabel}"
            offer.zordMaterialId != null -> "Mat ${offer.zordMaterialId.key.uppercase()}"
            else -> offer.title
        }
        return RewardNotificationEvent(
            id = id,
            title = "EXCHANGE COMPLETE",
            subtitle = "Spent $totalCredsSpent Creds • Received +$totalResourceGranted ${offer.title}",
            items = listOf(
                RewardToastItem(
                    kind = offer.visualKind,
                    label = label,
                    quantityText = "+$totalResourceGranted",
                    accentColor = offer.accentColor,
                    gemColor = offer.gemColor,
                    materialCode = offer.zordMaterialId?.key?.uppercase().orEmpty(),
                ),
            ),
            isError = false,
            durationMs = 2300L,
        )
    }
}

/**
 * Credits Resource Exchange catalog embedded inside the Ranger Tab beneath Pods.
 *
 * Uses strictly the existing Grid Creds currency ([PlayerProfile.gridCreds]) to purchase
 * existing Ranger & Zord progression materials — never modifies Pods, never introduces a new
 * currency, and never adds material-to-material conversions.
 */
object CredResourceExchangeCatalog {

    val coreOffers: List<CredExchangeOfferDef> = listOf(
        // Ranger Materials
        CredExchangeOfferDef(
            id = "cred_ex_power_coins",
            title = "Power Coins",
            subtitle = "Ranger training, move ranks & signature weapon forging",
            category = CredExchangeCategory.RANGER_MATERIALS,
            credPricePerUnit = 15L,
            rewardUnitAmount = 1500L,
            maxQuantityPerPurchase = 10,
            visualKind = RewardCardVisualKind.POWER_COINS,
            accentColor = MorphinGold,
        ),
        CredExchangeOfferDef(
            id = "cred_ex_upgrade_cores",
            title = "Upgrade Cores",
            subtitle = "High-grade Ranger level training & prestige catalyst",
            category = CredExchangeCategory.RANGER_MATERIALS,
            credPricePerUnit = 20L,
            rewardUnitAmount = 6L,
            maxQuantityPerPurchase = 10,
            visualKind = RewardCardVisualKind.UPGRADE_CORES,
            accentColor = DragonEmerald,
        ),
        CredExchangeOfferDef(
            id = "cred_ex_morphin_crystals",
            title = "Morphin Crystals",
            subtitle = "Premium Grid energy crystals for Pods & upgrades",
            category = CredExchangeCategory.RANGER_MATERIALS,
            credPricePerUnit = 25L,
            rewardUnitAmount = 60L,
            maxQuantityPerPurchase = 10,
            visualKind = RewardCardVisualKind.MORPHIN_CRYSTALS,
            accentColor = CyberCyan,
        ),
        // Zord Materials
        CredExchangeOfferDef(
            id = "cred_ex_zord_alloys",
            title = "Zord X-A Alloys",
            subtitle = "Reinforced alloys for Zord chassis & Megazord ranks",
            category = CredExchangeCategory.ZORD_MATERIALS,
            credPricePerUnit = 20L,
            rewardUnitAmount = 8L,
            maxQuantityPerPurchase = 10,
            visualKind = RewardCardVisualKind.ZORD_ALLOYS,
            accentColor = MorphinGold,
        ),
        CredExchangeOfferDef(
            id = "cred_ex_zord_mat_x",
            title = "Zord Material X",
            subtitle = "Armor/actuator parts for Zord components & passives",
            category = CredExchangeCategory.ZORD_MATERIALS,
            credPricePerUnit = 18L,
            rewardUnitAmount = 12L,
            maxQuantityPerPurchase = 10,
            visualKind = RewardCardVisualKind.ZORD_MATERIAL,
            accentColor = CyberCyan,
            zordMaterialId = ZordMaterialId.X,
        ),
        CredExchangeOfferDef(
            id = "cred_ex_zord_mat_y",
            title = "Zord Material Y",
            subtitle = "Armor plating parts for Zord components & passives",
            category = CredExchangeCategory.ZORD_MATERIALS,
            credPricePerUnit = 18L,
            rewardUnitAmount = 12L,
            maxQuantityPerPurchase = 10,
            visualKind = RewardCardVisualKind.ZORD_MATERIAL,
            accentColor = DragonEmerald,
            zordMaterialId = ZordMaterialId.Y,
        ),
        CredExchangeOfferDef(
            id = "cred_ex_zord_mat_z",
            title = "Zord Material Z",
            subtitle = "Grid conduit parts for Zord components & passives",
            category = CredExchangeCategory.ZORD_MATERIALS,
            credPricePerUnit = 18L,
            rewardUnitAmount = 12L,
            maxQuantityPerPurchase = 10,
            visualKind = RewardCardVisualKind.ZORD_MATERIAL,
            accentColor = ShadowViolet,
            zordMaterialId = ZordMaterialId.Z,
        ),
        // Tactical Supplies
        CredExchangeOfferDef(
            id = "cred_ex_supply_keys",
            title = "Supply Vault Keys",
            subtitle = "Keys used to unlock Seasonal Supply Pods",
            category = CredExchangeCategory.SUPPLIES,
            credPricePerUnit = 30L,
            rewardUnitAmount = 2L,
            maxQuantityPerPurchase = 10,
            visualKind = RewardCardVisualKind.SUPPLY_KEYS,
            accentColor = ArcadeNeonMagenta,
        ),
    )

    val colorCrystalOffers: List<CredExchangeOfferDef> = GemColor.entries.flatMap { gemColor ->
        listOf(
            CredExchangeOfferDef(
                id = "cred_ex_crystal_${gemColor.key}_small",
                title = "${gemColor.label} Small Crystals",
                subtitle = "Move Ranks 2–5 & early Weapon Forge (${gemColor.label})",
                category = CredExchangeCategory.COLOR_CRYSTALS,
                credPricePerUnit = 12L,
                rewardUnitAmount = 6L,
                maxQuantityPerPurchase = 10,
                visualKind = RewardCardVisualKind.COLOR_CRYSTAL,
                accentColor = gemColor.accent,
                gemColor = gemColor,
                gemTier = GemTier.SMALL,
            ),
            CredExchangeOfferDef(
                id = "cred_ex_crystal_${gemColor.key}_medium",
                title = "${gemColor.label} Medium Crystals",
                subtitle = "Move Ranks 6–10 & mid Weapon Forge (${gemColor.label})",
                category = CredExchangeCategory.COLOR_CRYSTALS,
                credPricePerUnit = 22L,
                rewardUnitAmount = 4L,
                maxQuantityPerPurchase = 10,
                visualKind = RewardCardVisualKind.COLOR_CRYSTAL,
                accentColor = gemColor.accent,
                gemColor = gemColor,
                gemTier = GemTier.MEDIUM,
            ),
            CredExchangeOfferDef(
                id = "cred_ex_crystal_${gemColor.key}_large",
                title = "${gemColor.label} Large Crystals",
                subtitle = "Move Ranks 11–15 & high Weapon Forge (${gemColor.label})",
                category = CredExchangeCategory.COLOR_CRYSTALS,
                credPricePerUnit = 34L,
                rewardUnitAmount = 3L,
                maxQuantityPerPurchase = 10,
                visualKind = RewardCardVisualKind.COLOR_CRYSTAL,
                accentColor = gemColor.accent,
                gemColor = gemColor,
                gemTier = GemTier.LARGE,
            ),
            CredExchangeOfferDef(
                id = "cred_ex_crystal_${gemColor.key}_super_charged",
                title = "${gemColor.label} Super Crystals",
                subtitle = "Move Ranks 16–20 & Lv.50 Weapon Forge (${gemColor.label})",
                category = CredExchangeCategory.COLOR_CRYSTALS,
                credPricePerUnit = 48L,
                rewardUnitAmount = 2L,
                maxQuantityPerPurchase = 10,
                visualKind = RewardCardVisualKind.COLOR_CRYSTAL,
                accentColor = gemColor.accent,
                gemColor = gemColor,
                gemTier = GemTier.SUPER_CHARGED,
            ),
        )
    }

    val allOffers: List<CredExchangeOfferDef> = coreOffers + colorCrystalOffers

    private val offersById: Map<String, CredExchangeOfferDef> = allOffers.associateBy { it.id }

    fun getOffer(offerId: String): CredExchangeOfferDef? = offersById[offerId]

    fun ownedBalanceFor(profile: PlayerProfile, offer: CredExchangeOfferDef): Long = when {
        offer.gemColor != null && offer.gemTier != null ->
            MoveProgressionCatalog.gemCount(profile, offer.gemColor, offer.gemTier)
        offer.zordMaterialId != null ->
            profile.zordMaterials[offer.zordMaterialId.key] ?: 0L
        offer.id == "cred_ex_power_coins" -> profile.powerCoins
        offer.id == "cred_ex_upgrade_cores" -> profile.upgradeCores
        offer.id == "cred_ex_morphin_crystals" -> profile.morphinCrystals
        offer.id == "cred_ex_zord_alloys" -> profile.zordAlloys
        offer.id == "cred_ex_supply_keys" -> profile.supplyKeys
        else -> 0L
    }

    /**
     * Pure deterministic validation and profile transformation for Credits Resource Exchange.
     * Shared across Firestore transactions and Offline local persistence for 100% parity.
     */
    fun applyExchange(
        profile: PlayerProfile,
        offerId: String,
        quantity: Int,
    ): Result<CredExchangeReceipt> {
        val offer = getOffer(offerId)
            ?: return Result.failure(IllegalArgumentException("Unknown Credits Exchange resource"))
        if (quantity !in 1..offer.maxQuantityPerPurchase) {
            return Result.failure(IllegalArgumentException("Quantity must be between 1 and ${offer.maxQuantityPerPurchase}"))
        }
        val totalCost = offer.credPricePerUnit * quantity.toLong()
        if (profile.gridCreds < totalCost) {
            return Result.failure(
                IllegalStateException("Insufficient Creds! Need $totalCost Creds (have ${profile.gridCreds})."),
            )
        }
        val totalGrant = offer.rewardUnitAmount * quantity.toLong()
        val nextCreds = profile.gridCreds - totalCost

        val nextProfile = when {
            offer.gemColor != null && offer.gemTier != null -> {
                val gemKey = offer.gemColor.crystalKey(offer.gemTier)
                val nextGems = profile.colorGems.toMutableMap()
                nextGems[gemKey] = (nextGems[gemKey] ?: 0L) + totalGrant
                profile.copy(gridCreds = nextCreds, colorGems = nextGems)
            }
            offer.zordMaterialId != null -> {
                val matKey = offer.zordMaterialId.key
                val nextMats = profile.zordMaterials.toMutableMap()
                nextMats[matKey] = (nextMats[matKey] ?: 0L) + totalGrant
                profile.copy(gridCreds = nextCreds, zordMaterials = nextMats)
            }
            offer.id == "cred_ex_power_coins" ->
                profile.copy(gridCreds = nextCreds, powerCoins = profile.powerCoins + totalGrant)
            offer.id == "cred_ex_upgrade_cores" ->
                profile.copy(gridCreds = nextCreds, upgradeCores = profile.upgradeCores + totalGrant)
            offer.id == "cred_ex_morphin_crystals" ->
                profile.copy(gridCreds = nextCreds, morphinCrystals = profile.morphinCrystals + totalGrant)
            offer.id == "cred_ex_zord_alloys" ->
                profile.copy(gridCreds = nextCreds, zordAlloys = profile.zordAlloys + totalGrant)
            offer.id == "cred_ex_supply_keys" ->
                profile.copy(gridCreds = nextCreds, supplyKeys = profile.supplyKeys + totalGrant)
            else -> return Result.failure(IllegalStateException("Unsupported exchange offer: ${offer.id}"))
        }

        return Result.success(
            CredExchangeReceipt(
                offer = offer,
                quantity = quantity,
                totalCredsSpent = totalCost,
                totalResourceGranted = totalGrant,
                updatedProfile = nextProfile,
            ),
        )
    }
}
