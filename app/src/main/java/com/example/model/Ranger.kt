package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class RangerRarity(val label: String, val maxStars: Int) {
    COMMON("Common", 3),
    RARE("Rare", 4),
    EPIC("Epic", 5),
    LEGENDARY("Legendary", 5),
}

enum class RangerElement(val label: String) {
    FIRE("Fire"),
    DRAGON("Dragon"),
    LIGHTNING("Lightning"),
    SHADOW("Shadow"),
    WIND("Wind"),
    SOLAR("Solar"),
}

@Keep
@IgnoreExtraProperties
data class RangerStats(
    val hp: Long = 900L,
    val attack: Long = 150L,
    val defense: Long = 75L,
    val speed: Long = 100L,
    val critRatePercent: Long = 15L,
) {
    @Exclude
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "hp" to hp,
        "attack" to attack,
        "defense" to defense,
        "speed" to speed,
        "critRatePercent" to critRatePercent,
    )
}

@Keep
@IgnoreExtraProperties
data class Ranger(
    @DocumentId val id: String = "",
    val name: String = "",
    val title: String = "",
    val seasonCode: String = RangerSeason.MMPR.name,
    val rarity: String = RangerRarity.COMMON.name,
    val element: String = RangerElement.FIRE.name,
    val stats: RangerStats = RangerStats(),
    val abilityIds: List<String> = emptyList(),
    val comboPartnerId: String? = null,
    val unlockShards: Long = 20L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    @Exclude
    fun rarityEnum(): RangerRarity =
        enumValues<RangerRarity>().firstOrNull { it.name == rarity } ?: RangerRarity.COMMON

    @Exclude
    fun elementEnum(): RangerElement =
        enumValues<RangerElement>().firstOrNull { it.name == element } ?: RangerElement.FIRE

    @Exclude
    fun toCreateMap(): Map<String, Any> =
        mapOf(
            "name" to name,
            "title" to title,
            "seasonCode" to seasonCode,
            "rarity" to rarity,
            "element" to element,
            "stats" to stats.toFirestoreMap(),
            "abilityIds" to abilityIds,
            "comboPartnerId" to comboPartnerId,
            "unlockShards" to unlockShards,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }.mapValues { (_, v) -> v!! }
}
