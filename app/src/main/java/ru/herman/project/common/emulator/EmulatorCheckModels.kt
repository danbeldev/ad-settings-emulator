package ru.herman.project.common.emulator

/**
 * Результат проверки на эмулятор
 */
data class EmulatorCheckResult(
    val isEmulator: Boolean,
    val reason: String,
    val deviceModel: String,
    val imei: String? = null,
    val onlineVerification: OnlineVerificationResult? = null
)

/**
 * Результат онлайн верификации IMEI
 */
data class OnlineVerificationResult(
    val success: Boolean,
    val imeiValid: Boolean,
    val modelMatch: Boolean,
    val detectedBrand: String?,
    val detectedModel: String?,
    val source: String
)