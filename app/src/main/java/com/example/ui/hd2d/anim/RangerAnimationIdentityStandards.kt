package com.example.ui.hd2d.anim

import com.example.combat.VfxKind

/**
 * Codified 10-pillar **Ranger Animation & Character Identity Standards** governing all Ranger
 * animation design, weapon handling, choreography structure, VFX separation, and individual
 * character approval in Ranger Saga.
 */
enum class RangerAnimationIdentityPillar(
    val sectionNumber: Int,
    val title: String,
    val mandate: String,
) {
    CORE_IDENTITY(
        sectionNumber = 1,
        title = "Core Principle: Every Ranger Must Feel Like Themselves",
        mandate = "Ranger animations must faithfully represent the individual character, their fighting style, personality, weapons, abilities, and established combat identity so each set is recognizable through movement alone even without VFX.",
    ),
    CHARACTER_SPECIFIC_CHOREOGRAPHY(
        sectionNumber = 2,
        title = "Character-Specific Choreography",
        mandate = "Basic, weapon, unique, Grid Power, and ultimate attacks must reflect the Ranger's fighting identity, stance, weapon requirements, and physical transitions. Generic choreography or another Ranger's sequence must never be copied just because two weapons share a category.",
    ),
    WEAPON_ACCURACY_GRIP_AND_STATE(
        sectionNumber = 3,
        title = "Weapon Accuracy, Grip & Attack Requirements",
        mandate = "Each move shows the exact required weapon identity, count, hand assignment, believable grip, and arm/wrist/shoulder alignment. Zero floating, sliding, duplicated, disconnected, or clipping weapons; sheathed weapons/scabbards/holsters must match current drawn state consistently.",
    ),
    IDLE_MOVEMENT_AND_PERSONALITY(
        sectionNumber = 4,
        title = "Idle, Movement & Character Personality",
        mandate = "Idle, battle idle, hit, defeat, and victory animations express the Ranger's distinct posture, weight distribution, guard, breathing, equipment/cape behavior, discipline, and combat poise rather than generic default stances.",
    ),
    FULL_BODY_ARTICULATION_AND_CONTINUITY(
        sectionNumber = 5,
        title = "Full-Body Articulation & Physical Continuity",
        mandate = "Animations require genuine full-body articulation across head, shoulders, arms, wrists, torso, hips, knees, feet, weapon follow-through, and cape/armor. Static cutout shifts, frozen limbs, floating feet, or simple rotate/scale-only motion are prohibited.",
    ),
    SIX_STAGE_ATTACK_CHOREOGRAPHY(
        sectionNumber = 6,
        title = "Six-Stage Attack Choreography Structure",
        mandate = "Attack sequences must flow clearly through 1) Preparation, 2) Anticipation, 3) Execution, 4) Impact / Discharge, 5) Follow-Through, and 6) Recovery, with distinct physical movement per attack rather than changing only VFX, tint, or direction.",
    ),
    ANIMATION_AND_VFX_SEPARATION(
        sectionNumber = 7,
        title = "Animation and VFX Separation",
        mandate = "PixelVfxEngine VFX complements the physical performance and must never replace swings, strikes, aiming, firing recoil, or weapon transitions. Actions must read cleanly with VFX completely disabled, with impact/muzzle effects aligned to real contact/muzzle frames.",
    ),
    REFERENCE_ACCURACY_BEFORE_PRODUCTION(
        sectionNumber = 8,
        title = "Reference Accuracy Before Production",
        mandate = "Every animation must follow verified show references, distinguish canonical vs equipped vs per-move weapons, keep Rangers fully suited and helmeted at all times, and exclude unsuited civilian or morphing animations.",
    ),
    INDIVIDUAL_RANGER_APPROVAL(
        sectionNumber = 9,
        title = "Individual Ranger Animation Approval",
        mandate = "A technically passing animation is not automatically an approved animation. Every Ranger's sheets are evaluated individually for character recognition without VFX, per-move weapon accuracy, clean transitions, physical continuity, and readability across 1x, 2x, and 3x speeds.",
    ),
    FINAL_STANDARD(
        sectionNumber = 10,
        title = "Final Character Performance Standard",
        mandate = "Animations must never merely fill animation slots or act as generic motion vehicles; each completed Ranger moves, fights, handles weapons, recovers, and celebrates authentically as that exact hero.",
    ),
}

/**
 * Mandatory 6-stage physical breakdown required for every Ranger attack sequence (Section 6).
 */
enum class AttackChoreographyStage(val stageNumber: Int, val label: String) {
    PREPARATION(1, "Preparation"),
    ANTICIPATION(2, "Anticipation"),
    EXECUTION(3, "Execution"),
    IMPACT_DISCHARGE(4, "Impact / Discharge"),
    FOLLOW_THROUGH(5, "Follow-Through"),
    RECOVERY(6, "Recovery"),
}

/**
 * Physical weapon carriage & drawn/sheathed equipment rule per move or state (Section 3 & 8).
 */
enum class WeaponCarriageMode {
    SHEATHED_IN_SCABBARD,
    SINGLE_HAND_SWORD_MODE,
    TWO_HAND_SWORD_MODE,
    SINGLE_HAND_BLASTER_MODE,
    TWO_HAND_CANNON_BRACE,
    STAFF_OR_POLEARM,
    DUAL_WIELD_WEAPONS,
    CAPE_OR_AEGIS_GUARD,
    UNARMED_KNIGHT_STANCE,
}

/**
 * Per-move combat choreography contract enforcing exact weapon identity, hand assignment,
 * sheathed/drawn state, 6-stage breakdown, and decoupled VFX alignment.
 */
data class RangerMoveChoreographySpec(
    val moveName: String,
    val targetAnimState: HdRangerAnimState,
    val expectedVfxKind: VfxKind,
    val requiredWeaponName: String,
    val requiredWeaponMode: String,
    val carriageMode: WeaponCarriageMode,
    val activeHandsDescription: String,
    val storedEquipmentState: String,
    val stageBreakdown: Map<AttackChoreographyStage, String>,
    val expectedVfxCues: Set<HdVfxCueType>,
    val forbiddenVfxCues: Set<HdVfxCueType> = emptySet(),
    val readsCleanlyWithoutVfx: Boolean = true,
) {
    fun hasAllSixStages(): Boolean = AttackChoreographyStage.entries.all { stage ->
        stageBreakdown[stage]?.isNotBlank() == true
    }
}

/**
 * Individual Ranger approval gate criteria per Section 9.
 * Every flag must pass independently before a Ranger's animations are considered approved.
 */
data class RangerIndividualApprovalChecklist(
    val matchesFightingStyleAndIdentity: Boolean,
    val showsCorrectPerMoveWeaponAndState: Boolean,
    val maintainsPhysicalGripAndHandAlignment: Boolean,
    val avoidsWeaponDuplicationOrClipping: Boolean,
    val displaysDistinctIndividualIdleAndVictory: Boolean,
    val exhibitsFullBodyArticulationAndGroundedFeet: Boolean,
    val usesDistinctSixStageAttackChoreography: Boolean,
    val readsClearlyWithVfxDisabled: Boolean,
    val remainsFullySuitedAndHelmetedWithZeroMorphOrCivilian: Boolean,
    val readableAt1x2x3xCombatSpeeds: Boolean,
) {
    val passesStrictApproval: Boolean
        get() = matchesFightingStyleAndIdentity &&
            showsCorrectPerMoveWeaponAndState &&
            maintainsPhysicalGripAndHandAlignment &&
            avoidsWeaponDuplicationOrClipping &&
            displaysDistinctIndividualIdleAndVictory &&
            exhibitsFullBodyArticulationAndGroundedFeet &&
            usesDistinctSixStageAttackChoreography &&
            readsClearlyWithVfxDisabled &&
            remainsFullySuitedAndHelmetedWithZeroMorphOrCivilian &&
            readableAt1x2x3xCombatSpeeds
}

/**
 * Authoritative combat animation & character identity blueprint for a specific Ranger.
 */
data class RangerAnimationIdentitySpec(
    val rangerId: String,
    val displayName: String,
    val seasonTitle: String,
    val fightingStyle: String,
    val normalCombatStance: String,
    val bodyLanguageAndPersonality: String,
    val canonicalPrimaryWeapon: String,
    val weaponModesAndTransitions: String,
    val sheathAndHolsterConsistencyRule: String,
    val fullySuitedAndHelmeted: Boolean = true,
    val excludesCivilianOrMorphingAnimations: Boolean = true,
    val signatureTechniques: List<String>,
    val moveChoreographyContracts: List<RangerMoveChoreographySpec>,
    val approvalChecklist: RangerIndividualApprovalChecklist,
)

object RangerAnimationIdentityRegistry {

    val allPillars: List<RangerAnimationIdentityPillar> = RangerAnimationIdentityPillar.entries

    val magnaDefenderIdentitySpec: RangerAnimationIdentitySpec = RangerAnimationIdentitySpec(
        rangerId = "lost_galaxy_magna_defender",
        displayName = "Mike — Magna Defender",
        seasonTitle = "Power Rangers Lost Galaxy",
        fightingStyle = "Stoic Heavy Armored Knight & Sovereign Sword/Blaster Marksman",
        normalCombatStance = "Wide grounded knightly stance; Magna Blaster in Sword Mode held forward at ready while crimson-lined obsidian cloak drapes behind broad gold-trimmed shoulders.",
        bodyLanguageAndPersonality = "Regal, resolute, intimidating, and deliberate—moves with heavy armored weight transfer rather than acrobatic flips; broad cape billows with momentum, chin slightly tucked beneath bull horns.",
        canonicalPrimaryWeapon = "Transforming Magna Blaster (single transforming signature sidearm switching cleanly between Sword Mode and Ion Blaster Mode)",
        weaponModesAndTransitions = "Drawn from left-hip scabbard into Sword Mode for close-quarters cleaves & piercing saber lunges; folds/converts cleanly into Blaster Mode for Defender Grid Cannon and braced two-handed Nova Judgment annihilation bursts. Never wields two Magna Blasters simultaneously.",
        sheathAndHolsterConsistencyRule = "In Standard Idle and Defeat the weapon is holstered inside the dark left-hip scabbard while gauntlets are closed; whenever drawn into Sword or Blaster Mode, the empty belt scabbard remains streamlined with zero duplicated sword hilt protruding.",
        fullySuitedAndHelmeted = true,
        excludesCivilianOrMorphingAnimations = true,
        signatureTechniques = listOf(
            "Magna Blaster: Saber Slash (Sword Mode horizontal/diagonal knight cleave)",
            "Defender Crescent Cleave / Magna Blaster: Saber Rend (Sword Mode rising slash into piercing thrust)",
            "Defender Grid Cannon / Magna Blaster: Final Cannon (Blaster Mode disciplined single-arm aim & recoil volley)",
            "Magna Blaster: Nova Judgment! (Blaster Mode heavy two-handed cannon brace & multi-pulse overdrive discharge)",
            "Torozord's Honor Bastion (Cape sweep & Aegis defensive brace)",
        ),
        moveChoreographyContracts = listOf(
            RangerMoveChoreographySpec(
                moveName = "Magna Blaster: Saber Slash",
                targetAnimState = HdRangerAnimState.BASIC_GRID_ATTACK,
                expectedVfxKind = VfxKind.MELEE,
                requiredWeaponName = "Magna Blaster",
                requiredWeaponMode = "Sword Mode",
                carriageMode = WeaponCarriageMode.SINGLE_HAND_SWORD_MODE,
                activeHandsDescription = "Lead gauntlet firmly grips Magna Sword hilt; rear fist pulls back behind cape for slash counterbalance.",
                storedEquipmentState = "Empty hip scabbard; single drawn Sword Mode blade.",
                stageBreakdown = mapOf(
                    AttackChoreographyStage.PREPARATION to "Settles weight onto rear boot while lowering blade guard.",
                    AttackChoreographyStage.ANTICIPATION to "Coils shoulder and Sword back behind head/shoulder line, clear of helmet visor, while cape gathers.",
                    AttackChoreographyStage.EXECUTION to "Drives forward on bent lead knee, sweeping the bull-horned blade diagonally across.",
                    AttackChoreographyStage.IMPACT_DISCHARGE to "Full forward lunge contact synchronized with emerald/gold weapon slash cue.",
                    AttackChoreographyStage.FOLLOW_THROUGH to "Blade carries through low-forward as rear arm & cape whip behind momentum.",
                    AttackChoreographyStage.RECOVERY to "Brings weight smoothly upright into Battle Idle guard.",
                ),
                expectedVfxCues = setOf(HdVfxCueType.RANGER_WEAPON_SLASH, HdVfxCueType.RANGER_IMPACT_FLASH),
            ),
            RangerMoveChoreographySpec(
                moveName = "Magna Blaster: Saber Rend",
                targetAnimState = HdRangerAnimState.WEAPON_ATTACK,
                expectedVfxKind = VfxKind.WEAPON_ABILITY,
                requiredWeaponName = "Magna Blaster",
                requiredWeaponMode = "Sword Mode",
                carriageMode = WeaponCarriageMode.SINGLE_HAND_SWORD_MODE,
                activeHandsDescription = "Lead gauntlet executes rising cut then re-cocks cleanly over-shoulder for deep horizontal lunge pierce while rear fist drives back.",
                storedEquipmentState = "Empty hip scabbard; single drawn Sword Mode blade.",
                stageBreakdown = mapOf(
                    AttackChoreographyStage.PREPARATION to "Drops center of gravity into low armored crouch.",
                    AttackChoreographyStage.ANTICIPATION to "Dips sword low beneath knee line while coiling torso and shoulders.",
                    AttackChoreographyStage.EXECUTION to "Sweeps upward in a heavy rising slash, transitions overhead clear of visor, then drives forward.",
                    AttackChoreographyStage.IMPACT_DISCHARGE to "Twin impact peaks on rising cut and deep forward lunge slash.",
                    AttackChoreographyStage.FOLLOW_THROUGH to "Extended forward knight lunge with cape streaming behind.",
                    AttackChoreographyStage.RECOVERY to "Pulls lead foot back seamlessly into Battle Idle.",
                ),
                expectedVfxCues = setOf(HdVfxCueType.RANGER_WEAPON_SLASH, HdVfxCueType.RANGER_IMPACT_FLASH),
            ),
            RangerMoveChoreographySpec(
                moveName = "Magna Blaster: Final Cannon",
                targetAnimState = HdRangerAnimState.UNIQUE_ABILITY,
                expectedVfxKind = VfxKind.GRID_POWER,
                requiredWeaponName = "Magna Blaster",
                requiredWeaponMode = "Blaster Mode",
                carriageMode = WeaponCarriageMode.SINGLE_HAND_BLASTER_MODE,
                activeHandsDescription = "Lead gauntlet draws and locks Blaster level at chest/shoulder sightline while rear fist counter-braces tightly.",
                storedEquipmentState = "Empty hip scabbard; single Blaster Mode firearm (no Sword blade displayed).",
                stageBreakdown = mapOf(
                    AttackChoreographyStage.PREPARATION to "Draws Blaster tightly to armored sternum while squaring shoulders.",
                    AttackChoreographyStage.ANTICIPATION to "Pulls Blaster elbow back into braced lock while front knee bends.",
                    AttackChoreographyStage.EXECUTION to "Snaps barrel straight ahead onto level target line.",
                    AttackChoreographyStage.IMPACT_DISCHARGE to "Sharp upward muzzle recoil kicks on shot bursts synced to laser bolt & impact anchors.",
                    AttackChoreographyStage.FOLLOW_THROUGH to "Absorbs barrel kickback into armored shoulder with billowing cloak.",
                    AttackChoreographyStage.RECOVERY to "Re-levels barrel and transitions cleanly back to ready stance.",
                ),
                expectedVfxCues = setOf(HdVfxCueType.RANGER_LASER_BOLT, HdVfxCueType.RANGER_GRID_SPARK),
                forbiddenVfxCues = setOf(HdVfxCueType.RANGER_WEAPON_SLASH),
            ),
            RangerMoveChoreographySpec(
                moveName = "Magna Blaster: Nova Judgment!",
                targetAnimState = HdRangerAnimState.ULTIMATE_ABILITY,
                expectedVfxKind = VfxKind.ULTIMATE,
                requiredWeaponName = "Magna Blaster",
                requiredWeaponMode = "Blaster Mode (Overdrive Brace)",
                carriageMode = WeaponCarriageMode.TWO_HAND_CANNON_BRACE,
                activeHandsDescription = "Heavy two-handed cannon brace: lead gauntlet grips Blaster trigger while rear gauntlet crosses over to brace under the fore-grip/barrel.",
                storedEquipmentState = "Empty hip scabbard; single Blaster Mode cannon.",
                stageBreakdown = mapOf(
                    AttackChoreographyStage.PREPARATION to "Drops into deep wide sovereign brace and swings rear arm across chest.",
                    AttackChoreographyStage.ANTICIPATION to "Two-handed heavy cannon lock with flaring crimson-lined cape V-silhouette.",
                    AttackChoreographyStage.EXECUTION to "Plants boots firmly and drives two-handed Blaster forward against surge pressure.",
                    AttackChoreographyStage.IMPACT_DISCHARGE to "Heavy multi-pulse recoil rocks shoulders & cape dramatically across sustained blast frames.",
                    AttackChoreographyStage.FOLLOW_THROUGH to "Releases second hand cleanly back into counterweight while barrel settles.",
                    AttackChoreographyStage.RECOVERY to "Rises steadily back to upright warrior posture.",
                ),
                expectedVfxCues = setOf(HdVfxCueType.RANGER_LASER_BOLT, HdVfxCueType.RANGER_RESONANCE_SURGE),
                forbiddenVfxCues = setOf(HdVfxCueType.RANGER_WEAPON_SLASH),
            ),
            RangerMoveChoreographySpec(
                moveName = "Torozord's Honor Bastion",
                targetAnimState = HdRangerAnimState.BLOCK_REACTION,
                expectedVfxKind = VfxKind.SPECIAL,
                requiredWeaponName = "Magna Blaster",
                requiredWeaponMode = "Sword Mode Guard",
                carriageMode = WeaponCarriageMode.CAPE_OR_AEGIS_GUARD,
                activeHandsDescription = "Cloak swept protectively across shoulder while Magna Sword anchors braced guard stance.",
                storedEquipmentState = "Empty hip scabbard; Sword held defensively.",
                stageBreakdown = mapOf(
                    AttackChoreographyStage.PREPARATION to "Tucks chin and plants boots wide.",
                    AttackChoreographyStage.ANTICIPATION to "Pulls cape edge forward while angling Sword blade diagonally across guard.",
                    AttackChoreographyStage.EXECUTION to "Locks shoulder and gauntlet into immovable Aegis Bastion.",
                    AttackChoreographyStage.IMPACT_DISCHARGE to "Absorbs impact / channels barrier pulse along shield line.",
                    AttackChoreographyStage.FOLLOW_THROUGH to "Cape settles behind pauldron with steady composure.",
                    AttackChoreographyStage.RECOVERY to "Relaxes smoothly into Battle Idle.",
                ),
                expectedVfxCues = setOf(HdVfxCueType.RANGER_AEGIS_BARRIER),
            ),
        ),
        approvalChecklist = RangerIndividualApprovalChecklist(
            matchesFightingStyleAndIdentity = true,
            showsCorrectPerMoveWeaponAndState = true,
            maintainsPhysicalGripAndHandAlignment = true,
            avoidsWeaponDuplicationOrClipping = true,
            displaysDistinctIndividualIdleAndVictory = true,
            exhibitsFullBodyArticulationAndGroundedFeet = true,
            usesDistinctSixStageAttackChoreography = true,
            readsClearlyWithVfxDisabled = true,
            remainsFullySuitedAndHelmetedWithZeroMorphOrCivilian = true,
            readableAt1x2x3xCombatSpeeds = true,
        ),
    )

    private val specsByRangerId: Map<String, RangerAnimationIdentitySpec> = mapOf(
        magnaDefenderIdentitySpec.rangerId to magnaDefenderIdentitySpec,
    )

    fun specForRanger(rangerId: String): RangerAnimationIdentitySpec? = specsByRangerId[rangerId]

    fun allRegisteredIdentitySpecs(): List<RangerAnimationIdentitySpec> = specsByRangerId.values.toList()
}
