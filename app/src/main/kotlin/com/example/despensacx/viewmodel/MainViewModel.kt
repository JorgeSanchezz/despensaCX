package com.example.despensacx.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.despensacx.data.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val listaDao: ListaDao,
    private val productoDao: ProductoDao,
    private val tiendaTotalDao: TiendaTotalDao
) : ViewModel() {

    val listasActivas: LiveData<List<ListaEntity>> = listaDao.getListasActivas()

    val resumenesListas: LiveData<Map<Long, ListaResumen>> = productoDao.getResumenListas().map { list ->
        list.associateBy { it.listaId }
    }

    private val resumenesRaw = productoDao.getResumenListas()
    private val totalesTiendaRaw = tiendaTotalDao.getAllTotales()
    private val productosRaw = productoDao.getAllLiveData()

    val totalesEfectivosListas: LiveData<Map<Long, Double>> = MediatorLiveData<Map<Long, Double>>().apply {
        fun update() {
            val listas = listasActivas.value ?: emptyList()
            val resumenesMap = resumenesRaw.value?.associateBy { it.listaId } ?: emptyMap()
            val totalesTiendaList = totalesTiendaRaw.value ?: emptyList()
            val prodsList = productosRaw.value ?: emptyList()

            val totalesTiendaMap = totalesTiendaList.groupBy { it.listaId }
            val prodsMap = prodsList.groupBy { it.listaId }

            val resultMap = mutableMapOf<Long, Double>()

            for (lista in listas) {
                if (lista.totalManual != null) {
                    resultMap[lista.id] = lista.totalManual!!
                } else {
                    val listaStoreTotals = totalesTiendaMap[lista.id]?.associate { it.tiendaId to it.totalManual } ?: emptyMap()
                    val listaProds = prodsMap[lista.id] ?: emptyList()

                    if (listaStoreTotals.isEmpty()) {
                        val res = resumenesMap[lista.id]
                        resultMap[lista.id] = res?.let { if (it.totalSeleccionado > 0) it.totalSeleccionado else it.total } ?: 0.0
                    } else {
                        val prodsByStore = listaProds.groupBy { it.tiendaId }
                        var sum = 0.0
                        for ((tiendaId, prodsInStore) in prodsByStore) {
                            val manualStore = listaStoreTotals[tiendaId]
                            if (manualStore != null) {
                                sum += manualStore
                            } else {
                                val selSum = prodsInStore.filter { it.seleccionado }.sumOf { it.precio * it.cantidad }
                                sum += if (selSum > 0) selSum else prodsInStore.sumOf { it.precio * it.cantidad }
                            }
                        }
                        resultMap[lista.id] = sum
                    }
                }
            }
            value = resultMap
        }

        addSource(listasActivas) { update() }
        addSource(resumenesRaw) { update() }
        addSource(totalesTiendaRaw) { update() }
        addSource(productosRaw) { update() }
    }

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
                lista.nombre = nombre
                lista.presupuestoMaximo = presupuesto
                lista.fechaModificacion = fecha
                listaDao.update(lista)
            }
        }
    }

    fun archivarLista(lista: ListaEntity, archivar: Boolean) {
        val fecha = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        lista.archivada = archivar
        lista.fechaModificacion = fecha
        viewModelScope.launch { listaDao.update(lista) }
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

            val productos = productoDao.getProductosByListaSync(lista.id)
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
