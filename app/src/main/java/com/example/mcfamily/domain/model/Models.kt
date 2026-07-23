package com.example.mcfamily.domain.model

import java.util.Date

// ── Usuario y Familia ──

enum class UserRole { ADULT, CHILD }

data class FamilyProfile(
    val id: String = "",
    val familyName: String = "",
    val caregiverName: String = "",
    val childName: String = "",
    val childAge: Int = 0,
    val diagnosis: String = "",
    val roomNumber: String = "",
    val admissionDate: Date = Date(),
    val phone: String = "",
    val email: String = "",
    val memberSince: String = "",
    val photoUrl: String? = null,
    val role: String = "ADULT"          // ← NUEVO: "ADULT" | "CHILD"
)

// ── Check-in Emocional ──

enum class EmotionLevel(val label: String, val emoji: String) {
    VERY_BAD("Muy mal", "\uD83D\uDE23"),
    BAD("Mal", "\uD83D\uDE1F"),
    NEUTRAL("Regular", "\uD83D\uDE10"),
    GOOD("Bien", "\uD83D\uDE42"),
    VERY_GOOD("Muy bien", "\uD83D\uDE04")
}

data class WellnessCheckIn(
    val id: String = "",
    val familyId: String = "",
    val date: Date = Date(),
    val emotionLevel: EmotionLevel = EmotionLevel.NEUTRAL,
    val sleepScore: Int = 5,
    val energyScore: Int = 5,
    val stressScore: Int = 5,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class WellnessState(
    val sleepScore: Int = 0,
    val energyScore: Int = 0,
    val stressScore: Int = 0,
    val lastCheckInDate: String = "",
    val emotionLevel: EmotionLevel? = null
)

// ── Agenda Médica ──

enum class AppointmentType(val label: String) {
    CONSULTATION("Consulta médica"),
    LAB("Laboratorio"),
    THERAPY("Terapia"),
    SURGERY("Cirugía"),
    FOLLOW_UP("Seguimiento"),
    OTHER("Otro")
}

data class MedicalAppointment(
    val id: String = "",
    val familyId: String = "",
    val title: String = "",
    val date: Date = Date(),
    val time: String = "",
    val type: AppointmentType = AppointmentType.CONSULTATION,
    val location: String = "",
    val notes: String = "",
    val isCompleted: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

// ── Memoria Digital ──

data class MemoryEntry(
    val id: String = "",
    val familyId: String = "",
    val title: String = "",
    val content: String = "",
    val date: Date = Date(),
    val photoBase64: String? = null,
    val tags: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

// ── Chatbot ──

data class ChatMessage(
    val id: String = "",
    val content: String = "",
    val isFromUser: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val quickReplies: List<String> = emptyList()
)

// ── Recursos ──

enum class ResourceCategory(val label: String) {
    ALL("Todos"),
    HEALTH("Salud"),
    EMOTIONAL("Apoyo Emocional"),
    FINANCIAL("Financiero")
}

data class Resource(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: ResourceCategory = ResourceCategory.ALL,
    val iconType: String = "health",
    val url: String = ""
)

// ── Dibujo del niño ──                  ← NUEVO

data class ChildDrawing(
    val id: String = "",
    val familyId: String = "",
    val title: String = "",
    val imageBase64: String = "",         // PNG guardado en base64
    val timestamp: Long = System.currentTimeMillis()
)