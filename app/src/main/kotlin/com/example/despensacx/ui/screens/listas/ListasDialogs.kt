package com.example.despensacx.ui.screens.listas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.despensacx.data.ListaEntity

@Composable
fun OrdenarListasDialog(
    ordenActual: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ordenar Listas Por") },
        text = {
            Column {
                val opciones = listOf("Fecha de Creación", "Orden Alfabético", "Presupuesto Total")
                opciones.forEachIndexed { index, title ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(index)
                                onDismiss()
                            }
                            .padding(16.dp)
                    ) {
                        RadioButton(selected = ordenActual == index, onClick = null)
                        Spacer(Modifier.width(8.dp))
                        Text(title)
                    }
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
fun RespaldoDialog(
    onExport: () -> Unit,
    onImport: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Respaldo y Restauración") },
        text = {
            Column {
                TextButton(
                    onClick = { onDismiss(); onExport() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.FileUpload, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Exportar Respaldo Completo (.zip)")
                }
                TextButton(
                    onClick = { onDismiss(); onImport() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Importar Respaldo (.zip o .json)")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun CrearEditarListaDialog(
    listaParaEditar: ListaEntity?,
    onConfirm: (nombre: String, presupuesto: Double) -> Unit,
    onDismiss: () -> Unit
) {
    var nombre by remember(listaParaEditar) { mutableStateOf(listaParaEditar?.nombre ?: "") }
    var presupuesto by remember(listaParaEditar) {
        val p = listaParaEditar?.presupuestoMaximo ?: 0.0
        mutableStateOf(if (p == 0.0) "" else if (p % 1.0 == 0.0) p.toInt().toString() else p.toString())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (listaParaEditar == null) "Nueva Lista de Compras" else "Editar Lista") },
        text = {
            Column {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre de la lista") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = presupuesto,
                    onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) presupuesto = it },
                    label = { Text("Presupuesto Máximo (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    prefix = { Text("$ ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (nombre.isNotBlank()) {
                    onConfirm(nombre, presupuesto.toDoubleOrNull() ?: 0.0)
                }
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun ConfirmarEliminarListaDialog(
    lista: ListaEntity,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Eliminar lista") },
        text = { Text("¿Deseas eliminar la lista '${lista.nombre}'?") },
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
fun ConfirmarDuplicarListaDialog(
    lista: ListaEntity,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Duplicar lista") },
        text = { Text("¿Deseas crear una copia de la lista '${lista.nombre}'?") },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Duplicar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
