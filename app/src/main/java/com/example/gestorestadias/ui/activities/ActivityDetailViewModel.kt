package com.example.gestorestadias.ui.activities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestorestadias.data.repository.ActivityRepository
import com.example.gestorestadias.domain.model.ActivityDetailResponse
import com.example.gestorestadias.domain.model.CommentResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ActivityDetailViewModel(private val repository: ActivityRepository) : ViewModel() {

    private val _activityDetail = MutableStateFlow<ActivityDetailResponse?>(null)
    val activityDetail: StateFlow<ActivityDetailResponse?> = _activityDetail.asStateFlow()

    private val _comments = MutableStateFlow<List<CommentResponse>>(emptyList())
    val comments: StateFlow<List<CommentResponse>> = _comments.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Cargar todo al entrar a la pantalla
    fun loadActivityData(activityId: Long) {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val detailResult = repository.getActivityDetail(activityId)
            val commentsResult = repository.getComments(activityId)

            detailResult.onSuccess { _activityDetail.value = it }
            commentsResult.onSuccess { _comments.value = it }

            if (detailResult.isFailure) {
                _errorMessage.value = "Error al cargar los detalles de la actividad"
            }
            _isLoading.value = false
        }
    }

    // Marcar como entregada
    fun markAsDelivered(activityId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.completeActivity(activityId)
            result.onSuccess {
                // Recargamos para actualizar el estado visual
                loadActivityData(activityId) 
            }.onFailure {
                _errorMessage.value = "No se pudo marcar como entregada"
                _isLoading.value = false
            }
        }
    }

    // Enviar mensaje al chat
    fun sendComment(activityId: Long, content: String) {
        if (content.isBlank()) return

        viewModelScope.launch {
            val result = repository.addComment(activityId, content)
            result.onSuccess { newComment ->
                // Agregamos el nuevo comentario a la lista actual sin recargar todo
                val updatedList = _comments.value.toMutableList()
                updatedList.add(newComment)
                _comments.value = updatedList
            }.onFailure {
                _errorMessage.value = "Error al enviar el mensaje"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}