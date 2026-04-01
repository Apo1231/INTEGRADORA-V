package com.example.gestorestadias.ui.home.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestorestadias.data.repository.ActivityRepository
import com.example.gestorestadias.domain.model.ActivityResponse
import com.example.gestorestadias.domain.model.ActivitySummaryResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ActivitiesViewModel(private val repository: ActivityRepository) : ViewModel() {

    // --- ESTADOS DE LA UI ---

    // Resumen para la barra de progreso
    private val _summary = MutableStateFlow<ActivitySummaryResponse?>(null)
    val summary: StateFlow<ActivitySummaryResponse?> = _summary.asStateFlow()

    // Lista de actividades para el Home (Pendientes)
    private val _pendingActivities = MutableStateFlow<List<ActivityResponse>>(emptyList())
    val pendingActivities: StateFlow<List<ActivityResponse>> = _pendingActivities.asStateFlow()

    // Lista de actividades Entregadas
    private val _deliveredActivities = MutableStateFlow<List<ActivityResponse>>(emptyList())
    val deliveredActivities: StateFlow<List<ActivityResponse>> = _deliveredActivities.asStateFlow()

    // Estados de carga y error generales
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // --- FUNCIONES QUE LLAMARÁ TU UI ---

    // Carga los datos del Home (Resumen + Pendientes)
    fun loadHomeData() {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            // Hacemos las dos peticiones al mismo tiempo
            val summaryResult = repository.getSummary()
            val pendingResult = repository.getActivitiesByStatus("PENDING")

            summaryResult.onSuccess { _summary.value = it }
            pendingResult.onSuccess { _pendingActivities.value = it }

            if (summaryResult.isFailure || pendingResult.isFailure) {
                _errorMessage.value = "Error al cargar algunos datos de inicio"
            }
            _isLoading.value = false
        }
    }

    // Carga solo las actividades entregadas
    fun loadDeliveredActivities() {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val result = repository.getActivitiesByStatus("DELIVERED")
            result.fold(
                onSuccess = {
                    _deliveredActivities.value = it
                    _isLoading.value = false
                },
                onFailure = {
                    _errorMessage.value = "Error al cargar las actividades entregadas"
                    _isLoading.value = false
                }
            )
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}