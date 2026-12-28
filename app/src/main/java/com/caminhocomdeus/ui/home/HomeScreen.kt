package com.caminhocomdeus.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.caminhocomdeus.ui.components.*
import com.caminhocomdeus.ui.theme.*
@Composable
fun HomeScreen(
    greeting: String = "Que bom ter você aqui",
    verseText: String? = null,
    verseReference: String? = null,
    onBibleClick: () -> Unit = {},
    onPrayersClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onBookClick: () -> Unit = {},
    onDonationsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
) {
    AppScreen(
        title = "Caminho com Deus",
        subtitle = greeting,
        actions = {
            IconButton(onClick = onSettingsClick) {
                AppIcon(Icons.Filled.Settings, contentDescription = "Configurações")
            }
        },
    ) {
        item {
            AppCard(variant = AppCardVariant.Filled) {
                AppChip("Versículo em destaque")
                Text(verseText ?: "O versículo aparecerá aqui.", style = ScriptureStyle)
                verseReference?.let { AppCardBody(it) }
            }
        }
        item { AppOptionCard("Bíblia", onBibleClick, "Escolha um livro e um capítulo", Icons.Filled.List) }
        item { AppOptionCard("Orações", onPrayersClick, "Veja as categorias", Icons.Filled.Favorite) }
        item { AppOptionCard("Quiz", onQuizClick, "Escolha categoria e nível", Icons.Filled.Star) }
        item { AppOptionCard("Livros", onBookClick, "O Peregrino, de John Bunyan — ler e ouvir", Icons.Filled.Book) }
        item { AppOptionCard("Doações", onDonationsClick, "Ajude instituições confiáveis", Icons.Filled.VolunteerActivism) }
    }
}
