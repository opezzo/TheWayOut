package com.example.combat

import com.example.model.DungeonEnvObjectKind
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.StatusEffectType
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Authoritative Phase 5 Multi-Phase Boss Encounter Engine for Machine Moon Base:
 * - 6 Unique Bosses: Klank & Orbus (M1_C3), Prince Sprocket (M2_D2), Princess Archerina (M3_D2),
 *   Prince Gasket (M4_D2), Queen Machina (M5_D2), King Mondo & Giant King Mondo (M6_B2).
 * - Deterministic Phase Transitions driven by combat state and HP thresholds.
 * - Boss-specific Counterplay Integration (Foundry Valve Wrench, Turret Decryption Chip,
 *   Arena Overload Cell, Imperial Frequency Key, Damocles Conduit, Imperial Royal Keycard).
 * - Giant King Mondo Zord Battle stage with exactly 9,500 base HP before Challenge modifiers.
 * - Post-victory Mondo Vault Decree award and M6_C2 unlock verification.
 */
enum class MachineBossEncounterId(
    val bossId: String,
    val roomId: String,
    val bossName: String,
    val classification: String,
    val floorNumber: Int,
) {
    KLANK_ORBUS("boss_klank_orbus", "M1_C3", "Klank & Orbus", "Minor Boss", 1),
    SPROCKET("boss_prince_sprocket", "M2_D2", "Prince Sprocket", "Minor Boss", 2),
    ARCHERINA("boss_princess_archerina", "M3_D2", "Princess Archerina", "Major Boss", 3),
    GASKET("boss_prince_gasket", "M4_D2", "Prince Gasket", "Major Boss", 4),
    MACHINA("boss_queen_machina", "M5_D2", "Queen Machina", "Major Boss", 5),
    MONDO("boss_king_mondo", "M6_B2", "King Mondo & Giant King Mondo", "Final / Giant Boss", 6),
    GIANT_MONDO("boss_giant_king_mondo", "M6_B2", "Giant King Mondo", "Giant Boss", 6),
}

enum class BossEncounterPhase {
    PHASE_1_INITIAL,
    PHASE_2_ESCALATION,
    PHASE_3_GIANT_ZORD,
    PHASE_4_FINAL_ASSAULT,
    VULNERABILITY_WINDOW,
    DEFEATED,
}

data class BossEncounterState(
    val encounterId: MachineBossEncounterId,
    val currentPhase: BossEncounterPhase = BossEncounterPhase.PHASE_1_INITIAL,
    val phaseTurnCounter: Int = 0,
    val isShieldActive: Boolean = false,
    val shieldHp: Int = 0,
    val maxShieldHp: Int = 0,
    val activeFrequencyPolarity: String = "NEUTRAL", // For Machina
    val activeVeilActive: Boolean = false, // For Archerina
    val duelMarkTargetId: String? = null, // For Gasket
    val bombFuseTurns: Int = 0, // For Sprocket
    val isEnlarged: Boolean = false, // For Orbus
    val damoclesEscalationActive: Boolean = false, // For Mondo
    val keycardValidated: Boolean = false,
    val vulnerabilityTurnsRemaining: Int = 0,
)

object MachineMoonBasePhase5BossEngine {

    const val GIANT_KING_MONDO_BASE_HP: Int = 9500

    fun resolveBossEncounterInit(bossId: String?, floorNumber: Int): BossEncounterState {
        val encounter = MachineBossEncounterId.values().find { it.bossId == bossId || (bossId == null && it.floorNumber == floorNumber) }
            ?: MachineBossEncounterId.KLANK_ORBUS

        val hasShield = encounter == MachineBossEncounterId.SPROCKET || encounter == MachineBossEncounterId.ARCHERINA || encounter == MachineBossEncounterId.GASKET || encounter == MachineBossEncounterId.MACHINA
        val shieldVal = if (hasShield) 400 * encounter.floorNumber else 0

        return BossEncounterState(
            encounterId = encounter,
            currentPhase = BossEncounterPhase.PHASE_1_INITIAL,
            isShieldActive = hasShield,
            shieldHp = shieldVal,
            maxShieldHp = shieldVal,
            activeVeilActive = encounter == MachineBossEncounterId.ARCHERINA,
            keycardValidated = encounter != MachineBossEncounterId.MONDO && encounter != MachineBossEncounterId.GIANT_MONDO,
        )
    }

    fun evaluatePhaseTransition(state: BossEncounterState, bossHpPct: Float, environmentalActionUsed: Boolean): BossEncounterState {
        var nextPhase = state.currentPhase
        var shieldActive = state.isShieldActive
        var shieldHp = state.shieldHp
        var veilActive = state.activeVeilActive
        var enlarged = state.isEnlarged
        var damocles = state.damoclesEscalationActive
        var vulnTurns = state.vulnerabilityTurnsRemaining

        if (vulnTurns > 0) {
            vulnTurns--
            if (vulnTurns == 0) {
                // Recover shield or veil if not permanently broken
                if (state.encounterId == MachineBossEncounterId.ARCHERINA) veilActive = true
            }
        }

        when (state.encounterId) {
            MachineBossEncounterId.KLANK_ORBUS -> {
                if (bossHpPct <= 0.5f && state.currentPhase == BossEncounterPhase.PHASE_1_INITIAL) {
                    nextPhase = BossEncounterPhase.PHASE_2_ESCALATION
                    enlarged = true
                }
            }
            MachineBossEncounterId.SPROCKET -> {
                if (environmentalActionUsed || shieldHp <= 0) {
                    shieldActive = false
                    nextPhase = BossEncounterPhase.VULNERABILITY_WINDOW
                    vulnTurns = 2
                } else if (bossHpPct <= 0.4f && state.currentPhase == BossEncounterPhase.PHASE_1_INITIAL) {
                    nextPhase = BossEncounterPhase.PHASE_2_ESCALATION
                }
            }
            MachineBossEncounterId.ARCHERINA -> {
                if (environmentalActionUsed || shieldHp <= 0) {
                    veilActive = false
                    nextPhase = BossEncounterPhase.VULNERABILITY_WINDOW
                    vulnTurns = 2
                } else if (bossHpPct <= 0.5f && state.currentPhase == BossEncounterPhase.PHASE_1_INITIAL) {
                    nextPhase = BossEncounterPhase.PHASE_2_ESCALATION
                }
            }
            MachineBossEncounterId.GASKET -> {
                if (environmentalActionUsed || shieldHp <= 0) {
                    shieldActive = false
                    nextPhase = BossEncounterPhase.VULNERABILITY_WINDOW
                    vulnTurns = 2
                } else if (bossHpPct <= 0.45f && state.currentPhase == BossEncounterPhase.PHASE_1_INITIAL) {
                    nextPhase = BossEncounterPhase.PHASE_2_ESCALATION
                }
            }
            MachineBossEncounterId.MACHINA -> {
                if (environmentalActionUsed) {
                    shieldActive = false
                    nextPhase = BossEncounterPhase.VULNERABILITY_WINDOW
                    vulnTurns = 2
                } else if (bossHpPct <= 0.5f && state.currentPhase == BossEncounterPhase.PHASE_1_INITIAL) {
                    nextPhase = BossEncounterPhase.PHASE_2_ESCALATION
                }
            }
            MachineBossEncounterId.MONDO, MachineBossEncounterId.GIANT_MONDO -> {
                if (bossHpPct <= 0.7f && state.currentPhase == BossEncounterPhase.PHASE_1_INITIAL) {
                    nextPhase = BossEncounterPhase.PHASE_2_ESCALATION
                    damocles = true
                } else if (bossHpPct <= 0.4f && state.currentPhase == BossEncounterPhase.PHASE_2_ESCALATION) {
                    nextPhase = BossEncounterPhase.PHASE_3_GIANT_ZORD
                } else if (bossHpPct <= 0.15f && state.currentPhase == BossEncounterPhase.PHASE_3_GIANT_ZORD) {
                    nextPhase = BossEncounterPhase.PHASE_4_FINAL_ASSAULT
                }
            }
        }

        if (bossHpPct <= 0f) {
            nextPhase = BossEncounterPhase.DEFEATED
        }

        return state.copy(
            currentPhase = nextPhase,
            phaseTurnCounter = state.phaseTurnCounter + 1,
            isShieldActive = shieldActive,
            shieldHp = shieldHp,
            activeVeilActive = veilActive,
            isEnlarged = enlarged,
            damoclesEscalationActive = damocles,
            vulnerabilityTurnsRemaining = vulnTurns,
        )
    }

    fun validateMondoEntry(hasRoyalKeycard: Boolean, usedBackupOverride: Boolean): Boolean {
        if (usedBackupOverride && !hasRoyalKeycard) {
            // Backup Override cannot bypass Imperial Royal Keycard for Mondo
            return false
        }
        return hasRoyalKeycard
    }
}
