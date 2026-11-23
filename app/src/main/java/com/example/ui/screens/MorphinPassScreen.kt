package com.example.ui.screens

import androidx.compose.runtime.Composable
import com.example.viewmodel.GameDashboardData

/**
 * Compatibility alias delegating to [BattlePassScreen].
 */
@Composable
fun MorphinPassScreen(
    data: GameDashboardData,
    onBack: () -> Unit,
    onClaimRank: (Int) -> Unit,
    onClaimPrestige: () -> Unit,
    onClaimAct: (String) -> Unit,
    onPurchaseOffering: (String) -> Unit,
    onEquipSuit: (String, String) -> Unit,
) {
    BattlePassScreen(
        data = data,
        onBack = onBack,
        onClaimRank = onClaimRank,
        onClaimPrestige = onClaimPrestige,
        onClaimAct = onClaimAct,
        onPurchaseOffering = onPurchaseOffering,
        onEquipSuit = onEquipSuit,
    )
}
