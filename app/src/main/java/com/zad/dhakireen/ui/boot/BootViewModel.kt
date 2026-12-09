package com.zad.dhakireen.ui.boot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zad.dhakireen.data.content.Catalog
import com.zad.dhakireen.data.content.ContentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface BootState {
    data object Loading : BootState
    data class Ready(val catalog: Catalog) : BootState
    data class Failed(val message: String) : BootState
}

class BootViewModel(private val repo: ContentRepository) : ViewModel() {
    private val _state = MutableStateFlow<BootState>(BootState.Loading)
    val state: StateFlow<BootState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = try {
                BootState.Ready(withContext(Dispatchers.IO) { repo.loadCatalog() })
            } catch (e: Exception) {
                BootState.Failed(e.message ?: e.javaClass.simpleName)
            }
        }
    }
}
