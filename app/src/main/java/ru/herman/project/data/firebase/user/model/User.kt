package ru.herman.project.data.firebase.user.model

import com.google.firebase.database.DataSnapshot
import org.joda.time.LocalDateTime
import ru.herman.project.data.firebase.referral_link.model.ReferralLink
import ru.herman.project.data.firebase.referral_link.model.mapReferralLink
import kotlin.math.pow
import kotlin.math.round

enum class UserRole {
    BASE_USER,
    ADMIN
}

data class User(
    val id: String,
    val password: String,
    val role: UserRole = UserRole.BASE_USER,
    var balance: Double = 0.0,
    val countReferral: Int = 0,
    val referralLink: String? = null,
    val activeReferralLink: ReferralLink? = null,
    var countAd: Int = 0,
    var refSum: Double = 0.0,

    var countAdClick: Int = 0,
    val rewardPositions: List<Int> = emptyList(),

    var myLeadPlayerId: String? = null,
    val my_lead_virtual_amount: Double = 0.0,

    val questionBalance: Double = 0.0,

    val enable60Seconds: Boolean = false,
    val countWatchAd60Seconds: Int = 0,

    val countAdCaptcha: Int = 0,

    val maxCountAdInDays: Long = Long.MAX_VALUE,
    val currentCountAdInDays: Long = 0,
    val lastDateUpdateCountAd: Int = LocalDateTime.now().dayOfYear,
) {
    fun clearReward(reward: Double): User {
        return copy(balance = balance - reward, countAd = 0, refSum = 0.0, my_lead_virtual_amount = 0.0, questionBalance = 0.0)
    }
}

fun DataSnapshot.mapUser(): User {
    return User(
        id = child("id").value.toString(),
        role = try {
            enumValueOf<UserRole>(child("role").value.toString())
        } catch (e: Exception) {
            UserRole.BASE_USER
        },
        balance = roundToDecimals(child("balance").value?.toString()?.toDoubleOrNull() ?: 0.0, 3),
        password = child("password").value.toString(),
        countReferral = child("countReferral").value.toString().toIntOrNull() ?: 0,
        activeReferralLink = child("activeReferralLink").mapReferralLink(),
        countAd = child("countAd").value.toString().toIntOrNull() ?: 0,
        refSum = child("refSum").value.toString().toDoubleOrNull() ?: 0.0,
        countAdClick = child("countAdClick").value.toString().toIntOrNull() ?: 0,
        rewardPositions = child("rewardPositions").children.map { it.value.toString().toIntOrNull() ?: 0 },
        myLeadPlayerId = child("myLeadPlayerId").value?.toString(),
        my_lead_virtual_amount = child("my_lead_virtual_amount").value?.toString()?.toDoubleOrNull() ?: 0.0,
        questionBalance = child("questionBalance").value.toString().toDoubleOrNull() ?: 0.0,
        enable60Seconds = child("enable60Seconds").value.toString().toBooleanStrictOrNull() ?: false,
        countWatchAd60Seconds = child("countWatchAd60Seconds").value.toString().toIntOrNull() ?: 0,
        countAdCaptcha = child("countAdCaptcha").value.toString().toIntOrNull() ?: 0,
        maxCountAdInDays = child("maxCountAdInDays").value.toString().toLongOrNull() ?: Long.MAX_VALUE,
        currentCountAdInDays = child("currentCountAdInDays").value.toString().toLongOrNull() ?: 0,
        lastDateUpdateCountAd = child("lastDateUpdateCountAd").value.toString().toIntOrNull() ?: -1
    )
}

fun roundToDecimals(number: Double, decimals: Int): Double {
    val factor = 10.0.pow(decimals)
    return round(number * factor) / factor
}