package com.caminhocomdeus.ui.bible

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.caminhocomdeus.ui.components.*
import com.caminhocomdeus.ui.theme.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items

@Composable
fun BibleScreen(
    books: List<String> = emptyList(),
    chapters: List<Int> = emptyList(),
    selectedBook: String? = null,
    selectedChapter: Int? = null,
    chapterText: String? = null,
    query: String = "",
    onQueryChange: (String) -> Unit = {},
    onBookSelected: (String?) -> Unit = {},
    onChapterSelected: (Int) -> Unit = {},
    onBack: () -> Unit = {},
    translation: String = "tr",
    onTranslationChange: (String) -> Unit = {},
    testaments: List<String> = emptyList(),
    selectedTestament: String? = null,
    onTestamentSelected: (String?) -> Unit = {},
    readingTextColor: androidx.compose.ui.graphics.Color? = null,
) {
    AppScreen(title = "Bíblia", onBack = onBack) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                AppButton(
                    text = "Católica (Matos Soares)",
                    size = AppButtonSize.Small,
                    variant = if (translation == "matos") AppButtonVariant.Secondary
                    else AppButtonVariant.Outlined,
                    onClick = { onTranslationChange("matos") },
                )
                AppButton(
                    text = "Bíblia Livre (BLIVRE)",
                    size = AppButtonSize.Small,
                    variant = if (translation != "matos") AppButtonVariant.Secondary
                    else AppButtonVariant.Outlined,
                    onClick = { onTranslationChange("tr") },
                )
            }
        }
        if (selectedBook == null) {
            if (testaments.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        items(testaments) { testament ->
                            AppButton(
                                text = testament,
                                size = AppButtonSize.Small,
                                variant = if (testament == selectedTestament) {
                                    AppButtonVariant.Secondary
                                } else {
                                    AppButtonVariant.Outlined
                                },
                                onClick = {
                                    onTestamentSelected(
                                        if (testament == selectedTestament) null else testament,
                                    )
                                },
                            )
                        }
                    }
                }
            }
            if (books.isEmpty()) {
                item { AppCard(variant = AppCardVariant.Outlined) { AppCardBody("Os livros aparecerão aqui.") } }
            }
            items(books) { book -> AppOptionCard(book, onClick = { onBookSelected(book) }) }
        } else {
            item { AppOptionCard(selectedBook, onClick = { onBookSelected(null) }, body = "Toque para trocar de livro") }
            item {
                if (chapters.isEmpty()) {
                    AppCardBody("Os capítulos aparecerão aqui.")
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        items(chapters) { chapter ->
                            AppButton(
                                text = chapter.toString(),
                                size = AppButtonSize.Small,
                                variant = if (chapter == selectedChapter) AppButtonVariant.Secondary
                                else AppButtonVariant.Outlined,
                                onClick = { onChapterSelected(chapter) },
                            )
                        }
                    }
                }
            }
            item { AppTextField(query, onQueryChange, placeholder = "Buscar palavra neste livro") }
            item {
                Text(
                    text = chapterText
                        ?: if (selectedChapter == null) "Selecione um capítulo."
                        else "O texto do capítulo $selectedChapter aparecerá aqui.",
                    style = ScriptureStyle,
                    color = readingTextColor ?: MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}
