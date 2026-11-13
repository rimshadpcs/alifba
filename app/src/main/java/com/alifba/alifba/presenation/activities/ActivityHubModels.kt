package com.alifba.alifba.presenation.activities

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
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
    // Stored for the section's accents; nothing draws with it yet
    val accentColor: Color = Color(0xFF4A7FE0)
)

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
    val order: Int = 0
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
)

/** Header icon for a section's Firestore `icon` key. */
@DrawableRes
fun sectionIconRes(key: String): Int = when (key) {
    "path" -> R.drawable.activity_icon_journey
    "search" -> R.drawable.activity_icon_explore
    "book" -> R.drawable.activity_icon_bookshelf
    "cards" -> R.drawable.activity_icon_memory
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
    "explore_kitchen" -> R.drawable.activity_explore_kitchen
    "read_gates" -> R.drawable.activity_read_gates
    "read_nature" -> R.drawable.activity_read_nature
    "read_discoverers" -> R.drawable.activity_read_discoverers
    "read_months" -> R.drawable.activity_read_months
    "play_masjid" -> R.drawable.activity_play_masjid
    "play_ramadan" -> R.drawable.activity_play_ramadan
    "play_hajj" -> R.drawable.activity_play_hajj
    "play_duas" -> R.drawable.activity_play_duas
    "play_prophets" -> R.drawable.activity_play_prophets
    "play_order" -> R.drawable.activity_play_order
    else -> null
}

private fun bundled(id: String, title: String, subtitle: String, count: String, @DrawableRes art: Int, order: Int, isNew: Boolean = false, premium: Boolean = false) =
    HubItem(id, title, subtitle, count, CardArt.Bundled(art), isNew, premium, order)

/**
 * The sections and cards built into this app version. Shown when Firestore can't be reached or
 * has no cards yet. Same content, in the same order, as iOS's bundledActivityHub.
 */
val bundledActivityHub: List<HubSection> = listOf(
    HubSection(
        "journeys", "Journeys", R.drawable.activity_icon_journey, 1,
        items = listOf(
            bundled("hajj", "Hajj walk-through", "Walk the steps of Hajj", "14 stops", R.drawable.journey_hajj, 1),
            bundled("umrah", "Umrah walk-through", "The journey you can make any time", "5 stops", R.drawable.journey_umrah, 2),
            bundled("seerah", "Seerah river", "Sail through the life of the Prophet ﷺ", "14 stops", R.drawable.journey_seerah, 3, isNew = true),
            bundled("prophets", "Prophets' trail", "From Adam to Muhammad ﷺ", "25 prophets", R.drawable.journey_prophets, 4)
        )
    ),
    HubSection(
        "explore", "Explore", R.drawable.activity_icon_explore, 2,
        items = listOf(
            bundled("zoo", "Quran zoo", "Meet the animals named in the Quran", "19 animals", R.drawable.activity_explore_zoo, 1),
            bundled("garden", "Quran garden", "Plants and fruits from the Quran", "9 plants", R.drawable.activity_explore_garden, 2),
            bundled("kitchen", "Sunnah kitchen", "Make an iftar plate the Sunnah way", "8 foods", R.drawable.activity_explore_kitchen, 3)
        )
    ),
    HubSection(
        "bookshelf", "Bookshelf", R.drawable.activity_icon_bookshelf, 3,
        items = listOf(
            bundled("gates", "Gates of Jannah", "Open the 8 doors", "8 doors", R.drawable.activity_read_gates, 1, premium = true),
            bundled("nature", "Signs in nature", "Sky, rain, mountains and seas in the Quran", "8 pages", R.drawable.activity_read_nature, 2),
            bundled("discoverers", "Muslim discoverers", "Ibn al-Haytham, Al-Jazari, Fatima al-Fihri", "6 heroes", R.drawable.activity_read_discoverers, 3),
            bundled("months", "The 12 Islamic months", "From Muharram to Dhul Hijjah", "12 months", R.drawable.activity_read_months, 4)
        ),
        titleLines = 2
    ),
    HubSection(
        "play", "Play: memory & matching", R.drawable.activity_icon_memory, 4,
        items = listOf(
            bundled("masjid", "Memory: Masjid treasures", "Flip and find the pairs", "10 cards", R.drawable.activity_play_masjid, 1),
            bundled("ramadan", "Memory: Ramadan nights", "Crescents, lanterns and dates", "12 cards", R.drawable.activity_play_ramadan, 2, isNew = true),
            bundled("hajj", "Memory: Hajj journey", "Kaaba, Zamzam, tents and more", "12 cards", R.drawable.activity_play_hajj, 3),
            bundled("duas", "Match the duas", "Which dua for which moment?", "8 pairs", R.drawable.activity_play_duas, 4),
            bundled("prophets", "Prophets and their signs", "Match each prophet to his story", "8 pairs", R.drawable.activity_play_prophets, 5),
            bundled("order", "Put it in order", "Wudu and salah, step by step", "2 sets", R.drawable.activity_play_order, 6)
        ),
        titleLines = 2
    )
)
