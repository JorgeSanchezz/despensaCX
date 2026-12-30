package com.example.despensacx.utils

import com.example.despensacx.data.ListaEntity
import com.example.despensacx.data.ListaResumen
import com.example.despensacx.data.ProductoEntity
import com.example.despensacx.data.TiendaTotalEntity

object TotalesCalculator {

    /**
     * Calcula el total efectivo por lista respetando la prioridad:
     * 1. Total manual de la lista (`lista.totalManual`)
     * 2. Totales manuales por tienda (`TiendaTotalEntity`) combinados con productos de las demás tiendas
     * 3. Suma automática de productos seleccionados (o total si no hay seleccionados)
     */
    fun calcularTotalesEfectivosListas(
        listas: List<ListaEntity>,
        resumenesMap: Map<Long, ListaResumen>,
        totalesTiendaList: List<TiendaTotalEntity>,
        productosList: List<ProductoEntity>
    ): Map<Long, Double> {
        val totalesTiendaMap = totalesTiendaList.groupBy { it.listaId }
        val prodsMap = productosList.groupBy { it.listaId }
        val resultMap = mutableMapOf<Long, Double>()

        for (lista in listas) {
            val totalManualLista = lista.totalManual
            if (totalManualLista != null) {
                resultMap[lista.id] = totalManualLista
            } else {
                val listaStoreTotals = totalesTiendaMap[lista.id]
                    ?.associate { it.tiendaId to it.totalManual }
                    .orEmpty()
                val listaProds = prodsMap[lista.id].orEmpty()

                if (listaStoreTotals.isEmpty()) {
                    val res = resumenesMap[lista.id]
                    resultMap[lista.id] = res?.let {
                        if (it.totalSeleccionado > 0) it.totalSeleccionado else it.total
                    } ?: 0.0
                } else {
                    val prodsByStore = listaProds.groupBy { it.tiendaId }
                    val tiendaIds = prodsByStore.keys + listaStoreTotals.keys
                    var sum = 0.0
                    for (tiendaId in tiendaIds) {
                        val manualStore = listaStoreTotals[tiendaId]
                        if (manualStore != null) {
                            sum += manualStore
                        } else {
                            val prodsInStore = prodsByStore[tiendaId].orEmpty()
                            val selSum = prodsInStore
                                .filter { it.seleccionado }
                                .sumOf { it.precio * it.cantidad }
                            sum += if (selSum > 0) selSum else prodsInStore.sumOf { it.precio * it.cantidad }
                        }
                    }
                    resultMap[lista.id] = sum
                }
            }
        }
        return resultMap
    }

    /**
     * Calcula el total efectivo y desglose por tienda para una lista en Estadísticas,
     * respetando totales manuales por tienda y total manual global de la lista.
     */
    fun calcularTotalEfectivoEstadistica(
        lista: ListaEntity,
        productosSeleccionados: List<ProductoEntity>,
        totalesManualesPorTienda: Map<Long, Double>
    ): Pair<Double, Map<Long, Double>> {
        val prodsByStore = productosSeleccionados.groupBy { it.tiendaId }
        val tiendaIds = prodsByStore.keys + totalesManualesPorTienda.keys
        val gastosPorTiendaId = mutableMapOf<Long, Double>()

        for (tiendaId in tiendaIds) {
            val manualTienda = totalesManualesPorTienda[tiendaId]
            val montoTienda = manualTienda
                ?: prodsByStore[tiendaId].orEmpty().sumOf { it.precio * it.cantidad }
            if (montoTienda > 0.0) {
                gastosPorTiendaId[tiendaId] = montoTienda
            }
        }

        val totalLista = lista.totalManual ?: gastosPorTiendaId.values.sum()
        return totalLista to gastosPorTiendaId
    }
}
