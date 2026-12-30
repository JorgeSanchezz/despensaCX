package com.example.despensacx.ui.screens.detalle

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.despensacx.data.ProductoEntity
import com.example.despensacx.data.TicketFotoEntity
import com.example.despensacx.data.TiendaEntity
import com.example.despensacx.model.ProductoConTienda
import com.example.despensacx.ui.components.EmptyState
import com.example.despensacx.ui.components.detalle.HeaderTienda
import com.example.despensacx.ui.components.detalle.ProductoItem
import com.example.despensacx.ui.components.detalle.SheetProducto
import com.example.despensacx.utils.PdfGenerator
import com.example.despensacx.viewmodel.DetalleListaViewModel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DetalleListaScreen(
    viewModel: DetalleListaViewModel,
    listaId: Long,
    onBack: () -> Unit,
    onNavigateToTiendas: () -> Unit
) {
    val listaActual by remember(listaId) { viewModel.getLista(listaId) }.collectAsStateWithLifecycle(initialValue = null)
    val tiendas by remember { viewModel.getTiendas() }.collectAsStateWithLifecycle(initialValue = emptyList())
    val productos by remember(listaId) { viewModel.getProductos(listaId) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val ticketFotos by remember(listaId) { viewModel.getTicketFotos(listaId) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val totalesTiendaList by remember(listaId) { viewModel.getTotalesTienda(listaId) }.collectAsStateWithLifecycle(initialValue = emptyList())

    val totalesTiendaMap = remember(totalesTiendaList) {
        totalesTiendaList.associate { it.tiendaId to it.totalManual }
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showAddSheet by remember { mutableStateOf(false) }
    var showNoTiendasDialog by remember { mutableStateOf(false) }
    var showPdfDialog by remember { mutableStateOf(false) }
    var showStorePickerForPhoto by remember { mutableStateOf(false) }
    var supermarketMode by remember { mutableStateOf(false) }

    var photoUriByCamera by remember { mutableStateOf<Uri?>(null) }
    var pendingTiendaIdForPhoto by remember { mutableLongStateOf(-1L) }
    var selectedPhotoViewer by remember { mutableStateOf<TicketFotoEntity?>(null) }
    var productoParaEditar by remember { mutableStateOf<ProductoEntity?>(null) }
    var productoParaEliminar by remember { mutableStateOf<ProductoEntity?>(null) }
    var showEliminarSeleccionadosConfirm by remember { mutableStateOf(false) }
    var showDeleteFotoConfirm by remember { mutableStateOf<TicketFotoEntity?>(null) }
    var ultimoTiendaIdAgregado by remember { mutableStateOf<Long?>(null) }
    var tiendaParaTotalManual by remember { mutableStateOf<TiendaEntity?>(null) }
    var showListaTotalManualDialog by remember { mutableStateOf(false) }

    val collapsedStores = remember { mutableStateMapOf<Long, Boolean>() }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && photoUriByCamera != null && pendingTiendaIdForPhoto != -1L) {
            viewModel.guardarFotoTicket(listaId, pendingTiendaIdForPhoto, photoUriByCamera.toString())
            Toast.makeText(context, "Foto del ticket guardada", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = photoUriByCamera
            if (uri != null && pendingTiendaIdForPhoto != -1L) {
                cameraLauncher.launch(uri)
            }
        } else {
            Toast.makeText(context, "El permiso de cámara es necesario para tomar fotos", Toast.LENGTH_LONG).show()
        }
    }

    fun launchTicketCamera(tiendaId: Long) {
        capturarFotoTicket(context, tiendaId) { uri, tId ->
            photoUriByCamera = uri
            pendingTiendaIdForPhoto = tId
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                cameraLauncher.launch(uri)
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    LaunchedEffect(supermarketMode) {
        if (supermarketMode) {
            Toast.makeText(context, "Modo Supermercado Activado", Toast.LENGTH_SHORT).show()
        }
    }

    val agrupado = remember(productos, tiendas) {
        productos.map { p ->
            val tienda = tiendas.find { it.id == p.tiendaId }
                ?: TiendaEntity(nombre = "General", color = "#9E9E9E", fechaRegistro = "", orden = 99)
            ProductoConTienda(p, tienda)
        }
            .sortedWith(
                compareBy<ProductoConTienda> { it.tienda.orden }
                    .thenBy { if (it.producto.precio > 0.0) 0 else 1 }
                    .thenBy { it.producto.id }
            )
            .groupBy { it.tienda.id }
    }

    val totalGeneral = remember(productos, totalesTiendaMap, listaActual, agrupado) {
        if (listaActual?.totalManual != null) {
            listaActual!!.totalManual!!
        } else {
            agrupado.entries.sumOf { (tiendaId, prods) ->
                totalesTiendaMap[tiendaId] ?: prods.filter { it.producto.seleccionado }
                    .sumOf { it.producto.precio * it.producto.cantidad }
            }
        }
    }

    val progreso = remember(productos, listaActual, totalGeneral) {
        val max = listaActual?.presupuestoMaximo ?: 0.0
        if (max > 0.0) {
            (totalGeneral / max).toFloat().coerceIn(0f, 1f)
        } else {
            if (productos.isEmpty()) 0f else productos.count { it.seleccionado }.toFloat() / productos.size
        }
    }

    val progresoAnimated by animateFloatAsState(
        targetValue = progreso,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "progreso_barra"
    )

    Scaffold(
        topBar = {
            DetalleListaTopBar(
                listaActual = listaActual,
                productos = productos,
                totalGeneral = totalGeneral,
                progresoAnimated = progresoAnimated,
                supermarketMode = supermarketMode,
                onBack = onBack,
                onToggleSupermarketMode = { supermarketMode = !supermarketMode },
                onTakeTicketPhoto = {
                    val tiendasEnUsoIds = agrupado.keys.toList()
                    if (tiendasEnUsoIds.isEmpty()) {
                        Toast.makeText(context, "No hay productos en la lista", Toast.LENGTH_SHORT).show()
                    } else if (tiendasEnUsoIds.size == 1) {
                        launchTicketCamera(tiendasEnUsoIds[0])
                    } else {
                        showStorePickerForPhoto = true
                    }
                },
                onEditListaTotalManual = { showListaTotalManualDialog = true },
                onSelectAll = { isChecked ->
                    viewModel.seleccionarTodos(listaId, isChecked, listaActual)
                },
                onDeleteSelected = { showEliminarSeleccionadosConfirm = true },
                onShare = {
                    scope.launch {
                        val texto = viewModel.construirTextoCompartir(listaId)
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, texto)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Compartir Lista"))
                    }
                },
                onExportPdf = { showPdfDialog = true }
            )
        },
        bottomBar = {
            AnimatedVisibility(
                visible = !supermarketMode,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                DetalleListaBottomBar(
                    totalGeneral = totalGeneral,
                    hasTotalManual = listaActual?.totalManual != null,
                    onEditTotalManual = { showListaTotalManualDialog = true }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (tiendas.isEmpty()) {
                        showNoTiendasDialog = true
                    } else {
                        productoParaEditar = null
                        showAddSheet = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Producto")
            }
        }
    ) { innerPadding ->
        if (productos.isEmpty()) {
            EmptyState(
                icon = Icons.Default.PostAdd,
                title = "Lista vacía",
                description = "Presiona el botón + para agregar productos a tu lista.",
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(innerPadding),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = 80.dp + innerPadding.calculateBottomPadding()
                )
            ) {
                agrupado.forEach { (_, listaProds) ->
                    val firstPct = listaProds.first()
                    val subtotalTienda = listaProds.filter { it.producto.seleccionado }
                        .sumOf { it.producto.precio * it.producto.cantidad }

                    val isCollapsed = collapsedStores[firstPct.tienda.id] ?: false

                    stickyHeader {
                        val fotoTienda = ticketFotos.find { it.tiendaId == firstPct.tienda.id }
                        val manualTiendaTotal = totalesTiendaMap[firstPct.tienda.id]
                        HeaderTienda(
                            nombre = firstPct.tienda.nombre,
                            color = firstPct.tienda.color,
                            subtotal = subtotalTienda,
                            totalManual = manualTiendaTotal,
                            fotoTicket = fotoTienda,
                            compactMode = supermarketMode,
                            isCollapsed = isCollapsed,
                            onToggleCollapse = { collapsedStores[firstPct.tienda.id] = !isCollapsed },
                            onVerFoto = { selectedPhotoViewer = it },
                            onEditTotalManual = { tiendaParaTotalManual = firstPct.tienda }
                        )
                    }

                    if (!isCollapsed) {
                        items(listaProds, key = { it.producto.id }) { pct ->
                            Box(modifier = Modifier.animateItem()) {
                                ProductoItem(
                                    pct = pct,
                                    compactMode = supermarketMode,
                                    onToggle = { seleccionado ->
                                        viewModel.toggleProducto(pct.producto, seleccionado, listaActual)
                                    },
                                    onEditar = {
                                        productoParaEditar = it
                                        showAddSheet = true
                                    },
                                    onEliminar = {
                                        productoParaEliminar = it
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val defaultTiendaId = remember(ultimoTiendaIdAgregado, productos, tiendas) {
        ultimoTiendaIdAgregado
            ?: (if (productos.isNotEmpty()) productos.last().tiendaId else tiendas.firstOrNull()?.id ?: -1L)
    }

    if (showAddSheet) {
        SheetProducto(
            producto = productoParaEditar,
            tiendas = tiendas,
            viewModel = viewModel,
            defaultTiendaId = defaultTiendaId,
            onDismiss = { showAddSheet = false },
            onConfirm = { prodExistente, desc, precio, cant, tiendaId, barcode, categoria, unidad, onResult ->
                viewModel.guardarProducto(
                    prodExistente ?: productoParaEditar,
                    listaId,
                    tiendaId,
                    desc,
                    precio,
                    cant,
                    listaActual,
                    barcode,
                    categoria,
                    unidad,
                    onSuccess = { productoGuardado ->
                        ultimoTiendaIdAgregado = tiendaId
                        onResult(productoGuardado)
                    }
                )
            }
        )
    }

    productoParaEliminar?.let { producto ->
        ConfirmarEliminarProductoDialog(
            producto = producto,
            onConfirm = {
                viewModel.eliminarProducto(producto, listaActual)
                productoParaEliminar = null
            },
            onDismiss = { productoParaEliminar = null }
        )
    }

    if (showEliminarSeleccionadosConfirm) {
        ConfirmarEliminarSeleccionadosDialog(
            countSeleccionados = productos.count { it.seleccionado },
            onConfirm = {
                viewModel.eliminarSeleccionados(listaId, listaActual)
                showEliminarSeleccionadosConfirm = false
            },
            onDismiss = { showEliminarSeleccionadosConfirm = false }
        )
    }

    tiendaParaTotalManual?.let { targetTienda ->
        TotalManualTiendaDialog(
            tienda = targetTienda,
            totalActual = totalesTiendaMap[targetTienda.id],
            onSave = { monto ->
                viewModel.setTotalManualTienda(listaId, targetTienda.id, monto, listaActual)
                tiendaParaTotalManual = null
            },
            onDismiss = { tiendaParaTotalManual = null }
        )
    }

    if (showListaTotalManualDialog) {
        TotalManualListaDialog(
            listaActual = listaActual,
            onSave = { monto ->
                viewModel.setTotalManualLista(listaActual, monto)
                showListaTotalManualDialog = false
            },
            onDismiss = { showListaTotalManualDialog = false }
        )
    }

    if (showNoTiendasDialog) {
        TiendaRequeridaDialog(
            onNavigateToTiendas = onNavigateToTiendas,
            onDismiss = { showNoTiendasDialog = false }
        )
    }

    if (showPdfDialog) {
        ExportarPdfDialog(
            tiendas = tiendas,
            agrupado = agrupado,
            onExportAll = {
                listaActual?.let { lista ->
                    val uri = PdfGenerator.generarTicketPDF(context, lista, agrupado)
                    uri?.let { abrirPDF(context, it) }
                }
            },
            onExportStore = { tiendaId ->
                listaActual?.let { lista ->
                    val uri = PdfGenerator.generarTicketPDF(context, lista, agrupado, tiendaId)
                    uri?.let { abrirPDF(context, it) }
                }
            },
            onDismiss = { showPdfDialog = false }
        )
    }

    if (showStorePickerForPhoto) {
        SeleccionarTiendaParaFotoDialog(
            agrupado = agrupado,
            onSelectTienda = { tiendaId ->
                launchTicketCamera(tiendaId)
            },
            onDismiss = { showStorePickerForPhoto = false }
        )
    }

    selectedPhotoViewer?.let { foto ->
        TicketFotoViewerDialog(
            foto = foto,
            onRequestDelete = { showDeleteFotoConfirm = foto },
            onDismiss = { selectedPhotoViewer = null }
        )
    }

    showDeleteFotoConfirm?.let { foto ->
        ConfirmarEliminarFotoTicketDialog(
            onConfirm = {
                viewModel.eliminarFotoTicket(foto)
                showDeleteFotoConfirm = null
                selectedPhotoViewer = null
            },
            onDismiss = { showDeleteFotoConfirm = null }
        )
    }
}

private fun capturarFotoTicket(context: Context, tiendaId: Long, onReady: (Uri, Long) -> Unit) {
    val ticketsDir = File(context.filesDir, "tickets")
    if (!ticketsDir.exists()) ticketsDir.mkdirs()

    val photoFile = File(ticketsDir, "ticket_${tiendaId}_${System.currentTimeMillis()}.jpg")
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
    onReady(uri, tiendaId)
}

private fun abrirPDF(context: Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Abrir Ticket"))
}
