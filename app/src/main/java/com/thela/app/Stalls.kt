package com.thela.app

import android.graphics.Bitmap
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Radius of the area shown for each stall: a circle 100 m across (D05). */
const val STALL_RADIUS_M = 50.0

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

private const val EARTH_RADIUS_M = 6_371_000.0

/** A place on the map, in degrees. */
data class Spot(val lat: Double, val lon: Double) {
    /** Distance in metres. */
    fun distanceTo(other: Spot): Double {
        val dLat = Math.toRadians(other.lat - lat) / 2
        val dLon = Math.toRadians(other.lon - lon) / 2
        val h = sin(dLat) * sin(dLat) +
            cos(Math.toRadians(lat)) * cos(Math.toRadians(other.lat)) * sin(dLon) * sin(dLon)
        return 2 * EARTH_RADIUS_M * asin(sqrt(h))
    }

    /** The place this many metres to the east and north. */
    fun offset(east: Double, north: Double) = Spot(
        lat + Math.toDegrees(north / EARTH_RADIUS_M),
        lon + Math.toDegrees(east / (EARTH_RADIUS_M * cos(Math.toRadians(lat)))),
    )

    /** Points around the edge of a circle, first and last the same. */
    fun circle(radius: Double, points: Int = 48): List<Spot> =
        (0..points).map { val a = 2 * PI * (it % points) / points; offset(radius * cos(a), radius * sin(a)) }
}

/** Shown until the phone's location is known. */
val Bengaluru = Spot(12.9716, 77.5946)

/** Where the phone is, and how many metres off that could be. */
data class Fix(val spot: Spot, val accuracy: Float) {
    /** Good enough to put a stall in the right 100 m circle. */
    val exact get() = accuracy <= 50f
}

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

fun distanceText(stall: Stall, here: Spot?): String {
    val metres = stall.spot.distanceTo(here ?: return "Distance unknown")
    return when {
        metres <= STALL_RADIUS_M -> "Around you"
        metres < 995 -> "About ${(metres / 10).roundToInt() * 10} m away"
        else -> "About ${(metres / 100).roundToInt() / 10.0} km away"
    }
}

/** Stalls that match the chosen dish and the search text, nearest first. */
fun List<Stall>.matching(food: Food?, query: String, near: Spot): List<Stall> {
    val words = query.trim()
    return filter { food == null || it.food == food }
        .filter { words.isEmpty() || it.food.label.contains(words, true) || it.name.contains(words, true) }
        .sortedBy { it.spot.distanceTo(near) }
}

/** Stalls that might be the one being posted: same food, and [spot] is inside their circle (D08). */
fun List<Stall>.possibleRepeats(food: Food, spot: Spot): List<Stall> =
    filter { it.food == food && it.spot.distanceTo(spot) <= STALL_RADIUS_M }
        .sortedBy { it.spot.distanceTo(spot) }

/** Made-up stalls placed around [around]. They are not real places. */
fun sampleStalls(around: Spot = Bengaluru) = listOf(
    Stall(
        1, "Raju golgappa", Food.Golgappa, around.offset(22.0, 26.0), "Ananya", Status.Verified,
        listOf(
            Review("Ananya", "Crisp puris and the pani is properly spicy.", 30, 6, hasPhoto = true),
            Review("Kabir", "Ask for extra meetha. He fills them fast.", 30, 6, hasPhoto = true),
            Review("Meera", "Busy after 6, but the line moves.", 30, 6, hasPhoto = true),
        ),
        listOf(Comment("Kabir", "He gives one extra puri at the end.")),
    ),
    Stall(
        2, "Steam momos", Food.Momos, around.offset(-140.0, 95.0), "Dev", Status.Unverified,
        listOf(Review("Dev", "Soft, hot and cheap. The red chutney is the best part.", 50, 8, hasPhoto = true)),
    ),
    Stall(
        3, "Vada pav corner", Food.VadaPav, around.offset(165.0, 60.0), "Meera", Status.Verified,
        listOf(
            Review("Meera", "Good garlic chutney and fresh pav.", 25, 1, hasPhoto = true),
            Review("Ananya", "One is enough for a snack.", 25, 1, hasPhoto = true),
            Review("Dev", "Best when the vada is just out.", 25, 1, hasPhoto = true),
        ),
    ),
    Stall(
        4, "Evening dosa cart", Food.Dosa, around.offset(-95.0, -165.0), "Kabir", Status.Occasional,
        listOf(Review("Kabir", "Thin, crisp and lots of butter.", 60, 1, hasPhoto = true)),
        listOf(Comment("Meera", "Was not there on Monday.")),
    ),
    Stall(
        5, "Chaat bandi", Food.Chaat, around.offset(120.0, -120.0), "Dev", Status.Unverified,
        listOf(
            Review("Dev", "Sev puri is great. Bhel is okay.", 40, 1, hasPhoto = true),
            Review("Ananya", "Went twice this week.", 40, 1, hasPhoto = true),
        ),
        listOf(Comment("Kabir", "It is ₹45 now.")),
    ),
)
