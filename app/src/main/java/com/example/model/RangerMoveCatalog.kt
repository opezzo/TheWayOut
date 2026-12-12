package com.example.model

/**
 * Defines every Ranger's Color Alignment ([GemColor]) and overhauled 3-Core-Move combat kit:
 * - Slot 0 & Slot 1: Two individually crafted core moves reflecting each Ranger's identity,
 *   weapon, archetype, lore, and tactical role (varied mixes of Melee, Ranged, and Support).
 * - Slot 2: One mandatory, completely unique Grid Power attack ([RangerMoveDef.isGridPower] = true)
 *   with bespoke mechanics, status/team effects, and Ranger-specific [GridPowerVfxStyle] visuals.
 */
object RangerMoveCatalog {

    const val CORE_MOVE_COUNT: Int = 3
    const val GRID_POWER_SLOT: Int = 2

    fun gemColorFor(rangerId: String): GemColor = when (rangerId) {
        "mmpr_red", "mmpr_pink", "dino_red", "spd_red", "ninja_red", "ninja_crimson", "mystic_red", "in_space_red", "in_space_pink", "alien_red", "turbo_red", "turbo_pink", "dairanger_red", "time_force_pink" -> GemColor.RED
        "mmpr_green", "mystic_green", "spd_green", "ninja_green", "turbo_green", "ranger_turtle", "lost_galaxy_green" -> GemColor.GREEN
        "mmpr_blue", "spd_blue", "in_space_blue", "ninja_blue", "ninja_navy", "mmpr_ninjor", "mystic_blue", "alien_blue", "turbo_blue", "turbo_blue_centurion", "lost_galaxy_phoenix" -> GemColor.BLUE
        "dino_yellow", "ninja_yellow", "alien_yellow", "turbo_yellow", "in_space_yellow" -> GemColor.YELLOW
        "dino_black", "spd_shadow", "in_space_black", "alien_black", "jungle_purple", "ranger_phantom", AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID -> GemColor.BLACK
        "mystic_gold", "mmpr_white", "dino_white", "in_space_silver", "alien_white", "zeo_gold", "ranger_titanium" -> GemColor.GOLD
        else -> GemColor.YELLOW
    }

    fun movesFor(rangerId: String): List<RangerMoveDef> =
        moveKits[rangerId] ?: defaultFallbackKit(rangerId)

    fun gridPowerFor(rangerId: String): RangerMoveDef =
        movesFor(rangerId).first { it.isGridPower }

    fun kitArchetypeLabel(rangerId: String): String {
        val moves = movesFor(rangerId)
        val core = moves.filterNot { it.isGridPower }
        val styles = core.joinToString(" + ") { it.style.label }
        return "$styles + Grid Power"
    }

    private fun coreMove(
        rangerId: String,
        slot: Int,
        name: String,
        style: MoveStyle,
        range: MoveRange,
        epCost: Int,
        epGain: Int,
        multiplier: Float,
        hitCount: Int = 1,
        statusEffect: StatusEffectType? = null,
        statusDuration: Int = 0,
        healTeamPercent: Float = 0f,
        supportKind: SupportKind? = null,
        teamBuffStatus: StatusEffectType? = null,
        teamBuffDuration: Int = 0,
        teamBarrierPercent: Float = 0f,
        teamEpBonus: Int = 0,
        cleanseTeamDebuffs: Boolean = false,
        armorIgnorePct: Float = 0f,
        enemyEpDrain: Int = 0,
        critBonusPct: Int = 0,
        description: String,
    ): RangerMoveDef {
        val resolvedSupportKind = if (style == MoveStyle.SUPPORT) {
            supportKind ?: if (range.isAllyTargeting) SupportKind.ALLY_BUFF else SupportKind.ENEMY_DEBUFF
        } else {
            supportKind
        }
        val resolvedAffixes = if (style == MoveStyle.SUPPORT && resolvedSupportKind != null) {
            val season = seasonForRangerId(rangerId)
            if (resolvedSupportKind == SupportKind.ALLY_BUFF) {
                SupportAffixEngine.defaultBuffAffixes(season)
            } else {
                SupportAffixEngine.defaultDebuffAffixes(season)
            }
        } else {
            emptyList()
        }
        return RangerMoveDef(
            id = "${rangerId}_m$slot",
            slotIndex = slot,
            name = name,
            style = style,
            range = range,
            epCost = epCost,
            epGain = epGain,
            multiplier = multiplier,
            hitCount = hitCount,
            unlockStars = 1,
            statusEffect = statusEffect,
            statusDuration = statusDuration,
            healTeamPercent = healTeamPercent,
            supportKind = resolvedSupportKind,
            supportAffixes = resolvedAffixes,
            description = description,
            isGridPower = false,
            teamBuffStatus = teamBuffStatus,
            teamBuffDuration = teamBuffDuration,
            teamBarrierPercent = teamBarrierPercent,
            teamEpBonus = teamEpBonus,
            cleanseTeamDebuffs = cleanseTeamDebuffs,
            armorIgnorePct = armorIgnorePct,
            enemyEpDrain = enemyEpDrain,
            critBonusPct = critBonusPct,
        )
    }

    private fun seasonForRangerId(rangerId: String): RangerSeason = when {
        rangerId.startsWith("mmpr_") -> RangerSeason.MMPR
        rangerId.startsWith("dino_") -> RangerSeason.DINO_THUNDER
        rangerId.startsWith("spd_") -> RangerSeason.SPD
        rangerId.startsWith("ninja_") -> RangerSeason.NINJA_STORM
        rangerId.startsWith("mystic_") -> RangerSeason.MYSTIC_FORCE
        rangerId.startsWith("in_space_") -> RangerSeason.IN_SPACE
        rangerId.startsWith("alien_") -> RangerSeason.ALIEN
        rangerId.startsWith("jungle_") -> RangerSeason.JUNGLE_FURY
        rangerId.startsWith("zeo_") -> RangerSeason.ZEO
        rangerId.startsWith("turbo_") || rangerId == "ranger_phantom" -> RangerSeason.TURBO
        rangerId == "ranger_titanium" -> RangerSeason.LIGHTSPEED_RESCUE
        rangerId.startsWith("time_force_") -> RangerSeason.TIME_FORCE
        else -> RangerSeason.MMPR
    }

    private fun gridPower(
        rangerId: String,
        name: String,
        style: MoveStyle,
        range: MoveRange,
        epCost: Int = 35,
        multiplier: Float,
        hitCount: Int = 1,
        vfxStyle: GridPowerVfxStyle,
        statusEffect: StatusEffectType? = null,
        statusDuration: Int = 0,
        healTeamPercent: Float = 0f,
        supportKind: SupportKind? = null,
        teamBuffStatus: StatusEffectType? = null,
        teamBuffDuration: Int = 0,
        teamBarrierPercent: Float = 0f,
        teamEpBonus: Int = 0,
        cleanseTeamDebuffs: Boolean = false,
        armorIgnorePct: Float = 0f,
        enemyEpDrain: Int = 0,
        critBonusPct: Int = 0,
        description: String,
    ): RangerMoveDef = RangerMoveDef(
        id = "${rangerId}_m2",
        slotIndex = GRID_POWER_SLOT,
        name = name,
        style = style,
        range = range,
        epCost = epCost,
        epGain = 0,
        multiplier = multiplier,
        hitCount = hitCount,
        unlockStars = 1,
        statusEffect = statusEffect,
        statusDuration = statusDuration,
        healTeamPercent = healTeamPercent,
        supportKind = supportKind,
        description = description,
        isGridPower = true,
        gridPowerVfxStyle = vfxStyle,
        teamBuffStatus = teamBuffStatus,
        teamBuffDuration = teamBuffDuration,
        teamBarrierPercent = teamBarrierPercent,
        teamEpBonus = teamEpBonus,
        cleanseTeamDebuffs = cleanseTeamDebuffs,
        armorIgnorePct = armorIgnorePct,
        enemyEpDrain = enemyEpDrain,
        critBonusPct = critBonusPct,
        bonusUltEnergy = 6,
    )

    private val moveKits: Map<String, List<RangerMoveDef>> = mapOf(
        // ==================== MIGHTY MORPHIN (6) ====================
        "mmpr_red" to listOf(
            coreMove("mmpr_red", 0, "Blade Blaster Burst", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.02f, hitCount = 2,
                description = "Twin laser shots tagging any enemy tile (+20 EP)."),
            coreMove("mmpr_red", 1, "Tyranno Power Cleave", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.62f, hitCount = 2,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                description = "2-hit Power Sword thrust piercing a lane and shattering armor (2t)."),
            gridPower("mmpr_red", "Tyrannosaurus Morphin Roar", MoveStyle.MELEE, MoveRange.ALL_ENEMIES, 35, 2.08f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.TYRANNO_FLARE, statusEffect = StatusEffectType.BURN, statusDuration = 2,
                teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2,
                description = "Grid Power: 3-hit crimson Tyranno shockwave scorching all enemies (Burn 2t) and rallying the squad with ATK Up (2t)."),
        ),

        "mmpr_green" to listOf(
            coreMove("mmpr_green", 0, "Dragon Kick Flurry", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.08f, hitCount = 3,
                critBonusPct = 8,
                description = "3-hit martial arts combo striking the frontline with heightened crit (+20 EP)."),
            coreMove("mmpr_green", 1, "Dragon Dagger Melody", MoveStyle.RANGED, MoveRange.RANGED_ANY, 20, 0, 1.42f, hitCount = 1,
                statusEffect = StatusEffectType.SLEEP, statusDuration = 2,
                description = "Enchanted flute wave hitting any slot and lulling the foe to Sleep (2t)."),
            gridPower("mmpr_green", "Emerald Dragon Resonance", MoveStyle.RANGED, MoveRange.RANGED_ROW, 35, 2.28f, hitCount = 2,
                vfxStyle = GridPowerVfxStyle.DRAGON_RESONANCE, statusEffect = StatusEffectType.STUN, statusDuration = 1,
                teamBarrierPercent = 0.14f,
                description = "Grid Power: 2-hit Dragonzord harmonic beam blasting a full lane (Stun 1t) while projecting an Emerald Dragon barrier (14% HP)."),
        ),

        "mmpr_blue" to listOf(
            coreMove("mmpr_blue", 0, "Tricera Lance Pulse", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 22, 0.98f, hitCount = 2,
                description = "2-hit calibrated cobalt energy lance volley (+22 EP)."),
            coreMove("mmpr_blue", 1, "Morphin Matrix Shield", MoveStyle.SUPPORT, MoveRange.ALLY_ALL, 20, 0, 0f,
                statusEffect = StatusEffectType.DEF_UP, statusDuration = 2, supportKind = SupportKind.ALLY_BUFF,
                teamBarrierPercent = 0.14f, cleanseTeamDebuffs = true,
                description = "Projects Billy's tactical matrix: cleanses 1 debuff, adds 14% HP barrier & DEF Up (2t) to all allies."),
            gridPower("mmpr_blue", "Tricera Ion Arc", MoveStyle.RANGED, MoveRange.RANGED_COLUMN, 35, 1.98f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.TRICERA_ARC, statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2,
                teamEpBonus = 15,
                description = "Grid Power: 3-hit electromagnetic column surge inflicting Energy Disruption (2t) while transferring +15 EP to all allies."),
        ),

        "mmpr_ninjor" to listOf(
            coreMove("mmpr_ninjor", 0, "Temple Katana Flurry", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.08f, hitCount = 3,
                description = "3-hit sacred katana blitz against the frontline (+20 EP)."),
            coreMove("mmpr_ninjor", 1, "Cloud Mist Palm", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.56f, hitCount = 2,
                statusEffect = StatusEffectType.SLEEP, statusDuration = 2,
                description = "2-hit mystic cloud strike piercing a lane and inflicting Sleep (2t)."),
            gridPower("mmpr_ninjor", "Battle Mode Temple Cyclone", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 35, 2.42f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.TEMPLE_GALE, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                armorIgnorePct = 0.28f,
                description = "Grid Power: 4-hit Battle Mode katana vortex ignoring 28% DEF and shredding a full lane's armor (2t)."),
        ),

        "mmpr_white" to listOf(
            coreMove("mmpr_white", 0, "Saba Fang Slash", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.06f, hitCount = 2,
                description = "2-hit tiger-saber cleave against frontline enemies (+20 EP)."),
            coreMove("mmpr_white", 1, "Saba Eye Beam", MoveStyle.RANGED, MoveRange.RANGED_ROW, 20, 0, 1.56f, hitCount = 2,
                statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2,
                description = "2-hit radiant eye-laser across a lane blinding enemy optics (Accuracy Down 2t)."),
            gridPower("mmpr_white", "White Light Sovereignty", MoveStyle.MELEE, MoveRange.ALL_ENEMIES, 35, 2.02f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.WHITE_TIGER_BEAM, statusEffect = StatusEffectType.WEAKEN, statusDuration = 2,
                cleanseTeamDebuffs = true, teamBuffStatus = StatusEffectType.SHIELD, teamBuffDuration = 2,
                description = "Grid Power: 3-hit White Light wave weakening all foes (2t), cleansing squad debuffs, and granting Grid Shield (2t)."),
        ),

        "mmpr_pink" to listOf(
            coreMove("mmpr_pink", 0, "Power Bow Snap Shot", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.04f, hitCount = 2,
                critBonusPct = 10,
                description = "2-hit acrobatic laser arrow volley targeting any enemy tile (+20 EP, +10% Crit)."),
            coreMove("mmpr_pink", 1, "Ptera Aero Flank", MoveStyle.RANGED, MoveRange.RANGED_ANY, 20, 0, 1.58f, hitCount = 3,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, armorIgnorePct = 0.15f,
                description = "3-hit diving precision arrows cracking a priority target's armor (2t)."),
            gridPower("mmpr_pink", "Pterodactyl Skyfall Volley", MoveStyle.RANGED, MoveRange.RANGED_COLUMN, 35, 2.24f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.PTERA_VOLLEY, statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2,
                teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 2,
                description = "Grid Power: 4-hit aerial plasma arrow rain across a column (Accuracy Down 2t) and boosting squad Evasion Up (2t)."),
        ),

        // ==================== DINO THUNDER (4) ====================
        "dino_red" to listOf(
            coreMove("dino_red", 0, "Thundermax Rapid", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.02f, hitCount = 2,
                description = "2-hit Dino laser burst hitting any enemy slot (+20 EP)."),
            coreMove("dino_red", 1, "Super Dino Blitz", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.66f, hitCount = 3,
                statusEffect = StatusEffectType.BURN, statusDuration = 2,
                description = "3-hit hyper-speed Tyranno Staff blitz searing a full lane (Burn 2t)."),
            gridPower("dino_red", "Tyranno Magma Eruption", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.22f, hitCount = 2,
                vfxStyle = GridPowerVfxStyle.TRIASSIC_ERUPTION, statusEffect = StatusEffectType.BURN, statusDuration = 3,
                armorIgnorePct = 0.18f,
                description = "Grid Power: 2-hit volcanic Tyranno Staff eruption scorching all foes (Burn 3t) and piercing 18% DEF."),
        ),

        "dino_black" to listOf(
            coreMove("dino_black", 0, "Brachio Staff Guard", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.00f, hitCount = 1,
                teamBarrierPercent = 0.08f,
                description = "Disciplined staff blow generating a frontline energy guard (8% HP self/ally barrier, +20 EP)."),
            coreMove("dino_black", 1, "Earth-Wave Breaker", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.56f, hitCount = 2,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                description = "2-hit tectonic tremor crashing through front & back tiles with Armor Break (2t)."),
            gridPower("dino_black", "Brachio Prime Tremor", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 1.94f, hitCount = 2,
                vfxStyle = GridPowerVfxStyle.BRACHIO_QUAKE, statusEffect = StatusEffectType.WEAKEN, statusDuration = 2,
                healTeamPercent = 0.16f, teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 2,
                description = "Grid Power: Ancient Dino Gem shockwave weakening all foes (2t), healing the squad 16% HP, and raising DEF Up (2t)."),
        ),

        "dino_yellow" to listOf(
            coreMove("dino_yellow", 0, "Ptera Grip Flurry", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.04f, hitCount = 3,
                description = "3-hit twin sonic-blade slash against frontline foes (+20 EP)."),
            coreMove("dino_yellow", 1, "Acoustic Stun Pulse", MoveStyle.RANGED, MoveRange.RANGED_ANY, 20, 0, 1.48f, hitCount = 2,
                statusEffect = StatusEffectType.STUN, statusDuration = 1,
                description = "2-hit focused Ptera scream wave stunning any target on the grid (1t)."),
            gridPower("dino_yellow", "Ptera Sonic Hyperwave", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.06f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.SONIC_SCREAM, statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2,
                teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 2,
                description = "Grid Power: 3-hit resonant sonic shockwave disrupting enemy EP (2t) while granting squad Evasion Up (2t)."),
        ),

        "dino_white" to listOf(
            coreMove("dino_white", 0, "Drago Quill Slash", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.08f, hitCount = 2,
                critBonusPct = 12,
                description = "2-hit razor Drago Sword ambush strike (+20 EP, +12% Crit)."),
            coreMove("dino_white", 1, "Camouflage Ambush", MoveStyle.RANGED, MoveRange.RANGED_ANY, 20, 0, 1.62f, hitCount = 3,
                statusEffect = StatusEffectType.POISON, statusDuration = 2, critBonusPct = 15,
                description = "3-hit invisible laser-quill salvo targeting any tile with venom charge (Poison 2t)."),
            gridPower("dino_white", "White Drago Laser Arrows", MoveStyle.RANGED, MoveRange.RANGED_ROW, 35, 2.38f, hitCount = 5,
                vfxStyle = GridPowerVfxStyle.DRAGO_QUILLS, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                armorIgnorePct = 0.25f, critBonusPct = 18,
                description = "Grid Power: 5-hit lethal Drago Laser Arrow barrage piercing a lane with 25% Armor Ignore & Armor Break (2t)."),
        ),

        // ==================== S.P.D. (4) ====================
        "spd_red" to listOf(
            coreMove("spd_red", 0, "Delta Blaster Twin-Shot", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.04f, hitCount = 2,
                description = "2-hit rapid plasma sidearm shots targeting any enemy tile (+20 EP)."),
            coreMove("spd_red", 1, "SWAT Baton Breach", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.56f, hitCount = 3,
                statusEffect = StatusEffectType.STUN, statusDuration = 1,
                description = "3-hit phase-walk breach piercing a lane and stunning foes (1t)."),
            gridPower("spd_red", "Delta Enforcer Overclock", MoveStyle.RANGED, MoveRange.RANGED_COLUMN, 35, 2.28f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.DELTA_ENFORCER, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                enemyEpDrain = 20,
                description = "Grid Power: 4-hit SWAT Enforcer plasma salvo across a column, draining 20 enemy EP and breaking armor (2t)."),
        ),

        "spd_shadow" to listOf(
            coreMove("spd_shadow", 0, "Shadow Edge", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.10f, hitCount = 2,
                critBonusPct = 10,
                description = "2-hit lightning Shadow Saber draw (+20 EP, +10% Crit)."),
            coreMove("spd_shadow", 1, "100-Slash Shadow Blitz", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.74f, hitCount = 5,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                description = "5-hit afterimage saber storm slicing through front & back guards (Armor Break 2t)."),
            gridPower("spd_shadow", "Sirian Containment Verdict", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 35, 2.48f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.JUDGMENT_EXECUTION, statusEffect = StatusEffectType.STUN, statusDuration = 1,
                armorIgnorePct = 0.30f, critBonusPct = 15,
                description = "Grid Power: 4-hit decisive Judgment execution ignoring 30% DEF across a lane with Stun (1t)."),
        ),

        "spd_blue" to listOf(
            coreMove("spd_blue", 0, "Delta Containment Bolt", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.00f, hitCount = 2,
                description = "2-hit precision S.P.D. blaster lock-on (+20 EP)."),
            coreMove("spd_blue", 1, "Hardlight Aegis Wall", MoveStyle.SUPPORT, MoveRange.ALLY_ALL, 20, 0, 0f,
                statusEffect = StatusEffectType.SHIELD, statusDuration = 2, supportKind = SupportKind.ALLY_BUFF,
                teamBarrierPercent = 0.18f,
                description = "Projects Sky's hardlight forcefield granting 18% HP Barrier & Grid Shield (2t) to all allies."),
            gridPower("spd_blue", "Aegis Delta Lockdown", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 1.98f, hitCount = 2,
                vfxStyle = GridPowerVfxStyle.AEGIS_CONTAINMENT, statusEffect = StatusEffectType.WEAKEN, statusDuration = 2,
                enemyEpDrain = 18, teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 2,
                description = "Grid Power: 2-hit hardlight grid dome draining 18 enemy EP, applying Weaken (2t), and granting squad DEF Up (2t)."),
        ),

        "spd_green" to listOf(
            coreMove("spd_green", 0, "Psychometric Pulse", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 22, 1.00f, hitCount = 2,
                description = "2-hit aura-tracking plasma shots scanning enemy weak points (+22 EP)."),
            coreMove("spd_green", 1, "Aura Tactical Sync", MoveStyle.SUPPORT, MoveRange.ALLY_ALL, 20, 0, 0f,
                statusEffect = StatusEffectType.ATK_UP, statusDuration = 2, supportKind = SupportKind.ALLY_BUFF,
                healTeamPercent = 0.14f, teamEpBonus = 14,
                description = "Bridge's aura sync restores 14% HP, +14 EP, and ATK Up (2t) to the entire squad."),
            gridPower("spd_green", "Emerald Aura Overcharge", MoveStyle.RANGED, MoveRange.RANGED_ROW, 35, 2.04f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.PSYCHOMETRIC_PULSE, statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2,
                cleanseTeamDebuffs = true, teamEpBonus = 12,
                description = "Grid Power: 3-hit aura wave disrupting a lane's EP (2t), cleansing squad debuffs, and granting +12 team EP."),
        ),

        // ==================== NINJA STORM (6) ====================
        "ninja_red" to listOf(
            coreMove("ninja_red", 0, "Hawk Blaster Burst", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.04f, hitCount = 2,
                critBonusPct = 8,
                description = "2-hit compressed wind blasts from Shane's Hawk Blaster targeting any grid slot (+20 EP, +8% Crit)."),
            coreMove("ninja_red", 1, "Wind Ninja Cyclone Slash", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.62f, hitCount = 3,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                description = "3-hit air-walking Ninja Sword spiral slicing through front & back tiles (Armor Break 2t)."),
            gridPower("ninja_red", "Wind Hawk Gale Storm", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.22f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.FIRESTORM_CYCLONE, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 2,
                description = "Grid Power: Power of Air! 3-hit scarlet hawk cyclone tearing through every foe (Armor Break 2t) and lifting squad Evasion Up (2t)."),
        ),

        "ninja_blue" to listOf(
            coreMove("ninja_blue", 0, "Sonic Fin Jet", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 22, 1.00f, hitCount = 2,
                description = "2-hit pressurized Sonic Fin water blades hitting any slot (+22 EP)."),
            coreMove("ninja_blue", 1, "Tidal Ninja Flow", MoveStyle.SUPPORT, MoveRange.ALLY_ALL, 20, 0, 0f,
                statusEffect = StatusEffectType.DEF_UP, statusDuration = 2, supportKind = SupportKind.ALLY_BUFF,
                healTeamPercent = 0.15f, cleanseTeamDebuffs = true, teamEpBonus = 10,
                description = "Power of Water! Tori restores 15% HP, cleanses squad debuffs, grants DEF Up (2t) & +10 EP."),
            gridPower("ninja_blue", "Dolphin Tidal Vortex", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.04f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.DOLPHIN_TIDAL_VORTEX, statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2,
                healTeamPercent = 0.12f, cleanseTeamDebuffs = true,
                description = "Grid Power: 3-hit surging dolphin tsunami blinding all enemies (Accuracy Down 2t), cleansing debuffs, and healing allies 12% HP."),
        ),

        "ninja_crimson" to listOf(
            coreMove("ninja_crimson", 0, "Crimson Blaster Salvo", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.06f, hitCount = 2,
                critBonusPct = 10,
                description = "2-hit crimson thunder blaster bolts scorching any target (+20 EP, +10% Crit)."),
            coreMove("ninja_crimson", 1, "Horned Beetle Charge", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.68f, hitCount = 2,
                statusEffect = StatusEffectType.BURN, statusDuration = 2, armorIgnorePct = 0.16f,
                description = "2-hit armored rhinoceros-horn ram piercing a lane with 16% Armor Ignore and Burn (2t)."),
            gridPower("ninja_crimson", "Crimson Thunder Horn Cataclysm", MoveStyle.MELEE, MoveRange.RANGED_ROW, 35, 2.34f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.CRIMSON_BEETLE_HORN, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                armorIgnorePct = 0.24f, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2,
                description = "Grid Power: 4-hit scarlet beetle-horn shockwave piercing 24% DEF across a lane (Armor Break 2t) and empowering squad ATK Up (2t)."),
        ),

        "ninja_navy" to listOf(
            coreMove("ninja_navy", 0, "Thunder Staff Spark", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.02f, hitCount = 1,
                description = "High-voltage polearm bolt hitting any enemy slot (+20 EP)."),
            coreMove("ninja_navy", 1, "Navy Antler Crusher", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.64f, hitCount = 2,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                description = "2-hit armored stag-horn charge piercing a lane with Armor Break (2t)."),
            gridPower("ninja_navy", "Megavolt Stag Tempest", MoveStyle.RANGED, MoveRange.RANGED_COLUMN, 35, 2.26f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.MEGAVOLT_SURGE, statusEffect = StatusEffectType.STUN, statusDuration = 1,
                enemyEpDrain = 15,
                description = "Grid Power: 3-hit forked thunder strike across a column, draining 15 EP and applying Stun (1t)."),
        ),

        "ninja_yellow" to listOf(
            coreMove("ninja_yellow", 0, "Earth Shuriken Toss", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.00f, hitCount = 2,
                description = "2-hit stone-edged ninja discs hitting any grid slot (+20 EP)."),
            coreMove("ninja_yellow", 1, "Lion Hammer Quake", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 20, 0, 1.60f, hitCount = 1,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, teamBarrierPercent = 0.12f,
                description = "Heavy Lion Hammer slam breaking frontline armor (2t) and hardening a 12% earth barrier."),
            gridPower("ninja_yellow", "Subterranean Lion Fissure", MoveStyle.MELEE, MoveRange.ALL_ENEMIES, 35, 2.12f, hitCount = 2,
                vfxStyle = GridPowerVfxStyle.LION_FISSURE, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 2,
                description = "Grid Power: 2-hit seismic fault eruption cracking every foe's armor (2t) while granting squad DEF Up (2t)."),
        ),

        "ninja_green" to listOf(
            coreMove("ninja_green", 0, "Samurai Iaido Draw", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.08f, hitCount = 2,
                critBonusPct = 10,
                description = "2-hit lightning Samurai Saber flash cut (+20 EP, +10% Crit)."),
            coreMove("ninja_green", 1, "Lightning Riff Wave", MoveStyle.RANGED, MoveRange.RANGED_ROW, 20, 0, 1.56f, hitCount = 3,
                statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2,
                description = "3-hit electric guitar shockwave disrupting enemy EP along a full lane (2t)."),
            gridPower("ninja_green", "Samurai Storm Cyclone", MoveStyle.MELEE, MoveRange.RANGED_COLUMN, 35, 2.34f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.SAMURAI_SHREDDER, statusEffect = StatusEffectType.STUN, statusDuration = 1,
                critBonusPct = 15, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2,
                description = "Grid Power: 4-hit Green Samurai cyclone cleaving a column (Stun 1t) and surging squad ATK Up (2t)."),
        ),

        // ==================== MYSTIC FORCE (4) ====================
        "mystic_red" to listOf(
            coreMove("mystic_red", 0, "Magi Spark Bolt", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.02f, hitCount = 2,
                description = "2-hit rune-charged Magi Staff bolts striking any tile (+20 EP)."),
            coreMove("mystic_red", 1, "Phoenix Blade Waltz", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.64f, hitCount = 3,
                statusEffect = StatusEffectType.BURN, statusDuration = 2,
                description = "3-hit flame-wreathed sword dance piercing a lane with Burn (2t)."),
            gridPower("mystic_red", "Legend Phoenix Inferno", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.26f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.PHOENIX_INFERNO, statusEffect = StatusEffectType.BURN, statusDuration = 3,
                teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2,
                description = "Grid Power: 3-hit mythic phoenix blaze igniting all 6 enemy slots (Burn 3t) and empowering allies with ATK Up (2t)."),
        ),

        "mystic_gold" to listOf(
            coreMove("mystic_gold", 0, "Solaris Laser Lamp", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 22, 1.00f, hitCount = 2,
                description = "2-hit radiant lamp beam striking any grid tile (+22 EP)."),
            coreMove("mystic_gold", 1, "Golden Knight Lance", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.56f, hitCount = 2,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                description = "2-hit solar lance thrust piercing a lane and fracturing armor (2t)."),
            gridPower("mystic_gold", "Astral Dawn Sanctuary", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 1.88f, hitCount = 1,
                vfxStyle = GridPowerVfxStyle.SOLARIS_SANCTUARY, statusEffect = StatusEffectType.SLEEP, statusDuration = 1,
                healTeamPercent = 0.22f, cleanseTeamDebuffs = true,
                description = "Grid Power: Radiant dawn spell dealing AoE Sleep (1t), healing all allies 22% HP, and cleansing squad debuffs."),
        ),

        "mystic_green" to listOf(
            coreMove("mystic_green", 0, "Briar Thorn Bolt", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.00f, hitCount = 2,
                description = "2-hit enchanted vine thorns striking any enemy tile (+20 EP)."),
            coreMove("mystic_green", 1, "Magi Vine Axe Cleave", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 20, 0, 1.58f, hitCount = 2,
                statusEffect = StatusEffectType.POISON, statusDuration = 2,
                description = "2-hit Minotaur axe chop afflicting the frontline with Briar Poison (2t)."),
            gridPower("mystic_green", "Minotaur Verdant Wrath", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.04f, hitCount = 2,
                vfxStyle = GridPowerVfxStyle.VERDANT_WRATH, statusEffect = StatusEffectType.POISON, statusDuration = 3,
                healTeamPercent = 0.16f, teamBarrierPercent = 0.10f,
                description = "Grid Power: 2-hit forest root eruption poisoning all enemies (3t) while healing 16% HP & shielding allies (10%)."),
        ),

        "mystic_blue" to listOf(
            coreMove("mystic_blue", 0, "Mermaid Tidal Bolt", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 22, 0.98f, hitCount = 2,
                description = "2-hit hydro-rune jets striking any enemy slot (+22 EP)."),
            coreMove("mystic_blue", 1, "Mermaid Healing Tide", MoveStyle.SUPPORT, MoveRange.ALLY_ALL, 20, 0, 0f,
                statusEffect = StatusEffectType.DEF_UP, statusDuration = 2, supportKind = SupportKind.ALLY_BUFF,
                healTeamPercent = 0.20f, cleanseTeamDebuffs = true,
                description = "Soothing Mystic Mermaid wave healing the squad 20% HP, cleansing debuffs, and granting DEF Up (2t)."),
            gridPower("mystic_blue", "Abyssal Mermaid Deluge", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 1.98f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.TIDAL_DELUGE, statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2,
                healTeamPercent = 0.14f, teamEpBonus = 12,
                description = "Grid Power: 3-hit tidal surge impairing enemy accuracy (2t), healing the squad 14% HP, and restoring +12 team EP."),
        ),

        // ==================== IN SPACE (4) ====================
        "in_space_blue" to listOf(
            coreMove("in_space_blue", 0, "Astro Blaster Bolt", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.04f, hitCount = 2,
                description = "2-hit orbital plasma shots hitting any tile (+20 EP)."),
            coreMove("in_space_blue", 1, "Astro Axe Cyclone", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.62f, hitCount = 2,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                description = "2-hit spinning Astro Axe cleave piercing a lane with Armor Break (2t)."),
            gridPower("in_space_blue", "Megaship Telemetry Overdrive", MoveStyle.RANGED, MoveRange.RANGED_ROW, 35, 2.26f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.ASTRO_OVERDRIVE, statusEffect = StatusEffectType.STUN, statusDuration = 1,
                teamEpBonus = 14,
                description = "Grid Power: 3-hit orbital beam lane lock-on inflicting Stun (1t) and routing +14 EP to all allies."),
        ),

        "in_space_red" to listOf(
            coreMove("in_space_red", 0, "KO-35 Telekinetic Shot", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.04f, hitCount = 2,
                description = "2-hit Astro Blaster shots guided by telekinetic lock-on (+20 EP)."),
            coreMove("in_space_red", 1, "Spiral Saber Bore", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.68f, hitCount = 3,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, armorIgnorePct = 0.16f,
                description = "3-hit spinning Spiral Saber drill piercing a lane with Armor Break (2t)."),
            gridPower("in_space_red", "Spiral Booster Vortex", MoveStyle.MELEE, MoveRange.ALL_ENEMIES, 35, 2.30f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.SPIRAL_VORTEX, statusEffect = StatusEffectType.BURN, statusDuration = 2,
                critBonusPct = 12,
                description = "Grid Power: 4-hit Booster Mode Spiral Saber vortex scorching all 6 enemy slots (+12% Crit, Burn 2t)."),
        ),

        "in_space_black" to listOf(
            coreMove("in_space_black", 0, "Lunar Lance Guard", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.02f, hitCount = 2,
                description = "2-hit disciplined Lunar Lance thrust against the frontline (+20 EP)."),
            coreMove("in_space_black", 1, "Orbital Phalanx Sweep", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.54f, hitCount = 2,
                statusEffect = StatusEffectType.WEAKEN, statusDuration = 2, teamBarrierPercent = 0.12f,
                description = "2-hit polearm sweep weakening a lane (2t) while reinforcing a 12% barrier."),
            gridPower("in_space_black", "Lunar Crescent Phalanx", MoveStyle.MELEE, MoveRange.RANGED_COLUMN, 35, 2.08f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.LUNAR_PHALANX, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                teamBuffStatus = StatusEffectType.SHIELD, teamBuffDuration = 2, teamBarrierPercent = 0.14f,
                description = "Grid Power: 3-hit crescent shockwave breaking a column's armor (2t) and wrapping allies in Grid Shield + 14% Barrier."),
        ),

        "in_space_silver" to listOf(
            coreMove("in_space_silver", 0, "Silverizer Rapid Mode", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.06f, hitCount = 3,
                critBonusPct = 10,
                description = "3-hit hyper-velocity Silverizer blaster burst (+20 EP, +10% Crit)."),
            coreMove("in_space_silver", 1, "Silverizer Saber Dash", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.70f, hitCount = 3,
                statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2,
                description = "3-hit blade-mode dash piercing a lane and inflicting Energy Disruption (2t)."),
            gridPower("in_space_silver", "Super Silverizer Hypernova", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.34f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.SUPER_SILVER_NOVA, statusEffect = StatusEffectType.STUN, statusDuration = 1,
                armorIgnorePct = 0.22f, critBonusPct = 14,
                description = "Grid Power: 4-hit KO-35 dual-mode beam storm piercing 22% DEF across all foes with Stun (1t)."),
        ),

        // ==================== ALIEN RANGERS OF AQUITAR (5) ====================
        "alien_white" to listOf(
            coreMove("alien_white", 0, "Aquitian Saber Slash", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.04f, hitCount = 2,
                description = "2-hit fluid Aquitian Saber cut against frontline foes (+20 EP)."),
            coreMove("alien_white", 1, "Aquitar Fountain Grace", MoveStyle.SUPPORT, MoveRange.ALLY_ALL, 20, 0, 0f,
                statusEffect = StatusEffectType.SHIELD, statusDuration = 2, supportKind = SupportKind.ALLY_BUFF,
                healTeamPercent = 0.16f, cleanseTeamDebuffs = true,
                description = "Delphine's pure-water blessing heals allies 16% HP, cleanses debuffs, and raises Grid Shield (2t)."),
            gridPower("alien_white", "Sovereign Tide Convergence", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.02f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.AQUITAR_TIDE, statusEffect = StatusEffectType.WEAKEN, statusDuration = 2,
                teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2, healTeamPercent = 0.12f,
                description = "Grid Power: 3-hit Aquitian tidal surge weakening all enemies (2t), healing 12% HP, and granting squad ATK Up (2t)."),
        ),

        "alien_red" to listOf(
            coreMove("alien_red", 0, "Aquitian Saber Cut", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.06f, hitCount = 2,
                description = "2-hit scalding steam-edge Aquitian Saber strikes (+20 EP)."),
            coreMove("alien_red", 1, "Shogun Heat Thrust", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.64f, hitCount = 3,
                statusEffect = StatusEffectType.BURN, statusDuration = 2,
                description = "3-hit blazing hydro-thermal thrust piercing a lane with Burn (2t)."),
            gridPower("alien_red", "Crimson Shogun Scald", MoveStyle.MELEE, MoveRange.RANGED_COLUMN, 35, 2.28f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.SHOGUN_BLAZE, statusEffect = StatusEffectType.BURN, statusDuration = 3,
                armorIgnorePct = 0.20f,
                description = "Grid Power: 3-hit superheated Shogun wave sweeping an entire column (Burn 3t, 20% Armor Ignore)."),
        ),

        "alien_blue" to listOf(
            coreMove("alien_blue", 0, "Aquitian Ninja Star Toss", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 22, 1.00f, hitCount = 2,
                description = "2-hit spinning Aquitian Ninja Stars reaching any tile (+22 EP)."),
            coreMove("alien_blue", 1, "Aquitar Pulse Suppressor", MoveStyle.RANGED, MoveRange.RANGED_ROW, 20, 0, 1.46f, hitCount = 2,
                statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2, enemyEpDrain = 15,
                description = "2-hit hydro-static wave draining 15 EP & disrupting energy along a lane (2t)."),
            gridPower("alien_blue", "Aquitar Hydro Matrix", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 1.98f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.HYDRO_MATRIX, statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2,
                teamEpBonus = 16,
                description = "Grid Power: 3-hit hydro refraction storm blinding all foes (Accuracy Down 2t) and restoring +16 EP to all allies."),
        ),

        "alien_yellow" to listOf(
            coreMove("alien_yellow", 0, "Aquitian Ninja Star Volley", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.04f, hitCount = 2,
                critBonusPct = 8,
                description = "2-hit razor Aquitian Ninja Stars targeting any grid tile (+20 EP)."),
            coreMove("alien_yellow", 1, "Refraction Snipe", MoveStyle.RANGED, MoveRange.RANGED_ANY, 20, 0, 1.66f, hitCount = 2,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, critBonusPct = 14,
                description = "2-hit pinpoint star throw cracking any target's armor (2t, +14% Crit)."),
            gridPower("alien_yellow", "Solar Prism Lance", MoveStyle.RANGED, MoveRange.RANGED_ROW, 35, 2.34f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.PRISM_LANCE, statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2,
                armorIgnorePct = 0.24f, critBonusPct = 15,
                description = "Grid Power: 3-hit focused Aquitian shuriken storm cutting through a lane with 24% Armor Ignore & Accuracy Down (2t)."),
        ),

        "alien_black" to listOf(
            coreMove("alien_black", 0, "Aquitian Fist Combo", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.08f, hitCount = 3,
                critBonusPct = 10,
                description = "3-hit shadow shinobi Aquitian Fist strikes (+20 EP, +10% Crit)."),
            coreMove("alien_black", 1, "Ink Mirage Ambush", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.60f, hitCount = 3,
                statusEffect = StatusEffectType.POISON, statusDuration = 2,
                description = "3-hit deep-trench shadow strike piercing a lane with Poison (2t)."),
            gridPower("alien_black", "Abyssal Shinobi Mirage", MoveStyle.MELEE, MoveRange.RANGED_COLUMN, 35, 2.32f, hitCount = 5,
                vfxStyle = GridPowerVfxStyle.ABYSSAL_MIRAGE, statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2,
                teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 2, critBonusPct = 15,
                description = "Grid Power: 5-hit phantom strike across an enemy column (Accuracy Down 2t) while cloaking allies in Evasion Up (2t)."),
        ),

        // ==================== BATTLE TOWER EXCLUSIVES (2) ====================
        "jungle_purple" to listOf(
            coreMove("jungle_purple", 0, "Muay Thai Claw Strike", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.10f, hitCount = 3,
                critBonusPct = 12,
                description = "3-hit RJ Muay Thai knee & close-range claw barrage (+20 EP, +12% Crit)."),
            coreMove("jungle_purple", 1, "Violet Claw Rend", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.68f, hitCount = 3,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                description = "3-hit close-range martial claw slash piercing front & back foes with Armor Break (2t)."),
            gridPower("jungle_purple", "Wolf Morpher Spirit Beam", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.34f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.WOLF_SPIRIT_HOWL, statusEffect = StatusEffectType.WEAKEN, statusDuration = 2,
                critBonusPct = 18, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2,
                description = "Grid Power: 4-hit Wolf Morpher blaster mode wave unleashing the Violet Wolf Spirit across all foes (Weaken 2t, +18% Crit) and empowering allies with ATK Up (2t)."),
        ),

        "zeo_gold" to listOf(
            coreMove("zeo_gold", 0, "Golden Power Staff Arc", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 22, 1.08f, hitCount = 2,
                description = "2-hit Triforian relic sweeps radiating Zeo lightning (+22 EP)."),
            coreMove("zeo_gold", 1, "King of Gold Decree", MoveStyle.RANGED, MoveRange.RANGED_ROW, 20, 0, 1.64f, hitCount = 3,
                statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2, enemyEpDrain = 15,
                description = "3-hit golden pyramid beam draining 15 EP & disrupting a lane (2t)."),
            gridPower("zeo_gold", "Golden Rush Sovereign", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.36f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.ZEO_SOVEREIGN, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2, teamBarrierPercent = 0.14f,
                description = "Grid Power: 4-hit Zeo Crystal lightning cataclysm breaking all armor (2t), raising ATK Up (2t) & 14% Squad Barrier."),
        ),

        AuricConquerorRules.RANGER_ID to listOf(
            coreMove(AuricConquerorRules.RANGER_ID, 0, "Sword of Auric Cleave", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 22, 1.09f, hitCount = 2,
                description = "2-hit sweeping Majin Saber strike cleaving the frontline (+22 EP)."),
            coreMove(AuricConquerorRules.RANGER_ID, 1, "Tiki Mantle Counter-Slam", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.64f, hitCount = 3,
                statusEffect = StatusEffectType.WEAKEN, statusDuration = 2, teamBuffStatus = StatusEffectType.SHIELD, teamBuffDuration = 2,
                description = "3-hit armored stone-mantle rush weakening enemy lane power (2t) and raising Grid Shield (2t)."),
            gridPower(AuricConquerorRules.RANGER_ID, "Golden Key Awakening Seal", MoveStyle.MELEE, MoveRange.ALL_ENEMIES, 35, 2.34f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.AURIC_CONQUEROR_SLASH, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 2, teamBarrierPercent = 0.16f,
                description = "Grid Power: 4-hit Key of Auric chest-orb eruption breaking all armor (2t), granting DEF Up (2t) & 16% Squad Barrier."),
        ),

        // ==================== POWER RANGERS TURBO (6) ====================
        "turbo_red" to listOf(
            coreMove("turbo_red", 0, "Auto Blaster Ignition", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.04f, hitCount = 2,
                description = "2-hit redline plasma shots striking any enemy tile (+20 EP)."),
            coreMove("turbo_red", 1, "Turbo Lightning Slash", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.66f, hitCount = 3,
                statusEffect = StatusEffectType.BURN, statusDuration = 2,
                description = "3-hit high-RPM Lightning Sword blitz piercing a lane with Burn (2t)."),
            gridPower("turbo_red", "Redline Ignition Overdrive", MoveStyle.MELEE, MoveRange.ALL_ENEMIES, 35, 2.28f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.TURBO_IGNITION, statusEffect = StatusEffectType.BURN, statusDuration = 2,
                teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2,
                description = "Grid Power: 4-hit supercharged Turbo Lightning sweep igniting all foes (Burn 2t) and boosting squad ATK Up (2t)."),
        ),

        "turbo_blue" to listOf(
            coreMove("turbo_blue", 0, "Hand Blaster Twin-Pulse", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.04f, hitCount = 3,
                description = "3-hit acrobatic hydraulic blaster shots targeting any tile (+20 EP)."),
            coreMove("turbo_blue", 1, "Mountain Flip Kick", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.58f, hitCount = 3,
                statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2,
                description = "3-hit spinning martial kick blitz disrupting a lane's targeting (Accuracy Down 2t)."),
            gridPower("turbo_blue", "Mountain Blaster Drift", MoveStyle.RANGED, MoveRange.RANGED_COLUMN, 35, 2.22f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.MOUNTAIN_DRIFT, statusEffect = StatusEffectType.STUN, statusDuration = 1,
                teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 2,
                description = "Grid Power: 4-hit rapid drift salvo across a column (Stun 1t) while surging allies with Evasion Up (2t)."),
        ),

        "turbo_green" to listOf(
            coreMove("turbo_green", 0, "Turbo Cannon Shell", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.02f, hitCount = 1,
                teamBarrierPercent = 0.08f,
                description = "Heavy recoil ordnance shell bracing the squad with an 8% barrier (+20 EP)."),
            coreMove("turbo_green", 1, "Desert Fortress Barrage", MoveStyle.RANGED, MoveRange.RANGED_ROW, 20, 0, 1.56f, hitCount = 2,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                description = "2-hit siege plasma salvo smashing armor across a full lane (2t)."),
            gridPower("turbo_green", "Thunder Cannon Siege", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.10f, hitCount = 2,
                vfxStyle = GridPowerVfxStyle.DESERT_SIEGE, statusEffect = StatusEffectType.WEAKEN, statusDuration = 2,
                teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 2, teamBarrierPercent = 0.14f,
                description = "Grid Power: 2-hit heavy artillery strike weakening all foes (2t) while deploying DEF Up (2t) & 14% Barrier."),
        ),

        "turbo_yellow" to listOf(
            coreMove("turbo_yellow", 0, "Star Charger Jab", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.06f, hitCount = 3,
                critBonusPct = 8,
                description = "3-hit kinetic gauntlet jab combo against frontline targets (+20 EP)."),
            coreMove("turbo_yellow", 1, "Dune Star Uppercut", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.66f, hitCount = 2,
                statusEffect = StatusEffectType.STUN, statusDuration = 1,
                description = "2-hit rocket-propelled gauntlet uppercut piercing a lane with Stun (1t)."),
            gridPower("turbo_yellow", "Dune Star Kinetic Overdrive", MoveStyle.MELEE, MoveRange.RANGED_COLUMN, 35, 2.30f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.DUNE_OVERDRIVE, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                armorIgnorePct = 0.22f, critBonusPct = 12,
                description = "Grid Power: 4-hit super-torque kinetic shockwave tearing through a column (22% Armor Ignore, Armor Break 2t)."),
        ),

        "turbo_pink" to listOf(
            coreMove("turbo_pink", 0, "Wind Fire Arrow", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.04f, hitCount = 2,
                critBonusPct = 10,
                description = "2-hit slipstream energy arrows targeting any tile (+20 EP, +10% Crit)."),
            coreMove("turbo_pink", 1, "Aero Slipstream Lock", MoveStyle.RANGED, MoveRange.RANGED_ANY, 20, 0, 1.62f, hitCount = 3,
                statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2, enemyEpDrain = 12,
                description = "3-hit wind-charged bow shot draining 12 EP and inflicting Energy Disruption (2t)."),
            gridPower("turbo_pink", "Turbo Slipstream Gale", MoveStyle.RANGED, MoveRange.RANGED_ROW, 35, 2.26f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.SLIPSTREAM_GALE, statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2,
                cleanseTeamDebuffs = true, teamEpBonus = 12,
                description = "Grid Power: 4-hit cyclone arrow volley blinding a lane (2t), cleansing squad debuffs, and restoring +12 team EP."),
        ),

        "turbo_blue_centurion" to listOf(
            coreMove("turbo_blue_centurion", 0, "Synergizer Blaster Shot", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 22, 1.04f, hitCount = 2,
                description = "2-hit intergalactic enforcement laser bolts (+22 EP)."),
            coreMove("turbo_blue_centurion", 1, "Centurion Baton Arrest", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.62f, hitCount = 2,
                statusEffect = StatusEffectType.STUN, statusDuration = 1,
                description = "2-hit armored Synergizer Baton sweep piercing a lane with Stun (1t)."),
            gridPower("turbo_blue_centurion", "Intergalactic Law Decree", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.18f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.CENTURION_DECREE, statusEffect = StatusEffectType.WEAKEN, statusDuration = 2,
                enemyEpDrain = 20, teamBuffStatus = StatusEffectType.SHIELD, teamBuffDuration = 2,
                description = "Grid Power: 3-hit orbital siren lockdown draining 20 enemy EP, weakening all foes (2t), and raising squad Grid Shield (2t)."),
        ),

        "ranger_phantom" to listOf(
            coreMove("ranger_phantom", 0, "Turbo Navigator Shot", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 22, 1.06f, hitCount = 2,
                critBonusPct = 12,
                description = "2-hit precision Turbo Navigator blaster volley targeting any enemy (+22 EP, +12% Crit)."),
            coreMove("ranger_phantom", 1, "Phantom Optical Cloak", MoveStyle.RANGED, MoveRange.RANGED_ANY, 20, 0, 1.44f, hitCount = 2,
                statusEffect = StatusEffectType.EVASION_UP, statusDuration = 2, armorIgnorePct = 0.25f, critBonusPct = 25,
                description = "Engages Eltarian optical invisibility for 2 turns (shifts into Translucent Form with massive Evasion + ATK Up) while ambushing a target through 25% armor."),
            gridPower("ranger_phantom", "Power Ruby Beam", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.34f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.POWER_RUBY_BEAM, statusEffect = StatusEffectType.BURN, statusDuration = 2,
                armorIgnorePct = 0.28f, critBonusPct = 18,
                description = "Grid Power: Draws out the Power Ruby from his chest harness to fire a scorching crimson crystal laser beam across all enemies (28% Armor Ignore, Burn 2t)."),
        ),

        "ranger_turtle" to listOf(
            coreMove("ranger_turtle", 0, "Tortoise Palm Strike", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 18, 1.00f, hitCount = 1,
                description = "Disciplined martial palm strike focusing earth chi (+18 Morphin EP)."),
            coreMove("ranger_turtle", 1, "Hermes Shield Cleave", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 20, 0, 1.60f, hitCount = 1,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                description = "Sweeping bash with the sacred Hermes shield that shatters target armor (2t)."),
            gridPower("ranger_turtle", "Tectonic Jade Fortress", MoveStyle.SUPPORT, MoveRange.ALL_ENEMIES, 40, 2.10f, hitCount = 1,
                vfxStyle = GridPowerVfxStyle.TURTLE_JADE_FORTRESS, teamBarrierPercent = 0.25f, teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 2,
                description = "Grid Power: Unleashes seismic jade shockwave while creating a 25% Jade Barrier and DEF Up (2t) for the squad."),
        ),

        "dairanger_red" to listOf(
            coreMove("dairanger_red", 0, "Dragon Qi Palm", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.05f, hitCount = 2,
                critBonusPct = 8,
                description = "2-hit Heavenly Fire Star martial combo channeling blazing Dragon Qi (+20 Morphin EP)."),
            coreMove("dairanger_red", 1, "Star Sword Cyclone", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.65f, hitCount = 3,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, armorIgnorePct = 0.16f, critBonusPct = 10,
                description = "3-hit piercing Star Sword flurry cleaving through the frontline and inflicting Armor Break (2t)."),
            gridPower("dairanger_red", "Heavenly Fire Dragon Wave", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.22f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.HEAVENLY_FIRE_DRAGON, statusEffect = StatusEffectType.BURN, statusDuration = 2,
                teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2, critBonusPct = 14,
                description = "Grid Power: Unleashes a surging crimson dragon-fire shockwave across all enemies (Burn 2t) and boosts squad ATK Up (2t)."),
        ),

        "in_space_yellow" to listOf(
            coreMove("in_space_yellow", 0, "Astro Laser Burst", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.02f, hitCount = 2,
                critBonusPct = 8,
                description = "2-hit Astro Blaster snapshot targeting any slot (+20 Morphin EP)."),
            coreMove("in_space_yellow", 1, "Star Slinger Barrage", MoveStyle.RANGED, MoveRange.RANGED_ROW, 20, 0, 1.56f, hitCount = 3,
                statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2, critBonusPct = 10,
                description = "3-hit charged slingshot arc across a row lowering accuracy (2t)."),
            gridPower("in_space_yellow", "Solar Starburst Orbit", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.16f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.STAR_SLINGER_ORBIT, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                critBonusPct = 14,
                description = "Grid Power: 4-hit orbital plasma starburst across all foes fracturing armor (2t)."),
        ),

        "in_space_pink" to listOf(
            coreMove("in_space_pink", 0, "Astro Pulse Lock", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 22, 0.98f, hitCount = 2,
                description = "2-hit orbital telemetry bolt calibrating squad lock-on (+22 Morphin EP)."),
            coreMove("in_space_pink", 1, "Satellite Stunner Sweep", MoveStyle.RANGED, MoveRange.RANGED_COLUMN, 20, 0, 1.54f, hitCount = 2,
                statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2,
                description = "2-hit radar stun wave disrupting column Morphin EP (2t)."),
            gridPower("in_space_pink", "Orbital Telemetry Nova", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.08f, hitCount = 3,
                vfxStyle = GridPowerVfxStyle.SATELLITE_TELEMETRY_NOVA, statusEffect = StatusEffectType.WEAKEN, statusDuration = 2,
                cleanseTeamDebuffs = true, teamEpBonus = 12,
                description = "Grid Power: 3-hit orbital beam weakening all foes (2t), cleansing squad debuffs & restoring +12 Team EP."),
        ),

        "lost_galaxy_green" to listOf(
            coreMove("lost_galaxy_green", 0, "Quasar Edge Slash", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.04f, hitCount = 2,
                critBonusPct = 8,
                description = "2-hit Mirinoi Quasar Saber crescent combo (+20 Morphin EP)."),
            coreMove("lost_galaxy_green", 1, "Condor Gale Thrust", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.66f, hitCount = 3,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, armorIgnorePct = 0.16f,
                description = "3-hit emerald wind saber thrust piercing a lane with Armor Break (2t)."),
            gridPower("lost_galaxy_green", "Orion Quasar Whirlwind", MoveStyle.MELEE, MoveRange.ALL_ENEMIES, 35, 2.24f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.ORION_CONDOR_GALE, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
                teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2, critBonusPct = 14,
                description = "Grid Power: 4-hit Orion-powered emerald gale shattering enemy armor (2t) and granting squad ATK Up (2t)."),
        ),

        "lost_galaxy_phoenix" to listOf(
            coreMove("lost_galaxy_phoenix", 0, "Phoenix Quasar Wing Slash", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.06f, hitCount = 2,
                critBonusPct = 10,
                description = "2-hit azure-flame Quasar Saber arc building +20 Morphin EP."),
            coreMove("lost_galaxy_phoenix", 1, "Stratoforce Thermal Dive", MoveStyle.RANGED, MoveRange.RANGED_ROW, 20, 0, 1.66f, hitCount = 3,
                statusEffect = StatusEffectType.BURN, statusDuration = 2, armorIgnorePct = 0.18f,
                description = "3-hit aerial Phoenix flame sweep scorching an enemy row with Burn (2t)."),
            gridPower("lost_galaxy_phoenix", "Galactic Phoenix Ascension", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.28f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.PHOENIX_INFERNO, statusEffect = StatusEffectType.BURN, statusDuration = 2,
                healTeamPercent = 0.14f, teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 2, critBonusPct = 16,
                description = "Grid Power: 4-hit Phoenix Galactabeast flare scorching all enemies (Burn 2t), healing squad 14% HP & granting Evasion Up (2t)."),
        ),

        "ranger_titanium" to listOf(
            coreMove("ranger_titanium", 0, "Titanium Laser Burst", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.04f, hitCount = 2,
                critBonusPct = 8,
                description = "2-hit precision solar laser salvo from the Titanium Laser targeting any enemy slot (+20 Morphin EP)."),
            coreMove("ranger_titanium", 1, "Titanium Axe Cleave", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.66f, hitCount = 2,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, armorIgnorePct = 0.18f, critBonusPct = 10,
                description = "2-hit Battle Axe Mode piercing cleave that shatters target defenses with Armor Break (2t)."),
            gridPower("ranger_titanium", "Max Solar Laser Overdrive", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.24f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.TITANIUM_SOLAR_LASER, statusEffect = StatusEffectType.BURN, statusDuration = 2,
                teamBarrierPercent = 0.16f, teamBuffStatus = StatusEffectType.SHIELD, teamBuffDuration = 2, armorIgnorePct = 0.20f, critBonusPct = 12,
                description = "Grid Power: 4-hit incandescent solar beam barrage scorching all foes (Burn 2t, 20% Armor Pierce) while raising a 16% Aquabase Grid Shield (2t)."),
        ),

        "time_force_pink" to listOf(
            coreMove("time_force_pink", 0, "Chrono Twin Slash", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.06f, hitCount = 2,
                critBonusPct = 10,
                description = "2-hit twin Chrono Saber cross-cut striking the frontline (+20 Morphin EP, +10% Crit)."),
            coreMove("time_force_pink", 1, "Chrono Stasis Lunge", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.66f, hitCount = 3,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, armorIgnorePct = 0.18f, critBonusPct = 12,
                description = "3-hit high-tempo Chrono Saber & dagger rush piercing a lane with Armor Break (2t)."),
            gridPower("time_force_pink", "Time Strike: Chronos Lock!", MoveStyle.MELEE, MoveRange.ALL_ENEMIES, 35, 2.28f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.TIME_STRIKE, statusEffect = StatusEffectType.STUN, statusDuration = 1,
                teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 2, armorIgnorePct = 0.22f, critBonusPct = 16,
                description = "Grid Power: Connects both Chrono Sabers hilt-to-hilt inside a glowing Time Force clock face, halting foes (Stun 1t) and granting squad Evasion Up (2t)."),
        ),

        AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID to listOf(
            coreMove(AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID, 0, "Magna Blaster: Saber Slash", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 0, 20, 1.08f, hitCount = 2,
                critBonusPct = 10,
                description = "2-hit Magna Blaster Sword Mode crescent slash against the frontline (+20 Morphin EP)."),
            coreMove(AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID, 1, "Defender Crescent Cleave", MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 20, 0, 1.70f, hitCount = 3,
                statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, armorIgnorePct = 0.20f, critBonusPct = 12,
                description = "3-hit Magna Blaster Sword Mode lunge piercing an enemy column with Armor Break (2t)."),
            gridPower(AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID, "Magna Blaster: Final Cannon", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.34f, hitCount = 4,
                vfxStyle = GridPowerVfxStyle.MAGNA_BLASTER_CANNON, statusEffect = StatusEffectType.BURN, statusDuration = 2,
                teamBarrierPercent = 0.16f, teamBuffStatus = StatusEffectType.SHIELD, teamBuffDuration = 2, armorIgnorePct = 0.24f, critBonusPct = 16,
                description = "Grid Power: Converts the Magna Blaster into Blaster Mode to fire an emerald-gold annihilation barrage (Burn 2t, 24% Armor Pierce) and raise a 16% Defender Grid Shield (2t)."),
        ),
    )

    private fun defaultFallbackKit(rangerId: String): List<RangerMoveDef> = listOf(
        coreMove(rangerId, 0, "Grid Pulse", MoveStyle.RANGED, MoveRange.RANGED_ANY, 0, 20, 1.00f, hitCount = 1,
            description = "Morphin Grid energy bolt targeting any slot (+20 EP)."),
        coreMove(rangerId, 1, "Morphin Strike", MoveStyle.MELEE, MoveRange.MELEE_FRONT, 20, 0, 1.55f, hitCount = 2,
            statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
            description = "2-hit frontline weapon strike with Armor Break (2t)."),
        gridPower(rangerId, "Morphin Surge", MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 35, 2.10f, hitCount = 2,
            vfxStyle = GridPowerVfxStyle.TYRANNO_FLARE, statusEffect = StatusEffectType.BURN, statusDuration = 2,
            description = "Grid Power: Full-grid Morphin blast scorching all enemies (Burn 2t)."),
    )
}
