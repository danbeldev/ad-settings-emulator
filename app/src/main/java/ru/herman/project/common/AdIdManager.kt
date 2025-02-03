package ru.herman.project.common

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val PREFS_NAME = "prefs"
private const val KEY_AD_ID = "ad_id"
private const val KEY_LAST_UPDATE_TIME = "last_update_time"
private const val BAN_DURATION_MS = 12 * 60 * 60 * 1000L // 12 часов в миллисекундах

class AdIdManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSavedAdId(): String? {
        return prefs.getString(KEY_AD_ID, null)
    }

    fun getLastUpdateTime(): Long {
        return prefs.getLong(KEY_LAST_UPDATE_TIME, 0)
    }

    fun saveAdId(adId: String, isBan: Boolean) {
        prefs.edit {
            putString(KEY_AD_ID, adId)
            if (isBan) putLong(KEY_LAST_UPDATE_TIME, System.currentTimeMillis())
        }
    }

    fun isBanned(): Boolean {
        val lastUpdateTime = getLastUpdateTime()
        val currentTime = System.currentTimeMillis()
        return (currentTime - lastUpdateTime) < BAN_DURATION_MS
    }

    fun getTimeUntilBanEnds(): String? {
        val lastUpdateTime = getLastUpdateTime()
        val banEndTime = lastUpdateTime + BAN_DURATION_MS
        val currentTime = System.currentTimeMillis()

        // Если бан уже истек, возвращаем null
        if (currentTime >= banEndTime) return null

        // Рассчитываем оставшееся время до конца бана в миллисекундах
        val timeLeftMs = banEndTime - currentTime

        // Переводим оставшееся время в часы и минуты
        val hoursLeft = (timeLeftMs / (60 * 60 * 1000)).toInt()
        val minutesLeft = ((timeLeftMs % (60 * 60 * 1000)) / (60 * 1000)).toInt()

        // Формируем строку с правильным склонением
        val hoursString = when (hoursLeft) {
            1 -> "Остался 1 час"
            in 2..4 -> "Осталось $hoursLeft часа"
            else -> "Осталось $hoursLeft часов"
        }

        val minutesString = when (minutesLeft) {
            1 -> "1 минута"
            in 2..4 -> "$minutesLeft минуты"
            else -> "$minutesLeft минут"
        }

        return "$hoursString и $minutesString"
    }
}

