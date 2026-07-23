package com.example.mcfamily.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcfamily.domain.model.FamilyProfile
import com.example.mcfamily.domain.model.WellnessState
import com.example.mcfamily.domain.repository.AuthRepository
import com.example.mcfamily.domain.repository.FamilyRepository
import com.example.mcfamily.domain.repository.WellnessRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class HomeUiState(
    val familyProfile: FamilyProfile? = null,
    val wellnessState: WellnessState = WellnessState(),
    val isLoading: Boolean = true,
    val greeting: String = "Buenos días"
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val familyRepository: FamilyRepository,
    private val wellnessRepository: WellnessRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        val userId = authRepository.currentUserId ?: return

        viewModelScope.launch {
            combine(
                familyRepository.getFamilyProfile(userId),
                wellnessRepository.getWellnessState(userId)
            ) { profile, wellness ->
                HomeUiState(
                    familyProfile = profile,
                    wellnessState = wellness,
                    isLoading = false,
                    greeting = getGreeting()
                )
            }
                .collectLatest { state ->
                    _uiState.value = state
                }
        }
    }

    private fun getGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Buenos días"
            hour < 19 -> "Buenas tardes"
            else -> "Buenas noches"
        }
    }
}