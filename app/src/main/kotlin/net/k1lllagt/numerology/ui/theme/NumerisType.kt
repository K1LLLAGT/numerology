package net.k1lllagt.numerology.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import net.k1lllagt.numerology.R

// ── Font families ─────────────────────────────────────────────────────────────

/**
 * Cormorant Garamond (OFL) — variable font used for display and headlines.
 * Weight axis 100–900 from the single variable-font file.
 */
@OptIn(ExperimentalTextApi::class)
val CormorantGaramond = FontFamily(
    Font(
        R.font.cormorant_garamond,
        weight    = FontWeight.Normal,
        style     = FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        R.font.cormorant_garamond,
        weight    = FontWeight.Medium,
        style     = FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        R.font.cormorant_garamond,
        weight    = FontWeight.SemiBold,
        style     = FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
    Font(
        R.font.cormorant_garamond,
        weight    = FontWeight.Bold,
        style     = FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(700)),
    ),
    Font(
        R.font.cormorant_garamond_italic,
        weight    = FontWeight.Normal,
        style     = FontStyle.Italic,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        R.font.cormorant_garamond_italic,
        weight    = FontWeight.Medium,
        style     = FontStyle.Italic,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
)

/**
 * DM Sans (OFL) — variable font used for body, labels, and UI text.
 */
@OptIn(ExperimentalTextApi::class)
val DMSans = FontFamily(
    Font(
        R.font.dm_sans,
        weight    = FontWeight.Normal,
        style     = FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        R.font.dm_sans,
        weight    = FontWeight.Medium,
        style     = FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        R.font.dm_sans,
        weight    = FontWeight.SemiBold,
        style     = FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
    Font(
        R.font.dm_sans,
        weight    = FontWeight.Bold,
        style     = FontStyle.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(700)),
    ),
    Font(
        R.font.dm_sans_italic,
        weight    = FontWeight.Normal,
        style     = FontStyle.Italic,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
)

// ── Type scale ────────────────────────────────────────────────────────────────

val NumerisTypography = Typography(
    // Hero number on number card
    displayLarge = TextStyle(
        fontFamily   = CormorantGaramond,
        fontWeight   = FontWeight.Normal,
        fontSize     = 96.sp,
        lineHeight   = 96.sp,
        letterSpacing = (-1).sp,
    ),
    // Large number displays (secondary cards)
    displayMedium = TextStyle(
        fontFamily   = CormorantGaramond,
        fontWeight   = FontWeight.Normal,
        fontSize     = 64.sp,
        lineHeight   = 72.sp,
        letterSpacing = (-0.5).sp,
    ),
    displaySmall = TextStyle(
        fontFamily   = CormorantGaramond,
        fontWeight   = FontWeight.Normal,
        fontSize     = 48.sp,
        lineHeight   = 56.sp,
        letterSpacing = 0.sp,
    ),
    // Screen titles, section headings
    headlineLarge = TextStyle(
        fontFamily   = CormorantGaramond,
        fontWeight   = FontWeight.Medium,
        fontSize     = 36.sp,
        lineHeight   = 44.sp,
        letterSpacing = 0.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily   = CormorantGaramond,
        fontWeight   = FontWeight.Medium,
        fontSize     = 28.sp,
        lineHeight   = 36.sp,
        letterSpacing = 0.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily   = CormorantGaramond,
        fontWeight   = FontWeight.Medium,
        fontSize     = 24.sp,
        lineHeight   = 32.sp,
        letterSpacing = 0.sp,
    ),
    // Card headers, expandable section titles
    titleLarge = TextStyle(
        fontFamily   = DMSans,
        fontWeight   = FontWeight.SemiBold,
        fontSize     = 22.sp,
        lineHeight   = 28.sp,
        letterSpacing = 0.sp,
    ),
    titleMedium = TextStyle(
        fontFamily   = DMSans,
        fontWeight   = FontWeight.SemiBold,
        fontSize     = 16.sp,
        lineHeight   = 24.sp,
        letterSpacing = 0.1.sp,
    ),
    titleSmall = TextStyle(
        fontFamily   = DMSans,
        fontWeight   = FontWeight.Medium,
        fontSize     = 14.sp,
        lineHeight   = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    // Reading text, body copy
    bodyLarge = TextStyle(
        fontFamily   = DMSans,
        fontWeight   = FontWeight.Normal,
        fontSize     = 16.sp,
        lineHeight   = 24.sp,
        letterSpacing = 0.15.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily   = DMSans,
        fontWeight   = FontWeight.Normal,
        fontSize     = 14.sp,
        lineHeight   = 20.sp,
        letterSpacing = 0.25.sp,
    ),
    bodySmall = TextStyle(
        fontFamily   = DMSans,
        fontWeight   = FontWeight.Normal,
        fontSize     = 12.sp,
        lineHeight   = 16.sp,
        letterSpacing = 0.4.sp,
    ),
    // Chips, metadata, role labels
    labelLarge = TextStyle(
        fontFamily   = DMSans,
        fontWeight   = FontWeight.Medium,
        fontSize     = 14.sp,
        lineHeight   = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontFamily   = DMSans,
        fontWeight   = FontWeight.Medium,
        fontSize     = 12.sp,
        lineHeight   = 16.sp,
        letterSpacing = 0.5.sp,
    ),
    labelSmall = TextStyle(
        fontFamily   = DMSans,
        fontWeight   = FontWeight.Medium,
        fontSize     = 11.sp,
        lineHeight   = 16.sp,
        letterSpacing = 0.5.sp,
    ),
)
