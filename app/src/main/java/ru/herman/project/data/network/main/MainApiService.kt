package ru.herman.project.data.network.main

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import retrofit2.Response
import retrofit2.http.*
import ru.herman.project.R
import ru.herman.project.ui.screens.greenMoney.Field

interface MainApiService {

//    @GET("/ad-settings-api/promo-code")
//    suspend fun getAllPromoCodes(
//        @Header("Authorization") token: String
//    ): Response<List<PromoCodesDto>>

//    @POST("/ad-settings-api/promo-code")
//    suspend fun createPromoCode(
//        @Query("reward") reward: Double,
//        @Query("code") code: String,
//        @Query("count") count: Int,
//        @Header("Authorization") token: String
//    ): Response<Unit?>

//    @PATCH("/ad-settings-api/promo-code/{id}/is-activate")
//    suspend fun updateIsActivePromoCode(
//        @Path("id") id: Int,
//        @Query("value") value: Boolean,
//        @Header("Authorization") token: String
//    ): Response<Unit?>

//    @POST("/ad-settings-api/promo-code/use")
//    suspend fun usePromoCode(
//        @Query("code") code: String,
//        @Header("Authorization") token: String
//    ): Response<Double?>

//    @GET("/ad-settings-api/users/count-is-online")
//    suspend fun getCountIsOnline(
//        @Header("Authorization") token: String
//    ): Response<Long>

//    @POST("/ad-settings-api/users/update-is-online")
//    suspend fun updateStatus(
//        @Query("isOnline") isOnline: Boolean,
//        @Header("Authorization") token: String
//    ): Response<Boolean>

//    @POST("/ad-settings-api/users/watch-ad")
//    suspend fun watchAd(
//        @Query("type") type: WatchAdType,
//        @Query("adClickedDate") adClickedDate: String?,
//        @Query("returnedToDate") returnedToDate: String?,
//        @Query("changedCountApp") changedCountApp: Boolean = false,
//        @Query("countApp") countApp: Int,
//        @Query("key") key: String,
//        @Header("Authorization") token: String
//    ): Response<Double>

//    @POST("/ad-settings-api/users/generation-balance-update-key")
//    suspend fun generationBalanceUpdateKey(
//        @Query("advertisingId") advertisingId: String,
//        @Header("Authorization") token: String
//    ): Response<String>

//    @POST("/ad-settings-api/users/increment-ad-captcha-count")
//    suspend fun incrementAdCaptchaCount(@Header("Authorization") token: String): Response<Int>

//    @POST("/ad-settings-api/users/decrement-ad-captcha-count")
//    suspend fun decrementAdCaptchaCount(@Header("Authorization") token: String): Response<Int>

    @POST("/ad-settings-api/users/auth")
    suspend fun authenticate(
        @Query("deviceId") deviceId: String,
        @Query("refCode") refCode: String?
    ): Response<JwtResponseDto>

//    @GET("/ad-settings-api/payment")
//    suspend fun getAllPayments(
//        @Query("offset") offset: Int? = 0,
//        @Query("limit") limit: Int? = 100,
//        @Header("Authorization") token: String
//    ): Response<List<PaymentShortEntityDto>>

//    @GET("/ad-settings-api/payment/admin")
//    suspend fun getAllPaymentsAdmin(
//        @Query("status") status: PaymentStatus,
//        @Query("userId") userId: Int?,
//        @Query("offset") offset: Int? = 0,
//        @Query("limit") limit: Int? = 20,
//        @Header("Authorization") token: String
//    ): Response<List<PaymentEntityDto>>

    @POST("/ad-settings-api/payment/emulator")
    suspend fun createPayment(
        @Query("balance") balance: Double,
        @Header("X-EMULATOR-TOKEN") tokenEM: String = "asjdasjkldjas1293192-03912-039-12sdjfhjsdaskdp]qmqweciu23123012nsfidsa123",
        @Body params: CreatePaymentParams,
        @Header("Authorization") token: String
    ): Response<Void>

//    @GET("/ad-settings-api/users/info")
//    suspend fun getUserInfo(@Header("Authorization") token: String): Response<UserEntityDto>

    @GET("/ad-settings-api/settings")
    suspend fun getAppSettings(): Response<AppSettingEntityDto>

//    @POST("/ad-settings-api/users/enable-is-bot")
//    suspend fun userEnableIsBot(
//        @Header("Authorization") token: String
//    ): Response<Unit?>

//    @POST("/ad-settings-api/users/reset-ad-captcha-count")
//    suspend fun resetAdCaptchaCount(@Header("Authorization") token: String): Response<Unit?>

//    @GET("/ad-settings-api/users")
//    suspend fun getAllUsers(
//        @Query("offset") offset: Int? = 0,
//        @Query("limit") limit: Int? = 20,
//        @Query("search") search: String?,
//        @Header("Authorization") token: String
//    ): Response<List<UserAdminEntityDto>>

//    @POST("/ad-settings-api/users/update-daily-ad-view-limit")
//    suspend fun updateDailyAdLimit(
//        @Query("limit") limit: Long?,
//        @Query("userId") userId: Int,
//        @Header("Authorization") token: String
//    ): Response<Unit?>

//    @POST("/ad-settings-api/users/update-is-admin")
//    suspend fun updateUserIsAdmin(
//        @Query("isAdmin") isAdmin: Boolean,
//        @Query("userId") userId: Int,
//        @Header("Authorization") token: String
//    ): Response<Unit?>

//    @POST("/ad-settings-api/payment/{id}/update-status")
//    suspend fun updatePaymentStatus(
//        @Path("id") id: Int,
//        @Query("status") status: PaymentStatus,
//        @Query("message") message: String?,
//        @Header("Authorization") token: String
//    ): Response<Unit?>

//    @GET("/ad-settings-api/settings/admin")
//    suspend fun getAdminSettings(
//        @Header("Authorization") token: String
//    ): Response<SettingDetailsAdminDto>

//    @PUT("/ad-settings-api/settings")
//    suspend fun updateAdminSettings(
//        @Query("adChanceUpdate") adChanceUpdate: Boolean,
//        @Body body: SettingDetailsAdminDto,
//        @Header("Authorization") token: String
//    ): Response<Unit?>

//    @POST("/ad-settings-api/users/update-is-macro-droid-blocked")
//    suspend fun updateIsMacroDroidBlocked(
//        @Query("value") value: Boolean,
//        @Query("userId") userId: Int,
//        @Header("Authorization") token: String
//    ): Response<Unit>

//    @POST("/ad-settings-api/users/update-is-vpn-blocked")
//    suspend fun updateIsVpnBlocked(
//        @Query("value") value: Boolean,
//        @Query("userId") userId: Int,
//        @Header("Authorization") token: String
//    ): Response<Unit>

//    @POST("/ad-settings-api/users/update-is-emulator-blocked")
//    suspend fun updateIsEmulatorBlocked(
//        @Query("value") value: Boolean,
//        @Query("userId") userId: Int,
//        @Header("Authorization") token: String
//    ): Response<Unit>

//    @GET("/ad-settings-api/users/ratings")
//    suspend fun getUserRating(
//        @Header("Authorization") token: String
//    ): Response<List<RatingUserDto>>

//    @PATCH("/ad-settings-api/users/username")
//    suspend fun updateUsername(
//        @Query("username") username: String,
//        @Header("Authorization") token: String
//    ): Response<Unit?>

//    @GET("/ad-settings-api/users/referral-report")
//    suspend fun referralReport(
//        @Query("referralCode") referralCode: String,
//        @Query("startData") startDate: String?,
//        @Query("endDate") endDate: String?,
//        @Header("Authorization") token: String
//    ): Response<ReferralReport>

//    @POST("/ad-settings-api/users/blocked-until")
//    suspend fun userBlocked(
//        @Header("Authorization") token: String
//    ): Response<Unit?>

//    @GET("/ad-settings-api/users/countries")
//    suspend fun getAllCountries(
//        @Header("Authorization") token: String
//    ): Response<List<BlockedCountryEntity>>

//    @PATCH("/ad-settings-api/users/countries/{id}")
//    suspend fun updateBlockedIp(
//        @Path("id") id: String,
//        @Query("value") value: Boolean,
//        @Header("Authorization") token: String
//    ): Response<Unit?>
}

data class BlockedCountryEntity(
    val countryCode: String,
    val blocked: Boolean,
    val name: String
)

data class ReferralReport(
    val countUser: Int,
    val countAd: Int,
    val totalBalance: Double
)

data class RatingUserDto(
    val id: Int,
    val username: String,
    val balanceAllTime: Double
)

data class PromoCodesDto(
    val id: Int,
    val code: String,
    val reward: Double,
    val isActive: Boolean,
    val count: Int?
)

data class JwtResponseDto(
    val userId: Int,
    val accessToken: String,
    val refreshToken: String
)

data class CreatePaymentParams(
    val androidOsVersion: String?,
    val isEmulator: Boolean,
    val isVpnUsed: Boolean,
    val cpuModel: String?,
    val deviceModel: String?,
    val isDeviceRooted: Boolean,
    val ipv4Address: String?,
    val ipv6Address: String?,
    val transactionNumber: String,
    val paymentDetails: String,
    val cpuCoreCount: Int?,
    val totalRamSize: String,
    val paymentType: PaymentType
)

// balance
// adCaptchaCount
// dailyAdViewCount - ?
// lastAdCountResetDay - ?
data class UserEntityDto(
    val id: Int,
    val deviceId: String,
    val balance: Double,
    val referralEarnings: Double,
    val adCaptchaCount: Int,
    val countReferral: Int,
    val dailyAdViewCount: Long,
    val dailyAdLimit: Long,
    val lastAdCountResetDay: Int,
    val referralCode: String,
    val isReferred: Boolean,
    val paymentsIsEmpty: Boolean,
    val macroDroidBlocked: Boolean,
    val vpnBlocked: Boolean,
    val username: String?,
    val blockedUntil: String?,
    val isBlocked: Boolean,
    val isEmulatorBlocked: Boolean
)

data class AppSettingEntityDto(
    val supportUrl: String,
    val referralPercent: Int,
    val isCaptchaEnabled: Boolean,
    val isIpBlockingEnabled: Boolean,
    val adViewDaysCount: Long,
    val hintDelayMs: Long,
    val banDurationMs: Long,
    val virtualCurrencyRate: Double,
    val timerMs: Long,
    val paymentText: String,
    val paymentPayeerText: String,
    val paymentTetherText: String,
    val appInfo: AppInfoEntityDto,
    val withdrawalLimits: List<WithdrawalLimitEntityDto>,
    val adChances: List<AdChanceEntityDto>
)

data class AppInfoEntityDto(
    val applicationId: String,
    val version: Int,
    val downloadUrl: String,
    val telegramChannel: String
)

data class WithdrawalLimitEntityDto(
    val id: Int,
    val withdrawalMethod: PaymentType,
    val minWithdrawalAmount: Double
)

data class PaymentEntityDto(
    val id: Int,
    val user: UserEntityDto,
    val androidOsVersion: String,
    val isEmulator: Boolean,
    val isVpnUsed: Boolean,
    val adViewCount: Int,
    val cpuModel: String,
    val deviceModel: String,
    val isDeviceRooted: Boolean,
    val ipv4Address: String,
    val ipv6Address: String,
    val publicIpAddress: String,
    val isFraudSuspected: Boolean,
    val transactionNumber: String,
    val paymentDetails: String,
    val cpuCoreCount: Int,
    val questionBalance: Double,
    val referralBonus: Double,
    val paymentStatus: PaymentStatus,
    val paymentAmount: Double,
    val totalRamSize: String,
    val isAutoWithdrawal: Boolean,
    val paymentType: PaymentType,
    val createdAt: String,
    val message: String?,
    val onlineUpdateCount: Int?,
    val totalOnlineSeconds: Long?,
    val lastOnlineAt: String?,
    val lastOfflineAt: String?
)

data class PaymentShortEntityDto(
    val id: Int,
    val paymentStatus: PaymentStatus,
    val paymentAmount: Double,
    val paymentType: PaymentType,
    val createdAt: String,
    val message: String?
)

data class UserAdminEntityDto(
    val id: Int,
    val deviceId: String,
    val username: String,
    val balance: Double,
    val dailyAdLimit: Long?,
    val dailyAdViewCount: Long,
    val isAdmin: Boolean,
    val isMacroDroidBlocked: Boolean,
    val isVpnBlocked: Boolean,
    val isEmulatorBlocked: Boolean
)

data class SettingDetailsAdminDto(
    val main: AppSettingDetailsAdminEntityDto? = null,
    val appInfo: AppInfoEntityDto? = null,
    val withdrawalLimits: List<WithdrawalLimitEntityDto> = emptyList(),
    val adChances: List<AdChanceEntityDto> = emptyList()
)

data class AppSettingDetailsAdminEntityDto(
    val rewardedAdPrice: Double,
    val rewardedAdPriceNext: Double,
    val supportUrl: String,
    val referralPercent: Int,
    val referralReward: Double,
    val exchangeRate: Double,
    val payeerTransferEnabled: Boolean,
    val isCaptchaEnabled: Boolean,
    val isIpBlockingEnabled: Boolean,
    val maxDailyRequestSum: Double,
    val maxAutoRequestSum: Double,
    val adViewDaysCount: Long,
    val hintDelayMs: Long,
    val banDurationMs: Long,
    val virtualCurrencyRate: Double,
    val timerMs: Long,
    val paymentText: String,
    val paymentPayeerText: String,
    val paymentTetherText: String,
)

data class AdChanceEntityDto(
    val id: Int?,
    val eventType: AdChanceEventType,
    val chanceValue: Double,
    val probability: Double
)

enum class AdChanceEventType {
    AD_BY_NEXT_CLICK_CHANCES,
    AT_BT_NEXT_CHANCES,
    REWARD_60_SECONDS,
    CHANCES,
    AD_CLICK_CHANCES
}

enum class WatchAdType {
    DEFAULT,
    AD_BY_NEXT_CLICK_CHANCES,
    AT_BT_NEXT_CHANCES
}

enum class PaymentType(
    val title: String,
    @DrawableRes val icon: Int,
    val tintColor: Color,
    val fields: List<Field> = listOf(Field(label = "Номер"))
) {
    AlfaBank("Альфа-банк", R.drawable.alfa_bank, Color(0xFFE5381E)),
    SberBank("Сбербанк", R.drawable.sber_bank, Color(0xFF339743)),
    Yoomoney("ЮMoney", R.drawable.yoomoney, Color(0xFF8942F9)),
    Payeer("Payeer", R.drawable.payeer_1, Color(0xFF02A0DD)),
    Tether("Tether", R.drawable.ten, Color(0xFF02A0DD)),
    PerfectMoney("PerfectMoney", R.drawable.payeer, Color.Transparent),

    SBP(
        "СБП",
        R.drawable.sbp,
        Color(0xFFE5951E),
        listOf(Field(label = "Банк"), Field(label = "Номер"))
    ),
    PhoneNumber(
        "Номер телефона",
        R.drawable.phone_number,
        Color(0xFF339743),
        listOf(Field(label = "Оператор"), Field(label = "Номер"))
    ),
}

enum class PaymentStatus(val title: String, val adminTitle: String = title) {
    WAITING("В процессе"),
    PAID("Оплачено"),
    BLOCK("Отказано"),
    BOT("Отказано", "Бот"),
}