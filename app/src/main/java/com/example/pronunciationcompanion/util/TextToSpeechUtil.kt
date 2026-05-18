package com.example.pronunciationcompanion.util

import android.speech.tts.TextToSpeech
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
fun rememberTextToSpeech(): TextToSpeech? {
    val context = LocalContext.current
    var textToSpeech: TextToSpeech? by remember { mutableStateOf(null) }

    DisposableEffect(Unit) {
        var tts: TextToSpeech? = null

        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech = tts
                val result = tts?.setLanguage(Locale.US)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Handle unsupported language
                }
            } else {
                // Handle initialization error
            }
        }

        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    return textToSpeech
}

// Safe extension function to speak text
fun TextToSpeech?.speak(
    text: String,
    queueMode: Int = TextToSpeech.QUEUE_FLUSH,
    params: HashMap<String, String>? = null,
    utteranceId: String? = null
) {
    this?.speak(text, queueMode, params, utteranceId)
}
