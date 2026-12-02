package com.alifba.alifba.presenation.activities

import android.content.pm.ActivityInfo
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import com.alifba.alifba.presenation.SubscriptionViewModel
import com.alifba.alifba.presenation.paywall.Paywall
import com.alifba.alifba.presenation.paywall.PaywallVariant
import androidx.compose.runtime.getValue
import com.alifba.alifba.presenation.activities.safari.SafariScreen
import com.alifba.alifba.presenation.activities.safari.GardenScreen
import com.alifba.alifba.presenation.activities.kitchen.KitchenScreen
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
import com.alifba.alifba.presenation.activities.matchlines.MATCH_LINES_TYPE
import com.alifba.alifba.presenation.activities.matchlines.MatchLinesScreen
import com.alifba.alifba.presenation.activities.matchlines.MatchLinesStore
import com.alifba.alifba.presenation.activities.memory.MEMORY_TYPE
import com.alifba.alifba.presenation.activities.ordertimeline.ORDER_TIMELINE_TYPE
import com.alifba.alifba.presenation.activities.ordertimeline.OrderTimelineScreen
import com.alifba.alifba.presenation.activities.ordertimeline.OrderTimelineStore
import com.alifba.alifba.presenation.activities.memory.MemoryScreen
import com.alifba.alifba.presenation.activities.memory.MemoryStore
import androidx.compose.runtime.remember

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
    var openCollectionId by rememberSaveable { mutableStateOf<String?>(null) }
    var openSafariId by rememberSaveable { mutableStateOf<String?>(null) }
    var openGardenId by rememberSaveable { mutableStateOf<String?>(null) }
    var openKitchenId by rememberSaveable { mutableStateOf<String?>(null) }
    var openVoyageId by rememberSaveable { mutableStateOf<String?>(null) }
    var openGatesId by rememberSaveable { mutableStateOf<String?>(null) }
    var openPlaygroundId by rememberSaveable { mutableStateOf<String?>(null) }
    var openTreasureId by rememberSaveable { mutableStateOf<String?>(null) }
    var openWorkshopId by rememberSaveable { mutableStateOf<String?>(null) }
    var openSkyId by rememberSaveable { mutableStateOf<String?>(null) }
    var openBodyId by rememberSaveable { mutableStateOf<String?>(null) }
    var openMemoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var openLinesId by rememberSaveable { mutableStateOf<String?>(null) }
    var openOrderId by rememberSaveable { mutableStateOf<String?>(null) }
    var albumsOpen by rememberSaveable { mutableStateOf(false) }
    var openColouringId by rememberSaveable { mutableStateOf<String?>(null) }
    // The Bookshelf, opened from a book card: the id of the section whose books stand on it
    var openShelfSection by rememberSaveable { mutableStateOf<String?>(null) }

    // A step's link button opens another activity; a premium one shows the paywall to a child without premium
    val subscriptionViewModel: SubscriptionViewModel = hiltViewModel()
    val isPremium by subscriptionViewModel.isPremium.collectAsState()
    var linkPaywall by rememberSaveable { mutableStateOf(false) }
    // What the child tapped, opened straight after a purchase on the paywall
    var openAfterPurchase by remember { mutableStateOf<(() -> Unit)?>(null) }

    // The best stars of each memory game, for its hub card: read again whenever the hub shows (so after a game closes)
    val memoryStore = remember { MemoryStore(context) }
    var memoryStars by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    val memoryIds = (hubState as? ActivityHubState.Ready)?.sections.orEmpty().flatMap { it.items }.filter { it.type == MEMORY_TYPE }.map { it.id }
    LaunchedEffect(memoryIds, openMemoryId) {
        if (openMemoryId != null || memoryIds.isEmpty()) return@LaunchedEffect
        // The device's copy straight away, then Firestore's when signed in
        memoryStars = memoryIds.associateWith { memoryStore.local(it).bestStars }
        memoryStars = memoryStore.bestStars(memoryIds)
    }

    // The draw-the-line and put-in-order games finished, for their hub cards' tick: read again whenever the hub shows
    // (so after a game closes)
    val linesStore = remember { MatchLinesStore(context) }
    val orderStore = remember { OrderTimelineStore(context) }
    var linesDone by remember { mutableStateOf<Set<String>>(emptySet()) }
    val hubItems = (hubState as? ActivityHubState.Ready)?.sections.orEmpty().flatMap { it.items }
    val linesIds = hubItems.filter { it.type == MATCH_LINES_TYPE }.map { it.id }
    val orderIds = hubItems.filter { it.type == ORDER_TIMELINE_TYPE }.map { it.id }
    LaunchedEffect(linesIds, orderIds, openLinesId, openOrderId) {
        if (openLinesId != null || openOrderId != null || (linesIds.isEmpty() && orderIds.isEmpty())) return@LaunchedEffect
        // The device's copy straight away, then Firestore's when signed in
        linesDone = linesIds.filter { linesStore.localCompleted(it) }.toSet() + orderIds.filter { orderStore.localCompleted(it) }
        linesDone = linesStore.completed(linesIds) + orderStore.completed(orderIds)
    }

    if (linkPaywall) {
        // The paywall is a portrait screen; the hub is turned back to landscape when it closes
        DisposableEffect(Unit) {
            val activity = context as? ComponentActivity
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            onDispose { activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE }
        }
        Paywall(
            variant = PaywallVariant.Games,
            legacySource = "activity_link",
            onPurchased = {
                linkPaywall = false
                openAfterPurchase?.invoke()
                openAfterPurchase = null
            },
            onDismiss = {
                linkPaywall = false
                openAfterPurchase = null
            }
        )
        return
    }

    val journeyId = openJourneyId
    if (journeyId != null) {
        JourneyPlayerScreen(
            activityId = journeyId,
            alifbaFont = alifbaFont,
            onClose = { openJourneyId = null },
            onOpenActivity = { linked ->
                val item = (hubState as? ActivityHubState.Ready)?.sections.orEmpty().flatMap { it.items }.firstOrNull { it.id == linked }
                if (item?.premium == true && !isPremium) { openAfterPurchase = { openJourneyId = linked }; linkPaywall = true } else openJourneyId = linked
            }
        )
        return
    }

    // The collection whose chapters are showing, if any. A chapter opens the player above it;
    // closing the player comes back here, and the chapter screen reads the progress again.
    val collectionId = openCollectionId
    if (collectionId != null) {
        ActivityCollectionScreen(
            collectionId = collectionId,
            alifbaFont = alifbaFont,
            isTablet = isTablet,
            onOpenChapter = { openJourneyId = it },
            onClose = { openCollectionId = null }
        )
        return
    }

    // A safari (the Quran zoo): a panorama of things to find. It covers the hub; closing it shows the hub again.
    val safariId = openSafariId
    if (safariId != null) {
        SafariScreen(activityId = safariId, alifbaFont = alifbaFont, isTablet = isTablet, onClose = { openSafariId = null })
        return
    }

    // A garden (the Sunnah garden): beds of plants to grow. It covers the hub; closing it shows the hub again.
    val gardenId = openGardenId
    if (gardenId != null) {
        GardenScreen(activityId = gardenId, alifbaFont = alifbaFont, isTablet = isTablet, onClose = { openGardenId = null })
        return
    }

    // A kitchen (the Sunnah kitchen): a recipe book. It covers the hub; closing it shows the hub again.
    val kitchenId = openKitchenId
    if (kitchenId != null) {
        KitchenScreen(activityId = kitchenId, alifbaFont = alifbaFont, isTablet = isTablet, onClose = { openKitchenId = null })
        return
    }

    // A voyage (Wonders of water): a boat sails a long route of wonders. It covers the hub; closing it shows the hub again.
    val voyageId = openVoyageId
    if (voyageId != null) {
        com.alifba.alifba.presenation.activities.voyage.VoyageScreen(activityId = voyageId, alifbaFont = alifbaFont, isTablet = isTablet, onClose = { openVoyageId = null })
        return
    }

    // Gates of Jannah: a garden path of doors to open. It covers the hub; closing it shows the hub again.
    // A treasure room (Amazing Quran): a room of gems round the Mushaf. It covers the hub; closing it shows the hub again.
    val treasureId = openTreasureId
    if (treasureId != null) {
        com.alifba.alifba.presenation.activities.treasure.TreasureScreen(activityId = treasureId, alifbaFont = alifbaFont, isTablet = isTablet, onClose = { openTreasureId = null })
        return
    }

    // A workshop (Muslim discoverers): two rooms of benches, a discoverer beside each. It covers the hub; closing it shows the hub again.
    val workshopId = openWorkshopId
    if (workshopId != null) {
        com.alifba.alifba.presenation.activities.workshop.WorkshopScreen(activityId = workshopId, alifbaFont = alifbaFont, isTablet = isTablet, onClose = { openWorkshopId = null })
        return
    }

    // A sky (The night sky): a night panorama of wonders to find. It covers the hub; closing it shows the hub again.
    val skyId = openSkyId
    if (skyId != null) {
        com.alifba.alifba.presenation.activities.sky.SkyScreen(activityId = skyId, alifbaFont = alifbaFont, isTablet = isTablet, onClose = { openSkyId = null })
        return
    }

    // A body (My amazing body): the child's explorer in a bright room, a wonder at each part. It covers the hub; closing it shows the hub again.
    val bodyId = openBodyId
    if (bodyId != null) {
        com.alifba.alifba.presenation.activities.body.BodyScreen(activityId = bodyId, alifbaFont = alifbaFont, isTablet = isTablet, onClose = { openBodyId = null })
        return
    }

    // A playground (Signs in nature): a living landscape and a tray of tools. It covers the hub; closing it shows the hub again.
    // A memory game (the Play section): games/{id}, cards to flip and match. It covers the hub; closing it shows the hub
    // again, which reads the card's stars afresh. A premium game shows the paywall to a child without premium.
    val memoryId = openMemoryId
    if (memoryId != null) {
        MemoryScreen(
            gameId = memoryId, alifbaFont = alifbaFont, isPremium = isPremium,
            onPaywall = { openMemoryId = null; linkPaywall = true },
            onClose = { openMemoryId = null }
        )
        return
    }

    // A draw-the-line game (the Play section): games/{id}, names joined to their signs. It covers the hub; closing it
    // shows the hub again, which reads the card's tick afresh. A premium game shows the paywall to a child without premium.
    val linesId = openLinesId
    if (linesId != null) {
        MatchLinesScreen(
            gameId = linesId, alifbaFont = alifbaFont, isPremium = isPremium,
            onPaywall = { openLinesId = null; linkPaywall = true },
            onClose = { openLinesId = null }
        )
        return
    }

    // A put-in-order game (the Play section): games/{id}, cards placed along a trail. It covers the hub; closing it
    // shows the hub again, which reads the card's tick afresh. A premium game shows the paywall to a child without premium.
    val orderId = openOrderId
    if (orderId != null) {
        OrderTimelineScreen(
            gameId = orderId, alifbaFont = alifbaFont, isPremium = isPremium,
            onPaywall = { openOrderId = null; linkPaywall = true },
            onClose = { openOrderId = null }
        )
        return
    }

    val playgroundId = openPlaygroundId
    if (playgroundId != null) {
        com.alifba.alifba.presenation.activities.playground.PlaygroundScreen(activityId = playgroundId, alifbaFont = alifbaFont, isTablet = isTablet, onClose = { openPlaygroundId = null })
        return
    }

    val gatesId = openGatesId
    if (gatesId != null) {
        com.alifba.alifba.presenation.activities.gates.GatesScreen(activityId = gatesId, alifbaFont = alifbaFont, isTablet = isTablet, onClose = { openGatesId = null })
        return
    }

    // A colouring book: its pages, and the page being coloured. It covers the hub; closing it shows the hub again.
    val colouringId = openColouringId
    if (colouringId != null) {
        com.alifba.alifba.presenation.activities.colouring.ColouringBookScreen(
            bookId = colouringId, alifbaFont = alifbaFont, isTablet = isTablet, isPremium = isPremium,
            onPaywall = { linkPaywall = true }, onClose = { openColouringId = null }
        )
        return
    }

    // The Bookshelf: the books of the section whose card was tapped, on wooden shelves. It covers the hub; closing it
    // shows the hub again. A premium book shows the paywall to a child without premium.
    val shelfSection = openShelfSection
    if (shelfSection != null) {
        val shelfItems = (hubState as? ActivityHubState.Ready)?.sections.orEmpty().firstOrNull { it.id == shelfSection }?.items.orEmpty()
        com.alifba.alifba.presenation.activities.books.BookshelfScreen(
            items = shelfItems, alifbaFont = alifbaFont, isTablet = isTablet, isPremium = isPremium,
            onPaywall = { linkPaywall = true }, onClose = { openShelfSection = null }
        )
        return
    }

    // "My albums": every activity's album book on a shelf. It covers the hub; closing it shows the hub again.
    if (albumsOpen) {
        val albumItems = (hubState as? ActivityHubState.Ready)?.sections.orEmpty().flatMap { it.items }.filter { it.type in com.alifba.alifba.presenation.activities.safari.ALBUM_TYPES }
        // The colouring album stands on the shelf too, when the hub has colouring books
        val colouring = (hubState as? ActivityHubState.Ready)?.sections.orEmpty().any { sec -> sec.items.any { it.type == "colouring" } }
        val albumContext = androidx.compose.ui.platform.LocalContext.current
        com.alifba.alifba.presenation.activities.safari.AlbumsScreen(
            albumItems, alifbaFont, isTablet, onClose = { albumsOpen = false },
            extra = if (colouring) ({ com.alifba.alifba.presenation.activities.colouring.colouringExtraAlbum(albumContext, alifbaFont, isTablet) }) else null
        )
        return
    }

    BackHandler { onClose() }

    ActivitySectionsScreen(
        sections = (hubState as? ActivityHubState.Ready)?.sections.orEmpty(),
        isLoading = hubState is ActivityHubState.Loading,
        alifbaFont = alifbaFont,
        isTablet = isTablet,
        // Any premium card shows the paywall to a child without premium, and opens once they buy.
        // Colouring books aren't locked as a whole: their premium pages are, inside the book.
        // A journey card's id is its activities/{id} document.
        onItemClick = { section, item ->
            val open: () -> Unit = {
                if (item.type == COLLECTION_TYPE) openCollectionId = item.id
                else if (item.type == SAFARI_TYPE) openSafariId = item.id
                else if (item.type == GARDEN_TYPE) openGardenId = item.id
                else if (item.type == KITCHEN_TYPE) openKitchenId = item.id
                else if (item.type == VOYAGE_TYPE) openVoyageId = item.id
                else if (item.type == com.alifba.alifba.presenation.activities.gates.GATES_TYPE) openGatesId = item.id
                else if (item.type == com.alifba.alifba.presenation.activities.playground.PLAYGROUND_TYPE) openPlaygroundId = item.id
                else if (item.type == com.alifba.alifba.presenation.activities.treasure.TREASURE_TYPE) openTreasureId = item.id
                else if (item.type == com.alifba.alifba.presenation.activities.workshop.WORKSHOP_TYPE) openWorkshopId = item.id
                else if (item.type == com.alifba.alifba.presenation.activities.sky.SKY_TYPE) openSkyId = item.id
                else if (item.type == com.alifba.alifba.presenation.activities.body.BODY_TYPE) openBodyId = item.id
                else if (item.type == MEMORY_TYPE) openMemoryId = item.id
                else if (item.type == MATCH_LINES_TYPE) openLinesId = item.id
                else if (item.type == ORDER_TIMELINE_TYPE) openOrderId = item.id
                else if (item.type == COLOURING_TYPE) openColouringId = item.id
                else if (item.type == com.alifba.alifba.presenation.activities.books.BOOK_TYPE) openShelfSection = section.id
                else if (section.id == JOURNEYS_SECTION) openJourneyId = item.id
            }
            if (item.premium && !isPremium) { openAfterPurchase = open; linkPaywall = true } else open()
        },
        onClose = onClose,
        onAlbums = { albumsOpen = true },
        memoryStars = memoryStars,
        completedGames = linesDone,
        isPremium = isPremium
    )
}

private const val JOURNEYS_SECTION = "journeys"
private const val COLLECTION_TYPE = "collection"
private const val SAFARI_TYPE = "safari"
private const val GARDEN_TYPE = "garden"
private const val VOYAGE_TYPE = "voyage"
private const val KITCHEN_TYPE = "kitchen"
internal const val COLOURING_TYPE = "colouring"
