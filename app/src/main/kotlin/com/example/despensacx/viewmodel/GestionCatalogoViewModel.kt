package com.example.despensacx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.despensacx.data.CatalogoDao
import com.example.despensacx.data.CatalogoProducto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GestionCatalogoViewModel @Inject constructor(
    private val catalogoDao: CatalogoDao
) : ViewModel() {

    val catalogo: StateFlow<List<CatalogoProducto>> = catalogoDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun guardarProducto(producto: CatalogoProducto) {
        viewModelScope.launch {
            catalogoDao.insert(producto)
        }
    }

    fun eliminarProducto(producto: CatalogoProducto) {
        viewModelScope.launch {
            catalogoDao.delete(producto)
        }
    }
}
