package com.example.despensacx.ui.screens.archivadas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.despensacx.data.ListaEntity
import com.example.despensacx.ui.components.EmptyState
import com.example.despensacx.ui.components.listas.ListaItem
import com.example.despensacx.viewmodel.ListasArchivadasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListasArchivadasScreen(
    viewModel: ListasArchivadasViewModel,
    onBack: () -> Unit,
    onNavigateToDetalle: (Long) -> Unit
) {
    val listasArchivadas by viewModel.listasArchivadas.collectAsStateWithLifecycle()
    val resumenes by viewModel.resumenesListas.collectAsStateWithLifecycle()
    val totalesEfectivos by viewModel.totalesEfectivosListas.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf<ListaEntity?>(null) }
    var showRestoreConfirm by remember { mutableStateOf<ListaEntity?>(null) }

    val filtradas = remember(listasArchivadas, searchQuery) {
        listasArchivadas.filter {
            it.nombre.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Listas Archivadas") },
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
                placeholder = { Text("Buscar en archivados...") },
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

            if (listasArchivadas.isEmpty() && searchQuery.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.Archive,
                    title = "Archivo vacío",
                    description = "Aquí aparecerán las listas que ya no necesites tener a la mano.",
                    modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp + innerPadding.calculateBottomPadding())
                ) {
                    items(filtradas, key = { it.id }) { lista ->
                        val total = totalesEfectivos[lista.id]
                            ?: resumenes[lista.id]?.let { if (it.totalSeleccionado > 0) it.totalSeleccionado else it.total }
                            ?: 0.0
                        ListaItem(
                            lista = lista,
                            total = total,
                            onClick = { onNavigateToDetalle(lista.id) },
                            onEliminar = { showDeleteConfirm = lista }
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showRestoreConfirm = lista }) {
                                Text("DESARCHIVAR")
                            }
                        }
                    }
                }
            }
        }
    }

    showRestoreConfirm?.let { lista ->
        AlertDialog(
            onDismissRequest = { showRestoreConfirm = null },
            title = { Text("Desarchivar Lista") },
            text = { Text("¿Deseas devolver la lista '${lista.nombre}' a las activas?") },
            confirmButton = {
                Button(onClick = {
                    viewModel.desarchivarLista(lista)
                    showRestoreConfirm = null
                }) {
                    Text("Desarchivar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirm = null }) { Text("Cancelar") }
            }
        )
    }

    showDeleteConfirm?.let { lista ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("Eliminar definitivamente") },
            text = { Text("¿Estás seguro de eliminar '${lista.nombre}'? Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarLista(lista)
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
