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

        assertEquals(53, report.totalRangersAudited)
        assertEquals(11, report.categoriesPerRanger)
        assertEquals(53 * 11, report.totalSequencesBuilt)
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
            53,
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
            if (suit.isModeChangeForm) {
                assertTrue(
                    "Sheet for ${suit.rangerId} should list mode-change suit ${suit.id}",
                    suit.id in sheet.supportedSuitFormIds,
                )
            }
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
            "mmpr_red" to Triple("wpn_mmpr_red", "prototypes/option_b.png", "e9881e1c628215bb529521b70a79f46a"),
            "mmpr_green" to Triple("wpn_mmpr_green", "gallery/mmpr_green/option_b.png", "15550c14859787ddd4579216ab8f7634"),
            "mmpr_blue" to Triple("wpn_mmpr_blue", "gallery/mmpr_blue/option_b.png", "b00c54ad6ba595d71ff4f87ba6aa7336"),
            "mmpr_pink" to Triple("wpn_mmpr_pink", "gallery/mmpr_pink/option_b.png", "86cd162231e028489f1f85ffddcbac71"),
            "mmpr_white" to Triple("wpn_mmpr_white", "gallery/mmpr_white/option_b.png", "ceb7c26154d63324579c2048ab34576c"),
            "mmpr_ninjor" to Triple("wpn_mmpr_ninjor", "gallery/mmpr_ninjor/option_b.png", "4ec4141ecaacb623e85ec4dc35e2b222"),
            "dino_red" to Triple("wpn_dino_red", "gallery/dino_red/option_b.png", "82179d777fa54511a915b2660cdb88c1"),
            "dino_yellow" to Triple("wpn_dino_yellow", "gallery/dino_yellow/option_b.png", "11b4a7d17af5970864b2c50c2e21c684"),
            "dino_black" to Triple("wpn_dino_black", "gallery/dino_black/option_b.png", "e4b4011d2af5a8e1f28c53e473fc162a"),
            "dino_white" to Triple("wpn_dino_white", "gallery/dino_white/option_b.png", "e3147137985bc7ca6777d9737bf0ce24"),
            "spd_red" to Triple("wpn_spd_red", "gallery/spd_red/option_b.png", "1b0fd3cf5184de936c10e4d71973cc72"),
            "spd_blue" to Triple("wpn_spd_blue", "gallery/spd_blue/option_b.png", "4f42a66b6abf8a77044ba7b6a5fbccf4"),
            "spd_green" to Triple("wpn_spd_green", "gallery/spd_green/option_b.png", "006f4c59f85d464c02a25f19fefae771"),
            "spd_shadow" to Triple("wpn_spd_shadow", "gallery/spd_shadow/option_b.png", "58c9cf4541d476d81da8d34d013eb99e"),
            "zeo_gold" to Triple("wpn_zeo_gold", "gallery/zeo_gold/option_b.png", "08826e2f98b8a6906b91da77f105ec41"),
            "zeo_auric" to Triple("wpn_zeo_auric", "gallery/zeo_auric/option_b.png", "7af800e849b6b64b1e765631fc18e92b"),
            "ranger_turtle" to Triple("wpn_turtle_hermes", "gallery/ranger_turtle/option_b.png", "9275c3e32645d4514c71fafd50ea790a"),
            "alien_white" to Triple("wpn_alien_white", "gallery/alien_white/option_b.png", "bdf629fb60f5af7a6f1f9d76b54131ab"),
            "alien_red" to Triple("wpn_alien_red", "gallery/alien_red/option_b.png", "0b8c34b7abda8d3800147df35cc9ef05"),
            "alien_blue" to Triple("wpn_alien_blue", "gallery/alien_blue/option_b.png", "84ca79254057395557129fe7b754ecff"),
            "alien_yellow" to Triple("wpn_alien_yellow", "gallery/alien_yellow/option_b.png", "7deafab8eda53a8abb29b726ed06bcd7"),
            "alien_black" to Triple("wpn_alien_black", "gallery/alien_black/option_b.png", "ebdbb8e71f419b6946c23ae31e1cc64a"),
            "ninja_crimson" to Triple("wpn_ninja_crimson", "gallery/ninja_crimson/option_b.png", "e4bd316322f2f85e1dfb667c45df7c69"),
            "ninja_navy" to Triple("wpn_ninja_navy", "gallery/ninja_navy/option_b.png", "a4e9ed177f832d28968293ec65081e3e"),
            "ninja_red" to Triple("wpn_ninja_red", "gallery/ninja_red/option_b.png", "4840cb9f1d4e1ddcf641330eef829534"),
            "ninja_blue" to Triple("wpn_ninja_blue", "gallery/ninja_blue/option_b.png", "5ac1d284726c57952ff4aa91640d142d"),
            "ninja_yellow" to Triple("wpn_ninja_yellow", "gallery/ninja_yellow/option_b.png", "291cf8dba025f01cfe4e8427168a39db"),
            "ninja_green" to Triple("wpn_ninja_green", "gallery/ninja_green/option_b.png", "ce72a98838510d2f954f70b4fedd4c86"),
            "dairanger_red" to Triple("wpn_dairanger_red", "gallery/dairanger_red/option_b.png", "0acb59b97eaa077773f21cdae5b2e66d"),
            "turbo_green" to Triple("wpn_turbo_green", "gallery/turbo_green/option_b.png", "2884c461870ef461ade653e3a9ec4b03"),
            "turbo_pink" to Triple("wpn_turbo_pink", "gallery/turbo_pink/option_b.png", "bf75aca022ddf173d95d31bd912d49c1"),
            "turbo_red" to Triple("wpn_turbo_red", "gallery/turbo_red/option_b.png", "a0cb5bb072123156c7d83b2b31b15634"),
            "turbo_blue" to Triple("wpn_turbo_blue", "gallery/turbo_blue/option_b.png", "8a3c386256650fa5fe5f2d0cd765ac79"),
            "turbo_yellow" to Triple("wpn_turbo_yellow", "gallery/turbo_yellow/option_b.png", "6d1242c5aeafcb1c9117f99a612bfb67"),
            "turbo_blue_centurion" to Triple("wpn_turbo_blue_centurion", "gallery/turbo_blue_centurion/option_b.png", "68e3bb07ab1c0cbae1d9497b6d2a5174"),
            "in_space_red" to Triple("wpn_in_space_red", "gallery/in_space_red/option_b.png", "6a1f64f844801fff56594bbe9f566161"),
            "in_space_black" to Triple("wpn_in_space_black", "gallery/in_space_black/option_b.png", "338b683744859f0c85e03bb35a9c4cc6"),
            "in_space_blue" to Triple("wpn_in_space_blue", "gallery/in_space_blue/option_b.png", "51e04892a0989375f3049401481222b6"),
            "in_space_yellow" to Triple("wpn_in_space_yellow", "gallery/in_space_yellow/option_b.png", "554175cb384d98f97ff60c5570ee39db"),
            "in_space_pink" to Triple("wpn_in_space_pink", "gallery/in_space_pink/option_b.png", "68d7a40c8a59f4143e82907734541db2"),
            "in_space_silver" to Triple("wpn_in_space_silver", "gallery/in_space_silver/option_b.png", "bae0246ca391c6798a9dc047edd8ce49"),
            "mystic_red" to Triple("wpn_mystic_red", "gallery/mystic_red/option_b.png", "c8426ebd63449a3fd90a602ccbdfcd00"),
            "mystic_blue" to Triple("wpn_mystic_blue", "gallery/mystic_blue/option_b.png", "5f9a0e507b94431958eebda6e3d9962a"),
            "mystic_green" to Triple("wpn_mystic_green", "gallery/mystic_green/option_b.png", "43a233e41278c764f881dd10a01829e9"),
            "mystic_gold" to Triple("wpn_mystic_gold", "gallery/mmb_solaris_batch/solaris_knight_ranger_candidate.png", "30f17951daa3cddd8fde70822653980a"),
            "lost_galaxy_phoenix" to Triple("wpn_lost_galaxy_phoenix", "gallery/lost_galaxy_phoenix/option_b.png", "8e722f92b02d4782ad580dfb5a8b22b8"),
            "ranger_titanium" to Triple("wpn_titanium_laser", "gallery/ranger_titanium/option_b.png", "789c6deacec9fb81d3b763be8e423edc"),
            "jungle_purple" to Triple("wpn_jungle_purple", "gallery/jungle_purple/option_b.png", "0f3606b8ce9816abdc657d8a71180497"),
            "overdrive_blue" to Triple("wpn_overdrive_blue", "src/assets/images/overdrive_blue_option_b_chibi_ranger_1796262686442.jpg", "fc83e449a4b0dbc7c94f6bff5b8e8b02"),
            "time_force_pink" to Triple("wpn_time_force_pink", "gallery/time_force_pink/option_b.png", "17c76dda1fb9686fbc9aaa55761d57a1"),
            "ranger_phantom" to Triple("wpn_phantom", "phantom_ranger_v1/rgba/p01_phantom_ranger_base.png", "f310fe14f04561b01bfaa7575cb71342"),
            "lost_galaxy_magna_defender" to Triple("wpn_lost_galaxy_magna_defender", "gallery/lost_galaxy_magna_defender/option_b.png", "dbd598ae4e00ab60cfd0f726bb8490dc"),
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

        // Retired red metallic alternate suit must remain removed; combined Metallic Dragon Armor resolves to locked Option B PNG
        assertNull(ApprovedRangerArtworkRegistry.resolveForRanger("mmpr_red", "suit_mmpr_red_metallic"))
        val metallicDragonSuit = ApprovedRangerArtworkRegistry.resolveForRanger("mmpr_red", "suit_mmpr_red_dragon_shield")
        assertNotNull("Metallic Dragon Armor should resolve to locked Option B PNG", metallicDragonSuit)
        assertEquals("gallery/suits/suit_mmpr_red_dragon_shield/option_b.png", metallicDragonSuit!!.sourceArtifactFile)
        assertEquals("c6d1f0766c984e2749e9ff52176b7e73", metallicDragonSuit.sourceMd5)

        // Approved Phase 2 MMPR Green alternate suit forms resolve to their bespoke locked Option B PNGs
        val metallicGreenSuit = ApprovedRangerArtworkRegistry.resolveForRanger("mmpr_green", "suit_mmpr_green_metallic")
        assertNotNull("Metallic Emerald Armor should resolve to locked Option B PNG", metallicGreenSuit)
        assertEquals("gallery/suits/suit_mmpr_green_metallic/option_b.png", metallicGreenSuit!!.sourceArtifactFile)
        assertEquals("725d1e69db4f7741eb2658b3cf3b773c", metallicGreenSuit.sourceMd5)
        assertNull("White Tiger Paradigm suit was removed from the game", ApprovedRangerArtworkRegistry.resolveForRanger("mmpr_green", "suit_mmpr_green_white_tiger"))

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
        assertEquals("2d1b2293cb16cee7f6f79ec93383c607", dinoMegazordSpec!!.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.COMBINED_MEGAZORD, dinoMegazordSpec.visualForm)

        val megaDragonzordSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("combo_mega_dragonzord")
        assertNotNull("Mega Dragonzord should resolve to locked Option B PNG", megaDragonzordSpec)
        assertEquals("64d09dba864117472fd5ff2ee9a9793a", megaDragonzordSpec!!.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.COMBINED_MEGAZORD, megaDragonzordSpec.visualForm)

        val battleModeSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_dragonzord_battle_mode")
        assertNotNull("Dragonzord Battle Mode should resolve to locked Option B PNG", battleModeSpec)
        assertEquals("a90e095d1de06655b6588f2a46c15933", battleModeSpec!!.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.COMBINED_MEGAZORD, battleModeSpec.visualForm)

        val crimsonBeetleSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_crimson_beetle")
        assertNotNull("Crimson Beetle Zord should resolve to locked Option B PNG", crimsonBeetleSpec)
        assertEquals("750bbf119b3d5a8cc9b8926b0a801b5c", crimsonBeetleSpec!!.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.ANIMAL, crimsonBeetleSpec.visualForm)

        val navyBeetleSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_navy_beetle")
        assertNotNull("Navy Beetle Zord should resolve to locked Option B PNG", navyBeetleSpec)
        assertEquals("e2cbf856d3a9fb930e18995b05dd988b", navyBeetleSpec!!.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.ANIMAL, navyBeetleSpec.visualForm)

        val thunderMegazordSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("combo_ninja_thunder_megazord")
        assertNotNull("Thunder Megazord should resolve to locked Option B PNG", thunderMegazordSpec)
        assertEquals("9edc98492b4b06a8c75f6f2f696e1398", thunderMegazordSpec!!.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.COMBINED_MEGAZORD, thunderMegazordSpec.visualForm)

        val pipelineReport = com.example.ui.hd2d.OverhaulPipelineCatalog.buildReport()
        assertEquals(53, pipelineReport.lockedBaseRangers)
        assertEquals(22, pipelineReport.lockedSuitFormPngs)
        assertEquals(58, pipelineReport.lockedZordPngs)

        val turboMegazordSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_turbo_megazord")
        assertNotNull("Turbo Megazord should resolve to locked Option B PNG", turboMegazordSpec)
        assertEquals("13109332e97f8c8460c8e50946869292", turboMegazordSpec!!.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.COMBINED_MEGAZORD, turboMegazordSpec.visualForm)

        // Newly approved Batch 2 Rangers + Time Force Pink must resolve cleanly in production
        listOf("in_space_silver", "mystic_red", "mystic_blue", "mystic_green", "mystic_gold", "time_force_pink").forEach { approvedId ->
            assertTrue("$approvedId must be locked approved", ApprovedRangerArtworkRegistry.isLockedApproved(approvedId))
            assertNotNull(ApprovedRangerArtworkRegistry.resolveForRanger(approvedId))
        }
    }
}
