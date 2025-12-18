package com.photocleanassistant.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.photocleanassistant.data.repository.PhotoRepository
import com.photocleanassistant.domain.ScanDuplicatesUseCase
import com.photocleanassistant.ui.state.PhotoCleanState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: PhotoRepository,
    private val scanUseCase: ScanDuplicatesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhotoCleanState())
    val uiState: StateFlow<PhotoCleanState> = _uiState.asStateFlow()

    init {
        // Observe clusters from repository
        viewModelScope.launch {
            repository.getClusters().collect { clusters ->
                _uiState.update { it.copy(
                    clusters = clusters,
                    totalSavingsBytes = clusters.sumOf { c -> 
                        c.items.filter { item -> item.id != c.suggestedKeepId }.sumOf { it.sizeBytes }
                    }
                ) }
            }
        }
    }

    fun login() {
        _uiState.update { it.copy(isAuthenticated = true) }
    }

    fun startScan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true, scanProgress = 0f) }
            scanUseCase.execute().collect { status ->
                when (status) {
                    is ScanDuplicatesUseCase.ScanStatus.Progress -> {
                        _uiState.update { it.copy(
                            scanProgress = status.percentage,
                            scanStatusText = status.message
                        ) }
                    }
                    ScanDuplicatesUseCase.ScanStatus.Completed -> {
                        _uiState.update { it.copy(isScanning = false) }
                    }
                }
            }
        }
    }

    fun selectCluster(clusterId: String?) {
        _uiState.update { it.copy(selectedClusterId = clusterId) }
    }

    class Factory(
        private val repository: PhotoRepository,
        private val scanUseCase: ScanDuplicatesUseCase
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, scanUseCase) as T
        }
    }
}
