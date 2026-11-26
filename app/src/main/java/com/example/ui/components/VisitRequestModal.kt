package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Representative
import com.example.data.model.VisitType
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueContainer
import com.example.ui.theme.BrandBlueOnContainer
import com.example.ui.theme.ConversionEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VisitRequestModal(
  representative: Representative,
  defaultRequesterName: String,
  defaultRequesterEmail: String,
  isSubmitting: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (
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
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var step by remember { mutableIntStateOf(1) }

  // Step 1: Company identification
  var companyName by remember { mutableStateOf("") }
  var companyTaxId by remember { mutableStateOf("") }
  var requesterName by remember { mutableStateOf(defaultRequesterName) }
  var requesterRole by remember { mutableStateOf("") }
  var requesterEmail by remember { mutableStateOf(defaultRequesterEmail) }
  var requesterPhone by remember { mutableStateOf("") }

  // Step 2: Meeting details
  var visitType by remember { mutableStateOf(VisitType.PRESENCIAL) }
  var preferredDate by remember { mutableStateOf("") }
  var preferredTime by remember { mutableStateOf("14:00") }
  var meetingLocation by remember { mutableStateOf("") }

  // Step 3: Objective
  var objective by remember { mutableStateOf("") }
  var validationError by remember { mutableStateOf<String?>(null) }

  var showDatePicker by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }

  val objectivePresets = listOf(
    "Conhecer portfólio",
    "Negociação de representação",
    "Treinamento de equipe",
    "Expansão regional",
  )

  ModalBottomSheet(
    onDismissRequest = { if (!isSubmitting) onDismiss() },
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .imePadding()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Solicitar uma Visita",
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = "Para ${representative.fullName}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = { if (!isSubmitting) onDismiss() },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(imageVector = Icons.Filled.Close, contentDescription = "Fechar modal")
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        StepLabel(index = 1, title = "Empresa", active = step >= 1)
        StepLabel(index = 2, title = "Encontro", active = step >= 2)
        StepLabel(index = 3, title = "Objetivo", active = step >= 3)
      }
      Spacer(modifier = Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { step / 3f },
        color = BrandBlue,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(999.dp)),
      )

      Spacer(modifier = Modifier.height(18.dp))

      AnimatedContent(targetState = step, label = "visitStep") { currentStep ->
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          when (currentStep) {
            1 -> {
              Text(
                text = "1. Identificação da Empresa",
                style = MaterialTheme.typography.titleMedium,
              )
              OutlinedTextField(
                value = companyName,
                onValueChange = { companyName = it; validationError = null },
                label = { Text("Nome da empresa *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("visit_company_name_input"),
              )
              OutlinedTextField(
                value = companyTaxId,
                onValueChange = { companyTaxId = it; validationError = null },
                label = { Text("CNPJ ou CPF *") },
                placeholder = { Text("00.000.000/0001-00") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("visit_tax_id_input"),
              )
              OutlinedTextField(
                value = requesterName,
                onValueChange = { requesterName = it; validationError = null },
                label = { Text("Seu nome completo *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("visit_requester_name_input"),
              )
              OutlinedTextField(
                value = requesterRole,
                onValueChange = { requesterRole = it; validationError = null },
                label = { Text("Seu cargo *") },
                placeholder = { Text("Ex: Gerente Comercial / Diretor") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("visit_requester_role_input"),
              )
              OutlinedTextField(
                value = requesterEmail,
                onValueChange = { requesterEmail = it; validationError = null },
                label = { Text("E-mail corporativo *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("visit_requester_email_input"),
              )
              OutlinedTextField(
                value = requesterPhone,
                onValueChange = { requesterPhone = it; validationError = null },
                label = { Text("Telefone / WhatsApp *") },
                placeholder = { Text("(11) 99999-9999") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("visit_requester_phone_input"),
              )
            }

            2 -> {
              Text(
                text = "2. Detalhes do Encontro",
                style = MaterialTheme.typography.titleMedium,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                VisitTypeCard(
                  title = "Presencial",
                  icon = Icons.Filled.Business,
                  selected = visitType == VisitType.PRESENCIAL,
                  onClick = { visitType = VisitType.PRESENCIAL },
                  modifier = Modifier.weight(1f).testTag("visit_type_presencial"),
                )
                VisitTypeCard(
                  title = "Online",
                  icon = Icons.Filled.Videocam,
                  selected = visitType == VisitType.ONLINE,
                  onClick = { visitType = VisitType.ONLINE },
                  modifier = Modifier.weight(1f).testTag("visit_type_online"),
                )
              }

              OutlinedTextField(
                value = preferredDate,
                onValueChange = { preferredDate = it; validationError = null },
                label = { Text("Data sugerida *") },
                placeholder = { Text("DD/MM/AAAA") },
                trailingIcon = {
                  IconButton(onClick = { showDatePicker = true }) {
                    Icon(
                      imageVector = Icons.Filled.CalendarToday,
                      contentDescription = "Selecionar data no calendário",
                      tint = BrandBlue,
                    )
                  }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("visit_date_input"),
              )

              OutlinedTextField(
                value = preferredTime,
                onValueChange = { preferredTime = it; validationError = null },
                label = { Text("Horário sugerido *") },
                placeholder = { Text("14:30") },
                trailingIcon = {
                  IconButton(onClick = { showTimePicker = true }) {
                    Icon(
                      imageVector = Icons.Filled.Schedule,
                      contentDescription = "Selecionar horário",
                      tint = BrandBlue,
                    )
                  }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("visit_time_input"),
              )

              OutlinedTextField(
                value = meetingLocation,
                onValueChange = { meetingLocation = it; validationError = null },
                label = {
                  Text(
                    if (visitType == VisitType.PRESENCIAL) "Endereço da visita *" else "Plataforma / Link sugerido *",
                  )
                },
                placeholder = {
                  Text(
                    if (visitType == VisitType.PRESENCIAL) "Rua, número, bairro, cidade" else "Google Meet, Zoom ou Microsoft Teams",
                  )
                },
                leadingIcon = {
                  Icon(
                    imageVector = if (visitType == VisitType.PRESENCIAL) Icons.Filled.LocationOn else Icons.Filled.Videocam,
                    contentDescription = null,
                  )
                },
                modifier = Modifier.fillMaxWidth().testTag("visit_location_input"),
              )
            }

            3 -> {
              Text(
                text = "3. Objetivo & Mensagem",
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = "Selecione um motivo ou descreva abaixo:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                objectivePresets.forEach { preset ->
                  FilterChip(
                    selected = objective.contains(preset, ignoreCase = true),
                    onClick = {
                      objective = if (objective.isBlank()) preset else "$preset — $objective"
                      validationError = null
                    },
                    label = { Text(preset) },
                  )
                }
              }
              OutlinedTextField(
                value = objective,
                onValueChange = { objective = it; validationError = null },
                label = { Text("Objetivo da solicitação *") },
                placeholder = { Text("Conte brevemente sobre sua marca, mix de produtos e expectativa...") },
                minLines = 4,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth().testTag("visit_objective_input"),
              )
            }
          }
        }
      }

      if (!validationError.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = validationError!!,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (step > 1) {
          OutlinedButton(
            onClick = { if (!isSubmitting) { validationError = null; step-- } },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .height(50.dp),
          ) {
            Text("Voltar")
          }
        }
        Button(
          onClick = {
            when (step) {
              1 -> {
                validationError = when {
                  companyName.trim().length < 2 -> "Informe o nome da empresa."
                  companyTaxId.trim().length < 4 -> "Informe o CNPJ ou CPF."
                  requesterName.trim().length < 2 -> "Informe seu nome completo."
                  requesterRole.trim().length < 2 -> "Informe seu cargo."
                  requesterEmail.trim().length < 5 || !requesterEmail.contains("@") -> "Informe um e-mail válido."
                  requesterPhone.trim().length < 5 -> "Informe um telefone/WhatsApp válido."
                  else -> null
                }
                if (validationError == null) step = 2
              }
              2 -> {
                validationError = when {
                  preferredDate.trim().length < 4 -> "Informe a data sugerida."
                  preferredTime.trim().length < 2 -> "Informe o horário sugerido."
                  meetingLocation.trim().length < 2 -> "Informe o endereço ou plataforma."
                  else -> null
                }
                if (validationError == null) step = 3
              }
              3 -> {
                validationError =
                  if (objective.trim().length < 4) "Descreva o objetivo da visita (mín. 4 caracteres)." else null
                if (validationError == null) {
                  onSubmit(
                    companyName,
                    companyTaxId,
                    requesterName,
                    requesterRole,
                    requesterEmail,
                    requesterPhone,
                    visitType,
                    preferredDate,
                    preferredTime,
                    meetingLocation,
                    objective,
                  )
                }
              }
            }
          },
          enabled = !isSubmitting,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (step == 3) ConversionEmerald else BrandBlue,
            contentColor = Color.White,
          ),
          modifier = Modifier
            .weight(1.4f)
            .height(50.dp)
            .testTag(if (step == 3) "visit_submit_button" else "visit_next_button"),
        ) {
          if (isSubmitting) {
            CircularProgressIndicator(
              color = Color.White,
              strokeWidth = 2.dp,
              modifier = Modifier.size(20.dp),
            )
          } else {
            if (step == 3) {
              Icon(imageVector = Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Enviar Solicitação")
            } else {
              Text("Avançar")
            }
          }
        }
      }
    }
  }

  if (showDatePicker) {
    val datePickerState = rememberDatePickerState()
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { millis ->
              val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR"))
              sdf.timeZone = TimeZone.getTimeZone("UTC")
              preferredDate = sdf.format(Date(millis))
              validationError = null
            }
            showDatePicker = false
          },
        ) { Text("Confirmar") }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  if (showTimePicker) {
    val timeState = rememberTimePickerState(initialHour = 14, initialMinute = 0, is24Hour = true)
    Dialog(onDismissRequest = { showTimePicker = false }) {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text("Selecionar Horário", style = MaterialTheme.typography.titleMedium)
          Spacer(modifier = Modifier.height(14.dp))
          TimePicker(state = timeState)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
          ) {
            TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") }
            TextButton(
              onClick = {
                preferredTime = String.format(Locale.US, "%02d:%02d", timeState.hour, timeState.minute)
                validationError = null
                showTimePicker = false
              },
            ) { Text("Confirmar") }
          }
        }
      }
    }
  }
}

@Composable
private fun StepLabel(index: Int, title: String, active: Boolean) {
  Text(
    text = "$index. $title",
    style = MaterialTheme.typography.labelMedium,
    color = if (active) BrandBlue else MaterialTheme.colorScheme.onSurfaceVariant,
    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
  )
}

@Composable
private fun VisitTypeCard(
  title: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (selected) BrandBlueContainer else MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (selected) 1.5.dp else 1.dp,
      color = if (selected) BrandBlue else MaterialTheme.colorScheme.outline,
    ),
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) BrandBlueOnContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) BrandBlueOnContainer else MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
