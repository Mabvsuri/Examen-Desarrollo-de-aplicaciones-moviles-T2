package edu.pe.cibertec.t2.usecase

import edu.pe.cibertec.t2.entity.Gasto

interface GastoUseCase {
    fun agregarGasto(gasto: Gasto): Long
    fun listarGastos(): List<Gasto>
    fun eliminarGasto(idGasto: Int): Int
}
