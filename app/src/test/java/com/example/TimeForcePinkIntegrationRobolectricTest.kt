package com.example

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.combat.VfxKind
import com.example.combat.vfx.CombatVfxEvent
import com.example.combat.vfx.CombatVfxEventType
import com.example.combat.vfx.CombatVfxManager
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.VfxQualityPreset
import com.example.combat.vfx.pixel.PixelVfxAssetCompositionResolver
import com.example.combat.vfx.pixel.PixelVfxAssetLibrary
import com.example.combat.vfx.pixel.VfxVisualIdentityResolver
import com.example.model.BattlePassCatalog
import com.example.model.GameCatalog
import com.example.model.GridPowerVfxStyle
import com.example.model.InnateLoadoutWeaponCatalog
import com.example.model.MachineWeaponCatalog
import com.example.model.MoveRange
import com.example.model.MoveStyle
import com.example.model.PlayerProfile
import com.example.model.RangerBiographyCatalog
import com.example.model.RangerElement
import com.example.model.RangerMasteryCatalog
import com.example.model.RangerModeChangeCatalog
import com.example.model.RangerMoveCatalog
import com.example.model.RangerSeason
import com.example.model.SignatureWeaponCatalog
import com.example.model.SupportAffixEngine
import com.example.model.WeaponEquipmentResolver
import com.example.model.WeaponOverhaulCatalog
import com.example.ui.hd2d.ApprovedRangerArtworkRegistry
import com.example.ui.hd2d.Hd2dChestStyle
import com.example.ui.hd2d.Hd2dHelmetStyle
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.ui.hd2d.Hd2dWeaponStyle
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TimeForcePinkIntegrationRobolectricTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        PixelVfxAssetLibrary.bindContext(context)
    }

    @Test
    fun timeForceSeasonAndRangerDefinition_areCanonicalAndComplete() {
        assertEquals("Time Force", RangerSeason.TIME_FORCE.label)
        assertEquals("TIME", RangerSeason.TIME_FORCE.badgeCode)

        val jen = GameCatalog.getRanger("time_force_pink")
        assertNotNull("Expected time_force_pink in GameCatalog", jen)
        assertEquals(RangerSeason.TIME_FORCE, jen!!.season)
        assertEquals(RangerElement.WIND.name, GameCatalog.toFirestoreRanger(jen).element)

        val moves = RangerMoveCatalog.movesFor("time_force_pink")
        assertEquals(3, moves.size)
        assertTrue(moves[2].isGridPower)
        assertEquals(GridPowerVfxStyle.TIME_STRIKE, moves[2].gridPowerVfxStyle)

        val support = SupportAffixEngine.supportMoveFor("time_force_pink")
        assertEquals("time_force_pink_m4", support.id)

        val uniqueAbilities = RangerMasteryCatalog.uniqueAbilitiesFor("time_force_pink")
        assertEquals("uniq_time_force_pink_50", uniqueAbilities.first.id)
        assertEquals("uniq_time_force_pink_100", uniqueAbilities.second.id)

        val bio = RangerBiographyCatalog.biographyFor(jen)
        assertTrue(bio.civilianName.contains("Jen", ignoreCase = true))
        assertTrue(bio.seasonOfOrigin.contains("Time Force", ignoreCase = true))
    }

    @Test
    fun dualWeaponConfiguration_chronoSabersAndV5VectorWeaponAreImmediatelyAvailable() {
        val chronoSabers = SignatureWeaponCatalog.weaponFor("time_force_pink")
        assertEquals("wpn_time_force_pink", chronoSabers.id)
        assertTrue(chronoSabers.name.contains("Chrono", ignoreCase = true))

        val v5Def = InnateLoadoutWeaponCatalog.weaponById("wpn_time_force_pink_v5")
        assertNotNull("V5 Vector Weapon must exist in InnateLoadoutWeaponCatalog", v5Def)
        assertEquals("time_force_pink", v5Def!!.rangerId)
        assertEquals(0L, v5Def.shopCreditCost)
        assertTrue(v5Def.subtitle.contains("Two-Handed", ignoreCase = true))

        // Kept intentionally outside MachineWeaponCatalog.allModifiedWeapons so Moon Base partition stays clean
        assertFalse(
            MachineWeaponCatalog.allModifiedWeapons.any { it.id == "wpn_time_force_pink_v5" },
        )

        // Immediately equippable without extra unlock ownership flags
        val profile = PlayerProfile(unlockedMachineWeaponIds = emptyList())
        val equipResult = WeaponEquipmentResolver.validateEquipWeapon(
            profile = profile,
            rangerId = "time_force_pink",
            weaponId = "wpn_time_force_pink_v5",
        )
        assertTrue("Innate V5 Vector Weapon must equip without extra unlock gates", equipResult.isSuccess)
        assertEquals("wpn_time_force_pink_v5", equipResult.getOrNull()?.get("time_force_pink"))

        // Switching weapons updates Weapon Active Ability and Ultimate cleanly
        val saberAbility = WeaponOverhaulCatalog.weaponAbilityFor("time_force_pink")
        val v5Ability = WeaponOverhaulCatalog.weaponAbilityFor("time_force_pink", "wpn_time_force_pink_v5")
        assertEquals("wa_time_force_pink", saberAbility.id)
        assertEquals("wa_time_force_pink_v5", v5Ability.id)
        assertEquals(MoveStyle.MELEE, saberAbility.style)
        assertEquals(MoveStyle.RANGED, v5Ability.style)

        val saberUlt = WeaponOverhaulCatalog.ultimateFor("time_force_pink")
        val v5Ult = WeaponOverhaulCatalog.ultimateFor("time_force_pink", "wpn_time_force_pink_v5")
        assertEquals("ult_time_force_pink", saberUlt.id)
        assertEquals("ult_time_force_pink_v5", v5Ult.id)
        assertEquals(MoveRange.ALL_ENEMIES, v5Ult.range)
    }

    @Test
    fun vectorCycleModeChange_resolvesSeparateMountedFormWithoutBattlizerTerminology() {
        val modeSpec = RangerModeChangeCatalog.specFor("time_force_pink")
        assertNotNull("Expected Vector Cycle mode-change spec for time_force_pink", modeSpec)
        assertEquals("suit_time_force_pink_vector_cycle", modeSpec!!.transformedSuitFormId)
        assertFalse(modeSpec.modeName.contains("battlizer", ignoreCase = true))
        assertFalse(modeSpec.shortBadgeLabel.contains("battlizer", ignoreCase = true))

        val suitForm = BattlePassCatalog.suitForms.firstOrNull { it.id == "suit_time_force_pink_vector_cycle" }
        assertNotNull("Expected Vector Cycle SuitFormDef", suitForm)
        assertFalse(suitForm!!.name.contains("battlizer", ignoreCase = true))
        assertFalse(suitForm.unlockSourceLabel.contains("battlizer", ignoreCase = true))

        val cycleAbility = WeaponOverhaulCatalog.weaponAbilityFor(
            rangerId = "time_force_pink",
            suitFormId = "suit_time_force_pink_vector_cycle",
        )
        assertEquals("wa_time_force_pink_vector_cycle", cycleAbility.id)

        val cycleUlt = WeaponOverhaulCatalog.ultimateFor(
            rangerId = "time_force_pink",
            suitFormId = "suit_time_force_pink_vector_cycle",
        )
        assertEquals("ult_time_force_pink_vector_cycle", cycleUlt.id)

        // Core member moves transform into Vector Cycle attacks in battle
        val alternateMoves = modeSpec.alternateMoves
        assertEquals(3, alternateMoves.size)
        assertTrue(alternateMoves.none { it.name.contains("battlizer", ignoreCase = true) })
        assertTrue(alternateMoves[2].isGridPower)
        assertEquals(GridPowerVfxStyle.TIME_STRIKE, alternateMoves[2].gridPowerVfxStyle)
    }

    @Test
    fun hdSpritePackagesAndVisualSpecs_resolveDistinctlyForBaseV5AndVectorCycle() {
        val baseSpec = Hd2dRangerRegistry.resolve("time_force_pink")
        assertEquals(Hd2dHelmetStyle.TIME_FORCE_PINK, baseSpec.helmetStyle)
        assertEquals(Hd2dChestStyle.TIME_FORCE_ARROW, baseSpec.chestStyle)
        assertEquals(Hd2dWeaponStyle.CHRONO_SABERS, baseSpec.weaponStyle)

        val cycleSpec = Hd2dRangerRegistry.resolve("time_force_pink", suitFormId = "suit_time_force_pink_vector_cycle")
        assertEquals("suit_time_force_pink_vector_cycle", cycleSpec.suitFormId)

        val basePkg = HdSpriteAnimationRegistry.resolveRangerPackage("time_force_pink", null)
        val v5Pkg = HdSpriteAnimationRegistry.resolveRangerPackage("time_force_pink", null, "wpn_time_force_pink_v5")
        val cyclePkg = HdSpriteAnimationRegistry.resolveRangerPackage("time_force_pink", "suit_time_force_pink_vector_cycle")

        assertNotNull(basePkg)
        assertNotNull(v5Pkg)
        assertNotNull(cyclePkg)
        assertEquals("time_force_pink", basePkg!!.entityId)
        assertEquals("time_force_pink_v5", v5Pkg!!.entityId)
        assertEquals("suit_time_force_pink_vector_cycle", cyclePkg!!.entityId)

        listOf(basePkg, v5Pkg, cyclePkg).forEach { pkg ->
            assertEquals(14, pkg.sequences.size)
            assertNotNull(pkg.sequenceFor(HdRangerAnimState.MODE_TRANSFORM))
            assertNotNull(pkg.sequenceFor(HdRangerAnimState.VICTORY))
            assertNotNull(pkg.sequenceFor(HdRangerAnimState.ULTIMATE_ABILITY))
            assertNotNull(pkg.sequences[HdRangerAnimState.ENTRANCE.stateKey])
            assertNotNull(pkg.sequences[HdRangerAnimState.ROLL_CALL.stateKey])
        }

        // Verify approved static artwork registry entries and drawable decoding
        assertNotNull(ApprovedRangerArtworkRegistry.resolveForRanger("time_force_pink"))
        assertNotNull(
            ApprovedRangerArtworkRegistry.resolveForRanger(
                rangerId = "time_force_pink",
                suitFormId = "suit_time_force_pink_vector_cycle",
            ),
        )
        val opts = BitmapFactory.Options().apply { inScaled = false }
        listOf(
            R.drawable.img_ranger_time_force_pink_option_b to 1024,
            R.drawable.img_ranger_time_force_pink_v5_stance_option_b to 1024,
            R.drawable.img_suit_time_force_pink_vector_cycle_option_b to 1024,
            R.drawable.img_weapon_time_force_pink_option_b to 512,
            R.drawable.img_weapon_time_force_pink_v5_option_b to 512,
            R.drawable.img_helmet_time_force_pink_option_b to 256,
            R.drawable.img_helmet_suit_time_force_pink_vector_cycle_option_b to 256,
        ).forEach { (resId, expectedDim) ->
            val bmp = BitmapFactory.decodeResource(context.resources, resId, opts)
            assertNotNull("Drawable resource $resId must decode cleanly", bmp)
            assertEquals("Width mismatch for drawable $resId", expectedDim, bmp!!.width)
            assertEquals("Height mismatch for drawable $resId", expectedDim, bmp.height)
            bmp.recycle()
        }
    }

    @Test
    fun timeForceVfxAssetsAndRecipes_decodeAt96x96AndComposeDistinctFormIdentities() {
        assertEquals(32, PixelVfxAssetLibrary.GROUP_B_ASSET_KEYS.size)
        assertEquals(4, PixelVfxAssetLibrary.TIME_FORCE_ASSET_KEYS.size)

        PixelVfxAssetLibrary.TIME_FORCE_ASSET_KEYS.forEach { key ->
            val sheet = PixelVfxAssetLibrary.getSheet(key, context)
            assertNotNull("Expected Time Force VFX sheet '$key' to decode", sheet)
            assertEquals(96, sheet!!.frameWidth)
            assertEquals(96, sheet.frameHeight)
            assertEquals(8, sheet.columns)
            assertEquals(2, sheet.rows)
        }

        val vfxManager = CombatVfxManager(VfxQualityPreset.HIGH)

        // 1. Chrono Sabers Time Strike recipe
        val saberInst = vfxManager.triggerById(
            effectId = "vfx_ult_cyber_judgment_lock",
            attackerId = "time_force_pink",
            targetIds = listOf("cyclobot_1"),
            eventType = CombatVfxEventType.ULTIMATE_ACTIVATED,
            weaponStyle = Hd2dWeaponStyle.CHRONO_SABERS,
            gridPowerStyle = GridPowerVfxStyle.TIME_STRIKE,
            vfxKind = VfxKind.ULTIMATE,
        )
        assertNotNull(saberInst)
        val saberRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(
            saberInst!!,
            VfxVisualIdentityResolver.resolve(saberInst.identity),
        )
        assertTrue(
            "Expected chrono_sabers recipeId, got ${saberRecipe.recipeId}",
            saberRecipe.recipeId.contains("chrono_sabers"),
        )
        assertTrue(saberRecipe.layers.any { it.assetKey == PixelVfxAssetLibrary.TF_CLOCK_STRIKE })
        assertTrue(saberRecipe.layers.any { it.assetKey == PixelVfxAssetLibrary.TF_SABER_SLASH })
        vfxManager.clearAll()

        // 2. V5 Vector Weapon recipe (ensuring InnateLoadoutWeaponCatalog preserves equippedAlternateWeaponId)
        val v5Event = CombatVfxEvent(
            eventId = 200L,
            eventType = CombatVfxEventType.ATTACK_CONNECTED,
            attackerId = "time_force_pink",
            targetIds = listOf("cyclobot_1"),
            primaryColor = Color(0xFFEC4899),
            secondaryColor = Color(0xFF22D3EE),
            vfxKind = VfxKind.SPECIAL,
            weaponStyle = Hd2dWeaponStyle.V5_VECTOR_WEAPON,
            equippedAlternateWeaponId = "wpn_time_force_pink_v5",
            preferResolvedWeaponPalette = true,
            season = RangerSeason.TIME_FORCE,
        )
        val v5ResolvedIdentity = CombatVfxRegistry.resolveIdentityContext(v5Event)
        assertEquals("wpn_time_force_pink_v5", v5ResolvedIdentity.equippedAlternateWeaponId)
        val v5Inst = vfxManager.dispatch(v5Event).firstOrNull()
        assertNotNull(v5Inst)
        val v5Recipe = PixelVfxAssetCompositionResolver.resolveRecipe(
            v5Inst!!,
            VfxVisualIdentityResolver.resolve(v5Inst.identity),
        )
        assertTrue(
            "Expected _v5_ recipeId, got ${v5Recipe.recipeId}",
            v5Recipe.recipeId.contains("_v5_"),
        )
        assertTrue(v5Recipe.layers.any { it.assetKey == PixelVfxAssetLibrary.TF_VECTOR_BLAST })
        assertTrue(v5Recipe.layers.any { it.assetKey == PixelVfxAssetLibrary.TF_CHRONO_SCAN })
        vfxManager.clearAll()

        // 3. Vector Cycle Mode Change recipe
        val cycleInst = vfxManager.triggerById(
            effectId = "vfx_summon_power_activation",
            attackerId = "time_force_pink",
            targetIds = listOf("time_force_pink"),
            eventType = CombatVfxEventType.BUFF_APPLIED,
            suitFormId = "suit_time_force_pink_vector_cycle",
            vfxKind = VfxKind.MODE_CHANGE,
        )
        assertNotNull(cycleInst)
        val cycleIdentity = VfxVisualIdentityResolver.resolve(cycleInst!!.identity)
        assertEquals("mode_time_force_pink_vector_cycle", cycleIdentity.motifStyle)
        val cycleRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(cycleInst, cycleIdentity)
        assertTrue(
            "Expected vector_cycle mode_transform recipeId, got ${cycleRecipe.recipeId}",
            cycleRecipe.recipeId.contains("vector_cycle_mode_transform"),
        )
        assertTrue(cycleRecipe.layers.any { it.assetKey == PixelVfxAssetLibrary.TF_CHRONO_SCAN })
        assertTrue(cycleRecipe.layers.any { it.assetKey == PixelVfxAssetLibrary.TF_VECTOR_BLAST })
        vfxManager.clearAll()
    }

    @Test
    fun timeForcePink_isAvailableInSpecialOpsStoreAndAllUploadedVfxBatchesDecode() {
        val unlockListing = com.example.model.SpecialOpsCatalog.shopListings.firstOrNull {
            it.kind == com.example.model.SpecialOpsShopItemKind.RANGER_UNLOCK && it.targetId == "time_force_pink"
        }
        assertNotNull("Time Force Pink Ranger direct unlock must exist in Special Ops Store", unlockListing)
        assertEquals("spec_shop_unlock_time_force_pink", unlockListing!!.id)
        assertTrue(unlockListing.isOneTimeLifetimeUnlock)

        val shardListing = com.example.model.SpecialOpsCatalog.shopListings.firstOrNull {
            it.kind == com.example.model.SpecialOpsShopItemKind.RANGER_SHARDS && it.targetId == "time_force_pink"
        }
        assertNotNull("Time Force Pink Ranger shard pack must exist in Special Ops Store", shardListing)
        assertEquals("spec_shop_shards_time_force_pink", shardListing!!.id)

        assertEquals(14, PixelVfxAssetLibrary.GROUP_D_ASSET_KEYS.size)
        assertEquals(15, PixelVfxAssetLibrary.ALPHA_EFFECT_ASSET_KEYS.size)
        (PixelVfxAssetLibrary.GROUP_D_ASSET_KEYS + PixelVfxAssetLibrary.ALPHA_EFFECT_ASSET_KEYS).forEach { key ->
            val sheet = PixelVfxAssetLibrary.getSheet(key, context)
            assertNotNull("Expected uploaded VFX sheet '$key' to decode cleanly", sheet)
            sheet!!
            assertEquals(16, sheet.totalFrames)
            assertEquals(96, sheet.frameWidth)
            assertEquals(96, sheet.frameHeight)
            val cornerAlpha = (sheet.getFramePixels(0)[0] ushr 24) and 0xFF
            assertEquals("VFX sheet '$key' must have transparent top-left corner", 0, cornerAlpha)
        }
    }
}
