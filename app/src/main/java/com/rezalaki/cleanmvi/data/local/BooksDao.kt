package com.rezalaki.cleanmvi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rezalaki.cleanmvi.data.model.book.BookEntity


@Dao
interface BooksDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: BookEntity)

    @Query("SELECT * FROM t_books WHERE cover_i = :coverId")
    suspend fun getBook(coverId: Int): BookEntity?

}