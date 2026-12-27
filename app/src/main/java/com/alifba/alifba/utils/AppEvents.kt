package com.alifba.alifba.utils

import android.util.Log
import com.alifba.alifba.BuildConfig
import com.posthog.PostHog

/**
 * Sends what children do on the Write tab, in the garden and in the onboarding to PostHog. Never a child's name or
 * drawing. Debug builds don't set PostHog up (AlifbaApp), so there the event is only logged. iOS: AppEvents.swift.
 */
object AppEvents {
    fun send(event: String, properties: Map<String, Any> = emptyMap()) {
        if (BuildConfig.DEBUG) Log.d("AppEvent", "$event ${properties.toSortedMap().entries.joinToString(" ") { "${it.key}=${it.value}" }}")
        PostHog.capture(event = event, properties = properties)
    }
}
