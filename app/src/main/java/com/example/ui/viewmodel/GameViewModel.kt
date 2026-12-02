package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.generator.EnglishQuestionBank
import com.example.data.generator.MathQuestionGenerator
import com.example.data.model.AquariumCatalog
import com.example.data.model.AquariumRevealEvent
import com.example.data.model.Difficulty
import com.example.data.model.DiverAnimationState
import com.example.data.model.DiverCatalog
import com.example.data.model.DiverCharacterInfo
import com.example.data.model.EnglishLevel
import com.example.data.model.EnglishProgressionCatalog
import com.example.data.model.GameMode
import com.example.data.model.LearningHelpFormatter
import com.example.data.model.LearningHelpState
import com.example.data.model.MathLevel
import com.example.data.model.MathProgressionCatalog
import com.example.data.model.PearlWeekState
import com.example.data.model.Question
import com.example.data.model.RoundRewardsResult
import com.example.data.model.RoundStats
import com.example.data.model.ZoneCatalog
import com.example.data.model.ZoneInfo
import com.example.data.repository.GameProgressRepository
import com.example.ui.components.BubbleState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

sealed interface GameScreenState {
    data object Home : GameScreenState
    data object Playing : GameScreenState
    data class RoundComplete(val stats: RoundStats) : GameScreenState
    data class ZoneTravel(
        val fromZone: ZoneInfo,
        val toZone: ZoneInfo,
        val nextRoundNumber: Int,
        val nextMathLevel: MathLevel? = null,
        val nextEnglishLevel: EnglishLevel? = null
    ) : GameScreenState
    data class LevelUp(
        val mode: GameMode,
        val completedLevelName: String,
        val completedLevelTotalRounds: Int,
        val nextLevelName: String,
        val isNextHard: Boolean,
        val nextMathLevel: MathLevel? = null,
        val nextEnglishLevel: EnglishLevel? = null,
        val levelStars: Int,
        val fromZone: ZoneInfo,
        val toZone: ZoneInfo
    ) : GameScreenState
    data class MathChampion(
        val mode: GameMode = GameMode.MATH,
        val hardStars: Int,
        val hardTotalRounds: Int = MathLevel.HARD.totalRounds,
        val totalStars: Int
    ) : GameScreenState
    data object GameOver : GameScreenState
    data object Settings : GameScreenState
    data object PrivacyPolicy : GameScreenState
    data object MyAquarium : GameScreenState
    data class Tutorial(val fromSettings: Boolean = false) : GameScreenState
}

enum class PostRevealAction {
    HOME,
    NEXT_ROUND,
    RETRY
}

data class GameUiState(
    val screen: GameScreenState = GameScreenState.Home,
    val selectedMode: GameMode = GameMode.MATH,
    val selectedDifficulty: Difficulty = Difficulty.EASY,
    val isSelectingLevel: Boolean = false,
    val totalStars: Int = 0,
    val isMusicEnabled: Boolean = true,
    val musicVolume: Float = 0.65f,
    val isSfxEnabled: Boolean = true,
    val isMuted: Boolean = false,
    val currentSavedRound: Int = 1,
    val unlockedCharacterIds: Set<String> = setOf(DiverCatalog.OLLIE.id),
    val selectedCharacterId: String = DiverCatalog.OLLIE.id,
    val hasInteractedWithCarousel: Boolean = false,
    val unlockedAquariumFriendIds: Set<String> = emptySet(),
    val hasTodayFriendArrived: Boolean = false,
    val isDailyGiftAvailable: Boolean = false,
    val dailyGiftClaimedMessage: String? = null,
    val pearlWeekState: PearlWeekState = PearlWeekState(),
    val pendingPearlPopDayIndex: Int? = null,
    val pendingAquariumReveals: List<AquariumRevealEvent> = emptyList(),
    val isRevealOverlayVisible: Boolean = false,
    val pendingPostRevealAction: PostRevealAction? = null,

    // Math 15-round progression state
    val mathMediumUnlocked: Boolean = false,
    val mathHardUnlocked: Boolean = false,
    val mathBeginnerRound: Int = 1,
    val mathMediumRound: Int = 1,
    val mathHardRound: Int = 1,
    val activeMathLevel: MathLevel = MathLevel.BEGINNER,

    // English 15-round progression state (saved separately from Math)
    val englishMediumUnlocked: Boolean = false,
    val englishHardUnlocked: Boolean = false,
    val englishBeginnerRound: Int = 1,
    val englishMediumRound: Int = 1,
    val englishHardRound: Int = 1,
    val activeEnglishLevel: EnglishLevel = EnglishLevel.BEGINNER,

    val activeRoundInLevel: Int = 1,

    // Round gameplay state
    val roundNumber: Int = 1,
    val currentQuestion: Question? = null,
    val currentStep: Int = 0, // 0 to 8
    val totalSteps: Int = 8,
    val lives: Int = 3,
    val mistakesThisRound: Int = 0,
    val timerRemainingMs: Long = 25000L,
    val timerTotalMs: Long = 25000L,

    // Feedback & Animations
    val bubbleStates: List<BubbleState> = List(4) { BubbleState.DEFAULT },
    val diverAnimation: DiverAnimationState = DiverAnimationState.IDLE,
    val feedbackMessage: String? = null,
    val learningHelp: LearningHelpState? = null,
    val isProcessingAnswer: Boolean = false,
    val isQuestionAppearing: Boolean = false,
    val isCharacterSwimmingIn: Boolean = false,
    val isRoundWinSwimmingUp: Boolean = false,
    val isHintPopupVisible: Boolean = false,
    val roundSessionId: Long = 0L,
    val questionSequenceId: Long = 0L,
    val isAppInBackground: Boolean = false
)

internal const val LEARNING_HELP_DURATION_MS = 1550L

class GameViewModel private constructor(
    application: Application,
    private val repository: GameProgressRepository
) : AndroidViewModel(application) {
    constructor(application: Application) : this(
        application = application,
        repository = GameProgressRepository(application.applicationContext)
    )

    internal constructor(
        application: Application,
        dateProvider: () -> String
    ) : this(
        application = application,
        repository = GameProgressRepository(application.applicationContext, dateProvider)
    )

    val soundManager = SoundManager(application.applicationContext)
    private val launchDateKey: String = repository.currentDateKey()
    private val initialAquariumFriends: Set<String> = repository.getUnlockedAquariumFriendIds()
    private val initialHasTodayFriendArrived: Boolean = repository.hasTodayFriendArrived(launchDateKey)
    private val initialDailyGiftAvailable: Boolean = repository.isDailyGiftAvailable(launchDateKey)
    private val initialPearlWeekState: PearlWeekState = repository.getPearlWeekState(launchDateKey)

    private val _uiState = MutableStateFlow(
        GameUiState(
            screen = if (repository.isTutorialSeen()) {
                GameScreenState.Home
            } else {
                GameScreenState.Tutorial(fromSettings = false)
            },
            totalStars = repository.getTotalStars(),
            isMusicEnabled = repository.isMusicEnabled(),
            musicVolume = repository.getMusicVolume(),
            isSfxEnabled = repository.isSoundEffectsEnabled(),
            isMuted = repository.isMuted(),
            currentSavedRound = repository.getMathRound(MathLevel.BEGINNER),
            roundNumber = repository.getMathRound(MathLevel.BEGINNER),
            unlockedCharacterIds = repository.getUnlockedCharacterIds(),
            selectedCharacterId = repository.getSelectedCharacterId(),
            unlockedAquariumFriendIds = initialAquariumFriends,
            hasTodayFriendArrived = initialHasTodayFriendArrived,
            isDailyGiftAvailable = initialDailyGiftAvailable,
            pearlWeekState = initialPearlWeekState,
            mathMediumUnlocked = repository.isMathMediumUnlocked(),
            mathHardUnlocked = repository.isMathHardUnlocked(),
            mathBeginnerRound = repository.getMathRound(MathLevel.BEGINNER),
            mathMediumRound = repository.getMathRound(MathLevel.MEDIUM),
            mathHardRound = repository.getMathRound(MathLevel.HARD),
            englishMediumUnlocked = repository.isEnglishMediumUnlocked(),
            englishHardUnlocked = repository.isEnglishHardUnlocked(),
            englishBeginnerRound = repository.getEnglishRound(EnglishLevel.BEGINNER),
            englishMediumRound = repository.getEnglishRound(EnglishLevel.MEDIUM),
            englishHardRound = repository.getEnglishRound(EnglishLevel.HARD)
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var actionJob: Job? = null
    private var swimUpCompletion: CompletableDeferred<Unit>? = null

    init {
        soundManager.musicVolume = repository.getMusicVolume()
        soundManager.isSfxEnabled = repository.isSoundEffectsEnabled()
        soundManager.isMusicEnabled = repository.isMusicEnabled()
    }

    fun playTap() {
        soundManager.playTap()
    }

    fun markCarouselInteracted() {
        if (!_uiState.value.hasInteractedWithCarousel) {
            _uiState.update { it.copy(hasInteractedWithCarousel = true) }
        }
    }

    fun unlockCharacter(character: DiverCharacterInfo) {
        markCarouselInteracted()
        val totalStars = repository.getTotalStars()
        if (totalStars < character.unlockStars) return

        repository.unlockCharacter(character.id)
        repository.setSelectedCharacterId(character.id)
        soundManager.playCharacterUnlock()
        _uiState.update {
            it.copy(
                unlockedCharacterIds = repository.getUnlockedCharacterIds(),
                selectedCharacterId = character.id
            )
        }
    }

    fun selectCharacter(character: DiverCharacterInfo) {
        markCarouselInteracted()
        val unlocked = repository.getUnlockedCharacterIds()
        if (character.id !in unlocked) return

        repository.setSelectedCharacterId(character.id)
        soundManager.playTap()
        _uiState.update {
            it.copy(selectedCharacterId = character.id)
        }
    }

    fun selectMode(mode: GameMode) {
        soundManager.playTap()
        _uiState.update {
            it.copy(
                selectedMode = mode,
                isSelectingLevel = true,
                mathMediumUnlocked = repository.isMathMediumUnlocked(),
                mathHardUnlocked = repository.isMathHardUnlocked(),
                mathBeginnerRound = repository.getMathRound(MathLevel.BEGINNER),
                mathMediumRound = repository.getMathRound(MathLevel.MEDIUM),
                mathHardRound = repository.getMathRound(MathLevel.HARD),
                englishMediumUnlocked = repository.isEnglishMediumUnlocked(),
                englishHardUnlocked = repository.isEnglishHardUnlocked(),
                englishBeginnerRound = repository.getEnglishRound(EnglishLevel.BEGINNER),
                englishMediumRound = repository.getEnglishRound(EnglishLevel.MEDIUM),
                englishHardRound = repository.getEnglishRound(EnglishLevel.HARD)
            )
        }
    }

    fun backToSubjectStep() {
        soundManager.playTap()
        _uiState.update { it.copy(isSelectingLevel = false) }
    }

    fun startMathLevel(level: MathLevel) {
        val unlocked = when (level) {
            MathLevel.BEGINNER -> true
            MathLevel.MEDIUM -> repository.isMathMediumUnlocked()
            MathLevel.HARD -> repository.isMathHardUnlocked()
        }
        if (!unlocked) return

        soundManager.playTap()
        val savedRound = repository.getMathRound(level)
        _uiState.update {
            it.copy(
                selectedMode = GameMode.MATH,
                isSelectingLevel = false
            )
        }
        startMathRound(level = level, roundInLevel = savedRound)
    }

    fun startEnglishLevel(level: EnglishLevel) {
        val unlocked = when (level) {
            EnglishLevel.BEGINNER -> true
            EnglishLevel.MEDIUM -> repository.isEnglishMediumUnlocked()
            EnglishLevel.HARD -> repository.isEnglishHardUnlocked()
        }
        if (!unlocked) return

        soundManager.playTap()
        val savedRound = repository.getEnglishRound(level)
        _uiState.update {
            it.copy(
                selectedMode = GameMode.ENGLISH,
                isSelectingLevel = false
            )
        }
        startEnglishRound(level = level, roundInLevel = savedRound)
    }

    fun startLevel(difficulty: Difficulty) {
        val level = when (difficulty) {
            Difficulty.EASY -> EnglishLevel.BEGINNER
            Difficulty.MEDIUM -> EnglishLevel.MEDIUM
            Difficulty.HARD -> EnglishLevel.HARD
        }
        startEnglishLevel(level)
    }

    fun selectDifficulty(difficulty: Difficulty) {
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        repository.setMusicEnabled(enabled)
        soundManager.isMusicEnabled = enabled
        soundManager.playTap()
        _uiState.update { state ->
            state.copy(
                isMusicEnabled = enabled,
                isMuted = !enabled && !state.isSfxEnabled
            )
        }
    }

    fun setMusicVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        repository.setMusicVolume(clamped)
        soundManager.musicVolume = clamped
        _uiState.update { it.copy(musicVolume = clamped) }
    }

    fun setSfxEnabled(enabled: Boolean) {
        repository.setSoundEffectsEnabled(enabled)
        soundManager.isSfxEnabled = enabled
        if (enabled) {
            soundManager.playTap()
        }
        _uiState.update { state ->
            state.copy(
                isSfxEnabled = enabled,
                isMuted = !state.isMusicEnabled && !enabled
            )
        }
    }

    fun toggleMute() {
        val newMuted = !_uiState.value.isMuted
        val newEnabled = !newMuted
        repository.setMuted(newMuted)
        soundManager.isSfxEnabled = newEnabled
        soundManager.isMusicEnabled = newEnabled
        if (newEnabled) {
            soundManager.playTap()
        }
        _uiState.update {
            it.copy(
                isMusicEnabled = newEnabled,
                isSfxEnabled = newEnabled,
                isMuted = newMuted
            )
        }
    }

    fun resetAllProgress() {
        repository.resetAllProgress()
        MathQuestionGenerator.resetHistory()
        EnglishQuestionBank.resetHistory()
        _uiState.update {
            it.copy(
                totalStars = 0,
                unlockedCharacterIds = setOf(DiverCatalog.OLLIE.id),
                selectedCharacterId = DiverCatalog.OLLIE.id,
                unlockedAquariumFriendIds = emptySet(),
                hasTodayFriendArrived = false,
                dailyGiftClaimedMessage = null,
                pearlWeekState = repository.getPearlWeekState(launchDateKey),
                pendingPearlPopDayIndex = null,
                pendingAquariumReveals = emptyList(),
                isRevealOverlayVisible = false,
                pendingPostRevealAction = null,
                currentSavedRound = 1,
                roundNumber = 1,
                mathMediumUnlocked = false,
                mathHardUnlocked = false,
                mathBeginnerRound = 1,
                mathMediumRound = 1,
                mathHardRound = 1,
                activeMathLevel = MathLevel.BEGINNER,
                englishMediumUnlocked = false,
                englishHardUnlocked = false,
                englishBeginnerRound = 1,
                englishMediumRound = 1,
                englishHardRound = 1,
                activeEnglishLevel = EnglishLevel.BEGINNER,
                activeRoundInLevel = 1
            )
        }
    }

    fun startNewGame() {
        val state = _uiState.value
        if (state.selectedMode == GameMode.MATH) {
            startMathRound(state.activeMathLevel, state.activeRoundInLevel)
        } else {
            startEnglishRound(state.activeEnglishLevel, state.activeRoundInLevel)
        }
    }

    fun nextRound() {
        val state = _uiState.value
        if (state.selectedMode == GameMode.MATH) {
            val level = state.activeMathLevel
            val roundInLevel = state.activeRoundInLevel
            val currentGlobal = state.roundNumber
            if (roundInLevel < level.totalRounds) {
                val nextInLevel = roundInLevel + 1
                val nextGlobal = MathProgressionCatalog.globalRoundFor(level, nextInLevel)
                soundManager.playTap()
                _uiState.update {
                    it.copy(
                        screen = GameScreenState.ZoneTravel(
                            fromZone = ZoneCatalog.zoneForRound(currentGlobal),
                            toZone = ZoneCatalog.zoneForRound(nextGlobal),
                            nextRoundNumber = nextInLevel,
                            nextMathLevel = level
                        )
                    )
                }
            } else {
                val nextLevel = MathProgressionCatalog.nextLevelAfter(level)
                if (nextLevel != null) {
                    val nextGlobal = MathProgressionCatalog.globalRoundFor(nextLevel, 1)
                    soundManager.playLevelUp()
                    _uiState.update {
                        it.copy(
                            screen = GameScreenState.LevelUp(
                                mode = GameMode.MATH,
                                completedLevelName = level.displayName,
                                completedLevelTotalRounds = level.totalRounds,
                                nextLevelName = nextLevel.displayName,
                                isNextHard = nextLevel == MathLevel.HARD,
                                nextMathLevel = nextLevel,
                                levelStars = repository.getMathLevelStars(level),
                                fromZone = ZoneCatalog.zoneForRound(currentGlobal),
                                toZone = ZoneCatalog.zoneForRound(nextGlobal)
                            )
                        )
                    }
                } else {
                    soundManager.playLevelUp()
                    _uiState.update {
                        it.copy(
                            screen = GameScreenState.MathChampion(
                                mode = GameMode.MATH,
                                hardStars = repository.getMathLevelStars(MathLevel.HARD),
                                hardTotalRounds = MathLevel.HARD.totalRounds,
                                totalStars = repository.getTotalStars()
                            )
                        )
                    }
                }
            }
        } else {
            val level = state.activeEnglishLevel
            val roundInLevel = state.activeRoundInLevel
            val currentGlobal = state.roundNumber
            if (roundInLevel < level.totalRounds) {
                val nextInLevel = roundInLevel + 1
                val nextGlobal = EnglishProgressionCatalog.globalRoundFor(level, nextInLevel)
                soundManager.playTap()
                _uiState.update {
                    it.copy(
                        screen = GameScreenState.ZoneTravel(
                            fromZone = ZoneCatalog.zoneForRound(currentGlobal),
                            toZone = ZoneCatalog.zoneForRound(nextGlobal),
                            nextRoundNumber = nextInLevel,
                            nextEnglishLevel = level
                        )
                    )
                }
            } else {
                val nextLevel = EnglishProgressionCatalog.nextLevelAfter(level)
                if (nextLevel != null) {
                    val nextGlobal = EnglishProgressionCatalog.globalRoundFor(nextLevel, 1)
                    soundManager.playLevelUp()
                    _uiState.update {
                        it.copy(
                            screen = GameScreenState.LevelUp(
                                mode = GameMode.ENGLISH,
                                completedLevelName = level.displayName,
                                completedLevelTotalRounds = level.totalRounds,
                                nextLevelName = nextLevel.displayName,
                                isNextHard = nextLevel == EnglishLevel.HARD,
                                nextEnglishLevel = nextLevel,
                                levelStars = repository.getEnglishLevelStars(level),
                                fromZone = ZoneCatalog.zoneForRound(currentGlobal),
                                toZone = ZoneCatalog.zoneForRound(nextGlobal)
                            )
                        )
                    }
                } else {
                    soundManager.playLevelUp()
                    _uiState.update {
                        it.copy(
                            screen = GameScreenState.MathChampion(
                                mode = GameMode.ENGLISH,
                                hardStars = repository.getEnglishLevelStars(EnglishLevel.HARD),
                                hardTotalRounds = EnglishLevel.HARD.totalRounds,
                                totalStars = repository.getTotalStars()
                            )
                        )
                    }
                }
            }
        }
    }

    fun proceedFromLevelUp(levelUp: GameScreenState.LevelUp) {
        soundManager.playTap()
        _uiState.update {
            it.copy(
                screen = GameScreenState.ZoneTravel(
                    fromZone = levelUp.fromZone,
                    toZone = levelUp.toZone,
                    nextRoundNumber = 1,
                    nextMathLevel = levelUp.nextMathLevel,
                    nextEnglishLevel = levelUp.nextEnglishLevel
                )
            )
        }
    }

    fun replayHardFromChampion() {
        soundManager.playTap()
        if (_uiState.value.selectedMode == GameMode.MATH) {
            repository.saveMathRound(MathLevel.HARD, 1)
            startMathRound(level = MathLevel.HARD, roundInLevel = 1)
        } else {
            repository.saveEnglishRound(EnglishLevel.HARD, 1)
            startEnglishRound(level = EnglishLevel.HARD, roundInLevel = 1)
        }
    }

    fun completeZoneTravel(
        nextRoundNumber: Int,
        nextMathLevel: MathLevel? = null,
        nextEnglishLevel: EnglishLevel? = null
    ) {
        if (_uiState.value.selectedMode == GameMode.MATH) {
            val level = nextMathLevel ?: _uiState.value.activeMathLevel
            startMathRound(level = level, roundInLevel = nextRoundNumber)
        } else {
            val level = nextEnglishLevel ?: _uiState.value.activeEnglishLevel
            startEnglishRound(level = level, roundInLevel = nextRoundNumber)
        }
    }

    fun retryRound() {
        soundManager.playTap()
        val state = _uiState.value
        if (state.selectedMode == GameMode.MATH) {
            startMathRound(level = state.activeMathLevel, roundInLevel = state.activeRoundInLevel)
        } else {
            startEnglishRound(level = state.activeEnglishLevel, roundInLevel = state.activeRoundInLevel)
        }
    }

    fun openSettings() {
        soundManager.playTap()
        _uiState.update {
            it.copy(screen = GameScreenState.Settings)
        }
    }

    fun openPrivacyPolicy() {
        soundManager.playTap()
        _uiState.update {
            it.copy(screen = GameScreenState.PrivacyPolicy)
        }
    }

    fun openAquarium() {
        _uiState.update {
            it.copy(
                screen = GameScreenState.MyAquarium,
                unlockedAquariumFriendIds = repository.getUnlockedAquariumFriendIds(),
                hasTodayFriendArrived = repository.hasTodayFriendArrived(launchDateKey)
            )
        }
    }

    fun claimDailyGift() {
        if (!_uiState.value.isDailyGiftAvailable) return
        val claimed = repository.claimDailyGift(launchDateKey)
        if (!claimed) {
            _uiState.update { it.copy(isDailyGiftAvailable = false) }
            return
        }
        val updatedStars = repository.getTotalStars()
        soundManager.playCorrect()
        _uiState.update {
            it.copy(
                totalStars = updatedStars,
                isDailyGiftAvailable = false,
                dailyGiftClaimedMessage = "+1 Bonus Star!"
            )
        }
    }

    fun dismissDailyGiftMessage() {
        if (_uiState.value.dailyGiftClaimedMessage != null) {
            _uiState.update { it.copy(dailyGiftClaimedMessage = null) }
        }
    }

    fun showPendingReveal() {
        if (_uiState.value.pendingAquariumReveals.isNotEmpty() && !_uiState.value.isRevealOverlayVisible) {
            _uiState.update { it.copy(isRevealOverlayVisible = true) }
        }
    }

    fun onResultActionWithReveal(action: PostRevealAction) {
        if (_uiState.value.pendingAquariumReveals.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    isRevealOverlayVisible = true,
                    pendingPostRevealAction = action
                )
            }
        } else {
            executePostRevealAction(action)
        }
    }

    fun dismissCurrentReveal() {
        val current = _uiState.value
        val remaining = current.pendingAquariumReveals.drop(1)
        if (remaining.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    pendingAquariumReveals = remaining,
                    isRevealOverlayVisible = true
                )
            }
            return
        }
        val actionToRun = current.pendingPostRevealAction
        _uiState.update {
            it.copy(
                pendingAquariumReveals = emptyList(),
                isRevealOverlayVisible = false,
                pendingPostRevealAction = null
            )
        }
        if (actionToRun != null) {
            executePostRevealAction(actionToRun)
        }
    }

    fun openAquariumFromReveal() {
        _uiState.update {
            it.copy(
                pendingAquariumReveals = emptyList(),
                isRevealOverlayVisible = false,
                pendingPostRevealAction = null,
                screen = GameScreenState.MyAquarium,
                unlockedAquariumFriendIds = repository.getUnlockedAquariumFriendIds(),
                hasTodayFriendArrived = repository.hasTodayFriendArrived(launchDateKey)
            )
        }
    }

    fun onPearlPopAnimationFinished() {
        if (_uiState.value.pendingPearlPopDayIndex != null) {
            _uiState.update { it.copy(pendingPearlPopDayIndex = null) }
        }
    }

    private fun executePostRevealAction(action: PostRevealAction) {
        when (action) {
            PostRevealAction.HOME -> returnToHome()
            PostRevealAction.NEXT_ROUND -> nextRound()
            PostRevealAction.RETRY -> retryRound()
        }
    }

    fun openTutorialFromSettings() {
        _uiState.update {
            it.copy(screen = GameScreenState.Tutorial(fromSettings = true))
        }
    }

    fun completeTutorial() {
        repository.setTutorialSeen(true)
        val returnToSettings = (_uiState.value.screen as? GameScreenState.Tutorial)?.fromSettings == true
        _uiState.update {
            it.copy(
                screen = if (returnToSettings) GameScreenState.Settings else GameScreenState.Home
            )
        }
    }

    fun returnToHome() {
        if (_uiState.value.screen != GameScreenState.Home &&
            _uiState.value.screen != GameScreenState.MyAquarium
        ) {
            soundManager.playTap()
        }
        timerJob?.cancel()
        actionJob?.cancel()
        swimUpCompletion?.cancel()
        swimUpCompletion = null
        _uiState.update {
            it.copy(
                screen = GameScreenState.Home,
                isSelectingLevel = false,
                totalStars = repository.getTotalStars(),
                unlockedAquariumFriendIds = repository.getUnlockedAquariumFriendIds(),
                hasTodayFriendArrived = repository.hasTodayFriendArrived(launchDateKey),
                pearlWeekState = repository.getPearlWeekState(launchDateKey),
                pendingAquariumReveals = emptyList(),
                isRevealOverlayVisible = false,
                pendingPostRevealAction = null,
                mathMediumUnlocked = repository.isMathMediumUnlocked(),
                mathHardUnlocked = repository.isMathHardUnlocked(),
                mathBeginnerRound = repository.getMathRound(MathLevel.BEGINNER),
                mathMediumRound = repository.getMathRound(MathLevel.MEDIUM),
                mathHardRound = repository.getMathRound(MathLevel.HARD),
                englishMediumUnlocked = repository.isEnglishMediumUnlocked(),
                englishHardUnlocked = repository.isEnglishHardUnlocked(),
                englishBeginnerRound = repository.getEnglishRound(EnglishLevel.BEGINNER),
                englishMediumRound = repository.getEnglishRound(EnglishLevel.MEDIUM),
                englishHardRound = repository.getEnglishRound(EnglishLevel.HARD),
                diverAnimation = DiverAnimationState.IDLE,
                feedbackMessage = null,
                learningHelp = null,
                isProcessingAnswer = false,
                isQuestionAppearing = false,
                isCharacterSwimmingIn = false,
                isRoundWinSwimmingUp = false,
                isHintPopupVisible = false
            )
        }
    }

    private fun startMathRound(level: MathLevel, roundInLevel: Int) {
        timerJob?.cancel()
        actionJob?.cancel()
        swimUpCompletion?.cancel()
        swimUpCompletion = null
        val safeRound = roundInLevel.coerceIn(1, level.totalRounds)
        val globalRound = MathProgressionCatalog.globalRoundFor(level, safeRound)
        repository.saveMathRound(level, safeRound)

        MathQuestionGenerator.resetRoundHistory()
        val firstQuestion = MathQuestionGenerator.generateQuestion(
            level = level,
            roundInLevel = safeRound,
            questionIndexInRound = 0
        )

        val roundSeconds = MathProgressionCatalog.timerSecondsForQuestion(level, safeRound, firstQuestion)
        val roundDurationMs = roundSeconds * 1000L

        _uiState.update {
            it.copy(
                screen = GameScreenState.Playing,
                selectedMode = GameMode.MATH,
                activeMathLevel = level,
                activeRoundInLevel = safeRound,
                roundNumber = globalRound,
                currentStep = 0,
                lives = 3,
                mistakesThisRound = 0,
                currentQuestion = firstQuestion,
                timerTotalMs = roundDurationMs,
                timerRemainingMs = roundDurationMs,
                bubbleStates = List(4) { BubbleState.DEFAULT },
                diverAnimation = DiverAnimationState.SWIM_IN,
                feedbackMessage = null,
                learningHelp = null,
                isProcessingAnswer = false,
                isQuestionAppearing = true,
                isCharacterSwimmingIn = true,
                isRoundWinSwimmingUp = false,
                isHintPopupVisible = false,
                roundSessionId = it.roundSessionId + 1L,
                questionSequenceId = it.questionSequenceId + 1L,
                mathMediumUnlocked = repository.isMathMediumUnlocked(),
                mathHardUnlocked = repository.isMathHardUnlocked(),
                mathBeginnerRound = repository.getMathRound(MathLevel.BEGINNER),
                mathMediumRound = repository.getMathRound(MathLevel.MEDIUM),
                mathHardRound = repository.getMathRound(MathLevel.HARD)
            )
        }

        startTimer()
    }

    private fun startEnglishRound(level: EnglishLevel, roundInLevel: Int) {
        timerJob?.cancel()
        actionJob?.cancel()
        swimUpCompletion?.cancel()
        swimUpCompletion = null
        val safeRound = roundInLevel.coerceIn(1, level.totalRounds)
        val globalRound = EnglishProgressionCatalog.globalRoundFor(level, safeRound)
        repository.saveEnglishRound(level, safeRound)

        EnglishQuestionBank.resetRoundHistory()
        val firstQuestion = EnglishQuestionBank.generateQuestion(
            level = level,
            roundInLevel = safeRound,
            questionIndexInRound = 0
        )

        val roundSeconds = EnglishProgressionCatalog.timerSecondsForQuestion(level, safeRound, firstQuestion)
        val roundDurationMs = roundSeconds * 1000L

        _uiState.update {
            it.copy(
                screen = GameScreenState.Playing,
                selectedMode = GameMode.ENGLISH,
                activeEnglishLevel = level,
                activeRoundInLevel = safeRound,
                roundNumber = globalRound,
                currentSavedRound = globalRound,
                currentStep = 0,
                lives = 3,
                mistakesThisRound = 0,
                currentQuestion = firstQuestion,
                timerTotalMs = roundDurationMs,
                timerRemainingMs = roundDurationMs,
                bubbleStates = List(4) { BubbleState.DEFAULT },
                diverAnimation = DiverAnimationState.SWIM_IN,
                feedbackMessage = null,
                learningHelp = null,
                isProcessingAnswer = false,
                isQuestionAppearing = true,
                isCharacterSwimmingIn = true,
                isRoundWinSwimmingUp = false,
                isHintPopupVisible = false,
                roundSessionId = it.roundSessionId + 1L,
                questionSequenceId = it.questionSequenceId + 1L,
                englishMediumUnlocked = repository.isEnglishMediumUnlocked(),
                englishHardUnlocked = repository.isEnglishHardUnlocked(),
                englishBeginnerRound = repository.getEnglishRound(EnglishLevel.BEGINNER),
                englishMediumRound = repository.getEnglishRound(EnglishLevel.MEDIUM),
                englishHardRound = repository.getEnglishRound(EnglishLevel.HARD)
            )
        }

        startTimer()
    }

    fun onQuestionBubbleAppeared() {
        _uiState.update {
            if (it.isQuestionAppearing) it.copy(isQuestionAppearing = false) else it
        }
    }

    fun onCharacterSettled() {
        _uiState.update { state ->
            if (state.isCharacterSwimmingIn || state.diverAnimation == DiverAnimationState.SWIM_IN) {
                state.copy(
                    isCharacterSwimmingIn = false,
                    diverAnimation = if (state.diverAnimation == DiverAnimationState.SWIM_IN) {
                        DiverAnimationState.IDLE
                    } else {
                        state.diverAnimation
                    }
                )
            } else {
                state
            }
        }
    }

    fun onRoundWinSwimUpCompleted() {
        swimUpCompletion?.complete(Unit)
    }

    private fun fetchNextQuestion(questionIndexInRound: Int): Question {
        val state = _uiState.value
        return when (state.selectedMode) {
            GameMode.MATH -> MathQuestionGenerator.generateQuestion(
                level = state.activeMathLevel,
                roundInLevel = state.activeRoundInLevel,
                questionIndexInRound = questionIndexInRound
            )
            GameMode.ENGLISH -> EnglishQuestionBank.generateQuestion(
                level = state.activeEnglishLevel,
                roundInLevel = state.activeRoundInLevel,
                questionIndexInRound = questionIndexInRound
            )
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            val tickInterval = 100L
            while (_uiState.value.timerRemainingMs > 0 && _uiState.value.screen == GameScreenState.Playing) {
                delay(tickInterval)
                val current = _uiState.value
                if (!current.isProcessingAnswer &&
                    !current.isQuestionAppearing &&
                    !current.isCharacterSwimmingIn &&
                    !current.isAppInBackground
                ) {
                    _uiState.update {
                        val newTime = (it.timerRemainingMs - tickInterval).coerceAtLeast(0L)
                        it.copy(timerRemainingMs = newTime)
                    }
                }
            }

            if (_uiState.value.timerRemainingMs <= 0 && _uiState.value.screen == GameScreenState.Playing) {
                handleTimeout()
            }
        }
    }

    fun onHintButtonClicked() {
        val state = _uiState.value
        if (state.screen != GameScreenState.Playing ||
            state.isProcessingAnswer ||
            state.isCharacterSwimmingIn ||
            state.isRoundWinSwimmingUp ||
            state.learningHelp != null
        ) return
        val clue = state.currentQuestion?.clue?.trim().orEmpty()
        if (clue.isEmpty()) return

        _uiState.update {
            if (it.isHintPopupVisible) it else it.copy(isHintPopupVisible = true)
        }
    }

    fun dismissHintPopup() {
        _uiState.update {
            if (it.isHintPopupVisible) it.copy(isHintPopupVisible = false) else it
        }
    }

    fun onAnswerClicked(optionIndex: Int) {
        val state = _uiState.value
        if (state.isProcessingAnswer ||
            state.isCharacterSwimmingIn ||
            state.isRoundWinSwimmingUp ||
            state.screen != GameScreenState.Playing
        ) return
        val question = state.currentQuestion ?: return

        if (state.isHintPopupVisible) {
            _uiState.update { it.copy(isHintPopupVisible = false) }
        }

        if (optionIndex == question.correctIndex) {
            handleCorrectAnswer(optionIndex)
        } else {
            handleWrongAnswer(optionIndex)
        }
    }

    private fun handleCorrectAnswer(optionIndex: Int) {
        actionJob?.cancel()
        actionJob = viewModelScope.launch {
            _uiState.update { it.copy(isProcessingAnswer = true) }
            soundManager.playCorrect()

            // 1. Pop bubble & animate diver upward one step
            val updatedBubbles = _uiState.value.bubbleStates.mapIndexed { i, s ->
                if (i == optionIndex) BubbleState.CORRECT_POPPING else BubbleState.DISABLED
            }
            val newStep = _uiState.value.currentStep + 1

            _uiState.update {
                it.copy(
                    bubbleStates = updatedBubbles,
                    currentStep = newStep,
                    diverAnimation = DiverAnimationState.HAPPY_BOUNCE,
                    feedbackMessage = getRandomPraise()
                )
            }

            delay(650)
            if (_uiState.value.screen != GameScreenState.Playing) return@launch

            // Check if round complete (8 correct answers)
            if (newStep >= _uiState.value.totalSteps) {
                timerJob?.cancel()

                // Swim straight up off the top of the screen over the video background (no extra sound)
                val completion = CompletableDeferred<Unit>()
                swimUpCompletion = completion
                _uiState.update {
                    it.copy(
                        bubbleStates = List(4) { BubbleState.DISABLED },
                        diverAnimation = DiverAnimationState.SWIM_UP,
                        isRoundWinSwimmingUp = true,
                        feedbackMessage = null,
                        learningHelp = null
                    )
                }
                withTimeoutOrNull(1800L) {
                    completion.await()
                }
                swimUpCompletion = null
                if (_uiState.value.screen != GameScreenState.Playing) return@launch
                val state = _uiState.value
                val mistakes = state.mistakesThisRound
                val stars = when {
                    mistakes == 0 -> 3
                    mistakes <= 2 -> 2
                    else -> 1
                }
                val updatedStars = repository.addStars(stars)
                val rewards = repository.recordRoundCompletedRewards(launchDateKey)
                val reveals = buildRevealEvents(rewards)
                soundManager.playRoundWin()
                if (rewards.pearlWeekResult.newlyUnlockedPearlCrownFish) {
                    soundManager.playCharacterUnlock()
                }

                if (state.selectedMode == GameMode.MATH) {
                    val level = state.activeMathLevel
                    val completedRoundInLevel = state.activeRoundInLevel
                    repository.recordMathRoundStars(level, completedRoundInLevel, stars)

                    if (completedRoundInLevel < level.totalRounds) {
                        repository.saveMathRound(level, completedRoundInLevel + 1)
                    } else {
                        // Finished final round of this level: unlock next & reset replay counter to 1
                        when (level) {
                            MathLevel.BEGINNER -> repository.unlockMathMedium()
                            MathLevel.MEDIUM -> repository.unlockMathHard()
                            MathLevel.HARD -> Unit
                        }
                        repository.saveMathRound(level, 1)
                    }

                    val stats = RoundStats(
                        roundNumber = completedRoundInLevel,
                        totalQuestions = state.totalSteps,
                        correctCount = newStep,
                        mistakes = mistakes,
                        starsEarned = stars
                    )

                    _uiState.update {
                        it.copy(
                            screen = GameScreenState.RoundComplete(stats),
                            totalStars = updatedStars,
                            unlockedAquariumFriendIds = rewards.unlockedFriendIds,
                            hasTodayFriendArrived = rewards.hasTodayFriendArrived,
                            pearlWeekState = rewards.pearlWeekResult.state,
                            pendingPearlPopDayIndex = if (rewards.pearlWeekResult.pearlAddedToday) {
                                rewards.pearlWeekResult.state.todayDayIndex
                            } else {
                                it.pendingPearlPopDayIndex
                            },
                            pendingAquariumReveals = reveals,
                            isRevealOverlayVisible = false,
                            pendingPostRevealAction = null,
                            mathMediumUnlocked = repository.isMathMediumUnlocked(),
                            mathHardUnlocked = repository.isMathHardUnlocked(),
                            mathBeginnerRound = repository.getMathRound(MathLevel.BEGINNER),
                            mathMediumRound = repository.getMathRound(MathLevel.MEDIUM),
                            mathHardRound = repository.getMathRound(MathLevel.HARD),
                            isProcessingAnswer = false,
                            isRoundWinSwimmingUp = false,
                            diverAnimation = DiverAnimationState.IDLE,
                            feedbackMessage = null
                        )
                    }
                } else {
                    val level = state.activeEnglishLevel
                    val completedRoundInLevel = state.activeRoundInLevel
                    repository.recordEnglishRoundStars(level, completedRoundInLevel, stars)

                    if (completedRoundInLevel < level.totalRounds) {
                        repository.saveEnglishRound(level, completedRoundInLevel + 1)
                    } else {
                        when (level) {
                            EnglishLevel.BEGINNER -> repository.unlockEnglishMedium()
                            EnglishLevel.MEDIUM -> repository.unlockEnglishHard()
                            EnglishLevel.HARD -> Unit
                        }
                        repository.saveEnglishRound(level, 1)
                    }

                    val stats = RoundStats(
                        roundNumber = completedRoundInLevel,
                        totalQuestions = state.totalSteps,
                        correctCount = newStep,
                        mistakes = mistakes,
                        starsEarned = stars
                    )

                    _uiState.update {
                        it.copy(
                            screen = GameScreenState.RoundComplete(stats),
                            totalStars = updatedStars,
                            unlockedAquariumFriendIds = rewards.unlockedFriendIds,
                            hasTodayFriendArrived = rewards.hasTodayFriendArrived,
                            pearlWeekState = rewards.pearlWeekResult.state,
                            pendingPearlPopDayIndex = if (rewards.pearlWeekResult.pearlAddedToday) {
                                rewards.pearlWeekResult.state.todayDayIndex
                            } else {
                                it.pendingPearlPopDayIndex
                            },
                            pendingAquariumReveals = reveals,
                            isRevealOverlayVisible = false,
                            pendingPostRevealAction = null,
                            englishMediumUnlocked = repository.isEnglishMediumUnlocked(),
                            englishHardUnlocked = repository.isEnglishHardUnlocked(),
                            englishBeginnerRound = repository.getEnglishRound(EnglishLevel.BEGINNER),
                            englishMediumRound = repository.getEnglishRound(EnglishLevel.MEDIUM),
                            englishHardRound = repository.getEnglishRound(EnglishLevel.HARD),
                            isProcessingAnswer = false,
                            isRoundWinSwimmingUp = false,
                            diverAnimation = DiverAnimationState.IDLE,
                            feedbackMessage = null
                        )
                    }
                }
            } else {
                // Next question with fresh per-question timer
                val nextQ = fetchNextQuestion(questionIndexInRound = newStep)
                _uiState.update {
                    val nextTimerMs = if (it.selectedMode == GameMode.ENGLISH) {
                        EnglishProgressionCatalog.timerSecondsForQuestion(
                            level = it.activeEnglishLevel,
                            roundInLevel = it.activeRoundInLevel,
                            question = nextQ
                        ) * 1000L
                    } else {
                        MathProgressionCatalog.timerSecondsForQuestion(
                            level = it.activeMathLevel,
                            roundInLevel = it.activeRoundInLevel,
                            question = nextQ
                        ) * 1000L
                    }
                    it.copy(
                        currentQuestion = nextQ,
                        timerTotalMs = nextTimerMs,
                        timerRemainingMs = nextTimerMs,
                        bubbleStates = List(4) { BubbleState.DEFAULT },
                        diverAnimation = DiverAnimationState.IDLE,
                        isProcessingAnswer = false,
                        isQuestionAppearing = true,
                        feedbackMessage = null,
                        learningHelp = null,
                        isHintPopupVisible = false,
                        questionSequenceId = it.questionSequenceId + 1L
                    )
                }
            }
        }
    }

    private fun handleWrongAnswer(optionIndex: Int) {
        val currentState = _uiState.value
        currentState.currentQuestion ?: return
        actionJob?.cancel()
        actionJob = viewModelScope.launch {
            _uiState.update { it.copy(isProcessingAnswer = true) }
            soundManager.playWrong()

            val newLives = currentState.lives - 1
            val newMistakes = currentState.mistakesThisRound + 1
            val help = LearningHelpFormatter.createHelp()

            val updatedBubbles = currentState.bubbleStates.indices.map { i ->
                if (i == optionIndex) BubbleState.WRONG_WOBBLE else BubbleState.DISABLED
            }

            _uiState.update {
                it.copy(
                    lives = newLives,
                    mistakesThisRound = newMistakes,
                    bubbleStates = updatedBubbles,
                    diverAnimation = DiverAnimationState.WRONG_WOBBLE,
                    feedbackMessage = null,
                    learningHelp = help
                )
            }

            delay(LEARNING_HELP_DURATION_MS)
            if (_uiState.value.screen != GameScreenState.Playing) return@launch

            if (newLives <= 0) {
                handleGameOver()
            } else {
                advanceToNextQuestionAfterMiss()
            }
        }
    }

    private fun handleTimeout() {
        val currentState = _uiState.value
        if (currentState.screen != GameScreenState.Playing || currentState.isProcessingAnswer) return
        currentState.currentQuestion ?: return

        actionJob?.cancel()
        actionJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProcessingAnswer = true,
                    isHintPopupVisible = false
                )
            }
            soundManager.playWrong()

            val newLives = currentState.lives - 1
            val newMistakes = currentState.mistakesThisRound + 1
            val help = LearningHelpFormatter.createHelp()

            val updatedBubbles = List(currentState.bubbleStates.size) { BubbleState.DISABLED }

            _uiState.update {
                it.copy(
                    lives = newLives,
                    mistakesThisRound = newMistakes,
                    bubbleStates = updatedBubbles,
                    diverAnimation = DiverAnimationState.WRONG_WOBBLE,
                    feedbackMessage = null,
                    learningHelp = help
                )
            }

            delay(LEARNING_HELP_DURATION_MS)
            if (_uiState.value.screen != GameScreenState.Playing) return@launch

            if (newLives <= 0) {
                handleGameOver()
            } else {
                advanceToNextQuestionAfterMiss()
            }
        }
    }

    private fun advanceToNextQuestionAfterMiss() {
        val state = _uiState.value
        val nextQ = fetchNextQuestion(questionIndexInRound = state.currentStep)
        _uiState.update {
            val nextTimerMs = if (it.selectedMode == GameMode.ENGLISH) {
                EnglishProgressionCatalog.timerSecondsForQuestion(
                    level = it.activeEnglishLevel,
                    roundInLevel = it.activeRoundInLevel,
                    question = nextQ
                ) * 1000L
            } else {
                MathProgressionCatalog.timerSecondsForQuestion(
                    level = it.activeMathLevel,
                    roundInLevel = it.activeRoundInLevel,
                    question = nextQ
                ) * 1000L
            }
            it.copy(
                currentQuestion = nextQ,
                timerTotalMs = nextTimerMs,
                timerRemainingMs = nextTimerMs,
                bubbleStates = List(4) { BubbleState.DEFAULT },
                diverAnimation = DiverAnimationState.IDLE,
                isProcessingAnswer = false,
                isQuestionAppearing = true,
                feedbackMessage = null,
                learningHelp = null,
                isHintPopupVisible = false,
                questionSequenceId = it.questionSequenceId + 1L
            )
        }
        startTimer()
    }

    private fun handleGameOver() {
        timerJob?.cancel()
        val rewards = repository.recordRoundCompletedRewards(launchDateKey)
        val reveals = buildRevealEvents(rewards)
        if (rewards.pearlWeekResult.newlyUnlockedPearlCrownFish) {
            soundManager.playCharacterUnlock()
        }
        _uiState.update {
            it.copy(
                screen = GameScreenState.GameOver,
                pearlWeekState = rewards.pearlWeekResult.state,
                unlockedAquariumFriendIds = rewards.unlockedFriendIds,
                hasTodayFriendArrived = rewards.hasTodayFriendArrived,
                pendingPearlPopDayIndex = if (rewards.pearlWeekResult.pearlAddedToday) {
                    rewards.pearlWeekResult.state.todayDayIndex
                } else {
                    it.pendingPearlPopDayIndex
                },
                pendingAquariumReveals = reveals,
                isRevealOverlayVisible = false,
                pendingPostRevealAction = null,
                diverAnimation = DiverAnimationState.FALL_DOWN,
                isProcessingAnswer = false,
                isQuestionAppearing = false,
                isCharacterSwimmingIn = false,
                isRoundWinSwimmingUp = false,
                feedbackMessage = null,
                learningHelp = null,
                isHintPopupVisible = false
            )
        }
    }

    private fun buildRevealEvents(rewards: RoundRewardsResult): List<AquariumRevealEvent> {
        return buildList {
            if (rewards.newlyUnlockedDailyFriend != null) {
                add(
                    AquariumRevealEvent(
                        friend = rewards.newlyUnlockedDailyFriend,
                        isAquariumFull = rewards.showAquariumFullOnce,
                        isPearlCrownCelebration = false
                    )
                )
            } else if (rewards.showAquariumFullOnce) {
                AquariumCatalog.dailyFriends.lastOrNull()?.let { friend ->
                    add(
                        AquariumRevealEvent(
                            friend = friend,
                            isAquariumFull = true,
                            isPearlCrownCelebration = false,
                            showFullOnlyMessage = true
                        )
                    )
                }
            }
            if (rewards.pearlWeekResult.newlyUnlockedPearlCrownFish) {
                add(
                    AquariumRevealEvent(
                        friend = AquariumCatalog.pearlCrownFish,
                        isAquariumFull = false,
                        isPearlCrownCelebration = true
                    )
                )
            }
        }
    }

    private fun getRandomPraise(): String {
        val praises = listOf("Great job!", "Awesome!", "Super!", "Splendid!", "You got it!", "Fantastic!")
        return praises.random()
    }

    fun onAppForeground() {
        _uiState.update { it.copy(isAppInBackground = false) }
        soundManager.onAppForeground()
    }

    fun onAppBackground() {
        _uiState.update { it.copy(isAppInBackground = true) }
        soundManager.onAppBackground()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        actionJob?.cancel()
        swimUpCompletion?.cancel()
        swimUpCompletion = null
        soundManager.release()
    }
}
