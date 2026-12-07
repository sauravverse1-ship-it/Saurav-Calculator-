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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
import com.example.data.ButtonShapeStyle
import com.example.data.DisplayFontStyle
import com.example.ui.animation.rememberSpringAnimationController
import com.example.ui.theme.LocalAetherPalette
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.displayFontFamily

enum class CalcKeyCategory {
    DIGIT,
    FUNCTION,
    OPERATOR,
    EQUALS,
    SCIENTIFIC
}

/**
 * Tactile Spring-Physics Calculator Key powered by SpringAnimationController:
 * Combines physical Y-axis travel, compressive scaling, elastic overshoot release,
 * spring-decayed radial glow bloom, category-specific styling, and customizable geometry.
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
    val springCtrl = rememberSpringAnimationController(
        intensity = animationIntensity,
        category = category
    )
    val isPressed = springCtrl.isPressed
    val maxDepthPx = with(LocalDensity.current) { 3.dp.toPx() }

    val shape: Shape = when (shapeStyle) {
        ButtonShapeStyle.SQUIRCLE -> RoundedCornerShape(22.dp)
        ButtonShapeStyle.PILL -> CircleShape
        ButtonShapeStyle.ROUNDED_SOFT -> RoundedCornerShape(14.dp)
        ButtonShapeStyle.BORDERLESS_EDITORIAL -> RoundedCornerShape(20.dp)
    }

    val isEditorial = shapeStyle == ButtonShapeStyle.BORDERLESS_EDITORIAL

    val bgColor by animateColorAsState(
        targetValue = when {
            isEditorial && category != CalcKeyCategory.EQUALS -> {
                if (isPressed) palette.accent.copy(alpha = 0.18f)
                else if (isActiveHighlight) palette.accent.copy(alpha = 0.12f)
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
        category == CalcKeyCategory.EQUALS && !isEditorial -> palette.equalsStart.copy(alpha = 0.55f)
        isActiveHighlight -> palette.accent.copy(alpha = 0.85f)
        isPressed -> palette.accent.copy(alpha = 0.65f)
        else -> palette.surfaceBorder
    }

    val shadowElevation: Dp = when {
        isEditorial -> 0.dp
        category == CalcKeyCategory.EQUALS -> if (isPressed) 2.dp else 11.dp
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
        CalcKeyCategory.DIGIT -> if (displayFontStyle == DisplayFontStyle.POSTER_CONDENSED) 36.sp else 26.sp
        CalcKeyCategory.OPERATOR -> 28.sp
        CalcKeyCategory.EQUALS -> 30.sp
        CalcKeyCategory.FUNCTION -> if (label.length > 2) 20.sp else 26.sp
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
                val s = springCtrl.scale
                scaleX = s
                scaleY = s
                translationY = springCtrl.pressDepthFactor * maxDepthPx
            }
            .then(
                if (shadowElevation > 0.dp) {
                    Modifier.shadow(
                        elevation = shadowElevation,
                        shape = shape,
                        spotColor = glowColor.copy(alpha = 0.45f),
                        ambientColor = glowColor.copy(alpha = 0.25f)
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
                val flash = springCtrl.glowAlpha
                if (flash > 0.01f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glowColor.copy(alpha = 0.36f * flash),
                                Color.Transparent
                            ),
                            radius = (size.maxDimension * 0.74f).coerceAtLeast(1f)
                        ),
                        radius = (size.maxDimension * 0.74f).coerceAtLeast(1f)
                    )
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
