package com.example.mcfamily.presentation.child.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcfamily.domain.repository.AuthRepository
import com.example.mcfamily.domain.repository.FamilyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChildHomeUiState(
    val childName: String = "",
    val greeting: String  = "¡Hola!"
)

@HiltViewModel
class ChildHomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val familyRepository: FamilyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChildHomeUiState())
    val uiState: StateFlow<ChildHomeUiState> = _uiState.asStateFlow()

    init {
        loadProfile()   // ← llamada desde init, no return en init
    }

    private fun loadProfile() {
        val userId = authRepository.currentUserId ?: return   // ← return válido aquí
        viewModelScope.launch {
            familyRepository.getFamilyProfile(userId).collect { profile ->
                _uiState.update { it.copy(childName = profile?.familyName ?: "") }
            }
        }
    }
}
