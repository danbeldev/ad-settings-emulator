package ru.herman.project.ui.screens.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.TopAppBar
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.firebase.user.UserDataStore
import ru.herman.project.data.firebase.user.model.User
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.UserAdminEntityDto

@Composable
fun UsersScreen(
    mainApiService: MainApiService,
    userStore: UserStore
) {
    val context = LocalContext.current

    val scope = rememberCoroutineScope()

    val users = remember { mutableStateListOf<UserAdminEntityDto>() }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        users.clear()

        mainApiService.getAllUsers(
            search = null,
            token = "Bearer " + userStore.getAccessToken()
        ).body()?.let { users.addAll(it) }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Users List") },
                    backgroundColor = MaterialTheme.colors.primary,
                    contentColor = Color.White
                )
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search users...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            scope.launch {
                                mainApiService.getAllUsers(
                                    search = searchQuery.ifEmpty { null },
                                    token = "Bearer " + userStore.getAccessToken()
                                ).body()?.let {
                                    users.clear()
                                    users.addAll(it)
                                }
                            }
                        }
                    ),
                    colors = TextFieldDefaults.textFieldColors(
                        backgroundColor = MaterialTheme.colors.surface,
                        focusedIndicatorColor = MaterialTheme.colors.primary,
                        unfocusedIndicatorColor = MaterialTheme.colors.onSurface.copy(alpha = 0.4f)
                    )
                )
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
                UserCard(user = user, updateMaxCountAdInDays = { count ->
                    scope.launch {
                        val response = mainApiService.updateDailyAdLimit(count, user.id)
                        if (response.isSuccessful) {
                            Toast.makeText(context, "Успешно", Toast.LENGTH_SHORT).show()
                        }else {
                            Toast.makeText(context, "Ошибка: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    }
                })
            }
        }
    }
}

@Composable
fun UserCard(user: UserAdminEntityDto, updateMaxCountAdInDays: (Long) -> Unit) {
    var enableModeEditMaxCountAdInDays by remember { mutableStateOf(false) }
    var maxCountAdInDays by remember(user) { mutableStateOf(user.dailyAdLimit.toString()) }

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
            // Title and role row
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
//                Text(
//                    text = user.role.name,
//                    style = MaterialTheme.typography.body2,
//                    color = MaterialTheme.colors.primary
//                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Balance and referral info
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

            Spacer(modifier = Modifier.height(8.dp))

            // Balance and referral info
            Text(
                text = "Текущее кол. рекламы: ${user.dailyAdViewCount}",
                style = MaterialTheme.typography.body1,
                color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f)
            )

            Text(
                text = "Макс. кол.  рекламы: ${user.dailyAdLimit}",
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

            // Footer with actions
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
        }
    }
}
