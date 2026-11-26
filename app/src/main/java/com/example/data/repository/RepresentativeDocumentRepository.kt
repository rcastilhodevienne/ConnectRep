package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.DocumentCategory
import com.example.data.model.FirestoreCollections
import com.example.data.model.RepresentativeDocument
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

class RepresentativeDocumentRepository(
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

  fun observeDocumentsForRepresentative(repId: String): Flow<List<RepresentativeDocument>> = flow {
    val uid = requireUserId()
    if (repId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    val path = "${FirestoreCollections.REPRESENTATIVES}/$repId/${FirestoreCollections.DOCUMENTS}"
    emitAll(
      db.collection(FirestoreCollections.REPRESENTATIVES)
        .document(repId)
        .collection(FirestoreCollections.DOCUMENTS)
        .whereEqualTo("published", true)
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(RepresentativeDocument::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  suspend fun addDocument(
    docName: String,
    docType: DocumentCategory,
    docUrl: String,
  ): Result<Unit> {
    var docPath = "${FirestoreCollections.REPRESENTATIVES}/${auth.currentUser?.uid ?: "unauthenticated"}/${FirestoreCollections.DOCUMENTS}"
    return try {
      val uid = requireUserId()
      val cleanName = docName.trim()
      val cleanUrl = docUrl.trim()
      require(cleanName.length in 2..120) { "Nome do documento deve ter entre 2 e 120 caracteres." }
      require(cleanUrl.length in 1..500) { "Informe o link ou arquivo do documento." }

      val docRef = db.collection(FirestoreCollections.REPRESENTATIVES)
        .document(uid)
        .collection(FirestoreCollections.DOCUMENTS)
        .document()
      docPath = docRef.path

      val payload = mapOf(
        "ownerUid" to uid,
        "representativeId" to uid,
        "docName" to cleanName,
        "docType" to docType.value,
        "docUrl" to cleanUrl,
        "published" to true,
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

  suspend fun updateDocument(
    docId: String,
    docName: String,
    docType: DocumentCategory,
    docUrl: String,
    published: Boolean = true,
  ): Result<Unit> {
    var docPath = "${FirestoreCollections.REPRESENTATIVES}/${auth.currentUser?.uid ?: "unauthenticated"}/${FirestoreCollections.DOCUMENTS}/$docId"
    return try {
      val uid = requireUserId()
      val cleanName = docName.trim()
      val cleanUrl = docUrl.trim()
      require(docId.isNotBlank()) { "ID do documento inválido." }
      require(cleanName.length in 2..120) { "Nome do documento deve ter entre 2 e 120 caracteres." }
      require(cleanUrl.length in 1..500) { "Informe o link ou arquivo do documento." }

      val docRef = db.collection(FirestoreCollections.REPRESENTATIVES)
        .document(uid)
        .collection(FirestoreCollections.DOCUMENTS)
        .document(docId)
      docPath = docRef.path

      docRef.update(
        mapOf(
          "docName" to cleanName,
          "docType" to docType.value,
          "docUrl" to cleanUrl,
          "published" to published,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteDocument(docId: String): Result<Unit> {
    var docPath = "${FirestoreCollections.REPRESENTATIVES}/${auth.currentUser?.uid ?: "unauthenticated"}/${FirestoreCollections.DOCUMENTS}/$docId"
    return try {
      val uid = requireUserId()
      require(docId.isNotBlank()) { "ID do documento inválido." }
      val docRef = db.collection(FirestoreCollections.REPRESENTATIVES)
        .document(uid)
        .collection(FirestoreCollections.DOCUMENTS)
        .document(docId)
      docPath = docRef.path
      docRef.delete().await()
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
