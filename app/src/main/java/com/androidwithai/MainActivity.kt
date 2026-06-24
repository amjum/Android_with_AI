package com.androidwithai

import android.R.attr.content
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import com.androidwithai.ui.theme.GeminiStarterTheme

/**
 * AI + Android from Zero — Post #1 Companion Code
 *
 * This is the entry point of the app.
 * We keep it clean and simple — just set up the theme and launch the UI.
 *
 * 📖 Full explanation: [Your Substack Link Here]
 * 🔑 Get your free Gemini API key: https://aistudio.google.com
 */
class MainActivity : ComponentActivity() {

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            enableEdgeToEdge()
            setContent {
                GeminiStarterTheme {
                    GeminiApp()
                }
            }
        }
}