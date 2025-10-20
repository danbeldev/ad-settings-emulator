package ru.herman.project.ui.screens.admin

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import ru.herman.project.R
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.main.AdChanceEntityDto
import ru.herman.project.data.network.main.AdChanceEventType
import ru.herman.project.data.network.main.AdChanceEventType.*
import ru.herman.project.data.network.main.AppInfoEntityDto
import ru.herman.project.data.network.main.AppSettingDetailsAdminEntityDto
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.PaymentType
import ru.herman.project.data.network.main.SettingDetailsAdminDto
import ru.herman.project.data.network.main.WithdrawalLimitEntityDto
import ru.herman.project.ui.screens.view.BaseButton
import ru.herman.project.ui.theme.primaryBackground
import ru.herman.project.ui.theme.primaryText
import ru.herman.project.ui.theme.secondaryBackground
import ru.herman.project.ui.theme.tintColor

enum class SettingsType(val title: String, val hide: Boolean = false) {
    OTHER("Настройки"),
    CHANCES("Шансы"),
    AD_CLICKED_CHANCES("Шансы (Переход)"),
    AD_BT_NEXT_CHANCES("Шансы (Скрытая)", true),
    AD_BT_NEXT_CLICK_CHANCES("Шансы (Скрытая, Таймер)", true),
    REWARD_60_SECONDS("Шансы (60 секунд)")
}

@Composable
fun SettingsScreen(
    navController: NavController,
    type: SettingsType,
    mainApiService: MainApiService,
    userStore: UserStore
) {
    val context = LocalContext.current

    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    val scope = rememberCoroutineScope()

    var min_price_withdrawal_request_yoomoney by remember { mutableStateOf("") } //
    var min_price_withdrawal_request_payeer by remember { mutableStateOf("") } //
    var min_price_withdrawal_request_sbp by remember { mutableStateOf("") } //
    var min_price_withdrawal_request_phone_number by remember { mutableStateOf("") } //
    var min_price_withdrawal_request_tether by remember { mutableStateOf("") } //

    var withdrawalLimits = remember { mutableStateListOf<WithdrawalLimitEntityDto>() }

    var supportUrl by remember { mutableStateOf("") } //
    var paymentText by remember { mutableStateOf("") } //
    var paymentPayeerText by remember { mutableStateOf("") } //
    var paymentTetherText by remember { mutableStateOf("") } //

    var refLinkPercent by remember { mutableStateOf("") } //
    var rate by remember { mutableStateOf("") } //
    var countDaysAd by remember { mutableStateOf("") } //
    var referralReward by remember { mutableStateOf("") } //
    var payeer_transfer_enable by remember { mutableStateOf(false) } //
    var enableCaptcha by remember { mutableStateOf(false) } //

    var hintDelay by remember { mutableStateOf("") } //
    var maxSumDayRequest by remember { mutableStateOf("") } //

    var rewardedBanDurationMS by remember { mutableStateOf("") } //
    var maxSumAutoRequest by remember { mutableStateOf("") } //

    val chanceItems = remember { mutableStateListOf<AdChanceEntityDto>() }
    val adClickChances = remember { mutableStateListOf<AdChanceEntityDto>() }
    val adBtNextChances = remember { mutableStateListOf<AdChanceEntityDto>() }
    val adBtNextClickChances = remember { mutableStateListOf<AdChanceEntityDto>() }
    val reward60Seconds = remember { mutableStateListOf<AdChanceEntityDto>() }

    var appVersion by remember { mutableStateOf("") } //
    var appUrl by remember { mutableStateOf("") } //
    var appApplicationId by remember { mutableStateOf("") } //

    var telegram by remember { mutableStateOf("") } //
    var timer by remember { mutableStateOf("") } //

//    LaunchedEffect(key1 = Unit, block = {
//        mainApiService.getAdminSettings("Bearer " + userStore.getAccessToken()).body()?.let { settings ->
//            withdrawalLimits.addAll(settings.withdrawalLimits)
//            settings.withdrawalLimits.forEach {
//                when (it.withdrawalMethod) {
//                    PaymentType.Yoomoney -> min_price_withdrawal_request_yoomoney = it.minWithdrawalAmount.toString()
//                    PaymentType.Payeer -> min_price_withdrawal_request_payeer = it.minWithdrawalAmount.toString()
//                    PaymentType.SBP -> min_price_withdrawal_request_sbp = it.minWithdrawalAmount.toString()
//                    PaymentType.PhoneNumber -> min_price_withdrawal_request_phone_number = it.minWithdrawalAmount.toString()
//                    PaymentType.Tether -> min_price_withdrawal_request_tether = it.minWithdrawalAmount.toString()
//                    else -> Unit
//                }
//            }
//
//            settings.main?.let { main ->
//                supportUrl = main.supportUrl
//                refLinkPercent = main.referralPercent.toString()
//                rate = main.exchangeRate.toString()
//                countDaysAd = main.adViewDaysCount.toString()
//                referralReward = main.referralReward.toString()
//                payeer_transfer_enable = main.payeerTransferEnabled
//                enableCaptcha = main.isCaptchaEnabled
//                hintDelay = main.hintDelayMs.toString()
//                maxSumDayRequest = main.maxDailyRequestSum.toString()
//                rewardedBanDurationMS = main.banDurationMs.toString()
//                maxSumAutoRequest = main.maxAutoRequestSum.toString()
//                timer = main.timerMs.toString()
//                paymentText = main.paymentText
//                paymentPayeerText = main.paymentPayeerText
//                paymentTetherText = main.paymentTetherText
//            }
//
//            settings.appInfo?.let { appInfo ->
//                appVersion = appInfo.version.toString()
//                appUrl = appInfo.downloadUrl.toString()
//                appApplicationId = appInfo.applicationId.toString()
//                telegram = appInfo.telegramChannel.toString()
//            }
//
//            val adChances = settings.adChances.groupBy { it.eventType }
//            adChances.forEach { entry ->
//                when(entry.key) {
//                    AD_BY_NEXT_CLICK_CHANCES -> adBtNextClickChances.addAll(entry.value)
//                    AT_BT_NEXT_CHANCES -> adBtNextChances.addAll(entry.value)
//                    REWARD_60_SECONDS -> reward60Seconds.addAll(entry.value)
//                    CHANCES -> chanceItems.addAll(entry.value)
//                    AD_CLICK_CHANCES -> adClickChances.addAll(entry.value)
//                }
//            }
//        }
//    })

    Surface(
        color = Color(0xFF4479af)
    ) {
        Image(
            bitmap = Bitmap.createScaledBitmap(
                BitmapFactory.decodeResource(context.resources, R.drawable.main_background),
                screenWidthDp,
                screenHeightDp,
                false
            ).asImageBitmap(),
            contentDescription = null,
            modifier = Modifier.size(
                width = screenWidthDp.dp,
                height = screenHeightDp.dp
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            item {
                Spacer(Modifier.height(20.dp))

                when (type) {
                    SettingsType.OTHER -> {
                        BaseOutlinedTextField(
                            label = "Стоимость одного балла",
                            value = rate,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            onValueChange = { rate = it }
                        )

//                        BaseOutlinedTextField(
//                            label = "Минимальная сумма для вывода (СБП)",
//                            value = min_price_withdrawal_request_sbp,
//                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                            onValueChange = { min_price_withdrawal_request_sbp = it }
//                        )
//
//                        BaseOutlinedTextField(
//                            label = "Минимальная сумма для вывода (Номер телефона)",
//                            value = min_price_withdrawal_request_phone_number,
//                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                            onValueChange = { min_price_withdrawal_request_phone_number = it }
//                        )
//
//                        BaseOutlinedTextField(
//                            label = "Минимальная сумма для вывода (ЮMoney)",
//                            value = min_price_withdrawal_request_yoomoney,
//                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                            onValueChange = { min_price_withdrawal_request_yoomoney = it }
//                        )

                        BaseOutlinedTextField(
                            label = "Минимальная сумма для вывода (Payeer)",
                            value = min_price_withdrawal_request_payeer,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            onValueChange = { min_price_withdrawal_request_payeer = it }
                        )

                        BaseOutlinedTextField(
                            label = "Минимальная сумма для вывода (Tether)",
                            value = min_price_withdrawal_request_tether,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            onValueChange = { min_price_withdrawal_request_tether = it }
                        )

                        Divider(color = tintColor)

//                        BaseOutlinedTextField(
//                            label = "Поддержка",
//                            value = supportUrl,
//                            onValueChange = { supportUrl = it }
//                        )

                        BaseOutlinedTextField(
                            label = "Процент рефералка",
                            value = refLinkPercent,
                            onValueChange = { refLinkPercent = it }
                        )

                        BaseOutlinedTextField(
                            label = "Награда рефералу",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            value = referralReward,
                            onValueChange = { referralReward = it }
                        )

                        Divider(color = tintColor)

                        BaseOutlinedTextField(
                            label = "Количество рекламы в день",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            value = countDaysAd,
                            onValueChange = { countDaysAd = it },
                        )

                        Divider(color = tintColor)

                        BaseOutlinedTextField(
                            label = "Награда, время (ск.)",
                            value = hintDelay,
                            onValueChange = { hintDelay = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

//                        BaseOutlinedTextField(
//                            label = "Макс. сумма запросов в день",
//                            value = maxSumDayRequest,
//                            onValueChange = { maxSumDayRequest = it },
//                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
//                        )

                        Divider(color = tintColor)

                        BaseOutlinedTextField(
                            label = "Таймер запросов (ск.)",
                            value = rewardedBanDurationMS,
                            onValueChange = { rewardedBanDurationMS = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        BaseOutlinedTextField(
                            label = "Макс. сумма запросов в день (индивидуально)",
                            value = maxSumAutoRequest,
                            onValueChange = { maxSumAutoRequest = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        Divider(color = tintColor)


                        BaseOutlinedTextField(
                            label = "Версия приложения",
                            value = appVersion,
                            onValueChange = { appVersion = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        BaseOutlinedTextField(
                            label = "Название пакета приложения",
                            value = appApplicationId,
                            onValueChange = { appApplicationId = it }
                        )

                        BaseOutlinedTextField(
                            label = "Ссылка на приложения",
                            value = appUrl,
                            onValueChange = { appUrl = it }
                        )


                        BaseOutlinedTextField(
                            label = "Telegram",
                            value = telegram,
                            onValueChange = { telegram = it }
                        )

                        BaseOutlinedTextField(
                            label = "Timer",
                            value = timer,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            onValueChange = { timer = it }
                        )

                        Divider(color = tintColor)

                        BaseOutlinedTextField(
                            label = "Payment (text)",
                            value = paymentText,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            onValueChange = { paymentText = it }
                        )

                        BaseOutlinedTextField(
                            label = "Payment Details (Payeer)",
                            value = paymentPayeerText,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            onValueChange = { paymentPayeerText = it }
                        )

                        BaseOutlinedTextField(
                            label = "Payment Details (Tether)",
                            value = paymentTetherText,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            onValueChange = { paymentTetherText = it }
                        )

                        Divider(color = tintColor)

                        Box(
                            modifier = Modifier
                                .padding(16.dp)
                                .clip(AbsoluteRoundedCornerShape(15.dp))
                                .background(Color.Black.copy(0.6f))
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth()
                            ) {
                                Text(
                                    text = if (payeer_transfer_enable) "Payeer Transfer is ON" else "Payeer Transfer is OFF",
                                    color = primaryText
                                )
                                Switch(
                                    checked = payeer_transfer_enable,
                                    onCheckedChange = { payeer_transfer_enable = it }
                                )
                            }
                        }

                        Divider(color = tintColor)

                        Box(
                            modifier = Modifier
                                .padding(16.dp)
                                .clip(AbsoluteRoundedCornerShape(15.dp))
                                .background(Color.Black.copy(0.6f))
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth()
                            ) {
                                Text(
                                    text = if (enableCaptcha) "Captcha is ON" else "Captcha is OFF",
                                    color = primaryText
                                )
                                Switch(
                                    checked = enableCaptcha,
                                    onCheckedChange = { enableCaptcha = it }
                                )
                            }
                        }

                        Divider(color = tintColor)
                    }

                    SettingsType.CHANCES -> Chances(CHANCES, chanceItems)
                    SettingsType.AD_CLICKED_CHANCES -> Chances(AD_CLICK_CHANCES, adClickChances)
                    SettingsType.AD_BT_NEXT_CHANCES -> Chances(AT_BT_NEXT_CHANCES, adBtNextChances)
                    SettingsType.AD_BT_NEXT_CLICK_CHANCES -> Chances(AD_BY_NEXT_CLICK_CHANCES, adBtNextClickChances)
                    SettingsType.REWARD_60_SECONDS -> Chances(REWARD_60_SECONDS, reward60Seconds)
                }

                Button(
                    modifier = Modifier.padding(10.dp),
                    onClick = {
                        scope.launch {
                            val body = SettingDetailsAdminDto(
                                main = AppSettingDetailsAdminEntityDto(
                                    rewardedAdPrice = 0.0,
                                    rewardedAdPriceNext = 0.0,
                                    supportUrl = supportUrl,
                                    referralPercent = refLinkPercent.toIntOrNull() ?: 0,
                                    referralReward = referralReward.toDoubleOrNull() ?: 0.0,
                                    exchangeRate = rate.toDoubleOrNull() ?: 0.0,
                                    payeerTransferEnabled = payeer_transfer_enable,
                                    isCaptchaEnabled = enableCaptcha,
                                    isIpBlockingEnabled = false,
                                    maxDailyRequestSum = maxSumDayRequest.toDoubleOrNull() ?: 0.0,
                                    maxAutoRequestSum = maxSumAutoRequest.toDoubleOrNull() ?: 0.0,
                                    adViewDaysCount = countDaysAd.toLongOrNull() ?: 0L,
                                    hintDelayMs = hintDelay.toLongOrNull() ?: 0,
                                    banDurationMs = rewardedBanDurationMS.toLongOrNull() ?: 0,
                                    virtualCurrencyRate = 1.0,
                                    timerMs = timer.toLongOrNull() ?: 0,
                                    paymentText = paymentText,
                                    paymentPayeerText = paymentPayeerText,
                                    paymentTetherText = paymentTetherText
                                ),
                                appInfo = AppInfoEntityDto(
                                    applicationId = appApplicationId,
                                    version = appVersion.toIntOrNull() ?: 0,
                                    downloadUrl = appUrl,
                                    telegramChannel = telegram
                                ),
                                withdrawalLimits = withdrawalLimits.map {
                                    when(it.withdrawalMethod) {
                                        PaymentType.Yoomoney -> it.copy(minWithdrawalAmount = min_price_withdrawal_request_yoomoney.toDoubleOrNull() ?: 0.0)
                                        PaymentType.Payeer -> it.copy(minWithdrawalAmount = min_price_withdrawal_request_payeer.toDoubleOrNull() ?: 0.0)
                                        PaymentType.SBP -> it.copy(minWithdrawalAmount = min_price_withdrawal_request_sbp.toDoubleOrNull() ?: 0.0)
                                        PaymentType.PhoneNumber -> it.copy(minWithdrawalAmount = min_price_withdrawal_request_phone_number.toDoubleOrNull() ?: 0.0)
                                        PaymentType.Tether -> it.copy(minWithdrawalAmount = min_price_withdrawal_request_tether.toDoubleOrNull() ?: 0.0)
                                        else -> it
                                    }
                                },
                                adChances = chanceItems + adClickChances + adBtNextChances + adBtNextClickChances + reward60Seconds
                            )

//                            val response = mainApiService.updateAdminSettings(
//                                body = body,
//                                token = "Bearer " + userStore.getAccessToken(),
//                                adChanceUpdate = type != SettingsType.OTHER
//                            )

//                            if (response.isSuccessful) {
//                                Toast.makeText(context, "Успещно", Toast.LENGTH_SHORT).show()
//                                navController.navigateUp()
//                            }else {
//                                Toast.makeText(context, "Ошибка: ${response.code()}", Toast.LENGTH_SHORT).show()
//                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(backgroundColor = tintColor)
                ) {
                    Text(text = "Сохранить", color = primaryText)
                }


                Spacer(Modifier.height(160.dp))
            }
        }
    }
}

@Composable
private fun Chances(eventType: AdChanceEventType, chanceItems: SnapshotStateList<AdChanceEntityDto>) {
    var addMode by remember { mutableStateOf(false) }
    var value by remember { mutableStateOf("") }
    var probability by remember { mutableStateOf("") }

    if (!addMode) {
        BaseButton(text = "Добавить") {
            addMode = true
        }
    } else {
        BaseOutlinedTextField(
            label = "Эначение",
            value = value,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            onValueChange = { value = it }
        )
        BaseOutlinedTextField(
            label = "Вероятность",
            value = probability,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            onValueChange = { probability = it }
        )
        BaseButton(text = "Добавить") {
            val chance = AdChanceEntityDto(
                id = null,
                eventType = eventType,
                chanceValue = value.toDoubleOrNull() ?: 0.0,
                probability = probability.toDoubleOrNull() ?: 0.0
            )
            chanceItems.add(chance)
            addMode = false
            value = ""
            probability = ""
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    LazyRow {
        items(chanceItems) { chanceItem ->
            Card(
                modifier = Modifier
                    .padding(10.dp),
                shape = AbsoluteRoundedCornerShape(15.dp),
                backgroundColor = primaryBackground
            ) {
                Column(
                    modifier = Modifier.padding(5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Значение: ${chanceItem.chanceValue}\nВероятность: ${chanceItem.probability}",
                        color = primaryText,
                        textAlign = TextAlign.Center
                    )
                    IconButton(onClick = {
                        chanceItems.remove(chanceItem)
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
fun BaseOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Next
    ),
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .padding(5.dp)
            .fillMaxWidth(),
        singleLine = true,
        shape = AbsoluteRoundedCornerShape(15.dp),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        colors = TextFieldDefaults.outlinedTextFieldColors(
            textColor = primaryText,
            disabledTextColor = tintColor,
            backgroundColor = secondaryBackground,
            cursorColor = tintColor,
            focusedBorderColor = tintColor,
            unfocusedBorderColor = secondaryBackground,
            disabledBorderColor = secondaryBackground
        ),
        label = {
            Text(text = label, color = primaryText)
        }
    )
}