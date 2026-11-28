package com.example.minhalistadecompras

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "compras.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL("""
            CREATE TABLE listas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE itens (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                lista_id INTEGER NOT NULL,
                nome TEXT NOT NULL,
                quantidade INTEGER NOT NULL CHECK(quantidade > 0),
                valor_esperado INTEGER,
                valor_real INTEGER,
                FOREIGN KEY(lista_id)
                    REFERENCES listas(id)
                    ON DELETE CASCADE
            )
        """.trimIndent())
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // Futuras atualizações do banco serão feitas aqui.
    }

    fun inserirLista(nome: String): Long {

        if (nome.isBlank()) return -1L

        val valores = ContentValues().apply {
            put("nome", nome.trim())
        }

        return writableDatabase.insert(
            "listas",
            null,
            valores
        )
    }

    fun buscarListas(): List<Pair<Long, String>> {

        val listas = mutableListOf<Pair<Long, String>>()

        readableDatabase.rawQuery(
            "SELECT id, nome FROM listas ORDER BY id DESC",
            null
        ).use { cursor ->

            while (cursor.moveToNext()) {
                val id = cursor.getLong(0)
                val nome = cursor.getString(1)

                listas.add(Pair(id, nome))
            }
        }

        return listas
    }


    fun inserirItem(
        listaId: Long,
        nome: String,
        quantidade: Int,
        valorEsperado: Long?,
        valorReal: Long?
    ): Long {

        if (nome.isBlank() || quantidade <= 0) return -1L

        val valores = ContentValues().apply {
            put("lista_id", listaId)
            put("nome", nome.trim())
            put("quantidade", quantidade)

            if (valorEsperado != null)
                put("valor_esperado", valorEsperado)
            else
                putNull("valor_esperado")

            if (valorReal != null)
                put("valor_real", valorReal)
            else
                putNull("valor_real")
        }

        return writableDatabase.insert(
            "itens",
            null,
            valores
        )
    }

    fun buscarItens(listaId: Long): List<ItemCompra> {

        val itens = mutableListOf<ItemCompra>()

        readableDatabase.rawQuery(
            """
        SELECT id, lista_id, nome, quantidade,
               valor_esperado, valor_real
        FROM itens
        WHERE lista_id = ?
        ORDER BY id DESC
        """.trimIndent(),
            arrayOf(listaId.toString())
        ).use { cursor ->

            while (cursor.moveToNext()) {

                val esperado =
                    if (cursor.isNull(4)) null
                    else cursor.getLong(4)

                val real =
                    if (cursor.isNull(5)) null
                    else cursor.getLong(5)

                itens.add(
                    ItemCompra(
                        id = cursor.getLong(0),
                        listaId = cursor.getLong(1),
                        nome = cursor.getString(2),
                        quantidade = cursor.getInt(3),
                        valorEsperado = esperado,
                        valorReal = real
                    )
                )
            }
        }

        return itens
    }


    fun atualizarItem(
        id: Long,
        nome: String,
        quantidade: Int,
        valorEsperado: Long?,
        valorReal: Long?
    ): Boolean {

        if (nome.isBlank() || quantidade <= 0) return false

        val valores = ContentValues().apply {
            put("nome", nome.trim())
            put("quantidade", quantidade)

            if (valorEsperado != null) {
                put("valor_esperado", valorEsperado)
            } else {
                putNull("valor_esperado")
            }

            if (valorReal != null) {
                put("valor_real", valorReal)
            } else {
                putNull("valor_real")
            }
        }

        val linhasAlteradas = writableDatabase.update(
            "itens",
            valores,
            "id = ?",
            arrayOf(id.toString())
        )

        return linhasAlteradas > 0
    }

    fun excluirItem(id: Long): Boolean {

        val linhasExcluidas = writableDatabase.delete(
            "itens",
            "id = ?",
            arrayOf(id.toString())
        )

        return linhasExcluidas > 0
    }


    fun excluirLista(id: Long): Boolean {

        val linhasExcluidas = writableDatabase.delete(
            "listas",
            "id = ?",
            arrayOf(id.toString())
        )

        return linhasExcluidas > 0
    }


}
