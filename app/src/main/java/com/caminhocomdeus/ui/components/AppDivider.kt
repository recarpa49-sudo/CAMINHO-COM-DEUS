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
import androidx.compose.ui.unit.Dp

@Composable
fun AppDivider(modifier: Modifier = Modifier, insetStart: Boolean = false, insetEnd: Boolean = false) {
    HorizontalDivider(
        modifier.fillMaxWidth().padding(
            start = if (insetStart) Paddings.screenHorizontal else 0.dp,
            end = if (insetEnd) Paddings.screenHorizontal else 0.dp,
        ),
        Sizes.dividerThickness,
        AppTheme.extendedColors.cardBorder,
    )
}

@Composable
fun AppDividerVertical(modifier: Modifier = Modifier, height: Dp = 24.dp) {
    VerticalDivider(modifier.height(height), Sizes.dividerThickness, AppTheme.extendedColors.cardBorder)
}
