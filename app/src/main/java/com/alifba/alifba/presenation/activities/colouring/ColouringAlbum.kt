package com.alifba.alifba.presenation.activities.colouring

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.safari.AlbumBookData
import com.alifba.alifba.presenation.activities.safari.AlbumBookView
import com.alifba.alifba.presenation.activities.safari.AlbumGroup
import com.alifba.alifba.presenation.activities.safari.AlbumItem
import com.alifba.alifba.presenation.activities.safari.CardTheme
import com.alifba.alifba.presenation.activities.safari.ExtraAlbum
import com.alifba.alifba.presenation.activities.safari.SafariConfirm
import com.alifba.alifba.presenation.activities.safari.cardButtonInk
import com.alifba.alifba.presenation.activities.safari.safariGold
import com.alifba.alifba.ui_components.dialogs.ParentGate
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date

// The colouring album: "Add to album" on a page keeps a copy of the picture as it is then, so the child can start the
// page again and still have the one they made. The copies are a book on the "My albums" shelf, and from the colouring
// books' own "My album" button. Only the colours are kept (a few hundred bytes), and each picture is drawn again from
// its page. A grown-up can save a picture to the phone's photos, behind the parent gate. iOS: ColouringAlbum.swift.

/** A picture in the album: which page, its colours then, when it was added, and the message written on its polaroid */
data class ColouringAlbumEntry(val id: String, val bookId: String, val pageId: String, val fills: Map<String, String>, val addedAt: Long, val caption: String = "")

/** The longest message a polaroid takes */
const val CAPTION_MAX = 60

/** The most pictures the album keeps */
const val ALBUM_MAX = 60

internal object ColouringAlbumCopy {
    const val TITLE = "My colouring"
    const val MY_ALBUM = "My album"
    const val ADD = "Add to album"
    const val ADDED = "Added to your album!"
    const val ALREADY = "This picture is already in your album."
    const val FULL = "Your album is full. Take some pictures out to add more."
    const val EMPTY = "Colour a page and tap \"Add to album\" to keep it here!"
    const val SAVE = "Save to Photos"
    const val SAVED = "Saved to Photos"
    const val NOT_SAVED = "The picture couldn't be saved."
    const val NO_PERMISSION = "Allow Alifba to save photos in the phone's settings."
    const val REMOVE = "Take out"
    const val REMOVE_TITLE = "Take this picture out?"
    const val REMOVE_BODY = "It leaves your album. The page itself stays as it is."
    const val KEEP = "Keep it"
    const val WRITE = "Tap to write a message"
    fun count(n: Int) = if (n == 1) "1 picture" else "$n pictures"
}

/**
 * The album, on the device straight away and in users/{uid}/colouring_album/{id} when signed in. A picture taken out
 * while offline is remembered, so it doesn't come back from the account; one added offline goes up next time.
 */
class ColouringAlbumStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("colouring_album", Context.MODE_PRIVATE)
    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid
    private fun key(what: String) = "${uid ?: "signed_out"}/$what"
    private fun remote(id: String) = uid?.let { FirebaseFirestore.getInstance().document("users/$it/colouring_album/$id") }

    /** What's on this device, oldest first */
    fun local(): List<ColouringAlbumEntry> = try {
        val a = JSONArray(prefs.getString(key("entries"), "[]"))
        (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            val f = o.getJSONObject("fills")
            ColouringAlbumEntry(o.getString("id"), o.getString("bookId"), o.getString("pageId"), f.keys().asSequence().associateWith { f.getString(it) }, o.getLong("addedAt"), o.optString("caption"))
        }
    } catch (e: Exception) {
        emptyList()
    }

    private fun removed(): Set<String> = prefs.getStringSet(key("removed"), emptySet()).orEmpty()

    private fun saveLocal(entries: List<ColouringAlbumEntry>, removed: Set<String> = removed()) {
        val a = JSONArray()
        entries.sortedBy { it.addedAt }.forEach { e ->
            a.put(JSONObject().put("id", e.id).put("bookId", e.bookId).put("pageId", e.pageId).put("fills", JSONObject(e.fills)).put("addedAt", e.addedAt).put("caption", e.caption))
        }
        prefs.edit().putString(key("entries"), a.toString()).putStringSet(key("removed"), removed).apply()
    }

    /** The album, with the account's pictures brought in and this device's changes sent up */
    suspend fun load(): List<ColouringAlbumEntry> {
        val here = local()
        val gone = removed()
        val id = uid ?: return here
        return try {
            val docs = FirebaseFirestore.getInstance().collection("users/$id/colouring_album").get().await().documents
            val there = docs.mapNotNull { d ->
                val fills = (d.get("fills") as? Map<*, *>).orEmpty().entries.mapNotNull { (k, v) -> (k as? String)?.let { key -> (v as? String)?.let { key to it } } }.toMap()
                val bookId = d.getString("bookId") ?: return@mapNotNull null
                val pageId = d.getString("pageId") ?: return@mapNotNull null
                ColouringAlbumEntry(d.id, bookId, pageId, fills, d.getTimestamp("addedAt")?.toDate()?.time ?: 0L, d.getString("caption").orEmpty())
            }
            // Taken out here while offline: take them out there too
            there.filter { it.id in gone }.forEach { runCatching { remote(it.id)?.delete()?.await() } }
            // Added here while offline: send them up
            val thereIds = there.map { it.id }.toSet()
            here.filter { it.id !in thereIds }.forEach { saveRemote(it) }
            val all = (there.filter { it.id !in gone } + here.filter { it.id !in thereIds }).sortedBy { it.addedAt }
            saveLocal(all, emptySet())
            all
        } catch (e: Exception) {
            Log.w("Colouring", "Couldn't load the album", e)
            here
        }
    }

    /** Keeps a picture on the device; [saveRemote] sends it to the account */
    fun addLocal(entry: ColouringAlbumEntry) = saveLocal(local() + entry)

    suspend fun saveRemote(entry: ColouringAlbumEntry) {
        try {
            remote(entry.id)?.set(mapOf("bookId" to entry.bookId, "pageId" to entry.pageId, "fills" to entry.fills, "addedAt" to Timestamp(Date(entry.addedAt)), "caption" to entry.caption))?.await()
        } catch (e: Exception) {
            Log.w("Colouring", "Couldn't save ${entry.id} to the album", e)
        }
    }

    /** Writes the message on a picture's polaroid, on the device and in the account */
    suspend fun setCaption(id: String, caption: String) {
        saveLocal(local().map { if (it.id == id) it.copy(caption = caption) else it })
        try {
            remote(id)?.set(mapOf("caption" to caption), com.google.firebase.firestore.SetOptions.merge())?.await()
        } catch (e: Exception) {
            Log.w("Colouring", "Couldn't save the message on $id", e)
        }
    }

    suspend fun remove(id: String) {
        saveLocal(local().filter { it.id != id }, removed() + id)
        try {
            remote(id)?.delete()?.await()
            saveLocal(local(), removed() - id)
        } catch (e: Exception) {
            Log.w("Colouring", "Couldn't take $id out of the album", e)
        }
    }
}

// ---- drawing a picture, and saving it to the phone ----

/**
 * The picture as an image [width] pixels wide, on its paper. With a message, it is a polaroid: a white frame, the
 * picture, and the message written in the wide strip under it, ready to send as a greeting.
 */
internal fun renderColouring(context: Context, page: ColouringPage, fills: Map<String, String>, caption: String = "", width: Int = 3200): Bitmap {
    val height = (width * PAGE_H / PAGE_W).toInt()
    val image = ImageBitmap(width, height)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, androidx.compose.ui.graphics.Canvas(image), Size(width.toFloat(), height.toFloat())) {
        drawRect(PAPER)
        drawPage(page, fills, null, 1f, 1f)
    }
    val picture = image.asAndroidBitmap()
    if (caption.isBlank()) return picture
    val border = width / 26
    val strip = width / 6
    val out = Bitmap.createBitmap(width + border * 2, height + border + strip, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(out)
    canvas.drawColor(android.graphics.Color.WHITE)
    canvas.drawBitmap(picture, border.toFloat(), border.toFloat(), null)
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(0x1F, 0x2A, 0x44)
        textAlign = android.graphics.Paint.Align.CENTER
        typeface = androidx.core.content.res.ResourcesCompat.getFont(context, com.alifba.alifba.R.font.vag_round_boldd)
        textSize = strip * 0.42f
    }
    // As big as fits the strip's width
    while (paint.measureText(caption) > width * 0.92f && paint.textSize > strip * 0.18f) paint.textSize *= 0.92f
    val y = height + border + strip / 2f - (paint.descent() + paint.ascent()) / 2f
    canvas.drawText(caption, out.width / 2f, y, paint)
    return out
}

/** Saves the picture into Pictures/Alifba; true when it worked */
internal suspend fun saveToPhotos(context: Context, bitmap: Bitmap, name: String): Boolean = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "$name.png")
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Alifba")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        } else {
            @Suppress("DEPRECATION")
            val dir = java.io.File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Alifba").apply { mkdirs() }
            @Suppress("DEPRECATION")
            put(MediaStore.Images.Media.DATA, java.io.File(dir, "$name.png").absolutePath)
        }
    }
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@withContext false
    try {
        resolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } ?: error("no stream")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
        true
    } catch (e: Exception) {
        Log.w("Colouring", "Couldn't save the picture", e)
        resolver.delete(uri, null, null)
        false
    }
}

// ---- the album book ----

/** The album and what it needs to draw it: every picture's page, read */
internal class ColouringAlbum(val entries: List<ColouringAlbumEntry>, val books: List<ColouringBook>, val pages: Map<String, ColouringPage>) {
    private val byId = entries.associateBy { it.id }
    fun entry(id: String) = byId[id]
    fun pageTitle(e: ColouringAlbumEntry) = books.firstOrNull { it.id == e.bookId }?.pages?.firstOrNull { it.id == e.pageId }?.title.orEmpty()

    /** The book: a group for each colouring book, its pictures oldest first */
    fun book(): AlbumBookData {
        val shown = entries.filter { pages[it.pageId] != null }
        val groups = shown.groupBy { it.bookId }.map { (bookId, list) ->
            AlbumGroup(books.firstOrNull { it.id == bookId }?.title.orEmpty(), list.map { AlbumItem(it.id, it.caption.ifBlank { pageTitle(it) }, "", true) })
        }
        return AlbumBookData(
            id = "colouring-album", title = ColouringAlbumCopy.TITLE, theme = CardTheme.COLOURING, groups = groups,
            count = ColouringAlbumCopy.count(shown.size), perRow = 2, aspect = PAGE_W / PAGE_H,
            endText = if (shown.isEmpty()) ColouringAlbumCopy.EMPTY else "",
            picture = { item, modifier ->
                val e = byId[item.id]
                val page = e?.let { pages[it.pageId] }
                if (e != null && page != null) PageDrawing(page, e.fills, modifier.background(PAPER), lineBoost = 1.6f)
            }
        )
    }

    companion object {
        suspend fun load(context: Context): ColouringAlbum = coroutineScope {
            val entries = ColouringAlbumStore(context).load()
            val books = entries.map { it.bookId }.distinct().map { async { ColouringBook.load(it) } }.awaitAll().filterNotNull()
            val cache = ColouringCache(context)
            val pages = books.map { async { cache.pages(it) } }.awaitAll().fold(emptyMap<String, ColouringPage>()) { a, b -> a + b }
            ColouringAlbum(entries, books, pages)
        }
    }
}

/** The colouring album on the "My albums" shelf */
internal suspend fun colouringExtraAlbum(context: Context, alifbaFont: FontFamily, isTablet: Boolean): ExtraAlbum {
    val album = ColouringAlbum.load(context)
    return ExtraAlbum(album.book()) { onClose -> ColouringAlbumScreen(alifbaFont, isTablet, onClose, start = album) }
}

/**
 * The colouring album, open. Tapping a picture shows it big, with "Save to Photos" (behind the parent gate) and
 * "Take out". [start] is an album already loaded, to open at once.
 */
@Composable
internal fun ColouringAlbumScreen(alifbaFont: FontFamily, isTablet: Boolean, onClose: () -> Unit, start: ColouringAlbum? = null) {
    val context = LocalContext.current
    var album by remember { mutableStateOf(start) }
    var viewing by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { if (album == null) album = ColouringAlbum.load(context) }
    val a = album
    if (a == null) {
        Box(Modifier.fillMaxSize().background(Color(0x8C1F2A44)), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color.White) }
        BackHandler { onClose() }
        return
    }
    val book = remember(a) { a.book() }
    AlbumBookView(book, alifbaFont, isTablet, onOpen = { id -> viewing = id }, onClose = onClose)
    val entry = viewing?.let { a.entry(it) }
    val page = entry?.let { a.pages[it.pageId] }
    if (entry != null && page != null) {
        BackHandler { viewing = null }
        PictureView(entry, page, a.pageTitle(entry), alifbaFont, onClose = { viewing = null }, onRemoved = {
            viewing = null
            album = ColouringAlbum(a.entries.filter { it.id != entry.id }, a.books, a.pages)
        }, onCaption = { text ->
            album = ColouringAlbum(a.entries.map { if (it.id == entry.id) it.copy(caption = text) else it }, a.books, a.pages)
        })
    } else BackHandler { onClose() }
}

/**
 * One picture, big, on a polaroid: "Save to Photos" (gold; a grown-up passes the parent gate first, and on an older
 * phone allows saving), "Take out" (asks first), and the X.
 */
@Composable
private fun PictureView(
    entry: ColouringAlbumEntry, page: ColouringPage, title: String, alifbaFont: FontFamily, onClose: () -> Unit, onRemoved: () -> Unit,
    onCaption: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val shown = remember { Animatable(0f) }
    var gate by remember { mutableStateOf(false) }
    var askRemove by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    /** The message on the polaroid, typed by the child or a grown-up; kept a moment after the last change */
    var caption by remember(entry.id) { mutableStateOf(entry.caption) }
    LaunchedEffect(caption) {
        if (caption == entry.caption) return@LaunchedEffect
        delay(600)
        ColouringAlbumStore(context).setCaption(entry.id, caption.trim())
        onCaption(caption.trim())
    }
    LaunchedEffect(Unit) { shown.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 380f)) }
    LaunchedEffect(message) { if (message != null) { delay(2600); message = null } }

    fun save() {
        saving = true
        scope.launch {
            val ok = saveToPhotos(context, withContext(Dispatchers.Default) { renderColouring(context, page, entry.fills, caption.trim()) }, "alifba-${entry.pageId}-${entry.addedAt}")
            saving = false
            message = if (ok) ColouringAlbumCopy.SAVED else ColouringAlbumCopy.NOT_SAVED
            if (ok) JourneySounds.play(JourneyEffect.Sparkle)
            ColouringAnalytics.capture(if (ok) "colouring_album_saved" else "colouring_album_save_failed", mapOf("page_id" to entry.pageId))
        }
    }
    // Android 9 and older ask before an app can save into the photos
    val needsPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) save() else message = ColouringAlbumCopy.NO_PERMISSION
    }
    fun afterGate() {
        if (needsPermission && ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            permission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else save()
    }

    Box(
        Modifier.fillMaxSize().background(activityInk.copy(alpha = 0.7f * shown.value.coerceIn(0f, 1f)))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp), contentAlignment = Alignment.Center) {
            // The polaroid as big as fits with the buttons under it
            val picW = minOf(maxWidth - 40.dp, (maxHeight - 140.dp) * (PAGE_W / PAGE_H), 760.dp)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    val k = shown.value
                    scaleX = 0.4f + 0.6f * k
                    scaleY = 0.4f + 0.6f * k
                    alpha = k.coerceIn(0f, 1f)
                }.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            ) {
                Box {
                    Column(
                        Modifier.rotate(-1.5f).shadow(10.dp, RoundedCornerShape(4.dp)).background(Color.White, RoundedCornerShape(4.dp)).padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PageDrawing(page, entry.fills, Modifier.width(picW).aspectRatio(PAGE_W / PAGE_H).background(PAPER), lineBoost = 1.2f)
                        // The message, written straight onto the polaroid's strip
                        androidx.compose.foundation.text.BasicTextField(
                            value = caption, onValueChange = { caption = it.replace("\n", " ").take(CAPTION_MAX) }, singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = activityInk, textAlign = TextAlign.Center),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Done),
                            modifier = Modifier.width(picW).padding(top = 8.dp, bottom = 2.dp),
                            decorationBox = { field ->
                                Box(contentAlignment = Alignment.Center) {
                                    if (caption.isEmpty()) Text(ColouringAlbumCopy.WRITE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFFBDB5A6), textAlign = TextAlign.Center)
                                    field()
                                }
                            }
                        )
                        Text(title, fontFamily = alifbaFont, fontSize = 12.sp, color = activityInk.copy(alpha = 0.5f), maxLines = 1)
                    }
                    // The X, on the polaroid's corner
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(top = 0.dp).size(40.dp).shadow(4.dp, CircleShape).clip(CircleShape).background(activityInk)
                            .clickable(onClickLabel = "Close") { JourneySounds.play(JourneyEffect.Click); onClose() },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(22.dp)) }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        Modifier.heightIn(min = 48.dp).clip(CircleShape).background(Color.White).border(2.dp, CardTheme.COLOURING.ring, CircleShape)
                            .clickable { JourneySounds.play(JourneyEffect.Click); askRemove = true }.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = CardTheme.COLOURING.ink, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(ColouringAlbumCopy.REMOVE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CardTheme.COLOURING.ink, maxLines = 1)
                    }
                    Row(
                        Modifier.heightIn(min = 48.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(safariGold)
                            .clickable(enabled = !saving) { JourneySounds.play(JourneyEffect.Click); gate = true }.padding(horizontal = 22.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (saving) CircularProgressIndicator(color = cardButtonInk, strokeWidth = 2.5.dp, modifier = Modifier.size(20.dp))
                        else Icon(Icons.Rounded.Download, contentDescription = null, tint = cardButtonInk, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(ColouringAlbumCopy.SAVE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = cardButtonInk, maxLines = 1)
                    }
                }
            }
            message?.let {
                Text(
                    it, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = activityInk, textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 420.dp).shadow(4.dp, RoundedCornerShape(18.dp))
                        .background(Color.White, RoundedCornerShape(18.dp)).padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }
    }
    if (askRemove) SafariConfirm(
        alifbaFont, onKeep = { askRemove = false }, body = ColouringAlbumCopy.REMOVE_BODY, icon = Icons.Rounded.Delete, theme = CardTheme.COLOURING,
        keep = ColouringAlbumCopy.KEEP, title = ColouringAlbumCopy.REMOVE_TITLE, go = ColouringAlbumCopy.REMOVE
    ) {
        askRemove = false
        scope.launch {
            ColouringAlbumStore(context).remove(entry.id)
            ColouringAnalytics.capture("colouring_album_removed", mapOf("page_id" to entry.pageId))
            onRemoved()
        }
    }
    if (gate) {
        // The gate is a portrait screen, like the paywall; the album turns back to landscape when it goes
        val activity = context as? androidx.activity.ComponentActivity
        androidx.compose.runtime.DisposableEffect(Unit) {
            activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            onDispose { activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE }
        }
        BackHandler { gate = false }
        ParentGate(onVerified = { gate = false; afterGate() }, onDismiss = { gate = false })
    }
}
