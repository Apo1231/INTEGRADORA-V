package com.example.gestorestadias.ui.home.viewmodels

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// 1. El modelo de datos
data class ActividadUi(
    val id: Int,
    val titulo: String,
    val fechaEntrega: String,
    var isCumplida: Boolean
)

// 2. El cerebro (ViewModel)
class ActivitiesViewModel : ViewModel() {

    // Lista maestra observable
    private val _actividades = MutableStateFlow<List<ActividadUi>>(emptyList())
    val actividades: StateFlow<List<ActividadUi>> = _actividades.asStateFlow()

    init {
        // Datos iniciales simulados
        _actividades.value = listOf(
            ActividadUi(1, "Documento CDS", "Hoy 23:59", false),
            ActividadUi(2, "Practica 1", "Lunes 26 23:59", false),
            ActividadUi(3, "Avance Parte 2", "Jueves 30 23:59", false),
            ActividadUi(4, "Desarrollo del Proyecto", "Lunes 26 23:59", false)
        )
    }

    // Función para marcar como cumplida
    fun marcarComoCumplida(id: Int) {
        _actividades.value = _actividades.value.map { actividad ->
            if (actividad.id == id) {
                actividad.copy(isCumplida = true)
            } else {
                actividad
            }
        }
    }
}