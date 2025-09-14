package ru.herman.project.common.emulator

import retrofit2.http.*

/**
 * API интерфейс для проверки IMEI через imei.info
 */
interface IMEIInfoAPI {

    @GET("api/check/{imei}")
    suspend fun checkIMEI(
        @Path("imei") imei: String
    ): IMEIInfoResponse
}

/**
 * API интерфейс для проверки IMEI через imeicheck.com
 */
interface IMEICheckAPI {

    @GET("check")
    suspend fun checkIMEI(
        @Query("imei") imei: String,
        @Query("format") format: String = "json"
    ): IMEICheckResponse
}

/**
 * Модель ответа от imei.info
 */
data class IMEIInfoResponse(
    val success: Boolean,
    val data: IMEIInfoData?
)

data class IMEIInfoData(
    val imei: String,
    val valid: Boolean,
    val brand: String?,
    val model: String?,
    val device: String?,
    val type: String?
)

/**
 * Модель ответа от imeicheck.com
 */
data class IMEICheckResponse(
    val success: Boolean,
    val valid: Boolean,
    val data: IMEICheckData?
)

data class IMEICheckData(
    val imei: String,
    val brand: String?,
    val model: String?,
    val device: String?,
    val type: String?,
    val country: String?
)

/**
 * Альтернативный API для проверки через imeipro.info
 */
interface IMEIProAPI {

    @GET("api/imei")
    suspend fun checkIMEI(
        @Query("imei") imei: String,
        @Query("token") token: String = "free"
    ): IMEIProResponse
}

data class IMEIProResponse(
    val status: String,
    val result: IMEIProData?
)

data class IMEIProData(
    val imei: String,
    val valid: Boolean,
    val brand: String?,
    val model: String?,
    val device_name: String?
)