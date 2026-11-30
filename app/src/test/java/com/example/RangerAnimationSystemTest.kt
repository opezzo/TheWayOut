package com.example

import com.example.model.BattlePassCatalog
import com.example.model.GameCatalog
import com.example.model.LootPodEligibilityPolicy
import com.example.model.RangerMoveCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.model.SpecialOpsCatalog
import com.example.model.StatusEffectType
import com.example.model.ZordPartnershipCatalog
import com.example.model.ZordTransformationCatalog
import com.example.ui.hd2d.ApprovedRangerArtworkRegistry
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.ui.hd2d.Hd2dSignatureWeaponRegistry
import com.example.ui.hd2d.RangerArtworkApprovalStatus
import com.example.ui.hd2d.OPTION_B_CYAN_MID
import com.example.ui.hd2d.OPTION_B_GOLD_MID
import com.example.ui.hd2d.OPTION_B_INK_ARGB
import com.example.ui.hd2d.OptionBEnemyArchetype
import com.example.ui.hd2d.OptionBEnemyRenderer
import com.example.ui.hd2d.OptionBRangerChibiRenderer
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.RangerAnimationCatalog
import com.example.ui.hd2d.RangerStatusVisualReaction
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive verification of the approved Option B (Classic 90s Arcade Chibi)
 * sprite sheet & 11-category Ranger animation system across all 41 Rangers,
 * signature weapons, alternate Suit Forms, status reactions, and regression checks.
 */
class RangerAnimationSystemTest {

    @Test
    fun auditAllRangers_verifiesAll41RangersAcrossAll11Categories() {
        val report = RangerAnimationCatalog.auditAllRangers()

        assertEquals(49, report.totalRangersAudited)
        assertEquals(11, report.categoriesPerRanger)
        assertEquals(49 * 11, report.totalSequencesBuilt)
        assertTrue(
            "Missing animation categories found: ${report.missingCategoryByRanger}",
            report.missingCategoryByRanger.isEmpty(),
        )
        assertTrue(
            "Missing weapon alignment found: ${report.missingWeaponAlignmentIds}",
            report.missingWeaponAlignmentIds.isEmpty(),
        )
        assertTrue("Expected complete audit pass", report.isComplete)
    }

    @Test
    fun everyRangerHasUniqueVictoryChoreographyAndRichPersonalityDiversity() {
        val report = RangerAnimationCatalog.auditAllRangers()
        // Every single one of the 49 Rangers has a unique named victory choreography!
        assertEquals(
            "Every Ranger should have a unique victory choreography name",
            49,
            report.uniqueVictoryChoreographies,
        )
        // High diversity of combined personality profiles (not clones)
        assertTrue(
            "Expected at least 35 distinct personality combinations across 43 Rangers, got ${report.uniquePersonalitySignatures}",
            report.uniquePersonalitySignatures >= 35,
        )
    }

    @Test
    fun spriteSheetDimensionsFramesAndTimingAreValidWithinSafeBounds() {
        GameCatalog.rangers.forEach { ranger ->
            val sheet = RangerAnimationCatalog.spriteSheetFor(ranger.id)
            assertEquals(RangerAnimationCatalog.OPTION_B_FRAME_WIDTH_PX, sheet.frameWidthPx)
            assertEquals(RangerAnimationCatalog.OPTION_B_FRAME_HEIGHT_PX, sheet.frameHeightPx)

            RangerAnimCategory.entries.forEach { category ->
                val seq = sheet.sequences[category]
                assertNotNull("Missing sequence $category for ${ranger.id}", seq)
                assertTrue("Empty frames for ${ranger.id}:$category", seq!!.frames.isNotEmpty())
                seq.frames.forEachIndexed { idx, frame ->
                    assertEquals(idx, frame.frameIndex)
                    assertTrue("Invalid frame timing for ${ranger.id}:$category", frame.durationMs in 50..300)
                    assertTrue("bodyOffsetX out of safe bounds", frame.bodyOffsetX in -4f..4f)
                    assertTrue("bodyOffsetY out of safe bounds", frame.bodyOffsetY in -4f..4f)
                    assertTrue("vfxIntensity out of 0..1 bounds", frame.vfxIntensity in 0f..1f)
                }
                // Verify frame resolution across phase boundaries [0f, 0.25f, 0.5f, 0.99f, 1.35f]
                listOf(0f, 0.25f, 0.5f, 0.99f, 1.35f).forEach { phase ->
                    val resolved = RangerAnimationCatalog.resolveFrame(sheet, category, phase)
                    assertTrue(resolved.frameIndex in seq.frames.indices)
                }
            }
        }
    }

    @Test
    fun allAlternateSuitFormsResolveCleanlyWithOptionBAnimationSystem() {
        assertTrue("Expected alternate suit forms to exist", BattlePassCatalog.suitForms.isNotEmpty())
        BattlePassCatalog.suitForms.forEach { suit ->
            val resolvedSpec = Hd2dRangerRegistry.resolve(suit.rangerId, suitFormId = suit.id)
            val sheet = RangerAnimationCatalog.spriteSheetFor(suit.rangerId)
            assertEquals(suit.id, resolvedSpec.suitFormId)
            assertTrue(
                "Sheet for ${suit.rangerId} should list suit ${suit.id}",
                suit.id in sheet.supportedSuitFormIds,
            )
            assertEquals(11, sheet.sequences.size)
        }
    }

    @Test
    fun all41RangersAlignWithSignatureWeaponRegistryAndCatalog() {
        GameCatalog.rangers.forEach { ranger ->
            val catalogWeapon = SignatureWeaponCatalog.weaponFor(ranger.id)
            val visualSpec = Hd2dRangerRegistry.resolve(ranger.id)
            val spriteWeaponStyle = Hd2dSignatureWeaponRegistry.styleForRanger(ranger.id)
            val sheet = RangerAnimationCatalog.spriteSheetFor(ranger.id)

            assertNotNull("Missing signature weapon in catalog for ${ranger.id}", catalogWeapon)
            assertEquals(catalogWeapon.id, sheet.signatureWeaponId)
            assertEquals(visualSpec.weaponStyle, spriteWeaponStyle)
        }
    }

    @Test
    fun statusVisualReactionsAndPoseMappingCoverAllCombatStates() {
        assertEquals(
            RangerStatusVisualReaction.STUN_DAZE,
            RangerAnimationCatalog.statusVisualReactionFrom(listOf(StatusEffectType.STUN)),
        )
        assertEquals(
            RangerStatusVisualReaction.BURN_SCORCH,
            RangerAnimationCatalog.statusVisualReactionFrom(listOf(StatusEffectType.BURN)),
        )
        assertEquals(
            RangerStatusVisualReaction.GUARD_SHIELD,
            RangerAnimationCatalog.statusVisualReactionFrom(listOf(StatusEffectType.SHIELD)),
        )
        assertEquals(
            RangerStatusVisualReaction.NONE,
            RangerAnimationCatalog.statusVisualReactionFrom(emptyList()),
        )

        assertEquals(
            RangerAnimCategory.VICTORY,
            RangerAnimationCatalog.categoryFromPose(Hd2dRangerAnimPose.VICTORY),
        )
        assertEquals(
            RangerAnimCategory.SIGNATURE_ATTACK,
            RangerAnimationCatalog.categoryFromPose(Hd2dRangerAnimPose.ATTACK_SPECIAL),
        )
        assertEquals(
            RangerAnimCategory.DAMAGE_REACTION,
            RangerAnimationCatalog.categoryFromPose(Hd2dRangerAnimPose.HIT),
        )
        assertFalse(
            RangerAnimationCatalog.spriteSheetFor("mmpr_red").sequences[RangerAnimCategory.SELECTION]!!.loop,
        )
        assertTrue(
            RangerAnimationCatalog.spriteSheetFor("mmpr_red").sequences[RangerAnimCategory.IDLE]!!.loop,
        )
    }

    @Test
    fun optionB96x96RangerChibiAnd64x64HelmetsRasterizeCleanlyForAll41Rangers() {
        GameCatalog.rangers.forEach { ranger ->
            val spec = Hd2dRangerRegistry.resolve(ranger.id, ranger)
            val sheet = RangerAnimationCatalog.spriteSheetFor(ranger.id)
            val idleFrame = RangerAnimationCatalog.resolveFrame(sheet, RangerAnimCategory.IDLE, 0.25f)
            val attackFrame = RangerAnimationCatalog.resolveFrame(sheet, RangerAnimCategory.WEAPON_ATTACK, 0.6f)

            val idleCanvas = OptionBRangerChibiRenderer.renderRangerSpriteCanvas(
                spec = spec,
                frame = idleFrame,
                category = RangerAnimCategory.IDLE,
                victoryVariant = sheet.profile.victoryPoseVariant,
                isHit = false,
                isAttacking = false,
                flutterPhase = 1,
            )
            assertEquals(96, idleCanvas.width)
            assertEquals(96, idleCanvas.height)
            assertTrue(
                "Expected rich 96x96 pixel coverage for ${ranger.id}, got ${idleCanvas.countOpaquePixels()}",
                idleCanvas.countOpaquePixels() >= 2200,
            )
            assertTrue(
                "Expected bold Option B ink-black outline pixels for ${ranger.id}",
                idleCanvas.pixels.any { it == OPTION_B_INK_ARGB },
            )

            val attackCanvas = OptionBRangerChibiRenderer.renderRangerSpriteCanvas(
                spec = spec,
                frame = attackFrame,
                category = RangerAnimCategory.WEAPON_ATTACK,
                victoryVariant = sheet.profile.victoryPoseVariant,
                isHit = false,
                isAttacking = true,
                flutterPhase = 2,
            )
            assertTrue("Attack frame must render cleanly for ${ranger.id}", attackCanvas.countOpaquePixels() >= 2200)

            val helmetCanvas = OptionBRangerChibiRenderer.renderHelmetPortraitCanvas(spec)
            assertEquals(64, helmetCanvas.width)
            assertEquals(64, helmetCanvas.height)
            assertTrue(
                "Expected rich 64x64 helmet portrait pixels for ${ranger.id}",
                helmetCanvas.countOpaquePixels() >= 1400,
            )
        }

        // Exact Option B benchmark check for MMPR Red (Jason + Power Sword):
        // verifies bold ink outline, electric-cyan visor shine, and gold Power Coin/crossguard!
        val mmprRedSpec = Hd2dRangerRegistry.resolve("mmpr_red")
        val mmprSheet = RangerAnimationCatalog.spriteSheetFor("mmpr_red")
        val mmprCanvas = OptionBRangerChibiRenderer.renderRangerSpriteCanvas(
            spec = mmprRedSpec,
            frame = RangerAnimationCatalog.resolveFrame(mmprSheet, RangerAnimCategory.IDLE, 0f),
            category = RangerAnimCategory.IDLE,
            victoryVariant = mmprSheet.profile.victoryPoseVariant,
            isHit = false,
            isAttacking = false,
            flutterPhase = 0,
        )
        assertTrue("MMPR Red must contain Option B electric-cyan visor reflection", mmprCanvas.pixels.any { it == OPTION_B_CYAN_MID })
        assertTrue("MMPR Red must contain Option B gold Power Coin / Power Sword crossguard", mmprCanvas.pixels.any { it == OPTION_B_GOLD_MID })
    }

    @Test
    fun optionB96x96EnemiesAnd64x64PortraitsRasterizeAcrossAllArchetypes() {
        val sampleIds = mapOf(
            OptionBEnemyArchetype.LORD_ZEDD to "lord_zedd",
            OptionBEnemyArchetype.GOLDAR to "goldar",
            OptionBEnemyArchetype.PUTTY to "putty_1",
            OptionBEnemyArchetype.TENGA to "tenga_warrior",
            OptionBEnemyArchetype.MESOGOG to "mesogog",
            OptionBEnemyArchetype.TYRANNODRONE to "tyrannodrone",
            OptionBEnemyArchetype.KRYBOT to "krybot",
            OptionBEnemyArchetype.GRUUMM to "gruumm",
            OptionBEnemyArchetype.KELZAK to "kelzak",
            OptionBEnemyArchetype.PSYCHO to "psycho_red",
            OptionBEnemyArchetype.ECLIPTOR to "ecliptor",
            OptionBEnemyArchetype.DRAKKON to "lord_drakkon",
            OptionBEnemyArchetype.MORTO_MYSTIC to "koragg",
            OptionBEnemyArchetype.KAIJU_COLOSSUS to "cyclopsis",
        )
        sampleIds.forEach { (archetype, key) ->
            val battleCanvas = OptionBEnemyRenderer.renderEnemyBattleCanvas(
                enemyKey = key,
                enemyName = archetype.displayName,
                primaryColor = RangerCrimson,
                accentColor = MorphinGold,
                isBoss = archetype.isBossClass,
                isHit = false,
                isAttacking = false,
                stepFrame = 1,
            )
            assertEquals(96, battleCanvas.width)
            assertTrue("Enemy $archetype must have rich 96x96 coverage", battleCanvas.countOpaquePixels() >= 2000)
            assertTrue("Enemy $archetype must have ink-black outline", battleCanvas.pixels.any { it == OPTION_B_INK_ARGB })

            val portraitCanvas = OptionBEnemyRenderer.renderEnemyPortraitCanvas(
                enemyKey = key,
                enemyName = archetype.displayName,
                accentColor = MorphinGold,
                discovered = true,
            )
            assertEquals(64, portraitCanvas.width)
            assertTrue("Enemy portrait $archetype must render cleanly", portraitCanvas.countOpaquePixels() >= 1200)
        }
    }

    @Test
    fun greenSamuraiMegazordIsCompletelyRemovedWhileSamuraiStarRemainsTransformable() {
        assertNull(GameCatalog.getZord("zord_green_samurai_megazord"))
        assertFalse(GameCatalog.zords.any { it.id == "zord_green_samurai_megazord" })
        assertFalse(SpecialOpsCatalog.shopListings.any { it.targetId == "zord_green_samurai_megazord" })
        assertFalse(SpecialOpsCatalog.allRotatingOperations.any { it.rewardShardTargetId == "zord_green_samurai_megazord" })
        assertFalse("zord_green_samurai_megazord" in LootPodEligibilityPolicy.excludedEventZordIds)
        assertFalse(ZordPartnershipCatalog.allPartnerships.any { it.zordId == "zord_green_samurai_megazord" })

        assertNotNull(GameCatalog.getZord("zord_samurai_star"))
        assertTrue(ZordTransformationCatalog.isTransformable("zord_samurai_star"))
        assertTrue(ZordPartnershipCatalog.allPartnerships.any { it.zordId == "zord_samurai_star" && it.designatedRangerId == "ninja_green" })
    }

    @Test
    fun approvedOptionBAssetsAreLockedAndUnapprovedRangersRemainExcluded() {
        val expectedLocked = mapOf(
            "mmpr_red" to Triple("wpn_mmpr_red", "prototypes/option_b.png", "020293f71b52d29e01e1eae8e86682fb"),
            "mmpr_green" to Triple("wpn_mmpr_green", "gallery/mmpr_green/option_b.png", "bec62b834cda8a78fff9b7cc756ca1d1"),
            "mmpr_blue" to Triple("wpn_mmpr_blue", "gallery/mmpr_blue/option_b.png", "4feda95c764590f9ea031d59b163fa16"),
            "mmpr_pink" to Triple("wpn_mmpr_pink", "gallery/mmpr_pink/option_b.png", "1fa2b51faa0ccfd87c5922888255bd7a"),
            "mmpr_white" to Triple("wpn_mmpr_white", "gallery/mmpr_white/option_b.png", "08c32cdedd1ba7ae448bf7afeb7e0774"),
            "mmpr_ninjor" to Triple("wpn_mmpr_ninjor", "gallery/mmpr_ninjor/option_b.png", "7ff20d98c91b2e65149979e6ba3dda45"),
            "dino_red" to Triple("wpn_dino_red", "gallery/dino_red/option_b.png", "803ff618b508aaffffbb48a19b5d4e9c"),
            "dino_yellow" to Triple("wpn_dino_yellow", "gallery/dino_yellow/option_b.png", "8102198e31ae3699c3c5e4fabab45775"),
            "dino_black" to Triple("wpn_dino_black", "gallery/dino_black/option_b.png", "e1e97e986a708e3ff6f3794f2a430056"),
            "dino_white" to Triple("wpn_dino_white", "gallery/dino_white/option_b.png", "53a8e6824f0c73a73f675fe274b09635"),
            "spd_red" to Triple("wpn_spd_red", "gallery/spd_red/option_b.png", "8515dac56f4bc78e61763bae2c9550f5"),
            "spd_blue" to Triple("wpn_spd_blue", "gallery/spd_blue/option_b.png", "d9975f090a37bbc9e4e9df351bdd2f96"),
            "spd_green" to Triple("wpn_spd_green", "gallery/spd_green/option_b.png", "e30c354b640e1e97916810d557383530"),
            "spd_shadow" to Triple("wpn_spd_shadow", "gallery/spd_shadow/option_b.png", "b1c774e8ab2bebdb1fe5b88fe4c86ad0"),
            "zeo_gold" to Triple("wpn_zeo_gold", "gallery/zeo_gold/option_b.png", "63e563b4f689c4803cafe62c6a38daa2"),
            "zeo_auric" to Triple("wpn_zeo_auric", "gallery/zeo_auric/option_b.png", "bbfcc0539c6f2aefb7b57c5435c1d310"),
            "ranger_turtle" to Triple("wpn_turtle_hermes", "gallery/ranger_turtle/option_b.png", "09fd9a56dd1de2fa44fc8c702697ca6f"),
            "alien_white" to Triple("wpn_alien_white", "gallery/alien_white/option_b.png", "f9da9f39855c9c26716abf4f7cde724d"),
            "alien_red" to Triple("wpn_alien_red", "gallery/alien_red/option_b.png", "6ea1f9bd804cc20a0e0fb7d6f89284c6"),
            "alien_blue" to Triple("wpn_alien_blue", "gallery/alien_blue/option_b.png", "d2979e8c883bd1c82af11691acbca794"),
            "alien_yellow" to Triple("wpn_alien_yellow", "gallery/alien_yellow/option_b.png", "8d402e7f47b60ff0745947cae9b9edcb"),
            "alien_black" to Triple("wpn_alien_black", "gallery/alien_black/option_b.png", "b9c944de85afc9aa5aa3ab0fe97512e3"),
            "ninja_crimson" to Triple("wpn_ninja_crimson", "gallery/ninja_crimson/option_b.png", "6e66eb37eed719fb0b00504d87d4ff6e"),
            "ninja_navy" to Triple("wpn_ninja_navy", "gallery/ninja_navy/option_b.png", "c00b1de21a69a3e543e8448adf01b099"),
            "ninja_red" to Triple("wpn_ninja_red", "gallery/ninja_red/option_b.png", "a35064d530df762e11cd2cf65c263efd"),
            "ninja_blue" to Triple("wpn_ninja_blue", "gallery/ninja_blue/option_b.png", "4025265ce6f651e1ad91dced51362eaf"),
            "ninja_yellow" to Triple("wpn_ninja_yellow", "gallery/ninja_yellow/option_b.png", "ed2de823e0bf253ee1d1f10a414580bf"),
            "ninja_green" to Triple("wpn_ninja_green", "gallery/ninja_green/option_b.png", "ce72a98838510d2f954f70b4fedd4c86"),
            "dairanger_red" to Triple("wpn_dairanger_red", "gallery/dairanger_red/option_b.png", "0acb59b97eaa077773f21cdae5b2e66d"),
            "turbo_green" to Triple("wpn_turbo_green", "gallery/turbo_green/option_b.png", "cc72570599ca7855e6626fbb2fe451b7"),
            "turbo_pink" to Triple("wpn_turbo_pink", "gallery/turbo_pink/option_b.png", "fd43d4b67cfb61c6ee53f9bcd662b3d2"),
            "turbo_red" to Triple("wpn_turbo_red", "gallery/turbo_red/option_b.png", "9f8297e5db3b19af50b4d1dbf531da73"),
            "turbo_blue" to Triple("wpn_turbo_blue", "gallery/turbo_blue/option_b.png", "4c65d80883285f073e5868fdd9012184"),
            "turbo_yellow" to Triple("wpn_turbo_yellow", "gallery/turbo_yellow/option_b.png", "c3f4dd4e113b67ff24728a57ec03585f"),
            "turbo_blue_centurion" to Triple("wpn_turbo_blue_centurion", "gallery/turbo_blue_centurion/option_b.png", "44803b13b8daaa83b483a98615628af4"),
            "in_space_red" to Triple("wpn_in_space_red", "gallery/in_space_red/option_b.png", "e517b1bc62c377f6b18c8a8e2a6fa398"),
            "in_space_black" to Triple("wpn_in_space_black", "gallery/in_space_black/option_b.png", "9beb913370c2f4b4775c8d933c86f063"),
            "in_space_blue" to Triple("wpn_in_space_blue", "gallery/in_space_blue/option_b.png", "3c125d97cdef852cdb9286ff89cd7ac5"),
            "in_space_yellow" to Triple("wpn_in_space_yellow", "gallery/in_space_yellow/option_b.png", "68d768f4b2e8db4abf957a9756f52cb4"),
            "in_space_pink" to Triple("wpn_in_space_pink", "gallery/in_space_pink/option_b.png", "bddc85b1eae8043fce061a7bf8c5f59b"),
            "lost_galaxy_phoenix" to Triple("wpn_lost_galaxy_phoenix", "gallery/lost_galaxy_phoenix/option_b.png", "7989b3530e2088fde0b92b50db1a371f"),
            "ranger_titanium" to Triple("wpn_titanium_laser", "gallery/ranger_titanium/option_b.png", "6b276af39c3e8bad438ef3280593174b"),
        )

        assertEquals(expectedLocked.size, ApprovedRangerArtworkRegistry.allApprovedSpecs.size)
        expectedLocked.forEach { (rangerId, expected) ->
            assertTrue("$rangerId should be locked approved", ApprovedRangerArtworkRegistry.isLockedApproved(rangerId))
            val spec = ApprovedRangerArtworkRegistry.resolveForRanger(rangerId)
            assertNotNull("Spec missing for $rangerId", spec)
            assertEquals(expected.first, spec!!.weaponId)
            assertEquals(expected.second, spec.sourceArtifactFile)
            assertEquals(expected.third, spec.sourceMd5)
            assertEquals(RangerArtworkApprovalStatus.APPROVED_LOCKED, spec.status)
            assertEquals(1024, spec.spriteWidthPx)
            assertEquals(1024, spec.spriteHeightPx)
            assertTrue("Helmet crop x out of bounds for $rangerId", spec.helmetSrcOffset.x >= 0)
            assertTrue("Helmet crop y out of bounds for $rangerId", spec.helmetSrcOffset.y >= 0)
            assertTrue("Helmet crop width must be positive for $rangerId", spec.helmetSrcSize.width > 0)
            assertTrue("Helmet crop height must be positive for $rangerId", spec.helmetSrcSize.height > 0)
            assertTrue(
                "Helmet crop exceeds sprite width for $rangerId",
                spec.helmetSrcOffset.x + spec.helmetSrcSize.width <= spec.spriteWidthPx,
            )
            assertTrue(
                "Helmet crop exceeds sprite height for $rangerId",
                spec.helmetSrcOffset.y + spec.helmetSrcSize.height <= spec.spriteHeightPx,
            )
            assertNotNull("Weapon spec missing for $rangerId", ApprovedRangerArtworkRegistry.resolveForWeapon(rangerId))
            assertTrue(
                "Weapon style missing in Hd2dSignatureWeaponRegistry for $rangerId",
                Hd2dSignatureWeaponRegistry.hasExplicitSprite(rangerId),
            )
            val catalogWeapon = SignatureWeaponCatalog.weaponFor(rangerId)
            assertNotNull("Missing SignatureWeaponCatalog entry for $rangerId", catalogWeapon)
            assertEquals("Weapon ID mismatch for $rangerId", spec.weaponId, catalogWeapon.id)
            assertTrue(
                "Expected at least 3 signature moves for $rangerId",
                RangerMoveCatalog.movesFor(rangerId).size >= 3,
            )
            BattlePassCatalog.suitsForRanger(rangerId).forEach { suit ->
                val suitSpec = Hd2dRangerRegistry.resolve(rangerId, suitFormId = suit.id)
                assertEquals(suit.id, suitSpec.suitFormId)
            }
        }

        // Unapproved alternate suit forms must not be overwritten by the standard locked PNG
        assertNull(ApprovedRangerArtworkRegistry.resolveForRanger("mmpr_red", "suit_mmpr_red_dragon_shield"))

        // Approved Phase 2 MMPR Green alternate suit forms resolve to their bespoke locked Option B PNGs
        val metallicGreenSuit = ApprovedRangerArtworkRegistry.resolveForRanger("mmpr_green", "suit_mmpr_green_metallic")
        assertNotNull("Metallic Emerald Armor should resolve to locked Option B PNG", metallicGreenSuit)
        assertEquals("gallery/suits/suit_mmpr_green_metallic/option_b.png", metallicGreenSuit!!.sourceArtifactFile)
        assertEquals("1032d86b4922f717171c16698b8aeb9d", metallicGreenSuit.sourceMd5)

        val whiteTigerGreenSuit = ApprovedRangerArtworkRegistry.resolveForRanger("mmpr_green", "suit_mmpr_green_white_tiger")
        assertNotNull("White Tiger Paradigm should resolve to locked Option B PNG", whiteTigerGreenSuit)
        assertEquals("gallery/suits/suit_mmpr_green_white_tiger/option_b.png", whiteTigerGreenSuit!!.sourceArtifactFile)
        assertEquals("7e4a942be8d32e19eccb1cdb4441ba51", whiteTigerGreenSuit.sourceMd5)
        assertEquals("wpn_suit_mmpr_green_white_tiger", whiteTigerGreenSuit.weaponId)

        // Approved Phase 3 MMPR & Ninja Storm Zord & Megazord PNGs resolve to their locked 1024x1024 Option B PNGs & scale rules
        val dragonzordSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_dragonzord")
        assertNotNull("Dragonzord should resolve to locked Option B Zord PNG", dragonzordSpec)
        assertEquals("gallery/zords/zord_dragonzord/option_b.png", dragonzordSpec!!.sourceArtifactFile)
        assertEquals("fa802dc5465d2800630518d04ad5d96a", dragonzordSpec.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.DINOSAUR, dragonzordSpec.visualForm)
        assertEquals(148f, dragonzordSpec.scaleRule.baseReferenceSpanPx, 0.01f)
        assertEquals(1.06f, dragonzordSpec.scaleRule.displayScaleMultiplier, 0.01f)

        val dinoMegazordSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_dino_megazord")
        assertNotNull("Dino Megazord should resolve to locked Option B PNG", dinoMegazordSpec)
        assertEquals("4ab5739f848f00f8a760483923031d30", dinoMegazordSpec!!.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.COMBINED_MEGAZORD, dinoMegazordSpec.visualForm)

        val megaDragonzordSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("combo_mega_dragonzord")
        assertNotNull("Mega Dragonzord should resolve to locked Option B PNG", megaDragonzordSpec)
        assertEquals("d0a80fb318a2e193194aba852b2bf2ed", megaDragonzordSpec!!.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.COMBINED_MEGAZORD, megaDragonzordSpec.visualForm)

        val battleModeSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_dragonzord_battle_mode")
        assertNotNull("Dragonzord Battle Mode should resolve to locked Option B PNG", battleModeSpec)
        assertEquals("b31c77fdcc0b0712209e930e0a6e90d5", battleModeSpec!!.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.COMBINED_MEGAZORD, battleModeSpec.visualForm)

        val crimsonBeetleSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_crimson_beetle")
        assertNotNull("Crimson Beetle Zord should resolve to locked Option B PNG", crimsonBeetleSpec)
        assertEquals("3456153b8b41e716b0cc3e408cc1af9d", crimsonBeetleSpec!!.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.ANIMAL, crimsonBeetleSpec.visualForm)

        val navyBeetleSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_navy_beetle")
        assertNotNull("Navy Beetle Zord should resolve to locked Option B PNG", navyBeetleSpec)
        assertEquals("fd59ee68dc8f644547c6f3a9e8f90952", navyBeetleSpec!!.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.ANIMAL, navyBeetleSpec.visualForm)

        val thunderMegazordSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("combo_ninja_thunder_megazord")
        assertNotNull("Thunder Megazord should resolve to locked Option B PNG", thunderMegazordSpec)
        assertEquals("ca89f58e0ae2d4e8809bface45ce4634", thunderMegazordSpec!!.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.COMBINED_MEGAZORD, thunderMegazordSpec.visualForm)

        val pipelineReport = com.example.ui.hd2d.OverhaulPipelineCatalog.buildReport()
        assertEquals(43, pipelineReport.lockedBaseRangers)
        assertEquals(9, pipelineReport.lockedSuitFormPngs)
        assertEquals(33, pipelineReport.lockedZordPngs)

        val turboMegazordSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_turbo_megazord")
        assertNotNull("Turbo Megazord should resolve to locked Option B PNG", turboMegazordSpec)
        assertEquals("89f757246f08e8b32c1b39bacc086320", turboMegazordSpec!!.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.COMBINED_MEGAZORD, turboMegazordSpec.visualForm)

        // Unapproved Batch 2 Rangers must NOT be marked approved in production yet
        listOf("in_space_silver", "mystic_red").forEach { unapprovedId ->
            assertFalse("$unapprovedId must not be locked approved yet", ApprovedRangerArtworkRegistry.isLockedApproved(unapprovedId))
            assertNull(ApprovedRangerArtworkRegistry.resolveForRanger(unapprovedId))
        }
    }
}
