package com.rezalaki.cleanmvi.data.repository.book

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.rezalaki.cleanmvi.BuildConfig
import com.rezalaki.cleanmvi.data.model.book.BooksResponse
import com.rezalaki.cleanmvi.data.remote.ApiService
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class BooksRemotePagingSource @Inject constructor(
    private val apiService: ApiService,
    private val bookTitle: String,
) : PagingSource<Int, BooksResponse.Doc>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, BooksResponse.Doc> {
        return try {
            val pageNumber = params.key ?: 1
            val response = apiService.searchBooksPagination(bookTitle, pageNumber, params.loadSize)

            if (BuildConfig.DEBUG && pageNumber == 3)
                throw Exception("page 3 faced unknown error")

            val docs = response.docs
            val nextPage = if (response.docs.isNotEmpty()) pageNumber + 1 else null
            val previousKey = if (pageNumber == 1) null else pageNumber - 1
            LoadResult.Page(
                data = docs,
                nextKey = nextPage,
                prevKey = previousKey
            )
        } catch (ex: CancellationException) {
            LoadResult.Error(ex)
        } catch (ex: Exception) {
            LoadResult.Error(ex)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, BooksResponse.Doc>): Int? {
        return state.anchorPosition?.let { anchor ->
            val closest = state.closestPageToPosition(anchor)
            closest?.prevKey?.plus(1) ?: closest?.nextKey?.minus(1)
        }
    }

}