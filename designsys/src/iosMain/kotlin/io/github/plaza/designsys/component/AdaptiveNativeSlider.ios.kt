package io.github.plaza.designsys.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import io.github.plaza.designsys.theme.LocalPlazaDarkTheme
import io.github.plaza.designsys.theme.LocalReducedMotion
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sign

private val TrackInset = 14.dp
private val RestHalfWidth = 19.dp
private val SliderSpring = spring<Float>(dampingRatio = 0.72f, stiffness = 500f)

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
    val reducedMotion = LocalReducedMotion.current
    val haptics = rememberPlatformHaptics()
    val active = activeTrackColor ?: MaterialTheme.colorScheme.primary
    val inactive = inactiveTrackColor ?: if (dark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.12f)
    val span = valueRange.endInclusive - valueRange.start
    val adjustable = enabled && span > 0f
    val current = value.coerceIn(valueRange)
    val fraction = if (span > 0f) (current - valueRange.start) / span else 0f
    val latestFraction by rememberUpdatedState(fraction)
    val changeValue by rememberUpdatedState(onValueChange)
    val finish by rememberUpdatedState(onValueChangeFinished)
    var isDragging by remember { mutableStateOf(false) }
    var overscrollTarget by remember { mutableFloatStateOf(0f) }
    val expansion by animateFloatAsState(
        targetValue = if (isDragging) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else SliderSpring,
    )
    val overscroll by animateFloatAsState(
        targetValue = if (reducedMotion) 0f else overscrollTarget,
        animationSpec = if (reducedMotion || isDragging) snap() else SliderSpring,
    )
    Canvas(
        modifier = modifier.fillMaxWidth().height(52.dp)
            .alpha(if (adjustable) 1f else 0.45f)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(current, valueRange)
                if (adjustable) {
                    setProgress { target ->
                        val next = target.coerceIn(valueRange)
                        if (next == current) return@setProgress false
                        changeValue(next)
                        finish?.invoke()
                        true
                    }
                } else {
                    disabled()
                }
            }
            .pointerInput(enabled, valueRange) {
                if (!adjustable) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    val trackLeft = TrackInset.toPx()
                    val trackWidth = (size.width - 2f * trackLeft).coerceAtLeast(1f)
                    val halfWidth = RestHalfWidth.toPx().coerceAtMost(trackWidth / 2f)
                    val travel = trackWidth - 2f * halfWidth
                    val start = latestFraction
                    val thumbCenter = trackLeft + halfWidth + travel * start
                    val grabbedThumb = travel > 0f && abs(down.position.x - thumbCenter) <= halfWidth
                    var pointer = down.id
                    var pointerOffset = if (grabbedThumb) thumbCenter - down.position.x else 0f
                    var lastX = down.position.x + pointerOffset
                    var overscrollHapticEdge = 0
                    fun moveTo(positionX: Float) {
                        val raw = if (travel > 0f) {
                            (positionX - (trackLeft + halfWidth)) / travel
                        } else {
                            (positionX - trackLeft) / trackWidth
                        }
                        val excess = raw - raw.coerceIn(0f, 1f)
                        val edge = sign(excess).toInt()
                        if (edge != 0 && edge != overscrollHapticEdge) {
                            overscrollHapticEdge = edge
                            haptics.lightTap()
                        } else if (raw in 0.03f..0.97f) {
                            overscrollHapticEdge = 0
                        }
                        overscrollTarget = sign(excess) * (1f - exp(-abs(excess) * 4f)) * 8.dp.toPx()
                        changeValue(valueRange.start + span * raw.coerceIn(0f, 1f))
                    }
                    isDragging = true
                    try {
                        haptics.lightTap()
                        if (!grabbedThumb) moveTo(lastX)
                        while (true) {
                            val changes = awaitPointerEvent().changes
                            val change = changes.firstOrNull { it.id == pointer } ?: return@awaitEachGesture
                            if (!change.pressed && !change.changedToUp()) return@awaitEachGesture
                            changes.forEach { it.consume() }
                            val positionX = change.position.x + pointerOffset
                            if (positionX != lastX) {
                                lastX = positionX
                                moveTo(positionX)
                            }
                            if (!change.pressed) {
                                val remaining = changes.firstOrNull { it.pressed } ?: break
                                pointer = remaining.id
                                pointerOffset = lastX - remaining.position.x
                            }
                        }
                    } finally {
                        isDragging = false
                        overscrollTarget = 0f
                    }
                    finish?.invoke()
                }
            },
    ) {
        val trackLeft = TrackInset.toPx()
        val trackRight = size.width - trackLeft
        val trackWidth = trackRight - trackLeft
        if (trackWidth <= 0f) return@Canvas
        val shift = if (reducedMotion) 0f else overscroll
        val left = trackLeft + minOf(0f, shift * 0.45f)
        val right = trackRight + maxOf(0f, shift * 0.45f)
        val activeRight = left + (right - left) * fraction
        val trackHeight = 5.dp.toPx() + expansion * 1.dp.toPx()
        val origin = Offset(left, center.y - trackHeight / 2f)
        val radius = CornerRadius(trackHeight / 2f)
        drawRoundRect(inactive, origin, Size(right - left, trackHeight), radius)
        if (activeRight > left) {
            drawRoundRect(active, origin, Size(activeRight - left, trackHeight), radius)
        }
        val halfWidth = RestHalfWidth.toPx().coerceAtMost(trackWidth / 2f)
        val thumbCenterX = trackLeft + halfWidth + (trackWidth - 2f * halfWidth) * fraction + shift
        drawSliderThumb(thumbCenterX, expansion, dark)
    }
}

private fun DrawScope.drawSliderThumb(centerX: Float, expansion: Float, dark: Boolean) {
    val halfWidth = RestHalfWidth.toPx() + 7.dp.toPx() * expansion
    val halfHeight = 12.dp.toPx() + 4.dp.toPx() * expansion
    val topLeft = Offset(centerX - halfWidth, center.y - halfHeight)
    val thumbSize = Size(halfWidth * 2f, halfHeight * 2f)
    val radius = CornerRadius(halfHeight)
    val bottom = center.y + halfHeight
    val outline = Path().apply {
        addRoundRect(RoundRect(topLeft.x, topLeft.y, centerX + halfWidth, bottom, radius))
    }
    clipPath(outline, clipOp = ClipOp.Difference) {
        for (layer in 1..8) {
            val spread = 0.75.dp.toPx() * layer
            drawRoundRect(
                color = Color.Black.copy(alpha = (9 - layer) * 0.005f),
                topLeft = topLeft + Offset(-spread, 2.dp.toPx() - spread),
                size = Size(thumbSize.width + 2f * spread, thumbSize.height + 2f * spread),
                cornerRadius = CornerRadius(halfHeight + spread),
            )
        }
    }
    val glass = expansion.coerceIn(0f, 1f)
    fun highlight(alpha: Float) = lerp(Color.White, Color.White.copy(alpha = alpha), glass)
    val fill = Brush.verticalGradient(
        colors = if (dark) {
            listOf(highlight(0.26f), highlight(0.08f), highlight(0.18f))
        } else {
            listOf(highlight(0.42f), highlight(0.14f), highlight(0.28f))
        },
        startY = topLeft.y,
        endY = bottom,
    )
    drawRoundRect(fill, topLeft, thumbSize, radius)
    val restEdge = Color.Black.copy(alpha = 0.08f)
    val rim = Brush.verticalGradient(
        colors = listOf(
            lerp(restEdge, Color.White.copy(alpha = 0.94f), glass),
            lerp(restEdge, Color.White.copy(alpha = 0.24f), glass),
            lerp(restEdge, Color.White.copy(alpha = 0.72f), glass),
        ),
        startY = topLeft.y,
        endY = bottom,
    )
    drawRoundRect(rim, topLeft, thumbSize, radius, style = Stroke(0.5.dp.toPx() * (1f + glass)))
}
