package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BusinessSegments
import com.example.data.model.Representative
import com.example.data.remote.UiState
import com.example.ui.components.AvailabilityBadge
import com.example.ui.components.RepresentativeAvatar
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueContainer
import com.example.ui.theme.BrandBlueOnContainer
import com.example.ui.theme.ConversionEmerald

@Composable
fun DiscoveryScreen(
  representativesState: UiState<List<Representative>>,
  searchQuery: String,
  selectedSegment: String?,
  onlyAvailable: Boolean,
  outgoingRequestsCount: Int,
  onSearchQueryChange: (String) -> Unit,
  onToggleSegment: (String?) -> Unit,
  onToggleOnlyAvailable: () -> Unit,
  onOpenRepresentative: (String) -> Unit,
  onOpenMyRequests: () -> Unit,
  onSwitchToCreateRepProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 760.dp)
        .fillMaxSize()
        .navigationBarsPadding(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        DiscoveryHeroSection(
          outgoingRequestsCount = outgoingRequestsCount,
          onOpenMyRequests = onOpenMyRequests,
        )
      }

      item {
        SearchAndFilterSection(
          searchQuery = searchQuery,
          selectedSegment = selectedSegment,
          onlyAvailable = onlyAvailable,
          onSearchQueryChange = onSearchQueryChange,
          onToggleSegment = onToggleSegment,
          onToggleOnlyAvailable = onToggleOnlyAvailable,
        )
      }

      when (representativesState) {
        is UiState.Loading -> {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 48.dp),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator(color = BrandBlue)
            }
          }
        }

        is UiState.Error -> {
          item {
            Surface(
              color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = representativesState.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp),
              )
            }
          }
        }

        is UiState.Success -> {
          val reps = representativesState.data
          if (reps.isEmpty()) {
            item {
              DiscoveryEmptyState(
                hasActiveFilters = searchQuery.isNotBlank() || selectedSegment != null || onlyAvailable,
                onClearFilters = {
                  onSearchQueryChange("")
                  if (selectedSegment != null) onToggleSegment(null)
                  if (onlyAvailable) onToggleOnlyAvailable()
                },
                onSwitchToCreateRepProfile = onSwitchToCreateRepProfile,
              )
            }
          } else {
            item {
              Text(
                text = "${reps.size} ${if (reps.size == 1) "representante encontrado" else "representantes encontrados"}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            items(reps, key = { it.id.ifBlank { it.ownerUid } }) { rep ->
              RepresentativeCard(
                rep = rep,
                onClick = { onOpenRepresentative(rep.id.ifBlank { rep.ownerUid }) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DiscoveryHeroSection(
  outgoingRequestsCount: Int,
  onOpenMyRequests: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Explore & Discovery",
            style = MaterialTheme.typography.labelMedium,
            color = BrandBlue,
            fontWeight = FontWeight.SemiBold,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Conecte-se aos melhores representantes do mercado com 1 clique.",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Expanda sua presença comercial com sinergia e visibilidade.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
      OutlinedButton(
        onClick = onOpenMyRequests,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("open_company_requests_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.CalendarMonth,
          contentDescription = null,
          tint = BrandBlue,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (outgoingRequestsCount > 0) {
            "Minhas Solicitações ($outgoingRequestsCount)"
          } else {
            "Minhas Solicitações"
          },
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

@Composable
private fun SearchAndFilterSection(
  searchQuery: String,
  selectedSegment: String?,
  onlyAvailable: Boolean,
  onSearchQueryChange: (String) -> Unit,
  onToggleSegment: (String?) -> Unit,
  onToggleOnlyAvailable: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OutlinedTextField(
      value = searchQuery,
      onValueChange = onSearchQueryChange,
      placeholder = {
        Text("Buscar por nome, segmento ou região...", style = MaterialTheme.typography.bodyMedium)
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Filled.Search,
          contentDescription = "Buscar representantes",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { onSearchQueryChange("") }) {
            Icon(
              imageVector = Icons.Filled.Clear,
              contentDescription = "Limpar busca",
            )
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        focusedBorderColor = BrandBlue,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("discovery_search_input"),
    )

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(vertical = 2.dp),
    ) {
      item {
        FilterChip(
          selected = onlyAvailable,
          onClick = onToggleOnlyAvailable,
          label = { Text("Disponíveis") },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = ConversionEmerald.copy(alpha = 0.14f),
            selectedLabelColor = ConversionEmerald,
          ),
          modifier = Modifier.testTag("filter_available_chip"),
        )
      }
      item {
        FilterChip(
          selected = selectedSegment == null,
          onClick = { onToggleSegment(null) },
          label = { Text("Todos") },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = BrandBlueContainer,
            selectedLabelColor = BrandBlueOnContainer,
          ),
        )
      }
      items(BusinessSegments.defaults) { segment ->
        FilterChip(
          selected = selectedSegment.equals(segment, ignoreCase = true),
          onClick = { onToggleSegment(segment) },
          label = { Text(segment) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = BrandBlueContainer,
            selectedLabelColor = BrandBlueOnContainer,
          ),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RepresentativeCard(
  rep: Representative,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag("rep_card_${rep.id}"),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        RepresentativeAvatar(
          name = rep.fullName,
          avatarUrl = rep.avatarUrl,
          size = 54.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = rep.fullName,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (!rep.coreNumber.isNullOrBlank()) {
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "Registro CORE verificado",
                tint = BrandBlue,
                modifier = Modifier.size(16.dp),
              )
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.LocationOn,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = rep.region,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Spacer(modifier = Modifier.width(8.dp))
        AvailabilityBadge(available = rep.available)
      }

      if (rep.bio.isNotBlank()) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = rep.bio,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        val visibleSegments = rep.segments.take(3)
        visibleSegments.forEach { seg ->
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = seg,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
        if (rep.segments.size > 3) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = BrandBlueContainer,
          ) {
            Text(
              text = "+${rep.segments.size - 3}",
              style = MaterialTheme.typography.labelSmall,
              color = BrandBlueOnContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Ver portfólio e agendar visita",
          style = MaterialTheme.typography.labelLarge,
          color = BrandBlue,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = null,
          tint = BrandBlue,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
private fun DiscoveryEmptyState(
  hasActiveFilters: Boolean,
  onClearFilters: () -> Unit,
  onSwitchToCreateRepProfile: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_empty_discovery),
        contentDescription = "Estado vazio de representantes",
        contentScale = ContentScale.Fit,
        modifier = Modifier
          .fillMaxWidth()
          .height(170.dp)
          .clip(RoundedCornerShape(12.dp)),
      )
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = if (hasActiveFilters) {
          "Nenhum representante encontrado para os filtros aplicados"
        } else {
          "Diretório pronto para receber representantes"
        },
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = if (hasActiveFilters) {
          "Ajuste os termos de busca ou limpe os filtros para visualizar todos os perfis ativos."
        } else {
          "Nenhum dado fictício é exibido. Alterne para o modo Representante para publicar o primeiro portfólio B2B real."
        },
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(18.dp))
      if (hasActiveFilters) {
        OutlinedButton(
          onClick = onClearFilters,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text("Limpar filtros")
        }
      } else {
        Button(
          onClick = onSwitchToCreateRepProfile,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("empty_state_create_rep_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.AddBusiness,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Cadastrar meu Perfil de Representante")
        }
      }
    }
  }
}
