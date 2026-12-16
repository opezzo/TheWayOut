package com.example

import androidx.compose.ui.graphics.Color
import com.example.combat.ActiveStatus
import com.example.combat.CombatSpriteArchetype
import com.example.combat.CombatUnit
import com.example.combat.CombatVfxState
import com.example.combat.FrameAnimationPattern
import com.example.combat.RetroAbilityIconKind
import com.example.combat.VfxKind
import com.example.combat.resolveAbilityFrameSpec
import com.example.combat.resolveCombatImpactSpec
import com.example.combat.resolveRetroAbilityIcon
import com.example.combat.resolveSpriteArchetype
import com.example.ui.components.rangerPortraitRes
import com.example.ui.hd2d.Hd2dChestStyle
import com.example.ui.hd2d.Hd2dHelmetStyle
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.Ability
import com.example.model.AbilityEffectType
import com.example.model.AttackCategory
import com.example.model.BaseCharacterUnlockSpec
import com.example.model.BattlePassCatalog
import com.example.model.CampaignCatalog
import com.example.model.Clan
import com.example.model.ClanMessage
import com.example.model.ComboTier
import com.example.model.ColorCrystalTrialCatalog
import com.example.model.CurrencyType
import com.example.model.DailyMissionCatalog
import com.example.model.DailyMissionCategory
import com.example.model.GameCatalog
import com.example.model.GemColor
import com.example.model.GemTier
import com.example.model.GridUnitSlotInfo
import com.example.model.MaterialFarmingCatalog
import com.example.model.MoveProgressionCatalog
import com.example.model.MoveRange
import com.example.model.MoveStyle
import com.example.model.OpponentTier
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PassRewardCategory
import com.example.model.PlayerInventory
import com.example.model.PlayerProfile
import com.example.model.ProfileCatalog
import com.example.model.PvpProfile
import com.example.model.Ranger
import com.example.model.RangerElement
import com.example.model.RangerMasteryCatalog
import com.example.model.RangerRarity
import com.example.model.RangerSeason
import com.example.model.RangerStats
import com.example.model.SeasonalPodCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.model.SpecialCampaignCatalog
import com.example.model.StatusEffectType
import com.example.model.SupportAffixEngine
import com.example.model.SupportKind
import com.example.model.TacticalGridEngine
import com.example.model.TeamSynergyEngine
import com.example.model.Zord
import com.example.model.ZordAttackType
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordMasteryCatalog
import com.example.model.ZordSynergyCatalog
import com.example.ui.screens.LoadingSlideKind
import com.example.ui.screens.MapNodeState
import com.example.ui.screens.MapPathState
import com.example.ui.screens.buildCampaignWorldMapGraph
import com.example.ui.screens.buildClanMemberDisplays
import com.example.ui.screens.buildLoadingSlides
import com.example.ui.screens.computeClanZordProgress
import com.example.ui.screens.computeTierMilestoneProgress
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalogHasSeasonalRangersIncludingInSpaceBlueAndNinjorSixCombosAndFiveZords() {
        assertEquals(53, GameCatalog.rangers.size)
        assertNotNull(GameCatalog.getRanger("in_space_blue"))
        assertNotNull(GameCatalog.getRanger("in_space_silver"))
        assertNotNull(GameCatalog.getRanger("mmpr_ninjor"))
        assertNotNull(GameCatalog.getRanger("mmpr_pink"))
        assertNotNull(GameCatalog.getRanger("ninja_crimson"))
        assertNotNull(GameCatalog.getRanger("turbo_red"))
        assertNotNull(GameCatalog.getRanger("turbo_blue_centurion"))
        assertNotNull(GameCatalog.getRanger("ranger_titanium"))
        assertNotNull(GameCatalog.getRanger("lost_galaxy_magna_defender"))
        assertNotNull(GameCatalog.getZord("zord_max_solarzord"))
        assertNotNull(GameCatalog.getZord("zord_torozord"))
        // Verify all 6 seasonal Rangers exist with redesigned 3-core-move kits (2 bespoke + 1 unique Grid Power)
        listOf("mmpr_blue", "dino_yellow", "spd_blue", "ninja_yellow", "mystic_green", "in_space_red").forEach { id ->
            val ranger = GameCatalog.getRanger(id)
            assertNotNull("Expected new seasonal Ranger $id", ranger)
            assertEquals("Expected 3 core moves (2 core + 1 Grid Power) for $id", 3, ranger!!.moves.size)
            assertTrue("Expected slot 2 to be Grid Power for $id", ranger.moves[2].isGridPower)
        }
        assertEquals(10, GameCatalog.comboAttacks.size)
        assertEquals(37, GameCatalog.zords.size)
        assertEquals(15, GameCatalog.passTiers.size)
        assertEquals(5, GameCatalog.storyEpisodes.size)
    }

    @Test
    fun activeComboDetectedForRangerPairs() {
        val mmprCombos = GameCatalog.findActiveCombos(listOf("mmpr_red", "mmpr_green", "spd_shadow"))
        assertEquals(1, mmprCombos.size)
        assertEquals(ComboTier.DUO, mmprCombos.first().comboTier)
        assertEquals(RangerSeason.MMPR, mmprCombos.first().season)

        val spdCombos = GameCatalog.findActiveCombos(listOf("spd_red", "spd_shadow"))
        assertEquals(1, spdCombos.size)
        assertEquals(ComboTier.DUO, spdCombos.first().comboTier)
        assertEquals(RangerSeason.SPD, spdCombos.first().season)

        val noPair = GameCatalog.findActiveCombos(listOf("mmpr_red", "dino_black"))
        assertTrue(noPair.isEmpty())
    }

    @Test
    fun firestoreRangerHasNoArgConstructorSafeEnumsAndExcludesIdInMap() {
        val emptyRanger = Ranger()
        assertEquals(RangerRarity.COMMON, emptyRanger.rarityEnum())
        assertEquals(RangerElement.FIRE, emptyRanger.elementEnum())

        val drifted = Ranger(rarity = "MYTHIC_UNKNOWN", element = "UNKNOWN_ELEM")
        assertEquals(RangerRarity.COMMON, drifted.rarityEnum())
        assertEquals(RangerElement.FIRE, drifted.elementEnum())

        val greenDef = GameCatalog.getRanger("mmpr_green")!!
        val firestoreGreen = GameCatalog.toFirestoreRanger(greenDef)
        assertEquals("", firestoreGreen.rarity)
        assertEquals(RangerElement.DRAGON, firestoreGreen.elementEnum())
        assertEquals("mmpr_red", firestoreGreen.comboPartnerId)
        assertEquals(4, firestoreGreen.abilityIds.size)

        val writeMap = firestoreGreen.toCreateMap()
        assertFalse(writeMap.containsKey("id"))
        assertTrue(writeMap.containsKey("stats"))
        assertTrue(writeMap.containsKey("abilityIds"))
    }

    @Test
    fun abilityModelHasFirestoreDefaultsSafeEnumAndMatchesRangerIds() {
        val empty = Ability()
        assertEquals(AbilityEffectType.DAMAGE, empty.effectTypeEnum())
        assertEquals(0L, empty.damageValue)

        val unknownEffect = Ability(effectType = "UNKNOWN_FX")
        assertEquals(AbilityEffectType.DAMAGE, unknownEffect.effectTypeEnum())

        val redDef = GameCatalog.getRanger("mmpr_red")!!
        val ranger = GameCatalog.toFirestoreRanger(redDef)
        val abilities = GameCatalog.abilitiesForRanger(redDef)

        assertEquals(ranger.abilityIds, abilities.map { it.id })
        assertTrue(abilities.all { it.animationResourceName.startsWith("vfx_") })
        assertTrue(abilities.all { it.damageValue > 0L })

        val map = abilities.last().toFirestoreMap()
        assertFalse(map.containsKey("id"))
        assertEquals("vfx_dragon_cannon", map["animationResourceName"])
        assertEquals(AbilityEffectType.ARMOR_BREAK.name, map["effectType"])
    }

    @Test
    fun zordModelHasFirestoreDefaultsSafeEnumsAndAttackTypes() {
        val empty = Zord()
        assertEquals(RangerRarity.EPIC, empty.rarityEnum())
        assertEquals(3, empty.attackTypeEnums().size)

        val drifted = Zord(
            rarity = "OMEGA_UNKNOWN",
            attackTypes = listOf("BEAM_CANNON", "UNKNOWN_ATTACK"),
        )
        assertEquals(RangerRarity.EPIC, drifted.rarityEnum())
        assertEquals(listOf(ZordAttackType.BEAM_CANNON), drifted.attackTypeEnums())

        val dragonzordDef = GameCatalog.getZord("zord_dragonzord")!!
        val firestoreZord = GameCatalog.toFirestoreZord(dragonzordDef)
        assertEquals(RangerRarity.LEGENDARY, firestoreZord.rarityEnum())
        assertEquals(3000L, firestoreZord.health)
        assertEquals(345L, firestoreZord.damageValue)
        assertEquals(
            listOf(
                ZordAttackType.PHYSICAL_STRIKE,
                ZordAttackType.BEAM_CANNON,
                ZordAttackType.MEGAZORD_FINISHER,
            ),
            firestoreZord.attackTypeEnums(),
        )

        val writeMap = firestoreZord.toCreateMap()
        assertFalse(writeMap.containsKey("id"))
        assertTrue(writeMap.containsKey("health"))
        assertTrue(writeMap.containsKey("damageValue"))
        assertTrue(writeMap.containsKey("attackTypes"))
    }

    @Test
    fun playerInventoryTracksShardsFragmentsAndCurrenciesInFirestoreMaps() {
        val emptyInventory = PlayerInventory()
        assertEquals(600L, emptyInventory.currencyBalance(CurrencyType.POWER_COINS))
        assertEquals(150L, emptyInventory.currencyBalance(CurrencyType.MORPHIN_CRYSTALS))
        assertEquals(0L, emptyInventory.shardsForRanger("mmpr_green"))
        assertEquals(0L, emptyInventory.fragmentsForZord("zord_dragonzord"))

        val profile = PlayerProfile(
            id = "uid_123",
            userId = "uid_123",
            powerCoins = 1250L,
            morphinCrystals = 340L,
            supplyKeys = 5L,
            upgradeCores = 12L,
            zordAlloys = 9L,
        )
        val rangers = listOf(
            OwnedRanger(rangerId = "mmpr_red", unlocked = true, shards = 14L),
            OwnedRanger(rangerId = "mmpr_green", unlocked = false, shards = 18L),
        )
        val zords = listOf(
            OwnedZord(zordId = "zord_dino_megazord", unlocked = true, shards = 5L),
            OwnedZord(zordId = "zord_dragonzord", unlocked = false, shards = 22L),
        )

        val inventory = PlayerInventory.fromDashboardState(profile, rangers, zords)
        assertEquals(18L, inventory.shardsForRanger("mmpr_green"))
        assertEquals(22L, inventory.fragmentsForZord("zord_dragonzord"))
        assertEquals(1250L, inventory.currencyBalance(CurrencyType.POWER_COINS))
        assertEquals(9L, inventory.currencyBalance(CurrencyType.ZORD_ALLOYS))

        val writeMap = inventory.toCreateMap()
        assertFalse(writeMap.containsKey("id"))
        assertTrue(writeMap.containsKey("rangerShards"))
        assertTrue(writeMap.containsKey("zordFragments"))
        assertTrue(writeMap.containsKey("currencies"))
    }

    @Test
    fun combatViewModelCalculatesDamageWithStatsDefenseCritAndStatuses() {
        val vm = CombatViewModel()

        // Base attack: 200 * 1.5 - 100 * 0.42 = 300 - 42 = 258
        val normalDmg = vm.calculateDamage(
            attackerAtk = 200,
            targetDef = 100,
            skillMultiplier = 1.5f,
            isCrit = false,
        )
        assertEquals(258, normalDmg)

        // Critical strike: (258 * 1.45).roundToInt() = 374
        val critDmg = vm.calculateDamage(
            attackerAtk = 200,
            targetDef = 100,
            skillMultiplier = 1.5f,
            isCrit = true,
        )
        assertEquals(374, critDmg)

        // Armor break shreds 40% defense: 300 - (60 * 0.42 = 25.2 -> 25) = 275
        val armorBrokenUnit = CombatUnit(
            id = "putty_1",
            name = "Putty",
            isAlly = false,
            isZord = false,
            isGiant = false,
            hp = 500,
            maxHp = 500,
            ep = 0,
            maxEp = 100,
            atk = 80,
            def = 100,
            spd = 80,
            primaryColor = Color.Gray,
            accentColor = Color.White,
            statuses = listOf(ActiveStatus(StatusEffectType.ARMOR_BREAK, 2)),
        )
        val attackerUnit = armorBrokenUnit.copy(
            id = "mmpr_red",
            name = "Red Ranger",
            isAlly = true,
            atk = 200,
            def = 60,
            statuses = emptyList(),
        )
        val unshreddedUnit = armorBrokenUnit.copy(statuses = emptyList())
        val unshreddedDmg = vm.calculateDamage(
            attacker = attackerUnit,
            target = unshreddedUnit,
            skillMultiplier = 1.5f,
            isCrit = false,
        )
        val armorBreakDmg = vm.calculateDamage(
            attacker = attackerUnit,
            target = armorBrokenUnit,
            skillMultiplier = 1.5f,
            isCrit = false,
        )
        assertTrue("Armor break should increase 9-stat melee damage ($armorBreakDmg vs $unshreddedDmg)", armorBreakDmg > unshreddedDmg)

        // Shield mitigates 40% of final damage and minimum floor protects low ATK attacks
        val statsDmg = vm.calculateDamage(
            attackerStats = RangerStats(hp = 1000, attack = 50, defense = 50),
            targetDefense = 300,
            skillMultiplier = 1.0f,
            targetHasShield = true,
            minimumDamage = 35,
        )
        assertEquals(21, statsDmg) // max(35, raw) * 0.6 = 21
    }

    @Test
    fun combatViewModelChecksValidComboAttacksForActiveParty() {
        val vm = CombatViewModel()

        val validMmpr = vm.checkValidComboAttacks(listOf("mmpr_red", "mmpr_green", "dino_black"))
        assertEquals(1, validMmpr.size)
        assertEquals("combo_mmpr_duo", validMmpr.first().id)

        val multipleTeams = vm.checkValidComboAttacks(listOf("mmpr_red", "mmpr_green", "spd_red", "spd_shadow"))
        assertEquals(2, multipleTeams.size)
        assertTrue(multipleTeams.any { it.season == RangerSeason.MMPR && it.comboTier == ComboTier.DUO })
        assertTrue(multipleTeams.any { it.season == RangerSeason.SPD && it.comboTier == ComboTier.DUO })

        val noCombos = vm.checkValidComboAttacks(listOf("mmpr_red", "spd_red", "mystic_red"))
        assertTrue(noCombos.isEmpty())

        // Verify battle launch detects party tiered combos & passives automatically
        val mission = GameCatalog.missions.first()
        val profile = PlayerProfile(
            userId = "u1",
            squadIds = listOf("mmpr_red", "mmpr_green"),
        )
        vm.startMissionBattle(mission, profile, emptyList(), emptyList())
        val battle = vm.battleState.value
        assertNotNull(battle)
        assertEquals("combo_mmpr_duo", battle?.activeCombo?.id)
        assertTrue(battle?.activePassives?.isNotEmpty() == true)
        assertEquals(1, vm.checkValidComboAttacks().size)
    }

    @Test
    fun combatViewModelComputesTurnOrderQueueAndTracksBothTeamZords() {
        val vm = CombatViewModel()
        val profile = PlayerProfile(
            userId = "u1",
            squadIds = listOf("mmpr_red", "mmpr_green"),
            activeZordId = "zord_dino_megazord",
        )
        val opponent = PvpProfile(
            userId = "rival_1",
            callsign = "Holo-Sim: Tommy",
            level = 2L,
            pvpRating = 1050L,
            squadIds = listOf("mmpr_red", "mmpr_green"),
            activeZordId = "zord_dragonzord",
        )

        vm.startPvpBattle(opponent, profile, emptyList())
        val initial = vm.battleState.value!!
        assertEquals("zord_dino_megazord", initial.activeZordId)
        assertEquals("zord_dragonzord", initial.enemyZordId)

        val playerQueue = vm.computeTurnOrderQueue(initial)
        assertEquals(4, playerQueue.size)
        assertTrue(playerQueue.first().isActingNow)
        assertEquals("mmpr_red", playerQueue.first().unitId)
        assertTrue(playerQueue[1].isAlly)
        assertFalse(playerQueue[2].isAlly)

        val enemyPhaseState = initial.copy(isPlayerTurn = false)
        val enemyQueue = vm.computeTurnOrderQueue(enemyPhaseState)
        assertEquals(4, enemyQueue.size)
        assertTrue(enemyQueue.first().isActingNow)
        assertFalse(enemyQueue.first().isAlly)
    }

    @Test
    fun abilityAnimationResourceResolvesToFrameSpecForRangerAttacks() {
        val vm = CombatViewModel()
        val physAbility = vm.resolveAbilityForAttack("mmpr_red", AttackCategory.PHYSICAL)
        val meleeAbility = vm.resolveAbilityForAttack("mmpr_red", AttackCategory.MELEE)
        val specialAbility = vm.resolveAbilityForAttack("mmpr_red", AttackCategory.SPECIAL)

        assertNotNull(physAbility)
        assertNotNull(meleeAbility)
        assertNotNull(specialAbility)
        assertEquals("vfx_mmpr_red_physical_strike", physAbility?.animationResourceName)
        assertEquals("vfx_mmpr_red_melee_slash", meleeAbility?.animationResourceName)
        assertEquals("vfx_mmpr_red_special_burst", specialAbility?.animationResourceName)

        val physSpec = resolveAbilityFrameSpec(physAbility!!.animationResourceName)
        assertEquals(FrameAnimationPattern.STRIKE_FRAMES, physSpec.pattern)
        assertEquals(6, physSpec.totalFrames)

        val meleeSpec = resolveAbilityFrameSpec(meleeAbility!!.animationResourceName)
        assertEquals(FrameAnimationPattern.SLASH_FRAMES, meleeSpec.pattern)
        assertEquals(8, meleeSpec.totalFrames)

        val specialSpec = resolveAbilityFrameSpec(specialAbility!!.animationResourceName)
        assertEquals(FrameAnimationPattern.BURST_FRAMES, specialSpec.pattern)
        assertEquals(10, specialSpec.totalFrames)

        val comboSpec = resolveAbilityFrameSpec("vfx_dragon_cannon")
        assertEquals(FrameAnimationPattern.COMBO_FRAMES, comboSpec.pattern)
        assertEquals(12, comboSpec.totalFrames)
    }

    @Test
    fun combatImpactSpecScalesHitStopAndScreenShakeByAttackPowerAndCrit() {
        val physical = resolveCombatImpactSpec(VfxKind.PHYSICAL, isCrit = false)
        val special = resolveCombatImpactSpec(VfxKind.SPECIAL, isCrit = false)
        val combo = resolveCombatImpactSpec(VfxKind.COMBO, isCrit = false)
        val critCombo = resolveCombatImpactSpec(VfxKind.COMBO, isCrit = true)

        assertTrue(physical.hitStopDurationMs > 0L)
        assertTrue(special.hitStopDurationMs > physical.hitStopDurationMs)
        assertTrue(combo.hitStopDurationMs > special.hitStopDurationMs)
        assertTrue(combo.shakeAmplitudeDp > special.shakeAmplitudeDp)
        assertTrue(special.shakeAmplitudeDp > physical.shakeAmplitudeDp)
        assertTrue(critCombo.hitStopDurationMs > combo.hitStopDurationMs)
        assertTrue(critCombo.shakeAmplitudeDp > combo.shakeAmplitudeDp)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun combatViewModelExecutesDefaultActionOnTurnTimeout() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            val vm = CombatViewModel()
            // No active battle -> timeout ignored
            assertFalse(vm.performTimeoutDefaultAction())

            val mission = GameCatalog.missions.first()
            val profile = PlayerProfile(userId = "u1", squadIds = listOf("mmpr_red", "mmpr_green"))
            vm.startMissionBattle(mission, profile, emptyList(), emptyList())

            assertTrue(vm.performTimeoutDefaultAction())
            val afterTrigger = vm.battleState.value!!
            assertTrue(afterTrigger.combatLog.any { it.contains("TIME EXPIRED") })

            // Advance queued coroutine to execute the default Physical attack VFX
            dispatcher.scheduler.runCurrent()
            val animatingState = vm.battleState.value!!
            assertTrue(animatingState.isAnimating)
            assertEquals(AttackCategory.PHYSICAL, animatingState.lastAttackCategory)
            // Timeout cannot re-trigger while animating
            assertFalse(vm.performTimeoutDefaultAction())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun clanZordProgressAndMemberContributionsAggregateAccurately() {
        val tier1 = computeClanZordProgress(1_250L)
        assertEquals(1, tier1.tier)
        assertEquals(0.5f, tier1.progressToNextTier, 0.01f)

        val tier3 = computeClanZordProgress(11_250L)
        assertEquals(3, tier3.tier)
        assertEquals("Mega Dragonzord Link", tier3.tierTitle)

        val maxTier = computeClanZordProgress(80_000L)
        assertEquals(5, maxTier.tier)
        assertEquals(1f, maxTier.progressToNextTier, 0.001f)

        val clan = Clan(
            id = "clan_1",
            name = "Angel Grove Guard",
            tag = "AGG",
            leaderId = "uid_leader",
            memberUids = listOf("uid_leader", "uid_ally"),
            memberCount = 2L,
            totalRaidDamage = 1_500L,
        )
        val profile = PlayerProfile(
            userId = "uid_leader",
            callsign = "Jason",
            level = 5L,
            pvpRating = 1200L,
            activeZordId = "zord_dino_megazord",
        )
        val pvpProfiles = listOf(
            PvpProfile(
                userId = "uid_ally",
                callsign = "Tommy",
                level = 6L,
                pvpRating = 1350L,
                activeZordId = "zord_dragonzord",
            ),
        )
        val messages = listOf(
            ClanMessage(id = "m1", clanId = "clan_1", senderId = "uid_leader", senderCallsign = "Jason", damageDealt = 400L, messageType = "RAID_STRIKE"),
            ClanMessage(id = "m2", clanId = "clan_1", senderId = "uid_ally", senderCallsign = "Tommy", damageDealt = 850L, messageType = "RAID_STRIKE"),
            ClanMessage(id = "m3", clanId = "clan_1", senderId = "uid_ally", senderCallsign = "Tommy", damageDealt = 250L, messageType = "RAID_STRIKE"),
        )

        val members = buildClanMemberDisplays(clan, messages, profile, pvpProfiles, "uid_leader")
        assertEquals(2, members.size)
        // Ranked by contribution descending: Tommy (1100) ahead of Jason (400)
        assertEquals("Tommy", members[0].callsign)
        assertEquals(1100L, members[0].zordContribution)
        assertEquals("Dragonzord", members[0].activeZordName)
        assertEquals("Jason", members[1].callsign)
        assertTrue(members[1].isLeader)
        assertTrue(members[1].isCurrentUser)
        assertEquals(400L, members[1].zordContribution)
    }

    @Test
    fun loadingSlidesContainRangerSpotlightsAndSquadActionWithStatsAndMoves() {
        val slides = buildLoadingSlides()
        assertEquals(3, slides.size)
        assertTrue(slides.any { it.kind == LoadingSlideKind.RANGER_SPOTLIGHT })
        assertTrue(slides.any { it.kind == LoadingSlideKind.SQUAD_ACTION })
        assertTrue(slides.all { it.imageRes != 0 })
        assertTrue(slides.all { it.stats.isNotEmpty() && it.moves.isNotEmpty() })
    }

    @Test
    fun warframeStyleFreeBattlePassProvidesCurrenciesShardsAlternateSuitsActsAndPrestige() {
        assertEquals(BattlePassCatalog.MAX_BASE_RANK, BattlePassCatalog.freeRanks.size)
        assertTrue(BattlePassCatalog.freeRanks.any { it.category == PassRewardCategory.SUIT_FORM })
        assertTrue(BattlePassCatalog.freeRanks.any { it.category == PassRewardCategory.RANGER_SHARDS })
        assertTrue(BattlePassCatalog.freeRanks.any { it.category == PassRewardCategory.GRID_CREDS })
        assertTrue(BattlePassCatalog.freeRanks.any { it.category == PassRewardCategory.CURRENCY })
        assertTrue(BattlePassCatalog.suitForms.size >= 4)
        assertTrue(BattlePassCatalog.credOfferings.isNotEmpty())

        val profile = PlayerProfile(
            userId = "u1",
            passXp = 20_250L,
            claimedPassTiers = listOf("F_1", "P_201"),
            squadIds = listOf("mmpr_red", "mmpr_green"),
            completedMissions = 1L,
            unlockedSuitIds = listOf("suit_mmpr_red_dragon_shield"),
            equippedSuits = mapOf("mmpr_red" to "suit_mmpr_red_dragon_shield"),
        )
        assertEquals(200, BattlePassCatalog.currentRank(profile.passXp))

        val prestige = BattlePassCatalog.prestigeStatus(profile.passXp, profile.claimedPassTiers)
        assertEquals(2, prestige.unlockedPrestigeRanks)
        assertEquals(202, prestige.nextClaimableRank)

        val dragonShieldSuit = BattlePassCatalog.getSuitForm("suit_mmpr_red_dragon_shield")
        assertNotNull(dragonShieldSuit)
        assertEquals("Metallic Dragon Armor", dragonShieldSuit?.name)

        val squadAct = BattlePassCatalog.acts.first { it.id == "act_squad_assembly" }
        val squadProgress = BattlePassCatalog.evaluateActProgress(squadAct, profile, emptyList(), emptyList())
        assertTrue(squadProgress.isCompleted)
        assertFalse(squadProgress.isClaimed)
    }

    @Test
    fun battlePassTierMilestoneProgressComputesUnlockedInProgressAndLockedStates() {
        val tier1 = BattlePassCatalog.freeRanks[0] // 0..100 XP
        val tier2 = BattlePassCatalog.freeRanks[1] // 100..200 XP
        val tier3 = BattlePassCatalog.freeRanks[2] // 200..300 XP

        val t1Progress = computeTierMilestoneProgress(tier1, passXp = 165L, claimedPassTiers = listOf("F_1"))
        assertEquals(1.0f, t1Progress.progressFraction, 0.001f)
        assertTrue(t1Progress.isUnlocked)
        assertTrue(t1Progress.isClaimed)
        assertFalse(t1Progress.isClaimable)

        val t2Progress = computeTierMilestoneProgress(tier2, passXp = 165L, claimedPassTiers = listOf("F_1"))
        assertEquals(65, t2Progress.earnedInTierXp)
        assertEquals(0.65f, t2Progress.progressFraction, 0.001f)
        assertFalse(t2Progress.isUnlocked)
        assertFalse(t2Progress.isClaimable)

        val t2Ready = computeTierMilestoneProgress(tier2, passXp = 210L, claimedPassTiers = listOf("F_1"))
        assertEquals(1.0f, t2Ready.progressFraction, 0.001f)
        assertTrue(t2Ready.isUnlocked)
        assertTrue(t2Ready.isClaimable)

        val t3Locked = computeTierMilestoneProgress(tier3, passXp = 165L, claimedPassTiers = listOf("F_1"))
        assertEquals(0, t3Locked.earnedInTierXp)
        assertEquals(0.0f, t3Locked.progressFraction, 0.001f)
        assertFalse(t3Locked.isUnlocked)
    }

    @Test
    fun campaignCatalogHasChaptersOpponentTiersStarRatingsUnlocksAndMilestoneChests() {
        assertEquals(4, CampaignCatalog.chapters.size)
        assertEquals(12, CampaignCatalog.allMissions.size)
        assertEquals(36, CampaignCatalog.maxCampaignStars)

        // Verify variety of opponent tiers across Ranger universe factions
        val allTiers = CampaignCatalog.allMissions
            .flatMap { it.allDisplayedOpponents }
            .map { it.tier }
            .toSet()
        assertTrue(OpponentTier.MINOR in allTiers)
        assertTrue(OpponentTier.MAJOR in allTiers)
        assertTrue(OpponentTier.BOSS in allTiers)
        assertTrue(OpponentTier.GIANT_BOSS in allTiers)

        // Star rating calculation (0..3 stars)
        assertEquals(0, CampaignCatalog.calculateBattleStars(victory = false, survivingAllies = 0, totalAllies = 2, avgHpPercent = 0f, turnsTaken = 5))
        assertEquals(3, CampaignCatalog.calculateBattleStars(victory = true, survivingAllies = 2, totalAllies = 2, avgHpPercent = 0.72f, turnsTaken = 6))
        assertEquals(2, CampaignCatalog.calculateBattleStars(victory = true, survivingAllies = 2, totalAllies = 2, avgHpPercent = 0.30f, turnsTaken = 8))
        assertEquals(1, CampaignCatalog.calculateBattleStars(victory = true, survivingAllies = 1, totalAllies = 3, avgHpPercent = 0.25f, turnsTaken = 12))

        // Sequential mission & chapter unlock progression
        val ch1 = CampaignCatalog.chapters[0]
        val ch2 = CampaignCatalog.chapters[1]
        assertTrue(CampaignCatalog.isChapterUnlocked(ch1, emptyMap()))
        assertFalse(CampaignCatalog.isChapterUnlocked(ch2, emptyMap()))
        assertTrue(CampaignCatalog.isMissionUnlocked(ch1, ch1.missions[0], emptyMap()))
        assertFalse(CampaignCatalog.isMissionUnlocked(ch1, ch1.missions[1], emptyMap()))

        val afterM1 = mapOf("camp_ch1_m1" to 3L)
        assertTrue(CampaignCatalog.isMissionUnlocked(ch1, ch1.missions[1], afterM1))
        assertTrue(CampaignCatalog.isChestClaimable(ch1.starChests[0], ch1, afterM1, emptyList()))
        assertFalse(CampaignCatalog.isChestClaimable(ch1.starChests[0], ch1, afterM1, listOf("chest_ch1_3")))
        assertFalse(CampaignCatalog.isChestClaimable(ch1.starChests[1], ch1, afterM1, emptyList()))

        val afterCh1Boss = mapOf("camp_ch1_m1" to 3L, "camp_ch1_m2" to 2L, "camp_ch1_m3" to 1L)
        assertEquals(6, CampaignCatalog.chapterEarnedStars(ch1, afterCh1Boss))
        assertTrue(CampaignCatalog.isChapterUnlocked(ch2, afterCh1Boss))
        assertTrue(CampaignCatalog.isMissionUnlocked(ch2, ch2.missions[0], afterCh1Boss))
    }

    @Test
    fun campaignWorldMapGraphConnectsAllNodesAndReflectsStarProgressOnPaths() {
        // Fresh player: only stage 1-1 is unlocked frontier, all connecting paths locked
        val freshGraph = buildCampaignWorldMapGraph(emptyMap())
        assertEquals(12, freshGraph.nodes.size)
        assertEquals(11, freshGraph.edges.size)
        assertEquals(3, freshGraph.edges.count { it.isChapterTransition })
        assertEquals("camp_ch1_m1", freshGraph.recommendedFrontierMissionId)
        assertEquals(MapNodeState.FRONTIER_READY, freshGraph.nodes[0].nodeState)
        assertEquals(MapNodeState.LOCKED, freshGraph.nodes[1].nodeState)
        assertTrue(freshGraph.edges.all { it.pathState == MapPathState.LOCKED })

        // Coordinates strictly increasing left-to-right across the panoramic world map
        for (i in 0 until freshGraph.nodes.lastIndex) {
            assertTrue(freshGraph.nodes[i].xFraction < freshGraph.nodes[i + 1].xFraction)
        }

        // Progress through Chapter 1 (3★, 2★, 1★) -> Chapter 2 unlocks via inter-chapter warp path
        val midProgress = buildCampaignWorldMapGraph(
            mapOf(
                "camp_ch1_m1" to 3L,
                "camp_ch1_m2" to 2L,
                "camp_ch1_m3" to 1L,
            ),
        )
        assertEquals(MapNodeState.MASTERED_3_STAR, midProgress.nodes[0].nodeState)
        assertEquals(3, midProgress.nodes[0].earnedStars)
        assertEquals(MapNodeState.CLEARED, midProgress.nodes[1].nodeState)
        assertEquals(2, midProgress.nodes[1].earnedStars)
        assertEquals(MapNodeState.CLEARED, midProgress.nodes[2].nodeState)
        assertEquals(MapNodeState.FRONTIER_READY, midProgress.nodes[3].nodeState)
        assertEquals("camp_ch2_m1", midProgress.recommendedFrontierMissionId)

        // Path states: 1-1->1-2 and 1-2->1-3 completed; 1-3->2-1 unlocked frontier warp; 2-1->2-2 locked
        assertEquals(MapPathState.COMPLETED, midProgress.edges[0].pathState)
        assertEquals(MapPathState.COMPLETED, midProgress.edges[1].pathState)
        assertTrue(midProgress.edges[2].isChapterTransition)
        assertEquals(MapPathState.UNLOCKED_FRONTIER, midProgress.edges[2].pathState)
        assertEquals(MapPathState.LOCKED, midProgress.edges[3].pathState)
    }

    @Test
    fun dailyMissionsRotateAcrossDatesAwardPassXpAndMaterialsAndUnlockBonusCrate() {
        val dayOne = DailyMissionCatalog.missionsForDate("2026-11-21")
        val dayTwo = DailyMissionCatalog.missionsForDate("2026-11-22")

        assertEquals(4, dayOne.size)
        assertEquals(4, dayTwo.size)
        assertTrue(dayOne.map { it.id } != dayTwo.map { it.id })
        // Every rotating mission rewards Battle Pass XP and Upgrade Materials (Cores & Alloys)
        assertTrue(dayOne.all { it.passXpReward > 0 && it.upgradeCoresReward > 0 && it.zordAlloysReward > 0 })

        // Progress from a previous day automatically resets to 0 on a new UTC day
        val staleProfile = PlayerProfile(
            userId = "u1",
            dailyResetKey = "2026-11-20",
            dailyProgress = mapOf(DailyMissionCategory.CAMPAIGN_WIN.progressKey to 5L),
            claimedDailyMissionIds = dayOne.map { it.id },
        )
        val resetStatuses = DailyMissionCatalog.evaluateDailyMissions(staleProfile, dateKey = "2026-11-21")
        assertTrue(resetStatuses.all { it.currentCount == 0 && !it.isClaimed && !it.isClaimable })

        // Same-day progress marks missions claimable and unlocks the Daily Bonus Crate at 3 claims
        val activeProfile = PlayerProfile(
            userId = "u1",
            dailyResetKey = "2026-11-21",
            dailyProgress = mapOf(
                dayOne[0].category.progressKey to dayOne[0].targetCount.toLong(),
                dayOne[1].category.progressKey to dayOne[1].targetCount.toLong(),
                dayOne[2].category.progressKey to dayOne[2].targetCount.toLong(),
                dayOne[3].category.progressKey to dayOne[3].targetCount.toLong(),
            ),
            claimedDailyMissionIds = listOf(dayOne[0].id, dayOne[1].id, dayOne[2].id),
        )
        val activeStatuses = DailyMissionCatalog.evaluateDailyMissions(activeProfile, dateKey = "2026-11-21")
        assertTrue(activeStatuses[0].isClaimed)
        assertFalse(activeStatuses[0].isClaimable)
        assertTrue(activeStatuses[3].isCompleted)
        assertTrue(activeStatuses[3].isClaimable)

        val bonusStatus = DailyMissionCatalog.evaluateBonusCrate(activeProfile, dateKey = "2026-11-21")
        assertEquals(3, bonusStatus.claimedMissionsCount)
        assertTrue(bonusStatus.isUnlocked)
        assertTrue(bonusStatus.isClaimable)
        assertTrue(bonusStatus.crate.passXpReward > 0 && bonusStatus.crate.upgradeCoresReward > 0 && bonusStatus.crate.zordAlloysReward > 0)
    }

    @Test
    fun seasonalEventPassProgressSnapshotTracksCurrentLevelRemainingXpAndMilestones() {
        // Mid-season state: 535 XP -> Level 5, 65 XP remaining to Tier 6, Tier 5 Dragon Shield claimable, Tier 15 next spotlight milestone
        val midProfile = PlayerProfile(
            userId = "u1",
            passXp = 535L,
            claimedPassTiers = listOf("F_1", "F_2", "F_3", "F_4"),
        )
        val mid = BattlePassCatalog.computeProgressSnapshot(midProfile)
        assertEquals(5, mid.currentLevel)
        assertEquals(6, mid.nextTierLevel)
        assertEquals(35, mid.xpIntoCurrentTier)
        assertEquals(65, mid.remainingXpForNextTier)
        assertEquals(0.35f, mid.tierProgressFraction, 0.001f)
        assertEquals(6, mid.nextTierReward?.rank)
        assertEquals(6, mid.milestoneMarkers.size)

        val tier5Marker = mid.milestoneMarkers.first { it.rankDef.rank == 5 }
        assertTrue(tier5Marker.isUnlocked)
        assertTrue(tier5Marker.isClaimable)
        assertFalse(tier5Marker.isClaimed)

        val tier15Marker = mid.milestoneMarkers.first { it.rankDef.rank == 15 }
        assertTrue(tier15Marker.isNextMilestone)
        assertEquals(965, tier15Marker.remainingXp)
        assertEquals(15, mid.nextMajorMilestone?.rankDef?.rank)

        // Exact tier boundary: 200 XP -> Level 2, 100 XP needed for Tier 3
        val boundary = BattlePassCatalog.computeProgressSnapshot(PlayerProfile(userId = "u1", passXp = 200L))
        assertEquals(2, boundary.currentLevel)
        assertEquals(3, boundary.nextTierLevel)
        assertEquals(0, boundary.xpIntoCurrentTier)
        assertEquals(100, boundary.remainingXpForNextTier)

        // Prestige overflow: 20140 XP -> Level 201 (Base 200 + 1 Prestige), 60 XP to Prestige 202
        val prestige = BattlePassCatalog.computeProgressSnapshot(PlayerProfile(userId = "u1", passXp = 20_140L))
        assertTrue(prestige.isPrestigeActive)
        assertEquals(200, prestige.baseRank)
        assertEquals(1, prestige.prestigeRanks)
        assertEquals(201, prestige.currentLevel)
        assertEquals(202, prestige.nextTierLevel)
        assertEquals(60, prestige.remainingXpForNextTier)
        assertEquals(null, prestige.nextMajorMilestone)
    }

    @Test
    fun retroAbilityIconHelperMapsCatalogAndDynamicAbilityNames() {
        // Every Ranger, Combo, and Zord ability in GameCatalog resolves to a valid retro drawable icon
        val allCatalogNames = buildList {
            GameCatalog.rangers.forEach { r ->
                add(r.physical.name)
                add(r.melee.name)
                add(r.special.name)
            }
            GameCatalog.comboAttacks.forEach { add(it.name) }
            add(GameCatalog.fallbackCombo.name)
            GameCatalog.zords.forEach { z ->
                add(z.physicalStrike.name)
                add(z.beamCannon.name)
                add(z.finisher.name)
            }
        }
        assertTrue(allCatalogNames.size >= 50)
        allCatalogNames.forEach { abilityName ->
            val spec = resolveRetroAbilityIcon(abilityName)
            assertTrue("Expected valid drawable for $abilityName", spec.drawableRes != 0)
            assertTrue(spec.contentDescription.contains(abilityName))
        }

        // Exact signature mappings
        assertEquals(RetroAbilityIconKind.BLASTER, resolveRetroAbilityIcon("Blade Blaster Shot").kind)
        assertEquals(RetroAbilityIconKind.POWER_SWORD, resolveRetroAbilityIcon("Tyranno Power Slash").kind)
        assertEquals(RetroAbilityIconKind.DRAGON_DAGGER, resolveRetroAbilityIcon("Dragon Dagger Melody").kind)
        assertEquals(RetroAbilityIconKind.SCANNER_LOCK, resolveRetroAbilityIcon("Judgment Scanner Containment").kind)
        assertEquals(RetroAbilityIconKind.SHIELD_CREST, resolveRetroAbilityIcon("Mastodon Shield Bash").kind)
        assertEquals(RetroAbilityIconKind.DRILL_MISSILE, resolveRetroAbilityIcon("Finger Missile Salvo").kind)
        assertEquals(RetroAbilityIconKind.SOLAR_RUNE, resolveRetroAbilityIcon("Astral Dawn Sanctuary").kind)

        // Dynamic keyword inference for custom/unregistered ability names
        assertEquals(RetroAbilityIconKind.BLASTER, resolveRetroAbilityIcon("Hyper Plasma Laser").kind)
        assertEquals(RetroAbilityIconKind.DRAGON_DAGGER, resolveRetroAbilityIcon("Zeo Dragon Fang").kind)
        assertEquals(RetroAbilityIconKind.LIGHTNING, resolveRetroAbilityIcon("Mega Thunder Surge").kind)
        assertEquals(RetroAbilityIconKind.FIRESTORM, resolveRetroAbilityIcon("Magma Meteor Burst").kind)
    }

    @Test
    fun inSpaceSilverSpecialCampaignHasThreeStagesStarChestsAndUnlocksSpaceSilverWhilePreservingSpaceBlue() {
        // In Space Blue remains preserved in the roster
        val spaceBlue = GameCatalog.getRanger("in_space_blue")
        assertNotNull(spaceBlue)
        assertEquals(RangerSeason.IN_SPACE, spaceBlue!!.season)
        assertEquals("Astro Blaster Bolt", spaceBlue.physical.name)
        assertEquals("Astro Axe Cyclone", spaceBlue.melee.name)
        assertEquals("Astro Axe Overdrive", spaceBlue.special.name)
        assertEquals(RetroAbilityIconKind.BLASTER, resolveRetroAbilityIcon(spaceBlue.physical.name).kind)
        assertEquals(RetroAbilityIconKind.POWER_SWORD, resolveRetroAbilityIcon(spaceBlue.melee.name).kind)
        assertEquals(RetroAbilityIconKind.LIGHTNING, resolveRetroAbilityIcon(spaceBlue.special.name).kind)

        // In Space Silver is the featured In Space Character Event campaign with custom banner and Base Unlock spec
        val spaceSilver = GameCatalog.getRanger(SpecialCampaignCatalog.FEATURED_RANGER_ID)
        assertNotNull(spaceSilver)
        assertEquals("in_space_silver", spaceSilver!!.id)
        assertEquals(RangerSeason.IN_SPACE, spaceSilver.season)

        val eventDef = SpecialCampaignCatalog.inSpaceSilverEvent
        assertTrue(eventDef in SpecialCampaignCatalog.eventCampaigns)
        assertEquals(R.drawable.img_event_banner_in_space_silver, eventDef.bannerRes)
        assertEquals(BaseCharacterUnlockSpec(level = 1L, stars = 1L, startingShards = 0L), eventDef.baseUnlockSpec)
        assertEquals(eventDef, SpecialCampaignCatalog.findEventByFinalMissionId(SpecialCampaignCatalog.FINAL_UNLOCK_MISSION_ID))
        assertTrue(SpecialCampaignCatalog.FEATURED_RANGER_ID in SpecialCampaignCatalog.eventRangerIds)
        assertFalse("in_space_blue" in SpecialCampaignCatalog.eventRangerIds)

        val campaign = eventDef.chapter
        assertEquals(3, campaign.missions.size)
        assertEquals(3, campaign.starChests.size)
        assertEquals(5, campaign.starsPerStage)
        assertEquals(15, campaign.maxStars)
        assertEquals(SpecialCampaignCatalog.FINAL_UNLOCK_MISSION_ID, campaign.missions.last().id)
        assertTrue(campaign.missions.last().hasBoss)
        assertNotNull(campaign.missions.last().giantBoss)

        // CampaignCatalog lookup bridges Event Campaign missions, chapter, and chests cleanly
        // Stage & chest rewards carry 0 pre-unlock shards so campaigns conclude in a clean base-character unlock
        assertNotNull(CampaignCatalog.findChapterById(SpecialCampaignCatalog.CAMPAIGN_ID))
        campaign.missions.forEach { mission ->
            assertNotNull(CampaignCatalog.findMissionById(mission.id))
            assertEquals("", mission.rewardShardTargetId)
            assertEquals(0, mission.rewardShardAmount)
            assertEquals(0, mission.firstThreeStarShards)
        }
        campaign.starChests.forEach { chest ->
            assertNotNull(CampaignCatalog.findChestById(chest.id))
            assertEquals("", chest.shardTargetId)
            assertEquals(0, chest.shardAmount)
        }

        // Sequential stage unlock progression without requiring Main Campaign Chapters 1-4
        val m1 = campaign.missions[0]
        val m2 = campaign.missions[1]
        val m3 = campaign.missions[2]
        assertTrue(SpecialCampaignCatalog.isStageUnlocked(m1, emptyMap()))
        assertFalse(SpecialCampaignCatalog.isStageUnlocked(m2, emptyMap()))
        assertFalse(SpecialCampaignCatalog.isStageUnlocked(m3, emptyMap()))
        assertFalse(SpecialCampaignCatalog.isFinalBossCleared(emptyMap()))

        val afterM1 = mapOf(m1.id to 3L)
        assertTrue(SpecialCampaignCatalog.isStageUnlocked(m2, afterM1))
        assertFalse(SpecialCampaignCatalog.isStageUnlocked(m3, afterM1))
        assertEquals(3, SpecialCampaignCatalog.earnedStars(afterM1))
        assertTrue(SpecialCampaignCatalog.isChestClaimable(campaign.starChests[0], afterM1, emptyList()))
        assertFalse(SpecialCampaignCatalog.isChestClaimable(campaign.starChests[0], afterM1, listOf(campaign.starChests[0].id)))

        val afterAll = mapOf(m1.id to 3L, m2.id to 3L, m3.id to 3L)
        assertTrue(SpecialCampaignCatalog.isStageUnlocked(m3, afterAll))
        assertTrue(SpecialCampaignCatalog.isFinalBossCleared(afterAll))
        assertEquals(9, SpecialCampaignCatalog.earnedStars(afterAll))
        assertEquals(3, SpecialCampaignCatalog.completedStageCount(afterAll))
        assertTrue(SpecialCampaignCatalog.isChestClaimable(campaign.starChests[2], afterAll, emptyList()))
    }

    @Test
    fun offlineGameRepositoryPersistsProgressionBattlesSpecialUnlockAndPassWithoutFirebase() = runTest {
        val storage = InMemoryOfflineStorage()
        val repo = OfflineGameRepository(storage)
        assertTrue(repo.isOfflineMode)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        val initialProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()
        val initialRangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val initialZords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val holoOpponents = repo.observePvpProfiles().first()

        assertNotNull(initialProfile)
        assertEquals(2, initialProfile!!.squadIds.size)
        assertFalse(SpecialCampaignCatalog.FEATURED_RANGER_ID in initialProfile.squadIds)
        assertEquals(GameCatalog.rangers.size, initialRangers.size)
        assertEquals(GameCatalog.zords.size, initialZords.size)
        assertTrue(holoOpponents.size >= 4)

        // Clear Event Campaign SP-3 at 3★ -> unlocks Base In Space Blue strictly without upgrades (Lv.1, 1★, P0, 0 shards)
        val battleResult = repo.recordBattleRewards(
            profile = initialProfile,
            coinsDelta = 500,
            crystalsDelta = 65,
            keysDelta = 2,
            passXpDelta = 150,
            alloysDelta = 4,
            coresDelta = 2,
            playerXpDelta = 120,
            shardTargetId = "",
            shardAmount = 0,
            isZordShard = false,
            isMissionVictory = true,
            missionId = SpecialCampaignCatalog.FINAL_UNLOCK_MISSION_ID,
            starsEarned = 3,
        )
        assertTrue(battleResult.isSuccess)
        assertTrue(battleResult.getOrNull()?.contains("BASE RANGER UNLOCKED") == true)

        // Record Holo-Sim PvP Arena win offline
        val afterBattleProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(
            repo.recordPvpResult(
                profile = afterBattleProfile,
                opponentName = holoOpponents.first().callsign,
                opponentRating = holoOpponents.first().pvpRating,
                victory = true,
                zordUsedId = afterBattleProfile.activeZordId,
            ).isSuccess,
        )

        // Claim Free Battle Pass Rank 1 offline (initial 100 XP + 150 XP + 80 XP = 330 XP)
        val afterPvpProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(repo.claimFreePassRank(afterPvpProfile, 1).isSuccess)

        // Live Clans properly require sign-in when offline
        assertTrue(repo.createClan(afterPvpProfile, "Offline Squad", "OFF").isFailure)

        // Simulate full app restart offline with a fresh repository instance reading the same storage
        val restartedRepo = OfflineGameRepository(storage)
        assertTrue(restartedRepo.ensurePlayerInitialized().isSuccess)
        val restoredProfile = restartedRepo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val restoredRangers = restartedRepo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val restoredLogs = restartedRepo.observePvpLogs(OfflineGameRepository.OFFLINE_USER_ID).first()

        assertEquals(3L, restoredProfile.missionStars[SpecialCampaignCatalog.FINAL_UNLOCK_MISSION_ID])
        assertTrue("F_1" in restoredProfile.claimedPassTiers)
        assertEquals(1L, restoredProfile.pvpWins)
        assertEquals(1, restoredLogs.size)

        val restoredSpaceBlue = restoredRangers.find { it.rangerId == SpecialCampaignCatalog.FEATURED_RANGER_ID }
        assertNotNull(restoredSpaceBlue)
        assertTrue(restoredSpaceBlue!!.unlocked)
        assertEquals(1L, restoredSpaceBlue.level)
        assertEquals(1L, restoredSpaceBlue.stars)
        assertEquals(0L, restoredSpaceBlue.prestigeLevel)
        assertEquals(0L, restoredSpaceBlue.shards)

        // Verify replaying SP-3 after player invests upgrades preserves their upgrades instead of resetting to base
        assertTrue(restartedRepo.trainRangerLevel(restoredProfile, restoredSpaceBlue).isSuccess)
        val upgradedSpaceBlue = restartedRepo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.rangerId == SpecialCampaignCatalog.FEATURED_RANGER_ID }
        assertEquals(2L, upgradedSpaceBlue.level)

        val profileAfterUpgrade = restartedRepo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(
            restartedRepo.recordBattleRewards(
                profile = profileAfterUpgrade,
                coinsDelta = 500,
                crystalsDelta = 65,
                keysDelta = 2,
                passXpDelta = 150,
                alloysDelta = 4,
                coresDelta = 2,
                playerXpDelta = 120,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                missionId = SpecialCampaignCatalog.FINAL_UNLOCK_MISSION_ID,
                starsEarned = 3,
            ).isSuccess,
        )
        val postReplaySpaceBlue = restartedRepo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.rangerId == SpecialCampaignCatalog.FEATURED_RANGER_ID }
        assertEquals(2L, postReplaySpaceBlue.level)
    }

    @Test
    fun allRangersResolveToDistinctPortraitResourcesAndNoActiveMissionsRequirePvp() {
        GameCatalog.rangers.forEach { ranger ->
            val resId = rangerPortraitRes(ranger.id)
            assertTrue("Portrait fallback resource for ${ranger.id} must be valid", resId != 0)
        }
        val uniqueHd2dHelmets = GameCatalog.rangers.map { Hd2dRangerRegistry.resolve(it.id, it).helmetStyle }.toSet()
        assertEquals(
            "Every Ranger should map to a distinct HD-2D Helmet graphic",
            GameCatalog.rangers.size,
            uniqueHd2dHelmets.size,
        )

        val rotatingMissions = (1..7).flatMap { day ->
            DailyMissionCatalog.missionsForDate("2026-11-0$day")
        }
        assertTrue(
            "Daily missions should not require PvP while PvP is removed",
            rotatingMissions.none { it.category == DailyMissionCategory.PVP_MATCH },
        )
        assertTrue(
            "Battle Pass acts should not reference PvP",
            BattlePassCatalog.acts.none {
                it.title.contains("pvp", ignoreCase = true) ||
                    it.title.contains("arena", ignoreCase = true) ||
                    it.description.contains("pvp", ignoreCase = true)
            },
        )
    }

    @Test
    fun spriteArchetypesAndEnemyTurnSpotlightMapAccurately() {
        val ranger = CombatUnit("mmpr_red", "Red Tyranno", isAlly = true, isZord = false, isGiant = false, hp = 900, maxHp = 900, ep = 20, maxEp = 100, atk = 150, def = 80, spd = 104, primaryColor = Color.Red, accentColor = Color.White)
        val megazord = ranger.copy(id = "zord_dino_megazord", name = "Dino Megazord", isZord = true)
        val minion = ranger.copy(id = "putty", name = "Putty", isAlly = false, enemyTier = OpponentTier.MINOR)
        val general = ranger.copy(id = "goldar", name = "Goldar", isAlly = false, enemyTier = OpponentTier.MAJOR)
        val boss = ranger.copy(id = "zedd", name = "Lord Zedd", isAlly = false, enemyTier = OpponentTier.BOSS)
        val kaiju = ranger.copy(id = "giant_goldar", name = "Giant Goldar", isAlly = false, isGiant = true, enemyTier = OpponentTier.GIANT_BOSS)

        assertEquals(CombatSpriteArchetype.RANGER, resolveSpriteArchetype(ranger))
        assertEquals(CombatSpriteArchetype.ALLY_MEGAZORD, resolveSpriteArchetype(megazord))
        assertEquals(CombatSpriteArchetype.ENEMY_MINION, resolveSpriteArchetype(minion))
        assertEquals(CombatSpriteArchetype.ENEMY_GENERAL, resolveSpriteArchetype(general))
        assertEquals(CombatSpriteArchetype.ENEMY_BOSS, resolveSpriteArchetype(boss))
        assertEquals(CombatSpriteArchetype.ENEMY_GIANT_KAIJU, resolveSpriteArchetype(kaiju))

        val vm = CombatViewModel()
        val mission = CampaignCatalog.chapters.first().missions.first().toMissionDef()
        val profile = PlayerProfile(squadIds = listOf("mmpr_red", "mmpr_green"))
        vm.startMissionBattle(mission, profile, emptyList(), emptyList())
        val state = vm.battleState.value!!
        val secondEnemy = state.enemies.last()
        val enemyTurnWithVfx = state.copy(
            isPlayerTurn = false,
            activeVfx = CombatVfxState(
                id = 42L,
                kind = VfxKind.ENEMY_STRIKE,
                attackerId = secondEnemy.id,
                targetIds = listOf("mmpr_red"),
                primaryColor = secondEnemy.primaryColor,
                secondaryColor = Color.White,
            ),
        )
        val queue = vm.computeTurnOrderQueue(enemyTurnWithVfx)
        assertTrue(queue.first().isActingNow)
        assertEquals(secondEnemy.id, queue.first().unitId)
    }

    @Test
    fun hd2dRegistryCoversAllCurrentRangersAndAutoDerivesFutureRangers() {
        val currentSpecs = GameCatalog.rangers.map { ranger ->
            Hd2dRangerRegistry.resolve(ranger.id, ranger)
        }
        assertEquals(GameCatalog.rangers.size, currentSpecs.size)
        assertEquals(
            "Every current Ranger should have a unique HD-2D helmet style",
            GameCatalog.rangers.size,
            currentSpecs.map { it.helmetStyle }.toSet().size,
        )
        assertEquals(
            "Every current Ranger should have a unique HD-2D weapon style",
            GameCatalog.rangers.size,
            currentSpecs.map { it.weaponStyle }.toSet().size,
        )

        // Verify any future Ranger added later automatically derives season-accurate HD-2D styling
        val template = GameCatalog.rangers.first()
        val futureSpaceRed = template.copy(
            id = "in_space_red_future",
            name = "Red Space",
            season = RangerSeason.IN_SPACE,
            color = Color(0xFFD50000),
        )
        val futureSpec = Hd2dRangerRegistry.resolve(futureSpaceRed.id, futureSpaceRed)
        assertEquals(Hd2dHelmetStyle.ASTRO_SPACE, futureSpec.helmetStyle)
        assertEquals(Hd2dChestStyle.IN_SPACE_STRIPES, futureSpec.chestStyle)
        assertEquals(Color(0xFFD50000), futureSpec.palette.base)
    }

    @Test
    fun tactical6v6GridFormationRangesAndMultiHitSplitsWorkAccurately() {
        // Formation normalization supports up to 6 unique Rangers across slots 0..5
        val sixRangers = listOf("mmpr_red", "mmpr_green", "dino_red", "dino_black", "spd_red", "mmpr_ninjor")
        val formation = TacticalGridEngine.normalizeFormation(
            squadIds = sixRangers,
            savedFormation = mapOf("mmpr_ninjor" to 0, "mmpr_red" to 1, "dino_black" to 5),
        )
        assertEquals(6, formation.size)
        assertEquals(0, formation["mmpr_ninjor"])
        assertEquals(1, formation["mmpr_red"])
        assertEquals(5, formation["dino_black"])
        assertEquals(6, formation.values.toSet().size)

        // 6 enemy slots: 0,1,2 Frontline; 3,4,5 Backline
        val fullEnemyGrid = (0..5).map { GridUnitSlotInfo(index = it, gridSlot = it, isAlive = true) }
        assertEquals(listOf(0, 1, 2), TacticalGridEngine.validTargetIndices(MoveRange.MELEE_FRONT, fullEnemyGrid))
        assertEquals(listOf(0, 1, 2, 3, 4, 5), TacticalGridEngine.validTargetIndices(MoveRange.RANGED_ANY, fullEnemyGrid))

        // Melee Pierce hits Front + Back in the same lane (e.g. slot 0 -> 0 and 3)
        assertEquals(listOf(0, 3), TacticalGridEngine.affectedTargetIndices(MoveRange.MELEE_PIERCE, 0, fullEnemyGrid))
        // Ranged Column sweeps the entire selected column (Backline -> 3,4,5)
        assertEquals(listOf(3, 4, 5), TacticalGridEngine.affectedTargetIndices(MoveRange.RANGED_COLUMN, 4, fullEnemyGrid))
        // All Enemies hits all 6 living enemies
        assertEquals(listOf(0, 1, 2, 3, 4, 5), TacticalGridEngine.affectedTargetIndices(MoveRange.ALL_ENEMIES, 1, fullEnemyGrid))

        // Once Frontline (0,1,2) is defeated, Melee can directly strike Backline (3,4,5)
        val brokenFrontGrid = fullEnemyGrid.map { if (it.gridSlot in 0..2) it.copy(isAlive = false) else it }
        assertEquals(listOf(3, 4, 5), TacticalGridEngine.validTargetIndices(MoveRange.MELEE_FRONT, brokenFrontGrid))

        // Multi-hit splits sum exactly to totalDamage
        val hits4 = TacticalGridEngine.splitMultiHitDamage(250, 4)
        assertEquals(4, hits4.size)
        assertEquals(250, hits4.sum())
        assertTrue(hits4.last() >= hits4.first())
    }

    @Test
    fun ninjorCharacterKitHd2dStyleAndEventCampaignBaseUnlockWork() = runTest {
        val ninjor = GameCatalog.getRanger(SpecialCampaignCatalog.NINJOR_RANGER_ID)
        assertNotNull(ninjor)
        assertEquals(3, ninjor!!.moves.size)
        assertTrue(ninjor.moves[2].isGridPower)
        assertTrue(ninjor.moves.any { it.hitCount >= 3 })
        assertTrue(ninjor.moves.any { it.statusEffect != null })

        val ninjorCombo = GameCatalog.comboAttacks.firstOrNull { it.rangerAId == ninjor.id || it.rangerBId == ninjor.id }
        assertNotNull(ninjorCombo)
        assertEquals(MoveStyle.RANGED, ninjorCombo!!.style)
        assertTrue(ninjorCombo.hitCount >= 3)

        val ninjorSpec = Hd2dRangerRegistry.resolve(ninjor.id, ninjor)
        assertEquals(Hd2dHelmetStyle.NINJOR_TEMPLE, ninjorSpec.helmetStyle)
        assertEquals(Hd2dChestStyle.NINJOR_ARMOR, ninjorSpec.chestStyle)

        val ninjorEvent = SpecialCampaignCatalog.ninjorEvent
        assertTrue(ninjorEvent in SpecialCampaignCatalog.eventCampaigns)
        assertEquals(R.drawable.img_event_banner_ninjor, ninjorEvent.bannerRes)
        assertEquals(3, ninjorEvent.chapter.missions.size)

        // Clearing Ninjor's final event stage unlocks strict Base Character (Lv.1 • 1★ • P0 • 0 shards)
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val res = repo.recordBattleRewards(
            profile = profile,
            coinsDelta = 520,
            crystalsDelta = 70,
            keysDelta = 2,
            passXpDelta = 160,
            alloysDelta = 4,
            coresDelta = 2,
            playerXpDelta = 125,
            shardTargetId = "",
            shardAmount = 0,
            isZordShard = false,
            isMissionVictory = true,
            missionId = SpecialCampaignCatalog.NINJOR_FINAL_MISSION_ID,
            starsEarned = 3,
        )
        assertTrue(res.isSuccess)
        val ownedNinjor = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.rangerId == SpecialCampaignCatalog.NINJOR_RANGER_ID }
        assertTrue(ownedNinjor.unlocked)
        assertEquals(1L, ownedNinjor.level)
        assertEquals(1L, ownedNinjor.stars)
        assertEquals(0L, ownedNinjor.prestigeLevel)
        assertEquals(0L, ownedNinjor.shards)
    }

    @Test
    fun individualMoveRankingAndColorCrystalTrialsPersistInOfflineRepository() = runTest {
        // 6 Colors x 4 Tiers (Small, Medium, Large, Super Charged) = 24 earmarked trials
        assertEquals(24, ColorCrystalTrialCatalog.allTrials.size)
        GemColor.entries.forEach { color ->
            val trials = ColorCrystalTrialCatalog.trialsForColor(color)
            assertEquals(4, trials.size)
            assertEquals(GemTier.entries.toSet(), trials.map { it.tier }.toSet())
        }

        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        var currentProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val starterOwned = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.unlocked }
        val starterDef = GameCatalog.getRanger(starterOwned.rangerId)!!
        val gemColor = starterDef.gemColor
        var initialSmallGems = MoveProgressionCatalog.gemCount(currentProfile, gemColor, GemTier.SMALL)
        if (initialSmallGems < 4L) {
            val smallTrial = ColorCrystalTrialCatalog.trialsForColor(gemColor).first { it.tier == GemTier.SMALL }
            assertTrue(
                repo.recordBattleRewards(
                    profile = currentProfile,
                    coinsDelta = smallTrial.missionDef.rewardCoins,
                    crystalsDelta = smallTrial.missionDef.rewardCrystals,
                    keysDelta = 0,
                    passXpDelta = 0,
                    alloysDelta = 0,
                    coresDelta = 0,
                    playerXpDelta = 0,
                    shardTargetId = "",
                    shardAmount = 0,
                    isZordShard = false,
                    isMissionVictory = false,
                    gemColor = smallTrial.color,
                    gemTier = smallTrial.tier,
                    gemAmount = smallTrial.primaryGemAmount,
                    bonusLowerTierGemAmount = smallTrial.bonusLowerTierAmount,
                ).isSuccess,
            )
            currentProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
            initialSmallGems = MoveProgressionCatalog.gemCount(currentProfile, gemColor, GemTier.SMALL)
        }
        assertTrue(initialSmallGems >= 4L)

        // Rank Up Move 0 (1 -> 2) succeeds
        val upgrade0 = repo.upgradeRangerMove(currentProfile, starterOwned, moveSlot = 0)
        assertTrue(upgrade0.isSuccess)
        val updatedProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val updatedStarter = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.rangerId == starterOwned.rangerId }
        assertEquals(2, MoveProgressionCatalog.moveRank(updatedStarter, 0))
        assertEquals(initialSmallGems - 2L, MoveProgressionCatalog.gemCount(updatedProfile, gemColor, GemTier.SMALL))

        // In the 3-core-move kit, Grid Power (slot 2) is unlocked at 1★ and upgradeable, while slot 3 is rejected
        val gridPowerUpgrade = repo.upgradeRangerMove(updatedProfile, updatedStarter, moveSlot = 2)
        assertTrue(gridPowerUpgrade.isSuccess)
        val invalidSlotUpgrade = repo.upgradeRangerMove(updatedProfile, updatedStarter, moveSlot = 3)
        assertTrue(invalidSlotUpgrade.isFailure)

        // Clearing matching Medium Crystal Trial awards 3 Medium + 2 Small bonus crystals
        val medTrial = ColorCrystalTrialCatalog.trialsForColor(gemColor).first { it.tier == GemTier.MEDIUM }
        val trialRes = repo.recordBattleRewards(
            profile = updatedProfile,
            coinsDelta = medTrial.missionDef.rewardCoins,
            crystalsDelta = medTrial.missionDef.rewardCrystals,
            keysDelta = 0,
            passXpDelta = medTrial.missionDef.rewardPassXp,
            alloysDelta = 0,
            coresDelta = 0,
            playerXpDelta = 60,
            shardTargetId = "",
            shardAmount = 0,
            isZordShard = false,
            isMissionVictory = false,
            gemColor = medTrial.color,
            gemTier = medTrial.tier,
            gemAmount = medTrial.primaryGemAmount,
            bonusLowerTierGemAmount = medTrial.bonusLowerTierAmount,
        )
        assertTrue(trialRes.isSuccess)
        val afterTrialProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(3L, MoveProgressionCatalog.gemCount(afterTrialProfile, gemColor, GemTier.MEDIUM))
        // Spent 2 Small on slot 0 + 2 Small on slot 2 Grid Power, gained +2 bonus Small from Medium Trial => initial - 2
        assertEquals(initialSmallGems - 2L, MoveProgressionCatalog.gemCount(afterTrialProfile, gemColor, GemTier.SMALL))

        // Now Rank Up Move 0 again (2 -> 3) using the 3 Medium Crystals earned from the trial
        val upgradeToRank3 = repo.upgradeRangerMove(afterTrialProfile, updatedStarter, moveSlot = 0)
        assertTrue(upgradeToRank3.isSuccess)
        val rank3Starter = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.rangerId == starterOwned.rangerId }
        assertEquals(3, MoveProgressionCatalog.moveRank(rank3Starter, 0))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun combatViewModelDeploysSixRangersAndExecutesMultiHitMoveWithRanks() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            val vm = CombatViewModel()
            val sixSquad = listOf("mmpr_red", "mmpr_green", "dino_red", "dino_black", "spd_red", "mmpr_ninjor")
            val owned = sixSquad.map { id ->
                OwnedRanger(
                    rangerId = id,
                    unlocked = true,
                    level = 5L,
                    stars = 3L,
                    prestigeLevel = 1L,
                    moveRanks = mapOf("0" to 3L, "1" to 2L),
                )
            }
            val profile = PlayerProfile(
                userId = "u1",
                squadIds = sixSquad,
                squadFormation = mapOf(
                    "mmpr_red" to 0,
                    "mmpr_ninjor" to 1,
                    "mmpr_green" to 2,
                    "dino_red" to 3,
                    "dino_black" to 4,
                    "spd_red" to 5,
                ),
            )
            val trial6Enemy = ColorCrystalTrialCatalog.trialsForColor(GemColor.RED)
                .first { it.tier == GemTier.SUPER_CHARGED }.missionDef
            vm.startMissionBattle(trial6Enemy, profile, owned, emptyList())

            val battle = vm.battleState.value!!
            assertEquals(6, battle.allies.size)
            assertEquals(6, battle.enemies.size)
            assertEquals(0, battle.allies.first { it.id == "mmpr_red" }.gridSlot)
            assertEquals(1, battle.allies.first { it.id == "mmpr_ninjor" }.gridSlot)
            assertEquals(3, battle.allies.first { it.id == "mmpr_red" }.moveRanks[0])

            // Execute Move 0 for acting Ranger (slot 0 multi-hit or standard strike)
            vm.performRangerMove(0)
            dispatcher.scheduler.runCurrent()
            val afterAction = vm.battleState.value!!
            assertTrue(afterAction.isAnimating)
            assertNotNull(afterAction.activeVfx)
            assertTrue(afterAction.activeVfx!!.perHitDamages.isNotEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun tieredSeasonCombosTeamPassivesAndZordSynergyEvaluateAccurately() {
        // Every season has distinct Duo, Trio, Quad, and Full-Team combo definitions
        RangerSeason.entries.forEach { season ->
            val names = ComboTier.entries.map { TeamSynergyEngine.seasonComboFor(season, it).name }.toSet()
            assertEquals("Expected 4 unique combo tiers for $season", 4, names.size)
        }

        // Same-Season scaling: 2 -> DUO, 3 -> TRIO, 4 -> QUAD
        val duo = TeamSynergyEngine.evaluateSquad(listOf("mmpr_red", "mmpr_green"))
        assertEquals(ComboTier.DUO, duo.primaryComboTier)
        assertTrue(duo.activePassives.any { !it.isColorSynergy })

        val trio = TeamSynergyEngine.evaluateSquad(listOf("mmpr_red", "mmpr_green", "mmpr_blue"))
        assertEquals(ComboTier.TRIO, trio.primaryComboTier)
        assertTrue(trio.totalAtkBonusPct > duo.totalAtkBonusPct)

        val quad = TeamSynergyEngine.evaluateSquad(listOf("mmpr_red", "mmpr_green", "mmpr_blue", "mmpr_ninjor"))
        assertEquals(ComboTier.QUAD, quad.primaryComboTier)
        assertTrue(quad.totalHpBonusPct > trio.totalHpBonusPct)

        // Same-Color Combination Passive: 3 Red Rangers across seasons triggers Red Color Passive
        val redSquad = TeamSynergyEngine.evaluateSquad(listOf("mmpr_red", "dino_red", "spd_red"))
        assertTrue(redSquad.activePassives.any { it.isColorSynergy })
        assertTrue(redSquad.totalAtkBonusPct > 0f)

        // Zord Stat Breakdown & Assigned Pilot + Team Passives
        val dinoZord = GameCatalog.getZord("zord_dino_megazord")!!
        val baseStats = ZordSynergyCatalog.computeStats(dinoZord, OwnedZord(zordId = dinoZord.id, unlocked = true, level = 3L), passive = null)
        val pilotPassive = ZordSynergyCatalog.evaluatePassive(dinoZord, listOf("mmpr_red", "mmpr_green", "mmpr_blue"))
        assertTrue(pilotPassive.isPilotBonusActive)
        assertTrue(pilotPassive.isTeamBonusActive)
        assertTrue(pilotPassive.bonusChargePerTurn > 0)
        val boostedStats = ZordSynergyCatalog.computeStats(dinoZord, OwnedZord(zordId = dinoZord.id, unlocked = true, level = 3L), passive = pilotPassive)
        assertTrue(boostedStats.hp > baseStats.hp)
        assertTrue(boostedStats.atk > baseStats.atk)
        assertTrue(boostedStats.power > baseStats.power)
    }

    @Test
    fun signatureWeaponsSeasonalPodsDailyCrystalLimitAndProfilePersistOffline() = runTest {
        // Every Ranger has a Signature Weapon with smooth Rank 1..5 stat scaling
        assertEquals(GameCatalog.rangers.size, SignatureWeaponCatalog.allWeapons.size)
        GameCatalog.rangers.forEach { ranger ->
            val wpn = SignatureWeaponCatalog.weaponFor(ranger.id)
            val r1 = SignatureWeaponCatalog.computeStats(wpn, 1)
            val r5 = SignatureWeaponCatalog.computeStats(wpn, 5)
            assertTrue(r5.atkBonus > r1.atkBonus)
            assertTrue(r5.hpBonus > r1.hpBonus)
            assertTrue(r5.powerContribution > r1.powerContribution)
        }

        // 13 Supply Pod definitions (6 enabled Color-Aligned active pods; 7 legacy season pods disabled)
        assertEquals(RangerSeason.entries.size, SeasonalPodCatalog.allPodDefinitions.size)
        assertEquals(6, SeasonalPodCatalog.pods.size)

        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        // 1. Forge Signature Weapon Rank 1 -> 2 using same-color Small Crystals & Power Coins
        val profile0 = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val starter = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first().first { it.unlocked }
        val forgeRes = repo.upgradeRangerWeapon(profile0, starter)
        assertTrue(forgeRes.isSuccess)
        val forgedStarter = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first().first { it.rangerId == starter.rangerId }
        assertEquals(2L, forgedStarter.weaponRank)

        // 2. Open a Seasonal Supply Pod -> strictly 3 rewards drawn from full seasonal pool
        val profile1 = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val rangers1 = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords1 = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val podOutcome = repo.openSeasonalSupplyPod(profile1, rangers1, zords1, RangerSeason.MMPR, useCrystals = false)
        assertTrue(podOutcome.isSuccess)
        val outcome = podOutcome.getOrNull()!!
        assertEquals(3, outcome.rewards.size)
        assertTrue(outcome.rewards.all { it.label.isNotBlank() && it.amountText.isNotBlank() && it.rarity.isNotBlank() })

        // 3. Enforce Daily Limit (3 runs/day per Color Crystal Trial) + UTC Rollover
        val redSmallTrial = ColorCrystalTrialCatalog.trialsForColor(GemColor.RED).first { it.tier == GemTier.SMALL }
        var curProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        repeat(ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL) { runIdx ->
            assertTrue(ColorCrystalTrialCatalog.canRunToday(curProfile, redSmallTrial.missionDef.id))
            val res = repo.recordBattleRewards(
                profile = curProfile,
                coinsDelta = 100,
                crystalsDelta = 5,
                keysDelta = 0,
                passXpDelta = 20,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 20,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                missionId = redSmallTrial.missionDef.id,
                gemColor = redSmallTrial.color,
                gemTier = redSmallTrial.tier,
                gemAmount = redSmallTrial.primaryGemAmount,
            )
            assertTrue("Run ${runIdx + 1} should succeed", res.isSuccess)
            curProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        }
        assertEquals(0, ColorCrystalTrialCatalog.runsRemainingToday(curProfile, redSmallTrial.missionDef.id))
        assertFalse(ColorCrystalTrialCatalog.canRunToday(curProfile, redSmallTrial.missionDef.id))
        // Next UTC day resets remaining runs back to 3
        assertEquals(
            ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL,
            ColorCrystalTrialCatalog.runsRemainingToday(curProfile, redSmallTrial.missionDef.id, todayKey = "2099-01-01"),
        )

        // 4. Profile Customization (Titles, Plates, Favorite Ranger) & Career Stats
        val statsBefore = ProfileCatalog.computeStats(curProfile, rangers1, zords1)
        assertTrue(statsBefore.battlesWon >= 3)
        assertTrue(ProfileCatalog.plates.first { it.id == "plate_tyranno_flame" }.isUnlocked(statsBefore))
        val customRes = repo.updateProfileCustomization(
            profile = curProfile,
            titleId = "title_rookie",
            plateId = "plate_tyranno_flame",
            favoriteRangerId = starter.rangerId,
        )
        assertTrue(customRes.isSuccess)
        val customized = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals("title_rookie", customized.equippedTitleId)
        assertEquals("plate_tyranno_flame", customized.equippedPlateId)
        assertEquals(starter.rangerId, customized.favoriteRangerId)
    }

    @Test
    fun supportMoveCategoryAllowsUnrestrictedTargetsAndAppliesRankUnlockedTeamAffixes() {
        // Every Ranger has 3 Core Moves (2 bespoke + 1 unique Grid Power); support-role Rangers carry Support moves
        GameCatalog.rangers.forEach { ranger ->
            assertEquals("Expected 3 core moves for ${ranger.id}", 3, ranger.moves.size)
            assertTrue("Expected slot 2 to be Grid Power for ${ranger.id}", ranger.moves[2].isGridPower)
        }
        val supportRangers = GameCatalog.rangers.filter { r -> r.moves.any { it.style == MoveStyle.SUPPORT } }
        assertTrue("Expected support-focused Rangers in roster", supportRangers.isNotEmpty())

        val mmprBlue = GameCatalog.getRanger("mmpr_blue")!!
        val blueSupport = mmprBlue.moves.first { it.style == MoveStyle.SUPPORT }
        // Non-team target is valid (no restriction), receives base move-rank potency without team affixes
        val offTeamBonus = SupportAffixEngine.evaluateSupportBonus(
            move = blueSupport,
            moveRank = 20,
            casterSeason = RangerSeason.MMPR,
            targetSeason = RangerSeason.SPD,
        )
        assertFalse(offTeamBonus.isTeamAligned)
        assertTrue(offTeamBonus.triggeredAffixes.isEmpty())
        assertEquals(MoveProgressionCatalog.rankMultiplier(20), offTeamBonus.totalPotencyMultiplier, 0.001f)

        // Team-aligned target receives rank-unlocked affixes when present
        val sameTeamBonus = SupportAffixEngine.evaluateSupportBonus(
            move = blueSupport,
            moveRank = 20,
            casterSeason = RangerSeason.MMPR,
            targetSeason = RangerSeason.MMPR,
        )
        assertTrue(sameTeamBonus.isTeamAligned)
        assertTrue(sameTeamBonus.totalPotencyMultiplier >= offTeamBonus.totalPotencyMultiplier)

        // Enemy season inference supports team-aligned debuff affixes without restricting non-aligned foes
        assertEquals(RangerSeason.MMPR, SupportAffixEngine.inferEnemySeason("mmpr_goldar", "Goldar"))
        assertEquals(RangerSeason.SPD, SupportAffixEngine.inferEnemySeason("spd_krybot", "Krybot Trooper"))
    }

    @Test
    fun signatureWeaponAndMoveMaxRank20AndRangerLevel100MasteryWork() {
        assertEquals(50, SignatureWeaponCatalog.MAX_WEAPON_RANK)
        assertEquals(20, MoveProgressionCatalog.MAX_MOVE_RANK)
        assertEquals(100, RangerMasteryCatalog.MAX_RANGER_LEVEL)
        assertEquals(listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100), RangerMasteryCatalog.levelMilestones.map { it.levelRequired })

        // Verify weapon costs exist for ranks 1..49 (terminating at 50) & move costs for ranks 1..19 (terminating at 20)
        for (rank in 1 until 50) {
            assertNotNull("Weapon cost missing at rank $rank", SignatureWeaponCatalog.costForNextRank(rank))
        }
        for (rank in 1 until 20) {
            assertNotNull("Move cost missing at rank $rank", MoveProgressionCatalog.costForNextRank(rank))
        }
        assertEquals(null, SignatureWeaponCatalog.costForNextRank(50))
        assertEquals(null, MoveProgressionCatalog.costForNextRank(20))
        assertTrue(MoveProgressionCatalog.rankMultiplier(20) > MoveProgressionCatalog.rankMultiplier(10))

        // Every Ranger has 2 unique identity abilities (Lv.50 & Lv.100) with distinct names across the roster
        val lv50Names = mutableSetOf<String>()
        val lv100Names = mutableSetOf<String>()
        GameCatalog.rangers.forEach { ranger ->
            val m1 = RangerMasteryCatalog.evaluate(ranger.id, 1)
            val m50 = RangerMasteryCatalog.evaluate(ranger.id, 50)
            val m100 = RangerMasteryCatalog.evaluate(ranger.id, 100)
            assertFalse(m1.isLevel50Unlocked)
            assertTrue(m50.isLevel50Unlocked)
            assertFalse(m50.isLevel100Unlocked)
            assertTrue(m100.isLevel100Unlocked)
            assertEquals(10, m100.unlockedMilestones.size)
            assertTrue(m100.totalAtkBonusPct >= m50.totalAtkBonusPct)
            lv50Names += m100.level50Ability.name
            lv100Names += m100.level100Ability.name
        }
        assertEquals(GameCatalog.rangers.size, lv50Names.size)
        assertEquals(GameCatalog.rangers.size, lv100Names.size)
    }

    @Test
    fun zordRank100PassivesAndCompatibleCombinationEligibilityWorkOffline() = runTest {
        assertEquals(100, ZordMasteryCatalog.MAX_ZORD_RANK)
        assertEquals(listOf(25, 50, 75, 100), ZordMasteryCatalog.PASSIVE_UNLOCK_RANKS)

        // All 5 Zords have 4 unique passives (20 distinct passives total)
        val allPassiveNames = GameCatalog.zords.flatMap { z ->
            val passives = ZordMasteryCatalog.passivesFor(z.id)
            assertEquals(4, passives.size)
            passives.map { it.name }
        }.toSet()
        assertEquals(GameCatalog.zords.size * 4, allPassiveNames.size)

        // Established compatibility: Dino Megazord + Dragonzord = compatible; Dino Megazord + Delta Squad = NOT compatible
        assertTrue(ZordCombinationCatalog.isCompatiblePair("zord_dino_megazord", "zord_dragonzord"))
        assertFalse(ZordCombinationCatalog.isCompatiblePair("zord_dino_megazord", "zord_delta_squad"))
        assertFalse(ZordCombinationCatalog.isCompatiblePair("zord_thundersaurus", "zord_solaris_titan"))

        val megaDragonzord = ZordCombinationCatalog.getCombination("combo_mega_dragonzord")!!
        val rank99Zords = listOf(
            OwnedZord(zordId = "zord_dino_megazord", unlocked = true, level = 100L),
            OwnedZord(zordId = "zord_dragonzord", unlocked = true, level = 99L),
        )
        assertFalse(ZordCombinationCatalog.isCombinationEligible(megaDragonzord, rank99Zords))

        val rank100Zords = listOf(
            OwnedZord(zordId = "zord_dino_megazord", unlocked = true, level = 100L, passiveRanks = mapOf("0" to 3L, "1" to 2L)),
            OwnedZord(zordId = "zord_dragonzord", unlocked = true, level = 100L, passiveRanks = mapOf("0" to 2L)),
        )
        assertTrue(ZordCombinationCatalog.isCombinationEligible(megaDragonzord, rank100Zords))

        // Verify offline repository upgrades Zord Rank via XAZord Crystals, upgrades Passive Tier via excess XAZord Crystals,
        // and enforces Rank 100 gate on activating Mega Dragonzord without losing individual Zord progress
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        var curProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Seed coins, XAZord Crystals, and Dragonzord shards via repository rewards
        assertTrue(
            repo.recordBattleRewards(
                profile = curProfile,
                coinsDelta = 5_000_000,
                crystalsDelta = 0,
                keysDelta = 0,
                passXpDelta = 0,
                alloysDelta = 50_000,
                coresDelta = 100,
                playerXpDelta = 0,
                shardTargetId = "zord_dragonzord",
                shardAmount = 50,
                isZordShard = true,
                isMissionVictory = false,
            ).isSuccess,
        )
        curProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        var dino = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first().first { it.zordId == "zord_dino_megazord" }

        // Passive slot 0 locked at Rank 1
        assertTrue(repo.upgradeZordPassive(curProfile, dino, passiveSlot = 0).isFailure)

        // Rank Dino Megazord up from Rank 1 -> Rank 25 using XAZord Crystals
        repeat(24) {
            assertTrue(repo.unlockOrUpgradeZord(curProfile, dino, unlockShardsCost = 10, mode = "level").isSuccess)
            curProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
            dino = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first().first { it.zordId == "zord_dino_megazord" }
        }
        assertEquals(25L, dino.level)

        // At Rank 25, passive slot 0 is unlocked and can be upgraded Tier 1 -> Tier 2 with excess XAZord Crystals
        assertTrue(repo.upgradeZordPassive(curProfile, dino, passiveSlot = 0).isSuccess)
        val afterPassive = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first().first { it.zordId == "zord_dino_megazord" }
        assertEquals(2L, afterPassive.passiveRanks["0"])

        // Attempting to engage Mega Dragonzord before both Zords hit Rank 100 fails
        assertTrue(repo.setActiveCombinedZord("combo_mega_dragonzord", rank99Zords).isFailure)

        // Unlock Dragonzord and rank both Dino Megazord and Dragonzord to Rank 100
        var dragon = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first().first { it.zordId == "zord_dragonzord" }
        val dragonUnlockCost = GameCatalog.getZord("zord_dragonzord")!!.unlockShards
        assertTrue(repo.unlockOrUpgradeZord(curProfile, dragon, unlockShardsCost = dragonUnlockCost, mode = "unlock").isSuccess)
        repeat(75) {
            assertTrue(repo.unlockOrUpgradeZord(curProfile, dino, unlockShardsCost = 10, mode = "level").isSuccess)
        }
        repeat(99) {
            assertTrue(repo.unlockOrUpgradeZord(curProfile, dragon, unlockShardsCost = dragonUnlockCost, mode = "level").isSuccess)
        }
        val zordsAt100 = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        dino = zordsAt100.first { it.zordId == "zord_dino_megazord" }
        dragon = zordsAt100.first { it.zordId == "zord_dragonzord" }
        assertEquals(100L, dino.level)
        assertEquals(100L, dragon.level)

        // Engaging Mega Dragonzord with both Zords at Rank 100 succeeds while preserving individual Zord progress
        assertTrue(repo.setActiveCombinedZord("combo_mega_dragonzord", zordsAt100).isSuccess)
        val combinedProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals("combo_mega_dragonzord", combinedProfile.activeCombinedZordId)
        val preservedDino = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first().first { it.zordId == "zord_dino_megazord" }
        assertEquals(100L, preservedDino.level)
        assertEquals(2L, preservedDino.passiveRanks["0"])
    }

    @Test
    fun materialFarmingEventsAndPermanentPostEventFarmsEnforceUnlockAndDailyLimits() = runTest {
        assertEquals(6, MaterialFarmingCatalog.materialEvents.size)
        assertEquals(5, MaterialFarmingCatalog.postEventFarmingMissions.size)
        assertTrue(MaterialFarmingCatalog.materialEvents.none { it.title.contains("XAZord") || it.subtitle.contains("XAZord") || it.rewardSummary.contains("XAZord") })

        val spaceBlueFarm = MaterialFarmingCatalog.postEventFarmForCampaign(SpecialCampaignCatalog.CAMPAIGN_ID)!!
        val ninjorFarm = MaterialFarmingCatalog.postEventFarmForCampaign(SpecialCampaignCatalog.NINJOR_CAMPAIGN_ID)!!
        val auricFarm = MaterialFarmingCatalog.postEventFarmForCampaign(SpecialCampaignCatalog.AURIC_CAMPAIGN_ID)!!
        // Locked prior to clearing final event campaign stages
        assertFalse(MaterialFarmingCatalog.isPostEventFarmUnlocked(spaceBlueFarm, emptyMap()))
        assertFalse(MaterialFarmingCatalog.isPostEventFarmUnlocked(ninjorFarm, emptyMap()))
        assertFalse(MaterialFarmingCatalog.isPostEventFarmUnlocked(auricFarm, emptyMap()))

        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // 1. Run X-A Crystal Alloy Quarry Material Farming Event 3 times -> daily limit hits 0/3
        val xazordEvent = MaterialFarmingCatalog.materialEvents.first { it.id == "mat_farm_xazord_crystals" }
        val alloysBefore = profile.zordAlloys
        repeat(xazordEvent.maxDailyRuns) {
            assertTrue(MaterialFarmingCatalog.canRunToday(profile, xazordEvent.missionDef.id))
            val res = repo.recordBattleRewards(
                profile = profile,
                coinsDelta = xazordEvent.missionDef.rewardCoins,
                crystalsDelta = xazordEvent.missionDef.rewardCrystals,
                keysDelta = 0,
                passXpDelta = xazordEvent.missionDef.rewardPassXp,
                alloysDelta = xazordEvent.missionDef.rewardAlloys,
                coresDelta = xazordEvent.missionDef.rewardCores,
                playerXpDelta = 50,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                missionId = xazordEvent.missionDef.id,
            )
            assertTrue(res.isSuccess)
            profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        }
        assertEquals(alloysBefore + xazordEvent.missionDef.rewardAlloys * 3L, profile.zordAlloys)
        assertEquals(0, MaterialFarmingCatalog.runsRemainingToday(profile, xazordEvent.missionDef.id))
        assertEquals(3, MaterialFarmingCatalog.runsRemainingToday(profile, xazordEvent.missionDef.id, todayKey = "2099-01-01"))

        // 1b. Run Zord Component Forge (X/Y/Z) and Grid Creds Exchange Relay -> grants Zord Materials X/Y/Z and Grid Creds
        val zordMatEvent = MaterialFarmingCatalog.materialEvents.first { it.id == "mat_farm_zord_materials" }
        val matXBefore = com.example.model.ZordMaterialCatalog.materialBalance(profile, com.example.model.ZordMaterialId.X)
        val matYBefore = com.example.model.ZordMaterialCatalog.materialBalance(profile, com.example.model.ZordMaterialId.Y)
        val matZBefore = com.example.model.ZordMaterialCatalog.materialBalance(profile, com.example.model.ZordMaterialId.Z)
        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = zordMatEvent.missionDef.rewardCoins,
                crystalsDelta = zordMatEvent.missionDef.rewardCrystals,
                keysDelta = 0,
                passXpDelta = zordMatEvent.missionDef.rewardPassXp,
                alloysDelta = zordMatEvent.missionDef.rewardAlloys,
                coresDelta = zordMatEvent.missionDef.rewardCores,
                playerXpDelta = 50,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                missionId = zordMatEvent.missionDef.id,
                materialXDelta = zordMatEvent.missionDef.rewardMaterialX,
                materialYDelta = zordMatEvent.missionDef.rewardMaterialY,
                materialZDelta = zordMatEvent.missionDef.rewardMaterialZ,
            ).isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(matXBefore + zordMatEvent.missionDef.rewardMaterialX, com.example.model.ZordMaterialCatalog.materialBalance(profile, com.example.model.ZordMaterialId.X))
        assertEquals(matYBefore + zordMatEvent.missionDef.rewardMaterialY, com.example.model.ZordMaterialCatalog.materialBalance(profile, com.example.model.ZordMaterialId.Y))
        assertEquals(matZBefore + zordMatEvent.missionDef.rewardMaterialZ, com.example.model.ZordMaterialCatalog.materialBalance(profile, com.example.model.ZordMaterialId.Z))

        val credsEvent = MaterialFarmingCatalog.materialEvents.first { it.id == "mat_farm_grid_creds" }
        val credsBefore = profile.gridCreds
        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = credsEvent.missionDef.rewardCoins,
                crystalsDelta = credsEvent.missionDef.rewardCrystals,
                keysDelta = 0,
                passXpDelta = credsEvent.missionDef.rewardPassXp,
                alloysDelta = credsEvent.missionDef.rewardAlloys,
                coresDelta = credsEvent.missionDef.rewardCores,
                playerXpDelta = 50,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                missionId = credsEvent.missionDef.id,
                gridCredsDelta = credsEvent.missionDef.rewardGridCreds,
            ).isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(credsBefore + credsEvent.missionDef.rewardGridCreds, profile.gridCreds)
        assertEquals(2, MaterialFarmingCatalog.runsRemainingToday(profile, credsEvent.missionDef.id))

        // 2. Clear In Space Blue final stage -> permanently unlocks Space Blue Post-Event Crystal Farm
        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = 500,
                crystalsDelta = 50,
                keysDelta = 1,
                passXpDelta = 120,
                alloysDelta = 3,
                coresDelta = 2,
                playerXpDelta = 100,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                missionId = SpecialCampaignCatalog.FINAL_UNLOCK_MISSION_ID,
                starsEarned = 3,
            ).isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(MaterialFarmingCatalog.isPostEventFarmUnlocked(spaceBlueFarm, profile.missionStars))
        assertEquals(3, MaterialFarmingCatalog.runsRemainingToday(profile, spaceBlueFarm.missionDef.id))

        // 3. Open standard Supply Pod -> also grants strictly 3 rewards from full pool
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val standardPod = repo.openSupplyPod(profile.copy(supplyKeys = 5L), rangers, zords, isMegaPod = false)
        assertTrue(standardPod.isSuccess)
        assertEquals(3, standardPod.getOrNull()!!.rewards.size)

        // 4. Magna Defender post-event dual-shard farm awards BOTH Magna Defender & Torozord shards in Offline mode
        val magnaFarm = MaterialFarmingCatalog.postEventFarmForCampaign(SpecialCampaignCatalog.MAGNA_DEFENDER_CAMPAIGN_ID)!!
        assertFalse(MaterialFarmingCatalog.isPostEventFarmUnlocked(magnaFarm, profile.missionStars))
        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = 500,
                crystalsDelta = 50,
                keysDelta = 1,
                passXpDelta = 120,
                alloysDelta = 3,
                coresDelta = 2,
                playerXpDelta = 100,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                missionId = SpecialCampaignCatalog.MAGNA_DEFENDER_FINAL_MISSION_ID,
                starsEarned = 3,
            ).isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(MaterialFarmingCatalog.isPostEventFarmUnlocked(magnaFarm, profile.missionStars))
        val magnaBefore = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.rangerId == "lost_galaxy_magna_defender" }
        val toroBefore = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.zordId == "zord_torozord" }
        assertTrue(magnaBefore.unlocked)
        assertTrue(toroBefore.unlocked)

        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = magnaFarm.missionDef.rewardCoins,
                crystalsDelta = magnaFarm.missionDef.rewardCrystals,
                keysDelta = 0,
                passXpDelta = magnaFarm.missionDef.rewardPassXp,
                alloysDelta = magnaFarm.missionDef.rewardAlloys,
                coresDelta = magnaFarm.missionDef.rewardCores,
                playerXpDelta = 80,
                shardTargetId = magnaFarm.missionDef.rewardShardTargetId,
                shardAmount = magnaFarm.missionDef.rewardShardAmount,
                isZordShard = magnaFarm.missionDef.isZordShardReward,
                isMissionVictory = true,
                missionId = magnaFarm.missionDef.id,
                starsEarned = 3,
                secondaryShardTargetId = magnaFarm.missionDef.secondaryRewardShardTargetId,
                secondaryShardAmount = magnaFarm.missionDef.secondaryRewardShardAmount,
                secondaryIsZordShard = magnaFarm.missionDef.secondaryIsZordShardReward,
            ).isSuccess,
        )
        val magnaAfter = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.rangerId == "lost_galaxy_magna_defender" }
        val toroAfter = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.zordId == "zord_torozord" }
        assertEquals(magnaBefore.shards + magnaFarm.missionDef.rewardShardAmount, magnaAfter.shards)
        assertEquals(toroBefore.shards + magnaFarm.missionDef.secondaryRewardShardAmount, toroAfter.shards)
    }

    @Test
    fun torozordFourWayModeChangeAndCanonicalArtworkTest() {
        val zordId = com.example.model.AuricConquerorRules.TOROZORD_ID
        val expectedForms = listOf("mega_defender", "torozord", "mounted", "toro_megazord")

        val transformSpec = com.example.model.ZordTransformationCatalog.specFor(zordId)
        assertNotNull(transformSpec)
        assertEquals("mega_defender", transformSpec!!.defaultFormId)
        assertEquals(expectedForms, transformSpec.forms.map { it.formId })

        val modeSpec = com.example.model.ZordModeChangeCatalog.specFor(zordId)
        assertNotNull(modeSpec)
        assertTrue(modeSpec!!.supportsDualChoiceModeChange)
        assertEquals(expectedForms, modeSpec.allFormIds())
        for (formId in expectedForms) {
            val targets = modeSpec.availableTargetFormIds(formId)
            assertEquals(3, targets.size)
            assertFalse(targets.contains(formId))
            val resolvedArt = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord(zordId, formId)
            assertNotNull("Missing locked artwork for $formId", resolvedArt)
            assertTrue(
                "Placeholder Dino Megazord still wired for $formId",
                resolvedArt!!.spriteDrawableRes != com.example.R.drawable.img_zord_zord_dino_megazord_option_b,
            )
            val resolvedPkg = com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveZordPackage(zordId, formId)
            assertNotNull("Missing HD animation package for $formId", resolvedPkg)
        }

        // All 4 forms must resolve to 4 distinct Option B drawables and 4 distinct animation packages
        val uniqueDrawables = expectedForms.map {
            com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord(zordId, it)!!.spriteDrawableRes
        }.toSet()
        assertEquals(4, uniqueDrawables.size)
        val uniquePackages = expectedForms.map {
            com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveZordPackage(zordId, it)!!.entityId
        }.toSet()
        assertEquals(4, uniquePackages.size)

        // All 3 alternate forms provide full 4-move combat suites
        assertEquals(4, com.example.model.ZordModeChangeCatalog.movesForActiveForm(zordId, "torozord")?.size)
        assertEquals(4, com.example.model.ZordModeChangeCatalog.movesForActiveForm(zordId, "mounted")?.size)
        assertEquals(4, com.example.model.ZordModeChangeCatalog.movesForActiveForm(zordId, "toro_megazord")?.size)
    }
}
