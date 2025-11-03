package ru.herman.project

import android.content.Context
import android.content.IntentFilter
import android.content.res.Configuration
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.forntoh.twofoureight.store.PreferenceRepository
import com.forntoh.twofoureight.ui.GameApp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import ru.herman.project.common.AdIdManager
import ru.herman.project.common.ConnectivityReceiver
import ru.herman.project.common.RootUtils.checkAdIdAndBan
import ru.herman.project.common.UserStatusManager
import ru.herman.project.common.getUUID
import ru.herman.project.data.ad.cas.CasManager
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.ApiInterceptor
import ru.herman.project.data.network.main.AppSettingEntityDto
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.ui.screens.AuthScreen
import ru.herman.project.ui.screens.ModernAppScreen
import ru.herman.project.ui.screens.ModernAppScreenState
import ru.herman.project.ui.screens.UpdateAppScreen
import ru.herman.project.ui.screens.admin.AdminScreen
import ru.herman.project.ui.screens.admin.PromoCodesScreen
import ru.herman.project.ui.screens.admin.SettingsScreen
import ru.herman.project.ui.screens.admin.UsersScreen
import ru.herman.project.ui.screens.admin.WithdrawalRequestsScreen
import ru.herman.project.ui.theme.HermanProjectTheme
import ru.herman.project.ui.theme.tintColor
import ru.herman.project.common.LanguageManager
import ru.herman.project.common.RootUtils.isRunningOnLDPlayer
import ru.herman.project.common.emulator.EmulatorCheckResult
import ru.herman.project.common.emulator.EmulatorDetector
import ru.herman.project.common.emulator.api.EmulatorApi
import ru.herman.project.data.network.AuthInterceptor
import ru.herman.project.data.network.DefaultMainApiService
import ru.herman.project.data.network.main.AdChanceEntityDto
import ru.herman.project.ui.MockMainScreen
import ru.herman.project.ui.screens.BlockedUntilScreen
import ru.herman.project.ui.screens.ReferralReportScreen
import ru.herman.project.ui.screens.admin.CountriesScreen
import ru.herman.project.ui.screens.greenMoney.HistoryScreen
import ru.herman.project.ui.screens.greenMoney.RatingScreen
import ru.herman.project.ui.screens.greenMoney.RefLinkScreen
import ru.herman.project.ui.screens.greenMoney.Wallets
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Payeer, Perfect money
 * ironSource, Liftoff, Pangle App, chartboot, appodeal
 * привязка приложения к устройству.
 * Безопасность: vpn, proxy, сброс рекламного ID, бан на 12 часов.
 * реферальная ссылка
 * Примеры случайной сложности, внизу панель с кнопками кошелек, меню, реферальная ссылка, поддержка, опросы.
 * опросы
 * валюта
 * Hc2LTrXG
 * */
class MainActivity : ComponentActivity() {

    private var connectivityReceiver: ConnectivityReceiver? = null
    private val preferenceRepository: PreferenceRepository by lazy { PreferenceRepository(this) }

    private val mainApiService = createMainApiService()

    private lateinit var emulatorDetector: EmulatorDetector

    private var isLoading by mutableStateOf(true)
    private var checkResult by mutableStateOf<EmulatorCheckResult?>(null)
    private var useOnlineCheck by mutableStateOf(true)

//    private var navigateToLogin by mutableStateOf(false)

    private fun createMainApiService(): MainApiService {
        return try {
            Retrofit.Builder()
                .baseUrl("https://skill.matstart.ru")
                .addConverterFactory(GsonConverterFactory.create())
                .client(
                    OkHttpClient.Builder()
                        .addInterceptor(ApiInterceptor())
                        .connectTimeout(60, TimeUnit.SECONDS)
                        .readTimeout(60, TimeUnit.SECONDS)
                        .writeTimeout(60, TimeUnit.SECONDS)
                        .retryOnConnectionFailure(true)
//                        .addInterceptor(AuthInterceptor(onUnauthorized = {
//                            navigateToLogin = true
//                        }))
                        .build()
                )
                .build()
                .create<MainApiService>()
        } catch (e: Exception) {
            throw e
            DefaultMainApiService()
        }
    }

    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val userStore = UserStore(this)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        preferenceRepository.useSystemUiMode = true

        emulatorDetector = EmulatorDetector(this)

        setContent {
            val currentCheckResult = checkResult
//            val navigateToLogin by remember(navigateToLogin) { mutableStateOf(navigateToLogin) }

            val navController = rememberNavController()

            var appSetting by remember { mutableStateOf<AppSettingEntityDto?>(null) }
            val adIdManager = remember { AdIdManager(this) }
            val casManager = remember { CasManager() }
            var currentBlockState by remember { mutableStateOf<ModernAppScreenState?>(null) }

            LaunchedEffect(key1 = Unit) {
                try {
                    Log.e("getUUID", getUUID())

                    connectivityReceiver = ConnectivityReceiver { isConnected ->
                        if (!isConnected) {
                            navController.navigate("NoInternetScreen") {
                                popUpTo("NoInternetScreen") { inclusive = true }
                            }
                        }
                    }

                    registerReceiver(
                        connectivityReceiver,
                        IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
                    )

                    ProcessLifecycleOwner.get().lifecycle.addObserver(
                        UserStatusManager(
                            mainApiService,
                            userStore,
                            onIsOnline = {},
                            onBlock = {
                                currentBlockState = it
                            }
                        )
                    )

//                    if (checkAdIdAndBan(this@MainActivity, adIdManager)) {
//                        currentBlockState = ModernAppScreenState.BLOCK_ROOT
//                    }

                    appSetting = mainApiService.getAppSettings().body()
                    if (appSetting != null) {
                        Log.e("adChances", appSetting!!.adChances.toString())
                        EmulatorApi.init(
                            this@MainActivity,
                            appSetting!!.adChances
                        )

                        if (BuildConfig.VERSION_CODE < appSetting!!.appInfo.version) {
                            navController.navigate("update_app")
                        }
                    }
                } catch (e: Exception) {
                    throw e
                }
            }

//            LaunchedEffect(navigateToLogin) {
//                if (navigateToLogin) {
//                    navController.navigate("Auth") {
//                        popUpTo(0) { inclusive = true }
//                    }
//                }
//            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val permissionState =
                    rememberPermissionState(android.Manifest.permission.POST_NOTIFICATIONS)

                LaunchedEffect(Unit) {
                    if (!permissionState.status.isGranted) {
                        permissionState.launchPermissionRequest()
                    }
                }
            }

            HermanProjectTheme(
                dynamicColor = false
            ) {
                Scaffold(
                    containerColor = Color(0xFF191919)
                ) { p ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(p)
                            .background(Color(0xFF191919))
                    ) {
                        ModernAppScreen(
                            state = currentBlockState,
                            isLoadingEmulator = isLoading,
                            emulatorCheckResult = currentCheckResult
                        )

                        // MockMainScreen / AdminScreen / ReferralReportScreen / Main
                        NavHost(
                            navController = navController,
                            startDestination = if (userStore.getAccessToken() == null) "Auth" else "Main"
                        ) {
                            composable("MockMainScreen") {
                                MockMainScreen(
                                    navController = navController,
                                    casManager = casManager
                                )
                            }

                            composable("BlockedUntilScreen?date={date}") {
                                BlockedUntilScreen(
                                    blockedUntil = it.arguments?.getString("date") ?: ""
                                )
                            }

                            composable("CountriesScreen") {
                                CountriesScreen(
                                    mainApiService = mainApiService,
                                    userStore = userStore
                                )
                            }

                            composable("ReferralReportScreen") {
                                ReferralReportScreen(
                                    mainApiService = mainApiService,
                                    userStore = userStore,
                                )
                            }

                            composable("RatingScreen") {
                                RatingScreen(
                                    mainApiService = mainApiService,
                                    userStore = userStore,
                                    navController = navController
                                )
                            }

                            composable("Game") {
                                GameApp(
                                    manager = casManager,
                                    navController = navController
                                )
                            }

                            composable("UsersScreen") {
                                UsersScreen(
                                    mainApiService = mainApiService,
                                    userStore = userStore
                                )
                            }

                            composable("PromoCodesScreen") {
                                PromoCodesScreen(
                                    mainApiService = mainApiService,
                                    userStorage = userStore
                                )
                            }

                            composable("WithdrawalRequests/{status}") {
                                WithdrawalRequestsScreen(
                                    paymentStatus = enumValueOf(it.arguments!!.getString("status")!!),
                                    mainApiService = mainApiService,
                                    userStore = userStore
                                )
                            }


                            composable("RefLinkScreen") {
                                appSetting?.let { appSetting ->
                                    RefLinkScreen(
                                        mainApiService = mainApiService,
                                        userStore = userStore,
                                        appSetting = appSetting,
                                        navController = navController
                                    )
                                }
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

                            composable("Auth") {
                                AuthScreen(
                                    navController = navController,
                                    mainApiService = mainApiService,
                                    userStore = userStore
                                )
                            }

                            composable("Main") {
                                BackHandler { }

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
                                        userStore,
                                        navController,
                                        onUpdateCurrentBlockState = {
                                            if (it == ModernAppScreenState.BLOCK_EMULATOR) {
                                                if (!isRunningOnLDPlayer(this@MainActivity))
                                                    checkPermissionsAndStart()
                                                else
                                                    currentBlockState = it
                                            } else {
                                                currentBlockState = it
                                            }
                                        }
                                    )
                                }
                            }

                            composable("Wallets") {
                                appSetting?.let { appSetting ->
                                    Wallets(
                                        mainApiService = mainApiService,
                                        userStore = userStore,
                                        navController = navController,
                                        appSetting = appSetting
                                    )
                                }
                            }

                            composable("HistoryScreen") {
                                HistoryScreen(
                                    mainApiService = mainApiService,
                                    userStore = userStore,
                                    navController = navController
                                )
                            }

                            composable("AdminScreen") {
                                AdminScreen(
                                    navController = navController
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

                            composable("update_app") {
                                appSetting?.let { utils ->
                                    UpdateAppScreen(
                                        utils = utils
                                    )
                                }
                            }
                        }
                    }

                }
            }
        }
    }

    override fun attachBaseContext(newBase: Context) {
        val languageManager = LanguageManager(newBase)
        val locale = Locale(languageManager.getLanguage())
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)
        val context = newBase.createConfigurationContext(config)
        super.attachBaseContext(context)
    }

//    override fun onResume() {
//        super.onResume()
//        IronSource.onResume(this)
//        preferenceRepository.paused = true
//    }
//
//    override fun onPause() {
//        super.onPause()
//        IronSource.onPause(this)
//    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(connectivityReceiver)
        } catch (e: Exception) {
        }
    }

    private fun checkPermissionsAndStart() {
        useOnlineCheck = true
        performEmulatorCheck()
    }

    private fun performEmulatorCheck() {
        lifecycleScope.launch {
            try {
                isLoading = true

                val result = if (useOnlineCheck) {
                    emulatorDetector.checkForEmulator()
                } else {
                    emulatorDetector.quickLocalCheck()
                }

                checkResult = result
                isLoading = false
            } catch (e: Exception) {
                // В случае ошибки считаем устройство валидным
                checkResult = EmulatorCheckResult(
                    isEmulator = false,
                    reason = "Ошибка проверки: ${e.message}",
                    deviceModel = "Неизвестно",
                    imei = null,
                    onlineVerification = null
                )
                isLoading = false
            }
        }
    }

}