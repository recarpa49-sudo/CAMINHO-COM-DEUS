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
import com.caminhocomdeus.ui.welcome.WelcomeScreen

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

    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    CaminhoComDeusTheme(darkTheme = darkTheme) {
        val navController = rememberNavController()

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
                HomeScreen(
                    onBibleClick = {
                        navController.navigate("bible")
                    },
                    onPrayersClick = {
                        navController.navigate("prayers")
                    },
                    onQuizClick = {
                        navController.navigate("quiz")
                    },
                    onSettingsClick = {
                        navController.navigate("settings")
                    }
                )
            }

            composable("bible") {
                BibleScreen(
                    books = emptyList(),
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable("prayers") {
                PrayersScreen(
                    categories = emptyList(),
                    onCategoryClick = {},
                    onBack = {
                        navController.popBackStack()
                    }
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
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
