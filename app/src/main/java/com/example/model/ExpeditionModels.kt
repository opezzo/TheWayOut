package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SuccessGreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

/**
 * Designated Ranger-to-Zord expedition partnership mapping.
 * Every Zord in the game has a canonical partner Ranger. When that exact Ranger and Zord are
 * deployed together on an expedition, an extra expedition-specific partnership passive activates,
 * boosting BOTH the Ranger and the Zord without restricting other valid combinations.
 */
data class ZordRangerPartnershipDef(
    val zordId: String,
    val designatedRangerId: String,
    val passiveName: String,
    val rangerBonusSummary: String,
    val zordBonusSummary: String,
    val rangerRatingBonusPct: Float = 0.22f,
    val zordRatingBonusPct: Float = 0.25f,
    val rewardYieldBonusPct: Float = 0.15f,
    val accentColor: Color = MorphinGold,
)

data class ZordExpeditionPartnershipResult(
    val isActive: Boolean,
    val definition: ZordRangerPartnershipDef?,
    val rangerId: String?,
    val zordId: String?,
    val rangerRatingMultiplier: Float,
    val zordRatingMultiplier: Float,
    val rewardYieldMultiplier: Float,
    val statusLabel: String,
)

object ZordPartnershipCatalog {
    val allPartnerships: List<ZordRangerPartnershipDef> = listOf(
        ZordRangerPartnershipDef(
            zordId = "zord_dino_megazord",
            designatedRangerId = "mmpr_red",
            passiveName = "Tyranno Cockpit Sync",
            rangerBonusSummary = "+22% Ranger Expedition Rating",
            zordBonusSummary = "+25% Zord Rating & +15% Yield",
            accentColor = RangerCrimson,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_dragonzord",
            designatedRangerId = "mmpr_green",
            passiveName = "Dragon Dagger Resonance",
            rangerBonusSummary = "+24% Ranger Expedition Rating",
            zordBonusSummary = "+26% Zord Rating & +16% Yield",
            rangerRatingBonusPct = 0.24f,
            zordRatingBonusPct = 0.26f,
            rewardYieldBonusPct = 0.16f,
            accentColor = DragonEmerald,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_dragonzord_battle_mode",
            designatedRangerId = "mmpr_green",
            passiveName = "Battle Mode Four-Coin Sync",
            rangerBonusSummary = "+24% Ranger Expedition Rating",
            zordBonusSummary = "+26% Zord Rating & +16% Yield",
            rangerRatingBonusPct = 0.24f,
            zordRatingBonusPct = 0.26f,
            rewardYieldBonusPct = 0.16f,
            accentColor = DragonEmerald,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_thundersaurus",
            designatedRangerId = "dino_red",
            passiveName = "Tyranno Dino-Gem Drive",
            rangerBonusSummary = "+22% Ranger Expedition Rating",
            zordBonusSummary = "+25% Zord Rating & +15% Yield",
            accentColor = RangerCrimson,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_delta_squad",
            designatedRangerId = "spd_red",
            passiveName = "B-Squad Delta Pursuit",
            rangerBonusSummary = "+22% Ranger Expedition Rating",
            zordBonusSummary = "+25% Zord Rating & +15% Yield",
            accentColor = CyberCyan,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_solaris_titan",
            designatedRangerId = "mystic_gold",
            passiveName = "Solaris Express Overclock",
            rangerBonusSummary = "+23% Ranger Expedition Rating",
            zordBonusSummary = "+25% Zord Rating & +16% Yield",
            rangerRatingBonusPct = 0.23f,
            rewardYieldBonusPct = 0.16f,
            accentColor = MorphinGold,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_shogun_megazord",
            designatedRangerId = "alien_white",
            passiveName = "Aquitar Shogun Command",
            rangerBonusSummary = "+23% Ranger Expedition Rating",
            zordBonusSummary = "+26% Zord Rating & +16% Yield",
            rangerRatingBonusPct = 0.23f,
            zordRatingBonusPct = 0.26f,
            rewardYieldBonusPct = 0.16f,
            accentColor = CyberCyan,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_white_falcon",
            designatedRangerId = "mmpr_white",
            passiveName = "White Tiger Falcon Flight",
            rangerBonusSummary = "+24% Ranger Expedition Rating",
            zordBonusSummary = "+26% Zord Rating & +16% Yield",
            rangerRatingBonusPct = 0.24f,
            zordRatingBonusPct = 0.26f,
            rewardYieldBonusPct = 0.16f,
            accentColor = MorphinGold,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_white_tiger_megazord",
            designatedRangerId = "mmpr_white",
            passiveName = "White Tiger Saba Command",
            rangerBonusSummary = "+26% Ranger Expedition Rating",
            zordBonusSummary = "+28% Megazord Rating & +20% Yield",
            rangerRatingBonusPct = 0.26f,
            zordRatingBonusPct = 0.28f,
            rewardYieldBonusPct = 0.20f,
            accentColor = MorphinGold,
        ),
        // Turbo Season Individual Zords + Turbo Megazord + Robo Racer
        ZordRangerPartnershipDef(
            zordId = "zord_turbo_red_lightning",
            designatedRangerId = "turbo_red",
            passiveName = "Red Lightning Nitro Link",
            rangerBonusSummary = "+24% Ranger Expedition Rating",
            zordBonusSummary = "+26% Zord Rating & +18% Yield",
            rangerRatingBonusPct = 0.24f,
            zordRatingBonusPct = 0.26f,
            rewardYieldBonusPct = 0.18f,
            accentColor = RangerCrimson,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_turbo_mountain_blaster",
            designatedRangerId = "turbo_blue",
            passiveName = "Mountain Blaster Off-Road Sync",
            rangerBonusSummary = "+23% Ranger Expedition Rating",
            zordBonusSummary = "+25% Zord Rating & +16% Yield",
            rangerRatingBonusPct = 0.23f,
            rewardYieldBonusPct = 0.16f,
            accentColor = RangerBlue,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_turbo_desert_thunder",
            designatedRangerId = "turbo_green",
            passiveName = "Desert Thunder Heavy Torque",
            rangerBonusSummary = "+23% Ranger Expedition Rating",
            zordBonusSummary = "+25% Zord Rating & +16% Yield",
            rangerRatingBonusPct = 0.23f,
            rewardYieldBonusPct = 0.16f,
            accentColor = DragonEmerald,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_turbo_dune_star",
            designatedRangerId = "turbo_yellow",
            passiveName = "Dune Star Velocity Drift",
            rangerBonusSummary = "+23% Ranger Expedition Rating",
            zordBonusSummary = "+25% Zord Rating & +16% Yield",
            rangerRatingBonusPct = 0.23f,
            rewardYieldBonusPct = 0.16f,
            accentColor = RangerYellow,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_turbo_wind_chaser",
            designatedRangerId = "turbo_pink",
            passiveName = "Wind Chaser Slipstream Link",
            rangerBonusSummary = "+23% Ranger Expedition Rating",
            zordBonusSummary = "+25% Zord Rating & +16% Yield",
            rangerRatingBonusPct = 0.23f,
            rewardYieldBonusPct = 0.16f,
            accentColor = Color(0xFFEC4899),
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_turbo_megazord",
            designatedRangerId = "turbo_red",
            passiveName = "Shift Into Turbo Command",
            rangerBonusSummary = "+25% Ranger Expedition Rating",
            zordBonusSummary = "+28% Zord Rating & +20% Yield",
            rangerRatingBonusPct = 0.25f,
            zordRatingBonusPct = 0.28f,
            rewardYieldBonusPct = 0.20f,
            accentColor = MorphinGold,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_robo_racer",
            designatedRangerId = "turbo_blue_centurion",
            passiveName = "Intergalactic Siren Protocol",
            rangerBonusSummary = "+26% Ranger Expedition Rating",
            zordBonusSummary = "+28% Zord Rating & +20% Yield",
            rangerRatingBonusPct = 0.26f,
            zordRatingBonusPct = 0.28f,
            rewardYieldBonusPct = 0.20f,
            accentColor = CyberCyan,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_crimson_beetle",
            designatedRangerId = "ninja_crimson",
            passiveName = "Crimson Insectizord Volt Link",
            rangerBonusSummary = "+24% Ranger Expedition Rating",
            zordBonusSummary = "+26% Zord Rating & +18% Yield",
            rangerRatingBonusPct = 0.24f,
            zordRatingBonusPct = 0.26f,
            rewardYieldBonusPct = 0.18f,
            accentColor = Color(0xFF991B1B),
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_navy_beetle",
            designatedRangerId = "ninja_navy",
            passiveName = "Navy Beetlezord Megavolt Link",
            rangerBonusSummary = "+24% Ranger Expedition Rating",
            zordBonusSummary = "+26% Zord Rating & +18% Yield",
            rangerRatingBonusPct = 0.24f,
            zordRatingBonusPct = 0.26f,
            rewardYieldBonusPct = 0.18f,
            accentColor = RangerBlue,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_samurai_star",
            designatedRangerId = "ninja_green",
            passiveName = "Samurai Star Chopper Link",
            rangerBonusSummary = "+25% Ranger Expedition Rating",
            zordBonusSummary = "+27% Zord Rating & +19% Yield",
            rangerRatingBonusPct = 0.25f,
            zordRatingBonusPct = 0.27f,
            rewardYieldBonusPct = 0.19f,
            accentColor = DragonEmerald,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_auric_giant",
            designatedRangerId = "zeo_auric",
            passiveName = "Key of Auric Giant Resonance",
            rangerBonusSummary = "+25% Ranger Expedition Rating",
            zordBonusSummary = "+27% Giant Form Rating & +19% Yield",
            rangerRatingBonusPct = 0.25f,
            zordRatingBonusPct = 0.27f,
            rewardYieldBonusPct = 0.19f,
            accentColor = MorphinGold,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_ninjor_battle_mode",
            designatedRangerId = "mmpr_ninjor",
            passiveName = "Temple of Power Battle Link",
            rangerBonusSummary = "+25% Ranger Expedition Rating",
            zordBonusSummary = "+27% Battle Mode Rating & +19% Yield",
            rangerRatingBonusPct = 0.25f,
            zordRatingBonusPct = 0.27f,
            rewardYieldBonusPct = 0.19f,
            accentColor = RangerCrimson,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_tor_shuttle",
            designatedRangerId = "ranger_turtle",
            passiveName = "Master Kaku's Tectonic Bastion Link",
            rangerBonusSummary = "+26% Ranger Expedition Rating",
            zordBonusSummary = "+28% Carrier Fortress Rating & +20% Yield",
            rangerRatingBonusPct = 0.26f,
            zordRatingBonusPct = 0.28f,
            rewardYieldBonusPct = 0.20f,
            accentColor = Color(0xFF0F5A38),
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_max_solarzord",
            designatedRangerId = "ranger_titanium",
            passiveName = "Lightspeed Solar Reactor Link",
            rangerBonusSummary = "+26% Ranger Expedition Rating",
            zordBonusSummary = "+28% Max Solarzord Rating & +20% Yield",
            rangerRatingBonusPct = 0.26f,
            zordRatingBonusPct = 0.28f,
            rewardYieldBonusPct = 0.20f,
            accentColor = MorphinGold,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_red_dragon_thunder",
            designatedRangerId = "dairanger_red",
            passiveName = "Heavenly Fire Dragon Resonance",
            rangerBonusSummary = "+26% Ranger Expedition Rating",
            zordBonusSummary = "+28% Red Dragon Zord Rating & +20% Yield",
            rangerRatingBonusPct = 0.26f,
            zordRatingBonusPct = 0.28f,
            rewardYieldBonusPct = 0.20f,
            accentColor = RangerCrimson,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_astro_megazord",
            designatedRangerId = "in_space_red",
            passiveName = "Astro Megaship Hyper-Docking",
            rangerBonusSummary = "+26% Ranger Expedition Rating",
            zordBonusSummary = "+28% Astro Megazord Rating & +20% Yield",
            rangerRatingBonusPct = 0.26f,
            zordRatingBonusPct = 0.28f,
            rewardYieldBonusPct = 0.20f,
            accentColor = RangerBlue,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_condor_galactazord",
            designatedRangerId = "lost_galaxy_green",
            passiveName = "Condor Galactabeast Aero-Link",
            rangerBonusSummary = "+26% Ranger Expedition Rating",
            zordBonusSummary = "+28% Galactazord Rating & +20% Yield",
            rangerRatingBonusPct = 0.26f,
            zordRatingBonusPct = 0.28f,
            rewardYieldBonusPct = 0.20f,
            accentColor = DragonEmerald,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_stratoforce_megazord",
            designatedRangerId = "lost_galaxy_phoenix",
            passiveName = "Stratoforce Phoenix Megazord Link",
            rangerBonusSummary = "+27% Ranger Expedition Rating",
            zordBonusSummary = "+30% Megazord Rating & +22% Yield",
            rangerRatingBonusPct = 0.27f,
            zordRatingBonusPct = 0.30f,
            rewardYieldBonusPct = 0.22f,
            accentColor = CyberCyan,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_mega_winger",
            designatedRangerId = "in_space_silver",
            passiveName = "KO-35 Mega Winger Flight Link",
            rangerBonusSummary = "+26% Ranger Expedition Rating",
            zordBonusSummary = "+28% Mega Winger Rating & +20% Yield",
            rangerRatingBonusPct = 0.26f,
            zordRatingBonusPct = 0.28f,
            rewardYieldBonusPct = 0.20f,
            accentColor = CyberCyan,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_super_zeo_1",
            designatedRangerId = "zeo_gold",
            passiveName = "Triforian Super Zeo Gem I Link",
            rangerBonusSummary = "+25% Ranger Expedition Rating",
            zordBonusSummary = "+27% Super Zeo I Rating & +18% Yield",
            rangerRatingBonusPct = 0.25f,
            zordRatingBonusPct = 0.27f,
            rewardYieldBonusPct = 0.18f,
            accentColor = Color(0xFFEC4899),
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_super_zeo_2",
            designatedRangerId = "zeo_gold",
            passiveName = "Triforian Super Zeo Gem II Link",
            rangerBonusSummary = "+25% Ranger Expedition Rating",
            zordBonusSummary = "+27% Super Zeo II Rating & +18% Yield",
            rangerRatingBonusPct = 0.25f,
            zordRatingBonusPct = 0.27f,
            rewardYieldBonusPct = 0.18f,
            accentColor = MorphinGold,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_super_zeo_3",
            designatedRangerId = "zeo_gold",
            passiveName = "Triforian Super Zeo Gem III Link",
            rangerBonusSummary = "+25% Ranger Expedition Rating",
            zordBonusSummary = "+27% Super Zeo III Rating & +18% Yield",
            rangerRatingBonusPct = 0.25f,
            zordRatingBonusPct = 0.27f,
            rewardYieldBonusPct = 0.18f,
            accentColor = RangerBlue,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_super_zeo_4",
            designatedRangerId = "zeo_gold",
            passiveName = "Triforian Super Zeo Gem IV Link",
            rangerBonusSummary = "+25% Ranger Expedition Rating",
            zordBonusSummary = "+27% Super Zeo IV Rating & +18% Yield",
            rangerRatingBonusPct = 0.25f,
            zordRatingBonusPct = 0.27f,
            rewardYieldBonusPct = 0.18f,
            accentColor = DragonEmerald,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_super_zeo_5",
            designatedRangerId = "zeo_gold",
            passiveName = "Triforian Super Zeo Gem V Link",
            rangerBonusSummary = "+26% Ranger Expedition Rating",
            zordBonusSummary = "+28% Super Zeo V Rating & +19% Yield",
            rangerRatingBonusPct = 0.26f,
            zordRatingBonusPct = 0.28f,
            rewardYieldBonusPct = 0.19f,
            accentColor = RangerCrimson,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_super_zeo_megazord",
            designatedRangerId = "zeo_gold",
            passiveName = "Trey of Triforia Five-Gem Command",
            rangerBonusSummary = "+27% Ranger Expedition Rating",
            zordBonusSummary = "+30% Super Zeo Megazord Rating & +22% Yield",
            rangerRatingBonusPct = 0.27f,
            zordRatingBonusPct = 0.30f,
            rewardYieldBonusPct = 0.22f,
            accentColor = MorphinGold,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_artillatron",
            designatedRangerId = "ranger_phantom",
            passiveName = "Phantom Turbo Arsenal Link",
            rangerBonusSummary = "+26% Phantom Ranger Expedition Rating",
            zordBonusSummary = "+28% Artillatron Rating & +20% Yield",
            rangerRatingBonusPct = 0.26f,
            zordRatingBonusPct = 0.28f,
            rewardYieldBonusPct = 0.20f,
            accentColor = RangerCrimson,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_pyramidas",
            designatedRangerId = "zeo_gold",
            passiveName = "Triforian Pyramid Sovereign Link",
            rangerBonusSummary = "+28% Gold Zeo Expedition Rating",
            zordBonusSummary = "+30% Pyramidas Rating & +22% Yield",
            rangerRatingBonusPct = 0.28f,
            zordRatingBonusPct = 0.30f,
            rewardYieldBonusPct = 0.22f,
            accentColor = MorphinGold,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_artillatron",
            designatedRangerId = "ranger_phantom",
            passiveName = "Phantom Turbo Arsenal Link",
            rangerBonusSummary = "+26% Phantom Ranger Expedition Rating",
            zordBonusSummary = "+28% Artillatron Rating & +20% Yield",
            rangerRatingBonusPct = 0.26f,
            zordRatingBonusPct = 0.28f,
            rewardYieldBonusPct = 0.20f,
            accentColor = RangerCrimson,
        ),
        ZordRangerPartnershipDef(
            zordId = "zord_pyramidas",
            designatedRangerId = "zeo_gold",
            passiveName = "Triforian Pyramid Sovereign Link",
            rangerBonusSummary = "+28% Gold Zeo Expedition Rating",
            zordBonusSummary = "+30% Pyramidas Rating & +22% Yield",
            rangerRatingBonusPct = 0.28f,
            zordRatingBonusPct = 0.30f,
            rewardYieldBonusPct = 0.22f,
            accentColor = MorphinGold,
        ),
        ZordRangerPartnershipDef(
            zordId = AuricConquerorRules.TOROZORD_ID,
            designatedRangerId = AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID,
            passiveName = "Magna Defender Taurus Command",
            rangerBonusSummary = "+27% Magna Defender Expedition Rating",
            zordBonusSummary = "+29% Torozord Rating & +21% Yield",
            rangerRatingBonusPct = 0.27f,
            zordRatingBonusPct = 0.29f,
            rewardYieldBonusPct = 0.21f,
            accentColor = MorphinGold,
        ),
    )

    private val byZordId: Map<String, ZordRangerPartnershipDef> = allPartnerships.associateBy { it.zordId }

    fun partnershipForZord(zordId: String): ZordRangerPartnershipDef? = byZordId[zordId]

    fun evaluateExpeditionPartnership(
        rangerId: String?,
        zordId: String?,
    ): ZordExpeditionPartnershipResult {
        if (rangerId.isNullOrBlank() || zordId.isNullOrBlank()) {
            return ZordExpeditionPartnershipResult(
                isActive = false,
                definition = zordId?.let { byZordId[it] },
                rangerId = rangerId,
                zordId = zordId,
                rangerRatingMultiplier = 1f,
                zordRatingMultiplier = 1f,
                rewardYieldMultiplier = 1f,
                statusLabel = "No Zord Partner Assigned",
            )
        }
        val def = byZordId[zordId]
        val matched = def != null && def.designatedRangerId == rangerId
        return if (matched && def != null) {
            ZordExpeditionPartnershipResult(
                isActive = true,
                definition = def,
                rangerId = rangerId,
                zordId = zordId,
                rangerRatingMultiplier = 1f + def.rangerRatingBonusPct,
                zordRatingMultiplier = 1f + def.zordRatingBonusPct,
                rewardYieldMultiplier = 1f + def.rewardYieldBonusPct,
                statusLabel = "PARTNERSHIP ACTIVE • ${def.passiveName}",
            )
        } else {
            val expectedName = def?.designatedRangerId?.let { GameCatalog.getRanger(it)?.name } ?: "Designated Pilot"
            ZordExpeditionPartnershipResult(
                isActive = false,
                definition = def,
                rangerId = rangerId,
                zordId = zordId,
                rangerRatingMultiplier = 1f,
                zordRatingMultiplier = 1f,
                rewardYieldMultiplier = 1f,
                statusLabel = "Compatible Deployment (Partner: $expectedName)",
            )
        }
    }
}

enum class ExpeditionDifficulty(
    val key: String,
    val label: String,
    val shortLabel: String,
    val durationSeconds: Long,
    val targetPowerMultiplier: Float,
    val rewardMultiplier: Float,
    val passXpMultiplier: Float,
    val accentColor: Color,
) {
    STANDARD("standard", "Standard", "STD", 120L, 1.00f, 1.00f, 1.00f, DragonEmerald),
    VETERAN("veteran", "Veteran", "VET", 240L, 1.45f, 1.45f, 1.35f, CyberCyan),
    ELITE("elite", "Elite", "ELT", 360L, 1.95f, 1.95f, 1.75f, MorphinGold),
    OVERDRIVE("overdrive", "Overdrive", "OVR", 600L, 3.40f, 3.25f, 2.85f, RangerCrimson);

    companion object {
        const val LEGACY_MASTER_KEY: String = "master"

        fun isLegacyMasterKey(key: String?): Boolean =
            key?.trim()?.equals(LEGACY_MASTER_KEY, ignoreCase = true) == true

        /**
         * Resolves a persisted difficulty key safely.
         * Legacy saved "master" Expedition records normalize cleanly to [OVERDRIVE]
         * so in-flight or saved legacy deployments remain playable and collectible.
         */
        fun fromKey(key: String?): ExpeditionDifficulty {
            val normalized = key?.trim()?.lowercase().orEmpty()
            if (normalized == LEGACY_MASTER_KEY) return OVERDRIVE
            return entries.find { it.key == normalized } ?: STANDARD
        }

        fun normalizeKey(key: String?): String = fromKey(key).key
    }
}

enum class ExpeditionGrade(
    val code: String,
    val label: String,
    val minPerformanceRatio: Float,
    val rewardScalar: Float,
    val xpScalar: Float,
    val accentColor: Color,
) {
    S("S", "S-Rank", 1.35f, 1.55f, 1.45f, MorphinGold),
    A("A", "A-Rank", 1.05f, 1.30f, 1.25f, DragonEmerald),
    B("B", "B-Rank", 0.78f, 1.10f, 1.10f, CyberCyan),
    C("C", "C-Rank", 0.50f, 0.90f, 0.95f, RangerYellow),
    D("D", "D-Rank", 0.00f, 0.72f, 0.80f, Color(0xFF94A3B8));

    companion object {
        fun evaluate(performanceRatio: Float): ExpeditionGrade =
            entries.firstOrNull { performanceRatio >= it.minPerformanceRatio } ?: D
    }
}

enum class ExpeditionBiome(val label: String) {
    ANGEL_GROVE_HIGHWAY("Angel Grove Highway"),
    TURBO_SPEEDWAY("Turbo Speedway"),
    MOUNTAIN_CANYON("Mountain Canyon"),
    DESERT_FOUNDRY("Desert Foundry"),
    STARLIGHT_DUNES("Starlight Dunes"),
    COASTAL_WIND_CLIFFS("Coastal Wind Cliffs"),
    SUBCRAFT_VAULT("Divatox Subcraft Vault"),
}

data class ExpeditionChallengeDef(
    val id: String,
    val title: String,
    val description: String,
    val targetExpeditionId: String,
    val isSatisfied: (PlayerProfile) -> Boolean,
    val progressText: (PlayerProfile) -> String,
)

data class ExpeditionDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val seasonTag: String,
    val featuredRangerId: String,
    val biome: ExpeditionBiome,
    val accentColor: Color,
    val baseTargetPower: Int,
    val baseExpeditionGems: Int,
    val basePowerCoins: Int,
    val baseMorphinCrystals: Int,
    val baseUpgradeCores: Int,
    val basePassXp: Int,
    val crystalColor: GemColor,
    val isFeaturedSeason: Boolean = false,
    val isHiddenPrestige: Boolean = false,
    val guaranteedFirstClearRangerId: String? = null,
    val unlockChallengeId: String? = null,
    val active: Boolean = true,
) {
    val recommendedLevel: Int
        get() = ((baseTargetPower - 700).coerceAtLeast(0) / 40 + 4).coerceIn(1, 100)
}

@Serializable
data class ActiveExpeditionDeployment(
    val expeditionId: String = "",
    val rangerId: String = "",
    val zordId: String = "",
    val difficultyKey: String = ExpeditionDifficulty.STANDARD.key,
    val startedAtMs: Long = 0L,
    val durationMs: Long = 120_000L,
) {
    val completesAtMs: Long get() = startedAtMs + durationMs

    fun remainingMs(nowMs: Long = System.currentTimeMillis()): Long =
        (completesAtMs - nowMs).coerceAtLeast(0L)

    fun progressFraction(nowMs: Long = System.currentTimeMillis()): Float {
        if (durationMs <= 0L) return 1f
        return ((nowMs - startedAtMs).toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    }

    fun isReady(nowMs: Long = System.currentTimeMillis()): Boolean = nowMs >= completesAtMs
}

data class ExpeditionRewardPreview(
    val projectedStars: Int,
    val projectedScore: Int,
    val performanceBreakdown: PerformanceBreakdown,
    val projectedGrade: ExpeditionGrade, // Retained for backward-compatibility; primary UI uses projectedStars (1..5★)
    val performanceRatio: Float,
    val totalEffectivePower: Int,
    val targetPower: Int,
    val partnership: ZordExpeditionPartnershipResult,
    val expeditionGems: Int,
    val powerCoins: Int,
    val morphinCrystals: Int,
    val upgradeCores: Int,
    val colorCrystalColor: GemColor,
    val colorCrystalAmount: Int,
    val materialX: Int,
    val passXp: Int,
    val guaranteesRangerUnlockId: String?,
)

data class ExpeditionCompletionReport(
    val expeditionId: String,
    val expeditionTitle: String,
    val difficulty: ExpeditionDifficulty,
    val starsEarned: Int,
    val performanceScore: Int,
    val previousBestStars: Int,
    val isNewStarRecord: Boolean,
    val performanceBreakdown: PerformanceBreakdown,
    val grade: ExpeditionGrade, // Retained for legacy compatibility; primary rating is starsEarned (1..5★)
    val partnershipActivated: Boolean,
    val partnershipName: String?,
    val expeditionGemsEarned: Int,
    val powerCoinsEarned: Int,
    val morphinCrystalsEarned: Int,
    val upgradeCoresEarned: Int,
    val colorCrystalColor: GemColor,
    val colorCrystalAmount: Int,
    val materialXEarned: Int,
    val passXpEarned: Int,
    val previousPassLevel: Int,
    val newPassLevel: Int,
    val unlockedRangerId: String?,
    val unlockedShopRangerId: String?,
)

/**
 * Extensible Expedition catalog supporting Turbo Season + standard & prestige expeditions,
 * with clean registration helpers for future content updates.
 */
object ExpeditionCatalog {

    const val STAT_TOTAL_COMPLETED = "total_completed"
    const val STAT_ZORD_DEPLOYMENTS = "zord_deployments"
    const val STAT_GRADE_B_PLUS = "grade_b_plus"
    const val STAT_GRADE_S = "grade_s"
    const val STAT_TURBO_COMPLETED = "turbo_completed"

    val challenges: List<ExpeditionChallengeDef> = listOf(
        ExpeditionChallengeDef(
            id = "chal_turbo_red",
            title = "Ignition Check",
            description = "Complete 1 Expedition OR reach Expedition Pass Lv. 2",
            targetExpeditionId = "exp_turbo_red",
            isSatisfied = { p ->
                (p.expeditionStats[STAT_TOTAL_COMPLETED] ?: 0L) >= 1L ||
                    ExpeditionPassCatalog.computeSnapshot(p).currentLevel >= 2
            },
            progressText = { p ->
                val done = (p.expeditionStats[STAT_TOTAL_COMPLETED] ?: 0L).coerceAtMost(1L)
                "Expeditions $done/1 or Pass Lv.${ExpeditionPassCatalog.computeSnapshot(p).currentLevel}/2"
            },
        ),
        ExpeditionChallengeDef(
            id = "chal_turbo_blue",
            title = "Off-Road Telemetry",
            description = "Complete 2 Expeditions OR reach Expedition Pass Lv. 5",
            targetExpeditionId = "exp_turbo_blue",
            isSatisfied = { p ->
                (p.expeditionStats[STAT_TOTAL_COMPLETED] ?: 0L) >= 2L ||
                    ExpeditionPassCatalog.computeSnapshot(p).currentLevel >= 5
            },
            progressText = { p ->
                val done = (p.expeditionStats[STAT_TOTAL_COMPLETED] ?: 0L).coerceAtMost(2L)
                "Expeditions $done/2 or Pass Lv.${ExpeditionPassCatalog.computeSnapshot(p).currentLevel}/5"
            },
        ),
        ExpeditionChallengeDef(
            id = "chal_turbo_green",
            title = "Heavy Zord Assist",
            description = "Complete 1 Expedition with a Zord OR reach Expedition Pass Lv. 10",
            targetExpeditionId = "exp_turbo_green",
            isSatisfied = { p ->
                (p.expeditionStats[STAT_ZORD_DEPLOYMENTS] ?: 0L) >= 1L ||
                    ExpeditionPassCatalog.computeSnapshot(p).currentLevel >= 10
            },
            progressText = { p ->
                val done = (p.expeditionStats[STAT_ZORD_DEPLOYMENTS] ?: 0L).coerceAtMost(1L)
                "Zord Runs $done/1 or Pass Lv.${ExpeditionPassCatalog.computeSnapshot(p).currentLevel}/10"
            },
        ),
        ExpeditionChallengeDef(
            id = "chal_turbo_yellow",
            title = "Precision Velocity",
            description = "Earn 3★ or higher on 2 Expeditions OR reach Expedition Pass Lv. 16",
            targetExpeditionId = "exp_turbo_yellow",
            isSatisfied = { p ->
                (p.expeditionStats[STAT_GRADE_B_PLUS] ?: 0L) >= 2L ||
                    ExpeditionPassCatalog.computeSnapshot(p).currentLevel >= 16
            },
            progressText = { p ->
                val done = (p.expeditionStats[STAT_GRADE_B_PLUS] ?: 0L).coerceAtMost(2L)
                "3★+ Runs $done/2 or Pass Lv.${ExpeditionPassCatalog.computeSnapshot(p).currentLevel}/16"
            },
        ),
        ExpeditionChallengeDef(
            id = "chal_turbo_pink",
            title = "Slipstream Ace",
            description = "Complete 4 Expeditions OR reach Expedition Pass Lv. 24",
            targetExpeditionId = "exp_turbo_pink",
            isSatisfied = { p ->
                (p.expeditionStats[STAT_TOTAL_COMPLETED] ?: 0L) >= 4L ||
                    ExpeditionPassCatalog.computeSnapshot(p).currentLevel >= 24
            },
            progressText = { p ->
                val done = (p.expeditionStats[STAT_TOTAL_COMPLETED] ?: 0L).coerceAtMost(4L)
                "Expeditions $done/4 or Pass Lv.${ExpeditionPassCatalog.computeSnapshot(p).currentLevel}/24"
            },
        ),
    )

    private val defaultExpeditions: List<ExpeditionDef> = listOf(
        // Always-available starter standard expedition
        ExpeditionDef(
            id = "exp_grid_recon",
            title = "Angel Grove Grid Recon",
            subtitle = "Standard Patrol • Earn Expedition Gems & unlock Turbo Pass Challenges",
            seasonTag = "STANDARD",
            featuredRangerId = "mmpr_red",
            biome = ExpeditionBiome.ANGEL_GROVE_HIGHWAY,
            accentColor = DragonEmerald,
            baseTargetPower = 780,
            baseExpeditionGems = 38,
            basePowerCoins = 220,
            baseMorphinCrystals = 18,
            baseUpgradeCores = 2,
            basePassXp = 140,
            crystalColor = GemColor.RED,
            isFeaturedSeason = false,
            isHiddenPrestige = false,
            guaranteedFirstClearRangerId = null,
            unlockChallengeId = null,
        ),
        // 5 Featured Power Rangers Turbo Season Expeditions (All visible initially, unlocked via Pass Challenges)
        ExpeditionDef(
            id = "exp_turbo_red",
            title = "Red Lightning Highway Blitz",
            subtitle = "Turbo Featured • First Clear Guarantees Turbo Red & Unlocks Gem Shop",
            seasonTag = "TURBO SEASON",
            featuredRangerId = "turbo_red",
            biome = ExpeditionBiome.TURBO_SPEEDWAY,
            accentColor = RangerCrimson,
            baseTargetPower = 960,
            baseExpeditionGems = 65,
            basePowerCoins = 340,
            baseMorphinCrystals = 28,
            baseUpgradeCores = 3,
            basePassXp = 360,
            crystalColor = GemColor.RED,
            isFeaturedSeason = true,
            guaranteedFirstClearRangerId = "turbo_red",
            unlockChallengeId = "chal_turbo_red",
        ),
        ExpeditionDef(
            id = "exp_turbo_blue",
            title = "Mountain Blaster Canyon Run",
            subtitle = "Turbo Featured • First Clear Guarantees Turbo Blue & Unlocks Gem Shop",
            seasonTag = "TURBO SEASON",
            featuredRangerId = "turbo_blue",
            biome = ExpeditionBiome.MOUNTAIN_CANYON,
            accentColor = RangerBlue,
            baseTargetPower = 1080,
            baseExpeditionGems = 70,
            basePowerCoins = 360,
            baseMorphinCrystals = 30,
            baseUpgradeCores = 3,
            basePassXp = 380,
            crystalColor = GemColor.BLUE,
            isFeaturedSeason = true,
            guaranteedFirstClearRangerId = "turbo_blue",
            unlockChallengeId = "chal_turbo_blue",
        ),
        ExpeditionDef(
            id = "exp_turbo_green",
            title = "Desert Thunder Foundry Siege",
            subtitle = "Turbo Featured • First Clear Guarantees Turbo Green & Unlocks Gem Shop",
            seasonTag = "TURBO SEASON",
            featuredRangerId = "turbo_green",
            biome = ExpeditionBiome.DESERT_FOUNDRY,
            accentColor = DragonEmerald,
            baseTargetPower = 1200,
            baseExpeditionGems = 75,
            basePowerCoins = 390,
            baseMorphinCrystals = 32,
            baseUpgradeCores = 4,
            basePassXp = 410,
            crystalColor = GemColor.GREEN,
            isFeaturedSeason = true,
            guaranteedFirstClearRangerId = "turbo_green",
            unlockChallengeId = "chal_turbo_green",
        ),
        ExpeditionDef(
            id = "exp_turbo_yellow",
            title = "Dune Star Oasis Relay",
            subtitle = "Turbo Featured • First Clear Guarantees Turbo Yellow & Unlocks Gem Shop",
            seasonTag = "TURBO SEASON",
            featuredRangerId = "turbo_yellow",
            biome = ExpeditionBiome.STARLIGHT_DUNES,
            accentColor = RangerYellow,
            baseTargetPower = 1320,
            baseExpeditionGems = 80,
            basePowerCoins = 420,
            baseMorphinCrystals = 36,
            baseUpgradeCores = 4,
            basePassXp = 440,
            crystalColor = GemColor.YELLOW,
            isFeaturedSeason = true,
            guaranteedFirstClearRangerId = "turbo_yellow",
            unlockChallengeId = "chal_turbo_yellow",
        ),
        ExpeditionDef(
            id = "exp_turbo_pink",
            title = "Wind Chaser Coastal Intercept",
            subtitle = "Turbo Featured • First Clear Guarantees Turbo Pink & Unlocks Gem Shop",
            seasonTag = "TURBO SEASON",
            featuredRangerId = "turbo_pink",
            biome = ExpeditionBiome.COASTAL_WIND_CLIFFS,
            accentColor = Color(0xFFEC4899),
            baseTargetPower = 1440,
            baseExpeditionGems = 85,
            basePowerCoins = 450,
            baseMorphinCrystals = 40,
            baseUpgradeCores = 5,
            basePassXp = 475,
            crystalColor = GemColor.RED,
            isFeaturedSeason = true,
            guaranteedFirstClearRangerId = "turbo_pink",
            unlockChallengeId = "chal_turbo_pink",
        ),
        // Hidden Prestige Expedition unlocked after completing all 500 Expedition Pass levels
        ExpeditionDef(
            id = "exp_turbo_prestige_phantom",
            title = "Divatox's Subcraft Vault",
            subtitle = "Hidden Prestige Expedition • Massive Expedition Gems, Zord Materials & Prestige XP",
            seasonTag = "PRESTIGE HIDDEN",
            featuredRangerId = "turbo_blue_centurion",
            biome = ExpeditionBiome.SUBCRAFT_VAULT,
            accentColor = CyberCyan,
            baseTargetPower = 2050,
            baseExpeditionGems = 165,
            basePowerCoins = 800,
            baseMorphinCrystals = 75,
            baseUpgradeCores = 8,
            basePassXp = 750,
            crystalColor = GemColor.BLUE,
            isFeaturedSeason = true,
            isHiddenPrestige = true,
            guaranteedFirstClearRangerId = null,
            unlockChallengeId = null,
        ),
    )

    private val dynamicExpeditions: MutableList<ExpeditionDef> = defaultExpeditions.toMutableList()

    val allExpeditions: List<ExpeditionDef> get() = dynamicExpeditions.filter { it.active }

    val turboFeaturedExpeditions: List<ExpeditionDef>
        get() = allExpeditions.filter { it.isFeaturedSeason && !it.isHiddenPrestige }

    fun getExpedition(id: String): ExpeditionDef? = dynamicExpeditions.find { it.id == id }

    fun challengeFor(challengeId: String?): ExpeditionChallengeDef? =
        challengeId?.let { id -> challenges.find { it.id == id } }

    /**
     * Supports adding or removing expeditions cleanly in future content updates.
     */
    fun registerOrUpdateExpedition(def: ExpeditionDef) {
        val idx = dynamicExpeditions.indexOfFirst { it.id == def.id }
        if (idx >= 0) dynamicExpeditions[idx] = def else dynamicExpeditions.add(def)
    }

    fun deactivateExpedition(expeditionId: String) {
        val idx = dynamicExpeditions.indexOfFirst { it.id == expeditionId }
        if (idx >= 0) {
            dynamicExpeditions[idx] = dynamicExpeditions[idx].copy(active = false)
        }
    }

    fun visibleExpeditions(profile: PlayerProfile): List<ExpeditionDef> {
        val prestigeUnlocked = ExpeditionPassCatalog.isPrestigeUnlocked(profile)
        return allExpeditions.filter { def ->
            !def.isHiddenPrestige || prestigeUnlocked || def.id in profile.activeExpeditions
        }
    }

    fun isExpeditionUnlocked(def: ExpeditionDef, profile: PlayerProfile): Boolean {
        if (def.isHiddenPrestige) return ExpeditionPassCatalog.isPrestigeUnlocked(profile)
        val challenge = challengeFor(def.unlockChallengeId) ?: return true
        return challenge.isSatisfied(profile)
    }
}

object ExpeditionEngine {

    /**
     * Computes Expedition target Power Rating cleanly from each expedition's baseline
     * and the selected [ExpeditionDifficulty] tier.
     */
    fun targetPowerFor(expedition: ExpeditionDef, difficulty: ExpeditionDifficulty): Int =
        (expedition.baseTargetPower * difficulty.targetPowerMultiplier).roundToInt().coerceAtLeast(100)

    /** Deterministic ledger key for atomic, idempotent Expedition reward claims. */
    fun deploymentClaimKey(expeditionId: String, startedAtMs: Long): String =
        "exp_deploy:$expeditionId:$startedAtMs"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /**
     * Normalizes legacy saved deployment records (e.g. removed "master" difficulty,
     * 5-part pipe records with blank expeditionId, or corrupted negative/excessive durations)
     * without altering startedAtMs or assigned Ranger/Zord.
     */
    fun normalizeDeployment(
        deployment: ActiveExpeditionDeployment,
        fallbackExpeditionId: String = "",
    ): ActiveExpeditionDeployment {
        val normalizedDifficulty = ExpeditionDifficulty.normalizeKey(deployment.difficultyKey)
        val maxDurationMs = ExpeditionDifficulty.OVERDRIVE.durationSeconds * 1000L * 2L
        val safeDuration = if (deployment.durationMs in 1L..maxDurationMs) {
            deployment.durationMs
        } else {
            ExpeditionDifficulty.fromKey(normalizedDifficulty).durationSeconds * 1000L
        }
        val safeExpId = deployment.expeditionId.ifBlank { fallbackExpeditionId }
        return if (
            deployment.difficultyKey == normalizedDifficulty &&
            deployment.durationMs == safeDuration &&
            deployment.expeditionId == safeExpId
        ) {
            deployment
        } else {
            deployment.copy(
                expeditionId = safeExpId,
                difficultyKey = normalizedDifficulty,
                durationMs = safeDuration,
            )
        }
    }

    fun encodeDeployment(deployment: ActiveExpeditionDeployment): String =
        json.encodeToString(normalizeDeployment(deployment))

    fun decodeDeployment(raw: String, fallbackExpeditionId: String = ""): ActiveExpeditionDeployment? = runCatching {
        val trimmed = raw.trim()
        if (trimmed.startsWith("{")) {
            normalizeDeployment(
                deployment = json.decodeFromString<ActiveExpeditionDeployment>(trimmed),
                fallbackExpeditionId = fallbackExpeditionId,
            )
        } else if (trimmed.contains("|")) {
            val parts = trimmed.split("|")
            val dep = when (parts.size) {
                5 -> ActiveExpeditionDeployment(
                    expeditionId = fallbackExpeditionId,
                    difficultyKey = parts[0],
                    rangerId = parts[1],
                    zordId = parts[2],
                    startedAtMs = parts[3].toLongOrNull() ?: 0L,
                    durationMs = parts[4].toLongOrNull() ?: 0L,
                )
                6 -> ActiveExpeditionDeployment(
                    expeditionId = parts[0].ifBlank { fallbackExpeditionId },
                    rangerId = parts[1],
                    zordId = parts[2],
                    difficultyKey = parts[3],
                    startedAtMs = parts[4].toLongOrNull() ?: 0L,
                    durationMs = parts[5].toLongOrNull() ?: 0L,
                )
                else -> json.decodeFromString<ActiveExpeditionDeployment>(trimmed)
            }
            normalizeDeployment(dep, fallbackExpeditionId = fallbackExpeditionId)
        } else {
            normalizeDeployment(
                deployment = json.decodeFromString<ActiveExpeditionDeployment>(trimmed),
                fallbackExpeditionId = fallbackExpeditionId,
            )
        }
    }.getOrNull()

    fun activeDeployments(profile: PlayerProfile): List<ActiveExpeditionDeployment> =
        profile.activeExpeditions.entries.mapNotNull { (expKey, raw) ->
            if (ExpeditionCatalog.getExpedition(expKey) == null) {
                null
            } else {
                decodeDeployment(raw, fallbackExpeditionId = expKey)
            }
        }

    fun activeDeploymentFor(profile: PlayerProfile, expeditionId: String): ActiveExpeditionDeployment? =
        profile.activeExpeditions[expeditionId]?.let { decodeDeployment(it, fallbackExpeditionId = expeditionId) }

    fun busyRangerIds(profile: PlayerProfile, excludeExpeditionId: String? = null): Set<String> =
        activeDeployments(profile)
            .filter { it.expeditionId != excludeExpeditionId }
            .map { it.rangerId }
            .filter { it.isNotBlank() }
            .toSet()

    fun busyZordIds(profile: PlayerProfile, excludeExpeditionId: String? = null): Set<String> =
        activeDeployments(profile)
            .filter { it.expeditionId != excludeExpeditionId }
            .map { it.zordId }
            .filter { it.isNotBlank() }
            .toSet()

    /**
     * Evaluates performance, partnership passive, projected grade (S..D), and rewards.
     * Note: No featured-Ranger assignment restrictions and no matching-featured-Ranger bonus!
     * Only the Ranger-Zord Partnership Passive activates when a Ranger is paired with their own Zord.
     */
    fun evaluateDeployment(
        expedition: ExpeditionDef,
        difficulty: ExpeditionDifficulty,
        rangerId: String,
        zordId: String?,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        profile: PlayerProfile,
    ): ExpeditionRewardPreview {
        val rangerDef = GameCatalog.getRanger(rangerId)
        val ownedRanger = ownedRangers.find { it.rangerId == rangerId }
        val baseRangerPower = if (rangerDef != null && ownedRanger?.unlocked == true) {
            GameCatalog.computeRangerPower(rangerDef, ownedRanger)
        } else {
            0
        }

        val zordDef = zordId?.takeIf { it.isNotBlank() }?.let { GameCatalog.getZord(it) }
        val ownedZord = zordId?.takeIf { it.isNotBlank() }?.let { id ->
            ownedZords.find { it.zordId == id && it.unlocked }
        }
        val baseZordPower = if (zordDef != null && ownedZord != null) {
            GameCatalog.computeZordPower(zordDef, ownedZord)
        } else {
            0
        }

        val partnership = ZordPartnershipCatalog.evaluateExpeditionPartnership(rangerId, ownedZord?.zordId)

        val effectiveRangerPower = (baseRangerPower * partnership.rangerRatingMultiplier).roundToInt()
        // Zord power contributes smoothly at 0.35x scale so high-rank Zords elevate grades without trivializing Overdrive
        val effectiveZordContribution = (baseZordPower * 0.35f * partnership.zordRatingMultiplier).roundToInt()
        val totalPower = effectiveRangerPower + effectiveZordContribution
        val targetPower = targetPowerFor(expedition, difficulty)
        val ratio = totalPower.toFloat() / targetPower.toFloat()
        val breakdown = PerformanceRatingEngine.evaluateExpedition(
            ExpeditionScoringInput(
                difficulty = difficulty,
                performanceRatio = ratio,
                partnershipActive = partnership.isActive,
                zordDeployed = ownedZord != null,
                rangerLevel = (ownedRanger?.level ?: 1L).toInt(),
                recommendedLevel = expedition.recommendedLevel,
            ),
        )
        val stars = breakdown.stars.coerceIn(1, 5)
        val legacyGrade = ExpeditionGrade.evaluate(ratio)

        val starRewardScalar = PerformanceRatingConfig.expeditionRewardMultiplierForStars(stars)
        val starXpScalar = PerformanceRatingConfig.expeditionXpMultiplierForStars(stars)
        val rewardMult = difficulty.rewardMultiplier * starRewardScalar * partnership.rewardYieldMultiplier
        val xpMult = difficulty.passXpMultiplier * starXpScalar * (if (partnership.isActive) 1.12f else 1.0f)

        val firstClearAvailable = expedition.guaranteedFirstClearRangerId != null &&
            (profile.completedExpeditionCounts[expedition.id] ?: 0L) == 0L

        return ExpeditionRewardPreview(
            projectedStars = stars,
            projectedScore = breakdown.totalScore,
            performanceBreakdown = breakdown,
            projectedGrade = legacyGrade,
            performanceRatio = ratio,
            totalEffectivePower = totalPower,
            targetPower = targetPower,
            partnership = partnership,
            expeditionGems = (expedition.baseExpeditionGems * rewardMult).roundToInt().coerceAtLeast(12),
            powerCoins = (expedition.basePowerCoins * rewardMult).roundToInt().coerceAtLeast(80),
            morphinCrystals = (expedition.baseMorphinCrystals * rewardMult).roundToInt().coerceAtLeast(6),
            upgradeCores = (expedition.baseUpgradeCores * difficulty.rewardMultiplier * starRewardScalar).roundToInt().coerceAtLeast(1),
            colorCrystalColor = expedition.crystalColor,
            colorCrystalAmount = (2f * difficulty.rewardMultiplier * starRewardScalar).roundToInt().coerceAtLeast(1),
            materialX = if (difficulty.ordinal >= ExpeditionDifficulty.VETERAN.ordinal || stars >= 5) {
                (1 + difficulty.ordinal).coerceAtMost(5)
            } else {
                1
            },
            passXp = (expedition.basePassXp * xpMult).roundToInt().coerceAtLeast(60)
                .coerceAtMost(SecureRewardClaimEngine.MAX_SINGLE_EXPEDITION_PASS_XP.toInt()),
            guaranteesRangerUnlockId = if (firstClearAvailable) expedition.guaranteedFirstClearRangerId else null,
        )
    }

    fun formatCountdown(remainingMs: Long): String {
        val totalSec = ((remainingMs + 999L) / 1000L).coerceAtLeast(0L)
        val hours = totalSec / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L
        return if (hours > 0L) {
            String.format("%02d:%02d:%02d", hours, mins, secs)
        } else {
            String.format("%02d:%02d", mins, secs)
        }
    }
}
