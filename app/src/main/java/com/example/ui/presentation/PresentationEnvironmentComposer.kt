package com.example.ui.presentation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.R
import com.example.combat.battlefield.AtmosphereParticleKind
import com.example.combat.battlefield.BattlefieldCameraState
import com.example.combat.battlefield.BattlefieldEnvironmentRegistry
import com.example.combat.battlefield.BattlefieldEnvironmentSpec
import com.example.combat.battlefield.BattlefieldReworkClassification
import com.example.combat.battlefield.GroundSurfaceMaterial
import com.example.combat.battlefield.MidgroundLandmarkKind
import com.example.combat.battlefield.living.LivingEnvironmentController
import com.example.combat.battlefield.living.LivingEnvironmentProfileRegistry
import com.example.combat.battlefield.living.LivingEnvironmentRenderer.drawLivingMidgroundLayer
import com.example.model.ConduitFlowKind
import com.example.model.ConduitLinkDef
import com.example.model.EnvObjectVisualCondition
import com.example.model.PhysicalBattlefieldObject
import com.example.model.PhysicalEnvDepthLayer
import com.example.model.PhysicalEnvMounting
import com.example.model.PhysicalMachineryArchetype
import com.example.model.PhysicalObjectAnimState
import com.example.model.PhysicalObjectBindingKind
import com.example.model.PhysicalRoomStageLayout
import com.example.model.ZeoSignatureMechanic
import com.example.ui.components.MachineMoonBasePhysicalEnvRenderer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Resolved presentation-only environment scene binding the Living Graphic Novel stage to the
 * exact same physical environmental language used in Ranger Saga gameplay.
 *
 * CRITICAL GUARANTEE:
 * - Machine Moon Base scenes build a presentation-only [PhysicalRoomStageLayout] rendered by
 *   [MachineMoonBasePhysicalEnvRenderer] so monitors, conduits, pipes, vents, furnaces, reactors,
 *   capacitors, optical relays, and Zeo pedestals visibly belong to the same facility as gameplay.
 * - Presentation-only animations (monitors powering on, conduits lighting up, vents releasing steam,
 *   sparks arcing) NEVER invoke `MachineMoonBaseEnvironmentEngine`, gameplay interaction handlers,
 *   puzzle solvers, or boss vulnerability state.
 * - Non-Machine Moon Base locations use their own authentic [BattlefieldEnvironmentSpec] +
 *   [LivingEnvironmentProfileRegistry] identity and NEVER inject Machine Moon Base machinery.
 */
data class ResolvedPresentationEnvironment(
    val spec: BattlefieldEnvironmentSpec,
    val isMachineMoonBase: Boolean,
    val machineMoonBaseFloor: Int?,
    val presentationOnlyPhysicalLayout: PhysicalRoomStageLayout?,
)

object PresentationEnvironmentComposer {

    /**
     * Dedicated cutscene-only stage environments extending Ranger Saga's story venues without
     * altering the 22 combat battlefield environments inventoried in [BattlefieldEnvironmentRegistry].
     */
    val CUTSCENE_EARTH_PRIME_RUINS = BattlefieldEnvironmentSpec(
        id = "env_cutscene_earth_prime_ruins",
        displayName = "Earth Prime Devastated Avenue",
        backdropResId = R.drawable.img_bg_cutscene_earth_prime_ruins,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Twilight ruined Earth Prime city avenue with smoking rubble, glowing embers, and cyan-violet Morphin Grid rift energy overhead.",
        horizonFractionStandard = 0.56f,
        horizonFractionColossal = 0.49f,
        skyZenithColor = Color(0xFF0A0821),
        horizonGlowColor = Color(0xFFF59E0B),
        ambientFogColor = Color(0xFF1F1638),
        rimLightColor = Color(0xFF38BDF8),
        groundNearColor = Color(0xFF14121E),
        groundFarColor = Color(0xFF231C30),
        groundGridAccent = Color(0xFF38BDF8),
        lightShaftColor = Color(0xFF818CF8),
        lightShaftAlpha = 0.16f,
        surfaceMaterial = GroundSurfaceMaterial.ASPHALT_GRID,
        landmarkKind = MidgroundLandmarkKind.CITY_SKYLINE_BEACONS,
        atmosphereKind = AtmosphereParticleKind.SPARK_EMBER,
        parallaxIntensity = 0.94f,
    )

    val CUTSCENE_RESISTANCE_WAREHOUSE = BattlefieldEnvironmentSpec(
        id = "env_cutscene_resistance_warehouse",
        displayName = "Earth Prime Resistance Warehouse Refuge",
        backdropResId = R.drawable.img_bg_cutscene_resistance_warehouse,
        classification = BattlefieldReworkClassification.ADAPT,
        classificationSummary = "Fortified Earth Prime resistance warehouse interior with barricaded hangar doors, twilight clerestory shafts, supply crates, and glowing cyan comms consoles.",
        horizonFractionStandard = 0.60f,
        horizonFractionColossal = 0.53f,
        skyZenithColor = Color(0xFF121016),
        horizonGlowColor = Color(0xFFD97706),
        ambientFogColor = Color(0xFF231D18),
        rimLightColor = Color(0xFF22D3EE),
        groundNearColor = Color(0xFF14151A),
        groundFarColor = Color(0xFF242329),
        groundGridAccent = Color(0xFF22D3EE),
        lightShaftColor = Color(0xFFF59E0B),
        lightShaftAlpha = 0.15f,
        surfaceMaterial = GroundSurfaceMaterial.METAL_DECK,
        landmarkKind = MidgroundLandmarkKind.TOWER_PYLONS,
        atmosphereKind = AtmosphereParticleKind.ENERGY_STATIC,
        parallaxIntensity = 0.84f,
    )

    private val cutsceneEnvironmentById: Map<String, BattlefieldEnvironmentSpec> = mapOf(
        CUTSCENE_EARTH_PRIME_RUINS.id to CUTSCENE_EARTH_PRIME_RUINS,
        CUTSCENE_RESISTANCE_WAREHOUSE.id to CUTSCENE_RESISTANCE_WAREHOUSE,
    )

    /**
     * Resolves the authoritative [BattlefieldEnvironmentSpec] and optional presentation-only
     * Machine Moon Base physical machinery layout for a presentation directive.
     */
    fun resolveEnvironment(
        directive: PresentationEnvironmentDirective,
        presentationClockSec: Float = 0f,
    ): ResolvedPresentationEnvironment {
        val mmbFloor = directive.machineMoonBaseFloor ?: inferMmbFloorFromEnvId(directive.environmentId)
        val spec = when {
            mmbFloor != null -> specForMachineMoonBaseFloor(mmbFloor)
            !directive.environmentId.isNullOrBlank() ->
                cutsceneEnvironmentById[directive.environmentId]
                    ?: BattlefieldEnvironmentRegistry.allEnvironments.firstOrNull {
                        it.id == directive.environmentId
                    }
                    ?: BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE
            else -> BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE
        }

        val layout = if (mmbFloor != null) {
            buildPresentationOnlyMmbLayout(
                floorIndex = mmbFloor,
                directive = directive,
                clockSec = presentationClockSec,
            )
        } else {
            null
        }

        return ResolvedPresentationEnvironment(
            spec = spec,
            isMachineMoonBase = mmbFloor != null,
            machineMoonBaseFloor = mmbFloor,
            presentationOnlyPhysicalLayout = layout,
        )
    }

    /**
     * Maps a campaign mission or scene location label to its authentic gameplay or cutscene environment ID.
     */
    fun environmentIdForCampaignContext(
        missionId: String? = null,
        locationLabel: String = "",
    ): String {
        val missionLower = missionId.orEmpty().lowercase()
        val labelLower = locationLabel.lowercase()
        val combined = "$missionLower $labelLower"
        return when {
            // Explicit interior scenes take top priority
            "shuttle" in labelLower && ("interior" in labelLower || "aboard" in labelLower || "cabin" in labelLower || "viewport" in labelLower) ->
                BattlefieldEnvironmentRegistry.ACT3_CIVILIAN_SHUTTLE_INTERIOR.id
            "megaship" in labelLower && ("bridge" in labelLower || "interior" in labelLower || "deck" in labelLower) ->
                BattlefieldEnvironmentRegistry.ACT3_ASTRO_MEGASHIP_INTERIOR.id
            "megaship" in combined ->
                BattlefieldEnvironmentRegistry.ACT3_ASTRO_MEGASHIP_INTERIOR.id

            // Act III open-space & upper-atmosphere progression
            "deep space" in labelLower || "nebula" in combined || "dreadnought" in combined ||
                "act3_m3" in missionLower || "act3_m4" in missionLower || "act3_m5" in missionLower ||
                "act3_m7" in missionLower || "act3_m8" in missionLower || "act3_m9" in missionLower ->
                BattlefieldEnvironmentRegistry.ACT3_DEEP_SPACE_TRANSIT.id
            "act3_m6" in missionLower ->
                BattlefieldEnvironmentRegistry.ACT3_ASTRO_MEGASHIP_INTERIOR.id
            "upper atmosphere" in labelLower || "stratosphere" in labelLower || "cloud canopy" in labelLower ||
                "act3_m1" in missionLower || "act3_m2" in missionLower ->
                BattlefieldEnvironmentRegistry.ACT3_UPPER_ATMOSPHERE.id

            // Act II Resistance Warehouse Refuge & Evacuation venues
            "warehouse" in labelLower || "refuge" in labelLower ||
                "act2_m1" in missionLower || "act2_m2" in missionLower ||
                "act2_m4" in missionLower || "act2_m5" in missionLower ||
                "act2_m6" in missionLower || "act2_m7" in missionLower ||
                "act2_m8" in missionLower ->
                CUTSCENE_RESISTANCE_WAREHOUSE.id

            // Act I & II Dropship / Shuttle tarmac & burning runway venues
            "burning runway" in labelLower || "act1_m4" in missionLower ->
                BattlefieldEnvironmentRegistry.DESERT_FOUNDRY.id
            "landing plaza" in labelLower || "landing zone" in labelLower ||
                "landing pad" in labelLower || "launch apron" in labelLower ||
                "act1_m3" in missionLower || "act2_m11" in missionLower ->
                BattlefieldEnvironmentRegistry.ANGEL_GROVE_HIGHWAY.id

            // Act I & II Devastated Earth Prime city avenues, ruins, squares, and skyline
            "earth prime" in labelLower || "act1_" in missionLower ||
                "act2_m3" in missionLower || "act2_m9" in missionLower || "act2_m10" in missionLower ->
                CUTSCENE_EARTH_PRIME_RUINS.id

            // Other campaign / dungeon / tower contexts
            "zedd" in combined || "citadel" in combined ->
                BattlefieldEnvironmentRegistry.TOWER_EXPERT_ZEDD_CITADEL.id
            "foundry" in combined ->
                BattlefieldEnvironmentRegistry.MOON_FOUNDRY_DECK.id
            "throne" in combined || "mondo" in combined ->
                BattlefieldEnvironmentRegistry.MOON_THRONE_SANCTUM.id
            else -> BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE.id
        }
    }

    /**
     * Maps a Ranger/Zord unlock category to an authentic non-MMB gameplay environment matching
     * that team/hero identity without forcing Machine Moon Base machinery into unrelated locations.
     */
    fun environmentIdForSubject(subject: PresentationSubjectRef): String {
        val id = subject.entityId.lowercase()
        return when {
            "mondo" in id || "machina" in id || "gasket" in id || "archerina" in id || "sprocket" in id || "klank" in id || "orbus" in id || "cog" in id ->
                BattlefieldEnvironmentRegistry.MOON_THRONE_SANCTUM.id
            "in_space" in id || "lost_galaxy" in id || "astro" in id || "mega_winger" in id || "stratoforce" in id || "condor" in id ->
                BattlefieldEnvironmentRegistry.ACT3_DEEP_SPACE_TRANSIT.id
            "mystic" in id || "solar_streak" in id || "solaris" in id ->
                BattlefieldEnvironmentRegistry.TOWER_ADVANCED_ABYSS.id
            "turbo" in id || "robo_racer" in id || "artillatron" in id ->
                BattlefieldEnvironmentRegistry.TURBO_SPEEDWAY.id
            "ninja" in id || "samurai" in id || "crimson_beetle" in id || "navy_beetle" in id ->
                BattlefieldEnvironmentRegistry.COASTAL_WIND_CLIFFS.id
            "alien" in id || "aquitar" in id ->
                BattlefieldEnvironmentRegistry.TOWER_STANDARD_SPIRE.id
            "dino" in id ->
                BattlefieldEnvironmentRegistry.MOUNTAIN_CANYON.id
            else -> BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE.id
        }
    }

    fun specForMachineMoonBaseFloor(floorIndex: Int): BattlefieldEnvironmentSpec = when (floorIndex.coerceIn(1, 6)) {
        1 -> BattlefieldEnvironmentRegistry.MOON_FOUNDRY_DECK
        2 -> BattlefieldEnvironmentRegistry.MOON_F2_POWER_WORKSHOP
        3 -> BattlefieldEnvironmentRegistry.MOON_F3_TARGETING_GALLERY
        4 -> BattlefieldEnvironmentRegistry.MOON_F4_VOLTAGE_ARENA
        5 -> BattlefieldEnvironmentRegistry.MOON_F5_OPTICAL_SPIRE
        else -> BattlefieldEnvironmentRegistry.MOON_THRONE_SANCTUM
    }

    private fun inferMmbFloorFromEnvId(envId: String?): Int? = when (envId) {
        BattlefieldEnvironmentRegistry.MOON_FOUNDRY_DECK.id -> 1
        BattlefieldEnvironmentRegistry.MOON_F2_POWER_WORKSHOP.id -> 2
        BattlefieldEnvironmentRegistry.MOON_F3_TARGETING_GALLERY.id -> 3
        BattlefieldEnvironmentRegistry.MOON_F4_VOLTAGE_ARENA.id -> 4
        BattlefieldEnvironmentRegistry.MOON_F5_OPTICAL_SPIRE.id -> 5
        BattlefieldEnvironmentRegistry.MOON_THRONE_SANCTUM.id -> 6
        else -> null
    }

    /**
     * Constructs a read-only, presentation-owned [PhysicalRoomStageLayout] reusing the exact
     * Machine Moon Base physical machinery archetypes, mounting hardware, Zeo mechanics, and
     * conduit networks from gameplay.
     *
     * Every object is marked `isInteractive = false` and `bindingKind = ARCHITECTURE_DECOR` so
     * it can animate visually during cinematics without ever mutating dungeon or combat state.
     */
    fun buildPresentationOnlyMmbLayout(
        floorIndex: Int,
        directive: PresentationEnvironmentDirective,
        clockSec: Float,
    ): PhysicalRoomStageLayout {
        val f = floorIndex.coerceIn(1, 6)
        // Presentation-only power-on choreography: monitors/conduits smoothly energize after 0.35s
        val powerOnPhase = (clockSec > 0.35f)
        val monitorOn = directive.animateMonitors && powerOnPhase
        val conduitOn = directive.animateConduits && (clockSec > 0.55f)
        val steamPulse = directive.animateSteamAndSparks && (sin(clockSec * 2.4f) > -0.25f)
        val reactorOn = directive.animateReactorGlow && (clockSec > 0.20f)

        val (zeoMech, flowKind, readout) = when (f) {
            1 -> Triple(ZeoSignatureMechanic.PINK_STEAM_VALVES, ConduitFlowKind.STEAM_PIPE, if (monitorOn) "F1 PRESSURE" else "")
            2 -> Triple(ZeoSignatureMechanic.YELLOW_POWER_ROUTING, ConduitFlowKind.POWER_CONDUIT, if (monitorOn) "F2 DYNAMO" else "")
            3 -> Triple(ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS, ConduitFlowKind.TARGETING_LINK, if (monitorOn) "F3 OPTICS" else "")
            4 -> Triple(ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD, ConduitFlowKind.VOLTAGE_CABLE, if (monitorOn) "F4 VOLTAGE" else "")
            5 -> Triple(ZeoSignatureMechanic.RED_OPTICAL_SYNC, ConduitFlowKind.OPTICAL_BEAM, if (monitorOn) "F5 PRISM" else "")
            else -> Triple(ZeoSignatureMechanic.RED_OPTICAL_SYNC, ConduitFlowKind.ROYAL_CONDUIT, if (monitorOn) "THRONE CORE" else "")
        }

        val leftFixtureArchetype = when (f) {
            1 -> PhysicalMachineryArchetype.INDUSTRIAL_FURNACE
            2 -> PhysicalMachineryArchetype.POWER_BUS_PANEL
            3 -> PhysicalMachineryArchetype.TARGETING_ASSEMBLY
            4 -> PhysicalMachineryArchetype.VOLTAGE_CAPACITOR
            5 -> PhysicalMachineryArchetype.OPTICAL_EMITTER
            else -> PhysicalMachineryArchetype.REACTOR_CORE
        }

        val rightFixtureArchetype = when (f) {
            1 -> PhysicalMachineryArchetype.STEAM_VENT
            2 -> PhysicalMachineryArchetype.CIRCUIT_BREAKER
            3 -> PhysicalMachineryArchetype.PRISM_RELAY
            4 -> PhysicalMachineryArchetype.VOLTAGE_CAPACITOR
            5 -> PhysicalMachineryArchetype.PRISM_RELAY
            else -> PhysicalMachineryArchetype.WEAPON_PEDESTAL
        }

        val objects = listOf(
            // Ceiling-mounted Retro CRT Monitor (left)
            PhysicalBattlefieldObject(
                id = "lgn_mmb_f${f}_crt_left",
                bindingKey = "presentation_only_crt_left",
                bindingKind = PhysicalObjectBindingKind.ARCHITECTURE_DECOR,
                roomId = "lgn_mmb_f$f",
                floorIndex = f,
                displayName = "Sector $f Diagnostic Monitor",
                sceneryLabel = "Wall Monitor",
                archetype = PhysicalMachineryArchetype.WALL_MONITOR,
                mounting = PhysicalEnvMounting.WALL_MOUNTED,
                depthLayer = PhysicalEnvDepthLayer.BACK_WALL,
                stageX = 0.19f,
                stageY = 0.25f,
                widthFraction = 0.18f,
                heightFraction = 0.14f,
                zeoMechanic = zeoMech,
                visualCondition = EnvObjectVisualCondition.INTACT,
                animState = if (monitorOn) PhysicalObjectAnimState.ACTIVE_RUNNING else PhysicalObjectAnimState.POWERED_OFF,
                isInteractive = false,
                monitorReadout = readout,
                showsGoldZeoCrest = directive.showGoldZeoCrestGlow && monitorOn,
                isMonitorPowered = monitorOn,
            ),
            // Ceiling-suspended Telemetry Monitor (right)
            PhysicalBattlefieldObject(
                id = "lgn_mmb_f${f}_crt_right",
                bindingKey = "presentation_only_crt_right",
                bindingKind = PhysicalObjectBindingKind.ARCHITECTURE_DECOR,
                roomId = "lgn_mmb_f$f",
                floorIndex = f,
                displayName = "Imperial Relay Monitor",
                sceneryLabel = "Ceiling Monitor",
                archetype = PhysicalMachineryArchetype.CEILING_MONITOR,
                mounting = PhysicalEnvMounting.CEILING_SUSPENDED,
                depthLayer = PhysicalEnvDepthLayer.CEILING_MOUNT,
                stageX = 0.81f,
                stageY = 0.23f,
                widthFraction = 0.18f,
                heightFraction = 0.14f,
                zeoMechanic = zeoMech,
                visualCondition = EnvObjectVisualCondition.INTACT,
                animState = if (monitorOn) PhysicalObjectAnimState.ACTIVE_RUNNING else PhysicalObjectAnimState.POWERED_OFF,
                isInteractive = false,
                monitorReadout = if (monitorOn) "SECTOR 0$f" else "",
                showsGoldZeoCrest = directive.showGoldZeoCrestGlow && monitorOn,
                isMonitorPowered = monitorOn,
            ),
            // Left floor/wall floor-specific signature machinery
            PhysicalBattlefieldObject(
                id = "lgn_mmb_f${f}_left_machine",
                bindingKey = "presentation_only_left_machine",
                bindingKind = PhysicalObjectBindingKind.ARCHITECTURE_DECOR,
                roomId = "lgn_mmb_f$f",
                floorIndex = f,
                displayName = "Sector $f Heavy Machinery",
                sceneryLabel = "Machinery",
                archetype = leftFixtureArchetype,
                mounting = PhysicalEnvMounting.FLOOR_ANCHORED,
                depthLayer = PhysicalEnvDepthLayer.MID_MACHINERY,
                stageX = 0.13f,
                stageY = 0.67f,
                widthFraction = 0.16f,
                heightFraction = 0.24f,
                zeoMechanic = zeoMech,
                visualCondition = EnvObjectVisualCondition.INTACT,
                animState = when {
                    f == 1 && reactorOn -> PhysicalObjectAnimState.FURNACE_IGNITED
                    f == 4 && reactorOn -> PhysicalObjectAnimState.VOLTAGE_SURGING
                    f == 5 && reactorOn -> PhysicalObjectAnimState.OPTICAL_SYNCING
                    reactorOn -> PhysicalObjectAnimState.ACTIVE_RUNNING
                    else -> PhysicalObjectAnimState.IDLE
                },
                isInteractive = false,
                chargeFraction = if (reactorOn) 0.78f else 0.15f,
            ),
            // Right floor/wall counterpart machinery
            PhysicalBattlefieldObject(
                id = "lgn_mmb_f${f}_right_machine",
                bindingKey = "presentation_only_right_machine",
                bindingKind = PhysicalObjectBindingKind.ARCHITECTURE_DECOR,
                roomId = "lgn_mmb_f$f",
                floorIndex = f,
                displayName = "Sector $f Secondary Station",
                sceneryLabel = "Machinery",
                archetype = rightFixtureArchetype,
                mounting = PhysicalEnvMounting.FLOOR_ANCHORED,
                depthLayer = PhysicalEnvDepthLayer.MID_MACHINERY,
                stageX = 0.87f,
                stageY = 0.67f,
                widthFraction = 0.15f,
                heightFraction = 0.22f,
                zeoMechanic = zeoMech,
                visualCondition = EnvObjectVisualCondition.INTACT,
                animState = when {
                    f == 1 && steamPulse -> PhysicalObjectAnimState.VENTING_STEAM
                    f == 6 && directive.showGoldZeoCrestGlow -> PhysicalObjectAnimState.RESONATING
                    conduitOn -> PhysicalObjectAnimState.ACTIVE_RUNNING
                    else -> PhysicalObjectAnimState.IDLE
                },
                isInteractive = false,
                showsGoldZeoCrest = directive.showGoldZeoCrestGlow,
                chargeFraction = if (conduitOn) 0.85f else 0.20f,
            ),
        )

        val conduits = listOf(
            ConduitLinkDef(
                id = "lgn_mmb_f${f}_pipe_left",
                fromX = 0.13f,
                fromY = 0.56f,
                elbowX = 0.13f,
                elbowY = 0.26f,
                toX = 0.19f,
                toY = 0.26f,
                flowKind = flowKind,
                isEnergized = conduitOn,
            ),
            ConduitLinkDef(
                id = "lgn_mmb_f${f}_pipe_right",
                fromX = 0.87f,
                fromY = 0.56f,
                elbowX = 0.87f,
                elbowY = 0.24f,
                toX = 0.81f,
                toY = 0.24f,
                flowKind = flowKind,
                isEnergized = conduitOn,
            ),
            ConduitLinkDef(
                id = "lgn_mmb_f${f}_overhead_bus",
                fromX = 0.26f,
                fromY = 0.23f,
                toX = 0.74f,
                toY = 0.23f,
                flowKind = flowKind,
                isEnergized = conduitOn,
            ),
        )

        return PhysicalRoomStageLayout(
            roomId = "lgn_mmb_f$f",
            floorIndex = f,
            objects = objects,
            conduits = conduits,
            pedestalLit = directive.showGoldZeoCrestGlow && conduitOn,
            isPoweredRoom = monitorOn || conduitOn,
        )
    }

    /**
     * Draws the shared living environment midground, Machine Moon Base physical machinery (when
     * in MMB), volumetric light shafts, and atmospheric particles onto the Living Graphic Novel canvas.
     */
    fun DrawScope.drawPresentationEnvironmentLayers(
        resolvedEnv: ResolvedPresentationEnvironment,
        clockSec: Float,
        lightingTint: Color,
        lightingIntensity: Float,
        panOffsetPx: Float = 0f,
        cachedLivingController: LivingEnvironmentController? = null,
    ) {
        val spec = resolvedEnv.spec
        val horizonY = size.height * spec.horizonFractionStandard

        // 1. Living Environment real-time ambient midground layer (reusing cached controller when supplied)
        val livingController = cachedLivingController ?: LivingEnvironmentController(spec.id).apply {
            var remaining = (clockSec % 16f).coerceAtLeast(0f)
            while (remaining > 0.001f) {
                val step = remaining.coerceAtMost(0.1f)
                advanceFrame(realDeltaSec = step, combatSpeedMultiplier = 1, isIntenseCombat = false)
                remaining -= step
            }
        }
        val camera = BattlefieldCameraState(
            stageWidthPx = size.width,
            stageHeightPx = size.height,
            horizonYFraction = spec.horizonFractionStandard,
            vanishingPointXFraction = 0.5f,
            groundTopY = horizonY,
            groundBottomY = size.height * 0.96f,
            parallaxOffsetXPx = panOffsetPx,
            parallaxOffsetYPx = 0f,
            cameraZoom = 1f,
            isColossalFraming = false,
        )
        drawLivingMidgroundLayer(controller = livingController, camera = camera)

        // 2. Machine Moon Base physical machinery pass (strictly presentation-only!)
        resolvedEnv.presentationOnlyPhysicalLayout?.let { mmbLayout ->
            with(MachineMoonBasePhysicalEnvRenderer) {
                drawPhysicalStageLayout(
                    layout = mmbLayout,
                    animClockSec = clockSec,
                    renderCombatObjects = false,
                    renderArchitectureOnly = false,
                )
            }
        }

        // 3. Cinematic light shafts & horizon atmospheric glow
        val shaftAlpha = (spec.lightShaftAlpha + lightingIntensity * 0.22f).coerceIn(0.06f, 0.36f)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    spec.skyZenithColor.copy(alpha = 0.28f),
                    Color.Transparent,
                    spec.ambientFogColor.copy(alpha = 0.38f),
                    spec.groundNearColor.copy(alpha = 0.65f),
                ),
            ),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    lightingTint.copy(alpha = shaftAlpha),
                    spec.horizonGlowColor.copy(alpha = shaftAlpha * 0.45f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.5f + panOffsetPx * 0.3f, horizonY),
                radius = size.width * 0.62f,
            ),
            radius = size.width * 0.62f,
            center = Offset(size.width * 0.5f + panOffsetPx * 0.3f, horizonY),
        )

        // 4. Pixel-crisp environmental atmosphere particles matched to the active environment
        drawAtmosphericParticles(
            kind = spec.atmosphereKind,
            accent = spec.rimLightColor,
            clockSec = clockSec,
            horizonY = horizonY,
        )
    }

    private fun DrawScope.drawAtmosphericParticles(
        kind: AtmosphereParticleKind,
        accent: Color,
        clockSec: Float,
        horizonY: Float,
    ) {
        val count = 14
        val px = (size.width / 120f).coerceIn(2f, 5f)
        for (i in 0 until count) {
            val seed = i * 1.6180339f
            val baseX = ((seed * 37.3f) % 1f) * size.width
            val drift = when (kind) {
                AtmosphereParticleKind.SPARK_EMBER, AtmosphereParticleKind.STEAM_PLUME ->
                    -((clockSec * (26f + (i % 4) * 10f) + i * 47f) % (size.height * 0.85f)) + size.height * 0.92f
                AtmosphereParticleKind.STAR_SHIMMER ->
                    ((seed * 53.7f) % 0.65f) * size.height
                else ->
                    horizonY * 0.35f + ((seed * 41.1f + clockSec * 0.04f) % 0.60f) * size.height
            }
            val x = (baseX + sin(clockSec * 1.3f + seed * 4f) * 14f).coerceIn(0f, size.width - px)
            val y = drift.coerceIn(0f, size.height - px)
            val twinkle = 0.35f + 0.55f * (0.5f + 0.5f * cos(clockSec * 3.1f + i * 1.9f))
            val color = when (kind) {
                AtmosphereParticleKind.SPARK_EMBER -> if (i % 2 == 0) Color(0xFFF97316) else Color(0xFFFDE047)
                AtmosphereParticleKind.STEAM_PLUME -> Color(0xFFE2E8F0)
                AtmosphereParticleKind.STAR_SHIMMER -> Color.White
                else -> accent
            }
            drawRect(
                color = color.copy(alpha = twinkle * 0.72f),
                topLeft = Offset(x, y),
                size = Size(px, px),
            )
        }
    }
}
