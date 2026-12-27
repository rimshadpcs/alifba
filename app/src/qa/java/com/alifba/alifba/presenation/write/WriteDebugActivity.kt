package com.alifba.alifba.presenation.write

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * QA build only: the Write tab with made-up progress. Nothing is read or saved.
 * adb shell am start -n com.alifba.alifba.qa/com.alifba.alifba.presenation.write.WriteDebugActivity -e show letter --ei n 5 --ei step 3
 * show: home (n letters learned; a lesson opened from it starts at step), letter (n is its place in the alphabet), mark (n is 29 for Fatha), join (33 to 39; home 33 is at the first, home 40 past the last), sound (40 to 42), double (43 to 46), first (47 to 50) or review (n is the unit). iOS: WriteDebug.swift.
 */
class WriteDebugActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val show = intent.getStringExtra("show") ?: "home"; val n = intent.getIntExtra("n", 0); val step = intent.getIntExtra("step", 0)
        val learned = when (show) { "letter", "mark" -> n - 1; "review" -> listOf(0, 7, 13, 19, 28, 32, 40, 43, 47, 51)[n.coerceIn(0, 9)]; else -> n }
        val book = WriteBook.get(this)
        val reviewed = book.units.filter { u -> u.review.isNotEmpty() && (book.lettersOf(u.id).map { it.order } + book.marksOf(u.id).map { it.order + 1 } + book.joinsOf(u.id).map { it.order + 1 } + book.soundsOf(u.id).map { it.order + 1 } + book.doublesOf(u.id).map { it.order + 1 } + book.firstsOf(u.id).map { it.order + 1 }).all { it <= learned } && (show != "review" || u.id < n) }.map { it.id }.toSet()
        val progress = WriteProgress(this, true, (1..learned.coerceAtMost(28)).toSet(), reviewed, (29..learned.coerceAtMost(32)).toSet(), book.joins.map { it.order }.filter { it < learned }.toSet(), (book.sounds.map { it.order } + book.doubles.map { it.order } + book.firsts.map { it.order }).filter { it < learned }.toSet())
        setContent {
            var open by remember { mutableStateOf(when (show) { "letter" -> WriteSpot.Letter(n); "mark" -> WriteSpot.Mark(n); "join" -> WriteSpot.Join(n); "sound" -> WriteSpot.Sound(n); "double" -> WriteSpot.Double(n); "first" -> WriteSpot.First(n); "review" -> WriteSpot.Review(n); else -> null }) }
            val scroll = remember { ScrollState(0) }
            val spot = open
            if (spot != null) WriteLessonScreen(spot, progress, step) { open = null }
            else Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize().padding(bottom = 80.dp)) { WriteNotebook(progress, scroll) { open = it } }
                // Where the tab bar sits in the app
                Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(100.dp).background(Color.White, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)))
            }
        }
    }
}
