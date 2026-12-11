package io.github.nodyssey.ui.common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import io.github.plaza.core.net.SiteError
import io.github.plaza.designsys.theme.LocalReducedMotion
import io.github.plaza.designsys.theme.nativeControls

internal enum class PageStage { ERROR, EMPTY, SKELETON, CONTENT }

/** Only the visible pane changes identity; paging, refresh and item updates stay inside CONTENT. */
@Composable
internal fun PageStageTransition(
    stage: PageStage,
    error: SiteError?,
    loading: @Composable () -> Unit,
    failure: @Composable (SiteError) -> Unit,
    empty: @Composable () -> Unit = {},
    liftOnLoad: Boolean = false,
    content: @Composable () -> Unit,
) {
    val pane: @Composable (PageStage) -> Unit = { shown ->
        when (shown) {
            PageStage.SKELETON -> loading()
            PageStage.EMPTY -> empty()
            PageStage.CONTENT -> content()
            PageStage.ERROR -> error?.let { failure(it) }
        }
    }
    if (!nativeControls || LocalReducedMotion.current) {
        pane(stage)
        return
    }
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = stage,
        transitionSpec = {
            val fade = fadeIn(motion.defaultEffectsSpec())
            val enter = if (liftOnLoad && initialState == PageStage.SKELETON && targetState == PageStage.CONTENT) {
                fade + slideInVertically(motion.fastSpatialSpec()) { (it / 36).coerceAtMost(24) }
            } else {
                fade
            }
            (enter togetherWith fadeOut(motion.fastEffectsSpec())).using(null)
        },
        label = "pageStage",
    ) { shown ->
        // Only a passive skeleton can outlive its state. Outgoing lists and buttons must
        // release their paging observers, click handlers and accessibility actions immediately.
        if (shown == stage || shown == PageStage.SKELETON) pane(shown)
    }
}
