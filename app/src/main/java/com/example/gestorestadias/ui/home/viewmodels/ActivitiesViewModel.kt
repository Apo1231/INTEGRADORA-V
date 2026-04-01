package com.example.gestorestadias.ui.home.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestorestadias.data.repository.ActivityRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


data class ActividadUi(
    val id: Int,
    val titulo: String,
    val fechaEntrega: String,
    var isCumplida: Boolean
)

class ActivitiesViewModel(private val repository: ActivityRepository) : ViewModel() {
    private val _actividades = MutableStateFlow<List<ActividadUi>>(emptyList())
    val actividades: StateFlow<List<ActividadUi>> = _actividades.asStateFlow()

    // ¡NUEVO! Estado para saber si estamos descargando las actividades
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        cargarActividades()
    }

    private fun cargarActividades() {
        viewModelScope.launch {
            _isLoading.value = true

            // SIMULAMOS EL RETRASO DE INTERNET (2 segundos)
            // Cuando Haziel termine, borraremos el "delay" y llamaremos a RetrofitClient.apiService.getActividades(...)
            delay(2000)

            _actividades.value = listOf(
                ActividadUi(1, "Documento CDS", "Hoy 23:59", false),
                ActividadUi(2, "Practica 1", "Lunes 26 23:59", false),
                ActividadUi(3, "Avance Parte 2", "Jueves 30 23:59", false),
                ActividadUi(4, "Desarrollo del Proyecto", "Lunes 26 23:59", false)
            )

            _isLoading.value = false
        }
    }

    fun marcarComoCumplida(id: Int) {
        viewModelScope.launch {
            // Aquí en el futuro llamaremos a Retrofit para avisarle a la Base de Datos
            // RetrofitClient.apiService.entregarActividad(id)

            _actividades.value = _actividades.value.map { actividad ->
                if (actividad.id == id) {
                    actividad.copy(isCumplida = true)
                } else {
                    actividad
                }
            }
        }
    }
}