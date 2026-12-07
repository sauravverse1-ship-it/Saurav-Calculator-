package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import com.example.data.AnimationIntensity
import com.example.data.AnimeAtmosphere
import com.example.ui.theme.AetherPalette
import com.example.ui.theme.LocalAetherPalette
import com.example.ui.theme.LocalAnimeAtmosphere
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/**
 * Full-screen non-blocking Sakuga VFX Overlay.
 *
 * Orchestrates theme-specific anime action animations:
 * 1. Equals Ultimate (`resultRevealNonce`):
 *    - SHADOW_MONARCH: "ARISE" shadow pillar + double violet/cyan shockwave + System scanline
 *    - BREATHING_ARTS: Curved twin Hinokami flame & water katana slash arc with flying sparks
 *    - CRIMSON_RIPCORD: Optional 2-frame manga impact flash + radial speed-lines + spark shower
 *    - ZERO_RETURN: Return-by-Death concentric temporal rings + spirit frost diamond burst
 * 2. Clear Sweep (`clearSweepNonce`):
 *    - Diagonal katana/ripcord slice wipe, Re:Zero reverse time-rewind vortex, or System scan purge
 * 3. Error Glitch (`errorShakeNonce`):
 *    - Chromatic cyan/magenta horizontal glitch slices + miasma/crimson pulse
 * 4. Theme Switch Wave (`themeSwitchNonce`):
 *    - Expanding full-screen luminous transformation wave when changing themes
 */
@Composable
fun AnimeActionOverlay(
    resultRevealNonce: Int,
    clearSweepNonce: Int,
    errorShakeNonce: Int,
    themeSwitchNonce: Int,
    comboCount: Int,
    animationIntensity: AnimationIntensity,
    impactFlashEnabled: Boolean,
    atmosphere: AnimeAtmosphere = LocalAnimeAtmosphere.current,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current

    val equalsProgress = remember { Animatable(1f) }
    val clearProgress = remember { Animatable(1f) }
    val errorProgress = remember { Animatable(1f) }
    val themeWaveProgress = remember { Animatable(1f) }

    val scaleMultiplier = when (animationIntensity) {
        AnimationIntensity.SUBTLE -> 0.42f
        AnimationIntensity.FLUID -> 0.72f
        AnimationIntensity.CINEMATIC -> 1.0f
        AnimationIntensity.ANIME_OVERDRIVE -> 1.25f
    }

    LaunchedEffect(resultRevealNonce) {
        if (resultRevealNonce > 0) {
            equalsProgress.snapTo(0f)
            equalsProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (animationIntensity == AnimationIntensity.ANIME_OVERDRIVE) 640 else 500,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    LaunchedEffect(clearSweepNonce) {
        if (clearSweepNonce > 0) {
            clearProgress.snapTo(0f)
            clearProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 390, easing = FastOutSlowInEasing)
            )
        }
    }

    LaunchedEffect(errorShakeNonce) {
        if (errorShakeNonce > 0) {
            errorProgress.snapTo(0f)
            errorProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = LinearEasing)
            )
        }
    }

    LaunchedEffect(themeSwitchNonce) {
        if (themeSwitchNonce > 0) {
            themeWaveProgress.snapTo(0f)
            themeWaveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // 1. Equals Ultimate VFX
        val eq = equalsProgress.value
        if (eq < 0.995f) {
            when (atmosphere) {
                AnimeAtmosphere.SHADOW_MONARCH -> drawShadowMonarchUltimate(
                    p = eq,
                    palette = palette,
                    intensity = scaleMultiplier,
                    impactFlash = impactFlashEnabled && animationIntensity >= AnimationIntensity.CINEMATIC
                )
                AnimeAtmosphere.BREATHING_ARTS -> drawBreathingArtsSlashUltimate(
                    p = eq,
                    palette = palette,
                    intensity = scaleMultiplier
                )
                AnimeAtmosphere.CRIMSON_RIPCORD -> drawCrimsonRipcordImpactUltimate(
                    p = eq,
                    palette = palette,
                    intensity = scaleMultiplier,
                    comboCount = comboCount,
                    impactFlash = impactFlashEnabled && animationIntensity >= AnimationIntensity.CINEMATIC
                )
                AnimeAtmosphere.ZERO_RETURN -> drawZeroReturnUltimate(
                    p = eq,
                    palette = palette,
                    intensity = scaleMultiplier
                )
                else -> drawGenericSakugaUltimate(
                    p = eq,
                    palette = palette,
                    intensity = scaleMultiplier,
                    impactFlash = impactFlashEnabled && animationIntensity == AnimationIntensity.ANIME_OVERDRIVE
                )
            }
        }

        // 2. Clear Sweep VFX
        val clr = clearProgress.value
        if (clr < 0.995f) {
            drawClearSweepFx(
                p = clr,
                atmosphere = atmosphere,
                palette = palette,
                intensity = scaleMultiplier
            )
        }

        // 3. Error Chromatic Glitch VFX
        val err = errorProgress.value
        if (err < 0.995f) {
            drawErrorGlitchFx(
                p = err,
                atmosphere = atmosphere,
                palette = palette,
                intensity = scaleMultiplier
            )
        }

        // 4. Full-Screen Theme Transformation Wave
        val tw = themeWaveProgress.value
        if (tw < 0.995f) {
            drawThemeSwitchWave(
                p = tw,
                palette = palette
            )
        }
    }
}

/** Solo Leveling: "ARISE" violet shadow surge + dual cyan System shockwave + RPG horizontal scanline */
private fun DrawScope.drawShadowMonarchUltimate(
    p: Float,
    palette: AetherPalette,
    intensity: Float,
    impactFlash: Boolean
) {
    val w = size.width
    val h = size.height
    val fade = (1f - p).coerceIn(0f, 1f)
    val anchor = Offset(w * 0.5f, h * 0.28f)

    // Brief 2-frame electric cyan/violet highlight pulse
    if (impactFlash && p < 0.09f) {
        drawRect(color = palette.accent.copy(alpha = 0.14f * (1f - p / 0.09f)))
    }

    // Rising vertical Sovereign shadow pillar
    val pillarHalfW = w * (0.14f + 0.18f * p)
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                palette.ambientGlowSecondary.copy(alpha = (0.34f * fade * intensity).coerceAtMost(0.45f)),
                palette.accent.copy(alpha = (0.22f * fade * intensity).coerceAtMost(0.32f)),
                palette.ambientGlowSecondary.copy(alpha = (0.34f * fade * intensity).coerceAtMost(0.45f)),
                Color.Transparent
            ),
            startX = anchor.x - pillarHalfW,
            endX = anchor.x + pillarHalfW
        ),
        topLeft = Offset(anchor.x - pillarHalfW, 0f),
        size = Size(pillarHalfW * 2f, h * 0.55f)
    )

    // Double System shockwave rings
    val r1 = w * (0.06f + 0.65f * p)
    val r2 = w * (0.02f + 0.44f * p)
    drawCircle(
        color = palette.accent.copy(alpha = (0.65f * fade * intensity).coerceAtMost(0.75f)),
        radius = r1,
        center = anchor,
        style = Stroke(width = (3.2f * fade + 1f) * density)
    )
    drawCircle(
        color = palette.ambientGlowSecondary.copy(alpha = (0.58f * fade * intensity).coerceAtMost(0.68f)),
        radius = r2,
        center = anchor,
        style = Stroke(width = (4.5f * fade + 1f) * density)
    )

    // Rapid RPG System scanline sweep across display zone
    val scanY = h * (0.08f + p * 0.36f)
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, palette.accent.copy(alpha = 0.72f * fade), Color.Transparent)
        ),
        start = Offset(w * 0.04f, scanY),
        end = Offset(w * 0.96f, scanY),
        strokeWidth = 2.4f * density,
        cap = StrokeCap.Round
    )

    // 10 shadow-mana shards radiating upward
    for (i in 0 until 10) {
        val angle = -PI.toFloat() * (0.12f + i * 0.084f)
        val dist = w * (0.10f + 0.42f * p)
        val start = Offset(anchor.x + cos(angle) * dist * 0.6f, anchor.y + sin(angle) * dist * 0.6f)
        val end = Offset(anchor.x + cos(angle) * dist, anchor.y + sin(angle) * dist)
        drawLine(
            color = (if (i % 2 == 0) palette.accent else palette.ambientGlowSecondary).copy(alpha = 0.7f * fade),
            start = start,
            end = end,
            strokeWidth = 2.2f * density,
            cap = StrokeCap.Round
        )
    }
}

/** Demon Slayer: Twin curved Hinokami flame-gold & Water Breathing katana slash arc */
private fun DrawScope.drawBreathingArtsSlashUltimate(
    p: Float,
    palette: AetherPalette,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    val fade = (1f - p).coerceIn(0f, 1f)
    val arcSpan = (p * 1.55f).coerceIn(0.05f, 1f)

    // Curved diagonal katana arc sweeping across display
    val flamePath = Path()
    val waterPath = Path()
    val steps = 18
    for (s in 0..steps) {
        val f = (s / steps.toFloat()) * arcSpan
        val x = w * (0.06f + f * 0.88f)
        val curve = sin(f * PI.toFloat()) * h * 0.14f
        val y = h * (0.37f - f * 0.16f) - curve
        if (s == 0) {
            flamePath.moveTo(x, y)
            waterPath.moveTo(x, y + 10f * density)
        } else {
            flamePath.lineTo(x, y)
            waterPath.lineTo(x, y + 10f * density + sin(f * 3f * PI.toFloat()) * 5f * density)
        }
    }

    // Outer fiery glow aura
    drawPath(
        path = flamePath,
        color = palette.ambientGlowPrimary.copy(alpha = (0.36f * fade * intensity).coerceAtMost(0.48f)),
        style = Stroke(width = (18f * fade + 4f) * density, cap = StrokeCap.Round)
    )
    // Bright incandescent katana core
    drawPath(
        path = flamePath,
        color = Color(0xFFFFE5A0).copy(alpha = (0.85f * fade * intensity).coerceAtMost(0.92f)),
        style = Stroke(width = (4.2f * fade + 1f) * density, cap = StrokeCap.Round)
    )
    // Twin turquoise Water Breathing ribbon trailing beneath the flame
    drawPath(
        path = waterPath,
        color = palette.ambientGlowSecondary.copy(alpha = (0.68f * fade * intensity).coerceAtMost(0.78f)),
        style = Stroke(width = (5.5f * fade + 1.2f) * density, cap = StrokeCap.Round)
    )

    // Scatter flying crimson embers & turquoise droplets along the slash tip
    val tipF = arcSpan
    val tipX = w * (0.06f + tipF * 0.88f)
    val tipY = h * (0.37f - tipF * 0.16f) - sin(tipF * PI.toFloat()) * h * 0.14f
    for (i in 0 until 12) {
        val angle = (i / 12f) * (2f * PI.toFloat()) + p * 2.2f
        val dist = (14f + p * 78f * (0.5f + (i % 3) * 0.25f)) * density
        val px = tipX + cos(angle) * dist
        val py = tipY + sin(angle) * dist
        val color = if (i % 3 == 0) palette.ambientGlowSecondary else palette.ambientGlowPrimary
        drawCircle(
            color = color.copy(alpha = (0.85f * fade).coerceIn(0f, 0.9f)),
            radius = (2.6f * fade + 1f) * density,
            center = Offset(px, py)
        )
    }
}

/** Chainsaw Man: High-contrast 2-frame manga impact flash + radial speed-lines + crimson-gold spark burst */
private fun DrawScope.drawCrimsonRipcordImpactUltimate(
    p: Float,
    palette: AetherPalette,
    intensity: Float,
    comboCount: Int,
    impactFlash: Boolean
) {
    val w = size.width
    val h = size.height
    val fade = (1f - p).coerceIn(0f, 1f)
    val focus = Offset(w * 0.5f, h * 0.29f)

    // Crisp 2-frame anime impact flash (respects comfort toggle)
    if (impactFlash) {
        when {
            p < 0.06f -> drawRect(color = Color.White.copy(alpha = 0.28f))
            p < 0.11f -> drawRect(color = palette.accent.copy(alpha = 0.24f))
        }
    }

    // Explosive radial manga action speed-lines converging on result
    val rays = 24 + (comboCount.coerceAtMost(8) * 2)
    val outerR = hypot(w, h) * 0.75f
    for (i in 0 until rays) {
        val angle = (i / rays.toFloat()) * (2f * PI.toFloat())
        val innerR = min(w, h) * (0.16f + p * 0.34f + (i % 3) * 0.05f)
        val color = if (i % 4 == 0) palette.ambientGlowSecondary else palette.ambientGlowPrimary
        drawLine(
            color = color.copy(alpha = (0.68f * fade * intensity).coerceAtMost(0.80f)),
            start = Offset(focus.x + cos(angle) * innerR, focus.y + sin(angle) * innerR),
            end = Offset(focus.x + cos(angle) * outerR, focus.y + sin(angle) * outerR),
            strokeWidth = ((1.8f + (i % 3) * 1.1f) * fade + 0.8f) * density,
            cap = StrokeCap.Round
        )
    }

    // Directional spark streaks ripping outward
    for (i in 0 until 14) {
        val angle = (i / 14f) * (2f * PI.toFloat()) + 0.18f
        val d0 = min(w, h) * (0.04f + p * 0.42f)
        val d1 = d0 + (22f + (i % 4) * 12f) * fade * density
        val color = if (i % 2 == 0) palette.ambientGlowSecondary else palette.ambientGlowPrimary
        drawLine(
            color = color.copy(alpha = (0.9f * fade).coerceIn(0f, 0.95f)),
            start = Offset(focus.x + cos(angle) * d0, focus.y + sin(angle) * d0),
            end = Offset(focus.x + cos(angle) * d1, focus.y + sin(angle) * d1),
            strokeWidth = 2.8f * density,
            cap = StrokeCap.Round
        )
    }
}

/** Re:Zero: Return-by-Death concentric temporal shockwaves + 4-point cyan spirit frost burst */
private fun DrawScope.drawZeroReturnUltimate(
    p: Float,
    palette: AetherPalette,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    val fade = (1f - p).coerceIn(0f, 1f)
    val anchor = Offset(w * 0.5f, h * 0.28f)

    // Brief twilight miasma vignette pulse
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, palette.ambientGlowPrimary.copy(alpha = 0.22f * fade)),
            center = anchor,
            radius = hypot(w, h) * 0.65f
        )
    )

    // Triple staggered temporal rings
    for (ring in 0 until 3) {
        val localP = ((p - ring * 0.08f).coerceAtLeast(0f) / (1f - ring * 0.08f)).coerceIn(0f, 1f)
        val radius = w * (0.05f + localP * (0.62f - ring * 0.09f))
        val ringFade = (1f - localP).coerceIn(0f, 1f)
        val color = if (ring == 1) palette.ambientGlowSecondary else palette.ambientGlowPrimary
        drawCircle(
            color = color.copy(alpha = (0.68f * ringFade * intensity).coerceAtMost(0.76f)),
            radius = radius,
            center = anchor,
            style = Stroke(width = (3.4f * ringFade + 1f) * density)
        )
    }

    // 10 sharp spirit frost diamonds expanding smoothly
    for (i in 0 until 10) {
        val angle = (i / 10f) * (2f * PI.toFloat()) + p * 0.8f
        val dist = w * (0.06f + p * 0.36f)
        val cx = anchor.x + cos(angle) * dist
        val cy = anchor.y + sin(angle) * dist
        val r = (5.5f * fade + 1.5f) * density
        val diamond = Path().apply {
            moveTo(cx, cy - r * 1.7f)
            lineTo(cx + r * 0.85f, cy)
            lineTo(cx, cy + r * 1.7f)
            lineTo(cx - r * 0.85f, cy)
            close()
        }
        drawPath(
            path = diamond,
            color = (if (i % 2 == 0) palette.ambientGlowSecondary else palette.ambientGlowPrimary)
                .copy(alpha = (0.82f * fade).coerceIn(0f, 0.88f))
        )
    }
}

/** Polished Sakuga shockwave + radial spark rays for all other Studio/Anime themes */
private fun DrawScope.drawGenericSakugaUltimate(
    p: Float,
    palette: AetherPalette,
    intensity: Float,
    impactFlash: Boolean
) {
    val w = size.width
    val h = size.height
    val fade = (1f - p).coerceIn(0f, 1f)
    val anchor = Offset(w * 0.5f, h * 0.29f)

    if (impactFlash && p < 0.07f) {
        drawRect(color = palette.accent.copy(alpha = 0.12f * (1f - p / 0.07f)))
    }

    val radius = w * (0.08f + p * 0.58f)
    drawCircle(
        color = palette.accent.copy(alpha = (0.58f * fade * intensity).coerceAtMost(0.70f)),
        radius = radius,
        center = anchor,
        style = Stroke(width = (3.6f * fade + 1f) * density)
    )
    for (i in 0 until 10) {
        val angle = (i / 10f) * (2f * PI.toFloat())
        val d0 = w * (0.06f + p * 0.26f)
        val d1 = d0 + (26f * fade + 4f) * density
        drawLine(
            color = (if (i % 2 == 0) palette.accent else palette.ambientGlowSecondary).copy(alpha = 0.65f * fade),
            start = Offset(anchor.x + cos(angle) * d0, anchor.y + sin(angle) * d0),
            end = Offset(anchor.x + cos(angle) * d1, anchor.y + sin(angle) * d1),
            strokeWidth = 2.2f * density,
            cap = StrokeCap.Round
        )
    }
}

/** Anime Clear Sweep: Blade wipe, Return-by-Death reverse rewind rings, or System purge scan */
private fun DrawScope.drawClearSweepFx(
    p: Float,
    atmosphere: AnimeAtmosphere,
    palette: AetherPalette,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    val fade = (1f - p).coerceIn(0f, 1f)

    when (atmosphere) {
        AnimeAtmosphere.ZERO_RETURN -> {
            // Time-rewind contracting concentric vortex collapsing back into display
            val center = Offset(w * 0.5f, h * 0.28f)
            val radius = (w * 0.62f * (1f - p)).coerceAtLeast(2f)
            drawCircle(
                color = palette.ambientGlowPrimary.copy(alpha = (0.62f * fade * intensity).coerceAtMost(0.75f)),
                radius = radius,
                center = center,
                style = Stroke(width = (4f * fade + 1.2f) * density)
            )
            drawCircle(
                color = palette.ambientGlowSecondary.copy(alpha = (0.52f * fade * intensity).coerceAtMost(0.65f)),
                radius = (radius * 0.68f).coerceAtLeast(1f),
                center = center,
                style = Stroke(width = (2.5f * fade + 1f) * density)
            )
        }
        AnimeAtmosphere.SHADOW_MONARCH, AnimeAtmosphere.CYBER_MECHA -> {
            // Fast top-to-bottom cyan System purge laser
            val y = h * (0.06f + p * 0.40f)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, palette.accent.copy(alpha = 0.24f * fade), Color.Transparent),
                    startY = y - 24f * density,
                    endY = y + 24f * density
                ),
                topLeft = Offset(0f, y - 24f * density),
                size = Size(w, 48f * density)
            )
            drawLine(
                color = palette.accent.copy(alpha = 0.80f * fade),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 2.2f * density
            )
        }
        else -> {
            // Fast diagonal katana / ripcord wipe slicing cleanly across the display
            val x1 = w * (1.15f - p * 1.35f)
            val y1 = h * 0.08f
            val x2 = x1 - w * 0.34f
            val y2 = h * 0.44f
            drawLine(
                color = palette.ambientGlowPrimary.copy(alpha = (0.42f * fade * intensity).coerceAtMost(0.55f)),
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = (14f * fade + 3f) * density,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = 0.78f * fade),
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = (3f * fade + 1f) * density,
                cap = StrokeCap.Round
            )
        }
    }
}

/** Anime Error Glitch: Horizontal chromatic cyan/magenta slices + miasma/crimson edge distortion */
private fun DrawScope.drawErrorGlitchFx(
    p: Float,
    atmosphere: AnimeAtmosphere,
    palette: AetherPalette,
    intensity: Float
) {
    val w = size.width
    val h = size.height
    val fade = (1f - p).coerceIn(0f, 1f)

    val tint = if (atmosphere == AnimeAtmosphere.ZERO_RETURN) {
        palette.ambientGlowPrimary
    } else {
        palette.errorColor
    }

    // Edge vignette pulse
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, tint.copy(alpha = (0.28f * fade * intensity).coerceAtMost(0.36f))),
            center = Offset(w * 0.5f, h * 0.45f),
            radius = hypot(w, h) * 0.55f
        )
    )

    // Crisp chromatic glitch bars in the display zone
    val jitter = sin(p * 38f) * 18f * density
    for (i in 0 until 5) {
        val barY = h * (0.14f + i * 0.055f)
        val barH = (3.5f + (i % 2) * 3f) * density
        val barX = (w * 0.08f + jitter * (if (i % 2 == 0) 1f else -1f)).coerceIn(0f, w * 0.35f)
        val barW = w * (0.48f + (i % 3) * 0.14f)
        val color = if (i % 2 == 0) Color(0xFF00E5FF) else tint
        drawRect(
            color = color.copy(alpha = 0.42f * fade),
            topLeft = Offset(barX, barY),
            size = Size(barW, barH)
        )
    }
}

/** Expanding luminous radial transformation wave on Theme Switch */
private fun DrawScope.drawThemeSwitchWave(
    p: Float,
    palette: AetherPalette
) {
    val w = size.width
    val h = size.height
    val fade = (1f - p).coerceIn(0f, 1f)
    val origin = Offset(w * 0.5f, h * 0.72f)
    val maxR = hypot(w, h) * 1.15f
    val radius = (maxR * p).coerceAtLeast(2f)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Transparent,
                palette.ambientGlowSecondary.copy(alpha = 0.18f * fade),
                palette.accent.copy(alpha = 0.34f * fade),
                Color.Transparent
            ),
            center = origin,
            radius = radius
        ),
        radius = radius,
        center = origin
    )
    drawCircle(
        color = palette.accent.copy(alpha = 0.72f * fade),
        radius = radius,
        center = origin,
        style = Stroke(width = (5f * fade + 1.5f) * density)
    )
}
