package com.example.ui.hd2d.anim

import com.example.R

/**
 * Approved Option B HD Sprite-Sheet Animation Package for the canonical
 * Dino Thunder **Thundersaurus Megazord** (`zord_thundersaurus`).
 *
 * Derived directly from the Art Bible-locked Option B master sprite
 * (`img_zord_zord_thundersaurus_option_b.png`) with uniform 256x256 nearest-neighbor cells,
 * ground-line pinning (`y = 238/256`), and 5-pass cel-shaded arcade pixel VFX across all
 * 10 standard Zord/Megazord animation states (120 frames).
 */
object HdThundersaurusSpritePackage {
    val thundersaurusMegazordPackage: HdCharacterAnimPackage by lazy {
        HdCharacterAnimPackage(
            entityId = "zord_thundersaurus",
            entityClass = HdEntityClass.MEGAZORD,
            variantId = "thundersaurus",
            displayName = "Thundersaurus Megazord",
            pivot = HdPivotPoint(0.50f, 0.930f, 0.930f, 1.20f),
            defaultIdleStateKey = HdZordAnimState.IDLE_MECHANICAL.stateKey,
            defaultCombatIdleStateKey = HdZordAnimState.BATTLE_STANCE.stateKey,
            sourceMastersDirectory = "hd_anim_sources/zord_thundersaurus",
            sequences = HdInSpaceAndGalaxySpritePackages.buildZordSequences(
                prefix = "zord_thundersaurus",
                walkName = "Tyranno Seismic Stride",
                basicName = "Tricera Drill Charge",
                tailName = "Tricera Horn Crush",
                drillName = "Tyranno Tail Drill Thrust",
                specialName = "Dino Drill Extinction!",
                victoryName = "Thundersaurus Apex Roar",
                idleRes = R.drawable.hd_anim_zord_thundersaurus_idle_mechanical,
                idleMd5 = "c0a0123988504cd423179b8fde521aa6",
                stanceRes = R.drawable.hd_anim_zord_thundersaurus_battle_stance,
                stanceMd5 = "42f329bea2f85108d12f0f7689f69557",
                walkRes = R.drawable.hd_anim_zord_thundersaurus_movement_walk,
                walkMd5 = "3db43932f04cfd21d5f96f75f423e43b",
                basicRes = R.drawable.hd_anim_zord_thundersaurus_basic_attack,
                basicMd5 = "5d61533e95a0ddd50faafd02802aedac",
                tailRes = R.drawable.hd_anim_zord_thundersaurus_tail_attack,
                tailMd5 = "aa65fc9c752fa91c6c57e3e8f1c8e2e9",
                drillRes = R.drawable.hd_anim_zord_thundersaurus_drill_attack,
                drillMd5 = "79874f85df0e8d305edcf69d90858bf2",
                specialRes = R.drawable.hd_anim_zord_thundersaurus_special_attack,
                specialMd5 = "114c708b922d212f49272f4569fe0495",
                hitRes = R.drawable.hd_anim_zord_thundersaurus_hit_reaction,
                hitMd5 = "d546a7502caba85326ac7762cfc76b4a",
                victoryRes = R.drawable.hd_anim_zord_thundersaurus_victory,
                victoryMd5 = "49d6e450cf1747e195682a083adacc75",
                shutdownRes = R.drawable.hd_anim_zord_thundersaurus_defeat_shutdown,
                shutdownMd5 = "cf42c768baae7a5fb1d7dbac42341a1e",
            ),
        )
    }
}
