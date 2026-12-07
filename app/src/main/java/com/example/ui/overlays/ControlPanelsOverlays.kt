package com.example.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HapticType
import com.example.audio.SoundEffect
import com.example.data.AccentOverride
import com.example.data.CalcThemeId
import com.example.data.CalculatorPreferences
import com.example.data.GroupingStyle
import com.example.data.HapticIntensity
import com.example.data.SoundProfile
import com.example.domain.math.NumberFormatter
import com.example.ui.animation.springBounceClickable
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAetherPalette
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.resolveRawPalette
import java.math.BigDecimal
import kotlin.math.roundToInt

/**
 * Overlay #4: Theme Customization Panel
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeCustomizationOverlay(
    visible: Boolean,
    prefs: CalculatorPreferences,
    onDismiss: () -> Unit,
    onUpdatePrefs: (SoundEffect, HapticType, (CalculatorPreferences) -> CalculatorPreferences) -> Unit
) {
    val palette = LocalAetherPalette.current
    val animeEditions = CalcThemeId.entries.filter { it.isFeaturedAnime }
    val studioThemes = CalcThemeId.entries.filterNot { it.isFeaturedAnime }

    GlassBottomSheetOverlay(
        visible = visible,
        title = "Themes & Anime FX",
        subtitle = "Switch anime atmospheres, accent glow & Sakuga motion",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = 500.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "ANIME EDITIONS · LIVE SAKUGA FX",
                color = palette.accent,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp
            )

            animeEditions.chunked(2).forEach { pair ->
                ThemeCardRow(pair, prefs, palette.accent, onUpdatePrefs)
            }

            Text(
                text = "STUDIO & ATMOSPHERE THEMES",
                color = Color(0xFF94A3B8),
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp
            )

            studioThemes.chunked(2).forEach { pair ->
                ThemeCardRow(pair, prefs, palette.accent, onUpdatePrefs)
            }

            Text(
                text = "ACCENT OVERRIDE",
                color = Color(0xFF94A3B8),
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AccentOverride.entries.forEach { accentOpt ->
                    val swatch = accentOpt.hex?.let { Color(it) } ?: resolveRawPalette(prefs.themeId, AccentOverride.THEME_DEFAULT).accent
                    val selected = prefs.accentOverride == accentOpt
                    Box(
                        modifier = Modifier
                            .testTag("accent_orb_${accentOpt.name.lowercase()}")
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(swatch)
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                shape = CircleShape
                            )
                            .springBounceClickable {
                                onUpdatePrefs(SoundEffect.THEME_SWITCH, HapticType.MEDIUM) {
                                    it.copy(accentOverride = accentOpt)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = accentOpt.displayName, tint = Color.Black, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            SettingsSwitchRow(
                label = "Ambient Anime FX & Particles",
                subtitle = "Live theme canvas, slashes, speed-lines & shockwaves",
                checked = prefs.backgroundEffectsEnabled,
                onCheckedChange = { v ->
                    onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(backgroundEffectsEnabled = v) }
                }
            )
            SettingsSwitchRow(
                label = "Sakuga Impact Flashes",
                subtitle = "Brief 2-frame manga flash on Equals ultimate",
                checked = prefs.impactFlashEnabled,
                onCheckedChange = { v ->
                    onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(impactFlashEnabled = v) }
                }
            )
            SettingsSwitchRow(
                label = "3D Poster Typography Shadow",
                subtitle = "Sculpted depth behind oversized numerals",
                checked = prefs.posterShadowEnabled,
                onCheckedChange = { v ->
                    onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(posterShadowEnabled = v) }
                }
            )
        }
    }
}

@Composable
private fun ThemeCardRow(
    pair: List<CalcThemeId>,
    prefs: CalculatorPreferences,
    activeAccent: Color,
    onUpdatePrefs: (SoundEffect, HapticType, (CalculatorPreferences) -> CalculatorPreferences) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        pair.forEach { themeId ->
            val preview = resolveRawPalette(themeId, AccentOverride.THEME_DEFAULT)
            val selected = prefs.themeId == themeId
            Column(
                modifier = Modifier
                    .testTag("theme_card_${themeId.name.lowercase()}")
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(listOf(preview.backgroundTop, preview.backgroundBottom))
                    )
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) activeAccent else preview.accent.copy(alpha = if (themeId.isFeaturedAnime) 0.42f else 0.16f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .springBounceClickable {
                        onUpdatePrefs(SoundEffect.THEME_SWITCH, HapticType.CONFIRM) {
                            it.copy(themeId = themeId)
                        }
                    }
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(preview.accent))
                        Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(preview.equalsStart))
                        Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(preview.ambientGlowSecondary))
                    }
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = preview.accent, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = themeId.displayName,
                    color = preview.textPrimary,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = themeId.tagline,
                    color = preview.textSecondary,
                    fontFamily = OutfitFamily,
                    fontSize = 10.sp,
                    lineHeight = 13.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(preview.accent.copy(alpha = 0.18f))
                        .border(0.8.dp, preview.accent.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = themeId.atmosphere.fxBadge,
                        color = preview.accent,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    )
                }
            }
        }
        if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

/**
 * Overlay #5: Sound Control Panel
 */
@Composable
fun SoundControlOverlay(
    visible: Boolean,
    prefs: CalculatorPreferences,
    onDismiss: () -> Unit,
    onPreviewProfile: (SoundProfile) -> Unit,
    onUpdatePrefs: (SoundEffect, HapticType, (CalculatorPreferences) -> CalculatorPreferences) -> Unit
) {
    val palette = LocalAetherPalette.current
    GlassBottomSheetOverlay(
        visible = visible,
        title = "Sound Engine",
        subtitle = "Synthesized low-latency tactile audio",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = 490.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsSwitchRow(
                label = "Master Sound Engine",
                subtitle = if (prefs.soundEnabled) "Active · ${(prefs.soundVolume * 100).roundToInt()}% volume" else "Muted",
                checked = prefs.soundEnabled,
                onCheckedChange = { v ->
                    onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(soundEnabled = v) }
                }
            )

            // Volume Slider
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Volume", color = Color(0xFFF1F5F9), fontFamily = OutfitFamily, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    Text("${(prefs.soundVolume * 100).roundToInt()}%", color = palette.accent, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Slider(
                    value = prefs.soundVolume,
                    onValueChange = { vol ->
                        onUpdatePrefs(SoundEffect.DIGIT_TAP, HapticType.LIGHT) { it.copy(soundVolume = vol) }
                    },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.accent,
                        activeTrackColor = palette.accent,
                        inactiveTrackColor = Color.White.copy(alpha = 0.14f)
                    ),
                    modifier = Modifier.testTag("sound_volume_slider")
                )
            }

            Text(
                text = "SOUND PROFILES",
                color = Color(0xFF94A3B8),
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp
            )

            SoundProfile.entries.forEach { profile ->
                val selected = prefs.soundProfile == profile
                Row(
                    modifier = Modifier
                        .testTag("sound_profile_${profile.name.lowercase()}")
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) palette.accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f))
                        .border(
                            1.dp,
                            if (selected) palette.accent else Color.White.copy(alpha = 0.09f),
                            RoundedCornerShape(16.dp)
                        )
                        .springBounceClickable {
                            onUpdatePrefs(SoundEffect.EQUALS, HapticType.MEDIUM) { it.copy(soundProfile = profile) }
                            onPreviewProfile(profile)
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.displayName, color = Color(0xFFF8FAFC), fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(profile.description, color = Color(0xFF94A3B8), fontFamily = OutfitFamily, fontSize = 11.sp)
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(palette.accent.copy(alpha = 0.20f))
                            .springBounceClickable { onPreviewProfile(profile) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Preview ${profile.displayName}", tint = palette.accent, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Text(
                text = "PER-INTERACTION CHANNELS",
                color = Color(0xFF94A3B8),
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp
            )
            SettingsSwitchRow("Number Keys", prefs.soundDigits, { v -> onUpdatePrefs(SoundEffect.DIGIT_TAP, HapticType.LIGHT) { it.copy(soundDigits = v) } })
            SettingsSwitchRow("Operators & Equals", prefs.soundOperators, { v -> onUpdatePrefs(SoundEffect.OPERATOR, HapticType.LIGHT) { it.copy(soundOperators = v) } })
            SettingsSwitchRow("Modals, Tabs & Themes", prefs.soundUi, { v -> onUpdatePrefs(SoundEffect.MODAL_OPEN, HapticType.LIGHT) { it.copy(soundUi = v) } })
            SettingsSwitchRow("Copy & Error Alerts", prefs.soundAlerts, { v -> onUpdatePrefs(SoundEffect.COPY_CONFIRM, HapticType.LIGHT) { it.copy(soundAlerts = v) } })
        }
    }
}

/**
 * Overlay #6: Haptic Settings Panel
 */
@Composable
fun HapticSettingsOverlay(
    visible: Boolean,
    prefs: CalculatorPreferences,
    onDismiss: () -> Unit,
    onTestHaptic: (HapticType, HapticIntensity) -> Unit,
    onUpdatePrefs: (SoundEffect, HapticType, (CalculatorPreferences) -> CalculatorPreferences) -> Unit
) {
    val palette = LocalAetherPalette.current
    GlassBottomSheetOverlay(
        visible = visible,
        title = "Haptic Tactility",
        subtitle = "Physical micro-vibrations synchronized with sound",
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SettingsSwitchRow(
                label = "Enable Haptic Engine",
                subtitle = "Differentiated Light, Medium, Confirm & Error waveforms",
                checked = prefs.hapticEnabled,
                onCheckedChange = { v ->
                    onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.MEDIUM) { it.copy(hapticEnabled = v) }
                }
            )

            Text(
                text = "INTENSITY PROFILE",
                color = Color(0xFF94A3B8),
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HapticIntensity.entries.forEach { level ->
                    val selected = prefs.hapticIntensity == level
                    Box(
                        modifier = Modifier
                            .testTag("haptic_level_${level.name.lowercase()}")
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) palette.accent else Color.White.copy(alpha = 0.07f))
                            .springBounceClickable {
                                onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.MEDIUM) { it.copy(hapticIntensity = level) }
                                onTestHaptic(HapticType.CONFIRM, level)
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = level.displayName,
                            color = if (selected) palette.equalsContent else Color(0xFFF8FAFC),
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Text(
                text = "TEST TACTILE WAVEFORMS",
                color = Color(0xFF94A3B8),
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HapticTestPad("Light", HapticType.LIGHT, prefs.hapticIntensity, onTestHaptic, Modifier.weight(1f))
                HapticTestPad("Medium", HapticType.MEDIUM, prefs.hapticIntensity, onTestHaptic, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HapticTestPad("Confirm =", HapticType.CONFIRM, prefs.hapticIntensity, onTestHaptic, Modifier.weight(1f))
                HapticTestPad("Error !", HapticType.ERROR, prefs.hapticIntensity, onTestHaptic, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun HapticTestPad(
    label: String,
    type: HapticType,
    intensity: HapticIntensity,
    onTest: (HapticType, HapticIntensity) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAetherPalette.current
    Box(
        modifier = modifier
            .testTag("test_haptic_${type.name.lowercase()}")
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, palette.accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .springBounceClickable { onTest(type, intensity) }
            .padding(vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color(0xFFF8FAFC), fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Medium, fontSize = 13.sp)
    }
}

/**
 * Overlay #7: Number Formatting Panel
 */
@Composable
fun NumberFormattingOverlay(
    visible: Boolean,
    prefs: CalculatorPreferences,
    onDismiss: () -> Unit,
    onUpdatePrefs: (SoundEffect, HapticType, (CalculatorPreferences) -> CalculatorPreferences) -> Unit
) {
    val palette = LocalAetherPalette.current
    val sampleFormatted = NumberFormatter.formatResult(
        value = BigDecimal("121146470.58392"),
        groupingStyle = prefs.groupingStyle,
        decimalPrecision = prefs.decimalPrecision,
        forceScientific = prefs.scientificNotation
    )

    GlassBottomSheetOverlay(
        visible = visible,
        title = "Number Formatting",
        subtitle = "Precision, separators & scientific notation",
        onDismiss = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Live formatted preview card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.accent.copy(alpha = 0.14f))
                    .border(1.dp, palette.accent.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("LIVE FORMAT PREVIEW", color = palette.accent, fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.2.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(sampleFormatted, color = Color(0xFFF8FAFC), fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            }

            Text("THOUSANDS SEPARATOR", color = Color(0xFF94A3B8), fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.2.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupingStyle.entries.forEach { style ->
                    val selected = prefs.groupingStyle == style
                    Column(
                        modifier = Modifier
                            .testTag("grouping_${style.name.lowercase()}")
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) palette.accent else Color.White.copy(alpha = 0.07f))
                            .springBounceClickable {
                                onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(groupingStyle = style) }
                            }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(style.displayName, color = if (selected) palette.equalsContent else Color(0xFFF8FAFC), fontFamily = SpaceGroteskFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(style.example, color = if (selected) palette.equalsContent.copy(alpha = 0.8f) else Color(0xFF94A3B8), fontFamily = JetBrainsMonoFamily, fontSize = 10.sp)
                    }
                }
            }

            // Decimal Precision Slider (-1 = Auto, 0..10)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Decimal Precision", color = Color(0xFFF1F5F9), fontFamily = OutfitFamily, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    Text(
                        text = if (prefs.decimalPrecision < 0) "Auto" else "${prefs.decimalPrecision} places",
                        color = palette.accent,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Slider(
                    value = prefs.decimalPrecision.toFloat(),
                    onValueChange = { v ->
                        val intV = v.roundToInt().coerceIn(-1, 10)
                        if (intV != prefs.decimalPrecision) {
                            onUpdatePrefs(SoundEffect.DIGIT_TAP, HapticType.LIGHT) { it.copy(decimalPrecision = intV) }
                        }
                    },
                    valueRange = -1f..10f,
                    steps = 10,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.accent,
                        activeTrackColor = palette.accent,
                        inactiveTrackColor = Color.White.copy(alpha = 0.14f)
                    ),
                    modifier = Modifier.testTag("decimal_precision_slider")
                )
            }

            SettingsSwitchRow(
                label = "Force Scientific Notation",
                subtitle = "Display all results in mantissa × 10^n format",
                checked = prefs.scientificNotation,
                onCheckedChange = { v ->
                    onUpdatePrefs(SoundEffect.TOGGLE_SWITCH, HapticType.LIGHT) { it.copy(scientificNotation = v) }
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
