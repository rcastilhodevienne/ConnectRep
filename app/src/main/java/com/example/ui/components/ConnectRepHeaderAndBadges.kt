package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.UserRoleMode
import com.example.data.model.VisitStatus
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueContainer
import com.example.ui.theme.BrandBlueOnContainer
import com.example.ui.theme.ConversionEmerald
import com.example.ui.theme.ConversionEmeraldContainer
import com.example.ui.theme.ConversionEmeraldOnContainer
import com.example.ui.theme.StatusCompletedBg
import com.example.ui.theme.StatusCompletedText
import com.example.ui.theme.StatusDeclinedBg
import com.example.ui.theme.StatusDeclinedText
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingText

@Composable
fun ConnectRepHeader(
  roleMode: UserRoleMode,
  pendingIncomingCount: Int,
  userName: String,
  userEmail: String,
  onSwitchRole: (UserRoleMode) -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var menuExpanded by remember { mutableStateOf(false) }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 0.dp,
    shadowElevation = 1.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.statusBarsPadding()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(BrandBlue),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.Handshake,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "ConnectRep",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "B2B Hub",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          RoleSwitcherPill(
            roleMode = roleMode,
            pendingCount = pendingIncomingCount,
            onSwitchRole = onSwitchRole,
          )
          Spacer(modifier = Modifier.width(4.dp))
          Box {
            IconButton(
              onClick = { menuExpanded = true },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("user_menu_button"),
            ) {
              Box(
                modifier = Modifier
                  .size(32.dp)
                  .clip(CircleShape)
                  .background(BrandBlueContainer),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = initialsOf(userName.ifBlank { userEmail }),
                  style = MaterialTheme.typography.labelMedium,
                  color = BrandBlueOnContainer,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
            DropdownMenu(
              expanded = menuExpanded,
              onDismissRequest = { menuExpanded = false },
            ) {
              Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                  text = userName.ifBlank { "Usuário ConnectRep" },
                  style = MaterialTheme.typography.titleSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                if (userEmail.isNotBlank()) {
                  Text(
                    text = userEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
              HorizontalDivider()
              DropdownMenuItem(
                text = { Text("Sair da conta") },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                  )
                },
                onClick = {
                  menuExpanded = false
                  onSignOut()
                },
                modifier = Modifier.testTag("sign_out_menu_item"),
              )
            }
          }
        }
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    }
  }
}

@Composable
fun RoleSwitcherPill(
  roleMode: UserRoleMode,
  pendingCount: Int,
  onSwitchRole: (UserRoleMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(999.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      RolePillOption(
        label = "Empresa",
        icon = Icons.Filled.Business,
        selected = roleMode == UserRoleMode.COMPANY,
        badgeCount = 0,
        onClick = { onSwitchRole(UserRoleMode.COMPANY) },
        testTag = "switch_role_company",
      )
      RolePillOption(
        label = "Rep",
        icon = Icons.Filled.Person,
        selected = roleMode == UserRoleMode.REPRESENTATIVE,
        badgeCount = pendingCount,
        onClick = { onSwitchRole(UserRoleMode.REPRESENTATIVE) },
        testTag = "switch_role_representative",
      )
    }
  }
}

@Composable
private fun RolePillOption(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  badgeCount: Int,
  onClick: () -> Unit,
  testTag: String,
) {
  val bg by animateColorAsState(
    targetValue = if (selected) BrandBlue else Color.Transparent,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "roleBg",
  )
  val fg by animateColorAsState(
    targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "roleFg",
  )
  Row(
    modifier = Modifier
      .clip(RoundedCornerShape(999.dp))
      .background(bg)
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 6.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = fg,
      modifier = Modifier.size(14.dp),
    )
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = fg,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
    )
    if (badgeCount > 0) {
      Spacer(modifier = Modifier.width(4.dp))
      Box(
        modifier = Modifier
          .size(16.dp)
          .clip(CircleShape)
          .background(ConversionEmerald),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = if (badgeCount > 9) "9+" else badgeCount.toString(),
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
fun RepresentativeAvatar(
  name: String,
  avatarUrl: String?,
  size: Dp = 52.dp,
  modifier: Modifier = Modifier,
) {
  val cleanUrl = avatarUrl?.trim().orEmpty()
  if (cleanUrl.isNotEmpty() && (cleanUrl.startsWith("http") || cleanUrl.startsWith("content://"))) {
    AsyncImage(
      model = cleanUrl,
      contentDescription = "Foto de $name",
      contentScale = ContentScale.Crop,
      modifier = modifier
        .size(size)
        .clip(CircleShape)
        .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
    )
  } else {
    Box(
      modifier = modifier
        .size(size)
        .clip(CircleShape)
        .background(BrandBlueContainer)
        .border(1.5.dp, BrandBlue.copy(alpha = 0.25f), CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = initialsOf(name),
        style = MaterialTheme.typography.titleMedium,
        color = BrandBlueOnContainer,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun AvailabilityBadge(available: Boolean, modifier: Modifier = Modifier) {
  val bg = if (available) ConversionEmeraldContainer else MaterialTheme.colorScheme.surfaceVariant
  val fg = if (available) ConversionEmeraldOnContainer else MaterialTheme.colorScheme.onSurfaceVariant
  val dot = if (available) ConversionEmerald else MaterialTheme.colorScheme.onSurfaceVariant
  Surface(
    shape = RoundedCornerShape(999.dp),
    color = bg,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(7.dp)
          .clip(CircleShape)
          .background(dot),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = if (available) "Disponível" else "Agenda pausada",
        style = MaterialTheme.typography.labelSmall,
        color = fg,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
fun VisitStatusBadge(status: VisitStatus, modifier: Modifier = Modifier) {
  val (bg, fg) = when (status) {
    VisitStatus.PENDING -> StatusPendingBg to StatusPendingText
    VisitStatus.ACCEPTED -> ConversionEmeraldContainer to ConversionEmeraldOnContainer
    VisitStatus.DECLINED -> StatusDeclinedBg to StatusDeclinedText
    VisitStatus.COMPLETED -> StatusCompletedBg to StatusCompletedText
  }
  Surface(
    shape = RoundedCornerShape(999.dp),
    color = bg,
    modifier = modifier,
  ) {
    Text(
      text = status.label,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

fun initialsOf(name: String): String {
  val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
  return when {
    parts.isEmpty() -> "CR"
    parts.size == 1 -> parts[0].take(2).uppercase()
    else -> "${parts.first().first()}${parts.last().first()}".uppercase()
  }
}

object ExternalIntentHelper {
  fun openWhatsApp(context: Context, rawPhone: String, prefilledMessage: String = "") {
    val digits = rawPhone.filter { it.isDigit() }
    if (digits.isEmpty()) {
      Toast.makeText(context, "Número de WhatsApp não informado.", Toast.LENGTH_SHORT).show()
      return
    }
    val normalized = if (digits.length in 10..11) "55$digits" else digits
    val encoded = Uri.encode(prefilledMessage)
    val uri = Uri.parse("https://wa.me/$normalized?text=$encoded")
    openUri(context, uri, "Não foi possível abrir o WhatsApp.")
  }

  fun openEmail(context: Context, email: String, subject: String = "Contato via ConnectRep") {
    if (email.isBlank()) {
      Toast.makeText(context, "E-mail corporativo não informado.", Toast.LENGTH_SHORT).show()
      return
    }
    val intent = Intent(Intent.ACTION_SENDTO).apply {
      data = Uri.parse("mailto:${email.trim()}")
      putExtra(Intent.EXTRA_SUBJECT, subject)
    }
    try {
      context.startActivity(intent)
    } catch (_: Exception) {
      Toast.makeText(context, "Nenhum aplicativo de e-mail disponível.", Toast.LENGTH_SHORT).show()
    }
  }

  fun openWebLink(context: Context, rawUrl: String) {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return
    val url =
      if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("content://")) {
        trimmed
      } else {
        "https://$trimmed"
      }
    openUri(context, Uri.parse(url), "Não foi possível abrir o link ou documento.")
  }

  private fun openUri(context: Context, uri: Uri, errorMsg: String) {
    try {
      val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      context.startActivity(intent)
    } catch (_: Exception) {
      Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
    }
  }
}
