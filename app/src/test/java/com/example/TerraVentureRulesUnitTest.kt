package com.example

import com.example.model.MasterId
import com.example.model.PlayerProfile
import com.example.model.TerraVentureCatalog
import com.example.ui.screens.TerraVentureSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TerraVentureRulesUnitTest {

    @Test
    fun newProfileNeverAutoAssignsAnyMaster() {
        val profile = PlayerProfile()
        assertEquals("", profile.activeMasterId)
        assertTrue(profile.committedMasterIds.isEmpty())
        assertTrue(profile.masterLevels.isEmpty())
        assertNull(MasterId.fromIdOrNull(profile.activeMasterId))

        // Every single Master is uncommitted and selectable when no Master has been chosen yet
        TerraVentureCatalog.masters.forEach { master ->
            val snap = TerraVentureCatalog.computeSnapshot(master, profile)
            assertFalse("Master ${master.id} must not be auto-committed", snap.isCommitted)
            assertTrue("Master ${master.id} must be selectable when none is committed", snap.canSwitchMaster)
            assertEquals("Uncommitted Master ${master.id} starts at level 0", 0, snap.currentLevel)
            assertEquals("Uncommitted Master ${master.id} starts at 0% completion", 0, snap.completionPercent)
        }
    }

    @Test
    fun commitmentLocksSwitchingUntil100PercentComplete() {
        val committedProfile = PlayerProfile(
            activeMasterId = MasterId.ZORDON.id,
            committedMasterIds = listOf(MasterId.ZORDON.id),
            masterLevels = mapOf(MasterId.ZORDON.id to 3L),
        )

        val zordonSnap = TerraVentureCatalog.computeSnapshot(MasterId.ZORDON, committedProfile)
        assertTrue(zordonSnap.isCommitted)
        assertFalse(zordonSnap.is100PercentComplete)
        assertEquals(3, zordonSnap.currentLevel)

        // All other 5 Masters can still be visited, but cannot be committed to until Zordon hits 100%
        TerraVentureCatalog.masters
            .filter { it != MasterId.ZORDON }
            .forEach { other ->
                val snap = TerraVentureCatalog.computeSnapshot(other, committedProfile)
                assertFalse(snap.isCommitted)
                assertFalse("Should not allow switching to ${other.id} before 100%", snap.canSwitchMaster)
            }
    }

    @Test
    fun completingCommittedMasterUnlocksSwitchingToAnyOtherMaster() {
        val masteredProfile = PlayerProfile(
            activeMasterId = MasterId.ZORDON.id,
            committedMasterIds = listOf(MasterId.ZORDON.id),
            completedMasterIds = listOf(MasterId.ZORDON.id),
            masterLevels = mapOf(MasterId.ZORDON.id to 10L),
        )

        val zordonSnap = TerraVentureCatalog.computeSnapshot(MasterId.ZORDON, masteredProfile)
        assertTrue(zordonSnap.is100PercentComplete)
        assertEquals(100, zordonSnap.completionPercent)

        TerraVentureCatalog.masters
            .filter { it != MasterId.ZORDON }
            .forEach { other ->
                val snap = TerraVentureCatalog.computeSnapshot(other, masteredProfile)
                assertTrue("Should allow switching to ${other.id} after 100% completion", snap.canSwitchMaster)
            }
    }

    @Test
    fun terraVentureTopLevelTabsExcludeRoomScopedSections() {
        val names = TerraVentureSection.entries.map { it.name }
        assertEquals(listOf("COUNCIL", "REWARD_SHOP", "LEGACY", "ARCHIVE"), names)
    }
}
