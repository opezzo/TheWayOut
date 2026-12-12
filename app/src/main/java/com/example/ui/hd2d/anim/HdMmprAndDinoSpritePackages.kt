package com.example.ui.hd2d.anim

import com.example.R
import com.example.ui.hd2d.anim.HdUniversalRangerSheetBuilder.SheetRef

internal object HdMmprAndDinoSpritePackages {

    val mmprRedPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "mmpr_red",
            variantId = "classic",
            displayName = "Jason Lee Scott — Mighty Morphin Red",
            primaryCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_mmpr_red_standard_idle, "hd_anim_mmpr_red_standard_idle", "cc70256dba1d7bf827c82441f8cf1298", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_mmpr_red_battle_idle, "hd_anim_mmpr_red_battle_idle", "8604e1fc863bc766eb44efc6c0ebcde8", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_mmpr_red_basic_grid_attack, "hd_anim_mmpr_red_basic_grid_attack", "71920cd63bfbc08521d3edff310a273e", "Tyrannosaurus Strike"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_mmpr_red_weapon_attack, "hd_anim_mmpr_red_weapon_attack", "5c4c36324c931fcdd344d0d5e18956de", "Power Sword Cross-Cleave"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_mmpr_red_unique_ability, "hd_anim_mmpr_red_unique_ability", "a8e52a96b488bc5dbe545ef18bc503f9", "Tyranno Flame Charge"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_mmpr_red_ultimate_ability, "hd_anim_mmpr_red_ultimate_ability", "f62212e86a25e3a39e50269bc253f6fb", "Power Sword Blazing Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_mmpr_red_hit_reaction, "hd_anim_mmpr_red_hit_reaction", "d60d3f02cbf216e428b1cb8c0a15fb8a", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_mmpr_red_block_reaction, "hd_anim_mmpr_red_block_reaction", "97a1b7284a6147501d952fe7cec8090a", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_mmpr_red_combo_sequence, "hd_anim_mmpr_red_combo_sequence", "829cfc1026586865b85993a2d9564f27", "Tyranno Three-Slash Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_mmpr_red_victory, "hd_anim_mmpr_red_victory", "821638620be902f057705be22fa354bb", "MMPR Red Power Sword Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_mmpr_red_defeat, "hd_anim_mmpr_red_defeat", "c5e2421017d9aec40dc2f2638125a168", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_mmpr_red_entrance, "hd_anim_mmpr_red_entrance", "8a9b6d37c2f86bffe0c4f4a964c9cd71", "Red Beam Teleport Touchdown"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_mmpr_red_roll_call, "hd_anim_mmpr_red_roll_call", "89fffb4bb4c8ca9aec92fbd79a1a0aeb", "Tyrannosaurus! Red Ranger Roll Call"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_mmpr_red_mode_transform, "hd_anim_mmpr_red_mode_transform", "f80e47ca924271a7f2594890838fec60", "Metallic Dragon Armor Ignition"),
            ),
        )
    }

    val mmprBluePackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "mmpr_blue",
            variantId = "classic",
            displayName = "Billy Cranston — Mighty Morphin Blue",
            primaryCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_THUNDER_ARC,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_mmpr_blue_standard_idle, "hd_anim_mmpr_blue_standard_idle", "ab3a78dc72895d8fc46e860a2cbfe1d7", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_mmpr_blue_battle_idle, "hd_anim_mmpr_blue_battle_idle", "c0e825df9aedecfa924ade4a5e06d32a", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_mmpr_blue_basic_grid_attack, "hd_anim_mmpr_blue_basic_grid_attack", "52c37c9fc560d45ebf8d96d488da62c2", "Triceratops Thrust"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_mmpr_blue_weapon_attack, "hd_anim_mmpr_blue_weapon_attack", "815d8d290642cb68ec9ec032b8e46d68", "Power Lance Twin-Vault"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_mmpr_blue_unique_ability, "hd_anim_mmpr_blue_unique_ability", "f0db182a9532c63e56d769d821cf52d5", "Electro-Disruptor Field"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_mmpr_blue_ultimate_ability, "hd_anim_mmpr_blue_ultimate_ability", "d48c1b908cd86dcfa97ca589d639c297", "Tricera Lightning Barrage"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_mmpr_blue_hit_reaction, "hd_anim_mmpr_blue_hit_reaction", "d9d74e0e465eb0c0e2f63fe991628ce0", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_mmpr_blue_block_reaction, "hd_anim_mmpr_blue_block_reaction", "8dc4288beb0000035fc357f82fe0068d", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_mmpr_blue_combo_sequence, "hd_anim_mmpr_blue_combo_sequence", "9afb2e57c4c4be8ce38a66004629b919", "Power Lance Piercing Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_mmpr_blue_victory, "hd_anim_mmpr_blue_victory", "0cfe517dc9d67af8f8b35fab0ad86e8c", "MMPR Blue Lance Guard Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_mmpr_blue_defeat, "hd_anim_mmpr_blue_defeat", "b9f18dc0740b6e6b8a1516c57b866805", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_mmpr_blue_entrance, "hd_anim_mmpr_blue_entrance", "2e3f75b140b2acbc3976c46800f32f91", "Blue Beam Tactical Touchdown"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_mmpr_blue_roll_call, "hd_anim_mmpr_blue_roll_call", "eb451f7347720f57a7e4f415de503636", "Triceratops! Blue Ranger Roll Call"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_mmpr_blue_mode_transform, "hd_anim_mmpr_blue_mode_transform", "e015871cb9a34e654a5b5e2c3763a60d", "Metallic Tricera Armor Ignition"),
            ),
        )
    }

    val mmprPinkPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "mmpr_pink",
            variantId = "classic",
            displayName = "Kimberly Hart — Mighty Morphin Pink",
            primaryCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_mmpr_pink_standard_idle, "hd_anim_mmpr_pink_standard_idle", "86cffe3d32ab635c0932ec5968d364f5", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_mmpr_pink_battle_idle, "hd_anim_mmpr_pink_battle_idle", "4a63be02f7006bdda7c9b54de0905c29", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_mmpr_pink_basic_grid_attack, "hd_anim_mmpr_pink_basic_grid_attack", "a8539ba2cdad1c8dd4b3e67e42e1369d", "Pterodactyl Flip-Kick"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_mmpr_pink_weapon_attack, "hd_anim_mmpr_pink_weapon_attack", "18404c8a290dd592668393c62e4d13a4", "Power Bow Precision Shot"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_mmpr_pink_unique_ability, "hd_anim_mmpr_pink_unique_ability", "1640d81e61b85c6304b5b85c5db0180a", "Aero Gymnastic Barrage"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_mmpr_pink_ultimate_ability, "hd_anim_mmpr_pink_ultimate_ability", "bebf27983384b8638838bd97e730940f", "Power Bow Starlight Arrow"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_mmpr_pink_hit_reaction, "hd_anim_mmpr_pink_hit_reaction", "271ec3e6099b198437ddc4d65e585968", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_mmpr_pink_block_reaction, "hd_anim_mmpr_pink_block_reaction", "788f4603515840c48253cb9af30b778a", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_mmpr_pink_combo_sequence, "hd_anim_mmpr_pink_combo_sequence", "4c555155e2928727de38c81cd3320e3b", "Ptera Acrobatic Volley Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_mmpr_pink_victory, "hd_anim_mmpr_pink_victory", "3bcb73bcf89ce2f2c0404a0e89aed8d4", "MMPR Pink Gymnast Bow Flourish"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_mmpr_pink_defeat, "hd_anim_mmpr_pink_defeat", "9f3d4ef1d4e3b88485b0bee19a538bd0", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_mmpr_pink_entrance, "hd_anim_mmpr_pink_entrance", "fb1c01421e573c59308a60cceec91e67", "Ptera Backflip Ribbon Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_mmpr_pink_roll_call, "hd_anim_mmpr_pink_roll_call", "7a4d4f59a49a6d2835c82edcae67bffb", "Pterodactyl! Pink Ranger Roll Call"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_mmpr_pink_mode_transform, "hd_anim_mmpr_pink_mode_transform", "0744a0d4fb5b1c2c9b06791961a60d38", "Metallic Pterodactyl Armor Ignition"),
            ),
        )
    }

    val mmprWhitePackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "mmpr_white",
            variantId = "classic",
            displayName = "Tommy Oliver — Mighty Morphin White",
            primaryCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_mmpr_white_standard_idle, "hd_anim_mmpr_white_standard_idle", "f98ee8299dde0d93982b4840e0cbac73", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_mmpr_white_battle_idle, "hd_anim_mmpr_white_battle_idle", "431b4c2f209daee113d162732c13905b", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_mmpr_white_basic_grid_attack, "hd_anim_mmpr_white_basic_grid_attack", "d5f0f3a75ae8b672a2a760637877b03f", "White Tiger Palm Strike"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_mmpr_white_weapon_attack, "hd_anim_mmpr_white_weapon_attack", "98a34a18579d1aab0a0fdc1f87f8f66e", "Saba Tiger Saber Slash"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_mmpr_white_unique_ability, "hd_anim_mmpr_white_unique_ability", "884cbf391795f706127d490a4b182e50", "Saba Eye-Laser Beam"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_mmpr_white_ultimate_ability, "hd_anim_mmpr_white_ultimate_ability", "acfbf153ab7328b93514d9eb7d3ca165", "White Tiger Flash-Strike Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_mmpr_white_hit_reaction, "hd_anim_mmpr_white_hit_reaction", "bda0fbdf6cb338beeecad1efb1ddbb4d", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_mmpr_white_block_reaction, "hd_anim_mmpr_white_block_reaction", "e874f728a9676b6e11b4b5160c6d54d9", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_mmpr_white_combo_sequence, "hd_anim_mmpr_white_combo_sequence", "210c8b5829d7714400a2685d76044ce2", "Saba Twin-Fang Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_mmpr_white_victory, "hd_anim_mmpr_white_victory", "52d9f275f48b299cce2040c21aaf42fd", "MMPR White Saba Sovereign Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_mmpr_white_defeat, "hd_anim_mmpr_white_defeat", "b3c2bec1e63566ad9d7cec3be67294f2", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_mmpr_white_entrance, "hd_anim_mmpr_white_entrance", "be41755367f242054e598b2035f7d08f", "White Light Descending Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_mmpr_white_roll_call, "hd_anim_mmpr_white_roll_call", "fda19ffeec0818c5965a2c8e244b94db", "Tigerzord! White Ranger Roll Call"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_mmpr_white_mode_transform, "hd_anim_mmpr_white_mode_transform", "3d36ec637e0563a73ed5a04eb68b5bb2", "Metallic White Tiger Armor Ignition"),
            ),
        )
    }

    val mmprNinjorPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "mmpr_ninjor",
            variantId = "classic",
            displayName = "Ninjor — Temple of Power Guardian",
            primaryCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_mmpr_ninjor_standard_idle, "hd_anim_mmpr_ninjor_standard_idle", "37e478a5a4b81b3730a397d66eac9e5d", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_mmpr_ninjor_battle_idle, "hd_anim_mmpr_ninjor_battle_idle", "01db41d25f827ae45dfe88dacc200543", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_mmpr_ninjor_basic_grid_attack, "hd_anim_mmpr_ninjor_basic_grid_attack", "7ced3707c670a4ac638b72cccd8de0e9", "Temple Shinobi Strike"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_mmpr_ninjor_weapon_attack, "hd_anim_mmpr_ninjor_weapon_attack", "c445e7fc1d6d9891dd2bf8bbfd7860ae", "Ninjor Katana Cyclone"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_mmpr_ninjor_unique_ability, "hd_anim_mmpr_ninjor_unique_ability", "21f7f25be2a9f1b3a0574ac3bdd9ee84", "Ninja Cloud Illusion"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_mmpr_ninjor_ultimate_ability, "hd_anim_mmpr_ninjor_ultimate_ability", "0d9c71f535be3d592d06da696e1f2301", "Ancient Temple Fury Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_mmpr_ninjor_hit_reaction, "hd_anim_mmpr_ninjor_hit_reaction", "075c031d0ccbf7292fc8a34b466b2e71", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_mmpr_ninjor_block_reaction, "hd_anim_mmpr_ninjor_block_reaction", "d1c403771e233d0c6870454a3fa8b686", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_mmpr_ninjor_combo_sequence, "hd_anim_mmpr_ninjor_combo_sequence", "3c871958d1685e61751b6fbe7881a48b", "Shinobi Blade Whirlwind Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_mmpr_ninjor_victory, "hd_anim_mmpr_ninjor_victory", "002108d8a75c1817d96c607e4bd1a931", "Ninjor Temple Guardian Bow"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_mmpr_ninjor_defeat, "hd_anim_mmpr_ninjor_defeat", "3891848e8ca8903ac982799f13a88406", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_mmpr_ninjor_entrance, "hd_anim_mmpr_ninjor_entrance", "511a83e21e42b1a6aba1f18cd8b7ddc4", "Temple Cloud Materialization"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_mmpr_ninjor_roll_call, "hd_anim_mmpr_ninjor_roll_call", "9ec225556b0c290bb8f087b1cf556812", "Ninjor! Guardian of Power Roll Call"),
            ),
        )
    }

    val dinoRedPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "dino_red",
            variantId = "classic",
            displayName = "Conner McKnight — Red Dino Ranger",
            primaryCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_dino_red_standard_idle, "hd_anim_dino_red_standard_idle", "35572a1a0e0673d4063df1cfe342ac34", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_dino_red_battle_idle, "hd_anim_dino_red_battle_idle", "2a718ace5a1910b68550eafb277a34de", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_dino_red_basic_grid_attack, "hd_anim_dino_red_basic_grid_attack", "4ae97c22046322715364936a82664fbd", "Super Speed Blitz"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_dino_red_weapon_attack, "hd_anim_dino_red_weapon_attack", "f7dca9c02b0d1ad3c8142e1f8bb431dd", "Tyranno Staff Fire-Jab"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_dino_red_unique_ability, "hd_anim_dino_red_unique_ability", "ec6813d2356605ef7023a397c131f5f1", "Dino Gem Speed Surge"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_dino_red_ultimate_ability, "hd_anim_dino_red_ultimate_ability", "3846bc98231d159c82438cc4bd6022b2", "Tyranno Meteor Strike"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_dino_red_hit_reaction, "hd_anim_dino_red_hit_reaction", "f52c1016f7cc4797f4ecbcfb928ec297", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_dino_red_block_reaction, "hd_anim_dino_red_block_reaction", "89029adeea443b6b24c49be0e3b333bb", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_dino_red_combo_sequence, "hd_anim_dino_red_combo_sequence", "056ce9f9765298a9bd28e51e34b541c8", "Tyranno Staff Hyper-Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_dino_red_victory, "hd_anim_dino_red_victory", "6d55662b9b41ce91fbb9cab07e07ebdd", "Dino Red Tyranno Roar Pose"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_dino_red_defeat, "hd_anim_dino_red_defeat", "e584b79c0eb99ed14c7efba37babc4af", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_dino_red_entrance, "hd_anim_dino_red_entrance", "619a732a5c3bb47342f937eb69573a78", "Super-Speed Afterimage Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_dino_red_roll_call, "hd_anim_dino_red_roll_call", "df3b407d9c0cc1ce3b5d81955712d692", "Tyranno Power! Red Dino Ranger Roll Call"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_dino_red_mode_transform, "hd_anim_dino_red_mode_transform", "14b5ff1c0ac32956f170881013c46cbf", "Super Dino Mode Awakening"),
            ),
        )
    }

    val dinoBlackPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "dino_black",
            variantId = "classic",
            displayName = "Dr. Tommy Oliver — Black Dino Ranger",
            primaryCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            weaponCue = HdVfxCueType.RANGER_PYRO_FLARE,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_dino_black_standard_idle, "hd_anim_dino_black_standard_idle", "e8115c2525cd4462cf8ad50cb8442bcc", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_dino_black_battle_idle, "hd_anim_dino_black_battle_idle", "b223b8c6e3797ed8f6d72bcf861eba10", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_dino_black_basic_grid_attack, "hd_anim_dino_black_basic_grid_attack", "9a660dac892a35d9a1d289d8337ec0cb", "Brachio Martial Impact"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_dino_black_weapon_attack, "hd_anim_dino_black_weapon_attack", "32119a9cc379da174df5f1d9e29a97c7", "Brachio Staff Energy Wave"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_dino_black_unique_ability, "hd_anim_dino_black_unique_ability", "9888bb3521d6ff8831988ebcf71157ec", "Invisibility Dino Ambush"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_dino_black_ultimate_ability, "hd_anim_dino_black_ultimate_ability", "ccd76602e46019195879ebd0e0ca8120", "Brachio Elemental Tempest"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_dino_black_hit_reaction, "hd_anim_dino_black_hit_reaction", "7ff9b2e4d2c2b98efae3fe945d819e5f", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_dino_black_block_reaction, "hd_anim_dino_black_block_reaction", "75a7fa51acbe5b195334dd64f89c853b", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_dino_black_combo_sequence, "hd_anim_dino_black_combo_sequence", "a212b63201fed5b28eb0c960e9eecb41", "Brachio Staff Four-Element Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_dino_black_victory, "hd_anim_dino_black_victory", "02462cae741c8381e4eeb50154cbc5a3", "Dino Black Veteran Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_dino_black_defeat, "hd_anim_dino_black_defeat", "fa95066893e2ebc69530b474cbfbf288", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_dino_black_entrance, "hd_anim_dino_black_entrance", "453e82642cb88df8c77f85a1e8adc0e1", "Brachio Ground-Breaker Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_dino_black_roll_call, "hd_anim_dino_black_roll_call", "536e5eb1a42b9d6ea71df90e77aa5a35", "Brachio Power! Black Dino Ranger Roll Call"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_dino_black_mode_transform, "hd_anim_dino_black_mode_transform", "3409dc5948de5d96e9c95bebb6181dec", "Super Dino Mode Awakening"),
            ),
        )
    }

    val dinoYellowPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "dino_yellow",
            variantId = "classic",
            displayName = "Kira Ford — Yellow Dino Ranger",
            primaryCue = HdVfxCueType.RANGER_SONIC_RING,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_dino_yellow_standard_idle, "hd_anim_dino_yellow_standard_idle", "847f60f5f077e167f7550c8c4010472f", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_dino_yellow_battle_idle, "hd_anim_dino_yellow_battle_idle", "968a752dd3cc472f7e45e3910620b98b", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_dino_yellow_basic_grid_attack, "hd_anim_dino_yellow_basic_grid_attack", "7dc8200f1850e5a7e4d13dfa1fa17634", "Ptera Scream Wave"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_dino_yellow_weapon_attack, "hd_anim_dino_yellow_weapon_attack", "1db7a6f30eae30aa816750d9394868df", "Ptera Grips Twin-Slash"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_dino_yellow_unique_ability, "hd_anim_dino_yellow_unique_ability", "48859ba9e32ff3f2ceada2a284df87e6", "Sonic Acoustic Burst"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_dino_yellow_ultimate_ability, "hd_anim_dino_yellow_ultimate_ability", "b45d5a556b8d4c4e4cd6af77e21f229b", "Ptera Supersonic Finale"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_dino_yellow_hit_reaction, "hd_anim_dino_yellow_hit_reaction", "23e177fcab8725a4b1376a133eb15a31", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_dino_yellow_block_reaction, "hd_anim_dino_yellow_block_reaction", "eea5e72ca2b61ad6972b8a87b5c1aa01", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_dino_yellow_combo_sequence, "hd_anim_dino_yellow_combo_sequence", "f28f68cc4d4c25438197e13f831d1749", "Ptera Grips Aero-Cross Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_dino_yellow_victory, "hd_anim_dino_yellow_victory", "13555b5f5ce0ada22d50497695017b29", "Dino Yellow Ptera Wing Pose"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_dino_yellow_defeat, "hd_anim_dino_yellow_defeat", "1f9b82870dfad3cfd8bef58ee12882d2", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_dino_yellow_entrance, "hd_anim_dino_yellow_entrance", "ea7ecf6bfa535c4fdd50cbb39befc5e0", "Ptera Glide Landing Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_dino_yellow_roll_call, "hd_anim_dino_yellow_roll_call", "9218c5a1a072f4d422581afb64072e4f", "Ptera Power! Yellow Dino Ranger Roll Call"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_dino_yellow_mode_transform, "hd_anim_dino_yellow_mode_transform", "1fd33123fd54ca4ca2f4a46a1dd7cb7d", "Super Dino Mode Awakening"),
            ),
        )
    }

    val dinoWhitePackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "dino_white",
            variantId = "classic",
            displayName = "Trent Fernandez — White Dino Ranger",
            primaryCue = HdVfxCueType.RANGER_LASER_BOLT,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_dino_white_standard_idle, "hd_anim_dino_white_standard_idle", "bca0390c171dc50633a85f6d015d0ceb", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_dino_white_battle_idle, "hd_anim_dino_white_battle_idle", "d87e6392830e5a4096d0cc2440ea9044", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_dino_white_basic_grid_attack, "hd_anim_dino_white_basic_grid_attack", "8348df8a70954ae4de7f61354f322363", "Camouflage Dash Slash"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_dino_white_weapon_attack, "hd_anim_dino_white_weapon_attack", "48f332b1fc00d10546ad817e23341336", "Drago Sword Laser Arrow"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_dino_white_unique_ability, "hd_anim_dino_white_unique_ability", "9bb18a08eac2a5a55bdbafc3b7e33d32", "Laser Arrows Rain"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_dino_white_ultimate_ability, "hd_anim_dino_white_ultimate_ability", "977d140836926f770b1de1986a6a0f0d", "Drago Sword Piercing Finale"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_dino_white_hit_reaction, "hd_anim_dino_white_hit_reaction", "6e0c5c4d9f68cdbc3eb666e6740f7f0f", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_dino_white_block_reaction, "hd_anim_dino_white_block_reaction", "dce509618b06aa3a83c7a9ae15d4a4d7", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_dino_white_combo_sequence, "hd_anim_dino_white_combo_sequence", "95e49a1d2e02ba049417e69dccdc85cc", "Drago Sword Phantom Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_dino_white_victory, "hd_anim_dino_white_victory", "56e4a572af89896d3fdeffbd521755fe", "Dino White Drago Blade Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_dino_white_defeat, "hd_anim_dino_white_defeat", "d60318216c56e93a40a8914c2e4d95e7", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_dino_white_entrance, "hd_anim_dino_white_entrance", "e77a07988c1208db9ae75bfcfb453954", "Camouflage Uncloak Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_dino_white_roll_call, "hd_anim_dino_white_roll_call", "2e0e0bbd92c95f146666c72ae93abe48", "Drago Power! White Dino Ranger Roll Call"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_dino_white_mode_transform, "hd_anim_dino_white_mode_transform", "4272864e483823e328d834919124e69b", "Super Dino Mode Awakening"),
            ),
        )
    }

    val allPackages: Map<String, HdCharacterAnimPackage> by lazy {
        linkedMapOf(
            "mmpr_red" to mmprRedPackage,
            "mmpr_blue" to mmprBluePackage,
            "mmpr_pink" to mmprPinkPackage,
            "mmpr_white" to mmprWhitePackage,
            "mmpr_ninjor" to mmprNinjorPackage,
            "dino_red" to dinoRedPackage,
            "dino_black" to dinoBlackPackage,
            "dino_yellow" to dinoYellowPackage,
            "dino_white" to dinoWhitePackage,
        )
    }
}
