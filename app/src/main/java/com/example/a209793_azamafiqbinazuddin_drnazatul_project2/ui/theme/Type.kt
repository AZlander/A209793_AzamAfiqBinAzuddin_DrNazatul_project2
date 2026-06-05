package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.R

/**
 * Grove typography.
 *
 * Two font families:
 *   - Lora (serif): for the big "headline" feel on screen titles — gives
 *     the app a journal/book aesthetic that matches the Grove metaphor.
 *   - System default (sans-serif): for body text, labels, buttons —
 *     keeps everyday reading clean and fast.
 *
 * Lora is loaded via Google Fonts at runtime (no .ttf files in the project).
 */

// Google Fonts provider — points to Google Play Services as the font source.
private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

// Define "Lora" as a Google Font.
private val LoraFont = GoogleFont("Lora")

// FontFamily that screens can refer to as 'GroveSerif' for serif headings.
val GroveSerif = FontFamily(
    Font(googleFont = LoraFont, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = LoraFont, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = LoraFont, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = LoraFont, fontProvider = googleFontProvider, weight = FontWeight.Bold),
    Font(googleFont = LoraFont, fontProvider = googleFontProvider, weight = FontWeight.Normal, style = FontStyle.Italic)
)

/**
 * Typography styles wired into MaterialTheme.
 *
 * - headlineLarge/Medium/Small: serif (Lora) — for screen titles
 * - everything else: system default (sans-serif) — for body and labels
 */
val Typography = Typography(
    // Big screen headings — serif, journal feel.
    headlineLarge = TextStyle(
        fontFamily = GroveSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = GroveSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = GroveSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),

    // Default body text style — sans-serif.
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)