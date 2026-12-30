package com.example.despensacx

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.example.despensacx.data.CatalogoProducto
import com.example.despensacx.data.ListaEntity
import com.example.despensacx.data.PrecioHistorico
import com.example.despensacx.data.ProductoEntity
import com.example.despensacx.data.TiendaEntity
import com.example.despensacx.model.EstadisticaModel
import com.example.despensacx.model.ProductoConTienda
import com.example.despensacx.ui.components.EmptyState
import com.example.despensacx.ui.components.catalogo.CatalogoItem
import com.example.despensacx.ui.components.detalle.HeaderTienda
import com.example.despensacx.ui.components.detalle.ProductoItem
import com.example.despensacx.ui.components.listas.ListaItem
import com.example.despensacx.ui.components.tiendas.TiendaItem
import com.example.despensacx.ui.screens.comparador.ComparadorItemCard
import com.example.despensacx.ui.screens.estadisticas.MesItem
import com.example.despensacx.ui.theme.DespensaCXTheme

@PreviewTest
@Preview(name = "ListaItem Light", showBackground = true)
@Preview(name = "ListaItem Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun ListaItemScreenshotTest() {
    DespensaCXTheme(dynamicColor = false) {
        Surface {
            ListaItem(
                lista = ListaEntity(
                    id = 1L,
                    nombre = "Despensa Quincenal",
                    fechaCreacion = "2026-12-29 10:30",
                    fechaModificacion = "2026-12-29 12:15",
                    archivada = false,
                    presupuestoMaximo = 2500.0
                ),
                total = 1845.50,
                onClick = {},
                onEditar = {},
                onDuplicar = {},
                onEliminar = {}
            )
        }
    }
}

@PreviewTest
@Preview(name = "DetalleStoreGroup Light", showBackground = true)
@Preview(name = "DetalleStoreGroup Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun DetalleStoreGroupScreenshotTest() {
    val tienda = TiendaEntity(
        id = 1L,
        nombre = "Superama",
        color = "#2E7D32",
        fechaRegistro = "2026-12-01",
        orden = 0
    )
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
        Surface {
            Column {
                HeaderTienda(
                    nombre = tienda.nombre,
                    color = tienda.color,
                    subtotal = 65.0
                )
                ProductoItem(
                    pct = ProductoConTienda(producto, tienda),
                    onToggle = {},
                    onEditar = {},
                    onEliminar = {}
                )
            }
        }
    }
}

@PreviewTest
@Preview(name = "CatalogoAndTienda Light", showBackground = true)
@Composable
fun CatalogoAndTiendaScreenshotTest() {
    DespensaCXTheme(dynamicColor = false) {
        Surface {
            Column {
                TiendaItem(
                    tienda = TiendaEntity(
                        id = 1L,
                        nombre = "Costco Wholesale",
                        color = "#F44336",
                        fechaRegistro = "2026-12-01",
                        orden = 0
                    ),
                    onEditar = {},
                    onEliminar = {}
                )
                CatalogoItem(
                    producto = CatalogoProducto(
                        barcode = "7501055300075",
                        nombre = "Arroz Integral 1kg",
                        categoria = "ABARROTES",
                        unidad = "KG"
                    ),
                    onEditar = {},
                    onEliminar = {}
                )
            }
        }
    }
}

@PreviewTest
@Preview(name = "ComparadorAndEstadisticas Light", showBackground = true)
@Composable
fun ComparadorAndEstadisticasScreenshotTest() {
    DespensaCXTheme(dynamicColor = false) {
        Surface {
            Column {
                ComparadorItemCard(
                    producto = CatalogoProducto(
                        barcode = "7501055300075",
                        nombre = "Aceite de Oliva 500ml",
                        categoria = "ABARROTES",
                        unidad = "LT"
                    ),
                    precios = listOf(
                        PrecioHistorico(precio = 128.0, tiendaNombre = "Costco", tiendaId = 1L),
                        PrecioHistorico(precio = 145.5, tiendaNombre = "Walmart", tiendaId = 2L)
                    )
                )
                MesItem(
                    mes = EstadisticaModel.MesModel(
                        mesNombre = "Diciembre",
                        mesAnioClave = "2026-12",
                        totalMes = 4250.0,
                        gastosPorTienda = mapOf("Costco" to 2400.0, "Walmart" to 1850.0),
                        gastosPorCategoria = mapOf("Abarrotes" to 2100.0, "Lácteos" to 1200.0),
                        variacionMesAnterior = -8.4
                    )
                )
            }
        }
    }
}

@PreviewTest
@Preview(name = "EmptyState Light", showBackground = true)
@Composable
fun EmptyStateScreenshotTest() {
    DespensaCXTheme(dynamicColor = false) {
        Surface {
            EmptyState(
                icon = Icons.Default.ShoppingBag,
                title = "¿Todo listo para comprar?",
                description = "Aún no tienes listas activas. Crea una nueva para empezar a organizar tus compras."
            )
        }
    }
}
