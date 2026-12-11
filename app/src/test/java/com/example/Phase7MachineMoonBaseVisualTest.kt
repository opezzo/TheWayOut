package com.example

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.test.core.app.ApplicationProvider
import com.example.combat.EnemyAnimStateCue
import com.example.combat.EnemyIntentType
import com.example.combat.MachineEnemyRole
import com.example.combat.VfxKind
import com.example.combat.vfx.CombatVfxEventBridge
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.vfx.pixel.PixelKingMondoEarSparksEffectInstance
import com.example.combat.vfx.pixel.PixelMachineMoonBaseCueEffectInstance
import com.example.combat.vfx.pixel.PixelVfxBuffer
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.OpponentTier
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.hd2d.RangerArtworkApprovalStatus
import com.example.ui.hd2d.anim.HdEnemyAnimState
import com.example.ui.hd2d.anim.HdMachineMoonBaseEnemyPackages
import com.example.ui.hd2d.anim.HdSpriteAnimController
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdSpriteAtlasStore
import com.example.ui.hd2d.anim.HdVfxCueType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class Phase7MachineMoonBaseVisualTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        HdSpriteAtlasStore.init(context)
        HdSpriteAtlasStore.clear()
        HdSpriteAnimationRegistry.clearRuntimeOverrides()
    }

    @After
    fun tearDown() {
        HdSpriteAtlasStore.clear()
        HdSpriteAnimationRegistry.clearRuntimeOverrides()
    }

    @Test
    fun p7_1_wave2And3StaticApprovedArtworkAndKingMondoPreservation() {
        // King Mondo redesigned approved sprite (Prompt 3 approved redesign matching Emperor Bacchus Wrath / King Mondo reference).
        val mondoSpec = OverhaulPipelineCatalog.resolveForEnemy("boss_king_mondo", "King Mondo")
        assertNotNull("King Mondo spec must resolve", mondoSpec)
        assertEquals("king_mondo", mondoSpec!!.enemyKey)
        assertEquals(R.drawable.img_enemy_mmb_king_mondo_option_b, mondoSpec.spriteDrawableRes)
        assertEquals("aa7e8b10a199a93ce845733ad1179665", mondoSpec.sourceMd5)
        assertEquals(RangerArtworkApprovalStatus.APPROVED_LOCKED, mondoSpec.status)

        // Giant King Mondo preserves King Mondo's exact master sprite identity.
        val giantMondoSpec = OverhaulPipelineCatalog.resolveForEnemy("giant_king_mondo", "Giant King Mondo")
        assertNotNull("Giant King Mondo spec must resolve", giantMondoSpec)
        assertEquals(R.drawable.img_enemy_mmb_king_mondo_option_b, giantMondoSpec!!.spriteDrawableRes)

        // New Wave 2 & Wave 3 non-boss enemies resolve to their distinct approved Option B sprites.
        val bombCogSpec = OverhaulPipelineCatalog.resolveForEnemy("bomb_cog", "Bomb Cog")
        assertNotNull("Bomb Cog spec must resolve", bombCogSpec)
        assertEquals(R.drawable.img_enemy_mmb_bomb_cog_option_b, bombCogSpec!!.spriteDrawableRes)
        assertEquals(RangerArtworkApprovalStatus.APPROVED_LOCKED, bombCogSpec.status)

        val droneSpec = OverhaulPipelineCatalog.resolveForEnemy("conduit_drone", "Conduit Support Drone")
        assertNotNull("Conduit Drone spec must resolve", droneSpec)
        assertEquals(R.drawable.img_enemy_mmb_conduit_drone_option_b, droneSpec!!.spriteDrawableRes)
        assertEquals(RangerArtworkApprovalStatus.APPROVED_LOCKED, droneSpec.status)

        val artillerySpec = OverhaulPipelineCatalog.resolveForEnemy("machine_artillery", "Artillery Bombardier")
        assertNotNull("Artillery spec must resolve", artillerySpec)
        assertEquals(R.drawable.img_enemy_mmb_artillery_option_b, artillerySpec!!.spriteDrawableRes)
        assertEquals(RangerArtworkApprovalStatus.APPROVED_LOCKED, artillerySpec.status)

        // Wave 3 bosses preserve their approved Option B specs.
        listOf(
            Triple("boss_sprocket", "Prince Sprocket", R.drawable.img_enemy_mmb_sprocket_option_b),
            Triple("boss_machina", "Queen Machina", R.drawable.img_enemy_mmb_machina_option_b),
            Triple("boss_archerina", "Princess Archerina", R.drawable.img_enemy_mmb_archerina_option_b),
            Triple("boss_gasket", "Prince Gasket", R.drawable.img_enemy_mmb_gasket_option_b),
            Triple("boss_klank_orbus", "Klank & Orbus", R.drawable.img_enemy_mmb_klank_orbus_option_b),
        ).forEach { (id, name, expectedRes) ->
            val spec = OverhaulPipelineCatalog.resolveForEnemy(id, name)
            assertNotNull("Spec must resolve for $name", spec)
            assertEquals("Drawable mismatch for $name", expectedRes, spec!!.spriteDrawableRes)
        }
    }

    @Test
    fun p7_2_allWave2And3HdAnimationPackagesRegisteredAndValid() {
        val expectedIds = setOf(
            "king_mondo",
            "giant_king_mondo",
            "bomb_cog",
            "conduit_drone",
            "prince_sprocket",
            "queen_machina",
            "princess_archerina",
            "prince_gasket",
            "klank_orbus",
            "klank_solo",
            "orbus_solo",
            "machine_artillery",
            "basic_cog",
            "cog_technician",
            "cog_operator",
            "cog_commander",
            "royal_machine_guard",
            "giant_cog_soldier",
            "golden_cog_soldier",
            "necromancer_cog_soldier",
        )
        assertEquals(expectedIds, HdSpriteAnimationRegistry.registeredEnemyEntityIds())
        assertEquals(20, HdSpriteAnimationRegistry.allEnemyPackages().size)

        // Ranger & Zord registeredEntityIds contract must not be polluted by enemy IDs.
        expectedIds.forEach { enemyId ->
            assertFalse(
                "Enemy ID $enemyId must not appear in Ranger/Zord registeredEntityIds()",
                HdSpriteAnimationRegistry.registeredEntityIds().contains(enemyId),
            )
        }

        // Validate every Wave 2–3 atlas decodes cleanly with exact pixel dimensions and valid cell bounds.
        HdSpriteAnimationRegistry.allEnemyPackages().forEach { pkg ->
            val uniqueAtlases = pkg.sequences.values.map { it.atlas }.distinctBy { it.drawableRes }
            assertTrue("Package ${pkg.entityId} must reference at least one atlas", uniqueAtlases.isNotEmpty())
            uniqueAtlases.forEach { atlasMeta ->
                val bmp = HdSpriteAtlasStore.loadAtlas(atlasMeta.drawableRes)
                assertNotNull("Atlas ${atlasMeta.resourceName} failed to decode", bmp)
                assertEquals("Width mismatch for ${atlasMeta.resourceName}", atlasMeta.atlasWidthPx, bmp!!.width)
                assertEquals("Height mismatch for ${atlasMeta.resourceName}", atlasMeta.atlasHeightPx, bmp.height)
            }
            pkg.sequences.values.forEach { seq ->
                assertTrue("Sequence ${pkg.entityId}/${seq.stateKey} must have frames", seq.frames.isNotEmpty())
                seq.frames.forEach { frame ->
                    val col = seq.atlas.cellColumn(frame.frameIndex)
                    val row = seq.atlas.cellRow(frame.frameIndex)
                    val srcX = col * seq.atlas.cellWidthPx
                    val srcY = row * seq.atlas.cellHeightPx
                    assertTrue(
                        "Frame ${frame.frameIndex} out of bounds in ${seq.atlas.resourceName}",
                        srcX >= 0 && srcY >= 0 &&
                            srcX + seq.atlas.cellWidthPx <= seq.atlas.atlasWidthPx &&
                            srcY + seq.atlas.cellHeightPx <= seq.atlas.atlasHeightPx,
                    )
                }
            }
        }
    }

    @Test
    fun p7_3_kingMondoUpsetAngryEarSparksAnimationAndDualEarPixelVfx() {
        // 1. Both King Mondo and Giant King Mondo expose dedicated ANGRY_EAR_SPARKS sequences returning to IDLE.
        val mondoPkg = HdSpriteAnimationRegistry.resolveEnemyPackage("boss_king_mondo", "King Mondo", isGiant = false)
        val giantPkg = HdSpriteAnimationRegistry.resolveEnemyPackage("boss_king_mondo", "King Mondo", isGiant = true)
        assertNotNull(mondoPkg)
        assertNotNull(giantPkg)
        assertEquals("king_mondo", mondoPkg!!.entityId)
        assertEquals("giant_king_mondo", giantPkg!!.entityId)

        // Giant King Mondo uses dedicated high-res 384x384 giant-scale cells.
        val giantSeq = giantPkg.sequenceFor(HdEnemyAnimState.ANGRY_EAR_SPARKS.stateKey)
        assertEquals(384, giantSeq.atlas.cellWidthPx)
        assertEquals(384, giantSeq.atlas.cellHeightPx)
        assertEquals(1536, giantSeq.atlas.atlasWidthPx)
        assertEquals(1536, giantSeq.atlas.atlasHeightPx)

        // Check ANGRY_EAR_SPARKS cue wiring & smooth transition back to IDLE via controller.
        val earSeq = mondoPkg.sequenceFor(HdEnemyAnimState.ANGRY_EAR_SPARKS.stateKey)
        assertFalse("ANGRY_EAR_SPARKS must be finite, non-looping", earSeq.looping)
        assertEquals(HdEnemyAnimState.IDLE.stateKey, earSeq.nextStateKey)
        assertTrue(
            "ANGRY_EAR_SPARKS must emit MONDO_EAR_SPARKS cues",
            earSeq.frames.any { it.vfxCue == HdVfxCueType.MONDO_EAR_SPARKS },
        )

        val controller = HdSpriteAnimController(mondoPkg)
        controller.play(HdEnemyAnimState.ANGRY_EAR_SPARKS, restartIfSame = true, forceInterrupt = true)
        assertEquals(HdEnemyAnimState.ANGRY_EAR_SPARKS.stateKey, controller.currentStateKey)
        // Advance past full sequence duration (~800ms) -> must transition cleanly back to IDLE.
        repeat(20) { controller.advance(60f) }
        assertEquals(HdEnemyAnimState.IDLE.stateKey, controller.currentStateKey)

        // 2. Reusable CombatVfxEventBridge + CombatVfxRegistry routing preserves 42 VfxRenderPatterns.
        assertEquals(42, VfxRenderPattern.entries.size)
        val earEvent = CombatVfxEventBridge.createKingMondoEarSparksEvent("boss_king_mondo", isGiant = false)
        assertEquals("vfx_king_mondo_ear_sparks", earEvent.explicitEffectId)
        val identity = CombatVfxRegistry.resolveIdentityContext(earEvent)
        val (resolvedSpec, _) = CombatVfxRegistry.resolveSpecForEvent(earEvent, identity)
        assertEquals("vfx_king_mondo_ear_sparks", resolvedSpec.id)

        // 3. PixelKingMondoEarSparksEffectInstance shoots visible sparks symmetrically from BOTH ears.
        val buffer = PixelVfxBuffer(160, 120)
        buffer.clear()
        val headCenter = Offset(80f, 60f)
        val effect = PixelKingMondoEarSparksEffectInstance(
            id = "test_mondo_ear_sparks",
            headCenter = headCenter,
            scale = 1.0f,
            isGiant = false,
        )
        effect.setProgress(0.45f)
        effect.render(buffer)

        var leftEarPixels = 0
        var rightEarPixels = 0
        for (y in 0 until buffer.height) {
            for (x in 0 until buffer.width) {
                val argb = buffer.getPixel(x, y)
                val alpha = (argb ushr 24) and 0xFF
                if (alpha > 20) {
                    if (x < (headCenter.x - 10f).toInt()) leftEarPixels++
                    if (x > (headCenter.x + 10f).toInt()) rightEarPixels++
                }
            }
        }
        assertTrue("Expected sparks shooting outward from LEFT ear (found $leftEarPixels px)", leftEarPixels > 25)
        assertTrue("Expected sparks shooting outward from RIGHT ear (found $rightEarPixels px)", rightEarPixels > 25)
        assertFalse("Effect should still be active at 45% progress", effect.isDone)

        // Giant-scale variant renders cleanly and finishes properly.
        val giantEffect = PixelKingMondoEarSparksEffectInstance(
            id = "test_giant_mondo_ear_sparks",
            headCenter = headCenter,
            scale = 1.15f,
            isGiant = true,
        )
        giantEffect.update(0.35f)
        buffer.clear()
        giantEffect.render(buffer)
        assertTrue("Giant ear-sparks must render active markers", giantEffect.lastFramePixelsDrawn > 0)
        giantEffect.cancel()
        assertTrue("Effect must be done after cancel()", giantEffect.isDone)
    }

    @Test
    fun p7_4_characterSpecificCombatStateAndRoleMapping() {
        // Bomb Cog resolves by role and maps 2-turn fuse countdown to MECHANIC_INTERACT with bomb fuse VFX cue.
        val bombPkg = HdSpriteAnimationRegistry.resolveEnemyPackage(
            enemyId = "enemy_f2_01",
            enemyName = "Cog Detonator",
            machineRole = MachineEnemyRole.SABOTEUR_BOMB_COG,
        )
        assertEquals("bomb_cog", bombPkg?.entityId)
        val bombState = HdSpriteAnimationRegistry.resolveEnemyState(
            hasActiveBombFuse = true,
            activeIntentType = EnemyIntentType.BOMB_COUNTDOWN,
        )
        assertEquals(HdEnemyAnimState.MECHANIC_INTERACT, bombState)
        assertTrue(
            bombPkg!!.sequenceFor(bombState.stateKey).frames.any { it.vfxCue == HdVfxCueType.ENEMY_BOMB_FUSE_TICK },
        )

        // Conduit Drone resolves by role and maps shield tether to GUARD_SHIELD.
        val dronePkg = HdSpriteAnimationRegistry.resolveEnemyPackage(
            enemyId = "enemy_f3_02",
            enemyName = "Shield Relay",
            machineRole = MachineEnemyRole.CONDUIT_SUPPORT_DRONE,
        )
        assertEquals("conduit_drone", dronePkg?.entityId)
        assertEquals(
            HdEnemyAnimState.GUARD_SHIELD,
            HdSpriteAnimationRegistry.resolveEnemyState(hasShieldTether = true),
        )

        // Artillery resolves by role and maps snipe lock to TELEGRAPH_CHARGE.
        val artilleryPkg = HdSpriteAnimationRegistry.resolveEnemyPackage(
            enemyId = "enemy_f4_03",
            enemyName = "Siege Unit",
            machineRole = MachineEnemyRole.ARTILLERY_MARKSMAN,
        )
        assertEquals("machine_artillery", artilleryPkg?.entityId)
        assertEquals(
            HdEnemyAnimState.TELEGRAPH_CHARGE,
            HdSpriteAnimationRegistry.resolveEnemyState(activeIntentType = EnemyIntentType.CROSSHAIR_MARKED_SNIPE),
        )

        // Klank & Orbus resolve paired + solo sub-packages (supporting Orbus 50% HP enlargement).
        assertEquals("klank_orbus", HdSpriteAnimationRegistry.resolveEnemyPackage("boss_klank_orbus", "Klank & Orbus")?.entityId)
        assertEquals("klank_solo", HdSpriteAnimationRegistry.resolveEnemyPackage("klank", "Klank")?.entityId)
        assertEquals("orbus_solo", HdSpriteAnimationRegistry.resolveEnemyPackage("orbus", "Orbus")?.entityId)

        // Giant King Mondo attack/collapse/angry ear-sparks state transitions.
        assertEquals(
            HdEnemyAnimState.GIANT_SWEEP,
            HdSpriteAnimationRegistry.resolveEnemyState(isAttacking = true, isGiant = true, abilityName = "Damocles Slash"),
        )
        assertEquals(
            HdEnemyAnimState.GIANT_BEAM,
            HdSpriteAnimationRegistry.resolveEnemyState(isAttacking = true, isGiant = true, vfxKind = VfxKind.SPECIAL, abilityName = "Damocles Beam"),
        )
        assertEquals(
            HdEnemyAnimState.GIANT_COLLAPSE,
            HdSpriteAnimationRegistry.resolveEnemyState(isAlive = false, isGiant = true),
        )
        assertEquals(
            HdEnemyAnimState.ANGRY_EAR_SPARKS,
            HdSpriteAnimationRegistry.resolveEnemyState(isAngryEarSparks = true, isBoss = true),
        )
        assertEquals(
            HdEnemyAnimState.INTERRUPT_STAGGER,
            HdSpriteAnimationRegistry.resolveEnemyState(isStaggered = true),
        )
        assertEquals(
            HdEnemyAnimState.VULNERABLE_EXPOSED,
            HdSpriteAnimationRegistry.resolveEnemyState(isExposed = true, enemyAnimCue = EnemyAnimStateCue.VULNERABLE_EXPOSED),
        )

        // Machine Moon Base PixelVfx cues render cleanly for key encounter mechanics.
        val cueBuffer = PixelVfxBuffer(128, 128)
        listOf(
            HdVfxCueType.ENEMY_TELEGRAPH_LOCK,
            HdVfxCueType.ENEMY_BOMB_FUSE_TICK,
            HdVfxCueType.ENEMY_SHIELD_TETHER,
            HdVfxCueType.ENEMY_INTERRUPT_SHATTER,
            HdVfxCueType.BOSS_MONOCLE_ORBITAL_BEAM,
            HdVfxCueType.BOSS_DAMOCLES_LIGHTNING,
            HdVfxCueType.ENV_CAPACITOR_ARC,
            HdVfxCueType.ENV_STEAM_VENT,
        ).forEach { cue ->
            cueBuffer.clear()
            val inst = PixelMachineMoonBaseCueEffectInstance(
                id = "cue_${cue.name}",
                cueType = cue,
                origin = Offset(92f, 64f),
                target = Offset(36f, 64f),
            )
            inst.setProgress(0.42f)
            inst.render(cueBuffer)
            val drawn = cueBuffer.pixels.count { ((it ushr 24) and 0xFF) > 10 }
            assertTrue("Expected visible VFX pixels for $cue", drawn > 10)
        }
    }

    @Test
    fun p7_5_atlasMemoryBudgetLazyPreloadAndPerEncounterDisposal() {
        val encounterPackages = listOf(
            HdMachineMoonBaseEnemyPackages.kingMondoPackage,
            HdMachineMoonBaseEnemyPackages.giantKingMondoPackage,
            HdMachineMoonBaseEnemyPackages.bombCogPackage,
            HdMachineMoonBaseEnemyPackages.conduitDronePackage,
            HdMachineMoonBaseEnemyPackages.machineArtilleryPackage,
        )
        encounterPackages.forEach { pkg ->
            HdSpriteAtlasStore.preloadSequences(pkg, listOf(HdEnemyAnimState.IDLE.stateKey))
        }
        val loadedTelemetry = HdSpriteAtlasStore.telemetry()
        assertEquals(5, loadedTelemetry.loadedAtlasCount)
        assertTrue(
            "Resident atlas bytes (${loadedTelemetry.residentBytes}) must stay within 64 MB budget",
            loadedTelemetry.residentBytes in 1L..HdSpriteAtlasStore.MAX_CACHE_BYTES.toLong(),
        )

        // Per-encounter disposal frees all encounter atlases cleanly.
        HdSpriteAtlasStore.releasePackages(encounterPackages)
        val afterDisposal = HdSpriteAtlasStore.telemetry()
        assertEquals(0, afterDisposal.loadedAtlasCount)
        assertEquals(0L, afterDisposal.residentBytes)
    }

    @Test
    fun p7_6_allSixMachineMoonBaseBossesAndFloorsIntegrateWave2And3Visuals() {
        val allFloors = listOf(
            MachineMoonBaseFloorCatalog.floor1,
            MachineMoonBaseFloorCatalog.floor2,
            MachineMoonBaseFloorCatalog.floor3,
            MachineMoonBaseFloorCatalog.floor4,
            MachineMoonBaseFloorCatalog.floor5,
            MachineMoonBaseFloorCatalog.floor6,
        )
        val totalRooms = allFloors.sumOf { it.rooms.size }
        assertTrue("Expected at least 74 Machine Moon Base rooms across 6 floors", totalRooms >= 74)

        val resolvedBossPackages = mutableSetOf<String>()
        allFloors.forEach { floor ->
            floor.rooms.values.forEach { room ->
                val mission = room.mission ?: return@forEach
                val allTemplates = mission.enemies + listOfNotNull(mission.giantBoss)
                allTemplates.forEach { enemy ->
                    val isBossUnit = enemy.tier == OpponentTier.BOSS || enemy.tier == OpponentTier.GIANT_BOSS
                    val pkg = HdSpriteAnimationRegistry.resolveEnemyPackage(
                        enemyId = enemy.id,
                        enemyName = enemy.name,
                        isGiant = enemy.isGiant,
                    )
                    if (isBossUnit) {
                        assertNotNull(
                            "Boss ${enemy.name} (${enemy.id}) on floor ${floor.floorIndex} must resolve a Wave 2–3 HD package",
                            pkg,
                        )
                        resolvedBossPackages.add(pkg!!.entityId)
                    }
                }
            }
        }
        // Verify all six Machine Empire bosses (plus Giant King Mondo) are backed by Wave 2–3 packages.
        assertTrue("Prince Sprocket missing from boss resolution", "prince_sprocket" in resolvedBossPackages)
        assertTrue("Queen Machina missing from boss resolution", "queen_machina" in resolvedBossPackages)
        assertTrue("Princess Archerina missing from boss resolution", "princess_archerina" in resolvedBossPackages)
        assertTrue("Prince Gasket missing from boss resolution", "prince_gasket" in resolvedBossPackages)
        assertTrue("Klank & Orbus missing from boss resolution", "klank_orbus" in resolvedBossPackages)
        assertTrue("King Mondo missing from boss resolution", "king_mondo" in resolvedBossPackages)
        assertTrue("Giant King Mondo missing from boss resolution", "giant_king_mondo" in resolvedBossPackages)
    }
}
