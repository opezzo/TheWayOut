package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class CurrencyType(val key: String, val label: String) {
    POWER_COINS("powerCoins", "Power Coins"),
    MORPHIN_CRYSTALS("morphinCrystals", "Morphin Crystals"),
    SUPPLY_KEYS("supplyKeys", "Supply Keys"),
    UPGRADE_CORES("upgradeCores", "Upgrade Cores"),
    ZORD_ALLOYS("zordAlloys", "Zord Alloys"),
    SPEC_OPS_CRYSTALS("specOpsCrystals", "Spec Ops Crystals"),
}

@Keep
@IgnoreExtraProperties
data class PlayerInventory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val rangerShards: Map<String, Long> = emptyMap(),
    val zordFragments: Map<String, Long> = emptyMap(),
    val currencies: Map<String, Long> = defaultCurrencies(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    @Exclude
    fun shardsForRanger(rangerId: String): Long = rangerShards[rangerId] ?: 0L

    @Exclude
    fun fragmentsForZord(zordId: String): Long = zordFragments[zordId] ?: 0L

    @Exclude
    fun currencyBalance(type: CurrencyType): Long = currencies[type.key] ?: 0L

    @Exclude
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "rangerShards" to rangerShards,
        "zordFragments" to zordFragments,
        "currencies" to currencies,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    companion object {
        fun defaultCurrencies(): Map<String, Long> = mapOf(
            CurrencyType.POWER_COINS.key to 600L,
            CurrencyType.MORPHIN_CRYSTALS.key to 150L,
            CurrencyType.SUPPLY_KEYS.key to 3L,
            CurrencyType.UPGRADE_CORES.key to 6L,
            CurrencyType.ZORD_ALLOYS.key to 4L,
            CurrencyType.SPEC_OPS_CRYSTALS.key to 0L,
        )

        fun fromDashboardState(
            profile: PlayerProfile,
            rangers: List<OwnedRanger>,
            zords: List<OwnedZord>,
        ): PlayerInventory = PlayerInventory(
            id = profile.id.ifBlank { profile.userId },
            userId = profile.userId,
            rangerShards = rangers.associate { it.rangerId to it.shards },
            zordFragments = zords.associate { it.zordId to it.shards },
            currencies = mapOf(
                CurrencyType.POWER_COINS.key to profile.powerCoins,
                CurrencyType.MORPHIN_CRYSTALS.key to profile.morphinCrystals,
                CurrencyType.SUPPLY_KEYS.key to profile.supplyKeys,
                CurrencyType.UPGRADE_CORES.key to profile.upgradeCores,
                CurrencyType.ZORD_ALLOYS.key to profile.zordAlloys,
                CurrencyType.SPEC_OPS_CRYSTALS.key to profile.specOpsCrystals,
            ),
        )
    }
}
