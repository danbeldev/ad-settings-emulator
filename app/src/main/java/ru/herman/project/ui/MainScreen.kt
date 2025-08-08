package ru.herman.project.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.graphics.scale
import androidx.navigation.NavController
import ru.herman.project.R
import ru.herman.project.data.Ad
import ru.herman.project.data.ad.cas.BannerCas
import ru.herman.project.data.ad.cas.CasManager
import ru.herman.project.ui.screens.view.BaseLottieAnimation
import ru.herman.project.ui.screens.view.LottieAnimationType
import ru.herman.project.ui.theme.tintColor

enum class AdModeType {
    DISABLE,
    ENABLED,
    ADMIN
}

fun Context.getEnableAdMode(): AdModeType {
    return AdModeType.valueOf(
        getSharedPreferences("user", Context.MODE_PRIVATE)
            .getString("enable_ad_mode_v1", AdModeType.DISABLE.name) ?: AdModeType.DISABLE.name
    )
}

fun Context.setEnableAdMode(value: AdModeType) {
    getSharedPreferences("user", Context.MODE_PRIVATE)
        .edit {
            putString("enable_ad_mode_v1", value.name)
        }
}

enum class AdRewardType {
    PLANE,
    APP,
    AD_ID;

    fun reward(context: Context) {
        val intent = when (this) {
            PLANE -> Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
            APP -> Intent(Settings.ACTION_APPLICATION_SETTINGS)
            AD_ID -> Intent("com.google.android.gms.settings.ADS_PRIVACY")
        }

        context.startActivity(intent)
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MockMainScreen(
    navController: NavController,
    casManager: CasManager,
) {
    val context = LocalContext.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp + 10
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    var switch by remember { mutableStateOf(false) }
    var dialogEnabledAdmin by remember { mutableStateOf(false) }
    var code by remember { mutableStateOf("") }

    var adRewardType by remember { mutableStateOf<AdRewardType?>(null) }

    var adminMode by remember { mutableStateOf(false) }

    val ad = remember {
        Ad(
            context,
            casManager,
            onReward = {
                adRewardType?.reward(context)
                adRewardType = null
            },
            closed = {
                adRewardType?.reward(context)
                adRewardType = null
            }
        )
    }

    LaunchedEffect(switch) {
        if (switch) {
            if (context.getEnableAdMode() == AdModeType.ENABLED)
                navController.navigate("Main")
            else
                dialogEnabledAdmin = true
        }
    }

    if (dialogEnabledAdmin) {
        AlertDialog(
            onDismissRequest = {
                dialogEnabledAdmin = false
                switch = false
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Для того что бы получить администратора введите промокод"
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = code,
                        shape = AbsoluteRoundedCornerShape(15.dp),
                        label = {
                            Text(
                                text = "Промокод"
                            )
                        },
                        onValueChange = {
                            code = it
                        }
                    )

                    Spacer(Modifier.height(10.dp))

                    Button(
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tintColor
                        ),
                        onClick = {
                            if (code == "Admin-1") {
                                adminMode = true
                                dialogEnabledAdmin = false
                            } else if (code == "0987") {
                                context.setEnableAdMode(AdModeType.ENABLED)
                                dialogEnabledAdmin = false
                                navController.navigate("Main")
                            } else {
                                Toast.makeText(context, "Неверный код", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Text(text = "Отправить", color = Color.White)
                    }
                }
            },
            confirmButton = {

            }
        )
    }

    if (adRewardType != null) {
        AlertDialog(
            onDismissRequest = {
                adRewardType = null
            },
            text = {
                Text(
                    text = "Для того что бы воспользоваться функцией, посмотри рекламу"
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tintColor
                    ),
                    onClick = {
                        ad.showInternal()
                    }
                ) {
                    Text(
                        text = "Продолжить",
                        color = Color.White
                    )
                }
            }
        )
    }

    Image(
        bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.main_background)
            .scale(screenWidthDp, screenHeightDp, false).asImageBitmap(),
        contentDescription = null,
        modifier = Modifier.size(
            width = screenWidthDp.dp,
            height = screenHeightDp.dp
        ),
        contentScale = ContentScale.Crop
    )

    Scaffold(
        containerColor = Color.Transparent
    ) {
        Box {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(15.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Switch(
                        checked = switch,
                        onCheckedChange = {
                            switch = it
                        }
                    )

                    Spacer(modifier = Modifier.width(10.dp))
                }

                BaseLottieAnimation(
                    type = LottieAnimationType.START,
                    modifier = Modifier
                        .padding(5.dp)
                        .size(150.dp)
                )

                MainButton(text = "Добро пожаловать в настройки телефона") {}

                Spacer(Modifier.height(80.dp))

                MainButton(text = "Режим полёта") {
                    if (!adminMode)
                        adRewardType = AdRewardType.PLANE
                    else
                        AdRewardType.PLANE.reward(context)
                }

                MainButton(text = "Приложения") {
                    if (!adminMode)
                        adRewardType = AdRewardType.APP
                    else
                        AdRewardType.APP.reward(context)
                }

                MainButton(text = "Сбросить рекламный идентификатор") {
                    if (!adminMode)
                        adRewardType = AdRewardType.AD_ID
                    else
                        AdRewardType.AD_ID.reward(context)
                }
            }

            BannerCas(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            )
        }

    }
}

@Composable
fun MainButton(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(5.dp)
            .background(Color.Black.copy(0.6f), AbsoluteRoundedCornerShape(15.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = text,
            color = Color.White,
            modifier = Modifier.padding(10.dp),
            textAlign = TextAlign.Center
        )
    }
}