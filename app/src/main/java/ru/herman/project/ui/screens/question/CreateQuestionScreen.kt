package ru.herman.project.ui.screens.question

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import ru.herman.project.R
import ru.herman.project.data.firebase.question.QuestionDataStore
import ru.herman.project.data.firebase.question.model.Question
import ru.herman.project.ui.screens.admin.BaseOutlinedTextField
import ru.herman.project.ui.screens.view.BaseButton
import java.util.UUID

@Composable
fun CreateQuestionScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    val questionsDataStore = remember(::QuestionDataStore)
    
    var url by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var reward by remember { mutableStateOf("") }
    var timeSec by remember { mutableStateOf("30") }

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
        BaseOutlinedTextField(
            value = url,
            label = "Ссылка",
            onValueChange = { url = it }
        )

//        BaseOutlinedTextField(
//            value = title,
//            label = "Название",
//            onValueChange = { title = it }
//        )

        BaseOutlinedTextField(
            value = text,
            label = "Описание",
            onValueChange = { text = it }
        )

        BaseOutlinedTextField(
            value = reward,
            label = "Награда",
            onValueChange = { reward = it },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        BaseOutlinedTextField(
            value = timeSec,
            label = "Время в секундах",
            onValueChange = { timeSec = it },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        BaseButton(text = "Сохранить") {
            try {
                questionsDataStore.create(Question(
                    id = UUID.randomUUID().toString(),
                    url = url,
                    text = text,
                    title = title,
                    reward = reward.toDouble(),
                    timeSec = timeSec.toInt(),
                    use = emptyList()
                ), onSuccess = {
                    navController.navigateUp()
                })
            }catch (e: Exception) {
                Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
            }
        }
    }
}