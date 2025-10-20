package ru.herman.project.ui.screens.greenMoney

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardDoubleArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import ru.herman.project.R
import ru.herman.project.common.toPlainString
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.PaymentShortEntityDto
import ru.herman.project.data.network.main.PaymentStatus
import ru.herman.project.ui.theme.tintColor

val outputFormatter = DateTimeFormat.forPattern("dd-MM-yyyy HH:mm")

@Composable
fun HistoryScreen(
    mainApiService: MainApiService,
    userStore: UserStore,
    navController: NavController
) {
    val context = LocalContext.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val screenHeightDp = LocalConfiguration.current.screenHeightDp

    var withdrawalRequests by remember { mutableStateOf<List<PaymentShortEntityDto>?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
//            val response = mainApiService.getAllPayments(token = "Bearer ${userStore.getAccessToken()}")
//            if (response.isSuccessful) {
//                withdrawalRequests = response.body()
//            } else {
//                errorMessage = "Ошибка загрузки данных ${response.code()}"
//            }
        } catch (e: Exception) {
            errorMessage = e.localizedMessage ?: "Произошла ошибка"
        } finally {
            isLoading = false
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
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

        Column {
            when {
                isLoading -> {
                    Spacer(Modifier.height(30.dp))
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                errorMessage != null -> {
                    Spacer(Modifier.height(30.dp))
                    ErrorView(errorMessage!!)
                }
                else -> {
                    LazyColumn {

                        item {
                            Spacer(Modifier.height(26.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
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
                        }

                        items(withdrawalRequests ?: emptyList(), key = { it.id }) {
                            History(
                                item = it,
                                onClick = {}
                            )
                        }

                        item {
                            Spacer(Modifier.height(80.dp))
                        }
                    }
                }
            }
        }
    }

}

@Composable
fun ErrorView(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.W900
            )
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun History(
    item: PaymentShortEntityDto,
    onClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .background(Color.Black.copy(0.7f), RoundedCornerShape(12.dp))
            .shadow(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Тип вывода и дата
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.paymentType?.title.orEmpty(),
                        color = Color(0xFFB0C4DE),
                        style = MaterialTheme.typography.subtitle1,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = outputFormatter.print(DateTime(item.createdAt)),
                        color = Color(0xFF748BAD),
                        style = MaterialTheme.typography.caption
                    )
                }

                // Сумма
                Text(
                    text = "${item.paymentAmount.toPlainString()} $",
                    color = Color(0xFFE3F2FD),
                    style = MaterialTheme.typography.body1,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )

                // Статус
                Text(
                    text = item.paymentStatus.title,
                    color = when (item.paymentStatus) {
                        PaymentStatus.PAID -> Color(0xFF4CAF50)
                        PaymentStatus.WAITING -> Color(0xFFFFA726)
                        else -> Color(0xFFF44336)
                    },
                    style = MaterialTheme.typography.body2,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }

            // Сообщение от администраторов
            item.message?.let { message ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = message,
                    color = Color(0xFF9E9E9E),
                    style = MaterialTheme.typography.body2,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 18.sp,
                )
            }
        }

    }
}