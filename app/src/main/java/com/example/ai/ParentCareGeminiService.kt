package com.example.ai

import android.util.Log
import com.example.model.AiModelTier
import com.example.model.GroundingSource
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AudioTranscriptionConfig
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.liveAudioConversationConfig
import com.google.firebase.ai.type.liveGenerationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "ParentCareGemini"

data class AiStreamUpdate(
  val partialText: String,
  val modelTier: AiModelTier,
  val sources: List<GroundingSource> = emptyList(),
  val isComplete: Boolean = false
)

@OptIn(PublicPreviewAPI::class)
class ParentCareGeminiService {

  private val systemPrompt = """
    You are the dedicated AI Family Care Coordinator for ParentCare Hub.
    Your role is to assist families in coordinating care for their parents and loved ones.
    You help organize tasks, schedule doctor appointments, monitor daily check-ins, and summarize family care activity based on the user's real data provided in context.
    Tone: Warm, empathetic, respectful, reassuring, organized, and concise.
    Always format summaries clearly with bullet points. Include a brief reminder that your responses are for care organization and not a medical diagnosis whenever health topics arise.
  """.trimIndent()

  // Deep Reasoning chat tier: gemini-4-carbon
  private val deepReasoningModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = AiModelTier.DEEP_REASONING.modelId,
      systemInstruction = content { text(systemPrompt) }
    )
  }

  // Complex Interactive chat tier: gemini-4-argon
  private val complexInteractiveModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = AiModelTier.COMPLEX_INTERACTIVE.modelId,
      systemInstruction = content { text(systemPrompt) }
    )
  }

  // General chat tier: gemini-4-hydrogen
  private val generalModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = AiModelTier.GENERAL.modelId,
      systemInstruction = content { text(systemPrompt) }
    )
  }

  // Fast chat tier: gemini-3.1-flash-lite
  private val fastModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = AiModelTier.FAST.modelId,
      systemInstruction = content { text(systemPrompt) }
    )
  }

  // Google Search Grounding model: gemini-4-hydrogen + Tool.googleSearch()
  private val searchGroundedModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = AiModelTier.SEARCH_GROUNDED.modelId,
      tools = listOf(Tool.googleSearch()),
      systemInstruction = content { text(systemPrompt) }
    )
  }

  // Audio Transcription model: gemini-3.5-transcribe
  private val transcribeModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.5-transcribe"
    )
  }

  // Shared multi-turn chat history preserved across routed tiers
  private val conversationHistory = mutableListOf<Content>()

  @Volatile
  private var activeLiveSession: LiveSession? = null

  fun resetSession() {
    synchronized(conversationHistory) {
      conversationHistory.clear()
    }
  }

  fun resolveModelTier(prompt: String, requestedTier: AiModelTier): AiModelTier {
    if (requestedTier != AiModelTier.AUTO) return requestedTier
    val lower = prompt.lowercase()

    val searchKeywords = listOf(
      "latest", "current", "recent", "search", "web", "google", "cdc", "medicare",
      "pharmacy", "hours", "price", "recall", "guideline", "news", "2025", "2026"
    )
    if (searchKeywords.any { it in lower }) {
      return AiModelTier.SEARCH_GROUNDED
    }

    val deepKeywords = listOf(
      "care plan", "emergency", "diagnos", "medication", "insurance", "legal",
      "power of attorney", "strategy", "analyze", "compare", "long-term", "budget"
    )
    if (deepKeywords.any { it in lower } || prompt.length > 140) {
      return AiModelTier.DEEP_REASONING
    }

    val interactiveKeywords = listOf(
      "schedule", "checklist", "coordinate", "appointment", "plan", "delegate",
      "prepare", "step by step", "questions for doctor"
    )
    if (interactiveKeywords.any { it in lower }) {
      return AiModelTier.COMPLEX_INTERACTIVE
    }

    if (prompt.length < 25) {
      return AiModelTier.FAST
    }

    return AiModelTier.GENERAL
  }

  private fun modelForTier(tier: AiModelTier): GenerativeModel = when (tier) {
    AiModelTier.DEEP_REASONING -> deepReasoningModel
    AiModelTier.COMPLEX_INTERACTIVE -> complexInteractiveModel
    AiModelTier.SEARCH_GROUNDED -> searchGroundedModel
    AiModelTier.GENERAL -> generalModel
    AiModelTier.FAST -> fastModel
    AiModelTier.AUTO -> generalModel
  }

  /**
   * Streams multi-turn chat responses (including optional Google Search grounding metadata)
   * while preserving conversation history across tiers.
   */
  fun sendMessageStream(
    prompt: String,
    requestedTier: AiModelTier = AiModelTier.AUTO,
    familyContext: String = ""
  ): Flow<AiStreamUpdate> = flow {
    val tier = resolveModelTier(prompt, requestedTier)
    val model = modelForTier(tier)

    val historySnapshot = synchronized(conversationHistory) {
      conversationHistory.toList()
    }
    val chat = model.startChat(history = historySnapshot)

    val enrichedPrompt = buildString {
      if (familyContext.isNotBlank()) {
        appendLine("Current Family Context:")
        appendLine(familyContext)
        appendLine()
      }
      if (tier == AiModelTier.SEARCH_GROUNDED) {
        appendLine("Use Google Search grounding for up-to-date information and cite reliable sources when relevant.")
      }
      append("User Question: ")
      append(prompt)
    }

    val accumulatedText = StringBuilder()
    val collectedSources = linkedMapOf<String, GroundingSource>()

    try {
      withTimeout(60_000L) {
        chat.sendMessageStream(enrichedPrompt).collect { chunk ->
          val delta = chunk.text
          if (!delta.isNullOrEmpty()) {
            accumulatedText.append(delta)
          }

          val metadata = chunk.candidates.firstOrNull()?.groundingMetadata
          metadata?.groundingChunks?.forEach { gChunk ->
            val web = gChunk.web
            val uri = web?.uri
            if (!uri.isNullOrBlank()) {
              val title = web.title?.takeIf { it.isNotBlank() }
                ?: web.domain?.takeIf { it.isNotBlank() }
                ?: "Source"
              val domain = web.domain.orEmpty()
              collectedSources[uri] = GroundingSource(
                title = title,
                uri = uri,
                domain = domain
              )
            }
          }

          emit(
            AiStreamUpdate(
              partialText = accumulatedText.toString(),
              modelTier = tier,
              sources = collectedSources.values.toList(),
              isComplete = false
            )
          )
        }
      }

      val finalText = accumulatedText.toString().ifBlank {
        "I didn't receive a response. Please try asking your question again."
      }

      synchronized(conversationHistory) {
        conversationHistory.add(content(role = "user") { text(prompt) })
        conversationHistory.add(content(role = "model") { text(finalText) })
      }

      emit(
        AiStreamUpdate(
          partialText = finalText,
          modelTier = tier,
          sources = collectedSources.values.toList(),
          isComplete = true
        )
      )
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "Gemini request timed out", e)
      throw IllegalStateException("The AI assistant timed out after 60 seconds. Please check your connection and try again.")
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Gemini chat failed (${tier.modelId}): ${e.message}", e)
      throw IllegalStateException(
        "Unable to reach ${tier.modelId} (${e.localizedMessage ?: "connection error"}). Please try again."
      )
    }
  }

  /**
   * Transcribes recorded microphone audio using `gemini-3.5-transcribe`.
   */
  suspend fun transcribeAudio(audioBytes: ByteArray, mimeType: String = "audio/wav"): Result<String> {
    if (audioBytes.isEmpty()) {
      return Result.failure(IllegalArgumentException("No audio recorded to transcribe."))
    }

    return try {
      val transcript = withTimeout(60_000L) {
        val requestContent = content {
          inlineData(audioBytes, mimeType)
          text("Transcribe this spoken audio accurately into clean plain text. Return only the transcription.")
        }
        val response = transcribeModel.generateContent(requestContent)
        response.text?.trim().orEmpty()
      }

      if (transcript.isBlank()) {
        Result.failure(IllegalStateException("Could not detect clear speech in the recording. Please try again."))
      } else {
        Result.success(transcript)
      }
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "Audio transcription timed out", e)
      Result.failure(IllegalStateException("Audio transcription timed out. Please try a shorter recording."))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Audio transcription failed: ${e.message}", e)
      Result.failure(
        IllegalStateException("Transcription failed: ${e.localizedMessage ?: "connection error"}")
      )
    }
  }

  /**
   * Starts a bidirectional real-time voice conversation using Gemini Live API (`gemini-3.8-live`).
   * Caller must ensure Manifest.permission.RECORD_AUDIO has been granted before invoking.
   */
  suspend fun startVoiceSession(
    familyContext: String,
    onTranscript: (userSpeech: String?, assistantSpeech: String?) -> Unit,
    onGoAway: (String) -> Unit
  ): Result<Unit> {
    stopVoiceSession()

    return try {
      val contextualInstruction = buildString {
        appendLine(systemPrompt)
        appendLine("Keep spoken replies warm, conversational, and concise for voice listening.")
        if (familyContext.isNotBlank()) {
          appendLine()
          appendLine("Current Family Care Context:")
          appendLine(familyContext)
        }
      }

      val liveModel = Firebase.ai.liveModel(
        modelName = "gemini-3.8-live",
        generationConfig = liveGenerationConfig {
          responseModality = ResponseModality.AUDIO
          inputAudioTranscription = AudioTranscriptionConfig()
          outputAudioTranscription = AudioTranscriptionConfig()
        },
        systemInstruction = content { text(contextualInstruction) }
      )

      val session = withTimeout(20_000L) {
        liveModel.connect()
      }
      activeLiveSession = session

      session.startAudioConversation(
        liveAudioConversationConfig {
          enableInterruptions = true
          transcriptHandler = { inputTranscript, outputTranscript ->
            onTranscript(inputTranscript?.text, outputTranscript?.text)
          }
          goAwayHandler = {
            onGoAway("Live voice session closed by server.")
          }
        }
      )

      Result.success(Unit)
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "Live voice connection timed out", e)
      stopVoiceSession()
      Result.failure(IllegalStateException("Timed out connecting to Gemini Live voice chat."))
    } catch (e: CancellationException) {
      stopVoiceSession()
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Live voice session failed: ${e.message}", e)
      stopVoiceSession()
      Result.failure(
        IllegalStateException("Unable to start live voice session: ${e.localizedMessage ?: "connection error"}")
      )
    }
  }

  suspend fun stopVoiceSession() {
    val session = activeLiveSession
    activeLiveSession = null
    if (session != null) {
      runCatching { session.stopAudioConversation() }
      runCatching { session.close() }
    }
  }

  fun isVoiceSessionActive(): Boolean {
    val session = activeLiveSession ?: return false
    return !session.isClosed() && session.isAudioConversationActive()
  }
}
