package ru.herman.project.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.joda.time.format.DateTimeFormat
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.ReferralReport

@Composable
fun ReferralReportScreen(
    mainApiService: MainApiService,
    userStore: UserStore,
) {
    val scope = rememberCoroutineScope()

    var referralReport by remember { mutableStateOf<ReferralReport?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var referralCode by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Referral Report",
            style = MaterialTheme.typography.h4,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Input fields
        OutlinedTextField(
            value = referralCode,
            onValueChange = { referralCode = it },
            label = { Text("Код") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        DateRangeInput(
            startDate = startDate,
            endDate = endDate,
            onStartDateChange = { startDate = it },
            onEndDateChange = { endDate = it },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                scope.launch {
                    if (referralCode.isBlank() || extractReferrerId(referralCode) == null) {
                        errorMessage = "Referral code is required"
                        return@launch
                    }

                    val datesValidationResult = validateDates(startDate, endDate)
                    if (datesValidationResult != null) {
                        errorMessage = datesValidationResult
                        return@launch
                    }

                    val (formattedStart, formattedEnd) = formatDatesForServer(startDate, endDate)

                    isLoading = true
                    errorMessage = null

                    try {
//                        val response = mainApiService.referralReport(
//                            referralCode = extractReferrerId(referralCode)!!,
//                            startDate = formattedStart,
//                            endDate = formattedEnd,
//                            token = "Bearer ${userStore.getAccessToken()}"
//                        )

//                        withContext(Dispatchers.Main) {
//                            if (response.isSuccessful) {
//                                referralReport = response.body()
//                            } else {
//                                errorMessage = response.message() ?: "Unknown error occurred"
//                            }
//                            isLoading = false
//                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            errorMessage = e.localizedMessage ?: "Network error occurred"
                            isLoading = false
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colors.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Сгенерировать отчет", color = Color.White)
            }
        }

        errorMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colors.error,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Report results
        referralReport?.let { report ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.elevatedCardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Report Results",
                        style = MaterialTheme.typography.h6,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    ReportItem(
                        title = "Total Users",
                        value = report.countUser.toString()
                    )

                    ReportItem(
                        title = "Total Ads",
                        value = report.countAd.toString()
                    )

                    ReportItem(
                        title = "Total Balance",
                        value = report.totalBalance.toString()
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportItem(title: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.body1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.body1.copy(fontWeight = FontWeight.Bold)
        )
    }
}

private fun Double.format(decimals: Int): String {
    return "%.${decimals}f".format(this)
}

// For date input formatting
class DateDotTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val input = text.text
        val output = buildString {
            for (i in input.indices) {
                append(input[i])
                when (i) {
                    1 -> if (input.length > 2) append(".") // Точка после дня
                    3 -> if (input.length > 4) append(".") // Точка после месяца
                }
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return when {
                    offset <= 0 -> 0
                    offset <= 2 -> minOf(offset, output.length)
                    offset <= 4 -> minOf(offset + 1, output.length)
                    else -> minOf(offset + 2, output.length)
                }
            }

            override fun transformedToOriginal(offset: Int): Int {
                return when {
                    offset <= 0 -> 0
                    offset <= 2 -> minOf(offset, input.length)
                    offset <= 5 -> minOf(offset - 1, input.length)
                    else -> minOf(offset - 2, input.length)
                }
            }
        }

        return TransformedText(AnnotatedString(output), offsetMapping)
    }
}

@Composable
private fun DateRangeInput(
    startDate: String,
    endDate: String,
    onStartDateChange: (String) -> Unit,
    onEndDateChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = startDate,
            onValueChange = {
                if (it.length <= 8) onStartDateChange(it)
            },
            label = { Text("Начальная дата (ДД.ММ.ГГГГ)") },
            modifier = Modifier.weight(1f),
            visualTransformation = DateDotTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            placeholder = { Text("01.01.2025") }
        )

        OutlinedTextField(
            value = endDate,
            onValueChange = {
                if (it.length <= 8) onEndDateChange(it)
            },
            label = { Text("Конечная дата (ДД.ММ.ГГГГ)") },
            modifier = Modifier.weight(1f),
            visualTransformation = DateDotTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            placeholder = { Text("31.12.2025") }
        )
    }
}

private fun validateDates(startDate: String, endDate: String): String? {
    return when {
        startDate.isNotEmpty() && endDate.isEmpty() ->
            "Если указана начальная дата, должна быть указана и конечная"

        endDate.isNotEmpty() && startDate.isEmpty() ->
            "Если указана конечная дата, должна быть указана и начальная"

        startDate.isNotEmpty() && endDate.isNotEmpty() -> {
            try {
                // Удаляем точки для проверки длины (формат DDMMYYYY)
                val cleanStart = startDate.filter { it.isDigit() }
                val cleanEnd = endDate.filter { it.isDigit() }

                if (cleanStart.length != 8 || cleanEnd.length != 8) {
                    return "Дата должна содержать 8 цифр (ДДММГГГГ)"
                }

                val start = parseDate(cleanStart)
                val end = parseDate(cleanEnd)

                if (start > end) {
                    "Конечная дата должна быть после начальной"
                } else {
                    null
                }
            } catch (e: Exception) {
                "Некорректный формат даты. Используйте ДД.ММ.ГГГГ"
            }
        }

        else -> null
    }
}

private fun formatDatesForServer(startDate: String, endDate: String): Pair<String?, String?> {
    return if (startDate.isNotEmpty() && endDate.isNotEmpty()) {
        formatDateWithJoda(startDate) to formatDateWithJoda(endDate)
    } else {
        null to null
    }
}

private fun parseDate(dateStr: String): DateTime {
    val formatter = DateTimeFormat.forPattern("ddMMyyyy")
    return formatter.parseDateTime(dateStr)
}

private fun formatDateWithJoda(input: String): String {
    return parseDate(input).toString() // ISO8601 формат
}

fun extractReferrerId(url: String): String? {
    val referrerPrefix = "referrer="
    val startIndex = url.indexOf(referrerPrefix)

    if (startIndex == -1) return null

    val referrerValueStart = startIndex + referrerPrefix.length
    val endIndex = url.indexOf('&', referrerValueStart)

    return if (endIndex == -1) {
        url.substring(referrerValueStart)
    } else {
        url.substring(referrerValueStart, endIndex)
    }
}