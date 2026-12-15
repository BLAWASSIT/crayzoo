package com.crayzoo.coloring.kids

import android.content.Context
import android.speech.tts.TextToSpeech
import com.crayzoo.coloring.kids.engine.Lang
import java.util.Locale

/** Speaks prompts and words with the phone's own text-to-speech, in the app's language. */
class Voice(context: Context, private val prefs: Prefs, lang: Lang) {
    private var ready = false
    private var pending: String? = null
    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            val loc = if (lang == Lang.FR) Locale.FRENCH else Locale.US
            ready = tts.setLanguage(loc) >= TextToSpeech.LANG_AVAILABLE
            tts.setSpeechRate(0.9f)
            tts.setPitch(1.15f)
            pending?.let { say(it) }
            pending = null
        }
    }

    fun say(text: String) {
        if (!prefs.sound) return
        if (!ready) { pending = text; return }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "cz")
    }

    fun stop() { if (ready) tts.stop() }

    fun release() = tts.shutdown()
}
