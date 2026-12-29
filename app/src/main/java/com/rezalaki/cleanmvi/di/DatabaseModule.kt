package com.rezalaki.cleanmvi.di

import android.content.Context
import android.util.Log
import androidx.room.Room
import com.rezalaki.cleanmvi.BuildConfig
import com.rezalaki.cleanmvi.data.local.AppDatabase
import com.rezalaki.cleanmvi.data.local.BooksDao
import com.rezalaki.cleanmvi.data.local.CommentsDao
import com.rezalaki.cleanmvi.util.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor


@Module
@InstallIn(SingletonComponent::class)
class DatabaseModule {

    @Singleton
    @Provides
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room
            .databaseBuilder(context, AppDatabase::class.java, Constants.DB_NAME)
            .apply {
                if (BuildConfig.DEBUG) {
                    setQueryCallback(
                        queryCallback = { sqlQuery, bindArgs ->
                            /**
                             * Logs Room queries matching the `t_` table prefix (e.g., `t_comments`, `t_books`)
                             * to reduce noise from internal statements.
                             * Replace the condition with `true` to log everything.
                             */
                            if (sqlQuery.lowercase().contains("t_")) {
                                Log.d(Constants.TAG_ROOM_QUERY, "SQL: $sqlQuery | Args: $bindArgs")
                            }
                        },
                        executor = Dispatchers.IO.asExecutor()
                    )
                }
            }
            .build()
    }

    @Singleton
    @Provides
    fun provideBookDao(db: AppDatabase): BooksDao {
        return db.getBooksDao()
    }

    @Singleton
    @Provides
    fun provideCommentDao(db: AppDatabase): CommentsDao {
        return db.getCommentsDao()
    }

}