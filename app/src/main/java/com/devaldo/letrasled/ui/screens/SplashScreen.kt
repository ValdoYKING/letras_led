package com.devaldo.letrasled.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.devaldo.letrasled.R
import com.devaldo.letrasled.ui.components.GradientAccentBar
import com.devaldo.letrasled.ui.components.ledDotMatrix
import com.devaldo.letrasled.ui.theme.CyanNeon
import com.devaldo.letrasled.ui.theme.EyebrowStyle
import com.devaldo.letrasled.ui.theme.InkBlack
import com.devaldo.letrasled.ui.theme.LimeElectric
import com.devaldo.letrasled.ui.theme.TextMuted
import com.devaldo.letrasled.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * Splash de marca. Arranca desde el icono del panel LED y va "encendiendo"
 * el logotipo y el wordmark, para empalmar con la splash nativa del sistema
 * sin salto visual.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.78f) }
    val glowAlpha = remember { Animatable(0f) }
    val gridAlpha = remember { Animatable(0f) }
    val wordAlpha = remember { Animatable(0f) }
    val wordOffset = remember { Animatable(16f) }
    val curtain = remember { Animatable(0f) }

    // Pulso continuo del halo detrás del logotipo.
    val pulse = rememberInfiniteTransition(label = "splashPulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    LaunchedEffect(Unit) {
        launch { gridAlpha.animateTo(1f, tween(500)) }
        launch { glowAlpha.animateTo(1f, tween(700)) }
        launch { logoAlpha.animateTo(1f, tween(420)) }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        delay(300.milliseconds)
        launch { wordAlpha.animateTo(1f, tween(420)) }
        launch { wordOffset.animateTo(0f, tween(420, easing = FastOutSlowInEasing)) }

        delay(1050.milliseconds)
        curtain.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkBlack)
            .alpha(1f - curtain.value),
        contentAlignment = Alignment.Center
    ) {
        // Retícula de panel LED que se enciende primero.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(gridAlpha.value)
                .ledDotMatrix(
                    TextMuted.copy(alpha = 0.18f),
                    dotSize = 1.5.dp,
                    spacing = 20.dp
                )
        )

        // Halo radial de acento.
        Box(
            modifier = Modifier
                .size(320.dp)
                .scale(pulseScale)
                .alpha(glowAlpha.value * 0.55f)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            LimeElectric.copy(alpha = 0.30f),
                            CyanNeon.copy(alpha = 0.10f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_splash_logo),
                contentDescription = null,
                modifier = Modifier
                    .size(132.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            )

            Spacer(modifier = Modifier.height(30.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(wordAlpha.value)
                    .offset(y = wordOffset.value.dp)
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "LETRAS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = "LED",
                        style = MaterialTheme.typography.headlineMedium,
                        color = LimeElectric
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                GradientAccentBar(modifier = Modifier.width(58.dp))
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "TU CARTEL DIGITAL",
                    style = EyebrowStyle,
                    color = TextMuted
                )
            }
        }
    }
}
