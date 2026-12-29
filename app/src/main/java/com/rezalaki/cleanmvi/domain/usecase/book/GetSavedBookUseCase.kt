package com.rezalaki.cleanmvi.domain.usecase.book

import com.rezalaki.cleanmvi.domain.model.BookDomain
import com.rezalaki.cleanmvi.domain.repository.BooksRepository
import javax.inject.Inject

class GetSavedBookUseCase @Inject constructor(
    private val repository: BooksRepository
) {
    suspend operator fun invoke(bookId: Int): BookDomain? {
        return repository.getSavedBook(bookId)
    }
}