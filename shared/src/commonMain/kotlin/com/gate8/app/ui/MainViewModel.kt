package com.gate8.app.ui

import com.gate8.app.network.AiModel
import com.gate8.app.network.Gate8ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


sealed interface UiState {
    object Loading : UiState
    data class Success(val models: List<AiModel>) : UiState
    data class Error(val message: String) : UiState
}

class MainViewModel(private val apiClient: Gate8ApiClient) {
    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val viewModelScope = CoroutineScope(Dispatchers.IO)



    fun loadModels() {
        viewModelScope.launch {
            // Ensure initial loading status is applied on Main thread
            withContext(Dispatchers.Main) {
                _uiState.value = UiState.Loading
            }

            try {
                val models = apiClient.fetchModels()

                // CRITICAL: Switch back to the Main thread to update the UI StateFlow safely
                withContext(Dispatchers.Main) {
                    if (models.isEmpty()) {
                        _uiState.value = UiState.Error("No models retrieved from gateway.")
                    } else {
                        _uiState.value = UiState.Success(models)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _uiState.value = UiState.Error(e.message ?: "An unexpected error occurred")
                }
            }
        }
    }
}