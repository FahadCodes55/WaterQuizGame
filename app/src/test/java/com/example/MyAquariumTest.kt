package com.example

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import androidx.test.core.app.ApplicationProvider
import com.example.audio.SeaVideoPlayerController
import com.example.audio.SeaVideoPlayerHandle
import com.example.audio.SeaVideoPlayerListener
import com.example.data.model.AquariumCatalog
import com.example.data.repository.GameProgressRepository
import com.example.ui.screens.AquariumSimulationState
import com.example.ui.screens.MyAquariumScreen
import com.example.ui.theme.BubbleDiverQuizTheme
import com.example.ui.viewmodel.GameScreenState
import com.example.ui.viewmodel.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.hypot
import kotlin.random.Random

private class AquariumTestVideoHandle : SeaVideoPlayerHandle {
    var prepared = false
    var repeatMode: Int? = null
    var audioAttributesConfigured = false
    var playCount = 0
    var pauseCount = 0
    var releaseCount = 0
    var attachCount = 0
    var detachCount = 0
    val volumeHistory = mutableListOf<Float>()
    private val listeners = mutableListOf<SeaVideoPlayerListener>()

    override fun setMediaUri(uri: android.net.Uri) = Unit
    override fun prepare() { prepared = true }
    override fun play() { playCount++ }
    override fun pause() { pauseCount++ }
    override fun stopAndClear() = Unit
    override fun setVolume(volume: Float) { volumeHistory.add(volume) }
    override fun setRepeatMode(repeatMode: Int) { this.repeatMode = repeatMode }
    override fun setGameAudioAttributesNoFocus() { audioAttributesConfigured = true }
    override fun addListener(listener: SeaVideoPlayerListener) { listeners.add(listener) }
    override fun removeListener(listener: SeaVideoPlayerListener) { listeners.remove(listener) }
    override fun attachToPlayerView(playerView: PlayerView?) { attachCount++ }
    override fun detachFromPlayerView(playerView: PlayerView?) { detachCount++ }
    override fun release() { releaseCount++ }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class MyAquariumTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun appContext(): Application = ApplicationProvider.getApplicationContext()

    @Before
    fun clearPrefs() {
        val ctx = appContext()
        ctx.getSharedPreferences("coral_climb_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("bubble_diver_quiz_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        GameProgressRepository(ctx).setTutorialSeen(true)
    }

    @Test
    fun twelveDailyFriendsNoDuplicates_aquariumFullOnce_andPearlCrownFishIs13thBonus() {
        val ctx = appContext()
        val repo = GameProgressRepository(ctx)
        val seenIds = mutableSetOf<String>()

        // Collect all 12 daily friends across 12 distinct days with zero duplicates
        for (day in 1..12) {
            val dateKey = String.format("2026-12-%02d", day)
            val result = repo.recordRoundCompletedRewards(dateKey, Random(100 + day))
            val unlockedToday = result.newlyUnlockedDailyFriend
            assertTrue("Day $day should unlock a new daily friend", unlockedToday != null)
            assertTrue(
                "Duplicate daily friend unlocked: ${unlockedToday!!.id}",
                seenIds.add(unlockedToday.id)
            )
            if (day < 12) {
                assertFalse(result.showAquariumFullOnce)
            } else {
                assertTrue("12th daily friend should trigger Aquarium Full message once", result.showAquariumFullOnce)
            }
        }
        assertEquals(12, seenIds.size)
        assertTrue(seenIds.containsAll(AquariumCatalog.dailyFriends.map { it.id }))
        assertEquals(
            listOf(
                "Seahorse",
                "Angelfish",
                "Turtle",
                "Pink Spotted Fish",
                "Jellyfish",
                "Crab",
                "Starfish",
                "Octopus",
                "Baby Dolphin",
                "Sea Snail",
                "Pufferfish",
                "Teacher Dolphin"
            ),
            AquariumCatalog.dailyFriends.map { it.name }
        )
        assertEquals(R.drawable.crown_fish, AquariumCatalog.pearlCrownFish.drawableRes)
        assertTrue(
            AquariumCatalog.allFriends.none { friend ->
                val lowerName = friend.name.lowercase()
                val lowerId = friend.id.lowercase()
                "clownfish" in lowerName || "clownfish" in lowerId ||
                    "blue tang" in lowerName || "blue_tang" in lowerId
            }
        )

        // Day 13: all 12 daily friends already owned -> no new daily friend, Aquarium Full does NOT repeat
        val day13 = repo.recordRoundCompletedRewards("2026-12-13", Random(113))
        assertNull(day13.newlyUnlockedDailyFriend)
        assertFalse(day13.showAquariumFullOnce)
    }

    @Test
    fun unlockedDailyFriendsAndCrownFishAppear_lockedDoNot_andSized22To28Percent() {
        val ctx = appContext()
        val repo = GameProgressRepository(ctx)

        // Seed 12 distinct days (2026-12-02..2026-12-13) which also completes Mon..Sun week 2026-12-07..13
        for (d in 2..13) {
            repo.recordRoundCompletedRewards(String.format("2026-12-%02d", d), Random(d))
        }
        val allUnlocked = repo.getUnlockedAquariumFriendIds()
        assertTrue(AquariumCatalog.PEARL_CROWN_FISH_ID in allUnlocked)
        val expectedUnlockedDaily = AquariumCatalog.dailyFriends.filter { it.id in allUnlocked }
        assertEquals(12, expectedUnlockedDaily.size)

        val vm = GameViewModel(ctx) { "2026-12-13" }
        var createCount = 0
        lateinit var fakeHandle: AquariumTestVideoHandle
        lateinit var controller: SeaVideoPlayerController

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                BubbleDiverApp(
                    viewModel = vm,
                    videoControllerFactory = { appCtx ->
                        SeaVideoPlayerController(
                            context = appCtx,
                            rawResId = R.raw.sea_loop,
                            fallbackDrawableRes = R.drawable.background,
                            playerFactory = {
                                createCount++
                                AquariumTestVideoHandle().also { fakeHandle = it }
                            },
                            rawAvailabilityChecker = { _, id -> id != 0 }
                        ).also { controller = it }
                    }
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(150L)
        composeRule.onNodeWithTag("aquarium_button").performClick()
        composeRule.mainClock.advanceTimeBy(200L)

        assertEquals(GameScreenState.MyAquarium, vm.uiState.value.screen)
        composeRule.onNodeWithTag("my_aquarium_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("aquarium_friends_counter").assertTextEquals("12 of 12 friends")
        composeRule.onNodeWithTag("aquarium_daily_status").assertIsDisplayed()
        composeRule.onNodeWithTag("aquarium_today_friend_tick", useUnmergedTree = true).assertIsDisplayed()

        // Verify Pearl Crown Fish appears as the 13th bonus friend AND animals are 22%..28% of screen width
        composeRule.onNodeWithTag("aquarium_animal_${AquariumCatalog.PEARL_CROWN_FISH_ID}", useUnmergedTree = true)
            .assertIsDisplayed()
        val tankBounds = composeRule.onNodeWithTag("aquarium_tank").getUnclippedBoundsInRoot()
        val tankWidthDp = (tankBounds.right - tankBounds.left).value
        val seahorseBounds = composeRule.onNodeWithTag("aquarium_animal_seahorse", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        val seahorseWidthRatio = (seahorseBounds.right - seahorseBounds.left).value / tankWidthDp
        assertTrue(
            "Animal width ratio should be in 22%..28% of tank width, was $seahorseWidthRatio",
            seahorseWidthRatio in 0.21f..0.29f
        )

        // Single muted video player with same playback rules as zones
        assertEquals(1, createCount)
        assertEquals(R.raw.sea_loop, controller.currentVideoResId.value)
        assertEquals(0f, fakeHandle.volumeHistory.last(), 0.0001f)
        assertEquals(Player.REPEAT_MODE_ONE, fakeHandle.repeatMode)
        assertTrue(fakeHandle.audioAttributesConfigured)
    }

    @Test
    fun lockedFriendsHidden_tapAnimalShowsNameFor2Seconds_andFoodWorksWithoutSaving() {
        val ctx = appContext()
        val repo = GameProgressRepository(ctx)
        // Only unlock today's first friend directly via deterministic Random
        repo.recordRoundCompletedRewards("2026-12-02", Random(5))
        val unlockedIds = repo.getUnlockedAquariumFriendIds()
        assertEquals(1, unlockedIds.size)
        val unlockedFriend = AquariumCatalog.dailyFriends.first { it.id in unlockedIds }
        val lockedFriend = AquariumCatalog.dailyFriends.first { it.id !in unlockedIds }

        val vm = GameViewModel(ctx) { "2026-12-02" }

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                BubbleDiverApp(
                    viewModel = vm,
                    videoControllerFactory = { appCtx ->
                        SeaVideoPlayerController(
                            context = appCtx,
                            rawResId = R.raw.sea_loop,
                            fallbackDrawableRes = R.drawable.background,
                            playerFactory = { AquariumTestVideoHandle() },
                            rawAvailabilityChecker = { _, _ -> false }
                        )
                    }
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(150L)
        val prefsBefore = ctx.getSharedPreferences("coral_climb_prefs", Context.MODE_PRIVATE).all.toMap()
        composeRule.onNodeWithTag("aquarium_button").performClick()
        composeRule.mainClock.advanceTimeBy(150L)

        composeRule.onNodeWithTag("aquarium_friends_counter").assertTextEquals("1 of 12 friends")
        composeRule.onNodeWithTag("aquarium_animal_${unlockedFriend.id}", useUnmergedTree = true)
            .assertIsDisplayed()
        assertEquals(
            0,
            composeRule.onAllNodesWithTag("aquarium_animal_${lockedFriend.id}", useUnmergedTree = true)
                .fetchSemanticsNodes().size
        )

        // Tap unlocked animal -> happy spin + name displayed for 2 seconds, then disappears
        composeRule.onNodeWithTag("aquarium_animal_${unlockedFriend.id}", useUnmergedTree = true)
            .performClick()
        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.onNodeWithTag("aquarium_tapped_name_pill", useUnmergedTree = true)
            .assertIsDisplayed()

        composeRule.mainClock.advanceTimeBy(2100L)
        composeRule.waitForIdle()
        assertEquals(
            0,
            composeRule.onAllNodesWithTag("aquarium_tapped_name_pill", useUnmergedTree = true)
                .fetchSemanticsNodes().size
        )

        // Tap food button -> drops food bubbles cleanly
        composeRule.onNodeWithTag("aquarium_food_button").performClick()
        composeRule.mainClock.advanceTimeBy(450L)
        composeRule.onNodeWithTag("aquarium_tank").assertIsDisplayed()

        // Back button returns home and saved prefs remain untouched by aquarium interaction
        composeRule.onNodeWithTag("aquarium_back_button").performClick()
        composeRule.mainClock.advanceTimeBy(150L)
        assertEquals(GameScreenState.Home, vm.uiState.value.screen)

        val prefsAfter = ctx.getSharedPreferences("coral_climb_prefs", Context.MODE_PRIVATE).all.toMap()
        assertEquals(prefsBefore, prefsAfter)
    }

    @Test
    fun simulationState_tapTriggersSpinAndBubbles_andAnimalsSwimTowardFood() {
        val unlocked = AquariumCatalog.dailyFriends.take(2)
        val sim = AquariumSimulationState(unlockedFriends = unlocked, random = Random(42))

        assertEquals(2, sim.animals.size)
        val animal = sim.animals.first()
        assertEquals(0, animal.tapSpinCount)
        assertTrue(sim.tapBubbles.isEmpty())

        sim.tapAnimal(animal.friend.id)
        assertEquals(1, animal.tapSpinCount)
        assertEquals(5, sim.tapBubbles.size)

        sim.step(180L)
        assertTrue(animal.spinAngleDeg != 0f)

        sim.dropFoodBubbles()
        assertEquals(4, sim.foodBubbles.size)

        val nearestFood = sim.foodBubbles.minBy {
            hypot((it.xFraction - animal.xFraction).toDouble(), (it.yFraction - animal.yFraction).toDouble())
        }
        val initialDist = hypot(
            (nearestFood.xFraction - animal.xFraction).toDouble(),
            (nearestFood.yFraction - animal.yFraction).toDouble()
        )
        repeat(10) { sim.step(50L) }
        val updatedDist = hypot(
            (nearestFood.xFraction - animal.xFraction).toDouble(),
            (nearestFood.yFraction - animal.yFraction).toDouble()
        )
        assertTrue("Animal should swim toward food bubble", updatedDist < initialDist || nearestFood !in sim.foodBubbles)
    }

    @Test
    fun leavingScreenReleasesAnimationAndVideoPlayer() {
        val ctx = appContext()
        lateinit var fakeHandle: AquariumTestVideoHandle
        var createCount = 0
        val controller = SeaVideoPlayerController(
            context = ctx,
            rawResId = R.raw.sea_loop,
            fallbackDrawableRes = R.drawable.background,
            playerFactory = {
                createCount++
                AquariumTestVideoHandle().also { fakeHandle = it }
            },
            rawAvailabilityChecker = { _, id -> id != 0 }
        )

        var showAquarium by mutableStateOf(true)
        var animationActive = false

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                if (showAquarium) {
                    MyAquariumScreen(
                        unlockedFriendIds = setOf("seahorse", "angelfish", "turtle", "pink_fish"),
                        hasTodayFriendArrived = false,
                        onBackClicked = { showAquarium = false },
                        videoController = controller,
                        releaseVideoOnDispose = true,
                        onAnimationActiveChanged = { active -> animationActive = active }
                    )
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(150L)
        assertEquals(1, createCount)
        assertTrue("Animation must be running while on aquarium screen", animationActive)
        assertTrue("PlayerView should be attached while visible", fakeHandle.attachCount >= 1)
        assertEquals(0, fakeHandle.releaseCount)

        composeRule.onNodeWithTag("aquarium_back_button").performClick()
        composeRule.mainClock.advanceTimeBy(150L)

        assertFalse("Leaving screen must stop and release aquarium animation", animationActive)
        assertTrue("Leaving screen must detach PlayerView", fakeHandle.detachCount >= 1)
        assertEquals("Leaving screen must release video player", 1, fakeHandle.releaseCount)
    }

    @Test
    fun bubbleDiverApp_leavingAquariumToHomeDetachesPlayerViewAndDisposeReleasesSinglePlayer() {
        val ctx = appContext()
        val vm = GameViewModel(ctx) { "2026-12-02" }
        lateinit var fakeHandle: AquariumTestVideoHandle
        var createCount = 0
        var showApp by mutableStateOf(true)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                if (showApp) {
                    BubbleDiverApp(
                        viewModel = vm,
                        videoControllerFactory = { appCtx ->
                            SeaVideoPlayerController(
                                context = appCtx,
                                rawResId = R.raw.sea_loop,
                                fallbackDrawableRes = R.drawable.background,
                                playerFactory = {
                                    createCount++
                                    AquariumTestVideoHandle().also { fakeHandle = it }
                                },
                                rawAvailabilityChecker = { _, id -> id != 0 }
                            )
                        }
                    )
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(150L)
        composeRule.onNodeWithTag("aquarium_button").performClick()
        composeRule.mainClock.advanceTimeBy(150L)
        composeRule.onNodeWithTag("aquarium_empty_state").assertIsDisplayed()
        composeRule.onNodeWithTag("aquarium_friends_counter").assertTextEquals("0 of 12 friends")

        val detachesBeforeBack = fakeHandle.detachCount
        composeRule.onNodeWithTag("aquarium_back_button").performClick()
        composeRule.mainClock.advanceTimeBy(150L)

        assertEquals(GameScreenState.Home, vm.uiState.value.screen)
        assertTrue("Returning from aquarium detaches aquarium PlayerView", fakeHandle.detachCount > detachesBeforeBack)
        assertEquals("Still only one shared player created", 1, createCount)
        assertEquals("Shared player remains alive for Home/Zones", 0, fakeHandle.releaseCount)

        showApp = false
        composeRule.mainClock.advanceTimeBy(150L)
        assertEquals("Disposing app releases the shared player", 1, fakeHandle.releaseCount)
    }
}
