package ru.herman.project.ui.screens.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.herman.project.ui.theme.primaryText
import ru.herman.project.ui.theme.secondaryBackground
import ru.herman.project.ui.theme.tintColor

@Composable
fun Board(
    text: String
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = secondaryBackground.copy(0.6f)
        ),
        modifier = Modifier
            .size(160.dp)
            .padding(5.dp),
        shape = AbsoluteRoundedCornerShape(90.dp),
        border = BorderStroke(3.dp, tintColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$text ₽",
                color = primaryText,
                modifier = Modifier.padding(10.dp),
                textAlign = TextAlign.Center,
                fontStyle = FontStyle.Italic,
                fontSize = 28.sp
            )
        }
    }
}