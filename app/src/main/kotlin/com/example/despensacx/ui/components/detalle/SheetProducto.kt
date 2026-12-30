package com.example.despensacx.ui.components.detalle

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.despensacx.data.PrecioHistorico
import com.example.despensacx.data.ProductoEntity
import com.example.despensacx.data.TiendaEntity
import com.example.despensacx.viewmodel.DetalleListaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetProducto(
    producto: ProductoEntity?,
    tiendas: List<TiendaEntity>,
    viewModel: DetalleListaViewModel,
    defaultTiendaId: Long? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        productoExistente: ProductoEntity?,
        descripcion: String,
        precio: Double,
        cantidad: Double,
        tiendaId: Long,
        barcode: String?,
        categoria: String,
        unidad: String,
        onResult: (ProductoEntity) -> Unit
    ) -> Unit
) {
    var desc by remember { mutableStateOf(producto?.descripcion ?: "") }
    var precio by remember { mutableStateOf(if (producto?.precio == 0.0) "" else producto?.precio?.toString() ?: "") }
    var cantidad by remember {
        val c = producto?.cantidad ?: 1.0
        mutableStateOf(if (c % 1.0 == 0.0) c.toInt().toString() else c.toString())
    }
    val initialTiendaId = remember(producto, tiendas, defaultTiendaId) {
        producto?.tiendaId
            ?: (if (defaultTiendaId != null && tiendas.any { it.id == defaultTiendaId }) defaultTiendaId else tiendas.firstOrNull()?.id ?: -1L)
    }
    var selectedTiendaId by remember(initialTiendaId) { mutableLongStateOf(initialTiendaId) }
    var barcode by remember { mutableStateOf(producto?.barcode) }
    var categoria by remember { mutableStateOf(producto?.categoria ?: "GENERAL") }
    var unidad by remember { mutableStateOf(producto?.unidad ?: "PZA") }

    var showScanner by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var preciosHistoricos by remember { mutableStateOf<List<PrecioHistorico>>(emptyList()) }

    var modoRafaga by remember { mutableStateOf(false) }
    val productosAgregadosEnSesion = remember { mutableStateListOf<ProductoEntity>() }
    var productoEnEdicion by remember { mutableStateOf<ProductoEntity?>(null) }
    var productoParaEliminar by remember { mutableStateOf<ProductoEntity?>(null) }
    val descFocusRequester = remember { FocusRequester() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showScanner = true
        } else {
            Toast.makeText(context, "El permiso de cámara es necesario para el escáner", Toast.LENGTH_LONG).show()
        }
    }

    val cancelarEdicionRafaga = {
        productoEnEdicion = null
        desc = ""
        precio = ""
        cantidad = "1"
        barcode = null
        preciosHistoricos = emptyList()
    }

    val guardarEIncrementar = {
        if (desc.isNotBlank() && selectedTiendaId != -1L) {
            val pDouble = precio.toDoubleOrNull() ?: 0.0
            val cDouble = cantidad.toDoubleOrNull() ?: 1.0
            onConfirm(
                productoEnEdicion,
                desc,
                pDouble,
                cDouble,
                selectedTiendaId,
                barcode,
                categoria,
                unidad
            ) { productoGuardado ->
                if (productoEnEdicion != null) {
                    val index = productosAgregadosEnSesion.indexOfFirst { it.id == productoGuardado.id }
                    if (index != -1) {
                        productosAgregadosEnSesion[index] = productoGuardado
                    } else {
                        productosAgregadosEnSesion.add(productoGuardado)
                    }
                    productoEnEdicion = null
                } else {
                    productosAgregadosEnSesion.add(productoGuardado)
                }

                // Limpiar campos para el siguiente producto pero CONSERVAR la tienda seleccionada
                desc = ""
                precio = ""
                cantidad = "1"
                barcode = null
                preciosHistoricos = emptyList()

                scope.launch {
                    descFocusRequester.requestFocus()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            torchEnabled = false
            showScanner = false
            onDismiss()
        },
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        producto != null -> "Editar Producto"
                        productoEnEdicion != null -> "Editar en Ráfaga"
                        else -> "Nuevo Producto"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (producto == null) {
                    Spacer(Modifier.width(8.dp))
                    FilterChip(
                        selected = modoRafaga,
                        onClick = {
                            modoRafaga = !modoRafaga
                            if (!modoRafaga) {
                                cancelarEdicionRafaga()
                            }
                        },
                        label = { Text("Modo Ráfaga", fontWeight = FontWeight.SemiBold) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.FlashOn,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = if (modoRafaga) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }
            }

            if (modoRafaga && productoEnEdicion != null) {
                Spacer(Modifier.height(8.dp))
                BannerEdicionRafaga(
                    descripcion = productoEnEdicion?.descripcion.orEmpty(),
                    onCancelar = { cancelarEdicionRafaga() }
                )
            }

            Spacer(Modifier.height(16.dp))

            if (showScanner) {
                SheetScannerBox(
                    torchEnabled = torchEnabled,
                    onToggleTorch = { torchEnabled = !torchEnabled },
                    onClose = {
                        torchEnabled = false
                        showScanner = false
                    },
                    onBarcodeScanned = { code ->
                        barcode = code
                        torchEnabled = false
                        showScanner = false
                        scope.launch {
                            viewModel.buscarEnCatalogo(code)?.let {
                                desc = it.nombre
                                categoria = it.categoria
                                unidad = it.unidad
                            }
                            preciosHistoricos = viewModel.getPreciosHistoricos(code)
                        }
                    }
                )
                Spacer(Modifier.height(16.dp))
            }

            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("¿Qué vas a comprar?") },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(descFocusRequester),
                trailingIcon = {
                    IconButton(onClick = {
                        if (showScanner) {
                            torchEnabled = false
                            showScanner = false
                        } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                            showScanner = true
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Escanear")
                    }
                },
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )

            if (barcode != null) {
                Text(
                    text = "Código: $barcode",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            SelectorCategoriaChips(selectedCategoria = categoria, onSelect = { categoria = it })

            Spacer(Modifier.height(12.dp))
            SelectorUnidadChips(selectedUnidad = unidad, onSelect = { unidad = it })

            Spacer(Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = precio,
                    onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) precio = it },
                    label = { Text("Precio") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    prefix = { Text("$ ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                Spacer(Modifier.width(12.dp))
                OutlinedTextField(
                    value = cantidad,
                    onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) cantidad = it },
                    label = { Text("Cant.") },
                    modifier = Modifier.weight(0.6f),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }

            if (preciosHistoricos.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                PreciosHistoricosRow(
                    preciosHistoricos = preciosHistoricos,
                    onSelect = { hist ->
                        precio = hist.precio.toString()
                        selectedTiendaId = hist.tiendaId
                    }
                )
            }

            Spacer(Modifier.height(16.dp))

            var expandedTiendas by remember { mutableStateOf(false) }
            val currentTienda = tiendas.find { it.id == selectedTiendaId }

            ExposedDropdownMenuBox(
                expanded = expandedTiendas,
                onExpandedChange = { expandedTiendas = it }
            ) {
                OutlinedTextField(
                    value = currentTienda?.nombre ?: "Seleccionar tienda",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tienda") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTiendas) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedTiendas,
                    onDismissRequest = { expandedTiendas = false }
                ) {
                    tiendas.forEach { tienda ->
                        DropdownMenuItem(
                            text = { Text(tienda.nombre) },
                            onClick = {
                                selectedTiendaId = tienda.id
                                expandedTiendas = false
                            }
                        )
                    }
                }
            }

            if (modoRafaga && productosAgregadosEnSesion.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                ProductosRafagaRow(
                    productos = productosAgregadosEnSesion,
                    productoEnEdicion = productoEnEdicion,
                    onToggleEdit = { item ->
                        if (productoEnEdicion?.id == item.id) {
                            cancelarEdicionRafaga()
                        } else {
                            productoEnEdicion = item
                            desc = item.descripcion
                            precio = if (item.precio == 0.0) "" else item.precio.toString()
                            cantidad = if (item.cantidad % 1.0 == 0.0) item.cantidad.toInt().toString() else item.cantidad.toString()
                            selectedTiendaId = item.tiendaId
                            categoria = item.categoria
                            unidad = item.unidad
                            barcode = item.barcode
                        }
                    },
                    onRequestDelete = { productoParaEliminar = it }
                )
            }

            Spacer(Modifier.height(24.dp))

            if (modoRafaga && producto == null) {
                if (productoEnEdicion != null) {
                    Button(
                        onClick = { guardarEIncrementar() },
                        enabled = desc.isNotBlank() && selectedTiendaId != -1L,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("GUARDAR CAMBIOS DEL PRODUCTO", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (desc.isNotBlank() && selectedTiendaId != -1L) {
                                    val pDouble = precio.toDoubleOrNull() ?: 0.0
                                    val cDouble = cantidad.toDoubleOrNull() ?: 1.0
                                    onConfirm(
                                        null,
                                        desc,
                                        pDouble,
                                        cDouble,
                                        selectedTiendaId,
                                        barcode,
                                        categoria,
                                        unidad
                                    ) { }
                                }
                                onDismiss()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = if (productosAgregadosEnSesion.isEmpty()) "CANCELAR" else "FINALIZAR (${productosAgregadosEnSesion.size})",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = { guardarEIncrementar() },
                            enabled = desc.isNotBlank() && selectedTiendaId != -1L,
                            modifier = Modifier
                                .weight(1.2f)
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("SIGUIENTE ➔", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Button(
                    onClick = {
                        if (desc.isNotBlank() && selectedTiendaId != -1L) {
                            val pDouble = precio.toDoubleOrNull() ?: 0.0
                            val cDouble = cantidad.toDoubleOrNull() ?: 1.0
                            onConfirm(
                                producto,
                                desc,
                                pDouble,
                                cDouble,
                                selectedTiendaId,
                                barcode,
                                categoria,
                                unidad
                            ) { }
                            onDismiss()
                        }
                    },
                    enabled = desc.isNotBlank() && selectedTiendaId != -1L,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (producto == null) "GUARDAR PRODUCTO" else "ACTUALIZAR PRODUCTO",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    productoParaEliminar?.let { p ->
        AlertDialog(
            onDismissRequest = { productoParaEliminar = null },
            title = { Text("Eliminar producto") },
            text = { Text("¿Deseas eliminar '${p.descripcion}' de la lista?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarProducto(p)
                        productosAgregadosEnSesion.removeAll { it.id == p.id }
                        if (productoEnEdicion?.id == p.id) {
                            cancelarEdicionRafaga()
                        }
                        productoParaEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { productoParaEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
