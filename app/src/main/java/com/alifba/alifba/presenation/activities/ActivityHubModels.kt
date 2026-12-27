package com.alifba.alifba.presenation.activities

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import com.alifba.alifba.R

// What the Play (Activities) tab shows: sections, each with a row or grid of cards. Loaded from
// Firestore (activity_hub/{sectionId} and its items subcollection) by ActivityHubViewModel, with
// bundledActivityHub as the fallback. iOS mirrors this in ActivityHubModels.swift.

enum class HubLayout { Row, Grid }

enum class HubCardSize(val widthScale: Float) { Large(1.3f), Medium(1f), Small(0.8f) }

data class HubStyle(
    val layout: HubLayout = HubLayout.Row,
    val cardSize: HubCardSize = HubCardSize.Medium,
    // Background of the section's header pill
    val headerColor: Color = Color.White,
    // The section's colour: its lit tab, and the cards' tint when a card has none of its own
    val accentColor: Color = Color(0xFF4A7FE0),
    // The pale band behind the section's cards; null for a pale accentColor
    val bandColor: Color? = null
) {
    /** The band behind the section's cards */
    val band: Color get() = bandColor ?: lerp(accentColor, Color.White, 0.86f)
}

/** A deeper, richer shade of this colour, for a card's chunky bottom edge */
val Color.edgeShade: Color
    get() {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(toArgb(), hsv)
        hsv[1] = (hsv[1] * 1.7f + 0.08f).coerceAtMost(1f)
        hsv[2] *= 0.84f
        return Color(android.graphics.Color.HSVToColor(hsv))
    }

/** Where a card's illustration comes from. */
sealed interface CardArt {
    /** An illustration shipped inside the app. */
    data class Bundled(@DrawableRes val res: Int) : CardArt

    /** An illustration downloaded from Storage, for cards added after this app version shipped. */
    data class Remote(val url: String) : CardArt

    /** Neither a known bundled name nor a remote file: the card shows a plain placeholder. */
    data object Missing : CardArt
}

data class HubItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val countLabel: String,
    val art: CardArt,
    val isNew: Boolean = false,
    val premium: Boolean = false,
    val order: Int = 0,
    /** "collection": the card opens a chapter screen (activities/{id} lists the chapters). "memory": a memory game (games/{id}); "match-lines": a draw-the-line game (games/{id}); "order-timeline": a put-in-order game (games/{id}). Empty: it opens the activity itself. */
    val type: String = "",
    /** The card's own colour behind its title, matching its picture; null for a pale version of the section's colour */
    val tint: Color? = null
)

data class HubSection(
    val id: String,
    val title: String,
    @DrawableRes val icon: Int,
    val order: Int,
    val style: HubStyle = HubStyle(),
    val items: List<HubItem>,
    // Lines kept for card titles, so every card in the section is the same height
    val titleLines: Int = 1
) {
    /** The name on the section's tab: the title up to any colon, so "Play: memory & matching" is "Play" */
    val tabTitle: String
        get() = title.substringBefore(':').trim().ifEmpty { title }
}

/** Header icon for a section's Firestore `icon` key. */
@DrawableRes
fun sectionIconRes(key: String): Int = when (key) {
    "path" -> R.drawable.activity_icon_journey
    "search" -> R.drawable.activity_icon_explore
    "book" -> R.drawable.activity_icon_bookshelf
    "cards" -> R.drawable.activity_icon_memory
    "paintbrush" -> R.drawable.activity_icon_colouring
    "sparkle" -> R.drawable.activity_icon_wonder
    else -> R.drawable.activity_icon_explore
}

/**
 * The bundled illustration for a Firestore `cardArt` name, or null if this app version doesn't
 * ship one. Listed by hand (not looked up by resource name) so R8 keeps every drawable.
 */
@DrawableRes
fun bundledCardArtRes(name: String): Int? = when (name.removePrefix("journey_").removePrefix("activity_")) {
    "hajj" -> R.drawable.journey_hajj
    "umrah" -> R.drawable.journey_umrah
    "seerah" -> R.drawable.journey_seerah
    "prophets" -> R.drawable.journey_prophets
    "explore_zoo" -> R.drawable.activity_explore_zoo
    "explore_garden" -> R.drawable.activity_explore_garden
    "sunnah-garden" -> R.drawable.activity_explore_garden
    "explore_kitchen" -> R.drawable.activity_explore_kitchen
    "sunnah-kitchen" -> R.drawable.activity_explore_kitchen
    "explore_water" -> R.drawable.activity_explore_water
    "wonders-of-water" -> R.drawable.activity_explore_water
    "read_gates" -> R.drawable.activity_read_gates
    "gates-of-jannah" -> R.drawable.activity_read_gates
    "read_nature" -> R.drawable.activity_read_nature
    "signs-in-nature" -> R.drawable.activity_read_nature
    "night-sky" -> R.drawable.activity_wonder_sky
    "amazing-quran" -> R.drawable.activity_wonder_quran
    "my-amazing-body" -> R.drawable.activity_wonder_body
    "muslim-discoverers" -> R.drawable.activity_read_discoverers
    "read_discoverers" -> R.drawable.activity_read_discoverers
    "read_months" -> R.drawable.activity_read_months
    "play_masjid" -> R.drawable.activity_play_masjid
    "memory-masjid" -> R.drawable.activity_play_masjid
    "play_ramadan" -> R.drawable.activity_play_ramadan
    "play_hajj" -> R.drawable.activity_play_hajj
    "play_duas" -> R.drawable.activity_play_duas
    "play_prophets" -> R.drawable.activity_play_prophets
    "match-prophets" -> R.drawable.activity_play_prophets
    "play_order" -> R.drawable.activity_play_order
    "order-prophets" -> R.drawable.activity_play_order
    else -> null
}

private fun bundled(id: String, title: String, subtitle: String, count: String, @DrawableRes art: Int, order: Int, isNew: Boolean = false, premium: Boolean = false) =
    HubItem(id, title, subtitle, count, CardArt.Bundled(art), isNew, premium, order)

/** A built-in section's colour and band */
private fun bundledStyle(accent: Long, band: Long) = HubStyle(accentColor = Color(accent), bandColor = Color(band))

/**
 * The sections and cards built into this app version. Shown when Firestore can't be reached or
 * has no cards yet. Same content, in the same order, as iOS's bundledActivityHub.
 */
val bundledActivityHub: List<HubSection> = listOf(
    HubSection(
        "journeys", "Journeys", R.drawable.activity_icon_journey, 1, style = bundledStyle(0xFF4A7FE0, 0xFFE3EFFC),
        items = listOf(
            bundled("hajj", "Hajj walk-through", "Walk the steps of Hajj", "14 stops", R.drawable.journey_hajj, 1),
            bundled("umrah", "Umrah walk-through", "The journey you can make any time", "5 stops", R.drawable.journey_umrah, 2),
            bundled("seerah", "Seerah river", "Sail through the life of the Prophet ﷺ", "14 stops", R.drawable.journey_seerah, 3),
            bundled("prophets", "Prophets' trail", "From Adam to Muhammad ﷺ", "25 prophets", R.drawable.journey_prophets, 4).copy(type = "collection")
        )
    ),
    HubSection(
        "explore", "Explore", R.drawable.activity_icon_explore, 2, style = bundledStyle(0xFF3E9E5C, 0xFFE2F2DA),
        items = listOf(
            bundled("sunnah-kitchen", "Sunnah kitchen", "Cook the dishes the Prophet ﷺ loved", "11 recipes", R.drawable.activity_explore_kitchen, 1).copy(type = "kitchen"),
            bundled("quran-zoo", "Quran zoo", "Meet the animals named in the Quran", "22 animals", R.drawable.activity_explore_zoo, 2).copy(type = "safari"),
            bundled("sunnah-garden", "Sunnah garden", "Grow plants from the Quran and Sunnah", "14 plants", R.drawable.activity_explore_garden, 3).copy(type = "garden"),
            bundled("wonders-of-water", "Wonders of water", "Seas, rivers and rain from the Quran", "15 wonders", R.drawable.activity_explore_water, 4).copy(type = "voyage"),
            bundled("gates-of-jannah", "Gates of Jannah", "Open the 8 doors", "8 doors", R.drawable.activity_read_gates, 5, premium = true).copy(type = "gates")
        )
    ),
    HubSection(
        "wonder", "Wonders", R.drawable.activity_icon_wonder, 3, style = bundledStyle(0xFFC98A1B, 0xFFFBF0D6),
        items = listOf(
            bundled("signs-in-nature", "Signs in nature", "Sky, rain, mountains and colours in the Quran", "8 signs", R.drawable.activity_read_nature, 1).copy(type = "playground"),
            bundled("amazing-quran", "Amazing Quran", "Fun facts about Allah's book", "15 facts", R.drawable.activity_wonder_quran, 2).copy(type = "treasure-room"),
            bundled("muslim-discoverers", "Muslim discoverers", "Inventors who wondered about Allah's world", "11 discoverers", R.drawable.activity_read_discoverers, 3).copy(type = "workshop"),
            bundled("night-sky", "The night sky", "Stars, planets and finding the way", "9 wonders", R.drawable.activity_wonder_sky, 4).copy(type = "sky"),
            bundled("my-amazing-body", "My amazing body", "Discover the wonders inside you", "9 wonders", R.drawable.activity_wonder_body, 5).copy(type = "body")
        )
    ),
    HubSection(
        "colouring", "Colouring", R.drawable.activity_icon_colouring, 4, style = bundledStyle(0xFFDD5F7D, 0xFFFBE4EA),
        items = listOf(
            HubItem(
                "holy-places", "Holy places", "Colour the places Muslims love", "10 pages",
                CardArt.Remote("https://firebasestorage.googleapis.com/v0/b/alifba-app.appspot.com/o/colouring%2Fholy-places%2Fkaaba-preview.png?alt=media&art=2"),
                order = 1, type = "colouring"
            ),
            HubItem(
                "kind-hearts", "Kind hearts", "Little acts of kindness", "10 pages",
                CardArt.Remote("https://firebasestorage.googleapis.com/v0/b/alifba-app.appspot.com/o/colouring%2Fkind-hearts%2Ffeeding-birds-preview.png?alt=media&art=2"),
                order = 2, type = "colouring"
            ),
            HubItem(
                "patterns", "Patterns and prayer mats", "Calm patterns to colour", "10 pages",
                CardArt.Remote("https://firebasestorage.googleapis.com/v0/b/alifba-app.appspot.com/o/colouring%2Fpatterns%2Fprayer-mat-preview.png?alt=media&art=2"),
                order = 3, type = "colouring"
            ),
            HubItem(
                "nature", "Nature", "Hills, rivers and seas, with little masjids", "10 pages",
                CardArt.Remote("https://firebasestorage.googleapis.com/v0/b/alifba-app.appspot.com/o/colouring%2Fnature%2Fby-the-sea-preview.png?alt=media&art=2"),
                order = 4, type = "colouring"
            ),
            HubItem(
                "ramadan-eid", "Ramadan and Eid", "Crescents, lanterns and Eid joy", "10 pages",
                CardArt.Remote("https://firebasestorage.googleapis.com/v0/b/alifba-app.appspot.com/o/colouring%2Framadan-eid%2Framadan-night-preview.png?alt=media&art=2"),
                order = 5, type = "colouring"
            )
        ),
        titleLines = 2
    ),
    HubSection(
        "play", "Play: memory & matching", R.drawable.activity_icon_memory, 5, style = bundledStyle(0xFF7F63C9, 0xFFECE5F8),
        items = listOf(
            bundled("memory-masjid", "Memory: Masjid treasures", "Flip and find the pairs", "20 cards", R.drawable.activity_play_masjid, 1).copy(type = "memory"),
            bundled("ramadan", "Memory: Ramadan nights", "Crescents, lanterns and dates", "12 cards", R.drawable.activity_play_ramadan, 2),
            bundled("hajj", "Memory: Hajj journey", "Kaaba, Zamzam, tents and more", "12 cards", R.drawable.activity_play_hajj, 3),
            bundled("duas", "Match the duas", "Which dua for which moment?", "8 pairs", R.drawable.activity_play_duas, 4),
            bundled("match-prophets", "Prophets and their signs", "Match each prophet to his story", "12 pairs", R.drawable.activity_play_prophets, 5).copy(type = "match-lines"),
            bundled("order-prophets", "Prophets in order", "Who came first?", "5 rounds", R.drawable.activity_play_order, 6).copy(type = "order-timeline")
        ),
        titleLines = 2
    )
)
