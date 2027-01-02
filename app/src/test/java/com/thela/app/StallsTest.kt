package com.thela.app

import android.graphics.Bitmap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StallsTest {
    private val stalls = sampleStalls()

    @Test fun noFilterShowsEverythingNearestFirst() {
        val shown = stalls.matching(null, "", Bengaluru)
        assertEquals(stalls.size, shown.size)
        assertEquals("Raju golgappa", shown.first().name)
    }

    @Test fun choosingOrTypingADishShowsOnlyThatDish() {
        assertEquals(setOf(Food.Momos), stalls.matching(Food.Momos, "", Bengaluru).map { it.food }.toSet())
        assertEquals(setOf(Food.Momos), stalls.matching(null, " momo ", Bengaluru).map { it.food }.toSet())
        assertTrue(stalls.matching(null, "biryani", Bengaluru).isEmpty())
    }

    @Test fun repeatsNeedTheSameFoodInsideTheCircle() {
        assertEquals(listOf(1), stalls.possibleRepeats(Food.Golgappa, Bengaluru).map { it.id })
        assertTrue(stalls.possibleRepeats(Food.Momos, Bengaluru).isEmpty())
        assertTrue(stalls.possibleRepeats(Food.Golgappa, Bengaluru.offset(200.0, 200.0)).isEmpty())
    }

    @Test fun ownPhotosAndPostsWithoutPhotosDoNotConfirmAStall() {
        fun review(who: String, photo: Boolean) = Review(who, "ok", 30, 6, hasPhoto = photo)
        val stall = stalls[1].copy(
            addedBy = "Dev",
            reviews = listOf(review("Dev", true), review("Dev", true), review("Asha", true), review("Asha", true), review("Ravi", false)),
        )
        assertEquals(1, stall.confirmations)
    }

    @Test fun addingNeedsSignInButLookingDoesNot() {
        val app = ThelaViewModel()
        app.go(Screen.Detail(1, from = Screen.Map))
        assertTrue(app.screen is Screen.Detail)
        app.back()
        app.goSignedIn(Screen.Add)
        assertTrue(app.screen is Screen.SignIn)
        app.signIn("  ")
        assertTrue(app.screen is Screen.SignIn)
        app.signIn("Asha")
        assertEquals(Screen.Add, app.screen)
    }

    @Test fun incompletePostAddsNothingAndKeepsTheDraft() {
        val app = ThelaViewModel()
        app.signIn("Asha")
        app.draft = Draft(food = Food.Momos, price = "0", quantity = "6", review = "Nice")
        app.post()
        assertEquals(listOf("photo", "price"), app.draft.missing)
        assertTrue(app.showMissing)
        assertEquals(5, app.stalls.size)
        assertFalse(app.draft.review.isEmpty())
    }

    @Test fun commentsAndRemovalNeedSignIn() {
        val app = ThelaViewModel()
        app.comment(2, "Hi")
        app.requestRemoval(2)
        assertTrue(app.stalls[1].comments.isEmpty())
        assertFalse(app.stalls[1].removalRequested)
        app.signIn("Asha")
        app.comment(2, "Hi")
        app.requestRemoval(2)
        assertEquals(1, app.stalls[1].comments.size)
        assertTrue(app.stalls[1].removalRequested)
    }

    /** Plain unit tests cannot take a real photo, so this makes an empty one. */
    private fun fakePhoto(): Bitmap {
        val field = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe").apply { isAccessible = true }
        val unsafe = field.get(null)
        return unsafe.javaClass.getMethod("allocateInstance", Class::class.java).invoke(unsafe, Bitmap::class.java) as Bitmap
    }

    private fun readyToPost(food: Food) = ThelaViewModel().apply {
        signIn("Asha")
        located(Fix(Bengaluru, 10f))
        draft = Draft(fakePhoto(), food, "40", "8", "Very good")
    }

    @Test fun aNewFoodHereAddsAnUnverifiedStallWithoutAsking() {
        val app = readyToPost(Food.Momos)
        app.post()
        assertTrue(app.repeats.isEmpty())
        assertEquals(6, app.stalls.size)
        assertEquals("Momos stall", app.stalls.last().name)
        assertEquals(Status.Unverified, app.stalls.last().status)
        assertEquals(Draft(), app.draft)
        assertEquals(Screen.Detail(app.stalls.last().id, Screen.Map), app.screen)
    }

    @Test fun yesAddsTheReviewToTheExistingStall() {
        val app = readyToPost(Food.Golgappa)
        app.post()
        assertEquals(5, app.stalls.size)
        assertEquals(1, app.repeats.first().id)
        app.answerRepeat(same = true)
        assertEquals(5, app.stalls.size)
        assertEquals("Asha", app.stalls.first().latest.author)
        assertEquals(4, app.stalls.first().reviews.size)
    }

    @Test fun noAddsASeparateStall() {
        val app = readyToPost(Food.Golgappa)
        app.post()
        app.answerRepeat(same = false)
        assertEquals(6, app.stalls.size)
        assertEquals(3, app.stalls.first().reviews.size)
    }

    @Test fun closingTheQuestionAddsNothingAndKeepsTheDraft() {
        val app = readyToPost(Food.Golgappa)
        app.post()
        app.cancelRepeat()
        assertEquals(5, app.stalls.size)
        assertEquals("Very good", app.draft.review)
    }

    @Test fun distancesMatchTheMetresMoved() {
        assertEquals(100.0, Bengaluru.distanceTo(Bengaluru.offset(100.0, 0.0)), 0.5)
        assertEquals(500.0, Bengaluru.distanceTo(Bengaluru.offset(300.0, -400.0)), 1.0)
        assertTrue(Bengaluru.circle(50.0).all { kotlin.math.abs(it.distanceTo(Bengaluru) - 50.0) < 0.5 })
        assertEquals(Bengaluru.circle(50.0).first(), Bengaluru.circle(50.0).last())
    }

    @Test fun distanceIsOnlyShownWhenLocationIsKnown() {
        val stall = stalls[1]
        assertEquals("Distance unknown", distanceText(stall, null))
        assertEquals("About 170 m away", distanceText(stall, Bengaluru))
        assertEquals("About 2.0 km away", distanceText(stall, stall.spot.offset(2000.0, 0.0)))
    }

    @Test fun postingNeedsAnExactLocation() {
        val app = readyToPost(Food.Momos)
        app.located(Fix(Bengaluru, 900f))
        app.post()
        assertEquals(5, app.stalls.size)
        assertTrue(app.showMissing)
        app.located(Fix(Bengaluru, 20f))
        app.post()
        assertEquals(6, app.stalls.size)
    }

    @Test fun aRoughFirstFixIsCorrectedByTheFirstExactOne() {
        val app = ThelaViewModel()
        val home = Spot(13.1, 77.6)
        app.located(Fix(home.offset(500.0, 0.0), 800f))
        app.located(Fix(home, 15f))
        assertTrue(app.stalls.first().spot.distanceTo(home) < 50)
        assertEquals(home, app.mapView.centre)
    }

    @Test fun laterFixesDoNotMoveTheSamplesOrTheMap() {
        val app = ThelaViewModel()
        val home = Spot(13.1, 77.6)
        app.located(Fix(home, 10f))
        assertTrue(app.stalls.first().spot.distanceTo(home) < 50)
        assertEquals(home, app.mapView.centre)
        app.located(Fix(home.offset(5000.0, 0.0), 10f))
        assertTrue(app.stalls.first().spot.distanceTo(home) < 50)
        assertEquals(home, app.mapView.centre)
    }

    @Test fun walkingDuringTheQuestionDoesNotMoveTheNewStall() {
        val app = readyToPost(Food.Golgappa)
        app.post()
        app.located(Fix(Bengaluru.offset(300.0, 0.0), 10f))
        app.answerRepeat(same = false)
        assertEquals(Bengaluru, app.stalls.last().spot)
    }
}
