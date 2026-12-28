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
import com.caminhocomdeus.ui.components.AppButtonSize
import com.caminhocomdeus.ui.components.AppButtonVariant
import com.caminhocomdeus.ui.components.AppScreen
import com.caminhocomdeus.ui.components.AppTextField
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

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
        name = "Ação da Cidadania (Natal Sem Fome)",
        description = "Combate à fome desde 1993, distribuindo alimentos e cestas a famílias em vulnerabilidade e pessoas sem comida em casa em todo o Brasil. Cada R$ 1 doado equivale a 1 prato de comida.",
        pixKey = "doe@natalsemfome.org.br",
    ),
    Institution(
        name = "Instituto EcoFaxina",
        description = "Retira lixo de praias, manguezais e mares no Brasil (Santos/SP), com ecobarreiras e reciclagem, ajudando a cuidar da criação e do país.",
        website = "https://www.institutoecofaxina.org.br/",
    ),
)

private val currencyFormat: NumberFormat =
    NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

/** Interpreta um valor digitado em reais (ex.: "40", "40,50", "1.000,00"). */
private fun parseAmount(text: String): Double? {
    val cleaned = text.trim().removePrefix("R$").trim().replace(" ", "")
    if (cleaned.isEmpty()) return null
    val normalized = if (cleaned.contains(",")) {
        cleaned.replace(".", "").replace(",", ".")
    } else {
        cleaned
    }
    return normalized.toDoubleOrNull()
}

/**
 * Tela de doações: o aplicativo não recebe nada.
 * A doação vai direto para a instituição escolhida pelo usuário.
 */
@Composable
fun DonationsScreen(onBack: () -> Unit = {}) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var copiedName by remember { mutableStateOf<String?>(null) }
    var amountText by remember { mutableStateOf("") }
    val pixInstitutions = institutions.filter { it.pixKey != null }
    val totalAmount = parseAmount(amountText)
    val amountInvalid = amountText.isNotBlank() && (totalAmount == null || totalAmount <= 0.0)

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
        item {
            AppCard {
                AppCardTitle("Dividir para todas")
                AppCardBody(
                    "Digite um valor total e o aplicativo calcula quanto vai para cada instituição com chave Pix. " +
                        "Atenção: o Pix não divide sozinho — são transferências separadas no aplicativo do seu banco. " +
                        "Aqui a gente só calcula e facilita: copie a chave de cada uma e faça os Pix um por um. " +
                        "O Instituto EcoFaxina fica fora da divisão porque não tem chave Pix pública; a doação para ele é pelo site oficial.",
                )
                AppTextField(
                    value = amountText,
                    onValueChange = { input ->
                        amountText = input.filter { it.isDigit() || it == ',' || it == '.' }
                    },
                    label = "Valor total (R$)",
                    placeholder = "Ex.: 40,00",
                    errorText = if (amountInvalid) {
                        "Digite um valor válido, maior que zero. Ex.: 40,00"
                    } else {
                        null
                    },
                )
                if (totalAmount != null && totalAmount > 0.0) {
                    val totalCents = (totalAmount * 100).roundToLong()
                    val baseCents = totalCents / pixInstitutions.size
                    val remainder = (totalCents % pixInstitutions.size).toInt()
                    pixInstitutions.forEachIndexed { index, institution ->
                        val cents = baseCents + if (index < remainder) 1 else 0
                        Text(
                            text = "${institution.name}: ${currencyFormat.format(cents / 100.0)}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        AppButton(
                            text = if (copiedName == institution.name) {
                                "Chave copiada ✓"
                            } else {
                                "Copiar chave Pix"
                            },
                            modifier = Modifier.fillMaxWidth(),
                            variant = AppButtonVariant.Secondary,
                            size = AppButtonSize.Medium,
                            onClick = {
                                clipboard.setText(AnnotatedString(institution.pixKey!!))
                                copiedName = institution.name
                            },
                        )
                    }
                }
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
