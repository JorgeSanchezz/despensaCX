package com.example.despensacx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.despensacx.data.ListaDao
import com.example.despensacx.data.ProductoDao
import com.example.despensacx.data.TiendaDao
import com.example.despensacx.data.TiendaTotalDao
import com.example.despensacx.model.Categoria
import com.example.despensacx.model.EstadisticaModel
import com.example.despensacx.utils.TotalesCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class EstadisticasViewModel @Inject constructor(
    private val listaDao: ListaDao,
    private val productoDao: ProductoDao,
    private val tiendaDao: TiendaDao,
    private val tiendaTotalDao: TiendaTotalDao
) : ViewModel() {

    private val _estadisticas = MutableStateFlow<List<EstadisticaModel.AnnoModel>>(emptyList())
    val estadisticas: StateFlow<List<EstadisticaModel.AnnoModel>> = _estadisticas.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    fun cargarEstadisticas() {
        viewModelScope.launch {
            _loading.value = true
            val data = withContext(Dispatchers.IO) {
                calcularEstadisticas()
            }
            _estadisticas.value = data
            _loading.value = false
        }
    }

    private fun calcularEstadisticas(): List<EstadisticaModel.AnnoModel> {
        val listas = listaDao.getAllSync()
        val productos = productoDao.getAllSync()
        val tiendas = tiendaDao.getAllTiendasSync()
        val totalesManualesTienda = tiendaTotalDao.getAllTotalesSync()

        val mapaTiendas = tiendas.associate { it.id to it.nombre }
        val productosSeleccionadosPorLista = productos
            .filter { it.seleccionado }
            .groupBy { it.listaId }
        val totalesManualesPorLista = totalesManualesTienda
            .groupBy { it.listaId }
            .mapValues { (_, items) -> items.associate { it.tiendaId to it.totalManual } }

        val estructuraAnios = TreeMap<String, MutableMap<String, EstadisticaModel.MesModel>>(Collections.reverseOrder())
        val fmtLecturaFecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fmtAnio = SimpleDateFormat("yyyy", Locale.getDefault())
        val fmtMesClave = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        val fmtMesNombre = SimpleDateFormat("MMMM", Locale.forLanguageTag("es-ES"))

        for (lista in listas) {
            try {
                val fecha = lista.fechaCreacion.let { if (it.isNotEmpty()) fmtLecturaFecha.parse(it) else null } ?: Date()
                val anioStr = fmtAnio.format(fecha)
                val mesClave = fmtMesClave.format(fecha)
                var mesNombre = fmtMesNombre.format(fecha)
                if (mesNombre.isNotEmpty()) {
                    mesNombre = mesNombre.replaceFirstChar {
                        if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                    }
                }

                val prodsLista = productosSeleccionadosPorLista[lista.id].orEmpty()
                val manualesTiendasLista = totalesManualesPorLista[lista.id].orEmpty()
                val (totalLista, gastosPorTiendaId) = TotalesCalculator.calcularTotalEfectivoEstadistica(
                    lista = lista,
                    productosSeleccionados = prodsLista,
                    totalesManualesPorTienda = manualesTiendasLista
                )

                val desglosTiendasLista = mutableMapOf<String, Double>()
                for ((tiendaId, monto) in gastosPorTiendaId) {
                    val nombreTienda = mapaTiendas.getOrDefault(tiendaId, "Otra")
                    desglosTiendasLista[nombreTienda] = desglosTiendasLista.getOrDefault(nombreTienda, 0.0) + monto
                }

                val desglosCatsLista = mutableMapOf<String, Double>()
                for (p in prodsLista) {
                    val catNombre = try { Categoria.valueOf(p.categoria).nombre } catch (_: Exception) { "General" }
                    desglosCatsLista[catNombre] = desglosCatsLista.getOrDefault(catNombre, 0.0) + (p.precio * p.cantidad)
                }

                val mesesDelAnio = estructuraAnios.getOrPut(anioStr) { mutableMapOf() }

                if (mesesDelAnio.containsKey(mesClave)) {
                    val mesExistente = mesesDelAnio[mesClave]!!
                    val nuevoTotalMes = mesExistente.totalMes + totalLista

                    val tiendasConsolidadas = mesExistente.gastosPorTienda.toMutableMap()
                    for ((key, value) in desglosTiendasLista) {
                        tiendasConsolidadas[key] = tiendasConsolidadas.getOrDefault(key, 0.0) + value
                    }

                    val catsConsolidadas = mesExistente.gastosPorCategoria.toMutableMap()
                    for ((key, value) in desglosCatsLista) {
                        catsConsolidadas[key] = catsConsolidadas.getOrDefault(key, 0.0) + value
                    }

                    mesesDelAnio[mesClave] = EstadisticaModel.MesModel(
                        mesNombre, mesClave, nuevoTotalMes,
                        tiendasConsolidadas, catsConsolidadas
                    )
                } else {
                    mesesDelAnio[mesClave] = EstadisticaModel.MesModel(
                        mesNombre, mesClave, totalLista,
                        desglosTiendasLista.toMap(), desglosCatsLista.toMap()
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val listaAnios = mutableListOf<EstadisticaModel.AnnoModel>()
        for ((anio, mesesMap) in estructuraAnios) {
            val anioObj = EstadisticaModel.AnnoModel(anio)
            val mesesList = mesesMap.values.sortedBy { it.mesAnioClave }

            for (i in mesesList.indices) {
                val mesActual = mesesList[i]
                if (i > 0) {
                    val mesAnterior = mesesList[i - 1]
                    if (mesAnterior.totalMes > 0) {
                        mesActual.variacionMesAnterior = ((mesActual.totalMes - mesAnterior.totalMes) / mesAnterior.totalMes) * 100
                    }
                }
                anioObj.totalAnio += mesActual.totalMes
            }

            anioObj.meses.addAll(mesesList.sortedByDescending { it.mesAnioClave })
            listaAnios.add(anioObj)
        }
        return listaAnios
    }
}
