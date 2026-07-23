package com.example.mcfamily.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.example.mcfamily.data.firebase.FirebaseConstants
import com.example.mcfamily.data.model.AppointmentDto
import com.example.mcfamily.data.model.toDomain
import com.example.mcfamily.data.model.toDto
import com.example.mcfamily.domain.model.MedicalAppointment
import com.example.mcfamily.domain.repository.AgendaRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AgendaRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : AgendaRepository {

    private val collection get() = firestore.collection(FirebaseConstants.COLLECTION_APPOINTMENTS)

    override fun getAppointments(familyId: String): Flow<List<MedicalAppointment>> = callbackFlow {
        val listener = collection
            .whereEqualTo("familyId", familyId)
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(AppointmentDto::class.java)?.toDomain(doc.id)
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    override fun getUpcomingAppointments(familyId: String): Flow<List<MedicalAppointment>> =
        getAppointments(familyId).map { list -> list.filter { it.date.after(Date()) && !it.isCompleted }.sortedBy { it.date } }

    override fun getPastAppointments(familyId: String): Flow<List<MedicalAppointment>> =
        getAppointments(familyId).map { list -> list.filter { it.date.before(Date()) || it.isCompleted }.sortedByDescending { it.date } }

    override suspend fun addAppointment(appointment: MedicalAppointment): Result<String> {
        return try {
            val docRef = collection.add(appointment.toDto()).await()
            Result.success(docRef.id)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun updateAppointment(appointment: MedicalAppointment): Result<Unit> {
        return try {
            collection.document(appointment.id).set(appointment.toDto()).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun deleteAppointment(appointmentId: String): Result<Unit> {
        return try {
            collection.document(appointmentId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }
}
