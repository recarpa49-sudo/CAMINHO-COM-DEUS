package com.caminhocomdeus.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.caminhocomdeus.R
import com.caminhocomdeus.ui.components.*
import com.caminhocomdeus.ui.theme.*
@Composable
fun HomeScreen(
    greeting: String = "Que bom ter você aqui",
    verseText: String? = null,
    verseReference: String? = null,
    streakCurrent: Int = 0,
    streakBest: Int = 0,
    streakReadToday: Boolean = false,
    onBibleClick: () -> Unit = {},
    onPrayersClick: () -> Unit = {},
    onQuizClick: () -> Unit = {},
    onBookClick: () -> Unit = {},
    onDonationsClick: () -> Unit = {},
    onFeedbackClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
) {
    AppScreen(
        title = "Caminho com Deus",
        subtitle = greeting,
        actions = {
            IconButton(onClick = onSettingsClick) {
                AppDrawableIcon(R.drawable.ic_configuracoes, R.drawable.ic_configuracoes_claro, contentDescription = "Configurações")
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
        item {
            AppCard(variant = AppCardVariant.Filled) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    AppDrawableIconBadge(
                        R.drawable.ic_desafios, R.drawable.ic_desafios_claro,
                        contentDescription = "Sequência de dias",
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        AppCardTitle(
                            if (streakCurrent == 1) "Sequência: 1 dia"
                            else "Sequência: $streakCurrent dias",
                        )
                        AppCardBody(
                            when {
                                streakReadToday ->
                                    "Você já leu hoje ✓ Continue firme na Palavra!"
                                streakCurrent > 0 ->
                                    "Leia um versículo hoje para manter sua sequência."
                                else ->
                                    "Leia um versículo hoje e comece sua sequência com Deus."
                            },
                        )
                        if (streakBest > streakCurrent) {
                            AppCardBody(
                                if (streakBest == 1) "Recorde: 1 dia"
                                else "Recorde: $streakBest dias",
                            )
                        }
                    }
                }
            }
        }
        item { AppOptionCard("Bíblia", onBibleClick, "Escolha um livro e um capítulo", iconRes = R.drawable.ic_biblia to R.drawable.ic_biblia_claro) }
        item { AppOptionCard("Orações", onPrayersClick, "Veja as categorias", iconRes = R.drawable.ic_oracoes to R.drawable.ic_oracoes_claro) }
        item { AppOptionCard("Quiz", onQuizClick, "Escolha categoria e nível", iconRes = R.drawable.ic_quiz to R.drawable.ic_quiz_claro) }
        item { AppOptionCard("Livros", onBookClick, "O Peregrino, de John Bunyan — ler e ouvir", iconRes = R.drawable.ic_estudos_biblicos to R.drawable.ic_estudos_biblicos_claro) }
        item { AppOptionCard("Doações", onDonationsClick, "Ajude instituições confiáveis", iconRes = R.drawable.ic_favoritos to R.drawable.ic_favoritos_claro) }
        item { AppOptionCard("Feedback", onFeedbackClick, "Sugira livros e ideias para o app", iconRes = R.drawable.ic_anotacoes to R.drawable.ic_anotacoes_claro) }
    }
}
