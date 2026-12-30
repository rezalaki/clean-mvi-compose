package com.rezalaki.cleanmvi.data.repository.comment

import com.rezalaki.cleanmvi.data.local.CommentsDao
import com.rezalaki.cleanmvi.data.model.comment.CommentEntity
import com.rezalaki.cleanmvi.domain.repository.CommentRepository
import com.rezalaki.cleanmvi.util.DispatcherIO
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CommentRepositoryImpl @Inject constructor(
    private val commentsDao: CommentsDao,
    @DispatcherIO val dispatcherIO: CoroutineDispatcher,
) : CommentRepository {

    override suspend fun insertComment(commentEntity: CommentEntity): Result<Unit> {
        return withContext(dispatcherIO) {
            try {
                commentsDao.insertComment(commentEntity)
                Result.success(Unit)
            } catch (ex: Exception) {
                Result.failure(ex)
            }
        }
    }

    override suspend fun deleteComment(commentEntity: CommentEntity): Result<Unit> {
        return withContext(dispatcherIO) {
            try {
                commentsDao.deleteComment(commentEntity)
                Result.success(Unit)
            }catch (ex: Exception) {
                Result.failure(ex)
            }
        }
    }

    override fun getComments(bookId: Int): Flow<List<CommentEntity>> {
        return commentsDao
            .getComments(bookId)
            .flowOn(dispatcherIO)
    }

}