package com.example

import androidx.compose.ui.geometry.Offset
import com.example.combat.VfxKind
import com.example.combat.vfx.ActiveVfxInstance
import com.example.combat.vfx.CombatVfxEventType
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.HdPixelVfxCanvasRenderer
import com.example.combat.vfx.VfxCategory
import com.example.combat.vfx.VfxEffectSpec
import com.example.combat.vfx.VfxIdentityContext
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.vfx.VfxStageMetrics
import com.example.combat.vfx.pixel.CompositeAnchorMode
import com.example.combat.vfx.pixel.PixelVfxAssetCompositionResolver
import com.example.combat.vfx.pixel.PixelVfxAssetLibrary
import com.example.combat.vfx.pixel.VfxVisualIdentityResolver
import com.example.model.ComboTier
import com.example.model.MoveStyle
import com.example.model.RangerMoveCatalog
import com.example.model.RangerSeason
import com.example.model.TeamSynergyEngine
import com.example.model.WeaponOverhaulCatalog
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.RangerBattleRenderMode
import com.example.ui.hd2d.anim.HdPhase3CIllustratedPocManifest
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimController
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdZordAnimState
import com.example.ui.hd2d.previewTapFlourishStates
import com.example.ui.hd2d.resolveRangerBattleRenderPlan
import com.example.ui.screens.SHOWCASE_ANIMATION_CATEGORIES
import com.example.ui.screens.showcaseAnimationCategoriesFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Phase 3C Batch A — Authoritative contract & regression test suite for Classic MMPR Green (`mmpr_green`):
 * 1. Out-of-combat preview & Profile Showcase default idle -> approved `BATTLE_IDLE` (`hd_anim_poc_mmpr_green_battle_idle`).
 * 2. Real emitted combat move routing (`Dragon Kick Flurry`, `Dragon Dagger Melody`, `Emerald Dragon Resonance`,
 *    `Dragon Dagger Counter-Chord`, `Shadow Flute Ambush`, deferred `Mechanized Flute Sonic Saw`, Ultimates, Combos, Mode Change).
 * 3. Dedicated unarmed martial-impact VFX composition for Classic MMPR Green's `Dragon Kick Flurry` only.
 * 4. Canonical `HdPixelVfxCanvasRenderer` animation-state & `durationMs`-weighted anchor resolution.
 * 5. Distinct Dagger vs Kick per-frame anchor trajectories matching approved sprite sheets.
 * 6. Profile Showcase tab deduplication, tap-flourish illustrated-only restriction, and alternate-weapon context forwarding.
 * 7. Non-regression guarantees for Metallic MMPR Green, Dragonzord, and unrelated Rangers.
 */
class Phase3CBatchAClassicMmprGreenContractTest {

    @Test
    fun classicMmprGreenOutOfCombatPreviewResolvesToApprovedBattleIdleNotLegacyStandardIdle() {
        val outOfCombatState = HdSpriteAnimationRegistry.resolveRangerState(
            category = RangerAnimCategory.IDLE,
            pose = Hd2dRangerAnimPose.IDLE,
            isActing = false,
            isAttacking = false,
            isHit = false,
            inCombat = false,
            rangerId = "mmpr_green",
            suitFormId = null,
        )
        assertEquals(HdRangerAnimState.BATTLE_IDLE, outOfCombatState)

        val renderPlan = resolveRangerBattleRenderPlan(
            rangerId = "mmpr_green",
            suitFormId = null,
            resolvedCategory = RangerAnimCategory.IDLE,
            resolvedPose = Hd2dRangerAnimPose.IDLE,
            inCombatScene = false,
            atlasAvailableChecker = { true },
        )
        assertEquals(RangerBattleRenderMode.HD_SPRITE_SHEET, renderPlan.mode)
        assertEquals(HdRangerAnimState.BATTLE_IDLE, renderPlan.hdResolvedState)
        assertEquals(
            "hd_anim_poc_mmpr_green_battle_idle",
            renderPlan.hdSequence?.atlas?.resourceName,
        )
    }

    @Test
    fun classicMmprGreenLiveMoveCatalogRoutingMatchesRealEmittedVfxKinds() {
        val moves = RangerMoveCatalog.movesFor("mmpr_green")
        assertEquals(3, moves.size)

        // Slot 0: Dragon Kick Flurry (MoveStyle.MELEE -> CombatViewModel emits VfxKind.MELEE)
        val move0 = moves[0]
        assertEquals("Dragon Kick Flurry", move0.name)
        assertEquals(MoveStyle.MELEE, move0.style)
        assertFalse(move0.isGridPower)
        val move0EmittedKind = if (move0.isGridPower) VfxKind.GRID_POWER else if (move0.style == MoveStyle.MELEE) VfxKind.MELEE else VfxKind.PHYSICAL
        assertEquals(VfxKind.MELEE, move0EmittedKind)

        val kickState = HdSpriteAnimationRegistry.resolveRangerState(
            category = RangerAnimCategory.BASIC_ATTACK,
            pose = Hd2dRangerAnimPose.ATTACK_MELEE,
            isActing = true,
            isAttacking = true,
            isHit = false,
            inCombat = true,
            vfxKind = move0EmittedKind,
            abilityName = move0.name,
            rangerId = "mmpr_green",
            suitFormId = null,
        )
        assertEquals(HdRangerAnimState.BASIC_GRID_ATTACK, kickState)
        assertEquals(
            "hd_anim_poc_mmpr_green_unarmed_kick_attack",
            HdSpriteAnimationRegistry.mmprGreenPackage.sequenceFor(kickState).atlas.resourceName,
        )

        // Slot 1: Dragon Dagger Melody (MoveStyle.RANGED -> CombatViewModel emits VfxKind.PHYSICAL)
        val move1 = moves[1]
        assertEquals("Dragon Dagger Melody", move1.name)
        assertEquals(MoveStyle.RANGED, move1.style)
        assertFalse(move1.isGridPower)
        val move1EmittedKind = if (move1.isGridPower) VfxKind.GRID_POWER else if (move1.style == MoveStyle.MELEE) VfxKind.MELEE else VfxKind.PHYSICAL
        assertEquals(VfxKind.PHYSICAL, move1EmittedKind)

        val melodyState = HdSpriteAnimationRegistry.resolveRangerState(
            category = RangerAnimCategory.BASIC_ATTACK,
            pose = Hd2dRangerAnimPose.ATTACK_RANGED,
            isActing = true,
            isAttacking = true,
            isHit = false,
            inCombat = true,
            vfxKind = move1EmittedKind,
            abilityName = move1.name,
            rangerId = "mmpr_green",
            suitFormId = null,
        )
        assertEquals(HdRangerAnimState.UNIQUE_ABILITY, melodyState)

        // Slot 2: Emerald Dragon Resonance (isGridPower = true -> CombatViewModel emits VfxKind.GRID_POWER)
        val move2 = moves[2]
        assertEquals("Emerald Dragon Resonance", move2.name)
        assertTrue(move2.isGridPower)
        val move2EmittedKind = VfxKind.GRID_POWER

        val resonanceState = HdSpriteAnimationRegistry.resolveRangerState(
            category = RangerAnimCategory.BASIC_ATTACK,
            pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
            isActing = true,
            isAttacking = true,
            isHit = false,
            inCombat = true,
            vfxKind = move2EmittedKind,
            abilityName = move2.name,
            rangerId = "mmpr_green",
            suitFormId = null,
        )
        assertEquals(HdRangerAnimState.UNIQUE_ABILITY, resonanceState)
        assertNotEquals(HdRangerAnimState.ULTIMATE_ABILITY, resonanceState)
    }

    @Test
    fun classicMmprGreenWeaponAbilitiesUltimatesCombosAndModeChangeRouteCorrectly() {
        // Default weapon ability: Dragon Dagger Counter-Chord -> WEAPON_ATTACK (never BLOCK_REACTION)
        val defaultWa = WeaponOverhaulCatalog.weaponAbilityFor("mmpr_green", null)
        assertEquals("Dragon Dagger Counter-Chord", defaultWa.name)
        val counterChordState = HdSpriteAnimationRegistry.resolveRangerState(
            category = RangerAnimCategory.WEAPON_ATTACK,
            pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
            isActing = true,
            isAttacking = true,
            isHit = false,
            inCombat = true,
            vfxKind = VfxKind.WEAPON_ABILITY,
            abilityName = defaultWa.name,
            rangerId = "mmpr_green",
            suitFormId = null,
        )
        assertEquals(HdRangerAnimState.WEAPON_ATTACK, counterChordState)
        assertNotEquals(HdRangerAnimState.BLOCK_REACTION, counterChordState)
        assertEquals(
            "hd_anim_poc_mmpr_green_dragon_dagger_attack",
            HdSpriteAnimationRegistry.mmprGreenPackage.sequenceFor(counterChordState).atlas.resourceName,
        )

        // Special Ops alternate weapon ability: Shadow Flute Ambush -> WEAPON_ATTACK (never UNIQUE_ABILITY)
        val specOpsWa = WeaponOverhaulCatalog.weaponAbilityFor("mmpr_green", "weapon_specops_mmpr_green")
        assertEquals("Shadow Flute Ambush", specOpsWa.name)
        val shadowFluteState = HdSpriteAnimationRegistry.resolveRangerState(
            category = RangerAnimCategory.WEAPON_ATTACK,
            pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
            isActing = true,
            isAttacking = true,
            isHit = false,
            inCombat = true,
            vfxKind = VfxKind.WEAPON_ABILITY,
            abilityName = specOpsWa.name,
            rangerId = "mmpr_green",
            suitFormId = null,
        )
        assertEquals(HdRangerAnimState.WEAPON_ATTACK, shadowFluteState)
        assertNotEquals(HdRangerAnimState.UNIQUE_ABILITY, shadowFluteState)

        // Machine alternate weapon ability: Mechanized Flute Sonic Saw -> deferred, preserves existing UNIQUE_ABILITY
        val machineWa = WeaponOverhaulCatalog.weaponAbilityFor("mmpr_green", "weapon_machine_mmpr_green")
        assertEquals("Mechanized Flute Sonic Saw", machineWa.name)
        val sonicSawState = HdSpriteAnimationRegistry.resolveRangerState(
            category = RangerAnimCategory.WEAPON_ATTACK,
            pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
            isActing = true,
            isAttacking = true,
            isHit = false,
            inCombat = true,
            vfxKind = VfxKind.WEAPON_ABILITY,
            abilityName = machineWa.name,
            rangerId = "mmpr_green",
            suitFormId = null,
        )
        assertEquals(HdRangerAnimState.UNIQUE_ABILITY, sonicSawState)

        // All 3 Ultimates -> ULTIMATE_ABILITY
        listOf(
            WeaponOverhaulCatalog.ultimateFor("mmpr_green", null).name,
            WeaponOverhaulCatalog.ultimateFor("mmpr_green", "weapon_machine_mmpr_green").name,
            WeaponOverhaulCatalog.ultimateFor("mmpr_green", "weapon_specops_mmpr_green").name,
        ).forEach { ultName ->
            val ultState = HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.SIGNATURE_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
                isActing = true,
                isAttacking = true,
                isHit = false,
                inCombat = true,
                vfxKind = VfxKind.ULTIMATE,
                abilityName = ultName,
                rangerId = "mmpr_green",
                suitFormId = null,
            )
            assertEquals("Ultimate '$ultName' must route to ULTIMATE_ABILITY", HdRangerAnimState.ULTIMATE_ABILITY, ultState)
        }

        // All 4 MMPR Team Combos -> COMBO_SEQUENCE
        ComboTier.entries.forEach { tier ->
            val comboDef = TeamSynergyEngine.seasonComboFor(RangerSeason.MMPR, tier)
            val comboState = HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.SIGNATURE_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
                isActing = true,
                isAttacking = true,
                isHit = false,
                inCombat = true,
                vfxKind = VfxKind.COMBO,
                abilityName = comboDef.name,
                rangerId = "mmpr_green",
                suitFormId = null,
            )
            assertEquals("Team Combo '${comboDef.name}' must route to COMBO_SEQUENCE", HdRangerAnimState.COMBO_SEQUENCE, comboState)
        }

        // Mode Change -> MODE_TRANSFORM
        val modeState = HdSpriteAnimationRegistry.resolveRangerState(
            category = RangerAnimCategory.SIGNATURE_ATTACK,
            pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
            isActing = true,
            isAttacking = true,
            isHit = false,
            inCombat = true,
            vfxKind = VfxKind.MODE_CHANGE,
            abilityName = "Metallic Armor Activate",
            rangerId = "mmpr_green",
            suitFormId = null,
        )
        assertEquals(HdRangerAnimState.MODE_TRANSFORM, modeState)
    }

    @Test
    fun classicMmprGreenDragonKickFlurryUsesDedicatedUnarmedMartialImpactVfxWithoutWeaponSlashes() {
        val meleeSpec = CombatVfxRegistry.getById("vfx_mmpr_green_melee_slash")
            ?: VfxEffectSpec(
                id = "vfx_mmpr_green_melee_slash",
                displayName = "Dragon Kick Flurry",
                category = VfxCategory.VFX_04_WEAPON_EFFECTS,
                associatedEventOrAbility = "Dragon Kick Flurry",
                pattern = VfxRenderPattern.SWORD_ARC_SLASH,
            )
        val kickInst = ActiveVfxInstance(
            instanceId = 3101L,
            spec = meleeSpec,
            identity = VfxIdentityContext(
                unitId = "mmpr_green",
                suitFormId = null,
                vfxKind = VfxKind.MELEE,
                abilityName = "Dragon Kick Flurry",
            ),
            eventType = CombatVfxEventType.ATTACK_STARTED,
            attackerId = "mmpr_green",
            targetIds = listOf("cog_1"),
        )

        val kickRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(
            kickInst,
            VfxVisualIdentityResolver.resolve(kickInst.identity),
        )
        assertEquals("recipe_mmpr_green_base_dragon_kick_flurry_sync", kickRecipe.recipeId)

        val assetKeys = kickRecipe.layers.map { it.assetKey }.toSet()
        // Required unarmed martial-impact layers
        assertTrue("Expected ground shockwave ring", PixelVfxAssetLibrary.AL_CIRCLE_RING in assetKeys)
        assertTrue("Expected martial foot-impact burst", PixelVfxAssetLibrary.GA_ANIME_IMPACT in assetKeys)
        assertTrue("Expected kinetic hit sparks", PixelVfxAssetLibrary.HIT_SPARKS in assetKeys)
        assertTrue("Expected emerald Dragon energy motes", PixelVfxAssetLibrary.SF_FIREFLIES in assetKeys)
        assertTrue(
            "Expected ground-directed shockwave anchored at TARGET_FEET",
            kickRecipe.layers.any { it.assetKey == PixelVfxAssetLibrary.AL_CIRCLE_RING && it.anchorMode == CompositeAnchorMode.TARGET_FEET },
        )

        // Forbidden weapon/tech artifacts on an unarmed kick
        assertFalse("Unarmed kick must NOT emit SWORD_SLASH", PixelVfxAssetLibrary.SWORD_SLASH in assetKeys)
        assertFalse("Unarmed kick must NOT emit DAGGER_FLURRY", PixelVfxAssetLibrary.DAGGER_FLURRY in assetKeys)
        assertFalse("Unarmed kick must NOT emit AL_SLASH_SCRATCH", PixelVfxAssetLibrary.AL_SLASH_SCRATCH in assetKeys)
        assertFalse("Unarmed kick must NOT emit ENERGY_BEAM", PixelVfxAssetLibrary.ENERGY_BEAM in assetKeys)
        assertFalse(
            "Unarmed kick must NOT emit a CASTER_WEAPON_TIP sparkle",
            kickRecipe.layers.any { it.anchorMode == CompositeAnchorMode.CASTER_WEAPON_TIP },
        )

        // Weapon attacks on Classic MMPR Green still keep sharp dagger VFX (not overridden by unarmed kick)
        val daggerInst = ActiveVfxInstance(
            instanceId = 3102L,
            spec = meleeSpec,
            identity = VfxIdentityContext(
                unitId = "mmpr_green",
                suitFormId = null,
                vfxKind = VfxKind.WEAPON_ABILITY,
                abilityName = "Dragon Dagger Counter-Chord",
            ),
            eventType = CombatVfxEventType.WEAPON_ABILITY_ACTIVATED,
            attackerId = "mmpr_green",
            targetIds = listOf("cog_1"),
        )
        val daggerRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(
            daggerInst,
            VfxVisualIdentityResolver.resolve(daggerInst.identity),
        )
        assertEquals("recipe_mmpr_green_base_dragon_slash_sync", daggerRecipe.recipeId)
        assertTrue(
            "Dragon Dagger Counter-Chord should still emit DAGGER_FLURRY",
            daggerRecipe.layers.any { it.assetKey == PixelVfxAssetLibrary.DAGGER_FLURRY },
        )

        // Shadow Flute Ambush (WEAPON_ABILITY) also keeps dagger slash VFX (not hijacked by Melody sleep particles)
        val shadowAmbushInst = daggerInst.copy(
            instanceId = 3103L,
            identity = daggerInst.identity.copy(abilityName = "Shadow Flute Ambush"),
        )
        val shadowAmbushRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(
            shadowAmbushInst,
            VfxVisualIdentityResolver.resolve(shadowAmbushInst.identity),
        )
        assertEquals("recipe_mmpr_green_base_dragon_slash_sync", shadowAmbushRecipe.recipeId)

        // Metallic MMPR Green retains its existing metallic slash composition (untouched)
        val metallicInst = kickInst.copy(
            instanceId = 3104L,
            identity = kickInst.identity.copy(suitFormId = "suit_mmpr_green_metallic"),
        )
        val metallicRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(
            metallicInst,
            VfxVisualIdentityResolver.resolve(metallicInst.identity),
        )
        assertEquals("recipe_mmpr_green_metallic_dragon_slash_sync", metallicRecipe.recipeId)
    }

    @Test
    fun dynamicVfxAnchorResolverAgreesWithCanonicalStateUsesDurationWeightingAndSeparatesKickFromDagger() {
        val baseSpec = VfxEffectSpec(
            id = "vfx_mmpr_green_melee_slash",
            displayName = "Dragon Kick Flurry",
            category = VfxCategory.VFX_04_WEAPON_EFFECTS,
            associatedEventOrAbility = "Dragon Kick Flurry",
            pattern = VfxRenderPattern.SWORD_ARC_SLASH,
        )
        val kickInst = ActiveVfxInstance(
            instanceId = 4101L,
            spec = baseSpec,
            identity = VfxIdentityContext(
                unitId = "mmpr_green",
                suitFormId = null,
                vfxKind = VfxKind.MELEE,
                abilityName = "Dragon Kick Flurry",
            ),
            eventType = CombatVfxEventType.ATTACK_STARTED,
            attackerId = "mmpr_green",
            targetIds = listOf("cog_1"),
        )
        val counterChordInst = ActiveVfxInstance(
            instanceId = 4102L,
            spec = baseSpec.copy(displayName = "Dragon Dagger Counter-Chord", associatedEventOrAbility = "Dragon Dagger Counter-Chord"),
            identity = VfxIdentityContext(
                unitId = "mmpr_green",
                suitFormId = null,
                vfxKind = VfxKind.WEAPON_ABILITY,
                abilityName = "Dragon Dagger Counter-Chord",
            ),
            eventType = CombatVfxEventType.WEAPON_ABILITY_ACTIVATED,
            attackerId = "mmpr_green",
            targetIds = listOf("cog_1"),
        )
        val resonanceInst = ActiveVfxInstance(
            instanceId = 4103L,
            spec = baseSpec.copy(
                displayName = "Emerald Dragon Resonance",
                associatedEventOrAbility = "Emerald Dragon Resonance",
                pattern = VfxRenderPattern.GRID_POWER_SURGE,
            ),
            identity = VfxIdentityContext(
                unitId = "mmpr_green",
                suitFormId = null,
                vfxKind = VfxKind.GRID_POWER,
                abilityName = "Emerald Dragon Resonance",
            ),
            eventType = CombatVfxEventType.ATTACK_STARTED,
            attackerId = "mmpr_green",
            targetIds = listOf("cog_1"),
        )

        // Canonical state agreement between HdPixelVfxCanvasRenderer and HdSpriteAnimationRegistry
        assertEquals(
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdPixelVfxCanvasRenderer.resolveCanonicalRangerAnimStateForVfx(kickInst),
        )
        assertEquals(
            HdRangerAnimState.WEAPON_ATTACK,
            HdPixelVfxCanvasRenderer.resolveCanonicalRangerAnimStateForVfx(counterChordInst),
        )
        assertEquals(
            HdRangerAnimState.UNIQUE_ABILITY,
            HdPixelVfxCanvasRenderer.resolveCanonicalRangerAnimStateForVfx(resonanceInst),
        )

        // Verify durationMs-weighted frame selection (NOT linear spritePhase * frameCount)
        // In mmprGreenDragonDaggerAttackSequence (total = 590ms):
        // F0=65 (0.000..0.110), F1=75 (0.110..0.237), F2=115 (0.237..0.432), F3=95 (0.432..0.593)
        // At progress = 0.25f -> spritePhase = 0.25 / 0.78 = 0.3205 -> weighted time = 189ms -> Frame 2 (0.12, 0.41)
        // Whereas linear (0.3205 * 7).toInt() = Frame 2; pick progress = 0.335f -> spritePhase = 0.4295 ->
        // weighted time = 253.4ms -> STILL Frame 2 (0.12, 0.41), whereas linear (0.4295 * 7).toInt() = 3 (Frame 3: 0.95, 0.46)!
        val metrics = VfxStageMetrics(baseUnitSpanPx = 160f)
        val origin = Offset(260f, 360f)
        val daggerSeq = HdPhase3CIllustratedPocManifest.mmprGreenDragonDaggerAttackSequence
        val pkg = HdSpriteAnimationRegistry.mmprGreenPackage
        val cellSpanPx = metrics.baseUnitSpanPx * 0.72f
        val testProgress = 0.335f
        val spritePhase = (testProgress / 0.78f).coerceIn(0f, 0.9999f)
        val weightedSample = HdSpriteAnimController.sampleNormalized(daggerSeq, spritePhase)
        assertEquals("Weighted sample at phase=$spritePhase must select Frame 2", 2, weightedSample.frameIndex)
        assertEquals("Linear index at phase=$spritePhase would wrongly select Frame 3", 3, (spritePhase * daggerSeq.frames.size).toInt())

        val resolvedTipAtBoundary = HdPixelVfxCanvasRenderer.resolveDynamicAnimationWeaponTip(
            inst = counterChordInst,
            origin = origin,
            facingSign = 1f,
            casterScale = 1f,
            progress = testProgress,
            metrics = metrics,
            stageWidth = 900f,
            stageHeight = 700f,
        )
        val expectedF2X = origin.x + (daggerSeq.frames[2].vfxAnchorX - pkg.pivot.normalizedX) * cellSpanPx
        val expectedF2Y = origin.y + (daggerSeq.frames[2].vfxAnchorY - 0.56f) * cellSpanPx
        assertEquals(expectedF2X, resolvedTipAtBoundary.x, 0.5f)
        assertEquals(expectedF2Y, resolvedTipAtBoundary.y, 0.5f)

        // Verify Kick vs Dagger produce distinct trajectories across windup, impact, and recovery
        val kickImpactTip = HdPixelVfxCanvasRenderer.resolveDynamicAnimationWeaponTip(
            inst = kickInst,
            origin = origin,
            facingSign = 1f,
            casterScale = 1f,
            progress = 0.40f,
            metrics = metrics,
            stageWidth = 900f,
            stageHeight = 700f,
        )
        val daggerImpactTip = HdPixelVfxCanvasRenderer.resolveDynamicAnimationWeaponTip(
            inst = counterChordInst,
            origin = origin,
            facingSign = 1f,
            casterScale = 1f,
            progress = 0.40f,
            metrics = metrics,
            stageWidth = 900f,
            stageHeight = 700f,
        )
        assertNotEquals(
            "Unarmed kick and Dragon Dagger attack must resolve distinct dynamic anchors at impact",
            kickImpactTip,
            daggerImpactTip,
        )

        // Verify mmprGreenDragonDaggerAttackSequence has 7 distinct pixel-verified anchor positions
        val distinctDaggerAnchors = daggerSeq.frames.map { it.vfxAnchorX to it.vfxAnchorY }.toSet()
        assertEquals(7, distinctDaggerAnchors.size)
        assertTrue(
            "Impact frame F3 must reach forward-right blade tip",
            daggerSeq.frames[3].vfxAnchorX >= 0.90f,
        )
    }

    @Test
    fun profileShowcaseDeduplicationTapFlourishAndAlternateWeaponContextRespectClassicGreenBoundaries() {
        // 1. Classic MMPR Green tap-flourish is strictly limited to approved illustrated attack states
        val classicFlourish = previewTapFlourishStates(
            rangerId = "mmpr_green",
            suitFormId = null,
            hasModeChange = true,
        )
        assertEquals(
            listOf(HdRangerAnimState.BASIC_GRID_ATTACK, HdRangerAnimState.WEAPON_ATTACK),
            classicFlourish,
        )
        val greenPkg = HdSpriteAnimationRegistry.mmprGreenPackage
        classicFlourish.forEach { state ->
            assertTrue(
                "Tap-flourish state $state must use an approved Phase 3C illustrated asset",
                greenPkg.sequenceFor(state).atlas.resourceName.startsWith("hd_anim_poc_mmpr_green_"),
            )
        }

        // Metallic MMPR Green and other Rangers keep the full tap-flourish cycle untouched
        val metallicFlourish = previewTapFlourishStates("mmpr_green", "suit_mmpr_green_metallic", hasModeChange = true)
        assertEquals(10, metallicFlourish.size)
        val redFlourish = previewTapFlourishStates("mmpr_red", null, hasModeChange = true)
        assertEquals(10, redFlourish.size)

        // 2. Classic MMPR Green Profile Showcase omits duplicate MOVEMENT & SELECTION tabs
        val classicShowcaseTabs = showcaseAnimationCategoriesFor("mmpr_green", null)
        assertTrue(RangerAnimCategory.IDLE in classicShowcaseTabs)
        assertFalse(RangerAnimCategory.MOVEMENT in classicShowcaseTabs)
        assertFalse(RangerAnimCategory.SELECTION in classicShowcaseTabs)
        assertEquals(SHOWCASE_ANIMATION_CATEGORIES.size - 2, classicShowcaseTabs.size)

        // Metallic MMPR Green & other Rangers retain full SHOWCASE_ANIMATION_CATEGORIES
        assertEquals(SHOWCASE_ANIMATION_CATEGORIES, showcaseAnimationCategoriesFor("mmpr_green", "suit_mmpr_green_metallic"))
        assertEquals(SHOWCASE_ANIMATION_CATEGORIES, showcaseAnimationCategoriesFor("mmpr_red", null))

        // 3. Passing equippedAlternateWeaponId into render plan resolves cleanly for Classic MMPR Green
        val altPlan = resolveRangerBattleRenderPlan(
            rangerId = "mmpr_green",
            suitFormId = null,
            equippedAlternateWeaponId = "weapon_machine_mmpr_green",
            resolvedCategory = RangerAnimCategory.IDLE,
            resolvedPose = Hd2dRangerAnimPose.IDLE,
            inCombatScene = false,
            atlasAvailableChecker = { true },
        )
        assertEquals(RangerBattleRenderMode.HD_SPRITE_SHEET, altPlan.mode)
        assertEquals(HdRangerAnimState.BATTLE_IDLE, altPlan.hdResolvedState)
        assertEquals("hd_anim_poc_mmpr_green_battle_idle", altPlan.hdSequence?.atlas?.resourceName)
    }

    @Test
    fun nonRegressionMetallicGreenDragonzordAndUnrelatedRangersRemainUntouched() {
        // Metallic MMPR Green keeps STANDARD_IDLE out of combat and metallic package
        val metallicIdle = HdSpriteAnimationRegistry.resolveRangerState(
            category = RangerAnimCategory.IDLE,
            pose = Hd2dRangerAnimPose.IDLE,
            isActing = false,
            isAttacking = false,
            isHit = false,
            inCombat = false,
            rangerId = "mmpr_green",
            suitFormId = "suit_mmpr_green_metallic",
        )
        assertEquals(HdRangerAnimState.STANDARD_IDLE, metallicIdle)
        val metallicPkg = HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_green", "suit_mmpr_green_metallic")!!
        assertEquals("hd_anim_mmpr_green_metallic_idle", metallicPkg.sequenceFor(metallicIdle).atlas.resourceName)

        // Unrelated Rangers keep STANDARD_IDLE out of combat and existing combat routing
        listOf("mmpr_red", "mmpr_blue", "lost_galaxy_magna_defender", "time_force_pink", "mystic_red").forEach { id ->
            val idle = HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.IDLE,
                pose = Hd2dRangerAnimPose.IDLE,
                isActing = false,
                isAttacking = false,
                isHit = false,
                inCombat = false,
                rangerId = id,
            )
            assertEquals("Out-of-combat idle for $id must remain STANDARD_IDLE", HdRangerAnimState.STANDARD_IDLE, idle)
        }

        // Magna Defender routing remains intact
        assertEquals(
            HdRangerAnimState.UNIQUE_ABILITY,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.BASIC_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
                isActing = true,
                isAttacking = true,
                isHit = false,
                inCombat = true,
                vfxKind = VfxKind.GRID_POWER,
                abilityName = "Magna Blaster Beam",
                rangerId = "lost_galaxy_magna_defender",
            ),
        )

        // Dragonzord approved Batch 1 illustrated sequences remain intact
        val zordPkg = HdSpriteAnimationRegistry.resolveZordPackage("zord_dragonzord")!!
        assertEquals("hd_anim_poc_dragonzord_battle_stance", zordPkg.sequenceFor(HdZordAnimState.BATTLE_STANCE).atlas.resourceName)
        assertEquals("hd_anim_poc_dragonzord_signature_attack", zordPkg.sequenceFor(HdZordAnimState.DRILL_ATTACK).atlas.resourceName)
        assertEquals("hd_anim_poc_dragonzord_hit_reaction", zordPkg.sequenceFor(HdZordAnimState.HIT_REACTION).atlas.resourceName)
    }
}
