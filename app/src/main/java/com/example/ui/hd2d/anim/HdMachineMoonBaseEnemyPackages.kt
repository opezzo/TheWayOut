package com.example.ui.hd2d.anim

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Authoritative HD Sprite-Sheet Animation Packages for Machine Moon Base Wave 2 & Wave 3 Enemies and Bosses.
 *
 * Wave 2:
 * - King Mondo (`king_mondo`) — preserves existing approved sprite identity verbatim, adds full boss states
 *   plus dedicated Upset / Angry Ear-Sparks animation (`ANGRY_EAR_SPARKS`) with separate PixelVfxEngine cue.
 * - Giant King Mondo (`giant_king_mondo`) — high-detail 384x384 giant-scale cells preserving King Mondo's identity.
 * - Bomb Cog (`bomb_cog`) — explosive saboteur with 2-turn fuse countdown, defuse/kick stagger, and detonation cues.
 * - Conduit Drone (`conduit_drone`) — hovering support drone with shield tether, charging, and interrupt backlash.
 *
 * Wave 3:
 * - Prince Sprocket (`prince_sprocket`) — royal taunts, Toy Shield, bomb reactions, phase escalation.
 * - Queen Machina (`queen_machina`) — Monocle frequency shield, polarity shift, orbital beam telegraph.
 * - Princess Archerina (`princess_archerina`) — bow draws, Marked targeting, Prism Veil, Heart-Piercer telegraph.
 * - Prince Gasket (`prince_gasket`) — Duel Mark, Surge Barrier, capacitor sync, overload interrupt.
 * - Klank & Orbus (`klank_orbus`, plus paired solo sub-packages `klank_solo` & `orbus_solo` for Orbus 50% HP enlargement).
 * - Artillery Bombardier (`machine_artillery`) — targeting/aiming, marked lock, cannon firing recoil, reload.
 */
object HdMachineMoonBaseEnemyPackages {

    private fun standardEnemyAndBossSequences(
        atlas: HdAtlasSheetMeta,
        weight: HdMotionWeightProfile,
        telegraphCue: HdVfxCueType = HdVfxCueType.ENEMY_TELEGRAPH_LOCK,
        specialCue: HdVfxCueType = HdVfxCueType.BOSS_PHASE_SURGE,
        mechanicCue: HdVfxCueType = HdVfxCueType.ENEMY_SHIELD_TETHER,
        includeBossStates: Boolean = false,
        includeMondoEarSparks: Boolean = false,
    ): Map<String, HdAnimSequenceMeta> {
        val map = linkedMapOf<String, HdAnimSequenceMeta>()

        map[HdEnemyAnimState.IDLE.stateKey] = HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.IDLE.stateKey,
            displayName = HdEnemyAnimState.IDLE.displayName,
            atlas = atlas,
            nominalFps = 6f,
            frames = listOf(
                HdAnimFrameMeta(0, 170),
                HdAnimFrameMeta(1, 165),
                HdAnimFrameMeta(2, 170),
                HdAnimFrameMeta(1, 165),
            ),
            looping = true,
            weightProfile = weight,
        )
        map[HdEnemyAnimState.ALERT_READY.stateKey] = HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.ALERT_READY.stateKey,
            displayName = HdEnemyAnimState.ALERT_READY.displayName,
            atlas = atlas,
            nominalFps = 8f,
            frames = listOf(
                HdAnimFrameMeta(0, 125),
                HdAnimFrameMeta(3, 120),
                HdAnimFrameMeta(2, 125),
                HdAnimFrameMeta(3, 120),
            ),
            looping = true,
            weightProfile = weight,
        )
        map[HdEnemyAnimState.BASIC_ATTACK.stateKey] = HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.BASIC_ATTACK.stateKey,
            displayName = HdEnemyAnimState.BASIC_ATTACK.displayName,
            atlas = atlas,
            nominalFps = 11f,
            frames = listOf(
                HdAnimFrameMeta(7, 110),
                HdAnimFrameMeta(8, 120, isImpactFrame = true, vfxCue = HdVfxCueType.ZORD_ATTACK_FLASH, vfxAnchorX = 0.22f, vfxAnchorY = 0.46f, vfxIntensity = 0.72f),
                HdAnimFrameMeta(9, 100),
                HdAnimFrameMeta(0, 90),
            ),
            looping = false,
            nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
            weightProfile = weight,
        )
        map[HdEnemyAnimState.TELEGRAPH_CHARGE.stateKey] = HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.TELEGRAPH_CHARGE.stateKey,
            displayName = HdEnemyAnimState.TELEGRAPH_CHARGE.displayName,
            atlas = atlas,
            nominalFps = 8f,
            frames = listOf(
                HdAnimFrameMeta(10, 140, vfxCue = telegraphCue, vfxAnchorX = 0.30f, vfxAnchorY = 0.36f, vfxIntensity = 0.78f),
                HdAnimFrameMeta(11, 135, vfxCue = telegraphCue, vfxAnchorX = 0.28f, vfxAnchorY = 0.34f, vfxIntensity = 0.94f),
                HdAnimFrameMeta(10, 130, vfxCue = telegraphCue, vfxAnchorX = 0.30f, vfxAnchorY = 0.36f, vfxIntensity = 0.85f),
            ),
            looping = true,
            weightProfile = weight,
        )
        map[HdEnemyAnimState.SPECIAL_ABILITY.stateKey] = HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.SPECIAL_ABILITY.stateKey,
            displayName = HdEnemyAnimState.SPECIAL_ABILITY.displayName,
            atlas = atlas,
            nominalFps = 10f,
            frames = listOf(
                HdAnimFrameMeta(10, 110, vfxCue = specialCue, vfxAnchorX = 0.32f, vfxAnchorY = 0.38f, vfxIntensity = 0.65f),
                HdAnimFrameMeta(11, 110, vfxCue = specialCue, vfxAnchorX = 0.28f, vfxAnchorY = 0.36f, vfxIntensity = 0.92f),
                HdAnimFrameMeta(12, 130, isImpactFrame = true, vfxCue = specialCue, vfxAnchorX = 0.20f, vfxAnchorY = 0.44f, vfxIntensity = 1.0f),
                HdAnimFrameMeta(9, 105),
            ),
            looping = false,
            nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
            weightProfile = weight,
        )
        map[HdEnemyAnimState.GUARD_SHIELD.stateKey] = HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.GUARD_SHIELD.stateKey,
            displayName = HdEnemyAnimState.GUARD_SHIELD.displayName,
            atlas = atlas,
            nominalFps = 7f,
            frames = listOf(
                HdAnimFrameMeta(13, 150, vfxCue = mechanicCue, vfxAnchorX = 0.36f, vfxAnchorY = 0.48f, vfxIntensity = 0.65f),
                HdAnimFrameMeta(14, 150, vfxCue = mechanicCue, vfxAnchorX = 0.34f, vfxAnchorY = 0.46f, vfxIntensity = 0.78f),
            ),
            looping = true,
            weightProfile = weight,
        )
        map[HdEnemyAnimState.MECHANIC_INTERACT.stateKey] = HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.MECHANIC_INTERACT.stateKey,
            displayName = HdEnemyAnimState.MECHANIC_INTERACT.displayName,
            atlas = atlas,
            nominalFps = 8f,
            frames = listOf(
                HdAnimFrameMeta(15, 135, vfxCue = mechanicCue, vfxAnchorX = 0.46f, vfxAnchorY = 0.32f, vfxIntensity = 0.75f),
                HdAnimFrameMeta(16, 135, vfxCue = mechanicCue, vfxAnchorX = 0.46f, vfxAnchorY = 0.30f, vfxIntensity = 0.90f),
                HdAnimFrameMeta(17, 135, vfxCue = mechanicCue, vfxAnchorX = 0.46f, vfxAnchorY = 0.28f, vfxIntensity = 1.0f),
                HdAnimFrameMeta(18, 135, vfxCue = mechanicCue, vfxAnchorX = 0.46f, vfxAnchorY = 0.32f, vfxIntensity = 0.70f),
            ),
            looping = true,
            weightProfile = weight,
        )
        map[HdEnemyAnimState.INTERRUPT_STAGGER.stateKey] = HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.INTERRUPT_STAGGER.stateKey,
            displayName = HdEnemyAnimState.INTERRUPT_STAGGER.displayName,
            atlas = atlas,
            nominalFps = 9f,
            frames = listOf(
                HdAnimFrameMeta(19, 110, vfxCue = HdVfxCueType.ENEMY_INTERRUPT_SHATTER, vfxAnchorX = 0.48f, vfxAnchorY = 0.42f, vfxIntensity = 0.95f),
                HdAnimFrameMeta(20, 125, vfxCue = HdVfxCueType.ENEMY_INTERRUPT_SHATTER, vfxAnchorX = 0.48f, vfxAnchorY = 0.44f, vfxIntensity = 0.72f),
                HdAnimFrameMeta(21, 140),
            ),
            looping = false,
            nextStateKey = HdEnemyAnimState.VULNERABLE_EXPOSED.stateKey,
            weightProfile = weight,
        )
        map[HdEnemyAnimState.VULNERABLE_EXPOSED.stateKey] = HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.VULNERABLE_EXPOSED.stateKey,
            displayName = HdEnemyAnimState.VULNERABLE_EXPOSED.displayName,
            atlas = atlas,
            nominalFps = 6f,
            frames = listOf(
                HdAnimFrameMeta(20, 175),
                HdAnimFrameMeta(21, 175),
            ),
            looping = true,
            weightProfile = weight,
        )
        map[HdEnemyAnimState.HIT_REACTION.stateKey] = HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.HIT_REACTION.stateKey,
            displayName = HdEnemyAnimState.HIT_REACTION.displayName,
            atlas = atlas,
            nominalFps = 12f,
            frames = listOf(
                HdAnimFrameMeta(19, 90, isImpactFrame = true),
                HdAnimFrameMeta(20, 100),
                HdAnimFrameMeta(1, 80),
            ),
            looping = false,
            nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
            weightProfile = weight,
        )
        map[HdEnemyAnimState.DEFEAT.stateKey] = HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.DEFEAT.stateKey,
            displayName = HdEnemyAnimState.DEFEAT.displayName,
            atlas = atlas,
            nominalFps = 7f,
            frames = listOf(
                HdAnimFrameMeta(19, 100),
                HdAnimFrameMeta(22, 160),
                HdAnimFrameMeta(23, 240),
            ),
            looping = false,
            holdLastFrame = true,
            weightProfile = weight,
        )
        map[HdEnemyAnimState.SPAWN_DROP.stateKey] = HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.SPAWN_DROP.stateKey,
            displayName = HdEnemyAnimState.SPAWN_DROP.displayName,
            atlas = atlas,
            nominalFps = 10f,
            frames = listOf(
                HdAnimFrameMeta(5, 95),
                HdAnimFrameMeta(3, 105),
                HdAnimFrameMeta(0, 100),
            ),
            looping = false,
            nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
            weightProfile = weight,
        )

        if (includeBossStates) {
            map[HdEnemyAnimState.INTRO_TAUNT.stateKey] = HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.INTRO_TAUNT.stateKey,
                displayName = HdEnemyAnimState.INTRO_TAUNT.displayName,
                atlas = atlas,
                nominalFps = 8f,
                frames = listOf(
                    HdAnimFrameMeta(4, 130),
                    HdAnimFrameMeta(5, 145),
                    HdAnimFrameMeta(6, 130),
                    HdAnimFrameMeta(0, 110),
                ),
                looping = false,
                nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                weightProfile = weight,
            )
            map[HdEnemyAnimState.PHASE_TRANSITION.stateKey] = HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.PHASE_TRANSITION.stateKey,
                displayName = HdEnemyAnimState.PHASE_TRANSITION.displayName,
                atlas = atlas,
                nominalFps = 9f,
                frames = listOf(
                    HdAnimFrameMeta(4, 115, vfxCue = HdVfxCueType.BOSS_PHASE_SURGE, vfxAnchorX = 0.50f, vfxAnchorY = 0.48f, vfxIntensity = 0.72f),
                    HdAnimFrameMeta(15, 115, vfxCue = HdVfxCueType.BOSS_PHASE_SURGE, vfxAnchorX = 0.50f, vfxAnchorY = 0.46f, vfxIntensity = 0.90f),
                    HdAnimFrameMeta(5, 135, vfxCue = HdVfxCueType.BOSS_PHASE_SURGE, vfxAnchorX = 0.50f, vfxAnchorY = 0.44f, vfxIntensity = 1.0f),
                    HdAnimFrameMeta(6, 115),
                ),
                looping = false,
                nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                weightProfile = weight,
            )
            map[HdEnemyAnimState.ENV_SYNCHRONIZE.stateKey] = HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.ENV_SYNCHRONIZE.stateKey,
                displayName = HdEnemyAnimState.ENV_SYNCHRONIZE.displayName,
                atlas = atlas,
                nominalFps = 8f,
                frames = listOf(
                    HdAnimFrameMeta(10, 130, vfxCue = HdVfxCueType.ENV_CAPACITOR_ARC, vfxAnchorX = 0.48f, vfxAnchorY = 0.34f, vfxIntensity = 0.85f),
                    HdAnimFrameMeta(11, 140, vfxCue = HdVfxCueType.ENV_CAPACITOR_ARC, vfxAnchorX = 0.48f, vfxAnchorY = 0.32f, vfxIntensity = 1.0f),
                    HdAnimFrameMeta(14, 120),
                ),
                looping = false,
                nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                weightProfile = weight,
            )
            map[HdEnemyAnimState.ULTIMATE_FINISHER.stateKey] = HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.ULTIMATE_FINISHER.stateKey,
                displayName = HdEnemyAnimState.ULTIMATE_FINISHER.displayName,
                atlas = atlas,
                nominalFps = 10f,
                frames = listOf(
                    HdAnimFrameMeta(4, 100, vfxCue = specialCue, vfxAnchorX = 0.44f, vfxAnchorY = 0.34f, vfxIntensity = 0.72f),
                    HdAnimFrameMeta(11, 110, vfxCue = specialCue, vfxAnchorX = 0.36f, vfxAnchorY = 0.36f, vfxIntensity = 0.94f),
                    HdAnimFrameMeta(12, 135, isImpactFrame = true, vfxCue = specialCue, vfxAnchorX = 0.22f, vfxAnchorY = 0.44f, vfxIntensity = 1.0f),
                    HdAnimFrameMeta(8, 120, isImpactFrame = true, vfxCue = specialCue, vfxAnchorX = 0.18f, vfxAnchorY = 0.46f, vfxIntensity = 0.95f),
                    HdAnimFrameMeta(9, 100),
                ),
                looping = false,
                nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                weightProfile = weight,
            )
        }

        if (includeMondoEarSparks) {
            // King Mondo Upset / Angry Ear-Sparks animation:
            // Rapid furious head/shoulder tremor with NO sparks baked into sprite artwork;
            // electrical sparks shoot outward from both ears via separate PixelVfxEngine / HdVfxCueType.MONDO_EAR_SPARKS
            // and transition naturally back into IDLE.
            map[HdEnemyAnimState.ANGRY_EAR_SPARKS.stateKey] = HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.ANGRY_EAR_SPARKS.stateKey,
                displayName = HdEnemyAnimState.ANGRY_EAR_SPARKS.displayName,
                atlas = atlas,
                nominalFps = 12f,
                frames = listOf(
                    HdAnimFrameMeta(15, 95, vfxCue = HdVfxCueType.MONDO_EAR_SPARKS, vfxAnchorX = 0.46f, vfxAnchorY = 0.32f, vfxIntensity = 0.85f),
                    HdAnimFrameMeta(16, 95, vfxCue = HdVfxCueType.MONDO_EAR_SPARKS, vfxAnchorX = 0.46f, vfxAnchorY = 0.32f, vfxIntensity = 1.0f),
                    HdAnimFrameMeta(17, 95, vfxCue = HdVfxCueType.MONDO_EAR_SPARKS, vfxAnchorX = 0.46f, vfxAnchorY = 0.32f, vfxIntensity = 1.0f),
                    HdAnimFrameMeta(16, 95, vfxCue = HdVfxCueType.MONDO_EAR_SPARKS, vfxAnchorX = 0.46f, vfxAnchorY = 0.32f, vfxIntensity = 0.95f),
                    HdAnimFrameMeta(15, 95, vfxCue = HdVfxCueType.MONDO_EAR_SPARKS, vfxAnchorX = 0.46f, vfxAnchorY = 0.32f, vfxIntensity = 0.88f),
                    HdAnimFrameMeta(17, 95, vfxCue = HdVfxCueType.MONDO_EAR_SPARKS, vfxAnchorX = 0.46f, vfxAnchorY = 0.32f, vfxIntensity = 0.82f),
                    HdAnimFrameMeta(18, 120, vfxCue = HdVfxCueType.MONDO_EAR_SPARKS, vfxAnchorX = 0.46f, vfxAnchorY = 0.32f, vfxIntensity = 0.45f),
                    HdAnimFrameMeta(0, 110, vfxCue = HdVfxCueType.NONE, vfxIntensity = 0f),
                ),
                looping = false,
                holdLastFrame = false,
                nextStateKey = HdEnemyAnimState.IDLE.stateKey,
                weightProfile = weight,
            )
        }

        return map
    }

    private fun atlas24(
        @DrawableRes resId: Int,
        resName: String,
        md5: String,
    ): HdAtlasSheetMeta = HdAtlasSheetMeta(
        drawableRes = resId,
        resourceName = resName,
        md5Hash = md5,
        atlasWidthPx = 1536,
        atlasHeightPx = 1024,
        cellWidthPx = 256,
        cellHeightPx = 256,
        columns = 6,
        rows = 4,
        frameCount = 24,
    )

    // =========================================================================
    // WAVE 2 PACKAGES
    // =========================================================================

    val kingMondoPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "king_mondo",
        entityClass = HdEntityClass.BOSS,
        displayName = "King Mondo",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 1.0f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_king_mondo,
                resName = "hd_sheet_mmb_king_mondo",
                md5 = "623f7f2a13e6ba1e0041543f78fa62a0",
            ),
            weight = HdMotionWeightProfile.HEAVY_MECHANICAL,
            telegraphCue = HdVfxCueType.BOSS_DAMOCLES_LIGHTNING,
            specialCue = HdVfxCueType.BOSS_DAMOCLES_LIGHTNING,
            mechanicCue = HdVfxCueType.BOSS_PHASE_SURGE,
            includeBossStates = true,
            includeMondoEarSparks = true,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_king_mondo_option_b.png",
    )

    private val giantMondoAtlas = HdAtlasSheetMeta(
        drawableRes = R.drawable.hd_sheet_mmb_giant_king_mondo,
        resourceName = "hd_sheet_mmb_giant_king_mondo",
        md5Hash = "7c0402257c8917a4f4104bcf80159dba",
        atlasWidthPx = 1536,
        atlasHeightPx = 1536,
        cellWidthPx = 384,
        cellHeightPx = 384,
        columns = 4,
        rows = 4,
        frameCount = 16,
    )

    val giantKingMondoPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "giant_king_mondo",
        entityClass = HdEntityClass.BOSS,
        variantId = "giant_zord_scale",
        displayName = "Giant King Mondo",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.935f, groundAlignY = 0.935f, referenceScale = 1.35f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = linkedMapOf(
            HdEnemyAnimState.IDLE.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.IDLE.stateKey,
                displayName = "Giant Idle",
                atlas = giantMondoAtlas,
                nominalFps = 5f,
                frames = listOf(HdAnimFrameMeta(0, 210), HdAnimFrameMeta(1, 200), HdAnimFrameMeta(2, 210), HdAnimFrameMeta(1, 200)),
                looping = true,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.ALERT_READY.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                displayName = "Giant Combat Ready",
                atlas = giantMondoAtlas,
                nominalFps = 6f,
                frames = listOf(HdAnimFrameMeta(0, 170), HdAnimFrameMeta(1, 160), HdAnimFrameMeta(2, 170)),
                looping = true,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.INTRO_TAUNT.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.INTRO_TAUNT.stateKey,
                displayName = "Giant Imperial Proclamation",
                atlas = giantMondoAtlas,
                nominalFps = 7f,
                frames = listOf(HdAnimFrameMeta(3, 150), HdAnimFrameMeta(4, 170), HdAnimFrameMeta(0, 140)),
                looping = false,
                nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.PHASE_TRANSITION.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.PHASE_TRANSITION.stateKey,
                displayName = "Giant Damocles Surge",
                atlas = giantMondoAtlas,
                nominalFps = 8f,
                frames = listOf(
                    HdAnimFrameMeta(3, 130, vfxCue = HdVfxCueType.BOSS_PHASE_SURGE, vfxAnchorX = 0.50f, vfxAnchorY = 0.48f, vfxIntensity = 0.85f),
                    HdAnimFrameMeta(4, 150, vfxCue = HdVfxCueType.BOSS_DAMOCLES_LIGHTNING, vfxAnchorX = 0.44f, vfxAnchorY = 0.36f, vfxIntensity = 1.0f),
                    HdAnimFrameMeta(0, 130),
                ),
                looping = false,
                nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.GIANT_SWEEP.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.GIANT_SWEEP.stateKey,
                displayName = "Giant Damocles Sweep",
                atlas = giantMondoAtlas,
                nominalFps = 9f,
                frames = listOf(
                    HdAnimFrameMeta(5, 130),
                    HdAnimFrameMeta(6, 145, isImpactFrame = true, vfxCue = HdVfxCueType.ZORD_TAIL_SWEEP, vfxAnchorX = 0.20f, vfxAnchorY = 0.48f, vfxIntensity = 1.0f),
                    HdAnimFrameMeta(7, 120),
                    HdAnimFrameMeta(0, 100),
                ),
                looping = false,
                nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.BASIC_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.BASIC_ATTACK.stateKey,
                displayName = "Giant Sword Strike",
                atlas = giantMondoAtlas,
                nominalFps = 9f,
                frames = listOf(
                    HdAnimFrameMeta(5, 125),
                    HdAnimFrameMeta(6, 140, isImpactFrame = true, vfxCue = HdVfxCueType.ZORD_ATTACK_FLASH, vfxAnchorX = 0.22f, vfxAnchorY = 0.46f, vfxIntensity = 0.95f),
                    HdAnimFrameMeta(7, 115),
                ),
                looping = false,
                nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.GIANT_BEAM.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.GIANT_BEAM.stateKey,
                displayName = "Giant Sovereign Beam",
                atlas = giantMondoAtlas,
                nominalFps = 9f,
                frames = listOf(
                    HdAnimFrameMeta(8, 125, vfxCue = HdVfxCueType.BOSS_DAMOCLES_LIGHTNING, vfxAnchorX = 0.34f, vfxAnchorY = 0.38f, vfxIntensity = 0.82f),
                    HdAnimFrameMeta(9, 135, vfxCue = HdVfxCueType.BOSS_DAMOCLES_LIGHTNING, vfxAnchorX = 0.28f, vfxAnchorY = 0.40f, vfxIntensity = 1.0f),
                    HdAnimFrameMeta(10, 155, isImpactFrame = true, vfxCue = HdVfxCueType.ZORD_SPECIAL_FINISHER, vfxAnchorX = 0.18f, vfxAnchorY = 0.44f, vfxIntensity = 1.0f),
                    HdAnimFrameMeta(7, 115),
                ),
                looping = false,
                nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.TELEGRAPH_CHARGE.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.TELEGRAPH_CHARGE.stateKey,
                displayName = "Giant Telegraph Charge",
                atlas = giantMondoAtlas,
                nominalFps = 7f,
                frames = listOf(
                    HdAnimFrameMeta(8, 150, vfxCue = HdVfxCueType.BOSS_DAMOCLES_LIGHTNING, vfxAnchorX = 0.38f, vfxAnchorY = 0.36f, vfxIntensity = 0.88f),
                    HdAnimFrameMeta(9, 150, vfxCue = HdVfxCueType.BOSS_DAMOCLES_LIGHTNING, vfxAnchorX = 0.36f, vfxAnchorY = 0.34f, vfxIntensity = 1.0f),
                ),
                looping = true,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.SPECIAL_ABILITY.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.SPECIAL_ABILITY.stateKey,
                displayName = "Giant Damocles Tempest",
                atlas = giantMondoAtlas,
                nominalFps = 9f,
                frames = listOf(
                    HdAnimFrameMeta(8, 120, vfxCue = HdVfxCueType.BOSS_DAMOCLES_LIGHTNING, vfxAnchorX = 0.34f, vfxAnchorY = 0.38f, vfxIntensity = 0.85f),
                    HdAnimFrameMeta(10, 145, isImpactFrame = true, vfxCue = HdVfxCueType.BOSS_DAMOCLES_LIGHTNING, vfxAnchorX = 0.22f, vfxAnchorY = 0.42f, vfxIntensity = 1.0f),
                    HdAnimFrameMeta(7, 115),
                ),
                looping = false,
                nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.ULTIMATE_FINISHER.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.ULTIMATE_FINISHER.stateKey,
                displayName = "Giant Damocles Judgment",
                atlas = giantMondoAtlas,
                nominalFps = 9f,
                frames = listOf(
                    HdAnimFrameMeta(4, 120, vfxCue = HdVfxCueType.BOSS_PHASE_SURGE, vfxAnchorX = 0.48f, vfxAnchorY = 0.40f, vfxIntensity = 0.90f),
                    HdAnimFrameMeta(9, 130, vfxCue = HdVfxCueType.BOSS_DAMOCLES_LIGHTNING, vfxAnchorX = 0.30f, vfxAnchorY = 0.38f, vfxIntensity = 1.0f),
                    HdAnimFrameMeta(10, 160, isImpactFrame = true, vfxCue = HdVfxCueType.ZORD_SPECIAL_FINISHER, vfxAnchorX = 0.18f, vfxAnchorY = 0.44f, vfxIntensity = 1.0f),
                    HdAnimFrameMeta(7, 120),
                ),
                looping = false,
                nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.ANGRY_EAR_SPARKS.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.ANGRY_EAR_SPARKS.stateKey,
                displayName = "Giant King Mondo Angry Ear-Sparks",
                atlas = giantMondoAtlas,
                nominalFps = 11f,
                frames = listOf(
                    HdAnimFrameMeta(11, 100, vfxCue = HdVfxCueType.MONDO_EAR_SPARKS, vfxAnchorX = 0.46f, vfxAnchorY = 0.30f, vfxIntensity = 0.90f),
                    HdAnimFrameMeta(12, 100, vfxCue = HdVfxCueType.MONDO_EAR_SPARKS, vfxAnchorX = 0.46f, vfxAnchorY = 0.30f, vfxIntensity = 1.0f),
                    HdAnimFrameMeta(11, 100, vfxCue = HdVfxCueType.MONDO_EAR_SPARKS, vfxAnchorX = 0.46f, vfxAnchorY = 0.30f, vfxIntensity = 1.0f),
                    HdAnimFrameMeta(12, 100, vfxCue = HdVfxCueType.MONDO_EAR_SPARKS, vfxAnchorX = 0.46f, vfxAnchorY = 0.30f, vfxIntensity = 0.92f),
                    HdAnimFrameMeta(11, 100, vfxCue = HdVfxCueType.MONDO_EAR_SPARKS, vfxAnchorX = 0.46f, vfxAnchorY = 0.30f, vfxIntensity = 0.65f),
                    HdAnimFrameMeta(0, 120),
                ),
                looping = false,
                nextStateKey = HdEnemyAnimState.IDLE.stateKey,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.GUARD_SHIELD.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.GUARD_SHIELD.stateKey,
                displayName = "Giant Guard",
                atlas = giantMondoAtlas,
                nominalFps = 6f,
                frames = listOf(HdAnimFrameMeta(8, 170), HdAnimFrameMeta(1, 170)),
                looping = true,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.MECHANIC_INTERACT.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.MECHANIC_INTERACT.stateKey,
                displayName = "Giant Conduit Sync",
                atlas = giantMondoAtlas,
                nominalFps = 7f,
                frames = listOf(
                    HdAnimFrameMeta(3, 145, vfxCue = HdVfxCueType.ENV_CAPACITOR_ARC, vfxAnchorX = 0.48f, vfxAnchorY = 0.36f, vfxIntensity = 0.85f),
                    HdAnimFrameMeta(8, 145, vfxCue = HdVfxCueType.ENV_CAPACITOR_ARC, vfxAnchorX = 0.48f, vfxAnchorY = 0.36f, vfxIntensity = 0.95f),
                ),
                looping = true,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.ENV_SYNCHRONIZE.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.ENV_SYNCHRONIZE.stateKey,
                displayName = "Giant Arena Synchronize",
                atlas = giantMondoAtlas,
                nominalFps = 8f,
                frames = listOf(
                    HdAnimFrameMeta(3, 130, vfxCue = HdVfxCueType.ENV_CAPACITOR_ARC, vfxAnchorX = 0.50f, vfxAnchorY = 0.36f, vfxIntensity = 0.90f),
                    HdAnimFrameMeta(4, 140, vfxCue = HdVfxCueType.BOSS_DAMOCLES_LIGHTNING, vfxAnchorX = 0.44f, vfxAnchorY = 0.34f, vfxIntensity = 1.0f),
                ),
                looping = false,
                nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.HIT_REACTION.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.HIT_REACTION.stateKey,
                displayName = "Giant Hit Reaction",
                atlas = giantMondoAtlas,
                nominalFps = 10f,
                frames = listOf(HdAnimFrameMeta(13, 105, isImpactFrame = true), HdAnimFrameMeta(14, 115), HdAnimFrameMeta(1, 95)),
                looping = false,
                nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.INTERRUPT_STAGGER.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.INTERRUPT_STAGGER.stateKey,
                displayName = "Giant Stagger",
                atlas = giantMondoAtlas,
                nominalFps = 8f,
                frames = listOf(
                    HdAnimFrameMeta(13, 120, vfxCue = HdVfxCueType.ENEMY_INTERRUPT_SHATTER, vfxAnchorX = 0.48f, vfxAnchorY = 0.42f, vfxIntensity = 0.95f),
                    HdAnimFrameMeta(14, 160),
                ),
                looping = false,
                nextStateKey = HdEnemyAnimState.VULNERABLE_EXPOSED.stateKey,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.VULNERABLE_EXPOSED.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.VULNERABLE_EXPOSED.stateKey,
                displayName = "Giant Vulnerable",
                atlas = giantMondoAtlas,
                nominalFps = 5f,
                frames = listOf(HdAnimFrameMeta(14, 210), HdAnimFrameMeta(1, 190)),
                looping = true,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.GIANT_COLLAPSE.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.GIANT_COLLAPSE.stateKey,
                displayName = "Giant Collapse",
                atlas = giantMondoAtlas,
                nominalFps = 6f,
                frames = listOf(
                    HdAnimFrameMeta(13, 130, vfxCue = HdVfxCueType.ZORD_MECHANICAL_IMPACT, vfxAnchorX = 0.50f, vfxAnchorY = 0.78f, vfxIntensity = 0.85f),
                    HdAnimFrameMeta(14, 170),
                    HdAnimFrameMeta(15, 280, vfxCue = HdVfxCueType.ZORD_MECHANICAL_IMPACT, vfxAnchorX = 0.50f, vfxAnchorY = 0.86f, vfxIntensity = 1.0f),
                ),
                looping = false,
                holdLastFrame = true,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.DEFEAT.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.DEFEAT.stateKey,
                displayName = "Giant Defeat",
                atlas = giantMondoAtlas,
                nominalFps = 6f,
                frames = listOf(HdAnimFrameMeta(13, 130), HdAnimFrameMeta(14, 160), HdAnimFrameMeta(15, 280)),
                looping = false,
                holdLastFrame = true,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
            HdEnemyAnimState.SPAWN_DROP.stateKey to HdAnimSequenceMeta(
                stateKey = HdEnemyAnimState.SPAWN_DROP.stateKey,
                displayName = "Giant Enlargement Drop",
                atlas = giantMondoAtlas,
                nominalFps = 8f,
                frames = listOf(
                    HdAnimFrameMeta(4, 130, vfxCue = HdVfxCueType.BOSS_PHASE_SURGE, vfxAnchorX = 0.50f, vfxAnchorY = 0.50f, vfxIntensity = 0.90f),
                    HdAnimFrameMeta(1, 130, vfxCue = HdVfxCueType.ZORD_MECHANICAL_IMPACT, vfxAnchorX = 0.50f, vfxAnchorY = 0.90f, vfxIntensity = 0.95f),
                    HdAnimFrameMeta(0, 120),
                ),
                looping = false,
                nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
                weightProfile = HdMotionWeightProfile.COLOSSAL_TITAN,
            ),
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_king_mondo_option_b.png",
    )

    val bombCogPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "bomb_cog",
        entityClass = HdEntityClass.ENEMY,
        displayName = "Bomb Cog",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 0.96f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_bomb_cog,
                resName = "hd_sheet_mmb_bomb_cog",
                md5 = "c139904a0c1abaa64c067c914fd2e3fb",
            ),
            weight = HdMotionWeightProfile.HEAVY_MECHANICAL,
            telegraphCue = HdVfxCueType.ENEMY_BOMB_FUSE_TICK,
            specialCue = HdVfxCueType.ENEMY_BOMB_FUSE_TICK,
            mechanicCue = HdVfxCueType.ENEMY_BOMB_FUSE_TICK,
            includeBossStates = false,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_bomb_cog_option_b.png",
    )

    val conduitDronePackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "conduit_drone",
        entityClass = HdEntityClass.ENEMY,
        displayName = "Conduit Support Drone",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.850f, groundAlignY = 0.850f, referenceScale = 0.92f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_conduit_drone,
                resName = "hd_sheet_mmb_conduit_drone",
                md5 = "46a3d21c61949aba4433a05135791d91",
            ),
            weight = HdMotionWeightProfile.AGILE_MARTIAL,
            telegraphCue = HdVfxCueType.ENEMY_SHIELD_TETHER,
            specialCue = HdVfxCueType.ENEMY_SHIELD_TETHER,
            mechanicCue = HdVfxCueType.ENEMY_SHIELD_TETHER,
            includeBossStates = false,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_conduit_drone_option_b.png",
    )

    // =========================================================================
    // WAVE 3 PACKAGES
    // =========================================================================

    val princeSprocketPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "prince_sprocket",
        entityClass = HdEntityClass.BOSS,
        displayName = "Prince Sprocket",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 0.92f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_prince_sprocket,
                resName = "hd_sheet_mmb_prince_sprocket",
                md5 = "c3b7511780cc485c3badaaeee48fac54",
            ),
            weight = HdMotionWeightProfile.AGILE_MARTIAL,
            telegraphCue = HdVfxCueType.ENEMY_BOMB_FUSE_TICK,
            specialCue = HdVfxCueType.ENEMY_BOMB_FUSE_TICK,
            mechanicCue = HdVfxCueType.ENEMY_SHIELD_TETHER,
            includeBossStates = true,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_sprocket_option_b.png",
    )

    val queenMachinaPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "queen_machina",
        entityClass = HdEntityClass.BOSS,
        displayName = "Queen Machina",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 1.0f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_queen_machina,
                resName = "hd_sheet_mmb_queen_machina",
                md5 = "6e08d7a563cd5917062df4bd8f442106",
            ),
            weight = HdMotionWeightProfile.HEAVY_MECHANICAL,
            telegraphCue = HdVfxCueType.BOSS_MONOCLE_ORBITAL_BEAM,
            specialCue = HdVfxCueType.BOSS_MONOCLE_ORBITAL_BEAM,
            mechanicCue = HdVfxCueType.ENEMY_SHIELD_TETHER,
            includeBossStates = true,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_machina_option_b.png",
    )

    val princessArcherinaPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "princess_archerina",
        entityClass = HdEntityClass.BOSS,
        displayName = "Princess Archerina",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 0.98f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_princess_archerina,
                resName = "hd_sheet_mmb_princess_archerina",
                md5 = "0b64e03292e1a3e55353304daab202a4",
            ),
            weight = HdMotionWeightProfile.AGILE_MARTIAL,
            telegraphCue = HdVfxCueType.ENEMY_TELEGRAPH_LOCK,
            specialCue = HdVfxCueType.ENEMY_TELEGRAPH_LOCK,
            mechanicCue = HdVfxCueType.ENEMY_SHIELD_TETHER,
            includeBossStates = true,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_archerina_option_b.png",
    )

    val princeGasketPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "prince_gasket",
        entityClass = HdEntityClass.BOSS,
        displayName = "Prince Gasket",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 1.02f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_prince_gasket,
                resName = "hd_sheet_mmb_prince_gasket",
                md5 = "684c95a673db95e47fc58ee3df33abd2",
            ),
            weight = HdMotionWeightProfile.HEAVY_MECHANICAL,
            telegraphCue = HdVfxCueType.ENEMY_TELEGRAPH_LOCK,
            specialCue = HdVfxCueType.ENV_CAPACITOR_ARC,
            mechanicCue = HdVfxCueType.ENEMY_SHIELD_TETHER,
            includeBossStates = true,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_gasket_option_b.png",
    )

    val klankOrbusPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "klank_orbus",
        entityClass = HdEntityClass.BOSS,
        displayName = "Klank & Orbus",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 1.0f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_klank_orbus,
                resName = "hd_sheet_mmb_klank_orbus",
                md5 = "cefb04101c3c001108b13e2bab67a12d",
            ),
            weight = HdMotionWeightProfile.AGILE_MARTIAL,
            telegraphCue = HdVfxCueType.ENV_STEAM_VENT,
            specialCue = HdVfxCueType.BOSS_PHASE_SURGE,
            mechanicCue = HdVfxCueType.ENV_STEAM_VENT,
            includeBossStates = true,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_klank_orbus_option_b.png",
    )

    private fun solo8Sequences(
        atlas: HdAtlasSheetMeta,
        isOrbus: Boolean,
    ): Map<String, HdAnimSequenceMeta> = linkedMapOf(
        HdEnemyAnimState.IDLE.stateKey to HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.IDLE.stateKey,
            displayName = if (isOrbus) "Orbus Hover Idle" else "Klank Idle",
            atlas = atlas,
            nominalFps = 6f,
            frames = listOf(HdAnimFrameMeta(0, 165), HdAnimFrameMeta(1, 165)),
            looping = true,
        ),
        HdEnemyAnimState.ALERT_READY.stateKey to HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.ALERT_READY.stateKey,
            displayName = if (isOrbus) "Orbus Ready" else "Klank Ready",
            atlas = atlas,
            nominalFps = 7f,
            frames = listOf(HdAnimFrameMeta(0, 140), HdAnimFrameMeta(1, 140)),
            looping = true,
        ),
        HdEnemyAnimState.BASIC_ATTACK.stateKey to HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.BASIC_ATTACK.stateKey,
            displayName = if (isOrbus) "Orbus Spin Strike" else "Klank Whirling Toss",
            atlas = atlas,
            nominalFps = 10f,
            frames = listOf(HdAnimFrameMeta(3, 100), HdAnimFrameMeta(2, 120, isImpactFrame = true), HdAnimFrameMeta(0, 95)),
            looping = false,
            nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        ),
        HdEnemyAnimState.PHASE_TRANSITION.stateKey to HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.PHASE_TRANSITION.stateKey,
            displayName = if (isOrbus) "Orbus 50% HP Enlargement" else "Klank Enlargement Launch",
            atlas = atlas,
            nominalFps = 8f,
            frames = listOf(
                HdAnimFrameMeta(4, 140, vfxCue = HdVfxCueType.BOSS_PHASE_SURGE, vfxAnchorX = 0.50f, vfxAnchorY = 0.48f, vfxIntensity = 0.85f),
                HdAnimFrameMeta(5, 160, vfxCue = HdVfxCueType.BOSS_PHASE_SURGE, vfxAnchorX = 0.50f, vfxAnchorY = 0.44f, vfxIntensity = 1.0f),
            ),
            looping = false,
            nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        ),
        HdEnemyAnimState.TELEGRAPH_CHARGE.stateKey to HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.TELEGRAPH_CHARGE.stateKey,
            displayName = if (isOrbus) "Orbus Enlarge Charge" else "Klank Telegraph",
            atlas = atlas,
            nominalFps = 7f,
            frames = listOf(
                HdAnimFrameMeta(4, 145, vfxCue = HdVfxCueType.ENV_STEAM_VENT, vfxAnchorX = 0.45f, vfxAnchorY = 0.40f, vfxIntensity = 0.82f),
                HdAnimFrameMeta(5, 145, vfxCue = HdVfxCueType.ENV_STEAM_VENT, vfxAnchorX = 0.45f, vfxAnchorY = 0.40f, vfxIntensity = 0.96f),
            ),
            looping = true,
        ),
        HdEnemyAnimState.HIT_REACTION.stateKey to HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.HIT_REACTION.stateKey,
            displayName = "Hit Reaction",
            atlas = atlas,
            nominalFps = 10f,
            frames = listOf(HdAnimFrameMeta(6, 110, isImpactFrame = true), HdAnimFrameMeta(0, 90)),
            looping = false,
            nextStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        ),
        HdEnemyAnimState.DEFEAT.stateKey to HdAnimSequenceMeta(
            stateKey = HdEnemyAnimState.DEFEAT.stateKey,
            displayName = "Defeat",
            atlas = atlas,
            nominalFps = 6f,
            frames = listOf(HdAnimFrameMeta(6, 120), HdAnimFrameMeta(7, 240)),
            looping = false,
            holdLastFrame = true,
        ),
    )

    val klankSoloPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "klank_solo",
        entityClass = HdEntityClass.BOSS,
        variantId = "paired_klank",
        displayName = "Klank",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 0.95f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = solo8Sequences(
            atlas = HdAtlasSheetMeta(
                drawableRes = R.drawable.hd_sheet_mmb_klank_solo,
                resourceName = "hd_sheet_mmb_klank_solo",
                md5Hash = "0222d0fe92d239035f0ae6d6a3930b60",
                atlasWidthPx = 1024,
                atlasHeightPx = 512,
                cellWidthPx = 256,
                cellHeightPx = 256,
                columns = 4,
                rows = 2,
                frameCount = 8,
            ),
            isOrbus = false,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_klank_orbus_option_b.png",
    )

    val orbusSoloPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "orbus_solo",
        entityClass = HdEntityClass.BOSS,
        variantId = "paired_orbus_enlargement",
        displayName = "Orbus",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.840f, groundAlignY = 0.840f, referenceScale = 0.85f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = solo8Sequences(
            atlas = HdAtlasSheetMeta(
                drawableRes = R.drawable.hd_sheet_mmb_orbus_solo,
                resourceName = "hd_sheet_mmb_orbus_solo",
                md5Hash = "223b60c10a07aee58ac6fc92337faefc",
                atlasWidthPx = 1024,
                atlasHeightPx = 512,
                cellWidthPx = 256,
                cellHeightPx = 256,
                columns = 4,
                rows = 2,
                frameCount = 8,
            ),
            isOrbus = true,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_klank_orbus_option_b.png",
    )

    val machineArtilleryPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "machine_artillery",
        entityClass = HdEntityClass.ENEMY,
        displayName = "Machine Empire Artillery Bombardier",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 1.0f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_artillery,
                resName = "hd_sheet_mmb_artillery",
                md5 = "390c940ebee1b006181ace1c6a87f9c2",
            ),
            weight = HdMotionWeightProfile.HEAVY_MECHANICAL,
            telegraphCue = HdVfxCueType.ENEMY_TELEGRAPH_LOCK,
            specialCue = HdVfxCueType.ENEMY_TELEGRAPH_LOCK,
            mechanicCue = HdVfxCueType.ENV_STEAM_VENT,
            includeBossStates = false,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_artillery_option_b.png",
    )

    // =========================================================================
    // PROMPT 4 — COMPLETE MACHINE MOON BASE COG, SPECIALIST & MINI-BOSS PACKAGES
    // =========================================================================

    val basicCogPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "basic_cog",
        entityClass = HdEntityClass.ENEMY,
        displayName = "Machine Empire Basic Cog",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 0.96f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_bomb_cog,
                resName = "hd_sheet_mmb_basic_cog",
                md5 = "528ca6b96f17db7a5353b33695523400",
            ),
            weight = HdMotionWeightProfile.AGILE_MARTIAL,
            telegraphCue = HdVfxCueType.ENEMY_TELEGRAPH_LOCK,
            specialCue = HdVfxCueType.ZORD_ATTACK_FLASH,
            mechanicCue = HdVfxCueType.ENEMY_TELEGRAPH_LOCK,
            includeBossStates = false,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_cog_option_b.png",
    )

    val cogTechnicianPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "cog_technician",
        entityClass = HdEntityClass.ENEMY,
        variantId = "role_technician",
        displayName = "Machine Empire Technician Cog",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 0.96f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_bomb_cog,
                resName = "hd_sheet_mmb_cog_technician",
                md5 = "04d511d0e79022345a44a159dcc3a83b",
            ),
            weight = HdMotionWeightProfile.AGILE_MARTIAL,
            telegraphCue = HdVfxCueType.ENV_STEAM_VENT,
            specialCue = HdVfxCueType.ENV_CAPACITOR_ARC,
            mechanicCue = HdVfxCueType.ENV_CAPACITOR_ARC,
            includeBossStates = false,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_cog_option_b.png",
    )

    val cogOperatorPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "cog_operator",
        entityClass = HdEntityClass.ENEMY,
        variantId = "role_operator",
        displayName = "Machine Empire Operator Cog",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 0.96f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_bomb_cog,
                resName = "hd_sheet_mmb_cog_operator",
                md5 = "d8d6a2597a3fe6d79b93bd2f79269f3c",
            ),
            weight = HdMotionWeightProfile.AGILE_MARTIAL,
            telegraphCue = HdVfxCueType.ENEMY_TELEGRAPH_LOCK,
            specialCue = HdVfxCueType.ENEMY_SHIELD_TETHER,
            mechanicCue = HdVfxCueType.ENEMY_SHIELD_TETHER,
            includeBossStates = false,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_cog_option_b.png",
    )

    val cogCommanderPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "cog_commander",
        entityClass = HdEntityClass.ENEMY,
        variantId = "role_commander",
        displayName = "Machine Empire Commander Cog",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 1.00f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_bomb_cog,
                resName = "hd_sheet_mmb_cog_commander",
                md5 = "caa27b057da96531b2a298a76569e3cc",
            ),
            weight = HdMotionWeightProfile.HEAVY_MECHANICAL,
            telegraphCue = HdVfxCueType.ENV_CAPACITOR_ARC,
            specialCue = HdVfxCueType.BOSS_PHASE_SURGE,
            mechanicCue = HdVfxCueType.BOSS_PHASE_SURGE,
            includeBossStates = false,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_cog_option_b.png",
    )

    val royalMachineGuardPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "royal_machine_guard",
        entityClass = HdEntityClass.ENEMY,
        variantId = "floor6_royal_guard",
        displayName = "Royal Machine Guard",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 1.06f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_bomb_cog,
                resName = "hd_sheet_mmb_royal_guard",
                md5 = "6fe13cbd58426b47c93fd8166fe001d0",
            ),
            weight = HdMotionWeightProfile.HEAVY_MECHANICAL,
            telegraphCue = HdVfxCueType.BOSS_DAMOCLES_LIGHTNING,
            specialCue = HdVfxCueType.BOSS_PHASE_SURGE,
            mechanicCue = HdVfxCueType.ENEMY_SHIELD_TETHER,
            includeBossStates = true,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_cog_option_b.png",
    )

    val giantCogSoldierPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "giant_cog_soldier",
        entityClass = HdEntityClass.BOSS,
        variantId = "miniboss_giant_cog",
        displayName = "Giant Cog Soldier",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 1.15f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_bomb_cog,
                resName = "hd_sheet_mmb_giant_cog",
                md5 = "6023237a81d1d56cb53170fc7cd35e45",
            ),
            weight = HdMotionWeightProfile.HEAVY_MECHANICAL,
            telegraphCue = HdVfxCueType.ENV_STEAM_VENT,
            specialCue = HdVfxCueType.ZORD_MECHANICAL_IMPACT,
            mechanicCue = HdVfxCueType.BOSS_PHASE_SURGE,
            includeBossStates = true,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_cog_option_b.png",
    )

    val goldenCogSoldierPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "golden_cog_soldier",
        entityClass = HdEntityClass.BOSS,
        variantId = "miniboss_golden_cog",
        displayName = "Golden Cog Soldier",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 1.06f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_bomb_cog,
                resName = "hd_sheet_mmb_golden_cog",
                md5 = "3c81c24b6351909a5fbfa9b0d18121f7",
            ),
            weight = HdMotionWeightProfile.HEAVY_MECHANICAL,
            telegraphCue = HdVfxCueType.BOSS_DAMOCLES_LIGHTNING,
            specialCue = HdVfxCueType.BOSS_PHASE_SURGE,
            mechanicCue = HdVfxCueType.ENV_CAPACITOR_ARC,
            includeBossStates = true,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_cog_option_b.png",
    )

    val necromancerCogSoldierPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = "necromancer_cog_soldier",
        entityClass = HdEntityClass.BOSS,
        variantId = "miniboss_necromancer_cog",
        displayName = "Necromancer Cog Soldier",
        pivot = HdPivotPoint(normalizedX = 0.50f, normalizedY = 0.922f, groundAlignY = 0.922f, referenceScale = 1.06f),
        defaultIdleStateKey = HdEnemyAnimState.IDLE.stateKey,
        defaultCombatIdleStateKey = HdEnemyAnimState.ALERT_READY.stateKey,
        sequences = standardEnemyAndBossSequences(
            atlas = atlas24(
                resId = R.drawable.hd_sheet_mmb_bomb_cog,
                resName = "hd_sheet_mmb_necromancer_cog",
                md5 = "69a20f943c4b0f8f2b7a55232df117ff",
            ),
            weight = HdMotionWeightProfile.AGILE_MARTIAL,
            telegraphCue = HdVfxCueType.ENEMY_SHIELD_TETHER,
            specialCue = HdVfxCueType.BOSS_PHASE_SURGE,
            mechanicCue = HdVfxCueType.ENV_CAPACITOR_ARC,
            includeBossStates = true,
        ),
        sourceMastersDirectory = "drawable-nodpi/img_enemy_mmb_cog_option_b.png",
    )

    val wave2Packages: Map<String, HdCharacterAnimPackage> = linkedMapOf(
        "king_mondo" to kingMondoPackage,
        "giant_king_mondo" to giantKingMondoPackage,
        "bomb_cog" to bombCogPackage,
        "conduit_drone" to conduitDronePackage,
    )

    val wave3Packages: Map<String, HdCharacterAnimPackage> = linkedMapOf(
        "prince_sprocket" to princeSprocketPackage,
        "queen_machina" to queenMachinaPackage,
        "princess_archerina" to princessArcherinaPackage,
        "prince_gasket" to princeGasketPackage,
        "klank_orbus" to klankOrbusPackage,
        "klank_solo" to klankSoloPackage,
        "orbus_solo" to orbusSoloPackage,
        "machine_artillery" to machineArtilleryPackage,
    )

    val wave4CogAndMiniBossPackages: Map<String, HdCharacterAnimPackage> = linkedMapOf(
        "basic_cog" to basicCogPackage,
        "cog_technician" to cogTechnicianPackage,
        "cog_operator" to cogOperatorPackage,
        "cog_commander" to cogCommanderPackage,
        "royal_machine_guard" to royalMachineGuardPackage,
        "giant_cog_soldier" to giantCogSoldierPackage,
        "golden_cog_soldier" to goldenCogSoldierPackage,
        "necromancer_cog_soldier" to necromancerCogSoldierPackage,
    )

    val allWave2And3Packages: Map<String, HdCharacterAnimPackage> = linkedMapOf<String, HdCharacterAnimPackage>().apply {
        putAll(wave2Packages)
        putAll(wave3Packages)
        putAll(wave4CogAndMiniBossPackages)
    }
}
