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
import javax.inject.Inject

@HiltViewModel
class ListasArchivadasViewModel @Inject constructor(
    private val listaDao: ListaDao,
    private val productoDao: ProductoDao,
    private val tiendaTotalDao: TiendaTotalDao
) : ViewModel() {

    private val listasArchivadasFlow = listaDao.getListasArchivadas()
    private val resumenesRawFlow = productoDao.getResumenListas()
    private val totalesTiendaRawFlow = tiendaTotalDao.getAllTotales()
    private val productosRawFlow = productoDao.getAllFlow()

    val listasArchivadas: StateFlow<List<ListaEntity>> = listasArchivadasFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val resumenesListas: StateFlow<Map<Long, ListaResumen>> = resumenesRawFlow
        .map { list -> list.associateBy { it.listaId } }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val totalesEfectivosListas: StateFlow<Map<Long, Double>> = combine(
        listasArchivadasFlow,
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

    fun desarchivarLista(lista: ListaEntity) {
        viewModelScope.launch {
            listaDao.update(lista.copy(archivada = false))
        }
    }

    fun eliminarLista(lista: ListaEntity) {
        viewModelScope.launch {
            listaDao.delete(lista)
        }
    }
}
