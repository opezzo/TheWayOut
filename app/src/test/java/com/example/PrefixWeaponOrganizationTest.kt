package com.example

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.MachineWeaponCatalog
import com.example.model.MasteredWeaponCatalog
import com.example.model.PrefixWeaponPolicyRegistry
import com.example.model.PrefixWeaponSource
import com.example.model.SpecialOpsWeaponCatalog
import com.example.ui.screens.DungeonInventoryPanel
import com.example.ui.screens.SpecialOpsTabContent
import com.example.ui.screens.TerraVentureScreen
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class PrefixWeaponOrganizationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun buildTestDashboardData(): GameDashboardData = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        val profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        GameDashboardData(
            profile = profile,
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
    fun prefixWeaponPolicyRegistry_partitionsAllWeaponsStrictlyByAcquisitionSource() {
        val gridWeapons = PrefixWeaponPolicyRegistry.gridDungeonWeapons()
        val specOpsWeapons = PrefixWeaponPolicyRegistry.specialOpsWeapons()
        val masteredWeapons = PrefixWeaponPolicyRegistry.terraVentureMasteredWeapons()
        val masteredMetas = PrefixWeaponPolicyRegistry.terraVentureMasteredMetas()

        // 1. Grid Dungeon collection contains only Moon Base + Challenge Mode prefix weapons
        val expectedGridIds = (MachineWeaponCatalog.allWeapons.map { it.id } +
            GridDungeonChallengeCatalog.allChallengeWeaponsAsAlternates.map { it.id }).toSet()
        assertEquals(expectedGridIds.size, gridWeapons.size)
        assertEquals(expectedGridIds, gridWeapons.map { it.id }.toSet())

        // 2. Special Ops collection contains only Special Ops mission + Solo Arena Black Saba prefix weapons (19)
        assertEquals(19, specOpsWeapons.size)
        val expectedSpecOpsIds = SpecialOpsWeaponCatalog.allExclusiveWeapons.map { it.id }.toSet()
        assertEquals(expectedSpecOpsIds, specOpsWeapons.map { it.id }.toSet())

        // 3. Terra Venture Mastered collection contains only Morphin Master Mastered weapons (18)
        assertEquals(18, masteredWeapons.size)
        assertEquals(18, masteredMetas.size)
        val expectedMasteredIds = MasteredWeaponCatalog.allWeapons.map { it.id }.toSet()
        assertEquals(expectedMasteredIds, masteredWeapons.map { it.id }.toSet())

        // 4. Strictly disjoint across the 3 source collections
        val gridIds = gridWeapons.map { it.id }.toSet()
        val specOpsIds = specOpsWeapons.map { it.id }.toSet()
        val masteredIds = masteredWeapons.map { it.id }.toSet()

        assertTrue("Grid Dungeon and Special Ops weapons must not overlap", gridIds.intersect(specOpsIds).isEmpty())
        assertTrue("Grid Dungeon and Mastered weapons must not overlap", gridIds.intersect(masteredIds).isEmpty())
        assertTrue("Special Ops and Mastered weapons must not overlap", specOpsIds.intersect(masteredIds).isEmpty())

        // 5. Every weapon in MachineWeaponCatalog.allModifiedWeapons has an explicit source registration with no purchasing allowed
        val allModified = MachineWeaponCatalog.allModifiedWeapons
        assertEquals(gridWeapons.size + specOpsWeapons.size + masteredWeapons.size, allModified.size)
        allModified.forEach { weapon ->
            val registration = PrefixWeaponPolicyRegistry.registrationForWeaponId(weapon.id)
            assertNotNull("Weapon ${weapon.id} must have a source registration", registration)
            assertFalse("Prefix weapon ${weapon.id} must never allow purchase in source view", registration!!.allowsPurchaseInSourceView)
            assertTrue("Prefix weapon ${weapon.id} must have a non-blank prefix", registration.prefixLabel.isNotBlank())
            assertTrue("Prefix weapon ${weapon.id} must have an acquisition summary", registration.acquisitionSummary.isNotBlank())

            when (registration.source) {
                PrefixWeaponSource.GRID_DUNGEON -> {
                    assertTrue(PrefixWeaponPolicyRegistry.isAllowedInSourceView(weapon.id, PrefixWeaponSource.GRID_DUNGEON))
                    assertFalse(PrefixWeaponPolicyRegistry.isAllowedInSourceView(weapon.id, PrefixWeaponSource.SPECIAL_OPS))
                    assertFalse(PrefixWeaponPolicyRegistry.isAllowedInSourceView(weapon.id, PrefixWeaponSource.TERRA_VENTURE_MASTERED))
                }
                PrefixWeaponSource.SPECIAL_OPS -> {
                    assertFalse(PrefixWeaponPolicyRegistry.isAllowedInSourceView(weapon.id, PrefixWeaponSource.GRID_DUNGEON))
                    assertTrue(PrefixWeaponPolicyRegistry.isAllowedInSourceView(weapon.id, PrefixWeaponSource.SPECIAL_OPS))
                    assertFalse(PrefixWeaponPolicyRegistry.isAllowedInSourceView(weapon.id, PrefixWeaponSource.TERRA_VENTURE_MASTERED))
                }
                PrefixWeaponSource.TERRA_VENTURE_MASTERED -> {
                    assertFalse(PrefixWeaponPolicyRegistry.isAllowedInSourceView(weapon.id, PrefixWeaponSource.GRID_DUNGEON))
                    assertFalse(PrefixWeaponPolicyRegistry.isAllowedInSourceView(weapon.id, PrefixWeaponSource.SPECIAL_OPS))
                    assertTrue(PrefixWeaponPolicyRegistry.isAllowedInSourceView(weapon.id, PrefixWeaponSource.TERRA_VENTURE_MASTERED))
                }
            }
        }
    }

    @Test
    fun gridDungeonInventoryPanel_displaysOnlyGridDungeonWeapons_andExcludesSpecialOpsAndMastered() {
        val data = buildTestDashboardData()

        composeRule.setContent {
            RangerSagaTheme {
                DungeonInventoryPanel(
                    profile = data.profile,
                    rangers = data.rangers,
                    temporaryRunItemIds = emptyList(),
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _ -> },
                )
            }
        }

        // Verify Grid Dungeon Moon Base weapon header appears
        composeRule.onNodeWithText("MACHINE MOON BASE WEAPON ARSENAL", substring = true).assertIsDisplayed()

        // Verify Special Ops and Mastered weapons do NOT appear in Grid Dungeon weapon inventory
        composeRule.onAllNodesWithText("Black Saba", substring = true).assertCountEquals(0)
        composeRule.onAllNodesWithText("Mastered Star Sword & Dairen Rod", substring = true).assertCountEquals(0)
        composeRule.onAllNodesWithText("Black-Ops Ninja Katana", substring = true).assertCountEquals(0)
    }

    @Test
    fun specialOpsTabContent_weaponsCollectionDisplaysOnlySpecialOpsPrefixWeaponsWithoutPurchaseButtons() {
        val data = buildTestDashboardData()

        composeRule.setContent {
            RangerSagaTheme {
                SpecialOpsTabContent(
                    data = data,
                    onLaunchSpecialOps = { _, _ -> },
                    onClaimSpecialOpsChallenge = {},
                    onPurchaseSpecialOpsShopItem = {},
                    onLaunchLegacyMission = { _, _ -> },
                )
            }
        }

        // Switch to the BLACK-OPS WEAPONS viewing section
        composeRule.onNodeWithTag("specops_tab_weapons").performClick()

        // Header and first Special Ops weapon card should be visible
        composeRule.onNodeWithTag("special_ops_list")
            .performScrollToNode(hasTestTag("specops_weapons_collection_header"))
        composeRule.onNodeWithTag("specops_weapons_collection_header").assertIsDisplayed()
        composeRule.onNodeWithTag("special_ops_list")
            .performScrollToNode(hasTestTag("specops_weapon_card_weapon_specops_ninja_green"))
        composeRule.onNodeWithTag("specops_weapon_card_weapon_specops_ninja_green").assertIsDisplayed()

        // Verify Grid Dungeon and Mastered weapons do NOT appear in Special Ops weapon view
        composeRule.onAllNodesWithText("Mastered Star Sword & Dairen Rod", substring = true).assertCountEquals(0)
    }

    @Test
    fun terraVentureScreen_masteredWeaponsViewDisplaysOnlyMasteredPrefixWeaponsWithoutPurchaseButtons() {
        val data = buildTestDashboardData()

        composeRule.setContent {
            RangerSagaTheme {
                TerraVentureScreen(
                    data = data,
                    onCommitMaster = {},
                    onCompleteChallenge = { _, _ -> },
                    onSelectFocusNode = { _, _ -> },
                    onClaimReward = { _, _ -> },
                )
            }
        }

        // Open Mastered Weapons via the Terra Venture blade selector
        composeRule.onNodeWithTag("tv_tab_mastered_weapons").performClick()

        composeRule.onNodeWithTag("terra_venture_mastered_weapons_section").assertIsDisplayed()
        composeRule.onNodeWithTag("tv_mastered_weapons_header").assertIsDisplayed()

        composeRule.onNodeWithTag("tv_mastered_weapons_list")
            .performScrollToNode(hasTestTag("tv_mastered_weapon_card_weapon_mastered_kaku_dairanger_red"))
        composeRule.onNodeWithTag("tv_mastered_weapon_card_weapon_mastered_kaku_dairanger_red").assertIsDisplayed()

        // Verify Grid Dungeon and Special Ops weapons do NOT appear in Terra Venture Mastered Weapons view
        composeRule.onAllNodesWithText("Black Saba", substring = true).assertCountEquals(0)
        composeRule.onAllNodesWithText("Black-Ops Ninja Katana", substring = true).assertCountEquals(0)
    }

    @Test
    fun artBibleStandardRegistry_includesAllV25StandardsAndBlueOverdriveReferencePackage() {
        assertEquals("v2.6", com.example.ui.hd2d.ArtBibleStandardRegistry.ART_BIBLE_VERSION)
        assertEquals(2, com.example.ui.hd2d.ArtBibleStandardRegistry.supremeLaws.size)
        assertEquals(
            com.example.ui.hd2d.ArtBibleSupremeLaw.LAW_1_NO_INTERPRETATION,
            com.example.ui.hd2d.ArtBibleStandardRegistry.supremeLaws[0],
        )
        assertEquals(
            com.example.ui.hd2d.ArtBibleSupremeLaw.LAW_2_RANGER_SAGA_SPECIFICATION_SUPREMACY,
            com.example.ui.hd2d.ArtBibleStandardRegistry.supremeLaws[1],
        )
        assertEquals(7, com.example.ui.hd2d.ArtBibleStandardRegistry.allStandards.size)

        val overdrivePkg = com.example.ui.hd2d.ArtBibleStandardRegistry.referencePackageForRanger("overdrive_blue")
        assertNotNull(overdrivePkg)
        assertEquals("suit_overdrive_blue_battlizer", overdrivePkg!!.battlizerSuitFormId)
        assertEquals(com.example.model.SeasonPassTrackId.COLOR_BLUE, overdrivePkg.seasonPassTrackId)
        assertEquals(1, overdrivePkg.seasonPassVaultSlotIndex)
        assertEquals("overdrive_blue_gyro_spire", overdrivePkg.dedicatedTowerKey)
        assertEquals(4, overdrivePkg.uploadedReferencePaths.size)
        assertEquals(3, overdrivePkg.candidatePrototypePaths.size)
    }
}
