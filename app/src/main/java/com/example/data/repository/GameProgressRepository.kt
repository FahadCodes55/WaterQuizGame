package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.AquariumCatalog
import com.example.data.model.AquariumFriendInfo
import com.example.data.model.Difficulty
import com.example.data.model.EnglishLevel
import com.example.data.model.GameMode
import com.example.data.model.MathLevel
import com.example.data.model.PearlWeekCompletionResult
import com.example.data.model.PearlWeekState
import com.example.data.model.RoundRewardsResult
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

class GameProgressRepository(
    context: Context,
    private val dateProvider: () -> String = { currentLocalDateKey() }
) {
    companion object {
        fun currentLocalDateKey(calendar: Calendar = Calendar.getInstance()): String {
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH) + 1
            val day = calendar.get(Calendar.DAY_OF_MONTH)
            return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
        }

        fun weekStartAndDayIndex(dateKey: String): Pair<String, Int>? {
            val parts = dateKey.split("-")
            if (parts.size != 3) return null
            val year = parts[0].toIntOrNull() ?: return null
            val month = parts[1].toIntOrNull() ?: return null
            val day = parts[2].toIntOrNull() ?: return null
            if (month !in 1..12 || day !in 1..31) return null
            val cal = Calendar.getInstance(Locale.US).apply {
                isLenient = false
                clear()
                set(year, month - 1, day, 12, 0, 0)
            }
            return try {
                val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
                val dayIndex = (dayOfWeek - Calendar.MONDAY + 7) % 7
                cal.add(Calendar.DAY_OF_MONTH, -dayIndex)
                currentLocalDateKey(cal) to dayIndex
            } catch (_: IllegalArgumentException) {
                null
            }
        }
    }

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

    fun isTutorialSeen(): Boolean = prefs.getBoolean("key_tutorial_seen", false)

    fun setTutorialSeen(seen: Boolean = true) {
        prefs.edit().putBoolean("key_tutorial_seen", seen).apply()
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

    fun currentDateKey(): String = dateProvider()

    private fun migrateLegacyStickersIfNeeded() {
        if (prefs.contains("key_aquarium_friends")) return
        val legacy = prefs.getStringSet("key_unlocked_stickers", null) ?: return
        val migrated = HashSet<String>()
        for (id in legacy) {
            AquariumCatalog.migrateLegacyStickerId(id)?.let { migrated.add(it) }
        }
        prefs.edit().putStringSet("key_aquarium_friends", migrated).apply()
    }

    fun getUnlockedAquariumFriendIds(): Set<String> {
        migrateLegacyStickersIfNeeded()
        return prefs.getStringSet("key_aquarium_friends", null)?.toSet() ?: emptySet()
    }

    fun hasTodayFriendArrived(dateKey: String = currentDateKey()): Boolean {
        return prefs.getString("key_aquarium_last_friend_date", null) == dateKey
    }

    fun getLastDailyGiftDate(): String? = prefs.getString("key_last_daily_gift_date", null)

    fun isDailyGiftAvailable(dateKey: String = currentDateKey()): Boolean {
        return getLastDailyGiftDate() != dateKey
    }

    fun claimDailyGift(dateKey: String = currentDateKey()): Boolean {
        if (!isDailyGiftAvailable(dateKey)) return false
        val newStars = getTotalStars() + 1
        prefs.edit()
            .putString("key_last_daily_gift_date", dateKey)
            .putInt("key_total_stars", newStars)
            .apply()
        return true
    }

    private fun decodePearlSlots(mask: String?): MutableList<Boolean> {
        return MutableList(7) { idx -> mask != null && idx < mask.length && mask[idx] == '1' }
    }

    private fun encodePearlSlots(slots: List<Boolean>): String {
        return slots.joinToString(separator = "") { if (it) "1" else "0" }
    }

    private fun getLatestRecordedDate(): String? {
        val pearlLatest = prefs.getString("key_pearl_latest_date", null)
        val friendLatest = prefs.getString("key_aquarium_last_friend_date", null)
        val playedDatesMax = prefs.getStringSet("key_pearl_played_dates", null)?.maxOrNull()
        return listOfNotNull(pearlLatest, friendLatest, playedDatesMax).maxOrNull()
    }

    fun getPearlWeekState(dateKey: String = currentDateKey()): PearlWeekState {
        val totalDays = prefs.getInt("key_pearl_total_days_played", 0)
        val savedWeekStart = prefs.getString("key_pearl_week_start", null)
        val savedSlots = decodePearlSlots(prefs.getString("key_pearl_week_slots", null))
        val latestRecorded = getLatestRecordedDate()
        val parsed = weekStartAndDayIndex(dateKey)
            ?: return PearlWeekState(
                weekStartDateKey = savedWeekStart.orEmpty(),
                dayPearls = savedSlots.toList(),
                todayDayIndex = null,
                totalDaysPlayed = totalDays
            )
        val (currentWeekStart, currentDayIndex) = parsed

        return when {
            savedWeekStart == null -> {
                if (latestRecorded != null && dateKey < latestRecorded) {
                    PearlWeekState(
                        weekStartDateKey = "",
                        dayPearls = savedSlots.toList(),
                        todayDayIndex = null,
                        totalDaysPlayed = totalDays
                    )
                } else {
                    prefs.edit()
                        .putString("key_pearl_week_start", currentWeekStart)
                        .putString("key_pearl_week_slots", "0000000")
                        .apply()
                    PearlWeekState(
                        weekStartDateKey = currentWeekStart,
                        dayPearls = List(7) { false },
                        todayDayIndex = currentDayIndex,
                        totalDaysPlayed = totalDays
                    )
                }
            }
            currentWeekStart > savedWeekStart -> {
                prefs.edit()
                    .putString("key_pearl_week_start", currentWeekStart)
                    .putString("key_pearl_week_slots", "0000000")
                    .apply()
                PearlWeekState(
                    weekStartDateKey = currentWeekStart,
                    dayPearls = List(7) { false },
                    todayDayIndex = currentDayIndex,
                    totalDaysPlayed = totalDays
                )
            }
            currentWeekStart < savedWeekStart -> {
                // Device date moved backward before the saved week: preserve all pearls.
                PearlWeekState(
                    weekStartDateKey = savedWeekStart,
                    dayPearls = savedSlots.toList(),
                    todayDayIndex = null,
                    totalDaysPlayed = totalDays
                )
            }
            else -> {
                val isBackwardWithinWeek = latestRecorded != null && dateKey < latestRecorded
                PearlWeekState(
                    weekStartDateKey = savedWeekStart,
                    dayPearls = savedSlots.toList(),
                    todayDayIndex = if (isBackwardWithinWeek) null else currentDayIndex,
                    totalDaysPlayed = totalDays
                )
            }
        }
    }

    fun recordRoundCompletedForPearlWeek(dateKey: String = currentDateKey()): PearlWeekCompletionResult {
        return recordRoundCompletedRewards(dateKey).pearlWeekResult
    }

    fun recordRoundCompletedRewards(
        dateKey: String = currentDateKey(),
        random: Random = Random.Default
    ): RoundRewardsResult {
        val totalDays = prefs.getInt("key_pearl_total_days_played", 0)
        val savedWeekStart = prefs.getString("key_pearl_week_start", null)
        val savedSlots = decodePearlSlots(prefs.getString("key_pearl_week_slots", null))
        val existingFriends = getUnlockedAquariumFriendIds()
        val lastFriendDate = prefs.getString("key_aquarium_last_friend_date", null)
        val latestRecorded = getLatestRecordedDate()

        val parsed = weekStartAndDayIndex(dateKey)
        val isBackward = parsed == null ||
            (savedWeekStart != null && parsed.first < savedWeekStart) ||
            (latestRecorded != null && dateKey < latestRecorded)

        if (isBackward) {
            return RoundRewardsResult(
                pearlWeekResult = PearlWeekCompletionResult(
                    state = PearlWeekState(
                        weekStartDateKey = savedWeekStart.orEmpty(),
                        dayPearls = savedSlots.toList(),
                        todayDayIndex = null,
                        totalDaysPlayed = totalDays
                    ),
                    pearlAddedToday = false,
                    newlyUnlockedPearlCrownFish = false
                ),
                unlockedFriendIds = existingFriends,
                newlyUnlockedDailyFriend = null,
                showAquariumFullOnce = false,
                hasTodayFriendArrived = lastFriendDate == dateKey
            )
        }

        val (currentWeekStart, currentDayIndex) = parsed!!
        val slots = if (savedWeekStart == null || currentWeekStart > savedWeekStart) {
            MutableList(7) { false }
        } else {
            savedSlots
        }

        val pearlAddedToday = !slots[currentDayIndex]
        slots[currentDayIndex] = true

        val playedDates = HashSet(prefs.getStringSet("key_pearl_played_dates", emptySet()) ?: emptySet())
        val isNewPlayedDate = playedDates.add(dateKey)
        val updatedTotalDays = if (isNewPlayedDate) {
            maxOf(totalDays + 1, playedDates.size)
        } else {
            totalDays
        }

        val updatedFriends = HashSet(existingFriends)
        val newlyUnlockedCrownFish = slots.all { it } &&
            AquariumCatalog.PEARL_CROWN_FISH_ID !in updatedFriends
        if (newlyUnlockedCrownFish) {
            updatedFriends.add(AquariumCatalog.PEARL_CROWN_FISH_ID)
        }

        var newlyUnlockedDailyFriend: AquariumFriendInfo? = null
        var showAquariumFullOnce = false
        var updatedLastFriendDate = lastFriendDate

        val canAwardDailyFriendToday = lastFriendDate == null || dateKey > lastFriendDate
        if (canAwardDailyFriendToday) {
            val remainingDaily = AquariumCatalog.dailyFriends.filter { it.id !in updatedFriends }
            if (remainingDaily.isNotEmpty()) {
                val chosen = remainingDaily[random.nextInt(remainingDaily.size)]
                updatedFriends.add(chosen.id)
                newlyUnlockedDailyFriend = chosen
                updatedLastFriendDate = dateKey
            }
            val allTwelveCollected = AquariumCatalog.dailyFriends.all { it.id in updatedFriends }
            if (allTwelveCollected && !prefs.getBoolean("key_aquarium_full_shown", false)) {
                showAquariumFullOnce = true
            }
        }

        val editor = prefs.edit()
            .putString("key_pearl_week_start", currentWeekStart)
            .putString("key_pearl_week_slots", encodePearlSlots(slots))
            .putInt("key_pearl_total_days_played", updatedTotalDays)
            .putStringSet("key_pearl_played_dates", playedDates)
            .putString("key_pearl_latest_date", dateKey)
            .putStringSet("key_aquarium_friends", updatedFriends)
        if (updatedLastFriendDate != null) {
            editor.putString("key_aquarium_last_friend_date", updatedLastFriendDate)
        }
        if (showAquariumFullOnce) {
            editor.putBoolean("key_aquarium_full_shown", true)
        }
        editor.apply()

        val pearlState = PearlWeekState(
            weekStartDateKey = currentWeekStart,
            dayPearls = slots.toList(),
            todayDayIndex = currentDayIndex,
            totalDaysPlayed = updatedTotalDays
        )
        return RoundRewardsResult(
            pearlWeekResult = PearlWeekCompletionResult(
                state = pearlState,
                pearlAddedToday = pearlAddedToday,
                newlyUnlockedPearlCrownFish = newlyUnlockedCrownFish
            ),
            unlockedFriendIds = updatedFriends,
            newlyUnlockedDailyFriend = newlyUnlockedDailyFriend,
            showAquariumFullOnce = showAquariumFullOnce,
            hasTodayFriendArrived = updatedLastFriendDate == dateKey
        )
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
        editor.remove("key_unlocked_stickers")
        editor.remove("key_aquarium_friends")
        editor.remove("key_aquarium_last_friend_date")
        editor.remove("key_aquarium_full_shown")
        editor.remove("key_pearl_week_start")
        editor.remove("key_pearl_week_slots")
        editor.remove("key_pearl_total_days_played")
        editor.remove("key_pearl_played_dates")
        editor.remove("key_pearl_latest_date")
        for (mode in GameMode.entries) {
            for (difficulty in Difficulty.entries) {
                editor.remove("best_${mode.name}_${difficulty.name}")
                editor.remove("round_${mode.name}_${difficulty.name}")
            }
        }
        editor.apply()
    }
}
