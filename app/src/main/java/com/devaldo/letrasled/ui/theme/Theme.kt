package com.devaldo.letrasled.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/**
 * Esquema oscuro de marca. La app es dark-first: es una app de carteles LED,
 * así que el fondo oscuro no es solo estética, es coherencia con el producto.
 */
private val LedDarkColorScheme = darkColorScheme(
    primary = LimeElectric,
    onPrimary = InkBlack,
    primaryContainer = LimeContainer,
    onPrimaryContainer = LimeSoft,
    secondary = VioletNeon,
    onSecondary = InkBlack,
    secondaryContainer = InkSurfaceHighest,
    onSecondaryContainer = TextPrimary,
    tertiary = CyanNeon,
    onTertiary = InkBlack,
    tertiaryContainer = InkSurfaceHigh,
    onTertiaryContainer = TextPrimary,
    background = InkBlack,
    onBackground = TextPrimary,
    surface = InkSurface,
    onSurface = TextPrimary,
    surfaceVariant = InkSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceTint = LimeElectric,
    outline = InkOutlineSoft,
    outlineVariant = InkOutline,
    error = DangerRed,
    onError = InkBlack,
    errorContainer = DangerContainer,
    onErrorContainer = DangerRed,
    scrim = InkBlack
)

/** Radios generosos y consistentes: la firma "suave" del sistema. */
val LedShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun LetrasledTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Sin color dinámico: la identidad de marca debe ser consistente en todo dispositivo.
    val colorScheme = if (darkTheme) LedDarkColorScheme else LedDarkColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = LedShapes,
        content = content
    )
}
