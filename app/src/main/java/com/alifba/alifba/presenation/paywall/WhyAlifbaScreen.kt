package com.alifba.alifba.presenation.paywall

import com.alifba.alifba.ui_components.dialogs.ParentGate
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.Role
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.ui.draw.alpha
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.R
import com.alifba.alifba.ui_components.widgets.LessonButtonKind
import com.alifba.alifba.ui_components.widgets.LessonPrimaryButton
import kotlinx.coroutines.launch

/**
 * A parent review on the Why Alifba screen, with a photo of their child using Alifba.
 * Paragraphs in [quote] are split with a blank line; the card joins them into one block.
 */
data class ParentReview(
    val quote: String,
    val name: String,
    val detail: String,
    val flag: String,
    @DrawableRes val photo: Int
) {
    val flatQuote: String get() = quote.replace("\n\n", " ")
}

val parentReviews = listOf(
    ParentReview(
        "Absolutely love the Alifba app! It's a fantastic, child-friendly and educational app that makes learning fun, engaging and enjoyable. My son loves using it, and as a parent, I couldn't be happier seeing him learn while having fun. It's easy to use, beautifully designed and a wonderful way to encourage children's learning. Highly recommended to all parents! May Allah bless the team behind this amazing app and reward them for their efforts.",
        "Aljona", "Mum of Amir, 8 years old", "🇬🇧", R.drawable.paywall_review_aljona
    ),
    ParentReview(
        "A wonderful and educational Islamic app for children! ❤️ It makes learning about Islam fun, easy, and engaging for little kids. I love how it teaches Islamic values, duas, Quran, and good manners in a child-friendly way. A great way to help our children grow with Islamic knowledge and love for their Deen. Highly recommended for every Muslim family! 🌙🤍",
        "Sharfa", "Mum of Zaira, ~4 years old", "🇩🇪", R.drawable.paywall_review_sharfa
    ),
    ParentReview(
        "I came across the Alifba app, and I honestly couldn't be happier that I did!\n\nMy daughter is nearly three years old, and she absolutely loves this app. The visuals and interactive learning make it so easy for her.\n\nWhat makes me really happy is hearing her repeat things she's learned from the app, like \"Allah is our Creator\" and \"Allah can see us.\"\n\nI want my daughter to grow up with a strong connection to her deen. Being a working mom, I always try to make the time I spend with my daughter quality time. I want our quality time to be meaningful, and Alifba has become such a lovely way to introduce Islamic lessons in a way that she genuinely enjoys. ❤️",
        "Ushma", "Mum of Hazel, ~4 years old", "🇺🇸", R.drawable.paywall_review_ushma
    ),
    ParentReview(
        "Finally, an app that isn't just dry lectures! My kids actually ask to do their 'Alifba time' before bed. The audio stories about the Prophets are their favourite.\n\nWe play audio stories during car rides instead of just watching videos. The audio quality is amazing, and the stories keep them quiet and engaged.",
        "Shakeeba", "Mum to Zia & Zayan, aged 7 and 12", "🇨🇦", R.drawable.paywall_review_shakeeba
    ),
    ParentReview(
        "My girls both have their own Alifba time. The younger one does her lesson as soon as she's home from school. The elder one saves hers for bedtime and always finishes with one of the Prophet stories.\n\nThey're at different stages, but there's something for both of them. My favourite part is hearing them tell us what they've learned and seeing them use it every day. Alhamdulillah, it has become part of our routine.",
        "Mufeeda", "Mum of Noora & Fella, aged 7 and 9", "🇮🇳", R.drawable.paywall_review_mufeeda
    ),
    ParentReview(
        "My two enjoy Alifba in their own ways. The younger one loves listening to the audio stories. The older one prefers the lessons. She loves the quizzes and gets so excited every time she collects a badge.\n\nIt's lovely having one app that suits both of them at their ages. Alhamdulillah, they both look forward to more lessons and stories.",
        "Arooba", "Mum of Zohan & Ayzel, aged 3 and 5", "🇵🇰", R.drawable.paywall_review_arooba
    )
)

private val CardShape = RoundedCornerShape(20.dp)

/** Text and cards stop growing here, so lines stay readable on tablets */
internal val WhyAlifbaReadableWidth = 600.dp

private fun Modifier.raisedCard(radius: Int = 20): Modifier = this
    .drawBehind {
        drawRoundRect(PW.line, topLeft = Offset(0f, 4.dp.toPx()), size = size, cornerRadius = CornerRadius(radius.dp.toPx()))
    }
    .background(Color.White, RoundedCornerShape(radius.dp))
    .border(2.dp, PW.line, RoundedCornerShape(radius.dp))

/**
 * "Why Alifba": the last onboarding screen, right before the paywall. A long scroll (hero,
 * features, reviews, parent reassurance, FAQ) ending with the "See {name}'s plan" button.
 *
 * With [progress], it's the page shown after each of the first three lessons on the free plan:
 * the child's progress in place of the hero and the feature marquee, and an "Unlock every lesson"
 * bar pinned to the bottom (parent gate, then the paywall) in place of "See plan" and the skip link.
 */
@Composable
fun WhyAlifbaScreen(
    childName: String?,
    onSeePlan: () -> Unit,
    onNotNow: () -> Unit,
    progress: LessonProgressSummary? = null
) {
    val name = PaywallName(childName)
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val scrollStepPx = with(LocalDensity.current) { 520.dp.toPx() }
    // "See plan" leads to the paywall, so a grown-up passes the parent gate first (App Store
    // guideline 1.3; matches iOS). onSeePlan runs only once it's passed.
    var showSeePlanGate by remember { mutableStateOf(false) }
    // System back is the same as the skip link
    BackHandler(enabled = !showSeePlanGate, onBack = onNotNow)

    Box(modifier = Modifier.fillMaxSize().background(PW.page)) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(scroll),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (progress != null) LessonProgressHero(progress) else Hero(name)
            // Backgrounds and marquees run the full width (edge to edge on tablets); text and
            // cards keep to WhyAlifbaReadableWidth
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (progress != null) {
                    LessonProgressSection(progress)
                } else {
                    FeaturesSection(onScrollDown = { scope.launch { scroll.animateScrollBy(scrollStepPx) } })
                }
                ReviewsSection()
                Section(modifier = Modifier.widthIn(max = WhyAlifbaReadableWidth + 40.dp), title = { SectionTitle("Peace of mind for parents") }) {
                    Column(Modifier.fillMaxWidth().raisedCard()) {
                        ReassuranceRow(Icons.Outlined.Group, Color(0xFFFFF4D6), Color(0xFFC98A12), "A profile for every child", "Each sibling keeps their own progress and grows their own garden.", first = true)
                        ReassuranceRow(Icons.Outlined.ShowChart, Color(0xFFE6F7EC), Color(0xFF1A9049), "Progress you can see", "Every lesson adds a plant to the garden, and you can see the last 7 days at a glance.")
                        ReassuranceRow(Icons.Outlined.StarOutline, Color(0xFFFFF4D6), Color(0xFFC98A12), "Designed with expertise", "An evidence-based, gamified way of learning, like a language app but for Islam.")
                    }
                }
                Section(modifier = Modifier.widthIn(max = WhyAlifbaReadableWidth + 40.dp), title = { SectionTitle("Questions parents ask") }) {
                    Column(Modifier.fillMaxWidth().raisedCard()) {
                        FaqRow("What age is Alifba for?", "Designed for ages 4 to 13+. Lessons grow with your child.", last = false)
                        FaqRow("Which languages is it in?", "English for now, with more languages coming soon.", last = true)
                    }
                }
                Column(
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(painterResource(R.drawable.paywall_moon), null, Modifier.size(64.dp, 82.dp), contentScale = ContentScale.Fit)
                    Text(
                        "Join 1000s of Muslim families\nlearning together.",
                        style = pwText(20.sp, lineHeight = 1.3f, align = TextAlign.Center)
                    )
                }
                // See plan button: the last thing on the page, scrolls with everything else.
                // The progress page pins its button to the bottom instead, so leave room for it.
                if (progress != null) {
                    Spacer(Modifier.navigationBarsPadding().height(96.dp))
                } else Box(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LessonPrimaryButton(kind = LessonButtonKind.Primary, height = 64.dp, onClick = { showSeePlanGate = true }) {
                                val title = "See ${name.possessive(sentenceStart = false)} plan"
                                // Shrinks for a long name, so the hands are never cut off
                                ShrinkToFitText(
                                    cheer(title),
                                    pwText(21.sp, color = Color.White, align = TextAlign.Center),
                                    Modifier.padding(horizontal = 12.dp).semantics { contentDescription = title }
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .widthIn(min = 120.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable(onClick = onNotNow)
                                    .semantics { role = Role.Button },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(PaywallSkipText, style = pwText(17.sp, color = PW.body, align = TextAlign.Center))
                            }
                        }
                    }
                }
            }
        }
        if (progress != null) {
            LessonProgressUnlockBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                onUnlock = { showSeePlanGate = true }
            )
        }
        if (showSeePlanGate) {
            ParentGate(
                onVerified = {
                    showSeePlanGate = false
                    onSeePlan()
                },
                onDismiss = { showSeePlanGate = false }
            )
        }
    }
}

@Composable
private fun Hero(name: PaywallName) {
    // Sky, with the hill, clouds and kids art pinned to the bottom at full width, edge to edge on
    // tablets too; the text stays within WhyAlifbaReadableWidth
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .hillArtBackground()
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = WhyAlifbaReadableWidth).fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(44.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Image(painterResource(R.drawable.paywall_moon), "Alifba moon", Modifier.size(44.dp, 56.dp), contentScale = ContentScale.Fit)
                }
                Spacer(Modifier.width(44.dp))
            }
            val title = buildAnnotatedString {
                append("${name.possessive(sentenceStart = true)} journey ")
                withStyle(SpanStyle(color = PW.blue)) { append("starts here") }
            }
            Text(title, style = pwText(36.sp, lineHeight = 1.08f, align = TextAlign.Center), modifier = Modifier.padding(top = 4.dp))
            Text(
                "Islamic lessons, audio stories and mini games, made fun for little learners.",
                style = pwText(17.sp, FontWeight.Normal, PW.body, 1.4f, TextAlign.Center)
            )
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("500+", "minutes of stories", Modifier.weight(1f))
                StatTile("100%", "narrated", Modifier.weight(1f))
                StatTile("Zero", "ads", Modifier.weight(1f))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "Rated 4.7 out of 5 on Google Play" }
            ) {
                Text("★★★★★", style = pwText(17.sp, color = Color(0xFFE9A81A)).copy(letterSpacing = 1.sp))
                Text("4.7 on Google Play", style = pwText(15.sp))
            }
        }
        // Room for the hill and the kids: the bottom 96 of the 390 x 206 art (the kids start 120
        // down), so the gap above their heads scales with the width
        Spacer(
            Modifier
                .padding(top = 14.dp)
                .fillMaxWidth()
                .aspectRatio(390f / 96f)
                .clearAndSetSemantics { contentDescription = "Four Alifba kids waving on a hill" }
        )
    }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier) {
    Column(
        modifier = modifier
            .drawBehind {
                drawRoundRect(Color(0x1A2F3350), topLeft = Offset(0f, 4.dp.toPx()), size = size, cornerRadius = CornerRadius(16.dp.toPx()))
            }
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(horizontal = 4.dp, vertical = 12.dp)
            .semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(value, style = pwText(26.sp, color = PW.blueDeep, lineHeight = 1f), maxLines = 1)
        Text(label, style = pwText(13.sp, color = PW.body, lineHeight = 1.2f, align = TextAlign.Center))
    }
}

@Composable
private fun SectionTitle(text: String, highlight: String? = null) {
    val t = buildAnnotatedString {
        append(text)
        highlight?.let { withStyle(SpanStyle(color = PW.blue)) { append(it) } }
    }
    Text(t, style = pwText(26.sp, lineHeight = 1.15f, align = TextAlign.Center), modifier = Modifier.fillMaxWidth())
}

@Composable
private fun Section(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 36.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        title()
        content()
    }
}

// ---------------------------------------------------------------------------------------------
// Features: two marquee rows of tiles
// ---------------------------------------------------------------------------------------------

private sealed interface FeatureArt {
    data class Picture(@DrawableRes val res: Int) : FeatureArt
    data object Quiz : FeatureArt
}

private data class FeatureTile(val label: String, val labelBg: Color, val labelInk: Color, val art: FeatureArt, val title: String)

private val lessonLabel = Triple("Bite sized Lessons", Color(0xFFEEF2FF), Color(0xFF2F48B8))
private val storyLabel = Triple("Audio story", Color(0xFFFFF4D6), Color(0xFF7A5200))
private val gardenLabel = Triple("Garden", Color(0xFFE2F4F5), Color(0xFF13636B))
private val gameLabel = Triple("Mini game", Color(0xFFE6F7EC), Color(0xFF146C38))
private val quizLabel = Triple("Quiz", Color(0xFFF1ECFD), Color(0xFF5B3BB8))

private fun tile(l: Triple<String, Color, Color>, art: FeatureArt, title: String) = FeatureTile(l.first, l.second, l.third, art, title)

private val featureRowTop = listOf(
    tile(lessonLabel, FeatureArt.Picture(R.drawable.paywall_lesson_allah_sees_and_hears), "Allah sees and hears"),
    tile(storyLabel, FeatureArt.Picture(R.drawable.paywall_story_creation_of_adam), "The Creation of Adam"),
    tile(gardenLabel, FeatureArt.Picture(R.drawable.paywall_garden_cabin), "Grow a garden"),
    tile(gameLabel, FeatureArt.Picture(R.drawable.paywall_game_sunnah_kitchen), "Sunnah kitchen"),
    tile(gardenLabel, FeatureArt.Picture(R.drawable.paywall_garden_pond), "Animals come to visit")
)

private val featureRowBottom = listOf(
    tile(quizLabel, FeatureArt.Quiz, "Picture, choice & fill-in"),
    tile(gameLabel, FeatureArt.Picture(R.drawable.paywall_game_hajj_walk_through), "Hajj walk-through"),
    tile(storyLabel, FeatureArt.Picture(R.drawable.paywall_story_year_of_the_elephant), "The Year of the Elephant"),
    tile(gardenLabel, FeatureArt.Picture(R.drawable.paywall_garden_flowers), "A new plant for every lesson")
)

@Composable
private fun FeaturesSection(onScrollDown: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFFF6DE))
                .padding(start = 20.dp, end = 20.dp, top = 36.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier.widthIn(max = WhyAlifbaReadableWidth).fillMaxWidth().align(Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SectionTitle("Learning that feels like ", "playing")
                Text(
                    "Lessons, quizzes, real-life scenarios, audio stories and mini games, with new ones added all the time. Lessons and mini games help their own garden grow.",
                    style = pwText(16.sp, FontWeight.Normal, PW.body, 1.4f)
                )
            }
            Column(modifier = Modifier.layoutBleed(20), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Marquee(durationMillis = 27_000, spacing = 12.dp, label = "Lessons, audio stories, mini games and a garden to grow") {
                    Spacer(Modifier.width(8.dp))
                    featureRowTop.forEach { FeatureTileView(it) }
                }
                Marquee(durationMillis = 22_000, spacing = 12.dp, reverse = true) {
                    Spacer(Modifier.width(8.dp))
                    featureRowBottom.forEach { FeatureTileView(it) }
                }
            }
        }
        // "Scroll to see more", sitting on the edge between the hero and this section
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-22).dp)
                .height(44.dp)
                .drawBehind {
                    drawRoundRect(Color(0x242F3350), topLeft = Offset(0f, 4.dp.toPx()), size = size, cornerRadius = CornerRadius(22.dp.toPx()))
                }
                .background(Color.White, RoundedCornerShape(22.dp))
                .border(2.dp, PW.line, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .clickable(onClick = onScrollDown)
                .semantics(mergeDescendants = true) { contentDescription = "Scroll down to see more" }
                .padding(start = 8.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(Modifier.size(30.dp).background(PW.blue, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Text("Scroll to see more", style = pwText(15.sp), maxLines = 1)
        }
    }
}

/** Pull a full-width row out past the section's [dp] side padding */
private fun Modifier.layoutBleed(dp: Int): Modifier = this.then(
    Modifier.layout { measurable, constraints ->
        val extra = (dp * 2).dp.roundToPx()
        val placeable = measurable.measure(
            constraints.copy(maxWidth = constraints.maxWidth + extra, minWidth = constraints.minWidth + extra)
        )
        layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
    }
)

@Composable
private fun FeatureTileView(t: FeatureTile) {
    Column(
        modifier = Modifier
            .padding(top = 6.dp, bottom = 12.dp)
            .width(140.dp)
            .raisedCard(18)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            t.label,
            style = pwText(12.sp, color = t.labelInk),
            maxLines = 1,
            modifier = Modifier.background(t.labelBg, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 2.dp)
        )
        when (val art = t.art) {
            is FeatureArt.Picture -> Image(
                painterResource(art.res),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(120.dp, 110.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PW.page)
            )
            // Fits the 120 x 110 picture box: the whole question on two lines and both answers,
            // each at a fixed height, so nothing is cut off on any device
            FeatureArt.Quiz -> Column(
                modifier = Modifier
                    .size(120.dp, 110.dp)
                    .background(PW.page, RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
            ) {
                Text(
                    "Who made the sky and stars?",
                    style = pwText(12.sp, lineHeight = 1.15f, align = TextAlign.Center),
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                MiniQuizOption("✓ Allah", Color(0xFF146C38), Color(0xFFE6F7EC), PW.green)
                MiniQuizOption("My friend", Color(0xFF7A7F99), Color.White, PW.line)
            }
        }
        Text(
            t.title,
            style = pwText(13.sp, lineHeight = 1.2f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.heightIn(min = 32.dp)
        )
    }
}

@Composable
private fun MiniQuizOption(label: String, text: Color, fill: Color, stroke: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .background(fill, RoundedCornerShape(9.dp))
            .border(2.dp, stroke, RoundedCornerShape(9.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = pwText(12.sp, color = text, lineHeight = 1f, align = TextAlign.Center), maxLines = 1)
    }
}

// ---------------------------------------------------------------------------------------------
// Reviews
// ---------------------------------------------------------------------------------------------

@Composable
private fun ReviewsSection() {
    var open by remember { mutableStateOf<ParentReview?>(null) }
    Section(title = { SectionTitle("Parents love Alifba") }) {
        Box(Modifier.layoutBleed(20)) {
            Marquee(
                durationMillis = 45_000,
                spacing = 12.dp,
                label = parentReviews.joinToString(" ") { "${it.flatQuote} ${it.name}, ${it.detail}." },
                swipeable = true
            ) {
                Spacer(Modifier.width(8.dp))
                parentReviews.forEach { review -> ReviewCard(review) { open = review } }
            }
        }
    }
    open?.let { review -> FullReviewDialog(review) { open = null } }
}

private val ReviewQuoteStyle @Composable get() = pwText(16.sp, FontWeight.Normal, PW.body, 1.45f)

@Composable
private fun ReviewStars(size: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(5) {
            Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFF5B020), modifier = Modifier.size(size.dp))
        }
    }
}

@Composable
private fun ReviewCard(r: ParentReview, onOpen: () -> Unit) {
    Column(
        modifier = Modifier
            .padding(top = 4.dp, bottom = 10.dp)
            .width(290.dp)
            .raisedCard()
            .clip(CardShape)
            .clickable(onClick = onOpen)
    ) {
        Image(
            painterResource(r.photo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)
        )
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ReviewStars(18)
            // An invisible six-line block underneath keeps every card the same height, whatever
            // the review length
            Box {
                Text(List(6) { "A" }.joinToString("\n"), style = ReviewQuoteStyle, maxLines = 6, modifier = Modifier.alpha(0f))
                Text(r.flatQuote, style = ReviewQuoteStyle, maxLines = 6, overflow = TextOverflow.Clip)
            }
            Text("Read more", style = pwText(15.sp, color = PW.blue))
            Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0xFFF0F2F7)))
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("${r.name} ${r.flag}", style = pwText(17.sp, color = PW.ink), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(r.detail, style = pwText(14.sp, FontWeight.Normal, PW.muted), maxLines = 1, overflow = TextOverflow.Clip)
            }
        }
    }
}

/** The whole review, opened by tapping a card */
@Composable
private fun FullReviewDialog(r: ParentReview, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(horizontal = 16.dp, vertical = 32.dp)
                .background(PW.page, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
        ) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 60.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painterResource(r.photo),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(20.dp))
                )
                Box(Modifier.semantics { contentDescription = "5 stars" }) { ReviewStars(20) }
                Text(r.quote, style = pwText(17.sp, FontWeight.Normal, PW.body, 1.5f))
                Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${r.name} ${r.flag}", style = pwText(18.sp, color = PW.ink))
                    Text(r.detail, style = pwText(15.sp, FontWeight.Normal, PW.muted))
                }
            }
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .size(40.dp)
                    .background(Color.White, CircleShape)
                    .border(2.dp, PW.line, CircleShape)
                    .clip(CircleShape)
                    .clickable(onClick = onClose)
                    .semantics { contentDescription = "Close" },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Close, contentDescription = null, tint = PW.ink, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Reassurance and FAQ rows
// ---------------------------------------------------------------------------------------------

@Composable
private fun ReassuranceRow(icon: ImageVector, bg: Color, tint: Color, title: String, body: String, first: Boolean = false) {
    if (!first) Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0xFFF0F2F7)))
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp).semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.size(44.dp).background(bg, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = pwText(18.sp))
            Text(body, style = pwText(15.sp, FontWeight.Normal, PW.body, 1.35f))
        }
    }
}

@Composable
private fun FaqRow(question: String, answer: String, last: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp).semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(question, style = pwText(17.sp))
        Text(answer, style = pwText(15.sp, FontWeight.Normal, PW.body, 1.4f))
    }
    if (!last) Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0xFFF0F2F7)))
}
