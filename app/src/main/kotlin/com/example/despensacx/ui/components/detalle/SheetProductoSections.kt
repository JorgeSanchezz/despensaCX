package com.example.despensacx.ui.components.detalle

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.despensacx.data.PrecioHistorico
import com.example.despensacx.data.ProductoEntity
import com.example.despensacx.model.Categoria
import com.example.despensacx.model.UnidadMedida
import com.example.despensacx.ui.components.BarcodeScannerView
import com.example.despensacx.utils.FormatUtils

@Composable
fun BannerEdicionRafaga(
    descripcion: String,
    onCancelar: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Editando: $descripcion",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(
                onClick = onCancelar,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text("Cancelar", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SheetScannerBox(
    torchEnabled: Boolean,
    onToggleTorch: () -> Unit,
    onClose: () -> Unit,
    onBarcodeScanned: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black)
    ) {
        BarcodeScannerView(torchEnabled = torchEnabled, onBarcodeDetected = onBarcodeScanned)

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        ) {
            IconButton(
                onClick = onToggleTorch,
                colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(
                    if (torchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                    contentDescription = "Flash",
                    tint = Color.White
                )
            }
            IconButton(
                onClick = onClose,
                colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar escáner", tint = Color.White)
            }
        }
    }
}

@Composable
fun SelectorCategoriaChips(
    selectedCategoria: String,
    onSelect: (String) -> Unit
) {
    Text("Categoría", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Categoria.entries.forEach { cat ->
            FilterChip(
                selected = selectedCategoria == cat.name,
                onClick = { onSelect(cat.name) },
                label = { Text(cat.nombre) },
                leadingIcon = { Icon(cat.icono, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
        }
    }
}

@Composable
fun SelectorUnidadChips(
    selectedUnidad: String,
    onSelect: (String) -> Unit
) {
    Text("Unidad", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        UnidadMedida.entries.forEach { un ->
            FilterChip(
                selected = selectedUnidad == un.name,
                onClick = { onSelect(un.name) },
                label = { Text(un.label) }
            )
        }
    }
}

@Composable
fun PreciosHistoricosRow(
    preciosHistoricos: List<PrecioHistorico>,
    onSelect: (PrecioHistorico) -> Unit
) {
    Text("Precios anteriores:", style = MaterialTheme.typography.labelMedium)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        preciosHistoricos.forEach { hist ->
            AssistChip(
                onClick = { onSelect(hist) },
                label = { Text("${hist.tiendaNombre}: ${FormatUtils.formatCurrency(hist.precio)}") }
            )
        }
    }
}

@Composable
fun ProductosRafagaRow(
    productos: List<ProductoEntity>,
    productoEnEdicion: ProductoEntity?,
    onToggleEdit: (ProductoEntity) -> Unit,
    onRequestDelete: (ProductoEntity) -> Unit
) {
    Text(
        text = "Agregados en esta sesión (${productos.size}):",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        productos.forEach { item ->
            val isEditing = productoEnEdicion?.id == item.id
            InputChip(
                selected = isEditing,
                onClick = { onToggleEdit(item) },
                label = {
                    Text(
                        text = if (item.precio > 0.0)
                            "${item.descripcion} (${FormatUtils.formatCurrency(item.precio)})"
                        else
                            item.descripcion,
                        fontWeight = if (isEditing) FontWeight.Bold else FontWeight.Normal
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = { onRequestDelete(item) },
                        modifier = Modifier.size(18.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Eliminar",
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            )
        }
    }
}
