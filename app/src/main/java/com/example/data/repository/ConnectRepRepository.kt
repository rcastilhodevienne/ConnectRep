package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.DocumentCategory
import com.example.data.model.Representative
import com.example.data.model.RepresentativeDocument
import com.example.data.model.RepresentedBrand
import com.example.data.model.VisitRequest
import com.example.data.model.VisitStatus
import com.example.data.model.VisitType
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow

/**
 * Facade repository composing the four domain-specific Firestore repositories:
 * [RepresentativeRepository], [RepresentedBrandRepository],
 * [RepresentativeDocumentRepository], and [VisitRequestRepository].
 */
class ConnectRepRepository(
  private val representativeRepository: RepresentativeRepository,
  private val brandRepository: RepresentedBrandRepository,
  private val documentRepository: RepresentativeDocumentRepository,
  private val visitRequestRepository: VisitRequestRepository,
) {
  constructor(
    db: FirebaseFirestore,
    auth: FirebaseAuth = Firebase.auth,
  ) : this(
    representativeRepository = RepresentativeRepository(db, auth),
    brandRepository = RepresentedBrandRepository(db, auth),
    documentRepository = RepresentativeDocumentRepository(db, auth),
    visitRequestRepository = VisitRequestRepository(db, auth),
  )

  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  fun observePublishedRepresentatives(): Flow<List<Representative>> =
    representativeRepository.observePublishedRepresentatives()

  fun observeMyRepresentativeProfile(uid: String): Flow<Representative?> =
    representativeRepository.observeRepresentativeById(uid)

  fun observeBrandsForRepresentative(repId: String): Flow<List<RepresentedBrand>> =
    brandRepository.observeBrandsForRepresentative(repId)

  fun observeDocumentsForRepresentative(repId: String): Flow<List<RepresentativeDocument>> =
    documentRepository.observeDocumentsForRepresentative(repId)

  fun observeIncomingVisitRequests(repOwnerUid: String): Flow<List<VisitRequest>> =
    visitRequestRepository.observeIncomingVisitRequests(repOwnerUid)

  fun observeOutgoingVisitRequests(requesterUid: String): Flow<List<VisitRequest>> =
    visitRequestRepository.observeOutgoingVisitRequests(requesterUid)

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
  ): Result<Unit> =
    representativeRepository.saveRepresentativeProfile(
      fullName = fullName,
      bio = bio,
      segments = segments,
      region = region,
      whatsapp = whatsapp,
      available = available,
      published = published,
      avatarUrl = avatarUrl,
      website = website,
      linkedin = linkedin,
      instagram = instagram,
      businessEmail = businessEmail,
      coreNumber = coreNumber,
    )

  suspend fun toggleAvailability(available: Boolean): Result<Unit> =
    representativeRepository.toggleAvailability(available)

  suspend fun addBrand(
    brandName: String,
    segment: String?,
    logoUrl: String?,
  ): Result<Unit> =
    brandRepository.addBrand(brandName, segment, logoUrl)

  suspend fun updateBrand(
    brandId: String,
    brandName: String,
    segment: String?,
    logoUrl: String?,
    published: Boolean = true,
  ): Result<Unit> =
    brandRepository.updateBrand(brandId, brandName, segment, logoUrl, published)

  suspend fun deleteBrand(brandId: String): Result<Unit> =
    brandRepository.deleteBrand(brandId)

  suspend fun addDocument(
    docName: String,
    docType: DocumentCategory,
    docUrl: String,
  ): Result<Unit> =
    documentRepository.addDocument(docName, docType, docUrl)

  suspend fun updateDocument(
    docId: String,
    docName: String,
    docType: DocumentCategory,
    docUrl: String,
    published: Boolean = true,
  ): Result<Unit> =
    documentRepository.updateDocument(docId, docName, docType, docUrl, published)

  suspend fun deleteDocument(docId: String): Result<Unit> =
    documentRepository.deleteDocument(docId)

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
  ): Result<Unit> =
    visitRequestRepository.submitVisitRequest(
      representative = representative,
      companyName = companyName,
      companyTaxId = companyTaxId,
      requesterName = requesterName,
      requesterRole = requesterRole,
      requesterEmail = requesterEmail,
      requesterPhone = requesterPhone,
      visitType = visitType,
      preferredDate = preferredDate,
      preferredTime = preferredTime,
      meetingLocation = meetingLocation,
      objective = objective,
    )

  suspend fun updateVisitRequestStatus(
    requestId: String,
    newStatus: VisitStatus,
    responseNote: String? = null,
  ): Result<Unit> =
    visitRequestRepository.updateVisitRequestStatus(requestId, newStatus, responseNote)

  suspend fun cancelPendingVisitRequest(requestId: String): Result<Unit> =
    visitRequestRepository.cancelPendingVisitRequest(requestId)
}
