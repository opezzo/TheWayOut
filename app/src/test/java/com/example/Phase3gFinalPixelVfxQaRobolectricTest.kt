package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.combat.ActiveStatus
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.CombatUnit
import com.example.combat.CombatVfxState
import com.example.combat.VfxKind
import com.example.combat.vfx.CombatVfxEvent
import com.example.combat.vfx.CombatVfxEventBridge
import com.example.combat.vfx.CombatVfxEventType
import com.example.combat.vfx.CombatVfxManager
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.HdPixelVfxCanvasRenderer
import com.example.combat.vfx.HdPixelVfxCanvasRenderer.drawBackgroundVfxPass
import com.example.combat.vfx.HdPixelVfxCanvasRenderer.drawForegroundVfxPass
import com.example.combat.vfx.HdPixelVfxCanvasRenderer.drawPersistentUnitAurasPass
import com.example.combat.vfx.HdPixelVfxCanvasRenderer.drawSustainedStatusIndicatorsPass
import com.example.combat.vfx.VfxCategory
import com.example.combat.vfx.VfxQualityPreset
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.vfx.VfxSpriteSheetStore
import com.example.combat.vfx.pixel.PixelVfxBuffer
import com.example.combat.vfx.pixel.PixelVfxCompositor
import com.example.combat.vfx.pixel.PixelVfxLayer
import com.example.combat.vfx.pixel.VfxVisualIdentityResolver
import com.example.model.EnemyFaction
import com.example.model.EnemyVisualTier
import com.example.model.GameCatalog
import com.example.model.MachineWeaponCatalog
import com.example.model.RangerSeason
import com.example.model.StatusEffectType
import org.junit.After
import org.junit.Assert.assertEquals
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
class Phase3gFinalPixelVfxQaRobolectricTest {

    @Before
    fun setUp() {
        HdPixelVfxCanvasRenderer.clearCombatPassState()
        VfxSpriteSheetStore.clearCache()
    }

    @After
    fun tearDown() {
        HdPixelVfxCanvasRenderer.clearCombatPassState()
        VfxSpriteSheetStore.clearCache()
    }

    private fun makeUnit(
        id: String,
        name: String = id,
        isAlly: Boolean = true,
        isZord: Boolean = false,
        isGiant: Boolean = false,
        isMegazord: Boolean = false,
        primaryColor: Color = Color.Red,
        accentColor: Color = Color.Yellow,
        season: RangerSeason? = RangerSeason.MMPR,
        equippedAuraId: String = "",
        equippedAlternateWeaponId: String = "",
        statuses: List<ActiveStatus> = emptyList(),
        enemyTier: EnemyVisualTier = EnemyVisualTier.STANDARD,
    ): CombatUnit = CombatUnit(
        id = id,
        name = name,
        isAlly = isAlly,
        isZord = isZord,
        isGiant = isGiant,
        isMegazord = isMegazord,
        hp = 1200,
        maxHp = 1200,
        ep = 100,
        maxEp = 100,
        atk = 180,
        def = 110,
        spd = 120,
        primaryColor = primaryColor,
        accentColor = accentColor,
        season = season,
        equippedAuraId = equippedAuraId,
        equippedAlternateWeaponId = equippedAlternateWeaponId,
        statuses = statuses,
        enemyVisualTier = enemyTier,
    )

    private fun renderStageFrame(
        manager: CombatVfxManager,
        width: Int = 480,
        height: Int = 320,
        context: Context? = null,
        quality: VfxQualityPreset = VfxQualityPreset.HIGH,
        allies: List<CombatUnit> = emptyList(),
        allyPositions: List<Offset> = emptyList(),
        enemies: List<CombatUnit> = emptyList(),
        enemyPositions: List<Offset> = emptyList(),
        speedMultiplier: Int = 1,
        isPaused: Boolean = false,
        pulsePhase: Float = 0.42f,
        anchorOverrides: Map<String, Offset> = emptyMap(),
    ) {
        val targetBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(targetBitmap)
        val drawScope = CanvasDrawScope()
        val resolveAnchor: (String) -> Offset? = { unitId ->
            anchorOverrides[unitId] ?: when {
                unitId == "mmpr_blue" -> Offset(width * 0.22f, height * 0.40f)
                unitId == "mmpr_pink" -> Offset(width * 0.22f, height * 0.66f)
                unitId == "zord_dragonzord" -> Offset(width * 0.24f, height * 0.42f)
                unitId == "zord_white_falcon" -> Offset(width * 0.24f, height * 0.68f)
                unitId.startsWith("putty") || unitId.startsWith("enemy") || unitId.startsWith("boss") ->
                    Offset(width * 0.74f, height * 0.54f)
                else -> Offset(width * 0.26f, height * 0.54f)
            }
        }
        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas,
            size = Size(width.toFloat(), height.toFloat()),
        ) {
            with(HdPixelVfxCanvasRenderer) {
                drawBackgroundVfxPass(
                    instances = manager.activeInstances(),
                    quality = quality,
                    resolveAnchor = resolveAnchor,
                    stageCenter = Offset(width * 0.5f, height * 0.55f),
                )
                if (allies.isNotEmpty() && allyPositions.size == allies.size) {
                    drawPersistentUnitAurasPass(
                        units = allies,
                        unitPositions = allyPositions,
                        unitScales = allies.map { if (it.isMegazord || it.isZord || it.isGiant) 1.32f else 1.0f },
                        speedMultiplier = speedMultiplier,
                        isPaused = isPaused,
                        dt = 0.016f,
                    )
                }
                if (allies.isNotEmpty() || enemies.isNotEmpty()) {
                    drawSustainedStatusIndicatorsPass(
                        allies = allies,
                        allyPositions = allyPositions,
                        allyScales = allies.map { if (it.isMegazord || it.isZord || it.isGiant) 1.32f else 1.0f },
                        enemies = enemies,
                        enemyPositions = enemyPositions,
                        enemyScales = enemies.map { if (it.isMegazord || it.isZord || it.isGiant) 1.32f else 1.0f },
                        pulsePhase = pulsePhase,
                        safeTopPx = 24f,
                    )
                }
                drawForegroundVfxPass(
                    instances = manager.activeInstances(),
                    quality = quality,
                    resolveAnchor = resolveAnchor,
                    stageCenter = Offset(width * 0.5f, height * 0.55f),
                    spriteSheetLookup = if (context != null) {
                        { resName -> VfxSpriteSheetStore.resolve(context, resName) }
                    } else {
                        null
                    },
                )
            }
        }
    }

    @Test
    fun all42RenderPatterns_executeThroughLivePixelVfxEngineAndPopulatePixelsWithoutPngDuplicates() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val builtInSpecsByPattern = CombatVfxRegistry.builtInSpecs.groupBy { it.pattern }
        assertEquals(
            "Every one of the 42 VfxRenderPattern entries must have a built-in spec in CombatVfxRegistry.builtInSpecs",
            42,
            builtInSpecsByPattern.size,
        )

        VfxRenderPattern.entries.forEach { pattern ->
            val spec = builtInSpecsByPattern.getValue(pattern).first()
            HdPixelVfxCanvasRenderer.clearCombatPassState()

            val manager = CombatVfxManager(VfxQualityPreset.HIGH)
            val inst = manager.triggerById(
                effectId = spec.id,
                attackerId = if (pattern == VfxRenderPattern.ZORD_MISSILE_SALVO) "zord_dragonzord" else "mmpr_red",
                targetIds = listOf("putty_1", "putty_2"),
                hitCount = 3,
                enemyFaction = spec.enemyFaction ?: EnemyFaction.ZEDDS_EMPIRE,
                enemyTier = EnemyVisualTier.BOSS,
            )
            assertNotNull("Pattern $pattern (${spec.id}) must instantiate", inst)

            // Sample execution mid-window so preparation, active travel, and beams all exercise live renderers
            val sampleElapsedMs = (inst!!.durationMs * 0.45f).toLong().coerceAtLeast(140L)
            manager.advanceTime(sampleElapsedMs)

            renderStageFrame(manager = manager, context = context)

            assertEquals(
                "Pattern $pattern (${spec.id}) must never emit duplicate PNG sprite-sheet draws",
                0,
                HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame,
            )

            val fgDraws = HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame
            val bgDraws = HdPixelVfxCanvasRenderer.backgroundPixelPassDrawsLastFrame
            assertTrue(
                "Pattern $pattern (${spec.id}) must execute in PixelVfxEngine (fg=$fgDraws, bg=$bgDraws)",
                fgDraws > 0 || bgDraws > 0,
            )

            val fgHasPixels = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320).pixels.any { it != 0 }
            val bgHasPixels = HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(480, 320).pixels.any { it != 0 }
            assertTrue(
                "Pattern $pattern (${spec.id}) must rasterize non-empty PixelVfxBuffer pixels",
                fgHasPixels || bgHasPixels,
            )
        }
    }

    @Test
    fun builtInBluntCrushWave_resolvesDirectlyWithoutFallbackAndRendersInPixelVfxEngine() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val (spec, usedFallback) = CombatVfxRegistry.resolveOrFallback("vfx_phys_blunt_crush")
        assertEquals("vfx_phys_blunt_crush", spec.id)
        assertEquals(false, usedFallback)
        assertEquals(VfxCategory.VFX_01_PHYSICAL_COMBAT, spec.category)
        assertEquals(VfxRenderPattern.BLUNT_CRUSH_WAVE, spec.pattern)

        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        val spawned = manager.dispatch(
            CombatVfxEvent(
                eventId = 901L,
                eventType = CombatVfxEventType.ATTACK_CONNECTED,
                attackerId = "ninja_yellow",
                targetIds = listOf("putty_1"),
                primaryColor = Color.Yellow,
                secondaryColor = Color.White,
                explicitEffectId = "vfx_phys_blunt_crush",
            ),
        )
        assertTrue(spawned.any { it.spec.id == "vfx_phys_blunt_crush" && !it.usedFallback })
        manager.advanceTime(180L)

        renderStageFrame(manager = manager, context = context)
        assertEquals(0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)
        assertTrue(HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame > 0)
        assertTrue(HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320).pixels.any { it != 0 })
    }

    @Test
    fun all9CompositorLayers_blendInStrictDepthOrderAndSkipUntouchedEmptyLayersSafely() {
        val compositor = PixelVfxCompositor(64, 64)
        val out = PixelVfxBuffer(64, 64)

        // Draw opaque pixels across all 9 layers at shared (16, 16) in descending priority check
        PixelVfxLayer.entries.forEachIndexed { idx, layer ->
            val buf = compositor.getBuffer(layer)
            buf.setPixel(16, 16, PixelVfxBuffer.argb(255, 20 + idx * 20, 40, 200 - idx * 15))
            // Also give each layer its own isolated marker pixel
            buf.setPixel(4 + idx * 4, 8, PixelVfxBuffer.argb(255, 100 + idx * 10, 220, 90))
        }
        compositor.compositeTo(out)

        // Highest layer (LIGHTING_ATMOSPHERE, idx=8) must win at shared coordinate (16, 16)
        val topIdx = PixelVfxLayer.entries.lastIndex
        assertEquals(
            PixelVfxBuffer.argb(255, 20 + topIdx * 20, 40, 200 - topIdx * 15),
            out.getPixel(16, 16),
        )
        PixelVfxLayer.entries.forEachIndexed { idx, _ ->
            assertNotEquals("Isolated marker for layer $idx must survive", 0, out.getPixel(4 + idx * 4, 8))
        }

        // Clear all, then touch ONLY ATTACK_PATTERN; previously used layers must stay empty and unblended
        compositor.clearAll(0)
        val attackBuf = compositor.getBuffer(PixelVfxLayer.ATTACK_PATTERN)
        val attackColor = PixelVfxBuffer.argb(255, 255, 180, 0)
        attackBuf.setPixel(24, 24, attackColor)
        compositor.compositeTo(out)

        assertEquals(attackColor, out.getPixel(24, 24))
        assertEquals(0, out.getPixel(16, 16))
        assertEquals(0, out.getPixel(4, 8))
    }

    @Test
    fun multiUnitSustainedStatusPass_batchesAlliesAndEnemiesWithoutBitmapOverwriteAndClearsWhenEmpty() {
        val allyRed = makeUnit(
            id = "mmpr_red",
            statuses = listOf(ActiveStatus(StatusEffectType.ATK_UP, turnsRemaining = 2)),
        )
        val allyBlue = makeUnit(
            id = "mmpr_blue",
            statuses = listOf(ActiveStatus(StatusEffectType.SHIELD, turnsRemaining = 2)),
        )
        val enemy = makeUnit(
            id = "putty_1",
            isAlly = false,
            statuses = listOf(ActiveStatus(StatusEffectType.BURN, turnsRemaining = 3)),
        )
        val allyPositions = listOf(Offset(110f, 170f), Offset(110f, 250f))
        val enemyPositions = listOf(Offset(370f, 190f))

        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        renderStageFrame(
            manager = manager,
            allies = listOf(allyRed, allyBlue),
            allyPositions = allyPositions,
            enemies = listOf(enemy),
            enemyPositions = enemyPositions,
        )

        assertEquals(1, HdPixelVfxCanvasRenderer.statusPixelPassDrawsLastFrame)
        val statusBuf = HdPixelVfxCanvasRenderer.currentStatusBufferInstanceForTest()!!

        fun hasPixelsNear(cx: Int, cy: Int): Boolean {
            for (y in (cy - 65).coerceAtLeast(0)..(cy + 40).coerceAtMost(statusBuf.height - 1)) {
                for (x in (cx - 45).coerceAtLeast(0)..(cx + 45).coerceAtMost(statusBuf.width - 1)) {
                    if (statusBuf.getPixel(x, y) != 0) return true
                }
            }
            return false
        }

        assertTrue("First ally status indicators must persist in shared statusBuffer", hasPixelsNear(110, 170))
        assertTrue("Second ally status indicators must persist in shared statusBuffer", hasPixelsNear(110, 250))
        assertTrue("Enemy status indicators must persist in shared statusBuffer", hasPixelsNear(370, 190))

        // Clearing statuses must emit 0 draws and zero statusBuffer pixels immediately
        renderStageFrame(
            manager = manager,
            allies = listOf(allyRed.copy(statuses = emptyList()), allyBlue.copy(statuses = emptyList())),
            allyPositions = allyPositions,
            enemies = listOf(enemy.copy(statuses = emptyList())),
            enemyPositions = enemyPositions,
        )
        assertEquals(0, HdPixelVfxCanvasRenderer.statusPixelPassDrawsLastFrame)
        assertTrue(statusBuf.pixels.all { it == 0 })
    }

    @Test
    fun concurrentMultiAttackerBossMultiZordMegazordAndAuras_maintainIsolationAndCleanDisposal() {
        val dragonzord = makeUnit(
            id = "zord_dragonzord",
            isZord = true,
            isGiant = true,
            primaryColor = Color.Green,
            accentColor = Color.Yellow,
            equippedAuraId = "zord_skin_obsidian_gold",
            statuses = listOf(ActiveStatus(StatusEffectType.ATK_UP, turnsRemaining = 2)),
        )
        val whiteFalcon = makeUnit(
            id = "zord_white_falcon",
            isZord = true,
            isGiant = true,
            primaryColor = Color.White,
            accentColor = Color.Yellow,
            equippedAuraId = "zord_skin_cosmic_starlight",
        )
        val boss = makeUnit(
            id = "boss_zedd",
            isAlly = false,
            enemyTier = EnemyVisualTier.BOSS,
            statuses = listOf(ActiveStatus(StatusEffectType.BURN, turnsRemaining = 2)),
        )

        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        val zordA = manager.triggerById("vfx_zord_missile_salvo", "zord_dragonzord", listOf("boss_zedd"))!!
        val zordB = manager.triggerById("vfx_zord_energy_cannon", "zord_white_falcon", listOf("boss_zedd"))!!
        val bossShift = manager.triggerById("vfx_enemy_boss_phase_shift", "boss_zedd", listOf("zord_dragonzord", "zord_white_falcon"), enemyFaction = EnemyFaction.ZEDDS_EMPIRE)!!
        val megazord = manager.triggerById("vfx_megazord_finisher_beam", "combo_mega_dragonzord", listOf("boss_zedd"), isMegazord = true)!!

        assertEquals(4, manager.activeInstances().size)
        manager.advanceTime(320L)

        renderStageFrame(
            manager = manager,
            allies = listOf(dragonzord, whiteFalcon),
            allyPositions = listOf(Offset(115f, 134f), Offset(115f, 218f)),
            enemies = listOf(boss),
            enemyPositions = listOf(Offset(355f, 173f)),
            speedMultiplier = 2,
            anchorOverrides = mapOf(
                "boss_zedd" to Offset(355f, 173f),
                "combo_mega_dragonzord" to Offset(130f, 176f),
            ),
        )

        val fgKeys = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
        val bgKeys = HdPixelVfxCanvasRenderer.activePersistentBackgroundKeysForTest()
        assertTrue(fgKeys.any { it.startsWith("${zordA.instanceId}:") })
        assertTrue(fgKeys.any { it.startsWith("${zordB.instanceId}:") })
        assertTrue(fgKeys.any { it.startsWith("${bossShift.instanceId}:") })
        assertTrue(fgKeys.any { it.startsWith("${megazord.instanceId}:") })
        assertTrue("Boss phase shift must run background aura pass concurrently", bgKeys.any { it.startsWith("${bossShift.instanceId}:") })

        val auraBuf = HdPixelVfxCanvasRenderer.currentAuraBufferInstanceForTest()!!
        val fgBuf = HdPixelVfxCanvasRenderer.currentForegroundBufferInstanceForTest()!!
        val bgBuf = HdPixelVfxCanvasRenderer.currentBackgroundBufferInstanceForTest()!!
        assertTrue(auraBuf.pixels.any { it != 0 })
        assertTrue(fgBuf.pixels.any { it != 0 })
        assertTrue(bgBuf.pixels.any { it != 0 })

        // Resize stage cleanly without dropping active keys
        renderStageFrame(
            manager = manager,
            width = 640,
            height = 360,
            allies = listOf(dragonzord, whiteFalcon),
            allyPositions = listOf(Offset(150f, 150f), Offset(150f, 245f)),
            enemies = listOf(boss),
            enemyPositions = listOf(Offset(475f, 195f)),
            speedMultiplier = 4,
            anchorOverrides = mapOf(
                "boss_zedd" to Offset(475f, 195f),
                "combo_mega_dragonzord" to Offset(170f, 196f),
            ),
        )
        assertSame(fgBuf, HdPixelVfxCanvasRenderer.currentForegroundBufferInstanceForTest())
        assertSame(bgBuf, HdPixelVfxCanvasRenderer.currentBackgroundBufferInstanceForTest())
        assertEquals(640, fgBuf.width)
        assertEquals(360, fgBuf.height)
        assertEquals(fgKeys, HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest())

        // Combat exit / dispose cleanup clears all singleton orchestrators, keys, and buffers
        manager.clearAll()
        HdPixelVfxCanvasRenderer.clearCombatPassState()
        assertTrue(manager.activeInstances().isEmpty())
        assertTrue(HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().isEmpty())
        assertTrue(HdPixelVfxCanvasRenderer.activePersistentBackgroundKeysForTest().isEmpty())
        assertEquals(null, HdPixelVfxCanvasRenderer.currentForegroundBufferInstanceForTest())
        assertEquals(null, HdPixelVfxCanvasRenderer.currentBackgroundBufferInstanceForTest())
        assertEquals(null, HdPixelVfxCanvasRenderer.currentAuraBufferInstanceForTest())
        assertEquals(null, HdPixelVfxCanvasRenderer.currentStatusBufferInstanceForTest())
    }

    @Test
    fun bridgeIdentityInheritance_andAlternateWeaponResolution_preserveCanonAndOverrides() {
        val altWeapon = MachineWeaponCatalog.allWeapons.firstOrNull { it.rangerId == "mmpr_red" }
        assertNotNull("Expected alternate weapon fixture for mmpr_red", altWeapon)

        val rangerRed = makeUnit(
            id = "mmpr_red",
            equippedAlternateWeaponId = altWeapon!!.id,
            season = RangerSeason.MMPR,
        )
        val auric = makeUnit(
            id = "auric_the_conqueror",
            season = RangerSeason.ZEO,
            primaryColor = Color(0xFFFFD700),
            accentColor = Color(0xFFDC2626),
        )
        val enemy = makeUnit(id = "putty_1", isAlly = false, enemyTier = EnemyVisualTier.MAJOR_ELITE)
        val state = BattleState(
            mode = BattleMode.MISSION,
            title = "QA Audit",
            inZordPhase = false,
            allies = listOf(rangerRed, auric),
            enemies = listOf(enemy),
            activeCombo = GameCatalog.fallbackCombo,
        )

        val event = CombatVfxEventBridge.toPrimaryCombatEvent(
            vfx = CombatVfxState(
                id = 77L,
                kind = VfxKind.WEAPON_ABILITY,
                attackerId = "mmpr_red",
                targetIds = listOf("putty_1"),
                primaryColor = Color(0xFFFFD700),
                secondaryColor = Color(0xFF38BDF8),
            ),
            state = state,
        )
        assertEquals(CombatVfxEventType.WEAPON_ABILITY_ACTIVATED, event.eventType)
        assertEquals(altWeapon.id, event.equippedAlternateWeaponId)

        // Dispatch triggers primary weapon effect + companion summon flash
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        val spawned = manager.dispatch(event)
        assertTrue(spawned.any { it.spec.pattern == VfxRenderPattern.WEAPON_SUMMON_FLASH })

        // Auric override scales above standard Ranger
        val auricResolved = VfxVisualIdentityResolver.resolve(
            season = RangerSeason.ZEO,
            characterKey = "auric_the_conqueror",
        )
        assertTrue(auricResolved.scaleMultiplier >= 1.25f)

        // Explicit ability color overrides stay authoritative on custom events
        val explicitEvent = CombatVfxEvent(
            eventId = 88L,
            eventType = CombatVfxEventType.ATTACK_CONNECTED,
            attackerId = "mmpr_red",
            targetIds = listOf("putty_1"),
            primaryColor = Color.Magenta,
            secondaryColor = Color.Green,
        )
        val explicitIdentity = CombatVfxRegistry.resolveIdentityContext(explicitEvent)
        assertEquals(Color.Magenta, explicitIdentity.primaryColor)
        assertEquals(Color.Green, explicitIdentity.secondaryColor)
    }

    @Test
    fun combatSpeed1x2x4x_scalesManagerLifetimesWithoutSkippingOrStalling() {
        fun stepsToComplete(speedMultiplier: Int): Int {
            val manager = CombatVfxManager(VfxQualityPreset.HIGH)
            val inst = manager.triggerById("vfx_weapon_blaster", "mmpr_blue", listOf("putty_1"), hitCount = 3)!!
            val stepMs = 16L * speedMultiplier
            var frames = 0
            while (manager.activeInstances().isNotEmpty() && frames < 500) {
                manager.advanceTime(stepMs)
                frames++
            }
            assertTrue("Effect ${inst.spec.id} must complete cleanly", manager.activeInstances().isEmpty())
            return frames
        }

        val f1x = stepsToComplete(1)
        val f2x = stepsToComplete(2)
        val f3x = stepsToComplete(3)
        val f4x = stepsToComplete(4)

        assertTrue("2x speed ($f2x frames) must complete roughly twice as fast as 1x ($f1x frames)", f2x in (f1x / 2 - 2)..(f1x / 2 + 2))
        assertTrue("3x speed ($f3x frames) must complete roughly 3x as fast as 1x ($f1x frames)", f3x in (f1x / 3 - 2)..(f1x / 3 + 2))
        assertTrue("4x speed ($f4x frames) must complete roughly 4x as fast as 1x ($f1x frames)", f4x in (f1x / 4 - 2)..(f1x / 4 + 2))

        // Verify persistent unit aura pass renders cleanly across all 4 multipliers (UI 1x/2x/3x + engine 4x)
        val auraRanger = makeUnit(id = "mmpr_red", equippedAuraId = "vfx_crimson_dragon")
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        listOf(1, 2, 3, 4).forEach { mult ->
            renderStageFrame(
                manager = manager,
                allies = listOf(auraRanger),
                allyPositions = listOf(Offset(110f, 160f)),
                speedMultiplier = mult,
            )
            val auraBuf = HdPixelVfxCanvasRenderer.currentAuraBufferInstanceForTest()
            assertNotNull("Aura buffer must exist at ${mult}x speed", auraBuf)
            assertTrue(
                "Persistent aura pass must populate pixels at ${mult}x speed",
                auraBuf!!.pixels.any { it != 0 },
            )
        }
    }
}
