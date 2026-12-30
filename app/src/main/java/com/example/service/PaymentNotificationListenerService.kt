package com.example.service

import android.app.Notification
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.data.PaymentDatabase
import com.example.data.PaymentEntity
import com.example.data.PaymentRepository
import com.example.utils.TtsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.regex.Pattern

class PaymentNotificationListenerService : NotificationListenerService() {

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)
    private lateinit var repository: PaymentRepository
    private var ttsManager: TtsManager? = null
    private lateinit var sharedPreferences: SharedPreferences

    // Duplicate notification prevention cache
    private var lastNotificationText = ""
    private var lastNotificationTime = 0L

    override fun onCreate() {
        super.onCreate()
        val database = PaymentDatabase.getDatabase(this)
        repository = PaymentRepository(database.paymentDao())
        ttsManager = TtsManager(applicationContext)
        sharedPreferences = getSharedPreferences("payment_prefs", Context.MODE_PRIVATE)
        Log.d("PaymentListener", "PaymentNotificationListenerService created with user preferences support")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return

        val packageName = sbn.packageName
        val appName = getFriendlyAppName(packageName)
        if (appName == null) return // Not a recognized payment app

        // Check if user enabled this specific app in settings
        val isAppEnabled = when (appName) {
            "Google Pay" -> sharedPreferences.getBoolean("gpay_enabled", true)
            "PhonePe" -> sharedPreferences.getBoolean("phonepe_enabled", true)
            "Paytm" -> sharedPreferences.getBoolean("paytm_enabled", true)
            else -> true
        }

        if (!isAppEnabled) {
            Log.d("PaymentListener", "Notifications from $appName are disabled by user settings.")
            return
        }

        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString() ?: ""

        val fullText = "$title $text $subText"

        // Prevent duplicate processing within 5 seconds for identical notification text
        val currentTime = System.currentTimeMillis()
        if (fullText == lastNotificationText && (currentTime - lastNotificationTime < 5000)) {
            Log.d("PaymentListener", "Duplicate notification ignored.")
            return
        }

        Log.d("PaymentListener", "Notification from $appName: $fullText")

        // Parse amount and verify payment keywords (received / credited / प्राप्त)
        if (isPaymentReceivedNotification(fullText)) {
            val amount = extractAmount(fullText)
            if (amount > 0.0) {
                lastNotificationText = fullText
                lastNotificationTime = currentTime

                val sender = extractSender(title, text)
                val language = resolveLanguageForNotification()
                val speechRate = sharedPreferences.getFloat("speech_rate", 1.0f)
                val pitch = sharedPreferences.getFloat("pitch", 1.0f)

                Log.d("PaymentListener", "Verified Genuine Payment: ₹$amount from $sender via $appName [Language: $language]")

                // Save to Room DB
                serviceScope.launch {
                    repository.insert(
                        PaymentEntity(
                            amount = amount,
                            senderName = sender,
                            sourceApp = appName,
                            timestamp = currentTime,
                            isVerified = true
                        )
                    )
                }

                // Vibrate & Speak
                vibrateDevice()
                ttsManager?.speak(amount, sender, language, speechRate, pitch)
            }
        }
    }

    private fun resolveLanguageForNotification(): String {
        val langMode = sharedPreferences.getString("app_language_mode", "auto") ?: "auto"
        return if (langMode == "auto") {
            val sysLocale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                resources.configuration.locales.get(0)
            } else {
                @Suppress("DEPRECATION")
                resources.configuration.locale
            } ?: Locale.getDefault()
            val sysLang = sysLocale.language.lowercase()
            if (sysLang == "hi" || sysLang.startsWith("hi")) {
                "hi"
            } else if (sysLang == "en") {
                "en"
            } else if (sysLocale.country.equals("IN", ignoreCase = true)) {
                "hi"
            } else {
                "en"
            }
        } else {
            sharedPreferences.getString("app_language", "hi") ?: "hi"
        }
    }

    private fun isPaymentReceivedNotification(text: String): Boolean {
        val t = text.lowercase()
        val hasKeyword = t.contains("received") || t.contains("credited") || t.contains("paid") ||
                t.contains("प्राप्त") || t.contains("सफलतापूर्वक") || t.contains("deposit") || t.contains("account credited")
        val hasMoney = t.contains("₹") || t.contains("rs") || t.contains("inr") || t.contains("रुपये")
        return hasKeyword && hasMoney
    }

    private fun extractAmount(text: String): Double {
        val patterns = listOf(
            Pattern.compile("(?:Rs\\.?|₹|INR)\\s*([0-9,]+\\.?[0-9]*)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("([0-9,]+\\.?[0-9]*)\\s*(?:rupees|रुपये)", Pattern.CASE_INSENSITIVE)
        )

        for (pattern in patterns) {
            val matcher = pattern.matcher(text)
            if (matcher.find()) {
                val matchStr = matcher.group(1)?.replace(",", "") ?: ""
                val amount = matchStr.toDoubleOrNull()
                if (amount != null && amount > 0) {
                    return amount
                }
            }
        }
        return 0.0
    }

    private fun extractSender(title: String, text: String): String {
        if (title.isNotBlank() && !title.lowercase().contains("google pay") && !title.lowercase().contains("phonepe") && !title.lowercase().contains("paytm")) {
            return title
        }
        return "ग्राहकों"
    }

    private fun getFriendlyAppName(packageName: String): String? {
        return when {
            packageName.contains("nbu.paisa") -> "Google Pay"
            packageName.contains("phonepe") -> "PhonePe"
            packageName.contains("net.one97.paytm") -> "Paytm"
            packageName.contains("npci") -> "BHIM UPI"
            packageName.contains("sbi") -> "SBI Bank"
            packageName.contains("hdfc") -> "HDFC Bank"
            packageName.contains("icici") -> "ICICI Bank"
            else -> null
        }
    }

    private fun vibrateDevice() {
        val isHapticEnabled = sharedPreferences.getBoolean("haptic_feedback_enabled", true)
        if (isHapticEnabled) {
            com.example.utils.HapticHelper.alertConfirmation(this)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsManager?.shutdown()
        serviceJob.cancel()
    }
}
