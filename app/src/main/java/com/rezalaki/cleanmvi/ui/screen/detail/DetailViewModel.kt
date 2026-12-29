package com.rezalaki.cleanmvi.ui.screen.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rezalaki.cleanmvi.domain.usecase.book.GetSavedBookUseCase
import com.rezalaki.cleanmvi.util.DispatcherIO
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds


@AssistedFactory
interface DetailViewModelFactory {
    fun create(bookId: Int): DetailViewModel
}

@HiltViewModel(assistedFactory = DetailViewModelFactory::class)
class DetailViewModel @AssistedInject constructor(
    @Assisted private val bookId: Int,
    private val getSavedBookUseCase: GetSavedBookUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState = _uiState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState()
        )

    private val _event = MutableSharedFlow<DetailEvent>()
    val event = _event.asSharedFlow()

    init {
        loadBookDetail()
    }

    fun handleIntent(intent: DetailIntent) {
        viewModelScope.launch {
            when(intent) {
                DetailIntent.BackPressed -> _event.emit(DetailEvent.GoBack)
                DetailIntent.FabClicked -> _event.emit(DetailEvent.ShowCommentsDialog)
                DetailIntent.DismissCommentsBottomSheet -> _event.emit(DetailEvent.HideCommentsDialog)
            }
        }

    }

    private fun loadBookDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(1_000.milliseconds)
            getSavedBookUseCase(bookId).let { book ->
                _uiState.update { it.copy(isLoading = false) }
                if (book == null) {
                    _event.emit(DetailEvent.ShowAlert("No Such Book :?") )
                } else {
                    _uiState.update { it.copy(isLoading = false, book = book) }
                }
            }
        }
    }

}