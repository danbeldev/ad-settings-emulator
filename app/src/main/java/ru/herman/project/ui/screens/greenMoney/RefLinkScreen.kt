package ru.herman.project.ui.screens.greenMoney

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardDoubleArrowLeft
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import ru.herman.project.R
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.main.AppSettingEntityDto
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.UserEntityDto
import ru.herman.project.ui.theme.tintColor

@Composable
fun RefLinkScreen(
    appSetting: AppSettingEntityDto,
    mainApiService: MainApiService,
    userStore: UserStore,
    navController: NavController
) {
    val context = LocalContext.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    var user by remember { mutableStateOf<UserEntityDto?>(null) }

    LaunchedEffect(Unit) {
        mainApiService.getUserInfo("Bearer ${userStore.getAccessToken()}").body()?.let {
            user = it
        }
    }

    Box {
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

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        IconButton(onClick = {
                            navController.navigateUp()
                        }) {
                            androidx.compose.material.Icon(
                                imageVector = Icons.Default.KeyboardDoubleArrowLeft,
                                contentDescription = null,
                                tint = tintColor,
                                modifier = Modifier.size(35.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(120.dp))

                    Text(
                        text = context.getString(R.string.referral_benefits, appSetting.referralPercent),
                        color = Color.White,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(60.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(0.8f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = context.getString(R.string.referral_count),
                            color = Color.White
                        )

                        Spacer(Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .width(80.dp)
                                .height(40.dp)
                                .clip(AbsoluteRoundedCornerShape(20.dp))
                                .background(Color(0xFFE2D8D7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (user?.countReferral ?: 0).toString(),
                                color = Color.Black
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(0.8f),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = context.getString(R.string.referral_earnings),
                            color = Color.White
                        )

                        Spacer(Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .width(80.dp)
                                .height(40.dp)
                                .clip(AbsoluteRoundedCornerShape(20.dp))
                                .background(Color(0xFFE2D8D7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (user?.referralEarnings ?: 0).toString(),
                                color = Color.Black
                            )
                        }
                    }
                }

                Spacer(Modifier.height(80.dp))

                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "https://play.google.com/store/apps/details?id=ru.ars.adsettings&referrer=${user?.referralCode}")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.share_link_title)))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(backgroundColor = tintColor),
                    shape = AbsoluteRoundedCornerShape(22.dp)
                ) {
                    Text(
                        text = context.getString(R.string.referral_link),
                        color = Color.White,
                        style = MaterialTheme.typography.button,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                Spacer(Modifier.height(90.dp))
            }
        }
    }

}
