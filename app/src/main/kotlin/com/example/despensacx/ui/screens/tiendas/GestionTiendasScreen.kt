package com.example.despensacx.ui.screens.tiendas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.despensacx.data.TiendaEntity
import com.example.despensacx.ui.components.EmptyState
import com.example.despensacx.ui.components.tiendas.DialogTienda
import com.example.despensacx.ui.components.tiendas.TiendaItem
import com.example.despensacx.viewmodel.GestionTiendasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionTiendasScreen(
    viewModel: GestionTiendasViewModel,
    onBack: () -> Unit
) {
    val tiendas by viewModel.tiendas.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var tiendaParaEditar by remember { mutableStateOf<TiendaEntity?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<TiendaEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestionar Tiendas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { tiendaParaEditar = null; showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Nueva Tienda")
            }
        }
    ) { innerPadding ->
        if (tiendas.isEmpty()) {
            EmptyState(
                icon = Icons.Default.Store,
                title = "¿A dónde vamos hoy?",
                description = "Registra tus tiendas favoritas para organizar mejor tus compras por pasillos o locales.",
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
                items(tiendas, key = { it.id }) { tienda ->
                    TiendaItem(
                        tienda = tienda,
                        onEditar = { tiendaParaEditar = tienda; showDialog = true },
                        onEliminar = { showDeleteConfirm = tienda }
                    )
                }
            }
        }
    }

    if (showDialog) {
        DialogTienda(
            tienda = tiendaParaEditar,
            onDismiss = { showDialog = false },
            onConfirm = { nombre, color ->
                viewModel.guardarTienda(tiendaParaEditar, nombre, color)
                showDialog = false
            }
        )
    }

    showDeleteConfirm?.let { tienda ->
        var hasProducts by remember(tienda) { mutableStateOf<Boolean?>(null) }

        LaunchedEffect(tienda) {
            val count = viewModel.countProductosByTienda(tienda.id)
            hasProducts = count > 0
        }

        when (hasProducts) {
            true -> {
                AlertDialog(
                    onDismissRequest = { showDeleteConfirm = null },
                    title = { Text("Acción Bloqueada") },
                    text = { Text("No se puede eliminar la tienda porque tiene productos asociados en tus listas.") },
                    confirmButton = {
                        Button(onClick = { showDeleteConfirm = null }) { Text("Aceptar") }
                    }
                )
            }
            false -> {
                AlertDialog(
                    onDismissRequest = { showDeleteConfirm = null },
                    title = { Text("Eliminar Tienda") },
                    text = { Text("¿Deseas eliminar '${tienda.nombre}'?") },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.eliminarTienda(tienda)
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
            null -> Unit
        }
    }
}
