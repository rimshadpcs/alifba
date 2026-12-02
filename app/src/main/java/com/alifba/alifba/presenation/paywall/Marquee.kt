package com.alifba.alifba.presenation.paywall

import android.provider.Settings
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** True when the system "Remove animations" setting is on */
@Composable
internal fun reduceMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/**
 * A row that scrolls forever and loops seamlessly: the items are laid out twice and the row slides
 * by exactly one copy's width per [durationMillis]. [reverse] scrolls to the right. With reduce
 * motion on it is a still row. Screen readers get one [label] (or nothing) instead of every tile.
 *
 * With [swipeable] on, a sideways swipe drags the row under the finger and a flick throws it,
 * slowing down until the gentle auto-scroll takes over again. Vertical drags still scroll the
 * page, a swipe never counts as a tap on an item, and a tap on a moving row just stops it.
 */
@Composable
fun Marquee(
    durationMillis: Int,
    spacing: Dp,
    modifier: Modifier = Modifier,
    reverse: Boolean = false,
    label: String? = null,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    /** Stretch every item to the tallest one (pair with fillMaxHeight on the items) */
    equalHeights: Boolean = false,
    /** Lets the user drag and fling the row */
    swipeable: Boolean = false,
    content: @Composable RowScope.() -> Unit
) {
    if (swipeable) {
        SwipeableMarquee(durationMillis, spacing, modifier, reverse, label, verticalAlignment, equalHeights, content)
        return
    }
    val still = reduceMotion()
    var copyWidth by remember { mutableIntStateOf(0) }
    var visibleWidth by remember { mutableIntStateOf(0) }
    val spacingPx = with(LocalDensity.current) { spacing.toPx() }
    val progress = if (still) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "marquee")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(durationMillis, easing = LinearEasing), RepeatMode.Restart),
            label = "marqueeProgress"
        )
        p
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { visibleWidth = it.width }
            .clipToBounds()
            .clearAndSetSemantics { if (label != null) contentDescription = label }
    ) {
        Row(
            modifier = Modifier
                .wrapContentWidth(align = Alignment.Start, unbounded = true)
                .graphicsLayer {
                    val step = copyWidth + spacingPx
                    translationX = if (reverse) -step * (1f - progress) else -step * progress
                },
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = verticalAlignment
        ) {
            val copy = if (equalHeights) Modifier.height(IntrinsicSize.Max) else Modifier
            Row(
                modifier = copy.onSizeChanged { copyWidth = it.width },
                horizontalArrangement = Arrangement.spacedBy(spacing),
                verticalAlignment = verticalAlignment,
                content = content
            )
            repeat(marqueeCopies(visibleWidth, copyWidth, spacingPx) - 1) {
                Row(
                    modifier = copy,
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    verticalAlignment = verticalAlignment,
                    content = content
                )
            }
        }
    }
}


/**
 * Enough copies that the row always covers the visible width while it slides by up to one
 * copy, so the loop never shows an end, even when one copy is narrower than the screen
 */
private fun marqueeCopies(visibleWidth: Int, copyWidth: Int, spacingPx: Float): Int {
    val cycle = copyWidth + spacingPx
    if (cycle <= 1f || visibleWidth <= 0) return 2
    return maxOf(2, ceil(visibleWidth / cycle).toInt() + 1)
}

/** Position and leftover flick speed of a swipeable marquee, in pixels */
private class MarqueeMotion {
    /** How far the content has moved left (any value; the row wraps it) */
    var position by mutableFloatStateOf(0f)
    /** Extra speed from a flick, in px per second, fading out */
    var fling = 0f
    var dragging = false
}

@Composable
private fun SwipeableMarquee(
    durationMillis: Int,
    spacing: Dp,
    modifier: Modifier,
    reverse: Boolean,
    label: String?,
    verticalAlignment: Alignment.Vertical,
    equalHeights: Boolean,
    content: @Composable RowScope.() -> Unit
) {
    val still = reduceMotion()
    var copyWidth by remember { mutableIntStateOf(0) }
    var visibleWidth by remember { mutableIntStateOf(0) }
    val spacingPx = with(LocalDensity.current) { spacing.toPx() }
    val motion = remember { MarqueeMotion() }
    val cycle by rememberUpdatedState(copyWidth + spacingPx)
    val maxFling = with(LocalDensity.current) { 5000.dp.toPx() }

    // One step per frame: the slow auto-scroll plus whatever a flick left behind
    LaunchedEffect(still, reverse, durationMillis) {
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                val dt = if (last == 0L) 0f else ((now - last) / 1_000_000_000f).coerceIn(0f, 0.1f)
                last = now
                if (!motion.dragging && cycle > spacingPx) {
                    val auto = if (still) 0f else (if (reverse) -1f else 1f) * cycle / (durationMillis / 1000f)
                    motion.position += (auto + motion.fling) * dt
                    motion.fling *= exp(-2.6f * dt)
                    if (abs(motion.fling) < 5f) motion.fling = 0f
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { visibleWidth = it.width }
            .clipToBounds()
            .clearAndSetSemantics { if (label != null) contentDescription = label }
            // A touch on a row that is still flying stops it, and doesn't reach the item below
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    if (abs(motion.fling) > 60f) {
                        motion.fling = 0f
                        down.consume()
                    }
                }
            }
            // Sideways drags move the row; once the drag starts, taps on the items are cancelled
            .pointerInput(Unit) {
                val tracker = VelocityTracker()
                detectHorizontalDragGestures(
                    onDragStart = {
                        motion.dragging = true
                        motion.fling = 0f
                        tracker.resetTracking()
                    },
                    onDragEnd = {
                        motion.fling = (-tracker.calculateVelocity().x).coerceIn(-maxFling, maxFling)
                        motion.dragging = false
                    },
                    onDragCancel = { motion.dragging = false }
                ) { change, dragAmount ->
                    change.consume()
                    tracker.addPosition(change.uptimeMillis, change.position)
                    motion.position -= dragAmount
                }
            }
    ) {
        Row(
            modifier = Modifier
                .wrapContentWidth(align = Alignment.Start, unbounded = true)
                .graphicsLayer {
                    val step = copyWidth + spacingPx
                    if (step > spacingPx) {
                        val wrapped = motion.position % step
                        translationX = -(if (wrapped < 0f) wrapped + step else wrapped)
                    }
                },
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = verticalAlignment
        ) {
            val copy = if (equalHeights) Modifier.height(IntrinsicSize.Max) else Modifier
            Row(
                modifier = copy.onSizeChanged { copyWidth = it.width },
                horizontalArrangement = Arrangement.spacedBy(spacing),
                verticalAlignment = verticalAlignment,
                content = content
            )
            repeat(marqueeCopies(visibleWidth, copyWidth, spacingPx) - 1) {
                Row(
                    modifier = copy,
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    verticalAlignment = verticalAlignment,
                    content = content
                )
            }
        }
    }
}
