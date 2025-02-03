package ru.herman.project.ui.screens.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.accompanist.web.WebView
import com.google.accompanist.web.rememberWebViewState
import ru.herman.project.data.firebase.link.models.Link

@Composable
fun LinkView(
    link: Link
) {
    val state = rememberWebViewState(link.url)
    WebView(state = state, modifier = Modifier.fillMaxWidth().height(120.dp))
}