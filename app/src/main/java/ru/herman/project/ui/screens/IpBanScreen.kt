package ru.herman.project.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import ru.herman.project.ui.theme.primaryBackground
import ru.herman.project.ui.theme.primaryText

@Composable
fun IpBanScreen() {
    BackHandler {}

    Column(
        modifier = Modifier.fillMaxSize().background(primaryBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Ваш ip address подключен на другом устройстве",
            fontSize = 22.sp,
            fontWeight = FontWeight.W900,
            color = primaryText,
            textAlign = TextAlign.Center
        )
    }
}