package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnimationIntensity
import com.example.data.AnimeAtmosphere
import com.example.data.ButtonShapeStyle
import com.example.data.DisplayFontStyle
import com.example.ui.animation.rememberSpringAnimationController
import com.example.ui.theme.LocalAetherPalette
import com.example.ui.theme.LocalAnimeAtmosphere
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.displayFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class CalcKeyCategory {
    DIGIT,
    FUNCTION,
    OPERATOR,
    EQUALS,
    SCIENTIFIC
}

/**
 * Tactile Spring-Physics & Anime Sakuga Calculator Key:
 * Combines physical Y-axis travel, Sakuga squash-and-stretch scaling, elastic overshoot release,
 * expanding per-tap impact ring + theme micro-particles, and anime HUD keycap accents.
 */
@Composable
fun TactileCalcKey(
    label: String,
    category: CalcKeyCategory,
    shapeStyle: ButtonShapeStyle,
    animationIntensity: AnimationIntensity,
    displayFontStyle: DisplayFontStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentDescription: String? = null,
    isActiveHighlight: Boolean = false,
    fontSize: TextUnit? = null,
    testTagId: String = "key_$label"
) {
    val palette = LocalAetherPalette.current
    val atmosphere = LocalAnimeAtmosphere.current
    val springCtrl = rememberSpringAnimationController(
        intensity = animationIntensity,
        category = category
    )
    val isPressed = springCtrl.isPressed
    val maxDepthPx = with(LocalDensity.current) { 3.dp.toPx() }

    val isEditorial = shapeStyle == ButtonShapeStyle.BORDERLESS_EDITORIAL

    val shape: Shape = when {
        isEditorial && category == CalcKeyCategory.EQUALS -> CircleShape
        shapeStyle == ButtonShapeStyle.SQUIRCLE -> RoundedCornerShape(22.dp)
        shapeStyle == ButtonShapeStyle.PILL -> CircleShape
        shapeStyle == ButtonShapeStyle.ROUNDED_SOFT -> RoundedCornerShape(14.dp)
        else -> RoundedCornerShape(22.dp)
    }

    val bgColor by animateColorAsState(
        targetValue = when {
            isEditorial && category != CalcKeyCategory.EQUALS -> {
                if (isPressed) palette.accent.copy(alpha = 0.14f)
                else if (isActiveHighlight) palette.accent.copy(alpha = 0.10f)
                else Color.Transparent
            }
            category == CalcKeyCategory.DIGIT -> if (isPressed) palette.keyDigitBg.copy(alpha = 0.72f) else palette.keyDigitBg
            category == CalcKeyCategory.FUNCTION -> if (isPressed) palette.keyFuncBg.copy(alpha = 0.75f) else palette.keyFuncBg
            category == CalcKeyCategory.OPERATOR -> {
                if (isActiveHighlight) palette.accent.copy(alpha = 0.24f)
                else if (isPressed) palette.keyOperatorBg.copy(alpha = 0.8f)
                else palette.keyOperatorBg
            }
            category == CalcKeyCategory.SCIENTIFIC -> {
                if (isActiveHighlight) palette.accent.copy(alpha = 0.26f)
                else palette.surfaceGlass.copy(alpha = if (palette.isLight) 0.55f else 0.85f)
            }
            else -> palette.equalsStart
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "keyBg"
    )

    val contentColor by animateColorAsState(
        targetValue = when (category) {
            CalcKeyCategory.DIGIT -> palette.keyDigitContent
            CalcKeyCategory.FUNCTION -> palette.keyFuncContent
            CalcKeyCategory.OPERATOR -> if (isActiveHighlight) palette.accent else palette.keyOperatorContent
            CalcKeyCategory.EQUALS -> if (isEditorial && palette.isLight) palette.keyOperatorContent else palette.equalsContent
            CalcKeyCategory.SCIENTIFIC -> if (isActiveHighlight) palette.accent else palette.textPrimary
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "keyFg"
    )

    val borderColor = when {
        isEditorial && !isActiveHighlight && !isPressed -> Color.Transparent
        category == CalcKeyCategory.EQUALS && !isEditorial -> palette.equalsStart.copy(alpha = 0.65f)
        isActiveHighlight -> palette.accent.copy(alpha = 0.88f)
        isPressed -> palette.accent.copy(alpha = 0.75f)
        else -> palette.surfaceBorder
    }

    val shadowElevation: Dp = when {
        category == CalcKeyCategory.EQUALS -> if (isPressed) 2.dp else if (isEditorial) 8.dp else 12.dp
        isEditorial -> 0.dp
        else -> if (isPressed) 0.dp else 2.dp
    }

    val keyFontFamily = when (category) {
        CalcKeyCategory.DIGIT -> displayFontFamily(displayFontStyle)
        CalcKeyCategory.SCIENTIFIC -> SpaceGroteskFamily
        else -> if (displayFontStyle == DisplayFontStyle.POSTER_CONDENSED) {
            displayFontFamily(displayFontStyle)
        } else {
            SpaceGroteskFamily
        }
    }

    val resolvedFontSize = fontSize ?: when (category) {
        CalcKeyCategory.DIGIT -> when {
            displayFontStyle == DisplayFontStyle.POSTER_CONDENSED -> if (isEditorial) 40.sp else 36.sp
            isEditorial -> 28.sp
            else -> 26.sp
        }
        CalcKeyCategory.OPERATOR -> if (isEditorial) 30.sp else 28.sp
        CalcKeyCategory.EQUALS -> 30.sp
        CalcKeyCategory.FUNCTION -> if (label.length > 2) 20.sp else 25.sp
        CalcKeyCategory.SCIENTIFIC -> 15.sp
    }

    val glowColor = when (category) {
        CalcKeyCategory.EQUALS -> palette.equalsStart
        CalcKeyCategory.OPERATOR -> palette.keyOperatorContent
        else -> palette.accent
    }

    val equalsBackgroundModifier = if (category == CalcKeyCategory.EQUALS && !(isEditorial && palette.isLight)) {
        Modifier.background(
            brush = Brush.linearGradient(listOf(palette.equalsStart, palette.equalsEnd)),
            shape = shape
        )
    } else {
        Modifier.background(color = bgColor, shape = shape)
    }

    Box(
        modifier = modifier
            .testTag(testTagId)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = springCtrl.scaleX
                scaleY = springCtrl.scaleY
                translationY = springCtrl.pressDepthFactor * maxDepthPx
            }
            .then(
                if (shadowElevation > 0.dp) {
                    Modifier.shadow(
                        elevation = shadowElevation,
                        shape = shape,
                        spotColor = glowColor.copy(alpha = 0.50f),
                        ambientColor = glowColor.copy(alpha = 0.28f)
                    )
                } else Modifier
            )
            .clip(shape)
            .then(equalsBackgroundModifier)
            .border(
                width = if (isActiveHighlight || isPressed) 1.5.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .drawBehind {
                // Theme-signature HUD keycap accents
                if (!isEditorial) {
                    when (atmosphere) {
                        AnimeAtmosphere.SHADOW_MONARCH, AnimeAtmosphere.CYBER_MECHA -> {
                            if (category == CalcKeyCategory.OPERATOR || category == CalcKeyCategory.EQUALS) {
                                val tick = 6.dp.toPx()
                                val inset = 5.dp.toPx()
                                val tickColor = (if (category == CalcKeyCategory.EQUALS) Color.White else palette.accent)
                                    .copy(alpha = 0.52f)
                                // Top-left & bottom-right RPG system corner ticks
                                drawLine(tickColor, Offset(inset, inset), Offset(inset + tick, inset), 1.3.dp.toPx(), StrokeCap.Round)
                                drawLine(tickColor, Offset(inset, inset), Offset(inset, inset + tick), 1.3.dp.toPx(), StrokeCap.Round)
                                drawLine(
                                    tickColor,
                                    Offset(size.width - inset, size.height - inset),
                                    Offset(size.width - inset - tick, size.height - inset),
                                    1.3.dp.toPx(),
                                    StrokeCap.Round
                                )
                                drawLine(
                                    tickColor,
                                    Offset(size.width - inset, size.height - inset),
                                    Offset(size.width - inset, size.height - inset - tick),
                                    1.3.dp.toPx(),
                                    StrokeCap.Round
                                )
                            }
                        }
                        AnimeAtmosphere.CRIMSON_RIPCORD -> {
                            if (category == CalcKeyCategory.OPERATOR || category == CalcKeyCategory.EQUALS) {
                                // Raw diagonal hazard accent slash in corner
                                val accentColor = palette.ambientGlowSecondary.copy(alpha = 0.45f)
                                drawLine(
                                    color = accentColor,
                                    start = Offset(size.width - 14.dp.toPx(), 4.dp.toPx()),
                                    end = Offset(size.width - 4.dp.toPx(), 14.dp.toPx()),
                                    strokeWidth = 2.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                        else -> Unit
                    }
                }

                // Spring-decayed radial press bloom
                val flash = springCtrl.glowAlpha
                if (flash > 0.01f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glowColor.copy(alpha = 0.40f * flash),
                                Color.Transparent
                            ),
                            radius = (size.maxDimension * 0.78f).coerceAtLeast(1f)
                        ),
                        radius = (size.maxDimension * 0.78f).coerceAtLeast(1f)
                    )
                }

                // Anime Sakuga expanding impact ring + 6 theme-tinted radial micro-particles
                val burst = springCtrl.burstProgress
                if (burst < 0.99f && (animationIntensity == AnimationIntensity.ANIME_OVERDRIVE || animationIntensity == AnimationIntensity.CINEMATIC)) {
                    val fade = (1f - burst).coerceIn(0f, 1f)
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    val maxR = size.minDimension * 0.56f
                    val ringR = (maxR * (0.28f + burst * 0.85f)).coerceAtLeast(1f)

                    drawCircle(
                        color = glowColor.copy(alpha = 0.55f * fade),
                        radius = ringR,
                        center = Offset(cx, cy),
                        style = Stroke(width = (2.4f * fade + 0.6f) * density)
                    )

                    val particleCount = if (animationIntensity == AnimationIntensity.ANIME_OVERDRIVE) 6 else 4
                    for (i in 0 until particleCount) {
                        val angle = (i.toFloat() / particleCount) * (2f * PI.toFloat()) + 0.4f
                        val dist = maxR * (0.25f + burst * 0.75f)
                        val px = cx + cos(angle) * dist
                        val py = cy + sin(angle) * dist
                        val pColor = if (i % 2 == 0) glowColor else palette.ambientGlowSecondary
                        val pSize = (2.6f * fade + 0.8f) * density

                        when (atmosphere) {
                            AnimeAtmosphere.ZERO_RETURN -> {
                                val diamond = Path().apply {
                                    moveTo(px, py - pSize * 1.4f)
                                    lineTo(px + pSize * 0.8f, py)
                                    lineTo(px, py + pSize * 1.4f)
                                    lineTo(px - pSize * 0.8f, py)
                                    close()
                                }
                                drawPath(diamond, color = pColor.copy(alpha = 0.82f * fade))
                            }
                            AnimeAtmosphere.CRIMSON_RIPCORD -> {
                                val tail = (6f * fade + 2f) * density
                                drawLine(
                                    color = pColor.copy(alpha = 0.85f * fade),
                                    start = Offset(px, py),
                                    end = Offset(px - cos(angle) * tail, py - sin(angle) * tail),
                                    strokeWidth = 1.8f * density,
                                    cap = StrokeCap.Round
                                )
                            }
                            else -> {
                                drawCircle(
                                    color = pColor.copy(alpha = 0.80f * fade),
                                    radius = pSize,
                                    center = Offset(px, py)
                                )
                            }
                        }
                    }
                }
            }
            .clickable(
                interactionSource = springCtrl.interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription ?: label,
                    tint = contentColor,
                    modifier = Modifier.size(26.dp)
                )
            } else {
                Text(
                    text = label,
                    color = contentColor,
                    fontFamily = keyFontFamily,
                    fontSize = resolvedFontSize,
                    fontWeight = if (category == CalcKeyCategory.OPERATOR || category == CalcKeyCategory.EQUALS) {
                        FontWeight.Bold
                    } else {
                        FontWeight.SemiBold
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}
