package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Alpha5TutorialCatalog
import com.example.model.TutorialMessageDef
import com.example.model.TutorialSectionId
import com.example.ui.theme.*

@Composable
fun Alpha5TutorialOverlay(
    tutorial: TutorialMessageDef,
    onDismiss: () -> Unit,
    onComplete: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var panelIndex by remember(tutorial.id) { mutableStateOf(0) }
    val totalPanels = tutorial.panels.size
    val currentPanel = tutorial.panels.getOrNull(panelIndex) ?: tutorial.panels.first()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0D1117).copy(alpha = 0.90f))
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .border(BorderStroke(2.dp, MorphinGold.copy(alpha = 0.85f)), RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF161B22),
            tonalElevation = 12.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = RangerBlue.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, RangerBlue),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.SmartToy,
                                    contentDescription = "Alpha 5",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "ALPHA 5 BRIEFING",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                            )
                            Text(
                                text = tutorial.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close Tutorial",
                            tint = TextSecondary,
                        )
                    }
                }

                HorizontalDivider(color = BorderSteel.copy(alpha = 0.5f), thickness = 1.dp)

                // Alpha 5 Sprite / Chibi representation and dialogue box
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    // Chibi Alpha 5 Graphic Box (Golden Saucer Helmet & Lightning Crest)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF161A22),
                        border = BorderStroke(1.5.dp, MorphinGold),
                        modifier = Modifier
                            .size(100.dp, 120.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp, 54.dp)
                                    .background(MorphinGold, RoundedCornerShape(26.dp))
                                    .border(1.5.dp, RangerCrimson, RoundedCornerShape(26.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .width(36.dp)
                                            .height(8.dp)
                                            .background(RangerCrimson, RoundedCornerShape(4.dp))
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "ALPHA 5",
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "COMMAND GUIDE",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontSize = 9.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    // Dialogue Speech Bubble Surface
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1E242E),
                        border = BorderStroke(1.dp, BorderSteel),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 110.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = currentPanel.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                lineHeight = 20.sp,
                            )
                            if (currentPanel.practicalTip.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MorphinGold.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = "Tip",
                                            tint = MorphinGold,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = currentPanel.practicalTip,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MorphinGold,
                                            fontSize = 11.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Navigation Controls & Panel Indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Briefing ${panelIndex + 1} of $totalPanels",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (panelIndex > 0) {
                            OutlinedButton(
                                onClick = { panelIndex-- },
                                border = BorderStroke(1.dp, BorderSteel),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Icon(Icons.Filled.ChevronLeft, contentDescription = "Back", tint = TextPrimary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("PREV", color = TextPrimary, fontSize = 12.sp)
                            }
                        }

                        if (panelIndex < totalPanels - 1) {
                            Button(
                                onClick = { panelIndex++ },
                                colors = ButtonDefaults.buttonColors(containerColor = RangerBlue),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("NEXT", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Filled.ChevronRight, contentDescription = "Next", tint = TextPrimary)
                            }
                        } else {
                            Button(
                                onClick = {
                                    onComplete(tutorial.id)
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("GOT IT!", color = ObsidianVoid, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
