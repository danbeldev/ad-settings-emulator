//package ru.herman.project.ui.screens
//
//import android.graphics.Bitmap
//import android.graphics.BitmapFactory
//import android.os.CountDownTimer
//import android.view.View
//import android.widget.Button
//import android.widget.Toast
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
//import androidx.compose.foundation.text.KeyboardActions
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.asImageBitmap
//import androidx.compose.ui.platform.LocalConfiguration
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.input.ImeAction
//import androidx.compose.ui.text.input.KeyboardType
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.compose.ui.viewinterop.AndroidView
//import androidx.lifecycle.Lifecycle
//import androidx.navigation.NavController
//import org.joda.time.LocalDateTime
//import ru.herman.project.R
//import ru.herman.project.data.Ad
//import ru.herman.project.data.ad.cas.BannerCas
//import ru.herman.project.data.ad.cas.CasManager
//import ru.herman.project.data.firebase.user.UserDataStore
//import ru.herman.project.data.firebase.user.model.User
//import ru.herman.project.data.firebase.utils.model.Utils
//import ru.herman.project.data.firebase.utils.model.getRandomItemWithChance
//import ru.herman.project.ui.screens.admin.BaseOutlinedTextField
//import ru.herman.project.ui.screens.view.OnLifecycleEvent
//import ru.herman.project.ui.theme.primaryBackground
//import ru.herman.project.ui.theme.primaryText
//
//@Composable
//fun CaptchaScreen(
//    topic: String,
//    utils: Utils,
//    user: User? = null,
//    casManager: CasManager,
//    navController: NavController,
//    _screenWidthDp: Int? = null,
//    _screenHeightDp: Int? = null,
//    onStartGame: (() -> Unit)? = null,
//    isBackVis: Boolean = true
//) {
//    val context = LocalContext.current
//
//    val screenWidthDp = LocalConfiguration.current.screenWidthDp
//    val screenHeightDp = LocalConfiguration.current.screenHeightDp
//
//    var code by remember { mutableStateOf(generationCode()) }
//    var userCode by remember { mutableStateOf("") }
//
//    var event by remember { mutableStateOf(Lifecycle.Event.ON_START) }
//
//    var adClickedDate by remember { mutableStateOf<LocalDateTime?>(null) }
//    var returnedToDate by remember { mutableStateOf<LocalDateTime?>(null) }
//
//    val userDataStore = remember(::UserDataStore)
//
//    var isReward by remember { mutableStateOf(false) }
//    val rewardTimer = remember {
//        object: CountDownTimer(80000, 80000) {
//            override fun onTick(millisUntilFinished: Long) = Unit
//            override fun onFinish() {
//                if (!isReward) {
//                    isReward = true
//                    userDataStore.updateBalance(user!!.balance + getRandomItemWithChance(utils.adBtNextClickChances), user!!.countAd + 1)
//                }
//            }
//        }
//    }
//
//    val ad = remember {
//        Ad(context, casManager, onReward = {
//            if (isReward) return@Ad
//            isReward = true
//            if (event != Lifecycle.Event.ON_RESUME) return@Ad
//            rewardTimer.cancel()
//            userDataStore.updateBalance(user!!.balance + getRandomItemWithChance(utils.adBtNextChances), user!!.countAd + 1)
//            adClickedDate = null
//            returnedToDate = null
//        }, onClicked = {
//            adClickedDate = LocalDateTime.now()
//        }, shown = {
//            rewardTimer.start()
//        }, closed = {
//            isReward = true
//            rewardTimer.cancel()
//        })
//    }
//
//    OnLifecycleEvent { _, ev ->
//        event = ev
//
//        if (event == Lifecycle.Event.ON_START && adClickedDate != null) {
//            returnedToDate = LocalDateTime.now()
//        }
//    }
//
//    if (isBackVis) {
//        Image(
//            bitmap = Bitmap.createScaledBitmap(
//                BitmapFactory.decodeResource(context.resources, R.drawable.main_background),
//                _screenWidthDp ?: screenWidthDp,
//                _screenHeightDp ?: screenHeightDp,
//                false
//            ).asImageBitmap(),
//            contentDescription = null,
//            modifier = Modifier.size(
//                width = (_screenWidthDp ?: screenWidthDp).dp,
//                height = (_screenHeightDp ?: screenHeightDp).dp
//            )
//        )
//    }
//
//    Column(
//        modifier = Modifier.fillMaxWidth(),
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//        Spacer(modifier = Modifier.height(5.dp))
//
//        BannerCas()
//
//        Spacer(modifier = Modifier.height(8.dp))
//
//        Box(
//            modifier = Modifier
//                .background(
//                    primaryBackground.copy(alpha = 0.5f),
//                    AbsoluteRoundedCornerShape(15.dp)
//                )
//                .padding(5.dp)
//                .clickable {
//                    navController.navigate("RewardScreen")
//                }
//        ) {
//            Text(
//                text = "Ваши баллы: " + (user?.balance ?: 0),
//                color = primaryText,
//                modifier = Modifier.padding(5.dp),
//                textAlign = TextAlign.Center,
//                fontWeight = FontWeight.W900
//            )
//        }
//
//        Column(
//            modifier = Modifier.fillMaxSize(),
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center
//        ) {
//            Text(
//                text = "Код: $code",
//                fontWeight = FontWeight.W900,
//                fontSize = 22.sp
//            )
//
//            Spacer(modifier = Modifier.height(30.dp))
//
//            BaseOutlinedTextField(
//                value = userCode,
//                label = "Код",
//                onValueChange = { userCode = it },
//                keyboardOptions = KeyboardOptions(
//                    imeAction = ImeAction.Done,
//                    keyboardType = KeyboardType.Number
//                ),
//                keyboardActions = KeyboardActions(onDone = {
//                    if (code == userCode) {
//                        if (onStartGame != null) {
//                            onStartGame()
//                        }else {
//                            navController.navigate("GameScreen/$topic") {
//                                popUpTo("CaptchaScreen/$topic") {
//                                    inclusive = true
//                                }
//                            }
//                        }
//                    } else {
//                        code = generationCode()
//                    }
//                })
//            )
//
//            AndroidView(
//                modifier = Modifier.padding(8.dp),
//                factory = {
//                    View.inflate(it, R.layout.button_next_ad, null)
//                },
//                update = {
//                    it.findViewById<Button>(R.id.bt_n_ad_vad_312_xfltyin).setOnClickListener {
//                        adClickedDate = null
//                        returnedToDate = null
//                        isReward = false
//
//                        user?.let { user ->
//                            ad.show(user, onFailedLimitOfDays = {
//                                Toast.makeText(context, "Реклама недоступна", Toast.LENGTH_SHORT).show()
//                            })
//                        }
////                        navController.navigate("AdNoBannerScreen")
//                    }
//                }
//            )
//        }
//    }
//}
//
//private fun generationCode(): String {
//    return (1000..9999).random().toString()
//}