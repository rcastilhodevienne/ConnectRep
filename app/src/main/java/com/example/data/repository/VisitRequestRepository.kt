package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.FirestoreCollections
import com.example.data.model.Representative
import com.example.data.model.VisitRequest
import com.example.data.model.VisitStatus
import com.example.data.model.VisitType
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class VisitRequestRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
      ?: throw IllegalStateException("Usuário precisa estar autenticado com Google.")
  }

  fun observeIncomingVisitRequests(repOwnerUid: String): Flow<List<VisitRequest>> = flow {
    require(repOwnerUid.isNotBlank()) { "UID inválido" }
    val path = FirestoreCollections.VISIT_REQUESTS
    emitAll(
      db.collection(path)
        .whereEqualTo("representativeOwnerUid", repOwnerUid)
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(VisitRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path, repOwnerUid)
          throw error
        }
    )
  }

  fun observeOutgoingVisitRequests(requesterUid: String): Flow<List<VisitRequest>> = flow {
    require(requesterUid.isNotBlank()) { "UID inválido" }
    val path = FirestoreCollections.VISIT_REQUESTS
    emitAll(
      db.collection(path)
        .whereEqualTo("requesterUid", requesterUid)
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(VisitRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path, requesterUid)
          throw error
        }
    )
  }

  suspend fun getVisitRequestById(requestId: String): Result<VisitRequest?> {
    val path = "${FirestoreCollections.VISIT_REQUESTS}/$requestId"
    return try {
      requireUserId()
      require(requestId.isNotBlank()) { "ID da solicitação inválido." }
      val snapshot = db.collection(FirestoreCollections.VISIT_REQUESTS).document(requestId).get().await()
      val request =
        if (snapshot.exists()) {
          snapshot.toObject(VisitRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } else {
          null
        }
      Result.success(request)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, path)
      Result.failure(e)
    }
  }

  suspend fun submitVisitRequest(
    representative: Representative,
    companyName: String,
    companyTaxId: String,
    requesterName: String,
    requesterRole: String,
    requesterEmail: String,
    requesterPhone: String,
    visitType: VisitType,
    preferredDate: String,
    preferredTime: String,
    meetingLocation: String,
    objective: String,
  ): Result<Unit> {
    var docPath = FirestoreCollections.VISIT_REQUESTS
    return try {
      val uid = requireUserId()
      val repId = representative.id.ifBlank { representative.ownerUid }
      require(repId.isNotBlank() && representative.ownerUid.isNotBlank()) { "Representante inválido." }
      require(companyName.trim().length in 2..100) { "Nome da empresa deve ter 2 a 100 caracteres." }
      require(companyTaxId.trim().length in 4..30) { "Informe um CNPJ ou CPF válido." }
      require(requesterName.trim().length in 2..80) { "Informe o nome do responsável." }
      require(requesterRole.trim().length in 2..80) { "Informe o cargo do responsável." }
      require(requesterEmail.trim().length in 5..120) { "Informe um e-mail corporativo válido." }
      require(requesterPhone.trim().length in 5..30) { "Informe um telefone/WhatsApp válido." }
      require(preferredDate.trim().length in 4..30) { "Informe a data sugerida." }
      require(preferredTime.trim().length in 2..20) { "Informe o horário sugerido." }
      require(meetingLocation.trim().length in 2..200) { "Informe o endereço ou plataforma da reunião." }
      require(objective.trim().length in 4..600) { "Descreva o objetivo da visita (mín. 4 caracteres)." }

      val docRef = db.collection(FirestoreCollections.VISIT_REQUESTS).document()
      docPath = docRef.path
      val payload = mapOf(
        "representativeId" to repId,
        "representativeOwnerUid" to representative.ownerUid,
        "representativeName" to representative.fullName.take(80),
        "requesterUid" to uid,
        "companyName" to companyName.trim(),
        "companyTaxId" to companyTaxId.trim(),
        "requesterName" to requesterName.trim(),
        "requesterRole" to requesterRole.trim(),
        "requesterEmail" to requesterEmail.trim(),
        "requesterPhone" to requesterPhone.trim(),
        "visitType" to visitType.value,
        "preferredDate" to preferredDate.trim(),
        "preferredTime" to preferredTime.trim(),
        "meetingLocation" to meetingLocation.trim(),
        "objective" to objective.trim(),
        "status" to VisitStatus.PENDING.value,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateVisitRequestStatus(
    requestId: String,
    newStatus: VisitStatus,
    responseNote: String? = null,
  ): Result<Unit> {
    val docPath = "${FirestoreCollections.VISIT_REQUESTS}/$requestId"
    return try {
      requireUserId()
      require(requestId.isNotBlank()) { "ID da solicitação inválido." }
      val updates = mutableMapOf<String, Any>(
        "status" to newStatus.value,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      val cleanNote = responseNote?.trim()?.take(400)
      if (!cleanNote.isNullOrEmpty()) {
        updates["responseNote"] = cleanNote
      }
      db.collection(FirestoreCollections.VISIT_REQUESTS).document(requestId).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun cancelPendingVisitRequest(requestId: String): Result<Unit> {
    val docPath = "${FirestoreCollections.VISIT_REQUESTS}/$requestId"
    return try {
      requireUserId()
      require(requestId.isNotBlank()) { "ID da solicitação inválido." }
      db.collection(FirestoreCollections.VISIT_REQUESTS).document(requestId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  private fun logFlowError(
    error: Throwable,
    operationType: OperationType,
    path: String,
    expectedUid: String,
  ) {
    val firestoreError =
      generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    if (firestoreError == null && error is CancellationException) return
    val exceptionToLog = firestoreError ?: (error as? Exception)
    if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
      handleFirestoreError(exceptionToLog, operationType, path)
    }
  }
}
