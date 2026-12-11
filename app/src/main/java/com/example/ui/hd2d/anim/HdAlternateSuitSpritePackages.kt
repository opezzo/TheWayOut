package com.example.ui.hd2d.anim

import com.example.R
import com.example.ui.hd2d.anim.HdUniversalRangerSheetBuilder.SheetRef

internal object HdAlternateSuitSpritePackages {

    val suitMmprGreenWhiteTigerPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "suit_mmpr_green_white_tiger",
            variantId = "suit_mmpr_green_white_tiger",
            displayName = "Tommy Oliver — White Tiger Paradigm Sovereign",
            primaryCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_suit_mmpr_green_white_tiger_standard_idle, "hd_anim_suit_mmpr_green_white_tiger_standard_idle", "cc5b319b55ffe21e1d14212d313e8be5", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_suit_mmpr_green_white_tiger_battle_idle, "hd_anim_suit_mmpr_green_white_tiger_battle_idle", "59f785cee1c152ee4ef75b942dd79fff", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_suit_mmpr_green_white_tiger_basic_grid_attack, "hd_anim_suit_mmpr_green_white_tiger_basic_grid_attack", "4e58a082020c108b85dd4914a4811543", "Paradigm Sovereign Strike"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_suit_mmpr_green_white_tiger_weapon_attack, "hd_anim_suit_mmpr_green_white_tiger_weapon_attack", "11cd49093b20e44c15f6c8f90629484d", "Emerald Saba Crescent Slash"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mmpr_green_white_tiger_unique_ability, "hd_anim_suit_mmpr_green_white_tiger_unique_ability", "147d1ae228d456abc3c34b2af9c829e8", "White Tiger Dragon Aura"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_suit_mmpr_green_white_tiger_ultimate_ability, "hd_anim_suit_mmpr_green_white_tiger_ultimate_ability", "ea86c465c8d70395afb22e213e44a762", "Sovereign Emerald Thunder Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_suit_mmpr_green_white_tiger_hit_reaction, "hd_anim_suit_mmpr_green_white_tiger_hit_reaction", "3c6eed0c650eb58a016a587c24e8e06a", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_suit_mmpr_green_white_tiger_block_reaction, "hd_anim_suit_mmpr_green_white_tiger_block_reaction", "b3451e72e89eddf779e00a5a51216b07", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_suit_mmpr_green_white_tiger_combo_sequence, "hd_anim_suit_mmpr_green_white_tiger_combo_sequence", "7bc9c88de651df90dd81046f847b6118", "Paradigm Twin-Spirit Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_suit_mmpr_green_white_tiger_victory, "hd_anim_suit_mmpr_green_white_tiger_victory", "6409401184a685440db7b3431442102e", "White Tiger Paradigm Sovereign Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_suit_mmpr_green_white_tiger_defeat, "hd_anim_suit_mmpr_green_white_tiger_defeat", "765f7b6e7d4cd0f00a1fb731d339e99a", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_suit_mmpr_green_white_tiger_entrance, "hd_anim_suit_mmpr_green_white_tiger_entrance", "4548017f83ff783e97db37f668806284", "Sovereign Emerald Leap Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_suit_mmpr_green_white_tiger_roll_call, "hd_anim_suit_mmpr_green_white_tiger_roll_call", "63147eebfcbac55bad46d89ba28868e7", "White Tiger Paradigm! Roll Call"),
            ),
        )
    }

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

    val allPackages: Map<String, HdCharacterAnimPackage> by lazy {
        linkedMapOf(
            "suit_mmpr_green_white_tiger" to suitMmprGreenWhiteTigerPackage,
            "suit_mmpr_ninjor_classic_shinobi" to suitMmprNinjorClassicShinobiPackage,
            "suit_mmpr_ninjor_battle" to suitMmprNinjorBattlePackage,
            "suit_dino_red_super" to suitDinoRedSuperPackage,
            "suit_dino_black_super" to suitDinoBlackSuperPackage,
            "suit_dino_yellow_super" to suitDinoYellowSuperPackage,
            "suit_dino_white_super" to suitDinoWhiteSuperPackage,
            "suit_overdrive_blue_battlizer" to suitOverdriveBlueBattlizerPackage,
            "suit_phantom_invisible" to suitPhantomInvisiblePackage,
        )
    }
}
