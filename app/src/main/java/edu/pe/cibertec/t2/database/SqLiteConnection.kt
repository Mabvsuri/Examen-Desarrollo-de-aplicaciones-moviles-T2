package edu.pe.cibertec.t2.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class SqLiteConnection(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {

        // Tabla CATEGORÍA
        val createCategoria = """
            CREATE TABLE categoria (
                id_categoria INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                icono TEXT,
                color TEXT,
                limite_mensual REAL
            )
        """.trimIndent()

        // Tabla GASTO
        val createGasto = """
            CREATE TABLE gasto (
                id_gasto INTEGER PRIMARY KEY AUTOINCREMENT,
                monto REAL NOT NULL,
                descripcion TEXT,
                fecha TEXT NOT NULL,
                id_categoria INTEGER NOT NULL,
                FOREIGN KEY(id_categoria) REFERENCES categoria(id_categoria)
            )
        """.trimIndent()

        db.execSQL(createCategoria)
        db.execSQL(createGasto)

        // CATEGORÍAS PREDEFINIDAS
        db.execSQL("""
            INSERT INTO categoria (nombre, icono, color, limite_mensual) VALUES
            ('Alimentación', '🍽', 'Verde', 800.00),
            ('Transporte', '🚌', 'Azul', 300.00),
            ('Entretenimiento', '🎬', 'Púrpura', 200.00),
            ('Vivienda', '🏠', 'Rojo', 1500.00),
            ('Salud', '💊', 'Rojo', 400.00),
            ('Café/Bebidas', '☕', 'Café', 150.00),
            ('Compras', '🛒', 'Naranja', 500.00),
            ('Otros', '📦', 'Gris', 300.00)
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS gasto")
        db.execSQL("DROP TABLE IF EXISTS categoria")
        onCreate(db)
    }

    companion object {
        private const val DATABASE_NAME = "misfinanzas.db"
        private const val DATABASE_VERSION = 1
    }
}
