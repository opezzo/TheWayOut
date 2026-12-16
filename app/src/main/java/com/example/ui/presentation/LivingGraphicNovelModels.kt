package com.example.ui.presentation

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.model.RewardToastItem
import com.example.ui.components.LivingGraphicNovelTier
import com.example.ui.hd2d.anim.HdVfxCueType
import com.example.ui.theme.MorphinGold

/**
 * Unified four-level presentation taxonomy for Ranger Saga's Living Graphic Novel System.
 * All four levels are orchestrated by a single [LivingGraphicNovelDirector] and rendered
 * through one shared scene composition foundation.
 */
enum class PresentationLevel(val tierNumber: Int, val defaultPriority: Int) {
    /** Routine notifications, announcements, and lightweight non-blocking updates. */
    LEVEL_1_COMPACT(tierNumber = 1, defaultPriority = 100),

    /** Mission completions, rewards, achievements, milestones, and spotlight progression reveals. */
    LEVEL_2_ANIMATED_REVEAL(tierNumber = 2, defaultPriority = 200),

    /** Signature cinematic reveals for Rangers, approved alternate suits, Zords, villains, and weapons. */
    LEVEL_3_SIGNATURE_CINEMATIC(tierNumber = 3, defaultPriority = 300),

    /** Multi-scene graphic novel sequences for campaign cinematics, major story events, and boss intros. */
    LEVEL_4_GRAPHIC_NOVEL_SEQUENCE(tierNumber = 4, defaultPriority = 400);

    fun toLegacyTier(): LivingGraphicNovelTier = when (this) {
        LEVEL_1_COMPACT -> LivingGraphicNovelTier.LEVEL_1_BANNER
        LEVEL_2_ANIMATED_REVEAL -> LivingGraphicNovelTier.LEVEL_2_SPOTLIGHT
        LEVEL_3_SIGNATURE_CINEMATIC -> LivingGraphicNovelTier.LEVEL_3_REVEAL
        LEVEL_4_GRAPHIC_NOVEL_SEQUENCE -> LivingGraphicNovelTier.LEVEL_4_CONFRONTATION
    }

    companion object {
        fun fromLegacyTier(tier: LivingGraphicNovelTier): PresentationLevel = when (tier) {
            LivingGraphicNovelTier.LEVEL_1_BANNER -> LEVEL_1_COMPACT
            LivingGraphicNovelTier.LEVEL_2_SPOTLIGHT -> LEVEL_2_ANIMATED_REVEAL
            LivingGraphicNovelTier.LEVEL_3_REVEAL -> LEVEL_3_SIGNATURE_CINEMATIC
            LivingGraphicNovelTier.LEVEL_4_CONFRONTATION -> LEVEL_4_GRAPHIC_NOVEL_SEQUENCE
        }
    }
}

/**
 * Semantic presentation event categories used for level selection, priority sorting,
 * deduplication, and queue policy.
 */
enum class PresentationCategory {
    NOTIFICATION,
    ANNOUNCEMENT,
    MISSION_COMPLETION,
    REWARD_GRANT,
    ACHIEVEMENT,
    MILESTONE,
    RANGER_UNLOCK,
    ALTERNATE_SUIT_UNLOCK,
    VILLAIN_UNLOCK,
    ZORD_UNLOCK,
    WEAPON_UNLOCK,
    ITEM_UNLOCK,
    CAMPAIGN_CINEMATIC,
    STORY_EVENT,
    BOSS_INTRODUCTION,
    DUNGEON_EVENT,
}

/**
 * Entity classification for a subject appearing on the Living Graphic Novel stage.
 */
enum class PresentationSubjectKind {
    RANGER,
    ZORD,
    VILLAIN_OR_BOSS,
    WEAPON,
    ITEM_OR_REWARD,
    MENTOR_OR_NPC,
    VEHICLE_OR_SHUTTLE,
    ENVIRONMENTAL_OBJECT,
}

/**
 * Declarative subject reference resolved dynamically through [PresentationAssetResolver].
 * Never hardcodes per-Ranger engine logic; identity drives animation package & art lookup.
 */
data class PresentationSubjectRef(
    val kind: PresentationSubjectKind,
    val entityId: String,
    val displayName: String,
    val suitFormId: String? = null,
    val alternateWeaponId: String? = null,
    val zordFormId: String = "",
    val isGiant: Boolean = false,
    val accentColor: Color = MorphinGold,
    @param:DrawableRes val fallbackDrawableRes: Int = 0,
    val stageAnchorX: Float = 0.50f,
    val stageGroundY: Float = 0.84f,
    val facingLeft: Boolean = false,
    val preferredAnimStateKey: String? = null,
)

/**
 * Camera framing and smooth motion parameters in normalized stage space.
 */
data class PresentationCameraSpec(
    val startZoom: Float = 1.0f,
    val endZoom: Float = 1.06f,
    val startPanX: Float = 0f,
    val endPanX: Float = 0f,
    val startPanY: Float = 0f,
    val endPanY: Float = 0f,
    val shakeIntensity: Float = 0f,
    val dramaticLetterbox: Float = 0.08f,
)

/**
 * Presentation-only environmental composition directive.
 * Selects the shared world environment and optional presentation-only animated visual effects
 * without ever mutating gameplay or dungeon state.
 */
data class PresentationEnvironmentDirective(
    val environmentId: String? = null,
    val machineMoonBaseFloor: Int? = null,
    val animateMonitors: Boolean = true,
    val animateConduits: Boolean = true,
    val animateSteamAndSparks: Boolean = true,
    val animateReactorGlow: Boolean = true,
    val showGoldZeoCrestGlow: Boolean = false,
    val lightingTint: Color = MorphinGold,
    val lightingIntensity: Float = 0.35f,
)

/**
 * Presentation-owned VFX cue timed within a scene beat.
 * Completely separate from [com.example.combat.vfx.CombatVfxManager] so dismissing a cinematic
 * never clears active gameplay combat VFX.
 */
data class PresentationVfxBeat(
    val cueType: HdVfxCueType,
    val startFraction: Float = 0.15f,
    val endFraction: Float = 0.85f,
    val anchorX: Float = 0.50f,
    val anchorY: Float = 0.48f,
    val primaryColor: Color = MorphinGold,
    val accentColor: Color = Color.White,
    val intensity: Float = 0.85f,
)

/**
 * Optional audio cue descriptor for future or plugged-in audio playback.
 */
data class PresentationAudioCue(
    val cueId: String,
    val volume: Float = 1f,
)

/**
 * Extensible audio hook invoked by [LivingGraphicNovelDirector] when scene beats start or stop.
 */
fun interface PresentationAudioCueHook {
    fun onAudioCue(cue: PresentationAudioCue)

    companion object {
        val NoOp: PresentationAudioCueHook = PresentationAudioCueHook { }
    }
}

/**
 * Scene-aware dialogue card dock position chosen so dialogue never obscures focal characters,
 * Zords, weapons, or key scene architecture while staying steady across consecutive beats.
 */
enum class PresentationDialoguePlacement {
    /** Dock dialogue at the lower edge while framing focal artwork cleanly in the upper stage band. */
    BOTTOM,

    /** Dock dialogue at the upper band below the header while keeping the lower stage wide open. */
    TOP,
}

/**
 * Coordinated visual transition style between consecutive graphic-novel beats.
 */
enum class PresentationTransitionStyle {
    /** Smooth calm opacity crossfade for consecutive dialogue beats in the same scene. */
    CROSSFADE,

    /** Gentle directional graphic-novel panel push when shifting vantage point or subject focus. */
    CINEMATIC_PUSH,

    /** Deep dramatic fade into obsidian black for Act finales and dramatic cliffhangers. */
    CUT_TO_BLACK,
}

/**
 * Stage choreography phase inside a Mission Victory Living Graphic Novel presentation.
 */
enum class VictoryStagePhase {
    /** Individual participating Ranger victory pose spotlight with character weapon showcase. */
    INDIVIDUAL_SPOTLIGHT,

    /** Coordinated combined team roll call & formation across the authentic mission battlefield. */
    TEAM_ROLL_CALL,
}

/**
 * Authoritative per-Ranger victory & roll-call record for a Ranger who actually participated
 * in the completed mission. Each participating Ranger appears strictly once.
 */
data class ParticipatingRangerVictoryRecord(
    val rangerId: String,
    val displayName: String,
    val seasonLabel: String = "",
    val suitFormId: String? = null,
    val suitLabel: String? = null,
    val alternateWeaponId: String? = null,
    val weaponName: String? = null,
    @param:DrawableRes val weaponDrawableRes: Int = 0,
    val accentColor: Color = MorphinGold,
    val survived: Boolean = true,
    val hasVerifiedVictoryAsset: Boolean = true,
    val hasVerifiedRollCallAsset: Boolean = true,
    val victoryPoseTitle: String = "Signature Victory Stance",
    val missingAssetNotice: String? = null,
    val subjectRef: PresentationSubjectRef,
)

/**
 * Computed normalized placement for a single Ranger in a combined team roll call / formation.
 */
data class VictoryEnsembleSlot(
    val index: Int,
    val anchorX: Float,
    val groundY: Float,
    val scaleMultiplier: Float,
    val rowIndex: Int,
    val facingLeft: Boolean,
    val phaseOffsetMs: Long,
)

/**
 * Pure responsive formation geometry solver for Combined Ranger Roll Call & Team Victory Poses
 * on [LivingGraphicNovelSceneCanvas].
 *
 * Guarantees:
 * - Solo (1) centers cleanly as a hero spotlight.
 * - Standard teams (2–6) use balanced staggered chevron/V formations with full horizontal/vertical margin.
 * - Large teams (7+) automatically transition to a staggered 2-row tiered formation so every
 *   participating Ranger remains clearly visible, non-overlapping, unclipped, and readable.
 */
object VictoryEnsembleLayoutSolver {
    fun computeLayout(
        teamSize: Int,
        patternName: String? = null,
    ): List<VictoryEnsembleSlot> {
        val count = teamSize.coerceAtLeast(0)
        if (count == 0) return emptyList()
        if (count == 1) {
            return listOf(
                VictoryEnsembleSlot(
                    index = 0,
                    anchorX = 0.50f,
                    groundY = 0.87f,
                    scaleMultiplier = 1.0f,
                    rowIndex = 0,
                    facingLeft = false,
                    phaseOffsetMs = 0L,
                ),
            )
        }
        if (count <= 6) {
            val patternElevationBoost = when (patternName) {
                "MMPR_DIAMOND", "DINO_CHEVRON", "NINJA_CYCLONE" -> 0.015f
                "MYSTIC_ARC", "IN_SPACE_WING", "ALIEN_WAVE" -> 0.020f
                else -> 0.010f
            }
            val (xs, ys, baseScale) = when (count) {
                2 -> Triple(
                    listOf(0.35f, 0.65f),
                    listOf(0.86f, 0.86f),
                    0.90f,
                )
                3 -> Triple(
                    listOf(0.50f, 0.24f, 0.76f),
                    listOf(0.88f, 0.82f - patternElevationBoost, 0.82f - patternElevationBoost),
                    0.82f,
                )
                4 -> Triple(
                    listOf(0.39f, 0.61f, 0.19f, 0.81f),
                    listOf(0.88f, 0.88f, 0.81f - patternElevationBoost, 0.81f - patternElevationBoost),
                    0.75f,
                )
                5 -> Triple(
                    listOf(0.50f, 0.32f, 0.68f, 0.15f, 0.85f),
                    listOf(
                        0.89f,
                        0.84f - patternElevationBoost * 0.5f,
                        0.84f - patternElevationBoost * 0.5f,
                        0.79f - patternElevationBoost,
                        0.79f - patternElevationBoost,
                    ),
                    0.69f,
                )
                else -> Triple(
                    listOf(0.42f, 0.58f, 0.26f, 0.74f, 0.12f, 0.88f),
                    listOf(
                        0.89f,
                        0.89f,
                        0.83f - patternElevationBoost * 0.5f,
                        0.83f - patternElevationBoost * 0.5f,
                        0.77f - patternElevationBoost,
                        0.77f - patternElevationBoost,
                    ),
                    0.63f,
                )
            }
            return List(count) { idx ->
                val x = xs[idx].coerceIn(0.11f, 0.89f)
                val y = ys[idx].coerceIn(0.70f, 0.90f)
                val facingLeft = x > 0.54f
                VictoryEnsembleSlot(
                    index = idx,
                    anchorX = x,
                    groundY = y,
                    scaleMultiplier = baseScale,
                    rowIndex = if (y < 0.84f) 1 else 0,
                    facingLeft = facingLeft,
                    phaseOffsetMs = idx * 140L,
                )
            }
        }

        // Large teams (7+): staggered 2-row tiered formation so back row sits cleanly between front row
        val frontCount = (count + 1) / 2
        val backCount = count - frontCount
        val frontScale = (0.58f - ((frontCount - 4).coerceAtLeast(0) * 0.03f)).coerceAtLeast(0.48f)
        val backScale = (frontScale * 0.90f).coerceAtLeast(0.46f)
        val result = ArrayList<VictoryEnsembleSlot>(count)

        for (i in 0 until frontCount) {
            val frac = if (frontCount == 1) 0.5f else i.toFloat() / (frontCount - 1).toFloat()
            val x = (0.12f + frac * 0.76f).coerceIn(0.11f, 0.89f)
            result.add(
                VictoryEnsembleSlot(
                    index = i,
                    anchorX = x,
                    groundY = 0.89f,
                    scaleMultiplier = frontScale,
                    rowIndex = 0,
                    facingLeft = x > 0.54f,
                    phaseOffsetMs = i * 115L,
                ),
            )
        }
        for (j in 0 until backCount) {
            val frac = if (backCount == 1) 0.5f else j.toFloat() / (backCount - 1).toFloat()
            val x = (0.17f + frac * 0.66f).coerceIn(0.13f, 0.87f)
            val idx = frontCount + j
            result.add(
                VictoryEnsembleSlot(
                    index = idx,
                    anchorX = x,
                    groundY = 0.74f,
                    scaleMultiplier = backScale,
                    rowIndex = 1,
                    facingLeft = x > 0.54f,
                    phaseOffsetMs = idx * 115L,
                ),
            )
        }
        return result
    }
}

/**
 * A single timed graphic-novel beat/scene within a Level 2, 3, or 4 presentation.
 */
data class PresentationSceneBeat(
    val id: String,
    val kicker: String = "",
    val title: String = "",
    val speakerName: String = "",
    val speakerRole: String = "",
    val dialogue: String = "",
    val captionNarration: String? = null,
    val locationLabel: String = "",
    val durationMs: Long = 2600L,
    val autoAdvance: Boolean = false,
    val isCutToBlack: Boolean = false,
    val accentColor: Color = MorphinGold,
    val primarySubject: PresentationSubjectRef? = null,
    val secondarySubject: PresentationSubjectRef? = null,
    val ensembleSubjects: List<PresentationSubjectRef> = emptyList(),
    val ensembleScaleMultipliers: List<Float> = emptyList(),
    val ensemblePhaseOffsetsMs: List<Long> = emptyList(),
    val preferredAnimStateKey: String? = null,
    val camera: PresentationCameraSpec = PresentationCameraSpec(),
    val environment: PresentationEnvironmentDirective = PresentationEnvironmentDirective(),
    val vfxBeats: List<PresentationVfxBeat> = emptyList(),
    val badges: List<String> = emptyList(),
    val audioCue: PresentationAudioCue? = null,
    val dialoguePlacement: PresentationDialoguePlacement = PresentationDialoguePlacement.BOTTOM,
    val transitionStyle: PresentationTransitionStyle = PresentationTransitionStyle.CROSSFADE,
)

/**
 * Structured mission/battle result metadata attached to a unified Level 2 Living Graphic Novel
 * completion presentation, replacing legacy post-battle result overlays cleanly.
 */
data class MissionResultPresentationData(
    val battleInstanceId: String,
    val victory: Boolean,
    val starsEarned: Int = 0,
    val starCriteriaText: String = "",
    val modeLabel: String = "",
    val extraLines: List<String> = emptyList(),
    val canAdvanceTowerFloor: Boolean = false,
    val isAdvancingTowerFloor: Boolean = false,
    val towerAdvanceError: String? = null,
    val onAdvanceTowerFloor: (() -> Unit)? = null,
    val isSoloMission: Boolean = false,
    val participatingRangers: List<ParticipatingRangerVictoryRecord> = emptyList(),
    val formationLabel: String = "",
    val specialTeamTitle: String? = null,
    val difficultyBadge: String = "",
    val environmentDisplayName: String = "",
    val performanceScore: Int = 0,
    val maxPerformanceScore: Int = 1000,
    val previousBestStars: Int = 0,
    val pointsToNextStar: Int = 0,
    val isNewRecord: Boolean = false,
    val turnsTaken: Int = 0,
    val unitedAttacksUsed: Int = 0,
    val specialAttacksUsed: Int = 0,
    val statusAppliedCount: Int = 0,
    val supportMovesUsed: Int = 0,
    val hadActiveSynergy: Boolean = false,
    val usedZordPhase: Boolean = false,
    val bossesDefeatedCount: Int = 0,
    val raidDamageDealt: Long = 0L,
    val ratingDelta: Int = 0,
    val newlyUnlockedRangerName: String? = null,
    val actFinaleCompleted: Boolean = false,
    val missingVictoryAssetRangerIds: List<String> = emptyList(),
)

/**
 * Complete presentation payload enqueued into [LivingGraphicNovelDirector].
 *
 * Timing is strictly independent of combat speed (1x / 2x / 3x).
 */
data class PresentationEvent(
    val id: String,
    val eventKey: String = id,
    val level: PresentationLevel,
    val category: PresentationCategory,
    val priority: Int = level.defaultPriority,
    val kicker: String,
    val title: String,
    val body: String = "",
    val accentColor: Color = MorphinGold,
    val buttonLabel: String = "CONTINUE",
    val skippable: Boolean = level != PresentationLevel.LEVEL_1_COMPACT,
    val autoDismissMs: Long? = if (level == PresentationLevel.LEVEL_1_COMPACT) 3200L else null,
    val persistCompletionKey: String? = null,
    val allowReplayIfSeen: Boolean = true,
    val isErrorNotice: Boolean = false,
    val primarySubject: PresentationSubjectRef? = null,
    val environment: PresentationEnvironmentDirective = PresentationEnvironmentDirective(),
    val scenes: List<PresentationSceneBeat> = emptyList(),
    val rewardItems: List<RewardToastItem> = emptyList(),
    val missionResult: MissionResultPresentationData? = null,
    val combatSpeedIndependent: Boolean = true,
    val onComplete: (() -> Unit)? = null,
    val onDismiss: (() -> Unit)? = null,
) {
    /** Resolved ordered scene list (always at least 1 scene for Level 2–4 orchestration). */
    val effectiveScenes: List<PresentationSceneBeat>
        get() = scenes.ifEmpty {
            listOf(
                PresentationSceneBeat(
                    id = "${id}_scene_0",
                    kicker = kicker,
                    title = title,
                    dialogue = body,
                    accentColor = accentColor,
                    primarySubject = primarySubject,
                    environment = environment,
                    durationMs = autoDismissMs ?: 2800L,
                    autoAdvance = level == PresentationLevel.LEVEL_1_COMPACT,
                ),
            )
        }
}
