package com.example.ui.hd2d.anim

import com.example.R
import com.example.ui.hd2d.anim.HdUniversalRangerSheetBuilder.SheetRef

internal object HdAlternateSuitSpritePackages {

    val suitMmprNinjorClassicShinobiPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_mmpr_ninjor_classic_shinobi",
            variantId = "suit_mmpr_ninjor_classic_shinobi",
            displayName = "Ninjor — Azure Temple Shinobi",
            primaryCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_classic_shinobi_standard_idle, "hd_anim_suit_mmpr_ninjor_classic_shinobi_standard_idle", "3781ca848c95ed9e8e5e4597c47283a8", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_classic_shinobi_battle_idle, "hd_anim_suit_mmpr_ninjor_classic_shinobi_battle_idle", "a5230015dda5ea4d603119e42a8adf7c", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_classic_shinobi_basic_grid_attack, "hd_anim_suit_mmpr_ninjor_classic_shinobi_basic_grid_attack", "544faaa60357aa47f5a4d392cdd55708", "Azure Temple Palm"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_classic_shinobi_weapon_attack, "hd_anim_suit_mmpr_ninjor_classic_shinobi_weapon_attack", "b0a8f795bbf52bd559a4c5564b880f0f", "Shinobi Katana Gale Cut"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_classic_shinobi_unique_ability, "hd_anim_suit_mmpr_ninjor_classic_shinobi_unique_ability", "90f1b00ca7a860c3f087e30186937224", "Sacred Smoke Veil"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_classic_shinobi_ultimate_ability, "hd_anim_suit_mmpr_ninjor_classic_shinobi_ultimate_ability", "1f001bd5efc6f90f296b9511b0d6affa", "Azure Temple Dragon-Wind Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_classic_shinobi_hit_reaction, "hd_anim_suit_mmpr_ninjor_classic_shinobi_hit_reaction", "403e2be8a36495565426f53c2bbfa876", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_classic_shinobi_block_reaction, "hd_anim_suit_mmpr_ninjor_classic_shinobi_block_reaction", "753c20f7ee13199497f7a84bbb0b9bf6", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_classic_shinobi_combo_sequence, "hd_anim_suit_mmpr_ninjor_classic_shinobi_combo_sequence", "2632426e196051ef134bd29777b1128f", "Azure Shinobi Whirlwind Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_classic_shinobi_victory, "hd_anim_suit_mmpr_ninjor_classic_shinobi_victory", "ade4f47fd3d099c44f23993d198ed927", "Azure Temple Shinobi Bow"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_classic_shinobi_defeat, "hd_anim_suit_mmpr_ninjor_classic_shinobi_defeat", "3cdc7f7f8b0001a09dba2d71e5fef810", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_classic_shinobi_entrance, "hd_anim_suit_mmpr_ninjor_classic_shinobi_entrance", "3c446e0a41de1ac759f9e473571b96e4", "Azure Smoke Scroll Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_classic_shinobi_roll_call, "hd_anim_suit_mmpr_ninjor_classic_shinobi_roll_call", "28797d79a0a81c7dd3e5a28fb34cb82c", "Azure Temple Shinobi! Roll Call"),
            ),
        )
    }

    val suitMmprNinjorBattlePackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_mmpr_ninjor_battle",
            variantId = "suit_mmpr_ninjor_battle",
            displayName = "Ninjor — Crimson Battle Mode",
            primaryCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_battle_standard_idle, "hd_anim_suit_mmpr_ninjor_battle_standard_idle", "5770f211bea4ee33a2d472dde6877c4b", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_battle_battle_idle, "hd_anim_suit_mmpr_ninjor_battle_battle_idle", "cb55c6f4907a31b8383e1389728bceac", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_battle_basic_grid_attack, "hd_anim_suit_mmpr_ninjor_battle_basic_grid_attack", "6ac7a40fc77dcd5e0839d577e6ec6fca", "Battle Mode Heavy Slash"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_battle_weapon_attack, "hd_anim_suit_mmpr_ninjor_battle_weapon_attack", "9ddc80be665a6a49bd1d4fe3b23763dd", "Crimson Shogun Blade Cleave"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_battle_unique_ability, "hd_anim_suit_mmpr_ninjor_battle_unique_ability", "7e7b09fc2c3a3a81b4f65a401e423f40", "Temple Battle Roar"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_battle_ultimate_ability, "hd_anim_suit_mmpr_ninjor_battle_ultimate_ability", "370195783c89edee967ac6f09b662836", "Crimson Battle Mode Nova Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_battle_hit_reaction, "hd_anim_suit_mmpr_ninjor_battle_hit_reaction", "9dc382e645c246819e72e614ab409733", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_battle_block_reaction, "hd_anim_suit_mmpr_ninjor_battle_block_reaction", "45c1fbf88584748c504b8ef8433641c8", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_battle_combo_sequence, "hd_anim_suit_mmpr_ninjor_battle_combo_sequence", "35bc0c227532e9c85e0a4c0e24ee0143", "Battle Mode Titan Cleave Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_battle_victory, "hd_anim_suit_mmpr_ninjor_battle_victory", "a663731870fbb82f0506816247e3cc4c", "Ninjor Battle Mode Victory Crest"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_battle_defeat, "hd_anim_suit_mmpr_ninjor_battle_defeat", "32d250029f7f8c9c4ddbe86339800c83", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_battle_entrance, "hd_anim_suit_mmpr_ninjor_battle_entrance", "61242513980383bb216ef3d31812ad28", "Crimson Shogun Crash Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_mmpr_ninjor_battle_roll_call, "hd_anim_suit_mmpr_ninjor_battle_roll_call", "1a61b8fcdf517b7bb7c05f2c5492be38", "Ninjor Battle Mode! Roll Call"),
            ),
        )
    }

    val suitDinoRedSuperPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_dino_red_super",
            variantId = "suit_dino_red_super",
            displayName = "Conner McKnight — Super Dino Red",
            primaryCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_dino_red_super_standard_idle, "hd_anim_suit_dino_red_super_standard_idle", "6581080ca2f823598936537269bae41e", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_dino_red_super_battle_idle, "hd_anim_suit_dino_red_super_battle_idle", "6290ccbbee735764081211c4c2318b2a", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_dino_red_super_basic_grid_attack, "hd_anim_suit_dino_red_super_basic_grid_attack", "749b78113d854554c6c848dbc972a1ba", "Super Dino Spike Blitz"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_dino_red_super_weapon_attack, "hd_anim_suit_dino_red_super_weapon_attack", "9dcca700c486873843fcba6d6b4d6f14", "Tyranno Staff Inferno Thrust"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_dino_red_super_unique_ability, "hd_anim_suit_dino_red_super_unique_ability", "e1ccd0bb0be2a9f53e942b442f358058", "Super Dino Pyro Roar"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_dino_red_super_ultimate_ability, "hd_anim_suit_dino_red_super_ultimate_ability", "8b7e465cfd7fc0999551b0f323a7af17", "Super Dino Tyranno Cataclysm"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_dino_red_super_hit_reaction, "hd_anim_suit_dino_red_super_hit_reaction", "00f93bb9494bd0df5c07e0e9b23a1809", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_dino_red_super_block_reaction, "hd_anim_suit_dino_red_super_block_reaction", "8d7c7b3d1bc1f2d9f2afd837453e7434", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_dino_red_super_combo_sequence, "hd_anim_suit_dino_red_super_combo_sequence", "caab739c2576117af404bd0770a8f018", "Super Dino Red Hyper-Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_dino_red_super_victory, "hd_anim_suit_dino_red_super_victory", "7dc8295f13f3009c352157699f72457e", "Super Dino Red Apex Pose"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_dino_red_super_defeat, "hd_anim_suit_dino_red_super_defeat", "d043fa4b475beeb7e4e83fc24756cfa1", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_dino_red_super_entrance, "hd_anim_suit_dino_red_super_entrance", "b4287d2b263ec321a116ac1c2fd2b4fb", "Super Dino Blaze Dash Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_dino_red_super_roll_call, "hd_anim_suit_dino_red_super_roll_call", "4c11ee6303f6639f6603123bf74d49a2", "Super Dino Mode! Red Ranger Roll Call"),
            ),
        )
    }

    val suitDinoBlackSuperPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_dino_black_super",
            variantId = "suit_dino_black_super",
            displayName = "Dr. Tommy Oliver — Super Dino Black",
            primaryCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            weaponCue = HdVfxCueType.RANGER_PYRO_FLARE,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_dino_black_super_standard_idle, "hd_anim_suit_dino_black_super_standard_idle", "5fd07829b0d6940ab4ae89a52fd95a5e", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_dino_black_super_battle_idle, "hd_anim_suit_dino_black_super_battle_idle", "09d9322eec19e0c125d6015ed646a692", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_dino_black_super_basic_grid_attack, "hd_anim_suit_dino_black_super_basic_grid_attack", "69d04585c45c75806527ccbc01eb6189", "Super Brachio Spike Impact"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_dino_black_super_weapon_attack, "hd_anim_suit_dino_black_super_weapon_attack", "9e1f7e425f865627aebea219186940bc", "Brachio Staff Cataclysm Wave"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_dino_black_super_unique_ability, "hd_anim_suit_dino_black_super_unique_ability", "3a902fea5e45f60ecf0ebd7ebebc5c60", "Super Dino Quake Aura"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_dino_black_super_ultimate_ability, "hd_anim_suit_dino_black_super_ultimate_ability", "891388801e9330768ae6c2aa831e1205", "Super Brachio Tectonic Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_dino_black_super_hit_reaction, "hd_anim_suit_dino_black_super_hit_reaction", "76a91a1fa9c820ff7db61a87ff61d56b", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_dino_black_super_block_reaction, "hd_anim_suit_dino_black_super_block_reaction", "533a247fdd378fbf31f58c4ae1d12e6e", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_dino_black_super_combo_sequence, "hd_anim_suit_dino_black_super_combo_sequence", "39fc726925acdaef9646c8d708053d66", "Super Dino Black Titan Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_dino_black_super_victory, "hd_anim_suit_dino_black_super_victory", "fdd1b407080fa3e3d66f08db78a256c5", "Super Dino Black Sovereign Pose"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_dino_black_super_defeat, "hd_anim_suit_dino_black_super_defeat", "8cd9d10f715283e3083dad24a99b4ce2", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_dino_black_super_entrance, "hd_anim_suit_dino_black_super_entrance", "5ae4eec441c9bae17eeb8725ecf265fd", "Super Brachio Crater Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_dino_black_super_roll_call, "hd_anim_suit_dino_black_super_roll_call", "19a57dbcdc40d7af529a2d5b3a691895", "Super Dino Mode! Black Ranger Roll Call"),
            ),
        )
    }

    val suitDinoYellowSuperPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_dino_yellow_super",
            variantId = "suit_dino_yellow_super",
            displayName = "Kira Ford — Super Dino Yellow",
            primaryCue = HdVfxCueType.RANGER_SONIC_RING,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_dino_yellow_super_standard_idle, "hd_anim_suit_dino_yellow_super_standard_idle", "e3e4e7da68d3786b7e6d586dedfc0553", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_dino_yellow_super_battle_idle, "hd_anim_suit_dino_yellow_super_battle_idle", "857a699f75b7d66d7ada89302384a499", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_dino_yellow_super_basic_grid_attack, "hd_anim_suit_dino_yellow_super_basic_grid_attack", "fdc3d281748bb4c21cd666a876bf20f5", "Super Ptera Sonic Dive"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_dino_yellow_super_weapon_attack, "hd_anim_suit_dino_yellow_super_weapon_attack", "44747cfd8c8d45914db8cbe049b349eb", "Ptera Grips Super-Cross"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_dino_yellow_super_unique_ability, "hd_anim_suit_dino_yellow_super_unique_ability", "f2f3ed297ab26ada91d2dc5194df473e", "Super Dino Resonance Scream"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_dino_yellow_super_ultimate_ability, "hd_anim_suit_dino_yellow_super_ultimate_ability", "0549aafa7d5214c03ce1aca364965fe6", "Super Ptera Hyper-Sonic Finale"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_dino_yellow_super_hit_reaction, "hd_anim_suit_dino_yellow_super_hit_reaction", "0a51a88091bab57e12bd2af3e5365f3a", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_dino_yellow_super_block_reaction, "hd_anim_suit_dino_yellow_super_block_reaction", "1bb23f73d79d2af6d076f7e3e011e8b4", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_dino_yellow_super_combo_sequence, "hd_anim_suit_dino_yellow_super_combo_sequence", "b873cf115ec2675e303cdf3c4db6a3c7", "Super Dino Yellow Gale Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_dino_yellow_super_victory, "hd_anim_suit_dino_yellow_super_victory", "ca41776aceafc1be1ce6638310ae07fc", "Super Dino Yellow Wing Crest"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_dino_yellow_super_defeat, "hd_anim_suit_dino_yellow_super_defeat", "587f881af5bc35d518e49374514aa5e0", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_dino_yellow_super_entrance, "hd_anim_suit_dino_yellow_super_entrance", "55041fcef7d69d998ad9bced0589fbb9", "Super Ptera Swoop Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_dino_yellow_super_roll_call, "hd_anim_suit_dino_yellow_super_roll_call", "15ae2714478e8b41b23a800ca93f1808", "Super Dino Mode! Yellow Ranger Roll Call"),
            ),
        )
    }

    val suitDinoWhiteSuperPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_dino_white_super",
            variantId = "suit_dino_white_super",
            displayName = "Trent Fernandez — Super Dino White",
            primaryCue = HdVfxCueType.RANGER_LASER_BOLT,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_dino_white_super_standard_idle, "hd_anim_suit_dino_white_super_standard_idle", "fd6085ef344e84b58d167769d0ca0445", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_dino_white_super_battle_idle, "hd_anim_suit_dino_white_super_battle_idle", "fc07195c2a4f76e6acd1bc6e286a1676", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_dino_white_super_basic_grid_attack, "hd_anim_suit_dino_white_super_basic_grid_attack", "bea0608009a26d7016602c00fd6c5a9b", "Super Drago Phantom Strike"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_dino_white_super_weapon_attack, "hd_anim_suit_dino_white_super_weapon_attack", "5d7fa21d6abcac9d55009f3ebfe075e1", "Drago Sword Super-Laser Cut"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_dino_white_super_unique_ability, "hd_anim_suit_dino_white_super_unique_ability", "0fabfb7368116f36a22a2a13543f24e3", "Super Dino Drago Barrage"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_dino_white_super_ultimate_ability, "hd_anim_suit_dino_white_super_ultimate_ability", "a29e9cd8eb13362116622edd28cd510f", "Super Drago Eclipse Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_dino_white_super_hit_reaction, "hd_anim_suit_dino_white_super_hit_reaction", "13c1cca3176edc1df338a7e4509897a7", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_dino_white_super_block_reaction, "hd_anim_suit_dino_white_super_block_reaction", "5410597bcaec69ed59f25bd6d5a2d8ce", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_dino_white_super_combo_sequence, "hd_anim_suit_dino_white_super_combo_sequence", "a55851802b1b72a83d1fb8e05275c3e2", "Super Dino White Flash Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_dino_white_super_victory, "hd_anim_suit_dino_white_super_victory", "fa8a53c5023392fb9596407992047340", "Super Dino White Blade Crest"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_dino_white_super_defeat, "hd_anim_suit_dino_white_super_defeat", "85acf2a8393a0a6f02369f85013ea497", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_dino_white_super_entrance, "hd_anim_suit_dino_white_super_entrance", "9c280601f30ccd0662758d5a4ece41fd", "Super Drago Flash-Step Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_dino_white_super_roll_call, "hd_anim_suit_dino_white_super_roll_call", "cbdf0a7387b01fd0d2cffb50fbc5a2c1", "Super Dino Mode! White Ranger Roll Call"),
            ),
        )
    }

    val suitOverdriveBlueBattlizerPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_overdrive_blue_battlizer",
            variantId = "suit_overdrive_blue_battlizer",
            displayName = "Dax Lo — Sentinel Knight Battlizer",
            primaryCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_overdrive_blue_battlizer_standard_idle, "hd_anim_suit_overdrive_blue_battlizer_standard_idle", "f3552ecd85853af2736fe48fdeb9cdd6", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_overdrive_blue_battlizer_battle_idle, "hd_anim_suit_overdrive_blue_battlizer_battle_idle", "526be283b8b9b1dbb000a7d14ce54982", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_overdrive_blue_battlizer_basic_grid_attack, "hd_anim_suit_overdrive_blue_battlizer_basic_grid_attack", "b31d6d8938110a783ad717129bcf07fd", "Sentinel Armor Impact"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_overdrive_blue_battlizer_weapon_attack, "hd_anim_suit_overdrive_blue_battlizer_weapon_attack", "400620391b18d7b8a21d74f0460e6703", "Sentinel Sword Golden Cleave"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_overdrive_blue_battlizer_unique_ability, "hd_anim_suit_overdrive_blue_battlizer_unique_ability", "61ee9ddbe337631746b573ee3b2f44c1", "Corona Aurora Radiance"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_overdrive_blue_battlizer_ultimate_ability, "hd_anim_suit_overdrive_blue_battlizer_ultimate_ability", "49cc3ce108dee50534e671ee5a54e40c", "Sentinel Knight Judgment Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_overdrive_blue_battlizer_hit_reaction, "hd_anim_suit_overdrive_blue_battlizer_hit_reaction", "24d1bc251ac7a8763f861a1123f86bdf", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_overdrive_blue_battlizer_block_reaction, "hd_anim_suit_overdrive_blue_battlizer_block_reaction", "fbe3b5d1ccf79e81fc7502885a103ac5", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_overdrive_blue_battlizer_combo_sequence, "hd_anim_suit_overdrive_blue_battlizer_combo_sequence", "6a0009b2009d6b45773c6c56114eb25a", "Sentinel Battlizer Royal Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_overdrive_blue_battlizer_victory, "hd_anim_suit_overdrive_blue_battlizer_victory", "6afd35cac7b28cde74a1c590ee04b425", "Sentinel Knight Battlizer Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_overdrive_blue_battlizer_defeat, "hd_anim_suit_overdrive_blue_battlizer_defeat", "be60470a780605998a99dd57c1ad8183", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_overdrive_blue_battlizer_entrance, "hd_anim_suit_overdrive_blue_battlizer_entrance", "0772fbefb86ec5821a091b49d2416a6a", "Sentinel Golden Descent Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_overdrive_blue_battlizer_roll_call, "hd_anim_suit_overdrive_blue_battlizer_roll_call", "6b00f8bcb8ce2d61f1e960188e1cb99d", "Sentinel Knight Battlizer! Roll Call"),
            ),
        )
    }

    val suitPhantomInvisiblePackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_phantom_invisible",
            variantId = "suit_phantom_invisible",
            displayName = "Phantom Ranger — Optical Invisibility Cloak",
            primaryCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_phantom_invisible_standard_idle, "hd_anim_suit_phantom_invisible_standard_idle", "fa13f159777275e0dbc5be0c0253346e", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_phantom_invisible_battle_idle, "hd_anim_suit_phantom_invisible_battle_idle", "a670684e65b1caeeff608e3cdbf08d2e", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_phantom_invisible_basic_grid_attack, "hd_anim_suit_phantom_invisible_basic_grid_attack", "148e204c35211e23a3caa52a89b6f0ea", "Ghost-Phase Strike"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_phantom_invisible_weapon_attack, "hd_anim_suit_phantom_invisible_weapon_attack", "825d38fde7c694be71b679fbf807c568", "Cloaked Phantom Laser Shot"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_phantom_invisible_unique_ability, "hd_anim_suit_phantom_invisible_unique_ability", "8f840b29efe66572ba76c5ed3c5b1320", "Optical Refraction Surge"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_phantom_invisible_ultimate_ability, "hd_anim_suit_phantom_invisible_ultimate_ability", "3e7f40b854c89e4f48acbcd6f6bf5c03", "Invisible Ruby Ambush Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_phantom_invisible_hit_reaction, "hd_anim_suit_phantom_invisible_hit_reaction", "e7709a5c0ec269bbbc9c61184c95ef6b", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_phantom_invisible_block_reaction, "hd_anim_suit_phantom_invisible_block_reaction", "3065457d88ee41bbb0748a229e21bb28", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_phantom_invisible_combo_sequence, "hd_anim_suit_phantom_invisible_combo_sequence", "d97dd13ea2ab50191089511d044c7501", "Optical Phase-Strike Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_phantom_invisible_victory, "hd_anim_suit_phantom_invisible_victory", "50564093350ccb8ef593de9ee78641be", "Phantom Cloak Stealth Crest"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_phantom_invisible_defeat, "hd_anim_suit_phantom_invisible_defeat", "140db0819fcaffe2596a86f08adc550b", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_phantom_invisible_entrance, "hd_anim_suit_phantom_invisible_entrance", "2b2cf624a73bf068aaf78cf8419a8967", "Refraction Cloak Materialization"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_phantom_invisible_roll_call, "hd_anim_suit_phantom_invisible_roll_call", "2dcc43ce9a18ac0c179ee28afd8e3b77", "Phantom Optical Cloak! Roll Call"),
            ),
        )
    }

    val suitNinjaCrimsonPlatePackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_ninja_crimson_plate",
            variantId = "suit_ninja_crimson_plate",
            displayName = "Hunter Bradley — Crimson Thunder Battlizer",
            primaryCue = HdVfxCueType.RANGER_THUNDER_ARC,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_ninja_crimson_plate_standard_idle, "hd_anim_suit_ninja_crimson_plate_standard_idle", "1f391a34829c5373590650667ed7312e", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_ninja_crimson_plate_battle_idle, "hd_anim_suit_ninja_crimson_plate_battle_idle", "a9d08469dce7ba6ba3736c9102f3a32b", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_ninja_crimson_plate_basic_grid_attack, "hd_anim_suit_ninja_crimson_plate_basic_grid_attack", "056c5998da40503f238598498e72e0be", "Crimson Winged Blitz"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_ninja_crimson_plate_weapon_attack, "hd_anim_suit_ninja_crimson_plate_weapon_attack", "4b363303c2f5be661a3616c38a884b15", "Rhino-Beetle Cannon Salvo"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_ninja_crimson_plate_unique_ability, "hd_anim_suit_ninja_crimson_plate_unique_ability", "b875f0f47b9da31199b95e11ed4b4e58", "Shoulder Thruster Megavolt Lock"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_ninja_crimson_plate_ultimate_ability, "hd_anim_suit_ninja_crimson_plate_ultimate_ability", "6f8abdbf2ee438f768bdf4474937b812", "Crimson Thunder Rhino Overload"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_ninja_crimson_plate_hit_reaction, "hd_anim_suit_ninja_crimson_plate_hit_reaction", "0cb7ab8aed4e5e6593bb50460fdc87ce", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_ninja_crimson_plate_block_reaction, "hd_anim_suit_ninja_crimson_plate_block_reaction", "01099224445862eea863215e5dc0e9ff", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_ninja_crimson_plate_combo_sequence, "hd_anim_suit_ninja_crimson_plate_combo_sequence", "278e37f99d72fa5c78c1b2237dbf6c66", "Crimson Battlizer Twin-Pod Rush"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_ninja_crimson_plate_victory, "hd_anim_suit_ninja_crimson_plate_victory", "901e00be0b781a52cef38b65943a3ee8", "Crimson Thunder Battlizer Crest"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_ninja_crimson_plate_defeat, "hd_anim_suit_ninja_crimson_plate_defeat", "da0243728a101cc31601a93b15a13e84", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_ninja_crimson_plate_entrance, "hd_anim_suit_ninja_crimson_plate_entrance", "d4b2ef49fe0845309a2fe88b31972f2f", "Crimson Turbo Thruster Drop"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_ninja_crimson_plate_roll_call, "hd_anim_suit_ninja_crimson_plate_roll_call", "54069baece1eefb7bfb2cbc39d543885", "Crimson Thunder Battlizer! Roll Call"),
            ),
        )
    }

    val suitNinjaNavyPlatePackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_ninja_navy_plate",
            variantId = "suit_ninja_navy_plate",
            displayName = "Blake Bradley — Navy Thunder Battlizer",
            primaryCue = HdVfxCueType.RANGER_THUNDER_ARC,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_ninja_navy_plate_standard_idle, "hd_anim_suit_ninja_navy_plate_standard_idle", "6f8ffb32a66a3eed675e127f83189c03", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_ninja_navy_plate_battle_idle, "hd_anim_suit_ninja_navy_plate_battle_idle", "f4f0007cbcef01ff39be047463a8ab1a", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_ninja_navy_plate_basic_grid_attack, "hd_anim_suit_ninja_navy_plate_basic_grid_attack", "3901222b78eaf4ca0327b52c864be87b", "Navy Winged Storm Crash"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_ninja_navy_plate_weapon_attack, "hd_anim_suit_ninja_navy_plate_weapon_attack", "107c9e5ff3da9ddd2c0ef3a5a5b21d33", "Stag-Beetle Cannon Salvo"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_ninja_navy_plate_unique_ability, "hd_anim_suit_ninja_navy_plate_unique_ability", "5bdf050d75476aa8b3bf4bae890b5186", "Shoulder Thruster Storm Barrage"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_ninja_navy_plate_ultimate_ability, "hd_anim_suit_ninja_navy_plate_ultimate_ability", "c13a3e0f02e8575ac7117bbf3e814875", "Navy Thunder Stag Overload"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_ninja_navy_plate_hit_reaction, "hd_anim_suit_ninja_navy_plate_hit_reaction", "03e74465bc9d94094e4bfacfcd3d8bbb", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_ninja_navy_plate_block_reaction, "hd_anim_suit_ninja_navy_plate_block_reaction", "b5d176f3f9dc4276ac05fe8ebc1c5e90", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_ninja_navy_plate_combo_sequence, "hd_anim_suit_ninja_navy_plate_combo_sequence", "de163df810cb172e0e535cab0f2277ce", "Navy Battlizer Stag-Pod Rush"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_ninja_navy_plate_victory, "hd_anim_suit_ninja_navy_plate_victory", "bc55a6aa16fd4ded0f1ca2c184a555e4", "Navy Thunder Battlizer Crest"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_ninja_navy_plate_defeat, "hd_anim_suit_ninja_navy_plate_defeat", "804df455cf68d6dbdef8829d101730aa", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_ninja_navy_plate_entrance, "hd_anim_suit_ninja_navy_plate_entrance", "deb297c8c9cbdf156f9eb048ea881d91", "Navy Turbo Thruster Drop"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_ninja_navy_plate_roll_call, "hd_anim_suit_ninja_navy_plate_roll_call", "4e16c1efff221464ffd48405c942328e", "Navy Thunder Battlizer! Roll Call"),
            ),
        )
    }

    val suitMmprRedDragonShieldPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_mmpr_red_dragon_shield",
            variantId = "suit_mmpr_red_dragon_shield",
            displayName = "Jason Lee Scott — Metallic Dragon Armor",
            primaryCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_mmpr_red_dragon_shield_standard_idle, "hd_anim_suit_mmpr_red_dragon_shield_standard_idle", "9296fc298d816e1d9de32c4659589acf", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_mmpr_red_dragon_shield_battle_idle, "hd_anim_suit_mmpr_red_dragon_shield_battle_idle", "fe6ee412896cc60c5f52d465769ad547", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_mmpr_red_dragon_shield_basic_grid_attack, "hd_anim_suit_mmpr_red_dragon_shield_basic_grid_attack", "f2218a2ae4d13ebe0cb9776fcafe9c6f", "Dragon Shield Tyranno Strike"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_mmpr_red_dragon_shield_weapon_attack, "hd_anim_suit_mmpr_red_dragon_shield_weapon_attack", "9187f34826bb0730eb0c2f2e885a4c62", "Metallic Power Sword Cleave"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mmpr_red_dragon_shield_unique_ability, "hd_anim_suit_mmpr_red_dragon_shield_unique_ability", "ebdbc78995c3bee3fb86bbd61d2d364d", "Dragon Shield Flame Surge"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mmpr_red_dragon_shield_ultimate_ability, "hd_anim_suit_mmpr_red_dragon_shield_ultimate_ability", "7b5f515705f41c3f18b668f9def09fc8", "Metallic Dragon Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_mmpr_red_dragon_shield_hit_reaction, "hd_anim_suit_mmpr_red_dragon_shield_hit_reaction", "f206b4afd18822ce54e54e32160872d8", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_mmpr_red_dragon_shield_block_reaction, "hd_anim_suit_mmpr_red_dragon_shield_block_reaction", "64f44500680e7170cca2d3a9b927e774", "Dragon Shield Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_mmpr_red_dragon_shield_combo_sequence, "hd_anim_suit_mmpr_red_dragon_shield_combo_sequence", "fb2e7f5e662a7d99961c92ba7cb099f9", "Metallic Dragon Three-Slash Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_mmpr_red_dragon_shield_victory, "hd_anim_suit_mmpr_red_dragon_shield_victory", "2fafd300ad307d4a33b2763fcc4692b4", "Metallic Dragon Armor Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_mmpr_red_dragon_shield_defeat, "hd_anim_suit_mmpr_red_dragon_shield_defeat", "81c72da45e0e7514a72981051a7ca94d", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_mmpr_red_dragon_shield_entrance, "hd_anim_suit_mmpr_red_dragon_shield_entrance", "28176a51ebd6db7d5733020e9611389e", "Crimson Dragon Beam Touchdown"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_mmpr_red_dragon_shield_roll_call, "hd_anim_suit_mmpr_red_dragon_shield_roll_call", "f9a7a16338e98280198520539f455eda", "Metallic Dragon Armor! Roll Call"),
            ),
        )
    }

    val suitMmprBlueMetallicPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_mmpr_blue_metallic",
            variantId = "suit_mmpr_blue_metallic",
            displayName = "Billy Cranston — Metallic Tricera Armor",
            primaryCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_THUNDER_ARC,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_mmpr_blue_metallic_standard_idle, "hd_anim_suit_mmpr_blue_metallic_standard_idle", "6a537319a69bb7b0922cd92d1b891cac", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_mmpr_blue_metallic_battle_idle, "hd_anim_suit_mmpr_blue_metallic_battle_idle", "68537821702f71e1a01a7a1ec22b974f", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_mmpr_blue_metallic_basic_grid_attack, "hd_anim_suit_mmpr_blue_metallic_basic_grid_attack", "2809a1ecf11fad50088cb05f6db74647", "Metallic Tricera Thrust"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_mmpr_blue_metallic_weapon_attack, "hd_anim_suit_mmpr_blue_metallic_weapon_attack", "b86cf63ea03307dc1c219c038a244bd5", "Metallic Power Lance Twin-Vault"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mmpr_blue_metallic_unique_ability, "hd_anim_suit_mmpr_blue_metallic_unique_ability", "1b99556358efae4d93ede6e63821236d", "Tricera Electro-Disruptor Field"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mmpr_blue_metallic_ultimate_ability, "hd_anim_suit_mmpr_blue_metallic_ultimate_ability", "6ab8badc5e8527b947c971455e374e62", "Metallic Tricera Lightning Barrage"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_mmpr_blue_metallic_hit_reaction, "hd_anim_suit_mmpr_blue_metallic_hit_reaction", "041d318e3684395b17ddf0b39414db63", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_mmpr_blue_metallic_block_reaction, "hd_anim_suit_mmpr_blue_metallic_block_reaction", "b10b3879278a91c7a930c81ceee229ee", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_mmpr_blue_metallic_combo_sequence, "hd_anim_suit_mmpr_blue_metallic_combo_sequence", "e5005c57187a94a9377cbe87dae3d7bb", "Metallic Power Lance Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_mmpr_blue_metallic_victory, "hd_anim_suit_mmpr_blue_metallic_victory", "8cf907b3aa617791e49b87a336baf696", "Metallic Tricera Lance Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_mmpr_blue_metallic_defeat, "hd_anim_suit_mmpr_blue_metallic_defeat", "ca08136770ba34cd86e9b17fac3ad3a9", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_mmpr_blue_metallic_entrance, "hd_anim_suit_mmpr_blue_metallic_entrance", "e82203982d731c270022af3a7bf819b2", "Cobalt Metallic Beam Touchdown"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_mmpr_blue_metallic_roll_call, "hd_anim_suit_mmpr_blue_metallic_roll_call", "241be7f887978ddba33e1b5544d9c832", "Metallic Tricera Armor! Roll Call"),
            ),
        )
    }

    val suitMmprPinkMetallicPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_mmpr_pink_metallic",
            variantId = "suit_mmpr_pink_metallic",
            displayName = "Kimberly Hart — Metallic Pterodactyl Armor",
            primaryCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_mmpr_pink_metallic_standard_idle, "hd_anim_suit_mmpr_pink_metallic_standard_idle", "5ebb9868d8f9199c4980c078bb6f9335", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_mmpr_pink_metallic_battle_idle, "hd_anim_suit_mmpr_pink_metallic_battle_idle", "2d9036d9a31d46cfa88ae9b5687cb08d", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_mmpr_pink_metallic_basic_grid_attack, "hd_anim_suit_mmpr_pink_metallic_basic_grid_attack", "1983cd15c46909bfbfef979f45cd6d43", "Metallic Ptera Flip-Kick"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_mmpr_pink_metallic_weapon_attack, "hd_anim_suit_mmpr_pink_metallic_weapon_attack", "a5ea34a2af88d4a9c37a9cd0399b85e8", "Metallic Power Bow Precision Shot"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mmpr_pink_metallic_unique_ability, "hd_anim_suit_mmpr_pink_metallic_unique_ability", "8dc94ad6e0cb308d459acb99e0780378", "Prismatic Aero Barrage"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mmpr_pink_metallic_ultimate_ability, "hd_anim_suit_mmpr_pink_metallic_ultimate_ability", "a2f2193a468b3824cda4e0323c2b979d", "Metallic Power Bow Starlight Arrow"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_mmpr_pink_metallic_hit_reaction, "hd_anim_suit_mmpr_pink_metallic_hit_reaction", "54ed36402d30532c73bd15b3a6f2d19c", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_mmpr_pink_metallic_block_reaction, "hd_anim_suit_mmpr_pink_metallic_block_reaction", "bbeb53377c29e4dcd0245d317a537404", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_mmpr_pink_metallic_combo_sequence, "hd_anim_suit_mmpr_pink_metallic_combo_sequence", "23e68e39d9533d6bd9f1ccf6b2c1c47e", "Metallic Ptera Acrobatic Volley"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_mmpr_pink_metallic_victory, "hd_anim_suit_mmpr_pink_metallic_victory", "ebefd1411d101b5ae5a27ae4f41df803", "Metallic Ptera Bow Flourish"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_mmpr_pink_metallic_defeat, "hd_anim_suit_mmpr_pink_metallic_defeat", "8388b7bc05135d5465538f2755db9d50", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_mmpr_pink_metallic_entrance, "hd_anim_suit_mmpr_pink_metallic_entrance", "af24defc360f21f935210d096a11ec88", "Rose Metallic Ribbon Touchdown"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_mmpr_pink_metallic_roll_call, "hd_anim_suit_mmpr_pink_metallic_roll_call", "9b560df2c3b49662cc360280c8b9be95", "Metallic Pterodactyl Armor! Roll Call"),
            ),
        )
    }

    val suitMmprWhiteMetallicPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_mmpr_white_metallic",
            variantId = "suit_mmpr_white_metallic",
            displayName = "Tommy Oliver — Metallic White Tiger Armor",
            primaryCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_mmpr_white_metallic_standard_idle, "hd_anim_suit_mmpr_white_metallic_standard_idle", "a7f4a45a7b89de826593be24b96bb5f4", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_mmpr_white_metallic_battle_idle, "hd_anim_suit_mmpr_white_metallic_battle_idle", "dd546e7be8ce5fa4a840951267ab71f4", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_mmpr_white_metallic_basic_grid_attack, "hd_anim_suit_mmpr_white_metallic_basic_grid_attack", "4a68a465a2164dfbf2f7a073d13db3b6", "Metallic Tiger Palm Strike"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_mmpr_white_metallic_weapon_attack, "hd_anim_suit_mmpr_white_metallic_weapon_attack", "227a5c394714dae77a5e2e5a8bef1ba7", "Metallic Saba Tiger Slash"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mmpr_white_metallic_unique_ability, "hd_anim_suit_mmpr_white_metallic_unique_ability", "48575d10d7dddd53fc883aa97baa9893", "Saba White Light Beam"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mmpr_white_metallic_ultimate_ability, "hd_anim_suit_mmpr_white_metallic_ultimate_ability", "be72246e2560156110b83f45429f445c", "Metallic White Tiger Flash Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_mmpr_white_metallic_hit_reaction, "hd_anim_suit_mmpr_white_metallic_hit_reaction", "c7936ae541802449e8ccca8c8d654130", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_mmpr_white_metallic_block_reaction, "hd_anim_suit_mmpr_white_metallic_block_reaction", "3ba8a8b696ae7f3230068c7e386f9bb2", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_mmpr_white_metallic_combo_sequence, "hd_anim_suit_mmpr_white_metallic_combo_sequence", "f617bf2fffbf906bfe2fa18194021205", "Metallic Saba Twin-Fang Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_mmpr_white_metallic_victory, "hd_anim_suit_mmpr_white_metallic_victory", "cc1124809eee9e85908ed0d613fe3cae", "Metallic White Tiger Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_mmpr_white_metallic_defeat, "hd_anim_suit_mmpr_white_metallic_defeat", "a90ef078b9ee6fcebbcc72e41e90f67e", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_mmpr_white_metallic_entrance, "hd_anim_suit_mmpr_white_metallic_entrance", "b768f004b8c4406d734af1276626fb45", "Pearl Light Descending Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_mmpr_white_metallic_roll_call, "hd_anim_suit_mmpr_white_metallic_roll_call", "9334af7267d8ac9b4de5702f82db5b88", "Metallic White Tiger Armor! Roll Call"),
            ),
        )
    }

    val suitMysticGreenLegendPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_mystic_green_legend",
            variantId = "suit_mystic_green_legend",
            displayName = "Xander Bly — Legend Warrior Minotaur",
            primaryCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_mystic_green_legend_standard_idle, "hd_anim_suit_mystic_green_legend_standard_idle", "6a6fcad53165257a9dec809a512cd0ec", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_mystic_green_legend_battle_idle, "hd_anim_suit_mystic_green_legend_battle_idle", "7688b0f58049eb8fc02546edaa94fd8e", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_mystic_green_legend_basic_grid_attack, "hd_anim_suit_mystic_green_legend_basic_grid_attack", "0d35a77ef01964e8cf17fb263f7989bd", "Mystic Lion Strike"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_mystic_green_legend_weapon_attack, "hd_anim_suit_mystic_green_legend_weapon_attack", "64c2f327f5e9bbdd28e1d05209eb8d50", "Mystic Lion Staff Surge"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mystic_green_legend_unique_ability, "hd_anim_suit_mystic_green_legend_unique_ability", "eb7ec84e8dcb458a766ee81d328da575", "Legend Elemental Invocation"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mystic_green_legend_ultimate_ability, "hd_anim_suit_mystic_green_legend_ultimate_ability", "52a3842a2b15364e9412c3e92525721a", "Legend Warrior Cataclysm"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_mystic_green_legend_hit_reaction, "hd_anim_suit_mystic_green_legend_hit_reaction", "bc0f01fb372654d388e8428530cd4eb5", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_mystic_green_legend_block_reaction, "hd_anim_suit_mystic_green_legend_block_reaction", "995547a9944a59161d183c34c22d0f81", "Mystic Aegis Guard"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_mystic_green_legend_combo_sequence, "hd_anim_suit_mystic_green_legend_combo_sequence", "b3c8020ecdfb61adb7b76092d8462767", "Legend Staff Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_mystic_green_legend_victory, "hd_anim_suit_mystic_green_legend_victory", "3a24fe5c1a1ce615c58c7987fd644b44", "Legend Warrior Victory Crest"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_mystic_green_legend_defeat, "hd_anim_suit_mystic_green_legend_defeat", "8efb80dc65fd3f5780f45e204be308ba", "Defeat"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_suit_mystic_green_legend_mode_transform, "hd_anim_suit_mystic_green_legend_mode_transform", "bc0d56e3fa7079c23b213efa8a36d753", "Legend Mode Transformation"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_mystic_green_legend_entrance, "hd_anim_suit_mystic_green_legend_entrance", "180f487a8986363589463e610df2683b", "Legend Crest Descent"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_mystic_green_legend_roll_call, "hd_anim_suit_mystic_green_legend_roll_call", "b43b28f56921c3da84957fe2a28cb6b2", "Legend Warrior Roll Call"),
            ),
        )
    }

    val suitMysticBlueLegendPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_mystic_blue_legend",
            variantId = "suit_mystic_blue_legend",
            displayName = "Madison Rocca — Legend Warrior Mermaid",
            primaryCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_mystic_blue_legend_standard_idle, "hd_anim_suit_mystic_blue_legend_standard_idle", "de7ea7f9e0bcb38a4fccd39fb67472c9", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_mystic_blue_legend_battle_idle, "hd_anim_suit_mystic_blue_legend_battle_idle", "b5fbd0d6495b24109cd2bc9f9dc5195f", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_mystic_blue_legend_basic_grid_attack, "hd_anim_suit_mystic_blue_legend_basic_grid_attack", "c6a8de1e414a87d759820f4c3b749f45", "Mystic Lion Strike"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_mystic_blue_legend_weapon_attack, "hd_anim_suit_mystic_blue_legend_weapon_attack", "33dcf8fb834e5f6f18f66a651bf9062f", "Mystic Lion Staff Surge"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mystic_blue_legend_unique_ability, "hd_anim_suit_mystic_blue_legend_unique_ability", "2e915fac25b68db2d331d1ae4dc92fb8", "Legend Elemental Invocation"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mystic_blue_legend_ultimate_ability, "hd_anim_suit_mystic_blue_legend_ultimate_ability", "e6f5478cae97a22ae363b9aa804e886a", "Legend Warrior Cataclysm"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_mystic_blue_legend_hit_reaction, "hd_anim_suit_mystic_blue_legend_hit_reaction", "c8c6dec841c6e04f0aa884b3cd0a7b3a", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_mystic_blue_legend_block_reaction, "hd_anim_suit_mystic_blue_legend_block_reaction", "efd459536b0ebdd40f906d3b7f3f82e5", "Mystic Aegis Guard"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_mystic_blue_legend_combo_sequence, "hd_anim_suit_mystic_blue_legend_combo_sequence", "359a38cd0d724e476f1614ce21415c12", "Legend Staff Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_mystic_blue_legend_victory, "hd_anim_suit_mystic_blue_legend_victory", "04deb441ea3d30fdf15cb84aabeae669", "Legend Warrior Victory Crest"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_mystic_blue_legend_defeat, "hd_anim_suit_mystic_blue_legend_defeat", "d3efa92c75b673d6ea6a1d2f16de7f81", "Defeat"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_suit_mystic_blue_legend_mode_transform, "hd_anim_suit_mystic_blue_legend_mode_transform", "4b144e74f0bf24fba2dc965ea170b0d3", "Legend Mode Transformation"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_mystic_blue_legend_entrance, "hd_anim_suit_mystic_blue_legend_entrance", "b56dab7f3bbb93acd1a6af94bf5234c5", "Legend Crest Descent"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_mystic_blue_legend_roll_call, "hd_anim_suit_mystic_blue_legend_roll_call", "77d36d0c8f7884ba1510505a55323a52", "Legend Warrior Roll Call"),
            ),
        )
    }

    val suitMysticRedLegendPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_mystic_red_legend",
            variantId = "suit_mystic_red_legend",
            displayName = "Nick Russell — Legend Warrior Phoenix",
            primaryCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_mystic_red_legend_standard_idle, "hd_anim_suit_mystic_red_legend_standard_idle", "fe49a94368328d7865951caaaf1b162c", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_mystic_red_legend_battle_idle, "hd_anim_suit_mystic_red_legend_battle_idle", "40457511ea5922fe59eacfe21cd4d7c7", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_mystic_red_legend_basic_grid_attack, "hd_anim_suit_mystic_red_legend_basic_grid_attack", "d87fe73ac66842183a56d7e8c18661f5", "Mystic Lion Strike"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_mystic_red_legend_weapon_attack, "hd_anim_suit_mystic_red_legend_weapon_attack", "df92d8e8b49c0c70c5f62f41ee3a78ae", "Mystic Lion Staff Surge"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mystic_red_legend_unique_ability, "hd_anim_suit_mystic_red_legend_unique_ability", "d354325da1adb5cda8683053216158f1", "Legend Elemental Invocation"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mystic_red_legend_ultimate_ability, "hd_anim_suit_mystic_red_legend_ultimate_ability", "75ea5a82f6459e0a820f63ede7b6c0b3", "Legend Warrior Cataclysm"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_mystic_red_legend_hit_reaction, "hd_anim_suit_mystic_red_legend_hit_reaction", "d3310f147a10c3d0e6a5ee31b9cfc8c0", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_mystic_red_legend_block_reaction, "hd_anim_suit_mystic_red_legend_block_reaction", "bd235afa94082b1318060ed82aa1ac47", "Mystic Aegis Guard"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_mystic_red_legend_combo_sequence, "hd_anim_suit_mystic_red_legend_combo_sequence", "120f291b09d7d803213e2ab3c97d7113", "Legend Staff Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_mystic_red_legend_victory, "hd_anim_suit_mystic_red_legend_victory", "8effe7b2961b41ffdec79776be7a82de", "Legend Warrior Victory Crest"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_mystic_red_legend_defeat, "hd_anim_suit_mystic_red_legend_defeat", "22aa41af316cf86b4791c06e91862326", "Defeat"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_suit_mystic_red_legend_mode_transform, "hd_anim_suit_mystic_red_legend_mode_transform", "e70192f83e0b9505d404dc78ef871774", "Legend Mode Transformation"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_mystic_red_legend_entrance, "hd_anim_suit_mystic_red_legend_entrance", "85cbe16bdf2909f04ffdfae854bf0cb5", "Legend Crest Descent"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_mystic_red_legend_roll_call, "hd_anim_suit_mystic_red_legend_roll_call", "59bc54d756474d9d89c588ef47fa110e", "Legend Warrior Roll Call"),
            ),
        )
    }

    val allPackages: Map<String, HdCharacterAnimPackage> by lazy {
        linkedMapOf(
            "suit_mmpr_red_dragon_shield" to suitMmprRedDragonShieldPackage,
            "suit_mmpr_blue_metallic" to suitMmprBlueMetallicPackage,
            "suit_mmpr_pink_metallic" to suitMmprPinkMetallicPackage,
            "suit_mmpr_white_metallic" to suitMmprWhiteMetallicPackage,
            "suit_mmpr_ninjor_classic_shinobi" to suitMmprNinjorClassicShinobiPackage,
            "suit_mmpr_ninjor_battle" to suitMmprNinjorBattlePackage,
            "suit_dino_red_super" to suitDinoRedSuperPackage,
            "suit_dino_black_super" to suitDinoBlackSuperPackage,
            "suit_dino_yellow_super" to suitDinoYellowSuperPackage,
            "suit_dino_white_super" to suitDinoWhiteSuperPackage,
            "suit_overdrive_blue_battlizer" to suitOverdriveBlueBattlizerPackage,
            "suit_phantom_invisible" to suitPhantomInvisiblePackage,
            "suit_ninja_crimson_plate" to suitNinjaCrimsonPlatePackage,
            "suit_ninja_navy_plate" to suitNinjaNavyPlatePackage,
            "suit_mystic_green_legend" to suitMysticGreenLegendPackage,
            "suit_mystic_blue_legend" to suitMysticBlueLegendPackage,
            "suit_mystic_red_legend" to suitMysticRedLegendPackage,
        )
    }
}
