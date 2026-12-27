package com.alifba.alifba.presenation.chapters.layout

import android.annotation.SuppressLint
import android.graphics.BitmapShader
import android.graphics.Shader
import android.util.Log
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.compose.ui.tooling.preview.Preview
import com.alifba.alifba.ui_components.theme.AlifbaTheme
import com.alifba.alifba.R
import com.alifba.alifba.presenation.chapters.ChaptersViewModel
import com.alifba.alifba.presenation.chapters.models.Chapter
import kotlinx.coroutines.delay
import kotlin.math.min
import kotlin.math.roundToInt

// OLD: this entire composable used to be built on LazyColumn + a separately-synced background
// Canvas that had to chase the list's own independent scroll state every frame (offset math,
// windowing, coverage-gap fixes, etc). Rearchitected below: the background and the nodes are now
// both children of ONE Modifier.verticalScroll(...) container, so they move together as literally
// the same content — there's no separate scroll position to keep in sync at all.
@Composable
fun LazyChapterColumn(
    lessons: List<Chapter>,
    modifier: Modifier = Modifier,
    onChapterClick: (Int, Chapter) -> Unit,
) {
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp > 600
    val constrainedModifier = if (isTablet) {
        Modifier.widthIn(max = 600.dp)
    } else {
        Modifier.fillMaxWidth()
    }

    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    // OLD: val itemSpacingDp = if (isTablet) 48.dp else 32.dp
    // Each row is node + 24 frame + 8 padding, so with this gap a node lands every 110dp on phone
    // and every 143dp (110 x trailScale) on tablet: the grid the meadow trail tile is drawn for.
    val itemSpacingDp = if (isTablet) 11.dp else 8.dp
    val nodeSizeDp = if (isTablet) 100.dp else 70.dp
    val bottomSpacerDp = 60.dp
    var viewportHeightPx by remember { mutableStateOf(0) }

    // Real center position of each node, relative to the scrollable content Box below — captured
    // via onGloballyPositioned as each item lays out. Node 0's center anchors the meadow trail;
    // the current lesson's centers the auto-scroll.
    val itemCenters = remember { mutableStateMapOf<Int, Offset>() }
    var scrollContainerCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    // Auto-scroll to the current (first incomplete-and-unlocked) lesson on load. Items are laid
    // out top-to-bottom in REVERSE index order (see displayOrder below), so index 0 sits at the
    // bottom — convert the target's real index into its top-down pixel position in that order.
    LaunchedEffect(lessons) {
        if (lessons.isNotEmpty()) {
            delay(300)

            val targetIndex = lessons.indexOfLast { chapter ->
                !chapter.isCompleted && !chapter.isLocked
            }

            if (targetIndex != -1) {
                Log.d("ChapterScroll", "Starting smooth scroll to target index: $targetIndex")
                try {
                    // Centre the current lesson on screen (same as iOS's scrollTo anchor .center),
                    // from its measured position; the node grid is only the fallback
                    val itemStepPx = with(density) { chapterItemStepDp(isTablet).toPx() }
                    val topDownPosition = lessons.size - 1 - targetIndex
                    val measuredCenter = itemCenters[targetIndex]?.y
                    val targetScrollPx = (
                        if (measuredCenter != null) measuredCenter - viewportHeightPx / 2f
                        else topDownPosition * itemStepPx
                    ).roundToInt().coerceIn(0, scrollState.maxValue)

                    scrollState.animateScrollTo(
                        value = targetScrollPx,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = 20f,
                            visibilityThreshold = 0.5f
                        )
                    )
                } catch (e: Exception) {
                    Log.e("ChapterScroll", "Error during scroll animation", e)
                }
                Log.d("ChapterScroll", "Smooth scroll animation completed")
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { viewportHeightPx = it.height },
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .onGloballyPositioned { scrollContainerCoordinates = it }
        ) {
            // Grass + sandy trail, sized via matchParentSize to the real Column height and
            // anchored on the first chapter's measured center so the trail's bends sit exactly
            // under the nodes.
            val trailScale = if (isTablet) 1.3f else 1f
            MeadowPathBackground(
                trailAnchorY = itemCenters[0]?.y,
                fallbackAnchorFromBottomPx = with(density) {
                    (bottomSpacerDp + itemSpacingDp + (nodeSizeDp + 32.dp) / 2).toPx()
                },
                trailScale = trailScale,
                modifier = Modifier.matchParentSize()
            )

            // .align(TopCenter): this inner Box has no contentAlignment set (defaults to
            // TopStart), so on tablet — where constrainedModifier caps the Column's width at
            // 600.dp instead of filling the wider screen — the Column was hugging the left edge
            // instead of sitting centered like it does on phone (where fillMaxWidth makes
            // alignment moot). The outer Box's contentAlignment = TopCenter doesn't help here
            // since this Column is a child of the INNER Box, not the outer one.
            Column(
                modifier = constrainedModifier.align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(itemSpacingDp)
            ) {
                // Clears the status bar now that the meadow runs edge to edge (iOS: 30 + safe area)
                Spacer(
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .height(30.dp)
                )

                // Display order is reversed so index 0 ends up at the bottom, matching the old
                // reverseLayout = true visual (index 0 = first/bottom-most chapter).
                val displayOrder = lessons.asReversed()
                displayOrder.forEachIndexed { displayIdx, lesson ->
                    val index = lessons.size - 1 - displayIdx

                    val nodeModifier = Modifier.onGloballyPositioned { coords ->
                        val container = scrollContainerCoordinates ?: return@onGloballyPositioned
                        val centerInOwnSpace = Offset(coords.size.width / 2f, coords.size.height / 2f)
                        itemCenters[index] = container.localPositionOf(coords, centerInOwnSpace)
                    }

                    // nodeModifier is passed straight into ChapterPathItems, which applies it to
                    // the REAL offset-shifted node Box — NOT to a wrapper here, since a wrapper
                    // around ChapterPathItems (which is itself fillMaxWidth) would only ever
                    // capture the wrapper's own un-offset, always-centered position.
                    // OLD: current (unlocked, not completed) node used to be wrapped in
                    // PulsingStartIndicator for a bouncing/pulsing scale animation — removed per
                    // request, current node now renders the same as any other unlocked node.
                    // OLD: also used to compute a per-chapter "completedLessonRank" to cycle the
                    // completed circle node's color — dropped along with that cycling logic;
                    // node color is now just two fixed states (current/completed), no longer
                    // dependent on position or count.
                    ChapterPathItems(
                        lesson = lesson,
                        index = index,
                        onClick = { onChapterClick(index, lesson) },
                        modifier = nodeModifier
                    )
                }

                // index 0 (the first chapter) is the LAST child here, so it sits at the very
                // bottom of the scrollable content. BottomNavigationBar is a plain overlay Box
                // (HomeScreenWithNavigation.kt), not a Scaffold bottomBar — it reserves no layout
                // space of its own — and this Column has no bottom padding, so without this
                // spacer scrollState's max scroll position lands exactly when the content's
                // bottom reaches the true screen edge, which is behind the bar. That leaves the
                // first chapter's node permanently clipped by the bar with no way to scroll it
                // clear.
                Spacer(modifier = Modifier.height(bottomSpacerDp))
            }
        }
    }
}
/**
 * Per-item scroll step, in dp, matching the approximation already used by the
 * scroll-to-target LaunchedEffect above (item height + vertical spacing).
 * Kept as a separate helper (rather than editing the existing inline literals)
 * so the background layer and the scroll animation can't silently drift apart.
 */
private fun chapterItemStepDp(isTablet: Boolean) = if (isTablet) 143.dp else 110.dp

/**
 * Single source of truth for the horizontal offset applied to each lesson node. Used by
 * [ChapterPathItems] to actually place the node, and by [ChapterPathDots] to know where to draw
 * the connecting path so the two can't silently drift apart. Returns the offset in px, positive
 * = right of center.
 *
 * OLD: strict left/right alternation every item (index % 2). Replaced with a 4-step repeating
 * pattern — center, left, center, right — matching the reference: index 0 (bottom-most) sits
 * dead-center, 1 swings left, 2 back to center, 3 swings right, then repeats from 4.
 */
fun chapterHorizontalOffsetPx(index: Int, isTablet: Boolean, density: Density): Float {
    // 80 x the meadow trail's scale (1.3 on tablet), so nodes sit on the trail's bends
    val baseOffsetPx = with(density) { (if (isTablet) 104.dp else 80.dp).toPx() }
    return when (index % 4) {
        1 -> -baseOffsetPx
        3 -> baseOffsetPx
        else -> 0f // 0 and 2 -> center
    }
}

// One meadow tile in dp (iOS points), before the tablet scale-up
private const val GRASS_TILE_DP = 768f
private const val TRAIL_TILE_WIDTH_DP = 390f
private const val MEADOW_FALLBACK = 0xFF7CC77A

/**
 * The meadow grass: one seamless 768dp tile repeated both ways. Shared by the chapter path below
 * and Home's loading/empty background, so there is a single definition of how grass looks.
 * [anchoredToBottom] tiles from the bottom edge (the chapter path, where lesson 1 sits).
 */
@Composable
fun MeadowGrass(modifier: Modifier = Modifier, anchoredToBottom: Boolean = false) {
    val grass = ImageBitmap.imageResource(id = R.drawable.meadow_grass_tile)
    val paint = remember(grass) {
        android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG).apply {
            shader = BitmapShader(grass.asAndroidBitmap(), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
        }
    }
    Canvas(modifier = modifier) {
        drawRect(Color(MEADOW_FALLBACK))
        // The bitmap comes from a density bucket, so scale it to exactly 768dp per tile
        val scale = GRASS_TILE_DP.dp.toPx() / grass.width
        paint.shader.setLocalMatrix(android.graphics.Matrix().apply {
            setScale(scale, scale)
            if (anchoredToBottom) postTranslate(0f, size.height)
        })
        drawContext.canvas.nativeCanvas.drawRect(0f, 0f, size.width, size.height, paint)
    }
}

/**
 * The meadow behind the chapter path: grass plus the sandy trail, both tiled from the BOTTOM of
 * the content (the first lesson) so adding lessons at the top never shifts the art, and scrolling
 * up just shows more of it. The trail tile is drawn for the node grid: one node every 110dp
 * (x [trailScale]), the first one exactly on a tile's bottom edge, swinging 0, -80, 0, +80 from the
 * centre line, the same 4-step zigzag as [chapterHorizontalOffsetPx].
 */
@Composable
fun MeadowPathBackground(
    /** Centre of the first chapter's node, measured; null until the first layout pass */
    trailAnchorY: Float?,
    /** Where that centre sits from the bottom of the content, used until it is measured */
    fallbackAnchorFromBottomPx: Float,
    trailScale: Float,
    modifier: Modifier = Modifier
) {
    val trail = ImageBitmap.imageResource(id = R.drawable.meadow_trail_tile)
    val trailPaint = remember(trail) {
        android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG).apply {
            shader = BitmapShader(trail.asAndroidBitmap(), Shader.TileMode.CLAMP, Shader.TileMode.REPEAT)
        }
    }

    Box(modifier = modifier) {
        MeadowGrass(modifier = Modifier.matchParentSize(), anchoredToBottom = true)

        Canvas(modifier = Modifier.matchParentSize()) {
            val tileWidth = TRAIL_TILE_WIDTH_DP.dp.toPx() * trailScale
            // nodpi @3x art, so scale from its real pixel width
            val scale = tileWidth / trail.width
            val left = (size.width - tileWidth) / 2f
            val anchor = trailAnchorY ?: (size.height - fallbackAnchorFromBottomPx)
            trailPaint.shader.setLocalMatrix(android.graphics.Matrix().apply {
                setScale(scale, scale)
                // A tile edge (a centre-line node) exactly on the first chapter
                postTranslate(left, anchor)
            })
            drawContext.canvas.nativeCanvas.drawRect(left, 0f, left + tileWidth, size.height, trailPaint)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LazyChapterColumnPreview() {
    val sampleChapters = listOf(
        Chapter(1, "Lesson 1", "lesson", true, false, true),
        Chapter(2, "Lesson 2", "lesson", false, false, true),
        Chapter(3, "Story 1", "story", false, true, false),
        Chapter(4, "Alphabet 1", "alphabet", false, true, false),
        Chapter(5, "Lesson 3", "lesson", false, true, false),
        Chapter(6, "Lesson 4", "lesson", false, true, false),
        Chapter(7, "Lesson 5", "lesson", false, true, false),
        Chapter(8, "Lesson 6", "lesson", false, true, false),
        Chapter(9, "Lesson 7", "lesson", false, true, false),
        Chapter(10, "Lesson 10", "lesson", false, true, false),
        Chapter(11, "Lesson 11", "lesson", false, true, false),
        Chapter(12, "Lesson 12", "lesson", false, true, false)
    )

    AlifbaTheme {
        LazyChapterColumn(
            lessons = sampleChapters,
            onChapterClick = { _, _ -> }
        )
    }
}
