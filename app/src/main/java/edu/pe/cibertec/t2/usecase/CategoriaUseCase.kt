package edu.pe.cibertec.t2.usecase

import edu.pe.cibertec.t2.entity.Categoria

interface CategoriaUseCase {
    fun listarCategorias(): List<Categoria>
}
