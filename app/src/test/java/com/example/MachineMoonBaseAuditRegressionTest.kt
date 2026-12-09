package com.example

import androidx.compose.ui.graphics.Color
import com.example.combat.BattlefieldBombState
import com.example.combat.ActiveStatus
import com.example.combat.BossDamagePhaseState
import com.example.combat.CogSpecialistRole
import com.example.combat.CombatUnit
import com.example.combat.MachineBossEncounterId
import com.example.combat.MachineEnemyRole
import com.example.combat.MachineMoonBaseBossSystem
import com.example.combat.MachineMoonBasePhase4Engine
import com.example.combat.battlefield.BattlefieldEnvironmentRegistry
import com.example.combat.battlefield.living.EnvHazardResolver
import com.example.combat.battlefield.living.LivingEnvironmentProfileRegistry
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.AttackCategory
import com.example.model.CombatCodexCatalog
import com.example.model.EnemyVisualTier
import com.example.model.GridDungeonCatalog
import com.example.model.GridDungeonId
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.OpponentTier
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.StatusEffectEngine
import com.example.model.StatusEffectType
import com.example.model.ZordDeploymentPolicy
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MachineMoonBaseAuditRegressionTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun testProfileAndSquad(): Triple<PlayerProfile, List<OwnedRanger>, List<OwnedZord>> = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .take(3)
            .map {
                it.copy(
                    level = 80,
                    stars = 5L,
                    weaponRank = 50L,
                )
            }
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
            .take(3)
            .map { it.copy(level = 40) }
        val profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!.copy(
            squadIds = rangers.map { it.rangerId },
            activeZordId = zords.first().zordId,
        )
        Triple(profile, rangers, zords)
    }

    @Test
    fun bossEncounters_haveStrictlyOneBossAndAssistingNonBossCogs_withNoDuplicateBossSpritesOrCodexKeys() {
        val bossIds = setOf(
            "boss_machine_klank_orbus",
            "boss_machine_sprocket",
            "boss_machine_archerina",
            "boss_machine_gasket",
            "boss_machine_machina",
            "boss_machine_king_mondo",
        )
        val bossCodexKeys = setOf(
            "klank_orbus",
            "prince_sprocket",
            "princess_archerina",
            "prince_gasket",
            "queen_machina",
            "king_mondo",
            "giant_king_mondo",
        )
        val floorBossRooms = listOf(
            1 to MachineMoonBaseFloorCatalog.floor1.roomAt("C3")!!,
            2 to MachineMoonBaseFloorCatalog.floor2.roomAt("D2")!!,
            3 to MachineMoonBaseFloorCatalog.floor3.roomAt("D2")!!,
            4 to MachineMoonBaseFloorCatalog.floor4.roomAt("D2")!!,
            5 to MachineMoonBaseFloorCatalog.floor5.roomAt("D2")!!,
            6 to MachineMoonBaseFloorCatalog.floor6.roomAt("B2")!!,
        )
        val (profile, rangers, zords) = testProfileAndSquad()

        floorBossRooms.forEach { (floor, room) ->
            val mission = room.mission!!
            val bossId = room.bossDef!!.id
            val bossesInMission = mission.enemies.filter { it.tier == OpponentTier.BOSS || it.id in bossIds }
            val assistingMobs = mission.enemies.filter { it.tier != OpponentTier.BOSS && it.id !in bossIds }

            assertEquals("Floor $floor room ${room.id} must have strictly 1 boss enemy", 1, bossesInMission.size)
            assertEquals("Floor $floor room ${room.id} boss id mismatch", bossId, bossesInMission.single().id)
            assertEquals("Floor $floor room ${room.id} must have 2 assisting mobs", 2, assistingMobs.size)
            assistingMobs.forEach { mob ->
                assertEquals("Assisting mob ${mob.id} must be MINOR tier", OpponentTier.MINOR, mob.tier)
                assertFalse("Assisting mob ${mob.name} must not contain boss name", mob.name.contains(room.bossDef!!.name, ignoreCase = true))
                val codexKey = CombatCodexCatalog.normalizeCodexKey(mob.id, mob.name)
                assertFalse("Assisting mob ${mob.id} resolved to boss codexKey=$codexKey", codexKey in bossCodexKeys)
                val spritePkg = HdSpriteAnimationRegistry.resolveEnemyPackage(mob.id, mob.name)
                assertFalse(
                    "Assisting mob ${mob.id} resolved to boss animation package ${spritePkg?.entityId}",
                    spritePkg?.entityId in bossCodexKeys,
                )
                val artwork = OverhaulPipelineCatalog.resolveForEnemy(mob.id, mob.name)
                assertFalse(
                    "Assisting mob ${mob.id} resolved to boss artwork ${artwork?.enemyKey}",
                    artwork?.enemyKey in bossCodexKeys,
                )
            }

            val vm = CombatViewModel()
            vm.startGridDungeonBattle(
                dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
                floorNumber = floor,
                roomId = room.id,
                bossId = bossId,
                mission = mission,
                isFirstWeeklyClear = true,
                profile = profile,
                ownedRangers = rangers,
                ownedZords = zords,
                envObjects = room.environmentalObjects,
                bossTriggerAdvantageActive = true,
            )
            val state = vm.battleState.value!!
            val battleBosses = state.enemies.filter { it.enemyTier == OpponentTier.BOSS }
            val battleEscorts = state.enemies.filter { it.enemyTier != OpponentTier.BOSS }
            assertEquals("CombatViewModel Floor $floor must spawn strictly 1 boss", 1, battleBosses.size)
            assertEquals("CombatViewModel Floor $floor must spawn 2 assisting mobs", 2, battleEscorts.size)
            assertTrue("Boss on Floor $floor must start invulnerable", battleBosses.single().isBossInvulnerable)
            battleEscorts.forEach { escort ->
                assertFalse("Assisting mob ${escort.id} must NEVER start invulnerable", escort.isBossInvulnerable)
                assertNotEquals(EnemyVisualTier.BOSS, escort.enemyVisualTier)
            }
        }
    }

    @Test
    fun giantKingMondo_multiZordWave_spawnsStrictlyOneGiantBossAndNonBossGiantColossi() {
        val mondoBoss = GridDungeonCatalog.bossById("boss_machine_king_mondo")!!
        val giantMondo = MachineMoonBaseFloorCatalog.floor6.roomAt("B2")!!.mission!!.giantBoss!!
        assertEquals("giant_king_mondo", giantMondo.id)

        val multiZordWave = ZordDeploymentPolicy.buildOpposingMultiZordWave(
            primaryBoss = giantMondo,
            isMultiZord = true,
        )
        assertEquals(3, multiZordWave.size)
        val giantBossCopies = multiZordWave.filter { it.tier == OpponentTier.GIANT_BOSS || it.id == "giant_king_mondo" }
        val giantEscorts = multiZordWave.filterNot { it.id == "giant_king_mondo" }
        assertEquals("Giant wave must have strictly 1 Giant King Mondo", 1, giantBossCopies.size)
        assertEquals(2, giantEscorts.size)
        giantEscorts.forEach { escort ->
            assertEquals(OpponentTier.MINOR, escort.tier)
            assertTrue(escort.isGiant)
            assertNotEquals("giant_king_mondo", CombatCodexCatalog.normalizeCodexKey(escort.id, escort.name))
            assertNotEquals("king_mondo", CombatCodexCatalog.normalizeCodexKey(escort.id, escort.name))
        }
        assertNotNull(mondoBoss)
    }

    @Test
    fun invulnerableBoss_blocksHpAndBarrierDamageAcrossAllCombatViewModelActionsAndSwitches() = runTest(testDispatcher) {
        val (profile, rangers, zords) = testProfileAndSquad()
        val floor1Room = MachineMoonBaseFloorCatalog.floor1.roomAt("C3")!!
        val vm = CombatViewModel()
        vm.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 1,
            roomId = floor1Room.id,
            bossId = floor1Room.bossDef!!.id,
            mission = floor1Room.mission!!,
            isFirstWeeklyClear = true,
            profile = profile,
            ownedRangers = rangers,
            ownedZords = zords,
            envObjects = floor1Room.environmentalObjects,
            bossTriggerAdvantageActive = true,
        )
        testDispatcher.scheduler.advanceUntilIdle()

        val startState = vm.battleState.value!!
        val bossIdx = startState.enemies.indexOfFirst { it.id == floor1Room.bossDef!!.id }
        val escortIdx = startState.enemies.indexOfFirst { it.enemyTier != OpponentTier.BOSS }
        assertTrue(bossIdx >= 0 && escortIdx >= 0)
        val bossInitialHp = startState.enemies[bossIdx].hp
        val bossInitialBarrier = startState.enemies[bossIdx].barrierShieldHp

        // 1. Ranger Basic/Grid Power attack against invulnerable Klank & Orbus
        vm.selectEnemyTarget(bossIdx)
        vm.performRangerAttack(AttackCategory.MELEE)
        testDispatcher.scheduler.advanceUntilIdle()
        val afterBasic = vm.battleState.value!!
        assertEquals("Basic attack must deal 0 HP damage while invulnerable", bossInitialHp, afterBasic.enemies[bossIdx].hp)
        assertEquals("Basic attack must strip 0 barrier while invulnerable", bossInitialBarrier, afterBasic.enemies[bossIdx].barrierShieldHp)
        assertTrue(afterBasic.enemies[bossIdx].isBossInvulnerable)

        // 2. Grid Power move (ensure EP is available or fall back to move 1)
        vm.selectEnemyTarget(bossIdx)
        vm.performRangerMove(2)
        testDispatcher.scheduler.advanceUntilIdle()
        val afterGridPower = vm.battleState.value!!
        assertEquals("Grid Power must deal 0 HP damage while invulnerable", bossInitialHp, afterGridPower.enemies[bossIdx].hp)
        assertEquals(bossInitialBarrier, afterGridPower.enemies[bossIdx].barrierShieldHp)

        // 3. Weapon Ability
        vm.selectEnemyTarget(bossIdx)
        vm.performWeaponAbility()
        testDispatcher.scheduler.advanceUntilIdle()
        val afterWeapon = vm.battleState.value!!
        assertEquals("Weapon Ability must deal 0 HP damage while invulnerable", bossInitialHp, afterWeapon.enemies[bossIdx].hp)
        assertEquals(bossInitialBarrier, afterWeapon.enemies[bossIdx].barrierShieldHp)

        // 4. Assisting Cog escort IS vulnerable and takes real damage
        val escortBeforeHp = afterWeapon.enemies[escortIdx].hp + afterWeapon.enemies[escortIdx].barrierShieldHp
        var escortAttackAttempt = 0
        while (escortAttackAttempt < 3) {
            escortAttackAttempt++
            vm.selectEnemyTarget(escortIdx)
            vm.performWeaponAbility()
            if (vm.battleState.value!!.isAnimating) {
                testDispatcher.scheduler.advanceUntilIdle()
            } else {
                vm.performRangerAttack(AttackCategory.PHYSICAL)
                testDispatcher.scheduler.advanceUntilIdle()
            }
            val nowTotal = vm.battleState.value!!.enemies[escortIdx].hp + vm.battleState.value!!.enemies[escortIdx].barrierShieldHp
            if (nowTotal < escortBeforeHp) break
        }
        val afterEscortHit = vm.battleState.value!!
        val escortAfterHp = afterEscortHit.enemies[escortIdx].hp + afterEscortHit.enemies[escortIdx].barrierShieldHp
        assertTrue("Assisting Cog mob should take real damage (before=$escortBeforeHp, after=$escortAfterHp)", escortAfterHp < escortBeforeHp)
        assertEquals("Klank & Orbus remains untouched", bossInitialHp, afterEscortHit.enemies[bossIdx].hp)

        // 5. Complete Klank & Orbus mechanic -> opens VULNERABLE_DAMAGE_PHASE -> massive attack clamps at 50% enlargement threshold!
        val bossSt = afterEscortHit.machineBossState!!
        bossSt.activePhase.requiredConditions.forEach { cond ->
            vm.triggerMachineBossMechanic(
                conditionId = cond.id,
                zeoMechanic = cond.zeoMechanic,
                signatureTag = cond.signatureTag.ifBlank { null },
            )
        }
        testDispatcher.scheduler.advanceUntilIdle()
        val vulnerableState = vm.battleState.value!!
        assertFalse("Klank & Orbus must now be vulnerable", vulnerableState.machineBossState!!.isBossInvulnerable)
        assertEquals(BossDamagePhaseState.VULNERABLE_DAMAGE_PHASE, vulnerableState.machineBossState!!.damagePhaseState)
        assertFalse(vulnerableState.enemies[bossIdx].isBossInvulnerable)

        // Attack vulnerable boss cleanly with guaranteed-available attack moves (handle occasional evasion roll)
        var bossHitAttempts = 0
        while (bossHitAttempts < 4 && vm.battleState.value!!.enemies[bossIdx].hp >= bossInitialHp) {
            bossHitAttempts++
            vm.selectEnemyTarget(bossIdx)
            val activeAlly = vm.battleState.value!!.allies.getOrNull(vm.battleState.value!!.activeAllyIndex)
            if (activeAlly != null && activeAlly.ultimateEnergy >= 100) {
                vm.performRangerUltimate()
            } else if (activeAlly != null && activeAlly.weaponAbilityCooldown == 0) {
                vm.performWeaponAbility()
            } else {
                vm.performRangerMove(1)
            }
            testDispatcher.scheduler.advanceUntilIdle()
        }
        val afterVulnerableUlt = vm.battleState.value!!
        val postUltBoss = afterVulnerableUlt.enemies[bossIdx]
        assertTrue("Vulnerable boss must take real HP damage (before=$bossInitialHp, after=${postUltBoss.hp})", postUltBoss.hp < bossInitialHp)
        assertTrue("50% threshold must clamp HP at or above 50% on Phase 1", postUltBoss.hp >= (postUltBoss.maxHp * 0.50f).toInt() - 1)
    }

    @Test
    fun invulnerableBoss_blocksDamoclesConduitSwitchSprocketBombAndPrismRefractDamage_whilePreservingMechanics() = runTest(testDispatcher) {
        val (profile, rangers, zords) = testProfileAndSquad()

        // M6_B2: DAMOCLES_CONDUIT inflicts ARMOR_BREAK but deals 0 HP/barrier loss while King Mondo is invulnerable
        val m6b2 = MachineMoonBaseFloorCatalog.floor6.roomAt("B2")!!
        val vmMondo = CombatViewModel()
        vmMondo.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 6,
            roomId = m6b2.id,
            bossId = m6b2.bossDef!!.id,
            mission = m6b2.mission!!,
            isFirstWeeklyClear = true,
            profile = profile,
            ownedRangers = rangers,
            ownedZords = zords,
            envObjects = m6b2.environmentalObjects,
            bossTriggerAdvantageActive = true,
        )
        testDispatcher.scheduler.advanceUntilIdle()
        val mondoStart = vmMondo.battleState.value!!
        val mondoBefore = mondoStart.enemies.first { it.id == "boss_machine_king_mondo" }
        val conduitSwitch = mondoStart.dungeonEnvObjects.first { it.actionId == "DAMOCLES_CONDUIT" }
        vmMondo.selectDungeonEnvObject(conduitSwitch.id)
        vmMondo.performRangerMove(0)
        testDispatcher.scheduler.advanceUntilIdle()
        val afterConduit = vmMondo.battleState.value!!
        val mondoAfter = afterConduit.enemies.first { it.id == "boss_machine_king_mondo" }
        assertEquals("DAMOCLES_CONDUIT must deal 0 HP damage to invulnerable King Mondo", mondoBefore.hp, mondoAfter.hp)
        assertEquals("DAMOCLES_CONDUIT must strip 0 barrier on invulnerable King Mondo", mondoBefore.barrierShieldHp, mondoAfter.barrierShieldHp)
        assertTrue("DAMOCLES_CONDUIT must still apply ARMOR_BREAK", mondoAfter.statuses.any { it.type == StatusEffectType.ARMOR_BREAK })

        // M3_D2: PRISM_REFRACT exposes & staggers Archerina with 0 HP/barrier loss while invulnerable
        val m3d2 = MachineMoonBaseFloorCatalog.floor3.roomAt("D2")!!
        val vmArch = CombatViewModel()
        vmArch.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 3,
            roomId = m3d2.id,
            bossId = m3d2.bossDef!!.id,
            mission = m3d2.mission!!,
            isFirstWeeklyClear = true,
            profile = profile,
            ownedRangers = rangers,
            ownedZords = zords,
            envObjects = m3d2.environmentalObjects,
            bossTriggerAdvantageActive = true,
        )
        testDispatcher.scheduler.advanceUntilIdle()
        val archStart = vmArch.battleState.value!!
        val archBefore = archStart.enemies.first { it.id == "boss_machine_archerina" }
        val prismSwitch = archStart.dungeonEnvObjects.first { it.actionId == "PRISM_REFRACT" }
        vmArch.selectDungeonEnvObject(prismSwitch.id)
        vmArch.performRangerMove(0)
        testDispatcher.scheduler.advanceUntilIdle()
        val archAfter = vmArch.battleState.value!!.enemies.first { it.id == "boss_machine_archerina" }
        assertEquals("PRISM_REFRACT must deal 0 HP loss to invulnerable Archerina", archBefore.hp, archAfter.hp)
        assertEquals("PRISM_REFRACT must strip 0 barrier on invulnerable Archerina", archBefore.barrierShieldHp, archAfter.barrierShieldHp)
        assertTrue("PRISM_REFRACT must still expose & stagger Archerina", archAfter.isExposed && archAfter.isStaggered)

        // M2_D2: SPROCKET_BOMB_REDIRECT completes objective & exposes Sprocket with 0 HP/barrier loss while invulnerable
        val m2d2 = MachineMoonBaseFloorCatalog.floor2.roomAt("D2")!!
        val vmSprocket = CombatViewModel()
        vmSprocket.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 2,
            roomId = m2d2.id,
            bossId = m2d2.bossDef!!.id,
            mission = m2d2.mission!!,
            isFirstWeeklyClear = true,
            profile = profile,
            ownedRangers = rangers,
            ownedZords = zords,
            envObjects = m2d2.environmentalObjects,
            bossTriggerAdvantageActive = true,
        )
        testDispatcher.scheduler.advanceUntilIdle()
        val sprStart = vmSprocket.battleState.value!!
        val sprBefore = sprStart.enemies.first { it.id == "boss_machine_sprocket" }
        val bombSwitch = sprStart.dungeonEnvObjects.first { it.actionId == "SPROCKET_BOMB_REDIRECT" }
        vmSprocket.selectDungeonEnvObject(bombSwitch.id)
        vmSprocket.performRangerMove(0)
        testDispatcher.scheduler.advanceUntilIdle()
        val afterBomb = vmSprocket.battleState.value!!
        val sprAfter = afterBomb.enemies.first { it.id == "boss_machine_sprocket" }
        assertEquals("SPROCKET_BOMB_REDIRECT must deal 0 HP loss to invulnerable Sprocket", sprBefore.hp, sprAfter.hp)
        assertEquals("SPROCKET_BOMB_REDIRECT must strip 0 barrier on invulnerable Sprocket", sprBefore.barrierShieldHp, sprAfter.barrierShieldHp)
        assertTrue(afterBomb.roomObjective?.isCompleted == true)
        assertTrue(sprAfter.isExposed)
    }

    @Test
    fun invulnerableBoss_blocksStatusDotsConduitBacklashLivingHazardsAndGiantMondoZordAttacks() = runTest(testDispatcher) {
        // 1. Burn / Poison / Corruption DoTs deal 0 HP loss when isBossInvulnerable == true
        val invulnBossWithDots = CombatUnit(
            id = "boss_machine_gasket",
            name = "Prince Gasket",
            isAlly = false,
            isZord = false,
            isGiant = false,
            hp = 4000,
            maxHp = 4000,
            ep = 0,
            maxEp = 100,
            atk = 150,
            def = 100,
            spd = 100,
            primaryColor = Color.Green,
            accentColor = Color.Yellow,
            enemyTier = OpponentTier.BOSS,
            isBossInvulnerable = true,
            statuses = listOf(
                ActiveStatus(StatusEffectType.BURN, 3),
                ActiveStatus(StatusEffectType.POISON, 3),
                ActiveStatus(StatusEffectType.CORRUPTION, 3),
            ),
        )
        val dotTick = StatusEffectEngine.resolveTurnStart(invulnBossWithDots)
        assertEquals("Status DoTs must deal 0 HP damage while boss is invulnerable", 4000, dotTick.updatedUnit.hp)

        // 2. Conduit Drone Shield Backlash deals 0 HP and 0 barrier loss when tethered boss is invulnerable
        val bossWithBarrier = invulnBossWithDots.copy(
            barrierShieldHp = 600,
            statuses = emptyList(),
        )
        val livingDrone = CombatUnit(
            id = "cog_conduit_1",
            name = "Conduit Support Drone",
            isAlly = false,
            isZord = false,
            isGiant = false,
            hp = 300,
            maxHp = 300,
            ep = 0,
            maxEp = 100,
            atk = 80,
            def = 50,
            spd = 90,
            primaryColor = Color.Cyan,
            accentColor = Color.White,
            enemyTier = OpponentTier.MINOR,
            machineRole = MachineEnemyRole.CONDUIT_SUPPORT_DRONE,
            shieldTetherTargetId = bossWithBarrier.id,
        )
        val deadDrone = livingDrone.copy(hp = 0)
        val backlashRes = MachineMoonBasePhase4Engine.reconcileFormationAfterAction(
            previousEnemies = listOf(bossWithBarrier, livingDrone),
            currentEnemies = listOf(bossWithBarrier, deadDrone),
            currentAllies = emptyList(),
            currentBombs = emptyList(),
        )
        val bossPostBacklash = backlashRes.enemies.first { it.id == bossWithBarrier.id }
        assertEquals("Shield backlash must deal 0 HP loss while invulnerable", 4000, bossPostBacklash.hp)
        assertEquals("Shield backlash must strip 0 barrier while invulnerable", 600, bossPostBacklash.barrierShieldHp)

        // 3. Living Battlefield Environment hazard deals 0 HP/barrier loss to invulnerable boss in affected lane
        val foundryRuntime = LivingEnvironmentProfileRegistry.createInitialRuntimeState(BattlefieldEnvironmentRegistry.MOON_FOUNDRY_DECK.id)
        val bossInLane2 = bossWithBarrier.copy(gridSlot = 2)
        val hazStep = EnvHazardResolver.advanceTurnAndResolveHazards(
            runtimeState = foundryRuntime,
            turnNumber = 3,
            allies = emptyList(),
            enemies = listOf(bossInLane2),
        )
        val bossPostHazard = hazStep.updatedEnemies.single()
        assertEquals("Living env hazard must deal 0 HP damage to invulnerable boss", 4000, bossPostHazard.hp)
        assertEquals("Living env hazard must strip 0 barrier from invulnerable boss", 600, bossPostHazard.barrierShieldHp)

        // 4. Giant King Mondo Zord Battle: starts invulnerable -> performZordAction & performMultiZordCombo deal 0 DMG ->
        //    complete 4-step ordered Zeo sequence -> Zord attacks deal real damage!
        val (profile, rangers, zords) = testProfileAndSquad()
        val m6b2 = MachineMoonBaseFloorCatalog.floor6.roomAt("B2")!!
        val vm = CombatViewModel()
        vm.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 6,
            roomId = m6b2.id,
            bossId = m6b2.bossDef!!.id,
            mission = m6b2.mission!!,
            isFirstWeeklyClear = true,
            profile = profile.copy(multiZordIds = zords.map { it.zordId }),
            ownedRangers = rangers,
            ownedZords = zords,
            envObjects = m6b2.environmentalObjects,
            bossTriggerAdvantageActive = true,
        )
        testDispatcher.scheduler.advanceUntilIdle()

        var guard = 0
        while (!vm.battleState.value!!.inZordPhase && vm.battleState.value!!.result == null && guard < 80) {
            guard++
            val preSt = vm.battleState.value!!
            val escortIdx = preSt.enemies.indexOfFirst { it.id != "boss_machine_king_mondo" && it.isAlive }
            if (escortIdx >= 0) {
                vm.selectEnemyTarget(escortIdx)
                val ally = preSt.allies.getOrNull(preSt.activeAllyIndex)
                val hasLockdown = ally?.statuses?.any { it.type == StatusEffectType.COMBAT_LOCKDOWN } == true
                when {
                    ally != null && ally.weaponLevel >= 5 && ally.weaponAbilityCooldown == 0 && !hasLockdown ->
                        vm.performWeaponAbility()
                    ally != null && ally.ep >= 30 && !hasLockdown ->
                        vm.performRangerMove(2)
                    else -> vm.performRangerMove(0)
                }
                if (vm.battleState.value == preSt) {
                    vm.performRangerMove(0)
                }
                testDispatcher.scheduler.advanceUntilIdle()
                continue
            }
            val bSt = preSt.machineBossState
            if (bSt != null && bSt.isBossInvulnerable) {
                for (cond in bSt.activePhase.requiredConditions) {
                    val curB = vm.battleState.value!!.machineBossState ?: break
                    if (!curB.isBossInvulnerable) break
                    val nextC = curB.nextRequiredCondition ?: cond
                    vm.triggerMachineBossMechanic(nextC.id, nextC.zeoMechanic, nextC.signatureTag.ifBlank { null })
                }
            }
            val updatedSt = vm.battleState.value!!
            val bossTarget = updatedSt.enemies.indexOfFirst { it.id == "boss_machine_king_mondo" && it.isAlive }
            if (bossTarget >= 0) {
                vm.selectEnemyTarget(bossTarget)
                val activeAlly = updatedSt.allies.getOrNull(updatedSt.activeAllyIndex)
                val hasLockdown = activeAlly?.statuses?.any { it.type == StatusEffectType.COMBAT_LOCKDOWN } == true
                when {
                    activeAlly != null && activeAlly.weaponLevel >= 10 && activeAlly.ultimateEnergy >= 100 ->
                        vm.performRangerUltimate()
                    activeAlly != null && activeAlly.weaponLevel >= 5 && activeAlly.weaponAbilityCooldown == 0 && !hasLockdown ->
                        vm.performWeaponAbility()
                    activeAlly != null && activeAlly.ep >= 30 && !hasLockdown ->
                        vm.performRangerMove(2)
                    else -> vm.performRangerMove(0)
                }
                if (vm.battleState.value == updatedSt) {
                    vm.performRangerMove(0)
                }
            }
            testDispatcher.scheduler.advanceUntilIdle()
        }

        val zordState = vm.battleState.value!!
        assertTrue(
            "Expected Floor 6 battle to advance into Giant King Mondo Zord phase (inZordPhase=${zordState.inZordPhase}, result=${zordState.result}, phase=${zordState.machineBossState?.currentPhaseIndex}, enemies=${zordState.enemies.map { it.id to it.hp }})",
            zordState.inZordPhase,
        )
        val giantBossIdx = zordState.enemies.indexOfFirst { it.id == "giant_king_mondo" }
        assertTrue("Giant King Mondo must appear in Zord phase", giantBossIdx >= 0)
        val giantBossCount = zordState.enemies.count { it.id == "giant_king_mondo" || it.enemyTier == OpponentTier.GIANT_BOSS }
        assertEquals("Giant Zord phase must have strictly 1 Giant King Mondo", 1, giantBossCount)
        assertTrue("Giant King Mondo must start INVULNERABLE", zordState.enemies[giantBossIdx].isBossInvulnerable)
        assertTrue(zordState.machineBossState!!.isBossInvulnerable)

        val giantInitialHp = zordState.enemies[giantBossIdx].hp
        val giantInitialBarrier = zordState.enemies[giantBossIdx].barrierShieldHp
        vm.selectEnemyTarget(giantBossIdx)
        vm.performZordAction("primary")
        testDispatcher.scheduler.advanceUntilIdle()
        val afterBlockedZord = vm.battleState.value!!
        assertEquals(
            "performZordAction must deal 0 HP damage while Giant King Mondo is invulnerable",
            giantInitialHp,
            afterBlockedZord.enemies[giantBossIdx].hp,
        )
        assertEquals(
            "performZordAction must strip 0 barrier while Giant King Mondo is invulnerable",
            giantInitialBarrier,
            afterBlockedZord.enemies[giantBossIdx].barrierShieldHp,
        )

        // Charge EP if needed via primary Zord attack (still blocked by invulnerability!) so Multi-Zord Combo (25 EP) is guaranteed executable
        val zordBeforeCombo = afterBlockedZord.allies.getOrNull(afterBlockedZord.activeAllyIndex)
        if (zordBeforeCombo != null && zordBeforeCombo.ep < 25) {
            vm.selectEnemyTarget(giantBossIdx)
            vm.performZordAction("primary")
            testDispatcher.scheduler.advanceUntilIdle()
        }
        // Multi-Zord Combo while Giant King Mondo is still invulnerable must deal 0 HP/barrier loss to Giant King Mondo
        vm.selectEnemyTarget(giantBossIdx)
        vm.performMultiZordComboById(null)
        testDispatcher.scheduler.advanceUntilIdle()
        val afterBlockedCombo = vm.battleState.value!!
        assertEquals(
            "performMultiZordCombo must deal 0 HP damage while Giant King Mondo is invulnerable",
            giantInitialHp,
            afterBlockedCombo.enemies[giantBossIdx].hp,
        )
        assertEquals(
            "performMultiZordCombo must strip 0 barrier while Giant King Mondo is invulnerable",
            giantInitialBarrier,
            afterBlockedCombo.enemies[giantBossIdx].barrierShieldHp,
        )

        // Complete all 4 ordered Zeo mechanics -> opens Stage 3 Damage Phase -> Zord deals real damage!
        for (cond in afterBlockedCombo.machineBossState!!.activePhase.requiredConditions) {
            vm.triggerMachineBossMechanic(cond.id, cond.zeoMechanic, cond.signatureTag.ifBlank { null })
        }
        testDispatcher.scheduler.advanceUntilIdle()
        val vulnZordState = vm.battleState.value!!
        assertFalse("Giant King Mondo must become vulnerable after 4-step sequence", vulnZordState.machineBossState!!.isBossInvulnerable)
        vm.selectEnemyTarget(giantBossIdx)
        vm.performZordAction("primary")
        testDispatcher.scheduler.advanceUntilIdle()
        val afterRealZordHit = vm.battleState.value!!
        val postZordTotal = afterRealZordHit.enemies[giantBossIdx].hp + afterRealZordHit.enemies[giantBossIdx].barrierShieldHp
        assertTrue(
            "Giant King Mondo must take real damage once vulnerable (before=${giantInitialHp + giantInitialBarrier}, after=$postZordTotal)",
            postZordTotal < (giantInitialHp + giantInitialBarrier),
        )
    }
}
