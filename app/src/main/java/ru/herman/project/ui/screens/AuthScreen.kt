package ru.herman.project.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import com.android.installreferrer.api.ReferrerDetails
import kotlinx.coroutines.delay
import ru.herman.project.R
import ru.herman.project.common.getUUID
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.firebase.referral_link.ReferralLinkDataStore
import ru.herman.project.data.firebase.user.model.User
import ru.herman.project.data.firebase.utils.model.Utils
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.ui.theme.tintColor

@Composable
fun AuthScreen(
    navController: NavController,
    mainApiService: MainApiService,
    userStore: UserStore
) {
    val context = LocalContext.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    LaunchedEffect(key1 = Unit, block = {
        delay(2000L)
        val uuid = context.getUUID()
        val response = mainApiService.authenticate(uuid)
        if (response.isSuccessful) {
            userStore.saveAccessToken(response.body()!!.accessToken)
            navController.navigate("Main")
        }else {
            errorMessage = response.code().toString() + "-" + response.errorBody().toString()
            isError = true
        }

//        authDataStore.registration(
//            email = "$uuid@yandex.ru",
//            password = uuid,
//            onSuccess = {
//                UserDataStore().getSingle { user ->
//                    getInstallReferrer(context, user, utils, ReferralLinkDataStore()) {
//                        navController.navigate("Main")
//                    }
//                }
//            },
//            onError = { it ->
//                errorMessage = "registration: $it"
//                authDataStore.signIn(
//                    email = "$uuid@yandex.ru",
//                    password = uuid,
//                    onSuccess = {
//                        navController.navigate("Main")
//                    },
//                    onError = {
//                        errorMessage = "auth: $it"
//                        isError = true
//                    }
//                )
//            }
//        )
    })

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

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isError) {
            Text(
                text = errorMessage,
                color = Color.Red,
                fontWeight = FontWeight.W900
            )
        } else {
            CircularProgressIndicator(color = tintColor)
        }
    }
}

private fun getInstallReferrer(
    context: Context,
    user: User,
    utils: Utils,
    referralLinkDataStore: ReferralLinkDataStore,
    onFinished: () -> Unit
) {
    val referrerClient = InstallReferrerClient.newBuilder(context).build()
    referrerClient.startConnection(object : InstallReferrerStateListener {
        override fun onInstallReferrerSetupFinished(responseCode: Int) {
            when (responseCode) {
                InstallReferrerClient.InstallReferrerResponse.OK -> {
                    val response: ReferrerDetails = referrerClient.installReferrer
                    val referrer = response.installReferrer

                    Toast.makeText(context, referrer, Toast.LENGTH_SHORT).show()

                    if (referrer == user.referralLink) {
                        Toast.makeText(context, "You cannot use your referral", Toast.LENGTH_SHORT)
                            .show()
                        onFinished()
                        return
                    }

                    referralLinkDataStore.get(referrer.trim(),
                        onSuccess = {
                            referralLinkDataStore.referralReward(utils.referralReward) {
                                onFinished()
                            }
                        },
                        onFailed = {
                            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                            onFinished()
                        }
                    )
                }

                InstallReferrerClient.InstallReferrerResponse.FEATURE_NOT_SUPPORTED -> {
                    Toast.makeText(context, "not supported", Toast.LENGTH_SHORT).show()
                }

                InstallReferrerClient.InstallReferrerResponse.SERVICE_UNAVAILABLE -> {
                    Toast.makeText(context, "unavailable", Toast.LENGTH_SHORT).show()
                }
            }
        }

        override fun onInstallReferrerServiceDisconnected() {
            Toast.makeText(context, "Referrer Service Disconnected", Toast.LENGTH_SHORT).show()
            // Соединение потеряно, попробуйте повторно подключиться
        }
    })
}