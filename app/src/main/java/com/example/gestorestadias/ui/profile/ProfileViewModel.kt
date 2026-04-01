package com.example.gestorestadias.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestorestadias.data.repository.ProfileRepository
import com.example.gestorestadias.domain.model.StudentProfileResponse
import com.example.gestorestadias.domain.model.UpdateProfileRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: ProfileRepository) : ViewModel() {

    private val _profileData = MutableStateFlow<StudentProfileResponse?>(null)
    val profileData: StateFlow<StudentProfileResponse?> = _profileData.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _updateSuccess = MutableStateFlow(false)
    val updateSuccess: StateFlow<Boolean> = _updateSuccess.asStateFlow()

    fun loadProfile() {
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val result = repository.getMyProfile()
            result.fold(
                onSuccess = { data ->
                    _profileData.value = data
                    _isLoading.value = false
                },
                onFailure = { error ->
                    _errorMessage.value = "No se pudo cargar el perfil."
                    _isLoading.value = false
                }
            )
        }
    }

    fun saveProfile(updateRequest: UpdateProfileRequest) {
        _isLoading.value = true
        _errorMessage.value = null
        _updateSuccess.value = false

        viewModelScope.launch {
            val result = repository.updateProfile(updateRequest)
            result.fold(
                onSuccess = { updatedData ->
                    _profileData.value = updatedData
                    _updateSuccess.value = true
                    _isLoading.value = false
                },
                onFailure = {
                    _errorMessage.value = "Error al guardar los cambios."
                    _isLoading.value = false
                }
            )
        }
    }

    fun clearStatus() {
        _errorMessage.value = null
        _updateSuccess.value = false
    }
}