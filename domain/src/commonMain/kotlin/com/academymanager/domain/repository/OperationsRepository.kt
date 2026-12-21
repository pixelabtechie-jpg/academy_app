package com.academymanager.domain.repository

interface OperationsRepository {
    suspend fun getAcademySettings(academyId: String): Result<Map<String, Any?>>
    suspend fun saveAcademySettings(academyId: String, settings: Map<String, Any>): Result<Unit>
    suspend fun getCollectionItems(academyId: String, collection: String): Result<List<Map<String, Any?>>>
    suspend fun addCollectionItem(academyId: String, collection: String, item: Map<String, Any>): Result<String>
    suspend fun updateCollectionItem(academyId: String, collection: String, id: String, item: Map<String, Any>): Result<Unit>
    suspend fun deleteCollectionItem(academyId: String, collection: String, id: String): Result<Unit>
    /** Academy updates are backend notifications; pinning has its own endpoint. */
    suspend fun toggleUpdatePin(id: String): Result<Unit>
    suspend fun getPath(path: String): Result<Map<String, Any?>>
    suspend fun postPath(path: String, body: Map<String, Any> = emptyMap()): Result<Map<String, Any?>>
    suspend fun putPath(path: String, body: Map<String, Any> = emptyMap()): Result<Map<String, Any?>>
    suspend fun deletePath(path: String): Result<Unit>
    suspend fun uploadFile(
        path: String,
        bytes: ByteArray,
        fileName: String,
        mimeType: String,
        fieldName: String = "file"
    ): Result<Map<String, Any?>>
    suspend fun submitMultipartJson(
        path: String,
        data: Map<String, Any>,
        fileFieldName: String,
        bytes: ByteArray,
        fileName: String,
        mimeType: String
    ): Result<Map<String, Any?>>
}
