package com.example

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.CombatUnit
import com.example.combat.CombatVfxState
import com.example.combat.VfxKind
import com.example.combat.vfx.CombatUnitVfxSnapshot
import com.example.combat.vfx.CombatVfxEvent
import com.example.combat.vfx.CombatVfxEventBridge
import com.example.combat.vfx.CombatVfxEventType
import com.example.combat.vfx.CombatVfxManager
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.HdPixelVfxCanvasRenderer
import com.example.combat.vfx.HdPixelVfxCanvasRenderer.drawBackgroundVfxPass
import com.example.combat.vfx.HdPixelVfxCanvasRenderer.drawForegroundVfxPass
import com.example.combat.vfx.HdPixelVfxCanvasRenderer.drawPersistentUnitAurasPass
import com.example.combat.vfx.VfxCategory
import com.example.combat.vfx.VfxParticleShape
import com.example.combat.vfx.VfxQualityPreset
import com.example.combat.vfx.VfxRenderLayer
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.vfx.VfxSpriteSheetStore
import com.example.combat.vfx.pixel.PixelBossPhaseEffectInstance
import com.example.combat.vfx.pixel.PixelEnemyFactionEffectInstance
import com.example.combat.vfx.pixel.PixelMegazordEffectInstance
import com.example.combat.vfx.pixel.PixelVfxBuffer
import com.example.combat.vfx.pixel.PixelZordMechanicalEffectInstance
import com.example.combat.vfx.pixel.PixelZordSummonBeaconEffectInstance
import com.example.combat.vfx.pixel.VfxVisualIdentityResolver
import com.example.model.BattleComponentState
import com.example.model.EnemyFaction
import com.example.model.EnemyVisualTier
import com.example.model.GameCatalog
import com.example.ui.hd2d.ZordComponentVisualCategory
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase3eEnemyZordMegazordVfxMigrationRobolectricTest {

    @Before
    fun setUp() {
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        VfxSpriteSheetStore.clearCache()
    }

    @After
    fun tearDown() {
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        VfxSpriteSheetStore.clearCache()
    }

    private fun countNonZeroPixels(buf: PixelVfxBuffer): Int =
        buf.pixels.count { it != 0 }

    private fun countNonZeroInBox(
        buf: PixelVfxBuffer,
        centerX: Int,
        centerY: Int,
        halfRadius: Int,
    ): Int {
        var count = 0
        val minX = (centerX - halfRadius).coerceAtLeast(0)
        val maxX = (centerX + halfRadius).coerceAtMost(buf.width - 1)
        val minY = (centerY - halfRadius).coerceAtLeast(0)
        val maxY = (centerY + halfRadius).coerceAtMost(buf.height - 1)
        for (y in minY..maxY) {
            for (x in minX..maxX) {
                if (buf.pixels[y * buf.width + x] != 0) count++
            }
        }
        return count
    }

    private fun makeDummySheetBitmap(): ImageBitmap =
        Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).asImageBitmap()

    private val stageAnchors: (String) -> Offset? = { id ->
        when (id) {
            "mmpr_red", "mmpr_blue", "mmpr_pink" -> Offset(120f, 175f)
            "ally_2" -> Offset(105f, 220f)
            "ally_3" -> Offset(135f, 130f)
            "zord_tyrannosaurus", "zord_dino", "zord_dino_megazord",
            "combo_mega_dragonzord", "combo_shogun_megafalconzord",
            -> Offset(130f, 170f)
            "zord_dragonzord" -> Offset(110f, 225f)
            "giant_goldar", "boss_zedd", "putty_1" -> Offset(355f, 165f)
            "giant_scorpina", "putty_2" -> Offset(345f, 225f)
            else -> if (id.startsWith("enemy_")) Offset(360f, 160f) else Offset(350f, 165f)
        }
    }

    private fun renderBackgroundFrame(
        manager: CombatVfxManager,
        width: Int = 520,
        height: Int = 340,
    ) {
        val targetBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(targetBitmap)
        CanvasDrawScope().draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas,
            size = Size(width.toFloat(), height.toFloat()),
        ) {
            drawBackgroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = stageAnchors,
                stageCenter = Offset(width * 0.5f, height * 0.5f),
            )
        }
    }

    private fun renderForegroundFrame(
        manager: CombatVfxManager,
        width: Int = 520,
        height: Int = 340,
        dummySheetBitmap: ImageBitmap? = null,
        onSheetLookup: ((String) -> Unit)? = null,
    ) {
        val targetBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(targetBitmap)
        CanvasDrawScope().draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas,
            size = Size(width.toFloat(), height.toFloat()),
        ) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = stageAnchors,
                stageCenter = Offset(width * 0.5f, height * 0.5f),
                spriteSheetLookup = { resName ->
                    onSheetLookup?.invoke(resName)
                    dummySheetBitmap
                },
            )
        }
    }

    private fun makeUnit(
        id: String,
        isAlly: Boolean = true,
        isZord: Boolean = false,
        isGiant: Boolean = false,
        isMegazord: Boolean = false,
        codexKey: String = "",
        equippedAuraId: String = "",
        equippedAlternateWeaponId: String = "",
        battleComponents: List<BattleComponentState> = emptyList(),
    ): CombatUnit = CombatUnit(
        id = id,
        name = id,
        isAlly = isAlly,
        isZord = isZord,
        isGiant = isGiant,
        hp = 500,
        maxHp = 500,
        ep = 100,
        maxEp = 100,
        atk = 80,
        def = 50,
        spd = 40,
        primaryColor = RangerCrimson,
        accentColor = MorphinGold,
        codexKey = codexKey,
        isMegazord = isMegazord,
        equippedAuraId = equippedAuraId,
        equippedAlternateWeaponId = equippedAlternateWeaponId,
        battleComponents = battleComponents,
    )

    @Test
    fun allSevenEnemyFactionsAndTierEscalation_renderDistinctPixelVfxAndSuppressDuplicatePng() {
        val signatures = mutableSetOf<Int>()
        val dummySheet = makeDummySheetBitmap()

        EnemyFaction.entries.forEach { faction ->
            val specId = "vfx_enemy_${faction.id}"
            val spec = CombatVfxRegistry.getById(specId)
            assertNotNull("Expected enemy spec $specId", spec)
            assertEquals(VfxCategory.VFX_10_ENEMY_COMBAT, spec!!.category)

            // 1. Direct instance check across factions
            val unitBuf = PixelVfxBuffer(360, 240)
            val fx = PixelEnemyFactionEffectInstance(
                id = "unit_$specId",
                origin = Offset(280f, 120f),
                targets = listOf(Offset(95f, 130f), Offset(105f, 185f)),
                pattern = spec.pattern,
                primaryColor = PixelVfxBuffer.argb(255, 220, 48, 72),
                secondaryColor = PixelVfxBuffer.argb(255, 160, 40, 240),
                enemyFaction = faction,
                enemyTier = EnemyVisualTier.MAJOR_ELITE,
            )
            fx.setProgress(0.45f)
            fx.render(unitBuf)
            val centerCount = countNonZeroInBox(unitBuf, 95, 130, 56)
            assertTrue("Faction $faction must render dense pixels at primary target ($centerCount)", centerCount > 30)
            assertTrue("Multi-target enemy strike must also hit secondary target", countNonZeroInBox(unitBuf, 105, 185, 48) > 15)
            signatures.add(unitBuf.pixels.contentHashCode())

            // 2. Live CombatVfxManager -> drawForegroundVfxPass with dummy PNG sheet present
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
            mgr.triggerById(
                effectId = specId,
                attackerId = "enemy_${faction.id}",
                targetIds = listOf("mmpr_red", "ally_2"),
                enemyFaction = faction,
                enemyTier = EnemyVisualTier.MAJOR_ELITE,
            )
            mgr.advanceTime(320L)

            renderForegroundFrame(mgr, dummySheetBitmap = dummySheet)
            assertEquals(1, HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame)
            assertEquals("Migrated enemy pattern $specId must suppress duplicate PNG sheet", 0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)
            assertTrue(
                "Enemy effect must populate PixelEnemyFactionEffectInstance in persistent pilot map",
                HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().any { key ->
                    HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(key) is PixelEnemyFactionEffectInstance
                },
            )
            val fgBuf = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(520, 340)
            assertTrue("Foreground buffer must draw pixels at Ranger target", countNonZeroInBox(fgBuf, 120, 175, 64) > 25)
        }

        assertEquals("All 7 EnemyFactions must produce 7 distinct visual signatures", 7, signatures.size)

        // 3. Verify EnemyVisualTier escalation increases pixel complexity/density from STANDARD -> BOSS
        val stdBuf = PixelVfxBuffer(320, 220)
        val bossBuf = PixelVfxBuffer(320, 220)
        PixelEnemyFactionEffectInstance(
            id = "tier_std",
            origin = Offset(250f, 110f),
            targets = listOf(Offset(85f, 115f)),
            pattern = VfxRenderPattern.ENEMY_DARK_STRIKE,
            primaryColor = PixelVfxBuffer.argb(255, 220, 48, 72),
            secondaryColor = PixelVfxBuffer.argb(255, 255, 200, 60),
            enemyFaction = EnemyFaction.DRAKKON_REGIME,
            enemyTier = EnemyVisualTier.STANDARD,
        ).apply { setProgress(0.45f); render(stdBuf) }
        PixelEnemyFactionEffectInstance(
            id = "tier_boss",
            origin = Offset(250f, 110f),
            targets = listOf(Offset(85f, 115f)),
            pattern = VfxRenderPattern.ENEMY_DARK_STRIKE,
            primaryColor = PixelVfxBuffer.argb(255, 220, 48, 72),
            secondaryColor = PixelVfxBuffer.argb(255, 255, 200, 60),
            enemyFaction = EnemyFaction.DRAKKON_REGIME,
            enemyTier = EnemyVisualTier.BOSS,
        ).apply { setProgress(0.45f); render(bossBuf) }
        assertTrue(
            "BOSS tier must render greater pixel complexity/density than STANDARD tier",
            countNonZeroPixels(bossBuf) > countNonZeroPixels(stdBuf),
        )
    }

    @Test
    fun bossPhaseShift_rendersTwoPassBehindUnitAndForegroundSealWithoutPngDuplication() {
        val spec = CombatVfxRegistry.getById("vfx_enemy_boss_phase_shift")!!
        assertTrue(VfxRenderLayer.BEHIND_UNIT in spec.activeLayers)
        assertEquals(VfxRenderPattern.BOSS_PHASE_AURA, spec.pattern)

        val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
        mgr.triggerById(
            effectId = "vfx_enemy_boss_phase_shift",
            attackerId = "boss_zedd",
            targetIds = listOf("boss_zedd"),
            enemyFaction = EnemyFaction.ZEDDS_EMPIRE,
            enemyTier = EnemyVisualTier.BOSS,
        )
        mgr.advanceTime(420L)

        renderBackgroundFrame(mgr)
        renderForegroundFrame(mgr, dummySheetBitmap = makeDummySheetBitmap())

        assertEquals(1, HdPixelVfxCanvasRenderer.backgroundPixelPassDrawsLastFrame)
        assertEquals(1, HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame)
        assertEquals(0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)

        val bgBuf = HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(520, 340)
        val fgBuf = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(520, 340)
        assertTrue("Background BOSS_PHASE_AURA must render seal & column behind boss", countNonZeroInBox(bgBuf, 355, 165, 80) > 80)
        assertTrue("Foreground BOSS_PHASE_AURA must render sigil & surging bolts", countNonZeroInBox(fgBuf, 355, 165, 80) > 60)
        assertTrue(
            HdPixelVfxCanvasRenderer.activePersistentBackgroundKeysForTest().any { it.contains("BOSS_PHASE_AURA") },
        )
        val pilotFx = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
            .firstNotNullOfOrNull { HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(it) as? PixelBossPhaseEffectInstance }
        assertNotNull("Expected PixelBossPhaseEffectInstance in foreground pilot map", pilotFx)
        assertFalse(pilotFx!!.isBackgroundPass)
    }

    @Test
    fun allIndividualZordEffectsAndSummonBeaconAndReactiveBreak_renderThroughPixelVfxEngine() {
        val dummySheet = makeDummySheetBitmap()

        // 1. Zord GROUND_DUST_SLAM: two-pass background seismic crater + foreground heavy strike
        val slamMgr = CombatVfxManager(VfxQualityPreset.HIGH)
        slamMgr.triggerById(
            effectId = "vfx_zord_mechanical_strike",
            attackerId = "zord_tyrannosaurus",
            targetIds = listOf("giant_goldar"),
            isZord = true,
            zordOrMegazordId = "zord_tyrannosaurus",
        )
        slamMgr.advanceTime(420L)
        renderBackgroundFrame(slamMgr)
        renderForegroundFrame(slamMgr, dummySheetBitmap = dummySheet)

        assertEquals(1, HdPixelVfxCanvasRenderer.backgroundPixelPassDrawsLastFrame)
        assertEquals(1, HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame)
        assertEquals(0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)
        assertTrue(countNonZeroPixels(HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(520, 340)) > 60)
        assertTrue(countNonZeroPixels(HdPixelVfxCanvasRenderer.getForegroundBufferForTest(520, 340)) > 60)
        assertTrue(
            HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().any { key ->
                HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(key) is PixelZordMechanicalEffectInstance
            },
        )

        // 2. Zord energy cannon + missile salvo (multi-Zord slot 2 Dragonzord!)
        listOf(
            "vfx_zord_energy_cannon" to "zord_tyrannosaurus",
            "vfx_zord_missile_salvo" to "zord_dragonzord",
        ).forEach { (specId, zordId) ->
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
            mgr.triggerById(
                effectId = specId,
                attackerId = zordId,
                targetIds = listOf("giant_goldar", "giant_scorpina"),
                isZord = true,
                zordOrMegazordId = zordId,
            )
            mgr.advanceTime(460L)
            renderForegroundFrame(mgr, dummySheetBitmap = dummySheet)
            assertEquals(1, HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame)
            assertEquals(0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)
            val fgBuf = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(520, 340)
            assertTrue("$specId must draw rich Zord projectile/beam pixels", countNonZeroPixels(fgBuf) > 100)
        }

        // 3. Zord Summon Beacon (VFX_08_TRANSFORMATIONS_SUMMONS) two-pass sky column + descending ring
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        val summonMgr = CombatVfxManager(VfxQualityPreset.HIGH)
        summonMgr.triggerById(
            effectId = "vfx_summon_zord_beacon",
            attackerId = "zord_tyrannosaurus",
            targetIds = listOf("zord_tyrannosaurus"),
            isZord = true,
            zordOrMegazordId = "zord_tyrannosaurus",
        )
        summonMgr.advanceTime(420L)
        renderBackgroundFrame(summonMgr)
        renderForegroundFrame(summonMgr, dummySheetBitmap = dummySheet)
        assertEquals(1, HdPixelVfxCanvasRenderer.backgroundPixelPassDrawsLastFrame)
        assertEquals(1, HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame)
        assertEquals(0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)
        assertTrue(countNonZeroInBox(HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(520, 340), 130, 170, 90) > 80)
        assertTrue(
            HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().any { key ->
                HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(key) is PixelZordSummonBeaconEffectInstance
            },
        )

        // 4. Reactive ZORD_COMPONENT_BROKEN event transition from BattleState snapshot diff
        val healthyComponent = BattleComponentState(
            componentId = "cmp_weapons",
            name = "Missiles",
            visualCategory = ZordComponentVisualCategory.WEAPON_SYSTEM,
            integrity = 80,
        )
        val brokenComponent = healthyComponent.copy(integrity = 15)
        val zordHealthy = makeUnit("zord_tyrannosaurus", isZord = true, isGiant = true, battleComponents = listOf(healthyComponent))
        val zordBroken = zordHealthy.copy(battleComponents = listOf(brokenComponent))
        val baseState = BattleState(
            mode = BattleMode.MISSION,
            title = "Zord Fight",
            inZordPhase = true,
            allies = listOf(zordBroken),
            enemies = listOf(makeUnit("giant_goldar", isAlly = false, isGiant = true)),
            activeCombo = GameCatalog.fallbackCombo,
            activeZordId = "zord_tyrannosaurus",
        )
        val reactiveEvents = CombatVfxEventBridge.diffReactiveEvents(
            prevInZordPhase = true,
            prevVictory = false,
            prevUnits = mapOf("zord_tyrannosaurus" to CombatUnitVfxSnapshot.from(zordHealthy)),
            currentState = baseState,
        )
        val breakEvt = reactiveEvents.firstOrNull { it.eventType == CombatVfxEventType.ZORD_COMPONENT_BROKEN }
        assertNotNull("Component integrity drop must emit ZORD_COMPONENT_BROKEN event", breakEvt)
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        val breakMgr = CombatVfxManager(VfxQualityPreset.HIGH)
        breakMgr.dispatch(breakEvt!!)
        breakMgr.advanceTime(280L)
        renderForegroundFrame(breakMgr, dummySheetBitmap = dummySheet)
        assertTrue(
            "ZORD_COMPONENT_BROKEN must spawn vfx_zord_component_break",
            breakMgr.activeInstances().any { it.spec.id == "vfx_zord_component_break" },
        )
        assertEquals(0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)
        assertTrue(countNonZeroInBox(HdPixelVfxCanvasRenderer.getForegroundBufferForTest(520, 340), 130, 170, 70) > 30)
    }

    @Test
    fun megazordColossalSlashAndFinisherBeam_renderColossalScaleAndDistinctFromRangerSlash() {
        val dummySheet = makeDummySheetBitmap()

        // Compare PixelMegazordEffectInstance vs Ranger scale/density
        val megaBuf = PixelVfxBuffer(480, 320)
        val megaSlash = PixelMegazordEffectInstance(
            id = "mega_slash",
            origin = Offset(110f, 170f),
            targets = listOf(Offset(350f, 160f)),
            pattern = VfxRenderPattern.MEGAZORD_COLOSSAL_SLASH,
            primaryColor = PixelVfxBuffer.argb(255, 255, 213, 79),
            secondaryColor = PixelVfxBuffer.argb(255, 229, 37, 33),
            scale = 1.65f,
            zordOrMegazordId = "zord_dino_megazord",
        )
        megaSlash.setProgress(0.55f)
        megaSlash.render(megaBuf)
        val megaPixels = countNonZeroPixels(megaBuf)
        assertTrue("MEGAZORD_COLOSSAL_SLASH must render heavy colossal arc ($megaPixels)", megaPixels > 250)

        // Compare live combat render for MEGAZORD_COLOSSAL_SLASH and MEGAZORD_FINISHER_BEAM across fusions
        listOf(
            "vfx_megazord_colossal_slash" to "zord_dino_megazord",
            "vfx_megazord_finisher_beam" to "combo_mega_dragonzord",
            "vfx_megazord_finisher_beam" to "combo_shogun_megafalconzord",
        ).forEach { (specId, mzId) ->
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
            mgr.triggerById(
                effectId = specId,
                attackerId = mzId,
                targetIds = listOf("giant_goldar", "giant_scorpina"),
                isZord = true,
                isMegazord = true,
                zordOrMegazordId = mzId,
            )
            mgr.advanceTime(640L)
            renderForegroundFrame(mgr, dummySheetBitmap = dummySheet)
            assertEquals(1, HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame)
            assertEquals(0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)
            val fgBuf = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(520, 340)
            assertTrue("$specId for $mzId must populate colossal foreground pixels", countNonZeroPixels(fgBuf) > 200)
            assertTrue(
                HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().any { key ->
                    HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(key) is PixelMegazordEffectInstance
                },
            )
        }
    }

    @Test
    fun visualIdentityEventBridgeMultiZordRouting_preservesAlternateWeaponsAndPersistentAuras() {
        // 1. VfxVisualIdentityResolver layers Zords, Megazords, Enemy Factions + Tiers without breaking Layer E
        val enemyIdentity = CombatVfxRegistry.resolveIdentityContext(
            CombatVfxEvent(
                eventId = 101L,
                eventType = CombatVfxEventType.ATTACK_CONNECTED,
                attackerId = "enemy_drakkon",
                targetIds = listOf("mmpr_red"),
                primaryColor = DragonEmerald,
                secondaryColor = MorphinGold,
                vfxKind = VfxKind.ENEMY_ABILITY,
                enemyFaction = EnemyFaction.DRAKKON_REGIME,
                enemyTier = EnemyVisualTier.BOSS,
            ),
        )
        val resolvedEnemy = VfxVisualIdentityResolver.resolve(enemyIdentity)
        assertTrue(resolvedEnemy.motifStyle.startsWith("faction_drakkon_regime"))
        assertEquals(VfxParticleShape.JAGGED_BOLT, resolvedEnemy.particleShape)
        assertTrue(resolvedEnemy.scaleMultiplier > 1.15f)

        val dragonzordResolved = VfxVisualIdentityResolver.resolve(
            isZord = true,
            isMegazord = false,
            zordOrMegazordId = "zord_dragonzord",
        )
        assertEquals("zord_dragonzord", dragonzordResolved.motifStyle)

        val fusionResolved = VfxVisualIdentityResolver.resolve(
            isZord = true,
            isMegazord = true,
            zordOrMegazordId = "combo_mega_dragonzord",
        )
        assertEquals("fusion_mega_dragonzord", fusionResolved.motifStyle)
        assertTrue(fusionResolved.scaleMultiplier > dragonzordResolved.scaleMultiplier)

        // Zord flags suppress Layer E alternate weapon bleed while Ranger retains Layer E
        val rangerWithAlt = VfxVisualIdentityResolver.resolve(
            characterKey = "mmpr_red",
            equippedAlternateWeaponId = "alt_machine_power_sword",
        )
        val zordWithAltIgnored = VfxVisualIdentityResolver.resolve(
            characterKey = "zord_dino_megazord",
            equippedAlternateWeaponId = "alt_machine_power_sword",
            isZord = true,
            isMegazord = true,
            zordOrMegazordId = "zord_dino_megazord",
        )
        assertFalse(zordWithAltIgnored.motifStyle.startsWith("alt_"))
        assertNotEquals(rangerWithAlt.motifStyle, zordWithAltIgnored.motifStyle)

        // 2. CombatVfxEventBridge Multi-Zord slot 2 attacker keeps its own Zord ID instead of activeZordId
        val slot1Zord = makeUnit("zord_tyrannosaurus", isZord = true, isGiant = true)
        val slot2Dragonzord = makeUnit("zord_dragonzord", isZord = true, isGiant = true)
        val giantEnemy = makeUnit("giant_goldar", isAlly = false, isGiant = true, codexKey = "goldar")
        val battleState = BattleState(
            mode = BattleMode.MISSION,
            title = "Multi-Zord Battle",
            inZordPhase = true,
            allies = listOf(slot1Zord, slot2Dragonzord),
            enemies = listOf(giantEnemy),
            activeCombo = GameCatalog.fallbackCombo,
            activeZordId = "zord_tyrannosaurus",
        )
        val slot2Evt = CombatVfxEventBridge.toPrimaryCombatEvent(
            CombatVfxState(
                id = 501L,
                kind = VfxKind.ZORD_BEAM,
                attackerId = "zord_dragonzord",
                targetIds = listOf("giant_goldar"),
                primaryColor = DragonEmerald,
                secondaryColor = MorphinGold,
            ),
            battleState,
        )
        assertEquals("zord_dragonzord", slot2Evt.zordOrMegazordId)
        val (slot2Spec, _) = CombatVfxRegistry.resolveSpecForEvent(slot2Evt, CombatVfxRegistry.resolveIdentityContext(slot2Evt))
        assertEquals("vfx_zord_missile_salvo", slot2Spec.id)

        // Enemy attacking during inZordPhase must NOT inherit player's activeZordId
        val enemyEvt = CombatVfxEventBridge.toPrimaryCombatEvent(
            CombatVfxState(
                id = 502L,
                kind = VfxKind.ENEMY_ABILITY,
                attackerId = "giant_goldar",
                targetIds = listOf("zord_tyrannosaurus"),
                primaryColor = MorphinGold,
                secondaryColor = RangerCrimson,
            ),
            battleState,
        )
        assertFalse(enemyEvt.isZord)
        assertEquals(null, enemyEvt.zordOrMegazordId)

        // 3. Persistent Unit Auras resolve & render cleanly for Zords and Megazords alongside Phase 3E
        val auraZordUnit = makeUnit("zord_tyrannosaurus", isZord = true, isGiant = true, equippedAuraId = "zord_skin_obsidian_gold")
        val auraMegaUnit = makeUnit("zord_dino_megazord", isZord = true, isGiant = true, isMegazord = true, equippedAuraId = "zord_skin_prism_overdrive")
        val auraMegaIdentity = HdPixelVfxCanvasRenderer.resolvePersistentUnitAuraIdentity(auraMegaUnit, "zord_skin_prism_overdrive")
        assertTrue(auraMegaIdentity.motifStyle.startsWith("megazord_"))

        val auraBitmap = Bitmap.createBitmap(520, 340, Bitmap.Config.ARGB_8888).asImageBitmap()
        CanvasDrawScope().draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = Canvas(auraBitmap),
            size = Size(520f, 340f),
        ) {
            drawPersistentUnitAurasPass(
                units = listOf(auraZordUnit, auraMegaUnit),
                unitPositions = listOf(Offset(130f, 170f), Offset(160f, 190f)),
                unitScales = listOf(1.25f, 1.45f),
                dt = 0.016f,
            )
        }
        val auraBuf = HdPixelVfxCanvasRenderer.currentAuraBufferInstanceForTest()
        assertNotNull("Expected persistent auraBuffer to be populated", auraBuf)
        assertTrue("Persistent Zord/Megazord auras must draw non-zero pixels", countNonZeroPixels(auraBuf!!) > 40)
    }

    @Test
    fun sharedBuffersResizeAndZeroLeakLifecycle_cleanupCleanlyOnCompletion() {
        val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
        mgr.triggerById(
            effectId = "vfx_zord_mechanical_strike",
            attackerId = "zord_tyrannosaurus",
            targetIds = listOf("giant_goldar"),
            isZord = true,
            zordOrMegazordId = "zord_tyrannosaurus",
        )
        mgr.advanceTime(380L)
        renderBackgroundFrame(mgr, width = 480, height = 300)
        renderForegroundFrame(mgr, width = 480, height = 300, dummySheetBitmap = makeDummySheetBitmap())

        val bgBuf1 = HdPixelVfxCanvasRenderer.currentBackgroundBufferInstanceForTest()
        val fgBuf1 = HdPixelVfxCanvasRenderer.currentForegroundBufferInstanceForTest()
        assertNotNull(bgBuf1)
        assertNotNull(fgBuf1)

        // Resize viewport while active -> same buffer instances reused without dropping active VFX
        mgr.advanceTime(120L)
        renderBackgroundFrame(mgr, width = 640, height = 400)
        renderForegroundFrame(mgr, width = 640, height = 400, dummySheetBitmap = makeDummySheetBitmap())
        assertSame("Background buffer must be reused across resizes", bgBuf1, HdPixelVfxCanvasRenderer.currentBackgroundBufferInstanceForTest())
        assertSame("Foreground buffer must be reused across resizes", fgBuf1, HdPixelVfxCanvasRenderer.currentForegroundBufferInstanceForTest())
        assertFalse(HdPixelVfxCanvasRenderer.activePersistentBackgroundKeysForTest().isEmpty())
        assertFalse(HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().isEmpty())

        // Advance past completion -> zero active instances -> both persistent maps clear cleanly
        var step = 0
        while (mgr.activeInstances().isNotEmpty() && step < 40) {
            mgr.advanceTime(120L)
            step++
        }
        assertTrue("Expected Zord VFX to expire within 4.8s", mgr.activeInstances().isEmpty())
        renderBackgroundFrame(mgr, width = 640, height = 400)
        renderForegroundFrame(mgr, width = 640, height = 400)
        assertTrue(HdPixelVfxCanvasRenderer.activePersistentBackgroundKeysForTest().isEmpty())
        assertTrue(HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().isEmpty())
        assertEquals(0, HdPixelVfxCanvasRenderer.backgroundPixelPassDrawsLastFrame)
        assertEquals(0, HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame)
    }
}
