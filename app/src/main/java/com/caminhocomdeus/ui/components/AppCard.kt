package com.caminhocomdeus.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.caminhocomdeus.ui.theme.*
enum class AppCardVariant { Elevated, Outlined, Filled }

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    variant: AppCardVariant = AppCardVariant.Elevated,
    contentPadding: PaddingValues = PaddingValues(Paddings.card),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val elevation = if (variant == AppCardVariant.Elevated) Elevations.medium else Elevations.none
    Surface(
        modifier = modifier,
        shape = CardShape,
        color = if (variant == AppCardVariant.Filled) colors.surfaceVariant else colors.surface,
        contentColor = colors.onSurface,
        tonalElevation = elevation,
        shadowElevation = elevation,
        border = if (variant == AppCardVariant.Outlined)
            BorderStroke(Sizes.dividerThickness, AppTheme.extendedColors.cardBorder) else null,
    ) {
        Column(Modifier.fillMaxWidth().padding(contentPadding), Arrangement.spacedBy(Spacing.sm), content = content)
    }
}

@Composable
fun AppCardTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier, MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium)

@Composable
fun AppCardBody(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier, MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
