package com.rezalaki.cleanmvi.domain.usecase.book

import com.rezalaki.cleanmvi.domain.model.BookDomain
import com.rezalaki.cleanmvi.domain.repository.BooksRepository
import javax.inject.Inject

class SaveBookUseCase @Inject constructor(
    private val repository: BooksRepository
) {

    suspend operator fun invoke(book: BookDomain): Result<Unit> {
        return repository.saveBook(book)
    }

}