package com.example.despensacx.ui.screens.detalle

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.despensacx.data.ListaEntity
import com.example.despensacx.data.ProductoEntity
import com.example.despensacx.data.TicketFotoEntity
import com.example.despensacx.data.TiendaEntity
import com.example.despensacx.model.ProductoConTienda

@Composable
fun ConfirmarEliminarProductoDialog(
    producto: ProductoEntity,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Eliminar producto") },
        text = { Text("¿Deseas eliminar '${producto.descripcion}' de la lista?") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun ConfirmarEliminarSeleccionadosDialog(
    countSeleccionados: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Eliminar seleccionados") },
        text = {
            Text(
                "¿Deseas eliminar $countSeleccionados " +
                    "${if (countSeleccionados == 1) "producto seleccionado" else "productos seleccionados"} de la lista?"
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun TotalManualTiendaDialog(
    tienda: TiendaEntity,
    totalActual: Double?,
    onSave: (Double?) -> Unit,
    onDismiss: () -> Unit
) {
    var inputMonto by remember(tienda, totalActual) {
        mutableStateOf(totalActual?.toString() ?: "")
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Total manual para ${tienda.nombre}") },
        text = {
            Column {
                Text("Ingresa el monto total de esta tienda para sobreescribir la suma automática de sus productos.")
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = inputMonto,
                    onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) inputMonto = it },
                    label = { Text("Monto Total ($)") },
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(inputMonto.toDoubleOrNull()) }) {
                Text("Guardar Total")
            }
        },
        dismissButton = {
            Row {
                if (totalActual != null) {
                    TextButton(onClick = { onSave(null) }) {
                        Text("Suma automática")
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancelar") }
            }
        }
    )
}

@Composable
fun TotalManualListaDialog(
    listaActual: ListaEntity?,
    onSave: (Double?) -> Unit,
    onDismiss: () -> Unit
) {
    var inputMonto by remember(listaActual) {
        mutableStateOf(listaActual?.totalManual?.toString() ?: "")
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Total manual de la Lista") },
        text = {
            Column {
                Text("Ingresa el monto total global para esta lista si deseas sobreescribir el cálculo general.")
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = inputMonto,
                    onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) inputMonto = it },
                    label = { Text("Monto Total ($)") },
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(inputMonto.toDoubleOrNull()) }) {
                Text("Guardar Total")
            }
        },
        dismissButton = {
            Row {
                if (listaActual?.totalManual != null) {
                    TextButton(onClick = { onSave(null) }) {
                        Text("Suma automática")
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancelar") }
            }
        }
    )
}

@Composable
fun TiendaRequeridaDialog(
    onNavigateToTiendas: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tienda Requerida") },
        text = { Text("Para agregar un producto, primero debes registrar al menos una tienda (ej. Walmart, Mercado, etc.).") },
        confirmButton = {
            Button(onClick = {
                onDismiss()
                onNavigateToTiendas()
            }) {
                Text("Gestionar Tiendas")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun ExportarPdfDialog(
    tiendas: List<TiendaEntity>,
    agrupado: Map<Long, List<ProductoConTienda>>,
    onExportAll: () -> Unit,
    onExportStore: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Exportar Ticket PDF") },
        text = {
            Column {
                Text("Selecciona el formato del ticket:")
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        onDismiss()
                        onExportAll()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("TICKET COMPLETO")
                }
                Spacer(Modifier.height(8.dp))
                Text("O por tienda:", style = MaterialTheme.typography.labelSmall)
                tiendas.forEach { tienda ->
                    if (agrupado.containsKey(tienda.id)) {
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onExportStore(tienda.id)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(tienda.nombre.uppercase(), overflow = TextOverflow.Ellipsis, maxLines = 1)
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("CANCELAR") }
        }
    )
}

@Composable
fun SeleccionarTiendaParaFotoDialog(
    agrupado: Map<Long, List<ProductoConTienda>>,
    onSelectTienda: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿De qué tienda es el ticket?") },
        text = {
            Column {
                agrupado.forEach { (tiendaId, prods) ->
                    val tiendaNombre = prods.firstOrNull()?.tienda?.nombre ?: "Tienda"
                    TextButton(
                        onClick = {
                            onDismiss()
                            onSelectTienda(tiendaId)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(tiendaNombre)
                    }
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
fun TicketFotoViewerDialog(
    foto: TicketFotoEntity,
    onRequestDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ticket Real") },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
            ) {
                AsyncImage(
                    model = foto.fotoPath,
                    contentDescription = "Foto del ticket",
                    modifier = Modifier.fillMaxSize()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        },
        dismissButton = {
            TextButton(
                onClick = onRequestDelete,
                colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
            ) {
                Text("Eliminar Foto")
            }
        }
    )
}

@Composable
fun ConfirmarEliminarFotoTicketDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Eliminar foto del ticket") },
        text = { Text("¿Deseas eliminar esta foto de ticket?") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Eliminar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
