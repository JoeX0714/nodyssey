package io.github.nodyssey.ui.postdetail

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.nodyssey.core.NodeSeekSite
import io.github.nodyssey.ui.common.BottomBarBand
import io.github.nodyssey.ui.common.FloatingBottomBarVisibility
import io.github.nodyssey.ui.common.PlazaSheet
import io.github.nodyssey.ui.common.bottomBarInset
import io.github.nodyssey.ui.resources.Res
import io.github.nodyssey.ui.resources.action_close
import io.github.nodyssey.ui.resources.page_jump_at_page
import io.github.nodyssey.ui.resources.page_jump_go
import io.github.nodyssey.ui.resources.page_jump_latest
import io.github.nodyssey.ui.resources.page_jump_resume_title
import io.github.nodyssey.ui.resources.post_floor_entry
import io.github.nodyssey.ui.resources.post_floor_jump
import io.github.nodyssey.ui.resources.post_floor_position
import io.github.nodyssey.ui.resources.post_floor_range
import io.github.nodyssey.ui.resources.post_open_original
import io.github.nodyssey.ui.resources.post_reading_current
import io.github.nodyssey.ui.resources.post_reading_first
import io.github.nodyssey.ui.resources.post_reading_go_to
import io.github.nodyssey.ui.resources.post_reading_latest
import io.github.nodyssey.ui.resources.post_reading_original
import io.github.nodyssey.ui.resources.post_reading_original_position
import io.github.nodyssey.ui.resources.post_reading_progress
import io.github.nodyssey.ui.resources.post_reading_release
import io.github.nodyssey.ui.resources.post_reading_resume
import io.github.nodyssey.ui.resources.post_reading_total
import io.github.nodyssey.ui.resources.post_reply_action
import io.github.nodyssey.ui.resources.post_reply_thread
import io.github.plaza.designsys.component.AdaptiveGlassButton
import io.github.plaza.designsys.component.AdaptiveNativeSlider
import io.github.plaza.designsys.component.AdaptiveThreadReplyBar
import io.github.plaza.designsys.component.GlassAction
import io.github.plaza.designsys.component.PlazaIcon
import io.github.plaza.designsys.component.PlazaIcons
import io.github.plaza.designsys.component.iosPressScale
import io.github.plaza.designsys.component.liquidGlassInteractive
import io.github.plaza.designsys.component.rememberPlatformHaptics
import io.github.plaza.designsys.theme.FloatingCapsuleShape
import io.github.plaza.designsys.theme.GlassSurfaceStyle
import io.github.plaza.designsys.theme.LocalEinkMode
import io.github.plaza.designsys.theme.LocalLiquidGlassBackdrop
import io.github.plaza.designsys.theme.LocalPlazaDarkTheme
import io.github.plaza.designsys.theme.LocalPlazaLayers
import io.github.plaza.designsys.theme.TABULAR_FIGURES
import io.github.plaza.designsys.theme.backdropGlass
import io.github.plaza.designsys.theme.glassChromeSurface
import io.github.plaza.designsys.theme.nativeControls
import io.github.plaza.designsys.theme.readableWidth
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
internal fun ThreadReadingControls(
    currentFloor: Int,
    lastFloor: Int?,
    onJump: () -> Unit,
    onReply: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    bottomInset: Dp = 0.dp,
) {
    val inset = bottomBarInset(bottomInset)
    if (nativeControls || LocalPlazaLayers.current.frostedGlass) {
        val visibility = remember { MutableTransitionState(false) }
        visibility.targetState = visible
        FloatingBottomBarVisibility(visibleState = visibility, modifier = modifier) {
            // Include the safe area in the sliding content so the row starts below the screen,
            // not partly visible in the home-indicator area before its entrance.
            val rowModifier = Modifier.padding(bottom = inset)
            if (nativeControls) {
                val haptics = rememberPlatformHaptics()
                val replyLabel = stringResource(Res.string.post_reply_thread)
                BottomBarBand(rowModifier.readableWidth().padding(horizontal = 16.dp)) {
                    AdaptiveThreadReplyBar(
                        replyLabel = replyLabel,
                        replyContentDescription = replyLabel,
                        currentFloor = currentFloor,
                        totalFloor = lastFloor,
                        progress = lastFloor?.takeIf { it > 0 }?.let {
                            (currentFloor.toFloat() / it).coerceIn(0f, 1f)
                        } ?: 0f,
                        progressContentDescription = stringResource(Res.string.post_floor_position, currentFloor),
                        onReply = {
                            haptics.mediumTap()
                            onReply()
                        },
                        onOpenProgress = {
                            haptics.lightTap()
                            onJump()
                        },
                    ) {
                        ThreadReadingControlsRow(currentFloor, lastFloor, onJump, onReply)
                    }
                }
            } else {
                ThreadReadingControlsRow(currentFloor, lastFloor, onJump, onReply, rowModifier)
            }
        }
    } else if (visible) {
        ThreadReadingControlsRow(currentFloor, lastFloor, onJump, onReply, modifier.padding(bottom = inset))
    }
}

@Composable
private fun ThreadReadingControlsRow(
    currentFloor: Int,
    lastFloor: Int?,
    onJump: () -> Unit,
    onReply: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberPlatformHaptics()
    fun openJump() {
        haptics.lightTap()
        onJump()
    }
    fun reply() {
        haptics.mediumTap()
        onReply()
    }
    val layers = LocalPlazaLayers.current
    val darkTheme = LocalPlazaDarkTheme.current
    val einkMode = LocalEinkMode.current
    val backdrop = LocalLiquidGlassBackdrop.current
    val positionLabel = if (currentFloor == 0) {
        stringResource(Res.string.post_reading_original_position)
    } else {
        stringResource(Res.string.post_floor_position, currentFloor)
    }
    BottomBarBand(modifier.readableWidth().padding(horizontal = 12.dp)) {
        Box(
            Modifier.fillMaxWidth().padding(horizontal = 60.dp).align(Alignment.Center),
            contentAlignment = Alignment.Center,
        ) {
            val positionText = if (currentFloor == 0) stringResource(Res.string.post_reading_original) else "$currentFloor / ${lastFloor ?: "…"}"
            AdaptiveGlassButton(
                action = GlassAction(positionLabel, ::openJump, title = positionText),
                modifier = Modifier.widthIn(min = 104.dp).heightIn(min = 48.dp),
                floating = true,
            ) {
                Surface(
                    onClick = ::openJump,
                    modifier = Modifier
                        .widthIn(min = 104.dp)
                        .heightIn(min = 48.dp)
                        .iosPressScale(immediate = true)
                        .then(
                            if (layers.backdropGlass) {
                                Modifier
                                    .liquidGlassInteractive(FloatingCapsuleShape)
                                    .glassChromeSurface(
                                        layers = layers,
                                        darkTheme = darkTheme,
                                        shape = FloatingCapsuleShape,
                                        elevated = true,
                                        backdrop = backdrop,
                                        style = GlassSurfaceStyle.Navigation,
                                    )
                            } else {
                                Modifier
                            },
                        )
                        .semantics { contentDescription = positionLabel },
                    shape = FloatingCapsuleShape,
                    color = if (layers.backdropGlass) Color.Transparent else layers.raised,
                    shadowElevation = if (einkMode || layers.backdropGlass) 0.dp else 2.dp,
                ) {
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text(
                            if (currentFloor == 0) stringResource(Res.string.post_reading_original) else "$currentFloor / ${lastFloor ?: "…"}",
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = TABULAR_FIGURES),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        // A circle, like the back button: a floating square button has no long edge for a capsule.
        val fabShape = CircleShape
        AdaptiveGlassButton(
            action = GlassAction(
                label = stringResource(Res.string.post_reply_action),
                onClick = ::reply,
                symbol = "arrowshape.turn.up.left",
                prominent = true,
            ),
            modifier = Modifier.align(Alignment.CenterEnd).size(48.dp),
        ) {
            FloatingActionButton(
                onClick = ::reply,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(48.dp)
                    .iosPressScale(immediate = true)
                    .then(
                        if (layers.backdropGlass) {
                            val scheme = MaterialTheme.colorScheme
                            Modifier
                                .liquidGlassInteractive(fabShape)
                                .glassChromeSurface(
                                    layers = layers,
                                    darkTheme = darkTheme,
                                    shape = fabShape,
                                    elevated = true,
                                    backdrop = backdrop,
                                    hueTint = scheme.primary,
                                    surfaceTint = lerp(
                                        scheme.primaryContainer,
                                        scheme.primary,
                                        if (darkTheme) 0.16f else 0.10f,
                                    ).copy(alpha = if (darkTheme) 0.46f else 0.48f),
                                )
                        } else {
                            Modifier
                        },
                    ),
                shape = fabShape,
                containerColor =
                if (layers.backdropGlass) {
                    Color.Transparent
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                elevation =
                if (layers.backdropGlass) {
                    FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp)
                } else {
                    FloatingActionButtonDefaults.elevation(defaultElevation = if (einkMode) 0.dp else 2.dp)
                },
            ) {
                PlazaIcon(PlazaIcons.Reply, stringResource(Res.string.post_reply_action), Modifier.size(24.dp))
            }
        }
    }
}

internal data class ThreadFloorPreview(
    val floor: Int,
    val author: String,
    val timestamp: String?,
    val snippet: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ThreadFloorJumpSheet(
    currentFloor: Int,
    maxFloor: Int,
    onDismiss: () -> Unit,
    onGo: (Int) -> Unit,
    onOriginal: () -> Unit,
    onLatest: () -> Unit,
    onResume: (() -> Unit)?,
    resolveFloorPreview: (Int) -> ThreadFloorPreview? = { null },
) {
    if (nativeControls) {
        PlazaSheet(onDismiss = onDismiss, fitNativeSheetContent = true) {
            NativeReadingProgress(currentFloor, maxFloor, onDismiss, onGo, onOriginal, onLatest, onResume, resolveFloorPreview)
        }
        return
    }
    var input by rememberSaveable { mutableStateOf(currentFloor.toString()) }
    val target = input.toIntOrNull()?.takeIf { it in 0..maxFloor }
    val invalid = input.isNotEmpty() && target == null
    val haptics = rememberPlatformHaptics()
    fun goTo(floor: Int) {
        if (floor != currentFloor) haptics.selection()
        onGo(floor)
    }
    val title = stringResource(Res.string.post_floor_jump)
    PlazaSheet(
        onDismiss = onDismiss,
        fitNativeSheetContent = true,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
                .semantics { paneTitle = title },
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter(Char::isDigit).take(10) },
                    modifier = Modifier.weight(1f),
                    label = { Text(stringResource(Res.string.post_floor_entry)) },
                    singleLine = true,
                    isError = invalid,
                    supportingText = if (invalid) ({ Text(stringResource(Res.string.post_floor_range, maxFloor)) }) else null,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { target?.let(::goTo) }),
                )
                FilledTonalButton(onClick = { target?.let(::goTo) }, enabled = target != null) {
                    Text(stringResource(Res.string.page_jump_go))
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TextButton(onClick = {
                    haptics.selection()
                    onOriginal()
                }) {
                    Text(stringResource(Res.string.post_open_original))
                }
                TextButton(onClick = {
                    haptics.selection()
                    onLatest()
                }) {
                    Text(stringResource(Res.string.page_jump_latest))
                }
                if (onResume != null) {
                    TextButton(onClick = {
                        haptics.selection()
                        onResume()
                    }) {
                        Text(stringResource(Res.string.page_jump_resume_title))
                    }
                }
            }
        }
    }
}

private const val SLIDER_EDGE = 0.02f

private fun sliderPositionToFloor(position: Float, maxFloor: Int): Int {
    if (maxFloor <= 0) return 0
    if (maxFloor == 1) return if (position >= 0.5f) 1 else 0
    val fraction = (position / maxFloor).coerceIn(0f, 1f)
    if (fraction <= SLIDER_EDGE) return 0
    if (fraction >= 1f - SLIDER_EDGE) return maxFloor
    if (maxFloor == 2) return 1
    val interior = ((fraction - SLIDER_EDGE) / (1f - 2f * SLIDER_EDGE)).coerceIn(0f, 1f)
    return 1 + (interior * (maxFloor - 2)).roundToInt()
}

private fun floorToSliderPosition(floor: Int, maxFloor: Int): Float {
    if (maxFloor <= 0 || floor <= 0) return 0f
    if (floor >= maxFloor) return maxFloor.toFloat()
    if (maxFloor == 2) return 1f
    val interior = (floor - 1).toFloat() / (maxFloor - 2)
    return maxFloor * (SLIDER_EDGE + (1f - 2f * SLIDER_EDGE) * interior)
}

@Composable
private fun NativeReadingProgress(
    currentFloor: Int,
    maxFloor: Int,
    onDismiss: () -> Unit,
    onGo: (Int) -> Unit,
    onOriginal: () -> Unit,
    onLatest: () -> Unit,
    onResume: (() -> Unit)?,
    resolveFloorPreview: (Int) -> ThreadFloorPreview?,
) {
    var requestedFloor by rememberSaveable { mutableIntStateOf(currentFloor) }
    var input by rememberSaveable { mutableStateOf(requestedFloor.toString()) }
    var sliderPosition by remember(maxFloor) { mutableFloatStateOf(floorToSliderPosition(requestedFloor, maxFloor)) }
    fun boundedFloor() = requestedFloor.coerceIn(0, maxFloor)
    val selectedFloor = boundedFloor()
    val haptics = rememberPlatformHaptics()
    val title = stringResource(Res.string.post_reading_progress)
    val closeLabel = stringResource(Res.string.action_close)
    val colors = MaterialTheme.colorScheme
    val rowModifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
    val numberStyle = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = TABULAR_FIGURES)
    val tick = if (maxFloor <= 60) 1 else maxOf(1, maxFloor / 50)
    fun close() {
        haptics.lightTap()
        onDismiss()
    }
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(top = 4.dp, bottom = 16.dp)
            .semantics { paneTitle = title },
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(rowModifier, contentAlignment = Alignment.Center) {
            val closeModifier = Modifier.align(Alignment.CenterStart).size(40.dp)
            AdaptiveGlassButton(
                action = GlassAction(closeLabel, ::close, symbol = "xmark"),
                modifier = closeModifier,
            ) {
                Surface(
                    onClick = ::close,
                    modifier = closeModifier,
                    shape = CircleShape,
                    color = LocalPlazaLayers.current.raised,
                ) {
                    PlazaIcon(Icons.Default.Close, closeLabel, Modifier.padding(8.dp))
                }
            }
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        Column {
            Row(rowModifier, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(Res.string.post_reading_current, selectedFloor), style = numberStyle, fontWeight = FontWeight.SemiBold)
                Text(stringResource(Res.string.post_reading_total, maxFloor), style = numberStyle, color = colors.onSurfaceVariant)
            }
            AdaptiveNativeSlider(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                value = sliderPosition,
                valueRange = 0f..maxFloor.coerceAtLeast(1).toFloat(),
                enabled = maxFloor > 0,
                activeTrackColor = colors.primary,
                inactiveTrackColor = null,
                onValueChange = { value ->
                    val previous = boundedFloor()
                    sliderPosition = value.coerceIn(0f, maxFloor.toFloat())
                    val next = sliderPositionToFloor(sliderPosition, maxFloor)
                    if (next != previous && (next == 0 || next == maxFloor || next / tick != previous / tick)) {
                        haptics.selection()
                    }
                    requestedFloor = next
                    input = next.toString()
                },
                onValueChangeFinished = {
                    val target = boundedFloor()
                    if (target != currentFloor) {
                        haptics.lightTap()
                        onGo(target)
                    }
                },
            )
            Box(rowModifier) { FloorShortcuts(maxFloor, onOriginal, onLatest, onResume) }
        }
        val preview = remember(selectedFloor, resolveFloorPreview) { resolveFloorPreview(selectedFloor) }
        Column(rowModifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FloorPreviewCard(selectedFloor, preview)
            FloorEntry(
                input = if (requestedFloor != selectedFloor && input.toIntOrNull() == requestedFloor) selectedFloor.toString() else input,
                maxFloor = maxFloor,
                onInput = { digits ->
                    input = digits
                    digits.toIntOrNull()?.takeIf { it in 0..maxFloor }?.let { floor ->
                        requestedFloor = floor
                        sliderPosition = floorToSliderPosition(floor, maxFloor)
                    }
                },
                onGo = { floor ->
                    haptics.lightTap()
                    onGo(floor)
                },
            )
        }
    }
}

@Composable
private fun FloorShortcuts(maxFloor: Int, onOriginal: () -> Unit, onLatest: () -> Unit, onResume: (() -> Unit)?) {
    val haptics = rememberPlatformHaptics()
    val style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = TABULAR_FIGURES)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TextButton(
            onClick = {
                haptics.selection()
                onOriginal()
            },
            contentPadding = PaddingValues(0.dp),
        ) {
            PlazaIcon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, Modifier.size(18.dp))
            Text(stringResource(Res.string.post_reading_first), style = style)
        }
        if (onResume != null) {
            FilledTonalButton(
                onClick = {
                    haptics.selection()
                    onResume()
                },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(stringResource(Res.string.post_reading_resume), style = style)
            }
        }
        TextButton(
            onClick = {
                haptics.selection()
                onLatest()
            },
            contentPadding = PaddingValues(0.dp),
        ) {
            Text(stringResource(Res.string.post_reading_latest, maxFloor), style = style)
            PlazaIcon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(18.dp))
        }
    }
}

@Composable
private fun FloorPreviewCard(selectedFloor: Int, preview: ThreadFloorPreview?) {
    val layers = LocalPlazaLayers.current
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        modifier = Modifier.fillMaxWidth().heightIn(min = 92.dp),
        shape = RoundedCornerShape(16.dp),
        color = layers.card,
        border = BorderStroke(0.5.dp, layers.divider),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("#${preview?.floor ?: selectedFloor}") }
                        if (preview != null) withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("  ${preview.author}") }
                    },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = TABULAR_FIGURES),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val detail = if (preview == null) {
                    stringResource(Res.string.page_jump_at_page, NodeSeekSite.pageOfFloor(selectedFloor))
                } else {
                    preview.timestamp
                }
                if (detail != null) {
                    Text(detail, style = MaterialTheme.typography.labelSmall, color = secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            val snippet = preview?.snippet?.takeIf { it.isNotBlank() }
            Text(
                text = snippet ?: stringResource(Res.string.post_reading_release),
                style = MaterialTheme.typography.bodyMedium,
                color = if (snippet == null) secondary else MaterialTheme.colorScheme.onSurface,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun FloorEntry(input: String, maxFloor: Int, onInput: (String) -> Unit, onGo: (Int) -> Unit) {
    val target = input.toIntOrNull()?.takeIf { it in 0..maxFloor }
    val invalid = input.isNotEmpty() && target == null
    val colors = MaterialTheme.colorScheme
    val label = stringResource(Res.string.post_reading_go_to)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        BasicTextField(
            value = input,
            onValueChange = { onInput(it.filter(Char::isDigit).take(10)) },
            modifier = Modifier.weight(1f).semantics { contentDescription = label },
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontFeatureSettings = TABULAR_FIGURES,
                color = if (invalid) colors.error else colors.onSurface,
            ),
            singleLine = true,
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { target?.let(onGo) }),
            decorationBox = { field ->
                Row(
                    Modifier.fillMaxWidth().background(LocalPlazaLayers.current.inset, RoundedCornerShape(14.dp))
                        .heightIn(min = 44.dp).padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("#", color = colors.onSurfaceVariant)
                    field()
                }
            },
        )
        TextButton(onClick = { target?.let(onGo) }, enabled = target != null, contentPadding = PaddingValues(0.dp)) {
            Text(stringResource(Res.string.page_jump_go), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}
