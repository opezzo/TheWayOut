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
    val preferredAnimStateKey: String? = null,
    val camera: PresentationCameraSpec = PresentationCameraSpec(),
    val environment: PresentationEnvironmentDirective = PresentationEnvironmentDirective(),
    val vfxBeats: List<PresentationVfxBeat> = emptyList(),
    val badges: List<String> = emptyList(),
    val audioCue: PresentationAudioCue? = null,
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
