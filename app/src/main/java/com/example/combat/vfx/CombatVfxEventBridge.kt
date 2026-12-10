package com.example.combat.vfx

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.combat.BattleState
import com.example.combat.CombatUnit
import com.example.combat.CombatVfxState
import com.example.combat.VfxKind
import com.example.model.AbilityEffectType
import com.example.model.CombatCodexCatalog
import com.example.model.ComponentCondition
import com.example.model.EnemyFaction
import com.example.model.StatusEffectType
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * Lightweight immutable read-only snapshot of a [CombatUnit] used strictly to detect
 * presentation-only state transitions (defeat dissolve, shield shatter, status apply, component break).
 */
data class CombatUnitVfxSnapshot(
    val id: String,
    val isAlive: Boolean,
    val barrierShieldHp: Int,
    val statusTypes: Set<StatusEffectType>,
    val brokenComponentCount: Int,
    val isAlly: Boolean,
    val isZord: Boolean,
    val isMegazord: Boolean,
) {
    companion object {
        fun from(unit: CombatUnit): CombatUnitVfxSnapshot = CombatUnitVfxSnapshot(
            id = unit.id,
            isAlive = unit.isAlive,
            barrierShieldHp = unit.barrierShieldHp,
            statusTypes = unit.statuses.map { it.type }.toSet(),
            brokenComponentCount = unit.battleComponents.count { it.condition == ComponentCondition.IMPAIRED || it.integrity <= 25 },
            isAlly = unit.isAlly,
            isZord = unit.isZord,
            isMegazord = unit.isMegazord,
        )
    }
}

/**
 * Read-only adapter bridging existing [BattleState] & [CombatVfxState] into [CombatVfxManager]
 * without altering any gameplay rules, damage calculations, cooldowns, or turn order.
 */
object CombatVfxEventBridge {

    private val syntheticEventCounter = AtomicLong(900_000L)

    /**
     * Reusable trigger factory for King Mondo & Giant King Mondo's Upset / Angry Ear-Sparks reaction.
     * Routes directly into PixelVfxEngine (`PixelKingMondoEarSparksEffectInstance`) with zero
     * gameplay mutation and finite automatic cleanup.
     */
    fun createKingMondoEarSparksEvent(
        mondoUnitId: String,
        isGiant: Boolean = false,
    ): CombatVfxEvent = CombatVfxEvent(
        eventId = syntheticEventCounter.incrementAndGet(),
        eventType = CombatVfxEventType.BOSS_PHASE_SHIFT,
        attackerId = mondoUnitId,
        targetIds = listOf(mondoUnitId),
        explicitEffectId = "vfx_king_mondo_ear_sparks",
        enemyFaction = EnemyFaction.MACHINE_EMPIRE,
        primaryColor = androidx.compose.ui.graphics.Color(0xFFF8FAFC),
        secondaryColor = CyberCyan,
        enemyTier = com.example.model.EnemyVisualTier.BOSS,
        isZord = isGiant,
        abilityName = if (isGiant) "Giant King Mondo Angry Ear-Sparks" else "King Mondo Angry Ear-Sparks",
        vfxKind = VfxKind.BOSS_PHASE_SHIFT,
    )

    fun toPrimaryCombatEvent(
        vfx: CombatVfxState,
        state: BattleState,
    ): CombatVfxEvent {
        val allUnits = state.allies + state.enemies
        val attacker = allUnits.firstOrNull { it.id == vfx.attackerId }
        val isMegazord = vfx.isMegazordAttack || (attacker?.isMegazord == true)
        val isEnemyKind = vfx.kind == VfxKind.ENEMY_STRIKE ||
            vfx.kind == VfxKind.ENEMY_ABILITY ||
            vfx.kind == VfxKind.BOSS_PHASE_SHIFT
        val isZord = attacker?.isZord == true ||
            (attacker?.isAlly != false && state.inZordPhase && !isEnemyKind) ||
            vfx.kind == VfxKind.ZORD_PHYSICAL || vfx.kind == VfxKind.ZORD_BEAM || vfx.kind == VfxKind.ZORD_FINISHER
        val codexKey = vfx.enemyCodexKey?.takeIf { it.isNotBlank() }
            ?: attacker?.codexKey?.takeIf { it.isNotBlank() }
            ?: if (attacker?.isAlly == false || isEnemyKind) {
                CombatCodexCatalog.normalizeCodexKey(vfx.attackerId, attacker?.name ?: "")
            } else {
                ""
            }
        val enemyFaction: EnemyFaction? = if (attacker?.isAlly == false || isEnemyKind) {
            CombatCodexCatalog.profiles.firstOrNull { it.enemyKey == codexKey }?.faction
                ?: CombatVfxRegistry.resolveIdentityContext(
                    CombatVfxEvent(
                        eventId = vfx.id,
                        eventType = CombatVfxEventType.ATTACK_CONNECTED,
                        attackerId = vfx.attackerId,
                        targetIds = vfx.targetIds,
                        primaryColor = vfx.primaryColor,
                        secondaryColor = vfx.secondaryColor,
                        enemyCodexKey = codexKey.takeIf { it.isNotBlank() },
                    ),
                ).enemyFaction
        } else {
            null
        }

        val eventType = when {
            vfx.isZordSummon -> CombatVfxEventType.ZORD_SUMMONED
            vfx.kind == VfxKind.ULTIMATE -> CombatVfxEventType.ULTIMATE_ACTIVATED
            vfx.kind == VfxKind.MODE_CHANGE -> CombatVfxEventType.BUFF_APPLIED
            vfx.kind == VfxKind.BOSS_PHASE_SHIFT -> CombatVfxEventType.BOSS_PHASE_SHIFT
            vfx.abilityEffectType == AbilityEffectType.HEAL -> CombatVfxEventType.HEALING_APPLIED
            vfx.abilityEffectType == AbilityEffectType.SHIELD -> CombatVfxEventType.SHIELD_ACTIVATED
            vfx.kind == VfxKind.WEAPON_ABILITY -> CombatVfxEventType.WEAPON_ABILITY_ACTIVATED
            isMegazord && (vfx.kind == VfxKind.ZORD_PHYSICAL || vfx.kind == VfxKind.ZORD_BEAM || vfx.kind == VfxKind.ZORD_FINISHER) ->
                CombatVfxEventType.MEGAZORD_ATTACK_EXECUTED
            vfx.kind == VfxKind.ZORD_PHYSICAL || vfx.kind == VfxKind.ZORD_BEAM || vfx.kind == VfxKind.ZORD_FINISHER ->
                CombatVfxEventType.ZORD_ATTACK_EXECUTED
            vfx.kind == VfxKind.PHYSICAL -> CombatVfxEventType.PROJECTILE_LAUNCHED
            else -> CombatVfxEventType.ATTACK_CONNECTED
        }

        val primaryStatus = vfx.statusEffectsApplied.firstOrNull()
            ?: vfx.abilityEffectType?.toStatusEffectType()

        val comboParticipants: List<String> = if (vfx.kind == VfxKind.COMBO) {
            val livingAllies = state.allies.filter { it.isAlive && !it.isZord }
            val livingAllyIds = livingAllies.map { it.id }
            val livingAllyIdSet = livingAllyIds.toSet()
            val activeCombo = state.activeCombo
            val namedCandidates = if (activeCombo != null) {
                listOfNotNull(
                    activeCombo.rangerAId.takeIf { it.isNotBlank() && it != "season" && it in livingAllyIdSet },
                    activeCombo.rangerBId.takeIf { it.isNotBlank() && it != "combo" && it in livingAllyIdSet },
                ).distinct()
            } else {
                emptyList()
            }
            val requiredCount = (activeCombo?.comboTier?.minMembers ?: 2).coerceAtLeast(2)
            val supportsSeasonDiscovery = activeCombo?.comboTier != null && activeCombo.season != null
            val resolved = when {
                !supportsSeasonDiscovery -> namedCandidates
                else -> {
                    val targetSeason = activeCombo!!.season!!
                    val seasonAllies = livingAllies.filter { unit ->
                        val rangerDef = com.example.model.GameCatalog.getRanger(unit.id)
                        val unitSeason = unit.season ?: rangerDef?.season
                        unitSeason == targetSeason || (rangerDef?.allSeasons?.contains(targetSeason) == true)
                    }.map { it.id }
                    val combined = (namedCandidates + seasonAllies).distinct()
                    val maxToTake = if (activeCombo.comboTier == com.example.model.ComboTier.FULL_TEAM) {
                        seasonAllies.size.coerceAtLeast(requiredCount)
                    } else {
                        requiredCount
                    }
                    combined.take(maxToTake)
                }
            }
            when {
                resolved.isNotEmpty() -> resolved
                activeCombo?.id == com.example.model.GameCatalog.fallbackCombo.id && livingAllyIds.isNotEmpty() -> livingAllyIds
                else -> listOfNotNull(
                    vfx.attackerId.takeIf { it.isNotBlank() && (livingAllyIdSet.isEmpty() || it in livingAllyIdSet) }
                        ?: vfx.attackerId.takeIf { it.isNotBlank() },
                )
            }
        } else {
            emptyList()
        }

        val rawAltWeaponId = vfx.equippedAlternateWeaponId?.takeIf { it.isNotBlank() }
            ?: attacker?.equippedAlternateWeaponId?.takeIf { it.isNotBlank() }
        val resolvedAltWeaponId = if (!isZord && !isMegazord) rawAltWeaponId else null
        val attackerRangerDef = if (!isZord && !isMegazord && attacker != null) {
            com.example.model.GameCatalog.getRanger(attacker.id)
        } else {
            null
        }
        val usesDefaultOrSuitColors = (vfx.primaryColor == MorphinGold ||
            vfx.primaryColor == attacker?.primaryColor ||
            vfx.primaryColor == attackerRangerDef?.color) &&
            (vfx.secondaryColor == CyberCyan ||
                vfx.secondaryColor == attacker?.primaryColor ||
                vfx.secondaryColor == attacker?.accentColor ||
                vfx.secondaryColor == attackerRangerDef?.visorColor)
        val preferResolvedWeaponPalette = resolvedAltWeaponId != null &&
            usesDefaultOrSuitColors &&
            vfx.kind != VfxKind.ULTIMATE &&
            vfx.kind != VfxKind.COMBO &&
            vfx.kind != VfxKind.GRID_POWER

        val isBlackTigerAttacker = (attacker != null &&
            (attacker.isBlackTigerMegazord || com.example.model.SpecialOpsWeaponCatalog.isBlackTigerFormId(attacker.zordFormId))) ||
            (isZord && attacker?.isAlly != false && state.isBlackTigerMegazordActive &&
                (attacker?.id == com.example.model.SpecialOpsWeaponCatalog.WHITE_TIGER_MEGAZORD_ID ||
                    state.activeZordId == com.example.model.SpecialOpsWeaponCatalog.WHITE_TIGER_MEGAZORD_ID))

        val resolvedZordOrMegazordId = when {
            isBlackTigerAttacker -> "zord_black_tiger_megazord"
            attacker != null && (attacker.isZord || attacker.isMegazord) -> attacker.id
            attacker?.isAlly != false && (isZord || isMegazord) ->
                state.activeZordId.takeIf { it.isNotBlank() } ?: vfx.attackerId.takeIf { it.isNotBlank() }
            else -> null
        }

        return CombatVfxEvent(
            eventId = vfx.id,
            eventType = eventType,
            attackerId = vfx.attackerId,
            targetIds = vfx.targetIds,
            primaryColor = vfx.primaryColor,
            secondaryColor = vfx.secondaryColor,
            vfxKind = vfx.kind,
            explicitEffectId = vfx.vfxEffectId,
            abilityName = vfx.abilityName ?: vfx.bannerTitle,
            abilityEffectType = vfx.abilityEffectType,
            gridPowerStyle = vfx.gridPowerStyle,
            comboStyle = vfx.comboStyle,
            ultimateStyle = state.activeUltimateCinematic?.cinematicStyle,
            statusEffect = primaryStatus,
            enemyFaction = enemyFaction,
            enemyTier = attacker?.enemyVisualTier,
            isCrit = vfx.isCrit,
            hitCount = vfx.hitCount,
            isTeamScope = vfx.targetIds.size > 1,
            isCleanse = (vfx.abilityName?.contains("cleanse", ignoreCase = true) == true) ||
                (vfx.abilityName?.contains("purif", ignoreCase = true) == true) ||
                (vfx.abilityName?.contains("sanctuary", ignoreCase = true) == true),
            isZord = isZord,
            isMegazord = isMegazord,
            zordOrMegazordId = resolvedZordOrMegazordId,
            season = attacker?.season,
            participatingUnitIds = comboParticipants,
            equippedAlternateWeaponId = resolvedAltWeaponId,
            preferResolvedWeaponPalette = preferResolvedWeaponPalette,
            suitFormId = attacker?.zordFormId?.takeIf { (isZord || isMegazord) && it.isNotBlank() }
                ?: attacker?.suitFormId?.takeIf { it.isNotBlank() },
            enemyCodexKey = codexKey.takeIf { it.isNotBlank() },
        )
    }

    /**
     * Computes reactive presentation-only VFX events by comparing previous vs. current
     * battle snapshots (Target Defeated, Shield Impact/Break, Status Applied, Component Break,
     * Zord Summon, and Battle Victory).
     */
    fun diffReactiveEvents(
        prevInZordPhase: Boolean,
        prevVictory: Boolean,
        prevUnits: Map<String, CombatUnitVfxSnapshot>,
        currentState: BattleState,
    ): List<CombatVfxEvent> {
        val events = mutableListOf<CombatVfxEvent>()

        // 1. Zord Summoning transition (VFX 08)
        if (!prevInZordPhase && currentState.inZordPhase) {
            val leadZord = currentState.allies.firstOrNull()
            val zordId = leadZord?.id ?: currentState.activeZordId
            val isBlackTigerSummon = leadZord?.isBlackTigerMegazord == true || currentState.isBlackTigerMegazordActive
            events.add(
                CombatVfxEvent(
                    eventId = syntheticEventCounter.getAndIncrement(),
                    eventType = CombatVfxEventType.ZORD_SUMMONED,
                    attackerId = zordId,
                    targetIds = listOf(zordId),
                    primaryColor = if (isBlackTigerSummon) Color(0xFFDC143C) else MorphinGold,
                    secondaryColor = if (isBlackTigerSummon) MorphinGold else RangerCrimson,
                    isZord = true,
                    isMegazord = leadZord?.isMegazord == true,
                    zordOrMegazordId = if (isBlackTigerSummon) "zord_black_tiger_megazord" else currentState.activeZordId,
                    suitFormId = leadZord?.zordFormId?.takeIf { it.isNotBlank() },
                ),
            )
        }

        // 2. Per-unit reactive transitions (Defeat, Shield impact/shatter, Component Break, Status)
        val currentUnits = currentState.allies + currentState.enemies
        currentUnits.forEach { unit ->
            val prev = prevUnits[unit.id] ?: return@forEach

            // Target Defeated dissolve (VFX 14)
            if (prev.isAlive && !unit.isAlive) {
                events.add(
                    CombatVfxEvent(
                        eventId = syntheticEventCounter.getAndIncrement(),
                        eventType = CombatVfxEventType.TARGET_DEFEATED,
                        attackerId = unit.id,
                        targetIds = listOf(unit.id),
                        primaryColor = MorphinGold,
                        secondaryColor = unit.primaryColor,
                        isZord = unit.isZord,
                        isMegazord = unit.isMegazord,
                    ),
                )
            }

            // Shield Broken vs. Shield Impacted (VFX 07)
            if (prev.barrierShieldHp > 0 && unit.barrierShieldHp <= 0 && unit.isAlive) {
                events.add(
                    CombatVfxEvent(
                        eventId = syntheticEventCounter.getAndIncrement(),
                        eventType = CombatVfxEventType.SHIELD_BROKEN,
                        attackerId = unit.id,
                        targetIds = listOf(unit.id),
                        primaryColor = CyberCyan,
                        secondaryColor = RangerCrimson,
                    ),
                )
            } else if (prev.barrierShieldHp > unit.barrierShieldHp && unit.barrierShieldHp > 0) {
                events.add(
                    CombatVfxEvent(
                        eventId = syntheticEventCounter.getAndIncrement(),
                        eventType = CombatVfxEventType.SHIELD_IMPACTED,
                        attackerId = unit.id,
                        targetIds = listOf(unit.id),
                        primaryColor = CyberCyan,
                        secondaryColor = MorphinGold,
                    ),
                )
            }

            // Zord Component Break sparks (VFX 11)
            val nowBroken = unit.battleComponents.count { it.condition == ComponentCondition.IMPAIRED || it.integrity <= 25 }
            if (nowBroken > prev.brokenComponentCount) {
                events.add(
                    CombatVfxEvent(
                        eventId = syntheticEventCounter.getAndIncrement(),
                        eventType = CombatVfxEventType.ZORD_COMPONENT_BROKEN,
                        attackerId = unit.id,
                        targetIds = listOf(unit.id),
                        primaryColor = MorphinGold,
                        secondaryColor = RangerCrimson,
                        isZord = true,
                        isMegazord = unit.isMegazord,
                    ),
                )
            }

            // Newly applied Buff or Debuff geometric burst (VFX 06)
            val currentStatusSet = unit.statuses.map { it.type }.toSet()
            val addedStatuses = currentStatusSet - prev.statusTypes
            addedStatuses.take(2).forEach { added ->
                events.add(
                    CombatVfxEvent(
                        eventId = syntheticEventCounter.getAndIncrement(),
                        eventType = if (added.isBeneficial) CombatVfxEventType.BUFF_APPLIED else CombatVfxEventType.DEBUFF_APPLIED,
                        attackerId = unit.id,
                        targetIds = listOf(unit.id),
                        primaryColor = if (added.isBeneficial) DragonEmerald else RangerCrimson,
                        secondaryColor = MorphinGold,
                        statusEffect = added,
                    ),
                )
            }
        }

        // 3. Battle Victory Burst (VFX 14)
        if (!prevVictory && currentState.result?.victory == true) {
            val livingAllies = currentState.allies.filter { it.isAlive }.map { it.id }
            events.add(
                CombatVfxEvent(
                    eventId = syntheticEventCounter.getAndIncrement(),
                    eventType = CombatVfxEventType.BATTLE_COMPLETED_VICTORY,
                    attackerId = livingAllies.firstOrNull() ?: "team",
                    targetIds = livingAllies,
                    primaryColor = MorphinGold,
                    secondaryColor = CyberCyan,
                    isTeamScope = livingAllies.size > 1,
                ),
            )
        }

        return events
    }
}

/**
 * Safe transparent PNG sprite-sheet asset cache for optional standalone VFX PNG sheets.
 * Missing or undecodable assets gracefully return `null` so [HdPixelVfxCanvasRenderer]
 * seamlessly renders the multi-layer HD pixel-art fallback without interrupting combat.
 */
object VfxSpriteSheetStore {
    private const val MAX_CACHE_BYTES = 16 * 1024 * 1024 // 16 MB bounded ceiling
    private val cacheLock = Any()
    private val cache = object : android.util.LruCache<String, ImageBitmap>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            val bytes = value.width.toLong() * value.height.toLong() * 4L
            return bytes.coerceIn(1L, Int.MAX_VALUE.toLong()).toInt()
        }
    }
    private val missing = ConcurrentHashMap.newKeySet<String>()

    fun resolve(context: Context?, drawableResName: String?): ImageBitmap? {
        if (context != null) {
            com.example.combat.vfx.pixel.PixelVfxAssetLibrary.bindContext(context)
        }
        if (context == null || drawableResName.isNullOrBlank()) return null
        synchronized(cacheLock) {
            cache.get(drawableResName)?.let { return it }
        }
        if (missing.contains(drawableResName)) return null
        return try {
            val resId = context.resources.getIdentifier(drawableResName, "drawable", context.packageName)
            if (resId == 0) {
                missing.add(drawableResName)
                null
            } else {
                val opts = BitmapFactory.Options().apply {
                    inScaled = false
                }
                val bmp = BitmapFactory.decodeResource(context.resources, resId, opts)?.asImageBitmap()
                if (bmp != null) {
                    synchronized(cacheLock) {
                        cache.put(drawableResName, bmp)
                    }
                } else {
                    missing.add(drawableResName)
                }
                bmp
            }
        } catch (_: Throwable) {
            missing.add(drawableResName)
            null
        }
    }

    fun clearCache() {
        synchronized(cacheLock) {
            cache.evictAll()
        }
        missing.clear()
    }
}
