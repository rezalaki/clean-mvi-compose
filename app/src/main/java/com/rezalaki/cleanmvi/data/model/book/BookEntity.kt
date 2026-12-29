package com.rezalaki.cleanmvi.data.model.book

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "t_books")
data class BookEntity(
    @PrimaryKey(autoGenerate = false) val cover_i: Int,
    val title: String,
    val imageUrl: String,
    val author: String,
)

