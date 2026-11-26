package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.FirestoreCollections
import com.example.data.model.Representative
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

class RepresentativeRepository(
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

  fun observePublishedRepresentatives(): Flow<List<Representative>> = flow {
    val uid = requireUserId()
    val path = FirestoreCollections.REPRESENTATIVES
    emitAll(
      db.collection(path)
        .whereEqualTo("published", true)
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(Representative::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  fun observeRepresentativeById(repId: String): Flow<Representative?> = flow {
    require(repId.isNotBlank()) { "ID de representante inválido." }
    val uid = requireUserId()
    val path = "${FirestoreCollections.REPRESENTATIVES}/$repId"
    emitAll(
      db.collection(FirestoreCollections.REPRESENTATIVES)
        .document(repId)
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(Representative::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          } else {
            null
          }
        }
        .catch { error ->
          logFlowError(error, OperationType.GET, path, uid)
          throw error
        }
    )
  }

  suspend fun getRepresentativeById(repId: String): Result<Representative?> {
    val path = "${FirestoreCollections.REPRESENTATIVES}/$repId"
    return try {
      requireUserId()
      require(repId.isNotBlank()) { "ID de representante inválido." }
      val snapshot = db.collection(FirestoreCollections.REPRESENTATIVES).document(repId).get().await()
      val rep =
        if (snapshot.exists()) {
          snapshot.toObject(Representative::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } else {
          null
        }
      Result.success(rep)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, path)
      Result.failure(e)
    }
  }

  suspend fun saveRepresentativeProfile(
    fullName: String,
    bio: String,
    segments: List<String>,
    region: String,
    whatsapp: String,
    available: Boolean,
    published: Boolean,
    avatarUrl: String?,
    website: String?,
    linkedin: String?,
    instagram: String?,
    businessEmail: String?,
    coreNumber: String?,
  ): Result<Unit> {
    var docPath = "${FirestoreCollections.REPRESENTATIVES}/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val cleanName = fullName.trim()
      val cleanBio = bio.trim()
      val cleanSegments = segments.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(10)
      val cleanRegion = region.trim()
      val cleanWhatsapp = whatsapp.trim()

      require(cleanName.length in 2..80) { "Nome deve ter entre 2 e 80 caracteres." }
      require(cleanBio.length <= 800) { "Bio deve ter no máximo 800 caracteres." }
      require(cleanSegments.isNotEmpty()) { "Selecione ao menos 1 segmento de atuação." }
      require(cleanRegion.length in 2..120) { "Informe a região de atendimento (2 a 120 caracteres)." }
      require(cleanWhatsapp.length in 5..30) { "Informe um WhatsApp comercial válido." }

      val docRef = db.collection(FirestoreCollections.REPRESENTATIVES).document(uid)
      docPath = docRef.path
      val existing = docRef.get().await()

      if (!existing.exists()) {
        val payload = mapOf(
          "ownerUid" to uid,
          "fullName" to cleanName,
          "bio" to cleanBio,
          "segments" to cleanSegments,
          "region" to cleanRegion,
          "whatsapp" to cleanWhatsapp,
          "available" to available,
          "published" to published,
          "avatarUrl" to avatarUrl?.trim()?.take(500)?.takeIf { it.isNotEmpty() },
          "website" to website?.trim()?.take(200)?.takeIf { it.isNotEmpty() },
          "linkedin" to linkedin?.trim()?.take(200)?.takeIf { it.isNotEmpty() },
          "instagram" to instagram?.trim()?.take(200)?.takeIf { it.isNotEmpty() },
          "businessEmail" to businessEmail?.trim()?.take(120)?.takeIf { it.isNotEmpty() },
          "coreNumber" to coreNumber?.trim()?.take(40)?.takeIf { it.isNotEmpty() },
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }
        docRef.set(payload).await()
      } else {
        val updatePayload = mapOf(
          "fullName" to cleanName,
          "bio" to cleanBio,
          "segments" to cleanSegments,
          "region" to cleanRegion,
          "whatsapp" to cleanWhatsapp,
          "available" to available,
          "published" to published,
          "avatarUrl" to (avatarUrl?.trim()?.take(500) ?: ""),
          "website" to (website?.trim()?.take(200) ?: ""),
          "linkedin" to (linkedin?.trim()?.take(200) ?: ""),
          "instagram" to (instagram?.trim()?.take(200) ?: ""),
          "businessEmail" to (businessEmail?.trim()?.take(120) ?: ""),
          "coreNumber" to (coreNumber?.trim()?.take(40) ?: ""),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.update(updatePayload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleAvailability(available: Boolean): Result<Unit> {
    var docPath = "${FirestoreCollections.REPRESENTATIVES}/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val docRef = db.collection(FirestoreCollections.REPRESENTATIVES).document(uid)
      docPath = docRef.path
      docRef.update(
        mapOf(
          "available" to available,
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

  suspend fun deleteMyRepresentativeProfile(): Result<Unit> {
    var docPath = "${FirestoreCollections.REPRESENTATIVES}/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val docRef = db.collection(FirestoreCollections.REPRESENTATIVES).document(uid)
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
