package com.example.gestorestadias.ui.activities

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestorestadias.data.repository.ActivityRepository
import com.example.gestorestadias.domain.model.ActivityDetailResponse
import com.example.gestorestadias.domain.model.AttachmentResponse // <- IMPORTANTE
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

    // --- NUEVO: ESTADO PARA LOS ARCHIVOS ---
    private val _attachments = MutableStateFlow<List<AttachmentResponse>>(emptyList())
    val attachments: StateFlow<List<AttachmentResponse>> = _attachments.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadActivityData(activityId: Long) {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val detailResult = repository.getActivityDetail(activityId)
            val commentsResult = repository.getComments(activityId)
            val attachmentsResult = repository.getAttachments(activityId) // <- PEDIMOS ARCHIVOS

            detailResult.onSuccess { _activityDetail.value = it }
            commentsResult.onSuccess { _comments.value = it }
            attachmentsResult.onSuccess { _attachments.value = it } // <- GUARDAMOS ARCHIVOS

            if (detailResult.isFailure) {
                _errorMessage.value = "Error al cargar los detalles de la actividad"
            }
            _isLoading.value = false
        }
    }

    fun markAsDelivered(activityId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.completeActivity(activityId)
            result.onSuccess {
                loadActivityData(activityId)
            }.onFailure {
                _errorMessage.value = "No se pudo marcar como entregada"
                _isLoading.value = false
            }
        }
    }

    fun sendComment(activityId: Long, content: String) {
        if (content.isBlank()) return

        viewModelScope.launch {
            val result = repository.addComment(activityId, content)
            result.onSuccess { newComment ->
                val updatedList = _comments.value.toMutableList()
                updatedList.add(newComment)
                _comments.value = updatedList
            }.onFailure {
                _errorMessage.value = "Error al enviar el mensaje"
            }
        }
    }

    fun uploadEvidence(activityId: Long, uri: Uri, context: Context) {
        viewModelScope.launch {
            _isLoading.value = true

            val result = repository.uploadFile(activityId, uri, context)

            result.onSuccess {
                // Al subir con éxito, recargamos TODO para que aparezca el nuevo archivo
                loadActivityData(activityId)
            }.onFailure {
                _errorMessage.value = "Error al subir la evidencia"
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}