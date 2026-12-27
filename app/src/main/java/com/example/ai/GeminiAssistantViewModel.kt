package com.example.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiAssistantVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface GeminiUiState {
    data object Idle : GeminiUiState
    data object Loading : GeminiUiState
    data class Streaming(val text: String) : GeminiUiState
    data class Success(val text: String) : GeminiUiState
    data class Error(val message: String) : GeminiUiState
}

/**
 * ViewModel powering the built-in Gemini prompt runner and assistant via Firebase AI Logic.
 * Uses lazy model initialization, explicit thinking levels, streaming responses, and
 * split-timeout failover from gemini-4-hydrogen (LOW) to gemini-3.5-flash-lite (MINIMAL).
 */
class GeminiAssistantViewModel : ViewModel() {

    private val sharedSystemInstruction = content {
        text(
            "Você é um assistente prático integrado ao aplicativo Biblioteca IA. " +
                "Responda sempre em português do Brasil, de forma clara, objetiva e bem organizada. " +
                "Quando receber um comando ou prompt do catálogo, execute o pedido diretamente sem inventar " +
                "especificações técnicas, medidas ou pinagens inexistentes.",
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sharedSystemInstruction,
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow<GeminiUiState>(GeminiUiState.Idle)
    val uiState: StateFlow<GeminiUiState> = _uiState.asStateFlow()

    private var activeJob: Job? = null

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun generateStream(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) {
            _uiState.value = GeminiUiState.Error("Digite um comando ou prompt antes de executar.")
            return
        }

        activeJob?.cancel()
        activeJob = viewModelScope.launch {
            try {
                val fullText = runWithFallback { model ->
                    _uiState.value = GeminiUiState.Loading
                    val accumulatedText = StringBuilder()
                    model.generateContentStream(trimmed).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulatedText.append(delta)
                            _uiState.value = GeminiUiState.Streaming(accumulatedText.toString())
                        }
                    }
                    accumulatedText.toString()
                }
                if (fullText.isNotBlank()) {
                    _uiState.value = GeminiUiState.Success(fullText)
                } else {
                    _uiState.value = GeminiUiState.Error("O modelo retornou uma resposta vazia. Tente novamente.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Streaming timed out after fallback attempt", e)
                _uiState.value = GeminiUiState.Error(
                    "A resposta demorou demais. Verifique a conexão e tente novamente.",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Streaming generation failed", e)
                _uiState.value = GeminiUiState.Error(
                    e.localizedMessage ?: "Falha ao consultar o Gemini. Tente novamente.",
                )
            }
        }
    }

    fun cancelGeneration() {
        val current = _uiState.value
        activeJob?.cancel()
        activeJob = null
        if (current is GeminiUiState.Streaming && current.text.isNotBlank()) {
            _uiState.value = GeminiUiState.Success(current.text)
        } else if (current is GeminiUiState.Loading) {
            _uiState.value = GeminiUiState.Idle
        }
    }

    fun reset() {
        activeJob?.cancel()
        activeJob = null
        _uiState.value = GeminiUiState.Idle
    }
}
