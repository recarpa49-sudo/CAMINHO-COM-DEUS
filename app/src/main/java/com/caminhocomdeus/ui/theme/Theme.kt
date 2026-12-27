package com.caminhocomdeus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

data class ExtendedColors(
    val success: Color, val onSuccess: Color,
    val warning: Color, val onWarning: Color,
    val info: Color, val onInfo: Color,
    val textTertiary: Color, val cardBorder: Color,
    val pressedOverlay: Color, val disabledOverlay: Color,
)

private val LightExtended = ExtendedColors(
    SuccessLight, Color.White, WarningLight, Color.White, InfoLight, Color.White,
    TextTertiaryLight, OutlineLight, StatePressedLight, StateDisabledLight,
)
private val DarkExtended = ExtendedColors(
    SuccessDark, DeepBlue900, WarningDark, DeepBlue900, InfoDark, DeepBlue900,
    TextTertiaryDark, SlateDarkOutline, StatePressedDark, StateDisabledDark,
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtended }

@Composable
fun CaminhoComDeusTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalExtendedColors provides if (darkTheme) DarkExtended else LightExtended) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = CaminhoTypography,
            shapes = CaminhoShapes,
            content = content,
        )
    }
}

object AppTheme {
    val extendedColors: ExtendedColors
        @Composable get() = LocalExtendedColors.current
}
