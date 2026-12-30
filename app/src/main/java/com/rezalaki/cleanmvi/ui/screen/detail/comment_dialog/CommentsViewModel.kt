package com.rezalaki.cleanmvi.ui.screen.detail.comment_dialog

import androidx.annotation.VisibleForTesting
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rezalaki.cleanmvi.data.model.comment.CommentEntity
import com.rezalaki.cleanmvi.domain.usecase.comment.DeleteCommentUseCase
import com.rezalaki.cleanmvi.domain.usecase.comment.GetCommentsUseCase
import com.rezalaki.cleanmvi.domain.usecase.comment.InsertCommentUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


@AssistedFactory
interface CommentsViewModelFactory {
    fun create(bookId: Int): CommentsViewModel
}

@HiltViewModel(assistedFactory = CommentsViewModelFactory::class)
class CommentsViewModel @AssistedInject constructor(
    @Assisted private val bookId: Int,
    private val insertCommentUseCase: InsertCommentUseCase,
    private val getCommentsUseCase: GetCommentsUseCase,
    private val deleteCommentsUseCase: DeleteCommentUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    companion object {
        private const val INPUT_VALUE = "input_value"
    }

    val inputValue = savedStateHandle.getStateFlow(INPUT_VALUE, "")

    val comments: StateFlow<List<CommentEntity>> = getCommentsUseCase(bookId)
        .catch {
            _error.trySend(it.message!!)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _error = Channel<String>(Channel.BUFFERED)
    val error: Flow<String> = _error.receiveAsFlow()

    fun updateInput(value: String) {
        savedStateHandle[INPUT_VALUE] = value
    }

    fun insertComment() {
        viewModelScope.launch {
            if (inputValue.value.length < 3) {
                _error.trySend("comment must be more than 3")
                return@launch
            }
            val commentEntity =
                CommentEntity(body = inputValue.value, bookId = bookId, time = createFakeTime())
            insertCommentUseCase(commentEntity)
                .onSuccess {
                    savedStateHandle[INPUT_VALUE] = ""
                }
                .onFailure {
                    _error.trySend(it.message!!)
                }
        }
    }

    fun deleteComment(commentEntity: CommentEntity) {
        viewModelScope.launch {
            deleteCommentsUseCase(commentEntity)
                .onFailure {
                    _error.trySend(it.message ?: "delete failed")
                }
        }
    }


    private fun createFakeTime(): String {
        val hour = (0..23).random().toString().let { if (it.length == 1) "0$it" else it }
        val minute = (0..59).random().toString().let { if (it.length == 1) "0$it" else it }
        return "$hour:$minute"
    }

}