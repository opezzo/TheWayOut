package com.example.ui.hd2d.anim

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Full multi-frame 256×256-cell HD Sprite-Sheet Animation Packages for the 16 newly built
 * Option B Rangers, Mode Changes, and Zords/Megazords:
 * - In Space Silver (`in_space_silver`)
 * - Mystic Force Base 4 + 2 Mode Changes (`mystic_red`, `mystic_red_battlizer`, `mystic_blue`,
 *   `mystic_green`, `mystic_gold`, `mystic_gold_ancient`)
 * - S.P.D. Updated Weapons 4 (`spd_red`, `spd_blue`, `spd_green`, `spd_shadow`)
 * - Transformable & Combined Zords (`zord_solar_streak_vehicle`, `zord_solar_streak_combat`,
 *   `zord_mega_winger_ship`, `zord_mega_winger_warrior`, `zord_delta_squad`)
 */
object HdMysticSpaceSpdSpritePackages {

    private fun buildModeTransformSequence(
        displayName: String,
        @DrawableRes drawableRes: Int,
        resourceName: String,
        md5Hash: String,
    ): HdAnimSequenceMeta = HdAnimSequenceMeta(
        stateKey = HdRangerAnimState.MODE_TRANSFORM.stateKey,
        displayName = displayName,
        atlas = HdAtlasSheetMeta(
            drawableRes = drawableRes,
            resourceName = resourceName,
            md5Hash = md5Hash,
            atlasWidthPx = 1024,
            atlasHeightPx = 1024,
            columns = 4,
            rows = 4,
            frameCount = 16,
        ),
        nominalFps = 13f,
        looping = false,
        nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        frames = listOf(
            HdAnimFrameMeta(0, 75),
            HdAnimFrameMeta(1, 70),
            HdAnimFrameMeta(2, 70, vfxCue = HdVfxCueType.RANGER_GRID_SPARK, vfxAnchorX = 0.50f, vfxAnchorY = 0.50f, vfxIntensity = 0.60f),
            HdAnimFrameMeta(3, 65),
            HdAnimFrameMeta(4, 65, vfxCue = HdVfxCueType.RANGER_RESONANCE_SURGE, vfxAnchorX = 0.50f, vfxAnchorY = 0.46f, vfxIntensity = 0.80f),
            HdAnimFrameMeta(5, 60, vfxCue = HdVfxCueType.RANGER_RESONANCE_SURGE, vfxAnchorX = 0.50f, vfxAnchorY = 0.46f, vfxIntensity = 0.92f),
            HdAnimFrameMeta(6, 55, vfxCue = HdVfxCueType.RANGER_IMPACT_FLASH, vfxAnchorX = 0.50f, vfxAnchorY = 0.44f, vfxIntensity = 1.0f, isImpactFrame = true),
            HdAnimFrameMeta(7, 55, vfxCue = HdVfxCueType.RANGER_IMPACT_FLASH, vfxAnchorX = 0.50f, vfxAnchorY = 0.44f, vfxIntensity = 1.0f, isImpactFrame = true),
            HdAnimFrameMeta(8, 60, vfxCue = HdVfxCueType.RANGER_RESONANCE_SURGE, vfxAnchorX = 0.50f, vfxAnchorY = 0.44f, vfxIntensity = 0.95f, isImpactFrame = true),
            HdAnimFrameMeta(9, 65, vfxCue = HdVfxCueType.RANGER_VICTORY_SHINE, vfxAnchorX = 0.50f, vfxAnchorY = 0.36f, vfxIntensity = 0.88f),
            HdAnimFrameMeta(10, 70, vfxCue = HdVfxCueType.RANGER_VICTORY_SHINE, vfxAnchorX = 0.50f, vfxAnchorY = 0.34f, vfxIntensity = 0.72f),
            HdAnimFrameMeta(11, 75),
            HdAnimFrameMeta(12, 80),
            HdAnimFrameMeta(13, 80),
            HdAnimFrameMeta(14, 85),
            HdAnimFrameMeta(15, 90),
        ),
    )

    val mysticRedBattlizerTransformSequence: HdAnimSequenceMeta by lazy {
        HdAnimSequenceMeta(
            stateKey = HdRangerAnimState.MODE_TRANSFORM.stateKey,
            displayName = "Red Dragon Fire Battlizer Ignition",
            atlas = HdAtlasSheetMeta(
                drawableRes = R.drawable.hd_anim_mystic_red_mode_transform,
                resourceName = "hd_anim_mystic_red_mode_transform",
                md5Hash = "82c44919d4e168976aad24342e6c9392",
                atlasWidthPx = 1024,
                atlasHeightPx = 1536,
                columns = 4,
                rows = 6,
                frameCount = 24,
            ),
            nominalFps = 18f,
            looping = false,
            nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            frames = List(24) { idx ->
                val dur = when (idx) {
                    in 0..5 -> 62
                    in 6..10 -> 54
                    in 11..13 -> 52
                    in 14..18 -> 56
                    else -> 64
                }
                val cue = when (idx) {
                    in 2..5 -> HdVfxCueType.RANGER_GRID_SPARK
                    in 6..10 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                    in 11..13 -> HdVfxCueType.RANGER_MODE_TRANSFORM_FLASH
                    in 14..18 -> HdVfxCueType.RANGER_VICTORY_SHINE
                    else -> HdVfxCueType.NONE
                }
                val intensity = when (idx) {
                    12 -> 1.0f
                    11, 13 -> 0.94f
                    in 6..10 -> 0.78f
                    in 14..18 -> 0.72f
                    in 2..5 -> 0.50f
                    else -> 0f
                }
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = dur,
                    vfxCue = cue,
                    vfxAnchorX = 0.50f,
                    vfxAnchorY = if (idx in 11..13) 0.46f else 0.50f,
                    vfxIntensity = intensity,
                    isImpactFrame = idx == 11 || idx == 12 || idx == 13,
                )
            },
        )
    }

    private fun buildExpandedMysticRedSequences(
        prefix: String,
        basicAttackName: String,
        weaponAttackName: String,
        uniqueAbilityName: String,
        ultimateAbilityName: String,
        comboName: String,
        victoryName: String,
        @DrawableRes standardIdleRes: Int,
        standardIdleMd5: String,
        @DrawableRes battleIdleRes: Int,
        battleIdleMd5: String,
        @DrawableRes basicAttackRes: Int,
        basicAttackMd5: String,
        @DrawableRes weaponAttackRes: Int,
        weaponAttackMd5: String,
        @DrawableRes uniqueAbilityRes: Int,
        uniqueAbilityMd5: String,
        @DrawableRes ultimateAbilityRes: Int,
        ultimateAbilityMd5: String,
        @DrawableRes hitReactionRes: Int,
        hitReactionMd5: String,
        @DrawableRes blockReactionRes: Int,
        blockReactionMd5: String,
        @DrawableRes comboSequenceRes: Int,
        comboSequenceMd5: String,
        @DrawableRes victoryRes: Int,
        victoryMd5: String,
        @DrawableRes defeatRes: Int,
        defeatMd5: String,
        modeTransformSequence: HdAnimSequenceMeta,
    ): Map<String, HdAnimSequenceMeta> = linkedMapOf(
        // 1. Standard Idle — 16 frames (4x4 = 1024x1024)
        HdRangerAnimState.STANDARD_IDLE.stateKey to HdAnimSequenceMeta(
            stateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            displayName = "Standard Idle",
            atlas = HdAtlasSheetMeta(
                drawableRes = standardIdleRes,
                resourceName = "hd_anim_${prefix}_standard_idle",
                md5Hash = standardIdleMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 1024,
                columns = 4,
                rows = 4,
                frameCount = 16,
            ),
            nominalFps = 16f,
            frames = List(16) { idx -> HdAnimFrameMeta(frameIndex = idx, durationMs = 64) },
            looping = true,
        ),
        // 2. Combat Idle — 16 frames (4x4 = 1024x1024)
        HdRangerAnimState.BATTLE_IDLE.stateKey to HdAnimSequenceMeta(
            stateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            displayName = "Battle-Ready Idle",
            atlas = HdAtlasSheetMeta(
                drawableRes = battleIdleRes,
                resourceName = "hd_anim_${prefix}_battle_idle",
                md5Hash = battleIdleMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 1024,
                columns = 4,
                rows = 4,
                frameCount = 16,
            ),
            nominalFps = 18f,
            frames = List(16) { idx ->
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (idx == 0 || idx == 8) 60 else 54,
                    vfxCue = if (idx == 4 || idx == 12) HdVfxCueType.RANGER_GRID_SPARK else HdVfxCueType.NONE,
                    vfxAnchorX = 0.28f,
                    vfxAnchorY = 0.44f,
                    vfxIntensity = if (idx == 4 || idx == 12) 0.44f else 0f,
                )
            },
            looping = true,
        ),
        // 3. Basic Grid Attack — 16 frames (4x4 = 1024x1024)
        HdRangerAnimState.BASIC_GRID_ATTACK.stateKey to HdAnimSequenceMeta(
            stateKey = HdRangerAnimState.BASIC_GRID_ATTACK.stateKey,
            displayName = basicAttackName,
            atlas = HdAtlasSheetMeta(
                drawableRes = basicAttackRes,
                resourceName = "hd_anim_${prefix}_basic_grid_attack",
                md5Hash = basicAttackMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 1024,
                columns = 4,
                rows = 4,
                frameCount = 16,
            ),
            nominalFps = 20f,
            frames = List(16) { idx ->
                val dur = when (idx) {
                    in 0..3 -> 52
                    in 4..9 -> 44
                    else -> 50
                }
                val cue = when (idx) {
                    5, 6, 9, 10 -> HdVfxCueType.RANGER_GRID_SPARK
                    7, 8 -> HdVfxCueType.RANGER_IMPACT_FLASH
                    else -> HdVfxCueType.NONE
                }
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = dur,
                    vfxCue = cue,
                    vfxAnchorX = 0.84f,
                    vfxAnchorY = 0.48f,
                    vfxIntensity = if (idx == 7 || idx == 8) 1.0f else if (cue != HdVfxCueType.NONE) 0.65f else 0f,
                    isImpactFrame = idx == 7 || idx == 8,
                )
            },
            looping = false,
            nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        ),
        // 4. Weapon Attack — 16 frames (4x4 = 1024x1024)
        HdRangerAnimState.WEAPON_ATTACK.stateKey to HdAnimSequenceMeta(
            stateKey = HdRangerAnimState.WEAPON_ATTACK.stateKey,
            displayName = weaponAttackName,
            atlas = HdAtlasSheetMeta(
                drawableRes = weaponAttackRes,
                resourceName = "hd_anim_${prefix}_weapon_attack",
                md5Hash = weaponAttackMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 1024,
                columns = 4,
                rows = 4,
                frameCount = 16,
            ),
            nominalFps = 21f,
            frames = List(16) { idx ->
                val dur = when (idx) {
                    in 0..4 -> 50
                    in 5..10 -> 42
                    else -> 48
                }
                val cue = when (idx) {
                    in 5..11 -> HdVfxCueType.RANGER_WEAPON_SLASH
                    else -> HdVfxCueType.NONE
                }
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = dur,
                    vfxCue = cue,
                    vfxAnchorX = 0.80f,
                    vfxAnchorY = 0.50f,
                    vfxIntensity = when (idx) {
                        7, 8, 9 -> 1.0f
                        5, 6, 10, 11 -> 0.68f
                        else -> 0f
                    },
                    isImpactFrame = idx == 7 || idx == 8 || idx == 9,
                )
            },
            looping = false,
            nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        ),
        // 5. Unique Ability — 20 frames (4x5 = 1024x1280)
        HdRangerAnimState.UNIQUE_ABILITY.stateKey to HdAnimSequenceMeta(
            stateKey = HdRangerAnimState.UNIQUE_ABILITY.stateKey,
            displayName = uniqueAbilityName,
            atlas = HdAtlasSheetMeta(
                drawableRes = uniqueAbilityRes,
                resourceName = "hd_anim_${prefix}_unique_ability",
                md5Hash = uniqueAbilityMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 1280,
                columns = 4,
                rows = 5,
                frameCount = 20,
            ),
            nominalFps = 20f,
            frames = List(20) { idx ->
                val dur = when (idx) {
                    in 0..5 -> 52
                    in 6..15 -> 46
                    else -> 50
                }
                val cue = when (idx) {
                    in 2..6 -> HdVfxCueType.RANGER_GRID_SPARK
                    in 7..15 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                    else -> HdVfxCueType.NONE
                }
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = dur,
                    vfxCue = cue,
                    vfxAnchorX = 0.78f,
                    vfxAnchorY = 0.48f,
                    vfxIntensity = if (idx in 9..13) 0.96f else if (cue != HdVfxCueType.NONE) 0.64f else 0f,
                    isImpactFrame = idx == 10 || idx == 12,
                )
            },
            looping = false,
            nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        ),
        // 6. Ultimate Ability — 24 frames (4x6 = 1024x1536)
        HdRangerAnimState.ULTIMATE_ABILITY.stateKey to HdAnimSequenceMeta(
            stateKey = HdRangerAnimState.ULTIMATE_ABILITY.stateKey,
            displayName = ultimateAbilityName,
            atlas = HdAtlasSheetMeta(
                drawableRes = ultimateAbilityRes,
                resourceName = "hd_anim_${prefix}_ultimate_ability",
                md5Hash = ultimateAbilityMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 1536,
                columns = 4,
                rows = 6,
                frameCount = 24,
            ),
            nominalFps = 22f,
            frames = List(24) { idx ->
                val dur = when (idx) {
                    in 0..5 -> 50
                    in 6..11 -> 46
                    in 12..19 -> 42
                    else -> 50
                }
                val cue = when (idx) {
                    in 3..11 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                    in 12..19 -> HdVfxCueType.RANGER_WEAPON_SLASH
                    else -> HdVfxCueType.NONE
                }
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = dur,
                    vfxCue = cue,
                    vfxAnchorX = if (idx < 12) 0.56f else 0.84f,
                    vfxAnchorY = if (idx < 12) 0.44f else 0.52f,
                    vfxIntensity = if (idx in 14..17) 1.0f else if (cue != HdVfxCueType.NONE) 0.78f else 0f,
                    isImpactFrame = idx == 14 || idx == 16 || idx == 17,
                )
            },
            looping = false,
            nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        ),
        // 7. Hit Reaction — 12 frames (4x3 = 1024x768)
        HdRangerAnimState.HIT_REACTION.stateKey to HdAnimSequenceMeta(
            stateKey = HdRangerAnimState.HIT_REACTION.stateKey,
            displayName = "Hit Reaction",
            atlas = HdAtlasSheetMeta(
                drawableRes = hitReactionRes,
                resourceName = "hd_anim_${prefix}_hit_reaction",
                md5Hash = hitReactionMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 768,
                columns = 4,
                rows = 3,
                frameCount = 12,
            ),
            nominalFps = 20f,
            frames = List(12) { idx ->
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (idx <= 3) 46 else 52,
                    vfxCue = if (idx <= 3) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE,
                    vfxAnchorX = 0.56f,
                    vfxAnchorY = 0.48f,
                    vfxIntensity = if (idx <= 1) 0.96f else if (idx <= 3) 0.60f else 0f,
                    isImpactFrame = idx == 0 || idx == 1,
                )
            },
            looping = false,
            nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        ),
        // 8. Block Reaction — 12 frames (4x3 = 1024x768)
        HdRangerAnimState.BLOCK_REACTION.stateKey to HdAnimSequenceMeta(
            stateKey = HdRangerAnimState.BLOCK_REACTION.stateKey,
            displayName = "Mystic Seal Block",
            atlas = HdAtlasSheetMeta(
                drawableRes = blockReactionRes,
                resourceName = "hd_anim_${prefix}_block_reaction",
                md5Hash = blockReactionMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 768,
                columns = 4,
                rows = 3,
                frameCount = 12,
            ),
            nominalFps = 20f,
            frames = List(12) { idx ->
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (idx in 2..7) 52 else 46,
                    vfxCue = if (idx in 1..9) HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK else HdVfxCueType.NONE,
                    vfxAnchorX = 0.72f,
                    vfxAnchorY = 0.52f,
                    vfxIntensity = if (idx in 3..6) 0.95f else if (idx in 1..9) 0.62f else 0f,
                    isImpactFrame = idx == 3 || idx == 4,
                )
            },
            looping = false,
            nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        ),
        // 9. Combo Sequence — 24 frames (4x6 = 1024x1536)
        HdRangerAnimState.COMBO_SEQUENCE.stateKey to HdAnimSequenceMeta(
            stateKey = HdRangerAnimState.COMBO_SEQUENCE.stateKey,
            displayName = comboName,
            atlas = HdAtlasSheetMeta(
                drawableRes = comboSequenceRes,
                resourceName = "hd_anim_${prefix}_combo_sequence",
                md5Hash = comboSequenceMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 1536,
                columns = 4,
                rows = 6,
                frameCount = 24,
            ),
            nominalFps = 22f,
            frames = List(24) { idx ->
                val isHit1 = idx == 3 || idx == 4
                val isHit2 = idx == 10 || idx == 11
                val isHit3 = idx == 17 || idx == 18
                val cue = when {
                    idx in 2..5 -> HdVfxCueType.RANGER_GRID_SPARK
                    idx in 9..12 -> HdVfxCueType.RANGER_WEAPON_SLASH
                    idx in 15..19 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                    else -> HdVfxCueType.NONE
                }
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (isHit1 || isHit2 || isHit3) 42 else 46,
                    vfxCue = cue,
                    vfxAnchorX = 0.84f,
                    vfxAnchorY = if (idx in 9..12) 0.36f else 0.50f,
                    vfxIntensity = if (isHit3) 1.0f else if (isHit1 || isHit2) 0.88f else if (cue != HdVfxCueType.NONE) 0.58f else 0f,
                    isImpactFrame = isHit1 || isHit2 || isHit3,
                )
            },
            looping = false,
            nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        ),
        // 10. Victory — 16 frames (4x4 = 1024x1024)
        HdRangerAnimState.VICTORY.stateKey to HdAnimSequenceMeta(
            stateKey = HdRangerAnimState.VICTORY.stateKey,
            displayName = victoryName,
            atlas = HdAtlasSheetMeta(
                drawableRes = victoryRes,
                resourceName = "hd_anim_${prefix}_victory",
                md5Hash = victoryMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 1024,
                columns = 4,
                rows = 4,
                frameCount = 16,
            ),
            nominalFps = 16f,
            frames = List(16) { idx ->
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (idx >= 7) 68 else 58,
                    vfxCue = if (idx in 6..14) HdVfxCueType.RANGER_VICTORY_SHINE else HdVfxCueType.NONE,
                    vfxAnchorX = 0.32f,
                    vfxAnchorY = 0.22f,
                    vfxIntensity = if (idx in 8..13) 0.88f else if (idx in 6..14) 0.55f else 0f,
                )
            },
            looping = true,
        ),
        // 11. Defeat — 16 frames (4x4 = 1024x1024)
        HdRangerAnimState.DEFEAT.stateKey to HdAnimSequenceMeta(
            stateKey = HdRangerAnimState.DEFEAT.stateKey,
            displayName = "Defeat",
            atlas = HdAtlasSheetMeta(
                drawableRes = defeatRes,
                resourceName = "hd_anim_${prefix}_defeat",
                md5Hash = defeatMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 1024,
                columns = 4,
                rows = 4,
                frameCount = 16,
            ),
            nominalFps = 16f,
            frames = List(16) { idx ->
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (idx <= 4) 56 else 68,
                    vfxCue = if (idx <= 2) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE,
                    vfxAnchorX = 0.52f,
                    vfxAnchorY = 0.52f,
                    vfxIntensity = if (idx == 0) 0.85f else if (idx <= 2) 0.52f else 0f,
                    isImpactFrame = idx == 0,
                )
            },
            looping = false,
            holdLastFrame = true,
            nextStateKey = null,
        ),
        // 12. Mode Transformation — 24 frames (4x6 = 1024x1536)
        HdRangerAnimState.MODE_TRANSFORM.stateKey to modeTransformSequence,
    )

    val mysticGoldAncientTransformSequence: HdAnimSequenceMeta by lazy {
        buildModeTransformSequence(
            displayName = "Ancient Mystic Mode Awakening",
            drawableRes = R.drawable.hd_anim_mystic_gold_mode_transform,
            resourceName = "hd_anim_mystic_gold_mode_transform",
            md5Hash = "9fd671d08a51e1bc3a539d6a72eee60c",
        )
    }

    val inSpaceSilverPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "in_space_silver",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Zhane — Silver Space Ranger",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/in_space_silver",
            sequences = HdInSpaceAndGalaxySpritePackages.buildRangerSequences(
                prefix = "in_space_silver",
                basicAttackName = "KO-35 Flash Strike",
                weaponAttackName = "Super Silverizer Slash",
                uniqueAbilityName = "Silverizer Blaster Barrage",
                ultimateAbilityName = "Supernova Silverizer Breaker",
                victoryName = "In Space Silver Victory",
                standardIdleRes = R.drawable.hd_anim_in_space_silver_standard_idle,
                standardIdleMd5 = "31950037f1c85479881592ac6387f4f0",
                battleIdleRes = R.drawable.hd_anim_in_space_silver_battle_idle,
                battleIdleMd5 = "a83642138b9c0746d5d51dd881700081",
                basicAttackRes = R.drawable.hd_anim_in_space_silver_basic_grid_attack,
                basicAttackMd5 = "e6ead89dd5730213aa0f389fd5c41e95",
                weaponAttackRes = R.drawable.hd_anim_in_space_silver_weapon_attack,
                weaponAttackMd5 = "a4102dd190c5aec4eafe0f9d1c4701fb",
                uniqueAbilityRes = R.drawable.hd_anim_in_space_silver_unique_ability,
                uniqueAbilityMd5 = "33d75313a38ba8713afb3045938bbdd6",
                ultimateAbilityRes = R.drawable.hd_anim_in_space_silver_ultimate_ability,
                ultimateAbilityMd5 = "d2c1966ed453992140e63d44b77f1ef9",
                hitReactionRes = R.drawable.hd_anim_in_space_silver_hit_reaction,
                hitReactionMd5 = "57926c9c2a48531037f3c18ddc49ce78",
                victoryRes = R.drawable.hd_anim_in_space_silver_victory,
                victoryMd5 = "a7ce812c89f623875a1210cbfe1105ba",
                defeatRes = R.drawable.hd_anim_in_space_silver_defeat,
                defeatMd5 = "ad895ce39a1eb2ac0c7670b79e9427d1",
            ),
        )
    }

    val mysticRedPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "mystic_red",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Nick Russell — Red Mystic Ranger",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/mystic_red",
            sequences = buildExpandedMysticRedSequences(
                prefix = "mystic_red",
                basicAttackName = "Phoenix Ember Strike",
                weaponAttackName = "Magi Staff Sword Mode Slash",
                uniqueAbilityName = "Galwit Mysto Firestorm",
                ultimateAbilityName = "Phoenix Inferno Seal",
                comboName = "Mystic Phoenix 3-Hit Combo",
                victoryName = "Mystic Force Red Victory",
                standardIdleRes = R.drawable.hd_anim_mystic_red_standard_idle,
                standardIdleMd5 = "5e4578272e462527f867bebea89ca82d",
                battleIdleRes = R.drawable.hd_anim_mystic_red_battle_idle,
                battleIdleMd5 = "126db0b74d70a081bf4a839e8c23ba57",
                basicAttackRes = R.drawable.hd_anim_mystic_red_basic_grid_attack,
                basicAttackMd5 = "78a0e43a574d70bd260d257dd6d3db97",
                weaponAttackRes = R.drawable.hd_anim_mystic_red_weapon_attack,
                weaponAttackMd5 = "adb96f8246f9934e4545ad13701aefc9",
                uniqueAbilityRes = R.drawable.hd_anim_mystic_red_unique_ability,
                uniqueAbilityMd5 = "357659644cc51eabffa2ddbee7955b0d",
                ultimateAbilityRes = R.drawable.hd_anim_mystic_red_ultimate_ability,
                ultimateAbilityMd5 = "08e49271176efb60702f08ea57565f13",
                hitReactionRes = R.drawable.hd_anim_mystic_red_hit_reaction,
                hitReactionMd5 = "3a4e3f6603c75bcf5d7f4c9af51bb04c",
                blockReactionRes = R.drawable.hd_anim_mystic_red_block_reaction,
                blockReactionMd5 = "8970a8890c4d23f8d5b9b480666b2c85",
                comboSequenceRes = R.drawable.hd_anim_mystic_red_combo_sequence,
                comboSequenceMd5 = "492ca990181b24a92cf2d49ff711a2f2",
                victoryRes = R.drawable.hd_anim_mystic_red_victory,
                victoryMd5 = "406430cc6f87388a12ae411fa8088691",
                defeatRes = R.drawable.hd_anim_mystic_red_defeat,
                defeatMd5 = "49ea8cf17553503b28ef4f67f0a20b5d",
                modeTransformSequence = mysticRedBattlizerTransformSequence,
            ),
        )
    }

    val mysticRedBattlizerPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "mystic_red_battlizer",
            entityClass = HdEntityClass.RANGER,
            variantId = "suit_mystic_red_battlizer",
            displayName = "Nick Russell — Red Dragon Fire Ranger",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/mystic_red_battlizer",
            sequences = buildExpandedMysticRedSequences(
                prefix = "mystic_red_battlizer",
                basicAttackName = "Dragon Claw Inferno",
                weaponAttackName = "Twin Fire Heart Staffs",
                uniqueAbilityName = "Dragon Wing Flame Surge",
                ultimateAbilityName = "Red Dragon Fire Final Strike",
                comboName = "Red Dragon Fire 3-Hit Combo",
                victoryName = "Red Dragon Fire Victory",
                standardIdleRes = R.drawable.hd_anim_mystic_red_battlizer_standard_idle,
                standardIdleMd5 = "d94ac3d324636ff75e0b97d850f1c46f",
                battleIdleRes = R.drawable.hd_anim_mystic_red_battlizer_battle_idle,
                battleIdleMd5 = "9a7db80c055a2c6ae778642251af5bcc",
                basicAttackRes = R.drawable.hd_anim_mystic_red_battlizer_basic_grid_attack,
                basicAttackMd5 = "fee7c064cdb94198b03613cacef0e356",
                weaponAttackRes = R.drawable.hd_anim_mystic_red_battlizer_weapon_attack,
                weaponAttackMd5 = "3caa529f6210841459346baf41699979",
                uniqueAbilityRes = R.drawable.hd_anim_mystic_red_battlizer_unique_ability,
                uniqueAbilityMd5 = "2aaa6429d75a012300f3bde7ddb3b037",
                ultimateAbilityRes = R.drawable.hd_anim_mystic_red_battlizer_ultimate_ability,
                ultimateAbilityMd5 = "c971651646ae7ae1f5c984acd699c82c",
                hitReactionRes = R.drawable.hd_anim_mystic_red_battlizer_hit_reaction,
                hitReactionMd5 = "3e1f683307d9b0be100589e1937d6ceb",
                blockReactionRes = R.drawable.hd_anim_mystic_red_battlizer_block_reaction,
                blockReactionMd5 = "ec59c1b91ce0918b7fc994ae2b85afb6",
                comboSequenceRes = R.drawable.hd_anim_mystic_red_battlizer_combo_sequence,
                comboSequenceMd5 = "ba2de5efb435b5e578d5f9b16284c99f",
                victoryRes = R.drawable.hd_anim_mystic_red_battlizer_victory,
                victoryMd5 = "f3c3c08c9a1c3f1f33d070d7909c04ef",
                defeatRes = R.drawable.hd_anim_mystic_red_battlizer_defeat,
                defeatMd5 = "71e3743294dea722a9d255ad473c3c26",
                modeTransformSequence = mysticRedBattlizerTransformSequence,
            ),
        )
    }

    val mysticBluePackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "mystic_blue",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Madison Rocca — Blue Mystic Ranger",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/mystic_blue",
            sequences = HdInSpaceAndGalaxySpritePackages.buildRangerSequences(
                prefix = "mystic_blue",
                basicAttackName = "Tidal Veil Strike",
                weaponAttackName = "Blue Magi Staff Cascade",
                uniqueAbilityName = "Mermaid Healing Surge",
                ultimateAbilityName = "Abyssal Hydro Tempest",
                victoryName = "Mystic Force Blue Victory",
                standardIdleRes = R.drawable.hd_anim_mystic_blue_standard_idle,
                standardIdleMd5 = "38eec4b3b50bac464007f44631be451d",
                battleIdleRes = R.drawable.hd_anim_mystic_blue_battle_idle,
                battleIdleMd5 = "1ede732c6576ba3313580e04d2f85d12",
                basicAttackRes = R.drawable.hd_anim_mystic_blue_basic_grid_attack,
                basicAttackMd5 = "2f415c21f5119a77963380c94d443a3d",
                weaponAttackRes = R.drawable.hd_anim_mystic_blue_weapon_attack,
                weaponAttackMd5 = "c56c9be963d004805517610faf46201f",
                uniqueAbilityRes = R.drawable.hd_anim_mystic_blue_unique_ability,
                uniqueAbilityMd5 = "9a65880d219d8dc8c4c56431055b7da4",
                ultimateAbilityRes = R.drawable.hd_anim_mystic_blue_ultimate_ability,
                ultimateAbilityMd5 = "1361e4c309c75320742185d6a3272363",
                hitReactionRes = R.drawable.hd_anim_mystic_blue_hit_reaction,
                hitReactionMd5 = "ea7b2430d7245ff488cfb088b893b6e7",
                victoryRes = R.drawable.hd_anim_mystic_blue_victory,
                victoryMd5 = "98cd983e7f8751c1da22f4fa28ca010c",
                defeatRes = R.drawable.hd_anim_mystic_blue_defeat,
                defeatMd5 = "0728896165dead2e4f74367660cb3974",
            ),
        )
    }

    val mysticGreenPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "mystic_green",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Xander Bly — Green Mystic Ranger",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/mystic_green",
            sequences = HdInSpaceAndGalaxySpritePackages.buildRangerSequences(
                prefix = "mystic_green",
                basicAttackName = "Briar Thorn Crush",
                weaponAttackName = "Magi Staff Axe Mode Cleave",
                uniqueAbilityName = "Minotaur Vine Snare",
                ultimateAbilityName = "Verdant Earth Tremor",
                victoryName = "Mystic Force Green Victory",
                standardIdleRes = R.drawable.hd_anim_mystic_green_standard_idle,
                standardIdleMd5 = "ef2e5d03fc76045a6b819effa2ef2a4b",
                battleIdleRes = R.drawable.hd_anim_mystic_green_battle_idle,
                battleIdleMd5 = "3c4af3e2202c4d51718426c668588524",
                basicAttackRes = R.drawable.hd_anim_mystic_green_basic_grid_attack,
                basicAttackMd5 = "a82ad79b37b9b39b15ce5a9381cdaef9",
                weaponAttackRes = R.drawable.hd_anim_mystic_green_weapon_attack,
                weaponAttackMd5 = "64f2fd9f30db5e60e204ce28c03f4213",
                uniqueAbilityRes = R.drawable.hd_anim_mystic_green_unique_ability,
                uniqueAbilityMd5 = "3c504ac1bd7b81eb6e4f336116cebc03",
                ultimateAbilityRes = R.drawable.hd_anim_mystic_green_ultimate_ability,
                ultimateAbilityMd5 = "97db8d04cd253f61ec44b4526d92e1b9",
                hitReactionRes = R.drawable.hd_anim_mystic_green_hit_reaction,
                hitReactionMd5 = "45daa1bb4a13011bf5c8466cb8998a93",
                victoryRes = R.drawable.hd_anim_mystic_green_victory,
                victoryMd5 = "e52540fce1002f23206889fd701153ec",
                defeatRes = R.drawable.hd_anim_mystic_green_defeat,
                defeatMd5 = "97c7293e3d4d90e6987ae7ddab279269",
            ),
        )
    }

    val mysticGoldPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "mystic_gold",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Daggeron — Solaris Knight",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/mystic_gold",
            sequences = HdInSpaceAndGalaxySpritePackages.buildRangerSequences(
                prefix = "mystic_gold",
                basicAttackName = "Solaris Knight Combo",
                weaponAttackName = "Laser Lamp Jenji Blast",
                uniqueAbilityName = "Solar Ticket Spell Seal",
                ultimateAbilityName = "Solaris Radiant Decree",
                victoryName = "Solaris Knight Victory",
                standardIdleRes = R.drawable.hd_anim_mystic_gold_standard_idle,
                standardIdleMd5 = "e661c45ec83a0b0118d5d1b0bc5de3a4",
                battleIdleRes = R.drawable.hd_anim_mystic_gold_battle_idle,
                battleIdleMd5 = "47eb1d02833863ee3e81042ce8e15a2d",
                basicAttackRes = R.drawable.hd_anim_mystic_gold_basic_grid_attack,
                basicAttackMd5 = "43476539874cf8dd9120a28491b6f5b0",
                weaponAttackRes = R.drawable.hd_anim_mystic_gold_weapon_attack,
                weaponAttackMd5 = "4aed74dfe20968f2fa9eeaac3c93e67f",
                uniqueAbilityRes = R.drawable.hd_anim_mystic_gold_unique_ability,
                uniqueAbilityMd5 = "8a6f7dd2f2dbaa664119d36c1fa0e244",
                ultimateAbilityRes = R.drawable.hd_anim_mystic_gold_ultimate_ability,
                ultimateAbilityMd5 = "b47e6f12113de04b71c065abfa002c3d",
                hitReactionRes = R.drawable.hd_anim_mystic_gold_hit_reaction,
                hitReactionMd5 = "654f18a32708b3b83fdce353cf5f43a0",
                victoryRes = R.drawable.hd_anim_mystic_gold_victory,
                victoryMd5 = "a7e3a8caf64f72e7212fac4619c57199",
                defeatRes = R.drawable.hd_anim_mystic_gold_defeat,
                defeatMd5 = "c2d2456e6b14113e13eede5477c4d10c",
                modeTransformEntry = HdRangerAnimState.MODE_TRANSFORM.stateKey to mysticGoldAncientTransformSequence,
            ),
        )
    }

    val mysticGoldAncientPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "mystic_gold_ancient",
            entityClass = HdEntityClass.RANGER,
            variantId = "suit_mystic_gold_ancient_mystic",
            displayName = "Daggeron — Ancient Mystic Mode",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/mystic_gold_ancient",
            sequences = HdInSpaceAndGalaxySpritePackages.buildRangerSequences(
                prefix = "mystic_gold_ancient",
                basicAttackName = "Celestial Solar Blade Strike",
                weaponAttackName = "Heavenly Sunflare Slash",
                uniqueAbilityName = "Radiant Winged Sanctuary",
                ultimateAbilityName = "Ancient Mystic Sunburst",
                victoryName = "Ancient Mystic Victory",
                standardIdleRes = R.drawable.hd_anim_mystic_gold_ancient_standard_idle,
                standardIdleMd5 = "84a24351b66bbaf1929b39160c9213ad",
                battleIdleRes = R.drawable.hd_anim_mystic_gold_ancient_battle_idle,
                battleIdleMd5 = "f7808be7c44a1d5bd15be7e439a5c893",
                basicAttackRes = R.drawable.hd_anim_mystic_gold_ancient_basic_grid_attack,
                basicAttackMd5 = "033556b4233afcd69848e4649e77f79c",
                weaponAttackRes = R.drawable.hd_anim_mystic_gold_ancient_weapon_attack,
                weaponAttackMd5 = "dd6df67f6bfad3c41af953f386241075",
                uniqueAbilityRes = R.drawable.hd_anim_mystic_gold_ancient_unique_ability,
                uniqueAbilityMd5 = "3bf32de992e436fe5be4e1bb6c1a7f68",
                ultimateAbilityRes = R.drawable.hd_anim_mystic_gold_ancient_ultimate_ability,
                ultimateAbilityMd5 = "be68d28ed4bb475ea5fdeb07a57ae9c3",
                hitReactionRes = R.drawable.hd_anim_mystic_gold_ancient_hit_reaction,
                hitReactionMd5 = "18299933dd6914b842e180d9d9a161ec",
                victoryRes = R.drawable.hd_anim_mystic_gold_ancient_victory,
                victoryMd5 = "4fca7b87d46653ce9baf64dcaa22b460",
                defeatRes = R.drawable.hd_anim_mystic_gold_ancient_defeat,
                defeatMd5 = "7ee6e90d3df3b083f8948743fab267d8",
                modeTransformEntry = HdRangerAnimState.MODE_TRANSFORM.stateKey to mysticGoldAncientTransformSequence,
            ),
        )
    }

    val spdRedPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "spd_red",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Jack Landors — S.P.D. Red Ranger",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/spd_red",
            sequences = HdInSpaceAndGalaxySpritePackages.buildRangerSequences(
                prefix = "spd_red",
                basicAttackName = "Phase-Through Strike",
                weaponAttackName = "Delta Blaster Combo Shot",
                uniqueAbilityName = "B-Squad Suppressing Volley",
                ultimateAbilityName = "Judgment Mode Containment",
                victoryName = "S.P.D. Red Victory",
                standardIdleRes = R.drawable.hd_anim_spd_red_standard_idle,
                standardIdleMd5 = "13e6cccaf58bde255d7cd86421894274",
                battleIdleRes = R.drawable.hd_anim_spd_red_battle_idle,
                battleIdleMd5 = "1a6d5db93670d3f5f0bcdd39da1a21d9",
                basicAttackRes = R.drawable.hd_anim_spd_red_basic_grid_attack,
                basicAttackMd5 = "4e95558bb313069b246c2c422770d27d",
                weaponAttackRes = R.drawable.hd_anim_spd_red_weapon_attack,
                weaponAttackMd5 = "358be6fe79d7eb86747dfe00b576a380",
                uniqueAbilityRes = R.drawable.hd_anim_spd_red_unique_ability,
                uniqueAbilityMd5 = "dc49e863fb6d686db1cd3416a55fd8c0",
                ultimateAbilityRes = R.drawable.hd_anim_spd_red_ultimate_ability,
                ultimateAbilityMd5 = "65685d3061dbf4e1a7778293eb967af2",
                hitReactionRes = R.drawable.hd_anim_spd_red_hit_reaction,
                hitReactionMd5 = "85a00cb526444a1318220f203f24a893",
                victoryRes = R.drawable.hd_anim_spd_red_victory,
                victoryMd5 = "f3d87ac7c7dcc7cae15d5cca9279e142",
                defeatRes = R.drawable.hd_anim_spd_red_defeat,
                defeatMd5 = "1d13bec3c1c35580e026baa1b860986a",
            ),
        )
    }

    val spdBluePackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "spd_blue",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Sky Tate — S.P.D. Blue Ranger",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/spd_blue",
            sequences = HdInSpaceAndGalaxySpritePackages.buildRangerSequences(
                prefix = "spd_blue",
                basicAttackName = "Tactical Baton Strike",
                weaponAttackName = "Deltamax Striker Combo",
                uniqueAbilityName = "Force-Field Aegis Pulse",
                ultimateAbilityName = "Delta Barrier Overdrive",
                victoryName = "S.P.D. Blue Victory",
                standardIdleRes = R.drawable.hd_anim_spd_blue_standard_idle,
                standardIdleMd5 = "a248dfbab8fdf85393927d4946b532b4",
                battleIdleRes = R.drawable.hd_anim_spd_blue_battle_idle,
                battleIdleMd5 = "43a0a062479632790d1574dd1490994f",
                basicAttackRes = R.drawable.hd_anim_spd_blue_basic_grid_attack,
                basicAttackMd5 = "fead1717cb2ce052fb56e78e49506a39",
                weaponAttackRes = R.drawable.hd_anim_spd_blue_weapon_attack,
                weaponAttackMd5 = "c3b2bfa6c9ac8cc7222c98380c9b5b77",
                uniqueAbilityRes = R.drawable.hd_anim_spd_blue_unique_ability,
                uniqueAbilityMd5 = "ac588e80c1a73e85b006db3b9ebcdd87",
                ultimateAbilityRes = R.drawable.hd_anim_spd_blue_ultimate_ability,
                ultimateAbilityMd5 = "a95eab1be56ba112d96963efb7de74e7",
                hitReactionRes = R.drawable.hd_anim_spd_blue_hit_reaction,
                hitReactionMd5 = "806362adefd11605c6d0a639bb6f1927",
                victoryRes = R.drawable.hd_anim_spd_blue_victory,
                victoryMd5 = "4766cf85eabb0e27083f69bcaee243db",
                defeatRes = R.drawable.hd_anim_spd_blue_defeat,
                defeatMd5 = "2fe0d2451337a8e7e4facd9f4b9834bf",
            ),
        )
    }

    val spdGreenPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "spd_green",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Bridge Carson — S.P.D. Green Ranger",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/spd_green",
            sequences = HdInSpaceAndGalaxySpritePackages.buildRangerSequences(
                prefix = "spd_green",
                basicAttackName = "Aura Read Counter",
                weaponAttackName = "Green Deltamax Striker",
                uniqueAbilityName = "Psychometry Scan Surge",
                ultimateAbilityName = "Buttery Emerald Judgment",
                victoryName = "S.P.D. Green Victory",
                standardIdleRes = R.drawable.hd_anim_spd_green_standard_idle,
                standardIdleMd5 = "78b4e059cfa6088197553f569bb8c124",
                battleIdleRes = R.drawable.hd_anim_spd_green_battle_idle,
                battleIdleMd5 = "aab324bbd9ffa6ca19d8fc8857480d08",
                basicAttackRes = R.drawable.hd_anim_spd_green_basic_grid_attack,
                basicAttackMd5 = "45134e7a6bb827235857b64a102b178e",
                weaponAttackRes = R.drawable.hd_anim_spd_green_weapon_attack,
                weaponAttackMd5 = "b7b0603353155a7b97f37305b384c63a",
                uniqueAbilityRes = R.drawable.hd_anim_spd_green_unique_ability,
                uniqueAbilityMd5 = "45ad0f5df0484d7fe61e0a59366ac74b",
                ultimateAbilityRes = R.drawable.hd_anim_spd_green_ultimate_ability,
                ultimateAbilityMd5 = "754bf03d25e5379ee5e2b3d7f33c49a3",
                hitReactionRes = R.drawable.hd_anim_spd_green_hit_reaction,
                hitReactionMd5 = "e11c5cc583dd494f10776656f45cbac0",
                victoryRes = R.drawable.hd_anim_spd_green_victory,
                victoryMd5 = "18ca9aaffcb57e6fd973d2e7e05c4529",
                defeatRes = R.drawable.hd_anim_spd_green_defeat,
                defeatMd5 = "62e49cdfece2c1c4322a65150ecff3c9",
            ),
        )
    }

    val spdShadowPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "spd_shadow",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Anubis Cruger — S.P.D. Shadow Ranger",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/spd_shadow",
            sequences = HdInSpaceAndGalaxySpritePackages.buildRangerSequences(
                prefix = "spd_shadow",
                basicAttackName = "Sirius Blade Draw",
                weaponAttackName = "Shadow Saber Slash",
                uniqueAbilityName = "Guard Dog Counter Cut",
                ultimateAbilityName = "Shadow Saber Final Judgment",
                victoryName = "Shadow Ranger Victory",
                standardIdleRes = R.drawable.hd_anim_spd_shadow_standard_idle,
                standardIdleMd5 = "d083f6eb072ce72072d523cb6f264418",
                battleIdleRes = R.drawable.hd_anim_spd_shadow_battle_idle,
                battleIdleMd5 = "8082b89ada3e64ce2d04f16cebbc0c8a",
                basicAttackRes = R.drawable.hd_anim_spd_shadow_basic_grid_attack,
                basicAttackMd5 = "18744b101ee6004c3ac7e5edd854ae3a",
                weaponAttackRes = R.drawable.hd_anim_spd_shadow_weapon_attack,
                weaponAttackMd5 = "9103e4b489c763f42624911042cd5892",
                uniqueAbilityRes = R.drawable.hd_anim_spd_shadow_unique_ability,
                uniqueAbilityMd5 = "94351fa9ae2a740b5b3d44561edff8ca",
                ultimateAbilityRes = R.drawable.hd_anim_spd_shadow_ultimate_ability,
                ultimateAbilityMd5 = "d8aa637344c8e750a9671c1d943a0034",
                hitReactionRes = R.drawable.hd_anim_spd_shadow_hit_reaction,
                hitReactionMd5 = "88da5199b094b39788009695d59f8402",
                victoryRes = R.drawable.hd_anim_spd_shadow_victory,
                victoryMd5 = "4d55e98ccf22b479d4a0f6825ac03f6f",
                defeatRes = R.drawable.hd_anim_spd_shadow_defeat,
                defeatMd5 = "21433e337df1701a945ad1325764cfb7",
            ),
        )
    }

    val solarStreakVehiclePackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "zord_solar_streak_vehicle",
            entityClass = HdEntityClass.ZORD,
            variantId = "vehicle",
            displayName = "Solar Streak Megazord (Vehicle Train Mode)",
            pivot = HdPivotPoint(0.50f, 0.930f, 0.930f, 1.16f),
            defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/zord_solar_streak_vehicle",
            sequences = HdInSpaceAndGalaxySpritePackages.buildZordSequences(
                prefix = "zord_solar_streak_vehicle",
                walkName = "Arcane Rail Express Rush",
                basicName = "Locomotive Steam Volley",
                tailName = "Six-Car Coach Whip",
                drillName = "Cowcatcher Express Ram",
                specialName = "Solar Streak Full-Throttle Charge",
                victoryName = "Solar Streak Express Triumph",
                idleRes = R.drawable.hd_anim_zord_solar_streak_vehicle_idle_mechanical,
                idleMd5 = "9ca42051d725479ac8abab965eea3b4a",
                stanceRes = R.drawable.hd_anim_zord_solar_streak_vehicle_battle_stance,
                stanceMd5 = "f5ece229f5869ade5d8dafd507fef9f5",
                walkRes = R.drawable.hd_anim_zord_solar_streak_vehicle_movement_walk,
                walkMd5 = "0cc0aef6b30b11d4fc2959622843bd6e",
                basicRes = R.drawable.hd_anim_zord_solar_streak_vehicle_basic_attack,
                basicMd5 = "08516da10dc977f29978da87e7656450",
                tailRes = R.drawable.hd_anim_zord_solar_streak_vehicle_basic_attack,
                tailMd5 = "08516da10dc977f29978da87e7656450",
                drillRes = R.drawable.hd_anim_zord_solar_streak_vehicle_drill_attack,
                drillMd5 = "e1a3c1928eac44da12d4d5e6d1ffec6e",
                specialRes = R.drawable.hd_anim_zord_solar_streak_vehicle_special_attack,
                specialMd5 = "6b58b13651538415e522d3b5e688bdf9",
                hitRes = R.drawable.hd_anim_zord_solar_streak_vehicle_hit_reaction,
                hitMd5 = "729e2a487ca04a85b9c88bbd6da39593",
                victoryRes = R.drawable.hd_anim_zord_solar_streak_vehicle_victory,
                victoryMd5 = "7be61c798a638e0cb40a415f411d63e9",
                shutdownRes = R.drawable.hd_anim_zord_solar_streak_vehicle_defeat_shutdown,
                shutdownMd5 = "6f2f48552b040fb8bd7aba09da840c93",
            ),
        )
    }

    val solarStreakCombatPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "zord_solar_streak_combat",
            entityClass = HdEntityClass.MEGAZORD,
            variantId = "combat",
            displayName = "Solar Streak Megazord (Combat Mode)",
            pivot = HdPivotPoint(0.50f, 0.930f, 0.930f, 1.2f),
            defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/zord_solar_streak_combat",
            sequences = HdInSpaceAndGalaxySpritePackages.buildZordSequences(
                prefix = "zord_solar_streak_combat",
                walkName = "Armored Locomotive March",
                basicName = "Solar Steam Piston Punch",
                tailName = "Iron Cowcatcher Sweep",
                drillName = "Furnace Overpressure Slam",
                specialName = "Furnace Blast Finisher",
                victoryName = "Solar Streak Megazord Victory",
                idleRes = R.drawable.hd_anim_zord_solar_streak_combat_idle_mechanical,
                idleMd5 = "67bb8a8b6dfa27c3252d167ce513879e",
                stanceRes = R.drawable.hd_anim_zord_solar_streak_combat_battle_stance,
                stanceMd5 = "e8544212e2e49567adafc5bf816bf48b",
                walkRes = R.drawable.hd_anim_zord_solar_streak_combat_movement_walk,
                walkMd5 = "8bc2c29ae4d106e41ec3f276f7171cae",
                basicRes = R.drawable.hd_anim_zord_solar_streak_combat_basic_attack,
                basicMd5 = "98c5b97d264b3c8def026d44f4be6d43",
                tailRes = R.drawable.hd_anim_zord_solar_streak_combat_tail_attack,
                tailMd5 = "abe3f814fa99be5d1e991c24814f73d2",
                drillRes = R.drawable.hd_anim_zord_solar_streak_combat_drill_attack,
                drillMd5 = "7368a0661001190212733d65ed556afd",
                specialRes = R.drawable.hd_anim_zord_solar_streak_combat_special_attack,
                specialMd5 = "b23dc0724bafad5b4277f616d9d70330",
                hitRes = R.drawable.hd_anim_zord_solar_streak_combat_hit_reaction,
                hitMd5 = "dd6ad6f9c14ebcc2b38608d1da08da1d",
                victoryRes = R.drawable.hd_anim_zord_solar_streak_combat_victory,
                victoryMd5 = "d47680c17dab4e213c612fe9231d4221",
                shutdownRes = R.drawable.hd_anim_zord_solar_streak_combat_defeat_shutdown,
                shutdownMd5 = "bd5498d835b22e1a8a326b7dd0f443af",
            ),
        )
    }

    val megaWingerShipPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "zord_mega_winger_ship",
            entityClass = HdEntityClass.ZORD,
            variantId = "ship",
            displayName = "Mega Winger (Ship Mode)",
            pivot = HdPivotPoint(0.50f, 0.930f, 0.930f, 1.16f),
            defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/zord_mega_winger_ship",
            sequences = HdInSpaceAndGalaxySpritePackages.buildZordSequences(
                prefix = "zord_mega_winger_ship",
                walkName = "Hyperspace Delta Flyby",
                basicName = "Twin Nose Laser Volley",
                tailName = "Afterburner Sonic Roll",
                drillName = "Starfighter Mach Ram",
                specialName = "Mega Winger Orbital Barrage",
                victoryName = "Mega Winger Ship Victory",
                idleRes = R.drawable.hd_anim_zord_mega_winger_ship_idle_mechanical,
                idleMd5 = "15d42bec04a64d61153830533afad278",
                stanceRes = R.drawable.hd_anim_zord_mega_winger_ship_battle_stance,
                stanceMd5 = "944ef53fc215f1207f3129f8c52c8bef",
                walkRes = R.drawable.hd_anim_zord_mega_winger_ship_movement_walk,
                walkMd5 = "d36421b1c71c3cbf5c25bf023f988aba",
                basicRes = R.drawable.hd_anim_zord_mega_winger_ship_basic_attack,
                basicMd5 = "2ea5419112b51df1bab1159327924c60",
                tailRes = R.drawable.hd_anim_zord_mega_winger_ship_basic_attack,
                tailMd5 = "2ea5419112b51df1bab1159327924c60",
                drillRes = R.drawable.hd_anim_zord_mega_winger_ship_drill_attack,
                drillMd5 = "082709e01410fefb38d44ae652682b42",
                specialRes = R.drawable.hd_anim_zord_mega_winger_ship_special_attack,
                specialMd5 = "c4eb2fbb151c676b2ac3fd819dca6834",
                hitRes = R.drawable.hd_anim_zord_mega_winger_ship_hit_reaction,
                hitMd5 = "f28ede8b45232cb68a418df899f6b6cc",
                victoryRes = R.drawable.hd_anim_zord_mega_winger_ship_victory,
                victoryMd5 = "5a58c21f891231d40060f45ba5556a30",
                shutdownRes = R.drawable.hd_anim_zord_mega_winger_ship_defeat_shutdown,
                shutdownMd5 = "96992460b8c3d259cc2af509eac4b918",
            ),
        )
    }

    val megaWingerWarriorPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "zord_mega_winger_warrior",
            entityClass = HdEntityClass.MEGAZORD,
            variantId = "warrior",
            displayName = "Mega Winger (Warrior Mode)",
            pivot = HdPivotPoint(0.50f, 0.930f, 0.930f, 1.2f),
            defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/zord_mega_winger_warrior",
            sequences = HdInSpaceAndGalaxySpritePackages.buildZordSequences(
                prefix = "zord_mega_winger_warrior",
                walkName = "Boosted Thruster Advance",
                basicName = "Winger Laser Burst",
                tailName = "Delta Wing Cyclone Sweep",
                drillName = "Jet-Boosted Dive Strike",
                specialName = "Winger Cannon Supernova",
                victoryName = "Mega Winger Warrior Victory",
                idleRes = R.drawable.hd_anim_zord_mega_winger_warrior_idle_mechanical,
                idleMd5 = "d5a75c043b5ecc5f3bb40c61bdefcc47",
                stanceRes = R.drawable.hd_anim_zord_mega_winger_warrior_battle_stance,
                stanceMd5 = "d0674c33f0b0f61307f6bd418964bac5",
                walkRes = R.drawable.hd_anim_zord_mega_winger_warrior_movement_walk,
                walkMd5 = "623097ddbe61a697fc000ff91f8a6e8c",
                basicRes = R.drawable.hd_anim_zord_mega_winger_warrior_basic_attack,
                basicMd5 = "7940377ee44c9926e79f57cc63b22b2e",
                tailRes = R.drawable.hd_anim_zord_mega_winger_warrior_basic_attack,
                tailMd5 = "7940377ee44c9926e79f57cc63b22b2e",
                drillRes = R.drawable.hd_anim_zord_mega_winger_warrior_drill_attack,
                drillMd5 = "9d3214c064fee607434aee2c0804b975",
                specialRes = R.drawable.hd_anim_zord_mega_winger_warrior_special_attack,
                specialMd5 = "543eecd193d506b545a76c22220c110c",
                hitRes = R.drawable.hd_anim_zord_mega_winger_warrior_hit_reaction,
                hitMd5 = "35115402d3d48979fdb1fdd10d4eca70",
                victoryRes = R.drawable.hd_anim_zord_mega_winger_warrior_victory,
                victoryMd5 = "001c179a8bbbc132fc1ee325b033679c",
                shutdownRes = R.drawable.hd_anim_zord_mega_winger_warrior_defeat_shutdown,
                shutdownMd5 = "ec1dc480d45f81e75262c3816800231b",
            ),
        )
    }

    val deltaSquadMegazordPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "zord_delta_squad",
            entityClass = HdEntityClass.MEGAZORD,
            variantId = "standard",
            displayName = "Delta Squad Megazord",
            pivot = HdPivotPoint(0.50f, 0.930f, 0.930f, 1.2f),
            defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/zord_delta_squad",
            sequences = HdInSpaceAndGalaxySpritePackages.buildZordSequences(
                prefix = "zord_delta_squad",
                walkName = "S.P.D. Heavy Patrol March",
                basicName = "Judgment Blaster Rapid Fire",
                tailName = "Delta Barrier Sweep",
                drillName = "Judgment Sword Cleave",
                specialName = "Judgment Blaster Containment",
                victoryName = "Delta Squad Megazord Victory",
                idleRes = R.drawable.hd_anim_zord_delta_squad_idle_mechanical,
                idleMd5 = "7511d4724f6e3928c13ed215cd8e61b1",
                stanceRes = R.drawable.hd_anim_zord_delta_squad_battle_stance,
                stanceMd5 = "b94a6bfbe1634407b308efe1b5e083a4",
                walkRes = R.drawable.hd_anim_zord_delta_squad_movement_walk,
                walkMd5 = "d19e42b861cc77f01a3af9de20f4cf3b",
                basicRes = R.drawable.hd_anim_zord_delta_squad_basic_attack,
                basicMd5 = "cb1c617110a9e1f261d6db6825d18635",
                tailRes = R.drawable.hd_anim_zord_delta_squad_basic_attack,
                tailMd5 = "cb1c617110a9e1f261d6db6825d18635",
                drillRes = R.drawable.hd_anim_zord_delta_squad_drill_attack,
                drillMd5 = "b090e205ddee4a608e7df6b9c33918eb",
                specialRes = R.drawable.hd_anim_zord_delta_squad_special_attack,
                specialMd5 = "e7c0bb31dd5d60ab9ce7e0e981423fd4",
                hitRes = R.drawable.hd_anim_zord_delta_squad_hit_reaction,
                hitMd5 = "f8eb61bdb4bcd4474fe258e1ff5e6402",
                victoryRes = R.drawable.hd_anim_zord_delta_squad_victory,
                victoryMd5 = "e65ee73c58de19c0ac4092405646f1cf",
                shutdownRes = R.drawable.hd_anim_zord_delta_squad_defeat_shutdown,
                shutdownMd5 = "e461e9d997b110c81a89122d99b7e284",
            ),
        )
    }
}
