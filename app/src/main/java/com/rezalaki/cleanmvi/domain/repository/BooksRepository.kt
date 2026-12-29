package com.rezalaki.cleanmvi.domain.repository

import androidx.paging.PagingData
import com.rezalaki.cleanmvi.domain.model.BookDomain
import kotlinx.coroutines.flow.Flow

interface BooksRepository {
    suspend fun searchBooks(query: String): Result<List<BookDomain>>
    suspend fun saveBook(book: BookDomain): Result<Unit>
    suspend fun getSavedBook(bookId: Int): BookDomain?

    fun searchBooksPagination(bookTitle: String): Flow<PagingData<BookDomain>>

}