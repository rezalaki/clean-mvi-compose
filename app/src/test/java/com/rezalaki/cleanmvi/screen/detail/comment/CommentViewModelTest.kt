package com.rezalaki.cleanmvi.screen.detail.comment

import androidx.lifecycle.SavedStateHandle
import com.rezalaki.cleanmvi.data.model.comment.CommentEntity
import com.rezalaki.cleanmvi.domain.usecase.comment.GetCommentsUseCase
import com.rezalaki.cleanmvi.domain.usecase.comment.InsertCommentUseCase
import com.rezalaki.cleanmvi.repository.FakeCommentRepository
import com.rezalaki.cleanmvi.util.MainDispatcherRule
import com.rezalaki.cleanmvi.ui.screen.detail.comment_dialog.CommentsViewModel
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

class CommentViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    private val BOOK_ID_WITHOUT_COMMENT = 555
    private val BOOK_ID_HAVING_COMMENT = 10
    private val initialComments = mutableListOf(
        CommentEntity(1, "first comment", 10, "22:00"),
        CommentEntity(2, "second comment", 10, "22:30"),
        CommentEntity(3, "first comment", 20, "22:00"),
    )

    private fun createViewModel(
        bookId: Int,
    ): CommentsViewModel {
        val commentRepo = FakeCommentRepository(initialComments)
        return CommentsViewModel(
            bookId = bookId,
            insertCommentUseCase = InsertCommentUseCase(commentRepo),
            getCommentsUseCase = GetCommentsUseCase(commentRepo),
            savedStateHandle = SavedStateHandle()
        )
    }

    @Test
    fun `empty comment list when there is NO comment for book`() = runTest {
        val viewModel = createViewModel(BOOK_ID_WITHOUT_COMMENT)
        val collectJob = launch { viewModel.comments.collect {  } }
        advanceUntilIdle()

        assertTrue(viewModel.comments.value.isEmpty())

        collectJob.cancel()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `none empty comment list when there is comment for book`() = runTest {
        val viewModel = createViewModel(BOOK_ID_HAVING_COMMENT)
        val collectJob = launch { viewModel.comments.collect {  } }
        advanceUntilIdle()

        assertTrue(viewModel.comments.value.isNotEmpty())

        collectJob.cancel()
    }

    @Test
    fun `update comment list when inserting first comment for book`() = runTest {
        val viewModel = createViewModel(BOOK_ID_WITHOUT_COMMENT)
        val collectJob = launch { viewModel.comments.collect {  } }

        assertTrue(viewModel.comments.value.isEmpty())

        viewModel.updateInput("comment for book $BOOK_ID_WITHOUT_COMMENT")
        viewModel.insertComment()

        delay(500.milliseconds)

        assertFalse(viewModel.comments.value.isEmpty())

        collectJob.cancel()
    }

    @Test
    fun `check not inserting comment having less than 3 characters`() = runTest {
        val viewModel = createViewModel(BOOK_ID_WITHOUT_COMMENT)
        val collectJob = launch { viewModel.comments.collect {  } }

        assertTrue(viewModel.comments.value.isEmpty())

        viewModel.updateInput("cn")
        viewModel.insertComment()

        delay(500.milliseconds)

        assertTrue(viewModel.comments.value.isEmpty())

        collectJob.cancel()
    }

}
