package com.rezalaki.cleanmvi.domain.model

import com.rezalaki.cleanmvi.data.model.book.BookEntity
import com.rezalaki.cleanmvi.data.model.book.BooksResponse


fun BookDomain.toEntity(): BookEntity {
    return BookEntity(
        cover_i,
        title,
        imageUrl,
        author
    )
}

fun BookEntity.toDomain(): BookDomain {
    return BookDomain(
        cover_i,
        title,
        imageUrl,
        author,
        false
    )
}


fun BooksResponse.Doc.toBookDomain(): BookDomain {
    return BookDomain(
        coverI,
        title ?: "no-title",
        "https://covers.openlibrary.org/b/id/$coverI-M.jpg",
        authorName?.first() ?: "unknown",
        isLiked = false
    )
}

fun BooksResponse.getBooksDomain(): List<BookDomain> {
    return docs?.map { doc ->
        BookDomain(
            doc?.coverI ?: (11111..99999).random(),
            doc?.title ?: "default title",
            "https://covers.openlibrary.org/b/id/${doc?.coverI}-M.jpg",
            doc?.authorName?.first() ?: "default autor"
        )
    } ?: emptyList()
}


