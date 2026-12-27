package com.caminhocomdeus.data

import android.content.Context
import org.json.JSONObject

data class BookChapter(val number: Int, val title: String, val text: String)
data class Book(val title: String, val author: String, val source: String, val chapters: List<BookChapter>)

/** Livro "O Peregrino" (John Bunyan) em assets/livros, leitura offline. */
object BookRepository {
    private var cached: Book? = null
    fun loadBook(context: Context): Book {
        cached?.let { return it }
        val root = JSONObject(
            context.assets.open("livros/o-peregrino.json").bufferedReader().use { it.readText() },
        )
        val array = root.getJSONArray("capitulos")
        val book = Book(
            title = root.optString("titulo", "O Peregrino"),
            author = root.optString("autor", "John Bunyan"),
            source = root.optString("fonte"),
            chapters = List(array.length()) { index ->
                val item = array.getJSONObject(index)
                BookChapter(item.getInt("numero"), item.optString("titulo"), item.getString("texto"))
            },
        )
        cached = book
        return book
    }
}
