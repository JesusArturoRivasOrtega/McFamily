package com.example.mcfamily.presentation.screens.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mcfamily.domain.model.AppointmentType
import com.example.mcfamily.domain.model.MedicalAppointment
import com.example.mcfamily.domain.repository.AgendaRepository
import com.example.mcfamily.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class AgendaUiState(
    val upcomingAppointments: List<MedicalAppointment> = emptyList(),
    val pastAppointments: List<MedicalAppointment> = emptyList(),
    val isLoading: Boolean = true,
    val showAddDialog: Boolean = false,
    // Form fields
    val newTitle: String = "",
    val newDate: String = "",
    val newTime: String = "",
    val newType: AppointmentType = AppointmentType.CONSULTATION,
    val newLocation: String = "",
    val newNotes: String = "",
    val isSaving: Boolean = false
)

@HiltViewModel
class AgendaViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val agendaRepository: AgendaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AgendaUiState())
    val uiState: StateFlow<AgendaUiState> = _uiState.asStateFlow()

    init { loadAppointments() }

    private fun loadAppointments() {
        val userId = authRepository.currentUserId ?: return

        viewModelScope.launch {
            combine(
                agendaRepository.getUpcomingAppointments(userId),
                agendaRepository.getPastAppointments(userId)
            ) { upcoming, past ->
                _uiState.value.copy(
                    upcomingAppointments = upcoming,
                    pastAppointments = past,
                    isLoading = false
                )
            }.collectLatest {
                _uiState.value = it
            }
        }
    }

    fun showAddDialog() { _uiState.update { it.copy(showAddDialog = true) } }
    fun hideAddDialog() { _uiState.update { it.copy(showAddDialog = false, newTitle = "", newDate = "", newTime = "", newLocation = "", newNotes = "") } }

    fun updateTitle(v: String) { _uiState.update { it.copy(newTitle = v) } }
    fun updateDate(v: String) { _uiState.update { it.copy(newDate = v) } }
    fun updateTime(v: String) { _uiState.update { it.copy(newTime = v) } }
    fun updateType(v: AppointmentType) { _uiState.update { it.copy(newType = v) } }
    fun updateLocation(v: String) { _uiState.update { it.copy(newLocation = v) } }
    fun updateNotes(v: String) { _uiState.update { it.copy(newNotes = v) } }

    fun saveAppointment() {
        val userId = authRepository.currentUserId ?: return
        val s = _uiState.value
        if (s.newTitle.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("es", "MX"))
            val parsedDate = try { dateFormat.parse(s.newDate) ?: Date() } catch (_: Exception) { Date() }

            val appointment = MedicalAppointment(
                familyId = userId,
                title = s.newTitle,
                date = parsedDate,
                time = s.newTime,
                type = s.newType,
                location = s.newLocation,
                notes = s.newNotes
            )

            agendaRepository.addAppointment(appointment)
            _uiState.update { it.copy(isSaving = false, showAddDialog = false, newTitle = "", newDate = "", newTime = "", newLocation = "", newNotes = "") }
        }
    }

    fun deleteAppointment(id: String) {
        viewModelScope.launch {
            agendaRepository.deleteAppointment(id)
        }
    }
}
