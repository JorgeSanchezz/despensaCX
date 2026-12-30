package com.example.despensacx.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.despensacx.ui.components.EmptyState
import com.example.despensacx.ui.screens.archivadas.ListasArchivadasScreen
import com.example.despensacx.ui.screens.catalogo.GestionCatalogoScreen
import com.example.despensacx.ui.screens.comparador.ComparadorPreciosScreen
import com.example.despensacx.ui.screens.detalle.DetalleListaScreen
import com.example.despensacx.ui.screens.estadisticas.EstadisticasScreen
import com.example.despensacx.ui.screens.listas.MainScreen
import com.example.despensacx.ui.screens.membresias.GestionMembresiasScreen
import com.example.despensacx.ui.screens.tiendas.GestionTiendasScreen

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun DespensaNavHost(
    onExport: () -> Unit,
    onImport: () -> Unit
) {
    val backStack = rememberNavBackStack(DespensaRoute.Listas)

    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val directive = remember(windowAdaptiveInfo) {
        calculatePaneScaffoldDirective(windowAdaptiveInfo)
            .copy(horizontalPartitionSpacerSize = 0.dp)
    }
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(directive = directive)

    fun openDetalle(listaId: Long) {
        val current = backStack.lastOrNull()
        if (current is DespensaRoute.DetalleLista) {
            backStack[backStack.lastIndex] = DespensaRoute.DetalleLista(listaId)
        } else {
            backStack.add(DespensaRoute.DetalleLista(listaId))
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        sceneStrategies = listOf(listDetailStrategy),
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<DespensaRoute.Listas>(
                metadata = ListDetailSceneStrategy.listPane(
                    detailPlaceholder = {
                        EmptyState(
                            icon = Icons.Default.ShoppingBag,
                            title = "Selecciona una lista",
                            description = "Elige una lista de compras para ver y gestionar sus productos."
                        )
                    }
                )
            ) {
                MainScreen(
                    viewModel = hiltViewModel(),
                    onExport = onExport,
                    onImport = onImport,
                    onNavigateToTiendas = { backStack.add(DespensaRoute.Tiendas) },
                    onNavigateToCatalogo = { backStack.add(DespensaRoute.Catalogo) },
                    onNavigateToMembresias = { backStack.add(DespensaRoute.Membresias) },
                    onNavigateToArchivados = { backStack.add(DespensaRoute.Archivadas) },
                    onNavigateToEstadisticas = { backStack.add(DespensaRoute.Estadisticas) },
                    onNavigateToComparador = { backStack.add(DespensaRoute.ComparadorPrecios) },
                    onNavigateToDetalle = { listaId -> openDetalle(listaId) }
                )
            }

            entry<DespensaRoute.DetalleLista>(
                metadata = ListDetailSceneStrategy.detailPane()
            ) { route ->
                DetalleListaScreen(
                    viewModel = hiltViewModel(),
                    listaId = route.listaId,
                    onBack = { backStack.removeLastOrNull() },
                    onNavigateToTiendas = { backStack.add(DespensaRoute.Tiendas) }
                )
            }

            entry<DespensaRoute.Tiendas> {
                GestionTiendasScreen(
                    viewModel = hiltViewModel(),
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<DespensaRoute.Catalogo> {
                GestionCatalogoScreen(
                    viewModel = hiltViewModel(),
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<DespensaRoute.Membresias> {
                GestionMembresiasScreen(
                    viewModel = hiltViewModel(),
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<DespensaRoute.Archivadas> {
                ListasArchivadasScreen(
                    viewModel = hiltViewModel(),
                    onBack = { backStack.removeLastOrNull() },
                    onNavigateToDetalle = { listaId -> backStack.add(DespensaRoute.DetalleLista(listaId)) }
                )
            }

            entry<DespensaRoute.Estadisticas> {
                EstadisticasScreen(
                    viewModel = hiltViewModel(),
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<DespensaRoute.ComparadorPrecios> {
                ComparadorPreciosScreen(
                    viewModel = hiltViewModel(),
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}
