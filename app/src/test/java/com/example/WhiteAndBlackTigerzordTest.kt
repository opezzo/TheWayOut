package com.example

import androidx.compose.ui.graphics.Color
import com.example.combat.BattleState
import com.example.combat.CombatUnit
import com.example.combat.CombatVfxState
import com.example.combat.VfxKind
import com.example.combat.vfx.ActiveVfxInstance
import com.example.combat.vfx.CombatVfxEventBridge
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.VfxParticleShape
import com.example.combat.vfx.pixel.PixelVfxAssetCompositionResolver
import com.example.combat.vfx.pixel.VfxVisualIdentityResolver
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.SpecialOpsWeaponCatalog
import com.example.model.StoryDifficulty
import com.example.model.ZordCombatReworkCatalog
import com.example.model.ZordComponentCatalog
import com.example.model.ZordTransformationCatalog
import com.example.ui.hd2d.OverhaulAssetStage
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.hd2d.ZordVisualForm
import com.example.ui.hd2d.zordVisualFormFor
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WhiteAndBlackTigerzordTest {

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
    fun allFourOptionBTigerzordSpritesAreApprovedAndMapped() {
        val whiteTiger = OverhaulPipelineCatalog.resolveForZord("zord_white_tiger_megazord", "tiger")
        val whiteWarrior = OverhaulPipelineCatalog.resolveForZord("zord_white_tiger_megazord", "warrior")
        val blackTiger = OverhaulPipelineCatalog.resolveForZord("zord_white_tiger_megazord", SpecialOpsWeaponCatalog.BLACK_TIGER_MEGAZORD_FORM_ID)
        val blackTigerAlias = OverhaulPipelineCatalog.resolveForZord("zord_white_tiger_megazord", SpecialOpsWeaponCatalog.BLACK_TIGER_TIGER_FORM_ID)
        val blackWarrior = OverhaulPipelineCatalog.resolveForZord("zord_white_tiger_megazord", SpecialOpsWeaponCatalog.BLACK_TIGER_WARRIOR_FORM_ID)

        assertNotNull(whiteTiger)
        assertNotNull(whiteWarrior)
        assertNotNull(blackTiger)
        assertNotNull(blackTigerAlias)
        assertNotNull(blackWarrior)

        assertEquals(OverhaulAssetStage.APPROVED_LOCKED_PNG, whiteTiger!!.stage)
        assertEquals(OverhaulAssetStage.APPROVED_LOCKED_PNG, whiteWarrior!!.stage)
        assertEquals(OverhaulAssetStage.APPROVED_LOCKED_PNG, blackTiger!!.stage)
        assertEquals(OverhaulAssetStage.APPROVED_LOCKED_PNG, blackWarrior!!.stage)

        assertEquals(R.drawable.img_zord_white_tiger_tiger_option_b, whiteTiger.spriteDrawableRes)
        assertEquals(R.drawable.img_zord_white_tiger_warrior_option_b, whiteWarrior.spriteDrawableRes)
        assertEquals(R.drawable.img_zord_black_tiger_tiger_option_b, blackTiger.spriteDrawableRes)
        assertEquals(R.drawable.img_zord_black_tiger_tiger_option_b, blackTigerAlias!!.spriteDrawableRes)
        assertEquals(R.drawable.img_zord_black_tiger_warrior_option_b, blackWarrior.spriteDrawableRes)

        assertEquals(ZordVisualForm.ANIMAL, zordVisualFormFor("zord_white_tiger_megazord", "tiger"))
        assertEquals(ZordVisualForm.COMBINED_MEGAZORD, zordVisualFormFor("zord_white_tiger_megazord", "warrior"))
        assertEquals(ZordVisualForm.ANIMAL, zordVisualFormFor("zord_white_tiger_megazord", SpecialOpsWeaponCatalog.BLACK_TIGER_MEGAZORD_FORM_ID))
        assertEquals(ZordVisualForm.COMBINED_MEGAZORD, zordVisualFormFor("zord_white_tiger_megazord", SpecialOpsWeaponCatalog.BLACK_TIGER_WARRIOR_FORM_ID))
    }

    @Test
    fun blackTigerRemainsSecretWithNoSpoilersAndRequiresMmprWhiteInTeamFormation() {
        assertNull(GameCatalog.zords.firstOrNull { it.id.contains("black_tiger", ignoreCase = true) })
        val txSpec = ZordTransformationCatalog.specFor("zord_white_tiger_megazord")!!
        assertEquals(listOf("tiger", "warrior"), txSpec.forms.map { it.formId })

        txSpec.forms.forEach { form ->
            assertFalse("Form ${form.formId} must not spoil Black Tiger", form.description.contains("black tiger", ignoreCase = true))
            assertFalse("Form ${form.formId} must not spoil Black Saba", form.description.contains("black saba", ignoreCase = true))
        }
        val catalogDef = GameCatalog.getZord("zord_white_tiger_megazord")!!
        assertFalse(catalogDef.physicalStrike.description.contains("black tiger", ignoreCase = true))
        assertFalse(SpecialOpsWeaponCatalog.blackSaba.visualSummary.contains("black tiger", ignoreCase = true))
        ZordComponentCatalog.componentsFor("zord_white_tiger_megazord").forEach { comp ->
            assertFalse(comp.description.contains("black tiger", ignoreCase = true))
            assertFalse(comp.description.contains("black saba", ignoreCase = true))
        }

        val whiteWithBlackSaba = OwnedRanger(
            rangerId = "mmpr_white",
            unlocked = true,
            equippedAlternateWeaponId = SpecialOpsWeaponCatalog.BLACK_SABA_ID,
        )
        assertFalse(
            SpecialOpsWeaponCatalog.shouldActivateBlackTigerMegazord(
                zordId = "zord_white_tiger_megazord",
                squadIds = listOf("mmpr_red", "mmpr_blue", "mmpr_green"),
                ownedRangers = listOf(whiteWithBlackSaba),
                profile = null,
            ),
        )
        assertFalse(
            SpecialOpsWeaponCatalog.shouldActivateBlackTigerMegazord(
                zordId = "zord_white_tiger_megazord",
                squadIds = emptyList(),
                ownedRangers = listOf(whiteWithBlackSaba),
                profile = null,
            ),
        )
        assertTrue(
            SpecialOpsWeaponCatalog.shouldActivateBlackTigerMegazord(
                zordId = "zord_white_tiger_megazord",
                squadIds = listOf("mmpr_red", "mmpr_white"),
                ownedRangers = listOf(whiteWithBlackSaba),
                profile = null,
            ),
        )
    }

    @Test
    fun blackTigerHasDedicatedMovesetModeChangeAndCustomVfx() = runTest(testDispatcher) {
        val whiteTigerMoves = ZordCombatReworkCatalog.profileFor("zord_white_tiger_megazord", "tiger").moves.map { it.name }
        val whiteWarriorMoves = ZordCombatReworkCatalog.profileFor("zord_white_tiger_megazord", "warrior").moves.map { it.name }
        val blackTigerMoves = ZordCombatReworkCatalog.profileFor("zord_white_tiger_megazord", SpecialOpsWeaponCatalog.BLACK_TIGER_MEGAZORD_FORM_ID).moves.map { it.name }
        val blackWarriorMoves = ZordCombatReworkCatalog.profileFor("zord_white_tiger_megazord", SpecialOpsWeaponCatalog.BLACK_TIGER_WARRIOR_FORM_ID).moves.map { it.name }

        assertEquals(4, whiteTigerMoves.size)
        assertEquals(4, whiteWarriorMoves.size)
        assertEquals(4, blackTigerMoves.size)
        assertEquals(4, blackWarriorMoves.size)
        assertTrue((whiteTigerMoves.toSet() intersect blackTigerMoves.toSet()).isEmpty())
        assertTrue((whiteWarriorMoves.toSet() intersect blackWarriorMoves.toSet()).isEmpty())
        assertTrue((blackTigerMoves.toSet() intersect blackWarriorMoves.toSet()).isEmpty())

        val vm = CombatViewModel()
        val m8 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_1_M8)!!.toMissionDef()
        val whiteWithBlackSaba = OwnedRanger(
            rangerId = "mmpr_white",
            unlocked = true,
            equippedAlternateWeaponId = SpecialOpsWeaponCatalog.BLACK_SABA_ID,
        )
        vm.startMissionBattle(
            mission = m8.copy(
                forcedTrialRangerId = null,
                forcedTrialRangerIds = emptyList(),
                forcedStoryZordId = "zord_white_tiger_megazord",
                forcedStoryZordFormId = "tiger",
            ),
            profile = PlayerProfile(
                squadIds = listOf("mmpr_white", "mmpr_red"),
                unlockedMachineWeaponIds = listOf(SpecialOpsWeaponCatalog.BLACK_SABA_ID),
                equippedMachineWeapons = mapOf("mmpr_white" to SpecialOpsWeaponCatalog.BLACK_SABA_ID),
            ),
            ownedRangers = listOf(whiteWithBlackSaba),
            ownedZords = listOf(OwnedZord("zord_white_tiger_megazord", unlocked = true, level = 20L, stars = 3L, selectedFormId = "tiger")),
            difficulty = StoryDifficulty.NORMAL,
        )

        val stateField = CombatViewModel::class.java.getDeclaredField("_battleState").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        val flow = stateField.get(vm) as MutableStateFlow<BattleState?>
        val initial = flow.value!!
        assertTrue(initial.isBlackTigerMegazordActive)
        val initialZord: CombatUnit = initial.allies.first()
        assertTrue(initialZord.isBlackTigerMegazord)
        assertEquals(SpecialOpsWeaponCatalog.BLACK_TIGER_MEGAZORD_FORM_ID, initialZord.zordFormId)
        assertEquals(blackTigerMoves, initialZord.zordMoves.map { it.name })

        flow.value = initial.copy(allies = listOf(initialZord.copy(modeChangeCharge = 100)))
        vm.performModeChange()
        advanceUntilIdle()

        val transformed = flow.value!!.allies.first()
        assertTrue(transformed.isBlackTigerMegazord)
        assertEquals(SpecialOpsWeaponCatalog.BLACK_TIGER_WARRIOR_FORM_ID, transformed.zordFormId)
        assertEquals(blackWarriorMoves, transformed.zordMoves.map { it.name })

        val blackState = flow.value!!.copy(
            activeVfx = CombatVfxState(
                id = 99L,
                kind = VfxKind.ZORD_FINISHER,
                attackerId = transformed.id,
                targetIds = listOf(flow.value!!.enemies.first().id),
                primaryColor = Color(0xFFDC143C),
                secondaryColor = Color(0xFFFFD700),
                abilityName = "Black Saba Shadow Cataclysm!",
                isMegazordAttack = true,
            ),
        )
        val vfxEvent = CombatVfxEventBridge.toPrimaryCombatEvent(blackState.activeVfx!!, blackState)
        assertEquals("zord_black_tiger_megazord", vfxEvent.zordOrMegazordId)
        val identityCtx = CombatVfxRegistry.resolveIdentityContext(vfxEvent)
        val resolvedVisual = VfxVisualIdentityResolver.resolve(identityCtx)
        assertEquals("megazord_black_tiger", resolvedVisual.motifStyle)
        assertEquals(VfxParticleShape.SHADOW_WISP, resolvedVisual.particleShape)

        val whiteIdentity = VfxVisualIdentityResolver.resolve(
            isZord = true,
            isMegazord = true,
            zordOrMegazordId = "zord_white_tiger_megazord",
        )
        assertNotEquals(whiteIdentity.motifStyle, resolvedVisual.motifStyle)
        assertNotEquals(whiteIdentity.primaryColor, resolvedVisual.primaryColor)

        val (spec, _) = CombatVfxRegistry.resolveSpecForEvent(vfxEvent, identityCtx)
        val inst = ActiveVfxInstance(
            instanceId = 1L,
            spec = spec,
            identity = identityCtx,
            eventType = vfxEvent.eventType,
            attackerId = transformed.id,
            targetIds = vfxEvent.targetIds,
            durationMs = 1000L,
        )
        val recipe = PixelVfxAssetCompositionResolver.resolveRecipe(inst, resolvedVisual)
        assertTrue("Expected bespoke Black Tiger VFX recipe, got ${recipe.recipeId}", recipe.recipeId.startsWith("recipe_zord_black_tiger_"))
    }
}
