package com.example.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.ArrayDeque
import java.util.Locale

class TtsManager(context: Context, private val onInitListener: ((Boolean) -> Unit)? = null) : TextToSpeech.OnInitListener {
    private data class PendingUtterance(
        val text: String,
        val locale: Locale,
        val speechRate: Float,
        val pitch: Float,
        val queueMode: Int,
        val utteranceId: String
    )

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private val pendingUtterances = ArrayDeque<PendingUtterance>()

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            // Do not discard the first payment alert if it arrives while Android TTS is starting.
            while (pendingUtterances.isNotEmpty()) {
                speakNow(pendingUtterances.removeFirst())
            }
            onInitListener?.invoke(true)
        } else {
            Log.e("TtsManager", "TTS Initialization failed!")
            isInitialized = false
            pendingUtterances.clear()
            onInitListener?.invoke(false)
        }
    }

    private fun enqueueOrSpeak(utterance: PendingUtterance) {
        if (!isInitialized || tts == null) {
            // Keep a short bounded queue so a slow TTS engine cannot grow memory indefinitely.
            if (pendingUtterances.size >= 10) pendingUtterances.removeFirst()
            pendingUtterances.addLast(utterance)
            Log.d("TtsManager", "TTS is starting; queued announcement")
            return
        }
        speakNow(utterance)
    }

    private fun speakNow(utterance: PendingUtterance) {
        val engine = tts ?: return
        val languageResult = engine.setLanguage(utterance.locale)
        if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
            languageResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            Log.w("TtsManager", "Language unavailable: ${utterance.locale}; using default voice")
        }
        engine.setSpeechRate(utterance.speechRate.coerceIn(0.5f, 2.0f))
        engine.setPitch(utterance.pitch.coerceIn(0.5f, 2.0f))
        engine.speak(utterance.text, utterance.queueMode, null, utterance.utteranceId)
    }

    fun speak(amount: Double, sender: String = "", language: String = "hi", speechRate: Float = 1.0f, pitch: Float = 1.0f) {
        val formattedAmount = if (amount % 1.0 == 0.0) amount.toLong().toString() else amount.toString()
        val locale = if (language == "en") Locale.US else Locale("hi", "IN")
        val textToSpeak = if (language == "en") {
            if (sender.isNotBlank()) "Received $formattedAmount rupees from $sender"
            else "Received $formattedAmount rupees"
        } else {
            if (sender.isNotBlank()) "आपको $sender से $formattedAmount रुपये प्राप्त हुए"
            else "आपको $formattedAmount रुपये प्राप्त हुए"
        }

        enqueueOrSpeak(
            PendingUtterance(
                textToSpeak, locale, speechRate, pitch,
                TextToSpeech.QUEUE_ADD, "PaymentAlertID_${System.currentTimeMillis()}"
            )
        )
    }

    fun speakTestPayment(amount: Double, language: String = "hi") {
        val formattedAmount = if (amount % 1.0 == 0.0) amount.toLong().toString() else amount.toString()
        val isEnglish = language == "en"
        val textToSpeak = if (isEnglish) {
            "This is a test payment. Received $formattedAmount rupees."
        } else {
            "यह एक टेस्ट भुगतान है। आपको $formattedAmount रुपये प्राप्त हुए।"
        }
        enqueueOrSpeak(
            PendingUtterance(
                textToSpeak, if (isEnglish) Locale.US else Locale("hi", "IN"),
                1.0f, 1.0f, TextToSpeech.QUEUE_ADD,
                "TestPaymentID_${System.currentTimeMillis()}"
            )
        )
    }

    fun speakLanguageConfirmation(language: String, speechRate: Float = 1.0f, pitch: Float = 1.0f) {
        val isEnglish = language == "en"
        val textToSpeak = if (isEnglish) {
            "Voice announcement language set to English"
        } else {
            "आवाज़ की भाषा अब हिंदी है"
        }
        enqueueOrSpeak(
            PendingUtterance(
                textToSpeak, if (isEnglish) Locale.US else Locale("hi", "IN"),
                speechRate, pitch, TextToSpeech.QUEUE_FLUSH,
                "LangSwitch_${System.currentTimeMillis()}"
            )
        )
    }

    fun testSpeech(language: String = "hi") {
        val testSender = if (language == "en") "Rahul Kumar" else "राहुल"
        speak(500.0, testSender, language)
    }

    fun shutdown() {
        pendingUtterances.clear()
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }
}
