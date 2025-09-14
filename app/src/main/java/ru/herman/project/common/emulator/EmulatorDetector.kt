package ru.herman.project.common.emulator

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Детектор эмуляторов с онлайн проверкой IMEI
 */
class EmulatorDetector(private val context: Context) {

    companion object {
        private const val TAG = "EmulatorDetector"
    }

    private val deviceInfo = DeviceInfo(context)
    private val improvedDetector = ImprovedEmulatorDetector(context)
    private val onlineIMEIService = OnlineIMEIService()

    /**
     * Выполняет полную проверку на эмулятор с онлайн верификацией
     */
    suspend fun checkForEmulator(): EmulatorCheckResult = withContext(Dispatchers.IO) {
        Log.d(TAG, "Начинаем полную проверку эмулятора")

        val deviceModel = deviceInfo.getDeviceModel()
        val imei = deviceInfo.getIMEI()

        // 1. Сначала локальная проверка
        val localResult = improvedDetector.checkForEmulator()
        if (localResult.isEmulator) {
            Log.d(TAG, "Эмулятор обнаружен локально: ${localResult.reason}")
            return@withContext EmulatorCheckResult(
                isEmulator = true,
                reason = "Локальная проверка: ${localResult.reason}",
                deviceModel = deviceModel,
                imei = imei,
                onlineVerification = null
            )
        }

        // 2. Онлайн проверка IMEI (только для настоящих IMEI)
        var onlineVerification: OnlineVerificationResult? = null
        if (!imei.isNullOrBlank() && deviceInfo.isRealIMEI()) {
            try {
                Log.d(TAG, "Выполняем онлайн проверку IMEI: $imei")
                val onlineResult = onlineIMEIService.checkIMEI(imei)
                Log.d(TAG, "Результат онлайн проверки: success=${onlineResult.success}, isValid=${onlineResult.isValid}, source=${onlineResult.source}")

                val modelMatch = if (onlineResult.success && onlineResult.model != null) {
                    onlineIMEIService.compareDeviceModels(deviceModel, onlineResult.model)
                } else {
                    true // Если нет данных о модели, считаем совпадением
                }

                onlineVerification = OnlineVerificationResult(
                    success = onlineResult.success,
                    imeiValid = onlineResult.isValid,
                    modelMatch = modelMatch,
                    detectedBrand = onlineResult.brand,
                    detectedModel = onlineResult.model,
                    source = onlineResult.source
                )

                // Проверяем результаты онлайн верификации
                if (onlineResult.success) {
                    when {
                        !onlineResult.isValid -> {
                            Log.w(TAG, "IMEI $imei признан недействительным онлайн сервисами: ${onlineResult.source}")
                            return@withContext EmulatorCheckResult(
                                isEmulator = true,
                                reason = "Недействительный IMEI (${onlineResult.source})",
                                deviceModel = deviceModel,
                                imei = imei,
                                onlineVerification = onlineVerification
                            )
                        }
                        !modelMatch -> {
                            Log.w(TAG, "Модель устройства не соответствует IMEI: $deviceModel vs ${onlineResult.model}")
                            return@withContext EmulatorCheckResult(
                                isEmulator = true,
                                reason = "Несоответствие модели устройства (ожидалось: ${onlineResult.model}, получено: $deviceModel)",
                                deviceModel = deviceModel,
                                imei = imei,
                                onlineVerification = onlineVerification
                            )
                        }
                        else -> {
                            Log.i(TAG, "IMEI $imei успешно прошел онлайн валидацию через: ${onlineResult.source}")
                        }
                    }
                } else {
                    Log.w(TAG, "Онлайн сервисы недоступны для проверки IMEI")
                }

            } catch (e: Exception) {
                Log.e(TAG, "Ошибка при онлайн проверке IMEI: ${e.message}")
                onlineVerification = OnlineVerificationResult(
                    success = false,
                    imeiValid = false,
                    modelMatch = false,
                    detectedBrand = null,
                    detectedModel = null,
                    source = "error: ${e.message}"
                )
            }
        } else if (imei.isNullOrBlank()) {
            Log.w(TAG, "IMEI недоступен для онлайн проверки")
            onlineVerification = OnlineVerificationResult(
                success = false,
                imeiValid = false,
                modelMatch = true, // Не считаем это признаком эмулятора
                detectedBrand = null,
                detectedModel = null,
                source = "IMEI недоступен"
            )
        } else {
            Log.i(TAG, "Используется альтернативный идентификатор, онлайн проверка пропущена")
            onlineVerification = OnlineVerificationResult(
                success = false,
                imeiValid = false,
                modelMatch = true, // Не считаем это признаком эмулятора
                detectedBrand = null,
                detectedModel = null,
                source = "Альтернативный идентификатор"
            )
        }

        // 3. Финальное решение
        Log.d(TAG, "Устройство прошло все проверки")
        return@withContext EmulatorCheckResult(
            isEmulator = false,
            reason = "Все проверки пройдены успешно",
            deviceModel = deviceModel,
            imei = imei,
            onlineVerification = onlineVerification
        )
    }

    /**
     * Быстрая локальная проверка без онлайн верификации
     */
    suspend fun quickLocalCheck(): EmulatorCheckResult = withContext(Dispatchers.IO) {
        val localResult = improvedDetector.checkForEmulator()
        val deviceModel = deviceInfo.getDeviceModel()
        val imei = deviceInfo.getIMEI()

        return@withContext EmulatorCheckResult(
            isEmulator = localResult.isEmulator,
            reason = if (localResult.isEmulator) "Локальная проверка: ${localResult.reason}" else "Локальная проверка пройдена",
            deviceModel = deviceModel,
            imei = imei,
            onlineVerification = null
        )
    }
}