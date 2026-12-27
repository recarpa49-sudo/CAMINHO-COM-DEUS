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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp

enum class AppIconSize { Small, Medium, Default, Large, ExtraLarge }

private fun AppIconSize.toDp(): Dp = when (this) {
    AppIconSize.Small -> Sizes.iconSmall
    AppIconSize.Medium -> Sizes.iconMedium
    AppIconSize.Default -> Sizes.iconDefault
    AppIconSize.Large -> Sizes.iconLarge
    AppIconSize.ExtraLarge -> Sizes.iconExtraLarge
}

@Composable
fun AppIcon(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    size: AppIconSize = AppIconSize.Default,
    contentDescription: String? = null,
    tint: Color = Color.Unspecified,
) {
    Icon(imageVector, contentDescription, modifier.size(size.toDp()),
        if (tint == Color.Unspecified) LocalContentColor.current else tint)
}

@Composable
fun AppIconBadge(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    iconSize: AppIconSize = AppIconSize.Default,
    background: Color = MaterialTheme.colorScheme.primaryContainer,
    tint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    contentDescription: String? = null,
) {
    Box(modifier.size(Sizes.iconButtonTouch).background(background, CircleShape), Alignment.Center) {
        AppIcon(imageVector, size = iconSize, contentDescription = contentDescription, tint = tint)
    }
}
