package com.thela.app

import android.graphics.Bitmap
import kotlin.math.hypot
import kotlin.math.roundToInt

/** Radius of the area shown for each stall: a circle 100 m across (D05). */
const val STALL_RADIUS_M = 50f

/** Photos needed from other people before the admin can review a stall (F04). */
const val PHOTOS_NEEDED = 2

enum class Food(val label: String) {
    Golgappa("Golgappa"),
    Momos("Momos"),
    VadaPav("Vada pav"),
    Dosa("Dosa"),
    Chaat("Chaat"),
    Rolls("Rolls"),
    Other("Other"),
}

enum class Status(val label: String) {
    Unverified("Unverified"),
    Verified("Verified"),
    Occasional("Only here sometimes"),
}

/** Metres east and north of the user. Real coordinates replace this once a map is chosen. */
data class Spot(val east: Float, val north: Float) {
    fun distanceTo(other: Spot) = hypot(east - other.east, north - other.north)
}

val UserSpot = Spot(0f, 0f)

data class Review(
    val author: String,
    val text: String,
    val price: Int,
    val quantity: Int,
    val photo: Bitmap? = null,
    val hasPhoto: Boolean = photo != null,
)

data class Comment(val author: String, val text: String)

data class Stall(
    val id: Int,
    val name: String,
    val food: Food,
    val spot: Spot,
    val addedBy: String,
    val status: Status,
    val reviews: List<Review>,
    val comments: List<Comment> = emptyList(),
    val removalRequested: Boolean = false,
) {
    /** The newest review sets the price people see first. */
    val latest get() = reviews.last()

    /** People other than whoever added the stall who have posted a photo of it. */
    val confirmations get() =
        reviews.filter { it.hasPhoto && it.author != addedBy }.distinctBy { it.author }.size
}

fun priceText(price: Int, quantity: Int) = "₹$price for $quantity"

fun distanceText(stall: Stall): String {
    val metres = stall.spot.distanceTo(UserSpot)
    return if (metres <= STALL_RADIUS_M) "Around you" else "About ${(metres / 10).roundToInt() * 10} m away"
}

/** Stalls that match the chosen dish and the search text, nearest first. */
fun List<Stall>.matching(food: Food?, query: String): List<Stall> {
    val words = query.trim()
    return filter { food == null || it.food == food }
        .filter { words.isEmpty() || it.food.label.contains(words, true) || it.name.contains(words, true) }
        .sortedBy { it.spot.distanceTo(UserSpot) }
}

/** Stalls that might be the one being posted: same food, and [spot] is inside their circle (D08). */
fun List<Stall>.possibleRepeats(food: Food, spot: Spot): List<Stall> =
    filter { it.food == food && it.spot.distanceTo(spot) <= STALL_RADIUS_M }
        .sortedBy { it.spot.distanceTo(spot) }

fun sampleStalls() = listOf(
    Stall(
        1, "Raju golgappa", Food.Golgappa, Spot(22f, 26f), "Ananya", Status.Verified,
        listOf(
            Review("Ananya", "Crisp puris and the pani is properly spicy.", 30, 6, hasPhoto = true),
            Review("Kabir", "Ask for extra meetha. He fills them fast.", 30, 6, hasPhoto = true),
            Review("Meera", "Busy after 6, but the line moves.", 30, 6, hasPhoto = true),
        ),
        listOf(Comment("Kabir", "He gives one extra puri at the end.")),
    ),
    Stall(
        2, "Steam momos", Food.Momos, Spot(-140f, 95f), "Dev", Status.Unverified,
        listOf(Review("Dev", "Soft, hot and cheap. The red chutney is the best part.", 50, 8, hasPhoto = true)),
    ),
    Stall(
        3, "Vada pav corner", Food.VadaPav, Spot(165f, 60f), "Meera", Status.Verified,
        listOf(
            Review("Meera", "Good garlic chutney and fresh pav.", 25, 1, hasPhoto = true),
            Review("Ananya", "One is enough for a snack.", 25, 1, hasPhoto = true),
            Review("Dev", "Best when the vada is just out.", 25, 1, hasPhoto = true),
        ),
    ),
    Stall(
        4, "Evening dosa cart", Food.Dosa, Spot(-95f, -165f), "Kabir", Status.Occasional,
        listOf(Review("Kabir", "Thin, crisp and lots of butter.", 60, 1, hasPhoto = true)),
        listOf(Comment("Meera", "Was not there on Monday.")),
    ),
    Stall(
        5, "Chaat bandi", Food.Chaat, Spot(120f, -120f), "Dev", Status.Unverified,
        listOf(
            Review("Dev", "Sev puri is great. Bhel is okay.", 40, 1, hasPhoto = true),
            Review("Ananya", "Went twice this week.", 40, 1, hasPhoto = true),
        ),
        listOf(Comment("Kabir", "It is ₹45 now.")),
    ),
)
