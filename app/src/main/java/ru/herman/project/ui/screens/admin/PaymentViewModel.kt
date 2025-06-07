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
import ru.herman.project.data.network.main.PaymentEntityDto
import ru.herman.project.data.network.main.PaymentStatus
import ru.herman.project.data.network.page.PaymentsPagingSource

class PaymentViewModel(
    private val mainApiService: MainApiService,
    private val userStore: UserStore,
    private val status: PaymentStatus
) : ViewModel() {

    private val _userId = MutableStateFlow<Int?>(null)
    val userId: StateFlow<Int?> = _userId

    @OptIn(ExperimentalCoroutinesApi::class)
    val paymentsFlow: Flow<PagingData<PaymentEntityDto>> = _userId.flatMapLatest {
        Pager(pagingSourceFactory = {
            PaymentsPagingSource(
                mainApiService = mainApiService,
                token = "Bearer " + userStore.getAccessToken(),
                status = status,
                userId = it
            )
        }, config = PagingConfig(pageSize = 20)).flow.cachedIn(viewModelScope)
    }

    fun setUserId(id: Int?) {
        _userId.value = id
    }
}

class PaymentViewModelFactory(
    private val mainApiService: MainApiService,
    private val userStore: UserStore,
    private val status: PaymentStatus
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PaymentViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PaymentViewModel(mainApiService, userStore, status) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

