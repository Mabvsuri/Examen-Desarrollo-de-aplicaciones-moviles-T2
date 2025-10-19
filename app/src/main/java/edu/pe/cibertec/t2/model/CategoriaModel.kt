package edu.pe.cibertec.t2.model

import android.content.Context
import edu.pe.cibertec.t2.entity.Categoria
import edu.pe.cibertec.t2.repository.CategoriaRepository
import edu.pe.cibertec.t2.usecase.CategoriaUseCase

class CategoriaModel(context: Context) : CategoriaUseCase {
    private val repo = CategoriaRepository(context)
    override fun listarCategorias(): List<Categoria> = repo.listarCategorias()
}
