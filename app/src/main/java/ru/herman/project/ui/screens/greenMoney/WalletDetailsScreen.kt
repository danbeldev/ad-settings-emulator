package ru.herman.project.ui.screens.greenMoney

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.herman.project.common.RootUtils
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.firebase.withdrawalRequest.WithdrawalRequestDataStore
import ru.herman.project.data.network.main.CreatePaymentParams
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.PaymentType
import ru.herman.project.ui.theme.tintColor

private const val AD_ID_WR_MANAGER = "WR_M_V1"

@Composable
fun WalletDetailsScreen(
    balance: Double,
    minSum: Double,
    type: PaymentType,
    mainApiService: MainApiService,
    userStore: UserStore,
    onBack: () -> Unit,
    onClearBalance: () -> Unit
) {
    val context = LocalContext.current

    val isWithdrawEnabled = balance >= minSum

//    val wrManager = remember { WRManager(BAN_DURATION_MS = utils.rewardedBanDurationMS) }
    var isBanned by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
//    val requestManager = remember { RequestManager(utils.maxSumDayRequest) }
    val withdrawalRequestDataStore = remember { WithdrawalRequestDataStore() }

    var number by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

//    LaunchedEffect(Unit) {
//        isBanned = wrManager.isBanned()
//    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))

            // Баланс
            BalanceCard(
                balance = balance
            )

            Spacer(Modifier.height(25.dp))

            if (type != PaymentType.Payeer) {
                Icon(
                    painter = painterResource(type.icon),
                    contentDescription = null,
                    tint = type.tintColor,
                    modifier = Modifier.size(64.dp)
                )
            } else {
                Image(
                    painter = painterResource(type.icon),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp)
                )
            }

            Text(
                text = type.title,
                style = MaterialTheme.typography.h5,
                color = type.tintColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )

            if (isWithdrawEnabled) {
                // Секция выбора суммы
            } else if (isBanned) {
                var timeUntilBanEnds by remember { mutableStateOf("") }

//                LaunchedEffect(Unit) {
//                    timeUntilBanEnds = wrManager.getTimeUntilBanEnds().toString()
//                }

                Text(
                    text = timeUntilBanEnds,
                    color = Color(0xFFF44336),
                    style = MaterialTheme.typography.subtitle1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                Text(
                    text = "Минимальная сумма для вывода: ${"%.2f".format(minSum)} ₽",
                    color = Color(0xFFF44336),
                    style = MaterialTheme.typography.subtitle1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Поля ввода
            if (isWithdrawEnabled) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    type.fields.forEachIndexed { _, field ->
                        OutlinedTextField(
                            value = if (field.label == "Номер") number else details,
                            onValueChange = {
                                if (field.label == "Номер") {
                                    number = it
                                } else {
                                    details = it
                                }
                            },
                            label = { Text(text = field.label, color = Color(0xFF748BAD)) },
                            keyboardOptions = KeyboardOptions(keyboardType = field.keyboardType),
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                textColor = Color.White,
                                cursorColor = Color.White,
                                focusedBorderColor = tintColor,
                                unfocusedBorderColor = Color(0xFF748BAD),
                                backgroundColor = Color(0xFF2A3B5F)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Кнопка "Вывести"
            Button(
                onClick = {
                    isLoading = true
                    RootUtils.getPublicIP { publicIp ->
                        val params = CreatePaymentParams(
                            isVpnUsed = RootUtils.vpn(),
                            isEmulator = RootUtils.isProbablyRunningOnEmulator,
                            ipv4Address = RootUtils.getIPAddress(true),
                            ipv6Address = RootUtils.getIPAddress(false),
                            deviceModel = RootUtils.getDeviceName(),
                            androidOsVersion = RootUtils.getAndroidVersion(),
                            cpuModel = RootUtils.getCpuName(),
                            totalRamSize = RootUtils.getTotalRAM(context),
                            cpuCoreCount = RootUtils.getNumberOfCores(),
                            isDeviceRooted = RootUtils.isDeviceRooted(),
                            paymentType = type,
                            transactionNumber = number,
                            paymentDetails = details
                        )

                        val response = mainApiService.createPayment(params, "Bearer " + userStore.getAccessToken())
                        if (!response.isSuccessful) {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, "Ошибка: ${response.code()}", Toast.LENGTH_SHORT).show()
                            }
                        }else {
                            isBanned = true
                            isLoading = false

                            withContext(Dispatchers.Main) {
                                Toast.makeText(
                                    context,
                                    "Заявка была отправлена",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            onClearBalance()
                            onBack()
                        }
                    }
                },
                enabled = isWithdrawEnabled && !isBanned && !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = if (isWithdrawEnabled && !isBanned && !isLoading) tintColor else Color(
                        0xFF748BAD
                    )
                ),
                shape = AbsoluteRoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Вывести",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            Spacer(Modifier.height(80.dp))
        }
    }
}