package ru.herman.project.ui.screens

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.herman.project.ui.theme.tintColor

@Composable
fun BaseButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = AbsoluteRoundedCornerShape(14.dp),
        modifier = Modifier.height(60.dp),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = tintColor
        )
    ) {
        Text(
            text = text,
            color = Color.White
        )
    }
}