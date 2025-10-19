package edu.pe.cibertec.t2.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {

    fun obtenerFechaActual(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date())
    }

    fun obtenerMes(fecha: String): String {
        return fecha.substring(3, 5)
    }
}
