package com.example.model

/**
 * Generates the extended 50 Permanent Challenges (challenges 7..50 per Master, working alongside
 * each Master's original 6 permanent challenges 1..6) plus the expanded 20-milestone reward track
 * for all 6 Morphin Masters in Terra Venture.
 */
object MorphinMasterOverhaulCatalog {

    private data class ChallengeSeed(
        val key: String,
        val title: String,
        val descriptionTemplate: String,
        val target: Int,
        val xp: Long,
        val theme: String,
        val coins: Long,
        val crystals: Long,
        val cores: Long,
        val colorCrystals: Long,
        val evaluator: (PlayerProfile, Int) -> Int,
    )

    private val batalWinsEval: (PlayerProfile, Int) -> Int = { p, t ->
        p.totalBattlesWon.coerceIn(0L, t.toLong()).toInt()
    }
    private val missionsEval: (PlayerProfile, Int) -> Int = { p, t ->
        p.completedMissions.coerceIn(0L, t.toLong()).toInt()
    }
    private val campaignStarsEval: (PlayerProfile, Int) -> Int = { p, t ->
        (p.missionStars.values.sum() + p.activityBestStars.values.sum()).coerceIn(0L, t.toLong()).toInt()
    }
    private val shieldsAndGuardsEval: (PlayerProfile, Int) -> Int = { p, t ->
        ((p.combatStats["shields_raised"] ?: 0L) + (p.combatStats["hits_guarded"] ?: 0L) + (p.combatStats["support_moves_used"] ?: 0L))
            .coerceIn(0L, t.toLong())
            .toInt()
    }
    private val flawlessWinsEval: (PlayerProfile, Int) -> Int = { p, t ->
        (p.combatStats["flawless_wins"] ?: 0L).coerceIn(0L, t.toLong()).toInt()
    }
    private val coreStrikesEval: (PlayerProfile, Int) -> Int = { p, t ->
        ((p.combatStats["core_strikes_used"] ?: 0L) + (p.combatStats["special_attacks"] ?: 0L))
            .coerceIn(0L, t.toLong())
            .toInt()
    }
    private val zordDeploysEval: (PlayerProfile, Int) -> Int = { p, t ->
        ((p.combatStats["zord_deploys"] ?: 0L) + (p.combatStats["zord_battles_won"] ?: 0L))
            .coerceIn(0L, t.toLong())
            .toInt()
    }
    private val armorBreaksEval: (PlayerProfile, Int) -> Int = { p, t ->
        ((p.combatStats["armor_breaks_applied"] ?: 0L) + (p.combatStats["status_effects_applied"] ?: 0L))
            .coerceIn(0L, t.toLong())
            .toInt()
    }
    private val comboAttacksEval: (PlayerProfile, Int) -> Int = { p, t ->
        ((p.combatStats["combo_attacks_used"] ?: 0L) + (p.combatStats["united_attacks"] ?: 0L))
            .coerceIn(0L, t.toLong())
            .toInt()
    }
    private val towerFloorEval: (PlayerProfile, Int) -> Int = { p, t ->
        val maxFloor = p.towerProgress.values.mapNotNull { it.toLongOrNull() }.maxOrNull() ?: 0L
        maxFloor.coerceIn(0L, t.toLong()).toInt()
    }
    private val specOpsEval: (PlayerProfile, Int) -> Int = { p, t ->
        (p.specOpsDifficultyClears.values.sum() + p.specOpsWeeklyClears.values.sum())
            .coerceIn(0L, t.toLong())
            .toInt()
    }
    private val expeditionsEval: (PlayerProfile, Int) -> Int = { p, t ->
        p.completedExpeditionCounts.values.sum().coerceIn(0L, t.toLong()).toInt()
    }
    private val crystalTrialsEval: (PlayerProfile, Int) -> Int = { p, t ->
        maxOf(p.combatStats["crystal_trials_completed"] ?: 0L, p.dailyCrystalTrialRuns.values.sum())
            .coerceIn(0L, t.toLong())
            .toInt()
    }
    private val unlockedRangersEval: (PlayerProfile, Int) -> Int = { p, t ->
        (p.squadIds.size + p.unlockedSuitIds.size).coerceIn(0, t)
    }
    private val unlockedZordsEval: (PlayerProfile, Int) -> Int = { p, t ->
        maxOf(
            p.multiZordIds.size.toLong(),
            p.combatStats["zords_unlocked"] ?: 0L,
            minOf(
                p.combatStats["zord_upgrades"] ?: 0L,
                (p.combatStats["zord_deploys"] ?: 0L) + p.multiZordIds.size.toLong(),
            ),
        ).coerceIn(0L, t.toLong()).toInt()
    }
    private val moveUpgradesEval: (PlayerProfile, Int) -> Int = { p, t ->
        (p.combatStats["move_upgrades"] ?: 0L).coerceIn(0L, t.toLong()).toInt()
    }
    private val weaponLevelsEval: (PlayerProfile, Int) -> Int = { p, t ->
        ((p.combatStats["weapon_upgrades"] ?: 0L) + p.unlockedMachineWeaponIds.size.toLong())
            .coerceIn(0L, t.toLong())
            .toInt()
    }
    private val zordLevelsEval: (PlayerProfile, Int) -> Int = { p, t ->
        ((p.combatStats["zord_upgrades"] ?: 0L) + p.multiZordIds.size.toLong())
            .coerceIn(0L, t.toLong())
            .toInt()
    }
    private val gridDungeonEval: (PlayerProfile, Int) -> Int = { p, t ->
        (p.gridDungeonBossClears.values.sum() + p.unlockedMachineWeaponIds.size.toLong())
            .coerceIn(0L, t.toLong())
            .toInt()
    }

    private fun buildExtendedChallengesForMaster(
        master: MasterId,
        prefix: String,
        doctrineLabel: String,
        zordDoctrine: String,
        weaponDoctrine: String,
        sanctuaryName: String,
        specialtyLabel: String,
    ): List<MasterChallengeDef> {
        val seeds = listOf(
            // Tier I — Initiate Trials (7..15)
            ChallengeSeed("c7_initiate_sorties", "$doctrineLabel Initiate Sorties", "Win %d battles across any combat mode while channeling $doctrineLabel.", 18, 700L, doctrineLabel, 450L, 25L, 2L, 8L, batalWinsEval),
            ChallengeSeed("c8_campaign_patrol", "$sanctuaryName Campaign Patrol", "Complete %d Earth Prime or Season Campaign missions.", 14, 750L, "Campaign Mastery", 500L, 25L, 2L, 8L, missionsEval),
            ChallengeSeed("c9_star_citation", "$doctrineLabel Star Citation", "Earn %d total Campaign Mission Stars through disciplined execution.", 24, 800L, "Tactical Precision", 550L, 30L, 3L, 10L, campaignStarsEval),
            ChallengeSeed("c10_guard_form", "$specialtyLabel Defensive Form", "Execute %d guarded blocks, shield activations, or resilient defensive turns.", 30, 850L, specialtyLabel, 600L, 30L, 3L, 10L, shieldsAndGuardsEval),
            ChallengeSeed("c11_flawless_cadence", "$sanctuaryName Flawless Cadence", "Achieve %d battle victories with your squad holding line Integrity.", 12, 900L, "Squad Survival", 650L, 35L, 3L, 12L, flawlessWinsEval),
            ChallengeSeed("c12_fundamental_kata", "$weaponDoctrine Fundamental Kata", "Deliver %d core martial or weapon strikes in active combat.", 45, 950L, weaponDoctrine, 700L, 35L, 4L, 12L, coreStrikesEval),
            ChallengeSeed("c13_zord_sortie_i", "$zordDoctrine Sortie I", "Deploy Zords or Megazords into combat %d times.", 10, 1000L, zordDoctrine, 750L, 40L, 4L, 14L, zordDeploysEval),
            ChallengeSeed("c14_breach_protocol_i", "$doctrineLabel Breach Protocol I", "Apply Armor Break or shatter enemy defenses %d times.", 16, 1050L, "Defense Shatter", 800L, 40L, 4L, 14L, armorBreaksEval),
            ChallengeSeed("c15_synergy_link_i", "$sanctuaryName Synergy Link I", "Unleash %d Pair Combo or coordinated team strikes.", 14, 1100L, "Squad Synergy", 850L, 45L, 4L, 15L, comboAttacksEval),

            // Tier II — Disciple Trials (16..24)
            ChallengeSeed("c16_disciple_crusade", "$doctrineLabel Disciple Crusade", "Win %d total combat engagements across all Grid sectors.", 28, 1200L, doctrineLabel, 950L, 50L, 5L, 16L, batalWinsEval),
            ChallengeSeed("c17_tower_vanguard_i", "$sanctuaryName Tower Ascent I", "Reach Floor %d or higher in any Battle Tower.", 15, 1260L, "Battle Towers", 1000L, 55L, 5L, 18L, towerFloorEval),
            ChallengeSeed("c18_spec_ops_dispatch_i", "$doctrineLabel Special Ops I", "Complete %d Special Ops rotations or high-threat tactical missions.", 8, 1320L, "Special Ops", 1050L, 55L, 5L, 18L, specOpsEval),
            ChallengeSeed("c19_expedition_convoy_i", "$sanctuaryName Expedition Convoy I", "Complete %d Turbo Expeditions or sector recon dispatches.", 6, 1380L, "Expeditions", 1100L, 60L, 5L, 20L, expeditionsEval),
            ChallengeSeed("c20_crystal_attunement_i", "$doctrineLabel Crystal Attunement I", "Complete %d Color Crystal Trials or elemental harvesting runs.", 10, 1440L, "Crystal Trials", 1150L, 60L, 6L, 20L, crystalTrialsEval),
            ChallengeSeed("c21_roster_mobilization_i", "$sanctuaryName Roster Mobilization I", "Recruit and unlock at least %d Rangers in your Combat Codex.", 12, 1500L, "Roster Expansion", 1200L, 65L, 6L, 22L, unlockedRangersEval),
            ChallengeSeed("c22_hangar_mobilization_i", "$zordDoctrine Hangar Mobilization I", "Unlock at least %d Zords or Megazords in the Zord Bay.", 6, 1560L, zordDoctrine, 1250L, 65L, 6L, 22L, unlockedZordsEval),
            ChallengeSeed("c23_combat_training_i", "$doctrineLabel Combat Conditioning I", "Perform %d total Ranger Level or Move Upgrades.", 20, 1620L, "Squad Training", 1300L, 70L, 6L, 24L, moveUpgradesEval),
            ChallengeSeed("c24_arsenal_tempering_i", "$weaponDoctrine Tempering I", "Reach %d cumulative Signature Weapon ranks or modified weapon unlocks.", 6, 1680L, weaponDoctrine, 1350L, 70L, 7L, 24L, weaponLevelsEval),

            // Tier III — Adept Trials (25..33)
            ChallengeSeed("c25_adept_warfare", "$doctrineLabel Adept Warfare", "Win %d total battles while upholding $sanctuaryName principles.", 42, 1800L, doctrineLabel, 1500L, 80L, 7L, 26L, batalWinsEval),
            ChallengeSeed("c26_campaign_frontline", "$sanctuaryName Campaign Frontline", "Complete %d Campaign missions across Earth Prime and season acts.", 24, 1880L, "Campaign Mastery", 1550L, 80L, 7L, 26L, missionsEval),
            ChallengeSeed("c27_constellation_honors", "$doctrineLabel Star Constellation", "Accumulate %d Campaign Mission Stars across all difficulties.", 45, 1960L, "Tactical Precision", 1600L, 85L, 8L, 28L, campaignStarsEval),
            ChallengeSeed("c28_bastion_wall", "$specialtyLabel Unbroken Wall", "Raise shields or mitigate enemy assaults %d times in combat.", 60, 2040L, specialtyLabel, 1650L, 85L, 8L, 28L, shieldsAndGuardsEval),
            ChallengeSeed("c29_iron_survivor", "$sanctuaryName Iron Survivor", "Secure %d high-integrity or flawless combat victories.", 22, 2120L, "Squad Survival", 1700L, 90L, 8L, 30L, flawlessWinsEval),
            ChallengeSeed("c30_weapon_mastery_ii", "$weaponDoctrine Form II", "Execute %d disciplined weapon and basic attacks in battle.", 90, 2200L, weaponDoctrine, 1750L, 90L, 9L, 30L, coreStrikesEval),
            ChallengeSeed("c31_zord_armada_ii", "$zordDoctrine Armada II", "Deploy Zords or Megazords %d times across all battle modes.", 20, 2280L, zordDoctrine, 1800L, 95L, 9L, 32L, zordDeploysEval),
            ChallengeSeed("c32_tower_ascension_ii", "$sanctuaryName Tower Ascent II", "Ascend to Floor %d or higher in any Battle Tower.", 25, 2360L, "Battle Towers", 1900L, 100L, 10L, 35L, towerFloorEval),
            ChallengeSeed("c33_grid_dungeon_raider_i", "$doctrineLabel Grid Dungeon Raider I", "Defeat Machine Empire Dungeon bosses or unlock modified weapons (%d progress).", 6, 2450L, "Grid Dungeons", 2000L, 105L, 10L, 35L, gridDungeonEval),

            // Tier IV — Vanguard Master Trials (34..42)
            ChallengeSeed("c34_vanguard_campaign", "$doctrineLabel Vanguard Campaign", "Achieve %d total combat victories across the Morphing Grid.", 60, 2600L, doctrineLabel, 2200L, 115L, 11L, 38L, batalWinsEval),
            ChallengeSeed("c35_breach_protocol_ii", "$doctrineLabel Breach Protocol II", "Shatter enemy armor or apply tactical debuffs %d times.", 35, 2700L, "Defense Shatter", 2300L, 120L, 11L, 40L, armorBreaksEval),
            ChallengeSeed("c36_synergy_convergence_ii", "$sanctuaryName Convergence II", "Execute %d Pair Combo or synchronized squad strikes.", 30, 2800L, "Squad Synergy", 2400L, 125L, 12L, 42L, comboAttacksEval),
            ChallengeSeed("c37_spec_ops_commander", "$doctrineLabel Special Ops Commander", "Clear %d Special Ops engagements or elite strike assignments.", 16, 2900L, "Special Ops", 2500L, 130L, 12L, 45L, specOpsEval),
            ChallengeSeed("c38_expedition_pathfinder", "$sanctuaryName Pathfinder", "Complete %d Turbo Expeditions across distant sectors.", 12, 3000L, "Expeditions", 2600L, 135L, 13L, 45L, expeditionsEval),
            ChallengeSeed("c39_crystal_conflux_ii", "$doctrineLabel Crystal Conflux II", "Complete %d Color Crystal Trials to fuel the Master Sanctuary.", 20, 3100L, "Crystal Trials", 2700L, 140L, 13L, 48L, crystalTrialsEval),
            ChallengeSeed("c40_roster_alliance_ii", "$sanctuaryName Grand Alliance", "Recruit and unlock %d Rangers across the Morphin Grid.", 22, 3200L, "Roster Expansion", 2800L, 145L, 14L, 50L, unlockedRangersEval),
            ChallengeSeed("c41_zord_engineering_ii", "$zordDoctrine Reactor Tuning", "Reach %d cumulative Zord levels and hangar unlocks.", 18, 3300L, zordDoctrine, 2900L, 150L, 14L, 52L, zordLevelsEval),
            ChallengeSeed("c42_arsenal_forgemaster", "$weaponDoctrine Forgemaster", "Accumulate %d total Signature Weapon upgrade ranks and Mastered unlocks.", 12, 3450L, weaponDoctrine, 3000L, 160L, 15L, 55L, weaponLevelsEval),

            // Tier V — Grandmaster & Sovereign Trials (43..50)
            ChallengeSeed("c43_tower_citadel_iii", "$sanctuaryName Tower Apex", "Reach Floor %d or higher in any Battle Tower.", 40, 3650L, "Battle Towers", 3200L, 175L, 16L, 60L, towerFloorEval),
            ChallengeSeed("c44_grid_dungeon_conqueror", "$doctrineLabel Dungeon Conqueror", "Conquer Grid Dungeon bosses and collect modified weapons (%d total score).", 12, 3850L, "Grid Dungeons", 3400L, 185L, 17L, 65L, gridDungeonEval),
            ChallengeSeed("c45_grand_codex_training", "$specialtyLabel Supreme Conditioning", "Complete %d cumulative Ranger Level and Combat Move upgrades.", 45, 4050L, "Squad Training", 3600L, 200L, 18L, 70L, moveUpgradesEval),
            ChallengeSeed("c46_grand_campaign_stars", "$sanctuaryName Star Sovereign", "Earn %d total Campaign Mission Stars across the saga.", 75, 4250L, "Campaign Mastery", 3800L, 215L, 19L, 75L, campaignStarsEval),
            ChallengeSeed("c47_unyielding_aegis_iii", "$specialtyLabel Eternal Aegis", "Raise shields, guard attacks, or weather %d combat turns under fire.", 110, 4450L, specialtyLabel, 4000L, 230L, 20L, 80L, shieldsAndGuardsEval),
            ChallengeSeed("c48_supreme_arsenal_kata", "$weaponDoctrine Supreme Kata", "Deliver %d total martial and weapon strikes across your career.", 160, 4700L, weaponDoctrine, 4300L, 250L, 22L, 85L, coreStrikesEval),
            ChallengeSeed("c49_sovereign_zord_fleet", "$zordDoctrine Sovereign Fleet", "Unlock %d Zords/Megazords and deploy them across endgame engagements.", 12, 5000L, zordDoctrine, 4600L, 275L, 24L, 90L, unlockedZordsEval),
            ChallengeSeed("c50_century_triumph", "${master.masterName}'s Eternal Legacy Trial", "Achieve %d total battle victories to prove complete mastery of ${master.masterName}'s teachings.", 90, 5600L, "Master Capstone Trial", 5500L, 350L, 30L, 120L, batalWinsEval),
        )

        return seeds.map { seed ->
            val balancedXp = (((seed.xp * 55L) / 100L) / 10L) * 10L
            MasterChallengeDef(
                id = "${prefix}_${seed.key}",
                masterId = master,
                title = seed.title,
                description = seed.descriptionTemplate.format(seed.target),
                targetCount = seed.target,
                xpAward = balancedXp.coerceAtLeast(100L),
                theme = seed.theme,
                cadence = MasterChallengeCadence.PERMANENT,
                rewardCoins = seed.coins,
                rewardCrystals = seed.crystals,
                rewardUpgradeCores = seed.cores,
                rewardColorCrystalAmount = seed.colorCrystals,
                evaluateProgress = { profile -> seed.evaluator(profile, seed.target) },
            )
        }
    }

    val extendedPermanentChallenges: List<MasterChallengeDef> by lazy {
        buildExtendedChallengesForMaster(
            master = MasterId.MASTER_KAKU,
            prefix = "kaku",
            doctrineLabel = "Heavenly Qi",
            zordDoctrine = "Tor Carrier Ballast",
            weaponDoctrine = "Dairanger Rod & Hermes",
            sanctuaryName = "Lotus Dojo",
            specialtyLabel = "Tortoise Carapace",
        ) + buildExtendedChallengesForMaster(
            master = MasterId.ZORDON,
            prefix = "zordon",
            doctrineLabel = "Eltarian Grid",
            zordDoctrine = "Artillatron Conduit",
            weaponDoctrine = "Power Weapon & Astro",
            sanctuaryName = "Command Spire",
            specialtyLabel = "Harmonic Unity",
        ) + buildExtendedChallengesForMaster(
            master = MasterId.GOSEI,
            prefix = "gosei",
            doctrineLabel = "Guardian Earth",
            zordDoctrine = "Groundion Header",
            weaponDoctrine = "Tensouder & Dino Staff",
            sanctuaryName = "Guardian Temple",
            specialtyLabel = "Tectonic Bastion",
        ) + buildExtendedChallengesForMaster(
            master = MasterId.PRINCESS_SHAYLA,
            prefix = "shayla",
            doctrineLabel = "Animarium Wild",
            zordDoctrine = "Predazord Spirit",
            weaponDoctrine = "Crescent & Quasar",
            sanctuaryName = "Sacred Spring",
            specialtyLabel = "Animarium Harmony",
        ) + buildExtendedChallengesForMaster(
            master = MasterId.CAPTAIN_MITCHELL,
            prefix = "mitchell",
            doctrineLabel = "Lightspeed Rescue",
            zordDoctrine = "Max Solar Array",
            weaponDoctrine = "Titanium & Delta",
            sanctuaryName = "Mariner Aquabase",
            specialtyLabel = "Rescue Overdrive",
        ) + buildExtendedChallengesForMaster(
            master = MasterId.DIMITRIA,
            prefix = "dimitria",
            doctrineLabel = "Inquiris Oracle",
            zordDoctrine = "Solar Streak Locomotive",
            weaponDoctrine = "Mystic & Turbo Blade",
            sanctuaryName = "Chamber of Questions",
            specialtyLabel = "Inquiris Clarity",
        )
    }

    fun buildMilestoneRewardsForMaster(
        master: MasterId,
        prefix: String,
        gemColor: GemColor,
        lv20Reward: MasterRewardItemDef,
        lv40Reward: MasterRewardItemDef,
        lv60Reward: MasterRewardItemDef,
        lv80Reward: MasterRewardItemDef,
        lv100RangerReward: MasterRewardItemDef,
        lv100LegacyReward: MasterRewardItemDef,
        vfxId: String,
        vfxTitle: String,
        vfxSubtitle: String,
    ): List<MasterRewardItemDef> {
        val masteredWeapons = MasteredWeaponCatalog.weaponsForMaster(master)
        val mw1 = masteredWeapons.firstOrNull { it.unlockLevel == 25 }
        val mw2 = masteredWeapons.firstOrNull { it.unlockLevel == 55 }
        val mw3 = masteredWeapons.firstOrNull { it.unlockLevel == 85 }
        val mw1RangerName = mw1?.weapon?.rangerId?.let { GameCatalog.getRanger(it)?.name } ?: master.masterName
        val mw2RangerName = mw2?.weapon?.rangerId?.let { GameCatalog.getRanger(it)?.name } ?: master.masterName
        val mw3RangerName = mw3?.weapon?.rangerId?.let { GameCatalog.getRanger(it)?.name } ?: master.masterName

        return listOf(
            MasterRewardItemDef(
                id = "${prefix}_rew_lv05_cache",
                masterId = master,
                requiredLevel = 5,
                title = "${master.masterName} Initiate Crystal & Credit Pack",
                subtitle = "Lv. 5 Milestone: +1,500 Power Coins, +120 Morphin Crystals, +18 ${gemColor.label} Crystals, +5 Upgrade Cores.",
                category = MasterRewardCategory.RESOURCE_CACHE,
                powerCoins = 1500L,
                morphinCrystals = 120L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.SMALL,
                crystalPackAmount = 18L,
                upgradeCores = 5L,
            ),
            MasterRewardItemDef(
                id = "${prefix}_rew_lv10_cache",
                masterId = master,
                requiredLevel = 10,
                title = "${master.masterName} Sanctuary Supply Cache",
                subtitle = "Lv. 10 Milestone: +2,500 Power Coins, +25 Grid Creds, +24 ${gemColor.label} Crystals, +8 Zord Alloys, +2 Supply Keys.",
                category = MasterRewardCategory.RESOURCE_CACHE,
                powerCoins = 2500L,
                gridCreds = 25L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.SMALL,
                crystalPackAmount = 24L,
                zordAlloys = 8L,
                supplyKeys = 2L,
            ),
            MasterRewardItemDef(
                id = "${prefix}_rew_lv15_cache",
                masterId = master,
                requiredLevel = 15,
                title = "${master.masterName} Disciple Forge Pack",
                subtitle = "Lv. 15 Milestone: +3,500 Power Coins, +180 Morphin Crystals, +30 ${gemColor.label} Crystals, +10 Upgrade Cores, Zord Materials X/Y/Z ×4.",
                category = MasterRewardCategory.RESOURCE_CACHE,
                powerCoins = 3500L,
                morphinCrystals = 180L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.MEDIUM,
                crystalPackAmount = 30L,
                upgradeCores = 10L,
                zordMaterials = mapOf("X" to 4L, "Y" to 4L, "Z" to 4L),
            ),
            lv20Reward.copy(
                powerCoins = 4000L,
                gridCreds = 30L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.MEDIUM,
                crystalPackAmount = 30L,
            ),
            MasterRewardItemDef(
                id = "${prefix}_rew_lv25_mastered_1",
                masterId = master,
                requiredLevel = 25,
                title = mw1?.weapon?.name ?: "Mastered Weapon I",
                subtitle = "Lv. 25 Mastered Weapon I ($mw1RangerName): ${mw1?.masterLore ?: "Modified Master weapon with dual selectable passives."} Includes +4,500 Coins & +35 ${gemColor.label} Crystals.",
                category = MasterRewardCategory.MASTERED_WEAPON,
                targetId = mw1?.weapon?.id.orEmpty(),
                masteredWeaponId = mw1?.weapon?.id.orEmpty(),
                powerCoins = 4500L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.MEDIUM,
                crystalPackAmount = 35L,
            ),
            MasterRewardItemDef(
                id = "${prefix}_rew_lv30_cache",
                masterId = master,
                requiredLevel = 30,
                title = "${master.masterName} Adept Crystal Treasury",
                subtitle = "Lv. 30 Milestone: +5,500 Power Coins, +260 Morphin Crystals, +40 Grid Creds, +45 Medium ${gemColor.label} Crystals, +14 Upgrade Cores.",
                category = MasterRewardCategory.RESOURCE_CACHE,
                powerCoins = 5500L,
                morphinCrystals = 260L,
                gridCreds = 40L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.MEDIUM,
                crystalPackAmount = 45L,
                upgradeCores = 14L,
            ),
            MasterRewardItemDef(
                id = "${prefix}_rew_lv35_cache",
                masterId = master,
                requiredLevel = 35,
                title = "${master.masterName} Zord Reactor & Alloy Vault",
                subtitle = "Lv. 35 Milestone: +6,500 Power Coins, +18 Zord Alloys, +3 Supply Keys, Zord Materials X/Y/Z ×8.",
                category = MasterRewardCategory.RESOURCE_CACHE,
                powerCoins = 6500L,
                zordAlloys = 18L,
                supplyKeys = 3L,
                zordMaterials = mapOf("X" to 8L, "Y" to 8L, "Z" to 8L),
            ),
            lv40Reward.copy(
                powerCoins = 7500L,
                upgradeCores = 16L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.MEDIUM,
                crystalPackAmount = 40L,
            ),
            MasterRewardItemDef(
                id = "${prefix}_rew_lv45_cache",
                masterId = master,
                requiredLevel = 45,
                title = "${master.masterName} Large Grid Crystal Pack",
                subtitle = "Lv. 45 Milestone: +8,500 Power Coins, +350 Morphin Crystals, +55 Grid Creds, +60 Large ${gemColor.label} Crystals.",
                category = MasterRewardCategory.RESOURCE_CACHE,
                powerCoins = 8500L,
                morphinCrystals = 350L,
                gridCreds = 55L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.LARGE,
                crystalPackAmount = 60L,
            ),
            MasterRewardItemDef(
                id = "${prefix}_rew_lv50_cache",
                masterId = master,
                requiredLevel = 50,
                title = "${master.masterName} Midpoint Sanctuary Treasury",
                subtitle = "Lv. 50 Milestone: +10,000 Power Coins, +450 Morphin Crystals, +75 Grid Creds, +75 Large ${gemColor.label} Crystals, +22 Upgrade Cores, +22 Zord Alloys.",
                category = MasterRewardCategory.RESOURCE_CACHE,
                powerCoins = 10000L,
                morphinCrystals = 450L,
                gridCreds = 75L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.LARGE,
                crystalPackAmount = 75L,
                upgradeCores = 22L,
                zordAlloys = 22L,
            ),
            MasterRewardItemDef(
                id = "${prefix}_rew_lv55_mastered_2",
                masterId = master,
                requiredLevel = 55,
                title = mw2?.weapon?.name ?: "Mastered Weapon II",
                subtitle = "Lv. 55 Mastered Weapon II ($mw2RangerName): ${mw2?.masterLore ?: "Modified Master weapon with dual selectable passives."} Includes +11,000 Coins & +65 Large ${gemColor.label} Crystals.",
                category = MasterRewardCategory.MASTERED_WEAPON,
                targetId = mw2?.weapon?.id.orEmpty(),
                masteredWeaponId = mw2?.weapon?.id.orEmpty(),
                powerCoins = 11000L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.LARGE,
                crystalPackAmount = 65L,
            ),
            lv60Reward.copy(
                powerCoins = 12000L,
                gridCreds = 65L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.LARGE,
                crystalPackAmount = 70L,
            ),
            MasterRewardItemDef(
                id = "${prefix}_rew_lv65_cache",
                masterId = master,
                requiredLevel = 65,
                title = "${master.masterName} High-Purity Crystal & Core Pack",
                subtitle = "Lv. 65 Milestone: +13,500 Power Coins, +520 Morphin Crystals, +85 Super Charged ${gemColor.label} Crystals, +28 Upgrade Cores, Zord Materials X/Y/Z ×12.",
                category = MasterRewardCategory.RESOURCE_CACHE,
                powerCoins = 13500L,
                morphinCrystals = 520L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.SUPER_CHARGED,
                crystalPackAmount = 85L,
                upgradeCores = 28L,
                zordMaterials = mapOf("X" to 12L, "Y" to 12L, "Z" to 12L),
            ),
            MasterRewardItemDef(
                id = "${prefix}_rew_lv70_cache",
                masterId = master,
                requiredLevel = 70,
                title = "${master.masterName} Vanguard Alloy & Key Vault",
                subtitle = "Lv. 70 Milestone: +15,000 Power Coins, +85 Grid Creds, +32 Zord Alloys, +5 Supply Keys, Zord Materials X/Y/Z & Zord Alloy ×12.",
                category = MasterRewardCategory.RESOURCE_CACHE,
                powerCoins = 15000L,
                gridCreds = 85L,
                zordAlloys = 32L,
                supplyKeys = 5L,
                zordMaterials = mapOf("X" to 12L, "Y" to 12L, "Z" to 12L, "X_A" to 12L),
            ),
            MasterRewardItemDef(
                id = "${prefix}_rew_lv75_cache",
                masterId = master,
                requiredLevel = 75,
                title = "${master.masterName} Grandmaster Crystal Pack",
                subtitle = "Lv. 75 Milestone: +17,500 Power Coins, +650 Morphin Crystals, +100 Grid Creds, +100 Super Charged ${gemColor.label} Crystals, +35 Upgrade Cores.",
                category = MasterRewardCategory.RESOURCE_CACHE,
                powerCoins = 17500L,
                morphinCrystals = 650L,
                gridCreds = 100L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.SUPER_CHARGED,
                crystalPackAmount = 100L,
                upgradeCores = 35L,
            ),
            lv80Reward.copy(
                powerCoins = 20000L,
                zordAlloys = 35L,
            ),
            MasterRewardItemDef(
                id = "${prefix}_rew_lv85_mastered_3",
                masterId = master,
                requiredLevel = 85,
                title = mw3?.weapon?.name ?: "Mastered Weapon III",
                subtitle = "Lv. 85 Mastered Weapon III ($mw3RangerName): ${mw3?.masterLore ?: "Apex Mastered weapon with dual selectable passives."} Includes +22,500 Coins & +110 Super Charged ${gemColor.label} Crystals.",
                category = MasterRewardCategory.MASTERED_WEAPON,
                targetId = mw3?.weapon?.id.orEmpty(),
                masteredWeaponId = mw3?.weapon?.id.orEmpty(),
                powerCoins = 22500L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.SUPER_CHARGED,
                crystalPackAmount = 110L,
            ),
            MasterRewardItemDef(
                id = "${prefix}_rew_lv90_vfx",
                masterId = master,
                requiredLevel = 90,
                title = "Master Cosmetic VFX: $vfxTitle",
                subtitle = "Lv. 90 Exclusive Cosmetic Ability VFX: $vfxSubtitle (Strictly Cosmetic — zero stat or combat changes).",
                category = MasterRewardCategory.MASTER_VFX,
                targetId = vfxId,
                vfxCosmeticId = vfxId,
                powerCoins = 25000L,
                morphinCrystals = 750L,
            ),
            MasterRewardItemDef(
                id = "${prefix}_rew_lv95_cache",
                masterId = master,
                requiredLevel = 95,
                title = "${master.masterName} Sovereign Grid Crystal & Credit Treasury",
                subtitle = "Lv. 95 Milestone: +30,000 Power Coins, +1,000 Morphin Crystals, +150 Grid Creds, +150 Super Charged ${gemColor.label} Crystals, +50 Upgrade Cores, +50 Zord Alloys, +8 Supply Keys.",
                category = MasterRewardCategory.RESOURCE_CACHE,
                powerCoins = 30000L,
                morphinCrystals = 1000L,
                gridCreds = 150L,
                crystalPackColor = gemColor,
                crystalPackTier = GemTier.SUPER_CHARGED,
                crystalPackAmount = 150L,
                upgradeCores = 50L,
                zordAlloys = 50L,
                supplyKeys = 8L,
            ),
            lv100RangerReward.copy(
                powerCoins = 35000L,
                morphinCrystals = 1200L,
            ),
            lv100LegacyReward,
        )
    }
}
