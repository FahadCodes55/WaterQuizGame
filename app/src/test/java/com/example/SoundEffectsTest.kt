package com.example

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.audio.SfxPlaybackEngine
import com.example.audio.SoundEffect
import com.example.audio.SoundManager
import com.example.data.model.DiverCatalog
import com.example.data.repository.GameProgressRepository
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BubbleDiverQuizTheme
import com.example.ui.viewmodel.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

private class RecordingSfxPlaybackEngine : SfxPlaybackEngine {
    data class PlayedEvent(
        val effect: SoundEffect,
        val sampleCount: Int,
        val sampleRate: Int,
        val volume: Float
    )

    val playedEvents = mutableListOf<PlayedEvent>()

    override fun play(effect: SoundEffect, pcm: ShortArray, sampleRate: Int, volume: Float) {
        playedEvents.add(
            PlayedEvent(
                effect = effect,
                sampleCount = pcm.size,
                sampleRate = sampleRate,
                volume = volume
            )
        )
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SoundEffectsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun appContext(): Application = ApplicationProvider.getApplicationContext()

    @Test
    fun allSixSoundEffects_playWithoutCrashUsingRealSoundManager() {
        val context = appContext()
        val soundManager = SoundManager(context)

        soundManager.playTap()
        soundManager.playCorrect()
        soundManager.playWrong()
        soundManager.playRoundWin()
        soundManager.playLevelUp()
        soundManager.playCharacterUnlock()

        // Also ensure muting and replaying all effects does not crash
        soundManager.isSfxEnabled = false
        for (effect in SoundEffect.entries) {
            soundManager.playEffect(effect)
        }

        soundManager.release()
    }

    @Test
    fun mutingSfx_silencesAllSixSoundEffectsAndRespectsSettingsSwitch() {
        val engine = RecordingSfxPlaybackEngine()
        val soundManager = SoundManager(context = null, sfxEngine = engine)

        // When enabled, all 6 effects play
        soundManager.isSfxEnabled = true
        soundManager.playTap()
        soundManager.playCorrect()
        soundManager.playWrong()
        soundManager.playRoundWin()
        soundManager.playLevelUp()
        soundManager.playCharacterUnlock()

        assertEquals(
            SoundEffect.entries.toSet(),
            engine.playedEvents.map { it.effect }.toSet()
        )
        assertEquals(6, engine.playedEvents.size)

        // Muting SFX silences all 6 effects
        engine.playedEvents.clear()
        soundManager.isSfxEnabled = false
        soundManager.playTap()
        soundManager.playCorrect()
        soundManager.playWrong()
        soundManager.playRoundWin()
        soundManager.playLevelUp()
        soundManager.playCharacterUnlock()

        assertTrue(
            "Muting SFX must silence every effect, but played: ${engine.playedEvents}",
            engine.playedEvents.isEmpty()
        )

        // Muting via isMuted also silences all 6 effects
        soundManager.isSfxEnabled = true
        soundManager.isMuted = true
        for (effect in SoundEffect.entries) {
            soundManager.playEffect(effect)
        }
        assertTrue("isMuted = true must silence all effects", engine.playedEvents.isEmpty())

        soundManager.release()
    }

    @Test
    fun settingsSfxSwitch_mutesSoundManagerSfxWithoutChangingMusicSetting() {
        val context = appContext()
        val repo = GameProgressRepository(context)
        repo.setMusicEnabled(true)
        repo.setSoundEffectsEnabled(true)

        val viewModel = GameViewModel(context)
        assertTrue(viewModel.uiState.value.isMusicEnabled)
        assertTrue(viewModel.uiState.value.isSfxEnabled)
        assertTrue(viewModel.soundManager.isSfxEnabled)

        composeRule.setContent {
            val state = viewModel.uiState.value
            BubbleDiverQuizTheme {
                SettingsScreen(
                    isMusicEnabled = state.isMusicEnabled,
                    musicVolume = state.musicVolume,
                    isSfxEnabled = state.isSfxEnabled,
                    onMusicEnabledChange = { viewModel.setMusicEnabled(it) },
                    onMusicVolumeChange = { viewModel.setMusicVolume(it) },
                    onSfxEnabledChange = { viewModel.setSfxEnabled(it) },
                    onResetProgress = {},
                    onBackClicked = {}
                )
            }
        }

        composeRule.onNodeWithTag("settings_sfx_switch").performClick()
        composeRule.waitForIdle()

        assertFalse(viewModel.uiState.value.isSfxEnabled)
        assertFalse(viewModel.soundManager.isSfxEnabled)
        assertTrue(viewModel.uiState.value.isMusicEnabled)
        assertTrue(viewModel.soundManager.isMusicEnabled)

        // Calling all effects while muted from settings must not crash or re-enable SFX
        viewModel.playTap()
        viewModel.soundManager.playCorrect()
        viewModel.soundManager.playWrong()
        viewModel.soundManager.playRoundWin()
        viewModel.soundManager.playLevelUp()
        viewModel.soundManager.playCharacterUnlock()
        assertFalse(viewModel.soundManager.isSfxEnabled)
    }

    @Test
    fun synthesizedEffects_areUnder08SecondsGentleAndLouderThanMusic() {
        val soundManager = SoundManager(context = null)

        assertTrue(
            "SFX tone gain must be louder than max music gain",
            SoundManager.SFX_TONE_GAIN > SoundManager.MAX_EFFECTIVE_MUSIC_GAIN
        )

        for (effect in SoundEffect.entries) {
            val pcm = soundManager.synthesizeEffect(effect)
            assertTrue("$effect must produce non-empty audio", pcm.isNotEmpty())
            val durationMs = (pcm.size * 1000.0) / SoundManager.SAMPLE_RATE
            assertTrue(
                "$effect duration ($durationMs ms) must be < ${SoundManager.MAX_EFFECT_DURATION_MS} ms",
                durationMs < SoundManager.MAX_EFFECT_DURATION_MS
            )
            val peak = pcm.maxOf { abs(it.toInt()) }
            assertTrue("$effect peak ($peak) must be audible", peak > 2000)
        }

        // Verify rising two-note chime for CORRECT vs low bloop for WRONG vs arpeggio for LEVEL_UP
        val correctPcm = soundManager.synthesizeEffect(SoundEffect.CORRECT)
        val correctFirstHalfFreq = estimateZeroCrossingFreq(correctPcm, 0, correctPcm.size / 3)
        val correctSecondHalfFreq = estimateZeroCrossingFreq(correctPcm, correctPcm.size / 2, correctPcm.size)
        assertTrue(
            "Correct chime must rise in pitch ($correctFirstHalfFreq Hz -> $correctSecondHalfFreq Hz)",
            correctSecondHalfFreq > correctFirstHalfFreq
        )

        val wrongPcm = soundManager.synthesizeEffect(SoundEffect.WRONG)
        val wrongStartFreq = estimateZeroCrossingFreq(wrongPcm, 0, wrongPcm.size / 2)
        val wrongEndFreq = estimateZeroCrossingFreq(wrongPcm, wrongPcm.size / 2, wrongPcm.size)
        assertTrue(
            "Wrong bloop must descend gently ($wrongStartFreq Hz -> $wrongEndFreq Hz)",
            wrongEndFreq < wrongStartFreq && wrongStartFreq < 320.0
        )

        val levelUpPcm = soundManager.synthesizeEffect(SoundEffect.LEVEL_UP)
        val arpeggioStartFreq = estimateZeroCrossingFreq(levelUpPcm, 0, levelUpPcm.size / 6)
        val arpeggioEndFreq = estimateZeroCrossingFreq(levelUpPcm, levelUpPcm.size / 2, levelUpPcm.size)
        assertTrue(
            "Level up arpeggio must rise ($arpeggioStartFreq Hz -> $arpeggioEndFreq Hz)",
            arpeggioEndFreq > arpeggioStartFreq
        )

        soundManager.release()
    }

    @Test
    fun characterUnlock_playsWithoutCrashEvenWhenSfxMuted() {
        val context = appContext()
        val repo = GameProgressRepository(context)
        repo.resetAllProgress()
        repo.addStars(15)

        val viewModel = GameViewModel(context)
        viewModel.setSfxEnabled(false)
        viewModel.unlockCharacter(DiverCatalog.MARINA)

        assertTrue(DiverCatalog.MARINA.id in viewModel.uiState.value.unlockedCharacterIds)
        assertFalse(viewModel.soundManager.isSfxEnabled)
    }

    private fun estimateZeroCrossingFreq(pcm: ShortArray, start: Int, end: Int): Double {
        var crossings = 0
        for (i in (start + 1) until end) {
            if ((pcm[i - 1] < 0 && pcm[i] >= 0) || (pcm[i - 1] >= 0 && pcm[i] < 0)) {
                crossings++
            }
        }
        val durationSec = (end - start).toDouble() / SoundManager.SAMPLE_RATE
        return crossings / (2.0 * durationSec)
    }
}
