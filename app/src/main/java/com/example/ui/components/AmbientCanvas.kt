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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.AnimationIntensity
import com.example.data.AnimeAtmosphere
import com.example.ui.theme.AetherPalette
import com.example.ui.theme.LocalAetherPalette
import com.example.ui.theme.LocalAnimeAtmosphere
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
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
 * 60 FPS Anime-Inspired Atmospheric Background Canvas:
 * Renders theme-specific layered live artwork (Solo Leveling shadow plumes & RPG grid,
 * Demon Slayer flowing ukiyo-e water ribbons & Hinokami embers, Chainsaw Man manga
 * action speed-lines, Re:Zero swirling Witch's Miasma & spirit frost diamonds, plus
 * Sakura petals, Shinkai comets, Cyber rain, and Shonen ki sparks) that dynamically
 * energize with the user's rapid-tap combo count.
 */
@Composable
fun AmbientCalculatorBackground(
    enabled: Boolean,
    resultPulseNonce: Int,
    atmosphere: AnimeAtmosphere = LocalAnimeAtmosphere.current,
    comboCount: Int = 0,
    animationIntensity: AnimationIntensity = AnimationIntensity.ANIME_OVERDRIVE,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current

    val particles = remember {
        List(32) { i ->
            val f = (i + 1) * 0.6180339f
            AmbientParticle(
                xSeed = (f * 3.7f) % 1f,
                ySeed = ((i * 0.381966f) + 0.13f) % 1f,
                radiusDp = 1.3f + (i % 4) * 0.95f,
                speed = 0.45f + (i % 5) * 0.18f,
                phase = i * 0.62f,
                alpha = 0.14f + (i % 4) * 0.08f,
                useSecondary = i % 3 == 0
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "ambientCanvas")
    val driftPhase = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "driftPhase"
    )
    val fastPhase = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fastPhase"
    )
    val breathe = infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = FastOutSlowInEasing),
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
                animationSpec = tween(durationMillis = 740, easing = FastOutSlowInEasing)
            )
        }
    }

    val intensityBoost = when (animationIntensity) {
        AnimationIntensity.SUBTLE -> 0.55f
        AnimationIntensity.FLUID -> 0.82f
        AnimationIntensity.CINEMATIC -> 1.0f
        AnimationIntensity.ANIME_OVERDRIVE -> 1.24f
    }
    val comboEnergy = (comboCount.coerceAtMost(12) / 12f)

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
        val fast = fastPhase.value
        val b = breathe.value
        val glowAlphaScale = (if (palette.isLight) 0.16f else 0.18f) * intensityBoost.coerceAtMost(1.15f)

        // Core dual breathing nebula orbs for atmospheric depth
        val orb1Center = Offset(
            x = w * (0.76f + 0.11f * cos(t)),
            y = h * (0.18f + 0.06f * sin(t * 1.1f))
        )
        val orb1Radius = (w * 0.68f * b).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.ambientGlowPrimary.copy(alpha = (glowAlphaScale * (1f + comboEnergy * 0.35f)).coerceAtMost(0.32f)),
                    Color.Transparent
                ),
                center = orb1Center,
                radius = orb1Radius
            ),
            radius = orb1Radius,
            center = orb1Center
        )

        val orb2Center = Offset(
            x = w * (0.20f + 0.10f * sin(t * 0.9f)),
            y = h * (0.58f + 0.07f * cos(t))
        )
        val orb2Radius = (w * 0.62f * (2.02f - b)).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.ambientGlowSecondary.copy(alpha = (glowAlphaScale * 0.85f * (1f + comboEnergy * 0.3f)).coerceAtMost(0.28f)),
                    Color.Transparent
                ),
                center = orb2Center,
                radius = orb2Radius
            ),
            radius = orb2Radius,
            center = orb2Center
        )

        // Theme-specific anime procedural Canvas atmospheres
        when (atmosphere) {
            AnimeAtmosphere.SHADOW_MONARCH -> drawShadowMonarchAtmosphere(
                palette = palette,
                particles = particles,
                t = t,
                fast = fast,
                comboEnergy = comboEnergy,
                intensityBoost = intensityBoost
            )
            AnimeAtmosphere.BREATHING_ARTS -> drawBreathingArtsAtmosphere(
                palette = palette,
                particles = particles,
                t = t,
                fast = fast,
                comboEnergy = comboEnergy,
                intensityBoost = intensityBoost
            )
            AnimeAtmosphere.CRIMSON_RIPCORD -> drawCrimsonRipcordAtmosphere(
                palette = palette,
                particles = particles,
                t = t,
                fast = fast,
                comboEnergy = comboEnergy,
                intensityBoost = intensityBoost
            )
            AnimeAtmosphere.ZERO_RETURN -> drawZeroReturnAtmosphere(
                palette = palette,
                particles = particles,
                t = t,
                fast = fast,
                comboEnergy = comboEnergy,
                intensityBoost = intensityBoost
            )
            AnimeAtmosphere.SAKURA_PETALS -> drawSakuraPetalsAtmosphere(
                palette = palette,
                particles = particles,
                t = t,
                intensityBoost = intensityBoost
            )
            AnimeAtmosphere.SHINKAI_COMET -> drawShinkaiCometAtmosphere(
                palette = palette,
                particles = particles,
                t = t,
                fast = fast,
                intensityBoost = intensityBoost
            )
            AnimeAtmosphere.SHONEN_EMBERS -> drawShonenEmbersAtmosphere(
                palette = palette,
                particles = particles,
                t = t,
                comboEnergy = comboEnergy,
                intensityBoost = intensityBoost
            )
            AnimeAtmosphere.CYBER_MECHA -> drawCyberMechaAtmosphere(
                palette = palette,
                particles = particles,
                t = t,
                fast = fast,
                comboEnergy = comboEnergy,
                intensityBoost = intensityBoost
            )
            AnimeAtmosphere.SPIRIT_CHARMS -> drawSpiritCharmsAtmosphere(
                palette = palette,
                particles = particles,
                t = t,
                intensityBoost = intensityBoost
            )
            AnimeAtmosphere.NEBULA_SPARK -> drawNebulaSparkAtmosphere(
                palette = palette,
                particles = particles,
                t = t,
                intensityBoost = intensityBoost
            )
        }

        // Result reveal radial shockwave ring synchronized with '=' press
        val wave = shockwave.value
        if (wave < 0.99f) {
            val center = Offset(w * 0.5f, h * 0.30f)
            val radius = (w * 0.10f + w * 0.78f * wave).coerceAtLeast(1f)
            val ringAlpha = (1f - wave) * (if (palette.isLight) 0.28f else 0.42f)
            drawCircle(
                color = palette.accent.copy(alpha = ringAlpha),
                radius = radius,
                center = center,
                style = Stroke(width = (3.8f - 2.8f * wave) * density)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.ambientGlowPrimary.copy(alpha = ringAlpha * 0.34f),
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

/** Solo Leveling: Sovereign shadow plumes rising from abyss + subtle cyan RPG System grid & HUD ticks */
private fun DrawScope.drawShadowMonarchAtmosphere(
    palette: AetherPalette,
    particles: List<AmbientParticle>,
    t: Float,
    fast: Float,
    comboEnergy: Float,
    intensityBoost: Float
) {
    val w = size.width
    val h = size.height

    // Whisper-subtle RPG System blueprint grid lines
    val gridAlpha = (0.026f + comboEnergy * 0.045f) * intensityBoost.coerceAtMost(1.15f)
    val stepX = w / 7f
    val stepY = h / 12f
    for (i in 1..6) {
        drawLine(
            color = palette.accent.copy(alpha = gridAlpha),
            start = Offset(stepX * i, 0f),
            end = Offset(stepX * i, h),
            strokeWidth = 0.8f * density
        )
    }
    for (j in 1..11) {
        drawLine(
            color = palette.accent.copy(alpha = gridAlpha * 0.75f),
            start = Offset(0f, stepY * j),
            end = Offset(w, stepY * j),
            strokeWidth = 0.8f * density
        )
    }

    // Slow horizontal RPG System scan beam
    val scanY = ((fast * 1.15f) % 1f) * h
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                palette.accent.copy(alpha = (0.06f + comboEnergy * 0.06f).coerceAtMost(0.14f)),
                Color.Transparent
            ),
            startY = scanY - 36f * density,
            endY = scanY + 36f * density
        ),
        topLeft = Offset(0f, scanY - 36f * density),
        size = Size(w, 72f * density)
    )

    // Rising shadow-violet aura wisps from the bottom void
    for (i in 0 until 7) {
        val baseX = w * (0.08f + i * 0.14f) + sin(t * (1.2f + i * 0.15f) + i) * 18f * density
        val plumeHeight = h * (0.22f + (i % 3) * 0.08f + comboEnergy * 0.12f)
        val path = Path().apply {
            moveTo(baseX - 28f * density, h)
            quadraticTo(
                baseX + sin(t * 2f + i) * 24f * density,
                h - plumeHeight * 0.55f,
                baseX + cos(t * 1.6f + i) * 14f * density,
                h - plumeHeight
            )
            quadraticTo(
                baseX + 26f * density + sin(t * 2f + i) * 12f * density,
                h - plumeHeight * 0.5f,
                baseX + 34f * density,
                h
            )
            close()
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    palette.ambientGlowSecondary.copy(alpha = (0.16f + comboEnergy * 0.10f).coerceAtMost(0.28f)),
                    palette.ambientGlowPrimary.copy(alpha = 0.06f)
                ),
                startY = h - plumeHeight,
                endY = h
            )
        )
    }

    // Floating sovereign violet & system cyan mana motes rising upward
    for (p in particles) {
        val px = ((p.xSeed + 0.04f * sin(t * p.speed + p.phase)) * w).coerceIn(0f, w)
        val py = ((p.ySeed - (t / (2f * PI.toFloat())) * 0.42f * p.speed + 2f) % 1f) * h
        val twinkle = 0.5f + 0.5f * sin(t * 3.2f + p.phase)
        val color = if (p.useSecondary) palette.accent else palette.ambientGlowSecondary
        val alpha = (p.alpha * twinkle * intensityBoost).coerceIn(0f, 0.48f)
        drawCircle(
            color = color.copy(alpha = alpha),
            radius = p.radiusDp * density,
            center = Offset(px, py)
        )
    }
}

/** Demon Slayer: Flowing Ukiyo-e turquoise water wave ribbons + rising Hinokami crimson-gold embers */
private fun DrawScope.drawBreathingArtsAtmosphere(
    palette: AetherPalette,
    particles: List<AmbientParticle>,
    t: Float,
    fast: Float,
    comboEnergy: Float,
    intensityBoost: Float
) {
    val w = size.width
    val h = size.height

    // Flowing ukiyo-e curved water & flame energy ribbons
    val ribbonCount = 4
    for (r in 0 until ribbonCount) {
        val isFlame = r % 2 == 0
        val yBase = h * (0.24f + r * 0.19f)
        val amp = (18f + r * 6f + comboEnergy * 16f) * density
        val path = Path()
        val segments = 14
        for (s in 0..segments) {
            val frac = s / segments.toFloat()
            val x = frac * w
            val waveOffset = sin(frac * PI.toFloat() * (2.2f + r * 0.4f) + t * (if (isFlame) 1.5f else -1.3f) + r) * amp
            val y = yBase + waveOffset
            if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        val color = if (isFlame) palette.ambientGlowPrimary else palette.ambientGlowSecondary
        drawPath(
            path = path,
            color = color.copy(alpha = (0.11f + comboEnergy * 0.08f) * intensityBoost.coerceAtMost(1.25f)),
            style = Stroke(width = (3.2f + (r % 2) * 1.4f) * density, cap = StrokeCap.Round)
        )
        drawPath(
            path = path,
            color = color.copy(alpha = (0.045f + comboEnergy * 0.04f)),
            style = Stroke(width = (12f + r * 2f) * density, cap = StrokeCap.Round)
        )
    }

    // Rising Hinokami flame embers & floating turquoise droplets
    for (p in particles) {
        val driftX = sin(t * 2.1f * p.speed + p.phase) * 0.06f
        val px = ((p.xSeed + driftX + 1f) % 1f) * w
        val py = ((p.ySeed - (t / (2f * PI.toFloat())) * (0.55f + comboEnergy * 0.4f) * p.speed + 2f) % 1f) * h
        val flicker = 0.55f + 0.45f * sin(fast * 2f * PI.toFloat() + p.phase * 2f)
        val color = if (p.useSecondary) palette.ambientGlowSecondary else palette.ambientGlowPrimary
        val rPx = p.radiusDp * density * (1f + comboEnergy * 0.35f)
        val alpha = (p.alpha * 1.3f * flicker * intensityBoost).coerceIn(0f, 0.55f)
        drawCircle(
            color = color.copy(alpha = alpha * 0.35f),
            radius = rPx * 2.4f,
            center = Offset(px, py)
        )
        drawCircle(
            color = color.copy(alpha = alpha),
            radius = rPx,
            center = Offset(px, py)
        )
    }
}

/** Chainsaw Man: Raw radial manga action speed-lines (intensifying with combo) + directional rev sparks */
private fun DrawScope.drawCrimsonRipcordAtmosphere(
    palette: AetherPalette,
    particles: List<AmbientParticle>,
    t: Float,
    fast: Float,
    comboEnergy: Float,
    intensityBoost: Float
) {
    val w = size.width
    val h = size.height
    val center = Offset(w * 0.5f, h * 0.42f)
    val maxR = min(w, h) * 0.92f

    // Radial manga speed-lines along viewport perimeter
    val lineCount = 28 + (comboEnergy * 20).toInt()
    for (i in 0 until lineCount) {
        val angle = (i.toFloat() / lineCount) * (2f * PI.toFloat()) + sin(t * 0.5f + i) * 0.025f
        val jitter = ((i * 37 + (fast * 12).toInt()) % 10) / 10f
        val innerRatio = (0.58f - comboEnergy * 0.18f + jitter * 0.14f).coerceIn(0.32f, 0.80f)
        val start = Offset(
            x = center.x + cos(angle) * maxR * innerRatio,
            y = center.y + sin(angle) * maxR * innerRatio
        )
        val end = Offset(
            x = center.x + cos(angle) * maxR * 1.35f,
            y = center.y + sin(angle) * maxR * 1.35f
        )
        val isHazard = i % 5 == 0
        val color = if (isHazard) palette.ambientGlowSecondary else palette.ambientGlowPrimary
        val alpha = ((0.08f + comboEnergy * 0.16f + jitter * 0.06f) * intensityBoost).coerceIn(0f, 0.34f)
        drawLine(
            color = color.copy(alpha = alpha),
            start = start,
            end = end,
            strokeWidth = (1.1f + (i % 3) * 0.65f) * density,
            cap = StrokeCap.Round
        )
    }

    // Sharp diagonal chainsaw grind sparks
    for (p in particles) {
        val progress = (p.xSeed + fast * p.speed * (0.9f + comboEnergy * 0.7f)) % 1f
        val sx = progress * w
        val sy = ((p.ySeed + progress * 0.32f) % 1f) * h
        val sparkLen = (8f + p.radiusDp * 3.5f + comboEnergy * 10f) * density
        val color = if (p.useSecondary) palette.ambientGlowSecondary else palette.ambientGlowPrimary
        drawLine(
            color = color.copy(alpha = (p.alpha * 1.5f * intensityBoost).coerceIn(0f, 0.52f)),
            start = Offset(sx, sy),
            end = Offset(sx - sparkLen, sy - sparkLen * 0.42f),
            strokeWidth = 1.6f * density,
            cap = StrokeCap.Round
        )
    }
}

/** Re:Zero: Swirling dark-violet Witch's Miasma tendrils + spectral frost 4-point diamond shards */
private fun DrawScope.drawZeroReturnAtmosphere(
    palette: AetherPalette,
    particles: List<AmbientParticle>,
    t: Float,
    fast: Float,
    comboEnergy: Float,
    intensityBoost: Float
) {
    val w = size.width
    val h = size.height

    // Swirling Witch's Miasma violet-magenta tendrils
    for (k in 0 until 5) {
        val centerX = w * (0.15f + k * 0.18f)
        val path = Path()
        val steps = 12
        for (s in 0..steps) {
            val f = s / steps.toFloat()
            val y = h * (0.05f + f * 0.90f)
            val sway = sin(f * PI.toFloat() * 2.4f + t * (1.1f + k * 0.18f) + k) * (24f + comboEnergy * 16f) * density
            val x = centerX + sway
            if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = palette.ambientGlowPrimary.copy(alpha = (0.09f + comboEnergy * 0.08f) * intensityBoost.coerceAtMost(1.2f)),
            style = Stroke(width = (7f + (k % 2) * 4f) * density, cap = StrokeCap.Round)
        )
    }

    // Spectral Return-by-Death concentric time aura around upper display
    val auraCenter = Offset(w * 0.5f, h * 0.28f)
    val pulseRadius = w * (0.28f + 0.06f * sin(t * 2f))
    drawCircle(
        color = palette.ambientGlowPrimary.copy(alpha = (0.08f + comboEnergy * 0.09f).coerceAtMost(0.20f)),
        radius = pulseRadius,
        center = auraCenter,
        style = Stroke(width = 1.5f * density)
    )

    // Floating 4-point cyan spirit frost diamonds & violet miasma motes
    for (p in particles) {
        val px = ((p.xSeed + 0.05f * cos(t * p.speed + p.phase)) * w).coerceIn(0f, w)
        val py = ((p.ySeed - (t / (2f * PI.toFloat())) * 0.26f * p.speed + 1f) % 1f) * h
        val twinkle = 0.5f + 0.5f * sin(fast * 2f * PI.toFloat() + p.phase)
        val color = if (p.useSecondary) palette.ambientGlowSecondary else palette.ambientGlowPrimary
        val r = (p.radiusDp * 1.45f) * density
        val alpha = (p.alpha * 1.45f * twinkle * intensityBoost).coerceIn(0f, 0.55f)
        if (p.useSecondary) {
            val diamond = Path().apply {
                moveTo(px, py - r * 1.6f)
                lineTo(px + r * 0.9f, py)
                lineTo(px, py + r * 1.6f)
                lineTo(px - r * 0.9f, py)
                close()
            }
            drawPath(path = diamond, color = color.copy(alpha = alpha))
        } else {
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = r,
                center = Offset(px, py)
            )
        }
    }
}

/** Sakura Dusk / Rose Obsidian: Drifting rotated sakura petals */
private fun DrawScope.drawSakuraPetalsAtmosphere(
    palette: AetherPalette,
    particles: List<AmbientParticle>,
    t: Float,
    intensityBoost: Float
) {
    val w = size.width
    val h = size.height
    for (p in particles) {
        val px = ((p.xSeed + (t / (2f * PI.toFloat())) * 0.18f * p.speed + 0.04f * sin(t * 2f + p.phase)) % 1f) * w
        val py = ((p.ySeed + (t / (2f * PI.toFloat())) * 0.25f * p.speed) % 1f) * h
        val angle = (t * 40f * p.speed + p.phase * 57f) % 360f
        val petalW = p.radiusDp * 2.4f * density
        val petalH = p.radiusDp * 1.15f * density
        val color = if (p.useSecondary) palette.ambientGlowSecondary else palette.ambientGlowPrimary
        rotate(degrees = angle, pivot = Offset(px, py)) {
            drawOval(
                color = color.copy(alpha = (p.alpha * 1.4f * intensityBoost).coerceIn(0f, 0.48f)),
                topLeft = Offset(px - petalW * 0.5f, py - petalH * 0.5f),
                size = Size(petalW, petalH)
            )
        }
    }
}

/** Starlit Comet / Cobalt Horizon: Twinkling indigo starfield + diagonal comet trails */
private fun DrawScope.drawShinkaiCometAtmosphere(
    palette: AetherPalette,
    particles: List<AmbientParticle>,
    t: Float,
    fast: Float,
    intensityBoost: Float
) {
    val w = size.width
    val h = size.height
    for (p in particles) {
        val px = p.xSeed * w
        val py = p.ySeed * h
        val twinkle = 0.35f + 0.65f * sin(t * 3f + p.phase)
        val color = if (p.useSecondary) palette.ambientGlowSecondary else palette.ambientGlowPrimary
        drawCircle(
            color = color.copy(alpha = (p.alpha * 1.5f * twinkle * intensityBoost).coerceIn(0f, 0.55f)),
            radius = p.radiusDp * 0.85f * density,
            center = Offset(px, py)
        )
    }
    // Two diagonal luminous comet streaks
    for (c in 0 until 2) {
        val prog = (fast + c * 0.5f) % 1f
        val headX = w * (0.15f + c * 0.35f) + prog * w * 0.65f
        val headY = h * (0.06f + c * 0.14f) + prog * h * 0.42f
        val tailLen = 84f * density
        val alpha = sin(prog * PI.toFloat()).coerceIn(0f, 1f) * 0.45f * intensityBoost.coerceAtMost(1.2f)
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, palette.ambientGlowSecondary.copy(alpha = alpha)),
                start = Offset(headX - tailLen, headY - tailLen * 0.65f),
                end = Offset(headX, headY)
            ),
            start = Offset(headX - tailLen, headY - tailLen * 0.65f),
            end = Offset(headX, headY),
            strokeWidth = 2.2f * density,
            cap = StrokeCap.Round
        )
    }
}

/** Shonen Flame / Solar Poster: Rising blazing ki sparks */
private fun DrawScope.drawShonenEmbersAtmosphere(
    palette: AetherPalette,
    particles: List<AmbientParticle>,
    t: Float,
    comboEnergy: Float,
    intensityBoost: Float
) {
    if (palette.isLight) return
    val w = size.width
    val h = size.height
    for (p in particles) {
        val px = ((p.xSeed + 0.03f * sin(t * 2.5f + p.phase)) * w).coerceIn(0f, w)
        val py = ((p.ySeed - (t / (2f * PI.toFloat())) * (0.5f + comboEnergy * 0.45f) * p.speed + 2f) % 1f) * h
        val color = if (p.useSecondary) palette.ambientGlowSecondary else palette.ambientGlowPrimary
        val streak = (6f + p.radiusDp * 2.4f + comboEnergy * 8f) * density
        drawLine(
            color = color.copy(alpha = (p.alpha * 1.4f * intensityBoost).coerceIn(0f, 0.50f)),
            start = Offset(px, py),
            end = Offset(px, py + streak),
            strokeWidth = (p.radiusDp * 0.9f) * density,
            cap = StrokeCap.Round
        )
    }
}

/** Neo-Tokyo / Mecha Unit-01 / Emerald Synth: Vertical neon data streaks & scanlines */
private fun DrawScope.drawCyberMechaAtmosphere(
    palette: AetherPalette,
    particles: List<AmbientParticle>,
    t: Float,
    fast: Float,
    comboEnergy: Float,
    intensityBoost: Float
) {
    val w = size.width
    val h = size.height
    for (p in particles) {
        val px = p.xSeed * w
        val py = ((p.ySeed + fast * p.speed * (0.7f + comboEnergy * 0.5f)) % 1f) * h
        val streakLen = (14f + p.radiusDp * 6f) * density
        val color = if (p.useSecondary) palette.ambientGlowSecondary else palette.ambientGlowPrimary
        drawLine(
            color = color.copy(alpha = (p.alpha * 1.35f * intensityBoost).coerceIn(0f, 0.42f)),
            start = Offset(px, py - streakLen),
            end = Offset(px, py),
            strokeWidth = 1.4f * density,
            cap = StrokeCap.Round
        )
    }
}

/** Moonlit Spirit: Gentle drifting ink & spirit orbs on washi silk */
private fun DrawScope.drawSpiritCharmsAtmosphere(
    palette: AetherPalette,
    particles: List<AmbientParticle>,
    t: Float,
    intensityBoost: Float
) {
    val w = size.width
    val h = size.height
    for (p in particles.take(16)) {
        val px = ((p.xSeed + 0.05f * sin(t * p.speed + p.phase)) * w).coerceIn(0f, w)
        val py = ((p.ySeed - (t / (2f * PI.toFloat())) * 0.14f * p.speed + 1f) % 1f) * h
        val color = if (p.useSecondary) palette.ambientGlowSecondary else palette.ambientGlowPrimary
        drawCircle(
            color = color.copy(alpha = (p.alpha * 0.85f * intensityBoost).coerceIn(0f, 0.25f)),
            radius = p.radiusDp * 1.1f * density,
            center = Offset(px, py)
        )
    }
}

/** Obsidian Pulse / Titanium Frost: Crisp luminous floating nebula particles */
private fun DrawScope.drawNebulaSparkAtmosphere(
    palette: AetherPalette,
    particles: List<AmbientParticle>,
    t: Float,
    intensityBoost: Float
) {
    if (palette.isLight) return
    val w = size.width
    val h = size.height
    for (p in particles) {
        val px = ((p.xSeed + 0.05f * sin(t * p.speed + p.phase)) * w).coerceIn(0f, w)
        val py = ((p.ySeed - (t / (2f * PI.toFloat())) * 0.16f * p.speed + 1f) % 1f) * h
        val twinkle = 0.55f + 0.45f * sin(t * 2f + p.phase)
        val color = if (p.useSecondary) palette.ambientGlowSecondary else palette.ambientGlowPrimary
        drawCircle(
            color = color.copy(alpha = (p.alpha * twinkle * intensityBoost).coerceIn(0f, 0.38f)),
            radius = p.radiusDp * density,
            center = Offset(px, py)
        )
    }
}
