package com.example.ui.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.data.AnimationIntensity
import com.example.ui.components.CalcKeyCategory
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Advanced Spring Physics & Anime Sakuga Motion Controller for all touch surfaces.
 *
 * Manages coupled Animatables for:
 * - scale (compressive travel + elastic overshoot release)
 * - squash/stretch ratio (subtle anime X/Y decoupling in Cinematic & Sakuga tiers)
 * - pressDepthPx (physical Y-axis keycap travel)
 * - glowAlpha (radial press bloom decaying with spring physics)
 * - burstProgress (0 -> 1 expanding impact ring & micro-particle burst on tap)
 */
@Stable
class SpringAnimationController(
    val interactionSource: MutableInteractionSource,
    private val intensity: AnimationIntensity,
    private val category: CalcKeyCategory
) {
    val scaleAnim = Animatable(1f)
    val depthAnim = Animatable(0f)
    val glowAnim = Animatable(0f)
    val burstAnim = Animatable(1f)
    var isPressed by mutableStateOf(false)
        internal set

    val scale: Float get() = scaleAnim.value
    val pressDepthFactor: Float get() = depthAnim.value
    val glowAlpha: Float get() = glowAnim.value
    val burstProgress: Float get() = burstAnim.value

    /**
     * Subtle Sakuga squash-and-stretch: when compressed, widens slightly on X
     * and tightens slightly on Y, then snaps vertically on elastic rebound.
     */
    val scaleX: Float
        get() {
            val s = scaleAnim.value
            val factor = when (intensity) {
                AnimationIntensity.ANIME_OVERDRIVE -> 0.24f
                AnimationIntensity.CINEMATIC -> 0.12f
                else -> 0f
            }
            return s + (1f - s) * factor
        }

    val scaleY: Float
        get() {
            val s = scaleAnim.value
            val factor = when (intensity) {
                AnimationIntensity.ANIME_OVERDRIVE -> 0.20f
                AnimationIntensity.CINEMATIC -> 0.10f
                else -> 0f
            }
            return s - (1f - s) * factor
        }

    private val compressionDelta: Float
        get() = intensity.scaleDelta * when (category) {
            CalcKeyCategory.EQUALS -> 1.24f
            CalcKeyCategory.OPERATOR -> 1.12f
            CalcKeyCategory.SCIENTIFIC -> 0.94f
            CalcKeyCategory.FUNCTION -> 1.04f
            CalcKeyCategory.DIGIT -> 1.00f
        }

    private val releaseDamping: Float
        get() = when (intensity) {
            AnimationIntensity.SUBTLE -> 0.62f
            AnimationIntensity.FLUID -> 0.44f
            AnimationIntensity.CINEMATIC -> 0.34f
            AnimationIntensity.ANIME_OVERDRIVE -> 0.27f
        }

    private val releaseStiffness: Float
        get() = when (intensity) {
            AnimationIntensity.SUBTLE -> 620f
            AnimationIntensity.FLUID -> 460f
            AnimationIntensity.CINEMATIC -> 380f
            AnimationIntensity.ANIME_OVERDRIVE -> 320f
        }

    internal suspend fun onPressDown() = coroutineScope {
        isPressed = true
        val targetScale = (1f - compressionDelta).coerceAtLeast(0.81f)
        launch {
            scaleAnim.animateTo(
                targetValue = targetScale,
                animationSpec = spring(
                    dampingRatio = 0.76f,
                    stiffness = intensity.stiffness * 1.55f
                )
            )
        }
        launch {
            depthAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.80f,
                    stiffness = intensity.stiffness * 1.55f
                )
            )
        }
        launch {
            glowAnim.snapTo(1f)
        }
        if (intensity == AnimationIntensity.ANIME_OVERDRIVE || intensity == AnimationIntensity.CINEMATIC) {
            launch {
                burstAnim.snapTo(0f)
                burstAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = if (intensity == AnimationIntensity.ANIME_OVERDRIVE) 380 else 300,
                        easing = FastOutSlowInEasing
                    )
                )
            }
        }
    }

    internal suspend fun onRelease(elastic: Boolean) = coroutineScope {
        isPressed = false
        val minCompress = (1f - compressionDelta * 0.74f).coerceAtLeast(0.84f)
        if (elastic && scaleAnim.value > minCompress) {
            // Guarantee a physical tactile impulse on ultra-fast taps before elastic rebound
            scaleAnim.animateTo(
                targetValue = minCompress,
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 2500f)
            )
        }

        val releaseVelocity = if (elastic) {
            when (intensity) {
                AnimationIntensity.SUBTLE -> 0.8f
                AnimationIntensity.FLUID -> 1.7f
                AnimationIntensity.CINEMATIC -> 2.6f
                AnimationIntensity.ANIME_OVERDRIVE -> 3.6f
            }
        } else 0f

        launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                initialVelocity = releaseVelocity,
                animationSpec = spring(
                    dampingRatio = if (elastic) releaseDamping else Spring.DampingRatioNoBouncy,
                    stiffness = releaseStiffness
                )
            )
        }
        launch {
            depthAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = if (elastic) releaseDamping + 0.12f else Spring.DampingRatioNoBouncy,
                    stiffness = releaseStiffness
                )
            )
        }
        launch {
            glowAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }
}

@Composable
fun rememberSpringAnimationController(
    intensity: AnimationIntensity = AnimationIntensity.ANIME_OVERDRIVE,
    category: CalcKeyCategory = CalcKeyCategory.DIGIT,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
): SpringAnimationController {
    val controller = remember(intensity, category, interactionSource) {
        SpringAnimationController(
            interactionSource = interactionSource,
            intensity = intensity,
            category = category
        )
    }

    LaunchedEffect(controller) {
        controller.interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    launch { controller.onPressDown() }
                }
                is PressInteraction.Release -> {
                    launch { controller.onRelease(elastic = true) }
                }
                is PressInteraction.Cancel -> {
                    launch { controller.onRelease(elastic = false) }
                }
            }
        }
    }

    return controller
}

val LocalAnimationIntensity = compositionLocalOf { AnimationIntensity.ANIME_OVERDRIVE }

/**
 * Drop-in spring-physics clickable modifier for chips, icon buttons, action cards,
 * mode selectors, and overlay buttons across the entire app.
 */
fun Modifier.springBounceClickable(
    enabled: Boolean = true,
    intensity: AnimationIntensity? = null,
    category: CalcKeyCategory = CalcKeyCategory.FUNCTION,
    role: Role? = null,
    onClick: () -> Unit
): Modifier = composed {
    val resolvedIntensity = intensity ?: LocalAnimationIntensity.current
    val controller = rememberSpringAnimationController(
        intensity = resolvedIntensity,
        category = category
    )
    val maxDepthPx = with(LocalDensity.current) { 2.dp.toPx() }

    this
        .graphicsLayer {
            scaleX = controller.scaleX
            scaleY = controller.scaleY
            translationY = controller.pressDepthFactor * maxDepthPx
        }
        .clickable(
            interactionSource = controller.interactionSource,
            indication = null,
            enabled = enabled,
            role = role,
            onClick = onClick
        )
}
