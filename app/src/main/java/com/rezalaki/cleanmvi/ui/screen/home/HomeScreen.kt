package com.rezalaki.cleanmvi.ui.screen.home

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.rezalaki.cleanmvi.domain.model.BookDomain
import com.rezalaki.cleanmvi.ui.component.ErrorBoxWithRetryButton
import com.rezalaki.cleanmvi.ui.component.LoadingBox
import com.rezalaki.cleanmvi.ui.component.RemoteImageLoader
import kotlin.system.exitProcess


@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    goToDetailScreen: (bookId: Int) -> Unit,
    goToSettings: () -> Unit,
) {

    val uiState = viewModel.uiState.collectAsStateWithLifecycle(HomeUiState())
    val searchbarText by viewModel.searchQuery.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val paginatedBooks = viewModel.pagedBooks.collectAsLazyPagingItems()

    val lifeCycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(Unit) {
        lifeCycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.event.collect { event ->
                when (event) {
                    is HomeEvent.GoToDetails -> goToDetailScreen(event.bookId)
                    is HomeEvent.ShowAlert -> Toast.makeText(
                        context, event.message,
                        Toast.LENGTH_SHORT
                    ).show()

                    is HomeEvent.ExitApplication -> exitProcess(0)
                    is HomeEvent.GoToSettings -> goToSettings()
                }
            }
        }
    }

    BackHandler {
        viewModel.handleIntent(HomeIntent.BackPressed)
    }

    HomeContent(
        searchbarText = searchbarText,
        modifier = Modifier.fillMaxSize().testTag("home-screen"),
        state = uiState.value,
        handleIntent = viewModel::handleIntent,
        paginatedBooks = paginatedBooks
    )

}

private val gridColumns = StaggeredGridCells.Fixed(2)
private val gridPadding = PaddingValues(12.dp)
private val gridSpacing = Arrangement.spacedBy(12.dp)

@Composable
private fun HomeContent(
    modifier: Modifier,
    searchbarText: String,
    paginatedBooks: LazyPagingItems<BookDomain>,
    state: HomeUiState,
    handleIntent: (HomeIntent) -> Unit,
) {

    if (state.showExitDialog) {
        AlertDialog(
            onDismissRequest = { handleIntent(HomeIntent.CloseDialog) },
            icon = {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = { Text("Sure to exit?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        handleIntent(HomeIntent.ExitApp)
                    }
                ) {
                    Text("Yes, leave now")
                }
            },
            dismissButton = {
                TextButton(onClick = { handleIntent(HomeIntent.CloseDialog) }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SearchBar(
                modifier = Modifier.weight(1f),
                value = searchbarText,
                onChange = { txt ->
                    handleIntent(HomeIntent.UpdateSearchbar(txt))
                }
            )
            IconButton(
                modifier = Modifier.size(48.dp),
                onClick = {
                    handleIntent(HomeIntent.SettingsClicked)
                }
            ) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "settings"
                )
            }
        }

        when {
            paginatedBooks.loadState.refresh is LoadState.NotLoading &&
                    paginatedBooks.itemCount == 0 &&
                    paginatedBooks.loadState.source.refresh is LoadState.NotLoading &&
                    searchbarText.length > 3 ->
                Text(
                    "No Result found for: \n${searchbarText}",
                    modifier = Modifier
                        .testTag("no-result")
                        .fillMaxWidth()
                        .padding(all = 40.dp),
                    textAlign = TextAlign.Center
                )

            searchbarText.length < 3 ->
                Text(
                    "find your book by searching at top",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = 40.dp),
                    textAlign = TextAlign.Center
                )

            paginatedBooks.loadState.refresh is LoadState.Loading &&
                    paginatedBooks.itemCount == 0 ->
                LoadingBox(Modifier.fillMaxSize())

            else ->
                LazyVerticalStaggeredGrid(
                    columns = gridColumns,
                    modifier = Modifier
                        .testTag("lazy-column")
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = gridPadding,
                    horizontalArrangement = gridSpacing,
                    verticalItemSpacing = 12.dp,
                    state = rememberLazyStaggeredGridState(),
                ) {
                    items(
                        count = paginatedBooks.itemCount,
                        key = paginatedBooks.itemKey { "${it.cover_i}_${it.title}" },
                        contentType = { "book_card" },
                    ) { index ->
                        paginatedBooks[index]?.let { book ->
                            BookItem(
                                book = book,
                                onClicked = { selectedBook ->
                                    handleIntent(HomeIntent.BookClicked(selectedBook.cover_i))
                                }
                            )
                        }
                    }

                    val appendState = paginatedBooks.loadState.append
                    if (appendState is LoadState.Loading || appendState is LoadState.Error) {
                        item(
                            key = "append_footer",
                            span = StaggeredGridItemSpan.FullLine,
                            contentType = "append_footer"
                        ) {
                            when (appendState) {
                                is LoadState.Loading -> Text(
                                    text = "Loading...",
                                    fontSize = 18.sp,
                                    modifier = Modifier
                                        .testTag("api-loading")
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp),
                                    textAlign = TextAlign.Center,
                                )

                                is LoadState.Error -> ErrorBoxWithRetryButton(
                                    modifier = Modifier
                                        .testTag("api-error")
                                        .fillMaxWidth()
                                        .padding(top = 24.dp, bottom = 56.dp),
                                    onTryAgain = { paginatedBooks.retry() },
                                    errorMessage = appendState.error.message ?: "default err"
                                )

                                else -> Unit
                            }
                        }
                    }
                }

        }

    }

}


@Composable
private fun SearchBar(
    modifier: Modifier,
    value: String,
    onChange: (String) -> Unit,
) {
    Box(modifier) {
        TextField(
            modifier = Modifier.fillMaxWidth().testTag("searchbar"),
            value = value,
            onValueChange = onChange,
            placeholder = {
                Text("book title...", color = MaterialTheme.colorScheme.secondaryFixed)
            }
        )
        if (value.isNotEmpty())
            IconButton(
                onClick = { onChange("") },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "close",
                )
            }
    }
}


@Composable
private fun BookItem(
    book: BookDomain,
    onClicked: (BookDomain) -> Unit
) {
    Card(
        modifier = Modifier
            .testTag("bookitem")
            .fillMaxWidth()
            .padding(horizontal = 0.dp, vertical = 0.dp)
            .clickable {
                onClicked(book)
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 3.dp,
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            RemoteImageLoader(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f),
                url = book.imageUrl,
                contentDescription = book.title,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = book.title,
            )
        }
    }
}



@Preview(showBackground = true)
@Composable
private fun BookItemPreview() {
    BookItem(
        book = BookDomain(
            1,
            "sample title of book",
            "",
            ""
        )
    ) {

    }
}


@Preview(showBackground = true)
@Composable
private fun SearchBarPreview() {
    SearchBar(
        modifier = Modifier.fillMaxWidth(),
        ""
    ) {

    }
}
