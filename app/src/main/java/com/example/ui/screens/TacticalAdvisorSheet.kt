package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.Alpha5PlayerContextBuilder
import com.example.ai.TacticalAdvisorUiState
import com.example.ai.TacticalGridAdvisorViewModel
import com.example.model.BattleTowerId
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TacticalAdvisorSheet(
    data: GameDashboardData,
    selectedTowerId: BattleTowerId,
    selectedModifiers: List<String>,
    advisorViewModel: TacticalGridAdvisorViewModel,
    onDismiss: () -> Unit,
) {
    val uiState by advisorViewModel.uiState.collectAsStateWithLifecycle()
    val messages by advisorViewModel.messages.collectAsStateWithLifecycle()
    var customQuestion by rememberSaveable { mutableStateOf("") }
    var lastPromptLabel by rememberSaveable { mutableStateOf("Command Briefing") }
    var lastUserQuestion by rememberSaveable { mutableStateOf("") }

    fun submitQuery(label: String, question: String) {
        val groundedPrompt = Alpha5PlayerContextBuilder.buildGroundedPrompt(
            question = question,
            data = data,
            selectedTowerId = selectedTowerId,
            selectedModifiers = selectedModifiers,
        )
        lastPromptLabel = label
        lastUserQuestion = question
        advisorViewModel.askTacticalAdvice(
            promptLabel = label,
            playerContextPrompt = groundedPrompt,
            userDisplayText = question,
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SteelSurface,
        contentColor = TextPrimary,
        modifier = Modifier.testTag("tactical_advisor_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MorphinGold)
                    Column {
                        Text(
                            text = "ALPHA 5 — COMMAND GUIDE",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                        Text(
                            text = "Player-Aware Morphin Grid Guide • Read-Only Live Intel",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                        )
                    }
                }
                if (messages.isNotEmpty()) {
                    IconButton(
                        onClick = advisorViewModel::clearBriefing,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("advisor_clear_button"),
                    ) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear conversation", tint = TextSecondary)
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Alpha 5", tint = TextPrimary)
                }
            }

            // Guided topic prompt chips across all Ranger Saga systems
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    "What Next?" to "Based on my current roster, currencies, passes, and tower progress, what are the highest-impact upgrades or activities I should focus on next?",
                    "Audit My Squad" to "Audit my current 6v6 formation, Front/Back slots, synergies, and suggest improvements using ONLY Rangers I already own.",
                    "Where Is Everything?" to "Give me a quick map of where to find Inventory Vault, Season Pass, Leaderboards, Combat Codex, Settings, Battle Towers, and Terra Venture.",
                    "Zords & Mode Change" to "Advise how to upgrade my owned Zords, use Mode Change transformations, and spend my Zord Alloys and Materials X/Y/Z.",
                    "Terra Venture Masters" to "Check my active Terra Venture Master status and explain Focus Tree passive bonuses and Sanctuary milestones.",
                    "Battle Tower Plan" to "Recommend tactics for my active Battle Tower floor and modifiers.",
                ).forEach { (chipLabel, prompt) ->
                    AssistChip(
                        onClick = { submitQuery(chipLabel, prompt) },
                        label = {
                            Text(chipLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = CommandDeck,
                            labelColor = MorphinGold,
                        ),
                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.55f)),
                    )
                }
            }

            // Custom question input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = customQuestion,
                    onValueChange = { customQuestion = it },
                    placeholder = { Text("Ask Alpha 5 about squads, Zords, screens, or progression...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = BorderSteel,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("advisor_question_input"),
                )
                Button(
                    onClick = {
                        val q = customQuestion.trim()
                        if (q.isNotEmpty()) {
                            customQuestion = ""
                            submitQuery("Commander Question", q)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("advisor_send_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send question")
                }
            }

            // Multi-turn Conversation Transcript & Status
            Surface(
                color = ObsidianVoid,
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 140.dp)
                    .testTag("advisor_output_card"),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (messages.isEmpty() && uiState is TacticalAdvisorUiState.Idle) {
                        Text(
                            text = "Ai-yi-yi! Ready to help, ${data.profile.callsign.ifBlank { "Commander" }}!",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                        Text(
                            text = "Tap any quick chip above or ask a question below. I can inspect your live squad, Zords, currencies, passes, towers, and Terra Venture progress (read-only) to give exact guidance.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    } else {
                        messages.forEach { msg ->
                            Surface(
                                color = if (msg.isUser) CommandDeck else SteelSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (msg.isUser) CyberCyan.copy(alpha = 0.55f) else MorphinGold.copy(alpha = 0.45f),
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = if (msg.isUser) "COMMANDER • ${msg.label}" else "ALPHA 5",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (msg.isUser) CyberCyan else MorphinGold,
                                    )
                                    if (msg.isStreaming && msg.text.isEmpty()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            CircularProgressIndicator(
                                                color = MorphinGold,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                text = "Scanning Morphin Grid telemetry...",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (uiState is TacticalAdvisorUiState.Error) {
                        val err = (uiState as TacticalAdvisorUiState.Error).message
                        Surface(
                            color = DangerRed.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DangerRed,
                                )
                                if (lastUserQuestion.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = { submitQuery(lastPromptLabel, lastUserQuestion) },
                                        border = BorderStroke(1.dp, DragonEmerald),
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = DragonEmerald, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("RETRY BRIEFING", color = DragonEmerald, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
