package com.example.ui.overlays

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HapticType
import com.example.audio.SoundEffect
import com.example.data.AccentOverride
import com.example.data.AnimationIntensity
import com.example.data.ButtonShapeStyle
import com.example.data.CalcThemeId
import com.example.data.CalculatorPreferences
import com.example.data.DisplayFontStyle
import com.example.data.GroupingStyle
import com.example.data.HapticIntensity
import com.example.data.SoundProfile
import com.example.domain.math.NumberFormatter
import com.example.ui.animation.springBounceClickable
import com.example.ui.components.CalcKeyCategory
import com.example.ui.components.TactileCalcKey
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAetherPalette
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.displayFontFamily
import com.example.ui.theme.resolveRawPalette
import java.math.BigDecimal
import kotlin.math.roundToInt

/**
 * Overlay #13: Full-Screen Interactive Customization Studio
 * Features a live interactive mini calculator stage at the top that updates
 * in real time as the user customizes Theme, Accent, Button Shape, Typography,
 * Animation Intensity, Ambient FX, Sound Profile, Haptics, and Formatting.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizationStudioOverlay(
    visible: Boolean,
    prefs: CalculatorPreferences,
    onDismiss: () -> Unit,
    onPreviewSound: (SoundProfile) -> Unit,
    onTestHaptic: (HapticType, HapticIntensity) -> Unit,
    onUpdatePrefs: (SoundEffect, HapticType, (CalculatorPreferences) -> CalculatorPreferences) -> Unit
) {
    val palette = LocalAetherPalette.current
    if (visible) {
        BackHandler(onBack = onDismiss)
    }

    var previewNumber by remember { mutableStateOf(BigDecimal("121146470")) }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)) { it / 3 },
        exit = fadeOut() + slideOutVertically { it / 3 }
    ) {
        Box(
            modifier = Modifier
                .testTag("customization_studio_screen")
                .fillMaxSize()
                .background(Color(0xFA090C14)),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .testTag("studio_back_btn")
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.09f))
                            .springBounceClickable(intensity = prefs.animationIntensity, onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color(0xFFF8FAFC), modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Customization Studio", color = Color(0xFFF8FAFC), fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Tap preview keys to feel live changes", color = Color(0xFF94A3B8), fontFamily = OutfitFamily, fontSize = 12.sp)
                    }
                }

                // LIVE INTERACTIVE MINI CALCULATOR PREVIEW
                val formattedPreview = NumberFormatter.formatResult(
                    value = previewNumber,
                    groupingStyle = prefs.groupingStyle,
                    decimalPrecision = prefs.decimalPrecision,
                    forceScientific = prefs.scientificNotation
                )
                val fontFam = displayFontFamily(prefs.displayFont)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .shadow(16.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.verticalGradient(listOf(palette.backgroundTop, palette.backgroundBottom)))
                        .border(1.dp, palette.accent.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "12,626 × 9,595 =",
                        color = palette.textSecondary,
                        fontFamily = fontFam,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp,
                        letterSpacing = 1.1.sp
                    )
                    val previewFontSize = if (prefs.displayFont == DisplayFontStyle.POSTER_CONDENSED) 54.sp else 42.sp
                    Box(contentAlignment = Alignment.Center) {
                        if (prefs.posterShadowEnabled) {
                            Text(
                                text = formattedPreview,
                                color = palette.posterShadow.copy(alpha = if (palette.isLight) 0.35f else 0.72f),
                                fontFamily = fontFam,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = previewFontSize,
                                letterSpacing = 1.6.sp,
                                maxLines = 1,
                                modifier = Modifier.offset(x = 2.dp, y = 3.dp)
                            )
                        }
                        Text(
                            text = formattedPreview,
                            color = palette.textPrimary,
                            fontFamily = fontFam,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = previewFontSize,
                            letterSpacing = 1.6.sp,
                            maxLines = 1,
                            style = TextStyle(drawStyle = Stroke(width = 2.2f, join = StrokeJoin.Round))
                        )
                        Text(
                            text = formattedPreview,
                            color = palette.textPrimary,
                            fontFamily = fontFam,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = previewFontSize,
                            letterSpacing = 1.6.sp,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    // Interactive live preview keys (tapping triggers sound + haptics + spring physics!)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TactileCalcKey(
                            label = "7",
                            category = CalcKeyCategory.DIGIT,
                            shapeStyle = prefs.buttonShape,
                            animationIntensity = prefs.animationIntensity,
                            displayFontStyle = prefs.displayFont,
                            fontSize = 22.sp,
                            onClick = {
                                onTestHaptic(HapticType.LIGHT, prefs.hapticIntensity)
                                previewNumber = BigDecimal("777420")
                            },
                            modifier = Modifier.weight(1f)
                        )
                        TactileCalcKey(
                            label = "×",
                            category = CalcKeyCategory.OPERATOR,
                            shapeStyle = prefs.buttonShape,
                            animationIntensity = prefs.animationIntensity,
                            displayFontStyle = prefs.displayFont,
                            fontSize = 22.sp,
                            onClick = {
                                onTestHaptic(HapticType.MEDIUM, prefs.hapticIntensity)
                                previewNumber = BigDecimal("9595")
                            },
                            modifier = Modifier.weight(1f)
                        )
                        TactileCalcKey(
                            label = "=",
                            category = CalcKeyCategory.EQUALS,
                            shapeStyle = prefs.buttonShape,
                            animationIntensity = prefs.animationIntensity,
                            displayFontStyle = prefs.displayFont,
                            fontSize = 24.sp,
                            onClick = {
                                onPreviewSound(prefs.soundProfile)
                                onTestHaptic(HapticType.CONFIRM, prefs.hapticIntensity)
                                previewNumber = BigDecimal("121146470")
                            },
                            modifier = Modifier.weight(1.2f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable Customization Controls
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // 1. Anime Editions & Visual Themes
                    val animeThemes = CalcThemeId.entries.filter { it.isFeaturedAnime }
                    val studioThemes = CalcThemeId.entries.filterNot { it.isFeaturedAnime }

                    StudioSection("ANIME EDITIONS · LIVE SAKUGA FX") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            animeThemes.chunked(2).forEach { pair ->
                                StudioThemePairRow(pair, prefs, palette.accent, onUpdatePrefs)
                            }
                        }
                    }

                    StudioSection("STUDIO & ATMOSPHERE THEMES") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            studioThemes.chunked(2).forEach { pair ->
                                StudioThemePairRow(pair, prefs, palette.accent, onUpdatePrefs)
                            }
                        }
                    }

                    // 2. Accent Override (FlowRow for all 14 accents)
                    StudioSection("ACCENT COLOR") {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AccentOverride.entries.forEach { acc ->
                                val color = acc.hex?.let { Color(it) } ?: resolveRawPalette(prefs.themeId, AccentOverride.THEME_DEFAULT).accent
                                val selected = prefs.accentOverride == acc
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.25f), CircleShape)
                                        .springBounceClickable(intensity = prefs.animationIntensity) {
                                            onUpdatePrefs(SoundEffect.THEME_SWITCH, HapticType.MEDIUM) { it.copy(accentOverride = acc) }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    // 3. Button Geometry
                    StudioSection("BUTTON GEOMETRY") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            ButtonShapeStyle.entries.forEach { style ->
                                StudioPillChoice(
                                    label = style.displayName,
                                    selected = prefs.buttonShape == style,
                                    modifier = Modifier.weight(1f).testTag("studio_shape_${style.name.lowercase()}")
                                ) {
                                    onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(buttonShape = style) }
                                }
                            }
                        }
                    }

                    // 4. Display Typography
                    StudioSection("DISPLAY TYPOGRAPHY") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DisplayFontStyle.entries.chunked(2).forEach { pair ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pair.forEach { font ->
                                        StudioPillChoice(
                                            label = font.displayName,
                                            selected = prefs.displayFont == font,
                                            modifier = Modifier.weight(1f).testTag("studio_font_${font.name.lowercase()}")
                                        ) {
                                            onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(displayFont = font) }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 5. Animation Physics Intensity
                    StudioSection("MOTION & SAKUGA PHYSICS") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            AnimationIntensity.entries.forEach { intensity ->
                                StudioPillChoice(
                                    label = intensity.displayName,
                                    selected = prefs.animationIntensity == intensity,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.MEDIUM) { it.copy(animationIntensity = intensity) }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsSwitchRow("Ambient Anime FX & Particles", prefs.backgroundEffectsEnabled, { v ->
                            onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(backgroundEffectsEnabled = v) }
                        })
                        Spacer(modifier = Modifier.height(6.dp))
                        SettingsSwitchRow("Sakuga Impact Flashes", prefs.impactFlashEnabled, { v ->
                            onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(impactFlashEnabled = v) }
                        })
                        Spacer(modifier = Modifier.height(6.dp))
                        SettingsSwitchRow("3D Poster Depth Shadow", prefs.posterShadowEnabled, { v ->
                            onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(posterShadowEnabled = v) }
                        })
                    }

                    // 6. Sound Profile & Volume (FlowRow for 5 profiles)
                    StudioSection("SOUND DESIGN") {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            SoundProfile.entries.forEach { profile ->
                                StudioPillChoice(
                                    label = profile.displayName,
                                    selected = prefs.soundProfile == profile,
                                    modifier = Modifier.widthIn(min = 96.dp)
                                ) {
                                    onUpdatePrefs(SoundEffect.EQUALS, HapticType.MEDIUM) { it.copy(soundProfile = profile, soundEnabled = true) }
                                    onPreviewSound(profile)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Vol", color = Color(0xFF94A3B8), fontFamily = JetBrainsMonoFamily, fontSize = 12.sp)
                            Slider(
                                value = prefs.soundVolume,
                                onValueChange = { v -> onUpdatePrefs(SoundEffect.DIGIT_TAP, HapticType.LIGHT) { it.copy(soundVolume = v) } },
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent.copy(alpha = 0.2f))
                                    .springBounceClickable(intensity = prefs.animationIntensity) { onPreviewSound(prefs.soundProfile) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Test Sound", tint = palette.accent, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // 7. Haptics & Formatting
                    StudioSection("HAPTICS & FORMATTING") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HapticIntensity.entries.forEach { h ->
                                StudioPillChoice(
                                    label = h.displayName,
                                    selected = prefs.hapticIntensity == h,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.CONFIRM) { it.copy(hapticIntensity = h, hapticEnabled = true) }
                                    onTestHaptic(HapticType.CONFIRM, h)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GroupingStyle.entries.forEach { g ->
                                StudioPillChoice(
                                    label = g.displayName,
                                    selected = prefs.groupingStyle == g,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(groupingStyle = g) }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun StudioSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            color = Color(0xFF94A3B8),
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.3.sp
        )
        content()
    }
}

@Composable
private fun StudioThemePairRow(
    pair: List<CalcThemeId>,
    prefs: CalculatorPreferences,
    activeAccent: Color,
    onUpdatePrefs: (SoundEffect, HapticType, (CalculatorPreferences) -> CalculatorPreferences) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        pair.forEach { id ->
            val p = resolveRawPalette(id, AccentOverride.THEME_DEFAULT)
            val selected = prefs.themeId == id
            Row(
                modifier = Modifier
                    .testTag("studio_theme_${id.name.lowercase()}")
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(p.backgroundTop, p.backgroundBottom)))
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) activeAccent else p.accent.copy(alpha = if (id.isFeaturedAnime) 0.45f else 0.16f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .springBounceClickable(intensity = prefs.animationIntensity) {
                        onUpdatePrefs(SoundEffect.THEME_SWITCH, HapticType.CONFIRM) { it.copy(themeId = id) }
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(id.displayName, color = p.textPrimary, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                    Text(id.atmosphere.fxBadge, color = p.accent, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.SemiBold, fontSize = 9.sp, maxLines = 1)
                }
                Box(modifier = Modifier.size(13.dp).clip(CircleShape).background(p.accent))
            }
        }
        if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun StudioPillChoice(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalAetherPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(if (selected) palette.accent else Color.White.copy(alpha = 0.07f))
            .border(1.dp, if (selected) palette.accent else Color.White.copy(alpha = 0.11f), RoundedCornerShape(13.dp))
            .springBounceClickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) palette.equalsContent else Color(0xFFE2E8F0),
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            maxLines = 1
        )
    }
}
