package com.rezalaki.cleanmvi.domain.usecase.comment

import com.rezalaki.cleanmvi.data.model.comment.CommentEntity
import com.rezalaki.cleanmvi.domain.repository.CommentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCommentsUseCase @Inject constructor(
    private val repository: CommentRepository
) {

    operator fun invoke(bookId: Int): Flow<List<CommentEntity>> {
        return repository.getComments(bookId)
    }

}