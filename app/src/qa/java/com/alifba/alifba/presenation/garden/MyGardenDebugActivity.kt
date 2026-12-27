package com.alifba.alifba.presenation.garden

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alifba.alifba.R
import com.alifba.alifba.presenation.onboarding.OnboardingScreen
import dagger.hilt.android.AndroidEntryPoint
import com.alifba.alifba.presenation.paywall.LessonProgressSummary
import com.alifba.alifba.presenation.paywall.WhyAlifbaScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color

/**
 * QA build only: the garden with made-up progress. Nothing is read or saved.
 * adb shell am start -n com.alifba.alifba.qa/com.alifba.alifba.presenation.garden.MyGardenDebugActivity -e sample some
 * Samples: new, first, some, slow, full, thirsty, dying, rain, reward-<new-lesson|mark|review|plain|stamp>, reminder1, reminder2, reminder3, page-progress, page-why, onboarding (with -e step <0-15>), paywall-<onboarding|add_profile|lessons|stories|games|letters>. iOS: MyGardenDebug.swift.
 */
@AndroidEntryPoint
class MyGardenDebugActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val sample = intent.getStringExtra("sample") ?: "some"
        if (sample.startsWith("reminder")) {
            // As if today's reminder were due, this many days after the last task
            val ago = sample.removePrefix("reminder").toIntOrNull() ?: 2
            MyGardenReminder.update(this, MyGardenRecord(lastDay = MyGardenState.today() - ago), "Amina", MyGardenKeeper.table)
            sendBroadcast(android.content.Intent(this, com.alifba.alifba.service.LessonReminderReceiver::class.java))
            finish()
            return
        }
        if (sample.startsWith("paywall-")) {
            val variant = com.alifba.alifba.presenation.paywall.PaywallVariant.values().firstOrNull { it.analyticsName == sample.removePrefix("paywall-") }
                ?: com.alifba.alifba.presenation.paywall.PaywallVariant.Onboarding
            setContent { com.alifba.alifba.presenation.paywall.Paywall(variant = variant, legacySource = "qa", onPurchased = {}, onDismiss = {}, alreadyGated = true) }
            return
        }
        if (sample == "onboarding") {
            val step = intent.getStringExtra("step")?.toIntOrNull() ?: 0
            setContent { OnboardingScreen(onComplete = {}, onExit = {}, startStep = step) }
            return
        }
        if (sample.startsWith("reward-")) {
            setContent {
                fun item(id: String, title: String, kind: String) = MyGardenNews.Item(id, title, listOf(kind), null, false)
                Box(Modifier.fillMaxSize().background(Color(0xFFCDE8F7))) {
                    when (sample) {
                        "reward-new-lesson" -> GardenRewardCard(item("lesson:126", "A new lesson", "peony"), {}) {}
                        "reward-new-game" -> GardenRewardCard(item("game:brand-new", "Memory: Little farm", "blocks")) {}
                        "reward-new-stamp" -> {
                            // As when it is counted a moment after it is earned
                            LaunchedEffect(Unit) { kotlinx.coroutines.delay(4000); MyGardenNews.arrived(item("stamp:brand_new", "", "kite"), "stamp:brand_new") }
                            com.alifba.alifba.presenation.activities.safari.SafariBadge("brand_new", "Brave explorer", androidx.compose.ui.text.font.FontFamily(androidx.compose.ui.text.font.Font(R.font.vag_round_boldd))) {}
                        }
                        "reward-mark" -> GardenRewardCard(item("mark:29", "Fatha", "mushroom"), {}) {}
                        "reward-review" -> GardenRewardCard(item("review:1", "Unit 1 review", "koi"), {}) {}
                        "reward-plain" -> com.alifba.alifba.presenation.activities.safari.SafariBadge("water_coast", "Coast explorer", androidx.compose.ui.text.font.FontFamily(androidx.compose.ui.text.font.Font(R.font.vag_round_boldd)), setOf("water_coast")) {}
                        "reward-stamp" -> com.alifba.alifba.presenation.activities.safari.SafariBadge("water_coast", "Coast explorer", androidx.compose.ui.text.font.FontFamily(androidx.compose.ui.text.font.Font(R.font.vag_round_boldd)), setOf("water_coast", "water_deep")) {}
                    }
                }
            }
            return
        }
        if (sample.startsWith("page-")) {
            setContent {
                when (sample) {
                    "page-progress" -> WhyAlifbaScreen(childName = "Amina", onSeePlan = {}, onNotNow = {}, progress = LessonProgressSummary(
                        step = 3, topics = listOf("Allah Made Everything", "Saying Bismillah", "Prophet Nuh’s Ark"), markNewest = true, parentName = "Sara", childName = "Amina",
                        garden = listOf("daisy", "poppy", "dandelion", "pot1", "letter0"), quizzes = 9, xp = 120
                    ))
                    "page-why" -> WhyAlifbaScreen(childName = "Amina", onSeePlan = {}, onNotNow = {})
                }
            }
            return
        }
        setContent {
            val scope = rememberCoroutineScope()
            val model = remember { MyGardenModel(applicationContext, scope, state(if (sample == "slow") "some" else sample), sampleWait = if (sample == "slow") 6000 else 1500) }
            var tabs by remember { mutableStateOf(true) }
            LaunchedEffect(Unit) { model.open() }
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().padding(bottom = if (tabs) 80.dp else 0.dp)) {
                    MyGardenContent(model, "Amina", 6, R.drawable.deenasaur_head, open = {}, showTabs = { tabs = it }, onSettings = {}, onEditProfile = {}, onSwitchChild = {})
                }
                // Where the tab bar sits in the app
                if (tabs) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(100.dp).background(Color.White, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)))
            }
        }
    }

    private fun state(sample: String): MyGardenState {
        val table = MyGardenKeeper.table
        val today = MyGardenState.today()
        val n = mapOf("new" to 0, "first" to 1, "full" to table.tasks.size)[sample] ?: 42
        // Lessons, games and writing mixed, as a child would do them
        val byTab = table.tasks.groupBy { MyGardenTable.tab(it.id).let { t -> if (t == MyGardenTable.Tab.Colour) MyGardenTable.Tab.Play else t } }
        val order = table.tasks.indices.flatMap { i -> listOf(MyGardenTable.Tab.Learn, MyGardenTable.Tab.Play, MyGardenTable.Tab.Write).mapNotNull { byTab[it]?.getOrNull(i) } }.take(n)
        val gifts = MyGardenRecord(done = if (sample == "full") (11..22).map { "game:new-$it" }.toSet() else emptySet()).withNewTasks(table, if (sample == "full") (126..155).map { "$it" } else emptyList()).gifts
        val finished = order.map { it.id }.toSet() + gifts.keys
        val last = mapOf("thirsty" to 2, "dying" to 3)[sample] ?: 0
        val days = (0 until minOf(7, n)).filter { last + it < 7 }.associate { today - last - it to if (sample == "full") 2 else 1 }
        val record = MyGardenRecord(known = finished, gifts = gifts, lastDay = if (n == 0) null else today - last, days = days, rain = sample == "rain")
        val seen = MyGardenState(table, record, finished, today).owned.toSet() - if (sample == "some" || sample == "first") order.takeLast(2).map { it.kind }.toSet() else emptySet()
        return MyGardenState(table, record.copy(seen = seen), finished, today)
    }
}
