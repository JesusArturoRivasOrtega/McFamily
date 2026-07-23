package com.example.mcfamily.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.example.mcfamily.data.firebase.FirebaseConstants
import com.example.mcfamily.data.model.FamilyDto
import com.example.mcfamily.data.model.toDomain
import com.example.mcfamily.data.model.toDto
import com.example.mcfamily.domain.model.FamilyProfile
import com.example.mcfamily.domain.repository.FamilyRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FamilyRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : FamilyRepository {

    private val collection get() = firestore.collection(FirebaseConstants.COLLECTION_FAMILIES)

    override fun getFamilyProfile(familyId: String): Flow<FamilyProfile?> = callbackFlow {
        val listener = collection.document(familyId).addSnapshotListener { snapshot, error ->
            if (error != null) { close(error); return@addSnapshotListener }
            val dto = snapshot?.toObject(FamilyDto::class.java)
            trySend(dto?.toDomain(familyId))
        }
        awaitClose { listener.remove() }
    }

    override suspend fun updateFamilyProfile(profile: FamilyProfile): Result<Unit> {
        return try {
            collection.document(profile.id).set(profile.toDto()).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun createFamilyProfile(profile: FamilyProfile): Result<String> {
        return try {
            collection.document(profile.id).set(profile.toDto()).await()
            Result.success(profile.id)
        } catch (e: Exception) { Result.failure(e) }
    }
}
