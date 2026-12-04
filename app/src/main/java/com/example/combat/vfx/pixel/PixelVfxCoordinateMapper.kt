package com.example.combat.vfx.pixel

import androidx.compose.ui.geometry.Offset

enum class CombatAnchor {
    CENTER,
    HEAD,
    TORSO,
    WEAPON_TIP,
    FEET
}

/**
 * Coordinate mapping system connecting combat units and battlefield positions to PixelVfxBuffer coordinates.
 */
class PixelVfxCoordinateMapper(
    val stageWidth: Float,
    val stageHeight: Float,
    val bufferWidth: Int,
    val bufferHeight: Int
) {
    fun mapToBuffer(stageOffset: Offset): Offset {
        val scaleX = if (stageWidth > 0f) bufferWidth.toFloat() / stageWidth else 1f
        val scaleY = if (stageHeight > 0f) bufferHeight.toFloat() / stageHeight else 1f
        return Offset(stageOffset.x * scaleX, stageOffset.y * scaleY)
    }

    fun mapUnitAnchor(unitCenter: Offset, unitSpanPx: Float, anchor: CombatAnchor): Offset {
        val halfSpan = unitSpanPx * 0.5f
        val unmapped = when (anchor) {
            CombatAnchor.CENTER -> unitCenter
            CombatAnchor.HEAD -> Offset(unitCenter.x, unitCenter.y - halfSpan * 0.75f)
            CombatAnchor.TORSO -> unitCenter
            CombatAnchor.WEAPON_TIP -> Offset(unitCenter.x + halfSpan * 0.4f, unitCenter.y - halfSpan * 0.2f)
            CombatAnchor.FEET -> Offset(unitCenter.x, unitCenter.y + halfSpan * 0.85f)
        }
        return mapToBuffer(unmapped)
    }
}
