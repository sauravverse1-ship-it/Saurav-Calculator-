package com.example.data

enum class AnimeAtmosphere(val fxBadge: String) {
    SHADOW_MONARCH("Arise System"),
    BREATHING_ARTS("Flame & Water Slash"),
    CRIMSON_RIPCORD("Manga Impact"),
    ZERO_RETURN("Time Rewind"),
    NEBULA_SPARK("Nebula Pulse"),
    SAKURA_PETALS("Sakura Drift"),
    SHINKAI_COMET("Comet Trails"),
    SHONEN_EMBERS("Ki Embers"),
    CYBER_MECHA("Cyber Scan"),
    SPIRIT_CHARMS("Spirit Ink")
}

enum class CalcThemeId(
    val displayName: String,
    val tagline: String,
    val atmosphere: AnimeAtmosphere,
    val isFeaturedAnime: Boolean = false
) {
    SHADOW_MONARCH(
        "Shadow Monarch",
        "Solo Leveling · Arise system cyan & shadow violet",
        AnimeAtmosphere.SHADOW_MONARCH,
        isFeaturedAnime = true
    ),
    BREATHING_ARTS(
        "Hinokami & Water",
        "Demon Slayer · Flame slash & ukiyo-e wave glow",
        AnimeAtmosphere.BREATHING_ARTS,
        isFeaturedAnime = true
    ),
    CRIMSON_RIPCORD(
        "Crimson Ripcord",
        "Chainsaw Man · Blood red, hazard gold & speed-lines",
        AnimeAtmosphere.CRIMSON_RIPCORD,
        isFeaturedAnime = true
    ),
    ZERO_RETURN(
        "Zero Return",
        "Re:Zero · Witch's miasma violet & spirit frost",
        AnimeAtmosphere.ZERO_RETURN,
        isFeaturedAnime = true
    ),
    OBSIDIAN_PULSE("Obsidian Pulse", "Deep black & luminous cyan-amber glass", AnimeAtmosphere.NEBULA_SPARK),
    SAKURA_DUSK("Sakura Dusk", "Twilight Kyoto petals & rose-gold glow", AnimeAtmosphere.SAKURA_PETALS),
    NEO_TOKYO_CYBER("Neo-Tokyo 2099", "Laser magenta neon & cyber cyan rain", AnimeAtmosphere.CYBER_MECHA),
    SHONEN_FLAME("Shonen Flame", "Blazing amber-crimson ki & rising embers", AnimeAtmosphere.SHONEN_EMBERS),
    SHINKAI_TWILIGHT("Starlit Comet", "Kataware-doki indigo sky & comet trails", AnimeAtmosphere.SHINKAI_COMET),
    MECHA_UNIT_01("Mecha Unit-01", "Bio-violet armor & radioactive neon lime", AnimeAtmosphere.CYBER_MECHA),
    MOONLIT_SPIRIT("Moonlit Spirit", "Washi ivory silk, sumi ink & torii red", AnimeAtmosphere.SPIRIT_CHARMS),
    SOLAR_POSTER("Solar Poster", "Editorial gold & crisp ink typography", AnimeAtmosphere.SHONEN_EMBERS),
    TITANIUM_FROST("Titanium Frost", "Brushed dark aluminum & warm amber", AnimeAtmosphere.NEBULA_SPARK),
    EMERALD_SYNTH("Emerald Synth", "Midnight obsidian & neon mint glow", AnimeAtmosphere.CYBER_MECHA),
    COBALT_HORIZON("Cobalt Horizon", "Abyssal sapphire & electric violet", AnimeAtmosphere.SHINKAI_COMET),
    ROSE_OBSIDIAN("Rose Obsidian", "Velvet charcoal & luminous coral", AnimeAtmosphere.SAKURA_PETALS)
}

enum class AccentOverride(val displayName: String, val hex: Long?) {
    THEME_DEFAULT("Theme Default", null),
    SYSTEM_CYAN("System Cyan", 0xFF00E5FF),
    HINOKAMI_GOLD("Hinokami Gold", 0xFFFF6B1A),
    RIPCORD_RED("Ripcord Red", 0xFFE11D48),
    MIASMA_VIOLET("Miasma Violet", 0xFFC026D3),
    SOLAR_AMBER("Solar Amber", 0xFFFFB300),
    ELECTRIC_CYAN("Electric Cyan", 0xFF38BDF8),
    CRIMSON_PULSE("Crimson Pulse", 0xFFE53935),
    EMERALD_MINT("Emerald Mint", 0xFF00E5A0),
    COBALT_VIOLET("Cobalt Violet", 0xFF7C6BFF),
    ROSE_CORAL("Rose Coral", 0xFFFF4D79),
    SAKURA_PINK("Sakura Pink", 0xFFFF7EB6),
    MECHA_LIME("Mecha Lime", 0xFF39FF14),
    COMET_GOLD("Comet Gold", 0xFFFFAE70)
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
    SUBTLE("Subtle", 0.035f, 650f),
    FLUID("Fluid", 0.075f, 460f),
    CINEMATIC("Cinematic", 0.11f, 350f),
    ANIME_OVERDRIVE("Sakuga", 0.145f, 290f)
}

enum class SoundProfile(val displayName: String, val description: String) {
    ANIME_SFX("Anime FX", "Blade slashes, system chimes & kinetic impacts"),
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
    val themeId: CalcThemeId = CalcThemeId.SHADOW_MONARCH,
    val accentOverride: AccentOverride = AccentOverride.THEME_DEFAULT,
    val buttonShape: ButtonShapeStyle = ButtonShapeStyle.BORDERLESS_EDITORIAL,
    val displayFont: DisplayFontStyle = DisplayFontStyle.POSTER_CONDENSED,
    val animationIntensity: AnimationIntensity = AnimationIntensity.ANIME_OVERDRIVE,
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.82f,
    val soundProfile: SoundProfile = SoundProfile.ANIME_SFX,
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
    val impactFlashEnabled: Boolean = true,
    val posterShadowEnabled: Boolean = true,
    val useRadians: Boolean = false,
    val showCopyHint: Boolean = true
)
