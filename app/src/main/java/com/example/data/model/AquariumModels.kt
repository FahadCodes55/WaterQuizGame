package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

data class AquariumFriendInfo(
    val id: String,
    val name: String,
    @param:DrawableRes val drawableRes: Int? = null,
    val fallbackEmoji: String,
    val isBonusCrownFish: Boolean = false
)

data class PearlWeekState(
    val weekStartDateKey: String = "",
    val dayPearls: List<Boolean> = List(7) { false },
    val todayDayIndex: Int? = null,
    val totalDaysPlayed: Int = 0
) {
    val pearlsThisWeek: Int get() = dayPearls.count { it }
    val isCompleteWeek: Boolean get() = pearlsThisWeek == 7
}

data class PearlWeekCompletionResult(
    val state: PearlWeekState,
    val pearlAddedToday: Boolean,
    val newlyUnlockedPearlCrownFish: Boolean
)

data class AquariumRevealEvent(
    val friend: AquariumFriendInfo,
    val isAquariumFull: Boolean = false,
    val isPearlCrownCelebration: Boolean = false,
    val showFullOnlyMessage: Boolean = false
)

data class RoundRewardsResult(
    val pearlWeekResult: PearlWeekCompletionResult,
    val unlockedFriendIds: Set<String>,
    val newlyUnlockedDailyFriend: AquariumFriendInfo?,
    val showAquariumFullOnce: Boolean,
    val hasTodayFriendArrived: Boolean
)

object AquariumCatalog {
    const val PEARL_CROWN_FISH_ID = "pearl_crown_fish"
    const val TEACHER_DOLPHIN_ID = "teacher_dolphin"

    val dailyFriends: List<AquariumFriendInfo> = listOf(
        AquariumFriendInfo(
            id = "seahorse",
            name = "Seahorse",
            drawableRes = R.drawable.fish1,
            fallbackEmoji = "\uD83D\uDC20"
        ),
        AquariumFriendInfo(
            id = "angelfish",
            name = "Angelfish",
            drawableRes = R.drawable.fish2,
            fallbackEmoji = "\uD83D\uDC20"
        ),
        AquariumFriendInfo(
            id = "turtle",
            name = "Turtle",
            drawableRes = R.drawable.fish3,
            fallbackEmoji = "\uD83D\uDC22"
        ),
        AquariumFriendInfo(
            id = "pink_fish",
            name = "Pink Spotted Fish",
            drawableRes = R.drawable.fish4,
            fallbackEmoji = "\uD83D\uDC1F"
        ),
        AquariumFriendInfo(
            id = "jellyfish",
            name = "Jellyfish",
            drawableRes = R.drawable.animal_jellyfish,
            fallbackEmoji = "\uD83C\uDF90"
        ),
        AquariumFriendInfo(
            id = "crab",
            name = "Crab",
            drawableRes = R.drawable.animal_crab,
            fallbackEmoji = "\uD83E\uDD80"
        ),
        AquariumFriendInfo(
            id = "starfish",
            name = "Starfish",
            drawableRes = R.drawable.animal_starfish,
            fallbackEmoji = "\u2B50"
        ),
        AquariumFriendInfo(
            id = "octopus",
            name = "Octopus",
            drawableRes = R.drawable.animal_octopus,
            fallbackEmoji = "\uD83D\uDC19"
        ),
        AquariumFriendInfo(
            id = "baby_dolphin",
            name = "Baby Dolphin",
            drawableRes = R.drawable.animal_dolphin,
            fallbackEmoji = "\uD83D\uDC2C"
        ),
        AquariumFriendInfo(
            id = "sea_snail",
            name = "Sea Snail",
            drawableRes = R.drawable.animal_snail,
            fallbackEmoji = "\uD83D\uDC1A"
        ),
        AquariumFriendInfo(
            id = "pufferfish",
            name = "Pufferfish",
            drawableRes = null,
            fallbackEmoji = "\uD83D\uDC21"
        ),
        AquariumFriendInfo(
            id = TEACHER_DOLPHIN_ID,
            name = "Teacher Dolphin",
            drawableRes = R.drawable.teacher,
            fallbackEmoji = "\uD83D\uDC2C"
        )
    )

    val pearlCrownFish: AquariumFriendInfo = AquariumFriendInfo(
        id = PEARL_CROWN_FISH_ID,
        name = "Pearl Crown Fish",
        drawableRes = R.drawable.crown_fish,
        fallbackEmoji = "\uD83D\uDC20",
        isBonusCrownFish = true
    )

    val allFriends: List<AquariumFriendInfo> = dailyFriends + pearlCrownFish

    fun byId(id: String): AquariumFriendInfo? = allFriends.firstOrNull { it.id == id }

    fun migrateLegacyStickerId(legacyId: String): String? {
        val mapped = if (legacyId == "treasure_chest") TEACHER_DOLPHIN_ID else legacyId
        return if (allFriends.any { it.id == mapped }) mapped else null
    }
}
