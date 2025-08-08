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
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.launch
import ru.herman.project.R
import ru.herman.project.common.getUUID
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.ui.theme.tintColor

@Composable
fun AuthScreen(
    navController: NavController,
    mainApiService: MainApiService,
    userStore: UserStore,
) {
    val context = LocalContext.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    LaunchedEffect(key1 = Unit, block = {
        delay(2000L)
        val uuid = context.getUUID()
        try {
            getInstallReferrer(
                context = context,
                onFinished = { ref ->
                    scope.launch {
                        val response = mainApiService.authenticate(uuid, ref)
                        if (response.isSuccessful) {
                            userStore.saveAccessToken(response.body()!!.accessToken)
                            navController.navigate("MockMainScreen")
                        } else {
                            errorMessage =
                                response.code().toString() + "-" + response.errorBody().toString()
                            isError = true
                        }
                    }
                }
            )
        }catch (_: Exception){}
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
    onFinished: (String?) -> Unit,
) {
    val referrerClient = InstallReferrerClient.newBuilder(context).build()
    referrerClient.startConnection(object : InstallReferrerStateListener {
        override fun onInstallReferrerSetupFinished(responseCode: Int) {
            when (responseCode) {
                InstallReferrerClient.InstallReferrerResponse.OK -> {
                    val response: ReferrerDetails = referrerClient.installReferrer
                    val referrer = response.installReferrer.trim()

                    Toast.makeText(context, referrer, Toast.LENGTH_SHORT).show()

                    onFinished(referrer.ifEmpty { null })
                }

                InstallReferrerClient.InstallReferrerResponse.FEATURE_NOT_SUPPORTED -> {
                    onFinished(null)
                }

                InstallReferrerClient.InstallReferrerResponse.SERVICE_UNAVAILABLE -> {
                    onFinished(null)
                }
            }
        }

        override fun onInstallReferrerServiceDisconnected() {
            onFinished(null)
        }
    })
}