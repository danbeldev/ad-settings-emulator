package ru.herman.project.data.network.page

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.PaymentEntityDto
import ru.herman.project.data.network.main.PaymentStatus

class PaymentsPagingSource(
    private val mainApiService: MainApiService,
    private val token: String,
    private val status: PaymentStatus,
    private val userId: Int?
) : PagingSource<Int, PaymentEntityDto>() {

    override fun getRefreshKey(state: PagingState<Int, PaymentEntityDto>): Int? {
        return state.anchorPosition
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, PaymentEntityDto> {
        return try {
            val nextPage = params.key ?: 0 // STARTING_KEY

            val data = mainApiService.getAllPaymentsAdmin(
                offset = nextPage,
                limit = 20,
                token = token,
                status = status,
                userId = userId
            ).body()!!

            LoadResult.Page(
                data = data,
                prevKey = if (nextPage == 0) null else nextPage - 1,
                nextKey = if (data.isEmpty()) null else nextPage + 1
            )

        } catch (error: Throwable) {
            LoadResult.Error(error)
        }
    }
}
