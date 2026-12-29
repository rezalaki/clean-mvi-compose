package com.rezalaki.cleanmvi.domain.model

import com.rezalaki.cleanmvi.data.model.book.BookEntity


data class BookDomain(
    val cover_i: Int, // also as ID
    val title: String,
    val imageUrl: String,
    val author: String,
    val isLiked: Boolean = false,
)
