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
    val base = when (themeId) {
        CalcThemeId.OBSIDIAN_PULSE -> AetherPalette(
            isLight = false,
            backgroundTop = Color(0xFF05060A),
            backgroundBottom = Color(0xFF0C101A),
            ambientGlowPrimary = Color(0xFF38BDF8),
            ambientGlowSecondary = Color(0xFFFFB300),
            surfaceGlass = Color(0xCC121622),
            surfaceElevated = Color(0xF0181D2C),
            surfaceBorder = Color(0x28FFFFFF),
            keyDigitBg = Color(0xFF141824),
            keyDigitContent = Color(0xFFF8FAFC),
            keyFuncBg = Color(0xFF1D2436),
            keyFuncContent = Color(0xFF94A3B8),
            keyOperatorBg = Color(0xFF1B2336),
            keyOperatorContent = Color(0xFF38BDF8),
            equalsStart = Color(0xFFFFB300),
            equalsEnd = Color(0xFFFF6D00),
            equalsContent = Color(0xFF07090F),
            accent = Color(0xFF38BDF8),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFF8E9BB0),
            expressionOperator = Color(0xFFFFB300),
            posterShadow = Color(0xFF000000),
            posterOutline = Color(0x5538BDF8),
            toastBg = Color(0xEE181E2E),
            toastContent = Color(0xFFFFD54F),
            errorColor = Color(0xFFFF5252)
        )

        CalcThemeId.SOLAR_POSTER -> AetherPalette(
            isLight = true,
            backgroundTop = Color(0xFFFFB400),
            backgroundBottom = Color(0xFFFCA900),
            ambientGlowPrimary = Color(0xFFFFDF6B),
            ambientGlowSecondary = Color(0xFFE53935),
            surfaceGlass = Color(0xEBFFF3CC),
            surfaceElevated = Color(0xFA191612),
            surfaceBorder = Color(0x26141210),
            keyDigitBg = Color(0x14000000),
            keyDigitContent = Color(0xFF16130F),
            keyFuncBg = Color(0x1C000000),
            keyFuncContent = Color(0xFF1E1913),
            keyOperatorBg = Color(0x1C000000),
            keyOperatorContent = Color(0xFFD92B2B),
            equalsStart = Color(0xFFD92B2B),
            equalsEnd = Color(0xFFB71C1C),
            equalsContent = Color(0xFFFFF8E1),
            accent = Color(0xFFD92B2B),
            textPrimary = Color(0xFF16130F),
            textSecondary = Color(0xFF5A4309),
            expressionOperator = Color(0xFFD92B2B),
            posterShadow = Color(0x524A3200),
            posterOutline = Color(0xFFFFE599),
            toastBg = Color(0xF51A1612),
            toastContent = Color(0xFFFFC13B),
            errorColor = Color(0xFFB71C1C)
        )

        CalcThemeId.TITANIUM_FROST -> AetherPalette(
            isLight = false,
            backgroundTop = Color(0xFF0A0B0E),
            backgroundBottom = Color(0xFF15171D),
            ambientGlowPrimary = Color(0xFFFF9F0A),
            ambientGlowSecondary = Color(0xFF64748B),
            surfaceGlass = Color(0xCC1B1E26),
            surfaceElevated = Color(0xF2222630),
            surfaceBorder = Color(0x2AFFFFFF),
            keyDigitBg = Color(0xFF20232C),
            keyDigitContent = Color(0xFFF4F6FA),
            keyFuncBg = Color(0xFF2D313D),
            keyFuncContent = Color(0xFFCBD5E1),
            keyOperatorBg = Color(0xFF2E261B),
            keyOperatorContent = Color(0xFFFF9F0A),
            equalsStart = Color(0xFFFF9F0A),
            equalsEnd = Color(0xFFFF7A00),
            equalsContent = Color(0xFF110D07),
            accent = Color(0xFFFF9F0A),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFF9CA3AF),
            expressionOperator = Color(0xFFFF9F0A),
            posterShadow = Color(0xFF000000),
            posterOutline = Color(0x45FF9F0A),
            toastBg = Color(0xF0252934),
            toastContent = Color(0xFFFFB74D),
            errorColor = Color(0xFFFF453A)
        )

        CalcThemeId.EMERALD_SYNTH -> AetherPalette(
            isLight = false,
            backgroundTop = Color(0xFF040A08),
            backgroundBottom = Color(0xFF091813),
            ambientGlowPrimary = Color(0xFF00E5A0),
            ambientGlowSecondary = Color(0xFF0EA5E9),
            surfaceGlass = Color(0xCC0D1F19),
            surfaceElevated = Color(0xF0122A22),
            surfaceBorder = Color(0x2800E5A0),
            keyDigitBg = Color(0xFF0F1F1A),
            keyDigitContent = Color(0xFFECFDF5),
            keyFuncBg = Color(0xFF152E26),
            keyFuncContent = Color(0xFF86EFAC),
            keyOperatorBg = Color(0xFF123328),
            keyOperatorContent = Color(0xFF00E5A0),
            equalsStart = Color(0xFF00E5A0),
            equalsEnd = Color(0xFF00B884),
            equalsContent = Color(0xFF04140E),
            accent = Color(0xFF00E5A0),
            textPrimary = Color(0xFFECFDF5),
            textSecondary = Color(0xFF6EE7B7),
            expressionOperator = Color(0xFF00E5A0),
            posterShadow = Color(0xFF000000),
            posterOutline = Color(0x4800E5A0),
            toastBg = Color(0xF00F261E),
            toastContent = Color(0xFF5EEAD4),
            errorColor = Color(0xFFFF6B6B)
        )

        CalcThemeId.COBALT_HORIZON -> AetherPalette(
            isLight = false,
            backgroundTop = Color(0xFF050814),
            backgroundBottom = Color(0xFF0C142B),
            ambientGlowPrimary = Color(0xFF6366F1),
            ambientGlowSecondary = Color(0xFF38BDF8),
            surfaceGlass = Color(0xCC111A36),
            surfaceElevated = Color(0xF2172244),
            surfaceBorder = Color(0x30818CF8),
            keyDigitBg = Color(0xFF121C38),
            keyDigitContent = Color(0xFFEEF2FF),
            keyFuncBg = Color(0xFF1A284F),
            keyFuncContent = Color(0xFFA5B4FC),
            keyOperatorBg = Color(0xFF212858),
            keyOperatorContent = Color(0xFF818CF8),
            equalsStart = Color(0xFF7C6BFF),
            equalsEnd = Color(0xFF3B82F6),
            equalsContent = Color(0xFFFFFFFF),
            accent = Color(0xFF7C6BFF),
            textPrimary = Color(0xFFF1F5F9),
            textSecondary = Color(0xFF93C5FD),
            expressionOperator = Color(0xFF818CF8),
            posterShadow = Color(0xFF02040A),
            posterOutline = Color(0x507C6BFF),
            toastBg = Color(0xF0172347),
            toastContent = Color(0xFFC7D2FE),
            errorColor = Color(0xFFFF5C8D)
        )

        CalcThemeId.ROSE_OBSIDIAN -> AetherPalette(
            isLight = false,
            backgroundTop = Color(0xFF0C0609),
            backgroundBottom = Color(0xFF1A0D14),
            ambientGlowPrimary = Color(0xFFFF4D79),
            ambientGlowSecondary = Color(0xFFFFB347),
            surfaceGlass = Color(0xCC21121A),
            surfaceElevated = Color(0xF22B1722),
            surfaceBorder = Color(0x2EFF4D79),
            keyDigitBg = Color(0xFF201119),
            keyDigitContent = Color(0xFFFFF1F5),
            keyFuncBg = Color(0xFF2F1925),
            keyFuncContent = Color(0xFFFDA4AF),
            keyOperatorBg = Color(0xFF391727),
            keyOperatorContent = Color(0xFFFF4D79),
            equalsStart = Color(0xFFFF4D79),
            equalsEnd = Color(0xFFE11D48),
            equalsContent = Color(0xFFFFFFFF),
            accent = Color(0xFFFF4D79),
            textPrimary = Color(0xFFFFF1F5),
            textSecondary = Color(0xFFF9A8D4),
            expressionOperator = Color(0xFFFF4D79),
            posterShadow = Color(0xFF060204),
            posterOutline = Color(0x52FF4D79),
            toastBg = Color(0xF02B1622),
            toastContent = Color(0xFFFECDD3),
            errorColor = Color(0xFFFF7043)
        )
    }

    val overrideHex = accentOverride.hex ?: return base
    val customAccent = Color(overrideHex)
    val equalsText = if (overrideHex == 0xFFFFB300 || overrideHex == 0xFF00E5A0 || overrideHex == 0xFF38BDF8) {
        Color(0xFF090C12)
    } else {
        Color(0xFFFFFFFF)
    }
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
    resolveRawPalette(CalcThemeId.OBSIDIAN_PULSE, AccentOverride.THEME_DEFAULT)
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

    CompositionLocalProvider(LocalAetherPalette provides animatedPalette) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = Typography,
            content = content
        )
    }
}
