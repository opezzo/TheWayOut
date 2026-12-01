package com.example.ui.hd2d

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.combat.CombatUnit
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Canonical villain archetypes for the **Option B — Classic 90s Arcade Chibi** 96×96 enemy
 * battle sprite and 64×64 Codex portrait renderer.
 */
enum class OptionBEnemyArchetype(
    val displayName: String,
    val isBossClass: Boolean,
) {
    LORD_ZEDD("Lord Zedd", true),
    GOLDAR("Goldar", true),
    PUTTY("Putty Patrol", false),
    TENGA("Tenga Warrior", false),
    MESOGOG("Mesogog", true),
    TYRANNODRONE("Tyrannodrone", false),
    KRYBOT("Krybot Trooper", false),
    GRUUMM("Emperor Gruumm", true),
    KELZAK("Kelzak Shinobi", false),
    PSYCHO("Psycho Ranger", true),
    ECLIPTOR("Commander Ecliptor", true),
    DRAKKON("Lord Drakkon", true),
    MORTO_MYSTIC("Underworld General", true),
    MACHINE_COG("Machine Empire Cog", false),
    KLANK_ORBUS("Klank & Orbus", true),
    ROYAL_MACHINE("Machine Royal", true),
    QUEEN_MACHINA("Queen Machina", true),
    KING_MONDO("King Mondo", true),
    TRAKEENA_INSECTOID("Trakeena & Swarm", true),
    VEXOR_MALAKOR("Prime Rift Warlord", true),
    KAIJU_COLOSSUS("Titan Colossus", true),
}

fun classifyOptionBEnemyArchetype(enemyKey: String, name: String): OptionBEnemyArchetype {
    val raw = "${enemyKey.lowercase()} ${name.lowercase()}"
    return when {
        "mondo" in raw -> OptionBEnemyArchetype.KING_MONDO
        "machina" in raw -> OptionBEnemyArchetype.QUEEN_MACHINA
        "gasket" in raw || "archerina" in raw || "sprocket" in raw -> OptionBEnemyArchetype.ROYAL_MACHINE
        "klank" in raw || "orbus" in raw -> OptionBEnemyArchetype.KLANK_ORBUS
        "cog" in raw || "shock_overseer" in raw || "overseer" in raw -> OptionBEnemyArchetype.MACHINE_COG
        "zedd" in raw -> OptionBEnemyArchetype.LORD_ZEDD
        "goldar" in raw -> OptionBEnemyArchetype.GOLDAR
        "putty" in raw || "z_putty" in raw -> OptionBEnemyArchetype.PUTTY
        "tenga" in raw || "tengu" in raw -> OptionBEnemyArchetype.TENGA
        "mesogog" in raw -> OptionBEnemyArchetype.MESOGOG
        "tyrannodrone" in raw || "zeltrax" in raw -> OptionBEnemyArchetype.TYRANNODRONE
        "krybot" in raw -> OptionBEnemyArchetype.KRYBOT
        "gruumm" in raw || "mora" in raw -> OptionBEnemyArchetype.GRUUMM
        "kelzak" in raw || "zurgane" in raw || "lothor" in raw -> OptionBEnemyArchetype.KELZAK
        "psycho" in raw -> OptionBEnemyArchetype.PSYCHO
        "ecliptor" in raw || "astronema" in raw || "specter" in raw || "darkonda" in raw -> OptionBEnemyArchetype.ECLIPTOR
        "drakkon" in raw -> OptionBEnemyArchetype.DRAKKON
        "trakeena" in raw || "villamax" in raw || "stingwinger" in raw -> OptionBEnemyArchetype.TRAKEENA_INSECTOID
        "vexor" in raw || "malakor" in raw || "dai" in raw || "camille" in raw || "rinshi" in raw -> OptionBEnemyArchetype.VEXOR_MALAKOR
        "morticon" in raw || "koragg" in raw || "hidiac" in raw || "octomus" in raw || "necrolai" in raw || "vile" in raw -> OptionBEnemyArchetype.MORTO_MYSTIC
        else -> OptionBEnemyArchetype.KAIJU_COLOSSUS
    }
}

/**
 * Renders **Option B — Classic 90s Arcade Chibi** 96×96 enemy battle sprites (facing LEFT toward
 * the player's Ranger squad!) and 64×64 villain portraits with heavy 2px ink-black outlines,
 * oversized expressive villain heads/helms, chunky fists/claws, and iconic pixel weapons.
 */
object OptionBEnemyRenderer {

    const val SPRITE_SIZE = 96
    const val PORTRAIT_SIZE = 64

    fun renderEnemyBattleCanvas(
        enemyKey: String,
        enemyName: String,
        primaryColor: Color,
        accentColor: Color,
        isBoss: Boolean,
        isHit: Boolean,
        isAttacking: Boolean,
        stepFrame: Int, // 0..3 quantized animation step
    ): OptionBPixelCanvas {
        val archetype = classifyOptionBEnemyArchetype(enemyKey, enemyName)
        val canvas = OptionBPixelCanvas(SPRITE_SIZE, SPRITE_SIZE)
        val layer = OptionBPixelCanvas(SPRITE_SIZE, SPRITE_SIZE)

        val bobY = when (stepFrame % 4) {
            1 -> -2
            3 -> 2
            else -> 0
        }
        val lungeX = if (isAttacking) -8 else 0

        val baseArgb = if (isHit) 0xFFFFF8E1.toInt() else primaryColor.toArgb()
        val hiArgb = if (isHit) 0xFFFFFFFF.toInt() else lightenArgb(baseArgb, 0.28f)
        val shadeArgb = if (isHit) 0xFFFFE082.toInt() else darkenArgb(baseArgb, 0.28f)
        val deepArgb = if (isHit) 0xFFFFB300.toInt() else darkenArgb(baseArgb, 0.52f)
        val accArgb = if (isHit) 0xFFFFFFFF.toInt() else accentColor.toArgb()

        // --- LAYER 1: Wings / Tattered Cape / Dorsal Spikes (behind villain body) ---
        layer.clear()
        when (archetype) {
            OptionBEnemyArchetype.GOLDAR -> {
                // Iconic Crimson-Gold Winged Warrior Pinions!
                val wingCol = if (isHit) OPTION_B_WHITE_HI else 0xFFB91C1C.toInt()
                layer.fillPolygon(
                    intArrayOf(52 + lungeX, 82 + lungeX, 90 + lungeX, 72 + lungeX, 58 + lungeX),
                    intArrayOf(46 + bobY, 22 + bobY, 44 + bobY, 64 + bobY, 60 + bobY),
                    wingCol,
                )
                layer.fillPolygon(
                    intArrayOf(52 + lungeX, 78 + lungeX, 83 + lungeX, 66 + lungeX),
                    intArrayOf(48 + bobY, 30 + bobY, 46 + bobY, 58 + bobY),
                    OPTION_B_GOLD_MID,
                )
            }
            OptionBEnemyArchetype.TENGA -> {
                // Raven-black feathered Tenga wings
                val feather = if (isHit) OPTION_B_WHITE_HI else 0xFF1F2430.toInt()
                layer.fillPolygon(
                    intArrayOf(48 + lungeX, 85 + lungeX, 91 + lungeX, 74 + lungeX, 56 + lungeX),
                    intArrayOf(48 + bobY, 26 + bobY, 48 + bobY, 66 + bobY, 62 + bobY),
                    feather,
                )
                layer.drawLine(56 + lungeX, 46 + bobY, 84 + lungeX, 34 + bobY, 0xFF475569.toInt(), 2)
            }
            OptionBEnemyArchetype.LORD_ZEDD, OptionBEnemyArchetype.GRUUMM, OptionBEnemyArchetype.MORTO_MYSTIC, OptionBEnemyArchetype.DRAKKON, OptionBEnemyArchetype.KING_MONDO, OptionBEnemyArchetype.VEXOR_MALAKOR -> {
                val capeCol = when {
                    isHit -> OPTION_B_WHITE_HI
                    archetype == OptionBEnemyArchetype.LORD_ZEDD -> 0xFF7F1D1D.toInt()
                    archetype == OptionBEnemyArchetype.DRAKKON -> 0xFF1E293B.toInt()
                    archetype == OptionBEnemyArchetype.KING_MONDO -> 0xFF92400E.toInt()
                    archetype == OptionBEnemyArchetype.VEXOR_MALAKOR -> 0xFF311042.toInt()
                    else -> 0xFF3B0764.toInt()
                }
                layer.fillPolygon(
                    intArrayOf(44 + lungeX, 66 + lungeX, 84 + lungeX, 74 + lungeX, 48 + lungeX),
                    intArrayOf(48 + bobY, 48 + bobY, 86 + bobY, 89 + bobY, 82 + bobY),
                    capeCol,
                )
            }
            OptionBEnemyArchetype.TRAKEENA_INSECTOID -> {
                val wingCol = if (isHit) OPTION_B_WHITE_HI else 0xFF047857.toInt()
                layer.fillPolygon(
                    intArrayOf(50 + lungeX, 84 + lungeX, 89 + lungeX, 68 + lungeX, 55 + lungeX),
                    intArrayOf(46 + bobY, 24 + bobY, 46 + bobY, 62 + bobY, 58 + bobY),
                    wingCol,
                )
            }
            else -> {}
        }
        canvas.blitWithOutline(layer, OPTION_B_INK_ARGB, outlineThickness = 1)

        // --- LAYER 2: Wide Villain Stance Legs & Armored Greaves/Boots ---
        layer.clear()
        val legMain = when {
            isHit -> OPTION_B_WHITE_HI
            archetype == OptionBEnemyArchetype.GOLDAR -> OPTION_B_GOLD_MID
            archetype == OptionBEnemyArchetype.LORD_ZEDD -> 0xFFB91C1C.toInt()
            archetype == OptionBEnemyArchetype.PUTTY -> 0xFF8D99AE.toInt()
            else -> shadeArgb
        }
        val bootCol = when {
            isHit -> OPTION_B_WHITE_HI
            archetype == OptionBEnemyArchetype.GOLDAR -> OPTION_B_GOLD_HI
            archetype == OptionBEnemyArchetype.LORD_ZEDD -> OPTION_B_SILVER_MID
            archetype == OptionBEnemyArchetype.DRAKKON -> OPTION_B_WHITE_MID
            else -> deepArgb
        }
        // Left planted villain leg + heavy greave boot
        layer.fillShadedCapsule(42f + lungeX, 65f + bobY, 34f + lungeX, 79f, 5.8f, hiArgb, legMain, deepArgb)
        layer.fillRoundRect(21 + lungeX, 77, 21, 14, 5, bootCol)
        layer.fillRect(22 + lungeX, 88, 19, 3, OPTION_B_INK_ARGB)
        // Right planted villain leg + heavy greave boot
        layer.fillShadedCapsule(56f + lungeX, 65f + bobY, 65f + lungeX, 79f, 5.8f, hiArgb, legMain, deepArgb)
        layer.fillRoundRect(55 + lungeX, 77, 21, 14, 5, bootCol)
        layer.fillRect(56 + lungeX, 88, 19, 3, OPTION_B_INK_ARGB)
        canvas.blitWithOutline(layer, OPTION_B_INK_ARGB, outlineThickness = 2)

        // --- LAYER 3: Chunky Armored Villain Torso & Shoulder Pauldrons ---
        layer.clear()
        val cx = 48 + lungeX
        val topY = 46 + bobY
        val torsoMain = when {
            isHit -> OPTION_B_WHITE_HI
            archetype == OptionBEnemyArchetype.GOLDAR -> OPTION_B_GOLD_MID
            archetype == OptionBEnemyArchetype.LORD_ZEDD -> 0xFFB91C1C.toInt()
            archetype == OptionBEnemyArchetype.PUTTY -> 0xFF94A3B8.toInt()
            archetype == OptionBEnemyArchetype.DRAKKON -> OPTION_B_WHITE_MID
            else -> baseArgb
        }
        // Bulky villain chest + broad armored pauldrons
        layer.fillPolygon(
            intArrayOf(cx - 17, cx + 17, cx + 12, cx - 12),
            intArrayOf(topY + 2, topY + 2, topY + 22, topY + 22),
            torsoMain,
        )
        layer.fillShadedDome(cx - 16f, topY + 5f, 8.2f, 6.8f, hiArgb, if (isBoss) accArgb else torsoMain, shadeArgb, deepArgb)
        layer.fillShadedDome(cx + 16f, topY + 5f, 8.2f, 6.8f, hiArgb, if (isBoss) accArgb else torsoMain, shadeArgb, deepArgb)

        // Signature Villain Chest Emblem
        when (archetype) {
            OptionBEnemyArchetype.LORD_ZEDD -> {
                // Iconic Chrome Ribcage Armor Plates over Exposed Crimson Suit!
                for (r in 0..2) {
                    val ry = topY + 5 + r * 5
                    layer.fillCapsule(cx - 12f, ry.toFloat(), cx + 12f, ry.toFloat(), 1.8f, OPTION_B_SILVER_HI)
                    layer.drawLine(cx - 11, ry + 1, cx + 11, ry + 1, OPTION_B_SILVER_SHADE, 1)
                }
                layer.fillRect(cx - 2, topY + 4, 4, 15, OPTION_B_SILVER_HI)
            }
            OptionBEnemyArchetype.GOLDAR -> {
                layer.fillPolygon(
                    intArrayOf(cx - 14, cx + 14, cx + 9, cx, cx - 9),
                    intArrayOf(topY + 3, topY + 3, topY + 13, topY + 18, topY + 13),
                    0xFF1D4ED8.toInt(),
                )
                layer.fillDiamond(cx, topY + 10, 5, 5, RangerCrimson.toArgb())
            }
            OptionBEnemyArchetype.PUTTY -> {
                // Z-Putty iconic glowing Z chest emblem!
                layer.drawLine(cx - 6, topY + 6, cx + 6, topY + 6, OPTION_B_INK_ARGB, 3)
                layer.drawLine(cx + 6, topY + 6, cx - 6, topY + 16, OPTION_B_INK_ARGB, 3)
                layer.drawLine(cx - 6, topY + 16, cx + 6, topY + 16, OPTION_B_INK_ARGB, 3)
                layer.drawLine(cx - 5, topY + 7, cx + 5, topY + 7, OPTION_B_SILVER_HI, 1)
                layer.drawLine(cx + 5, topY + 7, cx - 5, topY + 15, OPTION_B_SILVER_HI, 1)
            }
            OptionBEnemyArchetype.DRAKKON -> {
                // Shattered Gold-Emerald Dragon Shield Harness
                layer.fillPolygon(
                    intArrayOf(cx - 16, cx + 16, cx + 11, cx, cx - 11),
                    intArrayOf(topY + 2, topY + 2, topY + 12, topY + 18, topY + 12),
                    OPTION_B_GOLD_MID,
                )
                layer.fillDiamond(cx, topY + 9, 4, 4, DragonEmerald.toArgb())
            }
            OptionBEnemyArchetype.MACHINE_COG, OptionBEnemyArchetype.KLANK_ORBUS -> {
                // Exposed Brass Gear & Hydraulic Piston Chest
                layer.fillEllipse(cx.toFloat(), topY + 10f, 6.5f, 6.5f, OPTION_B_GOLD_MID)
                layer.fillEllipse(cx.toFloat(), topY + 10f, 3.2f, 3.2f, OPTION_B_CYAN_MID)
            }
            OptionBEnemyArchetype.KING_MONDO, OptionBEnemyArchetype.QUEEN_MACHINA, OptionBEnemyArchetype.ROYAL_MACHINE -> {
                // Regal Brass Chest Plate + Glowing Sovereign Ruby/Gear Core
                layer.fillPolygon(
                    intArrayOf(cx - 14, cx + 14, cx + 10, cx, cx - 10),
                    intArrayOf(topY + 3, topY + 3, topY + 14, topY + 19, topY + 14),
                    OPTION_B_GOLD_MID,
                )
                layer.fillDiamond(cx, topY + 10, 4, 4, RangerCrimson.toArgb())
            }
            else -> {
                layer.fillDiamond(cx, topY + 10, 6, 5, accArgb)
                layer.fillDiamond(cx, topY + 10, 3, 3, OPTION_B_GOLD_HI)
            }
        }
        canvas.blitWithOutline(layer, OPTION_B_INK_ARGB, outlineThickness = 1)

        // --- LAYER 4: Villain Weapon Arm & Detailed Option B Pixel Villain Weapon (facing LEFT!) ---
        val weaponHandX = (22 + lungeX + (if (isAttacking) -6 else 0)).coerceIn(12, 34)
        val weaponHandY = (54 + bobY + (if (isAttacking) 4 else 0)).coerceIn(42, 68)
        layer.clear()
        drawEnemyWeaponLayer(layer, archetype, weaponHandX, weaponHandY, accArgb, isAttacking, isHit)
        canvas.blitWithOutline(layer, OPTION_B_INK_ARGB, outlineThickness = 1)

        // Chunky Villain Gauntlet / Putty Boulder Fist on Left & Right
        layer.clear()
        val fistCol = when {
            isHit -> OPTION_B_WHITE_HI
            archetype == OptionBEnemyArchetype.PUTTY -> 0xFF64748B.toInt()
            archetype == OptionBEnemyArchetype.GOLDAR -> OPTION_B_GOLD_MID
            archetype == OptionBEnemyArchetype.LORD_ZEDD -> OPTION_B_SILVER_MID
            else -> baseArgb
        }
        layer.fillShadedDome(weaponHandX.toFloat(), weaponHandY.toFloat(), 7.5f, 7.0f, hiArgb, fistCol, shadeArgb, deepArgb)
        // Rear raised claw/guard fist on viewer-right
        val backFistX = 74 + lungeX
        val backFistY = 54 + bobY
        layer.fillShadedCapsule(cx + 14f, topY + 6f, backFistX.toFloat(), backFistY.toFloat(), 4.8f, hiArgb, torsoMain, deepArgb)
        layer.fillShadedDome(backFistX.toFloat(), backFistY.toFloat(), 7.8f, 7.2f, hiArgb, fistCol, shadeArgb, deepArgb)
        canvas.blitWithOutline(layer, OPTION_B_INK_ARGB, outlineThickness = 2)

        // --- LAYER 5: OVERSIZED EXPRESSIVE OPTION B VILLAIN HEAD / HELM (~48% height!) ---
        layer.clear()
        drawSculptedOptionBEnemyHead(
            layer = layer,
            cx = 46 + lungeX,
            cy = 27 + bobY,
            rx = 21.5f,
            ry = 20.5f,
            archetype = archetype,
            hiArgb = hiArgb,
            baseArgb = baseArgb,
            shadeArgb = shadeArgb,
            deepArgb = deepArgb,
            accArgb = accArgb,
            isHit = isHit,
        )
        canvas.blitWithOutline(layer, OPTION_B_INK_ARGB, outlineThickness = 2)

        return canvas
    }

    /** Crisp 64×64 zoomed Option B Enemy Codex Portrait matching the battle sprite 1-to-1! */
    fun renderEnemyPortraitCanvas(
        enemyKey: String,
        enemyName: String,
        accentColor: Color,
        discovered: Boolean = true,
    ): OptionBPixelCanvas {
        val archetype = classifyOptionBEnemyArchetype(enemyKey, enemyName)
        val canvas = OptionBPixelCanvas(PORTRAIT_SIZE, PORTRAIT_SIZE)
        val layer = OptionBPixelCanvas(PORTRAIT_SIZE, PORTRAIT_SIZE)
        val base = if (!discovered) 0xFF334155.toInt() else accentColor.toArgb()
        val hi = if (!discovered) 0xFF64748B.toInt() else lightenArgb(base, 0.28f)
        val shade = if (!discovered) 0xFF1E293B.toInt() else darkenArgb(base, 0.28f)
        val deep = if (!discovered) 0xFF0F172A.toInt() else darkenArgb(base, 0.52f)
        val acc = if (!discovered) 0xFF64748B.toInt() else OPTION_B_GOLD_MID

        drawSculptedOptionBEnemyHead(
            layer = layer,
            cx = 32,
            cy = 34,
            rx = 22.5f,
            ry = 21.5f,
            archetype = archetype,
            hiArgb = hi,
            baseArgb = base,
            shadeArgb = shade,
            deepArgb = deep,
            accArgb = acc,
            isHit = false,
        )
        canvas.blitWithOutline(layer, OPTION_B_INK_ARGB, outlineThickness = 2)
        return canvas
    }

    private fun drawEnemyWeaponLayer(
        layer: OptionBPixelCanvas,
        archetype: OptionBEnemyArchetype,
        handX: Int,
        handY: Int,
        accArgb: Int,
        isAttacking: Boolean,
        isHit: Boolean,
    ) {
        val angle = if (isAttacking) -2.75f else -1.35f // facing LEFT toward Rangers!
        val dx = cos(angle)
        val dy = sin(angle)
        val nx = -dy
        val ny = dx

        when (archetype) {
            OptionBEnemyArchetype.LORD_ZEDD -> {
                // Iconic towering Chrome Z-Staff crackling with crimson lightning!
                val staffCol = if (isHit) OPTION_B_WHITE_HI else OPTION_B_SILVER_HI
                layer.fillShadedCapsule(handX - dx * 16f, handY - dy * 16f, handX + dx * 40f, handY + dy * 40f, 2.5f, OPTION_B_WHITE_HI, staffCol, OPTION_B_SILVER_SHADE)
                val zx = (handX + dx * 41f).roundToInt()
                val zy = (handY + dy * 41f).roundToInt()
                // Bold Chrome Z-Head at top of staff
                layer.drawLine(zx - 8, zy - 8, zx + 8, zy - 8, staffCol, 3)
                layer.drawLine(zx + 7, zy - 8, zx - 7, zy + 5, staffCol, 3)
                layer.drawLine(zx - 8, zy + 5, zx + 8, zy + 5, staffCol, 3)
                if (isAttacking) {
                    layer.drawLine(zx - 10, zy - 4, zx - 22, zy + 10, RangerCrimson.toArgb(), 3)
                    layer.drawLine(zx - 10, zy - 4, zx - 20, zy + 8, OPTION_B_GOLD_HI, 1)
                }
            }
            OptionBEnemyArchetype.PUTTY -> {
                // Oversized Rocky Clay Boulder-Club Arm!
                layer.fillShadedDome(handX - 5f, handY - 3f, 10.5f, 9.5f, 0xFFCBD5E1.toInt(), 0xFF94A3B8.toInt(), 0xFF64748B.toInt(), 0xFF334155.toInt())
                layer.drawLine(handX - 11, handY - 4, handX - 4, handY + 2, OPTION_B_INK_ARGB, 1)
            }
            OptionBEnemyArchetype.GOLDAR -> {
                // Colossal Golden Broadsword
                layer.fillShadedCapsule(handX.toFloat(), handY.toFloat(), handX + dx * 46f, handY + dy * 46f, 4.2f, OPTION_B_GOLD_HI, OPTION_B_GOLD_MID, OPTION_B_GOLD_SHADE)
                layer.fillShadedCapsule(handX + dx * 6f - nx * 9f, handY + dy * 6f - ny * 9f, handX + dx * 6f + nx * 9f, handY + dy * 6f + ny * 9f, 3.0f, OPTION_B_GOLD_HI, RangerCrimson.toArgb(), OPTION_B_INK_ARGB)
            }
            OptionBEnemyArchetype.KRYBOT -> {
                // Troobian Cyber Plasma Rifle
                layer.fillShadedCapsule(handX + 4f, handY.toFloat(), handX - 18f, handY - 4f, 4.0f, OPTION_B_SILVER_HI, 0xFF334155.toInt(), OPTION_B_INK_ARGB)
                layer.fillEllipse(handX - 19f, handY - 4f, 3.2f, 3.2f, OPTION_B_CYAN_MID)
                if (isAttacking) {
                    layer.fillCapsule(handX - 19f, handY - 4f, 2f, handY - 6f, 2.8f, OPTION_B_CYAN_MID)
                    layer.drawLine(handX - 19, handY - 4, 2, handY - 6, OPTION_B_WHITE_HI, 1)
                }
            }
            OptionBEnemyArchetype.KING_MONDO -> {
                // Iconic Sword of Damocles Greatsword!
                layer.fillShadedCapsule(handX.toFloat(), handY.toFloat(), handX + dx * 48f, handY + dy * 48f, 4.4f, OPTION_B_GOLD_HI, OPTION_B_SILVER_HI, OPTION_B_GOLD_SHADE)
                layer.fillShadedCapsule(handX + dx * 8f - nx * 10f, handY + dy * 8f - ny * 10f, handX + dx * 8f + nx * 10f, handY + dy * 8f + ny * 10f, 3.0f, OPTION_B_GOLD_HI, OPTION_B_GOLD_MID, OPTION_B_INK_ARGB)
            }
            OptionBEnemyArchetype.MACHINE_COG, OptionBEnemyArchetype.KLANK_ORBUS, OptionBEnemyArchetype.ROYAL_MACHINE, OptionBEnemyArchetype.QUEEN_MACHINA -> {
                // Machine Empire Electro-Spear / Gear Halberd
                layer.fillShadedCapsule(handX.toFloat(), handY.toFloat(), handX + dx * 42f, handY + dy * 42f, 3.2f, OPTION_B_GOLD_HI, 0xFFB45309.toInt(), OPTION_B_INK_ARGB)
                val tipX = (handX + dx * 42f).roundToInt()
                val tipY = (handY + dy * 42f).roundToInt()
                layer.fillDiamond(tipX, tipY, 5, 5, if (isAttacking) OPTION_B_CYAN_MID else OPTION_B_GOLD_HI)
            }
            else -> {
                // Jagged Dark Arcade Villain Blade / Halberd
                layer.fillShadedCapsule(handX.toFloat(), handY.toFloat(), handX + dx * 44f, handY + dy * 44f, 3.8f, OPTION_B_SILVER_HI, accArgb, OPTION_B_SILVER_DEEP)
                if (isAttacking) {
                    layer.drawLine(handX, handY, (handX + dx * 48f).roundToInt(), (handY + dy * 48f).roundToInt(), OPTION_B_GOLD_HI, 2)
                }
            }
        }
    }

    private fun drawSculptedOptionBEnemyHead(
        layer: OptionBPixelCanvas,
        cx: Int,
        cy: Int,
        rx: Float,
        ry: Float,
        archetype: OptionBEnemyArchetype,
        hiArgb: Int,
        baseArgb: Int,
        shadeArgb: Int,
        deepArgb: Int,
        accArgb: Int,
        isHit: Boolean,
    ) {
        val sx = rx / 21.5f
        val sy = ry / 20.5f
        fun ox(dx: Float): Int = (cx + dx * sx).roundToInt()
        fun oy(dy: Float): Int = (cy + dy * sy).roundToInt()

        when (archetype) {
            OptionBEnemyArchetype.LORD_ZEDD -> {
                // Iconic Exposed Crimson Cranium + Gleaming Chrome T-Visor Skull Mask + Glowing Red Eyes!
                layer.fillShadedDome(cx.toFloat(), cy - 2f * sy, rx * 0.96f, ry * 0.94f, 0xFFEF4444.toInt(), 0xFFB91C1C.toInt(), 0xFF7F1D1D.toInt(), 0xFF450A0A.toInt(), lightDirX = -0.4f)
                // Exposed brain ridge creases on cranium top
                layer.drawLine(ox(-9f), oy(-14f), ox(-2f), oy(-9f), 0xFF450A0A.toInt(), 2)
                layer.drawLine(ox(3f), oy(-15f), ox(9f), oy(-9f), 0xFF450A0A.toInt(), 2)
                // Gleaming Metallic Chrome Visor Helmet Band + Cheek Guards
                layer.fillRoundRect(ox(-19f), oy(-6f), (38 * sx).roundToInt(), (13 * sy).roundToInt(), 4, OPTION_B_SILVER_HI)
                layer.fillRect(ox(-18f), oy(2f), (36 * sx).roundToInt(), (4 * sy).roundToInt(), OPTION_B_SILVER_SHADE)
                // Iconic Chrome Silver Mouth Grille & Chin Plate
                layer.fillPolygon(
                    intArrayOf(ox(-11f), ox(10f), ox(7f), ox(-8f)),
                    intArrayOf(oy(6f), oy(6f), oy(19f), oy(19f)),
                    OPTION_B_SILVER_MID,
                )
                for (i in -6..5 step 3) {
                    layer.drawLine(ox(i.toFloat()), oy(8f), ox(i.toFloat()), oy(17f), OPTION_B_INK_ARGB, 1)
                }
                // Blazing Glowing Crimson Visor Slit!
                layer.fillRoundRect(ox(-17f), oy(-3f), (31 * sx).roundToInt(), (6 * sy).roundToInt(), 2, OPTION_B_INK_ARGB)
                layer.fillRect(ox(-15f), oy(-1.5f), (26 * sx).roundToInt(), (3 * sy).roundToInt(), 0xFFFF1744.toInt())
                layer.fillRect(ox(-13f), oy(-1f), (12 * sx).roundToInt(), (1.5f * sy).roundToInt().coerceAtLeast(1), OPTION_B_GOLD_HI)
            }

            OptionBEnemyArchetype.GOLDAR -> {
                // Iconic Winged Golden Sphinx Helm + Blue Fanged Face + Glowing Crimson Eyes!
                // Giant Swept Golden Sphinx Crown & Side Cheek Flaps
                layer.fillPolygon(
                    intArrayOf(ox(-21f), ox(-14f), ox(0f), ox(14f), ox(21f), ox(18f), ox(-18f)),
                    intArrayOf(oy(14f), oy(-22f), oy(-16f), oy(-22f), oy(14f), oy(18f), oy(18f)),
                    if (isHit) OPTION_B_WHITE_HI else OPTION_B_GOLD_MID,
                )
                layer.fillDiamond(ox(-2f), oy(-13f), (4 * sx).roundToInt(), (5 * sy).roundToInt(), RangerCrimson.toArgb())
                // Blue Fierce Warrior Face Center
                layer.fillShadedDome(cx - 2f * sx, cy + 3f * sy, 13.5f * sx, 13.0f * sy, 0xFF60A5FA.toInt(), 0xFF2563EB.toInt(), 0xFF1E3A8A.toInt(), 0xFF172554.toInt(), lightDirX = -0.4f)
                // Angry Crimson Glowing Eyes + Snarling White Fanged Jaw
                layer.fillPolygon(intArrayOf(ox(-12f), ox(-4f), ox(-5f)), intArrayOf(oy(-2f), oy(1f), oy(4f)), 0xFFFF1744.toInt())
                layer.fillPolygon(intArrayOf(ox(6f), ox(-1f), ox(1f)), intArrayOf(oy(-2f), oy(1f), oy(4f)), 0xFFFF1744.toInt())
                layer.fillRoundRect(ox(-10f), oy(8f), (16 * sx).roundToInt(), (6 * sy).roundToInt(), 2, OPTION_B_INK_ARGB)
                for (tx in -8..4 step 4) {
                    layer.fillRect(ox(tx.toFloat()), oy(9f), 2, 3, OPTION_B_WHITE_HI)
                }
            }

            OptionBEnemyArchetype.PUTTY -> {
                // Lumpy Sculpted Grey Clay Putty Patrol Head with Fierce Hollow Black Eyes & Snarl!
                layer.fillShadedDome(cx.toFloat(), cy.toFloat(), rx * 0.96f, ry * 0.95f, 0xFFE2E8F0.toInt(), 0xFF94A3B8.toInt(), 0xFF64748B.toInt(), 0xFF334155.toInt(), lightDirX = -0.4f)
                // Clay brow folds
                layer.fillCapsule(ox(-14f).toFloat(), oy(-7f).toFloat(), ox(10f).toFloat(), oy(-6f).toFloat(), 2.5f * sx, 0xFF64748B.toInt())
                // Deep-set angry black Putty eyes with faint cyan glint
                layer.fillEllipse(ox(-9f).toFloat(), oy(-1f).toFloat(), 4.5f * sx, 3.2f * sy, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(4f).toFloat(), oy(-1f).toFloat(), 4.5f * sx, 3.2f * sy, OPTION_B_INK_ARGB)
                layer.setPx(ox(-10f), oy(-2f), OPTION_B_WHITE_HI)
                layer.setPx(ox(3f), oy(-2f), OPTION_B_WHITE_HI)
                // Sculpted clay mouth snarl
                layer.fillRoundRect(ox(-10f), oy(7f), (16 * sx).roundToInt(), (5 * sy).roundToInt(), 2, OPTION_B_INK_ARGB)
                layer.drawLine(ox(-8f), oy(9f), ox(4f), oy(9f), 0xFF94A3B8.toInt(), 1)
            }

            OptionBEnemyArchetype.TENGA -> {
                // Raven-Black Feathered Head + Sharp Curved Golden Beak + Glowing Amber Eyes!
                layer.fillShadedDome(cx.toFloat(), cy.toFloat(), rx * 0.95f, ry * 0.92f, 0xFF475569.toInt(), 0xFF1E293B.toInt(), 0xFF0F172A.toInt(), OPTION_B_INK_ARGB, lightDirX = -0.4f)
                // Sharp Hooked Gold Bird Beak pointing left!
                layer.fillPolygon(
                    intArrayOf(ox(-24f), ox(-8f), ox(-4f), ox(-14f)),
                    intArrayOf(oy(5f), oy(-2f), oy(10f), oy(13f)),
                    OPTION_B_GOLD_MID,
                )
                layer.drawLine(ox(-22f), oy(5f), ox(-9f), oy(0f), OPTION_B_GOLD_HI, 2)
                // Piercing Amber Eyes
                layer.fillEllipse(ox(-8f).toFloat(), oy(-4f).toFloat(), 3.6f * sx, 2.6f * sy, OPTION_B_GOLD_HI)
                layer.fillEllipse(ox(5f).toFloat(), oy(-4f).toFloat(), 3.6f * sx, 2.6f * sy, OPTION_B_GOLD_HI)
            }

            OptionBEnemyArchetype.MESOGOG, OptionBEnemyArchetype.TYRANNODRONE -> {
                // Scaly Mutant Dinosaur Cranium + Dorsal Horns + Glowing Amber Predator Eyes + Fangs!
                layer.fillPolygon(intArrayOf(ox(-6f), ox(-2f), ox(4f)), intArrayOf(oy(-15f), oy(-26f), oy(-16f)), OPTION_B_GOLD_MID)
                layer.fillPolygon(intArrayOf(ox(6f), ox(13f), ox(14f)), intArrayOf(oy(-14f), oy(-24f), oy(-10f)), OPTION_B_GOLD_MID)
                val dinoBase = if (archetype == OptionBEnemyArchetype.MESOGOG) 0xFF15803D.toInt() else baseArgb
                layer.fillShadedDome(cx.toFloat(), cy.toFloat(), rx, ry * 0.94f, lightenArgb(dinoBase, 0.25f), dinoBase, darkenArgb(dinoBase, 0.25f), darkenArgb(dinoBase, 0.5f), lightDirX = -0.4f)
                // Fierce amber dino eyes
                layer.fillEllipse(ox(-9f).toFloat(), oy(-3f).toFloat(), 4.2f * sx, 2.8f * sy, OPTION_B_GOLD_HI)
                layer.fillEllipse(ox(5f).toFloat(), oy(-3f).toFloat(), 4.2f * sx, 2.8f * sy, OPTION_B_GOLD_HI)
                layer.setPx(ox(-10f), oy(-3f), OPTION_B_INK_ARGB)
                layer.setPx(ox(4f), oy(-3f), OPTION_B_INK_ARGB)
                // Jagged toothy jaw
                layer.fillRoundRect(ox(-15f), oy(6f), (24 * sx).roundToInt(), (7 * sy).roundToInt(), 2, OPTION_B_INK_ARGB)
                for (tx in -13..6 step 4) {
                    layer.fillPolygon(intArrayOf(ox(tx.toFloat()), ox(tx + 2f), ox(tx + 1f)), intArrayOf(oy(6f), oy(6f), oy(11f)), OPTION_B_WHITE_HI)
                }
            }

            OptionBEnemyArchetype.MACHINE_COG -> {
                // Brass Clockwork Dome + Gear Teeth Ridge + Glowing Red/Cyan Cyclops Visor!
                layer.fillShadedDome(cx.toFloat(), cy.toFloat(), rx * 0.92f, ry * 0.94f, 0xFFFBBF24.toInt(), 0xFFB45309.toInt(), 0xFF78350F.toInt(), 0xFF451A03.toInt(), lightDirX = -0.4f)
                for (gx in -12..10 step 6) {
                    layer.fillRect(ox(gx.toFloat()), oy(-20f), 4, 4, OPTION_B_GOLD_HI)
                }
                layer.fillRoundRect(ox(-15f), oy(-4f), (28 * sx).roundToInt(), (8 * sy).roundToInt(), 3, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(-3f).toFloat(), oy(0f).toFloat(), 5.5f * sx, 3.2f * sy, if (baseArgb == 0xFF0EA5E9.toInt()) OPTION_B_CYAN_MID else 0xFFFF1744.toInt())
                layer.fillRoundRect(ox(-10f), oy(7f), (18 * sx).roundToInt(), (7 * sy).roundToInt(), 2, OPTION_B_SILVER_MID)
            }

            OptionBEnemyArchetype.KLANK_ORBUS -> {
                // Conical Bronze Head + Dual Teal Lenses + Spinning Gear Collar
                layer.fillPolygon(
                    intArrayOf(ox(-2f), ox(16f), ox(-18f)),
                    intArrayOf(oy(-23f), oy(6f), oy(6f)),
                    0xFFD97706.toInt(),
                )
                layer.fillShadedDome(cx.toFloat(), cy + 3f * sy, rx * 0.88f, ry * 0.78f, 0xFFFCD34D.toInt(), 0xFFB45309.toInt(), 0xFF78350F.toInt(), 0xFF451A03.toInt(), lightDirX = -0.4f)
                layer.fillEllipse(ox(-9f).toFloat(), oy(0f).toFloat(), 4.2f * sx, 3.5f * sy, OPTION_B_CYAN_MID)
                layer.fillEllipse(ox(4f).toFloat(), oy(0f).toFloat(), 4.2f * sx, 3.5f * sy, OPTION_B_CYAN_MID)
            }

            OptionBEnemyArchetype.KING_MONDO, OptionBEnemyArchetype.QUEEN_MACHINA, OptionBEnemyArchetype.ROYAL_MACHINE -> {
                // Jagged Machine Empire Crown + Regal Visored Mask + Metallic Grille Jaw!
                val crownCol = if (archetype == OptionBEnemyArchetype.QUEEN_MACHINA) RangerCrimson.toArgb() else OPTION_B_GOLD_HI
                layer.fillPolygon(intArrayOf(ox(-16f), ox(-13f), ox(-7f)), intArrayOf(oy(-12f), oy(-25f), oy(-15f)), crownCol)
                layer.fillPolygon(intArrayOf(ox(-5f), ox(0f), ox(5f)), intArrayOf(oy(-15f), oy(-26f), oy(-15f)), crownCol)
                layer.fillPolygon(intArrayOf(ox(7f), ox(13f), ox(16f)), intArrayOf(oy(-15f), oy(-25f), oy(-12f)), crownCol)
                val helmCol = when (archetype) {
                    OptionBEnemyArchetype.QUEEN_MACHINA -> 0xFF9D174D.toInt()
                    OptionBEnemyArchetype.ROYAL_MACHINE -> baseArgb
                    else -> 0xFFB45309.toInt()
                }
                layer.fillShadedDome(cx.toFloat(), cy.toFloat(), rx * 0.96f, ry * 0.94f, lightenArgb(helmCol, 0.25f), helmCol, darkenArgb(helmCol, 0.28f), darkenArgb(helmCol, 0.52f), lightDirX = -0.4f)
                layer.fillRoundRect(ox(-16f), oy(-4f), (30 * sx).roundToInt(), (6 * sy).roundToInt(), 2, OPTION_B_INK_ARGB)
                layer.fillRect(ox(-13f), oy(-2f), (10 * sx).roundToInt(), (2.5f * sy).roundToInt().coerceAtLeast(1), 0xFFFF1744.toInt())
                layer.fillRect(ox(2f), oy(-2f), (10 * sx).roundToInt(), (2.5f * sy).roundToInt().coerceAtLeast(1), 0xFFFF1744.toInt())
                layer.fillRoundRect(ox(-11f), oy(7f), (20 * sx).roundToInt(), (8 * sy).roundToInt(), 2, OPTION_B_SILVER_HI)
                for (tx in -8..6 step 4) {
                    layer.drawLine(ox(tx.toFloat()), oy(7f), ox(tx.toFloat()), oy(15f), OPTION_B_INK_ARGB, 1)
                }
            }

            OptionBEnemyArchetype.TRAKEENA_INSECTOID -> {
                // Emerald/Gold Insectoid Crest + Swept Antennae + Glowing Optic Lenses
                layer.drawLine(ox(-6f), oy(-14f), ox(-16f), oy(-25f), OPTION_B_GOLD_HI, 2)
                layer.drawLine(ox(6f), oy(-14f), ox(16f), oy(-25f), OPTION_B_GOLD_HI, 2)
                layer.fillShadedDome(cx.toFloat(), cy.toFloat(), rx * 0.94f, ry * 0.94f, hiArgb, baseArgb, shadeArgb, deepArgb, lightDirX = -0.4f)
                layer.fillEllipse(ox(-9f).toFloat(), oy(-2f).toFloat(), 4.8f * sx, 3.2f * sy, 0xFFF43F5E.toInt())
                layer.fillEllipse(ox(5f).toFloat(), oy(-2f).toFloat(), 4.8f * sx, 3.2f * sy, 0xFFF43F5E.toInt())
                layer.fillPolygon(intArrayOf(ox(-8f), ox(6f), ox(0f)), intArrayOf(oy(8f), oy(8f), oy(17f)), OPTION_B_GOLD_MID)
            }

            else -> {
                // Armored Villain / Psycho / Drakkon / Gruumm / Ecliptor / Krybot / Kelzak / Vexor Option B Sculpted Helm!
                if (archetype == OptionBEnemyArchetype.GRUUMM || archetype == OptionBEnemyArchetype.MORTO_MYSTIC || archetype == OptionBEnemyArchetype.DRAKKON || archetype == OptionBEnemyArchetype.KAIJU_COLOSSUS || archetype == OptionBEnemyArchetype.VEXOR_MALAKOR) {
                    val hornCol = if (archetype == OptionBEnemyArchetype.DRAKKON) OPTION_B_GOLD_HI else accArgb
                    layer.fillPolygon(intArrayOf(ox(-14f), ox(-20f), ox(-7f)), intArrayOf(oy(-12f), oy(-25f), oy(-17f)), hornCol)
                    layer.fillPolygon(intArrayOf(ox(7f), ox(20f), ox(14f)), intArrayOf(oy(-17f), oy(-25f), oy(-12f)), hornCol)
                }
                layer.fillShadedDome(cx.toFloat(), cy.toFloat(), rx, ry * 0.95f, hiArgb, baseArgb, shadeArgb, deepArgb, lightDirX = -0.4f)
                // Menacing Angular Villain Visor with Glowing Arcade Highlight!
                val visorGlow = when (archetype) {
                    OptionBEnemyArchetype.KRYBOT, OptionBEnemyArchetype.ECLIPTOR -> OPTION_B_CYAN_MID
                    OptionBEnemyArchetype.DRAKKON -> DragonEmerald.toArgb()
                    OptionBEnemyArchetype.VEXOR_MALAKOR -> ShadowViolet.toArgb()
                    else -> 0xFFFF1744.toInt()
                }
                layer.fillPolygon(
                    intArrayOf(ox(-18f), ox(-5f), ox(12f), ox(14f), ox(10f), ox(-6f), ox(-17f)),
                    intArrayOf(oy(-3f), oy(1f), oy(-3f), oy(3f), oy(8f), oy(9f), oy(4f)),
                    OPTION_B_INK_ARGB,
                )
                // Glowing arcade eyes / visor slash facing left!
                layer.fillPolygon(
                    intArrayOf(ox(-15f), ox(-7f), ox(-8f), ox(-14f)),
                    intArrayOf(oy(-1f), oy(1f), oy(5f), oy(3f)),
                    visorGlow,
                )
                layer.fillPolygon(
                    intArrayOf(ox(1f), ox(10f), ox(9f), ox(2f)),
                    intArrayOf(oy(1f), oy(-1f), oy(4f), oy(5f)),
                    visorGlow,
                )
                layer.drawLine(ox(-13f), oy(0f), ox(-9f), oy(3f), OPTION_B_WHITE_HI, 1)
                // Armored metallic jaw / chin guard
                layer.fillPolygon(
                    intArrayOf(ox(-12f), ox(8f), ox(5f), ox(-9f)),
                    intArrayOf(oy(10f), oy(10f), oy(18f), oy(18f)),
                    OPTION_B_SILVER_MID,
                )
                layer.drawLine(ox(-8f), oy(14f), ox(4f), oy(14f), OPTION_B_INK_ARGB, 1)
            }
        }
    }

    private fun lightenArgb(argb: Int, factor: Float): Int {
        val r = ((argb ushr 16) and 0xFF)
        val g = ((argb ushr 8) and 0xFF)
        val b = (argb and 0xFF)
        val nr = (r + ((255 - r) * factor)).roundToInt().coerceIn(0, 255)
        val ng = (g + ((255 - g) * factor)).roundToInt().coerceIn(0, 255)
        val nb = (b + ((255 - b) * factor)).roundToInt().coerceIn(0, 255)
        return (0xFF shl 24) or (nr shl 16) or (ng shl 8) or nb
    }

    private fun darkenArgb(argb: Int, factor: Float): Int {
        val r = ((argb ushr 16) and 0xFF)
        val g = ((argb ushr 8) and 0xFF)
        val b = (argb and 0xFF)
        val nr = (r * (1f - factor)).roundToInt().coerceIn(0, 255)
        val ng = (g * (1f - factor)).roundToInt().coerceIn(0, 255)
        val nb = (b * (1f - factor)).roundToInt().coerceIn(0, 255)
        return (0xFF shl 24) or (nr shl 16) or (ng shl 8) or nb
    }
}
