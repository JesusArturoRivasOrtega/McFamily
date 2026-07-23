package com.example.mcfamily.data.model

import com.google.firebase.Timestamp
import com.example.mcfamily.domain.model.*

// ── Firebase DTOs ──

data class FamilyDto(
    val familyName: String = "",
    val caregiverName: String = "",
    val childName: String = "",
    val childAge: Int = 0,
    val diagnosis: String = "",
    val roomNumber: String = "",
    val admissionDate: Timestamp = Timestamp.now(),
    val phone: String = "",
    val email: String = "",
    val memberSince: String = "",
    val photoUrl: String? = null,
    val role: String = "ADULT"          // ← NUEVO: "ADULT" | "CHILD"
)

data class CheckInDto(
    val familyId: String = "",
    val date: Timestamp = Timestamp.now(),
    val emotionLevel: String = "NEUTRAL",
    val sleepScore: Int = 5,
    val energyScore: Int = 5,
    val stressScore: Int = 5,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class AppointmentDto(
    val familyId: String = "",
    val title: String = "",
    val date: Timestamp = Timestamp.now(),
    val time: String = "",
    val type: String = "CONSULTATION",
    val location: String = "",
    val notes: String = "",
    val isCompleted: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class MemoryDto(
    val familyId: String = "",
    val title: String = "",
    val content: String = "",
    val date: Timestamp = Timestamp.now(),
    val photoBase64: String? = null,
    val tags: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

data class ResourceDto(
    val title: String = "",
    val description: String = "",
    val category: String = "ALL",
    val iconType: String = "health",
    val url: String = ""
)

// ── NUEVO: DTO para dibujos del niño ──

data class ChildDrawingDto(
    val familyId: String = "",
    val title: String = "",
    val imageBase64: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

// ── Mappers: DTO → Domain ──

fun FamilyDto.toDomain(id: String) = FamilyProfile(
    id = id,
    familyName = familyName,
    caregiverName = caregiverName,
    childName = childName,
    childAge = childAge,
    diagnosis = diagnosis,
    roomNumber = roomNumber,
    admissionDate = admissionDate.toDate(),
    phone = phone,
    email = email,
    memberSince = memberSince,
    photoUrl = photoUrl,
    role = role                         // ← NUEVO
)

fun FamilyProfile.toDto() = FamilyDto(
    familyName = familyName,
    caregiverName = caregiverName,
    childName = childName,
    childAge = childAge,
    diagnosis = diagnosis,
    roomNumber = roomNumber,
    admissionDate = Timestamp(admissionDate),
    phone = phone,
    email = email,
    memberSince = memberSince,
    photoUrl = photoUrl,
    role = role                         // ← NUEVO
)

fun CheckInDto.toDomain(id: String) = WellnessCheckIn(
    id = id,
    familyId = familyId,
    date = date.toDate(),
    emotionLevel = try {
        EmotionLevel.valueOf(emotionLevel)
    } catch (_: Exception) {
        EmotionLevel.NEUTRAL
    },
    sleepScore = sleepScore,
    energyScore = energyScore,
    stressScore = stressScore,
    notes = notes,
    timestamp = timestamp
)

fun WellnessCheckIn.toDto() = CheckInDto(
    familyId = familyId,
    date = Timestamp(date),
    emotionLevel = emotionLevel.name,
    sleepScore = sleepScore,
    energyScore = energyScore,
    stressScore = stressScore,
    notes = notes,
    timestamp = timestamp
)

fun AppointmentDto.toDomain(id: String) = MedicalAppointment(
    id = id,
    familyId = familyId,
    title = title,
    date = date.toDate(),
    time = time,
    type = try {
        AppointmentType.valueOf(type)
    } catch (_: Exception) {
        AppointmentType.CONSULTATION
    },
    location = location,
    notes = notes,
    isCompleted = isCompleted,
    timestamp = timestamp
)

fun MedicalAppointment.toDto() = AppointmentDto(
    familyId = familyId,
    title = title,
    date = Timestamp(date),
    time = time,
    type = type.name,
    location = location,
    notes = notes,
    isCompleted = isCompleted,
    timestamp = timestamp
)

fun MemoryDto.toDomain(id: String) = MemoryEntry(
    id = id,
    familyId = familyId,
    title = title,
    content = content,
    date = date.toDate(),
    photoBase64 = photoBase64,
    tags = tags,
    timestamp = timestamp
)

fun MemoryEntry.toDto() = MemoryDto(
    familyId = familyId,
    title = title,
    content = content,
    date = Timestamp(date),
    photoBase64 = photoBase64,
    tags = tags,
    timestamp = timestamp
)

fun ResourceDto.toDomain(id: String) = Resource(
    id = id,
    title = title,
    description = description,
    category = try {
        ResourceCategory.valueOf(category)
    } catch (_: Exception) {
        ResourceCategory.ALL
    },
    iconType = iconType,
    url = url
)

// ── NUEVO: Mapper ChildDrawing ──

fun ChildDrawingDto.toDomain(id: String) = ChildDrawing(
    id = id,
    familyId = familyId,
    title = title,
    imageBase64 = imageBase64,
    timestamp = timestamp
)

fun ChildDrawing.toDto() = ChildDrawingDto(
    familyId = familyId,
    title = title,
    imageBase64 = imageBase64,
    timestamp = timestamp
)