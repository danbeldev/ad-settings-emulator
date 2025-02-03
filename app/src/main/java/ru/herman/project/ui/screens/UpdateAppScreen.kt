package ru.herman.project.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.herman.project.common.openBrowser
import ru.herman.project.data.firebase.utils.model.Utils
import ru.herman.project.ui.screens.view.BaseButton

@Composable
fun UpdateAppScreen(utils: Utils) {
    val content = LocalContext.current

    BackHandler {}

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Ваша версия приложения устарела",
            fontSize = 22.sp,
            fontWeight = FontWeight.W900,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(20.dp))

        BaseButton(text = "Обновить") {
            content.openBrowser(utils.appUrl)
        }
    }
}