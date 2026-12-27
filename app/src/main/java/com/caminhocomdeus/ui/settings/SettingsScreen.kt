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
        item { AppDivider() }
        item {
            AppCardTitle("Sobre o aplicativo")
            AppCardBody("Caminho com Deus, versão $appVersion")
        }
    }
}
