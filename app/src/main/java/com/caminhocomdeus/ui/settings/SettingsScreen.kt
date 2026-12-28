package com.caminhocomdeus.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.caminhocomdeus.R
import com.caminhocomdeus.ui.components.*
import com.caminhocomdeus.ui.theme.*
import com.caminhocomdeus.ui.welcome.Experience
import com.caminhocomdeus.data.ConsentManager
import com.caminhocomdeus.data.ConsentRecord
import com.caminhocomdeus.ui.privacy.ConsentDialog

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
    consentRecord: ConsentRecord? = null,
    onConsentSave: (analytics: Boolean, marketing: Boolean) -> Unit = { _, _ -> },
    onBack: () -> Unit = {},
) {
    var showConsent by remember { mutableStateOf(false) }
    if (showConsent) {
        ConsentDialog(
            initial = consentRecord,
            onSave = { analytics, marketing ->
                onConsentSave(analytics, marketing)
                showConsent = false
            },
            onDismiss = { showConsent = false },
        )
    }
    AppScreen(title = "Configurações", onBack = onBack) {
        item { AppCardTitle("Tema") }
        items(ThemeMode.entries.size) { i ->
            val mode = ThemeMode.entries[i]
            AppOptionCard(
                mode.label, { onThemeModeChange(mode) }, selected = mode == themeMode,
                iconRes = when (mode) {
                    ThemeMode.LIGHT -> R.drawable.ic_tema_claro to R.drawable.ic_tema_claro_claro
                    ThemeMode.DARK -> R.drawable.ic_tema_escuro to R.drawable.ic_tema_escuro_claro
                    ThemeMode.SYSTEM -> R.drawable.ic_configuracoes to R.drawable.ic_configuracoes_claro
                },
            )
        }
        item { AppCardTitle("Experiência") }
        items(Experience.entries.size) { i ->
            val option = Experience.entries[i]
            AppOptionCard(
                option.label, { onExperienceChange(option) }, selected = option == experience,
                iconRes = when (option) {
                    Experience.EVANGELICAL -> R.drawable.ic_evangelica to R.drawable.ic_evangelica_claro
                    Experience.CATHOLIC -> R.drawable.ic_catolica to R.drawable.ic_catolica_claro
                },
            )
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
        item { AppCardTitle("Privacidade e Cookies") }
        item {
            val status = if (consentRecord == null) {
                "Você ainda não fez uma escolha de consentimento."
            } else {
                "Essenciais: sempre ativos. " +
                    "Desempenho/Analytics: ${if (consentRecord.analytics) "aceito" else "recusado"}. " +
                    "Marketing/Anúncios: ${if (consentRecord.marketing) "aceito" else "recusado"}. " +
                    "Última escolha em ${ConsentManager.formatUpdatedAt(consentRecord)} " +
                    "(política de privacidade, versão ${consentRecord.policyVersion})."
            }
            AppCardBody(status)
        }
        item {
            AppOptionCard(
                title = "Alterar ou revogar consentimento",
                body = "Reabre as escolhas de cookies e privacidade.",
                onClick = { showConsent = true },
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
