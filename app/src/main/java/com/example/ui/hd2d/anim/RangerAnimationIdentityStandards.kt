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
    UNARMED_MARTIAL_ARTS,
    DAGGER_SINGLE_HAND,
    DAGGER_FLUTE_POSTURE,
    DRAGON_SHIELD_ENERGY_GUARD,
}

/**
 * Phase 3C expansion target record attached to pilot animation entities without
 * altering Phase 3B PNGs or runtime frame counts prematurely.
 */
data class Phase3CFrameTargetSpec(
    val entityId: String,
    val stateKey: String,
    val phase3AActualFrames: Int,
    val phase3CTargetDescription: String,
    val minTargetFrames: Int,
    val maxTargetFrames: Int? = null,
    val preserveCurrentApprovedCount: Boolean = false,
    val notes: String = "",
)

/**
 * Per-state choreography & impact-hygiene contract for pilot Zord animations.
 */
data class ZordMoveChoreographySpec(
    val moveName: String,
    val targetAnimState: HdZordAnimState,
    val physicalActionSummary: String,
    val expectedVfxCues: Set<HdVfxCueType>,
    val forbiddenVfxCues: Set<HdVfxCueType> = emptySet(),
    val allowsAttackImpactFrames: Boolean,
    val anchorAlignmentRule: String,
)

/**
 * Authoritative animation & choreography specification for a specific Zord subject.
 */
data class ZordAnimationChoreographySpec(
    val zordId: String,
    val displayName: String,
    val seasonTitle: String,
    val physicalSilhouetteAndIdentity: String,
    val stageAnchorContract: String,
    val stateChoreographyContracts: List<ZordMoveChoreographySpec>,
    val phase3CTargetRule: String,
)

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

    private fun buildMmprGreenMoveContracts(isMetallicMode: Boolean): List<RangerMoveChoreographySpec> {
        val formLabel = if (isMetallicMode) "Metallic Emerald Armor" else "Classic Dragon Shield Suit"
        val shieldContinuity = if (isMetallicMode) {
            "High-gloss metallic emerald glaze on jumpsuit diamonds with intact gold Dragon Shield chest armor & gold biceps armbands."
        } else {
            "Classic deep emerald suit with white torso/glove/boot diamonds and intact gold Dragon Shield chest armor & gold biceps armbands."
        }
        return listOf(
            RangerMoveChoreographySpec(
                moveName = if (isMetallicMode) "Metallic Dragon Kick Flurry" else "Dragon Kick Flurry",
                targetAnimState = HdRangerAnimState.BASIC_GRID_ATTACK,
                expectedVfxKind = VfxKind.MELEE,
                requiredWeaponName = "Unarmed Martial Arts (Dragon Dagger Sheathed)",
                requiredWeaponMode = "Sheathed in Right Hip Holster",
                carriageMode = WeaponCarriageMode.UNARMED_MARTIAL_ARTS,
                activeHandsDescription = "Closed white martial-arts gauntlets balance rapid snapping roundhouse and spinning crescent kicks with zero weapon held.",
                storedEquipmentState = "Dragon Dagger remains visibly sheathed inside white hip holster; $shieldContinuity",
                stageBreakdown = mapOf(
                    AttackChoreographyStage.PREPARATION to "Pivots onto lead ball-of-foot while tucking gauntlets in tight karate guard.",
                    AttackChoreographyStage.ANTICIPATION to "Coils hip and chambers kicking knee high while shoulder torques.",
                    AttackChoreographyStage.EXECUTION to "Snaps rapid twin karate kicks across mid/high horizontal plane with Dragon Shield bobbing naturally.",
                    AttackChoreographyStage.IMPACT_DISCHARGE to "Full heel/instep extension synchronized with agile martial impact spark (no slash arc).",
                    AttackChoreographyStage.FOLLOW_THROUGH to "Pivots cleanly through follow-through hop, re-chambers knee, and steps wide.",
                    AttackChoreographyStage.RECOVERY to "Plants boots firmly at y=236/256 ground line and resets agile martial guard.",
                ),
                expectedVfxCues = setOf(HdVfxCueType.RANGER_GRID_SPARK, HdVfxCueType.RANGER_IMPACT_FLASH),
                forbiddenVfxCues = setOf(HdVfxCueType.RANGER_WEAPON_SLASH, HdVfxCueType.RANGER_MELODY_WAVE),
            ),
            RangerMoveChoreographySpec(
                moveName = if (isMetallicMode) "Metallic Dragon Dagger Crescent Slash" else "Dragon Dagger Crescent Slash",
                targetAnimState = HdRangerAnimState.WEAPON_ATTACK,
                expectedVfxKind = VfxKind.WEAPON_ABILITY,
                requiredWeaponName = "Dragon Dagger",
                requiredWeaponMode = "Single-Hand Combat Slash Grip",
                carriageMode = WeaponCarriageMode.DAGGER_SINGLE_HAND,
                activeHandsDescription = "Right gauntlet grips Dragon Dagger hilt forward along wrist-aligned cutting plane; left fist pulls back for agile counterbalance.",
                storedEquipmentState = "Empty white hip holster (zero duplicate hilt); single canonical gold/green/silver Dragon Dagger in right hand.",
                stageBreakdown = mapOf(
                    AttackChoreographyStage.PREPARATION to "Reaches cleanly to right-hip holster and draws single Dragon Dagger.",
                    AttackChoreographyStage.ANTICIPATION to "Winds right shoulder back low-rear with Dragon Dagger blade pointing cleanly along sweep arc.",
                    AttackChoreographyStage.EXECUTION to "Lunges forward diagonally while driving the Dragon Dagger across an overhead-to-low crescent cut.",
                    AttackChoreographyStage.IMPACT_DISCHARGE to "Peak forward blade extension at anchor (0.72, 0.48) aligned with emerald crescent slash & flash.",
                    AttackChoreographyStage.FOLLOW_THROUGH to "Sweeps blade past lead knee as torso rotates cleanly with weight transfer.",
                    AttackChoreographyStage.RECOVERY to "Re-centers stance and brings guard upright smoothly.",
                ),
                expectedVfxCues = setOf(HdVfxCueType.RANGER_WEAPON_SLASH, HdVfxCueType.RANGER_IMPACT_FLASH),
                forbiddenVfxCues = setOf(HdVfxCueType.RANGER_MELODY_WAVE, HdVfxCueType.RANGER_AEGIS_BARRIER),
            ),
            RangerMoveChoreographySpec(
                moveName = if (isMetallicMode) "Metallic Dragon Dagger Melody" else "Dragon Dagger Melody",
                targetAnimState = HdRangerAnimState.UNIQUE_ABILITY,
                expectedVfxKind = VfxKind.SPECIAL,
                requiredWeaponName = "Dragon Dagger",
                requiredWeaponMode = "Two-Hand Flute-Blade Posture",
                carriageMode = WeaponCarriageMode.DAGGER_FLUTE_POSTURE,
                activeHandsDescription = "Right hand braces Dragon Dagger mouthpiece toward lower red-visored helmet vent while left fingers align cleanly along the fluted finger keys.",
                storedEquipmentState = "Empty right-hip holster; helmet visor and mouthpiece geometry remain strictly solid (zero mouth distortion).",
                stageBreakdown = mapOf(
                    AttackChoreographyStage.PREPARATION to "Squares shoulders upright and brings Dragon Dagger vertically across chest.",
                    AttackChoreographyStage.ANTICIPATION to "Elevates dagger horizontally to helmet mouthplate flute line as left fingertips set along flute vents.",
                    AttackChoreographyStage.EXECUTION to "Holds disciplined two-hand flute posture with subtle chest resonance heave ($formLabel).",
                    AttackChoreographyStage.IMPACT_DISCHARGE to "Sustained acoustic emerald shockwave radiates outward from fluted blade tips (0.66, 0.44).",
                    AttackChoreographyStage.FOLLOW_THROUGH to "Lowers flute smoothly forward in command cadence as summoning echoes clear.",
                    AttackChoreographyStage.RECOVERY to "Snaps cleanly back to ready martial Battle Idle.",
                ),
                expectedVfxCues = setOf(HdVfxCueType.RANGER_MELODY_WAVE),
                forbiddenVfxCues = setOf(HdVfxCueType.RANGER_WEAPON_SLASH, HdVfxCueType.RANGER_AEGIS_BARRIER),
            ),
            RangerMoveChoreographySpec(
                moveName = if (isMetallicMode) "Metallic Emerald Dragon Resonance" else "Emerald Dragon Resonance",
                targetAnimState = HdRangerAnimState.ULTIMATE_ABILITY,
                expectedVfxKind = VfxKind.ULTIMATE,
                requiredWeaponName = "Dragon Dagger",
                requiredWeaponMode = "Elevated Resonance Channel & Forward Surge Strike",
                carriageMode = WeaponCarriageMode.DAGGER_SINGLE_HAND,
                activeHandsDescription = "Right gauntlet raises Dragon Dagger overhead to gather emerald energy before driving forward in a full-body dragon surge.",
                storedEquipmentState = "Empty right-hip holster; Dragon Shield vents & gold trim lock cleanly without detaching.",
                stageBreakdown = mapOf(
                    AttackChoreographyStage.PREPARATION to "Drops weight deep into wide horse stance with Dragon Dagger held across chest.",
                    AttackChoreographyStage.ANTICIPATION to "Raises Dragon Dagger high above shoulder line clear of helmet crests as Dragon Shield coils.",
                    AttackChoreographyStage.EXECUTION to "Drives forward explosively along an elevated diagonal resonance trajectory.",
                    AttackChoreographyStage.IMPACT_DISCHARGE to "Sustained emerald-gold resonance eruption anchored at extended dagger tip (0.72, 0.46).",
                    AttackChoreographyStage.FOLLOW_THROUGH to "Completes sweeping strike arc with planted boots and dynamic shield shift.",
                    AttackChoreographyStage.RECOVERY to "Draws dagger back in tight martial control to Battle Idle.",
                ),
                expectedVfxCues = setOf(HdVfxCueType.RANGER_RESONANCE_SURGE, HdVfxCueType.RANGER_IMPACT_FLASH),
            ),
            RangerMoveChoreographySpec(
                moveName = "Dragon Shield Transfer",
                targetAnimState = HdRangerAnimState.BLOCK_REACTION,
                expectedVfxKind = VfxKind.SPECIAL,
                requiredWeaponName = "Dragon Shield",
                requiredWeaponMode = "Worn Chest Armor & Energy Barrier Transfer",
                carriageMode = WeaponCarriageMode.DRAGON_SHIELD_ENERGY_GUARD,
                activeHandsDescription = "Crossed or braced forearm guard angles gold Dragon Shield shoulder pauldrons forward to deflect or transfer shield energy.",
                storedEquipmentState = "Dragon Dagger remains holstered (or stably gripped at hip) with full gold Dragon Shield armor continuity intact.",
                stageBreakdown = mapOf(
                    AttackChoreographyStage.PREPARATION to "Tucks chin behind Dragon Shield collar and shifts center of gravity rear.",
                    AttackChoreographyStage.ANTICIPATION to "Angles lead shoulder and crossed forearm brace toward incoming strike.",
                    AttackChoreographyStage.EXECUTION to "Locks Dragon Shield energy barrier outward without clipping pauldrons into helmet.",
                    AttackChoreographyStage.IMPACT_DISCHARGE to "Channels emerald-gold Mystic/Dragon Shield barrier cue cleanly (never generic Aegis blue wall).",
                    AttackChoreographyStage.FOLLOW_THROUGH to "Maintains shield transfer poise as impact disperses.",
                    AttackChoreographyStage.RECOVERY to "Drops braced forearms smoothly into Battle Idle.",
                ),
                expectedVfxCues = setOf(HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK),
                forbiddenVfxCues = setOf(HdVfxCueType.RANGER_AEGIS_BARRIER),
            ),
            RangerMoveChoreographySpec(
                moveName = if (isMetallicMode) "Metallic -> Classic Dragon Guard Restore" else "Classic -> Metallic Emerald Armor Ignition",
                targetAnimState = HdRangerAnimState.MODE_TRANSFORM,
                expectedVfxKind = VfxKind.MODE_CHANGE,
                requiredWeaponName = "Dragon Dagger & Dragon Shield",
                requiredWeaponMode = if (isMetallicMode) "Metallic Armor Power-Down Shift" else "Metallic Armor Ignition",
                carriageMode = WeaponCarriageMode.DAGGER_SINGLE_HAND,
                activeHandsDescription = if (isMetallicMode) {
                    "Crosses gauntlets cleanly across Dragon Shield chest core while stepping upright to stabilize metallic sheen back to classic emerald cloth."
                } else {
                    "Raises Dragon Dagger vertically at center-line while squaring Dragon Shield stance as high-gloss Metallic Emerald Armor ignites."
                },
                storedEquipmentState = "Zero unsuited civilian state and zero live-action morphing sequence; stays 100% suited & helmeted throughout Phase 3C 32-40f target.",
                stageBreakdown = mapOf(
                    AttackChoreographyStage.PREPARATION to "Plants boots firmly on y=236/256 ground line and centers torso.",
                    AttackChoreographyStage.ANTICIPATION to "Braces Dragon Shield and chambers Dragon Dagger cleanly.",
                    AttackChoreographyStage.EXECUTION to if (isMetallicMode) {
                        "Releases outward emerald metallic shimmer layer cleanly into classic finish."
                    } else {
                        "Channels surging column of mystical emerald-gold aura across suit & helmet."
                    },
                    AttackChoreographyStage.IMPACT_DISCHARGE to "Full-suit transformation peak synced to RANGER_MODE_TRANSFORM_FLASH.",
                    AttackChoreographyStage.FOLLOW_THROUGH to "Locks newly shifted suit sheen and settles shoulders cleanly.",
                    AttackChoreographyStage.RECOVERY to "Settles directly into Battle Idle readiness.",
                ),
                expectedVfxCues = setOf(HdVfxCueType.RANGER_MODE_TRANSFORM_FLASH),
            ),
        )
    }

    val mmprGreenIdentitySpec: RangerAnimationIdentitySpec = RangerAnimationIdentitySpec(
        rangerId = "mmpr_green",
        displayName = "Tommy Oliver — MMPR Green Ranger",
        seasonTitle = "Mighty Morphin Power Rangers",
        fightingStyle = "Explosive Karateka & Agile Dragon Dagger Duelist",
        normalCombatStance = "Agile forward karate fighting stance with knees bent, closed fists tucked near Dragon Shield chest armor, and Dragon Dagger secured inside the white right-hip holster.",
        bodyLanguageAndPersonality = "Sharp, explosive, fearless karate discipline blended with theatrical Dragon Dagger command poise—rapid pivot kicks, crisp blade arcs, and composed breathing behind the red-and-gold Dragon Ranger helmet.",
        canonicalPrimaryWeapon = "Dragon Dagger (gold flute-dagger with sculpted dragon emblem and 3 green/red flute keys)",
        weaponModesAndTransitions = "Sheathed cleanly in the white right-hip holster during Dragon Kick Flurry, Idles, Defeat, and Dragon Shield Transfer; drawn cleanly in the right hand for Dragon Dagger Crescent Slash & Emerald Dragon Resonance; held horizontally in two-hand flute posture at helmet mouthplate line for Dragon Dagger Melody; ignited in-place to Metallic Emerald Armor via Mode Change.",
        sheathAndHolsterConsistencyRule = "Whenever Dragon Dagger is held in hand, the right-hip holster MUST appear empty; during unarmed Dragon Kick Flurry and Standard Idle, the dagger remains holstered with zero floating duplicate weapon.",
        fullySuitedAndHelmeted = true,
        excludesCivilianOrMorphingAnimations = true,
        signatureTechniques = listOf(
            "Dragon Kick Flurry (unarmed agile spinning/roundhouse martial kicks)",
            "Dragon Dagger Crescent Slash (single-hand right grip diagonal cutting arc)",
            "Dragon Dagger Melody (two-hand horizontal flute-blade summoning posture)",
            "Emerald Dragon Resonance (overhead dagger charge into forward emerald dragon surge)",
            "Dragon Shield Transfer (gold Dragon Shield armored barrier/transfer guard)",
            "Metallic Emerald Armor Ignition (classic -> metallic in-place mode transition; Phase 3C 32-40f target)",
        ),
        moveChoreographyContracts = buildMmprGreenMoveContracts(isMetallicMode = false),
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

    val mmprGreenMetallicIdentitySpec: RangerAnimationIdentitySpec = RangerAnimationIdentitySpec(
        rangerId = "suit_mmpr_green_metallic",
        displayName = "Tommy Oliver — MMPR Green Ranger (Metallic Armor)",
        seasonTitle = "Mighty Morphin Power Rangers (Metallic Mode)",
        fightingStyle = "High-Output Metallic Dragon Karateka & Resonant Dagger Master",
        normalCombatStance = "Same Tommy Oliver karate silhouette & Dragon Shield posture, enhanced with high-gloss Metallic Emerald suit shimmer and saturated emerald aura.",
        bodyLanguageAndPersonality = "Preserves 100% of MMPR Green's karate weight transfer and Dragon Dagger mastery while projecting elevated high-saturation emerald aura intensity and a distinct Metallic Armor identity from Classic Green.",
        canonicalPrimaryWeapon = "Dragon Dagger & Metallic-Glazed Dragon Shield",
        weaponModesAndTransitions = "Shares canonical Dragon Dagger draw/flute/holster rules with Classic MMPR Green while distinguishing Mode Change state (`metallic -> classic` reverse transition vs `classic -> metallic` ignition).",
        sheathAndHolsterConsistencyRule = "Single Dragon Dagger tracked identically between right-hip holster and hand; high-gloss metallic green armor glaze and gold trim stay consistent on every frame.",
        fullySuitedAndHelmeted = true,
        excludesCivilianOrMorphingAnimations = true,
        signatureTechniques = listOf(
            "Metallic Dragon Kick Flurry (unarmed rapid kicks with intensified aura)",
            "Metallic Dragon Dagger Crescent Slash (high-saturation emerald dagger arc)",
            "Metallic Dragon Dagger Melody (two-hand flute-blade acoustic wave summon)",
            "Metallic Emerald Dragon Resonance (overcharged dagger resonance eruption)",
            "Dragon Shield Transfer (metallic emerald-gold shield guard)",
            "Metallic -> Classic Restore (metallic -> classic directional mode revert; Phase 3C 32-40f target)",
        ),
        moveChoreographyContracts = buildMmprGreenMoveContracts(isMetallicMode = true),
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

    val dragonzordChoreographySpec: ZordAnimationChoreographySpec = ZordAnimationChoreographySpec(
        zordId = "zord_dragonzord",
        displayName = "Dragonzord",
        seasonTitle = "Mighty Morphin Power Rangers",
        physicalSilhouetteAndIdentity = "TV-canon emerald/charcoal mechanical sea-dragon Kaiju with T-crowned sensor crest, articulated horned jaw, gold V-shaped chest reactor plate, ten-tube finger-missile gauntlets, thick spiked spine, and segmented steel drill-tipped tail.",
        stageAnchorContract = "Bottom center pivot ground-pinned at y=238/256 (0.9296875f) with scale 1.18f; non-attacking states (Idle, Battle Stance, Walk, Defeat) carry zero attack-impact flags, and Movement Walk locks anchorY strictly to floor groundAlignY.",
        stateChoreographyContracts = listOf(
            ZordMoveChoreographySpec(
                moveName = "Mechanical Sea-Dragon Idle",
                targetAnimState = HdZordAnimState.IDLE_MECHANICAL,
                physicalActionSummary = "Heavy hydraulic chest breathing, slight tail counter-balance sway, locked floor stance.",
                expectedVfxCues = emptySet(),
                forbiddenVfxCues = HdVfxCueType.entries.filter { it != HdVfxCueType.NONE }.toSet(),
                allowsAttackImpactFrames = false,
                anchorAlignmentRule = "Centered chassis pivot (0.50f, 0.46f), zero attack impact cues.",
            ),
            ZordMoveChoreographySpec(
                moveName = "Combat Ready & Chest Core Pulse",
                targetAnimState = HdZordAnimState.BATTLE_STANCE,
                physicalActionSummary = "Deep planted combat squat, gauntlets raised forward, tail poised for sweep or drill thrust.",
                expectedVfxCues = emptySet(),
                forbiddenVfxCues = HdVfxCueType.entries.filter { it != HdVfxCueType.NONE }.toSet(),
                allowsAttackImpactFrames = false,
                anchorAlignmentRule = "Chest core reference (0.50f, 0.48f), zero attack impact cues.",
            ),
            ZordMoveChoreographySpec(
                moveName = "Heavy Kaiju Advance Walk",
                targetAnimState = HdZordAnimState.MOVEMENT_WALK,
                physicalActionSummary = "Ponderous stomping forward march with alternating hydraulic leg lift and tail stabilization.",
                expectedVfxCues = emptySet(),
                forbiddenVfxCues = HdVfxCueType.entries.filter { it != HdVfxCueType.NONE }.toSet(),
                allowsAttackImpactFrames = false,
                anchorAlignmentRule = "Ground-contact stage anchor locked at (0.50f, 238f/256f) matching pivot.groundAlignY.",
            ),
            ZordMoveChoreographySpec(
                moveName = "Finger Missile Barrage",
                targetAnimState = HdZordAnimState.BASIC_ATTACK,
                physicalActionSummary = "Steps wide and thrusts both gauntlets forward with finger-tip missile muzzle recoil.",
                expectedVfxCues = setOf(HdVfxCueType.ZORD_ATTACK_FLASH),
                allowsAttackImpactFrames = true,
                anchorAlignmentRule = "Track finger-missile muzzle trajectory from gauntlet raise through salvo discharge.",
            ),
            ZordMoveChoreographySpec(
                moveName = "Heavy Emerald Tail Sweep",
                targetAnimState = HdZordAnimState.TAIL_ATTACK,
                physicalActionSummary = "Twists heavy torso and whips armored tail in a wide horizontal Kaiju arc.",
                expectedVfxCues = setOf(HdVfxCueType.ZORD_TAIL_SWEEP),
                allowsAttackImpactFrames = true,
                anchorAlignmentRule = "Follow sweeping tail tip across impact plane without clipping floor baseline.",
            ),
            ZordMoveChoreographySpec(
                moveName = "Spinning Drill Tail Thrust",
                targetAnimState = HdZordAnimState.DRILL_ATTACK,
                physicalActionSummary = "Coils body and drives spinning steel drill-tail straight forward into target.",
                expectedVfxCues = setOf(HdVfxCueType.ZORD_DRILL_IMPACT),
                allowsAttackImpactFrames = true,
                anchorAlignmentRule = "Align drill-tip impact frames cleanly with forward thrust peak.",
            ),
            ZordMoveChoreographySpec(
                moveName = "Concentrated Emerald Orb Burst",
                targetAnimState = HdZordAnimState.SPECIAL_ATTACK,
                physicalActionSummary = "Braces V-chest armor, gathers intense emerald core orb energy, and unleashes heavy beam burst.",
                expectedVfxCues = setOf(HdVfxCueType.ZORD_SPECIAL_FINISHER),
                allowsAttackImpactFrames = true,
                anchorAlignmentRule = "Transition anchor smoothly from chest V-core charge to extended forward burst.",
            ),
            ZordMoveChoreographySpec(
                moveName = "Armored Chassis Recoil",
                targetAnimState = HdZordAnimState.HIT_REACTION,
                physicalActionSummary = "Mechanical recoil stagger rocking shoulders back while bracing heavy boots.",
                expectedVfxCues = setOf(HdVfxCueType.ZORD_MECHANICAL_IMPACT),
                allowsAttackImpactFrames = false,
                anchorAlignmentRule = "Early recoil frames emit spark cue only; never flagged as outgoing attack impact.",
            ),
            ZordMoveChoreographySpec(
                moveName = "Taunt & Dragon Roar (Arms Raised)",
                targetAnimState = HdZordAnimState.VICTORY,
                physicalActionSummary = "Throws clawed gauntlets skyward and roars triumphantly with pulsing emerald maw/chest resonance.",
                expectedVfxCues = setOf(HdVfxCueType.ZORD_ENERGY_PULSE),
                allowsAttackImpactFrames = false,
                anchorAlignmentRule = "Roar pulse centered cleanly at maw/chest apex; isImpactFrame remains false.",
            ),
            ZordMoveChoreographySpec(
                moveName = "Reactor Power-Down Collapse",
                targetAnimState = HdZordAnimState.DEFEAT_SHUTDOWN,
                physicalActionSummary = "Drops heavily onto knees/tail as chest reactor powers down and holds last defeated frame.",
                expectedVfxCues = emptySet(),
                forbiddenVfxCues = HdVfxCueType.entries.filter { it != HdVfxCueType.NONE }.toSet(),
                allowsAttackImpactFrames = false,
                anchorAlignmentRule = "Hold-last-frame collapse with zero attack-impact cues.",
            ),
        ),
        phase3CTargetRule = "Preserve current approved frame counts across all 10 Dragonzord states (212 frames total) pending Phase 3C review.",
    )

    /**
     * Authoritative Phase 3C frame-count & transition targets recorded for pilot assets.
     * Existing Phase 3B sheets retain their verified counts until Phase 3C production runs.
     */
    val phase3CFrameTargets: List<Phase3CFrameTargetSpec> = listOf(
        Phase3CFrameTargetSpec(
            entityId = "mmpr_green",
            stateKey = HdRangerAnimState.COMBO_SEQUENCE.stateKey,
            phase3AActualFrames = 20,
            phase3CTargetDescription = "MMPR Green combo: 24-32 frames",
            minTargetFrames = 24,
            maxTargetFrames = 32,
            notes = "Expand Dragon Power Combo Assault from 20 frames into full multi-beat 24-32 frame choreography.",
        ),
        Phase3CFrameTargetSpec(
            entityId = "suit_mmpr_green_metallic",
            stateKey = HdRangerAnimState.COMBO_SEQUENCE.stateKey,
            phase3AActualFrames = 20,
            phase3CTargetDescription = "MMPR Green Metallic combo: 24-32 frames",
            minTargetFrames = 24,
            maxTargetFrames = 32,
            notes = "Expand Metallic Dragon Combo Assault cleanly alongside Classic MMPR Green (24-32 frames).",
        ),
        Phase3CFrameTargetSpec(
            entityId = "mmpr_green",
            stateKey = HdRangerAnimState.MODE_TRANSFORM.stateKey,
            phase3AActualFrames = 12,
            phase3CTargetDescription = "MMPR Green classic -> metallic: 32 target; up to 40",
            minTargetFrames = 32,
            maxTargetFrames = 40,
            notes = "Dedicated classic -> metallic ignition sheet (not shared reversely with metallic -> classic).",
        ),
        Phase3CFrameTargetSpec(
            entityId = "suit_mmpr_green_metallic",
            stateKey = HdRangerAnimState.MODE_TRANSFORM.stateKey,
            phase3AActualFrames = 12,
            phase3CTargetDescription = "MMPR Green metallic -> classic: 32 target; up to 40",
            minTargetFrames = 32,
            maxTargetFrames = 40,
            notes = "Dedicated metallic -> classic reverse transition sheet (distinguished from classic -> metallic).",
        ),
        Phase3CFrameTargetSpec(
            entityId = "mmpr_green",
            stateKey = HdRangerAnimState.DEFEAT.stateKey,
            phase3AActualFrames = 12,
            phase3CTargetDescription = "MMPR Green defeat: At least 16 frames",
            minTargetFrames = 16,
            maxTargetFrames = null,
            notes = "Expand Dragon Power Defeat Collapse from 12 frames to >= 16 frames with hold-last-frame.",
        ),
        Phase3CFrameTargetSpec(
            entityId = "suit_mmpr_green_metallic",
            stateKey = HdRangerAnimState.DEFEAT.stateKey,
            phase3AActualFrames = 12,
            phase3CTargetDescription = "MMPR Green Metallic defeat: At least 16 frames",
            minTargetFrames = 16,
            maxTargetFrames = null,
            notes = "Expand Metallic Emerald Defeat Collapse from 12 frames to >= 16 frames with hold-last-frame.",
        ),
        Phase3CFrameTargetSpec(
            entityId = "zord_dragonzord",
            stateKey = "*",
            phase3AActualFrames = 212,
            phase3CTargetDescription = "Dragonzord existing states: Preserve current approved counts pending Phase 3C review",
            minTargetFrames = 212,
            maxTargetFrames = 212,
            preserveCurrentApprovedCount = true,
            notes = "All 10 Dragonzord sequences (16/16/20/20/24/24/32/16/24/20 = 212 frames) preserved pending Phase 3C review.",
        ),
    )

    private val specsByRangerId: Map<String, RangerAnimationIdentitySpec> = linkedMapOf(
        magnaDefenderIdentitySpec.rangerId to magnaDefenderIdentitySpec,
        mmprGreenIdentitySpec.rangerId to mmprGreenIdentitySpec,
        mmprGreenMetallicIdentitySpec.rangerId to mmprGreenMetallicIdentitySpec,
    )

    private val zordSpecsByZordId: Map<String, ZordAnimationChoreographySpec> = mapOf(
        dragonzordChoreographySpec.zordId to dragonzordChoreographySpec,
    )

    fun specForRanger(rangerId: String): RangerAnimationIdentitySpec? = specsByRangerId[rangerId]

    fun specForZord(zordId: String): ZordAnimationChoreographySpec? = zordSpecsByZordId[zordId]

    fun phase3CTargetsForEntity(entityId: String): List<Phase3CFrameTargetSpec> =
        phase3CFrameTargets.filter { it.entityId == entityId }

    fun allRegisteredIdentitySpecs(): List<RangerAnimationIdentitySpec> = specsByRangerId.values.toList()
}

