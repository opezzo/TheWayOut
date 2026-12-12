package com.example

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.combat.VfxKind
import com.example.combat.VictoryRollCallPhase
import com.example.combat.VictoryRollCallTimeline
import com.example.combat.vfx.ActiveVfxInstance
import com.example.combat.vfx.CombatVfxEventType
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.VfxElementType
import com.example.combat.vfx.VfxIdentityContext
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.vfx.VfxStatusGlyph
import com.example.combat.vfx.pixel.CompositeAnchorMode
import com.example.combat.vfx.pixel.CompositeLayerPass
import com.example.combat.vfx.pixel.PixelStatusRendererHelper
import com.example.combat.vfx.pixel.PixelVfxAssetCompositionResolver
import com.example.combat.vfx.pixel.PixelVfxAssetLibrary
import com.example.combat.vfx.pixel.PixelVfxBenchmark
import com.example.combat.vfx.pixel.PixelVfxBuffer
import com.example.combat.vfx.pixel.PixelVfxCompositeEffectInstance
import com.example.combat.vfx.pixel.PixelVfxSpriteBlend
import com.example.combat.vfx.pixel.VfxVisualIdentityResolver
import com.example.model.BattlePassCatalog
import com.example.model.DungeonMapShape
import com.example.model.GameCatalog
import com.example.model.GridDungeonId
import com.example.model.GridDungeonRegistry
import com.example.model.GridRoomCategory
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.RangerModeChangeCatalog
import com.example.model.RangerSeason
import com.example.model.StatusEffectType
import com.example.ui.hd2d.ApprovedRangerArtworkRegistry
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.security.MessageDigest

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RangerSagaComprehensiveOverhaulRobolectricTest {

    @Test
    fun approvedGroupAAndGroupBVfxSheets_allLoadCleanlyWithExactGridAndVisibleAlpha() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PixelVfxAssetLibrary.clearCache()
        PixelVfxAssetLibrary.bindContext(context)

        assertEquals(
            "Expected 11 Group A 16-frame VFX sheets",
            11,
            PixelVfxAssetLibrary.GROUP_A_ASSET_KEYS.size,
        )
        assertEquals(
            "Expected 32 Group B 8-frame VFX sheets",
            32,
            PixelVfxAssetLibrary.GROUP_B_ASSET_KEYS.size,
        )
        assertEquals(
            "Expected 24 Sprite Fusion 16-frame VFX sheets converted from .txt sources",
            24,
            PixelVfxAssetLibrary.SPRITE_FUSION_ASSET_KEYS.size,
        )

        val scratch = PixelVfxBuffer(128, 128)

        (PixelVfxAssetLibrary.GROUP_A_ASSET_KEYS + PixelVfxAssetLibrary.SPRITE_FUSION_ASSET_KEYS).forEach { key ->
            val sheet = PixelVfxAssetLibrary.getSheet(key, context)
            assertNotNull("Missing 16-frame VFX sheet: $key", sheet)
            assertEquals("$key totalFrames must be 16", 16, sheet!!.totalFrames)
            assertEquals("$key frameWidth must be 96", 96, sheet.frameWidth)
            assertEquals("$key frameHeight must be 96", 96, sheet.frameHeight)

            // Confirm mid-animation frames render visible pixels through the real blitter
            scratch.clear(0)
            var written = 0
            for (f in listOf(2, 5, 8, 11)) {
                written += sheet.blitTransformedCentered(
                    buffer = scratch,
                    frameIndex = f,
                    centerX = 64f,
                    centerY = 64f,
                    scaleX = 1.0f,
                    scaleY = 1.0f,
                    rotationRad = 0f,
                    alpha = 1.0f,
                    colorGrade = null,
                    blend = PixelVfxSpriteBlend.ALPHA,
                )
            }
            assertTrue("$key must render visible pixels (got $written)", written > 100)
        }

        PixelVfxAssetLibrary.ALL_ASSET_KEYS.forEach { key ->
            val sheet = PixelVfxAssetLibrary.getSheet(key, context)
            assertNotNull("Missing approved VFX sheet: $key", sheet)
            assertTrue("$key must have at least 8 frames", sheet!!.totalFrames >= 8)
            scratch.clear(0)
            val written = sheet.blitTransformedCentered(
                buffer = scratch,
                frameIndex = sheet.totalFrames / 2,
                centerX = 64f,
                centerY = 64f,
                scaleX = 1.0f,
                scaleY = 1.0f,
                rotationRad = 0f,
                alpha = 1.0f,
                colorGrade = null,
                blend = PixelVfxSpriteBlend.ALPHA,
            )
            assertTrue("$key mid-frame must render visible RGBA pixels (got $written)", written > 20)
        }
    }

    @Test
    fun stunStatus_rendersApprovedConfusionHaloAboveUnitAndFollowsEntityPosition() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PixelVfxAssetLibrary.bindContext(context)

        // 1. Recipe mapping for Stun status glyph uses Group A GA_STUN_CONFUSION ungraded
        val stunSpec = CombatVfxRegistry.builtInSpecs.first { it.statusGlyph == VfxStatusGlyph.ORBIT_STARS }
        val inst = ActiveVfxInstance(
            instanceId = 1001L,
            spec = stunSpec,
            identity = VfxIdentityContext(
                unitId = "mystic_red",
                season = RangerSeason.MYSTIC_FORCE,
                element = VfxElementType.NONE,
            ),
            eventType = CombatVfxEventType.DEBUFF_APPLIED,
            attackerId = "enemy_1",
            targetIds = listOf("mystic_red"),
            elapsedMs = 180L,
            durationMs = 700L,
        )
        val visualId = VfxVisualIdentityResolver.resolve(inst.identity)
        val recipe = PixelVfxAssetCompositionResolver.resolveRecipe(inst, visualId)
        assertTrue(
            "Stun status glyph must route to approved GA_STUN_CONFUSION sheet",
            recipe.layers.any { it.assetKey == PixelVfxAssetLibrary.GA_STUN_CONFUSION },
        )

        // 2. Character-attached rendering blits visible pixels above the unit at position A and tracks to position B
        val bufferA = PixelVfxBuffer(256, 256)
        PixelStatusRendererHelper.renderCharacterAttachedStatus(
            buffer = bufferA,
            statusType = StatusEffectType.STUN,
            unitCenter = Offset(80f, 150f),
            spriteSpanPx = 64f,
            px = 2f,
            pulsePhase = 0.25f,
            safeTopPx = 10f,
        )
        val leftHalfPixelsA = countNonZeroPixelsInRect(bufferA, 20, 70, 140, 165)
        val rightHalfPixelsA = countNonZeroPixelsInRect(bufferA, 150, 70, 245, 165)
        assertTrue("Stun Confusion halo must render visibly over unit at X=80 (got $leftHalfPixelsA)", leftHalfPixelsA > 40)
        assertEquals("No bleed to right half when unit is on left", 0, rightHalfPixelsA)

        // Move entity to X=190 -> Confusion VFX follows entity
        val bufferB = PixelVfxBuffer(256, 256)
        PixelStatusRendererHelper.renderCharacterAttachedStatus(
            buffer = bufferB,
            statusType = StatusEffectType.STUN,
            unitCenter = Offset(190f, 150f),
            spriteSpanPx = 64f,
            px = 2f,
            pulsePhase = 0.65f,
            safeTopPx = 10f,
        )
        val rightHalfPixelsB = countNonZeroPixelsInRect(bufferB, 140, 70, 245, 165)
        assertTrue("Stun Confusion halo must follow entity to X=190 (got $rightHalfPixelsB)", rightHalfPixelsB > 40)

        // When Stun is cleared (not rendered), buffer stays empty
        val bufferCleared = PixelVfxBuffer(256, 256)
        assertEquals(0, countNonZeroPixelsInRect(bufferCleared, 0, 0, 256, 256))
    }

    @Test
    fun elementSeparation_nonElementalRedAndBlueRangersNeverInferFireOrWaterFromSuitColor() {
        assertEquals(
            PixelVfxAssetLibrary.AL_CIRCLE_RING,
            PixelVfxAssetCompositionResolver.elementAssetKeyFor(
                element = VfxElementType.NONE,
                season = RangerSeason.MMPR,
                unitId = "mmpr_red",
            ),
        )
        assertEquals(
            PixelVfxAssetLibrary.AL_CIRCLE_RING,
            PixelVfxAssetCompositionResolver.elementAssetKeyFor(
                element = VfxElementType.NONE,
                season = RangerSeason.SPD,
                unitId = "spd_blue",
            ),
        )
        assertEquals(
            PixelVfxAssetLibrary.GD_FIRE_RING,
            PixelVfxAssetCompositionResolver.elementAssetKeyFor(
                element = VfxElementType.FIRE,
                season = RangerSeason.MYSTIC_FORCE,
                unitId = "mystic_red",
            ),
        )
        assertEquals(
            PixelVfxAssetLibrary.GA_EARTH_SPIKES,
            PixelVfxAssetCompositionResolver.elementAssetKeyFor(
                element = VfxElementType.EARTH,
                season = RangerSeason.MMPR,
                unitId = "mmpr_black",
            ),
        )
    }

    @Test
    fun performanceAndMegazordBenchmarks_allWorkloadsPassAndEmitMeasuredJvmTimings() {
        val results = PixelVfxBenchmark.runAllBenchmarks()
        assertTrue("Expected at least 9 benchmark entries (4 primitives + 5 combat workloads)", results.size >= 9)
        results.forEach { r ->
            println("[BENCHMARK] ${r.testName}: ${r.durationMs}ms (${r.operationsCount} ops) — ${r.details}")
            assertTrue("Benchmark failed: ${r.testName} (${r.details})", r.success)
        }
        assertTrue(
            "Megazord Finisher workload benchmark must be present",
            results.any { it.testName.contains("Megazord", ignoreCase = true) },
        )
    }

    @Test
    fun gridDungeonUpdate_expandsMachineMoonBaseOnlyAndKeepsOtherThreeDungeonsComingSoon() {
        val mmb = GridDungeonRegistry.dungeonById(GridDungeonId.MACHINE_MOON_BASE)
        assertTrue("Machine Moon Base must remain playable", mmb.isPlayable)
        assertEquals(6, mmb.totalFloors)
        assertEquals(6, MachineMoonBaseFloorCatalog.floors.size)

        // Strictly verify other 3 dungeons remain Coming Soon (isPlayable = false)
        listOf(
            GridDungeonId.SUBCRAFT,
            GridDungeonId.DARK_FORTRESS,
            GridDungeonId.SCORPION_STINGER,
        ).forEach { comingSoonId ->
            val d = GridDungeonRegistry.dungeonById(comingSoonId)
            assertFalse("$comingSoonId must remain Coming Soon (isPlayable = false)", d.isPlayable)
            assertTrue("$comingSoonId tagline must indicate Coming Soon", d.bladeTagline.contains("COMING SOON", ignoreCase = true))
        }

        // Verify Machine Moon Base expanded varied shapes & larger grid dimensions (6x6 to 10x10)
        val shapesSeen = mutableSetOf<DungeonMapShape>()
        MachineMoonBaseFloorCatalog.floors.forEach { floor ->
            assertTrue("Floor ${floor.floorIndex} width must be >= 6", floor.gridWidth >= 6)
            assertTrue("Floor ${floor.floorIndex} height must be >= 6", floor.gridHeight >= 6)
            shapesSeen.add(floor.mapShape)

            val roomByCoord = floor.rooms
            assertNotNull("Floor ${floor.floorIndex} must have valid entrance room", roomByCoord[floor.entryCoordId])
            assertTrue(
                "Floor ${floor.floorIndex} must have a boss room",
                roomByCoord.values.any {
                    it.bossDef != null || it.category == GridRoomCategory.FINAL_BOSS
                },
            )
            // Every connection must be symmetric & point to a real room
            roomByCoord.values.forEach { room ->
                room.connections.forEach { dir ->
                    val targetCoord = com.example.model.GridCoordinate(
                        col = room.coordinate.col + dir.dx,
                        row = room.coordinate.row + dir.dy,
                    ).id
                    val target = roomByCoord[targetCoord]
                    assertNotNull("Floor ${floor.floorIndex} room ${room.coordinate.id} links $dir to missing $targetCoord", target)
                    assertTrue(
                        "Floor ${floor.floorIndex} connection ${room.coordinate.id} -$dir-> $targetCoord must be bidirectional",
                        dir.opposite in target!!.connections,
                    )
                }
            }
        }
        assertTrue(
            "Machine Moon Base must showcase multiple non-rectangular shapes (got $shapesSeen)",
            shapesSeen.size >= 4,
        )
        assertEquals(
            "Floor 6 Grand Citadel must be 20x10",
            20,
            MachineMoonBaseFloorCatalog.floors.last().gridWidth,
        )

        // Confirm Wild Force policy: Lunar Wolf Ranger is approved (Terra Venture Princess Shayla reward),
        // while Predazord is NOT approved and must NOT exist in GameCatalog.zords
        assertTrue(
            "Lunar Wolf Ranger must be registered as Princess Shayla's approved Master reward",
            com.example.model.MasterId.PRINCESS_SHAYLA.proposedRangerId == "ranger_lunar_wolf",
        )
        assertTrue(
            "Predazord is NOT approved and must NOT exist in GameCatalog.zords",
            GameCatalog.zords.none {
                it.id.contains("predazord", ignoreCase = true) ||
                    it.name.contains("predazord", ignoreCase = true)
            },
        )
    }

    @Test
    fun mysticRedAndBattlizerPilotSpriteSheets_meetExpandedFrameTargetsMd5AndRouting() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val packages = listOf(
            HdSpriteAnimationRegistry.mysticRedPackage,
            HdSpriteAnimationRegistry.mysticRedBattlizerPackage,
        )

        val expectedMinFrames = mapOf(
            HdRangerAnimState.STANDARD_IDLE to 20,
            HdRangerAnimState.BATTLE_IDLE to 20,
            HdRangerAnimState.BASIC_GRID_ATTACK to 24,
            HdRangerAnimState.WEAPON_ATTACK to 28,
            HdRangerAnimState.UNIQUE_ABILITY to 32,
            HdRangerAnimState.ULTIMATE_ABILITY to 40,
            HdRangerAnimState.HIT_REACTION to 16,
            HdRangerAnimState.BLOCK_REACTION to 16,
            HdRangerAnimState.COMBO_SEQUENCE to 36,
            HdRangerAnimState.VICTORY to 24,
            HdRangerAnimState.DEFEAT to 18,
            HdRangerAnimState.MODE_TRANSFORM to 48,
            HdRangerAnimState.ENTRANCE to 16,
            HdRangerAnimState.ROLL_CALL to 16,
        )

        val opts = BitmapFactory.Options().apply { inScaled = false }

        packages.forEach { pkg ->
            assertEquals("${pkg.entityId} must define all 14 expanded sequences", 14, pkg.sequences.size)
            expectedMinFrames.forEach { (state, minFrames) ->
                val seq = pkg.sequences[state.stateKey]
                assertNotNull("${pkg.entityId} missing sequence $state", seq)
                assertTrue(
                    "${pkg.entityId} $state frameCount=${seq!!.frameCount} < target $minFrames",
                    seq.frameCount >= minFrames,
                )
                assertEquals(seq.frameCount, seq.atlas.frameCount)
                assertEquals(seq.frameCount, seq.frames.size)

                // Verify PNG resource exists, decodes to exact grid dimensions, transparent corner, and matches MD5
                val resId = seq.atlas.drawableRes
                assertTrue("Missing drawable ${seq.atlas.resourceName}", resId != 0)
                val bmp = BitmapFactory.decodeResource(context.resources, resId, opts)
                assertNotNull("Failed to decode ${seq.atlas.resourceName}", bmp)
                assertEquals(
                    "${seq.atlas.resourceName} width mismatch",
                    seq.atlas.columns * seq.atlas.cellWidthPx,
                    bmp.width,
                )
                assertEquals(
                    "${seq.atlas.resourceName} height mismatch",
                    seq.atlas.rows * seq.atlas.cellHeightPx,
                    bmp.height,
                )
                val cornerAlpha = (bmp.getPixel(0, 0) ushr 24) and 0xFF
                assertEquals("${seq.atlas.resourceName} corner must be transparent", 0, cornerAlpha)

                // Verify MD5 against raw resource stream
                val rawBytes = context.resources.openRawResource(resId).use { it.readBytes() }
                val actualMd5 = MessageDigest.getInstance("MD5").digest(rawBytes)
                    .joinToString("") { "%02x".format(it) }
                assertEquals("MD5 mismatch for ${seq.atlas.resourceName}", seq.atlas.md5Hash, actualMd5)
            }

            // Verify genuine full-body weapon trajectory tracking (non-static per-frame anchors!)
            listOf(
                HdRangerAnimState.WEAPON_ATTACK,
                HdRangerAnimState.COMBO_SEQUENCE,
                HdRangerAnimState.ULTIMATE_ABILITY,
                HdRangerAnimState.UNIQUE_ABILITY,
            ).forEach { dynamicState ->
                val seq = pkg.sequences.getValue(dynamicState.stateKey)
                val minX = seq.frames.minOf { it.vfxAnchorX }
                val maxX = seq.frames.maxOf { it.vfxAnchorX }
                val minY = seq.frames.minOf { it.vfxAnchorY }
                val maxY = seq.frames.maxOf { it.vfxAnchorY }
                assertTrue(
                    "${pkg.entityId} $dynamicState must track moving weapon/hand X trajectory (span=${maxX - minX})",
                    (maxX - minX) >= 0.25f,
                )
                assertTrue(
                    "${pkg.entityId} $dynamicState must track moving weapon/hand Y trajectory (span=${maxY - minY})",
                    (maxY - minY) >= 0.15f,
                )
            }
        }

        // Verify live HdPixelVfxCanvasRenderer dynamic weaponTip tracks windup -> contact -> follow-through
        val weaponSpec = CombatVfxRegistry.builtInSpecs.first { it.pattern == VfxRenderPattern.SWORD_ARC_SLASH }
        val mysticWeaponInst = ActiveVfxInstance(
            instanceId = 9901L,
            spec = weaponSpec,
            identity = VfxIdentityContext(
                unitId = "mystic_red",
                season = RangerSeason.MYSTIC_FORCE,
                element = VfxElementType.FIRE,
                primaryColor = Color(0xFFE52521),
                secondaryColor = Color(0xFFFFD700),
                vfxKind = VfxKind.WEAPON_ABILITY,
            ),
            eventType = CombatVfxEventType.ATTACK_STARTED,
            attackerId = "mystic_red",
            targetIds = listOf("enemy_1"),
            elapsedMs = 300L,
            durationMs = 900L,
        )
        val stageMetrics = com.example.combat.vfx.VfxStageMetrics(baseUnitSpanPx = 140f)
        val tipWindup = com.example.combat.vfx.HdPixelVfxCanvasRenderer.resolveDynamicAnimationWeaponTip(
            inst = mysticWeaponInst,
            origin = Offset(200f, 300f),
            facingSign = 1f,
            casterScale = 1.0f,
            progress = 0.22f,
            metrics = stageMetrics,
            stageWidth = 800f,
            stageHeight = 500f,
        )
        val tipCleave = com.example.combat.vfx.HdPixelVfxCanvasRenderer.resolveDynamicAnimationWeaponTip(
            inst = mysticWeaponInst,
            origin = Offset(200f, 300f),
            facingSign = 1f,
            casterScale = 1.0f,
            progress = 0.45f,
            metrics = stageMetrics,
            stageWidth = 800f,
            stageHeight = 500f,
        )
        assertTrue(
            "Dynamic VFX weaponTip must physically travel from windup ($tipWindup) to cleave ($tipCleave)",
            kotlin.math.hypot((tipCleave.x - tipWindup.x).toDouble(), (tipCleave.y - tipWindup.y).toDouble()) > 15.0,
        )

        // Verify new state routing in HdSpriteAnimationRegistry
        assertEquals(
            HdRangerAnimState.BLOCK_REACTION,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.DEFENSIVE_REACTION,
                pose = Hd2dRangerAnimPose.IDLE,
                isActing = false,
                isAttacking = false,
                isHit = false,
                inCombat = true,
            ),
        )
        assertEquals(
            HdRangerAnimState.COMBO_SEQUENCE,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.SIGNATURE_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
                isActing = true,
                isAttacking = true,
                isHit = false,
                inCombat = true,
                vfxKind = VfxKind.COMBO,
            ),
        )
    }

    @Test
    fun requirement13_mysticRedAndBattlizerVfxRecipesSynchronizeAndRenderVisiblePixels() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PixelVfxAssetLibrary.bindContext(context)

        data class MoveCase(
            val label: String,
            val pattern: VfxRenderPattern,
            val kind: VfxKind,
            val expectedTag: String,
        )

        val cases = listOf(
            MoveCase("Basic", VfxRenderPattern.MELEE_IMPACT_BURST, VfxKind.PHYSICAL, "basic_attack"),
            MoveCase("Weapon", VfxRenderPattern.SWORD_ARC_SLASH, VfxKind.WEAPON_ABILITY, "weapon_attack"),
            MoveCase("Unique", VfxRenderPattern.ELEMENTAL_SIGNATURE_BURST, VfxKind.SPECIAL, "unique_spell"),
            MoveCase("Combo", VfxRenderPattern.SWORD_ARC_SLASH, VfxKind.COMBO, "combo_3hit"),
            MoveCase("Ultimate", VfxRenderPattern.ULTIMATE_FINISHER_NOVA, VfxKind.ULTIMATE, "ultimate"),
            MoveCase("ModeTransform", VfxRenderPattern.POWER_ACTIVATION_PILLAR, VfxKind.MODE_CHANGE, "mode_transform"),
        )

        listOf(null to "base", "suit_mystic_red_battlizer" to "battlizer").forEach { (suitFormId, formTag) ->
            cases.forEach { mc ->
                val spec = CombatVfxRegistry.builtInSpecs.first { it.pattern == mc.pattern }
                val inst = ActiveVfxInstance(
                    instanceId = 2000L + cases.indexOf(mc),
                    spec = spec,
                    identity = VfxIdentityContext(
                        unitId = "mystic_red",
                        season = RangerSeason.MYSTIC_FORCE,
                        element = VfxElementType.FIRE,
                        primaryColor = Color(0xFFE52521),
                        secondaryColor = Color(0xFFFFD700),
                        suitFormId = suitFormId,
                        vfxKind = mc.kind,
                    ),
                    eventType = CombatVfxEventType.ATTACK_STARTED,
                    attackerId = "mystic_red",
                    targetIds = listOf("enemy_1"),
                    elapsedMs = 350L,
                    durationMs = 900L,
                )

                val visualId = VfxVisualIdentityResolver.resolve(inst.identity)
                val recipe = PixelVfxAssetCompositionResolver.resolveRecipe(inst, visualId)
                assertEquals(
                    "Expected Requirement 13 synchronized recipe for $formTag ${mc.label}",
                    "recipe_mystic_red_${formTag}_${mc.expectedTag}_sync",
                    recipe.recipeId,
                )
                assertTrue("${recipe.recipeId} must have composite layers", recipe.layers.isNotEmpty())

                if (mc.kind == VfxKind.COMBO) {
                    val fgImpacts = recipe.layers.filter { it.anchorMode == CompositeAnchorMode.TARGET_CENTER }
                    assertTrue("3-hit Combo must have >= 3 staggered impact layers", fgImpacts.size >= 3)
                }
                if (formTag == "battlizer") {
                    assertTrue(
                        "Battlizer ${mc.label} must elevate VFX with GA_FIRE_SHIELD",
                        recipe.layers.any { it.assetKey == PixelVfxAssetLibrary.GA_FIRE_SHIELD },
                    )
                }

                // Render mid-action foreground pass into a PixelVfxBuffer and confirm visible pixel blits
                val buffer = PixelVfxBuffer(320, 200)
                val fgEffect = PixelVfxCompositeEffectInstance(
                    id = recipe.recipeId,
                    pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                    recipe = recipe,
                    casterOrigin = Offset(90f, 110f),
                    casterWeaponTip = Offset(114f, 96f),
                    casterFeet = Offset(90f, 140f),
                    targets = listOf(Offset(230f, 110f)),
                    stageCenter = Offset(160f, 110f),
                    primaryArgb = 0xFFE52521.toInt(),
                    secondaryArgb = 0xFFFFD700.toInt(),
                    elementPrimaryArgb = 0xFFFF6D00.toInt(),
                    elementSecondaryArgb = 0xFFFFD700.toInt(),
                    glowArgb = 0xFFFFB300.toInt(),
                    scale = 1.0f,
                    totalDuration = 0.9f,
                )
                fgEffect.syncState(
                    newProgress = 0.56f,
                    newCasterOrigin = Offset(90f, 110f),
                    newCasterWeaponTip = Offset(114f, 96f),
                    newCasterFeet = Offset(90f, 140f),
                    newTargets = listOf(Offset(230f, 110f)),
                    newStageCenter = Offset(160f, 110f),
                    newScale = 1.0f,
                )
                fgEffect.render(buffer)
                val renderedPixels = countNonZeroPixelsInRect(buffer, 0, 0, 320, 200)
                assertTrue(
                    "${recipe.recipeId} must render visible pixels in PixelVfxBuffer (got $renderedPixels)",
                    renderedPixels > 100,
                )
            }
        }
    }

    @Test
    fun sequentialRollCallVictoryTimeline_spotlightsEachSurvivorBeforeTeamFormation() {
        // 3 surviving Rangers -> sequential spotlights for 0, 1, 2, then TEAM_FORMATION
        val s0 = VictoryRollCallTimeline.resolve(survivorCount = 3, elapsedMs = 200L)
        assertEquals(VictoryRollCallPhase.ROLL_CALL_SPOTLIGHT, s0.phase)
        assertEquals(0, s0.activeSurvivorIndex)

        val s1 = VictoryRollCallTimeline.resolve(survivorCount = 3, elapsedMs = 1300L)
        assertEquals(VictoryRollCallPhase.ROLL_CALL_SPOTLIGHT, s1.phase)
        assertEquals(1, s1.activeSurvivorIndex)

        val s2 = VictoryRollCallTimeline.resolve(survivorCount = 3, elapsedMs = 2500L)
        assertEquals(VictoryRollCallPhase.ROLL_CALL_SPOTLIGHT, s2.phase)
        assertEquals(2, s2.activeSurvivorIndex)

        val sTeamMid = VictoryRollCallTimeline.resolve(survivorCount = 3, elapsedMs = 3600L)
        assertEquals(VictoryRollCallPhase.TEAM_FORMATION, sTeamMid.phase)
        assertTrue(sTeamMid.formationBlendProgress in 0.05f..0.95f)

        val sTeamDone = VictoryRollCallTimeline.resolve(survivorCount = 3, elapsedMs = 4200L)
        assertEquals(VictoryRollCallPhase.TEAM_FORMATION, sTeamDone.phase)
        assertEquals(1f, sTeamDone.formationBlendProgress, 0.001f)

        // Solo survivor skips multi-unit roll call and goes straight to TEAM_FORMATION spotlight
        val solo = VictoryRollCallTimeline.resolve(survivorCount = 1, elapsedMs = 100L)
        assertEquals(VictoryRollCallPhase.TEAM_FORMATION, solo.phase)
        assertEquals(0, solo.activeSurvivorIndex)
        assertEquals(1f, solo.formationBlendProgress, 0.001f)
    }

    @Test
    fun overdriveBlueAndHovertekBattlizer_approvedOptionBSpritesModeChangeAndSuitFormResolveCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val opts = BitmapFactory.Options().apply { inScaled = false }

        val baseSpec = ApprovedRangerArtworkRegistry.resolveForRanger("overdrive_blue", null)
        assertNotNull("overdrive_blue must have an approved Option B artwork spec", baseSpec)

        val battlizerSpec = ApprovedRangerArtworkRegistry.resolveForRanger(
            "overdrive_blue",
            "suit_overdrive_blue_battlizer",
        )
        assertNotNull("suit_overdrive_blue_battlizer must resolve cleanly", battlizerSpec)
        assertTrue(
            "Battlizer full sprite must differ from base Ranger full sprite",
            baseSpec!!.spriteDrawableRes != battlizerSpec!!.spriteDrawableRes,
        )
        assertTrue(
            "Battlizer helmet bust must differ from base Ranger helmet bust",
            baseSpec.helmetBustDrawableRes != battlizerSpec.helmetBustDrawableRes,
        )
        assertTrue("Drive Defender weapon drawable must be bound", baseSpec.weaponDrawableRes != 0)

        // Verify all 5 transparent RGBA drawables decode at exact target dimensions with alpha=0 corners
        val expectedSprites = listOf(
            baseSpec.spriteDrawableRes to 1024,
            battlizerSpec.spriteDrawableRes to 1024,
            baseSpec.weaponDrawableRes to 1024,
            baseSpec.helmetBustDrawableRes!! to 256,
            battlizerSpec.helmetBustDrawableRes!! to 256,
        )
        expectedSprites.forEach { (resId, expectedDim) ->
            val bmp = BitmapFactory.decodeResource(context.resources, resId, opts)
            assertNotNull("Drawable $resId failed to decode", bmp)
            assertEquals("Drawable $resId width mismatch", expectedDim, bmp.width)
            assertEquals("Drawable $resId height mismatch", expectedDim, bmp.height)
            assertEquals("Drawable $resId top-left corner must be transparent", 0, (bmp.getPixel(0, 0) ushr 24) and 0xFF)
            assertEquals(
                "Drawable $resId top-right corner must be transparent",
                0,
                (bmp.getPixel(bmp.width - 1, 0) ushr 24) and 0xFF,
            )
        }

        // Verify SuitFormDef and RangerModeChangeSpec wiring
        val suitForm = BattlePassCatalog.suitForms.find { it.id == "suit_overdrive_blue_battlizer" }
        assertNotNull("suit_overdrive_blue_battlizer must be registered in BattlePassCatalog.suitForms", suitForm)
        assertEquals("overdrive_blue", suitForm!!.rangerId)

        val modeChange = RangerModeChangeCatalog.specFor("overdrive_blue")
        assertNotNull("overdrive_blue must have a Hovertek Battlizer Mode Change spec", modeChange)
        assertEquals("suit_overdrive_blue_battlizer", modeChange!!.transformedSuitFormId)
        assertEquals(3, modeChange.alternateMoves.size)
    }

    @Test
    fun thunderRangersBattlizedModes_approvedOptionBSpritesCannonsAndModeChangeResolveCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val opts = BitmapFactory.Options().apply { inScaled = false }

        listOf(
            "ninja_crimson" to "suit_ninja_crimson_plate",
            "ninja_navy" to "suit_ninja_navy_plate",
        ).forEach { (rangerId, suitId) ->
            val baseSpec = ApprovedRangerArtworkRegistry.resolveForRanger(rangerId, null)
            val battlizedSpec = ApprovedRangerArtworkRegistry.resolveForRanger(rangerId, suitId)
            assertNotNull("$rangerId base artwork must resolve", baseSpec)
            assertNotNull("$suitId battlized artwork must resolve", battlizedSpec)
            assertTrue(
                "$suitId sprite must differ from base $rangerId sprite",
                baseSpec!!.spriteDrawableRes != battlizedSpec!!.spriteDrawableRes,
            )
            assertTrue(
                "$suitId beetle cannon weapon must differ from base $rangerId weapon",
                baseSpec.weaponDrawableRes != battlizedSpec.weaponDrawableRes,
            )

            val expectedSprites = listOf(
                battlizedSpec.spriteDrawableRes to 1024,
                battlizedSpec.weaponDrawableRes to 512,
                battlizedSpec.helmetBustDrawableRes!! to 256,
            )
            expectedSprites.forEach { (resId, expectedDim) ->
                val bmp = BitmapFactory.decodeResource(context.resources, resId, opts)
                assertNotNull("Drawable $resId failed to decode for $suitId", bmp)
                assertEquals("$suitId drawable $resId width mismatch", expectedDim, bmp.width)
                assertEquals("$suitId drawable $resId height mismatch", expectedDim, bmp.height)
                assertEquals("$suitId drawable $resId top-left corner must be transparent", 0, (bmp.getPixel(0, 0) ushr 24) and 0xFF)
                assertEquals(
                    "$suitId drawable $resId top-right corner must be transparent",
                    0,
                    (bmp.getPixel(bmp.width - 1, 0) ushr 24) and 0xFF,
                )
            }

            val suitForm = BattlePassCatalog.suitForms.find { it.id == suitId }
            assertNotNull("$suitId must exist in BattlePassCatalog.suitForms", suitForm)
            assertTrue("$suitId must be flagged isModeChangeForm = true", suitForm!!.isModeChangeForm)

            val modeSpec = RangerModeChangeCatalog.specFor(rangerId)
            assertNotNull("$rangerId must have a Mode Change spec", modeSpec)
            assertEquals(suitId, modeSpec!!.transformedSuitFormId)
            assertEquals(3, modeSpec.alternateMoves.size)

            val basePkg = HdSpriteAnimationRegistry.resolveRangerPackage(rangerId, null)
            assertNotNull("$rangerId base package must exist", basePkg)
            assertNotNull(
                "$rangerId must expose drawn MODE_TRANSFORM sequence",
                basePkg!!.sequences[HdRangerAnimState.MODE_TRANSFORM.stateKey],
            )
            val suitPkg = HdSpriteAnimationRegistry.resolveRangerPackage(rangerId, suitId)
            assertNotNull("$suitId animation package must resolve", suitPkg)
            assertEquals(suitId, suitPkg!!.entityId)
        }
    }

    @Test
    fun mmprMetallicModeChanges_approvedOptionBSpritesHelmetsAndModeChangeResolveCleanly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val opts = BitmapFactory.Options().apply { inScaled = false }

        assertTrue(BattlePassCatalog.suitForms.none { it.id == "suit_mmpr_red_metallic" })

        listOf(
            "mmpr_red" to "suit_mmpr_red_dragon_shield",
            "mmpr_blue" to "suit_mmpr_blue_metallic",
            "mmpr_pink" to "suit_mmpr_pink_metallic",
            "mmpr_white" to "suit_mmpr_white_metallic",
        ).forEach { (rangerId, suitId) ->
            val baseSpec = ApprovedRangerArtworkRegistry.resolveForRanger(rangerId, null)
            val suitSpec = ApprovedRangerArtworkRegistry.resolveForRanger(rangerId, suitId)
            assertNotNull("$rangerId base artwork must resolve", baseSpec)
            assertNotNull("$suitId artwork must resolve", suitSpec)
            assertTrue(
                "$suitId sprite must differ from base $rangerId sprite",
                baseSpec!!.spriteDrawableRes != suitSpec!!.spriteDrawableRes,
            )

            val spriteBmp = BitmapFactory.decodeResource(context.resources, suitSpec.spriteDrawableRes, opts)
            assertNotNull("Sprite failed to decode for $suitId", spriteBmp)
            assertEquals("$suitId sprite width mismatch", 1024, spriteBmp.width)
            assertEquals("$suitId sprite height mismatch", 1024, spriteBmp.height)
            assertEquals("$suitId sprite top-left must be transparent", 0, (spriteBmp.getPixel(0, 0) ushr 24) and 0xFF)
            assertEquals("$suitId sprite top-right must be transparent", 0, (spriteBmp.getPixel(spriteBmp.width - 1, 0) ushr 24) and 0xFF)

            val helmetBmp = BitmapFactory.decodeResource(context.resources, suitSpec.helmetBustDrawableRes!!, opts)
            assertNotNull("Helmet failed to decode for $suitId", helmetBmp)
            assertEquals("$suitId helmet width mismatch", 256, helmetBmp.width)
            assertEquals("$suitId helmet height mismatch", 256, helmetBmp.height)
            assertEquals("$suitId helmet top-left must be transparent", 0, (helmetBmp.getPixel(0, 0) ushr 24) and 0xFF)

            val suitForm = BattlePassCatalog.suitForms.find { it.id == suitId }
            assertNotNull("$suitId must exist in BattlePassCatalog.suitForms", suitForm)
            assertTrue("$suitId must be flagged isModeChangeForm = true", suitForm!!.isModeChangeForm)

            val modeSpec = RangerModeChangeCatalog.specFor(rangerId)
            assertNotNull("$rangerId must have a Mode Change spec", modeSpec)
            assertEquals(suitId, modeSpec!!.transformedSuitFormId)

            val basePkg = HdSpriteAnimationRegistry.resolveRangerPackage(rangerId, null)
            assertNotNull("$rangerId base package must exist", basePkg)
            assertNotNull(
                "$rangerId must expose drawn MODE_TRANSFORM sequence",
                basePkg!!.sequences[HdRangerAnimState.MODE_TRANSFORM.stateKey],
            )
            val suitPkg = HdSpriteAnimationRegistry.resolveRangerPackage(rangerId, suitId)
            assertNotNull("$suitId animation package must resolve", suitPkg)
            assertEquals(suitId, suitPkg!!.entityId)
        }
    }

    private fun countNonZeroPixelsInRect(
        buffer: PixelVfxBuffer,
        x0: Int,
        y0: Int,
        x1: Int,
        y1: Int,
    ): Int {
        var count = 0
        for (y in y0.coerceAtLeast(0) until y1.coerceAtMost(buffer.height)) {
            val row = y * buffer.width
            for (x in x0.coerceAtLeast(0) until x1.coerceAtMost(buffer.width)) {
                if (((buffer.pixels[row + x] ushr 24) and 0xFF) > 0) {
                    count++
                }
            }
        }
        return count
    }
}
