package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.combat.BattleLaunchConfig
import com.example.combat.BattleMode
import com.example.combat.BattleResultSummary
import com.example.combat.VictoryDifficultyTier
import com.example.combat.VictoryFormationPattern
import com.example.combat.VictoryPresentationSpec
import com.example.combat.battlefield.BattlefieldEnvironmentRegistry
import com.example.model.ActivityRatingType
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerId
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.model.PerformanceBreakdown
import com.example.model.PerformanceCategoryScore
import com.example.model.RewardCardVisualKind
import com.example.ui.presentation.LivingGraphicNovelDirector
import com.example.ui.presentation.LivingGraphicNovelHost
import com.example.ui.presentation.PresentationAssetResolver
import com.example.ui.presentation.PresentationEventAdapters
import com.example.ui.presentation.PresentationLevel
import com.example.ui.presentation.VictoryEnsembleLayoutSolver
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.CombatViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

/**
 * Batch 7 Verification Suite — Mission Completion & Victory Presentation.
 *
 * Verifies:
 * 1. Successful mission transition into Living Graphic Novel victory presentation with authentic environment & identity.
 * 2. Failure state retains defeat behavior and never displays victory roll call, victory poses, or victory rewards.
 * 3. Accurate participating Ranger identification (no non-participating Rangers, no bogus fallback IDs).
 * 4. No missing or duplicated participating Rangers (including fallen squadmates & duplicate input lists).
 * 5. Combined Ranger Roll Call geometry & UI across solo (1), duo (2), triad (3), classic (5), 6-Ranger, and large (8/10) teams.
 * 6. Individual victory poses, character-specific suits/weapons, Suited & Helmeted enforcement, and interactive spotlighting.
 * 7. Programmatic victory & roll-call asset audit across the entire roster + graceful missing-asset fallback handling.
 * 8. Authoritative results, 5-star performance breakdown, telemetry, and unlock display matching BattleResultSummary.
 * 9. Exact authoritative reward mirroring without recalculation or mutation in the presentation layer.
 * 10. Strict idempotency / deduplication on revisit, refresh, lifecycle pause/resume, and duplicate enqueue.
 * 11. Preservation of 5-star event mission presentation & campaign Act outro chaining.
 * 12. Responsive layout at 135% font scale on compact (360x640) and Galaxy S25 (412x915) viewports.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w412dp-h915dp-xxhdpi")
class Batch7MissionVictoryPresentationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun successfulTeamMission_transitionsIntoLivingGraphicNovelWithAuthenticEnvironmentAndTeamIdentity() {
        val participating = listOf("mmpr_red", "mmpr_blue", "mmpr_pink")
        val spec = VictoryPresentationSpec(
            participatingRangerIds = participating,
            participatingNames = listOf("Red Tyranno", "Blue Tricera", "Pink Pterodactyl"),
            formationLabel = "MIGHTY MORPHIN FORMATION",
            specialTeamTitle = "MIGHTY MORPHIN FORMATION",
            difficultyTier = VictoryDifficultyTier.BOSS,
            isBossVictory = true,
            equippedSuits = mapOf("mmpr_red" to "suit_mmpr_red_dragon_shield"),
            formationPattern = VictoryFormationPattern.MMPR_DIAMOND,
        )
        val summary = BattleResultSummary(
            victory = true,
            mode = BattleMode.MISSION,
            title = "Desert Foundry Breakthrough",
            subtitle = "Goldar's siege forces routed.",
            coinsEarned = 1400,
            crystalsEarned = 60,
            playerXpEarned = 220,
            starsEarned = 5,
            starCriteriaText = "All 5 mission performance criteria mastered.",
            victoryPresentation = spec,
            battleInstanceId = "b7_team_victory_01",
        )

        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = summary,
            battleInstanceId = summary.battleInstanceId,
            environmentId = BattlefieldEnvironmentRegistry.DESERT_FOUNDRY.id,
            participatingRangerIds = participating,
            equippedSuits = spec.equippedSuits,
            turnsTaken = 6,
            onContinue = {},
        )

        val mr = requireNotNull(evt.missionResult)
        assertEquals(PresentationLevel.LEVEL_2_ANIMATED_REVEAL, evt.level)
        assertEquals(BattlefieldEnvironmentRegistry.DESERT_FOUNDRY.id, evt.environment.environmentId)
        assertEquals(BattlefieldEnvironmentRegistry.DESERT_FOUNDRY.displayName, mr.environmentDisplayName)
        assertEquals("Desert Foundry Breakthrough", evt.title)
        assertFalse("3-Ranger mission must not be classified as solo", mr.isSoloMission)
        assertEquals(participating, mr.participatingRangers.map { it.rangerId })
        assertEquals(3, evt.effectiveScenes.first().ensembleSubjects.size)
        assertEquals("suit_mmpr_red_dragon_shield", mr.participatingRangers.first().suitFormId)
        assertEquals("MIGHTY MORPHIN FORMATION", mr.specialTeamTitle)
        assertEquals("BOSS VICTORY", mr.difficultyBadge)
    }

    @Test
    fun soloMission_preservesSoloDistinctionAndDoesNotFabricateTeammates() {
        val summary = BattleResultSummary(
            victory = true,
            mode = BattleMode.MISSION,
            title = "Lone Ranger Recon",
            subtitle = "Solo patrol complete.",
            coinsEarned = 500,
            starsEarned = 4,
            battleInstanceId = "b7_solo_victory_01",
        )

        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = summary,
            battleInstanceId = summary.battleInstanceId,
            environmentId = BattlefieldEnvironmentRegistry.COASTAL_WIND_CLIFFS.id,
            participatingRangerIds = listOf("ninja_red"),
            onContinue = {},
        )

        val mr = evt.missionResult!!
        assertTrue("1-Ranger mission must be flagged solo", mr.isSoloMission)
        assertEquals(listOf("ninja_red"), mr.participatingRangers.map { it.rangerId })
        assertEquals("SOLO HERO SPOTLIGHT", mr.formationLabel)
        assertEquals(1, evt.effectiveScenes.first().ensembleSubjects.size)
        assertEquals(BattlefieldEnvironmentRegistry.COASTAL_WIND_CLIFFS.id, evt.environment.environmentId)
    }

    @Test
    fun failureState_retainsDefeatBehaviorWithNoVictoryRollCallOrVictoryRewards() {
        val director = LivingGraphicNovelDirector()
        var exitCount = 0
        val defeatSummary = BattleResultSummary(
            victory = false,
            mode = BattleMode.MISSION,
            title = "Moon Palace Assault",
            subtitle = "Squad overwhelmed — regroup at Command HQ.",
            coinsEarned = 0,
            crystalsEarned = 0,
            starsEarned = 0,
            victoryPresentation = null,
            battleInstanceId = "b7_defeat_01",
        )

        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = defeatSummary,
            battleInstanceId = defeatSummary.battleInstanceId,
            environmentId = BattlefieldEnvironmentRegistry.MOON_THRONE_SANCTUM.id,
            participatingRangerIds = listOf("mmpr_red", "mmpr_blue", "mmpr_pink"),
            onContinue = { exitCount++ },
        )

        val defeatMr = requireNotNull(evt.missionResult)
        assertFalse(defeatMr.victory)
        assertTrue("Defeat must NOT populate victory participating roll-call records", defeatMr.participatingRangers.isEmpty())
        assertTrue("Defeat must NOT populate victory ensemble subjects", evt.effectiveScenes.first().ensembleSubjects.isEmpty())
        assertTrue("Defeat must NOT grant victory rewards", evt.rewardItems.isEmpty())
        assertEquals("RETURN TO BASE", evt.buttonLabel)
        assertTrue(evt.kicker.contains("DEFEAT"))

        assertTrue(director.enqueue(evt))
        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(412.dp, 915.dp)) {
                    LivingGraphicNovelHost(director = director)
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("lgn_mission_result_card").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_victory_roster_strip").assertDoesNotExist()
        composeRule.onNodeWithTag("lgn_victory_stage_banner").assertDoesNotExist()
        composeRule.onNodeWithTag("lgn_mission_star_row").assertDoesNotExist()
        composeRule.onNodeWithTag("lgn_continue_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(1, exitCount)
    }

    @Test
    fun participatingRangerIdentification_excludesNonParticipantsZordsAndDeduplicatesCleanly() {
        val combatVm = CombatViewModel()
        val mission = GameCatalog.missions.first()

        // Empty participating list must NEVER fabricate a non-participating Ranger like mmpr_red
        val emptySpec = combatVm.buildVictoryPresentationSpec(
            participatingIds = listOf("zord_dino_megazord", "", "combo_ninja_thunder_megazord"),
            cfg = BattleLaunchConfig.Mission(mission),
        )
        assertTrue("Zord-only / empty list must not invent mmpr_red", emptySpec.participatingRangerIds.isEmpty())

        // Duplicate IDs + Zord IDs must be cleaned to strictly one entry per participating Ranger
        val noisyIds = listOf("spd_red", "spd_blue", "spd_red", "zord_delta_squad", "spd_green", "spd_blue")
        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = BattleResultSummary(
                victory = true,
                mode = BattleMode.MISSION,
                title = "S.P.D. Patrol",
                subtitle = "Perimeter cleared.",
                battleInstanceId = "b7_dedupe_rangers_01",
            ),
            battleInstanceId = "b7_dedupe_rangers_01",
            participatingRangerIds = noisyIds,
            survivedRangerIds = setOf("spd_red", "spd_green"), // spd_blue fell during combat but participated!
            onContinue = {},
        )

        val records = evt.missionResult!!.participatingRangers
        assertEquals(listOf("spd_red", "spd_blue", "spd_green"), records.map { it.rangerId })
        assertFalse("Non-participating Ranger must never appear", records.any { it.rangerId == "mmpr_red" })
        assertTrue("Surviving Ranger marked survived", records.first { it.rangerId == "spd_red" }.survived)
        assertFalse("Fallen participating Ranger still included with survived=false", records.first { it.rangerId == "spd_blue" }.survived)
    }

    @Test
    fun combinedRollCallGeometry_scalesCleanlyAcrossAllTeamSizesIncludingLargeTeams() {
        val teamSizes = listOf(1, 2, 3, 4, 5, 6, 8, 10)
        teamSizes.forEach { size ->
            val slots = VictoryEnsembleLayoutSolver.computeLayout(teamSize = size)
            assertEquals("Slot count must match team size $size", size, slots.size)
            slots.forEach { slot ->
                assertTrue("anchorX out of safe bounds for team size $size: ${slot.anchorX}", slot.anchorX in 0.10f..0.90f)
                assertTrue("groundY out of safe bounds for team size $size: ${slot.groundY}", slot.groundY in 0.70f..0.90f)
                assertTrue("scaleMultiplier unreadable for team size $size: ${slot.scaleMultiplier}", slot.scaleMultiplier >= 0.46f)
            }
            // Verify no two Rangers share identical stage coordinates
            for (i in slots.indices) {
                for (j in i + 1 until slots.size) {
                    val sameRow = slots[i].rowIndex == slots[j].rowIndex
                    if (sameRow) {
                        val dx = abs(slots[i].anchorX - slots[j].anchorX)
                        assertTrue(
                            "Team size $size row ${slots[i].rowIndex} overlap too tight between $i and $j (dx=$dx)",
                            dx >= 0.11f,
                        )
                    }
                }
            }
            if (size >= 7) {
                assertTrue("Large team ($size) must use 2-row tiered formation", slots.map { it.rowIndex }.distinct().size == 2)
            }
        }
    }

    @Test
    fun individualVictoryPoses_preserveSuitsWeaponsSuitedRuleAndInteractiveSpotlight() {
        val director = LivingGraphicNovelDirector()
        val participating = listOf("mmpr_red", "time_force_pink", "kendrix_civilian")
        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = BattleResultSummary(
                victory = true,
                mode = BattleMode.MISSION,
                title = "Cross-Dimension Vanguard",
                subtitle = "Strike team victorious.",
                coinsEarned = 900,
                starsEarned = 5,
                battleInstanceId = "b7_poses_ui_01",
            ),
            battleInstanceId = "b7_poses_ui_01",
            environmentId = BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE.id,
            participatingRangerIds = participating,
            equippedSuits = mapOf("mmpr_red" to "suit_mmpr_red_dragon_shield"),
            equippedAlternateWeapons = mapOf("time_force_pink" to "time_force_pink_v5"),
            onContinue = {},
        )

        val records = evt.missionResult!!.participatingRangers
        assertEquals(3, records.size)
        // Strict Suited & Helmeted normalization: kendrix_civilian -> lost_galaxy_phoenix
        assertEquals("lost_galaxy_phoenix", records[2].rangerId)
        assertTrue(records.none { it.rangerId.contains("civilian", ignoreCase = true) })
        // Character-specific weapons & suits preserved (not one duplicated generic pose)
        assertEquals("V-5 Blaster", records[1].weaponName)
        assertNotEquals(records[0].victoryPoseTitle, records[1].victoryPoseTitle)
        assertEquals("suit_mmpr_red_dragon_shield", records[0].suitFormId)

        assertTrue(director.enqueue(evt))
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(412.dp, 915.dp)) {
                    LivingGraphicNovelHost(director = director)
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithTag("lgn_victory_stage_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_victory_stage_mode_toggle").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_victory_roster_strip").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_victory_ranger_chip_mmpr_red").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_victory_ranger_chip_time_force_pink").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("lgn_victory_ranger_chip_lost_galaxy_phoenix").assertIsDisplayed()

        // Toggle cleanly to Combined Team Roll Call and back
        composeRule.onNodeWithTag("lgn_victory_stage_mode_toggle").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("lgn_victory_stage_banner").assertIsDisplayed()
    }

    @Test
    fun rosterVictoryAssetAudit_verifiesAllPlayableRangersAndHandlesMissingAssetsGracefully() {
        // 1. Audit every playable Ranger in GameCatalog
        val audits = GameCatalog.rangers.map { ranger ->
            PresentationAssetResolver.auditRangerVictoryAsset(ranger.id)
        }
        assertEquals("All 51 playable Rangers audited", GameCatalog.rangers.size, audits.size)
        audits.forEach { audit ->
            assertTrue("Ranger ${audit.rangerId} must pass Suited & Helmeted verification", audit.isSuitedAndHelmetedVerified)
            assertTrue("Ranger ${audit.rangerId} must have registered animation package", audit.hasRegisteredAnimPackage)
            assertTrue("Ranger ${audit.rangerId} must have verified VICTORY animation", audit.hasVerifiedVictoryAnimation)
            assertTrue("Ranger ${audit.rangerId} must have verified ROLL_CALL animation", audit.hasVerifiedRollCallAnimation)
        }

        // 2. Audit Magna Defender (has verified dedicated VICTORY sprite sheet; ROLL_CALL aliases victory sheet)
        val magnaAudit = PresentationAssetResolver.auditRangerVictoryAsset("lost_galaxy_magna_defender")
        assertTrue("Magna Defender has verified VICTORY sheet", magnaAudit.hasVerifiedVictoryAnimation)
        assertTrue("Magna Defender resolves a non-zero ROLL_CALL sequence", magnaAudit.hasVerifiedRollCallAnimation)
        val magnaPkg = com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerPackage("lost_galaxy_magna_defender")
        assertNotNull(magnaPkg)
        assertEquals(
            "Magna Defender ROLL_CALL reuses its verified VICTORY atlas (no separate roll_call PNG)",
            magnaPkg!!.sequences["victory"]?.atlas?.drawableRes,
            magnaPkg.sequences["roll_call"]?.atlas?.drawableRes,
        )

        // 3. Audit all BattlePass alternate suit forms
        BattlePassCatalog.suitForms.forEach { suit ->
            val suitAudit = PresentationAssetResolver.auditRangerVictoryAsset(
                rangerId = suit.rangerId,
                suitFormId = suit.id,
            )
            assertTrue("Suit ${suit.id} must remain Suited & Helmeted verified", suitAudit.isSuitedAndHelmetedVerified)
        }

        // 4. Synthetic missing victory asset Ranger must degrade gracefully without fabricating fake poses or crashing
        val missingEvt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = BattleResultSummary(
                victory = true,
                mode = BattleMode.MISSION,
                title = "Fallback Safety Test",
                subtitle = "Graceful asset fallback verified.",
                battleInstanceId = "b7_missing_asset_01",
            ),
            battleInstanceId = "b7_missing_asset_01",
            participatingRangerIds = listOf("mmpr_red", "unregistered_prototype_ranger"),
            onContinue = {},
        )
        val mr = missingEvt.missionResult!!
        assertEquals(listOf("unregistered_prototype_ranger"), mr.missingVictoryAssetRangerIds)
        val missingRecord = mr.participatingRangers.first { it.rangerId == "unregistered_prototype_ranger" }
        assertFalse(missingRecord.hasVerifiedVictoryAsset)
        assertNotNull(missingRecord.missingAssetNotice)
        assertTrue(missingRecord.victoryPoseTitle.contains("Fallback"))

        val director = LivingGraphicNovelDirector()
        assertTrue(director.enqueue(missingEvt))
        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(412.dp, 915.dp)) {
                    LivingGraphicNovelHost(director = director)
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lgn_victory_ranger_chip_unregistered_prototype_ranger").assertIsDisplayed()
    }

    @Test
    fun authoritativeResultsAndRewards_mirrorBattleSummaryExactlyWithZeroRecalculation() {
        val breakdown = PerformanceBreakdown(
            activityType = ActivityRatingType.LIMITED_EVENT,
            difficultyKey = "NORMAL",
            totalScore = 915,
            maxScore = 1000,
            stars = 5,
            pointsToNextStar = 0,
            categories = listOf(
                PerformanceCategoryScore(
                    key = "survival",
                    label = "Squad Survival",
                    earned = 250,
                    max = 250,
                    detail = "All squad members stood strong.",
                ),
                PerformanceCategoryScore(
                    key = "speed",
                    label = "Tactical Tempo",
                    earned = 220,
                    max = 250,
                    detail = "Cleared in 7 turns.",
                ),
            ),
        )
        val summary = BattleResultSummary(
            victory = true,
            mode = BattleMode.MISSION,
            title = "Event Mission • Dragon Shield Trial",
            subtitle = "Five-star mastery achieved.",
            coinsEarned = 1750,
            crystalsEarned = 85,
            keysEarned = 2,
            coresEarned = 5,
            playerXpEarned = 340,
            passXpEarned = 110,
            shardTargetName = "Green Dragon",
            shardAmount = 15,
            starsEarned = 5,
            starCriteriaText = "All 5 mission objectives completed.",
            performanceBreakdown = breakdown,
            unitedAttacksUsed = 2,
            specialAttacksUsed = 5,
            statusAppliedCount = 4,
            supportMovesUsed = 3,
            hadActiveSynergy = true,
            usedZordPhase = true,
            bossesDefeatedCount = 1,
            newlyUnlockedRangerId = "mmpr_white",
            actFinaleCompleted = true,
            isNewRecord = true,
            battleInstanceId = "b7_auth_results_01",
        )

        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = summary,
            battleInstanceId = summary.battleInstanceId,
            participatingRangerIds = listOf("mmpr_green", "mmpr_red"),
            turnsTaken = 7,
            onContinue = {},
        )

        // Verify exact reward mirroring (no altered amounts, no invented rewards)
        assertEquals("+1750", evt.rewardItems.first { it.kind == RewardCardVisualKind.POWER_COINS }.quantityText)
        assertEquals("+85", evt.rewardItems.first { it.kind == RewardCardVisualKind.MORPHIN_CRYSTALS }.quantityText)
        assertEquals("+2", evt.rewardItems.first { it.kind == RewardCardVisualKind.SUPPLY_KEYS }.quantityText)
        assertEquals("+5", evt.rewardItems.first { it.kind == RewardCardVisualKind.UPGRADE_CORES }.quantityText)
        assertEquals("+340", evt.rewardItems.first { it.label == "Cmd XP" }.quantityText)
        assertEquals("+110", evt.rewardItems.first { it.label == "Pass XP" }.quantityText)
        assertEquals("+15 Shards", evt.rewardItems.first { it.label == "Green Dragon" }.quantityText)

        val mr = evt.missionResult!!
        assertEquals(5, mr.starsEarned)
        assertEquals(915, mr.performanceScore)
        assertEquals(7, mr.turnsTaken)
        assertEquals(2, mr.unitedAttacksUsed)
        assertEquals(5, mr.specialAttacksUsed)
        assertEquals(3, mr.supportMovesUsed)
        assertEquals(4, mr.statusAppliedCount)
        assertTrue(mr.hadActiveSynergy)
        assertTrue(mr.usedZordPhase)
        assertEquals(1, mr.bossesDefeatedCount)
        assertEquals("White Tiger", mr.newlyUnlockedRangerName)
        assertTrue(mr.actFinaleCompleted)

        val director = LivingGraphicNovelDirector()
        assertTrue(director.enqueue(evt))
        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(412.dp, 915.dp)) {
                    LivingGraphicNovelHost(director = director)
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("lgn_mission_star_row").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_mission_rewards_grid").assertIsDisplayed()
        composeRule.onNodeWithText("SCORE 915/1000").assertIsDisplayed()
    }

    @Test
    fun revisitAndRefresh_neverDuplicatePresentationOrCallbacksAndChainsActOutroCleanly() {
        val director = LivingGraphicNovelDirector()
        var continueCount = 0
        val actMission = EarthPrimeCampaignCatalog.act1Missions.first { it.outroScene != null }
        val summary = BattleResultSummary(
            victory = true,
            mode = BattleMode.MISSION,
            title = actMission.title,
            subtitle = "Campaign stage cleared.",
            coinsEarned = 1100,
            starsEarned = 5,
            isEarthPrimeActMission = true,
            battleInstanceId = "b7_idempotent_act_01",
        )

        val first = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = summary,
            battleInstanceId = summary.battleInstanceId,
            environmentId = BattlefieldEnvironmentRegistry.ANGEL_GROVE_HIGHWAY.id,
            participatingRangerIds = listOf("mmpr_red", "mmpr_blue"),
            onContinue = {
                continueCount++
                director.enqueue(
                    PresentationEventAdapters.fromCampaignScene(
                        scene = actMission.outroScene!!,
                        missionId = actMission.id,
                        confirmLabel = "RETURN TO BASE",
                    ),
                )
            },
        )
        assertTrue(director.enqueue(first))
        // Duplicate while active is rejected
        assertFalse(director.enqueue(first))

        // Pause & resume does not duplicate or reset
        director.onLifecyclePause()
        director.onLifecycleResume()
        assertEquals(0, continueCount)

        // Dismiss invokes onContinue once and chains cleanly into Level 4 Act Outro
        director.dismissActive()
        assertEquals(1, continueCount)
        assertEquals(PresentationLevel.LEVEL_4_GRAPHIC_NOVEL_SEQUENCE, director.state.value.activeEvent?.level)

        // Re-enqueueing same completed battleInstanceId after completion is strictly rejected
        assertFalse(director.enqueue(first))
        assertEquals(1, continueCount)
    }

    @Test
    fun responsiveLayout_at135PercentFontScaleOnCompact360x640_keepsRewardsAndActionsUsable() {
        verifyResponsiveLayoutAt135FontScale(widthDp = 360, heightDp = 640, tagSuffix = "compact")
    }

    @Test
    fun responsiveLayout_at135PercentFontScaleOnGalaxyS25_412x915_keepsRewardsAndActionsUsable() {
        verifyResponsiveLayoutAt135FontScale(widthDp = 412, heightDp = 915, tagSuffix = "s25")
    }

    private fun verifyResponsiveLayoutAt135FontScale(
        widthDp: Int,
        heightDp: Int,
        tagSuffix: String,
    ) {
        val director = LivingGraphicNovelDirector()
        var continued = 0
        val summary = BattleResultSummary(
            victory = true,
            mode = BattleMode.BATTLE_TOWER,
            title = "Standard Tower • Floor 5",
            subtitle = "Squad victorious!",
            coinsEarned = 800,
            crystalsEarned = 35,
            playerXpEarned = 150,
            starsEarned = 5,
            towerId = BattleTowerId.STANDARD,
            completedTowerFloor = 5,
            maxTowerFloor = 25,
            battleInstanceId = "b7_responsive_$tagSuffix",
        )
        assertTrue(
            director.enqueue(
                PresentationEventAdapters.forAuthoritativeBattleResult(
                    summary = summary,
                    battleInstanceId = summary.battleInstanceId,
                    participatingRangerIds = listOf("mmpr_red", "mmpr_blue", "mmpr_pink", "mmpr_green", "mmpr_white"),
                    canAdvanceTowerFloor = true,
                    onAdvanceTowerFloor = {},
                    onContinue = { continued++ },
                ),
            ),
        )

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.35f),
            ) {
                RangerSagaTheme {
                    Box(modifier = Modifier.size(widthDp.dp, heightDp.dp)) {
                        LivingGraphicNovelHost(director = director)
                    }
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("lgn_mission_result_card").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_scene_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_mission_rewards_grid").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_next_tower_floor_button").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_continue_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(1, continued)
    }
}
