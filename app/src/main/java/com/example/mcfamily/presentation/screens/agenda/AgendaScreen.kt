package com.example.mcfamily.presentation.screens.agenda

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mcfamily.domain.model.AppointmentType
import com.example.mcfamily.domain.model.MedicalAppointment
import com.example.mcfamily.presentation.components.*
import com.example.mcfamily.presentation.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendaScreen(
    onBack: () -> Unit,
    viewModel: AgendaViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        // ── Top bar ──
        TopAppBar(
            title = {
                Column {
                    Text("Agenda médica", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        "${state.upcomingAppointments.size} próximas citas",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                }
            },
            actions = {
                Button(
                    onClick = viewModel::showAddDialog,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nueva", fontSize = 13.sp)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // ── Próximas citas ──
            if (state.upcomingAppointments.isNotEmpty()) {
                SectionTitle("Próximas citas")
                state.upcomingAppointments.forEach { apt ->
                    AppointmentCard(appointment = apt, onDelete = { viewModel.deleteAppointment(it) })
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // ── Citas pasadas ──
            if (state.pastAppointments.isNotEmpty()) {
                SectionTitle("Citas pasadas")
                state.pastAppointments.forEach { apt ->
                    AppointmentCard(appointment = apt, isPast = true, onDelete = { viewModel.deleteAppointment(it) })
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            if (state.upcomingAppointments.isEmpty() && state.pastAppointments.isEmpty() && !state.isLoading) {
                EmptyState(
                    icon = Icons.Default.CalendarMonth,
                    message = "No tienes citas registradas.\nAgrega tu primera cita médica."
                )
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // ── Dialog agregar cita ──
    if (state.showAddDialog) {
        AddAppointmentDialog(state = state, viewModel = viewModel)
    }
}

@Composable
private fun AppointmentCard(
    appointment: MedicalAppointment,
    isPast: Boolean = false,
    onDelete: (String) -> Unit
) {
    val dateFormat = SimpleDateFormat("MMM", Locale("es", "MX"))
    val dayFormat = SimpleDateFormat("dd", Locale("es", "MX"))
    val monthStr = dateFormat.format(appointment.date).uppercase()
    val dayStr = dayFormat.format(appointment.date)

    val typeIcon = when (appointment.type) {
        AppointmentType.CONSULTATION -> Icons.Default.MedicalServices
        AppointmentType.LAB -> Icons.Default.Science
        AppointmentType.THERAPY -> Icons.Default.Psychology
        AppointmentType.SURGERY -> Icons.Default.LocalHospital
        else -> Icons.Default.Event
    }

    val typeColor = when (appointment.type) {
        AppointmentType.CONSULTATION -> InfoBlue
        AppointmentType.LAB -> SuccessGreen
        AppointmentType.THERAPY -> MemoryGradientEnd
        AppointmentType.SURGERY -> ErrorRed
        else -> OrangePrimary
    }

    McCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Fecha grande
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(50.dp)
            ) {
                Text(monthStr, style = MaterialTheme.typography.labelSmall, color = OrangePrimary, fontWeight = FontWeight.Bold)
                Text(dayStr, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(appointment.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                if (appointment.time.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = TextSecondary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(appointment.time, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
                if (appointment.location.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = TextSecondary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(appointment.location, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            Icon(typeIcon, contentDescription = null, tint = typeColor, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun AddAppointmentDialog(
    state: AgendaUiState,
    viewModel: AgendaViewModel
) {
    AlertDialog(
        onDismissRequest = viewModel::hideAddDialog,
        title = { Text("Agregar cita", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = state.newTitle,
                    onValueChange = viewModel::updateTitle,
                    label = { Text("Título") },
                    placeholder = { Text("Ej: Consulta con oncología") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.newDate,
                        onValueChange = viewModel::updateDate,
                        label = { Text("Fecha") },
                        placeholder = { Text("dd/mm/aaaa") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = state.newTime,
                        onValueChange = viewModel::updateTime,
                        label = { Text("Hora") },
                        placeholder = { Text("HH:mm") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
                OutlinedTextField(
                    value = state.newLocation,
                    onValueChange = viewModel::updateLocation,
                    label = { Text("Ubicación") },
                    placeholder = { Text("Hospital, piso, consultorio") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = state.newNotes,
                    onValueChange = viewModel::updateNotes,
                    label = { Text("Notas (opcional)") },
                    placeholder = { Text("Recordatorios o información adicional") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            McPrimaryButton(
                text = if (state.isSaving) "Guardando..." else "Guardar cita",
                onClick = viewModel::saveAppointment,
                enabled = state.newTitle.isNotBlank() && !state.isSaving
            )
        },
        dismissButton = {}
    )
}
