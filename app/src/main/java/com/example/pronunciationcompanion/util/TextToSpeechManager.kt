package com.example.pronunciationcompanion.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import java.util.Locale

class TextToSpeechManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            // Set default locale, can be changed later
            setLanguage(Locale.US)
        } else {
            isInitialized = false
            Toast.makeText(context, "TTS Initialization failed", Toast.LENGTH_SHORT).show()
        }
    }

    fun setLanguage(locale: Locale): Boolean {
        if (isInitialized) {
            val result = tts?.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA) {
                Toast.makeText(context, "TTS language data missing for ${locale.displayName}", Toast.LENGTH_LONG).show()
                return false
            } else if (result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(context, "TTS language not supported for ${locale.displayName}", Toast.LENGTH_LONG).show()
                return false
            }
            return true
        }
        return false
    }

    fun speak(text: String, locale: Locale) {
        if (isInitialized) {
            if (setLanguage(locale)) {
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
            }
        } else {
            Toast.makeText(context, "TTS not initialized", Toast.LENGTH_SHORT).show()
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}