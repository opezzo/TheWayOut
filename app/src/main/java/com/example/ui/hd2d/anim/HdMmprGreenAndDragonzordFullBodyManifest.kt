package com.example.ui.hd2d.anim

import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Authoritative articulated full-body manifest for MMPR Green Ranger (Base & Metallic Mode)
 * and Dragonzord (`zord_dragonzord` sole Zord pilot), built from the approved Option B master
 * sprites with exact verified MD5 hashes, tightly packed grid dimensions, move-specific
 * per-frame choreography anchors, variable attack/recovery timing curves, decoupled VFX cues,
 * and hold-last-frame defeat states.
 *
 * Phase 3B ownership notes:
 * - Owns all 14 MMPR Green & MMPR Green Metallic sequences (including ENTRANCE & ROLL_CALL),
 *   removing dependency on HdExistingRangerParitySheets and generic HdRangerChoreoHelper overrides.
 * - Preserves existing approved frame counts (260 / 260 / 212) and PNG MD5 hashes untouched
 *   while Phase 3C target expansions (Combo 24-32f, Classic<->Metallic 32-40f, Defeat >=16f,
 *   Dragonzord count preservation) are tracked in [RangerAnimationIdentityRegistry.phase3CFrameTargets].
 */
object HdMmprGreenAndDragonzordFullBodyManifest {

    private const val DRAGONZORD_FLOOR_ALIGN_Y: Float = 238f / 256f

    val mmprGreenBasePackage: HdCharacterAnimPackage by lazy {
        buildMmprGreenPackage(isMetallicMode = false)
    }

    val mmprGreenMetallicPackage: HdCharacterAnimPackage by lazy {
        buildMmprGreenPackage(isMetallicMode = true)
    }

    private fun buildMmprGreenPackage(isMetallicMode: Boolean): HdCharacterAnimPackage {
        val entityId = if (isMetallicMode) "suit_mmpr_green_metallic" else "mmpr_green"
        val variantId = if (isMetallicMode) "metallic_emerald" else "classic"
        val displayName = if (isMetallicMode) "Metallic Emerald Armor MMPR Green" else "MMPR Green Ranger"
        val pivot = if (isMetallicMode) {
            HdPivotPoint(0.50f, 236f / 256f, 236f / 256f, 0.93f)
        } else {
            HdPivotPoint(0.50f, 236f / 256f, 236f / 256f, 1.0f)
        }
        val sourceDir = if (isMetallicMode) {
            "hd_anim_sources/suit_mmpr_green_metallic"
        } else {
            "hd_anim_sources/mmpr_green"
        }

        val idleCue = if (isMetallicMode) HdVfxCueType.RANGER_GRID_SPARK else HdVfxCueType.NONE
        val idleIntensity = if (isMetallicMode) 0.55f else 0f
        val battleIdleIntensity = if (isMetallicMode) 0.62f else 0f

        return HdCharacterAnimPackage(
            entityId = entityId,
            entityClass = HdEntityClass.RANGER,
            variantId = variantId,
            displayName = displayName,
            pivot = pivot,
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = sourceDir,
            sequences = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE.stateKey to seqRangerMeta(
                    stateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
                    displayName = if (isMetallicMode) "Metallic Emerald Guard Idle" else "Classic Dragon Guard Idle",
                    resId = if (isMetallicMode) R.drawable.hd_anim_mmpr_green_metallic_idle else R.drawable.hd_anim_mmpr_green_idle,
                    resName = if (isMetallicMode) "hd_anim_mmpr_green_metallic_idle" else "hd_anim_mmpr_green_idle",
                    md5 = if (isMetallicMode) "f969ab8f0e7418859436bc55c99797ec" else "6a84d731c5eb0f598375a74b0897b00c",
                    w = 1024, h = 1024, cols = 4, rows = 4, frameCount = 16,
                    fps = 16f, looping = true,
                    cue = idleCue,
                    cueStartFrame = if (isMetallicMode) 0 else -1,
                    cueEndFrame = if (isMetallicMode) 15 else -1,
                    intensity = idleIntensity,
                    anchorProvider = { p ->
                        (0.50f + 0.03f * sin(p * 2.0 * PI).toFloat()) to (0.48f - 0.02f * cos(p * 2.0 * PI).toFloat())
                    },
                ),
                HdRangerAnimState.BATTLE_IDLE.stateKey to seqRangerMeta(
                    stateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                    displayName = if (isMetallicMode) "Metallic Emerald Battle Stance" else "Dragon Martial Stance",
                    resId = if (isMetallicMode) R.drawable.hd_anim_mmpr_green_metallic_battle_idle else R.drawable.hd_anim_mmpr_green_battle_idle,
                    resName = if (isMetallicMode) "hd_anim_mmpr_green_metallic_battle_idle" else "hd_anim_mmpr_green_battle_idle",
                    md5 = if (isMetallicMode) "81f15003db8600436e314b61b57ba2f2" else "01a94bb0a54600176361ef32af12cb8f",
                    w = 1280, h = 1024, cols = 5, rows = 4, frameCount = 20,
                    fps = 20f, looping = true,
                    cue = idleCue,
                    cueStartFrame = if (isMetallicMode) 0 else -1,
                    cueEndFrame = if (isMetallicMode) 19 else -1,
                    intensity = battleIdleIntensity,
                    anchorProvider = { p ->
                        (0.51f + 0.04f * sin(p * 2.0 * PI).toFloat()) to (0.47f - 0.03f * cos(p * 2.0 * PI).toFloat())
                    },
                ),
                // Dragon Kick Flurry: strictly unarmed martial kicks (dagger holstered), no slash arc
                HdRangerAnimState.BASIC_GRID_ATTACK.stateKey to seqRangerMeta(
                    stateKey = HdRangerAnimState.BASIC_GRID_ATTACK.stateKey,
                    displayName = if (isMetallicMode) "Metallic Dragon Kick Flurry" else "Dragon Kick Flurry",
                    resId = if (isMetallicMode) R.drawable.hd_anim_mmpr_green_metallic_basic_attack else R.drawable.hd_anim_mmpr_green_basic_attack,
                    resName = if (isMetallicMode) "hd_anim_mmpr_green_metallic_basic_attack" else "hd_anim_mmpr_green_basic_attack",
                    md5 = if (isMetallicMode) "2f46bd7358526dacc52796748fcc3218" else "d09fd03e0c4212b2c81208a477d71b86",
                    w = 1280, h = 1024, cols = 5, rows = 4, frameCount = 20,
                    fps = 22f, looping = false,
                    nextState = HdRangerAnimState.BATTLE_IDLE.stateKey,
                    cue = HdVfxCueType.RANGER_IMPACT_FLASH,
                    cueStartFrame = 5, cueEndFrame = 15,
                    intensity = if (isMetallicMode) 0.96f else 0.86f,
                    cueProvider = { idx, _ ->
                        when (idx) {
                            in 4..6 -> HdVfxCueType.RANGER_GRID_SPARK
                            in 7..14 -> HdVfxCueType.RANGER_IMPACT_FLASH
                            15 -> HdVfxCueType.RANGER_GRID_SPARK
                            else -> HdVfxCueType.NONE
                        }
                    },
                    impactProvider = { idx, _ -> idx in 8..10 || idx in 12..13 },
                    durationProvider = { p, baseMs -> attackTimingCurve(p, baseMs) },
                    anchorProvider = { p ->
                        val kickArc = sin(p * PI).toFloat()
                        val whip = sin(p * 3.0 * PI).toFloat() * 0.04f
                        (0.42f + kickArc * 0.34f).coerceIn(0.40f, 0.80f) to
                            (0.56f - kickArc * 0.08f + whip).coerceIn(0.42f, 0.62f)
                    },
                ),
                // Dragon Dagger Crescent Slash: single-hand right grip diagonally across lead guard
                HdRangerAnimState.WEAPON_ATTACK.stateKey to seqRangerMeta(
                    stateKey = HdRangerAnimState.WEAPON_ATTACK.stateKey,
                    displayName = if (isMetallicMode) "Metallic Dragon Dagger Slash" else "Dragon Dagger Crescent Slash",
                    resId = if (isMetallicMode) R.drawable.hd_anim_mmpr_green_metallic_weapon_attack else R.drawable.hd_anim_mmpr_green_weapon_attack,
                    resName = if (isMetallicMode) "hd_anim_mmpr_green_metallic_weapon_attack" else "hd_anim_mmpr_green_weapon_attack",
                    md5 = if (isMetallicMode) "311cf4810be4a955d36459b97770d84d" else "065e2db41df61f74e744565e83286a08",
                    w = 1536, h = 1024, cols = 6, rows = 4, frameCount = 24,
                    fps = 24f, looping = false,
                    nextState = HdRangerAnimState.BATTLE_IDLE.stateKey,
                    cue = HdVfxCueType.RANGER_WEAPON_SLASH,
                    cueStartFrame = 6, cueEndFrame = 18,
                    intensity = if (isMetallicMode) 1.00f else 0.94f,
                    cueProvider = { idx, _ ->
                        when (idx) {
                            5 -> HdVfxCueType.RANGER_GRID_SPARK
                            in 6..15 -> HdVfxCueType.RANGER_WEAPON_SLASH
                            in 16..18 -> HdVfxCueType.RANGER_IMPACT_FLASH
                            else -> HdVfxCueType.NONE
                        }
                    },
                    impactProvider = { idx, _ -> idx in 11..13 },
                    durationProvider = { p, baseMs -> attackTimingCurve(p, baseMs) },
                    anchorProvider = { p ->
                        val swing = sin(p * PI).toFloat()
                        val x = (0.44f + swing * 0.30f + p * 0.08f).coerceIn(0.42f, 0.84f)
                        val y = (0.34f + p * 0.24f - swing * 0.04f).coerceIn(0.32f, 0.60f)
                        x to y
                    },
                ),
                // Dragon Dagger Melody: two-hand horizontal flute-blade posture at helmet mouthpiece line
                HdRangerAnimState.UNIQUE_ABILITY.stateKey to seqRangerMeta(
                    stateKey = HdRangerAnimState.UNIQUE_ABILITY.stateKey,
                    displayName = if (isMetallicMode) "Metallic Dragon Dagger Melody" else "Dragon Dagger Melody",
                    resId = if (isMetallicMode) R.drawable.hd_anim_mmpr_green_metallic_unique_ability else R.drawable.hd_anim_mmpr_green_unique_ability,
                    resName = if (isMetallicMode) "hd_anim_mmpr_green_metallic_unique_ability" else "hd_anim_mmpr_green_unique_ability",
                    md5 = if (isMetallicMode) "cf76626e3830a7e8e4997832ea2b8a55" else "18d959ae7bd7809ae4ff3ea09dd27116",
                    w = 1536, h = 1024, cols = 6, rows = 4, frameCount = 24,
                    fps = 20f, looping = false,
                    nextState = HdRangerAnimState.BATTLE_IDLE.stateKey,
                    cue = HdVfxCueType.RANGER_MELODY_WAVE,
                    cueStartFrame = 4, cueEndFrame = 19,
                    intensity = if (isMetallicMode) 1.00f else 0.96f,
                    cueProvider = { idx, _ ->
                        if (idx in 4..19) HdVfxCueType.RANGER_MELODY_WAVE else HdVfxCueType.NONE
                    },
                    impactProvider = { idx, _ -> idx in 10..13 },
                    durationProvider = { p, baseMs ->
                        when {
                            p < 0.20f -> (baseMs * 1.12f).roundToInt()
                            p in 0.25f..0.75f -> (baseMs * 0.94f).roundToInt()
                            else -> (baseMs * 1.08f).roundToInt()
                        }
                    },
                    anchorProvider = { p ->
                        val pulse = sin(p * 2.0 * PI).toFloat() * 0.03f
                        val sustain = sin(p * PI).toFloat()
                        (0.56f + sustain * 0.14f).coerceIn(0.54f, 0.74f) to
                            (0.41f + sustain * 0.03f + pulse).coerceIn(0.38f, 0.48f)
                    },
                ),
                // Emerald Dragon Resonance: overhead dagger summon into forward emerald surge arc
                HdRangerAnimState.ULTIMATE_ABILITY.stateKey to seqRangerMeta(
                    stateKey = HdRangerAnimState.ULTIMATE_ABILITY.stateKey,
                    displayName = if (isMetallicMode) "Metallic Emerald Dragon Resonance" else "Emerald Dragon Resonance",
                    resId = if (isMetallicMode) R.drawable.hd_anim_mmpr_green_metallic_ultimate else R.drawable.hd_anim_mmpr_green_ultimate,
                    resName = if (isMetallicMode) "hd_anim_mmpr_green_metallic_ultimate" else "hd_anim_mmpr_green_ultimate",
                    md5 = if (isMetallicMode) "6096405f549035f1fa7919a2ef8c7398" else "54ae9e57b6e0ca4787f10106b951d23f",
                    w = 2048, h = 1024, cols = 8, rows = 4, frameCount = 32,
                    fps = 20f, looping = false,
                    nextState = HdRangerAnimState.BATTLE_IDLE.stateKey,
                    cue = HdVfxCueType.RANGER_RESONANCE_SURGE,
                    cueStartFrame = 6, cueEndFrame = 27,
                    intensity = 1.00f,
                    cueProvider = { idx, _ ->
                        when (idx) {
                            in 6..23 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                            in 24..27 -> HdVfxCueType.RANGER_IMPACT_FLASH
                            else -> HdVfxCueType.NONE
                        }
                    },
                    impactProvider = { idx, _ -> idx in 15..19 },
                    durationProvider = { p, baseMs -> attackTimingCurve(p, baseMs) },
                    anchorProvider = { p ->
                        val arc = sin(p * PI).toFloat()
                        val x = (0.50f + p * 0.24f + arc * 0.08f).coerceIn(0.48f, 0.84f)
                        val y = (0.30f + p * 0.20f - arc * 0.04f).coerceIn(0.28f, 0.52f)
                        x to y
                    },
                ),
                HdRangerAnimState.HIT_REACTION.stateKey to seqRangerMeta(
                    stateKey = HdRangerAnimState.HIT_REACTION.stateKey,
                    displayName = if (isMetallicMode) "Metallic Armor Hit Stagger" else "Dragon Shield Hit Stagger",
                    resId = if (isMetallicMode) R.drawable.hd_anim_mmpr_green_metallic_hit else R.drawable.hd_anim_mmpr_green_hit,
                    resName = if (isMetallicMode) "hd_anim_mmpr_green_metallic_hit" else "hd_anim_mmpr_green_hit",
                    md5 = if (isMetallicMode) "3c06e1d2c6e4ac7b2a4dab5ff356eaec" else "b8bb900360fc026fc257da36a9431594",
                    w = 1024, h = 768, cols = 4, rows = 3, frameCount = 12,
                    fps = 20f, looping = false,
                    nextState = HdRangerAnimState.BATTLE_IDLE.stateKey,
                    cue = HdVfxCueType.RANGER_IMPACT_FLASH,
                    cueStartFrame = 1, cueEndFrame = 5,
                    intensity = if (isMetallicMode) 0.78f else 0.72f,
                    impactProvider = { idx, _ -> idx == 1 || idx == 2 },
                    anchorProvider = { p ->
                        (0.48f - 0.05f * sin(p * PI).toFloat()) to (0.48f + 0.03f * p)
                    },
                ),
                // Dragon Shield Transfer / Guard Block: strictly uses RANGER_MYSTIC_SHIELD_BLOCK (never RANGER_AEGIS_BARRIER)
                HdRangerAnimState.BLOCK_REACTION.stateKey to seqRangerMeta(
                    stateKey = HdRangerAnimState.BLOCK_REACTION.stateKey,
                    displayName = if (isMetallicMode) "Metallic Dragon Shield Block" else "Dragon Shield Guard Block",
                    resId = if (isMetallicMode) R.drawable.hd_anim_mmpr_green_metallic_block_reaction else R.drawable.hd_anim_mmpr_green_block_reaction,
                    resName = if (isMetallicMode) "hd_anim_mmpr_green_metallic_block_reaction" else "hd_anim_mmpr_green_block_reaction",
                    md5 = if (isMetallicMode) "c3965c66540359e9d09d0344f9c5ec0b" else "d208914fb3b7d4cc535b9e37cd371fca",
                    w = 1024, h = 768, cols = 4, rows = 3, frameCount = 12,
                    fps = 20f, looping = false,
                    nextState = HdRangerAnimState.BATTLE_IDLE.stateKey,
                    cue = HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK,
                    cueStartFrame = 2, cueEndFrame = 9,
                    intensity = if (isMetallicMode) 0.94f else 0.85f,
                    impactProvider = { idx, _ -> idx in 4..6 },
                    anchorProvider = { p ->
                        val brace = sin(p * PI).toFloat()
                        (0.58f + brace * 0.06f) to (0.48f - brace * 0.03f)
                    },
                ),
                // Combo Sequence: Phase 3C Batch 1 upgraded Classic MMPR Green to 32f (24-32f target); Metallic stays 20f until Batch 2
                HdRangerAnimState.COMBO_SEQUENCE.stateKey to seqRangerMeta(
                    stateKey = HdRangerAnimState.COMBO_SEQUENCE.stateKey,
                    displayName = if (isMetallicMode) "Metallic Dragon Combo Assault" else "Dragon Power Combo Assault",
                    resId = if (isMetallicMode) R.drawable.hd_anim_mmpr_green_metallic_combo_sequence else R.drawable.hd_anim_mmpr_green_combo_sequence,
                    resName = if (isMetallicMode) "hd_anim_mmpr_green_metallic_combo_sequence" else "hd_anim_mmpr_green_combo_sequence",
                    md5 = if (isMetallicMode) "7c998701d68c21751b655a3309003678" else "d12cd8e132a3d49ea94b8aef9332616c",
                    w = if (isMetallicMode) 1280 else 2048,
                    h = 1024,
                    cols = if (isMetallicMode) 5 else 8,
                    rows = 4,
                    frameCount = if (isMetallicMode) 20 else 32,
                    fps = 22f, looping = false,
                    nextState = HdRangerAnimState.BATTLE_IDLE.stateKey,
                    cue = HdVfxCueType.RANGER_WEAPON_SLASH,
                    cueStartFrame = if (isMetallicMode) 4 else 6,
                    cueEndFrame = if (isMetallicMode) 16 else 26,
                    intensity = if (isMetallicMode) 0.98f else 0.92f,
                    cueProvider = { idx, _ ->
                        if (isMetallicMode) {
                            when (idx) {
                                in 4..6 -> HdVfxCueType.RANGER_GRID_SPARK
                                in 7..12 -> HdVfxCueType.RANGER_WEAPON_SLASH
                                in 13..16 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                                else -> HdVfxCueType.NONE
                            }
                        } else {
                            when (idx) {
                                in 6..9 -> HdVfxCueType.RANGER_WEAPON_SLASH
                                in 13..15 -> HdVfxCueType.RANGER_GRID_SPARK
                                in 23..26 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                                else -> HdVfxCueType.NONE
                            }
                        }
                    },
                    impactProvider = { idx, _ ->
                        if (isMetallicMode) {
                            idx in 5..6 || idx in 9..10 || idx in 14..15
                        } else {
                            idx in 7..8 || idx in 14..15 || idx in 24..25
                        }
                    },
                    durationProvider = { p, baseMs -> attackTimingCurve(p, baseMs) },
                    anchorProvider = { p ->
                        val step = sin(p * PI).toFloat()
                        (0.48f + p * 0.28f) to (0.50f - step * 0.08f)
                    },
                ),
                HdRangerAnimState.VICTORY.stateKey to seqRangerMeta(
                    stateKey = HdRangerAnimState.VICTORY.stateKey,
                    displayName = if (isMetallicMode) "Metallic Emerald Victory Flourish" else "Dragon Dagger Victory Flourish",
                    resId = if (isMetallicMode) R.drawable.hd_anim_mmpr_green_metallic_victory else R.drawable.hd_anim_mmpr_green_victory,
                    resName = if (isMetallicMode) "hd_anim_mmpr_green_metallic_victory" else "hd_anim_mmpr_green_victory",
                    md5 = if (isMetallicMode) "b9a1741058a347123b22898e2451453c" else "8e0e49667727baebf89292aa6214e176",
                    w = 1536, h = 1024, cols = 6, rows = 4, frameCount = 24,
                    fps = 18f, looping = true,
                    cue = HdVfxCueType.RANGER_VICTORY_SHINE,
                    cueStartFrame = 6, cueEndFrame = 20,
                    intensity = if (isMetallicMode) 0.92f else 0.80f,
                    impactProvider = { _, _ -> false },
                    anchorProvider = { p ->
                        val flourish = sin(p * PI).toFloat()
                        (0.52f + flourish * 0.08f) to (0.44f - flourish * 0.06f)
                    },
                ),
                // Defeat: Phase 3C Batch 1 upgraded Classic MMPR Green to 20f (>= 16f target); Metallic stays 12f until Batch 2
                HdRangerAnimState.DEFEAT.stateKey to seqRangerMeta(
                    stateKey = HdRangerAnimState.DEFEAT.stateKey,
                    displayName = if (isMetallicMode) "Metallic Emerald Defeat Collapse" else "Dragon Power Defeat Collapse",
                    resId = if (isMetallicMode) R.drawable.hd_anim_mmpr_green_metallic_defeat else R.drawable.hd_anim_mmpr_green_defeat,
                    resName = if (isMetallicMode) "hd_anim_mmpr_green_metallic_defeat" else "hd_anim_mmpr_green_defeat",
                    md5 = if (isMetallicMode) "97c23bdb39b68e3b1e8c526b0a28afb4" else "666315eac2ccfa451b8e8c54634c0624",
                    w = if (isMetallicMode) 1024 else 1280,
                    h = if (isMetallicMode) 768 else 1024,
                    cols = if (isMetallicMode) 4 else 5,
                    rows = if (isMetallicMode) 3 else 4,
                    frameCount = if (isMetallicMode) 12 else 20,
                    fps = 16f, looping = false, holdLastFrame = true,
                    impactProvider = { _, _ -> false },
                    anchorProvider = { p -> 0.50f to (0.50f + p * 0.14f) },
                ),
                // Mode Transform: Phase 3C Batch 1 dedicated 32f forward (classic -> metallic) & 32f reverse (metallic -> classic) sheets
                HdRangerAnimState.MODE_TRANSFORM.stateKey to seqRangerMeta(
                    stateKey = HdRangerAnimState.MODE_TRANSFORM.stateKey,
                    displayName = if (isMetallicMode) {
                        "Metallic -> Classic Dragon Guard Restore"
                    } else {
                        "Classic -> Metallic Emerald Armor Ignition"
                    },
                    resId = if (isMetallicMode) {
                        R.drawable.hd_anim_mmpr_green_mode_transform_reverse
                    } else {
                        R.drawable.hd_anim_mmpr_green_mode_transform
                    },
                    resName = if (isMetallicMode) {
                        "hd_anim_mmpr_green_mode_transform_reverse"
                    } else {
                        "hd_anim_mmpr_green_mode_transform"
                    },
                    md5 = if (isMetallicMode) {
                        "d857cb43940a42c033505d9b3fba0c31"
                    } else {
                        "ab3a161467eff5552dd93675bf92928b"
                    },
                    w = 2048, h = 1024, cols = 8, rows = 4, frameCount = 32,
                    fps = 22f, looping = false,
                    nextState = HdRangerAnimState.BATTLE_IDLE.stateKey,
                    cue = HdVfxCueType.RANGER_MODE_TRANSFORM_FLASH,
                    cueStartFrame = if (isMetallicMode) 8 else 10,
                    cueEndFrame = if (isMetallicMode) 24 else 25,
                    intensity = 1.00f,
                    impactProvider = { idx, _ -> if (isMetallicMode) idx in 14..18 else idx in 16..20 },
                    anchorProvider = { p ->
                        val directionalPhase = if (isMetallicMode) 1f - p else p
                        (0.50f + 0.06f * sin(directionalPhase * 2.0 * PI).toFloat()) to
                            (0.50f - 0.10f * sin(directionalPhase * PI).toFloat())
                    },
                ),
                // Owned directly by manifest (previously injected via HdExistingRangerParitySheets)
                HdRangerAnimState.ENTRANCE.stateKey to seqRangerMeta(
                    stateKey = HdRangerAnimState.ENTRANCE.stateKey,
                    displayName = if (isMetallicMode) "Metallic Armor Shimmer Entrance" else "Dragon Shield Acrobatic Entrance",
                    resId = if (isMetallicMode) R.drawable.hd_anim_mmpr_green_metallic_entrance else R.drawable.hd_anim_mmpr_green_entrance,
                    resName = if (isMetallicMode) "hd_anim_mmpr_green_metallic_entrance" else "hd_anim_mmpr_green_entrance",
                    md5 = if (isMetallicMode) "e8f228a2f7a6c41c57dbfe76c48f74b2" else "a61a8b03242fc686db2dabc50a176c27",
                    w = 1024, h = 1024, cols = 4, rows = 4, frameCount = 16,
                    fps = 18f, looping = false,
                    nextState = HdRangerAnimState.BATTLE_IDLE.stateKey,
                    cue = if (isMetallicMode) HdVfxCueType.RANGER_RESONANCE_SURGE else HdVfxCueType.RANGER_GRID_SPARK,
                    cueStartFrame = 3, cueEndFrame = 12,
                    intensity = if (isMetallicMode) 0.90f else 0.80f,
                    impactProvider = { idx, _ -> idx in 9..11 },
                    durationProvider = { p, baseMs -> if (p < 0.55f) (baseMs * 0.90f).roundToInt() else (baseMs * 1.12f).roundToInt() },
                    anchorProvider = { p ->
                        val arc = sin(p * PI).toFloat()
                        (0.44f + p * 0.12f) to (0.64f - arc * 0.16f)
                    },
                ),
                HdRangerAnimState.ROLL_CALL.stateKey to seqRangerMeta(
                    stateKey = HdRangerAnimState.ROLL_CALL.stateKey,
                    displayName = if (isMetallicMode) "Metallic Armor! Green Ranger Roll Call" else "Dragonzord! Green Ranger Roll Call",
                    resId = if (isMetallicMode) R.drawable.hd_anim_mmpr_green_metallic_roll_call else R.drawable.hd_anim_mmpr_green_roll_call,
                    resName = if (isMetallicMode) "hd_anim_mmpr_green_metallic_roll_call" else "hd_anim_mmpr_green_roll_call",
                    md5 = if (isMetallicMode) "9bc5cff2c6f2d04e3a88c9b1fd15a283" else "189ae5a2d3bc03c72a43ad563ae94bae",
                    w = 1024, h = 1024, cols = 4, rows = 4, frameCount = 16,
                    fps = 14f, looping = false, holdLastFrame = true,
                    cue = HdVfxCueType.RANGER_VICTORY_SHINE,
                    cueStartFrame = 5, cueEndFrame = 14,
                    intensity = if (isMetallicMode) 0.95f else 0.88f,
                    impactProvider = { _, _ -> false },
                    durationProvider = { p, baseMs -> if (p in 0.25f..0.60f) (baseMs * 0.82f).roundToInt() else (baseMs * 1.10f).roundToInt() },
                    anchorProvider = { p ->
                        val salute = sin(p * PI).toFloat()
                        (0.52f + salute * 0.10f) to (0.38f - salute * 0.08f)
                    },
                ),
            ),
        )
    }

    val dragonzordPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "zord_dragonzord",
            entityClass = HdEntityClass.ZORD,
            variantId = "standard",
            displayName = "Dragonzord",
            pivot = HdPivotPoint(0.50f, DRAGONZORD_FLOOR_ALIGN_Y, DRAGONZORD_FLOOR_ALIGN_Y, 1.18f),
            defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/zord_dragonzord",
            sequences = linkedMapOf(
                // Idle, Battle Stance, Movement Walk, Defeat carry zero attack-impact flags or inappropriate attack VFX cues
                HdZordAnimState.IDLE_MECHANICAL.stateKey to seqZordMeta(
                    stateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
                    displayName = "Mechanical Sea-Dragon Idle",
                    resId = R.drawable.hd_anim_zord_dragonzord_idle,
                    resName = "hd_anim_zord_dragonzord_idle",
                    md5 = "5376f45d936e5dbefa7c32de59d09a83",
                    w = 1024, h = 1024, cols = 4, rows = 4, frameCount = 16,
                    fps = 13f, looping = true,
                    vfxCue = HdVfxCueType.NONE,
                    cueStartFrame = -1, cueEndFrame = -1,
                    impactStartFrame = -1, impactEndFrame = -1,
                    intensity = 0f,
                    anchorProvider = { _ -> 0.50f to 0.46f },
                ),
                HdZordAnimState.BATTLE_STANCE.stateKey to seqZordMeta(
                    stateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                    displayName = "Combat Ready & Chest Core Pulse",
                    resId = R.drawable.hd_anim_zord_dragonzord_battle_stance,
                    resName = "hd_anim_zord_dragonzord_battle_stance",
                    md5 = "dcdddb4a2d1972d99c8654679defeb2e",
                    w = 1024, h = 1024, cols = 4, rows = 4, frameCount = 16,
                    fps = 15f, looping = true,
                    vfxCue = HdVfxCueType.NONE,
                    cueStartFrame = -1, cueEndFrame = -1,
                    impactStartFrame = -1, impactEndFrame = -1,
                    intensity = 0f,
                    anchorProvider = { _ -> 0.50f to 0.48f },
                ),
                HdZordAnimState.MOVEMENT_WALK.stateKey to seqZordMeta(
                    stateKey = HdZordAnimState.MOVEMENT_WALK.stateKey,
                    displayName = "Heavy Kaiju Advance Walk",
                    resId = R.drawable.hd_anim_zord_dragonzord_walk,
                    resName = "hd_anim_zord_dragonzord_walk",
                    md5 = "5e04c87bcb53e647709f90a8e455b545",
                    w = 1280, h = 1024, cols = 5, rows = 4, frameCount = 20,
                    fps = 14f, looping = true,
                    vfxCue = HdVfxCueType.NONE,
                    cueStartFrame = -1, cueEndFrame = -1,
                    impactStartFrame = -1, impactEndFrame = -1,
                    intensity = 0f,
                    anchorProvider = { _ -> 0.50f to DRAGONZORD_FLOOR_ALIGN_Y },
                ),
                HdZordAnimState.BASIC_ATTACK.stateKey to seqZordMeta(
                    stateKey = HdZordAnimState.BASIC_ATTACK.stateKey,
                    displayName = "Finger Missile Barrage",
                    resId = R.drawable.hd_anim_zord_dragonzord_basic_attack,
                    resName = "hd_anim_zord_dragonzord_basic_attack",
                    md5 = "efbfe0d64ecb36cd0e7a4cd66312fd5f",
                    w = 1280, h = 1024, cols = 5, rows = 4, frameCount = 20,
                    fps = 18f, looping = false,
                    vfxCue = HdVfxCueType.ZORD_ATTACK_FLASH,
                    cueStartFrame = 4, cueEndFrame = 15,
                    impactStartFrame = 6, impactEndFrame = 11,
                    nextState = HdZordAnimState.BATTLE_STANCE.stateKey,
                    intensity = 0.96f,
                    anchorProvider = { p ->
                        val thrust = sin(p * PI).toFloat()
                        (0.70f + thrust * 0.16f).coerceIn(0.68f, 0.88f) to (0.50f - thrust * 0.05f)
                    },
                ),
                HdZordAnimState.TAIL_ATTACK.stateKey to seqZordMeta(
                    stateKey = HdZordAnimState.TAIL_ATTACK.stateKey,
                    displayName = "Heavy Emerald Tail Sweep",
                    resId = R.drawable.hd_anim_zord_dragonzord_tail_attack,
                    resName = "hd_anim_zord_dragonzord_tail_attack",
                    md5 = "0d9f62b5b57d277a1794be918a9251b2",
                    w = 1536, h = 1024, cols = 6, rows = 4, frameCount = 24,
                    fps = 18f, looping = false,
                    vfxCue = HdVfxCueType.ZORD_TAIL_SWEEP,
                    cueStartFrame = 5, cueEndFrame = 18,
                    impactStartFrame = 9, impactEndFrame = 14,
                    nextState = HdZordAnimState.BATTLE_STANCE.stateKey,
                    intensity = 0.96f,
                    anchorProvider = { p ->
                        val sweep = sin(p * PI).toFloat()
                        (0.60f + p * 0.24f).coerceIn(0.58f, 0.86f) to (0.62f - sweep * 0.08f)
                    },
                ),
                HdZordAnimState.DRILL_ATTACK.stateKey to seqZordMeta(
                    stateKey = HdZordAnimState.DRILL_ATTACK.stateKey,
                    displayName = "Spinning Drill Tail Thrust",
                    resId = R.drawable.hd_anim_zord_dragonzord_drill_attack,
                    resName = "hd_anim_zord_dragonzord_drill_attack",
                    md5 = "4ab9cf539b2c9a2f5f7b6772be2cebbd",
                    w = 1536, h = 1024, cols = 6, rows = 4, frameCount = 24,
                    fps = 20f, looping = false,
                    vfxCue = HdVfxCueType.ZORD_DRILL_IMPACT,
                    cueStartFrame = 5, cueEndFrame = 18,
                    impactStartFrame = 9, impactEndFrame = 15,
                    nextState = HdZordAnimState.BATTLE_STANCE.stateKey,
                    intensity = 1.00f,
                    anchorProvider = { p ->
                        val lunge = sin(p * PI).toFloat()
                        (0.66f + lunge * 0.22f).coerceIn(0.64f, 0.90f) to (0.56f - lunge * 0.03f)
                    },
                ),
                HdZordAnimState.SPECIAL_ATTACK.stateKey to seqZordMeta(
                    stateKey = HdZordAnimState.SPECIAL_ATTACK.stateKey,
                    displayName = "Concentrated Emerald Orb Burst",
                    resId = R.drawable.hd_anim_zord_dragonzord_special_attack,
                    resName = "hd_anim_zord_dragonzord_special_attack",
                    md5 = "932285a792fbc24b310618cfdd028ffe",
                    w = 2048, h = 1024, cols = 8, rows = 4, frameCount = 32,
                    fps = 18f, looping = false,
                    vfxCue = HdVfxCueType.ZORD_SPECIAL_FINISHER,
                    cueStartFrame = 6, cueEndFrame = 25,
                    impactStartFrame = 12, impactEndFrame = 20,
                    nextState = HdZordAnimState.BATTLE_STANCE.stateKey,
                    intensity = 1.00f,
                    anchorProvider = { p ->
                        val beam = sin(p * PI).toFloat()
                        (0.58f + p * 0.22f + beam * 0.06f).coerceIn(0.56f, 0.86f) to (0.48f - beam * 0.02f)
                    },
                ),
                HdZordAnimState.HIT_REACTION.stateKey to seqZordMeta(
                    stateKey = HdZordAnimState.HIT_REACTION.stateKey,
                    displayName = "Armored Chassis Recoil",
                    resId = R.drawable.hd_anim_zord_dragonzord_hit,
                    resName = "hd_anim_zord_dragonzord_hit",
                    md5 = "f448a3f3b1b457c71606e5d59d4c6c44",
                    w = 1024, h = 1024, cols = 4, rows = 4, frameCount = 16,
                    fps = 18f, looping = false,
                    vfxCue = HdVfxCueType.ZORD_MECHANICAL_IMPACT,
                    cueStartFrame = 1, cueEndFrame = 6,
                    impactStartFrame = -1, impactEndFrame = -1,
                    nextState = HdZordAnimState.BATTLE_STANCE.stateKey,
                    intensity = 0.75f,
                    anchorProvider = { p ->
                        (0.52f - 0.04f * sin(p * PI).toFloat()) to 0.48f
                    },
                ),
                HdZordAnimState.VICTORY.stateKey to seqZordMeta(
                    stateKey = HdZordAnimState.VICTORY.stateKey,
                    displayName = "Taunt & Dragon Roar (Arms Raised)",
                    resId = R.drawable.hd_anim_zord_dragonzord_victory,
                    resName = "hd_anim_zord_dragonzord_victory",
                    md5 = "4794a7de382b55465024ddb0cb49275f",
                    w = 1536, h = 1024, cols = 6, rows = 4, frameCount = 24,
                    fps = 16f, looping = true,
                    vfxCue = HdVfxCueType.ZORD_ENERGY_PULSE,
                    cueStartFrame = 6, cueEndFrame = 19,
                    impactStartFrame = -1, impactEndFrame = -1,
                    intensity = 0.88f,
                    anchorProvider = { p ->
                        val roar = sin(p * PI).toFloat()
                        0.54f to (0.44f - roar * 0.05f)
                    },
                ),
                HdZordAnimState.DEFEAT_SHUTDOWN.stateKey to seqZordMeta(
                    stateKey = HdZordAnimState.DEFEAT_SHUTDOWN.stateKey,
                    displayName = "Reactor Power-Down Collapse",
                    resId = R.drawable.hd_anim_zord_dragonzord_defeat,
                    resName = "hd_anim_zord_dragonzord_defeat",
                    md5 = "8481bc7ab8c316b9c13ee2204d8792fa",
                    w = 1280, h = 1024, cols = 5, rows = 4, frameCount = 20,
                    fps = 14f, looping = false, holdLastFrame = true,
                    vfxCue = HdVfxCueType.NONE,
                    cueStartFrame = -1, cueEndFrame = -1,
                    impactStartFrame = -1, impactEndFrame = -1,
                    intensity = 0f,
                    anchorProvider = { _ -> 0.50f to DRAGONZORD_FLOOR_ALIGN_Y },
                ),
            ),
        )
    }

    private fun attackTimingCurve(p: Float, baseMs: Int): Int = when {
        p < 0.20f -> (baseMs * 1.15f).roundToInt() // preparation & anticipation coil
        p < 0.36f -> (baseMs * 0.86f).roundToInt() // explosive launch snap
        p < 0.64f -> (baseMs * 0.82f).roundToInt() // active strike / discharge peak
        p < 0.82f -> (baseMs * 1.00f).roundToInt() // follow-through carry
        else -> (baseMs * 1.18f).roundToInt() // grounded recovery settle
    }

    private fun seqRangerMeta(
        stateKey: String,
        displayName: String,
        resId: Int,
        resName: String,
        md5: String,
        w: Int,
        h: Int,
        cols: Int,
        rows: Int,
        frameCount: Int,
        fps: Float,
        looping: Boolean,
        holdLastFrame: Boolean = false,
        nextState: String? = null,
        cue: HdVfxCueType = HdVfxCueType.NONE,
        cueStartFrame: Int = -1,
        cueEndFrame: Int = -1,
        intensity: Float = 0f,
        cueProvider: ((idx: Int, frameCount: Int) -> HdVfxCueType)? = null,
        impactProvider: ((idx: Int, frameCount: Int) -> Boolean)? = null,
        durationProvider: ((p: Float, baseMs: Int) -> Int)? = null,
        anchorProvider: ((p: Float) -> Pair<Float, Float>)? = null,
    ): HdAnimSequenceMeta {
        val baseMs = (1000f / fps).roundToInt()
        return HdAnimSequenceMeta(
            stateKey = stateKey,
            displayName = displayName,
            atlas = HdAtlasSheetMeta(
                drawableRes = resId,
                resourceName = resName,
                md5Hash = md5,
                atlasWidthPx = w,
                atlasHeightPx = h,
                cellWidthPx = w / cols,
                cellHeightPx = h / rows,
                columns = cols,
                rows = rows,
                frameCount = frameCount,
            ),
            nominalFps = fps,
            looping = looping,
            holdLastFrame = holdLastFrame,
            nextStateKey = nextState,
            weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
            frames = List(frameCount) { idx ->
                val p = if (frameCount <= 1) 0.5f else idx.toFloat() / (frameCount - 1).toFloat()
                val resolvedCue = cueProvider?.invoke(idx, frameCount)
                    ?: if (cue != HdVfxCueType.NONE && idx in cueStartFrame..cueEndFrame) cue else HdVfxCueType.NONE
                val activeCue = resolvedCue != HdVfxCueType.NONE
                val peakFrame = if (cueStartFrame >= 0 && cueEndFrame >= cueStartFrame) (cueStartFrame + cueEndFrame) / 2 else -1
                val isImpact = impactProvider?.invoke(idx, frameCount)
                    ?: (activeCue && peakFrame >= 0 && (idx == peakFrame || idx == peakFrame + 1))
                val (ax, ay) = anchorProvider?.invoke(p) ?: (0.50f to 0.48f)
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = durationProvider?.invoke(p, baseMs) ?: baseMs,
                    vfxCue = resolvedCue,
                    vfxAnchorX = ax,
                    vfxAnchorY = ay,
                    vfxIntensity = if (activeCue) intensity else 0f,
                    isImpactFrame = isImpact,
                )
            },
        )
    }

    private fun seqZordMeta(
        stateKey: String,
        displayName: String,
        resId: Int,
        resName: String,
        md5: String,
        w: Int,
        h: Int,
        cols: Int,
        rows: Int,
        frameCount: Int,
        fps: Float,
        looping: Boolean,
        vfxCue: HdVfxCueType,
        cueStartFrame: Int,
        cueEndFrame: Int,
        impactStartFrame: Int,
        impactEndFrame: Int,
        holdLastFrame: Boolean = false,
        nextState: String? = null,
        intensity: Float = 0.85f,
        anchorProvider: (p: Float) -> Pair<Float, Float>,
    ): HdAnimSequenceMeta =
        HdAnimSequenceMeta(
            stateKey = stateKey,
            displayName = displayName,
            atlas = HdAtlasSheetMeta(
                drawableRes = resId,
                resourceName = resName,
                md5Hash = md5,
                atlasWidthPx = w,
                atlasHeightPx = h,
                cellWidthPx = w / cols,
                cellHeightPx = h / rows,
                columns = cols,
                rows = rows,
                frameCount = frameCount,
            ),
            nominalFps = fps,
            looping = looping,
            holdLastFrame = holdLastFrame,
            nextStateKey = nextState,
            weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
            frames = List(frameCount) { idx ->
                val p = if (frameCount <= 1) 0.5f else idx.toFloat() / (frameCount - 1).toFloat()
                val activeCue = vfxCue != HdVfxCueType.NONE && cueStartFrame >= 0 && idx in cueStartFrame..cueEndFrame
                val isImpact = impactStartFrame >= 0 && idx in impactStartFrame..impactEndFrame
                val (ax, ay) = anchorProvider(p)
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = (1000f / fps).roundToInt(),
                    vfxCue = if (activeCue) vfxCue else HdVfxCueType.NONE,
                    vfxAnchorX = ax,
                    vfxAnchorY = ay,
                    vfxIntensity = if (activeCue) intensity else 0f,
                    isImpactFrame = isImpact,
                )
            },
        )
}
