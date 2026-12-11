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
                md5Hash = "abf527f5a964901351d8f9d34e70754f",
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
                standardIdle = SheetDef(R.drawable.hd_anim_tf_pink_standard_idle, "hd_anim_tf_pink_standard_idle", "1b70aa673dc31681af9fc179051b6cb7", 1024, 512, 4, 2, 8),
                battleIdle = SheetDef(R.drawable.hd_anim_tf_pink_battle_idle, "hd_anim_tf_pink_battle_idle", "b024690ca6e6f09bdc02ff2ec4394b8c", 1024, 512, 4, 2, 8),
                blockReaction = SheetDef(R.drawable.hd_anim_tf_pink_block_reaction, "hd_anim_tf_pink_block_reaction", "b044b27ee0efe60cb9c292a681a36ea3", 1024, 512, 4, 2, 8),
                hitReaction = SheetDef(R.drawable.hd_anim_tf_pink_hit_reaction, "hd_anim_tf_pink_hit_reaction", "7fb8fb6d7da7f59b1564eabafb690922", 1024, 512, 4, 2, 8),
                basicAttack = SheetDef(R.drawable.hd_anim_tf_pink_basic_grid_attack, "hd_anim_tf_pink_basic_grid_attack", "c26b24d6ecfa0ee742d33ac5a2b2c39c", 1024, 768, 4, 3, 12),
                weaponAttack = SheetDef(R.drawable.hd_anim_tf_pink_weapon_attack, "hd_anim_tf_pink_weapon_attack", "2df30626dc2423dd4d3871982e6f39eb", 1024, 1024, 4, 4, 14),
                uniqueAbility = SheetDef(R.drawable.hd_anim_tf_pink_unique_ability, "hd_anim_tf_pink_unique_ability", "a608330aedd7424ef0a899f4693a1dd6", 1024, 1024, 4, 4, 16),
                ultimateAbility = SheetDef(R.drawable.hd_anim_tf_pink_ultimate_ability, "hd_anim_tf_pink_ultimate_ability", "ff58400d00acc7f6f836dd7e455590b8", 1024, 1536, 4, 6, 22),
                comboSequence = SheetDef(R.drawable.hd_anim_tf_pink_combo_sequence, "hd_anim_tf_pink_combo_sequence", "8bce731fc64b1b439520db5a9cc4e4ec", 1024, 1024, 4, 4, 14),
                victory = SheetDef(R.drawable.hd_anim_tf_pink_victory, "hd_anim_tf_pink_victory", "e2784952b7c8fe02f7b0e8f59f35d7c9", 1024, 768, 4, 3, 12),
                defeat = SheetDef(R.drawable.hd_anim_tf_pink_defeat, "hd_anim_tf_pink_defeat", "b8a8d91c7c77bd61d454d43dc655c99a", 1024, 768, 4, 3, 10),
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
                standardIdle = SheetDef(R.drawable.hd_anim_tf_pink_v5_standard_idle, "hd_anim_tf_pink_v5_standard_idle", "c7fb2c952826b3e1046c56575daba763", 1024, 512, 4, 2, 8),
                battleIdle = SheetDef(R.drawable.hd_anim_tf_pink_v5_battle_idle, "hd_anim_tf_pink_v5_battle_idle", "a859c7741ab3bde4ba2ab831e2887926", 1024, 512, 4, 2, 8),
                blockReaction = SheetDef(R.drawable.hd_anim_tf_pink_v5_block_reaction, "hd_anim_tf_pink_v5_block_reaction", "ccd34be83061ac42d524ae36b1969846", 1024, 512, 4, 2, 8),
                hitReaction = SheetDef(R.drawable.hd_anim_tf_pink_v5_hit_reaction, "hd_anim_tf_pink_v5_hit_reaction", "9370dd403fe689e030dc76cd4876a138", 1024, 512, 4, 2, 8),
                basicAttack = SheetDef(R.drawable.hd_anim_tf_pink_v5_basic_grid_attack, "hd_anim_tf_pink_v5_basic_grid_attack", "920ec72997f28a0caca0cb1adddd9000", 1024, 768, 4, 3, 12),
                weaponAttack = SheetDef(R.drawable.hd_anim_tf_pink_v5_weapon_attack, "hd_anim_tf_pink_v5_weapon_attack", "715880ad41e512add8b71e3e4de056a6", 1024, 1024, 4, 4, 14),
                uniqueAbility = SheetDef(R.drawable.hd_anim_tf_pink_v5_unique_ability, "hd_anim_tf_pink_v5_unique_ability", "1aff0a3efa005ae213bb62a56e74166d", 1024, 1024, 4, 4, 16),
                ultimateAbility = SheetDef(R.drawable.hd_anim_tf_pink_v5_ultimate_ability, "hd_anim_tf_pink_v5_ultimate_ability", "3e941a5e53feefe3fb29ae78f873f2ca", 1024, 1536, 4, 6, 22),
                comboSequence = SheetDef(R.drawable.hd_anim_tf_pink_v5_combo_sequence, "hd_anim_tf_pink_v5_combo_sequence", "ddb6ee9e41db2e263929fb83ee00a220", 1024, 1024, 4, 4, 14),
                victory = SheetDef(R.drawable.hd_anim_tf_pink_v5_victory, "hd_anim_tf_pink_v5_victory", "075cd573405e6a27b2054cb4890e19d0", 1024, 768, 4, 3, 12),
                defeat = SheetDef(R.drawable.hd_anim_tf_pink_v5_defeat, "hd_anim_tf_pink_v5_defeat", "dc481c26062c4019b785215cc5d897dd", 1024, 768, 4, 3, 10),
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
                standardIdle = SheetDef(R.drawable.hd_anim_tf_pink_cycle_standard_idle, "hd_anim_tf_pink_cycle_standard_idle", "7f4ed33c5bfdaea7194c5c27c550ea18", 1024, 512, 4, 2, 8),
                battleIdle = SheetDef(R.drawable.hd_anim_tf_pink_cycle_battle_idle, "hd_anim_tf_pink_cycle_battle_idle", "2b63cee19ab4998ed9dcefb4184a6a77", 1024, 512, 4, 2, 8),
                blockReaction = SheetDef(R.drawable.hd_anim_tf_pink_cycle_block_reaction, "hd_anim_tf_pink_cycle_block_reaction", "709f8139fcdedfcbf964a3e4615c54aa", 1024, 512, 4, 2, 8),
                hitReaction = SheetDef(R.drawable.hd_anim_tf_pink_cycle_hit_reaction, "hd_anim_tf_pink_cycle_hit_reaction", "4a35ecf5430e94785058c22fda78198c", 1024, 512, 4, 2, 8),
                basicAttack = SheetDef(R.drawable.hd_anim_tf_pink_cycle_basic_grid_attack, "hd_anim_tf_pink_cycle_basic_grid_attack", "304d3883540c106e1ba3babf1dba41aa", 1024, 768, 4, 3, 12),
                weaponAttack = SheetDef(R.drawable.hd_anim_tf_pink_cycle_weapon_attack, "hd_anim_tf_pink_cycle_weapon_attack", "9ce9d4c360b9800a6d3802df31874594", 1024, 1024, 4, 4, 14),
                uniqueAbility = SheetDef(R.drawable.hd_anim_tf_pink_cycle_unique_ability, "hd_anim_tf_pink_cycle_unique_ability", "ec86c22209f3aa9a3484f3c9563c3dc5", 1024, 1024, 4, 4, 16),
                ultimateAbility = SheetDef(R.drawable.hd_anim_tf_pink_cycle_ultimate_ability, "hd_anim_tf_pink_cycle_ultimate_ability", "ad86d426377b7ba5097351977b51acc8", 1024, 1536, 4, 6, 22),
                comboSequence = SheetDef(R.drawable.hd_anim_tf_pink_cycle_combo_sequence, "hd_anim_tf_pink_cycle_combo_sequence", "184d23786b98b209b294e47e996c7e22", 1024, 1024, 4, 4, 14),
                victory = SheetDef(R.drawable.hd_anim_tf_pink_cycle_victory, "hd_anim_tf_pink_cycle_victory", "3f0ca78d99190162ffd663780c6732c4", 1024, 768, 4, 3, 12),
                defeat = SheetDef(R.drawable.hd_anim_tf_pink_cycle_defeat, "hd_anim_tf_pink_cycle_defeat", "df747cf4a4487ef8a9ca5fdfd5334729", 1024, 768, 4, 3, 10),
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
