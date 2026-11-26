package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOut
import com.example.data.model.UserRoleMode
import com.example.data.remote.UiState
import com.example.data.repository.ConnectRepRepository
import com.example.ui.components.ConnectRepHeader
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CompanyRequestsScreen
import com.example.ui.screens.DiscoveryScreen
import com.example.ui.screens.RepresentativeDashboardScreen
import com.example.ui.screens.RepresentativePublicProfileScreen
import com.example.ui.theme.ConnectRepTheme
import com.example.ui.viewmodel.CompanyTab
import com.example.ui.viewmodel.ConnectRepViewModel
import com.example.ui.viewmodel.RepresentativeTab
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      ConnectRepTheme {
        ConnectRepAppRoot()
      }
    }
  }
}

@Composable
fun ConnectRepAppRoot() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth ->
      currentUser = auth.currentUser
    }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  LaunchedEffect(Unit) {
    if (Firebase.auth.currentUser == null) {
      attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = { currentUser = Firebase.auth.currentUser },
        onUnauthenticated = {},
        scope = scope,
      )
    }
  }

  val user = currentUser
  if (user == null) {
    AuthScreen(
      onAuthSuccess = { currentUser = Firebase.auth.currentUser },
    )
  } else {
    val uid = user.uid
    val displayName = user.displayName.orEmpty()
    val email = user.email.orEmpty()
    key(uid) {
      AuthenticatedConnectRepShell(
        currentUserId = uid,
        userDisplayName = displayName,
        userEmail = email,
        onSignOut = {
          signOut(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = { currentUser = null },
          )
        },
      )
    }
  }
}

@Composable
private fun AuthenticatedConnectRepShell(
  currentUserId: String,
  userDisplayName: String,
  userEmail: String,
  onSignOut: () -> Unit,
) {
  val viewModel: ConnectRepViewModel = viewModel(
    key = currentUserId,
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) {
          "APPLICATION_KEY missing from CreationExtras"
        }
        val databaseId = app.getString(R.string.firestore_database_id)
        val db = FirebaseFirestore.getInstance(databaseId)
        ConnectRepViewModel(
          repository = ConnectRepRepository(db),
          currentUserId = currentUserId,
          currentUserDisplayName = userDisplayName,
          currentUserEmail = userEmail,
        )
      }
    },
  )

  val roleMode by viewModel.roleMode.collectAsStateWithLifecycle()
  val companyTab by viewModel.companyTab.collectAsStateWithLifecycle()
  val repTab by viewModel.repTab.collectAsStateWithLifecycle()
  val selectedRepId by viewModel.selectedRepId.collectAsStateWithLifecycle()

  val filteredRepsState by viewModel.filteredRepresentativesState.collectAsStateWithLifecycle()
  val allRepsState by viewModel.representativesState.collectAsStateWithLifecycle()
  val myProfileState by viewModel.myProfileState.collectAsStateWithLifecycle()
  val myBrandsState by viewModel.myBrandsState.collectAsStateWithLifecycle()
  val myDocumentsState by viewModel.myDocumentsState.collectAsStateWithLifecycle()
  val selectedBrandsState by viewModel.selectedRepBrandsState.collectAsStateWithLifecycle()
  val selectedDocsState by viewModel.selectedRepDocumentsState.collectAsStateWithLifecycle()
  val incomingVisitsState by viewModel.incomingVisitsState.collectAsStateWithLifecycle()
  val outgoingVisitsState by viewModel.outgoingVisitsState.collectAsStateWithLifecycle()
  val pendingIncomingCount by viewModel.pendingIncomingCount.collectAsStateWithLifecycle()

  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val selectedSegment by viewModel.selectedSegment.collectAsStateWithLifecycle()
  val onlyAvailable by viewModel.onlyAvailable.collectAsStateWithLifecycle()
  val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { msg ->
      snackbarHostState.showSnackbar(msg)
    }
  }

  val selectedRepresentative = remember(allRepsState, selectedRepId) {
    if (selectedRepId == null) null
    else (allRepsState as? UiState.Success)?.data?.firstOrNull {
      it.id == selectedRepId || it.ownerUid == selectedRepId
    }
  }

  val outgoingCount = (outgoingVisitsState as? UiState.Success)?.data?.size ?: 0

  Scaffold(
    topBar = {
      ConnectRepHeader(
        roleMode = roleMode,
        pendingIncomingCount = pendingIncomingCount,
        userName = userDisplayName,
        userEmail = userEmail,
        onSwitchRole = { viewModel.switchRoleMode(it) },
        onSignOut = onSignOut,
      )
    },
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      Crossfade(targetState = roleMode, label = "roleModeCrossfade") { mode ->
        when (mode) {
          UserRoleMode.COMPANY -> {
            if (selectedRepresentative != null) {
              RepresentativePublicProfileScreen(
                representative = selectedRepresentative,
                brandsState = selectedBrandsState,
                documentsState = selectedDocsState,
                defaultRequesterName = userDisplayName,
                defaultRequesterEmail = userEmail,
                isSubmitting = isSubmitting,
                onBack = { viewModel.closeRepresentativeDetail() },
                onSubmitVisitRequest = {
                    companyName,
                    taxId,
                    reqName,
                    reqRole,
                    reqEmail,
                    reqPhone,
                    type,
                    date,
                    time,
                    loc,
                    obj,
                    onSuccess,
                  ->
                  viewModel.submitVisitRequest(
                    representative = selectedRepresentative,
                    companyName = companyName,
                    companyTaxId = taxId,
                    requesterName = reqName,
                    requesterRole = reqRole,
                    requesterEmail = reqEmail,
                    requesterPhone = reqPhone,
                    visitType = type,
                    preferredDate = date,
                    preferredTime = time,
                    meetingLocation = loc,
                    objective = obj,
                    onSuccess = onSuccess,
                  )
                },
              )
            } else {
              when (companyTab) {
                CompanyTab.Discovery -> {
                  DiscoveryScreen(
                    representativesState = filteredRepsState,
                    searchQuery = searchQuery,
                    selectedSegment = selectedSegment,
                    onlyAvailable = onlyAvailable,
                    outgoingRequestsCount = outgoingCount,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onToggleSegment = viewModel::toggleSegmentFilter,
                    onToggleOnlyAvailable = viewModel::toggleOnlyAvailable,
                    onOpenRepresentative = viewModel::openRepresentativeDetail,
                    onOpenMyRequests = { viewModel.selectCompanyTab(CompanyTab.MyRequests) },
                    onSwitchToCreateRepProfile = {
                      viewModel.switchRoleMode(UserRoleMode.REPRESENTATIVE)
                      viewModel.selectRepTab(RepresentativeTab.Profile)
                    },
                  )
                }

                CompanyTab.MyRequests -> {
                  CompanyRequestsScreen(
                    outgoingVisitsState = outgoingVisitsState,
                    onBack = { viewModel.selectCompanyTab(CompanyTab.Discovery) },
                    onCancelPendingRequest = viewModel::cancelPendingVisitRequest,
                  )
                }
              }
            }
          }

          UserRoleMode.REPRESENTATIVE -> {
            RepresentativeDashboardScreen(
              activeTab = repTab,
              myProfileState = myProfileState,
              myBrandsState = myBrandsState,
              myDocumentsState = myDocumentsState,
              incomingVisitsState = incomingVisitsState,
              isSubmitting = isSubmitting,
              defaultUserName = userDisplayName,
              defaultUserEmail = userEmail,
              onSelectTab = viewModel::selectRepTab,
              onToggleAvailability = viewModel::toggleAvailability,
              onSaveProfile = {
                  fullName,
                  bio,
                  segments,
                  region,
                  whatsapp,
                  available,
                  published,
                  avatarUrl,
                  website,
                  linkedin,
                  instagram,
                  businessEmail,
                  coreNumber,
                ->
                viewModel.saveRepresentativeProfile(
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
              },
              onAddBrand = viewModel::addBrand,
              onDeleteBrand = viewModel::deleteBrand,
              onAddDocument = viewModel::addDocument,
              onDeleteDocument = viewModel::deleteDocument,
              onUpdateVisitStatus = viewModel::updateVisitStatus,
            )
          }
        }
      }
    }
  }
}
