package com.example.despensacx.ui.screens.catalogo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.despensacx.data.CatalogoProducto
import com.example.despensacx.ui.components.EmptyState
import com.example.despensacx.ui.components.catalogo.CatalogoItem
import com.example.despensacx.ui.components.catalogo.DialogCatalogo
import com.example.despensacx.viewmodel.GestionCatalogoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionCatalogoScreen(
    viewModel: GestionCatalogoViewModel,
    onBack: () -> Unit
) {
    val catalogo by viewModel.catalogo.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var productoParaEditar by remember { mutableStateOf<CatalogoProducto?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<CatalogoProducto?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catálogo de Productos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { productoParaEditar = null; showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo Producto")
            }
        }
    ) { innerPadding ->
        if (catalogo.isEmpty()) {
            EmptyState(
                icon = Icons.AutoMirrored.Filled.ListAlt,
                title = "Tu memoria de compras",
                description = "Aquí aparecerán todos los productos que escanees o registres manualmente.",
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(innerPadding),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = 88.dp + innerPadding.calculateBottomPadding()
                )
            ) {
                items(catalogo, key = { it.barcode }) { producto ->
                    CatalogoItem(
                        producto = producto,
                        onEditar = { productoParaEditar = producto; showDialog = true },
                        onEliminar = { showDeleteConfirm = producto }
                    )
                }
            }
        }
    }

    if (showDialog) {
        DialogCatalogo(
            producto = productoParaEditar,
            onDismiss = { showDialog = false },
            onConfirm = { prod ->
                viewModel.guardarProducto(prod)
                showDialog = false
            }
        )
    }

    showDeleteConfirm?.let { prod ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("Eliminar del Catálogo") },
            text = { Text("¿Deseas eliminar '${prod.nombre}' del catálogo global?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarProducto(prod)
                        showDeleteConfirm = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) { Text("Cancelar") }
            }
        )
    }
}
