@file:OptIn(
    androidx.compose.ui.ExperimentalComposeUiApi::class,
    kotlinx.cinterop.ExperimentalForeignApi::class,
)

package io.github.plaza.designsys.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView
import io.github.plaza.designsys.theme.LocalPlazaDarkTheme
import io.github.plaza.designsys.theme.LocalPlazaFontScale
import io.github.plaza.designsys.theme.nativeControls
import kotlinx.cinterop.readValue
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGRectZero
import platform.UIKit.NSDirectionalEdgeInsetsMake
import platform.UIKit.NSFontAttributeName
import platform.UIKit.NSLayoutConstraint
import platform.UIKit.NSLineBreakByTruncatingTail
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled
import platform.UIKit.UIAction
import platform.UIKit.UIButton
import platform.UIKit.UIButtonConfiguration
import platform.UIKit.UIColor
import platform.UIKit.UIControlContentHorizontalAlignmentLeading
import platform.UIKit.UIFont
import platform.UIKit.UIFontMetrics
import platform.UIKit.UIFontWeightRegular
import platform.UIKit.UIFontWeightSemibold
import platform.UIKit.UIImage
import platform.UIKit.UIImageSymbolConfiguration
import platform.UIKit.UIImageSymbolWeightMedium
import platform.UIKit.UIImageView
import platform.UIKit.UILabel
import platform.UIKit.UILayoutConstraintAxisHorizontal
import platform.UIKit.UILayoutPriorityDefaultLow
import platform.UIKit.UILayoutPriorityRequired
import platform.UIKit.UIStackView
import platform.UIKit.UIStackViewAlignmentCenter
import platform.UIKit.UILayoutConstraintAxisVertical
import platform.UIKit.UIView
import platform.UIKit.UIViewAnimationOptionAllowUserInteraction
import platform.UIKit.UIViewAnimationOptionBeginFromCurrentState
import platform.UIKit.accessibilityLabel
import platform.UIKit.labelColor
import platform.UIKit.secondaryLabelColor
import platform.UIKit.systemFillColor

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
) {
    if (!nativeControls) {
        fallback()
        return
    }
    val dark = LocalPlazaDarkTheme.current
    val scale = LocalPlazaFontScale.current
    val tint = currentGlassTint()
    val accent = MaterialTheme.colorScheme.primary
    val host = remember { ThreadReplyBarHost() }
    val container = remember(host) { NativeClipContainer(host.material.view) }
    UIKitView(
        factory = { container },
        modifier = modifier.fillMaxWidth().height(52.dp).clipNativeToCompose(container),
        properties = NativeGlassInterop,
        update = {
            host.material.view.overrideUserInterfaceStyle = interfaceStyle(dark)
            host.material.update(tint.clear, tint.surface)
            host.events.reply = onReply
            host.events.openProgress = onOpenProgress
            host.reply.accessibilityLabel = replyContentDescription
            host.position.accessibilityLabel = progressContentDescription
            host.updateTypography(replyLabel, scale)
            host.current.text = currentFloor.toString()
            host.total.text = " / ${totalFloor ?: "…"}"
            host.track.fill.backgroundColor = accent.toUIColor()
            host.track.fraction = progress.coerceIn(0f, 1f)
        },
        onRelease = {
            host.events.reply = null
            host.events.openProgress = null
        },
    )
}

private class ReplyBarEvents {
    var reply: (() -> Unit)? = null
    var openProgress: (() -> Unit)? = null

    fun replyAction() = UIAction.actionWithHandler { reply?.invoke() }
    fun progressAction() = UIAction.actionWithHandler { openProgress?.invoke() }
}

private class ThreadReplyBarHost {
    val material = FloatingGlassMaterial(interactive = true, maximumRadius = 0.0)
    val events = ReplyBarEvents()
    val reply = UIButton.buttonWithConfiguration(UIButtonConfiguration.plainButtonConfiguration(), events.replyAction())
    val position = UIButton.buttonWithConfiguration(UIButtonConfiguration.plainButtonConfiguration(), events.progressAction())
    val current = UILabel().apply { textColor = UIColor.labelColor }
    val total = UILabel().apply { textColor = UIColor.secondaryLabelColor }
    val track = ReadingTrack()
    private val symbol = UIImageView(image = UIImage.systemImageNamed("slider.horizontal.3")).apply {
        tintColor = UIColor.secondaryLabelColor
    }
    private var appliedScale = 0f

    init {
        val content = material.view.contentView
        reply.contentHorizontalAlignment = UIControlContentHorizontalAlignmentLeading
        reply.setContentCompressionResistancePriority(UILayoutPriorityDefaultLow, forAxis = UILayoutConstraintAxisHorizontal)
        reply.setContentHuggingPriority(1f, forAxis = UILayoutConstraintAxisHorizontal)
        val numbers = UIStackView().apply {
            alignment = UIStackViewAlignmentCenter
            addArrangedSubview(current)
            addArrangedSubview(total)
            setCustomSpacing(6.0, afterView = total)
            addArrangedSubview(symbol)
        }
        val indicator = UIStackView().apply {
            axis = UILayoutConstraintAxisVertical
            spacing = 3.5
            userInteractionEnabled = false
            addArrangedSubview(numbers)
            addArrangedSubview(track)
        }
        listOf(current, total, symbol).forEach {
            it.setContentHuggingPriority(UILayoutPriorityRequired, forAxis = UILayoutConstraintAxisHorizontal)
            it.setContentCompressionResistancePriority(UILayoutPriorityRequired, forAxis = UILayoutConstraintAxisHorizontal)
        }
        position.configurationUpdateHandler = { button ->
            if (button != null) {
                UIView.animateWithDuration(if (button.highlighted) 0.08 else 0.2) {
                    button.alpha = if (button.highlighted) 0.55 else 1.0
                }
            }
        }
        content.addSubview(reply)
        content.addSubview(position)
        position.addSubview(indicator)
        reply.translatesAutoresizingMaskIntoConstraints = false
        position.translatesAutoresizingMaskIntoConstraints = false
        indicator.translatesAutoresizingMaskIntoConstraints = false
        NSLayoutConstraint.activateConstraints(
            listOf(
                reply.leadingAnchor.constraintEqualToAnchor(content.leadingAnchor),
                reply.topAnchor.constraintEqualToAnchor(content.topAnchor),
                reply.bottomAnchor.constraintEqualToAnchor(content.bottomAnchor),
                reply.trailingAnchor.constraintEqualToAnchor(position.leadingAnchor),
                position.trailingAnchor.constraintEqualToAnchor(content.trailingAnchor),
                position.topAnchor.constraintEqualToAnchor(content.topAnchor),
                position.bottomAnchor.constraintEqualToAnchor(content.bottomAnchor),
                indicator.leadingAnchor.constraintEqualToAnchor(position.leadingAnchor, constant = 14.0),
                indicator.trailingAnchor.constraintEqualToAnchor(position.trailingAnchor, constant = -20.0),
                indicator.centerYAnchor.constraintEqualToAnchor(position.centerYAnchor),
                track.heightAnchor.constraintEqualToConstant(3.5),
            ),
        )
    }

    fun updateTypography(label: String, scale: Float) {
        if (appliedScale == scale && reply.configuration?.title == label) return
        appliedScale = scale
        val metrics = UIFontMetrics.defaultMetrics
        reply.configuration = UIButtonConfiguration.plainButtonConfiguration().apply {
            title = label
            titleLineBreakMode = NSLineBreakByTruncatingTail
            image = UIImage.systemImageNamed("arrowshape.turn.up.left")
            imagePadding = 8.0
            contentInsets = NSDirectionalEdgeInsetsMake(0.0, 20.0, 0.0, 0.0)
            baseForegroundColor = UIColor.labelColor.colorWithAlphaComponent(0.76)
            preferredSymbolConfigurationForImage = UIImageSymbolConfiguration.configurationWithPointSize(
                16.0 * scale, weight = UIImageSymbolWeightMedium,
            )
            titleTextAttributesTransformer = { attributes ->
                attributes.orEmpty() + (NSFontAttributeName to metrics.scaledFontForFont(UIFont.systemFontOfSize(15.5 * scale)))
            }
        }
        reply.titleLabel?.numberOfLines = 1
        current.font = metrics.scaledFontForFont(UIFont.monospacedDigitSystemFontOfSize(14.5 * scale, weight = UIFontWeightSemibold))
        total.font = metrics.scaledFontForFont(UIFont.monospacedDigitSystemFontOfSize(14.0 * scale, weight = UIFontWeightRegular))
        current.adjustsFontForContentSizeCategory = true
        total.adjustsFontForContentSizeCategory = true
        symbol.preferredSymbolConfiguration = UIImageSymbolConfiguration.configurationWithPointSize(
            14.5 * scale, weight = UIImageSymbolWeightMedium,
        )
    }
}

private class ReadingTrack : UIView(frame = CGRectZero.readValue()) {
    val fill = UIView()
    var fraction = 0f
        set(value) {
            if (field == value) return
            field = value
            setNeedsLayout()
        }

    init {
        backgroundColor = UIColor.systemFillColor
        clipsToBounds = true
        addSubview(fill)
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        val width = bounds.useContents { size.width }
        val height = bounds.useContents { size.height }
        if (width <= 0.0 || height <= 0.0) return
        layer.cornerRadius = height / 2
        fill.layer.cornerRadius = height / 2
        val target = CGRectMake(0.0, 0.0, maxOf(6.0, width * fraction).coerceAtMost(width), height)
        if (window == null || fill.bounds.useContents { size.width == 0.0 } || UIAccessibilityIsReduceMotionEnabled()) {
            fill.setFrame(target)
        } else {
            UIView.animateWithDuration(
                duration = 0.18,
                delay = 0.0,
                options = UIViewAnimationOptionBeginFromCurrentState or UIViewAnimationOptionAllowUserInteraction,
                animations = { fill.setFrame(target) },
                completion = null,
            )
        }
    }
}
