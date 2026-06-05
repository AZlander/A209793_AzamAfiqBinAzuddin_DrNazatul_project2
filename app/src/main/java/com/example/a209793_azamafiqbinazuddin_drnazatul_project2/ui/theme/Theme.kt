package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * Grove's earthy palette mapped onto Material 3 colour schemes.
 *
 * Every screen uses MaterialTheme.colorScheme.* — so changing these
 * mappings automatically re-themes the whole app.
 *
 * Material 3 uses pairs: primary / onPrimary  =  the strong colour +
 * the text colour that sits ON it. We pair them carefully so contrast
 * always works.
 */

private val GroveLightColors = lightColorScheme(
    primary             = GroveForest,
    onPrimary           = GroveForestOn,
    primaryContainer    = GroveMoss,
    onPrimaryContainer  = GroveMossOn,

    secondary           = GroveSage,
    onSecondary         = GroveSageOn,
    secondaryContainer  = GroveMoss,
    onSecondaryContainer= GroveMossOn,

    tertiary            = GroveTerracotta,
    onTertiary          = GroveTerracottaOn,
    tertiaryContainer   = GroveCreamWarm,
    onTertiaryContainer = GroveOnBackground,

    background          = GroveCream,
    onBackground        = GroveOnBackground,
    surface             = GroveCreamSoft,
    onSurface           = GroveOnBackground,
    surfaceVariant      = GroveCreamWarm,
    onSurfaceVariant    = GroveOnBackground,

    error               = GroveError,
    onError             = GroveErrorOn
)

private val GroveDarkColors = darkColorScheme(
    primary             = GroveSageLight,
    onPrimary           = GroveSageLightOn,
    primaryContainer    = GroveMossDark,
    onPrimaryContainer  = GroveMossDarkOn,

    secondary           = GroveMutedSage,
    onSecondary         = GroveMutedSageOn,
    secondaryContainer  = GroveMossDark,
    onSecondaryContainer= GroveMossDarkOn,

    tertiary            = GroveTerraDark,
    onTertiary          = GroveTerraDarkOn,
    tertiaryContainer   = GroveNightWarm,
    onTertiaryContainer = GroveOnNight,

    background          = GroveNight,
    onBackground        = GroveOnNight,
    surface             = GroveNightSoft,
    onSurface           = GroveOnNight,
    surfaceVariant      = GroveNightWarm,
    onSurfaceVariant    = GroveOnNight,

    error               = GroveError,
    onError             = GroveErrorOn
)

/**
 * The themed wrapper used in MainActivity.
 *
 * dynamicColor = false by default so our custom palette is always used.
 * (If true, Android 12+ would pull colours from the wallpaper, overriding
 *  Grove's earthy look.)
 */
@Composable
fun GroveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> GroveDarkColors
        else -> GroveLightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,   // defined in Type.kt (Phase 2)
        content = content
    )
}