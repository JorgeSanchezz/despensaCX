package com.example.despensacx.ui.screens.listas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.despensacx.data.ListaEntity
import com.example.despensacx.ui.components.EmptyState
import com.example.despensacx.ui.components.listas.SwipeableListaItem
import com.example.despensacx.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onNavigateToTiendas: () -> Unit,
    onNavigateToCatalogo: () -> Unit,
    onNavigateToMembresias: () -> Unit,
    onNavigateToArchivados: () -> Unit,
    onNavigateToEstadisticas: () -> Unit,
    onNavigateToComparador: () -> Unit,
    onNavigateToDetalle: (Long) -> Unit
) {
    val listasActivas by viewModel.listasActivas.collectAsStateWithLifecycle()
    val resumenes by viewModel.resumenesListas.collectAsStateWithLifecycle()
    val totalesEfectivos by viewModel.totalesEfectivosListas.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var ordenActual by remember { mutableIntStateOf(0) }
    var showMenu by remember { mutableStateOf(false) }
    var showOrderDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var listaParaEditar by remember { mutableStateOf<ListaEntity?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<ListaEntity?>(null) }
    var showDuplicateConfirm by remember { mutableStateOf<ListaEntity?>(null) }

    val filtradas = remember(listasActivas, searchQuery, ordenActual) {
        listasActivas.filter {
            it.nombre.contains(searchQuery, ignoreCase = true) || it.fechaCreacion.contains(searchQuery)
        }.let {
            when (ordenActual) {
                0 -> it.sortedByDescending { l -> l.fechaCreacion }
                1 -> it.sortedBy { l -> l.nombre.lowercase() }
                2 -> it.sortedByDescending { l -> l.presupuestoMaximo }
                else -> it
            }
        }
    }

    val listState = rememberLazyListState()
    var shouldScrollToTop by remember { mutableStateOf(false) }

    LaunchedEffect(listasActivas) {
        if (shouldScrollToTop) {
            listState.animateScrollToItem(0)
            shouldScrollToTop = false
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Mis Listas de Compras", fontWeight = FontWeight.ExtraBold) },
                actions = {
                    IconButton(onClick = { showOrderDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Ordenar")
                    }
                    IconButton(onClick = { showMenu = !showMenu }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Más opciones")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Gestionar Tiendas") },
                            leadingIcon = { Icon(Icons.Default.Store, contentDescription = null) },
                            onClick = { showMenu = false; onNavigateToTiendas() }
                        )
                        DropdownMenuItem(
                            text = { Text("Gestionar Catálogo") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = null) },
                            onClick = { showMenu = false; onNavigateToCatalogo() }
                        )
                        DropdownMenuItem(
                            text = { Text("Gestionar Membresías") },
                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                            onClick = { showMenu = false; onNavigateToMembresias() }
                        )
                        DropdownMenuItem(
                            text = { Text("Listas Archivadas") },
                            leadingIcon = { Icon(Icons.Default.Archive, contentDescription = null) },
                            onClick = { showMenu = false; onNavigateToArchivados() }
                        )
                        DropdownMenuItem(
                            text = { Text("Estadísticas") },
                            leadingIcon = { Icon(Icons.Default.BarChart, contentDescription = null) },
                            onClick = { showMenu = false; onNavigateToEstadisticas() }
                        )
                        DropdownMenuItem(
                            text = { Text("Comparar Precios") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null) },
                            onClick = { showMenu = false; onNavigateToComparador() }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Respaldo y Restauración") },
                            leadingIcon = { Icon(Icons.Default.Backup, contentDescription = null) },
                            onClick = { showMenu = false; showBackupDialog = true }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { listaParaEditar = null; showCreateDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva Lista")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .consumeWindowInsets(innerPadding)
                .imePadding()
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                placeholder = { Text("Buscar por nombre o fecha...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar")
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )

            if (listasActivas.isEmpty() && searchQuery.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.ShoppingBag,
                    title = "¿Todo listo para comprar?",
                    description = "Aún no tienes listas activas. Crea una nueva para empezar a organizar tus compras.",
                    modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 88.dp + innerPadding.calculateBottomPadding())
                ) {
                    items(filtradas, key = { it.id }) { lista ->
                        val total = totalesEfectivos[lista.id]
                            ?: resumenes[lista.id]?.let { if (it.totalSeleccionado > 0) it.totalSeleccionado else it.total }
                            ?: 0.0
                        SwipeableListaItem(
                            lista = lista,
                            total = total,
                            onClick = { onNavigateToDetalle(lista.id) },
                            onEditar = { listaParaEditar = it; showCreateDialog = true },
                            onDuplicar = { showDuplicateConfirm = it },
                            onEliminar = { showDeleteConfirm = it },
                            onArchivar = {
                                viewModel.archivarLista(it, true)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Lista archivada",
                                        actionLabel = "DESHACER",
                                        duration = SnackbarDuration.Long
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.archivarLista(it, false)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showOrderDialog) {
        OrdenarListasDialog(
            ordenActual = ordenActual,
            onSelect = { ordenActual = it },
            onDismiss = { showOrderDialog = false }
        )
    }

    if (showBackupDialog) {
        RespaldoDialog(
            onExport = onExport,
            onImport = onImport,
            onDismiss = { showBackupDialog = false }
        )
    }

    if (showCreateDialog) {
        CrearEditarListaDialog(
            listaParaEditar = listaParaEditar,
            onConfirm = { nombre, presupuesto ->
                val esNueva = listaParaEditar == null
                viewModel.guardarLista(listaParaEditar, nombre, presupuesto)
                showCreateDialog = false
                if (esNueva) {
                    ordenActual = 0
                    searchQuery = ""
                    shouldScrollToTop = true
                    scope.launch {
                        listState.animateScrollToItem(0)
                    }
                }
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    showDeleteConfirm?.let { lista ->
        ConfirmarEliminarListaDialog(
            lista = lista,
            onConfirm = {
                viewModel.eliminarLista(lista)
                showDeleteConfirm = null
            },
            onDismiss = { showDeleteConfirm = null }
        )
    }

    showDuplicateConfirm?.let { lista ->
        ConfirmarDuplicarListaDialog(
            lista = lista,
            onConfirm = {
                viewModel.duplicarLista(lista)
                showDuplicateConfirm = null
                ordenActual = 0
                searchQuery = ""
                shouldScrollToTop = true
                scope.launch {
                    listState.animateScrollToItem(0)
                }
            },
            onDismiss = { showDuplicateConfirm = null }
        )
    }
}
