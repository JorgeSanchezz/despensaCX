package com.example.despensacx.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.despensacx.data.AppDatabase
import com.example.despensacx.ui.navigation.DespensaNavHost
import com.example.despensacx.ui.theme.DespensaCXTheme
import com.example.despensacx.utils.ZipBackupHelper
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (!isGranted) {
                Toast.makeText(this, "El permiso de cámara es necesario para el escáner", Toast.LENGTH_LONG).show()
            }
        }

    private val exportarZipLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { uri ->
                    AppDatabase.databaseWriteExecutor.execute {
                        val ok = ZipBackupHelper.exportarRespaldoCompleto(this, uri)
                        runOnUiThread {
                            Toast.makeText(
                                this,
                                if (ok) "Respaldo completo (.zip) exportado con éxito" else "Error al exportar respaldo",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }

    private val importarRespaldoLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { uri ->
                    AppDatabase.databaseWriteExecutor.execute {
                        val ok = ZipBackupHelper.importarRespaldo(this, uri)
                        runOnUiThread {
                            Toast.makeText(
                                this,
                                if (ok) "Respaldo restaurado con éxito" else "Error al leer respaldo",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        super.onCreate(savedInstanceState)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        setContent {
            DespensaCXTheme {
                DespensaNavHost(
                    onExport = { abrirExportadorSAF() },
                    onImport = { abrirImportadorSAF() }
                )
            }
        }
    }

    private fun abrirExportadorSAF() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/zip"
            putExtra(Intent.EXTRA_TITLE, ZipBackupHelper.generarNombreDefectoRespaldo())
        }
        exportarZipLauncher.launch(intent)
    }

    private fun abrirImportadorSAF() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/zip", "application/json", "application/octet-stream"))
        }
        importarRespaldoLauncher.launch(intent)
    }
}
