package com.example.despensacx.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface DespensaRoute : NavKey {
    @Serializable
    data object Listas : DespensaRoute

    @Serializable
    data class DetalleLista(val listaId: Long) : DespensaRoute

    @Serializable
    data object Tiendas : DespensaRoute

    @Serializable
    data object Catalogo : DespensaRoute

    @Serializable
    data object Membresias : DespensaRoute

    @Serializable
    data object Archivadas : DespensaRoute

    @Serializable
    data object Estadisticas : DespensaRoute

    @Serializable
    data object ComparadorPrecios : DespensaRoute
}
