package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.LocalAetherPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class AmbientParticle(
    val xSeed: Float,
    val ySeed: Float,
    val radiusDp: Float,
    val speed: Float,
    val phase: Float,
    val alpha: Float,
    val useSecondary: Boolean
)

/**
 * 60 FPS Ambient Atmospheric Background:
 * Renders layered theme gradients, breathing radial nebula lighting orbs,
 * subtle drifting micro-particles, and an interactive shockwave glow pulse
 * synchronized with every equals (=) reveal.
 */
@Composable
fun AmbientCalculatorBackground(
    enabled: Boolean,
    resultPulseNonce: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current

    val particles = remember {
        List(26) { i ->
            val f = (i + 1) * 0.6180339f
            AmbientParticle(
                xSeed = (f * 3.7f) % 1f,
                ySeed = ((i * 0.381966f) + 0.13f) % 1f,
                radiusDp = 1.2f + (i % 4) * 0.85f,
                speed = 0.4f + (i % 5) * 0.16f,
                phase = i * 0.55f,
                alpha = 0.10f + (i % 4) * 0.065f,
                useSecondary = i % 3 == 0
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "ambientCanvas")
    val driftPhase = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "driftPhase"
    )
    val breathe = infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    val shockwave = remember { Animatable(1f) }
    LaunchedEffect(resultPulseNonce) {
        if (resultPulseNonce > 0) {
            shockwave.snapTo(0f)
            shockwave.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Base multi-stop surface gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(palette.backgroundTop, palette.backgroundBottom)
            )
        )

        if (!enabled) return@Canvas

        val t = driftPhase.value
        val b = breathe.value
        val glowAlphaScale = if (palette.isLight) 0.18f else 0.17f

        // Upper-right ambient orb
        val orb1Center = Offset(
            x = w * (0.76f + 0.11f * cos(t)),
            y = h * (0.18f + 0.06f * sin(t * 1.1f))
        )
        val orb1Radius = (w * 0.65f * b).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.ambientGlowPrimary.copy(alpha = glowAlphaScale),
                    Color.Transparent
                ),
                center = orb1Center,
                radius = orb1Radius
            ),
            radius = orb1Radius,
            center = orb1Center
        )

        // Lower-left secondary ambient orb
        val orb2Center = Offset(
            x = w * (0.20f + 0.10f * sin(t * 0.9f)),
            y = h * (0.52f + 0.07f * cos(t))
        )
        val orb2Radius = (w * 0.58f * (2.02f - b)).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.ambientGlowSecondary.copy(alpha = glowAlphaScale * 0.8f),
                    Color.Transparent
                ),
                center = orb2Center,
                radius = orb2Radius
            ),
            radius = orb2Radius,
            center = orb2Center
        )

        // Subtle floating luminous micro-particles (skip on bright Solar Poster to keep poster ultra-clean)
        if (!palette.isLight) {
            for (p in particles) {
                val px = ((p.xSeed + 0.05f * sin(t * p.speed + p.phase)) * w).coerceIn(0f, w)
                val py = ((p.ySeed - (t / (2f * PI.toFloat())) * 0.15f * p.speed + 1f) % 1f) * h
                val twinkle = 0.55f + 0.45f * sin(t * 2f + p.phase)
                val color = if (p.useSecondary) palette.ambientGlowSecondary else palette.ambientGlowPrimary
                drawCircle(
                    color = color.copy(alpha = (p.alpha * twinkle).coerceIn(0f, 0.35f)),
                    radius = p.radiusDp * density,
                    center = Offset(px, py)
                )
            }
        }

        // Result reveal radial shockwave ring synchronized with '=' press
        val wave = shockwave.value
        if (wave < 0.99f) {
            val center = Offset(w * 0.5f, h * 0.30f)
            val radius = (w * 0.12f + w * 0.72f * wave).coerceAtLeast(1f)
            val ringAlpha = (1f - wave) * (if (palette.isLight) 0.28f else 0.38f)
            drawCircle(
                color = palette.accent.copy(alpha = ringAlpha),
                radius = radius,
                center = center,
                style = Stroke(width = (3.5f - 2.5f * wave) * density)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = ringAlpha * 0.32f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }
    }
}
