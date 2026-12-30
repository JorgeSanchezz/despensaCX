package com.example.despensacx.ui.screens.membresias

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.despensacx.data.MembresiaEntity
import com.example.despensacx.ui.components.EmptyState
import com.example.despensacx.ui.components.membresias.MembresiaItem
import com.example.despensacx.viewmodel.GestionMembresiasViewModel
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionMembresiasScreen(
    viewModel: GestionMembresiasViewModel,
    onBack: () -> Unit
) {
    val membresias by viewModel.membresias.collectAsStateWithLifecycle()
    val tiendas by viewModel.tiendas.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showStorePicker by remember { mutableStateOf(false) }
    var showSourcePicker by remember { mutableStateOf(false) }
    var selectedTiendaIdForPhoto by remember { mutableLongStateOf(-1L) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedMembresiaForView by remember { mutableStateOf<MembresiaEntity?>(null) }
    var membresiaParaEliminar by remember { mutableStateOf<MembresiaEntity?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && photoUri != null && selectedTiendaIdForPhoto != -1L) {
            viewModel.guardarMembresia(selectedTiendaIdForPhoto, photoUri.toString())
            Toast.makeText(context, "Membresía guardada", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            photoUri?.let { cameraLauncher.launch(it) }
        } else {
            Toast.makeText(context, "El permiso de cámara es necesario para tomar fotos", Toast.LENGTH_LONG).show()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && selectedTiendaIdForPhoto != -1L) {
            val persistentUri = copyUriToInternalStorage(context, uri, selectedTiendaIdForPhoto)
            if (persistentUri != null) {
                viewModel.guardarMembresia(selectedTiendaIdForPhoto, persistentUri.toString())
                Toast.makeText(context, "Membresía guardada desde galería", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Membresías", fontWeight = FontWeight.ExtraBold) },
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
                onClick = {
                    if (tiendas.isEmpty()) {
                        Toast.makeText(context, "Primero debes registrar una tienda", Toast.LENGTH_LONG).show()
                    } else {
                        showStorePicker = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva Membresía")
            }
        }
    ) { innerPadding ->
        if (membresias.isEmpty()) {
            EmptyState(
                icon = Icons.Default.Badge,
                title = "Tarjetas de Membresía",
                description = "Guarda fotos de tus tarjetas de puntos o membresías para tenerlas siempre a la mano al pagar.",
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
                items(membresias, key = { it.id }) { membresia ->
                    val tienda = tiendas.find { it.id == membresia.tiendaId }
                    MembresiaItem(
                        membresia = membresia,
                        tienda = tienda,
                        onClick = { selectedMembresiaForView = membresia },
                        onEliminar = { membresiaParaEliminar = membresia }
                    )
                }
            }
        }
    }

    if (showStorePicker) {
        AlertDialog(
            onDismissRequest = { showStorePicker = false },
            title = { Text("Seleccionar Tienda") },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                ) {
                    items(tiendas) { tienda ->
                        TextButton(
                            onClick = {
                                showStorePicker = false
                                selectedTiendaIdForPhoto = tienda.id
                                showSourcePicker = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(tienda.nombre)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStorePicker = false }) { Text("Cancelar") }
            }
        )
    }

    if (showSourcePicker) {
        AlertDialog(
            onDismissRequest = { showSourcePicker = false },
            title = { Text("Origen de la foto") },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            showSourcePicker = false
                            val uri = generarUriMembresia(context, selectedTiendaIdForPhoto)
                            photoUri = uri
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                cameraLauncher.launch(uri)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null)
                        Spacer(Modifier.width(12.dp))
                        Text("Tomar Foto con Cámara")
                    }
                    TextButton(
                        onClick = {
                            showSourcePicker = false
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Collections, contentDescription = null)
                        Spacer(Modifier.width(12.dp))
                        Text("Seleccionar de Galería")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSourcePicker = false }) { Text("Cancelar") }
            }
        )
    }

    selectedMembresiaForView?.let { membresia ->
        val t = tiendas.find { it.id == membresia.tiendaId }
        MembresiaViewerDialog(
            fotoPath = membresia.fotoPath,
            tiendaNombre = t?.nombre ?: "Membresía",
            onDismiss = { selectedMembresiaForView = null }
        )
    }

    membresiaParaEliminar?.let { membresia ->
        AlertDialog(
            onDismissRequest = { membresiaParaEliminar = null },
            title = { Text("Eliminar Membresía") },
            text = { Text("¿Deseas eliminar la foto de esta membresía?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarMembresia(membresia)
                        membresiaParaEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { membresiaParaEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

private fun generarUriMembresia(context: Context, tiendaId: Long): Uri {
    val dir = File(context.filesDir, "membresias")
    if (!dir.exists()) dir.mkdirs()
    val file = File(dir, "membresia_${tiendaId}_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

private fun copyUriToInternalStorage(context: Context, uri: Uri, tiendaId: Long): Uri? {
    return try {
        val dir = File(context.filesDir, "membresias")
        if (!dir.exists()) dir.mkdirs()
        val destFile = File(dir, "membresia_${tiendaId}_${System.currentTimeMillis()}.jpg")

        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(destFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
        Uri.fromFile(destFile)
    } catch (e: Exception) {
        null
    }
}
