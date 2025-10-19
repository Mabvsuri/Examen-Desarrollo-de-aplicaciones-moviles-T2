package edu.pe.cibertec.t2.entity

data class Categoria(
    val id_categoria: Int = 0,
    val nombre: String,
    val icono: String,
    val color: String,
    val limite_mensual: Double
)
