package com.example.proyecto_final_moviles.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_final_moviles.repository.ClientRepository
import com.example.proyecto_final_moviles.walker.Walk
import kotlinx.coroutines.launch

data class ClientWalksUiState(
    val isLoading: Boolean = false,
    val currentWalks: List<Walk> = emptyList(),
    val historyWalks: List<Walk> = emptyList(),
    val errorMessage: String? = null
)

class ClientWalksViewModel(
    private val repository: ClientRepository = ClientRepository()
) : ViewModel() {

    var uiState by mutableStateOf(ClientWalksUiState())
        private set

    fun loadWalks() {
        uiState = uiState.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            try {
                val allWalks = repository.getWalks()

                val current = allWalks.filter { it.status?.trim()?.uppercase() != "FINISHED" }
                val history = allWalks.filter { it.status?.trim()?.uppercase() == "FINISHED" }


                uiState = uiState.copy(
                    isLoading = false,
                    currentWalks = current,
                    historyWalks = history
                )

            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Error al cargar paseos"
                )
            }
        }
    }

    fun refresh() = loadWalks()
}
