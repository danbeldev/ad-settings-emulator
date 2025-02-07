package ru.herman.project.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import ru.herman.project.data.database.UserStore
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.UserAdminEntityDto
import ru.herman.project.data.network.page.UsersPagingSource

class UserViewModel(
    private val mainApiService: MainApiService,
    private val userStore: UserStore
): ViewModel() {

    // Для обработки поиска, используем MutableState
    private val _searchQuery = MutableStateFlow<String>("") // Начальное значение пустое
    val searchQuery: StateFlow<String> = _searchQuery

    @OptIn(ExperimentalCoroutinesApi::class)
    val usersFlow: Flow<PagingData<UserAdminEntityDto>> = _searchQuery.flatMapLatest { query ->
        Pager(pagingSourceFactory = {
            UsersPagingSource(
                mainApiService = mainApiService,
                token = "Bearer " + userStore.getAccessToken(),
                searchQuery = query // Используем текущий запрос
            )
        }, config = PagingConfig(pageSize = 20)).flow.cachedIn(viewModelScope)
    }

    fun updateSearchQuery(newQuery: String) {
        _searchQuery.value = newQuery // Метод для обновления запроса
    }
}
class UserViewModelFactory(
    private val mainApiService: MainApiService,
    private val userStore: UserStore
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserViewModel(mainApiService, userStore) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

