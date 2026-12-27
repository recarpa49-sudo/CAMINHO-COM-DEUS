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
enum class AppButtonVariant { Primary, Secondary, Outlined, Ghost }
enum class AppButtonSize { Large, Medium, Small }

@Composable
fun AppButton(
    text: String,
    modifier: Modifier = Modifier,
    variant: AppButtonVariant = AppButtonVariant.Primary,
    size: AppButtonSize = AppButtonSize.Large,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val sized = modifier.height(if (size == AppButtonSize.Small) Sizes.buttonHeightSmall else Sizes.buttonHeight)
    val padding = PaddingValues(
        horizontal = when (size) {
            AppButtonSize.Large -> Spacing.xxl
            AppButtonSize.Medium -> Spacing.xl
            AppButtonSize.Small -> Spacing.lg
        },
        vertical = 0.dp,
    )
    val style = if (size == AppButtonSize.Small) MaterialTheme.typography.labelMedium
    else MaterialTheme.typography.labelLarge
    val click: () -> Unit = { onClick?.invoke() }
    val content: @Composable RowScope.() -> Unit = {
        if (loading) {
            CircularProgressIndicator(Modifier.size(Sizes.iconMedium), LocalContentColor.current, 2.dp)
            Spacer(Modifier.width(Spacing.sm))
        } else if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(Spacing.sm))
        }
        Text(text, style = style, maxLines = 1)
        if (trailingIcon != null) {
            Spacer(Modifier.width(Spacing.sm))
            trailingIcon()
        }
    }
    fun filled(container: Color, on: Color) = Pair(container, on)
    when (variant) {
        AppButtonVariant.Primary, AppButtonVariant.Secondary -> {
            val (container, on) = if (variant == AppButtonVariant.Primary) filled(colors.primary, colors.onPrimary)
            else filled(colors.secondary, colors.onSecondary)
            Button(
                onClick = click, modifier = sized, enabled = enabled, shape = ButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = container, contentColor = on,
                    disabledContainerColor = container.copy(alpha = 0.38f),
                    disabledContentColor = on.copy(alpha = 0.60f),
                ),
                contentPadding = padding, content = content,
            )
        }
        AppButtonVariant.Outlined -> OutlinedButton(
            onClick = click, modifier = sized, enabled = enabled, shape = ButtonShape,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = colors.primary, disabledContentColor = colors.primary.copy(alpha = 0.38f),
            ),
            border = BorderStroke(Sizes.dividerThickness, colors.outline),
            contentPadding = padding, content = content,
        )
        AppButtonVariant.Ghost -> TextButton(
            onClick = click, modifier = sized, enabled = enabled, shape = ButtonShape,
            colors = ButtonDefaults.textButtonColors(
                contentColor = colors.primary, disabledContentColor = colors.primary.copy(alpha = 0.38f),
            ),
            contentPadding = padding, content = content,
        )
    }
}
