package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.ParticleEvent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Particle(
    val angle: Float,
    val speed: Float,
    val radius: Float,
    val color: Color,
    val isRect: Boolean,
    val spin: Float,
    val gravity: Float
)

@Composable
fun ParticleBurstOverlay(
    burstEvent: ParticleEvent?,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(1f) }
    var activeParticles by remember { mutableStateOf<List<Particle>>(emptyList()) }
    var originFractionY by remember { mutableStateOf(0.58f) }

    LaunchedEffect(burstEvent?.id) {
        val event = burstEvent ?: return@LaunchedEffect
        val rng = Random(event.id * 997L + event.clickCount)

        val count = when {
            event.isLegendBurst -> 70
            event.isVictoryBurst -> 64
            event.clickCount >= 80 -> 20
            event.clickCount >= 50 -> 16
            else -> 12
        }
        originFractionY = if (event.isVictoryBurst || event.isLegendBurst) 0.45f else 0.58f

        val palette = when {
            event.isLegendBurst -> listOf(
                Color(0xFFFACC15),
                Color(0xFFFFF08A),
                Color(0xFFF59E0B),
                Color(0xFFFF6B6B),
                Color(0xFFA78BFA),
                Color(0xFFFFFFFF)
            )
            event.isVictoryBurst -> listOf(
                Color(0xFF10B981),
                Color(0xFFFACC15),
                Color(0xFF38BDF8),
                Color(0xFFF43F5E),
                Color(0xFFA855F7)
            )
            else -> listOf(
                Color(0xFFE63946),
                Color(0xFFFFB703),
                Color(0xFFFB7185),
                Color(0xFFFFD166)
            )
        }

        activeParticles = List(count) {
            val spreadAngle = rng.nextFloat() * (2f * PI.toFloat())
            val maxSpeed = if (event.isVictoryBurst || event.isLegendBurst) 560f else 260f
            Particle(
                angle = spreadAngle,
                speed = maxSpeed * (0.35f + rng.nextFloat() * 0.75f),
                radius = if (event.isVictoryBurst || event.isLegendBurst) {
                    7f + rng.nextFloat() * 9f
                } else {
                    4f + rng.nextFloat() * 6f
                },
                color = palette[rng.nextInt(palette.size)],
                isRect = event.isVictoryBurst || event.isLegendBurst || rng.nextBoolean(),
                spin = (rng.nextFloat() - 0.5f) * 540f,
                gravity = if (event.isVictoryBurst || event.isLegendBurst) 460f else 280f
            )
        }

        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = if (event.isVictoryBurst || event.isLegendBurst) 1500 else 580,
                easing = LinearEasing
            )
        )
    }

    val t = progress.value
    if (t >= 1f || activeParticles.isEmpty()) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val origin = Offset(size.width / 2f, size.height * originFractionY)
        val alpha = (1f - t).coerceIn(0f, 1f)
        val easedT = 1f - (1f - t) * (1f - t)

        activeParticles.forEach { p ->
            val dx = cos(p.angle) * p.speed * easedT * density / 2.2f
            val dy = sin(p.angle) * p.speed * easedT * density / 2.2f + (p.gravity * t * t * density / 2.5f)
            val center = Offset(origin.x + dx, origin.y + dy)
            val color = p.color.copy(alpha = alpha)

            if (p.isRect) {
                rotate(degrees = p.spin * t, pivot = center) {
                    drawRect(
                        color = color,
                        topLeft = Offset(center.x - p.radius, center.y - p.radius * 0.55f),
                        size = Size(p.radius * 2f, p.radius * 1.1f)
                    )
                }
            } else {
                drawCircle(
                    color = color,
                    radius = p.radius * (1f - t * 0.4f),
                    center = center
                )
            }
        }
    }
}
