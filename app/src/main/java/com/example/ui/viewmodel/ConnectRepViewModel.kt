package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DocumentCategory
import com.example.data.model.Representative
import com.example.data.model.RepresentativeDocument
import com.example.data.model.RepresentedBrand
import com.example.data.model.UserRoleMode
import com.example.data.model.VisitRequest
import com.example.data.model.VisitStatus
import com.example.data.model.VisitType
import com.example.data.remote.UiState
import com.example.data.repository.ConnectRepRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CompanyTab {
  data object Discovery : CompanyTab
  data object MyRequests : CompanyTab
}

sealed interface RepresentativeTab {
  data object Requests : RepresentativeTab
  data object Profile : RepresentativeTab
  data object Catalog : RepresentativeTab
}

@OptIn(ExperimentalCoroutinesApi::class)
class ConnectRepViewModel(
  private val repository: ConnectRepRepository,
  val currentUserId: String,
  val currentUserDisplayName: String,
  val currentUserEmail: String,
) : ViewModel() {

  private val _roleMode = MutableStateFlow(UserRoleMode.COMPANY)
  val roleMode: StateFlow<UserRoleMode> = _roleMode.asStateFlow()

  private val _companyTab = MutableStateFlow<CompanyTab>(CompanyTab.Discovery)
  val companyTab: StateFlow<CompanyTab> = _companyTab.asStateFlow()

  private val _repTab = MutableStateFlow<RepresentativeTab>(RepresentativeTab.Requests)
  val repTab: StateFlow<RepresentativeTab> = _repTab.asStateFlow()

  private val _selectedRepId = MutableStateFlow<String?>(null)
  val selectedRepId: StateFlow<String?> = _selectedRepId.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedSegment = MutableStateFlow<String?>(null)
  val selectedSegment: StateFlow<String?> = _selectedSegment.asStateFlow()

  private val _onlyAvailable = MutableStateFlow(false)
  val onlyAvailable: StateFlow<Boolean> = _onlyAvailable.asStateFlow()

  private val _isSubmitting = MutableStateFlow(false)
  val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

  private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val events = _events.asSharedFlow()

  val representativesState: StateFlow<UiState<List<Representative>>> =
    repository.observePublishedRepresentatives()
      .toUiStateFlow("Falha ao carregar representantes")
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val filteredRepresentativesState: StateFlow<UiState<List<Representative>>> =
    combine(
      representativesState,
      _searchQuery,
      _selectedSegment,
      _onlyAvailable,
    ) { state, query, segment, availableOnly ->
      when (state) {
        is UiState.Loading -> UiState.Loading
        is UiState.Error -> state
        is UiState.Success -> {
          val q = query.trim().lowercase()
          val filtered = state.data.filter { rep ->
            val matchesQuery =
              q.isEmpty() ||
                rep.fullName.lowercase().contains(q) ||
                rep.region.lowercase().contains(q) ||
                rep.bio.lowercase().contains(q) ||
                rep.segments.any { it.lowercase().contains(q) }
            val matchesSegment =
              segment == null || rep.segments.any { it.equals(segment, ignoreCase = true) }
            val matchesAvail = !availableOnly || rep.available
            matchesQuery && matchesSegment && matchesAvail
          }
          UiState.Success(filtered)
        }
      }
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = UiState.Loading,
    )

  val myProfileState: StateFlow<UiState<Representative?>> =
    repository.observeMyRepresentativeProfile(currentUserId)
      .toUiStateFlow("Falha ao carregar seu perfil")
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val myBrandsState: StateFlow<UiState<List<RepresentedBrand>>> =
    repository.observeBrandsForRepresentative(currentUserId)
      .toUiStateFlow("Falha ao carregar marcas")
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val myDocumentsState: StateFlow<UiState<List<RepresentativeDocument>>> =
    repository.observeDocumentsForRepresentative(currentUserId)
      .toUiStateFlow("Falha ao carregar documentos")
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val selectedRepBrandsState: StateFlow<UiState<List<RepresentedBrand>>> =
    _selectedRepId
      .flatMapLatest { repId ->
        if (repId.isNullOrBlank()) {
          flowOf<UiState<List<RepresentedBrand>>>(UiState.Success(emptyList()))
        } else {
          repository.observeBrandsForRepresentative(repId)
            .toUiStateFlow("Falha ao carregar marcas do representante")
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val selectedRepDocumentsState: StateFlow<UiState<List<RepresentativeDocument>>> =
    _selectedRepId
      .flatMapLatest { repId ->
        if (repId.isNullOrBlank()) {
          flowOf<UiState<List<RepresentativeDocument>>>(UiState.Success(emptyList()))
        } else {
          repository.observeDocumentsForRepresentative(repId)
            .toUiStateFlow("Falha ao carregar documentos do representante")
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val incomingVisitsState: StateFlow<UiState<List<VisitRequest>>> =
    repository.observeIncomingVisitRequests(currentUserId)
      .toUiStateFlow("Falha ao carregar solicitações recebidas")
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val outgoingVisitsState: StateFlow<UiState<List<VisitRequest>>> =
    repository.observeOutgoingVisitRequests(currentUserId)
      .toUiStateFlow("Falha ao carregar suas solicitações")
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val pendingIncomingCount: StateFlow<Int> =
    incomingVisitsState
      .map { state ->
        if (state is UiState.Success) {
          state.data.count { it.statusEnum == VisitStatus.PENDING }
        } else {
          0
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = 0,
      )

  fun switchRoleMode(mode: UserRoleMode) {
    _roleMode.value = mode
    _selectedRepId.value = null
  }

  fun selectCompanyTab(tab: CompanyTab) {
    _companyTab.value = tab
    _selectedRepId.value = null
  }

  fun selectRepTab(tab: RepresentativeTab) {
    _repTab.value = tab
  }

  fun openRepresentativeDetail(repId: String) {
    _selectedRepId.value = repId
  }

  fun closeRepresentativeDetail() {
    _selectedRepId.value = null
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun toggleSegmentFilter(segment: String?) {
    _selectedSegment.value = if (_selectedSegment.value == segment) null else segment
  }

  fun toggleOnlyAvailable() {
    _onlyAvailable.value = !_onlyAvailable.value
  }

  fun saveRepresentativeProfile(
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
    onSuccess: () -> Unit = {},
  ) {
    viewModelScope.launch {
      _isSubmitting.value = true
      val result =
        repository.saveRepresentativeProfile(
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
      _isSubmitting.value = false
      result
        .onSuccess {
          _events.tryEmit("Perfil de representante salvo com sucesso!")
          onSuccess()
        }
        .onFailure { error ->
          _events.tryEmit(error.message ?: "Erro ao salvar perfil.")
        }
    }
  }

  fun toggleAvailability(available: Boolean) {
    viewModelScope.launch {
      repository.toggleAvailability(available)
        .onSuccess {
          val msg =
            if (available) "Status: Disponível para novas parcerias"
            else "Status: Agenda temporariamente pausada"
          _events.tryEmit(msg)
        }
        .onFailure { error ->
          _events.tryEmit(error.message ?: "Erro ao atualizar disponibilidade.")
        }
    }
  }

  fun addBrand(brandName: String, segment: String?, logoUrl: String?, onSuccess: () -> Unit = {}) {
    viewModelScope.launch {
      _isSubmitting.value = true
      val result = repository.addBrand(brandName, segment, logoUrl)
      _isSubmitting.value = false
      result
        .onSuccess {
          _events.tryEmit("Marca adicionada ao catálogo.")
          onSuccess()
        }
        .onFailure { error ->
          _events.tryEmit(error.message ?: "Erro ao adicionar marca.")
        }
    }
  }

  fun deleteBrand(brandId: String) {
    viewModelScope.launch {
      repository.deleteBrand(brandId)
        .onSuccess { _events.tryEmit("Marca removida.") }
        .onFailure { error -> _events.tryEmit(error.message ?: "Erro ao remover marca.") }
    }
  }

  fun addDocument(
    docName: String,
    docType: DocumentCategory,
    docUrl: String,
    onSuccess: () -> Unit = {},
  ) {
    viewModelScope.launch {
      _isSubmitting.value = true
      val result = repository.addDocument(docName, docType, docUrl)
      _isSubmitting.value = false
      result
        .onSuccess {
          _events.tryEmit("Documento adicionado à central.")
          onSuccess()
        }
        .onFailure { error ->
          _events.tryEmit(error.message ?: "Erro ao adicionar documento.")
        }
    }
  }

  fun deleteDocument(docId: String) {
    viewModelScope.launch {
      repository.deleteDocument(docId)
        .onSuccess { _events.tryEmit("Documento removido.") }
        .onFailure { error -> _events.tryEmit(error.message ?: "Erro ao remover documento.") }
    }
  }

  fun submitVisitRequest(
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
    onSuccess: () -> Unit,
  ) {
    viewModelScope.launch {
      _isSubmitting.value = true
      val result =
        repository.submitVisitRequest(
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
      _isSubmitting.value = false
      result
        .onSuccess {
          _events.tryEmit("Solicitação de visita enviada com sucesso! O representante foi notificado.")
          onSuccess()
        }
        .onFailure { error ->
          _events.tryEmit(error.message ?: "Não foi possível enviar a solicitação.")
        }
    }
  }

  fun updateVisitStatus(requestId: String, status: VisitStatus, note: String? = null) {
    viewModelScope.launch {
      _isSubmitting.value = true
      val result = repository.updateVisitRequestStatus(requestId, status, note)
      _isSubmitting.value = false
      result
        .onSuccess {
          val msg =
            when (status) {
              VisitStatus.ACCEPTED -> "Visita confirmada com sucesso!"
              VisitStatus.DECLINED -> "Solicitação recusada."
              VisitStatus.COMPLETED -> "Visita marcada como concluída!"
              VisitStatus.PENDING -> "Status atualizado."
            }
          _events.tryEmit(msg)
        }
        .onFailure { error ->
          _events.tryEmit(error.message ?: "Erro ao atualizar solicitação.")
        }
    }
  }

  fun cancelPendingVisitRequest(requestId: String) {
    viewModelScope.launch {
      repository.cancelPendingVisitRequest(requestId)
        .onSuccess { _events.tryEmit("Solicitação cancelada.") }
        .onFailure { error -> _events.tryEmit(error.message ?: "Erro ao cancelar solicitação.") }
    }
  }

  private fun <T> Flow<T>.toUiStateFlow(fallbackMessage: String): Flow<UiState<T>> =
    map<T, UiState<T>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, fallbackMessage, rootError)
        emit(UiState.Error(rootError.message ?: fallbackMessage))
      }

  private companion object {
    const val TAG = "ConnectRepVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
