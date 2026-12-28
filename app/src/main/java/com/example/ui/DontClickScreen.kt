package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AchievementId
import com.example.data.DontClickUiState
import com.example.data.MoodPhase
import com.example.ui.components.AchievementsSheet
import com.example.ui.components.ForbiddenButton
import com.example.ui.components.Legend101CelebrationDialog
import com.example.ui.components.ParticleBurstOverlay
import com.example.ui.theme.DarkMoodAnnoyedBg
import com.example.ui.theme.DarkMoodAnnoyedBgAccent
import com.example.ui.theme.DarkMoodCalmBg
import com.example.ui.theme.DarkMoodCalmBgAccent
import com.example.ui.theme.DarkMoodCuriousBg
import com.example.ui.theme.DarkMoodCuriousBgAccent
import com.example.ui.theme.DarkMoodPanicBg
import com.example.ui.theme.DarkMoodPanicBgAccent
import com.example.ui.theme.DarkMoodTricksterBg
import com.example.ui.theme.DarkMoodTricksterBgAccent
import com.example.ui.theme.DarkMoodVictoryBg
import com.example.ui.theme.DarkMoodVictoryBgAccent
import com.example.ui.theme.EmeraldVictory
import com.example.ui.theme.GoldLegend
import com.example.ui.theme.IndigoLegendSurface
import com.example.ui.theme.InkDark
import com.example.ui.theme.MoodAnnoyedBg
import com.example.ui.theme.MoodAnnoyedBgAccent
import com.example.ui.theme.MoodCalmBg
import com.example.ui.theme.MoodCalmBgAccent
import com.example.ui.theme.MoodCuriousBg
import com.example.ui.theme.MoodCuriousBgAccent
import com.example.ui.theme.MoodLegendBg
import com.example.ui.theme.MoodLegendBgAccent
import com.example.ui.theme.MoodPanicBg
import com.example.ui.theme.MoodPanicBgAccent
import com.example.ui.theme.MoodTricksterBg
import com.example.ui.theme.MoodTricksterBgAccent
import com.example.ui.theme.MoodVictoryBg
import com.example.ui.theme.MoodVictoryBgAccent
import kotlin.math.min

@Composable
fun DontClickScreen(
    viewModel: DontClickViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isLegend = state.mood == MoodPhase.LEGEND
    val isDarkBackdrop = systemDark || isLegend

    val bgPrimary by animateColorAsState(
        targetValue = when (state.mood) {
            MoodPhase.CALM -> if (systemDark) DarkMoodCalmBg else MoodCalmBg
            MoodPhase.CURIOUS -> if (systemDark) DarkMoodCuriousBg else MoodCuriousBg
            MoodPhase.ANNOYED -> if (systemDark) DarkMoodAnnoyedBg else MoodAnnoyedBg
            MoodPhase.TRICKSTER -> if (systemDark) DarkMoodTricksterBg else MoodTricksterBg
            MoodPhase.PANIC -> if (systemDark) DarkMoodPanicBg else MoodPanicBg
            MoodPhase.VICTORY -> if (systemDark) DarkMoodVictoryBg else MoodVictoryBg
            MoodPhase.LEGEND -> MoodLegendBg
        },
        animationSpec = tween(420),
        label = "bgPrimary"
    )

    val bgAccent by animateColorAsState(
        targetValue = when (state.mood) {
            MoodPhase.CALM -> if (systemDark) DarkMoodCalmBgAccent else MoodCalmBgAccent
            MoodPhase.CURIOUS -> if (systemDark) DarkMoodCuriousBgAccent else MoodCuriousBgAccent
            MoodPhase.ANNOYED -> if (systemDark) DarkMoodAnnoyedBgAccent else MoodAnnoyedBgAccent
            MoodPhase.TRICKSTER -> if (systemDark) DarkMoodTricksterBgAccent else MoodTricksterBgAccent
            MoodPhase.PANIC -> if (systemDark) DarkMoodPanicBgAccent else MoodPanicBgAccent
            MoodPhase.VICTORY -> if (systemDark) DarkMoodVictoryBgAccent else MoodVictoryBgAccent
            MoodPhase.LEGEND -> MoodLegendBgAccent
        },
        animationSpec = tween(420),
        label = "bgAccent"
    )

    val foregroundInk = if (isDarkBackdrop) Color(0xFFFFF6EB) else InkDark
    val mutedInk = if (isDarkBackdrop) Color(0xFFD0C4DA) else Color(0xFF5D534B)
    val cardSurface = when {
        isLegend -> IndigoLegendSurface
        systemDark -> Color(0xFF28221E)
        else -> Color.White
    }
    val cardBorder = when {
        isLegend -> GoldLegend
        state.mood == MoodPhase.VICTORY -> EmeraldVictory
        isDarkBackdrop -> Color(0xFF6B5F55)
        else -> InkDark
    }

    val dodgeX by animateDpAsState(
        targetValue = state.buttonDodgeX.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "dodgeX"
    )
    val dodgeY by animateDpAsState(
        targetValue = state.buttonDodgeY.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "dodgeY"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgPrimary)
    ) {
        // Atmospheric gradient & playful subtle pattern Canvas
        AtmosphericBackground(
            primary = bgPrimary,
            accent = bgAccent,
            mood = state.mood,
            isDark = isDarkBackdrop
        )

        // Centered responsive column
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            val buttonSize: Dp = (min(maxWidth.value, maxHeight.value * 0.42f) * 0.72f)
                .coerceIn(196f, 290f).dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 540.dp)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TopUtilityBar(
                    state = state,
                    foregroundInk = foregroundInk,
                    cardSurface = cardSurface,
                    cardBorder = cardBorder,
                    isLegend = isLegend,
                    onToggleSound = viewModel::toggleSound,
                    onToggleHaptics = viewModel::toggleHaptics,
                    onRequestReset = viewModel::requestReset,
                    onOpenAchievements = viewModel::openAchievementsSheet
                )

                Spacer(modifier = Modifier.height(14.dp))

                ProgressCounterStrip(
                    clickCount = state.clickCount,
                    progressFraction = state.progressFraction,
                    mood = state.mood,
                    foregroundInk = foregroundInk,
                    mutedInk = mutedInk,
                    borderColor = cardBorder,
                    isDark = isDarkBackdrop
                )

                Spacer(modifier = Modifier.weight(0.7f))

                // Speech bubble pointing directly down at the button
                SpeechBubble(
                    phrase = state.currentPhrase,
                    clickCount = state.clickCount,
                    mood = state.mood,
                    surfaceColor = cardSurface,
                    borderColor = cardBorder,
                    textColor = foregroundInk,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Centerpiece tactile 3D button
                Box(
                    modifier = Modifier
                        .offset(x = dodgeX, y = dodgeY),
                    contentAlignment = Alignment.Center
                ) {
                    ForbiddenButton(
                        clickCount = state.clickCount,
                        mood = state.mood,
                        buttonSize = buttonSize,
                        scaleBias = state.buttonScaleBias,
                        shakeIntensity = state.shakeIntensity,
                        onClick = viewModel::onButtonClick
                    )
                }

                Spacer(modifier = Modifier.weight(0.95f))

                BottomStatusRow(
                    state = state,
                    foregroundInk = foregroundInk,
                    mutedInk = mutedInk,
                    cardSurface = cardSurface,
                    cardBorder = cardBorder
                )
            }
        }

        // Particle burst layer floating above controls (non-interactive)
        ParticleBurstOverlay(
            burstEvent = state.latestBurst,
            modifier = Modifier.fillMaxSize()
        )

        // Milestone Achievement Toast Banner
        AnimatedVisibility(
            visible = state.toastAchievement != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 20.dp, end = 20.dp)
        ) {
            state.toastAchievement?.let { ach ->
                AchievementToastBanner(
                    achievement = ach,
                    onClick = {
                        viewModel.dismissToast()
                        viewModel.openAchievementsSheet()
                    }
                )
            }
        }
    }

    if (state.showAchievementsSheet) {
        AchievementsSheet(
            unlocked = state.unlockedAchievements,
            bestClickCount = state.bestClickCount,
            onDismiss = viewModel::closeAchievementsSheet,
            onOpenLegend101 = viewModel::openLegend101Dialog
        )
    }

    if (state.showLegend101Dialog) {
        Legend101CelebrationDialog(
            onDismiss = viewModel::dismissLegend101Dialog
        )
    }

    if (state.showResetDialog) {
        AlertDialog(
            onDismissRequest = viewModel::cancelReset,
            title = {
                Text(
                    text = stringResource(R.string.reset_dialog_title),
                    style = MaterialTheme.typography.headlineMedium
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.reset_dialog_body),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmReset,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text(stringResource(R.string.action_reset))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::cancelReset,
                    modifier = Modifier.testTag("cancel_reset_button")
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun AtmosphericBackground(
    primary: Color,
    accent: Color,
    mood: MoodPhase,
    isDark: Boolean
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(accent, primary),
                center = Offset(size.width * 0.5f, size.height * 0.58f),
                radius = size.maxDimension * 0.65f
            )
        )

        // Subtle tactile halftone polka grid
        val dotColor = when {
            mood == MoodPhase.LEGEND -> GoldLegend.copy(alpha = 0.14f)
            mood == MoodPhase.VICTORY -> EmeraldVictory.copy(alpha = 0.12f)
            isDark -> Color.White.copy(alpha = 0.045f)
            else -> InkDark.copy(alpha = 0.055f)
        }
        val spacing = 34.dp.toPx()
        val radius = if (mood == MoodPhase.LEGEND) 2.2.dp.toPx() else 1.8.dp.toPx()
        var y = spacing * 0.5f
        while (y < size.height) {
            var x = spacing * 0.5f
            while (x < size.width) {
                drawCircle(color = dotColor, radius = radius, center = Offset(x, y))
                x += spacing
            }
            y += spacing
        }

        // Playful diagonal caution stripes along top edge during PANIC phase
        if (mood == MoodPhase.PANIC) {
            val stripeColor = Color(0xFFBE123C).copy(alpha = if (isDark) 0.16f else 0.08f)
            val stripeWidth = 22.dp.toPx()
            var sx = -size.height
            while (sx < size.width + size.height) {
                val path = Path().apply {
                    moveTo(sx, 0f)
                    lineTo(sx + stripeWidth, 0f)
                    lineTo(sx + stripeWidth - 110.dp.toPx(), 110.dp.toPx())
                    lineTo(sx - 110.dp.toPx(), 110.dp.toPx())
                    close()
                }
                drawPath(path, color = stripeColor)
                sx += stripeWidth * 2.4f
            }
        }
    }
}

@Composable
private fun TopUtilityBar(
    state: DontClickUiState,
    foregroundInk: Color,
    cardSurface: Color,
    cardBorder: Color,
    isLegend: Boolean,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onRequestReset: () -> Unit,
    onOpenAchievements: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Mood status pill
        Surface(
            color = cardSurface,
            shape = RoundedCornerShape(50),
            border = BorderStroke(2.dp, cardBorder),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = state.mood.emoji, fontSize = 15.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(state.mood.labelRes),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isLegend) GoldLegend else foregroundInk
                )
            }
        }

        // Right controls (all >= 48dp touch targets)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier.testTag("sound_toggle_button")
            ) {
                Icon(
                    imageVector = if (state.soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                    contentDescription = stringResource(
                        if (state.soundEnabled) R.string.cd_sound_on else R.string.cd_sound_off
                    ),
                    tint = foregroundInk,
                    modifier = Modifier.size(22.dp)
                )
            }

            IconButton(
                onClick = onToggleHaptics,
                modifier = Modifier.testTag("haptics_toggle_button")
            ) {
                Icon(
                    imageVector = if (state.hapticsEnabled) Icons.Filled.Vibration else Icons.Outlined.Vibration,
                    contentDescription = stringResource(
                        if (state.hapticsEnabled) R.string.cd_haptics_on else R.string.cd_haptics_off
                    ),
                    tint = if (state.hapticsEnabled) foregroundInk else foregroundInk.copy(alpha = 0.45f),
                    modifier = Modifier.size(22.dp)
                )
            }

            if (state.clickCount > 0) {
                IconButton(
                    onClick = onRequestReset,
                    modifier = Modifier.testTag("reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.RestartAlt,
                        contentDescription = stringResource(R.string.cd_reset),
                        tint = foregroundInk,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Surface(
                onClick = onOpenAchievements,
                color = if (isLegend) GoldLegend else MaterialTheme.colorScheme.secondary,
                shape = RoundedCornerShape(50),
                border = BorderStroke(2.dp, InkDark),
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .height(48.dp)
                    .testTag("achievements_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = stringResource(R.string.cd_achievements),
                        tint = InkDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${state.unlockedAchievements.size}/${AchievementId.entries.size}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                        color = InkDark
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressCounterStrip(
    clickCount: Int,
    progressFraction: Float,
    mood: MoodPhase,
    foregroundInk: Color,
    mutedInk: Color,
    borderColor: Color,
    isDark: Boolean
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "progressFill"
    )

    val fillColor by animateColorAsState(
        targetValue = when (mood) {
            MoodPhase.VICTORY -> EmeraldVictory
            MoodPhase.LEGEND -> GoldLegend
            MoodPhase.PANIC -> Color(0xFFBE123C)
            MoodPhase.TRICKSTER -> Color(0xFFEA580C)
            else -> Color(0xFFE63946)
        },
        animationSpec = tween(300),
        label = "barFill"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (clickCount > 100) {
                    stringResource(R.string.progress_label_over, clickCount)
                } else {
                    stringResource(R.string.progress_label, clickCount)
                },
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black
                ),
                color = if (mood == MoodPhase.LEGEND) GoldLegend else foregroundInk,
                modifier = Modifier.testTag("click_counter_text")
            )

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelMedium,
                color = mutedInk
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Custom bold arcade progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(50))
                .background(if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFFEADFD2))
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(50))
                    .background(fillColor)
            )
        }
        // Subtle ink outline via overlay border
        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun SpeechBubble(
    phrase: String,
    clickCount: Int,
    mood: MoodPhase,
    surfaceColor: Color,
    borderColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val popScale = remember { Animatable(1f) }
    LaunchedEffect(clickCount) {
        if (clickCount > 0) {
            popScale.snapTo(0.95f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = surfaceColor,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(
                width = if (mood == MoodPhase.VICTORY || mood == MoodPhase.LEGEND) 3.dp else 2.5.dp,
                color = borderColor
            ),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("speech_bubble_card")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = Pair(clickCount, phrase),
                    transitionSpec = {
                        (fadeIn(tween(140)) + scaleIn(initialScale = 0.92f)) togetherWith
                            fadeOut(tween(90))
                    },
                    label = "phraseTransition"
                ) { (count, text) ->
                    Text(
                        text = text,
                        style = when {
                            count == 100 -> MaterialTheme.typography.headlineLarge
                            text.length > 65 -> MaterialTheme.typography.bodyLarge
                            else -> MaterialTheme.typography.titleLarge
                        },
                        color = when {
                            count == 100 -> EmeraldVictory
                            mood == MoodPhase.LEGEND && count == 101 -> GoldLegend
                            else -> textColor
                        },
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Comic speech bubble downward pointer triangle matching fill + ink stroke
        Canvas(
            modifier = Modifier
                .offset(y = (-2).dp)
                .size(width = 28.dp, height = 16.dp)
        ) {
            val triangle = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width / 2f, size.height)
                lineTo(size.width, 0f)
                close()
            }
            drawPath(triangle, color = surfaceColor)
            val outline = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width / 2f, size.height)
                lineTo(size.width, 0f)
            }
            drawPath(
                outline,
                color = borderColor,
                style = Stroke(width = 2.5.dp.toPx())
            )
        }
    }
}

@Composable
private fun BottomStatusRow(
    state: DontClickUiState,
    foregroundInk: Color,
    mutedInk: Color,
    cardSurface: Color,
    cardBorder: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        AnimatedVisibility(
            visible = state.rapidCombo >= 4,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondary,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, InkDark),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text(
                    text = "⚡ Комбо x${state.rapidCombo}!",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                    color = InkDark,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        val statusText = when {
            state.clickCount >= 101 -> stringResource(R.string.resistance_legend)
            state.clickCount == 100 -> stringResource(R.string.victory_banner)
            else -> stringResource(R.string.resistance_label, state.resistancePercent)
        }

        Surface(
            color = cardSurface.copy(alpha = 0.88f),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.5.dp, cardBorder.copy(alpha = 0.7f))
        ) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelMedium,
                color = if (state.mood == MoodPhase.LEGEND) GoldLegend else foregroundInk,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }

        val hintText = when {
            state.clickCount == 100 -> stringResource(R.string.hint_after_win)
            state.clickCount >= 101 -> stringResource(R.string.hint_after_101)
            else -> null
        }

        if (hintText != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = hintText,
                style = MaterialTheme.typography.bodyMedium,
                color = mutedInk,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AchievementToastBanner(
    achievement: AchievementId,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = InkDark,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, GoldLegend),
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .testTag("achievement_toast")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(GoldLegend),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = InkDark,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.achievement_101_modal_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldLegend
                )
                Text(
                    text = achievement.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
        }
    }
}
