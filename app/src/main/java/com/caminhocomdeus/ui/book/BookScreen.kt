package com.caminhocomdeus.ui.book

import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.caminhocomdeus.R
import com.caminhocomdeus.data.Book
import com.caminhocomdeus.ui.components.*
import com.caminhocomdeus.ui.theme.*
import java.util.Locale

/**
 * Leitura de "O Peregrino": lista de capítulos -> capítulo com texto e
 * áudio (TextToSpeech pt-BR, em trechos por frase).
 */
@Composable
fun BookScreen(
    book: Book,
    readingTextColor: Color? = null,
    onBack: () -> Unit = {},
) {
    var selectedChapter by rememberSaveable { mutableStateOf<Int?>(null) }
    val chapter = book.chapters.firstOrNull { it.number == selectedChapter }
    BackHandler(enabled = chapter != null) { selectedChapter = null }

    if (chapter == null) {
        AppScreen(title = book.title, subtitle = book.author, onBack = onBack) {
            items(book.chapters) { item ->
                AppOptionCard(
                    title = "Capítulo ${item.number}",
                    body = item.title,
                    iconRes = R.drawable.ic_estudos_biblicos to R.drawable.ic_estudos_biblicos_claro,
                    onClick = { selectedChapter = item.number },
                )
            }
            if (book.source.isNotBlank()) {
                item { AppCardBody(book.source) }
            }
        }
        return
    }

    val context = LocalContext.current
    var ttsReady by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    val tts = remember {
        TextToSpeech(context.applicationContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
    }
    DisposableEffect(tts) {
        tts.language = Locale("pt", "BR")
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }
    // Para o áudio ao trocar de capítulo.
    LaunchedEffect(chapter.number) {
        tts.stop(); speaking = false; paused = false
    }

    fun speak() {
        if (!ttsReady) return
        tts.language = Locale("pt", "BR")
        val chunks = splitForTts("${chapter.title}. ${chapter.text}")
        chunks.forEachIndexed { index, chunk ->
            tts.speak(
                chunk,
                if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
                null,
                "cap${chapter.number}-$index",
            )
        }
        speaking = true; paused = false
    }

    AppScreen(
        title = "Capítulo ${chapter.number}",
        subtitle = book.title,
        onBack = { selectedChapter = null },
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                AppButton(
                    text = if (paused) "Continuar" else "Ouvir",
                    size = AppButtonSize.Small,
                    onClick = { speak() },
                )
                AppButton(
                    text = "Pausar",
                    size = AppButtonSize.Small,
                    variant = AppButtonVariant.Outlined,
                    onClick = {
                        // TextToSpeech não tem pausa nativa: interrompe a fala;
                        // "Continuar" recomeça a leitura do capítulo.
                        tts.stop(); speaking = false; paused = true
                    },
                )
                AppButton(
                    text = "Parar",
                    size = AppButtonSize.Small,
                    variant = AppButtonVariant.Outlined,
                    onClick = { tts.stop(); speaking = false; paused = false },
                )
            }
        }
        if (!ttsReady) {
            item { AppCardBody("Preparando a voz em português…") }
        }
        item {
            Text(
                text = chapter.title,
                style = MaterialTheme.typography.titleMedium,
                color = readingTextColor ?: MaterialTheme.colorScheme.onBackground,
            )
        }
        item {
            Text(
                text = chapter.text,
                style = ScriptureStyle,
                color = readingTextColor ?: MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

/** Divide o texto em trechos seguros para o TTS (limite ~4000 caracteres). */
private fun splitForTts(text: String, maxLength: Int = 1000): List<String> {
    val sentences = text.split(Regex("(?<=[.!?…])\\s+"))
    val chunks = mutableListOf<String>()
    var current = StringBuilder()
    for (sentence in sentences) {
        if (sentence.length > maxLength) {
            if (current.isNotEmpty()) { chunks.add(current.toString()); current = StringBuilder() }
            sentence.chunked(maxLength).forEach { chunks.add(it) }
        } else if (current.length + sentence.length + 1 > maxLength) {
            chunks.add(current.toString()); current = StringBuilder(sentence)
        } else {
            if (current.isNotEmpty()) current.append(' ')
            current.append(sentence)
        }
    }
    if (current.isNotEmpty()) chunks.add(current.toString())
    return chunks.filter { it.isNotBlank() }
}
