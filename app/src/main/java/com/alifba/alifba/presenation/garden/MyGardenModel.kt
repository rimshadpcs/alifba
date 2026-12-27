package com.alifba.alifba.presenation.garden

import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import android.provider.Settings
import android.util.Log
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import com.alifba.alifba.utils.AppEvents
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Runs the garden screen: opens the child's garden, keeps it saved, and decides what the child is shown.
 * [sample] is made-up progress for checking the screen (QA build only): nothing is read or saved.
 * iOS: MyGardenModel.swift.
 */
class MyGardenModel(private val context: Context, private val scope: CoroutineScope, private val sample: MyGardenState? = null, private val sampleWait: Long = 0) {
    companion object {
        @android.annotation.SuppressLint("StaticFieldLeak") // Only ever the application's context
        private var one: MyGardenModel? = null

        /** One garden for the whole time the app is open, so coming back to the tab shows it at once */
        fun shared(context: Context): MyGardenModel = one ?: MyGardenModel(context.applicationContext, CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)).also { model ->
            one = model
            // Gives back the pictures' memory when the garden isn't on screen
            context.applicationContext.registerComponentCallbacks(object : ComponentCallbacks2 {
                override fun onTrimMemory(level: Int) { if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) model.forget() }
                override fun onConfigurationChanged(newConfig: Configuration) {}
                @Deprecated("Deprecated in Java") override fun onLowMemory() { model.forget() }
            })
        }
    }

    data class Card(val kind: String, val text: String, val task: MyGardenTable.Task?)

    val table = MyGardenKeeper.table
    private val ground = MyGardenGround(table)
    private val calm get() = Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

    var view by mutableStateOf<MyGardenView?>(null); private set
    var state by mutableStateOf<MyGardenState?>(null); private set
    var failed by mutableStateOf(false); private set
    var decorating by mutableStateOf(false); private set
    var picked by mutableStateOf<String?>(null); private set
    var card by mutableStateOf<Card?>(null); private set
    var toast by mutableStateOf<String?>(null); private set
    /** New things waiting to be shown */
    var gift by mutableStateOf<List<String>>(emptyList()); private set
    var raining by mutableStateOf(false); private set
    /** Nothing of the child's to show after 3 seconds */
    var slow by mutableStateOf(false); private set
    val tray by derivedStateOf { state?.tray.orEmpty() }

    private var child: MyGardenKeeper.Child? = null
    private var shownChild: MyGardenKeeper.Child? = null
    private var canSave = false
    private var unsaved = false
    private var toPlace = false
    private var toastEnds: Job? = null
    private var opening = false
    /** Asked for while another one was being opened */
    private var next: Pair<Any?, String?>? = null
    private var visit: Any? = null
    private var profile: String? = null
    /** On screen now */
    private var visible = false
    /** The garden has been read from the internet since it was opened. Until then it is only looked at. */
    private var ready = false; set(value) { field = value; view?.locked = !value }
    private var wantsToDecorate = false

    private fun change(edit: (MyGardenRecord) -> MyGardenRecord) {
        state = state?.let { it.copy(record = edit(it.record)) }
        unsaved = true
    }

    // ---- opening ----

    /** [visit] is this showing of the screen, [profile] the child in use, when known */
    fun open(visit: Any? = this.visit, profile: String? = null) {
        visible = true
        next = visit to profile
        if (opening) return
        opening = true
        scope.launch {
            try {
                while (visible) {
                    val now = next ?: break
                    next = null
                    this@MyGardenModel.visit = now.first
                    // Another child was chosen
                    now.second?.let { if (this@MyGardenModel.profile != null && this@MyGardenModel.profile != it) clear(); this@MyGardenModel.profile = it }
                    read()
                }
            } catch (e: java.io.IOException) {
                Log.w("MyGarden", "The garden's pictures can't be read", e)
                failed = state == null
            } finally {
                opening = false
            }
        }
    }

    /** This showing of the screen has gone; another one may already be there */
    fun close(visit: Any?) {
        if (next != null && next?.first !== visit || next == null && this.visit !== visit) return
        next = null
        visible = false
        wantsToDecorate = false
        slow = false
        decorate(false)
        card = null
        toast = null
        gift = emptyList()
        keep()
    }

    private fun forget() {
        if (visible || opening) return
        keep()
        view = null
        state = null
        shownChild = null
        raining = false
    }

    /** The garden itself comes first, then what this device remembers of the child's things, then what the internet says */
    private suspend fun read() = coroutineScope {
        decorate(false)
        keep()
        ready = false
        failed = false
        val placeNow = MyGardenNews.placeNow
        MyGardenNews.gardenOpened()
        if (shownChild?.let { it.uid != MyGardenKeeper.uid } == true) clear()
        // The child sees their things grow in before a gift covers them
        val growing = state == null
        val late = launch { delay(3000); if (visible && state == null && !failed) slow = true }
        try {
            val remembered = async { if (sample == null) MyGardenKeeper.remembered() else null }
            val loading = async { if (sample == null) MyGardenKeeper.load() else { delay(sampleWait); MyGardenKeeper.Loaded(MyGardenKeeper.Child(MyGardenKeeper.uid, "sample", "", false, emptyList(), emptyList()), sample, canSave = false) } }
            if (view == null) view = withContext(Dispatchers.Default) {
                val art = GardenArt(context)
                art.load(listOf("cabin", "treehouse"), listOf("swing", "cushion") + art.allAnimals.filter { it.startsWith("kitten") })
                MyGardenView(art, ground, calm)
            }.also(::listen)
            remembered.await()?.let { put(it.state, it.child) }
            val loaded = loading.await()
            if (loaded == null) {
                // What is on screen can still be played with, but is never saved over
                canSave = false
                failed = state == null
                ready = state != null
                return@coroutineScope
            }

            child = loaded.child
            canSave = loaded.canSave
            var next = loaded.state
            val firstVisit = !next.record.arranged
            if (firstVisit) {
                val mine = next.owned.filter { it in next.record.seen }
                next = next.copy(record = next.record.copy(arranged = true, placed = withContext(Dispatchers.Default) { ground.arrange(mine) }))
                unsaved = true
            }
            put(next, loaded.child)
            ready = true
            capture("garden_opened", next.facts(MyGardenKeeper.premium) + mapOf("placed" to next.record.placed.size, "guests" to next.guests.size))
            // Gone to another tab already: all of this waits until the child is back
            if (visible) {
                toPlace = placeNow
                if (next.record.rain) { if (!raining) water() } else if (next.unseen.isNotEmpty()) offer(if (growing) 1900 else 600) else if (wantsToDecorate) decorate(true) else if (firstVisit) {
                    say(if (next.total == 0) "This is your garden. Finish your first task to get something for it!" else "Everything you earned is now in your garden!", 4200)
                }
                wantsToDecorate = false
            }
            keep()
        } finally {
            late.cancel()
            slow = false
        }
    }

    /** Another child, or another account: none of this child's things may be seen */
    private fun clear() {
        view?.empty()
        state = null
        shownChild = null
        card = null
        raining = false
    }

    private fun listen(made: MyGardenView) {
        made.locked = true
        made.onTap = ::tapped
        made.onPick = { kind -> picked = kind; if (kind != null) { MyGardenSounds.play(440, loud = 0.04); SoundEffectManager.tapHaptic() } }
        made.onMoved = { kind, spot ->
            change { it.copy(placed = it.placed + (kind to spot)) }
            MyGardenSounds.play(330, 494, every = 0.06)
            SoundEffectManager.tapHaptic()
            // Moved without Decorate: save it now
            if (!decorating) keep()
            capture("garden_item_moved", mapOf("kind" to kind, "decorating" to decorating))
        }
        made.onLift = {
            card = null
            MyGardenSounds.play(440, 523, every = 0.05, loud = 0.05)
            SoundEffectManager.tapHaptic()
        }
    }

    /** Puts this garden on screen. Only what changed moves: new things grow in. */
    private suspend fun put(garden: MyGardenState, owner: MyGardenKeeper.Child) {
        val on = view ?: return
        val kinds = garden.owned
        val now = garden.copy(record = garden.record.copy(placed = garden.record.placed.filterKeys { it in kinds }))
        if (shownChild?.let { it.uid != owner.uid || it.profileId != owner.profileId } == true) clear()
        // Nothing changed: the garden stays as the child left it
        state?.let { if (it.today == now.today && it.finished == now.finished && it.record == now.record && shownChild == owner) return }

        val dry = now.dying || now.record.rain
        on.art.load(kinds, emptyList(), if (dry) kinds.filter { it in table.living } else emptyList())
        val first = state == null
        if (!raining) {
            on.show(now.record.placed, if (dry) now.record.placed.keys intersect table.living else emptySet(), now.record.lampLit, growing = true)
            on.set(parched = dry, settled = false)
        }
        shownChild = owner
        state = now
        slow = false
        card = null
        // The animals' pictures come after the plants are already growing
        on.art.load(emptyList(), on.art.allAnimals)
        if (!raining) on.welcome(if (now.record.rain) emptyList() else now.guests, kinds.toSet(), dying = dry, waiting = first)
    }

    private fun capture(event: String, properties: Map<String, Any> = emptyMap()) { if (sample == null) AppEvents.send(event, properties) }

    /** A task has saved the garden: rain, then the guests come back */
    private fun water() {
        raining = true
        view?.look(MyGardenGround.MIDDLE_X, MyGardenGround.MIDDLE_Y - 20, 0.8f)
        say("Here comes the rain!")
        MyGardenSounds.rain()
        capture("garden_watered")
        view?.pour {
            val now = state ?: return@pour
            raining = false
            change { it.copy(rain = false) }
            keep()
            view?.life?.show(now.guests, now.owned.toSet(), dying = false, settled = false)
            say("You saved your garden! Your guests are coming back.", 3400)
            if (now.unseen.isNotEmpty()) offer(2200)
        }
    }

    private fun offer(after: Long) {
        scope.launch {
            delay(after)
            val now = state ?: return@launch
            if (decorating || !visible || !ready) return@launch
            toast = null
            card = null
            gift = now.unseen
            // Already shown right after the lesson: straight to placing it
            if (toPlace) { toPlace = false; takeGift() } else MyGardenSounds.gift()
        }
    }

    /** Saves if anything changed, but never while the garden is being read: that copy may be older */
    fun keep() {
        val now = state ?: return
        val who = child ?: return
        if (!unsaved || !ready || !canSave) return
        unsaved = false
        MyGardenKeeper.save(now.record, who)
    }

    fun refreshIfNewDay() {
        val now = state ?: return
        if (sample == null && visible && now.today != MyGardenState.today()) open()
    }

    // ---- tapping ----

    private fun tapped(kind: String?) {
        val now = state
        if (kind == null || now == null) { card = null; return }
        SoundEffectManager.tapHaptic()
        val dry = view?.isDry(kind) == true
        if (kind == "lantern" && ready) {
            change { it.copy(lampLit = !it.lampLit) }
            redraw()
            MyGardenSounds.play(if (state?.record?.lampLit == true) 784 else 392)
        } else MyGardenSounds.hello(kind, context)
        val task = now.taskFor(kind)
        card = Card(kind, text(kind, task, dry, now), task.takeIf { !dry })
    }

    private fun text(kind: String, task: MyGardenTable.Task?, dry: Boolean, now: MyGardenState): String {
        if (dry) return "I need water! Finish one new task to save me."
        when (kind) {
            "cabin" -> return "Your little home in the garden."
            "treehouse" -> return "Your lookout in the trees. Tap it to push the swing!"
            "kitten" -> return if (now.dying) "The garden is so quiet. I miss our guests!" else "Your very own kitten. Loves naps and chasing butterflies."
            "bird" -> return "Came to visit! The Prophet ﷺ once kindly asked a little boy, Abu Umayr, about his small bird."
            "squirrel", "squirrel2" -> return "Came out of the woods to meet you, because you have finished so many tasks!"
            "ducks" -> return "They swam all the way down the stream, because you have finished so many tasks!"
            "hoopoe" -> return "A rare visitor! The hoopoe comes when you finish 10 tasks in a week. In the Quran, a hoopoe brought news to Prophet Sulaiman."
        }
        if (task != null) return (if (kind in MyGardenTable.pondFriends) "Lives in your pond. " else if (kind in MyGardenTable.sky) "Floats over your garden. " else "") + when (MyGardenTable.tab(task.id)) {
            MyGardenTable.Tab.Learn -> "You earned this by learning:"
            MyGardenTable.Tab.Write -> "You earned this by writing:"
            MyGardenTable.Tab.Colour -> "You earned this by colouring:"
            MyGardenTable.Tab.Play -> "You earned this by playing:"
        }
        return "Came to visit because you are learning. The more you learn each week, the more visitors come."
    }

    fun hideCard() { card = null }

    fun say(text: String, millis: Long = 2600) {
        toastEnds?.cancel()
        toast = text
        toastEnds = scope.launch { delay(millis); toast = null }
    }

    // ---- decorating ----

    fun decorate(on: Boolean) {
        if (decorating == on) return
        // Tapped before the garden has been read: it opens as soon as it has
        if (on && !ready) { wantsToDecorate = true; return }
        decorating = on
        card = null
        view?.decorating = on
        if (!on) { markSeen(); keep() }
    }

    private fun markSeen() { state?.let { now -> change { it.copy(seen = it.seen + now.owned) } } }
    fun isNew(kind: String) = state?.record?.seen?.contains(kind) == false

    fun plant(kind: String) {
        val now = state ?: return
        val v = view ?: return
        if (kind in now.record.placed) return
        val middle = v.middle
        val p = ground.freeSpot(kind, middle.x, middle.y, now.record.placed)
        change { it.copy(placed = it.placed + (kind to p)) }
        redraw()
        v.pick(kind)
        v.pop(kind)
        v.sparkle(kind)
        v.look(p.x, p.y - 30)
        MyGardenSounds.play(392, 587)
        capture("garden_item_placed", mapOf("kind" to kind))
        if (kind in table.wet) say("This floats on the pond") else if (kind == "bridge") say("Slide it along the stream")
    }

    fun flip() {
        val kind = picked ?: return
        change { r -> r.placed[kind]?.let { r.copy(placed = r.placed + (kind to it.copy(flip = !it.flip))) } ?: r }
        redraw()
        view?.pop(kind)
        MyGardenSounds.play(523)
    }

    fun putAway() {
        val kind = picked ?: return
        view?.pick(null)
        change { it.copy(placed = it.placed - kind) }
        redraw()
        MyGardenSounds.play(294)
    }

    private fun redraw() {
        val now = state ?: return
        view?.show(now.record.placed, if (now.dying) now.record.placed.keys intersect table.living else emptySet(), now.record.lampLit)
    }

    fun takeGift() {
        val first = gift.lastOrNull { !MyGardenTable.placesItself(it) }
        gift = emptyList()
        if (first == null) { markSeen(); keep(); view?.look(MyGardenGround.POND_X, MyGardenGround.POND_Y); return }
        decorate(true)
        scope.launch {
            delay(350)
            plant(first)
            if (first !in table.wet && first != "bridge") say("Drag it wherever you like")
        }
    }
}
