package com.alifba.alifba.presenation.activities.colouring

import android.content.Context
import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.Region
import android.util.Log
import android.util.Xml
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import androidx.core.graphics.PathParser
import com.alifba.alifba.presenation.activities.safari.storageFileUrl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.posthog.PostHog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.StringReader
import java.net.URL

// Colouring: books of pictures to colour in by tapping. A book is colouring_books/{bookId} in Firestore; each page is
// an SVG in Storage, made to docs/colouring-page-format.md: <g id="fills"> holds the areas to colour (white at
// first, or locked in a fixed colour), <g id="lines"> the outlines over them. iOS: ColouringModels.swift.

/** The page's own size, in its units */
const val PAGE_W = 1600f
const val PAGE_H = 900f

/** A page as listed in its book */
data class ColouringPageInfo(
    val id: String,
    val title: String,
    val caption: String,
    val premium: Boolean,
    val order: Int,
    /** Storage paths of its SVG and its finished preview */
    val svg: String,
    val preview: String,
    /** How many of its areas can be coloured */
    val regions: Int
)

data class ColouringBook(
    val id: String,
    val title: String,
    val subtitle: String,
    /** Goes up whenever the book or a page changes: the SVGs are cached under it */
    val version: Int,
    val cover: String,
    val pages: List<ColouringPageInfo>
) {
    companion object {
        fun fromFirestore(id: String, data: Map<String, Any?>): ColouringBook? {
            val pages = (data["pages"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val pid = m["id"] as? String ?: return@mapNotNull null
                val svg = m["svg"] as? String ?: return@mapNotNull null
                ColouringPageInfo(
                    pid, m["title"] as? String ?: "", m["caption"] as? String ?: "", m["premium"] == true,
                    (m["order"] as? Number)?.toInt() ?: 0, svg, m["preview"] as? String ?: "", (m["regions"] as? Number)?.toInt() ?: 0
                )
            }.sortedBy { it.order }
            if (pages.isEmpty()) return null
            return ColouringBook(
                id, data["title"] as? String ?: "", data["subtitle"] as? String ?: "",
                (data["version"] as? Number)?.toInt() ?: 1, data["cover"] as? String ?: "", pages
            )
        }

        suspend fun load(id: String): ColouringBook? = try {
            FirebaseFirestore.getInstance().collection("colouring_books").document(id).get().await().data?.let { fromFirestore(id, it) }
        } catch (e: Exception) {
            Log.w("Colouring", "Couldn't load the book $id", e)
            null
        }
    }
}

// ---- the palette ----

/** A swatch: its id (kept in a child's fills), its colour, and whether it's a pastel or a bright */
data class Swatch(val id: String, val colour: Color)

/** The solid colours, in the palette's order: pastels, skin, brights, then more colours. The seed script checks pages against the same list. */
val SOLID_SWATCHES = listOf(
    Swatch("baby-blue", Color(0xFFBFDDF2)), Swatch("blush-pink", Color(0xFFF6C6CF)), Swatch("lavender", Color(0xFFD7C8EE)),
    Swatch("butter-yellow", Color(0xFFF8E3A0)), Swatch("mint", Color(0xFFC9EBD8)), Swatch("peach", Color(0xFFF8D1B0)),
    Swatch("soft-green", Color(0xFFB8DDA0)), Swatch("warm-cream", Color(0xFFFBF3E3)),
    // Skin, light to deep, so every child can colour someone who looks like them
    Swatch("skin-1", Color(0xFFF9DCC4)), Swatch("skin-2", Color(0xFFF1C29B)), Swatch("skin-3", Color(0xFFD9A06F)),
    Swatch("skin-4", Color(0xFFB5784A)), Swatch("skin-5", Color(0xFF8A5634)), Swatch("skin-6", Color(0xFF5E3A24)),
    Swatch("sky-blue", Color(0xFF5BA8E0)), Swatch("rose", Color(0xFFE87A90)), Swatch("purple", Color(0xFF9B7FD1)),
    Swatch("sunflower", Color(0xFFF2C744)), Swatch("leaf-green", Color(0xFF6FB45A)), Swatch("orange", Color(0xFFF29A55)),
    Swatch("brown", Color(0xFFA6714B)), Swatch("grey", Color(0xFF9A958C)), Swatch("black", Color(0xFF2B2B33)), Swatch("white", Color(0xFFFFFFFF)),
    // More colours, after the pastels and the brights
    Swatch("coral", Color(0xFFF28C7A)), Swatch("red", Color(0xFFE05555)), Swatch("bubblegum", Color(0xFFF29CC0)),
    Swatch("berry", Color(0xFFC2508F)), Swatch("turquoise", Color(0xFF7FD3D0)), Swatch("teal", Color(0xFF3FAFA6)),
    Swatch("navy", Color(0xFF3A5BA0)), Swatch("indigo", Color(0xFF6C63C9)), Swatch("forest-green", Color(0xFF3E8E4F)),
    Swatch("lime", Color(0xFFB5CC52)), Swatch("mustard", Color(0xFFE0A82E)), Swatch("sand", Color(0xFFE3C9A0)),
    Swatch("light-grey", Color(0xFFD3D0CA)), Swatch("chocolate", Color(0xFF6E4A33)),
    // Shades added for the colour families, so each family runs light to dark
    Swatch("plum", Color(0xFF8E3B6E)), Swatch("light-coral", Color(0xFFF9C0B4)), Swatch("dark-red", Color(0xFFB53B3B)),
    Swatch("apricot", Color(0xFFF5B47E)), Swatch("pumpkin", Color(0xFFE07B2E)), Swatch("rust", Color(0xFFB85A26)),
    Swatch("ochre", Color(0xFFC08A22)), Swatch("pale-aqua", Color(0xFFC8EEEC)), Swatch("deep-teal", Color(0xFF2A7F78)),
    Swatch("cornflower", Color(0xFF8CC0EA)), Swatch("blue", Color(0xFF3E7FCC)), Swatch("lilac", Color(0xFFBBA5E3)),
    Swatch("deep-purple", Color(0xFF5A3F96)), Swatch("tan", Color(0xFFC99B6B)), Swatch("dark-grey", Color(0xFF5F5B55))
)
private val swatchById = SOLID_SWATCHES.associateBy { it.id }
fun swatch(id: String?): Swatch? = id?.let { swatchById[it] }

/** A colour family: its shades, light to dark, and the shade it starts on */
class SwatchFamily(val id: String, shadeIds: List<String>, start: String) {
    val shades: List<Swatch> = shadeIds.mapNotNull { swatchById[it] }
    val start: Swatch = swatchById[start] ?: shades.first()
}

/**
 * The palette as children see it: one column of families, and the chosen family's shades beside it. Every solid
 * swatch is in exactly one family.
 */
val SWATCH_FAMILIES = listOf(
    SwatchFamily("red", listOf("light-coral", "coral", "red", "dark-red"), start = "red"),
    SwatchFamily("pink", listOf("blush-pink", "bubblegum", "rose", "berry", "plum"), start = "rose"),
    SwatchFamily("orange", listOf("peach", "apricot", "orange", "pumpkin", "rust"), start = "orange"),
    SwatchFamily("yellow", listOf("butter-yellow", "sunflower", "mustard", "ochre"), start = "sunflower"),
    SwatchFamily("green", listOf("mint", "soft-green", "lime", "leaf-green", "forest-green"), start = "leaf-green"),
    SwatchFamily("teal", listOf("pale-aqua", "turquoise", "teal", "deep-teal"), start = "turquoise"),
    SwatchFamily("blue", listOf("baby-blue", "cornflower", "sky-blue", "blue", "navy"), start = "sky-blue"),
    SwatchFamily("purple", listOf("lavender", "lilac", "purple", "indigo", "deep-purple"), start = "purple"),
    SwatchFamily("brown", listOf("warm-cream", "sand", "tan", "brown", "chocolate"), start = "brown"),
    SwatchFamily("skin", listOf("skin-1", "skin-2", "skin-3", "skin-4", "skin-5", "skin-6"), start = "skin-2"),
    SwatchFamily("grey", listOf("white", "light-grey", "grey", "dark-grey", "black"), start = "black"),
)

/** The family a swatch belongs to */
fun swatchFamily(swatchId: String?): SwatchFamily? = swatchId?.let { id -> SWATCH_FAMILIES.firstOrNull { f -> f.shades.any { it.id == id } } }

// ---- a page, read from its SVG ----

/** An area of the page: its outline as a path, its reference colour (or its fixed colour if locked), its note */
class ColouringRegion(
    val id: String,
    val path: android.graphics.Path,
    /** The swatch whose colour is its reference colour, for colour by number */
    val reference: Swatch?,
    val lockedColour: Color?,
    val note: String
) {
    val drawPath = path.asComposePath()
    val bounds = RectF().also { path.computeBounds(it, true) }
    /** For finding which area a tap lands in */
    private val hit = Region().also { it.setPath(path, Region(0, 0, PAGE_W.toInt(), PAGE_H.toInt())) }
    val locked: Boolean get() = lockedColour != null
    fun contains(x: Float, y: Float) = hit.contains(x.toInt(), y.toInt())
}

class ColouringLine(val path: androidx.compose.ui.graphics.Path, val width: Float)

class ColouringPage(val regions: List<ColouringRegion>, val lines: List<ColouringLine>) {
    /** The topmost area under a point (page units), or null */
    fun regionAt(x: Float, y: Float): ColouringRegion? = regions.lastOrNull { it.contains(x, y) }
    val colourable: List<ColouringRegion> get() = regions.filter { !it.locked }

    companion object {
        /** Reads a page made to the page format; null if it can't be read */
        fun parse(svg: String): ColouringPage? = try {
            readPage(svg)
        } catch (e: Exception) {
            Log.w("Colouring", "Couldn't read a page", e)
            null
        }
    }
}

private fun readPage(svg: String): ColouringPage {
    val parser = Xml.newPullParser().apply { setInput(StringReader(svg)) }
    val regions = mutableListOf<ColouringRegion>()
    val lines = mutableListOf<ColouringLine>()
    // Which group we're in, and the outline width set on the groups above
    val groups = ArrayDeque<Pair<String, Float?>>()
    while (parser.next() != XmlPullParser.END_DOCUMENT) {
        when (parser.eventType) {
            XmlPullParser.START_TAG -> {
                val attrs = (0 until parser.attributeCount).associate { parser.getAttributeName(it) to parser.getAttributeValue(it) }
                if (parser.name == "g") {
                    groups.addLast((attrs["id"] ?: groups.lastOrNull()?.first.orEmpty()) to (attrs["stroke-width"]?.toFloatOrNull() ?: groups.lastOrNull()?.second))
                    continue
                }
                val shape = shapePath(parser.name, attrs) ?: continue
                when (groups.lastOrNull()?.first) {
                    "fills" -> {
                        val id = attrs["id"] ?: continue
                        val locked = attrs["data-locked"] == "true"
                        regions += ColouringRegion(
                            id, shape,
                            reference = SOLID_SWATCHES.firstOrNull { colourOf(attrs["data-colour"]) == it.colour },
                            lockedColour = if (locked) colourOf(attrs["fill"]) ?: Color(0xFF1F1F24) else null,
                            note = attrs["data-note"].orEmpty()
                        )
                    }
                    "lines" -> lines += ColouringLine(shape.asComposePath(), attrs["stroke-width"]?.toFloatOrNull() ?: groups.lastOrNull()?.second ?: 5.5f)
                }
            }
            XmlPullParser.END_TAG -> if (parser.name == "g") groups.removeLastOrNull()
        }
    }
    return ColouringPage(regions, lines)
}

private fun colourOf(hex: String?): Color? {
    if (hex == null || !Regex("^#[0-9a-fA-F]{6}$").matches(hex)) return null
    return Color(0xFF000000 or hex.substring(1).toLong(16))
}

/** A shape element as a path: path, circle, ellipse, rect or polygon */
private fun shapePath(tag: String, a: Map<String, String>): android.graphics.Path? {
    fun f(k: String) = a[k]?.toFloatOrNull() ?: 0f
    val p = when (tag) {
        "path" -> PathParser.createPathFromPathData(a["d"] ?: return null)
        "circle" -> android.graphics.Path().apply { addCircle(f("cx"), f("cy"), f("r"), android.graphics.Path.Direction.CW) }
        "ellipse" -> android.graphics.Path().apply { addOval(RectF(f("cx") - f("rx"), f("cy") - f("ry"), f("cx") + f("rx"), f("cy") + f("ry")), android.graphics.Path.Direction.CW) }
        "rect" -> android.graphics.Path().apply {
            val r = RectF(f("x"), f("y"), f("x") + f("width"), f("y") + f("height"))
            val rx = a["rx"]?.toFloatOrNull() ?: a["ry"]?.toFloatOrNull() ?: 0f
            if (rx > 0f) addRoundRect(r, rx, a["ry"]?.toFloatOrNull() ?: rx, android.graphics.Path.Direction.CW) else addRect(r, android.graphics.Path.Direction.CW)
        }
        "polygon", "polyline" -> android.graphics.Path().apply {
            val n = (a["points"] ?: return null).split(Regex("[\\s,]+")).filter { it.isNotBlank() }.mapNotNull { it.toFloatOrNull() }
            if (n.size >= 4) {
                moveTo(n[0], n[1])
                for (i in 2 until n.size - 1 step 2) lineTo(n[i], n[i + 1])
                if (tag == "polygon") close()
            }
        }
        else -> return null
    }
    if (a["fill-rule"] == "evenodd") p.fillType = android.graphics.Path.FillType.EVEN_ODD
    a["transform"]?.let { t -> parseTransform(t)?.let { p.transform(it) } }
    return p
}

/** translate, scale and rotate, which is all a page could reasonably carry */
private fun parseTransform(t: String): Matrix? {
    val m = Matrix()
    Regex("(translate|scale|rotate)\\(([^)]*)\\)").findAll(t).forEach { match ->
        val n = match.groupValues[2].split(Regex("[\\s,]+")).mapNotNull { it.toFloatOrNull() }
        when (match.groupValues[1]) {
            "translate" -> m.preTranslate(n.getOrElse(0) { 0f }, n.getOrElse(1) { 0f })
            "scale" -> m.preScale(n.getOrElse(0) { 1f }, n.getOrElse(1) { n.getOrElse(0) { 1f } })
            "rotate" -> m.preRotate(n.getOrElse(0) { 0f }, n.getOrElse(1) { 0f }, n.getOrElse(2) { 0f })
        }
    }
    return m
}

// ---- downloading and keeping the pages ----

/**
 * Keeps a book's SVGs on the device, under its version, so it opens offline once it has been opened online.
 * Older versions are cleared away.
 */
class ColouringCache(context: Context) {
    private val root = File(context.applicationContext.filesDir, "colouring")

    /** The book's pages, read; any that can't be had are left out */
    suspend fun pages(book: ColouringBook): Map<String, ColouringPage> = withContext(Dispatchers.IO) {
        val dir = File(root, "${book.id}/v${book.version}")
        File(root, book.id).listFiles { f -> f.isDirectory && f != dir }?.forEach { it.deleteRecursively() }
        dir.mkdirs()
        book.pages.mapNotNull { info ->
            val file = File(dir, "${info.id}.svg")
            if (!(file.isFile && file.length() > 0)) {
                try {
                    val part = File(dir, "${info.id}.part")
                    URL(storageFileUrl(info.svg)).openStream().use { input -> part.outputStream().use { input.copyTo(it) } }
                    part.renameTo(file)
                } catch (e: Exception) {
                    Log.w("Colouring", "Couldn't download ${info.svg}", e)
                }
            }
            if (!file.isFile) null else ColouringPage.parse(file.readText())?.let { info.id to it }
        }.toMap()
    }
}

// ---- what the child has coloured ----

/** A page's progress: which swatch each area is filled with, whether it's finished, and when it last changed */
data class ColouringProgress(val fills: Map<String, String> = emptyMap(), val done: Boolean = false, val doneAt: Long = 0L, val updatedAt: Long = 0L)

/** Keeps progress on the device straight away, and in users/{uid}/colouring/{pageId} when signed in */
class ColouringStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("colouring_progress", Context.MODE_PRIVATE)
    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid
    private fun key(pageId: String) = "${uid ?: "signed_out"}/$pageId"

    private fun local(pageId: String): ColouringProgress {
        val raw = prefs.getString(key(pageId), null) ?: return ColouringProgress()
        return try {
            val o = JSONObject(raw)
            val fills = o.optJSONObject("fills")
            ColouringProgress(
                fills = fills?.keys()?.asSequence()?.associateWith { fills.getString(it) }.orEmpty(),
                done = o.optBoolean("done"), doneAt = o.optLong("doneAt"), updatedAt = o.optLong("updatedAt")
            )
        } catch (e: Exception) {
            ColouringProgress()
        }
    }

    /** This device's progress, or the account's if that is newer */
    suspend fun load(pageId: String): ColouringProgress {
        val here = local(pageId)
        val id = uid ?: return here
        return try {
            val data = FirebaseFirestore.getInstance().document("users/$id/colouring/$pageId").get().await().data ?: return here
            val updated = (data["updatedAt"] as? com.google.firebase.Timestamp)?.toDate()?.time ?: 0L
            if (updated <= here.updatedAt) return here
            ColouringProgress(
                fills = (data["fills"] as? Map<*, *>).orEmpty().entries.mapNotNull { (k, v) -> (k as? String)?.let { key -> (v as? String)?.let { key to it } } }.toMap(),
                done = data["done"] == true,
                doneAt = (data["doneAt"] as? com.google.firebase.Timestamp)?.toDate()?.time ?: 0L,
                updatedAt = updated
            ).also { saveLocal(pageId, it) }
        } catch (e: Exception) {
            here
        }
    }

    fun saveLocal(pageId: String, p: ColouringProgress) {
        val o = JSONObject().put("fills", JSONObject(p.fills)).put("done", p.done).put("doneAt", p.doneAt).put("updatedAt", p.updatedAt)
        prefs.edit().putString(key(pageId), o.toString()).apply()
    }

    suspend fun saveRemote(pageId: String, p: ColouringProgress) {
        val id = uid ?: return
        try {
            val data = mutableMapOf<String, Any>("fills" to p.fills, "done" to p.done, "updatedAt" to FieldValue.serverTimestamp())
            if (p.done && p.doneAt > 0) data["doneAt"] = com.google.firebase.Timestamp(java.util.Date(p.doneAt))
            FirebaseFirestore.getInstance().document("users/$id/colouring/$pageId").set(data).await()
        } catch (e: Exception) {
            Log.w("Colouring", "Couldn't save the progress of $pageId", e)
        }
    }
}

// ---- analytics ----

internal object ColouringAnalytics {
    fun capture(event: String, properties: Map<String, Any> = emptyMap()) {
        try {
            PostHog.capture(event = event, properties = properties)
        } catch (e: Exception) {
            Log.w("Colouring", "Couldn't send $event", e)
        }
    }
}
