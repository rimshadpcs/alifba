package com.alifba.alifba.presenation.paywall

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alifba.alifba.R
import com.alifba.alifba.data.models.Badge
import com.alifba.alifba.presenation.chapters.models.Chapter
import kotlinx.coroutines.delay

// ---------------------------------------------------------------------------------------------
// Which step was finished
// ---------------------------------------------------------------------------------------------

/**
 * The progress pre-paywall after each of the first three steps on the path, on the free plan.
 * LessonScreen records the chapter just finished; Home shows the page for it once the lesson
 * and any badge screen have closed. Shown once for each step and child.
 */
object LessonProgressPrompt {
    /** Lessons 1 to 3 are free */
    const val FREE_STEPS = 3

    /** The chapter just finished, waiting for Home */
    var pendingChapterId by mutableStateOf<Int?>(null)

    private fun prefs(context: Context) = context.getSharedPreferences("lesson_progress_prompt", Context.MODE_PRIVATE)
    private fun key(profileId: String, step: Int) = "shown_${profileId}_step$step"

    /** Once for each step and child: after lesson 3 has been shown, redoing lesson 1 doesn't bring it back */
    fun wasShown(context: Context, profileId: String, step: Int): Boolean =
        prefs(context).getBoolean(key(profileId, step), false)

    fun markShown(context: Context, profileId: String, step: Int) {
        prefs(context).edit().putBoolean(key(profileId, step), true).apply()
    }

    /**
     * The page's content, or null when the chapter isn't one of the first three.
     * [chapters] is the path in order; [completedIds] the child's finished chapters.
     *
     * It shows the furthest free step done, counting redos: a child who has done all three and
     * redoes lesson 1 sees "after lesson 3", so the title matches the badges and numbers.
     */
    fun summary(
        chapterId: Int,
        chapters: List<Chapter>,
        completedIds: List<String>,
        parentName: String?,
        childName: String?,
        earnedBadgeIds: List<String>,
        earnedBadges: List<Badge>,
        quizzes: Int,
        xp: Int
    ): LessonProgressSummary? {
        val index = chapters.indexOfFirst { it.id == chapterId }
        if (index < 0 || index >= FREE_STEPS) return null
        val free = chapters.take(FREE_STEPS)
        val done = free.map { it.id == chapterId || it.isCompleted || completedIds.contains(it.id.toString()) }
        val furthest = maxOf(done.lastIndexOf(true), index)
        val topics = free.take(furthest + 1).filterIndexed { i, _ -> done[i] }.map { it.title }
        val badges = newestBadges(earnedBadgeIds, earnedBadges)
        return LessonProgressSummary(
            step = furthest + 1,
            topics = topics,
            markNewest = index == furthest,
            parentName = parentName.orEmpty(),
            childName = childName.orEmpty(),
            badges = badges,
            quizzes = quizzes,
            xp = xp
        )
    }
}

/**
 * The child's progress on the free steps right now, for the page shown when a free child taps a
 * locked lesson (lesson 4 onwards). null before any of the first three is done.
 */
fun LessonProgressPrompt.current(
    chapters: List<Chapter>,
    completedIds: List<String>,
    parentName: String?,
    childName: String?,
    earnedBadgeIds: List<String>,
    earnedBadges: List<Badge>,
    quizzes: Int,
    xp: Int
): LessonProgressSummary? {
    val free = chapters.take(LessonProgressPrompt.FREE_STEPS)
    val done = free.map { it.isCompleted || completedIds.contains(it.id.toString()) }
    val furthest = done.lastIndexOf(true)
    if (furthest < 0) return null
    return LessonProgressSummary(
        step = furthest + 1,
        topics = free.take(furthest + 1).filterIndexed { i, _ -> done[i] }.map { it.title },
        // Nothing was just finished, so no NEW tag
        markNewest = false,
        parentName = parentName.orEmpty(),
        childName = childName.orEmpty(),
        badges = newestBadges(earnedBadgeIds, earnedBadges),
        quizzes = quizzes,
        xp = xp
    )
}

/** Newest first (earnedBadges is in the order they were earned), stamps left out */
private fun newestBadges(earnedBadgeIds: List<String>, earnedBadges: List<Badge>): List<Badge> {
    val position = earnedBadgeIds.withIndex().associate { it.value to it.index }
    return earnedBadges.filterNot { it.isStamp }.sortedByDescending { position[it.id] ?: -1 }
}

/** Everything the progress pre-paywall shows */
data class LessonProgressSummary(
    val step: Int,
    /** In path order; the last is the step just finished */
    val topics: List<String>,
    /** The last topic is the chapter just finished, so it gets the NEW tag */
    val markNewest: Boolean,
    val parentName: String,
    val childName: String,
    /** Newest first, stamps left out */
    val badges: List<Badge>,
    val quizzes: Int,
    val xp: Int
) {
    internal val name: String? get() = childName.trim().takeIf { it.isNotEmpty() }

    internal val greeting: String
        get() = parentName.trim().takeIf { it.isNotEmpty() }?.let { "Dear $it," } ?: "Dear parent,"

    internal val footnote: String
        get() = when (step) {
            1 -> "Lessons 1 to 3 are free. Unlock the full path anytime."
            2 -> "One more free lesson to go. Unlock the full path anytime."
            else -> "That's all 3 free lessons done. Unlock lesson 4 and the rest of the path."
        }
}

private object ProgressColors {
    val cream = Color(0xFFFFF6DE)
    val amber = Color(0xFFD08A0A)
    val amberText = Color(0xFF8A5A00)
    val amberTint = Color(0xFFFFF1CC)
    val green = Color(0xFF22A35A)
    val divider = Color(0xFFF0F2F7)
    val edge = Color(0x1A2F3350)
}

/** White card with the grey outline and the flat 4dp edge the paywall cards use */
private fun Modifier.progressCard(radius: Int = 20): Modifier = this
    .drawBehind {
        drawRoundRect(PW.line, topLeft = Offset(0f, 4.dp.toPx()), size = size, cornerRadius = CornerRadius(radius.dp.toPx()))
    }
    .background(Color.White, RoundedCornerShape(radius.dp))
    .border(2.dp, PW.line, RoundedCornerShape(radius.dp))

// ---------------------------------------------------------------------------------------------
// Hero
// ---------------------------------------------------------------------------------------------

/** The moon, "Dear {parent}," and "Here's {child}'s progress after lesson N" */
@Composable
internal fun LessonProgressHero(summary: LessonProgressSummary) {
    val name = PaywallName(summary.name)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .hillArtBackground()
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = WhyAlifbaReadableWidth).fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(painterResource(R.drawable.paywall_moon), null, Modifier.size(44.dp, 56.dp), contentScale = ContentScale.Fit)
            Text(summary.greeting, style = pwText(17.sp, color = PW.body, align = TextAlign.Center), modifier = Modifier.padding(top = 2.dp))
            val title = buildAnnotatedString {
                append("Here's ")
                withStyle(SpanStyle(color = PW.blue)) { append("${name.possessive(sentenceStart = false)} progress") }
                append("\nafter lesson ${summary.step}")
            }
            Text(
                title,
                style = pwText(30.sp, lineHeight = 1.12f, align = TextAlign.Center),
                modifier = Modifier.semantics { heading() }
            )
        }
        // Room for the hill and the kids at the bottom of the banner art
        Spacer(
            Modifier
                .fillMaxWidth()
                .aspectRatio(390f / 112f)
                .clearAndSetSemantics { contentDescription = "Four Alifba kids waving on a hill" }
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Progress section
// ---------------------------------------------------------------------------------------------

/** Badges, the three numbers, the journey chart and the topics learned, on cream */
@Composable
internal fun LessonProgressSection(summary: LessonProgressSummary) {
    val subject = summary.name ?: "Your child"
    Box(Modifier.fillMaxWidth().background(ProgressColors.cream), contentAlignment = Alignment.TopCenter) {
    Column(
        modifier = Modifier
            .widthIn(max = WhyAlifbaReadableWidth + 40.dp)
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (summary.badges.isNotEmpty()) BadgesCard(summary, subject)
        val lessons = summary.topics.size
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProgressStat("$lessons", if (lessons == 1) "lesson" else "lessons", Modifier.weight(1f))
            ProgressStat("${summary.quizzes}", if (summary.quizzes == 1) "quiz" else "quizzes", Modifier.weight(1f))
            ProgressStat("${summary.xp}", "XP earned", Modifier.weight(1f))
        }
        JourneyCard(summary)
        TopicsCard(summary)
        Text(
            summary.footnote,
            style = pwText(15.sp, FontWeight.Normal, PW.body, 1.35f, TextAlign.Center),
            modifier = Modifier.padding(horizontal = 8.dp).padding(top = 2.dp)
        )
    }
    }
}

@Composable
private fun BadgesCard(summary: LessonProgressSummary, subject: String) {
    val count = summary.badges.size
    val shown = summary.badges.take(4)
    val extra = count - shown.size
    val noun = if (count == 1) "badge" else "badges"
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .progressCard()
            .padding(horizontal = 14.dp, vertical = 16.dp)
            .clearAndSetSemantics {
                contentDescription = "$subject earned $count $noun: ${summary.badges.joinToString { it.name.ifBlank { it.title } }}"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val title = buildAnnotatedString {
            append("$subject earned ")
            withStyle(SpanStyle(color = ProgressColors.amber)) { append("$count $noun") }
            append(" 🎉")
        }
        Text(title, style = pwText(21.sp, align = TextAlign.Center))
        Row(
            modifier = Modifier.height(50.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            shown.forEachIndexed { index, badge ->
                AsyncImage(
                    model = badge.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .widthIn(max = 62.dp)
                        .height(48.dp)
                        .aspectRatio(450f / 333f)
                        .badgePopIn(index)
                )
            }
            if (extra > 0) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .badgePopIn(shown.size)
                        .background(ProgressColors.amberTint, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+$extra", style = pwText(15.sp, color = ProgressColors.amberText))
                }
            }
        }
    }
}

/** Each badge grows in from small, overshoots a little and settles, 0.2s after the one before */
@Composable
private fun Modifier.badgePopIn(order: Int): Modifier {
    val scale = remember { Animatable(0.2f) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(350L + order * 200L)
        alpha.animateTo(1f, spring(stiffness = Spring.StiffnessMedium))
    }
    LaunchedEffect(Unit) {
        delay(350L + order * 200L)
        scale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 300f))
    }
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
        this.alpha = alpha.value
    }
}

@Composable
private fun ProgressStat(value: String, label: String, modifier: Modifier) {
    Column(
        modifier = modifier
            .drawBehind {
                drawRoundRect(ProgressColors.edge, topLeft = Offset(0f, 4.dp.toPx()), size = size, cornerRadius = CornerRadius(16.dp.toPx()))
            }
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(horizontal = 4.dp, vertical = 12.dp)
            .semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(value, style = pwText(26.sp, color = PW.blueDeep, lineHeight = 1f), maxLines = 1)
        Text(label, style = pwText(13.sp, color = PW.body, lineHeight = 1.2f, align = TextAlign.Center), maxLines = 1)
    }
}

@Composable
private fun JourneyCard(summary: LessonProgressSummary) {
    val possessive = PaywallName(summary.name).possessive(sentenceStart = true)
    val who = summary.name ?: "your child"
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .progressCard()
            .padding(16.dp)
            .clearAndSetSemantics {
                contentDescription = "Learning journey: $who is at lesson ${summary.step}. The full path takes them much further."
            },
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "$possessive learning journey",
                style = pwText(17.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text("Knowledge", style = pwText(13.sp, color = PW.muted))
        }
        val lessons = summary.topics.size
        JourneyChart(
            step = summary.step,
            todayLabel = summary.name?.let { "$it today" } ?: "Today",
            lessonsLabel = "$lessons ${if (lessons == 1) "lesson" else "lessons"}"
        )
        Text(
            "Where $who is now, and where the full path leads",
            style = pwText(13.sp, FontWeight.Normal, PW.body, 1.3f, TextAlign.Center),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * A solid line from the start up to where the child is today, then a dotted line on to the
 * tick at the top of the full path
 */
@Composable
private fun JourneyChart(step: Int, todayLabel: String, lessonsLabel: String) {
    BoxWithConstraints(Modifier.fillMaxWidth().height(150.dp)) {
        val density = LocalDensity.current
        val w = with(density) { maxWidth.toPx() }
        val h = with(density) { maxHeight.toPx() }
        val px = { dp: Float -> with(density) { dp.dp.toPx() } }
        val base = h - px(24f)
        val top = px(26f)
        val start = Offset(px(8f), base - px(2f))
        val t = 0.08f + step.coerceIn(1, 3) * 0.11f
        val today = Offset(w * t, base - (base - top) * (t * 0.95f + 0.02f))
        val end = Offset(w - px(16f), top)
        val climbControl = Offset((start.x + today.x) / 2f + px(6f), start.y)

        Canvas(Modifier.matchParentSize()) {
            // X axis
            drawLine(ProgressColors.divider, Offset(0f, base), Offset(size.width, base), strokeWidth = 2.dp.toPx())
            // Soft fill under the part already walked
            val fill = Path().apply {
                moveTo(start.x, base)
                lineTo(start.x, start.y)
                quadraticBezierTo(climbControl.x, climbControl.y, today.x, today.y)
                lineTo(today.x, base)
                close()
            }
            drawPath(fill, Brush.verticalGradient(listOf(PW.blue.copy(alpha = 0.22f), PW.blue.copy(alpha = 0.02f)), startY = today.y, endY = base))
            val climb = Path().apply {
                moveTo(start.x, start.y)
                quadraticBezierTo(climbControl.x, climbControl.y, today.x, today.y)
            }
            drawPath(climb, PW.blue, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
            // The rest of the path
            val rest = Path().apply {
                moveTo(today.x, today.y)
                quadraticBezierTo((today.x + end.x) / 2f, (today.y + end.y) / 2f + 8.dp.toPx(), end.x, end.y)
            }
            drawPath(
                rest,
                Brush.horizontalGradient(listOf(PW.blue, ProgressColors.green), startX = today.x, endX = end.x),
                style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.1f, 7.dp.toPx())))
            )
            // Today
            drawCircle(Color.White, 10.dp.toPx(), today)
            drawCircle(PW.blue, 8.5.dp.toPx(), today, style = Stroke(3.dp.toPx()))
            drawCircle(PW.blue, 3.5.dp.toPx(), today)
            // Full path
            drawCircle(ProgressColors.green, 12.dp.toPx(), end)
        }
        // The tick on the green circle
        Icon(
            Icons.Filled.Check, null, tint = Color.White,
            modifier = Modifier.centredAt(end, 16.dp)
        )
        ChartLabel(todayLabel, today.x, today.y - px(20f), PW.blueDeep, 12)
        ChartLabel("With Alifba", end.x - px(50f), end.y, PW.greenText, 12)
        ChartLabel("Start", px(18f), base + px(13f), PW.ink, 11, FontWeight.Bold, minX = 0f)
        ChartLabel(lessonsLabel, today.x, base + px(13f), PW.ink, 11, FontWeight.Bold)
        ChartLabel("Full path", w - px(26f), base + px(13f), PW.ink, 11, FontWeight.Bold)
    }
}

/** Places a box of [size] with its centre at [point] (in px) */
private fun Modifier.centredAt(point: Offset, size: androidx.compose.ui.unit.Dp): Modifier =
    this.size(size).layout { measurable, constraints ->
        val p = measurable.measure(constraints)
        layout(p.width, p.height) {
            p.place((point.x - p.width / 2f).toInt(), (point.y - p.height / 2f).toInt())
        }
    }

/** A label centred on (x, y) in px, kept inside the chart's left edge */
@Composable
private fun ChartLabel(text: String, x: Float, y: Float, color: Color, size: Int, weight: FontWeight = FontWeight.Bold, minX: Float = 0f) {
    Text(
        text,
        style = pwText(size.sp, weight, color, 1.1f),
        maxLines = 1,
        modifier = Modifier
            .wrapContentSize(unbounded = true)
            .layout { measurable, _ ->
                val p = measurable.measure(androidx.compose.ui.unit.Constraints())
                layout(0, 0) {
                    val left = (x - p.width / 2f).coerceAtLeast(minX)
                    p.place(left.toInt(), (y - p.height / 2f).toInt())
                }
            }
    )
}

@Composable
private fun TopicsCard(summary: LessonProgressSummary) {
    val heading = (summary.name?.let { "Topics $it learned" } ?: "Topics learned").uppercase()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .progressCard()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
    ) {
        Text(
            heading,
            style = pwText(13.sp, color = PW.muted).copy(letterSpacing = 0.8.sp),
            modifier = Modifier.padding(bottom = 6.dp)
        )
        summary.topics.forEachIndexed { index, topic ->
            if (index > 0) Box(Modifier.fillMaxWidth().height(2.dp).background(ProgressColors.divider))
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 12.dp).semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.size(24.dp).background(ProgressColors.green, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
                Text(topic, style = pwText(17.sp), modifier = Modifier.weight(1f))
                // The step just finished, once there's more than one
                if (summary.markNewest && index == summary.topics.lastIndex && summary.topics.size > 1) {
                    Text(
                        "NEW",
                        style = pwText(11.sp, color = Color(0xFF6B4A00)),
                        modifier = Modifier
                            .background(PW.gold, RoundedCornerShape(50))
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Unlock bar
// ---------------------------------------------------------------------------------------------

/** "Unlock every lesson", pinned to the bottom of the progress page on a white bar */
@Composable
internal fun LessonProgressUnlockBar(modifier: Modifier = Modifier, onUnlock: () -> Unit) {
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .offset(y = 2.dp)
            .background(PW.line, shape)
            .padding(top = 2.dp, start = 2.dp, end = 2.dp)
            .background(Color.White, shape)
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            com.alifba.alifba.ui_components.widgets.LessonPrimaryButton(
                kind = com.alifba.alifba.ui_components.widgets.LessonButtonKind.Primary,
                height = 64.dp,
                onClick = onUnlock
            ) {
                Text(
                    "Unlock every lesson",
                    style = pwText(21.sp, color = Color.White, align = TextAlign.Center),
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}
