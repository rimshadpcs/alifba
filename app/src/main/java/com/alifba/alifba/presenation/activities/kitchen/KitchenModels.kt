package com.alifba.alifba.presenation.activities.kitchen

import com.alifba.alifba.presenation.activities.PictureVersions
import android.content.Context
import android.util.Log
import com.alifba.alifba.presenation.activities.journey.Journey
import com.alifba.alifba.presenation.activities.journey.JourneyPhrase
import com.alifba.alifba.presenation.activities.journey.JourneyStep
import com.alifba.alifba.presenation.activities.journey.JourneyStop
import com.alifba.alifba.presenation.activities.journey.KITCHEN_VARIANT
import com.alifba.alifba.presenation.activities.journey.kitchenContent
import com.alifba.alifba.presenation.activities.journey.vesselOf
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// The Sunnah kitchen, as stored at activities/{id} (content/activities/sunnah-kitchen). A recipe
// book: each recipe's steps run in the journeys' step-runner, as a journey of one stop, followed by
// the meal (serve the dish, a bite with Bismillah, the after-meal dua). iOS mirrors this in
// KitchenModels.swift.

/** The words the kitchen shows, the same on iOS (KitchenCopy). The meal's lines are used when the content has none. */
internal object KitchenCopy {
    const val RULES = "Kitchen rules"
    const val PANTRY = "Pantry"
    const val GROWN = "Grown by you"
    const val QURAN = "Quran"
    const val HADITH = "Hadith"
    const val CARRY_ON = "Carry on"
    const val UNAVAILABLE = "The kitchen isn't ready yet."
    const val NEEDS_UPDATE = "The kitchen has something new! Please update Alifba to cook in it."
    const val SERVE = "Your dish is ready! Say Bismillah, then tap it to take a bite with your right hand."
    const val BITE = "Mmm, delicious! Alhamdulillah."
    const val DUA = "When we finish eating, we thank Allah:"
    const val SHORT = "Alhamdulillah!"
    const val MORE = "See the full dua"
    const val PANTRY_NOTE = "Things you picked in the Sunnah garden have a star."
    const val RESTART_BODY = "Every dish will come off the shelf, and the kitchen will start from the beginning. Your badges are safe."
    fun cooked(n: Int, of: Int) = "$n / $of cooked"
}

/** The short thanks said after the first two recipes, in place of the whole dua */
internal val ALHAMDULILLAH = JourneyPhrase("الْحَمْدُ لِلَّهِ", "Alhamdulillah", "All praise is for Allah.")

/** The scenes, relative to the kitchen's storage path */
internal const val KITCHEN_HOME_SCENE = "scenes/kitchen-home.webp"
internal const val KITCHEN_COUNTER_SCENE = "scenes/counter.webp"

/** How many recipes get the whole after-meal dua before it is shortened to "Alhamdulillah" */
internal const val FULL_DUA_RECIPES = 2

/** The Sunnah garden, whose harvest the pantry shows */
internal const val GARDEN_ID = "sunnah-garden"

data class KitchenPantryItem(val id: String, val label: String, val sprite: String, val harvest: String)
data class KitchenBadge(val id: String, val label: String, val after: Int)

data class KitchenRecipe(
    val id: String,
    val order: Int,
    val title: String,
    val subtitle: String,
    /** "quran" or "hadith" */
    val source: String,
    val ref: String,
    /** The card's picture in the book, and the finished dish */
    val card: String,
    val dish: String,
    /** The thing in the kitchen home it is found in (KitchenPlace); empty: only on the shelf */
    val place: String,
    /** Said with a knock at the door to invite the child to cook it, and its clip; empty when it has none */
    val knock: String,
    val knockAudio: String,
    /** Said in the home when this is the next recipe, telling the child what to tap, and its clip */
    val invite: String,
    val inviteAudio: String,
    val steps: List<JourneyStep>,
    /** Each step's clips, by step id, as a journey stop keeps them */
    val narration: Map<String, Map<String, String>>
)

/** The lines of the meal after a recipe, and their clips ("serve", "bite", "dua", "short") */
data class KitchenMeal(val serve: String, val bite: String, val dua: String, val short: String, val audio: Map<String, String>)

data class Kitchen(
    val id: String,
    val version: Int,
    val storagePath: String,
    val title: String,
    val introLines: List<String>,
    val introNarration: Map<String, String>,
    val rules: JourneyStep.Sort?,
    val rulesNarration: Map<String, String>,
    val dua: JourneyPhrase,
    val duaNarration: Map<String, String>,
    val meal: KitchenMeal,
    val pantry: List<KitchenPantryItem>,
    val badges: List<KitchenBadge>,
    val recipes: List<KitchenRecipe>
) {
    /** The badges earned once [cooked] recipes are cooked */
    fun badgesFor(cooked: Int): List<String> = badges.filter { cooked >= it.after }.map { it.id }

    fun badgeLabel(id: String): String = badges.firstOrNull { it.id == id }?.label.orEmpty()

    /** The rules as a journey of one stop: the sort step, after the intro lines when [withIntro]. */
    fun rulesJourney(withIntro: Boolean): Journey? {
        val sort = rules ?: return null
        return Journey(
            id = "$id-rules", version = version, premium = false, storagePath = storagePath,
            introLines = if (withIntro) introLines else emptyList(),
            introNarration = if (withIntro) introNarration else emptyMap(),
            parts = emptyList(),
            stops = listOf(JourneyStop(id = "rules", order = 1, part = "", scene = KITCHEN_HOME_SCENE, title = KitchenCopy.RULES, subtitle = "", steps = listOf(sort), narration = mapOf(sort.id to rulesNarration))),
            sceneVariant = KITCHEN_VARIANT,
            returnToCollection = true
        )
    }

    /**
     * [recipe] as a journey of one stop: its steps, then the dish served and a bite taken, then the
     * after-meal dua: whole when [fullDua], otherwise "Alhamdulillah" with the whole dua behind a link.
     */
    fun recipeJourney(recipe: KitchenRecipe, fullDua: Boolean): Journey {
        val serve = JourneyStep.Serve("${recipe.id}-serve", recipe.dish, meal.serve, meal.bite)
        val say = if (fullDua) JourneyStep.Say("${recipe.id}-dua", meal.dua, listOf(dua), "")
        else JourneyStep.Say("${recipe.id}-dua", meal.dua, listOf(ALHAMDULILLAH), "", more = listOf(dua), moreLabel = KitchenCopy.MORE)
        val sayClips = if (fullDua) {
            mapOf("intro_0" to meal.audio["dua"].orEmpty(), "arabic_0" to duaNarration["arabic_0"].orEmpty(), "meaning_0" to duaNarration["meaning_0"].orEmpty())
        } else {
            mapOf("intro_0" to meal.audio["dua"].orEmpty(), "arabic_0" to meal.audio["short"].orEmpty(),
                "moreArabic_0" to duaNarration["arabic_0"].orEmpty(), "moreMeaning_0" to duaNarration["meaning_0"].orEmpty())
        }.filterValues { it.isNotEmpty() }
        val serveClips = mapOf("intro_0" to meal.audio["serve"].orEmpty(), "doneText_0" to meal.audio["bite"].orEmpty()).filterValues { it.isNotEmpty() }
        val stop = JourneyStop(
            id = recipe.id, order = 1, part = "", scene = KITCHEN_COUNTER_SCENE, title = recipe.title, subtitle = recipe.subtitle,
            steps = recipe.steps + serve + say,
            narration = recipe.narration + mapOf(serve.id to serveClips, say.id to sayClips)
        )
        return Journey(
            id = "$id-${recipe.id}", version = version, premium = false, storagePath = storagePath,
            introLines = emptyList(), parts = emptyList(), stops = listOf(stop),
            sceneVariant = KITCHEN_VARIANT, returnToCollection = true
        )
    }

    companion object {
        /** Null when the document isn't a kitchen or has no recipes it can play. */
        fun fromFirestore(id: String, data: Map<String, Any?>): Kitchen? {
            PictureVersions.note(data)
            if (data["type"] != "kitchen") return null
            fun text(m: Map<*, *>?, key: String) = m?.get(key) as? String ?: ""
            fun strings(v: Any?) = (v as? List<*>).orEmpty().filterIsInstance<String>().filter { it.isNotBlank() }
            fun clip(v: Any?) = (v as? Map<*, *>)?.get("audio") as? String ?: ""

            val pantry = (data["pantry"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                KitchenPantryItem(m["id"] as? String ?: return@mapNotNull null, text(m, "label"), text(m, "sprite"), text(m, "harvest"))
            }
            fun pantrySprite(item: String) = pantry.firstOrNull { it.id == item }?.sprite?.takeIf { it.isNotEmpty() } ?: "food_${item.replace('-', '_')}"

            val recipes = (data["recipes"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val rawSteps = (m["steps"] as? List<*>).orEmpty()
                var oven = false
                /**
                 * What each pot, bowl, dish or cup holds so far in this recipe (see kitchenContent): what
                 * was poured, tipped or dropped in stays in view in the steps after.
                 */
                val held = HashMap<String, List<String>>()
                val steps = rawSteps.mapNotNull { Journey.step(it) }.map { step ->
                    when (step) {
                        is JourneyStep.Chop -> step.copy(sprite = pantrySprite(step.item))
                        is JourneyStep.Wash -> step.copy(sprite = pantrySprite(step.item))
                        // From the pot: what was cooked in it pours into the bowl
                        is JourneyStep.Pour -> if (step.from == "pot") {
                            step.copy(fromSprite = "pot", before = held[step.to].orEmpty(), fromContents = held["pot"].orEmpty())
                                .also { held[step.to] = held[step.to].orEmpty() + held["pot"].orEmpty() }
                        } else step.copy(fromSprite = pantrySprite(step.from), before = held[step.to].orEmpty())
                            .also { held[step.to] = held[step.to].orEmpty() + "liquid:${step.from}" }
                        // A recipe that has put something in the oven cooks it there
                        is JourneyStep.Cook -> if (oven) step.copy(vessel = "oven") else step.copy(vessel = "pot", contents = held["pot"].orEmpty())
                        is JourneyStep.TraceLoop -> if (step.isStir) step.copy(contents = held[step.around].orEmpty()) else step
                        is JourneyStep.Drag -> {
                            if (step.targets.any { it.sprite == "oven" || it.id == "oven" }) oven = true
                            val targets = step.targets.map { target ->
                                val vessel = vesselOf(target.id, target.sprite) ?: return@map target
                                target.copy(holds = held[vessel].orEmpty(), pourTo = vessel)
                            }
                            // What this step puts in each one: liquids poured and grains tipped once, pieces as many as it takes
                            for (target in targets) {
                                if (target.pourTo.isEmpty()) continue
                                val goingIn = step.items.filter { it.id in target.accepts }.flatMap { item ->
                                    val content = kitchenContent(item.sprite)
                                    val times = if (content.startsWith("piece:") && target.accepts.size == 1) (target.needed ?: 1) else 1
                                    List(times) { content }
                                }
                                held[target.pourTo] = held[target.pourTo].orEmpty() + goingIn
                            }
                            step.copy(targets = targets)
                        }
                        // A spot to tap shows its thing: the pantry's picture, or the kitchen's picture of that name
                        is JourneyStep.Explore -> step.copy(hotspots = step.hotspots.map { h ->
                            h.copy(sprite = h.sprite.ifEmpty { pantry.firstOrNull { it.id == h.id }?.sprite ?: h.id }, shown = true)
                        })
                        else -> step
                    }
                }
                if (steps.isEmpty()) return@mapNotNull null
                KitchenRecipe(
                    id = m["id"] as? String ?: return@mapNotNull null,
                    order = (m["order"] as? Number)?.toInt() ?: 0,
                    title = text(m, "title"), subtitle = text(m, "subtitle"),
                    source = text(m, "source").ifEmpty { "hadith" }, ref = text(m, "ref"),
                    card = text(m, "card"), dish = text(m, "dish"),
                    place = text(m, "place"), knock = text(m, "knock"),
                    knockAudio = clip((m["narration"] as? Map<*, *>)?.get("knock_0")),
                    invite = text(m, "invite"),
                    inviteAudio = clip((m["narration"] as? Map<*, *>)?.get("invite_0")),
                    steps = steps,
                    narration = rawSteps.mapNotNull { s ->
                        val sm = s as? Map<*, *> ?: return@mapNotNull null
                        val stepId = sm["id"] as? String ?: return@mapNotNull null
                        Journey.clips(sm["narration"]).takeIf { it.isNotEmpty() }?.let { stepId to it }
                    }.toMap()
                )
            }.sortedBy { it.order }
            if (recipes.isEmpty()) return null

            val intro = data["intro"] as? Map<*, *>
            val introLines = strings(intro?.get("lines"))
            val introClips = intro?.get("narration") as? Map<*, *>
            val rulesRaw = data["rules"] as? Map<*, *>
            val duaRaw = data["afterMealDua"] as? Map<*, *>
            val mealRaw = data["meal"] as? Map<*, *>
            val mealClips = mealRaw?.get("narration") as? Map<*, *>
            return Kitchen(
                id = id,
                version = (data["version"] as? Number)?.toInt() ?: 1,
                storagePath = data["storagePath"] as? String ?: "",
                title = data["title"] as? String ?: "",
                introLines = introLines,
                introNarration = introLines.indices.associate { "lines_$it" to clip(introClips?.get("lines_$it")) }.filterValues { it.isNotEmpty() },
                rules = Journey.step(rulesRaw) as? JourneyStep.Sort,
                rulesNarration = Journey.clips(rulesRaw?.get("narration")),
                dua = JourneyPhrase(text(duaRaw, "arabic"), text(duaRaw, "transliteration"), text(duaRaw, "meaning")),
                duaNarration = Journey.clips(duaRaw?.get("narration")),
                meal = KitchenMeal(
                    serve = text(mealRaw, "serve").ifEmpty { KitchenCopy.SERVE },
                    bite = text(mealRaw, "bite").ifEmpty { KitchenCopy.BITE },
                    dua = text(mealRaw, "dua").ifEmpty { KitchenCopy.DUA },
                    short = text(mealRaw, "short").ifEmpty { KitchenCopy.SHORT },
                    audio = listOf("serve", "bite", "dua", "short").associateWith { clip(mealClips?.get(it)) }.filterValues { it.isNotEmpty() }
                ),
                pantry = pantry,
                badges = (data["badges"] as? List<*>).orEmpty().mapNotNull { raw ->
                    val m = raw as? Map<*, *> ?: return@mapNotNull null
                    KitchenBadge(m["id"] as? String ?: return@mapNotNull null, text(m, "label"), (m["after"] as? Number)?.toInt() ?: return@mapNotNull null)
                }.sortedBy { it.after },
                recipes = recipes
            )
        }
    }
}

/**
 * What the child has done in the kitchen: users/{uid}/activity_progress/{kitchenId}. [currentRecipe]
 * and [currentStep] are where a recipe was left, to carry on from; empty when none is under way.
 */
data class KitchenProgress(
    val rulesDone: Boolean = false,
    /** Recipe ids, in the order they were first cooked */
    val cooked: List<String> = emptyList(),
    val badges: Set<String> = emptySet(),
    val currentRecipe: String = "",
    val currentStep: String = ""
)

/** Keeps the kitchen's progress on this device straight away, and in Firestore when signed in. */
class KitchenStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("kitchen_progress", Context.MODE_PRIVATE)
    private val firestore = FirebaseFirestore.getInstance()
    private val uid: String? get() = FirebaseAuth.getInstance().currentUser?.uid
    private fun key(id: String, what: String) = "${uid ?: "signed_out"}/$id/$what"

    suspend fun load(id: String): KitchenProgress {
        val local = KitchenProgress(
            rulesDone = prefs.getBoolean(key(id, "rulesDone"), false),
            cooked = prefs.getString(key(id, "cooked"), "").orEmpty().split(',').filter { it.isNotEmpty() },
            badges = prefs.getStringSet(key(id, "badges"), emptySet()).orEmpty(),
            currentRecipe = prefs.getString(key(id, "currentRecipe"), "").orEmpty(),
            currentStep = prefs.getString(key(id, "currentStep"), "").orEmpty()
        )
        val user = uid ?: return local
        return try {
            val doc = firestore.document("users/$user/activity_progress/$id").get().await()
            fun list(name: String) = (doc.get(name) as? List<*>).orEmpty().filterIsInstance<String>()
            local.copy(
                rulesDone = local.rulesDone || doc.getBoolean("rulesDone") == true,
                cooked = (local.cooked + list("cooked")).distinct(),
                badges = local.badges + list("badges"),
                // This device's place wins; the server's is used only when this device has none
                currentRecipe = local.currentRecipe.ifEmpty { doc.getString("currentRecipe").orEmpty() },
                currentStep = if (local.currentRecipe.isEmpty()) doc.getString("currentStep").orEmpty() else local.currentStep
            )
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't read the progress of $id", e)
            local
        }
    }

    suspend fun save(id: String, progress: KitchenProgress) {
        prefs.edit()
            .putBoolean(key(id, "rulesDone"), progress.rulesDone)
            .putString(key(id, "cooked"), progress.cooked.joinToString(","))
            .putStringSet(key(id, "badges"), progress.badges)
            .putString(key(id, "currentRecipe"), progress.currentRecipe)
            .putString(key(id, "currentStep"), progress.currentStep)
            .apply()
        val user = uid ?: return
        try {
            firestore.document("users/$user/activity_progress/$id").set(
                mapOf(
                    "rulesDone" to progress.rulesDone, "cooked" to progress.cooked, "badges" to progress.badges.sorted(),
                    "currentRecipe" to progress.currentRecipe, "currentStep" to progress.currentStep,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't save the progress of $id", e)
        }
    }

    private companion object {
        const val TAG = "Kitchen"
    }
}
