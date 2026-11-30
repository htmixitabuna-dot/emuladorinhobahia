package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BuiltInPresets
import com.example.model.GamePreset
import com.example.model.RenderMode
import com.example.ui.EmulatorUiState
import com.example.ui.components.MemoryBudgetCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioBadge
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepEmeraldContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PhosphorEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
  uiState: EmulatorUiState,
  onActivateLowPower: () -> Unit,
  onApplyPreset: (GamePreset) -> Unit,
  onNavigateToSettings: () -> Unit,
  onNavigateToPreview: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val config = uiState.config
  val budget = uiState.memoryBudget

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Box(modifier = Modifier.fillMaxWidth()) {
          Image(
            painter = painterResource(id = R.drawable.img_hero_studio),
            contentDescription = stringResource(R.string.hero_title),
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .matchParentSize(),
          )
          Box(
            modifier = Modifier
              .matchParentSize()
              .background(
                Brush.horizontalGradient(
                  colors = listOf(
                    ObsidianBg.copy(alpha = 0.94f),
                    ObsidianBg.copy(alpha = 0.80f),
                    ObsidianBg.copy(alpha = 0.45f),
                  ),
                ),
              ),
          )
          Column(modifier = Modifier.padding(20.dp)) {
            StudioBadge(
              text = stringResource(R.string.hero_badge_low_ram),
              containerColor = DeepEmeraldContainer,
              contentColor = PhosphorEmerald,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = stringResource(R.string.hero_title),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.hero_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = onActivateLowPower,
                modifier = Modifier.testTag("activate_low_power_button"),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
              ) {
                Icon(
                  imageVector = Icons.Filled.Bolt,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.cta_apply_low_consumption))
              }

              OutlinedButton(
                onClick = onNavigateToSettings,
                modifier = Modifier.testTag("open_renderer_settings_button"),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
              ) {
                Icon(
                  imageVector = Icons.Filled.Tune,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.cta_open_renderer_settings))
              }
            }
          }
        }
      }
    }

    item {
      ActivePipelineSummaryCard(
        renderMode = config.renderMode,
        prioritizeLowConsumption = config.prioritizeLowConsumption,
        resolutionLabel = config.resolution.label,
        fpsCap = config.fpsCap,
        cpuCores = config.cpuCores,
        onOpenSettings = onNavigateToSettings,
        onOpenPreview = onNavigateToPreview,
      )
    }

    item {
      MemoryBudgetCard(budget = budget)
    }

    item {
      SectionHeader(
        title = stringResource(R.string.section_quick_presets),
        subtitle = "Toque em um perfil para ajustar RAM, CPU e renderização em um clique.",
        icon = Icons.Outlined.AutoAwesome,
      )
    }

    items(BuiltInPresets, key = { it.id }) { preset ->
      PresetCard(
        preset = preset,
        isSelected = config.selectedPresetId == preset.id,
        onClick = { onApplyPreset(preset) },
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActivePipelineSummaryCard(
  renderMode: RenderMode,
  prioritizeLowConsumption: Boolean,
  resolutionLabel: String,
  fpsCap: Int,
  cpuCores: Int,
  onOpenSettings: () -> Unit,
  onOpenPreview: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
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
            imageVector = Icons.Filled.DisplaySettings,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = stringResource(R.string.section_active_pipeline),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        StudioBadge(
          text = if (prioritizeLowConsumption) "ECO ATIVO" else "MANUAL",
          containerColor = if (prioritizeLowConsumption) DeepEmeraldContainer else DeepCyanContainer,
          contentColor = if (prioritizeLowConsumption) PhosphorEmerald else ElectricCyan,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MetricTile(label = "Render", value = renderMode.shortLabel)
        MetricTile(label = "Tela", value = resolutionLabel)
        MetricTile(label = "Limite", value = "$fpsCap FPS")
        MetricTile(label = "vCPU", value = "$cpuCores núcleos")
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onOpenSettings,
          modifier = Modifier
            .weight(1f)
            .testTag("dashboard_goto_settings_button"),
        ) {
          Text(text = "Trocar Render")
        }
        Button(
          onClick = onOpenPreview,
          modifier = Modifier
            .weight(1f)
            .testTag("dashboard_goto_preview_button"),
        ) {
          Text(text = "Ver Preview")
        }
      }
    }
  }
}

@Composable
private fun MetricTile(label: String, value: String) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant,
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun PresetCard(
  preset: GamePreset,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  Card(
    onClick = onClick,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("preset_card_${preset.id}"),
    colors = CardDefaults.cardColors(
      containerColor = if (isSelected) DeepCyanContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
    ),
    border = BorderStroke(
      width = if (isSelected) 1.5.dp else 1.dp,
      color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
    ),
    shape = MaterialTheme.shapes.medium,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = preset.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          StudioBadge(
            text = preset.badge,
            containerColor = DeepEmeraldContainer,
            contentColor = PhosphorEmerald,
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = preset.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "${preset.renderMode.shortLabel} • ${preset.guestRamMb} MB • ${preset.resolution.label} • ${preset.fpsCap} FPS",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      if (isSelected) {
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = preset.title,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}
