package ru.herman.project.data.network.page

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ru.herman.project.data.network.main.MainApiService
import ru.herman.project.data.network.main.UserAdminEntityDto

class UsersPagingSource(
    private val mainApiService: MainApiService,
    private val token: String,
    private val searchQuery: String?
) : PagingSource<Int, UserAdminEntityDto>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, UserAdminEntityDto> {
        return try {
            val nextPage = params.key ?: 0 // STARTING_KEY

            val data = mainApiService.getAllUsers(
                offset = nextPage,
                limit = 20,
                token = token,
                search = searchQuery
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

    override fun getRefreshKey(state: PagingState<Int, UserAdminEntityDto>): Int? {
        return state.anchorPosition
    }
}