package com.rezalaki.cleanmvi.domain.usecase.book

import androidx.paging.PagingData
import com.rezalaki.cleanmvi.domain.model.BookDomain
import com.rezalaki.cleanmvi.domain.repository.BooksRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchBookPaginatedUseCase @Inject constructor(
    private val repository: BooksRepository
) {

    operator fun invoke(bookTitle: String): Flow<PagingData<BookDomain>> {
        return repository.searchBooksPagination(bookTitle)
    }

}