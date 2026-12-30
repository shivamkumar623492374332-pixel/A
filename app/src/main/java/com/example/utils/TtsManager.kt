package com.example.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class TtsManager(context: Context, private val onInitListener: ((Boolean) -> Unit)? = null) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var isInitialized = false

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("hi", "IN"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w("TtsManager", "Hindi language not supported, fallback to US English")
                tts?.setLanguage(Locale.US)
            }
            isInitialized = true
            onInitListener?.invoke(true)
        } else {
            Log.e("TtsManager", "TTS Initialization failed!")
            isInitialized = false
            onInitListener?.invoke(false)
        }
    }

    fun speak(amount: Double, sender: String = "", language: String = "hi", speechRate: Float = 1.0f, pitch: Float = 1.0f) {
        if (!isInitialized || tts == null) {
            Log.w("TtsManager", "TTS not initialized yet")
            return
        }

        tts?.setSpeechRate(speechRate)
        tts?.setPitch(pitch)

        val formattedAmount = if (amount % 1.0 == 0.0) amount.toInt().toString() else amount.toString()

        val textToSpeak = when (language) {
            "en" -> {
                tts?.setLanguage(Locale.US)
                if (sender.isNotBlank()) {
                    "Received $formattedAmount rupees from $sender"
                } else {
                    "Received $formattedAmount rupees"
                }
            }
            else -> {
                tts?.setLanguage(Locale("hi", "IN"))
                if (sender.isNotBlank()) {
                    "आपको $sender से $formattedAmount रुपये प्राप्त हुए"
                } else {
                    "आपको $formattedAmount रुपये प्राप्त हुए"
                }
            }
        }

        tts?.speak(textToSpeak, TextToSpeech.QUEUE_ADD, null, "PaymentAlertID_${System.currentTimeMillis()}")
    }

    fun speakTestPayment(amount: Double, language: String = "hi") {
        if (!isInitialized || tts == null) return
        val formattedAmount = if (amount % 1.0 == 0.0) amount.toInt().toString() else amount.toString()
        val textToSpeak = when (language) {
            "en" -> "This is a test payment. Received $formattedAmount rupees."
            else -> "यह एक टेस्ट भुगतान है। आपको $formattedAmount रुपये प्राप्त हुए।"
        }
        tts?.setLanguage(if (language == "en") Locale.US else Locale("hi", "IN"))
        tts?.speak(textToSpeak, TextToSpeech.QUEUE_ADD, null, "TestPaymentID_${System.currentTimeMillis()}")
    }

    fun speakLanguageConfirmation(language: String, speechRate: Float = 1.0f, pitch: Float = 1.0f) {
        if (!isInitialized || tts == null) return
        tts?.setSpeechRate(speechRate)
        tts?.setPitch(pitch)
        val (textToSpeak, locale) = if (language == "en") {
            "Voice announcement language set to English" to Locale.US
        } else {
            "आवाज़ की भाषा अब हिंदी है" to Locale("hi", "IN")
        }
        tts?.setLanguage(locale)
        tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "LangSwitch_${System.currentTimeMillis()}")
    }

    fun testSpeech(language: String = "hi") {
        val testSender = if (language == "en") "Rahul Kumar" else "राहुल"
        speak(500.0, testSender, language)
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }
}
