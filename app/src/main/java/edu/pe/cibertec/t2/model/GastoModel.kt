package edu.pe.cibertec.t2.model

import android.content.Context
import edu.pe.cibertec.t2.entity.Gasto
import edu.pe.cibertec.t2.repository.GastoRepository
import edu.pe.cibertec.t2.ui.screens.GastosUiState
import edu.pe.cibertec.t2.usecase.GastoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GastoModel(context: Context) {

    private val repo: GastoUseCase = GastoRepository(context)


    private val _gastosState = MutableStateFlow(GastosUiState())
    val gastosState: StateFlow<GastosUiState> = _gastosState.asStateFlow()

    init {
        refrescarGastos()
    }

    fun refrescarGastos() {
        val gastos = repo.listarGastos()
        val total = gastos.sumOf { it.monto }
        _gastosState.value = GastosUiState(gastos = gastos, total = total)
    }
    fun agregarGasto(gasto: Gasto) {
        repo.agregarGasto(gasto)
        refrescarGastos()
    }

    fun eliminarGasto(idGasto: Int) {
        repo.eliminarGasto(idGasto)
        refrescarGastos()
    }
}
