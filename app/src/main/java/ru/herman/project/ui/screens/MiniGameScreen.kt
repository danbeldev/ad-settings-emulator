package ru.herman.project.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.accompanist.web.WebView
import com.google.accompanist.web.rememberWebViewState
import ru.herman.project.data.firebase.MyLeadService
import ru.herman.project.data.firebase.user.model.User
import ru.herman.project.ui.theme.tintColor

@Composable
fun MiniGameScreen(user: User?) {

    var playerId by remember { mutableStateOf<String?>(null) }
    val myLeadService = remember(::MyLeadService)

    LaunchedEffect(key1 = user) {
        user?.let {
            myLeadService.getPlayerId(user, onSuccess = {
                playerId = it
            })
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (playerId == null) {
            Spacer(modifier = Modifier.height(15.dp))
            CircularProgressIndicator(color = tintColor)
        } else {
            val webViewState =
                rememberWebViewState(url = "https://reward-me.eu/4d46ee6a-849d-11ef-846e-8a5fb7be40ea?player_id=$playerId")

            WebView(
                state = webViewState,
                modifier = Modifier.fillMaxSize(),
                onCreated = { webView ->
                    webView.settings.javaScriptEnabled = true
                },
            )
        }
    }
}
