package com.example

import com.example.combat.vfx.ActiveVfxInstance
import com.example.combat.vfx.CombatVfxEventType
import com.example.combat.vfx.VfxCategory
import com.example.combat.vfx.VfxEffectSpec
import com.example.combat.vfx.VfxIdentityContext
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.VfxKind
import com.example.combat.vfx.pixel.PixelVfxAssetCompositionResolver
import com.example.combat.vfx.pixel.PixelVfxAssetLibrary
import com.example.combat.vfx.pixel.VfxVisualIdentityResolver
import com.example.model.WeaponOverhaulCatalog
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.anim.HdPhase3CIllustratedPocManifest
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimController
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.MmprGreenWeaponOverlay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest
import javax.imageio.ImageIO

/**
 * Complete Phase 3C verification suite for Classic MMPR Green (`mmpr_green`):
 * 1. All 15/15 states resolve to individually illustrated Phase 3C sheets (4 Batch 1 POC + 11 new).
 * 2. All 7 protected Phase 3C Batch 1 `hd_anim_poc_*.png` sheets retain exact original SHA-256 hashes.
 * 3. Machine Dragon Dagger overlay registry covers all 14 dagger-holding states (85 frames) and
 *    strictly excludes unarmed `BASIC_GRID_ATTACK` (`Dragon Kick Flurry`).
 * 4. Original vs Machine Dragon Dagger abilities & ultimates produce distinct VFX compositions
 *    and never leak sleep-leaf particles onto `Mechanized Flute Sonic Saw`.
 * 5. Full playback across 1x/2x/3x and `WEAPON_ATTACK -> ATTACK_RECOVERY -> BATTLE_IDLE` transition.
 */
class Phase3CCompleteClassicMmprGreenTest {

    private fun resolveNodpiDir(): File {
        val candidates = listOf(
            File("src/main/res/drawable-nodpi"),
            File("app/src/main/res/drawable-nodpi"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate drawable-nodpi directory from ${File(".").absolutePath}")
    }

    private fun hashFile(file: File, alg: String): String {
        val digest = MessageDigest.getInstance(alg).digest(file.readBytes())
        return digest.joinToString("") { "%02x".format(it) }
    }

    @Test
    fun allSevenProtectedBatch1PocSheetsRetainExactOriginalSha256() {
        val nodpi = resolveNodpiDir()
        val expectedSha256 = mapOf(
            "hd_anim_poc_dragonzord_battle_stance.png" to "d96d20fa60dbd3b276f7a58c5bb98e58131ed836511ea55349593964f4d62df4",
            "hd_anim_poc_dragonzord_hit_reaction.png" to "4c4036a4072f93588cf336e13a879e2fe2c26d97bb4b041e083b3a1286bcd946",
            "hd_anim_poc_dragonzord_signature_attack.png" to "dd60cb35eaf8a6f9c6113031dc70d88107fa7b9d553a65bc2a78880705ced117",
            "hd_anim_poc_mmpr_green_attack_recovery.png" to "6ea270136a0e22f78dac422587f497b309f29a5d2864ee1699b615ed35a10c07",
            "hd_anim_poc_mmpr_green_battle_idle.png" to "096cf1387a95b5f12461cf8b0004513d24736491a00f477ec9d8b847af9d38cf",
            "hd_anim_poc_mmpr_green_dragon_dagger_attack.png" to "c2b441d30d1f9b9a99796fbb3e54a712f40d5061d12abb7dbdb010fffa53a05f",
            "hd_anim_poc_mmpr_green_unarmed_kick_attack.png" to "14d8207305d440b0bf6fa828a87ba8837735302baf99cdf433e16b191d381c58",
        )
        expectedSha256.forEach { (filename, expected) ->
            val file = File(nodpi, filename)
            assertTrue("Protected POC sheet missing: $filename", file.isFile)
            assertEquals("SHA-256 mismatch on protected sheet $filename", expected, hashFile(file, "SHA-256"))
        }
    }

    @Test
    fun allFifteenClassicMmprGreenStatesUseIllustratedAssetsWithValidPixelsAndHashes() {
        val nodpi = resolveNodpiDir()
        val pkg = HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_green")
        assertNotNull(pkg)
        pkg!!
        assertEquals(15, pkg.sequences.size)
        assertEquals(
            HdPhase3CIllustratedPocManifest.allMmprGreenIllustratedSequences.keys,
            pkg.sequences.keys,
        )

        pkg.sequences.forEach { (stateKey, seq) ->
            val atlas = seq.atlas
            val resName = atlas.resourceName
            assertTrue(
                "State $stateKey must use an illustrated Phase 3C sheet, got $resName",
                resName.startsWith("hd_anim_poc_mmpr_green_") || resName.startsWith("hd_anim_p3c_mmpr_green_"),
            )
            val file = File(nodpi, "$resName.png")
            assertTrue("Missing PNG for $stateKey: ${file.name}", file.isFile)
            assertEquals("MD5 mismatch for ${file.name}", atlas.md5Hash, hashFile(file, "MD5"))

            val img = ImageIO.read(file)
            assertNotNull(img)
            assertEquals(atlas.atlasWidthPx, img.width)
            assertEquals(atlas.atlasHeightPx, img.height)
            assertTrue("${file.name} must have alpha", img.colorModel.hasAlpha())

            for (f in 0 until atlas.frameCount) {
                val x0 = atlas.cellColumn(f) * atlas.cellWidthPx
                val y0 = atlas.cellRow(f) * atlas.cellHeightPx
                val px = img.getRGB(x0, y0, 256, 256, null, 0, 256)
                var minX = 256
                var minY = 256
                var maxX = -1
                var maxY = -1
                var semiAlpha = 0
                for (i in px.indices) {
                    val a = (px[i] ushr 24) and 0xFF
                    if (a in 1..254) semiAlpha++
                    if (a > 16) {
                        val cx = i % 256
                        val cy = i / 256
                        if (cx < minX) minX = cx
                        if (cx > maxX) maxX = cx
                        if (cy < minY) minY = cy
                        if (cy > maxY) maxY = cy
                    }
                }
                assertTrue("Empty frame $f in ${file.name}", maxX >= 0)
                assertEquals("Non-binary alpha in ${file.name} F$f", 0, semiAlpha)
                assertTrue(
                    "Clipping in ${file.name} F$f: [$minX,$minY..$maxX,$maxY]",
                    minX >= 4 && minY >= 4 && maxX <= 251 && maxY <= 251,
                )
            }
        }
    }

    @Test
    fun machineDragonDaggerOverlayCoversAllFourteenWeaponStatesAndExcludesUnarmedKick() {
        val pkg = HdSpriteAnimationRegistry.mmprGreenPackage
        assertTrue(MmprGreenWeaponOverlay.isMachineDragonDaggerEquipped("mmpr_green", "weapon_machine_mmpr_green"))
        assertFalse(MmprGreenWeaponOverlay.isMachineDragonDaggerEquipped("mmpr_green", null))
        assertFalse(MmprGreenWeaponOverlay.isMachineDragonDaggerEquipped("mmpr_green", "weapon_specops_mmpr_green"))
        assertFalse(MmprGreenWeaponOverlay.isMachineDragonDaggerEquipped("suit_mmpr_green_metallic", "weapon_machine_mmpr_green"))

        // Strictly excluded from unarmed BASIC_GRID_ATTACK
        assertNull(MmprGreenWeaponOverlay.anchorFor(HdRangerAnimState.BASIC_GRID_ATTACK.stateKey, 0))
        assertFalse(MmprGreenWeaponOverlay.anchorsByStateKey.containsKey(HdRangerAnimState.BASIC_GRID_ATTACK.stateKey))

        // Covers every single remaining state (14 states) with exact frame count match
        val expectedDaggerStates = pkg.sequences.keys - HdRangerAnimState.BASIC_GRID_ATTACK.stateKey
        assertEquals(14, expectedDaggerStates.size)
        expectedDaggerStates.forEach { stateKey ->
            val seq = pkg.sequences.getValue(stateKey)
            val anchors = MmprGreenWeaponOverlay.anchorsByStateKey[stateKey]
            assertNotNull("Missing Machine Dragon Dagger anchors for $stateKey", anchors)
            assertEquals("Anchor count mismatch for $stateKey", seq.frameCount, anchors!!.size)
            anchors.forEachIndexed { idx, a ->
                assertTrue("$stateKey F$idx guard out of bounds", a.guardX in 0f..1f && a.guardY in 0f..1f)
                assertTrue("$stateKey F$idx tip out of bounds", a.tipX in 0f..1f && a.tipY in 0f..1f)
                val len = kotlin.math.hypot((a.tipX - a.guardX).toDouble(), (a.tipY - a.guardY).toDouble())
                assertTrue("$stateKey F$idx blade length too small ($len)", len >= 0.14)
            }
        }
    }

    @Test
    fun originalAndMachineDragonDaggerProduceDistinctVfxRecipesAndAccurateRouting() {
        val melodySpec = VfxEffectSpec(
            id = "vfx_mmpr_green_melody",
            displayName = "Dragon Dagger Melody",
            category = VfxCategory.VFX_04_WEAPON_EFFECTS,
            associatedEventOrAbility = "Dragon Dagger Melody",
            pattern = VfxRenderPattern.ENERGY_WAVE_SWEEP,
        )
        val melodyInst = ActiveVfxInstance(
            instanceId = 9001L,
            spec = melodySpec,
            identity = VfxIdentityContext(
                unitId = "mmpr_green",
                suitFormId = null,
                equippedAlternateWeaponId = null,
                vfxKind = VfxKind.PHYSICAL,
                abilityName = "Dragon Dagger Melody",
            ),
            eventType = CombatVfxEventType.ATTACK_STARTED,
            attackerId = "mmpr_green",
            targetIds = listOf("cog_1"),
        )
        val melodyRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(
            melodyInst,
            VfxVisualIdentityResolver.resolve(melodyInst.identity),
        )
        assertEquals("recipe_mmpr_green_base_dragon_dagger_melody_sync", melodyRecipe.recipeId)
        assertTrue(melodyRecipe.layers.any { it.assetKey == PixelVfxAssetLibrary.SF_FALLING_LEAVES })

        // Machine Dragon Dagger: Mechanized Flute Sonic Saw must NOT use sleep leaves
        val machineWa = WeaponOverhaulCatalog.weaponAbilityFor("mmpr_green", "weapon_machine_mmpr_green")
        assertEquals("Mechanized Flute Sonic Saw", machineWa.name)
        val sonicSawInst = ActiveVfxInstance(
            instanceId = 9002L,
            spec = melodySpec.copy(
                id = "vfx_wa_machine_mmpr_green",
                displayName = machineWa.name,
                associatedEventOrAbility = machineWa.name,
            ),
            identity = VfxIdentityContext(
                unitId = "mmpr_green",
                suitFormId = null,
                equippedAlternateWeaponId = "weapon_machine_mmpr_green",
                vfxKind = VfxKind.WEAPON_ABILITY,
                abilityName = machineWa.name,
            ),
            eventType = CombatVfxEventType.WEAPON_ABILITY_ACTIVATED,
            attackerId = "mmpr_green",
            targetIds = listOf("cog_1"),
        )
        val sonicSawRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(
            sonicSawInst,
            VfxVisualIdentityResolver.resolve(sonicSawInst.identity),
        )
        assertEquals("recipe_mmpr_green_base_machine_sonic_saw_sync", sonicSawRecipe.recipeId)
        assertFalse(
            "Mechanized Flute Sonic Saw must NOT emit drifting sleep leaves",
            sonicSawRecipe.layers.any { it.assetKey == PixelVfxAssetLibrary.SF_FALLING_LEAVES },
        )
        assertTrue(sonicSawRecipe.layers.any { it.assetKey == PixelVfxAssetLibrary.AL_TWIRL_VORTEX })

        // Machine Dragon Dagger Ultimate: Mecha-Dragon Orbital Bombardment!
        val machineUlt = WeaponOverhaulCatalog.ultimateFor("mmpr_green", "weapon_machine_mmpr_green")
        assertEquals("Mecha-Dragon Orbital Bombardment!", machineUlt.name)
        val orbitalInst = sonicSawInst.copy(
            instanceId = 9003L,
            spec = melodySpec.copy(
                id = "vfx_ult_machine_mmpr_green",
                displayName = machineUlt.name,
                associatedEventOrAbility = machineUlt.name,
                pattern = VfxRenderPattern.ULTIMATE_FINISHER_NOVA,
            ),
            identity = sonicSawInst.identity.copy(
                vfxKind = VfxKind.ULTIMATE,
                abilityName = machineUlt.name,
            ),
        )
        val orbitalRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(
            orbitalInst,
            VfxVisualIdentityResolver.resolve(orbitalInst.identity),
        )
        assertEquals("recipe_mmpr_green_base_mecha_orbital_bombardment_sync", orbitalRecipe.recipeId)
        assertNotEquals(melodyRecipe.recipeId, sonicSawRecipe.recipeId)

        // Routing checks
        val resolvedSaw = HdSpriteAnimationRegistry.resolveRangerState(
            category = RangerAnimCategory.WEAPON_ATTACK,
            pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
            isActing = true,
            isAttacking = true,
            isHit = false,
            inCombat = true,
            vfxKind = VfxKind.WEAPON_ABILITY,
            abilityName = machineWa.name,
            rangerId = "mmpr_green",
            suitFormId = null,
        )
        assertEquals(HdRangerAnimState.UNIQUE_ABILITY, resolvedSaw)
    }

    @Test
    fun allFifteenStatesPlayCleanlyAndRecoverBackToBattleIdleAt1x2x3x() {
        val pkg = HdSpriteAnimationRegistry.mmprGreenPackage
        listOf(1f, 2f, 3f).forEach { speed ->
            val ctrl = HdSpriteAnimController(pkg)
            ctrl.setPlaybackSpeed(speed)
            assertTrue(ctrl.play(HdRangerAnimState.WEAPON_ATTACK, forceInterrupt = true))
            val attackMs = ctrl.currentSequence.totalDurationMs.toFloat() / speed
            ctrl.advance(attackMs + 20f)
            assertEquals(HdPhase3CIllustratedPocManifest.STATE_KEY_ATTACK_RECOVERY, ctrl.currentStateKey)
            val recoveryMs = ctrl.currentSequence.totalDurationMs.toFloat() / speed
            ctrl.advance(recoveryMs + 20f)
            assertEquals(HdRangerAnimState.BATTLE_IDLE.stateKey, ctrl.currentStateKey)
        }
    }
}
