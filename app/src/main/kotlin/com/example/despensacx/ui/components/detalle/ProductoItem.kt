package com.example.despensacx.ui.components.detalle

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.despensacx.data.ProductoEntity
import com.example.despensacx.data.TiendaEntity
import com.example.despensacx.model.Categoria
import com.example.despensacx.model.ProductoConTienda
import com.example.despensacx.model.UnidadMedida
import com.example.despensacx.ui.theme.DespensaCXTheme
import com.example.despensacx.utils.FormatUtils

@Composable
fun ProductoItem(
    pct: ProductoConTienda,
    compactMode: Boolean = false,
    onToggle: (Boolean) -> Unit,
    onEditar: (ProductoEntity) -> Unit,
    onEliminar: (ProductoEntity) -> Unit
) {
    val p = pct.producto
    val sinPrecio = p.precio == 0.0
    
    // Jerarquía de opacidad
    val itemAlpha = when {
        !p.seleccionado -> 0.5f
        else -> 1.0f
    }
    
    val textDecoration = TextDecoration.None
    val categoria = try { Categoria.valueOf(p.categoria) } catch (e: Exception) { Categoria.GENERAL }
    val unidad = try { UnidadMedida.valueOf(p.unidad).label } catch(e: Exception) { "" }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (!p.seleccionado) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (p.seleccionado) 0.dp else 2.dp
        ),
        border = null
    ) {
        Row(
            modifier = Modifier
                .padding(if (compactMode) 16.dp else 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = p.seleccionado,
                onCheckedChange = onToggle,
                modifier = if (compactMode) Modifier.scale(1.5f) else Modifier
            )
            
            if (!compactMode) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = itemAlpha)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoria.icono,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = itemAlpha),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                val cantStr = if (p.cantidad % 1.0 == 0.0) p.cantidad.toInt().toString() else p.cantidad.toString()
                Text(
                    text = if (compactMode) "$cantStr $unidad ${p.descripcion}" else p.descripcion,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compactMode) 20.sp else 16.sp,
                    textDecoration = textDecoration,
                    modifier = Modifier.alpha(itemAlpha),
                    color = if (sinPrecio) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
                if (!compactMode) {
                    Text(
                        text = "$cantStr $unidad x ${FormatUtils.formatCurrency(p.precio)}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.alpha(itemAlpha)
                    )
                }
            }
            
            if (!compactMode) {
                Column(horizontalAlignment = Alignment.End) {
                    if (sinPrecio) {
                        Text(
                            text = FormatUtils.formatCurrency(0.0),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.alpha(itemAlpha),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = FormatUtils.formatCurrency(p.precio * p.cantidad),
                            fontWeight = FontWeight.ExtraBold,
                            textDecoration = textDecoration,
                            modifier = Modifier.alpha(itemAlpha),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row {
                        IconButton(onClick = { onEditar(p) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onEliminar(p) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "ProductoItem Normal", showBackground = true)
@Preview(name = "ProductoItem Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ProductoItemPreview() {
    val tienda = TiendaEntity(id = 1L, nombre = "Superama", color = "#2E7D32", fechaRegistro = "2026-12-01", orden = 0)
    val producto = ProductoEntity(
        id = 1L,
        listaId = 1L,
        tiendaId = 1L,
        descripcion = "Leche Deslactosada 1L",
        precio = 32.50,
        cantidad = 2.0,
        seleccionado = true,
        categoria = "LACTEOS",
        unidad = "LT"
    )
    DespensaCXTheme(dynamicColor = false) {
        ProductoItem(
            pct = ProductoConTienda(producto, tienda),
            compactMode = false,
            onToggle = {},
            onEditar = {},
            onEliminar = {}
        )
    }
}

@Preview(name = "ProductoItem Modo Super", showBackground = true)
@Composable
private fun ProductoItemCompactPreview() {
    val tienda = TiendaEntity(id = 1L, nombre = "Superama", color = "#2E7D32", fechaRegistro = "2026-12-01", orden = 0)
    val producto = ProductoEntity(
        id = 2L,
        listaId = 1L,
        tiendaId = 1L,
        descripcion = "Manzana Gala",
        precio = 48.0,
        cantidad = 1.5,
        seleccionado = false,
        categoria = "FRUTAS_VERDURAS",
        unidad = "KG"
    )
    DespensaCXTheme(dynamicColor = false) {
        ProductoItem(
            pct = ProductoConTienda(producto, tienda),
            compactMode = true,
            onToggle = {},
            onEditar = {},
            onEliminar = {}
        )
    }
}
