package com.example.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "TacticalGridAdvisorVM"
private const val INFERENCE_TIMEOUT_MS = 60_000L
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"

data class Alpha5ChatMessage(
    val id: String,
    val isUser: Boolean,
    val label: String,
    val text: String,
    val isStreaming: Boolean = false,
)

sealed interface TacticalAdvisorUiState {
    data object Idle : TacticalAdvisorUiState
    data object Loading : TacticalAdvisorUiState
    data class Streaming(val promptLabel: String, val text: String) : TacticalAdvisorUiState
    data class Success(val promptLabel: String, val text: String) : TacticalAdvisorUiState
    data class Error(val message: String) : TacticalAdvisorUiState
}

/**
 * Alpha 5 Comprehensive Player-Aware Game Guide powered by Firebase AI Logic (`Firebase.ai` + App Check).
 * Uses `gemini-4-hydrogen` (ThinkingLevel.LOW) with automatic failover to `gemini-3.5-flash-lite`
 * (ThinkingLevel.MINIMAL), multi-turn conversation history, and modular read-only game context.
 */
class TacticalGridAdvisorViewModel : ViewModel() {

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = content {
                text(Alpha5KnowledgeBase.SYSTEM_INSTRUCTION)
            },
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content {
                text(Alpha5KnowledgeBase.SYSTEM_INSTRUCTION)
            },
        )
    }

    private var activeChat: Chat? = null
    private var usingFallbackModel = false
    private val conversationHistory = mutableListOf<Content>()
    private var msgSeq = 0L

    private val _uiState = MutableStateFlow<TacticalAdvisorUiState>(TacticalAdvisorUiState.Idle)
    val uiState: StateFlow<TacticalAdvisorUiState> = _uiState.asStateFlow()

    private val _messages = MutableStateFlow<List<Alpha5ChatMessage>>(emptyList())
    val messages: StateFlow<List<Alpha5ChatMessage>> = _messages.asStateFlow()

    fun askTacticalAdvice(
        promptLabel: String,
        playerContextPrompt: String,
        userDisplayText: String = promptLabel,
    ) {
        val trimmed = playerContextPrompt.trim()
        if (trimmed.isEmpty()) {
            _uiState.value = TacticalAdvisorUiState.Error("Ask Alpha 5 a question about Ranger Saga.")
            return
        }

        val userMsg = Alpha5ChatMessage(
            id = "u_${++msgSeq}",
            isUser = true,
            label = promptLabel,
            text = userDisplayText.ifBlank { promptLabel },
        )
        val assistantMsgId = "a_${++msgSeq}"
        _messages.value = _messages.value + userMsg + Alpha5ChatMessage(
            id = assistantMsgId,
            isUser = false,
            label = "Alpha 5",
            text = "",
            isStreaming = true,
        )

        viewModelScope.launch {
            _uiState.value = TacticalAdvisorUiState.Loading
            try {
                val reply = executeStreamingTurn(
                    promptLabel = promptLabel,
                    groundedPrompt = trimmed,
                    assistantMsgId = assistantMsgId,
                )
                if (reply.isNotEmpty()) {
                    conversationHistory.add(content(role = "user") { text(userDisplayText.ifBlank { promptLabel }) })
                    conversationHistory.add(content(role = "model") { text(reply) })
                    if (conversationHistory.size > 16) {
                        val dropCount = conversationHistory.size - 16
                        repeat(dropCount) { conversationHistory.removeAt(0) }
                    }
                    updateAssistantMessage(assistantMsgId, reply, streaming = false)
                    _uiState.value = TacticalAdvisorUiState.Success(
                        promptLabel = promptLabel,
                        text = reply,
                    )
                } else {
                    removeMessage(assistantMsgId)
                    _uiState.value = TacticalAdvisorUiState.Error("Alpha 5's Morphin Grid relay returned an empty briefing. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Alpha 5 briefing timed out after ${INFERENCE_TIMEOUT_MS}ms", e)
                removeMessage(assistantMsgId)
                _uiState.value = TacticalAdvisorUiState.Error(
                    "Briefing timed out after 60 seconds. Check your connection and try again.",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalStateException) {
                Log.e(TAG, "Firebase AI Logic unavailable", e)
                removeMessage(assistantMsgId)
                _uiState.value = TacticalAdvisorUiState.Error(
                    "Morphin Grid Gemini relay is temporarily unavailable. Check Firebase setup and connection.",
                )
            } catch (e: Throwable) {
                Log.e(TAG, "Alpha 5 tactical briefing failed", e)
                removeMessage(assistantMsgId)
                _uiState.value = TacticalAdvisorUiState.Error(
                    e.localizedMessage ?: "Failed to contact Morphin Grid Gemini relay.",
                )
            }
        }
    }

    private suspend fun executeStreamingTurn(
        promptLabel: String,
        groundedPrompt: String,
        assistantMsgId: String,
    ): String {
        val primaryAttempt = runCatching {
            val chat = activeChat ?: primaryModel.startChat(history = conversationHistory.toList()).also {
                activeChat = it
                usingFallbackModel = false
            }
            streamFromChat(chat, promptLabel, groundedPrompt, assistantMsgId)
        }
        primaryAttempt.onSuccess { text ->
            if (text.isNotEmpty()) return text
        }
        val err = primaryAttempt.exceptionOrNull()
        if (err is CancellationException && err !is TimeoutCancellationException) {
            throw err
        }
        if (usingFallbackModel && err != null) {
            throw err
        }

        Log.w(TAG, "Primary model $PRIMARY_MODEL failed (${err?.message}); failing over to $FALLBACK_MODEL")
        usingFallbackModel = true
        val fallbackChat = fallbackModel.startChat(history = conversationHistory.toList())
        activeChat = fallbackChat
        return streamFromChat(fallbackChat, promptLabel, groundedPrompt, assistantMsgId)
    }

    private suspend fun streamFromChat(
        chat: Chat,
        promptLabel: String,
        groundedPrompt: String,
        assistantMsgId: String,
    ): String {
        val accumulated = StringBuilder()
        withTimeout(INFERENCE_TIMEOUT_MS) {
            chat.sendMessageStream(groundedPrompt).collect { chunk ->
                val textChunk = chunk.text.orEmpty()
                if (textChunk.isNotEmpty()) {
                    accumulated.append(textChunk)
                    val current = accumulated.toString()
                    updateAssistantMessage(assistantMsgId, current, streaming = true)
                    _uiState.value = TacticalAdvisorUiState.Streaming(
                        promptLabel = promptLabel,
                        text = current,
                    )
                }
            }
        }
        return accumulated.toString().trim()
    }

    private fun updateAssistantMessage(id: String, text: String, streaming: Boolean) {
        _messages.value = _messages.value.map { msg ->
            if (msg.id == id) msg.copy(text = text, isStreaming = streaming) else msg
        }
    }

    private fun removeMessage(id: String) {
        _messages.value = _messages.value.filterNot { it.id == id }
    }

    fun clearBriefing() {
        activeChat = null
        usingFallbackModel = false
        conversationHistory.clear()
        _messages.value = emptyList()
        _uiState.value = TacticalAdvisorUiState.Idle
    }
}
