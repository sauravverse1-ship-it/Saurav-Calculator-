package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.AccentOverride
import com.example.data.AnimationIntensity
import com.example.data.ButtonShapeStyle
import com.example.data.CalcThemeId
import com.example.data.CalculatorPreferences
import com.example.data.DisplayFontStyle
import com.example.data.GroupingStyle
import com.example.data.HapticIntensity
import com.example.data.SoundProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.aetherDataStore: DataStore<Preferences> by preferencesDataStore(name = "aether_calc_prefs")

data class MemorySlot(
    val id: String,
    val label: String,
    val value: String
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val ACCENT_OVERRIDE = stringPreferencesKey("accent_override")
        val BUTTON_SHAPE = stringPreferencesKey("button_shape_v2")
        val DISPLAY_FONT = stringPreferencesKey("display_font")
        val ANIMATION_INTENSITY = stringPreferencesKey("animation_intensity")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val SOUND_PROFILE = stringPreferencesKey("sound_profile")
        val SOUND_DIGITS = booleanPreferencesKey("sound_digits")
        val SOUND_OPERATORS = booleanPreferencesKey("sound_operators")
        val SOUND_UI = booleanPreferencesKey("sound_ui")
        val SOUND_ALERTS = booleanPreferencesKey("sound_alerts")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val HAPTIC_INTENSITY = stringPreferencesKey("haptic_intensity")
        val GROUPING_STYLE = stringPreferencesKey("grouping_style")
        val DECIMAL_PRECISION = intPreferencesKey("decimal_precision")
        val SCIENTIFIC_NOTATION = booleanPreferencesKey("scientific_notation")
        val BACKGROUND_EFFECTS = booleanPreferencesKey("background_effects")
        val IMPACT_FLASH = booleanPreferencesKey("impact_flash")
        val POSTER_SHADOW = booleanPreferencesKey("poster_shadow")
        val USE_RADIANS = booleanPreferencesKey("use_radians")
        val SHOW_COPY_HINT = booleanPreferencesKey("show_copy_hint")
        val MEMORY_PRIMARY = stringPreferencesKey("memory_primary")
        val MEMORY_SLOTS = stringPreferencesKey("memory_slots")
    }

    val preferencesFlow: Flow<CalculatorPreferences> = context.aetherDataStore.data.map { prefs ->
        CalculatorPreferences(
            themeId = prefs[Keys.THEME_ID]?.let { runCatching { CalcThemeId.valueOf(it) }.getOrNull() }
                ?: CalcThemeId.SHADOW_MONARCH,
            accentOverride = prefs[Keys.ACCENT_OVERRIDE]?.let { runCatching { AccentOverride.valueOf(it) }.getOrNull() }
                ?: AccentOverride.THEME_DEFAULT,
            buttonShape = prefs[Keys.BUTTON_SHAPE]?.let { runCatching { ButtonShapeStyle.valueOf(it) }.getOrNull() }
                ?: ButtonShapeStyle.BORDERLESS_EDITORIAL,
            displayFont = prefs[Keys.DISPLAY_FONT]?.let { runCatching { DisplayFontStyle.valueOf(it) }.getOrNull() }
                ?: DisplayFontStyle.POSTER_CONDENSED,
            animationIntensity = prefs[Keys.ANIMATION_INTENSITY]?.let { runCatching { AnimationIntensity.valueOf(it) }.getOrNull() }
                ?: AnimationIntensity.ANIME_OVERDRIVE,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.82f,
            soundProfile = prefs[Keys.SOUND_PROFILE]?.let { runCatching { SoundProfile.valueOf(it) }.getOrNull() }
                ?: SoundProfile.ANIME_SFX,
            soundDigits = prefs[Keys.SOUND_DIGITS] ?: true,
            soundOperators = prefs[Keys.SOUND_OPERATORS] ?: true,
            soundUi = prefs[Keys.SOUND_UI] ?: true,
            soundAlerts = prefs[Keys.SOUND_ALERTS] ?: true,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            hapticIntensity = prefs[Keys.HAPTIC_INTENSITY]?.let { runCatching { HapticIntensity.valueOf(it) }.getOrNull() }
                ?: HapticIntensity.CRISP,
            groupingStyle = prefs[Keys.GROUPING_STYLE]?.let { runCatching { GroupingStyle.valueOf(it) }.getOrNull() }
                ?: GroupingStyle.COMMA,
            decimalPrecision = prefs[Keys.DECIMAL_PRECISION] ?: -1,
            scientificNotation = prefs[Keys.SCIENTIFIC_NOTATION] ?: false,
            backgroundEffectsEnabled = prefs[Keys.BACKGROUND_EFFECTS] ?: true,
            impactFlashEnabled = prefs[Keys.IMPACT_FLASH] ?: true,
            posterShadowEnabled = prefs[Keys.POSTER_SHADOW] ?: true,
            useRadians = prefs[Keys.USE_RADIANS] ?: false,
            showCopyHint = prefs[Keys.SHOW_COPY_HINT] ?: true
        )
    }

    val memoryPrimaryFlow: Flow<String?> = context.aetherDataStore.data.map { prefs ->
        prefs[Keys.MEMORY_PRIMARY]?.takeIf { it.isNotBlank() }
    }

    val memorySlotsFlow: Flow<List<MemorySlot>> = context.aetherDataStore.data.map { prefs ->
        val raw = prefs[Keys.MEMORY_SLOTS].orEmpty()
        if (raw.isBlank()) {
            emptyList()
        } else {
            raw.split(";;").mapNotNull { entry ->
                val parts = entry.split("::")
                if (parts.size == 3) MemorySlot(parts[0], parts[1], parts[2]) else null
            }
        }
    }

    suspend fun updatePreferences(transform: (CalculatorPreferences) -> CalculatorPreferences) {
        context.aetherDataStore.edit { prefs ->
            val current = CalculatorPreferences(
                themeId = prefs[Keys.THEME_ID]?.let { runCatching { CalcThemeId.valueOf(it) }.getOrNull() } ?: CalcThemeId.SHADOW_MONARCH,
                accentOverride = prefs[Keys.ACCENT_OVERRIDE]?.let { runCatching { AccentOverride.valueOf(it) }.getOrNull() } ?: AccentOverride.THEME_DEFAULT,
                buttonShape = prefs[Keys.BUTTON_SHAPE]?.let { runCatching { ButtonShapeStyle.valueOf(it) }.getOrNull() } ?: ButtonShapeStyle.BORDERLESS_EDITORIAL,
                displayFont = prefs[Keys.DISPLAY_FONT]?.let { runCatching { DisplayFontStyle.valueOf(it) }.getOrNull() } ?: DisplayFontStyle.POSTER_CONDENSED,
                animationIntensity = prefs[Keys.ANIMATION_INTENSITY]?.let { runCatching { AnimationIntensity.valueOf(it) }.getOrNull() } ?: AnimationIntensity.ANIME_OVERDRIVE,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.82f,
                soundProfile = prefs[Keys.SOUND_PROFILE]?.let { runCatching { SoundProfile.valueOf(it) }.getOrNull() } ?: SoundProfile.ANIME_SFX,
                soundDigits = prefs[Keys.SOUND_DIGITS] ?: true,
                soundOperators = prefs[Keys.SOUND_OPERATORS] ?: true,
                soundUi = prefs[Keys.SOUND_UI] ?: true,
                soundAlerts = prefs[Keys.SOUND_ALERTS] ?: true,
                hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
                hapticIntensity = prefs[Keys.HAPTIC_INTENSITY]?.let { runCatching { HapticIntensity.valueOf(it) }.getOrNull() } ?: HapticIntensity.CRISP,
                groupingStyle = prefs[Keys.GROUPING_STYLE]?.let { runCatching { GroupingStyle.valueOf(it) }.getOrNull() } ?: GroupingStyle.COMMA,
                decimalPrecision = prefs[Keys.DECIMAL_PRECISION] ?: -1,
                scientificNotation = prefs[Keys.SCIENTIFIC_NOTATION] ?: false,
                backgroundEffectsEnabled = prefs[Keys.BACKGROUND_EFFECTS] ?: true,
                impactFlashEnabled = prefs[Keys.IMPACT_FLASH] ?: true,
                posterShadowEnabled = prefs[Keys.POSTER_SHADOW] ?: true,
                useRadians = prefs[Keys.USE_RADIANS] ?: false,
                showCopyHint = prefs[Keys.SHOW_COPY_HINT] ?: true
            )
            val updated = transform(current)
            prefs[Keys.THEME_ID] = updated.themeId.name
            prefs[Keys.ACCENT_OVERRIDE] = updated.accentOverride.name
            prefs[Keys.BUTTON_SHAPE] = updated.buttonShape.name
            prefs[Keys.DISPLAY_FONT] = updated.displayFont.name
            prefs[Keys.ANIMATION_INTENSITY] = updated.animationIntensity.name
            prefs[Keys.SOUND_ENABLED] = updated.soundEnabled
            prefs[Keys.SOUND_VOLUME] = updated.soundVolume.coerceIn(0f, 1f)
            prefs[Keys.SOUND_PROFILE] = updated.soundProfile.name
            prefs[Keys.SOUND_DIGITS] = updated.soundDigits
            prefs[Keys.SOUND_OPERATORS] = updated.soundOperators
            prefs[Keys.SOUND_UI] = updated.soundUi
            prefs[Keys.SOUND_ALERTS] = updated.soundAlerts
            prefs[Keys.HAPTIC_ENABLED] = updated.hapticEnabled
            prefs[Keys.HAPTIC_INTENSITY] = updated.hapticIntensity.name
            prefs[Keys.GROUPING_STYLE] = updated.groupingStyle.name
            prefs[Keys.DECIMAL_PRECISION] = updated.decimalPrecision
            prefs[Keys.SCIENTIFIC_NOTATION] = updated.scientificNotation
            prefs[Keys.BACKGROUND_EFFECTS] = updated.backgroundEffectsEnabled
            prefs[Keys.IMPACT_FLASH] = updated.impactFlashEnabled
            prefs[Keys.POSTER_SHADOW] = updated.posterShadowEnabled
            prefs[Keys.USE_RADIANS] = updated.useRadians
            prefs[Keys.SHOW_COPY_HINT] = updated.showCopyHint
        }
    }

    suspend fun savePrimaryMemory(value: String?) {
        context.aetherDataStore.edit { prefs ->
            if (value == null) prefs.remove(Keys.MEMORY_PRIMARY)
            else prefs[Keys.MEMORY_PRIMARY] = value
        }
    }

    suspend fun saveMemorySlots(slots: List<MemorySlot>) {
        context.aetherDataStore.edit { prefs ->
            if (slots.isEmpty()) {
                prefs.remove(Keys.MEMORY_SLOTS)
            } else {
                prefs[Keys.MEMORY_SLOTS] = slots.joinToString(";;") {
                    "${it.id}::${it.label.replace("::", " ").replace(";;", " ")}::${it.value}"
                }
            }
        }
    }
}
