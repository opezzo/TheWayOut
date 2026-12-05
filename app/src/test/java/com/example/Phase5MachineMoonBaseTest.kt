package com.example

import com.example.combat.BossEncounterPhase
import com.example.combat.MachineBossEncounterId
import com.example.combat.MachineMoonBasePhase5BossEngine
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
@OptIn(ExperimentalCoroutinesApi::class)
class Phase5MachineMoonBaseTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun p5_1_klankAndOrbusEncounterPhases() {
        var state = MachineMoonBasePhase5BossEngine.resolveBossEncounterInit("boss_klank_orbus", 1)
        assertEquals(MachineBossEncounterId.KLANK_ORBUS, state.encounterId)
        assertEquals(BossEncounterPhase.PHASE_1_INITIAL, state.currentPhase)

        state = MachineMoonBasePhase5BossEngine.evaluatePhaseTransition(state, 0.45f, false)
        assertEquals(BossEncounterPhase.PHASE_2_ESCALATION, state.currentPhase)
        assertTrue("Orbus should be enlarged in phase 2", state.isEnlarged)
    }

    @Test
    fun p5_2_princeSprocketShieldAndEnvironmentalCounterplay() {
        var state = MachineMoonBasePhase5BossEngine.resolveBossEncounterInit("boss_prince_sprocket", 2)
        assertEquals(MachineBossEncounterId.SPROCKET, state.encounterId)
        assertTrue("Sprocket should start with shield active", state.isShieldActive)

        state = MachineMoonBasePhase5BossEngine.evaluatePhaseTransition(state, 0.8f, true)
        assertEquals(BossEncounterPhase.VULNERABILITY_WINDOW, state.currentPhase)
        assertFalse("Shield should be disabled during vulnerability window", state.isShieldActive)
    }

    @Test
    fun p5_3_princessArcherinaPrismVeilCounterplay() {
        var state = MachineMoonBasePhase5BossEngine.resolveBossEncounterInit("boss_princess_archerina", 3)
        assertEquals(MachineBossEncounterId.ARCHERINA, state.encounterId)
        assertTrue("Archerina should start with Prism Veil active", state.activeVeilActive)

        state = MachineMoonBasePhase5BossEngine.evaluatePhaseTransition(state, 0.7f, true)
        assertEquals(BossEncounterPhase.VULNERABILITY_WINDOW, state.currentPhase)
        assertFalse("Prism Veil should be broken", state.activeVeilActive)
    }

    @Test
    fun p5_4_princeGasketDuelMarkAndSurgeBarrier() {
        var state = MachineMoonBasePhase5BossEngine.resolveBossEncounterInit("boss_prince_gasket", 4)
        assertEquals(MachineBossEncounterId.GASKET, state.encounterId)
        assertTrue("Gasket should start with Surge Barrier active", state.isShieldActive)

        state = MachineMoonBasePhase5BossEngine.evaluatePhaseTransition(state, 0.9f, true)
        assertEquals(BossEncounterPhase.VULNERABILITY_WINDOW, state.currentPhase)
        assertFalse("Surge Barrier should be disrupted", state.isShieldActive)
    }

    @Test
    fun p5_5_queenMachinaFrequencyShieldAndPolarity() {
        var state = MachineMoonBasePhase5BossEngine.resolveBossEncounterInit("boss_queen_machina", 5)
        assertEquals(MachineBossEncounterId.MACHINA, state.encounterId)
        assertTrue("Machina should start with frequency shield", state.isShieldActive)

        state = MachineMoonBasePhase5BossEngine.evaluatePhaseTransition(state, 0.85f, true)
        assertEquals(BossEncounterPhase.VULNERABILITY_WINDOW, state.currentPhase)
        assertFalse("Frequency shield should be disrupted", state.isShieldActive)
    }

    @Test
    fun p5_6_kingMondoAndGiantMondoStagesAndBaseHp() {
        assertEquals("Giant King Mondo Challenge base HP must be exactly 9500", 9500, MachineMoonBasePhase5BossEngine.GIANT_KING_MONDO_BASE_HP)

        assertFalse("Backup override must fail without Royal Keycard", MachineMoonBasePhase5BossEngine.validateMondoEntry(hasRoyalKeycard = false, usedBackupOverride = true))
        assertTrue("Valid entry with Royal Keycard", MachineMoonBasePhase5BossEngine.validateMondoEntry(hasRoyalKeycard = true, usedBackupOverride = false))

        var state = MachineMoonBasePhase5BossEngine.resolveBossEncounterInit("boss_king_mondo", 6)
        assertEquals(MachineBossEncounterId.MONDO, state.encounterId)

        state = MachineMoonBasePhase5BossEngine.evaluatePhaseTransition(state, 0.65f, false)
        assertEquals(BossEncounterPhase.PHASE_2_ESCALATION, state.currentPhase)
        assertTrue("Damocles escalation should be active", state.damoclesEscalationActive)

        state = MachineMoonBasePhase5BossEngine.evaluatePhaseTransition(state, 0.35f, false)
        assertEquals(BossEncounterPhase.PHASE_3_GIANT_ZORD, state.currentPhase)

        state = MachineMoonBasePhase5BossEngine.evaluatePhaseTransition(state, 0.10f, false)
        assertEquals(BossEncounterPhase.PHASE_4_FINAL_ASSAULT, state.currentPhase)

        state = MachineMoonBasePhase5BossEngine.evaluatePhaseTransition(state, 0.0f, false)
        assertEquals(BossEncounterPhase.DEFEATED, state.currentPhase)
    }

    @Test
    fun p5_7_regressionParityAllPhases() {
        val totalRooms = MachineMoonBaseFloorCatalog.floor1.rooms.size +
            MachineMoonBaseFloorCatalog.floor2.rooms.size +
            MachineMoonBaseFloorCatalog.floor3.rooms.size +
            MachineMoonBaseFloorCatalog.floor4.rooms.size +
            MachineMoonBaseFloorCatalog.floor5.rooms.size +
            MachineMoonBaseFloorCatalog.floor6.rooms.size
        assertTrue("Expected at least 74 rooms across 6 floors", totalRooms >= 74)
    }
}
