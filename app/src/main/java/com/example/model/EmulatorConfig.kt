package com.example.model

enum class RenderMode(
  val id: String,
  val shortLabel: String,
  val ramImpactLabel: String,
  val cpuImpactLabel: String,
  val gpuRequirementLabel: String,
  val baseOverheadMb: Int,
) {
  SOFTWARE(
    id = "software",
    shortLabel = "Software",
    ramImpactLabel = "RAM Baixa",
    cpuImpactLabel = "CPU Alta",
    gpuRequirementLabel = "Sem GPU",
    baseOverheadMb = 140,
  ),
  OPENGL(
    id = "opengl",
    shortLabel = "OpenGL ES",
    ramImpactLabel = "RAM Mínima",
    cpuImpactLabel = "CPU Média",
    gpuRequirementLabel = "GPU Básica",
    baseOverheadMb = 190,
  ),
  VULKAN(
    id = "vulkan",
    shortLabel = "Vulkan",
    ramImpactLabel = "RAM Média",
    cpuImpactLabel = "CPU Mínima",
    gpuRequirementLabel = "Vulkan 1.1+",
    baseOverheadMb = 220,
  );

  companion object {
    fun fromId(id: String?): RenderMode =
      entries.firstOrNull { it.id == id } ?: OPENGL
  }
}

enum class HostOs(
  val id: String,
  val label: String,
  val baseRamReserveMb: Int,
) {
  LINUX_WAYDROID("linux", "Linux Leve", 780),
  WINDOWS_LITE("windows", "Windows 10/11", 1550);

  companion object {
    fun fromId(id: String?): HostOs =
      entries.firstOrNull { it.id == id } ?: WINDOWS_LITE
  }
}

enum class GpuTier(
  val id: String,
  val label: String,
) {
  NO_GPU_VM("no_gpu", "Sem GPU / VM"),
  INTEGRATED_OLD("igpu_old", "Integrada Antiga"),
  INTEGRATED_MODERN("igpu_modern", "Integrada Atual"),
  DEDICATED("dedicated", "GPU Dedicada");

  companion object {
    fun fromId(id: String?): GpuTier =
      entries.firstOrNull { it.id == id } ?: INTEGRATED_OLD
  }
}

enum class EmulatorResolution(
  val id: String,
  val label: String,
  val width: Int,
  val height: Int,
  val vramExtraMb: Int,
) {
  QHD_540P("540p", "960×540", 960, 540, 0),
  HD_720P("720p", "1280×720", 1280, 720, 40),
  HD_PLUS_900P("900p", "1600×900", 1600, 900, 95);

  companion object {
    fun fromId(id: String?): EmulatorResolution =
      entries.firstOrNull { it.id == id } ?: HD_720P
  }
}

enum class ExportFormat(
  val id: String,
  val label: String,
  val fileName: String,
  val mimeType: String,
) {
  QEMU_SCRIPT("qemu", "QEMU / x86", "launch_liteemu.sh", "text/x-shellscript"),
  WAYDROID_CFG("waydroid", "Waydroid", "waydroid_lite.cfg", "text/plain"),
  GENERIC_INI("ini", "Perfil .INI", "liteemu_profile.ini", "text/plain"),
}

enum class PcInputProfile(
  val id: String,
  val title: String,
  val mappingSummary: String,
  val configValue: String,
) {
  WASD_SHOOTER(
    id = "wasd_shooter",
    title = "WASD + Mira Mouse",
    mappingSummary = "W/A/S/D mover • Mouse mirar • Esq. atirar • Espaço pular • R recarregar",
    configValue = "wasd_mouse_aim",
  ),
  MOBA_SKILL(
    id = "moba_skill",
    title = "WASD + Habilidades 1-4",
    mappingSummary = "W/A/S/D mover • Q/E/R/F e 1-4 skills • Clique direito atacar",
    configValue = "wasd_moba_skills",
  ),
  ARROW_CASUAL(
    id = "arrow_casual",
    title = "Setas + Teclas Ação",
    mappingSummary = "Setas direcionais • Z/X/C ações • Espaço confirmar • Esc pausar",
    configValue = "arrows_arcade",
  );

  companion object {
    fun fromId(id: String?): PcInputProfile =
      entries.firstOrNull { it.id == id } ?: WASD_SHOOTER
  }
}

enum class GamepadProtocol(
  val id: String,
  val label: String,
  val flagValue: String,
) {
  XINPUT("xinput", "XInput (Xbox)", "xinput"),
  HID_ANDROID("hid", "HID Nativo Android", "android_hid"),
  DIRECT_INPUT("dinput", "DirectInput (Legado)", "dinput");

  companion object {
    fun fromId(id: String?): GamepadProtocol =
      entries.firstOrNull { it.id == id } ?: XINPUT
  }
}

data class MarketControllerSpec(
  val id: String,
  val name: String,
  val brand: String,
  val connection: String,
  val recommendedProtocol: GamepadProtocol,
  val compatibilityNote: String,
)

val MarketControllers: List<MarketControllerSpec> = listOf(
  MarketControllerSpec(
    id = "xbox_wireless",
    name = "Xbox Wireless (Series S|X / One)",
    brand = "Microsoft",
    connection = "Bluetooth / USB-C",
    recommendedProtocol = GamepadProtocol.XINPUT,
    compatibilityNote = "Compatibilidade nativa Plug & Play no Android e Windows.",
  ),
  MarketControllerSpec(
    id = "dualsense_ps",
    name = "PlayStation DualSense / DualShock 4",
    brand = "Sony",
    connection = "Bluetooth / USB-C",
    recommendedProtocol = GamepadProtocol.HID_ANDROID,
    compatibilityNote = "Reconhecido nativamente no Android 10+; ótimo em HID.",
  ),
  MarketControllerSpec(
    id = "8bitdo_pro2",
    name = "8BitDo Pro 2 / Ultimate C",
    brand = "8BitDo",
    connection = "Bluetooth / 2.4GHz / USB",
    recommendedProtocol = GamepadProtocol.XINPUT,
    compatibilityNote = "Chave seletora X-Input / D-Input ideal para emuladores.",
  ),
  MarketControllerSpec(
    id = "gamesir_g8",
    name = "GameSir G8 / X2 Pro / T4 Nova",
    brand = "GameSir",
    connection = "USB-C / Bluetooth / Dongle",
    recommendedProtocol = GamepadProtocol.HID_ANDROID,
    compatibilityNote = "Baixa latência com mapeamento direto para jogos mobile.",
  ),
  MarketControllerSpec(
    id = "logitech_f310",
    name = "Logitech F310 / F710",
    brand = "Logitech",
    connection = "USB / Receptor 2.4GHz",
    recommendedProtocol = GamepadProtocol.XINPUT,
    compatibilityNote = "Opção econômica muito estável em PCs antigos com 4 GB RAM.",
  ),
  MarketControllerSpec(
    id = "ipega_generic",
    name = "Ípega PG-9076 / Genérico USB",
    brand = "Multi-marca",
    connection = "Bluetooth / USB",
    recommendedProtocol = GamepadProtocol.DIRECT_INPUT,
    compatibilityNote = "Compatível via modo HID ou DirectInput em controles clássicos.",
  ),
)

data class ConnectedInputHardware(
  val deviceId: Int,
  val name: String,
  val isGamepad: Boolean,
  val isKeyboard: Boolean,
  val vendorProduct: String,
)

data class StagedGameFile(
  val id: String,
  val displayName: String,
  val extension: String,
  val sizeBytes: Long,
  val uriString: String,
)

enum class SafetyLevel {
  OPTIMAL,
  BALANCED,
  CRITICAL_RISK,
}

data class MemoryBudget(
  val totalHostRamMb: Int,
  val hostOsMb: Int,
  val guestRamMb: Int,
  val vramAndOverheadMb: Int,
  val freeHeadroomMb: Int,
  val safetyLevel: SafetyLevel,
  val recommendedRenderer: RenderMode,
)

data class GamePreset(
  val id: String,
  val title: String,
  val subtitle: String,
  val badge: String,
  val renderMode: RenderMode,
  val guestRamMb: Int,
  val cpuCores: Int,
  val resolution: EmulatorResolution,
  val dpi: Int,
  val fpsCap: Int,
  val enableZram: Boolean,
  val lowTextureCache: Boolean,
  val disableShadowsMsaa: Boolean,
)

data class EmulatorConfig(
  val hostRamMb: Int = 4096,
  val hostOs: HostOs = HostOs.WINDOWS_LITE,
  val gpuTier: GpuTier = GpuTier.INTEGRATED_OLD,
  val prioritizeLowConsumption: Boolean = true,
  val renderMode: RenderMode = RenderMode.OPENGL,
  val guestRamMb: Int = 1792,
  val cpuCores: Int = 2,
  val resolution: EmulatorResolution = EmulatorResolution.HD_720P,
  val dpi: Int = 240,
  val fpsCap: Int = 45,
  val enableZram: Boolean = true,
  val lowTextureCache: Boolean = true,
  val disableShadowsMsaa: Boolean = true,
  val selectedPresetId: String = "balanced_4gb",
  val pcInputProfile: PcInputProfile = PcInputProfile.WASD_SHOOTER,
  val mouseSensitivity: Float = 1.0f,
  val smartCursorLock: Boolean = true,
  val selectedControllerId: String = "xbox_wireless",
  val gamepadProtocol: GamepadProtocol = GamepadProtocol.XINPUT,
)

val BuiltInPresets: List<GamePreset> = listOf(
  GamePreset(
    id = "ultra_light",
    title = "Ultra Leve (2D / Casual)",
    subtitle = "Máxima economia para PCs de 2–4 GB sem travar",
    badge = "1.5 GB RAM",
    renderMode = RenderMode.OPENGL,
    guestRamMb = 1536,
    cpuCores = 2,
    resolution = EmulatorResolution.QHD_540P,
    dpi = 160,
    fpsCap = 30,
    enableZram = true,
    lowTextureCache = true,
    disableShadowsMsaa = true,
  ),
  GamePreset(
    id = "balanced_4gb",
    title = "Equilibrado 4 GB (MOBA / Ação)",
    subtitle = "Melhor relação fluidez × nitidez em HD 720p",
    badge = "4 GB Ideal",
    renderMode = RenderMode.OPENGL,
    guestRamMb = 1792,
    cpuCores = 2,
    resolution = EmulatorResolution.HD_720P,
    dpi = 240,
    fpsCap = 45,
    enableZram = true,
    lowTextureCache = true,
    disableShadowsMsaa = true,
  ),
  GamePreset(
    id = "software_safe",
    title = "Modo Software (Sem GPU)",
    subtitle = "Renderização por CPU para placas sem OpenGL/Vulkan",
    badge = "SwiftShader",
    renderMode = RenderMode.SOFTWARE,
    guestRamMb = 1536,
    cpuCores = 2,
    resolution = EmulatorResolution.QHD_540P,
    dpi = 160,
    fpsCap = 30,
    enableZram = true,
    lowTextureCache = true,
    disableShadowsMsaa = true,
  ),
  GamePreset(
    id = "vulkan_boost",
    title = "Vulkan Baixo Overhead",
    subtitle = "Menos uso de CPU em GPUs com suporte Vulkan 1.1+",
    badge = "60 FPS",
    renderMode = RenderMode.VULKAN,
    guestRamMb = 2048,
    cpuCores = 4,
    resolution = EmulatorResolution.HD_720P,
    dpi = 240,
    fpsCap = 60,
    enableZram = true,
    lowTextureCache = true,
    disableShadowsMsaa = true,
  ),
)
