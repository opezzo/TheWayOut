package com.example

import com.example.combat.CombatUnit
import com.example.combat.VfxKind
import com.example.combat.vfx.CombatVfxEvent
import com.example.combat.vfx.CombatVfxEventType
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.VfxElementType
import com.example.combat.vfx.VfxRenderPattern
import com.example.model.GameCatalog
import com.example.model.GridPowerVfxStyle
import com.example.model.MasterId
import com.example.model.PairingStatus
import com.example.model.RangerBiographyCatalog
import com.example.model.RangerMasteryCatalog
import com.example.model.RangerModeChangeCatalog
import com.example.model.RangerMoveCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.model.SupportAffixEngine
import com.example.model.WeaponOverhaulCatalog
import com.example.model.ZordSynergyCatalog
import com.example.ui.hd2d.ApprovedRangerArtworkRegistry
import com.example.ui.hd2d.RangerArtworkApprovalStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.imageio.ImageIO

class PhantomRangerSystemTest {

    @Test
    fun phantomRangerIsRegisteredWithZordonConfirmedUnlockAndArtillatronPairing() {
        val ranger = GameCatalog.getRanger("ranger_phantom")
        assertNotNull("Phantom Ranger must exist in GameCatalog", ranger)
        assertEquals("Phantom Ranger", ranger!!.name)

        assertEquals(PairingStatus.CONFIRMED, MasterId.ZORDON.pairingStatus)
        assertEquals("ranger_phantom", MasterId.ZORDON.proposedRangerId)
        assertEquals("zord_artillatron", MasterId.ZORDON.proposedZordId)
        assertEquals(listOf("ranger_phantom"), ZordSynergyCatalog.assignedPilotIds("zord_artillatron"))

        assertTrue(RangerBiographyCatalog.hasEntry("ranger_phantom"))
        assertNotNull(RangerMasteryCatalog.uniqueAbilitiesFor("ranger_phantom"))
        assertEquals("Turbo Navigator", SignatureWeaponCatalog.weaponFor("ranger_phantom").name)
        assertTrue(
            WeaponOverhaulCatalog.ultimateFor("ranger_phantom").name.contains("Power Ruby", ignoreCase = true),
        )
    }

    @Test
    fun phantomRangerMovesAndPowerRubyBeamVfxRouteCorrectly() {
        val moves = RangerMoveCatalog.movesFor("ranger_phantom")
        assertEquals(3, moves.size)
        assertEquals("Turbo Navigator Shot", moves[0].name)
        assertEquals("Phantom Optical Cloak", moves[1].name)
        assertEquals("Power Ruby Beam", moves[2].name)
        assertEquals(GridPowerVfxStyle.POWER_RUBY_BEAM, moves[2].gridPowerVfxStyle)

        val support = SupportAffixEngine.supportMoveFor("ranger_phantom")
        assertEquals("Eltarian Stealth Shroud", support.name)

        // Verify Power Ruby Beam resolves directly to ENERGY_BEAM_CANNON with pure beam energy (not generic elemental)
        val event = CombatVfxEvent(
            eventId = 1L,
            eventType = CombatVfxEventType.ATTACK_CONNECTED,
            attackerId = "ranger_phantom",
            targetIds = listOf("enemy_0"),
            primaryColor = androidx.compose.ui.graphics.Color(0xFFDC2626),
            secondaryColor = androidx.compose.ui.graphics.Color(0xFFFCA5A5),
            vfxKind = VfxKind.GRID_POWER,
            gridPowerStyle = GridPowerVfxStyle.POWER_RUBY_BEAM,
            abilityName = "Power Ruby Beam",
        )
        val identity = CombatVfxRegistry.resolveIdentityContext(event)
        val (spec, usedFallback) = CombatVfxRegistry.resolveSpecForEvent(event, identity)
        assertEquals(false, usedFallback)
        assertEquals("vfx_energy_beam_laser", spec.id)
        assertEquals(VfxRenderPattern.ENERGY_BEAM_CANNON, spec.pattern)
        assertEquals(VfxElementType.NONE, CombatVfxRegistry.elementForGridPowerStyle(GridPowerVfxStyle.POWER_RUBY_BEAM))
    }

    @Test
    fun phantomRangerArtworkAndTranslucentInvisibleFormArePoseLockedAndApproved() {
        val baseSpec = ApprovedRangerArtworkRegistry.resolveForRanger("ranger_phantom")
        val cloakSpec = ApprovedRangerArtworkRegistry.resolveForRanger("ranger_phantom", "suit_phantom_invisible")
        assertNotNull(baseSpec)
        assertNotNull(cloakSpec)
        assertEquals(RangerArtworkApprovalStatus.APPROVED_LOCKED, baseSpec!!.status)
        assertEquals(RangerArtworkApprovalStatus.APPROVED_LOCKED, cloakSpec!!.status)
        assertEquals(R.drawable.img_ranger_phantom_option_b, baseSpec.spriteDrawableRes)
        assertEquals(R.drawable.img_suit_phantom_invisible_option_b, cloakSpec.spriteDrawableRes)
        assertEquals(R.drawable.img_weapon_phantom_option_b, baseSpec.weaponDrawableRes)
        assertEquals(R.drawable.img_helmet_phantom_option_b, baseSpec.helmetBustDrawableRes)

        // Base and Translucent Invisible Form share 1:1 identical opaque bounds for jitter-free cloaking
        val baseBounds = ApprovedRangerArtworkRegistry.spriteBoundsFor(baseSpec.spriteDrawableRes)
        val cloakBounds = ApprovedRangerArtworkRegistry.spriteBoundsFor(cloakSpec.spriteDrawableRes)
        assertEquals(baseBounds, cloakBounds)

        // Native Mode Change for Phantom Optical Cloak is innately unlocked
        val modeSpec = RangerModeChangeCatalog.specFor("ranger_phantom")
        assertNotNull(modeSpec)
        assertNull(modeSpec!!.requiresUnlockedSuitFormId)
        assertEquals("suit_phantom_invisible", modeSpec.transformedSuitFormId)
        assertEquals(GridPowerVfxStyle.POWER_RUBY_BEAM, modeSpec.alternateMoves.last().gridPowerVfxStyle)

        // Verify all 5 installed drawables exist and Invisible Form truly uses crystal translucency (semi-transparent alpha)
        val resDir = listOf(
            File("src/main/res/drawable-nodpi"),
            File("app/src/main/res/drawable-nodpi"),
        ).first { it.exists() }
        val expectedFiles = listOf(
            "img_ranger_phantom_option_b.png",
            "img_suit_phantom_invisible_option_b.png",
            "img_weapon_phantom_option_b.png",
            "img_helmet_phantom_option_b.png",
            "img_prop_phantom_power_ruby_option_b.png",
        )
        expectedFiles.forEach { name ->
            val f = File(resDir, name)
            assertTrue("Missing drawable $name", f.exists() && f.length() > 1024L)
        }
        val cloakImg = ImageIO.read(File(resDir, "img_suit_phantom_invisible_option_b.png"))
        var semiTransparentPixels = 0
        for (y in 0 until cloakImg.height step 4) {
            for (x in 0 until cloakImg.width step 4) {
                val a = (cloakImg.getRGB(x, y) ushr 24) and 0xFF
                if (a in 60..190) semiTransparentPixels++
            }
        }
        assertTrue(
            "Translucent Invisible Form must have semi-transparent crystal pixels (found $semiTransparentPixels)",
            semiTransparentPixels > 2000,
        )

        // Verify CombatUnit defaults phantomCloakTurns cleanly
        val unit = CombatUnit(
            id = "ranger_phantom",
            name = "Phantom Ranger",
            isAlly = true,
            isZord = false,
            isGiant = false,
            hp = 1000,
            maxHp = 1000,
            ep = 50,
            maxEp = 100,
            atk = 200,
            def = 150,
            spd = 140,
            primaryColor = androidx.compose.ui.graphics.Color(0xFF1A1F2B),
            accentColor = androidx.compose.ui.graphics.Color(0xFFDC2626),
        )
        assertEquals(0, unit.phantomCloakTurns)
    }
}
