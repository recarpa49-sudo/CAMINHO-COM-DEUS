package com.caminhocomdeus.ui.quiz

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.caminhocomdeus.ui.components.*
import com.caminhocomdeus.ui.theme.*
import androidx.compose.foundation.lazy.items

@Composable
fun QuizScreen(
    categories: List<String> = listOf("Categoria 1", "Categoria 2", "Categoria 3"),
    levels: List<String> = listOf("Nível 1", "Nível 2", "Nível 3"),
    selectedCategory: String? = null,
    selectedLevel: String? = null,
    onCategorySelected: (String) -> Unit = {},
    onLevelSelected: (String) -> Unit = {},
    onStart: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    AppScreen(title = "Quiz", onBack = onBack) {
        item { AppCardTitle("Categoria") }
        items(categories) { category ->
            AppOptionCard(category, { onCategorySelected(category) }, selected = category == selectedCategory)
        }
        item { AppCardTitle("Nível") }
        items(levels) { level ->
            AppOptionCard(level, { onLevelSelected(level) }, selected = level == selectedLevel)
        }
        item {
            AppButton(
                text = "Começar quiz",
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedCategory != null && selectedLevel != null,
                onClick = onStart,
            )
        }
    }
}
