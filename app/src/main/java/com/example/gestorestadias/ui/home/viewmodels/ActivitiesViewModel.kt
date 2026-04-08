package com.example.gestorestadias.ui.home.viewmodels
import android.util.Log // <- Agrega esta importación hasta arriba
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

    private val _pendingActivities = MutableStateFlow<List<ActivityResponse>>(emptyList())
    val pendingActivities: StateFlow<List<ActivityResponse>> = _pendingActivities.asStateFlow()

    private val _completedActivities = MutableStateFlow<List<ActivityResponse>>(emptyList())
    val completedActivities: StateFlow<List<ActivityResponse>> = _completedActivities.asStateFlow()

    private val _summary = MutableStateFlow<ActivitySummaryResponse?>(null)
    val summary: StateFlow<ActivitySummaryResponse?> = _summary.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Estado exclusivo para el pull-to-refresh
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    // Función para refrescar sin tapar la pantalla
    fun refreshData() {
        viewModelScope.launch {
            _isRefreshing.value = true

            // Recargamos todo
            repository.getSummary().onSuccess { _summary.value = it }
            repository.getActivitiesByStatus("PENDING").onSuccess { _pendingActivities.value = it }
            repository.getActivitiesByStatus("DELIVERED").onSuccess { _completedActivities.value = it }

            _isRefreshing.value = false
        }
    }
    // Archivo: ActivitiesViewModel.kt
    fun loadHomeData() {
        viewModelScope.launch {
            _isLoading.value = true

            repository.getSummary().onSuccess { _summary.value = it }
            repository.getActivitiesByStatus("PENDING").onSuccess { _pendingActivities.value = it }

            // CAMBIO: De "APPROVED" a "DELIVERED"
            repository.getActivitiesByStatus("DELIVERED").onSuccess {
                _completedActivities.value = it
            }

            _isLoading.value = false
        }
    }

    fun markAsDelivered(activityId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            Log.d("API_TEST", "Intentando marcar como completada la actividad ID: $activityId")

            val result = repository.completeActivity(activityId)

            result.onSuccess {
                Log.d("API_TEST", "¡Éxito en el backend! Recargando las listas...")
                loadHomeData()
            }.onFailure {
                _isLoading.value = false
            }
        }
    }

}