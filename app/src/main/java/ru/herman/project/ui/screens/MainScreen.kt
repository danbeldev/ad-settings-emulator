//package ru.herman.project.ui.screens
//
//import android.graphics.Bitmap
//import android.graphics.BitmapFactory
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Assessment
//import androidx.compose.material.icons.filled.Gamepad
//import androidx.compose.material.icons.filled.Link
//import androidx.compose.material.icons.filled.Support
//import androidx.compose.material.icons.filled.VideogameAsset
//import androidx.compose.material3.CircularProgressIndicator
//import androidx.compose.material3.Icon
//import androidx.compose.material3.NavigationBar
//import androidx.compose.material3.NavigationBarItem
//import androidx.compose.material3.NavigationBarItemDefaults
//import androidx.compose.material3.Scaffold
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.asImageBitmap
//import androidx.compose.ui.graphics.vector.ImageVector
//import androidx.compose.ui.platform.LocalConfiguration
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.navigation.NavController
//import ru.herman.project.R
//import ru.herman.project.common.openBrowser
//import ru.herman.project.data.ad.cas.CasManager
//import ru.herman.project.data.firebase.MyLeadService
//import ru.herman.project.data.firebase.link.LinkDataStore
//import ru.herman.project.data.firebase.link.models.Link
//import ru.herman.project.data.firebase.link.models.LinkType
//import ru.herman.project.data.firebase.user.UserDataStore
//import ru.herman.project.data.firebase.user.model.User
//import ru.herman.project.data.firebase.utils.model.Utils
//import ru.herman.project.ui.screens.game.GameScreen
//import ru.herman.project.ui.screens.question.QuestionsScreen
//import ru.herman.project.ui.screens.view.LinkView
//import ru.herman.project.ui.theme.primaryText
//import ru.herman.project.ui.theme.secondaryBackground
//import ru.herman.project.ui.theme.tintColor
//
//sealed class BottomNavItem(val title: String, val icon: ImageVector) {
//    data object Game : BottomNavItem("Игра", Icons.Default.VideogameAsset)
//
//    //    data object Wallet : BottomNavItem("Кошелек", Icons.Default.AccountBalanceWallet)
//    data object MiniGame : BottomNavItem("Мини-игры", Icons.Default.Gamepad)
//    data object ReferralLink : BottomNavItem("Ссылка", Icons.Default.Link)
//    data object Support : BottomNavItem("Помощь", Icons.Default.Support)
//    data object Surveys : BottomNavItem("Опросы", Icons.Default.Assessment)
//}
//
//@Composable
//fun MainScreen(
//    navController: NavController,
//    utils: Utils?,
//    casManager: CasManager,
//) {
//    val context = LocalContext.current
//
//    val screenWidthDp = LocalConfiguration.current.screenWidthDp
//    val screenHeightDp = LocalConfiguration.current.screenHeightDp
//
//    var link by remember { mutableStateOf<Link?>(null) }
//    val linkDataStore = remember(::LinkDataStore)
//
//    val items = listOf(
//        BottomNavItem.Game,
//        BottomNavItem.MiniGame,
//        BottomNavItem.ReferralLink,
//        BottomNavItem.Support,
//        BottomNavItem.Surveys
//    )
//
//    var selectedItem by remember { mutableStateOf<BottomNavItem>(BottomNavItem.Game) }
//
//    val userDataStore = remember(::UserDataStore)
//    var user by remember { mutableStateOf<User?>(null) }
//
//    var playerId by remember { mutableStateOf<String?>(null) }
//    val myLeadService = remember(::MyLeadService)
//
//    var isGameStart by remember { mutableStateOf(false) }
//
//    LaunchedEffect(key1 = Unit) {
//        userDataStore.get {
//            user = it
//
//            myLeadService.getPlayerId(it, onSuccess = { id ->
//                playerId = id
//            })
//        }
//        linkDataStore.getRandom(LinkType.BANNER) {
//            link = it
//        }
//    }
//
//    Scaffold(
//        bottomBar = {
//            Column {
//                NavigationBar(containerColor = secondaryBackground) {
//                    items.forEach { item ->
////                        if (
////                            item == BottomNavItem.Wallet &&
////                            (utils == null || user == null || user!!.balance < utils.min_price_withdrawal_request)
////                        ) {
////                            return@forEach
////                        }
//                        NavigationBarItem(
//                            icon = {
//                                Icon(
//                                    imageVector = item.icon,
//                                    contentDescription = item.title,
//                                    tint = if (selectedItem == item) tintColor else primaryText
//                                )
//                            },
//                            label = {
//                                Text(
//                                    text = item.title,
//                                    color = if (selectedItem == item) tintColor else primaryText,
//                                    textAlign = TextAlign.Center
//                                )
//                            },
//                            selected = selectedItem == item,
//                            onClick = {
//                                when (item) {
//                                    BottomNavItem.Support -> {
//                                        utils?.supportUrl?.let { supportUrl ->
//                                            context.openBrowser(supportUrl)
//                                        }
//                                    }
//
//                                    BottomNavItem.MiniGame -> {
//                                        if (playerId != null) {
//                                            context.openBrowser("https://reward-me.eu/4d46ee6a-849d-11ef-846e-8a5fb7be40ea?player_id=$playerId")
//                                        }
//                                    }
//
//                                    else -> {
//                                        if (item == BottomNavItem.Game) isGameStart = false
//                                        selectedItem = item
//                                    }
//                                }
//                            },
//                            colors = NavigationBarItemDefaults.colors(
//                                selectedIconColor = tintColor,
//                                selectedTextColor = tintColor,
//                                unselectedIconColor = primaryText,
//                                unselectedTextColor = primaryText
//                            )
//                        )
//                    }
//                }
//                link?.let { link ->
//                    LinkView(link = link)
//                }
//            }
//        }
//    ) { innerPadding ->
//        Image(
//            bitmap = Bitmap.createScaledBitmap(
//                BitmapFactory.decodeResource(context.resources, R.drawable.main_background),
//                screenWidthDp,
//                screenHeightDp,
//                false
//            ).asImageBitmap(),
//            contentDescription = null,
//            modifier = Modifier.size(
//                width = screenWidthDp.dp,
//                height = screenHeightDp.dp
//            )
//        )
//
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(innerPadding),
//            contentAlignment = Alignment.Center
//        ) {
//            when (selectedItem) {
//                BottomNavItem.ReferralLink -> ReferralLinkScreen(user, utils)
//                BottomNavItem.Support -> Unit
//                BottomNavItem.Surveys -> QuestionsScreen(navController = navController, false)
//                BottomNavItem.MiniGame -> Unit
////                BottomNavItem.Wallet -> RewardScreen(navController, utils)
//                BottomNavItem.Game -> {
//                    if (utils == null) {
//                        CircularProgressIndicator(color = tintColor)
//                    } else if (isGameStart || !utils.enableCaptcha) {
//                        GameScreen(
//                            topic = "Сложения и вычетания",
//                            navController = navController,
//                            casManager = casManager,
//                            utils = utils,
//                            enabledBackground = false,
//                            enabledBalance = true
//                        )
//                    } else {
//                        CaptchaScreen(
//                            topic = "Сложения и вычетания",
//                            navController = navController,
//                            user = user,
//                            utils = utils,
//                            casManager = casManager,
//                            _screenHeightDp = screenHeightDp,
//                            _screenWidthDp = screenWidthDp,
//                            onStartGame = { isGameStart = true },
//                            isBackVis = false
//                        )
//                    }
//                    // GameStartScreen(navController = navController, user, utils)
//                }
//            }
//        }
//    }
//}