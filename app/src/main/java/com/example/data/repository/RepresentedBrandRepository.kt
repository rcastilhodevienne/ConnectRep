package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.FirestoreCollections
import com.example.data.model.RepresentedBrand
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

class RepresentedBrandRepository(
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

  fun observeBrandsForRepresentative(repId: String): Flow<List<RepresentedBrand>> = flow {
    val uid = requireUserId()
    if (repId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    val path = "${FirestoreCollections.REPRESENTATIVES}/$repId/${FirestoreCollections.BRANDS}"
    emitAll(
      db.collection(FirestoreCollections.REPRESENTATIVES)
        .document(repId)
        .collection(FirestoreCollections.BRANDS)
        .whereEqualTo("published", true)
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(RepresentedBrand::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  suspend fun addBrand(
    brandName: String,
    segment: String?,
    logoUrl: String?,
  ): Result<Unit> {
    var docPath = "${FirestoreCollections.REPRESENTATIVES}/${auth.currentUser?.uid ?: "unauthenticated"}/${FirestoreCollections.BRANDS}"
    return try {
      val uid = requireUserId()
      val cleanBrand = brandName.trim()
      require(cleanBrand.length in 1..80) { "Nome da marca deve ter entre 1 e 80 caracteres." }

      val docRef = db.collection(FirestoreCollections.REPRESENTATIVES)
        .document(uid)
        .collection(FirestoreCollections.BRANDS)
        .document()
      docPath = docRef.path

      val payload = mapOf(
        "ownerUid" to uid,
        "representativeId" to uid,
        "brandName" to cleanBrand,
        "segment" to segment?.trim()?.take(60)?.takeIf { it.isNotEmpty() },
        "logoUrl" to logoUrl?.trim()?.take(500)?.takeIf { it.isNotEmpty() },
        "published" to true,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }

      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateBrand(
    brandId: String,
    brandName: String,
    segment: String?,
    logoUrl: String?,
    published: Boolean = true,
  ): Result<Unit> {
    var docPath = "${FirestoreCollections.REPRESENTATIVES}/${auth.currentUser?.uid ?: "unauthenticated"}/${FirestoreCollections.BRANDS}/$brandId"
    return try {
      val uid = requireUserId()
      val cleanBrand = brandName.trim()
      require(brandId.isNotBlank()) { "ID da marca inválido." }
      require(cleanBrand.length in 1..80) { "Nome da marca deve ter entre 1 e 80 caracteres." }

      val docRef = db.collection(FirestoreCollections.REPRESENTATIVES)
        .document(uid)
        .collection(FirestoreCollections.BRANDS)
        .document(brandId)
      docPath = docRef.path

      docRef.update(
        mapOf(
          "brandName" to cleanBrand,
          "segment" to (segment?.trim()?.take(60) ?: ""),
          "logoUrl" to (logoUrl?.trim()?.take(500) ?: ""),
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

  suspend fun deleteBrand(brandId: String): Result<Unit> {
    var docPath = "${FirestoreCollections.REPRESENTATIVES}/${auth.currentUser?.uid ?: "unauthenticated"}/${FirestoreCollections.BRANDS}/$brandId"
    return try {
      val uid = requireUserId()
      require(brandId.isNotBlank()) { "ID da marca inválido." }
      val docRef = db.collection(FirestoreCollections.REPRESENTATIVES)
        .document(uid)
        .collection(FirestoreCollections.BRANDS)
        .document(brandId)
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
