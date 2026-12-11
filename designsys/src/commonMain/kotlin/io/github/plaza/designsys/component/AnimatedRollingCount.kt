package io.github.plaza.designsys.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import io.github.plaza.designsys.theme.LocalReducedMotion
import io.github.plaza.designsys.theme.TABULAR_FIGURES
import io.github.plaza.designsys.theme.nativeControls

/** Keeps the label still while the trailing count rolls in the direction of the change. */
@Composable
fun AnimatedRollingCount(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
) {
    if (!nativeControls || LocalReducedMotion.current) {
        Text(text, modifier = modifier, style = style)
        return
    }
    val digits = text.takeLastWhile { it in '0'..'9' }
    if (digits.toLongOrNull() == null) {
        Text(text, modifier = modifier, style = style)
        return
    }
    val prefix = text.dropLast(digits.length)
    val numericStyle = style.copy(fontFeatureSettings = TABULAR_FIGURES)
    val motion = MaterialTheme.motionScheme
    Row(modifier.clearAndSetSemantics { this.text = AnnotatedString(text) }, verticalAlignment = Alignment.CenterVertically) {
        if (prefix.isNotEmpty()) Text(prefix, style = style)
        key(prefix) {
            AnimatedContent(
                targetState = digits,
                contentKey = { it.toLong() },
                modifier = Modifier.clipToBounds(),
                transitionSpec = {
                    val direction = if (targetState.toLong() > initialState.toLong()) 1 else -1
                    (slideInVertically(motion.fastSpatialSpec()) { direction * it } + fadeIn(motion.fastEffectsSpec()))
                        .togetherWith(slideOutVertically(motion.fastSpatialSpec()) { -direction * it } + fadeOut(motion.fastEffectsSpec()))
                },
                label = "rollingCount",
            ) { value -> Text(value, style = numericStyle) }
        }
    }
}
