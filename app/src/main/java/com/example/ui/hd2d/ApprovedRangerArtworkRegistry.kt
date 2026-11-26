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
            approvedOptionLabel = "Option B — Classic 90s Arcade Chibi",
            spriteDrawableRes = R.drawable.img_ranger_mmpr_ninjor_option_b,
            weaponDrawableRes = R.drawable.img_weapon_mmpr_ninjor_option_b,
            helmetSrcOffset = IntOffset(318, 42),
            helmetSrcSize = IntSize(464, 464),
            spriteWidthPx = 1024,
            spriteHeightPx = 1024,
            status = RangerArtworkApprovalStatus.APPROVED_LOCKED,
            sourceArtifactFile = "gallery/mmpr_ninjor/option_b.png",
            sourceMd5 = "5f2e2ef0782fa282382b55d410973674",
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
        summary = "Lock remaining 32 base 1024×1024 Option B Ranger sprites & extracted signature weapons (9/41 locked).",
    ),
    PHASE_2_ALTERNATE_SUITS(
        phaseNumber = 2,
        title = "Phase 2: Alternate Suit Form Assets",
        summary = "14 Battle Pass & Tower Suits upgraded in Option B HD rendering & VFX; 2/14 locked 1024×1024 custom suit PNGs (MMPR Green Metallic & White Tiger).",
    ),
    PHASE_3_ZORDS_AND_MEGAZORDS(
        phaseNumber = 3,
        title = "Phase 3: Zords, Megazords & Boss Assets",
        summary = "Form-accurate combat/hangar/expedition VFX & Option B Zord scale rules active; Dragonzord 1024×1024 PNG locked (1/23).",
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
            sourceMd5 = "ad7ee49ddcead3b90811db8475c14814",
            scaleRule = ZordScaleRule(
                baseReferenceSpanPx = 148f,
                displayScaleMultiplier = 1.06f,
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
    private val cache = ConcurrentHashMap<Int, ImageBitmap>()

    val lockedDesaturationFilter: ColorFilter = ColorFilter.colorMatrix(
        ColorMatrix().apply {
            setToSaturation(0.15f)
        },
    )

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
    }

    fun loadDrawable(@DrawableRes resId: Int): ImageBitmap? {
        cache[resId]?.let { return it }
        val ctx = appContext ?: return null
        return try {
            val opts = BitmapFactory.Options().apply {
                inScaled = false
            }
            val bitmap = BitmapFactory.decodeResource(ctx.resources, resId, opts) ?: return null
            val imageBitmap = bitmap.asImageBitmap()
            cache.putIfAbsent(resId, imageBitmap) ?: imageBitmap
        } catch (_: Throwable) {
            null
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
