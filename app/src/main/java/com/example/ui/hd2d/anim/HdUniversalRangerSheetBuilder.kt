package com.example.ui.hd2d.anim

import androidx.annotation.DrawableRes
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal object HdUniversalRangerSheetBuilder {

    data class SheetRef(
        @DrawableRes val drawableRes: Int,
        val resourceName: String,
        val md5Hash: String,
        val displayName: String,
    )

    private data class StateLayout(
        val frameCount: Int,
        val cols: Int,
        val rows: Int,
        val fps: Float,
        val looping: Boolean,
        val holdLast: Boolean,
    )

    fun buildSequence(
        state: HdRangerAnimState,
        ref: SheetRef,
        primaryCue: HdVfxCueType,
        weaponCue: HdVfxCueType,
    ): HdAnimSequenceMeta {
        val (fCount, fCols, fRows, fFps, isLoop, isHold) = when (state) {
            HdRangerAnimState.STANDARD_IDLE -> StateLayout(12, 4, 3, 12f, true, false)
            HdRangerAnimState.BATTLE_IDLE -> StateLayout(12, 4, 3, 14f, true, false)
            HdRangerAnimState.BASIC_GRID_ATTACK -> StateLayout(14, 4, 4, 18f, false, false)
            HdRangerAnimState.WEAPON_ATTACK -> StateLayout(16, 4, 4, 20f, false, false)
            HdRangerAnimState.UNIQUE_ABILITY -> StateLayout(16, 4, 4, 18f, false, false)
            HdRangerAnimState.ULTIMATE_ABILITY -> StateLayout(20, 5, 4, 20f, false, false)
            HdRangerAnimState.HIT_REACTION -> StateLayout(10, 4, 3, 16f, false, false)
            HdRangerAnimState.BLOCK_REACTION -> StateLayout(12, 4, 3, 16f, false, false)
            HdRangerAnimState.COMBO_SEQUENCE -> StateLayout(16, 4, 4, 20f, false, false)
            HdRangerAnimState.VICTORY -> StateLayout(16, 4, 4, 14f, false, true)
            HdRangerAnimState.DEFEAT -> StateLayout(10, 4, 3, 12f, false, true)
            HdRangerAnimState.MODE_TRANSFORM -> StateLayout(16, 4, 4, 18f, false, false)
            HdRangerAnimState.ENTRANCE -> StateLayout(16, 4, 4, 18f, false, false)
            HdRangerAnimState.ROLL_CALL -> StateLayout(16, 4, 4, 14f, false, true)
        }

        val frames = List(fCount) { idx ->
            val p = if (fCount <= 1) 0.5f else idx.toFloat() / (fCount - 1).toFloat()
            val durMs = when (state) {
                HdRangerAnimState.STANDARD_IDLE -> 76
                HdRangerAnimState.BATTLE_IDLE -> 64
                HdRangerAnimState.HIT_REACTION -> if (idx <= 2) 48 else 64
                HdRangerAnimState.BLOCK_REACTION -> if (p in 0.25f..0.70f) 50 else 66
                HdRangerAnimState.VICTORY -> if (p in 0.35f..0.65f) 56 else 74
                HdRangerAnimState.DEFEAT -> 84
                HdRangerAnimState.ENTRANCE -> if (p < 0.55f) 50 else 66
                HdRangerAnimState.ROLL_CALL -> if (p in 0.25f..0.60f) 52 else 78
                else -> when {
                    p < 0.22f -> 58
                    p < 0.64f -> 44
                    else -> 60
                }
            }
            val (ax, ay) = when (state) {
                HdRangerAnimState.STANDARD_IDLE, HdRangerAnimState.BATTLE_IDLE ->
                    (0.50f + 0.05f * sin(p * 2.0 * PI).toFloat()) to (0.48f - 0.04f * cos(p * 2.0 * PI).toFloat())
                HdRangerAnimState.BLOCK_REACTION ->
                    (0.60f + 0.08f * sin(p * PI).toFloat()) to (0.48f - 0.05f * sin(p * PI).toFloat())
                HdRangerAnimState.VICTORY, HdRangerAnimState.ROLL_CALL ->
                    (0.52f + 0.10f * sin(p * PI).toFloat()) to (0.34f - 0.08f * sin(p * PI).toFloat())
                HdRangerAnimState.ENTRANCE ->
                    (0.42f + p * 0.14f) to (0.68f - 0.16f * sin(p * PI).toFloat())
                HdRangerAnimState.MODE_TRANSFORM ->
                    (0.50f + 0.08f * sin(p * 2.0 * PI).toFloat()) to (0.52f - 0.14f * sin(p * PI).toFloat())
                else ->
                    (0.38f + p * 0.48f).coerceIn(0.32f, 0.88f) to (0.46f - 0.12f * sin(p * PI).toFloat())
            }
            val cue = when (state) {
                HdRangerAnimState.STANDARD_IDLE -> HdVfxCueType.NONE
                HdRangerAnimState.BATTLE_IDLE -> if (p in 0.30f..0.55f) primaryCue else HdVfxCueType.NONE
                HdRangerAnimState.BASIC_GRID_ATTACK -> if (p in 0.32f..0.70f) primaryCue else HdVfxCueType.NONE
                HdRangerAnimState.WEAPON_ATTACK -> if (p in 0.28f..0.74f) weaponCue else HdVfxCueType.NONE
                HdRangerAnimState.UNIQUE_ABILITY -> if (p in 0.24f..0.82f) primaryCue else HdVfxCueType.NONE
                HdRangerAnimState.ULTIMATE_ABILITY -> when {
                    p in 0.18f..0.36f -> HdVfxCueType.RANGER_RESONANCE_SURGE
                    p in 0.36f..0.80f -> primaryCue
                    else -> HdVfxCueType.NONE
                }
                HdRangerAnimState.COMBO_SEQUENCE -> when {
                    p in 0.16f..0.38f -> primaryCue
                    p in 0.40f..0.64f -> weaponCue
                    p in 0.66f..0.90f -> HdVfxCueType.RANGER_RESONANCE_SURGE
                    else -> HdVfxCueType.NONE
                }
                HdRangerAnimState.BLOCK_REACTION -> if (p in 0.10f..0.90f) HdVfxCueType.RANGER_AEGIS_BARRIER else HdVfxCueType.NONE
                HdRangerAnimState.HIT_REACTION -> if (idx <= 2) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE
                HdRangerAnimState.VICTORY -> if (p in 0.30f..0.85f) HdVfxCueType.RANGER_VICTORY_SHINE else HdVfxCueType.NONE
                HdRangerAnimState.DEFEAT -> if (idx <= 1) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE
                HdRangerAnimState.MODE_TRANSFORM -> if (p in 0.16f..0.84f) HdVfxCueType.RANGER_MODE_TRANSFORM_FLASH else HdVfxCueType.NONE
                HdRangerAnimState.ENTRANCE -> if (p in 0.20f..0.76f) primaryCue else HdVfxCueType.NONE
                HdRangerAnimState.ROLL_CALL -> if (p in 0.34f..0.88f) HdVfxCueType.RANGER_VICTORY_SHINE else HdVfxCueType.NONE
            }
            val isImpact = when (state) {
                HdRangerAnimState.BASIC_GRID_ATTACK,
                HdRangerAnimState.WEAPON_ATTACK,
                HdRangerAnimState.UNIQUE_ABILITY,
                HdRangerAnimState.ULTIMATE_ABILITY,
                HdRangerAnimState.COMBO_SEQUENCE,
                HdRangerAnimState.MODE_TRANSFORM,
                -> p in 0.40f..0.62f
                HdRangerAnimState.HIT_REACTION -> idx == 0 || idx == 1
                HdRangerAnimState.BLOCK_REACTION -> p in 0.35f..0.65f
                else -> false
            }
            HdAnimFrameMeta(
                frameIndex = idx,
                durationMs = durMs,
                vfxCue = cue,
                vfxAnchorX = ax,
                vfxAnchorY = ay,
                vfxIntensity = if (cue == HdVfxCueType.NONE) 0f else if (isImpact) 1.0f else 0.72f,
                isImpactFrame = isImpact,
            )
        }

        return HdAnimSequenceMeta(
            stateKey = state.stateKey,
            displayName = ref.displayName,
            atlas = HdAtlasSheetMeta(
                drawableRes = ref.drawableRes,
                resourceName = ref.resourceName,
                md5Hash = ref.md5Hash,
                atlasWidthPx = fCols * 256,
                atlasHeightPx = fRows * 256,
                cellWidthPx = 256,
                cellHeightPx = 256,
                columns = fCols,
                rows = fRows,
                frameCount = fCount,
            ),
            nominalFps = fFps,
            frames = frames,
            looping = isLoop,
            holdLastFrame = isHold,
            nextStateKey = if (isLoop || isHold) null else HdRangerAnimState.BATTLE_IDLE.stateKey,
            weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
        )
    }

    fun buildFullPackage(
        entityId: String,
        variantId: String,
        displayName: String,
        primaryCue: HdVfxCueType,
        weaponCue: HdVfxCueType,
        sheets: Map<HdRangerAnimState, SheetRef>,
        sharedModeTransform: HdAnimSequenceMeta? = null,
    ): HdCharacterAnimPackage {
        val seqMap = LinkedHashMap<String, HdAnimSequenceMeta>(sheets.size + 1)
        sheets.forEach { (state, ref) ->
            seqMap[state.stateKey] = buildSequence(state, ref, primaryCue, weaponCue)
        }
        if (sharedModeTransform != null && !seqMap.containsKey(HdRangerAnimState.MODE_TRANSFORM.stateKey)) {
            seqMap[HdRangerAnimState.MODE_TRANSFORM.stateKey] = sharedModeTransform
        }
        return HdCharacterAnimPackage(
            entityId = entityId,
            entityClass = HdEntityClass.RANGER,
            variantId = variantId,
            displayName = displayName,
            pivot = HdPivotPoint(0.50f, 0.922f, 0.922f, 1.0f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sequences = seqMap,
            sourceMastersDirectory = "hd_anim_sources/$entityId",
        )
    }
}
