package com.devaldo.letrasled.model

import java.util.UUID

enum class ScrollDirection(val key: String, val displayName: String) {
    RIGHT_TO_LEFT("RTL", "Derecha ➔ Izquierda"),
    LEFT_TO_RIGHT("LTR", "Izquierda ➔ Derecha"),
    BOTTOM_TO_TOP("BTT", "Abajo ➔ Arriba"),
    TOP_TO_BOTTOM("TTB", "Arriba ➔ Abajo")
}

data class LedMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val colorValue: Long, // ARGB color as Long
    val isScrolling: Boolean,
    val speed: Float, // 1.0f to 10.0f
    val scrollDirection: String = "RTL" // "RTL", "LTR", "BTT", "TTB"
)
