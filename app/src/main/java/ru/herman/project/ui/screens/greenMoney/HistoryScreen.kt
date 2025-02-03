package ru.herman.project.ui.screens.greenMoney

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import ru.herman.project.data.network.main.PaymentShortEntityDto
import ru.herman.project.data.network.main.PaymentStatus

val outputFormatter = DateTimeFormat.forPattern("dd-MM-yyyy HH:mm")

@Composable
fun HistoryScreen(
    items: List<PaymentShortEntityDto>
) {
    LazyColumn {
        items(items, key = { it.id  }) {
            History(
                item = it,
                onClick = {

                }
            )
        }

        item {
            Spacer(Modifier.height(80.dp))
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun History(
    item: PaymentShortEntityDto,
    onClick: () -> Unit
) {
    Card(
        elevation = 8.dp,
        shape = RoundedCornerShape(12.dp),
        backgroundColor = Color(0xFF1E2A47),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        onClick = onClick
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
                    text = "${"%.2f".format(item.paymentAmount)} ₽",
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
                        PaymentStatus.BLOCK -> Color(0xFFF44336)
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