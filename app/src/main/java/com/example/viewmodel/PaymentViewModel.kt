package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PaymentDatabase
import com.example.data.PaymentEntity
import com.example.data.PaymentRepository
import com.example.utils.HapticHelper
import com.example.utils.TtsManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

// Theme mode options: "system", "dark", "light"
// Language mode options: "auto", "hi", "en"
class PaymentViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PaymentRepository
    val allPayments: StateFlow<List<PaymentEntity>>

    private val ttsManager = TtsManager(application)
    private val sharedPreferences: SharedPreferences = application.getSharedPreferences("payment_prefs", Context.MODE_PRIVATE)

    // Language Mode: "auto", "hi", "en"
    private val _languageMode = MutableStateFlow(sharedPreferences.getString("app_language_mode", "auto") ?: "auto")
    val languageMode: StateFlow<String> = _languageMode.asStateFlow()

    // Resolved Effective Language: "hi" or "en"
    private val _language = MutableStateFlow(resolveEffectiveLanguage(_languageMode.value))
    val language: StateFlow<String> = _language.asStateFlow()

    // Human readable auto-detected locale string for UI display
    private val _detectedLocaleName = MutableStateFlow(getSystemLocaleDisplayName())
    val detectedLocaleName: StateFlow<String> = _detectedLocaleName.asStateFlow()

    private val _themeMode = MutableStateFlow(sharedPreferences.getString("theme_mode", "system") ?: "system")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _speechRate = MutableStateFlow(sharedPreferences.getFloat("speech_rate", 1.0f))
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _pitch = MutableStateFlow(sharedPreferences.getFloat("pitch", 1.0f))
    val pitch: StateFlow<Float> = _pitch.asStateFlow()

    private val _hapticEnabled = MutableStateFlow(sharedPreferences.getBoolean("haptic_feedback_enabled", true))
    val hapticEnabled: StateFlow<Boolean> = _hapticEnabled.asStateFlow()

    private val _gpayEnabled = MutableStateFlow(sharedPreferences.getBoolean("gpay_enabled", true))
    val gpayEnabled: StateFlow<Boolean> = _gpayEnabled.asStateFlow()

    private val _phonepeEnabled = MutableStateFlow(sharedPreferences.getBoolean("phonepe_enabled", true))
    val phonepeEnabled: StateFlow<Boolean> = _phonepeEnabled.asStateFlow()

    private val _paytmEnabled = MutableStateFlow(sharedPreferences.getBoolean("paytm_enabled", true))
    val paytmEnabled: StateFlow<Boolean> = _paytmEnabled.asStateFlow()

    init {
        val paymentDao = PaymentDatabase.getDatabase(application).paymentDao()
        repository = PaymentRepository(paymentDao)
        allPayments = repository.allPayments.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    private fun resolveEffectiveLanguage(mode: String): String {
        return if (mode == "auto") {
            detectSystemLanguage()
        } else {
            mode
        }
    }

    private fun detectSystemLanguage(): String {
        val locale = getSystemLocale()
        val lang = locale.language.lowercase()
        return if (lang == "hi" || lang.startsWith("hi")) {
            "hi"
        } else if (lang == "en") {
            "en"
        } else {
            // Default fallback for India/general: if country is IN and not explicitly EN, prefer hi, else en
            if (locale.country.equals("IN", ignoreCase = true)) "hi" else "en"
        }
    }

    private fun getSystemLocale(): Locale {
        val context = getApplication<Application>()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.resources.configuration.locales.get(0)
        } else {
            @Suppress("DEPRECATION")
            context.resources.configuration.locale
        } ?: Locale.getDefault()
    }

    private fun getSystemLocaleDisplayName(): String {
        val locale = getSystemLocale()
        val langName = locale.displayLanguage.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
        val country = locale.country
        return if (country.isNotBlank()) "$langName ($country)" else langName
    }

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        sharedPreferences.edit().putString("theme_mode", mode).apply()
    }

    fun toggleTheme() {
        val nextMode = when (_themeMode.value) {
            "dark" -> "light"
            "light" -> "dark"
            else -> "dark"
        }
        setThemeMode(nextMode)
    }

    fun setHapticEnabled(enabled: Boolean) {
        _hapticEnabled.value = enabled
        sharedPreferences.edit().putBoolean("haptic_feedback_enabled", enabled).apply()
        if (enabled) {
            triggerAlertHaptic()
        }
    }

    fun triggerAlertHaptic() {
        if (_hapticEnabled.value) {
            HapticHelper.alertConfirmation(getApplication())
        }
    }

    fun performClickHaptic() {
        if (_hapticEnabled.value) {
            HapticHelper.buttonClick(getApplication())
        }
    }

    fun performSuccessHaptic() {
        if (_hapticEnabled.value) {
            HapticHelper.successFeedback(getApplication())
        }
    }

    fun performWarningHaptic() {
        if (_hapticEnabled.value) {
            HapticHelper.warningFeedback(getApplication())
        }
    }

    fun setLanguageMode(mode: String, announce: Boolean = false) {
        _languageMode.value = mode
        val effective = resolveEffectiveLanguage(mode)
        _language.value = effective
        _detectedLocaleName.value = getSystemLocaleDisplayName()

        sharedPreferences.edit()
            .putString("app_language_mode", mode)
            .putString("app_language", effective)
            .apply()

        if (announce) {
            triggerAlertHaptic()
            ttsManager.speakLanguageConfirmation(effective, _speechRate.value, _pitch.value)
        }
    }

    // Retained for backward compatibility
    fun setLanguage(lang: String, announce: Boolean = false) {
        setLanguageMode(lang, announce)
    }

    fun toggleLanguage() {
        performClickHaptic()
        val nextMode = when (_languageMode.value) {
            "auto" -> "hi"
            "hi" -> "en"
            else -> "auto"
        }
        setLanguageMode(nextMode, announce = true)
    }

    fun setSpeechRate(rate: Float) {
        _speechRate.value = rate
        sharedPreferences.edit().putFloat("speech_rate", rate).apply()
    }

    fun setPitch(p: Float) {
        _pitch.value = p
        sharedPreferences.edit().putFloat("pitch", p).apply()
    }

    fun setGPayEnabled(enabled: Boolean) {
        _gpayEnabled.value = enabled
        sharedPreferences.edit().putBoolean("gpay_enabled", enabled).apply()
        performClickHaptic()
    }

    fun setPhonePeEnabled(enabled: Boolean) {
        _phonepeEnabled.value = enabled
        sharedPreferences.edit().putBoolean("phonepe_enabled", enabled).apply()
        performClickHaptic()
    }

    fun setPaytmEnabled(enabled: Boolean) {
        _paytmEnabled.value = enabled
        sharedPreferences.edit().putBoolean("paytm_enabled", enabled).apply()
        performClickHaptic()
    }

    fun simulatePayment(amount: Double, senderName: String, sourceApp: String) {
        triggerAlertHaptic()
        viewModelScope.launch {
            val payment = PaymentEntity(
                amount = amount,
                senderName = senderName,
                sourceApp = sourceApp,
                timestamp = System.currentTimeMillis(),
                isVerified = true,
                isTest = false
            )
            repository.insert(payment)
            ttsManager.speak(amount, senderName, _language.value, _speechRate.value, _pitch.value)
        }
    }

    fun simulateTestPayment(amount: Double) {
        triggerAlertHaptic()
        viewModelScope.launch {
            val payment = PaymentEntity(
                amount = amount,
                senderName = if (_language.value == "en") "Test User" else "टेस्ट यूज़र",
                sourceApp = "Simulator",
                timestamp = System.currentTimeMillis(),
                isVerified = false,
                isTest = true
            )
            repository.insert(payment)
            ttsManager.speakTestPayment(amount, _language.value)
        }
    }

    fun testSound() {
        triggerAlertHaptic()
        val testSender = if (_language.value == "en") "Rahul Kumar" else "राहुल कुमार"
        ttsManager.speak(500.0, testSender, _language.value, _speechRate.value, _pitch.value)
    }

    fun speakSample(targetLang: String = _language.value) {
        triggerAlertHaptic()
        val testSender = if (targetLang == "en") "Rahul Kumar" else "राहुल कुमार"
        ttsManager.speak(500.0, testSender, targetLang, _speechRate.value, _pitch.value)
    }

    fun deletePayment(id: Long) {
        performWarningHaptic()
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun clearAllHistory() {
        performWarningHaptic()
        viewModelScope.launch {
            repository.deleteAll()
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
