package com.example

import com.example.model.BattleTowerId
import com.example.model.LeaderboardValidator
import com.example.model.MasterRewardCategory
import com.example.model.OwnedRanger
import com.example.model.PlayerProfile
import com.example.model.ProfileCatalog
import com.example.model.TerraVentureCatalog
import com.example.ui.components.towerBackdropRes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InsigniaAndTowerBackdropTest {

    @Test
    fun profileCatalogInsignias_coverAllSixMasterSanctuaryInsigniasAndCareerBadges() {
        val allIds = ProfileCatalog.insignias.map { it.id }.toSet()
        assertEquals("Duplicate insignia IDs detected", ProfileCatalog.insignias.size, allIds.size)
        assertTrue(ProfileCatalog.insignias.size >= 13)

        // Every Master Sanctuary Lv. 60 Insignia reward targetId must exist in ProfileCatalog.insignias
        val masterInsigniaIds = TerraVentureCatalog.rewardsByMaster.values
            .flatten()
            .filter { it.category == MasterRewardCategory.INSIGNIA }
            .map { it.targetId }
            .toSet()

        assertEquals(6, masterInsigniaIds.size)
        masterInsigniaIds.forEach { targetId ->
            assertNotNull(
                "Missing Master Sanctuary Insignia in ProfileCatalog: $targetId",
                ProfileCatalog.getInsignia(targetId),
            )
        }
    }

    @Test
    fun insigniaUnlockLogic_unlocksViaCareerStatsMasterLevelOrUnlockedCosmetics() {
        val rookieProfile = PlayerProfile(
            userId = "u_rookie",
            callsign = "Rookie",
            level = 1L,
            totalBattlesWon = 0L,
        )
        val rookieStats = ProfileCatalog.computeStats(rookieProfile, emptyList(), emptyList())
        val unlockedAtStart = ProfileCatalog.unlockedInsignias(rookieStats).map { it.id }.toSet()
        assertFalse("Grid seal requires 1 battle won or 3 unlocked Rangers", "insignia_morphin_vanguard" in unlockedAtStart)
        assertFalse("Master Kaku insignia must start locked", "insignia_kaku_lotus" in unlockedAtStart)
        assertFalse("Turbo insignia must start locked without Turbo Ranger", "insignia_turbo_overdrive" in unlockedAtStart)

        val firstWinStats = ProfileCatalog.computeStats(
            rookieProfile.copy(totalBattlesWon = 1L),
            emptyList(),
            emptyList(),
        )
        assertTrue(
            "Morphin Grid Seal must unlock after winning 1 battle",
            "insignia_morphin_vanguard" in ProfileCatalog.unlockedInsignias(firstWinStats).map { it.id },
        )

        // Unlocking via Master Lv. 60, unlockedCosmeticIds, and Turbo Ranger ownership
        val veteranProfile = PlayerProfile(
            userId = "u_veteran",
            callsign = "Commander",
            level = 40L,
            unlockedCosmeticIds = listOf("insignia_zordon"),
            masterLevels = mapOf("master_kaku" to 60L),
            equippedInsigniaId = "insignia_kaku_lotus",
        )
        val turboOwned = listOf(OwnedRanger(rangerId = "turbo_red", unlocked = true, level = 20L))
        val veteranStats = ProfileCatalog.computeStats(veteranProfile, turboOwned, emptyList())
        val veteranUnlocked = ProfileCatalog.unlockedInsignias(veteranStats).map { it.id }.toSet()

        assertTrue("Master Kaku insignia must unlock at Lv. 60", "insignia_kaku_lotus" in veteranUnlocked)
        assertTrue("Master Zordon insignia must unlock via unlockedCosmeticIds", "insignia_zordon" in veteranUnlocked)
        assertTrue("Turbo insignia must unlock when owning a Turbo Ranger", "insignia_turbo_overdrive" in veteranUnlocked)
        assertNull(ProfileCatalog.getInsignia(""))

        // Leaderboard entry must carry equippedInsigniaId cleanly
        val lbEntry = LeaderboardValidator.buildPlayerEntry(
            profile = veteranProfile,
            rangers = turboOwned,
        )
        assertEquals("insignia_kaku_lotus", lbEntry.equippedInsigniaId)
        assertEquals("insignia_kaku_lotus", lbEntry.toWriteMap()["equippedInsigniaId"])
    }

    @Test
    fun battleTowerBackdrops_mapAllFourTowersToValidDrawables() {
        val mapped = BattleTowerId.entries.associateWith { towerBackdropRes(it) }
        assertEquals(BattleTowerId.entries.size, mapped.size)
        assertTrue(mapped.values.toSet().size >= 3)
        assertEquals(R.drawable.img_tower_bg_standard, mapped[BattleTowerId.STANDARD])
        assertEquals(R.drawable.img_tower_bg_advanced, mapped[BattleTowerId.ADVANCED])
        assertEquals(R.drawable.img_tower_bg_expert_zedd, mapped[BattleTowerId.EXPERT_LORD_ZEDD])
        assertNotNull(mapped[BattleTowerId.GALAXY_STRATOFORCE])
    }
}
