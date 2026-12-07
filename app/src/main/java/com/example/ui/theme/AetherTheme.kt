package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.AccentOverride
import com.example.data.AnimeAtmosphere
import com.example.data.CalcThemeId

@Immutable
data class AetherPalette(
    val isLight: Boolean,
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val ambientGlowPrimary: Color,
    val ambientGlowSecondary: Color,
    val surfaceGlass: Color,
    val surfaceElevated: Color,
    val surfaceBorder: Color,
    val keyDigitBg: Color,
    val keyDigitContent: Color,
    val keyFuncBg: Color,
    val keyFuncContent: Color,
    val keyOperatorBg: Color,
    val keyOperatorContent: Color,
    val equalsStart: Color,
    val equalsEnd: Color,
    val equalsContent: Color,
    val accent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val expressionOperator: Color,
    val posterShadow: Color,
    val posterOutline: Color,
    val toastBg: Color,
    val toastContent: Color,
    val errorColor: Color
)

fun resolveRawPalette(themeId: CalcThemeId, accentOverride: AccentOverride): AetherPalette {
    val base = resolveBaseThemePalette(themeId)
    val overrideHex = accentOverride.hex ?: return base
    val customAccent = Color(overrideHex)
    val brightAccents = setOf(
        0xFFFFB300, 0xFF00E5A0, 0xFF38BDF8, 0xFF00E5FF, 0xFF39FF14, 0xFFFFAE70, 0xFFFF7EB6
    )
    val equalsText = if (overrideHex in brightAccents) Color(0xFF080A10) else Color(0xFFFFFFFF)
    return base.copy(
        accent = customAccent,
        ambientGlowPrimary = customAccent,
        keyOperatorContent = customAccent,
        expressionOperator = customAccent,
        equalsStart = customAccent,
        equalsEnd = customAccent.copy(
            red = (customAccent.red * 0.78f).coerceIn(0f, 1f),
            green = (customAccent.green * 0.78f).coerceIn(0f, 1f),
            blue = (customAccent.blue * 0.85f).coerceIn(0f, 1f)
        ),
        equalsContent = equalsText
    )
}

val LocalAetherPalette = staticCompositionLocalOf {
    resolveRawPalette(CalcThemeId.SHADOW_MONARCH, AccentOverride.THEME_DEFAULT)
}

val LocalAnimeAtmosphere = staticCompositionLocalOf {
    AnimeAtmosphere.SHADOW_MONARCH
}

val LocalCalcThemeId = staticCompositionLocalOf {
    CalcThemeId.SHADOW_MONARCH
}

@Composable
fun AetherTheme(
    themeId: CalcThemeId,
    accentOverride: AccentOverride,
    content: @Composable () -> Unit
) {
    val target = resolveRawPalette(themeId, accentOverride)
    val animSpec = spring<Color>(stiffness = Spring.StiffnessLow)

    val backgroundTop by animateColorAsState(target.backgroundTop, animSpec, label = "bgTop")
    val backgroundBottom by animateColorAsState(target.backgroundBottom, animSpec, label = "bgBot")
    val ambientGlowPrimary by animateColorAsState(target.ambientGlowPrimary, animSpec, label = "glow1")
    val ambientGlowSecondary by animateColorAsState(target.ambientGlowSecondary, animSpec, label = "glow2")
    val surfaceGlass by animateColorAsState(target.surfaceGlass, animSpec, label = "glass")
    val surfaceElevated by animateColorAsState(target.surfaceElevated, animSpec, label = "elev")
    val surfaceBorder by animateColorAsState(target.surfaceBorder, animSpec, label = "border")
    val keyDigitBg by animateColorAsState(target.keyDigitBg, animSpec, label = "digitBg")
    val keyDigitContent by animateColorAsState(target.keyDigitContent, animSpec, label = "digitFg")
    val keyFuncBg by animateColorAsState(target.keyFuncBg, animSpec, label = "funcBg")
    val keyFuncContent by animateColorAsState(target.keyFuncContent, animSpec, label = "funcFg")
    val keyOperatorBg by animateColorAsState(target.keyOperatorBg, animSpec, label = "opBg")
    val keyOperatorContent by animateColorAsState(target.keyOperatorContent, animSpec, label = "opFg")
    val equalsStart by animateColorAsState(target.equalsStart, animSpec, label = "eqStart")
    val equalsEnd by animateColorAsState(target.equalsEnd, animSpec, label = "eqEnd")
    val equalsContent by animateColorAsState(target.equalsContent, animSpec, label = "eqFg")
    val accent by animateColorAsState(target.accent, animSpec, label = "accent")
    val textPrimary by animateColorAsState(target.textPrimary, animSpec, label = "txtPri")
    val textSecondary by animateColorAsState(target.textSecondary, animSpec, label = "txtSec")
    val expressionOperator by animateColorAsState(target.expressionOperator, animSpec, label = "exprOp")
    val posterShadow by animateColorAsState(target.posterShadow, animSpec, label = "pShadow")
    val posterOutline by animateColorAsState(target.posterOutline, animSpec, label = "pOutline")
    val toastBg by animateColorAsState(target.toastBg, animSpec, label = "toastBg")
    val toastContent by animateColorAsState(target.toastContent, animSpec, label = "toastFg")
    val errorColor by animateColorAsState(target.errorColor, animSpec, label = "errColor")

    val animatedPalette = AetherPalette(
        isLight = target.isLight,
        backgroundTop = backgroundTop,
        backgroundBottom = backgroundBottom,
        ambientGlowPrimary = ambientGlowPrimary,
        ambientGlowSecondary = ambientGlowSecondary,
        surfaceGlass = surfaceGlass,
        surfaceElevated = surfaceElevated,
        surfaceBorder = surfaceBorder,
        keyDigitBg = keyDigitBg,
        keyDigitContent = keyDigitContent,
        keyFuncBg = keyFuncBg,
        keyFuncContent = keyFuncContent,
        keyOperatorBg = keyOperatorBg,
        keyOperatorContent = keyOperatorContent,
        equalsStart = equalsStart,
        equalsEnd = equalsEnd,
        equalsContent = equalsContent,
        accent = accent,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        expressionOperator = expressionOperator,
        posterShadow = posterShadow,
        posterOutline = posterOutline,
        toastBg = toastBg,
        toastContent = toastContent,
        errorColor = errorColor
    )

    val m3Scheme = if (target.isLight) {
        lightColorScheme(
            primary = accent,
            onPrimary = equalsContent,
            background = backgroundTop,
            onBackground = textPrimary,
            surface = surfaceGlass,
            onSurface = textPrimary,
            surfaceVariant = surfaceElevated,
            onSurfaceVariant = textSecondary,
            error = errorColor
        )
    } else {
        darkColorScheme(
            primary = accent,
            onPrimary = equalsContent,
            background = backgroundTop,
            onBackground = textPrimary,
            surface = surfaceGlass,
            onSurface = textPrimary,
            surfaceVariant = surfaceElevated,
            onSurfaceVariant = textSecondary,
            error = errorColor
        )
    }

    CompositionLocalProvider(
        LocalAetherPalette provides animatedPalette,
        LocalAnimeAtmosphere provides themeId.atmosphere,
        LocalCalcThemeId provides themeId
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = Typography,
            content = content
        )
    }
}
