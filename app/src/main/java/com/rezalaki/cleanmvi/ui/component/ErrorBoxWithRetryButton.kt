package com.rezalaki.cleanmvi.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp


@Composable
fun ErrorBoxWithRetryButton(
    modifier: Modifier,
    errorMessage: String = "something went wrong!",
    onTryAgain: () -> Unit,
) {
    Column(
        modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = errorMessage,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onTryAgain
        ) {
            Row(
                modifier= Modifier.padding(vertical = 4.dp)
            ) {
                Text("try again")
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "try-again",
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorBoxWithRetryButtonPreview() {
    ErrorBoxWithRetryButton(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        errorMessage = "Network Error",
        onTryAgain = {}
    )
}