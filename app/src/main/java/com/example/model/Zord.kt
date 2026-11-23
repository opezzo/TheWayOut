package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class Zord(
    @DocumentId val id: String = "",
    val name: String = "",
    val seasonCode: String = RangerSeason.MMPR.name,
    val role: String = "",
    val rarity: String = RangerRarity.EPIC.name,
    val health: Long = 3000L,
    val damageValue: Long = 310L,
    val defense: Long = 150L,
    val attackTypes: List<String> = listOf(
        ZordAttackType.PHYSICAL_STRIKE.name,
        ZordAttackType.BEAM_CANNON.name,
        ZordAttackType.MEGAZORD_FINISHER.name,
    ),
    val unlockShards: Long = 25L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    @Exclude
    fun rarityEnum(): RangerRarity =
        enumValues<RangerRarity>().firstOrNull { it.name == rarity } ?: RangerRarity.EPIC

    @Exclude
    fun attackTypeEnums(): List<ZordAttackType> =
        attackTypes.mapNotNull { raw ->
            enumValues<ZordAttackType>().firstOrNull { it.name == raw }
        }

    @Exclude
    fun toCreateMap(): Map<String, Any> = mapOf(
        "name" to name,
        "seasonCode" to seasonCode,
        "role" to role,
        "rarity" to rarity,
        "health" to health,
        "damageValue" to damageValue,
        "defense" to defense,
        "attackTypes" to attackTypes,
        "unlockShards" to unlockShards,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}
