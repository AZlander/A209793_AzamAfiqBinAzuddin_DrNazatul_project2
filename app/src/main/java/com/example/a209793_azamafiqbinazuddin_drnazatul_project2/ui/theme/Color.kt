package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Grove Earthy Palette.
 *
 * Built around the metaphor of the app's name:
 *   - Deep forest greens for primary actions (rooted, growing)
 *   - Warm creams for backgrounds (parchment, journal pages)
 *   - Sage for soft secondary accents (leaves)
 *   - Terracotta for the social/share actions (warmth of community)
 *
 * Material 3 uses paired colours: 'Primary' is the strong colour and
 * 'OnPrimary' is the text/icon that sits on top of it. Both are defined
 * so contrast is always correct.
 */

// ---------- LIGHT MODE ----------
val GroveCream         = Color(0xFFF5F1E8)   // background — soft parchment
val GroveCreamSoft     = Color(0xFFFAF7F0)   // surface — slightly lighter
val GroveCreamWarm     = Color(0xFFEFE9DC)   // surfaceVariant — for cards

val GroveForest        = Color(0xFF2D5A3D)   // primary — deep forest green
val GroveForestOn      = Color(0xFFFFFFFF)   // onPrimary

val GroveSage          = Color(0xFF8AAE9C)   // secondary — leafy sage
val GroveSageOn        = Color(0xFF0F2418)   // onSecondary

val GroveTerracotta    = Color(0xFFB6855C)   // tertiary — warm earth (Publish button)
val GroveTerracottaOn  = Color(0xFFFFFFFF)   // onTertiary

val GroveMoss          = Color(0xFFD5E4D9)   // primaryContainer — emphasis card bg
val GroveMossOn        = Color(0xFF14301E)   // onPrimaryContainer

val GroveError         = Color(0xFFB3261E)
val GroveErrorOn       = Color(0xFFFFFFFF)

val GroveOnBackground  = Color(0xFF1F1E1A)   // main text colour on cream

// ---------- DARK MODE ----------
val GroveNight         = Color(0xFF1A2520)   // background — deep forest night
val GroveNightSoft     = Color(0xFF243029)   // surface
val GroveNightWarm     = Color(0xFF2C342D)   // surfaceVariant

val GroveSageLight     = Color(0xFF9FCBAB)   // primary in dark — soft sage
val GroveSageLightOn   = Color(0xFF0E2415)   // onPrimary

val GroveMutedSage     = Color(0xFF6B8A7A)   // secondary in dark
val GroveMutedSageOn   = Color(0xFFE8F0EA)

val GroveTerraDark     = Color(0xFFD4A07F)   // tertiary in dark
val GroveTerraDarkOn   = Color(0xFF2C1810)

val GroveMossDark      = Color(0xFF2F4A38)   // primaryContainer in dark
val GroveMossDarkOn    = Color(0xFFCFE7D5)

val GroveOnNight       = Color(0xFFEDE7D9)   // main text on dark bg