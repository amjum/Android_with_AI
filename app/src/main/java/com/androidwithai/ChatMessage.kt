package com.androidwithai

/**
 * Represents a single message in the chat conversation.
 *
 * [text]   — The message content
 * [isUser] — true = sent by the user, false = sent by Gemini AI
 * [isLoading] — true = AI is still thinking (shows a typing indicator)
 * [isError]   — true = something went wrong (shows error styling)
 *
 * 📖 Learn more: AI + Android from Zero — Post #1
 */
data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val isLoading: Boolean = false,
    val isError: Boolean = false
)