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
            sourceMd5 = "020293f71b52d29e01e1eae8e86682fb",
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
            sourceMd5 = "bec62b834cda8a78fff9b7cc756ca1d1",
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
            sourceMd5 = "4feda95c764590f9ea031d59b163fa16",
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
            sourceMd5 = "1fa2b51faa0ccfd87c5922888255bd7a",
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
            sourceMd5 = "08c32cdedd1ba7ae448bf7afeb7e0774",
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
            sourceMd5 = "7ff20d98c91b2e65149979e6ba3dda45",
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
            sourceMd5 = "803ff618b508aaffffbb48a19b5d4e9c",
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
            sourceMd5 = "8102198e31ae3699c3c5e4fabab45775",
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
            sourceMd5 = "e1e97e986a708e3ff6f3794f2a430056",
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
            sourceMd5 = "53a8e6824f0c73a73f675fe274b09635",
        ),
        "spd_red" to ApprovedRangerArtworkSpec(
            rangerId = "spd_red",
            weaponId = "wpn_spd_red",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi",
            spriteDrawableRes = R.drawable.img_ranger_spd_red_option_b,
            weaponDrawableRes = R.drawable.img_weapon_spd_red_option_b,
            helmetSrcOffset = IntOffset(316, 36),
            helmetSrcSize = IntSize(478, 478),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/spd_red/option_b.png",
            sourceMd5 = "8515dac56f4bc78e61763bae2c9550f5",
        ),
        "spd_blue" to ApprovedRangerArtworkSpec(
            rangerId = "spd_blue",
            weaponId = "wpn_spd_blue",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi",
            spriteDrawableRes = R.drawable.img_ranger_spd_blue_option_b,
            weaponDrawableRes = R.drawable.img_weapon_spd_blue_option_b,
            helmetSrcOffset = IntOffset(316, 36),
            helmetSrcSize = IntSize(478, 478),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/spd_blue/option_b.png",
            sourceMd5 = "d9975f090a37bbc9e4e9df351bdd2f96",
        ),
        "spd_green" to ApprovedRangerArtworkSpec(
            rangerId = "spd_green",
            weaponId = "wpn_spd_green",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi",
            spriteDrawableRes = R.drawable.img_ranger_spd_green_option_b,
            weaponDrawableRes = R.drawable.img_weapon_spd_green_option_b,
            helmetSrcOffset = IntOffset(316, 36),
            helmetSrcSize = IntSize(478, 478),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/spd_green/option_b.png",
            sourceMd5 = "e30c354b640e1e97916810d557383530",
        ),
        "spd_shadow" to ApprovedRangerArtworkSpec(
            rangerId = "spd_shadow",
            weaponId = "wpn_spd_shadow",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (3D Helmet Ref + Winged Shadow Saber)",
            spriteDrawableRes = R.drawable.img_ranger_spd_shadow_option_b,
            weaponDrawableRes = R.drawable.img_weapon_spd_shadow_option_b,
            helmetSrcOffset = IntOffset(286, 14),
            helmetSrcSize = IntSize(478, 478),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/spd_shadow/option_b.png",
            sourceMd5 = "b1c774e8ab2bebdb1fe5b88fe4c86ad0",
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
            sourceMd5 = "63e563b4f689c4803cafe62c6a38daa2",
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
            sourceMd5 = "bbfcc0539c6f2aefb7b57c5435c1d310",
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
            sourceMd5 = "09fd9a56dd1de2fa44fc8c702697ca6f",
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
            sourceMd5 = "f9da9f39855c9c26716abf4f7cde724d",
        ),
        "alien_red" to ApprovedRangerArtworkSpec(
            rangerId = "alien_red",
            weaponId = "wpn_alien_red",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (3D Helmet Ref + rc109.jpg, Aurico & Aquitian Saber)",
            spriteDrawableRes = R.drawable.img_ranger_alien_red_option_b,
            weaponDrawableRes = R.drawable.img_weapon_alien_red_option_b,
            helmetSrcOffset = IntOffset(302, 39),
            helmetSrcSize = IntSize(500, 500),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/alien_red/option_b.png",
            sourceMd5 = "6ea1f9bd804cc20a0e0fb7d6f89284c6",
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
            sourceMd5 = "d2979e8c883bd1c82af11691acbca794",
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
            sourceMd5 = "8d402e7f47b60ff0745947cae9b9edcb",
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
            sourceMd5 = "b9c944de85afc9aa5aa3ab0fe97512e3",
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
            sourceMd5 = "6e66eb37eed719fb0b00504d87d4ff6e",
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
            sourceMd5 = "c00b1de21a69a3e543e8448adf01b099",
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
            sourceMd5 = "a35064d530df762e11cd2cf65c263efd",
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
            sourceMd5 = "4025265ce6f651e1ad91dced51362eaf",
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
            sourceMd5 = "ed2de823e0bf253ee1d1f10a414580bf",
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
        ),
        "turbo_green" to ApprovedRangerArtworkSpec(
            rangerId = "turbo_green",
            weaponId = "wpn_turbo_green",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Adam Park, Green Turbo Ranger, Gold Collar Yoke, Black-Framed Gold Chest Trapezoid & Turbo Thunder Cannon)",
            spriteDrawableRes = R.drawable.img_ranger_turbo_green_option_b,
            weaponDrawableRes = R.drawable.img_weapon_turbo_green_option_b,
            helmetSrcOffset = IntOffset(318, 0),
            helmetSrcSize = IntSize(512, 512),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/turbo_green/option_b.png",
            sourceMd5 = "aa391369d73cfabd2ac529d2f287da66",
        ),
        "turbo_pink" to ApprovedRangerArtworkSpec(
            rangerId = "turbo_pink",
            weaponId = "wpn_turbo_pink",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Kat Hillard, Pink Turbo Ranger, Gold Collar Yoke, Black-Framed Gold Chest Trapezoid & Turbo Wind Fire)",
            spriteDrawableRes = R.drawable.img_ranger_turbo_pink_option_b,
            weaponDrawableRes = R.drawable.img_weapon_turbo_pink_option_b,
            helmetSrcOffset = IntOffset(339, 1),
            helmetSrcSize = IntSize(477, 477),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/turbo_pink/option_b.png",
            sourceMd5 = "eb2d6099de31742d9ebfcc0ebfde2009",
        ),
        "turbo_red" to ApprovedRangerArtworkSpec(
            rangerId = "turbo_red",
            weaponId = "wpn_turbo_red",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Tommy Oliver / T.J. Johnson, Red Lightning Turbo Ranger, Gold Collar Yoke, Black-Framed Gold Chest Trapezoid & Turbo Lightning Sword)",
            spriteDrawableRes = R.drawable.img_ranger_turbo_red_option_b,
            weaponDrawableRes = R.drawable.img_weapon_turbo_red_option_b,
            helmetSrcOffset = IntOffset(310, 40),
            helmetSrcSize = IntSize(455, 455),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/turbo_red/option_b.png",
            sourceMd5 = "7af4dcf9058e08533c8e7926bfe874f8",
        ),
        "turbo_blue" to ApprovedRangerArtworkSpec(
            rangerId = "turbo_blue",
            weaponId = "wpn_turbo_blue",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Justin Stewart, Mountain Blaster Turbo Ranger, Gold Collar Yoke, Black-Framed Gold Chest Trapezoid & Turbo Hand Blasters)",
            spriteDrawableRes = R.drawable.img_ranger_turbo_blue_option_b,
            weaponDrawableRes = R.drawable.img_weapon_turbo_blue_option_b,
            helmetSrcOffset = IntOffset(310, 40),
            helmetSrcSize = IntSize(455, 455),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/turbo_blue/option_b.png",
            sourceMd5 = "aa8436635cc36bd17ef5e841542cf4a7",
        ),
        "turbo_yellow" to ApprovedRangerArtworkSpec(
            rangerId = "turbo_yellow",
            weaponId = "wpn_turbo_yellow",
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi (Tanya Sloan / Ashley Hammond, Dune Star Turbo Ranger, Gold Collar Yoke, Black-Framed Gold Chest Trapezoid & Turbo Star Chargers)",
            spriteDrawableRes = R.drawable.img_ranger_turbo_yellow_option_b,
            weaponDrawableRes = R.drawable.img_weapon_turbo_yellow_option_b,
            helmetSrcOffset = IntOffset(310, 40),
            helmetSrcSize = IntSize(455, 455),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/turbo_yellow/option_b.png",
            sourceMd5 = "b09bff6bff6cdd048b95ec264f4f5ee2",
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
            sourceMd5 = "44803b13b8daaa83b483a98615628af4",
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
            val baseSpec = approvedByRangerId[rangerId]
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
            )
        }
        val spec = approvedByRangerId[rangerId] ?: return null
        return if (spec.status == RangerArtworkApprovalStatus.APPROVED_LOCKED) spec else null
    }

    fun resolveForWeapon(rangerId: String, suitFormId: String? = null): ApprovedRangerArtworkSpec? {
        if (!suitFormId.isNullOrBlank()) {
            resolveForRanger(rangerId, suitFormId)?.let { return it }
        }
        val spec = approvedByRangerId[rangerId] ?: return null
        return if (spec.status == RangerArtworkApprovalStatus.APPROVED_LOCKED) spec else null
    }

    fun isLockedApproved(rangerId: String): Boolean =
        approvedByRangerId[rangerId]?.status == RangerArtworkApprovalStatus.APPROVED_LOCKED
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
        summary = "Batch 1, Turtle Ranger, Alien Rangers & Thunder Rangers complete! Lock remaining 19 Batch 2 1024×1024 Option B Ranger sprites & extracted signature weapons (24/43 locked).",
    ),
    PHASE_2_ALTERNATE_SUITS(
        phaseNumber = 2,
        title = "Phase 2: Alternate Suit Form Assets",
        summary = "32 Battle Pass, Tower, Expedition, Cred Shop & Combat Codex Suits upgraded in Option B HD rendering & VFX; 9/32 locked 1024×1024 custom suit PNGs (MMPR Green Metallic, White Tiger, Ninjor Legacy Shinobi & Battle Mode, Super Samurai Mode, and all 4 Dino Thunder Super Dino Mode forms).",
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
            helmetSrcOffset = IntOffset(298, 26),
            helmetSrcSize = IntSize(478, 478),
            sourceArtifactFile = "gallery/suits/suit_mmpr_green_metallic/option_b.png",
            sourceMd5 = "1032d86b4922f717171c16698b8aeb9d",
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
            helmetSrcOffset = IntOffset(302, 42),
            helmetSrcSize = IntSize(468, 468),
            sourceArtifactFile = "gallery/suits/suit_mmpr_green_white_tiger/option_b.png",
            sourceMd5 = "7e4a942be8d32e19eccb1cdb4441ba51",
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
            helmetSrcOffset = IntOffset(318, 42),
            helmetSrcSize = IntSize(464, 464),
            sourceArtifactFile = "gallery/suits/suit_mmpr_ninjor_classic_shinobi/option_b.png",
            sourceMd5 = "5f2e2ef0782fa282382b55d410973674",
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
            helmetSrcOffset = IntOffset(416, 66),
            helmetSrcSize = IntSize(248, 248),
            sourceArtifactFile = "gallery/zords/zord_ninjor_battle_mode/option_b.png",
            sourceMd5 = "1524a3e7ee935afca2326ae7eb32d21b",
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
            helmetSrcOffset = IntOffset(323, 32),
            helmetSrcSize = IntSize(467, 467),
            sourceArtifactFile = "gallery/suits/suit_ninja_green_super_samurai/option_b.png",
            sourceMd5 = "8770dc7e9e572fbab1f2efa588b248bc",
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
            helmetSrcOffset = IntOffset(298, 36),
            helmetSrcSize = IntSize(476, 476),
            sourceArtifactFile = "gallery/suits/suit_dino_red_super/option_b.png",
            sourceMd5 = "5aa47e1507e9b0695ef94965a6b8a606",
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
            helmetSrcOffset = IntOffset(296, 8),
            helmetSrcSize = IntSize(492, 492),
            sourceArtifactFile = "gallery/suits/suit_dino_black_super/option_b.png",
            sourceMd5 = "a1a3833f162f7894456fb492f0702d57",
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
            helmetSrcOffset = IntOffset(294, 6),
            helmetSrcSize = IntSize(492, 492),
            sourceArtifactFile = "gallery/suits/suit_dino_yellow_super/option_b.png",
            sourceMd5 = "02ec8b9621b27836e925cc7c4c1e95c2",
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
            helmetSrcOffset = IntOffset(298, 4),
            helmetSrcSize = IntSize(486, 486),
            sourceArtifactFile = "gallery/suits/suit_dino_white_super/option_b.png",
            sourceMd5 = "db56064ffd12f3bfa3f73c59cec0175f",
            upgradesAppliedNow = listOf(
                "Locked 1024x1024 Option B TV-canon Super Dino Mode PNG with massive jet-black Drago collar/shoulder, forearm, and thigh spikes & cool silver highlights",
                "Drago Sword & armored black/gold chest shield aligned cleanly with zero red halos",
                "2-stage enclosed negative-space transparency verified",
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
            sourceMd5 = "4ab5739f848f00f8a760483923031d30",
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
            sourceMd5 = "d0a80fb318a2e193194aba852b2bf2ed",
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
            sourceMd5 = "b31c77fdcc0b0712209e930e0a6e90d5",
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
            sourceMd5 = "bbfcc0539c6f2aefb7b57c5435c1d310",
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
            sourceMd5 = "1524a3e7ee935afca2326ae7eb32d21b",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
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
            sourceMd5 = "3456153b8b41e716b0cc3e408cc1af9d",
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
            sourceMd5 = "fd59ee68dc8f644547c6f3a9e8f90952",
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
            sourceMd5 = "ca89f58e0ae2d4e8809bface45ce4634",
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
            sourceMd5 = "689459afc92a2885b99e36e0dbd83b17",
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
            signatureVfxProfile = "ALL-TERRAIN BRUISER • Heavy Bullbar, Roof Spotlight Bar & Rollcage Spotlight",
            sourceArtifactFile = "gallery/zords/zord_turbo_mountain_blaster/option_b.png",
            sourceMd5 = "f705548ce6285273da27ec35fd79dd94",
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
            signatureVfxProfile = "ARMORED SIEGE RIG • Pushbar Spotlights, White Lower Cladding & 6-Wheel Traction",
            sourceArtifactFile = "gallery/zords/zord_turbo_desert_thunder/option_b.png",
            sourceMd5 = "2915ad2bc3c185c8fe3b82001beb541f",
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
            signatureVfxProfile = "KINETIC FLANKER • Tubular Bullbar, Flared Arches & Desert Paddle Wheels",
            sourceArtifactFile = "gallery/zords/zord_turbo_dune_star/option_b.png",
            sourceMd5 = "8fd6a87bc407b3439b31627eafbc0f48",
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
            signatureVfxProfile = "SLIPSTREAM INTERCEPTOR • Aerodynamic Nose, Rose Waistline Stripe & Aero Scoop",
            sourceArtifactFile = "gallery/zords/zord_turbo_wind_chaser/option_b.png",
            sourceMd5 = "a3a4bb12a3ce27c7d919d91c62ff60c6",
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
            signatureVfxProfile = "FIVE-TURBO TITAN • Turbo Tire Shield, Turbo Megazord Saber & 5-Headlight Chest Core",
            sourceArtifactFile = "gallery/zords/zord_turbo_megazord/option_b.png",
            sourceMd5 = "b58d9523840dddd4bb934dd148507fd7",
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
            sourceMd5 = "5a3377d4370ac2d043b3433f18d92ee6",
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
            sourceMd5 = "5a3377d4370ac2d043b3433f18d92ee6",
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
            sourceMd5 = "3c5da310363c806d0180c860acea1d90",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.12f,
                verticalAnchorOffsetFactor = -0.06f,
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
            signatureVfxProfile = "POLICE MEGAZORD • Flashing Siren Pauldrons, Sheriff Star Badge, Synergizer Riot Shield & Robo Blaster",
            sourceArtifactFile = "gallery/zords/zord_robo_racer_battle/option_b.png",
            sourceMd5 = "9a39a691e3e6246918e07875a277baa0",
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
            signatureVfxProfile = "POLICE MEGAZORD • Flashing Siren Pauldrons, Sheriff Star Badge, Synergizer Riot Shield & Robo Blaster",
            sourceArtifactFile = "gallery/zords/zord_robo_racer_battle/option_b.png",
            sourceMd5 = "9a39a691e3e6246918e07875a277baa0",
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
            signatureVfxProfile = "POLICE CRUISER • Aerodynamic Interceptor Hull, Siren Lightbar & Gold Police Shield Badge",
            sourceArtifactFile = "gallery/zords/zord_robo_racer_cruiser/option_b.png",
            sourceMd5 = "292eee3cea6e953e901c65d858c05883",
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
            sourceMd5 = "ebafe3b51b621f9c7ea4e634bb24f108",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.08f,
                verticalAnchorOffsetFactor = -0.05f,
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
        val spec = approvedSuitFormsById[suitFormId] ?: return null
        return if (spec.stage == OverhaulAssetStage.APPROVED_LOCKED_PNG && spec.spriteDrawableRes != null) spec else null
    }

    fun resolveForZord(zordId: String, formId: String = ""): ZordArtworkSpec? {
        val key = if (formId.isBlank()) zordId else "$zordId:${formId.lowercase()}"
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
