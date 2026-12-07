package com.example

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.BossDamagePhaseState
import com.example.combat.CogSpecialistRole
import com.example.combat.CombatHazardState
import com.example.combat.CombatUnit
import com.example.combat.DungeonBattleEnvObject
import com.example.combat.HazardTransitionMode
import com.example.combat.MachineBossEncounterId
import com.example.combat.MachineMoonBaseBossSystem
import com.example.combat.MachineMoonBaseEnemyAiEngine
import com.example.combat.MachineMoonBaseEnemyArchetypeId
import com.example.combat.MachineMoonBasePhase5BossEngine
import com.example.combat.MachineMoonBaseSecurityEngine
import com.example.combat.OptionalMiniBossSignatureId
import com.example.combat.Prompt3CombatAnimHook
import com.example.combat.ReinforcementMode
import com.example.combat.RoomCombatHazardState
import com.example.combat.TurretLifecycleState
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.AttackCategory
import com.example.model.DungeonEnvObjectKind
import com.example.model.GameCatalog
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.GridDungeonId
import com.example.model.GridDungeonProgressionEngine
import com.example.model.GridRoomCategory
import com.example.model.MachineMoonBaseEnvironmentEngine
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.OpponentTier
import com.example.model.OwnedRanger
import com.example.model.PlayerProfile
import com.example.model.ZeoSignatureMechanic
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.hd2d.RangerArtworkApprovalStatus
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.screens.ActiveCombatScreen
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Comprehensive verification suite for Machine Moon Base — Implementation Prompt 3 of 4:
 * Enemies, Security Systems, and Boss Encounters.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class MachineMoonBasePrompt3Test {

    @get:Rule
    val composeRule = createComposeRule()

    private fun testAllies(): List<CombatUnit> = listOf(
        CombatUnit(
            id = "ranger_zeo_red",
            name = "Tommy (Zeo Red)",
            isAlly = true,
            isZord = false,
            isGiant = false,
            hp = 1200,
            maxHp = 1200,
            ep = 60,
            maxEp = 100,
            atk = 260,
            def = 110,
            spd = 120,
            primaryColor = Color(0xFFEF4444),
            accentColor = Color(0xFFFCA5A5),
            gridSlot = 0,
        ),
        CombatUnit(
            id = "ranger_zeo_blue",
            name = "Rocky (Zeo Blue)",
            isAlly = true,
            isZord = false,
            isGiant = false,
            hp = 1150,
            maxHp = 1150,
            ep = 60,
            maxEp = 100,
            atk = 220,
            def = 105,
            spd = 114,
            primaryColor = Color(0xFF3B82F6),
            accentColor = Color(0xFF93C5FD),
            gridSlot = 1,
        ),
        CombatUnit(
            id = "ranger_zeo_pink",
            name = "Kat (Zeo Pink)",
            isAlly = true,
            isZord = false,
            isGiant = false,
            hp = 1100,
            maxHp = 1100,
            ep = 60,
            maxEp = 100,
            atk = 210,
            def = 100,
            spd = 118,
            primaryColor = Color(0xFFEC4899),
            accentColor = Color(0xFFF9A8D4),
            gridSlot = 2,
        ),
    )

    private fun testUnit(
        id: String,
        name: String,
        hp: Int = 1000,
        maxHp: Int = 1000,
        atk: Int = 140,
        def: Int = 60,
        role: CogSpecialistRole = CogSpecialistRole.BASIC,
        tier: OpponentTier = OpponentTier.MINOR,
        isBossInvulnerable: Boolean = false,
        isGiant: Boolean = false,
    ): CombatUnit = CombatUnit(
        id = id,
        name = name,
        isAlly = false,
        isZord = false,
        isGiant = isGiant,
        hp = hp,
        maxHp = maxHp,
        ep = 0,
        maxEp = 100,
        atk = atk,
        def = def,
        spd = 100,
        primaryColor = Color(0xFF64748B),
        accentColor = Color(0xFF94A3B8),
        enemyTier = tier,
        cogRole = role,
        isBossInvulnerable = isBossInvulnerable,
    )

    // =========================================================================
    // 1. ENEMY ROSTER & FLOOR DISTRIBUTION ACROSS ALL 6 FLOORS
    // =========================================================================

    @Test
    fun p3_1_enemyRosterAndFloorDistribution_preservesBasicCogsEveryFloorAndF6RoyalGuardExclusivity() {
        for (floor in 1..6) {
            val roster = MachineMoonBaseEnemyAiEngine.availableRosterForFloor(floor)
            assertTrue("Basic Cog must appear on floor $floor", MachineMoonBaseEnemyArchetypeId.BASIC_COG in roster)
        }

        // Floor 1: Basic Cogs + Introductory Technicians
        val f1 = MachineMoonBaseEnemyAiEngine.availableRosterForFloor(1)
        assertTrue(MachineMoonBaseEnemyArchetypeId.FOUNDRY_TECHNICIAN in f1)
        assertFalse(MachineMoonBaseEnemyArchetypeId.POWER_OPERATOR in f1)

        // Floor 2: introduces Power-System Operators while keeping earlier variants
        val f2 = MachineMoonBaseEnemyAiEngine.availableRosterForFloor(2)
        assertTrue(MachineMoonBaseEnemyArchetypeId.FOUNDRY_TECHNICIAN in f2)
        assertTrue(MachineMoonBaseEnemyArchetypeId.POWER_OPERATOR in f2)

        // Floor 3: introduces Targeting Specialists as stronger Basic Cog variants (NOT a new class)
        val f3 = MachineMoonBaseEnemyAiEngine.availableRosterForFloor(3)
        assertTrue(MachineMoonBaseEnemyArchetypeId.TARGETING_SPECIALIST_COG in f3)
        assertTrue(
            "Targeting Specialist must be flagged as a stronger Basic Cog variant",
            MachineMoonBaseEnemyArchetypeId.TARGETING_SPECIALIST_COG.isBasicCogVariant,
        )
        assertTrue(
            "Targeting Specialist must be stronger than Basic Cog",
            MachineMoonBaseEnemyArchetypeId.TARGETING_SPECIALIST_COG.baseHp >
                MachineMoonBaseEnemyArchetypeId.BASIC_COG.baseHp,
        )

        // Floor 4: introduces advanced aggressive/electrical specialists
        val f4 = MachineMoonBaseEnemyAiEngine.availableRosterForFloor(4)
        assertTrue(MachineMoonBaseEnemyArchetypeId.VOLT_STRIKER_COG in f4)
        assertTrue(MachineMoonBaseEnemyArchetypeId.ARC_COMMANDER_COG in f4)

        // Floor 5: introduces advanced Operators/Sensor specialists
        val f5 = MachineMoonBaseEnemyAiEngine.availableRosterForFloor(5)
        assertTrue(MachineMoonBaseEnemyArchetypeId.OPTIC_SENSOR_OPERATOR in f5)
        assertTrue(MachineMoonBaseEnemyArchetypeId.SPIRE_SENSOR_COMMANDER in f5)

        // Floor 6: Royal Machine Guard exclusive to Floor 6; never appears on Floors 1..5
        val f6 = MachineMoonBaseEnemyAiEngine.availableRosterForFloor(6)
        assertTrue(MachineMoonBaseEnemyArchetypeId.ROYAL_MACHINE_GUARD in f6)
        assertTrue(MachineMoonBaseEnemyArchetypeId.ROYAL_MACHINE_GUARD.isFloorExclusive)
        for (lowerFloor in 1..5) {
            assertFalse(
                "Royal Machine Guard must NOT appear on Floor $lowerFloor",
                MachineMoonBaseEnemyArchetypeId.ROYAL_MACHINE_GUARD in MachineMoonBaseEnemyAiEngine.availableRosterForFloor(lowerFloor),
            )
        }

        // Exploration-only rooms still exist and patrols can consist solely of Basic Cogs
        val allRooms = (1..6).flatMap { MachineMoonBaseFloorCatalog.getFloor(it).rooms.values }
        assertTrue("Exploration-only non-combat rooms must remain in the dungeon", allRooms.any { it.mission == null })
        val basicOnlyPatrolF1 = MachineMoonBaseEnemyAiEngine.rosterArchetypesForRoom("M1_A3", 1)
        val basicOnlyPatrolF2 = MachineMoonBaseEnemyAiEngine.rosterArchetypesForRoom("M2_E2", 2)
        assertTrue(basicOnlyPatrolF1.isNotEmpty() && basicOnlyPatrolF1.all { it == MachineMoonBaseEnemyArchetypeId.BASIC_COG })
        assertTrue(basicOnlyPatrolF2.isNotEmpty() && basicOnlyPatrolF2.all { it == MachineMoonBaseEnemyArchetypeId.BASIC_COG })
    }

    // =========================================================================
    // 2. COG SPECIALIST PRIORITY HIERARCHY & ADAPTIVE AI
    // =========================================================================

    @Test
    fun p3_2_cogRoles_priorityHierarchy_immediateDisableOnDestruction_andNoRetreat() {
        assertFalse("Cogs never retreat", MachineMoonBaseEnemyAiEngine.COGS_CAN_RETREAT)
        assertFalse("Cogs never surrender", MachineMoonBaseEnemyAiEngine.COGS_CAN_SURRENDER)

        // Priority hierarchy: Technician > Operator > Commander
        assertTrue(CogSpecialistRole.TECHNICIAN.aiPriorityOrder < CogSpecialistRole.OPERATOR.aiPriorityOrder)
        assertTrue(CogSpecialistRole.OPERATOR.aiPriorityOrder < CogSpecialistRole.COMMANDER.aiPriorityOrder)

        val allies = testAllies()
        val damagedTurret = DungeonBattleEnvObject(
            id = "turret_1",
            name = "Sector Turret",
            kind = DungeonEnvObjectKind.CEILING_TURRET,
            description = "Automated security turret.",
            hp = 200,
            maxHp = 500,
            slotPosition = "CEILING_CENTER",
            isRepairableByTechnician = true,
        )
        val destroyedTurret = damagedTurret.copy(id = "turret_dead", hp = 0)

        val technician = testUnit("tech_1", "Foundry Technician Cog", role = CogSpecialistRole.TECHNICIAN)
        val operator = testUnit("op_1", "Power-System Operator Cog", role = CogSpecialistRole.OPERATOR)
        val commander = testUnit("cmd_1", "Arc Commander Cog", role = CogSpecialistRole.COMMANDER)
        val woundedCog = testUnit("cog_1", "Basic Cog", hp = 300, maxHp = 800, role = CogSpecialistRole.BASIC)
        val deadCog = testUnit("cog_dead", "Fallen Cog", hp = 0, maxHp = 800, role = CogSpecialistRole.BASIC)

        // 1) Technician repairs eligible damaged machinery (turret)
        val techDecision = MachineMoonBaseEnemyAiEngine.executeCogSpecialistTurn(
            actorIndex = 0,
            enemies = listOf(technician, woundedCog, deadCog),
            allies = allies,
            envObjects = listOf(damagedTurret, destroyedTurret),
            hazard = null,
            commanderDirectiveTargetId = null,
            rangerThreatScores = emptyMap(),
            roomId = "M1_C2",
        )
        assertNotNull(techDecision)
        assertEquals(Prompt3CombatAnimHook.COG_TECHNICIAN_REPAIR, techDecision!!.animHook)
        assertTrue("Technician repaired damaged turret HP", techDecision.updatedEnvObjects.first { it.id == "turret_1" }.hp > 200)
        assertEquals("Technician must NOT repair destroyed machinery", 0, techDecision.updatedEnvObjects.first { it.id == "turret_dead" }.hp)

        // 2) Technician never repairs dead allies when no machinery is damaged — repairs living wounded ally instead
        val techAllyRepair = MachineMoonBaseEnemyAiEngine.executeCogSpecialistTurn(
            actorIndex = 0,
            enemies = listOf(technician, woundedCog, deadCog),
            allies = allies,
            envObjects = listOf(destroyedTurret),
            hazard = null,
            commanderDirectiveTargetId = null,
            rangerThreatScores = emptyMap(),
            roomId = "M1_C2",
        )
        assertNotNull(techAllyRepair)
        assertTrue("Living wounded ally repaired", techAllyRepair!!.updatedEnemies[1].hp > 300)
        assertEquals("Dead ally stays at 0 HP (not revived by Technician)", 0, techAllyRepair.updatedEnemies[2].hp)

        // 3) Operator operates active turret / security / hazard when available
        val hazard = RoomCombatHazardState(
            id = "haz_f2",
            roomId = "M2_C2",
            floorNumber = 2,
            name = "Live Power Conduit",
            description = "High-voltage floor rail.",
            linkedZeoMechanic = ZeoSignatureMechanic.YELLOW_POWER_ROUTING,
            linkedPrompt2FlagKey = null,
            transitionMode = HazardTransitionMode.HYBRID,
            state = CombatHazardState.INACTIVE,
        )
        val opDecision = MachineMoonBaseEnemyAiEngine.executeCogSpecialistTurn(
            actorIndex = 0,
            enemies = listOf(operator, commander),
            allies = allies,
            envObjects = listOf(damagedTurret),
            hazard = hazard,
            commanderDirectiveTargetId = null,
            rangerThreatScores = emptyMap(),
            roomId = "M2_C2",
        )
        assertNotNull(opDecision)
        assertEquals(Prompt3CombatAnimHook.COG_OPERATOR_SECURITY_ACTIVATE, opDecision!!.animHook)

        // 4) Commander shields Technician and directs focus fire toward highest-threat Ranger
        val threatScores = MachineMoonBaseEnemyAiEngine.recordRangerThreatAction(
            currentThreatScores = emptyMap(),
            rangerId = "ranger_zeo_pink",
            threatWeight = 35,
        )
        val cmdDecision = MachineMoonBaseEnemyAiEngine.executeCogSpecialistTurn(
            actorIndex = 0,
            enemies = listOf(commander, technician),
            allies = allies,
            envObjects = emptyList(),
            hazard = null,
            commanderDirectiveTargetId = null,
            rangerThreatScores = threatScores,
            roomId = "M4_C2",
        )
        assertNotNull(cmdDecision)
        assertEquals(Prompt3CombatAnimHook.COG_COMMANDER_COORDINATE, cmdDecision!!.animHook)
        assertEquals("ranger_zeo_pink", cmdDecision.updatedDirectiveTargetAllyId)
        assertTrue("Commander shielded Technician", cmdDecision.updatedEnemies[1].barrierShieldHp > 0)

        // 5) Destroying a specialist Cog immediately ends its role contribution
        val deadTech = technician.copy(hp = 0)
        val deadTechDecision = MachineMoonBaseEnemyAiEngine.executeCogSpecialistTurn(
            actorIndex = 0,
            enemies = listOf(deadTech, woundedCog),
            allies = allies,
            envObjects = listOf(damagedTurret),
            hazard = null,
            commanderDirectiveTargetId = null,
            rangerThreatScores = emptyMap(),
            roomId = "M1_C2",
        )
        assertNull("Destroyed Cog must immediately stop acting", deadTechDecision)
    }

    // =========================================================================
    // 3. ENCOUNTER-DEPENDENT REINFORCEMENTS & SYSTEM DISABLE
    // =========================================================================

    @Test
    fun p3_3_reinforcements_encounterDependentModes_andSystemDrivenHaltOnDisable() {
        val week = "2026-W50"
        val roomNone = MachineMoonBaseEnemyAiEngine.resolveReinforcementStateForRoom("M1_B1", 1, null, week)
        assertEquals(ReinforcementMode.NONE, roomNone.mode)
        assertFalse(roomNone.canSpawnMore)

        val spawnerObj = DungeonBattleEnvObject(
            id = "env_m1_b2_wall",
            name = "Foundry Conveyor Drop-Chute",
            kind = DungeonEnvObjectKind.BREAKABLE_PANEL,
            description = "Continuous Cog reinforcement conduit.",
            hp = 400,
            maxHp = 400,
            slotPosition = "MID_WALL_LEFT",
        )
        val sysState = MachineMoonBaseEnemyAiEngine.resolveReinforcementStateForRoom(
            roomId = "M1_B2",
            floorNumber = 1,
            profile = null,
            weekKey = week,
        )
        assertEquals(ReinforcementMode.SYSTEM_DRIVEN, sysState.mode)
        assertTrue(sysState.canSpawnMore)

        // Tick until spawn occurs
        val tick1 = MachineMoonBaseEnemyAiEngine.tickReinforcements(
            state = sysState.copy(turnsUntilNextSpawn = 1),
            currentEnemies = listOf(testUnit("cog_0", "Basic Cog")),
            envObjects = listOf(spawnerObj),
            roomId = "M1_B2",
            floorNumber = 1,
            turnNumber = 2,
        )
        assertNotNull("System-driven reinforcement must spawn a Cog while spawner is active", tick1.spawnedEnemy)

        // Disable/destroy spawner -> reinforcements immediately halt!
        val destroyedSpawner = spawnerObj.copy(hp = 0)
        val tick2 = MachineMoonBaseEnemyAiEngine.tickReinforcements(
            state = tick1.updatedState.copy(turnsUntilNextSpawn = 1),
            currentEnemies = listOf(testUnit("cog_0", "Basic Cog")),
            envObjects = listOf(destroyedSpawner),
            roomId = "M1_B2",
            floorNumber = 1,
            turnNumber = 4,
        )
        assertNull("Disabled/destroyed spawner must stop all future reinforcements", tick2.spawnedEnemy)
        assertTrue(tick2.updatedState.isSystemDisabled)
        assertFalse(tick2.updatedState.canSpawnMore)

        // Weekly persistence keeps spawner disabled when re-entering room this week
        val weeklyKey = tick2.newlyDisabledWeeklyKey
            ?: MachineMoonBaseEnemyAiEngine.spawnerDisabledWeeklyKey("M1_B2", spawnerObj.id)
        val profileWithDisabledSpawner = PlayerProfile(
            gridDungeonWeekKey = week,
            gridDungeonWeeklyClearedRooms = mapOf(weeklyKey to week),
        )
        val restored = MachineMoonBaseEnemyAiEngine.resolveReinforcementStateForRoom(
            roomId = "M1_B2",
            floorNumber = 1,
            profile = profileWithDisabledSpawner,
            weekKey = week,
        )
        assertTrue("Weekly-disabled spawner must stay disabled on re-entry", restored.isSystemDisabled)
    }

    // =========================================================================
    // 4. TURRET THREAT LIFECYCLE, CHALLENGE SCALING, INTERRUPTION & HAZARDS
    // =========================================================================

    @Test
    fun p3_4_turrets_trackingChargingFiringInterruption_andFourStateCombatHazards() {
        val week = "2026-W50"
        val allies = testAllies()
        val t1 = DungeonBattleEnvObject(
            id = "turret_a",
            name = "Ceiling Turret Alpha",
            kind = DungeonEnvObjectKind.CEILING_TURRET,
            description = "Automated security turret.",
            hp = 450,
            maxHp = 450,
            slotPosition = "CEILING_LEFT",
            chargeProgress = 0,
            chargeRequiredTurns = 2,
        )
        val t2 = t1.copy(
            id = "turret_b",
            name = "Ceiling Turret Beta",
            slotPosition = "CEILING_RIGHT",
        )

        // Initialize: multi-turret target spread across Rangers
        val initialized = MachineMoonBaseSecurityEngine.initializeRoomTurrets(
            roomId = "M3_C2",
            floorNumber = 3,
            rawObjects = listOf(t1, t2),
            allies = allies,
            profile = null,
            weekKey = week,
        )
        assertNotNull(initialized[0].targetAllyId)
        assertNotNull(initialized[1].targetAllyId)
        assertTrue(
            "Multiple turrets should spread targets across available Rangers",
            initialized[0].targetAllyId != initialized[1].targetAllyId,
        )

        // Turn 1: Charging only (does NOT fire before charge completes!)
        val step1 = MachineMoonBaseSecurityEngine.resolveTurretsEnemyPhase(
            envObjects = initialized,
            allies = allies,
            floorNumber = 3,
            isChallengeMode = false,
            challengeModifierIds = emptyList(),
            f3MarkedAmbushActive = false,
            f3MarkedAllyId = null,
            m4c2HazardWeakened = false,
            turnNumber = 1,
        )
        assertEquals("Turrets must NOT fire before completing charge", 0, step1.shotsFired.size)
        assertEquals(TurretLifecycleState.CHARGING, step1.updatedEnvObjects[0].turretState)

        // Turn 2: Full charge completes -> fires sequentially and deals real HP loss
        val step2Normal = MachineMoonBaseSecurityEngine.resolveTurretsEnemyPhase(
            envObjects = step1.updatedEnvObjects,
            allies = allies,
            floorNumber = 3,
            isChallengeMode = false,
            challengeModifierIds = emptyList(),
            f3MarkedAmbushActive = false,
            f3MarkedAllyId = null,
            m4c2HazardWeakened = false,
            turnNumber = 2,
        )
        val normalTotalDmg = step2Normal.shotsFired.sumOf { it.damageDealt }
        assertTrue("Turrets must deal real HP damage when charge completes", normalTotalDmg > 0)
        assertTrue(step2Normal.updatedAllies.any { it.hp < it.maxHp })
        assertTrue(step2Normal.animEvents.any { it.hook == Prompt3CombatAnimHook.TURRET_FIRING })

        // Challenge mode scales turret damage cleanly above Normal
        val step2Challenge = MachineMoonBaseSecurityEngine.resolveTurretsEnemyPhase(
            envObjects = step1.updatedEnvObjects,
            allies = allies,
            floorNumber = 3,
            isChallengeMode = true,
            challengeModifierIds = listOf("mod_mmb_orbital_overclock"),
            f3MarkedAmbushActive = false,
            f3MarkedAllyId = null,
            m4c2HazardWeakened = false,
            turnNumber = 2,
        )
        val challengeTotalDmg = step2Challenge.shotsFired.sumOf { it.damageDealt }
        assertTrue(
            "Challenge difficulty must scale turret threat above Normal",
            challengeTotalDmg > normalTotalDmg,
        )

        // Interruption: destroying/disabling charging turret cancels fire immediately
        val interrupted = MachineMoonBaseSecurityEngine.interruptTurret(
            turret = step1.updatedEnvObjects[0],
            destroyed = true,
            reason = "Destroyed by Ranger strike",
        )
        assertEquals(TurretLifecycleState.DESTROYED, interrupted.turretState)
        assertEquals(0, interrupted.chargeProgress)
        assertNull(interrupted.targetAllyId)

        // Prompt 2 remote security control disables floor turrets automatically
        val remoteFlagKey = "${MachineMoonBaseEnvironmentEngine.KEY_PREFIX_REMOTE_SYS}remote_f1_turrets_down"
        val remoteDisabledProfile = PlayerProfile(
            gridDungeonWeekKey = week,
            gridDungeonWeeklyClearedRooms = mapOf(remoteFlagKey to week),
        )
        val remoteChecked = MachineMoonBaseSecurityEngine.initializeRoomTurrets(
            roomId = "M1_C2",
            floorNumber = 1,
            rawObjects = listOf(t1),
            allies = allies,
            profile = remoteDisabledProfile,
            weekKey = week,
        )
        assertTrue("Prompt 2 remote security override must disable turrets", remoteChecked[0].isDisabled)
        assertEquals(TurretLifecycleState.DISABLED, remoteChecked[0].turretState)

        // 4-state Combat Hazard progression (WARNING -> ACTIVE -> OVERLOADED) + Weekly Disable
        val baseHazard = MachineMoonBaseSecurityEngine.resolveRoomCombatHazard(
            roomId = "M1_C2",
            floorNumber = 1,
            profile = null,
            activePuzzleEffects = emptySet(),
            weekKey = week,
        )
        assertNotNull(baseHazard)
        assertEquals(CombatHazardState.WARNING, baseHazard!!.state)
        val hActive = MachineMoonBaseSecurityEngine.tickCombatHazard(baseHazard, allies, 1)
        assertEquals(CombatHazardState.ACTIVE, hActive.updatedHazard.state)
        assertTrue("Active hazard deals real damage", hActive.totalDamageDealt > 0)
        val (hDisabled, disableKey) = MachineMoonBaseSecurityEngine.disableHazardForWeeklyRun(hActive.updatedHazard)
        assertEquals(CombatHazardState.DISABLED_WEEKLY, hDisabled.state)
        assertNotNull(disableKey)
        val hAfterDisable = MachineMoonBaseSecurityEngine.tickCombatHazard(hDisabled, allies, 2)
        assertEquals(0, hAfterDisable.totalDamageDealt)
    }

    // =========================================================================
    // 5. UNIVERSAL BOSS INVULNERABILITY & DAMAGE-PHASE ARCHITECTURE (ALL 6 BOSSES)
    // =========================================================================

    @Test
    fun p3_5_universalBossInvulnerability_allSixBossesStartInvulnerable_andZeroHpLossUntilMechanicsComplete() {
        val allies = testAllies()
        val bossEntries = listOf(
            Triple("boss_klank_orbus", "M1_C3", 1),
            Triple("boss_prince_sprocket", "M2_D2", 2),
            Triple("boss_princess_archerina", "M3_D2", 3),
            Triple("boss_prince_gasket", "M4_D2", 4),
            Triple("boss_queen_machina", "M5_D2", 5),
            Triple("boss_king_mondo", "M6_B2", 6),
        )

        bossEntries.forEach { (bossId, roomId, floor) ->
            val state = MachineMoonBaseBossSystem.initializeBossState(
                bossId = bossId,
                roomId = roomId,
                floorNumber = floor,
                allies = allies,
            )
            assertNotNull("Boss state must initialize for $bossId", state)
            val initState = state!!
            assertTrue("$bossId must start INVULNERABLE", initState.isBossInvulnerable)
            assertEquals(BossDamagePhaseState.INVULNERABLE, initState.damagePhaseState)

            // No attack (basic, special, Grid Power, Ultimate, Combo, or Zord massive strike) may deal HP loss while invulnerable
            val bossUnit = testUnit(
                id = bossId,
                name = initState.encounterId.bossName,
                hp = 5000,
                maxHp = 5000,
                tier = OpponentTier.BOSS,
                isBossInvulnerable = true,
            )
            val blocked = MachineMoonBaseBossSystem.applyBossGuardedDamage(
                bossUnit = bossUnit,
                rawIncomingDamage = 99_999,
                bossState = initState,
                allies = allies,
                turnNumber = 1,
            )
            assertEquals("$bossId must take 0 HP damage while invulnerable", 5000, blocked.updatedBossUnit.hp)
            assertEquals(0, blocked.effectiveDamageApplied)
            assertTrue(blocked.wasBlockedByInvulnerability)

            // Complete all Phase 1 mechanics -> opens Damage Phase!
            var cur = initState
            for (cond in cur.activePhase.requiredConditions) {
                val res = MachineMoonBaseBossSystem.attemptBossCondition(
                    state = cur,
                    conditionId = cond.id,
                    zeoMechanic = cond.zeoMechanic,
                    signatureTag = cond.signatureTag.ifBlank { null },
                    turnNumber = 2,
                )
                assertTrue("Condition ${cond.id} for $bossId must succeed", res.succeeded)
                cur = res.updatedState
            }
            assertFalse("$bossId must become vulnerable after completing phase mechanics", cur.isBossInvulnerable)
            assertEquals(BossDamagePhaseState.VULNERABLE_DAMAGE_PHASE, cur.damagePhaseState)

            // During Damage Phase, damage applies and transitions phase + restores INVULNERABLE!
            val dmgRes = MachineMoonBaseBossSystem.applyBossGuardedDamage(
                bossUnit = bossUnit.copy(isBossInvulnerable = false),
                rawIncomingDamage = 4000,
                bossState = cur,
                allies = allies,
                turnNumber = 3,
            )
            assertTrue("$bossId must take HP damage during Damage Phase", dmgRes.effectiveDamageApplied > 0)
            assertTrue(
                "$bossId must advance phase and return to INVULNERABLE after hitting phase stop threshold",
                dmgRes.triggeredPhaseAdvance && dmgRes.updatedBossState.isBossInvulnerable,
            )
        }
    }

    // =========================================================================
    // 6. INDIVIDUAL BOSS MECHANICS, LOCKED ZEO ALLOCATIONS & KING MONDO SEQUENCES
    // =========================================================================

    @Test
    fun p3_6_allSixBosses_lockedZeoAllocations_signatureMechanics_andKingMondoOrderedSequences() {
        val allies = testAllies()

        // F1 Klank & Orbus: ONLY Pink Steam Valves + mandatory 50% HP Orbus Enlargement
        val f1Phases = MachineMoonBaseBossSystem.buildPhasesForBoss(MachineBossEncounterId.KLANK_ORBUS)
        val f1Zeos = f1Phases.flatMap { it.requiredConditions }.mapNotNull { it.zeoMechanic }.toSet()
        assertEquals(setOf(ZeoSignatureMechanic.PINK_STEAM_VALVES), f1Zeos)
        assertTrue(f1Phases.first().triggersOrbusEnlargement)
        assertEquals(0.50f, f1Phases.first().hpThresholdStopFraction, 0.001f)
        // Verify 50% enlargement cannot be bypassed by huge overkill damage
        var klankSt = MachineMoonBaseBossSystem.initializeBossState("boss_klank_orbus", "M1_C3", 1, allies)!!
        klankSt.activePhase.requiredConditions.forEach {
            klankSt = MachineMoonBaseBossSystem.attemptBossCondition(klankSt, conditionId = it.id).updatedState
        }
        val klankUnit = testUnit("boss_klank_orbus", "Klank & Orbus", hp = 4000, maxHp = 4000, tier = OpponentTier.BOSS)
        val klankHit = MachineMoonBaseBossSystem.applyBossGuardedDamage(klankUnit, 99999, klankSt, allies, 2)
        assertEquals("50% HP enlargement must clamp HP at 50% and cannot be bypassed", 2000, klankHit.updatedBossUnit.hp)
        assertTrue("Orbus enlargement must trigger at 50% HP", klankHit.triggeredOrbusEnlargement)
        assertTrue(klankHit.updatedBossState.isOrbusEnlarged)
        assertTrue("Boss returns to INVULNERABLE after enlargement", klankHit.updatedBossState.isBossInvulnerable)

        // F2 Prince Sprocket: ONLY Yellow Power Routing + Toy Shield + Clockwork Toy Bomb counterplay
        val f2Phases = MachineMoonBaseBossSystem.buildPhasesForBoss(MachineBossEncounterId.SPROCKET)
        assertEquals(
            setOf(ZeoSignatureMechanic.YELLOW_POWER_ROUTING),
            f2Phases.flatMap { it.requiredConditions }.mapNotNull { it.zeoMechanic }.toSet(),
        )
        val sprocketSt = MachineMoonBaseBossSystem.initializeBossState("boss_prince_sprocket", "M2_D2", 2, allies)!!
        assertTrue("Prince Sprocket starts with Toy Shield active", sprocketSt.toyShieldActive)
        assertTrue(f2Phases.any { p -> p.requiredConditions.any { it.signatureTag == "TOY_BOMB" } })

        // F3 Princess Archerina: ONLY Blue Targeting Systems + Prism Veil + Turret Decryption Chip + Prism Refract
        val f3Phases = MachineMoonBaseBossSystem.buildPhasesForBoss(MachineBossEncounterId.ARCHERINA)
        assertEquals(
            setOf(ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS),
            f3Phases.flatMap { it.requiredConditions }.mapNotNull { it.zeoMechanic }.toSet(),
        )
        val archSt = MachineMoonBaseBossSystem.initializeBossState("boss_princess_archerina", "M3_D2", 3, allies)!!
        assertTrue("Princess Archerina starts with Prism Veil active", archSt.prismVeilActive)
        val f3Tags = f3Phases.flatMap { it.requiredConditions }.map { it.signatureTag }.toSet()
        assertTrue("TURRET_DECRYPTION_CHIP" in f3Tags)
        assertTrue("PRISM_REFRACT" in f3Tags)

        // F4 Prince Gasket: ONLY Green Voltage Overload + Yellow Power Routing + Duel Mark + Surge Barrier + Arena Overload Cell
        val f4Phases = MachineMoonBaseBossSystem.buildPhasesForBoss(MachineBossEncounterId.GASKET)
        assertEquals(
            setOf(ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD, ZeoSignatureMechanic.YELLOW_POWER_ROUTING),
            f4Phases.flatMap { it.requiredConditions }.mapNotNull { it.zeoMechanic }.toSet(),
        )
        val gasketSt = MachineMoonBaseBossSystem.initializeBossState("boss_prince_gasket", "M4_D2", 4, allies)!!
        assertTrue(gasketSt.surgeBarrierActive)
        assertNotNull("Prince Gasket must apply Duel Mark", gasketSt.duelMarkAllyId)
        assertTrue(f4Phases.flatMap { it.requiredConditions }.any { it.signatureTag == "ARENA_OVERLOAD_CELL" })

        // F5 Queen Machina: ONLY Red Optical Sync + Blue Targeting Systems + Green Voltage Overload + Frequency Shield + Polarity-Key Sync
        val f5Phases = MachineMoonBaseBossSystem.buildPhasesForBoss(MachineBossEncounterId.MACHINA)
        assertEquals(
            setOf(
                ZeoSignatureMechanic.RED_OPTICAL_SYNC,
                ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS,
                ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD,
            ),
            f5Phases.flatMap { it.requiredConditions }.mapNotNull { it.zeoMechanic }.toSet(),
        )
        val machinaSt = MachineMoonBaseBossSystem.initializeBossState("boss_queen_machina", "M5_D2", 5, allies)!!
        assertTrue(machinaSt.frequencyShieldActive)
        assertTrue(f5Phases.flatMap { it.requiredConditions }.any { it.signatureTag == "POLARITY_KEY_SYNC" })

        // Verify NO non-Mondo boss ever uses an ordered sequence > 2 steps
        listOf(f1Phases, f2Phases, f3Phases, f4Phases, f5Phases).forEach { phases ->
            phases.forEach { bp ->
                assertFalse("Only King Mondo may use ordered sequences > 2 steps", bp.requireStrictOrder && bp.requiredConditions.size > 2)
            }
        }

        // F6 King Mondo: ALL 5 Zeo mechanics, 4 stages (Imperial Combat, Damocles Escalation, Giant Zord Battle, Final Assault),
        // AND 4 ordered Zeo symbol sequences of lengths 2, 3, 4, and 5!
        val f6Phases = MachineMoonBaseBossSystem.buildPhasesForBoss(MachineBossEncounterId.MONDO)
        assertEquals(4, f6Phases.size)
        assertEquals(listOf(2, 3, 4, 5), f6Phases.map { it.requiredConditions.size })
        assertTrue("Every King Mondo phase must enforce strict ordered sequence", f6Phases.all { it.requireStrictOrder })
        assertEquals(
            ZeoSignatureMechanic.entries.toSet(),
            f6Phases.flatMap { it.requiredConditions }.mapNotNull { it.zeoMechanic }.toSet(),
        )
        assertTrue(f6Phases[1].triggersDamoclesEscalation)
        assertTrue(f6Phases[2].isGiantZordStage)
        assertTrue(f6Phases[3].isFinalAssaultStage)

        // Exact Giant King Mondo Normal HP (4,200) & Challenge Base HP preservation (9,500 before Challenge modifiers)
        assertEquals(9_500, MachineMoonBasePhase5BossEngine.GIANT_KING_MONDO_BASE_HP)
        assertEquals(9_500, MachineMoonBaseBossSystem.GIANT_KING_MONDO_CHALLENGE_BASE_HP)
        val mondoRoom = MachineMoonBaseFloorCatalog.getFloor(6).rooms.values.first { it.category == GridRoomCategory.FINAL_BOSS }
        val mondoBossMission = mondoRoom.mission!!
        assertEquals(4_200, mondoBossMission.giantBoss!!.hp)
        val challengeNoMods = GridDungeonChallengeCatalog.buildChallengeMission(
            baseMission = mondoBossMission,
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            floorNumber = 6,
            isBoss = true,
            selectedModifierIds = emptyList(),
        )
        assertTrue("Giant King Mondo Challenge base HP starts from 9,500", challengeNoMods.giantBoss!!.hp >= 9_500)

        // Out-of-order Zeo input on King Mondo MUST fail and reset the sequence!
        var mondoSt = MachineMoonBaseBossSystem.initializeBossState("boss_king_mondo", "M6_B2", 6, allies)!!
        val wrongSecond = mondoSt.activePhase.requiredConditions[1]
        val failRes = MachineMoonBaseBossSystem.attemptBossCondition(
            state = mondoSt,
            conditionId = wrongSecond.id,
            zeoMechanic = wrongSecond.zeoMechanic,
        )
        assertFalse("Out-of-order King Mondo Zeo input must fail", failRes.succeeded)
        assertTrue("Out-of-order input resets sequence progress", failRes.updatedState.completedConditionIds.isEmpty())
        assertTrue(failRes.updatedState.isBossInvulnerable)

        // Exact ordered input succeeds and opens Damage Phase!
        for (cond in mondoSt.activePhase.requiredConditions) {
            val ok = MachineMoonBaseBossSystem.attemptBossCondition(
                state = mondoSt,
                conditionId = cond.id,
                zeoMechanic = cond.zeoMechanic,
            )
            assertTrue(ok.succeeded)
            mondoSt = ok.updatedState
        }
        assertFalse("Completed ordered sequence opens King Mondo Damage Phase", mondoSt.isBossInvulnerable)

        // Continuous multi-room Throne Citadel persistence across rooms (M6_B2 / M6_E2)
        val mondoStage2 = mondoSt.copy(currentPhaseIndex = 1, damagePhaseState = BossDamagePhaseState.INVULNERABLE, completedConditionIds = emptyList())
        val savedProfile = MachineMoonBaseBossSystem.persistMondoMultiRoomStateToProfile(
            profile = PlayerProfile(gridDungeonWeekKey = "2026-W50"),
            bossState = mondoStage2,
            weekKey = "2026-W50",
        )
        val restoredMondo = MachineMoonBaseBossSystem.initializeBossState(
            bossId = "boss_king_mondo",
            roomId = "M6_E2",
            floorNumber = 6,
            allies = allies,
            profile = savedProfile,
        )!!
        assertEquals("King Mondo stage must persist across Throne Citadel rooms", 1, restoredMondo.currentPhaseIndex)
    }

    // =========================================================================
    // 7. OPTIONAL MINI-BOSSES (GIANT COG, SECRET NECROMANCER COG, GOLDEN COG)
    // =========================================================================

    @Test
    fun p3_7_optionalMiniBosses_doNotObstructMainPath_andNecromancerRevivesFallenCogs() {
        val miniBosses = MachineMoonBaseEnemyAiEngine.allFeaturedOptionalMiniBosses()
        assertEquals(3, miniBosses.size)
        assertTrue(OptionalMiniBossSignatureId.GIANT_COG_SOLDIER in miniBosses)
        assertTrue(OptionalMiniBossSignatureId.SECRET_NECROMANCER_COG_SOLDIER in miniBosses)
        assertTrue(OptionalMiniBossSignatureId.GOLDEN_COG_SOLDIER in miniBosses)

        // Secret Necromancer Cog Soldier resides in optional Trash/Scrap Compactor room M2_G3
        val f2Rooms = MachineMoonBaseFloorCatalog.getFloor(2).rooms
        val trashRoom = f2Rooms.values.first { it.id == "M2_G3" }
        assertTrue("M2_G3 Scrap/Trash Compactor must be an optional branch room", trashRoom.isOptionalBranch)
        assertTrue("M2_G3 must be marked as a mini-boss room", trashRoom.isMiniBossRoom)
        assertEquals("Scrap Disposal Compactor", trashRoom.exclusiveRoomType)
        assertTrue(trashRoom.mission!!.enemies.any { it.id == "m2_g3_necromancer_cog_soldier_miniboss" && it.name == "Necromancer Cog Soldier" })
        assertTrue(OptionalMiniBossSignatureId.SECRET_NECROMANCER_COG_SOLDIER.isSecretTrashRoomEncounter)

        // Giant Cog Soldier (M1_C5) & Golden Cog Soldier (M4_E5) are optional non-boss rooms
        val giantRoom = MachineMoonBaseFloorCatalog.getFloor(1).rooms.values.first { it.id == "M1_C5" }
        val goldenRoom = MachineMoonBaseFloorCatalog.getFloor(4).rooms.values.first { it.id == "M4_E5" }
        assertTrue(giantRoom.category != GridRoomCategory.MINOR_BOSS && giantRoom.category != GridRoomCategory.MAJOR_BOSS)
        assertTrue(goldenRoom.category != GridRoomCategory.MINOR_BOSS && goldenRoom.category != GridRoomCategory.MAJOR_BOSS)
        assertTrue(giantRoom.mission!!.enemies.any { it.id == "m1_c5_giant_cog_soldier_miniboss" && it.name == "Giant Cog Soldier" })
        assertTrue(goldenRoom.mission!!.enemies.any { it.id == "m4_e5_golden_cog_soldier_miniboss" && it.name == "Golden Cog Soldier" })

        // Necromancer Cog Soldier revives fallen Cog minions in combat!
        val necro = testUnit(
            id = "miniboss_necromancer_cog_soldier",
            name = "Necromancer Cog Soldier",
            hp = 1800,
            maxHp = 1800,
            role = CogSpecialistRole.COMMANDER,
            tier = OpponentTier.MAJOR,
        )
        val fallenCog = testUnit("cog_scrap_1", "Scrapyard Basic Cog", hp = 0, maxHp = 800, role = CogSpecialistRole.BASIC)
        val decision = MachineMoonBaseEnemyAiEngine.executeCogSpecialistTurn(
            actorIndex = 0,
            enemies = listOf(necro, fallenCog),
            allies = testAllies(),
            envObjects = emptyList(),
            hazard = null,
            commanderDirectiveTargetId = null,
            rangerThreatScores = emptyMap(),
            roomId = "M2_G3",
        )
        assertNotNull(decision)
        assertEquals(Prompt3CombatAnimHook.MINIBOSS_NECROMANCER_REVIVE, decision!!.animHook)
        assertTrue("Necromancer Cog must revive fallen Cog minion above 0 HP", decision.updatedEnemies[1].hp > 0)
    }

    // =========================================================================
    // 8. REDESIGNED KING MONDO SPRITE ARTWORK & HD ANIMATION REGISTRATION
    // =========================================================================

    @Test
    fun p3_8_redesignedKingMondoSprite_andGiantKingMondoPackageRegistered() {
        val mondoSpec = OverhaulPipelineCatalog.resolveForEnemy("boss_king_mondo", "King Mondo")
        assertNotNull(mondoSpec)
        assertEquals("aa7e8b10a199a93ce845733ad1179665", mondoSpec!!.sourceMd5)
        assertEquals(RangerArtworkApprovalStatus.APPROVED_LOCKED, mondoSpec.status)

        val mondoPkg = HdSpriteAnimationRegistry.resolveEnemyPackage("boss_king_mondo", "King Mondo", isGiant = false)
        val giantPkg = HdSpriteAnimationRegistry.resolveEnemyPackage("boss_king_mondo", "King Mondo", isGiant = true)
        assertNotNull(mondoPkg)
        assertNotNull(giantPkg)
        assertEquals("king_mondo", mondoPkg!!.entityId)
        assertEquals("giant_king_mondo", giantPkg!!.entityId)
    }

    // =========================================================================
    // 9. PERSISTENCE, WEEKLY RESET & FLOOR-CHANGE PRESERVATION
    // =========================================================================

    @Test
    fun p3_9_persistence_weeklySecurityReset_andDefeatedBossesNeverResetOnFloorChange() = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        val initial = repo.observeProfile("local_commander").first() ?: PlayerProfile()
        val turretKey = MachineMoonBaseSecurityEngine.turretDestroyedWeeklyKey("M1_C2", "turret_a")
        val hazardKey = MachineMoonBaseSecurityEngine.hazardDisabledWeeklyKey("M1_C2", "haz_f1")
        val spawnerKey = MachineMoonBaseEnemyAiEngine.spawnerDisabledWeeklyKey("M1_B2", "env_m1_b2_wall")

        repo.saveGridDungeonExploration(
            profile = initial,
            exploredRoomIds = listOf("M1_C2", "M1_B2"),
            solvedPuzzleIds = emptyList(),
            weeklyClearedRoomIds = listOf("M1_C2", turretKey, hazardKey, spawnerKey),
            unlockedWeeklyItemIds = emptyList(),
            checkpointFloorCoord = "1:C2",
        )
        val afterSave = repo.observeProfile("local_commander").first()!!
        assertTrue(turretKey in afterSave.gridDungeonWeeklyClearedRooms.keys)
        assertTrue(hazardKey in afterSave.gridDungeonWeeklyClearedRooms.keys)
        assertTrue(spawnerKey in afterSave.gridDungeonWeeklyClearedRooms.keys)

        // ISO weekly reset clears weekly security/turret/hazard/spawner keys while preserving permanent boss clears
        val withBossDefeated = afterSave.copy(
            gridDungeonWeekKey = "2026-W49",
            gridDungeonWeeklyClearedRooms = afterSave.gridDungeonWeeklyClearedRooms +
                ("boss:boss_machine_klank_orbus" to "2026-W49"),
            gridDungeonBossClears = mapOf("boss_machine_klank_orbus" to 1L),
        )
        val rolled = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(withBossDefeated, weekKey = "2026-W50")
        assertTrue("Weekly rollover must reset weekly cleared/security flags", rolled.gridDungeonWeeklyClearedRooms.isEmpty())
        assertEquals("Permanent boss clears survive weekly reset", 1L, rolled.gridDungeonBossClears["boss_machine_klank_orbus"])

        // Defeated boss stays cleared within the same week (changing floors never resets a defeated boss!)
        val sameWeek = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(withBossDefeated, weekKey = "2026-W49")
        assertEquals(
            "Defeated boss never resets within the same weekly run",
            "2026-W49",
            sameWeek.gridDungeonWeeklyClearedRooms["boss:boss_machine_klank_orbus"],
        )
    }

    // =========================================================================
    // 10. COMBATVIEWMODEL INTEGRATION & COMPOSE UI HOOKS
    // =========================================================================

    @Test
    fun p3_10_combatViewModel_bossInvulnerabilityGuard_andComposeDiegeticMechanicStrip() {
        val vm = CombatViewModel()
        val rangers = GameCatalog.rangers.take(3).map { OwnedRanger(rangerId = it.id, level = 20) }
        val floor1BossRoom = MachineMoonBaseFloorCatalog.getFloor(1).rooms.values.first {
            it.category == GridRoomCategory.MINOR_BOSS
        }

        vm.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 1,
            roomId = floor1BossRoom.id,
            bossId = floor1BossRoom.bossDef?.id ?: "boss_machine_klank_orbus",
            mission = floor1BossRoom.mission!!,
            isFirstWeeklyClear = true,
            profile = PlayerProfile(squadIds = rangers.map { it.rangerId }),
            ownedRangers = rangers,
            ownedZords = emptyList(),
        )
        val startState = vm.battleState.value!!
        assertNotNull("Boss room must initialize MachineBossCombatState", startState.machineBossState)
        assertTrue("Klank & Orbus must start INVULNERABLE in CombatViewModel", startState.machineBossState!!.isBossInvulnerable)
        val bossUnitStart = startState.enemies.first { it.isBossInvulnerable }
        val bossStartHp = bossUnitStart.hp

        // Attacking while invulnerable deals 0 HP damage!
        vm.selectEnemyTarget(startState.enemies.indexOf(bossUnitStart))
        vm.performRangerAttack(AttackCategory.PHYSICAL)
        val afterBlockedHit = vm.battleState.value!!
        val bossAfterHitHp = afterBlockedHit.enemies.first { it.id == bossUnitStart.id }.hp
        assertEquals("Direct Ranger attack must deal 0 HP while boss is invulnerable", bossStartHp, bossAfterHitHp)

        // Render ActiveCombatScreen with diegetic boss mechanism strip & verify interaction!
        var triggeredCondId: String? = null
        val uiState = BattleState(
            mode = BattleMode.GRID_DUNGEON,
            title = "Floor 1 Boss — Klank & Orbus",
            inZordPhase = false,
            allies = testAllies(),
            enemies = listOf(
                testUnit(
                    id = "boss_klank_orbus",
                    name = "Klank & Orbus",
                    hp = 4000,
                    maxHp = 4000,
                    tier = OpponentTier.BOSS,
                    isBossInvulnerable = true,
                ),
            ),
            activeCombo = GameCatalog.fallbackCombo,
            isPlayerTurn = true,
            machineBossState = startState.machineBossState,
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            RangerSagaTheme {
                ActiveCombatScreen(
                    state = uiState,
                    turnQueue = emptyList(),
                    onSelectEnemy = {},
                    onRangerAttack = {},
                    onUnleashCombo = {},
                    onCallZordStrike = {},
                    onZordAttack = {},
                    onToggleAuto = {},
                    onTurnTimeout = {},
                    onExitBattle = {},
                    onTriggerBossMechanic = { cid, _, _ -> triggeredCondId = cid },
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(120L)

        composeRule.onNodeWithTag("mmb_boss_mechanic_strip").assertExists()
        composeRule.onNodeWithTag("mmb_boss_phase_state_badge").assertExists()
        val firstCondId = startState.machineBossState.activePhase.requiredConditions.first().id
        composeRule.onNodeWithTag("mmb_boss_mech_$firstCondId").assertExists().performClick()
        composeRule.mainClock.advanceTimeBy(120L)
        assertEquals(firstCondId, triggeredCondId)
    }
}
