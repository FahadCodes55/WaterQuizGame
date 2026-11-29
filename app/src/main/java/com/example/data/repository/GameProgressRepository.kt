package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.Difficulty
import com.example.data.model.EnglishLevel
import com.example.data.model.GameMode
import com.example.data.model.MathLevel

class GameProgressRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("coral_climb_prefs", Context.MODE_PRIVATE)

    init {
        val oldPrefs = context.getSharedPreferences("bubble_diver_quiz_prefs", Context.MODE_PRIVATE)
        if (oldPrefs.contains("key_total_stars") && !prefs.contains("key_total_stars")) {
            prefs.edit()
                .putInt("key_total_stars", oldPrefs.getInt("key_total_stars", 0))
                .putBoolean("key_is_muted", oldPrefs.getBoolean("key_is_muted", false))
                .apply()
        }
    }

    fun getTotalStars(): Int = prefs.getInt("key_total_stars", 0)

    fun addStars(stars: Int): Int {
        val current = getTotalStars()
        val updated = current + stars
        prefs.edit().putInt("key_total_stars", updated).apply()
        return updated
    }

    fun isMusicEnabled(): Boolean {
        return if (prefs.contains("key_music_enabled")) {
            prefs.getBoolean("key_music_enabled", true)
        } else {
            !prefs.getBoolean("key_is_muted", false)
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        val sfx = isSoundEffectsEnabled()
        prefs.edit()
            .putBoolean("key_music_enabled", enabled)
            .putBoolean("key_is_muted", !enabled && !sfx)
            .apply()
    }

    fun getMusicVolume(): Float {
        return prefs.getFloat("key_music_volume", 0.65f).coerceIn(0f, 1f)
    }

    fun setMusicVolume(volume: Float) {
        prefs.edit().putFloat("key_music_volume", volume.coerceIn(0f, 1f)).apply()
    }

    fun isSoundEffectsEnabled(): Boolean {
        return if (prefs.contains("key_sfx_enabled")) {
            prefs.getBoolean("key_sfx_enabled", true)
        } else {
            !prefs.getBoolean("key_is_muted", false)
        }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        val music = isMusicEnabled()
        prefs.edit()
            .putBoolean("key_sfx_enabled", enabled)
            .putBoolean("key_is_muted", !music && !enabled)
            .apply()
    }

    fun isMuted(): Boolean = !isMusicEnabled() && !isSoundEffectsEnabled()

    fun setMuted(muted: Boolean) {
        val enabled = !muted
        prefs.edit()
            .putBoolean("key_music_enabled", enabled)
            .putBoolean("key_sfx_enabled", enabled)
            .putBoolean("key_is_muted", muted)
            .apply()
    }

    fun getBestScore(mode: GameMode, difficulty: Difficulty): Int {
        val key = "best_${mode.name}_${difficulty.name}"
        return prefs.getInt(key, 0)
    }

    fun updateBestScore(mode: GameMode, difficulty: Difficulty, score: Int) {
        val key = "best_${mode.name}_${difficulty.name}"
        val current = prefs.getInt(key, 0)
        if (score > current) {
            prefs.edit().putInt(key, score).apply()
        }
    }

    fun getHighestRoundCompleted(mode: GameMode, difficulty: Difficulty): Int {
        val key = "round_${mode.name}_${difficulty.name}"
        return prefs.getInt(key, 0)
    }

    fun recordRoundCompleted(mode: GameMode, difficulty: Difficulty, round: Int) {
        val key = "round_${mode.name}_${difficulty.name}"
        val current = prefs.getInt(key, 0)
        if (round > current) {
            prefs.edit().putInt(key, round).apply()
        }
    }

    // Separate English round progress
    fun getEnglishCurrentRound(): Int {
        return if (prefs.contains("key_english_current_round")) {
            prefs.getInt("key_english_current_round", 1).coerceAtLeast(1)
        } else {
            prefs.getInt("key_current_round", 1).coerceAtLeast(1)
        }
    }

    fun saveEnglishCurrentRound(roundNumber: Int) {
        val safe = roundNumber.coerceAtLeast(1)
        prefs.edit()
            .putInt("key_english_current_round", safe)
            .putInt("key_current_round", safe)
            .apply()
    }

    // Separate Math 15-round progression
    fun isMathMediumUnlocked(): Boolean = prefs.getBoolean("key_math_medium_unlocked", false)

    fun unlockMathMedium() {
        prefs.edit().putBoolean("key_math_medium_unlocked", true).apply()
    }

    fun isMathHardUnlocked(): Boolean = prefs.getBoolean("key_math_hard_unlocked", false)

    fun unlockMathHard() {
        prefs.edit().putBoolean("key_math_hard_unlocked", true).apply()
    }

    fun getMathRound(level: MathLevel): Int {
        return prefs.getInt("key_math_round_${level.name}", 1).coerceIn(1, level.totalRounds)
    }

    fun saveMathRound(level: MathLevel, roundInLevel: Int) {
        prefs.edit()
            .putInt("key_math_round_${level.name}", roundInLevel.coerceIn(1, level.totalRounds))
            .apply()
    }

    fun recordMathRoundStars(level: MathLevel, roundInLevel: Int, stars: Int) {
        val key = "key_math_stars_${level.name}_${roundInLevel.coerceIn(1, level.totalRounds)}"
        val safeStars = stars.coerceIn(0, 3)
        prefs.edit().putInt(key, safeStars).apply()
    }

    fun getMathLevelStars(level: MathLevel): Int {
        var total = 0
        for (r in 1..level.totalRounds) {
            total += prefs.getInt("key_math_stars_${level.name}_$r", 0)
        }
        return total
    }

    // Separate English 15-round progression (3 levels: Beginner 6, Medium 5, Hard 4)
    fun isEnglishMediumUnlocked(): Boolean = prefs.getBoolean("key_english_medium_unlocked", false)

    fun unlockEnglishMedium() {
        prefs.edit().putBoolean("key_english_medium_unlocked", true).apply()
    }

    fun isEnglishHardUnlocked(): Boolean = prefs.getBoolean("key_english_hard_unlocked", false)

    fun unlockEnglishHard() {
        prefs.edit().putBoolean("key_english_hard_unlocked", true).apply()
    }

    fun getEnglishRound(level: EnglishLevel): Int {
        return prefs.getInt("key_english_round_${level.name}", 1).coerceIn(1, level.totalRounds)
    }

    fun saveEnglishRound(level: EnglishLevel, roundInLevel: Int) {
        prefs.edit()
            .putInt("key_english_round_${level.name}", roundInLevel.coerceIn(1, level.totalRounds))
            .apply()
    }

    fun recordEnglishRoundStars(level: EnglishLevel, roundInLevel: Int, stars: Int) {
        val key = "key_english_stars_${level.name}_${roundInLevel.coerceIn(1, level.totalRounds)}"
        val safeStars = stars.coerceIn(0, 3)
        prefs.edit().putInt(key, safeStars).apply()
    }

    fun getEnglishLevelStars(level: EnglishLevel): Int {
        var total = 0
        for (r in 1..level.totalRounds) {
            total += prefs.getInt("key_english_stars_${level.name}_$r", 0)
        }
        return total
    }

    fun getUnlockedCharacterIds(): Set<String> {
        val saved = prefs.getStringSet("key_unlocked_characters", null)
        val result = HashSet<String>()
        result.add("ollie")
        if (saved != null) {
            result.addAll(saved)
        }
        return result
    }

    fun unlockCharacter(characterId: String): Set<String> {
        val updated = HashSet(getUnlockedCharacterIds())
        updated.add(characterId)
        prefs.edit().putStringSet("key_unlocked_characters", updated).apply()
        return updated
    }

    fun getSelectedCharacterId(): String {
        val selected = prefs.getString("key_selected_character", "ollie") ?: "ollie"
        return if (selected in getUnlockedCharacterIds()) selected else "ollie"
    }

    fun setSelectedCharacterId(characterId: String) {
        if (characterId in getUnlockedCharacterIds()) {
            prefs.edit().putString("key_selected_character", characterId).apply()
        }
    }

    fun resetAllProgress() {
        val editor = prefs.edit()
        editor.putInt("key_total_stars", 0)
        editor.putInt("key_current_round", 1)
        editor.putInt("key_english_current_round", 1)
        editor.putBoolean("key_math_medium_unlocked", false)
        editor.putBoolean("key_math_hard_unlocked", false)
        for (level in MathLevel.entries) {
            editor.putInt("key_math_round_${level.name}", 1)
            for (r in 1..level.totalRounds) {
                editor.remove("key_math_stars_${level.name}_$r")
            }
        }
        editor.putBoolean("key_english_medium_unlocked", false)
        editor.putBoolean("key_english_hard_unlocked", false)
        for (level in EnglishLevel.entries) {
            editor.putInt("key_english_round_${level.name}", 1)
            for (r in 1..level.totalRounds) {
                editor.remove("key_english_stars_${level.name}_$r")
            }
        }
        editor.putStringSet("key_unlocked_characters", hashSetOf("ollie"))
        editor.putString("key_selected_character", "ollie")
        for (mode in GameMode.entries) {
            for (difficulty in Difficulty.entries) {
                editor.remove("best_${mode.name}_${difficulty.name}")
                editor.remove("round_${mode.name}_${difficulty.name}")
            }
        }
        editor.apply()
    }
}
