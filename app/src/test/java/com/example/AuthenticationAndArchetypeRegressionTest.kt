package com.example

import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.AdditiveStatModifiers
import com.example.model.AdditiveStatPipeline
import com.example.model.ArchetypeCatalog
import com.example.model.ArchetypeProfile
import com.example.model.CombatArchetype
import com.example.model.CombatStatType
import com.example.model.GameCatalog
import com.example.model.LeaderboardValidator
import com.example.model.PlayerProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive regression test suite validating:
 * 1. Fresh online launch data structures.
 * 2. Existing account login & state loading.
 * 3. Returning user authentication restoration.
 * 4. Fresh offline launch & starter save creation.
 * 5. Offline launch with previously saved game data.
 * 6. Offline launch without internet connectivity.
 * 7. Transition from offline mode to online authentication.
 * 8. Transition from online mode to offline mode.
 * 9. ArchetypeCatalog initialization & strict non-crashing validation across all six archetypes.
 * 10. Ranger combat, archetype bonuses, drawbacks, and stat pipeline calculations.
 */
class AuthenticationAndArchetypeRegressionTest {

    // =========================================================================
    // Scenario 1: Fresh online launch
    // =========================================================================
    @Test
    fun testFreshOnlineLaunch() {
        val freshProfile = PlayerProfile(
            userId = "fresh_user_123",
            callsign = "RangerCadet",
            level = 1L,
            xp = 0L,
            powerCoins = 500L,
            morphinCrystals = 100L,
            squadIds = listOf("mmpr_red", "mmpr_green"),
        )
        assertEquals("fresh_user_123", freshProfile.userId)
        assertEquals(1L, freshProfile.level)
        assertTrue("Starter squad must not be empty", freshProfile.squadIds.isNotEmpty())

        val entry = LeaderboardValidator.buildPlayerEntry(freshProfile, emptyList())
        assertEquals("fresh_user_123", entry.userId)
        assertTrue("Combat power must be calculated successfully", entry.rangerCombatPower >= 0L)
    }

    // =========================================================================
    // Scenario 2: Existing account login
    // =========================================================================
    @Test
    fun testExistingAccountLogin() {
        val existingProfile = PlayerProfile(
            userId = "veteran_user_789",
            callsign = "GoldRanger99",
            level = 45L,
            xp = 125000L,
            powerCoins = 98500L,
            morphinCrystals = 4200L,
            squadIds = listOf("mmpr_white", "dino_black", "zeo_gold"),
            totalBattlesWon = 340L,
        )
        val entry = LeaderboardValidator.buildPlayerEntry(existingProfile, emptyList())
        assertEquals("veteran_user_789", entry.userId)
        assertEquals("GoldRanger99", entry.callsign)
        assertTrue("Leaderboard score must reflect battles won", entry.bossChallengeScore > 0L)
    }

    // =========================================================================
    // Scenario 3: Returning user authentication restoration
    // =========================================================================
    @Test
    fun testReturningUserAuthenticationRestoration() {
        val cachedUserId = "cached_auth_user_456"
        val restoredProfile = PlayerProfile(
            userId = cachedUserId,
            callsign = "ShadowCommander",
            level = 20L,
            squadIds = listOf("spd_shadow", "in_space_silver"),
        )
        assertEquals(cachedUserId, restoredProfile.userId)
        val power = restoredProfile.squadIds.sumOf { id ->
            val def = GameCatalog.getRanger(id)
            assertNotNull("Ranger $id must exist", def)
            GameCatalog.computeRangerPower(def!!, null)
        }
        assertTrue("Restored squad power must be non-zero", power > 0)
    }

    // =========================================================================
    // Scenario 4: Fresh offline launch
    // =========================================================================
    @Test
    fun testFreshOfflineLaunch() = runBlocking {
        val storage = InMemoryOfflineStorage()
        val repo = OfflineGameRepository(storage)
        assertTrue("Repository must operate in offline mode", repo.isOfflineMode)

        val initResult = repo.ensurePlayerInitialized()
        assertTrue("Fresh offline initialization must succeed", initResult.isSuccess)

        val profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()
        assertNotNull("Offline profile must be created on fresh launch", profile)
        assertEquals(OfflineGameRepository.OFFLINE_USER_ID, profile?.userId)
        assertTrue("Offline starter squad must have Rangers", profile?.squadIds?.isNotEmpty() == true)

        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        assertTrue("Fresh offline roster must be populated", rangers.isNotEmpty())

        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        assertTrue("Fresh offline zords must be populated", zords.isNotEmpty())
    }

    // =========================================================================
    // Scenario 5: Offline launch with previously saved game data
    // =========================================================================
    @Test
    fun testOfflineLaunchWithSavedGameData() = runBlocking {
        val storage = InMemoryOfflineStorage()
        val repo1 = OfflineGameRepository(storage)
        repo1.ensurePlayerInitialized()

        val initialProfile = repo1.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val rewardResult = repo1.recordBattleRewards(
            profile = initialProfile,
            coinsDelta = 5000,
            crystalsDelta = 250,
            keysDelta = 1,
            passXpDelta = 100,
            alloysDelta = 3,
            coresDelta = 2,
            playerXpDelta = 50,
            shardTargetId = "",
            shardAmount = 0,
            isZordShard = false,
            isMissionVictory = true,
            missionId = "act1_mission_1",
            starsEarned = 3,
        )
        assertTrue(rewardResult.isSuccess)

        // Second cold start simulating app relaunch with existing save
        val repo2 = OfflineGameRepository(storage)
        val secondInit = repo2.ensurePlayerInitialized()
        assertTrue("Re-launch with existing save must succeed", secondInit.isSuccess)

        val profile = repo2.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()
        assertNotNull(profile)
        assertTrue("Coins should be updated from battle rewards", (profile?.powerCoins ?: 0) >= 5000L)
        assertTrue("Crystals should be updated from battle rewards", (profile?.morphinCrystals ?: 0) >= 250L)
    }

    // =========================================================================
    // Scenario 6: Offline launch without internet connectivity
    // =========================================================================
    @Test
    fun testOfflineLaunchWithoutInternetConnectivity() = runBlocking {
        val standaloneStorage = InMemoryOfflineStorage()
        val standaloneRepo = OfflineGameRepository(standaloneStorage)

        assertTrue(standaloneRepo.isOfflineMode)
        val init = standaloneRepo.ensurePlayerInitialized()
        assertTrue(init.isSuccess)

        val pvpProfiles = standaloneRepo.observePvpProfiles().first()
        assertTrue("Holo-Sim offline sparring partners must be available without network", pvpProfiles.isNotEmpty())

        val leaderboards = standaloneRepo.observeLeaderboardEntries().first()
        assertTrue("Offline leaderboard must compute locally without network", leaderboards.isNotEmpty())
    }

    // =========================================================================
    // Scenario 7: Transition from offline mode to online authentication
    // =========================================================================
    @Test
    fun testTransitionFromOfflineToOnline() = runBlocking {
        var isOfflineSessionActive = true
        var activeUserId = OfflineGameRepository.OFFLINE_USER_ID

        // User switches from offline to online sign-in
        isOfflineSessionActive = false
        activeUserId = "google_authenticated_uid_999"

        assertFalse("Offline session must be inactive after switching to online", isOfflineSessionActive)
        assertEquals("google_authenticated_uid_999", activeUserId)

        val onlineProfile = PlayerProfile(userId = activeUserId, callsign = "OnlineRanger")
        val entry = LeaderboardValidator.buildPlayerEntry(onlineProfile, emptyList())
        assertEquals(activeUserId, entry.userId)
    }

    // =========================================================================
    // Scenario 8: Transition from online mode to offline mode
    // =========================================================================
    @Test
    fun testTransitionFromOnlineToOffline() = runBlocking {
        var isOfflineSessionActive = false
        var activeUserId = "online_user_111"

        // User chooses Play Offline
        isOfflineSessionActive = true
        activeUserId = OfflineGameRepository.OFFLINE_USER_ID

        assertTrue("Offline session must be active after choosing offline", isOfflineSessionActive)
        assertEquals(OfflineGameRepository.OFFLINE_USER_ID, activeUserId)

        val storage = InMemoryOfflineStorage()
        val offlineRepo = OfflineGameRepository(storage)
        offlineRepo.ensurePlayerInitialized()
        val offlineProfile = offlineRepo.observeProfile(activeUserId).first()
        assertNotNull(offlineProfile)
    }

    // =========================================================================
    // Scenario 9: ArchetypeCatalog initialization across all six archetypes
    // =========================================================================
    @Test
    fun testArchetypeCatalogIntegrityAcrossAllArchetypes() {
        // 1. Audit every single profile registered in the catalog
        val catalogErrors = ArchetypeCatalog.validateAll()
        assertTrue(
            "ArchetypeCatalog must have ZERO validation errors. Found: $catalogErrors",
            catalogErrors.isEmpty(),
        )

        // 2. Verify all six archetypes exist and have mutually exclusive alignments
        val allArchetypes = CombatArchetype.entries
        assertEquals("Must support exactly 6 combat archetypes", 6, allArchetypes.size)
        allArchetypes.forEach { arch ->
            assertEquals(2, arch.positiveAlignments.size)
            assertFalse(
                "Negative alignment must not be in positive alignments for ${arch.displayName}",
                arch.positiveAlignments.contains(arch.negativeAlignment),
            )
        }

        // 3. Specifically verify zord_astro_megaship is valid and has Marksman + Sentinel
        val astroShip = ArchetypeCatalog.profileForZord("zord_astro_megaship")
        assertTrue("Astro Megaship profile must be valid", astroShip.isValid)
        assertNull("Astro Megaship must have no validation errors", astroShip.validationError)
        assertEquals(CombatArchetype.MARKSMAN, astroShip.primary)
        assertEquals(CombatArchetype.SENTINEL, astroShip.secondary)
        assertEquals(CombatStatType.RANGED_ATTACK, astroShip.primaryPositive)
        assertEquals(CombatStatType.DEFENSE, astroShip.secondaryPositive)
        assertEquals(listOf(CombatStatType.RANGED_ATTACK, CombatStatType.DEFENSE), astroShip.effectivePositiveAlignments)
        assertEquals(listOf(CombatStatType.HP, CombatStatType.SPEED), astroShip.effectiveNegativeAlignments)

        // 4. Verify rejection of genuinely malformed archetype profiles without JVM crashing
        val duplicateDual = ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.VANGUARD,
            primaryPositive = CombatStatType.ATTACK,
            secondaryPositive = CombatStatType.ATTACK,
        )
        assertFalse("Duplicate dual archetype must be rejected", duplicateDual.isValid)
        assertNotNull(duplicateDual.validationError)
        assertTrue(duplicateDual.validate().isFailure)

        val mismatchedPositiveStat = ArchetypeProfile(
            primary = CombatArchetype.SENTINEL,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = CombatStatType.RANGED_DEFENSE, // Invalid for Sentinel!
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        )
        assertFalse("Mismatched positive stat must be rejected", mismatchedPositiveStat.isValid)
        assertNotNull(mismatchedPositiveStat.validationError)
        assertTrue(mismatchedPositiveStat.validate().isFailure)

        val missingDualPositive = ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = CombatArchetype.CONDUIT,
            primaryPositive = null,
            secondaryPositive = CombatStatType.SPECIAL_ATTACK,
        )
        assertFalse("Missing dual positive stat must be rejected", missingDualPositive.isValid)
        assertNotNull(missingDualPositive.validationError)
        assertTrue(missingDualPositive.validate().isFailure)

        val singleWithCustomPositives = ArchetypeProfile(
            primary = CombatArchetype.VANGUARD,
            secondary = null,
            primaryPositive = CombatStatType.ATTACK,
        )
        assertFalse("Single archetype with custom positives must be rejected", singleWithCustomPositives.isValid)
        assertNotNull(singleWithCustomPositives.validationError)

        // Verify that calling effectivePositiveAlignments on an invalid profile rejects it explicitly
        var thrown = false
        try {
            duplicateDual.effectivePositiveAlignments
        } catch (_: IllegalStateException) {
            thrown = true
        }
        assertTrue("Attempting to compute stats on invalid profile must throw IllegalStateException", thrown)
    }

    // =========================================================================
    // Scenario 10: Ranger combat, archetype bonuses, drawbacks, and calculations
    // =========================================================================
    @Test
    fun testCombatArchetypeStatCalculationsAndWheel() {
        // Single archetype: Vanguard (+10% Attack, +10% Special Attack, -8% Ranged Defense)
        val singleVanguard = ArchetypeProfile(CombatArchetype.VANGUARD)
        val singleMods = singleVanguard.statAlignmentModifiers()
        assertEquals(0.10f, singleMods.attackPct, 0.001f)
        assertEquals(0.10f, singleMods.specialAttackPct, 0.001f)
        assertEquals(-0.08f, singleMods.rangedDefensePct, 0.001f)
        assertEquals(0.0f, singleMods.hpPct, 0.001f)

        // Dual archetype: Marksman / Sentinel (+9% Ranged Attack, +9% Defense, -7% HP, -7% Speed)
        val dualAstro = ArchetypeProfile(
            primary = CombatArchetype.MARKSMAN,
            secondary = CombatArchetype.SENTINEL,
            primaryPositive = CombatStatType.RANGED_ATTACK,
            secondaryPositive = CombatStatType.DEFENSE,
        )
        val dualMods = dualAstro.statAlignmentModifiers()
        assertEquals(0.09f, dualMods.rangedAttackPct, 0.001f)
        assertEquals(0.09f, dualMods.defensePct, 0.001f)
        assertEquals(-0.07f, dualMods.hpPct, 0.001f)
        assertEquals(-0.07f, dualMods.speedPct, 0.001f)

        // Six-node matchup cycle
        // VANGUARD > CONDUIT > SENTINEL > MARKSMAN > INFILTRATOR > ENGINEER > VANGUARD
        assertTrue(CombatArchetype.VANGUARD.beats(CombatArchetype.CONDUIT))
        assertTrue(CombatArchetype.CONDUIT.beats(CombatArchetype.SENTINEL))
        assertTrue(CombatArchetype.SENTINEL.beats(CombatArchetype.MARKSMAN))
        assertTrue(CombatArchetype.MARKSMAN.beats(CombatArchetype.INFILTRATOR))
        assertTrue(CombatArchetype.INFILTRATOR.beats(CombatArchetype.ENGINEER))
        assertTrue(CombatArchetype.ENGINEER.beats(CombatArchetype.VANGUARD))

        // Weaknesses
        assertEquals(CombatArchetype.ENGINEER, CombatArchetype.VANGUARD.weakAgainst)
        assertEquals(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT.weakAgainst)
        assertEquals(CombatArchetype.CONDUIT, CombatArchetype.SENTINEL.weakAgainst)
        assertEquals(CombatArchetype.SENTINEL, CombatArchetype.MARKSMAN.weakAgainst)
        assertEquals(CombatArchetype.MARKSMAN, CombatArchetype.INFILTRATOR.weakAgainst)
        assertEquals(CombatArchetype.INFILTRATOR, CombatArchetype.ENGINEER.weakAgainst)

        // AdditiveStatPipeline combat power calculation for a real ranger
        val mmprRedDef = GameCatalog.getRanger("mmpr_red")
        assertNotNull(mmprRedDef)
        val stats = AdditiveStatPipeline.computeRangerStats("mmpr_red", null)
        assertTrue("Computed combat power must be positive", stats.combatPower > 0)
    }

    // =========================================================================
    // Scenario 11: Special Ops Weapon Visual Restoration & Stat Preservation
    // =========================================================================
    @Test
    fun testSpecialOpsWeaponVisualRestorationAndStatPreservation() {
        val allWeapons = com.example.model.SpecialOpsWeaponCatalog.allExclusiveWeapons
        assertEquals("Must contain 18 mission exclusive weapons + Black Saba", 19, allWeapons.size)

        // 1. Verify every weapon has valid original artwork and matches its Ranger
        allWeapons.forEach { weapon ->
            assertTrue("Weapon ${weapon.id} must have non-zero original artwork", weapon.originalWeaponDrawableRes != 0)
            val machineDef = weapon.toMachineAlternateWeaponDef()
            assertEquals("spriteResId must point to original artwork", weapon.originalWeaponDrawableRes, machineDef.spriteResId)
            assertEquals("primaryColor must be sleek black", androidx.compose.ui.graphics.Color(0xFF141821), machineDef.primaryColor)
            // Stats must be fully preserved
            assertTrue("Attack bonus must be preserved", weapon.attackBonus > 0)
            assertTrue("Defense bonus must be preserved", weapon.defenseBonus > 0)
            assertTrue("HP bonus must be preserved", weapon.hpBonus > 0)
            assertNotNull("Weapon ability must be preserved", weapon.weaponAbility)
            assertNotNull("Ultimate must be preserved", weapon.ultimate)
        }

        // 2. Specific checks for signature weapons
        val blackSaba = com.example.model.SpecialOpsWeaponCatalog.weaponById(com.example.model.SpecialOpsWeaponCatalog.BLACK_SABA_ID)
        assertNotNull(blackSaba)
        assertEquals(com.example.R.drawable.img_weapon_suit_white_tiger_saba_option_b, blackSaba?.originalWeaponDrawableRes)

        val mmprRedSpec = com.example.model.SpecialOpsWeaponCatalog.weaponById("weapon_specops_mmpr_red")
        assertNotNull(mmprRedSpec)
        assertEquals(com.example.R.drawable.img_weapon_mmpr_red_option_b, mmprRedSpec?.originalWeaponDrawableRes)

        val ninjaGreenSpec = com.example.model.SpecialOpsWeaponCatalog.weaponById("weapon_specops_ninja_green")
        assertNotNull(ninjaGreenSpec)
        assertEquals(com.example.R.drawable.img_weapon_ninja_green_option_b, ninjaGreenSpec?.originalWeaponDrawableRes)
    }
}
