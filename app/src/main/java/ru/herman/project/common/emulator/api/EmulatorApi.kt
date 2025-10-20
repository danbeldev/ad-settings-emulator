package ru.herman.project.common.emulator.api

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import ru.herman.project.data.network.main.AdChanceEntityDto
import ru.herman.project.data.network.main.AdChanceEventType
import ru.herman.project.data.network.main.WatchAdType
import java.math.BigDecimal
import kotlin.random.Random
import androidx.core.content.edit

object EmulatorApi {

    private const val PREFS_NAME = "watch_ad_prefs"

    private lateinit var prefs: SharedPreferences
    private val random = Random(System.currentTimeMillis())

    // Группировка шансов по типу
    private val adChancesByType = HashMap<AdChanceEventType, List<AdChanceEntityDto>>()

    fun init(context: Context, allChances: List<AdChanceEntityDto>) {
        Log.e("allChances", allChances.toString())
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        adChancesByType.clear()
        allChances.groupBy { it.eventType }.forEach { (type, list) ->
            adChancesByType[type] = list
        }
    }

    fun watchAd(type: WatchAdType, changedCountApp: Boolean = false): BigDecimal {
        return when (type) {
            WatchAdType.AD_BY_NEXT_CLICK_CHANCES ->
                applyReward(AdChanceEventType.AD_BY_NEXT_CLICK_CHANCES)

            WatchAdType.AT_BT_NEXT_CHANCES ->
                applyReward(AdChanceEventType.AT_BT_NEXT_CHANCES)

            WatchAdType.DEFAULT ->
                handleDefaultAd(changedCountApp)
        }
    }

    private fun handleDefaultAd(changedCountApp: Boolean): BigDecimal {
        val is60sEnabled = prefs.getBoolean("is60sAdsEnabled", false)
        var adWatch60sCount = prefs.getInt("adWatch60sCount", 0)

        return when {
            changedCountApp -> {
                prefs.edit { putBoolean("is60sAdsEnabled", true) }
                applyReward(AdChanceEventType.AD_CLICK_CHANCES)
            }
//            is60sEnabled -> {
//                val reward = applyReward(AdChanceEventType.REWARD_60_SECONDS)
//                adWatch60sCount++
//                if (adWatch60sCount > 5) {
//                    adWatch60sCount = 0
//                    prefs.edit { putBoolean("is60sAdsEnabled", false) }
//                }
//                prefs.edit { putInt("adWatch60sCount", adWatch60sCount) }
//                reward
//            }

            else -> applyReward(AdChanceEventType.CHANCES)
        }
    }

    private fun applyReward(eventType: AdChanceEventType): BigDecimal {
        val chances = adChancesByType[eventType] ?: return BigDecimal.ZERO
        val value = BigDecimal(getRandomItemWithChance(chances))

        Log.e("COUNT_ADQWE212", eventType.name)
        Log.e("COUNT_ADQWE212", "NEW_BALANCE: $value")

        val newBalance = getBalance().add(value)
        saveBalance(newBalance)

        val newAllTime = getBalanceAllTime().add(value)
        saveBalanceAllTime(newAllTime)

        incAdViewCount()

        return value
    }

    private fun getRandomItemWithChance(chances: List<AdChanceEntityDto>): Double {
        val totalProbability = chances.sumOf { it.probability }
        val randomValue = random.nextDouble() * totalProbability
        var cumulative = 0.0
        for (chance in chances) {
            cumulative += chance.probability
            if (randomValue <= cumulative) return chance.chanceValue
        }
        return chances.first().chanceValue
    }

    // region SharedPreferences helpers

    fun getBalance(): BigDecimal =
        BigDecimal(prefs.getString("balance", "0") ?: "0")

    private fun saveBalance(balance: BigDecimal) {
        prefs.edit { putString("balance", balance.toPlainString()) }
    }

    private fun getBalanceAllTime(): BigDecimal =
        BigDecimal(prefs.getString("balanceAllTime", "0") ?: "0")

    private fun saveBalanceAllTime(value: BigDecimal) {
        prefs.edit { putString("balanceAllTime", value.toPlainString()) }
    }

    private fun getAdViewCount(): Int =
        prefs.getInt("adViewCount", 0)

    private fun incAdViewCount() {
        prefs.edit { putInt("adViewCount", getAdViewCount() + 1) }
    }

    /**
     * Сбрасывает все значения пользователя в ноль
     */
    fun clear() {
        prefs.edit().apply {
            putString("balance", "0")
            putString("balanceAllTime", "0")
            putInt("adViewCount", 0)
            putInt("adWatch60sCount", 0)
            putBoolean("is60sAdsEnabled", false)
            apply()
        }
    }
}
