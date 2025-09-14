package ru.herman.project.common.emulator

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.telephony.TelephonyManager
import androidx.core.app.ActivityCompat
import java.lang.reflect.Method
import java.security.MessageDigest

class DeviceInfo(private val context: Context) {

    companion object {
        private const val TAG = "DeviceInfo"
    }

    /**
     * Получает уникальный идентификатор устройства
     * Пытается получить реальный IMEI любыми способами
     */
    fun getIMEI(): String? {
        return try {
            // Пытаемся получить реальный IMEI различными способами
            getRealIMEI() ?: getAlternativeDeviceId()
        } catch (e: Exception) {
            getAlternativeDeviceId()
        }
    }

    /**
     * Получает реальный IMEI, используя различные методы обхода ограничений
     */
    private fun getRealIMEI(): String? {
        // Инициализируем обход ограничений
        HiddenApiBypass.init()

        // Метод 1: Стандартный способ (для старых версий Android)
        getTraditionalIMEI()?.let {
            android.util.Log.d(TAG, "IMEI получен стандартным способом")
            return it
        }

        // Метод 2: Обход через рефлексию (для Android 10+)
        getIMEIViaReflection()?.let {
            android.util.Log.d(TAG, "IMEI получен через рефлексию")
            return it
        }

        // Метод 3: Обход через системные сервисы
        getIMEIViaSystemService()?.let {
            android.util.Log.d(TAG, "IMEI получен через системные сервисы")
            return it
        }

        // Метод 4: Попытка получить через скрытые API
        getIMEIViaHiddenAPI()?.let {
            android.util.Log.d(TAG, "IMEI получен через скрытые API")
            return it
        }

        // Метод 5: Обход через TelephonyManager с привилегированными методами
        getIMEIViaPrivilegedMethods()?.let {
            android.util.Log.d(TAG, "IMEI получен через привилегированные методы")
            return it
        }

        // Метод 6: Попытка через системные свойства
        getIMEIViaSystemProperties()?.let {
            android.util.Log.d(TAG, "IMEI получен через системные свойства")
            return it
        }

        android.util.Log.w(TAG, "Не удалось получить реальный IMEI ни одним из методов")
        return null
    }

    /**
     * Проверяет, является ли текущий идентификатор настоящим IMEI
     */
    fun isRealIMEI(): Boolean {
        return try {
            val currentIMEI = getIMEI()
            if (currentIMEI.isNullOrBlank()) return false

            // Проверяем, удалось ли получить настоящий IMEI любым из методов
            val realIMEI = getRealIMEI()

            // Если getRealIMEI() вернул что-то, значит это настоящий IMEI
            if (!realIMEI.isNullOrBlank()) {
                android.util.Log.d(TAG, "Найден настоящий IMEI: $realIMEI")
                return true
            }

            // Если getRealIMEI() вернул null, значит используется альтернативный ID
            android.util.Log.d(TAG, "Настоящий IMEI недоступен, используется альтернативный ID: $currentIMEI")
            return false
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Ошибка при проверке IMEI: ${e.message}")
            false
        }
    }

    /**
     * Получает традиционный IMEI (для Android < 10)
     */
    private fun getTraditionalIMEI(): String? {
        return try {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_PHONE_STATE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return null
            }

            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> telephonyManager.imei
                else -> {
                    telephonyManager.deviceId
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Получает IMEI через рефлексию (обход ограничений Android 10+)
     */
    private fun getIMEIViaReflection(): String? {
        return try {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

            // Пытаемся получить через getSubscriberInfo
            val getSubscriberInfoMethod = telephonyManager.javaClass.getDeclaredMethod("getSubscriberInfo")
            getSubscriberInfoMethod.isAccessible = true
            val subscriberInfo = getSubscriberInfoMethod.invoke(telephonyManager)

            if (subscriberInfo != null) {
                val getDeviceIdMethod = subscriberInfo.javaClass.getDeclaredMethod("getDeviceId")
                getDeviceIdMethod.isAccessible = true
                val deviceId = getDeviceIdMethod.invoke(subscriberInfo) as? String
                if (!deviceId.isNullOrBlank()) {
                    return deviceId
                }
            }

            null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Получает IMEI через системные сервисы
     */
    private fun getIMEIViaSystemService(): String? {
        return try {
            // Пытаемся получить через ServiceManager
            val serviceManagerClass = Class.forName("android.os.ServiceManager")
            val getServiceMethod = serviceManagerClass.getDeclaredMethod("getService", String::class.java)
            val iphoneSubInfoService = getServiceMethod.invoke(null, "iphonesubinfo")

            if (iphoneSubInfoService != null) {
                val iphoneSubInfoStubClass = Class.forName("com.android.internal.telephony.IPhoneSubInfo\$Stub")
                val asInterfaceMethod = iphoneSubInfoStubClass.getDeclaredMethod("asInterface", android.os.IBinder::class.java)
                val iphoneSubInfo = asInterfaceMethod.invoke(null, iphoneSubInfoService)

                if (iphoneSubInfo != null) {
                    val getDeviceIdMethod = iphoneSubInfo.javaClass.getDeclaredMethod("getDeviceId")
                    val deviceId = getDeviceIdMethod.invoke(iphoneSubInfo) as? String
                    if (!deviceId.isNullOrBlank()) {
                        return deviceId
                    }
                }
            }

            null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Получает IMEI через скрытые API
     */
    private fun getIMEIViaHiddenAPI(): String? {
        return try {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

            // Пытаемся использовать скрытые методы TelephonyManager
            val methods = arrayOf(
                "getImei",
                "getDeviceId",
                "getMeid",
                "getSubscriberId"
            )

            for (methodName in methods) {
                try {
                    val method = telephonyManager.javaClass.getDeclaredMethod(methodName)
                    method.isAccessible = true
                    val result = method.invoke(telephonyManager) as? String
                    if (!result.isNullOrBlank() && isValidIMEI(result)) {
                        return result
                    }
                } catch (e: Exception) {
                    // Пробуем следующий метод
                    continue
                }
            }

            // Пытаемся с параметрами (для dual SIM)
            try {
                val getImeiMethod = telephonyManager.javaClass.getDeclaredMethod("getImei", Int::class.javaPrimitiveType)
                getImeiMethod.isAccessible = true
                val result = getImeiMethod.invoke(telephonyManager, 0) as? String
                if (!result.isNullOrBlank() && isValidIMEI(result)) {
                    return result
                }
            } catch (e: Exception) {
                // Игнорируем
            }

            null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Проверяет, является ли строка валидным IMEI
     */
    private fun isValidIMEI(imei: String?): Boolean {
        if (imei.isNullOrBlank()) return false

        // IMEI должен содержать только цифры и быть длиной 14-16 символов
        val cleanImei = imei.replace(Regex("[^0-9]"), "")
        return cleanImei.length in 14..16 && cleanImei.all { it.isDigit() }
    }

    /**
     * Получает альтернативный уникальный идентификатор устройства
     * Использует Android ID + характеристики устройства
     */
    private fun getAlternativeDeviceId(): String? {
        return try {
            val androidId = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID
            )

            if (androidId != null && androidId != "9774d56d682e549c") { // Избегаем известный тестовый ID
                // Создаем уникальный ID на основе Android ID + характеристик устройства
                val deviceInfo = "${androidId}_${Build.MANUFACTURER}_${Build.MODEL}_${Build.SERIAL}"
                generateHashedId(deviceInfo)
            } else {
                // Fallback: используем характеристики устройства
                val fallbackInfo = "${Build.MANUFACTURER}_${Build.MODEL}_${Build.BOARD}_${Build.HARDWARE}_${Build.SERIAL}"
                generateHashedId(fallbackInfo)
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Генерирует числовой ID из строки (только цифры, как настоящий IMEI)
     */
    private fun generateHashedId(input: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hash = digest.digest(input.toByteArray())

            // Преобразуем хеш в числовую строку длиной 15 символов
            val hashString = hash.joinToString("") { "%02x".format(it) }
            val numericString = StringBuilder()

            // Конвертируем hex символы в цифры
            for (char in hashString) {
                when (char) {
                    'a', 'A' -> numericString.append('1')
                    'b', 'B' -> numericString.append('2')
                    'c', 'C' -> numericString.append('3')
                    'd', 'D' -> numericString.append('4')
                    'e', 'E' -> numericString.append('5')
                    'f', 'F' -> numericString.append('6')
                    else -> numericString.append(char)
                }
                if (numericString.length >= 15) break
            }

            // Дополняем до 15 символов если нужно
            while (numericString.length < 15) {
                numericString.append('0')
            }

            numericString.toString().take(15)
        } catch (e: Exception) {
            // Fallback: генерируем числовой ID из hashCode
            val hashCode = Math.abs(input.hashCode()).toString()
            if (hashCode.length >= 15) {
                hashCode.take(15)
            } else {
                hashCode.padEnd(15, '0')
            }
        }
    }

    /**
     * Получает модель устройства
     */
    fun getDeviceModel(): String {
        return "${Build.MANUFACTURER} ${Build.MODEL}"
    }

    /**
     * Получает информацию о производителе
     */
    fun getManufacturer(): String {
        return Build.MANUFACTURER
    }

    /**
     * Получает название модели
     */
    fun getModel(): String {
        return Build.MODEL
    }

    /**
     * Получает IMEI через привилегированные методы TelephonyManager
     */
    private fun getIMEIViaPrivilegedMethods(): String? {
        return try {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

            // Пытаемся использовать привилегированные методы напрямую
            try {
                val getDeviceIdForSlotMethod = telephonyManager.javaClass.getDeclaredMethod("getDeviceIdForSlot", Int::class.javaPrimitiveType)
                getDeviceIdForSlotMethod.isAccessible = true
                val result = getDeviceIdForSlotMethod.invoke(telephonyManager, 0) as? String
                if (!result.isNullOrBlank() && isValidIMEI(result)) {
                    return result
                }
            } catch (e: Exception) {
                // Игнорируем
            }

            try {
                val getImeiForSlotMethod = telephonyManager.javaClass.getDeclaredMethod("getImeiForSlot", Int::class.javaPrimitiveType)
                getImeiForSlotMethod.isAccessible = true
                val result = getImeiForSlotMethod.invoke(telephonyManager, 0) as? String
                if (!result.isNullOrBlank() && isValidIMEI(result)) {
                    return result
                }
            } catch (e: Exception) {
                // Игнорируем
            }

            try {
                val getDeviceIdWithFeatureMethod = telephonyManager.javaClass.getDeclaredMethod("getDeviceIdWithFeature", String::class.java, String::class.java)
                getDeviceIdWithFeatureMethod.isAccessible = true
                val result = getDeviceIdWithFeatureMethod.invoke(telephonyManager, context.packageName, null) as? String
                if (!result.isNullOrBlank() && isValidIMEI(result)) {
                    return result
                }
            } catch (e: Exception) {
                // Игнорируем
            }

            null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Получает IMEI через системные свойства
     */
    private fun getIMEIViaSystemProperties(): String? {
        return try {
            // Пытаемся получить через SystemProperties
            val systemPropertiesClass = Class.forName("android.os.SystemProperties")
            val getMethod = systemPropertiesClass.getDeclaredMethod("get", String::class.java)

            val properties = arrayOf(
                "ro.gsm.imei",
                "ro.ril.oem.imei",
                "persist.radio.imei",
                "ro.config.deviceid",
                "ril.imei",
                "gsm.imei"
            )

            for (property in properties) {
                try {
                    val result = getMethod.invoke(null, property) as? String
                    if (!result.isNullOrBlank() && isValidIMEI(result)) {
                        return result
                    }
                } catch (e: Exception) {
                    continue
                }
            }

            null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Проверяет базовые признаки эмулятора
     */
    fun isEmulatorByBasicChecks(): Boolean {
        return (Build.FINGERPRINT.startsWith("generic") ||
                Build.FINGERPRINT.startsWith("unknown") ||
                Build.MODEL.contains("google_sdk") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for x86") ||
                Build.MANUFACTURER.contains("Genymotion") ||
                (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")) ||
                "google_sdk" == Build.PRODUCT)
    }
}