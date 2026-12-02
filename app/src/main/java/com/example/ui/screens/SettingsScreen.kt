package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.random.Random

data class ParentCheckChallenge(
    val prompt: String,
    val options: List<Int>,
    val correctAnswer: Int
)

object ParentCheckGenerator {
    fun generate(random: Random = Random.Default): ParentCheckChallenge {
        val pairs = listOf(
            7 to 8,
            8 to 6,
            9 to 7,
            6 to 9,
            8 to 9,
            12 to 7,
            14 to 8,
            9 to 5
        )
        val (a, b) = pairs[random.nextInt(pairs.size)]
        val answer = a + b
        val distractors = mutableSetOf<Int>()
        val offsets = listOf(-4, -3, -2, -1, 1, 2, 3, 4, 5).shuffled(random)
        for (offset in offsets) {
            val candidate = answer + offset
            if (candidate > 0 && candidate != answer) {
                distractors.add(candidate)
            }
            if (distractors.size == 3) break
        }
        val options = (distractors.toList() + answer).shuffled(random)
        return ParentCheckChallenge(
            prompt = "Ask a grown-up: what is $a + $b?",
            options = options,
            correctAnswer = answer
        )
    }
}

@Composable
fun SettingsScreen(
    isMusicEnabled: Boolean,
    musicVolume: Float,
    isSfxEnabled: Boolean,
    onMusicEnabledChange: (Boolean) -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onSfxEnabledChange: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onBackClicked: () -> Unit,
    onHowToPlayClick: () -> Unit = {},
    onPrivacyPolicyClick: () -> Unit = {},
    onButtonTap: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var parentCheckChallenge by remember { mutableStateOf<ParentCheckChallenge?>(null) }
    var showResetConfirmation by remember { mutableStateOf(false) }
    var showResetDoneBanner by remember { mutableStateOf(false) }

    LaunchedEffect(showResetDoneBanner) {
        if (showResetDoneBanner) {
            delay(2500L)
            showResetDoneBanner = false
        }
    }

    BackHandler {
        when {
            showResetConfirmation -> showResetConfirmation = false
            parentCheckChallenge != null -> parentCheckChallenge = null
            else -> onBackClicked()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Clear Back Arrow + Settings Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .shadow(5.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xFFFFFFFF))
                        .border(2.5.dp, Color(0xFF81D4FA), CircleShape)
                        .clickable(onClick = onBackClicked)
                        .testTag("settings_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(id = R.string.back_to_home),
                        tint = Color(0xFF003366),
                        modifier = Modifier.size(26.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .shadow(5.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0288D1), Color(0xFF01579B))
                            )
                        )
                        .border(2.dp, Color(0xFF80DEEA), RoundedCornerShape(22.dp))
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.settings_title),
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Clean Scrollable Card with Large Rounded Switches and Rounded Font
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .weight(1f, fill = false)
                    .shadow(10.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFAFFFFFF))
                    .border(3.dp, Color(0xFF4FC3F7), RoundedCornerShape(28.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp)
                    .testTag("settings_card"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Music: on/off switch and volume slider
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsSwitchRow(
                        icon = Icons.Default.MusicNote,
                        iconContainerColor = Color(0xFFE1F5FE),
                        iconTint = Color(0xFF0277BD),
                        title = "Music",
                        subtitle = if (isMusicEnabled) "Background music is on" else "Background music is off",
                        checked = isMusicEnabled,
                        onCheckedChange = onMusicEnabledChange,
                        switchTag = "settings_music_switch"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFFF1FAFF))
                            .border(1.5.dp, Color(0xFFB3E5FC), RoundedCornerShape(18.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Volume",
                            color = Color(0xFF003366),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = musicVolume,
                            onValueChange = onMusicVolumeChange,
                            valueRange = 0f..1f,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_music_volume_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF0288D1),
                                activeTrackColor = Color(0xFF0288D1),
                                inactiveTrackColor = Color(0xFFB3E5FC)
                            )
                        )
                        Text(
                            text = "${(musicVolume * 100).roundToInt()}%",
                            color = Color(0xFF0277BD),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.width(42.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFFE1F5FE), thickness = 1.5.dp)

                // 2. Sound effects: on/off switch
                SettingsSwitchRow(
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    iconContainerColor = Color(0xFFFFF3E0),
                    iconTint = Color(0xFFEF6C00),
                    title = "Sound effects",
                    subtitle = if (isSfxEnabled) "Pops and chimes are on" else "Pops and chimes are off",
                    checked = isSfxEnabled,
                    onCheckedChange = onSfxEnabledChange,
                    switchTag = "settings_sfx_switch"
                )

                HorizontalDivider(color = Color(0xFFE1F5FE), thickness = 1.5.dp)

                // 3. How to play: replay tutorial
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onHowToPlayClick)
                        .padding(horizontal = 4.dp)
                        .testTag("settings_how_to_play_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE0F7FA)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                contentDescription = null,
                                tint = Color(0xFF00838F),
                                modifier = Modifier.size(23.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "How to play",
                                color = Color(0xFF003366),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "See the 3 quick game tips",
                                color = Color(0xFF0277BD),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open How to play",
                        tint = Color(0xFF0277BD),
                        modifier = Modifier.size(26.dp)
                    )
                }

                HorizontalDivider(color = Color(0xFFE1F5FE), thickness = 1.5.dp)

                // 4. Privacy Policy: open offline Privacy Policy screen
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onPrivacyPolicyClick)
                        .padding(horizontal = 4.dp)
                        .testTag("settings_privacy_policy_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE8F5E9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PrivacyTip,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(23.dp)
                            )
                        }

                        Column {
                            Text(
                                text = stringResource(id = R.string.privacy_policy_title),
                                color = Color(0xFF003366),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = stringResource(id = R.string.privacy_policy_row_subtitle),
                                color = Color(0xFF0277BD),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(id = R.string.privacy_policy_title),
                        tint = Color(0xFF0277BD),
                        modifier = Modifier.size(26.dp)
                    )
                }

                HorizontalDivider(color = Color(0xFFE1F5FE), thickness = 1.5.dp)

                // 4. Credits (plain text >= 14sp, no link)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(id = R.string.credits_title),
                        color = Color(0xFF0277BD),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFE1F5FE))
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.music_credit),
                            color = Color(0xFF003366),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.testTag("settings_credits_text")
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFFE1F5FE), thickness = 1.5.dp)

                // 4. Reset progress (with parent check -> confirmation)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Progress",
                        color = Color(0xFF0277BD),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )

                    Button(
                        onClick = {
                            onButtonTap()
                            parentCheckChallenge = ParentCheckGenerator.generate()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("settings_reset_progress_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFEBEE)
                        ),
                        border = BorderStroke(2.dp, Color(0xFFEF9A9A)),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = null,
                                tint = Color(0xFFC62828),
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "Reset progress",
                                color = Color(0xFFC62828),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFFE1F5FE), thickness = 1.5.dp)

                // 5. About
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFF5FAFF))
                        .border(1.5.dp, Color(0xFFD4EEFC), RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("settings_about_section"),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFF0288D1),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "About",
                            color = Color(0xFF0277BD),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Text(
                        text = "${stringResource(id = R.string.app_name)} • Version ${BuildConfig.VERSION_NAME}",
                        color = Color(0xFF003366),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = stringResource(id = R.string.about_privacy_summary),
                        color = Color(0xFF004D80),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = stringResource(id = R.string.about_privacy_policy_line),
                        color = Color(0xFF0277BD),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("settings_about_privacy_line")
                    )
                }
            }
        }

        // Brief confirmation toast after resetting progress
        AnimatedVisibility(
            visible = showResetDoneBanner,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 74.dp, start = 24.dp, end = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .shadow(8.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFFE8F5E9))
                    .border(2.dp, Color(0xFF43A047), RoundedCornerShape(22.dp))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
                    .testTag("reset_done_banner"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Progress has been reset.",
                    color = Color(0xFF1B5E20),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        // Parent Check Dialog (Step 1 of Reset Progress)
        parentCheckChallenge?.let { challenge ->
            ParentCheckDialog(
                challenge = challenge,
                onOptionSelected = { chosen ->
                    onButtonTap()
                    if (chosen == challenge.correctAnswer) {
                        parentCheckChallenge = null
                        showResetConfirmation = true
                    } else {
                        parentCheckChallenge = null
                    }
                },
                onDismiss = {
                    onButtonTap()
                    parentCheckChallenge = null
                }
            )
        }

        // Confirmation Dialog (Step 2, only shown if Parent Check answered correctly)
        if (showResetConfirmation) {
            ResetConfirmationDialog(
                onConfirm = {
                    onButtonTap()
                    onResetProgress()
                    showResetConfirmation = false
                    showResetDoneBanner = true
                },
                onDismiss = {
                    onButtonTap()
                    showResetConfirmation = false
                }
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconContainerColor: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(18.dp))
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(horizontal = 4.dp)
            .testTag(switchTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(23.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    color = Color(0xFF003366),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = subtitle,
                    color = Color(0xFF0277BD),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        LargeRoundedSwitch(checked = checked)
    }
}

@Composable
private fun LargeRoundedSwitch(checked: Boolean) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) Color(0xFF0288D1) else Color(0xFFCFD8DC),
        label = "switch_track_color"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 28.dp else 4.dp,
        animationSpec = spring(
            dampingRatio = 0.7f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "switch_thumb_offset"
    )

    Box(
        modifier = Modifier
            .width(62.dp)
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(trackColor)
            .border(
                width = 2.dp,
                color = if (checked) Color(0xFF81D4FA) else Color(0xFFB0BEC5),
                shape = RoundedCornerShape(18.dp)
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(28.dp)
                .shadow(3.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
private fun ParentCheckDialog(
    challenge: ParentCheckChallenge,
    onOptionSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99001E3C))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp)
            .testTag("parent_check_dialog"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .shadow(14.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .border(3.dp, Color(0xFF4FC3F7), RoundedCornerShape(28.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { /* absorb tap inside card */ }
                )
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE1F5FE)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color(0xFF0277BD),
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = "Parent Check",
                color = Color(0xFF003366),
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )

            Text(
                text = challenge.prompt,
                color = Color(0xFF004D80),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            // 2x2 grid of number answer buttons (>= 48dp each)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    challenge.options.take(2).forEachIndexed { idx, value ->
                        ParentAnswerButton(
                            number = value,
                            onClick = { onOptionSelected(value) },
                            modifier = Modifier.weight(1f),
                            tag = "parent_check_option_$idx"
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    challenge.options.drop(2).take(2).forEachIndexed { idx, value ->
                        ParentAnswerButton(
                            number = value,
                            onClick = { onOptionSelected(value) },
                            modifier = Modifier.weight(1f),
                            tag = "parent_check_option_${idx + 2}"
                        )
                    }
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("parent_check_cancel"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFECEFF1)),
                shape = RoundedCornerShape(22.dp)
            ) {
                Text(
                    text = "Cancel",
                    color = Color(0xFF003366),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ParentAnswerButton(
    number: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(52.dp)
            .testTag(tag),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text = number.toString(),
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun ResetConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99001E3C))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp)
            .testTag("reset_confirmation_dialog"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .shadow(14.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .border(3.dp, Color(0xFFEF9A9A), RoundedCornerShape(28.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { /* absorb click */ }
                )
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Reset All Progress?",
                color = Color(0xFFB71C1C),
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )

            Text(
                text = "This will reset all earned stars, unlocked divers, and zone progress back to Zone 1.",
                color = Color(0xFF003366),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("cancel_reset_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFECEFF1)),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text(
                        text = "Cancel",
                        color = Color(0xFF003366),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onConfirm,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("confirm_reset_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text(
                        text = "Reset",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}
