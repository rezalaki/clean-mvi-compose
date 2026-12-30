package com.rezalaki.cleanmvi.domain.repository

import com.rezalaki.cleanmvi.data.model.comment.CommentEntity
import kotlinx.coroutines.flow.Flow

interface CommentRepository {
    suspend fun insertComment(commentEntity: CommentEntity): Result<Unit>
    suspend fun deleteComment(commentEntity: CommentEntity): Result<Unit>
    fun getComments(bookId: Int): Flow<List<CommentEntity>>
}