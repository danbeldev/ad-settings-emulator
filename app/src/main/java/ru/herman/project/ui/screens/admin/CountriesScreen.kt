package ru.herman.project.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.main.BlockedCountryEntity
import ru.herman.project.data.network.main.MainApiService
import kotlin.collections.filter
import kotlin.collections.indexOfFirst
import kotlin.collections.sortedBy
import kotlin.let
import kotlin.text.contains
import kotlin.text.isEmpty
import kotlin.text.lowercase

@Composable
fun CountriesScreen(
    mainApiService: MainApiService,
    userStore: UserStore
) {
    val countries = remember { mutableStateListOf<BlockedCountryEntity>() }
    val filteredCountries = remember { mutableStateListOf<BlockedCountryEntity>() }
    val searchText = remember { mutableStateOf(TextFieldValue("")) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Загрузка данных при первом открытии
//    LaunchedEffect(Unit) {
//        countries.clear()
//        val response = mainApiService.getAllCountries(
//            token = "Bearer ${userStore.getAccessToken()}"
//        )
//        if (response.isSuccessful) {
//            response.body()?.let {
//                countries.addAll(it.sortedBy { it.countryCode })
//                filteredCountries.addAll(it.sortedBy { it.countryCode })
//            }
//        } else {
//            snackbarHostState.showSnackbar("Ошибка загрузки стран: ${response.code()}")
//        }
//    }

    // Фильтрация списка при изменении поискового запроса
    LaunchedEffect(searchText.value, countries) {
        val searchQuery = searchText.value.text.lowercase()
        filteredCountries.clear()
        if (searchQuery.isEmpty()) {
            filteredCountries.addAll(countries)
        } else {
            filteredCountries.addAll(
                countries.filter {
                    it.name.lowercase().contains(searchQuery) ||
                            it.countryCode.lowercase().contains(searchQuery)
                }.sortedBy { it.countryCode }
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                Spacer(Modifier.height(10.dp))
                TextField(
                    value = searchText.value,
                    onValueChange = { searchText.value = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    placeholder = { Text("Поиск стран") },
                    singleLine = true
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(filteredCountries) { country ->
                CountryItem(
                    country = country,
                    onToggle = { newValue ->
                        scope.launch {
//                            val updateResponse = mainApiService.updateBlockedIp(
//                                id = country.countryCode,
//                                value = newValue,
//                                token = "Bearer ${userStore.getAccessToken()}"
//                            )
//                            if (updateResponse.isSuccessful) {
//                                // Обновляем данные в основном списке
//                                val index = countries.indexOfFirst { it.countryCode == country.countryCode }
//                                if (index != -1) {
//                                    countries[index] = country.copy(blocked = newValue)
//                                }
//
//                                // Обновляем данные в отфильтрованном списке
//                                val filteredIndex = filteredCountries.indexOfFirst { it.countryCode == country.countryCode }
//                                if (filteredIndex != -1) {
//                                    filteredCountries[filteredIndex] = country.copy(blocked = newValue)
//                                }
//
//                                snackbarHostState.showSnackbar("Статус ${country.name} обновлён")
//                            } else {
//                                snackbarHostState.showSnackbar("Ошибка обновления: ${updateResponse.code()}")
//                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun CountryItem(
    country: BlockedCountryEntity,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = country.name, style = MaterialTheme.typography.bodyLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (country.blocked) "Заблокирована" else "Разрешена",
                style = MaterialTheme.typography.bodyMedium,
                color = if (country.blocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 8.dp)
            )
            Switch(
                checked = country.blocked,
                onCheckedChange = { newValue -> onToggle(newValue) }
            )
        }
    }
}