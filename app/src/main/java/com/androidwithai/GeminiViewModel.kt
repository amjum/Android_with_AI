package com.androidwithai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ─────────────────────────────────────────────────
 *  GeminiViewModel
 * ─────────────────────────────────────────────────
 *
 *  This ViewModel does three things:
 *  1. Holds the chat message history (UI state)
 *  2. Sends user messages to the Gemini API
 *  3. Streams the AI response back token by token
 *
 *  KEY CONCEPTS for beginners:
 *  ┌─────────────────────────────────────────────┐
 *  │ ViewModel  → survives screen rotations      │
 *  │ StateFlow  → stream of UI state             │
 *  │ viewModelScope → coroutine tied to ViewModel│
 *  │ generateContentStream → streaming AI reply  │
 *  └─────────────────────────────────────────────┘
 *
 *  📖 Full walkthrough: AI + Android from Zero — Post #3
 *  🔑 Get your API key: https://aistudio.google.com
 */
class GeminiViewModel : ViewModel() {

    // ──────────────────────────────────────────────
    // 1. SET UP GEMINI
    // ──────────────────────────────────────────────

    /**
     * GenerativeModel is your connection to the Gemini API.
     *
     * modelName options:
     *   "gemini-1.5-flash" → fast, free tier friendly ✅ (use this to start)
     *   "gemini-1.5-pro"   → smarter, better reasoning (paid tier)
     *
     * generationConfig lets you tune the AI's behaviour:
     *   temperature → 0.0 = precise/factual, 1.0 = creative/varied
     */
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY,
        generationConfig = generationConfig {
            temperature = 0.7f
            maxOutputTokens = 1024
        },
        systemInstruction = content {
            text(
                """
                You are a friendly AI assistant helping Android developers learn about AI.
                Keep your answers clear, practical, and beginner-friendly.
                When relevant, mention Kotlin code examples.
                Be encouraging — many users are learning AI for the first time.
                """.trimIndent()
            )
        }
    )

    /**
     * Chat keeps the full conversation history.
     * This is what makes Gemini remember what was said earlier.
     */
    private val chat = generativeModel.startChat()

    // ──────────────────────────────────────────────
    // 2. UI STATE
    // ──────────────────────────────────────────────

    /**
     * _messages is private (only this ViewModel can change it).
     * messages is public (the UI reads it as a StateFlow).
     *
     * This is the standard Kotlin pattern for safe state exposure.
     */
    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                text = "👋 Hi! I'm your AI learning assistant.\n\n" +
                        "Ask me anything about AI + Android development — " +
                        "I'm here to help you learn!\n\n" +
                        "Try asking:\n" +
                        "• \"What is a large language model?\"\n" +
                        "• \"How does ML Kit work?\"\n" +
                        "• \"Explain Kotlin Coroutines simply\"",
                isUser = false
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // ──────────────────────────────────────────────
    // 3. SEND A MESSAGE
    // ──────────────────────────────────────────────

    /**
     * sendMessage() is called when the user taps Send.
     *
     * Flow of events:
     * 1. Add user's message to the chat list
     * 2. Add a "loading" placeholder for the AI response
     * 3. Call Gemini API (streaming)
     * 4. Update the placeholder with each new token as it arrives
     * 5. Handle any errors gracefully
     */
    fun sendMessage(userInput: String) {
        if (userInput.isBlank()) return

        // Step 1 — Show user's message immediately
        _messages.update { current ->
            current + ChatMessage(text = userInput, isUser = true)
        }

        _isLoading.value = true

        viewModelScope.launch {
            // Step 2 — Add a loading placeholder for the AI
            _messages.update { current ->
                current + ChatMessage(
                    text = "",
                    isUser = false,
                    isLoading = true
                )
            }

            try {
                // Step 3 — Call Gemini API with streaming
                // generateContentStream() returns a Flow<GenerateContentResponse>
                // Each emission is a new chunk of the response as it's generated
                var streamedText = ""

                chat.sendMessageStream(userInput).collect { chunk ->
                    // Step 4 — Append each new token to the response
                    streamedText += chunk.text.orEmpty()

                    // Replace the loading placeholder with the growing response
                    _messages.update { current ->
                        current.dropLast(1) + ChatMessage(
                            text = streamedText,
                            isUser = false,
                            isLoading = false
                        )
                    }
                }

            } catch (e: Exception) {
                // Step 5 — Replace placeholder with a friendly error message
                _messages.update { current ->
                    current.dropLast(1) + ChatMessage(
                        text = "⚠️ Something went wrong: ${e.localizedMessage}\n\n" +
                                "Check that your API key is set correctly in local.properties.",
                        isUser = false,
                        isError = true
                    )
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ──────────────────────────────────────────────
    // 4. CLEAR CHAT
    // ──────────────────────────────────────────────

    fun clearChat() {
        _messages.value = listOf(
            ChatMessage(
                text = "Chat cleared! Ask me anything about AI + Android. 🚀",
                isUser = false
            )
        )
    }
}