package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

enum class SoundEffect {
    TAP,
    CORRECT,
    WRONG,
    ROUND_WIN,
    LEVEL_UP,
    CHARACTER_UNLOCK
}

interface SfxPlaybackEngine {
    fun play(effect: SoundEffect, pcm: ShortArray, sampleRate: Int, volume: Float)
    fun release() {}
}

internal class AudioTrackSfxPlaybackEngine(
    private val scope: CoroutineScope
) : SfxPlaybackEngine {
    private val activeTracks = mutableSetOf<AudioTrack>()

    override fun play(effect: SoundEffect, pcm: ShortArray, sampleRate: Int, volume: Float) {
        if (pcm.isEmpty()) return
        scope.launch {
            var audioTrack: AudioTrack? = null
            try {
                val minBytes = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                if (minBytes <= 0) return@launch
                val bufferSize = minBytes.coerceAtLeast(pcm.size * 2)

                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                synchronized(activeTracks) {
                    activeTracks.add(audioTrack)
                }

                audioTrack.write(pcm, 0, pcm.size)
                audioTrack.setVolume(volume.coerceIn(0f, 1f))
                audioTrack.play()

                val durationMs = (pcm.size * 1000L) / sampleRate + 40L
                delay(durationMs)
                try {
                    audioTrack.stop()
                } catch (_: Exception) {
                    // Safely ignore stop errors
                }
            } catch (_: Exception) {
                // AudioTrack fallback safety (e.g. headless/test environments)
            } finally {
                audioTrack?.let { track ->
                    synchronized(activeTracks) {
                        activeTracks.remove(track)
                    }
                    try {
                        track.release()
                    } catch (_: Exception) {
                        // Safely ignore release errors
                    }
                }
            }
        }
    }

    override fun release() {
        val snapshot = synchronized(activeTracks) {
            val copy = activeTracks.toList()
            activeTracks.clear()
            copy
        }
        for (track in snapshot) {
            try {
                track.stop()
            } catch (_: Exception) {
                // Safely ignore stop errors
            }
            try {
                track.release()
            } catch (_: Exception) {
                // Safely ignore release errors
            }
        }
    }
}

class SoundManager(
    private val context: Context? = null,
    sfxEngine: SfxPlaybackEngine? = null
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sfxPlaybackEngine: SfxPlaybackEngine = sfxEngine ?: AudioTrackSfxPlaybackEngine(scope)
    private var bgmPlayer: MediaPlayer? = null
    private var isAppInForeground: Boolean = true

    var isMusicEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) {
                pauseMusicInternal()
            } else if (isAppInForeground) {
                startOrResumeMusicInternal()
            }
        }

    companion object {
        const val SAMPLE_RATE = 44100
        const val MAX_EFFECT_DURATION_MS = 800
        const val DEFAULT_MUSIC_VOLUME = 0.65f
        const val MAX_EFFECTIVE_MUSIC_GAIN = 0.55f
        const val SFX_TONE_GAIN = 0.82f
    }

    var musicVolume: Float = DEFAULT_MUSIC_VOLUME
        set(value) {
            val clamped = value.coerceIn(0f, 1f)
            field = clamped
            applyMusicVolumeInternal()
        }

    fun effectiveMusicGain(): Float = (musicVolume.coerceIn(0f, 1f) * MAX_EFFECTIVE_MUSIC_GAIN)

    var isSfxEnabled: Boolean = true

    var isMuted: Boolean
        get() = !isMusicEnabled && !isSfxEnabled
        set(value) {
            isSfxEnabled = !value
            isMusicEnabled = !value
        }

    private val sampleRate = SAMPLE_RATE

    private val cachedEffects: Map<SoundEffect, ShortArray> by lazy {
        SoundEffect.entries.associateWith { synthesizeEffect(it) }
    }

    @Synchronized
    fun onAppForeground() {
        isAppInForeground = true
        if (isMusicEnabled) {
            startOrResumeMusicInternal()
        }
    }

    @Synchronized
    fun onAppBackground() {
        isAppInForeground = false
        pauseMusicInternal()
    }

    @Synchronized
    private fun startOrResumeMusicInternal() {
        val ctx = context ?: return
        try {
            val gain = effectiveMusicGain()
            if (bgmPlayer == null) {
                bgmPlayer = MediaPlayer.create(ctx, R.raw.background_music)?.apply {
                    isLooping = true
                    setVolume(gain, gain)
                }
            } else {
                bgmPlayer?.setVolume(gain, gain)
            }
            bgmPlayer?.let { player ->
                if (!player.isPlaying) {
                    player.start()
                }
            }
        } catch (_: Exception) {
            // Safely ignore audio initialization errors
        }
    }

    @Synchronized
    private fun applyMusicVolumeInternal() {
        try {
            val gain = effectiveMusicGain()
            bgmPlayer?.setVolume(gain, gain)
        } catch (_: Exception) {
            // Safely ignore volume update errors
        }
    }

    @Synchronized
    private fun pauseMusicInternal() {
        try {
            bgmPlayer?.let { player ->
                if (player.isPlaying) {
                    player.pause()
                }
            }
        } catch (_: Exception) {
            // Safely ignore pause errors
        }
    }

    @Synchronized
    fun release() {
        try {
            bgmPlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            }
            bgmPlayer = null
        } catch (_: Exception) {
            bgmPlayer = null
        }
        sfxPlaybackEngine.release()
    }

    fun playTap() = playEffect(SoundEffect.TAP)

    fun playPop() = playEffect(SoundEffect.TAP)

    fun playCorrect() = playEffect(SoundEffect.CORRECT)

    fun playWrong() = playEffect(SoundEffect.WRONG)

    fun playRoundWin() = playEffect(SoundEffect.ROUND_WIN)

    fun playLevelUp() = playEffect(SoundEffect.LEVEL_UP)

    fun playCharacterUnlock() = playEffect(SoundEffect.CHARACTER_UNLOCK)

    fun playVictory() = playEffect(SoundEffect.ROUND_WIN)

    fun playEffect(effect: SoundEffect) {
        if (!isSfxEnabled) return
        val pcm = cachedEffects[effect] ?: synthesizeEffect(effect)
        val volume = if (effect == SoundEffect.TAP) 0.78f else 1.0f
        sfxPlaybackEngine.play(
            effect = effect,
            pcm = pcm,
            sampleRate = sampleRate,
            volume = volume
        )
    }

    internal fun synthesizeEffect(effect: SoundEffect): ShortArray = when (effect) {
        SoundEffect.TAP -> synthesizeTap()
        SoundEffect.CORRECT -> synthesizeTwoNoteChime(
            notes = listOf(523.25 to 110, 783.99 to 190),
            gain = SFX_TONE_GAIN
        )
        SoundEffect.WRONG -> synthesizeWrongBloop()
        SoundEffect.ROUND_WIN -> synthesizeChimeNotes(
            notes = listOf(523.25 to 105, 659.25 to 105, 783.99 to 230),
            gain = SFX_TONE_GAIN
        )
        SoundEffect.LEVEL_UP -> synthesizeChimeNotes(
            notes = listOf(523.25 to 95, 659.25 to 95, 783.99 to 95, 1046.50 to 295),
            gain = SFX_TONE_GAIN
        )
        SoundEffect.CHARACTER_UNLOCK -> synthesizeChimeNotes(
            notes = listOf(587.33 to 90, 739.99 to 90, 880.00 to 95, 1174.66 to 245),
            gain = SFX_TONE_GAIN * 0.92f
        )
    }

    private fun synthesizeTap(): ShortArray {
        val durationMs = 55
        val samples = (sampleRate * (durationMs / 1000.0)).toInt()
        val pcm = ShortArray(samples)
        var phase = 0.0
        for (i in 0 until samples) {
            val progress = i.toDouble() / samples
            val freq = 440.0 + progress * 220.0
            phase += 2.0 * PI * freq / sampleRate
            val attack = (progress * 14.0).coerceAtMost(1.0)
            val decay = (1.0 - progress).pow(2.2)
            val sample = (sin(phase) * attack * decay * (SFX_TONE_GAIN * 0.80f)).coerceIn(-1.0, 1.0)
            pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    private fun synthesizeTwoNoteChime(
        notes: List<Pair<Double, Int>>,
        gain: Float
    ): ShortArray = synthesizeChimeNotes(notes, gain)

    private fun synthesizeWrongBloop(): ShortArray {
        val durationMs = 215
        val samples = (sampleRate * (durationMs / 1000.0)).toInt()
        val pcm = ShortArray(samples)
        var phase = 0.0
        for (i in 0 until samples) {
            val progress = i.toDouble() / samples
            // Soft downward-gliding pure sine "bloop" (no harsh harmonics)
            val freq = 250.0 - progress * 115.0 // 250Hz -> 135Hz
            phase += 2.0 * PI * freq / sampleRate
            val attack = (progress * 10.0).coerceAtMost(1.0)
            val release = ((1.0 - progress) * 3.5).coerceIn(0.0, 1.0)
            val bell = sin(PI * progress).pow(0.65)
            val envelope = attack * release * bell
            val sample = (sin(phase) * envelope * (SFX_TONE_GAIN * 0.95f)).coerceIn(-1.0, 1.0)
            pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }

    private fun synthesizeChimeNotes(
        notes: List<Pair<Double, Int>>,
        gain: Float
    ): ShortArray {
        val totalSamples = notes.sumOf { (_, durationMs) ->
            (sampleRate * (durationMs / 1000.0)).toInt()
        }
        val pcm = ShortArray(totalSamples)
        var offset = 0
        for ((index, note) in notes.withIndex()) {
            val (freq, durationMs) = note
            val isLast = index == notes.lastIndex
            val samples = (sampleRate * (durationMs / 1000.0)).toInt()
            for (i in 0 until samples) {
                val progress = i.toDouble() / samples
                val attack = (progress * 16.0).coerceAtMost(1.0)
                val decayRate = if (isLast) 3.2 else 1.8
                val decay = exp(-progress * decayRate)
                val endFade = ((1.0 - progress) * 10.0).coerceIn(0.0, 1.0)
                val envelope = attack * decay * endFade
                val wave = 0.88 * sin(2.0 * PI * freq * i / sampleRate) +
                    0.12 * sin(2.0 * PI * (freq * 2.0) * i / sampleRate)
                val sample = (wave * envelope * gain).coerceIn(-1.0, 1.0)
                pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }
            offset += samples
        }
        return pcm
    }
}

