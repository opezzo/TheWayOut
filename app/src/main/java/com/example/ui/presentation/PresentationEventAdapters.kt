package com.example.ui.presentation

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.combat.BattleResultSummary
import com.example.model.BattlePassCatalog
import com.example.model.ComicPanelDef
import com.example.model.ComicSceneDef
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.model.RewardCardVisualKind
import com.example.model.RewardNotificationEvent
import com.example.model.RewardToastItem
import com.example.model.SignatureWeaponCatalog
import com.example.ui.components.LivingGraphicNovelPresentation
import com.example.ui.hd2d.anim.HdEnemyAnimState
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdVfxCueType
import com.example.ui.hd2d.anim.HdZordAnimState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet

/**
 * Integration adapters translating existing Ranger Saga gameplay, unlock, reward, campaign,
 * and Machine Moon Base event sources into unified [PresentationEvent] payloads.
 *
 * Strict Integrity Rules:
 * - Preserves existing campaign story data and dialogue verbatim (zero invented dialogue).
 * - Preserves authoritative reward items/quantities without modifying or duplicating grants.
 * - Enforces suited & helmeted Ranger presentation across every level (never civilian/morph).
 */
object PresentationEventAdapters {

    /**
     * LEVEL 4 — Adapts any existing Act I / Act II / Act III [ComicSceneDef] into a live
     * Full Graphic Novel Sequence sharing the campaign's real gameplay environments and animated
     * Ranger/Zord/Boss/Shuttle/Mentor sprites.
     */
    fun fromCampaignScene(
        scene: ComicSceneDef,
        missionId: String? = null,
        confirmLabel: String = "CONTINUE",
        onComplete: () -> Unit = {},
    ): PresentationEvent {
        val baseEnvId = PresentationEnvironmentComposer.environmentIdForCampaignContext(
            missionId = missionId,
            locationLabel = scene.locationLabel,
        )
        val sceneDialoguePlacement = resolveSceneDialoguePlacement(
            scene = scene,
            baseEnvId = baseEnvId,
        )
        var previousEnvId: String? = null
        var previousSubjectId: String? = null

        val beats = scene.panels.mapIndexed { idx, panel ->
            val panelEnvId = resolveCampaignPanelEnvironmentId(
                scene = scene,
                missionId = missionId,
                panel = panel,
                panelIndex = idx,
                baseEnvId = baseEnvId,
            )
            val (primarySubject, secondarySubject) = resolveCampaignPanelStaging(
                scene = scene,
                missionId = missionId,
                panel = panel,
                panelIndex = idx,
            )
            val badges = buildList {
                if (panel.isAlpha5Guide) add("GUIDE")
                if (panel.isTerraVentureComms) add("TERRA VENTURE")
                if (panel.highlightGridPortal) add("GRID PORTAL")
            }
            val preferredState = when (primarySubject?.kind) {
                PresentationSubjectKind.RANGER -> when {
                    idx == 0 -> HdRangerAnimState.ENTRANCE.stateKey
                    idx == scene.panels.lastIndex -> HdRangerAnimState.ROLL_CALL.stateKey
                    else -> HdRangerAnimState.BATTLE_IDLE.stateKey
                }
                PresentationSubjectKind.ZORD -> HdZordAnimState.BATTLE_STANCE.stateKey
                PresentationSubjectKind.VILLAIN_OR_BOSS -> HdEnemyAnimState.INTRO_TAUNT.stateKey
                else -> null
            }
            val transitionStyle = when {
                panel.isCutToBlack -> PresentationTransitionStyle.CUT_TO_BLACK
                idx > 0 && (panelEnvId != previousEnvId ||
                    (primarySubject?.entityId != null && primarySubject.entityId != previousSubjectId &&
                        (primarySubject.kind == PresentationSubjectKind.ZORD ||
                            primarySubject.kind == PresentationSubjectKind.VILLAIN_OR_BOSS ||
                            primarySubject.kind == PresentationSubjectKind.VEHICLE_OR_SHUTTLE))) ->
                    PresentationTransitionStyle.CINEMATIC_PUSH
                else -> PresentationTransitionStyle.CROSSFADE
            }
            previousEnvId = panelEnvId
            previousSubjectId = primarySubject?.entityId

            val vfxBeats = resolveCampaignPanelVfxBeats(panel)
            val lightingIntensity = when {
                panel.highlightGridPortal -> 0.52f
                panel.portraitKey == "explosion" || panel.portraitKey == "emp_surge" -> 0.56f
                else -> 0.30f
            }

            PresentationSceneBeat(
                id = "${scene.id}_panel_$idx",
                kicker = scene.title,
                title = scene.title,
                speakerName = panel.speakerName,
                speakerRole = panel.speakerRole,
                dialogue = panel.dialogue,
                captionNarration = panel.captionNarration,
                locationLabel = scene.locationLabel,
                durationMs = 3400L,
                autoAdvance = false,
                isCutToBlack = panel.isCutToBlack,
                accentColor = panel.accentColor,
                primarySubject = primarySubject,
                secondarySubject = secondarySubject,
                preferredAnimStateKey = preferredState,
                camera = PresentationCameraSpec(
                    startZoom = 1.0f,
                    endZoom = if (panel.highlightGridPortal || panel.portraitKey == "explosion") 1.08f else 1.04f,
                    startPanX = if (idx % 2 == 0) -0.015f else 0.015f,
                    endPanX = 0f,
                    shakeIntensity = when (panel.portraitKey) {
                        "explosion", "emp_surge" -> 0.42f
                        else -> 0f
                    },
                ),
                environment = PresentationEnvironmentDirective(
                    environmentId = panelEnvId,
                    lightingTint = panel.accentColor,
                    lightingIntensity = lightingIntensity,
                ),
                vfxBeats = vfxBeats,
                badges = badges,
                dialoguePlacement = sceneDialoguePlacement,
                transitionStyle = transitionStyle,
            )
        }

        return PresentationEvent(
            id = "campaign_${scene.id}_${System.nanoTime()}",
            eventKey = "campaign_${scene.id}",
            level = PresentationLevel.LEVEL_4_GRAPHIC_NOVEL_SEQUENCE,
            category = PresentationCategory.CAMPAIGN_CINEMATIC,
            kicker = scene.locationLabel,
            title = scene.title,
            body = scene.panels.firstOrNull()?.dialogue.orEmpty(),
            accentColor = scene.panels.firstOrNull()?.accentColor ?: MorphinGold,
            buttonLabel = confirmLabel,
            skippable = true,
            allowReplayIfSeen = true,
            environment = PresentationEnvironmentDirective(environmentId = baseEnvId),
            scenes = beats,
            onComplete = onComplete,
            onDismiss = onComplete,
        )
    }

    /**
     * LEVEL 3 — Signature 4-Scene Cinematic Reveal for any Ranger or approved alternate suit.
     * Uses registered individualized Entrance, Roll Call, Signature Ability, and Victory animations
     * dynamically from [com.example.ui.hd2d.anim.HdSpriteAnimationRegistry] without per-Ranger hardcoding.
     */
    fun forRangerUnlock(
        rangerId: String,
        suitFormId: String? = null,
        alternateWeaponId: String? = null,
        kickerOverride: String? = null,
        onComplete: (() -> Unit)? = null,
    ): PresentationEvent {
        val rangerDef = GameCatalog.getRanger(rangerId)
        val suitDef = suitFormId?.let { BattlePassCatalog.getSuitForm(it) }
        val accent = rangerDef?.color ?: MorphinGold
        val displayName = suitDef?.name ?: rangerDef?.name ?: rangerId
        val teamTitle = rangerDef?.season?.label?.ifBlank { "Morphin Grid Ranger" } ?: "Morphin Grid Ranger"
        val weaponDef = SignatureWeaponCatalog.weaponFor(rangerId)

        val subject = PresentationSubjectRef(
            kind = PresentationSubjectKind.RANGER,
            entityId = rangerId,
            displayName = displayName,
            suitFormId = suitFormId,
            alternateWeaponId = alternateWeaponId,
            accentColor = accent,
        )
        val weaponSubject = PresentationSubjectRef(
            kind = PresentationSubjectKind.WEAPON,
            entityId = weaponDef.id,
            displayName = weaponDef.name,
            accentColor = weaponDef.accentColor,
            stageAnchorX = 0.76f,
            stageGroundY = 0.72f,
        )

        val envId = PresentationEnvironmentComposer.environmentIdForSubject(subject)
        val envDirective = PresentationEnvironmentDirective(
            environmentId = envId,
            lightingTint = accent,
            lightingIntensity = 0.48f,
        )

        val scenes = listOf(
            // Scene A: Signature Entrance
            PresentationSceneBeat(
                id = "l3_${rangerId}_entrance",
                kicker = kickerOverride ?: if (suitDef != null) "APPROVED SUIT UNLOCKED" else "NEW RANGER UNLOCKED",
                title = displayName,
                speakerName = displayName,
                speakerRole = teamTitle,
                captionNarration = "ENTRANCE — GRID SIGNAL LOCKED",
                durationMs = 1750L,
                autoAdvance = true,
                accentColor = accent,
                primarySubject = subject,
                preferredAnimStateKey = HdRangerAnimState.ENTRANCE.stateKey,
                camera = PresentationCameraSpec(startZoom = 1.14f, endZoom = 1.02f, startPanX = -0.04f, endPanX = 0f),
                environment = envDirective,
                vfxBeats = listOf(
                    PresentationVfxBeat(
                        cueType = HdVfxCueType.RANGER_GRID_SPARK,
                        startFraction = 0.1f,
                        endFraction = 0.85f,
                        primaryColor = accent,
                        accentColor = MorphinGold,
                    ),
                ),
            ),
            // Scene B: Roll Call
            PresentationSceneBeat(
                id = "l3_${rangerId}_roll_call",
                kicker = teamTitle.uppercase(),
                title = displayName,
                speakerName = displayName,
                speakerRole = rangerDef?.role ?: "RANGER",
                captionNarration = "ROLL CALL — READY FOR DEPLOYMENT",
                durationMs = 1900L,
                autoAdvance = true,
                accentColor = accent,
                primarySubject = subject,
                preferredAnimStateKey = HdRangerAnimState.ROLL_CALL.stateKey,
                camera = PresentationCameraSpec(startZoom = 1.0f, endZoom = 1.08f),
                environment = envDirective,
                vfxBeats = listOf(
                    PresentationVfxBeat(
                        cueType = HdVfxCueType.RANGER_RESONANCE_SURGE,
                        startFraction = 0.2f,
                        endFraction = 0.9f,
                        primaryColor = accent,
                        accentColor = Color.White,
                    ),
                ),
            ),
            // Scene C: Signature Combat & Weapon Showcase
            PresentationSceneBeat(
                id = "l3_${rangerId}_signature",
                kicker = weaponDef.name.uppercase(),
                title = displayName,
                speakerName = displayName,
                speakerRole = weaponDef.name,
                captionNarration = "SIGNATURE WEAPON: ${weaponDef.name.uppercase()}",
                durationMs = 1850L,
                autoAdvance = true,
                accentColor = accent,
                primarySubject = subject,
                secondarySubject = weaponSubject,
                preferredAnimStateKey = HdRangerAnimState.UNIQUE_ABILITY.stateKey,
                camera = PresentationCameraSpec(startZoom = 1.04f, endZoom = 1.10f, shakeIntensity = 0.35f),
                environment = envDirective,
                vfxBeats = listOf(
                    PresentationVfxBeat(
                        cueType = HdVfxCueType.RANGER_WEAPON_SLASH,
                        startFraction = 0.25f,
                        endFraction = 0.85f,
                        primaryColor = accent,
                        accentColor = MorphinGold,
                        intensity = 0.95f,
                    ),
                ),
            ),
            // Scene D: Heroic Final Reveal
            PresentationSceneBeat(
                id = "l3_${rangerId}_finale",
                kicker = if (suitDef != null) "SUIT FORM UNLOCKED" else "RANGER JOINED THE ROSTER",
                title = displayName,
                speakerName = displayName,
                speakerRole = teamTitle,
                dialogue = rangerDef?.let { "${it.name} (${it.season.label}) is ready to deploy into combat." }
                    ?: "$displayName is now ready for deployment.",
                durationMs = 2600L,
                autoAdvance = false,
                accentColor = accent,
                primarySubject = subject,
                preferredAnimStateKey = HdRangerAnimState.VICTORY.stateKey,
                camera = PresentationCameraSpec(startZoom = 1.02f, endZoom = 1.06f),
                environment = envDirective,
                vfxBeats = listOf(
                    PresentationVfxBeat(
                        cueType = HdVfxCueType.RANGER_VICTORY_SHINE,
                        startFraction = 0.1f,
                        endFraction = 0.95f,
                        primaryColor = accent,
                        accentColor = MorphinGold,
                    ),
                ),
            ),
        )

        return PresentationEvent(
            id = "unlock_ranger_${rangerId}_${suitFormId.orEmpty()}_${System.nanoTime()}",
            eventKey = "unlock_ranger_${rangerId}_${suitFormId.orEmpty()}",
            level = PresentationLevel.LEVEL_3_SIGNATURE_CINEMATIC,
            category = if (suitDef != null) PresentationCategory.ALTERNATE_SUIT_UNLOCK else PresentationCategory.RANGER_UNLOCK,
            kicker = if (suitDef != null) "SUIT FORM UNLOCKED" else "RANGER UNLOCKED",
            title = displayName,
            body = "$displayName has joined your roster.",
            accentColor = accent,
            buttonLabel = "RECRUIT",
            skippable = true,
            persistCompletionKey = "seen_unlock_ranger_${rangerId}_${suitFormId.orEmpty()}",
            allowReplayIfSeen = true,
            primarySubject = subject,
            environment = envDirective,
            scenes = scenes,
            onComplete = onComplete,
        )
    }

    /**
     * LEVEL 3 — Signature Cinematic Reveal for Zords & Megazords (supports both animated Zord
     * packages and static approved Zord artwork with dramatic mechanical camera zoom & lighting).
     */
    fun forZordUnlock(
        zordId: String,
        formId: String = "",
        onComplete: (() -> Unit)? = null,
    ): PresentationEvent {
        val zordDef = GameCatalog.getZord(zordId)
        val accent = zordDef?.color ?: CyberCyan
        val displayName = zordDef?.name ?: zordId
        val subject = PresentationSubjectRef(
            kind = PresentationSubjectKind.ZORD,
            entityId = zordId,
            displayName = displayName,
            zordFormId = formId,
            accentColor = accent,
        )
        val envDirective = PresentationEnvironmentDirective(
            environmentId = PresentationEnvironmentComposer.environmentIdForSubject(subject),
            lightingTint = accent,
            lightingIntensity = 0.50f,
        )
        val scenes = listOf(
            PresentationSceneBeat(
                id = "l3_zord_${zordId}_deploy",
                kicker = "ZORD HANGAR ACTIVATION",
                title = displayName,
                speakerName = displayName,
                speakerRole = zordDef?.role ?: "ZORD",
                captionNarration = "COLOSSAL SIGNATURE DETECTED",
                durationMs = 1900L,
                autoAdvance = true,
                accentColor = accent,
                primarySubject = subject,
                preferredAnimStateKey = HdZordAnimState.MOVEMENT_WALK.stateKey,
                camera = PresentationCameraSpec(startZoom = 0.94f, endZoom = 1.06f, shakeIntensity = 0.45f),
                environment = envDirective,
                vfxBeats = listOf(
                    PresentationVfxBeat(
                        cueType = HdVfxCueType.ZORD_ENERGY_PULSE,
                        startFraction = 0.15f,
                        endFraction = 0.90f,
                        primaryColor = accent,
                        accentColor = MorphinGold,
                    ),
                ),
            ),
            PresentationSceneBeat(
                id = "l3_zord_${zordId}_stance",
                kicker = "ZORD UNLOCKED",
                title = displayName,
                speakerName = displayName,
                speakerRole = zordDef?.season?.label ?: "ZORD HANGAR",
                dialogue = "$displayName is online and ready to deploy from the Zord Hangar.",
                durationMs = 2400L,
                autoAdvance = false,
                accentColor = accent,
                primarySubject = subject,
                preferredAnimStateKey = HdZordAnimState.VICTORY.stateKey,
                camera = PresentationCameraSpec(startZoom = 1.02f, endZoom = 1.07f),
                environment = envDirective,
                vfxBeats = listOf(
                    PresentationVfxBeat(
                        cueType = HdVfxCueType.ZORD_ATTACK_FLASH,
                        startFraction = 0.15f,
                        endFraction = 0.85f,
                        primaryColor = accent,
                        accentColor = MorphinGold,
                    ),
                ),
            ),
        )
        return PresentationEvent(
            id = "unlock_zord_${zordId}_${System.nanoTime()}",
            eventKey = "unlock_zord_$zordId",
            level = PresentationLevel.LEVEL_3_SIGNATURE_CINEMATIC,
            category = PresentationCategory.ZORD_UNLOCK,
            kicker = "ZORD UNLOCKED",
            title = displayName,
            body = "$displayName is ready in the Zord Hangar.",
            accentColor = accent,
            buttonLabel = "ONLINE",
            skippable = true,
            persistCompletionKey = "seen_unlock_zord_$zordId",
            allowReplayIfSeen = true,
            primarySubject = subject,
            environment = envDirective,
            scenes = scenes,
            onComplete = onComplete,
        )
    }

    /**
     * LEVEL 3 — Signature Cinematic Reveal for Signature Weapons forged or unlocked.
     */
    fun forWeaponUnlock(
        rangerId: String,
        weaponName: String? = null,
        rankLabel: String = "FORGED",
        onComplete: (() -> Unit)? = null,
    ): PresentationEvent {
        val weaponSpec = SignatureWeaponCatalog.weaponFor(rangerId)
        val rangerDef = GameCatalog.getRanger(rangerId)
        val resolvedName = weaponName ?: weaponSpec.name
        val accent = weaponSpec.accentColor
        val weaponSubject = PresentationSubjectRef(
            kind = PresentationSubjectKind.WEAPON,
            entityId = weaponSpec.id,
            displayName = resolvedName,
            accentColor = accent,
            stageAnchorX = 0.50f,
            stageGroundY = 0.68f,
        )
        val wielderSubject = rangerDef?.let {
            PresentationSubjectRef(
                kind = PresentationSubjectKind.RANGER,
                entityId = it.id,
                displayName = it.name,
                accentColor = it.color,
                stageAnchorX = 0.28f,
                stageGroundY = 0.84f,
                preferredAnimStateKey = HdRangerAnimState.WEAPON_ATTACK.stateKey,
            )
        }
        val envDirective = PresentationEnvironmentDirective(
            environmentId = wielderSubject?.let { PresentationEnvironmentComposer.environmentIdForSubject(it) },
            lightingTint = accent,
            lightingIntensity = 0.45f,
        )
        return PresentationEvent(
            id = "unlock_weapon_${rangerId}_${rankLabel}_${System.nanoTime()}",
            eventKey = "unlock_weapon_${rangerId}_$rankLabel",
            level = PresentationLevel.LEVEL_3_SIGNATURE_CINEMATIC,
            category = PresentationCategory.WEAPON_UNLOCK,
            kicker = "SIGNATURE WEAPON • $rankLabel",
            title = resolvedName,
            body = rangerDef?.let { "${it.name}'s signature arsenal empowered in the Morphin Forge." }
                ?: "$resolvedName empowered in the Morphin Forge.",
            accentColor = accent,
            buttonLabel = "EQUIPPED",
            skippable = true,
            primarySubject = weaponSubject,
            environment = envDirective,
            scenes = listOf(
                PresentationSceneBeat(
                    id = "l3_weapon_${rangerId}_reveal",
                    kicker = "SIGNATURE WEAPON • $rankLabel",
                    title = resolvedName,
                    speakerName = resolvedName,
                    speakerRole = rangerDef?.name ?: "MORPHIN FORGE",
                    dialogue = rangerDef?.let { "${it.name}'s signature arsenal resonates with Grid energy." }
                        ?: "$resolvedName resonates with Grid energy.",
                    durationMs = 2400L,
                    autoAdvance = false,
                    accentColor = accent,
                    primarySubject = weaponSubject,
                    secondarySubject = wielderSubject,
                    camera = PresentationCameraSpec(startZoom = 0.96f, endZoom = 1.08f),
                    environment = envDirective,
                    vfxBeats = listOf(
                        PresentationVfxBeat(
                            cueType = HdVfxCueType.RANGER_WEAPON_SLASH,
                            startFraction = 0.15f,
                            endFraction = 0.90f,
                            primaryColor = accent,
                            accentColor = MorphinGold,
                        ),
                    ),
                ),
            ),
            onComplete = onComplete,
        )
    }

    /**
     * Adapts an existing [LivingGraphicNovelPresentation] from Machine Moon Base (Levels 1–4)
     * into a rich [PresentationEvent] backed by shared Machine Moon Base physical machinery and
     * registered boss/enemy animation packages!
     */
    fun fromMachineMoonBasePresentation(
        legacy: LivingGraphicNovelPresentation,
        floorIndex: Int,
        onDismiss: (() -> Unit)? = null,
    ): PresentationEvent {
        val level = PresentationLevel.fromLegacyTier(legacy.tier)
        val bossEntityId = resolveMmbBossEntityId(legacy.id, floorIndex)
        val isGiant = "giant" in legacy.id.lowercase() || ("king_mondo_defeat" in legacy.id.lowercase())
        val subject = bossEntityId?.let {
            PresentationSubjectRef(
                kind = PresentationSubjectKind.VILLAIN_OR_BOSS,
                entityId = it,
                displayName = legacy.title,
                isGiant = isGiant,
                accentColor = legacy.accentColor,
                preferredAnimStateKey = if ("defeat" in legacy.id.lowercase() || "victory" in legacy.id.lowercase()) {
                    HdEnemyAnimState.DEFEAT.stateKey
                } else {
                    HdEnemyAnimState.INTRO_TAUNT.stateKey
                },
            )
        }
        val showZeoGlow = "zeo" in legacy.id.lowercase() || "pedestal" in legacy.id.lowercase()
        val envDirective = PresentationEnvironmentDirective(
            machineMoonBaseFloor = floorIndex.coerceIn(1, 6),
            animateMonitors = true,
            animateConduits = true,
            animateSteamAndSparks = true,
            animateReactorGlow = true,
            showGoldZeoCrestGlow = showZeoGlow,
            lightingTint = legacy.accentColor,
            lightingIntensity = if (level == PresentationLevel.LEVEL_4_GRAPHIC_NOVEL_SEQUENCE) 0.55f else 0.38f,
        )

        val category = when {
            "boss_intro" in legacy.id -> PresentationCategory.BOSS_INTRODUCTION
            "victory" in legacy.id || "defeat" in legacy.id -> PresentationCategory.STORY_EVENT
            "secret" in legacy.id -> PresentationCategory.NOTIFICATION
            else -> PresentationCategory.DUNGEON_EVENT
        }

        val scenes = if (level == PresentationLevel.LEVEL_4_GRAPHIC_NOVEL_SEQUENCE && "boss_intro" in legacy.id) {
            listOf(
                PresentationSceneBeat(
                    id = "${legacy.id}_env_lock",
                    kicker = legacy.kicker,
                    title = legacy.title,
                    captionNarration = "SECTOR 0${floorIndex.coerceIn(1, 6)} BLAST DOORS SEALING",
                    durationMs = 1350L,
                    autoAdvance = true,
                    accentColor = legacy.accentColor,
                    primarySubject = subject,
                    preferredAnimStateKey = HdEnemyAnimState.TELEGRAPH_CHARGE.stateKey,
                    camera = PresentationCameraSpec(startZoom = 0.96f, endZoom = 1.05f, shakeIntensity = 0.30f),
                    environment = envDirective,
                    vfxBeats = listOf(
                        PresentationVfxBeat(
                            cueType = HdVfxCueType.BOSS_PHASE_SURGE,
                            startFraction = 0.15f,
                            endFraction = 0.90f,
                            primaryColor = legacy.accentColor,
                            accentColor = MorphinGold,
                        ),
                    ),
                ),
                PresentationSceneBeat(
                    id = "${legacy.id}_confrontation",
                    kicker = legacy.kicker,
                    title = legacy.title,
                    speakerName = legacy.title,
                    speakerRole = "MACHINE EMPIRE COMMAND",
                    dialogue = legacy.body,
                    durationMs = 3000L,
                    autoAdvance = false,
                    accentColor = legacy.accentColor,
                    primarySubject = subject,
                    preferredAnimStateKey = HdEnemyAnimState.INTRO_TAUNT.stateKey,
                    camera = PresentationCameraSpec(startZoom = 1.04f, endZoom = 1.10f),
                    environment = envDirective,
                    vfxBeats = listOf(
                        PresentationVfxBeat(
                            cueType = if (floorIndex >= 6) HdVfxCueType.MONDO_EAR_SPARKS else HdVfxCueType.ENEMY_TELEGRAPH_LOCK,
                            startFraction = 0.10f,
                            endFraction = 0.90f,
                            primaryColor = legacy.accentColor,
                            accentColor = MorphinGold,
                        ),
                    ),
                ),
            )
        } else {
            listOf(
                PresentationSceneBeat(
                    id = "${legacy.id}_main",
                    kicker = legacy.kicker,
                    title = legacy.title,
                    speakerName = legacy.title,
                    dialogue = legacy.body,
                    durationMs = 2600L,
                    autoAdvance = false,
                    accentColor = legacy.accentColor,
                    primarySubject = subject,
                    environment = envDirective,
                ),
            )
        }

        return PresentationEvent(
            id = legacy.id,
            eventKey = legacy.id,
            level = level,
            category = category,
            kicker = legacy.kicker,
            title = legacy.title,
            body = legacy.body,
            accentColor = legacy.accentColor,
            buttonLabel = legacy.buttonLabel,
            skippable = level != PresentationLevel.LEVEL_1_COMPACT,
            autoDismissMs = if (level == PresentationLevel.LEVEL_1_COMPACT) 3600L else null,
            persistCompletionKey = legacy.id,
            allowReplayIfSeen = false,
            primarySubject = subject,
            environment = envDirective,
            scenes = scenes,
            onDismiss = onDismiss,
        )
    }

    /**
     * LEVEL 1 / LEVEL 2 / LEVEL 3 — Smart classifier adapting an authoritative
     * [RewardNotificationEvent] into the appropriate presentation level without altering
     * or duplicating any reward values.
     */
    fun fromRewardNotification(event: RewardNotificationEvent): PresentationEvent {
        val lowerTitle = event.title.lowercase()
        val lowerSub = event.subtitle.lowercase()

        // Major Ranger or Suit Unlock -> Level 3 Signature Cinematic Reveal
        val rangerUnlockItem = event.items.firstOrNull {
            it.kind == RewardCardVisualKind.RANGER &&
                (it.quantityText.equals("UNLOCKED", ignoreCase = true) ||
                    it.quantityText.equals("SUIT", ignoreCase = true) ||
                    "morphed & unlocked" in lowerSub)
        }
        if (!event.isError && rangerUnlockItem != null && rangerUnlockItem.entityId.isNotBlank()) {
            val suitId = if (rangerUnlockItem.quantityText.equals("SUIT", ignoreCase = true)) {
                BattlePassCatalog.suitsForRanger(rangerUnlockItem.entityId)
                    .firstOrNull { it.name.equals(rangerUnlockItem.label, ignoreCase = true) }?.id
            } else {
                null
            }
            return forRangerUnlock(
                rangerId = rangerUnlockItem.entityId,
                suitFormId = suitId,
            ).copy(
                eventKey = "reward_evt_${event.id}",
                rewardItems = event.items,
            )
        }

        // Routine error / notice / single minor banner -> Level 1 Compact Presentation
        val isSubstantialReveal = !event.isError && (
            event.items.size >= 2 ||
                "milestone" in lowerTitle ||
                "achievement" in lowerTitle ||
                "mission" in lowerTitle ||
                "mastery" in lowerTitle ||
                "reward claimed" in lowerTitle ||
                "level up" in lowerTitle
            )

        if (!isSubstantialReveal) {
            return PresentationEvent(
                id = "l1_notice_${event.id}",
                eventKey = "l1_${event.title}_${event.subtitle}",
                level = PresentationLevel.LEVEL_1_COMPACT,
                category = PresentationCategory.NOTIFICATION,
                kicker = if (event.isError) "COMMAND NOTICE" else event.title,
                title = event.title,
                body = event.subtitle,
                accentColor = if (event.isError) RangerCrimson else MorphinGold,
                buttonLabel = "OK",
                skippable = true,
                autoDismissMs = event.durationMs.coerceIn(2200L, 4200L),
                isErrorNotice = event.isError,
                rewardItems = event.items,
            )
        }

        // Level 2 — Animated Graphic Reveal for rewards, milestones, achievements, and mission completions
        val leadRanger = event.items.firstOrNull { it.kind == RewardCardVisualKind.RANGER && it.entityId.isNotBlank() }
        val leadZord = event.items.firstOrNull { it.kind == RewardCardVisualKind.ZORD && it.entityId.isNotBlank() }
        val leadWeapon = event.items.firstOrNull { it.kind == RewardCardVisualKind.WEAPON && it.entityId.isNotBlank() }
        val primarySubject = when {
            leadRanger != null -> PresentationSubjectRef(
                kind = PresentationSubjectKind.RANGER,
                entityId = leadRanger.entityId,
                displayName = leadRanger.label,
                accentColor = leadRanger.accentColor,
                preferredAnimStateKey = HdRangerAnimState.VICTORY.stateKey,
            )
            leadZord != null -> PresentationSubjectRef(
                kind = PresentationSubjectKind.ZORD,
                entityId = leadZord.entityId,
                displayName = leadZord.label,
                accentColor = leadZord.accentColor,
                preferredAnimStateKey = HdZordAnimState.VICTORY.stateKey,
            )
            leadWeapon != null -> PresentationSubjectRef(
                kind = PresentationSubjectKind.WEAPON,
                entityId = leadWeapon.entityId,
                displayName = leadWeapon.label,
                accentColor = leadWeapon.accentColor,
            )
            else -> null
        }

        val category = when {
            "milestone" in lowerTitle || "mastery" in lowerTitle -> PresentationCategory.MILESTONE
            "achievement" in lowerTitle -> PresentationCategory.ACHIEVEMENT
            "mission" in lowerTitle -> PresentationCategory.MISSION_COMPLETION
            else -> PresentationCategory.REWARD_GRANT
        }

        return PresentationEvent(
            id = "l2_reveal_${event.id}",
            eventKey = "l2_${event.title}_${event.subtitle}_${event.items.size}",
            level = PresentationLevel.LEVEL_2_ANIMATED_REVEAL,
            category = category,
            kicker = event.title,
            title = event.title,
            body = event.subtitle,
            accentColor = primarySubject?.accentColor ?: MorphinGold,
            buttonLabel = "COLLECT",
            skippable = true,
            primarySubject = primarySubject,
            environment = PresentationEnvironmentDirective(
                environmentId = primarySubject?.let { PresentationEnvironmentComposer.environmentIdForSubject(it) },
                lightingTint = primarySubject?.accentColor ?: MorphinGold,
            ),
            rewardItems = event.items,
        )
    }

    /**
     * LEVEL 2 — Dedicated Mission Completion animated graphic reveal using exact authoritative
     * mission title, star count, and reward items.
     */
    fun forMissionCompletion(
        missionId: String,
        missionTitle: String,
        starsEarned: Int,
        rewardItems: List<RewardToastItem>,
        leadRangerId: String? = null,
        onComplete: (() -> Unit)? = null,
    ): PresentationEvent {
        val subject = leadRangerId?.let { id ->
            val def = GameCatalog.getRanger(id)
            PresentationSubjectRef(
                kind = PresentationSubjectKind.RANGER,
                entityId = id,
                displayName = def?.name ?: id,
                accentColor = def?.color ?: MorphinGold,
                preferredAnimStateKey = HdRangerAnimState.VICTORY.stateKey,
            )
        }
        val starBadge = "★".repeat(starsEarned.coerceIn(1, 5))
        return PresentationEvent(
            id = "l2_mission_${missionId}_${System.nanoTime()}",
            eventKey = "l2_mission_${missionId}_$starsEarned",
            level = PresentationLevel.LEVEL_2_ANIMATED_REVEAL,
            category = PresentationCategory.MISSION_COMPLETION,
            kicker = "MISSION COMPLETE • $starBadge",
            title = missionTitle,
            body = "Sector secured and authoritative mission rewards recorded.",
            accentColor = DragonEmerald,
            buttonLabel = "CONTINUE",
            skippable = true,
            primarySubject = subject,
            environment = PresentationEnvironmentDirective(
                environmentId = PresentationEnvironmentComposer.environmentIdForCampaignContext(missionId = missionId),
                lightingTint = DragonEmerald,
            ),
            rewardItems = rewardItems,
            onComplete = onComplete,
        )
    }

    /**
     * LEVEL 2 — Single Authoritative Post-Battle / Mission Completion Graphic Novel Presentation.
     * Replaces legacy [com.example.combat.BattleResultOverlay] cleanly for all modes (Story, Acts,
     * Special Ops, Events, Battle Towers, Endless Arena, Grid Dungeons) with exact rewards and
     * Battle Tower floor progression controls, deduplicated strictly by [battleInstanceId].
     */
    fun forAuthoritativeBattleResult(
        summary: BattleResultSummary,
        battleInstanceId: String,
        leadRangerId: String? = null,
        canAdvanceTowerFloor: Boolean = false,
        isAdvancingTowerFloor: Boolean = false,
        towerAdvanceError: String? = null,
        onAdvanceTowerFloor: (() -> Unit)? = null,
        onContinue: () -> Unit,
        environmentId: String? = null,
        participatingRangerIds: List<String>? = null,
        survivedRangerIds: Set<String>? = null,
        equippedSuits: Map<String, String> = emptyMap(),
        equippedAlternateWeapons: Map<String, String> = emptyMap(),
        turnsTaken: Int = 0,
    ): PresentationEvent {
        val accent = if (summary.victory) DragonEmerald else RangerCrimson
        val victorySpec = if (summary.victory) summary.victoryPresentation else null

        // Merge equipped suits & alternate weapons from both explicit battle snapshot and VictoryPresentationSpec
        val mergedSuits: Map<String, String> = buildMap {
            victorySpec?.equippedSuits?.let { putAll(it) }
            putAll(equippedSuits)
        }
        val mergedAltWeapons: Map<String, String> = buildMap {
            victorySpec?.equippedAlternateWeapons?.let { putAll(it) }
            putAll(equippedAlternateWeapons)
        }

        // Strict participating Ranger identification: include every participating Ranger strictly ONCE,
        // never pull in non-participating roster Rangers, and never fabricate victory poses on defeat.
        val rawParticipatingIds: List<String> = when {
            !participatingRangerIds.isNullOrEmpty() -> participatingRangerIds
            !victorySpec?.participatingRangerIds.isNullOrEmpty() -> victorySpec.participatingRangerIds
            !leadRangerId.isNullOrBlank() -> listOf(leadRangerId)
            else -> emptyList()
        }
        val cleanParticipatingIds: List<String> = rawParticipatingIds
            .map { it.trim() }
            .filter {
                it.isNotBlank() &&
                    !it.startsWith("zord_", ignoreCase = true) &&
                    !it.startsWith("combo_", ignoreCase = true)
            }
            .distinct()

        // Authentic mission environment retention: prefer the actual battlefield environment ID,
        // then infer from tower / mode / operation / mission title.
        val resolvedEnvId = environmentId?.takeIf { it.isNotBlank() }
            ?: when (summary.towerId) {
                com.example.model.BattleTowerId.STANDARD ->
                    com.example.combat.battlefield.BattlefieldEnvironmentRegistry.TOWER_STANDARD_SPIRE.id
                com.example.model.BattleTowerId.ADVANCED ->
                    com.example.combat.battlefield.BattlefieldEnvironmentRegistry.TOWER_ADVANCED_ABYSS.id
                com.example.model.BattleTowerId.EXPERT_LORD_ZEDD ->
                    com.example.combat.battlefield.BattlefieldEnvironmentRegistry.TOWER_EXPERT_ZEDD_CITADEL.id
                null -> PresentationEnvironmentComposer.environmentIdForCampaignContext(
                    missionId = summary.specialOpsOperationId,
                    locationLabel = summary.title,
                )
                else -> com.example.combat.battlefield.BattlefieldEnvironmentRegistry.TOWER_STANDARD_SPIRE.id
            }
        val envDirective = PresentationEnvironmentDirective(
            environmentId = resolvedEnvId,
            lightingTint = accent,
            lightingIntensity = if (summary.victory) 0.42f else 0.24f,
        )
        val resolvedEnvDisplayName = PresentationEnvironmentComposer
            .resolveEnvironment(envDirective)
            .spec
            .displayName

        // Build per-Ranger victory & roll-call records ONLY for victories
        val participatingRecords: List<ParticipatingRangerVictoryRecord> = if (summary.victory) {
            val formationSlots = VictoryEnsembleLayoutSolver.computeLayout(
                teamSize = cleanParticipatingIds.size,
                patternName = victorySpec?.formationPattern?.name,
            )
            cleanParticipatingIds.mapIndexed { idx, rangerId ->
                val suitFormId = mergedSuits[rangerId]?.takeIf { it.isNotBlank() }
                val altWeaponId = mergedAltWeapons[rangerId]?.takeIf { it.isNotBlank() }
                val audit = PresentationAssetResolver.auditRangerVictoryAsset(
                    rangerId = rangerId,
                    suitFormId = suitFormId,
                    alternateWeaponId = altWeaponId,
                )
                val rangerDef = GameCatalog.getRangerOrStoryTemplate(audit.canonicalRangerId)
                val suitDef = suitFormId?.let { BattlePassCatalog.getSuitForm(it) }
                val slot = formationSlots.getOrNull(idx)
                val rangerAccent = rangerDef?.color ?: accent
                val poseTitle = buildIndividualVictoryPoseTitle(
                    rangerName = audit.displayName,
                    weaponName = audit.weaponDisplayName,
                    suitLabel = suitDef?.name,
                    hasVerifiedVictory = audit.hasVerifiedVictoryAnimation,
                )
                val subjectRef = PresentationSubjectRef(
                    kind = PresentationSubjectKind.RANGER,
                    entityId = audit.canonicalRangerId,
                    displayName = audit.displayName,
                    suitFormId = suitFormId,
                    alternateWeaponId = altWeaponId,
                    accentColor = rangerAccent,
                    stageAnchorX = slot?.anchorX ?: 0.50f,
                    stageGroundY = slot?.groundY ?: 0.87f,
                    facingLeft = slot?.facingLeft ?: false,
                    preferredAnimStateKey = HdRangerAnimState.VICTORY.stateKey,
                )
                ParticipatingRangerVictoryRecord(
                    rangerId = audit.canonicalRangerId,
                    displayName = audit.displayName,
                    seasonLabel = rangerDef?.season?.label.orEmpty(),
                    suitFormId = suitFormId,
                    suitLabel = suitDef?.name,
                    alternateWeaponId = altWeaponId,
                    weaponName = audit.weaponDisplayName,
                    weaponDrawableRes = audit.weaponDrawableRes,
                    accentColor = rangerAccent,
                    survived = survivedRangerIds?.let { it.isEmpty() || rangerId in it || audit.canonicalRangerId in it } ?: true,
                    hasVerifiedVictoryAsset = audit.hasVerifiedVictoryAnimation,
                    hasVerifiedRollCallAsset = audit.hasVerifiedRollCallAnimation,
                    victoryPoseTitle = poseTitle,
                    missingAssetNotice = audit.missingAssetReason,
                    subjectRef = subjectRef,
                )
            }
        } else {
            emptyList()
        }

        val leadSubject = if (summary.victory && participatingRecords.isNotEmpty()) {
            participatingRecords.first().subjectRef.copy(
                stageAnchorX = 0.50f,
                stageGroundY = 0.87f,
                facingLeft = false,
            )
        } else {
            val defeatLeadId = cleanParticipatingIds.firstOrNull() ?: leadRangerId
            defeatLeadId?.let { id ->
                val def = GameCatalog.getRangerOrStoryTemplate(id)
                PresentationSubjectRef(
                    kind = PresentationSubjectKind.RANGER,
                    entityId = id,
                    displayName = def?.name ?: id,
                    suitFormId = mergedSuits[id],
                    alternateWeaponId = mergedAltWeapons[id],
                    accentColor = def?.color ?: accent,
                    preferredAnimStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
                )
            }
        }

        val ensembleSlots = if (summary.victory && participatingRecords.isNotEmpty()) {
            VictoryEnsembleLayoutSolver.computeLayout(
                teamSize = participatingRecords.size,
                patternName = victorySpec?.formationPattern?.name,
            )
        } else {
            emptyList()
        }

        // Authoritative rewards strictly mirrored from BattleResultSummary — NEVER recalculated here
        val rewardItems = buildList {
            if (summary.coinsEarned > 0) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.POWER_COINS,
                        label = "Credits",
                        quantityText = "+${summary.coinsEarned}",
                        accentColor = MorphinGold,
                    ),
                )
            }
            if (summary.crystalsEarned > 0) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.MORPHIN_CRYSTALS,
                        label = "Crystals",
                        quantityText = "+${summary.crystalsEarned}",
                        accentColor = CyberCyan,
                    ),
                )
            }
            if (summary.keysEarned > 0) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.SUPPLY_KEYS,
                        label = "Keys",
                        quantityText = "+${summary.keysEarned}",
                        accentColor = MorphinGold,
                    ),
                )
            }
            if (summary.specOpsCrystalsEarned > 0L) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.SPEC_OPS_CRYSTALS,
                        label = "Spec Ops",
                        quantityText = "+${summary.specOpsCrystalsEarned}",
                        accentColor = ShadowViolet,
                    ),
                )
            }
            if (summary.coresEarned > 0) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.UPGRADE_CORES,
                        label = "Cores",
                        quantityText = "+${summary.coresEarned}",
                        accentColor = CyberCyan,
                    ),
                )
            }
            if (summary.alloysEarned > 0) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.ZORD_ALLOYS,
                        label = "Alloys",
                        quantityText = "+${summary.alloysEarned}",
                        accentColor = MorphinGold,
                    ),
                )
            }
            if (summary.materialXEarned > 0) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.ZORD_MATERIAL,
                        label = "Mat X",
                        quantityText = "+${summary.materialXEarned}",
                        materialCode = "MX",
                        accentColor = CyberCyan,
                    ),
                )
            }
            if (summary.materialYEarned > 0) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.ZORD_MATERIAL,
                        label = "Mat Y",
                        quantityText = "+${summary.materialYEarned}",
                        materialCode = "MY",
                        accentColor = MorphinGold,
                    ),
                )
            }
            if (summary.materialZEarned > 0) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.ZORD_MATERIAL,
                        label = "Mat Z",
                        quantityText = "+${summary.materialZEarned}",
                        materialCode = "MZ",
                        accentColor = ShadowViolet,
                    ),
                )
            }
            if (summary.gridCredsEarned > 0) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.GRID_CREDS,
                        label = "Grid Creds",
                        quantityText = "+${summary.gridCredsEarned}",
                        materialCode = "GC",
                        accentColor = DragonEmerald,
                    ),
                )
            }
            if (summary.playerXpEarned > 0) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.PASS_XP,
                        label = "Cmd XP",
                        quantityText = "+${summary.playerXpEarned}",
                        materialCode = "XP",
                        accentColor = DragonEmerald,
                    ),
                )
            }
            if (summary.passXpEarned > 0) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.PASS_XP,
                        label = "Pass XP",
                        quantityText = "+${summary.passXpEarned}",
                        materialCode = "BP",
                        accentColor = MorphinGold,
                    ),
                )
            }
            if (!summary.shardTargetName.isNullOrBlank() && summary.shardAmount > 0) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.INFO,
                        label = summary.shardTargetName,
                        quantityText = "+${summary.shardAmount} Shards",
                        materialCode = "SH",
                        accentColor = CyberCyan,
                    ),
                )
            }
            if (!summary.secondaryShardTargetName.isNullOrBlank() && summary.secondaryShardAmount > 0) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.INFO,
                        label = summary.secondaryShardTargetName,
                        quantityText = "+${summary.secondaryShardAmount} Shards",
                        materialCode = "SH",
                        accentColor = MorphinGold,
                    ),
                )
            }
            if (!summary.gemRewardText.isNullOrBlank()) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.COLOR_CRYSTAL,
                        label = "Color Crystal",
                        quantityText = summary.gemRewardText,
                        materialCode = "CC",
                        accentColor = ShadowViolet,
                    ),
                )
            }
            summary.droppedWeaponIds.forEach { wId ->
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.WEAPON,
                        entityId = wId,
                        label = "Machine Wpn",
                        quantityText = "NEW",
                        materialCode = "WP",
                        accentColor = MorphinGold,
                    ),
                )
            }
            if (!summary.unlockedCosmeticLabel.isNullOrBlank()) {
                add(
                    RewardToastItem(
                        kind = RewardCardVisualKind.COSMETIC,
                        label = summary.unlockedCosmeticLabel,
                        quantityText = "UNLOCKED",
                        materialCode = "CS",
                        accentColor = MorphinGold,
                    ),
                )
            }
        }

        val extraLines = buildList {
            if (summary.completedTowerFloor > 0 && summary.maxTowerFloor > 0) {
                val towerTitle = summary.towerId?.title ?: "Battle Tower"
                add("$towerTitle • Floor ${summary.completedTowerFloor}/${summary.maxTowerFloor}")
            }
            if (summary.endlessWavesCleared > 0) {
                add("Endless Arena • ${summary.endlessWavesCleared} Waves Cleared")
            }
            if (summary.newlyDiscoveredWeaknesses.isNotEmpty()) {
                add("Codex Updated: ${summary.newlyDiscoveredWeaknesses.size} New Weakness Intel")
            }
            if (summary.isNewRecord) {
                add("NEW PERSONAL BEST RECORD!")
            }
        }

        val kicker = if (summary.victory) {
            if (summary.starsEarned > 0) {
                "MISSION VICTORY • ${"★".repeat(summary.starsEarned.coerceIn(1, 5))}"
            } else {
                "MISSION VICTORY"
            }
        } else {
            "SQUAD REGROUPING • DEFEAT"
        }

        val isSolo = summary.victory && participatingRecords.size == 1
        val formationLabel = when {
            !summary.victory -> ""
            !victorySpec?.formationLabel.isNullOrBlank() -> victorySpec.formationLabel
            participatingRecords.size == 1 -> "SOLO HERO SPOTLIGHT"
            participatingRecords.size == 2 -> "DUO STRIKE FORMATION"
            participatingRecords.size == 3 -> "TRIAD V-FORMATION"
            participatingRecords.size >= 4 -> "${participatingRecords.size}-RANGER COMBINED ROLL CALL"
            else -> "MISSION VICTORY"
        }
        val difficultyBadge = when (victorySpec?.difficultyTier) {
            com.example.combat.VictoryDifficultyTier.SPECIAL_TEAM -> "TEAM SYNERGY"
            com.example.combat.VictoryDifficultyTier.BOSS -> "BOSS VICTORY"
            com.example.combat.VictoryDifficultyTier.ELITE -> "ELITE CLEAR"
            com.example.combat.VictoryDifficultyTier.NORMAL -> if (summary.victory) "MISSION CLEAR" else ""
            null -> if (summary.victory && summary.bossesDefeatedCount > 0) "BOSS VICTORY" else ""
        }
        val newlyUnlockedRangerName = summary.newlyUnlockedRangerId
            ?.takeIf { it.isNotBlank() }
            ?.let { id -> GameCatalog.getRangerOrStoryTemplate(id)?.name ?: id }

        val perf = summary.performanceBreakdown
        val safeBattleId = battleInstanceId.ifBlank { "battle_${System.nanoTime()}" }
        val resolvedTitle = summary.title.ifBlank { if (summary.victory) "Mission Complete" else "Mission Failed" }
        val resolvedBody = summary.subtitle.ifBlank {
            if (summary.victory) "Sector secured and authoritative mission rewards recorded."
            else "Regroup at Command HQ, reinforce your squad, and deploy again."
        }

        val missionSceneBeat = PresentationSceneBeat(
            id = "l2_battle_result_${safeBattleId}_scene_0",
            kicker = kicker,
            title = resolvedTitle,
            dialogue = resolvedBody,
            locationLabel = resolvedEnvDisplayName,
            accentColor = accent,
            primarySubject = leadSubject,
            ensembleSubjects = if (summary.victory) participatingRecords.map { it.subjectRef } else emptyList(),
            ensembleScaleMultipliers = ensembleSlots.map { it.scaleMultiplier },
            ensemblePhaseOffsetsMs = ensembleSlots.map { it.phaseOffsetMs },
            preferredAnimStateKey = if (summary.victory) HdRangerAnimState.VICTORY.stateKey else HdRangerAnimState.STANDARD_IDLE.stateKey,
            environment = envDirective,
            camera = if (summary.victory) {
                PresentationCameraSpec(startZoom = 1.0f, endZoom = 1.04f, dramaticLetterbox = 0.04f)
            } else {
                PresentationCameraSpec(startZoom = 1.0f, endZoom = 1.0f, dramaticLetterbox = 0.05f)
            },
            vfxBeats = if (summary.victory) {
                listOf(
                    PresentationVfxBeat(
                        cueType = HdVfxCueType.RANGER_VICTORY_SHINE,
                        startFraction = 0.05f,
                        endFraction = 0.85f,
                        primaryColor = MorphinGold,
                        accentColor = accent,
                        intensity = 0.65f,
                    ),
                )
            } else {
                emptyList()
            },
            durationMs = 2800L,
            autoAdvance = false,
        )

        return PresentationEvent(
            id = "l2_battle_result_$safeBattleId",
            eventKey = "l2_battle_result_$safeBattleId",
            level = PresentationLevel.LEVEL_2_ANIMATED_REVEAL,
            category = PresentationCategory.MISSION_COMPLETION,
            priority = PresentationLevel.LEVEL_2_ANIMATED_REVEAL.defaultPriority + 50,
            kicker = kicker,
            title = resolvedTitle,
            body = resolvedBody,
            accentColor = accent,
            buttonLabel = if (summary.victory) "CONTINUE" else "RETURN TO BASE",
            skippable = true,
            primarySubject = leadSubject,
            environment = envDirective,
            scenes = listOf(missionSceneBeat),
            rewardItems = rewardItems,
            missionResult = MissionResultPresentationData(
                battleInstanceId = safeBattleId,
                victory = summary.victory,
                starsEarned = summary.starsEarned,
                starCriteriaText = summary.starCriteriaText,
                modeLabel = summary.mode.name.replace('_', ' '),
                extraLines = extraLines,
                canAdvanceTowerFloor = canAdvanceTowerFloor,
                isAdvancingTowerFloor = isAdvancingTowerFloor,
                towerAdvanceError = towerAdvanceError,
                onAdvanceTowerFloor = onAdvanceTowerFloor,
                isSoloMission = isSolo,
                participatingRangers = participatingRecords,
                formationLabel = formationLabel,
                specialTeamTitle = victorySpec?.specialTeamTitle,
                difficultyBadge = difficultyBadge,
                environmentDisplayName = resolvedEnvDisplayName,
                performanceScore = perf?.totalScore ?: 0,
                maxPerformanceScore = perf?.maxScore ?: 1000,
                previousBestStars = summary.previousBestStars,
                pointsToNextStar = perf?.pointsToNextStar ?: 0,
                isNewRecord = summary.isNewRecord,
                turnsTaken = turnsTaken,
                unitedAttacksUsed = summary.unitedAttacksUsed,
                specialAttacksUsed = summary.specialAttacksUsed,
                statusAppliedCount = summary.statusAppliedCount,
                supportMovesUsed = summary.supportMovesUsed,
                hadActiveSynergy = summary.hadActiveSynergy,
                usedZordPhase = summary.usedZordPhase,
                bossesDefeatedCount = summary.bossesDefeatedCount,
                raidDamageDealt = summary.raidDamageDealt,
                ratingDelta = summary.ratingDelta,
                newlyUnlockedRangerName = newlyUnlockedRangerName,
                actFinaleCompleted = summary.actFinaleCompleted,
                missingVictoryAssetRangerIds = participatingRecords
                    .filter { !it.hasVerifiedVictoryAsset }
                    .map { it.rangerId },
            ),
            onComplete = onContinue,
            onDismiss = onContinue,
        )
    }

    private fun buildIndividualVictoryPoseTitle(
        rangerName: String,
        weaponName: String?,
        suitLabel: String?,
        hasVerifiedVictory: Boolean,
    ): String = when {
        !hasVerifiedVictory -> "$rangerName • Approved Suit Fallback"
        !suitLabel.isNullOrBlank() && !weaponName.isNullOrBlank() -> "$suitLabel • $weaponName Salute"
        !weaponName.isNullOrBlank() -> "$weaponName Victory Pose"
        !suitLabel.isNullOrBlank() -> "$suitLabel Victory Stance"
        else -> "$rangerName Victory Stance"
    }

    private fun resolveMmbBossEntityId(presentationId: String, floorIndex: Int): String? {
        val lower = presentationId.lowercase()
        if ("secret" in lower || "pedestal" in lower || "aura" in lower) return null
        if ("mondo" in lower) return if ("defeat" in lower) "giant_king_mondo" else "king_mondo"
        if ("miniboss" in lower) {
            return when {
                "necromancer" in lower -> "necromancer_cog_soldier"
                "golden" in lower -> "golden_cog_soldier"
                "giant" in lower -> "giant_cog_soldier"
                "royal" in lower || "guard" in lower -> "royal_machine_guard"
                else -> "basic_cog"
            }
        }
        return when (floorIndex) {
            1 -> "klank_orbus"
            2 -> "prince_sprocket"
            3 -> "princess_archerina"
            4 -> "prince_gasket"
            5 -> "queen_machina"
            6 -> "king_mondo"
            else -> null
        }
    }

    /**
     * Resolves a steady scene-level dialogue dock placement (`TOP` vs `BOTTOM`) tailored to each
     * scene's visual focal zone so dialogue never covers key subjects and never jumps awkwardly
     * between consecutive panels of the same scene.
     */
    internal fun resolveSceneDialoguePlacement(
        scene: ComicSceneDef,
        baseEnvId: String,
    ): PresentationDialoguePlacement {
        // Scenes with dramatic overhead sky/portal/starlight focal action dock dialogue at BOTTOM
        // while framing subjects cleanly in the unobstructed upper-middle stage band.
        if (scene.id == "scene_act2_m7_intro" || scene.panels.any { it.highlightGridPortal }) {
            return PresentationDialoguePlacement.BOTTOM
        }
        // Grounded interior refuge, command bridge, shuttle cabin, and fallen-mentor protection
        // scenes dock dialogue at TOP so the grounded characters & deck stay unobstructed below.
        if (scene.id == "scene_act1_m6_intro" ||
            baseEnvId == PresentationEnvironmentComposer.CUTSCENE_RESISTANCE_WAREHOUSE.id ||
            baseEnvId == com.example.combat.battlefield.BattlefieldEnvironmentRegistry.ACT3_ASTRO_MEGASHIP_INTERIOR.id ||
            baseEnvId == com.example.combat.battlefield.BattlefieldEnvironmentRegistry.ACT3_CIVILIAN_SHUTTLE_INTERIOR.id
        ) {
            return PresentationDialoguePlacement.TOP
        }
        return PresentationDialoguePlacement.BOTTOM
    }

    private fun resolveCampaignPanelEnvironmentId(
        scene: ComicSceneDef,
        missionId: String?,
        panel: ComicPanelDef,
        panelIndex: Int,
        baseEnvId: String,
    ): String {
        return when (scene.id) {
            // Act II Finale: Boarding on Launch Apron -> Cabin liftoff toward Terra Venture
            "scene_act2_m11_outro" -> when (panelIndex) {
                0 -> com.example.combat.battlefield.BattlefieldEnvironmentRegistry.ANGEL_GROVE_HIGHWAY.id
                1 -> com.example.combat.battlefield.BattlefieldEnvironmentRegistry.ACT3_CIVILIAN_SHUTTLE_INTERIOR.id
                else -> baseEnvId
            }
            // Act III Mission 3-1: Exterior ascent through clouds -> Cockpit radar alert -> Megaship cloud escort
            "scene_act3_m1_intro" -> when (panelIndex) {
                0 -> com.example.combat.battlefield.BattlefieldEnvironmentRegistry.ACT3_UPPER_ATMOSPHERE.id
                1 -> com.example.combat.battlefield.BattlefieldEnvironmentRegistry.ACT3_CIVILIAN_SHUTTLE_INTERIOR.id
                else -> com.example.combat.battlefield.BattlefieldEnvironmentRegistry.ACT3_UPPER_ATMOSPHERE.id
            }
            // Act III Mission 3-2: Exterior cloud deck -> Aboard rescue shuttle cabin
            "scene_act3_m2_intro" -> when (panelIndex) {
                1 -> com.example.combat.battlefield.BattlefieldEnvironmentRegistry.ACT3_CIVILIAN_SHUTTLE_INTERIOR.id
                else -> com.example.combat.battlefield.BattlefieldEnvironmentRegistry.ACT3_UPPER_ATMOSPHERE.id
            }
            // Act III Mission 3-6 outro explicitly takes place looking out the Civilian Rescue Shuttle viewport
            "scene_act3_m6_outro" ->
                com.example.combat.battlefield.BattlefieldEnvironmentRegistry.ACT3_CIVILIAN_SHUTTLE_INTERIOR.id
            else -> {
                // Only switch to shuttle interior from speakerRole when NOT depicting an exterior vehicle shot
                val roleLower = panel.speakerRole.lowercase()
                val isExteriorVehicleShot = panel.portraitKey in setOf(
                    "civilian_rescue_shuttle",
                    "zord_astro_megaship",
                    EarthPrimeCampaignCatalog.ASTRO_MEGAZORD_ID,
                    "zord_mega_winger",
                )
                if (!isExteriorVehicleShot && "aboard" in roleLower && "shuttle" in roleLower) {
                    com.example.combat.battlefield.BattlefieldEnvironmentRegistry.ACT3_CIVILIAN_SHUTTLE_INTERIOR.id
                } else {
                    baseEnvId
                }
            }
        }
    }

    private fun resolveCampaignPanelVfxBeats(panel: ComicPanelDef): List<PresentationVfxBeat> = buildList {
        if (panel.highlightGridPortal || panel.portraitKey == "grid_portal") {
            add(
                PresentationVfxBeat(
                    cueType = HdVfxCueType.RANGER_RESONANCE_SURGE,
                    startFraction = 0.06f,
                    endFraction = 0.94f,
                    primaryColor = if (panel.accentColor == MorphinGold) MorphinGold else ShadowViolet,
                    accentColor = CyberCyan,
                    intensity = 0.88f,
                ),
            )
        }
        if (panel.portraitKey == "explosion") {
            add(
                PresentationVfxBeat(
                    cueType = HdVfxCueType.ZORD_ATTACK_FLASH,
                    startFraction = 0.08f,
                    endFraction = 0.92f,
                    primaryColor = MorphinGold,
                    accentColor = RangerCrimson,
                    intensity = 0.92f,
                ),
            )
        }
        if (panel.portraitKey == "emp_surge") {
            add(
                PresentationVfxBeat(
                    cueType = HdVfxCueType.BOSS_PHASE_SURGE,
                    startFraction = 0.06f,
                    endFraction = 0.94f,
                    primaryColor = ShadowViolet,
                    accentColor = CyberCyan,
                    intensity = 0.95f,
                ),
            )
        }
    }

    private fun resolveCampaignPanelStaging(
        scene: ComicSceneDef,
        missionId: String?,
        panel: ComicPanelDef,
        panelIndex: Int,
    ): Pair<PresentationSubjectRef?, PresentationSubjectRef?> {
        val primaryBase = resolveCampaignPanelSubject(panel = panel, scene = scene, missionId = missionId)
        val secondaryBase = resolveCampaignPanelSecondarySubject(
            scene = scene,
            panel = panel,
            panelIndex = panelIndex,
        )
        return if (primaryBase != null && secondaryBase != null) {
            primaryBase.copy(stageAnchorX = 0.33f, facingLeft = false) to
                secondaryBase.copy(stageAnchorX = 0.69f, facingLeft = true)
        } else {
            primaryBase to secondaryBase
        }
    }

    private fun resolveCampaignPanelSecondarySubject(
        scene: ComicSceneDef,
        panel: ComicPanelDef,
        panelIndex: Int,
    ): PresentationSubjectRef? {
        fun rangerRef(id: String, name: String, accent: Color) = PresentationSubjectRef(
            kind = PresentationSubjectKind.RANGER,
            entityId = id,
            displayName = name,
            accentColor = accent,
            preferredAnimStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        )

        fun zordRef(id: String, name: String, accent: Color, formId: String = "") = PresentationSubjectRef(
            kind = PresentationSubjectKind.ZORD,
            entityId = id,
            displayName = name,
            zordFormId = formId,
            accentColor = accent,
            preferredAnimStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
        )

        return when (scene.id) {
            "scene_act1_m5_intro" -> when (panelIndex) {
                0 -> rangerRef(EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, "Dairanger Red", RangerCrimson)
                1 -> PresentationSubjectRef(PresentationSubjectKind.MENTOR_OR_NPC, "master_kaku", "Master Kaku", accentColor = MorphinGold)
                else -> null
            }
            "scene_act1_m5_outro" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.MENTOR_OR_NPC,
                entityId = "master_kaku_downed",
                displayName = "Master Kaku",
                accentColor = RangerCrimson,
            )
            "scene_act1_m6_intro" -> when (panelIndex) {
                0 -> rangerRef(EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, "Dairanger Red", RangerCrimson)
                1 -> PresentationSubjectRef(PresentationSubjectKind.MENTOR_OR_NPC, "master_kaku_downed", "Master Kaku", accentColor = RangerCrimson)
                else -> null
            }
            "scene_act1_m7_outro" -> zordRef(
                id = EarthPrimeCampaignCatalog.RED_DRAGON_ZORD_ID,
                name = "Red Dragon Thunder Zord",
                accent = RangerCrimson,
                formId = "dragon",
            )
            "scene_act1_m8_intro" -> when (panelIndex) {
                1 -> zordRef(
                    id = EarthPrimeCampaignCatalog.RED_DRAGON_ZORD_ID,
                    name = "Red Dragon Thunder Zord",
                    accent = RangerCrimson,
                    formId = "dragon",
                )
                else -> null
            }
            "scene_act1_m9_outro" -> when (panelIndex) {
                0 -> PresentationSubjectRef(PresentationSubjectKind.MENTOR_OR_NPC, "master_kaku", "Master Kaku", accentColor = MorphinGold)
                1 -> rangerRef(EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, "Dairanger Red", RangerCrimson)
                2, 3 -> rangerRef(EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, "Dairanger Red", RangerCrimson)
                else -> null
            }
            "scene_act2_m1_intro" -> when (panelIndex) {
                0, 1 -> rangerRef(EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, "Dairanger Red", RangerCrimson)
                2 -> rangerRef(EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID, "Damon Henderson", DragonEmerald)
                else -> null
            }
            "scene_act2_m3_intro" -> when (panelIndex) {
                0 -> rangerRef(EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, "Dairanger Red", RangerCrimson)
                1 -> rangerRef(EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID, "Damon Henderson", DragonEmerald)
                else -> null
            }
            "scene_act2_m5_intro" -> when (panelIndex) {
                1, 3 -> rangerRef(EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID, "Lost Galaxy Phoenix Ranger", RangerCrimson)
                2, 4 -> rangerRef(EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID, "Damon Henderson", DragonEmerald)
                else -> null
            }
            "scene_act2_m6_intro" -> when (panelIndex) {
                0 -> rangerRef(EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID, "Damon Henderson", DragonEmerald)
                1 -> rangerRef(EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, "Dairanger Red", RangerCrimson)
                else -> null
            }
            "scene_act2_m8_intro" -> when (panelIndex) {
                0 -> rangerRef(EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID, "Lost Galaxy Phoenix Ranger", RangerCrimson)
                1 -> rangerRef(EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID, "Damon Henderson", DragonEmerald)
                2 -> rangerRef(EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID, "Lost Galaxy Phoenix Ranger", RangerCrimson)
                else -> null
            }
            "scene_act2_m9_outro" -> zordRef(
                id = EarthPrimeCampaignCatalog.STRATOFORCE_MEGAZORD_ID,
                name = "Stratoforce Megazord",
                accent = CyberCyan,
                formId = "megazord",
            )
            "scene_act2_m10_intro" -> when (panelIndex) {
                1 -> zordRef(
                    id = EarthPrimeCampaignCatalog.STRATOFORCE_MEGAZORD_ID,
                    name = "Stratoforce Megazord",
                    accent = CyberCyan,
                    formId = "megazord",
                )
                else -> null
            }
            "scene_act2_m10_outro" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.VEHICLE_OR_SHUTTLE,
                entityId = "civilian_rescue_shuttle",
                displayName = "Terra Venture Rescue Shuttle",
                accentColor = MorphinGold,
                fallbackDrawableRes = R.drawable.img_zord_civilian_rescue_shuttle,
            )
            "scene_act2_m11_intro" -> when (panelIndex) {
                0 -> PresentationSubjectRef(
                    kind = PresentationSubjectKind.VEHICLE_OR_SHUTTLE,
                    entityId = "civilian_rescue_shuttle",
                    displayName = "Terra Venture Rescue Shuttle",
                    accentColor = MorphinGold,
                    fallbackDrawableRes = R.drawable.img_zord_civilian_rescue_shuttle,
                )
                1 -> rangerRef(EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, "Dairanger Red", RangerCrimson)
                else -> null
            }
            "scene_act2_m11_outro" -> when (panelIndex) {
                0 -> PresentationSubjectRef(
                    kind = PresentationSubjectKind.MENTOR_OR_NPC,
                    entityId = "master_kaku",
                    displayName = "Master Kaku",
                    accentColor = MorphinGold,
                )
                1 -> rangerRef(EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, "Dairanger Red", RangerCrimson)
                else -> null
            }
            "scene_act3_m1_intro" -> when (panelIndex) {
                1 -> rangerRef(EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, "Dairanger Red", RangerCrimson)
                2, 3 -> zordRef("zord_astro_megaship", "Astro Megaship", CyberCyan)
                else -> null
            }
            "scene_act3_m1_outro" -> zordRef("zord_astro_megaship", "Astro Megaship", CyberCyan)
            "scene_act3_m2_intro" -> when (panelIndex) {
                0 -> zordRef("zord_astro_megaship", "Astro Megaship", CyberCyan)
                1 -> rangerRef(EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID, "Damon Henderson", DragonEmerald)
                else -> null
            }
            "scene_act3_m3_intro" -> when (panelIndex) {
                0 -> PresentationSubjectRef(
                    kind = PresentationSubjectKind.VEHICLE_OR_SHUTTLE,
                    entityId = "civilian_rescue_shuttle",
                    displayName = "Terra Venture Rescue Shuttle",
                    accentColor = MorphinGold,
                    fallbackDrawableRes = R.drawable.img_zord_civilian_rescue_shuttle,
                )
                1 -> zordRef("zord_astro_megaship", "Astro Megaship", CyberCyan)
                else -> null
            }
            "scene_act3_m4_intro" -> when (panelIndex) {
                0 -> zordRef(EarthPrimeCampaignCatalog.STRATOFORCE_MEGAZORD_ID, "Stratoforce Megazord", CyberCyan, "megazord")
                1 -> zordRef(EarthPrimeCampaignCatalog.CONDOR_ZORD_ID, "Condor Galactazord", DragonEmerald, "beast")
                else -> null
            }
            "scene_act3_m4_outro" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.VILLAIN_OR_BOSS,
                entityId = "dark_fortress_dreadnought",
                displayName = "Dark Fortress Dreadnought",
                isGiant = true,
                accentColor = ShadowViolet,
                fallbackDrawableRes = R.drawable.img_enemy_dark_fortress_dreadnought,
            )
            "scene_act3_m5_intro" -> zordRef("zord_astro_megaship", "Astro Megaship", CyberCyan)
            "scene_act3_m5_outro" -> when (panelIndex) {
                0 -> zordRef("zord_astro_megaship", "Astro Megaship", CyberCyan)
                1 -> rangerRef(EarthPrimeCampaignCatalog.IN_SPACE_YELLOW_ID, "Ashley Hammond", MorphinGold)
                else -> null
            }
            "scene_act3_m6_intro" -> when (panelIndex) {
                0 -> rangerRef(EarthPrimeCampaignCatalog.IN_SPACE_PINK_ID, "Cassie Chan", Color(0xFFF472B6))
                1 -> rangerRef(EarthPrimeCampaignCatalog.IN_SPACE_YELLOW_ID, "Ashley Hammond", MorphinGold)
                else -> null
            }
            "scene_act3_m6_outro" -> rangerRef(EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID, "Damon Henderson", DragonEmerald)
            "scene_act3_m7_intro" -> when (panelIndex) {
                0 -> zordRef("zord_mega_winger", "Mega Winger", Color(0xFFE2E8F0))
                1 -> rangerRef("in_space_silver", "Zhane", Color(0xFFE2E8F0))
                else -> null
            }
            "scene_act3_m7_outro" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.VILLAIN_OR_BOSS,
                entityId = "dark_fortress_dreadnought",
                displayName = "Dark Fortress Dreadnought",
                isGiant = true,
                accentColor = ShadowViolet,
                fallbackDrawableRes = R.drawable.img_enemy_dark_fortress_dreadnought,
            )
            "scene_act3_m8_intro" -> when (panelIndex) {
                1 -> zordRef("zord_mega_winger", "Mega Winger", Color(0xFFE2E8F0))
                else -> null
            }
            "scene_act3_m8_outro", "scene_act3_m9_intro", "scene_act3_m9_outro" -> when {
                panel.portraitKey == "zord_astro_megaship" ||
                    panel.portraitKey == EarthPrimeCampaignCatalog.ASTRO_MEGAZORD_ID ->
                    zordRef("zord_mega_winger", "Mega Winger", Color(0xFFE2E8F0))
                panel.portraitKey == "civilian_rescue_shuttle" -> PresentationSubjectRef(
                    kind = PresentationSubjectKind.MENTOR_OR_NPC,
                    entityId = "master_kaku",
                    displayName = "Master Kaku",
                    accentColor = MorphinGold,
                )
                else -> null
            }
            else -> null
        }
    }

    private fun resolveCampaignPanelSubject(
        panel: ComicPanelDef,
        scene: ComicSceneDef? = null,
        missionId: String? = null,
    ): PresentationSubjectRef? {
        val key = panel.portraitKey
        val lowerSpeaker = panel.speakerName.lowercase()
        val lowerMission = missionId.orEmpty().lowercase()
        return when (key) {
            EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, "dairanger_red" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.RANGER,
                entityId = EarthPrimeCampaignCatalog.DAIRANGER_RED_ID,
                displayName = panel.speakerName,
                accentColor = panel.accentColor,
            )
            EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID, "lost_galaxy_green" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.RANGER,
                entityId = EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID,
                displayName = panel.speakerName,
                accentColor = DragonEmerald,
            )
            EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID, "lost_galaxy_phoenix", "kendrix_civilian" -> PresentationSubjectRef(
                // Always fully suited & helmeted Phoenix Ranger per mandatory character presentation rule
                kind = PresentationSubjectKind.RANGER,
                entityId = EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID,
                displayName = panel.speakerName,
                accentColor = RangerCrimson,
            )
            EarthPrimeCampaignCatalog.IN_SPACE_YELLOW_ID, "in_space_yellow" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.RANGER,
                entityId = EarthPrimeCampaignCatalog.IN_SPACE_YELLOW_ID,
                displayName = panel.speakerName,
                accentColor = panel.accentColor,
            )
            EarthPrimeCampaignCatalog.IN_SPACE_PINK_ID, "in_space_pink" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.RANGER,
                entityId = EarthPrimeCampaignCatalog.IN_SPACE_PINK_ID,
                displayName = panel.speakerName,
                accentColor = panel.accentColor,
            )
            "in_space_silver" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.RANGER,
                entityId = "in_space_silver",
                displayName = panel.speakerName,
                accentColor = panel.accentColor,
            )
            EarthPrimeCampaignCatalog.RED_DRAGON_ZORD_ID, "zord_red_dragon_thunder" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.ZORD,
                entityId = EarthPrimeCampaignCatalog.RED_DRAGON_ZORD_ID,
                displayName = panel.speakerName,
                zordFormId = if (lowerMission.contains("act1_m8") || scene?.id?.contains("act1_m8") == true) "dragon" else "",
                accentColor = panel.accentColor,
            )
            EarthPrimeCampaignCatalog.CONDOR_ZORD_ID, "zord_condor_galactabeast", "zord_condor_galactazord" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.ZORD,
                entityId = EarthPrimeCampaignCatalog.CONDOR_ZORD_ID,
                displayName = panel.speakerName,
                zordFormId = "beast",
                accentColor = panel.accentColor,
            )
            EarthPrimeCampaignCatalog.STRATOFORCE_MEGAZORD_ID, "zord_stratoforce_megazord" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.ZORD,
                entityId = EarthPrimeCampaignCatalog.STRATOFORCE_MEGAZORD_ID,
                displayName = panel.speakerName,
                zordFormId = "megazord",
                accentColor = panel.accentColor,
            )
            EarthPrimeCampaignCatalog.ASTRO_MEGAZORD_ID, "zord_astro_megazord" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.ZORD,
                entityId = EarthPrimeCampaignCatalog.ASTRO_MEGAZORD_ID,
                displayName = panel.speakerName,
                accentColor = panel.accentColor,
            )
            "zord_astro_megaship" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.ZORD,
                entityId = "zord_astro_megaship",
                displayName = panel.speakerName,
                accentColor = panel.accentColor,
            )
            "zord_mega_winger" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.ZORD,
                entityId = "zord_mega_winger",
                displayName = panel.speakerName,
                accentColor = panel.accentColor,
            )
            "civilian_rescue_shuttle" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.VEHICLE_OR_SHUTTLE,
                entityId = "civilian_rescue_shuttle",
                displayName = panel.speakerName,
                accentColor = panel.accentColor,
                fallbackDrawableRes = R.drawable.img_zord_civilian_rescue_shuttle,
            )
            "dark_fortress_dreadnought" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.VILLAIN_OR_BOSS,
                entityId = "dark_fortress_dreadnought",
                displayName = panel.speakerName,
                isGiant = true,
                accentColor = panel.accentColor,
                fallbackDrawableRes = R.drawable.img_enemy_dark_fortress_dreadnought,
            )
            "mutated_dreadnought_titan" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.VILLAIN_OR_BOSS,
                entityId = "mutated_dreadnought_titan",
                displayName = panel.speakerName,
                isGiant = true,
                accentColor = panel.accentColor,
                fallbackDrawableRes = R.drawable.img_enemy_mutated_dreadnought_titan,
            )
            "enemy_boss" -> when {
                "malakor" in lowerSpeaker || lowerMission.startsWith("act2") -> PresentationSubjectRef(
                    kind = PresentationSubjectKind.VILLAIN_OR_BOSS,
                    entityId = "archon_malakor",
                    displayName = panel.speakerName,
                    accentColor = panel.accentColor,
                    fallbackDrawableRes = R.drawable.img_enemy_prime_archon_malakor_option_b,
                )
                else -> PresentationSubjectRef(
                    kind = PresentationSubjectKind.VILLAIN_OR_BOSS,
                    entityId = "dread_general_vexor",
                    displayName = panel.speakerName,
                    accentColor = panel.accentColor,
                    fallbackDrawableRes = R.drawable.img_enemy_prime_dread_general_vexor_option_b,
                )
            }
            "enemy_enforcer" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.VILLAIN_OR_BOSS,
                entityId = "grid_anomaly_guardian",
                displayName = panel.speakerName,
                accentColor = panel.accentColor,
                fallbackDrawableRes = R.drawable.img_enemy_prime_grid_anomaly_guardian_option_b,
            )
            "alpha_5" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.MENTOR_OR_NPC,
                entityId = "alpha_5",
                displayName = panel.speakerName,
                accentColor = MorphinGold,
                fallbackDrawableRes = R.drawable.img_mentor_alpha5,
            )
            "terra_venture" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.ENVIRONMENTAL_OBJECT,
                entityId = "terra_venture",
                displayName = panel.speakerName,
                accentColor = CyberCyan,
                fallbackDrawableRes = R.drawable.img_terra_venture_exterior,
            )
            "master_kaku", "master_kaku_downed" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.MENTOR_OR_NPC,
                entityId = key,
                displayName = panel.speakerName,
                accentColor = panel.accentColor,
            )
            "emp_surge" -> PresentationSubjectRef(
                kind = PresentationSubjectKind.VILLAIN_OR_BOSS,
                entityId = "dark_fortress_dreadnought",
                displayName = "Dark Fortress Dreadnought",
                isGiant = true,
                accentColor = ShadowViolet,
                fallbackDrawableRes = R.drawable.img_enemy_dark_fortress_dreadnought,
            )
            // Intentional environmental/VFX establishing shots (portal rift / dropship detonation):
            // rely on the dedicated backdrop + high-intensity VFX beats rather than an unrelated sprite.
            "grid_portal", "explosion" -> null
            else -> null
        }
    }
}
