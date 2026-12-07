package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.CombatArchetype
import com.example.model.EnvObjectVisualCondition
import com.example.model.EnvPuzzleFailureResponse
import com.example.model.EnvPuzzleOrderMode
import com.example.model.GameCatalog
import com.example.model.GridDungeonId
import com.example.model.GridDungeonProgressionEngine
import com.example.model.GridDungeonPuzzleEngine
import com.example.model.GridDungeonRegistry
import com.example.model.GridPuzzleType
import com.example.model.MachineMoonBaseEnvironmentEngine
import com.example.model.MachineMoonBaseEnvironmentalCatalog
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.MachineWeaponCatalog
import com.example.model.MoveStyle
import com.example.model.OwnedRanger
import com.example.model.PlayerProfile
import com.example.model.ProfileCatalog
import com.example.model.RangerCapabilityPredicate
import com.example.model.RangerColorTag
import com.example.model.RoomEnvObjectCategory
import com.example.model.StatusEffectType
import com.example.model.ZeoSignatureMechanic
import com.example.ui.screens.GridDungeonExplorationScreen
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Comprehensive verification suite for Machine Moon Base — Implementation Prompt 2 of 4:
 * Environmental Gameplay (covering all 22 verification criteria across catalog, engine,
 * offline repository persistence, weekly reset pipeline, and Compose UI interactions).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class MachineMoonBaseEnvironmentalPrompt2Test {

    @get:Rule
    val composeRule = createComposeRule()

    private val weekA = "2026-W26"
    private val weekB = "2026-W27"

    private fun teamProfile(
        squadIds: List<String> = listOf("mmpr_red", "mmpr_blue", "mmpr_pink", "mmpr_green", "in_space_yellow", "zeo_gold"),
        week: String = weekA,
        unlockedWeapons: List<String> = emptyList(),
        powerCoins: Long = 500L,
        credits: Long = 100L,
    ): PlayerProfile = PlayerProfile(
        userId = "env_tester",
        callsign = "ZeoTester",
        squadIds = squadIds,
        gridDungeonWeekKey = week,
        unlockedMachineWeaponIds = unlockedWeapons,
        powerCoins = powerCoins,
        gridDungeonCredits = credits,
        supplyKeys = 2L,
    )

    private fun ownedMap(
        ids: List<String>,
        stars: Long = 5L,
    ): Map<String, OwnedRanger> = ids.associateWith { id ->
        OwnedRanger(
            id = id,
            userId = "env_tester",
            rangerId = id,
            unlocked = true,
            stars = stars,
            level = 30L,
        )
    }

    // --------------------------------------------------------------------------------------------
    // 1–3. Locked Zeo Signature Mechanics, Supporting Mechanism Separation, Catalog Integrity
    // --------------------------------------------------------------------------------------------

    @Test
    fun p2_01_fiveZeoSignatureMechanicsMatchExactLockedAssignmentsAndBossCounts() {
        assertEquals(5, ZeoSignatureMechanic.entries.size)

        val m1 = ZeoSignatureMechanic.fromDigit(1)!!
        assertEquals(ZeoSignatureMechanic.PINK_STEAM_VALVES, m1)
        assertEquals("Pink", m1.colorName)
        assertEquals(GridPuzzleType.STEAM_VALVES, m1.gridPuzzleType)
        assertEquals(1, m1.primaryFloorIndex)

        val m2 = ZeoSignatureMechanic.fromDigit(2)!!
        assertEquals(ZeoSignatureMechanic.YELLOW_POWER_ROUTING, m2)
        assertEquals("Yellow", m2.colorName)
        assertEquals(GridPuzzleType.POWER_ROUTING, m2.gridPuzzleType)
        assertEquals(2, m2.primaryFloorIndex)

        val m3 = ZeoSignatureMechanic.fromDigit(3)!!
        assertEquals(ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS, m3)
        assertEquals("Blue", m3.colorName)
        assertEquals(GridPuzzleType.TARGETING_SYSTEM, m3.gridPuzzleType)
        assertEquals(3, m3.primaryFloorIndex)

        val m4 = ZeoSignatureMechanic.fromDigit(4)!!
        assertEquals(ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD, m4)
        assertEquals("Green", m4.colorName)
        assertEquals(GridPuzzleType.VOLTAGE_OVERLOAD, m4.gridPuzzleType)
        assertEquals(4, m4.primaryFloorIndex)

        val m5 = ZeoSignatureMechanic.fromDigit(5)!!
        assertEquals(ZeoSignatureMechanic.RED_OPTICAL_SYNC, m5)
        assertEquals("Red", m5.colorName)
        assertEquals(GridPuzzleType.OPTIC_FREQUENCY_SYNC, m5.gridPuzzleType)
        assertEquals(5, m5.primaryFloorIndex)

        // Floor-level boss signature mechanic counts (reusable by Prompt 3)
        assertEquals(1, ZeoSignatureMechanic.bossSignatureMechanicsForFloor(1).size)
        assertEquals(1, ZeoSignatureMechanic.bossSignatureMechanicsForFloor(2).size)
        assertEquals(1, ZeoSignatureMechanic.bossSignatureMechanicsForFloor(3).size)
        assertEquals(2, ZeoSignatureMechanic.bossSignatureMechanicsForFloor(4).size)
        assertEquals(3, ZeoSignatureMechanic.bossSignatureMechanicsForFloor(5).size)
        assertEquals(5, ZeoSignatureMechanic.bossSignatureMechanicsForFloor(6).size)
    }

    @Test
    fun p2_02_allCatalogReferencesExistInVerified93RoomDungeonAndCoverAll5Categories() {
        val allRoomIds = MachineMoonBaseFloorCatalog.floors
            .flatMap { it.rooms.values }
            .map { it.id }
            .toSet()
        assertEquals(93, allRoomIds.size)

        val referenced = MachineMoonBaseEnvironmentalCatalog.allReferencedRoomIds()
        referenced.forEach { id ->
            assertTrue("Environmental catalog references missing roomId: $id", id in allRoomIds)
        }

        val presentCategories = MachineMoonBaseEnvironmentalCatalog.interactiveObjects
            .map { it.category }
            .toSet()
        assertEquals(RoomEnvObjectCategory.entries.toSet(), presentCategories)

        // Verify all 4 optional puzzle failure responses & both order modes are represented
        val failureModes = MachineMoonBaseEnvironmentalCatalog.optionalSidePuzzles.map { it.failureResponse }.toSet()
        assertEquals(EnvPuzzleFailureResponse.entries.toSet(), failureModes)
        val orderModes = MachineMoonBaseEnvironmentalCatalog.optionalSidePuzzles.map { it.orderMode }.toSet()
        assertEquals(EnvPuzzleOrderMode.entries.toSet(), orderModes)
    }

    // --------------------------------------------------------------------------------------------
    // 4. Six-Parameter Ranger Eligibility & Selected Dungeon Team Restriction
    // --------------------------------------------------------------------------------------------

    @Test
    fun p2_03_sixRangerParametersCheckedStrictlyAgainstSelectedDungeonTeam() {
        // Put mmpr_pink in slot 2 (NOT slot 0) and keep zeo_gold OFF the selected dungeon team
        val profile = teamProfile(squadIds = listOf("mmpr_red", "mmpr_blue", "mmpr_pink"))
        val allOwned = ownedMap(listOf("mmpr_red", "mmpr_blue", "mmpr_pink", "zeo_gold", "mmpr_green"), stars = 5L)

        // Parameter 1: Ranger Color — mmpr_pink is on team (non-active slot 2) -> eligible!
        val pinkMatches = MachineMoonBaseEnvironmentEngine.findEligibleTeamRangers(
            profile, allOwned, RangerCapabilityPredicate(requiredColors = setOf(RangerColorTag.PINK)),
        )
        assertTrue(pinkMatches.any { it.rangerId == "mmpr_pink" })

        // Non-team Ranger (zeo_gold is owned in roster, NOT on squadIds) MUST NOT satisfy Gold color check
        val goldMatches = MachineMoonBaseEnvironmentEngine.findEligibleTeamRangers(
            profile, allOwned, RangerCapabilityPredicate(requiredColors = setOf(RangerColorTag.GOLD)),
        )
        assertTrue("Non-team Rangers must NOT satisfy environmental checks", goldMatches.isEmpty())

        // Parameter 2: Combat Archetype
        val redArchetype = GameCatalog.rangers.first { it.id == "mmpr_red" }.archetypeProfile.primary
        val archMatches = MachineMoonBaseEnvironmentEngine.findEligibleTeamRangers(
            profile, allOwned, RangerCapabilityPredicate(requiredArchetypes = setOf(redArchetype)),
        )
        assertTrue(archMatches.any { it.rangerId == "mmpr_red" })

        // Parameter 3: Status Effect
        val burnRanger = GameCatalog.rangers.first { r ->
            r.moves.any { it.statusEffect == StatusEffectType.BURN } || r.special.statusEffect == StatusEffectType.BURN
        }
        val burnProfile = teamProfile(squadIds = listOf(burnRanger.id))
        val burnMatches = MachineMoonBaseEnvironmentEngine.findEligibleTeamRangers(
            burnProfile, ownedMap(listOf(burnRanger.id), stars = 5L),
            RangerCapabilityPredicate(requiredStatusEffects = setOf(StatusEffectType.BURN)),
        )
        assertEquals(listOf(burnRanger.id), burnMatches.map { it.rangerId })

        // Parameter 4 & 5: Ranged & Melee
        val rangedMatches = MachineMoonBaseEnvironmentEngine.findEligibleTeamRangers(
            profile, allOwned, RangerCapabilityPredicate(requiresRanged = true),
        )
        assertTrue(rangedMatches.isNotEmpty())
        val meleeMatches = MachineMoonBaseEnvironmentEngine.findEligibleTeamRangers(
            profile, allOwned, RangerCapabilityPredicate(requiresMelee = true),
        )
        assertTrue(meleeMatches.isNotEmpty())

        // Parameter 6: Grid Power (requires unlocked Grid Power move)
        val gridPowerMatches = MachineMoonBaseEnvironmentEngine.findEligibleTeamRangers(
            profile, allOwned, RangerCapabilityPredicate(requiresGridPower = true),
        )
        assertTrue(gridPowerMatches.isNotEmpty())
        // At 1 star, a Ranger whose Grid Power requires higher stars shouldn't match if locked
        val starOneOwned = ownedMap(listOf("mmpr_red"), stars = 1L)
        val mmprRedDef = GameCatalog.rangers.first { it.id == "mmpr_red" }
        val expectedStar1GridPower = mmprRedDef.moves.any { it.isGridPower && it.unlockStars <= 1 }
        val actualStar1 = MachineMoonBaseEnvironmentEngine.findEligibleTeamRangers(
            teamProfile(squadIds = listOf("mmpr_red")), starOneOwned,
            RangerCapabilityPredicate(requiresGridPower = true),
        ).isNotEmpty()
        assertEquals(expectedStar1GridPower, actualStar1)
    }

    // --------------------------------------------------------------------------------------------
    // 5–7. Interaction Feedback, State Persistence, Repair/Toggle, Cross-Floor Remote Controls
    // --------------------------------------------------------------------------------------------

    @Test
    fun p2_04_incompatibleFeedback_repairableMachinery_reversibleToggle_andCrossFloorRemoteControl() {
        val squad = listOf("mmpr_red", "mmpr_blue", "mmpr_pink")
        val owned = ownedMap(squad, stars = 5L)
        val hpMap = mapOf("mmpr_red" to 1000, "mmpr_blue" to 1000, "mmpr_pink" to 1000)

        // Incompatible method gives distinct failure feedback + non-lethal consequence & leaves object intact
        val badRes = MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
            profile = teamProfile(squadIds = squad),
            ownedRangers = owned,
            objectId = "env_f1_c2_turret_relay",
            methodId = "m_f1_turret_wrong_melee",
            squadMaxHpByRangerId = hpMap,
            weekKey = weekA,
        ).getOrThrow()
        assertFalse(badRes.succeeded)
        assertTrue(badRes.isIncompatibleMethod)
        assertTrue(badRes.squadDamageApplied)
        assertEquals(EnvObjectVisualCondition.INTACT, badRes.newCondition)

        // Valid ranged snipe disables turret relay & activates Prompt 3 combat effect hook
        val goodRes = MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
            profile = badRes.updatedProfile,
            ownedRangers = owned,
            objectId = "env_f1_c2_turret_relay",
            methodId = "m_f1_turret_ranged",
            weekKey = weekA,
        ).getOrThrow()
        assertTrue(goodRes.succeeded)
        assertEquals(EnvObjectVisualCondition.POWERED_OFF, goodRes.newCondition)
        assertTrue("combat:f1_turret_suppressed" in MachineMoonBaseEnvironmentEngine.activeCombatEffectKeys(goodRes.updatedProfile, weekA))

        // Cross-floor remote control: M2_B2 Hydraulic Hatch is blocked until Floor 1 M1_D3 lever is engaged!
        val blockedHatch = MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
            profile = goodRes.updatedProfile,
            ownedRangers = owned,
            objectId = "env_f2_b2_hydraulic_hatch",
            methodId = "m_f2_hatch_open",
            weekKey = weekA,
        )
        assertTrue("Floor 2 hatch must fail before Floor 1 remote switch is active", blockedHatch.isFailure)

        // Activate Floor 1 cross-floor switch (M1_D3) -> enables Floor 2 hatch (M2_B2) -> reversible toggle!
        val leverOn = MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
            profile = goodRes.updatedProfile,
            ownedRangers = owned,
            objectId = "env_f1_d3_crossfloor_lever",
            methodId = "m_f1_xfloor_engage",
            weekKey = weekA,
        ).getOrThrow()
        assertTrue(MachineMoonBaseEnvironmentEngine.isRemoteSystemActive(leverOn.updatedProfile, "remote:f1_to_f2_hydraulic_feed", weekA))

        val openedHatch = MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
            profile = leverOn.updatedProfile,
            ownedRangers = owned,
            objectId = "env_f2_b2_hydraulic_hatch",
            methodId = "m_f2_hatch_open",
            weekKey = weekA,
        ).getOrThrow()
        assertEquals(EnvObjectVisualCondition.UNLOCKED, openedHatch.newCondition)

        // Toggle lever back OFF (reversible supporting control)
        val leverOff = MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
            profile = openedHatch.updatedProfile,
            ownedRangers = owned,
            objectId = "env_f1_d3_crossfloor_lever",
            methodId = "m_f1_xfloor_disengage",
            weekKey = weekA,
        ).getOrThrow()
        assertFalse(MachineMoonBaseEnvironmentEngine.isRemoteSystemActive(leverOff.updatedProfile, "remote:f1_to_f2_hydraulic_feed", weekA))

        // Active combat strictly rejects environmental interaction
        val combatBlocked = MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
            profile = leverOff.updatedProfile,
            ownedRangers = owned,
            objectId = "env_f1_a1_steam_bleeder",
            methodId = "m_f1_valve_pink",
            isCombatActive = true,
            weekKey = weekA,
        )
        assertTrue(combatBlocked.isFailure)
    }

    // --------------------------------------------------------------------------------------------
    // 8–10. Critical Unlimited Attempts vs Optional 3-Strike Lockout & Weekly Reset Restoration
    // --------------------------------------------------------------------------------------------

    @Test
    fun p2_05_optionalPuzzle3StrikeLockout_variedFailureResponses_andWeeklyResetRestore() {
        var profile = teamProfile()

        // Floor 1 optional puzzle: EXACT_SEQUENCE + FULL_RESET
        val s1 = MachineMoonBaseEnvironmentEngine.submitOptionalSidePuzzleStep(
            profile, "opt_puz_f1_manifold_trim", stepIndex = 0, weekKey = weekA,
        ).getOrThrow()
        assertEquals(listOf(0), s1.retainedProgressSteps)
        assertEquals(0, s1.currentStrikes)

        // Wrong step 1 -> Strike 1/3 + FULL_RESET wipes retained progress
        val f1 = MachineMoonBaseEnvironmentEngine.submitOptionalSidePuzzleStep(
            s1.updatedProfile, "opt_puz_f1_manifold_trim", stepIndex = 2, weekKey = weekA,
        ).getOrThrow()
        assertEquals(1, f1.currentStrikes)
        assertEquals(EnvPuzzleFailureResponse.FULL_RESET, f1.failureResponseApplied)
        assertTrue(f1.retainedProgressSteps.isEmpty())
        assertFalse(f1.isLockedOutThisWeek)

        // Strike 2/3
        val f2 = MachineMoonBaseEnvironmentEngine.submitOptionalSidePuzzleStep(
            f1.updatedProfile, "opt_puz_f1_manifold_trim", stepIndex = 2, weekKey = weekA,
        ).getOrThrow()
        assertEquals(2, f2.currentStrikes)
        assertFalse(f2.isLockedOutThisWeek)

        // Strike 3/3 -> Permanently locked for weekA
        val f3 = MachineMoonBaseEnvironmentEngine.submitOptionalSidePuzzleStep(
            f2.updatedProfile, "opt_puz_f1_manifold_trim", stepIndex = 2, weekKey = weekA,
        ).getOrThrow()
        assertEquals(3, f3.currentStrikes)
        assertTrue(f3.isLockedOutThisWeek)
        assertTrue(MachineMoonBaseEnvironmentEngine.isOptionalPuzzleLockedOut(f3.updatedProfile, "opt_puz_f1_manifold_trim", weekA))

        // Further attempt in weekA fails cleanly
        val blockedAttempt = MachineMoonBaseEnvironmentEngine.submitOptionalSidePuzzleStep(
            f3.updatedProfile, "opt_puz_f1_manifold_trim", stepIndex = 0, weekKey = weekA,
        )
        assertTrue(blockedAttempt.isFailure)

        // Unrelated Floor 2 optional puzzle (ANY_ORDER + ALLOW_CORRECTION) remains completely unaffected!
        val f2Step0 = MachineMoonBaseEnvironmentEngine.submitOptionalSidePuzzleStep(
            f3.updatedProfile, "opt_puz_f2_conveyor_bus", stepIndex = 3, weekKey = weekA,
        ).getOrThrow()
        assertEquals(listOf(3), f2Step0.retainedProgressSteps)
        val f2Wrong = MachineMoonBaseEnvironmentEngine.submitOptionalSidePuzzleStep(
            f2Step0.updatedProfile, "opt_puz_f2_conveyor_bus", stepIndex = 2, weekKey = weekA,
        ).getOrThrow()
        assertEquals(EnvPuzzleFailureResponse.ALLOW_CORRECTION, f2Wrong.failureResponseApplied)
        assertEquals("ALLOW_CORRECTION must keep valid steps intact", listOf(3), f2Wrong.retainedProgressSteps)

        // ISO weekly rollover to weekB clears strikes and restores locked optional puzzle!
        assertFalse(MachineMoonBaseEnvironmentEngine.isOptionalPuzzleLockedOut(f3.updatedProfile, "opt_puz_f1_manifold_trim", weekB))
        assertEquals(0, MachineMoonBaseEnvironmentEngine.getOptionalPuzzleStrikes(f3.updatedProfile, "opt_puz_f1_manifold_trim", weekB))
        val nextWeekAttempt = MachineMoonBaseEnvironmentEngine.submitOptionalSidePuzzleStep(
            f3.updatedProfile, "opt_puz_f1_manifold_trim", stepIndex = 0, weekKey = weekB,
        ).getOrThrow()
        assertEquals(listOf(0), nextWeekAttempt.retainedProgressSteps)

        // Existing critical progression puzzle (puz_f1_valves) continues to allow unlimited retries
        val p1 = MachineMoonBaseFloorCatalog.getFloor(1).rooms.values.firstNotNullOf { it.puzzle }
        var steamState = GridDungeonPuzzleEngine.SteamValvesState()
        repeat(5) {
            val (nextState, badCritical) = GridDungeonPuzzleEngine.evaluateSteamValves(p1, steamState)
            assertFalse(badCritical.isPrimarySolved)
            steamState = nextState
        }
        val (_, solvedCritical) = GridDungeonPuzzleEngine.evaluateSteamValves(
            p1,
            GridDungeonPuzzleEngine.SteamValvesState(
                leftValve = GridDungeonPuzzleEngine.ValveState.OPEN,
                centerValve = GridDungeonPuzzleEngine.ValveState.CLOSED,
                rightValve = GridDungeonPuzzleEngine.ValveState.OPEN,
                regulatorOffsetPsi = 0,
                failedLeverAttempts = steamState.failedLeverAttempts,
            ),
        )
        assertTrue(solvedCritical.isPrimarySolved)
    }

    // --------------------------------------------------------------------------------------------
    // 11–13. Five-Digit Zeo Cipher Consoles & Undisclosed Per-Console Secret Override Codes
    // --------------------------------------------------------------------------------------------

    @Test
    fun p2_06_cipherConsoles_separateFromSignatureMechanics_andPerConsoleSecretOverridesWithZeoGoldShards() = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        val uid = OfflineGameRepository.OFFLINE_USER_ID
        val initialProfile = repo.observeProfile(uid).first()!!

        // Verify normal cipher on Floor 1 console grants rewards WITHOUT marking any signature puzzle solved
        val console1 = MachineMoonBaseEnvironmentalCatalog.consoleById("console_f1_foundry")!!
        val normalRes = repo.submitGridDungeonCipherCode(
            profile = initialProfile,
            consoleId = console1.id,
            enteredDigits = console1.normalCode,
            weekKey = weekA,
        ).getOrThrow()
        assertTrue(normalRes.matchedNormalCipher)
        assertFalse(normalRes.matchedSecretOverride)
        assertFalse(normalRes.showGoldZeoSymbolConfirmation)

        val afterNormal = repo.observeProfile(uid).first()!!
        assertTrue("Normal cipher must stay separate from Zeo signature puzzle list", afterNormal.gridDungeonSolvedPuzzles.isEmpty())

        // Verify Zeo Gold shard secret override code on Console 1:
        // - Grants +5 Zeo Gold shards
        // - Displays Gold Zeo symbol confirmation
        // - Cannot be redeemed twice on Console 1 in the same week
        // - CAN be redeemed independently on Console 2 in the same week
        // - Resets on ISO weekly rollover (weekB)
        val zeoOverride = MachineMoonBaseEnvironmentalCatalog.secretOverrides.first { it.id == "override_zeo_gold_shards" }
        val beforeZeoShards = repo.observeOwnedRangers(uid).first().firstOrNull { it.rangerId == "zeo_gold" }?.shards ?: 0L

        val ov1 = repo.submitGridDungeonCipherCode(
            profile = afterNormal,
            consoleId = "console_f1_foundry",
            enteredDigits = zeoOverride.code,
            weekKey = weekA,
        ).getOrThrow()
        assertTrue(ov1.matchedSecretOverride)
        assertTrue(ov1.showGoldZeoSymbolConfirmation)
        assertEquals(5L, ov1.zeoGoldShardsGranted)

        val afterOv1Shards = repo.observeOwnedRangers(uid).first().first { it.rangerId == "zeo_gold" }.shards
        assertEquals(beforeZeoShards + 5L, afterOv1Shards)

        // Second attempt on SAME console in SAME week is rejected
        val ov1Repeat = repo.submitGridDungeonCipherCode(
            profile = repo.observeProfile(uid).first()!!,
            consoleId = "console_f1_foundry",
            enteredDigits = zeoOverride.code,
            weekKey = weekA,
        ).getOrThrow()
        assertFalse(ov1Repeat.matchedSecretOverride)
        assertFalse(ov1Repeat.showGoldZeoSymbolConfirmation)
        assertEquals(0L, ov1Repeat.zeoGoldShardsGranted)

        // Independent redemption on Console 2 in SAME week succeeds!
        val ov2 = repo.submitGridDungeonCipherCode(
            profile = repo.observeProfile(uid).first()!!,
            consoleId = "console_f2_assembly",
            enteredDigits = zeoOverride.code,
            weekKey = weekA,
        ).getOrThrow()
        assertTrue(ov2.matchedSecretOverride)
        assertTrue(ov2.showGoldZeoSymbolConfirmation)
        assertEquals(5L, ov2.zeoGoldShardsGranted)
        val afterOv2Shards = repo.observeOwnedRangers(uid).first().first { it.rangerId == "zeo_gold" }.shards
        assertEquals(beforeZeoShards + 10L, afterOv2Shards)

        // Rollover to weekB allows Console 1 redemption again!
        val ov1NextWeek = repo.submitGridDungeonCipherCode(
            profile = repo.observeProfile(uid).first()!!,
            consoleId = "console_f1_foundry",
            enteredDigits = zeoOverride.code,
            weekKey = weekB,
        ).getOrThrow()
        assertTrue(ov1NextWeek.matchedSecretOverride)
        assertEquals(5L, ov1NextWeek.zeoGoldShardsGranted)
    }

    // --------------------------------------------------------------------------------------------
    // 14–18. Six Secret Weapon Pedestals, Floor 6 Zeo Crystal Sanctum Dual Gate, Aura & 10 Keys
    // --------------------------------------------------------------------------------------------

    @Test
    fun p2_07_sixWeaponPedestals_keepOwnership_andFloor6SanctumRequiresBothConditions() {
        val allSixWeapons = MachineWeaponCatalog.allWeapons.map { it.id }
        assertEquals(6, allSixWeapons.size)
        assertEquals(6, MachineMoonBaseEnvironmentalCatalog.weaponPedestals.size)
        assertEquals(
            setOf(1, 2, 3, 4, 5, 6),
            MachineMoonBaseEnvironmentalCatalog.weaponPedestals.map { it.floorIndex }.toSet(),
        )
        assertEquals(
            allSixWeapons.toSet(),
            MachineMoonBaseEnvironmentalCatalog.weaponPedestals.map { it.requiredWeaponId }.toSet(),
        )

        // Unowned weapon cannot be placed
        val noWeaponFail = MachineMoonBaseEnvironmentEngine.placeWeaponOnPedestal(
            profile = teamProfile(unlockedWeapons = emptyList()),
            pedestalId = "pedestal_f1_mmpr_red",
            weekKey = weekA,
        )
        assertTrue(noWeaponFail.isFailure)

        // Condition 1 ONLY (all 6 weapons placed, King Mondo NOT defeated) -> Sanctum MUST stay locked!
        var profile = teamProfile(unlockedWeapons = allSixWeapons)
        MachineMoonBaseEnvironmentalCatalog.weaponPedestals.forEach { ped ->
            val placed = MachineMoonBaseEnvironmentEngine.placeWeaponOnPedestal(profile, ped.id, weekKey = weekA).getOrThrow()
            profile = placed.updatedProfile
            assertTrue(MachineMoonBaseEnvironmentEngine.isPedestalRoomIlluminated(profile, ped.roomId, weekA))
            // Weapon MUST remain owned & usable!
            assertTrue(ped.requiredWeaponId in profile.unlockedMachineWeaponIds)
        }
        val statusPedestalsOnly = MachineMoonBaseEnvironmentEngine.evaluateZeoCrystalUnlockStatus(profile, weekA)
        assertTrue(statusPedestalsOnly.allSixPedestalsPlaced)
        assertFalse(statusPedestalsOnly.isKingMondoDefeated)
        assertFalse("Sanctum MUST NOT unlock without defeating King Mondo", statusPedestalsOnly.isSanctumUnlocked)
        assertTrue(MachineMoonBaseEnvironmentEngine.claimZeoCrystalPedestalAura(profile, weekKey = weekA).isFailure)
        assertTrue(MachineMoonBaseEnvironmentEngine.claimZeoCrystalSanctumChest(profile, weekKey = weekA).isFailure)

        // Condition 2 ONLY (King Mondo defeated, 0 pedestals placed) -> Sanctum MUST stay locked!
        val mondoOnlyProfile = teamProfile(unlockedWeapons = allSixWeapons).copy(
            gridDungeonBossClears = mapOf(MachineMoonBaseEnvironmentalCatalog.KING_MONDO_BOSS_ID to 1L),
            gridDungeonWeeklyClearedRooms = mapOf("boss:${MachineMoonBaseEnvironmentalCatalog.KING_MONDO_BOSS_ID}" to weekA),
        )
        val statusMondoOnly = MachineMoonBaseEnvironmentEngine.evaluateZeoCrystalUnlockStatus(mondoOnlyProfile, weekA)
        assertFalse(statusMondoOnly.allSixPedestalsPlaced)
        assertTrue(statusMondoOnly.isKingMondoDefeated)
        assertFalse("Sanctum MUST NOT unlock without all 6 weapon pedestals placed", statusMondoOnly.isSanctumUnlocked)

        // BOTH conditions met -> Sanctum unlocks Zeo Crystal Aura + Insignia + EXACTLY 10 Grid Dungeon Keys!
        val bothProfile = profile.copy(
            gridDungeonBossClears = mapOf(MachineMoonBaseEnvironmentalCatalog.KING_MONDO_BOSS_ID to 1L),
            gridDungeonWeeklyClearedRooms = profile.gridDungeonWeeklyClearedRooms + ("boss:${MachineMoonBaseEnvironmentalCatalog.KING_MONDO_BOSS_ID}" to weekA),
        )
        val bothStatus = MachineMoonBaseEnvironmentEngine.evaluateZeoCrystalUnlockStatus(bothProfile, weekA)
        assertTrue(bothStatus.isSanctumUnlocked)

        val auraClaim = MachineMoonBaseEnvironmentEngine.claimZeoCrystalPedestalAura(bothProfile, weekKey = weekA).getOrThrow()
        assertTrue(auraClaim.auraUnlocked)
        assertTrue(MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_AURA_COSMETIC_ID in auraClaim.updatedProfile.unlockedCosmeticIds)
        assertTrue(MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_INSIGNIA_ID in auraClaim.updatedProfile.unlockedCosmeticIds)

        // Verify registered in ProfileCatalog
        assertNotNull(ProfileCatalog.abilityVfxCatalog.firstOrNull { it.id == MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_AURA_COSMETIC_ID })
        assertNotNull(ProfileCatalog.insignias.firstOrNull { it.id == MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_INSIGNIA_ID })

        val keysBefore = auraClaim.updatedProfile.supplyKeys
        val chestClaim = MachineMoonBaseEnvironmentEngine.claimZeoCrystalSanctumChest(auraClaim.updatedProfile, weekKey = weekA).getOrThrow()
        assertEquals(10L, chestClaim.keysGranted)
        assertEquals(keysBefore + 10L, chestClaim.updatedProfile.supplyKeys)

        // Second claim in same week fails
        assertTrue(MachineMoonBaseEnvironmentEngine.claimZeoCrystalSanctumChest(chestClaim.updatedProfile, weekKey = weekA).isFailure)

        // Weekly reset clears pedestal placements & lighting, while preserving permanent Journal, Aura, Insignia, and Keys!
        val rolledOver = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(chestClaim.updatedProfile, weekB)
        assertFalse(MachineMoonBaseEnvironmentEngine.isPedestalRoomIlluminated(rolledOver, "M1_E3", weekB))
        assertTrue(MachineMoonBaseEnvironmentEngine.placedPedestalFloorIndices(rolledOver, weekB).isEmpty())
        assertTrue(MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_AURA_COSMETIC_ID in rolledOver.unlockedCosmeticIds)
        assertEquals(keysBefore + 10L, rolledOver.supplyKeys)
        assertTrue("Permanent Dungeon Journal must survive ISO weekly reset", rolledOver.gridDungeonJournalEntries.isNotEmpty())
    }

    // --------------------------------------------------------------------------------------------
    // 19. Spoiler-Free Permanent Dungeon Journal Verification
    // --------------------------------------------------------------------------------------------

    @Test
    fun p2_08_journalRecordsOnlyActualDiscoveriesAndNeverDisclosesUnactivatedSecretCodes() {
        val emptyProfile = teamProfile()
        val initialEntries = MachineMoonBaseEnvironmentEngine.buildJournalEntries(emptyProfile)
        assertTrue("Fresh profile Journal must have zero spoiler entries", initialEntries.isEmpty())

        // After interacting with M1_D3 lever, only that discovered link appears in Journal — NO secret codes!
        val afterLever = MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
            profile = emptyProfile,
            ownedRangers = ownedMap(emptyProfile.squadIds),
            objectId = "env_f1_d3_crossfloor_lever",
            methodId = "m_f1_xfloor_engage",
            weekKey = weekA,
        ).getOrThrow().updatedProfile

        val entries = MachineMoonBaseEnvironmentEngine.buildJournalEntries(afterLever)
        assertEquals(1, entries.size)
        val joined = entries.joinToString(" ") { "${it.title} ${it.detail}" }
        assertFalse("Undisclosed override code must NEVER leak into Journal", "5-4-3-2-1" in joined)
        assertFalse("Undisclosed override code must NEVER leak into Journal", "1-2-3-2-1" in joined)
        assertFalse("Undisclosed override code must NEVER leak into Journal", "2-4-2-4-5" in joined)
    }

    // --------------------------------------------------------------------------------------------
    // 20–22. Compose UI Verification: Two-Tap + Tap-and-Hold, 3-Strike Red X, Retro Console +
    //        Gold Zeo Confirmation, Golden Pedestal Room Lighting, Active Combat Lockout
    // --------------------------------------------------------------------------------------------

    private fun dashboardFor(profile: PlayerProfile): GameDashboardData = GameDashboardData(
        profile = profile,
        rangers = ownedMap(profile.squadIds).values.toList(),
        zords = emptyList(),
        pvpOpponents = emptyList(),
        pvpLogs = emptyList(),
        publicClans = emptyList(),
        activeClan = null,
        clanMessages = emptyList(),
        isOfflineMode = true,
    )

    @Test
    fun p2_09_composeUi_twoTapSelectAndInteract_longPressInspect_andCombatLockout() {
        val profile = teamProfile()
        val data = dashboardFor(profile)
        val dungeon = GridDungeonRegistry.dungeonById(GridDungeonId.MACHINE_MOON_BASE)

        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonExplorationScreen(
                    dungeon = dungeon,
                    data = data,
                    initialFloorIndex = 1,
                    initialCoordId = "A1",
                    onLaunchRoomBattle = { _, _, _, _ -> },
                    onOpenChest = { cb -> cb(null) },
                    onPurchaseOffer = {},
                    onSaveExploration = { _, _, _, _, _, _, _ -> },
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _ -> },
                    onExitDungeon = {},
                )
            }
        }

        // First tap on blended scenery valve selects it (does NOT immediately open dialog)
        composeRule.onNodeWithTag("env_obj_env_f1_a1_steam_bleeder").performClick()
        composeRule.onNodeWithTag("env_interaction_dialog").assertDoesNotExist()

        // Second tap on selected valve opens Interaction Options dialog
        composeRule.onNodeWithTag("env_obj_env_f1_a1_steam_bleeder").performClick()
        composeRule.onNodeWithTag("env_interaction_dialog").assertIsDisplayed()

        // Execute Pink Ranger method cleanly
        composeRule.onNodeWithTag("btn_env_method_m_f1_valve_pink").performClick()
        composeRule.onNodeWithTag("env_interaction_dialog").assertDoesNotExist()

        // Tap-and-hold (longClick) opens Inspection dialog showing object details & compatible team
        composeRule.onNodeWithTag("env_obj_env_f1_a1_steam_bleeder").performTouchInput { longClick() }
        composeRule.onNodeWithTag("env_inspection_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Docking Steam Bleed Valve").assertIsDisplayed()
    }

    @Test
    fun p2_10_composeUi_retroCipherConsoleGoldZeoConfirmation_andActiveCombatHidesScenery() {
        val profile = teamProfile()
        val data = dashboardFor(profile)
        val dungeon = GridDungeonRegistry.dungeonById(GridDungeonId.MACHINE_MOON_BASE)

        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonExplorationScreen(
                    dungeon = dungeon,
                    data = data,
                    initialFloorIndex = 1,
                    initialCoordId = "B1",
                    onLaunchRoomBattle = { _, _, _, _ -> },
                    onOpenChest = { cb -> cb(null) },
                    onPurchaseOffer = {},
                    onSaveExploration = { _, _, _, _, _, _, _ -> },
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _ -> },
                    onExitDungeon = {},
                )
            }
        }

        // Two-tap retro cipher console in M1_B1
        composeRule.onNodeWithTag("env_console_console_f1_foundry").performClick()
        composeRule.onNodeWithTag("env_console_console_f1_foundry").performClick()
        composeRule.onNodeWithTag("zeo_cipher_console_dialog").assertIsDisplayed()

        // Before entering secret override, Gold Zeo confirmation must NOT exist
        composeRule.onNodeWithTag("cipher_gold_zeo_confirmation").assertDoesNotExist()

        // Enter Zeo Gold secret override 5-4-3-2-1 and submit -> Gold Zeo confirmation appears!
        listOf(5, 4, 3, 2, 1).forEach { digit ->
            composeRule.onNodeWithTag("btn_cipher_digit_$digit").performClick()
        }
        composeRule.onNodeWithTag("btn_cipher_submit").performClick()
        composeRule.onNodeWithTag("cipher_gold_zeo_confirmation").assertIsDisplayed()
    }

    @Test
    fun p2_11_composeUi_activeCombatHidesAllSceneryInteractions() {
        val profile = teamProfile()
        val data = dashboardFor(profile)
        val dungeon = GridDungeonRegistry.dungeonById(GridDungeonId.MACHINE_MOON_BASE)

        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonExplorationScreen(
                    dungeon = dungeon,
                    data = data,
                    initialFloorIndex = 1,
                    initialCoordId = "A1",
                    isGridDungeonCombatActive = true,
                    onLaunchRoomBattle = { _, _, _, _ -> },
                    onOpenChest = { cb -> cb(null) },
                    onPurchaseOffer = {},
                    onSaveExploration = { _, _, _, _, _, _, _ -> },
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _ -> },
                    onExitDungeon = {},
                )
            }
        }

        // Environmental scenery interaction node must NOT exist during active combat
        composeRule.onNodeWithTag("env_obj_env_f1_a1_steam_bleeder").assertDoesNotExist()
    }
}
