package ru.herman.project.ui.screens.view

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.herman.project.ui.theme.primaryText
import ru.herman.project.ui.theme.tintColor


@Composable
fun BaseButton(
    modifier: Modifier = Modifier,
    text: String,
    onClick: () -> Unit
) {
    Button(
        modifier = modifier
            .height(70.dp)
            .padding(5.dp),
        shape = AbsoluteRoundedCornerShape(25.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = tintColor
        ),
        onClick = onClick
    ) {
        Text(
            text = text,
            color = primaryText,
            textAlign = TextAlign.Center
        )
    }
}