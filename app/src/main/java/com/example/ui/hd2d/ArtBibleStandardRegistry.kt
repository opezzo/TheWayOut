package com.example.ui.hd2d

import androidx.compose.ui.graphics.Color
import com.example.model.GemColor
import com.example.model.SeasonPassTrackId

/**
 * Supreme foundational laws governing every asset and visual standard in Ranger Saga.
 */
enum class ArtBibleSupremeLaw(
    val lawNumber: Int,
    val title: String,
    val mandate: String,
) {
    LAW_1_NO_INTERPRETATION(
        lawNumber = 1,
        title = "LAW I — THE NO INTERPRETATION LAW",
        mandate = "Only ever render in the approved Option B 1990s CPS-2 / Neo Geo Super-Deformed 2.2-Head Arcade Chibi Pixel-Art style with 100% fidelity to canonical references. Zero artistic reinterpretation, zero realistic comic proportions, zero invented fantasy weapons, and mandatory dual-anchoring against locked Option B sprites + canonical reference photos.",
    ),
    LAW_2_RANGER_SAGA_SPECIFICATION_SUPREMACY(
        lawNumber = 2,
        title = "LAW II — THE RANGER SAGA SPECIFICATION SUPREMACY LAW",
        mandate = "All created assets are engineered strictly for the game Ranger Saga and must unconditionally follow the user's set specifications, technical standards, isolated 1:1 sprite framing (character, battlizer/mode change, isolated weapon/gun, isolated helmet bust icon with zero baked text or grid cards), and gameplay expectations.",
    ),
}

/**
 * Authoritative code registry reflecting the updated **Ranger Saga Master Art Bible (v2.6)**
 * standards, its Two Supreme Foundational Laws, and canonical reference specifications for
 * upcoming/pending approval packages (including Blue Operation Overdrive Ranger, his Hovertek
 * Rotor Battlizer Mode Change tied to the Blue Season Pass track, and his dedicated Hartford
 * Overdrive Gyro-Spire Battle Tower blade).
 */
enum class ArtBibleStandardDomain(
    val sectionNumber: Int,
    val title: String,
    val versionTag: String,
    val summary: String,
) {
    SUPREME_LAWS_NO_INTERPRETATION_AND_SPEC_SUPREMACY(
        sectionNumber = 0,
        title = "Supreme Foundational Laws — Law I (No Interpretation) & Law II (Ranger Saga Specification Supremacy)",
        versionTag = "v2.6",
        summary = "Enforces Law I (zero artistic interpretation; strict Option B 2.2-head arcade chibi style and 100% canonical suit/armor/gun fidelity) and Law II (all assets strictly obey Ranger Saga game specifications, isolated 1:1 sprite framing, and user expectations).",
    ),
    OPTION_B_ARCADE_CHIBI_SPRITES(
        sectionNumber = 1,
        title = "Option B — 1990s CPS-2 / Neo Geo Arcade Chibi Character, Weapon & Helmet Standard",
        versionTag = "v2.6",
        summary = "2.2-2.5 head super-deformed arcade chibi proportions, 1024x1024 master PNGs (512x512 weapons, 256x256 helmets), 2px #05070C ink outlines, 4-tone cel-shaded ramps, 2-stage enclosed negative-space transparency, and y=236/256 ground-pinned boot baseline.",
    ),
    GLOBAL_12_STATE_CHARACTER_ANIMATION(
        sectionNumber = 2,
        title = "Global 12-State Character Animation & 1x/2x/3x Speed Standard",
        versionTag = "v2.6",
        summary = "12-state CharacterAnimationStateMachine (Neutral Idle, Combat-Ready Idle, Attack Wind-Up, Active Strike, Follow-Through, Recovery, Hit Reaction, Block/Parry, Dodge/Evade, Status Reaction, Victory, Defeat) with 1x/2x/3x combat speed scaling left of Auto-Battle.",
    ),
    FIVE_PASS_CEL_SHADED_COMBAT_VFX(
        sectionNumber = 3,
        title = "5-Pass Cel-Shaded Arcade Pixel-Art Combat VFX & Character-Attached Status Standard",
        versionTag = "v2.6",
        summary = "32 1024x256 4-frame cel-shaded VFX sprite sheets with 1px dark outlines, 4-tier color ramps, white-hot cores, and persistent character-attached status overlays (Burn, Poison, Sleep, Stun, Armor Break, Shield, Lockdown).",
    ),
    IN_BATTLE_MODE_CHANGE_AND_BATTLIZER_VAULT(
        sectionNumber = 4,
        title = "In-Battle Mode Change & Color Season Pass Rank 200 Battlizer Selection Standard",
        versionTag = "v2.6",
        summary = "All alternate suit forms represent active in-battle Mode Changes or Battlizers; Color-Themed Season Passes unlock 3-Choice Battlizer Selection Vault rewards at Rank 200.",
    ),
    SOURCE_SPECIFIC_PREFIX_WEAPON_POLICY(
        sectionNumber = 5,
        title = "Source-Specific Prefix Weapon Organization Standard",
        versionTag = "v2.6",
        summary = "PrefixWeaponPolicyRegistry binds every prefix weapon strictly to Grid Dungeons (Moon Base + Challenge), Special Ops (Black-Ops + Black Saba), or Terra Venture (Mastered) in inspection-only UIs with zero purchasing.",
    ),
    XBOX_360_SLIM_BLADES_AND_TOWER_DIORAMA(
        sectionNumber = 6,
        title = "Earth Prime Xbox 360 Slim Blades & Battle Tower Diorama Window Standard",
        versionTag = "v2.6",
        summary = "Single-page non-scrolling Slim Blades container with 16:9 CPS-2 ambient backdrop, centerpiece Ranger & Zord Diorama Window, 100-Floor segmented progress bar, Floor Rewards strip, and embedded Tower Battle Pass modal.",
    ),
}

data class CharacterReferencePackageSpec(
    val rangerId: String,
    val rangerName: String,
    val civilianName: String,
    val seasonTitle: String,
    val gemColor: GemColor,
    val signatureWeaponId: String,
    val signatureWeaponName: String,
    val battlizerSuitFormId: String,
    val battlizerTitle: String,
    val seasonPassTrackId: SeasonPassTrackId,
    val seasonPassVaultSlotIndex: Int,
    val dedicatedTowerKey: String,
    val dedicatedTowerTitle: String,
    val dedicatedTowerBladeLabel: String,
    val dedicatedTowerMaxFloor: Int,
    val dedicatedTowerCheckpointInterval: Int,
    val primaryCobaltHex: Color,
    val secondaryRotorCyanHex: Color,
    val uploadedReferencePaths: List<String>,
    val candidatePrototypePaths: List<String>,
    val suitLandmarks: List<String>,
    val battlizerLandmarks: List<String>,
)

object ArtBibleStandardRegistry {

    const val ART_BIBLE_VERSION: String = "v2.6"

    val supremeLaws: List<ArtBibleSupremeLaw> = ArtBibleSupremeLaw.entries

    val allStandards: List<ArtBibleStandardDomain> = ArtBibleStandardDomain.entries

    /**
     * Authoritative reference package for Blue Operation Overdrive Ranger (Dax Lo) and his
     * Hovertek Cycle Sonic Rotor Battlizer Mode Change tied to the Blue Season Pass track
     * (`SeasonPassTrackId.COLOR_BLUE`) and his dedicated Battle Tower blade.
     */
    val blueOperationOverdriveReferencePackage: CharacterReferencePackageSpec = CharacterReferencePackageSpec(
        rangerId = "overdrive_blue",
        rangerName = "Blue Overdrive Ranger",
        civilianName = "Dax Lo",
        seasonTitle = "Operation Overdrive",
        gemColor = GemColor.BLUE,
        signatureWeaponId = "wpn_overdrive_blue",
        signatureWeaponName = "Drive Defender (Gun / Blaster Mode) & Drive Vortex",
        battlizerSuitFormId = "suit_overdrive_blue_battlizer",
        battlizerTitle = "Hovertek Sonic Rotor Battlizer",
        seasonPassTrackId = SeasonPassTrackId.COLOR_BLUE,
        seasonPassVaultSlotIndex = 1,
        dedicatedTowerKey = "overdrive_blue_gyro_spire",
        dedicatedTowerTitle = "Tower 7: Hartford Overdrive Gyro-Spire",
        dedicatedTowerBladeLabel = "OVERDRIVE",
        dedicatedTowerMaxFloor = 100,
        dedicatedTowerCheckpointInterval = 10,
        primaryCobaltHex = Color(0xFF1546A0),
        secondaryRotorCyanHex = Color(0xFF38BDF8),
        uploadedReferencePaths = listOf(
            "/public/assets/aistudio/proo-rgrs-blue_4c200395.png",
            "/public/assets/aistudio/proo-ar-drivedefender_0b411153.jpg",
            "/public/assets/aistudio/s-l1200_c7ea9587.webp",
            "/public/assets/aistudio/s-l1200__1__5ab8e940.webp",
        ),
        candidatePrototypePaths = listOf(
            "/src/assets/images/overdrive_blue_option_b_chibi_ranger_1796262686442.jpg",
            "/src/assets/images/overdrive_blue_option_b_chibi_battlizer_1796262750042.jpg",
            "/src/assets/images/overdrive_blue_option_b_drive_defender_gun_1796262693555.jpg",
        ),
        suitLandmarks = listOf(
            "Option B 2.2-head super-deformed CPS-2 / Neo Geo arcade chibi proportions matching img_ranger_spd_blue_option_b.png",
            "Royal Cobalt Blue (#1546A0) suit with vertical Stark White (#F8FAFC) center torso & inner-leg stripe",
            "Centered metallic silver oval Operation Overdrive Compass Crest with diagonal red-and-black needle",
            "3-ribbed brushed silver shoulder epaulettes, wrist cuffs, and boot cuffs",
            "Aerodynamic cobalt helmet with black visor, silver brow crest with center emblem & corner amber headlamps, and 3-slit silver mouthplate",
            "Drive Defender Gun (Blaster Mode) held in right hand with white barrel housing, horizontal red stripe, black top rail, ribbed silver hose, gold rotary dial with red center, and black/red grip",
        ),
        battlizerLandmarks = listOf(
            "Built on the exact Option B 2.2-head super-deformed chibi Blue Operation Overdrive Ranger base",
            "Wide horizontal cobalt-blue wing pauldrons housing twin circular silver multi-blade Hovertek VTOL rotor turbine fans with silver front intake clamps",
            "Heavy cobalt sternum chest harness mounted with twin forward silver cylindrical searchlight cannons",
            "Vertical cobalt-blue mechanical thruster shin-guard greaves clamped over lower legs and chibi boots",
            "Left-forearm white-and-cobalt Hovertek cycle nose-cowl fairing shield with blue/black front chevron and integrated lower circular blue-rimmed silver turbine wheel",
            "Right-hand canonical Drive Defender Gun (Blaster Mode) matching proo-ar-drivedefender_0b411153.jpg with zero invented fantasy weapons",
        ),
    )

    val animationIdentityStandards: List<com.example.ui.hd2d.anim.RangerAnimationIdentityPillar>
        get() = com.example.ui.hd2d.anim.RangerAnimationIdentityRegistry.allPillars

    fun animationIdentityForRanger(rangerId: String): com.example.ui.hd2d.anim.RangerAnimationIdentitySpec? =
        com.example.ui.hd2d.anim.RangerAnimationIdentityRegistry.specForRanger(rangerId)

    fun animationChoreographyForZord(zordId: String): com.example.ui.hd2d.anim.ZordAnimationChoreographySpec? =
        com.example.ui.hd2d.anim.RangerAnimationIdentityRegistry.specForZord(zordId)

    fun phase3CAnimationTargets(entityId: String): List<com.example.ui.hd2d.anim.Phase3CFrameTargetSpec> =
        com.example.ui.hd2d.anim.RangerAnimationIdentityRegistry.phase3CTargetsForEntity(entityId)

    private val referencePackagesByRangerId: Map<String, CharacterReferencePackageSpec> = mapOf(
        blueOperationOverdriveReferencePackage.rangerId to blueOperationOverdriveReferencePackage,
    )

    fun referencePackageForRanger(rangerId: String): CharacterReferencePackageSpec? =
        referencePackagesByRangerId[rangerId]
}
