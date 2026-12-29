package com.rezalaki.cleanmvi.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rezalaki.cleanmvi.data.local.AppDatabase.Companion.DB_VERSION_NUMBER
import com.rezalaki.cleanmvi.data.model.book.BookEntity
import com.rezalaki.cleanmvi.data.model.comment.CommentEntity


@Database(
    entities = [
        BookEntity::class,
        CommentEntity::class,
    ],
    exportSchema = false,
    version = DB_VERSION_NUMBER
)
abstract class AppDatabase : RoomDatabase() {
    companion object {
        const val DB_VERSION_NUMBER = 1
    }

    abstract fun getBooksDao(): BooksDao
    abstract fun getCommentsDao(): CommentsDao

}