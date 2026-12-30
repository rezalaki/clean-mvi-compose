package com.rezalaki.cleanmvi.ui.screen.detail.comment_dialog

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.rezalaki.cleanmvi.data.model.comment.CommentEntity
import com.rezalaki.cleanmvi.ui.component.ConfirmDialog
import kotlinx.coroutines.flow.collectLatest


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsDialog(
    bookId: Int,
    viewModel: CommentsViewModel = hiltViewModel<CommentsViewModel, CommentsViewModelFactory> { factory ->
        factory.create(bookId)
    },
    onDismissRequest: () -> Unit,
    sheetState: SheetState,
) {

    val inputValueString = viewModel.inputValue.collectAsStateWithLifecycle()

    val commentList = viewModel.comments.collectAsStateWithLifecycle()


    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(Unit) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.error.collectLatest { err ->
                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
            }
        }
    }

    var showConfirmDialog by rememberSaveable { mutableStateOf(false) }
    var deleteCommentEntity by rememberSaveable { mutableStateOf<CommentEntity?>(null) }
    if (showConfirmDialog) {
        ConfirmDialog(
            title = "Delete Comment",
            body = "Are you sure to delete this comment?",
            onDismiss = {
                showConfirmDialog = false
            },
            onConfirm = {
                viewModel.deleteComment(deleteCommentEntity!!)
                showConfirmDialog = false
            },
        )
    }


    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier
            .statusBarsPadding()
            .defaultMinSize(minHeight = 250.dp)
    ) {
        CommentsContent(
            inputValueString = inputValueString.value,
            commentList = commentList.value,
            onInputUpdate = viewModel::updateInput,
            onSaveComment = viewModel::insertComment,
            onDelete = { comment ->
                deleteCommentEntity = comment
                showConfirmDialog = true
            },
            onBack = onDismissRequest
        )
    }

}


@Composable
private fun CommentsContent(
    inputValueString: String,
    commentList: List<CommentEntity>,
    onInputUpdate: (String) -> Unit,
    onSaveComment: () -> Unit,
    onDelete: (CommentEntity) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Text(
                text = "Comments",
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 48.dp),
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .weight(1F)
        ) {
            if (commentList.isEmpty()) {

                item {
                    Text(
                        "No Comment Found!",
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(top = 48.dp),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        textAlign = TextAlign.Center,
                    )
                }

            } else {
                items(commentList, key = { it.id }) { commentItem ->
                    CommentItem(
                        commentItem,
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        onDeleteComment = { onDelete(commentItem) }
                    )
                }
            }

        }
        InputBar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            value = inputValueString,
            onChange = onInputUpdate,
            onSend = onSaveComment
        )
    }
}


@Composable
private fun CommentItem(
    comment: CommentEntity,
    modifier: Modifier,
    onDeleteComment: () -> Unit,
) {
    Row(modifier) {
        Column(modifier= Modifier.weight(1F)) {
            Text(
                comment.body,
                fontSize = 17.sp
            )
            Text(
                comment.time,
                textAlign = TextAlign.Start,
                fontSize = 13.sp
            )
        }
        IconButton(
            onClick = onDeleteComment
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "delete",
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun CommentItemPreview() {
    CommentItem(
        comment = CommentEntity(1, "sample", 22, "23:45"),
        modifier = Modifier.fillMaxWidth(),
        onDeleteComment = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun InputBarPreview() {
    InputBar(
        modifier = Modifier.fillMaxWidth(),
        value = "asd",
        onChange = {},
        onSend = {}
    )
}

@Composable
private fun InputBar(
    modifier: Modifier = Modifier,
    value: String,
    onChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    TextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier
            .testTag("input")
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.secondary,
                shape = RoundedCornerShape(16.dp)
            ),
        placeholder = {
            Text("type your comment")
        },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(
                    modifier= Modifier.testTag("send"),
                    onClick = onSend
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send"
                    )
                }
            }
        },
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        )
    )
}