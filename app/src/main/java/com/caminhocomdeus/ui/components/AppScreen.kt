package com.caminhocomdeus.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.caminhocomdeus.ui.components.*
import com.caminhocomdeus.R
import com.caminhocomdeus.ui.theme.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role

/** Base das telas: fundo, áreas seguras, cabeçalho e lista rolável. */
@Composable
fun AppScreen(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    val background = MaterialTheme.colorScheme.background
    val dark = background.luminance() < 0.5f
    val gradient = Brush.verticalGradient(
        colors = if (dark) {
            listOf(Color(0xFF171208), Color(0xFF0A0A0A), Color(0xFF120E08))
        } else {
            listOf(Color(0xFFFFFBF2), OffWhite, Color(0xFFF7F0E1))
        },
    )
    // Sem Surface, o LocalContentColor padrão é preto: textos fora dos
    // cartões ficavam pretos no tema escuro. Forçamos a cor do tema.
    CompositionLocalProvider(
        LocalContentColor provides MaterialTheme.colorScheme.onBackground,
    ) {
    Box(Modifier.fillMaxSize().background(gradient)) {
        Column(Modifier.safeDrawingPadding()) {
            AppHeader(
                title = title,
                subtitle = subtitle,
                leadingIcon = onBack?.let { back ->
                    {
                        IconButton(onClick = back) {
                            AppDrawableIcon(R.drawable.ic_voltar, R.drawable.ic_voltar_claro, contentDescription = "Voltar")
                        }
                    }
                },
                trailingActions = actions,
            )
            LazyColumn(
                contentPadding = PaddingValues(
                    horizontal = Paddings.screenHorizontal,
                    vertical = Paddings.screenVertical,
                ),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
                content = content,
            )
        }
    }
    }
}

/** Cartão tocável. Com [selected] diferente de null, vira opção de escolha. */
@Composable
fun AppOptionCard(
    title: String,
    onClick: () -> Unit,
    body: String? = null,
    icon: ImageVector? = null,
    // Ícone da identidade visual: par (tema claro, tema escuro) de drawables.
    iconRes: Pair<Int, Int>? = null,
    selected: Boolean? = null,
) {
    val base = Modifier.fillMaxWidth().clip(CardShape)
    AppCard(
        modifier = if (selected == null) base.clickable(role = Role.Button, onClick = onClick)
        else base.selectable(selected, role = Role.RadioButton, onClick = onClick),
        variant = if (selected == true) AppCardVariant.Filled else AppCardVariant.Outlined,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            if (iconRes != null) AppDrawableIconBadge(iconRes.first, iconRes.second)
            else if (icon != null) AppIconBadge(icon)
            Column(Modifier.weight(1f)) {
                AppCardTitle(title)
                if (body != null) AppCardBody(body)
            }
            if (selected == true) AppIcon(Icons.Filled.Check)
        }
    }
}
