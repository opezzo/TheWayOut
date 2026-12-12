package com.example.ui.hd2d.anim

import com.example.R
import com.example.ui.hd2d.anim.HdUniversalRangerSheetBuilder.SheetRef

internal object HdExistingRangerParitySheets {

    private data class ParityDef(
        val primaryCue: HdVfxCueType,
        val weaponCue: HdVfxCueType,
        val sheets: Map<HdRangerAnimState, SheetRef>,
    )

    private val extrasByEntityId: Map<String, ParityDef> by lazy {
        mapOf(
            "mmpr_green" to ParityDef(HdVfxCueType.RANGER_RESONANCE_SURGE, HdVfxCueType.RANGER_WEAPON_SLASH, linkedMapOf(
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_mmpr_green_entrance, "hd_anim_mmpr_green_entrance", "a61a8b03242fc686db2dabc50a176c27", "Dragon Shield Acrobatic Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_mmpr_green_roll_call, "hd_anim_mmpr_green_roll_call", "189ae5a2d3bc03c72a43ad563ae94bae", "Dragonzord! Green Ranger Roll Call"),
            )),
            "suit_mmpr_green_metallic" to ParityDef(HdVfxCueType.RANGER_RESONANCE_SURGE, HdVfxCueType.RANGER_WEAPON_SLASH, linkedMapOf(
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_mmpr_green_metallic_entrance, "hd_anim_mmpr_green_metallic_entrance", "e8f228a2f7a6c41c57dbfe76c48f74b2", "Metallic Armor Shimmer Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_mmpr_green_metallic_roll_call, "hd_anim_mmpr_green_metallic_roll_call", "9bc5cff2c6f2d04e3a88c9b1fd15a283", "Metallic Armor! Green Ranger Roll Call"),
            )),
            "mystic_red" to ParityDef(HdVfxCueType.RANGER_PYRO_FLARE, HdVfxCueType.RANGER_SOLAR_SEAL, linkedMapOf(
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_mystic_red_entrance, "hd_anim_mystic_red_entrance", "fdeb31bf9a309eec111396c17e3cbc70", "Fierce as Fire! Cape Drift Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_mystic_red_roll_call, "hd_anim_mystic_red_roll_call", "ba5401b1910d7b8d0f6a47e44b36a4d6", "Fierce as Fire! Red Mystic Ranger Roll Call"),
            )),
            "mystic_red_battlizer" to ParityDef(HdVfxCueType.RANGER_PYRO_FLARE, HdVfxCueType.RANGER_WEAPON_SLASH, linkedMapOf(
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_mystic_red_battlizer_entrance, "hd_anim_mystic_red_battlizer_entrance", "3155328f14bc8020d37f53916bda80d0", "Red Dragon Fire Winged Descent"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_mystic_red_battlizer_roll_call, "hd_anim_mystic_red_battlizer_roll_call", "f509090fef0fdd9f214521705ba43866", "Red Dragon Fire Ranger Roll Call"),
            )),
            "time_force_pink" to ParityDef(HdVfxCueType.RANGER_CHRONO_DIAL, HdVfxCueType.RANGER_WEAPON_SLASH, linkedMapOf(
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_tf_pink_entrance, "hd_anim_tf_pink_entrance", "3bdb6b0bcf576db5d7ba65e60ae45135", "Chrono Warp Portal Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_tf_pink_roll_call, "hd_anim_tf_pink_roll_call", "f6a148cfe88185f0590a9b1aa830c564", "Time for Time Force! Pink Ranger Roll Call"),
            )),
            "time_force_pink_v5" to ParityDef(HdVfxCueType.RANGER_CHRONO_DIAL, HdVfxCueType.RANGER_LASER_BOLT, linkedMapOf(
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_tf_pink_v5_entrance, "hd_anim_tf_pink_v5_entrance", "aca958ea9eff42ec839ba83342978a91", "Chrono Warp V5 Lock-On Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_tf_pink_v5_roll_call, "hd_anim_tf_pink_v5_roll_call", "17b7b71c4220fedcfd61f504414e2b37", "Time Force V5! Pink Ranger Roll Call"),
            )),
            "suit_time_force_pink_vector_cycle" to ParityDef(HdVfxCueType.RANGER_CHRONO_DIAL, HdVfxCueType.RANGER_LASER_BOLT, linkedMapOf(
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_tf_pink_cycle_entrance, "hd_anim_tf_pink_cycle_entrance", "1309ef3e4e7ad935c6edf63a97f017ee", "Vector Cycle Chrono Drift Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_tf_pink_cycle_roll_call, "hd_anim_tf_pink_cycle_roll_call", "a3aeacb947a09ad58d96d448bfcf7d89", "Vector Cycle Overdrive! Roll Call"),
            )),
            "ninja_crimson" to ParityDef(HdVfxCueType.RANGER_THUNDER_ARC, HdVfxCueType.RANGER_LASER_BOLT, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_ninja_crimson_block_reaction, "hd_anim_ninja_crimson_block_reaction", "b37813452bd74f9b401e029f4b6643ef", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_ninja_crimson_combo_sequence, "hd_anim_ninja_crimson_combo_sequence", "e91239cd376a12c8e34c6c500d95c500", "Crimson Thunder Staff Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_ninja_crimson_entrance, "hd_anim_ninja_crimson_entrance", "df69f66e7a9718522c778459c52ac3d5", "Thunder Lightning Drop Entrance"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_ninja_crimson_mode_transform, "hd_anim_ninja_crimson_mode_transform", "3135202ae7ee3c9945db12897197b09a", "Crimson Thunder Battlized Transformation"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_ninja_crimson_roll_call, "hd_anim_ninja_crimson_roll_call", "3ada95eaa64c6ac1566891d6d1da9128", "Power of Thunder! Crimson Ranger Roll Call"),
            )),
            "ninja_navy" to ParityDef(HdVfxCueType.RANGER_THUNDER_ARC, HdVfxCueType.RANGER_SEISMIC_CRUSH, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_ninja_navy_block_reaction, "hd_anim_ninja_navy_block_reaction", "694d1c02b8f1ae71e03d24e9c895f477", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_ninja_navy_combo_sequence, "hd_anim_ninja_navy_combo_sequence", "8c250a6e43f8fd8470bc420f576a6aaf", "Navy Antler Impact Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_ninja_navy_entrance, "hd_anim_ninja_navy_entrance", "da6647264d25ab97cadd0d4e62bb7f8b", "Storm Surge Heavy Entrance"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_ninja_navy_mode_transform, "hd_anim_ninja_navy_mode_transform", "e1120b4bed6ddcbe3b61159c990e2b17", "Navy Thunder Battlized Transformation"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_ninja_navy_roll_call, "hd_anim_ninja_navy_roll_call", "fc2da6cefc639e95742d7fe7c028510b", "Power of Thunder! Navy Ranger Roll Call"),
            )),
            "ninja_red" to ParityDef(HdVfxCueType.RANGER_WIND_CYCLONE, HdVfxCueType.RANGER_PYRO_FLARE, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_ninja_red_block_reaction, "hd_anim_ninja_red_block_reaction", "8b63b0e7713cec3cdf0ab26a68610acf", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_ninja_red_combo_sequence, "hd_anim_ninja_red_combo_sequence", "2b013ef73fe1a17c80d1312bcf2abeed", "Hawk Gale Wind Combo"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_ninja_red_entrance, "hd_anim_ninja_red_entrance", "a59f5b6a3bf69f7e4eeb00a5090aac41", "Ninja Streak Air Dash Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_ninja_red_roll_call, "hd_anim_ninja_red_roll_call", "33daa6a4c1d9379d4d777c6d94f90f39", "Power of Air! Red Wind Ranger Roll Call"),
            )),
            "ninja_blue" to ParityDef(HdVfxCueType.RANGER_HYDRO_WAVE, HdVfxCueType.RANGER_SONIC_RING, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_ninja_blue_block_reaction, "hd_anim_ninja_blue_block_reaction", "2210b14757e9e2bf99e4efeb2f5c6a16", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_ninja_blue_combo_sequence, "hd_anim_ninja_blue_combo_sequence", "e875e63506a97530af8ef8d355f33da7", "Sonic Fin Tidal Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_ninja_blue_entrance, "hd_anim_ninja_blue_entrance", "ca6e18c79ef140f8bc2f661299406527", "Water Surge Shinobi Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_ninja_blue_roll_call, "hd_anim_ninja_blue_roll_call", "dae155123d18f794101d3befe1da73ba", "Power of Water! Blue Wind Ranger Roll Call"),
            )),
            "ninja_yellow" to ParityDef(HdVfxCueType.RANGER_SEISMIC_CRUSH, HdVfxCueType.RANGER_SEISMIC_CRUSH, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_ninja_yellow_block_reaction, "hd_anim_ninja_yellow_block_reaction", "a46f85e5ac0d51eeb216ded060767e07", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_ninja_yellow_combo_sequence, "hd_anim_ninja_yellow_combo_sequence", "7c2d22974e18cbdac02334ec7e2aa90f", "Lion Hammer Quake Combo"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_ninja_yellow_entrance, "hd_anim_ninja_yellow_entrance", "0b8dc7caf4f086b6b0fc65f61e3aa098", "Earthquake Crater Drop Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_ninja_yellow_roll_call, "hd_anim_ninja_yellow_roll_call", "92f7206ed2b910068b9411771775be06", "Power of Earth! Yellow Wind Ranger Roll Call"),
            )),
            "ninja_green" to ParityDef(HdVfxCueType.RANGER_WIND_CYCLONE, HdVfxCueType.RANGER_WEAPON_SLASH, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_ninja_green_block_reaction, "hd_anim_ninja_green_block_reaction", "599265e4c4c012b37c50f2fd1b0500c6", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_ninja_green_combo_sequence, "hd_anim_ninja_green_combo_sequence", "2b5f656fc73580f510af3492ce5c9207", "Samurai Saber Whirlwind Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_ninja_green_entrance, "hd_anim_ninja_green_entrance", "5673546e7b42e57080faa9dbc0253bcb", "Samurai Cyclone Vanish Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_ninja_green_roll_call, "hd_anim_ninja_green_roll_call", "8c6edbed3f224386f3b7903f0c186ec2", "Green Samurai Ranger Roll Call"),
            )),
            "ninja_green_super" to ParityDef(HdVfxCueType.RANGER_SOLAR_SEAL, HdVfxCueType.RANGER_WEAPON_SLASH, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_ninja_green_super_block_reaction, "hd_anim_ninja_green_super_block_reaction", "9d76f80bf702eb4c9cd2fe20e0ac9a4d", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_ninja_green_super_combo_sequence, "hd_anim_ninja_green_super_combo_sequence", "bf906ede3e143b98e9f6bbc0f2905cc3", "Super Samurai Flash-Step Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_ninja_green_super_entrance, "hd_anim_ninja_green_super_entrance", "62a1fd09bbeb7db5d375d5900ed34a48", "Super Samurai Gale Flash Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_ninja_green_super_roll_call, "hd_anim_ninja_green_super_roll_call", "32edd2dff960ce2b7fbe5fd7b73ab27e", "Super Samurai Mode! Roll Call"),
            )),
            "turbo_red" to ParityDef(HdVfxCueType.RANGER_PYRO_FLARE, HdVfxCueType.RANGER_THUNDER_ARC, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_turbo_red_block_reaction, "hd_anim_turbo_red_block_reaction", "e010ec0475620e262a1ef8fc3cde415e", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_turbo_red_combo_sequence, "hd_anim_turbo_red_combo_sequence", "7206f4bea271ba85dcfff63b9f961075", "Turbo Lightning Sword Drift"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_turbo_red_entrance, "hd_anim_turbo_red_entrance", "5f0d30d6aad2c9094dd37820d83500c9", "Red Lightning Skid Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_turbo_red_roll_call, "hd_anim_turbo_red_roll_call", "23a7139fa75fc7d9283e9e13feaf317b", "Shift Into Turbo! Red Ranger Roll Call"),
            )),
            "turbo_blue" to ParityDef(HdVfxCueType.RANGER_HYDRO_WAVE, HdVfxCueType.RANGER_LASER_BOLT, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_turbo_blue_block_reaction, "hd_anim_turbo_blue_block_reaction", "9c1660951f4231f5123389dfe5496111", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_turbo_blue_combo_sequence, "hd_anim_turbo_blue_combo_sequence", "104e7e798a62f713b214b8ab2df60201", "Turbo Hand Blaster Volley"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_turbo_blue_entrance, "hd_anim_turbo_blue_entrance", "bb56df52b3177aeab16a29862f81f3cd", "Mountain Blaster Sprint Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_turbo_blue_roll_call, "hd_anim_turbo_blue_roll_call", "b08c1906f287a9bd1cd1848eb48c04d8", "Shift Into Turbo! Blue Ranger Roll Call"),
            )),
            "turbo_green" to ParityDef(HdVfxCueType.RANGER_SEISMIC_CRUSH, HdVfxCueType.RANGER_LASER_BOLT, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_turbo_green_block_reaction, "hd_anim_turbo_green_block_reaction", "ded810d565c05eff09d5edc56965950e", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_turbo_green_combo_sequence, "hd_anim_turbo_green_combo_sequence", "ff08c012eef308c6cebab4b0cd648207", "Turbo Thunder Cannon Barrage"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_turbo_green_entrance, "hd_anim_turbo_green_entrance", "fbd7e6a77b03a51d30854b8763f3a2d0", "Desert Thunder Roll-In Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_turbo_green_roll_call, "hd_anim_turbo_green_roll_call", "41b01141e45ac7b63941474b075ed76c", "Shift Into Turbo! Green Ranger Roll Call"),
            )),
            "turbo_yellow" to ParityDef(HdVfxCueType.RANGER_SOLAR_SEAL, HdVfxCueType.RANGER_IMPACT_FLASH, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_turbo_yellow_block_reaction, "hd_anim_turbo_yellow_block_reaction", "eb67b60a445c9e6fa27c82cb24b8c496", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_turbo_yellow_combo_sequence, "hd_anim_turbo_yellow_combo_sequence", "d79b1edb814fda95cf4d2e30352a616b", "Turbo Star Chargers Flurry"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_turbo_yellow_entrance, "hd_anim_turbo_yellow_entrance", "34781ef44c8ad3afaba6432551e7c7cf", "Dune Star Flip-Slide Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_turbo_yellow_roll_call, "hd_anim_turbo_yellow_roll_call", "aa9a4f0b7a068b90961047d46b0804f8", "Shift Into Turbo! Yellow Ranger Roll Call"),
            )),
            "turbo_pink" to ParityDef(HdVfxCueType.RANGER_WIND_CYCLONE, HdVfxCueType.RANGER_SONIC_RING, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_turbo_pink_block_reaction, "hd_anim_turbo_pink_block_reaction", "5f792fb18a656aee54ce75deabe9c969", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_turbo_pink_combo_sequence, "hd_anim_turbo_pink_combo_sequence", "3f1dbb4d7a753792a94a77d04b62d65d", "Turbo Wind Fire Aero Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_turbo_pink_entrance, "hd_anim_turbo_pink_entrance", "8350b7b309a21df7396ea2e993d391fc", "Wind Chaser Drift Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_turbo_pink_roll_call, "hd_anim_turbo_pink_roll_call", "2f51e6bf9b931278c8415def71ee417f", "Shift Into Turbo! Pink Ranger Roll Call"),
            )),
            "turbo_blue_centurion" to ParityDef(HdVfxCueType.RANGER_LASER_BOLT, HdVfxCueType.RANGER_AEGIS_BARRIER, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_turbo_blue_centurion_block_reaction, "hd_anim_turbo_blue_centurion_block_reaction", "13e27142e0c7a1900bd4b75b8d0c8899", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_turbo_blue_centurion_combo_sequence, "hd_anim_turbo_blue_centurion_combo_sequence", "5fae14724858645a23c8626de7662111", "Synergizer Justice Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_turbo_blue_centurion_entrance, "hd_anim_turbo_blue_centurion_entrance", "2e04c7111270bd2893731cec7b7c5b94", "Intergalactic Siren Arrival"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_turbo_blue_centurion_roll_call, "hd_anim_turbo_blue_centurion_roll_call", "4a8267b0fc72481a762be56a4318d70a", "Blue Senturion! Law & Order Roll Call"),
            )),
            "lost_galaxy_green" to ParityDef(HdVfxCueType.RANGER_WIND_CYCLONE, HdVfxCueType.RANGER_WEAPON_SLASH, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_lost_galaxy_green_block_reaction, "hd_anim_lost_galaxy_green_block_reaction", "df8c4aaa6073e3fb4b4d9c628ed4f9e9", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_lost_galaxy_green_combo_sequence, "hd_anim_lost_galaxy_green_combo_sequence", "34eb60bbba220cf2632175902975cc79", "Quasar Saber Condor Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_lost_galaxy_green_entrance, "hd_anim_lost_galaxy_green_entrance", "b1bcba7bfb276d459dc6cc3a2a601c6e", "Condor Galactabeast Leap Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_lost_galaxy_green_roll_call, "hd_anim_lost_galaxy_green_roll_call", "d8c5ef0f5e5cae38f9b42b9dc28a90df", "Go Galactic! Green Galaxy Ranger Roll Call"),
            )),
            "lost_galaxy_green_orion" to ParityDef(HdVfxCueType.RANGER_SOLAR_SEAL, HdVfxCueType.RANGER_WEAPON_SLASH, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_lost_galaxy_green_orion_block_reaction, "hd_anim_lost_galaxy_green_orion_block_reaction", "f0b0bd2efe9fa1d144c0cc3732893142", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_lost_galaxy_green_orion_combo_sequence, "hd_anim_lost_galaxy_green_orion_combo_sequence", "1f87b85ddf2f1e61dea7c4d8c5c1fc41", "Lights of Orion Golden Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_lost_galaxy_green_orion_entrance, "hd_anim_lost_galaxy_green_orion_entrance", "602e6f5befb9cd3920a4cb5c5fe2394e", "Orion Radiance Descent Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_lost_galaxy_green_orion_roll_call, "hd_anim_lost_galaxy_green_orion_roll_call", "a139601e5a2f8c54f38f7795deaad27b", "Lights of Orion! Green Ranger Roll Call"),
            )),
            "in_space_red" to ParityDef(HdVfxCueType.RANGER_PYRO_FLARE, HdVfxCueType.RANGER_WEAPON_SLASH, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_in_space_red_block_reaction, "hd_anim_in_space_red_block_reaction", "44659b13d94406a256815c07e2ad91d0", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_in_space_red_combo_sequence, "hd_anim_in_space_red_combo_sequence", "8e69f1db0a040c740556f538a26fe542", "Spiral Saber Booster Combo"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_in_space_red_entrance, "hd_anim_in_space_red_entrance", "f20f87d9997d753fe981c4639e2d4e6c", "Galaxy Glider Touchdown Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_in_space_red_roll_call, "hd_anim_in_space_red_roll_call", "dc3641f711afbedd633382b43d0f44d0", "Let's Rocket! Red Space Ranger Roll Call"),
            )),
            "in_space_black" to ParityDef(HdVfxCueType.RANGER_SHADOW_SLASH, HdVfxCueType.RANGER_SEISMIC_CRUSH, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_in_space_black_block_reaction, "hd_anim_in_space_black_block_reaction", "20532542c9ddd92ff1f56393a4056049", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_in_space_black_combo_sequence, "hd_anim_in_space_black_combo_sequence", "209300d23908fdb3ca4ee86d4711bf40", "Lunar Lance Crescent Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_in_space_black_entrance, "hd_anim_in_space_black_entrance", "9430af1c031e9b19e8fdca1403102474", "Astro Teleport Drop Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_in_space_black_roll_call, "hd_anim_in_space_black_roll_call", "78f1f091d1aa2e88f43d4f16714d7937", "Let's Rocket! Black Space Ranger Roll Call"),
            )),
            "in_space_blue" to ParityDef(HdVfxCueType.RANGER_HYDRO_WAVE, HdVfxCueType.RANGER_SEISMIC_CRUSH, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_in_space_blue_block_reaction, "hd_anim_in_space_blue_block_reaction", "f207759caa11f4367932a4f6436fb3f4", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_in_space_blue_combo_sequence, "hd_anim_in_space_blue_combo_sequence", "a793989afa30c809eaded589f2d47a2d", "Astro Axe Orbital Cleave Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_in_space_blue_entrance, "hd_anim_in_space_blue_entrance", "e81e878f90b0dd98acf38261c018ebf6", "Astro Warp Landing Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_in_space_blue_roll_call, "hd_anim_in_space_blue_roll_call", "a1918b2ab1e686eaa031eac139282215", "Let's Rocket! Blue Space Ranger Roll Call"),
            )),
            "in_space_yellow" to ParityDef(HdVfxCueType.RANGER_SOLAR_SEAL, HdVfxCueType.RANGER_LASER_BOLT, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_in_space_yellow_block_reaction, "hd_anim_in_space_yellow_block_reaction", "f82323a1771bb026a75341f25475a089", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_in_space_yellow_combo_sequence, "hd_anim_in_space_yellow_combo_sequence", "91d4f3dea6820d2800187c94384cbb4c", "Star Slinger Hyper-Shot Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_in_space_yellow_entrance, "hd_anim_in_space_yellow_entrance", "3e7dd7888d7513d207771abe38762d69", "Starlight Warp Landing Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_in_space_yellow_roll_call, "hd_anim_in_space_yellow_roll_call", "abb889ecd37370c7bc26b9450b9151fa", "Let's Rocket! Yellow Space Ranger Roll Call"),
            )),
            "in_space_pink" to ParityDef(HdVfxCueType.RANGER_SONIC_RING, HdVfxCueType.RANGER_LASER_BOLT, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_in_space_pink_block_reaction, "hd_anim_in_space_pink_block_reaction", "0ce1945cc66ddabe8ef4b6ec9f5e603c", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_in_space_pink_combo_sequence, "hd_anim_in_space_pink_combo_sequence", "dc8811a9f9ce9395c722737f7d573236", "Satellite Stunner Pulse Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_in_space_pink_entrance, "hd_anim_in_space_pink_entrance", "946fe6b7861fffdf37234798056904c0", "Orbital Beam Touchdown Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_in_space_pink_roll_call, "hd_anim_in_space_pink_roll_call", "9b66ea84e481277b62ea05e5656eeb2f", "Let's Rocket! Pink Space Ranger Roll Call"),
            )),
            "in_space_silver" to ParityDef(HdVfxCueType.RANGER_SOLAR_SEAL, HdVfxCueType.RANGER_LASER_BOLT, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_in_space_silver_block_reaction, "hd_anim_in_space_silver_block_reaction", "48dd7acc8c71817905922bde9c6a7d6a", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_in_space_silver_combo_sequence, "hd_anim_in_space_silver_combo_sequence", "a9230c9e50bf4f35678538b6a865a944", "Super Silverizer Dual Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_in_space_silver_entrance, "hd_anim_in_space_silver_entrance", "e0ef810ec19b407440d35575f3c33985", "KO-35 Comet Flash Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_in_space_silver_roll_call, "hd_anim_in_space_silver_roll_call", "44eb0e7f855cd3351f9d6e092c6e7f90", "Silver Space Ranger Roll Call"),
            )),
            "mystic_blue" to ParityDef(HdVfxCueType.RANGER_HYDRO_WAVE, HdVfxCueType.RANGER_HYDRO_WAVE, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_mystic_blue_block_reaction, "hd_anim_mystic_blue_block_reaction", "a440d679128c9567e1c61d152504a1a4", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_mystic_blue_combo_sequence, "hd_anim_mystic_blue_combo_sequence", "f1d5d42c0aa6f3dd463f0dbf766e05c6", "Magi Staff Water-Spiral Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_mystic_blue_entrance, "hd_anim_mystic_blue_entrance", "e712367c996b613220035764d72de80f", "Fluid as the Sea! Mist Drift Entrance"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_mystic_blue_mode_transform, "hd_anim_mystic_blue_mode_transform", "4b144e74f0bf24fba2dc965ea170b0d3", "Legend Warrior Mermaid Mode Transformation"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_mystic_blue_roll_call, "hd_anim_mystic_blue_roll_call", "adf0e4d994791525d72940e2285f26cd", "Fluid as the Sea! Blue Mystic Ranger Roll Call"),
            )),
            "mystic_green" to ParityDef(HdVfxCueType.RANGER_SEISMIC_CRUSH, HdVfxCueType.RANGER_WEAPON_SLASH, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_mystic_green_block_reaction, "hd_anim_mystic_green_block_reaction", "2a7bc0ae48b0412f426d08329cb755cf", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_mystic_green_combo_sequence, "hd_anim_mystic_green_combo_sequence", "b7605fda6e618f29a82aff6c0e26fe47", "Magi Staff Axe Vine-Cleave Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_mystic_green_entrance, "hd_anim_mystic_green_entrance", "d5685a21ae3b9d63f18c7ed1e813f63a", "Strong as a Tree! Root-Rise Entrance"),
                HdRangerAnimState.MODE_TRANSFORM to SheetRef(R.drawable.hd_anim_mystic_green_mode_transform, "hd_anim_mystic_green_mode_transform", "bc0d56e3fa7079c23b213efa8a36d753", "Legend Warrior Minotaur Mode Transformation"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_mystic_green_roll_call, "hd_anim_mystic_green_roll_call", "5e6f50d5c8ca5ed9ee977f0726f9585e", "Strong as a Tree! Green Mystic Ranger Roll Call"),
            )),
            "mystic_gold_ancient" to ParityDef(HdVfxCueType.RANGER_SOLAR_SEAL, HdVfxCueType.RANGER_PYRO_FLARE, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_mystic_gold_ancient_block_reaction, "hd_anim_mystic_gold_ancient_block_reaction", "cec6a4648deefd3650523ceff558a5d5", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_mystic_gold_ancient_combo_sequence, "hd_anim_mystic_gold_ancient_combo_sequence", "32c0cb5d003a3968665d4e4e9f390d6b", "Ancient Solaris Radiant Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_mystic_gold_ancient_entrance, "hd_anim_mystic_gold_ancient_entrance", "4b31bfb4cff0c51b3f239b3159751868", "Ancient Mystic Sun-Gate Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_mystic_gold_ancient_roll_call, "hd_anim_mystic_gold_ancient_roll_call", "31f989fe5f5c799af721604c58cdd836", "Ancient Mystic Mode! Solaris Knight Roll Call"),
            )),
            "spd_red" to ParityDef(HdVfxCueType.RANGER_PYRO_FLARE, HdVfxCueType.RANGER_LASER_BOLT, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_spd_red_block_reaction, "hd_anim_spd_red_block_reaction", "467c21a153a82a6022098c40deadeb27", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_spd_red_combo_sequence, "hd_anim_spd_red_combo_sequence", "cf4509219807f1115f2cf1c59fcea910", "Delta Blasters Dual-Lock Combo"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_spd_red_entrance, "hd_anim_spd_red_entrance", "d127b71db299dd41873ae559c80f8f59", "S.P.D. Tactical Breach Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_spd_red_roll_call, "hd_anim_spd_red_roll_call", "78d9741bc5219ce4343ece06151bd2e6", "S.P.D. Emergency! Red Ranger Roll Call"),
            )),
            "spd_blue" to ParityDef(HdVfxCueType.RANGER_AEGIS_BARRIER, HdVfxCueType.RANGER_LASER_BOLT, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_spd_blue_block_reaction, "hd_anim_spd_blue_block_reaction", "375bde8a0a0685d48d647c63b5b06af8", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_spd_blue_combo_sequence, "hd_anim_spd_blue_combo_sequence", "caf0f9d9b8606d355095fe5a60e80806", "Delta Morpher Barrier-Shot Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_spd_blue_entrance, "hd_anim_spd_blue_entrance", "d53bb92a17745527d0c023efe312efa9", "S.P.D. Barrier Drop Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_spd_blue_roll_call, "hd_anim_spd_blue_roll_call", "c03e4c3e2bdf6884b20584845dac0d3c", "S.P.D. Emergency! Blue Ranger Roll Call"),
            )),
            "spd_green" to ParityDef(HdVfxCueType.RANGER_SONIC_RING, HdVfxCueType.RANGER_LASER_BOLT, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_spd_green_block_reaction, "hd_anim_spd_green_block_reaction", "0e29d1abb578dc381ff7a3ab4b8ee449", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_spd_green_combo_sequence, "hd_anim_spd_green_combo_sequence", "52616154e2c4078439de6a263d0a2e33", "Psychic Lock-On Deltamax Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_spd_green_entrance, "hd_anim_spd_green_entrance", "19d863d191b69dd0e9242d8de8c9f386", "S.P.D. Acrobat Roll Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_spd_green_roll_call, "hd_anim_spd_green_roll_call", "c1ec1cd785b2fc740f058c67cd778186", "S.P.D. Emergency! Green Ranger Roll Call"),
            )),
            "spd_shadow" to ParityDef(HdVfxCueType.RANGER_SHADOW_SLASH, HdVfxCueType.RANGER_WEAPON_SLASH, linkedMapOf(
                HdRangerAnimState.BLOCK_REACTION to SheetRef(R.drawable.hd_anim_spd_shadow_block_reaction, "hd_anim_spd_shadow_block_reaction", "223ebec61b7dbb178cc166e45d71b8ef", "Aegis Guard Brace"),
                HdRangerAnimState.COMBO_SEQUENCE to SheetRef(R.drawable.hd_anim_spd_shadow_combo_sequence, "hd_anim_spd_shadow_combo_sequence", "0ca16d567e769bef1d7eacd9d89e8d47", "Shadow Saber Hundred-Slice Chain"),
                HdRangerAnimState.ENTRANCE to SheetRef(R.drawable.hd_anim_spd_shadow_entrance, "hd_anim_spd_shadow_entrance", "326ea7036d6902ff4996b9a17d1c1088", "Defender of the Galaxy! Shadow Blink Entrance"),
                HdRangerAnimState.ROLL_CALL to SheetRef(R.drawable.hd_anim_spd_shadow_roll_call, "hd_anim_spd_shadow_roll_call", "12528f0b6bc8cec5aec823d7a2444a9e", "Defender of the Galaxy! Shadow Ranger Roll Call"),
            )),
        )
    }

    fun withDrawnParitySequences(pkg: HdCharacterAnimPackage): HdCharacterAnimPackage {
        val def = extrasByEntityId[pkg.entityId] ?: return pkg
        val merged = LinkedHashMap<String, HdAnimSequenceMeta>(pkg.sequences.size + def.sheets.size)
        merged.putAll(pkg.sequences)
        def.sheets.forEach { (state, ref) ->
            if (!merged.containsKey(state.stateKey)) {
                merged[state.stateKey] = HdUniversalRangerSheetBuilder.buildSequence(state, ref, def.primaryCue, def.weaponCue)
            }
        }
        return pkg.copy(sequences = merged)
    }
}
