package com.example.ui.hd2d.anim

import com.example.combat.VfxKind
import com.example.model.ZordAttackType
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.RangerAnimCategory
import java.util.concurrent.ConcurrentHashMap

/**
 * Authoritative registry for the HD Sprite-Sheet Animation Framework.
 *
 * APPROVED PRODUCTION SUBJECTS (HIGH-FLUIDITY PILOT SUBJECTS):
 *   1. MMPR Green Ranger (`mmpr_green` — base classic suit + `suit_mmpr_green_metallic` Metallic Mode)
 *   2. Dragonzord (`zord_dragonzord` — expanded 10-sequence full-body articulated Option B rework, 212 frames @ 13–20 FPS)
 *
 * All other Rangers, Zords, Megazords, Enemies, Bosses, and alternate suit forms remain untouched
 * and continue using their existing approved rendering pipelines automatically.
 *
 * Supports drop-in runtime package replacement via [registerRuntimeOverride] so future characters
 * or updated sprite sheets can be swapped without modifying gameplay systems.
 */
object HdSpriteAnimationRegistry {
    const val PROTOTYPE_RANGER_ID = "mmpr_green"
    const val PROTOTYPE_ZORD_ID = "zord_dragonzord"

    private val runtimeOverrides = ConcurrentHashMap<String, HdCharacterAnimPackage>()

    /**
     * Exact MMPR Green Ranger (`mmpr_green`, classic Dragon Shield suit) HD animation package.
     * Directly owned by [HdMmprGreenAndDragonzordFullBodyManifest] across all 14 sequences (260 frames),
     * preserving Option B identity, per-move weapon/holster continuity, and Dragon Shield cues.
     */
    val mmprGreenPackage: HdCharacterAnimPackage =
        HdMmprGreenAndDragonzordFullBodyManifest.mmprGreenBasePackage

    /**
     * MMPR Green Ranger — Metallic Mode (`suit_mmpr_green_metallic`) HD animation package.
     * Directly owned by [HdMmprGreenAndDragonzordFullBodyManifest] across all 14 sequences (260 frames),
     * distinguishing Metallic Emerald Armor form & reverse transformation while sharing core mastery.
     */
    val mmprGreenMetallicPackage: HdCharacterAnimPackage =
        HdMmprGreenAndDragonzordFullBodyManifest.mmprGreenMetallicPackage

    /**
     * Exact Dragonzord (`zord_dragonzord`, TV-canon mechanical dinosaur) HD animation package.
     * Expanded 10-sequence full-body articulated Option B rework (212 frames @ 13–20 FPS) featuring
     * idle, taunt & dragon roar with arms raised, walking, heavy tail sweeps, drill tail attacks,
     * physical finger missile barrage, and concentrated emerald orb energy bursts.
     */
    val dragonzordPackage: HdCharacterAnimPackage = HdMmprGreenAndDragonzordFullBodyManifest.dragonzordPackage

    val ninjaCrimsonPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdThunderSpritePackages.ninjaCrimsonPackage),
    )
    val ninjaNavyPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdThunderSpritePackages.ninjaNavyPackage),
    )
    val crimsonBeetleZordPackage: HdCharacterAnimPackage = HdThunderSpritePackages.crimsonBeetleZordPackage
    val navyBeetleZordPackage: HdCharacterAnimPackage = HdThunderSpritePackages.navyBeetleZordPackage
    val thunderMegazordPackage: HdCharacterAnimPackage = HdThunderSpritePackages.thunderMegazordPackage
    val ninjaRedPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdNinjaStormSpritePackages.redWindRangerPackage),
    )
    val ninjaBluePackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdNinjaStormSpritePackages.blueWindRangerPackage),
    )
    val ninjaYellowPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdNinjaStormSpritePackages.yellowWindRangerPackage),
    )
    val ninjaGreenPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdNinjaStormSpritePackages.greenSamuraiRangerBasePackage),
    )
    val ninjaGreenSuperPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdNinjaStormSpritePackages.greenSamuraiRangerSuperPackage),
    )
    val samuraiStarChopperPackage: HdCharacterAnimPackage = HdNinjaStormSpritePackages.samuraiStarChopperPackage
    val samuraiStarBattlePackage: HdCharacterAnimPackage = HdNinjaStormSpritePackages.samuraiStarBattlePackage
    val turboRedPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdTurboSpritePackages.turboRedPackage),
    )
    val turboBluePackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdTurboSpritePackages.turboBluePackage),
    )
    val turboGreenPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdTurboSpritePackages.turboGreenPackage),
    )
    val turboYellowPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdTurboSpritePackages.turboYellowPackage),
    )
    val turboPinkPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdTurboSpritePackages.turboPinkPackage),
    )
    val turboBlueCenturionPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdTurboSpritePackages.turboBlueCenturionPackage),
    )
    val turboRedLightningPackage: HdCharacterAnimPackage = HdTurboSpritePackages.redLightningZordPackage
    val turboMountainBlasterPackage: HdCharacterAnimPackage = HdTurboSpritePackages.mountainBlasterZordPackage
    val turboDesertThunderPackage: HdCharacterAnimPackage = HdTurboSpritePackages.desertThunderZordPackage
    val turboDuneStarPackage: HdCharacterAnimPackage = HdTurboSpritePackages.duneStarZordPackage
    val turboWindChaserPackage: HdCharacterAnimPackage = HdTurboSpritePackages.windChaserZordPackage
    val roboRacerCruiserPackage: HdCharacterAnimPackage = HdTurboSpritePackages.roboRacerCruiserPackage
    val roboRacerBattlePackage: HdCharacterAnimPackage = HdTurboSpritePackages.roboRacerBattlePackage
    val turboMegazordPackage: HdCharacterAnimPackage = HdTurboSpritePackages.turboMegazordPackage
    val lostGalaxyGreenBasePackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdInSpaceAndGalaxySpritePackages.lostGalaxyGreenBasePackage),
    )
    val lostGalaxyGreenOrionPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdInSpaceAndGalaxySpritePackages.lostGalaxyGreenOrionPackage),
    )
    val inSpaceRedPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdInSpaceAndGalaxySpritePackages.inSpaceRedPackage),
    )
    val inSpaceBlackPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdInSpaceAndGalaxySpritePackages.inSpaceBlackPackage),
    )
    val inSpaceBluePackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdInSpaceAndGalaxySpritePackages.inSpaceBluePackage),
    )
    val inSpaceYellowPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdInSpaceAndGalaxySpritePackages.inSpaceYellowPackage),
    )
    val inSpacePinkPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdInSpaceAndGalaxySpritePackages.inSpacePinkPackage),
    )
    val whiteFalconZordPackage: HdCharacterAnimPackage = HdInSpaceAndGalaxySpritePackages.whiteFalconZordPackage
    val astroMegashipZordPackage: HdCharacterAnimPackage = HdInSpaceAndGalaxySpritePackages.astroMegashipZordPackage
    val astroMegazordPackage: HdCharacterAnimPackage = HdInSpaceAndGalaxySpritePackages.astroMegazordPackage
    val lostGalaxyMagnaDefenderPackage: HdCharacterAnimPackage =
        HdInSpaceAndGalaxySpritePackages.lostGalaxyMagnaDefenderPackage
    val inSpaceSilverPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdMysticSpaceSpdSpritePackages.inSpaceSilverPackage),
    )
    val mysticRedPackage: HdCharacterAnimPackage = HdExistingRangerParitySheets.withDrawnParitySequences(
        HdMysticSpaceSpdSpritePackages.mysticRedPackage,
    )
    val mysticRedBattlizerPackage: HdCharacterAnimPackage = HdExistingRangerParitySheets.withDrawnParitySequences(
        HdMysticSpaceSpdSpritePackages.mysticRedBattlizerPackage,
    )
    val mysticBluePackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdMysticSpaceSpdSpritePackages.mysticBluePackage),
    )
    val mysticGreenPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdMysticSpaceSpdSpritePackages.mysticGreenPackage),
    )
    val mysticGoldPackage: HdCharacterAnimPackage = HdAlienZeoAndSpecialSpritePackages.mysticGoldPackage
    val mysticGoldAncientPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdMysticSpaceSpdSpritePackages.mysticGoldAncientPackage),
    )
    val spdRedPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdMysticSpaceSpdSpritePackages.spdRedPackage),
    )
    val spdBluePackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdMysticSpaceSpdSpritePackages.spdBluePackage),
    )
    val spdGreenPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdMysticSpaceSpdSpritePackages.spdGreenPackage),
    )
    val spdShadowPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdMysticSpaceSpdSpritePackages.spdShadowPackage),
    )
    val solarStreakVehiclePackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.solarStreakVehiclePackage
    val solarStreakCombatPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.solarStreakCombatPackage
    val megaWingerShipPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.megaWingerShipPackage
    val megaWingerWarriorPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.megaWingerWarriorPackage
    val deltaSquadMegazordPackage: HdCharacterAnimPackage = HdMysticSpaceSpdSpritePackages.deltaSquadMegazordPackage
    val thundersaurusMegazordPackage: HdCharacterAnimPackage = HdThundersaurusSpritePackage.thundersaurusMegazordPackage
    val timeForcePinkPackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdTimeForcePinkFullBodyManifest.timeForcePinkBasePackage),
    )
    val timeForcePinkV5Package: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdTimeForcePinkFullBodyManifest.timeForcePinkV5Package),
    )
    val timeForcePinkVectorCyclePackage: HdCharacterAnimPackage = HdRangerChoreoHelper.applyIndividualizedChoreography(
        HdExistingRangerParitySheets.withDrawnParitySequences(HdTimeForcePinkFullBodyManifest.timeForcePinkVectorCyclePackage),
    )

    private val builtInPackages: Map<String, HdCharacterAnimPackage> = linkedMapOf(
        PROTOTYPE_RANGER_ID to mmprGreenPackage,
        "suit_mmpr_green_metallic" to mmprGreenMetallicPackage,
        "ninja_crimson" to ninjaCrimsonPackage,
        "ninja_navy" to ninjaNavyPackage,
        "ninja_red" to ninjaRedPackage,
        "ninja_blue" to ninjaBluePackage,
        "ninja_yellow" to ninjaYellowPackage,
        "ninja_green" to ninjaGreenPackage,
        "ninja_green_super" to ninjaGreenSuperPackage,
        "turbo_red" to turboRedPackage,
        "turbo_blue" to turboBluePackage,
        "turbo_green" to turboGreenPackage,
        "turbo_yellow" to turboYellowPackage,
        "turbo_pink" to turboPinkPackage,
        "turbo_blue_centurion" to turboBlueCenturionPackage,
        "lost_galaxy_green" to lostGalaxyGreenBasePackage,
        "lost_galaxy_green_orion" to lostGalaxyGreenOrionPackage,
        "in_space_red" to inSpaceRedPackage,
        "in_space_black" to inSpaceBlackPackage,
        "in_space_blue" to inSpaceBluePackage,
        "in_space_yellow" to inSpaceYellowPackage,
        "in_space_pink" to inSpacePinkPackage,
        "in_space_silver" to inSpaceSilverPackage,
        "mystic_red" to mysticRedPackage,
        "mystic_red_battlizer" to mysticRedBattlizerPackage,
        "mystic_blue" to mysticBluePackage,
        "mystic_green" to mysticGreenPackage,
        // Base Solaris Knight Ranger Form uses newly approved Option B rework sprite in ApprovedRangerArtworkRegistry.
        "mystic_gold_ancient" to mysticGoldAncientPackage,
        "spd_red" to spdRedPackage,
        "spd_blue" to spdBluePackage,
        "spd_green" to spdGreenPackage,
        "spd_shadow" to spdShadowPackage,
        "time_force_pink" to timeForcePinkPackage,
        "time_force_pink_v5" to timeForcePinkV5Package,
        "suit_time_force_pink_vector_cycle" to timeForcePinkVectorCyclePackage,
        PROTOTYPE_ZORD_ID to dragonzordPackage,
        "zord_crimson_beetle" to crimsonBeetleZordPackage,
        "zord_navy_beetle" to navyBeetleZordPackage,
        "combo_ninja_thunder_megazord" to thunderMegazordPackage,
        "zord_samurai_star_chopper" to samuraiStarChopperPackage,
        "zord_samurai_star_battle" to samuraiStarBattlePackage,
        "zord_turbo_red_lightning" to turboRedLightningPackage,
        "zord_turbo_mountain_blaster" to turboMountainBlasterPackage,
        "zord_turbo_desert_thunder" to turboDesertThunderPackage,
        "zord_turbo_dune_star" to turboDuneStarPackage,
        "zord_turbo_wind_chaser" to turboWindChaserPackage,
        "zord_robo_racer_cruiser" to roboRacerCruiserPackage,
        "zord_robo_racer_battle" to roboRacerBattlePackage,
        "zord_turbo_megazord" to turboMegazordPackage,
        "zord_white_falcon" to whiteFalconZordPackage,
        "zord_astro_megaship" to astroMegashipZordPackage,
        "zord_astro_megazord" to astroMegazordPackage,
        "zord_thundersaurus" to thundersaurusMegazordPackage,
        "lost_galaxy_magna_defender" to lostGalaxyMagnaDefenderPackage,
        "zord_torozord" to HdInSpaceAndGalaxySpritePackages.torozordMegaDefenderPackage,
        "zord_torozord_bull" to HdInSpaceAndGalaxySpritePackages.torozordBullPackage,
        "zord_torozord_mounted" to HdInSpaceAndGalaxySpritePackages.torozordMountedPackage,
        "zord_torozord_megazord" to HdInSpaceAndGalaxySpritePackages.torozordMegazordPackage,
        // Solar Streak Megazord (Warrior & Train), Mega Winger (Warrior & Ship), and S.P.D. Delta Squad Megazord resolve through ApprovedRangerArtworkRegistry (or runtimeOverrides once approved animation sheets are supplied).
    ) + HdMmprAndDinoSpritePackages.allPackages + HdAlienZeoAndSpecialSpritePackages.allPackages + HdAlternateSuitSpritePackages.allPackages

    private val builtInEnemyPackages: Map<String, HdCharacterAnimPackage> =
        HdMachineMoonBaseEnemyPackages.allWave2And3Packages

    /**
     * All entity IDs currently registered in the HD Sprite-Sheet Animation Framework (Rangers & Zords).
     */
    fun registeredEntityIds(): Set<String> = builtInPackages.keys + runtimeOverrides.keys

    /**
     * All Machine Moon Base Enemy & Boss entity IDs currently registered in the HD Sprite-Sheet Framework.
     */
    fun registeredEnemyEntityIds(): Set<String> = builtInEnemyPackages.keys +
        runtimeOverrides.values.filter {
            it.entityClass == HdEntityClass.ENEMY || it.entityClass == HdEntityClass.BOSS
        }.map { it.entityId }

    fun allPackages(): List<HdCharacterAnimPackage> =
        (builtInPackages + runtimeOverrides).values.toList()

    fun allEnemyPackages(): List<HdCharacterAnimPackage> =
        (builtInEnemyPackages + runtimeOverrides.filterValues {
            it.entityClass == HdEntityClass.ENEMY || it.entityClass == HdEntityClass.BOSS
        }).values.toList()

    data class RangerCellOpaqueBounds(
        val widthFraction: Float,
        val heightFraction: Float,
    )

    /**
     * Measured frame-0 opaque bounding box inside 256×256 cells for each Ranger package's canonical
     * idle sheet (`STANDARD_IDLE`). Used by [resolveRangerDrawScale] so every non-Auric Tier B
     * Ranger renders at identical presented width (`0.690f`) and height (`0.758f`).
     */
    private val rangerCanonicalIdleCellBounds: Map<String, RangerCellOpaqueBounds> = mapOf(
        "mmpr_green" to RangerCellOpaqueBounds(0.6680f, 0.8438f),
        "suit_mmpr_green_metallic" to RangerCellOpaqueBounds(0.6680f, 0.8438f),
        "ninja_crimson" to RangerCellOpaqueBounds(0.7188f, 0.7578f),
        "ninja_navy" to RangerCellOpaqueBounds(0.7109f, 0.7578f),
        "ninja_red" to RangerCellOpaqueBounds(0.7422f, 0.7578f),
        "ninja_blue" to RangerCellOpaqueBounds(0.7344f, 0.7578f),
        "ninja_yellow" to RangerCellOpaqueBounds(0.7266f, 0.7578f),
        "ninja_green" to RangerCellOpaqueBounds(0.6680f, 0.7266f),
        "ninja_green_super" to RangerCellOpaqueBounds(0.6680f, 0.7266f),
        "turbo_red" to RangerCellOpaqueBounds(0.6641f, 0.7734f),
        "turbo_blue" to RangerCellOpaqueBounds(0.6953f, 0.7734f),
        "turbo_green" to RangerCellOpaqueBounds(0.6797f, 0.7734f),
        "turbo_yellow" to RangerCellOpaqueBounds(0.6758f, 0.7734f),
        "turbo_pink" to RangerCellOpaqueBounds(0.7148f, 0.7734f),
        "turbo_blue_centurion" to RangerCellOpaqueBounds(0.6484f, 0.7734f),
        "lost_galaxy_green" to RangerCellOpaqueBounds(0.6484f, 0.7734f),
        "lost_galaxy_green_orion" to RangerCellOpaqueBounds(0.6719f, 0.7734f),
        "in_space_red" to RangerCellOpaqueBounds(0.6484f, 0.7578f),
        "in_space_black" to RangerCellOpaqueBounds(0.6641f, 0.7578f),
        "in_space_blue" to RangerCellOpaqueBounds(0.7500f, 0.7578f),
        "in_space_yellow" to RangerCellOpaqueBounds(0.7109f, 0.7578f),
        "in_space_pink" to RangerCellOpaqueBounds(0.7578f, 0.7578f),
        "in_space_silver" to RangerCellOpaqueBounds(0.6562f, 0.7578f),
        "mystic_red" to RangerCellOpaqueBounds(0.8164f, 0.7812f),
        "mystic_red_battlizer" to RangerCellOpaqueBounds(0.8125f, 0.7734f),
        "mystic_blue" to RangerCellOpaqueBounds(0.7266f, 0.7578f),
        "mystic_green" to RangerCellOpaqueBounds(0.7422f, 0.7578f),
        "mystic_gold" to RangerCellOpaqueBounds(0.7539f, 0.7578f),
        "mystic_gold_ancient" to RangerCellOpaqueBounds(0.7422f, 0.7422f),
        "spd_red" to RangerCellOpaqueBounds(0.7109f, 0.7578f),
        "spd_blue" to RangerCellOpaqueBounds(0.6875f, 0.7578f),
        "spd_green" to RangerCellOpaqueBounds(0.7305f, 0.7578f),
        "spd_shadow" to RangerCellOpaqueBounds(0.6797f, 0.7578f),
        "time_force_pink" to RangerCellOpaqueBounds(0.7188f, 0.7734f),
        "time_force_pink_v5" to RangerCellOpaqueBounds(0.6484f, 0.7734f),
        "suit_time_force_pink_vector_cycle" to RangerCellOpaqueBounds(0.7656f, 0.7578f),
    ) + HdUniversalCanonicalBounds.boundsByEntityId

    fun canonicalIdleBoundsForRangerPackage(pkg: HdCharacterAnimPackage): RangerCellOpaqueBounds? =
        rangerCanonicalIdleCellBounds[pkg.entityId]

    /**
     * Computes `(scaleX, scaleY)` for a Tier B Ranger animation package so that its presented
     * idle silhouette matches [com.example.ui.hd2d.ApprovedRangerArtworkRegistry.CANONICAL_RANGER_WIDTH_FRACTION]
     * and [com.example.ui.hd2d.ApprovedRangerArtworkRegistry.CANONICAL_RANGER_HEIGHT_FRACTION]
     * uniformly across every Ranger, suit form, and game mode (except Auric via outer multiplier).
     */
    fun resolveRangerDrawScale(pkg: HdCharacterAnimPackage): Pair<Float, Float> {
        if (pkg.entityClass != HdEntityClass.RANGER) {
            return pkg.pivot.referenceScale to pkg.pivot.referenceScale
        }
        val bounds = canonicalIdleBoundsForRangerPackage(pkg)
            ?: return pkg.pivot.referenceScale to pkg.pivot.referenceScale
        val scaleX = com.example.ui.hd2d.ApprovedRangerArtworkRegistry.CANONICAL_RANGER_WIDTH_FRACTION /
            bounds.widthFraction.coerceIn(0.45f, 1.0f)
        val scaleY = com.example.ui.hd2d.ApprovedRangerArtworkRegistry.CANONICAL_RANGER_HEIGHT_FRACTION /
            bounds.heightFraction.coerceIn(0.55f, 1.0f)
        return scaleX to scaleY
    }

    /**
     * Resolves an HD sprite-sheet package for a Ranger, including in-battle Mode Changes
     * (`mmpr_green`, `ninja_green`, `lost_galaxy_green`, `mystic_red`, `mystic_gold`, and `time_force_pink`)
     * and dual-loadout weapon stances (`wpn_time_force_pink_v5`).
     */
    fun resolveRangerPackage(
        rangerId: String,
        suitFormId: String? = null,
        equippedAlternateWeaponId: String? = null,
    ): HdCharacterAnimPackage? {
        if (rangerId == "mmpr_red" && suitFormId.equals("suit_mmpr_red_dragon_shield", ignoreCase = true)) {
            return runtimeOverrides["suit_mmpr_red_dragon_shield"] ?: HdAlternateSuitSpritePackages.suitMmprRedDragonShieldPackage
        }
        if (rangerId == "mmpr_blue" && suitFormId.equals("suit_mmpr_blue_metallic", ignoreCase = true)) {
            return runtimeOverrides["suit_mmpr_blue_metallic"] ?: HdAlternateSuitSpritePackages.suitMmprBlueMetallicPackage
        }
        if (rangerId == "mmpr_pink" && suitFormId.equals("suit_mmpr_pink_metallic", ignoreCase = true)) {
            return runtimeOverrides["suit_mmpr_pink_metallic"] ?: HdAlternateSuitSpritePackages.suitMmprPinkMetallicPackage
        }
        if (rangerId == "mmpr_white" && suitFormId.equals("suit_mmpr_white_metallic", ignoreCase = true)) {
            return runtimeOverrides["suit_mmpr_white_metallic"] ?: HdAlternateSuitSpritePackages.suitMmprWhiteMetallicPackage
        }
        if (rangerId == "mmpr_green" && suitFormId.equals("suit_mmpr_green_metallic", ignoreCase = true)) {
            return runtimeOverrides["suit_mmpr_green_metallic"] ?: mmprGreenMetallicPackage
        }
        if (rangerId == "ninja_green" && suitFormId.equals("suit_ninja_green_super_samurai", ignoreCase = true)) {
            return runtimeOverrides["ninja_green_super"] ?: ninjaGreenSuperPackage
        }
        if (rangerId == "lost_galaxy_green" && suitFormId.equals("suit_lost_galaxy_green_orion", ignoreCase = true)) {
            return runtimeOverrides["lost_galaxy_green_orion"] ?: lostGalaxyGreenOrionPackage
        }
        if (rangerId == "mystic_red" && suitFormId.equals("suit_mystic_red_battlizer", ignoreCase = true)) {
            return runtimeOverrides["mystic_red_battlizer"] ?: mysticRedBattlizerPackage
        }
        if (rangerId == "mystic_red" && suitFormId.equals("suit_mystic_red_legend", ignoreCase = true)) {
            return runtimeOverrides["suit_mystic_red_legend"] ?: HdAlternateSuitSpritePackages.suitMysticRedLegendPackage
        }
        if (rangerId == "mystic_blue" && suitFormId.equals("suit_mystic_blue_legend", ignoreCase = true)) {
            return runtimeOverrides["suit_mystic_blue_legend"] ?: HdAlternateSuitSpritePackages.suitMysticBlueLegendPackage
        }
        if (rangerId == "mystic_green" && suitFormId.equals("suit_mystic_green_legend", ignoreCase = true)) {
            return runtimeOverrides["suit_mystic_green_legend"] ?: HdAlternateSuitSpritePackages.suitMysticGreenLegendPackage
        }
        if (rangerId == "mystic_gold" && suitFormId.equals("suit_mystic_gold_ancient_mystic", ignoreCase = true)) {
            return runtimeOverrides["mystic_gold_ancient"] ?: mysticGoldAncientPackage
        }
        if (rangerId == "time_force_pink" && suitFormId.equals("suit_time_force_pink_vector_cycle", ignoreCase = true)) {
            return runtimeOverrides["suit_time_force_pink_vector_cycle"] ?: timeForcePinkVectorCyclePackage
        }
        if (rangerId == "mmpr_ninjor" && suitFormId.equals("suit_mmpr_ninjor_classic_shinobi", ignoreCase = true)) {
            return runtimeOverrides["suit_mmpr_ninjor_classic_shinobi"] ?: HdAlternateSuitSpritePackages.suitMmprNinjorClassicShinobiPackage
        }
        if (rangerId == "mmpr_ninjor" && suitFormId.equals("suit_mmpr_ninjor_battle", ignoreCase = true)) {
            return runtimeOverrides["suit_mmpr_ninjor_battle"] ?: HdAlternateSuitSpritePackages.suitMmprNinjorBattlePackage
        }
        if (rangerId == "dino_red" && suitFormId.equals("suit_dino_red_super", ignoreCase = true)) {
            return runtimeOverrides["suit_dino_red_super"] ?: HdAlternateSuitSpritePackages.suitDinoRedSuperPackage
        }
        if (rangerId == "dino_black" && suitFormId.equals("suit_dino_black_super", ignoreCase = true)) {
            return runtimeOverrides["suit_dino_black_super"] ?: HdAlternateSuitSpritePackages.suitDinoBlackSuperPackage
        }
        if (rangerId == "dino_yellow" && suitFormId.equals("suit_dino_yellow_super", ignoreCase = true)) {
            return runtimeOverrides["suit_dino_yellow_super"] ?: HdAlternateSuitSpritePackages.suitDinoYellowSuperPackage
        }
        if (rangerId == "dino_white" && suitFormId.equals("suit_dino_white_super", ignoreCase = true)) {
            return runtimeOverrides["suit_dino_white_super"] ?: HdAlternateSuitSpritePackages.suitDinoWhiteSuperPackage
        }
        if (rangerId == "overdrive_blue" && suitFormId.equals("suit_overdrive_blue_battlizer", ignoreCase = true)) {
            return runtimeOverrides["suit_overdrive_blue_battlizer"] ?: HdAlternateSuitSpritePackages.suitOverdriveBlueBattlizerPackage
        }
        if (rangerId == "ranger_phantom" && suitFormId.equals("suit_phantom_invisible", ignoreCase = true)) {
            return runtimeOverrides["suit_phantom_invisible"] ?: HdAlternateSuitSpritePackages.suitPhantomInvisiblePackage
        }
        if (rangerId == "ninja_crimson" && suitFormId.equals("suit_ninja_crimson_plate", ignoreCase = true)) {
            return runtimeOverrides["suit_ninja_crimson_plate"] ?: HdAlternateSuitSpritePackages.suitNinjaCrimsonPlatePackage
        }
        if (rangerId == "ninja_navy" && suitFormId.equals("suit_ninja_navy_plate", ignoreCase = true)) {
            return runtimeOverrides["suit_ninja_navy_plate"] ?: HdAlternateSuitSpritePackages.suitNinjaNavyPlatePackage
        }
        val isBaseClassicSuit = suitFormId.isNullOrBlank() ||
            suitFormId.equals("classic", ignoreCase = true) ||
            suitFormId.equals("standard", ignoreCase = true)
        if (!isBaseClassicSuit) return null
        if (rangerId == "time_force_pink" && equippedAlternateWeaponId == "wpn_time_force_pink_v5") {
            return runtimeOverrides["time_force_pink_v5"] ?: timeForcePinkV5Package
        }
        val pkg = runtimeOverrides[rangerId] ?: builtInPackages[rangerId] ?: return null
        return pkg.takeIf { it.entityClass == HdEntityClass.RANGER }
    }

    /**
     * Resolves an HD sprite-sheet package for a Zord or Megazord, including multi-form Zords
     * (`zord_samurai_star`, `zord_robo_racer`, `zord_astro_megazord`, `zord_solaris_titan`,
     * `zord_mega_winger`, and `zord_delta_squad`).
     */
    fun resolveZordPackage(
        zordId: String,
        formId: String = "",
    ): HdCharacterAnimPackage? {
        if (zordId == "zord_samurai_star" || zordId == "zord_samurai_star_chopper") {
            return if (formId.equals("battle", ignoreCase = true) || formId.equals("megazord", ignoreCase = true)) {
                runtimeOverrides["zord_samurai_star_battle"] ?: samuraiStarBattlePackage
            } else {
                runtimeOverrides["zord_samurai_star_chopper"] ?: samuraiStarChopperPackage
            }
        }
        if (zordId == "zord_samurai_star_battle") {
            return runtimeOverrides["zord_samurai_star_battle"] ?: samuraiStarBattlePackage
        }
        if (zordId == "zord_robo_racer") {
            return if (formId.equals("cruiser", ignoreCase = true) || formId.equals("police", ignoreCase = true)) {
                runtimeOverrides["zord_robo_racer_cruiser"] ?: roboRacerCruiserPackage
            } else {
                runtimeOverrides["zord_robo_racer_battle"] ?: roboRacerBattlePackage
            }
        }
        if (zordId == "zord_robo_racer_cruiser") {
            return runtimeOverrides["zord_robo_racer_cruiser"] ?: roboRacerCruiserPackage
        }
        if (zordId == "zord_robo_racer_battle") {
            return runtimeOverrides["zord_robo_racer_battle"] ?: roboRacerBattlePackage
        }
        if (zordId == "zord_astro_megazord") {
            return if (formId.equals("megaship", ignoreCase = true) || formId.equals("ship", ignoreCase = true)) {
                runtimeOverrides["zord_astro_megaship"] ?: astroMegashipZordPackage
            } else {
                runtimeOverrides["zord_astro_megazord"] ?: astroMegazordPackage
            }
        }
        if (zordId == "zord_astro_megaship") {
            return runtimeOverrides["zord_astro_megaship"] ?: astroMegashipZordPackage
        }
        // Solar Streak Megazord (Warrior & Train) uses newly approved Option B sprites via ApprovedRangerArtworkRegistry
        // (runtimeOverrides still honored if custom animation sheets are later supplied).
        if (zordId == "zord_solaris_titan" || zordId == "zord_solar_streak_combat") {
            return if (formId.equals("vehicle", ignoreCase = true) || formId.equals("train", ignoreCase = true)) {
                runtimeOverrides["zord_solar_streak_vehicle"]
            } else {
                runtimeOverrides["zord_solar_streak_combat"]
            }
        }
        if (zordId == "zord_solar_streak_vehicle") {
            return runtimeOverrides["zord_solar_streak_vehicle"]
        }
        // Mega Winger Warrior & Ship use newly approved Option B sprites via ApprovedRangerArtworkRegistry
        // (runtimeOverrides still honored if custom animation sheets are later supplied).
        if (zordId == "zord_mega_winger" || zordId == "zord_mega_winger_warrior") {
            return if (formId.equals("ship", ignoreCase = true) || formId.equals("fighter", ignoreCase = true) || formId.equals("vehicle", ignoreCase = true)) {
                runtimeOverrides["zord_mega_winger_ship"]
            } else {
                runtimeOverrides["zord_mega_winger_warrior"]
            }
        }
        if (zordId == "zord_mega_winger_ship") {
            return runtimeOverrides["zord_mega_winger_ship"]
        }
        // Delta Squad Megazord uses newly approved Option B v2 sprite via ApprovedRangerArtworkRegistry
        // (runtimeOverrides still honored if custom animation sheets are later supplied).
        if (zordId == "zord_delta_squad") {
            return runtimeOverrides["zord_delta_squad"]
        }
        if (zordId == "zord_torozord") {
            return when {
                formId.equals("torozord", ignoreCase = true) || formId.equals("bull", ignoreCase = true) ->
                    runtimeOverrides["zord_torozord_bull"] ?: builtInPackages["zord_torozord_bull"]
                formId.equals("mounted", ignoreCase = true) ->
                    runtimeOverrides["zord_torozord_mounted"] ?: builtInPackages["zord_torozord_mounted"]
                formId.equals("toro_megazord", ignoreCase = true) || formId.equals("megazord", ignoreCase = true) ->
                    runtimeOverrides["zord_torozord_megazord"] ?: builtInPackages["zord_torozord_megazord"]
                else ->
                    runtimeOverrides["zord_torozord"] ?: builtInPackages["zord_torozord"]
            }
        }
        val isBaseForm = formId.isBlank() ||
            formId.equals("standard", ignoreCase = true) ||
            formId.equals("classic", ignoreCase = true)
        if (!isBaseForm) return null
        val pkg = runtimeOverrides[zordId] ?: builtInPackages[zordId] ?: return null
        return pkg.takeIf {
            it.entityClass == HdEntityClass.ZORD || it.entityClass == HdEntityClass.MEGAZORD
        }
    }

    /**
     * Resolves an HD sprite-sheet animation package for Machine Moon Base Wave 2 & Wave 3 enemies/bosses,
     * honoring unit ID, codexKey, display name, MachineEnemyRole, and Giant Boss state.
     */
    fun resolveEnemyPackage(
        enemyId: String,
        enemyName: String = "",
        codexKey: String = "",
        machineRole: com.example.combat.MachineEnemyRole = com.example.combat.MachineEnemyRole.NONE,
        isGiant: Boolean = false,
        cogRole: com.example.combat.CogSpecialistRole = com.example.combat.CogSpecialistRole.BASIC,
    ): HdCharacterAnimPackage? {
        val combined = "$enemyId $codexKey $enemyName".lowercase()
        val idLower = enemyId.lowercase()
        val isNonBossCog = !idLower.startsWith("boss_") &&
            idLower != "giant_king_mondo" &&
            (idLower.contains("_cog") || idLower.contains("cog_") || idLower.startsWith("mmb_"))
        val canonicalId = when {
            !isNonBossCog && ((isGiant && ("mondo" in combined)) || "giant_king_mondo" in combined || "giant mondo" in combined) -> "giant_king_mondo"
            !isNonBossCog && "mondo" in combined -> "king_mondo"
            !isNonBossCog && "machina" in combined -> "queen_machina"
            !isNonBossCog && "gasket" in combined -> "prince_gasket"
            !isNonBossCog && "archerina" in combined -> "princess_archerina"
            !isNonBossCog && "sprocket" in combined -> "prince_sprocket"
            !isNonBossCog && ("orbus_solo" in combined || enemyId.equals("orbus", ignoreCase = true)) -> "orbus_solo"
            !isNonBossCog && ("klank_solo" in combined || (enemyId.equals("klank", ignoreCase = true) && "orbus" !in combined)) -> "klank_solo"
            !isNonBossCog && ("klank" in combined || "orbus" in combined) -> "klank_orbus"
            "necromancer" in combined -> "necromancer_cog_soldier"
            "golden_cog" in combined || "golden cog" in combined || "gold_cog" in combined || "gold cog" in combined -> "golden_cog_soldier"
            "giant_cog" in combined || "giant cog" in combined || "giant_royal_cog" in combined -> "giant_cog_soldier"
            "royal_machine_guard" in combined || "royal machine guard" in combined || "royal guard" in combined || "praetorian" in combined || "crown_automaton" in combined -> "royal_machine_guard"
            "bomb" in combined || "saboteur" in combined || machineRole == com.example.combat.MachineEnemyRole.SABOTEUR_BOMB_COG -> "bomb_cog"
            "conduit" in combined || "drone" in combined || machineRole == com.example.combat.MachineEnemyRole.CONDUIT_SUPPORT_DRONE -> "conduit_drone"
            "artillery" in combined || "bombardier" in combined || "marksman" in combined || "sniper" in combined ||
                machineRole == com.example.combat.MachineEnemyRole.ARTILLERY_MARKSMAN -> "machine_artillery"
            cogRole == com.example.combat.CogSpecialistRole.TECHNICIAN || "technician" in combined || "repair" in combined -> "cog_technician"
            cogRole == com.example.combat.CogSpecialistRole.OPERATOR || "operator" in combined || "sensor" in combined || "prism" in combined -> "cog_operator"
            cogRole == com.example.combat.CogSpecialistRole.COMMANDER || "commander" in combined || "electrical" in combined || "surge" in combined || "enforcer" in combined -> "cog_commander"
            "cog" in combined || "targeting" in combined || "machine" in combined || "sentinel" in combined || "automaton" in combined -> "basic_cog"
            else -> null
        } ?: return null

        return runtimeOverrides[canonicalId] ?: builtInEnemyPackages[canonicalId]
    }

    /**
     * Maps live Machine Moon Base enemy/boss combat state, Phase 4 enemy role cues, Phase 5 boss phase state,
     * and King Mondo's upset/angry ear-sparks reaction into the authoritative [HdEnemyAnimState].
     */
    fun resolveEnemyState(
        isAlive: Boolean = true,
        isHit: Boolean = false,
        isAttacking: Boolean = false,
        isGiant: Boolean = false,
        isBoss: Boolean = false,
        isExposed: Boolean = false,
        isStaggered: Boolean = false,
        isGuarding: Boolean = false,
        isAngryEarSparks: Boolean = false,
        isIntroTaunt: Boolean = false,
        isPhaseTransition: Boolean = false,
        isEnvSynchronize: Boolean = false,
        hasActiveBombFuse: Boolean = false,
        hasShieldTether: Boolean = false,
        activeIntentType: com.example.combat.EnemyIntentType? = null,
        enemyAnimCue: com.example.combat.EnemyAnimStateCue = com.example.combat.EnemyAnimStateCue.ALERT_READY,
        vfxKind: VfxKind? = null,
        abilityName: String? = null,
        inCombat: Boolean = true,
    ): HdEnemyAnimState {
        if (!isAlive) {
            return if (isGiant) HdEnemyAnimState.GIANT_COLLAPSE else HdEnemyAnimState.DEFEAT
        }
        if (isAngryEarSparks) return HdEnemyAnimState.ANGRY_EAR_SPARKS
        if (isPhaseTransition) return HdEnemyAnimState.PHASE_TRANSITION
        if (isIntroTaunt) return HdEnemyAnimState.INTRO_TAUNT
        if (isEnvSynchronize) return HdEnemyAnimState.ENV_SYNCHRONIZE
        if (isHit) return HdEnemyAnimState.HIT_REACTION
        if (isStaggered || enemyAnimCue == com.example.combat.EnemyAnimStateCue.INTERRUPT_STAGGER) {
            return HdEnemyAnimState.INTERRUPT_STAGGER
        }
        if (isAttacking) {
            val lower = abilityName?.lowercase().orEmpty()
            if (isGiant) {
                return when {
                    vfxKind == VfxKind.ULTIMATE || "judgment" in lower || "decree" in lower -> HdEnemyAnimState.ULTIMATE_FINISHER
                    vfxKind == VfxKind.SPECIAL || vfxKind == VfxKind.GRID_POWER || "beam" in lower || "laser" in lower || "tempest" in lower || "lightning" in lower || "bolt" in lower -> HdEnemyAnimState.GIANT_BEAM
                    else -> HdEnemyAnimState.GIANT_SWEEP
                }
            }
            return when {
                isBoss && (vfxKind == VfxKind.ULTIMATE || "decree" in lower || "judgment" in lower || "heart-piercer" in lower || "orbital" in lower) -> HdEnemyAnimState.ULTIMATE_FINISHER
                vfxKind == VfxKind.SPECIAL || vfxKind == VfxKind.GRID_POWER || "beam" in lower || "barrage" in lower || "bomb" in lower || "volley" in lower || "surge" in lower -> HdEnemyAnimState.SPECIAL_ABILITY
                else -> HdEnemyAnimState.BASIC_ATTACK
            }
        }
        if (isExposed || enemyAnimCue == com.example.combat.EnemyAnimStateCue.VULNERABLE_EXPOSED) {
            return HdEnemyAnimState.VULNERABLE_EXPOSED
        }
        if (hasActiveBombFuse || activeIntentType == com.example.combat.EnemyIntentType.BOMB_COUNTDOWN ||
            enemyAnimCue == com.example.combat.EnemyAnimStateCue.MECHANIC_INTERACT
        ) {
            return HdEnemyAnimState.MECHANIC_INTERACT
        }
        if (isGuarding || hasShieldTether || activeIntentType == com.example.combat.EnemyIntentType.SHIELD_GUARD ||
            enemyAnimCue == com.example.combat.EnemyAnimStateCue.GUARD_SHIELD
        ) {
            return HdEnemyAnimState.GUARD_SHIELD
        }
        if (activeIntentType == com.example.combat.EnemyIntentType.CROSSHAIR_MARKED_SNIPE ||
            activeIntentType == com.example.combat.EnemyIntentType.LIGHTNING_CHARGED_AOE ||
            enemyAnimCue == com.example.combat.EnemyAnimStateCue.TELEGRAPH_CHARGE
        ) {
            return HdEnemyAnimState.TELEGRAPH_CHARGE
        }
        return if (inCombat) HdEnemyAnimState.ALERT_READY else HdEnemyAnimState.IDLE
    }

    /**
     * Supports drop-in asset replacement or future character expansion at runtime without
     * rebuilding unrelated gameplay systems.
     */
    fun registerRuntimeOverride(pkg: HdCharacterAnimPackage) {
        runtimeOverrides[pkg.entityId] = pkg
    }

    fun clearRuntimeOverrides() {
        runtimeOverrides.clear()
    }

    /**
     * Maps existing Ranger combat & presentation states cleanly into all [HdRangerAnimState] values
     * (including [HdRangerAnimState.MODE_TRANSFORM] for in-battle Mode Changes).
     */
    fun resolveRangerState(
        category: RangerAnimCategory,
        pose: Hd2dRangerAnimPose,
        isActing: Boolean,
        isAttacking: Boolean,
        isHit: Boolean,
        inCombat: Boolean = false,
        vfxKind: VfxKind? = null,
        abilityName: String? = null,
        isBlockingOrParrying: Boolean = false,
        rangerId: String? = null,
        suitFormId: String? = null,
    ): HdRangerAnimState {
        if (category == RangerAnimCategory.DEFEAT || pose == Hd2dRangerAnimPose.DEFEAT) {
            return HdRangerAnimState.DEFEAT
        }
        if (category == RangerAnimCategory.VICTORY || pose == Hd2dRangerAnimPose.VICTORY) {
            return HdRangerAnimState.VICTORY
        }
        if (vfxKind == VfxKind.MODE_CHANGE) {
            return HdRangerAnimState.MODE_TRANSFORM
        }
        val lowerName = abilityName?.lowercase().orEmpty()
        val isClassicMmprGreen = rangerId == "mmpr_green" && suitFormId.isNullOrBlank()
        val isClassicMmprGreenOffensiveCounterChord =
            isClassicMmprGreen &&
                !isBlockingOrParrying &&
                category != RangerAnimCategory.DEFENSIVE_REACTION &&
                pose != Hd2dRangerAnimPose.ATTACK_SUPPORT &&
                lowerName.contains("counter-chord")
        if (isBlockingOrParrying ||
            category == RangerAnimCategory.DEFENSIVE_REACTION ||
            pose == Hd2dRangerAnimPose.ATTACK_SUPPORT ||
            lowerName.contains("mystic seal") ||
            (lowerName.contains("counter-chord") && !isClassicMmprGreenOffensiveCounterChord) ||
            lowerName.contains("matrix shield") ||
            lowerName.contains("containment shield") ||
            lowerName.contains("hermes shield") ||
            lowerName.contains("carapace") ||
            lowerName.contains("aegis") ||
            lowerName.contains("bastion") ||
            lowerName.contains("barrier") ||
            lowerName.contains("guard") ||
            lowerName.contains("invisibility") ||
            lowerName.contains("cloak") ||
            lowerName.contains("dragon shield transfer")
        ) {
            return HdRangerAnimState.BLOCK_REACTION
        }
        if (isHit || category == RangerAnimCategory.DAMAGE_REACTION || pose == Hd2dRangerAnimPose.HIT) {
            return HdRangerAnimState.HIT_REACTION
        }
        if (isAttacking ||
            category == RangerAnimCategory.BASIC_ATTACK ||
            category == RangerAnimCategory.WEAPON_ATTACK ||
            category == RangerAnimCategory.SIGNATURE_ATTACK
        ) {
            if (rangerId == "lost_galaxy_magna_defender") {
                return when {
                    vfxKind == VfxKind.COMBO -> HdRangerAnimState.COMBO_SEQUENCE
                    vfxKind == VfxKind.ULTIMATE || lowerName.contains("nova judgment") || lowerName.contains("judgment") ->
                        HdRangerAnimState.ULTIMATE_ABILITY // Blaster Mode Overdrive Two-Hand Brace
                    vfxKind == VfxKind.WEAPON_ABILITY ||
                        category == RangerAnimCategory.WEAPON_ATTACK ||
                        lowerName.contains("rend") ||
                        lowerName.contains("crescent cleave") ||
                        (lowerName.contains("saber") && !lowerName.contains("saber slash")) ->
                        HdRangerAnimState.WEAPON_ATTACK // Sword Mode 2-hit rising + lunge slash
                    vfxKind == VfxKind.GRID_POWER ||
                        vfxKind == VfxKind.SPECIAL ||
                        lowerName.contains("cannon") ||
                        lowerName.contains("blaster beam") ||
                        (lowerName.contains("blaster") && !lowerName.contains("saber") && !lowerName.contains("cleave")) ->
                        HdRangerAnimState.UNIQUE_ABILITY // Blaster Mode ranged cannon volley
                    else -> HdRangerAnimState.BASIC_GRID_ATTACK // Sword Mode horizontal/diagonal knight cleave
                }
            }
            if (isClassicMmprGreen) {
                return resolveClassicMmprGreenAttackState(
                    vfxKind = vfxKind,
                    lowerName = lowerName,
                    category = category,
                )
            }
            if (rangerId == "mmpr_green") {
                return when {
                    vfxKind == VfxKind.COMBO -> HdRangerAnimState.COMBO_SEQUENCE
                    vfxKind == VfxKind.ULTIMATE ||
                        lowerName.contains("resonance") ||
                        lowerName.contains("symphony finale") -> HdRangerAnimState.ULTIMATE_ABILITY
                    vfxKind == VfxKind.SPECIAL ||
                        vfxKind == VfxKind.GRID_POWER ||
                        category == RangerAnimCategory.SIGNATURE_ATTACK ||
                        lowerName.contains("flute") ||
                        lowerName.contains("flare") -> HdRangerAnimState.UNIQUE_ABILITY
                    vfxKind == VfxKind.WEAPON_ABILITY ||
                        category == RangerAnimCategory.WEAPON_ATTACK ||
                        vfxKind == VfxKind.MELEE ||
                        lowerName.contains("dagger") -> HdRangerAnimState.WEAPON_ATTACK
                    vfxKind == VfxKind.PHYSICAL ||
                        lowerName.contains("kick") ||
                        lowerName.contains("flurry") -> HdRangerAnimState.BASIC_GRID_ATTACK
                    else -> HdRangerAnimState.BASIC_GRID_ATTACK
                }
            }
            val isExplicitNonUltimateVfx = vfxKind == VfxKind.GRID_POWER ||
                vfxKind == VfxKind.SPECIAL ||
                vfxKind == VfxKind.WEAPON_ABILITY
            return when {
                vfxKind == VfxKind.COMBO -> HdRangerAnimState.COMBO_SEQUENCE
                vfxKind == VfxKind.ULTIMATE ||
                    (!isExplicitNonUltimateVfx && (
                        lowerName.contains("resonance") ||
                            lowerName.contains("symphony finale") ||
                            lowerName.contains("academy") ||
                            lowerName.contains("overdrive") ||
                            lowerName.contains("supernova") ||
                            lowerName.contains("final strike") ||
                            lowerName.contains("phoenix inferno") ||
                            lowerName.contains("decree") ||
                            lowerName.contains("time strike") ||
                            lowerName.contains("millennium") ||
                            lowerName.contains("paradox") ||
                            lowerName.contains("vector volley") ||
                            lowerName.contains("annihilation") ||
                            lowerName.contains("ascension")
                        )) -> HdRangerAnimState.ULTIMATE_ABILITY
                lowerName.contains("melody") ||
                    lowerName.contains("flute") ||
                    lowerName.contains("cataclysm") ||
                    lowerName.contains("tempest") ||
                    lowerName.contains("redline") ||
                    lowerName.contains("drift") ||
                    lowerName.contains("siege") ||
                    lowerName.contains("slipstream") ||
                    lowerName.contains("firestorm") ||
                    lowerName.contains("wing inferno") ||
                    lowerName.contains("flame surge") ||
                    lowerName.contains("chronos") ||
                    lowerName.contains("stasis") ||
                    lowerName.contains("chrono") ||
                    lowerName.contains("roar") ||
                    lowerName.contains("eruption") ||
                    lowerName.contains("tornado") ||
                    lowerName.contains("cyclone") ||
                    lowerName.contains("wolf") ||
                    lowerName.contains("aura") ||
                    lowerName.contains("solaris") ||
                    lowerName.contains("super dino") ||
                    lowerName.contains("bio-spike") ||
                    lowerName.contains("thermal dive") ||
                    lowerName.contains("hovertek") ||
                    lowerName.contains("scream") ||
                    vfxKind == VfxKind.SPECIAL ||
                    vfxKind == VfxKind.GRID_POWER ||
                    category == RangerAnimCategory.SIGNATURE_ATTACK -> HdRangerAnimState.UNIQUE_ABILITY
                vfxKind == VfxKind.WEAPON_ABILITY ||
                    lowerName.contains("dagger") ||
                    lowerName.contains("blaster") ||
                    lowerName.contains("staff") ||
                    lowerName.contains("saber") ||
                    lowerName.contains("sword") ||
                    lowerName.contains("lance") ||
                    lowerName.contains("bow") ||
                    lowerName.contains("axe") ||
                    lowerName.contains("hammer") ||
                    lowerName.contains("fin") ||
                    lowerName.contains("laser") ||
                    lowerName.contains("slinger") ||
                    lowerName.contains("stunner") ||
                    lowerName.contains("silverizer") ||
                    lowerName.contains("saba") ||
                    lowerName.contains("lamp") ||
                    lowerName.contains("defender") ||
                    lowerName.contains("rotor") ||
                    lowerName.contains("navigator") ||
                    lowerName.contains("phoenix fire slash") ||
                    lowerName.contains("twin slash") ||
                    lowerName.contains("lightning slash") ||
                    lowerName.contains("cannon") ||
                    lowerName.contains("charger") ||
                    lowerName.contains("wind fire") ||
                    lowerName.contains("synergizer") ||
                    lowerName.contains("baton") ||
                    lowerName.contains("v5") ||
                    lowerName.contains("vector weapon") ||
                    lowerName.contains("vector cycle") ||
                    lowerName.contains("hermes") ||
                    lowerName.contains("dairen") ||
                    lowerName.contains("kunai") ||
                    lowerName.contains("ninja star") ||
                    lowerName.contains("katana") ||
                    lowerName.contains("morpher") ||
                    category == RangerAnimCategory.WEAPON_ATTACK ||
                    pose == Hd2dRangerAnimPose.ATTACK_RANGED -> HdRangerAnimState.WEAPON_ATTACK
                else -> HdRangerAnimState.BASIC_GRID_ATTACK
            }
        }
        if (category == RangerAnimCategory.MOVEMENT ||
            category == RangerAnimCategory.SELECTION ||
            isActing ||
            inCombat ||
            isClassicMmprGreen
        ) {
            return HdRangerAnimState.BATTLE_IDLE
        }
        return HdRangerAnimState.STANDARD_IDLE
    }

    /**
     * Explicit, prioritized action-routing table for Classic MMPR Green (`mmpr_green`, no suit override).
     * Eliminates global keyword collisions so:
     * - Dragon Kick Flurry (`VfxKind.MELEE`) always routes to [HdRangerAnimState.BASIC_GRID_ATTACK] (Unarmed Kick).
     * - Dragon Dagger Melody (`VfxKind.PHYSICAL`) and Emerald Dragon Resonance (`VfxKind.GRID_POWER`) route to
     *   [HdRangerAnimState.UNIQUE_ABILITY] (never Ultimate).
     * - Dragon Dagger Counter-Chord and Shadow Flute Ambush (`VfxKind.WEAPON_ABILITY`) route to
     *   [HdRangerAnimState.WEAPON_ATTACK] (Dragon Dagger, never Block or Unique).
     * - Mechanized Flute Sonic Saw (`VfxKind.WEAPON_ABILITY`) preserves its existing [HdRangerAnimState.UNIQUE_ABILITY]
     *   routing as deferred pending a dedicated weapon-specific presentation decision.
     * - Ultimates (`VfxKind.ULTIMATE`), Team Combos (`VfxKind.COMBO`), and Mode Changes retain canonical states.
     */
    private fun resolveClassicMmprGreenAttackState(
        vfxKind: VfxKind?,
        lowerName: String,
        category: RangerAnimCategory,
    ): HdRangerAnimState = when {
        vfxKind == VfxKind.COMBO -> HdRangerAnimState.COMBO_SEQUENCE
        vfxKind == VfxKind.ULTIMATE ||
            lowerName.contains("symphony finale") ||
            lowerName.contains("orbital bombardment") ||
            lowerName.contains("nightmare dragon resonance") -> HdRangerAnimState.ULTIMATE_ABILITY
        // Machine Dragon Dagger alternate weapon ability: uses two-hand flute posture paired with
        // the runtime Machine Dragon Dagger overlay and RANGER_MECHA_SONIC_SAW cog-wave VFX.
        lowerName.contains("mechanized flute sonic saw") -> HdRangerAnimState.UNIQUE_ABILITY
        // Unarmed martial move: Dragon Kick Flurry (emits VfxKind.MELEE in live CombatViewModel).
        lowerName.contains("dragon kick flurry") -> HdRangerAnimState.BASIC_GRID_ATTACK
        // Offensive weapon abilities: Dragon Dagger Counter-Chord & Shadow Flute Ambush.
        lowerName.contains("dragon dagger counter-chord") ||
            lowerName.contains("shadow flute ambush") -> HdRangerAnimState.WEAPON_ATTACK
        // Signature / Grid Power moves: Dragon Dagger Melody & Emerald Dragon Resonance.
        lowerName.contains("dragon dagger melody") ||
            lowerName.contains("emerald dragon resonance") -> HdRangerAnimState.UNIQUE_ABILITY
        vfxKind == VfxKind.GRID_POWER ||
            vfxKind == VfxKind.SPECIAL ||
            category == RangerAnimCategory.SIGNATURE_ATTACK ||
            lowerName.contains("melody") ||
            lowerName.contains("flute") ||
            lowerName.contains("flare") -> HdRangerAnimState.UNIQUE_ABILITY
        vfxKind == VfxKind.WEAPON_ABILITY ||
            category == RangerAnimCategory.WEAPON_ATTACK ||
            lowerName.contains("dagger") -> HdRangerAnimState.WEAPON_ATTACK
        vfxKind == VfxKind.MELEE ||
            vfxKind == VfxKind.PHYSICAL ||
            lowerName.contains("kick") ||
            lowerName.contains("flurry") -> HdRangerAnimState.BASIC_GRID_ATTACK
        else -> HdRangerAnimState.BASIC_GRID_ATTACK
    }

    /**
     * Maps existing Zord combat & presentation states cleanly into all 10 [HdZordAnimState] values.
     */
    fun resolveZordState(
        isHit: Boolean = false,
        isAttacking: Boolean = false,
        isMoving: Boolean = false,
        isStaggered: Boolean = false,
        isBracing: Boolean = false,
        isVictory: Boolean = false,
        isDefeat: Boolean = false,
        inCombat: Boolean = false,
        zordAttackType: ZordAttackType? = null,
        abilityName: String? = null,
        zordId: String? = null,
    ): HdZordAnimState {
        if (isDefeat) return HdZordAnimState.DEFEAT_SHUTDOWN
        if (isVictory) return HdZordAnimState.VICTORY
        if (isHit || isStaggered) return HdZordAnimState.HIT_REACTION
        if (isMoving) return HdZordAnimState.MOVEMENT_WALK
        if (isAttacking) {
            val lowerName = abilityName?.lowercase().orEmpty()
            if (zordId == "zord_torozord") {
                return when {
                    zordAttackType == ZordAttackType.MEGAZORD_FINISHER ||
                        lowerName.contains("knight axe") ||
                        lowerName.contains("axe") ||
                        lowerName.contains("crag breaker") ||
                        lowerName.contains("sovereign") ||
                        lowerName.contains("ram overdrive") ||
                        lowerName.contains("cavalry lancer") -> HdZordAnimState.SPECIAL_ATTACK
                    zordAttackType == ZordAttackType.BEAM_CANNON ||
                        lowerName.contains("twin bull") ||
                        lowerName.contains("sword") ||
                        lowerName.contains("horizon") ||
                        lowerName.contains("cavalry sweep") ||
                        lowerName.contains("eye beam") -> HdZordAnimState.TAIL_ATTACK
                    else -> HdZordAnimState.BASIC_ATTACK
                }
            }
            return when {
                zordAttackType == ZordAttackType.MEGAZORD_FINISHER ||
                    lowerName.contains("overdrive") ||
                    lowerName.contains("fighting mode") ||
                    lowerName.contains("dorsal siege") ||
                    lowerName.contains("beetle cleave") ||
                    lowerName.contains("apex drift") ||
                    lowerName.contains("seismic slam") ||
                    lowerName.contains("fortress drive") ||
                    lowerName.contains("sandstorm nova") ||
                    lowerName.contains("supersonic arc") ||
                    lowerName.contains("spinout") ||
                    lowerName.contains("galactic arrest") -> HdZordAnimState.SPECIAL_ATTACK
                lowerName.contains("drill") ||
                    lowerName.contains("horn ram") ||
                    lowerName.contains("pincer clamp") ||
                    lowerName.contains("horn crusher") ||
                    lowerName.contains("ram") ||
                    lowerName.contains("crush") ||
                    lowerName.contains("plow") ||
                    lowerName.contains("tackle") ||
                    lowerName.contains("clip") ||
                    lowerName.contains("counter-bash") ||
                    lowerName.contains("shield slam") -> HdZordAnimState.DRILL_ATTACK
                lowerName.contains("tail") ||
                    lowerName.contains("horn lunge") ||
                    lowerName.contains("carapace") -> HdZordAnimState.TAIL_ATTACK
                zordAttackType == ZordAttackType.PHYSICAL_STRIKE -> HdZordAnimState.DRILL_ATTACK
                zordAttackType == ZordAttackType.BEAM_CANNON ||
                    lowerName.contains("missile") ||
                    lowerName.contains("rotary") ||
                    lowerName.contains("barrage") ||
                    lowerName.contains("laser") ||
                    lowerName.contains("headlight") ||
                    lowerName.contains("turret") ||
                    lowerName.contains("rail cannon") ||
                    lowerName.contains("foglight") ||
                    lowerName.contains("pulse volley") ||
                    lowerName.contains("superbeam") ||
                    lowerName.contains("siren barrage") -> HdZordAnimState.BASIC_ATTACK
                else -> HdZordAnimState.TAIL_ATTACK
            }
        }
        if (isBracing || inCombat) return HdZordAnimState.BATTLE_STANCE
        return HdZordAnimState.IDLE_MECHANICAL
    }

    /**
     * Resolves an authored post-attack recovery state (such as Classic MMPR Green's
     * [HdPhase3CIllustratedPocManifest.STATE_KEY_ATTACK_RECOVERY]) during the `0.78f..<1.0f`
     * return-to-stance window of a completed attack VFX. Returns `null` once `vfxProgress >= 1.0f`
     * or when no attack VFX is active so units always return cleanly to Battle Idle.
     */
    fun resolvePostAttackRecoveryStateKey(
        pkg: HdCharacterAnimPackage?,
        completedAttackStateKey: String?,
        isAttacker: Boolean,
        isAttacking: Boolean,
        isHit: Boolean,
        isAlive: Boolean,
        vfxProgress: Float,
    ): String? {
        if (pkg == null || completedAttackStateKey.isNullOrBlank()) return null
        if (!isAttacker || isAttacking || isHit || !isAlive) return null
        if (vfxProgress < 0.78f || vfxProgress >= 1.0f) return null
        val completedSeq = pkg.sequences[completedAttackStateKey] ?: return null
        val nextKey = completedSeq.nextStateKey ?: return null
        if (nextKey == pkg.defaultIdleStateKey || nextKey == pkg.defaultCombatIdleStateKey) return null
        return if (pkg.sequences.containsKey(nextKey)) nextKey else null
    }

    /**
     * Remaps active battle VFX timelines (`0f..0.78f` attack window, `0.78f..1.0f` post-attack
     * recovery window, `0.22f..0.76f` hit window) into full `0f..1f` normalized animation phases
     * so one-shot attack, recovery, and hit sprite sheets play all frames without early truncation,
     * while looping HD idles wrap forward cleanly.
     */
    fun resolveCombatSpritePhase(
        isAttacking: Boolean,
        isHit: Boolean,
        vfxProgress: Float,
        hdLoopPhase: Float,
        proceduralLoopPhase: Float,
        hasHdPackage: Boolean,
        isRecoveringFromAttack: Boolean = false,
    ): Float = when {
        isAttacking -> (vfxProgress / 0.78f).coerceIn(0f, 1f)
        isRecoveringFromAttack -> ((vfxProgress - 0.78f) / 0.22f).coerceIn(0f, 1f)
        isHit -> ((vfxProgress - 0.22f) / 0.54f).coerceIn(0f, 1f)
        hasHdPackage -> ((hdLoopPhase % 1f) + 1f) % 1f
        else -> proceduralLoopPhase
    }

    /**
     * Computes a smooth normalized `0f..1f` loop phase from a monotonic elapsed millisecond clock
     * paced strictly to the sequence's authored [HdAnimSequenceMeta.totalDurationMs], so high-fluidity
     * 16–32 frame animations play at their exact authored FPS rather than a hardcoded global timer.
     */
    fun resolveLoopPhaseForSequence(
        sequence: HdAnimSequenceMeta?,
        elapsedMs: Long,
        staggerFraction: Float = 0f,
        fallbackLoopPhase: Float = 0f,
    ): Float {
        val dur = sequence?.totalDurationMs ?: return ((fallbackLoopPhase % 1f) + 1f) % 1f
        if (dur <= 0) return 0f
        val raw = (elapsedMs.toDouble() / dur.toDouble()) + staggerFraction.toDouble()
        val wrapped = raw - kotlin.math.floor(raw)
        return wrapped.toFloat().coerceIn(0f, 0.9999f)
    }
}
