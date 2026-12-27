package com.alifba.alifba.presenation.activities

import android.net.Uri
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed interface ActivityHubState {
    data object Loading : ActivityHubState

    /** [fromFirestore] is false when the sections are the ones built into the app. */
    data class Ready(val sections: List<HubSection>, val fromFirestore: Boolean) : ActivityHubState
}

/**
 * Loads the Play (Activities) tab from Firestore:
 *
 *   activity_hub/{sectionId}                 title, icon, order, visible, style
 *   activity_hub/{sectionId}/items/{itemId}  one card each
 *
 * Hidden sections and items are dropped, and so are sections left with no cards. If nothing can
 * be loaded (offline with no cache, signed out, or no cards published yet) the tab falls back to
 * the sections built into the app, so it's never empty.
 */
class ActivityHubViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    private val _state = MutableStateFlow<ActivityHubState>(ActivityHubState.Loading)
    val state: StateFlow<ActivityHubState> = _state

    /**
     * Called each time the tab opens. The first call shows a spinner; later ones keep the current
     * sections on screen and swap in the fresh ones when they arrive.
     */
    fun load() {
        viewModelScope.launch {
            val remote = try {
                fetchSections()
            } catch (e: Exception) {
                Log.w(TAG, "Couldn't load activity_hub, using the built-in sections", e)
                emptyList()
            }
            _state.value = if (remote.isNotEmpty()) {
                ActivityHubState.Ready(remote, fromFirestore = true)
            } else {
                ActivityHubState.Ready(bundledActivityHub, fromFirestore = false)
            }
        }
    }

    private suspend fun fetchSections(): List<HubSection> = coroutineScope {
        val sectionDocs = firestore.collection(COLLECTION).get().await().documents
            .filter { it.getBoolean("visible") != false }

        // One read per section for its cards, all at once
        sectionDocs.map { doc ->
            async {
                val items = doc.reference.collection("items").get().await().documents
                    .filter { it.getBoolean("visible") != false || (it.getLong("showFrom") ?: Long.MAX_VALUE) <= HUB_FORMAT }
                    .mapNotNull(::parseItem)
                    .sortedBy { it.order }
                parseSection(doc, items)
            }
        }.awaitAll()
            .filterNotNull()
            .filter { it.items.isNotEmpty() }
            .sortedBy { it.order }
    }

    private fun parseSection(doc: DocumentSnapshot, items: List<HubItem>): HubSection? {
        val title = doc.getString("title")?.takeIf { it.isNotBlank() } ?: return null
        val style = doc.get("style") as? Map<*, *>
        return HubSection(
            id = doc.id,
            title = title,
            icon = sectionIconRes(doc.getString("icon").orEmpty()),
            order = doc.getLong("order")?.toInt() ?: Int.MAX_VALUE,
            style = HubStyle(
                layout = if (style?.get("layout") == "grid") HubLayout.Grid else HubLayout.Row,
                cardSize = when (style?.get("cardSize")) {
                    "large" -> HubCardSize.Large
                    "small" -> HubCardSize.Small
                    else -> HubCardSize.Medium
                },
                headerColor = parseColor(style?.get("headerColor")) ?: Color.White,
                accentColor = parseColor(style?.get("accentColor")) ?: Color(0xFF4A7FE0),
                bandColor = parseColor(style?.get("bandColor"))
            ),
            items = items,
            // Two lines if any title is long, so a long title is never cut off
            titleLines = if (items.any { it.title.length > LONG_TITLE }) 2 else 1
        )
    }

    private fun parseItem(doc: DocumentSnapshot): HubItem? {
        val title = doc.getString("title")?.takeIf { it.isNotBlank() } ?: return null
        val bundled = doc.getString("cardArt")?.let(::bundledCardArtRes)
        val remotePath = doc.getString("cardArtRemote")?.takeIf { it.isNotBlank() }
        return HubItem(
            id = doc.id,
            title = title,
            subtitle = doc.getString("subtitle").orEmpty(),
            countLabel = doc.getString("countLabel").orEmpty(),
            // The copy shipped in the app wins: it needs no download and works offline
            art = when {
                bundled != null -> CardArt.Bundled(bundled)
                remotePath != null -> CardArt.Remote(storageUrl(remotePath, doc.getLong("cardArtVersion")?.toInt()))
                else -> CardArt.Missing
            },
            isNew = doc.getString("badge") == "new",
            premium = doc.getBoolean("premium") == true,
            order = doc.getLong("order")?.toInt() ?: Int.MAX_VALUE,
            type = doc.getString("type").orEmpty(),
            tint = parseColor(doc.getString("tint"))
        )
    }

    /** "#RRGGBB" to a colour, or null if it isn't one. */
    private fun parseColor(value: Any?): Color? {
        val hex = (value as? String)?.removePrefix("#") ?: return null
        if (hex.length != 6) return null
        return hex.toLongOrNull(16)?.let { Color(0xFF000000 or it) }
    }

    /** Public download address of a file in the project's Storage bucket. [version] is raised when the picture is redrawn. */
    private fun storageUrl(path: String, version: Int?): String {
        val bucket = FirebaseApp.getInstance().options.storageBucket ?: DEFAULT_BUCKET
        return "https://firebasestorage.googleapis.com/v0/b/$bucket/o/${Uri.encode(path)}?alt=media${PictureVersions.suffix(version)}"
    }

    private companion object {
        const val TAG = "ActivityHub"
        const val COLLECTION = "activity_hub"

        /**
         * Which hub cards this build can open. A card can be hidden from older builds with
         * `visible: false` and still shown here with `showFrom: <this number or lower>`, so a new
         * activity goes live for new builds only. Raise it (here and in iOS) with each new card type.
         * 2: "treasure-room" (Amazing Quran).
         * 3: "workshop" (Muslim discoverers).
         * 4: "sky" (The night sky).
         * 5: "body" (My amazing body).
         * 6: "memory" (the Play section's memory games).
         * 7: "match-lines" (the Play section's draw-the-line games).
         * 8: "order-timeline" (the Play section's put-in-order games).
         * 9: "deal": "in-order" in put-in-order games (Prophets in order, all 25).
         */
        const val HUB_FORMAT = 9L
        const val DEFAULT_BUCKET = "alifba-app.appspot.com"
        const val LONG_TITLE = 18
    }
}
