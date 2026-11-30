package net.k1lllagt.numerology.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// ── Brand palette ────────────────────────────────────────────────────────────

/** Warm metallic gold — primary accent. */
val Gold300  = Color(0xFFC9A86C)
val Gold200  = Color(0xFFE2CB9A)
val Gold700  = Color(0xFF7A5700)
val Gold900  = Color(0xFF3E2900)
val GoldPale = Color(0xFFFFDEA8)

/** Ink surfaces — dark backgrounds. */
val Ink950 = Color(0xFF0E0E16)   // deepest background
val Ink900 = Color(0xFF131320)   // surface
val Ink800 = Color(0xFF1B1B2A)   // surface variant
val Ink700 = Color(0xFF24243A)   // elevated surface

/** Muted periwinkle — secondary. */
val Periwinkle200 = Color(0xFFBAC3DC)
val Periwinkle600 = Color(0xFF4A5680)
val Periwinkle100 = Color(0xFFDDE2F9)

/** Soft sage — tertiary. */
val Sage400 = Color(0xFFA8C8A0)
val Sage700 = Color(0xFF3D6446)
val Sage100 = Color(0xFFBEEBBC)

/** Neutral — on-surface / text. */
val Neutral100 = Color(0xFFE6E4F0)
val Neutral200 = Color(0xFFC4C2D0)
val Neutral600 = Color(0xFF48454F)
val Neutral800 = Color(0xFF1A1826)
val NeutralWarm = Color(0xFFF9F7F2)   // light background

// ── Colour schemes ────────────────────────────────────────────────────────────

val NumerisLightColorScheme = lightColorScheme(
    primary                = Gold700,
    onPrimary              = Color.White,
    primaryContainer       = GoldPale,
    onPrimaryContainer     = Color(0xFF261900),

    secondary              = Periwinkle600,
    onSecondary            = Color.White,
    secondaryContainer     = Periwinkle100,
    onSecondaryContainer   = Color(0xFF061437),

    tertiary               = Sage700,
    onTertiary             = Color.White,
    tertiaryContainer      = Sage100,
    onTertiaryContainer    = Color(0xFF002108),

    error                  = Color(0xFFBA1A1A),
    onError                = Color.White,
    errorContainer         = Color(0xFFFFDAD6),
    onErrorContainer       = Color(0xFF410002),

    background             = NeutralWarm,
    onBackground           = Neutral800,
    surface                = Color.White,
    onSurface              = Neutral800,
    surfaceVariant         = Color(0xFFEEE9E0),
    onSurfaceVariant       = Neutral600,
    outline                = Color(0xFF79767F),
    outlineVariant         = Color(0xFFCBC8D2),
    scrim                  = Color.Black,
    inverseSurface         = Neutral800,
    inverseOnSurface       = Color(0xFFF1EFF9),
    inversePrimary         = Gold300,
)

val NumerisDarkColorScheme = darkColorScheme(
    primary                = Gold300,
    onPrimary              = Color(0xFF2A1800),
    primaryContainer       = Gold900,
    onPrimaryContainer     = GoldPale,

    secondary              = Periwinkle200,
    onSecondary            = Color(0xFF242E43),
    secondaryContainer     = Color(0xFF3A4559),
    onSecondaryContainer   = Color(0xFFD6E0F8),

    tertiary               = Sage400,
    onTertiary             = Color(0xFF1A3519),
    tertiaryContainer      = Color(0xFF304C2F),
    onTertiaryContainer    = Color(0xFFC3E5BA),

    error                  = Color(0xFFFFB4AB),
    onError                = Color(0xFF690005),
    errorContainer         = Color(0xFF93000A),
    onErrorContainer       = Color(0xFFFFDAD6),

    background             = Ink950,
    onBackground           = Neutral100,
    surface                = Ink900,
    onSurface              = Neutral100,
    surfaceVariant         = Ink800,
    onSurfaceVariant       = Neutral200,
    outline                = Color(0xFF48455A),
    outlineVariant         = Color(0xFF2E2C3A),
    scrim                  = Color.Black,
    inverseSurface         = Neutral100,
    inverseOnSurface       = Neutral800,
    inversePrimary         = Gold700,
)
