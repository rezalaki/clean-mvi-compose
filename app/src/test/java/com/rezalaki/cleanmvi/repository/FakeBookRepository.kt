package com.rezalaki.cleanmvi.repository

import androidx.paging.PagingData
import com.rezalaki.cleanmvi.domain.model.BookDomain
import com.rezalaki.cleanmvi.domain.repository.BooksRepository
import kotlinx.coroutines.flow.Flow

class FakeBookRepository(
    private val savedBooks: MutableMap<Int, BookDomain> = mutableMapOf(),
): BooksRepository {


    override suspend fun searchBooks(query: String): Result<List<BookDomain>> {
        TODO("Not yet implemented")
    }

    override suspend fun saveBook(book: BookDomain): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getSavedBook(bookId: Int): BookDomain? {
        return savedBooks[bookId]
    }

    override fun searchBooksPagination(bookTitle: String): Flow<PagingData<BookDomain>> {
        TODO("Not yet implemented")
    }
}