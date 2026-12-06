package com.devaldo.letrasled.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devaldo.letrasled.model.LedMessage
import com.devaldo.letrasled.model.ScrollDirection
import com.devaldo.letrasled.ui.components.BoxScopeBackground
import com.devaldo.letrasled.ui.components.GradientButton
import com.devaldo.letrasled.ui.components.LedOptionChip
import com.devaldo.letrasled.ui.components.OutlinePillButton
import com.devaldo.letrasled.ui.components.SectionLabel
import com.devaldo.letrasled.ui.components.ledDotMatrix
import com.devaldo.letrasled.ui.theme.CyanNeon
import com.devaldo.letrasled.ui.theme.EyebrowStyle
import com.devaldo.letrasled.ui.theme.InkBlack
import com.devaldo.letrasled.ui.theme.InkOutline
import com.devaldo.letrasled.ui.theme.InkSurface
import com.devaldo.letrasled.ui.theme.InkSurfaceHigh
import com.devaldo.letrasled.ui.theme.LedDisplayFamily
import com.devaldo.letrasled.ui.theme.LedPresetColors
import com.devaldo.letrasled.ui.theme.LimeElectric
import com.devaldo.letrasled.ui.theme.TextMuted
import com.devaldo.letrasled.ui.theme.TextPrimary
import com.devaldo.letrasled.ui.theme.VioletNeon
import java.util.Locale
import java.util.UUID

@Composable
fun MessageEditorScreen(
    messageToEdit: LedMessage?,
    onBack: () -> Unit,
    onSave: (LedMessage) -> Unit,
    onSaveAndPlay: (LedMessage) -> Unit
) {
    var text by remember { mutableStateOf(messageToEdit?.text ?: "") }
    var colorValue by remember { mutableStateOf(messageToEdit?.colorValue ?: 0xFFFF2D2D) }
    var isScrolling by remember { mutableStateOf(messageToEdit?.isScrolling ?: true) }
    var speed by remember { mutableStateOf(messageToEdit?.speed ?: 5.0f) }
    var scrollDirection by remember {
        mutableStateOf(messageToEdit?.scrollDirection ?: ScrollDirection.RIGHT_TO_LEFT.key)
    }

    val scrollState = rememberScrollState()
    val canSubmit = text.isNotBlank()

    fun buildMessage(): LedMessage = LedMessage(
        id = messageToEdit?.id ?: UUID.randomUUID().toString(),
        text = text.trim(),
        colorValue = colorValue,
        isScrolling = isScrolling,
        speed = speed,
        scrollDirection = if (isScrolling) scrollDirection else ScrollDirection.RIGHT_TO_LEFT.key
    )

    BoxScopeBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                EditorHeader(
                    isEditing = messageToEdit != null,
                    onBack = onBack
                )
            },
            bottomBar = {
                EditorBottomBar(
                    canSubmit = canSubmit,
                    onSave = { if (canSubmit) onSave(buildMessage()) },
                    onSaveAndPlay = { if (canSubmit) onSaveAndPlay(buildMessage()) }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp)
            ) {
                LivePreview(
                    text = text,
                    color = Color(colorValue),
                    isScrolling = isScrolling,
                    speed = speed,
                    direction = scrollDirection
                )

                Spacer(modifier = Modifier.height(28.dp))
                SectionLabel(text = "Tu mensaje")
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 120) text = it },
                    placeholder = {
                        Text(
                            text = "Escribe algo que se lea desde lejos…",
                            color = TextMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(18.dp),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LimeElectric,
                        unfocusedBorderColor = InkOutline,
                        focusedContainerColor = InkSurface,
                        unfocusedContainerColor = InkSurface,
                        cursorColor = LimeElectric
                    ),
                    supportingText = {
                        Text(
                            text = "${text.length}/120",
                            style = EyebrowStyle.copy(fontSize = 10.sp),
                            color = if (text.length >= 110) LimeElectric else TextMuted
                        )
                    }
                )

                Spacer(modifier = Modifier.height(22.dp))
                SectionLabel(text = "Color", accent = Color(colorValue))
                Spacer(modifier = Modifier.height(14.dp))
                ColorSwatchGrid(
                    selected = colorValue,
                    onSelect = { colorValue = it }
                )

                Spacer(modifier = Modifier.height(26.dp))
                SectionLabel(text = "Modo", accent = VioletNeon)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LedOptionChip(
                        label = "DESLIZANDO",
                        selected = isScrolling,
                        onClick = { isScrolling = true },
                        modifier = Modifier.weight(1f)
                    )
                    LedOptionChip(
                        label = "FIJO",
                        selected = !isScrolling,
                        onClick = { isScrolling = false },
                        modifier = Modifier.weight(1f),
                        accent = CyanNeon
                    )
                }

                if (isScrolling) {
                    Spacer(modifier = Modifier.height(26.dp))
                    SectionLabel(text = "Dirección", accent = CyanNeon)
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LedOptionChip(
                                label = "◀  IZQUIERDA",
                                selected = scrollDirection == ScrollDirection.RIGHT_TO_LEFT.key,
                                onClick = { scrollDirection = ScrollDirection.RIGHT_TO_LEFT.key },
                                modifier = Modifier.weight(1f),
                                accent = CyanNeon
                            )
                            LedOptionChip(
                                label = "DERECHA  ▶",
                                selected = scrollDirection == ScrollDirection.LEFT_TO_RIGHT.key,
                                onClick = { scrollDirection = ScrollDirection.LEFT_TO_RIGHT.key },
                                modifier = Modifier.weight(1f),
                                accent = CyanNeon
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LedOptionChip(
                                label = "▲  ARRIBA",
                                selected = scrollDirection == ScrollDirection.BOTTOM_TO_TOP.key,
                                onClick = { scrollDirection = ScrollDirection.BOTTOM_TO_TOP.key },
                                modifier = Modifier.weight(1f),
                                accent = CyanNeon
                            )
                            LedOptionChip(
                                label = "▼  ABAJO",
                                selected = scrollDirection == ScrollDirection.TOP_TO_BOTTOM.key,
                                onClick = { scrollDirection = ScrollDirection.TOP_TO_BOTTOM.key },
                                modifier = Modifier.weight(1f),
                                accent = CyanNeon
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(26.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionLabel(
                            text = "Velocidad",
                            accent = LimeElectric,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = String.format(Locale.US, "%.1fx", speed),
                            style = MaterialTheme.typography.titleMedium,
                            color = LimeElectric
                        )
                    }
                    Slider(
                        value = speed,
                        onValueChange = { speed = it },
                        valueRange = 1.0f..10.0f,
                        steps = 17,
                        colors = SliderDefaults.colors(
                            thumbColor = LimeElectric,
                            activeTrackColor = LimeElectric,
                            inactiveTrackColor = InkOutline,
                            activeTickColor = InkBlack,
                            inactiveTickColor = TextMuted
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "LENTO",
                            style = EyebrowStyle.copy(fontSize = 9.sp),
                            color = TextMuted
                        )
                        Text(
                            text = "RÁPIDO",
                            style = EyebrowStyle.copy(fontSize = 9.sp),
                            color = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))
            }
        }
    }
}

/* ---------------------------------------------------------------- Header */

@Composable
private fun EditorHeader(isEditing: Boolean, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 16.dp, end = 20.dp, top = 10.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(InkSurfaceHigh)
                .border(1.dp, InkOutline, CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ArrowBack,
                contentDescription = "Regresar",
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            SectionLabel(
                text = if (isEditing) "Editar" else "Crear",
                accent = if (isEditing) VioletNeon else LimeElectric
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = if (isEditing) "Ajusta tu cartel" else "Nuevo cartel",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
        }
    }
}

/* ------------------------------------------------------------ Live preview */

@Composable
private fun LivePreview(
    text: String,
    color: Color,
    isScrolling: Boolean,
    speed: Float,
    direction: String
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(InkBlack)
            .border(1.5.dp, InkOutline, RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .ledDotMatrix(color.copy(alpha = 0.13f), dotSize = 1.5.dp, spacing = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(color.copy(alpha = 0.14f), Color.Transparent),
                        radius = 620f
                    )
                )
        )

        // Etiqueta de estado en la esquina
        Text(
            text = if (isScrolling) "PREVIEW · LIVE" else "PREVIEW · FIJO",
            style = EyebrowStyle.copy(fontSize = 9.sp),
            color = color.copy(alpha = 0.75f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        )

        val previewText = text.ifBlank { "TU CARTEL AQUÍ" }

        val baseStyle = remember(color) {
            TextStyle(
                fontFamily = LedDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 46.sp,
                color = color,
                shadow = Shadow(color = color.copy(alpha = 0.9f), blurRadius = 26f)
            )
        }

        // Medimos el texto una vez para poder calcular el recorrido de la animación.
        val measurer = rememberTextMeasurer()
        val measured = remember(previewText, baseStyle, isScrolling, constraints.maxWidth) {
            measurer.measure(
                text = previewText,
                style = baseStyle,
                maxLines = if (isScrolling) 1 else 2,
                softWrap = !isScrolling,
                constraints = Constraints(
                    maxWidth = if (isScrolling) Constraints.Infinity else constraints.maxWidth
                )
            )
        }
        val textWidth = measured.size.width.toFloat()
        val textHeight = measured.size.height.toFloat()

        val density = LocalDensity.current
        val textWidthDp = with(density) { textWidth.toDp() }

        val transition = rememberInfiniteTransition(label = "preview")
        val progress by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = (16000 / speed).toInt().coerceIn(2200, 20000),
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "previewProgress"
        )

        val positionModifier = when {
            !isScrolling -> Modifier
            direction == ScrollDirection.BOTTOM_TO_TOP.key ||
                direction == ScrollDirection.TOP_TO_BOTTOM.key -> {
                val travel = heightPx + textHeight + 40f
                val y = if (direction == ScrollDirection.TOP_TO_BOTTOM.key) {
                    -textHeight - 20f + progress * travel
                } else {
                    heightPx + 20f - progress * travel
                }
                Modifier.graphicsLayer { translationY = y }
            }
            else -> {
                val travel = widthPx + textWidth + 60f
                val x = if (direction == ScrollDirection.LEFT_TO_RIGHT.key) {
                    -textWidth - 30f + progress * travel
                } else {
                    widthPx + 30f - progress * travel
                }
                Modifier.graphicsLayer { translationX = x }
            }
        }

        Text(
            text = previewText,
            style = baseStyle.copy(
                color = if (text.isBlank()) color.copy(alpha = 0.32f) else color,
                textAlign = TextAlign.Center
            ),
            maxLines = if (isScrolling) 1 else 2,
            softWrap = !isScrolling,
            modifier = Modifier
                // requiredWidth ignora las restricciones del padre: si el texto es
                // más ancho que la caja, debe desbordar (y deslizarse), no recortarse.
                .then(
                    if (isScrolling) Modifier.requiredWidth(textWidthDp)
                    else Modifier.fillMaxWidth()
                )
                .then(positionModifier)
        )
    }
}

/* ---------------------------------------------------------- Color swatches */

@Composable
private fun ColorSwatchGrid(
    selected: Long,
    onSelect: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LedPresetColors.chunked(5).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { (value, name) ->
                    ColorSwatch(
                        color = Color(value),
                        name = name,
                        isSelected = selected == value,
                        onClick = { onSelect(value) },
                        modifier = Modifier.weight(1f)
                    )
                }
                // Rellena la fila incompleta para mantener el ritmo de la cuadrícula
                repeat(5 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ColorSwatch(
    color: Color,
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ringColor by animateColorAsState(
        targetValue = if (isSelected) color else InkOutline,
        animationSpec = tween(170),
        label = "swatchRing"
    )

    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (isSelected) color.copy(alpha = 0.18f) else Color.Transparent)
                .border(2.dp, ringColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.Black.copy(alpha = 0.75f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = name,
            style = EyebrowStyle.copy(fontSize = 8.sp, letterSpacing = 0.6.sp),
            color = if (isSelected) color else TextMuted
        )
    }
}

/* ----------------------------------------------------------- Bottom actions */

@Composable
private fun EditorBottomBar(
    canSubmit: Boolean,
    onSave: () -> Unit,
    onSaveAndPlay: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, InkSurface)
                )
            )
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 20.dp)
    ) {
        GradientButton(
            text = "Mostrar ahora",
            icon = Icons.Rounded.PlayArrow,
            enabled = canSubmit,
            onClick = onSaveAndPlay,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinePillButton(
            text = "Guardar",
            icon = if (canSubmit) Icons.Rounded.Save else Icons.Rounded.AutoAwesome,
            enabled = canSubmit,
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            height = 48.dp
        )
    }
}
