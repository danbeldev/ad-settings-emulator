package ru.herman.project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.herman.project.data.firebase.referral_link.ReferralLinkDataStore
import ru.herman.project.data.firebase.user.UserDataStore
import ru.herman.project.data.firebase.user.model.User
import ru.herman.project.data.firebase.utils.UtilsDataStore
import ru.herman.project.data.firebase.utils.model.Utils
import ru.herman.project.ui.theme.primaryBackground
import ru.herman.project.ui.theme.primaryText
import ru.herman.project.ui.theme.secondaryBackground
import ru.herman.project.ui.theme.tintColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferralLinkScreen(
    user: User?,
    utils: Utils?
) {
    val clipboardManager = LocalClipboardManager.current

    val referralLinkDataStore = remember(::ReferralLinkDataStore)
    var myReferralLink by remember { mutableStateOf("") }
    val activeReferralLink by remember(user) { mutableStateOf(user?.activeReferralLink?.id ?: "") }

    LaunchedEffect(key1 = Unit, block = {
        referralLinkDataStore.create {
            myReferralLink = it
        }
    })

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Box(
            modifier = Modifier
                .background(primaryBackground.copy(alpha = 0.5f), AbsoluteRoundedCornerShape(15.dp))
                .padding(5.dp)
        ) {
            Text(
                text = "Рефералы: " + (user?.countReferral ?: 0),
                color = primaryText,
                modifier = Modifier.padding(5.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        Box(
            modifier = Modifier
                .background(primaryBackground.copy(alpha = 0.5f), AbsoluteRoundedCornerShape(15.dp))
                .padding(5.dp)
        ) {
            Text(
                text = "Пригласив друзей вы будите пожизненно получать ${utils?.refLinkPercent ?: "0"} % от рефералов (баллы)",
                color = primaryText,
                modifier = Modifier.padding(5.dp),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.W900
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (activeReferralLink.isNotEmpty() && activeReferralLink != "null") {
            Box(
                modifier = Modifier
                    .background(
                        primaryBackground.copy(alpha = 0.5f),
                        AbsoluteRoundedCornerShape(15.dp)
                    )
                    .padding(5.dp)
            ) {
                Text(
                    text = "Активная реферальная ссылка",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(5.dp),
                    color = primaryText
                )
            }

            OutlinedTextField(
                modifier = Modifier.padding(5.dp),
                value = "https://play.google.com/store/apps/details?id=ru.herman.project&referrer=$activeReferralLink",
                onValueChange = { },
                shape = AbsoluteRoundedCornerShape(15.dp),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedTextColor = primaryText,
                    unfocusedTextColor = primaryText,
                    disabledTextColor = tintColor,
                    containerColor = secondaryBackground,
                    cursorColor = tintColor,
                    focusedBorderColor = tintColor,
                    unfocusedBorderColor = secondaryBackground,
                    disabledBorderColor = secondaryBackground
                )
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .padding(5.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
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
                    text = "Ваша реферальная ссылка",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(5.dp),
                    color = primaryText
                )
            }


            Spacer(modifier = Modifier.width(5.dp))


            Box(
                modifier = Modifier
                    .background(
                        primaryBackground.copy(alpha = 0.5f),
                        AbsoluteRoundedCornerShape(15.dp)
                    )
                    .padding(5.dp)
            ) {
                IconButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString("https://play.google.com/store/apps/details?id=ru.herman.project&referrer=$myReferralLink"))
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Скопировать ссылку",
                        tint = primaryText
                    )
                }
            }
        }

        OutlinedTextField(
            modifier = Modifier.padding(5.dp),
            value = "https://play.google.com/store/apps/details?id=ru.herman.project&referrer=$myReferralLink",
            onValueChange = { },
            shape = AbsoluteRoundedCornerShape(15.dp),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedTextColor = primaryText,
                unfocusedTextColor = primaryText,
                disabledTextColor = tintColor,
                containerColor = secondaryBackground,
                cursorColor = tintColor,
                focusedBorderColor = tintColor,
                unfocusedBorderColor = secondaryBackground,
                disabledBorderColor = secondaryBackground
            ),
            singleLine = true,
            readOnly = true
        )
    }
}