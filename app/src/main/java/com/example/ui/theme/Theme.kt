package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SalahExtendedColors(
    val goldAccent: Color,
    val onGoldAccent: Color,
    val goldContainer: Color,
    val onTimeGreen: Color,
    val lateAmber: Color,
    val missedCoral: Color,
    val heroScrimStart: Color,
    val heroScrimEnd: Color,
    val qiblaGlow: Color,
)

val LocalSalahColors = staticCompositionLocalOf {
    SalahExtendedColors(
        goldAccent = Color(0xFFC8A045),
        onGoldAccent = Color(0xFF281D00),
        goldContainer = Color(0xFFF7E9C4),
        onTimeGreen = Color(0xFF1B7A4B),
        lateAmber = Color(0xFFC47F17),
        missedCoral = Color(0xFFB94337),
        heroScrimStart = Color(0xCC0A2E1E),
        heroScrimEnd = Color(0x66061910),
        qiblaGlow = Color(0xFF2BB573),
    )
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private fun buildColorScheme(palette: AppThemePalette, dark: Boolean): ColorScheme =
    when (palette) {
        AppThemePalette.EMERALD -> if (dark) {
            darkColorScheme(
                primary = EmeraldDarkPrimary,
                onPrimary = EmeraldDarkOnPrimary,
                primaryContainer = EmeraldDarkPrimaryContainer,
                onPrimaryContainer = EmeraldDarkOnPrimaryContainer,
                secondary = EmeraldDarkSecondary,
                onSecondary = EmeraldDarkOnSecondary,
                secondaryContainer = EmeraldDarkSecondaryContainer,
                onSecondaryContainer = EmeraldDarkOnSecondaryContainer,
                background = EmeraldDarkBg,
                onBackground = Color(0xFFECEAE2),
                surface = EmeraldDarkSurface,
                onSurface = Color(0xFFECEAE2),
                surfaceVariant = EmeraldDarkSurfaceHigh,
                onSurfaceVariant = Color(0xFFB4C3B9),
                surfaceContainerLowest = Color(0xFF09100D),
                surfaceContainerLow = Color(0xFF111C16),
                surfaceContainer = EmeraldDarkSurfaceCard,
                surfaceContainerHigh = EmeraldDarkSurfaceHigh,
                surfaceContainerHighest = Color(0xFF203228),
                outline = EmeraldDarkOutline,
                outlineVariant = Color(0xFF1F3027),
            )
        } else {
            lightColorScheme(
                primary = EmeraldLightPrimary,
                onPrimary = EmeraldLightOnPrimary,
                primaryContainer = EmeraldLightPrimaryContainer,
                onPrimaryContainer = EmeraldLightOnPrimaryContainer,
                secondary = EmeraldLightSecondary,
                onSecondary = EmeraldLightOnSecondary,
                secondaryContainer = EmeraldLightSecondaryContainer,
                onSecondaryContainer = EmeraldLightOnSecondaryContainer,
                background = EmeraldLightBg,
                onBackground = Color(0xFF1B231E),
                surface = EmeraldLightSurface,
                onSurface = Color(0xFF1B231E),
                surfaceVariant = EmeraldLightSurfaceHigh,
                onSurfaceVariant = Color(0xFF556058),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF6F3EB),
                surfaceContainer = EmeraldLightSurfaceCard,
                surfaceContainerHigh = EmeraldLightSurfaceHigh,
                surfaceContainerHighest = Color(0xFFE7E2D5),
                outline = EmeraldLightOutline,
                outlineVariant = Color(0xFFE7E2D6),
            )
        }

        AppThemePalette.DESERT_ROSE -> if (dark) {
            darkColorScheme(
                primary = RoseDarkPrimary,
                onPrimary = RoseDarkOnPrimary,
                primaryContainer = RoseDarkPrimaryContainer,
                onPrimaryContainer = Color(0xFFFCE4DF),
                secondary = Color(0xFFE8C27A),
                onSecondary = Color(0xFF3E2900),
                secondaryContainer = Color(0xFF473314),
                onSecondaryContainer = Color(0xFFFCE9C4),
                background = RoseDarkBg,
                onBackground = Color(0xFFF3EAE4),
                surface = RoseDarkBg,
                onSurface = Color(0xFFF3EAE4),
                surfaceVariant = RoseDarkSurfaceHigh,
                onSurfaceVariant = Color(0xFFCBB8AE),
                surfaceContainerLowest = Color(0xFF120C0A),
                surfaceContainerLow = Color(0xFF1F1613),
                surfaceContainer = Color(0xFF221815),
                surfaceContainerHigh = RoseDarkSurfaceHigh,
                surfaceContainerHighest = Color(0xFF342521),
                outline = RoseDarkOutline,
                outlineVariant = Color(0xFF362722),
            )
        } else {
            lightColorScheme(
                primary = RoseLightPrimary,
                onPrimary = Color.White,
                primaryContainer = RoseLightPrimaryContainer,
                onPrimaryContainer = RoseLightOnPrimaryContainer,
                secondary = Color(0xFF9E6E21),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFF8E9CB),
                onSecondaryContainer = Color(0xFF332000),
                background = RoseLightBg,
                onBackground = Color(0xFF291D19),
                surface = RoseLightBg,
                onSurface = Color(0xFF291D19),
                surfaceVariant = RoseLightSurfaceHigh,
                onSurfaceVariant = Color(0xFF6B5951),
                surfaceContainerLowest = Color.White,
                surfaceContainerLow = Color(0xFFF8F1EA),
                surfaceContainer = Color.White,
                surfaceContainerHigh = RoseLightSurfaceHigh,
                surfaceContainerHighest = Color(0xFFEADED3),
                outline = RoseLightOutline,
                outlineVariant = Color(0xFFEBDDD2),
            )
        }

        AppThemePalette.SAPPHIRE -> if (dark) {
            darkColorScheme(
                primary = SapphireDarkPrimary,
                onPrimary = SapphireDarkOnPrimary,
                primaryContainer = SapphireDarkPrimaryContainer,
                onPrimaryContainer = Color(0xFFDFE9FB),
                secondary = Color(0xFFE5C56F),
                onSecondary = Color(0xFF3D2D00),
                secondaryContainer = Color(0xFF473712),
                onSecondaryContainer = Color(0xFFFCEBC0),
                background = SapphireDarkBg,
                onBackground = Color(0xFFE7ECF6),
                surface = SapphireDarkBg,
                onSurface = Color(0xFFE7ECF6),
                surfaceVariant = SapphireDarkSurfaceHigh,
                onSurfaceVariant = Color(0xFFAAB8D0),
                surfaceContainerLowest = Color(0xFF070C14),
                surfaceContainerLow = Color(0xFF101826),
                surfaceContainer = Color(0xFF131D2E),
                surfaceContainerHigh = SapphireDarkSurfaceHigh,
                surfaceContainerHighest = Color(0xFF202E47),
                outline = SapphireDarkOutline,
                outlineVariant = Color(0xFF202E45),
            )
        } else {
            lightColorScheme(
                primary = SapphireLightPrimary,
                onPrimary = Color.White,
                primaryContainer = SapphireLightPrimaryContainer,
                onPrimaryContainer = SapphireLightOnPrimaryContainer,
                secondary = Color(0xFF96701A),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFF7EBC9),
                onSecondaryContainer = Color(0xFF312200),
                background = SapphireLightBg,
                onBackground = Color(0xFF172030),
                surface = SapphireLightBg,
                onSurface = Color(0xFF172030),
                surfaceVariant = SapphireLightSurfaceHigh,
                onSurfaceVariant = Color(0xFF515E74),
                surfaceContainerLowest = Color.White,
                surfaceContainerLow = Color(0xFFF0F4FA),
                surfaceContainer = Color.White,
                surfaceContainerHigh = SapphireLightSurfaceHigh,
                surfaceContainerHighest = Color(0xFFDFE7F3),
                outline = SapphireLightOutline,
                outlineVariant = Color(0xFFDCE4F0),
            )
        }

        AppThemePalette.MATCHA -> if (dark) {
            darkColorScheme(
                primary = MatchaDarkPrimary,
                onPrimary = MatchaDarkOnPrimary,
                primaryContainer = MatchaDarkPrimaryContainer,
                onPrimaryContainer = Color(0xFFDCEEDF),
                secondary = Color(0xFFE0BD6A),
                onSecondary = Color(0xFF3A2A00),
                secondaryContainer = Color(0xFF443513),
                onSecondaryContainer = Color(0xFFFBE9BC),
                background = MatchaDarkBg,
                onBackground = Color(0xFFE9EEE8),
                surface = MatchaDarkBg,
                onSurface = Color(0xFFE9EEE8),
                surfaceVariant = MatchaDarkSurfaceHigh,
                onSurfaceVariant = Color(0xFFB3C2B5),
                surfaceContainerLowest = Color(0xFF0A100B),
                surfaceContainerLow = Color(0xFF131C15),
                surfaceContainer = Color(0xFF162019),
                surfaceContainerHigh = MatchaDarkSurfaceHigh,
                surfaceContainerHighest = Color(0xFF233227),
                outline = MatchaDarkOutline,
                outlineVariant = Color(0xFF223026),
            )
        } else {
            lightColorScheme(
                primary = MatchaLightPrimary,
                onPrimary = Color.White,
                primaryContainer = MatchaLightPrimaryContainer,
                onPrimaryContainer = MatchaLightOnPrimaryContainer,
                secondary = Color(0xFF946E22),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFF6E9CA),
                onSecondaryContainer = Color(0xFF2F2100),
                background = MatchaLightBg,
                onBackground = Color(0xFF1A241C),
                surface = MatchaLightBg,
                onSurface = Color(0xFF1A241C),
                surfaceVariant = MatchaLightSurfaceHigh,
                onSurfaceVariant = Color(0xFF536156),
                surfaceContainerLowest = Color.White,
                surfaceContainerLow = Color(0xFFF0F4EC),
                surfaceContainer = Color.White,
                surfaceContainerHigh = MatchaLightSurfaceHigh,
                surfaceContainerHighest = Color(0xFFE0E8DA),
                outline = MatchaLightOutline,
                outlineVariant = Color(0xFFDFE6DA),
            )
        }
    }

@Composable
fun NoorSalahTheme(
    palette: AppThemePalette = AppThemePalette.EMERALD,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = buildColorScheme(palette, darkTheme)
    val extended = when (palette) {
        AppThemePalette.EMERALD -> SalahExtendedColors(
            goldAccent = if (darkTheme) Color(0xFFE2C16B) else Color(0xFFB88D2E),
            onGoldAccent = Color(0xFF291D00),
            goldContainer = if (darkTheme) Color(0xFF3E3010) else Color(0xFFF6E7BE),
            onTimeGreen = if (darkTheme) Color(0xFF6CD49B) else Color(0xFF126B3F),
            lateAmber = if (darkTheme) Color(0xFFF2BE5C) else Color(0xFFBE7912),
            missedCoral = if (darkTheme) Color(0xFFF28B82) else Color(0xFFB83D32),
            heroScrimStart = Color(0xD90A2B1B),
            heroScrimEnd = Color(0x66061910),
            qiblaGlow = Color(0xFF38C984),
        )
        AppThemePalette.DESERT_ROSE -> SalahExtendedColors(
            goldAccent = if (darkTheme) Color(0xFFE8C27A) else Color(0xFFB98430),
            onGoldAccent = Color(0xFF2B1C00),
            goldContainer = if (darkTheme) Color(0xFF423115) else Color(0xFFF7E7C8),
            onTimeGreen = if (darkTheme) Color(0xFF7FD19D) else Color(0xFF237044),
            lateAmber = if (darkTheme) Color(0xFFF2C26A) else Color(0xFFBA7A1B),
            missedCoral = if (darkTheme) Color(0xFFF29188) else Color(0xFFAD3A2E),
            heroScrimStart = Color(0xD93B1610),
            heroScrimEnd = Color(0x66220D0A),
            qiblaGlow = Color(0xFFE8B45E),
        )
        AppThemePalette.SAPPHIRE -> SalahExtendedColors(
            goldAccent = if (darkTheme) Color(0xFFE5C56F) else Color(0xFFB58A28),
            onGoldAccent = Color(0xFF291D00),
            goldContainer = if (darkTheme) Color(0xFF3F3112) else Color(0xFFF7E9C4),
            onTimeGreen = if (darkTheme) Color(0xFF75D1A2) else Color(0xFF156E44),
            lateAmber = if (darkTheme) Color(0xFFF1C166) else Color(0xFFBC7B18),
            missedCoral = if (darkTheme) Color(0xFFF28B82) else Color(0xFFB83D32),
            heroScrimStart = Color(0xD90E1E3A),
            heroScrimEnd = Color(0x66081122),
            qiblaGlow = Color(0xFF5FA2FF),
        )
        AppThemePalette.MATCHA -> SalahExtendedColors(
            goldAccent = if (darkTheme) Color(0xFFE0BD6A) else Color(0xFFB3862E),
            onGoldAccent = Color(0xFF281D00),
            goldContainer = if (darkTheme) Color(0xFF3D3012) else Color(0xFFF4E6C4),
            onTimeGreen = if (darkTheme) Color(0xFF8FD1A2) else Color(0xFF2A6A42),
            lateAmber = if (darkTheme) Color(0xFFEDC068) else Color(0xFFB97C1C),
            missedCoral = if (darkTheme) Color(0xFFF09188) else Color(0xFFB23F35),
            heroScrimStart = Color(0xD9162B1D),
            heroScrimEnd = Color(0x660D1A12),
            qiblaGlow = Color(0xFF66C987),
        )
    }

    CompositionLocalProvider(LocalSalahColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}
