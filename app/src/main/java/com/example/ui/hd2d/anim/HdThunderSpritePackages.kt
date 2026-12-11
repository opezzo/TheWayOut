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
            md5Hash = "bab3f8029f3688beec7d8fc1a7b38aed",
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
            md5Hash = "4b2a3b942523cdda6f183de12b0163d0",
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
            md5Hash = "fcac464c2f4546e8f35fa01c0aafee72",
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
            md5Hash = "479f2c5ba2d7d339ee932f820bdcac26",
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
            md5Hash = "26bac77e7b650678c34b8ccdc22ff3cc",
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
            md5Hash = "84d872264147f0e77d9ed0b327674ce4",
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
            md5Hash = "0246a9479732bd4b0c85c98f67abb9b9",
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
            md5Hash = "925f999db2f1c4670ad78f4f6f2062e0",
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
            md5Hash = "4774280999cc76bc150fdb8106f69073",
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
            md5Hash = "b7d1ad68c130f8d170efb1a77a383fd6",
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
            md5Hash = "deb61802a10356773baea4d71206a17b",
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
            md5Hash = "d6ab60681d57292d87f97303b6e686c6",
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
            md5Hash = "dde8ca3b81ea4504c64aef2abfada072",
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
            md5Hash = "770305521597c6a16492b677743f2787",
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
            md5Hash = "cbbcecd430cc17c1a2703f65594d371e",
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
            md5Hash = "b14ada3ee427e81ca96174cdc30d60f2",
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
            md5Hash = "82f3505aa4c0b04fd958eebb47a5f50b",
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
            md5Hash = "e955a9595ee06b5168aef56c44a64cb0",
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
            md5Hash = "bb09d291ae87662a63f7155308c60c3f",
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
            md5Hash = "769083791bb068bd0cde92d5a3a52ca0",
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
            md5Hash = "0c12a13dac8a416651e9fc46af9738c1",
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
            md5Hash = "8942fd0d9bc701495173e8d5c0ac9908",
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
            md5Hash = "2206a309a9f5129c5ed74cbc36527181",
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
            md5Hash = "06d9f7cdc648f4760ad833cb615b885a",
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
            md5Hash = "dbd12b5b156c655ebb02ae982a33e395",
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
            md5Hash = "6e0da80354a6570c30131d18348e1963",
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
            md5Hash = "d52bc55be6514eb88b35d5973eb17864",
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
            md5Hash = "c8faf8b65d98b85f3dbea19d985c4fa5",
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
            md5Hash = "ad5861ab75bb88c0a8c44f3c297d410f",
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
            md5Hash = "3032c02385bd0cea168ad8b7723fc936",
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
            md5Hash = "a41dbf4b3c0e6e12bc35310f2cea6080",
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
            md5Hash = "ee6c401b08637105ea03a994a8ecefd9",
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
            md5Hash = "436733a7754cc8164b469d3f878f0819",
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
            md5Hash = "9d4fcab8c5760fcec54ec7638f957e09",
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
            md5Hash = "1f548bfe89cb105f99457c8cc0d02347",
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
            md5Hash = "405b0d64cb2e96a63026be5ede1c397c",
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
            md5Hash = "6116327916b5fda134e625157fad0adb",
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
            md5Hash = "08b5e65b8ccabcef1893cd3236a34bb2",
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
            md5Hash = "ab1860c5ebced3289340cca248e37a28",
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
            md5Hash = "566c832c326affcec9fe199ad176ee79",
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
            md5Hash = "0f9bc2637ece3b55854d08698fbc463f",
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
            md5Hash = "96271748003301720919460daf1a3246",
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
            md5Hash = "535ce3a7c318c041c7833a9491fbd727",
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
            md5Hash = "06fae2caf15a623095bdf3a2e860e72f",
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
            md5Hash = "8ea38a5af0f3b982f2c06f2128e719b5",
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
            md5Hash = "0330ca0791478ccfbf786e7a4d2f41f8",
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
            md5Hash = "9d7da7f47ff333a105bf66c3be66282a",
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
            md5Hash = "00829f50167d1578aad8457616ee4bba",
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
            referenceScale = 1.00f,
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
