package com.caminhocomdeus.ui.feedback

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.layout.fillMaxWidth
import com.caminhocomdeus.ui.components.AppButton
import com.caminhocomdeus.ui.components.AppButtonVariant
import com.caminhocomdeus.ui.components.AppCard
import com.caminhocomdeus.ui.components.AppCardBody
import com.caminhocomdeus.ui.components.AppCardTitle
import com.caminhocomdeus.ui.components.AppOptionCard
import com.caminhocomdeus.ui.components.AppScreen
import com.caminhocomdeus.ui.components.AppTextField

/** E-mail oficial que recebe os feedbacks do aplicativo. */
private const val FEEDBACK_EMAIL = "caminhocomdeus@muse.ai"

private val feedbackTypes = listOf(
    "Sugestão de livro evangélico",
    "Sugestão de livro católico",
    "Ideia para atualização",
    "Problema no app",
    "Outro",
)

/**
 * Tela de feedback: a pessoa escolhe o tipo, escreve a mensagem e
 * envia pelo próprio aplicativo de e-mail (Intent ACTION_SENDTO).
 * O app não envia nada sozinho nem guarda a mensagem.
 */
@Composable
fun FeedbackScreen(
    appVersion: String = "0.1.0",
    onBack: () -> Unit = {},
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedType by rememberSaveable { mutableStateOf(feedbackTypes.first()) }
    var message by rememberSaveable { mutableStateOf("") }
    var showEmptyWarning by rememberSaveable { mutableStateOf(false) }
    var emailCopied by rememberSaveable { mutableStateOf(false) }
    var noEmailApp by rememberSaveable { mutableStateOf(false) }

    AppScreen(
        title = "Feedback",
        subtitle = "Sua opinião ajuda o app a crescer",
        onBack = onBack,
    ) {
        item {
            AppCard {
                AppCardTitle("Conte pra gente")
                AppCardBody(
                    "Sugira um livro evangélico ou católico, uma ideia para a próxima " +
                        "atualização ou avise se algo não funcionou. " +
                        "Ao tocar em \"Enviar feedback\", o seu aplicativo de e-mail abre " +
                        "com a mensagem pronta — o envio é feito pelo seu próprio e-mail.",
                )
            }
        }
        item {
            AppCardTitle("Tipo de feedback")
        }
        items(feedbackTypes) { type ->
            AppOptionCard(
                title = type,
                onClick = { selectedType = type },
                selected = selectedType == type,
            )
        }
        item {
            AppCard {
                AppCardTitle("Sua mensagem")
                AppTextField(
                    value = message,
                    onValueChange = {
                        message = it
                        if (it.isNotBlank()) showEmptyWarning = false
                    },
                    label = "Mensagem",
                    placeholder = "Escreva aqui a sua sugestão ou o problema que encontrou…",
                    singleLine = false,
                    minLines = 5,
                    errorText = if (showEmptyWarning) {
                        "Escreva uma mensagem antes de enviar, por favor. 🙏"
                    } else {
                        null
                    },
                )
                AppButton(
                    text = "Enviar feedback",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (message.isBlank()) {
                            showEmptyWarning = true
                        } else {
                            noEmailApp = false
                            val subject = "[Caminho com Deus] $selectedType"
                            val body = message.trim() +
                                "\n\n—\nEnviado pelo aplicativo Caminho com Deus (versão $appVersion)"
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:$FEEDBACK_EMAIL")
                                putExtra(Intent.EXTRA_SUBJECT, subject)
                                putExtra(Intent.EXTRA_TEXT, body)
                            }
                            try {
                                context.startActivity(intent)
                            } catch (e: android.content.ActivityNotFoundException) {
                                noEmailApp = true
                            }
                        }
                    },
                )
                if (noEmailApp) {
                    AppCardBody(
                        "Não encontramos um aplicativo de e-mail neste aparelho. " +
                            "Você pode copiar o nosso e-mail abaixo e enviar de onde preferir.",
                    )
                }
            }
        }
        item {
            AppCard {
                AppCardTitle("Prefere enviar por conta própria?")
                AppCardBody("Nosso e-mail de feedback é:")
                Text(
                    text = FEEDBACK_EMAIL,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                AppButton(
                    text = if (emailCopied) "E-mail copiado ✓" else "Copiar e-mail",
                    modifier = Modifier.fillMaxWidth(),
                    variant = AppButtonVariant.Secondary,
                    onClick = {
                        clipboard.setText(AnnotatedString(FEEDBACK_EMAIL))
                        emailCopied = true
                    },
                )
            }
        }
    }
}
