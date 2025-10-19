package edu.pe.cibertec.t2.entity

data class Gasto(
    val id_gasto: Int = 0,
    val monto: Double,
    val descripcion: String?,
    val fecha: String?,
    val id_categoria: Int = 0,
    val nombre_categoria: String? = null
)
    