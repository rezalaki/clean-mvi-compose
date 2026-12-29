package com.rezalaki.cleanmvi.ui.screen.detail

import androidx.compose.runtime.Stable
import com.rezalaki.cleanmvi.domain.model.BookDomain

@Stable
data class DetailUiState(
    val book: BookDomain? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

sealed class DetailIntent {
    object BackPressed: DetailIntent()
    object FabClicked: DetailIntent()
    object DismissCommentsBottomSheet: DetailIntent()
}

sealed interface DetailEvent {
    object GoBack : DetailEvent
    class ShowAlert(val message: String): DetailEvent
    object ShowCommentsDialog: DetailEvent
    object HideCommentsDialog: DetailEvent
}