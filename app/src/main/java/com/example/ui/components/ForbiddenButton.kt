package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MoodPhase
import com.example.ui.theme.GoldLegend
import com.example.ui.theme.InkDark
import com.example.ui.theme.MoodAnnoyedBtn
import com.example.ui.theme.MoodAnnoyedBtnRim
import com.example.ui.theme.MoodCalmBtn
import com.example.ui.theme.MoodCalmBtnRim
import com.example.ui.theme.MoodCuriousBtn
import com.example.ui.theme.MoodCuriousBtnRim
import com.example.ui.theme.MoodLegendBtn
import com.example.ui.theme.MoodLegendBtnRim
import com.example.ui.theme.MoodPanicBtn
import com.example.ui.theme.MoodPanicBtnRim
import com.example.ui.theme.MoodTricksterBtn
import com.example.ui.theme.MoodTricksterBtnRim
import com.example.ui.theme.MoodVictoryBtn
import com.example.ui.theme.MoodVictoryBtnRim

@Composable
fun ForbiddenButton(
    clickCount: Int,
    mood: MoodPhase,
    buttonSize: Dp,
    scaleBias: Float,
    shakeIntensity: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val bounceScale = remember { Animatable(1f) }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(clickCount) {
        if (clickCount > 0) {
            bounceScale.snapTo(0.92f)
            bounceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    LaunchedEffect(clickCount) {
        if (clickCount > 0 && shakeIntensity > 0.1f) {
            val amp = 10f * shakeIntensity
            val steps = listOf(-amp, amp * 0.85f, -amp * 0.6f, amp * 0.35f, 0f)
            for (target in steps) {
                shakeOffset.animateTo(target, tween(durationMillis = 36))
            }
        }
    }

    val capColor by animateColorAsState(
        targetValue = when (mood) {
            MoodPhase.CALM -> MoodCalmBtn
            MoodPhase.CURIOUS -> MoodCuriousBtn
            MoodPhase.ANNOYED -> MoodAnnoyedBtn
            MoodPhase.TRICKSTER -> MoodTricksterBtn
            MoodPhase.PANIC -> MoodPanicBtn
            MoodPhase.VICTORY -> MoodVictoryBtn
            MoodPhase.LEGEND -> MoodLegendBtn
        },
        animationSpec = tween(260),
        label = "capColor"
    )

    val rimColor by animateColorAsState(
        targetValue = when (mood) {
            MoodPhase.CALM -> MoodCalmBtnRim
            MoodPhase.CURIOUS -> MoodCuriousBtnRim
            MoodPhase.ANNOYED -> MoodAnnoyedBtnRim
            MoodPhase.TRICKSTER -> MoodTricksterBtnRim
            MoodPhase.PANIC -> MoodPanicBtnRim
            MoodPhase.VICTORY -> MoodVictoryBtnRim
            MoodPhase.LEGEND -> MoodLegendBtnRim
        },
        animationSpec = tween(260),
        label = "rimColor"
    )

    val pressDepth by animateDpAsState(
        targetValue = if (isPressed) 14.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "pressDepth"
    )

    val targetBiasScale by animateFloatAsState(
        targetValue = scaleBias,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scaleBias"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "idlePulse")
    val idleGlow by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (mood) {
                    MoodPhase.PANIC -> 450
                    MoodPhase.LEGEND -> 900
                    MoodPhase.VICTORY -> 1100
                    else -> 1600
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idleGlow"
    )

    val sweatBob by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sweatBob"
    )

    val labelColor = if (mood == MoodPhase.LEGEND) InkDark else Color.White
    val cdText = stringResource(R.string.cd_dont_click_button, clickCount)
    val buttonLabel = stringResource(mood.buttonLabelRes)

    val totalHeight = buttonSize + 24.dp

    Box(
        modifier = modifier
            .offset(x = shakeOffset.value.dp)
            .scale(bounceScale.value * targetBiasScale)
            .size(width = buttonSize, height = totalHeight),
        contentAlignment = Alignment.Center
    ) {
        // Non-clickable base & ambient glow + tactile physical rim
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val baseOffsetY = 20.dp.toPx()
            val capY = pressDepth.toPx()
            val radius = w * 0.44f
            val verticalScale = 0.88f
            val capCenterY = (h * 0.44f) + capY
            val baseCenterY = (h * 0.44f) + baseOffsetY

            // Ambient halo underneath
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        capColor.copy(alpha = (if (mood == MoodPhase.LEGEND || mood == MoodPhase.VICTORY) 0.42f else 0.25f) * idleGlow),
                        Color.Transparent
                    ),
                    center = Offset(cx, baseCenterY + 6.dp.toPx()),
                    radius = radius * 1.25f
                ),
                topLeft = Offset(cx - radius * 1.25f, baseCenterY - radius * 1.05f),
                size = Size(radius * 2.5f, radius * 2.15f)
            )

            // Hard comic drop shadow
            drawOval(
                color = Color(0xFF1A1411).copy(alpha = 0.22f),
                topLeft = Offset(cx - radius * 1.08f, baseCenterY - radius * verticalScale * 0.94f + 10.dp.toPx()),
                size = Size(radius * 2.16f, radius * verticalScale * 2.02f)
            )

            // Outer heavy metallic arcade collar
            drawOval(
                color = Color(0xFF282320),
                topLeft = Offset(cx - radius * 1.08f, baseCenterY - radius * verticalScale * 0.94f),
                size = Size(radius * 2.16f, radius * verticalScale * 1.98f)
            )
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF5A524C), Color(0xFF2B2622)),
                    startY = baseCenterY - radius * verticalScale,
                    endY = baseCenterY + radius * verticalScale
                ),
                topLeft = Offset(cx - radius * 1.03f, baseCenterY - radius * verticalScale * 0.96f - 4.dp.toPx()),
                size = Size(radius * 2.06f, radius * verticalScale * 1.92f)
            )

            // Inner socket well
            drawOval(
                color = Color(0xFF151210),
                topLeft = Offset(cx - radius * 0.94f, baseCenterY - radius * verticalScale * 0.92f - 4.dp.toPx()),
                size = Size(radius * 1.88f, radius * verticalScale * 1.80f)
            )

            // 3D button skirt / cylinder wall
            val skirtHeight = (baseCenterY - 4.dp.toPx()) - capCenterY
            drawOval(
                color = rimColor,
                topLeft = Offset(cx - radius * 0.89f, baseCenterY - radius * verticalScale * 0.86f - 6.dp.toPx()),
                size = Size(radius * 1.78f, radius * verticalScale * 1.72f)
            )
            if (skirtHeight > 0f) {
                drawRect(
                    color = rimColor,
                    topLeft = Offset(cx - radius * 0.89f, capCenterY),
                    size = Size(radius * 1.78f, skirtHeight + 2.dp.toPx())
                )
            }

            // Button glossy top cap
            val capHighlight = lerpColor(capColor, Color.White, 0.34f)
            val capDeep = lerpColor(capColor, Color.Black, 0.16f)
            val capTopLeft = Offset(cx - radius * 0.89f, capCenterY - radius * verticalScale * 0.86f)
            val capSize = Size(radius * 1.78f, radius * verticalScale * 1.72f)

            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(capHighlight, capColor, capDeep),
                    center = Offset(cx - radius * 0.22f, capCenterY - radius * 0.32f),
                    radius = radius * 1.25f
                ),
                topLeft = capTopLeft,
                size = capSize
            )

            // Crisp comic ink rim around cap
            drawOval(
                color = Color(0xFF1A1411).copy(alpha = 0.35f),
                topLeft = capTopLeft,
                size = capSize,
                style = Stroke(width = 3.dp.toPx())
            )

            // Glossy specular crescent
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.02f)),
                    startY = capTopLeft.y + 8.dp.toPx(),
                    endY = capTopLeft.y + radius * 0.6f
                ),
                topLeft = Offset(cx - radius * 0.56f, capTopLeft.y + radius * 0.10f),
                size = Size(radius * 1.12f, radius * 0.44f)
            )

            // Expressive face drawn onto the top portion of the button cap
            drawButtonExpression(
                mood = mood,
                cx = cx,
                cy = capCenterY - radius * 0.22f,
                scale = radius / 115.dp.toPx(),
                inkColor = if (mood == MoodPhase.LEGEND) InkDark else Color.White,
                sweatOffsetPx = sweatBob.dp.toPx()
            )
        }

        // Tactile hit zone aligned to the cap
        Box(
            modifier = Modifier
                .offset(y = pressDepth - 10.dp)
                .size(buttonSize * 0.78f)
                .clip(CircleShape)
                .testTag("dont_click_button")
                .semantics { contentDescription = cdText }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 42.dp, start = 14.dp, end = 14.dp)
            ) {
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = if (buttonLabel.length > 10) 16.sp else 20.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    ),
                    color = labelColor,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
                if (clickCount == 100) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "100 / 100",
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor.copy(alpha = 0.9f)
                    )
                } else if (clickCount >= 101) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "★ $clickCount ★",
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawButtonExpression(
    mood: MoodPhase,
    cx: Float,
    cy: Float,
    scale: Float,
    inkColor: Color,
    sweatOffsetPx: Float
) {
    val eyeSpacing = 30.dp.toPx() * scale
    val eyeRadius = 8.5.dp.toPx() * scale
    val pupilRadius = 4.2.dp.toPx() * scale
    val leftEye = Offset(cx - eyeSpacing, cy)
    val rightEye = Offset(cx + eyeSpacing, cy)
    val strokeW = 4.2.dp.toPx() * scale

    // Optional golden crown floating above the eyes on VICTORY & LEGEND
    if (mood == MoodPhase.VICTORY || mood == MoodPhase.LEGEND) {
        val crownColor = if (mood == MoodPhase.LEGEND) Color(0xFFFFFFFF) else GoldLegend
        val cw = 46.dp.toPx() * scale
        val ch = 22.dp.toPx() * scale
        val cyTop = cy - 42.dp.toPx() * scale
        val path = Path().apply {
            moveTo(cx - cw / 2f, cyTop + ch)
            lineTo(cx - cw / 2f - 4.dp.toPx() * scale, cyTop + ch * 0.25f)
            lineTo(cx - cw * 0.2f, cyTop + ch * 0.62f)
            lineTo(cx, cyTop)
            lineTo(cx + cw * 0.2f, cyTop + ch * 0.62f)
            lineTo(cx + cw / 2f + 4.dp.toPx() * scale, cyTop + ch * 0.25f)
            lineTo(cx + cw / 2f, cyTop + ch)
            close()
        }
        drawPath(path, color = crownColor)
        drawPath(
            path,
            color = InkDark.copy(alpha = 0.55f),
            style = Stroke(width = 2.dp.toPx() * scale, join = StrokeJoin.Round)
        )
    }

    when (mood) {
        MoodPhase.VICTORY -> {
            // Happy closed curved eyes (^ ^)
            listOf(leftEye, rightEye).forEach { eye ->
                val arcPath = Path().apply {
                    moveTo(eye.x - eyeRadius * 1.15f, eye.y + eyeRadius * 0.35f)
                    quadraticTo(eye.x, eye.y - eyeRadius * 1.15f, eye.x + eyeRadius * 1.15f, eye.y + eyeRadius * 0.35f)
                }
                drawPath(arcPath, inkColor, style = Stroke(strokeW, cap = StrokeCap.Round))
            }
        }
        MoodPhase.LEGEND -> {
            // Sparkling diamond eyes
            listOf(leftEye, rightEye).forEach { eye ->
                val starR = eyeRadius * 1.45f
                val star = Path().apply {
                    moveTo(eye.x, eye.y - starR)
                    quadraticTo(eye.x + starR * 0.2f, eye.y - starR * 0.2f, eye.x + starR, eye.y)
                    quadraticTo(eye.x + starR * 0.2f, eye.y + starR * 0.2f, eye.x, eye.y + starR)
                    quadraticTo(eye.x - starR * 0.2f, eye.y + starR * 0.2f, eye.x - starR, eye.y)
                    quadraticTo(eye.x - starR * 0.2f, eye.y - starR * 0.2f, eye.x, eye.y - starR)
                    close()
                }
                drawPath(star, color = InkDark)
            }
        }
        else -> {
            val whiteR = if (mood == MoodPhase.PANIC) eyeRadius * 1.38f else eyeRadius * 1.15f
            listOf(leftEye, rightEye).forEach { eye ->
                drawCircle(color = Color.White, radius = whiteR, center = eye)
                val pupilOffset = when (mood) {
                    MoodPhase.CURIOUS -> Offset(2.2.dp.toPx() * scale, -1.dp.toPx() * scale)
                    MoodPhase.TRICKSTER -> Offset(2.5.dp.toPx() * scale, 1.5.dp.toPx() * scale)
                    MoodPhase.PANIC -> Offset(0f, 0f)
                    else -> Offset(0f, 1.dp.toPx() * scale)
                }
                drawCircle(
                    color = InkDark,
                    radius = if (mood == MoodPhase.PANIC) pupilRadius * 0.72f else pupilRadius,
                    center = eye + pupilOffset
                )
                drawCircle(
                    color = Color.White,
                    radius = pupilRadius * 0.35f,
                    center = eye + pupilOffset + Offset(-1.5.dp.toPx() * scale, -1.5.dp.toPx() * scale)
                )
            }

            // Eyebrows expressing mood
            val browY = cy - whiteR - 7.dp.toPx() * scale
            when (mood) {
                MoodPhase.CALM -> Unit
                MoodPhase.CURIOUS -> {
                    // Left flat, right raised
                    drawLine(
                        color = inkColor,
                        start = Offset(leftEye.x - 10.dp.toPx() * scale, browY + 2.dp.toPx() * scale),
                        end = Offset(leftEye.x + 10.dp.toPx() * scale, browY + 2.dp.toPx() * scale),
                        strokeWidth = strokeW * 0.85f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = inkColor,
                        start = Offset(rightEye.x - 10.dp.toPx() * scale, browY - 4.dp.toPx() * scale),
                        end = Offset(rightEye.x + 10.dp.toPx() * scale, browY - 1.dp.toPx() * scale),
                        strokeWidth = strokeW * 0.85f,
                        cap = StrokeCap.Round
                    )
                }
                MoodPhase.ANNOYED -> {
                    drawLine(
                        color = inkColor,
                        start = Offset(leftEye.x - 12.dp.toPx() * scale, browY - 4.dp.toPx() * scale),
                        end = Offset(leftEye.x + 11.dp.toPx() * scale, browY + 5.dp.toPx() * scale),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = inkColor,
                        start = Offset(rightEye.x + 12.dp.toPx() * scale, browY - 4.dp.toPx() * scale),
                        end = Offset(rightEye.x - 11.dp.toPx() * scale, browY + 5.dp.toPx() * scale),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                }
                MoodPhase.TRICKSTER -> {
                    drawLine(
                        color = inkColor,
                        start = Offset(leftEye.x - 11.dp.toPx() * scale, browY + 2.dp.toPx() * scale),
                        end = Offset(leftEye.x + 11.dp.toPx() * scale, browY - 4.dp.toPx() * scale),
                        strokeWidth = strokeW * 0.9f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = inkColor,
                        start = Offset(rightEye.x - 11.dp.toPx() * scale, browY - 4.dp.toPx() * scale),
                        end = Offset(rightEye.x + 11.dp.toPx() * scale, browY + 2.dp.toPx() * scale),
                        strokeWidth = strokeW * 0.9f,
                        cap = StrokeCap.Round
                    )
                }
                MoodPhase.PANIC -> {
                    drawLine(
                        color = inkColor,
                        start = Offset(leftEye.x - 11.dp.toPx() * scale, browY + 4.dp.toPx() * scale),
                        end = Offset(leftEye.x + 9.dp.toPx() * scale, browY - 6.dp.toPx() * scale),
                        strokeWidth = strokeW * 0.9f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = inkColor,
                        start = Offset(rightEye.x + 11.dp.toPx() * scale, browY + 4.dp.toPx() * scale),
                        end = Offset(rightEye.x - 9.dp.toPx() * scale, browY - 6.dp.toPx() * scale),
                        strokeWidth = strokeW * 0.9f,
                        cap = StrokeCap.Round
                    )
                    // Animated cartoon sweat drop
                    val dropX = rightEye.x + 28.dp.toPx() * scale
                    val dropY = cy - 12.dp.toPx() * scale + sweatOffsetPx
                    val dropPath = Path().apply {
                        moveTo(dropX, dropY - 9.dp.toPx() * scale)
                        quadraticTo(dropX + 8.dp.toPx() * scale, dropY + 3.dp.toPx() * scale, dropX, dropY + 8.dp.toPx() * scale)
                        quadraticTo(dropX - 8.dp.toPx() * scale, dropY + 3.dp.toPx() * scale, dropX, dropY - 9.dp.toPx() * scale)
                        close()
                    }
                    drawPath(dropPath, color = Color(0xFF7DD3FC))
                }
                else -> Unit
            }
        }
    }

    // Mouth beneath eyes
    val mouthY = cy + 16.dp.toPx() * scale
    when (mood) {
        MoodPhase.CALM -> {
            drawLine(
                color = inkColor.copy(alpha = 0.9f),
                start = Offset(cx - 12.dp.toPx() * scale, mouthY),
                end = Offset(cx + 12.dp.toPx() * scale, mouthY),
                strokeWidth = 3.2.dp.toPx() * scale,
                cap = StrokeCap.Round
            )
        }
        MoodPhase.CURIOUS -> {
            drawCircle(
                color = inkColor,
                radius = 4.dp.toPx() * scale,
                center = Offset(cx + 2.dp.toPx() * scale, mouthY),
                style = Stroke(width = 3.dp.toPx() * scale)
            )
        }
        MoodPhase.ANNOYED -> {
            val frown = Path().apply {
                moveTo(cx - 14.dp.toPx() * scale, mouthY + 4.dp.toPx() * scale)
                quadraticTo(cx, mouthY - 8.dp.toPx() * scale, cx + 14.dp.toPx() * scale, mouthY + 4.dp.toPx() * scale)
            }
            drawPath(frown, inkColor, style = Stroke(3.5.dp.toPx() * scale, cap = StrokeCap.Round))
        }
        MoodPhase.TRICKSTER -> {
            val smirk = Path().apply {
                moveTo(cx - 14.dp.toPx() * scale, mouthY + 2.dp.toPx() * scale)
                quadraticTo(cx + 4.dp.toPx() * scale, mouthY + 6.dp.toPx() * scale, cx + 15.dp.toPx() * scale, mouthY - 4.dp.toPx() * scale)
            }
            drawPath(smirk, inkColor, style = Stroke(3.5.dp.toPx() * scale, cap = StrokeCap.Round))
        }
        MoodPhase.PANIC -> {
            drawRoundRect(
                color = Color(0xFF3E0817),
                topLeft = Offset(cx - 13.dp.toPx() * scale, mouthY - 5.dp.toPx() * scale),
                size = Size(26.dp.toPx() * scale, 13.dp.toPx() * scale),
                cornerRadius = CornerRadius(6.dp.toPx() * scale)
            )
        }
        MoodPhase.VICTORY, MoodPhase.LEGEND -> {
            val smile = Path().apply {
                moveTo(cx - 16.dp.toPx() * scale, mouthY - 3.dp.toPx() * scale)
                quadraticTo(cx, mouthY + 12.dp.toPx() * scale, cx + 16.dp.toPx() * scale, mouthY - 3.dp.toPx() * scale)
            }
            drawPath(smile, inkColor, style = Stroke(4.dp.toPx() * scale, cap = StrokeCap.Round))
        }
    }
}

private fun lerpColor(start: Color, stop: Color, fraction: Float): Color {
    return Color(
        red = start.red + (stop.red - start.red) * fraction,
        green = start.green + (stop.green - start.green) * fraction,
        blue = start.blue + (stop.blue - start.blue) * fraction,
        alpha = start.alpha + (stop.alpha - start.alpha) * fraction
    )
}
