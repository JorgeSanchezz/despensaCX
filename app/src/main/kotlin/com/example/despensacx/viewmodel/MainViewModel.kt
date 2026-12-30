package com.example.despensacx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.despensacx.data.*
import com.example.despensacx.utils.TotalesCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val listaDao: ListaDao,
    private val productoDao: ProductoDao,
    private val tiendaTotalDao: TiendaTotalDao
) : ViewModel() {

    private val listasActivasFlow = listaDao.getListasActivas()
    private val resumenesRawFlow = productoDao.getResumenListas()
    private val totalesTiendaRawFlow = tiendaTotalDao.getAllTotales()
    private val productosRawFlow = productoDao.getAllFlow()

    val listasActivas: StateFlow<List<ListaEntity>> = listasActivasFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val resumenesListas: StateFlow<Map<Long, ListaResumen>> = resumenesRawFlow
        .map { list -> list.associateBy { it.listaId } }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val totalesEfectivosListas: StateFlow<Map<Long, Double>> = combine(
        listasActivasFlow,
        resumenesRawFlow,
        totalesTiendaRawFlow,
        productosRawFlow
    ) { listas, resumenes, totalesTienda, productos ->
        TotalesCalculator.calcularTotalesEfectivosListas(
            listas = listas,
            resumenesMap = resumenes.associateBy { it.listaId },
            totalesTiendaList = totalesTienda,
            productosList = productos
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun guardarLista(lista: ListaEntity?, nombre: String, presupuesto: Double) {
        val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            if (lista == null) {
                val nueva = ListaEntity(
                    nombre = nombre,
                    fechaCreacion = fecha,
                    fechaModificacion = fecha,
                    archivada = false,
                    presupuestoMaximo = presupuesto
                )
                listaDao.insert(nueva)
            } else {
                listaDao.update(
                    lista.copy(
                        nombre = nombre,
                        presupuestoMaximo = presupuesto,
                        fechaModificacion = fecha
                    )
                )
            }
        }
    }

    fun archivarLista(lista: ListaEntity, archivar: Boolean) {
        val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            listaDao.update(lista.copy(archivada = archivar, fechaModificacion = fecha))
        }
    }

    fun duplicarLista(lista: ListaEntity) {
        viewModelScope.launch {
            val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            val copia = ListaEntity(
                nombre = lista.nombre + " (Copia)",
                fechaCreacion = fecha,
                fechaModificacion = fecha,
                archivada = false,
                presupuestoMaximo = lista.presupuestoMaximo
            )
            val nuevaId = listaDao.insert(copia)

            val productos = withContext(Dispatchers.IO) {
                productoDao.getProductosByListaSync(lista.id)
            }
            for (p in productos) {
                val pCopia = ProductoEntity(
                    listaId = nuevaId,
                    tiendaId = p.tiendaId,
                    descripcion = p.descripcion,
                    precio = p.precio,
                    cantidad = p.cantidad,
                    seleccionado = p.seleccionado
                )
                productoDao.insert(pCopia)
            }
        }
    }

    fun eliminarLista(lista: ListaEntity) {
        viewModelScope.launch { listaDao.delete(lista) }
    }
}
