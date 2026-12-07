package com.example

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.example.combat.ActiveStatus
import com.example.combat.BattleMode
import com.example.combat.BattleResultSummary
import com.example.combat.BattleState
import com.example.combat.CombatUnit
import com.example.combat.CombatVfxState
import com.example.combat.VfxKind
import com.example.combat.resolveCombatImpactSpec
import com.example.combat.vfx.CombatUnitVfxSnapshot
import com.example.combat.vfx.CombatVfxEvent
import com.example.combat.vfx.CombatVfxEventBridge
import com.example.combat.vfx.CombatVfxEventType
import com.example.combat.vfx.CombatVfxManager
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.HdPixelVfxCanvasRenderer
import com.example.combat.vfx.UltimateCinematicStage
import com.example.combat.vfx.VfxCategory
import com.example.combat.vfx.VfxEffectSpec
import com.example.combat.vfx.VfxElementType
import com.example.combat.vfx.VfxLifecycleStage
import com.example.combat.vfx.VfxPerformancePriority
import com.example.combat.vfx.VfxQualityPreset
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.vfx.VfxSpriteSheetStore
import com.example.combat.vfx.VfxStageMetrics
import com.example.combat.vfx.VfxStageTiming
import com.example.combat.vfx.VfxWeaponFamily
import com.example.model.AbilityEffectType
import com.example.model.BattleComponentState
import com.example.model.EnemyFaction
import com.example.model.GameCatalog
import com.example.model.GridPowerVfxStyle
import com.example.model.StatusEffectType
import com.example.model.UltimateCinematicStyle
import com.example.ui.hd2d.ZordComponentVisualCategory
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive QA verification suite for the Ranger Saga Master Combat VFX Framework (v1.0).
 * Verifies Registry integrity, all 14 categories, elemental non-suit-color accuracy, 3-layer
 * identity across all 42 Rangers/weapons/factions/Zords/Megazords, 5-stage & 8-stage lifecycles,
 * fallback safety, Android performance caps, reactive event bridging, and presentation-only preservation.
 */
class CombatVfxFrameworkTest {

    @Test
    fun registry_hasZeroDuplicates_andCoversAll14Categories_10Elements_17Statuses() {
        val audit = CombatVfxRegistry.auditSummary()
        assertEquals("Registry must have zero duplicate effect IDs", 0, audit.duplicateIdCount)
        assertTrue("All 14 VFX categories must be covered: missing=${audit.missingCategories}", audit.missingCategories.isEmpty())
        assertEquals(VfxCategory.entries.size, audit.coveredCategories.size)
        assertEquals(10, audit.coveredElements.size)
        assertEquals(StatusEffectType.entries.size, audit.coveredStatuses.size)
        assertTrue("Must contain reusable foundational effects", audit.reusableFoundationCount >= 10)
        assertTrue("Must contain unique signature effects", audit.uniqueSignatureCount >= 10)
        assertTrue("Registry audit must report healthy", audit.isHealthy)
    }

    @Test
    fun registry_rejectsDuplicateRegistration_andSupportsExtensibleCustomEffects() {
        val duplicate = CombatVfxRegistry.builtInSpecs.first()
        assertFalse("Duplicate ID registration must be rejected", CombatVfxRegistry.register(duplicate))

        val customId = "vfx_custom_future_season_test"
        val customSpec = VfxEffectSpec(
            id = customId,
            displayName = "Future Season Test Burst",
            category = VfxCategory.VFX_02_ENERGY_COMBAT,
            associatedEventOrAbility = "future_season_ability",
            pattern = VfxRenderPattern.ENERGY_SPHERE_DETONATION,
        )
        try {
            assertTrue("New unique ID should register cleanly", CombatVfxRegistry.register(customSpec))
            assertEquals(customSpec, CombatVfxRegistry.getById(customId))
            assertFalse("Second registration of same custom ID must fail", CombatVfxRegistry.register(customSpec))
        } finally {
            assertTrue(CombatVfxRegistry.unregisterCustom(customId))
            assertNull(CombatVfxRegistry.getById(customId))
        }
    }

    @Test
    fun elementalResolution_neverBlindlyAssignsElementByRangerSuitColor() {
        // SPD Red wears Red, but Delta Enforcer is pure Cyber/Grid Energy — NOT Fire!
        val spdRedEvent = CombatVfxEvent(
            eventId = 1L,
            eventType = CombatVfxEventType.ATTACK_CONNECTED,
            attackerId = "spd_red",
            targetIds = listOf("krybot_1"),
            primaryColor = RangerCrimson,
            secondaryColor = CyberCyan,
            vfxKind = VfxKind.GRID_POWER,
            gridPowerStyle = GridPowerVfxStyle.DELTA_ENFORCER,
            abilityName = "Delta Enforcer",
        )
        val spdIdentity = CombatVfxRegistry.resolveIdentityContext(spdRedEvent)
        assertNotEquals("SPD Red must not auto-resolve to FIRE from suit color", VfxElementType.FIRE, spdIdentity.element)
        assertEquals(VfxElementType.NONE, spdIdentity.element)

        // MMPR Blue wears Blue, but Tricera Ion Arc is LIGHTNING — NOT Water!
        val mmprBlueEvent = CombatVfxEvent(
            eventId = 2L,
            eventType = CombatVfxEventType.ATTACK_CONNECTED,
            attackerId = "mmpr_blue",
            targetIds = listOf("putty_1"),
            primaryColor = RangerBlue,
            secondaryColor = CyberCyan,
            vfxKind = VfxKind.GRID_POWER,
            gridPowerStyle = GridPowerVfxStyle.TRICERA_ARC,
            abilityName = "Tricera Ion Arc",
        )
        assertEquals(VfxElementType.LIGHTNING, CombatVfxRegistry.resolveIdentityContext(mmprBlueEvent).element)

        // Mystic Blue genuinely uses Water (Tidal Deluge)
        val mysticBlueEvent = CombatVfxEvent(
            eventId = 3L,
            eventType = CombatVfxEventType.ATTACK_CONNECTED,
            attackerId = "mystic_blue",
            targetIds = listOf("putty_1"),
            primaryColor = RangerBlue,
            secondaryColor = CyberCyan,
            vfxKind = VfxKind.GRID_POWER,
            gridPowerStyle = GridPowerVfxStyle.TIDAL_DELUGE,
            abilityName = "Tidal Deluge",
        )
        assertEquals(VfxElementType.WATER, CombatVfxRegistry.resolveIdentityContext(mysticBlueEvent).element)
    }

    @Test
    fun allRangers_allFactions_zordsAndMegazords_resolveDistinct3LayerIdentities() {
        // Every Ranger in GameCatalog resolves cleanly with an authentic weapon style & valid effect spec
        assertTrue("Catalog must contain at least 41 Rangers", GameCatalog.rangers.size >= 41)
        val resolvedWeaponFamilies = mutableSetOf<VfxWeaponFamily>()
        GameCatalog.rangers.forEach { ranger ->
            val evt = CombatVfxEvent(
                eventId = 10L,
                eventType = CombatVfxEventType.WEAPON_ABILITY_ACTIVATED,
                attackerId = ranger.id,
                targetIds = listOf("enemy_1"),
                primaryColor = ranger.color,
                secondaryColor = ranger.visorColor,
                vfxKind = VfxKind.WEAPON_ABILITY,
            )
            val identity = CombatVfxRegistry.resolveIdentityContext(evt)
            assertNotNull("Ranger ${ranger.id} must resolve weaponStyle", identity.weaponStyle)
            resolvedWeaponFamilies.add(identity.weaponFamily)
            val (spec, usedFallback) = CombatVfxRegistry.resolveSpecForEvent(evt, identity)
            assertFalse("Ranger ${ranger.id} weapon VFX must not fall back", usedFallback)
            assertEquals(VfxCategory.VFX_04_WEAPON_EFFECTS, spec.category)
        }
        assertTrue("Roster must cover at least 7 distinct weapon families", resolvedWeaponFamilies.size >= 7)

        // All 6 Enemy Factions resolve to VFX_10_ENEMY_COMBAT
        EnemyFaction.entries.forEach { faction ->
            val evt = CombatVfxEvent(
                eventId = 20L,
                eventType = CombatVfxEventType.ATTACK_CONNECTED,
                attackerId = "enemy_${faction.id}",
                targetIds = listOf("mmpr_red"),
                primaryColor = faction.accentColor,
                secondaryColor = Color.Black,
                vfxKind = VfxKind.ENEMY_ABILITY,
                enemyFaction = faction,
            )
            val identity = CombatVfxRegistry.resolveIdentityContext(evt)
            val (spec, fallback) = CombatVfxRegistry.resolveSpecForEvent(evt, identity)
            assertFalse(fallback)
            assertEquals(VfxCategory.VFX_10_ENEMY_COMBAT, spec.category)
        }

        // Individual Zord vs. Megazord resolve to distinct categories & colossal scale
        val zordEvt = CombatVfxEvent(
            eventId = 30L,
            eventType = CombatVfxEventType.ZORD_ATTACK_EXECUTED,
            attackerId = "zord_dragonzord",
            targetIds = listOf("giant_goldar"),
            primaryColor = DragonEmerald,
            secondaryColor = MorphinGold,
            vfxKind = VfxKind.ZORD_BEAM,
            isZord = true,
            isMegazord = false,
            zordOrMegazordId = "zord_dragonzord",
        )
        val megazordEvt = CombatVfxEvent(
            eventId = 31L,
            eventType = CombatVfxEventType.MEGAZORD_ATTACK_EXECUTED,
            attackerId = "zord_dino_megazord",
            targetIds = listOf("giant_goldar"),
            primaryColor = RangerCrimson,
            secondaryColor = MorphinGold,
            vfxKind = VfxKind.ZORD_FINISHER,
            isZord = true,
            isMegazord = true,
            zordOrMegazordId = "zord_dino_megazord",
        )
        val (zordSpec, _) = CombatVfxRegistry.resolveSpecForEvent(zordEvt, CombatVfxRegistry.resolveIdentityContext(zordEvt))
        val (megaSpec, _) = CombatVfxRegistry.resolveSpecForEvent(megazordEvt, CombatVfxRegistry.resolveIdentityContext(megazordEvt))
        assertEquals(VfxCategory.VFX_11_ZORD_COMBAT, zordSpec.category)
        assertEquals(VfxCategory.VFX_12_MEGAZORD_COMBAT, megaSpec.category)
        assertTrue("Megazord VFX scale must exceed individual Zord VFX scale", megaSpec.scale > zordSpec.scale)
    }

    @Test
    fun healingSupport_andUltimate8Stages_resolveDistinctScopesAndProgression() {
        val singleHealEvt = CombatVfxEvent(
            eventId = 40L,
            eventType = CombatVfxEventType.HEALING_APPLIED,
            attackerId = "mmpr_pink",
            targetIds = listOf("mmpr_red"),
            primaryColor = DragonEmerald,
            secondaryColor = MorphinGold,
            abilityEffectType = AbilityEffectType.HEAL,
            isTeamScope = false,
        )
        val teamHealEvt = singleHealEvt.copy(
            eventId = 41L,
            targetIds = listOf("mmpr_red", "mmpr_blue", "mmpr_green"),
            isTeamScope = true,
        )
        val (singleSpec, _) = CombatVfxRegistry.resolveSpecForEvent(singleHealEvt, CombatVfxRegistry.resolveIdentityContext(singleHealEvt))
        val (teamSpec, _) = CombatVfxRegistry.resolveSpecForEvent(teamHealEvt, CombatVfxRegistry.resolveIdentityContext(teamHealEvt))
        assertEquals("vfx_support_heal_single", singleSpec.id)
        assertEquals("vfx_support_heal_team", teamSpec.id)
        assertNotEquals(singleSpec.pattern, teamSpec.pattern)

        // All 10 Ultimate styles registered & 8-stage checkpoints progress cleanly
        UltimateCinematicStyle.entries.forEach { style ->
            val spec = CombatVfxRegistry.getById("vfx_ult_${style.name.lowercase()}")
            assertNotNull("Missing Ultimate VFX for $style", spec)
            assertEquals(VfxCategory.VFX_09_ULTIMATE_ATTACKS, spec?.category)
            assertTrue(spec?.lightingConfig?.allowFullScreenTakeover == true)
        }
        assertEquals(UltimateCinematicStage.ACTIVATION_FLASH, UltimateCinematicStage.at(0.02f))
        assertEquals(UltimateCinematicStage.ENERGY_BUILDUP, UltimateCinematicStage.at(0.15f))
        assertEquals(UltimateCinematicStage.CHARACTER_FOCUS, UltimateCinematicStage.at(0.30f))
        assertEquals(UltimateCinematicStage.WEAPON_TRANSFORM_CHARGE, UltimateCinematicStage.at(0.45f))
        assertEquals(UltimateCinematicStage.ATTACK_EXECUTION, UltimateCinematicStage.at(0.60f))
        assertEquals(UltimateCinematicStage.CLIMACTIC_IMPACT, UltimateCinematicStage.at(0.75f))
        assertEquals(UltimateCinematicStage.EXPLOSION_AFTERMATH, UltimateCinematicStage.at(0.86f))
        assertEquals(UltimateCinematicStage.RETURN_TO_BATTLEFIELD, UltimateCinematicStage.at(0.96f))
    }

    @Test
    fun manager_advances5StageLifecycle_cleansUpCompletedEffects_andHandlesFallbacksSafely() {
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        val inst = manager.triggerById(
            effectId = "vfx_phys_sword_slash",
            attackerId = "mmpr_red",
            targetIds = listOf("putty_1"),
        )
        assertNotNull(inst)
        assertFalse(inst!!.usedFallback)
        assertEquals(VfxLifecycleStage.PREPARATION, inst.currentStage)

        val timing: VfxStageTiming = inst.spec.timing
        val total = timing.totalDurationMs

        manager.advanceTime((total * 0.25f).toLong())
        assertEquals(VfxLifecycleStage.EXECUTION, manager.activeInstances().first().currentStage)

        manager.advanceTime((total * 0.30f).toLong())
        assertEquals(VfxLifecycleStage.IMPACT, manager.activeInstances().first().currentStage)

        manager.advanceTime((total * 0.22f).toLong())
        assertEquals(VfxLifecycleStage.AFTEREFFECT, manager.activeInstances().first().currentStage)

        manager.advanceTime((total * 0.14f).toLong())
        assertEquals(VfxLifecycleStage.RECOVERY, manager.activeInstances().first().currentStage)

        // Advance past completion — must auto-terminate and leave zero leaked effects
        manager.advanceTime(total)
        assertTrue("Completed VFX must be automatically cleaned up", manager.activeInstances().isEmpty())
        assertEquals(1L, manager.metrics().totalCompleted)

        // Missing effect ID & missing PNG sprite-sheet must safely fall back without crashing
        val fallbackInst = manager.triggerById(
            effectId = "vfx_non_existent_effect_xyz",
            attackerId = "mmpr_red",
            targetIds = listOf("putty_1"),
        )
        assertNotNull(fallbackInst)
        assertTrue("Missing registry ID must report fallback used", fallbackInst!!.usedFallback)
        assertEquals("vfx_core_impact_flash", fallbackInst.spec.id)
        assertNull("Missing PNG sprite-sheet must safely return null", VfxSpriteSheetStore.resolve(null, "vfx_missing_sheet"))
        manager.clearAll()
        assertTrue(manager.activeInstances().isEmpty())
    }

    @Test
    fun manager_enforcesAndroidQualityCaps_priorityEviction_andImpactScaling() {
        val manager = CombatVfxManager(VfxQualityPreset.LOW)
        // Fill LOW cap (6) with ambient battlefield residue effects
        repeat(6) { idx ->
            manager.triggerById("vfx_env_ground_fracture", "u$idx", listOf("e$idx"))
        }
        assertEquals(VfxQualityPreset.LOW.maxConcurrentEffects, manager.activeInstances().size)

        // Dispatch a CRITICAL Megazord finisher — must evict an AMBIENT effect and stay within cap!
        val mega = manager.triggerById("vfx_megazord_finisher_beam", "zord_dino_megazord", listOf("giant_goldar"))
        assertNotNull("CRITICAL effect must evict AMBIENT effect when at cap", mega)
        assertEquals(VfxQualityPreset.LOW.maxConcurrentEffects, manager.activeInstances().size)
        assertTrue(manager.activeInstances().any { it.spec.performancePriority == VfxPerformancePriority.CRITICAL })
        assertTrue(manager.metrics().totalEvictedLowPriority >= 1L)

        // Particle count & impact shake scale down cleanly on LOW quality
        val highSpec = resolveCombatImpactSpec(VfxKind.ULTIMATE, isCrit = true, qualityPreset = VfxQualityPreset.HIGH)
        val lowSpec = resolveCombatImpactSpec(VfxKind.ULTIMATE, isCrit = true, qualityPreset = VfxQualityPreset.LOW)
        assertTrue("LOW quality preset must reduce shake amplitude", lowSpec.shakeAmplitudeDp < highSpec.shakeAmplitudeDp)
        assertTrue("LOW quality preset must reduce impact flash alpha", lowSpec.impactFlashAlpha < highSpec.impactFlashAlpha)
    }

    @Test
    fun reactiveEventBridge_detectsAllCombatTransitions_withoutMutatingBattleState() {
        val ally = CombatUnit(
            id = "zord_dino_megazord",
            name = "Dino Megazord",
            isAlly = true,
            isZord = true,
            isGiant = true,
            isMegazord = true,
            hp = 1200,
            maxHp = 1200,
            ep = 40,
            maxEp = 100,
            atk = 220,
            def = 160,
            spd = 95,
            primaryColor = RangerCrimson,
            accentColor = MorphinGold,
            barrierShieldHp = 200,
            battleComponents = listOf(
                BattleComponentState("c_arms", "Arms", ZordComponentVisualCategory.WEAPON_SYSTEM, integrity = 100),
            ),
        )
        val enemy = CombatUnit(
            id = "giant_goldar",
            name = "Giant Goldar",
            isAlly = false,
            isZord = true,
            isGiant = true,
            hp = 400,
            maxHp = 1000,
            ep = 20,
            maxEp = 100,
            atk = 180,
            def = 130,
            spd = 88,
            primaryColor = MorphinGold,
            accentColor = RangerCrimson,
            codexKey = "giant_goldar_titan",
        )
        val prevSnapshots = mapOf(
            ally.id to CombatUnitVfxSnapshot.from(ally),
            enemy.id to CombatUnitVfxSnapshot.from(enemy),
        )

        // Simulate next battle snapshot: Zord phase entered, shield broke, component impaired, Burn applied, enemy defeated, victory!
        val nextAlly = ally.copy(
            barrierShieldHp = 0,
            statuses = listOf(ActiveStatus(StatusEffectType.ATK_UP, turnsRemaining = 2)),
            battleComponents = listOf(
                BattleComponentState("c_arms", "Arms", ZordComponentVisualCategory.WEAPON_SYSTEM, integrity = 15),
            ),
        )
        val nextEnemy = enemy.copy(hp = 0)
        val nextState = BattleState(
            mode = BattleMode.MISSION,
            title = "Test Zord Clash",
            inZordPhase = true,
            allies = listOf(nextAlly),
            enemies = listOf(nextEnemy),
            activeCombo = GameCatalog.comboAttacks.first(),
            result = BattleResultSummary(victory = true, mode = BattleMode.MISSION, title = "VICTORY", subtitle = "Cleared"),
        )

        val events = CombatVfxEventBridge.diffReactiveEvents(
            prevInZordPhase = false,
            prevVictory = false,
            prevUnits = prevSnapshots,
            currentState = nextState,
        )
        val types = events.map { it.eventType }.toSet()
        assertTrue(CombatVfxEventType.ZORD_SUMMONED in types)
        assertTrue(CombatVfxEventType.SHIELD_BROKEN in types)
        assertTrue(CombatVfxEventType.ZORD_COMPONENT_BROKEN in types)
        assertTrue(CombatVfxEventType.BUFF_APPLIED in types)
        assertTrue(CombatVfxEventType.TARGET_DEFEATED in types)
        assertTrue(CombatVfxEventType.BATTLE_COMPLETED_VICTORY in types)

        // Dispatch all into manager and confirm presentation-only contract leaves nextState 100% untouched
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        events.forEach { manager.dispatch(it) }
        assertEquals(1200, nextState.allies.first().hp)
        assertEquals(0, nextState.enemies.first().hp)
        assertEquals(1, nextState.allies.first().statuses.size)

        // Verify CombatVfxState primary bridge works cleanly with backwards-compatible defaults
        val legacyVfx = CombatVfxState(
            id = 777L,
            kind = VfxKind.ZORD_FINISHER,
            attackerId = nextAlly.id,
            targetIds = listOf(nextEnemy.id),
            primaryColor = RangerCrimson,
            secondaryColor = MorphinGold,
            isCrit = true,
        )
        val bridged = CombatVfxEventBridge.toPrimaryCombatEvent(legacyVfx, nextState)
        assertEquals(CombatVfxEventType.MEGAZORD_ATTACK_EXECUTED, bridged.eventType)
        assertTrue(bridged.isMegazord)
    }

    @Test
    fun spriteSheet_wiringCoversAll28BundledSheetsWithValidGrids() {
        val wiredSpecs = CombatVfxRegistry.builtInSpecs.filter { !it.spriteSheet.drawableResName.isNullOrBlank() }
        assertTrue("Expected at least 35 registry specs wired to sprite sheets", wiredSpecs.size >= 35)

        val wiredResNames = wiredSpecs.mapNotNull { it.spriteSheet.drawableResName }.toSet()
        val expectedSheets = setOf(
            "vfx_sheet_hit_spark",
            "vfx_sheet_crit_impact",
            "vfx_sheet_ground_slam",
            "vfx_sheet_sword_slash",
            "vfx_sheet_dagger_flurry",
            "vfx_sheet_heavy_cleave",
            "vfx_sheet_spear_thrust",
            "vfx_sheet_energy_bolt",
            "vfx_sheet_energy_sphere",
            "vfx_sheet_energy_beam",
            "vfx_sheet_elem_fire",
            "vfx_sheet_elem_lightning",
            "vfx_sheet_elem_ice",
            "vfx_sheet_elem_water",
            "vfx_sheet_elem_wind",
            "vfx_sheet_elem_earth",
            "vfx_sheet_elem_light",
            "vfx_sheet_elem_darkness",
            "vfx_sheet_elem_corrosive",
            "vfx_sheet_heal_single",
            "vfx_sheet_heal_team",
            "vfx_sheet_shield_hex",
            "vfx_sheet_shield_shatter",
            "vfx_sheet_zord_summon",
            "vfx_sheet_zord_explosion",
            "vfx_sheet_megazord_finisher",
            "vfx_sheet_defeat_dissolve",
            "vfx_sheet_victory_burst",
        )
        assertTrue("All 28 bundled VFX PNG sprite sheets must be wired in CombatVfxRegistry", wiredResNames.containsAll(expectedSheets))

        wiredSpecs.forEach { spec ->
            val ref = spec.spriteSheet
            assertTrue("${spec.id} frameWidthPx must be > 0", ref.frameWidthPx > 0)
            assertTrue("${spec.id} frameHeightPx must be > 0", ref.frameHeightPx > 0)
            assertTrue("${spec.id} columns * rows must cover frameCount", ref.columns * ref.rows >= ref.frameCount)
            assertTrue("${spec.id} originNormalized must stay within 0..1", ref.originNormalized.x in 0f..1f && ref.originNormalized.y in 0f..1f)
        }
    }

    @Test
    fun dynamicScaling_preservesAspectRatio_scalesWithUnitAndViewport_andRespectsUiSafeBounds() {
        val hitSpec = CombatVfxRegistry.getById("vfx_core_impact_flash")!!
        val megaSpec = CombatVfxRegistry.getById("vfx_megazord_finisher_beam")!!

        // Compact phone stage with top telemetry bar & bottom ribbon clearances
        val phoneStage = Size(width = 960f, height = 620f)
        val phoneMetrics = VfxStageMetrics(
            baseUnitSpanPx = 148f,
            safeTopPx = 88f,
            safeBottomPx = 64f,
            safeHorizontalPx = 24f,
        )
        // Edge anchor right near top-right HUD corner to verify safe UI clamping
        val edgeAnchor = Offset(x = 920f, y = 70f)
        val hitPlacement = HdPixelVfxCanvasRenderer.computeDynamicSheetPlacement(
            ref = hitSpec.spriteSheet,
            spec = hitSpec,
            anchor = edgeAnchor,
            stageSize = phoneStage,
            unitScaleRatio = 1.0f,
            instanceScaleMultiplier = hitSpec.scale,
            metrics = phoneMetrics,
        )
        assertTrue("Left edge must stay inside safe horizontal margin", hitPlacement.dstLeft >= phoneMetrics.safeHorizontalPx.toInt())
        assertTrue("Top edge must stay below top sky telemetry HUD", hitPlacement.dstTop >= phoneMetrics.safeTopPx.toInt())
        assertTrue("Right edge must stay inside safe stage width", hitPlacement.dstLeft + hitPlacement.dstWidth <= (phoneStage.width - phoneMetrics.safeHorizontalPx).toInt() + 1)
        assertTrue("Bottom edge must stay above bottom ribbon HUD", hitPlacement.dstTop + hitPlacement.dstHeight <= (phoneStage.height - phoneMetrics.safeBottomPx).toInt() + 1)

        // Megazord colossal finisher scales distinctly larger than a standard Ranger hit while staying inside safe playfield
        val megaPlacement = HdPixelVfxCanvasRenderer.computeDynamicSheetPlacement(
            ref = megaSpec.spriteSheet,
            spec = megaSpec,
            anchor = Offset(phoneStage.width * 0.72f, phoneStage.height * 0.54f),
            stageSize = phoneStage,
            unitScaleRatio = 1.45f,
            instanceScaleMultiplier = megaSpec.scale,
            metrics = phoneMetrics,
        )
        assertTrue("Megazord VFX footprint must exceed standard hit spark", megaPlacement.dstWidth > hitPlacement.dstWidth)
        assertTrue("Megazord VFX top must respect HUD safe top", megaPlacement.dstTop >= phoneMetrics.safeTopPx.toInt())
        assertTrue("Megazord VFX bottom must respect HUD safe bottom", megaPlacement.dstTop + megaPlacement.dstHeight <= (phoneStage.height - phoneMetrics.safeBottomPx).toInt() + 1)

        // Aspect ratio preservation check (360x300 = 1.2:1)
        val expectedAspect = megaSpec.spriteSheet.frameWidthPx.toFloat() / megaSpec.spriteSheet.frameHeightPx.toFloat()
        val actualAspect = megaPlacement.dstWidth.toFloat() / megaPlacement.dstHeight.toFloat()
        assertTrue(
            "Sprite sheet aspect ratio must be preserved (expected=$expectedAspect, actual=$actualAspect)",
            kotlin.math.abs(expectedAspect - actualAspect) < 0.08f,
        )

        // Larger tablet stage scales VFX proportionally upward vs compact phone
        val tabletStage = Size(width = 1800f, height = 1120f)
        val tabletMetrics = phoneMetrics.copy(baseUnitSpanPx = 220f)
        val tabletHitPlacement = HdPixelVfxCanvasRenderer.computeDynamicSheetPlacement(
            ref = hitSpec.spriteSheet,
            spec = hitSpec,
            anchor = Offset(tabletStage.width * 0.65f, tabletStage.height * 0.55f),
            stageSize = tabletStage,
            unitScaleRatio = 1.0f,
            instanceScaleMultiplier = hitSpec.scale,
            metrics = tabletMetrics,
        )
        assertTrue("Tablet VFX should dynamically scale larger than compact phone VFX", tabletHitPlacement.dstWidth > hitPlacement.dstWidth)
    }

    @Test
    fun legacyVfxRenderers_areCompletelyRemoved() {
        val combatVfxClass = runCatching { Class.forName("com.example.combat.CombatVfxRendererKt") }.getOrNull()
        val rangerPixelVfxClass = runCatching { Class.forName("com.example.ui.hd2d.RangerPixelVfxRendererKt") }.getOrNull()
        assertNull("Legacy CombatVfxRenderer must not exist in compiled app", combatVfxClass)
        assertNull("Legacy RangerPixelVfxRenderer must not exist in compiled app", rangerPixelVfxClass)
    }
}


