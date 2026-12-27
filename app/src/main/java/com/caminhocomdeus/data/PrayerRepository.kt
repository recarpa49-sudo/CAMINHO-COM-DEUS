package com.caminhocomdeus.data

import android.content.Context
import org.json.JSONArray

/** Oração do Banco de 100 Orações V1 (assets/oracoes/oracoes.json). */
data class Prayer(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val recommendedTime: String?,
    val tags: List<String>,
    val availability: String,
    val text: String,
)

/** Categoria de orações com nome amigável e quantidade. */
data class PrayerCategory(
    val id: String,
    val name: String,
    val count: Int,
)

/**
 * Leitura offline das 100 orações (OR001–OR100), todas disponíveis
 * para as experiências Evangélica e Católica ("ambas").
 */
object PrayerRepository {
    private var cached: List<Prayer>? = null

    /** Nomes amigáveis das categorias, na ordem de exibição. */
    val categoryNames: Map<String, String> = linkedMapOf(
        "manha" to "Orações da manhã",
        "antes_refeicao" to "Antes das refeições",
        "depois_refeicao" to "Depois das refeições",
        "noite" to "Orações da noite",
        "agradecimento" to "Agradecimento",
        "familia" to "Pela família",
        "protecao" to "Proteção",
        "momentos_dificeis" to "Momentos difíceis",
        "saude_bem_estar" to "Saúde e bem-estar",
        "fortalecer_fe" to "Fortalecer a fé",
        "sabedoria_orientacao" to "Sabedoria e orientação",
        "momentos_especiais" to "Momentos especiais",
    )

    fun loadPrayers(context: Context): List<Prayer> {
        cached?.let { return it }
        val json = context.assets.open("oracoes/oracoes.json")
            .bufferedReader().use { it.readText() }
        val array = JSONArray(json)
        val prayers = List(array.length()) { index ->
            val item = array.getJSONObject(index)
            val tagsArray = item.getJSONArray("tags")
            Prayer(
                id = item.getString("id"),
                title = item.getString("titulo"),
                category = item.getString("categoria"),
                description = item.getString("descricao"),
                recommendedTime = if (item.isNull("horario_recomendado")) null
                else item.getString("horario_recomendado"),
                tags = List(tagsArray.length()) { tagsArray.getString(it) },
                availability = item.getString("disponibilidade"),
                text = item.getString("texto"),
            )
        }
        cached = prayers
        return prayers
    }

    /** Categorias presentes nas orações, com contagem, na ordem definida. */
    fun categories(prayers: List<Prayer>): List<PrayerCategory> =
        categoryNames.entries.mapNotNull { (id, name) ->
            val count = prayers.count { it.category == id }
            if (count == 0) null else PrayerCategory(id, name, count)
        }

    fun prayersInCategory(prayers: List<Prayer>, categoryId: String): List<Prayer> =
        prayers.filter { it.category == categoryId }
}
