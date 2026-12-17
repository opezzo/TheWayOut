package com.example.ui.hd2d.anim

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Full multi-frame 256×256-cell HD Sprite-Sheet Animation Packages for the 10 approved designs:
 * 1. `lost_galaxy_green` — Lost Galaxy Green Ranger Base (10 sequences incl. 16f Lights of Orion Transform, 132 frames) [Act 2 story template]
 * 2. `lost_galaxy_green_orion` — Lost Galaxy Green Ranger Lights of Orion Mode Change (10 sequences, 132 frames)
 * 3. `in_space_red` — Red Space Ranger (Andros, Spiral Saber — 9 sequences, 116 frames)
 * 4. `in_space_black` — Black Space Ranger (Carlos Vallerte, Lunar Lance — 9 sequences, 116 frames)
 * 5. `in_space_blue` — Blue Space Ranger (T.J. Johnson, Astro Axe — 9 sequences, 116 frames)
 * 6. `in_space_yellow` — Yellow Space Ranger (Ashley Hammond, Star Slinger — 9 sequences, 116 frames)
 * 7. `in_space_pink` — Pink Space Ranger (Cassie Chan, Satellite Stunner — 9 sequences, 116 frames)
 * 8. `zord_white_falcon` — White Ninja Falconzord (10 sequences, 120 frames)
 * 9. `zord_astro_megaship` — Astro Megaship Mode (10 sequences, 120 frames)
 * 10. `zord_astro_megazord` — Astro Megazord Mode (10 sequences, 120 frames)
 */
object HdInSpaceAndGalaxySpritePackages {

    val lightsOfOrionModeTransformSequence: HdAnimSequenceMeta by lazy {
        HdAnimSequenceMeta(
            stateKey = HdRangerAnimState.MODE_TRANSFORM.stateKey,
            displayName = "Lights of Orion Armor Ignition",
            atlas = HdAtlasSheetMeta(
                drawableRes = R.drawable.hd_anim_lost_galaxy_green_mode_transform,
                resourceName = "hd_anim_lost_galaxy_green_mode_transform",
                md5Hash = "050307b94ed1c3223fb591676c4621d8",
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
    }

    internal fun buildRangerSequences(
        prefix: String,
        basicAttackName: String,
        weaponAttackName: String,
        uniqueAbilityName: String,
        ultimateAbilityName: String,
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
        @DrawableRes victoryRes: Int,
        victoryMd5: String,
        @DrawableRes defeatRes: Int,
        defeatMd5: String,
        modeTransformEntry: Pair<String, HdAnimSequenceMeta>? = null,
    ): Map<String, HdAnimSequenceMeta> {
        val base = linkedMapOf(
            HdRangerAnimState.STANDARD_IDLE.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
                displayName = "Standard Idle",
                atlas = HdAtlasSheetMeta(
                    drawableRes = standardIdleRes,
                    resourceName = "hd_anim_${prefix}_standard_idle",
                    md5Hash = standardIdleMd5,
                    atlasWidthPx = 1024,
                    atlasHeightPx = 512,
                    columns = 4,
                    rows = 2,
                    frameCount = 8,
                ),
                nominalFps = 8f,
                looping = true,
                frames = listOf(
                    HdAnimFrameMeta(0, 140),
                    HdAnimFrameMeta(1, 120),
                    HdAnimFrameMeta(2, 115),
                    HdAnimFrameMeta(3, 140),
                    HdAnimFrameMeta(4, 125),
                    HdAnimFrameMeta(5, 115),
                    HdAnimFrameMeta(6, 135),
                    HdAnimFrameMeta(7, 120),
                ),
            ),
            HdRangerAnimState.BATTLE_IDLE.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                displayName = "Battle-Ready Idle",
                atlas = HdAtlasSheetMeta(
                    drawableRes = battleIdleRes,
                    resourceName = "hd_anim_${prefix}_battle_idle",
                    md5Hash = battleIdleMd5,
                    atlasWidthPx = 1024,
                    atlasHeightPx = 512,
                    columns = 4,
                    rows = 2,
                    frameCount = 8,
                ),
                nominalFps = 9f,
                looping = true,
                frames = listOf(
                    HdAnimFrameMeta(0, 115),
                    HdAnimFrameMeta(1, 105),
                    HdAnimFrameMeta(2, 105),
                    HdAnimFrameMeta(3, 120, vfxCue = HdVfxCueType.RANGER_GRID_SPARK, vfxAnchorX = 0.38f, vfxAnchorY = 0.50f, vfxIntensity = 0.36f),
                    HdAnimFrameMeta(4, 115),
                    HdAnimFrameMeta(5, 105),
                    HdAnimFrameMeta(6, 110),
                    HdAnimFrameMeta(7, 115),
                ),
            ),
            HdRangerAnimState.BASIC_GRID_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.BASIC_GRID_ATTACK.stateKey,
                displayName = basicAttackName,
                atlas = HdAtlasSheetMeta(
                    drawableRes = basicAttackRes,
                    resourceName = "hd_anim_${prefix}_basic_grid_attack",
                    md5Hash = basicAttackMd5,
                    atlasWidthPx = 1024,
                    atlasHeightPx = 768,
                    columns = 4,
                    rows = 3,
                    frameCount = 12,
                ),
                nominalFps = 13f,
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                frames = listOf(
                    HdAnimFrameMeta(0, 80),
                    HdAnimFrameMeta(1, 75),
                    HdAnimFrameMeta(2, 85, vfxCue = HdVfxCueType.RANGER_GRID_SPARK, vfxAnchorX = 0.44f, vfxAnchorY = 0.52f, vfxIntensity = 0.55f),
                    HdAnimFrameMeta(3, 60),
                    HdAnimFrameMeta(4, 55),
                    HdAnimFrameMeta(5, 55, vfxCue = HdVfxCueType.RANGER_IMPACT_FLASH, vfxAnchorX = 0.80f, vfxAnchorY = 0.44f, vfxIntensity = 0.92f, isImpactFrame = true),
                    HdAnimFrameMeta(6, 65, vfxCue = HdVfxCueType.RANGER_GRID_SPARK, vfxAnchorX = 0.82f, vfxAnchorY = 0.44f, vfxIntensity = 0.85f, isImpactFrame = true),
                    HdAnimFrameMeta(7, 70),
                    HdAnimFrameMeta(8, 75),
                    HdAnimFrameMeta(9, 80),
                    HdAnimFrameMeta(10, 85),
                    HdAnimFrameMeta(11, 90),
                ),
            ),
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
                    frameCount = 14,
                ),
                nominalFps = 14f,
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                frames = listOf(
                    HdAnimFrameMeta(0, 75),
                    HdAnimFrameMeta(1, 75),
                    HdAnimFrameMeta(2, 80, vfxCue = HdVfxCueType.RANGER_GRID_SPARK, vfxAnchorX = 0.36f, vfxAnchorY = 0.46f, vfxIntensity = 0.50f),
                    HdAnimFrameMeta(3, 60),
                    HdAnimFrameMeta(4, 55, vfxCue = HdVfxCueType.RANGER_WEAPON_SLASH, vfxAnchorX = 0.68f, vfxAnchorY = 0.46f, vfxIntensity = 0.85f),
                    HdAnimFrameMeta(5, 50, vfxCue = HdVfxCueType.RANGER_WEAPON_SLASH, vfxAnchorX = 0.78f, vfxAnchorY = 0.46f, vfxIntensity = 1.0f, isImpactFrame = true),
                    HdAnimFrameMeta(6, 55, vfxCue = HdVfxCueType.RANGER_IMPACT_FLASH, vfxAnchorX = 0.82f, vfxAnchorY = 0.48f, vfxIntensity = 0.95f, isImpactFrame = true),
                    HdAnimFrameMeta(7, 65),
                    HdAnimFrameMeta(8, 70),
                    HdAnimFrameMeta(9, 75),
                    HdAnimFrameMeta(10, 75),
                    HdAnimFrameMeta(11, 80),
                    HdAnimFrameMeta(12, 85),
                    HdAnimFrameMeta(13, 90),
                ),
            ),
            HdRangerAnimState.UNIQUE_ABILITY.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.UNIQUE_ABILITY.stateKey,
                displayName = uniqueAbilityName,
                atlas = HdAtlasSheetMeta(
                    drawableRes = uniqueAbilityRes,
                    resourceName = "hd_anim_${prefix}_unique_ability",
                    md5Hash = uniqueAbilityMd5,
                    atlasWidthPx = 1024,
                    atlasHeightPx = 1024,
                    columns = 4,
                    rows = 4,
                    frameCount = 16,
                ),
                nominalFps = 12f,
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                frames = listOf(
                    HdAnimFrameMeta(0, 85),
                    HdAnimFrameMeta(1, 80),
                    HdAnimFrameMeta(2, 80),
                    HdAnimFrameMeta(3, 90, vfxCue = HdVfxCueType.RANGER_GRID_SPARK, vfxAnchorX = 0.54f, vfxAnchorY = 0.42f, vfxIntensity = 0.65f),
                    HdAnimFrameMeta(4, 85),
                    HdAnimFrameMeta(5, 80, vfxCue = HdVfxCueType.RANGER_WEAPON_SLASH, vfxAnchorX = 0.66f, vfxAnchorY = 0.42f, vfxIntensity = 0.80f),
                    HdAnimFrameMeta(6, 75),
                    HdAnimFrameMeta(7, 75, vfxCue = HdVfxCueType.RANGER_RESONANCE_SURGE, vfxAnchorX = 0.72f, vfxAnchorY = 0.42f, vfxIntensity = 0.92f, isImpactFrame = true),
                    HdAnimFrameMeta(8, 75, vfxCue = HdVfxCueType.RANGER_IMPACT_FLASH, vfxAnchorX = 0.76f, vfxAnchorY = 0.42f, vfxIntensity = 1.0f, isImpactFrame = true),
                    HdAnimFrameMeta(9, 80),
                    HdAnimFrameMeta(10, 80),
                    HdAnimFrameMeta(11, 85),
                    HdAnimFrameMeta(12, 80),
                    HdAnimFrameMeta(13, 85),
                    HdAnimFrameMeta(14, 85),
                    HdAnimFrameMeta(15, 90),
                ),
            ),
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
                    frameCount = 22,
                ),
                nominalFps = 14f,
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                frames = listOf(
                    HdAnimFrameMeta(0, 80),
                    HdAnimFrameMeta(1, 75),
                    HdAnimFrameMeta(2, 75, vfxCue = HdVfxCueType.RANGER_RESONANCE_SURGE, vfxAnchorX = 0.50f, vfxAnchorY = 0.55f, vfxIntensity = 0.60f),
                    HdAnimFrameMeta(3, 70),
                    HdAnimFrameMeta(4, 70, vfxCue = HdVfxCueType.RANGER_RESONANCE_SURGE, vfxAnchorX = 0.50f, vfxAnchorY = 0.48f, vfxIntensity = 0.80f),
                    HdAnimFrameMeta(5, 80, vfxCue = HdVfxCueType.RANGER_RESONANCE_SURGE, vfxAnchorX = 0.52f, vfxAnchorY = 0.42f, vfxIntensity = 0.95f),
                    HdAnimFrameMeta(6, 65),
                    HdAnimFrameMeta(7, 65, vfxCue = HdVfxCueType.RANGER_WEAPON_SLASH, vfxAnchorX = 0.58f, vfxAnchorY = 0.34f, vfxIntensity = 0.85f),
                    HdAnimFrameMeta(8, 60),
                    HdAnimFrameMeta(9, 55),
                    HdAnimFrameMeta(10, 55, vfxCue = HdVfxCueType.RANGER_WEAPON_SLASH, vfxAnchorX = 0.72f, vfxAnchorY = 0.42f, vfxIntensity = 0.92f),
                    HdAnimFrameMeta(11, 50, vfxCue = HdVfxCueType.RANGER_WEAPON_SLASH, vfxAnchorX = 0.80f, vfxAnchorY = 0.46f, vfxIntensity = 1.0f, isImpactFrame = true),
                    HdAnimFrameMeta(12, 50, vfxCue = HdVfxCueType.RANGER_IMPACT_FLASH, vfxAnchorX = 0.84f, vfxAnchorY = 0.46f, vfxIntensity = 1.0f, isImpactFrame = true),
                    HdAnimFrameMeta(13, 55, vfxCue = HdVfxCueType.RANGER_RESONANCE_SURGE, vfxAnchorX = 0.84f, vfxAnchorY = 0.46f, vfxIntensity = 0.95f, isImpactFrame = true),
                    HdAnimFrameMeta(14, 65),
                    HdAnimFrameMeta(15, 70),
                    HdAnimFrameMeta(16, 70),
                    HdAnimFrameMeta(17, 75),
                    HdAnimFrameMeta(18, 75),
                    HdAnimFrameMeta(19, 80),
                    HdAnimFrameMeta(20, 85),
                    HdAnimFrameMeta(21, 90),
                ),
            ),
            HdRangerAnimState.HIT_REACTION.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.HIT_REACTION.stateKey,
                displayName = "Hit Reaction",
                atlas = HdAtlasSheetMeta(
                    drawableRes = hitReactionRes,
                    resourceName = "hd_anim_${prefix}_hit_reaction",
                    md5Hash = hitReactionMd5,
                    atlasWidthPx = 1024,
                    atlasHeightPx = 512,
                    columns = 4,
                    rows = 2,
                    frameCount = 8,
                ),
                nominalFps = 13f,
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                frames = listOf(
                    HdAnimFrameMeta(0, 60, vfxCue = HdVfxCueType.RANGER_IMPACT_FLASH, vfxAnchorX = 0.50f, vfxAnchorY = 0.46f, vfxIntensity = 0.80f, isImpactFrame = true),
                    HdAnimFrameMeta(1, 65),
                    HdAnimFrameMeta(2, 75),
                    HdAnimFrameMeta(3, 85),
                    HdAnimFrameMeta(4, 75),
                    HdAnimFrameMeta(5, 75),
                    HdAnimFrameMeta(6, 80),
                    HdAnimFrameMeta(7, 85),
                ),
            ),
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
                    frameCount = 14,
                ),
                nominalFps = 11f,
                looping = false,
                holdLastFrame = true,
                frames = listOf(
                    HdAnimFrameMeta(0, 85),
                    HdAnimFrameMeta(1, 80),
                    HdAnimFrameMeta(2, 80),
                    HdAnimFrameMeta(3, 80, vfxCue = HdVfxCueType.RANGER_WEAPON_SLASH, vfxAnchorX = 0.54f, vfxAnchorY = 0.40f, vfxIntensity = 0.65f),
                    HdAnimFrameMeta(4, 85),
                    HdAnimFrameMeta(5, 95, vfxCue = HdVfxCueType.RANGER_VICTORY_SHINE, vfxAnchorX = 0.54f, vfxAnchorY = 0.28f, vfxIntensity = 0.95f),
                    HdAnimFrameMeta(6, 95, vfxCue = HdVfxCueType.RANGER_VICTORY_SHINE, vfxAnchorX = 0.54f, vfxAnchorY = 0.28f, vfxIntensity = 0.80f),
                    HdAnimFrameMeta(7, 90),
                    HdAnimFrameMeta(8, 90),
                    HdAnimFrameMeta(9, 95),
                    HdAnimFrameMeta(10, 95),
                    HdAnimFrameMeta(11, 100),
                    HdAnimFrameMeta(12, 105),
                    HdAnimFrameMeta(13, 120),
                ),
            ),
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
                    frameCount = 14,
                ),
                nominalFps = 11f,
                looping = false,
                holdLastFrame = true,
                frames = listOf(
                    HdAnimFrameMeta(0, 75, vfxCue = HdVfxCueType.RANGER_IMPACT_FLASH, vfxAnchorX = 0.50f, vfxAnchorY = 0.48f, vfxIntensity = 0.70f),
                    HdAnimFrameMeta(1, 80),
                    HdAnimFrameMeta(2, 85),
                    HdAnimFrameMeta(3, 90),
                    HdAnimFrameMeta(4, 95),
                    HdAnimFrameMeta(5, 95),
                    HdAnimFrameMeta(6, 100),
                    HdAnimFrameMeta(7, 100),
                    HdAnimFrameMeta(8, 105),
                    HdAnimFrameMeta(9, 105),
                    HdAnimFrameMeta(10, 110),
                    HdAnimFrameMeta(11, 115),
                    HdAnimFrameMeta(12, 120),
                    HdAnimFrameMeta(13, 140),
                ),
            ),
        )
        if (modeTransformEntry != null) {
            base[modeTransformEntry.first] = modeTransformEntry.second
        }
        return base
    }

    internal fun buildZordSequences(
        prefix: String,
        walkName: String,
        basicName: String,
        tailName: String,
        drillName: String,
        specialName: String,
        victoryName: String,
        @DrawableRes idleRes: Int,
        idleMd5: String,
        @DrawableRes stanceRes: Int,
        stanceMd5: String,
        @DrawableRes walkRes: Int,
        walkMd5: String,
        @DrawableRes basicRes: Int,
        basicMd5: String,
        @DrawableRes tailRes: Int,
        tailMd5: String,
        @DrawableRes drillRes: Int,
        drillMd5: String,
        @DrawableRes specialRes: Int,
        specialMd5: String,
        @DrawableRes hitRes: Int,
        hitMd5: String,
        @DrawableRes victoryRes: Int,
        victoryMd5: String,
        @DrawableRes shutdownRes: Int,
        shutdownMd5: String,
    ): Map<String, HdAnimSequenceMeta> = linkedMapOf(
        HdZordAnimState.IDLE_MECHANICAL.stateKey to HdAnimSequenceMeta(
            stateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            displayName = "Idle Mechanical",
            weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
            atlas = HdAtlasSheetMeta(
                drawableRes = idleRes,
                resourceName = "hd_anim_${prefix}_idle_mechanical",
                md5Hash = idleMd5,
                atlasWidthPx = 1280,
                atlasHeightPx = 512,
                columns = 5,
                rows = 2,
                frameCount = 10,
            ),
            nominalFps = 7f,
            looping = true,
            frames = List(10) { idx ->
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (idx % 3 == 0) 150 else 140,
                    vfxCue = if (idx == 2 || idx == 7) HdVfxCueType.ZORD_ENERGY_PULSE else HdVfxCueType.NONE,
                    vfxAnchorX = 0.56f,
                    vfxAnchorY = 0.42f,
                    vfxIntensity = if (idx == 2 || idx == 7) 0.35f else 0f,
                )
            },
        ),
        HdZordAnimState.BATTLE_STANCE.stateKey to HdAnimSequenceMeta(
            stateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            displayName = "Battle-Ready Stance",
            weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
            atlas = HdAtlasSheetMeta(
                drawableRes = stanceRes,
                resourceName = "hd_anim_${prefix}_battle_stance",
                md5Hash = stanceMd5,
                atlasWidthPx = 1280,
                atlasHeightPx = 512,
                columns = 5,
                rows = 2,
                frameCount = 10,
            ),
            nominalFps = 8f,
            looping = true,
            frames = List(10) { idx ->
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (idx == 2 || idx == 7) 120 else 128,
                    vfxCue = if (idx == 2 || idx == 7) HdVfxCueType.ZORD_ENERGY_PULSE else HdVfxCueType.NONE,
                    vfxAnchorX = 0.58f,
                    vfxAnchorY = 0.40f,
                    vfxIntensity = if (idx == 2 || idx == 7) 0.45f else 0f,
                )
            },
        ),
        HdZordAnimState.MOVEMENT_WALK.stateKey to HdAnimSequenceMeta(
            stateKey = HdZordAnimState.MOVEMENT_WALK.stateKey,
            displayName = walkName,
            weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
            atlas = HdAtlasSheetMeta(
                drawableRes = walkRes,
                resourceName = "hd_anim_${prefix}_movement_walk",
                md5Hash = walkMd5,
                atlasWidthPx = 1280,
                atlasHeightPx = 512,
                columns = 5,
                rows = 2,
                frameCount = 10,
            ),
            nominalFps = 9f,
            looping = true,
            frames = List(10) { idx ->
                val impact = idx == 3 || idx == 8
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (impact) 125 else 112,
                    vfxCue = if (impact) HdVfxCueType.ZORD_MECHANICAL_IMPACT else HdVfxCueType.NONE,
                    vfxAnchorX = if (idx == 3) 0.62f else 0.44f,
                    vfxAnchorY = 0.88f,
                    vfxIntensity = if (impact) 0.70f else 0f,
                    isImpactFrame = impact,
                )
            },
        ),
        HdZordAnimState.BASIC_ATTACK.stateKey to HdAnimSequenceMeta(
            stateKey = HdZordAnimState.BASIC_ATTACK.stateKey,
            displayName = basicName,
            weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
            atlas = HdAtlasSheetMeta(
                drawableRes = basicRes,
                resourceName = "hd_anim_${prefix}_basic_attack",
                md5Hash = basicMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 768,
                columns = 4,
                rows = 3,
                frameCount = 12,
            ),
            nominalFps = 10f,
            looping = false,
            nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            frames = List(12) { idx ->
                val impact = idx == 5 || idx == 6
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = when (idx) {
                        5 -> 65
                        6 -> 75
                        in 3..4 -> 78
                        else -> 105
                    },
                    vfxCue = when (idx) {
                        2 -> HdVfxCueType.ZORD_ENERGY_PULSE
                        5 -> HdVfxCueType.ZORD_ATTACK_FLASH
                        6 -> HdVfxCueType.ZORD_MECHANICAL_IMPACT
                        else -> HdVfxCueType.NONE
                    },
                    vfxAnchorX = 0.84f,
                    vfxAnchorY = 0.44f,
                    vfxIntensity = if (impact) 0.94f else if (idx == 2) 0.45f else 0f,
                    isImpactFrame = impact,
                )
            },
        ),
        HdZordAnimState.TAIL_ATTACK.stateKey to HdAnimSequenceMeta(
            stateKey = HdZordAnimState.TAIL_ATTACK.stateKey,
            displayName = tailName,
            weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
            atlas = HdAtlasSheetMeta(
                drawableRes = tailRes,
                resourceName = "hd_anim_${prefix}_tail_attack",
                md5Hash = tailMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 768,
                columns = 4,
                rows = 3,
                frameCount = 12,
            ),
            nominalFps = 10f,
            looping = false,
            nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            frames = List(12) { idx ->
                val impact = idx == 5 || idx == 6
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (impact) 70 else 102,
                    vfxCue = when (idx) {
                        3 -> HdVfxCueType.ZORD_ENERGY_PULSE
                        5 -> HdVfxCueType.ZORD_TAIL_SWEEP
                        6 -> HdVfxCueType.ZORD_MECHANICAL_IMPACT
                        else -> HdVfxCueType.NONE
                    },
                    vfxAnchorX = 0.84f,
                    vfxAnchorY = 0.50f,
                    vfxIntensity = if (impact) 0.96f else if (idx == 3) 0.48f else 0f,
                    isImpactFrame = impact,
                )
            },
        ),
        HdZordAnimState.DRILL_ATTACK.stateKey to HdAnimSequenceMeta(
            stateKey = HdZordAnimState.DRILL_ATTACK.stateKey,
            displayName = drillName,
            weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
            atlas = HdAtlasSheetMeta(
                drawableRes = drillRes,
                resourceName = "hd_anim_${prefix}_drill_attack",
                md5Hash = drillMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 1024,
                columns = 4,
                rows = 4,
                frameCount = 14,
            ),
            nominalFps = 11f,
            looping = false,
            nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            frames = List(14) { idx ->
                val impact = idx == 6 || idx == 7 || idx == 8
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (impact) 66 else 98,
                    vfxCue = when (idx) {
                        3 -> HdVfxCueType.ZORD_ENERGY_PULSE
                        6, 8 -> HdVfxCueType.ZORD_DRILL_IMPACT
                        7 -> HdVfxCueType.ZORD_ATTACK_FLASH
                        9 -> HdVfxCueType.ZORD_MECHANICAL_IMPACT
                        else -> HdVfxCueType.NONE
                    },
                    vfxAnchorX = 0.86f,
                    vfxAnchorY = 0.44f,
                    vfxIntensity = if (impact) 0.98f else if (idx == 3 || idx == 9) 0.62f else 0f,
                    isImpactFrame = impact,
                )
            },
        ),
        HdZordAnimState.SPECIAL_ATTACK.stateKey to HdAnimSequenceMeta(
            stateKey = HdZordAnimState.SPECIAL_ATTACK.stateKey,
            displayName = specialName,
            weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
            atlas = HdAtlasSheetMeta(
                drawableRes = specialRes,
                resourceName = "hd_anim_${prefix}_special_attack",
                md5Hash = specialMd5,
                atlasWidthPx = 1536,
                atlasHeightPx = 768,
                columns = 6,
                rows = 3,
                frameCount = 18,
            ),
            nominalFps = 11f,
            looping = false,
            nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            frames = List(18) { idx ->
                val impact = idx in 6..10
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (impact) 66 else 98,
                    vfxCue = when (idx) {
                        in 2..4 -> HdVfxCueType.ZORD_ENERGY_PULSE
                        6 -> HdVfxCueType.ZORD_ATTACK_FLASH
                        in 7..9 -> HdVfxCueType.ZORD_SPECIAL_FINISHER
                        10 -> HdVfxCueType.ZORD_MECHANICAL_IMPACT
                        else -> HdVfxCueType.NONE
                    },
                    vfxAnchorX = if (idx <= 5) 0.56f else 0.82f,
                    vfxAnchorY = 0.40f,
                    vfxIntensity = if (impact) 1.0f else if (idx in 2..4) 0.75f else 0f,
                    isImpactFrame = impact,
                )
            },
        ),
        HdZordAnimState.HIT_REACTION.stateKey to HdAnimSequenceMeta(
            stateKey = HdZordAnimState.HIT_REACTION.stateKey,
            displayName = "Armored Hit Recoil",
            weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
            atlas = HdAtlasSheetMeta(
                drawableRes = hitRes,
                resourceName = "hd_anim_${prefix}_hit_reaction",
                md5Hash = hitMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 512,
                columns = 4,
                rows = 2,
                frameCount = 8,
            ),
            nominalFps = 10f,
            looping = false,
            nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            frames = List(8) { idx ->
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (idx <= 1) 78 else 102,
                    vfxCue = if (idx <= 1) HdVfxCueType.ZORD_MECHANICAL_IMPACT else HdVfxCueType.NONE,
                    vfxAnchorX = 0.52f,
                    vfxAnchorY = 0.46f,
                    vfxIntensity = if (idx == 0) 0.92f else if (idx == 1) 0.65f else 0f,
                    isImpactFrame = idx == 0,
                )
            },
        ),
        HdZordAnimState.VICTORY.stateKey to HdAnimSequenceMeta(
            stateKey = HdZordAnimState.VICTORY.stateKey,
            displayName = victoryName,
            weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
            atlas = HdAtlasSheetMeta(
                drawableRes = victoryRes,
                resourceName = "hd_anim_${prefix}_victory",
                md5Hash = victoryMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 1024,
                columns = 4,
                rows = 4,
                frameCount = 14,
            ),
            nominalFps = 10f,
            looping = false,
            holdLastFrame = true,
            frames = List(14) { idx ->
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (idx in 5..9) 96 else 108,
                    vfxCue = if (idx in 5..9) HdVfxCueType.ZORD_ENERGY_PULSE else HdVfxCueType.NONE,
                    vfxAnchorX = 0.54f,
                    vfxAnchorY = 0.34f,
                    vfxIntensity = if (idx in 5..9) 0.80f else 0f,
                )
            },
        ),
        HdZordAnimState.DEFEAT_SHUTDOWN.stateKey to HdAnimSequenceMeta(
            stateKey = HdZordAnimState.DEFEAT_SHUTDOWN.stateKey,
            displayName = "Mechanical Shutdown",
            weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
            atlas = HdAtlasSheetMeta(
                drawableRes = shutdownRes,
                resourceName = "hd_anim_${prefix}_defeat_shutdown",
                md5Hash = shutdownMd5,
                atlasWidthPx = 1024,
                atlasHeightPx = 768,
                columns = 4,
                rows = 3,
                frameCount = 12,
            ),
            nominalFps = 9f,
            looping = false,
            holdLastFrame = true,
            frames = List(12) { idx ->
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (idx <= 2) 95 else 118,
                    vfxCue = if (idx == 0 || idx == 3) HdVfxCueType.ZORD_MECHANICAL_IMPACT else HdVfxCueType.NONE,
                    vfxAnchorX = 0.50f,
                    vfxAnchorY = 0.50f,
                    vfxIntensity = if (idx == 0) 0.90f else if (idx == 3) 0.55f else 0f,
                    isImpactFrame = idx == 0,
                )
            },
        ),
    )

    val lostGalaxyGreenBasePackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "lost_galaxy_green",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Damon Henderson — Lost Galaxy Green Ranger",
            pivot = HdPivotPoint(0.50f, 235f / 256f, 235f / 256f, 0.98f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/lost_galaxy_green",
            sequences = buildRangerSequences(
                prefix = "lost_galaxy_green",
                basicAttackName = "Condor Galactabeast Strike",
                weaponAttackName = "Quasar Saber Slash",
                uniqueAbilityName = "Transdagger Condor Gust",
                ultimateAbilityName = "Galactic Condor Storm",
                victoryName = "Lost Galaxy Quasar Salute",
                standardIdleRes = R.drawable.hd_anim_lost_galaxy_green_standard_idle,
                standardIdleMd5 = "b823df1f8e880b5b8119277341c5b46e",
                battleIdleRes = R.drawable.hd_anim_lost_galaxy_green_battle_idle,
                battleIdleMd5 = "102cbfa376b42f9c7595f61a043c2c5c",
                basicAttackRes = R.drawable.hd_anim_lost_galaxy_green_basic_grid_attack,
                basicAttackMd5 = "b16b53ab18242e0e6d5fa3e245b30266",
                weaponAttackRes = R.drawable.hd_anim_lost_galaxy_green_weapon_attack,
                weaponAttackMd5 = "c668be342d9dc79711e2fb2dfde87eb7",
                uniqueAbilityRes = R.drawable.hd_anim_lost_galaxy_green_unique_ability,
                uniqueAbilityMd5 = "916db9fdc0ba05f7b048cfca94773179",
                ultimateAbilityRes = R.drawable.hd_anim_lost_galaxy_green_ultimate_ability,
                ultimateAbilityMd5 = "a762b6f3482e25bb69649dd32cf5f3d9",
                hitReactionRes = R.drawable.hd_anim_lost_galaxy_green_hit_reaction,
                hitReactionMd5 = "5e74a85ef4ab0eb4259be9a0ee627701",
                victoryRes = R.drawable.hd_anim_lost_galaxy_green_victory,
                victoryMd5 = "ae924d709875e7b38c24fe9520c56776",
                defeatRes = R.drawable.hd_anim_lost_galaxy_green_defeat,
                defeatMd5 = "bf47cb55fd8f5b40e804443e94fc3726",
                modeTransformEntry = HdRangerAnimState.MODE_TRANSFORM.stateKey to lightsOfOrionModeTransformSequence,
            ),
        )
    }

    val lostGalaxyGreenOrionPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "lost_galaxy_green_orion",
            entityClass = HdEntityClass.RANGER,
            variantId = "suit_lost_galaxy_green_orion",
            displayName = "Damon Henderson — Lost Galaxy Green (Lights of Orion)",
            pivot = HdPivotPoint(0.50f, 235f / 256f, 235f / 256f, 0.98f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/lost_galaxy_green_orion",
            sequences = buildRangerSequences(
                prefix = "lost_galaxy_green_orion",
                basicAttackName = "Orion Golden Gale Strike",
                weaponAttackName = "Orion Quasar Claw",
                uniqueAbilityName = "Lights of Orion Condor Surge",
                ultimateAbilityName = "Orion Starlight Cataclysm",
                victoryName = "Lights of Orion Radiance",
                standardIdleRes = R.drawable.hd_anim_lost_galaxy_green_orion_standard_idle,
                standardIdleMd5 = "11792406a23bc0424437d7f2aec9c36d",
                battleIdleRes = R.drawable.hd_anim_lost_galaxy_green_orion_battle_idle,
                battleIdleMd5 = "2cc2b2a6324849abc683988cb83d4ad2",
                basicAttackRes = R.drawable.hd_anim_lost_galaxy_green_orion_basic_grid_attack,
                basicAttackMd5 = "e1adc414d8d348a0fcc55d49a2901d36",
                weaponAttackRes = R.drawable.hd_anim_lost_galaxy_green_orion_weapon_attack,
                weaponAttackMd5 = "340ba3332ff7a2cb7e212c4e611b8199",
                uniqueAbilityRes = R.drawable.hd_anim_lost_galaxy_green_orion_unique_ability,
                uniqueAbilityMd5 = "cf50a4c6f89b07b48b106c0771fde85e",
                ultimateAbilityRes = R.drawable.hd_anim_lost_galaxy_green_orion_ultimate_ability,
                ultimateAbilityMd5 = "eec6eb2575c53bc8327cb209b0928016",
                hitReactionRes = R.drawable.hd_anim_lost_galaxy_green_orion_hit_reaction,
                hitReactionMd5 = "3cd74ce9311fd76f2bc984b541c19fa2",
                victoryRes = R.drawable.hd_anim_lost_galaxy_green_orion_victory,
                victoryMd5 = "3ba8f83082cede32666a1f054913a5c2",
                defeatRes = R.drawable.hd_anim_lost_galaxy_green_orion_defeat,
                defeatMd5 = "4e730e275bc14db62b4339d8c21b4406",
                modeTransformEntry = HdRangerAnimState.MODE_TRANSFORM.stateKey to lightsOfOrionModeTransformSequence,
            ),
        )
    }

    val inSpaceRedPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "in_space_red",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Andros — Red Space Ranger",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/in_space_red",
            sequences = buildRangerSequences(
                prefix = "in_space_red",
                basicAttackName = "Astro Grid Strike",
                weaponAttackName = "Spiral Saber Booster Slash",
                uniqueAbilityName = "Spiral Drill Surge",
                ultimateAbilityName = "Astro Crimson Nova",
                victoryName = "In Space Red Victory",
                standardIdleRes = R.drawable.hd_anim_in_space_red_standard_idle,
                standardIdleMd5 = "6b3735ca1026c0ea8ed2f8052379f2d4",
                battleIdleRes = R.drawable.hd_anim_in_space_red_battle_idle,
                battleIdleMd5 = "658c62056d2864c7a8f1e7542d68bf65",
                basicAttackRes = R.drawable.hd_anim_in_space_red_basic_grid_attack,
                basicAttackMd5 = "f4551b4ffb6cb43b1703a43dfef619fe",
                weaponAttackRes = R.drawable.hd_anim_in_space_red_weapon_attack,
                weaponAttackMd5 = "6ca204f053457748d57f45aab420c52c",
                uniqueAbilityRes = R.drawable.hd_anim_in_space_red_unique_ability,
                uniqueAbilityMd5 = "737f697069351392fd0c65c779ae6467",
                ultimateAbilityRes = R.drawable.hd_anim_in_space_red_ultimate_ability,
                ultimateAbilityMd5 = "52c96c22da037dcd85c6308748651ce9",
                hitReactionRes = R.drawable.hd_anim_in_space_red_hit_reaction,
                hitReactionMd5 = "5eb2f3ee18bcd81027a666ca1337f6ac",
                victoryRes = R.drawable.hd_anim_in_space_red_victory,
                victoryMd5 = "0f5b0ef1bdd7b4db57f58b9d1ae16e4b",
                defeatRes = R.drawable.hd_anim_in_space_red_defeat,
                defeatMd5 = "8eef2e48e938b218daf5890ba0a50c07",
            ),
        )
    }

    val inSpaceBlackPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "in_space_black",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Carlos Vallerte — Black Space Ranger",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/in_space_black",
            sequences = buildRangerSequences(
                prefix = "in_space_black",
                basicAttackName = "Orbital Impact Strike",
                weaponAttackName = "Lunar Lance Thrust",
                uniqueAbilityName = "Eclipse Polearm Sweep",
                ultimateAbilityName = "Lunar Gravity Breaker",
                victoryName = "In Space Black Victory",
                standardIdleRes = R.drawable.hd_anim_in_space_black_standard_idle,
                standardIdleMd5 = "185991ab126f13348d9c10312837bb92",
                battleIdleRes = R.drawable.hd_anim_in_space_black_battle_idle,
                battleIdleMd5 = "f9d51cd53833de83892b73e2b891b06f",
                basicAttackRes = R.drawable.hd_anim_in_space_black_basic_grid_attack,
                basicAttackMd5 = "03ef66b54fc1b97ec7a45d5abc2dce09",
                weaponAttackRes = R.drawable.hd_anim_in_space_black_weapon_attack,
                weaponAttackMd5 = "de13b809ed5cde53d624e1f4693c8bff",
                uniqueAbilityRes = R.drawable.hd_anim_in_space_black_unique_ability,
                uniqueAbilityMd5 = "d00e7530c121f86fa4216e629c2c4aaa",
                ultimateAbilityRes = R.drawable.hd_anim_in_space_black_ultimate_ability,
                ultimateAbilityMd5 = "3dc234b90a60b0df9d604aaa5c92fcf8",
                hitReactionRes = R.drawable.hd_anim_in_space_black_hit_reaction,
                hitReactionMd5 = "1e80c9a1a8ea0504c50ee89b05530c72",
                victoryRes = R.drawable.hd_anim_in_space_black_victory,
                victoryMd5 = "020e4cb948a68c83ce2319ef6a9f0a4b",
                defeatRes = R.drawable.hd_anim_in_space_black_defeat,
                defeatMd5 = "81e2a8075221906c418a0c93c5569c48",
            ),
        )
    }

    val inSpaceBluePackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "in_space_blue",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "T.J. Johnson — Blue Space Ranger",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/in_space_blue",
            sequences = buildRangerSequences(
                prefix = "in_space_blue",
                basicAttackName = "Hyper Astro Combo",
                weaponAttackName = "Astro Axe Cleave",
                uniqueAbilityName = "Tactical Wave Breaker",
                ultimateAbilityName = "Astro Cobalt Tempest",
                victoryName = "In Space Blue Victory",
                standardIdleRes = R.drawable.hd_anim_in_space_blue_standard_idle,
                standardIdleMd5 = "561d92b4e5424248c592e86c22c468a3",
                battleIdleRes = R.drawable.hd_anim_in_space_blue_battle_idle,
                battleIdleMd5 = "fcee30c9f94a0f360de74213c5f14758",
                basicAttackRes = R.drawable.hd_anim_in_space_blue_basic_grid_attack,
                basicAttackMd5 = "b72163ca71fa99e4feab3bb47eea0f24",
                weaponAttackRes = R.drawable.hd_anim_in_space_blue_weapon_attack,
                weaponAttackMd5 = "16e70c42961ab423cbdef7668d0b1229",
                uniqueAbilityRes = R.drawable.hd_anim_in_space_blue_unique_ability,
                uniqueAbilityMd5 = "de4d90b107036bb2688e5e35ceca01bb",
                ultimateAbilityRes = R.drawable.hd_anim_in_space_blue_ultimate_ability,
                ultimateAbilityMd5 = "31727a9cf4406c03795bf04735008934",
                hitReactionRes = R.drawable.hd_anim_in_space_blue_hit_reaction,
                hitReactionMd5 = "000453a05598fe62cf2f60c43d6d8379",
                victoryRes = R.drawable.hd_anim_in_space_blue_victory,
                victoryMd5 = "d44e8e675645af9879d88de6c36cc0ef",
                defeatRes = R.drawable.hd_anim_in_space_blue_defeat,
                defeatMd5 = "665b86fd52d9bc34148b5c6594d0d6dd",
            ),
        )
    }

    val inSpaceYellowPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "in_space_yellow",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Ashley Hammond — Yellow Space Ranger",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/in_space_yellow",
            sequences = buildRangerSequences(
                prefix = "in_space_yellow",
                basicAttackName = "Starlight Quick Strike",
                weaponAttackName = "Star Slinger Barrage",
                uniqueAbilityName = "Comet Ricochet Volley",
                ultimateAbilityName = "Supernova Star Slinger",
                victoryName = "In Space Yellow Victory",
                standardIdleRes = R.drawable.hd_anim_in_space_yellow_standard_idle,
                standardIdleMd5 = "b2d2e40ff1c8c0711a7401f49caf6ca9",
                battleIdleRes = R.drawable.hd_anim_in_space_yellow_battle_idle,
                battleIdleMd5 = "bae3d7fbcacd4d43b4e81d7975bf2e1c",
                basicAttackRes = R.drawable.hd_anim_in_space_yellow_basic_grid_attack,
                basicAttackMd5 = "f1b0d5533991982a340c9a3d95c8a9f8",
                weaponAttackRes = R.drawable.hd_anim_in_space_yellow_weapon_attack,
                weaponAttackMd5 = "ae75eda5ff2d5fe612010458ceb85613",
                uniqueAbilityRes = R.drawable.hd_anim_in_space_yellow_unique_ability,
                uniqueAbilityMd5 = "eb9701eb442a3bf9e8f45d58ed3172cc",
                ultimateAbilityRes = R.drawable.hd_anim_in_space_yellow_ultimate_ability,
                ultimateAbilityMd5 = "dd0c5a08af873fe61f0a81841f2aa1c9",
                hitReactionRes = R.drawable.hd_anim_in_space_yellow_hit_reaction,
                hitReactionMd5 = "358b63f5890451bc6e6e3cb75214d782",
                victoryRes = R.drawable.hd_anim_in_space_yellow_victory,
                victoryMd5 = "40b778a56c012543678d5a99286f2b16",
                defeatRes = R.drawable.hd_anim_in_space_yellow_defeat,
                defeatMd5 = "7d7033a23ca52bbf82a9142c4772b031",
            ),
        )
    }

    val inSpacePinkPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "in_space_pink",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Cassie Chan — Pink Space Ranger",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/in_space_pink",
            sequences = buildRangerSequences(
                prefix = "in_space_pink",
                basicAttackName = "Pulse Resonance Strike",
                weaponAttackName = "Satellite Stunner Pulse",
                uniqueAbilityName = "Sonic Dish Disruption",
                ultimateAbilityName = "Orbital Harmonic Wave",
                victoryName = "In Space Pink Victory",
                standardIdleRes = R.drawable.hd_anim_in_space_pink_standard_idle,
                standardIdleMd5 = "6d723ff8757a3409f592f443fac14e95",
                battleIdleRes = R.drawable.hd_anim_in_space_pink_battle_idle,
                battleIdleMd5 = "1c8cc3720787793d07739fe9b4f81903",
                basicAttackRes = R.drawable.hd_anim_in_space_pink_basic_grid_attack,
                basicAttackMd5 = "59db2f751a1d58ed18b6d6ca04fa7cd5",
                weaponAttackRes = R.drawable.hd_anim_in_space_pink_weapon_attack,
                weaponAttackMd5 = "5f6ef2fca455f1678322abea3766cc62",
                uniqueAbilityRes = R.drawable.hd_anim_in_space_pink_unique_ability,
                uniqueAbilityMd5 = "ad59345883f92a99175cc30e632acde5",
                ultimateAbilityRes = R.drawable.hd_anim_in_space_pink_ultimate_ability,
                ultimateAbilityMd5 = "0fc3ff42d76924111ac59a16829c1c91",
                hitReactionRes = R.drawable.hd_anim_in_space_pink_hit_reaction,
                hitReactionMd5 = "c6275378671e4a996d72b2006f767f79",
                victoryRes = R.drawable.hd_anim_in_space_pink_victory,
                victoryMd5 = "4301f80d857a1532d429bfc38f062632",
                defeatRes = R.drawable.hd_anim_in_space_pink_defeat,
                defeatMd5 = "4c095d653d06aeb84fbb5d067cf64a13",
            ),
        )
    }

    val whiteFalconZordPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "zord_white_falcon",
            entityClass = HdEntityClass.ZORD,
            variantId = "standard",
            displayName = "White Ninja Falconzord",
            pivot = HdPivotPoint(0.50f, 0.930f, 0.930f, 1.12f),
            defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/zord_white_falcon",
            sequences = buildZordSequences(
                prefix = "zord_white_falcon",
                walkName = "Soaring Wing Swoop",
                basicName = "Wingtip Missile Salvo",
                tailName = "Feather Cyclone Sweep",
                drillName = "Falcon Dive Claw",
                specialName = "Solar Wingtip Barrage",
                victoryName = "Falconzord Sky Triumph",
                idleRes = R.drawable.hd_anim_zord_white_falcon_idle_mechanical,
                idleMd5 = "af0d51ea7aedf4d2081fed6bdc61d44f",
                stanceRes = R.drawable.hd_anim_zord_white_falcon_battle_stance,
                stanceMd5 = "70bc4571ead146737ef8ec9490913308",
                walkRes = R.drawable.hd_anim_zord_white_falcon_movement_walk,
                walkMd5 = "e47d4f760fbf7c7c8715143c75dbddba",
                basicRes = R.drawable.hd_anim_zord_white_falcon_basic_attack,
                basicMd5 = "4a97ae010a2f0e9b4be115c3444fa071",
                tailRes = R.drawable.hd_anim_zord_white_falcon_tail_attack,
                tailMd5 = "635cb3c78700cd12c51ddeeb8c37b34b",
                drillRes = R.drawable.hd_anim_zord_white_falcon_drill_attack,
                drillMd5 = "61056ae04747210e0dfc833d336faf78",
                specialRes = R.drawable.hd_anim_zord_white_falcon_special_attack,
                specialMd5 = "f39c5b0108ab7c90b58e2525bf5d2b8d",
                hitRes = R.drawable.hd_anim_zord_white_falcon_hit_reaction,
                hitMd5 = "c98e5dc3b2c0302b8fae0f3414dd4621",
                victoryRes = R.drawable.hd_anim_zord_white_falcon_victory,
                victoryMd5 = "7168ae2a34d53c8dfa50a0907cc7f027",
                shutdownRes = R.drawable.hd_anim_zord_white_falcon_defeat_shutdown,
                shutdownMd5 = "e85243c5af8351c48919c4afeb42b3e4",
            ),
        )
    }

    val astroMegashipZordPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "zord_astro_megaship",
            entityClass = HdEntityClass.ZORD,
            variantId = "megaship",
            displayName = "Astro Megaship",
            pivot = HdPivotPoint(0.50f, 0.930f, 0.930f, 1.16f),
            defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/zord_astro_megaship",
            sequences = buildZordSequences(
                prefix = "zord_astro_megaship",
                walkName = "Hyper-Warp Cruising Pass",
                basicName = "Twin Laser Turret Salvo",
                tailName = "Broadside Thruster Sweep",
                drillName = "Starship Ramming Vector",
                specialName = "Ion Cannon Overcharge",
                victoryName = "Astro Megaship Flyby",
                idleRes = R.drawable.hd_anim_zord_astro_megaship_idle_mechanical,
                idleMd5 = "74c43e1c964c7aa2323ae4d2697bd1fb",
                stanceRes = R.drawable.hd_anim_zord_astro_megaship_battle_stance,
                stanceMd5 = "97bd2e953372e185e670970c329f98c2",
                walkRes = R.drawable.hd_anim_zord_astro_megaship_movement_walk,
                walkMd5 = "d355169732e45b3fb9046edf10846db7",
                basicRes = R.drawable.hd_anim_zord_astro_megaship_basic_attack,
                basicMd5 = "bafb22193754b4ac7db745fcc7f022d7",
                tailRes = R.drawable.hd_anim_zord_astro_megaship_tail_attack,
                tailMd5 = "6f9135f654807ba2a7b0d96f27619d1e",
                drillRes = R.drawable.hd_anim_zord_astro_megaship_drill_attack,
                drillMd5 = "f14870fd916bf4d6640c21d7b49e6cd8",
                specialRes = R.drawable.hd_anim_zord_astro_megaship_special_attack,
                specialMd5 = "89b819f78c2893333d995a13e5d28e03",
                hitRes = R.drawable.hd_anim_zord_astro_megaship_hit_reaction,
                hitMd5 = "801258d95b31c32a0f580012b549385f",
                victoryRes = R.drawable.hd_anim_zord_astro_megaship_victory,
                victoryMd5 = "39452b2187a6b71da7b4080dd82f36f2",
                shutdownRes = R.drawable.hd_anim_zord_astro_megaship_defeat_shutdown,
                shutdownMd5 = "785d91de3765b34edb94628c70cf8727",
            ),
        )
    }

    val astroMegazordPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "zord_astro_megazord",
            entityClass = HdEntityClass.MEGAZORD,
            variantId = "megazord",
            displayName = "Astro Megazord",
            pivot = HdPivotPoint(0.50f, 0.930f, 0.930f, 1.2f),
            defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/zord_astro_megazord",
            sequences = buildZordSequences(
                prefix = "zord_astro_megazord",
                walkName = "Colossal Orbital Advance",
                basicName = "Astro Blaster Beam",
                tailName = "Megazord Shield Bash",
                drillName = "Astro Saber Slash",
                specialName = "Astro Saber Final Strike",
                victoryName = "Astro Megazord Victory",
                idleRes = R.drawable.hd_anim_zord_astro_megazord_idle_mechanical,
                idleMd5 = "e92645556bcf7a1fe85c2232d608f965",
                stanceRes = R.drawable.hd_anim_zord_astro_megazord_battle_stance,
                stanceMd5 = "6af9322f81d989d992b7aa68ded6426c",
                walkRes = R.drawable.hd_anim_zord_astro_megazord_movement_walk,
                walkMd5 = "244818f5a2444c1d26ed9da251e000dc",
                basicRes = R.drawable.hd_anim_zord_astro_megazord_basic_attack,
                basicMd5 = "8cbd3df852349328bd8f9fe0ddd82759",
                tailRes = R.drawable.hd_anim_zord_astro_megazord_tail_attack,
                tailMd5 = "dfd687f8fd3f6c0387abb037f6c54a16",
                drillRes = R.drawable.hd_anim_zord_astro_megazord_drill_attack,
                drillMd5 = "05635b99978bb455e024ee9aa073e322",
                specialRes = R.drawable.hd_anim_zord_astro_megazord_special_attack,
                specialMd5 = "a3bde11117f7346f5996447fd27928c5",
                hitRes = R.drawable.hd_anim_zord_astro_megazord_hit_reaction,
                hitMd5 = "707a030719b0c9da36111975f15f567a",
                victoryRes = R.drawable.hd_anim_zord_astro_megazord_victory,
                victoryMd5 = "abb01248b953f1aa5428357b7b433f38",
                shutdownRes = R.drawable.hd_anim_zord_astro_megazord_defeat_shutdown,
                shutdownMd5 = "add061314c1f589490807d2ce5811803",
            ),
        )
    }

    val lostGalaxyMagnaDefenderPackage: HdCharacterAnimPackage by lazy {
        val baseSeqs = buildRangerSequences(
            prefix = "lost_galaxy_magna_defender",
            basicAttackName = "Magna Defender Cleave",
            weaponAttackName = "Magna Blaster: Saber Rend",
            uniqueAbilityName = "Defender Grid Cannon",
            ultimateAbilityName = "Magna Blaster: Nova Judgment!",
            victoryName = "Magna Defender Sovereign Victory",
            standardIdleRes = R.drawable.hd_anim_lost_galaxy_magna_defender_standard_idle,
            standardIdleMd5 = "c8a03c162865c9b703d1f4c0cabe7d68",
            battleIdleRes = R.drawable.hd_anim_lost_galaxy_magna_defender_battle_idle,
            battleIdleMd5 = "2a8569f22dcfa8cb7257ea48d276f479",
            basicAttackRes = R.drawable.hd_anim_lost_galaxy_magna_defender_basic_grid_attack,
            basicAttackMd5 = "803d10361b18a6141994d966f0ab6b1e",
            weaponAttackRes = R.drawable.hd_anim_lost_galaxy_magna_defender_weapon_attack,
            weaponAttackMd5 = "2e5a5b2bc110be739be2cbe244b66402",
            uniqueAbilityRes = R.drawable.hd_anim_lost_galaxy_magna_defender_unique_ability,
            uniqueAbilityMd5 = "7532487c3fef33ed542046ade2ea4e05",
            ultimateAbilityRes = R.drawable.hd_anim_lost_galaxy_magna_defender_ultimate_ability,
            ultimateAbilityMd5 = "0c1b82fa51fb73b790f16ba30df71dc4",
            hitReactionRes = R.drawable.hd_anim_lost_galaxy_magna_defender_hit_reaction,
            hitReactionMd5 = "1279013085d19fc2c715057e2f5b031b",
            victoryRes = R.drawable.hd_anim_lost_galaxy_magna_defender_victory,
            victoryMd5 = "769082927455d61b203a4a60ca88a725",
            defeatRes = R.drawable.hd_anim_lost_galaxy_magna_defender_defeat,
            defeatMd5 = "b1e37084cea941ce3d53d7e131488c9f",
        ).toMutableMap()

        // Batch 11A: Bespoke per-frame 5-stage choreography, readable 1x/2x/3x timing,
        // and exact measured Sword-blade / Blaster-muzzle VFX anchors (decoupled from sprite pixels).
        fun applyMeasuredFrames(
            state: HdRangerAnimState,
            nominalFps: Float,
            anchors: List<Pair<Float, Float>>,
            frameBuilder: (idx: Int, ax: Float, ay: Float) -> HdAnimFrameMeta,
        ) {
            val existing = baseSeqs.getValue(state.stateKey)
            baseSeqs[state.stateKey] = existing.copy(
                nominalFps = nominalFps,
                frames = anchors.mapIndexed { idx, (ax, ay) -> frameBuilder(idx, ax, ay) },
            )
        }

        // 1. STANDARD_IDLE (8f): pure articulated breathing & cape billow, zero VFX clutter
        applyMeasuredFrames(
            state = HdRangerAnimState.STANDARD_IDLE,
            nominalFps = 10f,
            anchors = List(8) { 0.548f to 0.579f },
        ) { idx, ax, ay ->
            HdAnimFrameMeta(idx, durationMs = 100, vfxCue = HdVfxCueType.NONE, vfxAnchorX = ax, vfxAnchorY = ay, vfxIntensity = 0f)
        }

        // 2. BATTLE_IDLE (8f): Magna Sword poised at ready, subtle blade glint on frame 3 only
        val btlAnchors = listOf(
            0.9448f to 0.6130f, 0.9442f to 0.6177f, 0.9436f to 0.6292f, 0.9456f to 0.6378f,
            0.9444f to 0.6396f, 0.9456f to 0.6378f, 0.9436f to 0.6292f, 0.9442f to 0.6177f,
        )
        applyMeasuredFrames(HdRangerAnimState.BATTLE_IDLE, nominalFps = 12f, anchors = btlAnchors) { idx, ax, ay ->
            HdAnimFrameMeta(
                frameIndex = idx,
                durationMs = 84,
                vfxCue = if (idx == 3) HdVfxCueType.RANGER_GRID_SPARK else HdVfxCueType.NONE,
                vfxAnchorX = ax,
                vfxAnchorY = ay,
                vfxIntensity = if (idx == 3) 0.28f else 0f,
            )
        }

        // 3. BASIC_GRID_ATTACK (12f, Sword Mode): Prep (0-2) -> Swing (3-4) -> Contact (5-6) -> Follow-Through (7-8) -> Recovery (9-11)
        val basicAnchors = listOf(
            0.9448f to 0.6130f, 0.7329f to 0.2198f, 0.5102f to 0.2141f, 0.9093f to 0.3461f,
            0.9439f to 0.5575f, 0.9456f to 0.7436f, 0.9446f to 0.7940f, 0.9454f to 0.8250f,
            0.9458f to 0.7697f, 0.9444f to 0.6814f, 0.9447f to 0.6218f, 0.9448f to 0.6130f,
        )
        val basicDurations = listOf(62, 74, 80, 46, 44, 58, 60, 56, 56, 58, 60, 66)
        applyMeasuredFrames(HdRangerAnimState.BASIC_GRID_ATTACK, nominalFps = 16f, anchors = basicAnchors) { idx, ax, ay ->
            val cue = when (idx) {
                3, 4 -> HdVfxCueType.RANGER_WEAPON_SLASH
                5 -> HdVfxCueType.RANGER_IMPACT_FLASH
                6 -> HdVfxCueType.RANGER_WEAPON_SLASH
                7 -> HdVfxCueType.RANGER_GRID_SPARK
                else -> HdVfxCueType.NONE
            }
            val intensity = when (idx) {
                3 -> 0.52f; 4 -> 0.76f; 5 -> 0.88f; 6 -> 0.82f; 7 -> 0.44f; else -> 0f
            }
            HdAnimFrameMeta(idx, basicDurations[idx], cue, ax, ay, intensity, isImpactFrame = idx == 5 || idx == 6)
        }

        // 4. WEAPON_ATTACK (14f, 2-Hit Sword Combo): Coil (0-2) -> Rising Cut (3-5) -> Overhead Re-Cock (6-7) -> Lunge Cleave (8-9) -> Follow/Recover (10-13)
        val weaponAnchors = listOf(
            0.9448f to 0.6130f, 0.9487f to 0.7904f, 0.9441f to 0.8484f, 0.9433f to 0.5745f,
            0.9449f to 0.4477f, 0.8669f to 0.2912f, 0.4458f to 0.2360f, 0.8786f to 0.3354f,
            0.9438f to 0.7544f, 0.9477f to 0.8206f, 0.9462f to 0.8461f, 0.9462f to 0.7531f,
            0.9434f to 0.6454f, 0.9448f to 0.6130f,
        )
        val weaponDurations = listOf(58, 66, 72, 46, 54, 56, 72, 46, 58, 60, 56, 56, 58, 64)
        applyMeasuredFrames(HdRangerAnimState.WEAPON_ATTACK, nominalFps = 16f, anchors = weaponAnchors) { idx, ax, ay ->
            val cue = when (idx) {
                3, 4 -> HdVfxCueType.RANGER_WEAPON_SLASH
                5 -> HdVfxCueType.RANGER_IMPACT_FLASH
                6 -> HdVfxCueType.RANGER_GRID_SPARK
                7 -> HdVfxCueType.RANGER_WEAPON_SLASH
                8 -> HdVfxCueType.RANGER_IMPACT_FLASH
                9 -> HdVfxCueType.RANGER_WEAPON_SLASH
                10 -> HdVfxCueType.RANGER_GRID_SPARK
                else -> HdVfxCueType.NONE
            }
            val intensity = when (idx) {
                3 -> 0.58f; 4 -> 0.82f; 5 -> 0.78f; 6 -> 0.42f; 7 -> 0.64f; 8 -> 0.90f; 9 -> 0.84f; 10 -> 0.42f; else -> 0f
            }
            HdAnimFrameMeta(idx, weaponDurations[idx], cue, ax, ay, intensity, isImpactFrame = idx == 4 || idx == 5 || idx == 8 || idx == 9)
        }

        // 5. UNIQUE_ABILITY (16f, Blaster Mode — Defender Grid Cannon): Draw (0-2) -> Charge (3-5) -> Twin Discharge (6-9) -> Recoil (10-12) -> Recover (13-15)
        val uniqueAnchors = listOf(
            0.9476f to 0.5330f, 0.9489f to 0.5564f, 0.9492f to 0.5692f, 0.9500f to 0.5751f,
            0.9483f to 0.5750f, 0.9500f to 0.5751f, 0.9493f to 0.4589f, 0.9500f to 0.5484f,
            0.9491f to 0.3999f, 0.9500f to 0.4265f, 0.9500f to 0.4924f, 0.9497f to 0.5539f,
            0.9492f to 0.5692f, 0.9489f to 0.5564f, 0.9479f to 0.5392f, 0.9476f to 0.5330f,
        )
        val uniqueDurations = listOf(62, 62, 64, 66, 68, 56, 58, 54, 58, 62, 56, 56, 56, 58, 60, 64)
        applyMeasuredFrames(HdRangerAnimState.UNIQUE_ABILITY, nominalFps = 16f, anchors = uniqueAnchors) { idx, ax, ay ->
            val cue = when (idx) {
                3, 4, 5 -> HdVfxCueType.RANGER_GRID_SPARK
                6, 8 -> HdVfxCueType.RANGER_LASER_BOLT
                7 -> HdVfxCueType.RANGER_GRID_SPARK
                9 -> HdVfxCueType.RANGER_IMPACT_FLASH
                10 -> HdVfxCueType.RANGER_GRID_SPARK
                else -> HdVfxCueType.NONE
            }
            val intensity = when (idx) {
                3 -> 0.42f; 4 -> 0.58f; 5 -> 0.72f; 6 -> 0.88f; 7 -> 0.48f; 8 -> 0.90f; 9 -> 0.86f; 10 -> 0.44f; else -> 0f
            }
            HdAnimFrameMeta(idx, uniqueDurations[idx], cue, ax, ay, intensity, isImpactFrame = idx == 6 || idx == 8 || idx == 9)
        }

        // 6. ULTIMATE_ABILITY (22f, Blaster Mode — Magna Blaster: Nova Judgment!): Brace (0-3) -> Convergence (4-8) -> Sustained Nova Discharge (9-14) -> Recoil (15-17) -> Recovery (18-21)
        val ultAnchors = listOf(
            0.9476f to 0.5330f, 0.9490f to 0.5586f, 0.9492f to 0.5692f, 0.9490f to 0.5844f,
            0.9484f to 0.5911f, 0.9500f to 0.5888f, 0.9483f to 0.5899f, 0.9479f to 0.5902f,
            0.9499f to 0.5116f, 0.9477f to 0.4308f, 0.9500f to 0.3604f, 0.9488f to 0.3978f,
            0.9377f to 0.3216f, 0.9454f to 0.3361f, 0.9485f to 0.4361f, 0.9491f to 0.5690f,
            0.9484f to 0.5911f, 0.9492f to 0.5802f, 0.9492f to 0.5692f, 0.9489f to 0.5564f,
            0.9479f to 0.5392f, 0.9476f to 0.5330f,
        )
        val ultDurations = listOf(
            62, 62, 64, 68, 66, 66, 68, 70, 62, 54, 56, 56, 56, 62, 58, 56, 56, 56, 58, 60, 62, 66,
        )
        applyMeasuredFrames(HdRangerAnimState.ULTIMATE_ABILITY, nominalFps = 16f, anchors = ultAnchors) { idx, ax, ay ->
            val cue = when (idx) {
                4, 5, 6, 7, 8 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                9, 10, 11, 12 -> HdVfxCueType.RANGER_LASER_BOLT
                13 -> HdVfxCueType.RANGER_IMPACT_FLASH
                14 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                15, 16 -> HdVfxCueType.RANGER_GRID_SPARK
                else -> HdVfxCueType.NONE
            }
            val intensity = when (idx) {
                4 -> 0.42f; 5 -> 0.54f; 6 -> 0.66f; 7 -> 0.76f; 8 -> 0.84f
                9 -> 0.86f; 10 -> 0.92f; 11 -> 0.90f; 12 -> 0.92f; 13 -> 0.95f
                14 -> 0.78f; 15 -> 0.52f; 16 -> 0.36f
                else -> 0f
            }
            HdAnimFrameMeta(idx, ultDurations[idx], cue, ax, ay, intensity, isImpactFrame = idx in 10..13)
        }

        // 7. HIT_REACTION (8f): crisp chest impact flash on frames 0-1, clean grounded defensive stagger & recovery
        val hitAnchors = listOf(
            0.5423f to 0.5790f, 0.5075f to 0.5685f, 0.4916f to 0.5648f, 0.5018f to 0.5685f,
            0.5150f to 0.5728f, 0.5266f to 0.5738f, 0.5395f to 0.5786f, 0.5423f to 0.5790f,
        )
        val hitDurations = listOf(48, 56, 72, 68, 62, 58, 56, 60)
        applyMeasuredFrames(HdRangerAnimState.HIT_REACTION, nominalFps = 16f, anchors = hitAnchors) { idx, ax, ay ->
            HdAnimFrameMeta(
                frameIndex = idx,
                durationMs = hitDurations[idx],
                vfxCue = if (idx <= 1) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE,
                vfxAnchorX = ax,
                vfxAnchorY = ay,
                vfxIntensity = if (idx == 0) 0.78f else if (idx == 1) 0.48f else 0f,
                isImpactFrame = idx == 0,
            )
        }

        // 8. VICTORY (14f): Sword flourish -> Sovereign Knight Salute with victory shine on raised Magna Sword blade
        val vicAnchors = listOf(
            0.9448f to 0.6130f, 0.9500f to 0.8028f, 0.9183f to 0.8567f, 0.9452f to 0.5745f,
            0.9478f to 0.4058f, 0.8292f to 0.2482f, 0.7879f to 0.2219f, 0.7708f to 0.2031f,
            0.7794f to 0.2139f, 0.7879f to 0.2219f, 0.7708f to 0.2031f, 0.7794f to 0.2139f,
            0.7879f to 0.2219f, 0.7708f to 0.2031f,
        )
        applyMeasuredFrames(HdRangerAnimState.VICTORY, nominalFps = 14f, anchors = vicAnchors) { idx, ax, ay ->
            val cue = when {
                idx in 6..12 -> HdVfxCueType.RANGER_VICTORY_SHINE
                idx == 4 || idx == 5 -> HdVfxCueType.RANGER_GRID_SPARK
                else -> HdVfxCueType.NONE
            }
            val intensity = when {
                idx in 6..10 -> 0.72f
                idx == 11 || idx == 12 -> 0.52f
                idx == 4 || idx == 5 -> 0.42f
                else -> 0f
            }
            HdAnimFrameMeta(idx, durationMs = if (idx >= 6) 82 else 68, vfxCue = cue, vfxAnchorX = ax, vfxAnchorY = ay, vfxIntensity = intensity)
        }

        // 9. DEFEAT (14f): Heavy stagger -> Grounded drop to one knee -> Exhausted bowed hold
        val defAnchors = listOf(
            0.5423f to 0.5790f, 0.5219f to 0.5731f, 0.5181f to 0.5697f, 0.5525f to 0.5871f,
            0.5757f to 0.6103f, 0.5696f to 0.6273f, 0.5765f to 0.6539f, 0.5851f to 0.6579f,
            0.5916f to 0.6613f, 0.5871f to 0.6599f, 0.5851f to 0.6579f, 0.5916f to 0.6613f,
            0.5868f to 0.6596f, 0.5916f to 0.6613f,
        )
        applyMeasuredFrames(HdRangerAnimState.DEFEAT, nominalFps = 12f, anchors = defAnchors) { idx, ax, ay ->
            HdAnimFrameMeta(
                frameIndex = idx,
                durationMs = if (idx >= 8) 96 else 74,
                vfxCue = if (idx == 0) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE,
                vfxAnchorX = ax,
                vfxAnchorY = ay,
                vfxIntensity = if (idx == 0) 0.62f else 0f,
            )
        }

        val battleIdleSeq = baseSeqs.getValue(HdRangerAnimState.BATTLE_IDLE.stateKey)
        val weaponSeq = baseSeqs.getValue(HdRangerAnimState.WEAPON_ATTACK.stateKey)
        val victorySeq = baseSeqs.getValue(HdRangerAnimState.VICTORY.stateKey)
        baseSeqs[HdRangerAnimState.BLOCK_REACTION.stateKey] = battleIdleSeq.copy(
            stateKey = HdRangerAnimState.BLOCK_REACTION.stateKey,
            displayName = "Aegis Guard Brace",
            looping = false,
            nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            frames = battleIdleSeq.frames.mapIndexed { idx, f ->
                f.copy(
                    durationMs = 64,
                    vfxCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
                    vfxAnchorX = 0.64f,
                    vfxAnchorY = 0.52f,
                    vfxIntensity = if (idx in 2..5) 0.85f else 0.48f,
                    isImpactFrame = idx == 3 || idx == 4,
                )
            },
        )
        baseSeqs[HdRangerAnimState.COMBO_SEQUENCE.stateKey] = weaponSeq.copy(
            stateKey = HdRangerAnimState.COMBO_SEQUENCE.stateKey,
            displayName = "Magna Blaster: Saber & Blast Chain",
        )
        baseSeqs[HdRangerAnimState.ENTRANCE.stateKey] = battleIdleSeq.copy(
            stateKey = HdRangerAnimState.ENTRANCE.stateKey,
            displayName = "Obsidian Cape Descent Entrance",
            looping = false,
            nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        )
        baseSeqs[HdRangerAnimState.ROLL_CALL.stateKey] = victorySeq.copy(
            stateKey = HdRangerAnimState.ROLL_CALL.stateKey,
            displayName = "Magna Defender! Terra Venture Roll Call",
        )
        HdCharacterAnimPackage(
            entityId = "lost_galaxy_magna_defender",
            entityClass = HdEntityClass.RANGER,
            variantId = "classic",
            displayName = "Mike — Magna Defender",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/lost_galaxy_magna_defender",
            sequences = baseSeqs,
        )
    }

    val torozordMegaDefenderPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "zord_torozord",
            entityClass = HdEntityClass.MEGAZORD,
            variantId = "mega_defender",
            displayName = "Mega Defender (Giant Mode)",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.12f),
            defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/zord_torozord",
            sequences = buildZordSequences(
                prefix = "zord_torozord",
                walkName = "Mega Defender Heavy March",
                basicName = "Mega Defender Horn Ram",
                tailName = "Twin Bull Sword Whirlwind",
                drillName = "Giant Knight Charge",
                specialName = "Knight Axe: Giga-Toro Cleave",
                victoryName = "Mega Defender Triumph",
                idleRes = R.drawable.hd_anim_zord_torozord_idle_mechanical,
                idleMd5 = "ff224078c360dd26743dcc4071b30c53",
                stanceRes = R.drawable.hd_anim_zord_torozord_battle_stance,
                stanceMd5 = "1a2f484327da2c0a0c6c747deed1a0c2",
                walkRes = R.drawable.hd_anim_zord_torozord_movement_walk,
                walkMd5 = "840e4539767c75d4097fc5875e307567",
                basicRes = R.drawable.hd_anim_zord_torozord_basic_attack,
                basicMd5 = "0bb60398cf42b58a48827d7f6cebc5df",
                tailRes = R.drawable.hd_anim_zord_torozord_tail_attack,
                tailMd5 = "80f4b826d31cb883cdde6e35766c1ca3",
                drillRes = R.drawable.hd_anim_zord_torozord_drill_attack,
                drillMd5 = "31e6a4f59f55ad8eee23130fcc18088b",
                specialRes = R.drawable.hd_anim_zord_torozord_special_attack,
                specialMd5 = "75c40485f69b2546d02060ab2f36e5f6",
                hitRes = R.drawable.hd_anim_zord_torozord_hit_reaction,
                hitMd5 = "5bd0fd833d27106d10560a5a347525df",
                victoryRes = R.drawable.hd_anim_zord_torozord_victory,
                victoryMd5 = "6f3d5d757322262afd30af3a7d6f20d4",
                shutdownRes = R.drawable.hd_anim_zord_torozord_defeat_shutdown,
                shutdownMd5 = "48ecf8859f69f580e9898a591c55dca3",
            ),
        )
    }

    val torozordBullPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "zord_torozord_bull",
            entityClass = HdEntityClass.ZORD,
            variantId = "torozord",
            displayName = "Torozord (Bull Mode)",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.12f),
            defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/zord_torozord_bull",
            sequences = buildZordSequences(
                prefix = "zord_torozord_bull",
                walkName = "Taurus Armored Stampede",
                basicName = "Taurus Iron Horn Stampede",
                tailName = "Taurus Crimson Eye Beam",
                drillName = "Golden Horn Gore",
                specialName = "Obsidian Taurus Ram Overdrive",
                victoryName = "Torozord Bull Roar",
                idleRes = R.drawable.hd_anim_zord_torozord_bull_idle_mechanical,
                idleMd5 = "095208b6e96d00722c1161f970314a6a",
                stanceRes = R.drawable.hd_anim_zord_torozord_bull_battle_stance,
                stanceMd5 = "30fb38f9b9b7ad80a68d52e18efdc3d3",
                walkRes = R.drawable.hd_anim_zord_torozord_bull_movement_walk,
                walkMd5 = "11a7c346d06cb82ad485940b490e95ca",
                basicRes = R.drawable.hd_anim_zord_torozord_bull_basic_attack,
                basicMd5 = "0926cf5a624ce845870546cee6f4fb04",
                tailRes = R.drawable.hd_anim_zord_torozord_bull_tail_attack,
                tailMd5 = "5553d4609a7131d0e752af1518886b4c",
                drillRes = R.drawable.hd_anim_zord_torozord_bull_drill_attack,
                drillMd5 = "03f615af5407ceaa111e22d59c0a621f",
                specialRes = R.drawable.hd_anim_zord_torozord_bull_special_attack,
                specialMd5 = "5de3da8a4b3103ada7a5458d70cfb76f",
                hitRes = R.drawable.hd_anim_zord_torozord_bull_hit_reaction,
                hitMd5 = "71cae90094da7a10759fed7aa824eb84",
                victoryRes = R.drawable.hd_anim_zord_torozord_bull_victory,
                victoryMd5 = "87429b671922a90fb4f89cb39b405445",
                shutdownRes = R.drawable.hd_anim_zord_torozord_bull_defeat_shutdown,
                shutdownMd5 = "91879d3c707c2fc0ea594d29743ce99d",
            ),
        )
    }

    val torozordMountedPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "zord_torozord_mounted",
            entityClass = HdEntityClass.ZORD,
            variantId = "mounted",
            displayName = "Torozord (Mounted Mode)",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.14f),
            defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/zord_torozord_mounted",
            sequences = buildZordSequences(
                prefix = "zord_torozord_mounted",
                walkName = "Taurus Cavalry Gallop",
                basicName = "Taurus Cavalry Trample",
                tailName = "Mounted Twin Bull Cavalry Sweep",
                drillName = "Saddle Horn Break",
                specialName = "Twin Bull Cavalry Lancer",
                victoryName = "Mounted Defender Triumph",
                idleRes = R.drawable.hd_anim_zord_torozord_mounted_idle_mechanical,
                idleMd5 = "46b91b40d5c6020b353c6923c9bb2214",
                stanceRes = R.drawable.hd_anim_zord_torozord_mounted_battle_stance,
                stanceMd5 = "7b95c42afae509c7a9254e13ff3ab66e",
                walkRes = R.drawable.hd_anim_zord_torozord_mounted_movement_walk,
                walkMd5 = "01bdd57084ade76f19ca2a2bdae004bd",
                basicRes = R.drawable.hd_anim_zord_torozord_mounted_basic_attack,
                basicMd5 = "7e0e88ccd25fafe3354c68aab225bca5",
                tailRes = R.drawable.hd_anim_zord_torozord_mounted_tail_attack,
                tailMd5 = "d46681e19aeec1c821db1b65b6d8f4dc",
                drillRes = R.drawable.hd_anim_zord_torozord_mounted_drill_attack,
                drillMd5 = "462775c4a96a43c0d4dfe73d4ccae9be",
                specialRes = R.drawable.hd_anim_zord_torozord_mounted_special_attack,
                specialMd5 = "213cd148f798721aa6bccec067392f6f",
                hitRes = R.drawable.hd_anim_zord_torozord_mounted_hit_reaction,
                hitMd5 = "c12bed57a9767bdb00aba275fc9d5027",
                victoryRes = R.drawable.hd_anim_zord_torozord_mounted_victory,
                victoryMd5 = "377cdd1869c16ace48faef91aa86040c",
                shutdownRes = R.drawable.hd_anim_zord_torozord_mounted_defeat_shutdown,
                shutdownMd5 = "a9f37a417068b71d88fcfcae9a95b041",
            ),
        )
    }

    val torozordMegazordPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "zord_torozord_megazord",
            entityClass = HdEntityClass.MEGAZORD,
            variantId = "toro_megazord",
            displayName = "Defender Torozord (Toro Megazord)",
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.16f),
            defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/zord_torozord_megazord",
            sequences = buildZordSequences(
                prefix = "zord_torozord_megazord",
                walkName = "Defender Torozord Titan Stride",
                basicName = "Defender Torozord Titan Slam",
                tailName = "Twin Bull Sword Horizon Spin",
                drillName = "Chained Taurus Breaker",
                specialName = "Knight Axe: Sovereign Crag Breaker",
                victoryName = "Defender Torozord Victory",
                idleRes = R.drawable.hd_anim_zord_torozord_megazord_idle_mechanical,
                idleMd5 = "4e9f9df1a0aa88e18e87a55fbcbf8df5",
                stanceRes = R.drawable.hd_anim_zord_torozord_megazord_battle_stance,
                stanceMd5 = "e79bef1cf8e9c246b1b0b9fdda2c5ea2",
                walkRes = R.drawable.hd_anim_zord_torozord_megazord_movement_walk,
                walkMd5 = "50d2e110a95421626ef373baa59734a2",
                basicRes = R.drawable.hd_anim_zord_torozord_megazord_basic_attack,
                basicMd5 = "e68820db44ae7b97daa784dabbadbac7",
                tailRes = R.drawable.hd_anim_zord_torozord_megazord_tail_attack,
                tailMd5 = "33f1184b3e8c37d6b99030362fa74728",
                drillRes = R.drawable.hd_anim_zord_torozord_megazord_drill_attack,
                drillMd5 = "eb61258e457799634925b1019e0589ed",
                specialRes = R.drawable.hd_anim_zord_torozord_megazord_special_attack,
                specialMd5 = "7eabf6fb6fce1ba215141d791a6b15f5",
                hitRes = R.drawable.hd_anim_zord_torozord_megazord_hit_reaction,
                hitMd5 = "414dfb1c7aab2eaf9cc4e3f8762ebbf4",
                victoryRes = R.drawable.hd_anim_zord_torozord_megazord_victory,
                victoryMd5 = "7f93a03cdd579054de66cfab1b469598",
                shutdownRes = R.drawable.hd_anim_zord_torozord_megazord_defeat_shutdown,
                shutdownMd5 = "a7a008194fe573dffbdb8e1dac66a318",
            ),
        )
    }
}
