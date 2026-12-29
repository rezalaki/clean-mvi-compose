package com.rezalaki.cleanmvi.data.repository.book

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.rezalaki.cleanmvi.data.local.BooksDao
import com.rezalaki.cleanmvi.data.model.book.BooksResponse
import com.rezalaki.cleanmvi.data.remote.ApiService
import com.rezalaki.cleanmvi.domain.model.BookDomain
import com.rezalaki.cleanmvi.domain.model.getBooksDomain
import com.rezalaki.cleanmvi.domain.model.toBookDomain
import com.rezalaki.cleanmvi.domain.model.toDomain
import com.rezalaki.cleanmvi.domain.model.toEntity
import com.rezalaki.cleanmvi.domain.repository.BooksRepository
import com.rezalaki.cleanmvi.util.DispatcherIO
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class BooksRepositoryImpl @Inject constructor(
    private val booksDao: BooksDao,
    private val apiService: ApiService,
    @DispatcherIO private val dispatcherIO: CoroutineDispatcher,
) : BooksRepository {

    override suspend fun searchBooks(query: String): Result<List<BookDomain>> {
        return withContext(dispatcherIO) {
            apiService.searchBooks(query).run {
                if (isSuccessful && body() != null) {
                    Result.success(body()!!.getBooksDomain())
                } else {
                    Result.failure(Throwable())
                }
            }
        }
    }

    override suspend fun saveBook(book: BookDomain): Result<Unit> {
        return withContext(dispatcherIO) {
            val bookEntity = book.toEntity()
            try {
                booksDao.insertBook(bookEntity)
                Result.success(Unit)
            } catch (ex: Exception) {
                Result.failure(ex)
            }
        }
    }

    override suspend fun getSavedBook(bookId: Int): BookDomain? {
        return withContext(dispatcherIO) {
            booksDao.getBook(bookId).let { bookEntity ->
                bookEntity?.toDomain()
            }
        }
    }

    override fun searchBooksPagination(bookTitle: String): Flow<PagingData<BookDomain>> {
        return Pager(
            config = PagingConfig(
                prefetchDistance = 1,
                enablePlaceholders = false,
                pageSize = 10,
                initialLoadSize = 10
            ),
            pagingSourceFactory = {
                BooksRemotePagingSource(apiService, bookTitle)
            }
        ).flow
            .flowOn(dispatcherIO)
            .map { pagingData ->
                pagingData.map { doc: BooksResponse.Doc ->
                    doc.toBookDomain()
                }
            }
    }

}