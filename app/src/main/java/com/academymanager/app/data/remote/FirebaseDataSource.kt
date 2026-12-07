package com.academymanager.app.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseDataSource @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    // ---- Auth ----
    suspend fun signInWithCredential(credential: PhoneAuthCredential) =
        auth.signInWithCredential(credential).await()

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun signOut() = auth.signOut()

    // ---- Users ----
    suspend fun getUserProfile(uid: String): Map<String, Any?>? {
        return firestore.collection("users").document(uid).get().await().data
    }

    suspend fun saveUserProfile(uid: String, data: Map<String, Any>) {
        firestore.collection("users").document(uid).set(data).await()
    }

    // ---- Students ----
    suspend fun getStudents(academyId: String): List<Map<String, Any?>> {
        return firestore.collection("academies").document(academyId)
            .collection("students").get().await()
            .documents.map { doc -> doc.data?.plus("id" to doc.id) ?: mapOf("id" to doc.id) }
    }

    suspend fun getStudent(academyId: String, studentId: String): Map<String, Any?>? {
        val doc = firestore.collection("academies").document(academyId)
            .collection("students").document(studentId).get().await()
        return doc.data?.plus("id" to doc.id)
    }

    suspend fun addStudent(academyId: String, data: Map<String, Any>): String {
        val ref = firestore.collection("academies").document(academyId)
            .collection("students").add(data).await()
        return ref.id
    }

    suspend fun updateStudent(academyId: String, studentId: String, data: Map<String, Any>) {
        firestore.collection("academies").document(academyId)
            .collection("students").document(studentId).set(data).await()
    }

    suspend fun deleteStudent(academyId: String, studentId: String) {
        firestore.collection("academies").document(academyId)
            .collection("students").document(studentId).delete().await()
    }

    // ---- Batches ----
    suspend fun getBatches(academyId: String): List<Map<String, Any?>> {
        return firestore.collection("academies").document(academyId)
            .collection("batches").get().await()
            .documents.map { doc -> doc.data?.plus("id" to doc.id) ?: mapOf("id" to doc.id) }
    }

    suspend fun getBatch(academyId: String, batchId: String): Map<String, Any?>? {
        val doc = firestore.collection("academies").document(academyId)
            .collection("batches").document(batchId).get().await()
        return doc.data?.plus("id" to doc.id)
    }

    suspend fun addBatch(academyId: String, data: Map<String, Any>): String {
        val ref = firestore.collection("academies").document(academyId)
            .collection("batches").add(data).await()
        return ref.id
    }

    suspend fun updateBatch(academyId: String, batchId: String, data: Map<String, Any>) {
        firestore.collection("academies").document(academyId)
            .collection("batches").document(batchId).set(data).await()
    }

    suspend fun deleteBatch(academyId: String, batchId: String) {
        firestore.collection("academies").document(academyId)
            .collection("batches").document(batchId).delete().await()
    }

    // ---- Attendance ----
    suspend fun getAttendanceSessions(academyId: String, batchId: String): List<Map<String, Any?>> {
        return firestore.collection("academies").document(academyId)
            .collection("attendance")
            .whereEqualTo("batchId", batchId)
            .get().await()
            .documents.map { doc -> doc.data?.plus("id" to doc.id) ?: mapOf("id" to doc.id) }
    }

    suspend fun getAttendanceSession(academyId: String, sessionId: String): Map<String, Any?>? {
        val doc = firestore.collection("academies").document(academyId)
            .collection("attendance").document(sessionId).get().await()
        return doc.data?.plus("id" to doc.id)
    }

    suspend fun saveAttendanceSession(academyId: String, data: Map<String, Any>): String {
        val ref = firestore.collection("academies").document(academyId)
            .collection("attendance").add(data).await()
        return ref.id
    }

    suspend fun updateAttendanceSession(academyId: String, sessionId: String, data: Map<String, Any>) {
        firestore.collection("academies").document(academyId)
            .collection("attendance").document(sessionId).set(data).await()
    }

    // ---- Fees ----
    suspend fun getFeeInvoices(academyId: String): List<Map<String, Any?>> {
        return firestore.collection("academies").document(academyId)
            .collection("fees").get().await()
            .documents.map { doc -> doc.data?.plus("id" to doc.id) ?: mapOf("id" to doc.id) }
    }

    suspend fun getFeeInvoice(academyId: String, feeId: String): Map<String, Any?>? {
        val doc = firestore.collection("academies").document(academyId)
            .collection("fees").document(feeId).get().await()
        return doc.data?.plus("id" to doc.id)
    }

    suspend fun createFeeInvoice(academyId: String, data: Map<String, Any>): String {
        val ref = firestore.collection("academies").document(academyId)
            .collection("fees").add(data).await()
        return ref.id
    }

    suspend fun updateFeeInvoice(academyId: String, feeId: String, data: Map<String, Any>) {
        firestore.collection("academies").document(academyId)
            .collection("fees").document(feeId).set(data).await()
    }

    // ---- Coaches ----
    suspend fun getCoaches(academyId: String): List<Map<String, Any?>> {
        return firestore.collection("academies").document(academyId)
            .collection("coaches").get().await()
            .documents.map { doc -> doc.data?.plus("id" to doc.id) ?: mapOf("id" to doc.id) }
    }

    suspend fun getCoach(academyId: String, coachId: String): Map<String, Any?>? {
        val doc = firestore.collection("academies").document(academyId)
            .collection("coaches").document(coachId).get().await()
        return doc.data?.plus("id" to doc.id)
    }

    suspend fun addCoach(academyId: String, data: Map<String, Any>): String {
        val ref = firestore.collection("academies").document(academyId)
            .collection("coaches").add(data).await()
        return ref.id
    }

    suspend fun updateCoach(academyId: String, coachId: String, data: Map<String, Any>) {
        firestore.collection("academies").document(academyId)
            .collection("coaches").document(coachId).set(data).await()
    }

    suspend fun deleteCoach(academyId: String, coachId: String) {
        firestore.collection("academies").document(academyId)
            .collection("coaches").document(coachId).delete().await()
    }

    // ---- Notifications ----
    suspend fun getNotifications(academyId: String): List<Map<String, Any?>> {
        return firestore.collection("academies").document(academyId)
            .collection("notifications").get().await()
            .documents.map { doc -> doc.data?.plus("id" to doc.id) ?: mapOf("id" to doc.id) }
    }

    suspend fun sendNotification(academyId: String, data: Map<String, Any>): String {
        val ref = firestore.collection("academies").document(academyId)
            .collection("notifications").add(data).await()
        return ref.id
    }

    suspend fun deleteNotification(academyId: String, notifId: String) {
        firestore.collection("academies").document(academyId)
            .collection("notifications").document(notifId).delete().await()
    }
}
