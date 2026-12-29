package com.rezalaki.cleanmvi.ui.screen.home


import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.rezalaki.cleanmvi.domain.model.BookDomain
import com.rezalaki.cleanmvi.domain.usecase.book.SaveBookUseCase
import com.rezalaki.cleanmvi.domain.usecase.book.SearchBookPaginatedUseCase
import com.rezalaki.cleanmvi.util.DispatcherIO
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds


@HiltViewModel
class HomeViewModel @Inject constructor(
    @DispatcherIO val dispatcherIO: CoroutineDispatcher,
    private val savedStateHandle: SavedStateHandle,
    private val saveBookUseCase: SaveBookUseCase,
    private val searchBookPaginatedUseCase: SearchBookPaginatedUseCase,
) : ViewModel() {

    companion object {
        private const val SEARCH_QUERY = "SEARCH_QUERY"
    }

    val searchQuery = savedStateHandle.getStateFlow(key = SEARCH_QUERY, initialValue = "")
    private val cachedBooks = ConcurrentHashMap<Int, BookDomain>()

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )


    private val _event = MutableSharedFlow<HomeEvent>()
    val event = _event.asSharedFlow()


    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val pagedBooks: Flow<PagingData<BookDomain>> = searchQuery
        .map { it.trim() }
        .distinctUntilChanged()
        .debounce(400.milliseconds)
        .flatMapLatest { query ->
            if (query.length < 3) {
                flowOf(PagingData.empty())
            } else {
                searchBookPaginatedUseCase(query)
                    .map { pagingData ->
                        pagingData.map { bookItem ->
                            cachedBooks[bookItem.cover_i] = bookItem
                            bookItem
                        }
                    }
            }
        }
        .catch {
            _event.emit(HomeEvent.ShowAlert(it.message ?: "Error in Books Flow"))
        }
        .flowOn(dispatcherIO)
        .cachedIn(viewModelScope)


    fun handleIntent(intent: HomeIntent) {
        viewModelScope.launch {
            when (intent) {
                is HomeIntent.UpdateSearchbar -> {
                    if (intent.query == "")
                        cachedBooks.clear()

                    savedStateHandle[SEARCH_QUERY] = intent.query
                }

                is HomeIntent.BookClicked -> saveBookAndGoToDetail(intent.bookId)
                HomeIntent.BackPressed -> _uiState.update {
                    it.copy(
                        showExitDialog = true
                    )
                }

                HomeIntent.CloseDialog -> _uiState.update {
                    it.copy(
                        showExitDialog = false
                    )
                }

                HomeIntent.ExitApp -> _event.emit(HomeEvent.ExitApplication)
                HomeIntent.SettingsClicked -> _event.emit(HomeEvent.GoToSettings)
            }
        }
    }

    private suspend fun saveBookAndGoToDetail(bookId: Int) {
        cachedBooks[bookId]?.let { book ->
            saveBookUseCase(book)
                .onSuccess {
                    _event.emit(HomeEvent.GoToDetails(bookId))
                }
                .onFailure {
                    _event.emit(HomeEvent.ShowAlert(it.message ?: "Default Error"))
                }
        }
    }

}