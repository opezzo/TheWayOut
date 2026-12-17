package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.model.DungeonSupplyChestCatalog
import com.example.model.DungeonSupplyChestEngine
import com.example.model.DungeonSupplyChestOpenResult
import com.example.model.PlayerProfile
import com.example.ui.screens.GridShopPanel
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.GameDashboardData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class DungeonSupplyChestUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun specialSupplyChestCoexistsWith120CreditCrateAndEnforcesMatchingKey() {
        val mmbId = DungeonSupplyChestCatalog.MACHINE_MOON_BASE_DUNGEON_ID
        val mmbChest = DungeonSupplyChestCatalog.MACHINE_MOON_BASE_CHEST

        // Profile has 10 global Supply Vault Keys and 200 Grid Credits, but 0 Machine Moon Base Keys
        val profileZeroMmbKeys = PlayerProfile(
            userId = "ui_test_user",
            supplyKeys = 10L,
            gridDungeonCredits = 200L,
            gridDungeonSupplyKeys = emptyMap(),
            gridDungeonWeekKey = "2026-W50",
        )
        val dataZero = GameDashboardData(
            profile = profileZeroMmbKeys,
            rangers = emptyList(),
            zords = emptyList(),
            pvpOpponents = emptyList(),
            pvpLogs = emptyList(),
            publicClans = emptyList(),
            activeClan = null,
            clanMessages = emptyList(),
        )

        composeRule.setContent {
            RangerSagaTheme {
                GridShopPanel(
                    data = dataZero,
                    dungeonId = mmbId,
                    onOpenChest = {},
                    onOpenDungeonSupplyChest = { _, _, cb -> cb(null) },
                    onPurchaseOffer = {},
                    weekKey = "2026-W50",
                )
            }
        }

        // Both chests are visible and clearly distinct
        composeRule.onNodeWithTag("dungeon_special_supply_chest_card").assertIsDisplayed()
        composeRule.onNodeWithTag("machine_dungeon_credit_crate_card").assertIsDisplayed()
        composeRule.onNodeWithText("MACHINE MOON BASE SUPPLY CHEST").assertIsDisplayed()
        composeRule.onNodeWithText("MACHINE DUNGEON CRATE").assertIsDisplayed()

        // Special Supply Chest button is disabled when Machine Moon Base Keys == 0 (even with 10 global supplyKeys)
        composeRule.onNodeWithTag("btn_open_dungeon_supply_chest").assertIsNotEnabled()
        // 120-Credit Crate remains enabled because profile has 200 Grid Credits
        composeRule.onNodeWithTag("btn_open_dungeon_chest").assertIsEnabled()
    }

    @Test
    fun specialSupplyChestOpensWithMatchingKeyAndShowsRewardDialog() {
        val mmbId = DungeonSupplyChestCatalog.MACHINE_MOON_BASE_DUNGEON_ID
        val mmbChest = DungeonSupplyChestCatalog.MACHINE_MOON_BASE_CHEST

        val profileWithKey = PlayerProfile(
            userId = "ui_test_user",
            supplyKeys = 3L,
            gridDungeonCredits = 50L,
            gridDungeonSupplyKeys = mapOf(mmbId to 1L),
            gridDungeonWeekKey = "2026-W50",
        )
        val dataWithKey = GameDashboardData(
            profile = profileWithKey,
            rangers = emptyList(),
            zords = emptyList(),
            pvpOpponents = emptyList(),
            pvpLogs = emptyList(),
            publicClans = emptyList(),
            activeClan = null,
            clanMessages = emptyList(),
        )

        var invokedDungeonId: String? = null
        var invokedChestId: String? = null
        var deliveredResult: DungeonSupplyChestOpenResult? = null

        composeRule.setContent {
            RangerSagaTheme {
                GridShopPanel(
                    data = dataWithKey,
                    dungeonId = mmbId,
                    onOpenChest = {},
                    onOpenDungeonSupplyChest = { dId, cId, cb ->
                        invokedDungeonId = dId
                        invokedChestId = cId
                        val outcome = DungeonSupplyChestEngine.computeOpenDungeonSupplyChestMutation(
                            profile = profileWithKey,
                            chestDef = mmbChest,
                            presentingDungeonId = dId,
                            redemptionId = "ui_open_1",
                            weekKey = "2026-W50",
                            random = Random(12),
                        ).getOrThrow()
                        deliveredResult = outcome
                        cb(outcome)
                    },
                    onPurchaseOffer = {},
                    weekKey = "2026-W50",
                )
            }
        }

        // Special chest enabled with 1 Machine Moon Base key; 120-credit crate disabled at 50 credits
        composeRule.onNodeWithTag("btn_open_dungeon_supply_chest").assertIsEnabled()
        composeRule.onNodeWithTag("btn_open_dungeon_chest").assertIsNotEnabled()

        composeRule.onNodeWithTag("btn_open_dungeon_supply_chest").performClick()

        assertEquals(mmbId, invokedDungeonId)
        assertEquals(mmbChest.chestId, invokedChestId)
        assertNotNull(deliveredResult)
        assertEquals(0L, deliveredResult!!.remainingKeysForDungeon)
        composeRule.onNodeWithTag("dungeon_supply_chest_outcome_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_dismiss_dungeon_supply_chest_outcome").performClick()
    }
}
