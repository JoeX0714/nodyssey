package io.github.plaza.designsys.component

import androidx.compose.runtime.Composable
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UINotificationFeedbackGenerator
import platform.UIKit.UINotificationFeedbackType
import platform.UIKit.UISelectionFeedbackGenerator

// Shared across controls so composing a list does not allocate generators per row.
private object IosPlatformHaptics : PlatformHaptics {
    private val selectionGenerator = UISelectionFeedbackGenerator().apply { prepare() }
    private val light = UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleLight).apply { prepare() }
    private val medium = UIImpactFeedbackGenerator(UIImpactFeedbackStyle.UIImpactFeedbackStyleMedium).apply { prepare() }
    private val notification = UINotificationFeedbackGenerator().apply { prepare() }

    override fun toggle() = selection()

    override fun refreshTriggered() = mediumTap()

    override fun selection() {
        selectionGenerator.selectionChanged()
        selectionGenerator.prepare()
    }

    override fun lightTap() {
        light.impactOccurred()
        light.prepare()
    }

    override fun mediumTap() {
        medium.impactOccurred()
        medium.prepare()
    }

    override fun success() = notify(UINotificationFeedbackType.UINotificationFeedbackTypeSuccess)

    override fun warning() = notify(UINotificationFeedbackType.UINotificationFeedbackTypeWarning)

    override fun error() = notify(UINotificationFeedbackType.UINotificationFeedbackTypeError)

    private fun notify(type: UINotificationFeedbackType) {
        notification.notificationOccurred(type)
        notification.prepare()
    }
}

val iosPlatformHaptics: PlatformHaptics get() = IosPlatformHaptics

@Composable
actual fun rememberPlatformHaptics(): PlatformHaptics = IosPlatformHaptics
