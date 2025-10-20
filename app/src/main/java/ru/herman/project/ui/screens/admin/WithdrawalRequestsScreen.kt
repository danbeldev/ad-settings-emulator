package ru.herman.project.ui.screens.admin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.AlertDialog
import androidx.compose.material.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.items
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.joda.time.DateTime
import ru.herman.project.R
import ru.herman.project.common.RootUtils.setClipboard
import ru.herman.project.common.openBrowser
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.PaymentEntityDto
import ru.herman.project.data.network.main.PaymentStatus
import ru.herman.project.data.network.main.SettingDetailsAdminDto
import ru.herman.project.ui.screens.greenMoney.outputFormatter
import ru.herman.project.ui.theme.primaryBackground
import ru.herman.project.ui.theme.primaryText
import ru.herman.project.ui.theme.secondaryBackground
import ru.herman.project.ui.theme.tintColor

@Composable
fun WithdrawalRequestsScreen(
    paymentStatus: PaymentStatus,
    mainApiService: MainApiService,
    userStore: UserStore,
) {
    val context = LocalContext.current

    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val screenHeightDp = LocalConfiguration.current.screenHeightDp + 50

    val scope = rememberCoroutineScope()
    var adminSettings by remember { mutableStateOf<SettingDetailsAdminDto?>(null) }
    var deleteWithdrawalRequest by remember { mutableStateOf<PaymentEntityDto?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val viewModel = remember {
        ViewModelProvider(
            ViewModelStore(),
            PaymentViewModelFactory(mainApiService, userStore, paymentStatus)
        )[PaymentViewModel::class.java]
    }

    val withdrawalRequests =  viewModel.paymentsFlow.collectAsLazyPagingItems()

    LaunchedEffect(Unit, block = {
//        mainApiService.getAdminSettings("Bearer " + userStore.getAccessToken()).body()?.let { settings ->
//            adminSettings = settings
//        }
    })

    if (deleteWithdrawalRequest != null) {
        DeleteWithdrawalRequestAlertDialog(
            mes = deleteWithdrawalRequest?.message ?: "",
            onDismissRequest = {
                deleteWithdrawalRequest = null
            },
            confirm = { status, message ->
                scope.launch {
//                    val response = mainApiService.updatePaymentStatus(
//                        deleteWithdrawalRequest!!.id,
//                        status,
//                        message,
//                        "Bearer ${userStore.getAccessToken()}"
//                    )
//                    if (response.isSuccessful) {
//                        if (paymentStatus != status && deleteWithdrawalRequest != null) {
//                            withdrawalRequests.remove(deleteWithdrawalRequest)
//                        }

//                        deleteWithdrawalRequest = null
//                        Toast.makeText(context, "Успешно", Toast.LENGTH_SHORT).show()
//                    } else {
//                        withContext(Dispatchers.Main) {
//                            Toast.makeText(
//                                context,
//                                "Ошибка: ${response.code()}",
//                                Toast.LENGTH_SHORT
//                            ).show()
//                        }
//                    }
                }
            }
        )
    }

    Surface {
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

        LazyColumn(modifier = Modifier.fillMaxSize()) {

            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = tintColor)
                    }
                }
            }

            items(withdrawalRequests) { item ->
                if (item == null) return@items
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = primaryBackground
                    ),
                    shape = AbsoluteRoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
                    Column {

                        Text(
                            text = item.paymentType.title,
                            fontWeight = FontWeight.W900,
                            fontSize = 20.sp,
                            modifier = Modifier
                                .padding(10.dp)
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            color = tintColor
                        )

                        Divider(color = tintColor)

                        item.message?.let {

                            Text(
                                text = it,
                                fontWeight = FontWeight.W900,
                                textAlign = TextAlign.Center,
                                color = tintColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            )

                            Divider(color = tintColor)
                        }

                        Text(
                            text = "Индификатор : ${item.id}",
                            color = primaryText,
                            modifier = Modifier
                                .padding(5.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures(onLongPress = {
                                        setClipboard(context, item.id.toString())
                                    })
                                }
                        )

                        Text(
                            text = "Индификатор пользователя : ${item.user.id}",
                            color = primaryText,
                            modifier = Modifier
                                .padding(5.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures(onLongPress = {
                                        setClipboard(context, item.user.id.toString())
                                    })
                                }
                        )

                        Text(
                            text = "DeviceId : ${item.user.deviceId}",
                            color = primaryText,
                            modifier = Modifier
                                .padding(5.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures(onLongPress = {
                                        setClipboard(context, item.user.deviceId)
                                    })
                                }
                        )

                        Text(
                            text = "Номер : ${item.transactionNumber}",
                            color = primaryText,
                            modifier = Modifier
                                .padding(5.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures(onLongPress = {
                                        setClipboard(context, item.transactionNumber.toString())
                                    })
                                }
                        )

                        Text(
                            text = "Детали : ${item.paymentDetails}",
                            color = primaryText,
                            modifier = Modifier
                                .padding(5.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures(onLongPress = {
                                        setClipboard(context, item.paymentDetails.toString())
                                    })
                                })

                        Text(
                            text = "Эмулятор : ${if (item.isEmulator) "Да" else "Нет"}",
                            color = primaryText,
                            modifier = Modifier
                                .padding(5.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures(onLongPress = {
                                        setClipboard(context, item.isEmulator.toString())
                                    })
                                }
                        )

                        Text(
                            text = "Vpn : ${if (item.isVpnUsed) "Да" else "Нет"}",
                            color = primaryText,
                            modifier = Modifier
                                .padding(5.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures(onLongPress = {
                                        setClipboard(context, item.isVpnUsed.toString())
                                    })
                                }
                        )

                        item.isDeviceRooted.let { isDeviceRooted ->
                            Text(
                                text = "Root : ${if (isDeviceRooted) "Да" else "Нет"}",
                                color = primaryText,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            setClipboard(context, isDeviceRooted.toString())
                                        })
                                    }
                            )
                        }

                        item.cpuModel?.let { cpuName ->
                            Text(
                                text = "CPU: $cpuName",
                                color = primaryText,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            setClipboard(context, cpuName)
                                        })
                                    }
                            )
                        }

                        item.cpuCoreCount?.let { numberOfCores ->
                            Text(
                                text = "CPU Ядер: $numberOfCores",
                                color = primaryText,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            setClipboard(context, numberOfCores.toString())
                                        })
                                    }
                            )
                        }

                        item.totalRamSize?.let { totalRam ->
                            Text(
                                text = "RAM: $totalRam",
                                color = primaryText,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            setClipboard(context, totalRam)
                                        })
                                    }
                            )
                        }

                        item.ipv4Address?.let { iPv4 ->
                            Text(
                                text = "IPv4 : $iPv4",
                                color = primaryText,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            setClipboard(context, iPv4)
                                        })
                                    }
                            )
                        }

                        item.ipv6Address?.let { iPv6 ->
                            Text(
                                text = "IPv6 : $iPv6",
                                color = primaryText,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            setClipboard(context, iPv6)
                                        })
                                    }
                            )
                        }

                        item.publicIpAddress?.let { publicIp ->
                            Text(
                                text = "Public IP : $publicIp",
                                color = primaryText,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            setClipboard(context, publicIp)
                                        })
                                    }
                            )
                        }

                        item.deviceModel?.let { deviceName ->
                            Text(
                                text = "Имя устройства : $deviceName",
                                color = primaryText,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            setClipboard(context, deviceName)
                                        })
                                    }
                            )
                        }

                        item.androidOsVersion?.let { androidVersion ->
                            Text(
                                text = "Версия Android : $androidVersion",
                                color = primaryText,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            setClipboard(context, androidVersion)
                                        })
                                    }
                            )
                        }

                        InfoText(
                            label = "Количество обновлений статуса",
                            value = item.onlineUpdateCount.toString(),
                            context = context
                        )

                        InfoText(
                            label = "Время в онлайне",
                            value = formatDuration(item.totalOnlineSeconds),
                            context = context
                        )

                        InfoText(
                            label = "Последний раз в онлайне",
                            value = outputFormatter.print(DateTime(item.lastOnlineAt)),
                            context = context
                        )

                        InfoText(
                            label = "Последний раз в офлайне",
                            value = outputFormatter.print(DateTime(item.lastOfflineAt)),
                            context = context
                        )

                        Text(
                            text = "Количество рекламы ${item.adViewCount}",
                            color = tintColor,
                            fontWeight = FontWeight.W900,
                            textAlign = TextAlign.Center,
                            fontSize = 22.sp,
                            modifier = Modifier
                                .padding(5.dp)
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    detectTapGestures(onLongPress = {
                                        setClipboard(context, item.adViewCount.toString())
                                    })
                                }
                        )

                        Text(
                            text = "Реферал: ${item.referralBonus}",
                            color = tintColor,
                            fontWeight = FontWeight.W900,
                            textAlign = TextAlign.Center,
                            fontSize = 22.sp,
                            modifier = Modifier
                                .padding(5.dp)
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    detectTapGestures(onLongPress = {
                                        setClipboard(context, item.referralBonus.toString())
                                    })
                                }
                        )

                        adminSettings?.let {
                            Text(
                                text = "${item.paymentAmount * (it.main?.exchangeRate ?: 1.0)} ₽",
                                color = tintColor,
                                fontWeight = FontWeight.W900,
                                textAlign = TextAlign.Center,
                                fontSize = 22.sp,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .fillMaxWidth()
                                    .pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            setClipboard(context, item.paymentAmount.toString())
                                        })
                                    }
                            )
                        }

                        Text(
                            text = "${item.paymentAmount} (баллы)",
                            color = tintColor,
                            fontWeight = FontWeight.W900,
                            textAlign = TextAlign.Center,
                            fontSize = 22.sp,
                            modifier = Modifier
                                .padding(5.dp)
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    detectTapGestures(onLongPress = {
                                        setClipboard(context, item.paymentAmount.toString())
                                    })
                                }
                        )

                        if (item.isAutoWithdrawal) {
                            Text(
                                text = "Оплачено через Payeer",
                                color = tintColor,
                                fontWeight = FontWeight.W900,
                                textAlign = TextAlign.Center,
                                fontSize = 22.sp,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .fillMaxWidth()
                                    .pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            setClipboard(context, item.isAutoWithdrawal.toString())
                                        })
                                    }
                            )
                        }

                        if (item.isFraudSuspected) {
                            Text(
                                text = "Подозрение",
                                color = tintColor,
                                fontWeight = FontWeight.W900,
                                textAlign = TextAlign.Center,
                                fontSize = 22.sp,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .fillMaxWidth()
                                    .pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            setClipboard(context, item.isFraudSuspected.toString())
                                        })
                                    }
                            )
                        }

                        Text(
                            text = outputFormatter.print(DateTime(item.createdAt)),
                            color = primaryText,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .padding(5.dp)
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    detectTapGestures(onLongPress = {
                                        setClipboard(context, item.createdAt.toString())
                                    })
                                }
                        )

                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(5.dp),
                            onClick = {
                                context.openBrowser("https://check-host.net/ip-info?host=${item.publicIpAddress}&csrf_token=c977db0197da60c48b22006acf5eb889545dac33")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tintColor
                            )
                        ) {
                            Text(text = "Подробная информация", color = primaryText)
                        }

                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(5.dp),
                            onClick = {
                                if (viewModel.userId.value == null)
                                    viewModel.setUserId(item.user.id)
                                else
                                    viewModel.setUserId(null)

                                Toast.makeText(context, "Загрузка...", Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tintColor
                            )
                        ) {
                            Text(
                                text = if (viewModel.userId.value == null)
                                    "Другие заявки пользователя"
                                else
                                    "Все заявки",
                                color = primaryText
                            )
                        }

                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(5.dp),
                            onClick = {
                                deleteWithdrawalRequest = item
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tintColor
                            )
                        ) {
                            Text(text = "Сменить статус", color = primaryText)
                        }
                    }
                }
            }

            if (withdrawalRequests.loadState.append is LoadState.Loading) {
                item {
                    androidx.compose.material.CircularProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        color = MaterialTheme.colors.primary
                    )
                }
            }

            if (withdrawalRequests.loadState.refresh is LoadState.Error) {
                val error = withdrawalRequests.loadState.refresh as LoadState.Error
                item {
                    androidx.compose.material.Text(
                        text = "Ошибка: ${error.error.localizedMessage}",
                        color = Color.Red,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            item {
                Spacer(Modifier.height(80.dp))
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeleteWithdrawalRequestAlertDialog(
    mes: String,
    onDismissRequest: () -> Unit,
    confirm: (PaymentStatus, String?) -> Unit,
) {
    var message by remember { mutableStateOf("") }

    LaunchedEffect(key1 = Unit, block = {
        message = mes
    })

    AlertDialog(
        backgroundColor = primaryBackground,
        shape = AbsoluteRoundedCornerShape(15.dp),
        modifier = Modifier.border(3.dp, tintColor, AbsoluteRoundedCornerShape(15.dp)),
        onDismissRequest = onDismissRequest,
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    modifier = Modifier.padding(5.dp),
                    shape = AbsoluteRoundedCornerShape(15.dp),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedTextColor = primaryText,
                        unfocusedTextColor = primaryText,
                        disabledTextColor = tintColor,
                        containerColor = secondaryBackground,
                        cursorColor = tintColor,
                        focusedBorderColor = tintColor,
                        unfocusedBorderColor = secondaryBackground,
                        disabledBorderColor = secondaryBackground
                    ),
                    label = {
                        Text(text = "Сообщение", color = primaryText)
                    }
                )
            }
        },
        buttons = {
            PaymentStatus.entries.forEach {
                OutlinedButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                    onClick = { confirm(it, message.ifEmpty { null }) },
                    shape = AbsoluteRoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Сменить статус на '${it.adminTitle}'",
                        textAlign = TextAlign.Center,
                        color = tintColor
                    )
                }
            }
        }
    )
}

@Composable
fun InfoText(label: String, value: String, context: Context) {
    Text(
        text = "$label: ${if (value == "null") "-" else value}",
        color = primaryText,
        modifier = Modifier
            .padding(5.dp)
            .pointerInput(Unit) {
                detectTapGestures(onLongPress = {
                    setClipboard(context, value)
                })
            }
    )
}

fun formatDuration(seconds: Long?): String {
    seconds ?: return "-"
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return String.format("%02d:%02d:%02d", h, m, s)
}