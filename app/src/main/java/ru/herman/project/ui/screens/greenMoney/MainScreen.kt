package ru.herman.project.ui.screens.greenMoney

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.CountDownTimer
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.launch
import org.joda.time.LocalDateTime
import org.joda.time.format.ISODateTimeFormat
import ru.herman.project.R
import ru.herman.project.common.openBrowser
import ru.herman.project.data.Ad
import ru.herman.project.data.ad.cas.CasManager
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.firebase.withdrawalRequest.WithdrawalRequestDataStore
import ru.herman.project.data.network.main.AppSettingEntityDto
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.PaymentEntityDto
import ru.herman.project.data.network.main.PaymentShortEntityDto
import ru.herman.project.data.network.main.PaymentType
import ru.herman.project.data.network.main.UserEntityDto
import ru.herman.project.data.network.main.WatchAdType
import ru.herman.project.ui.screens.view.OnLifecycleEvent
import ru.herman.project.ui.theme.primaryText
import ru.herman.project.ui.theme.tintColor

const val MAX_COUNT_AD = 15L

sealed class BottomNavItem(val title: String, val icon: ImageVector, val hide: Boolean = false) {
    data object Home : BottomNavItem("Домой", Icons.Default.Home) // Иконка "Домой"
    data object Conclusion :
        BottomNavItem("Вывод", Icons.Default.AccountBalanceWallet) // Кошелек для вывода средств

    data class ConclusionDetails(val type: PaymentType) : BottomNavItem(
        "Вывод",
        Icons.Default.AccountBalanceWallet,
        false
    ) // Кошелек для вывода средств

    data object History : BottomNavItem("История", Icons.Default.History) // История операций
    data object RefLink :
        BottomNavItem("Реф-ссылка", Icons.Default.Share) // Поделиться реферальной ссылкой
}

@Composable
fun MainScreen(
    appSetting: AppSettingEntityDto,
    mainApiService: MainApiService,
    casManager: CasManager,
    userStore: UserStore
) {
    val context = LocalContext.current

    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    val scope = rememberCoroutineScope()

    var playMode by remember { mutableStateOf(false) }

    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Conclusion,
        BottomNavItem.History,
        BottomNavItem.RefLink
    )

    var selectedItem by remember { mutableStateOf<BottomNavItem>(BottomNavItem.Home) }

    var withdrawalRequests by remember { mutableStateOf(emptyList<PaymentShortEntityDto>()) }

    var user by remember { mutableStateOf<UserEntityDto?>(null) }
    var balance by remember { mutableDoubleStateOf(user?.balance ?: 0.0) }
    var adCaptchaCount by remember { mutableIntStateOf(user?.adCaptchaCount ?: 0) }
    var dailyAdViewCount by remember { mutableLongStateOf(user?.dailyAdViewCount ?: 0L) }
    var lastAdCountResetDay by remember { mutableIntStateOf(user?.lastAdCountResetDay ?: 0) }

    var event by remember { mutableStateOf(Lifecycle.Event.ON_START) }
    var adClickedDate by remember { mutableStateOf<LocalDateTime?>(null) }
    var returnedToDate by remember { mutableStateOf<LocalDateTime?>(null) }

    var rewardTimerSeconds by remember { mutableIntStateOf(0) }

    val rewardTimer = remember {
        object : CountDownTimer(appSetting.timerMs, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                rewardTimerSeconds -= 1
            }

            override fun onFinish() {
                rewardTimerSeconds = 0
                playMode = true
            }
        }
    }

    var enableCaptchaDialog by remember { mutableStateOf(false) }
    var enableCaptcha by remember { mutableStateOf(appSetting.isCaptchaEnabled) }

    var isReward by remember { mutableStateOf(false) }
    val rewardTimerBtNext = remember {
        object : CountDownTimer(80000, 80000) {
            override fun onTick(millisUntilFinished: Long) = Unit
            override fun onFinish() {
                scope.launch {
                    if (!isReward) {
                        isReward = true
                        mainApiService.watchAd(
                            WatchAdType.AD_BY_NEXT_CLICK_CHANCES,
                            null,
                            null,
                            "Bearer " + userStore.getAccessToken()
                        ).body()?.let { balance = it }
                    }
                }
            }
        }
    }

    val ad = remember {
        Ad(context, casManager, onReward = {
            scope.launch {
                mainApiService.incrementAdCaptchaCount("Bearer " + userStore.getAccessToken())
                    .body()?.let {
                    adCaptchaCount = it
                }
                if (event != Lifecycle.Event.ON_RESUME) return@launch

                val formatter = ISODateTimeFormat.dateTime()
                val adClickedDateStr =
                    if (adClickedDate != null) formatter.print(adClickedDate) else null
                val returnedToDateStr =
                    if (returnedToDate != null) formatter.print(returnedToDate) else null

                val response = mainApiService.watchAd(
                    WatchAdType.DEFAULT,
                    adClickedDateStr,
                    returnedToDateStr,
                    "Bearer " + userStore.getAccessToken()
                )
                balance = response.body() ?: 0.0

                adClickedDate = null
                returnedToDate = null
            }
        }, onClicked = {
            adClickedDate = LocalDateTime.now()
        }, shown = {
            playMode = false
        }, closed = {
            rewardTimerSeconds = (appSetting.timerMs / 1000L).toInt()
            rewardTimer.start()
        })
    }

    val btNextAd = remember {
        Ad(context, casManager, onReward = {
            scope.launch {
                if (isReward) return@launch
                isReward = true
                if (event != Lifecycle.Event.ON_RESUME) return@launch
                rewardTimerBtNext.cancel()
                mainApiService.watchAd(
                    WatchAdType.AT_BT_NEXT_CHANCES,
                    null,
                    null,
                    "Bearer " + userStore.getAccessToken()
                ).body()?.let { balance = it }
                adClickedDate = null
                returnedToDate = null
            }
        }, onClicked = {
            adClickedDate = LocalDateTime.now()
        }, shown = {
            rewardTimerBtNext.start()
        }, closed = {
            isReward = true
            rewardTimerBtNext.cancel()
        })
    }

    LaunchedEffect(Unit) {
        rewardTimerSeconds = (appSetting.timerMs / 1000L).toInt()
        rewardTimer.start()

        mainApiService.getUserInfo("Bearer ${userStore.getAccessToken()}").body()?.let {
            user = it
            balance = it.balance
            adCaptchaCount = it.adCaptchaCount
            dailyAdViewCount = it.dailyAdViewCount
            lastAdCountResetDay = it.lastAdCountResetDay
        }

        mainApiService.getAllPayments(token = "Bearer ${userStore.getAccessToken()}").body()?.let {
            withdrawalRequests = it
        }
    }

    OnLifecycleEvent { _, ev ->
        event = ev
        if (event == Lifecycle.Event.ON_START && adClickedDate != null) {
            returnedToDate = LocalDateTime.now()
        }
//        else if (event == Lifecycle.Event.ON_START && openLink != null && startDateOpenLink != null) {
//            if (user != null && (Period(startDateOpenLink, LocalDateTime.now())).seconds >= 40) {
//                linkDataStore.completed(openLink!!.id, user!!.balance + openLink!!.reward) {
//                    links.remove(openLink)
//                    openLink = null
//                    startDateOpenLink = null
//                }
//            }
//        }
    }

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

    if (enableCaptchaDialog) {
        var numberOne by remember { mutableStateOf("") }
        var answer by remember { mutableStateOf("") }

        LaunchedEffect(Unit) {
            repeat(8) {
                numberOne += ('А'..'Я').random()
            }
        }

        AlertDialog(
            onDismissRequest = {
                enableCaptchaDialog = false
            },
            title = {
                Text("Подтвердите, что вы не робот: $numberOne")
            },
            text = {
                OutlinedTextField(
                    answer,
                    onValueChange = { answer = it },
                    label = { Text("Ответ:") })
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        if (numberOne == answer) {
                            enableCaptchaDialog = false
                            enableCaptcha = false
                            mainApiService.resetAdCaptchaCount("Bearer ${userStore.getAccessToken()}").isSuccessful.let {
                                if (it) adCaptchaCount = 0
                            }
                            user?.let { user ->
                                ad.show(
                                    user,
                                    dailyAdViewCount,
                                    lastAdCountResetDay,
                                    onFailedLimitOfDays = {
                                        Toast.makeText(
                                            context,
                                            "Реклама недоступна",
                                            Toast.LENGTH_SHORT
                                        )
                                            .show()
                                    },
                                    onUpdateDailyAdViewCount = {
                                        scope.launch {
                                            val response = mainApiService.updateDailyAdViewCount(
                                                it,
                                                "Bearer ${userStore.getAccessToken()}"
                                            )
                                            if (response.isSuccessful) {
                                                dailyAdViewCount = it
                                                lastAdCountResetDay = LocalDateTime.now().dayOfYear
                                            }
                                        }
                                    })
                            }
                        } else {
                            numberOne = ""
                            repeat(8) {
                                numberOne += ('А'..'Я').random()
                            }
                        }
                    }
                }) {
                    Text("Продолжить", color = Color.White)
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Column {
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
//                AndroidView(
//                    modifier = Modifier.padding(5.dp),
//                    factory = {
//                        View.inflate(it, R.layout.button_link, null)
//                    },
//                    update = {
//                        it.findViewById<Button>(R.id.button_link_xfltyin).setOnClickListener {
//                            links.randomOrNull()?.let { link ->
//                                openLink = link
//                                startDateOpenLink = LocalDateTime.now()
//                                context.openBrowser(link.url)
//                            }
//                        }
//                    }
//                )

                AndroidView(
                    modifier = Modifier.padding(5.dp),
                    factory = {
                        View.inflate(it, R.layout.button_next_ad, null)
                    },
                    update = {
                        it.findViewById<Button>(R.id.bt_n_ad_vad_312_xfltyin).setOnClickListener {
                            adClickedDate = null
                            returnedToDate = null
                            isReward = false

                            user?.let { user ->
                                btNextAd.show(
                                    user,
                                    dailyAdViewCount,
                                    lastAdCountResetDay,
                                    onFailedLimitOfDays = {
                                        Toast.makeText(
                                            context,
                                            "Реклама недоступна",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    onUpdateDailyAdViewCount = {
                                        scope.launch {
                                            val response = mainApiService.updateDailyAdViewCount(
                                                it,
                                                "Bearer ${userStore.getAccessToken()}"
                                            )
                                            if (response.isSuccessful) {
                                                dailyAdViewCount = it
                                                lastAdCountResetDay = LocalDateTime.now().dayOfYear
                                            }
                                        }
                                    })
                            }
                        }
                    }
                )
            }

            when (selectedItem) {
                BottomNavItem.Conclusion -> MainTopBar(
                    text = "Вывод",
                    onBack = { selectedItem = BottomNavItem.Home })

                is BottomNavItem.ConclusionDetails -> MainTopBar(
                    text = "Вывод",
                    onBack = { selectedItem = BottomNavItem.Home })

                BottomNavItem.History -> MainTopBar(
                    text = "История",
                    onBack = { selectedItem = BottomNavItem.Home })

                BottomNavItem.RefLink -> MainTopBar(
                    text = "Реф-ссылка",
                    onBack = { selectedItem = BottomNavItem.Home })

                BottomNavItem.Home -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.telegram),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier
                                .size(42.dp)
                                .shadow(elevation = 12.dp)
                                .clickable { context.openBrowser(appSetting.appInfo.telegramChannel) }
                        )

                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = "Наш телеграм",
                            color = Color.White,
                            style = MaterialTheme.typography.body1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            when (selectedItem) {
                BottomNavItem.Conclusion -> {
                    Spacer(modifier = Modifier.height(10.dp))

                    BalanceCard(balance = balance)

                    Spacer(modifier = Modifier.height(30.dp))

                    Wallets(
                        onClick = {
                            selectedItem = BottomNavItem.ConclusionDetails(it)
                        }
                    )
                }

                is BottomNavItem.ConclusionDetails -> {
                    val type = (selectedItem as BottomNavItem.ConclusionDetails).type

                    WalletDetailsScreen(
                        type = type,
                        balance = balance,
                        minSum = appSetting.withdrawalLimits.first { it.withdrawalMethod == type }.minWithdrawalAmount,
                        mainApiService = mainApiService,
                        userStore = userStore,
                        onBack = {
                            selectedItem = BottomNavItem.Home
                        },
                        onClearBalance = {
                            balance = 0.0
                        }
                    )
                }

                BottomNavItem.History -> {
                    HistoryScreen(items = withdrawalRequests)
                }

                BottomNavItem.RefLink -> {
                    Spacer(modifier = Modifier.height(120.dp))
                    RefLinkScreen(
                        countReferral = user?.countReferral ?: 0,
                        countRewardReferral = user?.referralEarnings ?: 0.0,
                        refLinkPercent = appSetting.referralPercent,
                        isReferred = user?.isReferred == true,
                        myReferralLink = "https://play.google.com/store/apps/details?id=ru.herman.project&referrer=${user?.referralCode}"
                    )
                }

                BottomNavItem.Home -> {
                    BalanceCard(balance = balance)

                    Spacer(modifier = Modifier.height(16.dp))

                    AdCard(
                        playMode = playMode,
                        timerSeconds = rewardTimerSeconds,
                        onChangePlayMode = {
                            if (!appSetting.isCaptchaEnabled && playMode) {
                                user?.let { user ->
                                    ad.show(
                                        user,
                                        dailyAdViewCount,
                                        lastAdCountResetDay,
                                        onFailedLimitOfDays = {
                                            Toast.makeText(
                                                context,
                                                "Реклама недоступна",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        onUpdateDailyAdViewCount = {
                                            scope.launch {
                                                val response =
                                                    mainApiService.updateDailyAdViewCount(
                                                        it,
                                                        "Bearer ${userStore.getAccessToken()}"
                                                    )
                                                if (response.isSuccessful) {
                                                    dailyAdViewCount = it
                                                    lastAdCountResetDay =
                                                        LocalDateTime.now().dayOfYear
                                                }
                                            }
                                        })
                                }
                            } else if (playMode && user != null) {
                                if (adCaptchaCount >= MAX_COUNT_AD) {
                                    enableCaptchaDialog = true
                                } else {
                                    user?.let { user ->
                                        ad.show(user, dailyAdViewCount, lastAdCountResetDay, onFailedLimitOfDays = {
                                            Toast.makeText(
                                                context,
                                                "Реклама недоступна",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }, onUpdateDailyAdViewCount = {
                                            scope.launch {
                                                val response =
                                                    mainApiService.updateDailyAdViewCount(
                                                        it,
                                                        "Bearer ${userStore.getAccessToken()}"
                                                    )
                                                if (response.isSuccessful) {
                                                    dailyAdViewCount = it
                                                    lastAdCountResetDay =
                                                        LocalDateTime.now().dayOfYear
                                                }
                                            }
                                        })
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }

        // Нижняя панель навигации
        NavigationBar(
            modifier = Modifier
                .clip(AbsoluteRoundedCornerShape(15.dp))
                .align(Alignment.BottomCenter),
            containerColor = Color(0xFF1C2436),
            tonalElevation = 8.dp
        ) {
            items.forEach { item ->
                if (!item.hide) {
                    NavigationBarItem(
                        selected = selectedItem == item,
                        onClick = {
                            selectedItem = item
                        },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = if (selectedItem == item) Color.Black else Color.White
                            )
                        },
                        label = { Text(item.title, color = Color.White) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = tintColor,
                            selectedTextColor = tintColor,
                            unselectedIconColor = primaryText,
                            unselectedTextColor = primaryText
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun BalanceCard(balance: Double) {
    Box(
        modifier = Modifier
            .graphicsLayer(
                rotationY = 20f,
                cameraDistance = 16 * LocalDensity.current.density
            )
            .fillMaxWidth()
            .height(100.dp)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF1D3557), Color(0xFF457B9D))
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .border(1.dp, Color(0xFF585F71), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxHeight()
        ) {
            Text(
                text = "Ваши Баллы ",
                color = Color.White,
                style = MaterialTheme.typography.body1
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFFFFFFD), CircleShape)
                        .clip(CircleShape)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.incognito),
                        contentDescription = null,
                        tint = Color(0xFF6D6D6D),
                        modifier = Modifier
                            .size(24.dp)
                            .padding(5.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "%.2f".format(balance),
                    color = Color.White,
                    style = MaterialTheme.typography.h4
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun AdCard(
    playMode: Boolean,
    timerSeconds: Int,
    onChangePlayMode: (Boolean) -> Unit,
) {
    Box(
        modifier = Modifier
            .graphicsLayer(
                rotationY = -10f, // Левый наклон
                cameraDistance = 16 * LocalDensity.current.density // Увеличение перспективы
            )
            .fillMaxWidth()
            .background(
                color = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
            .border(1.dp, tintColor, RoundedCornerShape(16.dp))
            .padding(16.dp)
            .clickable { onChangePlayMode(!playMode) }
    ) {
        Box(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    if (playMode) {
                        Text(
                            text = "Смотреть рекламу",
                            color = Color.Black,
                            style = MaterialTheme.typography.h6,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "Будет доступно через:",
                            color = Color.Gray,
                            style = MaterialTheme.typography.body2
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = timerSeconds.toString(),
                            color = Color.Black,
                            style = MaterialTheme.typography.h4,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = {

                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF4A90E2), Color(0xFF5BC8FA))
                                ),
                                shape = CircleShape
                            )
                            .clickable { onChangePlayMode(!playMode) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = if (playMode) R.drawable.play else R.drawable.pause),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}