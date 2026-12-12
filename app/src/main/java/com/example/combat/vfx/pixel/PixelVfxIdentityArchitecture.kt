package com.example.combat.vfx.pixel

import androidx.compose.ui.graphics.Color
import com.example.combat.vfx.VfxCategory
import com.example.combat.vfx.VfxElementType
import com.example.combat.vfx.VfxParticleShape
import com.example.combat.vfx.VfxWeaponFamily
import com.example.model.ChallengeWeaponAuraStyle
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.InnateLoadoutWeaponCatalog
import com.example.model.MachineWeaponCatalog
import com.example.model.MasterId
import com.example.model.MasteredWeaponCatalog
import com.example.model.RangerSeason
import com.example.model.SpecOpsTacticalProfile
import com.example.model.SpecialOpsWeaponCatalog
import com.example.ui.hd2d.Hd2dWeaponStyle
import com.example.ui.hd2d.RangerEnergyMotif
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet

/**
 * Unified VFX Visual Identity Architecture (Phase 3C.3D-B).
 *
 * Provides a robust, data-driven identity resolution and layering system for PixelVfxEngine
 * across 6 distinct conceptual tiers:
 * - Layer A: Global Art Direction (90s Arcade HD Pixel Art, crisp pixels, #05070C ink outlines)
 * - Layer B: Era and Season Identity (Mystic Force arcane, S.P.D. digital grid, Zeo geometric crystal, Ninja Storm wind/thunder)
 * - Layer C: Team and Subgroup Identity (Subgroups within seasons, e.g. Wind vs. Thunder)
 * - Layer D: Individual Ranger Identity (Ranger energy motifs, colors, custom particle shapes)
 * - Layer E: Weapon and Equipment Identity (Signature weapons, rare-drop weapons, unique charging profiles)
 * - Layer F: Special Character Overrides (Auric the Conqueror, Sixth Rangers, legendary entities)
 */

data class VfxVisualIdentityProfile(
    val profileId: String,
    val primaryColor: Color = MorphinGold,
    val secondaryColor: Color = CyberCyan,
    val glowColor: Color = Color(0xFFFFFFFF),
    val particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
    val seasonMotif: RangerSeason? = null,
    val weaponFamily: VfxWeaponFamily? = null,
    val energyMotif: RangerEnergyMotif? = null,
    val customScaleMultiplier: Float = 1.0f,
    val enableLocalizedBloom: Boolean = true,
)

data class ResolvedVfxVisualIdentity(
    val primaryColor: Color,
    val secondaryColor: Color,
    val glowColor: Color,
    val particleShape: VfxParticleShape,
    val scaleMultiplier: Float,
    val enableBloom: Boolean,
    val motifStyle: String
)

object VfxVisualIdentityResolver {

    private val globalDefault = VfxVisualIdentityProfile(
        profileId = "global_default",
        primaryColor = MorphinGold,
        secondaryColor = CyberCyan,
        glowColor = Color.White,
        particleShape = VfxParticleShape.PIXEL_SPARK
    )

    // Season / Era Motifs (Layer B)
    private val seasonProfiles: Map<RangerSeason, VfxVisualIdentityProfile> = mapOf(
        RangerSeason.MMPR to VfxVisualIdentityProfile("season_mmpr", MorphinGold, DangerRed, Color.White, VfxParticleShape.PIXEL_SPARK),
        RangerSeason.ZEO to VfxVisualIdentityProfile("season_zeo", MorphinGold, RangerCrimson, CyberCyan, VfxParticleShape.HEX_SHARD),
        RangerSeason.TURBO to VfxVisualIdentityProfile("season_turbo", RangerBlue, MorphinGold, Color.White, VfxParticleShape.MECHANICAL_SPARK),
        RangerSeason.IN_SPACE to VfxVisualIdentityProfile("season_in_space", CyberCyan, ShadowViolet, Color.White, VfxParticleShape.STAR_CROSS),
        RangerSeason.LOST_GALAXY to VfxVisualIdentityProfile("season_lost_galaxy", RangerBlue, DragonEmerald, MorphinGold, VfxParticleShape.FLAME_TONGUE),
        RangerSeason.LIGHTSPEED_RESCUE to VfxVisualIdentityProfile("season_rescue", RangerCrimson, RangerYellow, Color.White, VfxParticleShape.PIXEL_SPARK),
        RangerSeason.DINO_THUNDER to VfxVisualIdentityProfile("season_dino_thunder", DangerRed, MorphinGold, Color.White, VfxParticleShape.FLAME_TONGUE),
        RangerSeason.NINJA_STORM to VfxVisualIdentityProfile("season_ninja_storm", Color(0xFF10B981), Color(0xFF6EE7B7), Color.White, VfxParticleShape.CYCLONE_RIBBON),
        RangerSeason.SPD to VfxVisualIdentityProfile("season_spd", CyberCyan, RangerBlue, Color.White, VfxParticleShape.HEX_SHARD),
        RangerSeason.MYSTIC_FORCE to VfxVisualIdentityProfile("season_mystic", ShadowViolet, MorphinGold, Color.White, VfxParticleShape.STAR_CROSS),
        RangerSeason.JUNGLE_FURY to VfxVisualIdentityProfile("season_jungle_fury", ShadowViolet, DragonEmerald, Color.White, VfxParticleShape.DUST_PUFF),
        RangerSeason.OPERATION_OVERDRIVE to VfxVisualIdentityProfile("season_overdrive", RangerBlue, MorphinGold, Color.White, VfxParticleShape.MECHANICAL_SPARK),
        RangerSeason.ALIEN to VfxVisualIdentityProfile("season_alien", CyberCyan, Color.White, MorphinGold, VfxParticleShape.HEX_SHARD),
        RangerSeason.DAIRANGER to VfxVisualIdentityProfile("season_dairanger", RangerCrimson, MorphinGold, Color.White, VfxParticleShape.STAR_CROSS),
        RangerSeason.TIME_FORCE to VfxVisualIdentityProfile("season_time_force", Color(0xFFEC4899), Color(0xFFF472B6), Color(0xFFFCE7F3), VfxParticleShape.HEX_SHARD),
    )

    // Special Character & Subgroup Overrides (Layer C / Layer D / Layer F)
    private val specialCharacterProfiles: Map<String, VfxVisualIdentityProfile> = mapOf(
        "auric_the_conqueror" to VfxVisualIdentityProfile("char_auric", MorphinGold, RangerCrimson, Color.White, VfxParticleShape.HEX_SHARD, customScaleMultiplier = 1.25f),
        "zeo_auric" to VfxVisualIdentityProfile("char_auric", MorphinGold, RangerCrimson, Color.White, VfxParticleShape.HEX_SHARD, customScaleMultiplier = 1.25f),
        "enemy_zeo_auric" to VfxVisualIdentityProfile("char_auric", MorphinGold, RangerCrimson, Color.White, VfxParticleShape.HEX_SHARD, customScaleMultiplier = 1.25f),
        "lunar_wolf_ranger" to VfxVisualIdentityProfile("char_lunar_wolf", ShadowViolet, CyberCyan, Color.White, VfxParticleShape.JAGGED_BOLT),
        "quantum_ranger" to VfxVisualIdentityProfile("char_quantum", RangerCrimson, CyberCyan, Color.White, VfxParticleShape.MECHANICAL_SPARK),
        "ninja_crimson" to VfxVisualIdentityProfile("char_thunder_crimson", RangerCrimson, MorphinGold, Color.White, VfxParticleShape.JAGGED_BOLT),
        "ninja_navy" to VfxVisualIdentityProfile("char_thunder_navy", RangerBlue, MorphinGold, Color.White, VfxParticleShape.JAGGED_BOLT),
        "ninja_green_samurai" to VfxVisualIdentityProfile("char_green_samurai", DragonEmerald, MorphinGold, Color.White, VfxParticleShape.STAR_CROSS),
        "mmpr_green" to VfxVisualIdentityProfile("char_mmpr_green", DragonEmerald, MorphinGold, Color.White, VfxParticleShape.FLAME_TONGUE),
        "mmpr_white" to VfxVisualIdentityProfile("char_mmpr_white", MorphinGold, Color.White, CyberCyan, VfxParticleShape.STAR_CROSS),
        "spd_shadow" to VfxVisualIdentityProfile("char_spd_shadow", CyberCyan, RangerBlue, Color.White, VfxParticleShape.HEX_SHARD),
        "mystic_red" to VfxVisualIdentityProfile("char_mystic_red", Color(0xFFFF4500), Color(0xFFFFB300), Color(0xFFFFF59D), VfxParticleShape.FLAME_TONGUE),
        "mystic_blue" to VfxVisualIdentityProfile("char_mystic_blue", Color(0xFF0288D1), CyberCyan, Color(0xFFE1F5FE), VfxParticleShape.HYDRO_DROP),
        "mystic_green" to VfxVisualIdentityProfile("char_mystic_green", Color(0xFF2E7D32), DragonEmerald, Color(0xFFC8E6C9), VfxParticleShape.ROCK_CHUNK),
        "time_force_pink" to VfxVisualIdentityProfile("char_time_force_pink", Color(0xFFEC4899), Color(0xFFF472B6), Color(0xFFFDF2F8), VfxParticleShape.HEX_SHARD),
    )

    private fun shapeForEnergyMotif(motif: RangerEnergyMotif): VfxParticleShape = when (motif) {
        RangerEnergyMotif.TYRANNO_FLAME -> VfxParticleShape.FLAME_TONGUE
        RangerEnergyMotif.DRAGON_EMERALD -> VfxParticleShape.FLAME_TONGUE
        RangerEnergyMotif.LIGHTNING_ARC -> VfxParticleShape.JAGGED_BOLT
        RangerEnergyMotif.CYBER_GRID -> VfxParticleShape.HEX_SHARD
        RangerEnergyMotif.CYCLONE_WIND -> VfxParticleShape.CYCLONE_RIBBON
        RangerEnergyMotif.HYDRO_WAVE -> VfxParticleShape.HYDRO_DROP
        RangerEnergyMotif.EARTH_QUAKE -> VfxParticleShape.ROCK_CHUNK
        RangerEnergyMotif.ARCANE_RUNES -> VfxParticleShape.STAR_CROSS
        RangerEnergyMotif.SOLAR_FLARE -> VfxParticleShape.STAR_CROSS
        RangerEnergyMotif.STARLIGHT_STREAK -> VfxParticleShape.STAR_CROSS
        RangerEnergyMotif.WOLF_SPIRIT -> VfxParticleShape.JAGGED_BOLT
        RangerEnergyMotif.TURBO_EXHAUST -> VfxParticleShape.MECHANICAL_SPARK
        RangerEnergyMotif.SONIC_PULSE -> VfxParticleShape.HEX_SHARD
    }

    private fun shapeForAuraId(auraId: String): VfxParticleShape? {
        val lower = auraId.lowercase()
        return when {
            lower.contains("flame") || lower.contains("dragon") || lower.contains("blaze") || lower.contains("supernova") || lower.contains("solar") -> VfxParticleShape.FLAME_TONGUE
            lower.contains("lightning") || lower.contains("thunder") || lower.contains("storm") || lower.contains("siren") || lower.contains("volt") -> VfxParticleShape.JAGGED_BOLT
            lower.contains("prism") || lower.contains("grid") || lower.contains("cyber") || lower.contains("obsidian") || lower.contains("delta") -> VfxParticleShape.HEX_SHARD
            lower.contains("wind") || lower.contains("cyclone") || lower.contains("ninja") -> VfxParticleShape.CYCLONE_RIBBON
            lower.contains("mystic") || lower.contains("star") || lower.contains("cosmic") || lower.contains("astro") || lower.contains("eclipse") -> VfxParticleShape.STAR_CROSS
            lower.contains("forge") || lower.contains("mecha") || lower.contains("turbo") || lower.contains("machine") -> VfxParticleShape.MECHANICAL_SPARK
            lower.contains("shadow") || lower.contains("void") -> VfxParticleShape.SHADOW_WISP
            else -> null
        }
    }

    private fun shapeForWeaponStyle(style: Hd2dWeaponStyle): VfxParticleShape = when (style) {
        Hd2dWeaponStyle.TURBO_THUNDER_CANNON,
        Hd2dWeaponStyle.TURBO_HAND_BLASTERS,
        Hd2dWeaponStyle.TURBO_STAR_CHARGERS,
        Hd2dWeaponStyle.TURBO_LIGHTNING_SWORD,
        Hd2dWeaponStyle.TURBO_WIND_FIRE,
        Hd2dWeaponStyle.CENTURION_SYNERGIZER,
        Hd2dWeaponStyle.DRIVE_DEFENDER,
        Hd2dWeaponStyle.TITANIUM_LASER,
        Hd2dWeaponStyle.V5_VECTOR_WEAPON,
        Hd2dWeaponStyle.PHANTOM_NAVIGATOR,
        -> VfxParticleShape.MECHANICAL_SPARK
        Hd2dWeaponStyle.GOLDEN_POWER_STAFF,
        Hd2dWeaponStyle.SWORD_OF_AURIC,
        Hd2dWeaponStyle.DELTA_BLASTER,
        Hd2dWeaponStyle.DELTA_SCANNER_BLASTER,
        Hd2dWeaponStyle.DELTA_BATON,
        Hd2dWeaponStyle.SHADOW_SABER,
        Hd2dWeaponStyle.SONIC_FIN,
        Hd2dWeaponStyle.CHRONO_SABERS,
        -> VfxParticleShape.HEX_SHARD
        Hd2dWeaponStyle.NINJA_KATANA,
        Hd2dWeaponStyle.TEMPLE_NINJA_SWORD,
        Hd2dWeaponStyle.AQUITIAN_APE_KATANA,
        Hd2dWeaponStyle.AQUITIAN_FROG_KUNAI,
        Hd2dWeaponStyle.HAWK_BLASTER,
        -> VfxParticleShape.CYCLONE_RIBBON
        Hd2dWeaponStyle.THUNDER_STAFF,
        Hd2dWeaponStyle.CRIMSON_BLASTER,
        Hd2dWeaponStyle.WOLF_MORPHER_CLAW,
        Hd2dWeaponStyle.POWER_LANCE,
        Hd2dWeaponStyle.LUNAR_LANCE,
        -> VfxParticleShape.JAGGED_BOLT
        Hd2dWeaponStyle.MERMAID_HYDRO_STAFF,
        Hd2dWeaponStyle.AQUITIAN_SABER,
        Hd2dWeaponStyle.AQUITIAN_LASER,
        -> VfxParticleShape.HYDRO_DROP
        Hd2dWeaponStyle.LION_HAMMER,
        Hd2dWeaponStyle.AQUITIAN_BEAR_GAUNTLET,
        Hd2dWeaponStyle.BRACHIO_STAFF,
        -> VfxParticleShape.ROCK_CHUNK
        Hd2dWeaponStyle.MAGI_STAFF,
        Hd2dWeaponStyle.MAGI_AXE,
        Hd2dWeaponStyle.SOLARIS_LASER,
        Hd2dWeaponStyle.SAMURAI_SABER,
        Hd2dWeaponStyle.SPIRAL_SABER,
        Hd2dWeaponStyle.ASTRO_AXE,
        Hd2dWeaponStyle.SATELLITE_STUNNER,
        Hd2dWeaponStyle.SILVERIZER,
        Hd2dWeaponStyle.SABA_SABER,
        Hd2dWeaponStyle.HERMES_SHIELD,
        Hd2dWeaponStyle.STAR_SWORD_DAIREN_ROD,
        Hd2dWeaponStyle.STAR_SLINGER,
        -> VfxParticleShape.STAR_CROSS
        Hd2dWeaponStyle.POWER_SWORD,
        Hd2dWeaponStyle.DRAGON_DAGGER,
        Hd2dWeaponStyle.PTERA_GRIPS,
        Hd2dWeaponStyle.POWER_BOW,
        Hd2dWeaponStyle.QUASAR_SABER,
        Hd2dWeaponStyle.PHOENIX_QUASAR_SABER,
        Hd2dWeaponStyle.TYRANNO_STAFF,
        Hd2dWeaponStyle.DRAGO_SWORD,
        Hd2dWeaponStyle.MAGNA_BLASTER,
        -> VfxParticleShape.FLAME_TONGUE
    }

    /**
     * Resolves Layer E weapon identity from an equipped alternate weapon ID (Machine Moon Base,
     * Grid Dungeon Challenge, Special Ops Black-Ops, or Terra Venture Mastered).
     * Safely validates existence and Ranger ownership when [characterKey] is supplied.
     */
    fun resolveAlternateWeaponProfile(
        equippedAlternateWeaponId: String?,
        characterKey: String? = null,
    ): VfxVisualIdentityProfile? {
        val cleanId = equippedAlternateWeaponId?.trim()?.takeIf { it.isNotBlank() } ?: return null
        val cleanChar = characterKey?.trim()?.takeIf { it.isNotBlank() }
        InnateLoadoutWeaponCatalog.weaponById(cleanId)?.let { innate ->
            if (cleanChar != null && !innate.rangerId.equals(cleanChar, ignoreCase = true)) {
                return null
            }
            return VfxVisualIdentityProfile(
                profileId = "alt_innate_${innate.id}",
                primaryColor = innate.primaryColor,
                secondaryColor = innate.accentColor,
                glowColor = Color(0xFFFDF2F8),
                particleShape = VfxParticleShape.MECHANICAL_SPARK,
                customScaleMultiplier = 1.06f,
            )
        }
        val unifiedDef = MachineWeaponCatalog.weaponById(cleanId) ?: return null
        if (cleanChar != null && !unifiedDef.rangerId.equals(cleanChar, ignoreCase = true)) {
            return null
        }

        GridDungeonChallengeCatalog.challengeWeaponById(cleanId)?.let { challenge ->
            val shape = when (challenge.auraStyle) {
                ChallengeWeaponAuraStyle.SOLAR_PLASMA -> VfxParticleShape.FLAME_TONGUE
                ChallengeWeaponAuraStyle.ZEO_CONDUIT -> VfxParticleShape.HEX_SHARD
                ChallengeWeaponAuraStyle.ECLIPSE_VOID -> VfxParticleShape.SHADOW_WISP
            }
            return VfxVisualIdentityProfile(
                profileId = "alt_challenge_${challenge.auraStyle.name.lowercase()}",
                primaryColor = challenge.auraStyle.primaryColor,
                secondaryColor = challenge.auraStyle.secondaryColor,
                glowColor = Color.White,
                particleShape = shape,
                customScaleMultiplier = 1.08f,
            )
        }

        SpecialOpsWeaponCatalog.weaponById(cleanId)?.let { specOps ->
            val shape = when (specOps.tacticalProfile) {
                SpecOpsTacticalProfile.STEALTH_DAGGER_CLAW -> VfxParticleShape.SHADOW_WISP
                SpecOpsTacticalProfile.TACTICAL_CARBINE_RIFLE -> VfxParticleShape.MECHANICAL_SPARK
                SpecOpsTacticalProfile.HEAVY_TACTICAL_SWORD,
                SpecOpsTacticalProfile.TACTICAL_SABER_LONG,
                SpecOpsTacticalProfile.REINFORCED_POLEARM,
                -> VfxParticleShape.HEX_SHARD
            }
            return VfxVisualIdentityProfile(
                profileId = "alt_specops_${specOps.tacticalProfile.name.lowercase()}",
                primaryColor = specOps.accentColor,
                secondaryColor = specOps.secondaryAccentColor,
                glowColor = CyberCyan,
                particleShape = shape,
                customScaleMultiplier = if (specOps.isSoloArenaExclusive) 1.08f else 1.04f,
            )
        }

        MasteredWeaponCatalog.metaByWeaponId(cleanId)?.let { meta ->
            val shape = when (meta.masterId) {
                MasterId.MASTER_KAKU -> VfxParticleShape.FLAME_TONGUE
                MasterId.ZORDON -> VfxParticleShape.STAR_CROSS
                MasterId.GOSEI -> VfxParticleShape.HEX_SHARD
                MasterId.PRINCESS_SHAYLA -> VfxParticleShape.CYCLONE_RIBBON
                MasterId.CAPTAIN_MITCHELL -> VfxParticleShape.MECHANICAL_SPARK
                MasterId.DIMITRIA -> VfxParticleShape.STAR_CROSS
            }
            return VfxVisualIdentityProfile(
                profileId = "alt_mastered_${meta.masterId.name.lowercase()}_t${meta.tierIndex}",
                primaryColor = meta.weapon.primaryColor,
                secondaryColor = meta.weapon.accentColor,
                glowColor = Color.White,
                particleShape = shape,
                customScaleMultiplier = if (meta.tierIndex >= 3) 1.08f else 1.04f,
            )
        }

        return VfxVisualIdentityProfile(
            profileId = "alt_machine_${unifiedDef.id}",
            primaryColor = unifiedDef.primaryColor,
            secondaryColor = unifiedDef.accentColor,
            glowColor = CyberCyan,
            particleShape = VfxParticleShape.MECHANICAL_SPARK,
            customScaleMultiplier = 1.05f,
        )
    }

    // Enemy Faction Motifs (Phase 3E — Layer B Enemy Combat Identity)
    private val enemyFactionProfiles: Map<com.example.model.EnemyFaction, VfxVisualIdentityProfile> = mapOf(
        com.example.model.EnemyFaction.RITAS_ARMADA to VfxVisualIdentityProfile(
            profileId = "faction_ritas_armada",
            primaryColor = RangerCrimson,
            secondaryColor = ShadowViolet,
            glowColor = Color(0xFFFCA5A5),
            particleShape = VfxParticleShape.SHADOW_WISP,
            customScaleMultiplier = 1.0f,
        ),
        com.example.model.EnemyFaction.ZEDDS_EMPIRE to VfxVisualIdentityProfile(
            profileId = "faction_zedds_empire",
            primaryColor = MorphinGold,
            secondaryColor = RangerCrimson,
            glowColor = Color.White,
            particleShape = VfxParticleShape.JAGGED_BOLT,
            customScaleMultiplier = 1.04f,
        ),
        com.example.model.EnemyFaction.MESOGOG_LAB to VfxVisualIdentityProfile(
            profileId = "faction_mesogog_lab",
            primaryColor = Color(0xFF7209B7),
            secondaryColor = DragonEmerald,
            glowColor = Color(0xFF4ADE80),
            particleShape = VfxParticleShape.ACID_SPLAT,
            customScaleMultiplier = 1.02f,
        ),
        com.example.model.EnemyFaction.TROOBIAN_ARMADA to VfxVisualIdentityProfile(
            profileId = "faction_troobian_armada",
            primaryColor = RangerBlue,
            secondaryColor = CyberCyan,
            glowColor = Color.White,
            particleShape = VfxParticleShape.HEX_SHARD,
            customScaleMultiplier = 1.02f,
        ),
        com.example.model.EnemyFaction.DRAKKON_REGIME to VfxVisualIdentityProfile(
            profileId = "faction_drakkon_regime",
            primaryColor = DragonEmerald,
            secondaryColor = ShadowViolet,
            glowColor = MorphinGold,
            particleShape = VfxParticleShape.JAGGED_BOLT,
            customScaleMultiplier = 1.06f,
        ),
        com.example.model.EnemyFaction.MACHINE_EMPIRE to VfxVisualIdentityProfile(
            profileId = "faction_machine_empire",
            primaryColor = MorphinGold,
            secondaryColor = CyberCyan,
            glowColor = Color.White,
            particleShape = VfxParticleShape.MECHANICAL_SPARK,
            customScaleMultiplier = 1.03f,
        ),
        com.example.model.EnemyFaction.GRID_ANOMALIES to VfxVisualIdentityProfile(
            profileId = "faction_grid_anomalies",
            primaryColor = ShadowViolet,
            secondaryColor = Color(0xFFEC4899),
            glowColor = CyberCyan,
            particleShape = VfxParticleShape.SHADOW_WISP,
            customScaleMultiplier = 1.05f,
        ),
    )

    fun resolveEnemyUnitProfile(
        codexKey: String?,
        characterKey: String?,
    ): VfxVisualIdentityProfile? {
        val raw = "${codexKey.orEmpty()} ${characterKey.orEmpty()}".trim().lowercase()
        if (raw.isBlank()) return null
        // Preserve generic synthetic faction test keys (`enemy_ritas_armada`, etc.) on pure faction baselines
        if (characterKey?.lowercase()?.startsWith("enemy_") == true && codexKey.isNullOrBlank()) return null
        return when {
            "putty_patroller" in raw || ("putty" in raw && "zputty" !in raw && "z-putty" !in raw) ->
                VfxVisualIdentityProfile("villain_putty_patroller", Color(0xFF94A3B8), Color(0xFFCBD5E1), Color.White, VfxParticleShape.ROCK_CHUNK, customScaleMultiplier = 0.96f)
            "zputty" in raw || "z-putty" in raw ->
                VfxVisualIdentityProfile("villain_zputty", Color(0xFF475569), RangerCrimson, Color.White, VfxParticleShape.ROCK_CHUNK, customScaleMultiplier = 1.02f)
            "tenga" in raw || "tengu" in raw ->
                VfxVisualIdentityProfile("villain_tenga_warrior", Color(0xFF6D28D9), Color(0xFFA855F7), Color(0xFFE9D5FF), VfxParticleShape.CYCLONE_RIBBON, customScaleMultiplier = 1.02f)
            "eye_guy" in raw ->
                VfxVisualIdentityProfile("villain_eye_guy", Color(0xFFF59E0B), RangerCrimson, Color(0xFFFEF08A), VfxParticleShape.STAR_CROSS, customScaleMultiplier = 1.04f)
            "snizzard" in raw ->
                VfxVisualIdentityProfile("villain_snizzard", Color(0xFF16A34A), MorphinGold, Color(0xFF86EFAC), VfxParticleShape.TOXIC_BUBBLE, customScaleMultiplier = 1.04f)
            "goldar" in raw ->
                VfxVisualIdentityProfile("villain_goldar", MorphinGold, RangerCrimson, Color(0xFFFFF59D), VfxParticleShape.STAR_CROSS, customScaleMultiplier = 1.14f)
            "pirantis" in raw ->
                VfxVisualIdentityProfile("villain_pirantishead", CyberCyan, RangerBlue, Color.White, VfxParticleShape.CYCLONE_RIBBON, customScaleMultiplier = 1.04f)
            "saliguana" in raw ->
                VfxVisualIdentityProfile("villain_saliguana", Color(0xFFFF6D00), Color(0xFFFACC15), Color.White, VfxParticleShape.FLAME_TONGUE, customScaleMultiplier = 1.06f)
            "scorpina" in raw ->
                VfxVisualIdentityProfile("villain_scorpina", Color(0xFFD97706), Color(0xFF2DD4BF), Color(0xFFFEF08A), VfxParticleShape.TOXIC_BUBBLE, customScaleMultiplier = 1.08f)
            "serpentera" in raw ->
                VfxVisualIdentityProfile("villain_serpentera", Color(0xFFB91C1C), MorphinGold, Color(0xFFFDE047), VfxParticleShape.FLAME_TONGUE, customScaleMultiplier = 1.24f)
            "lord_zedd" in raw || "zedd" in raw ->
                VfxVisualIdentityProfile("villain_lord_zedd", RangerCrimson, Color(0xFFE2E8F0), Color(0xFFFCA5A5), VfxParticleShape.JAGGED_BOLT, customScaleMultiplier = 1.16f)
            "ecliptor" in raw ->
                VfxVisualIdentityProfile("villain_ecliptor", DragonEmerald, Color(0xFF1E293B), Color(0xFF6EE7B7), VfxParticleShape.PIXEL_SPARK, customScaleMultiplier = 1.10f)
            "darkonda" in raw ->
                VfxVisualIdentityProfile("villain_darkonda", RangerCrimson, ShadowViolet, Color(0xFFFDE047), VfxParticleShape.TOXIC_BUBBLE, customScaleMultiplier = 1.08f)
            "astronema" in raw ->
                VfxVisualIdentityProfile("villain_astronema", Color(0xFF9333EA), RangerCrimson, Color(0xFFF9A8D4), VfxParticleShape.STAR_CROSS, customScaleMultiplier = 1.10f)
            "quantron" in raw ->
                VfxVisualIdentityProfile("villain_quantron", CyberCyan, Color(0xFF64748B), Color.White, VfxParticleShape.MECHANICAL_SPARK, customScaleMultiplier = 1.00f)
            "trakeena" in raw || "stingwinger" in raw || "villamax" in raw || "scorpius" in raw || "deviot" in raw || "furio" in raw ->
                VfxVisualIdentityProfile("villain_trakeena_galaxy", Color(0xFF10B981), Color(0xFFA855F7), Color(0xFFA7F3D0), VfxParticleShape.TOXIC_BUBBLE, customScaleMultiplier = 1.08f)
            "tyrannodrone" in raw ->
                VfxVisualIdentityProfile("villain_tyrannodrone", Color(0xFF475569), DragonEmerald, Color(0xFF86EFAC), VfxParticleShape.ACID_SPLAT, customScaleMultiplier = 0.98f)
            "zeltrax" in raw ->
                VfxVisualIdentityProfile("villain_zeltrax", DragonEmerald, ShadowViolet, Color(0xFF6EE7B7), VfxParticleShape.JAGGED_BOLT, customScaleMultiplier = 1.10f)
            "mesogog" in raw ->
                VfxVisualIdentityProfile("villain_mesogog", Color(0xFF7C3AED), Color(0xFF4ADE80), Color.White, VfxParticleShape.ACID_SPLAT, customScaleMultiplier = 1.14f)
            "blue_head" in raw || "blue_krybot" in raw ->
                VfxVisualIdentityProfile("villain_blue_krybot", RangerBlue, CyberCyan, Color.White, VfxParticleShape.HEX_SHARD, customScaleMultiplier = 1.02f)
            "orange_head" in raw || "orange_krybot" in raw ->
                VfxVisualIdentityProfile("villain_orange_krybot", Color(0xFFF97316), Color(0xFFFACC15), Color.White, VfxParticleShape.MECHANICAL_SPARK, customScaleMultiplier = 1.04f)
            "krybot" in raw ->
                VfxVisualIdentityProfile("villain_krybot", CyberCyan, Color(0xFF64748B), Color.White, VfxParticleShape.HEX_SHARD, customScaleMultiplier = 0.98f)
            "morgana" in raw ->
                VfxVisualIdentityProfile("villain_morgana", Color(0xFFEC4899), Color(0xFF7E22CE), Color.White, VfxParticleShape.STAR_CROSS, customScaleMultiplier = 1.06f)
            "gruumm" in raw || "grumm" in raw ->
                VfxVisualIdentityProfile("villain_emperor_gruumm", RangerBlue, RangerCrimson, CyberCyan, VfxParticleShape.HEX_SHARD, customScaleMultiplier = 1.15f)
            "omni" in raw ->
                VfxVisualIdentityProfile("villain_omni_titan", Color(0xFF1D4ED8), Color(0xFFA855F7), CyberCyan, VfxParticleShape.HEX_SHARD, customScaleMultiplier = 1.24f)
            "ranger_sentry" in raw || "sentry" in raw || "drakkon_guard" in raw ->
                VfxVisualIdentityProfile("villain_ranger_sentry", RangerCrimson, MorphinGold, Color.White, VfxParticleShape.PIXEL_SPARK, customScaleMultiplier = 1.02f)
            "finster" in raw ->
                VfxVisualIdentityProfile("villain_finster_5", Color(0xFF7C3AED), DragonEmerald, Color(0xFFE9D5FF), VfxParticleShape.TOXIC_BUBBLE, customScaleMultiplier = 1.06f)
            "psycho_silver" in raw ->
                VfxVisualIdentityProfile("villain_psycho_silver", Color(0xFFE2E8F0), RangerCrimson, CyberCyan, VfxParticleShape.JAGGED_BOLT, customScaleMultiplier = 1.08f)
            "psycho" in raw ->
                VfxVisualIdentityProfile("villain_psycho_red", RangerCrimson, Color(0xFF7E22CE), Color(0xFFFCA5A5), VfxParticleShape.JAGGED_BOLT, customScaleMultiplier = 1.08f)
            "slayer" in raw ->
                VfxVisualIdentityProfile("villain_ranger_slayer", Color(0xFFE056FD), Color(0xFF4C1D95), Color(0xFFF5D0FE), VfxParticleShape.SHADOW_WISP, customScaleMultiplier = 1.08f)
            "grid_colossus" in raw || "colossus" in raw ->
                VfxVisualIdentityProfile("villain_grid_colossus", CyberCyan, DragonEmerald, Color.White, VfxParticleShape.JAGGED_BOLT, customScaleMultiplier = 1.24f)
            "drakkon" in raw ->
                VfxVisualIdentityProfile("villain_lord_drakkon", DragonEmerald, MorphinGold, Color(0xFF581C87), VfxParticleShape.JAGGED_BOLT, customScaleMultiplier = 1.18f)
            "bomb_cog" in raw ->
                VfxVisualIdentityProfile("villain_bomb_cog", Color(0xFFF97316), RangerCrimson, Color(0xFFFEF08A), VfxParticleShape.MECHANICAL_SPARK, customScaleMultiplier = 1.00f)
            "conduit" in raw || "shock_overseer" in raw ->
                VfxVisualIdentityProfile("villain_shock_overseer", CyberCyan, MorphinGold, Color.White, VfxParticleShape.JAGGED_BOLT, customScaleMultiplier = 1.04f)
            "klank" in raw || "orbus" in raw ->
                VfxVisualIdentityProfile("villain_klank_orbus", MorphinGold, RangerBlue, Color.White, VfxParticleShape.MECHANICAL_SPARK, customScaleMultiplier = 1.05f)
            "sprocket" in raw ->
                VfxVisualIdentityProfile("villain_prince_sprocket", Color(0xFFFB7185), MorphinGold, CyberCyan, VfxParticleShape.MECHANICAL_SPARK, customScaleMultiplier = 1.04f)
            "archerina" in raw ->
                VfxVisualIdentityProfile("villain_princess_archerina", Color(0xFFEC4899), MorphinGold, Color.White, VfxParticleShape.STAR_CROSS, customScaleMultiplier = 1.06f)
            "gasket" in raw ->
                VfxVisualIdentityProfile("villain_prince_gasket", Color(0xFF8B5CF6), MorphinGold, CyberCyan, VfxParticleShape.MECHANICAL_SPARK, customScaleMultiplier = 1.08f)
            "machina" in raw ->
                VfxVisualIdentityProfile("villain_queen_machina", Color(0xFFE11D48), MorphinGold, Color(0xFFFDE047), VfxParticleShape.STAR_CROSS, customScaleMultiplier = 1.10f)
            "mondo" in raw ->
                VfxVisualIdentityProfile("villain_king_mondo", MorphinGold, CyberCyan, Color.White, VfxParticleShape.JAGGED_BOLT, customScaleMultiplier = 1.18f)
            "machine_cog" in raw || "cog" in raw ->
                VfxVisualIdentityProfile("villain_machine_cog", Color(0xFFD97706), CyberCyan, Color.White, VfxParticleShape.MECHANICAL_SPARK, customScaleMultiplier = 0.98f)
            "koragg" in raw || "necrolai" in raw || "morticon" in raw || "styxoid" in raw ->
                VfxVisualIdentityProfile("villain_mystic_underworld", Color(0xFF6D28D9), Color(0xFFE2E8F0), Color(0xFFC4B5FD), VfxParticleShape.SHADOW_WISP, customScaleMultiplier = 1.10f)
            "dai_shi" in raw || "daishi" in raw || "camille" in raw || "rinshi" in raw ->
                VfxVisualIdentityProfile("villain_dai_shi", Color(0xFF7C3AED), MorphinGold, Color(0xFF4ADE80), VfxParticleShape.FLAME_TONGUE, customScaleMultiplier = 1.14f)
            "vile" in raw || "rito" in raw ->
                VfxVisualIdentityProfile("villain_master_vile", Color(0xFF6D28D9), Color(0xFF22D3EE), MorphinGold, VfxParticleShape.SHADOW_WISP, customScaleMultiplier = 1.14f)
            "cyclopsis" in raw ->
                VfxVisualIdentityProfile("villain_cyclopsis", RangerCrimson, CyberCyan, MorphinGold, VfxParticleShape.MECHANICAL_SPARK, customScaleMultiplier = 1.22f)
            "vexor" in raw ->
                VfxVisualIdentityProfile("villain_vexor", DangerRed, ShadowViolet, CyberCyan, VfxParticleShape.SHADOW_WISP, customScaleMultiplier = 1.14f)
            "malakor" in raw ->
                VfxVisualIdentityProfile("villain_malakor", ShadowViolet, CyberCyan, Color(0xFFEC4899), VfxParticleShape.SHADOW_WISP, customScaleMultiplier = 1.16f)
            else -> null
        }
    }

    // Individual Zord & Megazord Profiles (Phase 3E — Layer C/D Mecha Visual Identity)
    private val zordProfiles: Map<String, VfxVisualIdentityProfile> = mapOf(
        "zord_dragonzord" to VfxVisualIdentityProfile("zord_dragonzord", DragonEmerald, MorphinGold, Color.White, VfxParticleShape.FLAME_TONGUE, customScaleMultiplier = 1.12f),
        "zord_white_falcon" to VfxVisualIdentityProfile("zord_white_falcon", Color(0xFFF8FAFC), MorphinGold, CyberCyan, VfxParticleShape.STAR_CROSS, customScaleMultiplier = 1.08f),
        "zord_crimson_beetle" to VfxVisualIdentityProfile("zord_crimson_beetle", RangerCrimson, MorphinGold, Color.White, VfxParticleShape.JAGGED_BOLT, customScaleMultiplier = 1.08f),
        "zord_navy_beetle" to VfxVisualIdentityProfile("zord_navy_beetle", RangerBlue, CyberCyan, Color.White, VfxParticleShape.JAGGED_BOLT, customScaleMultiplier = 1.08f),
        "zord_red_dragon_thunder" to VfxVisualIdentityProfile("zord_red_dragon_thunder", RangerCrimson, MorphinGold, Color.White, VfxParticleShape.FLAME_TONGUE, customScaleMultiplier = 1.10f),
        "zord_samurai_star" to VfxVisualIdentityProfile("zord_samurai_star", DragonEmerald, MorphinGold, Color.White, VfxParticleShape.CYCLONE_RIBBON, customScaleMultiplier = 1.08f),
        "zord_tor_shuttle" to VfxVisualIdentityProfile("zord_tor_shuttle", DragonEmerald, MorphinGold, Color.White, VfxParticleShape.ROCK_CHUNK, customScaleMultiplier = 1.14f),
        "zord_max_solarzord" to VfxVisualIdentityProfile("zord_max_solarzord", MorphinGold, CyberCyan, Color.White, VfxParticleShape.STAR_CROSS, customScaleMultiplier = 1.10f),
        "zord_robo_racer" to VfxVisualIdentityProfile("zord_robo_racer", RangerBlue, CyberCyan, Color.White, VfxParticleShape.MECHANICAL_SPARK, customScaleMultiplier = 1.08f),
        "zord_condor_galactazord" to VfxVisualIdentityProfile("zord_condor_galactazord", Color(0xFF10B981), MorphinGold, Color.White, VfxParticleShape.CYCLONE_RIBBON, customScaleMultiplier = 1.08f),
        // Megazords & Combined Fusions
        "zord_dino_megazord" to VfxVisualIdentityProfile("megazord_dino", MorphinGold, RangerCrimson, Color.White, VfxParticleShape.STAR_CROSS, customScaleMultiplier = 1.24f),
        "zord_dragonzord_battle_mode" to VfxVisualIdentityProfile("megazord_dragonzord_battle", DragonEmerald, MorphinGold, Color.White, VfxParticleShape.JAGGED_BOLT, customScaleMultiplier = 1.24f),
        "zord_white_tiger_megazord" to VfxVisualIdentityProfile("megazord_white_tiger", Color(0xFFF8FAFC), MorphinGold, CyberCyan, VfxParticleShape.STAR_CROSS, customScaleMultiplier = 1.24f),
        "zord_black_tiger_megazord" to VfxVisualIdentityProfile("megazord_black_tiger", Color(0xFFDC143C), MorphinGold, Color(0xFF7C3AED), VfxParticleShape.SHADOW_WISP, customScaleMultiplier = 1.28f),
        "black_tiger_megazord" to VfxVisualIdentityProfile("megazord_black_tiger", Color(0xFFDC143C), MorphinGold, Color(0xFF7C3AED), VfxParticleShape.SHADOW_WISP, customScaleMultiplier = 1.28f),
        "black_tiger_tiger" to VfxVisualIdentityProfile("megazord_black_tiger", Color(0xFFDC143C), MorphinGold, Color(0xFF7C3AED), VfxParticleShape.SHADOW_WISP, customScaleMultiplier = 1.26f),
        "black_tiger_warrior" to VfxVisualIdentityProfile("megazord_black_tiger", Color(0xFFDC143C), MorphinGold, Color(0xFF7C3AED), VfxParticleShape.SHADOW_WISP, customScaleMultiplier = 1.30f),
        "zord_shogun_megazord" to VfxVisualIdentityProfile("megazord_shogun", RangerCrimson, MorphinGold, Color.White, VfxParticleShape.FLAME_TONGUE, customScaleMultiplier = 1.26f),
        "zord_astro_megazord" to VfxVisualIdentityProfile("megazord_astro", RangerBlue, CyberCyan, Color.White, VfxParticleShape.STAR_CROSS, customScaleMultiplier = 1.24f),
        "zord_thundersaurus" to VfxVisualIdentityProfile("megazord_thundersaurus", DangerRed, MorphinGold, Color.White, VfxParticleShape.FLAME_TONGUE, customScaleMultiplier = 1.25f),
        "zord_delta_squad" to VfxVisualIdentityProfile("megazord_delta_squad", CyberCyan, RangerBlue, Color.White, VfxParticleShape.HEX_SHARD, customScaleMultiplier = 1.25f),
        "zord_solaris_titan" to VfxVisualIdentityProfile("megazord_solaris_titan", MorphinGold, ShadowViolet, Color.White, VfxParticleShape.STAR_CROSS, customScaleMultiplier = 1.26f),
        "zord_super_zeo_megazord" to VfxVisualIdentityProfile("megazord_super_zeo", MorphinGold, RangerCrimson, CyberCyan, VfxParticleShape.HEX_SHARD, customScaleMultiplier = 1.26f),
        "zord_turbo_megazord" to VfxVisualIdentityProfile("megazord_turbo", RangerBlue, RangerCrimson, Color.White, VfxParticleShape.MECHANICAL_SPARK, customScaleMultiplier = 1.22f),
        "zord_stratoforce_megazord" to VfxVisualIdentityProfile("megazord_stratoforce", RangerBlue, MorphinGold, Color.White, VfxParticleShape.CYCLONE_RIBBON, customScaleMultiplier = 1.24f),
        "zord_auric_giant" to VfxVisualIdentityProfile("megazord_auric_giant", MorphinGold, RangerCrimson, Color.White, VfxParticleShape.HEX_SHARD, customScaleMultiplier = 1.26f),
        "zord_ninjor_battle_mode" to VfxVisualIdentityProfile("megazord_ninjor", RangerBlue, MorphinGold, Color.White, VfxParticleShape.CYCLONE_RIBBON, customScaleMultiplier = 1.20f),
        "combo_mega_dragonzord" to VfxVisualIdentityProfile("fusion_mega_dragonzord", DragonEmerald, MorphinGold, Color.White, VfxParticleShape.STAR_CROSS, customScaleMultiplier = 1.32f),
        "combo_shogun_megafalconzord" to VfxVisualIdentityProfile("fusion_shogun_megafalcon", Color(0xFFF8FAFC), RangerCrimson, MorphinGold, VfxParticleShape.FLAME_TONGUE, customScaleMultiplier = 1.32f),
        "combo_ninja_thunder_megazord" to VfxVisualIdentityProfile("fusion_ninja_thunder", Color(0xFF991B1B), Color(0xFF1D4ED8), MorphinGold, VfxParticleShape.JAGGED_BOLT, customScaleMultiplier = 1.30f),
        "combo_super_zeo_megazord" to VfxVisualIdentityProfile("fusion_super_zeo", MorphinGold, CyberCyan, Color.White, VfxParticleShape.HEX_SHARD, customScaleMultiplier = 1.32f),
    )

    private fun resolveZordProfile(zordKey: String?, isMegazord: Boolean): VfxVisualIdentityProfile? {
        val cleanKey = zordKey?.trim()?.lowercase()?.takeIf { it.isNotBlank() } ?: return null
        zordProfiles[cleanKey]?.let { return it }
        val catalogZord = com.example.model.GameCatalog.getZord(cleanKey)
        if (catalogZord != null) {
            val resolvedIsMegazord = isMegazord ||
                catalogZord.id.contains("megazord") ||
                catalogZord.id.startsWith("combo_") ||
                catalogZord.name.contains("megazord", ignoreCase = true)
            return VfxVisualIdentityProfile(
                profileId = "${if (resolvedIsMegazord) "megazord" else "zord"}_${catalogZord.id}",
                primaryColor = catalogZord.color,
                secondaryColor = catalogZord.accentColor,
                glowColor = Color.White,
                particleShape = if (resolvedIsMegazord) VfxParticleShape.STAR_CROSS else VfxParticleShape.MECHANICAL_SPARK,
                customScaleMultiplier = if (resolvedIsMegazord) 1.22f else 1.08f,
            )
        }
        return when {
            isMegazord || cleanKey.contains("megazord") || cleanKey.startsWith("combo_") -> VfxVisualIdentityProfile(
                profileId = "megazord_generic",
                primaryColor = MorphinGold,
                secondaryColor = RangerCrimson,
                glowColor = Color.White,
                particleShape = VfxParticleShape.STAR_CROSS,
                customScaleMultiplier = 1.22f,
            )
            cleanKey.startsWith("zord_") -> VfxVisualIdentityProfile(
                profileId = "zord_generic",
                primaryColor = CyberCyan,
                secondaryColor = MorphinGold,
                glowColor = Color.White,
                particleShape = VfxParticleShape.MECHANICAL_SPARK,
                customScaleMultiplier = 1.06f,
            )
            else -> null
        }
    }

    private fun scaleMultiplierForEnemyTier(tier: com.example.model.EnemyVisualTier?): Float = when (tier) {
        com.example.model.EnemyVisualTier.BOSS -> 1.18f
        com.example.model.EnemyVisualTier.MAJOR_ELITE -> 1.09f
        com.example.model.EnemyVisualTier.LESSER_ELITE -> 1.04f
        com.example.model.EnemyVisualTier.STANDARD, null -> 1.0f
    }

    /**
     * Resolves escalated form identity (Battlizers, Ancient Mystic Mode, Legend/Super forms)
     * so transformed forms elevate palette intensity, silhouette, and scale while preserving
     * the Ranger's recognizable canonical identity.
     */
    fun resolveSuitFormProfile(
        suitFormId: String?,
        characterKey: String? = null,
    ): VfxVisualIdentityProfile? {
        val form = suitFormId?.trim()?.lowercase()?.takeIf { it.isNotBlank() } ?: return null
        return when {
            form == "suit_mystic_red_battlizer" || (form.contains("battlizer") && (form.contains("mystic_red") || characterKey == "mystic_red")) ->
                VfxVisualIdentityProfile(
                    profileId = "battlizer_mystic_red_phoenix",
                    primaryColor = Color(0xFFFF4500),
                    secondaryColor = MorphinGold,
                    glowColor = Color(0xFFFFF59D),
                    particleShape = VfxParticleShape.FLAME_TONGUE,
                    customScaleMultiplier = 1.24f,
                )
            form == "suit_mystic_gold_ancient_mystic" || form.contains("ancient_mystic") ->
                VfxVisualIdentityProfile(
                    profileId = "ancient_mystic_solaris",
                    primaryColor = MorphinGold,
                    secondaryColor = ShadowViolet,
                    glowColor = Color(0xFFFFF59D),
                    particleShape = VfxParticleShape.STAR_CROSS,
                    customScaleMultiplier = 1.18f,
                )
            form == "suit_overdrive_blue_battlizer" || (form.contains("battlizer") && form.contains("overdrive_blue")) ->
                VfxVisualIdentityProfile(
                    profileId = "battlizer_overdrive_blue",
                    primaryColor = RangerBlue,
                    secondaryColor = CyberCyan,
                    glowColor = Color.White,
                    particleShape = VfxParticleShape.HEX_SHARD,
                    customScaleMultiplier = 1.22f,
                )
            form == "suit_time_force_pink_vector_cycle" || form.contains("vector_cycle") ->
                VfxVisualIdentityProfile(
                    profileId = "mode_time_force_pink_vector_cycle",
                    primaryColor = Color(0xFFEC4899),
                    secondaryColor = Color(0xFFF472B6),
                    glowColor = Color(0xFFFDF2F8),
                    particleShape = VfxParticleShape.MECHANICAL_SPARK,
                    customScaleMultiplier = 1.18f,
                )
            form == "suit_mmpr_green_metallic" || (form.contains("metallic") && (form.contains("mmpr_green") || characterKey == "mmpr_green")) ->
                VfxVisualIdentityProfile(
                    profileId = "mode_mmpr_green_metallic",
                    primaryColor = Color(0xFF00FF7F),
                    secondaryColor = Color(0xFFFFD700),
                    glowColor = Color(0xFFD1FAE5),
                    particleShape = VfxParticleShape.STAR_CROSS,
                    customScaleMultiplier = 1.16f,
                )
            form == "suit_phantom_invisible" ->
                VfxVisualIdentityProfile(
                    profileId = "mode_phantom_invisible",
                    primaryColor = Color(0xFFDC2626),
                    secondaryColor = Color(0xFF93C5FD),
                    glowColor = Color(0xFFFCA5A5),
                    particleShape = VfxParticleShape.HEX_SHARD,
                    customScaleMultiplier = 1.14f,
                )
            form.contains("battlizer") ->
                VfxVisualIdentityProfile(
                    profileId = "battlizer_generic",
                    primaryColor = MorphinGold,
                    secondaryColor = RangerCrimson,
                    glowColor = Color.White,
                    particleShape = VfxParticleShape.FLAME_TONGUE,
                    customScaleMultiplier = 1.22f,
                )
            form.contains("legend") || form.contains("super") || form.contains("swat") ->
                VfxVisualIdentityProfile(
                    profileId = "form_legend_super",
                    primaryColor = MorphinGold,
                    secondaryColor = CyberCyan,
                    glowColor = Color.White,
                    particleShape = VfxParticleShape.STAR_CROSS,
                    customScaleMultiplier = 1.12f,
                )
            else -> null
        }
    }

    /**
     * Resolves the visual identity configuration for a combat effect by composing:
     * Ability Override -> Form Override (Battlizer/Ancient Mystic/Legend) -> Layer E Alternate Weapon Profile ->
     * Special Character -> Zord/Megazord or Enemy Faction -> Season/Era -> Global Default.
     */
    fun resolve(
        season: RangerSeason? = null,
        characterKey: String? = null,
        weaponStyle: Hd2dWeaponStyle? = null,
        energyMotif: RangerEnergyMotif? = null,
        element: VfxElementType = VfxElementType.NONE,
        abilityOverride: VfxVisualIdentityProfile? = null,
        equippedAlternateWeaponId: String? = null,
        isZord: Boolean = false,
        isMegazord: Boolean = false,
        zordOrMegazordId: String? = null,
        enemyFaction: com.example.model.EnemyFaction? = null,
        enemyTier: com.example.model.EnemyVisualTier? = null,
        suitFormId: String? = null,
        enemyCodexKey: String? = null,
    ): ResolvedVfxVisualIdentity {
        val base = season?.let { seasonProfiles[it] } ?: globalDefault
        val formProfile = if (!isZord && !isMegazord) resolveSuitFormProfile(suitFormId, characterKey) else null
        val charProfile = characterKey?.lowercase()?.let { specialCharacterProfiles[it] }
        val altWeaponProfile = resolveAlternateWeaponProfile(equippedAlternateWeaponId, characterKey)
        val mechaProfile = if (isZord || isMegazord) {
            resolveZordProfile(zordOrMegazordId ?: characterKey, isMegazord)
        } else {
            null
        }
        val enemyUnitProfile = if (!isZord && !isMegazord && (enemyFaction != null || !enemyCodexKey.isNullOrBlank())) {
            resolveEnemyUnitProfile(enemyCodexKey, characterKey)
        } else {
            null
        }
        val factionProfile = if (!isZord && !isMegazord) {
            enemyUnitProfile ?: enemyFaction?.let { enemyFactionProfiles[it] }
        } else {
            null
        }

        val elemPrimary = if (element != VfxElementType.NONE) element.coreColor else null
        val elemSecondary = if (element != VfxElementType.NONE) element.rimColor else null
        val motifShape = energyMotif?.let { shapeForEnergyMotif(it) }
        val weaponShape = weaponStyle?.let { shapeForWeaponStyle(it) }

        val useFormColors = formProfile != null && formProfile.profileId != "form_legend_super"
        val primary = abilityOverride?.primaryColor
            ?: (if (useFormColors) formProfile?.primaryColor else null)
            ?: altWeaponProfile?.primaryColor
            ?: charProfile?.primaryColor
            ?: mechaProfile?.primaryColor
            ?: factionProfile?.primaryColor
            ?: elemPrimary
            ?: base.primaryColor
        val secondary = abilityOverride?.secondaryColor
            ?: (if (useFormColors) formProfile?.secondaryColor else null)
            ?: altWeaponProfile?.secondaryColor
            ?: charProfile?.secondaryColor
            ?: mechaProfile?.secondaryColor
            ?: factionProfile?.secondaryColor
            ?: elemSecondary
            ?: base.secondaryColor
        val glow = abilityOverride?.glowColor
            ?: formProfile?.glowColor
            ?: altWeaponProfile?.glowColor
            ?: charProfile?.glowColor
            ?: mechaProfile?.glowColor
            ?: factionProfile?.glowColor
            ?: base.glowColor
        val baseShape = when {
            base.particleShape != VfxParticleShape.PIXEL_SPARK -> base.particleShape
            motifShape != null -> motifShape
            weaponShape != null -> weaponShape
            else -> base.particleShape
        }
        val shape = abilityOverride?.particleShape
            ?: (if (useFormColors) formProfile?.particleShape else null)
            ?: altWeaponProfile?.particleShape
            ?: charProfile?.particleShape
            ?: mechaProfile?.particleShape
            ?: factionProfile?.particleShape
            ?: baseShape
        val tierScale = if (factionProfile != null || enemyTier != null) scaleMultiplierForEnemyTier(enemyTier) else 1.0f
        val scale = abilityOverride?.customScaleMultiplier
            ?: formProfile?.customScaleMultiplier
            ?: charProfile?.customScaleMultiplier
            ?: mechaProfile?.customScaleMultiplier
            ?: altWeaponProfile?.customScaleMultiplier
            ?: ((factionProfile?.customScaleMultiplier ?: base.customScaleMultiplier) * tierScale)
        val bloom = abilityOverride?.enableLocalizedBloom ?: base.enableLocalizedBloom

        val motifStyleName = when {
            abilityOverride != null -> "ability_override"
            formProfile != null -> formProfile.profileId
            altWeaponProfile != null -> altWeaponProfile.profileId
            charProfile != null -> "special_character_${charProfile.profileId}"
            mechaProfile != null -> mechaProfile.profileId
            factionProfile != null -> {
                val tierTag = enemyTier?.name?.lowercase()?.takeIf { it != "standard" }
                if (tierTag != null) "${factionProfile.profileId}_$tierTag" else factionProfile.profileId
            }
            season != null -> "season_${season.name.lowercase()}"
            energyMotif != null -> "motif_${energyMotif.name.lowercase()}"
            weaponStyle != null -> "weapon_${weaponStyle.name.lowercase()}"
            else -> "global_default"
        }

        return ResolvedVfxVisualIdentity(
            primaryColor = primary,
            secondaryColor = secondary,
            glowColor = glow,
            particleShape = shape,
            scaleMultiplier = scale,
            enableBloom = bloom,
            motifStyle = motifStyleName
        )
    }

    /**
     * Convenience resolver directly from runtime [com.example.combat.vfx.VfxIdentityContext].
     */
    fun resolve(
        identity: com.example.combat.vfx.VfxIdentityContext,
        abilityOverride: VfxVisualIdentityProfile? = null,
    ): ResolvedVfxVisualIdentity = resolve(
        season = identity.season,
        characterKey = identity.unitId,
        weaponStyle = identity.weaponStyle,
        energyMotif = identity.energyMotif,
        element = identity.element,
        abilityOverride = abilityOverride,
        equippedAlternateWeaponId = if (identity.isZord || identity.isMegazord) null else identity.equippedAlternateWeaponId,
        isZord = identity.isZord,
        isMegazord = identity.isMegazord,
        zordOrMegazordId = identity.zordOrMegazordId,
        enemyFaction = identity.enemyFaction,
        enemyTier = identity.enemyTier,
        suitFormId = identity.suitFormId,
        enemyCodexKey = identity.enemyCodexKey,
    )

    /**
     * Resolves persistent aura visual identity for Rangers, Zords, and Megazords by layering
     * canonical entity identity (season, character/mecha key, energy motif, scale) with
     * the equipped aura cosmetic's explicit palette and motif overrides.
     */
    fun resolveForPersistentAura(
        identity: com.example.combat.vfx.VfxIdentityContext,
        auraId: String,
        cosmeticPrimary: Color? = null,
        cosmeticSecondary: Color? = null,
    ): ResolvedVfxVisualIdentity {
        val baseResolved = resolve(identity)
        val auraSpecificShape = shapeForAuraId(auraId)
        val hasEntitySpecificShape = baseResolved.particleShape != VfxParticleShape.PIXEL_SPARK
        val resolvedShape = when {
            hasEntitySpecificShape -> baseResolved.particleShape
            auraSpecificShape != null -> auraSpecificShape
            identity.isZord || identity.isMegazord -> VfxParticleShape.MECHANICAL_SPARK
            else -> baseResolved.particleShape
        }
        val finalPrimary = cosmeticPrimary ?: identity.primaryColor
        val finalSecondary = cosmeticSecondary ?: identity.secondaryColor
        val entityPrefix = when {
            identity.isMegazord -> "megazord"
            identity.isZord -> "zord"
            else -> "ranger"
        }
        val cleanAuraKey = auraId.trim().lowercase().ifBlank { "default" }
        val composedMotif = "${entityPrefix}_${baseResolved.motifStyle}_aura_${cleanAuraKey}"

        return baseResolved.copy(
            primaryColor = finalPrimary,
            secondaryColor = finalSecondary,
            particleShape = resolvedShape,
            motifStyle = composedMotif,
        )
    }
}

