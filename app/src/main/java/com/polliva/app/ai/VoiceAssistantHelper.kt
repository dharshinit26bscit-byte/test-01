package com.polliva.app.ai

import android.content.Context
import android.speech.tts.TextToSpeech
import com.polliva.app.model.AppLanguage
import com.polliva.app.model.Poll
import java.util.Locale
import kotlin.math.roundToInt

class VoiceAssistantHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isReady = (status == TextToSpeech.SUCCESS)
        }
    }

    fun speakPoll(poll: Poll, language: AppLanguage) {
        if (!isReady) return
        val locale = Locale(language.code)
        tts?.language = locale

        val leading = poll.leadingOption
        val leadingPct = leading?.let { (poll.percentageFor(it) * 100).roundToInt() } ?: 0
        val optionsText = poll.options.mapIndexed { idx, opt ->
            "Option ${idx + 1}: ${opt.text}"
        }.joinToString(". ")

        val summary = buildString {
            append(poll.question)
            append(". ")
            append(optionsText)
            if (poll.totalVotes > 0 && leading != null) {
                append(". Currently leading with $leadingPct percent is ${leading.text}.")
            }
        }
        tts?.speak(summary, TextToSpeech.QUEUE_FLUSH, null, "poll_${poll.id}")
    }

    fun speakText(text: String, language: AppLanguage) {
        if (!isReady) return
        tts?.language = Locale(language.code)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "msg_${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
