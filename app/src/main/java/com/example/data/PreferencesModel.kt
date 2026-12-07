package com.example.data

enum class CalcThemeId(val displayName: String, val tagline: String) {
    OBSIDIAN_PULSE("Obsidian Pulse", "Deep black & luminous cyan-amber glass"),
    SOLAR_POSTER("Solar Poster", "Editorial gold & crisp ink typography"),
    TITANIUM_FROST("Titanium Frost", "Brushed dark aluminum & warm amber"),
    EMERALD_SYNTH("Emerald Synth", "Midnight obsidian & neon mint glow"),
    COBALT_HORIZON("Cobalt Horizon", "Abyssal sapphire & electric violet"),
    ROSE_OBSIDIAN("Rose Obsidian", "Velvet charcoal & luminous coral")
}

enum class AccentOverride(val displayName: String, val hex: Long?) {
    THEME_DEFAULT("Theme Default", null),
    SOLAR_AMBER("Solar Amber", 0xFFFFB300),
    ELECTRIC_CYAN("Electric Cyan", 0xFF38BDF8),
    CRIMSON_PULSE("Crimson Pulse", 0xFFE53935),
    EMERALD_MINT("Emerald Mint", 0xFF00E5A0),
    COBALT_VIOLET("Cobalt Violet", 0xFF7C6BFF),
    ROSE_CORAL("Rose Coral", 0xFFFF4D79)
}

enum class ButtonShapeStyle(val displayName: String) {
    SQUIRCLE("Squircle"),
    PILL("Pill"),
    ROUNDED_SOFT("Soft Pad"),
    BORDERLESS_EDITORIAL("Editorial")
}

enum class DisplayFontStyle(val displayName: String) {
    POSTER_CONDENSED("Poster Condensed"),
    FUTURISTIC_GROTESK("Space Grotesk"),
    ENGINEERING_MONO("JetBrains Mono"),
    SOFT_GEOMETRIC("Outfit Soft")
}

enum class AnimationIntensity(val displayName: String, val scaleDelta: Float, val stiffness: Float) {
    SUBTLE("Subtle", 0.03f, 650f),
    FLUID("Fluid", 0.07f, 450f),
    CINEMATIC("Cinematic", 0.11f, 340f)
}

enum class SoundProfile(val displayName: String, val description: String) {
    FUTURISTIC("Futuristic", "Crystalline harmonic synth & glass overtones"),
    MECHANICAL("Mechanical", "Tactile keyswitch snap with deep thock"),
    SOFT("Soft", "Warm damped marimba & liquid droplets"),
    MINIMAL("Minimal", "Ultra-crisp precision micro-ticks")
}

enum class HapticIntensity(val displayName: String, val amplitudeMultiplier: Float) {
    SUBTLE("Subtle", 0.45f),
    CRISP("Crisp", 0.78f),
    STRONG("Strong", 1.0f)
}

enum class GroupingStyle(val displayName: String, val example: String) {
    COMMA("Comma", "121,146,470"),
    SPACE("Space", "121 146 470"),
    NONE("Compact", "121146470")
}

enum class CalculatorMode(val displayName: String, val shortLabel: String) {
    STANDARD("Standard", "Basic"),
    SCIENTIFIC("Scientific", "Sci"),
    PROGRAMMER("Programmer", "Prog"),
    PERCENTAGE("Percentage", "%"),
    UNITS("Unit Convert", "Units"),
    DATE_TIME("Date & Time", "Date")
}

data class CalculatorPreferences(
    val themeId: CalcThemeId = CalcThemeId.OBSIDIAN_PULSE,
    val accentOverride: AccentOverride = AccentOverride.THEME_DEFAULT,
    val buttonShape: ButtonShapeStyle = ButtonShapeStyle.SQUIRCLE,
    val displayFont: DisplayFontStyle = DisplayFontStyle.POSTER_CONDENSED,
    val animationIntensity: AnimationIntensity = AnimationIntensity.CINEMATIC,
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.78f,
    val soundProfile: SoundProfile = SoundProfile.FUTURISTIC,
    val soundDigits: Boolean = true,
    val soundOperators: Boolean = true,
    val soundUi: Boolean = true,
    val soundAlerts: Boolean = true,
    val hapticEnabled: Boolean = true,
    val hapticIntensity: HapticIntensity = HapticIntensity.CRISP,
    val groupingStyle: GroupingStyle = GroupingStyle.COMMA,
    val decimalPrecision: Int = -1, // -1 = Auto, 0..10 = fixed
    val scientificNotation: Boolean = false,
    val backgroundEffectsEnabled: Boolean = true,
    val posterShadowEnabled: Boolean = true,
    val useRadians: Boolean = false,
    val showCopyHint: Boolean = true
)
