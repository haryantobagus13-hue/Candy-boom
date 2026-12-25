package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import com.example.model.AppLanguage
import java.util.Locale

/**
 * On-device cheerful combo announcer using Android TextToSpeech (offline, zero API keys).
 */
class CandyNarrator(context: Context) {

    @Volatile private var ready = false
    @Volatile var enabled: Boolean = true
    private var lastSpokenAt = 0L

    private val tts: TextToSpeech? = try {
        TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
        }
    } catch (_: Exception) {
        null
    }

    fun speakCombo(phrase: String, language: AppLanguage) {
        if (!enabled || !ready || phrase.isBlank()) return
        val now = System.currentTimeMillis()
        if (now - lastSpokenAt < 900L) return
        lastSpokenAt = now
        try {
            val engine = tts ?: return
            val locale = if (language == AppLanguage.INDONESIAN) Locale.forLanguageTag("id-ID") else Locale.US
            val res = engine.setLanguage(locale)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.language = Locale.US
            }
            engine.setPitch(1.32f)
            engine.setSpeechRate(1.16f)
            val clean = phrase.replace("!", "").trim()
            engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "candy_combo_$now")
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
    }
}
