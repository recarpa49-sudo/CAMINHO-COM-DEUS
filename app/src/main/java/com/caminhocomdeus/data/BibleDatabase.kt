package com.caminhocomdeus.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONObject

/**
 * Banco local (SQLite) do app.
 *
 * Tabela `versiculos`: importada dos assets JSON na primeira abertura
 * (traduções "matos", "tr" e "n4"), base para busca e favoritos futuros.
 * Tabelas `favoritos`, `anotacoes` e `progresso_leitura`: dados do usuário,
 * separados do texto bíblico para sobreviverem a atualizações de conteúdo.
 * A leitura em si continua pelos JSON dos assets (rápida e offline).
 */
class BibleDatabase(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "caminho_com_deus.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE versiculos (
                traducao TEXT NOT NULL,
                livro_slug TEXT NOT NULL,
                capitulo INTEGER NOT NULL,
                versiculo INTEGER NOT NULL,
                texto TEXT NOT NULL,
                PRIMARY KEY (traducao, livro_slug, capitulo, versiculo)
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE favoritos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                traducao TEXT NOT NULL,
                livro_slug TEXT NOT NULL,
                capitulo INTEGER NOT NULL,
                versiculo INTEGER NOT NULL,
                criado_em INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE anotacoes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                traducao TEXT NOT NULL,
                livro_slug TEXT NOT NULL,
                capitulo INTEGER NOT NULL,
                versiculo INTEGER,
                texto TEXT NOT NULL,
                criado_em INTEGER NOT NULL,
                atualizado_em INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE progresso_leitura (
                traducao TEXT NOT NULL,
                livro_slug TEXT NOT NULL,
                capitulo INTEGER NOT NULL,
                atualizado_em INTEGER NOT NULL,
                PRIMARY KEY (traducao, livro_slug)
            )
            """.trimIndent(),
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Versão 1: sem migrações ainda. Dados do usuário nunca são apagados.
    }

    companion object {
        @Volatile
        private var importing = false

        /**
         * Importa os versículos dos assets se a tabela estiver vazia.
         * Roda em thread de fundo; chamadas repetidas são ignoradas.
         */
        fun importIfNeeded(context: Context) {
            if (importing) return
            importing = true
            Thread {
                try {
                    val appContext = context.applicationContext
                    val db = BibleDatabase(appContext).writableDatabase
                    val count = db.rawQuery("SELECT COUNT(*) FROM versiculos", null).use {
                        if (it.moveToFirst()) it.getLong(0) else 0L
                    }
                    if (count == 0L) importAll(appContext, db)
                } catch (error: Exception) {
                    // Falha de importação não bloqueia a leitura pelos JSON.
                } finally {
                    importing = false
                }
            }.start()
        }

        private fun importAll(context: Context, db: SQLiteDatabase) {
            val values = ContentValues()
            db.beginTransaction()
            try {
                for (version in listOf("matos", "tr", "n4")) {
                    for (book in BibleRepository.loadBooks(context, version)) {
                        val root = JSONObject(
                            context.assets.open("biblia/$version/${book.slug}.json")
                                .bufferedReader().use { it.readText() },
                        )
                        val chapters = root.getJSONArray("capitulos")
                        for (chapterIndex in 0 until chapters.length()) {
                            val chapter = chapters.getJSONObject(chapterIndex)
                            val verses = chapter.getJSONArray("versiculos")
                            for (verseIndex in 0 until verses.length()) {
                                val verse = verses.getJSONObject(verseIndex)
                                values.clear()
                                values.put("traducao", version)
                                values.put("livro_slug", book.slug)
                                values.put("capitulo", chapter.getInt("numero"))
                                values.put("versiculo", verse.getInt("numero"))
                                values.put("texto", verse.getString("texto"))
                                db.insertWithOnConflict(
                                    "versiculos", null, values,
                                    SQLiteDatabase.CONFLICT_IGNORE,
                                )
                            }
                        }
                    }
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }
}
