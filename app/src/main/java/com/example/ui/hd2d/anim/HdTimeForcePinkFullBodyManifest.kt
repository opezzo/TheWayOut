package com.example.ui.hd2d.anim

import com.example.R

/**
 * Full-body articulated Option B sprite-sheet manifest for Jen Scotts (Time Force Pink):
 * 1. Base Chrono Sabers (`time_force_pink`, dual asymmetric Chrono Sabers + hilt-to-hilt Time Strike)
 * 2. V5 Vector Weapon (`time_force_pink_v5`, two-handed V5 cannon stance)
 * 3. Vector Cycle Mode (`suit_time_force_pink_vector_cycle`, mounted futuristic combat motorcycle form)
 */
object HdTimeForcePinkFullBodyManifest {

    val timeForcePinkModeTransformSequence: HdAnimSequenceMeta by lazy {
        HdAnimSequenceMeta(
            stateKey = HdRangerAnimState.MODE_TRANSFORM.stateKey,
            displayName = "Vector Cycle Temporal Summon",
            atlas = HdAtlasSheetMeta(
                drawableRes = R.drawable.hd_anim_tf_pink_mode_transform,
                resourceName = "hd_anim_tf_pink_mode_transform",
                md5Hash = "4e46c93cdebc6a1d35852d56bc6b9d38",
                atlasWidthPx = 1024,
                atlasHeightPx = 1024,
                columns = 4,
                rows = 4,
                frameCount = 16,
            ),
            nominalFps = 20.0f,
            looping = false,
            nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            frames = List(16) { idx ->
                val cue = when {
                    idx in 2..5 -> HdVfxCueType.RANGER_GRID_SPARK
                    idx in 6..10 -> HdVfxCueType.RANGER_MODE_TRANSFORM_FLASH
                    idx in 11..13 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                    idx == 14 -> HdVfxCueType.RANGER_VICTORY_SHINE
                    else -> HdVfxCueType.NONE
                }
                HdAnimFrameMeta(
                    frameIndex = idx,
                    durationMs = if (idx in 6..10) 45 else 52,
                    vfxCue = cue,
                    vfxAnchorX = if (idx < 7) 0.50f else 0.56f,
                    vfxAnchorY = if (idx < 7) 0.48f else 0.54f,
                    vfxIntensity = when {
                        idx in 7..9 -> 1.00f
                        idx in 5..12 -> 0.78f
                        idx in 2..4 || idx == 13 -> 0.54f
                        else -> 0f
                    },
                    isImpactFrame = idx == 8 || idx == 9,
                )
            },
        )
    }

    val timeForcePinkBasePackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "time_force_pink",
            entityClass = HdEntityClass.RANGER,
            variantId = "chrono_sabers",
            displayName = "Jen Scotts — Time Force Pink Ranger",
            pivot = HdPivotPoint(0.50f, 236f / 256f, 236f / 256f, 0.96f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/time_force_pink",
            sequences = buildStandardSequences(
                weaponLabel = "Chrono Saber Twin Cross",
                uniqueLabel = "Chronos Stasis Wave",
                ultimateLabel = "Time Strike: Chrono Convergence",
                comboLabel = "Chrono Saber Temporal Rush",
                victoryLabel = "Time Force Pink Victory",
                standardIdle = SheetDef(R.drawable.hd_anim_tf_pink_standard_idle, "hd_anim_tf_pink_standard_idle", "0f926195c1e7c0a896f879e9499f511c", 1024, 512, 4, 2, 8),
                battleIdle = SheetDef(R.drawable.hd_anim_tf_pink_battle_idle, "hd_anim_tf_pink_battle_idle", "2fe11d410b8bb44dee703da58e08e62f", 1024, 512, 4, 2, 8),
                blockReaction = SheetDef(R.drawable.hd_anim_tf_pink_block_reaction, "hd_anim_tf_pink_block_reaction", "54e3630005c4c101ba49daa74feabe24", 1024, 512, 4, 2, 8),
                hitReaction = SheetDef(R.drawable.hd_anim_tf_pink_hit_reaction, "hd_anim_tf_pink_hit_reaction", "fb40d01d5653ea3fcc58955b4173a154", 1024, 512, 4, 2, 8),
                basicAttack = SheetDef(R.drawable.hd_anim_tf_pink_basic_grid_attack, "hd_anim_tf_pink_basic_grid_attack", "bb498a9235d9a52cedd27d9fc8c0e5cc", 1024, 768, 4, 3, 12),
                weaponAttack = SheetDef(R.drawable.hd_anim_tf_pink_weapon_attack, "hd_anim_tf_pink_weapon_attack", "54816fdce498edc45ff4be6dfc5cdb8c", 1024, 1024, 4, 4, 14),
                uniqueAbility = SheetDef(R.drawable.hd_anim_tf_pink_unique_ability, "hd_anim_tf_pink_unique_ability", "1c5d9df7ea1080cd03837a16ec9f8ccd", 1024, 1024, 4, 4, 16),
                ultimateAbility = SheetDef(R.drawable.hd_anim_tf_pink_ultimate_ability, "hd_anim_tf_pink_ultimate_ability", "eed3031b8bfca9cdf9ebcac6bd1bf681", 1024, 1536, 4, 6, 22),
                comboSequence = SheetDef(R.drawable.hd_anim_tf_pink_combo_sequence, "hd_anim_tf_pink_combo_sequence", "3d7ac6b3beb83303de813c08f201b189", 1024, 1024, 4, 4, 14),
                victory = SheetDef(R.drawable.hd_anim_tf_pink_victory, "hd_anim_tf_pink_victory", "7689532b6d1c5568aec3cebc7c9c0019", 1024, 768, 4, 3, 12),
                defeat = SheetDef(R.drawable.hd_anim_tf_pink_defeat, "hd_anim_tf_pink_defeat", "ed932b123667a078145bbba0cf6cd0eb", 1024, 768, 4, 3, 10),
                isBlasterLayout = false,
                isVehicleLayout = false,
            ),
        )
    }

    val timeForcePinkV5Package: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "time_force_pink_v5",
            entityClass = HdEntityClass.RANGER,
            variantId = "v5_vector_weapon",
            displayName = "Jen Scotts — V5 Vector Weapon Stance",
            pivot = HdPivotPoint(0.50f, 236f / 256f, 236f / 256f, 0.96f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/time_force_pink_v5",
            sequences = buildStandardSequences(
                weaponLabel = "V5 Vector Particle Discharge",
                uniqueLabel = "V5 Chrono Lock Barrage",
                ultimateLabel = "V5 Temporal Hyper-Beam",
                comboLabel = "V5 Vector Volley Rush",
                victoryLabel = "V5 Vector Victory Salute",
                standardIdle = SheetDef(R.drawable.hd_anim_tf_pink_v5_standard_idle, "hd_anim_tf_pink_v5_standard_idle", "70a2449b1207314948581dbf1d68f4b8", 1024, 512, 4, 2, 8),
                battleIdle = SheetDef(R.drawable.hd_anim_tf_pink_v5_battle_idle, "hd_anim_tf_pink_v5_battle_idle", "8fdadbcb54a2e596c95dd2610955192b", 1024, 512, 4, 2, 8),
                blockReaction = SheetDef(R.drawable.hd_anim_tf_pink_v5_block_reaction, "hd_anim_tf_pink_v5_block_reaction", "0ae81a7db5c0ff27b8cb8fc24f9e21d3", 1024, 512, 4, 2, 8),
                hitReaction = SheetDef(R.drawable.hd_anim_tf_pink_v5_hit_reaction, "hd_anim_tf_pink_v5_hit_reaction", "5af89dd3ddd8b543a4fda524aa2e972b", 1024, 512, 4, 2, 8),
                basicAttack = SheetDef(R.drawable.hd_anim_tf_pink_v5_basic_grid_attack, "hd_anim_tf_pink_v5_basic_grid_attack", "01f9c8e9868d8cd89e418bb8414201e5", 1024, 768, 4, 3, 12),
                weaponAttack = SheetDef(R.drawable.hd_anim_tf_pink_v5_weapon_attack, "hd_anim_tf_pink_v5_weapon_attack", "914b6b4dda3341909c8ecfd2aaeed1ce", 1024, 1024, 4, 4, 14),
                uniqueAbility = SheetDef(R.drawable.hd_anim_tf_pink_v5_unique_ability, "hd_anim_tf_pink_v5_unique_ability", "7f3d613f6a242e853d5ea18651cf28ea", 1024, 1024, 4, 4, 16),
                ultimateAbility = SheetDef(R.drawable.hd_anim_tf_pink_v5_ultimate_ability, "hd_anim_tf_pink_v5_ultimate_ability", "a83484b6dded3c4558e7e1086cc145fe", 1024, 1536, 4, 6, 22),
                comboSequence = SheetDef(R.drawable.hd_anim_tf_pink_v5_combo_sequence, "hd_anim_tf_pink_v5_combo_sequence", "26daed078694124737bee5383da4878b", 1024, 1024, 4, 4, 14),
                victory = SheetDef(R.drawable.hd_anim_tf_pink_v5_victory, "hd_anim_tf_pink_v5_victory", "1e8c48b901f73dc238a815bef815d03a", 1024, 768, 4, 3, 12),
                defeat = SheetDef(R.drawable.hd_anim_tf_pink_v5_defeat, "hd_anim_tf_pink_v5_defeat", "3f52bfc26a4576259ef27b04fe1803d3", 1024, 768, 4, 3, 10),
                isBlasterLayout = true,
                isVehicleLayout = false,
            ),
        )
    }

    val timeForcePinkVectorCyclePackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "suit_time_force_pink_vector_cycle",
            entityClass = HdEntityClass.RANGER,
            variantId = "vector_cycle",
            displayName = "Jen Scotts — Vector Cycle Mode",
            pivot = HdPivotPoint(0.50f, 236f / 256f, 236f / 256f, 1.00f),
            defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
            defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/time_force_pink_vector_cycle",
            sequences = buildStandardSequences(
                weaponLabel = "Vector Cycle Twin Laser Strafe",
                uniqueLabel = "Vector Turbo Ram",
                ultimateLabel = "Millennium Vector Overdrive",
                comboLabel = "Vector Cycle Apex Drift",
                victoryLabel = "Vector Cycle Victory Burnout",
                standardIdle = SheetDef(R.drawable.hd_anim_tf_pink_cycle_standard_idle, "hd_anim_tf_pink_cycle_standard_idle", "7dd2ec4a0b94c3305d7aaa340f6623b7", 1024, 512, 4, 2, 8),
                battleIdle = SheetDef(R.drawable.hd_anim_tf_pink_cycle_battle_idle, "hd_anim_tf_pink_cycle_battle_idle", "af578f08e2c724b0ee7c20e9e8428d28", 1024, 512, 4, 2, 8),
                blockReaction = SheetDef(R.drawable.hd_anim_tf_pink_cycle_block_reaction, "hd_anim_tf_pink_cycle_block_reaction", "9b17261482fe04dbc1bebe56d6bdbff8", 1024, 512, 4, 2, 8),
                hitReaction = SheetDef(R.drawable.hd_anim_tf_pink_cycle_hit_reaction, "hd_anim_tf_pink_cycle_hit_reaction", "77300e39de28f7bf2835ecedfcc69203", 1024, 512, 4, 2, 8),
                basicAttack = SheetDef(R.drawable.hd_anim_tf_pink_cycle_basic_grid_attack, "hd_anim_tf_pink_cycle_basic_grid_attack", "5d2c75fcbc8be1c5ed54abe1dd5febf5", 1024, 768, 4, 3, 12),
                weaponAttack = SheetDef(R.drawable.hd_anim_tf_pink_cycle_weapon_attack, "hd_anim_tf_pink_cycle_weapon_attack", "fffb02b9951b3643749b31fa5b351463", 1024, 1024, 4, 4, 14),
                uniqueAbility = SheetDef(R.drawable.hd_anim_tf_pink_cycle_unique_ability, "hd_anim_tf_pink_cycle_unique_ability", "815215748298729326834ce161ac0bd2", 1024, 1024, 4, 4, 16),
                ultimateAbility = SheetDef(R.drawable.hd_anim_tf_pink_cycle_ultimate_ability, "hd_anim_tf_pink_cycle_ultimate_ability", "79847c0ac7a37826e2aaca4f647d8849", 1024, 1536, 4, 6, 22),
                comboSequence = SheetDef(R.drawable.hd_anim_tf_pink_cycle_combo_sequence, "hd_anim_tf_pink_cycle_combo_sequence", "7e27ac3f3c01654f3c15142cf17f2947", 1024, 1024, 4, 4, 14),
                victory = SheetDef(R.drawable.hd_anim_tf_pink_cycle_victory, "hd_anim_tf_pink_cycle_victory", "c9053190fc8ca24df6c42d4997c47ea8", 1024, 768, 4, 3, 12),
                defeat = SheetDef(R.drawable.hd_anim_tf_pink_cycle_defeat, "hd_anim_tf_pink_cycle_defeat", "7ec553ed1ab8def1436c99fa366a8b8a", 1024, 768, 4, 3, 10),
                isBlasterLayout = true,
                isVehicleLayout = true,
            ),
        )
    }

    private data class SheetDef(
        val drawableRes: Int,
        val resourceName: String,
        val md5Hash: String,
        val widthPx: Int,
        val heightPx: Int,
        val cols: Int,
        val rows: Int,
        val frameCount: Int,
    ) {
        fun toAtlas(): HdAtlasSheetMeta = HdAtlasSheetMeta(
            drawableRes = drawableRes,
            resourceName = resourceName,
            md5Hash = md5Hash,
            atlasWidthPx = widthPx,
            atlasHeightPx = heightPx,
            columns = cols,
            rows = rows,
            frameCount = frameCount,
        )
    }

    private fun buildStandardSequences(
        weaponLabel: String,
        uniqueLabel: String,
        ultimateLabel: String,
        comboLabel: String,
        victoryLabel: String,
        standardIdle: SheetDef,
        battleIdle: SheetDef,
        blockReaction: SheetDef,
        hitReaction: SheetDef,
        basicAttack: SheetDef,
        weaponAttack: SheetDef,
        uniqueAbility: SheetDef,
        ultimateAbility: SheetDef,
        comboSequence: SheetDef,
        victory: SheetDef,
        defeat: SheetDef,
        isBlasterLayout: Boolean,
        isVehicleLayout: Boolean,
    ): Map<String, HdAnimSequenceMeta> {
        val tipX = when {
            isVehicleLayout -> 0.84f
            isBlasterLayout -> 0.82f
            else -> 0.78f
        }
        val tipY = when {
            isVehicleLayout -> 0.56f
            isBlasterLayout -> 0.45f
            else -> 0.46f
        }

        return linkedMapOf(
            HdRangerAnimState.STANDARD_IDLE.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
                displayName = "Standard Idle",
                atlas = standardIdle.toAtlas(),
                nominalFps = 12.0f,
                looping = true,
                frames = List(standardIdle.frameCount) { idx ->
                    HdAnimFrameMeta(idx, 82, HdVfxCueType.NONE, tipX * 0.85f, tipY, 0.0f, false)
                },
            ),
            HdRangerAnimState.BATTLE_IDLE.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                displayName = "Battle-Ready Idle",
                atlas = battleIdle.toAtlas(),
                nominalFps = 14.0f,
                looping = true,
                frames = List(battleIdle.frameCount) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx % 4 == 0) 76 else 68,
                        vfxCue = if (idx == 3 || idx == 7) HdVfxCueType.RANGER_GRID_SPARK else HdVfxCueType.NONE,
                        vfxAnchorX = tipX * 0.88f,
                        vfxAnchorY = tipY,
                        vfxIntensity = if (idx == 3 || idx == 7) 0.40f else 0.0f,
                        isImpactFrame = false,
                    )
                },
            ),
            HdRangerAnimState.BLOCK_REACTION.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.BLOCK_REACTION.stateKey,
                displayName = "Chrono Shield Guard",
                atlas = blockReaction.toAtlas(),
                nominalFps = 18.0f,
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                frames = List(blockReaction.frameCount) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = 56,
                        vfxCue = if (idx in 1..6) HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK else HdVfxCueType.NONE,
                        vfxAnchorX = 0.68f,
                        vfxAnchorY = 0.48f,
                        vfxIntensity = if (idx in 2..4) 0.92f else if (idx in 1..6) 0.56f else 0f,
                        isImpactFrame = idx == 2 || idx == 3,
                    )
                },
            ),
            HdRangerAnimState.HIT_REACTION.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.HIT_REACTION.stateKey,
                displayName = "Hit Reaction",
                atlas = hitReaction.toAtlas(),
                nominalFps = 18.0f,
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                frames = List(hitReaction.frameCount) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = 56,
                        vfxCue = if (idx in 0..2) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE,
                        vfxAnchorX = 0.46f,
                        vfxAnchorY = 0.48f,
                        vfxIntensity = if (idx <= 1) 0.90f else if (idx == 2) 0.50f else 0f,
                        isImpactFrame = idx == 0 || idx == 1,
                    )
                },
            ),
            HdRangerAnimState.BASIC_GRID_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.BASIC_GRID_ATTACK.stateKey,
                displayName = if (isVehicleLayout) "Vector Tire Surge" else "Chrono Grid Strike",
                atlas = basicAttack.toAtlas(),
                nominalFps = 20.0f,
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                frames = List(basicAttack.frameCount) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx in 4..7) 44 else 52,
                        vfxCue = when (idx) {
                            3, 4 -> HdVfxCueType.RANGER_GRID_SPARK
                            5, 6, 7 -> HdVfxCueType.RANGER_IMPACT_FLASH
                            else -> HdVfxCueType.NONE
                        },
                        vfxAnchorX = tipX,
                        vfxAnchorY = tipY,
                        vfxIntensity = when (idx) {
                            5, 6 -> 0.95f
                            4, 7 -> 0.65f
                            3 -> 0.42f
                            else -> 0f
                        },
                        isImpactFrame = idx == 5 || idx == 6,
                    )
                },
            ),
            HdRangerAnimState.WEAPON_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.WEAPON_ATTACK.stateKey,
                displayName = weaponLabel,
                atlas = weaponAttack.toAtlas(),
                nominalFps = 20.0f,
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                frames = List(weaponAttack.frameCount) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx in 5..9) 42 else 50,
                        vfxCue = when {
                            idx in 4..10 -> HdVfxCueType.RANGER_WEAPON_SLASH
                            idx in 2..3 -> HdVfxCueType.RANGER_GRID_SPARK
                            else -> HdVfxCueType.NONE
                        },
                        vfxAnchorX = (tipX + 0.06f).coerceAtMost(0.94f),
                        vfxAnchorY = tipY,
                        vfxIntensity = when {
                            idx in 6..8 -> 1.00f
                            idx in 4..10 -> 0.72f
                            idx in 2..3 -> 0.45f
                            else -> 0f
                        },
                        isImpactFrame = idx == 6 || idx == 7,
                    )
                },
            ),
            HdRangerAnimState.UNIQUE_ABILITY.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.UNIQUE_ABILITY.stateKey,
                displayName = uniqueLabel,
                atlas = uniqueAbility.toAtlas(),
                nominalFps = 20.0f,
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                frames = List(uniqueAbility.frameCount) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx in 6..11) 44 else 52,
                        vfxCue = when {
                            idx in 2..5 -> HdVfxCueType.RANGER_GRID_SPARK
                            idx in 6..12 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                            else -> HdVfxCueType.NONE
                        },
                        vfxAnchorX = (tipX + 0.06f).coerceAtMost(0.95f),
                        vfxAnchorY = tipY,
                        vfxIntensity = when {
                            idx in 7..10 -> 1.00f
                            idx in 5..12 -> 0.74f
                            idx in 2..4 -> 0.46f
                            else -> 0f
                        },
                        isImpactFrame = idx == 8 || idx == 9,
                    )
                },
            ),
            HdRangerAnimState.ULTIMATE_ABILITY.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.ULTIMATE_ABILITY.stateKey,
                displayName = ultimateLabel,
                atlas = ultimateAbility.toAtlas(),
                nominalFps = 22.0f,
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                frames = List(ultimateAbility.frameCount) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx in 9..16) 40 else 48,
                        vfxCue = when {
                            idx in 2..7 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                            idx in 8..16 -> HdVfxCueType.RANGER_WEAPON_SLASH
                            idx in 17..19 -> HdVfxCueType.RANGER_IMPACT_FLASH
                            else -> HdVfxCueType.NONE
                        },
                        vfxAnchorX = (tipX + 0.08f).coerceAtMost(0.96f),
                        vfxAnchorY = tipY,
                        vfxIntensity = when {
                            idx in 10..15 -> 1.00f
                            idx in 6..18 -> 0.80f
                            idx in 2..5 -> 0.52f
                            else -> 0f
                        },
                        isImpactFrame = idx == 11 || idx == 12 || idx == 14,
                    )
                },
            ),
            HdRangerAnimState.COMBO_SEQUENCE.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.COMBO_SEQUENCE.stateKey,
                displayName = comboLabel,
                atlas = comboSequence.toAtlas(),
                nominalFps = 20.0f,
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                frames = List(comboSequence.frameCount) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx in 4..10) 42 else 50,
                        vfxCue = when {
                            idx in 3..6 -> HdVfxCueType.RANGER_WEAPON_SLASH
                            idx in 7..11 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                            else -> HdVfxCueType.NONE
                        },
                        vfxAnchorX = (tipX + 0.06f).coerceAtMost(0.95f),
                        vfxAnchorY = tipY,
                        vfxIntensity = when {
                            idx in 4..5 || idx in 9..10 -> 1.00f
                            idx in 3..11 -> 0.72f
                            else -> 0f
                        },
                        isImpactFrame = idx == 4 || idx == 9 || idx == 10,
                    )
                },
            ),
            HdRangerAnimState.VICTORY.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.VICTORY.stateKey,
                displayName = victoryLabel,
                atlas = victory.toAtlas(),
                nominalFps = 16.0f,
                looping = true,
                frames = List(victory.frameCount) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = 62,
                        vfxCue = if (idx in 5..9) HdVfxCueType.RANGER_VICTORY_SHINE else HdVfxCueType.NONE,
                        vfxAnchorX = 0.52f,
                        vfxAnchorY = 0.34f,
                        vfxIntensity = if (idx in 6..8) 0.88f else if (idx in 5..9) 0.56f else 0f,
                        isImpactFrame = false,
                    )
                },
            ),
            HdRangerAnimState.DEFEAT.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.DEFEAT.stateKey,
                displayName = "Defeat",
                atlas = defeat.toAtlas(),
                nominalFps = 14.0f,
                looping = false,
                holdLastFrame = true,
                frames = List(defeat.frameCount) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = 70,
                        vfxCue = if (idx in 0..1) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE,
                        vfxAnchorX = 0.48f,
                        vfxAnchorY = 0.56f,
                        vfxIntensity = if (idx == 0) 0.82f else if (idx == 1) 0.48f else 0f,
                        isImpactFrame = idx == 0,
                    )
                },
            ),
            HdRangerAnimState.MODE_TRANSFORM.stateKey to timeForcePinkModeTransformSequence,
        )
    }
}
