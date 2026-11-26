package com.example.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "TacticalGridAdvisorVM"
private const val INFERENCE_TIMEOUT_MS = 60_000L

sealed interface TacticalAdvisorUiState {
    data object Idle : TacticalAdvisorUiState
    data object Loading : TacticalAdvisorUiState
    data class Streaming(val promptLabel: String, val text: String) : TacticalAdvisorUiState
    data class Success(val promptLabel: String, val text: String) : TacticalAdvisorUiState
    data class Error(val message: String) : TacticalAdvisorUiState
}

/**
 * Gemini API Tactical Advisor powered by Firebase AI Logic (`Firebase.ai` + App Check).
 * Provides live squad, Battle Tower modifier, and Zord tactical briefings without API keys.
 */
class TacticalGridAdvisorViewModel : ViewModel() {

    private val model by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    private val _uiState = MutableStateFlow<TacticalAdvisorUiState>(TacticalAdvisorUiState.Idle)
    val uiState: StateFlow<TacticalAdvisorUiState> = _uiState.asStateFlow()

    fun askTacticalAdvice(
        promptLabel: String,
        playerContextPrompt: String,
    ) {
        val trimmed = playerContextPrompt.trim()
        if (trimmed.isEmpty()) {
            _uiState.value = TacticalAdvisorUiState.Error("Enter a tactical question for Zordon & Alpha 5.")
            return
        }

        viewModelScope.launch {
            _uiState.value = TacticalAdvisorUiState.Loading
            val accumulated = StringBuilder()
            try {
                withTimeout(INFERENCE_TIMEOUT_MS) {
                    model.generateContentStream(trimmed).collect { chunk ->
                        val textChunk = chunk.text.orEmpty()
                        if (textChunk.isNotEmpty()) {
                            accumulated.append(textChunk)
                            _uiState.value = TacticalAdvisorUiState.Streaming(
                                promptLabel = promptLabel,
                                text = accumulated.toString(),
                            )
                        }
                    }
                }
                val finalOutput = accumulated.toString().trim()
                if (finalOutput.isNotEmpty()) {
                    _uiState.value = TacticalAdvisorUiState.Success(
                        promptLabel = promptLabel,
                        text = finalOutput,
                    )
                } else {
                    _uiState.value = TacticalAdvisorUiState.Error("Zordon relay returned an empty briefing. Try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini tactical briefing timed out after ${INFERENCE_TIMEOUT_MS}ms", e)
                _uiState.value = TacticalAdvisorUiState.Error(
                    "Briefing timed out after 60 seconds. Check connection and try again.",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalStateException) {
                Log.e(TAG, "Firebase AI Logic unavailable (FirebaseApp uninitialized)", e)
                _uiState.value = TacticalAdvisorUiState.Error(
                    "Morphin Grid Gemini relay requires Firebase configuration (app/google-services.json).",
                )
            } catch (e: Throwable) {
                Log.e(TAG, "Firebase AI tactical briefing failed", e)
                _uiState.value = TacticalAdvisorUiState.Error(
                    e.localizedMessage ?: "Failed to contact Morphin Grid Gemini relay.",
                )
            }
        }
    }

    fun clearBriefing() {
        _uiState.value = TacticalAdvisorUiState.Idle
    }
}
