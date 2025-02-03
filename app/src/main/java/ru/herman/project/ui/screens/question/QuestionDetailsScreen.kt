package ru.herman.project.ui.screens.question

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import org.joda.time.LocalDateTime
import org.joda.time.Period
import ru.herman.project.R
import ru.herman.project.common.openBrowser
import ru.herman.project.data.firebase.question.QuestionDataStore
import ru.herman.project.data.firebase.question.model.Question
import ru.herman.project.data.firebase.user.UserDataStore
import ru.herman.project.data.firebase.user.model.User
import ru.herman.project.ui.screens.view.BaseButton
import ru.herman.project.ui.screens.view.OnLifecycleEvent
import ru.herman.project.ui.theme.primaryBackground
import ru.herman.project.ui.theme.primaryText
import ru.herman.project.ui.theme.tintColor

@Composable
fun QuestionDetailsScreen(
    id: String,
    navController: NavController
) {
    val context = LocalContext.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    var question by remember { mutableStateOf<Question?>(null) }
    val questionDataStore = remember(::QuestionDataStore)

    var startWork by remember { mutableStateOf<LocalDateTime?>(null) }

    var user by remember { mutableStateOf<User?>(null) }
    val userDataStore = remember(::UserDataStore)

    OnLifecycleEvent { _, event ->
        if (event == Lifecycle.Event.ON_START && startWork != null && question != null) {
            if(user != null && (Period(startWork, LocalDateTime.now())).toStandardSeconds().seconds >= question!!.timeSec){
                questionDataStore.completed(id, user!!.balance + question!!.reward, user!!.questionBalance + question!!.reward) {
                    Toast.makeText(context, "Задание выполнена", Toast.LENGTH_SHORT).show()
                    navController.navigateUp()
                }
            }
        }
    }

    LaunchedEffect(key1 = Unit) {
        userDataStore.get { user = it }
        questionDataStore.getById(id, onSuccess = {
            question = it
        })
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

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (question != null) {
//            ButtonBoard(
//                text = question!!.title
//            )

            ButtonBoard(
                text = question!!.text,
                textAlign = TextAlign.Center
            )

            ButtonBoard(
                text = "Награда " + question!!.reward + " (баллы)",
                fontWeight = FontWeight.W900,
                fontSize = 18.sp
            )

            BaseButton(text = "Выполнить") {
                startWork = LocalDateTime.now()
                context.openBrowser(question!!.url)
            }
        } else {
            CircularProgressIndicator(color = tintColor)
        }
    }
}

@Composable
fun ButtonBoard(
    text: String,
    fontWeight: FontWeight? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
) {
    Box(
        modifier = Modifier
            .padding(5.dp)
            .clip(AbsoluteRoundedCornerShape(15.dp))
            .background(primaryBackground.copy(0.6f))
    ) {
        Text(
            text = text,
            color = primaryText,
            modifier = Modifier.padding(15.dp),
            fontWeight = fontWeight,
            fontSize = fontSize,
            textAlign = textAlign
        )
    }
}