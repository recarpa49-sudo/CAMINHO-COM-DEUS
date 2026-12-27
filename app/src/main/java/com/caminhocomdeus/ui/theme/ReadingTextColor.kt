package com.caminhocomdeus.ui.theme

import androidx.compose.ui.graphics.Color

/** Cor escolhida para os textos de leitura (Bíblia, livro, orações). */
enum class ReadingTextColor(val label: String) {
    DEFAULT("Padrão do tema"),
    WHITE("Branco"),
    BLACK("Preto"),
    GOLD("Dourado"),
    BLUE("Azul"),
    GREEN("Verde"),
    RED("Vermelho");

    /** Null = usar a cor padrão do tema (clara no escuro, escura no claro). */
    fun resolve(darkTheme: Boolean): Color? = when (this) {
        DEFAULT -> null
        WHITE -> Color.White
        BLACK -> Color.Black
        GOLD -> if (darkTheme) SoftGold300 else SoftGold700
        BLUE -> if (darkTheme) DeepBlue300 else DeepBlue600
        GREEN -> if (darkTheme) SuccessDark else SuccessLight
        RED -> if (darkTheme) ErrorDark else ErrorLight
    }

    fun warning(darkTheme: Boolean): String? = when {
        this == WHITE && !darkTheme -> "Não recomendado: branco no tema claro fica difícil de ler."
        this == BLACK && darkTheme -> "Não recomendado: preto no tema escuro fica difícil de ler."
        else -> null
    }
}
