package com.alifba.alifba.presenation.activities.books

import android.content.Context
import android.util.Log
import com.alifba.alifba.presenation.activities.safari.storageFileUrl
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

// The Bookshelf's books: pop-up picture books, each a books/{bookId} document made to
// scripts/content-seed/book.schema.mjs, with its pictures in Storage under its storagePath. A page has its picture on
// the left and its words on the right; a gate page (Gates of Jannah) also names its gate and gives a deed to do today.
// iOS: BookModels.swift.

/** The hub card type that opens the Bookshelf */
const val BOOK_TYPE = "book"

/** One interaction on a page. Types this app doesn't know come in as null, and the page shows without one. */
sealed interface BookInteraction {
    val prompt: String

    /** Tap the picture and its parts (art/parts/{part}.webp) rise up from the page */
    data class Popup(override val prompt: String, val parts: List<String>) : BookInteraction

    /** A closed door; tap it and it swings open onto the page's artOpen. The page turns once it's open. */
    data class Door(override val prompt: String) : BookInteraction

    /** The wudu steps in order (art/wudu/{id}.webp), then the words to say, then every door opens */
    data class WuduThenSay(override val prompt: String, val steps: List<WuduStep>, val say: List<SayLine>, val outro: String) : BookInteraction

    /**
     * Drag a handle along a track and the parts (art/slider/{page}/{part}.webp) move with it. "orbit": each part goes
     * round its own loop, side by side. "arc": the first part (the sun) crosses the sky as its colour changes, and the
     * others (whole pictures: the moon, the stars) fade in once it has set.
     */
    data class Slider(override val prompt: String, val track: String, val parts: List<String>) : BookInteraction

    /** Glowing spots on the picture; tapping one plays its effect ("rain", "pop" or "spread") and reveals its part (art/reveal/{reveals}.webp) */
    data class Reveal(override val prompt: String, val effect: String, val spots: List<RevealSpot>) : BookInteraction

    /** The words to say, a tap to reveal each line, then the outro */
    data class Say(val say: List<SayLine>, val outro: String) : BookInteraction {
        override val prompt: String get() = ""
    }
}

/** A glowing spot, at x, y as fractions of the picture, and the part it reveals */
data class RevealSpot(val id: String, val reveals: String, val x: Float, val y: Float)

/** A verse under the page's words: the Arabic, how to say it, what it means, and where it is from */
data class Ayah(val arabic: String, val transliteration: String, val meaning: String, val ref: String)

data class WuduStep(val id: String, val label: String)

/** Where a door is in its picture, as fractions of the picture: the box round the arched doorway, whose top is a half circle as wide as the box */
data class DoorRect(val x: Float, val y: Float, val w: Float, val h: Float)
data class SayLine(val arabic: String, val transliteration: String, val meaning: String)

data class BookPage(
    val id: String,
    val order: Int,
    val art: String,
    val artOpen: String?,
    val text: List<String>,
    val gateName: String?,
    val gateNameAr: String?,
    /** "hadith" or "scholars" */
    val nameSource: String?,
    val deed: String?,
    val source: String?,
    val interaction: BookInteraction?,
    val doors: List<DoorRect> = emptyList(),
    /** A heading over the words */
    val title: String? = null,
    val ayah: Ayah? = null,
    /** A small "Look outside!" box at the bottom of the words */
    val lookOutside: String? = null
) {
    val isGate: Boolean get() = gateName != null
}

data class BookQuestion(val question: String, val options: List<String>, val answer: Int, val explain: String)

/** A recorded clip (relative to the book's storagePath), its word timings if made, and the text the voice was given */
data class BookClip(val file: String, val words: String?, val tts: String)

data class Book(
    val id: String,
    val version: Int,
    val premium: Boolean,
    val storagePath: String,
    val title: String,
    val subtitle: String,
    val cover: String,
    val badgeId: String,
    val badgeLabel: String,
    val pages: List<BookPage>,
    val quiz: List<BookQuestion>,
    /**
     * The narration, by clip: {page}_title, {page}_text, {page}_ayah_arabic and _meaning, {page}_look, {page}_deed,
     * wudu_{step}, say_{n}_arabic and _meaning, outro, quiz_{n}_question and _explain
     */
    val audio: Map<String, BookClip> = emptyMap()
) {
    /** Changes whenever a clip is recorded again, so the clips kept on the device are fetched again */
    val audioVersion: Int get() = audio.entries.sortedBy { it.key }.joinToString("|") { "${it.key}:${it.value.tts}" }.hashCode() and 0x7fffffff

    /** A picture's download address, from its path in the book's folder ("art/cover.webp") */
    fun url(path: String): String = storageFileUrl(storagePath + path)
    val coverUrl: String get() = url(cover)
    fun partUrl(part: String) = url("art/parts/$part.webp")
    fun wuduUrl(step: String) = url("art/wudu/$step.webp")
    fun sliderUrl(page: String, part: String) = url("art/slider/$page/$part.webp")
    fun revealUrl(part: String) = url("art/reveal/$part.webp")

    companion object {
        fun fromFirestore(id: String, data: Map<String, Any?>): Book? {
            if (data["type"] != BOOK_TYPE) return null
            fun str(m: Map<*, *>, k: String) = m[k] as? String
            fun strs(v: Any?) = (v as? List<*>).orEmpty().filterIsInstance<String>()
            val pages = (data["pages"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val pid = str(m, "id") ?: return@mapNotNull null
                BookPage(
                    id = pid, order = (m["order"] as? Number)?.toInt() ?: 0, art = str(m, "art") ?: return@mapNotNull null,
                    artOpen = str(m, "artOpen"), text = strs(m["text"]), gateName = str(m, "gateName"), gateNameAr = str(m, "gateNameAr"),
                    nameSource = str(m, "nameSource"), deed = str(m, "deed"), source = str(m, "source"),
                    interaction = (m["interaction"] as? Map<*, *>)?.let { interactionOf(it) },
                    doors = (m["doors"] as? List<*>).orEmpty().mapNotNull { d ->
                        val r = d as? Map<*, *> ?: return@mapNotNull null
                        fun f(k: String) = (r[k] as? Number)?.toFloat()
                        DoorRect(f("x") ?: return@mapNotNull null, f("y") ?: return@mapNotNull null, f("w") ?: return@mapNotNull null, f("h") ?: return@mapNotNull null)
                    },
                    title = str(m, "title"), lookOutside = str(m, "lookOutside"),
                    ayah = (m["ayah"] as? Map<*, *>)?.let { a ->
                        Ayah(str(a, "arabic") ?: return@let null, str(a, "transliteration").orEmpty(), str(a, "meaning").orEmpty(), str(a, "ref").orEmpty())
                    }
                )
            }.sortedBy { it.order }
            if (pages.isEmpty()) return null
            val badge = data["badge"] as? Map<*, *>
            val quiz = (data["quiz"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val options = strs(m["options"])
                val answer = (m["answer"] as? Number)?.toInt() ?: return@mapNotNull null
                if (answer !in options.indices) return@mapNotNull null
                BookQuestion(str(m, "question") ?: return@mapNotNull null, options, answer, str(m, "explain").orEmpty())
            }
            return Book(
                id = id, version = (data["version"] as? Number)?.toInt() ?: 1, premium = data["premium"] == true,
                storagePath = data["storagePath"] as? String ?: return null, title = data["title"] as? String ?: "",
                subtitle = data["subtitle"] as? String ?: "", cover = data["cover"] as? String ?: return null,
                badgeId = badge?.get("id") as? String ?: "", badgeLabel = badge?.get("label") as? String ?: "",
                pages = pages, quiz = quiz,
                audio = (data["audio"] as? Map<*, *>).orEmpty().mapNotNull { (k, v) ->
                    val m = v as? Map<*, *> ?: return@mapNotNull null
                    val file = m["file"] as? String ?: return@mapNotNull null
                    (k as? String ?: return@mapNotNull null) to BookClip(file, m["words"] as? String, m["tts"] as? String ?: "")
                }.toMap()
            )
        }

        private fun interactionOf(m: Map<*, *>): BookInteraction? {
            val prompt = m["prompt"] as? String ?: ""
            return when (m["type"]) {
                "popup" -> BookInteraction.Popup(prompt, (m["parts"] as? List<*>).orEmpty().filterIsInstance<String>())
                "door" -> BookInteraction.Door(prompt)
                "wudu-then-say" -> BookInteraction.WuduThenSay(
                    prompt,
                    (m["wuduSteps"] as? List<*>).orEmpty().mapNotNull { s -> (s as? Map<*, *>)?.let { WuduStep(it["id"] as? String ?: return@mapNotNull null, it["label"] as? String ?: "") } },
                    (m["say"] as? List<*>).orEmpty().mapNotNull { s ->
                        (s as? Map<*, *>)?.let { SayLine(it["arabic"] as? String ?: "", it["transliteration"] as? String ?: "", it["meaning"] as? String ?: "") }
                    },
                    m["outro"] as? String ?: ""
                )
                "slider" -> {
                    val track = m["track"] as? String
                    val parts = (m["parts"] as? List<*>).orEmpty().filterIsInstance<String>()
                    // A track this app doesn't know, or an orbit without its two parts: the page shows without it
                    if ((track == "orbit" && parts.size == 2) || (track == "arc" && parts.isNotEmpty())) BookInteraction.Slider(prompt, track, parts) else null
                }
                "reveal" -> BookInteraction.Reveal(
                    prompt, m["effect"] as? String ?: "spread",
                    (m["spots"] as? List<*>).orEmpty().mapNotNull { s ->
                        val r = s as? Map<*, *> ?: return@mapNotNull null
                        RevealSpot(
                            r["id"] as? String ?: return@mapNotNull null, r["reveals"] as? String ?: return@mapNotNull null,
                            (r["x"] as? Number)?.toFloat() ?: 0.5f, (r["y"] as? Number)?.toFloat() ?: 0.5f
                        )
                    }
                ).takeIf { it.spots.isNotEmpty() }
                "say" -> BookInteraction.Say(
                    (m["say"] as? List<*>).orEmpty().mapNotNull { s ->
                        (s as? Map<*, *>)?.let { SayLine(it["arabic"] as? String ?: "", it["transliteration"] as? String ?: "", it["meaning"] as? String ?: "") }
                    },
                    m["outro"] as? String ?: ""
                )
                // Types for books to come land here until this app knows them
                else -> null
            }
        }

        /** The book, from Firestore (which keeps it for offline once it has been read) */
        suspend fun load(id: String): Book? = try {
            FirebaseFirestore.getInstance().collection("books").document(id).get().await().data?.let { fromFirestore(id, it) }
        } catch (e: Exception) {
            Log.w("Books", "Couldn't load the book $id", e)
            null
        }
    }
}

// ---- what the child has done in a book ----

/** Where the child is in a book, whether it's finished, the quiz answers (right first time), and the badge earned */
data class BookProgress(
    val lastPage: Int = 0,
    val finished: Boolean = false,
    val quizResults: List<Boolean> = emptyList(),
    val badge: String = "",
    val updatedAt: Long = 0L
)

/** Keeps progress on the device straight away, and in users/{uid}/book_progress/{bookId} when signed in */
class BookStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("book_progress", Context.MODE_PRIVATE)
    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid
    private fun key(bookId: String) = "${uid ?: "signed_out"}/$bookId"

    private fun local(bookId: String): BookProgress {
        val raw = prefs.getString(key(bookId), null) ?: return BookProgress()
        return try {
            val o = JSONObject(raw)
            val q = o.optJSONArray("quizResults") ?: JSONArray()
            BookProgress(o.optInt("lastPage"), o.optBoolean("finished"), (0 until q.length()).map { q.getBoolean(it) }, o.optString("badge"), o.optLong("updatedAt"))
        } catch (e: Exception) {
            BookProgress()
        }
    }

    /** This device's progress, or the account's if that is newer */
    suspend fun load(bookId: String): BookProgress {
        val here = local(bookId)
        val id = uid ?: return here
        return try {
            val data = FirebaseFirestore.getInstance().document("users/$id/book_progress/$bookId").get().await().data ?: return here
            val updated = (data["updatedAt"] as? Timestamp)?.toDate()?.time ?: 0L
            if (updated <= here.updatedAt) return here
            BookProgress(
                lastPage = (data["lastPage"] as? Number)?.toInt() ?: 0, finished = data["finished"] == true,
                quizResults = (data["quizResults"] as? List<*>).orEmpty().filterIsInstance<Boolean>(), badge = data["badge"] as? String ?: "", updatedAt = updated
            ).also { saveLocal(bookId, it) }
        } catch (e: Exception) {
            here
        }
    }

    fun saveLocal(bookId: String, p: BookProgress) {
        val o = JSONObject().put("lastPage", p.lastPage).put("finished", p.finished).put("quizResults", JSONArray(p.quizResults)).put("badge", p.badge).put("updatedAt", p.updatedAt)
        prefs.edit().putString(key(bookId), o.toString()).apply()
    }

    suspend fun saveRemote(bookId: String, p: BookProgress) {
        val id = uid ?: return
        try {
            FirebaseFirestore.getInstance().document("users/$id/book_progress/$bookId").set(
                mapOf("lastPage" to p.lastPage, "finished" to p.finished, "quizResults" to p.quizResults, "badge" to p.badge, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        } catch (e: Exception) {
            Log.w("Books", "Couldn't save the progress of $bookId", e)
        }
    }
}
