package com.caminhocomdeus.ui.prayers

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.caminhocomdeus.R
import com.caminhocomdeus.data.Prayer
import com.caminhocomdeus.data.PrayerCategory
import com.caminhocomdeus.data.PrayerRepository
import com.caminhocomdeus.ui.components.*
import com.caminhocomdeus.ui.theme.*

/**
 * Tela de Orações em três níveis: categorias → orações da categoria →
 * texto completo da oração. Voltar retorna ao nível anterior.
 */
@Composable
fun PrayersScreen(
    prayers: List<Prayer> = emptyList(),
    readingTextColor: androidx.compose.ui.graphics.Color? = null,
    onBack: () -> Unit = {},
) {
    var selectedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedPrayerId by rememberSaveable { mutableStateOf<String?>(null) }

    val categories = PrayerRepository.categories(prayers)
    val selectedCategory = categories.firstOrNull { it.id == selectedCategoryId }
    val selectedPrayer = prayers.firstOrNull { it.id == selectedPrayerId }

    fun goBack() {
        when {
            selectedPrayer != null -> selectedPrayerId = null
            selectedCategory != null -> selectedCategoryId = null
            else -> onBack()
        }
    }
    BackHandler(enabled = selectedPrayer != null || selectedCategory != null) { goBack() }

    when {
        selectedPrayer != null -> AppScreen(
            title = selectedPrayer.title,
            subtitle = PrayerRepository.categoryNames[selectedPrayer.category],
            onBack = { goBack() },
        ) {
            item {
                AppCard(Modifier.fillMaxWidth()) {
                    AppCardTitle(selectedPrayer.title)
                    Text(
                        text = selectedPrayer.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = readingTextColor ?: MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        selectedCategory != null -> AppScreen(
            title = selectedCategory.name,
            subtitle = "Escolha uma oração",
            onBack = { goBack() },
        ) {
            items(PrayerRepository.prayersInCategory(prayers, selectedCategory.id)) { prayer ->
                AppOptionCard(
                    title = prayer.title,
                    body = prayer.description,
                    iconRes = R.drawable.ic_oracoes to R.drawable.ic_oracoes_claro,
                    onClick = { selectedPrayerId = prayer.id },
                )
            }
        }

        else -> AppScreen(
            title = "Orações",
            subtitle = "Escolha uma categoria",
            onBack = onBack,
        ) {
            items(categories) { category: PrayerCategory ->
                AppOptionCard(
                    title = category.name,
                    body = if (category.count == 1) "1 oração" else "${category.count} orações",
                    iconRes = R.drawable.ic_oracoes to R.drawable.ic_oracoes_claro,
                    onClick = { selectedCategoryId = category.id },
                )
            }
        }
    }
}
