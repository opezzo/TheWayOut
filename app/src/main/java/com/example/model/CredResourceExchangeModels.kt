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

enum class CredExchangePaymentCurrency(
    val label: String,
    val shortCode: String,
    val unitName: String,
) {
    GRID_CREDS("GRID CREDS", "CR", "Creds"),
    MORPHIN_CRYSTALS("MORPHIN CRYSTALS", "MC", "Morphin Crystals"),
}

data class CredExchangeOfferDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: CredExchangeCategory,
    val credPricePerUnit: Long,
    val crystalPricePerUnit: Long = credPricePerUnit * 2L,
    val rewardUnitAmount: Long,
    val maxQuantityPerPurchase: Int = 10,
    val visualKind: RewardCardVisualKind,
    val accentColor: Color,
    val gemColor: GemColor? = null,
    val gemTier: GemTier? = null,
    val zordMaterialId: ZordMaterialId? = null,
) {
    fun supportsCurrency(currency: CredExchangePaymentCurrency): Boolean = when (currency) {
        CredExchangePaymentCurrency.GRID_CREDS -> credPricePerUnit > 0L
        CredExchangePaymentCurrency.MORPHIN_CRYSTALS ->
            crystalPricePerUnit > 0L && id != "cred_ex_morphin_crystals"
    }

    fun unitPriceFor(currency: CredExchangePaymentCurrency): Long = when (currency) {
        CredExchangePaymentCurrency.GRID_CREDS -> credPricePerUnit
        CredExchangePaymentCurrency.MORPHIN_CRYSTALS -> crystalPricePerUnit
    }
}

data class CredExchangeReceipt(
    val offer: CredExchangeOfferDef,
    val quantity: Int,
    val totalCredsSpent: Long,
    val totalResourceGranted: Long,
    val updatedProfile: PlayerProfile,
    val paymentCurrency: CredExchangePaymentCurrency = CredExchangePaymentCurrency.GRID_CREDS,
    val totalCostSpent: Long = totalCredsSpent,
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
            subtitle = "Spent $totalCostSpent ${paymentCurrency.unitName} • Received +$totalResourceGranted ${offer.title}",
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
 * Uses existing Grid Creds ([PlayerProfile.gridCreds]) or Morphin Crystals ([PlayerProfile.morphinCrystals])
 * to purchase existing Ranger & Zord progression materials — never modifies Pods and never introduces
 * a new currency.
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
            crystalPricePerUnit = 35L,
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
            crystalPricePerUnit = 45L,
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
            crystalPricePerUnit = 0L,
            rewardUnitAmount = 60L,
            maxQuantityPerPurchase = 10,
            visualKind = RewardCardVisualKind.MORPHIN_CRYSTALS,
            accentColor = CyberCyan,
        ),
        // Zord Materials
        CredExchangeOfferDef(
            id = "cred_ex_zord_alloys",
            title = "Zord Alloys",
            subtitle = "Reinforced alloys for Zord chassis & Megazord ranks",
            category = CredExchangeCategory.ZORD_MATERIALS,
            credPricePerUnit = 20L,
            crystalPricePerUnit = 45L,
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
            crystalPricePerUnit = 40L,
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
            crystalPricePerUnit = 40L,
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
            crystalPricePerUnit = 40L,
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
            crystalPricePerUnit = 70L,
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
                crystalPricePerUnit = 25L,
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
                crystalPricePerUnit = 50L,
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
                crystalPricePerUnit = 80L,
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
                crystalPricePerUnit = 110L,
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

    fun availableCurrencyBalance(
        profile: PlayerProfile,
        currency: CredExchangePaymentCurrency,
    ): Long = when (currency) {
        CredExchangePaymentCurrency.GRID_CREDS -> profile.gridCreds
        CredExchangePaymentCurrency.MORPHIN_CRYSTALS -> profile.morphinCrystals
    }

    /**
     * Pure deterministic validation and profile transformation for Credits Resource Exchange.
     * Shared across Firestore transactions and Offline local persistence for 100% parity.
     */
    fun applyExchange(
        profile: PlayerProfile,
        offerId: String,
        quantity: Int,
        paymentCurrency: CredExchangePaymentCurrency = CredExchangePaymentCurrency.GRID_CREDS,
    ): Result<CredExchangeReceipt> {
        val offer = getOffer(offerId)
            ?: return Result.failure(IllegalArgumentException("Unknown Credits Exchange resource"))
        if (quantity !in 1..offer.maxQuantityPerPurchase) {
            return Result.failure(IllegalArgumentException("Quantity must be between 1 and ${offer.maxQuantityPerPurchase}"))
        }
        if (!offer.supportsCurrency(paymentCurrency)) {
            return Result.failure(
                IllegalArgumentException("${offer.title} cannot be purchased using ${paymentCurrency.unitName}."),
            )
        }
        val unitPrice = offer.unitPriceFor(paymentCurrency)
        val totalCost = unitPrice * quantity.toLong()
        val availableBalance = availableCurrencyBalance(profile, paymentCurrency)
        if (availableBalance < totalCost) {
            return Result.failure(
                IllegalStateException(
                    "Insufficient ${paymentCurrency.unitName}! Need $totalCost ${paymentCurrency.unitName} (have $availableBalance).",
                ),
            )
        }
        val totalGrant = offer.rewardUnitAmount * quantity.toLong()
        val profileAfterSpend = when (paymentCurrency) {
            CredExchangePaymentCurrency.GRID_CREDS ->
                profile.copy(gridCreds = profile.gridCreds - totalCost)
            CredExchangePaymentCurrency.MORPHIN_CRYSTALS ->
                profile.copy(morphinCrystals = profile.morphinCrystals - totalCost)
        }

        val nextProfile = when {
            offer.gemColor != null && offer.gemTier != null -> {
                val gemKey = offer.gemColor.crystalKey(offer.gemTier)
                val nextGems = profileAfterSpend.colorGems.toMutableMap()
                nextGems[gemKey] = (nextGems[gemKey] ?: 0L) + totalGrant
                profileAfterSpend.copy(colorGems = nextGems)
            }
            offer.zordMaterialId != null -> {
                val matKey = offer.zordMaterialId.key
                val nextMats = profileAfterSpend.zordMaterials.toMutableMap()
                nextMats[matKey] = (nextMats[matKey] ?: 0L) + totalGrant
                profileAfterSpend.copy(zordMaterials = nextMats)
            }
            offer.id == "cred_ex_power_coins" ->
                profileAfterSpend.copy(powerCoins = profileAfterSpend.powerCoins + totalGrant)
            offer.id == "cred_ex_upgrade_cores" ->
                profileAfterSpend.copy(upgradeCores = profileAfterSpend.upgradeCores + totalGrant)
            offer.id == "cred_ex_morphin_crystals" ->
                profileAfterSpend.copy(morphinCrystals = profileAfterSpend.morphinCrystals + totalGrant)
            offer.id == "cred_ex_zord_alloys" ->
                profileAfterSpend.copy(zordAlloys = profileAfterSpend.zordAlloys + totalGrant)
            offer.id == "cred_ex_supply_keys" ->
                profileAfterSpend.copy(supplyKeys = profileAfterSpend.supplyKeys + totalGrant)
            else -> return Result.failure(IllegalStateException("Unsupported exchange offer: ${offer.id}"))
        }

        return Result.success(
            CredExchangeReceipt(
                offer = offer,
                quantity = quantity,
                totalCredsSpent = if (paymentCurrency == CredExchangePaymentCurrency.GRID_CREDS) totalCost else 0L,
                totalResourceGranted = totalGrant,
                updatedProfile = nextProfile,
                paymentCurrency = paymentCurrency,
                totalCostSpent = totalCost,
            ),
        )
    }
}
