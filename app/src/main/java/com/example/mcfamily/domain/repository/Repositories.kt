package com.example.mcfamily.domain.repository

import com.example.mcfamily.domain.model.*
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUserId: String?
    val isAuthenticated: Boolean
    suspend fun signIn(email: String, password: String): Result<String>
    suspend fun signUp(email: String, password: String, familyName: String): Result<String>
    suspend fun signOut()
}

interface FamilyRepository {
    fun getFamilyProfile(familyId: String): Flow<FamilyProfile?>
    suspend fun updateFamilyProfile(profile: FamilyProfile): Result<Unit>
    suspend fun createFamilyProfile(profile: FamilyProfile): Result<String>
}

interface WellnessRepository {
    fun getCheckIns(familyId: String): Flow<List<WellnessCheckIn>>
    fun getLatestCheckIn(familyId: String): Flow<WellnessCheckIn?>
    suspend fun saveCheckIn(checkIn: WellnessCheckIn): Result<String>
    fun getWellnessState(familyId: String): Flow<WellnessState>
}

interface AgendaRepository {
    fun getAppointments(familyId: String): Flow<List<MedicalAppointment>>
    fun getUpcomingAppointments(familyId: String): Flow<List<MedicalAppointment>>
    fun getPastAppointments(familyId: String): Flow<List<MedicalAppointment>>
    suspend fun addAppointment(appointment: MedicalAppointment): Result<String>
    suspend fun updateAppointment(appointment: MedicalAppointment): Result<Unit>
    suspend fun deleteAppointment(appointmentId: String): Result<Unit>
}

interface MemoryRepository {
    fun getMemories(familyId: String): Flow<List<MemoryEntry>>
    suspend fun addMemory(memory: MemoryEntry): Result<String>
    suspend fun deleteMemory(memoryId: String): Result<Unit>
    suspend fun getMemoryCount(familyId: String): Int
}

interface ChatRepository {
    fun getMessages(familyId: String): Flow<List<ChatMessage>>
    suspend fun sendMessage(familyId: String, message: String): Result<ChatMessage>
    suspend fun getInitialGreeting(): ChatMessage
    suspend fun resetConversation()
}

interface ResourceRepository {
    fun getResources(): Flow<List<Resource>>
    fun getResourcesByCategory(category: ResourceCategory): Flow<List<Resource>>
    suspend fun searchResources(query: String): List<Resource>
}
