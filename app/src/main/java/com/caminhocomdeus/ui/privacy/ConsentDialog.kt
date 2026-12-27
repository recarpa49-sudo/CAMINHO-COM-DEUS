package com.caminhocomdeus.ui.privacy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.caminhocomdeus.data.ConsentCategory
import com.caminhocomdeus.data.ConsentManager
import com.caminhocomdeus.data.ConsentRecord
import com.caminhocomdeus.ui.components.AppButton
import com.caminhocomdeus.ui.components.AppButtonVariant
import com.caminhocomdeus.ui.components.AppCardBody
import com.caminhocomdeus.ui.components.AppCardTitle
import com.caminhocomdeus.ui.theme.CardShape
import com.caminhocomdeus.ui.theme.Paddings
import com.caminhocomdeus.ui.theme.Spacing

/**
 * Aviso de consentimento de cookies/privacidade (LGPD).
 *
 * Sem "dark patterns": as três opções têm o mesmo destaque e tamanho,
 * as categorias opcionais começam desligadas e recusar é tão fácil
 * quanto aceitar. Todos os textos são fixos do próprio app (nenhum
 * dado externo é exibido aqui).
 *
 * [onDismiss] só é usado quando o diálogo é reaberto pelas
 * Configurações; no primeiro acesso ele é null e a pessoa precisa
 * escolher uma das opções para continuar.
 */
@Composable
fun ConsentDialog(
    initial: ConsentRecord?,
    onSave: (analytics: Boolean, marketing: Boolean) -> Unit,
    onDismiss: (() -> Unit)? = null,
) {
    var customizing by remember { mutableStateOf(false) }
    var analytics by remember { mutableStateOf(initial?.analytics ?: false) }
    var marketing by remember { mutableStateOf(initial?.marketing ?: false) }

    Dialog(
        onDismissRequest = { onDismiss?.invoke() },
        properties = DialogProperties(
            dismissOnBackPress = onDismiss != null,
            dismissOnClickOutside = onDismiss != null,
        ),
    ) {
        Surface(
            shape = CardShape,
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(Paddings.card),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                AppCardTitle("Privacidade e cookies")
                AppCardBody(
                    "Usamos apenas o necessário para o aplicativo funcionar. " +
                        "Categorias opcionais, como análise de uso e anúncios, " +
                        "só serão ativadas se você aceitar — e você pode mudar " +
                        "de ideia a qualquer momento em Configurações, em " +
                        "\"Privacidade e Cookies\".",
                )
                AppCardBody(
                    "Hoje o Caminho com Deus funciona 100% offline, sem conta " +
                        "e sem anúncios. Sua escolha fica guardada neste " +
                        "aparelho (política de privacidade, versão " +
                        "${ConsentManager.POLICY_VERSION}).",
                )

                if (!customizing) {
                    Spacer(Modifier.height(Spacing.xs))
                    AppButton(
                        text = "Aceitar todos",
                        modifier = Modifier.fillMaxWidth(),
                        variant = AppButtonVariant.Primary,
                        onClick = { onSave(true, true) },
                    )
                    AppButton(
                        text = "Recusar opcionais",
                        modifier = Modifier.fillMaxWidth(),
                        variant = AppButtonVariant.Outlined,
                        onClick = { onSave(false, false) },
                    )
                    AppButton(
                        text = "Personalizar",
                        modifier = Modifier.fillMaxWidth(),
                        variant = AppButtonVariant.Outlined,
                        onClick = { customizing = true },
                    )
                } else {
                    ConsentCategoryRow(
                        category = ConsentCategory.ESSENTIAL,
                        checked = true,
                        enabled = false,
                        onCheckedChange = {},
                    )
                    ConsentCategoryRow(
                        category = ConsentCategory.ANALYTICS,
                        checked = analytics,
                        enabled = true,
                        onCheckedChange = { analytics = it },
                    )
                    ConsentCategoryRow(
                        category = ConsentCategory.MARKETING,
                        checked = marketing,
                        enabled = true,
                        onCheckedChange = { marketing = it },
                    )
                    Spacer(Modifier.height(Spacing.xs))
                    AppButton(
                        text = "Salvar escolhas",
                        modifier = Modifier.fillMaxWidth(),
                        variant = AppButtonVariant.Primary,
                        onClick = { onSave(analytics, marketing) },
                    )
                    AppButton(
                        text = "Voltar",
                        modifier = Modifier.fillMaxWidth(),
                        variant = AppButtonVariant.Ghost,
                        onClick = { customizing = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun ConsentCategoryRow(
    category: ConsentCategory,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                category.label,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleSmall,
            )
            AppCardBody(category.description)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}
