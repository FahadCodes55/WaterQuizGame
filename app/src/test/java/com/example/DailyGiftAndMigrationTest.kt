package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.audio.SeaVideoPlayerController
import com.example.audio.SeaVideoPlayerHandle
import com.example.audio.SeaVideoPlayerListener
import com.example.data.model.AquariumCatalog
import com.example.data.repository.GameProgressRepository
import com.example.ui.theme.BubbleDiverQuizTheme
import com.example.ui.viewmodel.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class DailyGiftTestVideoHandle : SeaVideoPlayerHandle {
    override fun setMediaUri(uri: android.net.Uri) = Unit
    override fun prepare() = Unit
    override fun play() = Unit
    override fun pause() = Unit
    override fun stopAndClear() = Unit
    override fun setVolume(volume: Float) = Unit
    override fun setRepeatMode(repeatMode: Int) = Unit
    override fun setGameAudioAttributesNoFocus() = Unit
    override fun addListener(listener: SeaVideoPlayerListener) = Unit
    override fun removeListener(listener: SeaVideoPlayerListener) = Unit
    override fun attachToPlayerView(playerView: androidx.media3.ui.PlayerView?) = Unit
    override fun detachFromPlayerView(playerView: androidx.media3.ui.PlayerView?) = Unit
    override fun release() = Unit
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class DailyGiftAndMigrationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun appContext(): Application = ApplicationProvider.getApplicationContext()

    private fun noOpVideoController(ctx: Context): SeaVideoPlayerController {
        return SeaVideoPlayerController(
            context = ctx,
            rawResId = R.raw.sea_loop,
            fallbackDrawableRes = R.drawable.background,
            playerFactory = { DailyGiftTestVideoHandle() },
            rawAvailabilityChecker = { _, _ -> false }
        )
    }

    @Before
    fun clearPrefs() {
        val ctx = appContext()
        ctx.getSharedPreferences("coral_climb_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("bubble_diver_quiz_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        GameProgressRepository(ctx).setTutorialSeen(true)
    }

    @Test
    fun legacyStickersMigrateToAquariumFriends_andAddingStarsNeverUnlocksStickersOrFriends() {
        val ctx = appContext()
        ctx.getSharedPreferences("coral_climb_prefs", Context.MODE_PRIVATE).edit()
            .putStringSet(
                "key_unlocked_stickers",
                setOf("seahorse", "treasure_chest", "pearl_crown_fish")
            )
            .commit()

        val repo = GameProgressRepository(ctx)
        val migrated = repo.getUnlockedAquariumFriendIds()
        assertTrue("seahorse" in migrated)
        assertTrue(AquariumCatalog.TEACHER_DOLPHIN_ID in migrated)
        assertTrue(AquariumCatalog.PEARL_CROWN_FISH_ID in migrated)
        assertFalse("treasure_chest" in migrated)

        // Adding 150 stars does NOT unlock any new aquarium friends (star milestones removed)
        repo.addStars(150)
        assertEquals(migrated, repo.getUnlockedAquariumFriendIds())
    }

    @Test
    fun dailyGift_grantsOneStarOncePerDay_andStickerBookIsRemovedFromHome() {
        val ctx = appContext()
        val vmDay1 = GameViewModel(ctx) { "2026-12-02" }

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                BubbleDiverApp(
                    viewModel = vmDay1,
                    videoControllerFactory = ::noOpVideoController
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(150L)

        // Sticker book button is gone, star counter + aquarium + settings + sound remain
        assertEquals(0, composeRule.onAllNodesWithTag("sticker_book_button").fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("total_stars_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("aquarium_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_button").assertIsDisplayed()
        composeRule.onNodeWithTag("mute_button").assertIsDisplayed()
        composeRule.onNodeWithTag("daily_gift_bubble").assertIsDisplayed()

        // Tap daily gift once -> +1 star, bubble hides
        composeRule.onNodeWithTag("daily_gift_bubble").performClick()
        composeRule.mainClock.advanceTimeBy(250L)
        assertEquals(1, vmDay1.uiState.value.totalStars)
        assertFalse(vmDay1.uiState.value.isDailyGiftAvailable)
        assertEquals(0, composeRule.onAllNodesWithTag("daily_gift_bubble").fetchSemanticsNodes().size)

        // Re-launching same day keeps gift claimed
        val vmSameDay = GameViewModel(ctx) { "2026-12-02" }
        assertFalse(vmSameDay.uiState.value.isDailyGiftAvailable)

        // Next calendar day makes gift available again
        val vmNextDay = GameViewModel(ctx) { "2026-12-03" }
        assertTrue(vmNextDay.uiState.value.isDailyGiftAvailable)
    }

    @Test
    fun stickerBookClassesAreRemovedFromBuild() {
        val removedStickerBook = runCatching {
            Class.forName("com.example.ui.screens.StickerBookScreenKt")
        }.isFailure
        val removedStickerCatalog = runCatching {
            Class.forName("com.example.data.model.StickerCatalog")
        }.isFailure
        assertTrue("StickerBookScreenKt must be removed", removedStickerBook)
        assertTrue("StickerCatalog must be removed", removedStickerCatalog)
    }
}
