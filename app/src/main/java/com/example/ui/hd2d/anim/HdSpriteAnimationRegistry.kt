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
 * APPROVED PRODUCTION SUBJECTS (HIGH-FLUIDITY PILOT SUBJECTS):
 *   1. MMPR Green Ranger (`mmpr_green` — base classic suit only; 9 sequences, 188 frames @ 16–24 FPS)
 *   2. Dragonzord (`zord_dragonzord` — base TV-canon mechanical dinosaur only; 10 sequences, 212 frames @ 13–20 FPS)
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
            referenceScale = 0.91f,
        ),
        defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
        defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        sourceMastersDirectory = "hd_anim_sources/mmpr_green",
        sequences = linkedMapOf(
            // 1. Standard Idle — 16 frames @ 16 FPS (High-Fluidity Pilot)
            HdRangerAnimState.STANDARD_IDLE.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
                displayName = "Standard Idle",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_idle,
                    resourceName = "hd_anim_mmpr_green_idle",
                    md5Hash = "425f7b0537a1457b03e59f2c8f479175",
                    atlasWidthPx = 1024,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 4,
                    rows = 4,
                    frameCount = 16,
                ),
                nominalFps = 16f,
                frames = uniformFrames(16, 62),
                looping = true,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = rangerInterruptibleTransitions(),
            ),
            // 2. Battle-Ready Idle — 20 frames @ 20 FPS (High-Fluidity Pilot)
            HdRangerAnimState.BATTLE_IDLE.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                displayName = "Battle-Ready Idle",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_battle_idle,
                    resourceName = "hd_anim_mmpr_green_battle_idle",
                    md5Hash = "25f2818aaa74257d07fe7affcbc46ccc",
                    atlasWidthPx = 1280,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 5,
                    rows = 4,
                    frameCount = 20,
                ),
                nominalFps = 20f,
                frames = List(20) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx == 0 || idx == 10) 56 else 48,
                        vfxCue = if (idx == 8 || idx == 18) HdVfxCueType.RANGER_GRID_SPARK else HdVfxCueType.NONE,
                        vfxAnchorX = 0.28f,
                        vfxAnchorY = 0.44f,
                        vfxIntensity = if (idx == 8 || idx == 18) 0.42f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = rangerInterruptibleTransitions(),
            ),
            // 3. Basic Grid Power Attack (Dragon Kick Flurry) — 20 frames @ 22 FPS (High-Fluidity Pilot)
            HdRangerAnimState.BASIC_GRID_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.BASIC_GRID_ATTACK.stateKey,
                displayName = "Dragon Kick Flurry",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_basic_attack,
                    resourceName = "hd_anim_mmpr_green_basic_attack",
                    md5Hash = "e6c732bdb4f4d2986eab9433a1626798",
                    atlasWidthPx = 1280,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 5,
                    rows = 4,
                    frameCount = 20,
                ),
                nominalFps = 22f,
                frames = List(20) { idx ->
                    val dur = when (idx) {
                        in 0..3 -> 48
                        in 4..7 -> 40
                        in 8..11 -> 46
                        else -> 48
                    }
                    val cue = when (idx) {
                        in 6..7, in 10..12 -> HdVfxCueType.RANGER_GRID_SPARK
                        8, 9 -> HdVfxCueType.RANGER_IMPACT_FLASH
                        else -> HdVfxCueType.NONE
                    }
                    val intensity = when (idx) {
                        8, 9 -> 1.0f
                        7, 10 -> 0.85f
                        6, 11, 12 -> 0.55f
                        else -> 0f
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = if (idx >= 8) 0.82f else 0.74f,
                        vfxAnchorY = if (idx >= 8) 0.48f else 0.54f,
                        vfxIntensity = intensity,
                        isImpactFrame = idx == 8 || idx == 9,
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
            // 4. Dragon Dagger Attack — 24 frames @ 24 FPS (High-Fluidity Pilot)
            HdRangerAnimState.WEAPON_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.WEAPON_ATTACK.stateKey,
                displayName = "Dragon Dagger Strike",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_weapon_attack,
                    resourceName = "hd_anim_mmpr_green_weapon_attack",
                    md5Hash = "0705ae4c9efa50a10b96bf61fd8958ba",
                    atlasWidthPx = 1536,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 6,
                    rows = 4,
                    frameCount = 24,
                ),
                nominalFps = 24f,
                frames = List(24) { idx ->
                    val dur = when (idx) {
                        in 0..4 -> 46
                        in 8..13 -> 38
                        else -> 44
                    }
                    val cue = when (idx) {
                        in 6..15 -> HdVfxCueType.RANGER_WEAPON_SLASH
                        else -> HdVfxCueType.NONE
                    }
                    val intensity = when (idx) {
                        9, 10, 11 -> 1.0f
                        8, 12 -> 0.82f
                        6, 7, 13, 14, 15 -> 0.50f
                        else -> 0f
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.78f,
                        vfxAnchorY = 0.40f,
                        vfxIntensity = intensity,
                        isImpactFrame = idx == 9 || idx == 10 || idx == 11,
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
            // 5. Unique Ability (Dragon Dagger Melody) — 24 frames @ 20 FPS (High-Fluidity Pilot)
            HdRangerAnimState.UNIQUE_ABILITY.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.UNIQUE_ABILITY.stateKey,
                displayName = "Dragon Dagger Melody",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_unique_ability,
                    resourceName = "hd_anim_mmpr_green_unique_ability",
                    md5Hash = "778bdfddfc37b6a494be798311185e17",
                    atlasWidthPx = 1536,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 6,
                    rows = 4,
                    frameCount = 24,
                ),
                nominalFps = 20f,
                frames = List(24) { idx ->
                    val dur = when (idx) {
                        in 5..15 -> 52
                        in 16..19 -> 46
                        else -> 50
                    }
                    val cue = when {
                        idx in 4..16 -> HdVfxCueType.RANGER_MELODY_WAVE
                        idx in 17..20 -> HdVfxCueType.RANGER_WEAPON_SLASH
                        else -> HdVfxCueType.NONE
                    }
                    val intensity = when {
                        idx in 7..14 -> 0.95f
                        idx in 4..6 || idx in 15..20 -> 0.58f
                        else -> 0f
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.66f,
                        vfxAnchorY = 0.42f,
                        vfxIntensity = intensity,
                        isImpactFrame = idx == 10 || idx == 14,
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
            // 6. Ultimate Ability (Emerald Dragon Resonance) — 32 frames @ 22 FPS (High-Fluidity Pilot)
            HdRangerAnimState.ULTIMATE_ABILITY.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.ULTIMATE_ABILITY.stateKey,
                displayName = "Emerald Dragon Resonance",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_ultimate,
                    resourceName = "hd_anim_mmpr_green_ultimate",
                    md5Hash = "dfd25bb3aa085a869ad7418c4fffffb8",
                    atlasWidthPx = 2048,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 8,
                    rows = 4,
                    frameCount = 32,
                ),
                nominalFps = 22f,
                frames = List(32) { idx ->
                    val dur = when (idx) {
                        in 0..4 -> 48
                        in 5..12 -> 46
                        in 13..24 -> 40
                        in 25..28 -> 44
                        else -> 50
                    }
                    val cue = when (idx) {
                        in 5..12 -> HdVfxCueType.RANGER_MELODY_WAVE
                        in 13..27 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                        else -> HdVfxCueType.NONE
                    }
                    val intensity = when (idx) {
                        in 16..24 -> 1.0f
                        in 7..15, in 25..27 -> 0.80f
                        5, 6 -> 0.48f
                        else -> 0f
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = if (idx <= 12) 0.62f else 0.78f,
                        vfxAnchorY = if (idx <= 12) 0.44f else 0.46f,
                        vfxIntensity = intensity,
                        isImpactFrame = idx == 17 || idx == 21 || idx == 24,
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
            // 7. Hit Reaction — 12 frames @ 22 FPS (High-Fluidity Pilot)
            HdRangerAnimState.HIT_REACTION.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.HIT_REACTION.stateKey,
                displayName = "Hit Reaction",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_hit,
                    resourceName = "hd_anim_mmpr_green_hit",
                    md5Hash = "5f39b68361525436bf9f2e4fd2646c30",
                    atlasWidthPx = 1024,
                    atlasHeightPx = 768,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 4,
                    rows = 3,
                    frameCount = 12,
                ),
                nominalFps = 22f,
                frames = List(12) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = when (idx) {
                            0, 1 -> 44
                            in 2..5 -> 50
                            else -> 46
                        },
                        vfxCue = if (idx <= 2) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE,
                        vfxAnchorX = 0.50f,
                        vfxAnchorY = 0.48f,
                        vfxIntensity = when (idx) {
                            0 -> 1.0f
                            1 -> 0.78f
                            2 -> 0.50f
                            else -> 0f
                        },
                        isImpactFrame = idx == 0 || idx == 1,
                    )
                },
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = rangerInterruptibleTransitions(),
            ),
            // 8. Victory Animation — 24 frames @ 18 FPS (High-Fluidity Pilot)
            HdRangerAnimState.VICTORY.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.VICTORY.stateKey,
                displayName = "Victory Salute",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_victory,
                    resourceName = "hd_anim_mmpr_green_victory",
                    md5Hash = "3d16b9a378336ef74dae341229b0fbc5",
                    atlasWidthPx = 1536,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 6,
                    rows = 4,
                    frameCount = 24,
                ),
                nominalFps = 18f,
                frames = List(24) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx >= 10) 58 else 52,
                        vfxCue = if (idx in 8..20) HdVfxCueType.RANGER_VICTORY_SHINE else HdVfxCueType.NONE,
                        vfxAnchorX = 0.30f,
                        vfxAnchorY = 0.24f,
                        vfxIntensity = if (idx in 10..18) 0.90f else if (idx in 8..20) 0.52f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = listOf(
                    HdAnimTransitionRule(HdRangerAnimState.STANDARD_IDLE.stateKey, true, 0f),
                ),
            ),
            // 9. Defeat Animation — 16 frames @ 16 FPS (High-Fluidity Pilot)
            HdRangerAnimState.DEFEAT.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.DEFEAT.stateKey,
                displayName = "Defeat",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_mmpr_green_defeat,
                    resourceName = "hd_anim_mmpr_green_defeat",
                    md5Hash = "d5c3908c1bd5ae4b3e8f21d384cd3094",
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
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx <= 3) 56 else 68,
                        vfxCue = if (idx == 0 || idx == 1) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE,
                        vfxAnchorX = 0.50f,
                        vfxAnchorY = 0.52f,
                        vfxIntensity = if (idx == 0) 0.85f else if (idx == 1) 0.55f else 0f,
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
     * Upgraded to High-Fluidity Pilot density (212 frames across 10 sequences @ 13–20 FPS) while
     * strictly preserving heavier per-frame mechanical weight transfer than agile Rangers.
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
            // 1. Idle Mechanical Animation — 16 frames @ 13 FPS (High-Fluidity Pilot)
            HdZordAnimState.IDLE_MECHANICAL.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
                displayName = "Idle Mechanical",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_idle,
                    resourceName = "hd_anim_zord_dragonzord_idle",
                    md5Hash = "5d191fef981cbd15c73ce48d99e8aad5",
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
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx == 0 || idx == 8) 82 else 74,
                        vfxCue = if (idx in 6..9) HdVfxCueType.ZORD_ENERGY_PULSE else HdVfxCueType.NONE,
                        vfxAnchorX = 0.56f,
                        vfxAnchorY = 0.44f,
                        vfxIntensity = if (idx == 7 || idx == 8) 0.48f else if (idx == 6 || idx == 9) 0.30f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordInterruptibleTransitions(),
            ),
            // 2. Battle-Ready Stance — 16 frames @ 14 FPS (High-Fluidity Pilot)
            HdZordAnimState.BATTLE_STANCE.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                displayName = "Battle-Ready Stance",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_battle_stance,
                    resourceName = "hd_anim_zord_dragonzord_battle_stance",
                    md5Hash = "ace39ca036f293d6e2a780ec9e4f4047",
                    atlasWidthPx = 1024,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 4,
                    rows = 4,
                    frameCount = 16,
                ),
                nominalFps = 14f,
                frames = List(16) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx == 7 || idx == 8) 76 else 68,
                        vfxCue = if (idx in 6..10) HdVfxCueType.ZORD_ENERGY_PULSE else HdVfxCueType.NONE,
                        vfxAnchorX = 0.58f,
                        vfxAnchorY = 0.44f,
                        vfxIntensity = if (idx == 8) 0.68f else if (idx in 6..10) 0.42f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordInterruptibleTransitions(),
            ),
            // 3. Walking / Mechanical Stomp Movement — 20 frames @ 16 FPS (High-Fluidity Pilot)
            HdZordAnimState.MOVEMENT_WALK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.MOVEMENT_WALK.stateKey,
                displayName = "Heavy Mechanical Stomp",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_walk,
                    resourceName = "hd_anim_zord_dragonzord_walk",
                    md5Hash = "686ec70d578730e049fd6541d232aeb9",
                    atlasWidthPx = 1280,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 5,
                    rows = 4,
                    frameCount = 20,
                ),
                nominalFps = 16f,
                frames = List(20) { idx ->
                    val stompImpact = idx == 9 || idx == 18
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (stompImpact) 74 else 60,
                        vfxCue = if (stompImpact) HdVfxCueType.ZORD_MECHANICAL_IMPACT else HdVfxCueType.NONE,
                        vfxAnchorX = if (idx == 9) 0.64f else 0.42f,
                        vfxAnchorY = 0.90f,
                        vfxIntensity = if (stompImpact) 0.72f else 0f,
                        isImpactFrame = stompImpact,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordInterruptibleTransitions(),
            ),
            // 4. Basic Attack (Finger Missile Salvo / Heavy Strike) — 20 frames @ 18 FPS (High-Fluidity Pilot)
            HdZordAnimState.BASIC_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.BASIC_ATTACK.stateKey,
                displayName = "Finger Missile Salvo",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_basic_attack,
                    resourceName = "hd_anim_zord_dragonzord_basic_attack",
                    md5Hash = "a2ac38bb592ced75cdb9d2b61828f9f3",
                    atlasWidthPx = 1280,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 5,
                    rows = 4,
                    frameCount = 20,
                ),
                nominalFps = 18f,
                frames = List(20) { idx ->
                    val dur = when (idx) {
                        in 0..4 -> 62
                        in 7..13 -> 52
                        else -> 58
                    }
                    val cue = when (idx) {
                        7, 10, 13 -> HdVfxCueType.ZORD_ATTACK_FLASH
                        8, 9, 11, 12, 14 -> HdVfxCueType.ZORD_ENERGY_PULSE
                        else -> HdVfxCueType.NONE
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.84f,
                        vfxAnchorY = 0.44f,
                        vfxIntensity = when (idx) {
                            7, 10, 13 -> 1.0f
                            8, 9, 11, 12 -> 0.82f
                            14 -> 0.55f
                            else -> 0f
                        },
                        isImpactFrame = idx == 7 || idx == 10 || idx == 13,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordAttackTransitions(),
            ),
            // 5. Tail Attack — 24 frames @ 19 FPS (High-Fluidity Pilot)
            HdZordAnimState.TAIL_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.TAIL_ATTACK.stateKey,
                displayName = "Tail Whip Slam",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_tail_attack,
                    resourceName = "hd_anim_zord_dragonzord_tail_attack",
                    md5Hash = "8da321d2fa72f449131422672821317f",
                    atlasWidthPx = 1536,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 6,
                    rows = 4,
                    frameCount = 24,
                ),
                nominalFps = 19f,
                frames = List(24) { idx ->
                    val dur = when (idx) {
                        in 0..5 -> 60
                        in 8..15 -> 48
                        else -> 56
                    }
                    val cue = when (idx) {
                        in 8..15 -> HdVfxCueType.ZORD_TAIL_SWEEP
                        16, 17 -> HdVfxCueType.ZORD_MECHANICAL_IMPACT
                        else -> HdVfxCueType.NONE
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.86f,
                        vfxAnchorY = 0.66f,
                        vfxIntensity = when (idx) {
                            10, 11, 12 -> 1.0f
                            8, 9, 13, 14, 15 -> 0.78f
                            16, 17 -> 0.60f
                            else -> 0f
                        },
                        isImpactFrame = idx == 10 || idx == 11 || idx == 12,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordAttackTransitions(),
            ),
            // 6. Drill Attack — 24 frames @ 20 FPS (High-Fluidity Pilot)
            HdZordAnimState.DRILL_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.DRILL_ATTACK.stateKey,
                displayName = "Drill Tail Slam",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_drill_attack,
                    resourceName = "hd_anim_zord_dragonzord_drill_attack",
                    md5Hash = "0c3a4ccff3479bdb94b57dc9704fe7d9",
                    atlasWidthPx = 1536,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 6,
                    rows = 4,
                    frameCount = 24,
                ),
                nominalFps = 20f,
                frames = List(24) { idx ->
                    val dur = when (idx) {
                        in 0..4 -> 58
                        in 6..16 -> 46
                        else -> 56
                    }
                    val cue = when (idx) {
                        in 6..16 -> HdVfxCueType.ZORD_DRILL_IMPACT
                        17, 18 -> HdVfxCueType.ZORD_ATTACK_FLASH
                        else -> HdVfxCueType.NONE
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.88f,
                        vfxAnchorY = 0.64f,
                        vfxIntensity = when (idx) {
                            8, 12, 15 -> 1.0f
                            in 6..16 -> 0.80f
                            17, 18 -> 0.55f
                            else -> 0f
                        },
                        isImpactFrame = idx == 8 || idx == 12 || idx == 15,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordAttackTransitions(),
            ),
            // 7. Special Attack (Dragonzord Overdrive) — 32 frames @ 18 FPS (High-Fluidity Pilot)
            HdZordAnimState.SPECIAL_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.SPECIAL_ATTACK.stateKey,
                displayName = "Dragonzord Overdrive",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_special_attack,
                    resourceName = "hd_anim_zord_dragonzord_special_attack",
                    md5Hash = "afd6a91af70438322de6442f1703ea6d",
                    atlasWidthPx = 2048,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 8,
                    rows = 4,
                    frameCount = 32,
                ),
                nominalFps = 18f,
                frames = List(32) { idx ->
                    val dur = when (idx) {
                        in 0..5 -> 60
                        in 6..17 -> 52
                        in 18..26 -> 50
                        else -> 62
                    }
                    val cue = when (idx) {
                        in 2..6 -> HdVfxCueType.ZORD_ENERGY_PULSE
                        in 7..18 -> HdVfxCueType.ZORD_SPECIAL_FINISHER
                        in 19..27 -> HdVfxCueType.ZORD_DRILL_IMPACT
                        else -> HdVfxCueType.NONE
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = if (idx <= 18) 0.78f else 0.88f,
                        vfxAnchorY = if (idx <= 18) 0.42f else 0.62f,
                        vfxIntensity = when (idx) {
                            in 9..16, in 21..24 -> 1.0f
                            7, 8, in 17..20, in 25..27 -> 0.78f
                            in 2..6 -> 0.58f
                            else -> 0f
                        },
                        isImpactFrame = idx == 10 || idx == 15 || idx == 22,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordAttackTransitions(),
            ),
            // 8. Hit Reaction — 16 frames @ 18 FPS (High-Fluidity Pilot)
            HdZordAnimState.HIT_REACTION.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.HIT_REACTION.stateKey,
                displayName = "Armored Hit Recoil",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_hit,
                    resourceName = "hd_anim_zord_dragonzord_hit",
                    md5Hash = "7dfea66a67526c8b63e80131282fea6d",
                    atlasWidthPx = 1024,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 4,
                    rows = 4,
                    frameCount = 16,
                ),
                nominalFps = 18f,
                frames = List(16) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx <= 4) 60 else 54,
                        vfxCue = if (idx <= 3) HdVfxCueType.ZORD_MECHANICAL_IMPACT else HdVfxCueType.NONE,
                        vfxAnchorX = 0.52f,
                        vfxAnchorY = 0.46f,
                        vfxIntensity = when (idx) {
                            0, 1 -> 1.0f
                            2, 3 -> 0.65f
                            else -> 0f
                        },
                        isImpactFrame = idx == 0 || idx == 1,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordInterruptibleTransitions(),
            ),
            // 9. Victory Animation — 24 frames @ 16 FPS (High-Fluidity Pilot)
            HdZordAnimState.VICTORY.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.VICTORY.stateKey,
                displayName = "Triumphant Roar",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_victory,
                    resourceName = "hd_anim_zord_dragonzord_victory",
                    md5Hash = "364f48fdb2bb09d961a5ab5c1ad66e77",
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
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx in 8..16) 66 else 58,
                        vfxCue = when {
                            idx == 4 -> HdVfxCueType.ZORD_MECHANICAL_IMPACT
                            idx in 8..20 -> HdVfxCueType.ZORD_ENERGY_PULSE
                            else -> HdVfxCueType.NONE
                        },
                        vfxAnchorX = if (idx == 4) 0.52f else 0.68f,
                        vfxAnchorY = if (idx == 4) 0.90f else 0.36f,
                        vfxIntensity = if (idx in 8..16) 0.90f else if (idx == 4 || idx in 17..20) 0.55f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = listOf(
                    HdAnimTransitionRule(HdZordAnimState.IDLE_MECHANICAL.stateKey, true, 0f),
                ),
            ),
            // 10. Defeat / Mechanical Shutdown — 20 frames @ 14 FPS (High-Fluidity Pilot)
            HdZordAnimState.DEFEAT_SHUTDOWN.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.DEFEAT_SHUTDOWN.stateKey,
                displayName = "Mechanical Shutdown",
                atlas = HdAtlasSheetMeta(
                    drawableRes = R.drawable.hd_anim_zord_dragonzord_defeat,
                    resourceName = "hd_anim_zord_dragonzord_defeat",
                    md5Hash = "05dc9ea4fb7ff97520e0fc599a50e572",
                    atlasWidthPx = 1280,
                    atlasHeightPx = 1024,
                    cellWidthPx = CELL_PX,
                    cellHeightPx = CELL_PX,
                    columns = 5,
                    rows = 4,
                    frameCount = 20,
                ),
                nominalFps = 14f,
                frames = List(20) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx <= 4) 64 else 76,
                        vfxCue = if (idx == 0 || idx == 4) HdVfxCueType.ZORD_MECHANICAL_IMPACT else HdVfxCueType.NONE,
                        vfxAnchorX = 0.50f,
                        vfxAnchorY = 0.50f,
                        vfxIntensity = if (idx == 0) 0.95f else if (idx == 4) 0.55f else 0f,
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
    val ninjaRedPackage: HdCharacterAnimPackage = HdNinjaStormSpritePackages.redWindRangerPackage
    val ninjaBluePackage: HdCharacterAnimPackage = HdNinjaStormSpritePackages.blueWindRangerPackage
    val ninjaYellowPackage: HdCharacterAnimPackage = HdNinjaStormSpritePackages.yellowWindRangerPackage
    val ninjaGreenPackage: HdCharacterAnimPackage = HdNinjaStormSpritePackages.greenSamuraiRangerBasePackage
    val ninjaGreenSuperPackage: HdCharacterAnimPackage = HdNinjaStormSpritePackages.greenSamuraiRangerSuperPackage
    val samuraiStarChopperPackage: HdCharacterAnimPackage = HdNinjaStormSpritePackages.samuraiStarChopperPackage
    val samuraiStarBattlePackage: HdCharacterAnimPackage = HdNinjaStormSpritePackages.samuraiStarBattlePackage
    val turboRedPackage: HdCharacterAnimPackage = HdTurboSpritePackages.turboRedPackage
    val turboBluePackage: HdCharacterAnimPackage = HdTurboSpritePackages.turboBluePackage
    val turboGreenPackage: HdCharacterAnimPackage = HdTurboSpritePackages.turboGreenPackage
    val turboYellowPackage: HdCharacterAnimPackage = HdTurboSpritePackages.turboYellowPackage
    val turboPinkPackage: HdCharacterAnimPackage = HdTurboSpritePackages.turboPinkPackage
    val turboBlueCenturionPackage: HdCharacterAnimPackage = HdTurboSpritePackages.turboBlueCenturionPackage
    val turboRedLightningPackage: HdCharacterAnimPackage = HdTurboSpritePackages.redLightningZordPackage
    val turboMountainBlasterPackage: HdCharacterAnimPackage = HdTurboSpritePackages.mountainBlasterZordPackage
    val turboDesertThunderPackage: HdCharacterAnimPackage = HdTurboSpritePackages.desertThunderZordPackage
    val turboDuneStarPackage: HdCharacterAnimPackage = HdTurboSpritePackages.duneStarZordPackage
    val turboWindChaserPackage: HdCharacterAnimPackage = HdTurboSpritePackages.windChaserZordPackage
    val roboRacerCruiserPackage: HdCharacterAnimPackage = HdTurboSpritePackages.roboRacerCruiserPackage
    val roboRacerBattlePackage: HdCharacterAnimPackage = HdTurboSpritePackages.roboRacerBattlePackage
    val turboMegazordPackage: HdCharacterAnimPackage = HdTurboSpritePackages.turboMegazordPackage
    val lostGalaxyGreenBasePackage: HdCharacterAnimPackage = HdInSpaceAndGalaxySpritePackages.lostGalaxyGreenBasePackage
    val lostGalaxyGreenOrionPackage: HdCharacterAnimPackage = HdInSpaceAndGalaxySpritePackages.lostGalaxyGreenOrionPackage
    val inSpaceRedPackage: HdCharacterAnimPackage = HdInSpaceAndGalaxySpritePackages.inSpaceRedPackage
    val inSpaceBlackPackage: HdCharacterAnimPackage = HdInSpaceAndGalaxySpritePackages.inSpaceBlackPackage
    val inSpaceBluePackage: HdCharacterAnimPackage = HdInSpaceAndGalaxySpritePackages.inSpaceBluePackage
    val inSpaceYellowPackage: HdCharacterAnimPackage = HdInSpaceAndGalaxySpritePackages.inSpaceYellowPackage
    val inSpacePinkPackage: HdCharacterAnimPackage = HdInSpaceAndGalaxySpritePackages.inSpacePinkPackage
    val whiteFalconZordPackage: HdCharacterAnimPackage = HdInSpaceAndGalaxySpritePackages.whiteFalconZordPackage
    val astroMegashipZordPackage: HdCharacterAnimPackage = HdInSpaceAndGalaxySpritePackages.astroMegashipZordPackage
    val astroMegazordPackage: HdCharacterAnimPackage = HdInSpaceAndGalaxySpritePackages.astroMegazordPackage
    val inSpaceSilverPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.inSpaceSilverPackage
    val mysticRedPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.mysticRedPackage
    val mysticRedBattlizerPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.mysticRedBattlizerPackage
    val mysticBluePackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.mysticBluePackage
    val mysticGreenPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.mysticGreenPackage
    val mysticGoldPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.mysticGoldPackage
    val mysticGoldAncientPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.mysticGoldAncientPackage
    val spdRedPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.spdRedPackage
    val spdBluePackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.spdBluePackage
    val spdGreenPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.spdGreenPackage
    val spdShadowPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.spdShadowPackage
    val solarStreakVehiclePackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.solarStreakVehiclePackage
    val solarStreakCombatPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.solarStreakCombatPackage
    val megaWingerShipPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.megaWingerShipPackage
    val megaWingerWarriorPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.megaWingerWarriorPackage
    val deltaSquadMegazordPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.deltaSquadMegazordPackage
    val timeForcePinkPackage: HdCharacterAnimPackage = HdTimeForcePinkFullBodyManifest.timeForcePinkBasePackage
    val timeForcePinkV5Package: HdCharacterAnimPackage = HdTimeForcePinkFullBodyManifest.timeForcePinkV5Package
    val timeForcePinkVectorCyclePackage: HdCharacterAnimPackage = HdTimeForcePinkFullBodyManifest.timeForcePinkVectorCyclePackage

    private val builtInPackages: Map<String, HdCharacterAnimPackage> = linkedMapOf(
        PROTOTYPE_RANGER_ID to mmprGreenPackage,
        "ninja_crimson" to ninjaCrimsonPackage,
        "ninja_navy" to ninjaNavyPackage,
        "ninja_red" to ninjaRedPackage,
        "ninja_blue" to ninjaBluePackage,
        "ninja_yellow" to ninjaYellowPackage,
        "ninja_green" to ninjaGreenPackage,
        "ninja_green_super" to ninjaGreenSuperPackage,
        "turbo_red" to turboRedPackage,
        "turbo_blue" to turboBluePackage,
        "turbo_green" to turboGreenPackage,
        "turbo_yellow" to turboYellowPackage,
        "turbo_pink" to turboPinkPackage,
        "turbo_blue_centurion" to turboBlueCenturionPackage,
        "lost_galaxy_green" to lostGalaxyGreenBasePackage,
        "lost_galaxy_green_orion" to lostGalaxyGreenOrionPackage,
        "in_space_red" to inSpaceRedPackage,
        "in_space_black" to inSpaceBlackPackage,
        "in_space_blue" to inSpaceBluePackage,
        "in_space_yellow" to inSpaceYellowPackage,
        "in_space_pink" to inSpacePinkPackage,
        "in_space_silver" to inSpaceSilverPackage,
        "mystic_red" to mysticRedPackage,
        "mystic_red_battlizer" to mysticRedBattlizerPackage,
        "mystic_blue" to mysticBluePackage,
        "mystic_green" to mysticGreenPackage,
        // Base Solaris Knight Ranger Form uses newly approved Option B rework sprite in ApprovedRangerArtworkRegistry.
        "mystic_gold_ancient" to mysticGoldAncientPackage,
        "spd_red" to spdRedPackage,
        "spd_blue" to spdBluePackage,
        "spd_green" to spdGreenPackage,
        "spd_shadow" to spdShadowPackage,
        "time_force_pink" to timeForcePinkPackage,
        "time_force_pink_v5" to timeForcePinkV5Package,
        "suit_time_force_pink_vector_cycle" to timeForcePinkVectorCyclePackage,
        PROTOTYPE_ZORD_ID to dragonzordPackage,
        "zord_crimson_beetle" to crimsonBeetleZordPackage,
        "zord_navy_beetle" to navyBeetleZordPackage,
        "combo_ninja_thunder_megazord" to thunderMegazordPackage,
        "zord_samurai_star_chopper" to samuraiStarChopperPackage,
        "zord_samurai_star_battle" to samuraiStarBattlePackage,
        "zord_turbo_red_lightning" to turboRedLightningPackage,
        "zord_turbo_mountain_blaster" to turboMountainBlasterPackage,
        "zord_turbo_desert_thunder" to turboDesertThunderPackage,
        "zord_turbo_dune_star" to turboDuneStarPackage,
        "zord_turbo_wind_chaser" to turboWindChaserPackage,
        "zord_robo_racer_cruiser" to roboRacerCruiserPackage,
        "zord_robo_racer_battle" to roboRacerBattlePackage,
        "zord_turbo_megazord" to turboMegazordPackage,
        "zord_white_falcon" to whiteFalconZordPackage,
        "zord_astro_megaship" to astroMegashipZordPackage,
        "zord_astro_megazord" to astroMegazordPackage,
        // Solar Streak Megazord (Warrior & Train), Mega Winger (Warrior & Ship), and S.P.D. Delta Squad Megazord use newly approved Option B static sprites in ApprovedRangerArtworkRegistry.
    )

    /**
     * All entity IDs currently registered in the HD Sprite-Sheet Animation Framework.
     */
    fun registeredEntityIds(): Set<String> = builtInPackages.keys + runtimeOverrides.keys

    fun allPackages(): List<HdCharacterAnimPackage> =
        (builtInPackages + runtimeOverrides).values.toList()

    /**
     * Resolves an HD sprite-sheet package for a Ranger, including in-battle Mode Changes
     * (`ninja_green`, `lost_galaxy_green`, `mystic_red`, `mystic_gold`, and `time_force_pink`)
     * and dual-loadout weapon stances (`wpn_time_force_pink_v5`).
     */
    fun resolveRangerPackage(
        rangerId: String,
        suitFormId: String? = null,
        equippedAlternateWeaponId: String? = null,
    ): HdCharacterAnimPackage? {
        if (rangerId == "ninja_green" && suitFormId.equals("suit_ninja_green_super_samurai", ignoreCase = true)) {
            return runtimeOverrides["ninja_green_super"] ?: ninjaGreenSuperPackage
        }
        if (rangerId == "lost_galaxy_green" && suitFormId.equals("suit_lost_galaxy_green_orion", ignoreCase = true)) {
            return runtimeOverrides["lost_galaxy_green_orion"] ?: lostGalaxyGreenOrionPackage
        }
        if (rangerId == "mystic_red" && suitFormId.equals("suit_mystic_red_battlizer", ignoreCase = true)) {
            return runtimeOverrides["mystic_red_battlizer"] ?: mysticRedBattlizerPackage
        }
        if (rangerId == "mystic_gold" && suitFormId.equals("suit_mystic_gold_ancient_mystic", ignoreCase = true)) {
            return runtimeOverrides["mystic_gold_ancient"] ?: mysticGoldAncientPackage
        }
        if (rangerId == "time_force_pink" && suitFormId.equals("suit_time_force_pink_vector_cycle", ignoreCase = true)) {
            return runtimeOverrides["suit_time_force_pink_vector_cycle"] ?: timeForcePinkVectorCyclePackage
        }
        val isBaseClassicSuit = suitFormId.isNullOrBlank() ||
            suitFormId.equals("classic", ignoreCase = true) ||
            suitFormId.equals("standard", ignoreCase = true)
        if (!isBaseClassicSuit) return null
        if (rangerId == "time_force_pink" && equippedAlternateWeaponId == "wpn_time_force_pink_v5") {
            return runtimeOverrides["time_force_pink_v5"] ?: timeForcePinkV5Package
        }
        val pkg = runtimeOverrides[rangerId] ?: builtInPackages[rangerId] ?: return null
        return pkg.takeIf { it.entityClass == HdEntityClass.RANGER }
    }

    /**
     * Resolves an HD sprite-sheet package for a Zord or Megazord, including multi-form Zords
     * (`zord_samurai_star`, `zord_robo_racer`, `zord_astro_megazord`, `zord_solaris_titan`,
     * `zord_mega_winger`, and `zord_delta_squad`).
     */
    fun resolveZordPackage(
        zordId: String,
        formId: String = "",
    ): HdCharacterAnimPackage? {
        if (zordId == "zord_samurai_star" || zordId == "zord_samurai_star_chopper") {
            return if (formId.equals("battle", ignoreCase = true) || formId.equals("megazord", ignoreCase = true)) {
                runtimeOverrides["zord_samurai_star_battle"] ?: samuraiStarBattlePackage
            } else {
                runtimeOverrides["zord_samurai_star_chopper"] ?: samuraiStarChopperPackage
            }
        }
        if (zordId == "zord_samurai_star_battle") {
            return runtimeOverrides["zord_samurai_star_battle"] ?: samuraiStarBattlePackage
        }
        if (zordId == "zord_robo_racer") {
            return if (formId.equals("cruiser", ignoreCase = true) || formId.equals("police", ignoreCase = true)) {
                runtimeOverrides["zord_robo_racer_cruiser"] ?: roboRacerCruiserPackage
            } else {
                runtimeOverrides["zord_robo_racer_battle"] ?: roboRacerBattlePackage
            }
        }
        if (zordId == "zord_robo_racer_cruiser") {
            return runtimeOverrides["zord_robo_racer_cruiser"] ?: roboRacerCruiserPackage
        }
        if (zordId == "zord_robo_racer_battle") {
            return runtimeOverrides["zord_robo_racer_battle"] ?: roboRacerBattlePackage
        }
        if (zordId == "zord_astro_megazord") {
            return if (formId.equals("megaship", ignoreCase = true) || formId.equals("ship", ignoreCase = true)) {
                runtimeOverrides["zord_astro_megaship"] ?: astroMegashipZordPackage
            } else {
                runtimeOverrides["zord_astro_megazord"] ?: astroMegazordPackage
            }
        }
        if (zordId == "zord_astro_megaship") {
            return runtimeOverrides["zord_astro_megaship"] ?: astroMegashipZordPackage
        }
        // Solar Streak Megazord (Warrior & Train) uses newly approved Option B sprites via ApprovedRangerArtworkRegistry
        // (runtimeOverrides still honored if custom animation sheets are later supplied).
        if (zordId == "zord_solaris_titan" || zordId == "zord_solar_streak_combat") {
            return if (formId.equals("vehicle", ignoreCase = true) || formId.equals("train", ignoreCase = true)) {
                runtimeOverrides["zord_solar_streak_vehicle"]
            } else {
                runtimeOverrides["zord_solar_streak_combat"]
            }
        }
        if (zordId == "zord_solar_streak_vehicle") {
            return runtimeOverrides["zord_solar_streak_vehicle"]
        }
        // Mega Winger Warrior & Ship use newly approved Option B sprites via ApprovedRangerArtworkRegistry
        // (runtimeOverrides still honored if custom animation sheets are later supplied).
        if (zordId == "zord_mega_winger" || zordId == "zord_mega_winger_warrior") {
            return if (formId.equals("ship", ignoreCase = true) || formId.equals("fighter", ignoreCase = true) || formId.equals("vehicle", ignoreCase = true)) {
                runtimeOverrides["zord_mega_winger_ship"]
            } else {
                runtimeOverrides["zord_mega_winger_warrior"]
            }
        }
        if (zordId == "zord_mega_winger_ship") {
            return runtimeOverrides["zord_mega_winger_ship"]
        }
        // Delta Squad Megazord uses newly approved Option B v2 sprite via ApprovedRangerArtworkRegistry
        // (runtimeOverrides still honored if custom animation sheets are later supplied).
        if (zordId == "zord_delta_squad") {
            return runtimeOverrides["zord_delta_squad"]
        }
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
     * Maps existing Ranger combat & presentation states cleanly into all [HdRangerAnimState] values
     * (including [HdRangerAnimState.MODE_TRANSFORM] for in-battle Mode Changes).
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
        if (vfxKind == VfxKind.MODE_CHANGE) {
            return HdRangerAnimState.MODE_TRANSFORM
        }
        if (category == RangerAnimCategory.DEFENSIVE_REACTION ||
            abilityName?.lowercase()?.contains("mystic seal") == true
        ) {
            return HdRangerAnimState.BLOCK_REACTION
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
                vfxKind == VfxKind.COMBO -> HdRangerAnimState.COMBO_SEQUENCE
                vfxKind == VfxKind.ULTIMATE ||
                    lowerName.contains("resonance") ||
                    lowerName.contains("academy") ||
                    lowerName.contains("overdrive") ||
                    lowerName.contains("supernova") ||
                    lowerName.contains("final strike") ||
                    lowerName.contains("phoenix inferno") ||
                    lowerName.contains("decree") ||
                    lowerName.contains("time strike") ||
                    lowerName.contains("millennium") ||
                    lowerName.contains("paradox") ||
                    lowerName.contains("vector volley") -> HdRangerAnimState.ULTIMATE_ABILITY
                lowerName.contains("melody") ||
                    lowerName.contains("flute") ||
                    lowerName.contains("cataclysm") ||
                    lowerName.contains("tempest") ||
                    lowerName.contains("redline") ||
                    lowerName.contains("drift") ||
                    lowerName.contains("siege") ||
                    lowerName.contains("slipstream") ||
                    lowerName.contains("firestorm") ||
                    lowerName.contains("wing inferno") ||
                    lowerName.contains("flame surge") ||
                    lowerName.contains("chronos") ||
                    lowerName.contains("stasis") ||
                    lowerName.contains("chrono") ||
                    vfxKind == VfxKind.SPECIAL ||
                    vfxKind == VfxKind.GRID_POWER ||
                    category == RangerAnimCategory.SIGNATURE_ATTACK -> HdRangerAnimState.UNIQUE_ABILITY
                vfxKind == VfxKind.WEAPON_ABILITY ||
                    lowerName.contains("dagger") ||
                    lowerName.contains("blaster") ||
                    lowerName.contains("staff spark") ||
                    lowerName.contains("magi staff") ||
                    lowerName.contains("phoenix fire slash") ||
                    lowerName.contains("twin slash") ||
                    lowerName.contains("lightning slash") ||
                    lowerName.contains("cannon") ||
                    lowerName.contains("charger") ||
                    lowerName.contains("wind fire") ||
                    lowerName.contains("synergizer") ||
                    lowerName.contains("baton") ||
                    lowerName.contains("chrono saber") ||
                    lowerName.contains("v5") ||
                    lowerName.contains("vector weapon") ||
                    lowerName.contains("vector cycle") ||
                    category == RangerAnimCategory.WEAPON_ATTACK ||
                    pose == Hd2dRangerAnimPose.ATTACK_RANGED -> HdRangerAnimState.WEAPON_ATTACK
                else -> HdRangerAnimState.BASIC_GRID_ATTACK
            }
        }
        if (category == RangerAnimCategory.MOVEMENT ||
            category == RangerAnimCategory.SELECTION ||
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
                    lowerName.contains("beetle cleave") ||
                    lowerName.contains("apex drift") ||
                    lowerName.contains("seismic slam") ||
                    lowerName.contains("fortress drive") ||
                    lowerName.contains("sandstorm nova") ||
                    lowerName.contains("supersonic arc") ||
                    lowerName.contains("spinout") ||
                    lowerName.contains("galactic arrest") -> HdZordAnimState.SPECIAL_ATTACK
                lowerName.contains("drill") ||
                    lowerName.contains("horn ram") ||
                    lowerName.contains("pincer clamp") ||
                    lowerName.contains("horn crusher") ||
                    lowerName.contains("ram") ||
                    lowerName.contains("crush") ||
                    lowerName.contains("plow") ||
                    lowerName.contains("tackle") ||
                    lowerName.contains("clip") ||
                    lowerName.contains("counter-bash") ||
                    lowerName.contains("shield slam") -> HdZordAnimState.DRILL_ATTACK
                lowerName.contains("tail") ||
                    lowerName.contains("horn lunge") ||
                    lowerName.contains("carapace") -> HdZordAnimState.TAIL_ATTACK
                zordAttackType == ZordAttackType.PHYSICAL_STRIKE -> HdZordAnimState.DRILL_ATTACK
                zordAttackType == ZordAttackType.BEAM_CANNON ||
                    lowerName.contains("missile") ||
                    lowerName.contains("rotary") ||
                    lowerName.contains("barrage") ||
                    lowerName.contains("laser") ||
                    lowerName.contains("headlight") ||
                    lowerName.contains("turret") ||
                    lowerName.contains("rail cannon") ||
                    lowerName.contains("foglight") ||
                    lowerName.contains("pulse volley") ||
                    lowerName.contains("superbeam") ||
                    lowerName.contains("siren barrage") -> HdZordAnimState.BASIC_ATTACK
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

    /**
     * Computes a smooth normalized `0f..1f` loop phase from a monotonic elapsed millisecond clock
     * paced strictly to the sequence's authored [HdAnimSequenceMeta.totalDurationMs], so high-fluidity
     * 16–32 frame animations play at their exact authored FPS rather than a hardcoded global timer.
     */
    fun resolveLoopPhaseForSequence(
        sequence: HdAnimSequenceMeta?,
        elapsedMs: Long,
        staggerFraction: Float = 0f,
        fallbackLoopPhase: Float = 0f,
    ): Float {
        val dur = sequence?.totalDurationMs ?: return ((fallbackLoopPhase % 1f) + 1f) % 1f
        if (dur <= 0) return 0f
        val raw = (elapsedMs.toDouble() / dur.toDouble()) + staggerFraction.toDouble()
        val wrapped = raw - kotlin.math.floor(raw)
        return wrapped.toFloat().coerceIn(0f, 0.9999f)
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
