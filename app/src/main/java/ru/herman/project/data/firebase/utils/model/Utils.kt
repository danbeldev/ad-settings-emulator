package ru.herman.project.data.firebase.utils.model

import com.google.firebase.database.DataSnapshot
import kotlin.random.Random

data class ChanceItem(val value: Double, val probability: Double)

fun DataSnapshot.mapChanceItem(): ChanceItem {
    return ChanceItem(
        value = child("value").value.toString().toDoubleOrNull() ?: 0.0,
        probability = child("probability").value.toString().toDoubleOrNull() ?: 0.0,
    )
}

fun getRandomItemWithChance(chances: List<ChanceItem>): Double {
    val totalProbability = chances.sumOf { it.probability }
    val randomValue = Random.nextDouble(0.0, totalProbability)

    var cumulativeProbability = 0.0

    for (chance in chances) {
        cumulativeProbability += chance.probability
        if (randomValue <= cumulativeProbability) {
            return chance.value
        }
    }

    return chances.first().value
}


data class Utils(
    val rewardedAdPrice: Double,
    val rewardedAdPriceNextBut: Double,

    val min_price_withdrawal_request: Double,
    val min_price_withdrawal_request_alfa_bank: Double,
    val min_price_withdrawal_request_sber_bank: Double,
    val min_price_withdrawal_request_yoomoney: Double,
    val min_price_withdrawal_request_payeer: Double,
    val min_price_withdrawal_request_sbp: Double,
    val min_price_withdrawal_request_phone_number: Double,

    val supportUrl: String,

    val refLinkPercent: Int,
    val referralReward: Double,

    val chartboostRewardedLocation: String,
    val chartboostAppId: String,
    val chartboostAppSignature: String,

    val vungleRewardedAdPlacementId: String,

    val ironSourceAppKey: String,
    val appodealAppKey: String,

    val pangleAppId: String,
    val panglePlacementId: String,

    val vungleAppId: String,

    val unityGameID: String,
    val unityAdUnitId: String,
    val unityPlacementId: String,

    val yandexRewardId: String,

    val rewarded_mytarget_ads_id: Int,

    val rate: Double,
    val payeer_transfer_enable: Boolean,

    val enableCaptcha: Boolean,
    val enableBlockIp: Boolean,
    val countDaysAd: Int,

    val chances: List<ChanceItem>,
    val adClickChances: List<ChanceItem>,
    val adBtNextChances: List<ChanceItem>,
    val adBtNextClickChances: List<ChanceItem>,

    val reward60Seconds: List<ChanceItem>,

    val hintDelay: Long,

    val maxSumDayRequest: Double,

    val myLoadPriceOneVirtualAmount: Double,

    val rewardedBanDurationMS: Long,

    val maxSumAutoRequest: Double,

    val appApplicationId: String,
    val appVersion: Int,
    val appUrl: String,

    val telegram: String,

    var timer: Long
)

fun DataSnapshot.mapUtils(): Utils {
    return Utils(
        min_price_withdrawal_request = child("min_price_withdrawal_request").value.toString().toDoubleOrNull() ?: 0.0,
        min_price_withdrawal_request_alfa_bank = child("min_price_withdrawal_request_alfa_bank").value.toString().toDoubleOrNull() ?: 0.0,
        min_price_withdrawal_request_sber_bank = child("min_price_withdrawal_request_sber_bank").value.toString().toDoubleOrNull() ?: 0.0,
        min_price_withdrawal_request_yoomoney = child("min_price_withdrawal_request_yoomoney").value.toString().toDoubleOrNull() ?: 0.0,
        min_price_withdrawal_request_payeer = child("min_price_withdrawal_request_payeer").value.toString().toDoubleOrNull() ?: 0.0,
        min_price_withdrawal_request_sbp = child("min_price_withdrawal_request_sbp").value.toString().toDoubleOrNull() ?: 0.0,
        min_price_withdrawal_request_phone_number = child("min_price_withdrawal_request_phone_number").value.toString().toDoubleOrNull() ?: 0.0,
        rewardedAdPrice = child("rewardedAdPrice").value.toString().toDoubleOrNull() ?: 0.0,
        rewardedAdPriceNextBut = child("rewardedAdPriceNextBut").value.toString().toDoubleOrNull() ?: 0.0,
        supportUrl = child("supportUrl").value.toString(),
        refLinkPercent = child("refLinkPercent").value.toString().toIntOrNull() ?: 0,

        chartboostRewardedLocation = child("chartboostRewardedLocation").value.toString(),
        chartboostAppId = child("chartboostAppId").value.toString(),
        chartboostAppSignature = child("chartboostAppSignature").value.toString(),
        vungleRewardedAdPlacementId = child("vungleRewardedAdPlacementId").value.toString(),
        ironSourceAppKey = child("ironSourceAppKey").value.toString(),
        appodealAppKey = child("appodealAppKey").value.toString(),
        pangleAppId = child("pangleAppId").value.toString(),
        panglePlacementId = child("panglePlacementId").value.toString(),
        vungleAppId = child("vungleAppId").value.toString(),
        unityGameID = child("unityGameID").value.toString(),
        unityAdUnitId = child("unityAdUnitId").value.toString(),
        unityPlacementId = child("unityPlacementId").value.toString(),
        yandexRewardId = child("yandexRewardId").value.toString(),
        rewarded_mytarget_ads_id = child("rewarded_mytarget_ads_id").value.toString().toIntOrNull() ?: 0,
        rate = child("rate").value.toString().toDoubleOrNull() ?: 0.0,
        referralReward = child("referralReward").value.toString().toDoubleOrNull() ?: 0.0,
        payeer_transfer_enable = child("payeer_transfer_enable").value.toString().toBooleanStrictOrNull() ?: false,

        enableCaptcha = child("enableCaptcha").value.toString().toBooleanStrictOrNull() ?: false,
        enableBlockIp = false, // child("enableBlockIp").value.toString().toBooleanStrictOrNull() ?: false
        countDaysAd = child("countDaysAd").value.toString().toIntOrNull() ?: 0,

        chances = child("chances").children.map { it.mapChanceItem() },
        adClickChances = child("adClickChances").children.map { it.mapChanceItem() },
        adBtNextChances = child("adBtNextChances").children.map { it.mapChanceItem() },
        adBtNextClickChances = child("adBtNextClickChances").children.map { it.mapChanceItem() },
        reward60Seconds = child("reward60Seconds").children.map { it.mapChanceItem() },
        hintDelay = child("hintDelay").value.toString().toLongOrNull() ?: 1L,
        maxSumDayRequest = child("maxSumDayRequest").value.toString().toDoubleOrNull() ?: 0.0,
        myLoadPriceOneVirtualAmount = child("myLoadPriceOneVirtualAmount").value.toString().toDoubleOrNull() ?: 0.0,
        rewardedBanDurationMS = child("rewardedBanDurationMS").value.toString().toLongOrNull() ?: 0,
        maxSumAutoRequest = child("maxSumAutoRequest").value.toString().toDoubleOrNull() ?: 0.0,

        appApplicationId = child("appApplicationId").value.toString(),
        appVersion = child("appVersion").value.toString().toIntOrNull() ?: 1,
        appUrl = child("appUrl").value.toString(),
        telegram = child("telegram").value.toString(),
        timer = child("timer").value.toString().toLongOrNull() ?: 30000
    )
}