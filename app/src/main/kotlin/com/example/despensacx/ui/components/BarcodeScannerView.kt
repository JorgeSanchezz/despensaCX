package com.example.despensacx.ui.components

import android.util.Log
import android.view.ViewGroup
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun BarcodeScannerView(
    torchEnabled: Boolean = false,
    onBarcodeDetected: (String) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }
    val latestOnBarcodeDetected by rememberUpdatedState(onBarcodeDetected)
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }
    val barcodeScanner: BarcodeScanner = remember {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_EAN_13,
                    Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E
                )
                .build()
        )
    }
    var cameraControl: CameraControl? by remember { mutableStateOf(null) }
    var cameraProvider: ProcessCameraProvider? by remember { mutableStateOf(null) }

    // Para validación por consenso (evitar falsos positivos)
    val detectionLock = remember { Any() }
    val detectionHistory = remember { mutableListOf<String>() }

    LaunchedEffect(torchEnabled, cameraControl) {
        try {
            cameraControl?.enableTorch(torchEnabled)
        } catch (e: Exception) {
            Log.e("ScannerView", "Error toggling torch", e)
        }
    }

    DisposableEffect(lifecycleOwner) {
        onDispose {
            try {
                cameraControl?.enableTorch(false)
                cameraProvider?.unbindAll()
            } catch (e: Exception) {
                Log.e("ScannerView", "Error turning off torch on dispose", e)
            }
            try {
                barcodeScanner.close()
            } catch (e: Exception) {
                Log.e("ScannerView", "Error closing barcode scanner", e)
            }
            cameraExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }

            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val provider = cameraProviderFuture.get()
                cameraProvider = provider
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                            processImageProxy(barcodeScanner, imageProxy) { code ->
                                // Lógica de consenso: Necesitamos 3 detecciones idénticas
                                val confirmedCode = synchronized(detectionLock) {
                                    detectionHistory.add(code)
                                    if (detectionHistory.size >= 3) {
                                        val lastThree = detectionHistory.takeLast(3)
                                        if (lastThree.all { it == code }) {
                                            detectionHistory.clear()
                                            code
                                        } else {
                                            if (detectionHistory.size > 10) {
                                                detectionHistory.removeAt(0)
                                            }
                                            null
                                        }
                                    } else {
                                        null
                                    }
                                }
                                if (confirmedCode != null) {
                                    mainExecutor.execute {
                                        latestOnBarcodeDetected(confirmedCode)
                                    }
                                }
                            }
                        }
                    }

                try {
                    provider.unbindAll()
                    val camera = provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                    cameraControl = camera.cameraControl
                    cameraControl?.enableTorch(torchEnabled)
                } catch (e: Exception) {
                    Log.e("ScannerView", "Use case binding failed", e)
                }
            }, mainExecutor)

            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
private fun processImageProxy(
    barcodeScanner: BarcodeScanner,
    imageProxy: ImageProxy,
    onBarcodeDetected: (String) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage != null) {
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        barcodeScanner.process(image)
            .addOnSuccessListener { barcodes ->
                if (barcodes.isNotEmpty()) {
                    barcodes[0].rawValue?.let { onBarcodeDetected(it) }
                }
            }
            .addOnFailureListener {
                Log.e("ScannerView", "Barcode scanning failed", it)
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    } else {
        imageProxy.close()
    }
}
