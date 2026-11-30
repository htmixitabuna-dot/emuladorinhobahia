package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MemoryBudget
import com.example.model.RenderMode
import com.example.model.SafetyLevel
import com.example.ui.theme.AmberCaution
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.DeepAmberContainer
import com.example.ui.theme.DeepCoralContainer
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepEmeraldContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PhosphorEmerald
import com.example.ui.theme.VioletVulkan

@Composable
fun SectionHeader(
  title: String,
  subtitle: String? = null,
  icon: ImageVector? = null,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }
    if (subtitle != null) {
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemoryBudgetCard(
  budget: MemoryBudget,
  modifier: Modifier = Modifier,
) {
  val total = budget.totalHostRamMb.coerceAtLeast(1024).toFloat()
  val hostRatio by animateFloatAsState(
    targetValue = (budget.hostOsMb / total).coerceIn(0f, 1f),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "hostRatio",
  )
  val guestRatio by animateFloatAsState(
    targetValue = (budget.guestRamMb / total).coerceIn(0f, 1f),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "guestRatio",
  )
  val vramRatio by animateFloatAsState(
    targetValue = (budget.vramAndOverheadMb / total).coerceIn(0f, 1f),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "vramRatio",
  )

  val statusColor: Color
  val statusContainer: Color
  val statusText: String
  val statusIcon: ImageVector
  when (budget.safetyLevel) {
    SafetyLevel.OPTIMAL -> {
      statusColor = PhosphorEmerald
      statusContainer = DeepEmeraldContainer
      statusText = stringResource(R.string.status_optimal)
      statusIcon = Icons.Filled.CheckCircle
    }
    SafetyLevel.BALANCED -> {
      statusColor = AmberCaution
      statusContainer = DeepAmberContainer
      statusText = stringResource(R.string.status_balanced)
      statusIcon = Icons.Filled.Speed
    }
    SafetyLevel.CRITICAL_RISK -> {
      statusColor = CoralAlert
      statusContainer = DeepCoralContainer
      statusText = stringResource(R.string.status_critical)
      statusIcon = Icons.Filled.Warning
    }
  }

  val barTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
  val hostColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
  val guestColor = MaterialTheme.colorScheme.primary
  val vramColor = VioletVulkan

  Card(
    modifier = modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Memory,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = stringResource(R.string.section_memory_budget),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Text(
          text = "${budget.totalHostRamMb} MB",
          style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(18.dp)
          .clip(RoundedCornerShape(9.dp)),
      ) {
        val w = size.width
        val h = size.height
        drawRoundRect(
          color = barTrackColor,
          size = Size(w, h),
          cornerRadius = CornerRadius(h / 2f, h / 2f),
        )

        var currentX = 0f
        val hostW = (w * hostRatio).coerceAtMost(w - currentX)
        if (hostW > 0f) {
          drawRect(color = hostColor, topLeft = Offset(currentX, 0f), size = Size(hostW, h))
          currentX += hostW
        }

        val guestW = (w * guestRatio).coerceAtMost(w - currentX)
        if (guestW > 0f) {
          drawRect(color = guestColor, topLeft = Offset(currentX, 0f), size = Size(guestW, h))
          currentX += guestW
        }

        val vramW = (w * vramRatio).coerceAtMost(w - currentX)
        if (vramW > 0f) {
          drawRect(color = vramColor, topLeft = Offset(currentX, 0f), size = Size(vramW, h))
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MemoryLegendItem(
          color = hostColor,
          label = stringResource(R.string.mem_host_os),
          value = "${budget.hostOsMb} MB",
        )
        MemoryLegendItem(
          color = guestColor,
          label = stringResource(R.string.mem_guest_ram),
          value = "${budget.guestRamMb} MB",
        )
        MemoryLegendItem(
          color = vramColor,
          label = stringResource(R.string.mem_vram_overhead),
          value = "${budget.vramAndOverheadMb} MB",
        )
        MemoryLegendItem(
          color = statusColor,
          label = stringResource(R.string.mem_free_headroom),
          value = "${budget.freeHeadroomMb} MB",
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Surface(
        color = statusContainer,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = statusIcon,
            contentDescription = null,
            tint = statusColor,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = statusText,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = statusColor,
          )
        }
      }
    }
  }
}

@Composable
private fun MemoryLegendItem(
  color: Color,
  label: String,
  value: String,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Box(
      modifier = Modifier
        .size(9.dp)
        .clip(CircleShape)
        .background(color),
    )
    Text(
      text = "$label:",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RendererOptionCard(
  mode: RenderMode,
  title: String,
  subtitleTag: String,
  description: String,
  selected: Boolean,
  isRecommended: Boolean,
  isLowestRam: Boolean,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderColor by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
    label = "rendererBorder",
  )
  val containerColor by animateColorAsState(
    targetValue = if (selected) DeepCyanContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
    label = "rendererContainer",
  )

  Card(
    onClick = onClick,
    modifier = modifier
      .fillMaxWidth()
      .testTag("renderer_card_${mode.id}"),
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
    shape = MaterialTheme.shapes.medium,
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
            shape = MaterialTheme.shapes.small,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier
                .padding(10.dp)
                .size(22.dp),
            )
          }
          Column {
            Text(
              text = title,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = subtitleTag,
              style = MaterialTheme.typography.labelMedium,
              color = if (selected) ElectricCyan else InkMuted,
            )
          }
        }

        if (selected) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(12.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        if (isRecommended) {
          StudioBadge(
            text = stringResource(R.string.badge_recommended),
            containerColor = DeepEmeraldContainer,
            contentColor = PhosphorEmerald,
          )
        }
        if (isLowestRam) {
          StudioBadge(
            text = stringResource(R.string.badge_lowest_ram),
            containerColor = DeepCyanContainer,
            contentColor = ElectricCyan,
          )
        }
        StudioBadge(
          text = mode.ramImpactLabel,
          containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
          contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        StudioBadge(
          text = mode.cpuImpactLabel,
          containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
          contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        StudioBadge(
          text = mode.gpuRequirementLabel,
          containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
          contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun StudioBadge(
  text: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    color = containerColor,
    shape = RoundedCornerShape(6.dp),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = contentColor,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}
