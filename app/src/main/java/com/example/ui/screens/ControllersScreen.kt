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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.model.GamepadProtocol
import com.example.model.MarketControllerSpec
import com.example.model.MarketControllers
import com.example.model.PcInputProfile
import com.example.ui.EmulatorUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioBadge
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepEmeraldContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PhosphorEmerald
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ControllersScreen(
  uiState: EmulatorUiState,
  onRescanHardware: () -> Unit,
  onPcProfileSelected: (PcInputProfile) -> Unit,
  onMouseSensitivityChange: (Float) -> Unit,
  onSmartCursorChange: (Boolean) -> Unit,
  onMarketControllerSelected: (MarketControllerSpec) -> Unit,
  onProtocolSelected: (GamepadProtocol) -> Unit,
  modifier: Modifier = Modifier,
) {
  val config = uiState.config

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    item {
      SectionHeader(
        title = stringResource(R.string.controls_title),
        subtitle = stringResource(R.string.controls_subtitle),
        icon = Icons.Filled.SportsEsports,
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
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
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
                imageVector = Icons.Filled.Usb,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = stringResource(R.string.controls_detected_section),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            OutlinedButton(
              onClick = onRescanHardware,
              modifier = Modifier.testTag("rescan_controllers_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = stringResource(R.string.controls_rescan))
            }
          }

          if (uiState.connectedHardware.isEmpty()) {
            Text(
              text = stringResource(R.string.controls_none_detected),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            uiState.connectedHardware.forEach { hw ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = hw.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = hw.vendorProduct,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                StudioBadge(
                  text = if (hw.isGamepad) "GAMEPAD" else "TECLADO",
                  containerColor = DeepEmeraldContainer,
                  contentColor = PhosphorEmerald,
                )
              }
            }
          }
        }
      }
    }

    item {
      SectionHeader(
        title = stringResource(R.string.controls_pc_section),
        icon = Icons.Filled.Keyboard,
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
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          PcInputProfile.entries.forEach { profile ->
            val selected = config.pcInputProfile == profile
            Card(
              onClick = { onPcProfileSelected(profile) },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("pc_input_profile_${profile.id}"),
              colors = CardDefaults.cardColors(
                containerColor = if (selected) DeepCyanContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant,
              ),
              border = BorderStroke(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
              ),
              shape = MaterialTheme.shapes.medium,
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = profile.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = profile.mappingSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (selected) {
                  Spacer(modifier = Modifier.width(8.dp))
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = profile.title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.controls_mouse_sens),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = String.format(Locale.US, "%.1fx", config.mouseSensitivity),
              style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Slider(
            value = config.mouseSensitivity,
            onValueChange = onMouseSensitivityChange,
            valueRange = 0.5f..2.0f,
            steps = 5,
            modifier = Modifier.testTag("slider_mouse_sensitivity"),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.controls_smart_cursor),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.controls_smart_cursor_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = config.smartCursorLock,
              onCheckedChange = onSmartCursorChange,
              modifier = Modifier.testTag("switch_smart_cursor"),
            )
          }
        }
      }
    }

    item {
      SectionHeader(
        title = stringResource(R.string.controls_market_section),
        subtitle = "Selecione seu controle físico para ajustar o protocolo no perfil exportado.",
        icon = Icons.Filled.Gamepad,
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.controls_protocol_label),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GamepadProtocol.entries.forEach { protocol ->
            FilterChip(
              selected = config.gamepadProtocol == protocol,
              onClick = { onProtocolSelected(protocol) },
              label = { Text(text = protocol.label) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.primary,
              ),
              modifier = Modifier.testTag("chip_protocol_${protocol.id}"),
            )
          }
        }
      }
    }

    items(MarketControllers, key = { it.id }) { spec ->
      val selected = config.selectedControllerId == spec.id
      Card(
        onClick = { onMarketControllerSelected(spec) },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("market_controller_${spec.id}"),
        colors = CardDefaults.cardColors(
          containerColor = if (selected) DeepCyanContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(
          width = if (selected) 1.5.dp else 1.dp,
          color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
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
                text = spec.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "${spec.brand} • ${spec.connection}",
              style = MaterialTheme.typography.labelMedium,
              color = ElectricCyan,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = spec.compatibilityNote,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            StudioBadge(
              text = spec.recommendedProtocol.label,
              containerColor = DeepEmeraldContainer,
              contentColor = PhosphorEmerald,
            )
          }
          if (selected) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = spec.name,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }
    }
  }
}
