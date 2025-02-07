package ru.herman.project.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.Flow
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

    val paymentsFlow: Flow<PagingData<PaymentEntityDto>> = Pager(pagingSourceFactory = {
        PaymentsPagingSource(
            mainApiService = mainApiService,
            token = "Bearer " + userStore.getAccessToken(),
            status = status
        )
    }, config = PagingConfig(pageSize = 20)).flow.cachedIn(viewModelScope)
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

