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
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class SoundManager(private val context: Context? = null) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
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
        const val DEFAULT_MUSIC_VOLUME = 0.65f
        const val MAX_EFFECTIVE_MUSIC_GAIN = 0.55f
        const val SFX_TONE_GAIN = 0.94f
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

    private val sampleRate = 44100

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
    }

    fun playCorrect() {
        if (!isSfxEnabled) return
        scope.launch {
            // Ascending major chord (C5, E5, G5) clearly audible over music
            val notes = listOf(523.25 to 75, 659.25 to 75, 783.99 to 150)
            val fullPcm = mutableListOf<Short>()
            for ((freq, durationMs) in notes) {
                fullPcm.addAll(generateSineTone(freq, durationMs, SFX_TONE_GAIN))
            }
            playPcm(fullPcm.toShortArray())
        }
    }

    fun playPop() {
        if (!isSfxEnabled) return
        scope.launch {
            // Crisp bubble pop: rising frequency clearly audible over music
            val durationMs = 70
            val samples = (sampleRate * (durationMs / 1000.0)).toInt()
            val pcm = ShortArray(samples)
            for (i in 0 until samples) {
                val progress = i.toDouble() / samples
                val freq = 360.0 + progress * 460.0 // 360Hz to 820Hz
                val envelope = (1.0 - progress) * (1.0 - progress)
                val wave = 0.8 * sin(2.0 * PI * freq * i / sampleRate) +
                    0.2 * sin(2.0 * PI * (freq * 2.0) * i / sampleRate)
                val sample = (wave * envelope * SFX_TONE_GAIN).coerceIn(-1.0, 1.0)
                pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }
            playPcm(pcm)
        }
    }

    fun playWrong() {
        if (!isSfxEnabled) return
        scope.launch {
            // Soft friendly "boing" / wobble - clearly audible over music
            val notes = listOf(280.0 to 95, 210.0 to 130)
            val fullPcm = mutableListOf<Short>()
            for ((freq, durationMs) in notes) {
                fullPcm.addAll(generateSineTone(freq, durationMs, SFX_TONE_GAIN))
            }
            playPcm(fullPcm.toShortArray())
        }
    }

    fun playVictory() {
        if (!isSfxEnabled) return
        scope.launch {
            // Celebratory fanfare (C5, E5, G5, C6)
            val notes = listOf(523.25 to 95, 659.25 to 95, 783.99 to 115, 1046.50 to 230)
            val fullPcm = mutableListOf<Short>()
            for ((freq, durationMs) in notes) {
                fullPcm.addAll(generateSineTone(freq, durationMs, SFX_TONE_GAIN))
            }
            playPcm(fullPcm.toShortArray())
        }
    }

    private fun generateSineTone(freq: Double, durationMs: Int, volume: Float): List<Short> {
        val samples = (sampleRate * (durationMs / 1000.0)).toInt()
        val result = ArrayList<Short>(samples)
        for (i in 0 until samples) {
            val progress = i.toDouble() / samples
            // Smooth attack and release envelope to prevent clicking while keeping punchy volume
            val attack = (progress * 12).coerceAtMost(1.0)
            val release = ((1.0 - progress) * 5).coerceIn(0.0, 1.0)
            val envelope = attack * release
            val harmonicWave = 0.8 * sin(2.0 * PI * freq * i / sampleRate) +
                0.2 * sin(2.0 * PI * (freq * 2.0) * i / sampleRate)
            val sample = (harmonicWave * envelope * volume).coerceIn(-1.0, 1.0)
            result.add((sample * Short.MAX_VALUE).toInt().toShort())
        }
        return result
    }

    private fun playPcm(pcm: ShortArray) {
        var audioTrack: AudioTrack? = null
        try {
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(pcm.size * 2)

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

            audioTrack.write(pcm, 0, pcm.size)
            audioTrack.setVolume(1.0f)
            audioTrack.play()

            // Release after playback
            val durationMs = (pcm.size * 1000L) / sampleRate + 50
            Thread.sleep(durationMs)
            audioTrack.stop()
        } catch (_: Exception) {
            // AudioTrack fallback safety
        } finally {
            try {
                audioTrack?.release()
            } catch (_: Exception) {
                // Safely ignore release errors
            }
        }
    }
}

