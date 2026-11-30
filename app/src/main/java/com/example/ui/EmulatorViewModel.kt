package com.example.ui

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ConfigGenerator
import com.example.data.ControllerScanner
import com.example.data.SettingsRepository
import com.example.model.ConnectedInputHardware
import com.example.model.EmulatorConfig
import com.example.model.EmulatorResolution
import com.example.model.ExportFormat
import com.example.model.GamePreset
import com.example.model.GamepadProtocol
import com.example.model.GpuTier
import com.example.model.HostOs
import com.example.model.MarketControllerSpec
import com.example.model.MemoryBudget
import com.example.model.PcInputProfile
import com.example.model.RenderMode
import com.example.model.StagedGameFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EmulatorUiState(
  val config: EmulatorConfig = EmulatorConfig(),
  val memoryBudget: MemoryBudget = ConfigGenerator.analyzeMemoryBudget(EmulatorConfig()),
  val exportFormat: ExportFormat = ExportFormat.QEMU_SCRIPT,
  val generatedScript: String = ConfigGenerator.generateOutput(EmulatorConfig(), ExportFormat.QEMU_SCRIPT),
  val connectedHardware: List<ConnectedInputHardware> = emptyList(),
  val stagedGames: List<StagedGameFile> = emptyList(),
  val gameSearchQuery: String = "",
  val gameImportScript: String = ConfigGenerator.generateGameImportCommands(emptyList(), HostOs.WINDOWS_LITE),
  val isLoaded: Boolean = false,
)

class EmulatorViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = SettingsRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(EmulatorUiState())
  val uiState: StateFlow<EmulatorUiState> = _uiState.asStateFlow()

  init {
    rescanConnectedHardware()
    viewModelScope.launch {
      repository.configFlow.collect { savedConfig ->
        _uiState.update { state ->
          state.copy(
            config = savedConfig,
            memoryBudget = ConfigGenerator.analyzeMemoryBudget(savedConfig),
            generatedScript = ConfigGenerator.generateOutput(savedConfig, state.exportFormat),
            gameImportScript = ConfigGenerator.generateGameImportCommands(state.stagedGames, savedConfig.hostOs),
            isLoaded = true,
          )
        }
      }
    }
  }

  private fun updateConfig(transform: (EmulatorConfig) -> EmulatorConfig) {
    val updated = transform(_uiState.value.config)
    _uiState.update { state ->
      state.copy(
        config = updated,
        memoryBudget = ConfigGenerator.analyzeMemoryBudget(updated),
        generatedScript = ConfigGenerator.generateOutput(updated, state.exportFormat),
        gameImportScript = ConfigGenerator.generateGameImportCommands(state.stagedGames, updated.hostOs),
      )
    }
    viewModelScope.launch {
      repository.saveConfig(updated)
    }
  }

  fun setPrioritizeLowConsumption(enabled: Boolean) {
    updateConfig { current ->
      if (enabled) {
        ConfigGenerator.applyLowConsumptionPolicy(current)
      } else {
        current.copy(prioritizeLowConsumption = false)
      }
    }
  }

  fun activateLowPowerMode() {
    updateConfig { current ->
      ConfigGenerator.applyLowConsumptionPolicy(current)
    }
  }

  fun setRenderMode(mode: RenderMode) {
    updateConfig { current ->
      current.copy(
        renderMode = mode,
        selectedPresetId = "custom",
      )
    }
  }

  fun setHostRamMb(ramMb: Int) {
    updateConfig { current ->
      val next = current.copy(hostRamMb = ramMb, selectedPresetId = "custom")
      if (next.prioritizeLowConsumption) ConfigGenerator.applyLowConsumptionPolicy(next) else next
    }
  }

  fun setHostOs(os: HostOs) {
    updateConfig { current ->
      val next = current.copy(hostOs = os, selectedPresetId = "custom")
      if (next.prioritizeLowConsumption) ConfigGenerator.applyLowConsumptionPolicy(next) else next
    }
  }

  fun setGpuTier(tier: GpuTier) {
    updateConfig { current ->
      val next = current.copy(gpuTier = tier, selectedPresetId = "custom")
      if (next.prioritizeLowConsumption) ConfigGenerator.applyLowConsumptionPolicy(next) else next
    }
  }

  fun setGuestRamMb(ramMb: Int) {
    updateConfig { it.copy(guestRamMb = ramMb, selectedPresetId = "custom") }
  }

  fun setCpuCores(cores: Int) {
    updateConfig { it.copy(cpuCores = cores, selectedPresetId = "custom") }
  }

  fun setResolution(resolution: EmulatorResolution) {
    updateConfig { it.copy(resolution = resolution, selectedPresetId = "custom") }
  }

  fun setDpi(dpi: Int) {
    updateConfig { it.copy(dpi = dpi, selectedPresetId = "custom") }
  }

  fun setFpsCap(fps: Int) {
    updateConfig { it.copy(fpsCap = fps, selectedPresetId = "custom") }
  }

  fun setEnableZram(enabled: Boolean) {
    updateConfig { it.copy(enableZram = enabled, selectedPresetId = "custom") }
  }

  fun setLowTextureCache(enabled: Boolean) {
    updateConfig { it.copy(lowTextureCache = enabled, selectedPresetId = "custom") }
  }

  fun setDisableShadowsMsaa(enabled: Boolean) {
    updateConfig { it.copy(disableShadowsMsaa = enabled, selectedPresetId = "custom") }
  }

  fun applyPreset(preset: GamePreset) {
    updateConfig { current ->
      current.copy(
        renderMode = preset.renderMode,
        guestRamMb = preset.guestRamMb,
        cpuCores = preset.cpuCores,
        resolution = preset.resolution,
        dpi = preset.dpi,
        fpsCap = preset.fpsCap,
        enableZram = preset.enableZram,
        lowTextureCache = preset.lowTextureCache,
        disableShadowsMsaa = preset.disableShadowsMsaa,
        prioritizeLowConsumption = preset.id != "vulkan_boost",
        selectedPresetId = preset.id,
      )
    }
  }

  fun setExportFormat(format: ExportFormat) {
    _uiState.update { state ->
      state.copy(
        exportFormat = format,
        generatedScript = ConfigGenerator.generateOutput(state.config, format),
      )
    }
  }

  fun setPcInputProfile(profile: PcInputProfile) {
    updateConfig { it.copy(pcInputProfile = profile) }
  }

  fun setMouseSensitivity(sensitivity: Float) {
    updateConfig { it.copy(mouseSensitivity = sensitivity.coerceIn(0.5f, 2.0f)) }
  }

  fun setSmartCursorLock(locked: Boolean) {
    updateConfig { it.copy(smartCursorLock = locked) }
  }

  fun selectMarketController(spec: MarketControllerSpec) {
    updateConfig {
      it.copy(
        selectedControllerId = spec.id,
        gamepadProtocol = spec.recommendedProtocol,
      )
    }
  }

  fun setGamepadProtocol(protocol: GamepadProtocol) {
    updateConfig { it.copy(gamepadProtocol = protocol) }
  }

  fun rescanConnectedHardware() {
    val scanned = runCatching { ControllerScanner.scanConnectedDevices() }.getOrDefault(emptyList())
    _uiState.update { it.copy(connectedHardware = scanned) }
  }

  fun setGameSearchQuery(query: String) {
    _uiState.update { it.copy(gameSearchQuery = query) }
  }

  fun addPickedGameUris(uris: List<Uri>) {
    if (uris.isEmpty()) return
    val resolver = getApplication<Application>().contentResolver
    val newItems = uris.mapNotNull { uri ->
      val uriStr = uri.toString()
      var displayName = uri.lastPathSegment ?: "jogo.apk"
      var sizeBytes = 0L
      runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
          if (cursor.moveToFirst()) {
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
              displayName = cursor.getString(nameIdx)
            }
            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
              sizeBytes = cursor.getLong(sizeIdx)
            }
          }
        }
      }
      val ext = displayName.substringAfterLast('.', "APK").uppercase()
      StagedGameFile(
        id = uriStr,
        displayName = displayName,
        extension = ext,
        sizeBytes = sizeBytes,
        uriString = uriStr,
      )
    }

    _uiState.update { state ->
      val merged = (state.stagedGames + newItems).distinctBy { it.id }
      state.copy(
        stagedGames = merged,
        gameImportScript = ConfigGenerator.generateGameImportCommands(merged, state.config.hostOs),
      )
    }
  }

  fun removeStagedGame(id: String) {
    _uiState.update { state ->
      val filtered = state.stagedGames.filterNot { it.id == id }
      state.copy(
        stagedGames = filtered,
        gameImportScript = ConfigGenerator.generateGameImportCommands(filtered, state.config.hostOs),
      )
    }
  }
}
