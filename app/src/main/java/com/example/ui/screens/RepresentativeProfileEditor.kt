package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BusinessSegments
import com.example.data.model.Representative
import com.example.ui.components.RepresentativeAvatar
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueContainer
import com.example.ui.theme.BrandBlueOnContainer
import com.example.ui.theme.ConversionEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RepresentativeProfileEditor(
  existingProfile: Representative?,
  isLoading: Boolean,
  isSubmitting: Boolean,
  defaultName: String,
  defaultEmail: String,
  onSave: (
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
  modifier: Modifier = Modifier,
) {
  if (isLoading) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator(color = BrandBlue)
    }
    return
  }

  var fullName by remember(existingProfile?.id) {
    mutableStateOf(existingProfile?.fullName?.ifBlank { defaultName } ?: defaultName)
  }
  var bio by remember(existingProfile?.id) {
    mutableStateOf(existingProfile?.bio.orEmpty())
  }
  var region by remember(existingProfile?.id) {
    mutableStateOf(existingProfile?.region.orEmpty())
  }
  var whatsapp by remember(existingProfile?.id) {
    mutableStateOf(existingProfile?.whatsapp.orEmpty())
  }
  var businessEmail by remember(existingProfile?.id) {
    mutableStateOf(existingProfile?.businessEmail?.ifBlank { defaultEmail } ?: defaultEmail)
  }
  var coreNumber by remember(existingProfile?.id) {
    mutableStateOf(existingProfile?.coreNumber.orEmpty())
  }
  var avatarUrl by remember(existingProfile?.id) {
    mutableStateOf(existingProfile?.avatarUrl.orEmpty())
  }
  var website by remember(existingProfile?.id) {
    mutableStateOf(existingProfile?.website.orEmpty())
  }
  var linkedin by remember(existingProfile?.id) {
    mutableStateOf(existingProfile?.linkedin.orEmpty())
  }
  var instagram by remember(existingProfile?.id) {
    mutableStateOf(existingProfile?.instagram.orEmpty())
  }
  var available by remember(existingProfile?.id) {
    mutableStateOf(existingProfile?.available ?: true)
  }
  var published by remember(existingProfile?.id) {
    mutableStateOf(existingProfile?.published ?: true)
  }
  var selectedSegments by remember(existingProfile?.id) {
    mutableStateOf(existingProfile?.segments ?: emptyList())
  }
  var customSegment by remember { mutableStateOf("") }
  var validationError by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(existingProfile) {
    if (existingProfile != null) {
      fullName = existingProfile.fullName
      bio = existingProfile.bio
      region = existingProfile.region
      whatsapp = existingProfile.whatsapp
      businessEmail = existingProfile.businessEmail.orEmpty()
      coreNumber = existingProfile.coreNumber.orEmpty()
      avatarUrl = existingProfile.avatarUrl.orEmpty()
      website = existingProfile.website.orEmpty()
      linkedin = existingProfile.linkedin.orEmpty()
      instagram = existingProfile.instagram.orEmpty()
      available = existingProfile.available
      published = existingProfile.published
      selectedSegments = existingProfile.segments
    }
  }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      avatarUrl = uri.toString().take(500)
    }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .imePadding()
      .navigationBarsPadding(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = if (existingProfile == null) "Onboarding de Representante" else "Editar Perfil Comercial",
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = "Apresente sua atuação executiva e conecte-se diretamente com indústrias e marcas.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            RepresentativeAvatar(
              name = fullName.ifBlank { "CR" },
              avatarUrl = avatarUrl,
              size = 64.dp,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              OutlinedButton(
                onClick = {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Escolher Foto (Galeria)")
              }
            }
          }

          OutlinedTextField(
            value = avatarUrl,
            onValueChange = { avatarUrl = it },
            label = { Text("URL da foto de perfil (opcional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )

          OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it; validationError = null },
            label = { Text("Nome completo ou Razão Comercial *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("profile_fullname_input"),
          )

          OutlinedTextField(
            value = bio,
            onValueChange = { bio = it; validationError = null },
            label = { Text("Bio / Apresentação Executiva") },
            placeholder = { Text("Descreva sua experiência, canais atendidos (varejo, atacado, farma) e diferenciais...") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth().testTag("profile_bio_input"),
          )

          OutlinedTextField(
            value = region,
            onValueChange = { region = it; validationError = null },
            label = { Text("Região de atendimento *") },
            placeholder = { Text("Ex: São Paulo - Capital e Interior / Região Sul") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("profile_region_input"),
          )

          OutlinedTextField(
            value = coreNumber,
            onValueChange = { coreNumber = it },
            label = { Text("Registro CORE (opcional)") },
            placeholder = { Text("Ex: CORE-SP 123456") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }

    // Segments Card
    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Ramos de Atuação / Segmentos *",
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text = "Selecione até 10 segmentos em que você atua:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          val allTags = (BusinessSegments.defaults + selectedSegments).distinct()
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            allTags.forEach { tag ->
              val isSelected = selectedSegments.any { it.equals(tag, ignoreCase = true) }
              FilterChip(
                selected = isSelected,
                onClick = {
                  validationError = null
                  selectedSegments =
                    if (isSelected) {
                      selectedSegments.filterNot { it.equals(tag, ignoreCase = true) }
                    } else if (selectedSegments.size < 10) {
                      selectedSegments + tag
                    } else {
                      selectedSegments
                    }
                },
                label = { Text(tag) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = BrandBlueContainer,
                  selectedLabelColor = BrandBlueOnContainer,
                ),
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = customSegment,
              onValueChange = { customSegment = it },
              label = { Text("Outro segmento") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = {
                val clean = customSegment.trim()
                if (clean.isNotEmpty() && selectedSegments.size < 10 &&
                  selectedSegments.none { it.equals(clean, ignoreCase = true) }
                ) {
                  selectedSegments = selectedSegments + clean
                  customSegment = ""
                  validationError = null
                }
              },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Filled.Add, contentDescription = "Adicionar segmento", tint = BrandBlue)
            }
          }
        }
      }
    }

    // Contact & Social Links Card
    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = "Contato & Redes Sociais",
            style = MaterialTheme.typography.titleMedium,
          )
          OutlinedTextField(
            value = whatsapp,
            onValueChange = { whatsapp = it; validationError = null },
            label = { Text("WhatsApp Comercial *") },
            placeholder = { Text("+55 11 99999-9999") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("profile_whatsapp_input"),
          )
          OutlinedTextField(
            value = businessEmail,
            onValueChange = { businessEmail = it },
            label = { Text("E-mail Corporativo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = linkedin,
            onValueChange = { linkedin = it },
            label = { Text("LinkedIn (URL)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = instagram,
            onValueChange = { instagram = it },
            label = { Text("Instagram (@usuario ou URL)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = website,
            onValueChange = { website = it },
            label = { Text("Website / Portfólio") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Disponível para novas parcerias", style = MaterialTheme.typography.titleSmall)
              Text(
                "Exibe selo verde de disponibilidade para marcas",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = available,
              onCheckedChange = { available = it },
              colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ConversionEmerald),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Publicado no Diretório", style = MaterialTheme.typography.titleSmall)
              Text(
                "Permite que empresas encontrem seu perfil no Explore",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = published,
              onCheckedChange = { published = it },
              colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = BrandBlue),
            )
          }
        }
      }
    }

    if (!validationError.isNullOrBlank()) {
      item {
        Text(
          text = validationError!!,
          color = MaterialTheme.colorScheme.error,
          style = MaterialTheme.typography.bodySmall,
        )
      }
    }

    item {
      Button(
        onClick = {
          validationError = when {
            fullName.trim().length < 2 -> "Informe seu nome comercial (mínimo 2 caracteres)."
            selectedSegments.isEmpty() -> "Selecione ao menos 1 segmento de atuação."
            region.trim().length < 2 -> "Informe a região de atendimento."
            whatsapp.trim().length < 5 -> "Informe um WhatsApp comercial válido."
            else -> null
          }
          if (validationError == null) {
            onSave(
              fullName,
              bio,
              selectedSegments,
              region,
              whatsapp,
              available,
              published,
              avatarUrl.ifBlank { null },
              website.ifBlank { null },
              linkedin.ifBlank { null },
              instagram.ifBlank { null },
              businessEmail.ifBlank { null },
              coreNumber.ifBlank { null },
            )
          }
        },
        enabled = !isSubmitting,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("save_rep_profile_button"),
      ) {
        if (isSubmitting) {
          CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
        } else {
          Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(if (existingProfile == null) "Publicar Perfil no ConnectRep" else "Salvar Alterações")
        }
      }
    }
  }
}
