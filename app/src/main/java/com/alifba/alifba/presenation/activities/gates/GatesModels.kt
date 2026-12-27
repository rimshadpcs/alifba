package com.alifba.alifba.presenation.activities.gates

import com.alifba.alifba.presenation.activities.PictureVersions
import android.content.Context
import android.util.Log
import com.alifba.alifba.presenation.activities.books.BookQuestion
import com.alifba.alifba.presenation.activities.books.BookStore
import com.alifba.alifba.presenation.activities.books.DoorRect
import com.alifba.alifba.presenation.activities.books.SayLine
import com.alifba.alifba.presenation.activities.books.WuduStep
import com.alifba.alifba.presenation.activities.safari.storageFileUrl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Gates of Jannah as an Explore activity, activities/{id} of type "gates", made to
// scripts/content-seed/activities.schema.mjs (gatesSchema): a garden path with eight arched doors, each opening onto
// its gate's card, then a ninth arch for the finale (the wudu, the shahadah, every door glowing). Its words and clips
// are the Gates of Jannah book's, so its clips keep the book's names. iOS: GatesModels.swift.

/** The hub card type that opens it */
const val GATES_TYPE = "gates"

/** A recorded clip, relative to the activity's storagePath, and its word timings if made */
data class GatesClip(val audio: String, val words: String?)

/** A part of the intro, said in the dialog: its lines read by one clip */
data class GatesIntro(val id: String, val lines: List<String>, val source: String?, val clip: GatesClip?)

data class Gate(
    val id: String,
    val gateName: String,
    val gateNameAr: String,
    /** "hadith" or "scholars" */
    val nameSource: String,
    val text: List<String>,
    val deed: String,
    val art: String,
    val artOpen: String,
    /** The doorway in art and artOpen, as fractions of the picture */
    val door: DoorRect,
    val symbol: String,
    val textClip: GatesClip?,
    val deedClip: GatesClip?
)

data class GatesFinale(
    val text: List<String>,
    val source: String?,
    val prompt: String,
    val steps: List<WuduStep>,
    val say: List<SayLine>,
    val outro: String,
    /** By clip: text, prompt, outro, wudu_{step}, say_{n}_arabic, say_{n}_meaning */
    val clips: Map<String, GatesClip>,
    /** Given when the wudu and the shahadah are done */
    val badgeId: String = "",
    val badgeLabel: String = ""
)

/** The quiz gate at the very end of the path, a "?" over it: it opens once the finale (the wudu and the shahadah) is done */
data class GatesQuiz(
    val gate: Gate,
    val questions: List<BookQuestion>,
    /** By clip: quiz_{n}_question, quiz_{n}_explain */
    val clips: Map<String, GatesClip>
)

data class GatesActivity(
    val id: String,
    val version: Int,
    val premium: Boolean,
    val storagePath: String,
    val title: String,
    val hintAfterSeconds: Int,
    val scene: String,
    val finaleArch: String,
    val star: String,
    val intro: List<GatesIntro>,
    val gates: List<Gate>,
    val finale: GatesFinale,
    val badgeId: String,
    val badgeLabel: String,
    val quiz: GatesQuiz? = null
) {
    /** The finale arch is due: every door open */
    fun archDue(p: GatesProgress) = gates.all { it.id in p.opened }

    /** The label of one of its badges */
    fun badgeLabel(id: String) = if (id == finale.badgeId) finale.badgeLabel else badgeLabel

    fun url(path: String): String = storageFileUrl(storagePath + path)

    /** Every clip with word timings, by its audio path */
    val timedClips: Map<String, String>
        get() = (intro.mapNotNull { it.clip } + gates.flatMap { listOfNotNull(it.textClip, it.deedClip) } + finale.clips.values + quiz?.clips?.values.orEmpty())
            .mapNotNull { c -> c.words?.let { c.audio to it } }.toMap()

    companion object {
        fun fromFirestore(id: String, data: Map<String, Any?>): GatesActivity? {
            PictureVersions.note(data)
            if (data["type"] != GATES_TYPE) return null
            fun str(m: Map<*, *>?, k: String) = m?.get(k) as? String
            fun strs(v: Any?) = (v as? List<*>).orEmpty().filterIsInstance<String>()
            fun clip(v: Any?): GatesClip? = (v as? Map<*, *>)?.let { m -> str(m, "audio")?.let { GatesClip(it, str(m, "words")) } }
            val gates = (data["gates"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val d = m["door"] as? Map<*, *> ?: return@mapNotNull null
                fun f(k: String) = (d[k] as? Number)?.toFloat()
                val n = m["narration"] as? Map<*, *>
                Gate(
                    id = str(m, "id") ?: return@mapNotNull null, gateName = str(m, "gateName").orEmpty(), gateNameAr = str(m, "gateNameAr").orEmpty(),
                    nameSource = str(m, "nameSource").orEmpty(), text = strs(m["text"]), deed = str(m, "deed").orEmpty(),
                    art = str(m, "art") ?: return@mapNotNull null, artOpen = str(m, "artOpen") ?: return@mapNotNull null,
                    door = DoorRect(f("x") ?: return@mapNotNull null, f("y") ?: return@mapNotNull null, f("w") ?: return@mapNotNull null, f("h") ?: return@mapNotNull null),
                    symbol = str(m, "symbol").orEmpty(), textClip = clip(n?.get("text")), deedClip = clip(n?.get("deed"))
                )
            }
            if (gates.isEmpty()) return null
            val f = data["finale"] as? Map<*, *> ?: return null
            val finale = GatesFinale(
                text = strs(f["text"]), source = str(f, "source"), prompt = str(f, "prompt").orEmpty(),
                steps = (f["wuduSteps"] as? List<*>).orEmpty().mapNotNull { s -> (s as? Map<*, *>)?.let { WuduStep(str(it, "id") ?: return@mapNotNull null, str(it, "label").orEmpty()) } },
                say = (f["say"] as? List<*>).orEmpty().mapNotNull { s -> (s as? Map<*, *>)?.let { SayLine(str(it, "arabic").orEmpty(), str(it, "transliteration").orEmpty(), str(it, "meaning").orEmpty()) } },
                outro = str(f, "outro").orEmpty(),
                badgeId = str(f["badge"] as? Map<*, *>, "id").orEmpty(), badgeLabel = str(f["badge"] as? Map<*, *>, "label").orEmpty(),
                clips = (f["narration"] as? Map<*, *>).orEmpty().mapNotNull { (k, v) -> clip(v)?.let { (k as? String ?: return@mapNotNull null) to it } }.toMap()
            )
            val badge = data["badge"] as? Map<*, *>
            val quiz = (data["quiz"] as? Map<*, *>)?.let { q ->
                val g = q["gate"] as? Map<*, *> ?: return@let null
                val d = g["door"] as? Map<*, *> ?: return@let null
                fun f(k: String) = (d[k] as? Number)?.toFloat()
                GatesQuiz(
                    gate = Gate(
                        id = str(g, "id") ?: return@let null, gateName = "Quiz", gateNameAr = "", nameSource = "", text = emptyList(), deed = "",
                        art = str(g, "art") ?: return@let null, artOpen = str(g, "artOpen") ?: return@let null,
                        door = DoorRect(f("x") ?: return@let null, f("y") ?: return@let null, f("w") ?: return@let null, f("h") ?: return@let null),
                        symbol = str(g, "symbol").orEmpty(), textClip = null, deedClip = null
                    ),
                    questions = (q["questions"] as? List<*>).orEmpty().mapNotNull { raw ->
                        val m = raw as? Map<*, *> ?: return@mapNotNull null
                        val options = strs(m["options"])
                        val answer = (m["answer"] as? Number)?.toInt() ?: return@mapNotNull null
                        if (answer !in options.indices) return@mapNotNull null
                        BookQuestion(str(m, "question") ?: return@mapNotNull null, options, answer, str(m, "explain").orEmpty())
                    },
                    clips = (q["narration"] as? Map<*, *>).orEmpty().mapNotNull { (k, v) -> clip(v)?.let { (k as? String ?: return@mapNotNull null) to it } }.toMap()
                ).takeIf { it.questions.isNotEmpty() }
            }
            return GatesActivity(
                id = id, version = (data["version"] as? Number)?.toInt() ?: 1, premium = data["premium"] == true,
                storagePath = data["storagePath"] as? String ?: return null, title = data["title"] as? String ?: "",
                hintAfterSeconds = (data["hintAfterSeconds"] as? Number)?.toInt() ?: 8,
                scene = data["scene"] as? String ?: return null, finaleArch = data["finaleArch"] as? String ?: return null, star = data["star"] as? String ?: "",
                intro = (data["intro"] as? List<*>).orEmpty().mapNotNull { raw ->
                    val m = raw as? Map<*, *> ?: return@mapNotNull null
                    GatesIntro(str(m, "id") ?: return@mapNotNull null, strs(m["lines"]), str(m, "source"), clip(m["narration"]))
                },
                gates = gates, finale = finale, badgeId = str(badge, "id").orEmpty(), badgeLabel = str(badge, "label").orEmpty(), quiz = quiz
            )
        }
    }
}

/** What the child has done: the doors opened, the days each gate's deed was done, the finale, the badge */
data class GatesProgress(
    val opened: Set<String> = emptySet(),
    /** By gate: the days ("2026-11-19") its deed was done */
    val deedStars: Map<String, Set<String>> = emptyMap(),
    val finaleDone: Boolean = false,
    val badge: String = "",
    /** The quiz gate's questions are done, and which were right the first time */
    val quizDone: Boolean = false,
    val quizResults: List<Boolean> = emptyList(),
    /** The finale's badge, once given */
    val wuduBadge: String = ""
) {
    fun starredToday(gate: String) = today() in deedStars[gate].orEmpty()
    fun withStar(gate: String) = copy(deedStars = deedStars + (gate to (deedStars[gate].orEmpty() + today())))
    fun merge(o: GatesProgress) = GatesProgress(
        opened + o.opened,
        (deedStars.keys + o.deedStars.keys).associateWith { deedStars[it].orEmpty() + o.deedStars[it].orEmpty() },
        finaleDone || o.finaleDone, badge.ifEmpty { o.badge }, quizDone || o.quizDone, quizResults.ifEmpty { o.quizResults },
        wuduBadge.ifEmpty { o.wuduBadge }
    )

    companion object {
        /** Today, on the child's own calendar */
        fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}

/**
 * Keeps the progress on this device straight away, and in users/{uid}/activity_progress/{id} (opened, with the quiz
 * gate's id once it is open; deedStars, finaleDone, badge, quizDone, quizResults, wuduBadge, updatedAt) when signed in. A child who finished the Gates of Jannah book (the same id) starts
 * with every door open and the finale done.
 */
class GatesStore(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("gates_progress", Context.MODE_PRIVATE)
    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid
    private fun key(id: String) = "${uid ?: "signed_out"}/$id"

    /** The intro has been heard on this device */
    fun introSeen(id: String) = prefs.getBoolean("${key(id)}/intro", false)
    fun markIntroSeen(id: String) = prefs.edit().putBoolean("${key(id)}/intro", true).apply()

    private fun local(id: String): GatesProgress = try {
        prefs.getString(key(id), null)?.let { raw ->
            val o = JSONObject(raw)
            val stars = o.optJSONObject("deedStars") ?: JSONObject()
            GatesProgress(
                opened = o.optJSONArray("opened").strings().toSet(),
                deedStars = stars.keys().asSequence().associateWith { stars.optJSONArray(it).strings().toSet() },
                finaleDone = o.optBoolean("finaleDone"), badge = o.optString("badge"), quizDone = o.optBoolean("quizDone"),
                quizResults = o.optJSONArray("quizResults")?.let { a -> (0 until a.length()).map { a.optBoolean(it) } }.orEmpty(),
                wuduBadge = o.optString("wuduBadge")
            )
        } ?: GatesProgress()
    } catch (e: Exception) {
        GatesProgress()
    }

    suspend fun load(id: String, gateIds: List<String>, badgeId: String): GatesProgress {
        var p = local(id)
        // Whether there is any progress here yet: a finished book is carried over only the first time, so that
        // starting again isn't undone
        var known = prefs.contains(key(id))
        val user = uid
        if (user != null) {
            try {
                val doc = FirebaseFirestore.getInstance().document("users/$user/activity_progress/$id").get().await()
                if (doc.exists()) known = true
                if (doc.exists()) p = p.merge(
                    GatesProgress(
                        opened = (doc.get("opened") as? List<*>).orEmpty().filterIsInstance<String>().toSet(),
                        deedStars = (doc.get("deedStars") as? Map<*, *>).orEmpty().mapNotNull { (k, v) -> (k as? String)?.let { it to (v as? List<*>).orEmpty().filterIsInstance<String>().toSet() } }.toMap(),
                        finaleDone = doc.getBoolean("finaleDone") == true, badge = doc.getString("badge").orEmpty(),
                        quizDone = doc.getBoolean("quizDone") == true, quizResults = (doc.get("quizResults") as? List<*>).orEmpty().filterIsInstance<Boolean>(),
                        wuduBadge = doc.getString("wuduBadge").orEmpty()
                    )
                )
            } catch (e: Exception) {
                Log.w("Gates", "Couldn't read the progress of $id", e)
            }
        }
        // Finished as a book: every door open, the finale done, and the badge (already earned) kept
        if (!known && !p.finaleDone) {
            val book = BookStore(app).load(id)
            if (book.finished) {
                p = p.copy(opened = p.opened + gateIds, finaleDone = true, quizDone = true, quizResults = book.quizResults, badge = p.badge.ifEmpty { if (book.badge == badgeId) badgeId else "" })
                save(id, p)
            }
        }
        return p
    }

    suspend fun save(id: String, p: GatesProgress) {
        val stars = JSONObject().apply { p.deedStars.forEach { (k, v) -> put(k, JSONArray(v.sorted())) } }
        prefs.edit().putString(key(id), JSONObject().put("opened", JSONArray(p.opened.sorted())).put("deedStars", stars).put("finaleDone", p.finaleDone).put("badge", p.badge)
            .put("quizDone", p.quizDone).put("quizResults", JSONArray(p.quizResults)).put("wuduBadge", p.wuduBadge).toString()).apply()
        val user = uid ?: return
        try {
            FirebaseFirestore.getInstance().document("users/$user/activity_progress/$id").set(
                mapOf(
                    "opened" to p.opened.sorted(), "deedStars" to p.deedStars.mapValues { it.value.sorted() },
                    "finaleDone" to p.finaleDone, "badge" to p.badge,
                    "quizDone" to p.quizDone, "quizResults" to p.quizResults, "wuduBadge" to p.wuduBadge, "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            Log.w("Gates", "Couldn't save the progress of $id", e)
        }
    }

    private fun JSONArray?.strings(): List<String> = this?.let { a -> (0 until a.length()).map { a.optString(it) } }.orEmpty()
}
