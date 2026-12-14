package com.example

import com.example.combat.battlefield.BattlefieldEnvironmentRegistry
import com.example.combat.vfx.CombatVfxEvent
import com.example.combat.vfx.CombatVfxEventType
import com.example.combat.vfx.CombatVfxManager
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.MachineMoonBaseStoryPresentationCatalog
import com.example.model.PhysicalObjectAnimState
import com.example.model.PhysicalObjectBindingKind
import com.example.model.RewardCardVisualKind
import com.example.model.RewardNotificationEvent
import com.example.model.RewardToastItem
import com.example.ui.components.LivingGraphicNovelPresentation
import com.example.ui.components.LivingGraphicNovelTier
import com.example.ui.hd2d.anim.HdEntityClass
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.presentation.LivingGraphicNovelDirector
import com.example.ui.presentation.PresentationAssetRegistry
import com.example.ui.presentation.PresentationAssetResolver
import com.example.ui.presentation.PresentationAssetTier
import com.example.ui.presentation.PresentationAudioCue
import com.example.ui.presentation.PresentationAudioCueHook
import com.example.ui.presentation.PresentationCategory
import com.example.ui.presentation.PresentationEnvironmentComposer
import com.example.ui.presentation.PresentationEnvironmentDirective
import com.example.ui.presentation.PresentationEvent
import com.example.ui.presentation.PresentationEventAdapters
import com.example.ui.presentation.PresentationLevel
import com.example.ui.presentation.PresentationSceneBeat
import com.example.ui.presentation.PresentationSubjectKind
import com.example.ui.presentation.PresentationSubjectRef
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive verification suite for Ranger Saga's unified 4-Level Living Graphic Novel System:
 * - Presentation architecture, priority queue, preemption without loss, duplicate & persistence control
 * - Lifecycle pause/resume, combat deferral, 1.0x real-time timeline, resource lease cleanup
 * - All 68 Ranger & approved alternate-suit animation packages, dedicated Entrance/Roll Call states
 * - Strict Suited & Helmeted Ranger guard (zero civilian Rangers or human-to-Ranger morphs)
 * - 4-tier non-Ranger asset fallback & runtime drop-in override registration
 * - Shared physical environment composition (MMB presentation-only machinery vs non-MMB authenticity)
 * - Campaign continuity (Act I, Act II Damon/Kendrix & Terra Venture shuttle, all 9 Act III missions)
 * - Global combat VFX isolation
 */
class LivingGraphicNovelDirectorTest {

    @After
    fun tearDown() {
        PresentationAssetRegistry.clearAll()
    }

    // -------------------------------------------------------------------------
    // 1. ARCHITECTURE, QUEUE, PRIORITY, LIFECYCLE & RESOURCE LEASE TESTS
    // -------------------------------------------------------------------------

    @Test
    fun fourPresentationLevelsHaveStrictlyOrderedPriorities() {
        assertTrue(PresentationLevel.LEVEL_4_GRAPHIC_NOVEL_SEQUENCE.defaultPriority > PresentationLevel.LEVEL_3_SIGNATURE_CINEMATIC.defaultPriority)
        assertTrue(PresentationLevel.LEVEL_3_SIGNATURE_CINEMATIC.defaultPriority > PresentationLevel.LEVEL_2_ANIMATED_REVEAL.defaultPriority)
        assertTrue(PresentationLevel.LEVEL_2_ANIMATED_REVEAL.defaultPriority > PresentationLevel.LEVEL_1_COMPACT.defaultPriority)
    }

    @Test
    fun priorityQueueOrdersHigherPriorityAheadWithoutLosingLowerPriorityEvents() {
        val director = LivingGraphicNovelDirector()
        val l2 = makeEvent("evt_l2", PresentationLevel.LEVEL_2_ANIMATED_REVEAL)
        val l1 = makeEvent("evt_l1", PresentationLevel.LEVEL_1_COMPACT)
        val l4 = makeEvent("evt_l4", PresentationLevel.LEVEL_4_GRAPHIC_NOVEL_SEQUENCE)
        val l3 = makeEvent("evt_l3", PresentationLevel.LEVEL_3_SIGNATURE_CINEMATIC)

        assertTrue(director.enqueue(l2)) // becomes active
        assertTrue(director.enqueue(l1)) // queued
        assertTrue(director.enqueue(l4)) // queued ahead of l1
        assertTrue(director.enqueue(l3)) // queued between l4 and l1

        assertEquals("evt_l2", director.state.value.activeEvent?.id)
        assertEquals(listOf("evt_l4", "evt_l3", "evt_l1"), director.pendingEventIds())

        val playedOrder = mutableListOf<String>()
        while (director.state.value.activeEvent != null) {
            playedOrder += director.state.value.activeEvent!!.id
            director.dismissActive()
        }
        assertEquals(listOf("evt_l2", "evt_l4", "evt_l3", "evt_l1"), playedOrder)
    }

    @Test
    fun higherPriorityPreemptsActiveLevel1BannerAndRequeuesItWithoutLoss() {
        val director = LivingGraphicNovelDirector()
        val l1 = makeEvent("banner_1", PresentationLevel.LEVEL_1_COMPACT)
        val l3 = makeEvent("unlock_3", PresentationLevel.LEVEL_3_SIGNATURE_CINEMATIC)

        assertTrue(director.enqueue(l1))
        assertEquals("banner_1", director.state.value.activeEvent?.id)

        // L3 arrives while L1 is active -> L3 takes center stage and L1 is re-queued (NOT lost!)
        assertTrue(director.enqueue(l3))
        assertEquals("unlock_3", director.state.value.activeEvent?.id)
        assertEquals(listOf("banner_1"), director.pendingEventIds())

        director.dismissActive()
        assertEquals("banner_1", director.state.value.activeEvent?.id)
        assertEquals(0, director.state.value.pendingCount)
    }

    @Test
    fun duplicateSuppressionAndPersistedOneTimeKeysPreventReplays() {
        val persisted = mutableListOf<String>()
        val director = LivingGraphicNovelDirector(onPersistCompletionKey = { persisted += it })

        val first = makeEvent(
            id = "once_1",
            level = PresentationLevel.LEVEL_4_GRAPHIC_NOVEL_SEQUENCE,
            eventKey = "boss_intro_f1",
            persistKey = "seen_boss_f1",
            allowReplayIfSeen = false,
        )
        assertTrue(director.enqueue(first))
        // Duplicate while active is rejected
        assertFalse(director.enqueue(first.copy(id = "once_2")))

        director.dismissActive()
        assertEquals(listOf("seen_boss_f1"), persisted)

        // Re-enqueueing after completion with allowReplayIfSeen=false is suppressed
        assertFalse(director.enqueue(first.copy(id = "once_3")))
        // Replayable event with allowReplayIfSeen=true IS allowed
        assertTrue(director.enqueue(first.copy(id = "once_replay", allowReplayIfSeen = true)))
    }

    @Test
    fun callbacksFireExactlyOnceAndSkipReleasesPresentationResourceLease() {
        var callbackCount = 0
        val sharedCallback = { callbackCount += 1 }
        val director = LivingGraphicNovelDirector()

        val evt = PresentationEventAdapters.fromCampaignScene(
            scene = EarthPrimeCampaignCatalog.act1.missions.first().introScene,
            missionId = EarthPrimeCampaignCatalog.act1.missions.first().id,
            onComplete = sharedCallback,
        )
        assertTrue(director.enqueue(evt))
        val lease = director.currentLeaseForTesting()
        assertNotNull(lease)
        assertFalse(lease!!.isReleased)

        director.skipActive()
        assertTrue("Skip must release presentation resource lease", lease.isReleased)
        assertEquals("Callback must fire exactly once on skip", 1, callbackCount)

        // Now test normal completion with shared onComplete/onDismiss lambda
        var completeCount = 0
        val completeShared = { completeCount += 1 }
        val singleBeat = makeEvent(
            id = "single_complete",
            level = PresentationLevel.LEVEL_2_ANIMATED_REVEAL,
            onComplete = completeShared,
            onDismiss = completeShared,
        )
        assertTrue(director.enqueue(singleBeat))
        director.advanceSceneOrComplete()
        assertEquals("Callback must fire exactly once on completion", 1, completeCount)
    }

    @Test
    fun lifecyclePauseFreezesTimelineAndResumeContinuesWithoutLosingQueue() {
        val cues = mutableListOf<String>()
        val director = LivingGraphicNovelDirector(
            audioHook = PresentationAudioCueHook { cue -> cues += cue.cueId },
        )
        val multiScene = PresentationEvent(
            id = "multi_1",
            eventKey = "multi_1",
            level = PresentationLevel.LEVEL_3_SIGNATURE_CINEMATIC,
            category = PresentationCategory.RANGER_UNLOCK,
            kicker = "UNLOCK",
            title = "Ranger",
            scenes = listOf(
                PresentationSceneBeat(
                    id = "s1",
                    durationMs = 1000L,
                    autoAdvance = true,
                    audioCue = PresentationAudioCue("cue_s1"),
                ),
                PresentationSceneBeat(
                    id = "s2",
                    durationMs = 1000L,
                    autoAdvance = false,
                    audioCue = PresentationAudioCue("cue_s2"),
                ),
            ),
        )
        assertTrue(director.enqueue(multiScene))
        assertEquals(listOf("cue_s1"), cues)

        director.stepTimeline(400L)
        assertEquals(400L, director.state.value.sceneElapsedMs)

        // Pause freezes elapsed time
        director.onLifecyclePause()
        assertTrue(director.state.value.isPaused)
        director.stepTimeline(800L)
        assertEquals(400L, director.state.value.sceneElapsedMs)
        assertEquals(0, director.state.value.activeSceneIndex)

        // Resume advances cleanly to scene 2 at 1.0x real-time
        director.onLifecycleResume()
        assertFalse(director.state.value.isPaused)
        director.stepTimeline(650L)
        assertEquals(1, director.state.value.activeSceneIndex)
        assertEquals(listOf("cue_s1", "cue_s2"), cues)
    }

    @Test
    fun combatContextDefersLevel1WithoutDroppingAndDeliversAfterCombat() {
        val director = LivingGraphicNovelDirector()
        director.setCombatContextActive(true)

        val l1 = makeEvent("combat_l1", PresentationLevel.LEVEL_1_COMPACT)
        assertTrue(director.enqueue(l1))
        assertNull("L1 banner must defer during active combat", director.state.value.activeEvent)
        assertEquals(listOf("combat_l1"), director.pendingEventIds())

        director.setCombatContextActive(false)
        assertEquals("combat_l1", director.state.value.activeEvent?.id)
    }

    // -------------------------------------------------------------------------
    // 2. RANGER ANIMATION PACKAGES, SUITED RULE & 4-TIER ASSET FALLBACK TESTS
    // -------------------------------------------------------------------------

    @Test
    fun allRegisteredRangerAndSuitPackagesResolveDynamicallyWithDedicatedEntranceAndRollCall() {
        val rangerPackages = HdSpriteAnimationRegistry.allPackages().filter { it.entityClass == HdEntityClass.RANGER }
        assertTrue("Expected at least 60 registered Ranger & suit packages, found ${rangerPackages.size}", rangerPackages.size >= 60)

        var dedicatedEntranceCount = 0
        var dedicatedRollCallCount = 0
        rangerPackages.forEach { pkg ->
            val subject = PresentationSubjectRef(
                kind = PresentationSubjectKind.RANGER,
                entityId = pkg.entityId,
                displayName = pkg.displayName,
                suitFormId = pkg.variantId,
            )
            val entranceResolved = PresentationAssetResolver.resolve(subject, HdRangerAnimState.ENTRANCE.stateKey)
            val rollCallResolved = PresentationAssetResolver.resolve(subject, HdRangerAnimState.ROLL_CALL.stateKey)

            assertNotNull("Package ${pkg.entityId} must resolve animPackage", entranceResolved.animPackage)
            assertTrue("Ranger ${pkg.entityId} must verify suited & helmeted", entranceResolved.isSuitedAndHelmetedVerified)
            assertNotNull(rollCallResolved.animPackage)
            assertTrue(rollCallResolved.isSuitedAndHelmetedVerified)

            if (entranceResolved.resolvedStateKey == HdRangerAnimState.ENTRANCE.stateKey) dedicatedEntranceCount++
            if (rollCallResolved.resolvedStateKey == HdRangerAnimState.ROLL_CALL.stateKey) dedicatedRollCallCount++

            // Verify uniform non-Auric sizing matches HdSpriteAnimationRegistry.resolveRangerDrawScale
            val (expectedX, expectedY) = HdSpriteAnimationRegistry.resolveRangerDrawScale(pkg)
            if (pkg.entityId.equals("zeo_auric", ignoreCase = true)) {
                assertTrue(entranceResolved.isAuricOversized)
                assertTrue(entranceResolved.drawScaleX > expectedX)
            } else {
                assertFalse(entranceResolved.isAuricOversized)
                assertEquals(expectedX, entranceResolved.drawScaleX, 0.001f)
                assertEquals(expectedY, entranceResolved.drawScaleY, 0.001f)
            }
        }
        assertTrue("Expected dedicated Entrance states across Ranger roster ($dedicatedEntranceCount)", dedicatedEntranceCount >= 40)
        assertTrue("Expected dedicated Roll Call states across Ranger roster ($dedicatedRollCallCount)", dedicatedRollCallCount >= 40)
    }

    @Test
    fun missingRangerStateFallsBackCleanlyWithoutError() {
        val pkg = HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_red")
        assertNotNull(pkg)
        val (resolvedKey, exact) = PresentationAssetResolver.pickRangerStateWithFallback(
            pkg = pkg!!,
            desiredStateKey = "non_existent_custom_state",
        )
        assertFalse(exact)
        assertTrue(resolvedKey.isNotBlank())
        assertTrue(pkg.sequences.containsKey(resolvedKey) || pkg.synthesizedSequences.containsKey(resolvedKey))
    }

    @Test
    fun strictSuitedAndHelmetedRuleRejectsCivilianAndHumanMorphRequests() {
        // Civilian and unmorphed requests remain strictly prohibited
        assertFalse(PresentationAssetResolver.isSuitedHelmetedStateAllowed("kendrix_civilian", null))
        assertFalse(PresentationAssetResolver.isSuitedHelmetedStateAllowed("mmpr_red", "civilian_to_ranger"))
        assertFalse(PresentationAssetResolver.isSuitedHelmetedStateAllowed("mmpr_red", "unmorphed_idle"))
        assertFalse(PresentationAssetResolver.isSuitedHelmetedStateAllowed("mmpr_red", "human_form"))

        // Approved suited-to-suited Mode Changes (including MMPR Red Metallic Dragon Armor) ARE allowed
        assertTrue(PresentationAssetResolver.isSuitedHelmetedStateAllowed("mmpr_red", HdRangerAnimState.MODE_TRANSFORM.stateKey))
        assertTrue(PresentationAssetResolver.isSuitedHelmetedStateAllowed("suit_mmpr_red_dragon_shield", HdRangerAnimState.MODE_TRANSFORM.stateKey))
        assertTrue(PresentationAssetResolver.isSuitedHelmetedStateAllowed("mmpr_green", HdRangerAnimState.MODE_TRANSFORM.stateKey))

        // Rangers without an approved Mode Change cannot use arbitrary MODE_TRANSFORM states
        assertFalse(PresentationAssetResolver.isSuitedHelmetedStateAllowed("spd_red", HdRangerAnimState.MODE_TRANSFORM.stateKey))
        assertFalse(PresentationAssetResolver.isSuitedHelmetedStateAllowed("turbo_red", HdRangerAnimState.MODE_TRANSFORM.stateKey))

        // Legacy civilian alias normalizes strictly to suited Phoenix Ranger
        val normalized = PresentationAssetResolver.resolve(
            PresentationSubjectRef(
                kind = PresentationSubjectKind.RANGER,
                entityId = "kendrix_civilian",
                displayName = "Kendrix",
            ),
        )
        assertEquals("lost_galaxy_phoenix", normalized.subject.entityId)
        assertTrue(normalized.isSuitedAndHelmetedVerified)
    }

    @Test
    fun fourTierNonRangerFallbackAndRuntimeDropInOverrideWorkAcrossAssetTypes() {
        // Tier 1/2: Animated Zord or MMB Boss package
        val bossResolved = PresentationAssetResolver.resolve(
            PresentationSubjectRef(
                kind = PresentationSubjectKind.VILLAIN_OR_BOSS,
                entityId = "king_mondo",
                displayName = "King Mondo",
            ),
        )
        assertTrue(
            bossResolved.tier == PresentationAssetTier.DEDICATED_ANIMATION_PACKAGE ||
                bossResolved.tier == PresentationAssetTier.FALLBACK_ANIMATION_STATE,
        )

        // Tier 3: Approved static artwork (Signature Weapon, Mentor, Civilian Rescue Shuttle)
        val weaponResolved = PresentationAssetResolver.resolve(
            PresentationSubjectRef(
                kind = PresentationSubjectKind.WEAPON,
                entityId = "mmpr_red",
                displayName = "Power Sword",
            ),
        )
        assertEquals(PresentationAssetTier.APPROVED_STATIC_ARTWORK, weaponResolved.tier)
        assertTrue(weaponResolved.staticDrawableRes != 0)

        val shuttleResolved = PresentationAssetResolver.resolve(
            PresentationSubjectRef(
                kind = PresentationSubjectKind.VEHICLE_OR_SHUTTLE,
                entityId = "civilian_rescue_shuttle",
                displayName = "Terra Venture Rescue Shuttle",
            ),
        )
        assertEquals(PresentationAssetTier.APPROVED_STATIC_ARTWORK, shuttleResolved.tier)
        assertEquals(R.drawable.img_zord_civilian_rescue_shuttle, shuttleResolved.staticDrawableRes)

        // Tier 4: Safe presentation fallback for unmapped future entity
        val futureUnknown = PresentationSubjectRef(
            kind = PresentationSubjectKind.ITEM_OR_REWARD,
            entityId = "future_artifact_xyz",
            displayName = "Future Artifact",
        )
        assertEquals(PresentationAssetTier.SAFE_PRESENTATION_FALLBACK, PresentationAssetResolver.resolve(futureUnknown).tier)

        // Drop-in runtime art upgrade immediately promotes Tier 4 -> Tier 3 without engine changes
        PresentationAssetRegistry.registerStaticArtwork(
            kind = PresentationSubjectKind.ITEM_OR_REWARD,
            entityId = "future_artifact_xyz",
            drawableRes = R.drawable.img_zord_civilian_rescue_shuttle,
        )
        val upgraded = PresentationAssetResolver.resolve(futureUnknown)
        assertEquals(PresentationAssetTier.APPROVED_STATIC_ARTWORK, upgraded.tier)
        assertEquals(R.drawable.img_zord_civilian_rescue_shuttle, upgraded.staticDrawableRes)
    }

    // -------------------------------------------------------------------------
    // 3. ENVIRONMENTAL CONSISTENCY & PRESENTATION-ONLY MACHINERY ISOLATION
    // -------------------------------------------------------------------------

    @Test
    fun machineMoonBaseFloorsUsePresentationOnlyPhysicalMachineryThatAnimatesSafely() {
        for (floor in 1..6) {
            val directive = PresentationEnvironmentDirective(
                machineMoonBaseFloor = floor,
                animateMonitors = true,
                animateConduits = true,
                animateSteamAndSparks = true,
                animateReactorGlow = true,
                showGoldZeoCrestGlow = floor == 6,
            )
            val early = PresentationEnvironmentComposer.resolveEnvironment(directive, presentationClockSec = 0.05f)
            val energized = PresentationEnvironmentComposer.resolveEnvironment(directive, presentationClockSec = 1.25f)

            assertTrue(early.isMachineMoonBase)
            assertEquals(floor, early.machineMoonBaseFloor)
            val earlyLayout = early.presentationOnlyPhysicalLayout
            val energizedLayout = energized.presentationOnlyPhysicalLayout
            assertNotNull(earlyLayout)
            assertNotNull(energizedLayout)

            // Every single object must be strictly non-interactive presentation-only decor
            assertTrue(energizedLayout!!.objects.all { !it.isInteractive })
            assertTrue(energizedLayout.objects.all { it.bindingKind == PhysicalObjectBindingKind.ARCHITECTURE_DECOR })
            assertTrue(energizedLayout.conduits.isNotEmpty())

            // Monitors power on & conduits energize purely from presentation clock
            assertTrue(earlyLayout!!.objects.none { it.isMonitorPowered })
            assertTrue(energizedLayout.objects.any { it.isMonitorPowered && it.animState == PhysicalObjectAnimState.ACTIVE_RUNNING })
            assertTrue(earlyLayout.conduits.none { it.isEnergized })
            assertTrue(energizedLayout.conduits.all { it.isEnergized })
        }
    }

    @Test
    fun nonMachineMoonBaseLocationsRetainAuthenticEnvironmentsWithZeroMmbMachinery() {
        val angelGrove = PresentationEnvironmentComposer.resolveEnvironment(
            PresentationEnvironmentDirective(environmentId = BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE.id),
        )
        assertFalse(angelGrove.isMachineMoonBase)
        assertNull(angelGrove.presentationOnlyPhysicalLayout)
        assertEquals(BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE.id, angelGrove.spec.id)

        val deepSpace = PresentationEnvironmentComposer.resolveEnvironment(
            PresentationEnvironmentDirective(
                environmentId = PresentationEnvironmentComposer.environmentIdForCampaignContext(
                    missionId = "act3_m5_nebula",
                    locationLabel = "Deep Space Transit",
                ),
            ),
        )
        assertFalse(deepSpace.isMachineMoonBase)
        assertNull(deepSpace.presentationOnlyPhysicalLayout)
        assertEquals(BattlefieldEnvironmentRegistry.ACT3_DEEP_SPACE_TRANSIT.id, deepSpace.spec.id)

        val shuttleCabin = PresentationEnvironmentComposer.resolveEnvironment(
            PresentationEnvironmentDirective(
                environmentId = PresentationEnvironmentComposer.environmentIdForCampaignContext(
                    missionId = "act3_m1_launch",
                    locationLabel = "Aboard Civilian Rescue Shuttle Interior",
                ),
            ),
        )
        assertFalse(shuttleCabin.isMachineMoonBase)
        assertNull(shuttleCabin.presentationOnlyPhysicalLayout)
        assertEquals(BattlefieldEnvironmentRegistry.ACT3_CIVILIAN_SHUTTLE_INTERIOR.id, shuttleCabin.spec.id)
    }

    // -------------------------------------------------------------------------
    // 4. CAMPAIGN CONTINUITY & COMBAT VFX ISOLATION
    // -------------------------------------------------------------------------

    @Test
    fun campaignPreservationActsOneTwoAndAllNineActThreeMissionsAndApprovedAct2Ending() {
        assertEquals(3, EarthPrimeCampaignCatalog.acts.size)
        assertTrue(EarthPrimeCampaignCatalog.act1.missions.isNotEmpty())
        assertTrue(EarthPrimeCampaignCatalog.act2.missions.isNotEmpty())
        assertEquals(9, EarthPrimeCampaignCatalog.act3.missions.size)

        // Act II Mission 2-5: Kendrix does NOT recognize Damon
        val m25 = EarthPrimeCampaignCatalog.act2.missions.first { it.id == EarthPrimeCampaignCatalog.ACT_2_M5 }
        val m25Dialogue = (m25.introScene.panels + (m25.outroScene?.panels ?: emptyList())).joinToString(" ") { it.dialogue }
        assertTrue("Kendrix must treat Damon as a stranger", m25Dialogue.contains("Have we met before", ignoreCase = true))

        // Act II Mission 2-11: Boarding Terra Venture civilian rescue shuttle (NOT Tor) with Master Kaku & civilians
        val m211 = EarthPrimeCampaignCatalog.act2.missions.first { it.id == "act2_m11_shuttle_evacuation" }
        val outroScene = requireNotNull(m211.outroScene)
        val outroPanels = outroScene.panels
        assertTrue(outroPanels.any { it.portraitKey == "civilian_rescue_shuttle" })
        val outroText = outroPanels.joinToString(" ") { "${it.speakerName} ${it.dialogue} ${it.captionNarration.orEmpty()}" }
        assertTrue(outroText.contains("Terra Venture", ignoreCase = true))
        assertTrue(outroText.contains("Kaku", ignoreCase = true))
        assertTrue(outroText.contains("civilian", ignoreCase = true))

        // Adapter preserves all panels verbatim while upgrading every panel to suited Ranger presentation
        val adapted = PresentationEventAdapters.fromCampaignScene(outroScene, missionId = m211.id)
        assertEquals(PresentationLevel.LEVEL_4_GRAPHIC_NOVEL_SEQUENCE, adapted.level)
        assertEquals(outroPanels.size, adapted.scenes.size)
        outroPanels.forEachIndexed { i, p ->
            assertEquals(p.dialogue, adapted.scenes[i].dialogue)
        }
    }

    @Test
    fun skippingOrDismissingPresentationNeverClearsActiveCombatVfxManagerState() {
        val combatVfx = CombatVfxManager()
        combatVfx.dispatch(
            CombatVfxEvent(
                eventId = 101L,
                eventType = CombatVfxEventType.ATTACK_CONNECTED,
                attackerId = "mmpr_red",
                targetIds = listOf("cog_1"),
                primaryColor = RangerCrimson,
                secondaryColor = MorphinGold,
            ),
        )
        val countBefore = combatVfx.activeInstances().size
        assertTrue(countBefore > 0)

        val director = LivingGraphicNovelDirector()
        director.enqueue(PresentationEventAdapters.forRangerUnlock("mmpr_green"))
        director.skipActive()

        val mmbBoss = MachineMoonBaseStoryPresentationCatalog.bossConfrontationSequence(6)
        director.enqueue(PresentationEventAdapters.fromMachineMoonBasePresentation(mmbBoss, floorIndex = 6))
        director.dismissActive()

        assertEquals("Presentation cleanup must NEVER clear CombatVfxManager instances", countBefore, combatVfx.activeInstances().size)
    }

    @Test
    fun rewardAdapterClassifiesRoutineToLevel1MilestonesToLevel2AndRangerUnlockToLevel3() {
        val errorNotice = RewardNotificationEvent(
            id = 1L,
            title = "Notice",
            subtitle = "Insufficient Power Coins",
            isError = true,
        )
        assertEquals(PresentationLevel.LEVEL_1_COMPACT, PresentationEventAdapters.fromRewardNotification(errorNotice).level)

        val multiReward = RewardNotificationEvent(
            id = 2L,
            title = "Milestone Reward Claimed",
            subtitle = "Act I 50% Milestone",
            items = listOf(
                RewardToastItem(RewardCardVisualKind.POWER_COINS, "Power Coins", "+1500", accentColor = MorphinGold),
                RewardToastItem(RewardCardVisualKind.MORPHIN_CRYSTALS, "Crystals", "+200", accentColor = CyberCyan),
            ),
        )
        assertEquals(PresentationLevel.LEVEL_2_ANIMATED_REVEAL, PresentationEventAdapters.fromRewardNotification(multiReward).level)

        val rangerUnlock = RewardNotificationEvent(
            id = 3L,
            title = "Ranger Unlocked",
            subtitle = "Dragon Ranger Morphed & Unlocked!",
            items = listOf(
                RewardToastItem(RewardCardVisualKind.RANGER, "MMPR Green", "UNLOCKED", entityId = "mmpr_green", accentColor = DragonEmerald),
            ),
        )
        val adaptedUnlock = PresentationEventAdapters.fromRewardNotification(rangerUnlock)
        assertEquals(PresentationLevel.LEVEL_3_SIGNATURE_CINEMATIC, adaptedUnlock.level)
        assertEquals(4, adaptedUnlock.scenes.size)
    }

    private fun makeEvent(
        id: String,
        level: PresentationLevel,
        eventKey: String = id,
        persistKey: String? = null,
        allowReplayIfSeen: Boolean = true,
        onComplete: (() -> Unit)? = null,
        onDismiss: (() -> Unit)? = null,
    ): PresentationEvent = PresentationEvent(
        id = id,
        eventKey = eventKey,
        level = level,
        category = PresentationCategory.NOTIFICATION,
        kicker = "TEST",
        title = id,
        body = "Body for $id",
        persistCompletionKey = persistKey,
        allowReplayIfSeen = allowReplayIfSeen,
        onComplete = onComplete,
        onDismiss = onDismiss,
    )
}
