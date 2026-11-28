package com.example.ui.hd2d.anim

import com.example.R

/**
 * Authoritative HD Sprite-Sheet Animation Packages for the approved Ninja Storm Thunder Academy roster:
 *   1. Crimson Thunder Ranger (`ninja_crimson` — 9 sequences, 116 frames)
 *   2. Navy Thunder Ranger (`ninja_navy` — 9 sequences, 116 frames)
 *   3. Crimson Beetle Zord (`zord_crimson_beetle` — 10 sequences, 120 frames)
 *   4. Navy Beetle Zord (`zord_navy_beetle` — 10 sequences, 120 frames)
 *   5. Thunder Megazord (`combo_ninja_thunder_megazord` — 10 sequences, 120 frames)
 *
 * Built to the exact MMPR Green Ranger (`mmpr_green`) & Dragonzord (`zord_dragonzord`) standard:
 * uniform 256×256 cells, ground-line pinning (y = 236/256 Rangers, y = 238/256 Zords & Megazords),
 * pure RGBA transparency, 3/4 view facing RIGHT, and authentic move/VFX cue choreography.
 */
internal object HdThunderSpritePackages {
    private const val CELL_PX = 256

    val ninjaCrimsonPackage: HdCharacterAnimPackage = buildThunderRangerPackage(
        entityId = "ninja_crimson",
        displayName = "Crimson Thunder Ranger",
        sourceMastersDirectory = "hd_anim_sources/ninja_crimson",
        basicAttackName = "Horned Beetle Charge",
        weaponAttackName = "Crimson Blaster Salvo",
        uniqueAbilityName = "Crimson Thunder Horn Cataclysm",
        ultimateAbilityName = "Thunder Academy Crimson Cataclysm",
        idleAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_crimson_idle,
            resourceName = "hd_anim_ninja_crimson_idle",
            md5Hash = "80646c03b270431835ea115b1a936963",
            atlasWidthPx = 1024,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 2,
            frameCount = 8,
        ),
        battleIdleAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_crimson_battle_idle,
            resourceName = "hd_anim_ninja_crimson_battle_idle",
            md5Hash = "df57e62221c1d9fa65e5ace57b6232cb",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
        basicAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_crimson_basic_attack,
            resourceName = "hd_anim_ninja_crimson_basic_attack",
            md5Hash = "a340a0360550854d7ef81ae228cb40e6",
            atlasWidthPx = 1024,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 3,
            frameCount = 12,
        ),
        weaponAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_crimson_weapon_attack,
            resourceName = "hd_anim_ninja_crimson_weapon_attack",
            md5Hash = "faf10fda658c775e5c84f97ea8041a36",
            atlasWidthPx = 1024,
            atlasHeightPx = 1024,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 4,
            frameCount = 16,
        ),
        uniqueAbilityAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_crimson_unique_ability,
            resourceName = "hd_anim_ninja_crimson_unique_ability",
            md5Hash = "d9473dc1c074aa068355b71e6a8019af",
            atlasWidthPx = 1536,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 6,
            rows = 3,
            frameCount = 18,
        ),
        ultimateAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_crimson_ultimate,
            resourceName = "hd_anim_ninja_crimson_ultimate",
            md5Hash = "dd60aa0d1612c8a5a9bdac574c6926f6",
            atlasWidthPx = 1536,
            atlasHeightPx = 1024,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 6,
            rows = 4,
            frameCount = 24,
        ),
        hitAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_crimson_hit,
            resourceName = "hd_anim_ninja_crimson_hit",
            md5Hash = "ef6fe87ddb39d745717256b4c94d1dba",
            atlasWidthPx = 768,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 3,
            rows = 2,
            frameCount = 6,
        ),
        victoryAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_crimson_victory,
            resourceName = "hd_anim_ninja_crimson_victory",
            md5Hash = "8b8784e1ddf6d4b5ca01e04d3ce9b8e9",
            atlasWidthPx = 1024,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 3,
            frameCount = 12,
        ),
        defeatAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_crimson_defeat,
            resourceName = "hd_anim_ninja_crimson_defeat",
            md5Hash = "4b933d48d6436a8f6159e7e8b2a0cd5a",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
    )

    val ninjaNavyPackage: HdCharacterAnimPackage = buildThunderRangerPackage(
        entityId = "ninja_navy",
        displayName = "Navy Thunder Ranger",
        sourceMastersDirectory = "hd_anim_sources/ninja_navy",
        basicAttackName = "Navy Antler Crusher",
        weaponAttackName = "Thunder Staff Spark",
        uniqueAbilityName = "Megavolt Stag Tempest",
        ultimateAbilityName = "Thunder Academy Navy Tempest",
        idleAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_navy_idle,
            resourceName = "hd_anim_ninja_navy_idle",
            md5Hash = "7462e95e3329ac8ee796b01eab104e91",
            atlasWidthPx = 1024,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 2,
            frameCount = 8,
        ),
        battleIdleAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_navy_battle_idle,
            resourceName = "hd_anim_ninja_navy_battle_idle",
            md5Hash = "d8d2b4f2ca05ed7dc3ae99d7e5d404b6",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
        battleIdleSparkAnchorX = 0.25f,
        battleIdleSparkAnchorY = 0.34f,
        basicAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_navy_basic_attack,
            resourceName = "hd_anim_ninja_navy_basic_attack",
            md5Hash = "ff515a413d3ee678700e339db30b791d",
            atlasWidthPx = 1024,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 3,
            frameCount = 12,
        ),
        weaponAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_navy_weapon_attack,
            resourceName = "hd_anim_ninja_navy_weapon_attack",
            md5Hash = "e6305e81c48cbc2658cfcb706b485db0",
            atlasWidthPx = 1024,
            atlasHeightPx = 1024,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 4,
            frameCount = 16,
        ),
        uniqueAbilityAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_navy_unique_ability,
            resourceName = "hd_anim_ninja_navy_unique_ability",
            md5Hash = "eb50d4ac59a1fab649ec26551c259ac3",
            atlasWidthPx = 1536,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 6,
            rows = 3,
            frameCount = 18,
        ),
        ultimateAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_navy_ultimate,
            resourceName = "hd_anim_ninja_navy_ultimate",
            md5Hash = "85f3ae1dcff7334e0dde804c3f2c6d74",
            atlasWidthPx = 1536,
            atlasHeightPx = 1024,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 6,
            rows = 4,
            frameCount = 24,
        ),
        hitAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_navy_hit,
            resourceName = "hd_anim_ninja_navy_hit",
            md5Hash = "e6fcaa52bcd37bf447b581b4d1c8635a",
            atlasWidthPx = 768,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 3,
            rows = 2,
            frameCount = 6,
        ),
        victoryAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_navy_victory,
            resourceName = "hd_anim_ninja_navy_victory",
            md5Hash = "f399e35cabf6758280005d84008a54a8",
            atlasWidthPx = 1024,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 3,
            frameCount = 12,
        ),
        defeatAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_ninja_navy_defeat,
            resourceName = "hd_anim_ninja_navy_defeat",
            md5Hash = "751e961247a31a34b82843dc0dd95b46",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
    )

    val crimsonBeetleZordPackage: HdCharacterAnimPackage = buildThunderZordPackage(
        entityId = "zord_crimson_beetle",
        entityClass = HdEntityClass.ZORD,
        displayName = "Crimson Beetle Zord",
        sourceMastersDirectory = "hd_anim_sources/zord_crimson_beetle",
        referenceScale = 1.12f,
        walkName = "Armored Tread Advance",
        basicAttackName = "Rotary Cannon Salvo",
        tailAttackName = "Hexapod Horn Lunge",
        drillAttackName = "Crimson Horn Ram",
        specialAttackName = "Twin Thunder Laser Overdrive",
        idleAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_crimson_beetle_idle,
            resourceName = "hd_anim_zord_crimson_beetle_idle",
            md5Hash = "496176f563cb0acb3e6996b6f5e8d7a4",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
        battleStanceAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_crimson_beetle_battle_stance,
            resourceName = "hd_anim_zord_crimson_beetle_battle_stance",
            md5Hash = "d2035f6e187a6f51a01d8db97edb0b83",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
        walkAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_crimson_beetle_walk,
            resourceName = "hd_anim_zord_crimson_beetle_walk",
            md5Hash = "d4852769f806016fd87141d075311637",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
        basicAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_crimson_beetle_basic_attack,
            resourceName = "hd_anim_zord_crimson_beetle_basic_attack",
            md5Hash = "fcd6837b8c8209ccfdefbc5d2a6691e7",
            atlasWidthPx = 1024,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 3,
            frameCount = 12,
        ),
        tailAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_crimson_beetle_tail_attack,
            resourceName = "hd_anim_zord_crimson_beetle_tail_attack",
            md5Hash = "987d2e4d9c3b96f1b54e823071064bfb",
            atlasWidthPx = 1024,
            atlasHeightPx = 1024,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 4,
            frameCount = 14,
        ),
        drillAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_crimson_beetle_drill_attack,
            resourceName = "hd_anim_zord_crimson_beetle_drill_attack",
            md5Hash = "21ef62939f6371abd59ab1208fb74943",
            atlasWidthPx = 1024,
            atlasHeightPx = 1024,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 4,
            frameCount = 16,
        ),
        specialAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_crimson_beetle_special_attack,
            resourceName = "hd_anim_zord_crimson_beetle_special_attack",
            md5Hash = "a735eea0637c61acb12412a62f651312",
            atlasWidthPx = 1536,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 6,
            rows = 3,
            frameCount = 18,
        ),
        hitAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_crimson_beetle_hit,
            resourceName = "hd_anim_zord_crimson_beetle_hit",
            md5Hash = "993c264a693c3a74eec3b676cd078fa7",
            atlasWidthPx = 1024,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 2,
            frameCount = 8,
        ),
        victoryAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_crimson_beetle_victory,
            resourceName = "hd_anim_zord_crimson_beetle_victory",
            md5Hash = "9868d973a1cff63a9879b45a41227cf0",
            atlasWidthPx = 1024,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 3,
            frameCount = 12,
        ),
        defeatAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_crimson_beetle_defeat,
            resourceName = "hd_anim_zord_crimson_beetle_defeat",
            md5Hash = "9dfa7596bbb295da27d201f334a31273",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
    )

    val navyBeetleZordPackage: HdCharacterAnimPackage = buildThunderZordPackage(
        entityId = "zord_navy_beetle",
        entityClass = HdEntityClass.ZORD,
        displayName = "Navy Beetle Zord",
        sourceMastersDirectory = "hd_anim_sources/zord_navy_beetle",
        referenceScale = 1.12f,
        walkName = "Heavy Wheeled Siege Roll",
        basicAttackName = "Stag Horn Lightning Volley",
        tailAttackName = "Cobalt Carapace Lock",
        drillAttackName = "Navy Stag Pincer Clamp",
        specialAttackName = "Megavolt Dorsal Siege",
        idleAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_navy_beetle_idle,
            resourceName = "hd_anim_zord_navy_beetle_idle",
            md5Hash = "0bbfec7b3078f8b0ea7c6ebc04577528",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
        battleStanceAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_navy_beetle_battle_stance,
            resourceName = "hd_anim_zord_navy_beetle_battle_stance",
            md5Hash = "abadf1090054e52826bc09bed8b080e1",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
        walkAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_navy_beetle_walk,
            resourceName = "hd_anim_zord_navy_beetle_walk",
            md5Hash = "c22402d08d4e62c22463bd073c1cb681",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
        basicAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_navy_beetle_basic_attack,
            resourceName = "hd_anim_zord_navy_beetle_basic_attack",
            md5Hash = "7fc72befee2a8d14b4af4c63f9a2a028",
            atlasWidthPx = 1024,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 3,
            frameCount = 12,
        ),
        tailAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_navy_beetle_tail_attack,
            resourceName = "hd_anim_zord_navy_beetle_tail_attack",
            md5Hash = "9424d3e3f18c87d3e6142ea324a5136e",
            atlasWidthPx = 1024,
            atlasHeightPx = 1024,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 4,
            frameCount = 14,
        ),
        drillAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_navy_beetle_drill_attack,
            resourceName = "hd_anim_zord_navy_beetle_drill_attack",
            md5Hash = "18ef824bf116773d1b5629a6a27a3d60",
            atlasWidthPx = 1024,
            atlasHeightPx = 1024,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 4,
            frameCount = 16,
        ),
        specialAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_navy_beetle_special_attack,
            resourceName = "hd_anim_zord_navy_beetle_special_attack",
            md5Hash = "addce8fbe2bceb1efcb8db66cf1f7629",
            atlasWidthPx = 1536,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 6,
            rows = 3,
            frameCount = 18,
        ),
        hitAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_navy_beetle_hit,
            resourceName = "hd_anim_zord_navy_beetle_hit",
            md5Hash = "5db52579f30d25d39ce6d6548ed86ecb",
            atlasWidthPx = 1024,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 2,
            frameCount = 8,
        ),
        victoryAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_navy_beetle_victory,
            resourceName = "hd_anim_zord_navy_beetle_victory",
            md5Hash = "7de28877d4cc7bacbc3ec4766b551b27",
            atlasWidthPx = 1024,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 3,
            frameCount = 12,
        ),
        defeatAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_zord_navy_beetle_defeat,
            resourceName = "hd_anim_zord_navy_beetle_defeat",
            md5Hash = "fadb1d7930742abbc9fc503e65ef8630",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
    )

    val thunderMegazordPackage: HdCharacterAnimPackage = buildThunderZordPackage(
        entityId = "combo_ninja_thunder_megazord",
        entityClass = HdEntityClass.MEGAZORD,
        displayName = "Thunder Megazord",
        sourceMastersDirectory = "hd_anim_sources/combo_ninja_thunder_megazord",
        referenceScale = 1.20f,
        walkName = "Thunder Titan Stride",
        basicAttackName = "Twin Beetle Megavolt Barrage",
        tailAttackName = "Stag Pincer Carapace Crush",
        drillAttackName = "Thunder Horn Crusher",
        specialAttackName = "Thunder Storm Beetle Cleave!",
        idleAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_combo_ninja_thunder_megazord_idle,
            resourceName = "hd_anim_combo_ninja_thunder_megazord_idle",
            md5Hash = "45605827c740d22225937a85c035fceb",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
        battleStanceAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_combo_ninja_thunder_megazord_battle_stance,
            resourceName = "hd_anim_combo_ninja_thunder_megazord_battle_stance",
            md5Hash = "3c7d48b84cd8a1eec829e11669124e4c",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
        walkAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_combo_ninja_thunder_megazord_walk,
            resourceName = "hd_anim_combo_ninja_thunder_megazord_walk",
            md5Hash = "f01bac1cbfe26a5620615c00c7b17a6a",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
        basicAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_combo_ninja_thunder_megazord_basic_attack,
            resourceName = "hd_anim_combo_ninja_thunder_megazord_basic_attack",
            md5Hash = "265de4604a53a43ac3972c2ce63907c9",
            atlasWidthPx = 1024,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 3,
            frameCount = 12,
        ),
        tailAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_combo_ninja_thunder_megazord_tail_attack,
            resourceName = "hd_anim_combo_ninja_thunder_megazord_tail_attack",
            md5Hash = "d6329e2c57526d5fac2bf2e7be5e6d90",
            atlasWidthPx = 1024,
            atlasHeightPx = 1024,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 4,
            frameCount = 14,
        ),
        drillAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_combo_ninja_thunder_megazord_drill_attack,
            resourceName = "hd_anim_combo_ninja_thunder_megazord_drill_attack",
            md5Hash = "d74b79d0c4ee06f43efd242d5797cc86",
            atlasWidthPx = 1024,
            atlasHeightPx = 1024,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 4,
            frameCount = 16,
        ),
        specialAttackAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_combo_ninja_thunder_megazord_special_attack,
            resourceName = "hd_anim_combo_ninja_thunder_megazord_special_attack",
            md5Hash = "58b7aa51f385e32838cef1d01d9f1cda",
            atlasWidthPx = 1536,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 6,
            rows = 3,
            frameCount = 18,
        ),
        hitAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_combo_ninja_thunder_megazord_hit,
            resourceName = "hd_anim_combo_ninja_thunder_megazord_hit",
            md5Hash = "3fe47b6e520b79a1c14f0385d39de33a",
            atlasWidthPx = 1024,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 2,
            frameCount = 8,
        ),
        victoryAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_combo_ninja_thunder_megazord_victory,
            resourceName = "hd_anim_combo_ninja_thunder_megazord_victory",
            md5Hash = "cd3fbdc1f44bc3da09a34550a932a264",
            atlasWidthPx = 1024,
            atlasHeightPx = 768,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 4,
            rows = 3,
            frameCount = 12,
        ),
        defeatAtlas = HdAtlasSheetMeta(
            drawableRes = R.drawable.hd_anim_combo_ninja_thunder_megazord_defeat,
            resourceName = "hd_anim_combo_ninja_thunder_megazord_defeat",
            md5Hash = "dda547e9295cebeceeae6258dad2a69e",
            atlasWidthPx = 1280,
            atlasHeightPx = 512,
            cellWidthPx = CELL_PX,
            cellHeightPx = CELL_PX,
            columns = 5,
            rows = 2,
            frameCount = 10,
        ),
    )

    private fun buildThunderRangerPackage(
        entityId: String,
        displayName: String,
        sourceMastersDirectory: String,
        basicAttackName: String,
        weaponAttackName: String,
        uniqueAbilityName: String,
        ultimateAbilityName: String,
        idleAtlas: HdAtlasSheetMeta,
        battleIdleAtlas: HdAtlasSheetMeta,
        basicAttackAtlas: HdAtlasSheetMeta,
        weaponAttackAtlas: HdAtlasSheetMeta,
        uniqueAbilityAtlas: HdAtlasSheetMeta,
        ultimateAtlas: HdAtlasSheetMeta,
        hitAtlas: HdAtlasSheetMeta,
        victoryAtlas: HdAtlasSheetMeta,
        defeatAtlas: HdAtlasSheetMeta,
        battleIdleSparkAnchorX: Float = 0.30f,
        battleIdleSparkAnchorY: Float = 0.44f,
    ): HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = entityId,
        entityClass = HdEntityClass.RANGER,
        variantId = "classic",
        displayName = displayName,
        pivot = HdPivotPoint(
            normalizedX = 0.50f,
            normalizedY = 236f / 256f,
            groundAlignY = 236f / 256f,
            referenceScale = 1.08f,
        ),
        defaultIdleStateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
        defaultCombatIdleStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
        sourceMastersDirectory = sourceMastersDirectory,
        sequences = linkedMapOf(
            HdRangerAnimState.STANDARD_IDLE.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.STANDARD_IDLE.stateKey,
                displayName = "Standard Idle",
                atlas = idleAtlas,
                nominalFps = 8f,
                frames = List(8) { idx -> HdAnimFrameMeta(frameIndex = idx, durationMs = 125) },
                looping = true,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = rangerInterruptibleTransitions(),
            ),
            HdRangerAnimState.BATTLE_IDLE.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                displayName = "Battle-Ready Idle",
                atlas = battleIdleAtlas,
                nominalFps = 11f,
                frames = List(10) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx == 0 || idx == 5) 105 else 85,
                        vfxCue = if (idx == 4 || idx == 9) HdVfxCueType.RANGER_GRID_SPARK else HdVfxCueType.NONE,
                        vfxAnchorX = battleIdleSparkAnchorX,
                        vfxAnchorY = battleIdleSparkAnchorY,
                        vfxIntensity = if (idx == 4 || idx == 9) 0.42f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = rangerInterruptibleTransitions(),
            ),
            HdRangerAnimState.BASIC_GRID_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.BASIC_GRID_ATTACK.stateKey,
                displayName = basicAttackName,
                atlas = basicAttackAtlas,
                nominalFps = 15f,
                frames = listOf(
                    HdAnimFrameMeta(0, 75),
                    HdAnimFrameMeta(1, 80),
                    HdAnimFrameMeta(2, 60),
                    HdAnimFrameMeta(3, 55, HdVfxCueType.RANGER_GRID_SPARK, 0.72f, 0.56f, 0.55f),
                    HdAnimFrameMeta(4, 55, HdVfxCueType.RANGER_GRID_SPARK, 0.78f, 0.52f, 0.85f),
                    HdAnimFrameMeta(5, 75, HdVfxCueType.RANGER_IMPACT_FLASH, 0.82f, 0.48f, 1.00f, isImpactFrame = true),
                    HdAnimFrameMeta(6, 70, HdVfxCueType.RANGER_GRID_SPARK, 0.80f, 0.50f, 0.85f, isImpactFrame = true),
                    HdAnimFrameMeta(7, 65, HdVfxCueType.RANGER_GRID_SPARK, 0.76f, 0.54f, 0.55f),
                    HdAnimFrameMeta(8, 65),
                    HdAnimFrameMeta(9, 70),
                    HdAnimFrameMeta(10, 75),
                    HdAnimFrameMeta(11, 80),
                ),
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = rangerAttackTransitions(),
            ),
            HdRangerAnimState.WEAPON_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.WEAPON_ATTACK.stateKey,
                displayName = weaponAttackName,
                atlas = weaponAttackAtlas,
                nominalFps = 16f,
                frames = List(16) { idx ->
                    val dur = when (idx) {
                        in 0..2 -> 70
                        in 5..8 -> 55
                        else -> 65
                    }
                    val cue = when (idx) {
                        in 4..10 -> HdVfxCueType.RANGER_WEAPON_SLASH
                        else -> HdVfxCueType.NONE
                    }
                    val intensity = when (idx) {
                        6, 7 -> 1.0f
                        5, 8 -> 0.80f
                        4, 9, 10 -> 0.48f
                        else -> 0f
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.78f,
                        vfxAnchorY = 0.40f,
                        vfxIntensity = intensity,
                        isImpactFrame = idx == 6 || idx == 7,
                    )
                },
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = rangerAttackTransitions(),
            ),
            HdRangerAnimState.UNIQUE_ABILITY.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.UNIQUE_ABILITY.stateKey,
                displayName = uniqueAbilityName,
                atlas = uniqueAbilityAtlas,
                nominalFps = 14f,
                frames = List(18) { idx ->
                    val dur = when (idx) {
                        in 3..12 -> 75
                        in 13..15 -> 65
                        else -> 70
                    }
                    val cue = when {
                        idx in 3..13 -> HdVfxCueType.RANGER_MELODY_WAVE
                        idx in 14..15 -> HdVfxCueType.RANGER_WEAPON_SLASH
                        else -> HdVfxCueType.NONE
                    }
                    val intensity = when {
                        idx in 5..11 -> 0.95f
                        idx in 3..4 || idx in 12..15 -> 0.55f
                        else -> 0f
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.68f,
                        vfxAnchorY = 0.42f,
                        vfxIntensity = intensity,
                        isImpactFrame = idx == 8 || idx == 11,
                    )
                },
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = rangerAttackTransitions(),
            ),
            HdRangerAnimState.ULTIMATE_ABILITY.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.ULTIMATE_ABILITY.stateKey,
                displayName = ultimateAbilityName,
                atlas = ultimateAtlas,
                nominalFps = 16f,
                frames = List(24) { idx ->
                    val dur = when (idx) {
                        in 0..3 -> 70
                        in 4..11 -> 65
                        in 12..18 -> 55
                        in 19..21 -> 60
                        else -> 75
                    }
                    val cue = when (idx) {
                        in 4..11 -> HdVfxCueType.RANGER_MELODY_WAVE
                        in 12..21 -> HdVfxCueType.RANGER_RESONANCE_SURGE
                        else -> HdVfxCueType.NONE
                    }
                    val intensity = when (idx) {
                        in 13..19 -> 1.0f
                        in 6..12, 20, 21 -> 0.78f
                        4, 5 -> 0.45f
                        else -> 0f
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = if (idx <= 11) 0.64f else 0.78f,
                        vfxAnchorY = if (idx <= 11) 0.44f else 0.46f,
                        vfxIntensity = intensity,
                        isImpactFrame = idx == 14 || idx == 15 || idx == 19,
                    )
                },
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = listOf(
                    HdAnimTransitionRule(HdRangerAnimState.DEFEAT.stateKey, true, 0f),
                    HdAnimTransitionRule(HdRangerAnimState.BATTLE_IDLE.stateKey, true, 0.90f),
                ),
            ),
            HdRangerAnimState.HIT_REACTION.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.HIT_REACTION.stateKey,
                displayName = "Hit Reaction",
                atlas = hitAtlas,
                nominalFps = 14f,
                frames = listOf(
                    HdAnimFrameMeta(0, 65, HdVfxCueType.RANGER_IMPACT_FLASH, 0.50f, 0.48f, 1.0f, isImpactFrame = true),
                    HdAnimFrameMeta(1, 80, HdVfxCueType.RANGER_IMPACT_FLASH, 0.48f, 0.50f, 0.7f),
                    HdAnimFrameMeta(2, 85),
                    HdAnimFrameMeta(3, 75),
                    HdAnimFrameMeta(4, 70),
                    HdAnimFrameMeta(5, 70),
                ),
                looping = false,
                nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = rangerInterruptibleTransitions(),
            ),
            HdRangerAnimState.VICTORY.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.VICTORY.stateKey,
                displayName = "Victory Salute",
                atlas = victoryAtlas,
                nominalFps = 10f,
                frames = List(12) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx >= 5) 110 else 85,
                        vfxCue = if (idx in 4..10) HdVfxCueType.RANGER_VICTORY_SHINE else HdVfxCueType.NONE,
                        vfxAnchorX = 0.30f,
                        vfxAnchorY = 0.24f,
                        vfxIntensity = if (idx in 5..9) 0.90f else if (idx == 4 || idx == 10) 0.50f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = listOf(
                    HdAnimTransitionRule(HdRangerAnimState.STANDARD_IDLE.stateKey, true, 0f),
                ),
            ),
            HdRangerAnimState.DEFEAT.stateKey to HdAnimSequenceMeta(
                stateKey = HdRangerAnimState.DEFEAT.stateKey,
                displayName = "Defeat",
                atlas = defeatAtlas,
                nominalFps = 10f,
                frames = List(10) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx <= 2) 80 else 115,
                        vfxCue = if (idx == 0) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE,
                        vfxAnchorX = 0.50f,
                        vfxAnchorY = 0.52f,
                        vfxIntensity = if (idx == 0) 0.85f else 0f,
                        isImpactFrame = idx == 0,
                    )
                },
                looping = false,
                holdLastFrame = true,
                nextStateKey = null,
                weightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
                transitions = emptyList(),
            ),
        ),
    )

    private fun buildThunderZordPackage(
        entityId: String,
        entityClass: HdEntityClass,
        displayName: String,
        sourceMastersDirectory: String,
        referenceScale: Float,
        walkName: String,
        basicAttackName: String,
        tailAttackName: String,
        drillAttackName: String,
        specialAttackName: String,
        idleAtlas: HdAtlasSheetMeta,
        battleStanceAtlas: HdAtlasSheetMeta,
        walkAtlas: HdAtlasSheetMeta,
        basicAttackAtlas: HdAtlasSheetMeta,
        tailAttackAtlas: HdAtlasSheetMeta,
        drillAttackAtlas: HdAtlasSheetMeta,
        specialAttackAtlas: HdAtlasSheetMeta,
        hitAtlas: HdAtlasSheetMeta,
        victoryAtlas: HdAtlasSheetMeta,
        defeatAtlas: HdAtlasSheetMeta,
    ): HdCharacterAnimPackage = HdCharacterAnimPackage(
        entityId = entityId,
        entityClass = entityClass,
        variantId = "standard",
        displayName = displayName,
        pivot = HdPivotPoint(
            normalizedX = 0.50f,
            normalizedY = 238f / 256f,
            groundAlignY = 238f / 256f,
            referenceScale = referenceScale,
        ),
        defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
        defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
        sourceMastersDirectory = sourceMastersDirectory,
        sequences = linkedMapOf(
            HdZordAnimState.IDLE_MECHANICAL.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
                displayName = "Idle Mechanical",
                atlas = idleAtlas,
                nominalFps = 7f,
                frames = List(10) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx == 0 || idx == 5) 165 else 135,
                        vfxCue = if (idx == 4 || idx == 5) HdVfxCueType.ZORD_ENERGY_PULSE else HdVfxCueType.NONE,
                        vfxAnchorX = 0.56f,
                        vfxAnchorY = 0.44f,
                        vfxIntensity = if (idx == 4 || idx == 5) 0.45f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordInterruptibleTransitions(),
            ),
            HdZordAnimState.BATTLE_STANCE.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                displayName = "Battle-Ready Stance",
                atlas = battleStanceAtlas,
                nominalFps = 8f,
                frames = List(10) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx == 4 || idx == 5) 140 else 115,
                        vfxCue = if (idx in 4..6) HdVfxCueType.ZORD_ENERGY_PULSE else HdVfxCueType.NONE,
                        vfxAnchorX = 0.58f,
                        vfxAnchorY = 0.44f,
                        vfxIntensity = if (idx == 5) 0.65f else if (idx == 4 || idx == 6) 0.40f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordInterruptibleTransitions(),
            ),
            HdZordAnimState.MOVEMENT_WALK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.MOVEMENT_WALK.stateKey,
                displayName = walkName,
                atlas = walkAtlas,
                nominalFps = 9f,
                frames = List(10) { idx ->
                    val stompImpact = idx == 5 || idx == 9
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (stompImpact) 135 else 105,
                        vfxCue = if (stompImpact) HdVfxCueType.ZORD_MECHANICAL_IMPACT else HdVfxCueType.NONE,
                        vfxAnchorX = if (idx == 5) 0.64f else 0.42f,
                        vfxAnchorY = 0.90f,
                        vfxIntensity = if (stompImpact) 0.72f else 0f,
                        isImpactFrame = stompImpact,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordInterruptibleTransitions(),
            ),
            HdZordAnimState.BASIC_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.BASIC_ATTACK.stateKey,
                displayName = basicAttackName,
                atlas = basicAttackAtlas,
                nominalFps = 11f,
                frames = List(12) { idx ->
                    val dur = when (idx) {
                        in 0..2 -> 105
                        in 4..7 -> 80
                        else -> 95
                    }
                    val cue = when (idx) {
                        4, 6 -> HdVfxCueType.ZORD_ATTACK_FLASH
                        5, 7, 8 -> HdVfxCueType.ZORD_ENERGY_PULSE
                        else -> HdVfxCueType.NONE
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.84f,
                        vfxAnchorY = 0.44f,
                        vfxIntensity = when (idx) {
                            4, 6 -> 1.0f
                            5, 7 -> 0.82f
                            8 -> 0.55f
                            else -> 0f
                        },
                        isImpactFrame = idx == 4 || idx == 6,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordAttackTransitions(),
            ),
            HdZordAnimState.TAIL_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.TAIL_ATTACK.stateKey,
                displayName = tailAttackName,
                atlas = tailAttackAtlas,
                nominalFps = 12f,
                frames = List(14) { idx ->
                    val dur = when (idx) {
                        in 0..3 -> 95
                        in 5..8 -> 70
                        else -> 90
                    }
                    val cue = when (idx) {
                        in 5..9 -> HdVfxCueType.ZORD_TAIL_SWEEP
                        10 -> HdVfxCueType.ZORD_MECHANICAL_IMPACT
                        else -> HdVfxCueType.NONE
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.86f,
                        vfxAnchorY = 0.66f,
                        vfxIntensity = when (idx) {
                            6, 7 -> 1.0f
                            5, 8, 9 -> 0.76f
                            10 -> 0.60f
                            else -> 0f
                        },
                        isImpactFrame = idx == 6 || idx == 7,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordAttackTransitions(),
            ),
            HdZordAnimState.DRILL_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.DRILL_ATTACK.stateKey,
                displayName = drillAttackName,
                atlas = drillAttackAtlas,
                nominalFps = 13f,
                frames = List(16) { idx ->
                    val dur = when (idx) {
                        in 0..2 -> 95
                        in 4..11 -> 65
                        else -> 90
                    }
                    val cue = when (idx) {
                        in 4..11 -> HdVfxCueType.ZORD_DRILL_IMPACT
                        12 -> HdVfxCueType.ZORD_ATTACK_FLASH
                        else -> HdVfxCueType.NONE
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = 0.88f,
                        vfxAnchorY = 0.64f,
                        vfxIntensity = when (idx) {
                            5, 8, 11 -> 1.0f
                            in 4..11 -> 0.78f
                            12 -> 0.55f
                            else -> 0f
                        },
                        isImpactFrame = idx == 5 || idx == 8 || idx == 11,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordAttackTransitions(),
            ),
            HdZordAnimState.SPECIAL_ATTACK.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.SPECIAL_ATTACK.stateKey,
                displayName = specialAttackName,
                atlas = specialAttackAtlas,
                nominalFps = 12f,
                frames = List(18) { idx ->
                    val dur = when (idx) {
                        in 0..3 -> 95
                        in 4..10 -> 75
                        in 11..15 -> 70
                        else -> 100
                    }
                    val cue = when (idx) {
                        in 1..3 -> HdVfxCueType.ZORD_ENERGY_PULSE
                        in 4..10 -> HdVfxCueType.ZORD_SPECIAL_FINISHER
                        in 11..15 -> HdVfxCueType.ZORD_DRILL_IMPACT
                        else -> HdVfxCueType.NONE
                    }
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = dur,
                        vfxCue = cue,
                        vfxAnchorX = if (idx <= 10) 0.78f else 0.88f,
                        vfxAnchorY = if (idx <= 10) 0.42f else 0.62f,
                        vfxIntensity = when (idx) {
                            in 5..9, 13, 14 -> 1.0f
                            4, 10, 11, 12, 15 -> 0.76f
                            in 1..3 -> 0.55f
                            else -> 0f
                        },
                        isImpactFrame = idx == 5 || idx == 8 || idx == 13,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordAttackTransitions(),
            ),
            HdZordAnimState.HIT_REACTION.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.HIT_REACTION.stateKey,
                displayName = "Armored Hit Recoil",
                atlas = hitAtlas,
                nominalFps = 11f,
                frames = List(8) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx <= 2) 95 else 85,
                        vfxCue = if (idx <= 1) HdVfxCueType.ZORD_MECHANICAL_IMPACT else HdVfxCueType.NONE,
                        vfxAnchorX = 0.52f,
                        vfxAnchorY = 0.46f,
                        vfxIntensity = if (idx == 0) 1.0f else if (idx == 1) 0.65f else 0f,
                        isImpactFrame = idx == 0,
                    )
                },
                looping = false,
                nextStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = zordInterruptibleTransitions(),
            ),
            HdZordAnimState.VICTORY.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.VICTORY.stateKey,
                displayName = "Triumphant Thunder Surge",
                atlas = victoryAtlas,
                nominalFps = 9f,
                frames = List(12) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx in 4..8) 120 else 95,
                        vfxCue = when {
                            idx == 2 -> HdVfxCueType.ZORD_MECHANICAL_IMPACT
                            idx in 4..10 -> HdVfxCueType.ZORD_ENERGY_PULSE
                            else -> HdVfxCueType.NONE
                        },
                        vfxAnchorX = if (idx == 2) 0.52f else 0.68f,
                        vfxAnchorY = if (idx == 2) 0.90f else 0.36f,
                        vfxIntensity = if (idx in 4..8) 0.90f else if (idx == 2 || idx == 9 || idx == 10) 0.55f else 0f,
                    )
                },
                looping = true,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = listOf(
                    HdAnimTransitionRule(HdZordAnimState.IDLE_MECHANICAL.stateKey, true, 0f),
                ),
            ),
            HdZordAnimState.DEFEAT_SHUTDOWN.stateKey to HdAnimSequenceMeta(
                stateKey = HdZordAnimState.DEFEAT_SHUTDOWN.stateKey,
                displayName = "Mechanical Shutdown",
                atlas = defeatAtlas,
                nominalFps = 8f,
                frames = List(10) { idx ->
                    HdAnimFrameMeta(
                        frameIndex = idx,
                        durationMs = if (idx <= 2) 100 else 135,
                        vfxCue = if (idx == 0 || idx == 2) HdVfxCueType.ZORD_MECHANICAL_IMPACT else HdVfxCueType.NONE,
                        vfxAnchorX = 0.50f,
                        vfxAnchorY = 0.50f,
                        vfxIntensity = if (idx == 0) 0.95f else if (idx == 2) 0.55f else 0f,
                        isImpactFrame = idx == 0,
                    )
                },
                looping = false,
                holdLastFrame = true,
                nextStateKey = null,
                weightProfile = HdMotionWeightProfile.HEAVY_MECHANICAL,
                transitions = emptyList(),
            ),
        ),
    )

    private fun rangerInterruptibleTransitions(): List<HdAnimTransitionRule> =
        HdRangerAnimState.entries.map { HdAnimTransitionRule(it.stateKey, interruptible = true) }

    private fun rangerAttackTransitions(): List<HdAnimTransitionRule> = listOf(
        HdAnimTransitionRule(HdRangerAnimState.HIT_REACTION.stateKey, true, 0f),
        HdAnimTransitionRule(HdRangerAnimState.DEFEAT.stateKey, true, 0f),
        HdAnimTransitionRule(HdRangerAnimState.BATTLE_IDLE.stateKey, true, 0.85f),
    )

    private fun zordInterruptibleTransitions(): List<HdAnimTransitionRule> =
        HdZordAnimState.entries.map { HdAnimTransitionRule(it.stateKey, interruptible = true) }

    private fun zordAttackTransitions(): List<HdAnimTransitionRule> = listOf(
        HdAnimTransitionRule(HdZordAnimState.HIT_REACTION.stateKey, interruptible = true, minProgressBeforeInterrupt = 0f),
        HdAnimTransitionRule(HdZordAnimState.DEFEAT_SHUTDOWN.stateKey, interruptible = true, minProgressBeforeInterrupt = 0f),
        HdAnimTransitionRule(HdZordAnimState.BATTLE_STANCE.stateKey, interruptible = true, minProgressBeforeInterrupt = 0.85f),
    )
}
