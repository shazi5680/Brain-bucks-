package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.CoachChatMessage
import com.example.data.ai.CoachModelMode
import com.example.data.ai.PuzzleCoachService
import com.example.data.puzzle.PuzzleSpec
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class CoachViewModel(
    private val coachService: PuzzleCoachService = PuzzleCoachService()
) : ViewModel() {

    private val _selectedMode = MutableStateFlow(CoachModelMode.HYDROGEN)
    val selectedMode: StateFlow<CoachModelMode> = _selectedMode.asStateFlow()

    private val _messages = MutableStateFlow(
        listOf(
            CoachChatMessage(
                id = "welcome",
                isUser = false,
                text = "Hi! I'm OwlBot, your BrainBucks Puzzle Coach. Ask me for puzzle strategies, mental math tricks, or switch to Deep Thinker (Gemini 4 Carbon with High Thinking) for step-by-step logic breakdowns!",
                modeUsed = CoachModelMode.HYDROGEN
            )
        )
    )
    val messages: StateFlow<List<CoachChatMessage>> = _messages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var activeStreamJob: Job? = null

    fun selectMode(mode: CoachModelMode) {
        _selectedMode.value = mode
    }

    fun dismissError() {
        _errorMessage.value = null
    }

    fun clearConversation() {
        activeStreamJob?.cancel()
        _isGenerating.value = false
        _errorMessage.value = null
        _messages.value = listOf(
            CoachChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = false,
                text = "Fresh chat started! Which BrainBucks puzzle or strategy question would you like to tackle?",
                modeUsed = _selectedMode.value
            )
        )
    }

    fun sendMessage(rawPrompt: String, overrideMode: CoachModelMode? = null) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty() || _isGenerating.value) return

        val modeToUse = overrideMode ?: _selectedMode.value
        if (overrideMode != null) {
            _selectedMode.value = overrideMode
        }

        val historyBeforeTurn = _messages.value
        val userMsg = CoachChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = prompt,
            modeUsed = modeToUse
        )
        val assistantMsgId = UUID.randomUUID().toString()
        val placeholderAssistant = CoachChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            modeUsed = modeToUse,
            isStreaming = true
        )

        _errorMessage.value = null
        _isGenerating.value = true
        _messages.value = historyBeforeTurn + userMsg + placeholderAssistant

        activeStreamJob = viewModelScope.launch {
            try {
                coachService.sendMessageStream(
                    history = historyBeforeTurn,
                    userPrompt = prompt,
                    mode = modeToUse
                ).collect { accumulated ->
                    _messages.update { current ->
                        current.map { msg ->
                            if (msg.id == assistantMsgId) {
                                msg.copy(text = accumulated, isStreaming = true)
                            } else {
                                msg
                            }
                        }
                    }
                }
                _messages.update { current ->
                    current.map { msg ->
                        if (msg.id == assistantMsgId) msg.copy(isStreaming = false) else msg
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini Coach stream failed", e)
                _messages.update { current ->
                    current.filterNot { it.id == assistantMsgId && it.text.isBlank() }
                        .map { msg -> if (msg.id == assistantMsgId) msg.copy(isStreaming = false) else msg }
                }
                _errorMessage.value = e.localizedMessage ?: "Unable to reach Gemini Puzzle Coach."
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun askAboutPuzzle(puzzle: PuzzleSpec, useHighThinking: Boolean) {
        val mode = if (useHighThinking) {
            CoachModelMode.CARBON_HIGH_THINKING
        } else {
            CoachModelMode.HYDROGEN
        }
        val prompt = buildString {
            append("Help me solve BrainBucks Level ${puzzle.levelNumber} (${puzzle.category.label}: ${puzzle.title}). ")
            append("Prompt: \"${puzzle.prompt}\". ")
            append("Give me a clear, step-by-step clue without just Blurting out the final answer first.")
        }
        sendMessage(prompt, overrideMode = mode)
    }

    private companion object {
        const val TAG = "CoachViewModel"
    }
}
