package com.devaldo.letrasled

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.devaldo.letrasled.data.MessageRepository
import com.devaldo.letrasled.ui.screens.HomeListScreen
import com.devaldo.letrasled.ui.screens.LedDisplayScreen
import com.devaldo.letrasled.ui.screens.MessageEditorScreen
import com.devaldo.letrasled.ui.screens.SplashScreen
import com.devaldo.letrasled.ui.theme.LetrasledTheme

private const val SCREEN_HOME = "HOME"
private const val SCREEN_EDITOR = "EDITOR"
private const val SCREEN_DISPLAY = "DISPLAY"

class MainActivity : ComponentActivity() {
    private lateinit var repository: MessageRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        repository = MessageRepository(this)

        setContent {
            LetrasledTheme {
                // La splash sólo se muestra en el arranque en frío: al rotar o
                // recrear la Activity no vuelve a aparecer.
                var showSplash by rememberSaveable { mutableStateOf(true) }

                var currentScreenType by rememberSaveable { mutableStateOf(SCREEN_HOME) }
                var activeMessageId by rememberSaveable { mutableStateOf<String?>(null) }
                var editingMessageId by rememberSaveable { mutableStateOf<String?>(null) }

                var messages by remember { mutableStateOf(repository.getSavedMessages()) }

                fun refreshMessages() {
                    messages = repository.getSavedMessages()
                }

                fun goHome() {
                    currentScreenType = SCREEN_HOME
                    activeMessageId = null
                    editingMessageId = null
                }

                val activeMessage = messages.find { it.id == activeMessageId }
                val editingMessage = messages.find { it.id == editingMessageId }

                // Botón atrás del sistema: retrocede dentro de la app en vez de
                // cerrarla. Sólo en HOME se permite que el sistema salga.
                BackHandler(enabled = currentScreenType != SCREEN_HOME) {
                    goHome()
                }

                Crossfade(
                    targetState = showSplash,
                    animationSpec = tween(durationMillis = 320),
                    label = "splashFade"
                ) { splashVisible ->
                    if (splashVisible) {
                        SplashScreen(onFinished = { showSplash = false })
                    } else {
                        when {
                            currentScreenType == SCREEN_DISPLAY && activeMessage != null -> {
                                LedDisplayScreen(
                                    message = activeMessage,
                                    onBack = { goHome() }
                                )
                            }
                            currentScreenType == SCREEN_EDITOR -> {
                                MessageEditorScreen(
                                    messageToEdit = editingMessage,
                                    onBack = { goHome() },
                                    onSave = { msg ->
                                        repository.updateMessage(msg)
                                        refreshMessages()
                                        goHome()
                                    },
                                    onSaveAndPlay = { msg ->
                                        repository.updateMessage(msg)
                                        refreshMessages()
                                        editingMessageId = null
                                        activeMessageId = msg.id
                                        currentScreenType = SCREEN_DISPLAY
                                    }
                                )
                            }
                            else -> {
                                HomeListScreen(
                                    messages = messages,
                                    onNewMessage = {
                                        editingMessageId = null
                                        currentScreenType = SCREEN_EDITOR
                                    },
                                    onEditMessage = { msg ->
                                        editingMessageId = msg.id
                                        currentScreenType = SCREEN_EDITOR
                                    },
                                    onDeleteMessage = { id ->
                                        repository.deleteMessage(id)
                                        refreshMessages()
                                    },
                                    onDeleteMultiple = { ids ->
                                        val current = repository.getSavedMessages().toMutableList()
                                        current.removeAll { ids.contains(it.id) }
                                        repository.saveMessages(current)
                                        refreshMessages()
                                    },
                                    onPlayMessage = { msg ->
                                        activeMessageId = msg.id
                                        currentScreenType = SCREEN_DISPLAY
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
