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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import ru.herman.project.R
import ru.herman.project.common.RootUtils.setClipboard
import ru.herman.project.common.getUUID
import ru.herman.project.data.network.main.PaymentStatus
import ru.herman.project.ui.theme.primaryText
import ru.herman.project.ui.theme.tintColor

@Composable
fun AdminScreen(
    navController: NavController
) {
    val context = LocalContext.current

    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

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
                        "WithdrawalRequests/${PaymentStatus.PAID}"
                    )
                }
            ) {
                Text(
                    text = "Заявки статус '${PaymentStatus.PAID.title}'",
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
                        "WithdrawalRequests/${PaymentStatus.WAITING}"
                    )
                }
            ) {
                Text(
                    text = "Заявки статус '${PaymentStatus.WAITING.title}'",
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
                        "WithdrawalRequests/${PaymentStatus.BLOCK}"
                    )
                }
            ) {
                Text(
                    text = "Заявки статус '${PaymentStatus.BLOCK.title}'",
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
                        "WithdrawalRequests/${PaymentStatus.BOT}"
                    )
                }
            ) {
                Text(
                    text = "Заявки статус '${PaymentStatus.BOT.adminTitle}'",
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
                    navController.navigate("PromoCodesScreen")
                }
            ) {
                Text(
                    text = "Промокоды",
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
                    navController.navigate("CountriesScreen")
                }
            ) {
                Text(
                    text = "Страны",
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