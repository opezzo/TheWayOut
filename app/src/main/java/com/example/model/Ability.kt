package com.example.model

import androidx.annotation.Keep
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties

enum class AbilityEffectType(val label: String) {
    DAMAGE("Direct Damage"),
    BURN("Burn"),
    STUN("Stun"),
    SLEEP("Sleep"),
    POISON("Poison"),
    ARMOR_BREAK("Armor Break"),
    SHIELD("Grid Shield"),
    HEAL("Team Heal"),
    COMBO_BURST("Combo Burst");

    fun toStatusEffectType(): StatusEffectType? = when (this) {
        BURN -> StatusEffectType.BURN
        STUN -> StatusEffectType.STUN
        SLEEP -> StatusEffectType.SLEEP
        POISON -> StatusEffectType.POISON
        ARMOR_BREAK -> StatusEffectType.ARMOR_BREAK
        SHIELD -> StatusEffectType.SHIELD
        DAMAGE, HEAL, COMBO_BURST -> null
    }
}

@Keep
@IgnoreExtraProperties
data class Ability(
    @DocumentId val id: String = "",
    val name: String = "",
    val damageValue: Long = 0L,
    val effectType: String = AbilityEffectType.DAMAGE.name,
    val animationResourceName: String = "",
    val category: String = AttackCategory.PHYSICAL.name,
    val epCost: Long = 0L,
    val epGain: Long = 0L,
    val isAoe: Boolean = false,
    val statusDuration: Long = 0L,
    val description: String = "",
) {
    @Exclude
    fun effectTypeEnum(): AbilityEffectType =
        enumValues<AbilityEffectType>().firstOrNull { it.name == effectType } ?: AbilityEffectType.DAMAGE

    @Exclude
    fun categoryEnum(): AttackCategory =
        enumValues<AttackCategory>().firstOrNull { it.name == category } ?: AttackCategory.PHYSICAL

    @Exclude
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "name" to name,
        "damageValue" to damageValue,
        "effectType" to effectType,
        "animationResourceName" to animationResourceName,
        "category" to category,
        "epCost" to epCost,
        "epGain" to epGain,
        "isAoe" to isAoe,
        "statusDuration" to statusDuration,
        "description" to description,
    )
}
