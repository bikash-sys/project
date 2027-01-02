package com.thela.app

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

sealed interface Screen {
    data object Map : Screen
    data object Diary : Screen
    data object Add : Screen
    data class Detail(val stallId: Int, val from: Screen) : Screen
    data class SignIn(val next: Screen, val back: Screen) : Screen
}

data class MapView(val centre: Spot, val zoom: Double)

data class Draft(
    val photo: Bitmap? = null,
    val food: Food? = null,
    val price: String = "",
    val quantity: String = "",
    val review: String = "",
    val name: String = "",
) {
    val missing: List<String>
        get() = buildList {
            if (photo == null) add("photo")
            if (food == null) add("food")
            if ((price.toIntOrNull() ?: 0) <= 0) add("price")
            if ((quantity.toIntOrNull() ?: 0) <= 0) add("quantity")
            if (review.isBlank()) add("review")
        }
}

/** Keeps everything in memory. Nothing is saved or sent anywhere yet. */
class ThelaViewModel : ViewModel() {
    var screen by mutableStateOf<Screen>(Screen.Map)
        private set
    var stalls by mutableStateOf(sampleStalls())
        private set
    var user by mutableStateOf<String?>(null)
        private set
    var here by mutableStateOf<Fix?>(null)
        private set

    /** Where the map was left, so it looks the same when you come back to it. */
    var mapView by mutableStateOf(MapView(Bengaluru, 15.0))
    var draft by mutableStateOf(Draft())
    var showMissing by mutableStateOf(false)
        private set

    /** Existing stalls still to ask "Is it this one?" about. */
    var repeats by mutableStateOf<List<Stall>>(emptyList())
        private set

    private var placedExactly = false

    fun located(fix: Fix) {
        if (here == null || (fix.exact && !placedExactly)) {
            // The first fix can be hundreds of metres off, so place everything again on the first exact one.
            placedExactly = fix.exact
            val moved = sampleStalls(fix.spot).associate { it.id to it.spot }
            stalls = stalls.map { it.copy(spot = moved[it.id] ?: it.spot) }
            mapView = MapView(fix.spot, 15.5)
        }
        here = fix
    }

    fun go(to: Screen) { screen = to }

    fun back() {
        repeats = emptyList()
        screen = when (val now = screen) {
            is Screen.Detail -> now.from
            is Screen.SignIn -> now.back
            else -> Screen.Map
        }
    }

    /** Only contributing needs an account (D06). */
    fun goSignedIn(to: Screen) {
        screen = if (user == null) Screen.SignIn(next = to, back = screen) else to
    }

    fun signIn(name: String) {
        if (name.isBlank()) return
        user = name.trim()
        (screen as? Screen.SignIn)?.let { screen = it.next }
    }

    fun post() {
        val food = draft.food
        val spot = here?.takeIf { it.exact }?.spot
        if (food == null || spot == null || draft.missing.isNotEmpty()) {
            showMissing = true
            return
        }
        postingAt = spot
        repeats = stalls.possibleRepeats(food, spot)
        if (repeats.isEmpty()) createStall()
    }

    /** Fixed when posting starts, so walking off mid-question does not move the stall. */
    private var postingAt: Spot? = null

    fun answerRepeat(same: Boolean) {
        val asked = repeats.firstOrNull() ?: return
        if (same) {
            update(asked.id) { it.copy(reviews = it.reviews + draftReview()) }
            finish(asked.id)
        } else {
            repeats = repeats.drop(1)
            if (repeats.isEmpty()) createStall()
        }
    }

    fun cancelRepeat() { repeats = emptyList() }

    fun comment(stallId: Int, text: String) {
        val name = user ?: return
        if (text.isBlank()) return
        update(stallId) { it.copy(comments = it.comments + Comment(name, text.trim())) }
    }

    fun requestRemoval(stallId: Int) {
        if (user != null) update(stallId) { it.copy(removalRequested = true) }
    }

    private fun createStall() {
        val food = draft.food ?: return
        val spot = postingAt ?: return
        val id = (stalls.maxOfOrNull { it.id } ?: 0) + 1
        stalls = stalls + Stall(
            id = id,
            name = draft.name.trim().ifEmpty { "${food.label} stall" },
            food = food,
            spot = spot,
            addedBy = user.orEmpty(),
            status = Status.Unverified,
            reviews = listOf(draftReview()),
        )
        finish(id)
    }

    private fun draftReview() = Review(
        author = user.orEmpty(),
        text = draft.review.trim(),
        price = draft.price.toInt(),
        quantity = draft.quantity.toInt(),
        photo = draft.photo,
    )

    private fun finish(stallId: Int) {
        draft = Draft()
        showMissing = false
        repeats = emptyList()
        screen = Screen.Detail(stallId, from = Screen.Map)
    }

    private fun update(id: Int, change: (Stall) -> Stall) {
        stalls = stalls.map { if (it.id == id) change(it) else it }
    }
}
