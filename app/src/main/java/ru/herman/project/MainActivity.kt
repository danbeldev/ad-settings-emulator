package ru.herman.project

import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.ironsource.mediationsdk.IronSource
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import ru.herman.project.common.AdIdManager
import ru.herman.project.common.ConnectivityReceiver
import ru.herman.project.common.RootUtils.checkAdIdAndBan
import ru.herman.project.common.RootUtils.vpn
import ru.herman.project.common.getUUID
import ru.herman.project.data.ad.cas.CasManager
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.firebase.utils.UtilsDataStore
import ru.herman.project.data.firebase.utils.model.Utils
import ru.herman.project.data.network.ApiInterceptor
import ru.herman.project.data.network.main.AppSettingEntityDto
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.ui.screens.AuthScreen
import ru.herman.project.ui.screens.IpBanScreen
import ru.herman.project.ui.screens.NotificationScreen
import ru.herman.project.ui.screens.UpdateAppScreen
import ru.herman.project.ui.screens.admin.AdminScreen
import ru.herman.project.ui.screens.admin.SettingsScreen
import ru.herman.project.ui.screens.admin.UsersScreen
import ru.herman.project.ui.screens.admin.WithdrawalRequestsScreen
import ru.herman.project.ui.screens.link.CreateLinkScreen
import ru.herman.project.ui.screens.link.LinksScreen
import ru.herman.project.ui.screens.question.CreateQuestionScreen
import ru.herman.project.ui.screens.question.QuestionDetailsScreen
import ru.herman.project.ui.screens.question.QuestionsScreen
import ru.herman.project.ui.theme.HermanProjectTheme
import ru.herman.project.ui.theme.tintColor

/**
 * Payeer, Perfect money
 * ironSource, Liftoff, Pangle App, chartboot, appodeal
 * привязка приложения к устройству.
 * Безопасность: vpn, proxy, сброс рекламного ID, бан на 12 часов.
 * реферальная ссылка
 * Примеры случайной сложности, внизу панель с кнопками кошелек, меню, реферальная ссылка, поддержка, опросы.
 * опросы
 * валюта
 * */
class MainActivity : ComponentActivity() {

    private var connectivityReceiver: ConnectivityReceiver? = null

    private val mainApiService = Retrofit.Builder()
        .baseUrl("https://api.matstart.ru")
        .addConverterFactory(GsonConverterFactory.create())
        .client(
            OkHttpClient.Builder()
                .addInterceptor(ApiInterceptor())
                .build()
        )
        .build()
        .create<MainApiService>()

    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val navController = rememberNavController()

            var vpnTime by remember { mutableStateOf(false) }
            var utils by remember { mutableStateOf<Utils?>(null) }
            var appSetting by remember { mutableStateOf<AppSettingEntityDto?>(null) }
            val adIdManager = remember { AdIdManager(this) }
            val casManager = remember { CasManager(this) }
            val userStore = remember { UserStore(this) }

            LaunchedEffect(key1 = Unit) {
                Log.e("getUUID", getUUID())
                connectivityReceiver = ConnectivityReceiver { isConnected ->
                    if (!isConnected) {
                        navController.navigate("NoInternetScreen") {
                            popUpTo("NoInternetScreen") { inclusive = true } // Clear the back stack
                        }
                    }
                }

                registerReceiver(
                    connectivityReceiver,
                    IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
                )

                if (checkAdIdAndBan(this@MainActivity, adIdManager)) {
                    navController.navigate("block")
                }
                appSetting = mainApiService.getAppSettings().body()
//                if (appSetting != null && BuildConfig.VERSION_CODE < appSetting!!.appInfo.version || BuildConfig.APPLICATION_ID != appSetting!!.appInfo.applicationId) {
//                    navController.navigate("update_app")
//                }
                UtilsDataStore().get(onSuccess = {
                    utils = it
                })
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val permissionState =
                    rememberPermissionState(android.Manifest.permission.POST_NOTIFICATIONS)

                LaunchedEffect(Unit) {
                    if (!permissionState.status.isGranted) {
                        permissionState.launchPermissionRequest()
                    }
                }
            }

            LaunchedEffect(key1 = vpnTime) {
                delay(4000L)
                if (vpn()) {
                    navController.navigate("block_vpn")
                } else {
                    vpnTime = !vpnTime
                }
            }

//            LaunchedEffect(isBlocking, utils) {
//                if (isBlocking && utils?.enableBlockIp == true) navController.navigate("IpBanScreen")
//            }

            HermanProjectTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1B212E))
                ) {
                    NavHost(
                        navController = navController,
                        startDestination =  if (userStore.getAccessToken() == null) "Auth" else "AdminScreen"
                    ) {
                        composable("UsersScreen") {
                            UsersScreen(
                                mainApiService = mainApiService,
                                userStore = userStore
                            )
                        }

                        composable("NotificationScreen") {
                            NotificationScreen(navController)
                        }

                        composable("WithdrawalRequests/{status}") {
                            WithdrawalRequestsScreen(
                                paymentStatus = enumValueOf(it.arguments!!.getString("status")!!),
                                mainApiService = mainApiService,
                                userStore = userStore
                            )
                        }

                        composable("IpBanScreen") {
                            IpBanScreen()
                        }

                        composable("NoInternetScreen") {
                            BackHandler {}

                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Для работы приложения требуется интернет соединение.",
                                    fontWeight = FontWeight.W900,
                                    fontSize = 20.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        composable("update_app") {
                            utils?.let { utils ->
                                UpdateAppScreen(
                                    utils = utils
                                )
                            }
                        }

                        composable("block_vpn") {

                            BackHandler {}

                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Запрещается использовать VPN.",
                                    fontWeight = FontWeight.W900,
                                    fontSize = 20.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        composable("block") {
                            BackHandler {}

                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Вы забанены на 12 часов.\n\n${adIdManager.getTimeUntilBanEnds()}",
                                    fontWeight = FontWeight.W900,
                                    fontSize = 20.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        composable("Auth") {
                            AuthScreen(
                                navController = navController,
                                mainApiService = mainApiService,
                                userStore = userStore
                            )
                        }

                        composable("Main") {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFF1B212E))
                            )

                            AnimatedVisibility(appSetting == null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 15.dp),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(color = tintColor)
                                }
                            }

                            appSetting?.let { appSetting ->
                                ru.herman.project.ui.screens.greenMoney.MainScreen(
                                    appSetting,
                                    mainApiService,
                                    casManager,
                                    userStore
                                )
                            }
                        }

                        composable("QuestionsScreen") {
                            QuestionsScreen(navController, false)
                        }

                        composable("AdminQuestionsScreen") {
                            QuestionsScreen(navController, true)
                        }

                        composable("CreateQuestionScreen") {
                            CreateQuestionScreen(navController)
                        }

                        composable("AdminScreen") {
                            AdminScreen(
                                navController = navController,
                                userStore = userStore
                            )
                        }

                        composable(
                            route = "SettingsScreen/{type}",
                            arguments = listOf(
                                navArgument("type") {
                                    type = NavType.StringType
                                }
                            )
                        ) {
                            SettingsScreen(
                                navController = navController,
                                mainApiService = mainApiService,
                                userStore = userStore,
                                type = enumValueOf(it.arguments?.getString("type")!!)
                            )
                        }

                        composable(
                            route = "QuestionDetailsScreen/{id}",
                            arguments = listOf(
                                navArgument("id") {
                                    type = NavType.StringType
                                }
                            )
                        ) {
                            QuestionDetailsScreen(
                                id = it.arguments!!.getString("id")!!,
                                navController = navController
                            )
                        }

                        composable("LinksScreen") {
                            LinksScreen(navController)
                        }

                        composable("CreateLinkScreen") {
                            CreateLinkScreen(navController)
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        IronSource.onResume(this)

//        val deviceId = getUUID()

//        getPublicIP {
//            if (it != null) {
//                UserDataStore.checkUserPublicIp(it, deviceId) { result ->
//                    if (result) {
//                        UserDataStore.updateIsOnline(true, it, deviceId) {
//                            ipDelete = true
//                        }
//                    } else {
//                        isBlocking = true
//                    }
//                }
//            }
//        }
    }

    override fun onPause() {
        super.onPause()
        IronSource.onPause(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(connectivityReceiver) // Unregister the receiver
    }

}