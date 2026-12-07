package com.academymanager.data.repository

import com.academymanager.domain.repository.OperationsRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class OperationsRepositoryImpl constructor(
    private val firestore: FirebaseFirestore
) : OperationsRepository {

    override suspend fun saveAcademySettings(
        academyId: String,
        settings: Map<String, Any>
    ): Result<Unit> = runCatching {
        firestore.collection("academies")
            .document(academyId)
            .set(settings, SetOptions.merge())
            .await()
        Unit
    }

    override suspend fun getCollectionItems(
        academyId: String,
        collection: String
    ): Result<List<Map<String, Any?>>> = runCatching {
        val snap = firestore.collection("academies")
            .document(academyId)
            .collection(collection)
            .get()
            .await()
        snap.documents.map { doc ->
            (doc.data ?: emptyMap()).toMutableMap().apply { put("id", doc.id) }
        }
    }

    override suspend fun addCollectionItem(
        academyId: String,
        collection: String,
        item: Map<String, Any>
    ): Result<String> = runCatching {
        val ref = firestore.collection("academies")
            .document(academyId)
            .collection(collection)
            .add(item)
            .await()
        ref.id
    }

    override suspend fun updateCollectionItem(
        academyId: String,
        collection: String,
        id: String,
        item: Map<String, Any>
    ): Result<Unit> = runCatching {
        firestore.collection("academies")
            .document(academyId)
            .collection(collection)
            .document(id)
            .set(item, SetOptions.merge())
            .await()
        Unit
    }

    override suspend fun deleteCollectionItem(
        academyId: String,
        collection: String,
        id: String
    ): Result<Unit> = runCatching {
        firestore.collection("academies")
            .document(academyId)
            .collection(collection)
            .document(id)
            .delete()
            .await()
        Unit
    }
}
