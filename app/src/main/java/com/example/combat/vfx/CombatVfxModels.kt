package com.example.combat.vfx

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.combat.VfxKind
import com.example.model.AbilityEffectType
import com.example.model.ComboVfxStyle
import com.example.model.EnemyFaction
import com.example.model.EnemyVisualTier
import com.example.model.GridPowerVfxStyle
import com.example.model.RangerSeason
import com.example.model.StatusEffectType
import com.example.model.UltimateCinematicStyle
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
 * Complete 14-category VFX taxonomy defined by the Ranger Saga Master Combat VFX Art Bible (v1.0).
 */
enum class VfxCategory(
    val code: String,
    val displayName: String,
) {
    VFX_01_PHYSICAL_COMBAT("VFX 01", "Physical Combat"),
    VFX_02_ENERGY_COMBAT("VFX 02", "Energy Combat"),
    VFX_03_ELEMENTAL_COMBAT("VFX 03", "Elemental Combat"),
    VFX_04_WEAPON_EFFECTS("VFX 04", "Weapon Effects"),
    VFX_05_HEALING_SUPPORT("VFX 05", "Healing and Support"),
    VFX_06_BUFFS_DEBUFFS("VFX 06", "Buffs and Debuffs"),
    VFX_07_DEFENSIVE("VFX 07", "Defensive Effects"),
    VFX_08_TRANSFORMATIONS_SUMMONS("VFX 08", "Transformations and Summons"),
    VFX_09_ULTIMATE_ATTACKS("VFX 09", "Ultimate Attacks"),
    VFX_10_ENEMY_COMBAT("VFX 10", "Enemy Combat Effects"),
    VFX_11_ZORD_COMBAT("VFX 11", "Zord Combat"),
    VFX_12_MEGAZORD_COMBAT("VFX 12", "Megazord Combat"),
    VFX_13_BATTLEFIELD_EFFECTS("VFX 13", "Battlefield and Environmental"),
    VFX_14_VICTORY_FINISHING("VFX 14", "Victory and Finishing"),
}

/**
 * Recognizable elemental combat VFX families (VFX 03).
 * Never auto-assigned solely from Ranger suit color — always resolved from established ability,
 * weapon lore, status effect, or canon energy motif.
 */
enum class VfxElementType(
    val displayName: String,
    val coreColor: Color,
    val rimColor: Color,
    val glowColor: Color,
    val particleSilhouette: VfxParticleShape,
) {
    NONE("Neutral", Color(0xFFF8FAFC), MorphinGold, CyberCyan, VfxParticleShape.PIXEL_SPARK),
    FIRE("Fire", Color(0xFFFF6D00), Color(0xFFFFEA00), Color(0xFFE52521), VfxParticleShape.FLAME_TONGUE),
    LIGHTNING("Lightning", Color(0xFF38F6FF), Color(0xFFFFFFFF), Color(0xFF2563EB), VfxParticleShape.JAGGED_BOLT),
    ICE("Ice", Color(0xFFA5F3FC), Color(0xFFFFFFFF), Color(0xFF38BDF8), VfxParticleShape.FROST_SHARD),
    WATER("Water", Color(0xFF0EA5E9), Color(0xFFE0F7FA), Color(0xFF1D4ED8), VfxParticleShape.HYDRO_DROP),
    WIND("Wind", Color(0xFF6EE7B7), Color(0xFFFFFFFF), Color(0xFF10B981), VfxParticleShape.CYCLONE_RIBBON),
    EARTH("Earth", Color(0xFFD97706), Color(0xFFFDE68A), Color(0xFF92400E), VfxParticleShape.ROCK_CHUNK),
    LIGHT("Light", Color(0xFFFFF59D), Color(0xFFFFFFFF), MorphinGold, VfxParticleShape.STAR_CROSS),
    DARKNESS("Darkness", Color(0xFF7E22CE), Color(0xFFE879F9), Color(0xFF1E1B4B), VfxParticleShape.SHADOW_WISP),
    POISON("Poison", Color(0xFFA855F7), Color(0xFF4ADE80), Color(0xFF581C87), VfxParticleShape.TOXIC_BUBBLE),
    CORROSIVE("Corrosive", Color(0xFF84CC16), Color(0xFFFEF08A), Color(0xFF3F6212), VfxParticleShape.ACID_SPLAT),
}

/**
 * Distinct geometric particle shapes ensuring HD pixel-art readability across elements & statuses.
 */
enum class VfxParticleShape {
    PIXEL_SPARK,
    FLAME_TONGUE,
    JAGGED_BOLT,
    FROST_SHARD,
    HYDRO_DROP,
    CYCLONE_RIBBON,
    ROCK_CHUNK,
    STAR_CROSS,
    SHADOW_WISP,
    TOXIC_BUBBLE,
    ACID_SPLAT,
    DUST_PUFF,
    SMOKE_PLUME,
    HEX_SHARD,
    HEAL_PLUS,
    CHEVRON_UP,
    CHEVRON_DOWN,
    MECHANICAL_SPARK,
}

/**
 * Weapon VFX families (VFX 04) mapped cleanly from existing [Hd2dWeaponStyle].
 */
enum class VfxWeaponFamily(val displayName: String) {
    SWORD("Sword"),
    DAGGER("Dagger"),
    BOW("Bow"),
    BLASTER("Blaster"),
    STAFF("Staff"),
    AXE("Axe"),
    SPEAR("Spear"),
    SIGNATURE_UNIQUE("Unique Signature Weapon"),
    COMBINED_WEAPON("Combined Weapon"),
    SPECIAL_FORM("Special Weapon Form");

    companion object {
        fun fromWeaponStyle(style: Hd2dWeaponStyle?): VfxWeaponFamily = when (style) {
            Hd2dWeaponStyle.POWER_SWORD,
            Hd2dWeaponStyle.SABA_SABER,
            Hd2dWeaponStyle.TEMPLE_NINJA_SWORD,
            Hd2dWeaponStyle.DRAGO_SWORD,
            Hd2dWeaponStyle.SHADOW_SABER,
            Hd2dWeaponStyle.SAMURAI_SABER,
            Hd2dWeaponStyle.SPIRAL_SABER,
            Hd2dWeaponStyle.AQUITIAN_SABER,
            Hd2dWeaponStyle.AQUITIAN_APE_KATANA,
            Hd2dWeaponStyle.TURBO_LIGHTNING_SWORD,
            Hd2dWeaponStyle.SWORD_OF_AURIC,
            Hd2dWeaponStyle.NINJA_KATANA,
            Hd2dWeaponStyle.STAR_SWORD_DAIREN_ROD,
            Hd2dWeaponStyle.QUASAR_SABER,
            Hd2dWeaponStyle.PHOENIX_QUASAR_SABER,
            Hd2dWeaponStyle.CHRONO_SABERS,
            -> SWORD

            Hd2dWeaponStyle.DRAGON_DAGGER,
            Hd2dWeaponStyle.AQUITIAN_FROG_KUNAI,
            -> DAGGER

            Hd2dWeaponStyle.POWER_BOW,
            Hd2dWeaponStyle.TURBO_WIND_FIRE,
            -> BOW

            Hd2dWeaponStyle.DELTA_BLASTER,
            Hd2dWeaponStyle.DELTA_SCANNER_BLASTER,
            Hd2dWeaponStyle.HAWK_BLASTER,
            Hd2dWeaponStyle.SONIC_FIN,
            Hd2dWeaponStyle.CRIMSON_BLASTER,
            Hd2dWeaponStyle.SOLARIS_LASER,
            Hd2dWeaponStyle.AQUITIAN_LASER,
            Hd2dWeaponStyle.TURBO_HAND_BLASTERS,
            Hd2dWeaponStyle.TURBO_THUNDER_CANNON,
            Hd2dWeaponStyle.CENTURION_SYNERGIZER,
            Hd2dWeaponStyle.STAR_SLINGER,
            Hd2dWeaponStyle.SATELLITE_STUNNER,
            Hd2dWeaponStyle.DRIVE_DEFENDER,
            Hd2dWeaponStyle.V5_VECTOR_WEAPON,
            Hd2dWeaponStyle.PHANTOM_NAVIGATOR,
            Hd2dWeaponStyle.MAGNA_BLASTER,
            -> BLASTER

            Hd2dWeaponStyle.TYRANNO_STAFF,
            Hd2dWeaponStyle.BRACHIO_STAFF,
            Hd2dWeaponStyle.THUNDER_STAFF,
            Hd2dWeaponStyle.MAGI_STAFF,
            Hd2dWeaponStyle.MERMAID_HYDRO_STAFF,
            Hd2dWeaponStyle.GOLDEN_POWER_STAFF,
            -> STAFF

            Hd2dWeaponStyle.MAGI_AXE,
            Hd2dWeaponStyle.ASTRO_AXE,
            Hd2dWeaponStyle.LION_HAMMER,
            -> AXE

            Hd2dWeaponStyle.POWER_LANCE,
            Hd2dWeaponStyle.LUNAR_LANCE,
            -> SPEAR

            Hd2dWeaponStyle.SILVERIZER,
            Hd2dWeaponStyle.DELTA_BATON,
            Hd2dWeaponStyle.TITANIUM_LASER,
            -> SPECIAL_FORM

            Hd2dWeaponStyle.PTERA_GRIPS,
            Hd2dWeaponStyle.AQUITIAN_BEAR_GAUNTLET,
            Hd2dWeaponStyle.WOLF_MORPHER_CLAW,
            Hd2dWeaponStyle.TURBO_STAR_CHARGERS,
            Hd2dWeaponStyle.HERMES_SHIELD,
            -> SIGNATURE_UNIQUE

            null -> SIGNATURE_UNIQUE
        }
    }
}

/**
 * Multi-layer rendering order separating background/floor residue, base pixel silhouettes,
 * bright energy cores, localized cinematic glow, particles, hit flashes, and aftermath smoke.
 */
enum class VfxRenderLayer(val sortOrder: Int) {
    BATTLEFIELD_FLOOR(0),
    BEHIND_UNIT(1),
    BASE_EFFECT(2),
    ENERGY_CORE(3),
    OUTER_GLOW(4),
    PARTICLES(5),
    IMPACT_FLASH(6),
    SMOKE_AFTERMATH(7),
    SCREEN_CINEMATIC(8),
}

enum class VfxAttachmentPoint {
    CASTER_ORIGIN,
    CASTER_WEAPON_TIP,
    CASTER_FEET,
    PROJECTILE_PATH,
    TARGET_CENTER,
    TARGET_HEAD,
    TARGET_FEET,
    TEAM_AURA,
    BATTLEFIELD_CENTER,
    FULL_SCREEN,
}

enum class VfxPlaybackBehavior {
    ONE_SHOT,
    LOOPING,
    PING_PONG,
    SUSTAINED_STATUS,
    CINEMATIC_SEQUENCE,
}

enum class VfxPerformancePriority(val weight: Int) {
    AMBIENT(1),
    STANDARD(2),
    HIGH(3),
    CRITICAL(4),
}

/**
 * Configurable Android quality tier controlling concurrent VFX caps, particle density,
 * localized cinematic lighting passes, and screen shake amplitude.
 */
enum class VfxQualityPreset(
    val displayName: String,
    val maxConcurrentEffects: Int,
    val particleBudgetScale: Float,
    val enableOuterGlowPass: Boolean,
    val enableBattlefieldResidue: Boolean,
    val shakeAmplitudeScale: Float,
) {
    LOW(
        displayName = "Performance",
        maxConcurrentEffects = 6,
        particleBudgetScale = 0.50f,
        enableOuterGlowPass = false,
        enableBattlefieldResidue = false,
        shakeAmplitudeScale = 0.65f,
    ),
    MEDIUM(
        displayName = "Balanced",
        maxConcurrentEffects = 12,
        particleBudgetScale = 0.80f,
        enableOuterGlowPass = true,
        enableBattlefieldResidue = true,
        shakeAmplitudeScale = 0.88f,
    ),
    HIGH(
        displayName = "HD Pixel Cinematic",
        maxConcurrentEffects = 20,
        particleBudgetScale = 1.00f,
        enableOuterGlowPass = true,
        enableBattlefieldResidue = true,
        shakeAmplitudeScale = 1.00f,
    ),
}

/**
 * Standard 5-stage combat VFX animation lifecycle (Art Bible Section 6).
 */
enum class VfxLifecycleStage {
    PREPARATION,
    EXECUTION,
    IMPACT,
    AFTEREFFECT,
    RECOVERY,
}

/**
 * Configurable 5-stage normalized timing fractions summing to 1.0.
 */
data class VfxStageTiming(
    val totalDurationMs: Long = 1040L,
    val preparationEnd: Float = 0.18f,
    val executionEnd: Float = 0.46f,
    val impactEnd: Float = 0.72f,
    val aftereffectEnd: Float = 0.90f,
) {
    fun stageAt(progress: Float): VfxLifecycleStage {
        val p = progress.coerceIn(0f, 1f)
        return when {
            p < preparationEnd -> VfxLifecycleStage.PREPARATION
            p < executionEnd -> VfxLifecycleStage.EXECUTION
            p < impactEnd -> VfxLifecycleStage.IMPACT
            p < aftereffectEnd -> VfxLifecycleStage.AFTEREFFECT
            else -> VfxLifecycleStage.RECOVERY
        }
    }

    fun stageLocalProgress(progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        return when {
            p < preparationEnd -> (p / preparationEnd.coerceAtLeast(0.01f)).coerceIn(0f, 1f)
            p < executionEnd -> ((p - preparationEnd) / (executionEnd - preparationEnd).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
            p < impactEnd -> ((p - executionEnd) / (impactEnd - executionEnd).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
            p < aftereffectEnd -> ((p - impactEnd) / (aftereffectEnd - impactEnd).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
            else -> ((p - aftereffectEnd) / (1f - aftereffectEnd).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        }
    }

    companion object {
        /** Deliberate, punchy 1x cadence for basic strikes & enemy attacks without feeling rushed. */
        val FAST_BASIC = VfxStageTiming(
            totalDurationMs = 860L,
            preparationEnd = 0.14f,
            executionEnd = 0.44f,
            impactEnd = 0.72f,
            aftereffectEnd = 0.88f,
        )
        /** Theatrical 1x choreography for weapon abilities, Grid Power, Mystic Force spells, healing, and elites. */
        val SIGNATURE_SPECIAL = VfxStageTiming(
            totalDurationMs = 1080L,
            preparationEnd = 0.16f,
            executionEnd = 0.48f,
            impactEnd = 0.74f,
            aftereffectEnd = 0.90f,
        )
        /** Monumental 1x cadence for Zord beams, Megazord finishers, Mode Changes, and Team Combos. */
        val COLOSSAL_FINISHER = VfxStageTiming(
            totalDurationMs = 1380L,
            preparationEnd = 0.16f,
            executionEnd = 0.50f,
            impactEnd = 0.78f,
            aftereffectEnd = 0.92f,
        )
        /** Crisp reactive burst for hit sparks, shield shatters, component breaks, and status ticks. */
        val REACTIVE_BURST = VfxStageTiming(
            totalDurationMs = 640L,
            preparationEnd = 0.10f,
            executionEnd = 0.32f,
            impactEnd = 0.66f,
            aftereffectEnd = 0.86f,
        )
        /** 8-stage full cinematic pacing for Lv.50 Ranger Ultimates. */
        val ULTIMATE_CINEMATIC = VfxStageTiming(
            totalDurationMs = 1640L,
            preparationEnd = 0.18f,
            executionEnd = 0.52f,
            impactEnd = 0.78f,
            aftereffectEnd = 0.92f,
        )
    }
}

/**
 * 8-stage Ultimate cinematic progression checkpoints (Art Bible Section 5 — VFX 09).
 */
enum class UltimateCinematicStage(val label: String, val startFraction: Float, val endFraction: Float) {
    ACTIVATION_FLASH("Activation Flash", 0.00f, 0.10f),
    ENERGY_BUILDUP("Energy Buildup", 0.10f, 0.24f),
    CHARACTER_FOCUS("Character Focus", 0.24f, 0.38f),
    WEAPON_TRANSFORM_CHARGE("Weapon Charge", 0.38f, 0.52f),
    ATTACK_EXECUTION("Attack Execution", 0.52f, 0.68f),
    CLIMACTIC_IMPACT("Climactic Impact", 0.68f, 0.82f),
    EXPLOSION_AFTERMATH("Explosion Aftermath", 0.82f, 0.92f),
    RETURN_TO_BATTLEFIELD("Return to Battlefield", 0.92f, 1.00f);

    companion object {
        fun at(progress: Float): UltimateCinematicStage {
            val p = progress.coerceIn(0f, 0.999f)
            return entries.firstOrNull { p >= it.startFraction && p < it.endFraction } ?: RETURN_TO_BATTLEFIELD
        }
    }
}

/**
 * Optional transparent PNG sprite-sheet asset descriptor (Art Bible Section 8).
 * If [drawableResName] is null or not yet bundled in `res/drawable*`, the framework
 * gracefully uses the multi-layer HD pixel-art procedural renderer (`fallbackToProcedural = true`).
 */
data class VfxSpriteSheetRef(
    val drawableResName: String? = null,
    val frameWidthPx: Int = 128,
    val frameHeightPx: Int = 128,
    val columns: Int = 4,
    val rows: Int = 2,
    val frameCount: Int = 8,
    val frameDurationMs: Int = 85,
    val originNormalized: Offset = Offset(0.5f, 0.5f),
    val supportsSpriteSheetLayerSplit: Boolean = true,
    val fallbackToProcedural: Boolean = true,
)

data class VfxParticleConfig(
    val count: Int = 10,
    val shape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
    val spreadRadiusDp: Float = 42f,
    val riseBias: Float = 0.25f,
    val pixelSizeScale: Float = 1.0f,
    val includeSmokeAftermath: Boolean = false,
    val includeDustGroundPuff: Boolean = false,
)

data class VfxLightingConfig(
    val enableLocalizedBloom: Boolean = true,
    val bloomRadiusMultiplier: Float = 1.35f,
    val bloomAlpha: Float = 0.42f,
    val rimHighlightAlpha: Float = 0.68f,
    val screenFlashCapAlpha: Float = 0.16f,
    val allowFullScreenTakeover: Boolean = false,
)

/**
 * Visual render pattern telling the HD pixel-art Canvas renderer which bespoke silhouette
 * choreography to draw for a registered effect.
 */
enum class VfxRenderPattern {
    // Physical (VFX 01)
    MELEE_IMPACT_BURST,
    SWORD_ARC_SLASH,
    AXE_HEAVY_CLEAVE,
    SPEAR_PIERCE_THRUST,
    DAGGER_CROSS_FLURRY,
    STAFF_SHOCK_SWING,
    BLUNT_CRUSH_WAVE,
    GROUND_DUST_SLAM,

    // Energy (VFX 02)
    GRID_POWER_SURGE,
    ENERGY_BLAST_BOLT,
    ENERGY_SPHERE_DETONATION,
    ENERGY_BEAM_CANNON,
    ENERGY_WAVE_SWEEP,

    // Elemental (VFX 03)
    ELEMENTAL_SIGNATURE_BURST,

    // Weapon (VFX 04)
    WEAPON_ATTACHED_TRAIL,
    BOW_ENERGY_VOLLEY,
    BLASTER_BARRAGE,
    COMBINED_WEAPON_CONVERGENCE,

    // Healing & Support (VFX 05)
    HEAL_SINGLE_BEACON,
    HEAL_TEAM_SANCTUARY,
    ENERGY_RESTORE_RING,
    CLEANSE_PURIFICATION,

    // Buffs & Debuffs (VFX 06)
    STATUS_GEOMETRIC_GLYPH,

    // Defensive (VFX 07)
    DEFENSE_HEX_SHIELD,
    SHIELD_IMPACT_RIPPLE,
    SHIELD_SHATTER_BURST,

    // Transformations & Summons (VFX 08)
    POWER_ACTIVATION_PILLAR,
    WEAPON_SUMMON_FLASH,
    ZORD_SUMMON_BEACON,

    // Ultimates (VFX 09)
    ULTIMATE_FINISHER_NOVA,

    // Enemies (VFX 10)
    ENEMY_DARK_STRIKE,
    ENEMY_FACTION_BEAM,
    BOSS_PHASE_AURA,

    // Zords & Megazords (VFX 11 & 12)
    ZORD_MECHANICAL_CANNON,
    ZORD_MISSILE_SALVO,
    ZORD_COMPONENT_BREAK_SPARKS,
    MEGAZORD_COLOSSAL_SLASH,
    MEGAZORD_FINISHER_BEAM,

    // Battlefield (VFX 13)
    BATTLEFIELD_CRACK_RESIDUE,
    BATTLEFIELD_SMOKE_EMBERS,

    // Victory & Defeat (VFX 14)
    TARGET_DEFEAT_DISSOLVE,
    VICTORY_CELEBRATION_BURST,
}

/**
 * Distinct geometric glyph type for Buffs & Debuffs (VFX 06) so status state is NEVER color-only.
 */
enum class VfxStatusGlyph(val displayLabel: String) {
    UPWARD_CHEVRONS("ATK+"),
    IRON_DIAMOND("DEF+"),
    HEX_BARRIER("SHD"),
    MOTION_ARCS("EVA+"),
    SPEED_WINGS("SPD+"),
    CRIT_CROSSHAIR("CRT+"),
    FLAME_LICKS("BRN"),
    ORBIT_STARS("STN"),
    SLEEP_Z_MOTES("SLP"),
    TOXIC_BUBBLES("PSN"),
    CRACKED_SHIELD("BRK"),
    BROKEN_ARROW_DOWN("WKN"),
    DISRUPTED_OPTIC("ACC-"),
    DRAIN_SPIRAL("EP-"),
    SUPPRESSED_GRID("GSUP"),
    SCRAMBLED_WAVE("MRPH"),
    LOCK_CHAIN("LOCK"),
    CORRUPTION_SPIKES("CRPT"),
    FROST_PRISM("FRZ"),
    SHOCK_ZIGZAG("SHK"),
}

/**
 * Complete centralized VFX Registry specification record (Art Bible Section 4A).
 */
data class VfxEffectSpec(
    val id: String,
    val displayName: String,
    val category: VfxCategory,
    val associatedEventOrAbility: String,
    val pattern: VfxRenderPattern,
    val isReusableFoundation: Boolean = false,
    val rangerId: String? = null,
    val weaponFamily: VfxWeaponFamily? = null,
    val enemyFaction: EnemyFaction? = null,
    val zordOrMegazordId: String? = null,
    val element: VfxElementType = VfxElementType.NONE,
    val statusGlyph: VfxStatusGlyph? = null,
    val spriteSheet: VfxSpriteSheetRef = VfxSpriteSheetRef(),
    val timing: VfxStageTiming = VfxStageTiming.FAST_BASIC,
    val playbackBehavior: VfxPlaybackBehavior = VfxPlaybackBehavior.ONE_SHOT,
    val attachment: VfxAttachmentPoint = VfxAttachmentPoint.TARGET_CENTER,
    val primaryLayer: VfxRenderLayer = VfxRenderLayer.BASE_EFFECT,
    val activeLayers: List<VfxRenderLayer> = listOf(
        VfxRenderLayer.BASE_EFFECT,
        VfxRenderLayer.ENERGY_CORE,
        VfxRenderLayer.OUTER_GLOW,
        VfxRenderLayer.PARTICLES,
        VfxRenderLayer.IMPACT_FLASH,
    ),
    val defaultPrimaryColor: Color = MorphinGold,
    val defaultSecondaryColor: Color = CyberCyan,
    val scale: Float = 1.0f,
    val alpha: Float = 1.0f,
    val particleConfig: VfxParticleConfig = VfxParticleConfig(),
    val lightingConfig: VfxLightingConfig = VfxLightingConfig(),
    val performancePriority: VfxPerformancePriority = VfxPerformancePriority.STANDARD,
    val sfxReference: String? = null,
    val fallbackEffectId: String = "vfx_core_impact_flash",
)

/**
 * 3-Layer Visual Identity Context (Art Bible Section 7):
 * 1. Ranger / Unit Identity (season, palette, canon energy motif)
 * 2. Weapon Identity (signature weapon family & visual style)
 * 3. Ability Identity (move style, Grid Power style, element, Zord/Megazord scale, faction)
 */
data class VfxIdentityContext(
    val unitId: String,
    val season: RangerSeason? = null,
    val energyMotif: RangerEnergyMotif? = null,
    val weaponStyle: Hd2dWeaponStyle? = null,
    val weaponFamily: VfxWeaponFamily = VfxWeaponFamily.SIGNATURE_UNIQUE,
    val element: VfxElementType = VfxElementType.NONE,
    val primaryColor: Color = MorphinGold,
    val secondaryColor: Color = CyberCyan,
    val isZord: Boolean = false,
    val isMegazord: Boolean = false,
    val zordOrMegazordId: String? = null,
    val enemyFaction: EnemyFaction? = null,
    val enemyTier: EnemyVisualTier? = null,
    val gridPowerStyle: GridPowerVfxStyle? = null,
    val comboStyle: ComboVfxStyle? = null,
    val ultimateStyle: UltimateCinematicStyle? = null,
    val equippedAlternateWeaponId: String? = null,
    val preferResolvedWeaponPalette: Boolean = false,
    val suitFormId: String? = null,
    val vfxKind: VfxKind? = null,
    val enemyCodexKey: String? = null,
    val abilityName: String? = null,
)

/**
 * Standard Combat Events driving the VFX Manager (Art Bible Section 11).
 * Strictly read-only presentation triggers emitted after authoritative combat resolution.
 */
enum class CombatVfxEventType {
    ATTACK_STARTED,
    WEAPON_ABILITY_ACTIVATED,
    PROJECTILE_LAUNCHED,
    ATTACK_CONNECTED,
    DAMAGE_APPLIED,
    CRITICAL_HIT,
    TARGET_DEFEATED,
    HEALING_APPLIED,
    BUFF_APPLIED,
    DEBUFF_APPLIED,
    SHIELD_ACTIVATED,
    SHIELD_IMPACTED,
    SHIELD_BROKEN,
    ULTIMATE_ACTIVATED,
    ZORD_SUMMONED,
    ZORD_ATTACK_EXECUTED,
    MEGAZORD_ATTACK_EXECUTED,
    ZORD_COMPONENT_BROKEN,
    BOSS_PHASE_SHIFT,
    BATTLE_COMPLETED_VICTORY,
}

/**
 * Presentation-only event dispatched into [CombatVfxManager].
 * Never mutates combat stats, HP, EP, cooldowns, turn order, or progression.
 */
data class CombatVfxEvent(
    val eventId: Long,
    val eventType: CombatVfxEventType,
    val attackerId: String,
    val targetIds: List<String>,
    val primaryColor: Color,
    val secondaryColor: Color,
    val vfxKind: VfxKind? = null,
    val explicitEffectId: String? = null,
    val abilityName: String? = null,
    val abilityEffectType: AbilityEffectType? = null,
    val gridPowerStyle: GridPowerVfxStyle? = null,
    val comboStyle: ComboVfxStyle? = null,
    val ultimateStyle: UltimateCinematicStyle? = null,
    val statusEffect: StatusEffectType? = null,
    val weaponStyle: Hd2dWeaponStyle? = null,
    val enemyFaction: EnemyFaction? = null,
    val enemyTier: EnemyVisualTier? = null,
    val isCrit: Boolean = false,
    val hitCount: Int = 1,
    val isTeamScope: Boolean = false,
    val isCleanse: Boolean = false,
    val isZord: Boolean = false,
    val isMegazord: Boolean = false,
    val zordOrMegazordId: String? = null,
    val season: RangerSeason? = null,
    val energyMotif: RangerEnergyMotif? = null,
    val originAnchor: Offset? = null,
    val originAnchors: List<Offset> = emptyList(),
    val targetAnchors: List<Offset> = emptyList(),
    val participatingUnitIds: List<String> = emptyList(),
    val equippedAlternateWeaponId: String? = null,
    val preferResolvedWeaponPalette: Boolean = false,
    val suitFormId: String? = null,
    val enemyCodexKey: String? = null,
)

/**
 * Live runtime instance managed by [CombatVfxManager] with bounded lifecycle and clean termination.
 */
data class ActiveVfxInstance(
    val instanceId: Long,
    val spec: VfxEffectSpec,
    val identity: VfxIdentityContext,
    val eventType: CombatVfxEventType,
    val attackerId: String,
    val targetIds: List<String>,
    val elapsedMs: Long = 0L,
    val durationMs: Long = spec.timing.totalDurationMs.coerceAtLeast(120L),
    val scaleMultiplier: Float = 1.0f,
    val isCrit: Boolean = false,
    val hitCount: Int = 1,
    val isTeamScope: Boolean = false,
    val usedFallback: Boolean = false,
    val syncedExternalEventId: Long? = null,
    val participatingUnitIds: List<String> = emptyList(),
    val originAnchors: List<Offset> = emptyList(),
) {
    val progress: Float
        get() = (elapsedMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    val currentStage: VfxLifecycleStage
        get() = spec.timing.stageAt(progress)

    val stageLocalProgress: Float
        get() = spec.timing.stageLocalProgress(progress)

    val isComplete: Boolean
        get() = spec.playbackBehavior != VfxPlaybackBehavior.LOOPING &&
            spec.playbackBehavior != VfxPlaybackBehavior.SUSTAINED_STATUS &&
            elapsedMs >= durationMs

    fun activeSpriteFrameIndex(): Int {
        val count = spec.spriteSheet.frameCount.coerceAtLeast(1)
        return (progress * count).toInt().coerceIn(0, count - 1)
    }
}

/**
 * Helper colors for consistent HD pixel-art lighting accents.
 */
object VfxPaletteTokens {
    val InkOutline = Color(0xFF05070C)
    val PureHighlight = Color(0xFFFFFFFF)
    val SteelSpark = Color(0xFFE2E8F0)
    val HealEmerald = DragonEmerald
    val HealMint = Color(0xFF86EFAC)
    val ShieldCyan = CyberCyan
    val DangerFlare = DangerRed
    val CrimsonStrike = RangerCrimson
    val CobaltIon = RangerBlue
    val SolarGold = RangerYellow
    val VoidViolet = ShadowViolet
    val MorphinCrestGold = MorphinGold
    val DustWarm = Color(0xFFCBB696)
    val SmokeSlate = Color(0xFF64748B)
}
