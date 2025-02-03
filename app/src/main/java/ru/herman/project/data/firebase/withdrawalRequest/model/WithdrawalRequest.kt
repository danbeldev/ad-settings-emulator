package ru.herman.project.data.firebase.withdrawalRequest.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.google.firebase.database.DataSnapshot
import ru.herman.project.R
import ru.herman.project.ui.screens.greenMoney.Field

enum class WithdrawalRequestStatus(val text: String) {
    WAITING("В процессе"),
    PAID("Оплачено"),
    BLOCK("Отказано")
}

enum class WithdrawalRequestType(
    val title: String,
    @DrawableRes val icon: Int,
    val tintColor: Color,
    val fields: List<Field> = listOf(Field(label = "Номер"))
) {
    AlfaBank("Альфа-банк", R.drawable.alfa_bank, Color(0xFFE5381E)),
    SberBank("Сбербанк", R.drawable.sber_bank, Color(0xFF339743)),
    Yoomoney("ЮMoney", R.drawable.yoomoney, Color(0xFF8942F9)),
    Payeer("Payeer", R.drawable.payeer, Color(0xFF02A0DD)),
    PerfectMoney("PerfectMoney", R.drawable.payeer, Color.Transparent),

    SBP("СБП", R.drawable.sbp, Color(0xFFE5951E), listOf(Field(label = "Банк"), Field(label = "Номер"))),
    PhoneNumber("Номер телефона", R.drawable.phone_number, Color(0xFF339743), listOf(Field(label = "Оператор"), Field(label = "Номер"))),
}

data class WithdrawalRequestStatistics(
    val sumPaid: Double,
    val countPaid: Int,
    val sumWaiting: Double,
    val countWaiting: Int,
    val sumBlock: Double,
    val countBlock: Int,
)

data class WithdrawalRequest(
    var id:String = "",
    var userId:String = "",
    var deviceId:String = "",
    val version: Int? = 2,
    val checkVpn: Boolean? = null,
    val status: WithdrawalRequestStatus = WithdrawalRequestStatus.WAITING,
    var date: Long? = null,
    val checkEmulator: Boolean? = null,
    val macAddress: String? = null,
    val iPv4: String? = null,
    val iPv6: String? = null,
    val publicIp: String? = null,
    val deviceName: String? = null,
    val androidVersion: String? = null,
    val message: String? = null,
    val cpuName: String? = null,
    val totalRam: String? = null,
    val numberOfCores: Int? = null,
    val isDeviceRooted: Boolean? = null,
    val type: WithdrawalRequestType? = null,

    val payerrNumber: String? = null,
    val perfectMoney: String? = null,

    var sum: Double,

    val transfer: Boolean,

    var countAd: Int,
    var refSum: Double,

    val myLeadVirtualAmount: Double,
    val questionBalance: Double,

    val number: String?,
    val details: String?,

    val isSuspicion: Boolean = false
)
fun DataSnapshot.mapWithdrawalRequest(): WithdrawalRequest {
    return WithdrawalRequest(
        id = child("id").value.toString(),
        userId = child("userId").value.toString(),
        deviceId = child("deviceId").value.toString(),
        payerrNumber = child("payerrNumber").value?.toString(),
        perfectMoney = child("perfectMoney").value?.toString(),
        message = child("message").value?.toString(),
        cpuName = child("cpuName").value?.toString(),
        totalRam = child("totalRam").value?.toString(),
        numberOfCores = child("numberOfCores").value?.toString()?.toIntOrNull(),
        macAddress = child("macAddress").value.toString(),
        deviceName = child("deviceName").value.toString(),
        androidVersion = child("androidVersion").value.toString(),
        iPv4 = child("iPv4").value.toString(),
        isDeviceRooted = child("isDeviceRooted").value.toString().toBooleanStrictOrNull(),
        checkVpn = child("checkVpn").value.toString().toBooleanStrictOrNull(),
        publicIp = child("publicIp").value?.toString(),
        iPv6 = child("iPv6").value.toString(),
        checkEmulator = child("checkEmulator").value.toString().toBoolean(),
        status = enumValueOf(child("status").value.toString()),
        date = if(child("date").value.toString() == "null")
            0
        else
            child("date").value.toString().toLong(),
        version = child("version").value.toString().toInt(),
        type = if(child("type").value.toString() == "null")
            null
        else
            enumValueOf<WithdrawalRequestType>(child("type").value.toString()),

        sum = child("sum").value.toString().toDoubleOrNull() ?: 0.0,
        transfer = child("transfer").value.toString().toBooleanStrictOrNull() ?: false,
        countAd = child("countAd").value.toString().toIntOrNull() ?: 0,
        refSum = child("refSum").value.toString().toDoubleOrNull() ?: 0.0,
        myLeadVirtualAmount = child("myLeadVirtualAmount").value.toString().toDoubleOrNull() ?: 0.0,
        questionBalance = child("questionBalance").value.toString().toDoubleOrNull() ?: 0.0,
        number = child("number").value?.toString(),
        details = child("details").value?.toString(),
        isSuspicion = child("isSuspicion").value.toString().toBooleanStrictOrNull() ?: false
    )
}