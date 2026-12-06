package com.devaldo.letrasled.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devaldo.letrasled.ui.theme.CyanNeon
import com.devaldo.letrasled.ui.theme.EyebrowStyle
import com.devaldo.letrasled.ui.theme.InkBlack
import com.devaldo.letrasled.ui.theme.InkOutline
import com.devaldo.letrasled.ui.theme.InkSurfaceHigh
import com.devaldo.letrasled.ui.theme.LedDisplayFamily
import com.devaldo.letrasled.ui.theme.LimeElectric
import com.devaldo.letrasled.ui.theme.TextMuted
import com.devaldo.letrasled.ui.theme.TextSecondary
import com.devaldo.letrasled.ui.theme.VioletNeon

/**
 * Retícula de puntos tipo panel LED. Es el "sello" visual de la app:
 * aparece en previews, headers y fondos para recordar que esto es un cartel LED.
 */
fun Modifier.ledDotMatrix(
    dotColor: Color,
    dotSize: Dp = 1.5.dp,
    spacing: Dp = 9.dp,
    glow: Boolean = false
): Modifier = this.drawWithCache {
    val step = spacing.toPx()
    val radius = dotSize.toPx() / 2f
    val glowRadius = radius * 2.6f
    onDrawBehind {
        var y = step / 2f
        while (y < size.height) {
            var x = step / 2f
            while (x < size.width) {
                if (glow) {
                    drawCircle(dotColor.copy(alpha = 0.18f), glowRadius, Offset(x, y))
                }
                drawCircle(dotColor, radius, Offset(x, y))
                x += step
            }
            y += step
        }
    }
}

/** Fondo con viñeta radial + retícula de puntos. Usado en pantallas principales. */
@Composable
fun BoxScopeBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(InkSurfaceHigh, InkBlack),
                    center = Offset(size.width * 0.5f, size.height * 0.05f),
                    radius = size.height * 0.85f
                )
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .ledDotMatrix(TextMuted.copy(alpha = 0.16f), spacing = 22.dp, dotSize = 1.dp)
        )
        content()
    }
}

/** Etiqueta de sección en mayúsculas con una barrita de acento. Recurso de marca. */
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = LimeElectric
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 13.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Text(
            text = text.uppercase(),
            style = EyebrowStyle,
            color = TextSecondary
        )
    }
}

/** Botón principal con gradiente lima→cian y texto oscuro. Firma de la app. */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    height: Dp = 54.dp
) {
    val alpha = if (enabled) 1f else 0.35f
    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        LimeElectric.copy(alpha = alpha),
                        CyanNeon.copy(alpha = alpha)
                    )
                )
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = InkBlack.copy(alpha = alpha),
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = InkBlack.copy(alpha = alpha)
            )
        }
    }
}

/** Botón secundario: solo contorno sutil sobre superficie. */
@Composable
fun OutlinePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 54.dp
) {
    Surface(
        modifier = modifier.height(height),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, if (enabled) InkOutline else InkOutline.copy(alpha = 0.4f)),
        onClick = onClick,
        enabled = enabled
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            val tint = if (enabled) TextSecondary else TextMuted
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = tint
            )
        }
    }
}

/**
 * Chip de opción propio: pastilla con borde que se enciende en lima al seleccionarse.
 * Reemplaza al FilterChip default para dar identidad.
 */
@Composable
fun LedOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = LimeElectric
) {
    val bg by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.14f) else InkSurfaceHigh,
        animationSpec = tween(180),
        label = "chipBg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) accent else InkOutline,
        animationSpec = tween(180),
        label = "chipBorder"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) accent else TextSecondary,
        animationSpec = tween(180),
        label = "chipText"
    )

    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.5.dp, border, RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = textColor
        )
    }
}

/**
 * Vista previa del mensaje LED: caja negra con retícula de puntos y texto con glow.
 * Es el corazón de la identidad visual en listas y editor.
 */
@Composable
fun LedPreviewBox(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 20.sp,
    maxLines: Int = 1,
    shape: Shape = RoundedCornerShape(14.dp),
    showGlow: Boolean = true,
    dotAlpha: Float = 0.10f,
    dotSpacing: Dp = 7.dp
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(InkBlack)
            .border(1.dp, InkOutline, shape),
        contentAlignment = Alignment.Center
    ) {
        // Retícula apagada (los LEDs que están "off")
        Box(
            modifier = Modifier
                .fillMaxSize()
                .ledDotMatrix(color.copy(alpha = dotAlpha), dotSize = 1.5.dp, spacing = dotSpacing)
        )
        if (showGlow) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(color.copy(alpha = 0.16f), Color.Transparent),
                            radius = 380f
                        )
                    )
            )
        }
        Text(
            text = text.ifBlank { "· · ·" },
            color = color,
            fontFamily = LedDisplayFamily,
            fontWeight = FontWeight.Bold,
            style = TextStyle(
                fontSize = fontSize,
                letterSpacing = 1.sp,
                shadow = if (showGlow) {
                    Shadow(color = color.copy(alpha = 0.9f), blurRadius = 18f)
                } else null
            ),
            maxLines = maxLines,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp)
        )
    }
}

/** Tag pequeña tipo "píldora" para metadatos (velocidad, dirección, modo). */
@Composable
fun MetaTag(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = VioletNeon,
    icon: ImageVector? = null
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accent.copy(alpha = 0.12f))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(11.dp)
            )
        }
        Text(
            text = text,
            style = EyebrowStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize),
            color = accent
        )
    }
}

/** Botón circular de icono con fondo translúcido (para overlays sobre el LED). */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = TextSecondary,
    size: Dp = 44.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size * 0.45f)
        )
    }
}

/** Barra de acento degradada usada bajo headers y separadores. */
@Composable
fun GradientAccentBar(modifier: Modifier = Modifier, height: Dp = 3.dp) {
    Box(
        modifier = modifier
            .height(height)
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    listOf(LimeElectric, CyanNeon, VioletNeon)
                )
            )
    )
}

