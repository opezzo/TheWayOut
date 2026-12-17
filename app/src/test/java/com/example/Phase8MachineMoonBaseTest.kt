package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.combat.MachineMoonBasePhase5BossEngine
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.DungeonEnvObjectKind
import com.example.model.GridDungeonCatalog
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.GridDungeonId
import com.example.model.GridDungeonProgressionEngine
import com.example.model.GridDungeonRewardBundle
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.MachineMoonBaseTriumphCatalog
import com.example.model.MachineMoonBaseTriumphStatus
import com.example.model.PlayerProfile
import com.example.model.SecretHunterRewardChoice
import com.example.ui.hd2d.anim.HdEnemyAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdSpriteAtlasStore
import com.example.ui.screens.GridDungeonsScreen
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.CombatViewModel
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class Phase8MachineMoonBaseTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        HdSpriteAtlasStore.clear()
        Dispatchers.resetMain()
    }

    private fun freshOfflineRepo(): OfflineGameRepository = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        repo
    }

    private fun buildDashboardData(
        profileTransform: (PlayerProfile) -> PlayerProfile = { it },
    ): GameDashboardData = runBlocking {
        val repo = freshOfflineRepo()
        val base = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        GameDashboardData(
            profile = profileTransform(base),
            rangers = rangers,
            zords = zords,
            pvpOpponents = emptyList(),
            pvpLogs = emptyList(),
            publicClans = emptyList(),
            activeClan = null,
            clanMessages = emptyList(),
            isOfflineMode = true,
        )
    }

    @Test
    fun p8_1_challengeModeBaseline_scaling_sixBosses_giantMondoHp_andDuplicateClaimProtection() {
        // 15,000 PR baseline, +25% reward pool, max 3 modifiers, 6 Machine Moon Base bosses
        assertEquals(15_000, GridDungeonChallengeCatalog.CHALLENGE_BASELINE_POWER)
        assertEquals(0.25f, GridDungeonChallengeCatalog.CHALLENGE_REWARD_POOL_BONUS_PCT, 0.0001f)
        assertEquals(3, GridDungeonChallengeCatalog.MAX_SELECTED_MODIFIERS)
        assertEquals(6, GridDungeonChallengeCatalog.modifiersForDungeon(GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID).size)
        assertEquals(6, GridDungeonCatalog.bosses.size)

        // Giant King Mondo Challenge base HP before modifiers = 9,500, and buildChallengeMission is idempotent (no double-scaling)
        assertEquals(9_500, MachineMoonBasePhase5BossEngine.GIANT_KING_MONDO_BASE_HP)
        val mondoMission = MachineMoonBaseFloorCatalog.floor6.roomAt("B2")!!.mission!!
        val scaledMondoNoMods = GridDungeonChallengeCatalog.buildChallengeMission(
            baseMission = mondoMission,
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            floorNumber = 6,
            isBoss = true,
            selectedModifierIds = emptyList(),
        )
        assertTrue((scaledMondoNoMods.giantBoss?.hp ?: 0) >= 9_500)
        val doubleScaled = GridDungeonChallengeCatalog.buildChallengeMission(
            baseMission = scaledMondoNoMods,
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            floorNumber = 6,
            isBoss = true,
            selectedModifierIds = emptyList(),
        )
        assertEquals("Challenge mission must not double-scale", scaledMondoNoMods.giantBoss?.hp, doubleScaled.giantBoss?.hp)

        // Non-boss Challenge room rewards derive from Normal room reward + 25% Challenge bonus, no duplicate claim
        val week = "2026-W50"
        val room = MachineMoonBaseFloorCatalog.floor1.roomAt("B1")!!
        val normalReward = GridDungeonProgressionEngine.normalRoomRewardFor(room)
        val baseBundle = GridDungeonRewardBundle(
            sourceTitle = "Challenge Sector 1 (${room.id})",
            gridDungeonCreditsEarned = normalReward.gridCredits,
            powerCoinsEarned = normalReward.powerCoins,
            zordCrystalsEarned = normalReward.droppedZordShards,
            bonusMaterialsEarned = normalReward.bonusMaterials,
            bonusSuperChargedCrystals = normalReward.morphinCrystals,
        )
        val scaledNoMods = GridDungeonChallengeCatalog.scaleChallengeRewardBundle(
            base = baseBundle,
            isChallengeMode = true,
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            selectedModifierIds = emptyList(),
        )
        assertEquals(
            GridDungeonChallengeCatalog.scaleChallengeRewardAmount(normalReward.gridCredits, true),
            scaledNoMods.gridDungeonCreditsEarned,
        )

        val baseProfile = PlayerProfile(gridDungeonWeekKey = week, gridDungeonCredits = 100L)
        val firstClear = GridDungeonProgressionEngine.computeChallengeClearMutation(
            profile = baseProfile,
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            bossId = room.id,
            selectedModifierIds = emptyList(),
            rewards = scaledNoMods,
            droppedChallengeWeaponId = null,
            weekKey = week,
        ).getOrThrow().first
        assertEquals(100L + scaledNoMods.gridDungeonCreditsEarned, firstClear.gridDungeonCredits)

        // Re-claiming same non-boss room in Challenge Mode same week must fail (zero duplicate rewards)
        val duplicateClaim = GridDungeonProgressionEngine.computeChallengeClearMutation(
            profile = firstClear,
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            bossId = room.id,
            selectedModifierIds = emptyList(),
            rewards = scaledNoMods,
            droppedChallengeWeaponId = null,
            weekKey = week,
        )
        assertTrue("Duplicate non-boss Challenge room claim must be rejected", duplicateClaim.isFailure)

        // Invalid/non-existent Challenge room ID must be rejected
        val invalidTarget = GridDungeonProgressionEngine.computeChallengeClearMutation(
            profile = baseProfile,
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            bossId = "M99_FAKE_ROOM",
            selectedModifierIds = emptyList(),
            rewards = scaledNoMods,
            droppedChallengeWeaponId = null,
            weekKey = week,
        )
        assertTrue("Invalid Challenge room/boss target must fail", invalidTarget.isFailure)

        // Duplicate modifiers are deduplicated and capped at 3
        val allModIds = GridDungeonChallengeCatalog.modifiersForDungeon(GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID).map { it.id }
        val sanitized = GridDungeonChallengeCatalog.sanitizeSelectedModifiers(
            GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            listOf(allModIds[0], allModIds[0], allModIds[1], allModIds[2], allModIds[3], "invalid_mod"),
        )
        assertEquals(listOf(allModIds[0], allModIds[1], allModIds[2]), sanitized)
    }

    @Test
    fun p8_2_fourWeeklyTriumphs_exactPayouts_statusLifecycle_andCombatOnlyUnlocks() = runBlocking {
        val week = "2026-W50"
        val nextWeek = "2026-W51"
        val repo = freshOfflineRepo()
        val initial = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Entering M4_E4 or M6_E2 without winning combat must NOT unlock Triumphs
        repo.saveGridDungeonExploration(
            profile = initial,
            exploredRoomIds = listOf("M2_D2", "M3_D2", "M4_E4", "M6_E2"),
            solvedPuzzleIds = emptyList(),
            weekKey = week,
        ).getOrThrow()
        val afterExploreOnly = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        MachineMoonBaseTriumphCatalog.triumphs.forEach { t ->
            assertEquals(
                MachineMoonBaseTriumphStatus.UNDISCOVERED,
                GridDungeonProgressionEngine.triumphStatus(afterExploreOnly, t.id, week),
            )
            assertTrue(
                "Undiscovered triumph ${t.id} must not be claimable",
                repo.claimMachineMoonBaseTriumph(afterExploreOnly, t.id, week).isFailure,
            )
        }

        // Verify exact approved credit rewards for all 4 mechanic Triumphs
        val expectedCredits = mapOf(
            MachineMoonBaseTriumphCatalog.TRIUMPH_SPROCKET_BOMB_REDIRECT to 15L,
            MachineMoonBaseTriumphCatalog.TRIUMPH_ARCHERINA_PRISM_BREAK to 20L,
            MachineMoonBaseTriumphCatalog.TRIUMPH_M4_E4_SUDDEN_DEATH to 25L,
            MachineMoonBaseTriumphCatalog.TRIUMPH_M6_E2_APEX_REACTOR to 40L,
        )
        assertEquals(4, MachineMoonBaseTriumphCatalog.triumphs.size)

        // Simulate genuine combat completion of all 4 Triumphs
        repo.saveGridDungeonExploration(
            profile = afterExploreOnly,
            exploredRoomIds = listOf("M2_D2", "M3_D2", "M4_E4", "M6_E2"),
            solvedPuzzleIds = emptyList(),
            weeklyClearedRoomIds = listOf("M2_D2", "M3_D2", "M4_E4", "M6_E2"),
            completedTriumphIds = expectedCredits.keys.toList(),
            weekKey = week,
        ).getOrThrow()

        var live = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        var runningCredits = live.gridDungeonCredits
        expectedCredits.forEach { (triumphId, payout) ->
            assertEquals(
                MachineMoonBaseTriumphStatus.COMPLETED,
                GridDungeonProgressionEngine.triumphStatus(live, triumphId, week),
            )
            repo.claimMachineMoonBaseTriumph(live, triumphId, week).getOrThrow()
            live = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
            runningCredits += payout
            assertEquals("Exact credit payout mismatch for $triumphId", runningCredits, live.gridDungeonCredits)
            assertEquals(
                MachineMoonBaseTriumphStatus.CLAIMED,
                GridDungeonProgressionEngine.triumphStatus(live, triumphId, week),
            )
            // Duplicate claim same week must fail
            assertTrue(
                "Duplicate claim for $triumphId must fail",
                repo.claimMachineMoonBaseTriumph(live, triumphId, week).isFailure,
            )
        }

        // Next ISO week resets Triumph statuses back to UNDISCOVERED
        MachineMoonBaseTriumphCatalog.triumphs.forEach { t ->
            assertEquals(
                MachineMoonBaseTriumphStatus.UNDISCOVERED,
                GridDungeonProgressionEngine.triumphStatus(live, t.id, nextWeek),
            )
        }
    }

    @Test
    fun p8_3_combatTriumphTriggers_sprocketBombRedirect_and_archerinaPrismRefract() {
        val data = buildDashboardData()

        // 1) M2_D2 Sprocket Bomb Redirect switch triggers objective completion & exposes Sprocket
        val m2d2 = MachineMoonBaseFloorCatalog.floor2.roomAt("D2")!!
        val combatVm = CombatViewModel()
        combatVm.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 2,
            roomId = m2d2.id,
            bossId = m2d2.bossDef?.id,
            mission = m2d2.mission!!,
            isFirstWeeklyClear = true,
            profile = data.profile,
            ownedRangers = data.rangers,
            ownedZords = data.zords,
            roomCoordLabel = m2d2.coordLabel,
            backdropResId = m2d2.backdropResId,
            backdropTintHex = m2d2.backdropTintHex,
            envObjects = m2d2.environmentalObjects,
        )
        val sprocketSwitch = combatVm.battleState.value!!.dungeonEnvObjects.firstOrNull {
            it.kind == DungeonEnvObjectKind.ENV_SWITCH && it.actionId == "SPROCKET_BOMB_REDIRECT"
        }
        assertNotNull("M2_D2 must expose SPROCKET_BOMB_REDIRECT env switch", sprocketSwitch)
        combatVm.selectDungeonEnvObject(sprocketSwitch!!.id)
        combatVm.performRangerMove(0)
        val afterSprocketSwitch = combatVm.battleState.value!!
        assertTrue(
            "Sprocket Bomb Redirect switch must complete M2_D2 objective",
            afterSprocketSwitch.roomObjective?.isCompleted == true,
        )
        assertTrue(
            "Sprocket Bomb Redirect must expose Sprocket or enemies",
            afterSprocketSwitch.enemies.any { it.isExposed },
        )

        // 2) M3_D2 Archerina Prism Refract switch shatters Prism veil and staggers/exposes Archerina
        val m3d2 = MachineMoonBaseFloorCatalog.floor3.roomAt("D2")!!
        val combatVm3 = CombatViewModel()
        combatVm3.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 3,
            roomId = m3d2.id,
            bossId = m3d2.bossDef?.id,
            mission = m3d2.mission!!,
            isFirstWeeklyClear = true,
            profile = data.profile,
            ownedRangers = data.rangers,
            ownedZords = data.zords,
            roomCoordLabel = m3d2.coordLabel,
            backdropResId = m3d2.backdropResId,
            backdropTintHex = m3d2.backdropTintHex,
            envObjects = m3d2.environmentalObjects,
        )
        val prismSwitch = combatVm3.battleState.value!!.dungeonEnvObjects.firstOrNull {
            it.kind == DungeonEnvObjectKind.ENV_SWITCH && it.actionId == "PRISM_REFRACT"
        }
        assertNotNull("M3_D2 must expose PRISM_REFRACT env switch", prismSwitch)
        combatVm3.selectDungeonEnvObject(prismSwitch!!.id)
        combatVm3.performRangerMove(0)
        val afterPrism = combatVm3.battleState.value!!
        assertTrue(
            "PRISM_REFRACT must expose & stagger Archerina",
            afterPrism.enemies.any { it.isExposed && it.isStaggered },
        )
    }

    @Test
    fun p8_4_secretHunter13of13_playerChoice_permanentSecrets_andWeeklyReset() = runBlocking {
        val all13Secrets = GridDungeonProgressionEngine.allConcealedSecretRoomIds().toList()
        assertEquals(13, all13Secrets.size)

        val week1 = "2026-W50"
        val week2 = "2026-W51"
        val repo = freshOfflineRepo()
        val startProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Discovering only 12/13 must NOT allow Secret Hunter claim
        repo.saveGridDungeonExploration(
            profile = startProfile,
            exploredRoomIds = all13Secrets.take(12),
            solvedPuzzleIds = emptyList(),
            unlockedSecretRoomIds = all13Secrets.take(12),
            weekKey = week1,
        ).getOrThrow()
        val with12 = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(12, GridDungeonProgressionEngine.secretHunterProgress(with12, week1).discoveredCount)
        assertTrue(repo.claimSecretHunterReward(with12, SecretHunterRewardChoice.SUPPLY_CHEST_KEY, week1).isFailure)

        // Discovering 13th secret unlocks Secret Hunter weekly choice
        repo.discoverGridDungeonSecret(with12, all13Secrets.last(), week1).getOrThrow()
        val with13 = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val progress13 = GridDungeonProgressionEngine.secretHunterProgress(with13, week1)
        assertEquals(13, progress13.discoveredCount)
        assertEquals(MachineMoonBaseTriumphStatus.COMPLETED, progress13.status)

        // Week 1 choice: +1 Machine Moon Base Supply Chest Key (must NOT modify global supplyKeys)
        val globalKeysBefore = with13.supplyKeys
        val mmbKeysBefore = com.example.model.DungeonSupplyChestEngine.keyBalanceForDungeon(
            with13,
            com.example.model.DungeonSupplyChestCatalog.MACHINE_MOON_BASE_DUNGEON_ID,
        )
        val creditsBefore = with13.gridDungeonCredits
        repo.claimSecretHunterReward(with13, SecretHunterRewardChoice.SUPPLY_CHEST_KEY, week1).getOrThrow()
        val afterKeyClaim = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(globalKeysBefore, afterKeyClaim.supplyKeys)
        assertEquals(
            mmbKeysBefore + 1L,
            com.example.model.DungeonSupplyChestEngine.keyBalanceForDungeon(
                afterKeyClaim,
                com.example.model.DungeonSupplyChestCatalog.MACHINE_MOON_BASE_DUNGEON_ID,
            ),
        )
        assertEquals(creditsBefore, afterKeyClaim.gridDungeonCredits)
        assertEquals(
            MachineMoonBaseTriumphStatus.CLAIMED,
            GridDungeonProgressionEngine.secretHunterProgress(afterKeyClaim, week1).status,
        )
        // Cannot claim again (not even the other choice) in the same week
        assertTrue(repo.claimSecretHunterReward(afterKeyClaim, SecretHunterRewardChoice.GRID_CREDITS_60, week1).isFailure)

        // Week 2: Permanent 13/13 secrets are preserved, and weekly claim resets — choose +60 Grid Credits
        val week2Progress = GridDungeonProgressionEngine.secretHunterProgress(afterKeyClaim, week2)
        assertEquals(13, week2Progress.discoveredCount)
        assertEquals(MachineMoonBaseTriumphStatus.COMPLETED, week2Progress.status)
        repo.claimSecretHunterReward(afterKeyClaim, SecretHunterRewardChoice.GRID_CREDITS_60, week2).getOrThrow()
        val afterWeek2Claim = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(creditsBefore + 60L, afterWeek2Claim.gridDungeonCredits)
        assertEquals(13, afterWeek2Claim.gridDungeonDiscoveredSecrets.size)
    }

    @Test
    fun p8_5_challengeModifierMastery3of6_distinctTracking_noDuplicateCounting_andWeeklyClaim() = runBlocking {
        val week = "2026-W50"
        val nextWeek = "2026-W51"
        val mods = GridDungeonChallengeCatalog.modifiersForDungeon(GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID)
        assertEquals(6, mods.size)
        val repo = freshOfflineRepo()
        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val dummyBundle = GridDungeonRewardBundle(
            sourceTitle = "Challenge King Mondo",
            gridDungeonCreditsEarned = 150L,
            powerCoinsEarned = 2_500L,
            zordCrystalsEarned = emptyMap(),
        )

        // Non-final boss (Klank & Orbus) Challenge clears with 3 modifiers must NOT count toward Modifier Mastery
        repo.recordGridDungeonChallengeClear(
            profile = profile,
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            bossId = "boss_machine_klank_orbus",
            selectedModifierIds = listOf(mods[0].id, mods[1].id, mods[2].id),
            rewards = dummyBundle,
            weekKey = week,
        ).getOrThrow()
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(0, GridDungeonProgressionEngine.challengeModifierMasteryState(profile, week).completedCount)

        // Repeating the SAME modifier 3 times on Final Boss King Mondo must stay at 1/3 distinct
        repeat(3) {
            repo.recordGridDungeonChallengeClear(
                profile = profile,
                dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
                bossId = GridDungeonProgressionEngine.KING_MONDO_BOSS_ID,
                selectedModifierIds = listOf(mods[0].id),
                rewards = dummyBundle,
                weekKey = week,
            ).getOrThrow()
            profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        }
        val afterRepeatSame = GridDungeonProgressionEngine.challengeModifierMasteryState(profile, week)
        assertEquals(1, afterRepeatSame.completedCount)
        assertEquals(MachineMoonBaseTriumphStatus.UNDISCOVERED, afterRepeatSame.status)
        assertTrue(repo.claimChallengeModifierMastery(profile, week).isFailure)

        // Clearing King Mondo with 2 additional distinct modifiers brings distinct count to 3/6 -> COMPLETED
        repo.recordGridDungeonChallengeClear(
            profile = profile,
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            bossId = GridDungeonProgressionEngine.KING_MONDO_BOSS_ID,
            selectedModifierIds = listOf(mods[1].id, mods[2].id),
            rewards = dummyBundle,
            weekKey = week,
        ).getOrThrow()
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val readyMastery = GridDungeonProgressionEngine.challengeModifierMasteryState(profile, week)
        assertEquals(3, readyMastery.completedCount)
        assertEquals(MachineMoonBaseTriumphStatus.COMPLETED, readyMastery.status)

        // Claiming Challenge Modifier Mastery awards +75 Grid Credits + Apex Sovereign cosmetics once per week
        val creditsBefore = profile.gridDungeonCredits
        repo.claimChallengeModifierMastery(profile, week).getOrThrow()
        val afterMasteryClaim = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(creditsBefore + MachineMoonBaseTriumphCatalog.MODIFIER_MASTERY_CREDITS_REWARD, afterMasteryClaim.gridDungeonCredits)
        assertTrue(GridDungeonChallengeCatalog.TITLE_MACHINE_SOVEREIGN in afterMasteryClaim.unlockedCosmeticIds)
        assertEquals(
            MachineMoonBaseTriumphStatus.CLAIMED,
            GridDungeonProgressionEngine.challengeModifierMasteryState(afterMasteryClaim, week).status,
        )
        assertTrue("Duplicate Mastery claim in same week must fail", repo.claimChallengeModifierMastery(afterMasteryClaim, week).isFailure)

        // Next ISO week resets distinct weekly modifier progress to 0/3 while preserving permanent cosmetics
        val nextWeekMastery = GridDungeonProgressionEngine.challengeModifierMasteryState(afterMasteryClaim, nextWeek)
        assertEquals(0, nextWeekMastery.completedCount)
        assertTrue(GridDungeonChallengeCatalog.TITLE_MACHINE_SOVEREIGN in afterMasteryClaim.unlockedCosmeticIds)
    }

    @Test
    fun p8_6_redesignedBladeScreen_posterDominance_consolidatedHub_andChallengeModifiersModal() {
        val week = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey()
        val data = buildDashboardData { p ->
            p.copy(
                gridDungeonWeekKey = week,
                gridDungeonCredits = 320L,
                gridDungeonWeeklyClearedRooms = mapOf(
                    "${MachineMoonBaseTriumphCatalog.KEY_PREFIX_TRIUMPH_DONE}${MachineMoonBaseTriumphCatalog.TRIUMPH_M4_E4_SUDDEN_DEATH}" to week,
                ),
            )
        }
        var enteredChallenge = false
        var enteredMods = emptyList<String>()

        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonsScreen(
                    data = data,
                    onEnterDungeon = { _, _, _, isChallenge, mods ->
                        enteredChallenge = isChallenge
                        enteredMods = mods
                    },
                    onOpenChest = {},
                    onPurchaseOffer = {},
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _ -> },
                )
            }
        }
        composeRule.waitForIdle()

        // 1. Poster dominates screen & bulky overlays (Lore/HQ + 3 separate utility buttons) are removed from Blade
        val screenBounds = composeRule.onNodeWithTag("grid_dungeons_screen").getUnclippedBoundsInRoot()
        val posterBounds = composeRule.onNodeWithTag("grid_dungeon_poster_MACHINE_MOON_BASE").getUnclippedBoundsInRoot()
        val posterHeightRatio = (posterBounds.bottom - posterBounds.top) / (screenBounds.bottom - screenBounds.top)
        assertTrue("Movie poster should occupy a prominent share of the Blade screen (was $posterHeightRatio)", posterHeightRatio >= 0.50f)

        composeRule.onNodeWithText("HEADQUARTERS:", substring = true).assertDoesNotExist()
        composeRule.onNodeWithTag("btn_open_weekly_progress").assertDoesNotExist()
        composeRule.onNodeWithTag("btn_open_weapons_items").assertDoesNotExist()
        composeRule.onNodeWithTag("btn_open_grid_shop").assertDoesNotExist()

        // 2. Consolidated Dungeon Hub button + claimable reward dot + Enter Dungeon CTA present
        composeRule.onNodeWithTag("btn_open_dungeon_hub").assertIsDisplayed()
        composeRule.onNodeWithTag("dungeon_hub_claimable_dot", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("btn_enter_dungeon_MACHINE_MOON_BASE").assertIsDisplayed()

        // 3. Open Dungeon Hub and verify Progress (Triumphs/Secret Hunter/Modifier Mastery), Armory, and Shop tabs
        composeRule.onNodeWithTag("btn_open_dungeon_hub").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("grid_dungeon_hub_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("mmb_triumphs_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_claim_triumph_${MachineMoonBaseTriumphCatalog.TRIUMPH_M4_E4_SUDDEN_DEATH}").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("dungeon_hub_tab_weapons").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dungeon_hub_tab_shop").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_close_dungeon_hub_modal").performClick()
        composeRule.waitForIdle()

        // 4. Switch to Challenge Mode, open compact Modifiers dialog, select 1 modifier, and launch Challenge run
        composeRule.onNodeWithTag("grid_dungeon_mode_dropdown").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("grid_dungeon_mode_option_challenge").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_open_challenge_modifiers").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        val firstModId = GridDungeonChallengeCatalog.modifiersForDungeon(GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID).first().id
        composeRule.onNodeWithTag("mmb_challenge_mod_$firstModId").performClick()
        composeRule.onNodeWithTag("btn_close_challenge_modifiers_modal").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_enter_dungeon_MACHINE_MOON_BASE").performClick()
        composeRule.waitForIdle()

        assertTrue(enteredChallenge)
        assertEquals(listOf(firstModId), enteredMods)
    }

    @Test
    fun p8_7_atlasStore_repeatedEncounterPreloadAndDisposal_remainsMemoryBounded() {
        val context = RuntimeEnvironment.getApplication()
        HdSpriteAtlasStore.clear()
        HdSpriteAtlasStore.init(context)

        val pkgMondo = HdSpriteAnimationRegistry.resolveEnemyPackage(enemyId = "boss_king_mondo", enemyName = "King Mondo")
        val pkgSprocket = HdSpriteAnimationRegistry.resolveEnemyPackage(enemyId = "boss_prince_sprocket", enemyName = "Prince Sprocket")
        assertNotNull(pkgMondo)
        assertNotNull(pkgSprocket)

        val stateKeys = listOf(
            HdEnemyAnimState.IDLE.stateKey,
            HdEnemyAnimState.BASIC_ATTACK.stateKey,
            HdEnemyAnimState.HIT_REACTION.stateKey,
        )
        repeat(3) {
            HdSpriteAtlasStore.preloadSequences(pkgMondo!!, stateKeys)
            HdSpriteAtlasStore.preloadSequences(pkgSprocket!!, stateKeys)
            val midTelemetry = HdSpriteAtlasStore.telemetry()
            assertTrue(midTelemetry.residentBytes <= HdSpriteAtlasStore.MAX_CACHE_BYTES.toLong())
            HdSpriteAtlasStore.releasePackages(listOf(pkgMondo, pkgSprocket))
            val afterRelease = HdSpriteAtlasStore.telemetry()
            assertEquals("Atlases should be released after encounter disposal", 0, afterRelease.loadedAtlasCount)
            assertEquals(0L, afterRelease.residentBytes)
        }
    }
}
