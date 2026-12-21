package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeMode
import com.example.data.model.ArabicFontChoice
import com.example.data.model.ReadingPalette

private val NoorixLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = ForestOnPrimary,
    primaryContainer = SoftMintContainer,
    onPrimaryContainer = OnSoftMintContainer,
    secondary = EmeraldGreen,
    onSecondary = EmeraldOnSecondary,
    secondaryContainer = SageGreenContainer,
    onSecondaryContainer = OnSageGreenContainer,
    tertiary = IslamicGold,
    onTertiary = ForestOnPrimary,
    tertiaryContainer = IslamicGoldSoft,
    background = WarmCream,
    onBackground = LightTextPrimaryGreen,
    surface = OffWhite,
    onSurface = LightTextPrimaryGreen,
    surfaceVariant = LightSurfaceVariantGreen,
    onSurfaceVariant = LightTextSecondaryGreen,
    outline = LightOutlineGreen
)

private val NoorixDarkColorScheme = darkColorScheme(
    primary = DarkGreenPrimary,
    onPrimary = DarkGreenOnPrimary,
    primaryContainer = DarkGreenPrimaryContainer,
    onPrimaryContainer = DarkGreenOnPrimaryContainer,
    secondary = DarkGreenSecondary,
    onSecondary = DarkGreenOnSecondary,
    secondaryContainer = DarkGreenSecondaryContainer,
    onSecondaryContainer = DarkGreenOnSecondaryContainer,
    tertiary = IslamicGold,
    onTertiary = DarkGreenOnPrimary,
    tertiaryContainer = DarkGreenSecondaryContainer,
    background = DarkGreenBackground,
    onBackground = DarkGreenTextPrimary,
    surface = DarkGreenSurface,
    onSurface = DarkGreenTextPrimary,
    surfaceVariant = DarkGreenSurfaceVariant,
    onSurfaceVariant = DarkGreenTextSecondary,
    outline = DarkGreenOutline
)

private val NoorixHighContrastLightScheme = lightColorScheme(
    primary = HighContrastLightPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftMintContainer,
    onPrimaryContainer = Color(0xFF04150C),
    secondary = ForestGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCECE1),
    onSecondaryContainer = Color(0xFF04150C),
    tertiary = Color(0xFF8A6212),
    onTertiary = Color.White,
    tertiaryContainer = IslamicGoldSoft,
    background = HighContrastLightBackground,
    onBackground = Color.Black,
    surface = HighContrastLightSurface,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFE3ECE5),
    onSurfaceVariant = Color(0xFF10281B),
    outline = HighContrastLightOutline
)

private val NoorixHighContrastDarkScheme = darkColorScheme(
    primary = HighContrastDarkPrimary,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF17452F),
    onPrimaryContainer = Color.White,
    secondary = DarkGreenPrimary,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF133324),
    onSecondaryContainer = Color.White,
    tertiary = Color(0xFFF3C65F),
    onTertiary = Color.Black,
    background = HighContrastDarkBackground,
    onBackground = Color.White,
    surface = HighContrastDarkSurface,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF162E22),
    onSurfaceVariant = Color(0xFFE4F4EA),
    outline = HighContrastDarkOutline
)

private val NoorixWarmNightColorScheme = darkColorScheme(
    primary = WarmNightPrimary,
    onPrimary = WarmNightOnPrimary,
    primaryContainer = WarmNightPrimaryContainer,
    onPrimaryContainer = WarmNightOnPrimaryContainer,
    secondary = WarmNightSecondary,
    onSecondary = WarmNightOnSecondary,
    secondaryContainer = WarmNightSecondaryContainer,
    onSecondaryContainer = WarmNightOnSecondaryContainer,
    tertiary = WarmNightTertiary,
    onTertiary = WarmNightOnTertiary,
    tertiaryContainer = WarmNightTertiaryContainer,
    onTertiaryContainer = WarmNightOnTertiaryContainer,
    background = WarmNightBackground,
    onBackground = WarmNightTextPrimary,
    surface = WarmNightSurface,
    onSurface = WarmNightTextPrimary,
    surfaceVariant = WarmNightSurfaceVariant,
    onSurfaceVariant = WarmNightTextSecondary,
    outline = WarmNightOutline
)

private val NoorixMutedDayColorScheme = lightColorScheme(
    primary = MutedDayPrimary,
    onPrimary = MutedDayOnPrimary,
    primaryContainer = MutedDayPrimaryContainer,
    onPrimaryContainer = MutedDayOnPrimaryContainer,
    secondary = MutedDaySecondary,
    onSecondary = MutedDayOnSecondary,
    secondaryContainer = MutedDaySecondaryContainer,
    onSecondaryContainer = MutedDayOnSecondaryContainer,
    tertiary = MutedDayTertiary,
    onTertiary = MutedDayOnTertiary,
    tertiaryContainer = MutedDayTertiaryContainer,
    onTertiaryContainer = MutedDayOnTertiaryContainer,
    background = MutedDayBackground,
    onBackground = MutedDayTextPrimary,
    surface = MutedDaySurface,
    onSurface = MutedDayTextPrimary,
    surfaceVariant = MutedDaySurfaceVariant,
    onSurfaceVariant = MutedDayTextSecondary,
    outline = MutedDayOutline
)

private val NoorixSepiaReadingColorScheme = lightColorScheme(
    primary = SepiaPrimary,
    onPrimary = SepiaOnPrimary,
    primaryContainer = SepiaPrimaryContainer,
    onPrimaryContainer = SepiaOnPrimaryContainer,
    secondary = SepiaSecondary,
    onSecondary = SepiaOnSecondary,
    secondaryContainer = SepiaSecondaryContainer,
    onSecondaryContainer = SepiaOnSecondaryContainer,
    tertiary = SepiaTertiary,
    onTertiary = SepiaOnTertiary,
    tertiaryContainer = SepiaTertiaryContainer,
    onTertiaryContainer = SepiaOnTertiaryContainer,
    background = SepiaBackground,
    onBackground = SepiaTextPrimary,
    surface = SepiaSurface,
    onSurface = SepiaTextPrimary,
    surfaceVariant = SepiaSurfaceVariant,
    onSurfaceVariant = SepiaTextSecondary,
    outline = SepiaOutline
)

private val NoorixShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun NoorixTheme(
    darkTheme: Boolean = false,
    themeMode: AppThemeMode? = null,
    readingPalette: ReadingPalette = ReadingPalette.DEFAULT,
    isArabic: Boolean = false,
    arabicFontChoice: ArabicFontChoice = ArabicFontChoice.CAIRO,
    fontScaleMultiplier: Float = 1.0f,
    highContrastEnabled: Boolean = false,
    largeButtonsEnabled: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.AUTO -> systemDark
        null -> darkTheme
    }

    val colorScheme = when (readingPalette) {
        ReadingPalette.WARM_NIGHT -> NoorixWarmNightColorScheme
        ReadingPalette.MUTED_DAY -> NoorixMutedDayColorScheme
        ReadingPalette.SEPIA_READING -> NoorixSepiaReadingColorScheme
        ReadingPalette.DEFAULT -> when {
            highContrastEnabled && useDark -> NoorixHighContrastDarkScheme
            highContrastEnabled && !useDark -> NoorixHighContrastLightScheme
            useDark -> NoorixDarkColorScheme
            else -> NoorixLightColorScheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = noorixTypography(
            isArabic = isArabic,
            arabicFontChoice = arabicFontChoice,
            fontScaleMultiplier = fontScaleMultiplier,
            largeButtonsEnabled = largeButtonsEnabled
        ),
        shapes = NoorixShapes,
        content = content
    )
}
