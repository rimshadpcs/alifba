package com.alifba.alifba.presenation.activities

import android.content.pm.ActivityInfo
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alifba.alifba.R
import com.alifba.alifba.presenation.activities.journey.JourneyPlayerScreen

/**
 * The Activities (Play) tab. It's a full-screen landscape screen of activity sections: while it's up
 * the app is turned to landscape and the bottom nav is hidden, and [onClose] (the close button or
 * the system back button) hands control back to the host, which switches to another tab.
 */
@Composable
fun ActivitiesScreen(
    onShowBottomNav: (Boolean) -> Unit = {},
    onClose: () -> Unit = {},
    hubViewModel: ActivityHubViewModel = viewModel()
) {
    // Sections and cards come from Firestore, falling back to the ones built into the app
    val hubState by hubViewModel.state.collectAsState()
    LaunchedEffect(Unit) { hubViewModel.load() }
    val context = LocalContext.current
    // screenWidthDp is over 600 on any phone once it's in landscape, so go by the short side.
    val isTablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    val alifbaFont = FontFamily(
        Font(R.font.vag_round, FontWeight.Normal),
        Font(R.font.vag_round_boldd, FontWeight.Bold)
    )
    val currentOnShowBottomNav by rememberUpdatedState(onShowBottomNav)

    // Landscape with no bottom nav while this tab is showing; portrait and nav back on leaving.
    // MainActivity handles orientation changes itself (configChanges), so nothing is recreated.
    DisposableEffect(Unit) {
        val activity = context as? ComponentActivity
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        currentOnShowBottomNav(false)

        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            currentOnShowBottomNav(true)
        }
    }

    // The journey being played, if any. It covers the hub; closing it shows the hub again.
    var openJourneyId by rememberSaveable { mutableStateOf<String?>(null) }

    val journeyId = openJourneyId
    if (journeyId != null) {
        JourneyPlayerScreen(
            activityId = journeyId,
            alifbaFont = alifbaFont,
            onClose = { openJourneyId = null }
        )
        return
    }

    BackHandler { onClose() }

    ActivitySectionsScreen(
        sections = (hubState as? ActivityHubState.Ready)?.sections.orEmpty(),
        isLoading = hubState is ActivityHubState.Loading,
        alifbaFont = alifbaFont,
        isTablet = isTablet,
        // Only journeys can be played so far. A journey card's id is its activities/{id} document.
        onItemClick = { section, item -> if (section.id == JOURNEYS_SECTION) openJourneyId = item.id },
        onClose = onClose
    )
}

private const val JOURNEYS_SECTION = "journeys"
