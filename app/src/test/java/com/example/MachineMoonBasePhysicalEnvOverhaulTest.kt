package com.example

import androidx.compose.ui.geometry.Offset
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.BattlefieldBombState
import com.example.combat.CombatHazardState
import com.example.combat.DungeonBattleEnvObject
import com.example.combat.HazardTransitionMode
import com.example.combat.MachineMoonBaseBossSystem
import com.example.combat.RoomCombatHazardState
import com.example.model.ConduitFlowKind
import com.example.model.DungeonEnvObjectKind
import com.example.model.GridSecretClueCatalog
import com.example.model.MachineMoonBaseEnvironmentEngine
import com.example.model.MachineMoonBaseEnvironmentalCatalog
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.MachineMoonBasePhysicalEnvResolver
import com.example.model.PhysicalMachineryArchetype
import com.example.model.PhysicalObjectAnimState
import com.example.model.PhysicalObjectBindingKind
import com.example.model.PlayerProfile
import com.example.model.ZeoSignatureMechanic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive verification suite for the Machine Moon Base Physical Battlefield
 * Environmental Overhaul:
 * 1. Physical object integration across all 6 floors & 93 rooms (valid positions, hitboxes >= 48px).
 * 2. Exact hitbox hit-testing & depth priority, plus zero combatant overlap in combat/boss arenas.
 * 3. Authentic 5 Zeo mechanic archetypes, conduits, and King Mondo 2/3/4/5 ordered arena stations.
 * 4. Strict visual-state synchronization (no false furnace glow, conduit power, or Gold Zeo monitor).
 * 5. Hidden concealed-panel discovery discipline & weekly ISO reset persistence integrity.
 */
class MachineMoonBasePhysicalEnvOverhaulTest {

    private val weekA = "2026-W20"
    private val weekB = "2026-W21"

    @Test
    fun all93RoomsAcross6FloorsResolveValidPhysicalObjectsAndHitboxes() {
        val profile = PlayerProfile()
        val floors = MachineMoonBaseFloorCatalog.floors
        assertEquals("Machine Moon Base must preserve all 6 floors", 6, floors.size)

        var totalRooms = 0
        floors.forEach { floor ->
            floor.rooms.values.forEach { room ->
                totalRooms++
                val layout = MachineMoonBasePhysicalEnvResolver.resolveExplorationRoomLayout(
                    roomId = room.id,
                    floorIndex = floor.floorIndex,
                    profile = profile,
                    weekKey = weekA,
                    room = room,
                )
                assertTrue("Room ${room.id} must resolve physical architecture", layout.objects.isNotEmpty())
                layout.objects.forEach { obj ->
                    assertTrue("stageX in bounds for ${obj.id}", obj.stageX in 0f..1f)
                    assertTrue("stageY in bounds for ${obj.id}", obj.stageY in 0f..1f)
                    val hit = obj.resolveHitboxPx(stageWidthPx = 420f, stageHeightPx = 340f, minTouchPx = 48f)
                    assertTrue("Hitbox width >= 48px for ${obj.id}", hit.width >= 48f)
                    assertTrue("Hitbox height >= 48px for ${obj.id}", hit.height >= 48f)
                    assertTrue("Hitbox inside stage X for ${obj.id}", hit.left >= 0f && hit.right <= 420f)
                    assertTrue("Hitbox inside stage Y for ${obj.id}", hit.top >= 0f && hit.bottom <= 340f)
                }
            }
        }
        assertEquals("All 93 rooms must be preserved intact", 93, totalRooms)
    }

    @Test
    fun allCatalogObjectsPedestalsConsolesPuzzlesAndSanctumResolveSpecializedPhysicalMachinery() {
        val profile = PlayerProfile()

        // All 27 interactive objects (15 machinery objects + 6 optional puzzle clues + 6 Zeo cipher clues)
        assertEquals(27, MachineMoonBaseEnvironmentalCatalog.interactiveObjects.size)
        MachineMoonBaseEnvironmentalCatalog.interactiveObjects.forEach { def ->
            val layout = MachineMoonBasePhysicalEnvResolver.resolveExplorationRoomLayout(
                roomId = def.roomId,
                floorIndex = def.floorIndex,
                profile = profile,
                weekKey = weekA,
            )
            val matched = layout.objects.firstOrNull { it.testTag == "env_obj_${def.id}" }
            assertNotNull("Interactive object ${def.id} must exist as physical stage object", matched)
            assertTrue("Interactive object ${def.id} must be interactive", matched!!.isInteractive)
            assertTrue(
                "Interactive object ${def.id} must link to physical conduit/pipe",
                layout.conduits.any { it.id == "link_${def.id}" },
            )
        }

        // All 6 weapon pedestals
        assertEquals(6, MachineMoonBaseEnvironmentalCatalog.weaponPedestals.size)
        MachineMoonBaseEnvironmentalCatalog.weaponPedestals.forEach { ped ->
            val layout = MachineMoonBasePhysicalEnvResolver.resolveExplorationRoomLayout(
                roomId = ped.roomId,
                floorIndex = ped.floorIndex,
                profile = profile,
                weekKey = weekA,
            )
            val matched = layout.objects.firstOrNull { it.testTag == "env_pedestal_${ped.id}" }
            assertNotNull("Weapon pedestal ${ped.id} must exist on stage", matched)
            assertEquals(PhysicalMachineryArchetype.WEAPON_PEDESTAL, matched!!.archetype)
        }

        // All 6 retro CRT cipher consoles
        assertEquals(6, MachineMoonBaseEnvironmentalCatalog.cipherConsoles.size)
        MachineMoonBaseEnvironmentalCatalog.cipherConsoles.forEach { console ->
            val layout = MachineMoonBasePhysicalEnvResolver.resolveExplorationRoomLayout(
                roomId = console.roomId,
                floorIndex = console.floorIndex,
                profile = profile,
                weekKey = weekA,
            )
            val matched = layout.objects.firstOrNull { it.testTag == "env_console_${console.id}" }
            assertNotNull("Cipher console ${console.id} must exist on stage", matched)
            assertEquals(PhysicalMachineryArchetype.RETRO_CRT_CONSOLE, matched!!.archetype)
        }

        // All 6 optional side puzzle arrays
        assertEquals(6, MachineMoonBaseEnvironmentalCatalog.optionalSidePuzzles.size)
        MachineMoonBaseEnvironmentalCatalog.optionalSidePuzzles.forEach { puz ->
            val layout = MachineMoonBasePhysicalEnvResolver.resolveExplorationRoomLayout(
                roomId = puz.roomId,
                floorIndex = puz.floorIndex,
                profile = profile,
                weekKey = weekA,
            )
            val matched = layout.objects.firstOrNull { it.testTag == "env_opt_puz_${puz.id}" }
            assertNotNull("Optional puzzle ${puz.id} must exist as physical array on stage", matched)
            assertEquals(PhysicalMachineryArchetype.OPTIONAL_PUZZLE_ARRAY, matched!!.archetype)
            assertTrue("Optional puzzle array must expose >= 2 physical nodes", matched.subNodeCount >= 2)
        }

        // Floor 6 Zeo Crystal Sanctum altar
        val sanctumLayout = MachineMoonBasePhysicalEnvResolver.resolveExplorationRoomLayout(
            roomId = MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_SANCTUM_ROOM_ID,
            floorIndex = 6,
            profile = profile,
            weekKey = weekA,
        )
        val altar = sanctumLayout.objects.firstOrNull { it.testTag == "env_zeo_sanctum_pedestal" }
        assertNotNull("Zeo Crystal Sanctum Altar must exist in M6_D3", altar)
        assertEquals(PhysicalMachineryArchetype.ZEO_CRYSTAL_ALTAR, altar!!.archetype)
    }

    @Test
    fun fiveZeoMechanicsMapToAuthenticMachineryArchetypesAndConduits() {
        assertEquals(
            ConduitFlowKind.STEAM_PIPE,
            MachineMoonBasePhysicalEnvResolver.flowKindForMechanic(ZeoSignatureMechanic.PINK_STEAM_VALVES, 1),
        )
        assertEquals(
            ConduitFlowKind.POWER_CONDUIT,
            MachineMoonBasePhysicalEnvResolver.flowKindForMechanic(ZeoSignatureMechanic.YELLOW_POWER_ROUTING, 2),
        )
        assertEquals(
            ConduitFlowKind.TARGETING_LINK,
            MachineMoonBasePhysicalEnvResolver.flowKindForMechanic(ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS, 3),
        )
        assertEquals(
            ConduitFlowKind.VOLTAGE_CABLE,
            MachineMoonBasePhysicalEnvResolver.flowKindForMechanic(ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD, 4),
        )
        assertEquals(
            ConduitFlowKind.OPTICAL_BEAM,
            MachineMoonBasePhysicalEnvResolver.flowKindForMechanic(ZeoSignatureMechanic.RED_OPTICAL_SYNC, 5),
        )
    }

    @Test
    fun visualStateNeverLies_FurnaceConduitsAndGoldZeoMonitorRequireAuthoritativeActivation() {
        val f1Pedestal = MachineMoonBaseEnvironmentalCatalog.weaponPedestals.first { it.floorIndex == 1 }
        val baseProfile = PlayerProfile()

        // 1. Before activation: furnace is cold/powered off, conduits unlit, Gold Zeo monitor OFF
        val dormantLayout = MachineMoonBasePhysicalEnvResolver.resolveExplorationRoomLayout(
            roomId = f1Pedestal.roomId,
            floorIndex = 1,
            profile = baseProfile,
            weekKey = weekA,
        )
        assertFalse("Pedestal must not be lit before placement", dormantLayout.pedestalLit)
        val dormantFurnace = dormantLayout.objects.first { it.archetype == PhysicalMachineryArchetype.INDUSTRIAL_FURNACE }
        assertEquals("Unpowered furnace must remain POWERED_OFF", PhysicalObjectAnimState.POWERED_OFF, dormantFurnace.animState)
        val dormantMonitor = dormantLayout.objects.first { it.archetype == PhysicalMachineryArchetype.WALL_MONITOR }
        assertFalse("Wall monitor must NOT display Gold Zeo crest before pedestal placement", dormantMonitor.showsGoldZeoCrest)
        assertTrue(
            "Pedestal conduit must remain un-energized before activation",
            dormantLayout.conduits.first { it.id == "link_pedestal_${f1Pedestal.id}" }.isEnergized.not(),
        )

        // 2. After authoritative pedestal activation: golden lighting, Gold Zeo monitor ON, furnace ignited, conduit lit
        val placedKey = "${MachineMoonBaseEnvironmentEngine.KEY_PREFIX_PEDESTAL_PLACED}${f1Pedestal.id}"
        val activatedProfile = baseProfile.copy(
            gridDungeonWeeklyClearedRooms = baseProfile.gridDungeonWeeklyClearedRooms + (placedKey to weekA),
        )
        val activeLayout = MachineMoonBasePhysicalEnvResolver.resolveExplorationRoomLayout(
            roomId = f1Pedestal.roomId,
            floorIndex = 1,
            profile = activatedProfile,
            weekKey = weekA,
        )
        assertTrue("Pedestal must be lit after authoritative activation", activeLayout.pedestalLit)
        val litMonitor = activeLayout.objects.first { it.archetype == PhysicalMachineryArchetype.WALL_MONITOR }
        assertTrue("Wall monitor must display Gold Zeo crest after pedestal placement", litMonitor.showsGoldZeoCrest)
        val litFurnace = activeLayout.objects.first { it.archetype == PhysicalMachineryArchetype.INDUSTRIAL_FURNACE }
        assertEquals("Powered room furnace ignites accurately", PhysicalObjectAnimState.FURNACE_IGNITED, litFurnace.animState)
        assertTrue(
            "Pedestal conduit energizes once activated",
            activeLayout.conduits.first { it.id == "link_pedestal_${f1Pedestal.id}" }.isEnergized,
        )

        // 3. Weekly ISO reset: next week reverts visual state cleanly back to dormant
        val nextWeekLayout = MachineMoonBasePhysicalEnvResolver.resolveExplorationRoomLayout(
            roomId = f1Pedestal.roomId,
            floorIndex = 1,
            profile = activatedProfile,
            weekKey = weekB,
        )
        assertFalse("Weekly ISO reset must turn pedestal lighting back off", nextWeekLayout.pedestalLit)
        val resetMonitor = nextWeekLayout.objects.first { it.archetype == PhysicalMachineryArchetype.WALL_MONITOR }
        assertFalse("Weekly ISO reset must clear Gold Zeo wall monitor", resetMonitor.showsGoldZeoCrest)
    }

    @Test
    fun concealedSecretPanelsRemainHiddenUntilDiscoveredAndTransitionCleanly() {
        val sampleClue = GridSecretClueCatalog.allClues.first()
        val profile = PlayerProfile()

        val undiscoveredLayout = MachineMoonBasePhysicalEnvResolver.resolveExplorationRoomLayout(
            roomId = sampleClue.sourceRoomId,
            floorIndex = sampleClue.floorIndex,
            profile = profile,
            weekKey = weekA,
            discoveredSecretIds = emptySet(),
        )
        val hiddenPanel = undiscoveredLayout.objects.firstOrNull {
            it.bindingKind == PhysicalObjectBindingKind.CONCEALED_SECRET_PANEL &&
                it.refSecretRoomId == sampleClue.secretRoomId
        }
        assertNotNull("Concealed secret panel must exist physically in source room", hiddenPanel)
        assertTrue("Concealed panel must be flagged hidden until discovered", hiddenPanel!!.isHiddenUntilDiscovered)
        assertFalse("Concealed panel must NOT be discovered beforehand", hiddenPanel.isDiscovered)
        assertEquals("Undiscovered panel stays flush/idle", PhysicalObjectAnimState.IDLE, hiddenPanel.animState)

        val discoveredLayout = MachineMoonBasePhysicalEnvResolver.resolveExplorationRoomLayout(
            roomId = sampleClue.sourceRoomId,
            floorIndex = sampleClue.floorIndex,
            profile = profile,
            weekKey = weekA,
            discoveredSecretIds = setOf(sampleClue.secretRoomId),
        )
        val openPanel = discoveredLayout.objects.first {
            it.bindingKind == PhysicalObjectBindingKind.CONCEALED_SECRET_PANEL &&
                it.refSecretRoomId == sampleClue.secretRoomId
        }
        assertTrue("Discovered panel reflects discovered state", openPanel.isDiscovered)
        assertEquals("Discovered panel slides open", PhysicalObjectAnimState.PANEL_OPENING, openPanel.animState)
    }

    @Test
    fun combatBossArenaMechanismsAndToyBombsRenderWithoutOverlappingCombatants() {
        // Test King Mondo's ordered Zeo sequence phase + Sprocket Toy Bomb + Combat Env Objects
        val mondoState = MachineMoonBaseBossSystem.initializeBossState(
            bossId = "king_mondo",
            roomId = "M6_B2",
            floorNumber = 6,
            allies = emptyList(),
        )!!
        val combatState = BattleState(
            mode = BattleMode.GRID_DUNGEON,
            title = "King Mondo — Throne Citadel",
            inZordPhase = false,
            allies = emptyList(),
            enemies = emptyList(),
            activeCombo = com.example.model.GameCatalog.comboAttacks.first(),
            dungeonFloorNumber = 6,
            dungeonRoomId = "M6_B2",
            machineBossState = mondoState,
            activeBombs = listOf(
                BattlefieldBombState(
                    id = "toy_bomb_1",
                    ownerEnemyId = "boss_sprocket",
                    name = "Clockwork Toy Bomb",
                    fuseTurnsRemaining = 2,
                    supportsRedirect = true,
                ),
            ),
            dungeonEnvObjects = listOf(
                DungeonBattleEnvObject(
                    id = "env_sw_1",
                    name = "Auxiliary Override Lever",
                    kind = DungeonEnvObjectKind.ENV_SWITCH,
                    description = "Wall-mounted auxiliary override lever.",
                    hp = 100,
                    maxHp = 100,
                    slotPosition = "REAR_WALL_LEFT",
                    isUnlocked = true,
                ),
            ),
            roomCombatHazard = RoomCombatHazardState(
                id = "haz_f6",
                roomId = "M6_B2",
                floorNumber = 6,
                name = "Imperial Conduit Surge",
                description = "Royal conduit discharge.",
                linkedZeoMechanic = ZeoSignatureMechanic.RED_OPTICAL_SYNC,
                linkedPrompt2FlagKey = null,
                transitionMode = HazardTransitionMode.AUTOMATIC,
                state = CombatHazardState.ACTIVE,
            ),
        )

        val layout = MachineMoonBasePhysicalEnvResolver.resolveCombatStageLayout(combatState)
        assertNotNull("Combat layout must resolve for Machine Moon Base combat", layout)

        val bossStations = layout!!.objects.filter { it.bindingKind == PhysicalObjectBindingKind.BOSS_MECHANIC_STATION }
        assertEquals(
            "Every required boss phase condition must have a physical station on stage",
            mondoState.activePhase.requiredConditions.size,
            bossStations.size,
        )
        bossStations.forEach { station ->
            assertTrue(
                "Boss mechanism ${station.id} must sit in upper architectural wall band (y <= 0.38) clear of combatant sprites",
                station.stageY <= 0.38f,
            )
            assertTrue("Boss station hitbox must be interactive while boss invulnerable", station.isInteractive)
        }

        val bombObj = layout.objects.firstOrNull { it.bindingKind == PhysicalObjectBindingKind.CLOCKWORK_BATTLE_BOMB }
        assertNotNull("Active Clockwork Toy Bomb must exist physically on battlefield", bombObj)
        assertTrue(
            "Clockwork Toy Bomb must sit in center tactical lane clear of Ranger/Enemy formations",
            bombObj!!.stageX in 0.40f..0.58f,
        )

        // Verify deterministic hit-testing hits exact physical boss station center and misses background decor
        val firstStation = bossStations.first()
        val rect = firstStation.resolveHitboxPx(420f, 340f, 48f)
        val hit = layout.hitTest(Offset(rect.center.x, rect.center.y), 420f, 340f, 48f)
        assertEquals("Hit-testing center of physical boss station must return that station", firstStation.id, hit?.id)

        // Empty upper-right background corner (non-interactive monitor) must not falsely return decor
        val decorMiss = layout.hitTest(Offset(415f, 5f), 420f, 340f, 48f)
        assertNull("Non-interactive wall decor must not be returned by interactive hitTest", decorMiss)
    }
}
