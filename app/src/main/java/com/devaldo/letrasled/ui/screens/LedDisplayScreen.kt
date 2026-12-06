package com.devaldo.letrasled.ui.screens

import android.app.Activity
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devaldo.letrasled.model.LedMessage
import com.devaldo.letrasled.model.ScrollDirection
import com.devaldo.letrasled.ui.components.GlassIconButton
import com.devaldo.letrasled.ui.components.ledDotMatrix
import com.devaldo.letrasled.ui.theme.EyebrowStyle
import com.devaldo.letrasled.ui.theme.LedDisplayFamily
import com.devaldo.letrasled.ui.theme.TextMuted
import kotlinx.coroutines.delay

@Composable
fun LedDisplayScreen(
    message: LedMessage,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var isPaused by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }

    // Mantiene la pantalla encendida y oculta las barras del sistema.
    DisposableEffect(Unit) {
        val activity = context as? Activity
        val window = activity?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window?.let {
            val controller = it.insetsController
            controller?.hide(WindowInsets.Type.systemBars())
            controller?.systemBarsBehavior =
                WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window?.let {
                it.insetsController?.show(WindowInsets.Type.systemBars())
            }
        }
    }

    // Los controles se ocultan solos para no interrumpir el cartel.
    LaunchedEffect(showControls, isPaused) {
        if (showControls) {
            delay(3200L)
            showControls = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { showControls = !showControls }
            ),
        contentAlignment = Alignment.Center
    ) {
        // Rejilla de LEDs apagados: da textura de panel físico.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .ledDotMatrix(Color.White.copy(alpha = 0.045f), dotSize = 2.dp, spacing = 12.dp)
        )

        if (message.isScrolling) {
            ScrollingLedContent(message = message, isPaused = isPaused)
        } else {
            SingleScreenLedContent(message = message)
        }

        // --- Controles superpuestos ---
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Salir",
                    onClick = onBack,
                    tint = Color.White
                )
                if (message.isScrolling) {
                    GlassIconButton(
                        icon = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (isPaused) "Reanudar" else "Pausar",
                        onClick = { isPaused = !isPaused },
                        tint = Color.White
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier
                    .padding(bottom = 28.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isPaused) "EN PAUSA" else if (message.isScrolling) "EN VIVO" else "FIJO",
                    style = EyebrowStyle.copy(fontSize = 9.sp),
                    color = Color(message.colorValue)
                )
                Box(
                    modifier = Modifier
                        .size(3.dp)
                        .background(Color.White.copy(alpha = 0.3f), CircleShape)
                )
                Text(
                    text = "TOCA PARA LOS CONTROLES",
                    style = EyebrowStyle.copy(fontSize = 9.sp),
                    color = TextMuted
                )
            }
        }
    }
}

/* ------------------------------------------------------- Contenido deslizante */

@Composable
fun ScrollingLedContent(message: LedMessage, isPaused: Boolean = false) {
    val textColor = Color(message.colorValue)
    val durationMillis = (16000 / message.speed).toInt().coerceIn(2000, 40000)
    val isVertical = message.scrollDirection == ScrollDirection.BOTTOM_TO_TOP.key ||
        message.scrollDirection == ScrollDirection.TOP_TO_BOTTOM.key

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        // Tamaño de letra: proporcional a la altura (~32%) pero acotado por el ancho
        // para que nunca queden menos de ~4 caracteres visibles a lo ancho.
        // Se convierte a sp compensando el escalado de fuente del sistema, de modo
        // que el cartel no cambia de tamaño si el usuario agranda la letra del teléfono.
        val fontSizeDp = minOf(
            maxHeight.value * 0.32f,
            maxWidth.value / 4.2f
        ).coerceIn(24f, 160f)
        val fontSize = with(LocalDensity.current) { fontSizeDp.dp.toSp() }

        val style = remember(textColor, fontSize) {
            TextStyle(
                fontFamily = LedDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                color = textColor,
                shadow = Shadow(color = textColor.copy(alpha = 0.9f), blurRadius = 38f)
            )
        }

        val measurer = rememberTextMeasurer()
        val measured = remember(message.text, style, isVertical, constraints.maxWidth) {
            measurer.measure(
                text = message.text,
                style = style,
                maxLines = if (isVertical) Int.MAX_VALUE else 1,
                softWrap = isVertical,
                constraints = Constraints(
                    maxWidth = if (isVertical) constraints.maxWidth else Constraints.Infinity
                )
            )
        }
        val textWidth = measured.size.width.toFloat()
        val textHeight = measured.size.height.toFloat()

        val density = LocalDensity.current
        val textWidthDp = with(density) { textWidth.toDp() }

        val transition = rememberInfiniteTransition(label = "scrolling")
        val progress by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMillis, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "scrollProgress"
        )

        // Al pausar, congelamos el progreso alcanzado sin mutar estado en composición.
        var pausedProgress by remember { mutableStateOf(0f) }
        LaunchedEffect(isPaused) {
            if (isPaused) pausedProgress = progress
        }
        val p = if (isPaused) pausedProgress else progress

        val positionModifier = when (message.scrollDirection) {
            ScrollDirection.BOTTOM_TO_TOP.key -> {
                val travel = heightPx + textHeight + 60f
                Modifier.graphicsLayer { translationY = heightPx + 30f - p * travel }
            }
            ScrollDirection.TOP_TO_BOTTOM.key -> {
                val travel = heightPx + textHeight + 60f
                Modifier.graphicsLayer { translationY = -textHeight - 30f + p * travel }
            }
            ScrollDirection.LEFT_TO_RIGHT.key -> {
                val travel = widthPx + textWidth + 80f
                Modifier.graphicsLayer { translationX = -textWidth - 40f + p * travel }
            }
            else -> {
                val travel = widthPx + textWidth + 80f
                Modifier.graphicsLayer { translationX = widthPx + 40f - p * travel }
            }
        }

        Text(
            text = message.text,
            style = style,
            maxLines = if (isVertical) Int.MAX_VALUE else 1,
            softWrap = isVertical,
            textAlign = if (isVertical) TextAlign.Center else TextAlign.Start,
            modifier = Modifier
                // requiredWidth ignora las restricciones del padre: el texto debe
                // desbordar el ancho de pantalla para poder deslizarse completo.
                .then(
                    if (isVertical) Modifier.width(maxWidth)
                    else Modifier.requiredWidth(textWidthDp)
                )
                .then(positionModifier)
                .padding(horizontal = if (isVertical) 24.dp else 0.dp)
        )
    }
}

/* --------------------------------------------------------- Contenido estático */

@Composable
fun SingleScreenLedContent(message: LedMessage) {
    val textColor = Color(message.colorValue)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        val longestWord = message.text.split(" ").maxOfOrNull { it.length }?.coerceAtLeast(1) ?: 1
        val byChars = maxWidth.value / (message.text.length.coerceAtLeast(1) * 0.56f)
        val byWord = maxWidth.value / (longestWord * 0.62f)
        val fontSize = minOf(byChars, byWord, maxHeight.value * 0.7f).coerceIn(28f, 280f).sp

        Text(
            text = message.text,
            color = textColor,
            fontFamily = LedDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            textAlign = TextAlign.Center,
            style = TextStyle(
                shadow = Shadow(
                    color = textColor.copy(alpha = 0.9f),
                    offset = androidx.compose.ui.geometry.Offset.Zero,
                    blurRadius = 40f
                )
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
