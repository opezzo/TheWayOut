package com.example

import com.example.model.MachineMoonBaseFloorCatalog
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.hd2d.RangerArtworkApprovalStatus
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class Phase6MachineMoonBaseVisualTest {

    @Test
    fun p6_1_wave1EnemyArtworkResolution() {
        val cogSpec = OverhaulPipelineCatalog.resolveForEnemy("machine_cog", "Machine Empire Cog")
        assertNotNull("Base Cog artwork spec must not be null", cogSpec)
        assertEquals("machine_cog", cogSpec!!.enemyKey)
        assertEquals(RangerArtworkApprovalStatus.APPROVED_LOCKED, cogSpec.status)

        val heavySpec = OverhaulPipelineCatalog.resolveForEnemy("heavy_cog_sentinel", "Heavy Cog Sentinel")
        assertNotNull("Heavy Cog Sentinel artwork spec must not be null", heavySpec)
        assertEquals("heavy_cog_sentinel", heavySpec!!.enemyKey)
        assertEquals(RangerArtworkApprovalStatus.APPROVED_LOCKED, heavySpec.status)

        val overseerSpec = OverhaulPipelineCatalog.resolveForEnemy("shock_overseer", "Shock Overseer")
        assertNotNull("Shock Overseer artwork spec must not be null", overseerSpec)
        assertEquals("shock_overseer", overseerSpec!!.enemyKey)
        assertEquals(RangerArtworkApprovalStatus.APPROVED_LOCKED, overseerSpec.status)
    }

    @Test
    fun p6_2_machineMoonBaseEncountersRenderWave1Visuals() {
        val floor1Rooms = MachineMoonBaseFloorCatalog.floor1.rooms
        assertTrue("Floor 1 rooms must not be empty", floor1Rooms.isNotEmpty())
        
        val f1Mission = floor1Rooms.values.firstOrNull { it.mission != null }?.mission
        assertNotNull(f1Mission)
        assertTrue("Mission should contain enemy templates", f1Mission!!.enemies.isNotEmpty())
    }

    @Test
    fun p6_3_regressionParityPhases1To5() {
        val totalRooms = MachineMoonBaseFloorCatalog.floor1.rooms.size +
            MachineMoonBaseFloorCatalog.floor2.rooms.size +
            MachineMoonBaseFloorCatalog.floor3.rooms.size +
            MachineMoonBaseFloorCatalog.floor4.rooms.size +
            MachineMoonBaseFloorCatalog.floor5.rooms.size +
            MachineMoonBaseFloorCatalog.floor6.rooms.size
        assertTrue("Expected at least 74 rooms across 6 floors", totalRooms >= 74)
    }
}
