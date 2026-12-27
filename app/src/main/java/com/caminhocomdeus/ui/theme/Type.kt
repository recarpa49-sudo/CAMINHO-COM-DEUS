package com.caminhocomdeus.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.caminhocomdeus.R

val LoraFamily = FontFamily(
    Font(R.font.lora_regular, FontWeight.Normal),
    Font(R.font.lora_medium, FontWeight.Medium),
    Font(R.font.lora_semibold, FontWeight.SemiBold),
)
val InterFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
)

private val AlignCenter = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

private fun style(f: FontFamily, w: FontWeight, size: Int, line: Int, spacing: Double = 0.0) = TextStyle(
    fontFamily = f, fontWeight = w, fontSize = size.sp, lineHeight = line.sp,
    letterSpacing = spacing.sp, lineHeightStyle = AlignCenter,
)

val CaminhoTypography = Typography(
    displayLarge = style(LoraFamily, FontWeight.SemiBold, 48, 56, -0.5),
    displayMedium = style(LoraFamily, FontWeight.SemiBold, 40, 48, -0.25),
    displaySmall = style(LoraFamily, FontWeight.Medium, 34, 42, 0.0),
    headlineLarge = style(LoraFamily, FontWeight.Medium, 30, 38, 0.0),
    headlineMedium = style(LoraFamily, FontWeight.Medium, 26, 34, 0.0),
    headlineSmall = style(LoraFamily, FontWeight.Medium, 22, 30, 0.0),
    titleLarge = style(LoraFamily, FontWeight.SemiBold, 20, 28, 0.0),
    titleMedium = style(InterFamily, FontWeight.SemiBold, 17, 24, 0.0),
    titleSmall = style(InterFamily, FontWeight.Medium, 15, 22, 0.0),
    bodyLarge = style(InterFamily, FontWeight.Normal, 16, 26, 0.15),
    bodyMedium = style(InterFamily, FontWeight.Normal, 14, 22, 0.15),
    bodySmall = style(InterFamily, FontWeight.Normal, 12, 18, 0.2),
    labelLarge = style(InterFamily, FontWeight.SemiBold, 15, 20, 0.3),
    labelMedium = style(InterFamily, FontWeight.Medium, 13, 18, 0.3),
    labelSmall = style(InterFamily, FontWeight.Medium, 11, 16, 0.4),
)

val ScriptureStyle = style(LoraFamily, FontWeight.Normal, 18, 30, 0.1)
val CaptionStyle = style(InterFamily, FontWeight.Normal, 12, 16, 0.4)
