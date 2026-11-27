package com.example

import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.ArchetypeCatalog
import com.example.model.ArchetypeMatchupEngine
import com.example.model.ArchetypeProfile
import com.example.model.BossAdaptationMemory
import com.example.model.CampaignCatalog
import com.example.model.CodexCompletionFilter
import com.example.model.CodexEnemyRecord
import com.example.model.CodexSessionState
import com.example.model.CombatArchetype
import com.example.model.CombatCodexCatalog
import com.example.model.CombatCodexEngine
import com.example.model.EnemyActionType
import com.example.model.EnemyAiSnapshotUnit
import com.example.model.EnemyFaction
import com.example.model.EnemyTacticalAiEngine
import com.example.model.EnemyVisualTier
import com.example.model.GameCatalog
import com.example.model.InBattleAdaptationState
import com.example.model.MatchupVerdict
import com.example.model.MoveStyle
import com.example.model.ResistanceCategory
import com.example.model.RosterFilterState
import com.example.model.RosterOrganizer
import com.example.model.RosterSortOption
import com.example.model.SignatureWeaponCatalog
import com.example.model.StatusEffectType
import com.example.model.StoryDifficulty
import com.example.model.StoryDifficultyEngine
import com.example.model.UltimateEnergyEngine
import com.example.model.UltimateRole
import com.example.model.WeaponOverhaulCatalog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive unit test suite verifying every pillar of the
 * Ranger Saga Combat Overhaul, Enemy AI, Story Difficulty, and Combat Codex Update.
 */
class CombatOverhaulUnitTest {

    // ── 1. THREE CORE MOVES PER RANGER & UNIQUE GRID POWER ATTACKS ──────────

    @Test
    fun allThirtyNineRangersHaveThreeCoreMovesWithUniqueGridPowerAttacks() {
        assertEquals(43, GameCatalog.rangers.size)
        val uniqueGridVfx = mutableSetOf<Any>()
        val uniqueGridNames = mutableSetOf<String>()
        val styleSignatures = mutableSetOf<List<MoveStyle>>()

        GameCatalog.rangers.forEach { ranger ->
            assertEquals("Ranger ${ranger.id} must have exactly 3 core moves", 3, ranger.moves.size)
            assertFalse("Slot 0 must not be Grid Power for ${ranger.id}", ranger.moves[0].isGridPower)
            assertFalse("Slot 1 must not be Grid Power for ${ranger.id}", ranger.moves[1].isGridPower)
            assertTrue("Slot 2 must be mandatory Grid Power for ${ranger.id}", ranger.moves[2].isGridPower)

            val gridMove = ranger.moves[2]
            assertNotNull("Grid Power move must have bespoke GridPowerVfxStyle for ${ranger.id}", gridMove.gridPowerVfxStyle)
            uniqueGridVfx += gridMove.gridPowerVfxStyle!!
            uniqueGridNames += gridMove.name
            styleSignatures += ranger.moves.map { it.style }
        }

        assertEquals("Every Ranger must have an individualized GridPowerVfxStyle", 43, uniqueGridVfx.size)
        assertEquals("Every Ranger must have a uniquely named Grid Power attack", 43, uniqueGridNames.size)
        assertTrue("Rangers must retain meaningful kit style variety", styleSignatures.size >= 5)
    }

    // ── 2. DUAL-ARCHETYPE REWORK & FILTERING ────────────────────────────────

    @Test
    fun dualArchetypeGrantsBothBonusesAndSecondaryDrawbacksOnlyWithoutStacking() {
        val dual = ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT)

        // Primary bonus: Vanguard beats Conduit
        val primaryAdv = ArchetypeMatchupEngine.evaluate(dual, ArchetypeProfile(CombatArchetype.CONDUIT))
        assertEquals(MatchupVerdict.ADVANTAGE, primaryAdv.verdict)
        assertEquals(1.10f, primaryAdv.damageDealtMultiplier, 0.0001f)

        // Secondary bonus: Conduit beats Sentinel
        val secondaryAdv = ArchetypeMatchupEngine.evaluate(dual, ArchetypeProfile(CombatArchetype.SENTINEL))
        assertEquals(MatchupVerdict.ADVANTAGE, secondaryAdv.verdict)
        assertEquals(1.10f, secondaryAdv.damageDealtMultiplier, 0.0001f)

        // Primary has NO drawback: Engineer beats Vanguard, but Vanguard is Primary -> NEUTRAL
        val noPrimaryDrawback = ArchetypeMatchupEngine.evaluate(dual, ArchetypeProfile(CombatArchetype.ENGINEER))
        assertEquals(MatchupVerdict.NEUTRAL, noPrimaryDrawback.verdict)
        assertEquals(1.00f, noPrimaryDrawback.damageDealtMultiplier, 0.0001f)

        // Secondary DOES carry drawback exclusively: Vanguard beats Conduit (Secondary) -> DISADVANTAGE
        val secondaryDrawback = ArchetypeMatchupEngine.evaluate(dual, ArchetypeProfile(CombatArchetype.VANGUARD))
        assertEquals(MatchupVerdict.DISADVANTAGE, secondaryDrawback.verdict)
        assertEquals(0.90f, secondaryDrawback.damageDealtMultiplier, 0.0001f)

        // Roster archetype filter matches a dual-archetype Ranger by EITHER primary or secondary
        val dualRanger = GameCatalog.rangers.first { it.archetypeProfile.isDual }
        val entries = RosterOrganizer.buildEntries(
            rangers = GameCatalog.rangers,
            ownedRangers = emptyList(),
            squadIds = emptyList(),
        )
        val byPrimary = RosterOrganizer.filterAndSort(
            entries = entries,
            state = RosterFilterState(archetypeFilter = dualRanger.archetypeProfile.primary),
        )
        val bySecondary = RosterOrganizer.filterAndSort(
            entries = entries,
            state = RosterFilterState(archetypeFilter = dualRanger.archetypeProfile.secondary),
        )
        assertTrue(byPrimary.any { it.def.id == dualRanger.id })
        assertTrue(bySecondary.any { it.def.id == dualRanger.id })
    }

    // ── 3. SIGNATURE WEAPON MAX LV.50, HYBRID ABILITY, ENHANCEMENTS & ULTIMATES ──

    @Test
    fun signatureWeaponLv50HybridAbilitySelectableEnhancementsAndUltimatesWork() {
        assertEquals(50, SignatureWeaponCatalog.MAX_WEAPON_RANK)
        assertFalse(WeaponOverhaulCatalog.isWeaponAbilityUnlocked(4))
        assertTrue(WeaponOverhaulCatalog.isWeaponAbilityUnlocked(5))
        assertFalse(WeaponOverhaulCatalog.isUltimateUnlocked(49))
        assertTrue(WeaponOverhaulCatalog.isUltimateUnlocked(50))

        val rolesSeen = mutableSetOf<UltimateRole>()
        val ultimateNames = mutableSetOf<String>()

        GameCatalog.rangers.forEach { ranger ->
            val weaponAbility = WeaponOverhaulCatalog.weaponAbilityFor(ranger.id)
            assertEquals(5, weaponAbility.unlockWeaponLevel)
            assertTrue(weaponAbility.potencyScale(20) > weaponAbility.potencyScale(5))
            assertTrue(weaponAbility.potencyScale(40) > weaponAbility.potencyScale(20))

            val enhancements = WeaponOverhaulCatalog.enhancementsFor(ranger.id)
            assertEquals(4, enhancements.size)
            assertEquals(listOf(10, 20, 30, 40), enhancements.map { it.unlockWeaponLevel })

            // Max 2 equipped enforced even if more IDs are passed
            val cappedEquipped = WeaponOverhaulCatalog.equippedEnhancementsFor(
                rangerId = ranger.id,
                weaponLevel = 50,
                equippedIds = enhancements.map { it.id },
            )
            assertEquals(WeaponOverhaulCatalog.MAX_EQUIPPED_ENHANCEMENTS, cappedEquipped.size)

            // Enhancements NEVER auto-apply when unequipped
            val unequipped = WeaponOverhaulCatalog.equippedEnhancementsFor(
                rangerId = ranger.id,
                weaponLevel = 50,
                equippedIds = emptyList(),
            )
            assertTrue(unequipped.isEmpty())
            val baseSlot0 = ranger.moves[0]
            assertEquals(baseSlot0, WeaponOverhaulCatalog.applyEnhancementsToMove(baseSlot0, unequipped))

            // Explicitly equipping enhancement 0 modifies slot 0 as expected
            val boostedSlot0 = WeaponOverhaulCatalog.applyEnhancementsToMove(baseSlot0, listOf(enhancements[0]))
            assertTrue(boostedSlot0.multiplier > baseSlot0.multiplier || boostedSlot0.epGain > baseSlot0.epGain)

            val ult = WeaponOverhaulCatalog.ultimateFor(ranger.id)
            rolesSeen += ult.role
            ultimateNames += ult.name
        }

        assertEquals("Every Ranger must have a uniquely named Level 50 Ultimate", 43, ultimateNames.size)
        assertEquals("All 5 Ultimate roles must be represented across the roster", UltimateRole.entries.size, rolesSeen.size)
    }

    // ── 4. ULTIMATE ENERGY ANTI-FARM & CAPPED DAMAGE GAIN ───────────────────

    @Test
    fun ultimateEnergyDecaysOnBasicSpamCapsDamageGainAndRespectsGridSuppression() {
        val m0 = UltimateEnergyEngine.antiFarmMultiplier(0)
        val m1 = UltimateEnergyEngine.antiFarmMultiplier(1)
        val m2 = UltimateEnergyEngine.antiFarmMultiplier(2)
        val m3 = UltimateEnergyEngine.antiFarmMultiplier(3)
        assertTrue(m0 > m1 && m1 > m2 && m2 > m3)

        val red = GameCatalog.getRanger("mmpr_red")!!
        val basicMove = red.moves[0]
        val firstGain = UltimateEnergyEngine.gainFromCoreMove(
            move = basicMove,
            archetype = CombatArchetype.VANGUARD,
            totalDamageDealt = 400,
            effectiveHealOrBarrierAmount = 0,
            statusAppliedCount = 0,
            exploitedWeakness = false,
            consecutiveSameBasicUses = 0,
            isGridSuppressed = false,
        )
        val spammedGain = UltimateEnergyEngine.gainFromCoreMove(
            move = basicMove,
            archetype = CombatArchetype.VANGUARD,
            totalDamageDealt = 400,
            effectiveHealOrBarrierAmount = 0,
            statusAppliedCount = 0,
            exploitedWeakness = false,
            consecutiveSameBasicUses = 3,
            isGridSuppressed = false,
        )
        assertTrue("Repeated basic spam must decay Ultimate Energy gain", spammedGain < firstGain)

        val suppressedGain = UltimateEnergyEngine.gainFromCoreMove(
            move = red.moves[2],
            archetype = CombatArchetype.VANGUARD,
            totalDamageDealt = 500,
            effectiveHealOrBarrierAmount = 0,
            statusAppliedCount = 1,
            exploitedWeakness = true,
            consecutiveSameBasicUses = 0,
            isGridSuppressed = true,
        )
        val normalGridGain = UltimateEnergyEngine.gainFromCoreMove(
            move = red.moves[2],
            archetype = CombatArchetype.VANGUARD,
            totalDamageDealt = 500,
            effectiveHealOrBarrierAmount = 0,
            statusAppliedCount = 1,
            exploitedWeakness = true,
            consecutiveSameBasicUses = 0,
            isGridSuppressed = false,
        )
        assertTrue("GRID_SUPPRESSION must slow Ultimate Energy gain", suppressedGain < normalGridGain)

        // Capped damage-taken energy gain
        val hit1 = UltimateEnergyEngine.gainFromDamageTaken(
            damageTaken = 1000,
            maxHp = 1000,
            archetype = CombatArchetype.MARKSMAN,
            alreadyGainedFromHitsThisRound = 0,
            isGridSuppressed = false,
        )
        val hit2 = UltimateEnergyEngine.gainFromDamageTaken(
            damageTaken = 1000,
            maxHp = 1000,
            archetype = CombatArchetype.MARKSMAN,
            alreadyGainedFromHitsThisRound = hit1,
            isGridSuppressed = false,
        )
        assertTrue(hit1 in 1..7)
        assertEquals("Face-tanking past per-round cap must yield 0 extra energy", 0, hit2)

        assertEquals(8, UltimateEnergyEngine.gainFromComboParticipation(isGridSuppressed = false))
    }

    // ── 5. RULE-COMPLIANT ENEMY TACTICAL AI & ADAPTATION ────────────────────

    @Test
    fun enemyAiKeepsStandardUnitsSimpleEnforcesAntiStackingAndRestrictsPersistentMemoryToRecurringBosses() {
        // Every Standard Unit in the catalog must carry 0 curated abilities
        CombatCodexCatalog.profiles
            .filter { it.visualTier == EnemyVisualTier.STANDARD }
            .forEach { profile ->
                assertTrue("Standard unit ${profile.enemyKey} must have 0 curated abilities", profile.abilities.isEmpty())
            }

        val rangerUnit = EnemyAiSnapshotUnit(
            id = "mmpr_red",
            name = "Red Ranger",
            isAllyToPlayer = true,
            hp = 1000,
            maxHp = 1000,
            ep = 80,
            maxEp = 100,
            atk = 220,
            def = 150,
            ultimateEnergy = 85,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD),
            visualTier = EnemyVisualTier.STANDARD,
            codexKey = "mmpr_red",
            activeStatuses = setOf(StatusEffectType.GRID_SUPPRESSION, StatusEffectType.COMBAT_LOCKDOWN),
            abilityCooldowns = emptyMap(),
        )

        // Standard unit NEVER uses a curated ability
        val putty = EnemyAiSnapshotUnit(
            id = "putty_1",
            name = "Putty Patroller",
            isAllyToPlayer = false,
            hp = 600,
            maxHp = 600,
            ep = 40,
            maxEp = 100,
            atk = 100,
            def = 80,
            ultimateEnergy = 0,
            archetypeProfile = ArchetypeProfile(CombatArchetype.VANGUARD),
            visualTier = EnemyVisualTier.STANDARD,
            codexKey = "putty_patroller",
            activeStatuses = emptySet(),
            abilityCooldowns = emptyMap(),
        )
        val puttyDecision = EnemyTacticalAiEngine.chooseAction(
            actor = putty,
            alliedEnemies = listOf(putty),
            playerRangers = listOf(rangerUnit),
            difficulty = StoryDifficulty.NIGHTMARE,
            inBattleAdaptation = InBattleAdaptationState(playerGridPowerCount = 3),
            bossMemory = BossAdaptationMemory("putty_patroller", "GRID_SURGE", 5),
            turnNumber = 3,
        )
        assertEquals(EnemyActionType.BASIC_STRIKE, puttyDecision.actionType)
        assertFalse("Standard unit must NEVER trigger persistent boss adaptation", puttyDecision.triggeredBossAdaptation)

        // Anti-stacking cap: Ranger already has 2 enemy-exclusive debuffs -> Boss must NOT pile on a 3rd exclusive debuff
        val lordZedd = EnemyAiSnapshotUnit(
            id = "lord_zedd",
            name = "Lord Zedd",
            isAllyToPlayer = false,
            hp = 4000,
            maxHp = 4000,
            ep = 100,
            maxEp = 100,
            atk = 300,
            def = 200,
            ultimateEnergy = 0,
            archetypeProfile = ArchetypeCatalog.profileForEnemy("lord_zedd", "Lord Zedd"),
            visualTier = EnemyVisualTier.BOSS,
            codexKey = "lord_zedd",
            activeStatuses = emptySet(),
            abilityCooldowns = emptyMap(),
        )
        val cappedDecision = EnemyTacticalAiEngine.chooseAction(
            actor = lordZedd,
            alliedEnemies = listOf(lordZedd),
            playerRangers = listOf(rangerUnit),
            difficulty = StoryDifficulty.HARD,
            inBattleAdaptation = InBattleAdaptationState(),
            bossMemory = BossAdaptationMemory("lord_zedd", "GRID_SURGE", 2),
            turnNumber = 2,
        )
        if (cappedDecision.chosenAbility != null) {
            assertFalse(
                "Boss must respect anti-stacking cap of ${EnemyTacticalAiEngine.MAX_EXCLUSIVE_DEBUFFS_PER_RANGER} enemy-exclusive debuffs",
                cappedDecision.chosenAbility.isEnemyExclusiveMechanic,
            )
        }
        assertTrue("Recurring boss Lord Zedd should leverage persistent boss adaptation", cappedDecision.triggeredBossAdaptation)
    }

    // ── 6. QUALITATIVE RESISTANCES & NON-LEAKING WEAKNESS DISCOVERY ─────────

    @Test
    fun qualitativeResistancesScaleEffectivenessNeverZeroAndCodexNeverLeaksUndiscoveredWeaknesses() {
        val goldar = CombatCodexCatalog.profileForKey("goldar")
        assertTrue(goldar.hiddenWeaknesses.isNotEmpty())
        val hiddenWeak = goldar.hiddenWeaknesses.first()

        // Effectiveness always > 0 (no 0% immunity) across all categories and difficulties
        StoryDifficulty.entries.forEach { diff ->
            CombatCodexCatalog.trackedResistanceStatuses.forEach { status ->
                val eff = CombatCodexCatalog.statusEffectivenessMultiplier(goldar, status, diff)
                assertTrue("Effectiveness must remain > 0 (never 0% immunity)", eff >= 0.40f)
            }
        }

        // Higher difficulties shift non-weakness resistances progressively upward
        val normalRes = CombatCodexCatalog.resistanceFor(goldar, StatusEffectType.BURN, StoryDifficulty.NORMAL)
        val nightmareRes = CombatCodexCatalog.resistanceFor(goldar, StatusEffectType.BURN, StoryDifficulty.NIGHTMARE)
        assertTrue(nightmareRes.ordinal >= normalRes.ordinal)

        // Undiscovered weakness MUST NOT appear in search results or weakness filters!
        val emptySummary = CombatCodexEngine.buildSummary(emptyMap(), emptyList())
        assertTrue(emptySummary.discoveredWeaknessPool.isEmpty())

        val leakByFilter = CombatCodexEngine.filterAndSearch(
            entries = emptySummary.entries,
            session = CodexSessionState(discoveredWeaknessFilter = hiddenWeak),
        )
        assertTrue("Undiscovered weakness filter must return 0 matches", leakByFilter.isEmpty())

        val leakBySearch = CombatCodexEngine.filterAndSearch(
            entries = emptySummary.entries,
            session = CodexSessionState(searchQuery = hiddenWeak.label),
        )
        assertFalse(
            "Searching by an undiscovered weakness must NEVER reveal Goldar",
            leakBySearch.any { it.profile.enemyKey == "goldar" },
        )

        // Once discovered in combat, Goldar appears under that weakness filter & search
        val discoveredRecord = CodexEnemyRecord(
            enemyKey = "goldar",
            encounters = 1,
            defeats = 1,
            discoveredWeaknesses = setOf(hiddenWeak),
        )
        val discoveredSummary = CombatCodexEngine.buildSummary(
            codexDiscoveries = mapOf("goldar" to discoveredRecord.encode()),
            claimedCodexRewards = emptyList(),
        )
        assertTrue(hiddenWeak in discoveredSummary.discoveredWeaknessPool)
        val matchedAfterDiscovery = CombatCodexEngine.filterAndSearch(
            entries = discoveredSummary.entries,
            session = CodexSessionState(discoveredWeaknessFilter = hiddenWeak),
        )
        assertTrue(matchedAfterDiscovery.any { it.profile.enemyKey == "goldar" })
    }

    // ── 7. STORY MISSION DIFFICULTIES & HYBRID NON-PLAYER-SCALED PROGRESSION ─

    @Test
    fun storyDifficultyPreservesNormalUntouchedScalesHigherTiersDeterministicallyAndUnlocksSequentially() {
        val baseMission = CampaignCatalog.chapters.first().missions.first().toMissionDef()

        // Normal returns exact original MissionDef untouched
        val normalBuilt = StoryDifficultyEngine.buildMissionForDifficulty(baseMission, StoryDifficulty.NORMAL)
        assertEquals(baseMission, normalBuilt)

        // Hard -> Expert -> Nightmare scale strictly upward without any player stat input
        val hardBuilt = StoryDifficultyEngine.buildMissionForDifficulty(baseMission, StoryDifficulty.HARD)
        val expertBuilt = StoryDifficultyEngine.buildMissionForDifficulty(baseMission, StoryDifficulty.EXPERT)
        val nightmareBuilt = StoryDifficultyEngine.buildMissionForDifficulty(baseMission, StoryDifficulty.NIGHTMARE)

        assertTrue(hardBuilt.recommendedPower > normalBuilt.recommendedPower)
        assertTrue(expertBuilt.recommendedPower > hardBuilt.recommendedPower)
        assertTrue(nightmareBuilt.recommendedPower > expertBuilt.recommendedPower)
        assertTrue(hardBuilt.enemies.first().hp > normalBuilt.enemies.first().hp)
        assertTrue(nightmareBuilt.enemies.first().hp > expertBuilt.enemies.first().hp)
        assertTrue(hardBuilt.rewardCoins > normalBuilt.rewardCoins)

        // Sequential unlock: Normal always unlocked; existing Normal missionStars unlocks Hard
        val id = baseMission.id
        assertTrue(StoryDifficultyEngine.isDifficultyUnlocked(id, StoryDifficulty.NORMAL, emptyMap(), emptyList()))
        assertFalse(StoryDifficultyEngine.isDifficultyUnlocked(id, StoryDifficulty.HARD, emptyMap(), emptyList()))

        val withExistingNormalClear = mapOf(id to 3L)
        assertTrue(StoryDifficultyEngine.isDifficultyUnlocked(id, StoryDifficulty.HARD, withExistingNormalClear, emptyList()))
        assertFalse(StoryDifficultyEngine.isDifficultyUnlocked(id, StoryDifficulty.EXPERT, withExistingNormalClear, emptyList()))

        val withHardClear = listOf(StoryDifficultyEngine.clearKey(id, StoryDifficulty.HARD))
        assertTrue(StoryDifficultyEngine.isDifficultyUnlocked(id, StoryDifficulty.EXPERT, withExistingNormalClear, withHardClear))
        assertFalse(StoryDifficultyEngine.isDifficultyUnlocked(id, StoryDifficulty.NIGHTMARE, withExistingNormalClear, withHardClear))

        // First-clear bonus preview available once, then gone once cleared
        val firstPreview = StoryDifficultyEngine.previewRewards(baseMission, StoryDifficulty.HARD, alreadyClearedDifficulty = false)
        val repeatPreview = StoryDifficultyEngine.previewRewards(baseMission, StoryDifficulty.HARD, alreadyClearedDifficulty = true)
        assertTrue(firstPreview.isFirstClearAvailable)
        assertTrue(firstPreview.firstClearBonusCoins > 0)
        assertFalse(repeatPreview.isFirstClearAvailable)
    }

    // ── 8. COMBAT CODEX COMPLETION %, REWARDS, REPO PERSISTENCE & RARITY REMOVAL ──

    @Test
    fun combatCodexRewardsPersistenceAndRangerRarityRemovalWorkEndToEnd() = runTest {
        // Ranger Rarity sort option is completely removed
        assertFalse(RosterSortOption.entries.any { it.name.contains("RARITY", ignoreCase = true) })

        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val initialProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Selecting HARD before clearing NORMAL must be rejected (sequential unlock enforcement)
        val missionId = CampaignCatalog.chapters.first().missions.first().id
        assertTrue(repo.setMissionSelectedDifficulty(initialProfile, missionId, StoryDifficulty.HARD).isFailure)

        // Clearing NORMAL unlocks HARD, after which per-mission HARD selection persists cleanly
        assertTrue(
            repo.recordBattleRewards(
                profile = initialProfile,
                coinsDelta = 100,
                crystalsDelta = 10,
                keysDelta = 0,
                passXpDelta = 20,
                alloysDelta = 0,
                coresDelta = 1,
                playerXpDelta = 20,
                shardTargetId = "mmpr_red",
                shardAmount = 1,
                isZordShard = false,
                isMissionVictory = true,
                missionId = missionId,
                starsEarned = 3,
                storyDifficulty = StoryDifficulty.NORMAL,
            ).isSuccess,
        )
        val afterNormalClear = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(repo.setMissionSelectedDifficulty(afterNormalClear, missionId, StoryDifficulty.HARD).isSuccess)
        val afterDiff = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals("HARD", afterDiff.missionSelectedDifficulties[missionId])

        // Verify 100% profile verification unlocks profile reward and prevents duplicate claim
        val puttyProfile = CombatCodexCatalog.profileForKey("putty_patroller")
        val fullPuttyRecord = CodexEnemyRecord(
            enemyKey = puttyProfile.enemyKey,
            encounters = 2,
            defeats = 2,
            discoveredWeaknesses = puttyProfile.hiddenWeaknesses.toSet(),
            observedAbilityIds = puttyProfile.abilities.map { it.id }.toSet(),
            observedPatterns = puttyProfile.attackPatterns.toSet(),
            behaviorVerified = true,
        )
        val resolved = CombatCodexEngine.resolveEntry(
            profile = puttyProfile,
            codexDiscoveries = mapOf(puttyProfile.enemyKey to fullPuttyRecord.encode()),
        )
        assertEquals(100, resolved.completionPercent)
        assertTrue(resolved.isFullyVerified)

        val rewardDef = CombatCodexEngine.profileCompletionReward(puttyProfile)
        assertTrue(
            repo.recordCodexBattleObservations(
                profile = afterDiff,
                codexDelta = mapOf(puttyProfile.enemyKey to fullPuttyRecord.encode()),
            ).isSuccess,
        )
        val withCodex = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val coinsBeforeClaim = withCodex.powerCoins
        assertTrue(repo.claimCodexReward(withCodex, rewardDef.rewardKey).isSuccess)
        val afterClaim = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(coinsBeforeClaim + rewardDef.coins.toLong(), afterClaim.powerCoins)
        assertTrue(rewardDef.rewardKey in afterClaim.claimedCodexRewards)

        // Duplicate claim MUST be rejected
        assertTrue(repo.claimCodexReward(afterClaim, rewardDef.rewardKey).isFailure)
    }
}
