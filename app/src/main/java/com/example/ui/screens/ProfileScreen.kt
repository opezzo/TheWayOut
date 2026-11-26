package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameCatalog
import com.example.model.OwnedRanger
import com.example.model.PlatePatternStyle
import com.example.model.PlayerInventory
import com.example.model.ProfileCatalog
import com.example.model.ProfilePlateDef
import com.example.model.ProfileStatsSnapshot
import com.example.model.ProfileTitleDef
import com.example.model.RangerDef
import com.example.model.RangerStarAndPrestigeCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.hd2d.Hd2dRangerHelmetArtwork
import com.example.ui.hd2d.Hd2dRangerSpritePreview
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Commander Profile Tab featuring customizable Profile Plates (applying live visual themes
 * to the banner), earnable Titles, Favorite Ranger HD-2D exhibition showcase, and Career Stats.
 */
@Composable
fun ProfileScreen(
    data: GameDashboardData,
    onUpdateProfile: (titleId: String?, plateId: String?, favoriteRangerId: String?) -> Unit,
    onInspectRanger: (String) -> Unit,
    onEquipCosmetics: (zordCosmeticId: String?, abilityVfxId: String?) -> Unit = { _, _ -> },
) {
    val stats = remember(data.profile, data.rangers, data.zords) {
        ProfileCatalog.computeStats(data.profile, data.rangers, data.zords)
    }
    val equippedTitle = remember(data.profile.equippedTitleId) {
        ProfileCatalog.getTitle(data.profile.equippedTitleId)
    }
    val equippedPlate = remember(data.profile.equippedPlateId) {
        ProfileCatalog.getPlate(data.profile.equippedPlateId)
    }

    val unlockedRangers = remember(data.rangers) {
        GameCatalog.rangers.mapNotNull { def ->
            val owned = data.rangers.find { it.rangerId == def.id && it.unlocked }
            if (owned != null) def to owned else null
        }
    }
    val favoritePair = remember(data.profile.favoriteRangerId, unlockedRangers) {
        unlockedRangers.find { it.first.id == data.profile.favoriteRangerId }
            ?: unlockedRangers.firstOrNull()
    }

    val favoriteSuitFormId = favoritePair?.first?.id?.let { data.profile.equippedSuits[it] }

    var showFavoritePicker by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("profile_screen"),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Dynamic Commander Profile Banner styled by the Equipped Plate & Title
            item(key = "profile_banner") {
                CommanderProfileBannerCard(
                    callsign = data.profile.callsign,
                    level = stats.commanderLevel,
                    title = equippedTitle,
                    plate = equippedPlate,
                    favoriteRanger = favoritePair?.first,
                    favoriteSuitFormId = favoriteSuitFormId,
                    squadPower = stats.squadPower,
                    battlesWon = stats.battlesWon,
                )
            }

            // 2. Favorite Ranger Exhibition Showcase
            if (favoritePair != null) {
                item(key = "favorite_ranger_exhibit") {
                    FavoriteRangerExhibitCard(
                        def = favoritePair.first,
                        owned = favoritePair.second,
                        suitFormId = favoriteSuitFormId,
                        plate = equippedPlate,
                        onChangeFavorite = { showFavoritePicker = true },
                        onInspect = { onInspectRanger(favoritePair.first.id) },
                    )
                }
            }

            // 3. Commander Career Stats Telemetry Grid
            item(key = "commander_stats_card") {
                CommanderStatsCard(
                    userId = data.profile.userId,
                    stats = stats,
                    plate = equippedPlate,
                )
            }

            // 4. Visual Cosmetics Loadout (Zord Finishes & Ability VFX)
            item(key = "profile_cosmetics_section") {
                CombatCosmeticsSelectorCard(
                    unlockedCosmeticIds = stats.unlockedCosmeticIds,
                    equippedZordCosmeticId = data.profile.equippedZordCosmeticId,
                    equippedAbilityVfxId = data.profile.equippedAbilityVfxId,
                    onEquipCosmetics = onEquipCosmetics,
                )
            }

            // 5. Earnable Profile Plates Selector
            item(key = "profile_plates_section") {
                ProfilePlatesSelectorCard(
                    stats = stats,
                    equippedPlateId = equippedPlate.id,
                    onEquipPlate = { plateId -> onUpdateProfile(null, plateId, null) },
                )
            }

            // 6. Earnable Commander Titles Selector
            item(key = "profile_titles_section") {
                ProfileTitlesSelectorCard(
                    stats = stats,
                    equippedTitleId = equippedTitle.id,
                    onEquipTitle = { titleId -> onUpdateProfile(titleId, null, null) },
                )
            }

            // 7. Ranger Gems Inventory (Relocated to bottom of Profile tab)
            item(key = "profile_ranger_gems_section") {
                ProfileRangerGemsInventoryCard(
                    data = data,
                    onInspectRanger = onInspectRanger,
                )
            }
        }

        // Favorite Ranger Modal Selector
        if (showFavoritePicker) {
            FavoriteRangerPickerDialog(
                unlockedRangers = unlockedRangers,
                currentFavoriteId = favoritePair?.first?.id,
                equippedSuits = data.profile.equippedSuits,
                onSelect = { selectedId ->
                    onUpdateProfile(null, null, selectedId)
                    showFavoritePicker = false
                },
                onDismiss = { showFavoritePicker = false },
            )
        }
    }
}

@Composable
private fun CommanderProfileBannerCard(
    callsign: String,
    level: Int,
    title: ProfileTitleDef,
    plate: ProfilePlateDef,
    favoriteRanger: RangerDef?,
    favoriteSuitFormId: String?,
    squadPower: Int,
    battlesWon: Int,
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, plate.borderColor),
        colors = CardDefaults.cardColors(containerColor = plate.gradientStart),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_banner_card"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(plate.gradientStart, plate.gradientMid, plate.gradientEnd),
                    ),
                ),
        ) {
            // Custom Procedural Plate Backdrop Art
            Canvas(modifier = Modifier.matchParentSize()) {
                drawProfilePlatePattern(plate)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.80f),
                        border = BorderStroke(1.dp, plate.borderColor.copy(alpha = 0.85f)),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "PLATE: ${plate.name.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = plate.accentColor,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.80f),
                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.85f)),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "CMD LV.$level",
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (favoriteRanger != null) {
                        RangerPortraitThumbnail(
                            rangerId = favoriteRanger.id,
                            rangerName = favoriteRanger.name,
                            accentColor = plate.borderColor,
                            size = 64.dp,
                            suitFormId = favoriteSuitFormId,
                        )
                    } else {
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.85f),
                            border = BorderStroke(1.5.dp, plate.borderColor),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(64.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = plate.accentColor, modifier = Modifier.size(34.dp))
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.84f),
                            border = BorderStroke(1.dp, title.accentColor),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MilitaryTech,
                                    contentDescription = null,
                                    tint = title.accentColor,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = title.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = title.accentColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Text(
                            text = callsign,
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Text(
                            text = "SQUAD PWR $squadPower • $battlesWon VICTORIES",
                            style = MaterialTheme.typography.labelMedium,
                            color = MetallicSilver,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteRangerExhibitCard(
    def: RangerDef,
    owned: OwnedRanger,
    suitFormId: String?,
    plate: ProfilePlateDef,
    onChangeFavorite: () -> Unit,
    onInspect: () -> Unit,
) {
    val weapon = remember(def.id) { SignatureWeaponCatalog.weaponFor(def.id) }
    val weaponRank = owned.weaponRank.toInt().coerceIn(1, SignatureWeaponCatalog.MAX_WEAPON_RANK)
    val weaponStats = remember(weapon.id, weaponRank) { SignatureWeaponCatalog.computeStats(weapon, weaponRank) }
    val power = GameCatalog.computeRangerPower(def, owned)
    val lvl = owned.level.toInt()
    val starPrestige = RangerStarAndPrestigeCatalog.evaluateBonuses(owned)
    val stars = starPrestige.stars
    val mult = 1f + (lvl - 1) * 0.08f + starPrestige.totalStatBonusPct
    val hp = (def.baseHp * mult).roundToInt() + weaponStats.hpBonus
    val atk = (def.baseAtk * mult).roundToInt() + weaponStats.atkBonus
    val defVal = (def.baseDef * mult).roundToInt() + weaponStats.defBonus
    val spd = def.baseSpd + weaponStats.spdBonus + starPrestige.prestigeSpdBonus

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.5.dp, def.color.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("favorite_ranger_exhibit_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = "FAVORITE RANGER EXHIBIT",
                        style = MaterialTheme.typography.titleSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                OutlinedButton(
                    onClick = onChangeFavorite,
                    border = BorderStroke(1.dp, plate.accentColor),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("change_favorite_ranger_button"),
                ) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = plate.accentColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SWAP", style = MaterialTheme.typography.labelSmall, color = plate.accentColor, fontWeight = FontWeight.ExtraBold)
                }
            }

            // Dual HD-2D Helmet + Animated Battle Sprite Showcase
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onInspect)
                    .testTag("favorite_ranger_showcase_tap"),
            ) {
                Hd2dRangerHelmetArtwork(
                    rangerId = def.id,
                    rangerName = def.name,
                    fallbackDef = def,
                    locked = false,
                    animated = true,
                    compact = false,
                    suitFormId = suitFormId,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ObsidianVoid.copy(alpha = 0.88f),
                                    ObsidianVoid.copy(alpha = 0.32f),
                                    ObsidianVoid.copy(alpha = 0.55f),
                                ),
                            ),
                        ),
                )
                Hd2dRangerSpritePreview(
                    rangerId = def.id,
                    rangerName = def.name,
                    fallbackDef = def,
                    suitFormId = suitFormId,
                    modifier = Modifier
                        .size(116.dp)
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(14.dp)
                        .fillMaxWidth(0.62f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "${def.season.badgeCode} • ${def.role.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = def.season.accent,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = def.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val prestigeText = if (starPrestige.prestigeLevel > 0) " • P${starPrestige.prestigeLevel}" else ""
                    Text(
                        text = "Lv.$lvl • ${stars}★$prestigeText • PWR $power",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.Bold,
                    )
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.84f),
                        border = BorderStroke(1.dp, weapon.accentColor.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "${weapon.name} • Rank $weaponRank/${SignatureWeaponCatalog.MAX_WEAPON_RANK}",
                            style = MaterialTheme.typography.labelSmall,
                            color = weapon.accentColor,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProfileStatChip("HP", hp.toString(), DragonEmerald, Modifier.weight(1f))
                ProfileStatChip("ATK", atk.toString(), RangerCrimson, Modifier.weight(1f))
                ProfileStatChip("DEF", defVal.toString(), MorphinGold, Modifier.weight(1f))
                ProfileStatChip("SPD", spd.toString(), CyberCyan, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CommanderStatsCard(
    userId: String,
    stats: ProfileStatsSnapshot,
    plate: ProfilePlateDef,
) {
    val entries = listOf(
        Triple("SQUAD POWER", stats.squadPower.toString(), MorphinGold),
        Triple("ZORD POWER", stats.activeZordPower.toString(), DragonEmerald),
        Triple("TOWER SCORE", stats.towerScore.toString(), MorphinGold),
        Triple("BEST TOWER FL", stats.highestTowerFloor.toString(), CyberCyan),
        Triple("BATTLES WON", stats.battlesWon.toString(), RangerCrimson),
        Triple("MISSION STARS", stats.campaignStars.toString(), RangerYellow),
        Triple("RANGERS", "${stats.unlockedRangersCount}/${stats.totalRangersCount}", CyberCyan),
        Triple("MEGAZORDS", "${stats.unlockedZordsCount}/${stats.totalZordsCount}", MorphinGold),
        Triple("WEAPON FORGES", stats.totalWeaponUpgrades.toString(), RangerCrimson),
        Triple("MOVES RANKED", stats.totalMoveUpgrades.toString(), DragonEmerald),
        Triple("EVENT HEROES", stats.eventRangersUnlocked.toString(), CyberCyan),
        Triple("COLOR CRYSTALS", stats.totalColorCrystals.toString(), RangerYellow),
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.dp, plate.borderColor.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_stats_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = "COMMANDER CAREER STATS",
                        style = MaterialTheme.typography.titleSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Text(
                    text = "UID: ${userId.take(12)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold,
                )
            }

            entries.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowItems.forEach { (label, value, color) ->
                        ProfileStatChip(label = label, value = value, color = color, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun CombatCosmeticsSelectorCard(
    unlockedCosmeticIds: Set<String>,
    equippedZordCosmeticId: String,
    equippedAbilityVfxId: String,
    onEquipCosmetics: (zordCosmeticId: String?, abilityVfxId: String?) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_cosmetics_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                Text(
                    text = "ZORD FINISHES & ABILITY VFX",
                    style = MaterialTheme.typography.titleSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            ProfileCatalog.cosmeticFinishes.forEach { item ->
                val unlocked = item.id in unlockedCosmeticIds
                val isZord = item.category == "ZORD_COSMETIC"
                val equipped = if (isZord) equippedZordCosmeticId == item.id else equippedAbilityVfxId == item.id

                Surface(
                    onClick = {
                        if (unlocked) {
                            if (isZord) {
                                onEquipCosmetics(if (equipped) "" else item.id, null)
                            } else {
                                onEquipCosmetics(null, if (equipped) "" else item.id)
                            }
                        }
                    },
                    enabled = unlocked,
                    color = if (equipped) SteelElevated else CommandDeck,
                    border = BorderStroke(1.dp, if (equipped) SuccessGreen else if (unlocked) item.accentColor else BorderSteel),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("profile_cosmetic_${item.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (unlocked) item.accentColor else TextSecondary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (unlocked) item.subtitle else "Locked • ${item.unlockHint}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) TextSecondary else TextMuted,
                            )
                        }
                        when {
                            equipped -> Text("EQUIPPED", style = MaterialTheme.typography.labelSmall, color = SuccessGreen, fontWeight = FontWeight.ExtraBold)
                            unlocked -> Text("EQUIP", style = MaterialTheme.typography.labelSmall, color = MorphinGold, fontWeight = FontWeight.ExtraBold)
                            else -> Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = TextMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilePlatesSelectorCard(
    stats: ProfileStatsSnapshot,
    equippedPlateId: String,
    onEquipPlate: (String) -> Unit,
) {
    val unlockedCount = remember(stats) { ProfileCatalog.unlockedPlates(stats).size }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_plates_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Filled.Style, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                    Text(
                        text = "PROFILE PLATES",
                        style = MaterialTheme.typography.titleSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Text(
                    text = "$unlockedCount/${ProfileCatalog.plates.size} EARNED",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            ProfileCatalog.plates.forEach { plate ->
                val unlocked = plate.isUnlocked(stats)
                val equipped = plate.id == equippedPlateId

                Surface(
                    onClick = { if (unlocked && !equipped) onEquipPlate(plate.id) },
                    enabled = unlocked,
                    color = CommandDeck,
                    border = BorderStroke(
                        width = if (equipped) 2.dp else 1.dp,
                        color = when {
                            equipped -> SuccessGreen
                            unlocked -> plate.borderColor.copy(alpha = 0.8f)
                            else -> BorderSteel.copy(alpha = 0.5f)
                        },
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .testTag("profile_plate_${plate.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Visual Plate Swatch Preview
                        Box(
                            modifier = Modifier
                                .size(width = 58.dp, height = 40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(plate.gradientStart, plate.gradientMid, plate.gradientEnd),
                                    ),
                                ),
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawProfilePlatePattern(plate)
                            }
                            if (!unlocked) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(ObsidianVoid.copy(alpha = 0.65f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = plate.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (unlocked) TextPrimary else TextSecondary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (unlocked) plate.subtitle else "Unlock: ${plate.unlockHint}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) plate.accentColor else TextMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (equipped) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Equipped", tint = SuccessGreen, modifier = Modifier.size(20.dp))
                        } else if (unlocked) {
                            Surface(
                                color = plate.borderColor.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, plate.borderColor),
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = "APPLY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = plate.accentColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileTitlesSelectorCard(
    stats: ProfileStatsSnapshot,
    equippedTitleId: String,
    onEquipTitle: (String) -> Unit,
) {
    val unlockedCount = remember(stats) { ProfileCatalog.unlockedTitles(stats).size }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_titles_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = "EARNABLE TITLES",
                        style = MaterialTheme.typography.titleSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Text(
                    text = "$unlockedCount/${ProfileCatalog.titles.size} EARNED",
                    style = MaterialTheme.typography.labelSmall,
                    color = DragonEmerald,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            ProfileCatalog.titles.forEach { title ->
                val unlocked = title.isUnlocked(stats)
                val equipped = title.id == equippedTitleId

                Surface(
                    onClick = { if (unlocked && !equipped) onEquipTitle(title.id) },
                    enabled = unlocked,
                    color = if (equipped) SteelElevated else CommandDeck,
                    border = BorderStroke(
                        width = if (equipped) 1.8.dp else 1.dp,
                        color = when {
                            equipped -> SuccessGreen
                            unlocked -> title.accentColor.copy(alpha = 0.7f)
                            else -> BorderSteel.copy(alpha = 0.45f)
                        },
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("profile_title_${title.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = title.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (unlocked) title.accentColor else TextSecondary,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = if (unlocked) "Earned • ${title.unlockHint}" else "Locked • ${title.unlockHint}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) TextSecondary else TextMuted,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        when {
                            equipped -> Icon(Icons.Filled.CheckCircle, contentDescription = "Active title", tint = SuccessGreen, modifier = Modifier.size(20.dp))
                            unlocked -> Text("EQUIP", style = MaterialTheme.typography.labelSmall, color = MorphinGold, fontWeight = FontWeight.ExtraBold)
                            else -> Icon(Icons.Filled.Lock, contentDescription = "Locked title", tint = TextMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileRangerGemsInventoryCard(
    data: GameDashboardData,
    onInspectRanger: (String) -> Unit,
) {
    val inventory = remember(data.profile, data.rangers, data.zords) {
        PlayerInventory.fromDashboardState(
            profile = data.profile,
            rangers = data.rangers,
            zords = data.zords,
        )
    }
    var sortMode by remember { mutableStateOf("GEMS") } // GEMS, PROGRESS, NAME
    var filterMode by remember { mutableStateOf("ALL") } // ALL, READY, OWNED, LOCKED
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val sortOptions = remember {
        listOf("GEMS" to "Gems Owned", "PROGRESS" to "Progress %", "NAME" to "Name")
    }
    val filterOptions = remember {
        listOf("ALL" to "All Rangers", "READY" to "Ready to Recruit", "OWNED" to "Owned", "LOCKED" to "Locked")
    }
    val currentSortLabel = sortOptions.firstOrNull { it.first == sortMode }?.second ?: "Gems Owned"
    val currentFilterLabel = filterOptions.firstOrNull { it.first == filterMode }?.second ?: "All Rangers"

    val totalGems = remember(inventory) {
        GameCatalog.rangers.sumOf { inventory.shardsForRanger(it.id) }
    }
    val filteredEntries = remember(data.rangers, inventory, filterMode, sortMode) {
        val base = GameCatalog.rangers.map { def ->
            val owned = data.rangers.find { it.rangerId == def.id }
            val gems = inventory.shardsForRanger(def.id)
            val target = RangerStarAndPrestigeCatalog.shardProgressTarget(def, owned)
            Triple(def, owned, gems to target)
        }.filter { (_, owned, counts) ->
            val unlocked = owned?.unlocked == true
            val target = counts.second
            when (filterMode) {
                "READY" -> target != null && counts.first >= target
                "OWNED" -> unlocked
                "LOCKED" -> !unlocked
                else -> true
            }
        }
        when (sortMode) {
            "PROGRESS" -> base.sortedWith(
                compareByDescending<Triple<RangerDef, OwnedRanger?, Pair<Long, Long?>>> {
                    val target = it.third.second
                    if (target == null) 1.0 else it.third.first.toDouble() / target.coerceAtLeast(1L)
                }
                    .thenByDescending { it.third.first }
                    .thenBy { it.first.name },
            )
            "NAME" -> base.sortedBy { it.first.name.lowercase() }
            else -> base.sortedWith(
                compareByDescending<Triple<RangerDef, OwnedRanger?, Pair<Long, Long?>>> {
                    val target = it.third.second
                    target != null && it.third.first >= target
                }
                    .thenByDescending { it.third.first }
                    .thenBy { it.first.name },
            )
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.5.dp, CyberCyan.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_ranger_gems_inventory"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Filled.Diamond, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                    Text(
                        text = "RANGER GEMS INVENTORY",
                        style = MaterialTheme.typography.titleSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "$totalGems TOTAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tap any Ranger to inspect or promote.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f),
                )

                Box {
                    Surface(
                        onClick = { sortMenuExpanded = true },
                        color = CommandDeck,
                        border = BorderStroke(
                            1.dp,
                            if (filterMode != "ALL") CyberCyan else MorphinGold.copy(alpha = 0.75f),
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .testTag("profile_gems_sort_dropdown"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = "Sort and filter Ranger Gems",
                                tint = MorphinGold,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "Sort: $currentSortLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            if (filterMode != "ALL") {
                                Text(
                                    text = "• $currentFilterLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = null,
                                tint = MorphinGold,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false },
                        containerColor = SteelElevated,
                        modifier = Modifier.widthIn(min = 210.dp),
                    ) {
                        Text(
                            text = "SORT BY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                        sortOptions.forEach { (key, label) ->
                            val selected = sortMode == key
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) MorphinGold else TextPrimary,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = MorphinGold,
                                                modifier = Modifier.size(15.dp),
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    sortMode = key
                                    sortMenuExpanded = false
                                },
                                modifier = Modifier.testTag("profile_gems_sort_${key.lowercase()}"),
                            )
                        }

                        Text(
                            text = "FILTER BY",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                        filterOptions.forEach { (key, label) ->
                            val selected = filterMode == key
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) CyberCyan else TextPrimary,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = CyberCyan,
                                                modifier = Modifier.size(15.dp),
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    filterMode = key
                                    sortMenuExpanded = false
                                },
                                modifier = Modifier.testTag("profile_gems_filter_${key.lowercase()}"),
                            )
                        }
                    }
                }
            }

            if (filteredEntries.isEmpty()) {
                Text(
                    text = "No Rangers match this filter yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_ranger_gems_flow"),
                ) {
                    filteredEntries.chunked(2).forEach { rowEntries ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowEntries.forEach { (def, owned, counts) ->
                                val unlocked = owned?.unlocked == true
                                val gems = counts.first
                                val target = counts.second
                                val ready = target != null && gems >= target
                                val prestige = RangerStarAndPrestigeCatalog.effectivePrestige(owned)
                                val prestigeLabel = if (prestige > 0) " P$prestige" else ""
                                val statusLabel = when {
                                    unlocked && target == null -> "Recruited (${owned.stars}★$prestigeLabel) • Max"
                                    unlocked -> "Recruited (${owned.stars}★$prestigeLabel)"
                                    ready -> "READY TO RECRUIT"
                                    else -> "Locked"
                                }
                                Surface(
                                    onClick = { onInspectRanger(def.id) },
                                    color = CommandDeck,
                                    border = BorderStroke(
                                        width = if (ready) 1.4.dp else 1.dp,
                                        color = if (ready) SuccessGreen else BorderSteel.copy(alpha = 0.7f),
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .widthIn(min = 148.dp)
                                        .testTag("profile_ranger_gem_row_${def.id}"),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        RangerPortraitThumbnail(
                                            rangerId = def.id,
                                            rangerName = def.name,
                                            accentColor = def.color,
                                            size = 34.dp,
                                            suitFormId = data.profile.equippedSuits[def.id],
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = def.name,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                Text(
                                                    text = if (target != null) "$gems/$target" else "$gems",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (ready) SuccessGreen else MorphinGold,
                                                    fontWeight = FontWeight.ExtraBold,
                                                )
                                            }
                                            Text(
                                                text = "${def.season.badgeCode} • $statusLabel",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (ready) SuccessGreen else TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            LinearProgressIndicator(
                                                progress = {
                                                    if (target == null) 1f
                                                    else (gems.toFloat() / target.coerceAtLeast(1L)).coerceIn(0f, 1f)
                                                },
                                                color = if (ready) SuccessGreen else def.color,
                                                trackColor = ObsidianVoid,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp)),
                                            )
                                        }
                                    }
                                }
                            }
                            if (rowEntries.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteRangerPickerDialog(
    unlockedRangers: List<Pair<RangerDef, OwnedRanger>>,
    currentFavoriteId: String?,
    equippedSuits: Map<String, String> = emptyMap(),
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.86f)),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.8.dp, MorphinGold),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .padding(20.dp),
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(20.dp))
                        Text(
                            text = "SELECT FAVORITE RANGER",
                            style = MaterialTheme.typography.titleMedium,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_favorite_picker_button"),
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close picker", tint = TextPrimary)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    unlockedRangers.forEach { (def, owned) ->
                        val isCurrent = def.id == currentFavoriteId
                        Surface(
                            onClick = { onSelect(def.id) },
                            color = if (isCurrent) SteelElevated else CommandDeck,
                            border = BorderStroke(if (isCurrent) 1.8.dp else 1.dp, if (isCurrent) MorphinGold else def.color.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("pick_favorite_${def.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                RangerPortraitThumbnail(
                                    rangerId = def.id,
                                    rangerName = def.name,
                                    accentColor = def.color,
                                    size = 44.dp,
                                    suitFormId = equippedSuits[def.id],
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = def.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${def.season.badgeCode} • Lv.${owned.level} • ${owned.stars}★ • Wpn R${owned.weaponRank}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                    )
                                }
                                if (isCurrent) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Current favorite", tint = MorphinGold, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text("DONE", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun ProfileStatChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = color,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
            )
        }
    }
}

private fun DrawScope.drawProfilePlatePattern(plate: ProfilePlateDef) {
    val w = size.width
    val h = size.height
    val accent = plate.accentColor
    when (plate.pattern) {
        PlatePatternStyle.COMMAND_GRID -> {
            val step = 28f
            var x = 0f
            while (x < w) {
                drawLine(accent.copy(alpha = 0.08f), Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < h) {
                drawLine(accent.copy(alpha = 0.08f), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                y += step
            }
        }
        PlatePatternStyle.TYRANNO_FLAME -> {
            val bolt = Path().apply {
                moveTo(w * 0.72f, 0f)
                lineTo(w * 0.60f, h * 0.52f)
                lineTo(w * 0.72f, h * 0.52f)
                lineTo(w * 0.56f, h)
                lineTo(w * 0.84f, h * 0.44f)
                lineTo(w * 0.72f, h * 0.44f)
                close()
            }
            drawPath(bolt, color = accent.copy(alpha = 0.16f))
        }
        PlatePatternStyle.DRAGON_SCALES -> {
            for (row in 0..3) {
                for (col in 0..6) {
                    val cx = col * 58f + if (row % 2 == 1) 29f else 0f
                    val cy = row * 38f
                    drawCircle(accent.copy(alpha = 0.10f), radius = 22f, center = Offset(cx, cy), style = Stroke(2f))
                }
            }
        }
        PlatePatternStyle.ASTRO_STARS -> {
            val stars = listOf(0.14f to 0.22f, 0.34f to 0.72f, 0.52f to 0.18f, 0.74f to 0.65f, 0.88f to 0.26f, 0.65f to 0.82f)
            stars.forEachIndexed { idx, (fx, fy) ->
                drawCircle(Color.White.copy(alpha = 0.38f), radius = if (idx % 2 == 0) 2.8f else 1.8f, center = Offset(w * fx, h * fy))
            }
            drawCircle(accent.copy(alpha = 0.16f), radius = h * 0.62f, center = Offset(w * 0.86f, h * 0.3f), style = Stroke(3f))
        }
        PlatePatternStyle.TEMPLE_SCROLL -> {
            drawRect(accent.copy(alpha = 0.10f), topLeft = Offset(w * 0.04f, h * 0.10f), size = Size(w * 0.92f, h * 0.80f), style = Stroke(2f))
            drawLine(accent.copy(alpha = 0.16f), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 1.5f)
        }
        PlatePatternStyle.DELTA_SCANNER -> {
            for (i in 0..5) {
                val x = w * (0.55f + i * 0.08f)
                drawLine(accent.copy(alpha = 0.14f), Offset(x, 0f), Offset(x - 36f, h), strokeWidth = 4f)
            }
        }
        PlatePatternStyle.SOLARIS_RUNES -> {
            val center = Offset(w * 0.82f, h * 0.5f)
            val r = h * 0.44f
            drawCircle(accent.copy(alpha = 0.18f), radius = r, center = center, style = Stroke(2.2f))
            for (i in 0 until 6) {
                val a = i * (PI / 3.0)
                drawLine(
                    accent.copy(alpha = 0.16f),
                    center,
                    Offset(center.x + cos(a).toFloat() * r, center.y + sin(a).toFloat() * r),
                    strokeWidth = 1.6f,
                )
            }
        }
        PlatePatternStyle.MORPHIN_CROWN -> {
            for (ring in 1..3) {
                drawCircle(
                    accent.copy(alpha = 0.14f / ring * 2f),
                    radius = h * (0.28f * ring),
                    center = Offset(w * 0.80f, h * 0.50f),
                    style = Stroke(2.5f),
                )
            }
        }
    }
}
