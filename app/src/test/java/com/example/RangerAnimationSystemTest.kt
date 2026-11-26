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

        assertEquals(41, report.totalRangersAudited)
        assertEquals(11, report.categoriesPerRanger)
        assertEquals(41 * 11, report.totalSequencesBuilt)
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
        // Every single one of the 41 Rangers has a unique named victory choreography!
        assertEquals(
            "Every Ranger should have a unique victory choreography name",
            41,
            report.uniqueVictoryChoreographies,
        )
        // High diversity of combined personality profiles (not clones)
        assertTrue(
            "Expected at least 35 distinct personality combinations across 41 Rangers, got ${report.uniquePersonalitySignatures}",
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
            "mmpr_ninjor" to Triple("wpn_mmpr_ninjor", "gallery/mmpr_ninjor/option_b.png", "5f2e2ef0782fa282382b55d410973674"),
            "dino_white" to Triple("wpn_dino_white", "gallery/dino_white/option_b.png", "53a8e6824f0c73a73f675fe274b09635"),
            "spd_green" to Triple("wpn_spd_green", "gallery/spd_green/option_b.png", "e30c354b640e1e97916810d557383530"),
            "zeo_gold" to Triple("wpn_zeo_gold", "gallery/zeo_gold/option_b.png", "63e563b4f689c4803cafe62c6a38daa2"),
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

        // Approved Phase 3 Dragonzord resolves to its locked 1024x1024 Option B PNG and DINOSAUR scale rule
        val dragonzordSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_dragonzord")
        assertNotNull("Dragonzord should resolve to locked Option B Zord PNG", dragonzordSpec)
        assertEquals("gallery/zords/zord_dragonzord/option_b.png", dragonzordSpec!!.sourceArtifactFile)
        assertEquals("ad7ee49ddcead3b90811db8475c14814", dragonzordSpec.sourceMd5)
        assertEquals(com.example.ui.hd2d.ZordVisualForm.DINOSAUR, dragonzordSpec.visualForm)
        assertEquals(148f, dragonzordSpec.scaleRule.baseReferenceSpanPx, 0.01f)
        assertEquals(1.06f, dragonzordSpec.scaleRule.displayScaleMultiplier, 0.01f)

        val pipelineReport = com.example.ui.hd2d.OverhaulPipelineCatalog.buildReport()
        assertEquals(9, pipelineReport.lockedBaseRangers)
        assertEquals(2, pipelineReport.lockedSuitFormPngs)
        assertEquals(1, pipelineReport.lockedZordPngs)

        // Flagged for accuracy review & unapproved Rangers must NOT be marked approved in production
        listOf("dino_red", "dino_black", "dino_yellow", "spd_red", "spd_blue", "spd_shadow").forEach { unapprovedId ->
            assertFalse("$unapprovedId must not be locked approved yet", ApprovedRangerArtworkRegistry.isLockedApproved(unapprovedId))
            assertNull(ApprovedRangerArtworkRegistry.resolveForRanger(unapprovedId))
        }
    }
}
