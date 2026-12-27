package com.caminhocomdeus.data

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

/**
 * Categorias de consentimento (LGPD).
 *
 * - [ESSENTIAL]: sempre ativa (funcionamento e segurança do app).
 * - [ANALYTICS] e [MARKETING]: opcionais, DESLIGADAS por padrão e só
 *   podem ser usadas depois de o usuário aceitar explicitamente.
 */
enum class ConsentCategory(val id: String, val label: String, val description: String) {
    ESSENTIAL(
        "essenciais",
        "Essenciais",
        "Necessários para o aplicativo funcionar com segurança. Sempre ativos.",
    ),
    ANALYTICS(
        "desempenho_analytics",
        "Desempenho / Analytics",
        "Ajudam a entender como o aplicativo é usado, para melhorá-lo.",
    ),
    MARKETING(
        "marketing_anuncios",
        "Marketing / Anúncios",
        "Permitem anúncios e conteúdos de divulgação personalizados.",
    ),
}

/** Registro de uma escolha de consentimento do usuário. */
data class ConsentRecord(
    val analytics: Boolean,
    val marketing: Boolean,
    /** Data/hora da escolha em ISO 8601 (UTC). */
    val updatedAtIso: String,
    val policyVersion: String,
    val deviceId: String,
) {
    /** Essenciais são sempre ativos, sem opção de desligar. */
    val essential: Boolean get() = true

    fun isAllowed(category: ConsentCategory): Boolean = when (category) {
        ConsentCategory.ESSENTIAL -> true
        ConsentCategory.ANALYTICS -> analytics
        ConsentCategory.MARKETING -> marketing
    }

    fun toJson(): JSONObject = JSONObject()
        .put("device_id", deviceId)
        .put("policy_version", policyVersion)
        .put("updated_at", updatedAtIso)
        .put(
            "categories",
            JSONObject()
                .put(ConsentCategory.ESSENTIAL.id, true)
                .put(ConsentCategory.ANALYTICS.id, analytics)
                .put(ConsentCategory.MARKETING.id, marketing),
        )

    companion object {
        fun fromJson(json: JSONObject): ConsentRecord {
            val categories = json.getJSONObject("categories")
            return ConsentRecord(
                analytics = categories.optBoolean(ConsentCategory.ANALYTICS.id, false),
                marketing = categories.optBoolean(ConsentCategory.MARKETING.id, false),
                updatedAtIso = json.optString("updated_at"),
                policyVersion = json.optString("policy_version"),
                deviceId = json.optString("device_id"),
            )
        }
    }
}

/**
 * Consentimento de cookies/privacidade (LGPD).
 *
 * Estado atual do app: 100% offline, sem login, sem backend, sem
 * WebView e sem SDK de analytics/anúncios. Esta estrutura deixa o
 * consentimento pronto para o futuro, sem inventar backend:
 *
 * - A escolha fica salva localmente (SharedPreferences) como registro
 *   JSON estruturado (categorias, data/hora, versão da política e
 *   device_id), pronto para ser sincronizado com um backend quando
 *   ele existir (por usuário logado ou pelo device_id).
 * - [isAllowed] é o PONTO ÚNICO de verificação: nenhum script, pixel,
 *   SDK de analytics ou de anúncios pode ser carregado ou disparar
 *   eventos de uma categoria opcional sem passar por aqui e receber
 *   `true`. Antes da escolha do usuário, opcionais retornam `false`
 *   (bloqueio real por padrão).
 * - Revogar (salvar com opcionais desligados) atualiza o estado
 *   reativo imediatamente: quem observa [state] ou consulta
 *   [isAllowed] para de enviar eventos da categoria na hora.
 * - Se um dia o app usar WebView ou cookies HTTP de sessão, os
 *   cookies devem ser configurados com as flags obrigatórias
 *   HttpOnly, Secure e SameSite=Lax (ou Strict), e qualquer dado
 *   externo exibido na tela de consentimento deve ser sanitizado e
 *   URLs de redirecionamento validadas (proteção contra XSS/CSRF).
 *   Hoje todos os textos do consentimento são fixos do próprio app.
 */
object ConsentManager {
    /** Versão atual da política de privacidade. Mudou a política, pede de novo. */
    const val POLICY_VERSION = "1.0"

    private const val PREFS_NAME = "consentimento_privacidade"
    private const val KEY_RECORD_JSON = "registro_consentimento_json"
    private const val KEY_DEVICE_ID = "device_id"

    private val _state = mutableStateOf<ConsentRecord?>(null)

    /** Estado reativo do consentimento (null = ainda não escolheu). */
    val state: State<ConsentRecord?> = _state

    /** Carrega o registro salvo (chamar na abertura do app). */
    fun init(context: Context): ConsentRecord? {
        val record = current(context)
        _state.value = record
        return record
    }

    /** Registro salvo localmente, ou null se o usuário nunca escolheu. */
    fun current(context: Context): ConsentRecord? {
        val json = prefs(context).getString(KEY_RECORD_JSON, null) ?: return null
        return try {
            ConsentRecord.fromJson(JSONObject(json))
        } catch (error: Exception) {
            null
        }
    }

    /**
     * True se já existe escolha válida para a versão atual da política.
     * Se a política mudar de versão, o consentimento é pedido de novo.
     */
    fun hasConsent(context: Context): Boolean =
        current(context)?.policyVersion == POLICY_VERSION

    /**
     * Ponto único de bloqueio: categoria opcional só é permitida com
     * aceite explícito já registrado. Sem escolha, retorna false.
     */
    fun isAllowed(category: ConsentCategory): Boolean =
        _state.value?.isAllowed(category) ?: (category == ConsentCategory.ESSENTIAL)

    /** Salva a escolha (aceitar, personalizar ou revogar) e atualiza o estado. */
    fun save(context: Context, analytics: Boolean, marketing: Boolean): ConsentRecord {
        val record = ConsentRecord(
            analytics = analytics,
            marketing = marketing,
            updatedAtIso = nowIso(),
            policyVersion = POLICY_VERSION,
            deviceId = deviceId(context),
        )
        prefs(context).edit()
            .putString(KEY_RECORD_JSON, record.toJson().toString())
            .apply()
        _state.value = record
        return record
    }

    /** Revoga as categorias opcionais imediatamente. */
    fun revokeOptional(context: Context): ConsentRecord =
        save(context, analytics = false, marketing = false)

    /** Identificador anônimo do aparelho, gerado uma vez e guardado localmente. */
    fun deviceId(context: Context): String {
        val prefs = prefs(context)
        prefs.getString(KEY_DEVICE_ID, null)?.let { return it }
        val generated = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_DEVICE_ID, generated).apply()
        return generated
    }

    /** Data/hora da escolha formatada para exibição (dd/MM/aaaa HH:mm). */
    fun formatUpdatedAt(record: ConsentRecord): String {
        return try {
            val parsed = isoFormat().parse(record.updatedAtIso) ?: return record.updatedAtIso
            SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", Locale("pt", "BR")).format(parsed)
        } catch (error: Exception) {
            record.updatedAtIso
        }
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun nowIso(): String = isoFormat().format(Date())

    private fun isoFormat(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
}
