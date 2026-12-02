package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Difficulty
import com.example.data.model.DiverAnimationState
import com.example.data.model.DiverCatalog
import com.example.data.model.DiverCharacterInfo
import com.example.data.model.EnglishLevel
import com.example.data.model.GameMode
import com.example.data.model.MathLevel
import com.example.data.model.PearlWeekState
import com.example.ui.components.CharacterPreviewOverlay
import com.example.ui.components.DiverCharacter
import com.example.ui.components.PearlWeekCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    totalStars: Int,
    selectedMode: GameMode,
    isSelectingLevel: Boolean,
    isMuted: Boolean,
    unlockedCharacterIds: Set<String> = setOf(DiverCatalog.OLLIE.id),
    selectedCharacterId: String = DiverCatalog.OLLIE.id,
    hasInteractedWithCarousel: Boolean = false,
    mathMediumUnlocked: Boolean = false,
    mathHardUnlocked: Boolean = false,
    mathBeginnerRound: Int = 1,
    mathMediumRound: Int = 1,
    mathHardRound: Int = 1,
    englishMediumUnlocked: Boolean = false,
    englishHardUnlocked: Boolean = false,
    englishBeginnerRound: Int = 1,
    englishMediumRound: Int = 1,
    englishHardRound: Int = 1,
    onCarouselInteracted: () -> Unit = {},
    onUnlockCharacter: (DiverCharacterInfo) -> Unit = {},
    onSelectCharacter: (DiverCharacterInfo) -> Unit = {},
    onSelectMode: (GameMode) -> Unit,
    onBackToSubjects: () -> Unit,
    onStartLevel: (Difficulty) -> Unit,
    onStartMathLevel: (MathLevel) -> Unit = {},
    onStartEnglishLevel: (EnglishLevel) -> Unit = {},
    onToggleMute: () -> Unit,
    onOpenSettings: () -> Unit = {},
    isDailyGiftAvailable: Boolean = false,
    dailyGiftClaimedMessage: String? = null,
    pearlWeekState: PearlWeekState = PearlWeekState(),
    pendingPearlPopDayIndex: Int? = null,
    onPearlPopAnimationFinished: () -> Unit = {},
    onOpenAquarium: () -> Unit = {},
    onClaimDailyGift: () -> Unit = {},
    onDismissDailyGiftMessage: () -> Unit = {},
    onButtonTap: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var previewCharacter by remember { mutableStateOf<DiverCharacterInfo?>(null) }
    var friendlyLockedMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(friendlyLockedMessage) {
        if (friendlyLockedMessage != null) {
            delay(2600L)
            friendlyLockedMessage = null
        }
    }

    LaunchedEffect(dailyGiftClaimedMessage) {
        if (dailyGiftClaimedMessage != null) {
            delay(2200L)
            onDismissDailyGiftMessage()
        }
    }

    BackHandler(enabled = isSelectingLevel && previewCharacter == null) {
        onBackToSubjects()
    }

    Box(modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 16.dp)
        ) {
            val screenHeight = maxHeight

            AnimatedContent(
                targetState = isSelectingLevel,
                transitionSpec = {
                    if (targetState) {
                        (slideInHorizontally(animationSpec = tween(320)) { it / 2 } + fadeIn(tween(260)))
                            .togetherWith(slideOutHorizontally(animationSpec = tween(320)) { -it / 2 } + fadeOut(tween(220)))
                    } else {
                        (slideInHorizontally(animationSpec = tween(320)) { -it / 2 } + fadeIn(tween(260)))
                            .togetherWith(slideOutHorizontally(animationSpec = tween(320)) { it / 2 } + fadeOut(tween(220)))
                    }
                },
                label = "home_step_transition"
            ) { showLevelStep ->
                if (!showLevelStep) {
                    HomeSubjectStep(
                        screenHeight = screenHeight,
                        totalStars = totalStars,
                        isMuted = isMuted,
                        isDailyGiftAvailable = isDailyGiftAvailable,
                        pearlWeekState = pearlWeekState,
                        pendingPearlPopDayIndex = pendingPearlPopDayIndex,
                        onPearlPopAnimationFinished = onPearlPopAnimationFinished,
                        unlockedCharacterIds = unlockedCharacterIds,
                        selectedCharacterId = selectedCharacterId,
                        hasInteractedWithCarousel = hasInteractedWithCarousel,
                        isOverlayOpen = previewCharacter != null,
                        onCarouselInteracted = onCarouselInteracted,
                        onUnlockCharacter = onUnlockCharacter,
                        onSelectCharacter = onSelectCharacter,
                        onShowLockedMessage = { char ->
                            onButtonTap()
                            friendlyLockedMessage = "Collect ${char.unlockStars} stars to unlock ${char.name}!"
                        },
                        onOpenPreview = { char ->
                            onButtonTap()
                            onCarouselInteracted()
                            previewCharacter = char
                        },
                        onButtonTap = onButtonTap,
                        onSelectMode = onSelectMode,
                        onToggleMute = onToggleMute,
                        onOpenSettings = onOpenSettings,
                        onOpenAquarium = onOpenAquarium,
                        onClaimDailyGift = onClaimDailyGift
                    )
                } else {
                    HomeLevelStep(
                        selectedMode = selectedMode,
                        totalStars = totalStars,
                        isMuted = isMuted,
                        mathMediumUnlocked = mathMediumUnlocked,
                        mathHardUnlocked = mathHardUnlocked,
                        mathBeginnerRound = mathBeginnerRound,
                        mathMediumRound = mathMediumRound,
                        mathHardRound = mathHardRound,
                        englishMediumUnlocked = englishMediumUnlocked,
                        englishHardUnlocked = englishHardUnlocked,
                        englishBeginnerRound = englishBeginnerRound,
                        englishMediumRound = englishMediumRound,
                        englishHardRound = englishHardRound,
                        onBack = onBackToSubjects,
                        onStartMathLevel = onStartMathLevel,
                        onStartEnglishLevel = onStartEnglishLevel,
                        onToggleMute = onToggleMute
                    )
                }
            }
        }

        // Friendly non-pressuring message when tapping a locked character before earning enough stars
        AnimatedVisibility(
            visible = friendlyLockedMessage != null,
            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.9f),
            exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.92f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 68.dp, start = 24.dp, end = 24.dp)
        ) {
            friendlyLockedMessage?.let { msg ->
                Row(
                    modifier = Modifier
                        .shadow(10.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFAFFFFFF))
                        .border(2.5.dp, Color(0xFFFFD54F), RoundedCornerShape(22.dp))
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                        .testTag("locked_character_message"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = msg,
                        color = Color(0xFF003366),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Friendly daily bonus star confirmation pill
        AnimatedVisibility(
            visible = dailyGiftClaimedMessage != null && friendlyLockedMessage == null,
            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.88f),
            exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.92f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 68.dp, start = 24.dp, end = 24.dp)
        ) {
            dailyGiftClaimedMessage?.let { msg ->
                Row(
                    modifier = Modifier
                        .shadow(10.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFAFFFFFF))
                        .border(2.5.dp, Color(0xFFFFD54F), RoundedCornerShape(22.dp))
                        .clickable(onClick = onDismissDailyGiftMessage)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                        .testTag("daily_gift_claimed_message"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = msg,
                        color = Color(0xFF003366),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Interactive 3D-style character preview overlay
        previewCharacter?.let { char ->
            CharacterPreviewOverlay(
                character = char,
                onDismiss = { previewCharacter = null },
                onTapSound = onButtonTap
            )
        }
    }
}

@Composable
private fun HomeSubjectStep(
    screenHeight: Dp,
    totalStars: Int,
    isMuted: Boolean,
    isDailyGiftAvailable: Boolean,
    pearlWeekState: PearlWeekState,
    pendingPearlPopDayIndex: Int?,
    onPearlPopAnimationFinished: () -> Unit,
    unlockedCharacterIds: Set<String>,
    selectedCharacterId: String,
    hasInteractedWithCarousel: Boolean,
    isOverlayOpen: Boolean,
    onCarouselInteracted: () -> Unit,
    onUnlockCharacter: (DiverCharacterInfo) -> Unit,
    onSelectCharacter: (DiverCharacterInfo) -> Unit,
    onShowLockedMessage: (DiverCharacterInfo) -> Unit,
    onOpenPreview: (DiverCharacterInfo) -> Unit,
    onButtonTap: () -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onToggleMute: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAquarium: () -> Unit,
    onClaimDailyGift: () -> Unit
) {
    val isCompactHeight = screenHeight < 600.dp

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top bar: Star counter, My Aquarium button, Settings button, Mute button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StarsCounterBadge(totalStars = totalStars)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val aquariumDesc = stringResource(id = R.string.aquarium_button_desc)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenAquarium)
                        .semantics { contentDescription = aquariumDesc }
                        .testTag("aquarium_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color(0xF8FFFFFF))
                            .border(2.dp, Color(0xFF4DD0E1), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AquariumIconGlyph(modifier = Modifier.size(22.dp))
                    }
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenSettings)
                        .testTag("settings_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(4.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color(0xF8FFFFFF))
                            .border(2.dp, Color(0xFF81D4FA), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(id = R.string.settings_button_desc),
                            tint = Color(0xFF003366),
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                MuteCircleButton(
                    isMuted = isMuted,
                    onToggleMute = onToggleMute
                )
            }
        }

        val titleGapBelowTopBar = if (isCompactHeight) {
            2.dp
        } else {
            (screenHeight * 0.014f).coerceIn(6.dp, 16.dp)
        }
        Spacer(modifier = Modifier.height(titleGapBelowTopBar).testTag("title_top_spacer"))

        // "Coral Climb" title
        Box(
            modifier = Modifier
                .shadow(6.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0288D1), Color(0xFF01579B))
                    )
                )
                .border(2.5.dp, Color(0xFF80DEEA), RoundedCornerShape(22.dp))
                .padding(
                    horizontal = 24.dp,
                    vertical = if (isCompactHeight) 5.dp else 7.dp
                )
                .testTag("home_title_badge")
        ) {
            Text(
                text = "Coral Climb",
                color = Color.White,
                fontSize = if (isCompactHeight) 24.sp else 28.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
        }

        // Gentle Daily Gift Bubble (only shown once per day until tapped; no streak, timer, or pressure)
        AnimatedVisibility(
            visible = isDailyGiftAvailable,
            enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.85f),
            exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.85f)
        ) {
            DailyGiftBubble(
                onClick = onClaimDailyGift,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 6.dp))

        // Gentle weekly Pearl Week clam shell card (Mon-Sun)
        PearlWeekCard(
            state = pearlWeekState,
            isCompact = isCompactHeight,
            popDayIndex = pendingPearlPopDayIndex,
            onPopAnimationFinished = onPearlPopAnimationFinished,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Character Selection Carousel in front of sea animals
        CharacterCarouselSection(
            screenHeight = screenHeight,
            totalStars = totalStars,
            unlockedCharacterIds = unlockedCharacterIds,
            selectedCharacterId = selectedCharacterId,
            hasInteractedWithCarousel = hasInteractedWithCarousel,
            isOverlayOpen = isOverlayOpen,
            onCarouselInteracted = onCarouselInteracted,
            onUnlockCharacter = onUnlockCharacter,
            onSelectCharacter = onSelectCharacter,
            onShowLockedMessage = onShowLockedMessage,
            onOpenPreview = onOpenPreview,
            onButtonTap = onButtonTap,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 2.dp)
        )

        // Bottom Controls: Math and English directly over ocean background (no panel behind them)
        val buttonHeight = if (isCompactHeight) 92.dp else 112.dp
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 6.dp else 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SubjectModeButton(
                    title = "Math",
                    subtitle = "Numbers",
                    icon = Icons.Default.Calculate,
                    backgroundColor = Color(0xFFFF7043),
                    glowColor = Color(0xFFFFAB91),
                    onClick = { onSelectMode(GameMode.MATH) },
                    modifier = Modifier.weight(1f),
                    buttonHeight = buttonHeight,
                    tag = "select_math_mode"
                )

                SubjectModeButton(
                    title = "English",
                    subtitle = "Words",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    backgroundColor = Color(0xFF0288D1),
                    glowColor = Color(0xFF81D4FA),
                    onClick = { onSelectMode(GameMode.ENGLISH) },
                    modifier = Modifier.weight(1f),
                    buttonHeight = buttonHeight,
                    tag = "select_english_mode"
                )
            }

            // Plain text music credit at the bottom (no link)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xE6FFFFFF))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.music_credit),
                    color = Color(0xFF003366),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("home_music_credit")
                )
            }
        }
    }
}

@Composable
private fun DailyGiftBubble(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "daily_gift_float")
    val bobDp by transition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "daily_gift_bob"
    )

    Row(
        modifier = modifier
            .offset(y = bobDp.dp)
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .shadow(8.dp, RoundedCornerShape(24.dp), spotColor = Color(0xFFFFD54F))
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFFFFF8E1), Color(0xFFFFFFFF), Color(0xFFE1F5FE))
                )
            )
            .border(2.5.dp, Color(0xFFFFB300), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag("daily_gift_bubble"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.CardGiftcard,
            contentDescription = null,
            tint = Color(0xFFFF7043),
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = stringResource(id = R.string.daily_gift_label),
            color = Color(0xFF003366),
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = Color(0xFFFFB300),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun CharacterCarouselSection(
    screenHeight: Dp,
    totalStars: Int,
    unlockedCharacterIds: Set<String>,
    selectedCharacterId: String,
    hasInteractedWithCarousel: Boolean,
    isOverlayOpen: Boolean,
    onCarouselInteracted: () -> Unit,
    onUnlockCharacter: (DiverCharacterInfo) -> Unit,
    onSelectCharacter: (DiverCharacterInfo) -> Unit,
    onShowLockedMessage: (DiverCharacterInfo) -> Unit,
    onOpenPreview: (DiverCharacterInfo) -> Unit,
    onButtonTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val characters = DiverCatalog.characters
    val initialIndex = remember {
        characters.indexOfFirst { it.id == selectedCharacterId }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { characters.size }
    )
    val scope = rememberCoroutineScope()

    // Unlock celebration counter mapped per character ID
    var celebrateCharacterId by remember { mutableStateOf<String?>(null) }
    var celebrateCounter by remember { mutableIntStateOf(0) }

    // Auto-advance every 4 seconds until the child touches the carousel, an arrow, or a character
    LaunchedEffect(hasInteractedWithCarousel, isOverlayOpen) {
        if (!hasInteractedWithCarousel && !isOverlayOpen) {
            while (!hasInteractedWithCarousel && !isOverlayOpen) {
                delay(4000L)
                if (!hasInteractedWithCarousel && !isOverlayOpen && !pagerState.isScrollInProgress) {
                    val nextPage = (pagerState.currentPage + 1) % characters.size
                    pagerState.animateScrollToPage(
                        page = nextPage,
                        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
                    )
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (event.changes.any { it.pressed }) {
                            onCarouselInteracted()
                        }
                    }
                }
            }
            .testTag("character_carousel")
    ) {
        val availableHeight = maxHeight
        val minDiverHeight = if (screenHeight < 600.dp) 80.dp else 110.dp
        val diverHeight = (screenHeight * 0.25f)
            .coerceIn(minDiverHeight, (availableHeight - 104.dp).coerceAtLeast(minDiverHeight))

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val char = characters[page]
                    val isUnlocked = char.id in unlockedCharacterIds
                    val isSelected = char.id == selectedCharacterId
                    val canUnlock = !isUnlocked && totalStars >= char.unlockStars
                    val charCelebrate = if (celebrateCharacterId == char.id) celebrateCounter else 0

                    CharacterCarouselPage(
                        character = char,
                        diverHeight = diverHeight,
                        isUnlocked = isUnlocked,
                        isSelected = isSelected,
                        canUnlock = canUnlock,
                        totalStars = totalStars,
                        celebrateTrigger = charCelebrate,
                        onCharacterTap = {
                            onCarouselInteracted()
                            when {
                                isUnlocked -> onSelectCharacter(char)
                                canUnlock -> {
                                    celebrateCharacterId = char.id
                                    celebrateCounter++
                                    onUnlockCharacter(char)
                                }
                                else -> onShowLockedMessage(char)
                            }
                        },
                        onUnlockClick = {
                            onCarouselInteracted()
                            celebrateCharacterId = char.id
                            celebrateCounter++
                            onUnlockCharacter(char)
                        },
                        onSelectClick = {
                            onCarouselInteracted()
                            onSelectCharacter(char)
                        },
                        onRotateClick = {
                            onOpenPreview(char)
                        }
                    )
                }

                // Left Arrow Button (>= 48dp touch target)
                CarouselArrowButton(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous character",
                    onClick = {
                        onButtonTap()
                        onCarouselInteracted()
                        val prev = (pagerState.currentPage - 1 + characters.size) % characters.size
                        scope.launch {
                            pagerState.animateScrollToPage(
                                page = prev,
                                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                            )
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(bottom = 44.dp)
                        .testTag("carousel_prev_button")
                )

                // Right Arrow Button (>= 48dp touch target)
                CarouselArrowButton(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next character",
                    onClick = {
                        onButtonTap()
                        onCarouselInteracted()
                        val next = (pagerState.currentPage + 1) % characters.size
                        scope.launch {
                            pagerState.animateScrollToPage(
                                page = next,
                                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                            )
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(bottom = 44.dp)
                        .testTag("carousel_next_button")
                )
            }

            // Small page dots below the carousel
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(top = 4.dp, bottom = 2.dp)
                    .testTag("carousel_page_dots")
            ) {
                repeat(characters.size) { index ->
                    val isCurrent = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (isCurrent) 20.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (isCurrent) Color.White else Color(0x88FFFFFF))
                            .border(
                                width = if (isCurrent) 1.5.dp else 0.dp,
                                color = if (isCurrent) Color(0xFF0288D1) else Color.Transparent,
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun CharacterCarouselPage(
    character: DiverCharacterInfo,
    diverHeight: Dp,
    isUnlocked: Boolean,
    isSelected: Boolean,
    canUnlock: Boolean,
    totalStars: Int,
    celebrateTrigger: Int,
    onCharacterTap: () -> Unit,
    onUnlockClick: () -> Unit,
    onSelectClick: () -> Unit,
    onRotateClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 46.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Character + Corner Rotate Button + Locked Badge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onCharacterTap
                )
                .testTag("character_card_${character.id}"),
            contentAlignment = Alignment.Center
        ) {
            DiverCharacter(
                step = 0,
                totalSteps = 8,
                animationState = DiverAnimationState.IDLE,
                character = character,
                isLockedSilhouette = !isUnlocked,
                celebrateTrigger = celebrateTrigger,
                characterHeight = diverHeight,
                maxClimbDistanceDp = 0.dp,
                imageTestTag = if (character.id == DiverCatalog.OLLIE.id) "mascot_character" else "character_image_${character.id}"
            )

            // Center Lock Icon when character is locked
            if (!isUnlocked) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xF5FFFFFF))
                        .border(2.5.dp, if (canUnlock) Color(0xFFFFB300) else Color(0xFF81D4FA), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (canUnlock) Icons.Default.AutoAwesome else Icons.Default.Lock,
                        contentDescription = "${character.name} locked",
                        tint = if (canUnlock) Color(0xFFF57C00) else Color(0xFF003366),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Small Rotate Icon Button in top-right corner (>= 48dp touch target)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onRotateClick)
                    .testTag("character_rotate_${character.id}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xF5FFFFFF))
                        .border(2.dp, Color(0xFF81D4FA), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Autorenew,
                        contentDescription = "Preview ${character.name} in 3D",
                        tint = Color(0xFF0277BD),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Character Name in rounded font
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xE8FFFFFF))
                .padding(horizontal = 16.dp, vertical = 2.dp)
        ) {
            Text(
                text = character.name,
                color = Color(0xFF003366),
                fontSize = 21.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("character_name_${character.id}")
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Lock requirement / Unlock! / Play with / Selected controls
        when {
            !isUnlocked && canUnlock -> {
                Button(
                    onClick = onUnlockClick,
                    modifier = Modifier
                        .height(48.dp)
                        .shadow(6.dp, RoundedCornerShape(24.dp))
                        .testTag("unlock_${character.id}_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFB300)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 0.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF003366),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Unlock!",
                            color = Color(0xFF003366),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            !isUnlocked -> {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xF0FFFFFF))
                        .border(1.5.dp, Color(0xFF81D4FA), RoundedCornerShape(18.dp))
                        .clickable(onClick = onCharacterTap)
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                        .testTag("locked_info_${character.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color(0xFF003366),
                            modifier = Modifier.size(14.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${character.unlockStars} stars to unlock",
                            color = Color(0xFF003366),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = "You have $totalStars",
                        color = Color(0xFF0277BD),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            isSelected -> {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .shadow(3.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFE8F5E9))
                        .border(2.dp, Color(0xFF43A047), RoundedCornerShape(24.dp))
                        .padding(horizontal = 18.dp)
                        .testTag("character_selected_${character.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Selected",
                        color = Color(0xFF1B5E20),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            else -> {
                Button(
                    onClick = onSelectClick,
                    modifier = Modifier
                        .height(48.dp)
                        .shadow(5.dp, RoundedCornerShape(24.dp))
                        .testTag("select_${character.id}_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0288D1)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = "Play with ${character.name}",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun CarouselArrowButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(50.dp)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(Color(0xF5FFFFFF))
            .border(2.dp, Color(0xFF81D4FA), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color(0xFF003366),
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
private fun HomeLevelStep(
    selectedMode: GameMode,
    totalStars: Int,
    isMuted: Boolean,
    mathMediumUnlocked: Boolean,
    mathHardUnlocked: Boolean,
    mathBeginnerRound: Int,
    mathMediumRound: Int,
    mathHardRound: Int,
    englishMediumUnlocked: Boolean,
    englishHardUnlocked: Boolean,
    englishBeginnerRound: Int,
    englishMediumRound: Int,
    englishHardRound: Int,
    onBack: () -> Unit,
    onStartMathLevel: (MathLevel) -> Unit,
    onStartEnglishLevel: (EnglishLevel) -> Unit,
    onToggleMute: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar: Back arrow to Step 1, Star counter, Mute button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .height(56.dp)
                    .width(56.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xF2FFFFFF))
                    .border(2.5.dp, Color(0xFF81D4FA), CircleShape)
                    .clickable(onClick = onBack)
                    .testTag("level_back_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to subject selection",
                    tint = Color(0xFF003366),
                    modifier = Modifier.size(26.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StarsCounterBadge(totalStars = totalStars)
                MuteCircleButton(
                    isMuted = isMuted,
                    onToggleMute = onToggleMute
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.5f))

        // Light frosted card (~90% opacity white, rounded corners, soft border, no blur)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xE6FFFFFF))
                .border(2.5.dp, Color(0xCCB3E5FC), RoundedCornerShape(28.dp))
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .testTag("level_selection_card"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val isMath = selectedMode == GameMode.MATH
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isMath) Color(0xFFFF7043) else Color(0xFF0288D1))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .testTag("selected_subject_badge"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isMath) Icons.Default.Calculate else Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = selectedMode.displayName,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Text(
                text = "Choose your level",
                color = Color(0xFF003366),
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )

            // 3-Step Progression Path for both Math and English: Beginner (6) -> Medium (5) -> Hard (4)
            val beginnerRound = if (isMath) mathBeginnerRound else englishBeginnerRound
            val mediumUnlocked = if (isMath) mathMediumUnlocked else englishMediumUnlocked
            val mediumRound = if (isMath) mathMediumRound else englishMediumRound
            val hardUnlocked = if (isMath) mathHardUnlocked else englishHardUnlocked
            val hardRound = if (isMath) mathHardRound else englishHardRound
            val beginnerTotal = if (isMath) MathLevel.BEGINNER.totalRounds else EnglishLevel.BEGINNER.totalRounds
            val mediumTotal = if (isMath) MathLevel.MEDIUM.totalRounds else EnglishLevel.MEDIUM.totalRounds
            val hardTotal = if (isMath) MathLevel.HARD.totalRounds else EnglishLevel.HARD.totalRounds
            val tagPrefix = if (isMath) "math" else "english"

            MathPathStepButton(
                stepNumber = 1,
                title = "Beginner",
                subtitle = "Round $beginnerRound of $beginnerTotal",
                isUnlocked = true,
                starCount = 1,
                backgroundColor = Color(0xFF43A047),
                glowColor = Color(0xFF66BB6A),
                onClick = {
                    if (isMath) onStartMathLevel(MathLevel.BEGINNER)
                    else onStartEnglishLevel(EnglishLevel.BEGINNER)
                },
                tag = "${tagPrefix}_level_beginner"
            )

            PathConnectorLine(isActive = mediumUnlocked)

            MathPathStepButton(
                stepNumber = 2,
                title = "Medium",
                subtitle = if (mediumUnlocked) {
                    "Round $mediumRound of $mediumTotal"
                } else {
                    "Finish Beginner first"
                },
                isUnlocked = mediumUnlocked,
                starCount = 2,
                backgroundColor = Color(0xFFF57C00),
                glowColor = Color(0xFFFFB74D),
                onClick = {
                    if (isMath) onStartMathLevel(MathLevel.MEDIUM)
                    else onStartEnglishLevel(EnglishLevel.MEDIUM)
                },
                tag = "${tagPrefix}_level_medium"
            )

            PathConnectorLine(isActive = hardUnlocked)

            MathPathStepButton(
                stepNumber = 3,
                title = "Hard",
                subtitle = if (hardUnlocked) {
                    "Round $hardRound of $hardTotal"
                } else {
                    "Finish Medium first"
                },
                isUnlocked = hardUnlocked,
                starCount = 3,
                backgroundColor = Color(0xFF8E24AA),
                glowColor = Color(0xFFBA68C8),
                onClick = {
                    if (isMath) onStartMathLevel(MathLevel.HARD)
                    else onStartEnglishLevel(EnglishLevel.HARD)
                },
                tag = "${tagPrefix}_level_hard"
            )
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun PathConnectorLine(isActive: Boolean) {
    Box(
        modifier = Modifier
            .width(5.dp)
            .height(14.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(if (isActive) Color(0xFF0288D1) else Color(0xFFB0BEC5))
    )
}

@Composable
private fun MathPathStepButton(
    stepNumber: Int,
    title: String,
    subtitle: String,
    isUnlocked: Boolean,
    starCount: Int,
    backgroundColor: Color,
    glowColor: Color,
    onClick: () -> Unit,
    tag: String
) {
    val cardBg = if (isUnlocked) backgroundColor else Color(0xFFCFD8DC)
    val borderColor = if (isUnlocked) Color.White else Color(0xFF90A4AE)
    val titleColor = if (isUnlocked) Color.White else Color(0xFF37474F)
    val subtitleColor = if (isUnlocked) Color.White.copy(alpha = 0.95f) else Color(0xFF546E7A)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .shadow(
                elevation = if (isUnlocked) 6.dp else 2.dp,
                shape = RoundedCornerShape(22.dp),
                spotColor = glowColor
            )
            .clip(RoundedCornerShape(22.dp))
            .background(cardBg)
            .border(2.5.dp, borderColor, RoundedCornerShape(22.dp))
            .clickable(enabled = isUnlocked, onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (isUnlocked) Color(0x33FFFFFF) else Color(0xFFB0BEC5))
                        .border(1.5.dp, borderColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isUnlocked) {
                        Text(
                            text = stepNumber.toString(),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked",
                            tint = Color(0xFF37474F),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = title,
                        color = titleColor,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = subtitle,
                        color = subtitleColor,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (isUnlocked) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(starCount) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            } else {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "$title locked",
                    tint = Color(0xFF455A64),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun AquariumIconGlyph(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Rounded bowl water fill
        drawCircle(
            color = Color(0xFF4FC3F7).copy(alpha = 0.35f),
            radius = w * 0.42f,
            center = Offset(w * 0.5f, h * 0.56f)
        )
        // Bowl glass outline
        drawCircle(
            color = Color(0xFF0277BD),
            radius = w * 0.42f,
            center = Offset(w * 0.5f, h * 0.56f),
            style = Stroke(width = 1.8.dp.toPx())
        )
        // Bowl rim at top
        drawLine(
            color = Color(0xFF0277BD),
            start = Offset(w * 0.28f, h * 0.18f),
            end = Offset(w * 0.72f, h * 0.18f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        // Tiny coral fish body + tail inside bowl
        drawCircle(
            color = Color(0xFFFF7043),
            radius = w * 0.14f,
            center = Offset(w * 0.54f, h * 0.58f)
        )
        drawCircle(
            color = Color(0xFFFF7043),
            radius = w * 0.08f,
            center = Offset(w * 0.35f, h * 0.58f)
        )
        // Tiny rising bubble
        drawCircle(
            color = Color(0xFF0288D1),
            radius = w * 0.06f,
            center = Offset(w * 0.65f, h * 0.34f)
        )
    }
}

@Composable
private fun StarsCounterBadge(totalStars: Int) {
    Box(
        modifier = Modifier
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xF8FFFFFF))
            .border(2.5.dp, Color(0xFFFFD54F), RoundedCornerShape(24.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("total_stars_badge")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Total Stars",
                tint = Color(0xFFFFB300),
                modifier = Modifier.size(21.dp)
            )
            Text(
                text = "$totalStars Stars",
                color = Color(0xFF003366),
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MuteCircleButton(
    isMuted: Boolean,
    onToggleMute: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onToggleMute)
            .testTag("mute_button"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(Color(0xF8FFFFFF))
                .border(2.dp, Color(0xFF81D4FA), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = if (isMuted) "Unmute Sound" else "Mute Sound",
                tint = Color(0xFF003366),
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun SubjectModeButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    backgroundColor: Color,
    glowColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonHeight: Dp = 112.dp,
    tag: String
) {
    Box(
        modifier = modifier
            .height(buttonHeight)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.White,
                spotColor = glowColor
            )
            .clip(RoundedCornerShape(24.dp))
            .background(backgroundColor)
            .border(
                width = 3.dp,
                color = Color.White,
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 10.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LevelButton(
    title: String,
    subtitle: String,
    starCount: Int,
    backgroundColor: Color,
    glowColor: Color,
    onClick: () -> Unit,
    tag: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(22.dp),
                spotColor = glowColor
            )
            .clip(RoundedCornerShape(22.dp))
            .background(backgroundColor)
            .border(2.5.dp, Color.White, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = subtitle,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(starCount) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

private data class DifficultyTheme(
    val backgroundColor: Color,
    val glowColor: Color,
    val stars: Int
)

private fun getDifficultyTheme(diff: Difficulty): DifficultyTheme = when (diff) {
    Difficulty.EASY -> DifficultyTheme(
        backgroundColor = Color(0xFF43A047),
        glowColor = Color(0xFF66BB6A),
        stars = 1
    )
    Difficulty.MEDIUM -> DifficultyTheme(
        backgroundColor = Color(0xFFF57C00),
        glowColor = Color(0xFFFFB74D),
        stars = 2
    )
    Difficulty.HARD -> DifficultyTheme(
        backgroundColor = Color(0xFF8E24AA),
        glowColor = Color(0xFFBA68C8),
        stars = 3
    )
}
