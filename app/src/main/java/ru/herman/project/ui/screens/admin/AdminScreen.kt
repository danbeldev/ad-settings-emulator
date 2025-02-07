package ru.herman.project.ui.screens.admin

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import ru.herman.project.R
import ru.herman.project.common.RootUtils.setClipboard
import ru.herman.project.common.getUUID
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.firebase.utils.UtilsDataStore
import ru.herman.project.data.firebase.utils.model.Utils
import ru.herman.project.data.firebase.withdrawalRequest.model.WithdrawalRequestStatus
import ru.herman.project.ui.theme.primaryText
import ru.herman.project.ui.theme.tintColor

@Composable
fun AdminScreen(
    navController: NavController,
    userStore: UserStore
) {
    val context = LocalContext.current

    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    val utilsDataStore = remember(::UtilsDataStore)
    var utils by remember { mutableStateOf<Utils?>(null) }

    LaunchedEffect(key1 = Unit, block = {
        utilsDataStore.get({ utils = it })
    })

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
    LazyColumn {
        item {
            Button(
                modifier = Modifier
                    .padding(horizontal = 15.dp, vertical = 5.dp)
                    .fillMaxWidth()
                    .height(60.dp),
                shape = AbsoluteRoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tintColor
                ),
                onClick = {
                    setClipboard(context, context.getUUID())
                }
            ) {
                Text(
                    text = "DeviceId: ${context.getUUID()}",
                    color = primaryText
                )
            }

            Button(
                modifier = Modifier
                    .padding(horizontal = 15.dp, vertical = 5.dp)
                    .fillMaxWidth()
                    .height(60.dp),
                shape = AbsoluteRoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tintColor
                ),
                onClick = {
                    navController.navigate(
                        "WithdrawalRequests/${WithdrawalRequestStatus.PAID}"
                    )
                }
            ) {
                Text(
                    text = "Заявки статус '${WithdrawalRequestStatus.PAID.text}'",
                    color = primaryText
                )
            }

            Button(
                modifier = Modifier
                    .padding(horizontal = 15.dp, vertical = 5.dp)
                    .fillMaxWidth()
                    .height(60.dp),
                shape = AbsoluteRoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tintColor
                ),
                onClick = {
                    navController.navigate(
                        "WithdrawalRequests/${WithdrawalRequestStatus.WAITING}"
                    )
                }
            ) {
                Text(
                    text = "Заявки статус '${WithdrawalRequestStatus.WAITING.text}'",
                    color = primaryText
                )
            }

            Button(
                modifier = Modifier
                    .padding(horizontal = 15.dp, vertical = 5.dp)
                    .fillMaxWidth()
                    .height(60.dp),
                shape = AbsoluteRoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tintColor
                ),
                onClick = {
                    navController.navigate(
                        "WithdrawalRequests/${WithdrawalRequestStatus.BLOCK}"
                    )
                }
            ) {
                Text(
                    text = "Заявки статус '${WithdrawalRequestStatus.BLOCK.text}'",
                    color = primaryText
                )
            }

            Button(
                modifier = Modifier
                    .padding(horizontal = 15.dp, vertical = 5.dp)
                    .fillMaxWidth()
                    .height(60.dp),
                shape = AbsoluteRoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tintColor
                ),
                onClick = {
                    navController.navigate("UsersScreen")
                }
            ) {
                Text(
                    text = "Пользователи",
                    color = primaryText
                )
            }

            SettingsType.entries.forEach { type ->
                if (!type.hide) {
                    Button(
                        modifier = Modifier
                            .padding(horizontal = 15.dp, vertical = 5.dp)
                            .fillMaxWidth()
                            .height(60.dp),
                        shape = AbsoluteRoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tintColor
                        ),
                        onClick = {
                            navController.navigate("SettingsScreen/${type.name}")
                        }
                    ) {
                        Text(text = type.title, color = primaryText)
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}