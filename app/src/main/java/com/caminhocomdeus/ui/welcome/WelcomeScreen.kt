package com.caminhocomdeus.ui.welcome

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.caminhocomdeus.R
import com.caminhocomdeus.ui.components.*
import com.caminhocomdeus.ui.theme.*
enum class Experience(val label: String) { EVANGELICAL("Evangélica"), CATHOLIC("Católica") }

@Composable
fun WelcomeScreen(onExperienceSelected: (Experience) -> Unit = {}) {
    AppScreen(title = "Caminho com Deus") {
        item { Spacer(Modifier.height(96.dp)) }
        item { AppCenteredHeader(title = "Boas-vindas", subtitle = "Escolha sua experiência") }
        item { Spacer(Modifier.height(Spacing.xl)) }
        items(Experience.entries.size) { i ->
            val experience = Experience.entries[i]
            AppOptionCard(
                title = experience.label,
                onClick = { onExperienceSelected(experience) },
                iconRes = when (experience) {
                    Experience.EVANGELICAL -> R.drawable.ic_evangelica to R.drawable.ic_evangelica_claro
                    Experience.CATHOLIC -> R.drawable.ic_catolica to R.drawable.ic_catolica_claro
                },
            )
        }
        item { AppCardBody("Você pode mudar essa escolha nas Configurações.") }
    }
}
