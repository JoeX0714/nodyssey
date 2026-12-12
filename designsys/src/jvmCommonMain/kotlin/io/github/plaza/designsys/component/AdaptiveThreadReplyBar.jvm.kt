package io.github.plaza.designsys.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
actual fun AdaptiveThreadReplyBar(
    replyLabel: String,
    replyContentDescription: String,
    currentFloor: Int,
    totalFloor: Int?,
    progress: Float,
    progressContentDescription: String,
    onReply: () -> Unit,
    onOpenProgress: () -> Unit,
    modifier: Modifier,
    fallback: @Composable () -> Unit,
) = fallback()
