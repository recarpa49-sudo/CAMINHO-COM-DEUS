package com.caminhocomdeus.data

import android.content.Context
import org.json.JSONObject
import java.text.Normalizer

/** Livro bíblico disponível nos assets do app. */
data class BibleBook(
    val slug: String,
    val name: String,
    val chapters: Int,
    val testament: String = "",
)

/**
 * Leitura offline das traduções em assets/biblia:
 * "matos" = Bíblia Católica, Pe. Manuel de Matos Soares (73 livros,
 * domínio público/CC0); "tr"/"n4" = Bíblia Livre BLIVRE 2025.1.0
 * (66 livros, CC BY 3.0 BR). Créditos nos arquivos de índice.
 */
object BibleRepository {
    private var cachedSlug: String? = null
    private var cachedBook: JSONObject? = null

    fun loadBooks(context: Context, version: String = "tr"): List<BibleBook> {
        val index = if (version == "matos") "biblia/livros-catolica.json" else "biblia/livros.json"
        val root = JSONObject(readAsset(context, index))
        val array = root.getJSONArray("livros")
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            BibleBook(
                slug = item.getString("slug"),
                name = item.getString("nome"),
                chapters = item.getInt("capitulos"),
                testament = item.optString("testamento"),
            )
        }
    }

    /** Texto do capítulo com versículos numerados; com busca, resultados no livro. */
    fun chapterText(
        context: Context,
        slug: String,
        chapter: Int,
        query: String,
        version: String = "tr",
    ): String {
        val book = loadBook(context, slug, version) ?: return ""
        val chapters = book.getJSONArray("capitulos")
        if (query.isNotBlank()) return search(book, query)
        if (chapter !in 1..chapters.length()) return ""
        val chapterObject = chapters.getJSONObject(chapter - 1)
        val verses = chapterObject.getJSONArray("versiculos")
        val title = chapterObject.optString("titulo")
        val lines = mutableListOf<String>()
        if (title.isNotBlank()) lines.add(title)
        for (index in 0 until verses.length()) {
            val verse = verses.getJSONObject(index)
            lines.add("${verse.getInt("numero")}  ${verse.getString("texto")}")
        }
        return lines.joinToString("\n\n")
    }

    private fun search(book: JSONObject, query: String): String {
        val needle = normalize(query)
        val chapters = book.getJSONArray("capitulos")
        val results = mutableListOf<String>()
        for (chapterIndex in 0 until chapters.length()) {
            val chapter = chapters.getJSONObject(chapterIndex)
            val verses = chapter.getJSONArray("versiculos")
            for (verseIndex in 0 until verses.length()) {
                val verse = verses.getJSONObject(verseIndex)
                val text = verse.getString("texto")
                if (normalize(text).contains(needle)) {
                    results.add(
                        "${book.getString("livro")} ${chapter.getInt("numero")}:" +
                            "${verse.getInt("numero")}  $text",
                    )
                    if (results.size >= 100) return results.joinToString("\n\n")
                }
            }
        }
        return if (results.isEmpty()) "Nenhum versículo encontrado neste livro."
        else results.joinToString("\n\n")
    }

    private fun loadBook(context: Context, slug: String, version: String): JSONObject? {
        if (cachedSlug == "$version/$slug") return cachedBook
        return try {
            val book = JSONObject(readAsset(context, "biblia/$version/$slug.json"))
            cachedSlug = "$version/$slug"
            cachedBook = book
            book
        } catch (error: Exception) {
            null
        }
    }

    private fun readAsset(context: Context, path: String): String =
        context.assets.open(path).bufferedReader().use { it.readText() }

    private fun normalize(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
}
