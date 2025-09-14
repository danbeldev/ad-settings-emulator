package ru.herman.project.ui.screens.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.items
import kotlinx.coroutines.launch
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.UserAdminEntityDto

@Composable
fun UsersScreen(
    mainApiService: MainApiService,
    userStore: UserStore
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }

    val viewModel = remember {
        ViewModelProvider(
            ViewModelStore(),
            UserViewModelFactory(mainApiService, userStore)
        )[UserViewModel::class.java]
    }

    val users = viewModel.usersFlow.collectAsLazyPagingItems()

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Users List") },
                    backgroundColor = MaterialTheme.colors.primary,
                    contentColor = Color.White
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search users...") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                viewModel.updateSearchQuery(searchQuery)
                            }
                        ),
                        colors = TextFieldDefaults.textFieldColors(
                            backgroundColor = MaterialTheme.colors.surface,
                            focusedIndicatorColor = MaterialTheme.colors.primary,
                            unfocusedIndicatorColor = MaterialTheme.colors.onSurface.copy(alpha = 0.4f)
                        )
                    )
                    IconButton(onClick = {
                        viewModel.updateSearchQuery(searchQuery)
                    }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            contentPadding = paddingValues,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background)
        ) {
            items(users, key = { it.id }) { user ->
                user?.let { user ->
                    UserCard(user = user, updateMaxCountAdInDays = { count ->
                        scope.launch {
                            val response = mainApiService.updateDailyAdLimit(if (count == -1L) null else count, user.id, "Bearer " + userStore.getAccessToken())
                            if (response.isSuccessful) {
                                Toast.makeText(context, "Успешно", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Ошибка: ${response.code()}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }, updateAdminStatus = {
                        scope.launch {
                            val response = mainApiService.updateUserIsAdmin(it, user.id, "Bearer " + userStore.getAccessToken())
                            if (response.isSuccessful) {
                                Toast.makeText(context, "Успешно", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Ошибка: ${response.code()}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }, updateIsMacroDroidBlocked = {
                        scope.launch {
                            val response = mainApiService.updateIsMacroDroidBlocked(it, user.id, "Bearer " + userStore.getAccessToken())
                            if (response.isSuccessful) {
                                Toast.makeText(context, "Успешно", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Ошибка: ${response.code()}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }, updateIsVpnBlocked = {
                        scope.launch {
                            val response = mainApiService.updateIsVpnBlocked(it, user.id, "Bearer " + userStore.getAccessToken())
                            if (response.isSuccessful) {
                                Toast.makeText(context, "Успешно", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Ошибка: ${response.code()}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }, updateIsEmulatorBlocked = {
                        scope.launch {
                            val response = mainApiService.updateIsEmulatorBlocked(it, user.id, "Bearer " + userStore.getAccessToken())
                            if (response.isSuccessful) {
                                Toast.makeText(context, "Успешно", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Ошибка: ${response.code()}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    })
                }
            }

            if (users.loadState.append is LoadState.Loading) {
                item {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        color = MaterialTheme.colors.primary
                    )
                }
            }

            if (users.loadState.refresh is LoadState.Error) {
                val error = users.loadState.refresh as LoadState.Error
                item {
                    Text(
                        text = "Ошибка: ${error.error.localizedMessage}",
                        color = Color.Red,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun UserCard(
    user: UserAdminEntityDto,
    updateMaxCountAdInDays: (Long) -> Unit,
    updateAdminStatus: (Boolean) -> Unit,
    updateIsMacroDroidBlocked: (Boolean) -> Unit,
    updateIsVpnBlocked: (Boolean) -> Unit,
    updateIsEmulatorBlocked: (Boolean) -> Unit
) {
    var enableModeEditMaxCountAdInDays by remember { mutableStateOf(false) }
    var maxCountAdInDays by remember(user) { mutableStateOf((user.dailyAdLimit ?: -1).toString()) }
    var isAdmin by remember(user) { mutableStateOf(user.isAdmin) }
    var isMacroDroidBlocked by remember(user) { mutableStateOf(user.isMacroDroidBlocked) }
    var isVpnBlocked by remember(user) { mutableStateOf(user.isVpnBlocked) }
    var isEmulatorBlocked by remember(user) { mutableStateOf(user.isEmulatorBlocked) }

    Card(
        shape = RoundedCornerShape(16.dp),
        backgroundColor = MaterialTheme.colors.surface,
        elevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = user.id.toString(),
                    style = MaterialTheme.typography.h6,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Balance: ${user.balance}",
                style = MaterialTheme.typography.body1,
                color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f)
            )

            Text(
                text = "Device: ${user.deviceId}",
                style = MaterialTheme.typography.body2,
                color = MaterialTheme.colors.onSurface.copy(alpha = 0.6f)
            )

            Text(
                text = "Username: ${user.username}",
                style = MaterialTheme.typography.body2,
                color = MaterialTheme.colors.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Текущее кол. рекламы: ${user.dailyAdViewCount}",
                style = MaterialTheme.typography.body1,
                color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f)
            )

            Text(
                text = "Макс. кол. рекламы: ${user.dailyAdLimit ?: "-1"}",
                style = MaterialTheme.typography.body2,
                color = MaterialTheme.colors.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (enableModeEditMaxCountAdInDays) {
                TextField(
                    value = maxCountAdInDays,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            maxCountAdInDays.toLongOrNull()?.let(updateMaxCountAdInDays)
                        }
                    ),
                    onValueChange = {
                        maxCountAdInDays = it
                    }
                )

                Spacer(Modifier.height(8.dp))

                Button(onClick = {
                    maxCountAdInDays.toLongOrNull()?.let(updateMaxCountAdInDays)
                }) {
                    Text(text = "Сохранить", color = Color.White)
                }
            }

            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(onClick = {
                    enableModeEditMaxCountAdInDays = !enableModeEditMaxCountAdInDays
                }) {
                    Text("Изменить кол. рекламы", color = MaterialTheme.colors.primary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Добавляем информацию о статусе администратора
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isAdmin) "Пользователь - Админ" else "Пользователь - Не Админ",
                    style = MaterialTheme.typography.body1,
                    color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f)
                )

                // Кнопка для изменения статуса администратора
                Switch(
                    checked = isAdmin,
                    onCheckedChange = { newStatus ->
                        isAdmin = newStatus
                        updateAdminStatus(newStatus)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colors.primary,
                        uncheckedThumbColor = Color.Gray
                    )
                )
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Blocking MacroDroid",
                    style = MaterialTheme.typography.body1,
                    color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f)
                )

                // Кнопка для изменения статуса администратора
                Switch(
                    checked = isMacroDroidBlocked,
                    onCheckedChange = { newStatus ->
                        isMacroDroidBlocked = newStatus
                        updateIsMacroDroidBlocked(newStatus)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colors.primary,
                        uncheckedThumbColor = Color.Gray
                    )
                )
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Blocking VPN",
                    style = MaterialTheme.typography.body1,
                    color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f)
                )

                // Кнопка для изменения статуса администратора
                Switch(
                    checked = isVpnBlocked,
                    onCheckedChange = { newStatus ->
                        isVpnBlocked = newStatus
                        updateIsVpnBlocked(newStatus)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colors.primary,
                        uncheckedThumbColor = Color.Gray
                    )
                )
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Blocking Emulator",
                    style = MaterialTheme.typography.body1,
                    color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f)
                )

                // Кнопка для изменения статуса администратора
                Switch(
                    checked = isEmulatorBlocked,
                    onCheckedChange = { newStatus ->
                        isEmulatorBlocked = newStatus
                        updateIsEmulatorBlocked(newStatus)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colors.primary,
                        uncheckedThumbColor = Color.Gray
                    )
                )
            }
        }
    }
}