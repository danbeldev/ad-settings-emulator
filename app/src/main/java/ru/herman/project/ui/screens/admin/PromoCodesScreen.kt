package ru.herman.project.ui.screens.admin

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.MaterialTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.PromoCodesDto


@Composable
fun PromoCodesScreen(
    mainApiService: MainApiService,
    userStorage: UserStore
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Состояние для хранения списка промокодов
    val promoCodes = remember { mutableStateListOf<PromoCodesDto>() }

    // Состояние для отображения диалога добавления нового промокода
    var showAddDialog by remember { mutableStateOf(false) }

    // Загрузка данных при первом запуске
    LaunchedEffect(Unit) {
//        userStorage.getAccessToken()?.let { token ->
//            mainApiService.getAllPromoCodes("Bearer $token").body()?.let { response ->
//                promoCodes.clear()
//                promoCodes.addAll(response.sortedBy { it.id })
//            }
//        }
    }

    // UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Кнопка для добавления нового промокода
        Button(
            onClick = { showAddDialog = true },
            modifier = Modifier.align(Alignment.End).padding(8.dp)
        ) {
            Text("Добавить промокод")
        }

        // Список промокодов
        LazyColumn {
            items(promoCodes, key = { it.id }) { promoCode ->
                PromoCodeItem(
                    promoCode = promoCode,
                    onToggleActive = { isActive ->
                        scope.launch {
                            userStorage.getAccessToken()?.let { token ->
//                                val response = mainApiService.updateIsActivePromoCode(
//                                    id = promoCode.id,
//                                    value = isActive,
//                                    token = "Bearer $token"
//                                )

//                                if (response.isSuccessful) {
//                                    Toast.makeText(context, "Успешно", Toast.LENGTH_SHORT).show()
//
//                                    val index = promoCodes.indexOfFirst { it.id == promoCode.id }
//                                    if (index != -1) {
//                                        promoCodes[index] = promoCodes[index].copy(isActive = isActive)
//                                    }
//                                }else {
//                                    Toast.makeText(context, response.code().toString(), Toast.LENGTH_SHORT).show()
//                                }
                            }
                        }
                    }
                )
            }
        }
    }

    // Диалог добавления нового промокода
    if (showAddDialog) {
        AddPromoCodeDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { code, reward, count ->
                scope.launch {
//                    userStorage.getAccessToken()?.let { token ->
//                        val response = mainApiService.createPromoCode(reward, code, count, "Bearer $token")
//                        if (
//                            response.isSuccessful
//                        ) {
//                            Toast.makeText(context, "Успешно", Toast.LENGTH_SHORT).show()
//                        }else {
//                            Toast.makeText(context, response.code().toString(), Toast.LENGTH_SHORT).show()
//                        }
//                        showAddDialog = false
//                    }
                }
            }
        )
    }
}

@Composable
fun PromoCodeItem(
    promoCode: PromoCodesDto,
    onToggleActive: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.elevatedCardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = "Код: ${promoCode.code}", style = MaterialTheme.typography.h6)
            Text(text = "Награда: ${promoCode.reward}", style = MaterialTheme.typography.body1)
            Text(text = "Количества: ${promoCode.count}", style = MaterialTheme.typography.body1)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Активен: ${if (promoCode.isActive) "Да" else "Нет"}")
                Switch(
                    checked = promoCode.isActive,
                    onCheckedChange = { isActive ->
                        onToggleActive(isActive)
                    }
                )
            }
        }
    }
}

@Composable
fun AddPromoCodeDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Int) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var reward by remember { mutableStateOf("") }
    var count by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить промокод") },
        text = {
            Column {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Код промокода") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )
                OutlinedTextField(
                    value = count,
                    onValueChange = { count = it },
                    label = { Text("Количества") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done)
                )
                OutlinedTextField(
                    value = reward,
                    onValueChange = { reward = it },
                    label = { Text("Награда") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rewardValue = reward.toDoubleOrNull() ?: 0.0
                    val countValue = count.toIntOrNull() ?: 0
                    onConfirm(code, rewardValue, countValue)
                }
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}