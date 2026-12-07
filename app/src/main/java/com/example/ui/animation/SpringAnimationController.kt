package com.example.ui.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
 * Advanced Spring Physics Animation Controller for all button and interactive touch surfaces.
 *
 * Manages coupled Animatables for:
 * - scale (compressive travel + elastic overshoot release)
 * - pressDepthPx (physical Y-axis keycap travel)
 * - glowAlpha (radial press bloom decaying with spring physics)
 *
 * Ensures even ultra-fast taps reach tactile compression before launching an
 * elastic spring release with category-tuned damping and stiffness.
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
    var isPressed by mutableStateOf(false)
        internal set

    val scale: Float get() = scaleAnim.value
    val pressDepthFactor: Float get() = depthAnim.value
    val glowAlpha: Float get() = glowAnim.value

    private val compressionDelta: Float
        get() = intensity.scaleDelta * when (category) {
            CalcKeyCategory.EQUALS -> 1.22f
            CalcKeyCategory.OPERATOR -> 1.10f
            CalcKeyCategory.SCIENTIFIC -> 0.92f
            CalcKeyCategory.FUNCTION -> 1.02f
            CalcKeyCategory.DIGIT -> 1.00f
        }

    private val releaseDamping: Float
        get() = when (intensity) {
            AnimationIntensity.SUBTLE -> 0.62f
            AnimationIntensity.FLUID -> 0.44f
            AnimationIntensity.CINEMATIC -> 0.34f
        }

    private val releaseStiffness: Float
        get() = when (intensity) {
            AnimationIntensity.SUBTLE -> 620f
            AnimationIntensity.FLUID -> 460f
            AnimationIntensity.CINEMATIC -> 380f
        }

    internal suspend fun onPressDown() = coroutineScope {
        isPressed = true
        val targetScale = (1f - compressionDelta).coerceAtLeast(0.84f)
        launch {
            scaleAnim.animateTo(
                targetValue = targetScale,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = intensity.stiffness * 1.45f
                )
            )
        }
        launch {
            depthAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.80f,
                    stiffness = intensity.stiffness * 1.45f
                )
            )
        }
        launch {
            glowAnim.snapTo(1f)
        }
    }

    internal suspend fun onRelease(elastic: Boolean) = coroutineScope {
        isPressed = false
        val minCompress = (1f - compressionDelta * 0.72f).coerceAtLeast(0.86f)
        if (elastic && scaleAnim.value > minCompress) {
            // Guarantee a physical tactile impulse on ultra-fast taps before elastic rebound
            scaleAnim.animateTo(
                targetValue = minCompress,
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 2400f)
            )
        }

        val releaseVelocity = if (elastic) {
            when (intensity) {
                AnimationIntensity.SUBTLE -> 0.8f
                AnimationIntensity.FLUID -> 1.7f
                AnimationIntensity.CINEMATIC -> 2.6f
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
    intensity: AnimationIntensity = AnimationIntensity.CINEMATIC,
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

val LocalAnimationIntensity = compositionLocalOf { AnimationIntensity.FLUID }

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
            val s = controller.scale
            scaleX = s
            scaleY = s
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
