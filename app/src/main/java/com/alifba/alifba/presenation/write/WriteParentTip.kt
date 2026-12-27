package com.alifba.alifba.presenation.write

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FamilyRestroom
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.ui_components.widgets.LessonTheme
import kotlinx.coroutines.delay

/** Once each time the app is started, not at every visit to the tab */
private var seen = false

/** A small bar that slides down over the Write tab the first time it opens after the app starts: it goes by itself after 8 seconds, or with its cross. iOS: WriteParentTip.swift. */
@Composable
fun WriteParentTip(modifier: Modifier = Modifier) {
    val k = LessonTheme.scale(); val shape = RoundedCornerShape(18.dp); var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { if (!seen) { seen = true; shown = true; delay(8000); shown = false } }
    AnimatedVisibility(shown, modifier.statusBarsPadding(), enter = slideInVertically { -it } + fadeIn(), exit = slideOutVertically { -it } + fadeOut()) {
        Row(
            Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp).widthIn(max = (460 * k).dp).fillMaxWidth().shadow(8.dp, shape).background(Color.White, shape).border(2.dp, LessonTheme.line, shape)
                .padding(start = (16 * k).dp, end = (4 * k).dp, top = (4 * k).dp, bottom = (4 * k).dp),
            horizontalArrangement = Arrangement.spacedBy((10 * k).dp), verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.FamilyRestroom, null, Modifier.size((24 * k).dp), tint = LessonTheme.primary)
            Column(Modifier.weight(1f).padding(vertical = (8 * k).dp), verticalArrangement = Arrangement.spacedBy((3 * k).dp)) {
                Text("Best with a parent", style = writeBold(17 * k))
                Text("Some Arabic sounds may not be exactly right. Please help your child say them correctly.", style = writeBold(14 * k, WriteTheme.soft).copy(fontWeight = FontWeight.Normal, lineHeight = (19 * k).sp))
            }
            Box(Modifier.size((48 * k).dp).writeTap("Close") { shown = false }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Close, "Close", Modifier.size((20 * k).dp), tint = WriteTheme.soft) }
        }
    }
}
