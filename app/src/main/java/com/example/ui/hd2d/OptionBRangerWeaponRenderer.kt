package com.example.ui.hd2d

import androidx.compose.ui.graphics.toArgb
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Renders full-scale, 96×96 **Option B — Classic 90s Arcade Chibi** signature pixel weapons
 * with beveled steel edges, ornate crossguards/medallions, glowing energy emitters, and bold
 * ink-black pixel outlines matching the approved Option B prototype (`option_b.png`).
 */
internal fun drawOptionBSignatureWeaponLayer(
    layer: OptionBPixelCanvas,
    handX: Int,
    handY: Int,
    weaponStyle: Hd2dWeaponStyle,
    pal: OptionBPackedPalette,
    isAttacking: Boolean,
    weaponSwingStep: Int,
    isDefeat: Boolean,
) {
    val choreography = weaponStyle.choreography()
    val goldHi = OPTION_B_GOLD_HI
    val goldMid = OPTION_B_GOLD_MID
    val goldShade = OPTION_B_GOLD_SHADE
    val steelHi = OPTION_B_SILVER_HI
    val steelMid = OPTION_B_SILVER_MID
    val steelShade = OPTION_B_SILVER_SHADE
    val steelDeep = OPTION_B_SILVER_DEEP
    val ink = OPTION_B_INK_ARGB
    val gripDark = 0xFF222834.toInt()
    val crimsonMid = RangerCrimson.toArgb()
    val emeraldMid = DragonEmerald.toArgb()
    val cyanMid = CyberCyan.toArgb()

    if (isDefeat) {
        // Dropped/lowered angled blade resting at the Ranger's side
        drawOrientedBlade(
            layer = layer,
            baseX = handX.toFloat(),
            baseY = handY.toFloat(),
            angleRad = 2.35f,
            length = 26f,
            halfWidth = 3.2f,
            hi = steelMid,
            mid = steelShade,
            shade = steelDeep,
        )
        return
    }

    // Idle/ready angle matches option_b.png (upright, tilted ~13 deg back-left from viewer-left hand)
    // Attack / swing tilts dynamically forward-right for explosive 90s fighting-game silhouette!
    val swordAngle = when {
        isAttacking && weaponSwingStep >= 1 -> -0.35f
        isAttacking -> -1.15f
        weaponSwingStep == 2 -> -1.42f // raised salute
        weaponSwingStep == -1 -> -2.02f // windup pull-back
        else -> -1.80f // exact heroic option_b.png upright-back tilt!
    }

    when {
        // --- 1. ICONIC POWER SWORD (EXACT MATCH TO option_b.png!) ---
        weaponStyle == Hd2dWeaponStyle.POWER_SWORD -> {
            drawPowerSwordExactOptionB(
                layer = layer,
                handX = handX,
                handY = handY,
                angleRad = swordAngle,
                guardMain = pal.base,
                guardHi = pal.highlight,
                guardShade = pal.deepShadow,
                goldHi = goldHi,
                goldMid = goldMid,
                goldShade = goldShade,
                steelHi = steelHi,
                steelMid = steelMid,
                steelShade = steelShade,
                ink = ink,
                gripDark = gripDark,
                isAttacking = isAttacking,
                glow = pal.weaponGlow,
            )
        }

        // --- 2. DRAGON DAGGER (Golden flute blade with emerald crest) ---
        weaponStyle == Hd2dWeaponStyle.DRAGON_DAGGER -> {
            drawOrientedBlade(
                layer = layer,
                baseX = handX.toFloat(),
                baseY = handY.toFloat(),
                angleRad = swordAngle,
                length = 42f,
                halfWidth = 3.8f,
                hi = goldHi,
                mid = steelHi,
                shade = steelShade,
                offsetFromBase = 7f,
            )
            // Flute gold spine & emerald key dots
            val dx = cos(swordAngle)
            val dy = sin(swordAngle)
            for (d in 9..28 step 5) {
                val px = (handX + dx * d).roundToInt()
                val py = (handY + dy * d).roundToInt()
                layer.fillEllipse(px.toFloat(), py.toFloat(), 1.6f, 1.6f, emeraldMid)
            }
            // Ornate gold Dragon crossguard
            drawCrossguard(layer, handX + (dx * 7f).roundToInt(), handY + (dy * 7f).roundToInt(), swordAngle, 10f, 3.6f, goldMid, goldHi, goldShade)
            // Handle + golden pommel
            drawOrientedHandle(layer, handX.toFloat(), handY.toFloat(), swordAngle, 13f, 2.5f, goldMid, gripDark, emeraldMid)
            if (isAttacking) drawPixelSlashSmear(layer, handX, handY, swordAngle, 46f, emeraldMid, goldHi)
        }

        // --- 3. SABA SABER (White Tiger talking saber) ---
        weaponStyle == Hd2dWeaponStyle.SABA_SABER -> {
            drawOrientedBlade(
                layer = layer,
                baseX = handX.toFloat(),
                baseY = handY.toFloat(),
                angleRad = swordAngle,
                length = 50f,
                halfWidth = 4.2f,
                hi = OPTION_B_WHITE_HI,
                mid = steelMid,
                shade = steelShade,
                offsetFromBase = 8f,
            )
            val dx = cos(swordAngle)
            val dy = sin(swordAngle)
            drawCrossguard(layer, handX + (dx * 8f).roundToInt(), handY + (dy * 8f).roundToInt(), swordAngle, 11f, 4.0f, goldMid, goldHi, goldShade)
            drawOrientedHandle(layer, handX.toFloat(), handY.toFloat(), swordAngle, 14f, 2.6f, OPTION_B_WHITE_MID, gripDark, goldMid)
            // Sculpted white tiger pommel with ruby eyes
            val px = (handX - dx * 13f).roundToInt()
            val py = (handY - dy * 13f).roundToInt()
            layer.fillEllipse(px.toFloat(), py.toFloat(), 4.2f, 4.0f, OPTION_B_WHITE_HI)
            layer.setPx(px - 1, py, crimsonMid)
            layer.setPx(px + 1, py, crimsonMid)
            if (isAttacking) drawPixelSlashSmear(layer, handX, handY, swordAngle, 52f, goldHi, OPTION_B_WHITE_HI)
        }

        // --- HERMES SHIELD (Master Kaku's sacred tortoise carapace aegis — Saba-tier prestige) ---
        weaponStyle == Hd2dWeaponStyle.HERMES_SHIELD -> {
            val shieldCenterX = handX.toFloat() + 1f
            val shieldCenterY = handY.toFloat() - 5f
            val rxOuter = 13.5f
            val ryOuter = 18.0f
            val xsInk = IntArray(6) { i -> (shieldCenterX + rxOuter * cos(i * PI / 3.0 + PI / 6.0)).roundToInt() }
            val ysInk = IntArray(6) { i -> (shieldCenterY + ryOuter * sin(i * PI / 3.0 + PI / 6.0)).roundToInt() }
            layer.fillPolygon(xsInk, ysInk, OPTION_B_INK_ARGB)

            val xsGold = IntArray(6) { i -> (shieldCenterX + (rxOuter - 1.5f) * cos(i * PI / 3.0 + PI / 6.0)).roundToInt() }
            val ysGold = IntArray(6) { i -> (shieldCenterY + (ryOuter - 1.5f) * sin(i * PI / 3.0 + PI / 6.0)).roundToInt() }
            layer.fillPolygon(xsGold, ysGold, goldMid)
            // Bright beveled upper-left gold sheen
            layer.drawLine(xsGold[4], ysGold[4], xsGold[5], ysGold[5], goldHi, 2)
            layer.drawLine(xsGold[3], ysGold[3], xsGold[4], ysGold[4], goldHi, 2)

            val xsShell = IntArray(6) { i -> (shieldCenterX + (rxOuter - 4.2f) * cos(i * PI / 3.0 + PI / 6.0)).roundToInt() }
            val ysShell = IntArray(6) { i -> (shieldCenterY + (ryOuter - 4.2f) * sin(i * PI / 3.0 + PI / 6.0)).roundToInt() }
            layer.fillPolygon(xsShell, ysShell, 0xFF0F5A38.toInt())
            // Segmented tortoise carapace gold ribs
            for (i in 0 until 6) {
                layer.drawLine(shieldCenterX.roundToInt(), shieldCenterY.roundToInt(), xsShell[i], ysShell[i], goldMid, 1)
            }
            // Four riveted brushed-silver corner brackets (matching Tor / Hermes design)
            for (i in intArrayOf(0, 2, 3, 5)) {
                layer.fillEllipse(xsGold[i].toFloat(), ysGold[i].toFloat(), 2.2f, 2.2f, steelHi)
            }
            // Central raised gold bezel + faceted crimson ruby Qi core
            layer.fillDiamond(shieldCenterX.roundToInt(), shieldCenterY.roundToInt(), 5, 7, goldHi)
            layer.fillDiamond(shieldCenterX.roundToInt(), shieldCenterY.roundToInt(), 3, 5, crimsonMid)
            layer.setPx(shieldCenterX.roundToInt() - 1, shieldCenterY.roundToInt() - 1, 0xFFFFCDD2.toInt())

            if (isAttacking) {
                drawPixelSlashSmear(layer, handX, handY, swordAngle, 44f, 0xFF69F0AE.toInt(), goldHi)
            }
        }

        // --- 4. BLASTERS, LASERS, CANNONS & BOWS ---
        choreography == Hd2dWeaponChoreography.BLASTER_AIM -> {
            val aimAngle = when {
                isAttacking -> -0.08f
                weaponSwingStep == 2 -> -0.55f
                else -> -0.30f
            }
            if (weaponStyle == Hd2dWeaponStyle.POWER_BOW) {
                // Iconic curved pink-and-white Power Bow
                val cx = handX + 1
                val cy = handY - 6
                layer.fillCapsule(cx - 2f, cy - 22f, cx + 6f, cy - 8f, 2.8f, pal.base)
                layer.fillCapsule(cx + 6f, cy - 8f, cx + 6f, cy + 10f, 2.8f, pal.highlight)
                layer.fillCapsule(cx + 6f, cy + 10f, cx - 2f, cy + 22f, 2.8f, pal.midShadow)
                layer.drawLine(cx - 2, cy - 22, cx - 2, cy + 22, OPTION_B_WHITE_HI, 1)
                if (isAttacking) {
                    layer.fillCapsule(cx - 2f, cy.toFloat(), cx + 24f, cy.toFloat(), 2.2f, pal.weaponGlow)
                    layer.drawLine(cx, cy, cx + 25, cy, OPTION_B_WHITE_HI, 1)
                }
            } else {
                // Chunky 90s arcade sidearm / turbo cannon / delta blaster
                val dx = cos(aimAngle)
                val dy = sin(aimAngle)
                val nx = -dy
                val ny = dx
                val barrelLen = if (weaponStyle == Hd2dWeaponStyle.TURBO_THUNDER_CANNON || weaponStyle == Hd2dWeaponStyle.SILVERIZER) 26f else 21f
                val bx = handX + dx * 4f + nx * 4f
                val by = handY + dy * 4f + ny * 4f
                val tipX = bx + dx * barrelLen
                val tipY = by + dy * barrelLen
                // Blaster grip
                layer.fillCapsule(handX.toFloat(), handY.toFloat(), bx, by, 3.0f, gripDark)
                // Chunky receiver + top rail
                layer.fillShadedCapsule(bx - dx * 5f, by - dy * 5f, tipX, tipY, 4.4f, steelHi, pal.base, pal.deepShadow)
                layer.fillCapsule(bx - dx * 2f + nx * 2.5f, by - dy * 2f + ny * 2.5f, tipX - dx * 3f + nx * 2.5f, tipY - dy * 3f + ny * 2.5f, 2.0f, OPTION_B_WHITE_HI)
                // Glowing muzzle tip
                layer.fillEllipse(tipX, tipY, 3.2f, 3.2f, pal.weaponGlow)
                layer.fillEllipse(tipX, tipY, 1.5f, 1.5f, OPTION_B_WHITE_HI)
                if (isAttacking) {
                    // Punchy pixel plasma beam burst!
                    layer.fillCapsule(tipX, tipY, tipX + dx * 22f, tipY + dy * 22f, 3.2f, pal.weaponGlow)
                    layer.fillCapsule(tipX, tipY, tipX + dx * 20f, tipY + dy * 20f, 1.4f, OPTION_B_WHITE_HI)
                }
            }
        }

        // --- 5. LANCES & STAFFS ---
        choreography == Hd2dWeaponChoreography.LANCE_THRUST ||
            choreography == Hd2dWeaponChoreography.STAFF_CHANNEL -> {
            val staffAngle = if (isAttacking) -0.25f else -1.68f
            val dx = cos(staffAngle)
            val dy = sin(staffAngle)
            val shaftCol = if (weaponStyle == Hd2dWeaponStyle.GOLDEN_POWER_STAFF || weaponStyle == Hd2dWeaponStyle.MAGI_STAFF) goldMid else steelMid
            val shaftHi = if (weaponStyle == Hd2dWeaponStyle.GOLDEN_POWER_STAFF || weaponStyle == Hd2dWeaponStyle.MAGI_STAFF) goldHi else steelHi
            // Long polearm shaft extending both below and high above the hand
            layer.fillShadedCapsule(
                handX - dx * 18f, handY - dy * 18f,
                handX + dx * 44f, handY + dy * 44f,
                2.4f, shaftHi, shaftCol, steelDeep,
            )
            // Sculpted head at tip (trident/lance blade or radiant crystal/king crest)
            val tx = handX + dx * 45f
            val ty = handY + dy * 45f
            if (choreography == Hd2dWeaponChoreography.LANCE_THRUST) {
                drawOrientedBlade(layer, tx - dx * 5f, ty - dy * 5f, staffAngle, 18f, 4.6f, steelHi, pal.highlight, steelShade)
                drawCrossguard(layer, tx.roundToInt(), ty.roundToInt(), staffAngle, 7f, 2.5f, goldMid, goldHi, goldShade)
            } else {
                // Ornate staff head + glowing orb/emblem
                drawCrossguard(layer, (tx - dx * 2f).roundToInt(), (ty - dy * 2f).roundToInt(), staffAngle, 8.5f, 3.0f, goldMid, goldHi, goldShade)
                layer.fillEllipse(tx + dx * 4f, ty + dy * 4f, 5.2f, 5.2f, goldMid)
                layer.fillEllipse(tx + dx * 4f, ty + dy * 4f, 3.2f, 3.2f, pal.weaponGlow)
                layer.fillEllipse(tx + dx * 3f, ty + dy * 3f, 1.4f, 1.4f, OPTION_B_WHITE_HI)
            }
            if (isAttacking) {
                drawPixelSlashSmear(layer, handX, handY, staffAngle, 56f, pal.weaponGlow, OPTION_B_WHITE_HI)
            }
        }

        // --- 6. HEAVY AXES, HAMMERS & CLAWS ---
        choreography == Hd2dWeaponChoreography.HAMMER_SLAM -> {
            val axeAngle = if (isAttacking) -0.42f else -1.76f
            val dx = cos(axeAngle)
            val dy = sin(axeAngle)
            val nx = -dy
            val ny = dx
            // Heavy reinforced haft
            layer.fillShadedCapsule(
                handX - dx * 14f, handY - dy * 14f,
                handX + dx * 38f, handY + dy * 38f,
                2.8f, steelHi, gripDark, ink,
            )
            val hx = handX + dx * 35f
            val hy = handY + dy * 35f
            if (weaponStyle == Hd2dWeaponStyle.LION_HAMMER || weaponStyle == Hd2dWeaponStyle.AQUITIAN_BEAR_GAUNTLET) {
                // Chunky golden-armored arcade warhammer head
                layer.fillShadedCapsule(
                    hx - nx * 10f, hy - ny * 10f,
                    hx + nx * 10f, hy + ny * 10f,
                    6.8f, goldHi, pal.base, pal.deepShadow,
                )
                layer.fillEllipse(hx, hy, 4.0f, 4.0f, goldHi)
            } else {
                // Double-bit glowing plasma battle axe!
                val polyXs = intArrayOf(
                    (hx + dx * 7f).roundToInt(),
                    (hx + nx * 13f + dx * 9f).roundToInt(),
                    (hx + nx * 14f - dx * 6f).roundToInt(),
                    (hx - dx * 6f).roundToInt(),
                    (hx - nx * 13f - dx * 5f).roundToInt(),
                    (hx - nx * 12f + dx * 8f).roundToInt(),
                )
                val polyYs = intArrayOf(
                    (hy + dy * 7f).roundToInt(),
                    (hy + ny * 13f + dy * 9f).roundToInt(),
                    (hy + ny * 14f - dy * 6f).roundToInt(),
                    (hy - dy * 6f).roundToInt(),
                    (hy - ny * 13f - dy * 5f).roundToInt(),
                    (hy - ny * 12f + dy * 8f).roundToInt(),
                )
                layer.fillPolygon(polyXs, polyYs, pal.base)
                layer.fillCapsule(hx + nx * 11f + dx * 6f, hy + ny * 11f + dy * 6f, hx + nx * 12f - dx * 5f, hy + ny * 12f - dy * 5f, 2.0f, steelHi)
                layer.fillCapsule(hx - nx * 11f + dx * 6f, hy - ny * 11f + dy * 6f, hx - nx * 11f - dx * 4f, hy - ny * 11f - dy * 4f, 2.0f, cyanMid)
                layer.fillEllipse(hx, hy, 4.2f, 4.2f, goldMid)
            }
            if (isAttacking) drawPixelSlashSmear(layer, handX, handY, axeAngle, 48f, pal.weaponGlow, goldHi)
        }

        // --- 7. WOLF MORPHER (Wrist-mounted Jungle Fury Morpher + Purple Spirit Strike / Blaster Mode) ---
        weaponStyle == Hd2dWeaponStyle.WOLF_MORPHER_CLAW -> {
            val aimAngle = if (isAttacking) -0.15f else -0.55f
            val dx = cos(aimAngle)
            val dy = sin(aimAngle)
            // Wrist-mounted black & gold Wolf Morpher housing on forearm
            layer.fillRoundRect(handX - 5, handY - 5, 11, 10, 2, gripDark)
            layer.fillRoundRect(handX - 4, handY - 4, 9, 8, 2, pal.base)
            layer.fillEllipse(handX.toFloat(), handY.toFloat(), 2.8f, 2.8f, goldHi)
            layer.fillEllipse(handX.toFloat(), handY.toFloat(), 1.4f, 1.4f, pal.weaponGlow)
            if (isAttacking) {
                // Purple Wolf Spirit energy arc / blaster discharge
                layer.fillCapsule(
                    handX + dx * 4f,
                    handY + dy * 4f,
                    handX + dx * 28f,
                    handY + dy * 28f,
                    3.4f,
                    pal.weaponGlow,
                )
                layer.fillCapsule(
                    handX + dx * 6f,
                    handY + dy * 6f,
                    handX + dx * 24f,
                    handY + dy * 24f,
                    1.5f,
                    OPTION_B_WHITE_HI,
                )
                drawPixelSlashSmear(layer, handX, handY, aimAngle, 34f, pal.weaponGlow, OPTION_B_WHITE_HI)
            }
        }

        // --- 8. AQUITIAN FIST (Black Aquitar Ranger Shinobi Wrist Emitter) ---
        weaponStyle == Hd2dWeaponStyle.AQUITIAN_FROG_KUNAI -> {
            val punchAngle = if (isAttacking) -0.18f else -0.65f
            layer.fillRoundRect(handX - 4, handY - 4, 9, 8, 2, gripDark)
            layer.fillRoundRect(handX - 3, handY - 3, 7, 6, 1, steelMid)
            layer.fillEllipse(handX + 1f, handY.toFloat(), 2.2f, 2.2f, pal.weaponGlow)
            if (isAttacking) {
                drawPixelSlashSmear(layer, handX, handY, punchAngle, 30f, pal.weaponGlow, OPTION_B_WHITE_HI)
            }
        }

        // --- TURBO STAR CHARGERS (Turbo Yellow's kinetic knuckle gauntlets / brass knuckles) ---
        weaponStyle == Hd2dWeaponStyle.TURBO_STAR_CHARGERS -> {
            val hx = handX.toFloat()
            val hy = handY.toFloat()
            // Horizontal U-shaped kinetic knuckle clamp grip held firmly across the fist
            layer.fillRoundRect((hx - 8f).roundToInt(), (hy - 12f).roundToInt(), 20, 14, 3, OPTION_B_INK_ARGB)
            layer.fillRoundRect((hx - 7f).roundToInt(), (hy - 11f).roundToInt(), 18, 12, 2, OPTION_B_GOLD_MID)
            layer.fillRect((hx - 2f).roundToInt(), (hy - 10f).roundToInt(), 8, 10, 0xFFFACC15.toInt()) // yellow core plate
            layer.fillRect((hx + 1f).roundToInt(), (hy - 7f).roundToInt(), 4, 6, RangerCrimson.toArgb()) // red center accent
            if (isAttacking) {
                drawPixelSlashSmear(layer, handX, handY, -0.2f, 32f, 0xFFFFD54F.toInt(), 0xFFFFFFFF.toInt())
            }
        }

        // --- 9. ALL OTHER SABERS, KATANAS, DAGGERS & SWORDS (Full Option B Beveled Blades!) ---
        else -> {
            val bladeLen = if (choreography == Hd2dWeaponChoreography.DAGGER_SPIN) 36f else 54f
            val bladeHalfW = if (weaponStyle == Hd2dWeaponStyle.SHADOW_SABER || weaponStyle == Hd2dWeaponStyle.SAMURAI_SABER) 4.4f else 4.8f
            val dx = cos(swordAngle)
            val dy = sin(swordAngle)
            drawOrientedBlade(
                layer = layer,
                baseX = handX.toFloat(),
                baseY = handY.toFloat(),
                angleRad = swordAngle,
                length = bladeLen,
                halfWidth = bladeHalfW,
                hi = steelHi,
                mid = steelMid,
                shade = steelShade,
                offsetFromBase = 8f,
            )
            // Glowing Ranger-color energy edge stripe along the blade spine
            layer.drawLine(
                (handX + dx * 12f).roundToInt(),
                (handY + dy * 12f).roundToInt(),
                (handX + dx * (bladeLen - 4f)).roundToInt(),
                (handY + dy * (bladeLen - 4f)).roundToInt(),
                pal.weaponGlow,
                1,
            )
            // Tailored Ranger-color ornate crossguard & coin medallion
            drawCrossguard(
                layer = layer,
                cx = handX + (dx * 8f).roundToInt(),
                cy = handY + (dy * 8f).roundToInt(),
                angleRad = swordAngle,
                halfSpan = 10.5f,
                thickness = 3.8f,
                mainCol = pal.base,
                hiCol = goldHi,
                shadeCol = pal.deepShadow,
            )
            layer.fillEllipse(handX + dx * 8f, handY + dy * 8f, 3.2f, 3.2f, goldMid)
            layer.fillEllipse(handX + dx * 8f, handY + dy * 8f, 1.5f, 1.5f, goldHi)
            drawOrientedHandle(layer, handX.toFloat(), handY.toFloat(), swordAngle, 14f, 2.5f, pal.base, gripDark, pal.highlight)
            if (isAttacking) {
                drawPixelSlashSmear(layer, handX, handY, swordAngle, bladeLen + 4f, pal.weaponGlow, OPTION_B_WHITE_HI)
            }
        }
    }
}

/**
 * Exact Option B (`option_b.png`) Power Sword geometry:
 * Tall beveled silver double-edged blade, ornate crimson-and-gold winged crossguard,
 * circular gold Power Coin hilt medallion, dark wrapped grip, and crimson pommel.
 */
private fun drawPowerSwordExactOptionB(
    layer: OptionBPixelCanvas,
    handX: Int,
    handY: Int,
    angleRad: Float,
    guardMain: Int,
    guardHi: Int,
    guardShade: Int,
    goldHi: Int,
    goldMid: Int,
    goldShade: Int,
    steelHi: Int,
    steelMid: Int,
    steelShade: Int,
    ink: Int,
    gripDark: Int,
    isAttacking: Boolean,
    glow: Int,
) {
    val dx = cos(angleRad)
    val dy = sin(angleRad)
    val nx = -dy
    val ny = dx

    // 1. Tall beveled double-edged Power Sword blade (from +9px above hand up to +58px tip!)
    drawOrientedBlade(
        layer = layer,
        baseX = handX.toFloat(),
        baseY = handY.toFloat(),
        angleRad = angleRad,
        length = 58f,
        halfWidth = 5.4f,
        hi = OPTION_B_WHITE_HI,
        mid = steelMid,
        shade = steelShade,
        offsetFromBase = 9f,
    )
    // Central crisp steel fuller ridge
    layer.drawLine(
        (handX + dx * 15f).roundToInt(),
        (handY + dy * 15f).roundToInt(),
        (handX + dx * 48f).roundToInt(),
        (handY + dy * 48f).roundToInt(),
        OPTION_B_SILVER_DEEP,
        1,
    )

    // 2. Ornate Winged Crimson-and-Gold Crossguard (matches option_b.png winged guard!)
    val gx = handX + dx * 9.5f
    val gy = handY + dy * 9.5f
    // Left & right upswept red/gold guard wings
    val wingLxs = intArrayOf(
        gx.roundToInt(),
        (gx - nx * 11.5f + dx * 6.5f).roundToInt(),
        (gx - nx * 11.0f - dx * 2.5f).roundToInt(),
        (gx - nx * 4.5f - dx * 4.0f).roundToInt(),
    )
    val wingLys = intArrayOf(
        gy.roundToInt(),
        (gy - ny * 11.5f + dy * 6.5f).roundToInt(),
        (gy - ny * 11.0f - dy * 2.5f).roundToInt(),
        (gy - ny * 4.5f - dy * 4.0f).roundToInt(),
    )
    val wingRxs = intArrayOf(
        gx.roundToInt(),
        (gx + nx * 11.5f + dx * 6.5f).roundToInt(),
        (gx + nx * 11.0f - dx * 2.5f).roundToInt(),
        (gx + nx * 4.5f - dx * 4.0f).roundToInt(),
    )
    val wingRys = intArrayOf(
        gy.roundToInt(),
        (gy + ny * 11.5f + dy * 6.5f).roundToInt(),
        (gy + ny * 11.0f - dy * 2.5f).roundToInt(),
        (gy + ny * 4.5f - dy * 4.0f).roundToInt(),
    )
    layer.fillPolygon(wingLxs, wingLys, guardMain)
    layer.fillPolygon(wingRxs, wingRys, guardMain)
    // Gold feather filigree streaks on both wings
    layer.drawLine(
        (gx - nx * 4f).roundToInt(), (gy - ny * 4f).roundToInt(),
        (gx - nx * 10.5f + dx * 5f).roundToInt(), (gy - ny * 10.5f + dy * 5f).roundToInt(),
        goldHi, 2,
    )
    layer.drawLine(
        (gx + nx * 4f).roundToInt(), (gy + ny * 4f).roundToInt(),
        (gx + nx * 10.5f + dx * 5f).roundToInt(), (gy + ny * 10.5f + dy * 5f).roundToInt(),
        goldHi, 2,
    )
    layer.drawLine(
        (gx - nx * 4f - dx * 2f).roundToInt(), (gy - ny * 4f - dy * 2f).roundToInt(),
        (gx - nx * 9.5f - dx * 1.5f).roundToInt(), (gy - ny * 9.5f - dy * 1.5f).roundToInt(),
        goldMid, 1,
    )
    layer.drawLine(
        (gx + nx * 4f - dx * 2f).roundToInt(), (gy + ny * 4f - dy * 2f).roundToInt(),
        (gx + nx * 9.5f - dx * 1.5f).roundToInt(), (gy + ny * 9.5f - dy * 1.5f).roundToInt(),
        goldMid, 1,
    )

    // Central Crimson Shield + Gleaming Gold Power Coin Medallion
    layer.fillEllipse(gx, gy, 5.2f, 5.2f, guardShade)
    layer.fillEllipse(gx, gy, 4.2f, 4.2f, guardHi)
    layer.fillEllipse(gx, gy, 3.1f, 3.1f, goldMid)
    layer.fillEllipse(gx - 0.5f, gy - 0.5f, 1.8f, 1.8f, goldHi)
    layer.setPx(gx.roundToInt(), gy.roundToInt(), goldShade)

    // 3. Wrapped Grip & Crimson Pommel below the gripping fist
    drawOrientedHandle(layer, handX.toFloat(), handY.toFloat(), angleRad, 15.5f, 2.7f, guardMain, gripDark, guardHi)
    // Crisp dark rib lines on handle
    for (d in 4..10 step 3) {
        val hx = (handX - dx * d).roundToInt()
        val hy = (handY - dy * d).roundToInt()
        layer.drawLine((hx - nx * 2f).roundToInt(), (hy - ny * 2f).roundToInt(), (hx + nx * 2f).roundToInt(), (hy + ny * 2f).roundToInt(), ink, 1)
    }

    if (isAttacking) {
        drawPixelSlashSmear(layer, handX, handY, angleRad, 60f, glow, OPTION_B_WHITE_HI)
    }
}

private fun drawOrientedBlade(
    layer: OptionBPixelCanvas,
    baseX: Float,
    baseY: Float,
    angleRad: Float,
    length: Float,
    halfWidth: Float,
    hi: Int,
    mid: Int,
    shade: Int,
    offsetFromBase: Float = 6f,
) {
    val dx = cos(angleRad)
    val dy = sin(angleRad)
    val nx = -dy
    val ny = dx

    val startX = baseX + dx * offsetFromBase
    val startY = baseY + dy * offsetFromBase
    val shoulderLen = length * 0.78f
    val shX = baseX + dx * shoulderLen
    val shY = baseY + dy * shoulderLen
    val tipX = baseX + dx * length
    val tipY = baseY + dy * length

    // Bright bevel half (top/left edge)
    val leftXs = intArrayOf(
        startX.roundToInt(),
        (startX - nx * halfWidth).roundToInt(),
        (shX - nx * (halfWidth * 0.82f)).roundToInt(),
        tipX.roundToInt(),
    )
    val leftYs = intArrayOf(
        startY.roundToInt(),
        (startY - ny * halfWidth).roundToInt(),
        (shY - ny * (halfWidth * 0.82f)).roundToInt(),
        tipY.roundToInt(),
    )
    layer.fillPolygon(leftXs, leftYs, hi)

    // Mid steel bevel
    val midXs = intArrayOf(
        startX.roundToInt(),
        (startX + nx * (halfWidth * 0.45f)).roundToInt(),
        (shX + nx * (halfWidth * 0.40f)).roundToInt(),
        tipX.roundToInt(),
    )
    val midYs = intArrayOf(
        startY.roundToInt(),
        (startY + ny * (halfWidth * 0.45f)).roundToInt(),
        (shY + ny * (halfWidth * 0.40f)).roundToInt(),
        tipY.roundToInt(),
    )
    layer.fillPolygon(midXs, midYs, mid)

    // Shaded bevel edge (right/bottom edge)
    val rightXs = intArrayOf(
        (startX + nx * (halfWidth * 0.42f)).roundToInt(),
        (startX + nx * halfWidth).roundToInt(),
        (shX + nx * (halfWidth * 0.82f)).roundToInt(),
        tipX.roundToInt(),
    )
    val rightYs = intArrayOf(
        (startY + ny * (halfWidth * 0.42f)).roundToInt(),
        (startY + ny * halfWidth).roundToInt(),
        (shY + ny * (halfWidth * 0.82f)).roundToInt(),
        tipY.roundToInt(),
    )
    layer.fillPolygon(rightXs, rightYs, shade)
}

private fun drawCrossguard(
    layer: OptionBPixelCanvas,
    cx: Int,
    cy: Int,
    angleRad: Float,
    halfSpan: Float,
    thickness: Float,
    mainCol: Int,
    hiCol: Int,
    shadeCol: Int,
) {
    val dx = cos(angleRad)
    val dy = sin(angleRad)
    val nx = -dy
    val ny = dx
    layer.fillShadedCapsule(
        cx - nx * halfSpan, cy - ny * halfSpan,
        cx + nx * halfSpan, cy + ny * halfSpan,
        thickness,
        hiCol,
        mainCol,
        shadeCol,
    )
}

private fun drawOrientedHandle(
    layer: OptionBPixelCanvas,
    handX: Float,
    handY: Float,
    angleRad: Float,
    length: Float,
    radius: Float,
    pommelCol: Int,
    gripCol: Int,
    pommelHi: Int,
) {
    val dx = cos(angleRad)
    val dy = sin(angleRad)
    val endX = handX - dx * length
    val endY = handY - dy * length
    layer.fillCapsule(handX + dx * 4f, handY + dy * 4f, endX, endY, radius, gripCol)
    // Pommel cap
    layer.fillEllipse(endX, endY, radius + 1.3f, radius + 1.3f, pommelCol)
    layer.fillEllipse(endX - 0.5f, endY - 0.5f, radius * 0.55f, radius * 0.55f, pommelHi)
}

private fun drawPixelSlashSmear(
    layer: OptionBPixelCanvas,
    handX: Int,
    handY: Int,
    angleRad: Float,
    reach: Float,
    glowArgb: Int,
    coreArgb: Int,
) {
    // Bold 90s Capcom fighting-game curved energy slash arc!
    for (step in 0..14) {
        val a = angleRad - 0.78f + step * 0.085f
        val rOuter = reach * (0.82f + 0.14f * sin(step * 0.22f))
        val rInner = reach * 0.56f
        val ox = (handX + cos(a) * rOuter).roundToInt()
        val oy = (handY + sin(a) * rOuter).roundToInt()
        val ix = (handX + cos(a) * rInner).roundToInt()
        val iy = (handY + sin(a) * rInner).roundToInt()
        layer.drawLine(ix, iy, ox, oy, glowArgb, 2)
        if (step in 4..11) {
            layer.drawLine((ix + ox) / 2, (iy + oy) / 2, ox, oy, coreArgb, 1)
        }
    }
}
