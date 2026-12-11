package io.github.nodyssey.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import io.github.plaza.designsys.component.PlatformHaptics
import io.github.plaza.designsys.component.rememberPlatformHaptics
import io.github.plaza.designsys.theme.nativeControls

/** The first committed value is a baseline, including when a restored route enters composition. */
@Composable
internal fun <T> IosHapticOnChange(
    value: T,
    identity: Any? = Unit,
    onChange: PlatformHaptics.(previous: T, current: T) -> Unit,
) {
    if (!nativeControls) return
    val previous = remember(identity) { PreviousValue(value) }
    val haptics = rememberPlatformHaptics()
    SideEffect {
        val old = previous.value
        previous.value = value
        if (old != value) haptics.onChange(old, value)
    }
}

private class PreviousValue<T>(var value: T)
