package com.rezalaki.cleanmvi.screen.detail

import com.rezalaki.cleanmvi.domain.model.BookDomain
import com.rezalaki.cleanmvi.domain.usecase.book.GetSavedBookUseCase
import com.rezalaki.cleanmvi.repository.FakeBookRepository
import com.rezalaki.cleanmvi.util.MainDispatcherRule
import com.rezalaki.cleanmvi.ui.screen.detail.DetailViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

class DetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    private val books = mutableMapOf<Int, BookDomain>(
        1 to BookDomain(1, "red-apple", "", ""),
        2 to BookDomain(2, "green-apple", "", ""),
    )

    private fun createViewModel(
        bookId: Int,
    ): DetailViewModel {
        val fakeRepo = FakeBookRepository(savedBooks = books)
        val useCase = GetSavedBookUseCase(fakeRepo)
        return DetailViewModel(
            bookId = bookId,
            getSavedBookUseCase = useCase
        )
    }


    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `get detail of book by ID, returns true`() = runTest {
        val BOOK_ID = 1
        val detailViewModel  = createViewModel(BOOK_ID)
        val collectJob = launch { detailViewModel.uiState.collect {} }
        advanceTimeBy(500.milliseconds)
        assertTrue(detailViewModel.uiState.value.isLoading)

        advanceTimeBy(3000.milliseconds)
        assertEquals(detailViewModel.uiState.value.isLoading, false)
        assertEquals(detailViewModel.uiState.value.error, null)

        val fetchedBook = detailViewModel.uiState.value.book
        assertEquals(fetchedBook?.cover_i, BOOK_ID)

        collectJob.cancel()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `get detail of book by ID, returns null for unknown ID`() = runTest {
        val BOOK_ID = 999
        val detailViewModel  = createViewModel(BOOK_ID)
        val collectJob = launch { detailViewModel.uiState.collect {} }

        advanceTimeBy(3000.milliseconds)
        assertEquals(detailViewModel.uiState.value.isLoading, false)
        assertEquals(detailViewModel.uiState.value.error, null)

        val fetchedBook = detailViewModel.uiState.value.book
        assertEquals(fetchedBook?.cover_i, null)

        collectJob.cancel()
    }

}