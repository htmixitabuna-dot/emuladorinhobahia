package com.example.data

import com.example.model.EmulatorConfig
import com.example.model.EmulatorResolution
import com.example.model.ExportFormat
import com.example.model.GpuTier
import com.example.model.HostOs
import com.example.model.MemoryBudget
import com.example.model.RenderMode
import com.example.model.SafetyLevel
import com.example.model.StagedGameFile
import java.util.Locale

object ConfigGenerator {

  fun recommendedRendererFor(gpuTier: GpuTier): RenderMode =
    when (gpuTier) {
      GpuTier.NO_GPU_VM -> RenderMode.SOFTWARE
      GpuTier.INTEGRATED_OLD -> RenderMode.OPENGL
      GpuTier.INTEGRATED_MODERN, GpuTier.DEDICATED -> RenderMode.VULKAN
    }

  fun applyLowConsumptionPolicy(config: EmulatorConfig): EmulatorConfig {
    val bestRenderer = recommendedRendererFor(config.gpuTier)
    val safeGuestRam = when {
      config.hostRamMb <= 2048 -> 1024
      config.hostRamMb <= 4096 && config.hostOs == HostOs.WINDOWS_LITE -> 1792
      config.hostRamMb <= 4096 -> 2048
      else -> config.guestRamMb.coerceAtMost(3072)
    }
    val safeResolution =
      if (config.hostRamMb <= 4096 && config.resolution == EmulatorResolution.HD_PLUS_900P) {
        EmulatorResolution.HD_720P
      } else {
        config.resolution
      }
    val safeFps =
      if (bestRenderer == RenderMode.SOFTWARE && config.fpsCap > 30) 30
      else config.fpsCap.coerceAtMost(45)

    return config.copy(
      prioritizeLowConsumption = true,
      renderMode = bestRenderer,
      guestRamMb = safeGuestRam,
      resolution = safeResolution,
      fpsCap = safeFps,
      enableZram = true,
      lowTextureCache = true,
      disableShadowsMsaa = true,
      selectedPresetId = "custom_eco",
    )
  }

  fun analyzeMemoryBudget(config: EmulatorConfig): MemoryBudget {
    val hostOsMb = config.hostOs.baseRamReserveMb
    val textureDiscount = if (config.lowTextureCache) 55 else 0
    val vramOverhead = (config.renderMode.baseOverheadMb + config.resolution.vramExtraMb - textureDiscount)
      .coerceAtLeast(80)
    val usedTotal = hostOsMb + config.guestRamMb + vramOverhead
    val freeHeadroom = config.hostRamMb - usedTotal

    val safety = when {
      freeHeadroom >= 500 -> SafetyLevel.OPTIMAL
      freeHeadroom >= 150 -> SafetyLevel.BALANCED
      else -> SafetyLevel.CRITICAL_RISK
    }

    return MemoryBudget(
      totalHostRamMb = config.hostRamMb,
      hostOsMb = hostOsMb,
      guestRamMb = config.guestRamMb,
      vramAndOverheadMb = vramOverhead,
      freeHeadroomMb = freeHeadroom,
      safetyLevel = safety,
      recommendedRenderer = recommendedRendererFor(config.gpuTier),
    )
  }

  fun generateOutput(config: EmulatorConfig, format: ExportFormat): String =
    when (format) {
      ExportFormat.QEMU_SCRIPT -> buildQemuScript(config)
      ExportFormat.WAYDROID_CFG -> buildWaydroidConfig(config)
      ExportFormat.GENERIC_INI -> buildGenericIni(config)
    }

  fun generateGameImportCommands(
    games: List<StagedGameFile>,
    hostOs: HostOs,
  ): String {
    if (games.isEmpty()) {
      return "# Adicione arquivos .apk ou .xapk para gerar os comandos de instalação."
    }
    val header = if (hostOs == HostOs.LINUX_WAYDROID) {
      "#!/usr/bin/env bash\n# Importar jogos selecionados para Waydroid / ADB\n"
    } else {
      "@echo off\nREM Importar jogos selecionados no PC para o emulador Android via ADB\n"
    }
    val lines = games.joinToString("\n") { game ->
      val safeName = game.displayName.replace("\"", "")
      when (game.extension.uppercase(Locale.ROOT)) {
        "APK" -> if (hostOs == HostOs.LINUX_WAYDROID) {
          "waydroid app install \"$safeName\" || adb install -r \"$safeName\""
        } else {
          "adb install -r \"$safeName\""
        }
        "XAPK", "ZIP" -> "# Extraia $safeName e instale o APK base + OBB:\nadb push \"$safeName\" /sdcard/Download/"
        "OBB" -> "adb push \"$safeName\" /sdcard/Android/obb/"
        else -> "adb push \"$safeName\" /sdcard/Download/"
      }
    }
    return "$header\n$lines"
  }

  private fun buildQemuScript(config: EmulatorConfig): String {
    val gpuFlag = when (config.renderMode) {
      RenderMode.SOFTWARE -> "-vga std -display sdl,gl=off -append \"androidboot.hardware=x86_64 ro.hardware.egl=swiftshader\""
      RenderMode.OPENGL -> "-device virtio-vga-gl -display sdl,gl=on -append \"androidboot.hardware=x86_64 ro.hardware.egl=mesa\""
      RenderMode.VULKAN -> "-device virtio-gpu-gl-pci,vulkan=on -display sdl,gl=on -append \"androidboot.hardware=x86_64 ro.hardware.vulkan=host\""
    }
    val kvmFlag = if (config.hostOs == HostOs.LINUX_WAYDROID) "-enable-kvm" else "-accel whpx,kernel-irqchip=off"
    val zramNote = if (config.enableZram) "# ZRAM ativo no guest (512M zstd)" else "# ZRAM desativado"
    val inputDeviceFlag = if (config.smartCursorLock) "-usb -device usb-tablet -device usb-kbd" else "-usb -device usb-mouse -device usb-kbd"

    return """
      |#!/usr/bin/env bash
      |# LiteEmu Studio — Perfil PC Limitado (${config.hostRamMb} MB RAM)
      |$zramNote
      |# Renderizador: ${config.renderMode.shortLabel} | Menor Consumo: ${if (config.prioritizeLowConsumption) "ATIVO" else "MANUAL"}
      |# Controles PC: ${config.pcInputProfile.configValue} | Gamepad: ${config.selectedControllerId} (${config.gamepadProtocol.flagValue})
      |
      |qemu-system-x86_64 \
      |  $kvmFlag \
      |  -cpu host,threads=1 \
      |  -smp ${config.cpuCores} \
      |  -m ${config.guestRamMb}M \
      |  -device virtio-balloon \
      |  -device ES1370 \
      |  -nic user,model=virtio-net-pci \
      |  $gpuFlag \
      |  $inputDeviceFlag \
      |  -drive file=android_lite.qcow2,if=virtio,cache=writeback,discard=unmap
    """.trimMargin()
  }

  private fun buildWaydroidConfig(config: EmulatorConfig): String {
    val eglProp = when (config.renderMode) {
      RenderMode.SOFTWARE -> "ro.hardware.egl=swiftshader\nro.hardware.gralloc=default"
      RenderMode.OPENGL -> "ro.hardware.egl=mesa\nro.hardware.gralloc=gbm"
      RenderMode.VULKAN -> "ro.hardware.egl=mesa\nro.hardware.gralloc=gbm\nro.hardware.vulkan=auto"
    }
    val texSize = if (config.lowTextureCache) "128m" else "256m"
    val hwuiEffects = if (config.disableShadowsMsaa) "false" else "true"

    return """
      |# /var/lib/waydroid/waydroid_base.prop
      |# Gerado por LiteEmu Studio (${config.hostRamMb} MB PC)
      |
      |persist.waydroid.width=${config.resolution.width}
      |persist.waydroid.height=${config.resolution.height}
      |ro.sf.lcd_density=${config.dpi}
      |
      |# Pipeline Gráfico (${config.renderMode.shortLabel})
      |$eglProp
      |debug.hwui.renderer=${if (config.renderMode == RenderMode.VULKAN) "skiavk" else "skiagl"}
      |debug.hwui.render_dirty_regions=false
      |ro.hwui.texture_cache_size=$texSize
      |persist.sys.ui.hw=$hwuiEffects
      |
      |# Controles PC & Gamepad (${config.gamepadProtocol.flagValue})
      |persist.waydroid.multi_windows=false
      |persist.waydroid.cursor_on_subsurface=${config.smartCursorLock}
      |ro.input.keymap_profile=${config.pcInputProfile.configValue}
      |
      |# Economia de Memória & FPS
      |debug.egl.swapinterval=${if (config.fpsCap <= 30) "2" else "1"}
      |ro.config.zram=${config.enableZram}
      |dalvik.vm.heapgrowthlimit=${if (config.guestRamMb <= 1792) "192m" else "256m"}
    """.trimMargin()
  }

  private fun buildGenericIni(config: EmulatorConfig): String {
    val renderValue = when (config.renderMode) {
      RenderMode.SOFTWARE -> "software_swiftshader"
      RenderMode.OPENGL -> "hardware_opengl_es"
      RenderMode.VULKAN -> "hardware_vulkan"
    }
    val sensFormatted = String.format(Locale.US, "%.2f", config.mouseSensitivity)
    return """
      |[System]
      |pc_total_ram_mb=${config.hostRamMb}
      |host_os=${config.hostOs.id}
      |low_consumption_priority=${config.prioritizeLowConsumption}
      |guest_ram_mb=${config.guestRamMb}
      |cpu_cores=${config.cpuCores}
      |zram_compression=${config.enableZram}
      |
      |[Graphics]
      |render_mode=$renderValue
      |resolution_width=${config.resolution.width}
      |resolution_height=${config.resolution.height}
      |density_dpi=${config.dpi}
      |fps_cap=${config.fpsCap}
      |low_texture_cache=${config.lowTextureCache}
      |disable_shadows_msaa=${config.disableShadowsMsaa}
      |
      |[Controls]
      |pc_input_profile=${config.pcInputProfile.configValue}
      |mouse_sensitivity=$sensFormatted
      |smart_cursor_lock=${config.smartCursorLock}
      |controller_preset=${config.selectedControllerId}
      |gamepad_protocol=${config.gamepadProtocol.flagValue}
    """.trimMargin()
  }
}
