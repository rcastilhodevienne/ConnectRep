package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.DocumentCategory
import com.example.data.model.RepresentativeDocument
import com.example.data.model.RepresentedBrand
import com.example.data.remote.UiState
import com.example.ui.components.initialsOf
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueContainer
import com.example.ui.theme.BrandBlueOnContainer
import com.example.ui.theme.ConversionEmerald
import com.example.ui.theme.ConversionEmeraldContainer
import com.example.ui.theme.ConversionEmeraldOnContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RepresentativeCatalogTab(
  hasProfile: Boolean,
  brandsState: UiState<List<RepresentedBrand>>,
  documentsState: UiState<List<RepresentativeDocument>>,
  isSubmitting: Boolean,
  onGoToProfile: () -> Unit,
  onAddBrand: (brandName: String, segment: String?, logoUrl: String?, onSuccess: () -> Unit) -> Unit,
  onDeleteBrand: (String) -> Unit,
  onAddDocument: (docName: String, docType: DocumentCategory, docUrl: String, onSuccess: () -> Unit) -> Unit,
  onDeleteDocument: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showAddBrandDialog by remember { mutableStateOf(false) }
  var showAddDocDialog by remember { mutableStateOf(false) }

  if (!hasProfile) {
    Box(
      modifier = modifier
        .fillMaxSize()
        .padding(24.dp),
      contentAlignment = Alignment.Center,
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
          Text(
            text = "Publique seu perfil primeiro",
            style = MaterialTheme.typography.titleMedium,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Para cadastrar marcas representadas e documentos (CORE, apresentações), salve primeiro os dados básicos do seu perfil.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(14.dp))
          Button(
            onClick = onGoToProfile,
            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
          ) {
            Text("Ir para Meu Perfil")
          }
        }
      }
    }
    return
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .navigationBarsPadding(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Brands Section
    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Catálogo de Marcas", style = MaterialTheme.typography.titleMedium)
              Text(
                "Empresas e marcas que você representa",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Button(
              onClick = { showAddBrandDialog = true },
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("add_brand_button"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Marca")
            }
          }

          when (brandsState) {
            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp), color = BrandBlue)
            is UiState.Error -> Text(brandsState.message, color = MaterialTheme.colorScheme.error)
            is UiState.Success -> {
              if (brandsState.data.isEmpty()) {
                Text(
                  text = "Nenhuma marca cadastrada ainda. Adicione as marcas do seu portfólio.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              } else {
                brandsState.data.forEach { brand ->
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier.padding(10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      val logo = brand.logoUrl?.trim().orEmpty()
                      if (logo.isNotEmpty() && (logo.startsWith("http") || logo.startsWith("content://"))) {
                        AsyncImage(
                          model = logo,
                          contentDescription = brand.brandName,
                          contentScale = ContentScale.Crop,
                          modifier = Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)),
                        )
                      } else {
                        Box(
                          modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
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
                      Spacer(modifier = Modifier.width(10.dp))
                      Column(modifier = Modifier.weight(1f)) {
                        Text(brand.brandName, style = MaterialTheme.typography.titleSmall)
                        if (!brand.segment.isNullOrBlank()) {
                          Text(
                            brand.segment,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }
                      IconButton(
                        onClick = { onDeleteBrand(brand.id) },
                        modifier = Modifier.minimumInteractiveComponentSize(),
                      ) {
                        Icon(
                          Icons.Filled.DeleteOutline,
                          contentDescription = "Remover marca",
                          tint = MaterialTheme.colorScheme.error,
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

    // Documents Section
    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Central de Documentos", style = MaterialTheme.typography.titleMedium)
              Text(
                "CORE, certificações e apresentações comerciais",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Button(
              onClick = { showAddDocDialog = true },
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = ConversionEmerald),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("add_document_button"),
            ) {
              Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Doc")
            }
          }

          when (documentsState) {
            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp), color = BrandBlue)
            is UiState.Error -> Text(documentsState.message, color = MaterialTheme.colorScheme.error)
            is UiState.Success -> {
              if (documentsState.data.isEmpty()) {
                Text(
                  text = "Nenhum documento enviado ainda. Compartilhe seu CORE ou apresentação em PDF/link.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              } else {
                documentsState.data.forEach { doc ->
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier.padding(10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Box(
                        modifier = Modifier
                          .size(38.dp)
                          .clip(RoundedCornerShape(8.dp))
                          .background(ConversionEmeraldContainer),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(
                          Icons.Filled.Description,
                          contentDescription = null,
                          tint = ConversionEmeraldOnContainer,
                          modifier = Modifier.size(20.dp),
                        )
                      }
                      Spacer(modifier = Modifier.width(10.dp))
                      Column(modifier = Modifier.weight(1f)) {
                        Text(doc.docName, style = MaterialTheme.typography.titleSmall)
                        Text(
                          doc.docType,
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                      IconButton(
                        onClick = { onDeleteDocument(doc.id) },
                        modifier = Modifier.minimumInteractiveComponentSize(),
                      ) {
                        Icon(
                          Icons.Filled.DeleteOutline,
                          contentDescription = "Remover documento",
                          tint = MaterialTheme.colorScheme.error,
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
  }

  if (showAddBrandDialog) {
    var brandName by remember { mutableStateOf("") }
    var brandSegment by remember { mutableStateOf("") }
    var brandLogoUrl by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    val logoPicker = rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
      if (uri != null) brandLogoUrl = uri.toString().take(500)
    }

    AlertDialog(
      onDismissRequest = { if (!isSubmitting) showAddBrandDialog = false },
      title = { Text("Adicionar Marca Representada") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = brandName,
            onValueChange = { brandName = it; err = null },
            label = { Text("Nome da Marca / Indústria *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("brand_name_input"),
          )
          OutlinedTextField(
            value = brandSegment,
            onValueChange = { brandSegment = it },
            label = { Text("Segmento (opcional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedButton(
            onClick = {
              logoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
              )
            },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Selecionar Logo (Galeria)")
          }
          OutlinedTextField(
            value = brandLogoUrl,
            onValueChange = { brandLogoUrl = it },
            label = { Text("URL do Logo (opcional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          if (err != null) {
            Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (brandName.trim().isEmpty()) {
              err = "Informe o nome da marca."
            } else {
              onAddBrand(
                brandName,
                brandSegment.ifBlank { null },
                brandLogoUrl.ifBlank { null },
              ) { showAddBrandDialog = false }
            }
          },
          enabled = !isSubmitting,
          modifier = Modifier.testTag("confirm_add_brand_button"),
        ) {
          Text("Adicionar")
        }
      },
      dismissButton = {
        TextButton(onClick = { if (!isSubmitting) showAddBrandDialog = false }) { Text("Cancelar") }
      },
    )
  }

  if (showAddDocDialog) {
    var docName by remember { mutableStateOf("") }
    var docCategory by remember { mutableStateOf(DocumentCategory.CORE) }
    var docUrl by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    val filePicker = rememberLauncherForActivityResult(
      contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
      if (uri != null) {
        docUrl = uri.toString().take(500)
        if (docName.isBlank()) {
          docName = uri.lastPathSegment?.substringAfterLast('/')?.take(100) ?: "Documento Comercial"
        }
      }
    }

    AlertDialog(
      onDismissRequest = { if (!isSubmitting) showAddDocDialog = false },
      title = { Text("Adicionar Documento") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = docName,
            onValueChange = { docName = it; err = null },
            label = { Text("Título do Documento *") },
            placeholder = { Text("Ex: Apresentação Portfólio 2026") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("doc_name_input"),
          )
          Text("Categoria:", style = MaterialTheme.typography.labelMedium)
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            DocumentCategory.entries.forEach { cat ->
              FilterChip(
                selected = docCategory == cat,
                onClick = { docCategory = cat },
                label = { Text(cat.value) },
              )
            }
          }
          OutlinedButton(
            onClick = { filePicker.launch(arrayOf("application/pdf", "image/*")) },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Filled.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Selecionar PDF ou Imagem")
          }
          OutlinedTextField(
            value = docUrl,
            onValueChange = { docUrl = it; err = null },
            label = { Text("Link ou URI do arquivo *") },
            placeholder = { Text("https://...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("doc_url_input"),
          )
          if (err != null) {
            Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (docName.trim().length < 2) {
              err = "Informe o título do documento."
            } else if (docUrl.trim().isEmpty()) {
              err = "Selecione um arquivo ou informe o link do documento."
            } else {
              onAddDocument(docName, docCategory, docUrl) { showAddDocDialog = false }
            }
          },
          enabled = !isSubmitting,
          modifier = Modifier.testTag("confirm_add_doc_button"),
        ) {
          Text("Salvar")
        }
      },
      dismissButton = {
        TextButton(onClick = { if (!isSubmitting) showAddDocDialog = false }) { Text("Cancelar") }
      },
    )
  }
}
