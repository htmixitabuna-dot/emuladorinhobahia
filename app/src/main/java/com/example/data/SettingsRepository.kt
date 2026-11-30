package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.EmulatorConfig
import com.example.model.EmulatorResolution
import com.example.model.GamepadProtocol
import com.example.model.GpuTier
import com.example.model.HostOs
import com.example.model.PcInputProfile
import com.example.model.RenderMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "liteemu_settings")

class SettingsRepository(private val context: Context) {

  private object Keys {
    val HOST_RAM_MB = intPreferencesKey("host_ram_mb")
    val HOST_OS = stringPreferencesKey("host_os")
    val GPU_TIER = stringPreferencesKey("gpu_tier")
    val PRIORITIZE_LOW_CONSUMPTION = booleanPreferencesKey("prioritize_low_consumption")
    val RENDER_MODE = stringPreferencesKey("render_mode")
    val GUEST_RAM_MB = intPreferencesKey("guest_ram_mb")
    val CPU_CORES = intPreferencesKey("cpu_cores")
    val RESOLUTION = stringPreferencesKey("resolution")
    val DPI = intPreferencesKey("dpi")
    val FPS_CAP = intPreferencesKey("fps_cap")
    val ENABLE_ZRAM = booleanPreferencesKey("enable_zram")
    val LOW_TEXTURE_CACHE = booleanPreferencesKey("low_texture_cache")
    val DISABLE_SHADOWS_MSAA = booleanPreferencesKey("disable_shadows_msaa")
    val SELECTED_PRESET_ID = stringPreferencesKey("selected_preset_id")
    val PC_INPUT_PROFILE = stringPreferencesKey("pc_input_profile")
    val MOUSE_SENSITIVITY = floatPreferencesKey("mouse_sensitivity")
    val SMART_CURSOR_LOCK = booleanPreferencesKey("smart_cursor_lock")
    val SELECTED_CONTROLLER_ID = stringPreferencesKey("selected_controller_id")
    val GAMEPAD_PROTOCOL = stringPreferencesKey("gamepad_protocol")
  }

  val configFlow: Flow<EmulatorConfig> = context.dataStore.data.map { prefs ->
    EmulatorConfig(
      hostRamMb = prefs[Keys.HOST_RAM_MB] ?: 4096,
      hostOs = HostOs.fromId(prefs[Keys.HOST_OS]),
      gpuTier = GpuTier.fromId(prefs[Keys.GPU_TIER]),
      prioritizeLowConsumption = prefs[Keys.PRIORITIZE_LOW_CONSUMPTION] ?: true,
      renderMode = RenderMode.fromId(prefs[Keys.RENDER_MODE]),
      guestRamMb = prefs[Keys.GUEST_RAM_MB] ?: 1792,
      cpuCores = prefs[Keys.CPU_CORES] ?: 2,
      resolution = EmulatorResolution.fromId(prefs[Keys.RESOLUTION]),
      dpi = prefs[Keys.DPI] ?: 240,
      fpsCap = prefs[Keys.FPS_CAP] ?: 45,
      enableZram = prefs[Keys.ENABLE_ZRAM] ?: true,
      lowTextureCache = prefs[Keys.LOW_TEXTURE_CACHE] ?: true,
      disableShadowsMsaa = prefs[Keys.DISABLE_SHADOWS_MSAA] ?: true,
      selectedPresetId = prefs[Keys.SELECTED_PRESET_ID] ?: "balanced_4gb",
      pcInputProfile = PcInputProfile.fromId(prefs[Keys.PC_INPUT_PROFILE]),
      mouseSensitivity = prefs[Keys.MOUSE_SENSITIVITY] ?: 1.0f,
      smartCursorLock = prefs[Keys.SMART_CURSOR_LOCK] ?: true,
      selectedControllerId = prefs[Keys.SELECTED_CONTROLLER_ID] ?: "xbox_wireless",
      gamepadProtocol = GamepadProtocol.fromId(prefs[Keys.GAMEPAD_PROTOCOL]),
    )
  }

  suspend fun saveConfig(config: EmulatorConfig) {
    context.dataStore.edit { prefs ->
      prefs[Keys.HOST_RAM_MB] = config.hostRamMb
      prefs[Keys.HOST_OS] = config.hostOs.id
      prefs[Keys.GPU_TIER] = config.gpuTier.id
      prefs[Keys.PRIORITIZE_LOW_CONSUMPTION] = config.prioritizeLowConsumption
      prefs[Keys.RENDER_MODE] = config.renderMode.id
      prefs[Keys.GUEST_RAM_MB] = config.guestRamMb
      prefs[Keys.CPU_CORES] = config.cpuCores
      prefs[Keys.RESOLUTION] = config.resolution.id
      prefs[Keys.DPI] = config.dpi
      prefs[Keys.FPS_CAP] = config.fpsCap
      prefs[Keys.ENABLE_ZRAM] = config.enableZram
      prefs[Keys.LOW_TEXTURE_CACHE] = config.lowTextureCache
      prefs[Keys.DISABLE_SHADOWS_MSAA] = config.disableShadowsMsaa
      prefs[Keys.SELECTED_PRESET_ID] = config.selectedPresetId
      prefs[Keys.PC_INPUT_PROFILE] = config.pcInputProfile.id
      prefs[Keys.MOUSE_SENSITIVITY] = config.mouseSensitivity
      prefs[Keys.SMART_CURSOR_LOCK] = config.smartCursorLock
      prefs[Keys.SELECTED_CONTROLLER_ID] = config.selectedControllerId
      prefs[Keys.GAMEPAD_PROTOCOL] = config.gamepadProtocol.id
    }
  }
}
