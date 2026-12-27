package com.caminhocomdeus.ui.prayers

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
fun PrayersScreen(
    categories: List<String> = listOf("Categoria 1", "Categoria 2", "Categoria 3"),
    onCategoryClick: (String) -> Unit = {},
    onBack: () -> Unit = {},
) {
    AppScreen(title = "Orações", subtitle = "Escolha uma categoria", onBack = onBack) {
        items(categories) { category ->
            AppOptionCard(category, onClick = { onCategoryClick(category) }, icon = Icons.Filled.Favorite)
        }
    }
}
