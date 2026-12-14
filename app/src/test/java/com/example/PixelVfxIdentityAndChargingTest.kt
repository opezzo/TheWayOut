package com.example

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import com.example.combat.vfx.VfxElementType
import com.example.combat.vfx.pixel.PixelVfxBuffer
import com.example.combat.vfx.pixel.PixelVfxLayer
import com.example.combat.vfx.pixel.PixelVfxOrchestrator
import com.example.combat.vfx.pixel.PixelWeaponChargingEffectInstance
import com.example.combat.vfx.pixel.VfxVisualIdentityResolver
import com.example.model.RangerSeason
import com.example.ui.hd2d.Hd2dWeaponStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PixelVfxIdentityAndChargingTest {

    @Test
    fun testVisualIdentityResolutionDefaults() {
        val resolved = VfxVisualIdentityResolver.resolve()
        assertNotNull(resolved)
        assertEquals("global_default", resolved.motifStyle)
    }

    @Test
    fun testVisualIdentityResolutionSeasonOverrides() {
        val zeoResolved = VfxVisualIdentityResolver.resolve(season = RangerSeason.ZEO)
        assertNotNull(zeoResolved)
        assertEquals("season_zeo", zeoResolved.motifStyle)

        val mysticResolved = VfxVisualIdentityResolver.resolve(season = RangerSeason.MYSTIC_FORCE)
        assertNotNull(mysticResolved)
        assertEquals("season_mystic_force", mysticResolved.motifStyle)
    }

    @Test
    fun testVisualIdentityResolutionSpecialCharacterOverrides() {
        val auricResolved = VfxVisualIdentityResolver.resolve(season = RangerSeason.ZEO, characterKey = "auric_the_conqueror")
        assertNotNull(auricResolved)
        assertEquals("special_character_char_auric", auricResolved.motifStyle)
        assertEquals(1.25f, auricResolved.scaleMultiplier, 0.01f)
    }

    @Test
    fun testWeaponChargingEffectInstanceLifecycle() {
        val charging = PixelWeaponChargingEffectInstance(
            id = "charge_1",
            center = Offset(100f, 100f),
            primaryColor = PixelVfxBuffer.argb(255, 255, 215, 0),
            secondaryColor = PixelVfxBuffer.argb(255, 0, 255, 255),
            totalDuration = 0.5f,
            scale = 1.0f
        )

        assertEquals(PixelVfxLayer.CHARACTER_ATTACHED, charging.layer)
        assertTrue(!charging.isDone)

        val buffer = PixelVfxBuffer(200, 200)
        charging.update(0.2f)
        charging.render(buffer)
        assertTrue(!charging.isDone)

        charging.update(0.35f)
        assertTrue(charging.isDone)
    }

    @Test
    fun testOrchestratorChargingIntegration() {
        val orchestrator = PixelVfxOrchestrator(200, 200)
        val charging = PixelWeaponChargingEffectInstance(
            id = "charge_orch",
            center = Offset(100f, 100f),
            primaryColor = PixelVfxBuffer.argb(255, 255, 215, 0),
            secondaryColor = PixelVfxBuffer.argb(255, 0, 255, 255),
            totalDuration = 0.5f
        )
        orchestrator.addEffect(charging)
        assertEquals(1, orchestrator.activeCount)

        orchestrator.update(0.6f)
        assertEquals(0, orchestrator.activeCount)
    }

    @Test
    fun testVisualIdentityResolutionFromContext() {
        val identity = com.example.combat.vfx.VfxIdentityContext(
            unitId = "auric_the_conqueror",
            season = RangerSeason.ZEO,
        )
        val resolved = VfxVisualIdentityResolver.resolve(identity)
        assertNotNull(resolved)
        assertEquals("special_character_char_auric", resolved.motifStyle)
        assertEquals(1.25f, resolved.scaleMultiplier, 0.01f)
    }

    @Test
    fun testZordAuraCatalogAndCompatibility() {
        val catalog = com.example.model.ProfileCatalog.zordAuraCatalog
        assertTrue(catalog.isNotEmpty())

        val defaultAura = catalog.find { it.id == com.example.model.ProfileCatalog.DEFAULT_ZORD_AURA_ID }
        assertNotNull(defaultAura)
        assertTrue(defaultAura!!.isUniversalZordAura)
        assertTrue(defaultAura.isCompatibleWithZord("zord_dino_megazord"))
        assertTrue(defaultAura.isCompatibleWithZord("zord_dragonzord"))

        val obsidian = catalog.find { it.id == "zord_skin_obsidian_gold" }
        assertNotNull(obsidian)
        assertEquals("ZORD_AURA", obsidian!!.category)
        assertTrue(obsidian.isUniversalZordAura)

        val prism = catalog.find { it.id == "zord_skin_prism_overdrive" }
        assertNotNull(prism)
        assertEquals("ZORD_AURA", prism!!.category)

        val serpentera = catalog.find { it.id == "vfx_zord_serpentera_eclipse" }
        assertNotNull(serpentera)
        assertTrue(serpentera!!.isCompatibleWithZord("zord_serpentera"))
        assertTrue(!serpentera.isCompatibleWithZord("zord_dino_megazord"))
    }

    @Test
    fun testZordAuraProfileCatalogResolutionAndBackwardCompatibility() {
        val emptyProfile = com.example.model.PlayerProfile()
        val emptyAura = com.example.model.ProfileCatalog.effectiveAuraForZord(emptyProfile, "zord_dino_megazord")
        assertEquals("", emptyAura)

        // Backward compatibility: legacy equippedZordCosmeticId applies ONLY to activeZordId when equippedZordAuras is empty
        val legacyProfile = com.example.model.PlayerProfile(
            activeZordId = "zord_dino_megazord",
            equippedZordCosmeticId = "zord_skin_obsidian_gold"
        )
        val resolvedLegacyActive = com.example.model.ProfileCatalog.effectiveAuraForZord(legacyProfile, "zord_dino_megazord")
        assertEquals("zord_skin_obsidian_gold", resolvedLegacyActive)

        // Legacy equippedZordCosmeticId MUST NOT leak/spill over to unrelated Zords
        val resolvedLegacyUnrelated = com.example.model.ProfileCatalog.effectiveAuraForZord(legacyProfile, "zord_dragonzord")
        assertEquals("", resolvedLegacyUnrelated)

        // Individual Zord and Megazord assignments are authoritative and isolated
        val perZordProfile = com.example.model.PlayerProfile(
            activeZordId = "zord_dino_megazord",
            equippedZordCosmeticId = "zord_skin_obsidian_gold",
            equippedZordAuras = mapOf(
                "zord_dino_megazord" to "zord_skin_prism_overdrive",
                "zord_thunder_megazord" to "zord_skin_obsidian_gold",
                "zord_dragonzord" to "none"
            )
        )
        assertEquals("zord_skin_prism_overdrive", com.example.model.ProfileCatalog.effectiveAuraForZord(perZordProfile, "zord_dino_megazord"))
        assertEquals("zord_skin_obsidian_gold", com.example.model.ProfileCatalog.effectiveAuraForZord(perZordProfile, "zord_thunder_megazord"))
        assertEquals("", com.example.model.ProfileCatalog.effectiveAuraForZord(perZordProfile, "zord_dragonzord"))

        // Unconfigured third Zord must remain default/empty ("") and never inherit legacy or another Zord's aura
        assertEquals("", com.example.model.ProfileCatalog.effectiveAuraForZord(perZordProfile, "zord_mastodon"))

        // Incompatible or invalid Zord aura IDs resolve safely to empty ("")
        val invalidCompatProfile = com.example.model.PlayerProfile(
            equippedZordAuras = mapOf(
                "zord_dino_megazord" to "vfx_zord_serpentera_eclipse",
                "zord_dragonzord" to "non_existent_aura_id",
                "zord_serpentera" to "vfx_zord_serpentera_eclipse"
            )
        )
        assertEquals("", com.example.model.ProfileCatalog.effectiveAuraForZord(invalidCompatProfile, "zord_dino_megazord"))
        assertEquals("", com.example.model.ProfileCatalog.effectiveAuraForZord(invalidCompatProfile, "zord_dragonzord"))
        assertEquals("vfx_zord_serpentera_eclipse", com.example.model.ProfileCatalog.effectiveAuraForZord(invalidCompatProfile, "zord_serpentera"))
    }

    @Test
    fun testDefaultAndUnequippedAurasAreFiltered() {
        assertTrue(com.example.model.ProfileCatalog.isDefaultOrEmptyAuraId(null))
        assertTrue(com.example.model.ProfileCatalog.isDefaultOrEmptyAuraId(""))
        assertTrue(com.example.model.ProfileCatalog.isDefaultOrEmptyAuraId("   "))
        assertTrue(com.example.model.ProfileCatalog.isDefaultOrEmptyAuraId("none"))
        assertTrue(com.example.model.ProfileCatalog.isDefaultOrEmptyAuraId("NONE"))
        assertTrue(com.example.model.ProfileCatalog.isDefaultOrEmptyAuraId(com.example.model.ProfileCatalog.DEFAULT_ABILITY_VFX_ID))
        assertTrue(com.example.model.ProfileCatalog.isDefaultOrEmptyAuraId(com.example.model.ProfileCatalog.DEFAULT_ZORD_AURA_ID))

        assertTrue(!com.example.model.ProfileCatalog.isDefaultOrEmptyAuraId("vfx_crimson_dragon"))
        assertTrue(!com.example.model.ProfileCatalog.isDefaultOrEmptyAuraId("zord_skin_obsidian_gold"))
        assertTrue(!com.example.model.ProfileCatalog.isDefaultOrEmptyAuraId("vfx_zord_serpentera_eclipse"))

        // Zord selector catalog filter must exclude DEFAULT_ZORD_AURA_ID so only one Standard (None) option exists
        val nonDefaultZordAuras = com.example.model.ProfileCatalog.zordAuraCatalog
            .filter { it.id != com.example.model.ProfileCatalog.DEFAULT_ZORD_AURA_ID }
        assertTrue(nonDefaultZordAuras.none { it.id == com.example.model.ProfileCatalog.DEFAULT_ZORD_AURA_ID })
        assertEquals(com.example.model.ProfileCatalog.zordAuraCatalog.size - 1, nonDefaultZordAuras.size)
    }

    @Test
    fun testLiveAuraVisualIdentityResolverIntegrationAndMotifDifferentiation() {
        // 1a. Mystic Force Green (Xander) intentionally overrides to Earth elemental ROCK_CHUNK motif
        val mysticGreenUnit = com.example.combat.CombatUnit(
            id = "mystic_green",
            name = "Mystic Force Green",
            isAlly = true,
            isZord = false,
            isGiant = false,
            hp = 1000,
            maxHp = 1000,
            ep = 50,
            maxEp = 100,
            atk = 100,
            def = 100,
            spd = 100,
            primaryColor = androidx.compose.ui.graphics.Color.Green,
            accentColor = androidx.compose.ui.graphics.Color.Yellow,
            season = RangerSeason.MYSTIC_FORCE,
            equippedAuraId = "vfx_crimson_dragon",
        )
        val mysticGreenResolved = com.example.combat.vfx.HdPixelVfxCanvasRenderer.resolvePersistentUnitAuraIdentity(
            unit = mysticGreenUnit,
            auraId = mysticGreenUnit.equippedAuraId,
        )
        assertEquals(com.example.combat.vfx.VfxParticleShape.ROCK_CHUNK, mysticGreenResolved.particleShape)
        assertTrue(mysticGreenResolved.motifStyle.contains("char_mystic_green"))

        // 1b. Mystic Force season baseline (Solaris Knight without character override) resolves STAR_CROSS and season_mystic_force motif
        val mysticSeasonUnit = mysticGreenUnit.copy(
            id = "mystic_gold",
            name = "Solaris Knight",
        )
        val mysticSeasonResolved = com.example.combat.vfx.HdPixelVfxCanvasRenderer.resolvePersistentUnitAuraIdentity(
            unit = mysticSeasonUnit,
            auraId = mysticSeasonUnit.equippedAuraId,
        )
        assertEquals(com.example.combat.vfx.VfxParticleShape.STAR_CROSS, mysticSeasonResolved.particleShape)
        assertTrue(mysticSeasonResolved.motifStyle.contains("season_mystic_force"))

        // 2. Ninja Storm Wind vs Thunder vs Green Samurai subgroup differentiation
        val windIdentity = com.example.combat.vfx.VfxIdentityContext(
            unitId = "ninja_red",
            season = RangerSeason.NINJA_STORM,
        )
        val windResolved = VfxVisualIdentityResolver.resolveForPersistentAura(
            identity = windIdentity,
            auraId = "vfx_emerald_dragon",
            cosmeticPrimary = null,
            cosmeticSecondary = null,
        )
        assertEquals(com.example.combat.vfx.VfxParticleShape.CYCLONE_RIBBON, windResolved.particleShape)

        val thunderIdentity = com.example.combat.vfx.VfxIdentityContext(
            unitId = "ninja_crimson",
            season = RangerSeason.NINJA_STORM,
        )
        val thunderResolved = VfxVisualIdentityResolver.resolveForPersistentAura(
            identity = thunderIdentity,
            auraId = "vfx_crimson_dragon",
            cosmeticPrimary = null,
            cosmeticSecondary = null,
        )
        assertEquals(com.example.combat.vfx.VfxParticleShape.JAGGED_BOLT, thunderResolved.particleShape)
        assertTrue(thunderResolved.motifStyle.contains("char_thunder"))

        // 3. Auric the Conqueror special character override (1.25f scale + HEX_SHARD)
        val auricIdentity = com.example.combat.vfx.VfxIdentityContext(
            unitId = "zeo_auric",
            season = RangerSeason.ZEO,
        )
        val auricResolved = VfxVisualIdentityResolver.resolveForPersistentAura(
            identity = auricIdentity,
            auraId = "vfx_zeo_gold_surge",
            cosmeticPrimary = androidx.compose.ui.graphics.Color(0xFFFFD700),
            cosmeticSecondary = androidx.compose.ui.graphics.Color(0xFF141414),
        )
        assertEquals(1.25f, auricResolved.scaleMultiplier, 0.01f)
        assertEquals(com.example.combat.vfx.VfxParticleShape.HEX_SHARD, auricResolved.particleShape)

        // 4. Render two distinct motif styles into PixelVfxBuffers and verify distinct pixel output
        val bufArcane = PixelVfxBuffer(160, 160)
        val bufDigital = PixelVfxBuffer(160, 160)
        val primaryArgb = PixelVfxBuffer.argb(255, 230, 30, 40)
        val secondaryArgb = PixelVfxBuffer.argb(255, 255, 215, 0)
        com.example.combat.vfx.pixel.PixelCombatLiveIntegration.renderRangerAuraToBuffer(
            buffer = bufArcane,
            center = Offset(80f, 80f),
            primaryColor = primaryArgb,
            secondaryColor = secondaryArgb,
            phase = 0.35f,
            scale = mysticSeasonResolved.scaleMultiplier,
            auraId = "vfx_crimson_dragon",
            particleShape = com.example.combat.vfx.VfxParticleShape.STAR_CROSS,
            motifStyle = "season_mystic_force",
        )
        com.example.combat.vfx.pixel.PixelCombatLiveIntegration.renderRangerAuraToBuffer(
            buffer = bufDigital,
            center = Offset(80f, 80f),
            primaryColor = primaryArgb,
            secondaryColor = secondaryArgb,
            phase = 0.35f,
            scale = mysticSeasonResolved.scaleMultiplier,
            auraId = "vfx_quantum_chronos",
            particleShape = com.example.combat.vfx.VfxParticleShape.HEX_SHARD,
            motifStyle = "season_spd",
        )
        assertTrue(bufArcane.pixels.any { it != 0 })
        assertTrue(bufDigital.pixels.any { it != 0 })
        assertTrue(
            "Arcane and Digital motif renderings must produce distinct pixel patterns",
            !bufArcane.pixels.contentEquals(bufDigital.pixels)
        )
    }

    @Test
    fun testInBattleZordFusionAndBattleStateAuraPropagation() {
        val profile = com.example.model.PlayerProfile(
            activeZordId = "zord_tyrannosaurus",
            activeCombinedZordId = "zord_dino_megazord",
            equippedAbilityVfxId = "vfx_crimson_dragon",
            equippedRangerVfx = mapOf("mmpr_red" to "vfx_crimson_dragon"),
            equippedZordAuras = mapOf(
                "zord_tyrannosaurus" to "zord_skin_obsidian_gold",
                "zord_dino_megazord" to "zord_skin_prism_overdrive"
            )
        )
        // Verify component Zord and fused Megazord resolve independent auras via visualUnitId
        val componentAura = com.example.model.ProfileCatalog.effectiveAuraForZord(profile, "zord_tyrannosaurus")
        val fusedMegazordAura = com.example.model.ProfileCatalog.effectiveAuraForZord(profile, "zord_dino_megazord")
        assertEquals("zord_skin_obsidian_gold", componentAura)
        assertEquals("zord_skin_prism_overdrive", fusedMegazordAura)

        // Verify BattleState preserves all 4 aura fields
        val state = com.example.combat.BattleState(
            mode = com.example.combat.BattleMode.GRID_DUNGEON,
            title = "Test Dungeon",
            inZordPhase = false,
            allies = emptyList(),
            enemies = emptyList(),
            activeCombo = com.example.model.GameCatalog.fallbackCombo,
            equippedZordCosmeticId = profile.equippedZordCosmeticId,
            equippedAbilityVfxId = profile.equippedAbilityVfxId,
            equippedRangerVfx = profile.equippedRangerVfx,
            equippedZordAuras = profile.equippedZordAuras,
        )
        assertEquals(profile.equippedRangerVfx, state.equippedRangerVfx)
        assertEquals(profile.equippedZordAuras, state.equippedZordAuras)
        assertEquals("zord_skin_prism_overdrive", state.equippedZordAuras["zord_dino_megazord"])
    }

    @Test
    fun testPersistentRangerAuraEffectInstance() {
        val aura = com.example.combat.vfx.pixel.PixelPersistentRangerAuraEffectInstance(
            id = "test_ranger_aura",
            entityId = "ranger_red",
            center = Offset(100f, 100f),
            primaryColor = PixelVfxBuffer.argb(255, 230, 30, 40),
            secondaryColor = PixelVfxBuffer.argb(255, 255, 215, 0),
            scale = 1.0f,
            auraId = "vfx_crimson_dragon"
        )

        assertEquals(PixelVfxLayer.BEHIND_UNIT, aura.layer)
        assertEquals(2, aura.priority)
        assertTrue(!aura.isDone)

        // Update wraps phase smoothly
        aura.update(1.0f)
        assertEquals(1.0f, aura.elapsed, 0.01f)
        aura.update(1.5f)
        assertEquals(0.5f, aura.elapsed, 0.01f) // Wrapped cycle 2.0s

        aura.updateTransform(Offset(120f, 130f), 1.2f)
        assertEquals(Offset(120f, 130f), aura.center)
        assertEquals(1.2f, aura.scale, 0.01f)

        val buffer = PixelVfxBuffer(200, 200)
        aura.render(buffer)
        val hasPixels = buffer.pixels.any { it != 0 }
        assertTrue("Buffer must contain rendered aura pixels", hasPixels)
    }

    @Test
    fun testPersistentZordAuraEffectInstance() {
        val zordAura = com.example.combat.vfx.pixel.PixelPersistentZordAuraEffectInstance(
            id = "test_zord_aura",
            entityId = "zord_dino_megazord",
            center = Offset(150f, 150f),
            primaryColor = PixelVfxBuffer.argb(255, 255, 215, 0),
            secondaryColor = PixelVfxBuffer.argb(255, 30, 30, 30),
            scale = 1.5f,
            auraId = "zord_skin_obsidian_gold",
            isMegazord = true
        )

        assertEquals(PixelVfxLayer.BEHIND_UNIT, zordAura.layer)
        assertEquals(1, zordAura.priority)
        assertTrue(!zordAura.isDone)

        // Update wraps phase smoothly
        zordAura.update(1.2f)
        assertEquals(1.2f, zordAura.elapsed, 0.01f)
        zordAura.update(1.6f)
        assertEquals(0.4f, zordAura.elapsed, 0.01f) // Wrapped cycle 2.4s

        zordAura.updateTransform(Offset(160f, 160f), 1.6f)
        assertEquals(Offset(160f, 160f), zordAura.center)
        assertEquals(1.6f, zordAura.scale, 0.01f)

        val buffer = PixelVfxBuffer(300, 300)
        zordAura.render(buffer)
        val hasPixels = buffer.pixels.any { it != 0 }
        assertTrue("Buffer must contain rendered Zord aura pixels", hasPixels)
    }

    @Test
    fun testOrchestratorPersistentAuraLifecycle() {
        val orchestrator = PixelVfxOrchestrator(300, 300)
        val zordAura = com.example.combat.vfx.pixel.PixelPersistentZordAuraEffectInstance(
            id = "orch_zord_aura",
            entityId = "zord_dino_megazord",
            center = Offset(150f, 150f),
            primaryColor = PixelVfxBuffer.argb(255, 255, 215, 0),
            secondaryColor = PixelVfxBuffer.argb(255, 30, 30, 30),
            scale = 1.5f
        )
        val rangerAura = com.example.combat.vfx.pixel.PixelPersistentRangerAuraEffectInstance(
            id = "orch_ranger_aura",
            entityId = "ranger_red",
            center = Offset(80f, 80f),
            primaryColor = PixelVfxBuffer.argb(255, 230, 30, 40),
            secondaryColor = PixelVfxBuffer.argb(255, 255, 215, 0),
            scale = 1.0f
        )

        orchestrator.addEffect(zordAura)
        orchestrator.addEffect(rangerAura)
        assertEquals(2, orchestrator.activeCount)

        orchestrator.update(0.5f)
        assertEquals(2, orchestrator.activeCount) // Persistent auras do not expire

        orchestrator.renderAll()
        val targetBuf = PixelVfxBuffer(300, 300)
        orchestrator.compositor.compositeTo(targetBuf)
        val hasPixels = targetBuf.pixels.any { it != 0 }
        assertTrue("Composited buffer must contain rendered pixels", hasPixels)
    }

    @Test
    fun testLiveForegroundPreparationChargingRenderingBloomAndStageTransitionCleanup() {
        val renderer = com.example.combat.vfx.HdPixelVfxCanvasRenderer
        renderer.resetForegroundPixelEngineForTest()
        val mgr = com.example.combat.vfx.CombatVfxManager(com.example.combat.vfx.VfxQualityPreset.HIGH)
        val inst = mgr.triggerById(
            effectId = "vfx_phys_sword_slash",
            attackerId = "mmpr_red",
            targetIds = listOf("putty_1"),
        )
        assertNotNull(inst)
        assertEquals(com.example.combat.vfx.VfxLifecycleStage.PREPARATION, inst!!.currentStage)

        val drawScope = androidx.compose.ui.graphics.drawscope.CanvasDrawScope()
        val bitmapWithBloom = android.graphics.Bitmap.createBitmap(320, 240, android.graphics.Bitmap.Config.ARGB_8888)
        val composeBitmapWithBloom = bitmapWithBloom.asImageBitmap()
        val canvasWithBloom = androidx.compose.ui.graphics.Canvas(composeBitmapWithBloom)

        // Frame 1 in Stage 1 PREPARATION
        drawScope.draw(
            density = androidx.compose.ui.unit.Density(1f),
            layoutDirection = androidx.compose.ui.unit.LayoutDirection.Ltr,
            canvas = canvasWithBloom,
            size = androidx.compose.ui.geometry.Size(320f, 240f),
        ) {
            with(renderer) {
                drawForegroundVfxPass(
                    instances = mgr.activeInstances(),
                    quality = com.example.combat.vfx.VfxQualityPreset.HIGH,
                    resolveAnchor = { if (it == "mmpr_red") Offset(80f, 120f) else Offset(240f, 120f) },
                    stageCenter = Offset(160f, 120f),
                )
            }
        }

        val chargeKeysFrame1 = renderer.activePersistentPilotKeysForTest()
            .filter { it.contains(":PREPARATION_CHARGE:") }
        assertEquals("Expected live :PREPARATION_CHARGE: instance during PREPARATION stage", 1, chargeKeysFrame1.size)
        val chargeInst = renderer.activePersistentPilotInstanceForTest(chargeKeysFrame1.first()) as PixelWeaponChargingEffectInstance
        assertEquals("Expected updateCount == 1 after Frame 1", 1, chargeInst.updateCount)

        val fgBuf = renderer.getForegroundBufferForTest(320, 240)
        val fgChargePixels = fgBuf.pixels.count { it != 0 }
        assertTrue("Expected non-zero pixel charging ring in foreground buffer (got $fgChargePixels)", fgChargePixels > 10)

        // Frame 2 in Stage 1 PREPARATION increments updateCount once more
        mgr.advanceTime(25L)
        assertEquals(com.example.combat.vfx.VfxLifecycleStage.PREPARATION, mgr.activeInstances().first().currentStage)
        drawScope.draw(
            density = androidx.compose.ui.unit.Density(1f),
            layoutDirection = androidx.compose.ui.unit.LayoutDirection.Ltr,
            canvas = canvasWithBloom,
            size = androidx.compose.ui.geometry.Size(320f, 240f),
        ) {
            with(renderer) {
                drawForegroundVfxPass(
                    instances = mgr.activeInstances(),
                    quality = com.example.combat.vfx.VfxQualityPreset.HIGH,
                    resolveAnchor = { if (it == "mmpr_red") Offset(80f, 120f) else Offset(240f, 120f) },
                    stageCenter = Offset(160f, 120f),
                )
            }
        }
        assertEquals("Expected updateCount == 2 after Frame 2", 2, chargeInst.updateCount)

        // Verify localized bloom executes when enableOuterGlowPass = true (HIGH)
        val highBloomDraws = renderer.localizedBloomDrawsLastFrame
        assertTrue(
            "Expected Stage 1 HIGH quality pass to emit localized bloom draws (got $highBloomDraws)",
            highBloomDraws > 0,
        )

        // Transition Stage 1 -> Stage 2 (EXECUTION) and verify live :PREPARATION_CHARGE: is pruned cleanly
        mgr.advanceTime((inst.durationMs * 0.25f).toLong())
        assertEquals(com.example.combat.vfx.VfxLifecycleStage.EXECUTION, mgr.activeInstances().first().currentStage)
        val bitmapStage2 = android.graphics.Bitmap.createBitmap(320, 240, android.graphics.Bitmap.Config.ARGB_8888)
        drawScope.draw(
            density = androidx.compose.ui.unit.Density(1f),
            layoutDirection = androidx.compose.ui.unit.LayoutDirection.Ltr,
            canvas = androidx.compose.ui.graphics.Canvas(bitmapStage2.asImageBitmap()),
            size = androidx.compose.ui.geometry.Size(320f, 240f),
        ) {
            with(renderer) {
                drawForegroundVfxPass(
                    instances = mgr.activeInstances(),
                    quality = com.example.combat.vfx.VfxQualityPreset.HIGH,
                    resolveAnchor = { if (it == "mmpr_red") Offset(80f, 120f) else Offset(240f, 120f) },
                    stageCenter = Offset(160f, 120f),
                )
            }
        }
        val chargeKeysStage2 = renderer.activePersistentPilotKeysForTest()
            .filter { it.contains(":PREPARATION_CHARGE:") }
        assertTrue("Expected :PREPARATION_CHARGE: to be pruned cleanly on Stage 2 transition", chargeKeysStage2.isEmpty())

        // Verify localized bloom is suppressed when enableOuterGlowPass = false (LOW)
        renderer.resetForegroundPixelEngineForTest()
        val mgrLow = com.example.combat.vfx.CombatVfxManager(com.example.combat.vfx.VfxQualityPreset.LOW)
        mgrLow.triggerById(
            effectId = "vfx_phys_sword_slash",
            attackerId = "mmpr_red",
            targetIds = listOf("putty_1"),
        )
        val bitmapNoBloom = android.graphics.Bitmap.createBitmap(320, 240, android.graphics.Bitmap.Config.ARGB_8888)
        drawScope.draw(
            density = androidx.compose.ui.unit.Density(1f),
            layoutDirection = androidx.compose.ui.unit.LayoutDirection.Ltr,
            canvas = androidx.compose.ui.graphics.Canvas(bitmapNoBloom.asImageBitmap()),
            size = androidx.compose.ui.geometry.Size(320f, 240f),
        ) {
            with(renderer) {
                drawForegroundVfxPass(
                    instances = mgrLow.activeInstances(),
                    quality = com.example.combat.vfx.VfxQualityPreset.LOW,
                    resolveAnchor = { if (it == "mmpr_red") Offset(80f, 120f) else Offset(240f, 120f) },
                    stageCenter = Offset(160f, 120f),
                )
            }
        }
        val lowBloomDraws = renderer.localizedBloomDrawsLastFrame
        assertEquals(
            "Expected Stage 1 LOW quality pass to suppress localized bloom draws",
            0,
            lowBloomDraws,
        )
        assertTrue(renderer.foregroundPixelPassDrawsLastFrame > 0)
        renderer.resetForegroundPixelEngineForTest()
    }
}


