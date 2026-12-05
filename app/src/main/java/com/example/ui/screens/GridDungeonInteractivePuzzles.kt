package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.DungeonBoundItemCatalog
import com.example.model.GridDungeonProgressionEngine
import com.example.model.GridDungeonPuzzleEngine
import com.example.model.GridDungeonPuzzleEngine.CircuitTileKind
import com.example.model.GridDungeonPuzzleEngine.OpticalCellKind
import com.example.model.GridDungeonPuzzleEngine.PuzzleEvaluationResult
import com.example.model.GridDungeonPuzzleEngine.ValveState
import com.example.model.GridPuzzleDef
import com.example.model.GridPuzzleType
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun GridDungeonInteractivePuzzleDialog(
    puzzle: GridPuzzleDef,
    isSolvedThisWeek: Boolean = false,
    isHistoricallyDiscovered: Boolean = false,
    isChallengeMode: Boolean = false,
    onDismiss: () -> Unit,
    onSolved: (PuzzleEvaluationResult) -> Unit,
) {
    var showHint by remember(puzzle.id) { mutableStateOf(false) }
    var lastEvaluation by remember(puzzle.id) { mutableStateOf<PuzzleEvaluationResult?>(null) }

    val toolId = GridDungeonProgressionEngine.PUZZLE_TOOL_BY_PUZZLE_ID[puzzle.id]
        ?: puzzle.rewardTemporaryItem?.id.orEmpty()
    val toolDef = DungeonBoundItemCatalog.byId(toolId) ?: puzzle.rewardTemporaryItem

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CommandDeck,
            border = BorderStroke(1.5.dp, if (isChallengeMode) RangerCrimson else CyberCyan),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 600.dp)
                .heightIn(max = 720.dp)
                .testTag("interactive_puzzle_dialog_${puzzle.id}"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header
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
                        Icon(
                            imageVector = Icons.Filled.Build,
                            contentDescription = puzzle.title,
                            tint = if (isChallengeMode) RangerCrimson else CyberCyan,
                            modifier = Modifier.size(22.dp),
                        )
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "MECHANIC: ${puzzle.mechanicFamily.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isChallengeMode) RangerCrimson else MorphinGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                )
                                if (isHistoricallyDiscovered) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MorphinGold.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.65f)),
                                    ) {
                                        Text(
                                            text = "ARCHIVE DISCOVERED",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MorphinGold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = puzzle.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberCyan,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_close_puzzle_dialog"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close Puzzle Terminal",
                            tint = TextSecondary,
                        )
                    }
                }

                // Description + Weekly Reward Status
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SteelSurface,
                    border = BorderStroke(1.dp, BorderSteel),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = puzzle.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isSolvedThisWeek) {
                                    "WEEKLY PAYOUT CLAIMED (+${puzzle.rewardCredits} Credits)"
                                } else {
                                    "WEEKLY REWARD: +${puzzle.rewardCredits} Grid Credits"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSolvedThisWeek) SuccessGreen else MorphinGold,
                            )
                            if (toolDef != null) {
                                Text(
                                    text = "WEEKLY TOOL: ${toolDef.name}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan,
                                )
                            }
                        }
                    }
                }

                // Alpha-5 Tactical Scan Hint Toggle (NEVER reveals raw solutionCode)
                TextButton(
                    onClick = { showHint = !showHint },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_toggle_puzzle_hint"),
                ) {
                    Text(
                        text = if (showHint) "HIDE TACTICAL SCAN HINT" else "RUN ALPHA-5 TACTICAL SCAN (HINT)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (showHint) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ObsidianVoid,
                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = puzzle.hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MorphinGold,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }

                // Interactive Board per GridPuzzleType
                when (puzzle.type) {
                    GridPuzzleType.STEAM_VALVES -> SteamValvesInteractiveBoard(
                        puzzle = puzzle,
                        isChallengeMode = isChallengeMode,
                        onEvaluated = { eval ->
                            lastEvaluation = eval
                            if (eval.isPrimarySolved) onSolved(eval)
                        },
                    )
                    GridPuzzleType.POWER_ROUTING -> PowerRoutingInteractiveBoard(
                        puzzle = puzzle,
                        isChallengeMode = isChallengeMode,
                        onEvaluated = { eval ->
                            lastEvaluation = eval
                            if (eval.isPrimarySolved) onSolved(eval)
                        },
                    )
                    GridPuzzleType.TARGETING_SYSTEM -> TargetingSystemInteractiveBoard(
                        puzzle = puzzle,
                        isChallengeMode = isChallengeMode,
                        onEvaluated = { eval ->
                            lastEvaluation = eval
                            if (eval.isPrimarySolved) onSolved(eval)
                        },
                    )
                    GridPuzzleType.VOLTAGE_OVERLOAD -> VoltageOverloadInteractiveBoard(
                        puzzle = puzzle,
                        isChallengeMode = isChallengeMode,
                        onEvaluated = { eval ->
                            lastEvaluation = eval
                            if (eval.isPrimarySolved) onSolved(eval)
                        },
                    )
                    GridPuzzleType.OPTIC_FREQUENCY_SYNC -> OpticFrequencyInteractiveBoard(
                        puzzle = puzzle,
                        isChallengeMode = isChallengeMode,
                        onEvaluated = { eval ->
                            lastEvaluation = eval
                            if (eval.isPrimarySolved) onSolved(eval)
                        },
                    )
                }

                // Live Evaluation Feedback
                lastEvaluation?.let { eval ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (eval.isPrimarySolved) {
                            SuccessGreen.copy(alpha = 0.16f)
                        } else {
                            RangerCrimson.copy(alpha = 0.16f)
                        },
                        border = BorderStroke(1.dp, if (eval.isPrimarySolved) SuccessGreen else RangerCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("puzzle_feedback_banner"),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (eval.isPrimarySolved) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                contentDescription = null,
                                tint = if (eval.isPrimarySolved) SuccessGreen else RangerCrimson,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = eval.feedbackMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (eval.isPrimarySolved) SuccessGreen else RangerCrimson,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================================
// 1. FLOOR 1 (M1_C1): STEAM_VALVES — 3 Brass Rotary Valves + Pressure Regulator + Pull Lever
// ============================================================================================
@Composable
private fun SteamValvesInteractiveBoard(
    puzzle: GridPuzzleDef,
    isChallengeMode: Boolean,
    onEvaluated: (PuzzleEvaluationResult) -> Unit,
) {
    var boardState by remember(puzzle.id, isChallengeMode) {
        mutableStateOf(GridDungeonPuzzleEngine.initialSteamValvesState(isChallengeMode))
    }
    val psiProgress = (boardState.currentPsi / 120f).coerceIn(0f, 1f)
    val isSafe60 = boardState.isSafePressureWindow

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SteelSurface,
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("board_steam_valves"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "FOUNDRY BOILER MANIFOLD GAUGE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberCyan,
                    )
                    Text(
                        text = if (isChallengeMode) {
                            "Challenge Pressure Drift Active (${boardState.challengeDriftPsi} PSI): Open Left & Right valves, close Center valve, and trim Regulator to 60 PSI."
                        } else {
                            "Open Left (35 PSI) & Right (25 PSI) valves and close Center valve (45 PSI) to reach exact 60 PSI equilibrium."
                        },
                        fontSize = 10.sp,
                        color = TextSecondary,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isSafe60) SuccessGreen.copy(alpha = 0.2f) else RangerCrimson.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, if (isSafe60) SuccessGreen else RangerCrimson),
                ) {
                    Text(
                        text = "${boardState.currentPsi} / 60 PSI",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = if (isSafe60) SuccessGreen else TextPrimary,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("steam_psi_gauge_readout"),
                    )
                }
            }

            LinearProgressIndicator(
                progress = { psiProgress },
                color = if (isSafe60) SuccessGreen else MorphinGold,
                trackColor = ObsidianVoid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
            )

            val valveSpecs = listOf(
                Triple(0, "VALVE 1 (LEFT BOILER • 35 PSI)", boardState.leftValve),
                Triple(1, "VALVE 2 (CENTER CORE • 45 PSI)", boardState.centerValve),
                Triple(2, "VALVE 3 (RIGHT VENT • 25 PSI)", boardState.rightValve),
            )
            valveSpecs.forEach { (idx, label, valveState) ->
                val isOpen = valveState == ValveState.OPEN
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, if (isOpen) CyberCyan else BorderSteel),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Status: ${valveState.label}",
                                fontSize = 9.5.sp,
                                color = if (isOpen) CyberCyan else TextSecondary,
                            )
                        }
                        Button(
                            onClick = {
                                boardState = GridDungeonPuzzleEngine.toggleSteamValve(boardState, idx)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isOpen) CyberCyan else SteelSurface,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_toggle_valve_${idx + 1}"),
                        ) {
                            Text(
                                text = if (isOpen) "OPEN (TAP TO CLOSE)" else "CLOSED (TAP TO OPEN)",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isOpen) ObsidianVoid else TextPrimary,
                            )
                        }
                    }
                }
            }

            // Pressure Trim Regulator (-5 / +5 PSI)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ObsidianVoid,
                border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MANIFOLD TRIM REGULATOR (${boardState.regulatorOffsetPsi} PSI)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MorphinGold,
                        )
                        Text(
                            text = "Compensates for Challenge gauge drift in 5 PSI steps.",
                            fontSize = 9.sp,
                            color = TextSecondary,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                boardState = GridDungeonPuzzleEngine.adjustSteamRegulator(boardState, -5)
                            },
                            border = BorderStroke(1.dp, MorphinGold),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_regulator_minus"),
                        ) {
                            Text("-5 PSI", fontSize = 9.5.sp, color = MorphinGold, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                boardState = GridDungeonPuzzleEngine.adjustSteamRegulator(boardState, 5)
                            },
                            border = BorderStroke(1.dp, MorphinGold),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_regulator_plus"),
                        ) {
                            Text("+5 PSI", fontSize = 9.5.sp, color = MorphinGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        boardState = GridDungeonPuzzleEngine.initialSteamValvesState(isChallengeMode)
                    },
                    border = BorderStroke(1.dp, BorderSteel),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_reset_steam_valves"),
                ) {
                    Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Reset", tint = TextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("RESET", fontSize = 10.sp, color = TextSecondary)
                }

                Button(
                    onClick = {
                        val (nextState, result) = GridDungeonPuzzleEngine.evaluateSteamValves(puzzle, boardState)
                        boardState = nextState
                        onEvaluated(result)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_execute_puzzle_override"),
                ) {
                    Text(
                        text = "PULL PRESSURE RELEASE LEVER",
                        color = ObsidianVoid,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                    )
                }
            }
        }
    }
}

// ============================================================================================
// 2. FLOOR 2 (M2_B2): POWER_ROUTING — 3x3 Rotating Conduit Circuit Matrix
// ============================================================================================
@Composable
private fun PowerRoutingInteractiveBoard(
    puzzle: GridPuzzleDef,
    isChallengeMode: Boolean,
    onEvaluated: (PuzzleEvaluationResult) -> Unit,
) {
    var boardState by remember(puzzle.id, isChallengeMode) {
        mutableStateOf(GridDungeonPuzzleEngine.initialPowerRoutingState(isChallengeMode))
    }
    val trace = remember(boardState) { boardState.trace() }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SteelSurface,
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("board_power_routing"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "3×3 CONDUIT ROUTING MATRIX",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyberCyan,
            )
            Text(
                text = "Tap rotatable conduit tiles to rotate 90°. Route current from Source [0,0] to Ground [2,2] without energizing Overload [2,0]. Optional Bonus: Also energize Auxiliary Relay [0,2] to weaken Sector 2 enemy shields by 30%.",
                fontSize = 10.sp,
                color = TextSecondary,
            )

            for (row in 0..2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (col in 0..2) {
                        val idx = row * 3 + col
                        val tile = boardState.tiles[idx]
                        val isEnergized = tile.index in trace.energizedIndices
                        val borderColor = when {
                            tile.kind == CircuitTileKind.OVERLOAD && isEnergized -> RangerCrimson
                            tile.kind == CircuitTileKind.GROUND && isEnergized -> SuccessGreen
                            tile.kind == CircuitTileKind.AUX_RELAY && isEnergized -> MorphinGold
                            isEnergized -> CyberCyan
                            else -> BorderSteel
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ObsidianVoid,
                            border = BorderStroke(if (isEnergized) 1.6.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 68.dp)
                                .then(
                                    if (tile.rotatable) {
                                        Modifier.clickable {
                                            boardState = GridDungeonPuzzleEngine.rotatePowerTile(boardState, idx)
                                        }
                                    } else {
                                        Modifier
                                    },
                                )
                                .testTag("power_tile_$idx"),
                        ) {
                            Column(
                                modifier = Modifier.padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "[${tile.col},${tile.row}] ${tile.kind.name}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isEnergized) borderColor else TextPrimary,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = tile.ports().joinToString("/") { it.name.first().toString() }.ifEmpty { "SEALED" },
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isEnergized) CyberCyan else TextSecondary,
                                )
                                Text(
                                    text = if (tile.rotatable) "${tile.rotationDeg}° (TAP)" else "FIXED",
                                    fontSize = 8.5.sp,
                                    color = MorphinGold,
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        boardState = GridDungeonPuzzleEngine.initialPowerRoutingState(isChallengeMode)
                    },
                    border = BorderStroke(1.dp, BorderSteel),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_reset_power_routing"),
                ) {
                    Text("RESET", fontSize = 10.sp, color = TextSecondary)
                }

                Button(
                    onClick = {
                        val (nextState, result) = GridDungeonPuzzleEngine.evaluatePowerRouting(puzzle, boardState)
                        boardState = nextState
                        onEvaluated(result)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_execute_puzzle_override"),
                ) {
                    Text(
                        text = "ENGAGE RELAY CIRCUIT",
                        color = ObsidianVoid,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                    )
                }
            }
        }
    }
}

// ============================================================================================
// 3. FLOOR 3 (M3_B2): TARGETING_SYSTEM — 4x4 Optical Mirror Reflection Grid
// ============================================================================================
@Composable
private fun TargetingSystemInteractiveBoard(
    puzzle: GridPuzzleDef,
    isChallengeMode: Boolean,
    onEvaluated: (PuzzleEvaluationResult) -> Unit,
) {
    var boardState by remember(puzzle.id, isChallengeMode) {
        mutableStateOf(GridDungeonPuzzleEngine.initialTargetingSystemState(isChallengeMode))
    }
    val rayTrace = remember(boardState) { boardState.traceBeams() }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SteelSurface,
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("board_targeting_system"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "4×4 OPTICAL PRISM DEFLECTION GRID",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyberCyan,
            )
            Text(
                text = "Tap Mirrors [2,0], [2,2], and [1,2] to cycle their angle (OFF / 45° / 90° / 135°). Guide the Emitter beam [0,0] into Dampener [3,2] without striking red Hazard nodes. Optional Bonus: Illuminate Hidden Reflector [0,2] to reveal Secret [E3] & disable Sector 3 Marked ambush!",
                fontSize = 10.sp,
                color = TextSecondary,
            )

            for (row in 0..3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    for (col in 0..3) {
                        val cell = boardState.cellAt(col, row)!!
                        val isLit = (col to row) in rayTrace.litCoords
                        val isInteractive = !cell.locked &&
                            (cell.kind == OpticalCellKind.MIRROR || cell.kind == OpticalCellKind.SPLITTER_PRISM)
                        val borderColor = when {
                            cell.kind == OpticalCellKind.HAZARD && isLit -> RangerCrimson
                            cell.kind == OpticalCellKind.DAMPENER && isLit -> SuccessGreen
                            cell.kind == OpticalCellKind.OPTIONAL_SENSOR && isLit -> MorphinGold
                            isLit -> CyberCyan
                            else -> BorderSteel
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ObsidianVoid,
                            border = BorderStroke(if (isLit) 1.5.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .then(
                                    if (isInteractive) {
                                        Modifier.clickable {
                                            boardState = GridDungeonPuzzleEngine.cycleOpticalMirror(boardState, col, row)
                                        }
                                    } else {
                                        Modifier
                                    },
                                )
                                .testTag("optical_cell_${col}_$row"),
                        ) {
                            Column(
                                modifier = Modifier.padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = "[$col,$row]",
                                    fontSize = 8.sp,
                                    color = TextSecondary,
                                )
                                Text(
                                    text = when (cell.kind) {
                                        OpticalCellKind.EMITTER -> "EMIT"
                                        OpticalCellKind.DAMPENER -> "DAMP"
                                        OpticalCellKind.OPTIONAL_SENSOR -> "REFL"
                                        OpticalCellKind.HAZARD -> "HAZ"
                                        OpticalCellKind.MIRROR -> cell.orientation.label
                                        OpticalCellKind.SPLITTER_PRISM -> "SPLIT ${cell.orientation.label}"
                                        OpticalCellKind.EMPTY -> if (isLit) "BEAM" else "·"
                                    },
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isLit) borderColor else TextPrimary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val result = GridDungeonPuzzleEngine.evaluateTargetingSystem(puzzle, boardState)
                    onEvaluated(result)
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_execute_puzzle_override"),
            ) {
                Text(
                    text = "LOCK PRISM ALIGNMENT",
                    color = ObsidianVoid,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

// ============================================================================================
// 4. FLOOR 4 (M4_B2): VOLTAGE_OVERLOAD — Capacitor Switchboard + Ground Rod + Stabilizer
// ============================================================================================
@Composable
private fun VoltageOverloadInteractiveBoard(
    puzzle: GridPuzzleDef,
    isChallengeMode: Boolean,
    onEvaluated: (PuzzleEvaluationResult) -> Unit,
) {
    var boardState by remember(puzzle.id, isChallengeMode) {
        mutableStateOf(GridDungeonPuzzleEngine.initialVoltageOverloadState(isChallengeMode))
    }
    val isExact100 = boardState.effectiveVolts == 100 && boardState.groundRodEngaged

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SteelSurface,
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("board_voltage_overload"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ARENA CAPACITOR SWITCHBOARD",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberCyan,
                    )
                    Text(
                        text = "Combine capacitor banks for exact 100V and engage the Central Copper Ground Rod before discharging.",
                        fontSize = 10.sp,
                        color = TextSecondary,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isExact100) SuccessGreen.copy(alpha = 0.2f) else RangerCrimson.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, if (isExact100) SuccessGreen else RangerCrimson),
                ) {
                    Text(
                        text = "${boardState.effectiveVolts} / 100V",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = if (isExact100) SuccessGreen else TextPrimary,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("voltage_readout"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(20, 40, 60).forEach { volts ->
                    val active = volts in boardState.selectedCapacitors
                    Button(
                        onClick = {
                            boardState = GridDungeonPuzzleEngine.toggleCapacitor(boardState, volts)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (active) CyberCyan else ObsidianVoid,
                        ),
                        border = BorderStroke(1.dp, if (active) CyberCyan else BorderSteel),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_capacitor_$volts"),
                    ) {
                        Text(
                            text = "${volts}V ${if (active) "ON" else "OFF"}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (active) ObsidianVoid else TextPrimary,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        boardState = GridDungeonPuzzleEngine.toggleGroundRod(boardState)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (boardState.groundRodEngaged) SuccessGreen else ObsidianVoid,
                    ),
                    border = BorderStroke(1.dp, if (boardState.groundRodEngaged) SuccessGreen else BorderSteel),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_toggle_ground_rod"),
                ) {
                    Text(
                        text = if (boardState.groundRodEngaged) "GROUND ROD: ENGAGED" else "GROUND ROD: DISENGAGED",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (boardState.groundRodEngaged) ObsidianVoid else TextPrimary,
                    )
                }

                Button(
                    onClick = {
                        boardState = GridDungeonPuzzleEngine.toggleVoltageClueProbe(boardState)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (boardState.optionalClueProbeEngaged) MorphinGold else ObsidianVoid,
                    ),
                    border = BorderStroke(1.dp, if (boardState.optionalClueProbeEngaged) MorphinGold else BorderSteel),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_toggle_voltage_clue_probe"),
                ) {
                    Text(
                        text = if (boardState.optionalClueProbeEngaged) "BONUS PROBE: ON" else "BONUS PROBE: OFF",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (boardState.optionalClueProbeEngaged) ObsidianVoid else MorphinGold,
                    )
                }
            }

            if (isChallengeMode) {
                OutlinedButton(
                    onClick = {
                        boardState = GridDungeonPuzzleEngine.pulseVoltageStabilizer(boardState)
                    },
                    border = BorderStroke(1.dp, MorphinGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_pulse_voltage_stabilizer"),
                ) {
                    Text(
                        text = "CHALLENGE STABILIZER BOOST (+${boardState.stabilizerBoostVolts}V COMPENSATOR)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                    )
                }
            }

            Button(
                onClick = {
                    val (nextState, result) = GridDungeonPuzzleEngine.evaluateVoltageOverload(puzzle, boardState)
                    boardState = nextState
                    onEvaluated(result)
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_execute_puzzle_override"),
            ) {
                Text(
                    text = "DISCHARGE CAPACITOR LOAD",
                    color = ObsidianVoid,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

// ============================================================================================
// 5. FLOOR 5 (M5_B2): OPTIC_FREQUENCY_SYNC — Dual-Sensor Waveform + Optional 490nm Cyan
// ============================================================================================
@Composable
private fun OpticFrequencyInteractiveBoard(
    puzzle: GridPuzzleDef,
    isChallengeMode: Boolean,
    onEvaluated: (PuzzleEvaluationResult) -> Unit,
) {
    var boardState by remember(puzzle.id, isChallengeMode) {
        mutableStateOf(GridDungeonPuzzleEngine.initialOpticFrequencyState(isChallengeMode))
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SteelSurface,
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("board_optic_frequency"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "MONOCLE OPTIC WAVEFORM INTERFEROMETER",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CyberCyan,
            )
            Text(
                text = "Tune Sensor 1 to 650nm (Magenta) and Sensor 2 to 580nm (Gold) to unlock [C2] and forge the Imperial Frequency Key. Optional Bonus: Tune Channel 3 to 490nm (Cyan) to unseal Secret Observatory [F2]!",
                fontSize = 10.sp,
                color = TextSecondary,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianVoid)
                    .border(1.dp, BorderSteel, RoundedCornerShape(8.dp))
                    .padding(6.dp),
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    val midY = h / 2f
                    val path = Path()
                    val freq = (boardState.magentaNm - 500) / 50f
                    val phaseRad = (boardState.phaseDeg / 180f) * PI.toFloat()
                    for (i in 0..60) {
                        val x = (i / 60f) * w
                        val y = midY + sin((i / 60f) * freq * 2f * PI.toFloat() + phaseRad) * (h * 0.35f)
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(path, color = RangerCrimson, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
                    drawLine(color = BorderSteel, start = Offset(0f, midY), end = Offset(w, midY), strokeWidth = 1.dp.toPx())
                }
                Text(
                    text = "M:${boardState.magentaNm}nm • G:${boardState.goldNm}nm • C:${boardState.cyanNm}nm • Φ:${boardState.phaseDeg}°",
                    fontSize = 9.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("optic_waveform_readout"),
                )
            }

            val channels = listOf(
                Triple(0, "CHANNEL 1 • MAGENTA CARRIER (${boardState.magentaNm}nm / Target 650nm)", RangerCrimson),
                Triple(1, "CHANNEL 2 • GOLD COUNTER-WAVE (${boardState.goldNm}nm / Target 580nm)", MorphinGold),
                Triple(2, "OPTIONAL CHANNEL 3 • CYAN HARMONIC (${boardState.cyanNm}nm / Bonus 490nm)", CyberCyan),
            )
            channels.forEach { (chIdx, label, accent) ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = label,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    boardState = GridDungeonPuzzleEngine.stepFrequency(boardState, chIdx, -10)
                                },
                                border = BorderStroke(1.dp, accent),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_optic_ch${chIdx + 1}_minus"),
                            ) {
                                Text("-10nm", fontSize = 9.sp, color = accent, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    boardState = GridDungeonPuzzleEngine.stepFrequency(boardState, chIdx, 10)
                                },
                                border = BorderStroke(1.dp, accent),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_optic_ch${chIdx + 1}_plus"),
                            ) {
                                Text("+10nm", fontSize = 9.sp, color = accent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (isChallengeMode) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, RangerBlue),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "CHALLENGE PHASE LOCK (${boardState.phaseDeg}° / Target 180°)",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(
                            onClick = {
                                boardState = GridDungeonPuzzleEngine.stepOpticPhase(boardState, 45)
                            },
                            border = BorderStroke(1.dp, CyberCyan),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_optic_phase_step"),
                        ) {
                            Text("+45° PHASE", fontSize = 9.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val result = GridDungeonPuzzleEngine.evaluateOpticFrequency(puzzle, boardState)
                    onEvaluated(result)
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_execute_puzzle_override"),
            ) {
                Text(
                    text = "SYNCHRONIZE OPTIC CARRIER",
                    color = ObsidianVoid,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                )
            }
        }
    }
}
