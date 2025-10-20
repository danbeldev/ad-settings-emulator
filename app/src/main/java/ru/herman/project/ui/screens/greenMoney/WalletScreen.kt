package ru.herman.project.ui.screens.greenMoney

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardDoubleArrowLeft
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.herman.project.R
import ru.herman.project.common.RootUtils
import ru.herman.project.common.emulator.api.EmulatorApi
import ru.herman.project.common.toPlainString
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.main.AppSettingEntityDto
import ru.herman.project.data.network.main.CreatePaymentParams
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.PaymentType
import ru.herman.project.data.network.main.UserEntityDto
import ru.herman.project.ui.theme.secondaryBackground
import ru.herman.project.ui.theme.tintColor

data class Field(
    val label: String,
    val keyboardType: KeyboardType = KeyboardType.Text
)

// P1122756701
private fun Context.getNumber(): String {
    return this.getSharedPreferences("wallets", Context.MODE_PRIVATE)
        .getString("number", "") ?: ""
}

private fun Context.setNumber(value: String) {
    getSharedPreferences("wallets", Context.MODE_PRIVATE).edit {
        putString("number", value)
    }
}

@Composable
fun Wallets(
    mainApiService: MainApiService,
    userStore: UserStore,
    appSetting: AppSettingEntityDto,
    navController: NavController
) {
    val context = LocalContext.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    val scope = rememberCoroutineScope()
    var user by remember { mutableStateOf<UserEntityDto?>(null) }
    var balance by remember { mutableDoubleStateOf(EmulatorApi.getBalance().toDouble()) }
    var type by remember { mutableStateOf<PaymentType?>(null) }

    Box {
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

        if (type != null) {
            val minSum = appSetting.withdrawalLimits.first { it.withdrawalMethod == type }.minWithdrawalAmount
            val isWithdrawEnabled = balance >= minSum
            var number by remember { mutableStateOf(context.getNumber()) }
            var isLoading by remember { mutableStateOf(false) }

            AlertDialog(
                containerColor = Color(0xFF1B1B1B),
                shape = AbsoluteRoundedCornerShape(80.dp),
                onDismissRequest = { type = null },
                title = {
                    Text(
                        text = if (type == PaymentType.Payeer) appSetting.paymentPayeerText else appSetting.paymentTetherText,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                text = {
                    if (isWithdrawEnabled) {
                        TextField(
                            value = number,
                            onValueChange = { number = it },
                            shape = AbsoluteRoundedCornerShape(22.dp),
                            label = {
                                androidx.compose.material3.Text(
                                    text = context.getString(R.string.enter_wallet_number),
                                    color = Color.Black
                                )
                            }
                        )
                    } else {
                        androidx.compose.material3.Text(
                            text = context.getString(R.string.minimum_withdrawal_amount, minSum),
                            color = Color(0xFFF44336),
                            style = MaterialTheme.typography.subtitle1,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                },
                confirmButton = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Button(
                            shape = AbsoluteRoundedCornerShape(14.dp),
                            enabled = isWithdrawEnabled && !isLoading && number.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = tintColor
                            ),
                            onClick = {
                                scope.launch {
                                    isLoading = true
                                    context.setNumber(number)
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
                                        paymentType = type!!,
                                        transactionNumber = number, //number
                                        paymentDetails = ""
                                    )

                                    val response = mainApiService.createPayment(
                                        EmulatorApi.getBalance().toDouble(),
                                        params = params,
                                        token = "Bearer " + userStore.getAccessToken()
                                    )
                                    if (!response.isSuccessful) {
                                        withContext(Dispatchers.Main) {
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.error_with_code, response.code()),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    } else {
                                        isLoading = false

                                        withContext(Dispatchers.Main) {
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.request_sent_success),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        balance = 0.0
                                        EmulatorApi.clear()
                                        navController.navigateUp()
                                    }
                                }
                            }
                        ) {
                            androidx.compose.material3.Text(
                                text = context.getString(R.string.get),
                                color = Color.White
                            )
                        }
                    }
                }
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(26.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                IconButton(onClick = {
                    navController.navigateUp()
                }) {
                    Icon(
                        imageVector = Icons.Default.KeyboardDoubleArrowLeft,
                        contentDescription = null,
                        tint = tintColor,
                        modifier = Modifier.size(35.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))


            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.background(Color.Black.copy(0.5f), CircleShape)
                ) {
                    androidx.compose.material3.Text(
                        modifier = Modifier.padding(14.dp),
                        fontSize = 28.sp,
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White)) {
                                append("${balance.toPlainString()} ")
                            }

                            withStyle(SpanStyle(color = tintColor)) {
                                append("$")
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(100.dp))

            Text(
                text = appSetting.paymentText,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                WalletCard(
                    type = PaymentType.Payeer,
                    onClick = { type = it }
                )
            }
        }
    }


}

@Composable
fun WalletCard(
    type: PaymentType,
    onClick: (PaymentType) -> Unit
) {
    Box(
        modifier = Modifier.background(Color.Black.copy(0.6f), AbsoluteRoundedCornerShape(10.dp))
    ) {
        Image(
            painterResource(type.icon),
            contentDescription = null,
            modifier = Modifier
                .height(60.dp)
                .width(240.dp)
                .padding(10.dp)
                .clickable { onClick(type) },
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun MainTopBar(
    modifier: Modifier = Modifier,
    text: String,
    onBack: () -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BackButton(
            onClick = onBack
        )

        Spacer(Modifier.width(30.dp))

        Text(
            text = text,
            fontWeight = FontWeight.W900,
            fontSize = 22.sp,
            color = Color.White
        )
    }
}

@Composable
fun BackButton(
    color: Color = tintColor,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .size(35.dp)
                .clip(CircleShape)
                .background(color)
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardDoubleArrowLeft,
                contentDescription = null,
                modifier = Modifier.padding(5.dp),
                tint = Color.White
            )
        }
    }
}