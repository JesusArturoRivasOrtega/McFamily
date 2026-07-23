package com.example.mcfamily.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.example.mcfamily.data.firebase.FirebaseConstants
import com.example.mcfamily.data.model.CheckInDto
import com.example.mcfamily.data.model.toDomain
import com.example.mcfamily.data.model.toDto
import com.example.mcfamily.domain.model.WellnessCheckIn
import com.example.mcfamily.domain.model.WellnessState
import com.example.mcfamily.domain.repository.WellnessRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.emptyList

@Singleton
class WellnessRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : WellnessRepository {

    private val collection get() = firestore.collection(FirebaseConstants.COLLECTION_CHECKINS)

    override fun getCheckIns(familyId: String): Flow<List<WellnessCheckIn>> = callbackFlow {
        val listener = collection
            .whereEqualTo("familyId", familyId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(CheckInDto::class.java)?.toDomain(doc.id)
                } ?: emptyList()

                trySend(items)
            }

        awaitClose { listener.remove() }
    }

    override fun getLatestCheckIn(familyId: String): Flow<WellnessCheckIn?> = callbackFlow {
        val listener = collection
            .whereEqualTo("familyId", familyId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val doc = snapshot?.documents?.firstOrNull()
                trySend(doc?.toObject(CheckInDto::class.java)?.toDomain(doc.id))
            }
        awaitClose { listener.remove() }
    }

    override suspend fun saveCheckIn(checkIn: WellnessCheckIn): Result<String> {
        return try {
            val docRef = collection.add(checkIn.toDto()).await()
            Result.success(docRef.id)
        } catch (e: Exception) { Result.failure(e) }
    }

    override fun getWellnessState(familyId: String): Flow<WellnessState> {
        return getLatestCheckIn(familyId).map { checkIn ->
            if (checkIn != null) {
                val fmt = SimpleDateFormat("dd/MM/yyyy", Locale("es", "MX"))
                WellnessState(checkIn.sleepScore, checkIn.energyScore, checkIn.stressScore, fmt.format(checkIn.date), checkIn.emotionLevel)
            } else WellnessState()
        }
    }
}
