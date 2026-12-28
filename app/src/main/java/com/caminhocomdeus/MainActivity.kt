package com.caminhocomdeus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.caminhocomdeus.ui.bible.BibleScreen
import com.caminhocomdeus.ui.home.HomeScreen
import com.caminhocomdeus.ui.prayers.PrayersScreen
import com.caminhocomdeus.ui.quiz.QuizScreen
import com.caminhocomdeus.ui.settings.SettingsScreen
import com.caminhocomdeus.ui.settings.ThemeMode
import com.caminhocomdeus.ui.theme.CaminhoComDeusTheme
import com.caminhocomdeus.ui.welcome.Experience
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.caminhocomdeus.data.BibleDatabase
import com.caminhocomdeus.data.BibleRepository
import com.caminhocomdeus.data.BookRepository
import com.caminhocomdeus.data.PrayerRepository
import com.caminhocomdeus.data.StreakManager
import com.caminhocomdeus.ui.book.BookScreen
import com.caminhocomdeus.ui.donations.DonationsScreen
import com.caminhocomdeus.ui.feedback.FeedbackScreen
import com.caminhocomdeus.ui.theme.ReadingTextColor
import com.caminhocomdeus.ui.welcome.WelcomeScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.caminhocomdeus.data.ConsentManager
import com.caminhocomdeus.ui.privacy.ConsentDialog

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CaminhoComDeusApp()
        }
    }
}

@Composable
fun CaminhoComDeusApp() {
    var themeMode by rememberSaveable {
        mutableStateOf(ThemeMode.SYSTEM)
    }

    var experience by rememberSaveable {
        mutableStateOf(Experience.EVANGELICAL)
    }

    var readingTextColor by rememberSaveable {
        mutableStateOf(ReadingTextColor.DEFAULT)
    }

    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    CaminhoComDeusTheme(darkTheme = darkTheme) {
        val navController = rememberNavController()
        val appContext = LocalContext.current

        // Consentimento de cookies/privacidade (LGPD): no primeiro
        // acesso (ou se a política mudar de versão), o aviso aparece
        // sobre a tela inicial antes do uso do app. Nenhuma categoria
        // opcional é permitida antes da escolha (ConsentManager).
        var consentRecord by remember { mutableStateOf(ConsentManager.init(appContext)) }
        var showConsent by remember { mutableStateOf(!ConsentManager.hasConsent(appContext)) }
        val saveConsent: (Boolean, Boolean) -> Unit = { analytics, marketing ->
            consentRecord = ConsentManager.save(appContext, analytics, marketing)
            showConsent = false
        }

        Box(Modifier.fillMaxSize()) {

        NavHost(
            navController = navController,
            startDestination = "welcome"
        ) {
            composable("welcome") {
                WelcomeScreen(
                    onExperienceSelected = { selectedExperience ->
                        experience = selectedExperience

                        navController.navigate("home") {
                            popUpTo("welcome") {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable("home") {
                // Sequência de dias: relê o estado ao entrar/voltar
                // para a Home (ex.: depois de ler um capítulo).
                var streak by remember { mutableStateOf(StreakManager.state(appContext)) }
                LaunchedEffect(Unit) { streak = StreakManager.state(appContext) }
                HomeScreen(
                    streakCurrent = streak.current,
                    streakBest = streak.best,
                    streakReadToday = streak.readToday,
                    onBibleClick = {
                        navController.navigate("bible")
                    },
                    onPrayersClick = {
                        navController.navigate("prayers")
                    },
                    onQuizClick = {
                        navController.navigate("quiz")
                    },
                    onBookClick = {
                        navController.navigate("book")
                    },
                    onDonationsClick = {
                        navController.navigate("donations")
                    },
                    onFeedbackClick = {
                        navController.navigate("feedback")
                    },
                    onSettingsClick = {
                        navController.navigate("settings")
                    }
                )
            }

            composable("bible") {
                val context = LocalContext.current
                LaunchedEffect(Unit) { BibleDatabase.importIfNeeded(context) }
                // Padrão ao abrir a Bíblia conforme a experiência:
                // Católica -> Matos Soares (73 livros);
                // Evangélica -> BLIVRE (66 livros).
                // O seletor manual na leitura pode trocar a tradução.
                var translation by remember(experience) {
                    mutableStateOf(
                        if (experience == Experience.CATHOLIC) "matos" else "tr",
                    )
                }
                val bibleBooks = remember(translation) {
                    BibleRepository.loadBooks(context, translation)
                }
                var selectedBookSlug by rememberSaveable { mutableStateOf<String?>(null) }
                var selectedChapter by rememberSaveable { mutableStateOf(1) }
                var bibleQuery by rememberSaveable { mutableStateOf("") }
                var selectedTestament by rememberSaveable { mutableStateOf<String?>(null) }
                val currentBook = bibleBooks.firstOrNull { it.slug == selectedBookSlug }
                val chapterText = remember(currentBook, selectedChapter, bibleQuery, translation) {
                    currentBook?.let {
                        BibleRepository.chapterText(
                            context, it.slug, selectedChapter, bibleQuery, translation,
                        )
                    } ?: ""
                }
                // Sequência de dias: a leitura conta quando um capítulo
                // da Bíblia é exibido na tela (versículos na tela), não
                // só ao abrir o app ou a lista de livros.
                LaunchedEffect(currentBook?.slug, selectedChapter, chapterText) {
                    if (currentBook != null && chapterText.isNotBlank()) {
                        StreakManager.recordReadingToday(context)
                    }
                }
                BibleScreen(
                    books = bibleBooks
                        .filter { selectedTestament == null || it.testament == selectedTestament }
                        .map { it.name },
                    chapters = (1..(currentBook?.chapters ?: 1)).toList(),
                    selectedBook = currentBook?.name,
                    selectedChapter = selectedChapter,
                    chapterText = chapterText,
                    query = bibleQuery,
                    onQueryChange = { bibleQuery = it },
                    onBookSelected = { name ->
                        selectedBookSlug = bibleBooks.firstOrNull { it.name == name }?.slug
                        selectedChapter = 1
                        bibleQuery = ""
                    },
                    onChapterSelected = { selectedChapter = it },
                    onBack = { navController.popBackStack() },
                    translation = translation,
                    onTranslationChange = { newTranslation ->
                        val newBooks = BibleRepository.loadBooks(context, newTranslation)
                        translation = newTranslation
                        if (newBooks.none { it.slug == selectedBookSlug }) {
                            selectedBookSlug = null
                            selectedChapter = 1
                        } else {
                            val chapters = newBooks.first { it.slug == selectedBookSlug }.chapters
                            if (selectedChapter > chapters) selectedChapter = chapters
                        }
                    },
                    testaments = bibleBooks.map { it.testament }.distinct(),
                    readingTextColor = readingTextColor.resolve(darkTheme),
                    selectedTestament = selectedTestament,
                    onTestamentSelected = { selectedTestament = it },
                )
            }

            composable("prayers") {
                val context = LocalContext.current
                val prayers = remember { PrayerRepository.loadPrayers(context) }
                PrayersScreen(
                    prayers = prayers,
                    readingTextColor = readingTextColor.resolve(darkTheme),
                    onBack = { navController.popBackStack() },
                )
            }

            composable("book") {
                val context = LocalContext.current
                val book = remember { BookRepository.loadBook(context) }
                BookScreen(
                    book = book,
                    readingTextColor = readingTextColor.resolve(darkTheme),
                    onBack = { navController.popBackStack() },
                )
            }

            composable("quiz") {
                QuizScreen(
                    categories = emptyList(),
                    levels = emptyList(),
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable("donations") {
                DonationsScreen(onBack = { navController.popBackStack() })
            }

            composable("feedback") {
                FeedbackScreen(
                    appVersion = "0.1.0",
                    onBack = { navController.popBackStack() },
                )
            }

            composable("settings") {
                SettingsScreen(
                    themeMode = themeMode,
                    experience = experience,
                    appVersion = "0.1.0",
                    onThemeModeChange = {
                        themeMode = it
                    },
                    onExperienceChange = {
                        experience = it
                    },
                    readingTextColor = readingTextColor,
                    darkTheme = darkTheme,
                    onReadingTextColorChange = {
                        readingTextColor = it
                    },
                    consentRecord = consentRecord,
                    onConsentSave = saveConsent,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        if (showConsent) {
            ConsentDialog(
                initial = consentRecord,
                onSave = saveConsent,
            )
        }
        }
    }
}
