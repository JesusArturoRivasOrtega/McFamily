package com.example.mcfamily.presentation.screens.resources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcfamily.domain.model.Resource
import com.example.mcfamily.domain.model.ResourceCategory
import com.example.mcfamily.domain.repository.ResourceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResourcesUiState(
    val resources: List<Resource> = emptyList(),
    val selectedCategory: ResourceCategory = ResourceCategory.ALL,
    val searchQuery: String = "",
    val isLoading: Boolean = true
)

@HiltViewModel
class ResourcesViewModel @Inject constructor(
    private val resourceRepository: ResourceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResourcesUiState())
    val uiState: StateFlow<ResourcesUiState> = _uiState.asStateFlow()

    init { loadResources() }

    private fun loadResources() {
        viewModelScope.launch {
            resourceRepository.getResources().collect { list ->
                _uiState.update { it.copy(resources = list, isLoading = false) }
            }
        }
    }

    fun selectCategory(category: ResourceCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
        viewModelScope.launch {
            resourceRepository.getResourcesByCategory(category).collect { list ->
                _uiState.update { it.copy(resources = list) }
            }
        }
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        if (query.isNotBlank()) {
            viewModelScope.launch {
                val results = resourceRepository.searchResources(query)
                _uiState.update { it.copy(resources = results) }
            }
        } else {
            loadResources()
        }
    }
}
