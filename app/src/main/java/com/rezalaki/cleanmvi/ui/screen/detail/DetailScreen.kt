package com.rezalaki.cleanmvi.ui.screen.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.rezalaki.cleanmvi.ui.component.LoadingBox
import com.rezalaki.cleanmvi.ui.component.RemoteImageLoader
import com.rezalaki.cleanmvi.ui.screen.detail.comment_dialog.CommentsDialog


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    bookId: Int,
    viewModel: DetailViewModel = hiltViewModel<DetailViewModel, DetailViewModelFactory> { factory ->
        factory.create(bookId)
    },
    backPressed: () -> Unit,
) {

    val uiState = viewModel.uiState.collectAsStateWithLifecycle(DetailUiState())

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val showCommentsSheet = remember { mutableStateOf(false) }

    val lifeCycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(Unit) {
        lifeCycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.event.collect { event ->
                when (event) {
                    DetailEvent.GoBack -> backPressed()
                    is DetailEvent.ShowAlert -> {}
                    DetailEvent.ShowCommentsDialog -> {
                        showCommentsSheet.value = true
                    }

                    DetailEvent.HideCommentsDialog -> {
                        if (sheetState.isVisible) {
                            runCatching { sheetState.hide() }
                        }
                        showCommentsSheet.value = false
                    }
                }
            }
        }
    }

    if (showCommentsSheet.value) {
        CommentsDialog(
            onDismissRequest = {
                showCommentsSheet.value = false
                viewModel.handleIntent(DetailIntent.DismissCommentsBottomSheet)
            },
            sheetState = sheetState,
            bookId = bookId
        )
    }


    DetailContent(
        modifier = Modifier
            .fillMaxSize()
            .testTag("detail-screen"),
        state = uiState.value,
        intent = viewModel::handleIntent
    )


}


@Composable
private fun DetailContent(
    modifier: Modifier,
    state: DetailUiState,
    intent: (DetailIntent) -> Unit,
) {
    Box(
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    intent(DetailIntent.BackPressed)
                }
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowLeft,
                    contentDescription = "back"
                )
            }
            Text(
                text = if (state.isLoading) "Detail" else state.book?.title ?: "",
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(all = 0.dp)
                .padding(top = 56.dp)
                .verticalScroll(rememberScrollState())
        ) {
            if (state.isLoading) {
                LoadingBox(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            } else {
                RemoteImageLoader(
                    state.book?.imageUrl ?: "",
                    contentDescription = "banner",
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
        }

        FloatingActionButton(
            onClick = {
                intent(DetailIntent.FabClicked)
            },
            modifier = Modifier
                .testTag("fab")
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "Add"
            )
        }

    }
}
