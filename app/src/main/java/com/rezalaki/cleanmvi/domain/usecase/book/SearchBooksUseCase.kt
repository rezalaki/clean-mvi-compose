package com.rezalaki.cleanmvi.domain.usecase.book

import com.rezalaki.cleanmvi.domain.model.BookDomain
import com.rezalaki.cleanmvi.domain.repository.BooksRepository
import javax.inject.Inject


class SearchBooksUseCase @Inject constructor(
    private val booksRepository: BooksRepository
) {
    suspend operator fun invoke(title: String): Result<List<BookDomain>> {
        return booksRepository.searchBooks(title)
    }
}