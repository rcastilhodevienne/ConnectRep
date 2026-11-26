package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.DocumentCategory
import com.example.data.model.Representative
import com.example.data.model.RepresentativeDocument
import com.example.data.model.RepresentedBrand
import com.example.data.model.VisitRequest
import com.example.data.model.VisitStatus
import com.example.data.model.VisitType
import com.example.data.remote.UiState
import com.example.ui.components.ExternalIntentHelper
import com.example.ui.components.VisitStatusBadge
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.ConversionEmerald
import com.example.ui.theme.ConversionEmeraldContainer
import com.example.ui.theme.ConversionEmeraldOnContainer
import com.example.ui.theme.StatusCompletedBg
import com.example.ui.theme.StatusCompletedText
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingText
import com.example.ui.viewmodel.RepresentativeTab

@Composable
fun RepresentativeDashboardScreen(
  activeTab: RepresentativeTab,
  myProfileState: UiState<Representative?>,
  myBrandsState: UiState<List<RepresentedBrand>>,
  myDocumentsState: UiState<List<RepresentativeDocument>>,
  incomingVisitsState: UiState<List<VisitRequest>>,
  isSubmitting: Boolean,
  defaultUserName: String,
  defaultUserEmail: String,
  onSelectTab: (RepresentativeTab) -> Unit,
  onToggleAvailability: (Boolean) -> Unit,
  onSaveProfile: (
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
  ) -> Unit,
  onAddBrand: (brandName: String, segment: String?, logoUrl: String?, onSuccess: () -> Unit) -> Unit,
  onDeleteBrand: (String) -> Unit,
  onAddDocument: (docName: String, docType: DocumentCategory, docUrl: String, onSuccess: () -> Unit) -> Unit,
  onDeleteDocument: (String) -> Unit,
  onUpdateVisitStatus: (requestId: String, status: VisitStatus, note: String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    val tabIndex = when (activeTab) {
      RepresentativeTab.Requests -> 0
      RepresentativeTab.Profile -> 1
      RepresentativeTab.Catalog -> 2
    }

    TabRow(
      selectedTabIndex = tabIndex,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = BrandBlue,
    ) {
      Tab(
        selected = activeTab == RepresentativeTab.Requests,
        onClick = { onSelectTab(RepresentativeTab.Requests) },
        text = { Text("Solicitações") },
        icon = { Icon(Icons.Filled.Inbox, contentDescription = null, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.testTag("rep_tab_requests"),
      )
      Tab(
        selected = activeTab == RepresentativeTab.Profile,
        onClick = { onSelectTab(RepresentativeTab.Profile) },
        text = { Text("Meu Perfil") },
        icon = { Icon(Icons.Filled.Badge, contentDescription = null, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.testTag("rep_tab_profile"),
      )
      Tab(
        selected = activeTab == RepresentativeTab.Catalog,
        onClick = { onSelectTab(RepresentativeTab.Catalog) },
        text = { Text("Marcas & Docs") },
        icon = { Icon(Icons.Filled.FolderCopy, contentDescription = null, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.testTag("rep_tab_catalog"),
      )
    }

    Box(
      modifier = Modifier
        .widthIn(max = 760.dp)
        .fillMaxSize(),
    ) {
      when (activeTab) {
        RepresentativeTab.Requests -> {
          RepresentativeRequestsContent(
            myProfileState = myProfileState,
            incomingVisitsState = incomingVisitsState,
            isSubmitting = isSubmitting,
            onToggleAvailability = onToggleAvailability,
            onGoToProfile = { onSelectTab(RepresentativeTab.Profile) },
            onUpdateVisitStatus = onUpdateVisitStatus,
          )
        }

        RepresentativeTab.Profile -> {
          val existing = (myProfileState as? UiState.Success)?.data
          RepresentativeProfileEditor(
            existingProfile = existing,
            isLoading = myProfileState is UiState.Loading,
            isSubmitting = isSubmitting,
            defaultName = defaultUserName,
            defaultEmail = defaultUserEmail,
            onSave = onSaveProfile,
          )
        }

        RepresentativeTab.Catalog -> {
          val hasProfile = (myProfileState as? UiState.Success)?.data != null
          RepresentativeCatalogTab(
            hasProfile = hasProfile,
            brandsState = myBrandsState,
            documentsState = myDocumentsState,
            isSubmitting = isSubmitting,
            onGoToProfile = { onSelectTab(RepresentativeTab.Profile) },
            onAddBrand = onAddBrand,
            onDeleteBrand = onDeleteBrand,
            onAddDocument = onAddDocument,
            onDeleteDocument = onDeleteDocument,
          )
        }
      }
    }
  }
}

@Composable
private fun RepresentativeRequestsContent(
  myProfileState: UiState<Representative?>,
  incomingVisitsState: UiState<List<VisitRequest>>,
  isSubmitting: Boolean,
  onToggleAvailability: (Boolean) -> Unit,
  onGoToProfile: () -> Unit,
  onUpdateVisitStatus: (requestId: String, status: VisitStatus, note: String?) -> Unit,
) {
  var statusFilter by remember { mutableStateOf<VisitStatus?>(null) }
  var pendingDecision by remember { mutableStateOf<Pair<VisitRequest, VisitStatus>?>(null) }
  var decisionNote by remember { mutableStateOf("") }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .navigationBarsPadding(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Profile Availability Card or Setup Prompt
    item {
      when (myProfileState) {
        is UiState.Loading -> {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
              CircularProgressIndicator(modifier = Modifier.size(24.dp), color = BrandBlue)
            }
          }
        }
        is UiState.Error -> {
          Text(myProfileState.message, color = MaterialTheme.colorScheme.error)
        }
        is UiState.Success -> {
          val profile = myProfileState.data
          if (profile == null) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, BrandBlue.copy(alpha = 0.4f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(18.dp)) {
                Text(
                  text = "Complete seu Onboarding de Representante",
                  style = MaterialTheme.typography.titleMedium,
                  color = BrandBlue,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "Publique seu perfil executivo, segmentos de atuação e região para aparecer na busca das empresas e receber solicitações de visita.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                  onClick = onGoToProfile,
                  shape = RoundedCornerShape(10.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("onboarding_cta_button"),
                ) {
                  Text("Configurar Meu Perfil")
                }
              }
            }
          } else {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = if (profile.available) "Disponível para novas parcerias" else "Agenda temporariamente pausada",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = "Região: ${profile.region}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Switch(
                  checked = profile.available,
                  onCheckedChange = onToggleAvailability,
                  colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = ConversionEmerald,
                  ),
                  modifier = Modifier.testTag("availability_switch"),
                )
              }
            }
          }
        }
      }
    }

    // KPI Summary Strip + Filter Chips
    when (incomingVisitsState) {
      is UiState.Loading -> {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 36.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(color = BrandBlue)
          }
        }
      }

      is UiState.Error -> {
        item {
          Text(incomingVisitsState.message, color = MaterialTheme.colorScheme.error)
        }
      }

      is UiState.Success -> {
        val allRequests = incomingVisitsState.data
        val pendingCount = allRequests.count { it.statusEnum == VisitStatus.PENDING }
        val acceptedCount = allRequests.count { it.statusEnum == VisitStatus.ACCEPTED }
        val completedCount = allRequests.count { it.statusEnum == VisitStatus.COMPLETED }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            KpiMiniCard("Pendentes", pendingCount, StatusPendingBg, StatusPendingText, Modifier.weight(1f))
            KpiMiniCard("Confirmadas", acceptedCount, ConversionEmeraldContainer, ConversionEmeraldOnContainer, Modifier.weight(1f))
            KpiMiniCard("Concluídas", completedCount, StatusCompletedBg, StatusCompletedText, Modifier.weight(1f))
          }
        }

        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
              FilterChip(
                selected = statusFilter == null,
                onClick = { statusFilter = null },
                label = { Text("Todas (${allRequests.size})") },
              )
            }
            items(VisitStatus.entries) { st ->
              FilterChip(
                selected = statusFilter == st,
                onClick = { statusFilter = if (statusFilter == st) null else st },
                label = { Text(st.label) },
              )
            }
          }
        }

        val visibleRequests =
          if (statusFilter == null) allRequests else allRequests.filter { it.statusEnum == statusFilter }

        if (visibleRequests.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(
                  imageVector = Icons.Filled.Inbox,
                  contentDescription = null,
                  tint = BrandBlue,
                  modifier = Modifier.size(36.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text = "Nenhuma solicitação de visita",
                  style = MaterialTheme.typography.titleMedium,
                  textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Quando empresas solicitarem reuniões presenciais ou online pelo ConnectRep, elas aparecerão aqui em tempo real.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        } else {
          items(visibleRequests, key = { it.id }) { req ->
            IncomingVisitCard(
              request = req,
              isSubmitting = isSubmitting,
              onAccept = {
                decisionNote = ""
                pendingDecision = req to VisitStatus.ACCEPTED
              },
              onDecline = {
                decisionNote = ""
                pendingDecision = req to VisitStatus.DECLINED
              },
              onComplete = {
                onUpdateVisitStatus(req.id, VisitStatus.COMPLETED, null)
              },
            )
          }
        }
      }
    }
  }

  pendingDecision?.let { (request, targetStatus) ->
    AlertDialog(
      onDismissRequest = { pendingDecision = null },
      title = {
        Text(
          if (targetStatus == VisitStatus.ACCEPTED) "Confirmar Visita" else "Recusar Solicitação",
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "${request.companyName} • ${request.preferredDate} às ${request.preferredTime}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedTextField(
            value = decisionNote,
            onValueChange = { decisionNote = it },
            label = { Text("Mensagem opcional para a empresa") },
            placeholder = {
              Text(
                if (targetStatus == VisitStatus.ACCEPTED) "Ex: Confirmado! Enviarei a confirmação do endereço."
                else "Ex: Agenda indisponível nesta data.",
              )
            },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onUpdateVisitStatus(request.id, targetStatus, decisionNote.ifBlank { null })
            pendingDecision = null
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = if (targetStatus == VisitStatus.ACCEPTED) ConversionEmerald else MaterialTheme.colorScheme.error,
          ),
        ) {
          Text(if (targetStatus == VisitStatus.ACCEPTED) "Confirmar" else "Recusar")
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDecision = null }) { Text("Cancelar") }
      },
    )
  }
}

@Composable
private fun KpiMiniCard(
  label: String,
  count: Int,
  bgColor: Color,
  textColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = bgColor,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.titleLarge,
        color = textColor,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = textColor,
      )
    }
  }
}

@Composable
private fun IncomingVisitCard(
  request: VisitRequest,
  isSubmitting: Boolean,
  onAccept: () -> Unit,
  onDecline: () -> Unit,
  onComplete: () -> Unit,
) {
  val context = LocalContext.current

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = request.companyName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "${request.requesterName} (${request.requesterRole}) • ${request.companyTaxId}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        VisitStatusBadge(status = request.statusEnum)
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "${request.preferredDate} • ${request.preferredTime}",
            style = MaterialTheme.typography.bodySmall,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = if (request.visitTypeEnum == VisitType.ONLINE) Icons.Filled.Videocam else Icons.Filled.LocationOn,
            contentDescription = null,
            tint = BrandBlue,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = request.visitTypeEnum.label,
            style = MaterialTheme.typography.bodySmall,
            color = BrandBlue,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = request.meetingLocation,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = request.objective,
        style = MaterialTheme.typography.bodyMedium,
      )

      Spacer(modifier = Modifier.height(10.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = { ExternalIntentHelper.openWhatsApp(context, request.requesterPhone) },
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        ) {
          Text("WhatsApp", style = MaterialTheme.typography.labelMedium)
        }
        OutlinedButton(
          onClick = { ExternalIntentHelper.openEmail(context, request.requesterEmail) },
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        ) {
          Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("E-mail", style = MaterialTheme.typography.labelMedium)
        }
      }

      when (request.statusEnum) {
        VisitStatus.PENDING -> {
          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = onDecline,
              enabled = !isSubmitting,
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("decline_visit_${request.id}"),
            ) {
              Icon(Icons.Filled.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Recusar", color = MaterialTheme.colorScheme.error)
            }
            Button(
              onClick = onAccept,
              enabled = !isSubmitting,
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = ConversionEmerald),
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("accept_visit_${request.id}"),
            ) {
              Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Confirmar")
            }
          }
        }

        VisitStatus.ACCEPTED -> {
          Spacer(modifier = Modifier.height(12.dp))
          Button(
            onClick = onComplete,
            enabled = !isSubmitting,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .testTag("complete_visit_${request.id}"),
          ) {
            Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Marcar como Concluída")
          }
        }

        else -> {}
      }
    }
  }
}
