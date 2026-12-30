package com.example.despensacx.ui.screens.detalle

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.despensacx.R
import com.example.despensacx.data.ListaEntity
import com.example.despensacx.data.ProductoEntity
import com.example.despensacx.ui.theme.DespensaCXTheme
import com.example.despensacx.utils.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleListaTopBar(
    listaActual: ListaEntity?,
    productos: List<ProductoEntity>,
    totalGeneral: Double,
    progresoAnimated: Float,
    supermarketMode: Boolean,
    showBackButton: Boolean = true,
    onBack: () -> Unit,
    onToggleSupermarketMode: () -> Unit,
    onTakeTicketPhoto: () -> Unit,
    onEditListaTotalManual: () -> Unit,
    onSelectAll: (Boolean) -> Unit,
    onDeleteSelected: () -> Unit,
    onShare: () -> Unit,
    onExportPdf: () -> Unit
) {
    Column {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Detalle de Lista")
                    if (supermarketMode) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary,
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text("MODO SÚPER", modifier = Modifier.padding(horizontal = 4.dp))
                        }
                    }
                }
            },
            navigationIcon = {
                if (showBackButton) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            },
            actions = {
                IconButton(onClick = onToggleSupermarketMode) {
                    Icon(
                        if (supermarketMode) Icons.Default.ShoppingCartCheckout else Icons.Default.ShoppingCart,
                        contentDescription = "Modo Supermercado"
                    )
                }
                if (!supermarketMode) {
                    IconButton(onClick = onTakeTicketPhoto) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = "Tomar foto del ticket")
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = if (supermarketMode) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = if (supermarketMode) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                actionIconContentColor = if (supermarketMode) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                navigationIconContentColor = if (supermarketMode) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
            )
        )

        AnimatedVisibility(
            visible = !supermarketMode,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            listaActual?.let { lista ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lista.nombre + if (lista.archivada) stringResource(R.string.archivada_suffix) else "",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Artículos: ${productos.count { it.seleccionado }}/${productos.size}",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (lista.presupuestoMaximo > 0) {
                            val excedido = totalGeneral > lista.presupuestoMaximo
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.clickable { onEditListaTotalManual() }
                            ) {
                                Text(
                                    text = (if (lista.totalManual != null) "✏️ " else "") + FormatUtils.formatCurrency(totalGeneral),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (excedido) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "/ ${FormatUtils.formatCurrency(lista.presupuestoMaximo)}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    val estaExcedido = lista.presupuestoMaximo > 0 && totalGeneral > lista.presupuestoMaximo

                    LinearProgressIndicator(
                        progress = { progresoAnimated },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = if (estaExcedido) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        trackColor = if (estaExcedido) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                    )
                }
            }
        }

        AnimatedVisibility(visible = !supermarketMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val allSelected = productos.isNotEmpty() && productos.all { it.seleccionado }
                val hasSelectedProducts = productos.any { it.seleccionado }

                Checkbox(
                    checked = allSelected,
                    onCheckedChange = onSelectAll
                )
                Text("Seleccionar todos", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)

                if (hasSelectedProducts) {
                    IconButton(onClick = onDeleteSelected) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar seleccionados",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }

                TextButton(onClick = onShare) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Compartir")
                }
                IconButton(onClick = onExportPdf) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Exportar PDF")
                }
            }
        }
    }
}

@Composable
fun DetalleListaBottomBar(
    totalGeneral: Double,
    hasTotalManual: Boolean,
    onEditTotalManual: () -> Unit
) {
    Surface(
        tonalElevation = 8.dp,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onEditTotalManual() }
            ) {
                Text(
                    text = if (hasTotalManual) "TOTAL MANUAL (LISTA)" else "TOTAL SELECCIONADO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = (if (hasTotalManual) "✏️ " else "") + FormatUtils.formatCurrency(totalGeneral),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar total manual de la lista",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Preview(name = "DetalleListaTopBar Light", showBackground = true)
@Preview(name = "DetalleListaTopBar Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun DetalleListaTopBarPreview() {
    val lista = ListaEntity(
        id = 1L,
        nombre = "Despensa Quincenal",
        fechaCreacion = "2026-12-29",
        fechaModificacion = "2026-12-29",
        archivada = false,
        presupuestoMaximo = 2000.0
    )
    val productos = listOf(
        ProductoEntity(id = 1L, listaId = 1L, tiendaId = 1L, descripcion = "Leche", precio = 32.0, cantidad = 2.0, seleccionado = true),
        ProductoEntity(id = 2L, listaId = 1L, tiendaId = 1L, descripcion = "Pan", precio = 48.0, cantidad = 1.0, seleccionado = false)
    )
    DespensaCXTheme(dynamicColor = false) {
        Column {
            DetalleListaTopBar(
                listaActual = lista,
                productos = productos,
                totalGeneral = 1280.0,
                progresoAnimated = 0.64f,
                supermarketMode = false,
                onBack = {},
                onToggleSupermarketMode = {},
                onTakeTicketPhoto = {},
                onEditListaTotalManual = {},
                onSelectAll = {},
                onDeleteSelected = {},
                onShare = {},
                onExportPdf = {}
            )
            DetalleListaBottomBar(
                totalGeneral = 1280.0,
                hasTotalManual = false,
                onEditTotalManual = {}
            )
        }
    }
}
