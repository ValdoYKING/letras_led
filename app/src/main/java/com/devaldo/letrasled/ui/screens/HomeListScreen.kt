package com.devaldo.letrasled.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devaldo.letrasled.model.LedMessage
import com.devaldo.letrasled.model.ScrollDirection
import com.devaldo.letrasled.ui.components.BoxScopeBackground
import com.devaldo.letrasled.ui.components.GradientAccentBar
import com.devaldo.letrasled.ui.components.GradientButton
import com.devaldo.letrasled.ui.components.LedPreviewBox
import com.devaldo.letrasled.ui.components.MetaTag
import com.devaldo.letrasled.ui.components.SectionLabel
import com.devaldo.letrasled.ui.components.ledDotMatrix
import com.devaldo.letrasled.ui.theme.CyanNeon
import com.devaldo.letrasled.ui.theme.EyebrowStyle
import com.devaldo.letrasled.ui.theme.InkBlack
import com.devaldo.letrasled.ui.theme.InkOutline
import com.devaldo.letrasled.ui.theme.InkSurface
import com.devaldo.letrasled.ui.theme.InkSurfaceHigh
import com.devaldo.letrasled.ui.theme.LimeContainer
import com.devaldo.letrasled.ui.theme.LimeElectric
import com.devaldo.letrasled.ui.theme.TextMuted
import com.devaldo.letrasled.ui.theme.TextPrimary
import com.devaldo.letrasled.ui.theme.TextSecondary
import com.devaldo.letrasled.ui.theme.VioletNeon

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeListScreen(
    messages: List<LedMessage>,
    onNewMessage: () -> Unit,
    onEditMessage: (LedMessage) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onDeleteMultiple: (List<String>) -> Unit,
    onPlayMessage: (LedMessage) -> Unit
) {
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    val isSelectionMode = selectedIds.isNotEmpty()

    BoxScopeBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                HomeHeader(
                    count = messages.size,
                    isSelectionMode = isSelectionMode,
                    selectedCount = selectedIds.size,
                    onCancelSelection = { selectedIds = emptySet() },
                    onDeleteSelected = {
                        onDeleteMultiple(selectedIds.toList())
                        selectedIds = emptySet()
                    }
                )
            },
            floatingActionButton = {
                if (!isSelectionMode) {
                    NewMessageFab(onClick = onNewMessage)
                }
            }
        ) { padding ->
            if (messages.isEmpty()) {
                EmptyMessagesState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    onCreate = onNewMessage
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(messages, key = { it.id }) { message ->
                        val isSelected = selectedIds.contains(message.id)

                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { dismissValue ->
                                if (dismissValue != SwipeToDismissBoxValue.Settled) {
                                    onDeleteMessage(message.id)
                                    true
                                } else false
                            }
                        )

                        SwipeToDismissBox(
                            state = dismissState,
                            backgroundContent = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(MaterialTheme.colorScheme.errorContainer)
                                        .padding(horizontal = 24.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "ELIMINAR",
                                            style = EyebrowStyle,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        ) {
                            MessageCard(
                                message = message,
                                isSelected = isSelected,
                                isSelectionMode = isSelectionMode,
                                onClick = {
                                    if (isSelectionMode) {
                                        selectedIds = if (isSelected) {
                                            selectedIds - message.id
                                        } else {
                                            selectedIds + message.id
                                        }
                                    } else {
                                        onEditMessage(message)
                                    }
                                },
                                onLongClick = {
                                    selectedIds = selectedIds + message.id
                                },
                                onPlay = { onPlayMessage(message) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ---------------------------------------------------------------- Header */

@Composable
private fun HomeHeader(
    count: Int,
    isSelectionMode: Boolean,
    selectedCount: Int,
    onCancelSelection: () -> Unit,
    onDeleteSelected: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 18.dp)
    ) {
        if (isSelectionMode) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SelectionCircleButton(
                    icon = Icons.Rounded.Close,
                    description = "Cancelar selección",
                    tint = TextPrimary,
                    onClick = onCancelSelection
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    SectionLabel(text = "Modo selección", accent = CyanNeon)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (selectedCount == 1) "1 mensaje" else "$selectedCount mensajes",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                }
                SelectionCircleButton(
                    icon = Icons.Rounded.DeleteOutline,
                    description = "Eliminar seleccionados",
                    tint = MaterialTheme.colorScheme.error,
                    onClick = onDeleteSelected
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionLabel(text = "Tu cartel digital")
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "LETRAS",
                            style = MaterialTheme.typography.displaySmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "LED",
                            style = MaterialTheme.typography.displaySmall,
                            color = LimeElectric
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    GradientAccentBar(modifier = Modifier.width(78.dp))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(InkSurfaceHigh)
                        .border(1.dp, InkOutline, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$count",
                            style = MaterialTheme.typography.titleLarge,
                            color = LimeElectric
                        )
                        Text(
                            text = if (count == 1) "CARTEL" else "CARTELES",
                            style = EyebrowStyle.copy(fontSize = 9.sp),
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectionCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(InkSurfaceHigh)
            .border(1.dp, InkOutline, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

/* ------------------------------------------------------------------- FAB */

@Composable
private fun NewMessageFab(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = tween(130),
        label = "fabScale"
    )

    Row(
        modifier = Modifier
            .scale(scale)
            .height(58.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(listOf(LimeElectric, CyanNeon)))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = InkBlack,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = "Nuevo",
            style = MaterialTheme.typography.labelLarge,
            color = InkBlack
        )
    }
}

/* ------------------------------------------------------------ Empty state */

@Composable
private fun EmptyMessagesState(
    modifier: Modifier = Modifier,
    onCreate: () -> Unit
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(InkBlack)
                .border(1.dp, InkOutline, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .ledDotMatrix(LimeElectric.copy(alpha = 0.22f), dotSize = 2.dp, spacing = 11.dp)
            )
            Text(
                text = "· · ·",
                style = MaterialTheme.typography.displaySmall,
                color = LimeElectric.copy(alpha = 0.6f)
            )
        }

        Spacer(modifier = Modifier.height(26.dp))
        Text(
            text = "Tu primer cartel",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Escribe un mensaje, elige su color y ponlo a deslizar en grande.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(26.dp))
        GradientButton(
            text = "Crear mensaje",
            icon = Icons.Rounded.AutoAwesome,
            onClick = onCreate,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/* ------------------------------------------------------------------ Card */

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageCard(
    message: LedMessage,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPlay: () -> Unit
) {
    val container by animateColorAsState(
        targetValue = if (isSelected) LimeContainer else InkSurface,
        animationSpec = tween(180),
        label = "cardContainer"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) LimeElectric else InkOutline,
        animationSpec = tween(180),
        label = "cardBorder"
    )
    val ledColor = Color(message.colorValue)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(22.dp),
        color = container,
        border = BorderStroke(1.5.dp, borderColor)
    ) {
        Column {
            LedPreviewBox(
                text = message.text,
                color = ledColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 10.dp)
                    .height(78.dp),
                fontSize = 24.sp,
                shape = RoundedCornerShape(14.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSelectionMode) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onClick() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = LimeElectric,
                            uncheckedColor = TextMuted,
                            checkmarkColor = InkBlack
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(7.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MetaTag(
                            text = if (message.isScrolling) "SCROLL" else "FIJO",
                            accent = if (message.isScrolling) VioletNeon else CyanNeon
                        )
                        if (message.isScrolling) {
                            MetaTag(
                                text = directionLabel(message.scrollDirection),
                                accent = CyanNeon,
                                icon = Icons.Rounded.NorthEast
                            )
                            MetaTag(
                                text = "${formatSpeed(message.speed)}x",
                                accent = LimeElectric
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                if (!isSelectionMode) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(LimeElectric, CyanNeon)))
                            .clickable(onClick = onPlay),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Mostrar",
                            tint = InkBlack,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

/* --------------------------------------------------------------- Helpers */

private fun directionLabel(key: String): String = when (key) {
    ScrollDirection.RIGHT_TO_LEFT.key -> "RTL"
    ScrollDirection.LEFT_TO_RIGHT.key -> "LTR"
    ScrollDirection.BOTTOM_TO_TOP.key -> "BTT"
    ScrollDirection.TOP_TO_BOTTOM.key -> "TTB"
    else -> "RTL"
}

private fun formatSpeed(speed: Float): String =
    if (speed % 1f == 0f) speed.toInt().toString()
    else String.format(java.util.Locale.US, "%.1f", speed)
