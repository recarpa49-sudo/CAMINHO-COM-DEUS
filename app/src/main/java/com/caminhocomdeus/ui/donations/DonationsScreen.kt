package com.caminhocomdeus.ui.donations

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import com.caminhocomdeus.ui.components.AppButton
import com.caminhocomdeus.ui.components.AppCard
import com.caminhocomdeus.ui.components.AppCardBody
import com.caminhocomdeus.ui.components.AppCardTitle
import com.caminhocomdeus.ui.components.AppScreen

/** Instituição confiável que recebe doações diretamente. */
private data class Institution(
    val name: String,
    val description: String,
    val pixKey: String? = null,
    val website: String? = null,
)

private val institutions = listOf(
    Institution(
        name = "Missão Portas Abertas",
        description = "Ajuda cristãos perseguidos no mundo todo, com comida, água, Bíblias e socorro emergencial.",
        pixKey = "pix@portasabertas.org.br",
    ),
    Institution(
        name = "Cáritas Brasileira",
        description = "Organismo da Igreja Católica que ajuda famílias pobres, migrantes e refugiados no Brasil.",
        pixKey = "doe@caritas.org.br",
    ),
    Institution(
        name = "AACD",
        description = "Reabilitação de crianças e adultos com deficiência física, conhecida pelo Teleton.",
        pixKey = "doador@aacd.org.br",
    ),
    Institution(
        name = "Instituto EcoFaxina",
        description = "Retira lixo de praias, manguezais e mares no Brasil (Santos/SP), com ecobarreiras e reciclagem, ajudando a cuidar da criação e do país.",
        website = "https://www.institutoecofaxina.org.br/",
    ),
)

/**
 * Tela de doações: o aplicativo não recebe nada.
 * A doação vai direto para a instituição escolhida pelo usuário.
 */
@Composable
fun DonationsScreen(onBack: () -> Unit = {}) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var copiedName by remember { mutableStateOf<String?>(null) }

    AppScreen(
        title = "Doações",
        subtitle = "Escolha para quem doar",
        onBack = onBack,
    ) {
        item {
            AppCard {
                AppCardTitle("Sua doação vai direto para a instituição")
                AppCardBody(
                    "O Caminho com Deus não recebe nenhum valor. Ao copiar a chave Pix e doar no aplicativo do seu banco, " +
                        "o dinheiro vai direto para a instituição que você escolher. " +
                        "Antes de confirmar, confira no banco se o nome do recebedor é o da instituição.",
                )
            }
        }
        items(institutions) { institution ->
            AppCard {
                AppCardTitle(institution.name)
                AppCardBody(institution.description)
                if (institution.pixKey != null) {
                    Text(
                        text = "Chave Pix: ${institution.pixKey}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    AppButton(
                        text = if (copiedName == institution.name) "Chave copiada ✓" else "Copiar chave Pix",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            clipboard.setText(AnnotatedString(institution.pixKey))
                            copiedName = institution.name
                        },
                    )
                } else if (institution.website != null) {
                    AppCardBody("A doação é feita pelo site oficial da instituição.")
                    AppButton(
                        text = "Abrir site oficial",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(institution.website)),
                            )
                        },
                    )
                }
            }
        }
    }
}
