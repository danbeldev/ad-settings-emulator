package ru.herman.project.common.emulator

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Улучшенный детектор эмулятора с локальными проверками
 */
class ImprovedEmulatorDetector(private val context: Context) {

    private val deviceInfo = DeviceInfo(context)

    /**
     * Основная функция проверки на эмулятор
     */
    suspend fun checkForEmulator(): EmulatorCheckResult {
        return withContext(Dispatchers.IO) {
            try {
                // 1. Расширенная проверка на эмулятор
                val emulatorChecks = performExtendedEmulatorChecks()
                if (emulatorChecks.isEmulator) {
                    return@withContext emulatorChecks
                }

                // 2. Проверка IMEI
                val imei = deviceInfo.getIMEI()
                if (imei.isNullOrEmpty()) {
                    return@withContext EmulatorCheckResult(
                        isEmulator = true,
                        reason = "Не удалось получить IMEI устройства (характерно для эмуляторов)",
                        deviceModel = deviceInfo.getDeviceModel()
                    )
                }

                // 3. Проверка валидности IMEI (только для настоящих IMEI)
                if (deviceInfo.isRealIMEI()) {
                    // Это настоящий IMEI - применяем строгую проверку
                    if (!isValidIMEI(imei)) {
                        return@withContext EmulatorCheckResult(
                            isEmulator = true,
                            reason = "Настоящий IMEI не прошел проверку валидности: $imei",
                            deviceModel = deviceInfo.getDeviceModel(),
                            imei = imei
                        )
                    }

                    // 4. Проверка на известные эмуляторы по IMEI
                    if (isKnownEmulatorIMEI(imei)) {
                        return@withContext EmulatorCheckResult(
                            isEmulator = true,
                            reason = "IMEI соответствует известному эмулятору: $imei",
                            deviceModel = deviceInfo.getDeviceModel(),
                            imei = imei
                        )
                    }
                } else {
                    // Это альтернативный ID - проверяем только на известные эмуляторы
                    Log.d("ImprovedEmulatorDetector", "Используется альтернативный ID: $imei")

                    if (isKnownEmulatorIMEI(imei)) {
                        return@withContext EmulatorCheckResult(
                            isEmulator = true,
                            reason = "Альтернативный ID соответствует известному эмулятору: $imei",
                            deviceModel = deviceInfo.getDeviceModel(),
                            imei = imei
                        )
                    }
                }

                // Если все проверки пройдены
                return@withContext EmulatorCheckResult(
                    isEmulator = false,
                    reason = "Устройство прошло все проверки безопасности",
                    deviceModel = deviceInfo.getDeviceModel(),
                    imei = imei
                )

            } catch (e: Exception) {
                Log.e("ImprovedEmulatorDetector", "Ошибка при проверке эмулятора", e)
                return@withContext EmulatorCheckResult(
                    isEmulator = true,
                    reason = "Ошибка при проверке безопасности: ${e.message}",
                    deviceModel = deviceInfo.getDeviceModel()
                )
            }
        }
    }

    /**
     * Расширенная проверка на эмулятор
     */
    private fun performExtendedEmulatorChecks(): EmulatorCheckResult {
        val deviceModel = deviceInfo.getDeviceModel()

        // Проверка базовых признаков
        if (deviceInfo.isEmulatorByBasicChecks()) {
            return EmulatorCheckResult(
                isEmulator = true,
                reason = "Обнаружены базовые признаки эмулятора в системных свойствах",
                deviceModel = deviceModel
            )
        }

        // Дополнительные проверки
        val suspiciousProperties = mutableListOf<String>()

        // Проверка на Genymotion
        if (android.os.Build.MANUFACTURER.contains("Genymotion") ||
            android.os.Build.PRODUCT.contains("vbox86p")) {
            suspiciousProperties.add("Genymotion")
        }

        // Проверка на BlueStacks
        if (android.os.Build.MANUFACTURER.contains("BlueStacks") ||
            android.os.Build.MODEL.contains("BlueStacks")) {
            suspiciousProperties.add("BlueStacks")
        }

        // Проверка на Andy
        if (android.os.Build.MANUFACTURER.contains("Andy") ||
            android.os.Build.MODEL.contains("Andy")) {
            suspiciousProperties.add("Andy")
        }

        // Проверка на NOX
        if (android.os.Build.MANUFACTURER.contains("Nox") ||
            android.os.Build.MODEL.contains("Nox")) {
            suspiciousProperties.add("NOX")
        }

        // Проверка архитектуры x86 (подозрительно для реальных устройств)
        val abi = android.os.Build.SUPPORTED_ABIS[0]
        if (abi.contains("x86")) {
            suspiciousProperties.add("x86 архитектура")
        }

        if (suspiciousProperties.isNotEmpty()) {
            return EmulatorCheckResult(
                isEmulator = true,
                reason = "Обнаружены признаки эмулятора: ${suspiciousProperties.joinToString(", ")}",
                deviceModel = deviceModel
            )
        }

        return EmulatorCheckResult(
            isEmulator = false,
            reason = "Базовые проверки пройдены",
            deviceModel = deviceModel
        )
    }

    /**
     * Проверка валидности IMEI по алгоритму Luhn
     */
    private fun isValidIMEI(imei: String): Boolean {
        if (imei.length != 15) return false

        try {
            var sum = 0
            var alternate = false

            for (i in imei.length - 1 downTo 0) {
                var digit = imei[i].toString().toInt()

                if (alternate) {
                    digit *= 2
                    if (digit > 9) {
                        digit = digit / 10 + digit % 10
                    }
                }

                sum += digit
                alternate = !alternate
            }

            return sum % 10 == 0
        } catch (e: Exception) {
            return false
        }
    }

    /**
     * Проверка на известные IMEI эмуляторов
     */
    private fun isKnownEmulatorIMEI(imei: String): Boolean {
        val knownEmulatorIMEIs = setOf(
            "000000000000000", // Общий эмулятор
            "004999010640000", // Android SDK
            "012345678901234", // Тестовый IMEI
            "123456789012345", // Тестовый IMEI
            "111111111111111", // Тестовый IMEI
            "999999999999999"  // Тестовый IMEI
        )

        return knownEmulatorIMEIs.contains(imei) ||
                imei.all { it == '0' } ||
                imei.all { it == '1' } ||
                imei.all { it == '9' }
    }
}