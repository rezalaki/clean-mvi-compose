package com.rezalaki.cleanmvi.domain.usecase.comment

import com.rezalaki.cleanmvi.data.model.comment.CommentEntity
import com.rezalaki.cleanmvi.domain.repository.CommentRepository
import javax.inject.Inject

class DeleteCommentUseCase @Inject constructor(
    private val repository: CommentRepository
) {
    suspend operator fun invoke(commentEntity: CommentEntity): Result<Unit> {
        return repository.deleteComment(commentEntity)
    }
}