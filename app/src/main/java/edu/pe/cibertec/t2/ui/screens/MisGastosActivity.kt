package edu.pe.cibertec.t2.ui.screens

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.pe.cibertec.t2.entity.Gasto
import edu.pe.cibertec.t2.model.GastoModel
import edu.pe.cibertec.t2.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*


@Composable
fun obtenerIconoParaCategoria(nombreCategoria: String?): ImageVector {
    return when (nombreCategoria) {
        "Alimentación" -> Icons.Filled.Fastfood
        "Transporte" -> Icons.Filled.DirectionsBus
        "Entretenimiento" -> Icons.Filled.Theaters
        "Vivienda" -> Icons.Filled.Home
        "Salud" -> Icons.Filled.HealthAndSafety
        "Café/Bebidas" -> Icons.Filled.LocalCafe
        "Compras" -> Icons.Filled.ShoppingCart
        "Otros" -> Icons.Filled.MoreHoriz
        else -> Icons.Filled.AttachMoney
    }
}

data class GastosUiState(
    val gastos: List<Gasto> = emptyList(),
    val total: Double = 0.0
)

@OptIn(ExperimentalMaterial3Api::class)
class MisGastosActivity : ComponentActivity() {

    private lateinit var gastoModel: GastoModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        gastoModel = GastoModel(this)

        setContent {
            MyApplicationTheme {
                val uiState by gastoModel.gastosState.collectAsState()

                MisGastosScreen(
                    uiState = uiState,
                    onDeleteGasto = { gasto ->
                        gastoModel.eliminarGasto(gasto.id_gasto)
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        gastoModel.refrescarGastos()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisGastosScreen(
    uiState: GastosUiState,
    onDeleteGasto: (Gasto) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val sheetState = rememberModalBottomSheetState()
    var gastoSeleccionado by remember { mutableStateOf<Gasto?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val numberFormatter = remember { java.text.NumberFormat.getCurrencyInstance(Locale("es", "PE")) }

    if (gastoSeleccionado != null) {
        ModalBottomSheet(
            onDismissRequest = { gastoSeleccionado = null },
            sheetState = sheetState
        ) {
            Column(Modifier.padding(bottom = 32.dp)) {
                ListItem(
                    headlineContent = { Text("Eliminar") },
                    leadingContent = { Icon(Icons.Default.Delete, contentDescription = "Eliminar") },
                    modifier = Modifier.clickable {
                        coroutineScope.launch { sheetState.hide() }.invokeOnCompletion {
                            showDeleteDialog = true
                        }
                    }
                )
                ListItem(
                    headlineContent = { Text("Cancelar") },
                    leadingContent = { Icon(Icons.Default.Close, contentDescription = "Cancelar") },
                    modifier = Modifier.clickable {
                        coroutineScope.launch { sheetState.hide() }.invokeOnCompletion {
                            gastoSeleccionado = null
                        }
                    }
                )
            }
        }
    }


    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Mis Gastos") },
                actions = {
                    FloatingActionButton(
                        onClick = {
                            val intent = Intent(context, RegistrarGastoActivity::class.java)
                            context.startActivity(intent)
                        },
                        containerColor = Color(0xFF1B5E20),
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Añadir Gasto", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.gastos) { gasto ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            gastoSeleccionado = gasto
                            coroutineScope.launch { sheetState.show() }
                        },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = obtenerIconoParaCategoria(gasto.nombre_categoria),
                                contentDescription = "Categoría",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = gasto.descripcion?.takeIf { it.isNotBlank() } ?: gasto.nombre_categoria ?: "Gasto",
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = try {
                                        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(gasto.fecha ?: "")
                                        dateFormatter.format(date)
                                    } catch (e: Exception) {
                                        gasto.fecha ?: "Fecha inválida"
                                    },
                                    fontSize = 14.sp
                                )
                            }
                            Text(
                                text = "-${numberFormatter.format(gasto.monto)}",
                                color = Color.Red,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total:", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(
                        text = "-${numberFormatter.format(uiState.total)}",
                        color = Color.Red,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        val gastoAEliminar = gastoSeleccionado
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false; gastoSeleccionado = null },
            title = { Text("Eliminar Gasto") },
            text = { Text("¿Deseas eliminar este gasto de ${numberFormatter.format(gastoAEliminar?.monto ?: 0)}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        gastoAEliminar?.let {
                            onDeleteGasto(it)
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("🗑 Gasto eliminado")
                            }
                        }
                        showDeleteDialog = false
                        gastoSeleccionado = null
                    }
                ) { Text("Sí, Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false; gastoSeleccionado = null }) { Text("No") }
            }
        )
    }
}
