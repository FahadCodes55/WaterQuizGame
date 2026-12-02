package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.SeaVideoPlayerController
import com.example.data.model.ZoneCatalog
import com.example.ui.components.AquariumFriendRevealOverlay
import com.example.ui.components.LivingSeaBackground
import com.example.ui.components.LocalSeaVideoController
import com.example.ui.components.SeaVideoBackground
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelUpScreen
import com.example.ui.screens.MathChampionScreen
import com.example.ui.screens.MyAquariumScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.RoundCompleteScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TutorialScreen
import com.example.ui.screens.ZoneTravelScreen
import com.example.ui.theme.BubbleDiverQuizTheme
import com.example.ui.viewmodel.GameScreenState
import com.example.ui.viewmodel.GameViewModel
import com.example.ui.viewmodel.PostRevealAction
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            BubbleDiverQuizTheme {
                BubbleDiverApp()
            }
        }
    }
}

@Composable
fun BubbleDiverApp(
    viewModel: GameViewModel = viewModel(),
    videoControllerFactory: ((Context) -> SeaVideoPlayerController)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val appContext = LocalContext.current.applicationContext

    // One shared video player instance across all screens, released when the app closes
    val videoController = remember(appContext) {
        videoControllerFactory?.invoke(appContext) ?: SeaVideoPlayerController(
            context = appContext,
            rawResId = R.raw.sea_loop,
            fallbackDrawableRes = R.drawable.background
        )
    }

    DisposableEffect(videoController) {
        onDispose {
            videoController.release()
        }
    }

    // Pause music and video when app goes to background or screen turns off, resume on return
    DisposableEffect(lifecycleOwner, videoController) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.onAppForeground()
                Lifecycle.Event.ON_RESUME -> videoController.setLifecycleActive(true)
                Lifecycle.Event.ON_PAUSE -> videoController.setLifecycleActive(false)
                Lifecycle.Event.ON_STOP -> {
                    viewModel.onAppBackground()
                    videoController.setLifecycleActive(false)
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Handle Android system back gesture to navigate gracefully back to Home, Settings, or close Tutorial
    BackHandler(enabled = uiState.screen != GameScreenState.Home) {
        when (uiState.screen) {
            is GameScreenState.Tutorial -> viewModel.completeTutorial()
            is GameScreenState.PrivacyPolicy -> viewModel.openSettings()
            else -> viewModel.returnToHome()
        }
    }

    val savedZone = ZoneCatalog.zoneForRound(uiState.currentSavedRound)
    val savedNextZone = ZoneCatalog.nextZoneForRound(uiState.currentSavedRound)
    val activeZone = ZoneCatalog.zoneForRound(uiState.roundNumber)
    val activeNextZone = ZoneCatalog.nextZoneForRound(uiState.roundNumber)
    val selectedCharacter = com.example.data.model.DiverCatalog.byId(uiState.selectedCharacterId)

    val (targetVideoResId, targetFallbackResId, targetNextFallbackResId) = when (val screen = uiState.screen) {
        is GameScreenState.Home,
        is GameScreenState.Settings,
        is GameScreenState.PrivacyPolicy,
        is GameScreenState.MyAquarium,
        is GameScreenState.Tutorial -> Triple(R.raw.sea_loop, R.drawable.background, R.drawable.zone1)
        is GameScreenState.Playing,
        is GameScreenState.GameOver,
        is GameScreenState.RoundComplete -> Triple(activeZone.videoRes, activeZone.drawableRes, activeNextZone.drawableRes)
        is GameScreenState.LevelUp -> Triple(screen.fromZone.videoRes, screen.fromZone.drawableRes, screen.toZone.drawableRes)
        is GameScreenState.ZoneTravel -> Triple(screen.toZone.videoRes, screen.toZone.drawableRes, screen.fromZone.drawableRes)
        is GameScreenState.MathChampion -> Triple(activeZone.videoRes, activeZone.drawableRes, R.drawable.zone1)
    }

    LaunchedEffect(targetVideoResId, targetFallbackResId) {
        videoController.setVideoResource(
            rawResId = targetVideoResId,
            fallbackResId = targetFallbackResId
        )
    }

    val shouldShowVideoBackground = uiState.screen !is GameScreenState.ZoneTravel &&
        uiState.screen !is GameScreenState.MyAquarium

    LaunchedEffect(Unit) {
        videoController.setScreenVisible(true)
    }

    LaunchedEffect(uiState.screen, uiState.pendingAquariumReveals) {
        if (uiState.pendingAquariumReveals.isNotEmpty() && !uiState.isRevealOverlayVisible) {
            when (uiState.screen) {
                is GameScreenState.RoundComplete -> {
                    delay(1000L)
                    viewModel.showPendingReveal()
                }
                is GameScreenState.GameOver -> {
                    delay(650L)
                    viewModel.showPendingReveal()
                }
                else -> Unit
            }
        }
    }

    CompositionLocalProvider(LocalSeaVideoController provides videoController) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (shouldShowVideoBackground) {
                    SeaVideoBackground(
                        controller = videoController,
                        fallbackResId = targetFallbackResId,
                        preloadNextResId = targetNextFallbackResId
                    )
                }

                when (val screen = uiState.screen) {
                    is GameScreenState.Home -> {
                        LivingSeaBackground(
                            backgroundResId = savedZone.drawableRes,
                            preloadNextResId = savedNextZone.drawableRes,
                            showBackgroundImage = !shouldShowVideoBackground
                        ) {
                            HomeScreen(
                                totalStars = uiState.totalStars,
                                selectedMode = uiState.selectedMode,
                                isSelectingLevel = uiState.isSelectingLevel,
                                isMuted = uiState.isMuted,
                                unlockedCharacterIds = uiState.unlockedCharacterIds,
                                selectedCharacterId = uiState.selectedCharacterId,
                                hasInteractedWithCarousel = uiState.hasInteractedWithCarousel,
                                mathMediumUnlocked = uiState.mathMediumUnlocked,
                                mathHardUnlocked = uiState.mathHardUnlocked,
                                mathBeginnerRound = uiState.mathBeginnerRound,
                                mathMediumRound = uiState.mathMediumRound,
                                mathHardRound = uiState.mathHardRound,
                                englishMediumUnlocked = uiState.englishMediumUnlocked,
                                englishHardUnlocked = uiState.englishHardUnlocked,
                                englishBeginnerRound = uiState.englishBeginnerRound,
                                englishMediumRound = uiState.englishMediumRound,
                                englishHardRound = uiState.englishHardRound,
                                onCarouselInteracted = { viewModel.markCarouselInteracted() },
                                onUnlockCharacter = { viewModel.unlockCharacter(it) },
                                onSelectCharacter = { viewModel.selectCharacter(it) },
                                onSelectMode = { viewModel.selectMode(it) },
                                onBackToSubjects = { viewModel.backToSubjectStep() },
                                onStartLevel = { viewModel.startLevel(it) },
                                onStartMathLevel = { viewModel.startMathLevel(it) },
                                onStartEnglishLevel = { viewModel.startEnglishLevel(it) },
                                onToggleMute = { viewModel.toggleMute() },
                                onOpenSettings = { viewModel.openSettings() },
                                isDailyGiftAvailable = uiState.isDailyGiftAvailable,
                                dailyGiftClaimedMessage = uiState.dailyGiftClaimedMessage,
                                pearlWeekState = uiState.pearlWeekState,
                                pendingPearlPopDayIndex = uiState.pendingPearlPopDayIndex,
                                onPearlPopAnimationFinished = { viewModel.onPearlPopAnimationFinished() },
                                onOpenAquarium = { viewModel.openAquarium() },
                                onClaimDailyGift = { viewModel.claimDailyGift() },
                                onDismissDailyGiftMessage = { viewModel.dismissDailyGiftMessage() },
                                onButtonTap = { viewModel.playTap() },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                            )
                        }
                    }

                    is GameScreenState.MyAquarium -> {
                        MyAquariumScreen(
                            unlockedFriendIds = uiState.unlockedAquariumFriendIds,
                            hasTodayFriendArrived = uiState.hasTodayFriendArrived,
                            onBackClicked = { viewModel.returnToHome() }
                        )
                    }

                    is GameScreenState.Tutorial -> {
                        LivingSeaBackground(
                            backgroundResId = savedZone.drawableRes,
                            preloadNextResId = savedNextZone.drawableRes,
                            showBackgroundImage = !shouldShowVideoBackground
                        ) {
                            TutorialScreen(
                                onFinish = { viewModel.completeTutorial() },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                            )
                        }
                    }

                    is GameScreenState.Settings -> {
                        LivingSeaBackground(
                            backgroundResId = savedZone.drawableRes,
                            preloadNextResId = savedNextZone.drawableRes,
                            showBackgroundImage = !shouldShowVideoBackground
                        ) {
                            SettingsScreen(
                                isMusicEnabled = uiState.isMusicEnabled,
                                musicVolume = uiState.musicVolume,
                                isSfxEnabled = uiState.isSfxEnabled,
                                onMusicEnabledChange = { viewModel.setMusicEnabled(it) },
                                onMusicVolumeChange = { viewModel.setMusicVolume(it) },
                                onSfxEnabledChange = { viewModel.setSfxEnabled(it) },
                                onResetProgress = { viewModel.resetAllProgress() },
                                onBackClicked = { viewModel.returnToHome() },
                                onHowToPlayClick = { viewModel.openTutorialFromSettings() },
                                onPrivacyPolicyClick = { viewModel.openPrivacyPolicy() },
                                onButtonTap = { viewModel.playTap() }
                            )
                        }
                    }

                    is GameScreenState.PrivacyPolicy -> {
                        LivingSeaBackground(
                            backgroundResId = savedZone.drawableRes,
                            preloadNextResId = savedNextZone.drawableRes,
                            showBackgroundImage = !shouldShowVideoBackground
                        ) {
                            PrivacyPolicyScreen(
                                onBackClicked = { viewModel.openSettings() }
                            )
                        }
                    }

                    is GameScreenState.Playing -> {
                        LivingSeaBackground(
                            backgroundResId = activeZone.drawableRes,
                            preloadNextResId = activeNextZone.drawableRes,
                            showBackgroundImage = !shouldShowVideoBackground,
                            keepMiddleClear = true
                        ) {
                            GameScreen(
                                state = uiState,
                                onAnswerClicked = { optionIndex ->
                                    viewModel.onAnswerClicked(optionIndex)
                                },
                                onToggleMute = { viewModel.toggleMute() },
                                onExitClicked = { viewModel.returnToHome() },
                                onBubbleAppeared = { viewModel.onQuestionBubbleAppeared() },
                                onCharacterSettled = { viewModel.onCharacterSettled() },
                                onRoundWinSwimUpCompleted = { viewModel.onRoundWinSwimUpCompleted() },
                                onHintClicked = { viewModel.onHintButtonClicked() },
                                onDismissHint = { viewModel.dismissHintPopup() },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                            )
                        }
                    }

                    is GameScreenState.RoundComplete -> {
                        RoundCompleteScreen(
                            stats = screen.stats,
                            totalStars = uiState.totalStars,
                            selectedCharacter = selectedCharacter,
                            showBackgroundImage = !shouldShowVideoBackground,
                            onNextRound = { viewModel.onResultActionWithReveal(PostRevealAction.NEXT_ROUND) },
                            onHomeClicked = { viewModel.onResultActionWithReveal(PostRevealAction.HOME) }
                        )
                    }

                    is GameScreenState.ZoneTravel -> {
                        ZoneTravelScreen(
                            fromZone = screen.fromZone,
                            toZone = screen.toZone,
                            selectedCharacter = selectedCharacter,
                            onComplete = {
                                viewModel.completeZoneTravel(
                                    nextRoundNumber = screen.nextRoundNumber,
                                    nextMathLevel = screen.nextMathLevel,
                                    nextEnglishLevel = screen.nextEnglishLevel
                                )
                            },
                            onBackHome = { viewModel.returnToHome() },
                            onTapSound = { viewModel.playTap() }
                        )
                    }

                    is GameScreenState.LevelUp -> {
                        LivingSeaBackground(
                            backgroundResId = screen.fromZone.drawableRes,
                            preloadNextResId = screen.toZone.drawableRes,
                            showBackgroundImage = !shouldShowVideoBackground
                        ) {
                            LevelUpScreen(
                                completedLevelName = screen.completedLevelName,
                                completedLevelTotalRounds = screen.completedLevelTotalRounds,
                                nextLevelName = screen.nextLevelName,
                                isNextHard = screen.isNextHard,
                                levelStars = screen.levelStars,
                                selectedCharacter = selectedCharacter,
                                onLetsGo = {
                                    viewModel.proceedFromLevelUp(screen)
                                },
                                onBackHome = { viewModel.returnToHome() }
                            )
                        }
                    }

                    is GameScreenState.MathChampion -> {
                        MathChampionScreen(
                            mode = screen.mode,
                            hardStars = screen.hardStars,
                            hardTotalRounds = screen.hardTotalRounds,
                            totalStars = screen.totalStars,
                            selectedCharacter = selectedCharacter,
                            showBackgroundImage = !shouldShowVideoBackground,
                            onPlayAgainHard = { viewModel.replayHardFromChampion() },
                            onHomeClicked = { viewModel.returnToHome() }
                        )
                    }

                    is GameScreenState.GameOver -> {
                        LivingSeaBackground(
                            backgroundResId = activeZone.drawableRes,
                            preloadNextResId = activeNextZone.drawableRes,
                            showBackgroundImage = !shouldShowVideoBackground,
                            showFish = false
                        ) {
                            GameOverScreen(
                                selectedCharacter = selectedCharacter,
                                onRetry = { viewModel.onResultActionWithReveal(PostRevealAction.RETRY) },
                                onHome = { viewModel.onResultActionWithReveal(PostRevealAction.HOME) },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                            )
                        }
                    }
                }

                // Short reveal overlay after result screen when a new daily sea friend or Pearl Crown Fish arrives
                val currentReveal = uiState.pendingAquariumReveals.firstOrNull()
                AnimatedVisibility(
                    visible = uiState.isRevealOverlayVisible && currentReveal != null,
                    enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.88f),
                    exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.92f)
                ) {
                    if (currentReveal != null) {
                        AquariumFriendRevealOverlay(
                            event = currentReveal,
                            onSeeAquarium = { viewModel.openAquariumFromReveal() },
                            onDismiss = { viewModel.dismissCurrentReveal() }
                        )
                    }
                }
            }
        }
    }
}
