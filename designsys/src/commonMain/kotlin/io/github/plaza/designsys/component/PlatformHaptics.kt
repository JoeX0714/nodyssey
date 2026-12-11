package io.github.plaza.designsys.component

import androidx.compose.runtime.Composable

/** Semantic feedback for user interactions. Android and desktop use the no-op implementation. */
interface PlatformHaptics {
    fun toggle()

    /** The drag just crossed the refresh threshold. */
    fun refreshTriggered()

    fun selection() {}

    fun lightTap() {}

    fun mediumTap() {}

    fun success() {}

    fun warning() {}

    fun error() {}
}

@Composable
expect fun rememberPlatformHaptics(): PlatformHaptics
