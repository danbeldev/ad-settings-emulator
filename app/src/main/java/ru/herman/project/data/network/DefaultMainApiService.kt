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
    override suspend fun getAllPromoCodes(token: String): Response<List<PromoCodesDto>> =
        Response.success(emptyList())

    override suspend fun createPromoCode(reward: Double, code: String, count: Int, token: String): Response<Unit?> =
        Response.success(null)

    override suspend fun updateIsActivePromoCode(id: Int, value: Boolean, token: String): Response<Unit?> =
        Response.success(null)

    override suspend fun usePromoCode(code: String, token: String): Response<Double?> =
        Response.success(0.0)

    override suspend fun getCountIsOnline(token: String): Response<Long> =
        Response.success(0L)

    override suspend fun updateStatus(isOnline: Boolean, token: String): Response<Boolean> =
        Response.success(true)

    override suspend fun watchAd(
        type: WatchAdType,
        adClickedDate: String?,
        returnedToDate: String?,
        changedCountApp: Boolean,
        countApp: Int,
        key: String,
        token: String
    ): Response<Double> = Response.success(0.0)

    override suspend fun generationBalanceUpdateKey(
        advertisingId: String,
        token: String
    ): Response<String> = Response.success("")

    override suspend fun incrementAdCaptchaCount(token: String): Response<Int> =
        Response.success(0)

    override suspend fun decrementAdCaptchaCount(token: String): Response<Int> =
        Response.success(0)

    override suspend fun authenticate(deviceId: String, refCode: String?): Response<JwtResponseDto> =
        Response.success(JwtResponseDto(0, "", ""))

    override suspend fun getAllPayments(offset: Int?, limit: Int?, token: String): Response<List<PaymentShortEntityDto>> =
        Response.success(emptyList())

    override suspend fun getAllPaymentsAdmin(
        status: PaymentStatus,
        userId: Int?,
        offset: Int?,
        limit: Int?,
        token: String
    ): Response<List<PaymentEntityDto>> {
        return Response.success(emptyList())
    }

    override suspend fun createPayment(params: CreatePaymentParams, token: String): Response<Void> =
        Response.success(null)

    override suspend fun getUserInfo(token: String): Response<UserEntityDto> =
        Response.success(
            UserEntityDto(
                id = 0,
                deviceId = "mock-device-id",
                balance = 0.0,
                referralEarnings = 0.0,
                adCaptchaCount = 0,
                countReferral = 0,
                dailyAdViewCount = 0,
                dailyAdLimit = 0,
                lastAdCountResetDay = 0,
                referralCode = "mock-ref-code",
                isReferred = false,
                paymentsIsEmpty = true,
                macroDroidBlocked = false,
                vpnBlocked = false,
                username = null,
                blockedUntil = null,
                isBlocked = false,
                isEmulatorBlocked = false
            )
        )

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
                withdrawalLimits = emptyList()
            )
        )

    override suspend fun userEnableIsBot(token: String): Response<Unit?> =
        Response.success(null)

    override suspend fun resetAdCaptchaCount(token: String): Response<Unit?> =
        Response.success(null)

    override suspend fun getAllUsers(offset: Int?, limit: Int?, search: String?, token: String): Response<List<UserAdminEntityDto>> =
        Response.success(emptyList())

    override suspend fun updateDailyAdLimit(
        limit: Long?,
        userId: Int,
        token: String
    ): Response<Unit?> = Response.success(null)

    override suspend fun updateUserIsAdmin(isAdmin: Boolean, userId: Int, token: String): Response<Unit?> =
        Response.success(null)

    override suspend fun updatePaymentStatus(id: Int, status: PaymentStatus, message: String?, token: String): Response<Unit?> =
        Response.success(null)

    override suspend fun getAdminSettings(token: String): Response<SettingDetailsAdminDto> =
        Response.success(SettingDetailsAdminDto())

    override suspend fun updateAdminSettings(adChanceUpdate: Boolean, body: SettingDetailsAdminDto, token: String): Response<Unit?> =
        Response.success(null)

    override suspend fun updateIsMacroDroidBlocked(value: Boolean, userId: Int, token: String): Response<Unit> =
        Response.success(Unit)

    override suspend fun updateIsVpnBlocked(value: Boolean, userId: Int, token: String): Response<Unit> =
        Response.success(Unit)

    override suspend fun updateIsEmulatorBlocked(
        value: Boolean,
        userId: Int,
        token: String
    ): Response<Unit> = Response.success(Unit)

    override suspend fun getUserRating(token: String): Response<List<RatingUserDto>> =
        Response.success(emptyList())

    override suspend fun updateUsername(username: String, token: String): Response<Unit?> =
        Response.success(null)

    override suspend fun referralReport(referralCode: String, startDate: String?, endDate: String?, token: String): Response<ReferralReport> =
        Response.success(ReferralReport(0,0,0.0))

    override suspend fun userBlocked(token: String): Response<Unit?> =
        Response.success(null)

    override suspend fun getAllCountries(token: String): Response<List<BlockedCountryEntity>> {
        return Response.success(emptyList())
    }

    override suspend fun updateBlockedIp(
        id: String,
        value: Boolean,
        token: String
    ): Response<Unit?> {
        TODO("Not yet implemented")
    }
}
