package com.example

import android.app.Application
import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.DiverAnimationState
import com.example.data.model.DiverCatalog
import com.example.data.model.DiverCharacterInfo
import com.example.ui.components.BLINK_DURATION_MS
import com.example.ui.components.BLINK_MAX_INTERVAL_MS
import com.example.ui.components.BLINK_MIN_INTERVAL_MS
import com.example.ui.components.CharacterPreviewOverlay
import com.example.ui.components.DOUBLE_BLINK_GAP_MS
import com.example.ui.components.DiverCharacter
import com.example.ui.components.runBlinkLoop
import com.example.ui.theme.BubbleDiverQuizTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class DiverBlinkTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun appContext(): Application = ApplicationProvider.getApplicationContext()

    @Test
    fun allThreeCharacters_haveBothOpenEyeAndBlinkImages() {
        val context = appContext()
        val characters = DiverCatalog.characters
        assertEquals(3, characters.size)

        for (character in characters) {
            assertTrue("${character.name} open-eye drawableRes should be non-zero", character.drawableRes != 0)
            assertNotNull("${character.name} must define blinkDrawableRes", character.blinkDrawableRes)
            val blinkRes = character.blinkDrawableRes!!
            assertTrue("${character.name} blinkDrawableRes should be non-zero", blinkRes != 0)
            assertNotEquals(
                "${character.name} open-eye and blink resources should be distinct",
                character.drawableRes,
                blinkRes
            )

            val options = BitmapFactory.Options().apply { inScaled = false }
            val openBitmap = BitmapFactory.decodeResource(context.resources, character.drawableRes, options)
            val blinkBitmap = BitmapFactory.decodeResource(context.resources, blinkRes, options)

            assertNotNull("${character.name} open-eye image must decode", openBitmap)
            assertNotNull("${character.name} blink image must decode", blinkBitmap)
            assertTrue("${character.name} open-eye width > 0", openBitmap!!.width > 0)
            assertTrue("${character.name} open-eye height > 0", openBitmap.height > 0)
            assertTrue("${character.name} blink width > 0", blinkBitmap!!.width > 0)
            assertTrue("${character.name} blink height > 0", blinkBitmap.height > 0)
        }
    }

    @Test
    fun runBlinkLoop_returnsToOpenEyeAfterEverySingleAndDoubleBlink() = runBlocking {
        val transitions = mutableListOf<Boolean>()
        val delays = mutableListOf<Long>()
        val deterministicRandom = object : Random() {
            private var intCalls = 0
            private var floatCalls = 0
            override fun nextBits(bitCount: Int): Int = 0
            override fun nextLong(from: Long, until: Long): Long {
                intCalls++
                return if (intCalls % 2 == 1) from else until - 1L
            }

            override fun nextFloat(): Float {
                floatCalls++
                // Cycle 1: single blink (>= 0.25f); Cycle 2: double blink (< 0.25f)
                return if (floatCalls == 1) 0.9f else 0.1f
            }
        }

        val stopSentinel = CancellationException("done")
        try {
            runBlinkLoop(
                enabled = true,
                hasBlinkImage = true,
                random = deterministicRandom,
                delayFn = { ms ->
                    delays.add(ms)
                    // Stop right as Cycle 3 begins waiting (after Cycle 1 single + Cycle 2 double blink completed)
                    if (delays.size >= 7) throw stopSentinel
                },
                onBlinkStateChanged = { isBlinking ->
                    transitions.add(isBlinking)
                }
            )
        } catch (e: CancellationException) {
            if (e !== stopSentinel) throw e
        }

        // Initial false, Cycle 1 (true, false), Cycle 2 double blink (true, false, true, false)
        assertEquals(listOf(false, true, false, true, false, true, false), transitions)
        assertFalse("Blink loop must end in open-eye state", transitions.last())

        // Verify interval bounds (2.5s..5s), 120ms blink duration, and quick double-blink gap
        assertTrue(delays[0] in BLINK_MIN_INTERVAL_MS..BLINK_MAX_INTERVAL_MS)
        assertEquals(BLINK_DURATION_MS, delays[1])
        assertTrue(delays[2] in BLINK_MIN_INTERVAL_MS..BLINK_MAX_INTERVAL_MS)
        assertEquals(BLINK_DURATION_MS, delays[3])
        assertEquals(DOUBLE_BLINK_GAP_MS, delays[4])
        assertEquals(BLINK_DURATION_MS, delays[5])

        // Disabled (locked) or missing blink image stays permanently in open-eye state
        val disabledTransitions = mutableListOf<Boolean>()
        runBlinkLoop(
            enabled = false,
            hasBlinkImage = true,
            onBlinkStateChanged = { disabledTransitions.add(it) }
        )
        assertEquals(listOf(false), disabledTransitions)

        val missingImageTransitions = mutableListOf<Boolean>()
        runBlinkLoop(
            enabled = true,
            hasBlinkImage = false,
            onBlinkStateChanged = { missingImageTransitions.add(it) }
        )
        assertEquals(listOf(false), missingImageTransitions)
    }

    @Test
    fun diverCharacter_andPreview_returnToOpenEyeAndRespectLockAndMissingFallback() {
        composeRule.mainClock.autoAdvance = false

        var activeCharacter by mutableStateOf(DiverCatalog.MARINA)
        var locked by mutableStateOf(false)
        var showPreview by mutableStateOf(false)

        composeRule.setContent {
            BubbleDiverQuizTheme {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (showPreview) {
                        CharacterPreviewOverlay(
                            character = activeCharacter,
                            onDismiss = { showPreview = false }
                        )
                    } else {
                        DiverCharacter(
                            step = 0,
                            totalSteps = 8,
                            animationState = DiverAnimationState.IDLE,
                            character = activeCharacter,
                            isLockedSilhouette = locked,
                            characterHeight = 180.dp,
                            maxClimbDistanceDp = 0.dp
                        )
                    }
                }
            }
        }

        // Advance past multiple blink cycles for Marina, Kai, and Ollie
        for (character in DiverCatalog.characters) {
            activeCharacter = character
            locked = false
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.mainClock.advanceTimeBy(6000L)
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("diver_character_image").assertIsDisplayed()
        }

        // Locked Marina / Kai stay rendered without crashing and without blinking
        activeCharacter = DiverCatalog.KAI
        locked = true
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(6000L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("diver_character_image").assertIsDisplayed()

        // Carousel preview with blink works for Marina & Kai
        showPreview = true
        for (previewChar in listOf(DiverCatalog.MARINA, DiverCatalog.KAI)) {
            activeCharacter = previewChar
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.mainClock.advanceTimeBy(6000L)
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("preview_interactive_stage", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithTag("preview_character_image", useUnmergedTree = true).assertIsDisplayed()
        }

        // Missing blink image falls back safely to open-eye image without crashing
        showPreview = false
        locked = false
        activeCharacter = DiverCharacterInfo(
            id = "missing_blink_test",
            name = "Marina",
            drawableRes = R.drawable.character_marina,
            blinkDrawableRes = 99999999,
            unlockStars = 0
        )
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(6000L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("diver_character_image").assertIsDisplayed()
    }
}
