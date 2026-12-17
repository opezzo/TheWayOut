package com.example

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.model.SpecialOpsCatalog
import com.example.model.SpecialOpsWeaponCatalog
import com.example.ui.hd2d.Hd2dSignatureWeaponSprite
import com.example.ui.hd2d.SpecOpsPrimaryColorRule
import com.example.ui.hd2d.SpecOpsWeaponIconProcessor
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerSagaTheme
import com.example.ui.theme.SteelSurface
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Batch10SpecialOpsWeaponIconReadabilityTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun resetProcessorCache() {
        SpecOpsWeaponIconProcessor.clearCache()
    }

    private fun decodeOriginalWeaponBitmap(drawableRes: Int): Bitmap {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val opts = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return requireNotNull(BitmapFactory.decodeResource(context.resources, drawableRes, opts)) {
            "Expected approved weapon drawable $drawableRes to decode cleanly"
        }
    }

    private fun contrastRatio(c1: Color, c2: Color): Float {
        val l1 = max(c1.luminance(), c2.luminance())
        val l2 = min(c1.luminance(), c2.luminance())
        return (l1 + 0.05f) / (l2 + 0.05f)
    }

    private fun perceivedLuminance(argb: Int): Float {
        val r = AndroidColor.red(argb) / 255f
        val g = AndroidColor.green(argb) / 255f
        val b = AndroidColor.blue(argb) / 255f
        return 0.299f * r + 0.587f * g + 0.114f * b
    }

    @Test
    fun all_19_special_ops_weapons_have_explicit_rules_and_preserved_identity_assignments() {
        val allWeapons = SpecialOpsWeaponCatalog.allExclusiveWeapons
        assertEquals(
            "All 18 mission-assigned Special Ops weapons plus Black Saba must be registered",
            19,
            allWeapons.size,
        )

        val validOperationIds = SpecialOpsCatalog.allRotatingOperations.map { it.id }.toSet()
        val seenWeaponIds = mutableSetOf<String>()

        for (weapon in allWeapons) {
            assertTrue("Duplicate weapon ID ${weapon.id}", seenWeaponIds.add(weapon.id))
            assertTrue(
                "Weapon ${weapon.id} must have an explicit primary-color rule",
                SpecOpsWeaponIconProcessor.hasExplicitRule(weapon.id),
            )
            assertTrue(
                "Weapon ${weapon.id} must map to an approved original weapon drawable resource",
                weapon.originalWeaponDrawableRes != 0,
            )
            val decoded = decodeOriginalWeaponBitmap(weapon.originalWeaponDrawableRes)
            assertEquals("Original PNG width for ${weapon.id} must remain 512px", 512, decoded.width)
            assertEquals("Original PNG height for ${weapon.id} must remain 512px", 512, decoded.height)
            decoded.recycle()

            if (weapon.isSoloArenaExclusive) {
                assertEquals(SpecialOpsWeaponCatalog.BLACK_SABA_ID, weapon.id)
                assertEquals("mmpr_white", weapon.rangerId)
                assertEquals(
                    com.example.R.drawable.img_weapon_suit_white_tiger_saba_option_b,
                    weapon.originalWeaponDrawableRes,
                )
            } else {
                assertNotNull("Mission weapon ${weapon.id} must have a permanent operation ID", weapon.assignedOperationId)
                assertTrue(
                    "Mission weapon ${weapon.id} assigned op ${weapon.assignedOperationId} must exist",
                    weapon.assignedOperationId in validOperationIds,
                )
            }
        }
    }

    @Test
    fun primary_color_only_converted_to_obsidian_black_and_all_other_pixels_preserved_byte_for_byte() {
        for (weapon in SpecialOpsWeaponCatalog.allExclusiveWeapons) {
            val rule = SpecOpsWeaponIconProcessor.ruleForWeapon(weapon.id)
            val source = decodeOriginalWeaponBitmap(weapon.originalWeaponDrawableRes)
            val transformed = SpecOpsWeaponIconProcessor.createBlackOpsWeaponBitmap(source, weapon.id)

            assertEquals("Width must be unchanged for ${weapon.id}", source.width, transformed.width)
            assertEquals("Height must be unchanged for ${weapon.id}", source.height, transformed.height)

            val totalPixels = source.width * source.height
            val srcPixels = IntArray(totalPixels)
            val outPixels = IntArray(totalPixels)
            source.getPixels(srcPixels, 0, source.width, 0, 0, source.width, source.height)
            transformed.getPixels(outPixels, 0, transformed.width, 0, 0, transformed.width, transformed.height)

            var opaqueCount = 0
            var primaryCount = 0
            var preservedNonPrimaryCount = 0
            var outlineCount = 0
            val hsv = FloatArray(3)

            for (i in 0 until totalPixels) {
                val src = srcPixels[i]
                val out = outPixels[i]

                // Silhouette and alpha mask must be 100% identical pixel-for-pixel.
                assertEquals(
                    "Alpha changed at pixel $i for ${weapon.id}",
                    AndroidColor.alpha(src),
                    AndroidColor.alpha(out),
                )

                val alpha = AndroidColor.alpha(src)
                if (alpha < 16) {
                    assertEquals("Transparent pixel modified for ${weapon.id}", src, out)
                    continue
                }
                opaqueCount++

                val isPrimary = SpecOpsWeaponIconProcessor.isPrimaryColorPixel(src, rule)
                if (!isPrimary) {
                    // Every outline pixel and every non-primary color pixel must be byte-for-byte identical.
                    assertEquals(
                        "Non-primary pixel altered at index $i for ${weapon.id} (rule=$rule)",
                        src,
                        out,
                    )
                    val maxC = max(
                        AndroidColor.red(src),
                        max(AndroidColor.green(src), AndroidColor.blue(src)),
                    ) / 255f
                    if (maxC < 0.14f) {
                        outlineCount++
                    } else {
                        preservedNonPrimaryCount++
                    }
                } else {
                    primaryCount++
                    AndroidColor.colorToHSV(out, hsv)
                    assertTrue(
                        "Primary pixel for ${weapon.id} must be low-saturation obsidian-black (S=${hsv[1]})",
                        hsv[1] <= 0.36f,
                    )
                    assertTrue(
                        "Primary pixel for ${weapon.id} must remain dark obsidian-black (V=${hsv[2]})",
                        hsv[2] in 0.08f..0.46f,
                    )
                }
            }

            val primaryRatio = primaryCount.toFloat() / opaqueCount.toFloat()
            val preservedRatio = preservedNonPrimaryCount.toFloat() / opaqueCount.toFloat()
            val outlineRatio = outlineCount.toFloat() / opaqueCount.toFloat()

            assertTrue(
                "Weapon ${weapon.id} ($rule) must convert its actual primary region to black (was ${"%.1f".format(primaryRatio * 100f)}%)",
                primaryRatio >= 0.15f,
            )
            assertTrue(
                "Weapon ${weapon.id} ($rule) must preserve non-primary colors & details (was ${"%.1f".format(preservedRatio * 100f)}%)",
                preservedRatio >= 0.10f,
            )
            assertTrue(
                "Weapon ${weapon.id} ($rule) must preserve original dark outlines (was ${"%.1f".format(outlineRatio * 100f)}%)",
                outlineRatio >= 0.15f,
            )

            source.recycle()
            transformed.recycle()
        }

        // Verify monotonic shading preservation across dark -> mid -> bright primary ramp.
        val shadowRed = AndroidColor.argb(255, 110, 18, 18)
        val midRed = AndroidColor.argb(255, 195, 32, 32)
        val brightRed = AndroidColor.argb(255, 250, 82, 82)
        val outShadow = SpecOpsWeaponIconProcessor.transformPrimaryColorPixel(shadowRed, SpecOpsPrimaryColorRule.RED)
        val outMid = SpecOpsWeaponIconProcessor.transformPrimaryColorPixel(midRed, SpecOpsPrimaryColorRule.RED)
        val outBright = SpecOpsWeaponIconProcessor.transformPrimaryColorPixel(brightRed, SpecOpsPrimaryColorRule.RED)
        assertTrue("Shading order must hold: shadow < mid", perceivedLuminance(outShadow) < perceivedLuminance(outMid))
        assertTrue("Shading order must hold: mid < highlight", perceivedLuminance(outMid) < perceivedLuminance(outBright))
    }

    @Test
    fun tight_bounds_and_aspect_preserving_framing_never_clip_or_distort_proportions() {
        val uiSizesPx = listOf(48f, 50f, 56f, 58f, 126f, 152f)
        for (weapon in SpecialOpsWeaponCatalog.allExclusiveWeapons) {
            val source = decodeOriginalWeaponBitmap(weapon.originalWeaponDrawableRes)
            val transformed = SpecOpsWeaponIconProcessor.createBlackOpsWeaponBitmap(source, weapon.id)

            val srcBounds = SpecOpsWeaponIconProcessor.computeTightOpaqueBounds(source)
            val outBounds = SpecOpsWeaponIconProcessor.computeTightOpaqueBounds(transformed)

            assertEquals("Opaque silhouette bounds must be identical for ${weapon.id}", srcBounds, outBounds)
            assertTrue("Bounds width must be positive for ${weapon.id}", outBounds.width > 64)
            assertTrue("Bounds height must be positive for ${weapon.id}", outBounds.height > 128)

            val expectedAspect = outBounds.width.toFloat() / outBounds.height.toFloat()
            for (fitPx in uiSizesPx) {
                val (drawW, drawH) = SpecOpsWeaponIconProcessor.computeAspectPreservingDrawSize(outBounds, fitPx)
                val drawnAspect = drawW / drawH
                assertTrue(
                    "Aspect ratio distorted for ${weapon.id} at ${fitPx}px: expected=$expectedAspect actual=$drawnAspect",
                    abs(expectedAspect - drawnAspect) < 1e-4f,
                )
                assertTrue(
                    "Sprite width clips frame for ${weapon.id} at ${fitPx}px (drawW=$drawW)",
                    drawW <= fitPx + 0.01f,
                )
                assertTrue(
                    "Sprite height clips frame for ${weapon.id} at ${fitPx}px (drawH=$drawH)",
                    drawH <= fitPx + 0.01f,
                )
                // Major axis fills the fit box cleanly without shrinking the weapon needlessly.
                assertTrue(
                    "Major axis should fill available fit area for ${weapon.id}",
                    abs(max(drawW, drawH) - fitPx) < 0.05f,
                )
            }

            source.recycle()
            transformed.recycle()
        }
    }

    @Test
    fun all_19_weapons_are_clearly_readable_against_actual_dark_ui_backgrounds_at_ui_sizes() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()

        // 1. Tactical backing palette separates cleanly from dark UI surfaces AND from black weapon outlines/surfaces.
        val spotlight = SpecOpsWeaponIconProcessor.TacticalBackingSpotlightCenter
        val frame = SpecOpsWeaponIconProcessor.TacticalBackingFrameColor
        val obsidianMid = Color(0xFF272C38)
        val pureOutline = Color.Black

        assertTrue(
            "Illuminated tactical backing must lift clearly above ObsidianVoid",
            spotlight.luminance() > ObsidianVoid.luminance() + 0.16f,
        )
        assertTrue(
            "Frame backing must lift above CommandDeck and SteelSurface",
            frame.luminance() > CommandDeck.luminance() && spotlight.luminance() > SteelSurface.luminance() + 0.14f,
        )
        assertTrue(
            "Black pixel outlines must have strong contrast against illuminated backing (>= 4.0:1)",
            contrastRatio(pureOutline, spotlight) >= 4.0f,
        )
        assertTrue(
            "Obsidian-black primary surfaces must have clear separation against illuminated backing (>= 3.0:1)",
            contrastRatio(obsidianMid, spotlight) >= 3.0f,
        )

        // 2. Compare processed sprite readability & non-primary detail retention against the old crushed monochrome matrix.
        for (weapon in SpecialOpsWeaponCatalog.allExclusiveWeapons) {
            val asset = SpecOpsWeaponIconProcessor.loadProcessedWeapon(
                context = context,
                weaponId = weapon.id,
                originalDrawableRes = weapon.originalWeaponDrawableRes,
            )
            assertNotNull("Processed asset must load cleanly for ${weapon.id}", asset)
            val source = decodeOriginalWeaponBitmap(weapon.originalWeaponDrawableRes)
            val transformed = SpecOpsWeaponIconProcessor.createBlackOpsWeaponBitmap(source, weapon.id)

            val pixels = IntArray(transformed.width * transformed.height)
            transformed.getPixels(pixels, 0, transformed.width, 0, 0, transformed.width, transformed.height)

            var opaque = 0
            var readableDetailPixels = 0
            var maxLum = 0f
            var minLum = 1f
            for (px in pixels) {
                if (AndroidColor.alpha(px) < 16) continue
                opaque++
                val lum = perceivedLuminance(px)
                if (lum > maxLum) maxLum = lum
                if (lum < minLum) minLum = lum
                // Old broken 0.08/0.08/0.08 matrix crushed even pure white down to lum ~0.24!
                if (lum >= 0.30f) readableDetailPixels++
            }

            val dynamicRange = maxLum - minLum
            assertTrue(
                "Weapon ${weapon.id} must preserve strong internal tonal dynamic range (>= 0.55, was $dynamicRange)",
                dynamicRange >= 0.55f,
            )
            assertTrue(
                "Weapon ${weapon.id} must retain preserved bright non-primary detail pixels (count=$readableDetailPixels / $opaque)",
                readableDetailPixels.toFloat() / opaque.toFloat() >= 0.05f,
            )

            source.recycle()
            transformed.recycle()
        }
    }

    @Test
    fun weapon_perks_stats_assignments_and_equipment_behavior_unchanged() {
        // Verify core Special Ops catalog invariants, stats, abilities, ultimates, and Black Saba Megazord hook.
        assertEquals(18, SpecialOpsWeaponCatalog.missionExclusiveWeapons.size)
        assertEquals(19, SpecialOpsWeaponCatalog.allExclusiveWeapons.size)
        assertEquals(0.18f, SpecialOpsWeaponCatalog.MASTER_MISSION_DROP_CHANCE, 1e-4f)

        for (weapon in SpecialOpsWeaponCatalog.allExclusiveWeapons) {
            assertTrue("Attack bonus must stay positive for ${weapon.id}", weapon.attackBonus > 0)
            assertTrue("HP bonus must stay positive for ${weapon.id}", weapon.hpBonus > 0)
            assertTrue("Defense bonus must stay positive for ${weapon.id}", weapon.defenseBonus > 0)
            assertTrue("Crit bonus must stay positive for ${weapon.id}", weapon.critBonusPercent > 0)
            assertTrue("Weapon ability must remain intact for ${weapon.id}", weapon.weaponAbility.name.isNotBlank())
            assertTrue("Ultimate ability must remain intact for ${weapon.id}", weapon.ultimate.name.isNotBlank())
            assertFalse(
                "Special Ops weapons must never acquire Machine Moon Base passive",
                weapon.hasMachineMoonBasePassive,
            )
            val machineDef = weapon.toMachineAlternateWeaponDef()
            assertEquals(weapon.id, machineDef.id)
            assertEquals(weapon.rangerId, machineDef.rangerId)
            assertEquals(weapon.name, machineDef.name)
            assertEquals(weapon.attackBonus, machineDef.baseAtkBonus)
            assertEquals(weapon.hpBonus, machineDef.baseHpBonus)
            assertEquals(weapon.defenseBonus, machineDef.baseDefBonus)
            assertEquals(weapon.critBonusPercent, machineDef.critRateBonusPercent)
            assertEquals(weapon.startEpBonus, machineDef.startEpBonus)
        }

        // Black Saba Megazord activation behavior preserved.
        val whiteWithBlackSaba = com.example.model.OwnedRanger(
            rangerId = "mmpr_white",
            unlocked = true,
            equippedAlternateWeaponId = SpecialOpsWeaponCatalog.BLACK_SABA_ID,
        )
        val whiteWithoutBlackSaba = com.example.model.OwnedRanger(
            rangerId = "mmpr_white",
            unlocked = true,
            equippedAlternateWeaponId = "",
        )
        assertTrue(
            SpecialOpsWeaponCatalog.shouldActivateBlackTigerMegazord(
                zordId = SpecialOpsWeaponCatalog.WHITE_TIGER_MEGAZORD_ID,
                squadIds = listOf("mmpr_white"),
                ownedRangers = listOf(whiteWithBlackSaba),
                profile = null,
            ),
        )
        assertFalse(
            SpecialOpsWeaponCatalog.shouldActivateBlackTigerMegazord(
                zordId = SpecialOpsWeaponCatalog.WHITE_TIGER_MEGAZORD_ID,
                squadIds = listOf("mmpr_white"),
                ownedRangers = listOf(whiteWithoutBlackSaba),
                profile = null,
            ),
        )
        assertFalse(
            SpecialOpsWeaponCatalog.shouldActivateBlackTigerMegazord(
                zordId = "zord_dino_megazord",
                squadIds = listOf("mmpr_white"),
                ownedRangers = listOf(whiteWithBlackSaba),
                profile = null,
            ),
        )
    }

    @Test
    fun special_ops_weapon_icons_render_cleanly_in_ui_at_s25_and_compact_scaled_fonts() {
        val sampleWeapons = listOf(
            "weapon_specops_black_saba" to 50.dp,
            "weapon_specops_mmpr_red" to 48.dp,
            "weapon_specops_mmpr_green" to 56.dp,
            "weapon_specops_ninja_navy" to 58.dp,
            "weapon_specops_turbo_red" to 50.dp,
        )

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.35f),
            ) {
                RangerSagaTheme {
                    Column(
                        modifier = Modifier
                            .background(ObsidianVoid)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .background(SteelSurface)
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            sampleWeapons.forEach { (weaponId, iconSize) ->
                                val def = requireNotNull(SpecialOpsWeaponCatalog.byId(weaponId))
                                Hd2dSignatureWeaponSprite(
                                    rangerId = def.rangerId,
                                    alternateWeaponId = def.id,
                                    size = iconSize,
                                    showArcadeFrame = true,
                                    animateGlow = false,
                                    modifier = Modifier.testTag("test_specops_icon_${def.id}"),
                                )
                            }
                        }
                        // Also verify reward-notification style invocation passing weapon_specops_* via rangerId.
                        Row(
                            modifier = Modifier
                                .background(CommandDeck)
                                .padding(8.dp),
                        ) {
                            Hd2dSignatureWeaponSprite(
                                rangerId = SpecialOpsWeaponCatalog.BLACK_SABA_ID,
                                size = 48.dp,
                                showArcadeFrame = false,
                                animateGlow = false,
                                modifier = Modifier.testTag("test_specops_reward_auto_resolve"),
                            )
                        }
                    }
                }
            }
        }

        sampleWeapons.forEach { (weaponId, iconSize) ->
            val def = requireNotNull(SpecialOpsWeaponCatalog.byId(weaponId))
            composeRule.onNodeWithTag("test_specops_icon_${def.id}")
                .assertIsDisplayed()
                .assertWidthIsEqualTo(iconSize)
                .assertHeightIsEqualTo(iconSize)
            if (weaponId == SpecialOpsWeaponCatalog.BLACK_SABA_ID) {
                val nodes = composeRule.onAllNodes(
                    androidx.compose.ui.test.hasContentDescription("${def.name} weapon sprite"),
                )
                assertEquals(2, nodes.fetchSemanticsNodes().size)
            } else {
                composeRule.onNodeWithContentDescription("${def.name} weapon sprite")
                    .assertIsDisplayed()
            }
        }

        composeRule.onNodeWithTag("test_specops_reward_auto_resolve")
            .assertIsDisplayed()
            .assertWidthIsEqualTo(48.dp)
            .assertHeightIsEqualTo(48.dp)
    }
}
