package com.example.bulu.util

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun VerticalScrollbarProxy(
    scrollState: ScrollState,
    modifier: Modifier = Modifier
)
