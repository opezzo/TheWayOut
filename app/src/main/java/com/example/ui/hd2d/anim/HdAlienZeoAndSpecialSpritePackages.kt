package com.example.ui.hd2d.anim

import com.example.R
import com.example.ui.hd2d.anim.HdUniversalRangerSheetBuilder.SheetRef

internal object HdAlienZeoAndSpecialSpritePackages {

    val alienWhitePackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "alien_white",
            variantId = "classic",
            displayName = "Delphine — White Aquitar Ranger",
            primaryCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_alien_white_standard_idle, "hd_anim_alien_white_standard_idle", "27b9a23ba6614896bbf71b3f9b1315cb", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_alien_white_battle_idle, "hd_anim_alien_white_battle_idle", "13898929271051bae8a518b6443300e7", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_alien_white_basic_grid_attack, "hd_anim_alien_white_basic_grid_attack", "8e539a9bb0b5f3fd92100b928793fc32", "Aquitian Water Palm"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_alien_white_weapon_attack, "hd_anim_alien_white_weapon_attack", "04fec822f4d7d55c7e27e0d1973488ad", "Aquitian Saber Swift Arc"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_alien_white_unique_ability, "hd_anim_alien_white_unique_ability", "5b13e283237dc4aecd0e0f28d4fadac5", "Hydro-Mist Sanctuary"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_alien_white_ultimate_ability, "hd_anim_alien_white_ultimate_ability", "decdb4c35f90606c643248ceba485156", "Aquitar White Crane Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_alien_white_hit_reaction, "hd_anim_alien_white_hit_reaction", "e71b39fdec4fa8621997e520c1b13005", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_alien_white_block_reaction, "hd_anim_alien_white_block_reaction", "ec4ca48d9dfa53d99782ff624f348b23", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_alien_white_combo_sequence, "hd_anim_alien_white_combo_sequence", "7c9bdd69f86f34578f360ba52100f092", "Aquitian Leader Blade Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_alien_white_victory, "hd_anim_alien_white_victory", "5ac988e21e5a69d33f1afd4bfc4e983a", "White Aquitar Leader Seal"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_alien_white_defeat, "hd_anim_alien_white_defeat", "1e5f1762fe3f131b675df89e8cd4b481", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_alien_white_entrance, "hd_anim_alien_white_entrance", "12ad9c54c648732e99f487ada4dfcfa2", "Hydro-Mist Aquitar Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_alien_white_roll_call, "hd_anim_alien_white_roll_call", "f361b869d6ad5861fe2a0a6b3ed7479f", "White Aquitar Ranger! Roll Call"),
            ),
        )
    }

    val alienRedPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "alien_red",
            variantId = "classic",
            displayName = "Aurico — Red Aquitar Ranger",
            primaryCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_alien_red_standard_idle, "hd_anim_alien_red_standard_idle", "a7552a6f849b5824cd270b8eb94cf982", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_alien_red_battle_idle, "hd_anim_alien_red_battle_idle", "40ceaa3b6c0a8fc2dacfd87ca525eff8", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_alien_red_basic_grid_attack, "hd_anim_alien_red_basic_grid_attack", "d7f5c1d10beb14b5ee9d5ed00e84d60d", "Aquitian Red Dash"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_alien_red_weapon_attack, "hd_anim_alien_red_weapon_attack", "afd59989b0dad650cab9667cbb2f69b0", "Aquitian Saber Flame-Cut"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_alien_red_unique_ability, "hd_anim_alien_red_unique_ability", "c3fb1e167f98d832ea863d19c67a07dc", "Ninja Water Mirage"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_alien_red_ultimate_ability, "hd_anim_alien_red_ultimate_ability", "9c6c05e41c0ba1a386170e98dbf1d653", "Aquitar Crimson Tempest"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_alien_red_hit_reaction, "hd_anim_alien_red_hit_reaction", "9f500a05586c7b983b362b12f58124b2", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_alien_red_block_reaction, "hd_anim_alien_red_block_reaction", "4b14530ba8f90eeabafa37c27ceaa156", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_alien_red_combo_sequence, "hd_anim_alien_red_combo_sequence", "ba4871a6ad9aec18e026c6866f770b64", "Aquitian Red Blitz Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_alien_red_victory, "hd_anim_alien_red_victory", "bd5e4b9d3d14bee6696d6e60d59c8d38", "Red Aquitar Shinobi Pose"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_alien_red_defeat, "hd_anim_alien_red_defeat", "6b47696feb6c31d139d40556b2548f6f", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_alien_red_entrance, "hd_anim_alien_red_entrance", "40544f3151c6827d20ae2853797e9643", "Aquitar Flash-Mist Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_alien_red_roll_call, "hd_anim_alien_red_roll_call", "4bfe3d51d49044773aa55a39b9abccb7", "Red Aquitar Ranger! Roll Call"),
            ),
        )
    }

    val alienBluePackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "alien_blue",
            variantId = "classic",
            displayName = "Cestro — Blue Aquitar Ranger",
            primaryCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_alien_blue_standard_idle, "hd_anim_alien_blue_standard_idle", "2415feddfef998bcc8cd96e5ea01f206", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_alien_blue_battle_idle, "hd_anim_alien_blue_battle_idle", "3029947788b7c870387bebc493e7d43f", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_alien_blue_basic_grid_attack, "hd_anim_alien_blue_basic_grid_attack", "b448a85ddb4c673a66c112fe437ca000", "Hydro-Pulse Bolt"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_alien_blue_weapon_attack, "hd_anim_alien_blue_weapon_attack", "ad3516073146529449d7864b11853ef1", "Aquitian Laser Precision"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_alien_blue_unique_ability, "hd_anim_alien_blue_unique_ability", "72d762bd04ee8f0d11a8463745cdd78b", "Aquitian Tech Surge"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_alien_blue_ultimate_ability, "hd_anim_alien_blue_ultimate_ability", "9473a5d66589b0097caff84fae998f89", "Tidal Vortex Cannon"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_alien_blue_hit_reaction, "hd_anim_alien_blue_hit_reaction", "15fee616cecd593c2dfc2fabe206a9fa", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_alien_blue_block_reaction, "hd_anim_alien_blue_block_reaction", "0c6eb094bdc7150b595e3b9b6cfbffe6", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_alien_blue_combo_sequence, "hd_anim_alien_blue_combo_sequence", "31e6d5a7f46865672431f36add132988", "Aquitian Blue Pulse Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_alien_blue_victory, "hd_anim_alien_blue_victory", "6c42d9eff55bea75a020fc092e8402bd", "Blue Aquitar Tactician Seal"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_alien_blue_defeat, "hd_anim_alien_blue_defeat", "aaac7fbf9e2b4a740e4bb2ad62c71769", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_alien_blue_entrance, "hd_anim_alien_blue_entrance", "354f2e9f001a0e069306e234766d44d1", "Hydro-Bubble Warp Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_alien_blue_roll_call, "hd_anim_alien_blue_roll_call", "aa67c7b02efa211c74e873238562a68d", "Blue Aquitar Ranger! Roll Call"),
            ),
        )
    }

    val alienYellowPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "alien_yellow",
            variantId = "classic",
            displayName = "Tideus — Yellow Aquitar Ranger",
            primaryCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_alien_yellow_standard_idle, "hd_anim_alien_yellow_standard_idle", "a0a0167e13722157c9c943358098f3ca", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_alien_yellow_battle_idle, "hd_anim_alien_yellow_battle_idle", "97be5108094e7aabd963c1ad40050527", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_alien_yellow_basic_grid_attack, "hd_anim_alien_yellow_basic_grid_attack", "c87c7082d005c789f0c59ba471e24e73", "Aquitian Power Kick"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_alien_yellow_weapon_attack, "hd_anim_alien_yellow_weapon_attack", "9bc5a2dd6367c8113c13e773883645d5", "Aquitian Saber Heavy Chop"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_alien_yellow_unique_ability, "hd_anim_alien_yellow_unique_ability", "defe443c7b09e2802d51a8a821916d21", "Tidal Breaker Stomp"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_alien_yellow_ultimate_ability, "hd_anim_alien_yellow_ultimate_ability", "30cef6a98c4c5faa213926b2fd776731", "Yellow Aquitar Shockwave"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_alien_yellow_hit_reaction, "hd_anim_alien_yellow_hit_reaction", "8352744437e3e8874752999e1f830033", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_alien_yellow_block_reaction, "hd_anim_alien_yellow_block_reaction", "e1d734cbe161034dd23f3aaa8cd7c976", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_alien_yellow_combo_sequence, "hd_anim_alien_yellow_combo_sequence", "dc2f3c739638dc8ebba0a028243ff097", "Aquitian Yellow Crusher Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_alien_yellow_victory, "hd_anim_alien_yellow_victory", "ba08edaa7876d4132f62379e942b3423", "Yellow Aquitar Warrior Pose"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_alien_yellow_defeat, "hd_anim_alien_yellow_defeat", "8d2fbb678c8d88f99d2cced9527ea864", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_alien_yellow_entrance, "hd_anim_alien_yellow_entrance", "771e036202a90a3a0752dd397502530d", "Tidal Slam Landing Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_alien_yellow_roll_call, "hd_anim_alien_yellow_roll_call", "19866af28eb2cd35a97da091254ba1b1", "Yellow Aquitar Ranger! Roll Call"),
            ),
        )
    }

    val alienBlackPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "alien_black",
            variantId = "classic",
            displayName = "Corcus — Black Aquitar Ranger",
            primaryCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_alien_black_standard_idle, "hd_anim_alien_black_standard_idle", "09d41744b6c6f59b14a8a95911603344", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_alien_black_battle_idle, "hd_anim_alien_black_battle_idle", "9140a418f91a8e8047e265cd17921487", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_alien_black_basic_grid_attack, "hd_anim_alien_black_basic_grid_attack", "0db528c7355c0a901df2f9daf4ff7a29", "Shadow Mist Cut"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_alien_black_weapon_attack, "hd_anim_alien_black_weapon_attack", "c623c897ce5eaaa624b0bd63a10b6b8d", "Aquitian Saber Night-Edge"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_alien_black_unique_ability, "hd_anim_alien_black_unique_ability", "5a9d84e5d8e67590a4ce81f078a7ee04", "Phantom Water Clone"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_alien_black_ultimate_ability, "hd_anim_alien_black_ultimate_ability", "f8add379520510856b2630391cbb4d6d", "Black Aquitar Eclipse Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_alien_black_hit_reaction, "hd_anim_alien_black_hit_reaction", "19f47e3abc2f49d02735bbff3375e24a", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_alien_black_block_reaction, "hd_anim_alien_black_block_reaction", "1254ac8186ad75084791af873d895bdc", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_alien_black_combo_sequence, "hd_anim_alien_black_combo_sequence", "6aaca39d48f54847913377572df4bd99", "Aquitian Shadow Step Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_alien_black_victory, "hd_anim_alien_black_victory", "79ee50dfb5a207866b79a928865b1c26", "Black Aquitar Silent Seal"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_alien_black_defeat, "hd_anim_alien_black_defeat", "7e27b1c30fa0123bab310f0d2750a3d8", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_alien_black_entrance, "hd_anim_alien_black_entrance", "48a66aae56668c00416bfdbf800d2d8c", "Shadow-Mist Fade Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_alien_black_roll_call, "hd_anim_alien_black_roll_call", "4ed492fbb96655b5d5ab7efc10168e81", "Black Aquitar Ranger! Roll Call"),
            ),
        )
    }

    val zeoGoldPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "zeo_gold",
            variantId = "classic",
            displayName = "Trey of Triforia — Gold Zeo Ranger",
            primaryCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_THUNDER_ARC,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_zeo_gold_standard_idle, "hd_anim_zeo_gold_standard_idle", "234dfa3af9bcd8a591c27d981b9b9b2a", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_zeo_gold_battle_idle, "hd_anim_zeo_gold_battle_idle", "fa528d2814d5ba10afa6665250aca139", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_zeo_gold_basic_grid_attack, "hd_anim_zeo_gold_basic_grid_attack", "92c5504f1243fb0f38e0db447562fa55", "Triforian Pyramid Pulse"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_zeo_gold_weapon_attack, "hd_anim_zeo_gold_weapon_attack", "5d8de9537ced15161ae9f8d9555d7fde", "Golden Power Staff Strike"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_zeo_gold_unique_ability, "hd_anim_zeo_gold_unique_ability", "c9990e3b8d8ccc26b5e122218d528478", "Gold Rush Lightning Burst"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_zeo_gold_ultimate_ability, "hd_anim_zeo_gold_ultimate_ability", "b23e35320fbc688f9e88c85f17d0c549", "Golden Power Staff Triforian Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_zeo_gold_hit_reaction, "hd_anim_zeo_gold_hit_reaction", "ccad1db2879ce2d8f4bc962197be39cd", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_zeo_gold_block_reaction, "hd_anim_zeo_gold_block_reaction", "11e97fc48afdd08b403ff779f7bdca3f", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_zeo_gold_combo_sequence, "hd_anim_zeo_gold_combo_sequence", "8cb7fec2618fc59adbfbe903bdd8dfc0", "Triforian Triple-Form Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_zeo_gold_victory, "hd_anim_zeo_gold_victory", "dff56b05692ce52b384b78da491673b6", "Gold Zeo Pyramid Staff Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_zeo_gold_defeat, "hd_anim_zeo_gold_defeat", "1102551d095646ce99a0bf1460e66a25", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_zeo_gold_entrance, "hd_anim_zeo_gold_entrance", "63bdd9e22be6bdcb41b1f12a0a286772", "Golden Pyramid Beam Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_zeo_gold_roll_call, "hd_anim_zeo_gold_roll_call", "d15005ad7fc5f8df0a9f2708865d8c8c", "Gold Ranger Power! Roll Call"),
            ),
        )
    }

    val zeoAuricPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "zeo_auric",
            variantId = "classic",
            displayName = "Auric the Conqueror",
            primaryCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_zeo_auric_standard_idle, "hd_anim_zeo_auric_standard_idle", "10fd709b70139d1fff23c00150fa3e82", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_zeo_auric_battle_idle, "hd_anim_zeo_auric_battle_idle", "e60c6729d5058dd23db91bda9ea6f2cd", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_zeo_auric_basic_grid_attack, "hd_anim_zeo_auric_basic_grid_attack", "e5c591334ed77d5b6bfb72ae21ae7857", "Tiki Guardian Cleave"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_zeo_auric_weapon_attack, "hd_anim_zeo_auric_weapon_attack", "a2b86e10789741443b7a77858f307c90", "Auric Broadsword Heavy Arc"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_zeo_auric_unique_ability, "hd_anim_zeo_auric_unique_ability", "cac482622b3d71889ccf13947652230c", "Ancient Tiki Radiance"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_zeo_auric_ultimate_ability, "hd_anim_zeo_auric_ultimate_ability", "82da285c60550b0c9673a016d2533e54", "Conqueror's Golden Judgment"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_zeo_auric_hit_reaction, "hd_anim_zeo_auric_hit_reaction", "d261c5145a71fd15f408889c713b6b6e", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_zeo_auric_block_reaction, "hd_anim_zeo_auric_block_reaction", "719d7807e418299ecc46e2a5989386e8", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_zeo_auric_combo_sequence, "hd_anim_zeo_auric_combo_sequence", "d741bd657699b83456dfc9acefed4bb3", "Auric Titan Three-Swing Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_zeo_auric_victory, "hd_anim_zeo_auric_victory", "a99c9a698eccea5b8cc43ef111189b0f", "Auric the Conqueror Victory Crest"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_zeo_auric_defeat, "hd_anim_zeo_auric_defeat", "853d7d9bc40e2d65b997d93c4786dfda", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_zeo_auric_entrance, "hd_anim_zeo_auric_entrance", "32fd09df87ebb4e382f6ebe7016aea93", "Tiki Key Awakening Stomp"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_zeo_auric_roll_call, "hd_anim_zeo_auric_roll_call", "4928f4c2b7b3cef5e4360c4c6ca5a848", "Auric the Conqueror! Roll Call"),
            ),
        )
    }

    val rangerTurtlePackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "ranger_turtle",
            variantId = "classic",
            displayName = "Green Shell Striker",
            primaryCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_ranger_turtle_standard_idle, "hd_anim_ranger_turtle_standard_idle", "d931164ac2d2ce3ee17b23ecfdcb8e79", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_ranger_turtle_battle_idle, "hd_anim_ranger_turtle_battle_idle", "c044f45ee3d21301fab38e64fa1ef796", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_ranger_turtle_basic_grid_attack, "hd_anim_ranger_turtle_basic_grid_attack", "90811c106a35485cd441a567c2c9391e", "Shell Spin Kick"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_ranger_turtle_weapon_attack, "hd_anim_ranger_turtle_weapon_attack", "36725f0baefdb20af91b7509046516a0", "Twin Katana Crossing Slash"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_ranger_turtle_unique_ability, "hd_anim_ranger_turtle_unique_ability", "421925ac745bc264e3484844e56f9cb8", "Sewer-Ninja Smoke Whirl"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_ranger_turtle_ultimate_ability, "hd_anim_ranger_turtle_ultimate_ability", "0016348f66b5bc4c47ade8a023d652d6", "Shell-Shock Cyclone Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_ranger_turtle_hit_reaction, "hd_anim_ranger_turtle_hit_reaction", "ee4fb67ff49f8ca40c39b90e39fc8961", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_ranger_turtle_block_reaction, "hd_anim_ranger_turtle_block_reaction", "ec6588a0688d0e634805e31c64921d58", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_ranger_turtle_combo_sequence, "hd_anim_ranger_turtle_combo_sequence", "392748814640ac4e4f992261c5ca5b83", "Twin-Blade Cowabunga Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_ranger_turtle_victory, "hd_anim_ranger_turtle_victory", "c1ff0bcf98ab42e0bf155d0ae12ca3be", "Green Shell Striker Victory Pose"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_ranger_turtle_defeat, "hd_anim_ranger_turtle_defeat", "de23d22112054c4ae0367252e4e66c35", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_ranger_turtle_entrance, "hd_anim_ranger_turtle_entrance", "57623bc121c0f5763dc3de44f2dce370", "Acrobatic Shell-Flip Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_ranger_turtle_roll_call, "hd_anim_ranger_turtle_roll_call", "ee4a38c6bf8723883cfaf533210894e6", "Shell-Powered Hero! Roll Call"),
            ),
        )
    }

    val dairangerRedPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "dairanger_red",
            variantId = "classic",
            displayName = "RyuuRanger — Squadron Red",
            primaryCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_dairanger_red_standard_idle, "hd_anim_dairanger_red_standard_idle", "5ecf28416fec4676c2c292ce9ac9f251", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_dairanger_red_battle_idle, "hd_anim_dairanger_red_battle_idle", "3d3a197ffd938d7f2701167bc037463f", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_dairanger_red_basic_grid_attack, "hd_anim_dairanger_red_basic_grid_attack", "75111119afd0e04545e1a0ae62df236a", "Heavenly Fire Star Strike"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_dairanger_red_weapon_attack, "hd_anim_dairanger_red_weapon_attack", "8c92a05fc7f1998a52359226cae20deb", "Dairen Rod Spinning Thrust"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_dairanger_red_unique_ability, "hd_anim_dairanger_red_unique_ability", "4772b358959f000076c9169a37bd22e9", "Blazing Dragon Qi Wave"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_dairanger_red_ultimate_ability, "hd_anim_dairanger_red_ultimate_ability", "e9e7dd009d57256b5471711df59d2855", "Heavenly Fire Star Dragon Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_dairanger_red_hit_reaction, "hd_anim_dairanger_red_hit_reaction", "c54feb6295f19bc7268c41ef5bb48c36", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_dairanger_red_block_reaction, "hd_anim_dairanger_red_block_reaction", "6c617626ac9fa8accf1698ad7fa71c1a", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_dairanger_red_combo_sequence, "hd_anim_dairanger_red_combo_sequence", "5f55cf598b832f3c2fa51337bbb75f78", "Dairen Rod Qi-Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_dairanger_red_victory, "hd_anim_dairanger_red_victory", "687c16d0e554e61131fef566e6ea3b8d", "Heavenly Fire Star Martial Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_dairanger_red_defeat, "hd_anim_dairanger_red_defeat", "237b63ff307f49f3b55d1d8264fa75dc", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_dairanger_red_entrance, "hd_anim_dairanger_red_entrance", "1d657ff52163dbc4a16e05fba3fba331", "Dragon Flame Vault Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_dairanger_red_roll_call, "hd_anim_dairanger_red_roll_call", "03c9cd069d3285fb572ee6877278ab3b", "Heavenly Fire Star! Squadron Red Roll Call"),
            ),
        )
    }

    val lostGalaxyPhoenixPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "lost_galaxy_phoenix",
            variantId = "classic",
            displayName = "Karone — Pink Galaxy Ranger",
            primaryCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_lost_galaxy_phoenix_standard_idle, "hd_anim_lost_galaxy_phoenix_standard_idle", "79ad2f3fedf24409f51261cd76c44191", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_lost_galaxy_phoenix_battle_idle, "hd_anim_lost_galaxy_phoenix_battle_idle", "399ccdf1eb2db4a9830dbf0eced7dbb4", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_lost_galaxy_phoenix_basic_grid_attack, "hd_anim_lost_galaxy_phoenix_basic_grid_attack", "ccd8e8c6f022e2cdf9c923b99c76350b", "Wildcat Quasar Slash"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_lost_galaxy_phoenix_weapon_attack, "hd_anim_lost_galaxy_phoenix_weapon_attack", "e31f5e88459e323d97b14690f6273832", "Beta Bow Radiant Arrow"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_lost_galaxy_phoenix_unique_ability, "hd_anim_lost_galaxy_phoenix_unique_ability", "5b363141c2f141cb3ee7058ef2cea5eb", "Phoenix Redemption Flare"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_lost_galaxy_phoenix_ultimate_ability, "hd_anim_lost_galaxy_phoenix_ultimate_ability", "d978b677cf490e2dcbfffd5b6ab613fc", "Beta Bow Galactabeast Finale"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_lost_galaxy_phoenix_hit_reaction, "hd_anim_lost_galaxy_phoenix_hit_reaction", "e4cd4327d4a703f04adc921885a43c39", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_lost_galaxy_phoenix_block_reaction, "hd_anim_lost_galaxy_phoenix_block_reaction", "ba797f957ca6fe114b2c9fc7cb79174c", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_lost_galaxy_phoenix_combo_sequence, "hd_anim_lost_galaxy_phoenix_combo_sequence", "8fcbae111fc5673ee2df9081affc8e9f", "Quasar Saber & Beta Bow Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_lost_galaxy_phoenix_victory, "hd_anim_lost_galaxy_phoenix_victory", "51408d3f681774237966806278236cc0", "Pink Galaxy Ranger Starlight Pose"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_lost_galaxy_phoenix_defeat, "hd_anim_lost_galaxy_phoenix_defeat", "a5bb54084e3ca3c50801dad335432a0f", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_lost_galaxy_phoenix_entrance, "hd_anim_lost_galaxy_phoenix_entrance", "5eed6c0cb166f958f1a69283a1b66c69", "Starlight Leap Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_lost_galaxy_phoenix_roll_call, "hd_anim_lost_galaxy_phoenix_roll_call", "bdb3881b9167539ce75a3793060aef2a", "Go Galactic! Pink Galaxy Ranger Roll Call"),
            ),
        )
    }

    val rangerTitaniumPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "ranger_titanium",
            variantId = "classic",
            displayName = "Ryan Mitchell — Titanium Ranger",
            primaryCue = HdVfxCueType.RANGER_LASER_BOLT,
            weaponCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_ranger_titanium_standard_idle, "hd_anim_ranger_titanium_standard_idle", "48e990419a6b14a5c1994ad2fda53257", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_ranger_titanium_battle_idle, "hd_anim_ranger_titanium_battle_idle", "656d77af90fc78177f85275b6a8188c2", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_ranger_titanium_basic_grid_attack, "hd_anim_ranger_titanium_basic_grid_attack", "51cb253d1f4ea797e10809166e2b97e2", "Titanium Power Bash"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_ranger_titanium_weapon_attack, "hd_anim_ranger_titanium_weapon_attack", "83aa09d1681af23ec209be0a35bd6fce", "Titanium Laser Axe Cleave"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_ranger_titanium_unique_ability, "hd_anim_ranger_titanium_unique_ability", "5164f57d33c474c1b555e4d0f585366d", "Titanium Visor Energy Beam"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_ranger_titanium_ultimate_ability, "hd_anim_ranger_titanium_ultimate_ability", "95902ef4c0b50ce87f42d10f8ab4b276", "Titanium Laser Overdrive Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_ranger_titanium_hit_reaction, "hd_anim_ranger_titanium_hit_reaction", "a447074c5cd4434d20b1a6dc1fcffc6e", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_ranger_titanium_block_reaction, "hd_anim_ranger_titanium_block_reaction", "15d7c5ff5fc5fc8d4c27a2d7ed7a666f", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_ranger_titanium_combo_sequence, "hd_anim_ranger_titanium_combo_sequence", "20afbc784929063efd1cfef1c7851b7f", "Titanium Laser-Axe Breaker Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_ranger_titanium_victory, "hd_anim_ranger_titanium_victory", "8bf5fc81ab403986083fb5fad1b43ab4", "Titanium Ranger Lightspeed Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_ranger_titanium_defeat, "hd_anim_ranger_titanium_defeat", "6b4614727c3ee40b39a8942b65d1d270", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_ranger_titanium_entrance, "hd_anim_ranger_titanium_entrance", "c463a55f6976847db7349dd104f0a552", "Lightspeed Drop-Pod Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_ranger_titanium_roll_call, "hd_anim_ranger_titanium_roll_call", "89b41f4e16b8150bde350c3f8b31faec", "Titanium Power! Lightspeed Roll Call"),
            ),
        )
    }

    val junglePurplePackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "jungle_purple",
            variantId = "classic",
            displayName = "RJ — Jungle Fury Wolf Ranger",
            primaryCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            weaponCue = HdVfxCueType.RANGER_IMPACT_FLASH,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_jungle_purple_standard_idle, "hd_anim_jungle_purple_standard_idle", "7f23fc24b88f2ce8023876e9a97387f9", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_jungle_purple_battle_idle, "hd_anim_jungle_purple_battle_idle", "fbb410965f339e075643303b594127f6", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_jungle_purple_basic_grid_attack, "hd_anim_jungle_purple_basic_grid_attack", "07ae9be33efc3f6bb377d3029412d445", "Muay Thai Knee Blitz"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_jungle_purple_weapon_attack, "hd_anim_jungle_purple_weapon_attack", "fdda597a52387178d22ffc8ea02d2d33", "Wolf Morpher Lunar Fang"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_jungle_purple_unique_ability, "hd_anim_jungle_purple_unique_ability", "5a7bc26db64aaab69748f28fa90c1d40", "Wolf Spirit Howl Surge"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_jungle_purple_ultimate_ability, "hd_anim_jungle_purple_ultimate_ability", "5f828b9c35ae27c7cc49f0683eafa75b", "Wolf Beam Muay Thai Finale"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_jungle_purple_hit_reaction, "hd_anim_jungle_purple_hit_reaction", "c64fa9f1be0603f8504bb404fecbb99f", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_jungle_purple_block_reaction, "hd_anim_jungle_purple_block_reaction", "f0000099ba407ea0c7321022ff7558ef", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_jungle_purple_combo_sequence, "hd_anim_jungle_purple_combo_sequence", "9ef72b219cc1cc2fbcd5b59ff227a6b9", "Pai Zhua Wolf Spirit Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_jungle_purple_victory, "hd_anim_jungle_purple_victory", "f3bc5c7ce5e385f827773aabaae46826", "Wolf Ranger Muay Thai Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_jungle_purple_defeat, "hd_anim_jungle_purple_defeat", "a23ac418e8c4acf1d8127ca9b60faa10", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_jungle_purple_entrance, "hd_anim_jungle_purple_entrance", "d956889b58ca8f2769c39effd7457819", "Wolf Pounce Vault Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_jungle_purple_roll_call, "hd_anim_jungle_purple_roll_call", "20aa6b5546c80c81d2865769692417a4", "With the Courage of a Wolf! Roll Call"),
            ),
        )
    }

    val overdriveBluePackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "overdrive_blue",
            variantId = "classic",
            displayName = "Dax Lo — Blue Overdrive Ranger",
            primaryCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_overdrive_blue_standard_idle, "hd_anim_overdrive_blue_standard_idle", "49db84513c07ce8eda8b025dacc320fb", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_overdrive_blue_battle_idle, "hd_anim_overdrive_blue_battle_idle", "e16d9e70de7ae4cc6d44d706d4bd5370", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_overdrive_blue_basic_grid_attack, "hd_anim_overdrive_blue_basic_grid_attack", "89bc8a897176be925cf2ce880eb7c6f7", "Stunt-Flip Kick"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_overdrive_blue_weapon_attack, "hd_anim_overdrive_blue_weapon_attack", "992e3e770e2d21b27ffa1d9cde11d103", "Drive Vortex Turbine Blast"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_overdrive_blue_unique_ability, "hd_anim_overdrive_blue_unique_ability", "889c4b1404b215fef271532f1df36d1c", "Super-Leap Aerial Strike"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_overdrive_blue_ultimate_ability, "hd_anim_overdrive_blue_ultimate_ability", "184416808afb437a8f8e3fc2e64f3a73", "Drive Vortex Hurricane Finale"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_overdrive_blue_hit_reaction, "hd_anim_overdrive_blue_hit_reaction", "86dcff989b370f57902a548bca73d4c6", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_overdrive_blue_block_reaction, "hd_anim_overdrive_blue_block_reaction", "9d2e347367683167c9fa1c6ec1c2928c", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_overdrive_blue_combo_sequence, "hd_anim_overdrive_blue_combo_sequence", "88e96befde4799349c6579ca105b6003", "Overdrive Stunt-Vortex Chain"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_overdrive_blue_victory, "hd_anim_overdrive_blue_victory", "12bd1503374c549163472beadfda57d3", "Blue Overdrive Stuntman Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_overdrive_blue_defeat, "hd_anim_overdrive_blue_defeat", "3c6d9ce6ea31cc77e9c8a999579eabf9", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_overdrive_blue_entrance, "hd_anim_overdrive_blue_entrance", "8a69ab4be8528460fcb449bda0ae5a58", "Super-Leap Wire-Flip Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_overdrive_blue_roll_call, "hd_anim_overdrive_blue_roll_call", "2fadeb5eb32eed1eb9119724f9bb0921", "Overdrive Accelerate! Blue Ranger Roll Call"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_overdrive_blue_mode_transform, "hd_anim_overdrive_blue_mode_transform", "2aaccff7210fd2a0cb795fad40385859", "Sentinel Knight Battlizer Fusion"),
            ),
        )
    }

    val rangerPhantomPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "ranger_phantom",
            variantId = "classic",
            displayName = "Phantom Ranger — Eltarian Guardian",
            primaryCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_ranger_phantom_standard_idle, "hd_anim_ranger_phantom_standard_idle", "3ce86a5bdae420cc9f2836ed2d0dfc2b", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_ranger_phantom_battle_idle, "hd_anim_ranger_phantom_battle_idle", "54e28bdc1e90745f86321f571ce740e8", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_ranger_phantom_basic_grid_attack, "hd_anim_ranger_phantom_basic_grid_attack", "5c575c5f49a0a2960ca32a93e000502c", "Power Ruby Pulse"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_ranger_phantom_weapon_attack, "hd_anim_ranger_phantom_weapon_attack", "cef43768f3f5c7b6144b2a201134b5d1", "Phantom Laser Precision Shot"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_ranger_phantom_unique_ability, "hd_anim_ranger_phantom_unique_ability", "78fac2094fd2859739337f4ad31f9bce", "Eltarian Optical Ambush"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_ranger_phantom_ultimate_ability, "hd_anim_ranger_phantom_ultimate_ability", "0bee9081a1106be469d4596cadb2623d", "Power Ruby Overcharge Finisher"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_ranger_phantom_hit_reaction, "hd_anim_ranger_phantom_hit_reaction", "f4e1e437e6175edc70361d8296089fde", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_ranger_phantom_block_reaction, "hd_anim_ranger_phantom_block_reaction", "30f8b2485766f52cfc8ea9876c7eabc3", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_ranger_phantom_combo_sequence, "hd_anim_ranger_phantom_combo_sequence", "9c5de8fa4ce2106ae4659aa8c9623a00", "Phantom Phase-Shot Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_ranger_phantom_victory, "hd_anim_ranger_phantom_victory", "393bb28aa84e46fe22b7c3221fc0642d", "Phantom Ranger Silent Crest"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_ranger_phantom_defeat, "hd_anim_ranger_phantom_defeat", "91151e0653aa3db14582f5d42c4dbf36", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_ranger_phantom_entrance, "hd_anim_ranger_phantom_entrance", "87dde3f9d1590c32d2a014a715fb3553", "Eltarian Optical Phase-In"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_ranger_phantom_roll_call, "hd_anim_ranger_phantom_roll_call", "065da79f4d9671499ba2bbec3c840e92", "Phantom Ranger! Eltarian Guardian Roll Call"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_ranger_phantom_mode_transform, "hd_anim_ranger_phantom_mode_transform", "fed355223dc87b24517344c7822f904c", "Optical Invisibility Cloak"),
            ),
        )
    }

    val mysticGoldPackage: HdCharacterAnimPackage by lazy {
        HdUniversalRangerSheetBuilder.buildFullPackage(
            entityId = "mystic_gold",
            variantId = "classic",
            displayName = "Daggeron — Solaris Knight",
            primaryCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            sheets = linkedMapOf(
                HdRangerAnimState.STANDARD_IDLE to SheetRef(R.drawable.hd_anim_mystic_gold_standard_idle, "hd_anim_mystic_gold_standard_idle", "cd6fd0e808f8ee61d132161532099d5b", "Standard Idle"),
                HdRangerAnimState.BATTLE_IDLE to SheetRef(R.drawable.hd_anim_mystic_gold_battle_idle, "hd_anim_mystic_gold_battle_idle", "c586c06943036f005729c41e15378d4e", "Battle-Ready Idle"),
                HdRangerAnimState.BASIC_GRID_ATTACK to SheetRef(R.drawable.hd_anim_mystic_gold_basic_grid_attack, "hd_anim_mystic_gold_basic_grid_attack", "6cf78f60539d7ff03ac17c8d9ff7e149", "Solaris Knight Martial Strike"),
                HdRangerAnimState.WEAPON_ATTACK to SheetRef(R.drawable.hd_anim_mystic_gold_weapon_attack, "hd_anim_mystic_gold_weapon_attack", "dd48412755f80b8e997eeb96a60ea645", "Laser Lamp Radiant Blast"),
                HdRangerAnimState.UNIQUE_ABILITY to SheetRef(R.drawable.hd_anim_mystic_gold_unique_ability, "hd_anim_mystic_gold_unique_ability", "7e7e948f38a33be7e2a3f91bb9dbb356", "Jenji Shining Attack"),
                HdRangerAnimState.ULTIMATE_ABILITY to SheetRef(R.drawable.hd_anim_mystic_gold_ultimate_ability, "hd_anim_mystic_gold_ultimate_ability", "4f12c73804d6654a70bdf06974973daf", "Solaris Ascension Beam"),
                HdRangerAnimState.HIT_REACTION to SheetRef(R.drawable.hd_anim_mystic_gold_hit_reaction, "hd_anim_mystic_gold_hit_reaction", "f79324c8caddd0a0e070a6c494c70916", "Hit Reaction"),
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_mystic_gold_block_reaction, "hd_anim_mystic_gold_block_reaction", "f49c9aca396ac541eeb8bf416dc59204", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_mystic_gold_combo_sequence, "hd_anim_mystic_gold_combo_sequence", "abab405c1f75cbe6720ab0dfad9be746", "Laser Lamp & Solaris Seal Combo"),
                HdRangerAnimState.VICTORY to SheetRef(R.drawable.hd_anim_mystic_gold_victory, "hd_anim_mystic_gold_victory", "f19d07dfe555810098d00b3c25f892f2", "Solaris Knight Golden Salute"),
                HdRangerAnimState.DEFEAT to SheetRef(R.drawable.hd_anim_mystic_gold_defeat, "hd_anim_mystic_gold_defeat", "5d51ec9fb90e57f3cb39f31627e79c72", "Defeat"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_mystic_gold_entrance, "hd_anim_mystic_gold_entrance", "6dcb355bd44048b73e3db0a0f02c86de", "Solaris Sun-Beam Materialization"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_mystic_gold_roll_call, "hd_anim_mystic_gold_roll_call", "e65d727230e0ab3270e1cd7380eb0f2a", "Power of the Sun! Solaris Knight Roll Call"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_mystic_gold_mode_transform, "hd_anim_mystic_gold_mode_transform", "a55b726e375f6be6ea795589fa550c29", "Ancient Mystic Mode Awakening"),
            ),
        )
    }

    val allPackages: Map<String, HdCharacterAnimPackage> by lazy {
        linkedMapOf(
            "alien_white" to alienWhitePackage,
            "alien_red" to alienRedPackage,
            "alien_blue" to alienBluePackage,
            "alien_yellow" to alienYellowPackage,
            "alien_black" to alienBlackPackage,
            "zeo_gold" to zeoGoldPackage,
            "zeo_auric" to zeoAuricPackage,
            "ranger_turtle" to rangerTurtlePackage,
            "dairanger_red" to dairangerRedPackage,
            "lost_galaxy_phoenix" to lostGalaxyPhoenixPackage,
            "ranger_titanium" to rangerTitaniumPackage,
            "jungle_purple" to junglePurplePackage,
            "overdrive_blue" to overdriveBluePackage,
            "ranger_phantom" to rangerPhantomPackage,
            "mystic_gold" to mysticGoldPackage,
        )
    }
}
