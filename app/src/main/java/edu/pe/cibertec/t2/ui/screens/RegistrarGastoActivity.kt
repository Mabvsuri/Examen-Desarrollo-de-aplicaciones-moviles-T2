package edu.pe.cibertec.t2.ui.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.pe.cibertec.t2.entity.Categoria
import edu.pe.cibertec.t2.entity.Gasto
import edu.pe.cibertec.t2.model.GastoModel
import edu.pe.cibertec.t2.repository.CategoriaRepository
import edu.pe.cibertec.t2.repository.GastoRepository
import edu.pe.cibertec.t2.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

data class RegistrarGastoState(
    val descripcion: String = "",
    val monto: String = "",
    val fecha: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val categoriaSeleccionada: Categoria? = null,
    val validationError: Pair<String, String>? = null
)

@OptIn(ExperimentalMaterial3Api::class)
class RegistrarGastoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val gastoModel = GastoModel(this)
        val categoriaRepo = CategoriaRepository(this)
        val gastoRepo = GastoRepository(this)

        setContent {
            MyApplicationTheme {
                var state by remember { mutableStateOf(RegistrarGastoState()) }
                val categorias by remember { mutableStateOf(categoriaRepo.listarCategorias()) }
                val coroutineScope = rememberCoroutineScope()
                val snackbarHostState = remember { SnackbarHostState() }
                val currencyFormatter = remember { NumberFormat.getCurrencyInstance(Locale("es", "PE")) }

                RegistrarGastoScreen(
                    state = state,
                    onStateChange = { newState -> state = newState },
                    categorias = categorias,
                    snackbarHostState = snackbarHostState,
                    onSaveClick = {
                        val montoDouble = state.monto.toDoubleOrNull()

                        if (state.categoriaSeleccionada == null) {
                            state = state.copy(validationError = "Categoría Requerida" to "Por favor, selecciona una categoría.")
                            return@RegistrarGastoScreen
                        }

                        if (montoDouble == null || montoDouble <= 0) {
                            state = state.copy(validationError = "Monto Inválido" to "El monto debe ser un número mayor a cero.")
                            return@RegistrarGastoScreen
                        }

                        val categoria = state.categoriaSeleccionada!!
                        val monto = montoDouble

                        val mesActual = state.fecha.substring(5, 7)
                        val totalActualCategoria = gastoRepo.totalPorCategoriaMes(categoria.id_categoria, mesActual)
                        val nuevoTotal = totalActualCategoria + monto
                        val limiteCategoria = categoria.limite_mensual

                        if (limiteCategoria > 0 && nuevoTotal > limiteCategoria) {
                            state = state.copy(
                                validationError = "Límite Excedido" to
                                        "No puedes registrar este gasto. Superarías el límite mensual para la categoría '${categoria.nombre}'.\n\n" +
                                        "Límite: ${currencyFormatter.format(limiteCategoria)}\n" +
                                        "Total actual: ${currencyFormatter.format(totalActualCategoria)}\n" +
                                        "Este gasto: ${currencyFormatter.format(monto)}"
                            )
                            return@RegistrarGastoScreen
                        }

                        val gasto = Gasto(
                            monto = monto,
                            descripcion = state.descripcion,
                            fecha = state.fecha,
                            id_categoria = categoria.id_categoria
                        )

                        gastoModel.agregarGasto(gasto)

                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                message = "✓ Gasto guardado correctamente",
                                duration = SnackbarDuration.Short
                            )
                        }

                        state = RegistrarGastoState()
                        finish()
                    }

                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarGastoScreen(
    state: RegistrarGastoState,
    onStateChange: (RegistrarGastoState) -> Unit,
    categorias: List<Categoria>,
    snackbarHostState: SnackbarHostState,
    onSaveClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val currencyFormatter = remember { NumberFormat.getCurrencyInstance(Locale("es", "PE")) }
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                val isWarning = data.visuals.message.startsWith("⚠")
                val backgroundColor = if (isWarning) Color(0xFFFFA000) else Color(0xFF388E3C)
                Snackbar(
                    snackbarData = data,
                    containerColor = backgroundColor,
                    contentColor = Color.White
                )
            }
        },
        topBar = { TopAppBar(title = { Text("Registrar Gasto") }) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.descripcion,
                onValueChange = { onStateChange(state.copy(descripcion = it)) },
                label = { Text("Descripción (Opcional)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.monto,
                onValueChange = { onStateChange(state.copy(monto = it)) },
                label = { Text("Monto (S/.)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            val fechaFormateada = try {
                val parsedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(state.fecha)
                dateFormatter.format(parsedDate!!)
            } catch (e: Exception) {
                state.fecha
            }

            OutlinedTextField(
                value = fechaFormateada,
                onValueChange = {},
                label = { Text("Fecha de Gasto") },
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Seleccionar fecha")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = state.categoriaSeleccionada?.nombre ?: "Seleccionar categoría",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    categorias.forEach { categoria ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = obtenerIconoParaCategoria(categoria.nombre),
                                        contentDescription = categoria.nombre,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(categoria.nombre, modifier = Modifier.weight(1f))
                                    Text(
                                        text = currencyFormatter.format(categoria.limite_mensual),
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                            },
                            onClick = {
                                onStateChange(state.copy(categoriaSeleccionada = categoria))
                                expanded = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(onClick = onSaveClick, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Guardar Gasto")
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val selectedDate = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = millis }
                        onStateChange(state.copy(fecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedDate.time)))
                    }
                    showDatePicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") } }
        ) { DatePicker(state = datePickerState) }
    }

    state.validationError?.let { (title, message) ->
        AlertDialog(
            onDismissRequest = { onStateChange(state.copy(validationError = null)) },
            title = { Text(title) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { onStateChange(state.copy(validationError = null)) }) {
                    Text("Entendido")
                }
            }
        )
    }
}
