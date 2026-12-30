package com.example.despensacx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.despensacx.data.MembresiaDao
import com.example.despensacx.data.MembresiaEntity
import com.example.despensacx.data.TiendaDao
import com.example.despensacx.data.TiendaEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GestionMembresiasViewModel @Inject constructor(
    private val membresiaDao: MembresiaDao,
    private val tiendaDao: TiendaDao
) : ViewModel() {

    val membresias: StateFlow<List<MembresiaEntity>> = membresiaDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val tiendas: StateFlow<List<TiendaEntity>> = tiendaDao.getAllTiendas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun guardarMembresia(tiendaId: Long, fotoPath: String) {
        viewModelScope.launch {
            membresiaDao.insert(MembresiaEntity(tiendaId = tiendaId, fotoPath = fotoPath))
        }
    }

    fun eliminarMembresia(membresia: MembresiaEntity) {
        viewModelScope.launch {
            membresiaDao.delete(membresia)
        }
    }
}
