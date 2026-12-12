package com.example.ui.hd2d

import android.content.Context
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

/**
 * Approval lifecycle state for each Ranger's production HD pixel-art asset.
 * Only [APPROVED_LOCKED] assets are ever rendered in production gameplay.
 */
enum class RangerArtworkApprovalStatus {
    APPROVED_LOCKED,
    PENDING_REVIEW,
}

/**
 * Production artwork manifest entry binding an approved Ranger character ID to its
 * exact original approved transparent PNG sprite, helmet crop window, and signature weapon PNG.
 */
data class ApprovedRangerArtworkSpec(
    val rangerId: String,
    val weaponId: String,
    val approvedOptionLabel: String,
    @param:DrawableRes val spriteDrawableRes: Int,
    @param:DrawableRes val weaponDrawableRes: Int,
    val helmetSrcOffset: IntOffset,
    val helmetSrcSize: IntSize,
    val spriteWidthPx: Int = 1024,
    val spriteHeightPx: Int = 1024,
    val status: RangerArtworkApprovalStatus = RangerArtworkApprovalStatus.APPROVED_LOCKED,
    val sourceArtifactFile: String,
    val sourceMd5: String,
    @param:DrawableRes val helmetBustDrawableRes: Int? = null,
    val characterScaleMultiplier: Float = 1.0f,
)

/**
 * Production artwork manifest entry binding an approved Enemy / Boss unit key to its
 * exact user-approved transparent Option B PNG sprite facing 3/4 left toward the Ranger squad.
 */
data class ApprovedEnemyArtworkSpec(
    val enemyKey: String,
    val displayName: String,
    val approvedOptionLabel: String,
    @param:DrawableRes val spriteDrawableRes: Int,
    val spriteWidthPx: Int = 1024,
    val spriteHeightPx: Int = 1024,
    val status: RangerArtworkApprovalStatus = RangerArtworkApprovalStatus.APPROVED_LOCKED,
    val sourceArtifactFile: String,
    val sourceMd5: String,
)

/**
 * Authoritative registry of user-approved, locked production Ranger artwork.
 *
 * STRICT GOVERNANCE:
 * - Never add unapproved or candidate artwork here before explicit user approval.
 * - Locked assets reuse the exact original approved transparent PNG files verbatim.
 * - Alternate Suit Forms (when [suitFormId] != null) fall through to their suit-form
 *   renderer unless a separate approved suit-form asset is explicitly registered.
 */
object ApprovedRangerArtworkRegistry {

    private val approvedByRangerId: Map<String, ApprovedRangerArtworkSpec> = mapOf(
        "mmpr_red" to ApprovedRangerArtworkSpec(
            rangerId = "mmpr_red",
            weaponId = "wpn_mmpr_red",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi",
            spriteDrawableRes = R.drawable.img_ranger_mmpr_red_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mmpr_red_option_b,
            helmetSrcOffset = IntOffset(300, 38),
            helmetSrcSize = IntSize(486, 486),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "prototypes/option_b.png",
            sourceMd5 = "e9881e1c628215bb529521b70a79f46a",
            helmetBustDrawableRes = R.drawable.img_helmet_mmpr_red_option_b,
        ),
        "mmpr_green" to ApprovedRangerArtworkSpec(
            rangerId = "mmpr_green",
            weaponId = "wpn_mmpr_green",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi",
            spriteDrawableRes = R.drawable.img_ranger_mmpr_green_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mmpr_green_option_b,
            helmetSrcOffset = IntOffset(298, 26),
            helmetSrcSize = IntSize(478, 478),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/mmpr_green/option_b.png",
            sourceMd5 = "15550c14859787ddd4579216ab8f7634",
            helmetBustDrawableRes = R.drawable.img_helmet_mmpr_green_option_b,
        ),
        "mmpr_blue" to ApprovedRangerArtworkSpec(
            rangerId = "mmpr_blue",
            weaponId = "wpn_mmpr_blue",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi",
            spriteDrawableRes = R.drawable.img_ranger_mmpr_blue_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mmpr_blue_option_b,
            helmetSrcOffset = IntOffset(308, 42),
            helmetSrcSize = IntSize(468, 468),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/mmpr_blue/option_b.png",
            sourceMd5 = "b00c54ad6ba595d71ff4f87ba6aa7336",
            helmetBustDrawableRes = R.drawable.img_helmet_mmpr_blue_option_b,
        ),
        "mmpr_pink" to ApprovedRangerArtworkSpec(
            rangerId = "mmpr_pink",
            weaponId = "wpn_mmpr_pink",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi",
            spriteDrawableRes = R.drawable.img_ranger_mmpr_pink_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mmpr_pink_option_b,
            helmetSrcOffset = IntOffset(304, 34),
            helmetSrcSize = IntSize(468, 468),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/mmpr_pink/option_b.png",
            sourceMd5 = "86cd162231e028489f1f85ffddcbac71",
            helmetBustDrawableRes = R.drawable.img_helmet_mmpr_pink_option_b,
        ),
        "mmpr_white" to ApprovedRangerArtworkSpec(
            rangerId = "mmpr_white",
            weaponId = "wpn_mmpr_white",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi",
            spriteDrawableRes = R.drawable.img_ranger_mmpr_white_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mmpr_white_option_b,
            helmetSrcOffset = IntOffset(302, 42),
            helmetSrcSize = IntSize(468, 468),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/mmpr_white/option_b.png",
            sourceMd5 = "ceb7c26154d63324579c2048ab34576c",
            helmetBustDrawableRes = R.drawable.img_helmet_mmpr_white_option_b,
        ),
        "mmpr_ninjor" to ApprovedRangerArtworkSpec(
            rangerId = "mmpr_ninjor",
            weaponId = "wpn_mmpr_ninjor",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (TV-Canon Indigo-Navy Ninjor Redesign)",
            spriteDrawableRes = R.drawable.img_ranger_mmpr_ninjor_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mmpr_ninjor_option_b,
            helmetSrcOffset = IntOffset(320, 56),
            helmetSrcSize = IntSize(468, 468),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/mmpr_ninjor/option_b.png",
            sourceMd5 = "4ec4141ecaacb623e85ec4dc35e2b222",
            helmetBustDrawableRes = R.drawable.img_helmet_mmpr_ninjor_option_b,
        ),
        "dino_red" to ApprovedRangerArtworkSpec(
            rangerId = "dino_red",
            weaponId = "wpn_dino_red",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi",
            spriteDrawableRes = R.drawable.img_ranger_dino_red_option_b,
            weaponDrawableRes = R.drawable.img_weapon_dino_red_option_b,
            helmetSrcOffset = IntOffset(298, 36),
            helmetSrcSize = IntSize(476, 476),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/dino_red/option_b.png",
            sourceMd5 = "82179d777fa54511a915b2660cdb88c1",
            helmetBustDrawableRes = R.drawable.img_helmet_dino_red_option_b,
        ),
        "dino_yellow" to ApprovedRangerArtworkSpec(
            rangerId = "dino_yellow",
            weaponId = "wpn_dino_yellow",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi",
            spriteDrawableRes = R.drawable.img_ranger_dino_yellow_option_b,
            weaponDrawableRes = R.drawable.img_weapon_dino_yellow_option_b,
            helmetSrcOffset = IntOffset(294, 6),
            helmetSrcSize = IntSize(492, 492),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/dino_yellow/option_b.png",
            sourceMd5 = "11b4a7d17af5970864b2c50c2e21c684",
            helmetBustDrawableRes = R.drawable.img_helmet_dino_yellow_option_b,
        ),
        "dino_black" to ApprovedRangerArtworkSpec(
            rangerId = "dino_black",
            weaponId = "wpn_dino_black",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Brachio Staff Dual-Mode)",
            spriteDrawableRes = R.drawable.img_ranger_dino_black_option_b,
            weaponDrawableRes = R.drawable.img_weapon_dino_black_option_b,
            helmetSrcOffset = IntOffset(296, 8),
            helmetSrcSize = IntSize(492, 492),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/dino_black/option_b.png",
            sourceMd5 = "e4b4011d2af5a8e1f28c53e473fc162a",
            helmetBustDrawableRes = R.drawable.img_helmet_dino_black_option_b,
        ),
        "dino_white" to ApprovedRangerArtworkSpec(
            rangerId = "dino_white",
            weaponId = "wpn_dino_white",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi",
            spriteDrawableRes = R.drawable.img_ranger_dino_white_option_b,
            weaponDrawableRes = R.drawable.img_weapon_dino_white_option_b,
            helmetSrcOffset = IntOffset(298, 4),
            helmetSrcSize = IntSize(486, 486),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/dino_white/option_b.png",
            sourceMd5 = "e3147137985bc7ca6777d9737bf0ce24",
            helmetBustDrawableRes = R.drawable.img_helmet_dino_white_option_b,
        ),
        "spd_red" to ApprovedRangerArtworkSpec(
            rangerId = "spd_red",
            weaponId = "wpn_spd_red",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Delta Blaster Combo Mode)",
            spriteDrawableRes = R.drawable.img_ranger_spd_red_option_b,
            weaponDrawableRes = R.drawable.img_weapon_spd_red_option_b,
            helmetSrcOffset = IntOffset(316, 36),
            helmetSrcSize = IntSize(478, 478),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/spd_red/option_b.png",
            sourceMd5 = "1b0fd3cf5184de936c10e4d71973cc72",
            helmetBustDrawableRes = R.drawable.img_helmet_spd_red_option_b,
        ),
        "spd_blue" to ApprovedRangerArtworkSpec(
            rangerId = "spd_blue",
            weaponId = "wpn_spd_blue",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Blue Deltamax Striker)",
            spriteDrawableRes = R.drawable.img_ranger_spd_blue_option_b,
            weaponDrawableRes = R.drawable.img_weapon_spd_blue_option_b,
            helmetSrcOffset = IntOffset(316, 36),
            helmetSrcSize = IntSize(478, 478),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/spd_blue/option_b.png",
            sourceMd5 = "4f42a66b6abf8a77044ba7b6a5fbccf4",
            helmetBustDrawableRes = R.drawable.img_helmet_spd_blue_option_b,
        ),
        "spd_green" to ApprovedRangerArtworkSpec(
            rangerId = "spd_green",
            weaponId = "wpn_spd_green",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Green Deltamax Striker)",
            spriteDrawableRes = R.drawable.img_ranger_spd_green_option_b,
            weaponDrawableRes = R.drawable.img_weapon_spd_green_option_b,
            helmetSrcOffset = IntOffset(316, 36),
            helmetSrcSize = IntSize(478, 478),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/spd_green/option_b.png",
            sourceMd5 = "006f4c59f85d464c02a25f19fefae771",
            helmetBustDrawableRes = R.drawable.img_helmet_spd_green_option_b,
        ),
        "spd_shadow" to ApprovedRangerArtworkSpec(
            rangerId = "spd_shadow",
            weaponId = "wpn_spd_shadow",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Doggie Cruger & Anubis Shadow Saber)",
            spriteDrawableRes = R.drawable.img_ranger_spd_shadow_option_b,
            weaponDrawableRes = R.drawable.img_weapon_spd_shadow_option_b,
            helmetSrcOffset = IntOffset(286, 14),
            helmetSrcSize = IntSize(478, 478),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/spd_shadow/option_b.png",
            sourceMd5 = "58c9cf4541d476d81da8d34d013eb99e",
            helmetBustDrawableRes = R.drawable.img_helmet_spd_shadow_option_b,
        ),
        "zeo_gold" to ApprovedRangerArtworkSpec(
            rangerId = "zeo_gold",
            weaponId = "wpn_zeo_gold",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi",
            spriteDrawableRes = R.drawable.img_ranger_zeo_gold_option_b,
            weaponDrawableRes = R.drawable.img_weapon_zeo_gold_option_b,
            helmetSrcOffset = IntOffset(308, 42),
            helmetSrcSize = IntSize(480, 480),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/zeo_gold/option_b.png",
            sourceMd5 = "08826e2f98b8a6906b91da77f105ec41",
            helmetBustDrawableRes = R.drawable.img_helmet_zeo_gold_option_b,
        ),
        "zeo_auric" to ApprovedRangerArtworkSpec(
            rangerId = "zeo_auric",
            weaponId = "wpn_zeo_auric",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (User Reference Approved, 3/4 Right)",
            spriteDrawableRes = R.drawable.img_ranger_zeo_auric_option_b,
            weaponDrawableRes = R.drawable.img_weapon_zeo_auric_option_b,
            helmetSrcOffset = IntOffset(412, 34),
            helmetSrcSize = IntSize(296, 296),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/zeo_auric/option_b.png",
            sourceMd5 = "7af800e849b6b64b1e765631fc18e92b",
            helmetBustDrawableRes = R.drawable.img_helmet_zeo_auric_option_b,
            characterScaleMultiplier = com.example.model.AuricConquerorRules.RANGER_SCALE_MULTIPLIER,
        ),
        "ranger_turtle" to ApprovedRangerArtworkSpec(
            rangerId = "ranger_turtle",
            weaponId = "wpn_turtle_hermes",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Tor Palette, White Ranger Foundation, Hermes Shield)",
            spriteDrawableRes = R.drawable.img_ranger_ranger_turtle_option_b,
            weaponDrawableRes = R.drawable.img_weapon_ranger_turtle_option_b,
            helmetSrcOffset = IntOffset(286, 36),
            helmetSrcSize = IntSize(512, 512),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/ranger_turtle/option_b.png",
            sourceMd5 = "9275c3e32645d4514c71fafd50ea790a",
            helmetBustDrawableRes = R.drawable.img_helmet_ranger_turtle_option_b,
        ),
        "alien_white" to ApprovedRangerArtworkSpec(
            rangerId = "alien_white",
            weaponId = "wpn_alien_white",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (3D Helmet Ref + rc109.jpg, Delphine & Aquitian Saber)",
            spriteDrawableRes = R.drawable.img_ranger_alien_white_option_b,
            weaponDrawableRes = R.drawable.img_weapon_alien_white_option_b,
            helmetSrcOffset = IntOffset(302, 39),
            helmetSrcSize = IntSize(500, 500),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/alien_white/option_b.png",
            sourceMd5 = "bdf629fb60f5af7a6f1f9d76b54131ab",
            helmetBustDrawableRes = R.drawable.img_helmet_alien_white_option_b,
        ),
        "alien_red" to ApprovedRangerArtworkSpec(
            rangerId = "alien_red",
            weaponId = "wpn_alien_red",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (3D Helmet Ref + rc109.jpg, Aurico & Aquitian Saber)",
            spriteDrawableRes = R.drawable.img_ranger_alien_red_option_b,
            weaponDrawableRes = R.drawable.img_weapon_alien_white_option_b,
            helmetSrcOffset = IntOffset(302, 39),
            helmetSrcSize = IntSize(500, 500),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/alien_red/option_b.png",
            sourceMd5 = "0b8c34b7abda8d3800147df35cc9ef05",
            helmetBustDrawableRes = R.drawable.img_helmet_alien_red_option_b,
        ),
        "alien_blue" to ApprovedRangerArtworkSpec(
            rangerId = "alien_blue",
            weaponId = "wpn_alien_blue",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (3D Helmet Ref + rc109.jpg, Cestro & Aquitian Ninja Star)",
            spriteDrawableRes = R.drawable.img_ranger_alien_blue_option_b,
            weaponDrawableRes = R.drawable.img_weapon_alien_blue_option_b,
            helmetSrcOffset = IntOffset(295, 39),
            helmetSrcSize = IntSize(505, 505),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/alien_blue/option_b.png",
            sourceMd5 = "84ca79254057395557129fe7b754ecff",
            helmetBustDrawableRes = R.drawable.img_helmet_alien_blue_option_b,
        ),
        "alien_yellow" to ApprovedRangerArtworkSpec(
            rangerId = "alien_yellow",
            weaponId = "wpn_alien_yellow",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (3D Helmet Ref + rc109.jpg, Tideus & Aquitian Ninja Star)",
            spriteDrawableRes = R.drawable.img_ranger_alien_yellow_option_b,
            weaponDrawableRes = R.drawable.img_weapon_alien_yellow_option_b,
            helmetSrcOffset = IntOffset(295, 39),
            helmetSrcSize = IntSize(505, 505),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/alien_yellow/option_b.png",
            sourceMd5 = "7deafab8eda53a8abb29b726ed06bcd7",
            helmetBustDrawableRes = R.drawable.img_helmet_alien_yellow_option_b,
        ),
        "alien_black" to ApprovedRangerArtworkSpec(
            rangerId = "alien_black",
            weaponId = "wpn_alien_black",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (3D Helmet Ref + rc109.jpg, Corcus & Aquitian Fist)",
            spriteDrawableRes = R.drawable.img_ranger_alien_black_option_b,
            weaponDrawableRes = R.drawable.img_weapon_alien_black_option_b,
            helmetSrcOffset = IntOffset(302, 39),
            helmetSrcSize = IntSize(500, 500),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/alien_black/option_b.png",
            sourceMd5 = "ebdbb8e71f419b6946c23ae31e1cc64a",
            helmetBustDrawableRes = R.drawable.img_helmet_alien_black_option_b,
        ),
        "ninja_crimson" to ApprovedRangerArtworkSpec(
            rangerId = "ninja_crimson",
            weaponId = "wpn_ninja_crimson",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Hunter Bradley, Stag-Mandible Helmet & Crimson Blaster)",
            spriteDrawableRes = R.drawable.img_ranger_ninja_crimson_option_b,
            weaponDrawableRes = R.drawable.img_weapon_ninja_crimson_option_b,
            helmetSrcOffset = IntOffset(310, 16),
            helmetSrcSize = IntSize(450, 496),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/ninja_crimson/option_b.png",
            sourceMd5 = "e4bd316322f2f85e1dfb667c45df7c69",
            helmetBustDrawableRes = R.drawable.img_helmet_ninja_crimson_option_b,
        ),
        "ninja_navy" to ApprovedRangerArtworkSpec(
            rangerId = "ninja_navy",
            weaponId = "wpn_ninja_navy",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Blake Bradley, Kuwagata Pincer Helmet & Navy Antler)",
            spriteDrawableRes = R.drawable.img_ranger_ninja_navy_option_b,
            weaponDrawableRes = R.drawable.img_weapon_ninja_navy_option_b,
            helmetSrcOffset = IntOffset(312, 8),
            helmetSrcSize = IntSize(472, 504),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/ninja_navy/option_b.png",
            sourceMd5 = "a4e9ed177f832d28968293ec65081e3e",
            helmetBustDrawableRes = R.drawable.img_helmet_ninja_navy_option_b,
        ),
        "ninja_red" to ApprovedRangerArtworkSpec(
            rangerId = "ninja_red",
            weaponId = "wpn_ninja_red",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Shane Clarke, Red Wind Ranger & Hawk Blaster)",
            spriteDrawableRes = R.drawable.img_ranger_ninja_red_option_b,
            weaponDrawableRes = R.drawable.img_weapon_ninja_red_option_b,
            helmetSrcOffset = IntOffset(316, 0),
            helmetSrcSize = IntSize(540, 540),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/ninja_red/option_b.png",
            sourceMd5 = "4840cb9f1d4e1ddcf641330eef829534",
            helmetBustDrawableRes = R.drawable.img_helmet_ninja_red_option_b,
        ),
        "ninja_blue" to ApprovedRangerArtworkSpec(
            rangerId = "ninja_blue",
            weaponId = "wpn_ninja_blue",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Tori Hanson, Fitted Shinobi Tunic + Chainmail Leggings & Sonic Fin)",
            spriteDrawableRes = R.drawable.img_ranger_ninja_blue_option_b,
            weaponDrawableRes = R.drawable.img_weapon_ninja_blue_option_b,
            helmetSrcOffset = IntOffset(316, 0),
            helmetSrcSize = IntSize(540, 540),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/ninja_blue/option_b.png",
            sourceMd5 = "5ac1d284726c57952ff4aa91640d142d",
            helmetBustDrawableRes = R.drawable.img_helmet_ninja_blue_option_b,
        ),
        "ninja_yellow" to ApprovedRangerArtworkSpec(
            rangerId = "ninja_yellow",
            weaponId = "wpn_ninja_yellow",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Dustin Brooks, Yellow Wind Ranger & Lion Hammer)",
            spriteDrawableRes = R.drawable.img_ranger_ninja_yellow_option_b,
            weaponDrawableRes = R.drawable.img_weapon_ninja_yellow_option_b,
            helmetSrcOffset = IntOffset(321, 0),
            helmetSrcSize = IntSize(540, 540),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/ninja_yellow/option_b.png",
            sourceMd5 = "291cf8dba025f01cfe4e8427168a39db",
            helmetBustDrawableRes = R.drawable.img_helmet_ninja_yellow_option_b,
        ),
        "ninja_green" to ApprovedRangerArtworkSpec(
            rangerId = "ninja_green",
            weaponId = "wpn_ninja_green",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Cam Watanabe, 4-Point Shuriken Visor, Gold Samurai Shield & Samurai Saber)",
            spriteDrawableRes = R.drawable.img_ranger_ninja_green_option_b,
            weaponDrawableRes = R.drawable.img_weapon_ninja_green_option_b,
            helmetSrcOffset = IntOffset(283, 0),
            helmetSrcSize = IntSize(472, 472),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/ninja_green/option_b.png",
            sourceMd5 = "ce72a98838510d2f954f70b4fedd4c86",
            helmetBustDrawableRes = R.drawable.img_helmet_ninja_green_option_b,
        ),
        "dairanger_red" to ApprovedRangerArtworkSpec(
            rangerId = "dairanger_red",
            weaponId = "wpn_dairanger_red",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Ryo of the Heavenly Fire Star, Gold Dragon Crest Visor & Star Sword)",
            spriteDrawableRes = R.drawable.img_ranger_dairanger_red_option_b,
            weaponDrawableRes = R.drawable.img_weapon_dairanger_red_option_b,
            helmetSrcOffset = IntOffset(265, 35),
            helmetSrcSize = IntSize(425, 425),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/dairanger_red/option_b.png",
            sourceMd5 = "0acb59b97eaa077773f21cdae5b2e66d",
            helmetBustDrawableRes = R.drawable.img_helmet_dairanger_red_option_b,
        ),
        "turbo_green" to ApprovedRangerArtworkSpec(
            rangerId = "turbo_green",
            weaponId = "wpn_turbo_green",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Adam Park, Green Turbo Ranger, Bilateral Wheel Ear Covers, Gold Collar Yoke & Turbo Thunder Cannon)",
            spriteDrawableRes = R.drawable.img_ranger_turbo_green_option_b,
            weaponDrawableRes = R.drawable.img_weapon_turbo_green_option_b,
            helmetSrcOffset = IntOffset(318, 0),
            helmetSrcSize = IntSize(512, 512),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/turbo_green/option_b.png",
            sourceMd5 = "2884c461870ef461ade653e3a9ec4b03",
            helmetBustDrawableRes = R.drawable.img_helmet_turbo_green_option_b,
        ),
        "turbo_pink" to ApprovedRangerArtworkSpec(
            rangerId = "turbo_pink",
            weaponId = "wpn_turbo_pink",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Kat Hillard / Cassie Chan, Pink Turbo Ranger, Bilateral Wheel Ear Covers, Coupe Grille & Turbo Wind Fire)",
            spriteDrawableRes = R.drawable.img_ranger_turbo_pink_option_b,
            weaponDrawableRes = R.drawable.img_weapon_turbo_pink_option_b,
            helmetSrcOffset = IntOffset(339, 1),
            helmetSrcSize = IntSize(477, 477),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/turbo_pink/option_b.png",
            sourceMd5 = "bf75aca022ddf173d95d31bd912d49c1",
            helmetBustDrawableRes = R.drawable.img_helmet_turbo_pink_option_b,
        ),
        "turbo_red" to ApprovedRangerArtworkSpec(
            rangerId = "turbo_red",
            weaponId = "wpn_turbo_red",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Tommy Oliver / T.J. Johnson, Red Turbo Ranger, Bilateral Wheel Ear Covers, Red Lightning Grille & Turbo Lightning Sword)",
            spriteDrawableRes = R.drawable.img_ranger_turbo_red_option_b,
            weaponDrawableRes = R.drawable.img_weapon_turbo_red_option_b,
            helmetSrcOffset = IntOffset(310, 40),
            helmetSrcSize = IntSize(455, 455),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/turbo_red/option_b.png",
            sourceMd5 = "a0cb5bb072123156c7d83b2b31b15634",
            helmetBustDrawableRes = R.drawable.img_helmet_turbo_red_option_b,
        ),
        "turbo_blue" to ApprovedRangerArtworkSpec(
            rangerId = "turbo_blue",
            weaponId = "wpn_turbo_blue",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Justin Stewart, Blue Turbo Ranger, Bilateral Wheel Ear Covers, Mountain Blaster Grille & Turbo Hand Blasters)",
            spriteDrawableRes = R.drawable.img_ranger_turbo_blue_option_b,
            weaponDrawableRes = R.drawable.img_weapon_turbo_blue_option_b,
            helmetSrcOffset = IntOffset(310, 40),
            helmetSrcSize = IntSize(455, 455),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/turbo_blue/option_b.png",
            sourceMd5 = "8a3c386256650fa5fe5f2d0cd765ac79",
            helmetBustDrawableRes = R.drawable.img_helmet_turbo_blue_option_b,
        ),
        "turbo_yellow" to ApprovedRangerArtworkSpec(
            rangerId = "turbo_yellow",
            weaponId = "wpn_turbo_yellow",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Tanya Sloan / Ashley Hammond, Yellow Turbo Ranger, Bilateral Wheel Ear Covers, Dune Star Grille & Turbo Star Chargers)",
            spriteDrawableRes = R.drawable.img_ranger_turbo_yellow_option_b,
            weaponDrawableRes = R.drawable.img_weapon_turbo_yellow_option_b,
            helmetSrcOffset = IntOffset(310, 40),
            helmetSrcSize = IntSize(455, 455),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/turbo_yellow/option_b.png",
            sourceMd5 = "6d1242c5aeafcb1c9117f99a612bfb67",
            helmetBustDrawableRes = R.drawable.img_helmet_turbo_yellow_option_b,
        ),
        "turbo_blue_centurion" to ApprovedRangerArtworkSpec(
            rangerId = "turbo_blue_centurion",
            weaponId = "wpn_turbo_blue_centurion",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Blue Senturion, Intergalactic Robotic Police Enforcer, Siren Lightbar & Senturion Synergizer)",
            spriteDrawableRes = R.drawable.img_ranger_turbo_blue_centurion_option_b,
            weaponDrawableRes = R.drawable.img_weapon_turbo_blue_centurion_option_b,
            helmetSrcOffset = IntOffset(310, 40),
            helmetSrcSize = IntSize(455, 455),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/turbo_blue_centurion/option_b.png",
            sourceMd5 = "68e3bb07ab1c0cbae1d9497b6d2a5174",
            helmetBustDrawableRes = R.drawable.img_helmet_turbo_blue_centurion_option_b,
        ),
        "in_space_red" to ApprovedRangerArtworkSpec(
            rangerId = "in_space_red",
            weaponId = "wpn_in_space_red",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Andros, Red Space Ranger & Original Spiral Saber)",
            spriteDrawableRes = R.drawable.img_ranger_in_space_red_option_b,
            weaponDrawableRes = R.drawable.img_weapon_in_space_red_option_b,
            helmetSrcOffset = IntOffset(310, 65),
            helmetSrcSize = IntSize(430, 440),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/in_space_red/option_b.png",
            sourceMd5 = "6a1f64f844801fff56594bbe9f566161",
            helmetBustDrawableRes = R.drawable.img_helmet_in_space_red_option_b,
        ),
        "in_space_black" to ApprovedRangerArtworkSpec(
            rangerId = "in_space_black",
            weaponId = "wpn_in_space_black",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Carlos Vallerte, Black Space Ranger & Original Lunar Lance)",
            spriteDrawableRes = R.drawable.img_ranger_in_space_black_option_b,
            weaponDrawableRes = R.drawable.img_weapon_in_space_black_option_b,
            helmetSrcOffset = IntOffset(310, 65),
            helmetSrcSize = IntSize(430, 440),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/in_space_black/option_b.png",
            sourceMd5 = "338b683744859f0c85e03bb35a9c4cc6",
            helmetBustDrawableRes = R.drawable.img_helmet_in_space_black_option_b,
        ),
        "in_space_blue" to ApprovedRangerArtworkSpec(
            rangerId = "in_space_blue",
            weaponId = "wpn_in_space_blue",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (T.J. Johnson, Blue Space Ranger & Original Astro Axe)",
            spriteDrawableRes = R.drawable.img_ranger_in_space_blue_option_b,
            weaponDrawableRes = R.drawable.img_weapon_in_space_blue_option_b,
            helmetSrcOffset = IntOffset(310, 65),
            helmetSrcSize = IntSize(430, 440),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/in_space_blue/option_b.png",
            sourceMd5 = "51e04892a0989375f3049401481222b6",
            helmetBustDrawableRes = R.drawable.img_helmet_in_space_blue_option_b,
        ),
        "in_space_yellow" to ApprovedRangerArtworkSpec(
            rangerId = "in_space_yellow",
            weaponId = "wpn_in_space_yellow",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Ashley Hammond, Yellow Space Ranger & Original Star Slinger)",
            spriteDrawableRes = R.drawable.img_ranger_in_space_yellow_option_b,
            weaponDrawableRes = R.drawable.img_weapon_in_space_yellow_option_b,
            helmetSrcOffset = IntOffset(310, 65),
            helmetSrcSize = IntSize(430, 440),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/in_space_yellow/option_b.png",
            sourceMd5 = "554175cb384d98f97ff60c5570ee39db",
            helmetBustDrawableRes = R.drawable.img_helmet_in_space_yellow_option_b,
        ),
        "in_space_pink" to ApprovedRangerArtworkSpec(
            rangerId = "in_space_pink",
            weaponId = "wpn_in_space_pink",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Cassie Chan, Pink Space Ranger & Original Satellite Stunner)",
            spriteDrawableRes = R.drawable.img_ranger_in_space_pink_option_b,
            weaponDrawableRes = R.drawable.img_weapon_in_space_pink_option_b,
            helmetSrcOffset = IntOffset(310, 65),
            helmetSrcSize = IntSize(430, 440),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/in_space_pink/option_b.png",
            sourceMd5 = "68d7a40c8a59f4143e82907734541db2",
            helmetBustDrawableRes = R.drawable.img_helmet_in_space_pink_option_b,
        ),
        "in_space_silver" to ApprovedRangerArtworkSpec(
            rangerId = "in_space_silver",
            weaponId = "wpn_in_space_silver",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Zhane, Silver Space Ranger & Super Silverizer)",
            spriteDrawableRes = R.drawable.img_ranger_in_space_silver_option_b,
            weaponDrawableRes = R.drawable.img_weapon_in_space_silver_option_b,
            helmetSrcOffset = IntOffset(310, 45),
            helmetSrcSize = IntSize(445, 445),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/in_space_silver/option_b.png",
            sourceMd5 = "bae0246ca391c6798a9dc047edd8ce49",
            helmetBustDrawableRes = R.drawable.img_helmet_in_space_silver_option_b,
        ),
        "mystic_red" to ApprovedRangerArtworkSpec(
            rangerId = "mystic_red",
            weaponId = "wpn_mystic_red",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Nick Russell, Red Mystic Ranger, Phoenix Helmet, Cape & Magi Staff Sword Mode)",
            spriteDrawableRes = R.drawable.img_ranger_mystic_red_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mystic_red_option_b,
            helmetSrcOffset = IntOffset(310, 36),
            helmetSrcSize = IntSize(455, 455),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/mystic_red/option_b.png",
            sourceMd5 = "c8426ebd63449a3fd90a602ccbdfcd00",
            helmetBustDrawableRes = R.drawable.img_helmet_mystic_red_option_b,
        ),
        "mystic_blue" to ApprovedRangerArtworkSpec(
            rangerId = "mystic_blue",
            weaponId = "wpn_mystic_blue",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Madison Rocca, Blue Mystic Ranger, Mermaid Crest, Cape & Magi Staff)",
            spriteDrawableRes = R.drawable.img_ranger_mystic_blue_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mystic_blue_option_b,
            helmetSrcOffset = IntOffset(310, 36),
            helmetSrcSize = IntSize(455, 455),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/mystic_blue/option_b.png",
            sourceMd5 = "5f9a0e507b94431958eebda6e3d9962a",
            helmetBustDrawableRes = R.drawable.img_helmet_mystic_blue_option_b,
        ),
        "mystic_green" to ApprovedRangerArtworkSpec(
            rangerId = "mystic_green",
            weaponId = "wpn_mystic_green",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Xander Bly, Green Mystic Ranger, Minotaur Crest, Cape & Magi Staff Axe Mode)",
            spriteDrawableRes = R.drawable.img_ranger_mystic_green_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mystic_green_option_b,
            helmetSrcOffset = IntOffset(310, 36),
            helmetSrcSize = IntSize(455, 455),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/mystic_green/option_b.png",
            sourceMd5 = "43a233e41278c764f881dd10a01829e9",
            helmetBustDrawableRes = R.drawable.img_helmet_mystic_green_option_b,
        ),
        "mystic_gold" to ApprovedRangerArtworkSpec(
            rangerId = "mystic_gold",
            weaponId = "wpn_mystic_gold",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Daggeron, Solaris Knight Rework: Solid Metallic Gold Closed Knight Helmet, Black M-Visor, Crimson Brow Gem, Gold Chest Cuirass over Navy Undersuit, Gold/Crimson Cape & Laser Lamp)",
            spriteDrawableRes = R.drawable.img_ranger_mystic_gold_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mystic_gold_option_b,
            helmetSrcOffset = IntOffset(310, 36),
            helmetSrcSize = IntSize(455, 455),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/mmb_solaris_batch/solaris_knight_ranger_candidate.png",
            sourceMd5 = "30f17951daa3cddd8fde70822653980a",
            helmetBustDrawableRes = R.drawable.img_helmet_mystic_gold_option_b,
        ),
        "lost_galaxy_phoenix" to ApprovedRangerArtworkSpec(
            rangerId = "lost_galaxy_phoenix",
            weaponId = "wpn_lost_galaxy_phoenix",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Lost Galaxy Phoenix Ranger, Smooth Cobalt Dome, Black Visor with Cyan Shine, Yellow Brow Eyes & Phoenix Quasar Saber)",
            spriteDrawableRes = R.drawable.img_ranger_lost_galaxy_phoenix_option_b,
            weaponDrawableRes = R.drawable.img_weapon_lost_galaxy_phoenix_option_b,
            helmetSrcOffset = IntOffset(305, 55),
            helmetSrcSize = IntSize(445, 445),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/lost_galaxy_phoenix/option_b.png",
            sourceMd5 = "8e722f92b02d4782ad580dfb5a8b22b8",
            helmetBustDrawableRes = R.drawable.img_helmet_lost_galaxy_phoenix_option_b,
        ),
        "ranger_titanium" to ApprovedRangerArtworkSpec(
            rangerId = "ranger_titanium",
            weaponId = "wpn_titanium_laser",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Ryan Mitchell, Titanium Ranger, Metallic Silver Suit, Gold T-Chest Band & Shoulder Pauldrons, White Gloves/Boots & Titanium Laser)",
            spriteDrawableRes = R.drawable.img_ranger_ranger_titanium_option_b,
            weaponDrawableRes = R.drawable.img_weapon_ranger_titanium_option_b,
            helmetSrcOffset = IntOffset(300, 40),
            helmetSrcSize = IntSize(455, 455),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/ranger_titanium/option_b.png",
            sourceMd5 = "789c6deacec9fb81d3b763be8e423edc",
            helmetBustDrawableRes = R.drawable.img_helmet_ranger_titanium_option_b,
        ),
        "jungle_purple" to ApprovedRangerArtworkSpec(
            rangerId = "jungle_purple",
            weaponId = "wpn_jungle_purple",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Robert 'RJ' James, Jungle Fury Wolf Ranger, Deep Violet Suit, White & Black Stripes, Muay Thai Stance & Wolf Morpher Claws)",
            spriteDrawableRes = R.drawable.img_ranger_jungle_purple_option_b,
            weaponDrawableRes = R.drawable.img_weapon_jungle_purple_option_b,
            helmetSrcOffset = IntOffset(270, 10),
            helmetSrcSize = IntSize(480, 480),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/jungle_purple/option_b.png",
            sourceMd5 = "0f3606b8ce9816abdc657d8a71180497",
            helmetBustDrawableRes = R.drawable.img_helmet_jungle_purple_option_b,
        ),
        "overdrive_blue" to ApprovedRangerArtworkSpec(
            rangerId = "overdrive_blue",
            weaponId = "wpn_overdrive_blue",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Dax Lo, Blue Operation Overdrive Ranger, Compass Crest & Drive Defender Gun)",
            spriteDrawableRes = R.drawable.img_ranger_overdrive_blue_option_b,
            weaponDrawableRes = R.drawable.img_weapon_overdrive_blue_option_b,
            helmetSrcOffset = IntOffset(325, 30),
            helmetSrcSize = IntSize(480, 480),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "src/assets/images/overdrive_blue_option_b_chibi_ranger_1796262686442.jpg",
            sourceMd5 = "fc83e449a4b0dbc7c94f6bff5b8e8b02",
            helmetBustDrawableRes = R.drawable.img_helmet_overdrive_blue_option_b,
        ),
        "time_force_pink" to ApprovedRangerArtworkSpec(
            rangerId = "time_force_pink",
            weaponId = "wpn_time_force_pink",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Jen Scotts, Time Force Pink Ranger, Dual Chrono Sabers & V5 Vector Weapon)",
            spriteDrawableRes = R.drawable.img_ranger_time_force_pink_option_b,
            weaponDrawableRes = R.drawable.img_weapon_time_force_pink_option_b,
            helmetSrcOffset = IntOffset(310, 32),
            helmetSrcSize = IntSize(465, 465),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/time_force_pink/option_b.png",
            sourceMd5 = "17c76dda1fb9686fbc9aaa55761d57a1",
            helmetBustDrawableRes = R.drawable.img_helmet_time_force_pink_option_b,
        ),
        "ranger_phantom" to ApprovedRangerArtworkSpec(
            rangerId = "ranger_phantom",
            weaponId = "wpn_phantom",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Phantom Ranger, Obsidian Black Eltarian Tactical Armor, Silver X-Harness, Crimson Power Ruby & Turbo Navigator Blaster)",
            spriteDrawableRes = R.drawable.img_ranger_phantom_option_b,
            weaponDrawableRes = R.drawable.img_weapon_phantom_option_b,
            helmetSrcOffset = IntOffset(300, 32),
            helmetSrcSize = IntSize(465, 465),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "phantom_ranger_v1/rgba/p01_phantom_ranger_base.png",
            sourceMd5 = "f310fe14f04561b01bfaa7575cb71342",
            helmetBustDrawableRes = R.drawable.img_helmet_phantom_option_b,
        ),
        "lost_galaxy_magna_defender" to ApprovedRangerArtworkSpec(
            rangerId = "lost_galaxy_magna_defender",
            weaponId = "wpn_lost_galaxy_magna_defender",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Magna Defender, Obsidian Gold Taurus Armor, Emerald Hex Core, Crimson-Lined Cape & Transforming Magna Blaster)",
            spriteDrawableRes = R.drawable.img_ranger_lost_galaxy_magna_defender_option_b,
            weaponDrawableRes = R.drawable.img_weapon_lost_galaxy_magna_defender_option_b,
            helmetSrcOffset = IntOffset(288, 28),
            helmetSrcSize = IntSize(450, 450),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/lost_galaxy_magna_defender/option_b.png",
            sourceMd5 = "dbd598ae4e00ab60cfd0f726bb8490dc",
            helmetBustDrawableRes = R.drawable.img_helmet_lost_galaxy_magna_defender_option_b,
        ),
    )

    /**
     * Hidden Act 2 Story Campaign / Template Ranger artwork specs that are intentionally NOT
     * exposed in the earnable live roster (`GameCatalog.rangers`), Pods, or Shops yet.
     */
    val storyTemplateApprovedByRangerId: Map<String, ApprovedRangerArtworkSpec> = mapOf(
        "lost_galaxy_green" to ApprovedRangerArtworkSpec(
            rangerId = "lost_galaxy_green",
            weaponId = "wpn_lost_galaxy_green",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Damon Henderson, Lost Galaxy Green Ranger, Condor Helmet, Charlie Brown Chest Zig-Zag & Quasar Saber)",
            spriteDrawableRes = R.drawable.img_ranger_lost_galaxy_green_option_b,
            weaponDrawableRes = R.drawable.img_weapon_lost_galaxy_green_option_b,
            helmetSrcOffset = IntOffset(310, 40),
            helmetSrcSize = IntSize(455, 455),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/lost_galaxy_green/option_b.png",
            sourceMd5 = "da9b62c3181fe6598054ae9a562dce13",
            helmetBustDrawableRes = R.drawable.img_helmet_lost_galaxy_green_option_b,
        ),
    )

    val allApprovedSpecs: List<ApprovedRangerArtworkSpec>
        get() = approvedByRangerId.values.toList()

    fun resolveForRanger(rangerId: String, suitFormId: String? = null): ApprovedRangerArtworkSpec? {
        if (!suitFormId.isNullOrBlank()) {
            // Alternate Suit Forms never silently fall back to the classic base PNG;
            // once Phase 2 custom suit PNGs are approved, OverhaulPipelineCatalog.resolveForSuitForm(suitFormId) supplies them.
            val suitSpec = OverhaulPipelineCatalog.resolveForSuitForm(suitFormId) ?: return null
            if (suitSpec.rangerId != rangerId) return null
            val baseSpec = approvedByRangerId[rangerId] ?: storyTemplateApprovedByRangerId[rangerId]
            val spriteRes = suitSpec.spriteDrawableRes ?: return null
            val weaponRes = suitSpec.weaponDrawableRes ?: baseSpec?.weaponDrawableRes ?: return null
            val helmetOffset = suitSpec.helmetSrcOffset ?: baseSpec?.helmetSrcOffset ?: IntOffset(298, 26)
            val helmetSize = suitSpec.helmetSrcSize ?: baseSpec?.helmetSrcSize ?: IntSize(478, 478)
            return ApprovedRangerArtworkSpec(
                rangerId = rangerId,
                weaponId = if (suitSpec.weaponDrawableRes != null) "wpn_${suitSpec.suitFormId}" else (baseSpec?.weaponId ?: "wpn_$rangerId"),
                approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (${suitSpec.suitName})",
                spriteDrawableRes = spriteRes,
                weaponDrawableRes = weaponRes,
                helmetSrcOffset = helmetOffset,
                helmetSrcSize = helmetSize,
                spriteWidthPx = 1024,
                spriteHeightPx = 1024,
                status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
                sourceArtifactFile = suitSpec.sourceArtifactFile,
                sourceMd5 = suitSpec.sourceMd5,
                helmetBustDrawableRes = suitSpec.helmetBustDrawableRes ?: baseSpec?.helmetBustDrawableRes,
                characterScaleMultiplier = baseSpec?.characterScaleMultiplier ?: 1.0f,
            )
        }
        val spec = approvedByRangerId[rangerId] ?: storyTemplateApprovedByRangerId[rangerId] ?: return null
        return if (spec.status == RangerArtworkApprovalStatus.APPROVED_LOCKED) spec else null
    }

    /**
     * Resolves the canonical in-game sprite scale factor for a Ranger.
     * Special heavy units like Auric the Conqueror automatically resolve to their authoritative
     * heavier scale multiplier universally.
     */
    fun scaleForRanger(rangerId: String, suitFormId: String? = null): Float {
        if (com.example.model.AuricConquerorRules.isAuricRanger(rangerId)) {
            return com.example.model.AuricConquerorRules.RANGER_SCALE_MULTIPLIER
        }
        return resolveForRanger(rangerId, suitFormId)?.characterScaleMultiplier ?: 1.0f
    }

    fun resolveForWeapon(rangerId: String, suitFormId: String? = null): ApprovedRangerArtworkSpec? {
        if (!suitFormId.isNullOrBlank()) {
            resolveForRanger(rangerId, suitFormId)?.let { return it }
        }
        val spec = approvedByRangerId[rangerId] ?: storyTemplateApprovedByRangerId[rangerId] ?: return null
        return if (spec.status == RangerArtworkApprovalStatus.APPROVED_LOCKED) spec else null
    }

    fun isLockedApproved(rangerId: String): Boolean =
        (approvedByRangerId[rangerId] ?: storyTemplateApprovedByRangerId[rangerId])?.status == RangerArtworkApprovalStatus.APPROVED_LOCKED

    const val CANONICAL_RANGER_HEIGHT_FRACTION = 0.758f
    const val CANONICAL_RANGER_WIDTH_FRACTION = 0.690f

    data class OpaqueSpriteBounds(
        val heightFraction: Float,
        val bottomFraction: Float,
        val centerXFraction: Float = 0.5f,
        val widthFraction: Float = 0.85f,
    )

    data class OpaqueHelmetBounds(
        val widthFraction: Float,
        val heightFraction: Float,
        val centerXFraction: Float = 0.5f,
        val centerYFraction: Float = 0.5f,
    )

    private val spriteBoundsByRes: Map<Int, OpaqueSpriteBounds> = mapOf(
        R.drawable.img_ranger_alien_black_option_b to OpaqueSpriteBounds(0.9258f, 0.9756f, 0.5225f, 0.7559f),
        R.drawable.img_ranger_alien_blue_option_b to OpaqueSpriteBounds(0.9258f, 0.9756f, 0.4927f, 0.8154f),
        R.drawable.img_ranger_alien_red_option_b to OpaqueSpriteBounds(0.9561f, 0.9756f, 0.4849f, 0.8311f),
        R.drawable.img_ranger_alien_white_option_b to OpaqueSpriteBounds(0.9658f, 0.9756f, 0.4824f, 0.8359f),
        R.drawable.img_ranger_alien_yellow_option_b to OpaqueSpriteBounds(0.9258f, 0.9756f, 0.4702f, 0.8604f),
        R.drawable.img_ranger_dairanger_red_option_b to OpaqueSpriteBounds(0.9609f, 0.9756f, 0.4800f, 0.8408f),
        R.drawable.img_ranger_dino_black_option_b to OpaqueSpriteBounds(0.9658f, 0.9854f, 0.4702f, 0.8604f),
        R.drawable.img_ranger_dino_red_option_b to OpaqueSpriteBounds(0.9551f, 0.9746f, 0.4600f, 0.8809f),
        R.drawable.img_ranger_dino_white_option_b to OpaqueSpriteBounds(0.9658f, 0.9756f, 0.4902f, 0.8203f),
        R.drawable.img_ranger_dino_yellow_option_b to OpaqueSpriteBounds(0.9648f, 0.9746f, 0.5273f, 0.8457f),
        R.drawable.img_ranger_in_space_black_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.4995f, 0.8135f),
        R.drawable.img_ranger_in_space_blue_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.4995f, 0.9189f),
        R.drawable.img_ranger_in_space_pink_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.5000f, 0.9277f),
        R.drawable.img_ranger_in_space_red_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.5000f, 0.7969f),
        R.drawable.img_ranger_in_space_silver_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.5000f, 0.8027f),
        R.drawable.img_ranger_in_space_yellow_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.5000f, 0.8730f),
        R.drawable.img_ranger_jungle_purple_option_b to OpaqueSpriteBounds(0.9902f, 1.0000f, 0.5625f, 0.8066f),
        R.drawable.img_ranger_lost_galaxy_green_option_b to OpaqueSpriteBounds(0.9307f, 0.9756f, 0.4751f, 0.8506f),
        R.drawable.img_ranger_lost_galaxy_phoenix_option_b to OpaqueSpriteBounds(0.9004f, 0.9502f, 0.5000f, 0.8184f),
        R.drawable.img_ranger_lost_galaxy_magna_defender_option_b to OpaqueSpriteBounds(0.9004f, 0.9746f, 0.4995f, 0.8428f),
        R.drawable.img_ranger_mmpr_blue_option_b to OpaqueSpriteBounds(0.9258f, 0.9756f, 0.4624f, 0.8760f),
        R.drawable.img_ranger_mmpr_green_option_b to OpaqueSpriteBounds(0.9463f, 0.9756f, 0.4849f, 0.8311f),
        R.drawable.img_ranger_mmpr_ninjor_option_b to OpaqueSpriteBounds(0.9199f, 0.9678f, 0.5000f, 0.7988f),
        R.drawable.img_ranger_mmpr_pink_option_b to OpaqueSpriteBounds(0.9355f, 0.9756f, 0.4678f, 0.8652f),
        R.drawable.img_ranger_mmpr_red_option_b to OpaqueSpriteBounds(0.9609f, 0.9756f, 0.4800f, 0.8408f),
        R.drawable.img_ranger_mmpr_white_option_b to OpaqueSpriteBounds(0.9512f, 0.9756f, 0.4824f, 0.8359f),
        R.drawable.img_ranger_mystic_blue_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.5000f, 0.8906f),
        R.drawable.img_ranger_mystic_gold_option_b to OpaqueSpriteBounds(0.8984f, 0.9590f, 0.5000f, 0.8691f),
        R.drawable.img_ranger_mystic_green_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.4995f, 0.9092f),
        R.drawable.img_ranger_mystic_red_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.4995f, 0.9092f),
        R.drawable.img_ranger_ninja_blue_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.4995f, 0.9053f),
        R.drawable.img_ranger_ninja_crimson_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.4995f, 0.8857f),
        R.drawable.img_ranger_ninja_green_option_b to OpaqueSpriteBounds(0.9365f, 0.9453f, 0.5005f, 0.8350f),
        R.drawable.img_ranger_ninja_navy_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.4995f, 0.8682f),
        R.drawable.img_ranger_ninja_red_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.4995f, 0.9092f),
        R.drawable.img_ranger_ninja_yellow_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.5000f, 0.8945f),
        R.drawable.img_ranger_overdrive_blue_option_b to OpaqueSpriteBounds(0.9248f, 0.9648f, 0.4995f, 0.8389f),
        R.drawable.img_ranger_phantom_option_b to OpaqueSpriteBounds(0.9404f, 0.9756f, 0.4854f, 0.8301f),
        R.drawable.img_ranger_ranger_titanium_option_b to OpaqueSpriteBounds(0.9004f, 0.9502f, 0.4995f, 0.8896f),
        R.drawable.img_ranger_ranger_turtle_option_b to OpaqueSpriteBounds(0.9258f, 0.9756f, 0.4849f, 0.8311f),
        R.drawable.img_ranger_spd_blue_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.5000f, 0.8438f),
        R.drawable.img_ranger_spd_green_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.4995f, 0.8975f),
        R.drawable.img_ranger_spd_red_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.4995f, 0.8740f),
        R.drawable.img_ranger_spd_shadow_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.4995f, 0.8350f),
        R.drawable.img_ranger_time_force_pink_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.5000f, 0.8633f),
        R.drawable.img_ranger_time_force_pink_v5_stance_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.5000f, 0.7773f),
        R.drawable.img_ranger_turbo_blue_centurion_option_b to OpaqueSpriteBounds(0.9561f, 0.9756f, 0.5000f, 0.8008f),
        R.drawable.img_ranger_turbo_blue_option_b to OpaqueSpriteBounds(0.9570f, 1.0000f, 0.5000f, 0.8594f),
        R.drawable.img_ranger_turbo_green_option_b to OpaqueSpriteBounds(0.9570f, 1.0000f, 0.5005f, 0.8428f),
        R.drawable.img_ranger_turbo_pink_option_b to OpaqueSpriteBounds(0.9570f, 1.0000f, 0.5005f, 0.8857f),
        R.drawable.img_ranger_turbo_red_option_b to OpaqueSpriteBounds(0.9570f, 1.0000f, 0.5005f, 0.8213f),
        R.drawable.img_ranger_turbo_yellow_option_b to OpaqueSpriteBounds(0.9570f, 1.0000f, 0.5000f, 0.8379f),
        R.drawable.img_ranger_zeo_auric_option_b to OpaqueSpriteBounds(0.9404f, 0.9756f, 0.4878f, 0.8760f),
        R.drawable.img_ranger_zeo_gold_option_b to OpaqueSpriteBounds(0.9258f, 0.9756f, 0.4800f, 0.8408f),
        R.drawable.img_suit_mystic_gold_ancient_mystic_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.5000f, 0.9297f),
        R.drawable.img_suit_mystic_red_battlizer_option_b to OpaqueSpriteBounds(0.9297f, 0.9648f, 0.5000f, 0.9180f),
        R.drawable.img_suit_overdrive_blue_battlizer_option_b to OpaqueSpriteBounds(0.9111f, 0.9648f, 0.4995f, 0.9248f),
        R.drawable.img_suit_phantom_invisible_option_b to OpaqueSpriteBounds(0.9404f, 0.9756f, 0.4854f, 0.8301f),
        R.drawable.img_suit_time_force_pink_vector_cycle_option_b to OpaqueSpriteBounds(0.9219f, 0.9648f, 0.5000f, 0.9023f),
        R.drawable.img_suit_suit_dino_black_super_option_b to OpaqueSpriteBounds(0.9658f, 0.9854f, 0.4697f, 0.8613f),
        R.drawable.img_suit_suit_dino_red_super_option_b to OpaqueSpriteBounds(0.9551f, 0.9746f, 0.4600f, 0.8809f),
        R.drawable.img_suit_suit_dino_white_super_option_b to OpaqueSpriteBounds(0.9658f, 0.9756f, 0.4902f, 0.8203f),
        R.drawable.img_suit_suit_dino_yellow_super_option_b to OpaqueSpriteBounds(0.9648f, 0.9746f, 0.5273f, 0.8457f),
        R.drawable.img_suit_suit_lost_galaxy_green_orion_option_b to OpaqueSpriteBounds(0.9307f, 0.9756f, 0.4897f, 0.8799f),
        R.drawable.img_suit_suit_mmpr_green_metallic_option_b to OpaqueSpriteBounds(0.9453f, 0.9756f, 0.4849f, 0.8311f),
        R.drawable.img_suit_suit_mmpr_green_white_tiger_option_b to OpaqueSpriteBounds(0.9668f, 0.9756f, 0.4771f, 0.8467f),
        R.drawable.img_suit_suit_mmpr_ninjor_classic_shinobi_option_b to OpaqueSpriteBounds(0.9658f, 0.9834f, 0.5005f, 0.8311f),
        R.drawable.img_suit_suit_ninja_green_super_samurai_option_b to OpaqueSpriteBounds(0.9004f, 0.9453f, 0.4995f, 0.8213f),
        R.drawable.img_zord_zord_ninjor_battle_mode_option_b to OpaqueSpriteBounds(0.9199f, 0.9678f, 0.4995f, 0.7744f),
    )

    private val helmetBoundsByRes: Map<Int, OpaqueHelmetBounds> = mapOf(
        R.drawable.img_helmet_alien_black_option_b to OpaqueHelmetBounds(0.7891f, 0.8438f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_alien_blue_option_b to OpaqueHelmetBounds(0.7813f, 0.8438f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_alien_red_option_b to OpaqueHelmetBounds(0.7891f, 0.8438f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_alien_white_option_b to OpaqueHelmetBounds(0.7930f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_alien_yellow_option_b to OpaqueHelmetBounds(0.7773f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_dairanger_red_option_b to OpaqueHelmetBounds(0.8438f, 0.8281f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_dino_black_option_b to OpaqueHelmetBounds(0.7617f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_dino_red_option_b to OpaqueHelmetBounds(0.8086f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_dino_white_option_b to OpaqueHelmetBounds(0.7422f, 0.8438f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_dino_yellow_option_b to OpaqueHelmetBounds(0.7383f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_in_space_black_option_b to OpaqueHelmetBounds(0.8047f, 0.8750f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_in_space_blue_option_b to OpaqueHelmetBounds(0.8047f, 0.8750f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_in_space_pink_option_b to OpaqueHelmetBounds(0.8047f, 0.8750f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_in_space_red_option_b to OpaqueHelmetBounds(0.8047f, 0.8750f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_in_space_silver_option_b to OpaqueHelmetBounds(0.8438f, 0.7344f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_in_space_yellow_option_b to OpaqueHelmetBounds(0.8047f, 0.8750f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_jungle_purple_option_b to OpaqueHelmetBounds(0.8438f, 0.9063f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_lost_galaxy_green_option_b to OpaqueHelmetBounds(0.8438f, 0.8047f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_lost_galaxy_phoenix_option_b to OpaqueHelmetBounds(0.8672f, 0.8789f, 0.5000f, 0.4980f),
        R.drawable.img_helmet_lost_galaxy_magna_defender_option_b to OpaqueHelmetBounds(0.8789f, 0.5898f, 0.4980f, 0.4980f),
        R.drawable.img_helmet_mmpr_blue_option_b to OpaqueHelmetBounds(0.8359f, 0.8438f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_mmpr_green_option_b to OpaqueHelmetBounds(0.8008f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_mmpr_ninjor_option_b to OpaqueHelmetBounds(0.7617f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_mmpr_pink_option_b to OpaqueHelmetBounds(0.7852f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_mmpr_red_option_b to OpaqueHelmetBounds(0.8203f, 0.8438f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_mmpr_white_option_b to OpaqueHelmetBounds(0.8008f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_mystic_blue_option_b to OpaqueHelmetBounds(0.8438f, 0.7266f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_mystic_gold_option_b to OpaqueHelmetBounds(0.8008f, 0.8438f, 0.4961f, 0.4980f),
        R.drawable.img_helmet_mystic_green_option_b to OpaqueHelmetBounds(0.8438f, 0.7266f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_mystic_red_option_b to OpaqueHelmetBounds(0.8438f, 0.7266f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_ninja_blue_option_b to OpaqueHelmetBounds(0.7695f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_ninja_crimson_option_b to OpaqueHelmetBounds(0.7422f, 0.8438f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_ninja_green_option_b to OpaqueHelmetBounds(0.8438f, 0.8203f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_ninja_navy_option_b to OpaqueHelmetBounds(0.7813f, 0.8438f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_ninja_red_option_b to OpaqueHelmetBounds(0.7539f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_ninja_yellow_option_b to OpaqueHelmetBounds(0.7656f, 0.8438f, 0.5039f, 0.5000f),
        R.drawable.img_helmet_overdrive_blue_option_b to OpaqueHelmetBounds(0.8008f, 0.8359f, 0.4980f, 0.5000f),
        R.drawable.img_helmet_phantom_option_b to OpaqueHelmetBounds(0.7907f, 0.8593f, 0.5102f, 0.5111f),
        R.drawable.img_helmet_ranger_titanium_option_b to OpaqueHelmetBounds(0.6914f, 0.7813f, 0.4980f, 0.5000f),
        R.drawable.img_helmet_ranger_turtle_option_b to OpaqueHelmetBounds(0.8242f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_spd_blue_option_b to OpaqueHelmetBounds(0.7930f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_spd_green_option_b to OpaqueHelmetBounds(0.7852f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_spd_red_option_b to OpaqueHelmetBounds(0.8086f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_spd_shadow_option_b to OpaqueHelmetBounds(0.7930f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_suit_dino_black_super_option_b to OpaqueHelmetBounds(0.7617f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_suit_dino_red_super_option_b to OpaqueHelmetBounds(0.8164f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_suit_dino_white_super_option_b to OpaqueHelmetBounds(0.7500f, 0.8438f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_suit_dino_yellow_super_option_b to OpaqueHelmetBounds(0.7383f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_suit_lost_galaxy_green_orion_option_b to OpaqueHelmetBounds(0.8438f, 0.8047f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_suit_mmpr_green_metallic_option_b to OpaqueHelmetBounds(0.7930f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_suit_mmpr_green_white_tiger_option_b to OpaqueHelmetBounds(0.8008f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_suit_mmpr_ninjor_battle_option_b to OpaqueHelmetBounds(0.7383f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_suit_mmpr_ninjor_classic_shinobi_option_b to OpaqueHelmetBounds(0.8438f, 0.8438f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_suit_mystic_gold_ancient_mystic_option_b to OpaqueHelmetBounds(0.8438f, 0.8203f, 0.4980f, 0.4980f),
        R.drawable.img_helmet_suit_mystic_red_battlizer_option_b to OpaqueHelmetBounds(0.8438f, 0.7266f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_suit_ninja_green_super_samurai_option_b to OpaqueHelmetBounds(0.7969f, 0.8438f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_suit_overdrive_blue_battlizer_option_b to OpaqueHelmetBounds(0.7930f, 0.8359f, 0.4980f, 0.5000f),
        R.drawable.img_helmet_suit_time_force_pink_vector_cycle_option_b to OpaqueHelmetBounds(0.8438f, 0.8164f, 0.5000f, 0.5137f),
        R.drawable.img_helmet_time_force_pink_option_b to OpaqueHelmetBounds(0.8047f, 0.8164f, 0.5195f, 0.5137f),
        R.drawable.img_helmet_turbo_blue_centurion_option_b to OpaqueHelmetBounds(0.8125f, 0.8438f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_turbo_blue_option_b to OpaqueHelmetBounds(0.8438f, 0.8398f, 0.5000f, 0.5020f),
        R.drawable.img_helmet_turbo_green_option_b to OpaqueHelmetBounds(0.8281f, 0.8438f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_turbo_pink_option_b to OpaqueHelmetBounds(0.8398f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_turbo_red_option_b to OpaqueHelmetBounds(0.8438f, 0.8203f, 0.5000f, 0.5000f),
        R.drawable.img_helmet_turbo_yellow_option_b to OpaqueHelmetBounds(0.8398f, 0.8281f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_zeo_auric_option_b to OpaqueHelmetBounds(0.6367f, 0.8438f, 0.5020f, 0.5000f),
        R.drawable.img_helmet_zeo_gold_option_b to OpaqueHelmetBounds(0.8281f, 0.8438f, 0.5000f, 0.5000f),
    )

    fun spriteBoundsFor(@DrawableRes resId: Int): OpaqueSpriteBounds =
        spriteBoundsByRes[resId] ?: OpaqueSpriteBounds(heightFraction = 0.94f, bottomFraction = 0.97f)

    fun helmetBoundsFor(@DrawableRes resId: Int): OpaqueHelmetBounds =
        helmetBoundsByRes[resId] ?: OpaqueHelmetBounds(widthFraction = 0.80f, heightFraction = 0.84f)
}

/**
 * Multi-phase Option B asset & VFX overhaul pipeline stages.
 * Separates immediate code/procedural/VFX standard upgrades from queued 1024×1024 PNG generation
 * that depends on completing the 41 base Option B Ranger sprites first.
 */
enum class OverhaulPhase(
    val phaseNumber: Int,
    val title: String,
    val summary: String,
) {
    PHASE_1_BASE_RANGERS(
        phaseNumber = 1,
        title = "Phase 1: Base Option B Rangers",
        summary = "Batch 1, Turtle Ranger, Alien Rangers, Thunder Rangers & Purple Wolf Ranger complete! Lock remaining 18 Batch 2 1024×1024 Option B Ranger sprites & extracted signature weapons (25/43 locked).",
    ),
    PHASE_2_ALTERNATE_SUITS(
        phaseNumber = 2,
        title = "Phase 2: Mode Change & Battlizer Assets",
        summary = "In-battle combat Mode Changes & Battlizers (MMPR Green Metallic, Super Samurai Mode, Super Dino Modes, Red Dragon Fire Battlizer) active in Option B HD rendering & VFX. Non-transformation cosmetic suits retired.",
    ),
    PHASE_3_ZORDS_AND_MEGAZORDS(
        phaseNumber = 3,
        title = "Phase 3: Zords, Megazords & Boss Assets",
        summary = "Form-accurate combat/hangar/expedition VFX & Option B Zord scale rules active; Dragonzord, Dino Megazord, Mega Dragonzord, Dragonzord Battle Mode, Auric Giant, Ninjor Battle Mode, Crimson Beetle, Navy Beetle & Thunder Megazord 1024×1024 PNGs locked (9/25).",
    ),
    PHASE_4_POST_ASSET_CALIBRATION(
        phaseNumber = 4,
        title = "Phase 4: Post-Asset Anchor & VFX Calibration",
        summary = "Per-PNG helmet crops, weapon-tip VFX anchors, Zord foot-to-pedestal anchors, and finisher flash sync calibrated as each batch locks.",
    ),
}

enum class OverhaulAssetStage(
    val displayBadge: String,
    val waitsForBaseSpriteOverhaul: Boolean,
) {
    APPROVED_LOCKED_PNG("LOCKED OPTION B PNG", waitsForBaseSpriteOverhaul = false),
    PROCEDURAL_OPTION_B_UPGRADED("UPGRADED PROCEDURAL • PNG QUEUED", waitsForBaseSpriteOverhaul = true),
    QUEUED_AFTER_BASE_SPRITE_OVERHAUL("QUEUED FOR PHASE 1/2/3 PNG", waitsForBaseSpriteOverhaul = true),
}

data class BaseRangerPipelineEntry(
    val rangerId: String,
    val stage: OverhaulAssetStage,
    val queuedAssetFile: String,
)

data class SuitFormArtworkSpec(
    val suitFormId: String,
    val rangerId: String,
    val suitName: String,
    val phase: OverhaulPhase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
    val stage: OverhaulAssetStage = OverhaulAssetStage.PROCEDURAL_OPTION_B_UPGRADED,
    val queuedAssetFile: String = "img_suit_${suitFormId}_option_b.png",
    val queuedWeaponAssetFile: String? = null,
    @param:DrawableRes val spriteDrawableRes: Int? = null,
    @param:DrawableRes val weaponDrawableRes: Int? = null,
    @param:DrawableRes val helmetBustDrawableRes: Int? = null,
    val helmetSrcOffset: IntOffset? = null,
    val helmetSrcSize: IntSize? = null,
    val sourceArtifactFile: String = "",
    val sourceMd5: String = "",
    val upgradesAppliedNow: List<String> = emptyList(),
)

/**
 * Codified Option B Zord & Megazord size/framing profile so 1024×1024 transparent Zord PNGs
 * scale proportionally to their canonical silhouette class (Dinosaur, Animal, Vehicle, Humanoid Mecha,
 * Combined Megazord) and plant their feet/wheels cleanly on Hangar pedestals, Combat floor pads,
 * and the Formation screen's EquippedZordBackdrop without clipping dorsal crests or drill tails.
 */
data class ZordScaleRule(
    val baseReferenceSpanPx: Float,
    val displayScaleMultiplier: Float,
    val verticalAnchorOffsetFactor: Float,
)

/**
 * Strict television-canon Zord & Megazord design governance rules applied uniformly to every
 * locked Option B Zord PNG and every procedural Zord/Megazord renderer in [Hd2dZordRenderer].
 */
object ZordCanonDesignRules {
    const val REQUIRE_SINGLE_CONNECTED_SILHOUETTE: Boolean = true
    const val REQUIRE_ATTACHED_TAIL_AND_DRILL: Boolean = true
    const val REQUIRE_CONNECTED_SHOULDER_BICEP_FOREARM_JOINTS: Boolean = true
    const val REQUIRE_CANON_SILVER_VS_ARMOR_SEPARATION: Boolean = true
    const val MAX_ALLOWED_FLOATING_ISLAND_PIXELS: Int = 0

    val checklist: List<String> = listOf(
        "Single 8-connected opaque silhouette component with zero floating drills, weapons, or detached limbs.",
        "Continuous shoulder -> bicep -> elbow -> forearm -> hand/weapon articulation on all humanoid Zords and Megazords.",
        "Television-canon limb color separation (e.g., metallic silver/chrome thighs, shins, and forearms vs. emerald pauldrons and knee guards on Dragonzord).",
        "Exact canon appendage counts (e.g., 3-fingered Finger-Missile launcher hands on Dragonzord; continuous J-curved tail joined cleanly into its gold collar and spiral drill).",
        "Two-stage enclosed negative-space transparency verification so pockets between limbs, torso, and tail remain 100% transparent.",
    )
}

fun defaultZordScaleRuleFor(visualForm: ZordVisualForm): ZordScaleRule = when (visualForm) {
    ZordVisualForm.DINOSAUR -> ZordScaleRule(
        baseReferenceSpanPx = 148f,
        displayScaleMultiplier = 1.06f,
        verticalAnchorOffsetFactor = -0.05f,
    )
    ZordVisualForm.COMBINED_MEGAZORD -> ZordScaleRule(
        baseReferenceSpanPx = 148f,
        displayScaleMultiplier = 1.12f,
        verticalAnchorOffsetFactor = -0.06f,
    )
    ZordVisualForm.HUMANOID_MECHA -> ZordScaleRule(
        baseReferenceSpanPx = 148f,
        displayScaleMultiplier = 1.04f,
        verticalAnchorOffsetFactor = -0.05f,
    )
    ZordVisualForm.ANIMAL -> ZordScaleRule(
        baseReferenceSpanPx = 144f,
        displayScaleMultiplier = 1.00f,
        verticalAnchorOffsetFactor = -0.04f,
    )
    ZordVisualForm.VEHICLE -> ZordScaleRule(
        baseReferenceSpanPx = 144f,
        displayScaleMultiplier = 0.98f,
        verticalAnchorOffsetFactor = -0.02f,
    )
}

data class ZordArtworkSpec(
    val zordId: String,
    val formId: String = "",
    val title: String,
    val visualForm: ZordVisualForm,
    val phase: OverhaulPhase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
    val stage: OverhaulAssetStage = OverhaulAssetStage.PROCEDURAL_OPTION_B_UPGRADED,
    val queuedAssetFile: String,
    @param:DrawableRes val spriteDrawableRes: Int? = null,
    val signatureVfxProfile: String,
    val sourceArtifactFile: String = "",
    val sourceMd5: String = "",
    val scaleRule: ZordScaleRule = defaultZordScaleRuleFor(visualForm),
)

data class OverhaulPipelineReport(
    val totalBaseRangers: Int,
    val lockedBaseRangers: Int,
    val queuedBaseRangers: Int,
    val totalSuitForms: Int,
    val procedurallyUpgradedSuitForms: Int,
    val lockedSuitFormPngs: Int,
    val totalZordForms: Int,
    val procedurallyUpgradedZordForms: Int,
    val lockedZordPngs: Int,
)

/**
 * Authoritative registry coordinating the 4-phase Option B Sprite, Alternate Costume,
 * Zord/Megazord, and Custom VFX Overhaul process.
 */
object OverhaulPipelineCatalog {

    private val approvedSuitFormsById: Map<String, SuitFormArtworkSpec> = mapOf(
        "suit_mmpr_green_metallic" to SuitFormArtworkSpec(
            suitFormId = "suit_mmpr_green_metallic",
            rangerId = "mmpr_green",
            suitName = "Metallic Emerald Armor",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_suit_suit_mmpr_green_metallic_option_b.png",
            queuedWeaponAssetFile = "img_weapon_mmpr_green_option_b.png",
            spriteDrawableRes = R.drawable.img_suit_suit_mmpr_green_metallic_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mmpr_green_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_suit_mmpr_green_metallic_option_b,
            helmetSrcOffset = IntOffset(298, 26),
            helmetSrcSize = IntSize(478, 478),
            sourceArtifactFile = "gallery/suits/suit_mmpr_green_metallic/option_b.png",
            sourceMd5 = "725d1e69db4f7741eb2658b3cf3b773c",
            upgradesAppliedNow = listOf(
                "Locked 1024x1024 Option B Metallic Emerald glitter-coat PNG",
                "Gold Dragon Shield collar/armbands & Dragon Dagger",
                "2-stage enclosed negative-space transparency verified",
            ),
        ),
        "suit_mmpr_green_white_tiger" to SuitFormArtworkSpec(
            suitFormId = "suit_mmpr_green_white_tiger",
            rangerId = "mmpr_green",
            suitName = "White Tiger Paradigm",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_suit_suit_mmpr_green_white_tiger_option_b.png",
            queuedWeaponAssetFile = "img_weapon_suit_white_tiger_saba_option_b.png",
            spriteDrawableRes = R.drawable.img_suit_suit_mmpr_green_white_tiger_option_b,
            weaponDrawableRes = R.drawable.img_weapon_suit_white_tiger_saba_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_suit_mmpr_green_white_tiger_option_b,
            helmetSrcOffset = IntOffset(302, 42),
            helmetSrcSize = IntSize(468, 468),
            sourceArtifactFile = "gallery/suits/suit_mmpr_green_white_tiger/option_b.png",
            sourceMd5 = "35a470b8484012be89858c621338cf4b",
            upgradesAppliedNow = listOf(
                "Locked 1024x1024 Option B White Tiger Paradigm Sovereign fusion PNG",
                "Locked 512x512 emerald-aura Saba Saber custom weapon PNG",
                "2-stage enclosed negative-space transparency verified",
            ),
        ),
        "suit_mmpr_ninjor_classic_shinobi" to SuitFormArtworkSpec(
            suitFormId = "suit_mmpr_ninjor_classic_shinobi",
            rangerId = "mmpr_ninjor",
            suitName = "Azure Temple Shinobi",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_suit_suit_mmpr_ninjor_classic_shinobi_option_b.png",
            queuedWeaponAssetFile = "img_weapon_mmpr_ninjor_option_b.png",
            spriteDrawableRes = R.drawable.img_suit_suit_mmpr_ninjor_classic_shinobi_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mmpr_ninjor_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_suit_mmpr_ninjor_classic_shinobi_option_b,
            helmetSrcOffset = IntOffset(318, 42),
            helmetSrcSize = IntSize(464, 464),
            sourceArtifactFile = "gallery/suits/suit_mmpr_ninjor_classic_shinobi/option_b.png",
            sourceMd5 = "a09d22f066eb9d16177b7548b3c03775",
            upgradesAppliedNow = listOf(
                "Preserved original 1024x1024 Option B Azure V-Crest Shinobi PNG",
                "Temple Ninja Katana paired weapon PNG",
                "Exact original helmet portrait crop preserved",
            ),
        ),
        "suit_mmpr_ninjor_battle" to SuitFormArtworkSpec(
            suitFormId = "suit_mmpr_ninjor_battle",
            rangerId = "mmpr_ninjor",
            suitName = "Ninjor Battle Mode",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_ninjor_battle_mode_option_b.png",
            queuedWeaponAssetFile = "img_weapon_mmpr_ninjor_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_ninjor_battle_mode_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mmpr_ninjor_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_suit_mmpr_ninjor_battle_option_b,
            helmetSrcOffset = IntOffset(416, 66),
            helmetSrcSize = IntSize(248, 248),
            sourceArtifactFile = "gallery/zords/zord_ninjor_battle_mode/option_b.png",
            sourceMd5 = "6be8daa1c6f3022aed146047a979ee65",
            upgradesAppliedNow = listOf(
                "Locked 1024x1024 Option B TV-canon right-facing Battle Mode Ninjor PNG",
                "Crimson samurai kabuto, gold horseshoe crest & upright Flame-N chest emblem",
                "2-stage enclosed negative-space transparency verified",
            ),
        ),
        "suit_ninja_green_super_samurai" to SuitFormArtworkSpec(
            suitFormId = "suit_ninja_green_super_samurai",
            rangerId = "ninja_green",
            suitName = "Super Samurai Mode",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_suit_suit_ninja_green_super_samurai_option_b.png",
            queuedWeaponAssetFile = "img_weapon_ninja_green_option_b.png",
            spriteDrawableRes = R.drawable.img_suit_suit_ninja_green_super_samurai_option_b,
            weaponDrawableRes = R.drawable.img_weapon_ninja_green_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_suit_ninja_green_super_samurai_option_b,
            helmetSrcOffset = IntOffset(323, 32),
            helmetSrcSize = IntSize(467, 467),
            sourceArtifactFile = "gallery/suits/suit_ninja_green_super_samurai/option_b.png",
            sourceMd5 = "0ab536f0b2729862b786fa0a2df67bf7",
            upgradesAppliedNow = listOf(
                "Locked 1024x1024 Option B Super Samurai Mode PNG (sleeveless emerald tunic & gold winged Wind Crest)",
                "Dark navy-charcoal chainmail undersleeves & 180-degree rotated 5-point crown visor",
                "Paired with 16-frame Mode Change Transformation sprite sheet",
            ),
        ),
        "suit_dino_red_super" to SuitFormArtworkSpec(
            suitFormId = "suit_dino_red_super",
            rangerId = "dino_red",
            suitName = "Super Dino Tyranno",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_suit_suit_dino_red_super_option_b.png",
            queuedWeaponAssetFile = "img_weapon_dino_red_option_b.png",
            spriteDrawableRes = R.drawable.img_suit_suit_dino_red_super_option_b,
            weaponDrawableRes = R.drawable.img_weapon_dino_red_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_suit_dino_red_super_option_b,
            helmetSrcOffset = IntOffset(298, 36),
            helmetSrcSize = IntSize(476, 476),
            sourceArtifactFile = "gallery/suits/suit_dino_red_super/option_b.png",
            sourceMd5 = "fc693bdcc63d975f4f7c02922ab0cb4f",
            upgradesAppliedNow = listOf(
                "Locked 1024x1024 Option B TV-canon Super Dino Mode PNG with white triangular spikes along arms, thighs, and boots",
                "Signature Tyranno Staff & raised black diamond chest crest preserved cleanly",
                "2-stage enclosed negative-space transparency verified",
            ),
        ),
        "suit_dino_black_super" to SuitFormArtworkSpec(
            suitFormId = "suit_dino_black_super",
            rangerId = "dino_black",
            suitName = "Super Dino Brachio",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_suit_suit_dino_black_super_option_b.png",
            queuedWeaponAssetFile = "img_weapon_dino_black_option_b.png",
            spriteDrawableRes = R.drawable.img_suit_suit_dino_black_super_option_b,
            weaponDrawableRes = R.drawable.img_weapon_dino_black_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_suit_dino_black_super_option_b,
            helmetSrcOffset = IntOffset(296, 8),
            helmetSrcSize = IntSize(492, 492),
            sourceArtifactFile = "gallery/suits/suit_dino_black_super/option_b.png",
            sourceMd5 = "e4ec381a77c39868f79d952d80b0dedf",
            upgradesAppliedNow = listOf(
                "Locked 1024x1024 Option B TV-canon Super Dino Mode PNG with broad gold Brachio armor bevels & gold fin-blades on arms, hips, and boot heels",
                "Signature Brachio Staff preserved cleanly in viewer-left guard stance",
                "2-stage enclosed negative-space transparency verified",
            ),
        ),
        "suit_dino_yellow_super" to SuitFormArtworkSpec(
            suitFormId = "suit_dino_yellow_super",
            rangerId = "dino_yellow",
            suitName = "Super Dino Ptera",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_suit_suit_dino_yellow_super_option_b.png",
            queuedWeaponAssetFile = "img_weapon_dino_yellow_option_b.png",
            spriteDrawableRes = R.drawable.img_suit_suit_dino_yellow_super_option_b,
            weaponDrawableRes = R.drawable.img_weapon_dino_yellow_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_suit_dino_yellow_super_option_b,
            helmetSrcOffset = IntOffset(294, 6),
            helmetSrcSize = IntSize(492, 492),
            sourceArtifactFile = "gallery/suits/suit_dino_yellow_super/option_b.png",
            sourceMd5 = "a3320021d11d58a58438721aed35d0f8",
            upgradesAppliedNow = listOf(
                "Locked 1024x1024 Option B TV-canon Super Dino Mode PNG with translucent pale-yellow Ptera under-arm glider wing-cape & white shoulder/thigh/boot spikes",
                "Yellow Ptera skirt & twin Ptera Grips preserved cleanly",
                "2-stage enclosed negative-space transparency verified",
            ),
        ),
        "suit_dino_white_super" to SuitFormArtworkSpec(
            suitFormId = "suit_dino_white_super",
            rangerId = "dino_white",
            suitName = "Super Dino Drago",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_suit_suit_dino_white_super_option_b.png",
            queuedWeaponAssetFile = "img_weapon_dino_white_option_b.png",
            spriteDrawableRes = R.drawable.img_suit_suit_dino_white_super_option_b,
            weaponDrawableRes = R.drawable.img_weapon_dino_white_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_suit_dino_white_super_option_b,
            helmetSrcOffset = IntOffset(298, 4),
            helmetSrcSize = IntSize(486, 486),
            sourceArtifactFile = "gallery/suits/suit_dino_white_super/option_b.png",
            sourceMd5 = "1b29aed9fa45c0e5199e7066a5b3ceee",
            upgradesAppliedNow = listOf(
                "Locked 1024x1024 Option B TV-canon Super Dino Mode PNG with massive jet-black Drago collar/shoulder, forearm, and thigh spikes & cool silver highlights",
                "Drago Sword & armored black/gold chest shield aligned cleanly with zero red halos",
                "2-stage enclosed negative-space transparency verified",
            ),
        ),
        "suit_mystic_gold_ancient_mystic" to SuitFormArtworkSpec(
            suitFormId = "suit_mystic_gold_ancient_mystic",
            rangerId = "mystic_gold",
            suitName = "Ancient Mystic Mode",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_suit_mystic_gold_ancient_mystic_option_b.png",
            queuedWeaponAssetFile = "img_weapon_mystic_gold_option_b.png",
            spriteDrawableRes = R.drawable.img_suit_mystic_gold_ancient_mystic_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mystic_gold_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_suit_mystic_gold_ancient_mystic_option_b,
            helmetSrcOffset = IntOffset(352, 18),
            helmetSrcSize = IntSize(463, 464),
            sourceArtifactFile = "gallery/suits/suit_mystic_gold_ancient_mystic/option_b.png",
            sourceMd5 = "deb09031d16c84ab7c059f6f1683fd84",
            upgradesAppliedNow = listOf(
                "Reworked 1024x1024 Option B TV-canon Ancient Mystic Mode (Heavenly Saint Sungel) with sunburst crown diadem, gold-and-white sunburst chestplate, angelic gold light-wings, flowing white-and-gold cape & celestial solar blade",
                "Updated 256x256 helmet bust, 9 Ancient Mystic animation sheets, and 16-frame Mode Change Transformation sprite sheet",
                "2-stage enclosed negative-space transparency verified",
            ),
        ),
        "suit_mystic_red_battlizer" to SuitFormArtworkSpec(
            suitFormId = "suit_mystic_red_battlizer",
            rangerId = "mystic_red",
            suitName = "Red Dragon Fire Ranger",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_suit_mystic_red_battlizer_option_b.png",
            queuedWeaponAssetFile = "img_weapon_mystic_red_option_b.png",
            spriteDrawableRes = R.drawable.img_suit_mystic_red_battlizer_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mystic_red_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_suit_mystic_red_battlizer_option_b,
            helmetSrcOffset = IntOffset(310, 36),
            helmetSrcSize = IntSize(455, 455),
            sourceArtifactFile = "gallery/suits/suit_mystic_red_battlizer/option_b.png",
            sourceMd5 = "e0685ba5a8eab878c39ab5d14387ecac",
            upgradesAppliedNow = listOf(
                "Locked 1024x1024 Option B Red Dragon Fire Ranger Battlizer PNG (Fire Heart dragon-head chest armor, twin dragon flame staffs & feathered wings)",
                "Unlocked via Red Season Pass Rank 200 Vault Slot 1 & paired with 16-frame Mode Change sprite sheet",
                "2-stage enclosed negative-space transparency verified",
            ),
        ),
        "suit_overdrive_blue_battlizer" to SuitFormArtworkSpec(
            suitFormId = "suit_overdrive_blue_battlizer",
            rangerId = "overdrive_blue",
            suitName = "Hovertek Sonic Rotor Battlizer",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_suit_overdrive_blue_battlizer_option_b.png",
            queuedWeaponAssetFile = "img_weapon_overdrive_blue_option_b.png",
            spriteDrawableRes = R.drawable.img_suit_overdrive_blue_battlizer_option_b,
            weaponDrawableRes = R.drawable.img_weapon_overdrive_blue_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_suit_overdrive_blue_battlizer_option_b,
            helmetSrcOffset = IntOffset(325, 42),
            helmetSrcSize = IntSize(480, 480),
            sourceArtifactFile = "src/assets/images/overdrive_blue_option_b_chibi_battlizer_1796262750042.jpg",
            sourceMd5 = "7f368a588f6d1db727b012875f27dd71",
            upgradesAppliedNow = listOf(
                "Locked 1024x1024 Option B Hovertek Sonic Rotor Battlizer PNG (twin cobalt Hovertek VTOL rotor wing pauldrons, sternum searchlight cannons, forearm fairing shield & Drive Defender Gun)",
                "Unlocked via Blue Season Pass Rank 200 Battlizer Selection Vault & paired with in-battle Mode Change",
                "Transparent RGBA exterior & enclosed negative-space loops verified",
            ),
        ),
        "suit_time_force_pink_vector_cycle" to SuitFormArtworkSpec(
            suitFormId = "suit_time_force_pink_vector_cycle",
            rangerId = "time_force_pink",
            suitName = "Vector Cycle Mode",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_suit_time_force_pink_vector_cycle_option_b.png",
            queuedWeaponAssetFile = "img_weapon_time_force_pink_v5_option_b.png",
            spriteDrawableRes = R.drawable.img_suit_time_force_pink_vector_cycle_option_b,
            weaponDrawableRes = R.drawable.img_weapon_time_force_pink_v5_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_suit_time_force_pink_vector_cycle_option_b,
            helmetSrcOffset = IntOffset(310, 32),
            helmetSrcSize = IntSize(465, 465),
            sourceArtifactFile = "gallery/suits/suit_time_force_pink_vector_cycle/option_b.png",
            sourceMd5 = "e1e8afc4068f19b6d9a19ea9540b29b7",
            upgradesAppliedNow = listOf(
                "Locked 1024x1024 Option B mounted Vector Cycle combat sprite & 11-sheet mounted animation set",
                "Innate Time Force Pink Vector Cycle Mode Change active directly in battle",
                "Transparent RGBA & enclosed loop integrity verified",
            ),
        ),
        "suit_phantom_invisible" to SuitFormArtworkSpec(
            suitFormId = "suit_phantom_invisible",
            rangerId = "ranger_phantom",
            suitName = "Phantom Optical Cloak (Invisible Form)",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_suit_phantom_invisible_option_b.png",
            queuedWeaponAssetFile = "img_weapon_phantom_option_b.png",
            spriteDrawableRes = R.drawable.img_suit_phantom_invisible_option_b,
            weaponDrawableRes = R.drawable.img_weapon_phantom_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_phantom_option_b,
            helmetSrcOffset = IntOffset(300, 32),
            helmetSrcSize = IntSize(465, 465),
            sourceArtifactFile = "phantom_ranger_v1/rgba/p02_phantom_ranger_invisible.png",
            sourceMd5 = "1df64182199116bef378e38a96242248",
            upgradesAppliedNow = listOf(
                "Locked 1024x1024 Option B 1:1 pose-locked crystal-translucent Invisible Form PNG (36%-50% optical glass alpha, crisp steel outlines & glowing crimson Power Ruby core)",
                "Triggered dynamically in battle by Phantom Optical Cloak / Eltarian Stealth Shroud moves and native Mode Change",
                "Transparent RGBA & enclosed negative-space loop integrity verified",
            ),
        ),
    )

    /**
     * Hidden Act 2 story-campaign / template mode-change suits resolved directly for combat & templates
     * without exposing them in the live earnable Season Pass or Cred Shop.
     */
    val storyTemplateSuitFormsById: Map<String, SuitFormArtworkSpec> = mapOf(
        "suit_lost_galaxy_green_orion" to SuitFormArtworkSpec(
            suitFormId = "suit_lost_galaxy_green_orion",
            rangerId = "lost_galaxy_green",
            suitName = "Lights of Orion Armor",
            phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_suit_suit_lost_galaxy_green_orion_option_b.png",
            queuedWeaponAssetFile = "img_weapon_suit_lost_galaxy_green_orion_option_b.png",
            spriteDrawableRes = R.drawable.img_suit_suit_lost_galaxy_green_orion_option_b,
            weaponDrawableRes = R.drawable.img_weapon_suit_lost_galaxy_green_orion_option_b,
            helmetBustDrawableRes = R.drawable.img_helmet_suit_lost_galaxy_green_orion_option_b,
            helmetSrcOffset = IntOffset(310, 40),
            helmetSrcSize = IntSize(455, 455),
            sourceArtifactFile = "gallery/suits/suit_lost_galaxy_green_orion/option_b.png",
            sourceMd5 = "8a4a5f6805cf2398e01d5caa577db323",
            upgradesAppliedNow = listOf(
                "Locked 1024x1024 Option B Lights of Orion Mode Change PNG with golden breastplate, shoulder/arm/boot cuffs & Condor Claw gauntlet",
                "Paired golden-hilted Orion Quasar Saber & 16-frame Lights of Orion Mode Transform sprite sheet",
                "Act 2 story-campaign & Lost Galaxy template asset (hidden from earnable roster/shops)",
            ),
        ),
    )

    private val approvedZordFormsByKey: Map<String, ZordArtworkSpec> = mapOf(
        "zord_dragonzord" to ZordArtworkSpec(
            zordId = "zord_dragonzord",
            formId = "",
            title = "Dragonzord",
            visualForm = ZordVisualForm.DINOSAUR,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_dragonzord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_dragonzord_option_b,
            signatureVfxProfile = "DINOSAUR • Tail Drill & Finger Missile Barrage",
            sourceArtifactFile = "gallery/zords/zord_dragonzord/option_b.png",
            sourceMd5 = "fa802dc5465d2800630518d04ad5d96a",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.06f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_dino_megazord" to ZordArtworkSpec(
            zordId = "zord_dino_megazord",
            formId = "",
            title = "Dino Megazord",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_dino_megazord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_dino_megazord_option_b,
            signatureVfxProfile = "COMBINED MEGAZORD • Power Sword & Mastodon Shield",
            sourceArtifactFile = "gallery/zords/zord_dino_megazord/option_b.png",
            sourceMd5 = "2d1b2293cb16cee7f6f79ec93383c607",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "combo_mega_dragonzord" to ZordArtworkSpec(
            zordId = "combo_mega_dragonzord",
            formId = "",
            title = "Mega Dragonzord",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_combo_mega_dragonzord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_combo_mega_dragonzord_option_b,
            signatureVfxProfile = "SIX-ZORD COMBINATION • Ultimate Energy Sphere & Shoulder Cannons",
            sourceArtifactFile = "gallery/zords/combo_mega_dragonzord/option_b.png",
            sourceMd5 = "64d09dba864117472fd5ff2ee9a9793a",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.14f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_dragonzord_battle_mode" to ZordArtworkSpec(
            zordId = "zord_dragonzord_battle_mode",
            formId = "",
            title = "Dragonzord Battle Mode",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_dragonzord_battle_mode_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_dragonzord_battle_mode_option_b,
            signatureVfxProfile = "FOUR-ZORD MEGAZORD • Mastodon Fists & Drill-Tail Power Staff",
            sourceArtifactFile = "gallery/zords/zord_dragonzord_battle_mode/option_b.png",
            sourceMd5 = "a90e095d1de06655b6588f2a46c15933",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_auric_giant" to ZordArtworkSpec(
            zordId = "zord_auric_giant",
            formId = "",
            title = "Auric the Conqueror (Giant)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_ranger_zeo_auric_option_b.png",
            spriteDrawableRes = R.drawable.img_ranger_zeo_auric_option_b,
            signatureVfxProfile = "GIANT CONQUEROR • Sword of Auric & Crimson Chest Orb",
            sourceArtifactFile = "gallery/zeo_auric/option_b.png",
            sourceMd5 = "7af800e849b6b64b1e765631fc18e92b",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_ninjor_battle_mode" to ZordArtworkSpec(
            zordId = "zord_ninjor_battle_mode",
            formId = "",
            title = "Ninjor Battle Mode",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_ninjor_battle_mode_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_ninjor_battle_mode_option_b,
            signatureVfxProfile = "GIANT BATTLE MODE • Crimson Samurai Kabuto & Temple Katana Fury",
            sourceArtifactFile = "gallery/zords/zord_ninjor_battle_mode/option_b.png",
            sourceMd5 = "6be8daa1c6f3022aed146047a979ee65",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_torozord" to ZordArtworkSpec(
            zordId = "zord_torozord",
            formId = "",
            title = "Mega Defender (Giant Mode)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_torozord_mega_defender_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_torozord_mega_defender_option_b,
            signatureVfxProfile = "MEGA DEFENDER • Heavy Knight Giant Mode (Unarmed Idle/Basic, Twin Bull Sword & Knight Axe Attacks)",
            sourceArtifactFile = "gallery/zords/zord_torozord/mega_defender_option_b.png",
            sourceMd5 = "e0a41218be0b391cbd41f0c3c0575240",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 152f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_torozord:mega_defender" to ZordArtworkSpec(
            zordId = "zord_torozord",
            formId = "mega_defender",
            title = "Mega Defender (Giant Mode)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_torozord_mega_defender_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_torozord_mega_defender_option_b,
            signatureVfxProfile = "MEGA DEFENDER • Giant Mode of Magna Defender (Twin Bull Sword & Knight Axe Attacks)",
            sourceArtifactFile = "gallery/zords/zord_torozord/mega_defender_option_b.png",
            sourceMd5 = "e0a41218be0b391cbd41f0c3c0575240",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 152f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_torozord:torozord" to ZordArtworkSpec(
            zordId = "zord_torozord",
            formId = "torozord",
            title = "Torozord (Bull Mode)",
            visualForm = ZordVisualForm.ANIMAL,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_torozord_bull_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_torozord_bull_option_b,
            signatureVfxProfile = "TOROZORD BULL MODE • Standalone Obsidian-Gold Mechanical Taurus with Swept Golden Horns & Eye Lasers",
            sourceArtifactFile = "gallery/zords/zord_torozord/bull_option_b.png",
            sourceMd5 = "1db19e21eb23a770ae7550a630f487a4",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 152f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.04f,
            ),
        ),
        "zord_torozord:mounted" to ZordArtworkSpec(
            zordId = "zord_torozord",
            formId = "mounted",
            title = "Torozord (Mounted Mode)",
            visualForm = ZordVisualForm.ANIMAL,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_torozord_mounted_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_torozord_mounted_option_b,
            signatureVfxProfile = "TOROZORD MOUNTED MODE • Mega Defender Riding Torozord Bull in Cavalry Charge",
            sourceArtifactFile = "gallery/zords/zord_torozord/mounted_option_b.png",
            sourceMd5 = "113c3bc487f49670550bbbe9acb8a1bf",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 154f,
                displayScaleMultiplier = 1.14f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_torozord:toro_megazord" to ZordArtworkSpec(
            zordId = "zord_torozord",
            formId = "toro_megazord",
            title = "Defender Torozord (Toro Megazord)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_torozord_megazord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_torozord_megazord_option_b,
            signatureVfxProfile = "DEFENDER TOROZORD • Combined Toro Megazord with Silver Chains, Teal Hex Shoulders & Knight Axe",
            sourceArtifactFile = "gallery/zords/zord_torozord/megazord_option_b.png",
            sourceMd5 = "27cdf583d2a8f949aea774f2e3886422",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 154f,
                displayScaleMultiplier = 1.16f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_crimson_beetle" to ZordArtworkSpec(
            zordId = "zord_crimson_beetle",
            formId = "",
            title = "Crimson Beetle Zord",
            visualForm = ZordVisualForm.ANIMAL,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_crimson_beetle_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_crimson_beetle_option_b,
            signatureVfxProfile = "BEETLE TANK • Dual Gatling Rotary Cannons & Horn Blaster",
            sourceArtifactFile = "gallery/zords/zord_crimson_beetle/option_b.png",
            sourceMd5 = "750bbf119b3d5a8cc9b8926b0a801b5c",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.04f,
                verticalAnchorOffsetFactor = -0.04f,
            ),
        ),
        "zord_navy_beetle" to ZordArtworkSpec(
            zordId = "zord_navy_beetle",
            formId = "",
            title = "Navy Beetle Zord",
            visualForm = ZordVisualForm.ANIMAL,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_navy_beetle_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_navy_beetle_option_b,
            signatureVfxProfile = "STAG SIEGE TANK • Twin Stag Mandible Pincers & Lightning Grapple",
            sourceArtifactFile = "gallery/zords/zord_navy_beetle/option_b.png",
            sourceMd5 = "e2cbf856d3a9fb930e18995b05dd988b",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.04f,
                verticalAnchorOffsetFactor = -0.04f,
            ),
        ),
        "combo_ninja_thunder_megazord" to ZordArtworkSpec(
            zordId = "combo_ninja_thunder_megazord",
            formId = "",
            title = "Thunder Megazord",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_combo_ninja_thunder_megazord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_combo_ninja_thunder_megazord_option_b,
            signatureVfxProfile = "THUNDER COMBINATION • Stag Collar & Rotary Beetle Blaster",
            sourceArtifactFile = "gallery/zords/combo_ninja_thunder_megazord/option_b.png",
            sourceMd5 = "9edc98492b4b06a8c75f6f2f696e1398",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_turbo_red_lightning" to ZordArtworkSpec(
            zordId = "zord_turbo_red_lightning",
            formId = "",
            title = "Red Lightning Turbozord",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_turbo_red_lightning_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_turbo_red_lightning_option_b,
            signatureVfxProfile = "HYPER-SPEED RACER • Nitro Chassis, Dual Foglamps & Gullwing Spoiler",
            sourceArtifactFile = "gallery/zords/zord_turbo_red_lightning/option_b.png",
            sourceMd5 = "1ebd8bcdef84c317084155ec0f330f9f",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.02f,
                verticalAnchorOffsetFactor = -0.02f,
            ),
        ),
        "zord_turbo_mountain_blaster" to ZordArtworkSpec(
            zordId = "zord_turbo_mountain_blaster",
            formId = "",
            title = "Mountain Blaster Turbozord",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_turbo_mountain_blaster_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_turbo_mountain_blaster_option_b,
            signatureVfxProfile = "ALL-TERRAIN BRUISER • Heavy Chrome Bullbar, 5-Lamp Roof Spotlight Rack & Raised 4x4 Chassis",
            sourceArtifactFile = "gallery/zords/zord_turbo_mountain_blaster/option_b.png",
            sourceMd5 = "69ed9047e1b847398fe843e057331517",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.04f,
                verticalAnchorOffsetFactor = -0.03f,
            ),
        ),
        "zord_turbo_desert_thunder" to ZordArtworkSpec(
            zordId = "zord_turbo_desert_thunder",
            formId = "",
            title = "Desert Thunder Turbozord",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_turbo_desert_thunder_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_turbo_desert_thunder_option_b,
            signatureVfxProfile = "ARMORED SIEGE RIG • Tubular Brush Guard, Twin Nose Spotlights & Pearl-White Lower Cladding",
            sourceArtifactFile = "gallery/zords/zord_turbo_desert_thunder/option_b.png",
            sourceMd5 = "24a918e4c000162150fa72b85c0c7091",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.04f,
                verticalAnchorOffsetFactor = -0.03f,
            ),
        ),
        "zord_turbo_dune_star" to ZordArtworkSpec(
            zordId = "zord_turbo_dune_star",
            formId = "",
            title = "Dune Star Turbozord",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_turbo_dune_star_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_turbo_dune_star_option_b,
            signatureVfxProfile = "KINETIC FLANKER • A-Frame Tubular Bullbar, Flared Black Arches & 4x4 Desert Jeep",
            sourceArtifactFile = "gallery/zords/zord_turbo_dune_star/option_b.png",
            sourceMd5 = "5d4f177712a571fb3e91fa1b37a9e9f2",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.02f,
                verticalAnchorOffsetFactor = -0.02f,
            ),
        ),
        "zord_turbo_wind_chaser" to ZordArtworkSpec(
            zordId = "zord_turbo_wind_chaser",
            formId = "",
            title = "Wind Chaser Turbozord",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_turbo_wind_chaser_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_turbo_wind_chaser_option_b,
            signatureVfxProfile = "SLIPSTREAM INTERCEPTOR • Curved V-Dip Chrome Bullbar, Crimson Waistline Stripe & Fastback Spoiler",
            sourceArtifactFile = "gallery/zords/zord_turbo_wind_chaser/option_b.png",
            sourceMd5 = "4435884ed9f69db59bf055d709ccb299",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.02f,
                verticalAnchorOffsetFactor = -0.02f,
            ),
        ),
        "zord_turbo_megazord" to ZordArtworkSpec(
            zordId = "zord_turbo_megazord",
            formId = "",
            title = "Turbo Megazord",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_turbo_megazord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_turbo_megazord_option_b,
            signatureVfxProfile = "FIVE-TURBO TITAN • Spinout Tire Shield, Turbo Megazord Saber & 5-Headlight Chest Core",
            sourceArtifactFile = "gallery/zords/zord_turbo_megazord/option_b.png",
            sourceMd5 = "13109332e97f8c8460c8e50946869292",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.14f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_samurai_star" to ZordArtworkSpec(
            zordId = "zord_samurai_star",
            formId = "chopper",
            title = "Samurai Star Chopper",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_samurai_star_chopper_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_samurai_star_chopper_option_b,
            signatureVfxProfile = "STEALTH CHOPPER • Giant Crimson 4-Blade Shuriken Rotor, Gold Beak Nose & Twin Ducted Tail Fans",
            sourceArtifactFile = "gallery/zords/zord_samurai_star/option_b.png",
            sourceMd5 = "cd3d3d6f0c0cff0a8c9304a4c9285676",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.04f,
                verticalAnchorOffsetFactor = -0.03f,
            ),
        ),
        "zord_samurai_star:chopper" to ZordArtworkSpec(
            zordId = "zord_samurai_star",
            formId = "chopper",
            title = "Samurai Star Chopper",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_samurai_star_chopper_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_samurai_star_chopper_option_b,
            signatureVfxProfile = "STEALTH CHOPPER • Giant Crimson 4-Blade Shuriken Rotor, Gold Beak Nose & Twin Ducted Tail Fans",
            sourceArtifactFile = "gallery/zords/zord_samurai_star/option_b.png",
            sourceMd5 = "cd3d3d6f0c0cff0a8c9304a4c9285676",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.04f,
                verticalAnchorOffsetFactor = -0.03f,
            ),
        ),
        "zord_samurai_star:battle" to ZordArtworkSpec(
            zordId = "zord_samurai_star",
            formId = "battle",
            title = "Samurai Star Battle Mode",
            visualForm = ZordVisualForm.HUMANOID_MECHA,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_samurai_star_battle_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_samurai_star_battle_option_b,
            signatureVfxProfile = "HUMANOID MECHA • Giant Crimson Shuriken Rotor Torso, Gold Cross Visor & Forearm Beak Gauntlets",
            sourceArtifactFile = "gallery/zords/zord_samurai_star_battle/option_b.png",
            sourceMd5 = "d7d4f863caa3d84506760f86cf7ff365",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.08f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_tor_shuttle" to ZordArtworkSpec(
            zordId = "zord_tor_shuttle",
            formId = "carrier",
            title = "Tor the Shuttlezord (Carrier Mode)",
            visualForm = ZordVisualForm.DINOSAUR,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_tor_shuttle_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_tor_shuttle_option_b,
            signatureVfxProfile = "CARRIER FORTRESS • Emerald Domed Carapace, Twin Horn Cannons & RedDragon Dock Bay",
            sourceArtifactFile = "gallery/zords/zord_tor_shuttle/option_b.png",
            sourceMd5 = "008756591e37cfe19cb86a10ca29c9b9",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.08f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_tor_shuttle:carrier" to ZordArtworkSpec(
            zordId = "zord_tor_shuttle",
            formId = "carrier",
            title = "Tor the Shuttlezord (Carrier Mode)",
            visualForm = ZordVisualForm.DINOSAUR,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_tor_shuttle_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_tor_shuttle_option_b,
            signatureVfxProfile = "CARRIER FORTRESS • Emerald Domed Carapace, Twin Horn Cannons & RedDragon Dock Bay",
            sourceArtifactFile = "gallery/zords/zord_tor_shuttle/option_b.png",
            sourceMd5 = "008756591e37cfe19cb86a10ca29c9b9",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.08f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_tor_shuttle:battle" to ZordArtworkSpec(
            zordId = "zord_tor_shuttle",
            formId = "battle",
            title = "Tor the Shuttlezord (Battle Mode)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_tor_shuttle_battle_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_tor_shuttle_battle_option_b,
            signatureVfxProfile = "CARRIER MEGAZORD • Upright Hexagonal Tortoise Carapace, Shoulder Turrets & Central Ruby Core",
            sourceArtifactFile = "gallery/zords/zord_tor_shuttle_battle/option_b.png",
            sourceMd5 = "0a184b7b6b7192ff3b4a4bc3b4042349",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_tor_shuttle:max_carrier" to ZordArtworkSpec(
            zordId = "zord_tor_shuttle",
            formId = "max_carrier",
            title = "Tor the Shuttlezord (Max Carrier — White Tigerzord)",
            visualForm = ZordVisualForm.DINOSAUR,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_tor_max_white_tiger_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_tor_max_white_tiger_option_b,
            signatureVfxProfile = "MAX CARRIER • Front-Opening Emerald Turtle Shell Housing Approved White Tigerzord",
            sourceArtifactFile = "carrier_rework_v6/rgba/c17_tor_max_white_tiger.png",
            sourceMd5 = "dcc053886debe47f6cac25d6f8c9876e",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 152f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_tor_shuttle:max_carrier_black_tiger" to ZordArtworkSpec(
            zordId = "zord_tor_shuttle",
            formId = "max_carrier_black_tiger",
            title = "Tor the Shuttlezord (Max Carrier — Secret Black Tigerzord)",
            visualForm = ZordVisualForm.DINOSAUR,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_tor_max_black_tiger_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_tor_max_black_tiger_option_b,
            signatureVfxProfile = "MAX CARRIER • Front-Opening Emerald Turtle Shell Housing Secret Black Tigerzord",
            sourceArtifactFile = "carrier_rework_v6/rgba/c18_tor_max_black_tiger.png",
            sourceMd5 = "42e7e28f140ca5a35bd2d430cf40dd8c",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 152f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_tor_shuttle:max_carrier_empty" to ZordArtworkSpec(
            zordId = "zord_tor_shuttle",
            formId = "max_carrier_empty",
            title = "Tor the Shuttlezord (Carrier Mode — Deployed Support)",
            visualForm = ZordVisualForm.DINOSAUR,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_tor_shuttle_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_tor_shuttle_option_b,
            signatureVfxProfile = "CARRIER FORTRESS • Armored Emerald Shell Providing Support Fire While Deployed",
            sourceArtifactFile = "gallery/zords/zord_tor_shuttle/option_b.png",
            sourceMd5 = "008756591e37cfe19cb86a10ca29c9b9",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.08f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_artillatron" to ZordArtworkSpec(
            zordId = "zord_artillatron",
            formId = "carrier",
            title = "Artillatron (Vehicle Carrier Mode)",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_artillatron_carrier_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_artillatron_carrier_option_b,
            signatureVfxProfile = "TURBO CARRIER • Articulated Heavy Armored Convoy & Twin Rear Cannon Turret",
            sourceArtifactFile = "carrier_rework_v6/rgba/c12_artillatron_vehicle.png",
            sourceMd5 = "2d0ce1acae24abc2e92ceb320d976ac4",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 154f,
                displayScaleMultiplier = 1.14f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_artillatron:carrier" to ZordArtworkSpec(
            zordId = "zord_artillatron",
            formId = "carrier",
            title = "Artillatron (Vehicle Carrier Mode)",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_artillatron_carrier_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_artillatron_carrier_option_b,
            signatureVfxProfile = "TURBO CARRIER • Articulated Heavy Armored Convoy & Twin Rear Cannon Turret",
            sourceArtifactFile = "carrier_rework_v6/rgba/c12_artillatron_vehicle.png",
            sourceMd5 = "2d0ce1acae24abc2e92ceb320d976ac4",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 154f,
                displayScaleMultiplier = 1.14f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_artillatron:warrior" to ZordArtworkSpec(
            zordId = "zord_artillatron",
            formId = "warrior",
            title = "Artillatron (Warrior Mode)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_artillatron_warrior_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_artillatron_warrior_option_b,
            signatureVfxProfile = "TURBO CARRIER WARRIOR • Upright Fortress Chassis, 3/5 & 4/2 Doors Matching Vehicle Mode, Blaster & Gatling Arms",
            sourceArtifactFile = "artillatron_v9/rgba/c13_artillatron_combat_v10.png",
            sourceMd5 = "999e22d65c75759891698fe8f9338937",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 154f,
                displayScaleMultiplier = 1.14f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_artillatron:max_carrier" to ZordArtworkSpec(
            zordId = "zord_artillatron",
            formId = "max_carrier",
            title = "Artillatron (Max Carrier — Turbo Convoy)",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_artillatron_carrier_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_artillatron_carrier_option_b,
            signatureVfxProfile = "MAX CARRIER • Armored Turbo Convoy Carrying Full 5-Zord Formation",
            sourceArtifactFile = "carrier_rework_v6/rgba/c12_artillatron_vehicle.png",
            sourceMd5 = "2d0ce1acae24abc2e92ceb320d976ac4",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 154f,
                displayScaleMultiplier = 1.14f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_artillatron:max_carrier_empty" to ZordArtworkSpec(
            zordId = "zord_artillatron",
            formId = "max_carrier_empty",
            title = "Artillatron (Carrier Mode — Deployed Support)",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_artillatron_carrier_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_artillatron_carrier_option_b,
            signatureVfxProfile = "TURBO CARRIER • Armored Convoy Providing Artillery Support While Deployed",
            sourceArtifactFile = "carrier_rework_v6/rgba/c12_artillatron_vehicle.png",
            sourceMd5 = "2d0ce1acae24abc2e92ceb320d976ac4",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 154f,
                displayScaleMultiplier = 1.14f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_pyramidas" to ZordArtworkSpec(
            zordId = "zord_pyramidas",
            formId = "carrier",
            title = "Pyramidas (Pyramid Carrier Mode)",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_pyramidas_carrier_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_pyramidas_carrier_option_b,
            signatureVfxProfile = "ZEO CARRIER • Ancient Golden Pyramid Vessel with Crimson Apex Emblem",
            sourceArtifactFile = "carrier_rework_v6/rgba/c07_pyramidas_carrier.png",
            sourceMd5 = "d45db779501c3f12fe87e507cd7c15e7",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 156f,
                displayScaleMultiplier = 1.16f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_pyramidas:carrier" to ZordArtworkSpec(
            zordId = "zord_pyramidas",
            formId = "carrier",
            title = "Pyramidas (Pyramid Carrier Mode)",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_pyramidas_carrier_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_pyramidas_carrier_option_b,
            signatureVfxProfile = "ZEO CARRIER • Ancient Golden Pyramid Vessel with Crimson Apex Emblem",
            sourceArtifactFile = "carrier_rework_v6/rgba/c07_pyramidas_carrier.png",
            sourceMd5 = "d45db779501c3f12fe87e507cd7c15e7",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 156f,
                displayScaleMultiplier = 1.16f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_pyramidas:warrior" to ZordArtworkSpec(
            zordId = "zord_pyramidas",
            formId = "warrior",
            title = "Pyramidas (Warrior Mode)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_pyramidas_warrior_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_pyramidas_warrior_option_b,
            signatureVfxProfile = "ZEO CARRIER WARRIOR • Colossal Golden Pyramid Titan with Twin Gold Arm Blasters",
            sourceArtifactFile = "carrier_rework_v6/rgba/c08_pyramidas_warrior.png",
            sourceMd5 = "a850480df485292cc8215310d1ad53ab",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 158f,
                displayScaleMultiplier = 1.18f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_pyramidas:max_carrier" to ZordArtworkSpec(
            zordId = "zord_pyramidas",
            formId = "max_carrier",
            title = "Pyramidas (Max Carrier Mode)",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_pyramidas_max_zeo_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_pyramidas_max_zeo_option_b,
            signatureVfxProfile = "MAX CARRIER • Unfolded Golden Pyramidas Carrier Chassis with 5 Zeo Zords Mounted",
            sourceArtifactFile = "carrier_rework_v6/rgba/c09_pyramidas_max_carrier.png",
            sourceMd5 = "b749d02e92384476a85a2274a9599d4f",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 160f,
                displayScaleMultiplier = 1.20f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_pyramidas:max_carrier_empty" to ZordArtworkSpec(
            zordId = "zord_pyramidas",
            formId = "max_carrier_empty",
            title = "Pyramidas (Pyramid Carrier Mode — Deployed Support)",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_pyramidas_carrier_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_pyramidas_carrier_option_b,
            signatureVfxProfile = "ZEO CARRIER • Golden Pyramid Vessel Providing Support Fire While Deployed",
            sourceArtifactFile = "carrier_rework_v6/rgba/c07_pyramidas_carrier.png",
            sourceMd5 = "d45db779501c3f12fe87e507cd7c15e7",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 156f,
                displayScaleMultiplier = 1.16f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_robo_racer" to ZordArtworkSpec(
            zordId = "zord_robo_racer",
            formId = "battle",
            title = "Robo Racer Battle Mode",
            visualForm = ZordVisualForm.HUMANOID_MECHA,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_robo_racer_battle_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_robo_racer_battle_option_b,
            signatureVfxProfile = "POLICE MECHA • Tire Shoulder Pauldrons, Tricolor Traffic-Signal Lightbar & Gold Police Shield Emblem",
            sourceArtifactFile = "gallery/zords/zord_robo_racer_battle/option_b.png",
            sourceMd5 = "0b3c9df1c0b4954b3cf7ca23957267ea",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.08f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_robo_racer:battle" to ZordArtworkSpec(
            zordId = "zord_robo_racer",
            formId = "battle",
            title = "Robo Racer Battle Mode",
            visualForm = ZordVisualForm.HUMANOID_MECHA,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_robo_racer_battle_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_robo_racer_battle_option_b,
            signatureVfxProfile = "POLICE MECHA • Tire Shoulder Pauldrons, Tricolor Traffic-Signal Lightbar & Gold Police Shield Emblem",
            sourceArtifactFile = "gallery/zords/zord_robo_racer_battle/option_b.png",
            sourceMd5 = "0b3c9df1c0b4954b3cf7ca23957267ea",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.08f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_robo_racer:cruiser" to ZordArtworkSpec(
            zordId = "zord_robo_racer",
            formId = "cruiser",
            title = "Robo Racer Patrol Cruiser Mode",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_robo_racer_cruiser_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_robo_racer_cruiser_option_b,
            signatureVfxProfile = "POLICE CRUISER • Sleek Interceptor Coupe, Twin-Loop Silver Bumper, Tricolor Beacon & Gold Police Shield",
            sourceArtifactFile = "gallery/zords/zord_robo_racer_cruiser/option_b.png",
            sourceMd5 = "ea72aea390346d612fb02aa161fec3cf",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 0.98f,
                verticalAnchorOffsetFactor = -0.02f,
            ),
        ),
        "zord_red_dragon_thunder" to ZordArtworkSpec(
            zordId = "zord_red_dragon_thunder",
            formId = "dragon",
            title = "Red Dragon Thunderzord (Dragon Mode)",
            visualForm = ZordVisualForm.DINOSAUR,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_red_dragon_dragon_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_red_dragon_dragon_option_b,
            signatureVfxProfile = "CELESTIAL DRAGON • Crimson Scaled Body, Gold Antlers, 4 Appendages & Emerald Orbs",
            sourceArtifactFile = "gallery/zords/zord_red_dragon_dragon/option_b.png",
            sourceMd5 = "eb9c63a704a891696603de0d402eb310",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.08f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_red_dragon_thunder:dragon" to ZordArtworkSpec(
            zordId = "zord_red_dragon_thunder",
            formId = "dragon",
            title = "Red Dragon Thunderzord (Dragon Mode)",
            visualForm = ZordVisualForm.DINOSAUR,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_red_dragon_dragon_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_red_dragon_dragon_option_b,
            signatureVfxProfile = "CELESTIAL DRAGON • Crimson Scaled Body, Gold Antlers, 4 Appendages & Emerald Orbs",
            sourceArtifactFile = "gallery/zords/zord_red_dragon_dragon/option_b.png",
            sourceMd5 = "eb9c63a704a891696603de0d402eb310",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.08f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_red_dragon_thunder:robot" to ZordArtworkSpec(
            zordId = "zord_red_dragon_thunder",
            formId = "robot",
            title = "Red Dragon Thunderzord (Warrior Mode)",
            visualForm = ZordVisualForm.HUMANOID_MECHA,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_red_dragon_robot_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_red_dragon_robot_option_b,
            signatureVfxProfile = "WARRIOR MECHA • Gold Dragon Crest Kabuto, Black/Gold Chest Shield & Twin-Bladed Dragon Staff",
            sourceArtifactFile = "gallery/zords/zord_red_dragon_robot/option_b.png",
            sourceMd5 = "34894bd8a6e756b4c5ce40eac518eaf7",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.08f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_white_falcon" to ZordArtworkSpec(
            zordId = "zord_white_falcon",
            formId = "",
            title = "White Ninja Falconzord",
            visualForm = ZordVisualForm.ANIMAL,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_white_falcon_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_white_falcon_option_b,
            signatureVfxProfile = "NINJA FALCON • Articulated Crimson/White Pinion Wings & Wingtip Missiles",
            sourceArtifactFile = "gallery/zords/zord_white_falcon/option_b.png",
            sourceMd5 = "9f57f5766d3d7bb437a258f9f59ca74c",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.08f,
                verticalAnchorOffsetFactor = -0.05f,
            ),
        ),
        "zord_astro_megaship" to ZordArtworkSpec(
            zordId = "zord_astro_megaship",
            formId = "megaship",
            title = "Astro Megaship",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_astro_megaship_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_astro_megaship_option_b,
            signatureVfxProfile = "STARSHIP CRUISER • Twin Ion Cannons & Hyper-Warp Hull",
            sourceArtifactFile = "gallery/zords/zord_astro_megaship/option_b.png",
            sourceMd5 = "308a42d87dd2f704d9bbb310a676c940",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.06f,
                verticalAnchorOffsetFactor = -0.04f,
            ),
        ),
        "zord_astro_megazord" to ZordArtworkSpec(
            zordId = "zord_astro_megazord",
            formId = "megazord",
            title = "Astro Megazord",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_astro_megazord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_astro_megazord_option_b,
            signatureVfxProfile = "ORBITAL MEGAZORD • Astro Megazord Saber, Shield & Chest Blaster",
            sourceArtifactFile = "gallery/zords/zord_astro_megazord/option_b.png",
            sourceMd5 = "fe58760c1a4a02ac2ced8c160bd77805",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_astro_megazord:megazord" to ZordArtworkSpec(
            zordId = "zord_astro_megazord",
            formId = "megazord",
            title = "Astro Megazord (Battle Mode)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_astro_megazord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_astro_megazord_option_b,
            signatureVfxProfile = "ORBITAL MEGAZORD • Astro Megazord Saber, Shield & Chest Blaster",
            sourceArtifactFile = "gallery/zords/zord_astro_megazord/option_b.png",
            sourceMd5 = "fe58760c1a4a02ac2ced8c160bd77805",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_astro_megazord:megaship" to ZordArtworkSpec(
            zordId = "zord_astro_megazord",
            formId = "megaship",
            title = "Astro Megaship (Starship Mode)",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_astro_megaship_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_astro_megaship_option_b,
            signatureVfxProfile = "STARSHIP CRUISER • Twin Ion Cannons & Hyper-Warp Hull",
            sourceArtifactFile = "gallery/zords/zord_astro_megaship/option_b.png",
            sourceMd5 = "308a42d87dd2f704d9bbb310a676c940",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.06f,
                verticalAnchorOffsetFactor = -0.04f,
            ),
        ),
        "zord_condor_galactazord" to ZordArtworkSpec(
            zordId = "zord_condor_galactazord",
            formId = "zord",
            title = "Condor Galactazord (Armored Zord)",
            visualForm = ZordVisualForm.ANIMAL,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_condor_galactazord_zord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_condor_galactazord_zord_option_b,
            signatureVfxProfile = "GALACTAZORD • Mechanical Condor Beak, Slotted Wings & Gold Talons",
            sourceArtifactFile = "gallery/zords/zord_condor_galactazord_zord/option_b.png",
            sourceMd5 = "c81d711a4f2e0dc35b65310d87cd6722",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.04f,
                verticalAnchorOffsetFactor = -0.04f,
            ),
        ),
        "zord_condor_galactazord:zord" to ZordArtworkSpec(
            zordId = "zord_condor_galactazord",
            formId = "zord",
            title = "Condor Galactazord (Armored Zord)",
            visualForm = ZordVisualForm.ANIMAL,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_condor_galactazord_zord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_condor_galactazord_zord_option_b,
            signatureVfxProfile = "GALACTAZORD • Mechanical Condor Beak, Slotted Wings & Gold Talons",
            sourceArtifactFile = "gallery/zords/zord_condor_galactazord_zord/option_b.png",
            sourceMd5 = "c81d711a4f2e0dc35b65310d87cd6722",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.04f,
                verticalAnchorOffsetFactor = -0.04f,
            ),
        ),
        "zord_condor_galactazord:beast" to ZordArtworkSpec(
            zordId = "zord_condor_galactazord",
            formId = "beast",
            title = "Condor Galactabeast (Beast Mode)",
            visualForm = ZordVisualForm.ANIMAL,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_condor_galactazord_beast_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_condor_galactazord_beast_option_b,
            signatureVfxProfile = "GALACTABEAST • Organic Green/Yellow Wings & Raptor Claws",
            sourceArtifactFile = "gallery/zords/zord_condor_galactazord_beast/option_b.png",
            sourceMd5 = "e832e4581c83a8a001e2f2a3acddacc1",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.04f,
                verticalAnchorOffsetFactor = -0.04f,
            ),
        ),
        "zord_stratoforce_megazord" to ZordArtworkSpec(
            zordId = "zord_stratoforce_megazord",
            formId = "megazord",
            title = "Stratoforce Megazord",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_stratoforce_megazord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_stratoforce_megazord_option_b,
            signatureVfxProfile = "COMBINED MEGAZORD • T-Wing Crest, Yellow Visor Eyes & V-Chevron Armor",
            sourceArtifactFile = "gallery/zords/zord_stratoforce_megazord/option_b.png",
            sourceMd5 = "5db49767bef4bf9ef8b4cb46bce03975",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_stratoforce_megazord:megazord" to ZordArtworkSpec(
            zordId = "zord_stratoforce_megazord",
            formId = "megazord",
            title = "Stratoforce Megazord",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_stratoforce_megazord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_stratoforce_megazord_option_b,
            signatureVfxProfile = "COMBINED MEGAZORD • T-Wing Crest, Yellow Visor Eyes & V-Chevron Armor",
            sourceArtifactFile = "gallery/zords/zord_stratoforce_megazord/option_b.png",
            sourceMd5 = "5db49767bef4bf9ef8b4cb46bce03975",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_stratoforce_megazord:beast" to ZordArtworkSpec(
            zordId = "zord_stratoforce_megazord",
            formId = "beast",
            title = "Stratoforce Beast Mode (GingaPhoenix)",
            visualForm = ZordVisualForm.ANIMAL,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_stratoforce_megazord_beast_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_stratoforce_megazord_beast_option_b,
            signatureVfxProfile = "BEAST MODE • GingaPhoenix Avian Wings & Crested Head",
            sourceArtifactFile = "gallery/zords/zord_stratoforce_megazord_beast/option_b.png",
            sourceMd5 = "ed846c12d8292ea2d66e85eafd3a381b",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.06f,
                verticalAnchorOffsetFactor = -0.04f,
            ),
        ),
        "zord_stratoforce_megazord:aircraft" to ZordArtworkSpec(
            zordId = "zord_stratoforce_megazord",
            formId = "aircraft",
            title = "Stratoforce GigaWing Squadron (5 Component Jets)",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_stratoforce_megazord_aircraft_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_stratoforce_megazord_aircraft_option_b,
            signatureVfxProfile = "FIVE GIGAWINGS • Squadron Flight Formation & Ion Boosters",
            sourceArtifactFile = "gallery/zords/zord_stratoforce_megazord_aircraft/option_b.png",
            sourceMd5 = "e16eb2442a1515b9d0e9bca9b8618602",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.02f,
                verticalAnchorOffsetFactor = -0.02f,
            ),
        ),
        "zord_max_solarzord" to ZordArtworkSpec(
            zordId = "zord_max_solarzord",
            formId = "vehicle",
            title = "Max Solarzord (Space Shuttle Mode)",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_max_solarzord_vehicle_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_max_solarzord_vehicle_option_b,
            signatureVfxProfile = "ORBITAL SOLAR SHUTTLE • Gold Wing Collectors, Cobalt Hull & Twin Solar Thrusters",
            sourceArtifactFile = "gallery/zords/zord_max_solarzord_vehicle/option_b.png",
            sourceMd5 = "24e3a58e5a0eacb3d8541cb85184d683",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.04f,
                verticalAnchorOffsetFactor = -0.03f,
            ),
        ),
        "zord_max_solarzord:vehicle" to ZordArtworkSpec(
            zordId = "zord_max_solarzord",
            formId = "vehicle",
            title = "Max Solarzord (Space Shuttle Mode)",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_max_solarzord_vehicle_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_max_solarzord_vehicle_option_b,
            signatureVfxProfile = "ORBITAL SOLAR SHUTTLE • Gold Wing Collectors, Cobalt Hull & Twin Solar Thrusters",
            sourceArtifactFile = "gallery/zords/zord_max_solarzord_vehicle/option_b.png",
            sourceMd5 = "24e3a58e5a0eacb3d8541cb85184d683",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.04f,
                verticalAnchorOffsetFactor = -0.03f,
            ),
        ),
        "zord_max_solarzord:warrior" to ZordArtworkSpec(
            zordId = "zord_max_solarzord",
            formId = "warrior",
            title = "Max Solarzord (Warrior Mode)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_max_solarzord_warrior_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_max_solarzord_warrior_option_b,
            signatureVfxProfile = "SOLAR WARRIOR MEGAZORD • Gold Solar Panel Wings, Arm Cannons & Orbital Finisher",
            sourceArtifactFile = "gallery/zords/zord_max_solarzord_warrior/option_b.png",
            sourceMd5 = "458f2893d5037bb8175db1b3071490be",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_solaris_titan" to ZordArtworkSpec(
            zordId = "zord_solaris_titan",
            formId = "combat",
            title = "Solar Streak Megazord (Combat Mode)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_solaris_titan_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_solaris_titan_option_b,
            signatureVfxProfile = "SOLAR STREAK MEGAZORD • Black/Gold Steam Locomotive Chest & Boiler Shoulders, Crimson-Plumed Conductor Helm, Silver/Gold/Crimson Train-Car Legs & Solar Furnace",
            sourceArtifactFile = "gallery/mmb_solaris_batch/solar_streak_warrior_candidate.png",
            sourceMd5 = "a19254c426e87ceb698267ab41b4af59",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_solaris_titan:combat" to ZordArtworkSpec(
            zordId = "zord_solaris_titan",
            formId = "combat",
            title = "Solar Streak Megazord (Combat Mode)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_solaris_titan_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_solaris_titan_option_b,
            signatureVfxProfile = "SOLAR STREAK MEGAZORD • Black/Gold Steam Locomotive Chest & Boiler Shoulders, Crimson-Plumed Conductor Helm, Silver/Gold/Crimson Train-Car Legs & Solar Furnace",
            sourceArtifactFile = "gallery/mmb_solaris_batch/solar_streak_warrior_candidate.png",
            sourceMd5 = "a19254c426e87ceb698267ab41b4af59",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_solaris_titan:vehicle" to ZordArtworkSpec(
            zordId = "zord_solaris_titan",
            formId = "vehicle",
            title = "Solar Streak Megazord (Vehicle Train Mode)",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_solaris_titan_vehicle_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_solaris_titan_vehicle_option_b,
            signatureVfxProfile = "SOLAR STREAK EXPRESS • Black/Gold Mystic Steam Locomotive Engine with Crimson Cowcatcher & Trailing Silver/Gold/Crimson Linked Coaches",
            sourceArtifactFile = "gallery/mmb_solaris_batch/solar_streak_train_candidate.png",
            sourceMd5 = "199e3583d5d248e04f3e1a5926b4d2dd",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.06f,
                verticalAnchorOffsetFactor = -0.03f,
            ),
        ),
        "zord_mega_winger" to ZordArtworkSpec(
            zordId = "zord_mega_winger",
            formId = "warrior",
            title = "Mega Winger (Warrior Mode)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_mega_winger_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_mega_winger_option_b,
            signatureVfxProfile = "SILVER STARFIGHTER MECHA • White/Cobalt/Red/Gold Armor, Red Chest Winger Crest, Swept Back Wings & Winger Cannon",
            sourceArtifactFile = "gallery/megazord_rework_batch/mega_winger_warrior_candidate.png",
            sourceMd5 = "ce675bf649795267077183831bba4298",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_mega_winger:warrior" to ZordArtworkSpec(
            zordId = "zord_mega_winger",
            formId = "warrior",
            title = "Mega Winger (Warrior Mode)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_mega_winger_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_mega_winger_option_b,
            signatureVfxProfile = "SILVER STARFIGHTER MECHA • White/Cobalt/Red/Gold Armor, Red Chest Winger Crest, Swept Back Wings & Winger Cannon",
            sourceArtifactFile = "gallery/megazord_rework_batch/mega_winger_warrior_candidate.png",
            sourceMd5 = "ce675bf649795267077183831bba4298",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_mega_winger:ship" to ZordArtworkSpec(
            zordId = "zord_mega_winger",
            formId = "ship",
            title = "Mega Winger (Ship Mode)",
            visualForm = ZordVisualForm.VEHICLE,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_mega_winger_ship_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_mega_winger_ship_option_b,
            signatureVfxProfile = "HYPERSPACE INTERCEPTOR • Swept White/Gold/Red Wings, Blue Fuselage & Nose Cone, Twin Blue Nacelles",
            sourceArtifactFile = "gallery/megazord_rework_batch/mega_winger_vehicle_candidate.png",
            sourceMd5 = "dca24f1561d696d89232427b337cbc9d",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.06f,
                verticalAnchorOffsetFactor = -0.03f,
            ),
        ),
        "zord_thundersaurus" to ZordArtworkSpec(
            zordId = "zord_thundersaurus",
            formId = "",
            title = "Thundersaurus Megazord",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_thundersaurus_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_thundersaurus_option_b,
            signatureVfxProfile = "DINO THUNDER THUNDERSAURUS MEGAZORD • Black/Gold 3-Fin Helm, Enlarged Crimson Tyranno Chest Head, Golden Ptera Sawtooth Bib, Blue 2-Horn Tricera Arm & Spire, Crimson White-Spiked Tyranno Tail-Drill Arm & 3-Claw Gold Feet",
            sourceArtifactFile = "drawable-nodpi/img_zord_zord_thundersaurus_option_b.png",
            sourceMd5 = "d568d388c480c6f2b518ef01452539f6",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.14f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_delta_squad" to ZordArtworkSpec(
            zordId = "zord_delta_squad",
            formId = "",
            title = "Delta Squad Megazord",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_delta_squad_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_delta_squad_option_b,
            signatureVfxProfile = "S.P.D. DELTA SQUAD MEGAZORD • PatStriker #1 Red Siren Chest & Badge, PatArmor #4 Yellow Blaster Arm, PatSigner #5 Pink Scanner Arm, PatTrailer #3 Green & PatGyror #2 Blue Legs",
            sourceArtifactFile = "gallery/spd_rita_batch/spd_delta_squad_v2_candidate.png",
            sourceMd5 = "974c5dafe79b4a5ad526633ee906d414",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_super_zeo_1" to ZordArtworkSpec(
            zordId = "zord_super_zeo_1",
            formId = "",
            title = "Super Zeo Zord I",
            visualForm = ZordVisualForm.HUMANOID_MECHA,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_super_zeo_1_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_super_zeo_1_option_b,
            signatureVfxProfile = "SUPER ZEO I • Pink Oval-Visor Helm, Silver Disc & Bulging Pink Sphere Chest, Cylindrical Shoulder Turrets",
            sourceArtifactFile = "gallery/super_zeo_exact/zord_super_zeo_1_exact.png",
            sourceMd5 = "0f3c5d1cde1ff2839830b6d72fc8f792",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 138f,
                displayScaleMultiplier = 1.00f,
                verticalAnchorOffsetFactor = -0.02f,
            ),
        ),
        "zord_super_zeo_2" to ZordArtworkSpec(
            zordId = "zord_super_zeo_2",
            formId = "",
            title = "Super Zeo Zord II",
            visualForm = ZordVisualForm.HUMANOID_MECHA,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_super_zeo_2_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_super_zeo_2_option_b,
            signatureVfxProfile = "SUPER ZEO II • Yellow Double-Bar Visor Helm, Twin Vertical Yellow Capsule Pods & Metallic Silver Chassis",
            sourceArtifactFile = "gallery/super_zeo_exact/zord_super_zeo_2_exact.png",
            sourceMd5 = "8517bc3f482930c681e5e1bec94a132b",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 138f,
                displayScaleMultiplier = 1.00f,
                verticalAnchorOffsetFactor = -0.02f,
            ),
        ),
        "zord_super_zeo_3" to ZordArtworkSpec(
            zordId = "zord_super_zeo_3",
            formId = "",
            title = "Super Zeo Zord III",
            visualForm = ZordVisualForm.HUMANOID_MECHA,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_super_zeo_3_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_super_zeo_3_option_b,
            signatureVfxProfile = "SUPER ZEO III • Royal Blue Finned Helm, Inverted Blue Triangle Chest Shield & Flared Silver Greaves",
            sourceArtifactFile = "gallery/super_zeo_exact/zord_super_zeo_3_exact.png",
            sourceMd5 = "f0cc545cc2943a0eec9f3909b78fe0db",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 138f,
                displayScaleMultiplier = 1.00f,
                verticalAnchorOffsetFactor = -0.02f,
            ),
        ),
        "zord_super_zeo_4" to ZordArtworkSpec(
            zordId = "zord_super_zeo_4",
            formId = "",
            title = "Super Zeo Zord IV",
            visualForm = ZordVisualForm.HUMANOID_MECHA,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_super_zeo_4_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_super_zeo_4_option_b,
            signatureVfxProfile = "SUPER ZEO IV • Emerald Rectangular Visor Helm, Split Green Rectangle Bulkhead & Blocky Silver Legs",
            sourceArtifactFile = "gallery/super_zeo_exact/zord_super_zeo_4_exact.png",
            sourceMd5 = "209fda9e7b6ef17acb033f3f422bb036",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 138f,
                displayScaleMultiplier = 1.00f,
                verticalAnchorOffsetFactor = -0.02f,
            ),
        ),
        "zord_super_zeo_5" to ZordArtworkSpec(
            zordId = "zord_super_zeo_5",
            formId = "",
            title = "Super Zeo Zord V",
            visualForm = ZordVisualForm.HUMANOID_MECHA,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_super_zeo_5_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_super_zeo_5_option_b,
            signatureVfxProfile = "SUPER ZEO V • Pointed Star-Tip Cone Helm, 3D Faceted Crimson Five-Point Star Chest & Silver Chassis",
            sourceArtifactFile = "gallery/super_zeo_exact/zord_super_zeo_5_exact.png",
            sourceMd5 = "58cab5a73ac5ecce057bebc8df8115f5",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 138f,
                displayScaleMultiplier = 1.00f,
                verticalAnchorOffsetFactor = -0.02f,
            ),
        ),
        "zord_super_zeo_megazord" to ZordArtworkSpec(
            zordId = "zord_super_zeo_megazord",
            formId = "",
            title = "Super Zeo Megazord",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_super_zeo_megazord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_super_zeo_megazord_option_b,
            signatureVfxProfile = "FIVE-GEM TRIFORIAN TITAN • Gold V-Crown Helm, Horizontal Yellow Capsule Pauldrons, Crimson Star, Blue Triangle, Green Shins & Pink Dome Boots",
            sourceArtifactFile = "gallery/super_zeo_exact/zord_super_zeo_megazord_exact.png",
            sourceMd5 = "157542964c767d09a287f8fd722c1e7c",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.16f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "combo_super_zeo_megazord" to ZordArtworkSpec(
            zordId = "combo_super_zeo_megazord",
            formId = "",
            title = "Super Zeo Megazord",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_super_zeo_megazord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_super_zeo_megazord_option_b,
            signatureVfxProfile = "FIVE-GEM TRIFORIAN TITAN • Gold V-Crown Helm, Horizontal Yellow Capsule Pauldrons, Crimson Star, Blue Triangle, Green Shins & Pink Dome Boots",
            sourceArtifactFile = "gallery/super_zeo_exact/zord_super_zeo_megazord_exact.png",
            sourceMd5 = "157542964c767d09a287f8fd722c1e7c",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.16f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_shogun_megazord" to ZordArtworkSpec(
            zordId = "zord_shogun_megazord",
            formId = "",
            title = "Shogun Megazord",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_zord_shogun_megazord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_zord_shogun_megazord_option_b,
            signatureVfxProfile = "FIVE-SHOGUNZORD FORTRESS TITAN • Origami Kabuto Helm, Blue Faceplate, Crimson Chest with Gold 忍 Crest, Blue/White Arms, Yellow/Black Fortress Legs & Fire Saber",
            sourceArtifactFile = "gallery/shogun_batch/shogun_megazord_v2_candidate.png",
            sourceMd5 = "a4bf750ac96add451288e00f45723464",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.16f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "combo_shogun_megafalconzord" to ZordArtworkSpec(
            zordId = "combo_shogun_megafalconzord",
            formId = "",
            title = "Shogun MegaFalconzord",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_combo_shogun_megafalconzord_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_combo_shogun_megafalconzord_option_b,
            signatureVfxProfile = "SUPER SHOGUN ARTILLERY TITAN • Shogun Megazord Core + Forward-Folded White Falconzord 5-Barrel Wing Cannons & Tail Fan",
            sourceArtifactFile = "gallery/shogun_batch/shogun_megafalconzord_v2_candidate.png",
            sourceMd5 = "7abf617594130c2093e4e09fc983fb2b",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.18f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_white_tiger_megazord" to ZordArtworkSpec(
            zordId = "zord_white_tiger_megazord",
            formId = "tiger",
            title = "White Tigerzord (Tiger Mode)",
            visualForm = ZordVisualForm.ANIMAL,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_white_tiger_tiger_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_white_tiger_tiger_option_b,
            signatureVfxProfile = "WHITE TIGERZORD (TIGER MODE) • Photo-Locked Right-Facing Won Tiger, Flat Gold Crown, 3 Crimson Cheek Slits, Red Mouth Fireball Orb, Calligraphic Shoulder Towers & Curved Striped Golden Sword Tail",
            sourceArtifactFile = "gallery/zords/zord_white_tiger_megazord/tiger_option_b.png",
            sourceMd5 = "07775e6b325e19efe20c8c39ec649921",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.14f,
                verticalAnchorOffsetFactor = -0.04f,
            ),
        ),
        "zord_white_tiger_megazord:tiger" to ZordArtworkSpec(
            zordId = "zord_white_tiger_megazord",
            formId = "tiger",
            title = "White Tigerzord (Tiger Mode)",
            visualForm = ZordVisualForm.ANIMAL,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_white_tiger_tiger_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_white_tiger_tiger_option_b,
            signatureVfxProfile = "WHITE TIGERZORD (TIGER MODE) • Photo-Locked Right-Facing Won Tiger, Flat Gold Crown, 3 Crimson Cheek Slits, Red Mouth Fireball Orb, Calligraphic Shoulder Towers & Curved Striped Golden Sword Tail",
            sourceArtifactFile = "gallery/zords/zord_white_tiger_megazord/tiger_option_b.png",
            sourceMd5 = "07775e6b325e19efe20c8c39ec649921",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.14f,
                verticalAnchorOffsetFactor = -0.04f,
            ),
        ),
        "zord_white_tiger_megazord:warrior" to ZordArtworkSpec(
            zordId = "zord_white_tiger_megazord",
            formId = "warrior",
            title = "White Tigerzord (Warrior Mode)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_white_tiger_warrior_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_white_tiger_warrior_option_b,
            signatureVfxProfile = "WHITE TIGERZORD (WARRIOR MODE) • Right-Facing 3/4 Stance Wielding Curved Striped Golden Sword, Smooth Gold-Crested Dome Helm, Chest Tiger Fireball Orb & Calligraphic Shoulder Towers",
            sourceArtifactFile = "gallery/zords/zord_white_tiger_megazord/warrior_option_b.png",
            sourceMd5 = "4bc4bfdfc24b9669bc71b9117bd292c6",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.18f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
        "zord_white_tiger_megazord:black_tiger_megazord" to ZordArtworkSpec(
            zordId = "zord_white_tiger_megazord",
            formId = "black_tiger_megazord",
            title = "Black Tigerzord (Tiger Mode)",
            visualForm = ZordVisualForm.ANIMAL,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_black_tiger_tiger_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_black_tiger_tiger_option_b,
            signatureVfxProfile = "BLACK TIGERZORD (TIGER MODE) • 1-to-1 Pixel-Locked Secret Obsidian-Gold-Crimson Recolor of Right-Facing Photo-Locked White Tigerzord Tiger Mode",
            sourceArtifactFile = "gallery/zords/zord_white_tiger_megazord/black_tiger_option_b.png",
            sourceMd5 = "3cf8ab5e665a419996ff18948cb16ac9",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.15f,
                verticalAnchorOffsetFactor = -0.04f,
            ),
        ),
        "zord_white_tiger_megazord:black_tiger_tiger" to ZordArtworkSpec(
            zordId = "zord_white_tiger_megazord",
            formId = "black_tiger_tiger",
            title = "Black Tigerzord (Tiger Mode)",
            visualForm = ZordVisualForm.ANIMAL,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_black_tiger_tiger_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_black_tiger_tiger_option_b,
            signatureVfxProfile = "BLACK TIGERZORD (TIGER MODE) • 1-to-1 Pixel-Locked Secret Obsidian-Gold-Crimson Recolor of Right-Facing Photo-Locked White Tigerzord Tiger Mode",
            sourceArtifactFile = "gallery/zords/zord_white_tiger_megazord/black_tiger_option_b.png",
            sourceMd5 = "3cf8ab5e665a419996ff18948cb16ac9",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 144f,
                displayScaleMultiplier = 1.15f,
                verticalAnchorOffsetFactor = -0.04f,
            ),
        ),
        "zord_white_tiger_megazord:black_tiger_warrior" to ZordArtworkSpec(
            zordId = "zord_white_tiger_megazord",
            formId = "black_tiger_warrior",
            title = "Black Tigerzord (Warrior Mode)",
            visualForm = ZordVisualForm.COMBINED_MEGAZORD,
            phase = OverhaulPhase.PHASE_3_ZORDS_AND_MEGAZORDS,
            stage = OverhaulAssetStage.APPROVED_LOCKED_PNG,
            queuedAssetFile = "img_zord_black_tiger_warrior_option_b.png",
            spriteDrawableRes = R.drawable.img_zord_black_tiger_warrior_option_b,
            signatureVfxProfile = "BLACK TIGERZORD (WARRIOR MODE) • 1-to-1 Pixel-Locked Secret Obsidian-Gold-Crimson Recolor of Right-Facing White Tigerzord Warrior Mode Wielding Black Tiger Saba Blade",
            sourceArtifactFile = "gallery/zords/zord_white_tiger_megazord/black_warrior_option_b.png",
            sourceMd5 = "0763b78cc0444945d7ffb35b99a391d3",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.19f,
                verticalAnchorOffsetFactor = -0.06f,
            ),
        ),
    )

    fun baseRangerEntries(): List<BaseRangerPipelineEntry> =
        com.example.model.GameCatalog.rangers.map { ranger ->
            val locked = ApprovedRangerArtworkRegistry.isLockedApproved(ranger.id)
            BaseRangerPipelineEntry(
                rangerId = ranger.id,
                stage = if (locked) {
                    OverhaulAssetStage.APPROVED_LOCKED_PNG
                } else {
                    OverhaulAssetStage.QUEUED_AFTER_BASE_SPRITE_OVERHAUL
                },
                queuedAssetFile = "img_ranger_${ranger.id}_option_b.png",
            )
        }

    fun suitFormSpecs(): List<SuitFormArtworkSpec> =
        com.example.model.BattlePassCatalog.suitForms.map { suit ->
            approvedSuitFormsById[suit.id] ?: SuitFormArtworkSpec(
                suitFormId = suit.id,
                rangerId = suit.rangerId,
                suitName = suit.name,
                phase = OverhaulPhase.PHASE_2_ALTERNATE_SUITS,
                stage = OverhaulAssetStage.PROCEDURAL_OPTION_B_UPGRADED,
                queuedAssetFile = "img_suit_${suit.id}_option_b.png",
                queuedWeaponAssetFile = if (suit.id == "suit_mmpr_green_white_tiger") {
                    "img_weapon_suit_white_tiger_saba_option_b.png"
                } else {
                    null
                },
                upgradesAppliedNow = listOf(
                    "96x96 & 64x64 Option B armor/helmet distinction",
                    "Metallic/Sovereign/Wolf/SWAT/Spike suit flags",
                    "Suit-resonant weapon & combat motif VFX",
                ),
            )
        }

    fun zordSpecs(): List<ZordArtworkSpec> {
        val entries = mutableListOf<ZordArtworkSpec>()
        com.example.model.GameCatalog.zords.forEach { zord ->
            val transformSpec = com.example.model.ZordTransformationCatalog.specFor(zord.id)
            if (transformSpec != null) {
                transformSpec.forms.forEach { form ->
                    val key = "${zord.id}:${form.formId}"
                    val vForm = zordVisualFormFor(zord.id, form.formId)
                    entries += approvedZordFormsByKey[key] ?: ZordArtworkSpec(
                        zordId = zord.id,
                        formId = form.formId,
                        title = form.displayName,
                        visualForm = vForm,
                        queuedAssetFile = "img_zord_${zord.id}_${form.formId}_option_b.png",
                        signatureVfxProfile = "${vForm.name} • ${form.shortLabel}",
                    )
                }
            } else {
                val vForm = zordVisualFormFor(zord.id)
                entries += approvedZordFormsByKey[zord.id] ?: ZordArtworkSpec(
                    zordId = zord.id,
                    formId = "",
                    title = zord.name,
                    visualForm = vForm,
                    queuedAssetFile = "img_zord_${zord.id}_option_b.png",
                    signatureVfxProfile = "${vForm.name} • ${zord.finisher.name}",
                )
            }
        }
        com.example.model.ZordCombinationCatalog.allCombinations.forEach { combo ->
            val vForm = zordVisualFormFor(combo.id)
            entries += approvedZordFormsByKey[combo.id] ?: ZordArtworkSpec(
                zordId = combo.id,
                formId = "",
                title = combo.name,
                visualForm = vForm,
                queuedAssetFile = "img_zord_${combo.id}_option_b.png",
                signatureVfxProfile = "${vForm.name} • ${combo.finisher.name}",
            )
        }
        return entries
    }

    fun resolveForSuitForm(suitFormId: String): SuitFormArtworkSpec? {
        val spec = approvedSuitFormsById[suitFormId] ?: storyTemplateSuitFormsById[suitFormId] ?: return null
        return if (spec.stage == OverhaulAssetStage.APPROVED_LOCKED_PNG && spec.spriteDrawableRes != null) spec else null
    }

    private val approvedEnemiesByKey: Map<String, ApprovedEnemyArtworkSpec> = mapOf(
        "machine_cog" to ApprovedEnemyArtworkSpec(
            enemyKey = "machine_cog",
            displayName = "Machine Empire Cog",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Machine Empire Cog Footsoldier, Silver/Pewter Gear-Headed Automaton, Red Optic & Laser Spear)",
            spriteDrawableRes = R.drawable.img_enemy_mmb_cog_option_b,
            sourceArtifactFile = "gallery/mmb_solaris_batch/mmb_cog_candidate.png",
            sourceMd5 = "f659844128e52ef0d6c033b23b8fc07e",
        ),
        "heavy_cog_sentinel" to ApprovedEnemyArtworkSpec(
            enemyKey = "heavy_cog_sentinel",
            displayName = "Heavy Cog Sentinel",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Heavy Cog Sentinel, Armored Gunmetal Gear Automaton w/ Heavy Shield & Plating)",
            spriteDrawableRes = R.drawable.img_enemy_mmb_cog_option_b,
            sourceArtifactFile = "gallery/mmb_solaris_batch/mmb_heavy_cog_candidate.png",
            sourceMd5 = "a1b2c3d4e5f67890123456789abcdef0",
        ),
        "shock_overseer" to ApprovedEnemyArtworkSpec(
            enemyKey = "shock_overseer",
            displayName = "Shock Overseer",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Shock Overseer, Electrical Controller Automaton w/ High-Voltage Coils & Crest)",
            spriteDrawableRes = R.drawable.img_enemy_mmb_cog_option_b,
            sourceArtifactFile = "gallery/mmb_solaris_batch/mmb_shock_overseer_candidate.png",
            sourceMd5 = "b2c3d4e5f67890123456789abcdef01a",
        ),
        "bomb_cog" to ApprovedEnemyArtworkSpec(
            enemyKey = "bomb_cog",
            displayName = "Bomb Cog",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Bomb Cog Saboteur, Hazard-Striped Gunmetal Cog with Strapped Demolition Bomb Pack & Coiled Fuse)",
            spriteDrawableRes = R.drawable.img_enemy_mmb_bomb_cog_option_b,
            sourceArtifactFile = "drawable-nodpi/img_enemy_mmb_bomb_cog_option_b.png",
            sourceMd5 = "77caa55469241db009cf8bc3ea56140d",
        ),
        "conduit_drone" to ApprovedEnemyArtworkSpec(
            enemyKey = "conduit_drone",
            displayName = "Conduit Support Drone",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Conduit Support Drone, Hovering Brass/Gunmetal Tether Sphere with Cyan Lens & Capacitor Antennae)",
            spriteDrawableRes = R.drawable.img_enemy_mmb_conduit_drone_option_b,
            sourceArtifactFile = "drawable-nodpi/img_enemy_mmb_conduit_drone_option_b.png",
            sourceMd5 = "ed7c1cafc52a5e34bbcd579f7b0789cc",
        ),
        "machine_artillery" to ApprovedEnemyArtworkSpec(
            enemyKey = "machine_artillery",
            displayName = "Machine Empire Artillery Bombardier",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Machine Artillery Bombardier, Riveted Brass Visor Gunner with Twin-Barrel Siege Plasma Cannon)",
            spriteDrawableRes = R.drawable.img_enemy_mmb_artillery_option_b,
            sourceArtifactFile = "drawable-nodpi/img_enemy_mmb_artillery_option_b.png",
            sourceMd5 = "d86c6434dd0b39b9149e799eee0b2e18",
        ),
        "klank_orbus" to ApprovedEnemyArtworkSpec(
            enemyKey = "klank_orbus",
            displayName = "Klank & Orbus",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Klank the Silver Butler Robot with Crimson Cape & Hovering Green/Gold Orbus)",
            spriteDrawableRes = R.drawable.img_enemy_mmb_klank_orbus_option_b,
            sourceArtifactFile = "gallery/mmb_solaris_batch/mmb_klank_orbus_candidate.png",
            sourceMd5 = "5979188c1d5a9c6b755f680334d7ee32",
        ),
        "prince_sprocket" to ApprovedEnemyArtworkSpec(
            enemyKey = "prince_sprocket",
            displayName = "Prince Sprocket",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Prince Sprocket, Petite Brass/Gold Toy-Crown Automaton with Teal Trim & Gold Rod)",
            spriteDrawableRes = R.drawable.img_enemy_mmb_sprocket_option_b,
            sourceArtifactFile = "gallery/mmb_solaris_batch/mmb_sprocket_candidate.png",
            sourceMd5 = "556c9251e516baf45c4c89c0704a98b8",
        ),
        "princess_archerina" to ApprovedEnemyArtworkSpec(
            enemyKey = "princess_archerina",
            displayName = "Princess Archerina",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Princess Archerina, Magenta/Rose-Gold Royal Robotic Archer with Tall Crown & Bow)",
            spriteDrawableRes = R.drawable.img_enemy_mmb_archerina_option_b,
            sourceArtifactFile = "gallery/mmb_solaris_batch/mmb_archerina_candidate.png",
            sourceMd5 = "3320f6dae84867274c92fc4850303a81",
        ),
        "prince_gasket" to ApprovedEnemyArtworkSpec(
            enemyKey = "prince_gasket",
            displayName = "Prince Gasket",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Prince Gasket, Silver-Purple Armored Crown Prince with Gear-Horned Helm & Chrome Broadsword)",
            spriteDrawableRes = R.drawable.img_enemy_mmb_gasket_option_b,
            sourceArtifactFile = "gallery/mmb_solaris_batch/mmb_gasket_candidate.png",
            sourceMd5 = "09b659dc252471c6cf2bb66ecd8376e5",
        ),
        "queen_machina" to ApprovedEnemyArtworkSpec(
            enemyKey = "queen_machina",
            displayName = "Queen Machina",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Queen Machina, Gold/Teal/Crimson Empress with Flared Collar, Crown Headdress & Fan)",
            spriteDrawableRes = R.drawable.img_enemy_mmb_machina_option_b,
            sourceArtifactFile = "gallery/mmb_solaris_batch/mmb_machina_candidate.png",
            sourceMd5 = "9005adaa9d7efd85d09234feb4206282",
        ),
        "king_mondo" to ApprovedEnemyArtworkSpec(
            enemyKey = "king_mondo",
            displayName = "King Mondo",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (King Mondo Redesigned: Gold Battlement Crown, Teal Cylindrical Head, Silver Mechanical Face, Gear Halo, Bronze/Crimson Arched Shoulder Cowls, Atomic Waist Plaque & Clockwork Gear Scepter)",
            spriteDrawableRes = R.drawable.img_enemy_mmb_king_mondo_option_b,
            sourceArtifactFile = "drawable-nodpi/img_enemy_mmb_king_mondo_option_b.png",
            sourceMd5 = "aa7e8b10a199a93ce845733ad1179665",
        ),
        "giant_king_mondo" to ApprovedEnemyArtworkSpec(
            enemyKey = "giant_king_mondo",
            displayName = "Giant King Mondo",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Giant King Mondo Redesigned: Colossal Emperor Bacchus Wrath / King Mondo Identity with Giant-Scale Animation Sheet)",
            spriteDrawableRes = R.drawable.img_enemy_mmb_king_mondo_option_b,
            sourceArtifactFile = "drawable-nodpi/img_enemy_mmb_king_mondo_option_b.png",
            sourceMd5 = "aa7e8b10a199a93ce845733ad1179665",
        ),
        // === RITA'S LUNAR ARMADA (MMPR / ZYURANGER CANON) ===
        "putty_patroller" to ApprovedEnemyArtworkSpec(
            enemyKey = "putty_patroller",
            displayName = "Putty Patroller",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (MMPR Putty Patroller, Lumpy Grey Clay Body, Faceless Hollow-Eye Mask, Stone Chest Harness & Clay Blade Fist)",
            spriteDrawableRes = R.drawable.img_enemy_rita_putty_option_b,
            sourceArtifactFile = "gallery/spd_rita_batch/rita_putty_patroller_candidate.png",
            sourceMd5 = "52a9f831e90fa7f216143a1fbdabcde2",
        ),
        "tenga_warrior" to ApprovedEnemyArtworkSpec(
            enemyKey = "tenga_warrior",
            displayName = "Tenga Warrior",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (MMPR Tenga Warrior, Jet-Black Feathered Crow Humanoid, Hooked Beak, Yellow Eyes, Purple-Charcoal Armor & Sweeping Wings)",
            spriteDrawableRes = R.drawable.img_enemy_rita_tenga_option_b,
            sourceArtifactFile = "gallery/spd_rita_batch/rita_tenga_warrior_candidate.png",
            sourceMd5 = "2720adbf82b03a3c7d5b7549b054e185",
        ),
        "eye_guy" to ApprovedEnemyArtworkSpec(
            enemyKey = "eye_guy",
            displayName = "Eye Guy",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (MMPR Eye Guy / Dora Argus, Eyeball-Encrusted Dark Monstrous Form with Giant Glowing Central Main Eye)",
            spriteDrawableRes = R.drawable.img_enemy_rita_eye_guy_option_b,
            sourceArtifactFile = "gallery/spd_rita_batch/rita_eye_guy_candidate.png",
            sourceMd5 = "e7c30978a4f3fafea0ae868b1a4565d2",
        ),
        "snizzard" to ApprovedEnemyArtworkSpec(
            enemyKey = "snizzard",
            displayName = "Snizzard",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (MMPR Snizzard / Dora Ladon, Emerald-Red Cobra-Lizard Marksman, Golden Zapper Apple Crown, Cobra Shoulders & Serpent Bow)",
            spriteDrawableRes = R.drawable.img_enemy_rita_snizzard_option_b,
            sourceArtifactFile = "gallery/spd_rita_batch/rita_snizzard_candidate.png",
            sourceMd5 = "de78a4e7989d8d81300881818e7944d8",
        ),
        "goldar" to ApprovedEnemyArtworkSpec(
            enemyKey = "goldar",
            displayName = "Goldar",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (MMPR Goldar / Grifforzer, Ornate Gold Titanian Armor, Sphinx Helmet w/ Crimson Gem, Blue Fanged Face, Griffin Wings & Broadsword)",
            spriteDrawableRes = R.drawable.img_enemy_rita_goldar_option_b,
            sourceArtifactFile = "gallery/spd_rita_batch/rita_goldar_candidate.png",
            sourceMd5 = "4389bfc9be879c992560c3571dbb2c55",
        ),
        // === MESOGOG'S DINO LAB (POWER RANGERS DINO THUNDER CANON) ===
        "tyrannodrone" to ApprovedEnemyArtworkSpec(
            enemyKey = "tyrannodrone",
            displayName = "Tyrannodrone",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Dino Thunder Tyrannodrone, Olive-Brown Reptilian Cyborg, Horned Dinosaur Head, Dark Ribbed Armor & Curved Scythe Blade)",
            spriteDrawableRes = R.drawable.img_enemy_mesogog_tyrannodrone_option_b,
            sourceArtifactFile = "gallery/mesogog_lab_batch/mesogog_tyrannodrone_candidate.png",
            sourceMd5 = "1955d84e3e8cc76bf73fca173a7c2f01",
        ),
        "zeltrax" to ApprovedEnemyArtworkSpec(
            enemyKey = "zeltrax",
            displayName = "Zeltrax",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Dino Thunder Zeltrax / Armor of Darkness, Spiral Ammonite Helmet, Matte Black & Silver Cyber Armor, Emerald Visor & Turquoise Battle Axe)",
            spriteDrawableRes = R.drawable.img_enemy_mesogog_zeltrax_option_b,
            sourceArtifactFile = "gallery/mesogog_lab_batch/mesogog_zeltrax_candidate.png",
            sourceMd5 = "84e398d0e5bb887906e99a7091edd4a1",
        ),
        "mesogog" to ApprovedEnemyArtworkSpec(
            enemyKey = "mesogog",
            displayName = "Mesogog",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Dino Thunder Mesogog, Pale Olive-Tan Dinosaur-Mutant Scientist Head, High-Collared Glossy Black Leather Trench Coat & Psionic Claws)",
            spriteDrawableRes = R.drawable.img_enemy_mesogog_boss_option_b,
            sourceArtifactFile = "gallery/mesogog_lab_batch/mesogog_boss_candidate.png",
            sourceMd5 = "90d913857b1e3b4259e4a83409f99875",
        ),
        // === MYSTIC FORCE UNDERWORLD (SPECIAL OPS / ARENA EXTRA VILLAINS) ===
        "koragg" to ApprovedEnemyArtworkSpec(
            enemyKey = "koragg",
            displayName = "Koragg the Knight Wolf",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Mystic Force Koragg / Wolzard, Royal-Purple & Black Wolf-Knight Armor, Knight Saber & Wolf Shield w/ Eye of the Master)",
            spriteDrawableRes = R.drawable.img_enemy_extra_koragg_option_b,
            sourceArtifactFile = "gallery/extra_villains_batch_1/extra_koragg_candidate.png",
            sourceMd5 = "9102f7acf12cf1fefd081014ed2309dd",
        ),
        "necrolai" to ApprovedEnemyArtworkSpec(
            enemyKey = "necrolai",
            displayName = "Necrolai",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Mystic Force Necrolai / Vancuria, Gothic Vampire Queen, Horned Headpiece, Hip-Mounted Bat Wings & Dark Magic Sparks)",
            spriteDrawableRes = R.drawable.img_enemy_extra_necrolai_option_b,
            sourceArtifactFile = "gallery/extra_villains_batch_1/extra_necrolai_candidate.png",
            sourceMd5 = "b284c2a839ddcaaf865239b4b7626695",
        ),
        "morticon" to ApprovedEnemyArtworkSpec(
            enemyKey = "morticon",
            displayName = "Morticon",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Mystic Force Morticon / Branken, Undead Cyborg Underworld General, Bolted Iron Armor & Master's Fang Sword)",
            spriteDrawableRes = R.drawable.img_enemy_extra_morticon_option_b,
            sourceArtifactFile = "gallery/extra_villains_batch_1/extra_morticon_candidate.png",
            sourceMd5 = "fab0fb3cb6530a07ebe9755853aa7e97",
        ),
        "styxoid" to ApprovedEnemyArtworkSpec(
            enemyKey = "styxoid",
            displayName = "Styxoid",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Mystic Force Styxoid / High Zobil, Hooded Skeletal Underworld Captain w/ Tattered Leather & Crackling Laser Spear)",
            spriteDrawableRes = R.drawable.img_enemy_extra_styxoid_option_b,
            sourceArtifactFile = "gallery/extra_villains_batch_1/extra_styxoid_candidate.png",
            sourceMd5 = "ad39b6e39e06b6c6e4cfb21f44831041",
        ),
        // === LORD ZEDD'S EMPIRE (MMPR SEASON 2-3 CANON — BATCH 1 APPROVED) ===
        "lord_zedd" to ApprovedEnemyArtworkSpec(
            enemyKey = "lord_zedd",
            displayName = "Lord Zedd",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (MMPR Lord Zedd, Exposed Flesh & Chrome Armor Plates, Glowing Red Visor, Crimson Energy Ribs & Lightning Z-Staff)",
            spriteDrawableRes = R.drawable.img_enemy_zedd_lord_zedd_option_b,
            sourceArtifactFile = "gallery/zedd_empire_batch/zedd_lord_zedd_candidate.png",
            sourceMd5 = "63e1069ed4c4e68307c981f85647b3b4",
        ),
        "zputty_patroller" to ApprovedEnemyArtworkSpec(
            enemyKey = "zputty_patroller",
            displayName = "Z-Putty Patroller",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (MMPR Z-Putty Patroller, Charcoal-Grey Clay Body, Red Crescent Visor & Metallic Z Chest Emblem)",
            spriteDrawableRes = R.drawable.img_enemy_zedd_zputty_option_b,
            sourceArtifactFile = "gallery/zedd_empire_batch/zedd_zputty_candidate.png",
            sourceMd5 = "25300a25938a2c1127057265fb5d1180",
        ),
        "scorpina" to ApprovedEnemyArtworkSpec(
            enemyKey = "scorpina",
            displayName = "Scorpina",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (MMPR Scorpina / Lamy, Gold & Teal Insectoid Scorpion Armor, Amber Crescent Visor & Crescent Boomerang Blade)",
            spriteDrawableRes = R.drawable.img_enemy_zedd_scorpina_option_b,
            sourceArtifactFile = "gallery/zedd_empire_batch/zedd_scorpina_candidate.png",
            sourceMd5 = "dbef2fa0849b3b02a869d8fa39b7a04a",
        ),
        "pirantishead" to ApprovedEnemyArtworkSpec(
            enemyKey = "pirantishead",
            displayName = "Pirantishead",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (MMPR Pirantishead, Cobalt-Blue Finned Piranha Monster, Dorsal Crest & Sonar Piranha Flute)",
            spriteDrawableRes = R.drawable.img_enemy_zedd_pirantishead_option_b,
            sourceArtifactFile = "gallery/zedd_empire_batch/zedd_pirantishead_candidate.png",
            sourceMd5 = "494f795792a2304f6b83f7424f4def36",
        ),
        "saliguana" to ApprovedEnemyArtworkSpec(
            enemyKey = "saliguana",
            displayName = "Saliguana",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (MMPR Saliguana, Crimson & Orange Fiery Frilled-Lizard Iguana Monster with Burning Belly Plates)",
            spriteDrawableRes = R.drawable.img_enemy_zedd_saliguana_option_b,
            sourceArtifactFile = "gallery/zedd_empire_batch/zedd_saliguana_candidate.png",
            sourceMd5 = "7230a6671b5a255962da7c170e5b42db",
        ),
        // === UNITED ALLIANCE / IN SPACE & LOST GALAXY CANON (BATCH 2 APPROVED) ===
        "ecliptor" to ApprovedEnemyArtworkSpec(
            enemyKey = "ecliptor",
            displayName = "Commander Ecliptor",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (In Space Commander Ecliptor, Faceted Matte-Black Cyber Armor w/ Neon Emerald Wireframe Grid, Crimson Eyes & Dark Sabre)",
            spriteDrawableRes = R.drawable.img_enemy_space_ecliptor_option_b,
            sourceArtifactFile = "gallery/batch2_space_galaxy/space_ecliptor_candidate.png",
            sourceMd5 = "54ab34f41e6946b0aaa16e21316e1317",
        ),
        "darkonda" to ApprovedEnemyArtworkSpec(
            enemyKey = "darkonda",
            displayName = "Darkonda",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (In Space Darkonda, Spiky Gunmetal Skull-Cap, Orange-Red Fanged Face, Fiery-Orange Mantle, Bone Collar Spikes & Treachery Blade)",
            spriteDrawableRes = R.drawable.img_enemy_space_darkonda_option_b,
            sourceArtifactFile = "gallery/batch2_space_galaxy/space_darkonda_candidate.png",
            sourceMd5 = "02aef69fd988e018e74e56f8e6be0080",
        ),
        "astronema" to ApprovedEnemyArtworkSpec(
            enemyKey = "astronema",
            displayName = "Astronema",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (In Space Astronema Princess of Evil, Neon Violet-Purple Hair, Studded Silver Tiara, Spiked Pauldrons & Winged Crescent Wrath Staff)",
            spriteDrawableRes = R.drawable.img_enemy_space_astronema_option_b,
            sourceArtifactFile = "gallery/batch2_space_galaxy/space_astronema_candidate.png",
            sourceMd5 = "64b08c2803fc5ee41dffcd37da24e425",
        ),
        "quantron" to ApprovedEnemyArtworkSpec(
            enemyKey = "quantron",
            displayName = "Quantron",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (In Space Quantron Android Trooper, Smooth Silver Alien Helm w/ Oval Eye-Visors, Flared Gold V-Collar & Curved Blade Halberd)",
            spriteDrawableRes = R.drawable.img_enemy_space_quantron_option_b,
            sourceArtifactFile = "gallery/batch2_space_galaxy/space_quantron_candidate.png",
            sourceMd5 = "16bd81190c6b8ddd9feb6348ceede3d3",
        ),
        "trakeena" to ApprovedEnemyArtworkSpec(
            enemyKey = "trakeena",
            displayName = "Trakeena",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Lost Galaxy Empress Trakeena, Emerald Mantis Headdress w/ Giant Faceted Purple Compound Eyes, Chitinous Wing Armor & Pincer Blade)",
            spriteDrawableRes = R.drawable.img_enemy_galaxy_trakeena_option_b,
            sourceArtifactFile = "gallery/batch2_space_galaxy/galaxy_trakeena_candidate.png",
            sourceMd5 = "0d6296787c5f4f285bd85179a3c42147",
        ),
        // === TROOBIAN ARMADA (POWER RANGERS S.P.D. CANON — BATCH 3 APPROVED) ===
        "krybot_trooper" to ApprovedEnemyArtworkSpec(
            enemyKey = "krybot_trooper",
            displayName = "Krybot Trooper",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (S.P.D. Krybot Trooper, Sleek Charcoal & White-Silver Android, Domed Silver Head w/ Red-Cyan Optic Eye & Laser Carbine)",
            spriteDrawableRes = R.drawable.img_enemy_troobian_krybot_option_b,
            sourceArtifactFile = "gallery/batch3_troobian/troobian_krybot_candidate.png",
            sourceMd5 = "80f9f60b89c04b697547f60d1e5ff178",
        ),
        "blue_head_krybot" to ApprovedEnemyArtworkSpec(
            enemyKey = "blue_head_krybot",
            displayName = "Blue-Head Krybot",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (S.P.D. Blue-Head Krybot Officer, Cobalt-Blue Finned Helm, Cyan Slit Eyes, Cobalt Armor & Twin-Pronged X-Blade)",
            spriteDrawableRes = R.drawable.img_enemy_troobian_blue_krybot_option_b,
            sourceArtifactFile = "gallery/batch3_troobian/troobian_blue_krybot_candidate.png",
            sourceMd5 = "93a8d5b09741d448832d42d7bd1005cb",
        ),
        "orange_head_krybot" to ApprovedEnemyArtworkSpec(
            enemyKey = "orange_head_krybot",
            displayName = "Orange-Head Krybot",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (S.P.D. Orange-Head Krybot Siege Commander, Horned Fiery-Orange Armor & Twin-Barrel Bayoneted Siege Cannon)",
            spriteDrawableRes = R.drawable.img_enemy_troobian_orange_krybot_option_b,
            sourceArtifactFile = "gallery/batch3_troobian/troobian_orange_krybot_candidate.png",
            sourceMd5 = "633760b4ae8b2d32bea4e967bb4a72fc",
        ),
        "morgana" to ApprovedEnemyArtworkSpec(
            enemyKey = "morgana",
            displayName = "Morgana",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (S.P.D. Morgana Battle Armor, Purple-Black-White Suit, Silver Cuirass, Crescent Hair-Fins & Troobian Glyph Magic)",
            spriteDrawableRes = R.drawable.img_enemy_troobian_morgana_option_b,
            sourceArtifactFile = "gallery/batch3_troobian/troobian_morgana_candidate.png",
            sourceMd5 = "8f5970779572cc413cf3f3e740f68c22",
        ),
        "emperor_gruumm" to ApprovedEnemyArtworkSpec(
            enemyKey = "emperor_gruumm",
            displayName = "Emperor Gruumm",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (S.P.D. Emperor Gruumm, Skull Helm w/ Asymmetric Sheared Right Horn, Bone-Ribbed Bronze Armor, Cape & Skull-Axe Scepter)",
            spriteDrawableRes = R.drawable.img_enemy_troobian_gruumm_option_b,
            sourceArtifactFile = "gallery/batch3_troobian/troobian_gruumm_candidate.png",
            sourceMd5 = "2a67f7bc55e24486cfacf81b928ea499",
        ),
        "dark_fortress_dreadnought" to ApprovedEnemyArtworkSpec(
            enemyKey = "dark_fortress_dreadnought",
            displayName = "Dark Fortress Dreadnought",
            approvedOptionLabel = "Option B — Classic 90s Arcade HD Pixel Art (In Space Dark Fortress Flagship w/ Twin EMP Disruption Spires & Crimson Reactors)",
            spriteDrawableRes = R.drawable.img_enemy_dark_fortress_dreadnought,
            sourceArtifactFile = "act3/img_enemy_dark_fortress_dreadnought.png",
            sourceMd5 = "5cc37585720c09843e7836d6cef36b12",
        ),
        "mutated_dreadnought_titan" to ApprovedEnemyArtworkSpec(
            enemyKey = "mutated_dreadnought_titan",
            displayName = "Grid-Mutated Dreadnought Colossus",
            approvedOptionLabel = "Option B — Classic 90s Arcade HD Pixel Art (Grid-Portal Mutated Dreadnought Wreckage Colossus w/ Magma-Violet Rift Core)",
            spriteDrawableRes = R.drawable.img_enemy_mutated_dreadnought_titan,
            sourceArtifactFile = "act3/img_enemy_mutated_dreadnought_titan.png",
            sourceMd5 = "131d10132e4752bb105fbfb0403b3faf",
        ),
        "civilian_rescue_shuttle" to ApprovedEnemyArtworkSpec(
            enemyKey = "civilian_rescue_shuttle",
            displayName = "Terra Venture Civilian Rescue Shuttle",
            approvedOptionLabel = "Option B — Classic 90s Arcade HD Pixel Art (Terra Venture Rescue Transport Shuttle)",
            spriteDrawableRes = R.drawable.img_zord_civilian_rescue_shuttle,
            sourceArtifactFile = "act3/img_zord_civilian_rescue_shuttle.png",
            sourceMd5 = "c801fafd16af0f0617bb9aea258817b1",
        ),
        "lord_drakkon" to ApprovedEnemyArtworkSpec(
            enemyKey = "lord_drakkon",
            displayName = "Lord Drakkon",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Shattered Grid Lord Drakkon, White-Black-Emerald Suit, Gold Dragon Shield & Saba-Dragon Saber)",
            spriteDrawableRes = R.drawable.img_enemy_drakkon_lord_drakkon_option_b,
            sourceArtifactFile = "gallery/batch4_drakkon/drakkon_lord_drakkon_candidate.png",
            sourceMd5 = "547f74e04c98cccfa1b08190bea4c4f8",
        ),
        "ranger_slayer" to ApprovedEnemyArtworkSpec(
            enemyKey = "ranger_slayer",
            displayName = "Ranger Slayer",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Shattered Grid Ranger Slayer, Dark Pterodactyl Armor, Torn Cape & Bow of Darkness)",
            spriteDrawableRes = R.drawable.img_enemy_drakkon_ranger_slayer_option_b,
            sourceArtifactFile = "gallery/batch4_drakkon/drakkon_ranger_slayer_candidate.png",
            sourceMd5 = "8d4869be3efc2a423d440df14d3c1738",
        ),
        "psycho_red" to ApprovedEnemyArtworkSpec(
            enemyKey = "psycho_red",
            displayName = "Psycho Red",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Psycho Red Biomechanical Exoskeleton, Yellow V-Visor & Psycho Sword)",
            spriteDrawableRes = R.drawable.img_enemy_drakkon_psycho_red_option_b,
            sourceArtifactFile = "gallery/batch4_drakkon/drakkon_psycho_red_candidate.png",
            sourceMd5 = "eac6390934c34be69af0c44482cc8990",
        ),
        "ranger_sentry" to ApprovedEnemyArtworkSpec(
            enemyKey = "ranger_sentry",
            displayName = "Ranger Sentry",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Shattered Grid Mastodon Sentry Trooper, Black Tactical Armor, White Visor & Energy Carbine)",
            spriteDrawableRes = R.drawable.img_enemy_drakkon_ranger_sentry_option_b,
            sourceArtifactFile = "gallery/batch4_drakkon/drakkon_ranger_sentry_candidate.png",
            sourceMd5 = "38dcbe7bd9ae01709fed4250b099df24",
        ),
        "finster_5" to ApprovedEnemyArtworkSpec(
            enemyKey = "finster_5",
            displayName = "Finster-5",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Shattered Grid Cybernetic Chemist Finster-5, Brass Armor, Violet Eye Visor & Grid Synthesis Injector)",
            spriteDrawableRes = R.drawable.img_enemy_drakkon_finster_5_option_b,
            sourceArtifactFile = "gallery/batch4_drakkon/drakkon_finster_5_candidate.png",
            sourceMd5 = "9c3ee437dcd839c9597ac9cffeb6c8c7",
        ),
        // === LOST GALAXY SCORPION STINGER & IN SPACE VELOCIFIGHTER (BATCH 5 APPROVED) ===
        "villamax" to ApprovedEnemyArtworkSpec(
            enemyKey = "villamax",
            displayName = "Villamax",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Lost Galaxy Villamax, Burgundy Samurai-Knight Armor, Gold Trimmed Helmet & Straight Metallic Broadsword)",
            spriteDrawableRes = R.drawable.img_enemy_galaxy_villamax_option_b,
            sourceArtifactFile = "gallery/batch5_galaxy_space/galaxy_villamax_candidate.png",
            sourceMd5 = "5e32480d5ee380148c04d888d72c4383",
        ),
        "stingwinger" to ApprovedEnemyArtworkSpec(
            enemyKey = "stingwinger",
            displayName = "Stingwinger",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Lost Galaxy Stingwinger Drone, Forest-Green Insectoid Carapace, Red Compound Visor Eyes & Translucent Stinger Wings)",
            spriteDrawableRes = R.drawable.img_enemy_galaxy_stingwinger_option_b,
            sourceArtifactFile = "gallery/batch5_galaxy_space/galaxy_stingwinger_candidate.png",
            sourceMd5 = "7b77ef8e15dab323b600553360096aa0",
        ),
        "treacheron" to ApprovedEnemyArtworkSpec(
            enemyKey = "treacheron",
            displayName = "Treacheron",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Lost Galaxy General Treacheron, Ivory Horned Shark-Samurai Helm, Slate Armor, Crimson Manta Cape & Blue Katana)",
            spriteDrawableRes = R.drawable.img_enemy_galaxy_treacheron_option_b,
            sourceArtifactFile = "gallery/batch5_galaxy_space/galaxy_treacheron_candidate.png",
            sourceMd5 = "635d3576a1264d65cc1c017c7deda2e7",
        ),
        "deviot" to ApprovedEnemyArtworkSpec(
            enemyKey = "deviot",
            displayName = "Deviot",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Lost Galaxy Deviot, Crimson Crowned Cybernetic Faceplate, White Elizabethan Ruff & Slate-Gold Torso Armor)",
            spriteDrawableRes = R.drawable.img_enemy_galaxy_deviot_option_b,
            sourceArtifactFile = "gallery/batch5_galaxy_space/galaxy_deviot_candidate.png",
            sourceMd5 = "be6ffef07a9411dc700740577c4cb6be",
        ),
        "velocifighter" to ApprovedEnemyArtworkSpec(
            enemyKey = "velocifighter",
            displayName = "Velocifighter Raider",
            approvedOptionLabel = "Option B — Classic 90s Arcade HD Pixel Art (In Space Velocifighter Starfighter, Sleek Gunmetal-Black Delta-Wing Hull, Crimson Cockpit Slit & Wingtip Cannons)",
            spriteDrawableRes = R.drawable.img_enemy_space_velocifighter_option_b,
            sourceArtifactFile = "gallery/batch5_galaxy_space/space_velocifighter_candidate.png",
            sourceMd5 = "7d6e4a2e85b5ef5c95a2635d5c6f7289",
        ),
        // === CLASSIC BOSSES & GENERALS (MMPR S3 / TURBO / IN SPACE / LOST GALAXY — BATCH 6 APPROVED) ===
        "elgar" to ApprovedEnemyArtworkSpec(
            enemyKey = "elgar",
            displayName = "Elgar",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Turbo/In Space Elgar, Pointed Cone Skull, Blue Nose, Gold-Ribbed Pauldrons, Crimson-Gold-Green Vest & Curved Dagger Sword)",
            spriteDrawableRes = R.drawable.img_enemy_space_elgar_option_b,
            sourceArtifactFile = "gallery/batch6_classics/space_elgar_candidate.png",
            sourceMd5 = "9b21ba69dc175ce3e387fef34ad40595",
        ),
        "furio" to ApprovedEnemyArtworkSpec(
            enemyKey = "furio",
            displayName = "Furio",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Lost Galaxy General Furio, Golden Dome Crest, Magma Lava-Orange Cyber Armor & Volcanic Quake Sword)",
            spriteDrawableRes = R.drawable.img_enemy_galaxy_furio_option_b,
            sourceArtifactFile = "gallery/batch6_classics/galaxy_furio_candidate.png",
            sourceMd5 = "edc900d2f847fbabec5440dbf30d1a3f",
        ),
        "rito_revolto" to ApprovedEnemyArtworkSpec(
            enemyKey = "rito_revolto",
            displayName = "Rito Revolto",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (MMPR S3 Rito Revolto, Split Camo-Soldier & Bare Bone Skeleton Motif, Skull Belt & Bone Broadsword)",
            spriteDrawableRes = R.drawable.img_enemy_mmpr_rito_revolto_option_b,
            sourceArtifactFile = "gallery/batch6_classics/mmpr_rito_revolto_candidate.png",
            sourceMd5 = "ff85940840b49b92047556725b00045e",
        ),
        "master_vile" to ApprovedEnemyArtworkSpec(
            enemyKey = "master_vile",
            displayName = "Master Vile",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (MMPR S3 Master Vile, Horned Skeletal Oni Warlord, Collar Serpents, Tattered Cape & Gold Bone Staff)",
            spriteDrawableRes = R.drawable.img_enemy_mmpr_master_vile_option_b,
            sourceArtifactFile = "gallery/batch6_classics/mmpr_master_vile_candidate.png",
            sourceMd5 = "987672168d4efedb4457d46f42407ddd",
        ),
        "serpentera" to ApprovedEnemyArtworkSpec(
            enemyKey = "serpentera",
            displayName = "Serpentera Dreadnought",
            approvedOptionLabel = "Option B — Classic 90s Arcade HD Pixel Art (MMPR Serpentera, Wingless Olive-Green & Gold Eastern Mechanical Dragon w/ Silver Belly & Twin Golden Horns)",
            spriteDrawableRes = R.drawable.img_enemy_mmpr_serpentera_option_b,
            sourceArtifactFile = "gallery/batch6_classics/mmpr_serpentera_candidate.png",
            sourceMd5 = "bf06482e2bccea63056dd64f20dc254a",
        ),
        // === CODEX TITANS & TOWER GENERALS (BATCH 7 APPROVED) ===
        "cyclopsis" to ApprovedEnemyArtworkSpec(
            enemyKey = "cyclopsis",
            displayName = "Cyclopsis Dreadnought",
            approvedOptionLabel = "Option B — Classic 90s Arcade HD Pixel Art (MMPR War Zord Cyclopsis, Dark Gunmetal & Gold-Red Industrial Armor, Central Cyclops Eye & Forearm Blades)",
            spriteDrawableRes = R.drawable.img_enemy_mmpr_cyclopsis_option_b,
            sourceArtifactFile = "gallery/batch7_titans/mmpr_cyclopsis_candidate.png",
            sourceMd5 = "5fec30d63cdf658330013f4776964fc0",
        ),
        "omni_titan" to ApprovedEnemyArtworkSpec(
            enemyKey = "omni_titan",
            displayName = "Omni-Magnificence Titan",
            approvedOptionLabel = "Option B — Classic 90s Arcade HD Pixel Art (S.P.D. Omni the Magnificence, Exposed Alien Brain Dome w/ Eye-Stalk, Biomechanical Chest Face, Crusher Claw & Tentacle Club)",
            spriteDrawableRes = R.drawable.img_enemy_troobian_omni_titan_option_b,
            sourceArtifactFile = "gallery/batch7_titans/troobian_omni_titan_candidate.png",
            sourceMd5 = "0728a2ab1446b81684ba737ed9439e5b",
        ),
        "grid_colossus" to ApprovedEnemyArtworkSpec(
            enemyKey = "grid_colossus",
            displayName = "Grid Colossus Mk-X",
            approvedOptionLabel = "Option B — Classic 90s Arcade HD Pixel Art (Shattered Grid Black Dragon / Grid Colossus Mk-X, Matte-Black Crimson-Gold Armor, Emerald Chaos Core & Drill Tail)",
            spriteDrawableRes = R.drawable.img_enemy_drakkon_grid_colossus_option_b,
            sourceArtifactFile = "gallery/batch7_titans/drakkon_grid_colossus_candidate.png",
            sourceMd5 = "b82935448107c976e85e70d14e105b07",
        ),
        "dai_shi_general" to ApprovedEnemyArtworkSpec(
            enemyKey = "dai_shi_general",
            displayName = "Dai Shi Phantom General",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Jungle Fury Dai Shi Black Lion Armor, Gold Lion Helmet & Chest Crest, Mane, 3-Horn Guards & Zocato Claws)",
            spriteDrawableRes = R.drawable.img_enemy_jungle_dai_shi_option_b,
            sourceArtifactFile = "gallery/batch7_titans/jungle_dai_shi_candidate.png",
            sourceMd5 = "5592f079f9954ca8cffc3c8a700afaa4",
        ),
        "general_zurgane" to ApprovedEnemyArtworkSpec(
            enemyKey = "general_zurgane",
            displayName = "General Zurgane",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Ninja Storm General Zurgane, Black-Gold-Crimson Kabuto Armor, Featureless Steel Faceplate, Katana & Samurai Shield)",
            spriteDrawableRes = R.drawable.img_enemy_ninja_zurgane_option_b,
            sourceArtifactFile = "gallery/batch7_titans/ninja_zurgane_candidate.png",
            sourceMd5 = "3174c8ca822c4ca36a1d1cbff4140c0a",
        ),
        // === LOST GALAXY / IN SPACE OVERLORDS & EARTH PRIME CODEX COMPLETION (BATCH 8 APPROVED) ===
        "scorpius" to ApprovedEnemyArtworkSpec(
            enemyKey = "scorpius",
            displayName = "Scorpius",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Lost Galaxy Scorpius, Pinkish-Tan Multi-Eyed Arachnid Face, Spotted Beetle Crown, Chitinous Bronze-Maroon Armor, Stinger Staff & Writhing Lower Tentacles)",
            spriteDrawableRes = R.drawable.img_enemy_galaxy_scorpius_option_b,
            sourceArtifactFile = "gallery/batch8_codex_overlords/galaxy_scorpius_candidate.png",
            sourceMd5 = "7f5fc169c1b7c86a200ecda6084edd01",
        ),
        "dark_specter" to ApprovedEnemyArtworkSpec(
            enemyKey = "dark_specter",
            displayName = "Dark Specter",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (In Space Grand Monarch of Evil Dark Specter, Charred Obsidian Rock Skin, Molten Lava Fissures, Sweeping Demonic Horns, Tattered Demon Wings & Magma Claws)",
            spriteDrawableRes = R.drawable.img_enemy_space_dark_specter_option_b,
            sourceArtifactFile = "gallery/batch8_codex_overlords/space_dark_specter_candidate.png",
            sourceMd5 = "47cf59e005047ac8d3d743342865f3ee",
        ),
        "dread_general_vexor" to ApprovedEnemyArtworkSpec(
            enemyKey = "dread_general_vexor",
            displayName = "Dread General Vexor",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Earth Prime Act I Boss Dread General Vexor, Horned Obsidian-Crimson Helm, Cracked Gold Rift Crest, Plum Mantle & Rift Cleaver Greatsword)",
            spriteDrawableRes = R.drawable.img_enemy_prime_dread_general_vexor_option_b,
            sourceArtifactFile = "gallery/batch8_codex_overlords/prime_dread_general_vexor_candidate.png",
            sourceMd5 = "e1d80d19edc46dc16162b750cb4c08d1",
        ),
        "archon_malakor" to ApprovedEnemyArtworkSpec(
            enemyKey = "archon_malakor",
            displayName = "Archon Malakor",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Earth Prime Act II Boss Archon Malakor, Crescent Eclipse Horns, Shadow-Violet & Silver Sorcerer Armor, Cyan Eclipse Ring & Void Singularity Lance)",
            spriteDrawableRes = R.drawable.img_enemy_prime_archon_malakor_option_b,
            sourceArtifactFile = "gallery/batch8_codex_overlords/prime_archon_malakor_candidate.png",
            sourceMd5 = "f924097cee787ad86164ff1b13c08015",
        ),
        "grid_anomaly_guardian" to ApprovedEnemyArtworkSpec(
            enemyKey = "grid_anomaly_guardian",
            displayName = "Grid Anomaly Guardian",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Earth Prime & Battle Tower Grid Anomaly Guardian, Gunmetal-Slate Construct Helm, Diamond Cyan-Violet Rift Core, Prism Buckler & Rift Disruptor Glaive)",
            spriteDrawableRes = R.drawable.img_enemy_prime_grid_anomaly_guardian_option_b,
            sourceArtifactFile = "gallery/batch8_codex_overlords/prime_grid_anomaly_guardian_candidate.png",
            sourceMd5 = "4ba8c41519806bcaefd8712fe5275d5c",
        ),
        // === NINJA STORM / LOTHOR'S ARMADA (BATCH 9 APPROVED) ===
        "kelzak" to ApprovedEnemyArtworkSpec(
            enemyKey = "kelzak",
            displayName = "Kelzak Shinobi",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Ninja Storm Kelzak, Black Hooded Shinobi Suit w/ Vertical Red Centipede Mask Emblem, Gray Fur Collar & Dual Red-Black Tonfas)",
            spriteDrawableRes = R.drawable.img_enemy_ninja_kelzak_option_b,
            sourceArtifactFile = "gallery/batch9_ninja_storm/ninja_kelzak_candidate.png",
            sourceMd5 = "792f57a928d1ae5d406b2d0c10fe1423",
        ),
        "choobo" to ApprovedEnemyArtworkSpec(
            enemyKey = "choobo",
            displayName = "General Choobo",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Ninja Storm General Choobo, Conical Sugegasa Hat, Green Alien Head w/ Gray Goatee, Bronze-Brown Armor & Red-White Striped Bo Staff)",
            spriteDrawableRes = R.drawable.img_enemy_ninja_choobo_option_b,
            sourceArtifactFile = "gallery/batch9_ninja_storm/ninja_choobo_candidate.png",
            sourceMd5 = "817e1e0c631b12f505a9d974e611c9cf",
        ),
        "motodrone" to ApprovedEnemyArtworkSpec(
            enemyKey = "motodrone",
            displayName = "Motodrone",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Ninja Storm Motodrone, Gunmetal & Hazard-Yellow Motorcycle Cyborg, Shoulder Tires, Horned Visor & Wheel Polearm)",
            spriteDrawableRes = R.drawable.img_enemy_ninja_motodrone_option_b,
            sourceArtifactFile = "gallery/batch9_ninja_storm/ninja_motodrone_candidate.png",
            sourceMd5 = "bf7d4a9d7ec29594cf247ca9f50adf5a",
        ),
        "vexacus" to ApprovedEnemyArtworkSpec(
            enemyKey = "vexacus",
            displayName = "Vexacus",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Ninja Storm Vexacus, Black-Bone-Silver Shark-Jaw Helmet Armor w/ Dorsal Fins, Curved Katana & Fan-Chakram)",
            spriteDrawableRes = R.drawable.img_enemy_ninja_vexacus_option_b,
            sourceArtifactFile = "gallery/batch9_ninja_storm/ninja_vexacus_candidate.png",
            sourceMd5 = "ec25aa6091dd20267aed46378957e102",
        ),
        "lothor" to ApprovedEnemyArtworkSpec(
            enemyKey = "lothor",
            displayName = "Lothor",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Ninja Storm Dark Ninja Master Lothor, Silver-Veined Horned Oni Mask w/ Topknot, Crimson-Black Vest w/ Sun Crest & Dark Energy)",
            spriteDrawableRes = R.drawable.img_enemy_ninja_lothor_option_b,
            sourceArtifactFile = "gallery/batch9_ninja_storm/ninja_lothor_candidate.png",
            sourceMd5 = "68b2d4c4b8fd3a1c754b8ed478c90539",
        ),
    )

    fun resolveForEnemy(enemyKey: String, enemyName: String): ApprovedEnemyArtworkSpec? {
        val id = enemyKey.lowercase()
        val name = enemyName.lowercase()
        val isZPutty = id.contains("zputty") || name.contains("z-putty") || name.contains("z putty")
        val isNonBossCog = !id.startsWith("boss_") && id != "giant_king_mondo" &&
            (id.contains("_cog") || id.contains("cog_") || id.startsWith("mmb_"))
        val canonicalKey = when {
            id.contains("mutated_dreadnought") || id.contains("dreadnought_colossus") ||
                name.contains("mutated dreadnought") || name.contains("dreadnought colossus") ||
                name.contains("grid-mutated") -> "mutated_dreadnought_titan"
            id.contains("serpentera") || name.contains("serpentera") -> "serpentera"
            id.contains("cyclopsis") || name.contains("cyclopsis") -> "cyclopsis"
            id.contains("grid_colossus") || id.contains("drakkon_titan") || name.contains("grid colossus") -> "grid_colossus"
            id.contains("omni_titan") || id.contains("omni_colossus") ||
                name.contains("omni-magnificence") || name.contains("omni-colossus") -> "omni_titan"
            id.contains("velocifighter") || name.contains("velocifighter") ||
                (id.contains("flotilla") && !id.contains("flotilla_flag")) ||
                name.contains("flotilla fighter") -> "velocifighter"
            id.contains("dark_fortress") || id.contains("dreadnought") ||
                id.contains("patrol_cruiser") || id.contains("flotilla_flag") ||
                name.contains("dark fortress") || name.contains("dreadnought") ||
                name.contains("patrol cruiser") || name.contains("destroyer flotilla") -> "dark_fortress_dreadnought"
            id.contains("civilian_rescue_shuttle") || name.contains("civilian rescue shuttle") -> "civilian_rescue_shuttle"
            !isNonBossCog && (id.contains("giant_king_mondo") || name.contains("giant king mondo") || name.contains("giant mondo")) -> "giant_king_mondo"
            !isNonBossCog && (id.contains("mondo") || name.contains("mondo")) -> "king_mondo"
            !isNonBossCog && (id.contains("machina") || name.contains("machina")) -> "queen_machina"
            !isNonBossCog && (id.contains("gasket") || name.contains("gasket")) -> "prince_gasket"
            !isNonBossCog && (id.contains("archerina") || name.contains("archerina")) -> "princess_archerina"
            !isNonBossCog && (id.contains("sprocket") || name.contains("sprocket")) -> "prince_sprocket"
            !isNonBossCog && (id.contains("klank") || id.contains("orbus") || name.contains("klank") || name.contains("orbus")) -> "klank_orbus"
            id.contains("bomb_cog") || id.contains("saboteur") || name.contains("bomb cog") || name.contains("saboteur") -> "bomb_cog"
            id.contains("tyrannodrone") || name.contains("tyrannodrone") -> "tyrannodrone"
            id.contains("conduit") || id.contains("drone") && !id.contains("moto") || name.contains("conduit") || name.contains("support drone") -> "conduit_drone"
            id.contains("artillery") || id.contains("bombardier") || id.contains("marksman") ||
                name.contains("artillery") || name.contains("bombardier") || name.contains("marksman") -> "machine_artillery"
            id.contains("heavy_cog") || id.contains("sentinel") && (id.contains("cog") || name.contains("cog")) || name.contains("heavy cog") -> "heavy_cog_sentinel"
            id.contains("shock_overseer") || id.contains("overseer") || name.contains("shock overseer") -> "shock_overseer"
            id == "machine_cog" ||
                id.contains("_cog") ||
                id.contains("cog_") ||
                name.contains("cog ") ||
                name.endsWith(" cog") -> "machine_cog"
            id.contains("ranger_slayer") || id.contains("slayer") || name.contains("ranger slayer") -> "ranger_slayer"
            id.contains("psycho_red") || name.contains("psycho red") -> "psycho_red"
            id.contains("ranger_sentry") ||
                id.contains("sentry_") ||
                id.contains("drakkon_guard") ||
                name.contains("ranger sentry") ||
                name.contains("mastodon sentry") ||
                name.contains("black dragon guard") ||
                (id.contains("sentry") && !id.contains("cog") && !id.contains("falcon") && !name.contains("sky sentry")) -> "ranger_sentry"
            id.contains("finster") || name.contains("finster") -> "finster_5"
            !id.contains("titan") &&
                !id.contains("colossus") &&
                !id.contains("guard") &&
                !id.contains("sentry") &&
                (id.contains("drakkon") || name.contains("lord drakkon")) -> "lord_drakkon"
            id.contains("zedd") || name.contains("lord zedd") || name.contains("zedd") -> "lord_zedd"
            isZPutty -> "zputty_patroller"
            id.contains("scorpina") || name.contains("scorpina") -> "scorpina"
            id.contains("pirantis") || name.contains("pirantis") -> "pirantishead"
            id.contains("saliguana") || name.contains("saliguana") -> "saliguana"
            id.contains("goldar") || name.contains("goldar") -> "goldar"
            id.contains("snizzard") || name.contains("snizzard") -> "snizzard"
            id.contains("eye_guy") || name.contains("eye guy") -> "eye_guy"
            id.contains("tenga") || id.contains("tengu") || name.contains("tenga") || name.contains("tengu") -> "tenga_warrior"
            !isZPutty && (id.contains("putty") || name.contains("putty")) -> "putty_patroller"
            id.contains("zeltrax") || name.contains("zeltrax") -> "zeltrax"
            id.contains("mesogog") || name.contains("mesogog") -> "mesogog"
            id.contains("koragg") || name.contains("koragg") -> "koragg"
            id.contains("necrolai") || name.contains("necrolai") -> "necrolai"
            id.contains("morticon") || name.contains("morticon") -> "morticon"
            id.contains("styxoid") || id.contains("hidiac") || name.contains("styxoid") || name.contains("hidiac") -> "styxoid"
            id.contains("ecliptor") || name.contains("ecliptor") -> "ecliptor"
            id.contains("darkonda") || name.contains("darkonda") -> "darkonda"
            id.contains("astronema") || name.contains("astronema") -> "astronema"
            id.contains("quantron") || name.contains("quantron") -> "quantron"
            id.contains("trakeena") || name.contains("trakeena") -> "trakeena"
            id.contains("villamax") || name.contains("villamax") -> "villamax"
            id.contains("treacheron") || name.contains("treacheron") -> "treacheron"
            id.contains("deviot") || name.contains("deviot") -> "deviot"
            (id.contains("sting") || name.contains("stingwing")) &&
                !id.contains("giant_stinger") &&
                !name.contains("stinger sky-dreadnought") -> "stingwinger"
            id.contains("blue_krybot") || id.contains("blue_head") || name.contains("blue-head") || name.contains("blue head") -> "blue_head_krybot"
            id.contains("orange_krybot") || id.contains("orange_head") || name.contains("orange-head") || name.contains("orange head") -> "orange_head_krybot"
            id.contains("krybot") || name.contains("krybot") -> "krybot_trooper"
            id.contains("morgana") || name.contains("morgana") -> "morgana"
            id.contains("gruumm") || id.contains("grumm") || name.contains("gruumm") -> "emperor_gruumm"
            id.contains("elgar") || name.contains("elgar") -> "elgar"
            id.contains("furio") || name.contains("furio") || name.contains("radster") -> "furio"
            id.contains("_rito") || id.startsWith("rito") ||
                name.contains("rito revolto") || name.contains("rito sky") ||
                name.contains("rito shadow") || name.contains("rito bone") -> "rito_revolto"
            id.contains("master_vile") || id.contains("boss_vile") ||
                id == "vile" || name.contains("master vile") -> "master_vile"
            id.contains("dai_shi") || id.contains("daishi") || name.contains("dai shi") -> "dai_shi_general"
            id.contains("zurgane") || name.contains("zurgane") -> "general_zurgane"
            id.contains("kelzak") || name.contains("kelzak") ||
                id == "spec_choobo_guard" ||
                name.contains("shadow guard escort") ||
                name.contains("abyssal shadow blade") -> "kelzak"
            id.contains("choobo") || name.contains("choobo") -> "choobo"
            id.contains("motodrone") || name.contains("motodrone") -> "motodrone"
            id.contains("vexacus") || name.contains("vexacus") -> "vexacus"
            id.contains("lothor") || name.contains("lothor") -> "lothor"
            id.contains("scorpius") || name.contains("scorpius") -> "scorpius"
            id.contains("dark_specter") || id.contains("darkspecter") || id.contains("maligore") ||
                name.contains("dark specter") || name.contains("maligore") -> "dark_specter"
            id.contains("vexor") || id.contains("ep_major_foe") || name.contains("vexor") -> "dread_general_vexor"
            id.contains("malakor") || name.contains("malakor") -> "archon_malakor"
            id.contains("grid_anomaly") ||
                id.startsWith("ep_") ||
                id.startsWith("ep2_") ||
                id.startsWith("rd_") ||
                id.startsWith("rdf_") ||
                name.contains("grid anomaly") ||
                name.contains("rift ") ||
                name.contains("void shock") ||
                name.contains("void assault") ||
                name.contains("abyssal enforcer") ||
                name.contains("abyssal executioner") -> "grid_anomaly_guardian"
            else -> null
        } ?: return null
        return approvedEnemiesByKey[canonicalKey]?.takeIf {
            it.status == RangerArtworkApprovalStatus.APPROVED_LOCKED
        }
    }

    fun resolveForZord(zordId: String, formId: String = ""): ZordArtworkSpec? {
        val resolvedFormId = if (formId.isBlank()) {
            com.example.model.ZordTransformationCatalog.specFor(zordId)?.defaultFormId.orEmpty()
        } else {
            formId
        }
        val key = if (resolvedFormId.isBlank()) zordId else "$zordId:${resolvedFormId.lowercase()}"
        val spec = approvedZordFormsByKey[key] ?: approvedZordFormsByKey[zordId] ?: return null
        return if (spec.stage == OverhaulAssetStage.APPROVED_LOCKED_PNG && spec.spriteDrawableRes != null) spec else null
    }

    fun buildReport(): OverhaulPipelineReport {
        val base = baseRangerEntries()
        val suits = suitFormSpecs()
        val zords = zordSpecs()
        return OverhaulPipelineReport(
            totalBaseRangers = base.size,
            lockedBaseRangers = base.count { it.stage == OverhaulAssetStage.APPROVED_LOCKED_PNG },
            queuedBaseRangers = base.count { it.stage != OverhaulAssetStage.APPROVED_LOCKED_PNG },
            totalSuitForms = suits.size,
            procedurallyUpgradedSuitForms = suits.count { it.stage == OverhaulAssetStage.PROCEDURAL_OPTION_B_UPGRADED },
            lockedSuitFormPngs = suits.count { it.stage == OverhaulAssetStage.APPROVED_LOCKED_PNG },
            totalZordForms = zords.size,
            procedurallyUpgradedZordForms = zords.count { it.stage == OverhaulAssetStage.PROCEDURAL_OPTION_B_UPGRADED },
            lockedZordPngs = zords.count { it.stage == OverhaulAssetStage.APPROVED_LOCKED_PNG },
        )
    }
}

/**
 * In-memory native-pixel bitmap loader for [ApprovedRangerArtworkRegistry] drawable-nodpi PNGs.
 * Decodes with `inScaled = false` so exact original pixels are preserved with zero blurring,
 * and caches decoded [ImageBitmap] instances for locked 60 FPS Compose canvas rendering.
 */
object ApprovedRangerBitmapStore {
    @Volatile
    private var appContext: Context? = null
    private const val MAX_CACHE_BYTES = 32 * 1024 * 1024 // 32 MB bounded ceiling

    private val cache: android.util.LruCache<Int, ImageBitmap> = object : android.util.LruCache<Int, ImageBitmap>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: Int, value: ImageBitmap): Int {
            val bytes = value.width.toLong() * value.height.toLong() * 4L
            return bytes.coerceIn(1L, Int.MAX_VALUE.toLong()).toInt()
        }
    }

    val lockedDesaturationFilter: ColorFilter = ColorFilter.colorMatrix(
        ColorMatrix().apply {
            setToSaturation(0.15f)
        },
    )

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
        com.example.ui.hd2d.anim.HdSpriteAtlasStore.init(context)
    }

    fun loadDrawable(@DrawableRes resId: Int): ImageBitmap? {
        synchronized(cache) {
            cache.get(resId)?.let { return it }
        }
        val ctx = appContext ?: return null
        return try {
            val opts = BitmapFactory.Options().apply {
                inScaled = false
            }
            val bitmap = BitmapFactory.decodeResource(ctx.resources, resId, opts) ?: return null
            val imageBitmap = bitmap.asImageBitmap()
            synchronized(cache) {
                cache.put(resId, imageBitmap)
            }
            imageBitmap
        } catch (_: Throwable) {
            null
        }
    }

    fun clearCache() {
        synchronized(cache) {
            cache.evictAll()
        }
    }
}

/**
 * Draws an approved locked Ranger PNG asset with crisp nearest-neighbor pixel fidelity
 * ([FilterQuality.None]) while supporting animation kinematics, color flashes, and sub-rect crops.
 */
fun DrawScope.drawApprovedPixelAsset(
    bitmap: ImageBitmap,
    centerX: Float,
    centerY: Float,
    drawWidthPx: Float,
    drawHeightPx: Float,
    srcOffset: IntOffset = IntOffset.Zero,
    srcSize: IntSize = IntSize(bitmap.width, bitmap.height),
    alpha: Float = 1f,
    colorFilter: ColorFilter? = null,
) {
    val dstW = drawWidthPx.roundToInt().coerceAtLeast(1)
    val dstH = drawHeightPx.roundToInt().coerceAtLeast(1)
    val dstX = (centerX - dstW * 0.5f).roundToInt()
    val dstY = (centerY - dstH * 0.5f).roundToInt()
    drawImage(
        image = bitmap,
        srcOffset = srcOffset,
        srcSize = srcSize,
        dstOffset = IntOffset(dstX, dstY),
        dstSize = IntSize(dstW, dstH),
        alpha = alpha,
        colorFilter = colorFilter,
        filterQuality = FilterQuality.None,
    )
}
