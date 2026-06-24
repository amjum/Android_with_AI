package com.androidwithai

import androidx.compose.runtime.Composable

/**
 * GeminiApp is the root composable.
 *
 * It creates one shared ViewModel and passes it down to the chat screen.
 * As the series grows, navigation between multiple screens would go here.
 */
@Composable
fun GeminiApp(
    geminiViewModel: GeminiViewModel = GeminiViewModel()
) {
    ChatScreen(viewModel = geminiViewModel)
}