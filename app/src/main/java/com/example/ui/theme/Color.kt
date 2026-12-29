package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppThemePalette(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val previewPrimary: Color,
    val previewAccent: Color,
    val previewSurface: Color,
) {
    EMERALD(
        id = "emerald",
        displayName = "Emerald Sanctuary",
        subtitle = "Deep forest & burnished gold",
        previewPrimary = Color(0xFF0F5132),
        previewAccent = Color(0xFFC8A045),
        previewSurface = Color(0xFFFAF8F2),
    ),
    DESERT_ROSE(
        id = "desert_rose",
        displayName = "Desert Rose",
        subtitle = "Terracotta clay & sand gold",
        previewPrimary = Color(0xFF9C4134),
        previewAccent = Color(0xFFD4A359),
        previewSurface = Color(0xFFFBF6F0),
    ),
    SAPPHIRE(
        id = "sapphire",
        displayName = "Sapphire Dome",
        subtitle = "Celestial indigo & pearl amber",
        previewPrimary = Color(0xFF1E3A6E),
        previewAccent = Color(0xFFD4AF5A),
        previewSurface = Color(0xFFF4F7FC),
    ),
    MATCHA(
        id = "matcha",
        displayName = "Matcha Sage",
        subtitle = "Olive garden & honey ochre",
        previewPrimary = Color(0xFF3A6347),
        previewAccent = Color(0xFFC99D4E),
        previewSurface = Color(0xFFF6F9F3),
    );

    companion object {
        fun fromId(id: String): AppThemePalette = entries.firstOrNull { it.id == id } ?: EMERALD
    }
}

enum class ThemeMode(val id: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromId(id: String): ThemeMode = entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

// Emerald Sanctuary
val EmeraldLightPrimary = Color(0xFF0F5132)
val EmeraldLightOnPrimary = Color(0xFFFFFFFF)
val EmeraldLightPrimaryContainer = Color(0xFFD4EFE0)
val EmeraldLightOnPrimaryContainer = Color(0xFF052916)
val EmeraldLightSecondary = Color(0xFF8C6B1F)
val EmeraldLightOnSecondary = Color(0xFFFFFFFF)
val EmeraldLightSecondaryContainer = Color(0xFFF7E9C4)
val EmeraldLightOnSecondaryContainer = Color(0xFF2E2100)
val EmeraldLightBg = Color(0xFFFAF8F2)
val EmeraldLightSurface = Color(0xFFFAF8F2)
val EmeraldLightSurfaceHigh = Color(0xFFF1EDE2)
val EmeraldLightSurfaceCard = Color(0xFFFFFFFF)
val EmeraldLightOutline = Color(0xFFD8D2C3)

val EmeraldDarkPrimary = Color(0xFF6CD49B)
val EmeraldDarkOnPrimary = Color(0xFF003920)
val EmeraldDarkPrimaryContainer = Color(0xFF12422B)
val EmeraldDarkOnPrimaryContainer = Color(0xFFD4EFE0)
val EmeraldDarkSecondary = Color(0xFFE2C16B)
val EmeraldDarkOnSecondary = Color(0xFF3D2C00)
val EmeraldDarkSecondaryContainer = Color(0xFF473712)
val EmeraldDarkOnSecondaryContainer = Color(0xFFFCE9B8)
val EmeraldDarkBg = Color(0xFF0C1511)
val EmeraldDarkSurface = Color(0xFF0C1511)
val EmeraldDarkSurfaceHigh = Color(0xFF16241D)
val EmeraldDarkSurfaceCard = Color(0xFF132019)
val EmeraldDarkOutline = Color(0xFF2C3F34)

// Desert Rose
val RoseLightPrimary = Color(0xFF9C4134)
val RoseLightPrimaryContainer = Color(0xFFF7DCD6)
val RoseLightOnPrimaryContainer = Color(0xFF3B120C)
val RoseLightBg = Color(0xFFFBF6F0)
val RoseLightSurfaceHigh = Color(0xFFF2E8DF)
val RoseLightOutline = Color(0xFFDECEC3)
val RoseDarkPrimary = Color(0xFFF2A092)
val RoseDarkOnPrimary = Color(0xFF56180F)
val RoseDarkPrimaryContainer = Color(0xFF57241C)
val RoseDarkBg = Color(0xFF17100E)
val RoseDarkSurfaceHigh = Color(0xFF271C19)
val RoseDarkOutline = Color(0xFF46342F)

// Sapphire Dome
val SapphireLightPrimary = Color(0xFF1E3A6E)
val SapphireLightPrimaryContainer = Color(0xFFD8E4F8)
val SapphireLightOnPrimaryContainer = Color(0xFF0A1D40)
val SapphireLightBg = Color(0xFFF4F7FC)
val SapphireLightSurfaceHigh = Color(0xFFE7EDF6)
val SapphireLightOutline = Color(0xFFCBD5E4)
val SapphireDarkPrimary = Color(0xFF9DC0FF)
val SapphireDarkOnPrimary = Color(0xFF072659)
val SapphireDarkPrimaryContainer = Color(0xFF1B325E)
val SapphireDarkBg = Color(0xFF0B111C)
val SapphireDarkSurfaceHigh = Color(0xFF162033)
val SapphireDarkOutline = Color(0xFF2B3A54)

// Matcha Sage
val MatchaLightPrimary = Color(0xFF3A6347)
val MatchaLightPrimaryContainer = Color(0xFFD9ECDD)
val MatchaLightOnPrimaryContainer = Color(0xFF112C1A)
val MatchaLightBg = Color(0xFFF6F9F3)
val MatchaLightSurfaceHigh = Color(0xFFE9EFE5)
val MatchaLightOutline = Color(0xFFCED8C8)
val MatchaDarkPrimary = Color(0xFF97CEA6)
val MatchaDarkOnPrimary = Color(0xFF0B371C)
val MatchaDarkPrimaryContainer = Color(0xFF21422C)
val MatchaDarkBg = Color(0xFF0E1510)
val MatchaDarkSurfaceHigh = Color(0xFF1A251D)
val MatchaDarkOutline = Color(0xFF314235)
