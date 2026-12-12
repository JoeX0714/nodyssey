@file:OptIn(
    androidx.compose.ui.ExperimentalComposeUiApi::class,
    kotlinx.cinterop.ExperimentalForeignApi::class,
)

package io.github.plaza.designsys.component

import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import io.github.plaza.designsys.theme.LocalPlazaDarkTheme
import platform.UIKit.UIAction
import platform.UIKit.UIControlEventTouchCancel
import platform.UIKit.UIControlEventTouchDown
import platform.UIKit.UIControlEventTouchUpInside
import platform.UIKit.UIControlEventTouchUpOutside
import platform.UIKit.UIControlEventValueChanged
import platform.UIKit.UISlider

@Composable
actual fun AdaptiveNativeSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier,
    enabled: Boolean,
    onValueChangeFinished: (() -> Unit)?,
    activeTrackColor: Color?,
    inactiveTrackColor: Color?,
) {
    val dark = LocalPlazaDarkTheme.current
    val events = remember { SliderEvents() }
    val minimumTint = remember(activeTrackColor) { activeTrackColor?.toUIColor() }
    val maximumTint = remember(inactiveTrackColor) { inactiveTrackColor?.toUIColor() }
    UIKitView(
        factory = { UISlider().apply { continuous = true }.also(events::attach) },
        modifier = modifier.heightIn(min = 44.dp),
        properties = UIKitInteropProperties(
            interactionMode = UIKitInteropInteractionMode.NonCooperative,
            isNativeAccessibilityEnabled = true,
        ),
        update = { slider ->
            events.onChange = onValueChange
            events.onFinish = onValueChangeFinished
            slider.overrideUserInterfaceStyle = interfaceStyle(dark)
            slider.enabled = enabled
            if (slider.minimumValue != valueRange.start) slider.minimumValue = valueRange.start
            if (slider.maximumValue != valueRange.endInclusive) slider.maximumValue = valueRange.endInclusive
            if (!slider.tracking) slider.value = value.coerceIn(valueRange)
            if (slider.minimumTrackTintColor != minimumTint) slider.minimumTrackTintColor = minimumTint
            if (slider.maximumTrackTintColor != maximumTint) slider.maximumTrackTintColor = maximumTint
        },
        onRelease = { events.release() },
    )
}

private class SliderEvents {
    var onChange: ((Float) -> Unit)? = null
    var onFinish: (() -> Unit)? = null
    private var tracking = false

    fun attach(slider: UISlider) {
        slider.addAction(UIAction.actionWithHandler { tracking = true }, forControlEvents = UIControlEventTouchDown)
        slider.addAction(
            UIAction.actionWithHandler { action ->
                val control = action?.sender as? UISlider ?: return@actionWithHandler
                if (control.tracking) tracking = true
                onChange?.invoke(control.value)
            },
            forControlEvents = UIControlEventValueChanged,
        )
        slider.addAction(
            UIAction.actionWithHandler {
                if (!tracking) return@actionWithHandler
                tracking = false
                onFinish?.invoke()
            },
            forControlEvents = UIControlEventTouchUpInside or UIControlEventTouchUpOutside,
        )
        slider.addAction(UIAction.actionWithHandler { tracking = false }, forControlEvents = UIControlEventTouchCancel)
    }

    fun release() {
        tracking = false
        onChange = null
        onFinish = null
    }
}
