package com.caminhocomdeus.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.caminhocomdeus.ui.components.*
import com.caminhocomdeus.ui.theme.*
import com.caminhocomdeus.ui.welcome.Experience

enum class ThemeMode(val label: String) { LIGHT("Claro"), DARK("Escuro"), SYSTEM("Sistema") }

@Composable
fun SettingsScreen(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    experience: Experience = Experience.EVANGELICAL,
    appVersion: String = "—",
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onExperienceChange: (Experience) -> Unit = {},
    readingTextColor: ReadingTextColor = ReadingTextColor.DEFAULT,
    darkTheme: Boolean = false,
    onReadingTextColorChange: (ReadingTextColor) -> Unit = {},
    onBack: () -> Unit = {},
) {
    AppScreen(title = "Configurações", onBack = onBack) {
        item { AppCardTitle("Tema") }
        items(ThemeMode.entries.size) { i ->
            val mode = ThemeMode.entries[i]
            AppOptionCard(mode.label, { onThemeModeChange(mode) }, selected = mode == themeMode)
        }
        item { AppCardTitle("Experiência") }
        items(Experience.entries.size) { i ->
            val option = Experience.entries[i]
            AppOptionCard(option.label, { onExperienceChange(option) }, selected = option == experience)
        }
        item { AppCardTitle("Cor do texto de leitura") }
        item {
            AppCardBody(
                "Vale para a Bíblia, o livro e as orações. No padrão, o tema " +
                    "escuro usa letras claras e o tema claro usa letras escuras.",
            )
        }
        items(ReadingTextColor.entries.size) { i ->
            val option = ReadingTextColor.entries[i]
            val warning = option.warning(darkTheme)
            AppOptionCard(
                title = option.label,
                body = warning,
                onClick = { onReadingTextColorChange(option) },
                selected = option == readingTextColor,
            )
        }
        item { AppDivider() }
        item {
            AppCardTitle("Sobre o aplicativo")
            AppCardBody("Caminho com Deus, versão $appVersion")
        }
        item { AppDivider() }
        item { AppCardTitle("Sobre / Créditos") }
        item {
            AppCardBody(
                "Bíblia Católica: texto na tradução de domínio público do " +
                    "Pe. Manuel de Matos Soares (1878-1955), a partir da Vulgata Latina. " +
                    "Edição digital: bibliacatolica/biblia, licença CC0 1.0.",
            )
        }
        item {
            AppCardBody(
                "Bíblia Livre (BLIVRE), versão 2025.1.0: Copyright © Diego Santos, " +
                    "Mario Sérgio e Marco Teles. Licença Creative Commons " +
                    "Atribuição 3.0 Brasil (CC BY 3.0 BR).",
            )
        }
    }
}
