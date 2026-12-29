package com.rezalaki.cleanmvi.ui.screen.home

import androidx.compose.runtime.Stable
import com.rezalaki.cleanmvi.domain.model.BookDomain


@Stable
data class HomeUiState(
    val error: String? = null,
    val showExitDialog: Boolean = false
)

sealed class HomeIntent {
    data class UpdateSearchbar(val query: String): HomeIntent()
    data class BookClicked(val bookId: Int): HomeIntent()
    object BackPressed: HomeIntent()
    object CloseDialog: HomeIntent()
    object ExitApp: HomeIntent()
    object SettingsClicked: HomeIntent()
}

sealed interface HomeEvent {
    class GoToDetails(val bookId: Int) : HomeEvent
    object GoToSettings : HomeEvent
    class ShowAlert(val message: String): HomeEvent
    object ExitApplication: HomeEvent
}