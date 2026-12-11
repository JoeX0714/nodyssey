package io.github.plaza.designsys.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.isOutOfBounds
import androidx.compose.ui.input.pointer.pointerInput
import io.github.plaza.designsys.theme.LocalPlazaDarkTheme
import io.github.plaza.designsys.theme.LocalReducedMotion
import io.github.plaza.designsys.theme.nativeControls
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PressHighlight(
    shape: Shape,
    enabled: Boolean = true,
    native: Boolean = nativeControls,
    pressScale: Float = 0.985f,
    content: @Composable (MutableInteractionSource?, Modifier) -> Unit,
) {
    if (!native || !enabled) {
        content(null, Modifier)
        return
    }

    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    var touching by remember { mutableStateOf(false) }
    // Clickable can defer PressInteraction in scroll containers. Observe touch-down without
    // consuming it until Foundation exposes immediate press feedback on the clickable itself.
    val touch = Modifier.pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
            touching = true
            try {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                    val change = event.changes.singleOrNull() ?: break
                    if (
                        change.id != down.id || !change.pressed || change.isConsumed ||
                        change.isOutOfBounds(size, extendedTouchPadding) ||
                        (change.position - down.position).getDistance() > viewConfiguration.touchSlop
                    ) {
                        break
                    }
                }
            } finally {
                touching = false
            }
        }
    }
    val active = touching || pressed
    val ink = MaterialTheme.colorScheme.onSurface
    val peak = if (LocalPlazaDarkTheme.current) 0.10f else 0.06f
    val fade = remember { Animatable(0f) }
    val release = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    LaunchedEffect(active, peak, release) {
        if (active) fade.snapTo(peak) else fade.animateTo(0f, release)
    }
    val overlay = touch.then(pressScaleModifier(touching, pressScale)).drawWithContent {
        drawContent()
        val alpha = if (touching || pressed) peak else fade.value
        if (alpha > 0f) drawOutline(shape.createOutline(size, layoutDirection, this), ink, alpha)
    }
    CompositionLocalProvider(LocalRippleConfiguration provides null) { content(source, overlay) }
}

@Composable
private fun pressScaleModifier(touching: Boolean, pressScale: Float): Modifier {
    if (pressScale == 1f || LocalReducedMotion.current) return Modifier

    val scale = remember { Animatable(1f) }
    LaunchedEffect(touching, pressScale) {
        if (touching) {
            delay(35)
            scale.animateTo(pressScale, PressInSpring)
        } else if (scale.value != 1f) {
            scale.animateTo(1f, ReleaseSpring)
        }
    }
    // Transform the drawn layer only. The clickable inside a Material Card keeps its full bounds,
    // including while a second tap lands during the rebound.
    return Modifier.drawWithCache {
        val layer = obtainGraphicsLayer()
        onDrawWithContent {
            val value = scale.value
            if (value == 1f) {
                drawContent()
            } else {
                layer.record { this@onDrawWithContent.drawContent() }
                layer.scaleX = value
                layer.scaleY = value
                drawLayer(layer)
            }
        }
    }
}

// A card moves only 0.015 in scale; the default float spring tolerance (0.01) would snap visibly.
private val PressInSpring = spring(dampingRatio = 0.9f, stiffness = 900f, visibilityThreshold = 0.0001f)
private val ReleaseSpring = spring(dampingRatio = 0.68f, stiffness = 550f, visibilityThreshold = 0.0001f)
