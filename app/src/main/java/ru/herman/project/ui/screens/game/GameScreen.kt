//package ru.herman.project.ui.screens.game
//
//import android.content.Context
//import android.graphics.Bitmap
//import android.graphics.BitmapFactory
//import android.os.CountDownTimer
//import android.view.View
//import android.widget.Button
//import android.widget.Toast
//import androidx.compose.animation.AnimatedVisibility
//import androidx.compose.foundation.BorderStroke
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.KeyboardArrowLeft
//import androidx.compose.material3.Button
//import androidx.compose.material3.ButtonDefaults
//import androidx.compose.material3.ExperimentalMaterial3Api
//import androidx.compose.material3.Icon
//import androidx.compose.material3.IconButton
//import androidx.compose.material3.Scaffold
//import androidx.compose.material3.Text
//import androidx.compose.material3.TopAppBar
//import androidx.compose.material3.TopAppBarDefaults
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableIntStateOf
//import androidx.compose.runtime.mutableStateListOf
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.graphics.asImageBitmap
//import androidx.compose.ui.platform.LocalConfiguration
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.compose.ui.viewinterop.AndroidView
//import androidx.lifecycle.Lifecycle
//import androidx.navigation.NavController
//import com.google.firebase.auth.FirebaseAuth
//import kotlinx.coroutines.delay
//import org.joda.time.LocalDateTime
//import org.joda.time.Period
//import ru.herman.project.R
//import ru.herman.project.common.openBrowser
//import ru.herman.project.data.Ad
//import ru.herman.project.data.ad.cas.BannerCas
//import ru.herman.project.data.ad.cas.CasManager
//import ru.herman.project.data.firebase.link.LinkDataStore
//import ru.herman.project.data.firebase.link.models.Link
//import ru.herman.project.data.firebase.link.models.LinkType
//import ru.herman.project.data.firebase.user.UserDataStore
//import ru.herman.project.data.firebase.user.model.User
//import ru.herman.project.data.firebase.utils.model.Utils
//import ru.herman.project.data.firebase.utils.model.getRandomItemWithChance
//import ru.herman.project.ui.screens.game.data.GameDataStore
//import ru.herman.project.ui.screens.game.data.Level
//import ru.herman.project.ui.screens.view.OnLifecycleEvent
//import ru.herman.project.ui.theme.primaryText
//import ru.herman.project.ui.theme.secondaryBackground
//import ru.herman.project.ui.theme.tintColor
//
//class CountAdDataStore(
//    context: Context
//) {
//    private val shared = context.getSharedPreferences("count_ad", Context.MODE_PRIVATE)
//
//    companion object {
//        const val MAX_COUNT_AD = 15L
//    }
//
//    fun getCount(): Long {
//        val value = shared.getLong("value", 0L)
//        return value
//    }
//
//    fun setCount(value: Long) {
//        shared.edit()
//            .putLong("value", value)
//            .apply()
//    }
//}
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun GameScreen(
//    topic: String,
//    navController: NavController,
//    casManager: CasManager,
//    utils: Utils,
//    enabledBackground: Boolean,
//    enabledBalance: Boolean
//) {
//    val context = LocalContext.current
//    val screenWidthDp = LocalConfiguration.current.screenWidthDp
//    val screenHeightDp = LocalConfiguration.current.screenHeightDp
//
//    val levels = remember { mutableStateOf(emptyList<Level>()) }
//    val currentLevel = remember { mutableStateOf<Level?>(null) }
//    val userAnswer = remember { mutableStateOf<String?>(null) }
//    val isCorrectAnswer = remember { mutableStateOf<Boolean?>(null) }
//    val countCorrectAnswer = remember { mutableIntStateOf(0) }
//    val countLevel = remember { mutableIntStateOf(1) }
//    val isFinis = remember { mutableStateOf(false) }
//
//    val userDataStore = remember(::UserDataStore)
//    var user by remember { mutableStateOf<User?>(null) }
//
//    var event by remember { mutableStateOf(Lifecycle.Event.ON_START) }
//
//    var adClickedDate by remember { mutableStateOf<LocalDateTime?>(null) }
//    var returnedToDate by remember { mutableStateOf<LocalDateTime?>(null) }
//
//    var enabledHint by remember { mutableStateOf(false) }
//
//    var hideCount by remember { mutableIntStateOf(0) }
//
//    val links = remember { mutableStateListOf<Link>() }
//    var openLink by remember { mutableStateOf<Link?>(null) }
//    var startDateOpenLink by remember { mutableStateOf<LocalDateTime?>(null) }
//    val linkDataStore = remember(::LinkDataStore)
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
//            if (event != Lifecycle.Event.ON_RESUME) return@Ad
//            user ?: return@Ad
//
//            if (user!!.enable60Seconds) {
//                userDataStore.updateBalance(
//                    user!!.balance + getRandomItemWithChance(utils.reward60Seconds),
//                    user!!.countAd + 1
//                )
//                val count = user!!.countWatchAd60Seconds + 1
//                if (count > 10) UserDataStore.updateEnable60Seconds(false)
//                UserDataStore.updateCountWatchAd60Seconds(if (count > 10) 0 else count)
//                return@Ad
//            }
//
//            if (adClickedDate != null && returnedToDate != null) {
//                if ((Period(adClickedDate, returnedToDate)).toStandardSeconds().seconds >= 60) {
//                    userDataStore.updateBalance(
//                        user!!.balance + getRandomItemWithChance(utils.adClickChances),
//                        user!!.countAd + 1
//                    )
//                    UserDataStore.updateEnable60Seconds(true)
//                } else {
//                    userDataStore.updateBalance(
//                        user!!.balance + getRandomItemWithChance(utils.chances),
//                        user!!.countAd + 1
//                    )
//                }
//            } else {
//                userDataStore.updateBalance(
//                    user!!.balance + getRandomItemWithChance(utils.chances),
//                    user!!.countAd + 1
//                )
//            }
//            adClickedDate = null
//            returnedToDate = null
//            enabledHint = false
//
//            currentLevel.value?.correctAnswer?.let {
//                userAnswer.value = it
//            }
//
//        }, onClicked = {
//            adClickedDate = LocalDateTime.now()
//        })
//    }
//
//    val btNextAd = remember {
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
//    LaunchedEffect(key1 = Unit, block = {
//        levels.value = GameDataStore().getLevels(topic)
//
//        currentLevel.value = levels.value.first()
//
//        userDataStore.get { user = it }
//
//        linkDataStore.getAll {
//            links.clear()
//            val userId = FirebaseAuth.getInstance().currentUser!!.uid
//            links.addAll(it.filter { it.type == LinkType.SITE && !it.use.contains(userId) })
//        }
//    })
//
//    LaunchedEffect(currentLevel.value) {
//        if (currentLevel.value != null) {
//            delay(utils.hintDelay * 1000)
//            enabledHint = true
//        }
//    }
//
//    OnLifecycleEvent { _, ev ->
//        event = ev
//        if (event == Lifecycle.Event.ON_START && adClickedDate != null) {
//            returnedToDate = LocalDateTime.now()
//        }else if (event == Lifecycle.Event.ON_START && openLink != null && startDateOpenLink != null) {
//            if (user != null && (Period(startDateOpenLink, LocalDateTime.now())).seconds >= 40) {
//                linkDataStore.completed(openLink!!.id, user!!.balance + openLink!!.reward) {
//                    links.remove(openLink)
//                    openLink = null
//                    startDateOpenLink = null
//                }
//            }
//        }
//    }
//
//    Scaffold(
//        containerColor = Color.Transparent,
//        topBar = {
//            TopAppBar(
//                colors = TopAppBarDefaults.topAppBarColors(
//                    containerColor = Color.Transparent
//                ),
//                title = {
//                    Row(
//                        horizontalArrangement = Arrangement.Center
//                    ){
//                        Box(
//                            modifier = Modifier
//                                .clip(AbsoluteRoundedCornerShape(15.dp))
//                                .background(secondaryBackground.copy(0.6f))
//
//                        ) {
//                            Text(
//                                text = "Пример #${countLevel.intValue}/${levels.value.size}",
//                                color = primaryText,
//                                modifier = Modifier.padding(5.dp)
//                            )
//                        }
//
//                        Spacer(Modifier.width(5.dp))
//
//                        Box(
//                            modifier = Modifier
//                                .clip(AbsoluteRoundedCornerShape(15.dp))
//                                .background(secondaryBackground.copy(0.6f))
//                                .clickable {
//                                    navController.navigate("RewardScreen")
//                                }
//                        ) {
//                            Text(
//                                text = "Баллы: " + (user?.balance ?: 0),
//                                color = primaryText,
//                                modifier = Modifier.padding(5.dp)
//                            )
//                        }
//                    }
//                },
//                navigationIcon = {
//                    if (!enabledBalance) {
//                        IconButton(onClick = { navController.navigateUp() }) {
//                            Box(
//                                modifier = Modifier
//                                    .clip(AbsoluteRoundedCornerShape(90.dp))
//                                    .background(secondaryBackground.copy(0.6f))
//                            ) {
//                                Icon(
//                                    imageVector = Icons.Default.KeyboardArrowLeft,
//                                    contentDescription = null,
//                                    tint = primaryText,
//                                    modifier = Modifier.padding(5.dp)
//                                )
//                            }
//                        }
//                    }
//                }
//            )
//        },
//        bottomBar = {
//            Column(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalAlignment = Alignment.CenterHorizontally
//            ) {
//                AnimatedVisibility(visible = userAnswer.value != null) {
//                    Button(
//                        modifier = Modifier
//                            .padding(bottom = 20.dp, start = 30.dp, end = 30.dp)
//                            .fillMaxWidth(),
//                        colors = ButtonDefaults.buttonColors(
//                            containerColor = when (isCorrectAnswer.value) {
//                                true -> Color(0xFF79D328)
//                                false -> Color(0xFFF33737)
//                                null -> tintColor
//                            }
//                        ),
//                        shape = AbsoluteRoundedCornerShape(15.dp),
//                        onClick = {
//                            if (isFinis.value) {
//                                navController.navigateUp()
//                            } else {
//                                if (currentLevel.value != null && isCorrectAnswer.value == null) {
//                                    if (currentLevel.value!!.correctAnswer == userAnswer.value) {
//                                        countCorrectAnswer.intValue++
//                                        isCorrectAnswer.value = true
//                                        Toast.makeText(
//                                            context,
//                                            "Правильный ответ",
//                                            Toast.LENGTH_SHORT
//                                        )
//                                            .show()
//                                    } else {
//                                        isCorrectAnswer.value = false
//                                        Toast.makeText(
//                                            context,
//                                            "Неправильный ответ",
//                                            Toast.LENGTH_SHORT
//                                        ).show()
//                                    }
//
//                                    if (levels.value.size - 1 == levels.value.indexOf(currentLevel.value)) {
//                                        isFinis.value = true
//                                    } else {
//                                        currentLevel.value =
//                                            levels.value[levels.value.indexOf(currentLevel.value) + 1]
//                                        countLevel.intValue++
//                                        isCorrectAnswer.value = null
//                                        userAnswer.value = null
//                                    }
//                                }
//                            }
//                        }
//                    ) {
//                        if (currentLevel.value != null && isCorrectAnswer.value == null) {
//                            Text(text = "Продолжить", color = Color.White)
//                        } else if (isCorrectAnswer.value != null) {
//                            Text(text = "Следующий вопрос", color = Color.White)
//                        }
//                    }
//                }
//
//                BannerCas()
//            }
//        }
//    ) { p ->
//
//        if (enabledBackground) {
//            Image(
//                bitmap = Bitmap.createScaledBitmap(
//                    BitmapFactory.decodeResource(context.resources, R.drawable.main_background),
//                    screenWidthDp,
//                    screenHeightDp,
//                    false
//                ).asImageBitmap(),
//                contentDescription = null,
//                modifier = Modifier.size(
//                    width = screenWidthDp.dp,
//                    height = screenHeightDp.dp
//                )
//            )
//        }
//
//        LazyColumn(
//            modifier = Modifier
//                .padding(p)
//                .fillMaxSize(),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            item {
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    horizontalArrangement = Arrangement.SpaceAround
//                ) {
//                    AndroidView(
//                        modifier = Modifier.padding(5.dp),
//                        factory = {
//                            View.inflate(it, R.layout.button_link, null)
//                        },
//                        update = {
//                            it.findViewById<Button>(R.id.button_link_xfltyin).setOnClickListener {
//                                links.randomOrNull()?.let { link ->
//                                    openLink = link
//                                    startDateOpenLink = LocalDateTime.now()
//                                    context.openBrowser(link.url)
//                                }
//                            }
//                        }
//                    )
//
//                    AndroidView(
//                        modifier = Modifier.padding(5.dp),
//                        factory = {
//                            View.inflate(it, R.layout.button_next_ad, null)
//                        },
//                        update = {
//                            it.findViewById<Button>(R.id.bt_n_ad_vad_312_xfltyin).setOnClickListener {
//                                adClickedDate = null
//                                returnedToDate = null
//                                isReward = false
//
//                                user?.let { user ->
//                                    btNextAd.show(user, onFailedLimitOfDays = {})
//                                }
//                            }
//                        }
//                    )
//                }
//            }
//            item {
//                AnimatedVisibility(visible = isFinis.value) {
//                    Column(
//                        modifier = Modifier.fillMaxWidth(),
//                        horizontalAlignment = Alignment.CenterHorizontally
//                    ) {
//                        Spacer(modifier = Modifier.height(60.dp))
//
//                        Box(
//                            modifier = Modifier
//                                .clip(AbsoluteRoundedCornerShape(90.dp))
//                                .background(secondaryBackground.copy(0.6f))
//                                .padding(5.dp)
//                        ) {
//                            Text(
//                                text = "Вы заработали очки:",
//                                fontWeight = FontWeight.W900,
//                                fontSize = 20.sp,
//                                modifier = Modifier.padding(5.dp),
//                                color = primaryText
//                            )
//                        }
//
//                        Row(
//                            verticalAlignment = Alignment.CenterVertically
//                        ) {
//                            Text(
//                                text = (countCorrectAnswer.intValue * (20..120).random()).toString(),
//                                fontWeight = FontWeight.W900,
//                                fontSize = 60.sp,
//                                modifier = Modifier.padding(10.dp),
//                                color = Color(0xFF00C200)
//                            )
//
//                            Image(
//                                painter = painterResource(id = R.drawable.increase),
//                                contentDescription = null,
//                                modifier = Modifier
//                                    .padding(10.dp)
//                                    .size(80.dp)
//                            )
//                        }
//                    }
//                }
//
//                AnimatedVisibility(visible = !isFinis.value) {
//                    currentLevel.value?.let { level ->
//                        Column(
//                            modifier = Modifier.fillMaxWidth(),
//                            horizontalAlignment = Alignment.CenterHorizontally
//                        ) {
//                            if (level.question != "Используйте картинки, чтобы выполнить действия") {
//                                Spacer(modifier = Modifier.height(80.dp))
//                            }
//
//                            Box(
//                                modifier = Modifier
//                                    .clip(AbsoluteRoundedCornerShape(90.dp))
//                                    .background(secondaryBackground.copy(0.6f))
//                                    .padding(15.dp)
//                            ) {
//                                Text(
//                                    text = level.primer,
//                                    color = primaryText,
//                                    fontSize = 35.sp,
//                                    fontWeight = FontWeight.W900,
//                                    textAlign = TextAlign.Center,
//                                    modifier = Modifier.padding(5.dp)
//                                )
//                            }
//
//                            Spacer(modifier = Modifier.height(30.dp))
//
//                            Box(
//                                modifier = Modifier
//                                    .clip(AbsoluteRoundedCornerShape(90.dp))
//                                    .background(secondaryBackground.copy(0.6f))
//                                    .padding(15.dp)
//                            ) {
//                                Text(
//                                    text = level.question,
//                                    color = primaryText,
//                                    fontSize = 22.sp,
//                                    fontWeight = FontWeight.W900,
//                                    textAlign = TextAlign.Center,
//                                    modifier = Modifier.padding(5.dp)
//                                )
//                            }
//
//                            Spacer(modifier = Modifier.height(30.dp))
//
//                            level.answers.forEach {
//                                Button(
//                                    modifier = Modifier
//                                        .padding(bottom = 10.dp, start = 30.dp, end = 30.dp)
//                                        .height(50.dp)
//                                        .fillMaxWidth(),
//                                    colors = ButtonDefaults.buttonColors(
//                                        containerColor = tintColor
//                                    ),
//                                    shape = AbsoluteRoundedCornerShape(25.dp),
//                                    border = if (userAnswer.value == it) BorderStroke(
//                                        4.dp,
//                                        primaryText
//                                    ) else null,
//                                    onClick = {
//                                        userAnswer.value = it
//                                    }
//                                ) {
//                                    Text(text = it, color = Color.White)
//                                }
//                            }
//
//                            Spacer(modifier = Modifier.height(20.dp))
//
//                            AnimatedVisibility(visible = enabledHint) {
//                                Button(
//                                    modifier = Modifier
//                                        .padding(bottom = 10.dp, start = 30.dp, end = 30.dp)
//                                        .height(50.dp)
//                                        .fillMaxWidth(),
//                                    colors = ButtonDefaults.buttonColors(
//                                        containerColor = Color(0xFFBCC200)
//                                    ),
//                                    shape = AbsoluteRoundedCornerShape(25.dp),
//                                    onClick = {
//                                        adClickedDate = null
//                                        returnedToDate = null
//                                        enabledHint = false
//                                        user?.let { user ->
//                                            ad.show(user, onFailedLimitOfDays = {})
//                                        }
//                                        hideCount++
//                                    }
//                                ) {
//                                    Text(text = "Подсказка", color = Color.White)
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    }
//}