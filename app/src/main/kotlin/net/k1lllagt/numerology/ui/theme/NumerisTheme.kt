package net.k1lllagt.numerology.ui.theme

import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// ── Theme enum ────────────────────────────────────────────────────────────────

enum class AppTheme { SYSTEM, LIGHT, DARK }

// ── Reduce-motion ─────────────────────────────────────────────────────────────

val LocalReduceMotion = compositionLocalOf { false }

@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    ) == 0f
}

// ── Main theme ────────────────────────────────────────────────────────────────

@Composable
fun NumerisTheme(
    theme: AppTheme = AppTheme.SYSTEM,
    // Dynamic colour is intentionally off: our gold palette is brand-defining.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = when (theme) {
        AppTheme.DARK   -> true
        AppTheme.LIGHT  -> false
        AppTheme.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        dark  -> NumerisDarkColorScheme
        else  -> NumerisLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = NumerisTypography,
        shapes      = NumerisShapes,
        content     = content,
    )
}

// ── Shapes ────────────────────────────────────────────────────────────────────

val NumerisShapes = Shapes(
    // Extra-small: chips, small buttons
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
    // Small: input fields
    small      = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    // Medium: cards, dialogs
    medium     = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    // Large: bottom sheets, expanded cards
    large      = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
    // Extra-large: hero cards
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
)
