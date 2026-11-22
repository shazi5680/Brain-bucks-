package com.example.data.ai

import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

enum class CoachModelMode(
    val modelId: String,
    val title: String,
    val badge: String,
    val description: String
) {
    HYDROGEN(
        modelId = "gemini-4-hydrogen",
        title = "Coach Standard",
        badge = "gemini-4-hydrogen",
        description = "Balanced multi-turn guidance & puzzle coaching"
    ),
    CARBON_HIGH_THINKING(
        modelId = "gemini-4-carbon",
        title = "Deep Thinker",
        badge = "gemini-4-carbon • HIGH Thinking",
        description = "Step-by-step deep reasoning for tough logic & math"
    ),
    FLASH_LITE(
        modelId = "gemini-3.1-flash-lite",
        title = "Quick Spark",
        badge = "gemini-3.1-flash-lite",
        description = "Ultra-fast clues & rapid strategy replies"
    )
}

data class CoachChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val modeUsed: CoachModelMode,
    val isStreaming: Boolean = false
)

class PuzzleCoachService {

    private val coachSystemInstruction: Content by lazy {
        content {
            text(
                """
                You are OwlBot, the friendly and encouraging Puzzle Coach inside the BrainBucks Android puzzle game.
                Your role is to help players understand puzzle patterns (Picture, Number, Matching, Memory, Logic, and Shape puzzles),
                share clever mental shortcuts, and guide them through BrainBucks features (100 levels at Rs. 1 PKR each, Daily Rewards, Daily Bonus,
                the free non-cash BB Draw bonus spinner, and Wallet withdrawals).
                When helping with a puzzle, explain the reasoning clearly and concisely. Prefer giving a helpful nudge first unless the player explicitly asks for the full answer.
                Keep responses mobile-friendly, structured, and upbeat.
                """.trimIndent()
            )
        }
    }

    private val hydrogenModel: GenerativeModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = CoachModelMode.HYDROGEN.modelId,
            systemInstruction = coachSystemInstruction
        )
    }

    private val carbonHighThinkingModel: GenerativeModel by lazy {
        // High Thinking configuration using gemini-4-carbon without maxOutputTokens
        val config = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = ThinkingLevel.HIGH
            }
        }
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = CoachModelMode.CARBON_HIGH_THINKING.modelId,
            generationConfig = config,
            systemInstruction = coachSystemInstruction
        )
    }

    private val flashLiteModel: GenerativeModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = CoachModelMode.FLASH_LITE.modelId,
            systemInstruction = coachSystemInstruction
        )
    }

    private fun modelFor(mode: CoachModelMode): GenerativeModel = when (mode) {
        CoachModelMode.HYDROGEN -> hydrogenModel
        CoachModelMode.CARBON_HIGH_THINKING -> carbonHighThinkingModel
        CoachModelMode.FLASH_LITE -> flashLiteModel
    }

    fun sendMessageStream(
        history: List<CoachChatMessage>,
        userPrompt: String,
        mode: CoachModelMode
    ): Flow<String> = flow {
        val modelHistory = history
            .filter { !it.isStreaming && it.text.isNotBlank() }
            .takeLast(14)
            .map { msg ->
                content(role = if (msg.isUser) "user" else "model") {
                    text(msg.text)
                }
            }

        val chat = modelFor(mode).startChat(history = modelHistory)
        val accumulated = StringBuilder()

        try {
            withTimeout(60_000L) {
                chat.sendMessageStream(userPrompt).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        accumulated.append(chunkText)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("Gemini returned an empty response. Please try again.")
            }
        } catch (e: TimeoutCancellationException) {
            throw IllegalStateException("Coach response timed out after 60 seconds. Please retry.", e)
        } catch (e: CancellationException) {
            throw e
        }
    }

    suspend fun generateQuickPuzzleTip(puzzleSummary: String): String {
        return try {
            withTimeout(45_000L) {
                val response = flashLiteModel.generateContent(
                    "Give a concise 1-2 sentence hint (without spoiling the final answer) for this BrainBucks puzzle: $puzzleSummary"
                )
                response.text?.trim()?.takeIf { it.isNotEmpty() }
                    ?: "Look closely at the pattern or relationship between the items!"
            }
        } catch (e: CancellationException) {
            throw e
        }
    }
}
