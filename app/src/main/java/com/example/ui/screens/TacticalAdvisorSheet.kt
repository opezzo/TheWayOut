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
import com.example.ai.TacticalAdvisorUiState
import com.example.ai.TacticalGridAdvisorViewModel
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.GameCatalog
import com.example.model.TacticalGridEngine
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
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
    var customQuestion by rememberSaveable { mutableStateOf("") }
    var lastPromptLabel by rememberSaveable { mutableStateOf("Tactical Briefing") }
    var lastFullPrompt by rememberSaveable { mutableStateOf("") }

    fun buildContextHeader(): String {
        val squadNames = data.profile.squadIds.mapNotNull { id ->
            val r = GameCatalog.getRanger(id) ?: return@mapNotNull null
            val slot = data.profile.squadFormation[id] ?: 0
            val pos = if (TacticalGridEngine.isFrontSlot(slot)) "Front" else "Back"
            "${r.name} (${r.season.badgeCode}, ${r.gemColor.label}, $pos)"
        }
        val activeZordName = GameCatalog.getZord(data.profile.activeZordId)?.name ?: data.profile.activeZordId
        val towerSnap = BattleTowerCatalog.snapshotFor(data.profile, selectedTowerId)
        val modsText = selectedModifiers.mapNotNull { BattleTowerCatalog.modifierById(it)?.name }
            .joinToString(", ").ifBlank { "None" }
        return buildString {
            appendLine("You are Alpha 5 inside Ranger Saga, a 6v6 tactical turn-based Power Rangers RPG. Speak with Alpha 5's iconic enthusiastic, dedicated, 'Ai-yi-yi!' guidance personality.")
            appendLine("Keep answers concise (4-6 plain-text bullet points, no markdown headings or code blocks).")
            appendLine("Commander: ${data.profile.callsign}, Lv.${data.profile.level}")
            appendLine("Squad Formation: ${squadNames.joinToString("; ")}")
            appendLine("Active Zord: $activeZordName (Zord Mats X=${data.profile.zordMaterials["x"] ?: 0}, Y=${data.profile.zordMaterials["y"] ?: 0}, Z=${data.profile.zordMaterials["z"] ?: 0}, Zord Alloy=${data.profile.zordAlloys})")
            appendLine("Active Battle Tower Focus: ${selectedTowerId.title}, Floor ${towerSnap.currentFloor}/${selectedTowerId.maxFloor}, Modifiers: $modsText")
        }
    }

    fun submitQuery(label: String, question: String) {
        val full = "${buildContextHeader()}\nCommander Request: $question"
        lastPromptLabel = label
        lastFullPrompt = full
        advisorViewModel.askTacticalAdvice(label, full)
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
                            text = "Ai-yi-yi! Live Morphin Grid Relay • Alpha 5 at your service!",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Alpha 5", tint = TextPrimary)
                }
            }

            // Quick tactical prompt chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    "Terra Venture & Masters" to "Explain Terra Venture Master commitment, passive-only Focus Trees, and how to unlock Master Kaku's Turtle Ranger and Tor the Shuttle Zord.",
                    "Squad & 6v6 Grid" to "Audit my current 6v6 formation, color/team synergies, and suggest front/back slot adjustments.",
                    "Battle Tower Plan" to "Recommend tactics for my active Battle Tower floor and whether to lock 3 modifiers on Expert Floor 50.",
                    "Zord & Material Strategy" to "Advise how to prioritize Zord Material X, Y, Z, and Zord Alloys for maximum Zord combat power.",
                    "Support & Team Affixes" to "Explain how to pair Support Buff/Debuff moves with same-team affixes in tough boss waves.",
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

            // Custom tactical question input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = customQuestion,
                    onValueChange = { customQuestion = it },
                    placeholder = { Text("Ask Alpha 5 about team counters, Towers, or Zords...") },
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
                            submitQuery("Custom Briefing", q)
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

            // Briefing Output Card
            Surface(
                color = ObsidianVoid,
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    when (val state = uiState) {
                        TacticalAdvisorUiState.Idle -> {
                            Text(
                                text = "Select a tactical topic above or enter your own question to receive a real-time strategy briefing tailored to your roster, Zord, and Battle Tower floor.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        TacticalAdvisorUiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CircularProgressIndicator(
                                    color = CyberCyan,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "Calibrating Morphin Grid relay...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        is TacticalAdvisorUiState.Streaming -> {
                            Text(
                                text = state.promptLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = state.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                            )
                        }
                        is TacticalAdvisorUiState.Success -> {
                            Text(
                                text = state.promptLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = state.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                            )
                        }
                        is TacticalAdvisorUiState.Error -> {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = DangerRed,
                            )
                            if (lastFullPrompt.isNotBlank()) {
                                Button(
                                    onClick = { advisorViewModel.askTacticalAdvice(lastPromptLabel, lastFullPrompt) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold, contentColor = ObsidianVoid),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("RETRY BRIEFING", fontWeight = FontWeight.Bold)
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
