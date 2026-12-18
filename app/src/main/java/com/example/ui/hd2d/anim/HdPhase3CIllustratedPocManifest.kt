package com.example.ui.hd2d.anim

import com.example.R

/**
 * Explicit artistic sign-off gate status for Phase 3C individually illustrated animation assets.
 *
 * Technical validation (Gate 1) never grants artistic approval (Gate 2); artistic approval
 * remains [PENDING_USER_IN_GAME_INSPECTION] until the user inspects actual in-game playback
 * at 1x, 2x, and 3x speeds.
 */
enum class HdPocArtisticApprovalStatus {
    PENDING_USER_IN_GAME_INSPECTION,
    APPROVED,
    REVISIONS_REQUESTED,
}

/**
 * Self-contained metadata record for one Phase 3C Batch 1 individually illustrated PoC sequence.
 */
data class HdIllustratedPocEntry(
    val pocId: String,
    val entityId: String,
    val canonicalStateKey: String,
    val sequence: HdAnimSequenceMeta,
    val sourceMasterResource: String,
    val technicalValidationPassed: Boolean = true,
    val artisticApprovalStatus: HdPocArtisticApprovalStatus = HdPocArtisticApprovalStatus.PENDING_USER_IN_GAME_INSPECTION,
)

/**
 * Phase 3C Batch 1 — Individually Illustrated Animation Proof of Concept Manifest
 * (Classic MMPR Green + Dragonzord).
 *
 * Architectural guarantees:
 * - Strictly additive & independently addressable: does NOT mutate, delete, or overwrite
 *   protected character masters or legacy Phase 3B / Batch 1 sprite sheets.
 * - Uses the existing uniform 256x256-cell row-major transparent RGBA PNG contract
 *   ([HdAtlasSheetMeta] / [HdAnimSequenceMeta] / [HdCharacterAnimPackage] / [HdSpriteAnimController])
 *   with zero Batch 2 runtime or loader changes.
 * - Frame counts are choreographically determined (5-8 unique individually illustrated frames
 *   per sequence; zero arbitrary 32-frame quotas and zero duplicate frames).
 * - Artistic approval is explicitly marked [HdPocArtisticApprovalStatus.PENDING_USER_IN_GAME_INSPECTION].
 */
object HdPhase3CIllustratedPocManifest {

    const val POC_VARIANT_ID = "phase3c_batch1_illustrated_poc"
    const val STATE_KEY_ATTACK_RECOVERY = "ranger_attack_recovery"

    const val POC_ID_MMPR_GREEN_BATTLE_IDLE = "poc_mmpr_green_battle_idle"
    const val POC_ID_MMPR_GREEN_DRAGON_DAGGER_ATTACK = "poc_mmpr_green_dragon_dagger_attack"
    const val POC_ID_MMPR_GREEN_UNARMED_KICK_ATTACK = "poc_mmpr_green_unarmed_kick_attack"
    const val POC_ID_MMPR_GREEN_ATTACK_RECOVERY = "poc_mmpr_green_attack_recovery"

    const val POC_ID_DRAGONZORD_BATTLE_STANCE = "poc_dragonzord_battle_stance"
    const val POC_ID_DRAGONZORD_SIGNATURE_ATTACK = "poc_dragonzord_signature_attack"
    const val POC_ID_DRAGONZORD_HIT_REACTION = "poc_dragonzord_hit_reaction"

    val classicMmprGreenPivot: HdPivotPoint = HdPivotPoint(
        normalizedX = 0.50f,
        normalizedY = 0.922f,
        groundAlignY = 0.922f,
        referenceScale = 1.0f,
    )

    val dragonzordPivot: HdPivotPoint = HdPivotPoint(
        normalizedX = 0.50f,
        normalizedY = 0.930f,
        groundAlignY = 0.930f,
        referenceScale = 1.0f,
    )

    // -------------------------------------------------------------------------
    // Group 1 — Classic MMPR Green (4 Individually Illustrated PoC Sequences)
    // -------------------------------------------------------------------------

    val mmprGreenBattleIdleSequence: HdAnimSequenceMeta = HdAnimSequenceMeta(
        stateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        displayName = "PoC Battle Idle (Illustrated)",
        atlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_poc_mmpr_green_battle_idle,
            resourceName = "hd_anim_poc_mmpr_green_battle_idle",
            md5Hash = "d1826845e75344798124381facfd2551",
            atlasWidthPx = 1792,
            atlasHeightPx = 256,
            cellWidthPx = 256,
            cellHeightPx = 256,
            columns = 7,
            rows = 1,
            frameCount = 7,
        ),
        nominalFps = 9.0f,
        frames = listOf(
            HdAnimFrameMeta(frameIndex = 0, durationMs = 110),
            HdAnimFrameMeta(frameIndex = 1, durationMs = 105),
            HdAnimFrameMeta(frameIndex = 2, durationMs = 110),
            HdAnimFrameMeta(frameIndex = 3, durationMs = 140),
            HdAnimFrameMeta(frameIndex = 4, durationMs = 105),
            HdAnimFrameMeta(frameIndex = 5, durationMs = 115),
            HdAnimFrameMeta(frameIndex = 6, durationMs = 110),
        ),
        looping = true,
        weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
    )

    val mmprGreenDragonDaggerAttackSequence: HdAnimSequenceMeta = HdAnimSequenceMeta(
        stateKey = HdRangerAnimState.WEAPON_ATTACK.stateKey,
        displayName = "PoC Dragon Dagger Attack (Illustrated)",
        atlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_poc_mmpr_green_dragon_dagger_attack,
            resourceName = "hd_anim_poc_mmpr_green_dragon_dagger_attack",
            md5Hash = "585784c888c46582b8dfc85f9e04f808",
            atlasWidthPx = 1792,
            atlasHeightPx = 256,
            cellWidthPx = 256,
            cellHeightPx = 256,
            columns = 7,
            rows = 1,
            frameCount = 7,
        ),
        nominalFps = 12.0f,
        frames = listOf(
            HdAnimFrameMeta(frameIndex = 0, durationMs = 65),
            HdAnimFrameMeta(frameIndex = 1, durationMs = 75),
            HdAnimFrameMeta(frameIndex = 2, durationMs = 115),
            HdAnimFrameMeta(
                frameIndex = 3,
                durationMs = 95,
                vfxCue = HdVfxCueType.RANGER_WEAPON_SLASH,
                vfxAnchorX = 0.84f,
                vfxAnchorY = 0.56f,
                vfxIntensity = 1.0f,
                isImpactFrame = true,
            ),
            HdAnimFrameMeta(
                frameIndex = 4,
                durationMs = 85,
                vfxCue = HdVfxCueType.RANGER_IMPACT_FLASH,
                vfxAnchorX = 0.72f,
                vfxAnchorY = 0.72f,
                vfxIntensity = 0.65f,
            ),
            HdAnimFrameMeta(frameIndex = 5, durationMs = 80),
            HdAnimFrameMeta(frameIndex = 6, durationMs = 75),
        ),
        looping = false,
        nextStateKey = STATE_KEY_ATTACK_RECOVERY,
        weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
        transitions = listOf(
            HdAnimTransitionRule(
                toStateKey = STATE_KEY_ATTACK_RECOVERY,
                interruptible = true,
                minProgressBeforeInterrupt = 0.85f,
            ),
        ),
    )

    val mmprGreenUnarmedKickAttackSequence: HdAnimSequenceMeta = HdAnimSequenceMeta(
        stateKey = HdRangerAnimState.BASIC_GRID_ATTACK.stateKey,
        displayName = "PoC Unarmed Kick Attack (Illustrated)",
        atlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_poc_mmpr_green_unarmed_kick_attack,
            resourceName = "hd_anim_poc_mmpr_green_unarmed_kick_attack",
            md5Hash = "6f0a0dc3a5a918c21784c607783c238d",
            atlasWidthPx = 1792,
            atlasHeightPx = 256,
            cellWidthPx = 256,
            cellHeightPx = 256,
            columns = 7,
            rows = 1,
            frameCount = 7,
        ),
        nominalFps = 12.5f,
        frames = listOf(
            HdAnimFrameMeta(frameIndex = 0, durationMs = 60),
            HdAnimFrameMeta(frameIndex = 1, durationMs = 65),
            HdAnimFrameMeta(frameIndex = 2, durationMs = 95),
            HdAnimFrameMeta(
                frameIndex = 3,
                durationMs = 85,
                vfxCue = HdVfxCueType.RANGER_IMPACT_FLASH,
                vfxAnchorX = 0.82f,
                vfxAnchorY = 0.55f,
                vfxIntensity = 1.0f,
                isImpactFrame = true,
            ),
            HdAnimFrameMeta(
                frameIndex = 4,
                durationMs = 95,
                vfxCue = HdVfxCueType.RANGER_GRID_SPARK,
                vfxAnchorX = 0.82f,
                vfxAnchorY = 0.55f,
                vfxIntensity = 0.55f,
            ),
            HdAnimFrameMeta(frameIndex = 5, durationMs = 75),
            HdAnimFrameMeta(frameIndex = 6, durationMs = 85),
        ),
        looping = false,
        nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
    )

    val mmprGreenAttackRecoverySequence: HdAnimSequenceMeta = HdAnimSequenceMeta(
        stateKey = STATE_KEY_ATTACK_RECOVERY,
        displayName = "PoC Attack Recovery (Illustrated)",
        atlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_poc_mmpr_green_attack_recovery,
            resourceName = "hd_anim_poc_mmpr_green_attack_recovery",
            md5Hash = "8b453fce977e4d9a6123841130f64152",
            atlasWidthPx = 1280,
            atlasHeightPx = 256,
            cellWidthPx = 256,
            cellHeightPx = 256,
            columns = 5,
            rows = 1,
            frameCount = 5,
        ),
        nominalFps = 11.0f,
        frames = listOf(
            HdAnimFrameMeta(frameIndex = 0, durationMs = 85),
            HdAnimFrameMeta(frameIndex = 1, durationMs = 85),
            HdAnimFrameMeta(frameIndex = 2, durationMs = 90),
            HdAnimFrameMeta(frameIndex = 3, durationMs = 90),
            HdAnimFrameMeta(frameIndex = 4, durationMs = 100),
        ),
        looping = false,
        nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
    )

    // -------------------------------------------------------------------------
    // Group 2 — Dragonzord (3 Individually Illustrated PoC Sequences)
    // -------------------------------------------------------------------------

    val dragonzordBattleStanceSequence: HdAnimSequenceMeta = HdAnimSequenceMeta(
        stateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
        displayName = "PoC Dragonzord Battle Stance (Illustrated)",
        atlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_poc_dragonzord_battle_stance,
            resourceName = "hd_anim_poc_dragonzord_battle_stance",
            md5Hash = "ca22a755adbb321d249a21adc4408b9f",
            atlasWidthPx = 1024,
            atlasHeightPx = 512,
            cellWidthPx = 256,
            cellHeightPx = 256,
            columns = 4,
            rows = 2,
            frameCount = 8,
        ),
        nominalFps = 8.0f,
        frames = listOf(
            HdAnimFrameMeta(frameIndex = 0, durationMs = 125),
            HdAnimFrameMeta(frameIndex = 1, durationMs = 120),
            HdAnimFrameMeta(frameIndex = 2, durationMs = 125),
            HdAnimFrameMeta(frameIndex = 3, durationMs = 155),
            HdAnimFrameMeta(frameIndex = 4, durationMs = 125),
            HdAnimFrameMeta(frameIndex = 5, durationMs = 125),
            HdAnimFrameMeta(frameIndex = 6, durationMs = 130),
            HdAnimFrameMeta(frameIndex = 7, durationMs = 120),
        ),
        looping = true,
        weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
    )

    val dragonzordSignatureAttackSequence: HdAnimSequenceMeta = HdAnimSequenceMeta(
        stateKey = HdZordAnimState.DRILL_ATTACK.stateKey,
        displayName = "PoC Dragonzord Drill Tail Signature Attack (Illustrated)",
        atlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_poc_dragonzord_signature_attack,
            resourceName = "hd_anim_poc_dragonzord_signature_attack",
            md5Hash = "748dd9be7c34177e43f63965debd701b",
            atlasWidthPx = 1024,
            atlasHeightPx = 512,
            cellWidthPx = 256,
            cellHeightPx = 256,
            columns = 4,
            rows = 2,
            frameCount = 8,
        ),
        nominalFps = 10.5f,
        frames = listOf(
            HdAnimFrameMeta(frameIndex = 0, durationMs = 80),
            HdAnimFrameMeta(frameIndex = 1, durationMs = 95),
            HdAnimFrameMeta(frameIndex = 2, durationMs = 135),
            HdAnimFrameMeta(
                frameIndex = 3,
                durationMs = 85,
                vfxCue = HdVfxCueType.ZORD_TAIL_SWEEP,
                vfxAnchorX = 0.35f,
                vfxAnchorY = 0.56f,
                vfxIntensity = 0.55f,
            ),
            HdAnimFrameMeta(
                frameIndex = 4,
                durationMs = 75,
                vfxCue = HdVfxCueType.ZORD_TAIL_SWEEP,
                vfxAnchorX = 0.72f,
                vfxAnchorY = 0.56f,
                vfxIntensity = 0.85f,
            ),
            HdAnimFrameMeta(
                frameIndex = 5,
                durationMs = 125,
                vfxCue = HdVfxCueType.ZORD_DRILL_IMPACT,
                vfxAnchorX = 0.90f,
                vfxAnchorY = 0.56f,
                vfxIntensity = 1.0f,
                isImpactFrame = true,
            ),
            HdAnimFrameMeta(
                frameIndex = 6,
                durationMs = 105,
                vfxCue = HdVfxCueType.ZORD_MECHANICAL_IMPACT,
                vfxAnchorX = 0.65f,
                vfxAnchorY = 0.62f,
                vfxIntensity = 0.50f,
            ),
            HdAnimFrameMeta(frameIndex = 7, durationMs = 110),
        ),
        looping = false,
        nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
        weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
    )

    val dragonzordHitReactionSequence: HdAnimSequenceMeta = HdAnimSequenceMeta(
        stateKey = HdZordAnimState.HIT_REACTION.stateKey,
        displayName = "PoC Dragonzord Hit Reaction (Illustrated)",
        atlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_poc_dragonzord_hit_reaction,
            resourceName = "hd_anim_poc_dragonzord_hit_reaction",
            md5Hash = "064375e3141f03dd572c2f17457a6d99",
            atlasWidthPx = 768,
            atlasHeightPx = 512,
            cellWidthPx = 256,
            cellHeightPx = 256,
            columns = 3,
            rows = 2,
            frameCount = 6,
        ),
        nominalFps = 9.5f,
        frames = listOf(
            HdAnimFrameMeta(
                frameIndex = 0,
                durationMs = 80,
                vfxCue = HdVfxCueType.ZORD_MECHANICAL_IMPACT,
                vfxAnchorX = 0.58f,
                vfxAnchorY = 0.44f,
                vfxIntensity = 0.85f,
                isImpactFrame = true,
            ),
            HdAnimFrameMeta(frameIndex = 1, durationMs = 135),
            HdAnimFrameMeta(frameIndex = 2, durationMs = 120),
            HdAnimFrameMeta(frameIndex = 3, durationMs = 100),
            HdAnimFrameMeta(frameIndex = 4, durationMs = 95),
            HdAnimFrameMeta(frameIndex = 5, durationMs = 95),
        ),
        looping = false,
        nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
        weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
    )

    // -------------------------------------------------------------------------
    // Independently Addressable Catalog & Compatible Packages
    // -------------------------------------------------------------------------

    val allPocEntries: List<HdIllustratedPocEntry> = listOf(
        HdIllustratedPocEntry(
            pocId = POC_ID_MMPR_GREEN_BATTLE_IDLE,
            entityId = HdSpriteAnimationRegistry.PROTOTYPE_RANGER_ID,
            canonicalStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sequence = mmprGreenBattleIdleSequence,
            sourceMasterResource = "img_ranger_mmpr_green_option_b",
        ),
        HdIllustratedPocEntry(
            pocId = POC_ID_MMPR_GREEN_DRAGON_DAGGER_ATTACK,
            entityId = HdSpriteAnimationRegistry.PROTOTYPE_RANGER_ID,
            canonicalStateKey = HdRangerAnimState.WEAPON_ATTACK.stateKey,
            sequence = mmprGreenDragonDaggerAttackSequence,
            sourceMasterResource = "img_ranger_mmpr_green_option_b",
        ),
        HdIllustratedPocEntry(
            pocId = POC_ID_MMPR_GREEN_UNARMED_KICK_ATTACK,
            entityId = HdSpriteAnimationRegistry.PROTOTYPE_RANGER_ID,
            canonicalStateKey = HdRangerAnimState.BASIC_GRID_ATTACK.stateKey,
            sequence = mmprGreenUnarmedKickAttackSequence,
            sourceMasterResource = "img_ranger_mmpr_green_option_b",
        ),
        HdIllustratedPocEntry(
            pocId = POC_ID_MMPR_GREEN_ATTACK_RECOVERY,
            entityId = HdSpriteAnimationRegistry.PROTOTYPE_RANGER_ID,
            canonicalStateKey = STATE_KEY_ATTACK_RECOVERY,
            sequence = mmprGreenAttackRecoverySequence,
            sourceMasterResource = "img_ranger_mmpr_green_option_b",
        ),
        HdIllustratedPocEntry(
            pocId = POC_ID_DRAGONZORD_BATTLE_STANCE,
            entityId = HdSpriteAnimationRegistry.PROTOTYPE_ZORD_ID,
            canonicalStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sequence = dragonzordBattleStanceSequence,
            sourceMasterResource = "img_zord_zord_dragonzord_option_b",
        ),
        HdIllustratedPocEntry(
            pocId = POC_ID_DRAGONZORD_SIGNATURE_ATTACK,
            entityId = HdSpriteAnimationRegistry.PROTOTYPE_ZORD_ID,
            canonicalStateKey = HdZordAnimState.DRILL_ATTACK.stateKey,
            sequence = dragonzordSignatureAttackSequence,
            sourceMasterResource = "img_zord_zord_dragonzord_option_b",
        ),
        HdIllustratedPocEntry(
            pocId = POC_ID_DRAGONZORD_HIT_REACTION,
            entityId = HdSpriteAnimationRegistry.PROTOTYPE_ZORD_ID,
            canonicalStateKey = HdZordAnimState.HIT_REACTION.stateKey,
            sequence = dragonzordHitReactionSequence,
            sourceMasterResource = "img_zord_zord_dragonzord_option_b",
        ),
    )

    val entriesByPocId: Map<String, HdIllustratedPocEntry> = allPocEntries.associateBy { it.pocId }

    fun entryFor(pocId: String): HdIllustratedPocEntry? = entriesByPocId[pocId]

    /**
     * Standalone PoC package for Classic MMPR Green exposing all 4 individually illustrated sequences.
     */
    val classicMmprGreenPocPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = HdSpriteAnimationRegistry.PROTOTYPE_RANGER_ID,
        entityClass = HdEntityClass.RANGER,
        variantId = POC_VARIANT_ID,
        displayName = "MMPR Green Ranger (Phase 3C Illustrated PoC)",
        pivot = classicMmprGreenPivot,
        defaultIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        sequences = linkedMapOf(
            HdRangerAnimState.BATTLE_IDLE.stateKey to mmprGreenBattleIdleSequence,
            HdRangerAnimState.WEAPON_ATTACK.stateKey to mmprGreenDragonDaggerAttackSequence,
            HdRangerAnimState.BASIC_GRID_ATTACK.stateKey to mmprGreenUnarmedKickAttackSequence,
            STATE_KEY_ATTACK_RECOVERY to mmprGreenAttackRecoverySequence,
        ),
        sourceMastersDirectory = "app/src/main/res/drawable-nodpi/img_ranger_mmpr_green_option_b.png",
    )

    /**
     * Standalone PoC package for Dragonzord exposing all 3 individually illustrated sequences.
     */
    val dragonzordPocPackage: HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = HdSpriteAnimationRegistry.PROTOTYPE_ZORD_ID,
        entityClass = HdEntityClass.ZORD,
        variantId = POC_VARIANT_ID,
        displayName = "Dragonzord (Phase 3C Illustrated PoC)",
        pivot = dragonzordPivot,
        defaultIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
        defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
        sequences = linkedMapOf(
            HdZordAnimState.BATTLE_STANCE.stateKey to dragonzordBattleStanceSequence,
            HdZordAnimState.DRILL_ATTACK.stateKey to dragonzordSignatureAttackSequence,
            HdZordAnimState.HIT_REACTION.stateKey to dragonzordHitReactionSequence,
        ),
        sourceMastersDirectory = "app/src/main/res/drawable-nodpi/img_zord_zord_dragonzord_option_b.png",
    )

    /**
     * Non-destructive overlay helper for opt-in in-game inspection via
     * [HdSpriteAnimationRegistry.registerRuntimeOverride] while keeping all remaining legacy
     * states functional and leaving default production packages unchanged until Gate 2 approval.
     */
    fun createClassicMmprGreenPreviewOverlay(
        basePackage: HdCharacterAnimPackage = HdSpriteAnimationRegistry.mmprGreenPackage,
    ): HdCharacterAnimPackage = basePackage.copy(
        variantId = POC_VARIANT_ID,
        sequences = LinkedHashMap(basePackage.sequences).apply {
            putAll(classicMmprGreenPocPackage.sequences)
        },
    )

    /**
     * Non-destructive overlay helper for opt-in in-game inspection of Dragonzord PoC sequences.
     */
    fun createDragonzordPreviewOverlay(
        basePackage: HdCharacterAnimPackage = HdSpriteAnimationRegistry.dragonzordPackage,
    ): HdCharacterAnimPackage = basePackage.copy(
        variantId = POC_VARIANT_ID,
        sequences = LinkedHashMap(basePackage.sequences).apply {
            putAll(dragonzordPocPackage.sequences)
        },
    )
}
