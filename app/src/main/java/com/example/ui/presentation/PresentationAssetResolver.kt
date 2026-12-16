package com.example.ui.presentation

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.model.GameCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.ui.hd2d.ApprovedRangerArtworkRegistry
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.hd2d.anim.HdCharacterAnimPackage
import com.example.ui.hd2d.anim.HdEnemyAnimState
import com.example.ui.hd2d.anim.HdEntityClass
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdSpriteAtlasStore
import com.example.ui.hd2d.anim.HdZordAnimState
import com.example.ui.theme.MorphinGold
import java.util.concurrent.ConcurrentHashMap

/**
 * Fallback tier actually resolved for a subject, preserving full auditability and allowing
 * drop-in future artwork or animation upgrades via [PresentationAssetRegistry].
 */
enum class PresentationAssetTier {
    /** Tier 1: Approved dedicated sprite-sheet animation package (e.g. 68 Ranger/suit packages, Zord/MMB boss packages). */
    DEDICATED_ANIMATION_PACKAGE,

    /** Tier 2: Existing approved sprite animation using fallback state within its registered package. */
    FALLBACK_ANIMATION_STATE,

    /** Tier 3: Existing approved static drawable artwork with cinematic framing, lighting, and VFX. */
    APPROVED_STATIC_ARTWORK,

    /** Tier 4: Safe presentation emblem/icon fallback using existing approved project visual primitives. */
    SAFE_PRESENTATION_FALLBACK,
}

/**
 * Resolved visual asset descriptor for a Living Graphic Novel stage subject.
 */
data class ResolvedPresentationAsset(
    val subject: PresentationSubjectRef,
    val tier: PresentationAssetTier,
    val animPackage: HdCharacterAnimPackage? = null,
    val resolvedStateKey: String? = null,
    @param:DrawableRes val staticDrawableRes: Int = 0,
    val drawScaleX: Float = 1f,
    val drawScaleY: Float = 1f,
    val isAuricOversized: Boolean = false,
    val accentColor: Color = MorphinGold,
    val isSuitedAndHelmetedVerified: Boolean = true,
) {
    /** Atlas drawable IDs strictly needed for the single resolved state (for lazy loading). */
    val requiredAtlasResIds: List<Int>
        get() {
            val pkg = animPackage ?: return emptyList()
            val key = resolvedStateKey ?: pkg.defaultIdleStateKey
            val seq = pkg.sequenceFor(key)
            val id = seq.atlas.drawableRes
            return if (id != 0) listOf(id) else emptyList()
        }
}

/**
 * Audit report verifying whether a participating Ranger (and optional alternate suit / weapon)
 * has verified individual victory and roll-call sprite-sheet assets or requires graceful fallback.
 */
data class RangerVictoryAssetAudit(
    val rangerId: String,
    val canonicalRangerId: String,
    val displayName: String,
    val suitFormId: String?,
    val alternateWeaponId: String?,
    val weaponDisplayName: String?,
    @param:DrawableRes val weaponDrawableRes: Int = 0,
    val hasRegisteredAnimPackage: Boolean,
    val hasVerifiedVictoryAnimation: Boolean,
    val hasVerifiedRollCallAnimation: Boolean,
    val resolvedVictoryStateKey: String?,
    val resolvedRollCallStateKey: String?,
    val fallbackTier: PresentationAssetTier,
    val isSuitedAndHelmetedVerified: Boolean,
    val missingAssetReason: String? = null,
)

/**
 * Drop-in runtime registration point so future Zord, villain, weapon, item, or Ranger art/animation
 * updates can be registered without rewriting the Living Graphic Novel engine.
 */
object PresentationAssetRegistry {
    private val customStaticOverrides = ConcurrentHashMap<String, Int>()
    private val customPackageOverrides = ConcurrentHashMap<String, HdCharacterAnimPackage>()

    private fun keyOf(kind: PresentationSubjectKind, entityId: String): String =
        "${kind.name}:${entityId.lowercase()}"

    fun registerStaticArtwork(
        kind: PresentationSubjectKind,
        entityId: String,
        @DrawableRes drawableRes: Int,
    ) {
        if (drawableRes != 0) {
            customStaticOverrides[keyOf(kind, entityId)] = drawableRes
        }
    }

    fun registerAnimationPackage(
        kind: PresentationSubjectKind,
        entityId: String,
        animPackage: HdCharacterAnimPackage,
    ) {
        customPackageOverrides[keyOf(kind, entityId)] = animPackage
    }

    fun resolveStaticOverride(kind: PresentationSubjectKind, entityId: String): Int =
        customStaticOverrides[keyOf(kind, entityId)] ?: 0

    fun resolvePackageOverride(kind: PresentationSubjectKind, entityId: String): HdCharacterAnimPackage? =
        customPackageOverrides[keyOf(kind, entityId)]

    fun clearAll() {
        customStaticOverrides.clear()
        customPackageOverrides.clear()
    }
}

/**
 * Presentation-owned lazy resource lease.
 *
 * Loads ONLY the specific sprite-sheet atlases required by the active presentation beat and
 * releases ONLY atlases that were newly acquired by this lease (never evicting atlases that
 * combat or another system already held resident in [HdSpriteAtlasStore]).
 */
class PresentationResourceLease(val presentationId: String) {
    private val ownedAtlasIds = linkedSetOf<Int>()
    @Volatile
    private var released = false

    val isReleased: Boolean get() = released
    val acquiredAtlasIds: Set<Int> get() = synchronized(ownedAtlasIds) { ownedAtlasIds.toSet() }

    /**
     * Lazily loads the single atlas required by [asset] if initialized, recording ownership
     * so [release] cleans up presentation-owned resources cleanly.
     */
    fun acquireForAsset(asset: ResolvedPresentationAsset) {
        if (released || !HdSpriteAtlasStore.isInitialized()) return
        val ids = asset.requiredAtlasResIds
        if (ids.isEmpty()) return
        val beforeCount = HdSpriteAtlasStore.telemetry().loadedAtlasCount
        ids.forEach { resId ->
            val beforeMisses = HdSpriteAtlasStore.telemetry().cacheMisses
            HdSpriteAtlasStore.loadAtlas(resId)
            val afterMisses = HdSpriteAtlasStore.telemetry().cacheMisses
            if (afterMisses > beforeMisses || beforeCount == 0) {
                synchronized(ownedAtlasIds) {
                    ownedAtlasIds.add(resId)
                }
            }
        }
    }

    fun release() {
        if (released) return
        released = true
        val toRelease = synchronized(ownedAtlasIds) {
            val copy = ownedAtlasIds.toList()
            ownedAtlasIds.clear()
            copy
        }
        if (!HdSpriteAtlasStore.isInitialized()) return
        toRelease.forEach { resId ->
            HdSpriteAtlasStore.releaseAtlas(resId)
        }
    }
}

/**
 * Authoritative asset and animation state resolver for the Living Graphic Novel System.
 *
 * Enforces:
 * - All 68 registered Ranger & approved alternate-suit packages resolve dynamically by identity.
 * - Dedicated [HdRangerAnimState.ENTRANCE] and [HdRangerAnimState.ROLL_CALL] states are used when registered.
 * - Strict Suited & Helmeted Rule: NEVER resolves civilian Ranger art or human-to-Ranger morphs.
 * - Uniform non-Auric character sizing via [HdSpriteAnimationRegistry.resolveRangerDrawScale].
 * - Full 4-tier fallback hierarchy for Zords, Megazords, Villains/Bosses, Weapons, Items, Mentors, and Vehicles.
 */
object PresentationAssetResolver {

    /**
     * Exact suit-to-suit Mode Change packages that are verified fully suited & helmeted
     * (never civilian-to-Ranger morphs).
     */
    private val verifiedSuitedModeTransformEntities: Set<String> = setOf(
        "mmpr_red",
        "suit_mmpr_red_dragon_shield",
        "mmpr_blue",
        "suit_mmpr_blue_metallic",
        "mmpr_pink",
        "suit_mmpr_pink_metallic",
        "mmpr_white",
        "suit_mmpr_white_metallic",
        "mmpr_green",
        "suit_mmpr_green_metallic",
        "ninja_crimson",
        "suit_ninja_crimson_plate",
        "ninja_navy",
        "suit_ninja_navy_plate",
        "ninja_green",
        "ninja_green_super",
        "lost_galaxy_green",
        "lost_galaxy_green_orion",
        "mystic_red",
        "mystic_red_battlizer",
        "suit_mystic_red_battlizer",
        "suit_mystic_red_legend",
        "mystic_blue",
        "suit_mystic_blue_legend",
        "mystic_green",
        "suit_mystic_green_legend",
        "mystic_gold",
        "mystic_gold_ancient",
        "time_force_pink",
        "suit_time_force_pink_vector_cycle",
    )

    private val forbiddenCivilianTokens: Set<String> = setOf(
        "civilian",
        "unmorphed",
        "human_form",
        "morph_sequence",
        "civilian_to_ranger",
    )

    /**
     * Validates that a Ranger presentation request complies with the mandatory Suited & Helmeted rule.
     */
    fun isSuitedHelmetedStateAllowed(
        entityId: String,
        requestedStateKey: String?,
    ): Boolean {
        val lowerId = entityId.lowercase()
        if (forbiddenCivilianTokens.any { it in lowerId }) return false
        val lowerState = requestedStateKey?.lowercase().orEmpty()
        if (forbiddenCivilianTokens.any { it in lowerState }) return false
        if (requestedStateKey == HdRangerAnimState.MODE_TRANSFORM.stateKey) {
            return lowerId in verifiedSuitedModeTransformEntities
        }
        return true
    }

    /**
     * Resolves a subject reference through the 4-tier fallback hierarchy.
     */
    fun resolve(
        subject: PresentationSubjectRef,
        preferredStateOverride: String? = null,
    ): ResolvedPresentationAsset {
        val desiredState = preferredStateOverride ?: subject.preferredAnimStateKey
        return when (subject.kind) {
            PresentationSubjectKind.RANGER -> resolveRanger(subject, desiredState)
            PresentationSubjectKind.ZORD -> resolveZord(subject, desiredState)
            PresentationSubjectKind.VILLAIN_OR_BOSS -> resolveVillainOrBoss(subject, desiredState)
            PresentationSubjectKind.WEAPON -> resolveWeapon(subject)
            PresentationSubjectKind.MENTOR_OR_NPC -> resolveMentor(subject)
            PresentationSubjectKind.VEHICLE_OR_SHUTTLE -> resolveVehicleOrShuttle(subject)
            PresentationSubjectKind.ITEM_OR_REWARD,
            PresentationSubjectKind.ENVIRONMENTAL_OBJECT,
            -> resolveStaticOrFallback(subject)
        }
    }

    private fun resolveRanger(
        subject: PresentationSubjectRef,
        desiredState: String?,
    ): ResolvedPresentationAsset {
        // Normalize any legacy/story civilian alias (e.g. "kendrix_civilian") to her approved suited Ranger ID
        // so Rangers ALWAYS remain fully suited and helmeted across every presentation.
        val canonicalRangerId = when (subject.entityId.lowercase()) {
            "kendrix_civilian" -> "lost_galaxy_phoenix"
            else -> subject.entityId
        }
        val rangerDef = GameCatalog.getRanger(canonicalRangerId)
        val accent = rangerDef?.color ?: subject.accentColor
        val isAuric = canonicalRangerId.equals("zeo_auric", ignoreCase = true)

        // 1. Check custom runtime override or authoritative HdSpriteAnimationRegistry (68 packages)
        val pkg = PresentationAssetRegistry.resolvePackageOverride(PresentationSubjectKind.RANGER, canonicalRangerId)
            ?: HdSpriteAnimationRegistry.resolveRangerPackage(
                rangerId = canonicalRangerId,
                suitFormId = subject.suitFormId,
                equippedAlternateWeaponId = subject.alternateWeaponId,
            )
            ?: HdSpriteAnimationRegistry.allPackages().firstOrNull { candidate ->
                candidate.entityClass == HdEntityClass.RANGER &&
                    (candidate.entityId.equals(canonicalRangerId, ignoreCase = true) ||
                        (!subject.suitFormId.isNullOrBlank() && candidate.variantId.equals(subject.suitFormId, ignoreCase = true)))
            }

        if (pkg != null) {
            val safeDesired = if (isSuitedHelmetedStateAllowed(pkg.entityId, desiredState)) {
                desiredState
            } else {
                HdRangerAnimState.ROLL_CALL.stateKey
            }
            val (resolvedKey, exactMatch) = pickRangerStateWithFallback(pkg, safeDesired)
            val (scaleX, scaleY) = HdSpriteAnimationRegistry.resolveRangerDrawScale(pkg)
            return ResolvedPresentationAsset(
                subject = subject.copy(entityId = canonicalRangerId),
                tier = if (exactMatch) PresentationAssetTier.DEDICATED_ANIMATION_PACKAGE else PresentationAssetTier.FALLBACK_ANIMATION_STATE,
                animPackage = pkg,
                resolvedStateKey = resolvedKey,
                staticDrawableRes = ApprovedRangerArtworkRegistry.resolveForRanger(canonicalRangerId, subject.suitFormId)?.spriteDrawableRes ?: 0,
                drawScaleX = if (isAuric) scaleX * 1.18f else scaleX,
                drawScaleY = if (isAuric) scaleY * 1.18f else scaleY,
                isAuricOversized = isAuric,
                accentColor = accent,
                isSuitedAndHelmetedVerified = true,
            )
        }

        // 2. Fallback to approved static suited Ranger Option B sprite
        val staticRes = PresentationAssetRegistry.resolveStaticOverride(PresentationSubjectKind.RANGER, canonicalRangerId)
            .takeIf { it != 0 }
            ?: ApprovedRangerArtworkRegistry.resolveForRanger(canonicalRangerId, subject.suitFormId)?.spriteDrawableRes
            ?: subject.fallbackDrawableRes

        return ResolvedPresentationAsset(
            subject = subject.copy(entityId = canonicalRangerId),
            tier = if (staticRes != 0) PresentationAssetTier.APPROVED_STATIC_ARTWORK else PresentationAssetTier.SAFE_PRESENTATION_FALLBACK,
            staticDrawableRes = staticRes,
            drawScaleX = if (isAuric) 1.18f else 1f,
            drawScaleY = if (isAuric) 1.18f else 1f,
            isAuricOversized = isAuric,
            accentColor = accent,
            isSuitedAndHelmetedVerified = true,
        )
    }

    /**
     * Picks the exact requested Ranger state if present in [pkg.sequences] (including dedicated
     * [HdRangerAnimState.ENTRANCE] and [HdRangerAnimState.ROLL_CALL]), otherwise degrades cleanly
     * along a safe presentation fallback chain without inventing or substituting another Ranger's sheets.
     */
    fun pickRangerStateWithFallback(
        pkg: HdCharacterAnimPackage,
        desiredStateKey: String?,
    ): Pair<String, Boolean> {
        fun hasState(key: String): Boolean =
            pkg.sequences.containsKey(key) || pkg.synthesizedSequences.containsKey(key)

        if (!desiredStateKey.isNullOrBlank() && hasState(desiredStateKey)) {
            return desiredStateKey to true
        }
        val fallbackOrder = when (desiredStateKey) {
            HdRangerAnimState.ENTRANCE.stateKey -> listOf(
                HdRangerAnimState.ROLL_CALL.stateKey,
                HdRangerAnimState.BATTLE_IDLE.stateKey,
                HdRangerAnimState.STANDARD_IDLE.stateKey,
            )
            HdRangerAnimState.ROLL_CALL.stateKey -> listOf(
                HdRangerAnimState.VICTORY.stateKey,
                HdRangerAnimState.BATTLE_IDLE.stateKey,
                HdRangerAnimState.STANDARD_IDLE.stateKey,
            )
            HdRangerAnimState.VICTORY.stateKey -> listOf(
                HdRangerAnimState.ROLL_CALL.stateKey,
                HdRangerAnimState.BATTLE_IDLE.stateKey,
                HdRangerAnimState.STANDARD_IDLE.stateKey,
            )
            HdRangerAnimState.MODE_TRANSFORM.stateKey -> listOf(
                HdRangerAnimState.UNIQUE_ABILITY.stateKey,
                HdRangerAnimState.ROLL_CALL.stateKey,
                HdRangerAnimState.BATTLE_IDLE.stateKey,
            )
            else -> listOf(
                HdRangerAnimState.BATTLE_IDLE.stateKey,
                HdRangerAnimState.STANDARD_IDLE.stateKey,
                HdRangerAnimState.VICTORY.stateKey,
            )
        }
        for (candidate in fallbackOrder) {
            if (hasState(candidate)) return candidate to false
        }
        return pkg.defaultIdleStateKey to false
    }

    /**
     * Verifies whether [rangerId] (with optional [suitFormId] and [alternateWeaponId]) has
     * dedicated drawn [HdRangerAnimState.VICTORY] and [HdRangerAnimState.ROLL_CALL] sprite sheets,
     * character-specific weapon artwork, and full Suited & Helmeted compliance.
     *
     * Never fabricates a show-accurate pose if a Ranger lacks verified victory art; instead reports
     * [RangerVictoryAssetAudit.hasVerifiedVictoryAnimation] = false with an explicit reason so
     * presentation degrades cleanly to approved suited static/fallback artwork.
     */
    fun auditRangerVictoryAsset(
        rangerId: String,
        suitFormId: String? = null,
        alternateWeaponId: String? = null,
    ): RangerVictoryAssetAudit {
        val canonicalId = when (rangerId.lowercase()) {
            "kendrix_civilian" -> "lost_galaxy_phoenix"
            else -> rangerId
        }
        val rangerDef = GameCatalog.getRangerOrStoryTemplate(canonicalId)
        val displayName = rangerDef?.name ?: canonicalId
        val isSuitedAllowed = isSuitedHelmetedStateAllowed(canonicalId, HdRangerAnimState.VICTORY.stateKey)

        val pkg = PresentationAssetRegistry.resolvePackageOverride(PresentationSubjectKind.RANGER, canonicalId)
            ?: HdSpriteAnimationRegistry.resolveRangerPackage(
                rangerId = canonicalId,
                suitFormId = suitFormId,
                equippedAlternateWeaponId = alternateWeaponId,
            )
            ?: HdSpriteAnimationRegistry.allPackages().firstOrNull { candidate ->
                candidate.entityClass == HdEntityClass.RANGER &&
                    (candidate.entityId.equals(canonicalId, ignoreCase = true) ||
                        (!suitFormId.isNullOrBlank() && candidate.variantId.equals(suitFormId, ignoreCase = true)))
            }

        val hasDrawnVictory = pkg != null &&
            (pkg.sequences[HdRangerAnimState.VICTORY.stateKey]?.atlas?.drawableRes ?: 0) != 0
        val hasDrawnRollCall = pkg != null &&
            (pkg.sequences[HdRangerAnimState.ROLL_CALL.stateKey]?.atlas?.drawableRes ?: 0) != 0

        val resolvedVictory = resolve(
            subject = PresentationSubjectRef(
                kind = PresentationSubjectKind.RANGER,
                entityId = canonicalId,
                displayName = displayName,
                suitFormId = suitFormId,
                alternateWeaponId = alternateWeaponId,
                accentColor = rangerDef?.color ?: MorphinGold,
                preferredAnimStateKey = HdRangerAnimState.VICTORY.stateKey,
            ),
            preferredStateOverride = HdRangerAnimState.VICTORY.stateKey,
        )
        val resolvedRollCallKey = pkg?.let {
            pickRangerStateWithFallback(it, HdRangerAnimState.ROLL_CALL.stateKey).first
        }

        val sigWeapon = SignatureWeaponCatalog.allWeapons.firstOrNull {
            it.rangerId.equals(canonicalId, ignoreCase = true)
        }
        val weaponName = when {
            !alternateWeaponId.isNullOrBlank() -> when (alternateWeaponId.lowercase()) {
                "time_force_pink_v5", "v5_blaster" -> "V-5 Blaster"
                else -> alternateWeaponId
                    .removePrefix("${canonicalId}_")
                    .split('_')
                    .filter { it.isNotBlank() }
                    .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
                    .ifBlank { sigWeapon?.name }
            }
            sigWeapon != null -> sigWeapon.name
            else -> null
        }
        val weaponDrawableRes = ApprovedRangerArtworkRegistry.resolveForWeapon(canonicalId)?.weaponDrawableRes ?: 0

        val missingReason = when {
            !isSuitedAllowed -> "Requested Ranger identity violates Suited & Helmeted rule."
            pkg == null -> "No registered HD animation package found for '$canonicalId'; using approved static/emblem fallback."
            !hasDrawnVictory -> "No verified individual victory sprite sheet registered for '$canonicalId'; using fallback stance."
            else -> null
        }

        return RangerVictoryAssetAudit(
            rangerId = rangerId,
            canonicalRangerId = canonicalId,
            displayName = displayName,
            suitFormId = suitFormId,
            alternateWeaponId = alternateWeaponId,
            weaponDisplayName = weaponName,
            weaponDrawableRes = weaponDrawableRes,
            hasRegisteredAnimPackage = pkg != null,
            hasVerifiedVictoryAnimation = hasDrawnVictory && isSuitedAllowed,
            hasVerifiedRollCallAnimation = hasDrawnRollCall && isSuitedAllowed,
            resolvedVictoryStateKey = resolvedVictory.resolvedStateKey,
            resolvedRollCallStateKey = resolvedRollCallKey,
            fallbackTier = resolvedVictory.tier,
            isSuitedAndHelmetedVerified = isSuitedAllowed && resolvedVictory.isSuitedAndHelmetedVerified,
            missingAssetReason = missingReason,
        )
    }

    private fun resolveZord(
        subject: PresentationSubjectRef,
        desiredState: String?,
    ): ResolvedPresentationAsset {
        val zordDef = GameCatalog.getZord(subject.entityId)
        val accent = zordDef?.color ?: subject.accentColor
        val pkg = PresentationAssetRegistry.resolvePackageOverride(PresentationSubjectKind.ZORD, subject.entityId)
            ?: HdSpriteAnimationRegistry.resolveZordPackage(subject.entityId, subject.zordFormId)

        if (pkg != null) {
            val wanted = desiredState ?: HdZordAnimState.BATTLE_STANCE.stateKey
            val exact = pkg.sequences.containsKey(wanted) || pkg.synthesizedSequences.containsKey(wanted)
            val resolved = if (exact) wanted else pkg.defaultCombatIdleStateKey
            return ResolvedPresentationAsset(
                subject = subject,
                tier = if (exact) PresentationAssetTier.DEDICATED_ANIMATION_PACKAGE else PresentationAssetTier.FALLBACK_ANIMATION_STATE,
                animPackage = pkg,
                resolvedStateKey = resolved,
                staticDrawableRes = OverhaulPipelineCatalog.resolveForZord(subject.entityId, subject.zordFormId)?.spriteDrawableRes ?: 0,
                drawScaleX = pkg.pivot.referenceScale,
                drawScaleY = pkg.pivot.referenceScale,
                accentColor = accent,
            )
        }

        val staticRes = PresentationAssetRegistry.resolveStaticOverride(PresentationSubjectKind.ZORD, subject.entityId)
            .takeIf { it != 0 }
            ?: OverhaulPipelineCatalog.resolveForZord(subject.entityId, subject.zordFormId)?.spriteDrawableRes
            ?: subject.fallbackDrawableRes

        return ResolvedPresentationAsset(
            subject = subject,
            tier = if (staticRes != 0) PresentationAssetTier.APPROVED_STATIC_ARTWORK else PresentationAssetTier.SAFE_PRESENTATION_FALLBACK,
            staticDrawableRes = staticRes,
            accentColor = accent,
        )
    }

    private fun resolveVillainOrBoss(
        subject: PresentationSubjectRef,
        desiredState: String?,
    ): ResolvedPresentationAsset {
        val pkg = PresentationAssetRegistry.resolvePackageOverride(PresentationSubjectKind.VILLAIN_OR_BOSS, subject.entityId)
            ?: HdSpriteAnimationRegistry.resolveEnemyPackage(
                enemyId = subject.entityId,
                enemyName = subject.displayName,
                codexKey = subject.entityId,
                isGiant = subject.isGiant,
            )
        if (pkg != null) {
            val wanted = desiredState ?: HdEnemyAnimState.INTRO_TAUNT.stateKey
            val exact = pkg.sequences.containsKey(wanted) || pkg.synthesizedSequences.containsKey(wanted)
            val resolved = when {
                exact -> wanted
                pkg.sequences.containsKey(HdEnemyAnimState.ALERT_READY.stateKey) -> HdEnemyAnimState.ALERT_READY.stateKey
                else -> pkg.defaultCombatIdleStateKey
            }
            return ResolvedPresentationAsset(
                subject = subject,
                tier = if (exact) PresentationAssetTier.DEDICATED_ANIMATION_PACKAGE else PresentationAssetTier.FALLBACK_ANIMATION_STATE,
                animPackage = pkg,
                resolvedStateKey = resolved,
                drawScaleX = pkg.pivot.referenceScale,
                drawScaleY = pkg.pivot.referenceScale,
                accentColor = subject.accentColor,
            )
        }

        val customStatic = PresentationAssetRegistry.resolveStaticOverride(PresentationSubjectKind.VILLAIN_OR_BOSS, subject.entityId)
            .takeIf { it != 0 }
            ?: when (subject.entityId.lowercase()) {
                "dark_fortress_dreadnought" -> R.drawable.img_enemy_dark_fortress_dreadnought
                "mutated_dreadnought_titan" -> R.drawable.img_enemy_mutated_dreadnought_titan
                "dread_general_vexor" -> R.drawable.img_enemy_prime_dread_general_vexor_option_b
                "archon_malakor" -> R.drawable.img_enemy_prime_archon_malakor_option_b
                "grid_anomaly_guardian", "enemy_enforcer" -> R.drawable.img_enemy_prime_grid_anomaly_guardian_option_b
                else -> OverhaulPipelineCatalog.resolveForEnemy(
                    enemyKey = subject.entityId,
                    enemyName = subject.displayName,
                )?.spriteDrawableRes ?: subject.fallbackDrawableRes
            }

        return ResolvedPresentationAsset(
            subject = subject,
            tier = if (customStatic != 0) PresentationAssetTier.APPROVED_STATIC_ARTWORK else PresentationAssetTier.SAFE_PRESENTATION_FALLBACK,
            staticDrawableRes = customStatic,
            accentColor = subject.accentColor,
        )
    }

    private fun resolveWeapon(subject: PresentationSubjectRef): ResolvedPresentationAsset {
        val weaponSpec = SignatureWeaponCatalog.allWeapons.firstOrNull {
            it.id.equals(subject.entityId, ignoreCase = true) ||
                it.rangerId.equals(subject.entityId, ignoreCase = true)
        }
        val rangerId = weaponSpec?.rangerId ?: subject.entityId
        val approvedWeapon = ApprovedRangerArtworkRegistry.resolveForWeapon(rangerId)
        val staticRes = PresentationAssetRegistry.resolveStaticOverride(PresentationSubjectKind.WEAPON, subject.entityId)
            .takeIf { it != 0 }
            ?: approvedWeapon?.weaponDrawableRes
            ?: subject.fallbackDrawableRes
        return ResolvedPresentationAsset(
            subject = subject,
            tier = if (staticRes != 0) PresentationAssetTier.APPROVED_STATIC_ARTWORK else PresentationAssetTier.SAFE_PRESENTATION_FALLBACK,
            staticDrawableRes = staticRes,
            accentColor = weaponSpec?.accentColor ?: subject.accentColor,
        )
    }

    private fun resolveMentor(subject: PresentationSubjectRef): ResolvedPresentationAsset {
        val staticRes = PresentationAssetRegistry.resolveStaticOverride(PresentationSubjectKind.MENTOR_OR_NPC, subject.entityId)
            .takeIf { it != 0 }
            ?: when (subject.entityId.lowercase()) {
                "master_kaku_downed" -> R.drawable.img_mentor_master_kaku_downed
                "master_kaku" -> R.drawable.img_mentor_master_kaku_option_b
                "alpha_5" -> R.drawable.img_mentor_alpha5
                else -> subject.fallbackDrawableRes
            }
        return ResolvedPresentationAsset(
            subject = subject,
            tier = if (staticRes != 0) PresentationAssetTier.APPROVED_STATIC_ARTWORK else PresentationAssetTier.SAFE_PRESENTATION_FALLBACK,
            staticDrawableRes = staticRes,
            accentColor = subject.accentColor,
        )
    }

    private fun resolveVehicleOrShuttle(subject: PresentationSubjectRef): ResolvedPresentationAsset {
        val staticRes = PresentationAssetRegistry.resolveStaticOverride(PresentationSubjectKind.VEHICLE_OR_SHUTTLE, subject.entityId)
            .takeIf { it != 0 }
            ?: when (subject.entityId.lowercase()) {
                "civilian_rescue_shuttle" -> R.drawable.img_zord_civilian_rescue_shuttle
                else -> subject.fallbackDrawableRes
            }
        return ResolvedPresentationAsset(
            subject = subject,
            tier = if (staticRes != 0) PresentationAssetTier.APPROVED_STATIC_ARTWORK else PresentationAssetTier.SAFE_PRESENTATION_FALLBACK,
            staticDrawableRes = staticRes,
            accentColor = subject.accentColor,
        )
    }

    private fun resolveStaticOrFallback(subject: PresentationSubjectRef): ResolvedPresentationAsset {
        val staticRes = PresentationAssetRegistry.resolveStaticOverride(subject.kind, subject.entityId)
            .takeIf { it != 0 }
            ?: when (subject.entityId.lowercase()) {
                "terra_venture" -> R.drawable.img_terra_venture_exterior
                else -> subject.fallbackDrawableRes
            }
        return ResolvedPresentationAsset(
            subject = subject,
            tier = if (staticRes != 0) PresentationAssetTier.APPROVED_STATIC_ARTWORK else PresentationAssetTier.SAFE_PRESENTATION_FALLBACK,
            staticDrawableRes = staticRes,
            accentColor = subject.accentColor,
        )
    }

    /**
     * Counts all registered Ranger + approved alternate-suit packages currently wired in
     * [HdSpriteAnimationRegistry] for diagnostic & test verification.
     */
    fun registeredRangerAndSuitPackageCount(): Int =
        HdSpriteAnimationRegistry.allPackages().count { it.entityClass == HdEntityClass.RANGER }
}
