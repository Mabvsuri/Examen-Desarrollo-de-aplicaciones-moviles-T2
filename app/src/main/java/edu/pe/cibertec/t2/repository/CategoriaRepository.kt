package edu.pe.cibertec.t2.repository

import android.content.Context
import android.database.Cursor
import edu.pe.cibertec.t2.database.SqLiteConnection
import edu.pe.cibertec.t2.entity.Categoria
import edu.pe.cibertec.t2.usecase.CategoriaUseCase

class CategoriaRepository(context: Context) : CategoriaUseCase {
    private val dbHelper = SqLiteConnection(context)

    override fun listarCategorias(): List<Categoria> {
        val lista = mutableListOf<Categoria>()
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM categoria", null)

        if (cursor.moveToFirst()) {
            do {
                lista.add(
                    Categoria(
                        id_categoria = cursor.getInt(cursor.getColumnIndexOrThrow("id_categoria")),
                        nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                        icono = cursor.getString(cursor.getColumnIndexOrThrow("icono")),
                        color = cursor.getString(cursor.getColumnIndexOrThrow("color")),
                        limite_mensual = cursor.getDouble(cursor.getColumnIndexOrThrow("limite_mensual"))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return lista
    }
}
