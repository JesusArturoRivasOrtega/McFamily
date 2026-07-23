package com.example.mcfamily.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.example.mcfamily.data.firebase.FirebaseConstants
import com.example.mcfamily.data.model.MemoryDto
import com.example.mcfamily.data.model.toDomain
import com.example.mcfamily.data.model.toDto
import com.example.mcfamily.domain.model.MemoryEntry
import com.example.mcfamily.domain.repository.MemoryRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemoryRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : MemoryRepository {

    private val collection get() = firestore.collection(FirebaseConstants.COLLECTION_MEMORIES)

    override fun getMemories(familyId: String): Flow<List<MemoryEntry>> = callbackFlow {
        val listener = collection
            .whereEqualTo("familyId", familyId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(MemoryDto::class.java)?.toDomain(doc.id)
                } ?: emptyList()

                trySend(items)
            }

        awaitClose { listener.remove() }
    }

    override suspend fun addMemory(memory: MemoryEntry): Result<String> {
        return try {
            val docRef = collection.add(memory.toDto()).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteMemory(memoryId: String): Result<Unit> {
        return try {
            collection.document(memoryId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMemoryCount(familyId: String): Int {
        return try {
            collection.whereEqualTo("familyId", familyId).get().await().size()
        } catch (e: Exception) {
            0
        }
    }
}