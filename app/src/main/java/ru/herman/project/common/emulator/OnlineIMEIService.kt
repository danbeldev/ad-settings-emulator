package ru.herman.project.common.emulator

import android.util.Log
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Результат онлайн проверки IMEI
 */
data class OnlineIMEIResult(
    val success: Boolean,
    val isValid: Boolean,
    val brand: String?,
    val model: String?,
    val source: String
)

/**
 * Сервис для онлайн проверки IMEI через различные API
 */
class OnlineIMEIService {

    companion object {
        private const val TAG = "OnlineIMEIService"
        private const val TIMEOUT_MS = 10000L // 10 секунд
    }

    private val imeiInfoApi: IMEIInfoAPI
    private val imeiCheckApi: IMEICheckAPI
    private val imeiProApi: IMEIProAPI

    init {
        // Инициализация API клиентов
        val retrofitImeiInfo = Retrofit.Builder()
            .baseUrl("https://www.imei.info/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        imeiInfoApi = retrofitImeiInfo.create(IMEIInfoAPI::class.java)

        val retrofitImeiCheck = Retrofit.Builder()
            .baseUrl("https://imeicheck.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        imeiCheckApi = retrofitImeiCheck.create(IMEICheckAPI::class.java)

        val retrofitImeiPro = Retrofit.Builder()
            .baseUrl("https://imeipro.info/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        imeiProApi = retrofitImeiPro.create(IMEIProAPI::class.java)
    }

    /**
     * Проверяет IMEI через несколько онлайн сервисов
     */
    suspend fun checkIMEI(imei: String): OnlineIMEIResult {
        Log.d(TAG, "=== НАЧАЛО ПРОВЕРКИ IMEI: $imei ===")
        return coroutineScope {
            try {
                // Запускаем проверки параллельно
                Log.d(TAG, "Запускаем параллельные проверки...")
                val imeiInfoDeferred = async { checkWithIMEIInfo(imei) }
                val imeiCheckDeferred = async { checkWithIMEICheck(imei) }
                val imeiProDeferred = async { checkWithIMEIPro(imei) }

                // Ждем результаты с таймаутом
                Log.d(TAG, "Ожидаем результаты с таймаутом ${TIMEOUT_MS}ms...")
                val imeiInfoResult = withTimeoutOrNull(TIMEOUT_MS) { imeiInfoDeferred.await() }
                val imeiCheckResult = withTimeoutOrNull(TIMEOUT_MS) { imeiCheckDeferred.await() }
                val imeiProResult = withTimeoutOrNull(TIMEOUT_MS) { imeiProDeferred.await() }

                Log.d(TAG, "Получены результаты:")
                Log.d(TAG, "  imeiInfo: ${imeiInfoResult != null}")
                Log.d(TAG, "  imeiCheck: ${imeiCheckResult != null}")
                Log.d(TAG, "  imeiPro: ${imeiProResult != null}")

                // Анализируем результаты
                Log.d(TAG, "Анализируем результаты...")
                val result = analyzeResultsSimple(
                    imeiInfoResult,
                    imeiCheckResult,
                    imeiProResult
                )

                Log.d(TAG, "=== КОНЕЦ ПРОВЕРКИ IMEI ===")
                return@coroutineScope result

            } catch (e: Exception) {
                Log.e(TAG, "Критическая ошибка при онлайн проверке IMEI: ${e.message}", e)
                return@coroutineScope OnlineIMEIResult(
                    success = false,
                    isValid = false,
                    brand = null,
                    model = null,
                    source = "Критическая ошибка: ${e.message}"
                )
            }
        }
    }

    /**
     * Проверяет IMEI через несколько онлайн сервисов
     */
    suspend fun checkIMEI(imei: String, deviceModel: String): OnlineIMEIResult {
        return coroutineScope {
            try {
                // Запускаем проверки параллельно
                val imeiInfoDeferred = async { checkWithIMEIInfo(imei) }
                val imeiCheckDeferred = async { checkWithIMEICheck(imei) }
                val imeiProDeferred = async { checkWithIMEIPro(imei) }

                // Ждем результаты с таймаутом
                val imeiInfoResult = withTimeoutOrNull(TIMEOUT_MS) { imeiInfoDeferred.await() }
                val imeiCheckResult = withTimeoutOrNull(TIMEOUT_MS) { imeiCheckDeferred.await() }
                val imeiProResult = withTimeoutOrNull(TIMEOUT_MS) { imeiProDeferred.await() }

                // Анализируем результаты
                return@coroutineScope analyzeResults(
                    imeiInfoResult,
                    imeiCheckResult,
                    imeiProResult,
                    deviceModel
                )

            } catch (e: Exception) {
                Log.e(TAG, "Ошибка при онлайн проверке IMEI", e)
                return@coroutineScope OnlineIMEIResult(
                    success = false,
                    isValid = false,
                    brand = null,
                    model = null,
                    source = "Ошибка проверки: ${e.message}"
                )
            }
        }
    }

    /**
     * Проверка через imei.info
     */
    private suspend fun checkWithIMEIInfo(imei: String): IMEIInfoResponse? {
        return try {
            Log.d(TAG, "Запрос к imei.info для IMEI: $imei")
            val result = imeiInfoApi.checkIMEI(imei)
            Log.d(TAG, "Ответ от imei.info: $result")
            result
        } catch (e: Exception) {
            Log.w(TAG, "Ошибка при проверке через imei.info: ${e.message}", e)
            null
        }
    }

    /**
     * Проверка через imeicheck.com
     */
    private suspend fun checkWithIMEICheck(imei: String): IMEICheckResponse? {
        return try {
            Log.d(TAG, "Запрос к imeicheck.com для IMEI: $imei")
            val result = imeiCheckApi.checkIMEI(imei)
            Log.d(TAG, "Ответ от imeicheck.com: $result")
            result
        } catch (e: Exception) {
            Log.w(TAG, "Ошибка при проверке через imeicheck.com: ${e.message}", e)
            null
        }
    }

    /**
     * Проверка через imeipro.info
     */
    private suspend fun checkWithIMEIPro(imei: String): IMEIProResponse? {
        return try {
            Log.d(TAG, "Запрос к imeipro.info для IMEI: $imei")
            val result = imeiProApi.checkIMEI(imei)
            Log.d(TAG, "Ответ от imeipro.info: $result")
            result
        } catch (e: Exception) {
            Log.w(TAG, "Ошибка при проверке через imeipro.info: ${e.message}", e)
            null
        }
    }

    /**
     * Анализирует результаты от всех сервисов (упрощенная версия)
     */
    private fun analyzeResultsSimple(
        imeiInfo: IMEIInfoResponse?,
        imeiCheck: IMEICheckResponse?,
        imeiPro: IMEIProResponse?
    ): OnlineIMEIResult {

        Log.d(TAG, "=== НАЧАЛО АНАЛИЗА РЕЗУЛЬТАТОВ ===")
        Log.d(TAG, "imeiInfo: $imeiInfo")
        Log.d(TAG, "imeiCheck: $imeiCheck")
        Log.d(TAG, "imeiPro: $imeiPro")

        val sources = mutableListOf<String>()
        var brand: String? = null
        var model: String? = null
        var validResponses = 0
        var invalidResponses = 0
        var success = false

        // Анализ результата от imei.info
        imeiInfo?.let { response ->
            Log.d(TAG, "Анализ imei.info: success=${response.success}")
            sources.add("imei.info")
            success = true
            if (response.success) {
                validResponses++
                Log.d(TAG, "imei.info: ВАЛИДНЫЙ ответ, validResponses=$validResponses")
                response.data?.let { data ->
                    brand = data.brand
                    model = data.model
                    Log.d(TAG, "imei.info данные: brand=${data.brand}, model=${data.model}")
                }
            } else {
                invalidResponses++
                Log.d(TAG, "imei.info: НЕВАЛИДНЫЙ ответ, invalidResponses=$invalidResponses")
            }
        } ?: Log.d(TAG, "imei.info: НЕТ ОТВЕТА")

        // Анализ результата от imeicheck.com
        imeiCheck?.let { response ->
            Log.d(TAG, "Анализ imeicheck.com: valid=${response.valid}")
            sources.add("imeicheck.com")
            success = true
            if (response.valid) {
                validResponses++
                Log.d(TAG, "imeicheck.com: ВАЛИДНЫЙ ответ, validResponses=$validResponses")
                response.data?.let { data ->
                    if (brand == null) brand = data.brand
                    if (model == null) model = data.model
                    Log.d(TAG, "imeicheck.com данные: brand=${data.brand}, model=${data.model}")
                }
            } else {
                invalidResponses++
                Log.d(TAG, "imeicheck.com: НЕВАЛИДНЫЙ ответ, invalidResponses=$invalidResponses")
            }
        } ?: Log.d(TAG, "imeicheck.com: НЕТ ОТВЕТА")

        // Анализ результата от imeipro.info
        imeiPro?.let { response ->
            Log.d(TAG, "Анализ imeipro.info: status=${response.status}")
            sources.add("imeipro.info")
            success = true
            if (response.status == "success") {
                validResponses++
                Log.d(TAG, "imeipro.info: ВАЛИДНЫЙ ответ, validResponses=$validResponses")
                response.result?.let { result ->
                    if (brand == null) brand = result.brand
                    if (model == null) model = result.model
                    Log.d(TAG, "imeipro.info данные: brand=${result.brand}, model=${result.model}")
                }
            } else {
                invalidResponses++
                Log.d(TAG, "imeipro.info: НЕВАЛИДНЫЙ ответ, invalidResponses=$invalidResponses")
            }
        } ?: Log.d(TAG, "imeipro.info: НЕТ ОТВЕТА")

        Log.d(TAG, "ИТОГО: validResponses=$validResponses, invalidResponses=$invalidResponses, success=$success")

        // Логика валидации: считаем валидным если:
        // 1. Хотя бы один сервис подтвердил валидность
        // 2. Или если все сервисы недоступны (нет ответов)
        val isValid = if (validResponses + invalidResponses == 0) {
            Log.d(TAG, "ВСЕ СЕРВИСЫ НЕДОСТУПНЫ - считаем валидным")
            true // Все сервисы недоступны - считаем валидным
        } else {
            val result = validResponses > 0
            Log.d(TAG, "ЕСТЬ ОТВЕТЫ СЕРВИСОВ - валидность: $result (validResponses > 0)")
            result // Хотя бы один сервис подтвердил
        }

        val finalResult = OnlineIMEIResult(
            success = success,
            isValid = isValid,
            brand = brand,
            model = model,
            source = sources.joinToString(", ")
        )

        Log.d(TAG, "=== ФИНАЛЬНЫЙ РЕЗУЛЬТАТ ===")
        Log.d(TAG, "success: ${finalResult.success}")
        Log.d(TAG, "isValid: ${finalResult.isValid}")
        Log.d(TAG, "brand: ${finalResult.brand}")
        Log.d(TAG, "model: ${finalResult.model}")
        Log.d(TAG, "source: ${finalResult.source}")
        Log.d(TAG, "=== КОНЕЦ АНАЛИЗА ===")

        return finalResult
    }

    /**
     * Анализирует результаты от всех сервисов
     */
    private fun analyzeResults(
        imeiInfo: IMEIInfoResponse?,
        imeiCheck: IMEICheckResponse?,
        imeiPro: IMEIProResponse?,
        deviceModel: String
    ): OnlineIMEIResult {

        val details = mutableListOf<String>()
        val sources = mutableListOf<String>()
        var expectedModel: String? = null
        var isValid = true

        // Анализ результата от imei.info
        imeiInfo?.let { response ->
            sources.add("imei.info")
            if (response.success) {
                response.data?.let { data ->
                    expectedModel = data.model
                    details.add("imei.info: ${data.brand ?: "Unknown"} ${data.model ?: "Unknown"}")

                    // Проверяем соответствие модели
                    data.model?.let { model ->
                        if (!compareDeviceModels(deviceModel, model)) {
                            isValid = false
                            details.add("Несоответствие модели: ожидается '$model', получено '$deviceModel'")
                        }
                    }
                }
            } else {
                details.add("imei.info: IMEI не найден или недействителен")
                isValid = false
            }
        }

        // Анализ результата от imeicheck.com
        imeiCheck?.let { response ->
            sources.add("imeicheck.com")
            if (response.valid) {
                response.data?.let { data ->
                    if (expectedModel == null) expectedModel = data.model
                    details.add("imeicheck.com: ${data.brand ?: "Unknown"} ${data.model ?: "Unknown"}")

                    data.model?.let { model ->
                        if (!compareDeviceModels(deviceModel, model)) {
                            isValid = false
                            details.add("Несоответствие модели: ожидается '$model', получено '$deviceModel'")
                        }
                    }
                }
            } else {
                details.add("imeicheck.com: IMEI недействителен")
                isValid = false
            }
        }

        // Анализ результата от imeipro.info
        imeiPro?.let { response ->
            sources.add("imeipro.info")
            if (response.status == "success") {
                response.result?.let { result ->
                    if (expectedModel == null) expectedModel = result.model
                    details.add("imeipro.info: ${result.brand ?: "Unknown"} ${result.model ?: "Unknown"}")

                    result.model?.let { model ->
                        if (!compareDeviceModels(deviceModel, model)) {
                            isValid = false
                            details.add("Несоответствие модели: ожидается '$model', получено '$deviceModel'")
                        }
                    }
                }
            } else {
                details.add("imeipro.info: IMEI недействителен")
                isValid = false
            }
        }

        // Если ни один сервис не ответил
        if (sources.isEmpty()) {
            details.add("Все онлайн сервисы недоступны")
            isValid = true // В случае недоступности сервисов считаем валидным
        }

        return OnlineIMEIResult(
            success = sources.isNotEmpty(),
            isValid = isValid,
            brand = null, // Для совместимости
            model = expectedModel,
            source = sources.joinToString(", ")
        )
    }

    /**
     * Сравнивает модели устройств с учетом возможных вариаций
     */
    fun compareDeviceModels(actual: String, expected: String): Boolean {
        if (actual.equals(expected, ignoreCase = true)) return true

        // Нормализуем строки для сравнения
        val normalizedActual = actual.lowercase().replace(Regex("[\\s-_]"), "")
        val normalizedExpected = expected.lowercase().replace(Regex("[\\s-_]"), "")

        if (normalizedActual == normalizedExpected) return true

        // Проверяем частичное совпадение (similarity > 80%)
        val similarity = calculateSimilarity(normalizedActual, normalizedExpected)
        return similarity > 0.8
    }

    /**
     * Вычисляет схожесть строк используя расстояние Левенштейна
     */
    private fun calculateSimilarity(s1: String, s2: String): Double {
        val longer = if (s1.length > s2.length) s1 else s2
        val shorter = if (s1.length > s2.length) s2 else s1

        if (longer.isEmpty()) return 1.0

        val editDistance = levenshteinDistance(longer, shorter)
        return (longer.length - editDistance).toDouble() / longer.length
    }

    /**
     * Вычисляет расстояние Левенштейна между двумя строками
     */
    private fun levenshteinDistance(s1: String, s2: String): Int {
        val dp = Array(s1.length + 1) { IntArray(s2.length + 1) }

        for (i in 0..s1.length) dp[i][0] = i
        for (j in 0..s2.length) dp[0][j] = j

        for (i in 1..s1.length) {
            for (j in 1..s2.length) {
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,      // deletion
                    dp[i][j - 1] + 1,      // insertion
                    dp[i - 1][j - 1] + cost // substitution
                )
            }
        }

        return dp[s1.length][s2.length]
    }


}