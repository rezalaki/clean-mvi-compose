package com.rezalaki.cleanmvi.di

import com.rezalaki.cleanmvi.data.repository.book.BooksRepositoryImpl
import com.rezalaki.cleanmvi.data.repository.comment.CommentRepositoryImpl
import com.rezalaki.cleanmvi.domain.repository.BooksRepository
import com.rezalaki.cleanmvi.domain.repository.CommentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindBooksRepository(booksRepositoryImpl: BooksRepositoryImpl): BooksRepository

    @Binds
    abstract fun bindCommentsRepository(commentsRepositoryImpl: CommentRepositoryImpl): CommentRepository

}