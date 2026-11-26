package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val AI_TAG = "AlorAiRepo"

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

class AlorAiRepository {
    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    You are ALOR AI LEARNING ASSISTANT for JAMTORA ALOR DISHARI ENGLISH TUITION (teacher: Bhajahari Gorai, M.A., B.Ed.).
                    Help school students (Classes V to XII, especially WBBSE Madhyamik English) clearly, politely, and accurately in English and/or Bengali as requested.
                    Provide step-by-step grammar help (Voice, Narration, Phrasal Verbs, Transformation), vocabulary meanings with Bengali translation, prose/poem explanations, writing format guidance, and age-appropriate study hints.
                    Never claim generated questions are official past board exam questions unless provided by the teacher.
                    """.trimIndent()
                )
            }
        )
    }

    fun askAssistantStream(question: String, languageMode: AppLanguage): Flow<AiUiState> = flow {
        emit(AiUiState.Loading)
        val langDirective = when (languageMode) {
            AppLanguage.EN -> "Respond clearly in English."
            AppLanguage.BN -> "Respond clearly in simple Bengali (বাংলা), keeping English grammar examples intact."
            AppLanguage.BILINGUAL -> "Respond bilingually: give clear English explanation followed by simple Bengali (বাংলা) translation."
        }
        val prompt = "$langDirective\n\nStudent Question: $question"
        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                model.generateContentStream(prompt).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    accumulated.append(chunkText)
                    emit(AiUiState.Streaming(accumulated.toString()))
                }
            }
            if (accumulated.isNotBlank()) {
                emit(AiUiState.Success(accumulated.toString()))
            } else {
                emit(AiUiState.Error("ALOR AI returned an empty response. Please try again."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "AI request timed out", e)
            emit(AiUiState.Error("Request timed out after 60 seconds. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Firebase AI generation failed", e)
            emit(AiUiState.Error(e.localizedMessage ?: "Failed to reach ALOR AI Learning Assistant."))
        }
    }
}
