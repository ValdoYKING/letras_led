package com.devaldo.letrasled.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Palette "Bold & Geek Moderno" — Letras LED
 * Base oscura profunda + acento lima eléctrico + soportes violeta/cian para gradientes.
 */

// Acento principal
val LimeElectric = Color(0xFFC8FF3E)
val LimeSoft = Color(0xFFE4FF9B)

// Contenedor del acento (chips activos, fondos suaves lima)
val LimeContainer = Color(0xFF232B12)

// Acentos secundarios (gradientes y detalles)
val VioletNeon = Color(0xFF8B7CFF)
val CyanNeon = Color(0xFF4DE8E0)

// Superficies (dark-first)
val InkBlack = Color(0xFF08090B)
val InkSurface = Color(0xFF111318)
val InkSurfaceHigh = Color(0xFF181B22)
val InkSurfaceHighest = Color(0xFF21252E)
val InkOutline = Color(0xFF2E333E)
val InkOutlineSoft = Color(0xFF3C424F)

// Texto
val TextPrimary = Color(0xFFF2F4F7)
val TextSecondary = Color(0xFF9BA3B4)
val TextMuted = Color(0xFF646C7D)

// Estado
val DangerRed = Color(0xFFFF4D5E)
val DangerContainer = Color(0xFF3A1220)

/**
 * Colores LED disponibles para los mensajes, en el orden en que se muestran.
 * Se guardan como Long ARGB porque es el formato del modelo de datos.
 */
val LedPresetColors: List<Pair<Long, String>> = listOf(
    0xFFFF2D2D to "Rojo",
    0xFFFF8A2D to "Naranja",
    0xFFFFE02D to "Amarillo",
    0xFFB6FF2D to "Lima",
    0xFF2DFF6E to "Verde",
    0xFF2DF0FF to "Cian",
    0xFF3D7BFF to "Azul",
    0xFFFF2DE0 to "Magenta",
    0xFFF5F7FF to "Blanco"
)
