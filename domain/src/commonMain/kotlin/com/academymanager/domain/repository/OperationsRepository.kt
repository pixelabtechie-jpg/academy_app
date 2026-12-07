package com.academymanager.domain.repository

interface OperationsRepository {
    suspend fun saveAcademySettings(academyId: String, settings: Map<String, Any>): Result<Unit>
    suspend fun getCollectionItems(academyId: String, collection: String): Result<List<Map<String, Any?>>>
    suspend fun addCollectionItem(academyId: String, collection: String, item: Map<String, Any>): Result<String>
    suspend fun updateCollectionItem(academyId: String, collection: String, id: String, item: Map<String, Any>): Result<Unit>
    suspend fun deleteCollectionItem(academyId: String, collection: String, id: String): Result<Unit>
}
