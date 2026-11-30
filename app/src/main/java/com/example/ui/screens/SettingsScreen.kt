package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.EmulatorResolution
import com.example.model.GpuTier
import com.example.model.HostOs
import com.example.model.RenderMode
import com.example.ui.EmulatorUiState
import com.example.ui.components.MemoryBudgetCard
import com.example.ui.components.RendererOptionCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.DeepEmeraldContainer
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PhosphorEmerald
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  uiState: EmulatorUiState,
  onPrioritizeLowConsumptionChange: (Boolean) -> Unit,
  onRenderModeChange: (RenderMode) -> Unit,
  onHostRamChange: (Int) -> Unit,
  onHostOsChange: (HostOs) -> Unit,
  onGpuTierChange: (GpuTier) -> Unit,
  onGuestRamChange: (Int) -> Unit,
  onCpuCoresChange: (Int) -> Unit,
  onResolutionChange: (EmulatorResolution) -> Unit,
  onDpiChange: (Int) -> Unit,
  onFpsCapChange: (Int) -> Unit,
  onZramChange: (Boolean) -> Unit,
  onLowTextureCacheChange: (Boolean) -> Unit,
  onDisableShadowsChange: (Boolean) -> Unit,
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
      SectionHeader(
        title = stringResource(R.string.settings_title),
        subtitle = "Ajuste renderização e memória em tempo real para evitar travamentos.",
        icon = Icons.Filled.Tune,
      )
    }

    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
          containerColor = if (config.prioritizeLowConsumption) {
            DeepEmeraldContainer.copy(alpha = 0.55f)
          } else {
            MaterialTheme.colorScheme.surface
          },
        ),
        border = BorderStroke(
          width = 1.dp,
          color = if (config.prioritizeLowConsumption) PhosphorEmerald.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline,
        ),
        shape = MaterialTheme.shapes.large,
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Bolt,
            contentDescription = null,
            tint = if (config.prioritizeLowConsumption) PhosphorEmerald else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(26.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.settings_low_power_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = stringResource(R.string.settings_low_power_desc),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = config.prioritizeLowConsumption,
            onCheckedChange = onPrioritizeLowConsumptionChange,
            modifier = Modifier.testTag("switch_low_consumption"),
          )
        }
      }
    }

    item {
      SectionHeader(
        title = stringResource(R.string.settings_renderer_section),
        subtitle = stringResource(R.string.settings_renderer_hint),
        icon = Icons.Filled.Layers,
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RendererOptionCard(
          mode = RenderMode.SOFTWARE,
          title = stringResource(R.string.renderer_software_title),
          subtitleTag = stringResource(R.string.renderer_software_tag),
          description = stringResource(R.string.renderer_software_desc),
          selected = config.renderMode == RenderMode.SOFTWARE,
          isRecommended = budget.recommendedRenderer == RenderMode.SOFTWARE,
          isLowestRam = false,
          icon = Icons.Filled.DeveloperBoard,
          onClick = { onRenderModeChange(RenderMode.SOFTWARE) },
        )

        RendererOptionCard(
          mode = RenderMode.OPENGL,
          title = stringResource(R.string.renderer_opengl_title),
          subtitleTag = stringResource(R.string.renderer_opengl_tag),
          description = stringResource(R.string.renderer_opengl_desc),
          selected = config.renderMode == RenderMode.OPENGL,
          isRecommended = budget.recommendedRenderer == RenderMode.OPENGL,
          isLowestRam = true,
          icon = Icons.Filled.Memory,
          onClick = { onRenderModeChange(RenderMode.OPENGL) },
        )

        RendererOptionCard(
          mode = RenderMode.VULKAN,
          title = stringResource(R.string.renderer_vulkan_title),
          subtitleTag = stringResource(R.string.renderer_vulkan_tag),
          description = stringResource(R.string.renderer_vulkan_desc),
          selected = config.renderMode == RenderMode.VULKAN,
          isRecommended = budget.recommendedRenderer == RenderMode.VULKAN,
          isLowestRam = false,
          icon = Icons.Filled.FlashOn,
          onClick = { onRenderModeChange(RenderMode.VULKAN) },
        )
      }
    }

    item {
      MemoryBudgetCard(budget = budget)
    }

    item {
      SectionHeader(
        title = stringResource(R.string.settings_host_section),
        icon = Icons.Filled.Computer,
      )
    }

    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = MaterialTheme.shapes.large,
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text(
            text = stringResource(R.string.label_host_ram),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(2048 to "2 GB", 4096 to "4 GB", 6144 to "6 GB", 8192 to "8 GB").forEach { (ram, label) ->
              StudioChoiceChip(
                label = label,
                selected = config.hostRamMb == ram,
                onClick = { onHostRamChange(ram) },
                tag = "chip_host_ram_$ram",
              )
            }
          }

          Text(
            text = stringResource(R.string.label_host_os),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HostOs.entries.forEach { os ->
              StudioChoiceChip(
                label = os.label,
                selected = config.hostOs == os,
                onClick = { onHostOsChange(os) },
                tag = "chip_host_os_${os.id}",
              )
            }
          }

          Text(
            text = stringResource(R.string.label_gpu_tier),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            GpuTier.entries.forEach { tier ->
              StudioChoiceChip(
                label = tier.label,
                selected = config.gpuTier == tier,
                onClick = { onGpuTierChange(tier) },
                tag = "chip_gpu_tier_${tier.id}",
              )
            }
          }
        }
      }
    }

    item {
      SectionHeader(
        title = stringResource(R.string.settings_emulator_section),
        icon = Icons.Filled.Tune,
      )
    }

    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = MaterialTheme.shapes.large,
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.label_guest_ram),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${config.guestRamMb} MB",
              style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
              color = MaterialTheme.colorScheme.primary,
            )
          }
          val maxGuestSlider = (config.hostRamMb - 768).coerceAtLeast(1536).toFloat()
          Slider(
            value = config.guestRamMb.toFloat().coerceIn(768f, maxGuestSlider),
            onValueChange = { raw ->
              val snapped = ((raw / 256f).roundToInt() * 256).coerceIn(768, maxGuestSlider.toInt())
              onGuestRamChange(snapped)
            },
            valueRange = 768f..maxGuestSlider,
            modifier = Modifier.testTag("slider_guest_ram"),
          )

          Text(
            text = stringResource(R.string.label_cpu_cores),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 2, 3, 4).forEach { cores ->
              StudioChoiceChip(
                label = "$cores vCPU",
                selected = config.cpuCores == cores,
                onClick = { onCpuCoresChange(cores) },
                tag = "chip_cpu_$cores",
              )
            }
          }

          Text(
            text = stringResource(R.string.label_resolution),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EmulatorResolution.entries.forEach { res ->
              StudioChoiceChip(
                label = res.label,
                selected = config.resolution == res,
                onClick = { onResolutionChange(res) },
                tag = "chip_res_${res.id}",
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = stringResource(R.string.label_dpi),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(160, 240, 320).forEach { dpi ->
                  StudioChoiceChip(
                    label = "$dpi",
                    selected = config.dpi == dpi,
                    onClick = { onDpiChange(dpi) },
                    tag = "chip_dpi_$dpi",
                  )
                }
              }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = stringResource(R.string.label_fps_cap),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 45, 60).forEach { fps ->
                  StudioChoiceChip(
                    label = "$fps FPS",
                    selected = config.fpsCap == fps,
                    onClick = { onFpsCapChange(fps) },
                    tag = "chip_fps_$fps",
                  )
                }
              }
            }
          }

          ToggleSettingRow(
            title = stringResource(R.string.toggle_zram),
            description = stringResource(R.string.toggle_zram_desc),
            checked = config.enableZram,
            onCheckedChange = onZramChange,
            tag = "switch_zram",
          )
          ToggleSettingRow(
            title = stringResource(R.string.toggle_texture_cache),
            description = stringResource(R.string.toggle_texture_cache_desc),
            checked = config.lowTextureCache,
            onCheckedChange = onLowTextureCacheChange,
            tag = "switch_texture_cache",
          )
          ToggleSettingRow(
            title = stringResource(R.string.toggle_disable_shadows),
            description = stringResource(R.string.toggle_disable_shadows_desc),
            checked = config.disableShadowsMsaa,
            onCheckedChange = onDisableShadowsChange,
            tag = "switch_disable_shadows",
          )
        }
      }
    }
  }
}

@Composable
private fun StudioChoiceChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  tag: String,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    label = {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
      )
    },
    colors = FilterChipDefaults.filterChipColors(
      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
      selectedLabelColor = MaterialTheme.colorScheme.primary,
    ),
    modifier = Modifier.testTag(tag),
  )
}

@Composable
private fun ToggleSettingRow(
  title: String,
  description: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  tag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(tag),
    )
  }
}
