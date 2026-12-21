package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ArabicFontChoice

val AmiriFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal)
)

val CairoFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal)
)

val TajawalFontFamily = FontFamily(
    Font(R.font.tajawal, FontWeight.Normal)
)

val PlusJakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal)
)

val OutfitFontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal)
)

fun resolveArabicFontFamily(choice: ArabicFontChoice): FontFamily = when (choice) {
    ArabicFontChoice.CAIRO -> CairoFontFamily
    ArabicFontChoice.AMIRI -> AmiriFontFamily
    ArabicFontChoice.TAJAWAL -> TajawalFontFamily
    ArabicFontChoice.SYSTEM -> FontFamily.SansSerif
}

fun noorixTypography(
    isArabic: Boolean,
    arabicFontChoice: ArabicFontChoice = ArabicFontChoice.CAIRO,
    fontScaleMultiplier: Float = 1.0f,
    largeButtonsEnabled: Boolean = false
): Typography {
    val scale = fontScaleMultiplier.coerceIn(0.85f, 1.45f)
    val buttonBoost = if (largeButtonsEnabled) 1.08f else 1.0f
    val arabicFamily = resolveArabicFontFamily(arabicFontChoice)
    val uiFont = if (isArabic) arabicFamily else PlusJakartaFontFamily
    val displayFont = if (isArabic) arabicFamily else OutfitFontFamily

    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = (36f * scale).sp,
            lineHeight = (44f * scale).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = (24f * scale).sp,
            lineHeight = (32f * scale).sp
        ),
        titleLarge = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = (20f * scale).sp,
            lineHeight = (28f * scale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16f * scale).sp,
            lineHeight = (24f * scale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Normal,
            fontSize = (15f * scale).sp,
            lineHeight = (22f * scale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Normal,
            fontSize = (13.5f * scale).sp,
            lineHeight = (20f * scale).sp
        ),
        labelLarge = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13f * scale * buttonBoost).sp,
            lineHeight = (18f * scale * buttonBoost).sp
        ),
        labelSmall = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * scale).sp,
            lineHeight = (16f * scale).sp
        )
    )
}
