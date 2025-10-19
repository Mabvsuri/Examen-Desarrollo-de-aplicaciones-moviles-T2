package edu.pe.cibertec.t2.repository

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import edu.pe.cibertec.t2.database.SqLiteConnection
import edu.pe.cibertec.t2.entity.Gasto
import edu.pe.cibertec.t2.usecase.GastoUseCase

class GastoRepository(context: Context) : GastoUseCase {
    private val dbHelper = SqLiteConnection(context)

    override fun agregarGasto(gasto: Gasto): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues()
        values.put("monto", gasto.monto)
        values.put("descripcion", gasto.descripcion)
        values.put("fecha", gasto.fecha)
        values.put("id_categoria", gasto.id_categoria)

        val resultado = db.insert("gasto", null, values)
        db.close()
        return resultado
    }

    override fun listarGastos(): List<Gasto> {
        val lista = mutableListOf<Gasto>()
        val db = dbHelper.readableDatabase

        val sqlQuery = """
        SELECT 
            g.id_gasto, 
            g.monto, 
            g.descripcion, 
            g.fecha, 
            g.id_categoria,
            c.nombre as nombre_categoria  -- Traemos el nombre de la tabla categoria
        FROM gasto g
        INNER JOIN categoria c ON g.id_categoria = c.id_categoria -- Unimos las tablas
        ORDER BY g.id_gasto DESC -- Ordenamos por más recientes
    """

        val cursor: Cursor = db.rawQuery(sqlQuery, null)

        if (cursor.moveToFirst()) {
            do {
                lista.add(
                    Gasto(
                        id_gasto = cursor.getInt(cursor.getColumnIndexOrThrow("id_gasto")),
                        monto = cursor.getDouble(cursor.getColumnIndexOrThrow("monto")),
                        descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion")),
                        fecha = cursor.getString(cursor.getColumnIndexOrThrow("fecha")),
                        id_categoria = cursor.getInt(cursor.getColumnIndexOrThrow("id_categoria")),
                        nombre_categoria = cursor.getString(cursor.getColumnIndexOrThrow("nombre_categoria"))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return lista
    }

    override fun eliminarGasto(idGasto: Int): Int {
        val db = dbHelper.writableDatabase
        val filas = db.delete("gasto", "id_gasto = ?", arrayOf(idGasto.toString()))
        db.close()
        return filas
    }

    fun totalPorCategoriaMes(idCategoria: Int, mes: String): Double {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM(monto) as total FROM gasto WHERE id_categoria = ? AND substr(fecha, 6, 2) = ?",
            arrayOf(idCategoria.toString(), mes)
        )
        var total = 0.0
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"))
        }
        cursor.close()
        db.close()
        return total
    }

}
