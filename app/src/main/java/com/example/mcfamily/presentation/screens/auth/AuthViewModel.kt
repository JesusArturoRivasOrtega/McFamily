// ── REEMPLAZA presentation/screens/auth/AuthViewModel.kt ──
package com.example.mcfamily.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcfamily.domain.model.FamilyProfile
import com.example.mcfamily.domain.repository.AuthRepository
import com.example.mcfamily.domain.repository.FamilyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val familyName: String = "",
    val isLogin: Boolean = true,
    val isChildMode: Boolean = false,   // ← selector en pantalla
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false,
    val isChild: Boolean = false        // ← resultado tras login
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val familyRepository: FamilyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        if (authRepository.isAuthenticated) {
            // ya autenticado: leer rol
            viewModelScope.launch {
                val userId = authRepository.currentUserId ?: return@launch
                familyRepository.getFamilyProfile(userId).firstOrNull()?.let { profile ->
                    _uiState.update { it.copy(
                        isAuthenticated = true,
                        isChild = profile.role == "CHILD"
                    )}
                }
            }
        }
    }

    fun updateEmail(v: String) { _uiState.update { it.copy(email = v, error = null) } }
    fun updatePassword(v: String) { _uiState.update { it.copy(password = v, error = null) } }
    fun updateFamilyName(v: String) { _uiState.update { it.copy(familyName = v) } }
    fun toggleMode() { _uiState.update { it.copy(isLogin = !it.isLogin, error = null) } }
    fun setChildMode(child: Boolean) { _uiState.update { it.copy(isChildMode = child, error = null) } }

    fun submit() {
        val s = _uiState.value
        if (s.email.isBlank() || s.password.isBlank()) {
            _uiState.update { it.copy(error = "Completa todos los campos") }; return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val result = if (s.isLogin) authRepository.signIn(s.email, s.password)
            else authRepository.signUp(s.email, s.password, s.familyName)

            result
                .onSuccess { userId ->
                    if (!s.isLogin) {
                        val role = if (s.isChildMode) "CHILD" else "ADULT"
                        val profile = FamilyProfile(
                            id = userId,
                            familyName = s.familyName,
                            caregiverName = s.familyName,
                            childName = "",
                            roomNumber = "",
                            admissionDate = Date(),
                            phone = "",
                            email = s.email,
                            memberSince = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale("es", "MX")).format(Date()),
                            role = role
                        )
                        familyRepository.createFamilyProfile(profile)
                        _uiState.update { it.copy(isLoading = false, isAuthenticated = true, isChild = s.isChildMode) }
                    } else {
                        // Login: leer perfil para saber rol
                        familyRepository.getFamilyProfile(userId).firstOrNull()?.let { profile ->
                            _uiState.update { it.copy(isLoading = false, isAuthenticated = true, isChild = profile.role == "CHILD") }
                        } ?: _uiState.update { it.copy(isLoading = false, isAuthenticated = true, isChild = false) }
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.localizedMessage ?: "Error de autenticación") }
                }
        }
    }
}
