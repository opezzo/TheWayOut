package com.example.combat.vfx.pixel

import androidx.compose.ui.geometry.Offset
import com.example.combat.vfx.VfxParticleShape
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.vfx.VfxWeaponFamily
import com.example.model.ComboVfxStyle
import com.example.model.GridPowerVfxStyle
import com.example.ui.hd2d.Hd2dWeaponStyle
import com.example.ui.hd2d.RangerEnergyMotif
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Weapon-specific blaster projectile presentation archetypes grounded in [Hd2dWeaponStyle],
 * [RangerEnergyMotif], and [GridPowerVfxStyle].
 */
enum class BlasterPresentationArchetype {
    /** Crisp directional pixel laser bolts with white-hot core, stepped tail, and 6-point impact sparks. */
    STANDARD_LASER,
    /** Twin-barrel / dual-wield blasters firing from two distinct lateral emitter origins along separate trajectories. */
    DUAL_EMITTER,
    /** Heavy cannon / launcher weapons firing wider armored plasma shells with recoil shock bars and concentric blast rings. */
    HEAVY_CANNON,
    /** Acoustic / sonic weapons emitting expanding concentric wave arcs and resonance rings along the firing vector. */
    SONIC_WAVE,
}

/**
 * Multi-origin weapon convergence choreography modes grounded in [ComboVfxStyle], team combo tiers,
 * and combined weapon definitions (Power Blaster, Zeo Power Pod Swords, Quadro Blaster, Prism Beam).
 */
enum class BeamConvergenceMode {
    /** All emitter beams fire simultaneously along distinct angular lanes and fuse on the target / convergence point. */
    SIMULTANEOUS,
    /** Emitter beams ignite in staggered sequence before locking onto the target together. */
    SEQUENTIAL,
    /** Two-stage assembly: individual feeder beams converge at a mid-stage nexus lens before erupting as a unified finisher beam into the target. */
    STAGED_NEXUS,
}

/**
 * Phase 3C.1F / 3C.3G-B1 / 3C.3G-B2 Persistent Lifecycle Integration:
 * - Differentiated Melee Weapon Slashes ([PixelWeaponSlashEffectInstance]):
 *   [VfxRenderPattern.SWORD_ARC_SLASH], [VfxRenderPattern.AXE_HEAVY_CLEAVE],
 *   [VfxRenderPattern.DAGGER_CROSS_FLURRY] (with data-driven [hitCount] scaling),
 *   [VfxRenderPattern.STAFF_SHOCK_SWING]
 * - Dedicated Caster Weapon-Tip Trail ([PixelWeaponTrailEffectInstance]):
 *   [VfxRenderPattern.WEAPON_ATTACHED_TRAIL]
 * - Dedicated Piercing Spear Thrust ([PixelSpearThrustEffectInstance]):
 *   [VfxRenderPattern.SPEAR_PIERCE_THRUST]
 * - Physical Impact Bursts ([PixelPhysicalImpactEffectInstance]):
 *   [VfxRenderPattern.MELEE_IMPACT_BURST]
 */
class PixelWeaponSlashEffectInstance(
    override val id: String,
    var origin: Offset,
    var target: Offset,
    val pattern: VfxRenderPattern,
    val primaryColor: Int,
    val secondaryColor: Int,
    val totalDuration: Float = 1.0f,
    var scale: Float = 1.0f,
    var particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
    var motifStyle: String = "global_default",
    val weaponStyle: Hd2dWeaponStyle? = null,
    val hitCount: Int = 3,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.ATTACK_PATTERN
    override val priority: Int = 10

    var elapsed: Float = 0f
        private set
    var updateCount: Int = 0
        private set

    override val isDone: Boolean
        get() = elapsed >= totalDuration

    override fun update(dt: Float) {
        elapsed += dt
        updateCount += 1
    }

    fun setProgress(progress: Float) {
        elapsed = progress.coerceIn(0f, 1f) * totalDuration
        updateCount += 1
    }

    fun updateAnchors(newOrigin: Offset, newTarget: Offset, newScale: Float = scale) {
        origin = newOrigin
        target = newTarget
        scale = newScale
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = (elapsed / totalDuration).coerceIn(0f, 1f)
        PixelCombatLiveIntegration.renderSlashToBuffer(
            buffer = buffer,
            origin = origin,
            target = target,
            pattern = pattern,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            progress = progress,
            scale = scale,
            particleShape = particleShape,
            motifStyle = motifStyle,
            hitCount = hitCount,
        )
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

/**
 * Dedicated persistent weapon-attached trail effect instance for [VfxRenderPattern.WEAPON_ATTACHED_TRAIL]
 * (covering `vfx_weapon_signature_unique` and `vfx_weapon_special_form`).
 *
 * Remains anchored to the caster's weapon tip ([weaponAnchor]) as the caster moves/attacks,
 * oriented along the attack direction toward [targetAnchor], and renders a weapon-family/style-specific
 * motion ribbon and afterimage trail rather than a generic target-centered slash circle.
 */
class PixelWeaponTrailEffectInstance(
    override val id: String,
    var weaponAnchor: Offset,
    var targetAnchor: Offset,
    val primaryColor: Int,
    val secondaryColor: Int,
    val totalDuration: Float = 1.0f,
    var scale: Float = 1.0f,
    val weaponFamily: VfxWeaponFamily = VfxWeaponFamily.SPECIAL_FORM,
    val weaponStyle: Hd2dWeaponStyle? = null,
    var particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
    var motifStyle: String = "global_default",
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.CHARACTER_ATTACHED
    override val priority: Int = 9

    var elapsed: Float = 0f
        private set
    var updateCount: Int = 0
        private set

    private val anchorHistory = ArrayDeque<Offset>(8)

    init {
        anchorHistory.addLast(weaponAnchor)
    }

    override val isDone: Boolean
        get() = elapsed >= totalDuration

    override fun update(dt: Float) {
        elapsed += dt
        updateCount += 1
    }

    fun setProgress(progress: Float) {
        elapsed = progress.coerceIn(0f, 1f) * totalDuration
        updateCount += 1
    }

    fun updateAnchors(newWeaponAnchor: Offset, newTargetAnchor: Offset, newScale: Float = scale) {
        if (anchorHistory.isEmpty() || anchorHistory.last() != newWeaponAnchor) {
            if (anchorHistory.size >= 8) {
                anchorHistory.removeFirst()
            }
            anchorHistory.addLast(newWeaponAnchor)
        }
        weaponAnchor = newWeaponAnchor
        targetAnchor = newTargetAnchor
        scale = newScale
    }

    fun trailHistorySnapshot(): List<Offset> = anchorHistory.toList()

    override fun render(buffer: PixelVfxBuffer) {
        val progress = (elapsed / totalDuration).coerceIn(0f, 1f)
        PixelCombatLiveIntegration.renderWeaponAttachedTrailToBuffer(
            buffer = buffer,
            weaponAnchor = weaponAnchor,
            targetAnchor = targetAnchor,
            trailHistory = anchorHistory.toList(),
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            progress = progress,
            scale = scale,
            weaponFamily = weaponFamily,
            weaponStyle = weaponStyle,
            particleShape = particleShape,
            motifStyle = motifStyle,
        )
    }

    override fun cancel() {
        elapsed = totalDuration
        anchorHistory.clear()
    }
}

/**
 * Dedicated persistent directional spear thrust effect instance for [VfxRenderPattern.SPEAR_PIERCE_THRUST]
 * (`vfx_phys_spear_thrust` and `vfx_weapon_spear`).
 *
 * Anchors at the caster's weapon tip ([origin]) and lunges along the directional vector toward [target]
 * with a crisp tapered piercing shaft, V-angled diamond spearhead, slipstream wake, and through-target
 * armor-piercing impact spike.
 */
class PixelSpearThrustEffectInstance(
    override val id: String,
    var origin: Offset,
    var target: Offset,
    val primaryColor: Int,
    val secondaryColor: Int,
    val totalDuration: Float = 0.85f,
    var scale: Float = 1.0f,
    var particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
    var motifStyle: String = "global_default",
    val weaponStyle: Hd2dWeaponStyle? = null,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.ATTACK_PATTERN
    override val priority: Int = 9

    var elapsed: Float = 0f
        private set
    var updateCount: Int = 0
        private set

    override val isDone: Boolean
        get() = elapsed >= totalDuration

    override fun update(dt: Float) {
        elapsed += dt
        updateCount += 1
    }

    fun setProgress(progress: Float) {
        elapsed = progress.coerceIn(0f, 1f) * totalDuration
        updateCount += 1
    }

    fun updateAnchors(newOrigin: Offset, newTarget: Offset, newScale: Float = scale) {
        origin = newOrigin
        target = newTarget
        scale = newScale
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = (elapsed / totalDuration).coerceIn(0f, 1f)
        PixelCombatLiveIntegration.renderSpearThrustToBuffer(
            buffer = buffer,
            origin = origin,
            target = target,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            progress = progress,
            scale = scale,
            particleShape = particleShape,
            motifStyle = motifStyle,
        )
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

class PixelPhysicalImpactEffectInstance(
    override val id: String,
    var center: Offset,
    val pattern: VfxRenderPattern,
    val primaryColor: Int,
    val secondaryColor: Int,
    val totalDuration: Float = 1.0f
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.IMPACT_FLASH
    override val priority: Int = 5

    var elapsed: Float = 0f
        private set
    var updateCount: Int = 0
        private set

    override val isDone: Boolean
        get() = elapsed >= totalDuration

    override fun update(dt: Float) {
        elapsed += dt
        updateCount += 1
    }

    fun setProgress(progress: Float) {
        elapsed = progress.coerceIn(0f, 1f) * totalDuration
        updateCount += 1
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = (elapsed / totalDuration).coerceIn(0f, 1f)
        PixelCombatLiveIntegration.renderImpactToBuffer(
            buffer = buffer,
            center = center,
            pattern = pattern,
            primaryColor = PixelVfxBuffer.argb(255, (primaryColor shr 16 and 0xFF), (primaryColor shr 8 and 0xFF), (primaryColor and 0xFF)),
            secondaryColor = PixelVfxBuffer.argb(255, (secondaryColor shr 16 and 0xFF), (secondaryColor shr 8 and 0xFF), (secondaryColor and 0xFF)),
            progress = progress
        )
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

class PixelEnergyBlastEffectInstance(
    override val id: String,
    val origins: List<Offset>,
    val targets: List<Offset>,
    val pattern: VfxRenderPattern,
    val primaryColor: Int,
    val secondaryColor: Int,
    val totalDuration: Float = 0.68f,
    val isSequential: Boolean = false,
    val staggerDelay: Float = 0.12f,
    val isCentralizedAoe: Boolean = false,
    val aoeCenter: Offset? = null
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.PROJECTILE_BEAM
    override val priority: Int = 8

    private var elapsed: Float = 0f
    override val isDone: Boolean
        get() = elapsed >= totalDuration

    override fun update(dt: Float) {
        elapsed += dt
    }

    fun setProgress(progress: Float) {
        elapsed = progress.coerceIn(0f, 1f) * totalDuration
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = (elapsed / totalDuration).coerceIn(0f, 1f)
        PixelCombatLiveIntegration.renderEnergyBlastToBuffer(
            buffer = buffer,
            origins = origins,
            targets = targets,
            pattern = pattern,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            progress = progress,
            isSequential = isSequential,
            staggerDelay = staggerDelay,
            isCentralizedAoe = isCentralizedAoe,
            aoeCenter = aoeCenter
        )
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

class PixelBlasterMuzzleFlashEffectInstance(
    override val id: String,
    var origin: Offset,
    val pattern: VfxRenderPattern,
    val primaryColor: Int,
    val secondaryColor: Int,
    val totalDuration: Float = 0.5f,
    var scale: Float = 1.0f,
    var weaponStyle: Hd2dWeaponStyle? = null,
    var energyMotif: RangerEnergyMotif? = null,
    var gridPowerStyle: GridPowerVfxStyle? = null,
    var target: Offset? = null,
    var motifStyle: String = "global_default",
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.IMPACT_FLASH
    override val priority: Int = 9

    private var elapsed: Float = 0f
    var updateCount: Int = 0
        private set

    override val isDone: Boolean
        get() = elapsed >= totalDuration

    override fun update(dt: Float) {
        updateCount += 1
        elapsed += dt
    }

    fun setProgress(progress: Float) {
        updateCount += 1
        elapsed = progress.coerceIn(0f, 1f) * totalDuration
    }

    fun updateAnchors(
        newOrigin: Offset,
        newTarget: Offset? = target,
        newScale: Float = scale,
    ) {
        origin = newOrigin
        target = newTarget
        scale = newScale
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = (elapsed / totalDuration).coerceIn(0f, 1f)
        PixelCombatLiveIntegration.renderBlasterMuzzleFlashToBuffer(
            buffer = buffer,
            origin = origin,
            pattern = pattern,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            progress = progress,
            scale = scale,
            weaponStyle = weaponStyle,
            energyMotif = energyMotif,
            gridPowerStyle = gridPowerStyle,
            target = target,
            motifStyle = motifStyle,
        )
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

class PixelBlasterBarrageEffectInstance(
    override val id: String,
    var origin: Offset,
    var target: Offset,
    val pattern: VfxRenderPattern = VfxRenderPattern.BLASTER_BARRAGE,
    val primaryColor: Int,
    val secondaryColor: Int,
    val totalDuration: Float = 0.56f,
    var hitCount: Int = 1,
    var scale: Float = 1.0f,
    var weaponStyle: Hd2dWeaponStyle? = null,
    var energyMotif: RangerEnergyMotif? = null,
    var gridPowerStyle: GridPowerVfxStyle? = null,
    var particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
    var motifStyle: String = "global_default",
    var origins: List<Offset> = emptyList(),
    var targets: List<Offset> = emptyList(),
    var includeMuzzleFlash: Boolean = false,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.PROJECTILE_BEAM
    override val priority: Int = 8

    private var elapsed: Float = 0f
    var updateCount: Int = 0
        private set

    // Per-bolt latched origins keyed by (pairIndex * MAX_RENDERED_HIT_COUNT + boltIndex)
    private val latchedOrigins: MutableMap<Int, Offset> = mutableMapOf()

    override val isDone: Boolean
        get() = elapsed >= totalDuration

    private fun currentProgress(): Float =
        if (totalDuration > 0f) (elapsed / totalDuration).coerceIn(0f, 1f) else 1f

    private fun syncLatchedOriginsForProgress(progress: Float) {
        val effectiveOrigins = if (origins.isNotEmpty()) origins else listOf(origin)
        val effectiveTargets = if (targets.isNotEmpty()) targets else listOf(target)
        val pairCount = maxOf(effectiveOrigins.size, effectiveTargets.size, 1)
        val normalizedBolts = PixelCombatLiveIntegration.normalizeRenderHitCount(hitCount)
        for (pairIdx in 0 until pairCount) {
            val pairOrigin = effectiveOrigins.getOrElse(pairIdx) { effectiveOrigins.firstOrNull() ?: origin }
            for (b in 0 until normalizedBolts) {
                val launchStart = PixelCombatLiveIntegration.blasterBoltLaunchStart(b, normalizedBolts)
                val key = pairIdx * PixelCombatLiveIntegration.MAX_RENDERED_HIT_COUNT + b
                if (progress >= launchStart && !latchedOrigins.containsKey(key)) {
                    latchedOrigins[key] = pairOrigin
                }
            }
        }
    }

    override fun update(dt: Float) {
        updateCount += 1
        elapsed += dt
        syncLatchedOriginsForProgress(currentProgress())
    }

    fun setProgress(progress: Float) {
        updateCount += 1
        val clamped = progress.coerceIn(0f, 1f)
        elapsed = clamped * totalDuration
        syncLatchedOriginsForProgress(clamped)
    }

    fun updateAnchors(
        newOrigin: Offset,
        newTarget: Offset,
        newScale: Float = scale,
    ) {
        val progress = currentProgress()
        syncLatchedOriginsForProgress(progress)
        origin = newOrigin
        target = newTarget
        if (origins.size <= 1) {
            origins = listOf(newOrigin)
        }
        if (targets.size <= 1) {
            targets = listOf(newTarget)
        }
        scale = newScale
    }

    fun updateMultiAnchors(
        newOrigins: List<Offset>,
        newTargets: List<Offset>,
        newScale: Float = scale,
    ) {
        val progress = currentProgress()
        syncLatchedOriginsForProgress(progress)
        if (newOrigins.isNotEmpty()) {
            origin = newOrigins.first()
            origins = newOrigins
        }
        if (newTargets.isNotEmpty()) {
            target = newTargets.first()
            targets = newTargets
        }
        scale = newScale
    }

    fun latchedOriginForBolt(boltIndex: Int, pairIndex: Int = 0): Offset {
        val key = pairIndex * PixelCombatLiveIntegration.MAX_RENDERED_HIT_COUNT + boltIndex
        val effectiveOrigins = if (origins.isNotEmpty()) origins else listOf(origin)
        val fallback = effectiveOrigins.getOrElse(pairIndex) { effectiveOrigins.firstOrNull() ?: origin }
        return latchedOrigins[key] ?: fallback
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = currentProgress()
        syncLatchedOriginsForProgress(progress)
        val effectiveOrigins = if (origins.isNotEmpty()) origins else listOf(origin)
        val effectiveTargets = if (targets.isNotEmpty()) targets else listOf(target)
        if (includeMuzzleFlash) {
            effectiveOrigins.forEachIndexed { idx, emitterOrigin ->
                val pairedTarget = effectiveTargets.getOrElse(idx) { effectiveTargets.firstOrNull() ?: target }
                PixelCombatLiveIntegration.renderBlasterMuzzleFlashToBuffer(
                    buffer = buffer,
                    origin = emitterOrigin,
                    pattern = pattern,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor,
                    progress = progress,
                    scale = scale,
                    weaponStyle = weaponStyle,
                    energyMotif = energyMotif,
                    gridPowerStyle = gridPowerStyle,
                    target = pairedTarget,
                    motifStyle = motifStyle,
                )
            }
        }
        PixelCombatLiveIntegration.renderBlasterBarrageToBuffer(
            buffer = buffer,
            origins = effectiveOrigins,
            targets = effectiveTargets,
            pattern = pattern,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            progress = progress,
            hitCount = hitCount,
            scale = scale,
            weaponStyle = weaponStyle,
            energyMotif = energyMotif,
            gridPowerStyle = gridPowerStyle,
            particleShape = particleShape,
            motifStyle = motifStyle,
            latchedOrigins = latchedOrigins,
        )
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

class PixelBowVolleyEffectInstance(
    override val id: String,
    var origins: List<Offset>,
    var targets: List<Offset>,
    val pattern: VfxRenderPattern,
    val primaryColor: Int,
    val secondaryColor: Int,
    val totalDuration: Float = 0.75f,
    var boltCount: Int = 2,
    var scale: Float = 1.0f,
    var particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
    var motifStyle: String = "global_default",
    var weaponStyle: Hd2dWeaponStyle? = null,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.PROJECTILE_BEAM
    override val priority: Int = 8

    private var elapsed: Float = 0f
    var updateCount: Int = 0
        private set

    private val latchedOrigins: MutableMap<Int, Offset> = mutableMapOf()

    override val isDone: Boolean
        get() = elapsed >= totalDuration

    private fun currentProgress(): Float =
        if (totalDuration > 0f) (elapsed / totalDuration).coerceIn(0f, 1f) else 1f

    private fun syncLatchedOriginsForProgress(progress: Float) {
        val pairCount = maxOf(origins.size, targets.size, 1)
        val normalizedBolts = PixelCombatLiveIntegration.normalizeRenderHitCount(boltCount)
        for (pairIdx in 0 until pairCount) {
            val pairOrigin = origins.getOrElse(pairIdx) { origins.firstOrNull() ?: Offset(50f, 50f) }
            for (b in 0 until normalizedBolts) {
                val launchStart = PixelCombatLiveIntegration.bowBoltLaunchStart(b, normalizedBolts)
                val key = pairIdx * PixelCombatLiveIntegration.MAX_RENDERED_HIT_COUNT + b
                if (progress >= launchStart && !latchedOrigins.containsKey(key)) {
                    latchedOrigins[key] = pairOrigin
                }
            }
        }
    }

    override fun update(dt: Float) {
        updateCount += 1
        elapsed += dt
        syncLatchedOriginsForProgress(currentProgress())
    }

    fun setProgress(progress: Float) {
        updateCount += 1
        val clamped = progress.coerceIn(0f, 1f)
        elapsed = clamped * totalDuration
        syncLatchedOriginsForProgress(clamped)
    }

    fun updateAnchors(
        newOrigin: Offset,
        newTarget: Offset,
        newScale: Float = scale,
    ) {
        updateAnchors(listOf(newOrigin), listOf(newTarget), newScale)
    }

    fun updateAnchors(
        newOrigins: List<Offset>,
        newTargets: List<Offset>,
        newScale: Float = scale,
    ) {
        val progress = currentProgress()
        syncLatchedOriginsForProgress(progress)
        if (newOrigins.isNotEmpty()) {
            origins = newOrigins
        }
        if (newTargets.isNotEmpty()) {
            targets = newTargets
        }
        scale = newScale
    }

    fun latchedOriginForBolt(boltIndex: Int, pairIndex: Int = 0): Offset {
        val key = pairIndex * PixelCombatLiveIntegration.MAX_RENDERED_HIT_COUNT + boltIndex
        val fallback = origins.getOrElse(pairIndex) { origins.firstOrNull() ?: Offset(50f, 50f) }
        return latchedOrigins[key] ?: fallback
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = currentProgress()
        syncLatchedOriginsForProgress(progress)
        PixelCombatLiveIntegration.renderBowVolleyToBuffer(
            buffer = buffer,
            origins = origins,
            targets = targets,
            pattern = pattern,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            progress = progress,
            boltCount = boltCount,
            scale = scale,
            particleShape = particleShape,
            motifStyle = motifStyle,
            latchedOrigins = latchedOrigins,
        )
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

object PixelCombatLiveIntegration {

    const val MIN_RENDERED_HIT_COUNT: Int = 1
    const val MAX_RENDERED_HIT_COUNT: Int = 8

    fun normalizeRenderHitCount(rawHitCount: Int): Int =
        rawHitCount.coerceIn(MIN_RENDERED_HIT_COUNT, MAX_RENDERED_HIT_COUNT)

    fun bowBoltLaunchStart(boltIndex: Int, totalBolts: Int): Float {
        val safeBolts = normalizeRenderHitCount(totalBolts)
        val staggerStep = (0.36f / safeBolts.coerceAtLeast(1)).coerceAtMost(0.08f)
        return boltIndex * staggerStep
    }

    fun blasterBoltLaunchStart(boltIndex: Int, totalBolts: Int): Float {
        val safeBolts = normalizeRenderHitCount(totalBolts)
        val staggerStep = (0.38f / safeBolts.coerceAtLeast(1)).coerceAtMost(0.09f)
        return boltIndex * staggerStep
    }

    fun resolveBlasterArchetype(
        weaponStyle: Hd2dWeaponStyle?,
        energyMotif: RangerEnergyMotif? = null,
        gridPowerStyle: GridPowerVfxStyle? = null,
        motifStyle: String = "global_default",
    ): BlasterPresentationArchetype {
        if (weaponStyle == Hd2dWeaponStyle.SONIC_FIN ||
            energyMotif == RangerEnergyMotif.SONIC_PULSE ||
            gridPowerStyle == GridPowerVfxStyle.SONIC_SCREAM ||
            motifStyle.contains("sonic", ignoreCase = true)
        ) {
            return BlasterPresentationArchetype.SONIC_WAVE
        }
        return when (weaponStyle) {
            Hd2dWeaponStyle.DELTA_BLASTER,
            Hd2dWeaponStyle.TURBO_HAND_BLASTERS,
            Hd2dWeaponStyle.PTERA_GRIPS,
            Hd2dWeaponStyle.TURBO_STAR_CHARGERS,
            Hd2dWeaponStyle.STAR_SLINGER,
            -> BlasterPresentationArchetype.DUAL_EMITTER

            Hd2dWeaponStyle.TURBO_THUNDER_CANNON,
            Hd2dWeaponStyle.CENTURION_SYNERGIZER,
            Hd2dWeaponStyle.DRIVE_DEFENDER,
            Hd2dWeaponStyle.TITANIUM_LASER,
            Hd2dWeaponStyle.CRIMSON_BLASTER,
            Hd2dWeaponStyle.V5_VECTOR_WEAPON,
            -> BlasterPresentationArchetype.HEAVY_CANNON

            else -> BlasterPresentationArchetype.STANDARD_LASER
        }
    }

    fun resolveBeamConvergenceMode(
        comboStyle: ComboVfxStyle?,
        pattern: VfxRenderPattern = VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE,
        emitterCount: Int = 1,
    ): BeamConvergenceMode {
        if (pattern != VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE || emitterCount <= 1) {
            return BeamConvergenceMode.SIMULTANEOUS
        }
        return when (comboStyle) {
            ComboVfxStyle.HURRICANE_VORTEX,
            ComboVfxStyle.SOLARIS_CATACLYSM,
            ComboVfxStyle.CROSS_STRIKE,
            -> BeamConvergenceMode.SEQUENTIAL

            ComboVfxStyle.DRAGON_CANNON,
            ComboVfxStyle.ASTRO_NOVA,
            ComboVfxStyle.METEOR_NOVA,
            ComboVfxStyle.DELTA_JUDGMENT,
            -> BeamConvergenceMode.STAGED_NEXUS

            else -> BeamConvergenceMode.SIMULTANEOUS
        }
    }

    fun renderWeaponChargingToBuffer(
        buffer: PixelVfxBuffer,
        center: Offset,
        primaryColor: Int,
        secondaryColor: Int,
        progress: Float,
        scale: Float
    ) {
        val radius = (22f * (1f - progress * 0.55f)) * scale
        val alphaFloat = (0.35f + progress * 0.6f).coerceIn(0f, 0.95f)

        val cx = center.x
        val cy = center.y

        val steps = 24
        for (i in 0 until steps) {
            val theta = i * (2.0 * PI / steps)
            val rx = cx + (cos(theta) * radius).toFloat()
            val ry = cy + (sin(theta) * radius).toFloat()
            PixelVfxRasterizer.dot(buffer, rx, ry, primaryColor, alphaFloat)
        }

        val darkOutline = PixelVfxBuffer.argb(255, 5, 7, 12)
        for (i in 0 until 4) {
            val a = i * (PI / 2.0) + progress * 1.4
            val dist = radius * 1.15f
            val sx = cx + cos(a).toFloat() * dist
            val sy = cy + sin(a).toFloat() * dist
            val nodeColor = if (i % 2 == 0) PixelVfxBuffer.argb(255, 255, 255, 255) else secondaryColor
            PixelVfxRasterizer.dot(buffer, sx - 1f, sy, darkOutline, alphaFloat * 0.85f)
            PixelVfxRasterizer.dot(buffer, sx + 1f, sy, darkOutline, alphaFloat * 0.85f)
            PixelVfxRasterizer.dot(buffer, sx, sy - 1f, darkOutline, alphaFloat * 0.85f)
            PixelVfxRasterizer.dot(buffer, sx, sy + 1f, darkOutline, alphaFloat * 0.85f)
            PixelVfxRasterizer.dot(buffer, sx, sy, nodeColor, alphaFloat)
        }
    }

    fun renderBowVolleyToBuffer(
        buffer: PixelVfxBuffer,
        origins: List<Offset>,
        targets: List<Offset>,
        pattern: VfxRenderPattern,
        primaryColor: Int,
        secondaryColor: Int,
        progress: Float,
        boltCount: Int = 2,
        scale: Float = 1.0f,
        particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
        motifStyle: String = "global_default",
        latchedOrigins: Map<Int, Offset> = emptyMap(),
    ) {
        val count = maxOf(origins.size, targets.size, 1)
        val safeBolts = normalizeRenderHitCount(boltCount)
        val darkOutline = PixelVfxBuffer.argb(255, 5, 7, 12)
        val whiteCore = PixelVfxBuffer.argb(255, 255, 255, 255)
        val s = scale.coerceIn(0.6f, 2.2f)

        for (i in 0 until count) {
            val defaultOrigin = origins.getOrElse(i) { origins.firstOrNull() ?: Offset(50f, 50f) }
            val target = targets.getOrElse(i) { targets.firstOrNull() ?: Offset(150f, 150f) }

            for (b in 0 until safeBolts) {
                val staggerOffset = bowBoltLaunchStart(b, safeBolts)
                val activeWindow = (0.86f - staggerOffset).coerceAtLeast(0.36f)
                val effectiveProgress = ((progress - staggerOffset) / activeWindow).coerceIn(0f, 1f)
                if (effectiveProgress <= 0f || effectiveProgress >= 1f) continue

                val key = i * MAX_RENDERED_HIT_COUNT + b
                val origin = latchedOrigins[key] ?: defaultOrigin

                val travelP = (effectiveProgress / 0.72f).coerceIn(0f, 1f)
                val impactP = ((effectiveProgress - 0.72f) / 0.28f).coerceIn(0f, 1f)

                val centerIdx = (safeBolts - 1) / 2f
                val laneSpacing = if (safeBolts <= 3) 12f * s else (32f * s / safeBolts.coerceAtLeast(2))
                val scatterY = (b - centerIdx) * laneSpacing
                val arcPeak = (14f + (b % 3) * 4f) * s
                val start = Offset(origin.x, origin.y + scatterY * 0.45f)
                val dest = Offset(target.x, target.y + scatterY)

                val dxRaw = dest.x - start.x
                val dyRaw = dest.y - start.y
                val dist = kotlin.math.hypot(dxRaw, dyRaw).coerceAtLeast(1f)
                val dirX = dxRaw / dist
                val dirY = dyRaw / dist
                val nx = -dirY
                val ny = dirX

                val hx = start.x + dxRaw * travelP
                val hy = start.y + dyRaw * travelP - sin(travelP * PI).toFloat() * arcPeak

                if (effectiveProgress < 0.72f) {
                    val tailX = hx - dirX * 9f * s
                    val tailY = hy - dirY * 9f * s
                    // Dark ink shaft backing & luminous energy arrow shaft
                    PixelVfxRasterizer.line(buffer, tailX, tailY - 1f, hx, hy - 1f, darkOutline)
                    PixelVfxRasterizer.line(buffer, tailX, tailY, hx, hy, secondaryColor)
                    PixelVfxRasterizer.dot(buffer, hx, hy, whiteCore)
                    PixelVfxRasterizer.dot(buffer, hx - dirX * 2f, hy - dirY * 2f, primaryColor)
                    // Arrowhead barbs
                    val barbBack = 4f * s
                    val barbSpread = 3f * s
                    PixelVfxRasterizer.line(
                        buffer,
                        hx,
                        hy,
                        hx - dirX * barbBack + nx * barbSpread,
                        hy - dirY * barbBack + ny * barbSpread,
                        primaryColor,
                    )
                    PixelVfxRasterizer.line(
                        buffer,
                        hx,
                        hy,
                        hx - dirX * barbBack - nx * barbSpread,
                        hy - dirY * barbBack - ny * barbSpread,
                        primaryColor,
                    )
                    // Fletching feathers at tail
                    PixelVfxRasterizer.dot(buffer, tailX + nx * 2f, tailY + ny * 2f, secondaryColor, 0.75f)
                    PixelVfxRasterizer.dot(buffer, tailX - nx * 2f, tailY - ny * 2f, secondaryColor, 0.75f)
                } else {
                    val radius = (4f + impactP * 12f) * s
                    val alpha = (1f - impactP).coerceIn(0f, 1f)
                    for (sp in 0 until 4) {
                        val angle = sp * (2.0 * PI / 4) + b * 0.35
                        val px = dest.x + (cos(angle) * radius).toFloat()
                        val py = dest.y + (sin(angle) * radius).toFloat()
                        PixelVfxRasterizer.dot(buffer, px, py, primaryColor, alpha)
                    }
                    drawAuraMotifParticle(
                        buffer = buffer,
                        x = dest.x,
                        y = dest.y,
                        color = if (b % 2 == 0) primaryColor else secondaryColor,
                        outlineColor = darkOutline,
                        shape = particleShape,
                        phase = impactP,
                        alpha = alpha,
                    )
                }
            }
        }
    }

    fun renderSlashToBuffer(
        buffer: PixelVfxBuffer,
        origin: Offset,
        target: Offset,
        pattern: VfxRenderPattern,
        primaryColor: Int,
        secondaryColor: Int,
        progress: Float,
        scale: Float = 1.0f,
        particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
        motifStyle: String = "global_default",
        hitCount: Int = 3,
    ) {
        val sweepP = ((progress - 0.08f) / 0.84f).coerceIn(0f, 1f)
        if (sweepP <= 0f) return

        val darkOutline = PixelVfxBuffer.argb(255, 5, 7, 12)
        val whiteCore = PixelVfxBuffer.argb(255, 255, 255, 255)
        val dirX = if (target.x >= origin.x) 1f else -1f
        val s = scale.coerceIn(0.6f, 2.2f)
        val cx = target.x
        val cy = target.y

        when (pattern) {
            VfxRenderPattern.AXE_HEAVY_CLEAVE -> {
                // 1. Broad overhead-to-ground heavy guillotine cleave wedge (wider 36px radius, thick 3-band head)
                val steps = 18
                val visibleSteps = (steps * sweepP).toInt().coerceIn(2, steps)
                val radius = 36f * s
                for (i in 0 until visibleSteps) {
                    val frac = i.toFloat() / (steps - 1).coerceAtLeast(1)
                    val theta = -1.42f + frac * 2.38f
                    val cosT = cos(theta.toDouble()).toFloat() * dirX
                    val sinT = sin(theta.toDouble()).toFloat()
                    val sx = cx + cosT * radius
                    val sy = cy + sinT * radius
                    val outerX = cx + cosT * (radius + 3.5f * s)
                    val outerY = cy + sinT * (radius + 3.5f * s)
                    val innerX = cx + cosT * (radius - 3.5f * s)
                    val innerY = cy + sinT * (radius - 3.5f * s)

                    // Heavy dark ink casing
                    PixelVfxRasterizer.dot(buffer, outerX + dirX, outerY, darkOutline)
                    PixelVfxRasterizer.dot(buffer, innerX - dirX, innerY, darkOutline)
                    // Broad axe head double band
                    PixelVfxRasterizer.line(buffer, innerX, innerY, outerX, outerY, secondaryColor)
                    PixelVfxRasterizer.dot(buffer, sx, sy, primaryColor)
                    if (frac in 0.35f..0.85f) {
                        PixelVfxRasterizer.dot(buffer, outerX, outerY, whiteCore, 0.9f)
                    }
                }

                // 2. Diagonal heavy cleave fracture spine cutting down through target
                val spineP = (sweepP * 1.25f).coerceIn(0f, 1f)
                val spineStartX = cx - dirX * 16f * s
                val spineStartY = cy - 24f * s
                val spineEndX = spineStartX + (dirX * 32f * s) * spineP
                val spineEndY = spineStartY + (46f * s) * spineP
                PixelVfxRasterizer.line(buffer, spineStartX - 1f, spineStartY, spineEndX - 1f, spineEndY, darkOutline)
                PixelVfxRasterizer.line(buffer, spineStartX + 1f, spineStartY, spineEndX + 1f, spineEndY, secondaryColor)
                PixelVfxRasterizer.line(buffer, spineStartX, spineStartY, spineEndX, spineEndY, primaryColor)

                // 3. Ground impact shockwave & upward debris chunks on cleave landing
                if (sweepP >= 0.42f) {
                    val slamP = ((sweepP - 0.42f) / 0.58f).coerceIn(0f, 1f)
                    val groundY = cy + 20f * s
                    val shockRx = (10f + slamP * 24f) * s
                    val shockAlpha = (1f - slamP * 0.75f).coerceIn(0.2f, 1f)
                    PixelVfxRasterizer.line(buffer, cx - shockRx, groundY, cx + shockRx, groundY, primaryColor)
                    PixelVfxRasterizer.line(buffer, cx - shockRx * 0.7f, groundY + 2f, cx + shockRx * 0.7f, groundY + 2f, secondaryColor)
                    for (chunk in -2..2) {
                        if (chunk == 0) continue
                        val chunkX = cx + chunk * (7f + slamP * 6f) * s
                        val chunkY = groundY - (slamP * (10f - kotlin.math.abs(chunk) * 2f)) * s
                        drawAuraMotifParticle(
                            buffer = buffer,
                            x = chunkX,
                            y = chunkY,
                            color = if (chunk % 2 == 0) primaryColor else secondaryColor,
                            outlineColor = darkOutline,
                            shape = particleShape,
                            phase = sweepP,
                            alpha = shockAlpha,
                        )
                    }
                }
            }

            VfxRenderPattern.DAGGER_CROSS_FLURRY -> {
                // Dynamic multi-hit twin-blade crossing flurry scaled by authoritative hitCount (1..8)
                val strikeCount = normalizeRenderHitCount(hitCount)
                val armLen = 24f * s
                val staggerStep = if (strikeCount <= 1) 0f else (0.56f / (strikeCount - 1).coerceAtLeast(1)).coerceAtMost(0.24f)
                val activeDuration = (1f - staggerStep * (strikeCount - 1)).coerceIn(0.32f, 0.75f)

                for (strikeIdx in 0 until strikeCount) {
                    val startP = strikeIdx * staggerStep
                    if (sweepP < startP) continue
                    val strikeP = ((sweepP - startP) / activeDuration).coerceIn(0f, 1f)
                    if (strikeP <= 0f) continue

                    // Distinct angled slash vectors per strike index (diagonal \, diagonal /, horizontal —, steep X cuts, upper/lower twin ripostes)
                    val laneShiftY = ((strikeIdx / 2) - (strikeCount - 1) / 4f) * 6f * s
                    when (strikeIdx % 4) {
                        0 -> {
                            // Top-left to bottom-right razor cut + twin offset blade
                            val x0 = cx - dirX * armLen
                            val y0 = cy - armLen + laneShiftY
                            val x1 = x0 + (dirX * armLen * 2f) * strikeP
                            val y1 = y0 + (armLen * 2f) * strikeP
                            PixelVfxRasterizer.line(buffer, x0, y0 - 1f, x1, y1 - 1f, darkOutline)
                            PixelVfxRasterizer.line(buffer, x0, y0, x1, y1, primaryColor)
                            PixelVfxRasterizer.line(
                                buffer,
                                x0 + dirX * 5f * s,
                                y0 - 3f * s,
                                x1 + dirX * 5f * s,
                                y1 - 3f * s,
                                secondaryColor,
                            )
                        }
                        1 -> {
                            // Opposing top-right to bottom-left cross slash forming X
                            val x0 = cx + dirX * armLen
                            val y0 = cy - armLen + laneShiftY
                            val x1 = x0 - (dirX * armLen * 2f) * strikeP
                            val y1 = y0 + (armLen * 2f) * strikeP
                            PixelVfxRasterizer.line(buffer, x0, y0 - 1f, x1, y1 - 1f, darkOutline)
                            PixelVfxRasterizer.line(buffer, x0, y0, x1, y1, secondaryColor)
                            PixelVfxRasterizer.line(
                                buffer,
                                x0 - dirX * 4f * s,
                                y0 + 3f * s,
                                x1 - dirX * 4f * s,
                                y1 + 3f * s,
                                whiteCore,
                            )
                        }
                        2 -> {
                            // Horizontal riposte cut across center/lane
                            val hx0 = cx - dirX * (armLen * 1.15f)
                            val hx1 = hx0 + dirX * (armLen * 2.3f) * strikeP
                            val hy = cy + laneShiftY
                            PixelVfxRasterizer.line(buffer, hx0, hy - 1f, hx1, hy - 1f, darkOutline)
                            PixelVfxRasterizer.line(buffer, hx0, hy, hx1, hy, whiteCore)
                            PixelVfxRasterizer.line(buffer, hx0, hy + 1f, hx1, hy + 1f, primaryColor)
                        }
                        else -> {
                            // Steep upward-to-downward reverse fang cut
                            val x0 = cx - dirX * (armLen * 0.65f) + laneShiftY
                            val y0 = cy + armLen * 1.05f
                            val x1 = x0 + dirX * (armLen * 1.3f) * strikeP
                            val y1 = y0 - (armLen * 2.1f) * strikeP
                            PixelVfxRasterizer.line(buffer, x0 - 1f, y0, x1 - 1f, y1, darkOutline)
                            PixelVfxRasterizer.line(buffer, x0, y0, x1, y1, primaryColor)
                            PixelVfxRasterizer.line(buffer, x0 + 1f, y0, x1 + 1f, y1, whiteCore)
                        }
                    }

                    // Strike tip motif spark
                    val sparkAngle = strikeIdx * (2.0 * PI / strikeCount.coerceAtLeast(3)) + strikeP * 0.6
                    val sparkRadius = armLen * (0.55f + 0.35f * strikeP)
                    val sx = cx + (cos(sparkAngle) * sparkRadius).toFloat()
                    val sy = cy + (sin(sparkAngle) * sparkRadius).toFloat()
                    drawAuraMotifParticle(
                        buffer = buffer,
                        x = sx,
                        y = sy,
                        color = if (strikeIdx % 2 == 0) primaryColor else secondaryColor,
                        outlineColor = darkOutline,
                        shape = particleShape,
                        phase = sweepP,
                        alpha = (1f - strikeP * 0.45f).coerceIn(0.3f, 1f),
                    )
                }
            }

            VfxRenderPattern.STAFF_SHOCK_SWING -> {
                // 1. Wide horizontal elliptical staff rotation sweep around target (clean sweep, no S-wrap)
                val rx = 38f * s
                val ry = 13f * s
                val steps = 22
                val visibleSteps = (steps * sweepP).toInt().coerceIn(3, steps)
                var lastTipX = cx
                var lastTipY = cy
                for (i in 0 until visibleSteps) {
                    val frac = i.toFloat() / (steps - 1).coerceAtLeast(1)
                    val theta = (-PI * 0.85 + frac * PI * 1.45).toFloat()
                    val sx = cx + cos(theta.toDouble()).toFloat() * rx * dirX
                    val sy = cy + sin(theta.toDouble()).toFloat() * ry
                    PixelVfxRasterizer.dot(buffer, sx, sy - 1f, darkOutline)
                    PixelVfxRasterizer.dot(buffer, sx, sy + 1f, darkOutline)
                    PixelVfxRasterizer.dot(buffer, sx, sy, if (i % 2 == 0) primaryColor else secondaryColor)
                    lastTipX = sx
                    lastTipY = sy
                }
                // Staff axis bar connecting center to active swinging staff tip
                PixelVfxRasterizer.line(buffer, cx - (lastTipX - cx) * 0.45f, cy - (lastTipY - cy) * 0.45f, lastTipX, lastTipY, secondaryColor)

                // 2. Concentric 360-degree kinetic shockwave rings radiating from staff impact center
                if (sweepP >= 0.22f) {
                    val shockP = ((sweepP - 0.22f) / 0.78f).coerceIn(0f, 1f)
                    val ring1R = (8f + shockP * 24f) * s
                    val ring2R = (4f + shockP * 14f) * s
                    val ringAlpha = (1f - shockP * 0.65f).coerceIn(0.25f, 1f)
                    val ringSteps = 20
                    for (rIdx in 0 until ringSteps) {
                        val a = rIdx * (2.0 * PI / ringSteps)
                        val r1x = cx + (cos(a) * ring1R).toFloat()
                        val r1y = cy + (sin(a) * ring1R).toFloat()
                        PixelVfxRasterizer.dot(buffer, r1x, r1y, primaryColor, ringAlpha)

                        val r2x = cx + (cos(a) * ring2R).toFloat()
                        val r2y = cy + (sin(a) * ring2R).toFloat()
                        PixelVfxRasterizer.dot(buffer, r2x, r2y, whiteCore, ringAlpha * 0.9f)
                    }
                    // Harmonic shock nodes on outer ring
                    for (n in 0 until 4) {
                        val na = n * (PI / 2.0) + shockP * 1.6
                        val nx = cx + (cos(na) * ring1R).toFloat()
                        val ny = cy + (sin(na) * ring1R).toFloat()
                        drawAuraMotifParticle(
                            buffer = buffer,
                            x = nx,
                            y = ny,
                            color = secondaryColor,
                            outlineColor = darkOutline,
                            shape = particleShape,
                            phase = sweepP,
                            alpha = ringAlpha,
                        )
                    }
                }
            }

            else -> {
                // SWORD_ARC_SLASH: Directional crescent blade arc with caster-to-target approach trail & tapered edge
                val steps = 16
                val visibleSteps = (steps * sweepP).toInt().coerceIn(2, steps)
                val radius = 28f * s

                // Directional approach trail from caster direction toward arc entry point
                val entryTheta = -1.05f
                val entryX = cx + cos(entryTheta.toDouble()).toFloat() * radius * dirX
                val entryY = cy + sin(entryTheta.toDouble()).toFloat() * radius
                val trailOriginX = entryX - dirX * (18f * s * (1f - sweepP * 0.5f))
                val trailOriginY = entryY - 8f * s * (1f - sweepP * 0.5f)
                PixelVfxRasterizer.line(buffer, trailOriginX, trailOriginY, entryX, entryY, secondaryColor)

                for (i in 0 until visibleSteps) {
                    val frac = i.toFloat() / (steps - 1).coerceAtLeast(1)
                    val theta = -1.05f + frac * 2.10f
                    val cosT = cos(theta.toDouble()).toFloat() * dirX
                    val sinT = sin(theta.toDouble()).toFloat()
                    val sx = cx + cosT * radius
                    val sy = cy + sinT * radius

                    // Dark outline (#05070C)
                    PixelVfxRasterizer.dot(buffer, sx - 1f, sy, darkOutline)
                    PixelVfxRasterizer.dot(buffer, sx + 1f, sy, darkOutline)
                    PixelVfxRasterizer.dot(buffer, sx, sy - 1f, darkOutline)
                    PixelVfxRasterizer.dot(buffer, sx, sy + 1f, darkOutline)
                    // Primary blade arc core
                    PixelVfxRasterizer.dot(buffer, sx, sy, primaryColor)

                    // Tapered crescent thickness at mid-arc apex
                    if (frac in 0.22f..0.78f) {
                        val innerX = cx + cosT * (radius - 2f * s)
                        val innerY = cy + sinT * (radius - 2f * s)
                        val outerX = cx + cosT * (radius + 1.5f * s)
                        val outerY = cy + sinT * (radius + 1.5f * s)
                        PixelVfxRasterizer.dot(buffer, innerX, innerY, secondaryColor)
                        PixelVfxRasterizer.dot(buffer, outerX, outerY, whiteCore, 0.92f)
                    }
                }

                // Follow-through motif spark at leading blade tip
                val tipFrac = (visibleSteps - 1).toFloat() / (steps - 1).coerceAtLeast(1)
                val tipTheta = -1.05f + tipFrac * 2.10f
                val tipX = cx + cos(tipTheta.toDouble()).toFloat() * radius * dirX
                val tipY = cy + sin(tipTheta.toDouble()).toFloat() * radius
                drawAuraMotifParticle(
                    buffer = buffer,
                    x = tipX,
                    y = tipY,
                    color = secondaryColor,
                    outlineColor = darkOutline,
                    shape = particleShape,
                    phase = sweepP,
                    alpha = 0.95f,
                )
            }
        }
    }

    /**
     * Renders a dedicated weapon-attached trail ([VfxRenderPattern.WEAPON_ATTACHED_TRAIL])
     * anchored directly to the caster's weapon tip ([weaponAnchor]) and oriented toward [targetAnchor].
     * Differentiates [VfxWeaponFamily.SPECIAL_FORM] vs [VfxWeaponFamily.SIGNATURE_UNIQUE] and [Hd2dWeaponStyle]
     * while following the caster's live weapon movement history ([trailHistory]).
     */
    fun renderWeaponAttachedTrailToBuffer(
        buffer: PixelVfxBuffer,
        weaponAnchor: Offset,
        targetAnchor: Offset,
        trailHistory: List<Offset> = emptyList(),
        primaryColor: Int,
        secondaryColor: Int,
        progress: Float,
        scale: Float = 1.0f,
        weaponFamily: VfxWeaponFamily = VfxWeaponFamily.SPECIAL_FORM,
        weaponStyle: Hd2dWeaponStyle? = null,
        particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
        motifStyle: String = "global_default",
    ) {
        val activeP = ((progress - 0.03f) / 0.92f).coerceIn(0f, 1f)
        if (activeP <= 0f) return

        val darkOutline = PixelVfxBuffer.argb(255, 5, 7, 12)
        val whiteCore = PixelVfxBuffer.argb(255, 255, 255, 255)
        val s = scale.coerceIn(0.6f, 2.2f)

        val dxRaw = targetAnchor.x - weaponAnchor.x
        val dyRaw = targetAnchor.y - weaponAnchor.y
        val dist = kotlin.math.hypot(dxRaw, dyRaw).coerceAtLeast(1f)
        val dirX = dxRaw / dist
        val dirY = dyRaw / dist
        val normX = -dirY
        val normY = dirX

        // 1. Render weapon-tip movement afterimage breadcrumb ribbon from trailHistory
        if (trailHistory.size >= 2) {
            for (i in 0 until trailHistory.size - 1) {
                val p0 = trailHistory[i]
                val p1 = trailHistory[i + 1]
                val histFrac = (i + 1).toFloat() / trailHistory.size
                PixelVfxRasterizer.line(
                    buffer,
                    p0.x,
                    p0.y,
                    p1.x,
                    p1.y,
                    if (i % 2 == 0) secondaryColor else primaryColor,
                )
                PixelVfxRasterizer.dot(buffer, p1.x, p1.y, whiteCore, histFrac)
            }
        }

        // 2. Caster weapon-tip anchored swing ribbon (stays within caster's weapon reach envelope)
        val reach = (22f + 10f * activeP) * s
        val swingAngleBase = kotlin.math.atan2(dirY.toDouble(), dirX.toDouble()).toFloat()

        val isClawOrGauntlet = weaponStyle == Hd2dWeaponStyle.WOLF_MORPHER_CLAW ||
            weaponStyle == Hd2dWeaponStyle.PTERA_GRIPS ||
            weaponStyle == Hd2dWeaponStyle.AQUITIAN_BEAR_GAUNTLET ||
            weaponStyle == Hd2dWeaponStyle.TURBO_STAR_CHARGERS
        val isShieldWeapon = weaponStyle == Hd2dWeaponStyle.HERMES_SHIELD
        val isSpecialForm = weaponFamily == VfxWeaponFamily.SPECIAL_FORM ||
            weaponStyle == Hd2dWeaponStyle.SILVERIZER ||
            weaponStyle == Hd2dWeaponStyle.DELTA_BATON ||
            weaponStyle == Hd2dWeaponStyle.TITANIUM_LASER

        when {
            isClawOrGauntlet -> {
                // Parallel 3-prong claw / dual gauntlet energy trails anchored at weaponAnchor
                for (prong in -1..1) {
                    val lateralOffset = prong * 5f * s
                    val startX = weaponAnchor.x + normX * lateralOffset
                    val startY = weaponAnchor.y + normY * lateralOffset
                    val steps = 12
                    val visible = (steps * activeP).toInt().coerceIn(2, steps)
                    var prevX = startX
                    var prevY = startY
                    for (step in 1..visible) {
                        val t = step.toFloat() / steps
                        val curve = sin(t * PI).toFloat() * (4f * s) * (if (prong == 0) 1f else prong.toFloat())
                        val px = startX + dirX * (reach * t) + normX * curve
                        val py = startY + dirY * (reach * t) + normY * curve
                        PixelVfxRasterizer.line(buffer, prevX, prevY, px, py, if (prong == 0) primaryColor else secondaryColor)
                        PixelVfxRasterizer.dot(buffer, px, py - 1f, darkOutline)
                        prevX = px
                        prevY = py
                    }
                    PixelVfxRasterizer.dot(buffer, prevX, prevY, whiteCore, 0.95f)
                }
            }

            isShieldWeapon -> {
                // Sweeping Aegis crest arc anchored immediately in front of caster's weapon hand
                val steps = 16
                val visible = (steps * activeP).toInt().coerceIn(3, steps)
                for (i in 0 until visible) {
                    val frac = i.toFloat() / (steps - 1).coerceAtLeast(1)
                    val a = swingAngleBase + (-0.95f + frac * 1.90f)
                    val rx = weaponAnchor.x + cos(a.toDouble()).toFloat() * (18f * s)
                    val ry = weaponAnchor.y + sin(a.toDouble()).toFloat() * (18f * s)
                    PixelVfxRasterizer.dot(buffer, rx - 1f, ry, darkOutline)
                    PixelVfxRasterizer.dot(buffer, rx + 1f, ry, darkOutline)
                    PixelVfxRasterizer.dot(buffer, rx, ry, primaryColor)
                    val innerX = weaponAnchor.x + cos(a.toDouble()).toFloat() * (15f * s)
                    val innerY = weaponAnchor.y + sin(a.toDouble()).toFloat() * (15f * s)
                    PixelVfxRasterizer.dot(buffer, innerX, innerY, secondaryColor)
                }
            }

            isSpecialForm -> {
                // Special Form mode-weapon S-curve plasma ribbon anchored to weaponAnchor
                val steps = 16
                val visible = (steps * activeP).toInt().coerceIn(3, steps)
                var prevX = weaponAnchor.x
                var prevY = weaponAnchor.y
                for (i in 1..visible) {
                    val frac = i.toFloat() / steps
                    val wave = sin(frac * PI * 1.6).toFloat() * (11f * s)
                    val tx = weaponAnchor.x + dirX * (reach * frac) + normX * wave
                    val ty = weaponAnchor.y + dirY * (reach * frac) + normY * wave
                    PixelVfxRasterizer.line(buffer, prevX + normX, prevY + normY, tx + normX, ty + normY, darkOutline)
                    PixelVfxRasterizer.line(buffer, prevX - normX, prevY - normY, tx - normX, ty - normY, secondaryColor)
                    PixelVfxRasterizer.line(buffer, prevX, prevY, tx, ty, primaryColor)
                    if (i % 4 == 0 || i == visible) {
                        PixelVfxRasterizer.dot(buffer, tx, ty, whiteCore, 0.95f)
                    }
                    prevX = tx
                    prevY = ty
                }
            }

            else -> {
                // Signature Unique weapon-tip sweeping ribbon anchored at weaponAnchor
                val steps = 14
                val visible = (steps * activeP).toInt().coerceIn(2, steps)
                var prevX = weaponAnchor.x
                var prevY = weaponAnchor.y
                for (i in 1..visible) {
                    val frac = i.toFloat() / steps
                    val a = swingAngleBase + (-0.75f + frac * 1.50f)
                    val rad = (12f + frac * 16f) * s
                    val tx = weaponAnchor.x + cos(a.toDouble()).toFloat() * rad
                    val ty = weaponAnchor.y + sin(a.toDouble()).toFloat() * rad
                    PixelVfxRasterizer.line(buffer, prevX, prevY - 1f, tx, ty - 1f, darkOutline)
                    PixelVfxRasterizer.line(buffer, prevX, prevY, tx, ty, primaryColor)
                    PixelVfxRasterizer.dot(buffer, tx, ty, secondaryColor, 0.9f)
                    prevX = tx
                    prevY = ty
                }
            }
        }

        // 3. Weapon-tip anchor core glint & motif particle flare right at the caster's weapon tip
        PixelVfxRasterizer.dot(buffer, weaponAnchor.x - 1f, weaponAnchor.y, darkOutline)
        PixelVfxRasterizer.dot(buffer, weaponAnchor.x + 1f, weaponAnchor.y, darkOutline)
        PixelVfxRasterizer.dot(buffer, weaponAnchor.x, weaponAnchor.y, whiteCore)
        drawAuraMotifParticle(
            buffer = buffer,
            x = weaponAnchor.x + dirX * (10f * s * activeP),
            y = weaponAnchor.y + dirY * (10f * s * activeP),
            color = primaryColor,
            outlineColor = darkOutline,
            shape = particleShape,
            phase = activeP,
            alpha = 0.95f,
        )
    }

    /**
     * Renders a directional piercing spear thrust ([VfxRenderPattern.SPEAR_PIERCE_THRUST])
     * anchored at the caster's weapon tip ([origin]) and lunging directly into [target].
     */
    fun renderSpearThrustToBuffer(
        buffer: PixelVfxBuffer,
        origin: Offset,
        target: Offset,
        primaryColor: Int,
        secondaryColor: Int,
        progress: Float,
        scale: Float = 1.0f,
        particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
        motifStyle: String = "global_default",
    ) {
        val activeP = ((progress - 0.04f) / 0.90f).coerceIn(0f, 1f)
        if (activeP <= 0f) return

        val darkOutline = PixelVfxBuffer.argb(255, 5, 7, 12)
        val whiteCore = PixelVfxBuffer.argb(255, 255, 255, 255)
        val s = scale.coerceIn(0.6f, 2.2f)

        val dxRaw = target.x - origin.x
        val dyRaw = target.y - origin.y
        val totalDist = kotlin.math.hypot(dxRaw, dyRaw).coerceAtLeast(1f)
        val dx = dxRaw / totalDist
        val dy = dyRaw / totalDist
        val nx = -dy
        val ny = dx

        // Lunge travel phase (0.0..0.62) followed by armor-piercing overpenetration phase (0.62..1.0)
        val lungeP = (activeP / 0.62f).coerceIn(0f, 1f)
        val pierceP = ((activeP - 0.55f) / 0.45f).coerceIn(0f, 1f)

        val overPenetration = pierceP * (14f * s)
        val tipDist = totalDist * lungeP + overPenetration
        val tipX = origin.x + dx * tipDist
        val tipY = origin.y + dy * tipDist

        val shaftLen = kotlin.math.min(tipDist, (58f + 18f * lungeP) * s)
        val tailX = tipX - dx * shaftLen
        val tailY = tipY - dy * shaftLen

        // 1. Tapered piercing spear shaft from tail to spearhead tip
        PixelVfxRasterizer.line(buffer, tailX + nx * 2f, tailY + ny * 2f, tipX + nx * 2f, tipY + ny * 2f, darkOutline)
        PixelVfxRasterizer.line(buffer, tailX - nx * 2f, tailY - ny * 2f, tipX - nx * 2f, tipY - ny * 2f, darkOutline)
        PixelVfxRasterizer.line(buffer, tailX + nx, tailY + ny, tipX + nx, tipY + ny, secondaryColor)
        PixelVfxRasterizer.line(buffer, tailX - nx, tailY - ny, tipX - nx, tipY - ny, secondaryColor)
        PixelVfxRasterizer.line(buffer, tailX, tailY, tipX, tipY, primaryColor)
        PixelVfxRasterizer.line(
            buffer,
            tipX - dx * (shaftLen * 0.55f),
            tipY - dy * (shaftLen * 0.55f),
            tipX,
            tipY,
            whiteCore,
        )

        // 2. V-shaped diamond piercing spearhead at (tipX, tipY)
        val barbBack = 8f * s
        val barbSpread = 4.5f * s
        val leftBarbX = tipX - dx * barbBack + nx * barbSpread
        val leftBarbY = tipY - dy * barbBack + ny * barbSpread
        val rightBarbX = tipX - dx * barbBack - nx * barbSpread
        val rightBarbY = tipY - dy * barbBack - ny * barbSpread
        PixelVfxRasterizer.line(buffer, tipX, tipY, leftBarbX, leftBarbY, primaryColor)
        PixelVfxRasterizer.line(buffer, tipX, tipY, rightBarbX, rightBarbY, primaryColor)
        PixelVfxRasterizer.line(buffer, leftBarbX, leftBarbY, rightBarbX, rightBarbY, secondaryColor)
        PixelVfxRasterizer.dot(buffer, tipX, tipY, whiteCore)

        // 3. Target impact shock-collar & forward directional piercing sparks
        if (activeP >= 0.52f) {
            val collarAlpha = (1f - pierceP * 0.7f).coerceIn(0.25f, 1f)
            val collarHalf = (7f + pierceP * 11f) * s
            // Perpendicular compression shock-collar at target impact plane
            PixelVfxRasterizer.line(
                buffer,
                target.x - nx * collarHalf,
                target.y - ny * collarHalf,
                target.x + nx * collarHalf,
                target.y + ny * collarHalf,
                secondaryColor,
            )
            // Forward-cone armor-piercing sparks exiting behind target
            for (cone in -1..1) {
                val sparkDist = (6f + pierceP * 16f) * s
                val sx = target.x + dx * sparkDist + nx * (cone * 5f * s * (0.5f + pierceP))
                val sy = target.y + dy * sparkDist + ny * (cone * 5f * s * (0.5f + pierceP))
                drawAuraMotifParticle(
                    buffer = buffer,
                    x = sx,
                    y = sy,
                    color = if (cone == 0) whiteCore else primaryColor,
                    outlineColor = darkOutline,
                    shape = particleShape,
                    phase = activeP,
                    alpha = collarAlpha,
                )
            }
        }
    }

    /**
     * Renders [VfxRenderPattern.WEAPON_SUMMON_FLASH] anchored at [weaponTip] (`CASTER_WEAPON_TIP`),
     * preserving weapon-family geometry ([VfxWeaponFamily], [Hd2dWeaponStyle]) and Layer E alternate-weapon
     * identity motifs ([equippedAlternateWeaponId], [motifStyle]) rather than drawing a generic burst.
     */
    fun renderWeaponSummonFlashToBuffer(
        buffer: PixelVfxBuffer,
        weaponTip: Offset,
        facingTarget: Offset? = null,
        primaryColor: Int,
        secondaryColor: Int,
        progress: Float,
        scale: Float = 1.0f,
        weaponStyle: Hd2dWeaponStyle? = null,
        weaponFamily: VfxWeaponFamily = VfxWeaponFamily.SIGNATURE_UNIQUE,
        particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
        motifStyle: String = "global_default",
        equippedAlternateWeaponId: String? = null,
    ) {
        val p = progress.coerceIn(0f, 1f)
        if (p >= 0.99f) return

        val s = scale.coerceIn(0.6f, 2.2f)
        val darkOutline = PixelVfxBuffer.argb(255, 5, 7, 12)
        val whiteCore = PixelVfxBuffer.argb(255, 255, 255, 255)
        val obsidianAccent = PixelVfxBuffer.argb(255, 20, 24, 33)

        val igniteP = (p / 0.34f).coerceIn(0f, 1f)
        val decayAlpha = if (p <= 0.34f) {
            (0.45f + igniteP * 0.55f).coerceIn(0f, 1f)
        } else {
            (1f - ((p - 0.34f) / 0.66f)).coerceIn(0f, 1f)
        }
        if (decayAlpha <= 0.02f) return

        val dirX: Float
        val dirY: Float
        if (facingTarget != null) {
            val dx = facingTarget.x - weaponTip.x
            val dy = facingTarget.y - weaponTip.y
            val len = kotlin.math.hypot(dx, dy)
            if (len >= 1e-3f) {
                dirX = dx / len
                dirY = dy / len
            } else {
                dirX = 1f
                dirY = 0f
            }
        } else {
            dirX = 1f
            dirY = 0f
        }
        val nx = -dirY
        val ny = dirX
        val baseAngle = kotlin.math.atan2(dirY.toDouble(), dirX.toDouble()).toFloat()
        val burstRadius = (10f + igniteP * 16f) * s

        // 1. Crisp Weapon-Tip Core Glint with #05070C pixel ink outline
        val cx = weaponTip.x
        val cy = weaponTip.y
        PixelVfxRasterizer.dot(buffer, cx - 2f, cy, darkOutline)
        PixelVfxRasterizer.dot(buffer, cx + 2f, cy, darkOutline)
        PixelVfxRasterizer.dot(buffer, cx, cy - 2f, darkOutline)
        PixelVfxRasterizer.dot(buffer, cx, cy + 2f, darkOutline)
        PixelVfxRasterizer.dot(buffer, cx - 1f, cy, primaryColor, decayAlpha)
        PixelVfxRasterizer.dot(buffer, cx + 1f, cy, primaryColor, decayAlpha)
        PixelVfxRasterizer.dot(buffer, cx, cy - 1f, secondaryColor, decayAlpha)
        PixelVfxRasterizer.dot(buffer, cx, cy + 1f, secondaryColor, decayAlpha)
        PixelVfxRasterizer.dot(buffer, cx, cy, whiteCore, decayAlpha)

        // 2. Weapon-Specific Materialization Geometry
        val effectiveFamily = if (weaponStyle != null && weaponFamily == VfxWeaponFamily.SIGNATURE_UNIQUE) {
            VfxWeaponFamily.fromWeaponStyle(weaponStyle)
        } else {
            weaponFamily
        }
        val isClawStyle = weaponStyle == Hd2dWeaponStyle.WOLF_MORPHER_CLAW ||
            weaponStyle == Hd2dWeaponStyle.PTERA_GRIPS ||
            weaponStyle == Hd2dWeaponStyle.AQUITIAN_BEAR_GAUNTLET ||
            weaponStyle == Hd2dWeaponStyle.TURBO_STAR_CHARGERS
        val isShieldStyle = weaponStyle == Hd2dWeaponStyle.HERMES_SHIELD

        when {
            effectiveFamily == VfxWeaponFamily.SWORD -> {
                // Cruciform blade glint + rising edge star spike
                val edgeLen = burstRadius * 1.15f
                val guardLen = burstRadius * 0.65f
                PixelVfxRasterizer.line(
                    buffer,
                    cx - dirX * (guardLen * 0.6f),
                    cy - dirY * (guardLen * 0.6f) + 1f,
                    cx + dirX * edgeLen,
                    cy + dirY * edgeLen + 1f,
                    darkOutline,
                )
                PixelVfxRasterizer.line(
                    buffer,
                    cx - dirX * (guardLen * 0.5f),
                    cy - dirY * (guardLen * 0.5f),
                    cx + dirX * edgeLen,
                    cy + dirY * edgeLen,
                    whiteCore,
                )
                PixelVfxRasterizer.line(
                    buffer,
                    cx - nx * guardLen,
                    cy - ny * guardLen,
                    cx + nx * guardLen,
                    cy + ny * guardLen,
                    primaryColor,
                )
                PixelVfxRasterizer.line(
                    buffer,
                    cx - dirX * (4f * s) + nx * (4f * s),
                    cy - dirY * (4f * s) + ny * (4f * s),
                    cx + dirX * (10f * s) - nx * (10f * s),
                    cy + dirY * (10f * s) - ny * (10f * s),
                    secondaryColor,
                )
            }

            effectiveFamily == VfxWeaponFamily.DAGGER || isClawStyle -> {
                // Twin X-cross shinobi / claw prism shards
                val arm = burstRadius * 0.9f
                val prongCount = if (isClawStyle) 3 else 2
                for (i in 0 until prongCount) {
                    val lat = (i - (prongCount - 1) * 0.5f) * (5.5f * s)
                    val sx = cx - dirX * (arm * 0.5f) + nx * lat
                    val sy = cy - dirY * (arm * 0.5f) + ny * lat
                    val ex = cx + dirX * arm + nx * (lat * 1.2f)
                    val ey = cy + dirY * arm + ny * (lat * 1.2f)
                    PixelVfxRasterizer.line(buffer, sx, sy + 1f, ex, ey + 1f, darkOutline)
                    PixelVfxRasterizer.line(buffer, sx, sy, ex, ey, if (i % 2 == 0) primaryColor else secondaryColor)
                }
                PixelVfxRasterizer.line(buffer, cx - arm * 0.45f, cy - arm * 0.45f, cx + arm * 0.45f, cy + arm * 0.45f, whiteCore)
                PixelVfxRasterizer.line(buffer, cx - arm * 0.45f, cy + arm * 0.45f, cx + arm * 0.45f, cy - arm * 0.45f, secondaryColor)
            }

            effectiveFamily == VfxWeaponFamily.BOW -> {
                // Vertical crescent bow limbs + taut draw string + notched arrow glint
                val limbSpan = burstRadius * 1.05f
                val notchBack = -dirX * (5f * s)
                val notchBackY = -dirY * (5f * s)
                val topX = cx + nx * limbSpan + notchBack
                val topY = cy + ny * limbSpan + notchBackY
                val botX = cx - nx * limbSpan + notchBack
                val botY = cy - ny * limbSpan + notchBackY
                val apexX = cx + dirX * (6f * s)
                val apexY = cy + dirY * (6f * s)
                PixelVfxRasterizer.line(buffer, topX, topY, apexX, apexY, primaryColor)
                PixelVfxRasterizer.line(buffer, botX, botY, apexX, apexY, primaryColor)
                PixelVfxRasterizer.line(buffer, topX, topY, botX, botY, secondaryColor)
                PixelVfxRasterizer.line(buffer, cx - dirX * (3f * s), cy - dirY * (3f * s), cx + dirX * burstRadius * 1.1f, cy + dirY * burstRadius * 1.1f, whiteCore)
            }

            effectiveFamily == VfxWeaponFamily.BLASTER -> {
                // Targeting reticle frame [ ] + forward barrel ignition aperture
                val boxHalf = burstRadius * 0.72f
                val cornerLen = boxHalf * 0.52f
                for (sx in listOf(-1f, 1f)) {
                    for (sy in listOf(-1f, 1f)) {
                        val bx = cx + sx * boxHalf
                        val by = cy + sy * boxHalf
                        PixelVfxRasterizer.line(buffer, bx, by, bx - sx * cornerLen, by, primaryColor)
                        PixelVfxRasterizer.line(buffer, bx, by, bx, by - sy * cornerLen, secondaryColor)
                    }
                }
                PixelVfxRasterizer.line(
                    buffer,
                    cx,
                    cy,
                    cx + dirX * (burstRadius * 1.1f),
                    cy + dirY * (burstRadius * 1.1f),
                    whiteCore,
                )
            }

            effectiveFamily == VfxWeaponFamily.STAFF -> {
                // Rotating mystic crest ring + 4 cardinal rune pillars
                val ringR = burstRadius * 0.85f
                val segs = 12
                for (i in 0 until segs) {
                    val a0 = i * (2.0 * PI / segs) + p * 1.8
                    val a1 = (i + 1) * (2.0 * PI / segs) + p * 1.8
                    val x0 = cx + (cos(a0) * ringR).toFloat()
                    val y0 = cy + (sin(a0) * ringR).toFloat()
                    val x1 = cx + (cos(a1) * ringR).toFloat()
                    val y1 = cy + (sin(a1) * ringR).toFloat()
                    PixelVfxRasterizer.line(buffer, x0, y0, x1, y1, if (i % 2 == 0) primaryColor else secondaryColor)
                }
                PixelVfxRasterizer.line(buffer, cx, cy - burstRadius * 1.05f, cx, cy + burstRadius * 0.55f, whiteCore)
            }

            effectiveFamily == VfxWeaponFamily.AXE -> {
                // Heavy crescent cleaver bracket + perpendicular seismic shock bar
                val cleaverR = burstRadius * 0.95f
                val steps = 8
                var prevX = cx + cos((baseAngle - 0.95f).toDouble()).toFloat() * cleaverR
                var prevY = cy + sin((baseAngle - 0.95f).toDouble()).toFloat() * cleaverR
                for (i in 1..steps) {
                    val a = baseAngle - 0.95f + (i.toFloat() / steps) * 1.90f
                    val tx = cx + cos(a.toDouble()).toFloat() * cleaverR
                    val ty = cy + sin(a.toDouble()).toFloat() * cleaverR
                    PixelVfxRasterizer.line(buffer, prevX + 1f, prevY + 1f, tx + 1f, ty + 1f, darkOutline)
                    PixelVfxRasterizer.line(buffer, prevX, prevY, tx, ty, primaryColor)
                    prevX = tx
                    prevY = ty
                }
                val barHalf = burstRadius * 0.78f
                PixelVfxRasterizer.line(buffer, cx - nx * barHalf, cy - ny * barHalf, cx + nx * barHalf, cy + ny * barHalf, secondaryColor)
            }

            effectiveFamily == VfxWeaponFamily.SPEAR -> {
                // Needle thrust spearhead chevron pointing toward facingTarget
                val tipDist = burstRadius * 1.25f
                val backDist = burstRadius * 0.45f
                val tipX = cx + dirX * tipDist
                val tipY = cy + dirY * tipDist
                val lX = cx - dirX * backDist + nx * (burstRadius * 0.55f)
                val lY = cy - dirY * backDist + ny * (burstRadius * 0.55f)
                val rX = cx - dirX * backDist - nx * (burstRadius * 0.55f)
                val rY = cy - dirY * backDist - ny * (burstRadius * 0.55f)
                PixelVfxRasterizer.line(buffer, cx - dirX * (backDist * 1.1f), cy - dirY * (backDist * 1.1f), tipX, tipY, whiteCore)
                PixelVfxRasterizer.line(buffer, tipX, tipY, lX, lY, primaryColor)
                PixelVfxRasterizer.line(buffer, tipX, tipY, rX, rY, primaryColor)
                PixelVfxRasterizer.line(buffer, lX, lY, rX, rY, secondaryColor)
            }

            effectiveFamily == VfxWeaponFamily.COMBINED_WEAPON -> {
                // Multi-point penta convergence crest
                val vertices = 5
                val cr = burstRadius * 0.95f
                for (i in 0 until vertices) {
                    val a = baseAngle + i * (2.0 * PI / vertices).toFloat()
                    val vx = cx + cos(a.toDouble()).toFloat() * cr
                    val vy = cy + sin(a.toDouble()).toFloat() * cr
                    PixelVfxRasterizer.line(buffer, cx, cy, vx, vy, if (i % 2 == 0) primaryColor else secondaryColor)
                    PixelVfxRasterizer.dot(buffer, vx, vy, whiteCore, decayAlpha)
                }
            }

            isShieldStyle -> {
                // Hexagonal Aegis crest outline at weaponTip
                val r = burstRadius * 0.88f
                val sides = 6
                for (i in 0 until sides) {
                    val a0 = i * (2.0 * PI / sides)
                    val a1 = (i + 1) * (2.0 * PI / sides)
                    PixelVfxRasterizer.line(
                        buffer,
                        cx + (cos(a0) * r).toFloat(),
                        cy + (sin(a0) * r).toFloat(),
                        cx + (cos(a1) * r).toFloat(),
                        cy + (sin(a1) * r).toFloat(),
                        if (i % 2 == 0) primaryColor else secondaryColor,
                    )
                }
            }

            else -> {
                // Signature Unique / Special Form diamond crest + tilted starburst arms
                val d = burstRadius * 0.9f
                PixelVfxRasterizer.line(buffer, cx, cy - d, cx + d * 0.7f, cy, primaryColor)
                PixelVfxRasterizer.line(buffer, cx + d * 0.7f, cy, cx, cy + d, secondaryColor)
                PixelVfxRasterizer.line(buffer, cx, cy + d, cx - d * 0.7f, cy, primaryColor)
                PixelVfxRasterizer.line(buffer, cx - d * 0.7f, cy, cx, cy - d, secondaryColor)
                PixelVfxRasterizer.line(buffer, cx - d * 0.55f, cy, cx + d * 0.55f, cy, whiteCore)
            }
        }

        // 3. Alternate Weapon Layer E Signature Crest Overlays
        val lowerMotif = motifStyle.lowercase()
        val hasAltWeapon = !equippedAlternateWeaponId.isNullOrBlank() || lowerMotif.startsWith("alt_")
        if (hasAltWeapon) {
            val altIdLower = equippedAlternateWeaponId?.lowercase().orEmpty()
            when {
                lowerMotif.startsWith("alt_specops") || altIdLower.contains("specops") -> {
                    // Black-Ops twin obsidian rail-sheath brackets framing weapon flash
                    val railR = burstRadius * 1.12f
                    PixelVfxRasterizer.line(
                        buffer,
                        cx - dirX * (6f * s) + nx * (4f * s),
                        cy - dirY * (6f * s) + ny * (4f * s),
                        cx + dirX * railR + nx * (4f * s),
                        cy + dirY * railR + ny * (4f * s),
                        obsidianAccent,
                    )
                    PixelVfxRasterizer.line(
                        buffer,
                        cx - dirX * (6f * s) - nx * (4f * s),
                        cy - dirY * (6f * s) - ny * (4f * s),
                        cx + dirX * railR - nx * (4f * s),
                        cy + dirY * railR - ny * (4f * s),
                        obsidianAccent,
                    )
                }
                lowerMotif.startsWith("alt_machine") || altIdLower.contains("machine") -> {
                    // Stepped cog-wheel radial gear teeth around weaponTip
                    val cogR = burstRadius * 0.98f
                    for (tooth in 0 until 6) {
                        val a = baseAngle + tooth * (PI / 3.0).toFloat() + p * 1.5f
                        val tx0 = cx + cos(a.toDouble()).toFloat() * (cogR * 0.72f)
                        val ty0 = cy + sin(a.toDouble()).toFloat() * (cogR * 0.72f)
                        val tx1 = cx + cos(a.toDouble()).toFloat() * cogR
                        val ty1 = cy + sin(a.toDouble()).toFloat() * cogR
                        PixelVfxRasterizer.line(buffer, tx0, ty0, tx1, ty1, secondaryColor)
                    }
                }
                lowerMotif.startsWith("alt_challenge") || altIdLower.contains("challenge") -> {
                    // High-contrast double halo diamond nodes
                    val outerR = burstRadius * 1.18f
                    for (k in 0 until 4) {
                        val a = k * (PI / 2.0) + p * 2.2
                        val px = cx + (cos(a) * outerR).toFloat()
                        val py = cy + (sin(a) * outerR).toFloat()
                        PixelVfxRasterizer.dot(buffer, px - 1f, py, darkOutline)
                        PixelVfxRasterizer.dot(buffer, px, py, primaryColor, decayAlpha)
                    }
                }
                lowerMotif.startsWith("alt_mastered") || altIdLower.contains("mastered") -> {
                    // 4-point Master Lotus sanctuary motes orbiting crest
                    val lotusR = burstRadius * 1.15f
                    for (k in 0 until 4) {
                        val a = k * (PI / 2.0) + PI / 4.0 + p * 1.6
                        val px = cx + (cos(a) * lotusR).toFloat()
                        val py = cy + (sin(a) * lotusR).toFloat()
                        drawAuraMotifParticle(
                            buffer = buffer,
                            x = px,
                            y = py,
                            color = secondaryColor,
                            outlineColor = darkOutline,
                            shape = VfxParticleShape.STAR_CROSS,
                            phase = p,
                            alpha = decayAlpha,
                        )
                    }
                }
            }
        }

        // 4. Motif-Shaped Summon Sparks
        val sparkCount = 4
        for (i in 0 until sparkCount) {
            val angle = baseAngle + i * (2.0 * PI / sparkCount) + p * 1.2
            val dist = burstRadius * (0.7f + 0.35f * igniteP)
            drawAuraMotifParticle(
                buffer = buffer,
                x = cx + (cos(angle) * dist).toFloat(),
                y = cy + (sin(angle) * dist).toFloat(),
                color = if (i % 2 == 0) primaryColor else secondaryColor,
                outlineColor = darkOutline,
                shape = particleShape,
                phase = p,
                alpha = decayAlpha,
            )
        }
    }

    fun renderBlasterMuzzleFlashToBuffer(
        buffer: PixelVfxBuffer,
        origin: Offset,
        pattern: VfxRenderPattern,
        primaryColor: Int,
        secondaryColor: Int,
        progress: Float,
        scale: Float = 1.0f,
        weaponStyle: Hd2dWeaponStyle? = null,
        energyMotif: RangerEnergyMotif? = null,
        gridPowerStyle: GridPowerVfxStyle? = null,
        target: Offset? = null,
        motifStyle: String = "global_default",
    ) {
        val flashP = (progress / 0.4f).coerceIn(0f, 1f)
        if (flashP >= 1f) return
        val s = scale.coerceIn(0.6f, 2.2f)
        val archetype = resolveBlasterArchetype(weaponStyle, energyMotif, gridPowerStyle, motifStyle)
        val alpha = (1f - flashP).coerceIn(0f, 1f)
        val whiteCore = PixelVfxBuffer.argb(255, 255, 255, 255)

        val dirX: Float
        val dirY: Float
        if (target != null) {
            val dx = target.x - origin.x
            val dy = target.y - origin.y
            val len = kotlin.math.hypot(dx, dy)
            if (len >= 1e-3f) {
                dirX = dx / len
                dirY = dy / len
            } else {
                dirX = 1f
                dirY = 0f
            }
        } else {
            dirX = 1f
            dirY = 0f
        }
        val nx = -dirY
        val ny = dirX

        val emitterPoints = when (archetype) {
            BlasterPresentationArchetype.DUAL_EMITTER -> {
                val dualSpread = 9f * s
                listOf(
                    Offset(origin.x + nx * dualSpread, origin.y + ny * dualSpread),
                    Offset(origin.x - nx * dualSpread, origin.y - ny * dualSpread),
                )
            }
            else -> listOf(origin)
        }

        val radiusBoost = if (archetype == BlasterPresentationArchetype.HEAVY_CANNON) 1.45f else 1.0f
        val radius = (4f + flashP * 12f) * s * radiusBoost

        for (emitter in emitterPoints) {
            val cx = emitter.x
            val cy = emitter.y

            // Muzzle ignition core
            PixelVfxRasterizer.dot(buffer, cx, cy, primaryColor, alpha)
            PixelVfxRasterizer.dot(buffer, cx - 1f, cy, secondaryColor, alpha)
            PixelVfxRasterizer.dot(buffer, cx + 1f, cy, secondaryColor, alpha)
            PixelVfxRasterizer.dot(buffer, cx, cy - 1f, whiteCore, alpha * 0.9f)

            if (archetype == BlasterPresentationArchetype.HEAVY_CANNON) {
                // Heavy cannon perpendicular recoil shock bar
                val barHalf = 6f * s * (1f - flashP * 0.3f)
                PixelVfxRasterizer.line(
                    buffer,
                    cx - nx * barHalf,
                    cy - ny * barHalf,
                    cx + nx * barHalf,
                    cy + ny * barHalf,
                    secondaryColor,
                )
            }

            // Radial launch sparks
            val sparkCount = if (archetype == BlasterPresentationArchetype.HEAVY_CANNON) 8 else 6
            for (i in 0 until sparkCount) {
                val angle = i * (2.0 * PI / sparkCount) + flashP * 2.0
                val dist = radius * (0.6f + flashP * 0.4f)
                val px = cx + (cos(angle) * dist).toFloat()
                val py = cy + (sin(angle) * dist).toFloat()
                PixelVfxRasterizer.dot(buffer, px, py, primaryColor, alpha)
            }
        }
    }

    fun renderBlasterBarrageToBuffer(
        buffer: PixelVfxBuffer,
        origins: List<Offset>,
        targets: List<Offset>,
        pattern: VfxRenderPattern,
        primaryColor: Int,
        secondaryColor: Int,
        progress: Float,
        hitCount: Int = 1,
        scale: Float = 1.0f,
        weaponStyle: Hd2dWeaponStyle? = null,
        energyMotif: RangerEnergyMotif? = null,
        gridPowerStyle: GridPowerVfxStyle? = null,
        particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
        motifStyle: String = "global_default",
        latchedOrigins: Map<Int, Offset> = emptyMap(),
    ) {
        val pairCount = maxOf(origins.size, targets.size, 1)
        val safeBolts = normalizeRenderHitCount(hitCount)
        val s = scale.coerceIn(0.6f, 2.2f)
        val darkOutline = PixelVfxBuffer.argb(255, 5, 7, 12)
        val whiteCore = PixelVfxBuffer.argb(255, 255, 255, 255)
        val archetype = resolveBlasterArchetype(weaponStyle, energyMotif, gridPowerStyle, motifStyle)

        for (pairIdx in 0 until pairCount) {
            val defaultOrigin = origins.getOrElse(pairIdx) { origins.firstOrNull() ?: Offset(50f, 50f) }
            val target = targets.getOrElse(pairIdx) { targets.firstOrNull() ?: Offset(150f, 150f) }

            for (b in 0 until safeBolts) {
                val staggerOffset = blasterBoltLaunchStart(b, safeBolts)
                val activeWindow = (0.86f - staggerOffset).coerceAtLeast(0.36f)
                val effectiveProgress = ((progress - staggerOffset) / activeWindow).coerceIn(0f, 1f)
                if (effectiveProgress <= 0f || effectiveProgress >= 1f) continue

                val key = pairIdx * MAX_RENDERED_HIT_COUNT + b
                val baseOrigin = latchedOrigins[key] ?: defaultOrigin

                val dxRaw = target.x - baseOrigin.x
                val dyRaw = target.y - baseOrigin.y
                val totalDist = kotlin.math.hypot(dxRaw, dyRaw).coerceAtLeast(1f)
                val dirX = dxRaw / totalDist
                val dirY = dyRaw / totalDist
                val nx = -dirY
                val ny = dirX

                val travelP = (effectiveProgress / 0.68f).coerceIn(0f, 1f)
                val impactP = ((effectiveProgress - 0.68f) / 0.32f).coerceIn(0f, 1f)

                val centerIdx = (safeBolts - 1) / 2f
                val salvoLateralOffset = (b - centerIdx) * (if (safeBolts <= 3) 7f * s else 4.5f * s)

                when (archetype) {
                    BlasterPresentationArchetype.DUAL_EMITTER -> {
                        // Dual pistols/grips fire from two distinct lateral emitter origins converging on target
                        val dualSpread = 14f * s
                        val barrelSides = if (safeBolts == 1) listOf(-1f, 1f) else listOf(if (b % 2 == 0) -1f else 1f)
                        for (barrelSign in barrelSides) {
                            val emitterStart = Offset(
                                x = baseOrigin.x + nx * (barrelSign * dualSpread + salvoLateralOffset * 0.4f),
                                y = baseOrigin.y + ny * (barrelSign * dualSpread + salvoLateralOffset * 0.4f),
                            )
                            val dest = Offset(
                                x = target.x + nx * (barrelSign * 4f * s + salvoLateralOffset * 0.35f),
                                y = target.y + ny * (barrelSign * 4f * s + salvoLateralOffset * 0.35f),
                            )
                            val bDx = dest.x - emitterStart.x
                            val bDy = dest.y - emitterStart.y
                            val bLen = kotlin.math.hypot(bDx, bDy).coerceAtLeast(1f)
                            val bDirX = bDx / bLen
                            val bDirY = bDy / bLen
                            val bNx = -bDirY
                            val bNy = bDirX

                            val hx = emitterStart.x + bDx * travelP
                            val hy = emitterStart.y + bDy * travelP

                            if (effectiveProgress < 0.68f) {
                                val tailX = hx - bDirX * 10f * s
                                val tailY = hy - bDirY * 10f * s
                                PixelVfxRasterizer.line(buffer, tailX + bNx, tailY + bNy, hx + bNx, hy + bNy, darkOutline)
                                PixelVfxRasterizer.line(buffer, tailX - bNx, tailY - bNy, hx - bNx, hy - bNy, darkOutline)
                                PixelVfxRasterizer.line(buffer, tailX, tailY, hx, hy, if (barrelSign < 0f) primaryColor else secondaryColor)
                                PixelVfxRasterizer.dot(buffer, hx, hy, whiteCore)
                                PixelVfxRasterizer.dot(buffer, hx - bDirX * 2f, hy - bDirY * 2f, primaryColor)
                            } else {
                                val radius = (4f + impactP * 11f) * s
                                val alpha = (1f - impactP).coerceIn(0f, 1f)
                                for (sp in 0 until 6) {
                                    val angle = sp * (2.0 * PI / 6) + barrelSign * 0.4
                                    val sx = dest.x + (cos(angle) * radius).toFloat()
                                    val sy = dest.y + (sin(angle) * radius).toFloat()
                                    PixelVfxRasterizer.dot(buffer, sx, sy, if (sp % 2 == 0) primaryColor else secondaryColor, alpha)
                                }
                                PixelVfxRasterizer.dot(buffer, dest.x, dest.y, whiteCore, alpha)
                            }
                        }
                    }

                    BlasterPresentationArchetype.HEAVY_CANNON -> {
                        // Heavy cannon plasma slug: thick armored multi-pixel core, wide jacket, trailing wake nodes, double blast rings
                        val start = Offset(baseOrigin.x + nx * (salvoLateralOffset * 0.35f), baseOrigin.y + ny * (salvoLateralOffset * 0.35f))
                        val dest = Offset(target.x + nx * (salvoLateralOffset * 0.5f), target.y + ny * (salvoLateralOffset * 0.5f))
                        val hx = start.x + (dest.x - start.x) * travelP
                        val hy = start.y + (dest.y - start.y) * travelP

                        if (effectiveProgress < 0.68f) {
                            val slugLen = 14f * s
                            val tailX = hx - dirX * slugLen
                            val tailY = hy - dirY * slugLen
                            // Heavy 5-band plasma slug body
                            for (band in -3..3) {
                                val ox = nx * band
                                val oy = ny * band
                                val bandColor = when (kotlin.math.abs(band)) {
                                    0 -> whiteCore
                                    1 -> primaryColor
                                    2 -> secondaryColor
                                    else -> darkOutline
                                }
                                PixelVfxRasterizer.line(buffer, tailX + ox, tailY + oy, hx + ox, hy + oy, bandColor)
                            }
                            // Leading heavy plasma warhead nose (3x3 cluster)
                            for (wx in -2..2) {
                                for (wy in -2..2) {
                                    if (kotlin.math.abs(wx) + kotlin.math.abs(wy) <= 3) {
                                        val c = if (wx == 0 && wy == 0) whiteCore else primaryColor
                                        PixelVfxRasterizer.dot(buffer, hx + wx, hy + wy, c)
                                    }
                                }
                            }
                            // Trailing plasma wake compression rings
                            val wakeX = tailX - dirX * 4f * s
                            val wakeY = tailY - dirY * 4f * s
                            PixelVfxRasterizer.line(
                                buffer,
                                wakeX - nx * 4f * s,
                                wakeY - ny * 4f * s,
                                wakeX + nx * 4f * s,
                                wakeY + ny * 4f * s,
                                secondaryColor,
                            )
                        } else {
                            // Expanded heavy concentric impact shock rings
                            val outerRadius = (7f + impactP * 18f) * s
                            val innerRadius = outerRadius * 0.55f
                            val alpha = (1f - impactP * 0.85f).coerceIn(0.15f, 1f)
                            val ringSteps = 12
                            for (sp in 0 until ringSteps) {
                                val angle = sp * (2.0 * PI / ringSteps)
                                val ox = dest.x + (cos(angle) * outerRadius).toFloat()
                                val oy = dest.y + (sin(angle) * outerRadius).toFloat()
                                val ix = dest.x + (cos(angle) * innerRadius).toFloat()
                                val iy = dest.y + (sin(angle) * innerRadius).toFloat()
                                PixelVfxRasterizer.dot(buffer, ox, oy, primaryColor, alpha)
                                PixelVfxRasterizer.dot(buffer, ix, iy, secondaryColor, alpha)
                            }
                            drawAuraMotifParticle(
                                buffer = buffer,
                                x = dest.x,
                                y = dest.y,
                                color = whiteCore,
                                outlineColor = darkOutline,
                                shape = particleShape,
                                phase = impactP,
                                alpha = alpha,
                            )
                        }
                    }

                    BlasterPresentationArchetype.SONIC_WAVE -> {
                        // Sonic Fin / Sonic Pulse: expanding concentric curved wave/pulse arcs propagating along trajectory
                        val start = Offset(baseOrigin.x, baseOrigin.y + salvoLateralOffset * 0.3f)
                        val dest = Offset(target.x, target.y + salvoLateralOffset * 0.4f)
                        val hx = start.x + (dest.x - start.x) * travelP
                        val hy = start.y + (dest.y - start.y) * travelP
                        val baseAngle = kotlin.math.atan2(dirY.toDouble(), dirX.toDouble())

                        if (effectiveProgress < 0.68f) {
                            // 3 nested propagating crescent wavefront arcs widening with travelP
                            for (ring in 0 until 3) {
                                val lag = ring * 6f * s
                                val arcCenterX = hx - dirX * lag
                                val arcCenterY = hy - dirY * lag
                                val arcRadius = (6f + travelP * 11f + ring * 3.5f) * s
                                val arcSteps = 11
                                for (step in 0 until arcSteps) {
                                    val frac = (step.toFloat() / (arcSteps - 1)) - 0.5f
                                    val theta = baseAngle + frac * (PI * 0.72)
                                    val wx = arcCenterX + (cos(theta) * arcRadius).toFloat()
                                    val wy = arcCenterY + (sin(theta) * arcRadius).toFloat()
                                    val waveColor = when (ring) {
                                        0 -> whiteCore
                                        1 -> primaryColor
                                        else -> secondaryColor
                                    }
                                    PixelVfxRasterizer.dot(buffer, wx - dirX, wy - dirY, darkOutline)
                                    PixelVfxRasterizer.dot(buffer, wx, wy, waveColor, (1f - ring * 0.2f).coerceIn(0.4f, 1f))
                                }
                            }
                        } else {
                            // Concentric sonic resonance rings at target
                            val sonicRadius = (8f + impactP * 16f) * s
                            val alpha = (1f - impactP).coerceIn(0f, 1f)
                            val steps = 16
                            for (sp in 0 until steps) {
                                val theta = sp * (2.0 * PI / steps)
                                val rx = dest.x + (cos(theta) * sonicRadius).toFloat()
                                val ry = dest.y + (sin(theta) * sonicRadius).toFloat()
                                PixelVfxRasterizer.dot(buffer, rx, ry, if (sp % 2 == 0) primaryColor else secondaryColor, alpha)
                            }
                        }
                    }

                    BlasterPresentationArchetype.STANDARD_LASER -> {
                        // Standard Ranger laser blaster bolt: crisp directional laser core + stepped energy jacket + 6-point impact burst
                        val start = Offset(baseOrigin.x + nx * (salvoLateralOffset * 0.45f), baseOrigin.y + ny * (salvoLateralOffset * 0.45f))
                        val dest = Offset(target.x + nx * salvoLateralOffset, target.y + ny * salvoLateralOffset)
                        val hx = start.x + (dest.x - start.x) * travelP
                        val hy = start.y + (dest.y - start.y) * travelP

                        if (effectiveProgress < 0.68f) {
                            val boltLen = 11f * s
                            val tailX = hx - dirX * boltLen
                            val tailY = hy - dirY * boltLen
                            PixelVfxRasterizer.line(buffer, tailX + nx, tailY + ny, hx + nx, hy + ny, darkOutline)
                            PixelVfxRasterizer.line(buffer, tailX - nx, tailY - ny, hx - nx, hy - ny, darkOutline)
                            PixelVfxRasterizer.line(buffer, tailX, tailY, hx, hy, secondaryColor)
                            PixelVfxRasterizer.line(
                                buffer,
                                hx - dirX * (boltLen * 0.55f),
                                hy - dirY * (boltLen * 0.55f),
                                hx,
                                hy,
                                primaryColor,
                            )
                            PixelVfxRasterizer.dot(buffer, hx, hy, whiteCore)
                        } else {
                            val radius = (4f + impactP * 13f) * s
                            val alpha = (1f - impactP).coerceIn(0f, 1f)
                            for (sp in 0 until 6) {
                                val angle = sp * (2.0 * PI / 6) + b * 0.3
                                val dist = radius * (0.5f + impactP * 0.5f)
                                val sx = dest.x + (cos(angle) * dist).toFloat()
                                val sy = dest.y + (sin(angle) * dist).toFloat()
                                PixelVfxRasterizer.dot(buffer, sx, sy, primaryColor, alpha)
                            }
                            PixelVfxRasterizer.dot(buffer, dest.x, dest.y, secondaryColor, alpha)
                            drawAuraMotifParticle(
                                buffer = buffer,
                                x = dest.x,
                                y = dest.y,
                                color = if (b % 2 == 0) primaryColor else secondaryColor,
                                outlineColor = darkOutline,
                                shape = particleShape,
                                phase = impactP,
                                alpha = alpha,
                            )
                        }
                    }
                }
            }
        }
    }

    fun renderImpactToBuffer(
        buffer: PixelVfxBuffer,
        center: Offset,
        pattern: VfxRenderPattern,
        primaryColor: Int,
        secondaryColor: Int,
        progress: Float
    ) {
        val radius = 8f + progress * 24f
        val alpha = (1f - progress).coerceIn(0f, 1f)

        val cx = center.x
        val cy = center.y
        val sparkCount = 8
        for (i in 0 until sparkCount) {
            val angle = i * (2.0 * PI / sparkCount)
            val dist = radius * (0.5f + progress * 0.5f)
            val px = cx + (cos(angle) * dist).toFloat()
            val py = cy + (sin(angle) * dist).toFloat()
            
            PixelVfxRasterizer.dot(buffer, px, py, primaryColor, alpha)
            PixelVfxRasterizer.dot(buffer, cx, cy, secondaryColor, alpha)
        }
    }

    fun renderEnergyBlastToBuffer(
        buffer: PixelVfxBuffer,
        origins: List<Offset>,
        targets: List<Offset>,
        pattern: VfxRenderPattern,
        primaryColor: Int,
        secondaryColor: Int,
        progress: Float,
        isSequential: Boolean = false,
        staggerDelay: Float = 0.12f,
        isCentralizedAoe: Boolean = false,
        aoeCenter: Offset? = null
    ) {
        val count = maxOf(origins.size, targets.size, 1)
        for (i in 0 until count) {
            val origin = origins.getOrElse(i) { origins.firstOrNull() ?: Offset(50f, 50f) }
            val target = if (isCentralizedAoe && aoeCenter != null) aoeCenter else targets.getOrElse(i) { targets.firstOrNull() ?: Offset(150f, 150f) }

            val effectiveProgress = if (isSequential) {
                val projStart = i * staggerDelay
                val activeDuration = (0.68f - projStart).coerceAtLeast(0.3f)
                ((progress - projStart) / activeDuration).coerceIn(0f, 1f)
            } else {
                progress
            }

            if (effectiveProgress <= 0f || effectiveProgress >= 1f) continue

            val travelP = (effectiveProgress / 0.68f).coerceIn(0f, 1f)
            val impactP = ((effectiveProgress - 0.68f) / 0.32f).coerceIn(0f, 1f)

            val hx = origin.x + (target.x - origin.x) * travelP
            val hy = origin.y + (target.y - origin.y) * travelP

            if (effectiveProgress < 0.68f) {
                PixelVfxRasterizer.dot(buffer, hx, hy, primaryColor)
                PixelVfxRasterizer.dot(buffer, hx - 1f, hy, secondaryColor)
            } else {
                val radius = 4f + impactP * 14f
                val alpha = (1f - impactP).coerceIn(0f, 1f)
                for (s in 0 until 6) {
                    val angle = s * (2.0 * PI / 6)
                    val dist = radius * (0.5f + impactP * 0.5f)
                    val sx = target.x + (cos(angle) * dist).toFloat()
                    val sy = target.y + (sin(angle) * dist).toFloat()
                    PixelVfxRasterizer.dot(buffer, sx, sy, primaryColor, alpha)
                }
                PixelVfxRasterizer.dot(buffer, target.x, target.y, secondaryColor, alpha)
            }
        }
    }

    fun renderEnergyBeamToBuffer(
        buffer: PixelVfxBuffer,
        origin: Offset,
        target: Offset,
        pattern: VfxRenderPattern,
        primaryColor: Int,
        secondaryColor: Int,
        progress: Float,
        scale: Float = 1.0f,
        emitterIndex: Int = 0,
        emitterCount: Int = 1,
        convergenceMode: BeamConvergenceMode = BeamConvergenceMode.SIMULTANEOUS,
        convergencePoint: Offset? = null,
        particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
        motifStyle: String = "global_default",
        comboStyle: ComboVfxStyle? = null,
    ) {
        if (progress < 0.12f || progress > 0.96f) return
        val s = scale.coerceIn(0.6f, 2.2f)
        val safeEmitters = emitterCount.coerceAtLeast(1)
        val safeIndex = emitterIndex.coerceIn(0, safeEmitters - 1)

        // Sequential ignition stagger when SEQUENTIAL mode is active
        val staggerDelay = if (convergenceMode == BeamConvergenceMode.SEQUENTIAL && safeEmitters > 1) {
            (safeIndex.toFloat() / safeEmitters) * 0.24f
        } else {
            0f
        }
        val activeStart = 0.16f + staggerDelay
        if (progress < activeStart) return
        val beamP = ((progress - activeStart) / (0.95f - activeStart).coerceAtLeast(0.25f)).coerceIn(0f, 1f)
        if (beamP <= 0f) return

        val darkOutline = PixelVfxBuffer.argb(255, 5, 7, 12)
        val whiteCore = PixelVfxBuffer.argb(255, 255, 255, 255)
        val isConvergence = pattern == VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE || safeEmitters > 1
        val baseWidth = (if (isConvergence) 5.0f else 5.5f) * s

        val nexus = if (convergenceMode == BeamConvergenceMode.STAGED_NEXUS && safeEmitters > 1) {
            convergencePoint ?: Offset(
                x = origin.x + (target.x - origin.x) * 0.58f,
                y = origin.y + (target.y - origin.y) * 0.58f,
            )
        } else {
            null
        }

        if (nexus != null) {
            // Segment 1: Emitter origin -> Convergence Nexus
            val seg1Reach = (beamP / 0.35f).coerceIn(0f, 1f)
            drawBeamSegment(
                buffer = buffer,
                start = origin,
                end = Offset(
                    x = origin.x + (nexus.x - origin.x) * seg1Reach,
                    y = origin.y + (nexus.y - origin.y) * seg1Reach,
                ),
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                darkOutline = darkOutline,
                whiteCore = whiteCore,
                baseWidth = baseWidth * 0.85f,
                progress = progress,
                beamP = beamP,
                phaseOffset = safeIndex * 1.15f,
                particleShape = particleShape,
            )

            // Nexus fusion ring + Segment 2: Convergence Nexus -> Target
            if (beamP >= 0.28f) {
                val seg2P = ((beamP - 0.28f) / 0.72f).coerceIn(0f, 1f)
                val nexusRadius = (6f + 3f * sin(progress * 18.0).toFloat()) * s
                for (i in 0 until 8) {
                    val angle = i * (2.0 * PI / 8) + progress * 6.0
                    val rx = nexus.x + (cos(angle) * nexusRadius).toFloat()
                    val ry = nexus.y + (sin(angle) * nexusRadius).toFloat()
                    PixelVfxRasterizer.dot(buffer, rx, ry, if (i % 2 == 0) primaryColor else secondaryColor, 0.9f)
                }
                PixelVfxRasterizer.dot(buffer, nexus.x, nexus.y, whiteCore)

                drawBeamSegment(
                    buffer = buffer,
                    start = nexus,
                    end = Offset(
                        x = nexus.x + (target.x - nexus.x) * seg2P,
                        y = nexus.y + (target.y - nexus.y) * seg2P,
                    ),
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor,
                    darkOutline = darkOutline,
                    whiteCore = whiteCore,
                    baseWidth = baseWidth * 1.15f,
                    progress = progress,
                    beamP = seg2P,
                    phaseOffset = safeIndex * 0.8f,
                    particleShape = particleShape,
                )
            }
        } else {
            val reachP = (beamP / 0.22f).coerceIn(0f, 1f)
            val currentEnd = Offset(
                x = origin.x + (target.x - origin.x) * reachP,
                y = origin.y + (target.y - origin.y) * reachP,
            )
            drawBeamSegment(
                buffer = buffer,
                start = origin,
                end = currentEnd,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                darkOutline = darkOutline,
                whiteCore = whiteCore,
                baseWidth = baseWidth,
                progress = progress,
                beamP = beamP,
                phaseOffset = safeIndex * 1.05f,
                particleShape = particleShape,
            )
        }

        // Emitter muzzle anchor flare
        PixelVfxRasterizer.dot(buffer, origin.x, origin.y, whiteCore)
        PixelVfxRasterizer.dot(buffer, origin.x - 1f, origin.y, primaryColor)
        PixelVfxRasterizer.dot(buffer, origin.x + 1f, origin.y, secondaryColor)

        // Target impact plasma starburst & residue
        val tSec = progress * 1.04f
        val impactAlpha = if (beamP > 0.6f) ((1f - beamP) / 0.4f).coerceIn(0f, 1f) else 1f
        val bx = target.x
        val by = target.y
        val sparkCount = if (isConvergence) 10 else 8
        for (i in 0 until sparkCount) {
            val angle = i * (2.0 * PI / sparkCount) + tSec * 5f + safeIndex * 0.4f
            val dist = (12f + (if (isConvergence) 4f else 0f)) * s * (0.5f + beamP * 0.5f)
            val sx = bx + (cos(angle) * dist).toFloat()
            val sy = by + (sin(angle) * dist).toFloat()
            PixelVfxRasterizer.dot(buffer, sx, sy, if (i % 2 == 0) primaryColor else secondaryColor, impactAlpha)
        }
        drawAuraMotifParticle(
            buffer = buffer,
            x = bx,
            y = by,
            color = primaryColor,
            outlineColor = darkOutline,
            shape = particleShape,
            phase = beamP,
            alpha = impactAlpha,
        )
    }

    private fun drawBeamSegment(
        buffer: PixelVfxBuffer,
        start: Offset,
        end: Offset,
        primaryColor: Int,
        secondaryColor: Int,
        darkOutline: Int,
        whiteCore: Int,
        baseWidth: Float,
        progress: Float,
        beamP: Float,
        phaseOffset: Float,
        particleShape: VfxParticleShape,
    ) {
        val ax = start.x
        val ay = start.y
        val bx = end.x
        val by = end.y

        val length = kotlin.math.hypot(bx - ax, by - ay).coerceAtLeast(1f)
        val dx = (bx - ax) / length
        val dy = (by - ay) / length
        val nx = -dy
        val ny = dx

        val tSec = progress * 1.04f
        var d = 0f
        while (d <= length) {
            val widthMod = baseWidth * (1.0f + 0.25f * sin(d * 0.35 - tSec * 42.0 + phaseOffset).toFloat())
            val x = ax + dx * d
            val y = ay + dy * d
            val halfW = widthMod.toInt().coerceIn(2, 5)

            // Outer dark outline border for HD-2D crisp readability
            PixelVfxRasterizer.dot(buffer, x + nx * (halfW + 1), y + ny * (halfW + 1), darkOutline, 0.75f)
            PixelVfxRasterizer.dot(buffer, x - nx * (halfW + 1), y - ny * (halfW + 1), darkOutline, 0.75f)

            for (q in -halfW..halfW) {
                val px = x + nx * q
                val py = y + ny * q
                val color = when {
                    q == 0 -> primaryColor
                    kotlin.math.abs(q) == 1 && ((d.toInt() + (tSec * 30).toInt()) % 4 == 0) -> whiteCore
                    else -> secondaryColor
                }
                val alpha = (1.0f - kotlin.math.abs(q) / (widthMod + 1f)).coerceIn(0.25f, 1f)
                PixelVfxRasterizer.dot(buffer, px, py, color, alpha)
            }
            d += 1.0f
        }

        // Traveling plasma discharge nodes along the beam spine
        for (node in 0..1) {
            val nodeFrac = ((beamP * 1.7f + node * 0.48f + phaseOffset * 0.15f) % 1.0f).coerceIn(0f, 1f)
            val nodeDist = length * nodeFrac
            val mx = ax + dx * nodeDist
            val my = ay + dy * nodeDist
            drawAuraMotifParticle(
                buffer = buffer,
                x = mx,
                y = my,
                color = if (node % 2 == 0) primaryColor else secondaryColor,
                outlineColor = darkOutline,
                shape = particleShape,
                phase = beamP,
                alpha = 0.85f,
            )
        }
    }

    internal fun drawAuraMotifParticle(
        buffer: PixelVfxBuffer,
        x: Float,
        y: Float,
        color: Int,
        outlineColor: Int,
        shape: com.example.combat.vfx.VfxParticleShape,
        phase: Float,
        alpha: Float = 0.95f,
    ) {
        when (shape) {
            com.example.combat.vfx.VfxParticleShape.STAR_CROSS -> {
                // Mystic / Star / Green Samurai / Cosmic 5-pixel cross rune
                PixelVfxRasterizer.dot(buffer, x - 2f, y, outlineColor)
                PixelVfxRasterizer.dot(buffer, x + 2f, y, outlineColor)
                PixelVfxRasterizer.dot(buffer, x, y - 2f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x, y + 2f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x - 1f, y, color, alpha)
                PixelVfxRasterizer.dot(buffer, x + 1f, y, color, alpha)
                PixelVfxRasterizer.dot(buffer, x, y - 1f, color, alpha)
                PixelVfxRasterizer.dot(buffer, x, y + 1f, color, alpha)
                PixelVfxRasterizer.dot(buffer, x, y, color, 1f)
            }
            com.example.combat.vfx.VfxParticleShape.HEX_SHARD -> {
                // S.P.D. Digital Grid / Zeo Crystal / Auric geometric diamond shard
                PixelVfxRasterizer.dot(buffer, x - 1f, y - 1f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x + 1f, y - 1f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x - 1f, y + 1f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x + 1f, y + 1f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x, y - 1f, color, alpha)
                PixelVfxRasterizer.dot(buffer, x - 1f, y, color, alpha)
                PixelVfxRasterizer.dot(buffer, x + 1f, y, color, alpha)
                PixelVfxRasterizer.dot(buffer, x, y + 1f, color, alpha)
                PixelVfxRasterizer.dot(buffer, x, y, color, 1f)
            }
            com.example.combat.vfx.VfxParticleShape.JAGGED_BOLT -> {
                // Ninja Storm Thunder / Lightning zig-zag arc
                val zig = if ((phase * 8f).toInt() % 2 == 0) 1f else -1f
                PixelVfxRasterizer.dot(buffer, x, y - 2f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x, y + 2f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x - zig, y - 1f, color, alpha)
                PixelVfxRasterizer.dot(buffer, x, y, color, 1f)
                PixelVfxRasterizer.dot(buffer, x + zig, y + 1f, color, alpha)
            }
            com.example.combat.vfx.VfxParticleShape.CYCLONE_RIBBON -> {
                // Ninja Storm Wind / Aerodynamic sweeping arc
                PixelVfxRasterizer.dot(buffer, x - 2f, y, outlineColor)
                PixelVfxRasterizer.dot(buffer, x + 2f, y - 1f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x - 1f, y, color, alpha)
                PixelVfxRasterizer.dot(buffer, x, y, color, 1f)
                PixelVfxRasterizer.dot(buffer, x + 1f, y - 1f, color, alpha)
            }
            com.example.combat.vfx.VfxParticleShape.FLAME_TONGUE -> {
                // Dragon / Solar / Dino Thunder vertical flame tongue
                PixelVfxRasterizer.dot(buffer, x, y - 2f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x - 1f, y + 1f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x + 1f, y + 1f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x, y - 1f, color, alpha)
                PixelVfxRasterizer.dot(buffer, x, y, color, 1f)
                PixelVfxRasterizer.dot(buffer, x, y + 1f, color, alpha * 0.85f)
            }
            com.example.combat.vfx.VfxParticleShape.MECHANICAL_SPARK -> {
                // Mecha / Turbo / Overdrive / Lunar Forge 2x2 cog spark
                PixelVfxRasterizer.dot(buffer, x - 1f, y - 1f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x + 2f, y + 2f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x, y, color, 1f)
                PixelVfxRasterizer.dot(buffer, x + 1f, y, color, alpha)
                PixelVfxRasterizer.dot(buffer, x, y + 1f, color, alpha)
                PixelVfxRasterizer.dot(buffer, x + 1f, y + 1f, color, alpha)
            }
            else -> {
                PixelVfxRasterizer.dot(buffer, x - 1f, y, outlineColor)
                PixelVfxRasterizer.dot(buffer, x + 1f, y, outlineColor)
                PixelVfxRasterizer.dot(buffer, x, y - 1f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x, y + 1f, outlineColor)
                PixelVfxRasterizer.dot(buffer, x, y, color, alpha)
            }
        }
    }

    fun renderRangerAuraToBuffer(
        buffer: PixelVfxBuffer,
        center: Offset,
        primaryColor: Int,
        secondaryColor: Int,
        phase: Float,
        scale: Float,
        auraId: String = "",
        particleShape: com.example.combat.vfx.VfxParticleShape = com.example.combat.vfx.VfxParticleShape.PIXEL_SPARK,
        motifStyle: String = "global_default",
    ) {
        val cx = center.x
        val cy = center.y
        val darkOutline = PixelVfxBuffer.argb(255, 5, 7, 12)
        val lowerAura = auraId.lowercase()
        val lowerMotif = motifStyle.lowercase()

        // Dedicated Zeo Crystal Aura: six hollow swirling Zeo symbols orbiting the Ranger
        if (lowerAura == "vfx_zeo_crystal_aura") {
            renderZeoCrystalSixSymbolSwirl(
                buffer = buffer,
                cx = cx,
                cy = cy,
                phase = phase,
                scale = scale,
            )
            return
        }

        val isDigitalGrid = particleShape == com.example.combat.vfx.VfxParticleShape.HEX_SHARD ||
            lowerMotif.contains("spd") || lowerMotif.contains("zeo") || lowerMotif.contains("auric") ||
            lowerAura.contains("grid") || lowerAura.contains("prism") || lowerAura.contains("cyber")
        val isArcaneRune = particleShape == com.example.combat.vfx.VfxParticleShape.STAR_CROSS ||
            lowerMotif.contains("mystic") || lowerMotif.contains("samurai") ||
            lowerAura.contains("mystic") || lowerAura.contains("star") || lowerAura.contains("solar")
        val isWindCyclone = particleShape == com.example.combat.vfx.VfxParticleShape.CYCLONE_RIBBON ||
            lowerMotif.contains("ninja_storm") || lowerAura.contains("wind")
        val isThunderArc = particleShape == com.example.combat.vfx.VfxParticleShape.JAGGED_BOLT ||
            lowerMotif.contains("thunder") || lowerAura.contains("lightning") || lowerAura.contains("storm")

        // 1. Ground Resonance Base (BACKGROUND_FLOOR / BEHIND_UNIT base)
        val groundY = cy + 34f * scale
        val groundRx = 22f * scale
        val groundRy = 7f * scale
        val groundPulse = (0.35f + 0.20f * sin(phase * 2.0 * PI).toFloat()).coerceIn(0.15f, 0.75f)

        val groundSteps = if (isDigitalGrid) 12 else if (isArcaneRune) 20 else 16
        for (i in 0 until groundSteps) {
            val theta = i * (2.0 * PI / groundSteps) + (if (isWindCyclone) phase * PI else 0.0)
            val gx = cx + (cos(theta) * groundRx).toFloat()
            val gy = groundY + (sin(theta) * groundRy).toFloat()
            PixelVfxRasterizer.dot(buffer, gx, gy, primaryColor, groundPulse)
            if (isArcaneRune && i % 5 == 0) {
                // Arcane inner rune nodes on ground circle
                val rGx = cx + (cos(theta) * groundRx * 0.65f).toFloat()
                val rGy = groundY + (sin(theta) * groundRy * 0.65f).toFloat()
                PixelVfxRasterizer.dot(buffer, rGx, rGy, secondaryColor, groundPulse)
            }
        }

        // 2. Character-Attached Silhouette Backlight Corona
        val coronaRadius = (28f + 3f * sin(phase * 3.0 * PI).toFloat()) * scale
        val coronaSteps = if (isDigitalGrid) 16 else 20
        val coronaAlpha = (0.28f + 0.16f * cos(phase * 2.0 * PI).toFloat()).coerceIn(0.15f, 0.65f)

        for (i in 0 until coronaSteps) {
            val theta = i * (2.0 * PI / coronaSteps)
            val jitter = if (isThunderArc && (i + (phase * 10f).toInt()) % 3 == 0) 2.5f * scale else 0f
            val rx = cx + (cos(theta) * (coronaRadius + jitter)).toFloat()
            val ry = (cy - 4f * scale) + (sin(theta) * (coronaRadius + jitter)).toFloat()
            PixelVfxRasterizer.dot(buffer, rx, ry, secondaryColor, coronaAlpha)
        }

        // 3. Orbiting Energy Motes / Motif Flares (shaped by ResolvedVfxVisualIdentity)
        val moteCount = when {
            isArcaneRune -> 6
            isDigitalGrid -> 4
            isThunderArc -> 5
            else -> 4
        }
        for (i in 0 until moteCount) {
            val a = i * (2.0 * PI / moteCount) + phase * (if (isWindCyclone) 3.6 else 2.4)
            val dist = coronaRadius * 1.15f
            val mx = cx + (cos(a) * dist).toFloat()
            val my = (cy - 6f * scale) + (sin(a) * dist * 0.75f).toFloat()
            val moteColor = if (i % 2 == 0) primaryColor else secondaryColor

            drawAuraMotifParticle(
                buffer = buffer,
                x = mx,
                y = my,
                color = moteColor,
                outlineColor = darkOutline,
                shape = particleShape,
                phase = phase,
                alpha = 0.95f,
            )
        }

        // 4. Upward Rising Accent Embers / Scan Lines
        for (i in 0 until 3) {
            val emberProgress = (phase * 1.8f + i * 0.33f) % 1.0f
            val emberX = cx + ((i - 1f) * 10f * scale) + sin(emberProgress * 6.28f).toFloat() * 3f
            val emberY = (cy + 20f * scale) - emberProgress * (42f * scale)
            val emberAlpha = (1f - emberProgress).coerceIn(0f, 1f) * 0.85f
            PixelVfxRasterizer.dot(buffer, emberX, emberY, primaryColor, emberAlpha)
            if (isDigitalGrid) {
                PixelVfxRasterizer.dot(buffer, emberX + 2f, emberY, secondaryColor, emberAlpha * 0.75f)
            }
        }
    }

    /**
     * Renders the equipped Zeo Crystal Aura (`vfx_zeo_crystal_aura`):
     * Six luminous hollow Zeo symbols (Pink horizontal oval, Yellow twin stacked bars,
     * Blue triangle, Green rectangle, Red five-point star, and Gold Zeo 王 glyph)
     * swirling continuously in harmonic orbit around the Ranger.
     */
    private fun renderZeoCrystalSixSymbolSwirl(
        buffer: PixelVfxBuffer,
        cx: Float,
        cy: Float,
        phase: Float,
        scale: Float,
    ) {
        val pink = PixelVfxBuffer.argb(245, 236, 72, 153)
        val yellow = PixelVfxBuffer.argb(245, 250, 204, 21)
        val blue = PixelVfxBuffer.argb(245, 59, 130, 246)
        val green = PixelVfxBuffer.argb(245, 34, 197, 94)
        val red = PixelVfxBuffer.argb(245, 239, 68, 68)
        val gold = PixelVfxBuffer.argb(255, 245, 198, 68)

        // Subtle golden harmonic orbit ring beneath the Ranger
        val orbitRx = 31f * scale
        val orbitRy = 22f * scale
        for (i in 0 until 24) {
            val theta = i * (2.0 * PI / 24.0) + phase * 2.0 * PI
            val rx = cx + (cos(theta) * orbitRx).toFloat()
            val ry = (cy - 2f * scale) + (sin(theta) * orbitRy).toFloat()
            PixelVfxRasterizer.dot(buffer, rx, ry, gold, 0.28f)
        }

        val symSize = (5.2f * scale).coerceAtLeast(3.5f)
        for (idx in 0 until 6) {
            val angle = idx * (2.0 * PI / 6.0) + phase * 2.0 * PI
            val sx = cx + (cos(angle) * orbitRx).toFloat()
            val sy = (cy - 3f * scale) + (sin(angle) * orbitRy).toFloat()

            when (idx) {
                0 -> {
                    // 1. Pink hollow horizontal oval
                    val rx = symSize * 1.15f
                    val ry = symSize * 0.68f
                    for (s in 0 until 14) {
                        val a = s * (2.0 * PI / 14.0)
                        PixelVfxRasterizer.dot(
                            buffer,
                            sx + (cos(a) * rx).toFloat(),
                            sy + (sin(a) * ry).toFloat(),
                            pink,
                            0.95f,
                        )
                    }
                }
                1 -> {
                    // 2. Yellow two hollow stacked horizontal rounded bars
                    val w = symSize * 1.05f
                    val barH = symSize * 0.34f
                    val gap = symSize * 0.50f
                    listOf(sy - gap, sy + gap).forEach { by ->
                        PixelVfxRasterizer.line(buffer, sx - w, by - barH, sx + w, by - barH, yellow)
                        PixelVfxRasterizer.line(buffer, sx - w, by + barH, sx + w, by + barH, yellow)
                        PixelVfxRasterizer.line(buffer, sx - w, by - barH, sx - w, by + barH, yellow)
                        PixelVfxRasterizer.line(buffer, sx + w, by - barH, sx + w, by + barH, yellow)
                    }
                }
                2 -> {
                    // 3. Blue hollow triangle
                    val topX = sx
                    val topY = sy - symSize
                    val blX = sx - symSize * 1.05f
                    val blY = sy + symSize * 0.85f
                    val brX = sx + symSize * 1.05f
                    val brY = sy + symSize * 0.85f
                    PixelVfxRasterizer.line(buffer, topX, topY, brX, brY, blue)
                    PixelVfxRasterizer.line(buffer, brX, brY, blX, blY, blue)
                    PixelVfxRasterizer.line(buffer, blX, blY, topX, topY, blue)
                }
                3 -> {
                    // 4. Green hollow horizontal rectangle
                    val hw = symSize * 1.1f
                    val hh = symSize * 0.72f
                    PixelVfxRasterizer.line(buffer, sx - hw, sy - hh, sx + hw, sy - hh, green)
                    PixelVfxRasterizer.line(buffer, sx + hw, sy - hh, sx + hw, sy + hh, green)
                    PixelVfxRasterizer.line(buffer, sx + hw, sy + hh, sx - hw, sy + hh, green)
                    PixelVfxRasterizer.line(buffer, sx - hw, sy + hh, sx - hw, sy - hh, green)
                }
                4 -> {
                    // 5. Red hollow five-point star
                    val pts = Array(10) { p ->
                        val r = if (p % 2 == 0) symSize * 1.15f else symSize * 0.48f
                        val a = (-90.0 + p * 36.0) * PI / 180.0
                        Offset(sx + (cos(a) * r).toFloat(), sy + (sin(a) * r).toFloat())
                    }
                    for (p in 0 until 10) {
                        val a = pts[p]
                        val b = pts[(p + 1) % 10]
                        PixelVfxRasterizer.line(buffer, a.x, a.y, b.x, b.y, red)
                    }
                }
                else -> {
                    // 6. Gold hollow Zeo 王 ("King") symbol outline
                    val w = symSize * 0.95f
                    val h = symSize * 0.95f
                    PixelVfxRasterizer.line(buffer, sx - w, sy - h, sx + w, sy - h, gold)
                    PixelVfxRasterizer.line(buffer, sx - w * 0.75f, sy, sx + w * 0.75f, sy, gold)
                    PixelVfxRasterizer.line(buffer, sx - w, sy + h, sx + w, sy + h, gold)
                    PixelVfxRasterizer.line(buffer, sx, sy - h, sx, sy + h, gold)
                }
            }
        }
    }

    fun renderZordAuraToBuffer(
        buffer: PixelVfxBuffer,
        center: Offset,
        primaryColor: Int,
        secondaryColor: Int,
        phase: Float,
        scale: Float,
        auraId: String = "",
        isMegazord: Boolean = true,
        particleShape: com.example.combat.vfx.VfxParticleShape = com.example.combat.vfx.VfxParticleShape.MECHANICAL_SPARK,
        motifStyle: String = "global_default",
    ) {
        val cx = center.x
        val cy = center.y
        val darkOutline = PixelVfxBuffer.argb(255, 5, 7, 12)
        val colossalBoost = if (isMegazord) 1.25f else 1.0f
        val lowerAura = auraId.lowercase()
        val lowerMotif = motifStyle.lowercase()

        val isSolarWing = lowerAura.contains("solar") || lowerAura.contains("supernova") ||
            particleShape == com.example.combat.vfx.VfxParticleShape.FLAME_TONGUE
        val isSirenGrid = lowerAura.contains("delta") || lowerAura.contains("siren") || lowerAura.contains("prism") ||
            lowerMotif.contains("spd")
        val isEclipseDragon = lowerAura.contains("serpentera") || lowerAura.contains("eclipse")

        // 1. Colossal Mecha Ground Shockring (Heavy elliptical base)
        val groundY = cy + 46f * scale * colossalBoost
        val groundRx = 62f * scale * colossalBoost
        val groundRy = 16f * scale * colossalBoost
        val groundPulse = (0.42f + 0.22f * sin(phase * 2.5 * PI).toFloat()).coerceIn(0.2f, 0.85f)

        val groundSteps = if (isSirenGrid) 24 else 28
        for (i in 0 until groundSteps) {
            val theta = i * (2.0 * PI / groundSteps)
            val gx = cx + (cos(theta) * groundRx).toFloat()
            val gy = groundY + (sin(theta) * groundRy).toFloat()
            PixelVfxRasterizer.dot(buffer, gx, gy, primaryColor, groundPulse)

            if (i % 4 == 0) {
                val outerGx = cx + (cos(theta) * (groundRx + 4f * scale)).toFloat()
                val outerGy = groundY + (sin(theta) * (groundRy + 3f * scale)).toFloat()
                PixelVfxRasterizer.dot(buffer, outerGx, outerGy, darkOutline)
                PixelVfxRasterizer.dot(buffer, outerGx, outerGy, secondaryColor, 0.9f)
            }
        }

        // 2. Colossal Mecha Backlight Halo & Crown Geometry
        val haloRadius = (58f + 6f * sin(phase * 2.0 * PI).toFloat()) * scale * colossalBoost
        val haloSteps = 32
        val haloAlpha = (0.32f + 0.18f * cos(phase * 2.0 * PI).toFloat()).coerceIn(0.18f, 0.75f)

        for (i in 0 until haloSteps) {
            val theta = i * (2.0 * PI / haloSteps)
            val crownFlare = if (isSolarWing && i % 4 == 0) 5f * scale else if (isEclipseDragon && i % 3 == 0) 3.5f * scale else 0f
            val hx = cx + (cos(theta) * (haloRadius + crownFlare)).toFloat()
            val hy = (cy - 12f * scale * colossalBoost) + (sin(theta) * (haloRadius + crownFlare) * 0.95f).toFloat()
            PixelVfxRasterizer.dot(buffer, hx, hy, secondaryColor, haloAlpha)
        }

        // 3. Mecha Exhaust Vectors & Shoulder Coronas
        val shoulderOffset = 36f * scale * colossalBoost
        val shoulderY = cy - 28f * scale * colossalBoost

        for (side in listOf(-1f, 1f)) {
            val sx = cx + side * shoulderOffset
            for (p in 0 until 4) {
                val plumeProg = (phase * 2.2f + p * 0.25f) % 1.0f
                val px = sx + side * (plumeProg * 14f * scale)
                val py = shoulderY - plumeProg * (18f * scale)
                val pAlpha = (1f - plumeProg).coerceIn(0f, 1f) * 0.75f

                PixelVfxRasterizer.dot(buffer, px - 1f, py, darkOutline)
                PixelVfxRasterizer.dot(buffer, px + 1f, py, darkOutline)
                PixelVfxRasterizer.dot(buffer, px, py, primaryColor, pAlpha)
            }
        }

        // 4. Orbiting Heavy Mecha Energy Nodes (shaped by ResolvedVfxVisualIdentity)
        val nodeCount = if (isSolarWing) 8 else 6
        for (i in 0 until nodeCount) {
            val a = i * (2.0 * PI / nodeCount) + phase * 1.5
            val dist = haloRadius * 1.18f
            val nx = cx + (cos(a) * dist).toFloat()
            val ny = (cy - 10f * scale * colossalBoost) + (sin(a) * dist * 0.8f).toFloat()
            val nodeColor = if (i % 2 == 0) primaryColor else secondaryColor

            drawAuraMotifParticle(
                buffer = buffer,
                x = nx,
                y = ny,
                color = nodeColor,
                outlineColor = darkOutline,
                shape = particleShape,
                phase = phase,
                alpha = 0.95f,
            )
        }
    }
}

class PixelEnergyBeamEffectInstance(
    override val id: String,
    var origin: Offset,
    var target: Offset,
    val pattern: VfxRenderPattern,
    val primaryColor: Int,
    val secondaryColor: Int,
    val totalDuration: Float = 1.04f,
    var scale: Float = 1.0f,
    var origins: List<Offset> = emptyList(),
    var emitterIndex: Int = 0,
    var emitterCount: Int = 1,
    var convergenceMode: BeamConvergenceMode = BeamConvergenceMode.SIMULTANEOUS,
    var convergencePoint: Offset? = null,
    var particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
    var motifStyle: String = "global_default",
    var comboStyle: ComboVfxStyle? = null,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.PROJECTILE_BEAM
    override val priority: Int = 9

    private var elapsed: Float = 0f
    var updateCount: Int = 0
        private set

    override val isDone: Boolean
        get() = elapsed >= totalDuration

    override fun update(dt: Float) {
        updateCount += 1
        elapsed += dt
    }

    fun setProgress(progress: Float) {
        updateCount += 1
        elapsed = progress.coerceIn(0f, 1f) * totalDuration
    }

    fun updateAnchors(
        newOrigin: Offset,
        newTarget: Offset,
        newScale: Float = scale,
        newConvergencePoint: Offset? = convergencePoint,
    ) {
        origin = newOrigin
        target = newTarget
        scale = newScale
        convergencePoint = newConvergencePoint
    }

    fun updateMultiOrigins(
        newOrigins: List<Offset>,
        newTarget: Offset,
        newScale: Float = scale,
        newConvergencePoint: Offset? = convergencePoint,
    ) {
        if (newOrigins.isNotEmpty()) {
            origin = newOrigins.first()
            origins = newOrigins
        }
        target = newTarget
        scale = newScale
        convergencePoint = newConvergencePoint
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = (elapsed / totalDuration).coerceIn(0f, 1f)
        if (origins.size > 1) {
            val totalEmitters = origins.size
            val nexus = convergencePoint ?: Offset(
                x = origins.map { it.x }.average().toFloat() * 0.42f + target.x * 0.58f,
                y = origins.map { it.y }.average().toFloat() * 0.42f + target.y * 0.58f,
            )
            origins.forEachIndexed { idx, emitterOrigin ->
                PixelCombatLiveIntegration.renderEnergyBeamToBuffer(
                    buffer = buffer,
                    origin = emitterOrigin,
                    target = target,
                    pattern = pattern,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor,
                    progress = progress,
                    scale = scale,
                    emitterIndex = idx,
                    emitterCount = totalEmitters,
                    convergenceMode = convergenceMode,
                    convergencePoint = nexus,
                    particleShape = particleShape,
                    motifStyle = motifStyle,
                    comboStyle = comboStyle,
                )
            }
        } else {
            PixelCombatLiveIntegration.renderEnergyBeamToBuffer(
                buffer = buffer,
                origin = origin,
                target = target,
                pattern = pattern,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                progress = progress,
                scale = scale,
                emitterIndex = emitterIndex,
                emitterCount = emitterCount,
                convergenceMode = convergenceMode,
                convergencePoint = convergencePoint,
                particleShape = particleShape,
                motifStyle = motifStyle,
                comboStyle = comboStyle,
            )
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

class PixelWeaponChargingEffectInstance(
    override val id: String,
    var center: Offset,
    val primaryColor: Int,
    val secondaryColor: Int,
    val totalDuration: Float = 0.5f,
    var scale: Float = 1.0f
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.CHARACTER_ATTACHED
    override val priority: Int = 7

    private var elapsed: Float = 0f
    var updateCount: Int = 0
        private set

    override val isDone: Boolean
        get() = elapsed >= totalDuration

    override fun update(dt: Float) {
        updateCount += 1
        elapsed += dt
    }

    fun setProgress(progress: Float) {
        updateCount += 1
        elapsed = progress.coerceIn(0f, 1f) * totalDuration
    }

    fun updateAnchors(newCenter: Offset, newScale: Float = scale) {
        center = newCenter
        scale = newScale
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = (elapsed / totalDuration).coerceIn(0f, 1f)
        PixelCombatLiveIntegration.renderWeaponChargingToBuffer(
            buffer = buffer,
            center = center,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            progress = progress,
            scale = scale
        )
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

class PixelWeaponSummonFlashEffectInstance(
    override val id: String,
    var weaponTip: Offset,
    var facingTarget: Offset? = null,
    val primaryColor: Int,
    val secondaryColor: Int,
    val totalDuration: Float = 0.56f,
    var scale: Float = 1.0f,
    var weaponStyle: Hd2dWeaponStyle? = null,
    var weaponFamily: VfxWeaponFamily = VfxWeaponFamily.SIGNATURE_UNIQUE,
    var particleShape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
    var motifStyle: String = "global_default",
    var equippedAlternateWeaponId: String? = null,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.IMPACT_FLASH
    override val priority: Int = 8

    private var elapsed: Float = 0f
    var updateCount: Int = 0
        private set

    override val isDone: Boolean
        get() = elapsed >= totalDuration

    override fun update(dt: Float) {
        updateCount += 1
        elapsed += dt
    }

    fun setProgress(progress: Float) {
        updateCount += 1
        elapsed = progress.coerceIn(0f, 1f) * totalDuration
    }

    fun updateAnchors(
        newWeaponTip: Offset,
        newFacingTarget: Offset? = facingTarget,
        newScale: Float = scale,
    ) {
        weaponTip = newWeaponTip
        facingTarget = newFacingTarget
        scale = newScale
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = (elapsed / totalDuration).coerceIn(0f, 1f)
        PixelCombatLiveIntegration.renderWeaponSummonFlashToBuffer(
            buffer = buffer,
            weaponTip = weaponTip,
            facingTarget = facingTarget,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            progress = progress,
            scale = scale,
            weaponStyle = weaponStyle,
            weaponFamily = weaponFamily,
            particleShape = particleShape,
            motifStyle = motifStyle,
            equippedAlternateWeaponId = equippedAlternateWeaponId,
        )
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

class PixelPersistentRangerAuraEffectInstance(
    override val id: String,
    val entityId: String,
    var center: Offset,
    var primaryColor: Int,
    var secondaryColor: Int,
    var scale: Float = 1.0f,
    val auraId: String = "",
    var particleShape: com.example.combat.vfx.VfxParticleShape = com.example.combat.vfx.VfxParticleShape.PIXEL_SPARK,
    var motifStyle: String = "global_default",
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.BEHIND_UNIT
    override val priority: Int = 2
    override val isDone: Boolean = false

    var elapsed: Float = 0f
    private val cycleDuration: Float = 2.0f

    override fun update(dt: Float) {
        elapsed = (elapsed + dt) % cycleDuration
    }

    fun updateTransform(
        newCenter: Offset,
        newScale: Float,
        newPrimary: Int? = null,
        newSecondary: Int? = null,
        newParticleShape: com.example.combat.vfx.VfxParticleShape? = null,
        newMotifStyle: String? = null,
    ) {
        center = newCenter
        scale = newScale
        if (newPrimary != null) primaryColor = newPrimary
        if (newSecondary != null) secondaryColor = newSecondary
        if (newParticleShape != null) particleShape = newParticleShape
        if (newMotifStyle != null) motifStyle = newMotifStyle
    }

    override fun render(buffer: PixelVfxBuffer) {
        val phase = (elapsed / cycleDuration).coerceIn(0f, 1f)
        PixelCombatLiveIntegration.renderRangerAuraToBuffer(
            buffer = buffer,
            center = center,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            phase = phase,
            scale = scale,
            auraId = auraId,
            particleShape = particleShape,
            motifStyle = motifStyle,
        )
    }

    override fun cancel() {
        // Controlled lifecycle cleanup
    }
}

class PixelPersistentZordAuraEffectInstance(
    override val id: String,
    val entityId: String,
    var center: Offset,
    var primaryColor: Int,
    var secondaryColor: Int,
    var scale: Float = 1.0f,
    val auraId: String = "",
    val isMegazord: Boolean = true,
    var particleShape: com.example.combat.vfx.VfxParticleShape = com.example.combat.vfx.VfxParticleShape.MECHANICAL_SPARK,
    var motifStyle: String = "global_default",
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.BEHIND_UNIT
    override val priority: Int = 1
    override val isDone: Boolean = false

    var elapsed: Float = 0f
    private val cycleDuration: Float = 2.4f

    override fun update(dt: Float) {
        elapsed = (elapsed + dt) % cycleDuration
    }

    fun updateTransform(
        newCenter: Offset,
        newScale: Float,
        newPrimary: Int? = null,
        newSecondary: Int? = null,
        newParticleShape: com.example.combat.vfx.VfxParticleShape? = null,
        newMotifStyle: String? = null,
    ) {
        center = newCenter
        scale = newScale
        if (newPrimary != null) primaryColor = newPrimary
        if (newSecondary != null) secondaryColor = newSecondary
        if (newParticleShape != null) particleShape = newParticleShape
        if (newMotifStyle != null) motifStyle = newMotifStyle
    }

    override fun render(buffer: PixelVfxBuffer) {
        val phase = (elapsed / cycleDuration).coerceIn(0f, 1f)
        PixelCombatLiveIntegration.renderZordAuraToBuffer(
            buffer = buffer,
            center = center,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            phase = phase,
            scale = scale,
            auraId = auraId,
            isMegazord = isMegazord,
            particleShape = particleShape,
            motifStyle = motifStyle,
        )
    }

    override fun cancel() {
        // Controlled lifecycle cleanup
    }
}


