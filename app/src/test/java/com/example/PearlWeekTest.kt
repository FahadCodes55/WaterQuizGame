package com.example

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.audio.SeaVideoPlayerController
import com.example.audio.SeaVideoPlayerHandle
import com.example.audio.SeaVideoPlayerListener
import com.example.data.model.AquariumCatalog
import com.example.data.model.MathLevel
import com.example.data.repository.GameProgressRepository
import com.example.ui.theme.BubbleDiverQuizTheme
import com.example.ui.viewmodel.GameScreenState
import com.example.ui.viewmodel.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

private class PearlTestVideoHandle : SeaVideoPlayerHandle {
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
class PearlWeekTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun appContext(): Application = ApplicationProvider.getApplicationContext()

    private fun advanceMainLooper(ms: Long) {
        shadowOf(Looper.getMainLooper()).idleFor(ms, TimeUnit.MILLISECONDS)
    }

    private fun noOpVideoController(ctx: Context): SeaVideoPlayerController {
        return SeaVideoPlayerController(
            context = ctx,
            rawResId = R.raw.sea_loop,
            fallbackDrawableRes = R.drawable.background,
            playerFactory = { PearlTestVideoHandle() },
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

    private fun winCurrentRound(vm: GameViewModel) {
        repeat(8) {
            vm.onQuestionBubbleAppeared()
            vm.onCharacterSettled()
            val q = vm.uiState.value.currentQuestion!!
            vm.onAnswerClicked(q.correctIndex)
            advanceMainLooper(750L)
        }
        vm.onRoundWinSwimUpCompleted()
        advanceMainLooper(300L)
    }

    private fun loseCurrentRound(vm: GameViewModel) {
        repeat(3) {
            vm.onQuestionBubbleAppeared()
            vm.onCharacterSettled()
            val q = vm.uiState.value.currentQuestion!!
            val wrongIdx = (0..3).first { it != q.correctIndex }
            vm.onAnswerClicked(wrongIdx)
            advanceMainLooper(1700L)
        }
    }

    @Test
    fun pearlAndDailyFriendAddedOncePerDay_andOpeningAppOrExitingMidRoundDoesNotCount() {
        val ctx = appContext()
        val vm = GameViewModel(ctx) { "2026-12-02" } // Wednesday (index 2)

        // Opening app alone does NOT count
        assertEquals(0, vm.uiState.value.pearlWeekState.pearlsThisWeek)
        assertEquals(0, vm.uiState.value.pearlWeekState.totalDaysPlayed)
        assertEquals(2, vm.uiState.value.pearlWeekState.todayDayIndex)
        assertTrue(vm.uiState.value.unlockedAquariumFriendIds.isEmpty())
        assertFalse(vm.uiState.value.hasTodayFriendArrived)

        // Daily gift or incomplete mid-round exit does NOT count
        vm.claimDailyGift()
        vm.startMathLevel(MathLevel.BEGINNER)
        vm.onQuestionBubbleAppeared()
        vm.onCharacterSettled()
        val firstQ = vm.uiState.value.currentQuestion!!
        vm.onAnswerClicked(firstQ.correctIndex)
        advanceMainLooper(700L)
        vm.returnToHome()

        assertEquals(0, vm.uiState.value.pearlWeekState.pearlsThisWeek)
        assertEquals(0, vm.uiState.value.pearlWeekState.totalDaysPlayed)
        assertTrue(vm.uiState.value.unlockedAquariumFriendIds.isEmpty())

        // First completed round awards 1 pearl on Wednesday AND 1 daily friend
        vm.startMathLevel(MathLevel.BEGINNER)
        winCurrentRound(vm)
        assertTrue(vm.uiState.value.screen is GameScreenState.RoundComplete)
        assertEquals(1, vm.uiState.value.pearlWeekState.pearlsThisWeek)
        assertEquals(1, vm.uiState.value.pearlWeekState.totalDaysPlayed)
        assertEquals(2, vm.uiState.value.pendingPearlPopDayIndex)
        assertEquals(1, vm.uiState.value.unlockedAquariumFriendIds.size)
        assertTrue(vm.uiState.value.hasTodayFriendArrived)
        assertEquals(1, vm.uiState.value.pendingAquariumReveals.size)

        // Completing a second round on the SAME day adds neither another pearl nor another friend
        vm.dismissCurrentReveal()
        vm.returnToHome()
        vm.startMathLevel(MathLevel.BEGINNER)
        winCurrentRound(vm)
        assertEquals(1, vm.uiState.value.pearlWeekState.pearlsThisWeek)
        assertEquals(1, vm.uiState.value.pearlWeekState.totalDaysPlayed)
        assertEquals(1, vm.uiState.value.unlockedAquariumFriendIds.size)
        assertTrue(vm.uiState.value.pendingAquariumReveals.isEmpty())
    }

    @Test
    fun completingRound_winOrLose_addsRightMonToSunSlot() {
        val ctx = appContext()

        val expectedSlots = listOf(
            "2026-11-30" to 0, // Mon
            "2026-12-01" to 1, // Tue
            "2026-12-02" to 2, // Wed
            "2026-12-03" to 3, // Thu
            "2026-12-04" to 4, // Fri
            "2026-12-05" to 5, // Sat
            "2026-12-06" to 6  // Sun
        )
        for ((date, expectedIdx) in expectedSlots) {
            val parsed = GameProgressRepository.weekStartAndDayIndex(date)!!
            assertEquals("2026-11-30", parsed.first)
            assertEquals(expectedIdx, parsed.second)
        }

        // Win on Monday -> slot 0 + 1 friend
        val monVm = GameViewModel(ctx) { "2026-11-30" }
        monVm.startMathLevel(MathLevel.BEGINNER)
        winCurrentRound(monVm)
        assertTrue(monVm.uiState.value.pearlWeekState.dayPearls[0])
        assertEquals(1, monVm.uiState.value.pearlWeekState.totalDaysPlayed)
        assertEquals(1, monVm.uiState.value.unlockedAquariumFriendIds.size)

        // Lose on Thursday -> slot 3 also gets a pearl + 2nd distinct daily friend!
        val thuVm = GameViewModel(ctx) { "2026-12-03" }
        thuVm.startMathLevel(MathLevel.BEGINNER)
        loseCurrentRound(thuVm)
        assertEquals(GameScreenState.GameOver, thuVm.uiState.value.screen)
        assertEquals(2, thuVm.uiState.value.pearlWeekState.pearlsThisWeek)
        assertEquals(2, thuVm.uiState.value.pearlWeekState.totalDaysPlayed)
        assertEquals(2, thuVm.uiState.value.unlockedAquariumFriendIds.size)
        assertEquals(
            listOf(true, false, false, true, false, false, false),
            thuVm.uiState.value.pearlWeekState.dayPearls
        )
    }

    @Test
    fun seventhPearl_unlocksPearlCrownFishOnce_andNewWeekResetsCardButNotTotal() {
        val ctx = appContext()
        val repo = GameProgressRepository(ctx)

        // Stars alone never unlock Pearl Crown Fish or aquarium friends
        repo.addStars(200)
        assertTrue(repo.getUnlockedAquariumFriendIds().isEmpty())

        // Days 1..6 (Mon..Sat)
        val firstSixDays = listOf(
            "2026-11-30", "2026-12-01", "2026-12-02",
            "2026-12-03", "2026-12-04", "2026-12-05"
        )
        for ((idx, day) in firstSixDays.withIndex()) {
            val res = repo.recordRoundCompletedRewards(day)
            assertTrue(res.pearlWeekResult.pearlAddedToday)
            assertNotNull(res.newlyUnlockedDailyFriend)
            assertFalse("Partial week must not unlock Pearl Crown Fish", res.pearlWeekResult.newlyUnlockedPearlCrownFish)
            assertFalse(AquariumCatalog.PEARL_CROWN_FISH_ID in res.unlockedFriendIds)
            assertEquals(idx + 1, res.unlockedFriendIds.size)
        }
        assertEquals(6, repo.getPearlWeekState("2026-12-05").pearlsThisWeek)
        assertEquals(6, repo.getPearlWeekState("2026-12-05").totalDaysPlayed)

        // Day 7 (Sunday 2026-12-06) via GameViewModel unlocks Pearl Crown Fish + 7th daily friend
        val sunVm = GameViewModel(ctx) { "2026-12-06" }
        sunVm.startMathLevel(MathLevel.BEGINNER)
        loseCurrentRound(sunVm)

        assertEquals(7, sunVm.uiState.value.pearlWeekState.pearlsThisWeek)
        assertEquals(7, sunVm.uiState.value.pearlWeekState.totalDaysPlayed)
        assertTrue(AquariumCatalog.PEARL_CROWN_FISH_ID in sunVm.uiState.value.unlockedAquariumFriendIds)
        assertTrue(
            sunVm.uiState.value.pendingAquariumReveals.any {
                it.isPearlCrownCelebration && it.friend.id == AquariumCatalog.PEARL_CROWN_FISH_ID
            }
        )

        // Playing again on Sunday does NOT re-unlock Pearl Crown Fish or another friend
        sunVm.dismissCurrentReveal()
        sunVm.dismissCurrentReveal()
        sunVm.retryRound()
        winCurrentRound(sunVm)
        assertTrue(sunVm.uiState.value.pendingAquariumReveals.isEmpty())

        // New week (Monday 2026-12-07) resets the 7-day card to 0, keeps totalDaysPlayed and all unlocked friends!
        val nextWeekVm = GameViewModel(ctx) { "2026-12-07" }
        assertEquals(0, nextWeekVm.uiState.value.pearlWeekState.pearlsThisWeek)
        assertEquals(List(7) { false }, nextWeekVm.uiState.value.pearlWeekState.dayPearls)
        assertEquals(0, nextWeekVm.uiState.value.pearlWeekState.todayDayIndex)
        assertEquals(7, nextWeekVm.uiState.value.pearlWeekState.totalDaysPlayed)
        assertTrue(AquariumCatalog.PEARL_CROWN_FISH_ID in nextWeekVm.uiState.value.unlockedAquariumFriendIds)
        assertEquals(8, nextWeekVm.uiState.value.unlockedAquariumFriendIds.size) // 7 daily + 1 Pearl Crown Fish

        // Completing all 7 days in week 2 does NOT re-unlock Pearl Crown Fish a second time
        val week2Days = listOf(
            "2026-12-07", "2026-12-08", "2026-12-09",
            "2026-12-10", "2026-12-11", "2026-12-12", "2026-12-13"
        )
        for (day in week2Days) {
            val res = repo.recordRoundCompletedRewards(day)
            assertFalse("Pearl Crown Fish should unlock only once", res.pearlWeekResult.newlyUnlockedPearlCrownFish)
        }
        assertEquals(14, repo.getPearlWeekState("2026-12-13").totalDaysPlayed)
        // 12 daily friends + 1 Pearl Crown Fish = 13 total
        assertEquals(13, repo.getUnlockedAquariumFriendIds().size)
    }

    @Test
    fun backwardDeviceDate_neverRemovesOrAddsPearlsOrFriends() {
        val ctx = appContext()
        val repo = GameProgressRepository(ctx)

        repo.recordRoundCompletedRewards("2026-11-30") // Mon
        repo.recordRoundCompletedRewards("2026-12-01") // Tue
        repo.recordRoundCompletedRewards("2026-12-02") // Wed
        val friendsAfterWed = repo.getUnlockedAquariumFriendIds()
        assertEquals(3, friendsAfterWed.size)

        // Backward within same week -> Wed's pearl remains intact and no friend added on backward date
        val sameWeekBack = repo.getPearlWeekState("2026-12-01")
        assertEquals(3, sameWeekBack.pearlsThisWeek)
        assertEquals(listOf(true, true, true, false, false, false, false), sameWeekBack.dayPearls)
        assertEquals(3, sameWeekBack.totalDaysPlayed)

        val sameWeekPlayBack = repo.recordRoundCompletedRewards("2026-12-01")
        assertNull(sameWeekPlayBack.newlyUnlockedDailyFriend)
        assertEquals(friendsAfterWed, sameWeekPlayBack.unlockedFriendIds)

        // Backward into an earlier week -> does NOT clear saved week's pearls or add friends!
        val prevWeekBack = repo.getPearlWeekState("2026-11-26")
        assertEquals(3, prevWeekBack.pearlsThisWeek)
        assertEquals(listOf(true, true, true, false, false, false, false), prevWeekBack.dayPearls)
        assertEquals(3, prevWeekBack.totalDaysPlayed)

        val prevWeekPlay = repo.recordRoundCompletedRewards("2026-11-26")
        assertEquals(3, prevWeekPlay.stateOrPearlsCount())
        assertNull(prevWeekPlay.newlyUnlockedDailyFriend)
        assertEquals(friendsAfterWed, prevWeekPlay.unlockedFriendIds)
    }

    private fun com.example.data.model.RoundRewardsResult.stateOrPearlsCount(): Int =
        pearlWeekResult.state.pearlsThisWeek

    @Test
    fun homeScreen_rendersCompactRedesignedPearlWeekCard_pearlPopAndCrownCelebration() {
        val ctx = appContext()
        val repo = GameProgressRepository(ctx)
        // Pre-seed Mon..Sat (6 pearls) in week 2026-11-30
        listOf(
            "2026-11-30", "2026-12-01", "2026-12-02",
            "2026-12-03", "2026-12-04", "2026-12-05"
        ).forEach { repo.recordRoundCompletedRewards(it) }

        val sunVm = GameViewModel(ctx) { "2026-12-06" } // Sunday (index 6)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                BubbleDiverApp(
                    viewModel = sunVm,
                    videoControllerFactory = ::noOpVideoController
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.waitForIdle()

        // Home shows compact Pearl Week card ("6/7", "Days played: 6", glowing today shell, golden crown on 7th)
        // and NO sticker book button!
        assertEquals(0, composeRule.onAllNodesWithTag("sticker_book_button").fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("pearl_week_card").assertIsDisplayed()
        val cardBounds = composeRule.onNodeWithTag("pearl_week_card").getUnclippedBoundsInRoot()
        val cardHeight = cardBounds.bottom - cardBounds.top
        assertTrue("Compact PearlWeekCard should stay compact (<= 82dp), was $cardHeight", cardHeight <= 82.dp)

        composeRule.onNodeWithTag("pearl_week_count", useUnmergedTree = true)
            .assertTextEquals("6/7")
        composeRule.onNodeWithTag("pearl_week_total_days", useUnmergedTree = true)
            .assertTextEquals("Days played: 6")
        composeRule.onNodeWithTag("pearl_slot_today_glow", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithTag("pearl_slot_7_crown", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithTag("pearl_slot_7_lock", useUnmergedTree = true)
            .assertIsDisplayed()

        // Verify earned pearl shell (slot 0) and empty today shell (slot 6) share identical size and vertical alignment
        val monPearlBounds = composeRule.onNodeWithTag("pearl_orb_0", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        val sunEmptyBounds = composeRule.onNodeWithTag("pearl_slot_empty_img_6", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertEquals(
            (monPearlBounds.right - monPearlBounds.left).value,
            (sunEmptyBounds.right - sunEmptyBounds.left).value,
            0.5f
        )
        assertEquals(
            (monPearlBounds.bottom - monPearlBounds.top).value,
            (sunEmptyBounds.bottom - sunEmptyBounds.top).value,
            0.5f
        )
        assertEquals(monPearlBounds.top.value, sunEmptyBounds.top.value, 0.5f)
        assertEquals(monPearlBounds.bottom.value, sunEmptyBounds.bottom.value, 0.5f)

        // Complete Sunday round -> reveal overlay appears for new friend + Pearl Crown Fish!
        composeRule.runOnUiThread {
            sunVm.startMathLevel(MathLevel.BEGINNER)
            winCurrentRound(sunVm)
        }
        composeRule.mainClock.advanceTimeBy(1150L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("friend_reveal_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("reveal_headline_text", useUnmergedTree = true)
            .assertTextContains("You found a new friend:", substring = true)

        // Dismiss first reveal -> shows Pearl Crown Fish celebration
        composeRule.onNodeWithTag("reveal_close_button").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("pearl_crown_celebration_text", useUnmergedTree = true)
            .assertTextContains("Pearl Crown Fish", substring = true)

        // Dismiss second reveal and return Home -> new pearl pops into Sunday's shell with burst, then settles
        composeRule.onNodeWithTag("reveal_close_button").performClick()
        composeRule.runOnUiThread {
            sunVm.returnToHome()
        }
        composeRule.mainClock.advanceTimeBy(180L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("pearl_pop_burst", useUnmergedTree = true).assertIsDisplayed()

        composeRule.mainClock.advanceTimeBy(900L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("pearl_week_count", useUnmergedTree = true)
            .assertTextEquals("7/7")
        composeRule.onNodeWithTag("pearl_week_total_days", useUnmergedTree = true)
            .assertTextEquals("Days played: 7")
        composeRule.onNodeWithTag("pearl_orb_6", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("pearl_slot_7_celebration", useUnmergedTree = true).assertIsDisplayed()
        assertEquals(
            0,
            composeRule.onAllNodesWithTag("pearl_slot_7_lock", useUnmergedTree = true)
                .fetchSemanticsNodes().size
        )
        assertEquals(
            0,
            composeRule.onAllNodesWithTag("pearl_slot_today_glow", useUnmergedTree = true)
                .fetchSemanticsNodes().size
        )
    }

    @Test
    fun pearlWeekCard_missingDrawablesFallbackToCanvasWithoutCrashing() {
        val state = com.example.data.model.PearlWeekState(
            weekStartDateKey = "2026-11-30",
            dayPearls = listOf(true, false, false, false, false, false, false),
            todayDayIndex = 1,
            totalDaysPlayed = 1
        )
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            BubbleDiverQuizTheme {
                com.example.ui.components.PearlWeekCard(
                    state = state,
                    isCompact = false,
                    emptyShellResId = 0,
                    pearlShellResId = 0,
                    crownFishResId = 0
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(250L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pearl_week_card").assertIsDisplayed()
        composeRule.onNodeWithTag("pearl_orb_0", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("pearl_slot_today_glow", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("pearl_slot_empty_img_1", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("pearl_slot_empty_img_2", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("pearl_slot_7_crown", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("pearl_slot_7_lock", useUnmergedTree = true).assertIsDisplayed()
    }
}
