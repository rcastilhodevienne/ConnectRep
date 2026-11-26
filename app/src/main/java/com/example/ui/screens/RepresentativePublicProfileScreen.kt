package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.Representative
import com.example.data.model.RepresentativeDocument
import com.example.data.model.RepresentedBrand
import com.example.data.model.VisitType
import com.example.data.remote.UiState
import com.example.ui.components.AvailabilityBadge
import com.example.ui.components.ExternalIntentHelper
import com.example.ui.components.RepresentativeAvatar
import com.example.ui.components.VisitRequestModal
import com.example.ui.components.initialsOf
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueContainer
import com.example.ui.theme.BrandBlueOnContainer
import com.example.ui.theme.ConversionEmerald
import com.example.ui.theme.ConversionEmeraldContainer
import com.example.ui.theme.ConversionEmeraldOnContainer

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun RepresentativePublicProfileScreen(
  representative: Representative,
  brandsState: UiState<List<RepresentedBrand>>,
  documentsState: UiState<List<RepresentativeDocument>>,
  defaultRequesterName: String,
  defaultRequesterEmail: String,
  isSubmitting: Boolean,
  onBack: () -> Unit,
  onSubmitVisitRequest: (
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
  ) -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val context = LocalContext.current
  var showContactSheet by remember { mutableStateOf(false) }
  var showVisitModal by remember { mutableStateOf(false) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = { showContactSheet = true },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BrandBlue),
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .testTag("contact_rep_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Chat,
              contentDescription = null,
              tint = BrandBlue,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Entrar em Contato", color = BrandBlue, maxLines = 1)
          }

          Button(
            onClick = { showVisitModal = true },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = ConversionEmerald,
              contentColor = Color.White,
            ),
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .testTag("request_visit_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.CalendarMonth,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Solicitar Visita", maxLines = 1)
          }
        }
      }
    },
    modifier = modifier,
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = 760.dp)
          .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onBack,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("rep_profile_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar para lista",
              )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Perfil do Representante",
              style = MaterialTheme.typography.titleLarge,
            )
          }
        }

        // Hero Header Card
        item {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(18.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                RepresentativeAvatar(
                  name = representative.fullName,
                  avatarUrl = representative.avatarUrl,
                  size = 68.dp,
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = representative.fullName,
                      style = MaterialTheme.typography.headlineSmall,
                      modifier = Modifier.weight(1f, fill = false),
                    )
                    if (!representative.coreNumber.isNullOrBlank()) {
                      Spacer(modifier = Modifier.width(6.dp))
                      Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = "CORE ativo",
                        tint = BrandBlue,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Filled.LocationOn,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = representative.region,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Spacer(modifier = Modifier.height(8.dp))
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AvailabilityBadge(available = representative.available)
                    if (!representative.coreNumber.isNullOrBlank()) {
                      Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = BrandBlueContainer,
                      ) {
                        Text(
                          text = "CORE ${representative.coreNumber}",
                          style = MaterialTheme.typography.labelSmall,
                          color = BrandBlueOnContainer,
                          fontWeight = FontWeight.SemiBold,
                          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                      }
                    }
                  }
                }
              }

              if (representative.bio.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                  text = "Apresentação Executiva",
                  style = MaterialTheme.typography.labelMedium,
                  color = BrandBlue,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = representative.bio,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }

              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = "Ramos de Atuação",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(6.dp))
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                representative.segments.forEach { seg ->
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                  ) {
                    Text(
                      text = seg,
                      style = MaterialTheme.typography.labelMedium,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                  }
                }
              }
            }
          }
        }

        // Represented Brands Gallery
        item {
          SectionCard(
            title = "Marcas Representadas",
            subtitle = "Empresas e indústrias atualmente no portfólio",
          ) {
            when (brandsState) {
              is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp), color = BrandBlue)
              is UiState.Error -> Text(brandsState.message, color = MaterialTheme.colorScheme.error)
              is UiState.Success -> {
                if (brandsState.data.isEmpty()) {
                  Text(
                    text = "Nenhuma marca adicionada ao catálogo público ainda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                } else {
                  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    brandsState.data.forEach { brand ->
                      BrandGalleryItem(brand = brand)
                    }
                  }
                }
              }
            }
          }
        }

        // Social Media & Direct Links
        item {
          val hasAnyLink = !representative.website.isNullOrBlank() ||
            !representative.linkedin.isNullOrBlank() ||
            !representative.instagram.isNullOrBlank() ||
            !representative.businessEmail.isNullOrBlank() ||
            representative.whatsapp.isNotBlank()

          if (hasAnyLink) {
            SectionCard(
              title = "Mídias Sociais e Links Diretos",
              subtitle = "Canais oficiais para conexão imediata",
            ) {
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                if (representative.whatsapp.isNotBlank()) {
                  DirectLinkChip(
                    label = "WhatsApp",
                    icon = Icons.AutoMirrored.Filled.Chat,
                    onClick = {
                      ExternalIntentHelper.openWhatsApp(
                        context,
                        representative.whatsapp,
                        "Olá ${representative.fullName}, encontrei seu perfil no ConnectRep!",
                      )
                    },
                  )
                }
                if (!representative.businessEmail.isNullOrBlank()) {
                  DirectLinkChip(
                    label = "E-mail",
                    icon = Icons.Filled.Email,
                    onClick = {
                      ExternalIntentHelper.openEmail(context, representative.businessEmail)
                    },
                  )
                }
                if (!representative.linkedin.isNullOrBlank()) {
                  DirectLinkChip(
                    label = "LinkedIn",
                    icon = Icons.Filled.Share,
                    onClick = { ExternalIntentHelper.openWebLink(context, representative.linkedin) },
                  )
                }
                if (!representative.instagram.isNullOrBlank()) {
                  DirectLinkChip(
                    label = "Instagram",
                    icon = Icons.Filled.Public,
                    onClick = {
                      val handle = representative.instagram.trim()
                      val url = if (handle.startsWith("http")) handle else "https://instagram.com/${handle.removePrefix("@")}"
                      ExternalIntentHelper.openWebLink(context, url)
                    },
                  )
                }
                if (!representative.website.isNullOrBlank()) {
                  DirectLinkChip(
                    label = "Website",
                    icon = Icons.Filled.Language,
                    onClick = { ExternalIntentHelper.openWebLink(context, representative.website) },
                  )
                }
              }
            }
          }
        }

        // Documents & Portfolio
        item {
          SectionCard(
            title = "Central de Documentos & Portfólio",
            subtitle = "Certificações, CORE e apresentações comerciais",
          ) {
            when (documentsState) {
              is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp), color = BrandBlue)
              is UiState.Error -> Text(documentsState.message, color = MaterialTheme.colorScheme.error)
              is UiState.Success -> {
                if (documentsState.data.isEmpty()) {
                  Text(
                    text = "Nenhum documento compartilhado até o momento.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                } else {
                  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    documentsState.data.forEach { doc ->
                      DocumentListRow(
                        document = doc,
                        onOpen = { ExternalIntentHelper.openWebLink(context, doc.docUrl) },
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showContactSheet) {
    ModalBottomSheet(
      onDismissRequest = { showContactSheet = false },
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Entrar em Contato",
          style = MaterialTheme.typography.titleLarge,
        )
        Text(
          text = "Escolha o canal direto para falar com ${representative.fullName}:",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
          onClick = {
            showContactSheet = false
            ExternalIntentHelper.openWhatsApp(
              context,
              representative.whatsapp,
              "Olá ${representative.fullName}, gostaria de conversar sobre representação comercial via ConnectRep.",
            )
          },
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = ConversionEmerald),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        ) {
          Icon(imageVector = Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Conversar via WhatsApp (${representative.whatsapp})")
        }
        if (!representative.businessEmail.isNullOrBlank()) {
          OutlinedButton(
            onClick = {
              showContactSheet = false
              ExternalIntentHelper.openEmail(context, representative.businessEmail)
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp),
          ) {
            Icon(imageVector = Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Enviar E-mail (${representative.businessEmail})")
          }
        }
      }
    }
  }

  if (showVisitModal) {
    VisitRequestModal(
      representative = representative,
      defaultRequesterName = defaultRequesterName,
      defaultRequesterEmail = defaultRequesterEmail,
      isSubmitting = isSubmitting,
      onDismiss = { showVisitModal = false },
      onSubmit = { companyName, taxId, reqName, reqRole, reqEmail, reqPhone, type, date, time, loc, obj ->
        onSubmitVisitRequest(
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
        ) {
          showVisitModal = false
        }
      },
    )
  }
}

@Composable
private fun SectionCard(
  title: String,
  subtitle: String,
  content: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(12.dp))
      content()
    }
  }
}

@Composable
private fun BrandGalleryItem(brand: RepresentedBrand) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.background,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val logo = brand.logoUrl?.trim().orEmpty()
      if (logo.isNotEmpty() && (logo.startsWith("http") || logo.startsWith("content://"))) {
        AsyncImage(
          model = logo,
          contentDescription = "Logo ${brand.brandName}",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp)),
        )
      } else {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(BrandBlueContainer),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = initialsOf(brand.brandName),
            style = MaterialTheme.typography.labelLarge,
            color = BrandBlueOnContainer,
            fontWeight = FontWeight.Bold,
          )
        }
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column {
        Text(
          text = brand.brandName,
          style = MaterialTheme.typography.titleSmall,
        )
        if (!brand.segment.isNullOrBlank()) {
          Text(
            text = brand.segment,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun DirectLinkChip(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = BrandBlueContainer.copy(alpha = 0.6f),
    border = BorderStroke(1.dp, BrandBlue.copy(alpha = 0.25f)),
    modifier = Modifier
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = BrandBlueOnContainer,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = BrandBlueOnContainer,
      )
    }
  }
}

@Composable
private fun DocumentListRow(
  document: RepresentativeDocument,
  onOpen: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.background,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onOpen),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(ConversionEmeraldContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Description,
          contentDescription = null,
          tint = ConversionEmeraldOnContainer,
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = document.docName,
          style = MaterialTheme.typography.titleSmall,
        )
        Text(
          text = document.docType,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
        contentDescription = "Abrir documento",
        tint = BrandBlue,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}
