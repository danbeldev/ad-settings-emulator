package ru.herman.project.data

import android.content.Context
import org.joda.time.LocalDateTime
import ru.herman.project.data.ad.cas.CasManager
import ru.herman.project.data.ad.cas.InterstitialCas
import ru.herman.project.data.ad.cas.RewardCas
import ru.herman.project.data.network.main.UserEntityDto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Для кажой рекламе 200 показов для всех пользователей
 * 10 кликов по рекламному ролику за сутки, если больше 10 кликов, бан на 12 часов
 * */
class Ad(
    private val context: Context,
    private val manager: CasManager,
//    private val utils: Utils?,
    private val onClicked: () -> Unit = {},
    private val onReward: () -> Unit = {},
    private val shown: () -> Unit = {},
    private val closed: () -> Unit = {},
) {

    private var currentType = AdType.entries.first()

    private val userShared = context.getSharedPreferences("ad_click_prefs", Context.MODE_PRIVATE)

    private val handleAdShow = mutableMapOf<AdType, Int>()
    private val lastResetDate = mutableMapOf<AdType, String>()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val rewardCas = RewardCas(
        context = context,
        manager = manager.getManager(),
        clicked = {
            onClicked()
        },
        reward = onReward,
        shown = shown,
        closed = closed
    )

    private val interstitialCas = InterstitialCas(
        context = context,
        manager = manager.getManager(),
        clicked = {
            onClicked()
        },
        reward = onReward,
        shown = shown,
        closed = closed
    )

//    private val unityAd = UnityAd(
//        context = context,
//        utils = utils,
//        onClicked = {
//            onClicked()
//        },
//        onReward = {
//            onReward()
//        }
//    )

    companion object {
        private const val KEY_CLICKS = "clicks"
        private const val KEY_BLOCK_TIME = "block_time"
        private const val PREF_AD_COUNT = "ad_count_"
        private const val PREF_LAST_RESET_DATE = "last_reset_date_"
        private const val MAX_CLICKS = 10
        private const val BLOCK_DURATION = 12 * 60 * 60 * 1000 // 12 часов в миллисекундах
    }

    init {
        initHandleAdShow()
    }

//    fun showUnity() {
//        unityAd.show()
//    }

    fun show(
        user: UserEntityDto,
        dailyAdViewCount: Long,
        lastAdCountResetDay: Int,
        onFailedLimitOfDays: () -> Unit,
        onUpdateDailyAdViewCount: (Long) -> Unit
    ) {
        // isBanned() ||
//        if (!isHandleAdShow(currentType)) {
//            return
//        }
        if (dailyAdViewCount >= user.dailyAdLimit) {
            if (lastAdCountResetDay == LocalDateTime.now().dayOfYear) {
                onFailedLimitOfDays()
            }else {
                onUpdateDailyAdViewCount(1)
                show()
            }
        }else {
            onUpdateDailyAdViewCount(dailyAdViewCount + 1)
            show()
        }

//        handleAdShow(currentType)
//        currentType = currentType.next()
    }

    private fun show() {
        when (currentType) {
            AdType.REWARD_CAS -> {
                rewardCas.show()
            }
            AdType.INTERNAL_CAS -> {
                interstitialCas.show()
            }
        }
    }

    fun showInternal() {
        interstitialCas.show()
    }

    // Функция проверки, активен ли бан
    fun isBanned(): Boolean {
        val currentTime = System.currentTimeMillis()
        val blockTime = userShared.getLong(KEY_BLOCK_TIME, 0)
        return blockTime > 0 && currentTime < blockTime
    }

    // Функция, вызываемая при нажатии на рекламу
    fun handleAdClick(): Boolean {
        val currentTime = System.currentTimeMillis()
        val blockTime = userShared.getLong(KEY_BLOCK_TIME, 0)

        // Проверяем, активен ли бан
        if (isBanned()) {
            // Бан активен, нельзя кликать
            return false
        }

        // Если бан истек, сбрасываем счетчик кликов
        if (blockTime in 1..currentTime) {
            resetClicks()
        }

        val clicks = userShared.getInt(KEY_CLICKS, 0)

        return if (clicks < MAX_CLICKS) {
            // Увеличиваем счетчик кликов
            userShared.edit().putInt(KEY_CLICKS, clicks + 1).apply()
            true // Клик разрешен
        } else {
            // Превышен лимит кликов, активируем бан на 12 часов
            userShared.edit().putLong(KEY_BLOCK_TIME, currentTime + BLOCK_DURATION).apply()
            false // Клик запрещен
        }
    }

    private fun resetClicks() {
        userShared.edit().putInt(KEY_CLICKS, 0).putLong(KEY_BLOCK_TIME, 0).apply()
    }

    // Проверяем, можно ли показывать рекламу по конкретному типу
//    fun isHandleAdShow(type: AdType): Boolean {
//        utils ?: return true
//        val currentDate = getCurrentDate()
//
//        // Проверяем, нужно ли сбросить счётчик (если дата изменилась)
//        if (shouldResetCount(type, currentDate)) {
//            resetAdShowCount(type)
//        }
//
//        return (handleAdShow[type] ?: 0) < utils.countDaysAd // Лимит на 200 показов в день
//    }

    // Обработка показа рекламы
//    fun handleAdShow(type: AdType) {
//        utils ?: return
//        val currentCount = handleAdShow[type] ?: 0
//
//        if (currentCount < utils.countDaysAd) {
//            val newCount = currentCount + 1
//            handleAdShow[type] = newCount
//
//            // Сохранение нового значения в SharedPreferences
//            userShared.edit().apply {
//                putInt(PREF_AD_COUNT + type.name, newCount)
//                apply()
//            }
//        }
//    }
//    fun handleAdShow(type: AdType) {
//        val currentCount = handleAdShow[type] ?: 0
//
//        if (currentCount < 200) {
//            val uId = Firebase.auth.currentUser?.uid ?: return
//            val newCount = currentCount + 1
//            database.reference.child("handle_ad_show_user").child(uId).child(type.name).child("count")
//                .setValue(newCount)
//                .addOnSuccessListener {
//                    handleAdShow[type] = newCount
//                }
//        }
//    }

    // Инициализация данных при запуске
    fun initHandleAdShow() {
        AdType.entries.forEach { type ->
            val count = userShared.getInt(PREF_AD_COUNT + type.name, 0)
            val lastReset = userShared.getString(PREF_LAST_RESET_DATE + type.name, "") ?: ""

            handleAdShow[type] = count
            lastResetDate[type] = lastReset
        }
    }

//    fun initHandleAdShow() {
//        val uId = Firebase.auth.currentUser?.uid ?: return
//        database.reference.child("handle_ad_show_user").child(uId).get()
//            .addOnSuccessListener { snap ->
//                AdType.entries.forEach { type ->
//                    val count =
//                        snap.child(type.name).child("count").value.toString().toIntOrNull() ?: 0
//                    val lastReset = snap.child(type.name).child("last_reset_date").value.toString()
//                    handleAdShow[type] = count
//                    lastResetDate[type] = lastReset
//                }
//            }
//    }

    // Проверяем, нужно ли сбросить счётчик
    private fun shouldResetCount(type: AdType, currentDate: String): Boolean {
        val lastReset = lastResetDate[type] ?: ""
        return lastReset != currentDate // Если дата изменилась, нужно сбросить счётчик
    }

    // Сброс счётчика для конкретного типа рекламы
    private fun resetAdShowCount(type: AdType) {
        handleAdShow[type] = 0
        val currentDate = getCurrentDate()
        lastResetDate[type] = currentDate

        // Сохранение данных в SharedPreferences
        userShared.edit().apply {
            putInt(PREF_AD_COUNT + type.name, 0)
            putString(PREF_LAST_RESET_DATE + type.name, currentDate)
            apply()
        }
    }
//    private fun resetAdShowCount(type: AdType) {
//        val uId = Firebase.auth.currentUser?.uid ?: return
//        handleAdShow[type] = 0
//        val currentDate = getCurrentDate()
//        lastResetDate[type] = currentDate
//
//        database.reference.child("handle_ad_show_user").child(uId).child(type.name).setValue(
//            mapOf(
//                "count" to 0,
//                "last_reset_date" to currentDate
//            )
//        )
//    }

    // Получение текущей даты в формате yyyy-MM-dd
    private fun getCurrentDate(): String {
        return dateFormat.format(Date())
    }
}