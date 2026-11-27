package com.example.ui.hd2d.anim

import com.example.R
import com.example.combat.VfxKind
import com.example.model.ZordAttackType
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.RangerAnimCategory
import java.util.concurrent.ConcurrentHashMap

/**
 * Authoritative registry for the HD Sprite-Sheet Animation Framework.
 *
 * APPROVED PRODUCTION SUBJECTS:
 *   1. MMPR Green Ranger (`mmpr_green` — base classic suit only; 9 approved sequences, 116 frames)
 *   2. Dragonzord (`zord_dragonzord` — base TV-canon mechanical dinosaur only; 10 approved sequences, 120 frames)
 *
 * All other Rangers, Zords, Megazords, Enemies, Bosses, and alternate suit forms remain untouched
 * and continue using their existing approved rendering pipelines automatically.
 *
 * Supports drop-in runtime package replacement via [registerRuntimeOverride] so future characters
 * or updated sprite sheets can be swapped without modifying gameplay systems.
 */
object HdSpriteAnimationRegistry {
    const val PROTOTYPE_RANGER_ID = "mmpr_green"
    const val PROTOTYPE_ZORD_ID = "zord_dragonzord"

    private const val CELL_PX = 256

    private val runtimeOverrides = ConcurrentHashMap<String, HdCharacterAnimPackage>()

    /**
     * Exact MMPR Green Ranger (`mmpr_green`, classic Dragon Shield suit) HD animation package.
     * Preserves original Art Bible helmet, gold Dragon Shield, diamond costume, white gloves/boots,
     * and Dragon Dagger across all 9 required sequences.
     */
    val mmprGreenPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = PROTOTYPE_RANGER_ID,
        entityClass = HdEntityClass.RANGER,
        variantId = "classic",
        displayName = "MMPR Green Ranger",
        pivot = HdPivotPoint(
            normalizedX = 0.50f,
            normalizedY = 236f / 256f, // Ground-pinned boot line (exact y = 236/256)
            groundAlignY = 236f / 256f,
            referenceScale = 1.08f,
        ),
        defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
        defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        sourceMastersDirectory = "hd_anim_sources/mmpr_green",
        sequences = linkedMapOf(
            // 1. Standard Idle — 8 frames (target 6–10)
            HdRangerAnimState.STANDARD_IDLE.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
                displayName = "Standard Idle",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_idle,
                    resourceName = "hd_anim_mmpr_green_idle",
                    md5Hash = "1112983e0b6f66ccf50f4292dff163af",
                    atlasWidthPx = 1024,
                    atlasHeightPx = 512,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 4,
                    rows = 2,
                    frameCount = 8,
                ),
                nominalFps = 8f,
                frames = uniformFrames(8, 125),
                looping = true,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = rangerInterruptibleTransitions(),
            ),
            // 2. Battle-Ready Idle — 10 frames (target 8–12)
            HdRangerAnimState.BATTLE_IDLE.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                displayName = "Battle-Ready Idle",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_battle_idle,
                    resourceName = "hd_anim_mmpr_green_battle_idle",
                    md5Hash = "ad837848a8995358f1aa77c1fc5f0958",
                    atlasWidthPx = 1280,
                    atlasHeightPx = 512,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 5,
                    rows = 2,
                    frameCount = 10,
                ),
                nominalFps = 11f,
                frames = List(10) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx == 0 || idx == 5) 105 else 85,
                        vfxCue = if (idx == 4 || idx == 9) HdVfxCueType.RANGER_GRID_SPARK else HdVfxCueType.NONE,
                        vfxAnchorX = 0.28f,
                        vfxAnchorY = 0.44f,
                        vfxIntensity = if (idx == 4 || idx == 9) 0.42f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = rangerInterruptibleTransitions(),
            ),
            // 3. Basic Grid Power Attack (Dragon Kick Flurry) — 12 frames (target 10–16)
            HdRangerAnimState.BASIC_GRID_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.BASIC_GRID_ATTACK.stateKey,
                displayName = "Dragon Kick Flurry",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_basic_attack,
                    resourceName = "hd_anim_mmpr_green_basic_attack",
                    md5Hash = "851a8e0766e771810717b1176be690b5",
                    atlasWidthPx = 1024,
                    atlasHeightPx = 768,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 4,
                    rows = 3,
                    frameCount = 12,
                ),
                nominalFps = 15f,
                frames = listOf(
                    HdAnimFrameMeta(0, 75),
                    HdAnimFrameMeta(1, 80),
                    HdAnimFrameMeta(2, 60),
                    HdAnimFrameMeta(3, 55, HdVfxCueType.RANGER_GRID_SPARK, 0.72f, 0.56f, 0.55f),
                    HdAnimFrameMeta(4, 55, HdVfxCueType.RANGER_GRID_SPARK, 0.78f, 0.52f, 0.85f),
                    HdAnimFrameMeta(5, 75, HdVfxCueType.RANGER_IMPACT_FLASH, 0.82f, 0.48f, 1.00f, isImpactFrame = true),
                    HdAnimFrameMeta(6, 70, HdVfxCueType.RANGER_GRID_SPARK, 0.80f, 0.50f, 0.85f, isImpactFrame = true),
                    HdAnimFrameMeta(7, 65, HdVfxCueType.RANGER_GRID_SPARK, 0.76f, 0.54f, 0.55f),
                    HdAnimFrameMeta(8, 65),
                    HdAnimFrameMeta(9, 70),
                    HdAnimFrameMeta(10, 75),
                    HdAnimFrameMeta(11, 80),
                ),
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = listOf(
                    HdAnimTransitionRule(HdRangerAnimState.HIT_REACTION.stateKey, true, 0f),
                    HdAnimTransitionRule(HdRangerAnimState.DEFEAT.stateKey, true, 0f),
                    HdAnimTransitionRule(HdRangerAnimState.BATTLE_IDLE.stateKey, true, 0.85f),
                ),
            ),
            // 4. Dragon Dagger Attack — 16 frames (target 12–20)
            HdRangerAnimState.WEAPON_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.WEAPON_ATTACK.stateKey,
                displayName = "Dragon Dagger Strike",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_weapon_attack,
                    resourceName = "hd_anim_mmpr_green_weapon_attack",
                    md5Hash = "3ab7afc4061cad6f361928ca153749e2",
                    atlasWidthPx = 1024,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 4,
                    rows = 4,
                    frameCount = 16,
                ),
                nominalFps = 16f,
                frames = List(16) { idx ->
                    val dur = when (idx) {
                        in 0..2 -> 70
                        in 5..8 -> 55
                        else -> 65
                    }
                    val cue = when (idx) {
                        in 4..10 -> HdVfxCueType.RANGER_WEAPON_SLASH
                        else -> HdVfxCueType.NONE
                    }
                    val intensity = when (idx) {
                        6, 7 -> 1.0f
                        5, 8 -> 0.80f
                        4, 9, 10 -> 0.48f
                        else -> 0f
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.78f,
                        vfxAnchorY = 0.40f,
                        vfxIntensity = intensity,
                        isImpactFrame = idx == 6 || idx == 7,
                    )
                },
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = listOf(
                    HdAnimTransitionRule(HdRangerAnimState.HIT_REACTION.stateKey, true, 0f),
                    HdAnimTransitionRule(HdRangerAnimState.DEFEAT.stateKey, true, 0f),
                    HdAnimTransitionRule(HdRangerAnimState.BATTLE_IDLE.stateKey, true, 0.85f),
                ),
            ),
            // 5. Unique Ability (Dragon Dagger Melody) — 18 frames (target 16–24)
            HdRangerAnimState.UNIQUE_ABILITY.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.UNIQUE_ABILITY.stateKey,
                displayName = "Dragon Dagger Melody",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_unique_ability,
                    resourceName = "hd_anim_mmpr_green_unique_ability",
                    md5Hash = "7e1cbed70bcee5f121039f16a8e72931",
                    atlasWidthPx = 1536,
                    atlasHeightPx = 768,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 6,
                    rows = 3,
                    frameCount = 18,
                ),
                nominalFps = 14f,
                frames = List(18) { idx ->
                    val dur = when (idx) {
                        in 3..12 -> 75
                        in 13..15 -> 65
                        else -> 70
                    }
                    val cue = when {
                        idx in 3..13 -> HdVfxCueType.RANGER_MELODY_WAVE
                        idx in 14..15 -> HdVfxCueType.RANGER_WEAPON_SLASH
                        else -> HdVfxCueType.NONE
                    }
                    val intensity = when {
                        idx in 5..11 -> 0.95f
                        idx in 3..4 || idx in 12..15 -> 0.55f
                        else -> 0f
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.66f,
                        vfxAnchorY = 0.42f,
                        vfxIntensity = intensity,
                        isImpactFrame = idx == 8 || idx == 11,
                    )
                },
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = listOf(
                    HdAnimTransitionRule(HdRangerAnimState.HIT_REACTION.stateKey, true, 0f),
                    HdAnimTransitionRule(HdRangerAnimState.DEFEAT.stateKey, true, 0f),
                    HdAnimTransitionRule(HdRangerAnimState.BATTLE_IDLE.stateKey, true, 0.85f),
                ),
            ),
            // 6. Ultimate Ability (Emerald Dragon Resonance) — 24 frames (target 24–36)
            HdRangerAnimState.ULTIMATE_ABILITY.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.ULTIMATE_ABILITY.stateKey,
                displayName = "Emerald Dragon Resonance",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_ultimate,
                    resourceName = "hd_anim_mmpr_green_ultimate",
                    md5Hash = "084d8b5e1654ed09d9e6ecc127d27d72",
                    atlasWidthPx = 1536,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 6,
                    rows = 4,
                    frameCount = 24,
                ),
                nominalFps = 16f,
                frames = List(24) { idx ->
                    val dur = when (idx) {
                        in 0..3 -> 70
                        in 4..11 -> 65
                        in 12..18 -> 55
                        in 19..21 -> 60
                        else -> 75
                    }
                    val cue = when (idx) {
                        in 4..11 -> HdVfxCueType.RANGER_MELODY_WAVE
                        in 12..21 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                        else -> HdVfxCueType.NONE
                    }
                    val intensity = when (idx) {
                        in 13..19 -> 1.0f
                        in 6..12, 20, 21 -> 0.78f
                        4, 5 -> 0.45f
                        else -> 0f
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = if (idx <= 11) 0.62f else 0.78f,
                        vfxAnchorY = if (idx <= 11) 0.44f else 0.46f,
                        vfxIntensity = intensity,
                        isImpactFrame = idx == 14 || idx == 15 || idx == 19,
                    )
                },
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = listOf(
                    HdAnimTransitionRule(HdRangerAnimState.DEFEAT.stateKey, true, 0f),
                    HdAnimTransitionRule(HdRangerAnimState.BATTLE_IDLE.stateKey, true, 0.90f),
                ),
            ),
            // 7. Hit Reaction — 6 frames (target 5–8)
            HdRangerAnimState.HIT_REACTION.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.HIT_REACTION.stateKey,
                displayName = "Hit Reaction",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_hit,
                    resourceName = "hd_anim_mmpr_green_hit",
                    md5Hash = "bad9ddb25e490cc521d889f6ac228d50",
                    atlasWidthPx = 768,
                    atlasHeightPx = 512,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 3,
                    rows = 2,
                    frameCount = 6,
                ),
                nominalFps = 14f,
                frames = listOf(
                    HdAnimFrameMeta(0, 65, HdVfxCueType.RANGER_IMPACT_FLASH, 0.50f, 0.48f, 1.0f, isImpactFrame = true),
                    HdAnimFrameMeta(1, 80, HdVfxCueType.RANGER_IMPACT_FLASH, 0.48f, 0.50f, 0.7f),
                    HdAnimFrameMeta(2, 85),
                    HdAnimFrameMeta(3, 75),
                    HdAnimFrameMeta(4, 70),
                    HdAnimFrameMeta(5, 70),
                ),
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = rangerInterruptibleTransitions(),
            ),
            // 8. Victory Animation — 12 frames (target 10–16)
            HdRangerAnimState.VICTORY.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.VICTORY.stateKey,
                displayName = "Victory Salute",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_victory,
                    resourceName = "hd_anim_mmpr_green_victory",
                    md5Hash = "8dda7659d3437c5f61f8cbfc2ff235f6",
                    atlasWidthPx = 1024,
                    atlasHeightPx = 768,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 4,
                    rows = 3,
                    frameCount = 12,
                ),
                nominalFps = 10f,
                frames = List(12) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx >= 5) 110 else 85,
                        vfxCue = if (idx in 4..10) HdVfxCueType.RANGER_VICTORY_SHINE else HdVfxCueType.NONE,
                        vfxAnchorX = 0.30f,
                        vfxAnchorY = 0.24f,
                        vfxIntensity = if (idx in 5..9) 0.90f else if (idx == 4 || idx == 10) 0.50f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = listOf(
                    HdAnimTransitionRule(HdRangerAnimState.STANDARD_IDLE.stateKey, true, 0f),
                ),
            ),
            // 9. Defeat Animation — 10 frames (target 8–14)
            HdRangerAnimState.DEFEAT.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.DEFEAT.stateKey,
                displayName = "Defeat",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_defeat,
                    resourceName = "hd_anim_mmpr_green_defeat",
                    md5Hash = "b549be1673fdee2134384534cc9540a6",
                    atlasWidthPx = 1280,
                    atlasHeightPx = 512,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 5,
                    rows = 2,
                    frameCount = 10,
                ),
                nominalFps = 10f,
                frames = List(10) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx <= 2) 80 else 115,
                        vfxCue = if (idx == 0) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE,
                        vfxAnchorX = 0.50f,
                        vfxAnchorY = 0.52f,
                        vfxIntensity = if (idx == 0) 0.85f else 0f,
                        isImpactFrame = idx == 0,
                    )
                },
                looping = false,
                holdLastFrame = true,
                nextStateKey = null,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = emptyList(),
            ),
        ),
    )

    /**
     * Exact Dragonzord (`zord_dragonzord`, TV-canon mechanical dinosaur) HD animation package.
     * Preserves Dragonzord's head/crest, emerald-teal armor, gold chest chevron with 5 red chest orbs,
     * 3-fingered missile knuckles, silver legs, and segmented drill tail across all 10 required sequences.
     * Deliberately slower, heavier anticipation, weight transfer, and hydraulic impact timing than Rangers.
     */
    val dragonzordPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = PROTOTYPE_ZORD_ID,
        entityClass = HdEntityClass.ZORD,
        variantId = "standard",
        displayName = "Dragonzord",
        pivot = HdPivotPoint(
            normalizedX = 0.50f,
            normalizedY = 238f / 256f, // Ground-pinned heavy clawed feet (exact y = 238/256)
            groundAlignY = 238f / 256f,
            referenceScale = 1.18f,
        ),
        defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
        defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
        sourceMastersDirectory = "hd_anim_sources/zord_dragonzord",
        sequences = linkedMapOf(
            // 1. Idle Mechanical Animation — 10 frames
            HdZordAnimState.IDLE_MECHANICAL.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
                displayName = "Idle Mechanical",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_idle,
                    resourceName = "hd_anim_zord_dragonzord_idle",
                    md5Hash = "50418a8b717a58e6fca71089111d7261",
                    atlasWidthPx = 1280,
                    atlasHeightPx = 512,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 5,
                    rows = 2,
                    frameCount = 10,
                ),
                nominalFps = 7f,
                frames = List(10) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx == 0 || idx == 5) 165 else 135,
                        vfxCue = if (idx == 4 || idx == 5) HdVfxCueType.ZORD_ENERGY_PULSE else HdVfxCueType.NONE,
                        vfxAnchorX = 0.56f,
                        vfxAnchorY = 0.44f,
                        vfxIntensity = if (idx == 4 || idx == 5) 0.45f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordInterruptibleTransitions(),
            ),
            // 2. Battle-Ready Stance — 10 frames
            HdZordAnimState.BATTLE_STANCE.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                displayName = "Battle-Ready Stance",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_battle_stance,
                    resourceName = "hd_anim_zord_dragonzord_battle_stance",
                    md5Hash = "01eca18bd40a1e47c42e25f918cd991a",
                    atlasWidthPx = 1280,
                    atlasHeightPx = 512,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 5,
                    rows = 2,
                    frameCount = 10,
                ),
                nominalFps = 8f,
                frames = List(10) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx == 4 || idx == 5) 140 else 115,
                        vfxCue = if (idx in 4..6) HdVfxCueType.ZORD_ENERGY_PULSE else HdVfxCueType.NONE,
                        vfxAnchorX = 0.58f,
                        vfxAnchorY = 0.44f,
                        vfxIntensity = if (idx == 5) 0.65f else if (idx == 4 || idx == 6) 0.40f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordInterruptibleTransitions(),
            ),
            // 3. Walking / Mechanical Stomp Movement — 10 frames
            HdZordAnimState.MOVEMENT_WALK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.MOVEMENT_WALK.stateKey,
                displayName = "Heavy Mechanical Stomp",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_walk,
                    resourceName = "hd_anim_zord_dragonzord_walk",
                    md5Hash = "91ca51e326a4221ae676010241c4867f",
                    atlasWidthPx = 1280,
                    atlasHeightPx = 512,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 5,
                    rows = 2,
                    frameCount = 10,
                ),
                nominalFps = 9f,
                frames = List(10) { idx ->
                    val stompImpact = idx == 5 || idx == 9
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (stompImpact) 135 else 105,
                        vfxCue = if (stompImpact) HdVfxCueType.ZORD_MECHANICAL_IMPACT else HdVfxCueType.NONE,
                        vfxAnchorX = if (idx == 5) 0.64f else 0.42f,
                        vfxAnchorY = 0.90f,
                        vfxIntensity = if (stompImpact) 0.72f else 0f,
                        isImpactFrame = stompImpact,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordInterruptibleTransitions(),
            ),
            // 4. Basic Attack (Finger Missile Salvo / Heavy Strike) — 12 frames
            HdZordAnimState.BASIC_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.BASIC_ATTACK.stateKey,
                displayName = "Finger Missile Salvo",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_basic_attack,
                    resourceName = "hd_anim_zord_dragonzord_basic_attack",
                    md5Hash = "8e321431833ad92c1c9596c2f88832b7",
                    atlasWidthPx = 1024,
                    atlasHeightPx = 768,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 4,
                    rows = 3,
                    frameCount = 12,
                ),
                nominalFps = 11f,
                frames = List(12) { idx ->
                    val dur = when (idx) {
                        in 0..2 -> 105
                        in 4..7 -> 80
                        else -> 95
                    }
                    val cue = when (idx) {
                        4, 6 -> HdVfxCueType.ZORD_ATTACK_FLASH
                        5, 7, 8 -> HdVfxCueType.ZORD_ENERGY_PULSE
                        else -> HdVfxCueType.NONE
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.84f,
                        vfxAnchorY = 0.44f,
                        vfxIntensity = when (idx) {
                            4, 6 -> 1.0f
                            5, 7 -> 0.82f
                            8 -> 0.55f
                            else -> 0f
                        },
                        isImpactFrame = idx == 4 || idx == 6,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordAttackTransitions(),
            ),
            // 5. Tail Attack — 14 frames
            HdZordAnimState.TAIL_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.TAIL_ATTACK.stateKey,
                displayName = "Tail Whip Slam",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_tail_attack,
                    resourceName = "hd_anim_zord_dragonzord_tail_attack",
                    md5Hash = "266ba9584a1c594d6dd52dd7bc98623b",
                    atlasWidthPx = 1024,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 4,
                    rows = 4,
                    frameCount = 14,
                ),
                nominalFps = 12f,
                frames = List(14) { idx ->
                    val dur = when (idx) {
                        in 0..3 -> 95
                        in 5..8 -> 70
                        else -> 90
                    }
                    val cue = when (idx) {
                        in 5..9 -> HdVfxCueType.ZORD_TAIL_SWEEP
                        10 -> HdVfxCueType.ZORD_MECHANICAL_IMPACT
                        else -> HdVfxCueType.NONE
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.86f,
                        vfxAnchorY = 0.66f,
                        vfxIntensity = when (idx) {
                            6, 7 -> 1.0f
                            5, 8, 9 -> 0.76f
                            10 -> 0.60f
                            else -> 0f
                        },
                        isImpactFrame = idx == 6 || idx == 7,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordAttackTransitions(),
            ),
            // 6. Drill Attack — 16 frames
            HdZordAnimState.DRILL_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.DRILL_ATTACK.stateKey,
                displayName = "Drill Tail Slam",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_drill_attack,
                    resourceName = "hd_anim_zord_dragonzord_drill_attack",
                    md5Hash = "6203cbe8c0b377d7e81255933b04bbf6",
                    atlasWidthPx = 1024,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 4,
                    rows = 4,
                    frameCount = 16,
                ),
                nominalFps = 13f,
                frames = List(16) { idx ->
                    val dur = when (idx) {
                        in 0..2 -> 95
                        in 4..11 -> 65
                        else -> 90
                    }
                    val cue = when (idx) {
                        in 4..11 -> HdVfxCueType.ZORD_DRILL_IMPACT
                        12 -> HdVfxCueType.ZORD_ATTACK_FLASH
                        else -> HdVfxCueType.NONE
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.88f,
                        vfxAnchorY = 0.64f,
                        vfxIntensity = when (idx) {
                            5, 8, 11 -> 1.0f
                            in 4..11 -> 0.78f
                            12 -> 0.55f
                            else -> 0f
                        },
                        isImpactFrame = idx == 5 || idx == 8 || idx == 11,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordAttackTransitions(),
            ),
            // 7. Special Attack (Dragonzord Overdrive) — 18 frames
            HdZordAnimState.SPECIAL_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.SPECIAL_ATTACK.stateKey,
                displayName = "Dragonzord Overdrive",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_special_attack,
                    resourceName = "hd_anim_zord_dragonzord_special_attack",
                    md5Hash = "f9d341733da19abd7e02f4cb85aa5ad5",
                    atlasWidthPx = 1536,
                    atlasHeightPx = 768,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 6,
                    rows = 3,
                    frameCount = 18,
                ),
                nominalFps = 12f,
                frames = List(18) { idx ->
                    val dur = when (idx) {
                        in 0..3 -> 95
                        in 4..10 -> 75
                        in 11..15 -> 70
                        else -> 100
                    }
                    val cue = when (idx) {
                        in 1..3 -> HdVfxCueType.ZORD_ENERGY_PULSE
                        in 4..10 -> HdVfxCueType.ZORD_SPECIAL_FINISHER
                        in 11..15 -> HdVfxCueType.ZORD_DRILL_IMPACT
                        else -> HdVfxCueType.NONE
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = if (idx <= 10) 0.78f else 0.88f,
                        vfxAnchorY = if (idx <= 10) 0.42f else 0.62f,
                        vfxIntensity = when (idx) {
                            in 5..9, 13, 14 -> 1.0f
                            4, 10, 11, 12, 15 -> 0.76f
                            in 1..3 -> 0.55f
                            else -> 0f
                        },
                        isImpactFrame = idx == 5 || idx == 8 || idx == 13,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordAttackTransitions(),
            ),
            // 8. Hit Reaction — 8 frames
            HdZordAnimState.HIT_REACTION.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.HIT_REACTION.stateKey,
                displayName = "Armored Hit Recoil",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_hit,
                    resourceName = "hd_anim_zord_dragonzord_hit",
                    md5Hash = "7a310e1b090f1914e29f6692b6f48d1c",
                    atlasWidthPx = 1024,
                    atlasHeightPx = 512,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 4,
                    rows = 2,
                    frameCount = 8,
                ),
                nominalFps = 11f,
                frames = List(8) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx <= 2) 95 else 85,
                        vfxCue = if (idx <= 1) HdVfxCueType.ZORD_MECHANICAL_IMPACT else HdVfxCueType.NONE,
                        vfxAnchorX = 0.52f,
                        vfxAnchorY = 0.46f,
                        vfxIntensity = if (idx == 0) 1.0f else if (idx == 1) 0.65f else 0f,
                        isImpactFrame = idx == 0,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordInterruptibleTransitions(),
            ),
            // 9. Victory Animation — 12 frames
            HdZordAnimState.VICTORY.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.VICTORY.stateKey,
                displayName = "Triumphant Roar",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_victory,
                    resourceName = "hd_anim_zord_dragonzord_victory",
                    md5Hash = "129a684b66495e52f42be78e0a7ccede",
                    atlasWidthPx = 1024,
                    atlasHeightPx = 768,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 4,
                    rows = 3,
                    frameCount = 12,
                ),
                nominalFps = 9f,
                frames = List(12) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx in 4..8) 120 else 95,
                        vfxCue = when {
                            idx == 2 -> HdVfxCueType.ZORD_MECHANICAL_IMPACT
                            idx in 4..10 -> HdVfxCueType.ZORD_ENERGY_PULSE
                            else -> HdVfxCueType.NONE
                        },
                        vfxAnchorX = if (idx == 2) 0.52f else 0.68f,
                        vfxAnchorY = if (idx == 2) 0.90f else 0.36f,
                        vfxIntensity = if (idx in 4..8) 0.90f else if (idx == 2 || idx == 9 || idx == 10) 0.55f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = listOf(
                    HdAnimTransitionRule(HdZordAnimState.IDLE_MECHANICAL.stateKey, true, 0f),
                ),
            ),
            // 10. Defeat / Mechanical Shutdown — 10 frames
            HdZordAnimState.DEFEAT_SHUTDOWN.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.DEFEAT_SHUTDOWN.stateKey,
                displayName = "Mechanical Shutdown",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_defeat,
                    resourceName = "hd_anim_zord_dragonzord_defeat",
                    md5Hash = "32709d0482998c9096dbc500a30de1e4",
                    atlasWidthPx = 1280,
                    atlasHeightPx = 512,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 5,
                    rows = 2,
                    frameCount = 10,
                ),
                nominalFps = 8f,
                frames = List(10) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx <= 2) 100 else 135,
                        vfxCue = if (idx == 0 || idx == 2) HdVfxCueType.ZORD_MECHANICAL_IMPACT else HdVfxCueType.NONE,
                        vfxAnchorX = 0.50f,
                        vfxAnchorY = 0.50f,
                        vfxIntensity = if (idx == 0) 0.95f else if (idx == 2) 0.55f else 0f,
                        isImpactFrame = idx == 0,
                    )
                },
                looping = false,
                holdLastFrame = true,
                nextStateKey = null,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = emptyList(),
            ),
        ),
    )

    val ninjaCrimsonPackage: HdCharacterAnimPackage = HdThunderSpritePackages.ninjaCrimsonPackage
    val ninjaNavyPackage: HdCharacterAnimPackage = HdThunderSpritePackages.ninjaNavyPackage
    val crimsonBeetleZordPackage: HdCharacterAnimPackage = HdThunderSpritePackages.crimsonBeetleZordPackage
    val navyBeetleZordPackage: HdCharacterAnimPackage = HdThunderSpritePackages.navyBeetleZordPackage
    val thunderMegazordPackage: HdCharacterAnimPackage = HdThunderSpritePackages.thunderMegazordPackage

    private val builtInPackages: Map<String, HdCharacterAnimPackage> = mapOf(
        PROTOTYPE_RANGER_ID to mmprGreenPackage,
        "ninja_crimson" to ninjaCrimsonPackage,
        "ninja_navy" to ninjaNavyPackage,
        PROTOTYPE_ZORD_ID to dragonzordPackage,
        "zord_crimson_beetle" to crimsonBeetleZordPackage,
        "zord_navy_beetle" to navyBeetleZordPackage,
        "combo_ninja_thunder_megazord" to thunderMegazordPackage,
    )

    /**
     * All entity IDs currently registered in the HD Sprite-Sheet Animation Framework:
     * `mmpr_green`, `ninja_crimson`, `ninja_navy`, `zord_dragonzord`,
     * `zord_crimson_beetle`, `zord_navy_beetle`, and `combo_ninja_thunder_megazord`.
     */
    fun registeredEntityIds(): Set<String> = builtInPackages.keys + runtimeOverrides.keys

    fun allPackages(): List<HdCharacterAnimPackage> =
        (builtInPackages + runtimeOverrides).values.toList()

    /**
     * Resolves an HD sprite-sheet package for a Ranger.
     * Strictly returns `null` for non-registered Rangers and alternate costume forms (e.g. Drakkon,
     * Armored, Metallic) so no unapproved costume is ever overwritten.
     */
    fun resolveRangerPackage(
        rangerId: String,
        suitFormId: String? = null,
    ): HdCharacterAnimPackage? {
        val isBaseClassicSuit = suitFormId.isNullOrBlank() ||
            suitFormId.equals("classic", ignoreCase = true) ||
            suitFormId.equals("standard", ignoreCase = true)
        if (!isBaseClassicSuit) return null
        val pkg = runtimeOverrides[rangerId] ?: builtInPackages[rangerId] ?: return null
        return pkg.takeIf { it.entityClass == HdEntityClass.RANGER }
    }

    /**
     * Resolves an HD sprite-sheet package for a Zord or Megazord.
     * Strictly returns `null` for non-registered Zords and alternate transformation forms.
     */
    fun resolveZordPackage(
        zordId: String,
        formId: String = "",
    ): HdCharacterAnimPackage? {
        val isBaseForm = formId.isBlank() ||
            formId.equals("standard", ignoreCase = true) ||
            formId.equals("classic", ignoreCase = true)
        if (!isBaseForm) return null
        val pkg = runtimeOverrides[zordId] ?: builtInPackages[zordId] ?: return null
        return pkg.takeIf {
            it.entityClass == HdEntityClass.ZORD || it.entityClass == HdEntityClass.MEGAZORD
        }
    }

    /**
     * Supports drop-in asset replacement or future character expansion at runtime without
     * rebuilding unrelated gameplay systems.
     */
    fun registerRuntimeOverride(pkg: HdCharacterAnimPackage) {
        runtimeOverrides[pkg.entityId] = pkg
    }

    fun clearRuntimeOverrides() {
        runtimeOverrides.clear()
    }

    /**
     * Maps existing Ranger combat & presentation states cleanly into all 9 [HdRangerAnimState] values.
     */
    fun resolveRangerState(
        category: RangerAnimCategory,
        pose: Hd2dRangerAnimPose,
        isActing: Boolean,
        isAttacking: Boolean,
        isHit: Boolean,
        inCombat: Boolean = false,
        vfxKind: VfxKind? = null,
        abilityName: String? = null,
    ): HdRangerAnimState {
        if (category == RangerAnimCategory.DEFEAT || pose == Hd2dRangerAnimPose.DEFEAT) {
            return HdRangerAnimState.DEFEAT
        }
        if (category == RangerAnimCategory.VICTORY || pose == Hd2dRangerAnimPose.VICTORY) {
            return HdRangerAnimState.VICTORY
        }
        if (isHit || category == RangerAnimCategory.DAMAGE_REACTION || pose == Hd2dRangerAnimPose.HIT) {
            return HdRangerAnimState.HIT_REACTION
        }
        if (isAttacking ||
            category == RangerAnimCategory.BASIC_ATTACK ||
            category == RangerAnimCategory.WEAPON_ATTACK ||
            category == RangerAnimCategory.SIGNATURE_ATTACK
        ) {
            val lowerName = abilityName?.lowercase().orEmpty()
            return when {
                vfxKind == VfxKind.ULTIMATE ||
                    vfxKind == VfxKind.COMBO ||
                    lowerName.contains("resonance") ||
                    lowerName.contains("academy") -> HdRangerAnimState.ULTIMATE_ABILITY
                lowerName.contains("melody") ||
                    lowerName.contains("flute") ||
                    lowerName.contains("cataclysm") ||
                    lowerName.contains("tempest") ||
                    vfxKind == VfxKind.SPECIAL ||
                    vfxKind == VfxKind.GRID_POWER ||
                    category == RangerAnimCategory.SIGNATURE_ATTACK -> HdRangerAnimState.UNIQUE_ABILITY
                vfxKind == VfxKind.WEAPON_ABILITY ||
                    lowerName.contains("dagger") ||
                    lowerName.contains("blaster") ||
                    lowerName.contains("staff spark") ||
                    category == RangerAnimCategory.WEAPON_ATTACK ||
                    pose == Hd2dRangerAnimPose.ATTACK_RANGED -> HdRangerAnimState.WEAPON_ATTACK
                else -> HdRangerAnimState.BASIC_GRID_ATTACK
            }
        }
        if (category == RangerAnimCategory.MOVEMENT ||
            category == RangerAnimCategory.SELECTION ||
            category == RangerAnimCategory.DEFENSIVE_REACTION ||
            isActing ||
            inCombat
        ) {
            return HdRangerAnimState.BATTLE_IDLE
        }
        return HdRangerAnimState.STANDARD_IDLE
    }

    /**
     * Maps existing Zord combat & presentation states cleanly into all 10 [HdZordAnimState] values.
     */
    fun resolveZordState(
        isHit: Boolean = false,
        isAttacking: Boolean = false,
        isMoving: Boolean = false,
        isStaggered: Boolean = false,
        isBracing: Boolean = false,
        isVictory: Boolean = false,
        isDefeat: Boolean = false,
        inCombat: Boolean = false,
        zordAttackType: ZordAttackType? = null,
        abilityName: String? = null,
    ): HdZordAnimState {
        if (isDefeat) return HdZordAnimState.DEFEAT_SHUTDOWN
        if (isVictory) return HdZordAnimState.VICTORY
        if (isHit || isStaggered) return HdZordAnimState.HIT_REACTION
        if (isMoving) return HdZordAnimState.MOVEMENT_WALK
        if (isAttacking) {
            val lowerName = abilityName?.lowercase().orEmpty()
            return when {
                zordAttackType == ZordAttackType.MEGAZORD_FINISHER ||
                    lowerName.contains("overdrive") ||
                    lowerName.contains("fighting mode") ||
                    lowerName.contains("dorsal siege") ||
                    lowerName.contains("beetle cleave") -> HdZordAnimState.SPECIAL_ATTACK
                lowerName.contains("drill") ||
                    lowerName.contains("horn ram") ||
                    lowerName.contains("pincer clamp") ||
                    lowerName.contains("horn crusher") -> HdZordAnimState.DRILL_ATTACK
                lowerName.contains("tail") ||
                    lowerName.contains("horn lunge") ||
                    lowerName.contains("carapace") -> HdZordAnimState.TAIL_ATTACK
                zordAttackType == ZordAttackType.PHYSICAL_STRIKE -> HdZordAnimState.DRILL_ATTACK
                zordAttackType == ZordAttackType.BEAM_CANNON ||
                    lowerName.contains("missile") ||
                    lowerName.contains("rotary") ||
                    lowerName.contains("barrage") ||
                    lowerName.contains("laser") -> HdZordAnimState.BASIC_ATTACK
                else -> HdZordAnimState.TAIL_ATTACK
            }
        }
        if (isBracing || inCombat) return HdZordAnimState.BATTLE_STANCE
        return HdZordAnimState.IDLE_MECHANICAL
    }

    /**
     * Remaps active battle VFX timelines (`0f..0.78f` attack window, `0.22f..0.76f` hit window)
     * into full `0f..1f` normalized animation phases so one-shot attack and hit sprite sheets play
     * all frames without early truncation, while looping HD idles wrap forward cleanly.
     */
    fun resolveCombatSpritePhase(
        isAttacking: Boolean,
        isHit: Boolean,
        vfxProgress: Float,
        hdLoopPhase: Float,
        proceduralLoopPhase: Float,
        hasHdPackage: Boolean,
    ): Float = when {
        isAttacking -> (vfxProgress / 0.78f).coerceIn(0f, 1f)
        isHit -> ((vfxProgress - 0.22f) / 0.54f).coerceIn(0f, 1f)
        hasHdPackage -> ((hdLoopPhase % 1f) + 1f) % 1f
        else -> proceduralLoopPhase
    }

    private fun uniformFrames(count: Int, durationMs: Int): List<HdAnimFrameMeta> =
        List(count) { idx -> HdAnimFrameMeta(frameIndex = idx, durationMs = durationMs) }

    private fun rangerInterruptibleTransitions(): List<HdAnimTransitionRule> =
        HdRangerAnimState.entries.map { HdAnimTransitionRule(it.stateKey, interruptible = true) }

    private fun zordInterruptibleTransitions(): List<HdAnimTransitionRule> =
        HdZordAnimState.entries.map { HdAnimTransitionRule(it.stateKey, interruptible = true) }

    private fun zordAttackTransitions(): List<HdAnimTransitionRule> = listOf(
        HdAnimTransitionRule(HdZordAnimState.HIT_REACTION.stateKey, interruptible = true, minProgressBeforeInterrupt = 0f),
        HdAnimTransitionRule(HdZordAnimState.DEFEAT_SHUTDOWN.stateKey, interruptible = true, minProgressBeforeInterrupt = 0f),
        HdAnimTransitionRule(HdZordAnimState.BATTLE_STANCE.stateKey, interruptible = true, minProgressBeforeInterrupt = 0.85f),
    )
}
