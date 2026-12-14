package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PressStart2PFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.StartupRecoveryUiState

/**
 * Persistent (non-auto-dismissing) notice shown when offline save startup recovered from
 * the previous backup slot after the newest slot failed integrity validation.
 */
@Composable
fun BackupRecoveryNoticeCard(
    notice: StartupRecoveryUiState.RecoveredFromBackup,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ArcadePixelPanel(
        borderColor = ArcadeNeonGold,
        backgroundColor = SteelSurface.copy(alpha = 0.97f),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .testTag("backup_recovery_notice_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = stringResource(R.string.save_recovery_backup_title),
                    tint = ArcadeNeonGold,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = stringResource(R.string.save_recovery_backup_title),
                    fontFamily = PressStart2PFamily,
                    fontSize = 10.sp,
                    color = ArcadeNeonGold,
                )
            }

            Text(
                text = stringResource(
                    R.string.save_recovery_backup_body,
                    notice.damagedSlotId,
                    notice.recoveredSlotId,
                    notice.recoveredGeneration,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                modifier = Modifier.testTag("backup_recovery_notice_body"),
            )

            if (notice.quarantineFailed) {
                Text(
                    text = notice.quarantineFailureReason
                        ?: stringResource(R.string.save_recovery_corrupted_quarantine_failed_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = RangerCrimson,
                    modifier = Modifier.testTag("backup_recovery_quarantine_warning"),
                )
            }

            notice.reconciliationWarning?.let { warning ->
                Text(
                    text = warning,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.testTag("backup_recovery_reconciliation_warning"),
                )
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("backup_recovery_dismiss_button"),
            ) {
                Text(
                    text = stringResource(R.string.save_recovery_backup_dismiss),
                    color = ObsidianVoid,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

/**
 * Persistent dismissible warning card for non-blocking save warnings such as deferred
 * startup catalog/weekly reconciliation persistence failure or quarantine write failure.
 */
@Composable
fun SaveWarningNoticeCard(
    warningMessage: String,
    onRetry: (() -> Unit)?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ArcadePixelPanel(
        borderColor = RangerCrimson,
        backgroundColor = SteelSurface.copy(alpha = 0.97f),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .testTag("save_warning_notice_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = stringResource(R.string.save_warning_title),
                    tint = ArcadeNeonGold,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.save_warning_title),
                    fontFamily = PressStart2PFamily,
                    fontSize = 10.sp,
                    color = ArcadeNeonGold,
                )
            }

            Text(
                text = warningMessage,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                modifier = Modifier.testTag("save_warning_notice_body"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (onRetry != null) {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("save_warning_retry_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.save_warning_retry),
                            color = ObsidianVoid,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.5.dp, TextSecondary),
                    shape = ArcadePixelShapeSmall,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("save_warning_dismiss_button"),
                ) {
                    Text(
                        text = stringResource(R.string.save_warning_dismiss),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
