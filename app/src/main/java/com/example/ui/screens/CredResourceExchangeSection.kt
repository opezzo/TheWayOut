package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CredExchangeCategory
import com.example.model.CredExchangeOfferDef
import com.example.model.CredResourceExchangeCatalog
import com.example.model.GemColor
import com.example.model.PlayerProfile
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.ArcadePixelPanel
import com.example.ui.components.CanonicalResourceCatalog
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.state.CredExchangeUiTempState
import com.example.ui.theme.ArcadeCabinetDark
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.ArcadePixelShapeMedium
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Credits Resource Exchange rendered directly beneath the existing Pods section
 * in the Ranger Tab. Uses existing Grid Creds ([PlayerProfile.gridCreds]) to
 * purchase Ranger & Zord progression materials without altering Pods.
 */
@Composable
fun CredResourceExchangeSection(
    profile: PlayerProfile,
    isPurchasing: Boolean,
    onPurchaseResource: (offerId: String, quantity: Int) -> Unit,
    modifier: Modifier = Modifier,
    sessionState: CredExchangeUiTempState? = null,
    onUpdateSession: ((CredExchangeUiTempState) -> CredExchangeUiTempState) -> Unit = {},
) {
    var localSelectedCategory by remember { mutableStateOf(CredExchangeCategory.RANGER_MATERIALS) }
    var localSelectedGemColor by remember { mutableStateOf(GemColor.RED) }

    val selectedCategory = sessionState?.selectedCategory ?: localSelectedCategory
    val selectedGemColor = sessionState?.selectedGemColor ?: localSelectedGemColor

    fun setSelectedCategory(category: CredExchangeCategory) {
        localSelectedCategory = category
        onUpdateSession { it.copy(selectedCategory = category) }
    }

    fun setSelectedGemColor(color: GemColor) {
        localSelectedGemColor = color
        onUpdateSession { it.copy(selectedGemColor = color) }
    }

    val quantities = remember { mutableStateMapOf<String, Int>() }

    val visibleOffers = remember(selectedCategory, selectedGemColor) {
        when (selectedCategory) {
            CredExchangeCategory.COLOR_CRYSTALS -> CredResourceExchangeCatalog.colorCrystalOffers.filter {
                it.gemColor == selectedGemColor
            }
            else -> CredResourceExchangeCatalog.coreOffers.filter {
                it.category == selectedCategory
            }
        }
    }

    ArcadePixelPanel(
        borderColor = ArcadeNeonGold,
        backgroundColor = ArcadePanelDeep,
        modifier = modifier
            .fillMaxWidth()
            .testTag("credits_resource_exchange_section"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Section Header + Live Grid Creds Balance
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "CREDITS RESOURCE EXCHANGE",
                        fontFamily = PixelifySansFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Exchange Grid Creds directly for Ranger & Zord progression materials.",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    color = ArcadeCabinetDark,
                    border = BorderStroke(1.5.dp, ArcadeNeonGold),
                    shape = ArcadePixelShapeSmall,
                    modifier = Modifier.testTag("cred_exchange_balance_chip"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        CanonicalResourceIcon(
                            kind = CanonicalResourceKind.GRID_CREDS,
                            size = 18.dp,
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${profile.gridCreds}",
                                fontFamily = PixelifySansFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcadeNeonGold,
                            )
                            Text(
                                text = "CREDS",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }

            // Category Filter Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CredExchangeCategory.entries.forEach { category ->
                    val isSelected = selectedCategory == category
                    Surface(
                        onClick = { setSelectedCategory(category) },
                        color = if (isSelected) ArcadeNeonGold.copy(alpha = 0.22f) else ArcadeCabinetDark,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) ArcadeNeonGold else BorderSteel,
                        ),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .testTag("cred_exchange_cat_${category.name.lowercase()}"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = category.label,
                                fontFamily = PixelifySansFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) ArcadeNeonGold else TextSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Color selector row when Color Crystals category is active
            if (selectedCategory == CredExchangeCategory.COLOR_CRYSTALS) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GemColor.entries.forEach { color ->
                        val isSelected = selectedGemColor == color
                        Surface(
                            onClick = { setSelectedGemColor(color) },
                            color = if (isSelected) color.accent.copy(alpha = 0.26f) else ObsidianVoid,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) color.accent else BorderSteel,
                            ),
                            shape = ArcadePixelShapeSmall,
                            modifier = Modifier
                                .heightIn(min = 34.dp)
                                .testTag("cred_exchange_gem_${color.key}"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            ) {
                                CanonicalResourceIcon(
                                    kind = CanonicalResourceKind.COLOR_CRYSTAL,
                                    gemColor = color,
                                    size = 13.dp,
                                )
                                Text(
                                    text = color.label.uppercase(),
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) TextPrimary else color.accent,
                                )
                            }
                        }
                    }
                }
            }

            // Exchange Offer Cards
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                visibleOffers.forEach { offer ->
                    val qty = (quantities[offer.id] ?: 1).coerceIn(1, offer.maxQuantityPerPurchase)
                    CredExchangeOfferCard(
                        offer = offer,
                        ownedBalance = CredResourceExchangeCatalog.ownedBalanceFor(profile, offer),
                        availableCreds = profile.gridCreds,
                        quantity = qty,
                        isPurchasing = isPurchasing,
                        onChangeQuantity = { nextQty ->
                            quantities[offer.id] = nextQty.coerceIn(1, offer.maxQuantityPerPurchase)
                        },
                        onPurchase = {
                            onPurchaseResource(offer.id, qty)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CredExchangeOfferCard(
    offer: CredExchangeOfferDef,
    ownedBalance: Long,
    availableCreds: Long,
    quantity: Int,
    isPurchasing: Boolean,
    onChangeQuantity: (Int) -> Unit,
    onPurchase: () -> Unit,
) {
    val totalCost = offer.credPricePerUnit * quantity.toLong()
    val totalGrant = offer.rewardUnitAmount * quantity.toLong()
    val canAfford = availableCreds >= totalCost
    val shortfall = (totalCost - availableCreds).coerceAtLeast(0L)
    val canonicalKind = remember(offer.id) {
        CanonicalResourceCatalog.fromRewardVisualKind(
            kind = offer.visualKind,
            materialCode = offer.zordMaterialId?.key?.uppercase().orEmpty(),
        )
    }

    Surface(
        color = ArcadeCabinetDark,
        border = BorderStroke(1.5.dp, if (canAfford) offer.accentColor.copy(alpha = 0.8f) else BorderSteel),
        shape = ArcadePixelShapeMedium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cred_exchange_card_${offer.id}"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(1.2.dp, offer.accentColor),
                    shape = ArcadePixelShapeSmall,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CanonicalResourceIcon(
                            kind = canonicalKind,
                            gemColor = offer.gemColor,
                            size = 30.dp,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = offer.title,
                            fontFamily = PixelifySansFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        ArcadePixelBadge(
                            text = "+$totalGrant",
                            accent = offer.accentColor,
                        )
                    }
                    Text(
                        text = offer.subtitle,
                        fontSize = 10.5.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "OWNED: $ownedBalance • ${offer.credPricePerUnit} CREDS / PACK (+${offer.rewardUnitAmount})",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Quantity Selector + Exchange CTA Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    QtyChipButton(
                        label = "-",
                        selected = false,
                        enabled = quantity > 1 && !isPurchasing,
                        onClick = { onChangeQuantity(quantity - 1) },
                        testTag = "cred_exchange_dec_${offer.id}",
                    )
                    QtyChipButton(
                        label = "x1",
                        selected = quantity == 1,
                        enabled = !isPurchasing,
                        onClick = { onChangeQuantity(1) },
                        testTag = "cred_exchange_x1_${offer.id}",
                    )
                    QtyChipButton(
                        label = "x5",
                        selected = quantity == 5,
                        enabled = !isPurchasing,
                        onClick = { onChangeQuantity(5) },
                        testTag = "cred_exchange_x5_${offer.id}",
                    )
                    QtyChipButton(
                        label = "+",
                        selected = false,
                        enabled = quantity < offer.maxQuantityPerPurchase && !isPurchasing,
                        onClick = { onChangeQuantity(quantity + 1) },
                        testTag = "cred_exchange_inc_${offer.id}",
                    )
                    Text(
                        text = "×$quantity",
                        fontFamily = PixelifySansFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonGold,
                        modifier = Modifier.padding(start = 3.dp),
                    )
                }

                Button(
                    onClick = onPurchase,
                    enabled = canAfford && !isPurchasing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArcadeNeonGold,
                        contentColor = ObsidianVoid,
                        disabledContainerColor = CommandDeck,
                        disabledContentColor = TextMuted,
                    ),
                    shape = ArcadePixelShapeSmall,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("cred_exchange_buy_${offer.id}"),
                ) {
                    Text(
                        text = when {
                            isPurchasing -> "SYNCING..."
                            canAfford -> "BUY • $totalCost CR"
                            else -> "NEED $shortfall CR"
                        },
                        fontFamily = PixelifySansFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun QtyChipButton(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = when {
            selected -> ArcadeNeonGold.copy(alpha = 0.25f)
            enabled -> ObsidianVoid
            else -> CommandDeck.copy(alpha = 0.5f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = when {
                selected -> ArcadeNeonGold
                enabled -> BorderSteel
                else -> BorderSteel.copy(alpha = 0.4f)
            },
        ),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .widthIn(min = 34.dp)
            .heightIn(min = 36.dp)
            .testTag(testTag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
        ) {
            Text(
                text = label,
                fontFamily = PixelifySansFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = when {
                    selected -> ArcadeNeonGold
                    enabled -> TextPrimary
                    else -> TextMuted
                },
            )
        }
    }
}
