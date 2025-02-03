package ru.herman.project.ui.screens.game

import android.view.View
import android.widget.Button
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import org.joda.time.LocalDateTime
import org.joda.time.Period
import ru.herman.project.R
import ru.herman.project.common.openBrowser
import ru.herman.project.data.firebase.link.LinkDataStore
import ru.herman.project.data.firebase.link.models.Link
import ru.herman.project.data.firebase.link.models.LinkType
import ru.herman.project.data.firebase.user.model.User
import ru.herman.project.data.firebase.utils.model.Utils
import ru.herman.project.ui.screens.view.BaseButton
import ru.herman.project.ui.screens.view.BaseLottieAnimation
import ru.herman.project.ui.screens.view.LottieAnimationType
import ru.herman.project.ui.screens.view.OnLifecycleEvent
import ru.herman.project.ui.theme.primaryBackground
import ru.herman.project.ui.theme.primaryText

@Composable
fun GameStartScreen(
    navController: NavController,
    user: User?,
    utils: Utils?
) {
    val context = LocalContext.current

    val links = remember { mutableStateListOf<Link>() }
    var openLink by remember { mutableStateOf<Link?>(null) }
    var startDateOpenLink by remember { mutableStateOf<LocalDateTime?>(null) }
    val linkDataStore = remember(::LinkDataStore)

    LaunchedEffect(key1 = Unit) {
        linkDataStore.getAll {
            links.clear()
            val userId = FirebaseAuth.getInstance().currentUser!!.uid
            links.addAll(it.filter { it.type == LinkType.SITE && !it.use.contains(userId) })
        }
    }

    OnLifecycleEvent { _, event ->
        if (event == Lifecycle.Event.ON_START && openLink != null && startDateOpenLink != null) {
            if (user != null && (Period(startDateOpenLink, LocalDateTime.now())).seconds >= 40) {
                linkDataStore.completed(openLink!!.id, user.balance + openLink!!.reward) {
                    links.remove(openLink)
                    openLink = null
                    startDateOpenLink = null
                }
            }
        }
    }

    LazyColumn {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            primaryBackground.copy(alpha = 0.5f),
                            AbsoluteRoundedCornerShape(15.dp)
                        )
                        .padding(5.dp)
                ) {
                    Text(
                        text = "Ваши баллы: " + (user?.balance ?: 0),
                        color = primaryText,
                        modifier = Modifier.padding(5.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.W900
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            BaseLottieAnimation(
                type = LottieAnimationType.PASS,
                modifier = Modifier
                    .size(width = 400.dp, height = 250.dp)
                    .padding(5.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            AndroidView(
                modifier = Modifier.padding(5.dp),
                factory = {
                    View.inflate(it, R.layout.button_link, null)
                },
                update = {
                    it.findViewById<Button>(R.id.button_link_xfltyin).setOnClickListener {
                        links.randomOrNull()?.let { link ->
                            openLink = link
                            startDateOpenLink = LocalDateTime.now()
                            context.openBrowser(link.url)
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        item {
            BaseButton(
                text = "Сложения и вычетания",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 3.dp),
                onClick = {
                    if (utils == null || utils.enableCaptcha) {
                        navController.navigate("CaptchaScreen/Сложения и вычетания")
                    } else {
                        navController.navigate("GameScreen/Сложения и вычетания")
                    }
                }
            )

            AndroidView(
                modifier = Modifier.padding(5.dp),
                factory = {
                    View.inflate(it, R.layout.button_next_ad, null)
                },
                update = {
                    it.findViewById<Button>(R.id.bt_n_ad_vad_312_xfltyin).setOnClickListener {
                        navController.navigate("AdNoBannerScreen")
                    }
                }
            )

            BaseButton(
                text = "Таблица умножения",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 3.dp),
                onClick = {
                    if (utils == null || utils.enableCaptcha) {
                        navController.navigate("CaptchaScreen/Таблица умножения")
                    } else {
                        navController.navigate("GameScreen/Таблица умножения")
                    }
                }
            )

            BaseButton(
                text = "Сравнения",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 3.dp),
                onClick = {
                    if (utils == null || utils.enableCaptcha) {
                        navController.navigate("CaptchaScreen/Сравнения")
                    } else {
                        navController.navigate("GameScreen/Сравнения")
                    }
                }
            )
        }
    }
}