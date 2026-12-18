package com.example.ui.hd2d.anim

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Pixel-verified guard-to-tip weapon anchor for one frame inside a 256x256 Classic MMPR Green cell.
 * Normalized `[0..1]` coordinates lock the alternate Machine Dragon Dagger crossguard/power-core
 * directly into Tommy's gloved fist and align its serrated tip along the drawn dagger vector.
 */
data class MmprGreenWeaponFrameAnchor(
    val guardX: Float,
    val guardY: Float,
    val tipX: Float,
    val tipY: Float,
    val scaleMultiplier: Float = 1.15f,
)

/**
 * Authoritative per-frame weapon-overlay registry for Classic MMPR Green (`mmpr_green`) when
 * `weapon_machine_mmpr_green` (Machine Dragon Dagger) is equipped.
 *
 * Covers all 14 dagger-holding animation states (85 frames total) and strictly excludes
 * [HdRangerAnimState.BASIC_GRID_ATTACK] (`Dragon Kick Flurry`), which is an unarmed martial kick.
 *
 * Non-destructive design: preserves all 4 approved Phase 3C Batch 1 `hd_anim_poc_mmpr_green_*`
 * PNGs and all 11 new `hd_anim_p3c_mmpr_green_*` PNGs byte-for-byte untouched on disk.
 */
object MmprGreenWeaponOverlay {

    const val MACHINE_DRAGON_DAGGER_ID: String = "weapon_machine_mmpr_green"
    const val CLASSIC_MMPR_GREEN_ID: String = "mmpr_green"

    // Measured guard-core & blade-tip pixel coordinates inside `img_weapon_machine_mmpr_green_option_b.png` (512x512).
    private const val WEAPON_IMG_GUARD_X = 266f
    private const val WEAPON_IMG_GUARD_Y = 304f
    private const val WEAPON_IMG_TIP_X = 188f
    private const val WEAPON_IMG_TIP_Y = 28f
    private val WEAPON_IMG_BLADE_LEN = hypot(
        (WEAPON_IMG_TIP_X - WEAPON_IMG_GUARD_X).toDouble(),
        (WEAPON_IMG_TIP_Y - WEAPON_IMG_GUARD_Y).toDouble(),
    ).toFloat()
    private val WEAPON_IMG_BLADE_ANGLE_DEG = (
        atan2(
            (WEAPON_IMG_TIP_Y - WEAPON_IMG_GUARD_Y).toDouble(),
            (WEAPON_IMG_TIP_X - WEAPON_IMG_GUARD_X).toDouble(),
        ) * 180.0 / PI
    ).toFloat()

    private fun px(gx: Int, gy: Int, tx: Int, ty: Int, scaleMultiplier: Float = 1.15f): MmprGreenWeaponFrameAnchor =
        MmprGreenWeaponFrameAnchor(
            guardX = gx / 256f,
            guardY = gy / 256f,
            tipX = tx / 256f,
            tipY = ty / 256f,
            scaleMultiplier = scaleMultiplier,
        )

    /**
     * Exact per-frame dagger anchors for all 14 dagger-holding Classic MMPR Green sequences.
     * [HdRangerAnimState.BASIC_GRID_ATTACK] is intentionally absent (unarmed kick).
     */
    val anchorsByStateKey: Map<String, List<MmprGreenWeaponFrameAnchor>> = linkedMapOf(
        // Approved POC — Battle Idle (7f)
        HdRangerAnimState.BATTLE_IDLE.stateKey to listOf(
            px(60, 126, 40, 44),
            px(64, 126, 44, 44),
            px(63, 128, 43, 46),
            px(63, 132, 43, 50),
            px(52, 130, 32, 48),
            px(62, 126, 42, 44),
            px(62, 126, 42, 44),
        ),
        // Approved POC — Dragon Dagger Attack (7f)
        HdRangerAnimState.WEAPON_ATTACK.stateKey to listOf(
            px(62, 126, 41, 46),
            px(100, 128, 156, 174),
            px(84, 72, 32, 108),
            px(174, 138, 244, 118),
            px(162, 174, 96, 206),
            px(90, 172, 36, 208),
            px(76, 172, 12, 176),
        ),
        // Approved POC — Attack Recovery (5f)
        HdPhase3CIllustratedPocManifest.STATE_KEY_ATTACK_RECOVERY to listOf(
            px(78, 162, 24, 208),
            px(82, 164, 44, 220),
            px(76, 164, 20, 124),
            px(78, 126, 58, 42),
            px(78, 128, 58, 44),
        ),
        // Phase 3C — Standard Idle (6f)
        HdRangerAnimState.STANDARD_IDLE.stateKey to listOf(
            px(62, 128, 42, 44),
            px(62, 126, 42, 42),
            px(62, 128, 42, 44),
            px(62, 128, 42, 44),
            px(62, 128, 42, 44),
            px(62, 128, 42, 44),
        ),
        // Phase 3C — Unique Ability / Flute & Mechanized Flute Sonic Saw (6f)
        HdRangerAnimState.UNIQUE_ABILITY.stateKey to listOf(
            px(106, 148, 60, 86),
            px(136, 114, 186, 126),
            px(138, 122, 192, 122),
            px(138, 122, 192, 122),
            px(120, 160, 174, 124),
            px(62, 128, 42, 44),
        ),
        // Phase 3C — Ultimate Ability (6f)
        HdRangerAnimState.ULTIMATE_ABILITY.stateKey to listOf(
            px(62, 128, 42, 46),
            px(112, 74, 170, 48),
            px(100, 98, 44, 150),
            px(174, 134, 248, 132),
            px(82, 128, 32, 174),
            px(62, 128, 42, 46),
        ),
        // Phase 3C — Hit Reaction (6f)
        HdRangerAnimState.HIT_REACTION.stateKey to listOf(
            px(62, 126, 40, 46),
            px(116, 182, 172, 222),
            px(108, 180, 172, 222),
            px(106, 168, 176, 182),
            px(62, 126, 42, 42),
            px(62, 128, 42, 44),
        ),
        // Phase 3C — Block Reaction (6f)
        HdRangerAnimState.BLOCK_REACTION.stateKey to listOf(
            px(62, 128, 42, 44),
            px(118, 134, 62, 66),
            px(116, 134, 62, 66),
            px(118, 136, 78, 92),
            px(64, 130, 44, 48),
            px(62, 128, 42, 44),
        ),
        // Phase 3C — Combo Sequence (6f)
        HdRangerAnimState.COMBO_SEQUENCE.stateKey to listOf(
            px(94, 168, 146, 212),
            px(92, 92, 144, 42),
            px(70, 128, 28, 176),
            px(74, 152, 32, 118),
            px(174, 140, 244, 138),
            px(62, 128, 42, 44),
        ),
        // Phase 3C — Victory (6f)
        HdRangerAnimState.VICTORY.stateKey to listOf(
            px(62, 128, 42, 44),
            px(112, 158, 174, 124),
            px(88, 94, 130, 34),
            px(62, 126, 42, 42),
            px(62, 128, 42, 44),
            px(76, 112, 116, 46),
        ),
        // Phase 3C — Defeat (6f)
        HdRangerAnimState.DEFEAT.stateKey to listOf(
            px(102, 178, 152, 218),
            px(104, 186, 160, 224),
            px(112, 198, 174, 232),
            px(118, 196, 182, 222),
            px(114, 198, 176, 232),
            px(128, 206, 188, 226),
        ),
        // Phase 3C — Mode Transform (6f)
        HdRangerAnimState.MODE_TRANSFORM.stateKey to listOf(
            px(62, 128, 42, 44),
            px(116, 146, 172, 102),
            px(128, 124, 128, 44),
            px(62, 128, 42, 44),
            px(108, 126, 92, 192),
            px(62, 128, 42, 44),
        ),
        // Phase 3C — Entrance (6f)
        HdRangerAnimState.ENTRANCE.stateKey to listOf(
            px(72, 116, 40, 32),
            px(86, 118, 48, 40),
            px(88, 196, 36, 158),
            px(98, 196, 42, 164),
            px(60, 126, 60, 206),
            px(62, 128, 42, 44),
        ),
        // Phase 3C — Roll Call (5f)
        HdRangerAnimState.ROLL_CALL.stateKey to listOf(
            px(102, 156, 162, 120),
            px(104, 156, 160, 186),
            px(82, 96, 126, 34),
            px(78, 96, 122, 34),
            px(62, 128, 42, 44),
        ),
    )

    fun isMachineDragonDaggerEquipped(
        entityId: String,
        equippedAlternateWeaponId: String?,
    ): Boolean = entityId == CLASSIC_MMPR_GREEN_ID &&
        equippedAlternateWeaponId == MACHINE_DRAGON_DAGGER_ID

    fun anchorFor(stateKey: String, frameIndex: Int): MmprGreenWeaponFrameAnchor? {
        val list = anchorsByStateKey[stateKey] ?: return null
        if (list.isEmpty()) return null
        return list[frameIndex.coerceIn(0, list.lastIndex)]
    }
}

/**
 * Draws the approved `img_weapon_machine_mmpr_green_option_b` sprite directly onto Tommy's hand
 * using the frame's pixel-verified guard-to-tip vector. Skips unarmed states automatically.
 */
fun DrawScope.drawMmprGreenMachineDragonDaggerOverlay(
    weaponBitmap: ImageBitmap,
    pkg: HdCharacterAnimPackage,
    sample: HdSpriteAnimSample,
    groundCenter: Offset,
    drawWidthPx: Float,
    drawHeightPx: Float,
    alpha: Float = 1f,
    colorFilter: ColorFilter? = null,
    flipHorizontal: Boolean = false,
) {
    if (pkg.entityId != MmprGreenWeaponOverlay.CLASSIC_MMPR_GREEN_ID) return
    val anchor = MmprGreenWeaponOverlay.anchorFor(sample.sequence.stateKey, sample.frameIndex) ?: return

    val cellLeft = groundCenter.x - drawWidthPx * pkg.pivot.normalizedX
    val cellTop = groundCenter.y - drawHeightPx * pkg.pivot.groundAlignY
    val gx = cellLeft + drawWidthPx * anchor.guardX
    val gy = cellTop + drawHeightPx * anchor.guardY
    val tx = cellLeft + drawWidthPx * anchor.tipX
    val ty = cellTop + drawHeightPx * anchor.tipY

    val targetLen = hypot((tx - gx).toDouble(), (ty - gy).toDouble()).toFloat()
    if (targetLen <= 1f) return
    val targetAngleDeg = (atan2((ty - gy).toDouble(), (tx - gx).toDouble()) * 180.0 / PI).toFloat()

    val srcW = weaponBitmap.width.toFloat().coerceAtLeast(1f)
    val srcH = weaponBitmap.height.toFloat().coerceAtLeast(1f)
    val refGuardX = 266f * (srcW / 512f)
    val refGuardY = 304f * (srcH / 512f)
    val refTipX = 188f * (srcW / 512f)
    val refTipY = 28f * (srcH / 512f)
    val refLen = hypot((refTipX - refGuardX).toDouble(), (refTipY - refGuardY).toDouble()).toFloat().coerceAtLeast(1f)
    val refAngleDeg = (atan2((refTipY - refGuardY).toDouble(), (refTipX - refGuardX).toDouble()) * 180.0 / PI).toFloat()

    val scale = (targetLen / refLen) * anchor.scaleMultiplier
    val dstW = (srcW * scale).roundToInt().coerceAtLeast(1)
    val dstH = (srcH * scale).roundToInt().coerceAtLeast(1)
    val dstLeft = (gx - refGuardX * scale).roundToInt()
    val dstTop = (gy - refGuardY * scale).roundToInt()

    val drawWeapon: DrawScope.() -> Unit = {
        withTransform({
            rotate(degrees = targetAngleDeg - refAngleDeg, pivot = Offset(gx, gy))
        }) {
            drawImage(
                image = weaponBitmap,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(weaponBitmap.width, weaponBitmap.height),
                dstOffset = IntOffset(dstLeft, dstTop),
                dstSize = IntSize(dstW, dstH),
                alpha = alpha.coerceIn(0f, 1f),
                colorFilter = colorFilter,
                filterQuality = FilterQuality.None,
            )
        }
    }

    if (flipHorizontal) {
        withTransform({
            scale(scaleX = -1f, scaleY = 1f, pivot = groundCenter)
        }) {
            drawWeapon()
        }
    } else {
        drawWeapon()
    }
}
