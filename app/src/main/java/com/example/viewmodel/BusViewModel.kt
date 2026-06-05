package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BusEntity
import com.example.data.BusRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BusViewModel(private val repository: BusRepository) : ViewModel() {
    val savedBuses: StateFlow<List<BusEntity>> = repository.allBuses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveBus(color: Long, windowType: String, wheelType: String) {
        viewModelScope.launch {
            repository.insert(BusEntity(color = color, windowType = windowType, wheelType = wheelType))
        }
    }
    
    fun deleteBus(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }
}

class BusViewModelFactory(private val repository: BusRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BusViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BusViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
