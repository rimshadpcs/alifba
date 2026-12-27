package com.alifba.alifba.presenation.home.layout.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.alifba.alifba.presenation.activities.ActivitiesScreen
import com.alifba.alifba.presenation.home.HomeViewModel
import com.alifba.alifba.presenation.garden.MyGardenScreen
import com.alifba.alifba.presenation.home.layout.ProfileViewModel
import com.alifba.alifba.ui_components.dialogs.ParentGate
import com.alifba.alifba.presenation.stories.AudioPlayerViewModel
import com.alifba.alifba.presenation.stories.StoriesWithAudioPlayerScreen
import com.alifba.alifba.presenation.write.WriteScreen
import com.alifba.alifba.ui_components.navigation.BottomNavigationBar
import com.alifba.alifba.ui_components.navigation.BottomNavDestination
import com.alifba.alifba.ui_components.theme.white
import com.alifba.alifba.ui_components.widgets.MiniPlayer
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun ProfileScreenWithNavigation(
    navController: NavController,
    profileViewModel: ProfileViewModel
) {
    // Ensure profile updates are real-time while on this screen
    LaunchedEffect(profileViewModel) {
        android.util.Log.d("ProfileNav", "Starting ProfileViewModel listener in ProfileScreenWithNavigation")
        profileViewModel.startProfileListener()
    }
    DisposableEffect(profileViewModel) {
        onDispose {
            android.util.Log.d("ProfileNav", "Stopping ProfileViewModel listener in ProfileScreenWithNavigation")
            profileViewModel.stopProfileListener()
        }
    }
    var currentDestination by remember { mutableStateOf(BottomNavDestination.Account) }
    var showBottomNav by remember { mutableStateOf(true) }
    var shouldOpenAudioPlayer by remember { mutableStateOf(false) }
    val audioPlayerViewModel: AudioPlayerViewModel = hiltViewModel()
    val currentStory by audioPlayerViewModel.currentStory.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(white)
    ) {
        // Main content with conditional bottom padding
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showBottomNav) 80.dp else 0.dp) // Only add padding when bottom nav is visible
        ) {
            when (currentDestination) {
                BottomNavDestination.Home -> {
                    // Navigate to home when Home is selected
                    LaunchedEffect(Unit) {
                        navController.navigate("homeScreen") {
                            popUpTo("profile") { inclusive = true }
                        }
                    }
                }
                BottomNavDestination.Write -> WriteScreen(
                    profileViewModel = profileViewModel,
                    navController = navController,
                    onShowBottomNav = { show -> showBottomNav = show },
                    onGarden = { currentDestination = BottomNavDestination.Account }
                )
                BottomNavDestination.Stories -> {
                    StoriesWithAudioPlayerScreen(
                        navController = navController,
                        onShowBottomNav = { show -> showBottomNav = show },
                        initialSelectedStory = if (shouldOpenAudioPlayer) currentStory else null,
                        shouldOpenAudioPlayer = shouldOpenAudioPlayer,
                        onAudioPlayerOpened = { shouldOpenAudioPlayer = false }
                    )
                }
                BottomNavDestination.Activities -> {
                    ActivitiesScreen(
                        onShowBottomNav = { show -> showBottomNav = show },
                        onClose = { currentDestination = BottomNavDestination.Account }
                    )
                }
                BottomNavDestination.Account -> {
                    MyGardenScreen(
                        navController = navController,
                        profileViewModel = profileViewModel,
                        open = { currentDestination = it },
                        showTabs = { showBottomNav = it }
                    )
                }
            }
        }
        
        // Mini player overlay (floating above bottom navigation) - only show when not in audio player
        val currentStory by audioPlayerViewModel.currentStory.collectAsState()
        MiniPlayer(
            onExpandClick = {
                if (currentDestination == BottomNavDestination.Stories) {
                    // Already in Stories, trigger audio player to open
                    shouldOpenAudioPlayer = true
                } else {
                    // Switch to Stories and open audio player
                    currentDestination = BottomNavDestination.Stories
                    shouldOpenAudioPlayer = true
                }
            },
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = if (showBottomNav) 112.dp else 16.dp), // Increased from 96dp to 112dp for better spacing
            isInAudioPlayer = !showBottomNav,
            onClose = {
                // Stop audio and hide mini player by clearing the current story
            }
        )
        
        // Bottom navigation overlay - only show when not in audio player
        if (showBottomNav) {
            Box(
                modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
            ) {
                BottomNavigationBar(
                    currentDestination = currentDestination,
                    onDestinationClick = { destination ->
                        currentDestination = destination
                    },
                    profileViewModel = profileViewModel
                )
            }
        }
    }
}
