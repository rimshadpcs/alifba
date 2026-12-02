package com.alifba.alifba.presenation.activities.journey

import android.content.Intent
import android.content.pm.ActivityInfo
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alifba.alifba.BuildConfig
import com.alifba.alifba.R
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

/**
 * Debug builds only: open the Hajj journey straight at a stop, skipping the rest of the app, so
 * any stop can be checked in seconds. iOS has the same option (JourneyDebugLaunch.swift).
 *
 *   adb shell am start -S -n com.alifba.alifba/.presenation.main.MainActivity --es hajjStop sai
 *
 * Extras:
 *   hajjStop           the stop to open at (required; turns the option on)
 *   hajjStep           a step of that stop to open at (optional)
 *   hajjTestEmail, hajjTestPassword   a test account to sign in with (optional)
 *
 * The journey needs a signed-in user to read its content. With no test account given it uses
 * whoever is already signed in, or else signs in as a guest, as the app's own guest mode does.
 * -S restarts the app, which is needed to open at a different stop. Release builds ignore all of it.
 */
object JourneyDebugLaunch {
    /** The stop to open at, when a debug build was started with the hajjStop extra. */
    fun stop(intent: Intent?): String? =
        if (BuildConfig.DEBUG) intent?.getStringExtra("hajjStop")?.takeIf { it.isNotBlank() } else null

    internal suspend fun signIn(intent: Intent) {
        val auth = FirebaseAuth.getInstance()
        val email = intent.getStringExtra("hajjTestEmail")
        val password = intent.getStringExtra("hajjTestPassword")
        if (!email.isNullOrBlank() && !password.isNullOrBlank()) {
            if (!auth.currentUser?.email.equals(email, ignoreCase = true)) auth.signInWithEmailAndPassword(email, password).await()
        } else if (auth.currentUser == null) {
            auth.signInAnonymously().await()
        }
    }
}

@Composable
fun JourneyDebugScreen(intent: Intent, stop: String, onClose: () -> Unit) {
    val context = LocalContext.current
    var ready by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf<String?>(null) }
    val alifbaFont = remember {
        FontFamily(Font(R.font.vag_round, FontWeight.Normal), Font(R.font.vag_round_boldd, FontWeight.Bold))
    }

    LaunchedEffect(Unit) {
        (context as? ComponentActivity)?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        try {
            JourneyDebugLaunch.signIn(intent)
            ready = true
        } catch (e: Exception) {
            problem = e.message ?: e.toString()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(sceneSky), contentAlignment = Alignment.Center) {
        when {
            ready -> JourneyPlayerScreen(
                activityId = "hajj",
                alifbaFont = alifbaFont,
                onClose = onClose,
                startStop = stop,
                startStep = intent.getStringExtra("hajjStep")
            )
            problem != null -> Text("Debug launch couldn't sign in: $problem", modifier = Modifier.padding(24.dp))
            else -> CircularProgressIndicator()
        }
    }
}
