package com.example.proyecto_final_moviles.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_final_moviles.repository.WalkerRepository
import com.example.proyecto_final_moviles.walker.Walk
import kotlinx.coroutines.launch

data class WalkerWalksUiState(
    val isLoading: Boolean = false,
    val pending: List<Walk> = emptyList(),
    val accepted: List<Walk> = emptyList(),
    val history: List<Walk> = emptyList(),
    val errorMessage: String? = null
)

class WalkerWalksViewModel : ViewModel() {

    private val repository = WalkerRepository()

    var uiState by mutableStateOf(WalkerWalksUiState())
        private set

    fun loadWalks() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val pendingList = repository.getPendingWalks()
                val acceptedList = repository.getAcceptedWalks()

                uiState = uiState.copy(
                    isLoading = false,
                    pending = pendingList,
                    accepted = acceptedList,
                    history = emptyList(),
                    errorMessage = null
                )
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Error al cargar paseos"
                )
            }
        }
    }

    fun loadWalkDetail(id: Int, onDone: (Walk) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val walk = repository.getWalkById(id)
                onDone(walk)
            } catch (e: Exception) {
                onError(e.message ?: "Error al cargar detalle")
            }
        }
    }

    fun acceptWalk(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(errorMessage = null)
            try {
                repository.acceptWalk(id)
                loadWalks()
            } catch (e: Exception) {
                uiState = uiState.copy(errorMessage = e.message ?: "Error al aceptar paseo")
            }
        }
    }

    fun rejectWalk(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(errorMessage = null)
            try {
                repository.rejectWalk(id)
                loadWalks()
            } catch (e: Exception) {
                uiState = uiState.copy(errorMessage = e.message ?: "Error al rechazar paseo")
            }
        }
    }

    fun startWalk(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(errorMessage = null)
            try {
                repository.startWalk(id)
                loadWalks()
            } catch (e: Exception) {
                uiState = uiState.copy(errorMessage = e.message ?: "Error al iniciar paseo")
            }
        }
    }

    fun endWalk(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(errorMessage = null)
            try {
                repository.endWalk(id)
                loadWalks()
            } catch (e: Exception) {
                uiState = uiState.copy(errorMessage = e.message ?: "Error al finalizar paseo")
            }
        }
    }
}
