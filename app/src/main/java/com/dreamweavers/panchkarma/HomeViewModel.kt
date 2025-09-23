package com.dreamweavers.panchkarma

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dreamweavers.panchkarma.model.Therapy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val isLoading: Boolean = true,
    val currentTherapy: Therapy? = null,
    val therapies: List<Therapy> = emptyList()
)

class HomeViewModel(
    repository: TherapyRepository
) : ViewModel() {

    private val isLoading = MutableStateFlow(true)

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeCurrentTherapy(),
        repository.getAllTherapies(),
        isLoading
    ) { current, all, loading ->
        HomeUiState(
            isLoading = loading,
            currentTherapy = current,
            therapies = all
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun markLoaded() {
        isLoading.value = false
    }
}


