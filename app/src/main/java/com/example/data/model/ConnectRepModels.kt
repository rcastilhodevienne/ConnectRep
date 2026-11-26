package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object FirestoreCollections {
  const val REPRESENTATIVES = "representatives"
  const val BRANDS = "brands"
  const val DOCUMENTS = "documents"
  const val VISIT_REQUESTS = "visit_requests"
}

enum class UserRoleMode(val label: String) {
  COMPANY("Empresa"),
  REPRESENTATIVE("Representante"),
}

enum class VisitStatus(val value: String, val label: String) {
  PENDING("pending", "Pendente"),
  ACCEPTED("accepted", "Confirmada"),
  DECLINED("declined", "Recusada"),
  COMPLETED("completed", "Concluída");

  companion object {
    fun fromValue(raw: String?): VisitStatus =
      entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: PENDING
  }
}

enum class VisitType(val value: String, val label: String) {
  PRESENCIAL("presencial", "Presencial"),
  ONLINE("online", "Online");

  companion object {
    fun fromValue(raw: String?): VisitType =
      entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: PRESENCIAL
  }
}

enum class DocumentCategory(val value: String) {
  CORE("CORE"),
  CERTIFICACAO("Certificação"),
  APRESENTACAO("Apresentação Comercial"),
  CONTRATO("Contrato Padrão"),
  OUTRO("Outro");

  companion object {
    fun fromValue(raw: String?): DocumentCategory =
      entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: OUTRO
  }
}

object BusinessSegments {
  val defaults = listOf(
    "Saúde",
    "Alimentos",
    "Tecnologia",
    "Moda",
    "Construção",
    "Varejo",
    "Indústria",
    "Agronegócio",
    "Logística",
    "Beleza & Cosméticos",
  )
}

@Keep
@IgnoreExtraProperties
data class Representative(
  @DocumentId val id: String = "",
  val ownerUid: String = "",
  val fullName: String = "",
  val bio: String = "",
  val segments: List<String> = emptyList(),
  val region: String = "",
  val whatsapp: String = "",
  val available: Boolean = true,
  val published: Boolean = true,
  val avatarUrl: String? = null,
  val website: String? = null,
  val linkedin: String? = null,
  val instagram: String? = null,
  val businessEmail: String? = null,
  val coreNumber: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RepresentedBrand(
  @DocumentId val id: String = "",
  val ownerUid: String = "",
  val representativeId: String = "",
  val brandName: String = "",
  val segment: String? = null,
  val logoUrl: String? = null,
  val published: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RepresentativeDocument(
  @DocumentId val id: String = "",
  val ownerUid: String = "",
  val representativeId: String = "",
  val docName: String = "",
  val docType: String = DocumentCategory.CORE.value,
  val docUrl: String = "",
  val published: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VisitRequest(
  @DocumentId val id: String = "",
  val representativeId: String = "",
  val representativeOwnerUid: String = "",
  val representativeName: String = "",
  val requesterUid: String = "",
  val companyName: String = "",
  val companyTaxId: String = "",
  val requesterName: String = "",
  val requesterRole: String = "",
  val requesterEmail: String = "",
  val requesterPhone: String = "",
  val visitType: String = VisitType.PRESENCIAL.value,
  val preferredDate: String = "",
  val preferredTime: String = "",
  val meetingLocation: String = "",
  val objective: String = "",
  val status: String = VisitStatus.PENDING.value,
  val responseNote: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val statusEnum: VisitStatus
    get() = VisitStatus.fromValue(status)

  val visitTypeEnum: VisitType
    get() = VisitType.fromValue(visitType)
}
