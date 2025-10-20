package ru.herman.project.data.network

import retrofit2.Response
import ru.herman.project.data.network.main.AppInfoEntityDto
import ru.herman.project.data.network.main.AppSettingEntityDto
import ru.herman.project.data.network.main.BlockedCountryEntity
import ru.herman.project.data.network.main.CreatePaymentParams
import ru.herman.project.data.network.main.JwtResponseDto
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.PaymentEntityDto
import ru.herman.project.data.network.main.PaymentShortEntityDto
import ru.herman.project.data.network.main.PaymentStatus
import ru.herman.project.data.network.main.PromoCodesDto
import ru.herman.project.data.network.main.RatingUserDto
import ru.herman.project.data.network.main.ReferralReport
import ru.herman.project.data.network.main.SettingDetailsAdminDto
import ru.herman.project.data.network.main.UserAdminEntityDto
import ru.herman.project.data.network.main.UserEntityDto
import ru.herman.project.data.network.main.WatchAdType

class DefaultMainApiService : MainApiService {

    override suspend fun authenticate(deviceId: String, refCode: String?): Response<JwtResponseDto> =
        Response.success(JwtResponseDto(0, "", ""))

    override suspend fun createPayment(
        balance: Double,
        tokenEM: String,
        params: CreatePaymentParams,
        token: String
    ): Response<Void> {
        return Response.success(null)
    }

    override suspend fun getAppSettings(): Response<AppSettingEntityDto> =
        Response.success(
            AppSettingEntityDto(
                supportUrl = "https://example.com/support",
                referralPercent = 10,
                isCaptchaEnabled = true,
                isIpBlockingEnabled = false,
                adViewDaysCount = 7,
                hintDelayMs = 1000L,
                banDurationMs = 86400000L,
                virtualCurrencyRate = 1.0,
                timerMs = 5000L,
                paymentText = "Default payment text",
                paymentPayeerText = "Default Payeer text",
                paymentTetherText = "Default Tether text",
                appInfo = AppInfoEntityDto(
                    version = 10,
                    downloadUrl = "",
                    applicationId = "",
                    telegramChannel = ""
                ),
                withdrawalLimits = emptyList(),
                adChances = emptyList()
            )
        )
}
