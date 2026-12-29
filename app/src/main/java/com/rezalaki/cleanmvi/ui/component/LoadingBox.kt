package com.rezalaki.cleanmvi.ui.component

import android.text.Layout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp


@Composable
fun LoadingBox(
    modifier: Modifier
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            modifier = Modifier.size(32.dp)
        )
    }
}


@Preview(showBackground = true)
@Composable
private fun LoadingBoxPreview() {
    LoadingBox(Modifier.size(150.dp))
}