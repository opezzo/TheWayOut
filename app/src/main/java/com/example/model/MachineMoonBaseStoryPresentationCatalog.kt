package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.combat.OptionalMiniBossSignatureId
import com.example.ui.components.LivingGraphicNovelPresentation
import com.example.ui.components.LivingGraphicNovelTier
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson

object MachineMoonBaseStoryPresentationCatalog {
    fun bossConfrontationSequence(floorIndex: Int): LivingGraphicNovelPresentation {
        val (title, body) = when (floorIndex) {
            1 -> "KLANK & ORBUS — FOUNDRY OVERSEERS" to
                "Klank and Orbus seal the lunar blast doors and spin up the Machine Foundry's reinforcement relays."
            2 -> "PRINCE SPROCKET — POWER WORKSHOP" to
                "Prince Sprocket hijacks the dynamo circuit relays to supercharge his clockwork guardians."
            3 -> "PRINCESS ARCHERINA — TARGETING GALLERY" to
                "Princess Archerina locks orbital targeting arrays onto the Zeo team across the prism gallery."
            4 -> "PRINCE GASKET — HIGH-VOLTAGE ARENA" to
                "Prince Gasket energizes the arena's Tesla capacitors for a relentless gladiator trial."
            5 -> "QUEEN MACHINA — ROYAL OPTICAL SPIRE" to
                "Queen Machina activates the Imperial Monocle Relay, shielding her guard behind optical harmonics."
            else -> "EMPEROR KING MONDO — IMPERIAL THRONE" to
                "King Mondo rises from the Moon Base throne with the Sword of Damocles blazing in royal plasma."
        }
        return LivingGraphicNovelPresentation(
            id = "mmb_boss_intro_f$floorIndex",
            tier = LivingGraphicNovelTier.LEVEL_4_CONFRONTATION,
            kicker = "FLOOR $floorIndex BOSS CONFRONTATION",
            title = title,
            body = body,
            accentColor = RangerCrimson,
        )
    }

    fun optionalMiniBossIntro(miniBoss: OptionalMiniBossSignatureId): LivingGraphicNovelPresentation =
        LivingGraphicNovelPresentation(
            id = "mmb_miniboss_intro_${miniBoss.id}",
            tier = LivingGraphicNovelTier.LEVEL_2_SPOTLIGHT,
            kicker = "FLOOR ${miniBoss.floorNumber} ELITE SENTINEL",
            title = miniBoss.displayName,
            body = "${miniBoss.signatureMechanicName}: ${miniBoss.signatureDescription}",
            accentColor = MorphinGold,
        )

    fun floorBossVictoryReveal(floorIndex: Int): LivingGraphicNovelPresentation =
        LivingGraphicNovelPresentation(
            id = "mmb_boss_victory_f$floorIndex",
            tier = LivingGraphicNovelTier.LEVEL_3_REVEAL,
            kicker = "SECTOR $floorIndex CLEARED",
            title = "Machine Empire Defense Breached",
            body = "The Floor $floorIndex command seal shatters, unlocking the sector lift deeper into the Machine Moon Base.",
            accentColor = DragonEmerald,
        )

    fun kingMondoDefeatFinale(): LivingGraphicNovelPresentation =
        LivingGraphicNovelPresentation(
            id = "mmb_king_mondo_defeat_finale",
            tier = LivingGraphicNovelTier.LEVEL_4_CONFRONTATION,
            kicker = "MACHINE MOON BASE CONQUERED",
            title = "Emperor King Mondo Shattered!",
            body = "With all four Zeo sequences synchronized, King Mondo's imperial core overloads and the Throne Sanctum falls silent.",
            accentColor = MorphinGold,
        )

    fun secretDiscoveryBanner(secretName: String, floorIndex: Int): LivingGraphicNovelPresentation =
        LivingGraphicNovelPresentation(
            id = "mmb_secret_f${floorIndex}_${secretName.lowercase()}",
            tier = LivingGraphicNovelTier.LEVEL_1_BANNER,
            kicker = "GRID SCANNER DETECTION • FLOOR $floorIndex",
            title = "Hidden Chamber Revealed: $secretName",
            body = "Your Grid Scanner unmasked a concealed Machine Empire bulkhead on Floor $floorIndex.",
            accentColor = CyberCyan,
        )

    fun weaponPedestalActivatedReveal(
        pedestal: WeaponPedestalDef,
        activatedCount: Int,
    ): LivingGraphicNovelPresentation =
        LivingGraphicNovelPresentation(
            id = "mmb_pedestal_${pedestal.id}",
            tier = LivingGraphicNovelTier.LEVEL_3_REVEAL,
            kicker = "ZEO WEAPON PEDESTAL ($activatedCount/5)",
            title = "${pedestal.inspectedName} Resonates!",
            body = "Golden Zeo energy surges from Floor ${pedestal.floorIndex} toward the Zeo Crystal Sanctum.",
            accentColor = MorphinGold,
        )

    fun zeoCrystalAuraUnlockedReveal(): LivingGraphicNovelPresentation =
        LivingGraphicNovelPresentation(
            id = "mmb_zeo_crystal_aura_unlocked",
            tier = LivingGraphicNovelTier.LEVEL_4_CONFRONTATION,
            kicker = "ZEO CRYSTAL SANCTUM",
            title = "Zeo Crystal Aura Awakened!",
            body = "All five Zeo Weapon Pedestals align, saturating your squad with the radiant power of the Zeo Crystal.",
            accentColor = Color(0xFFFDE047),
        )
}
