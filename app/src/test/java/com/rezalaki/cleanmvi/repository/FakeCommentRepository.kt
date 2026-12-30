package com.rezalaki.cleanmvi.repository

import com.rezalaki.cleanmvi.data.model.comment.CommentEntity
import com.rezalaki.cleanmvi.domain.repository.CommentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update


class FakeCommentRepository(
    initComments: MutableList<CommentEntity>
) : CommentRepository {

    private val commentsFlow = MutableStateFlow(initComments)

    val insertedComments = mutableListOf<CommentEntity>()
    var nextInsertResult: Result<Unit> = Result.success(Unit)
    var streamError: Throwable? = null

    override fun getComments(bookId: Int): Flow<List<CommentEntity>> {
        streamError?.let { error ->
            return kotlinx.coroutines.flow.flow { throw error }
        }
        return commentsFlow.map { list -> list.filter { it.bookId == bookId } }
    }

    override suspend fun insertComment(commentEntity: CommentEntity): Result<Unit> {
        insertedComments += commentEntity
        return nextInsertResult.onSuccess {
            commentsFlow.update { currentList ->
                (currentList + commentEntity) as MutableList<CommentEntity>
            }
        }
    }

    override suspend fun deleteComment(commentEntity: CommentEntity): Result<Unit> {
        var removed = false
        commentsFlow.update { current ->
            val updated = current.toMutableList()
            removed = updated.remove(commentEntity)
            if (removed) updated else current
        }
        return if (removed) {
            Result.success(Unit)
        } else {
            Result.failure(Throwable("delete comment failed in ${this.javaClass.simpleName} | $commentEntity"))
        }
    }

}