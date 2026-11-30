package com.example.data

import android.view.InputDevice
import com.example.model.ConnectedInputHardware

object ControllerScanner {

  fun scanConnectedDevices(): List<ConnectedInputHardware> {
    val result = mutableListOf<ConnectedInputHardware>()
    val deviceIds = InputDevice.getDeviceIds()
    for (id in deviceIds) {
      val device = InputDevice.getDevice(id) ?: continue
      if (device.isVirtual) continue
      val sources = device.sources
      val isGamepad = (sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
        (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
      val isKeyboard = (sources and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD &&
        device.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC

      if (isGamepad || isKeyboard) {
        val vendorHex = device.vendorId.toString(16).padStart(4, '0')
        val productHex = device.productId.toString(16).padStart(4, '0')
        result.add(
          ConnectedInputHardware(
            deviceId = id,
            name = device.name ?: "Dispositivo #$id",
            isGamepad = isGamepad,
            isKeyboard = isKeyboard,
            vendorProduct = "VID:$vendorHex PID:$productHex",
          ),
        )
      }
    }
    return result.distinctBy { "${it.name}_${it.vendorProduct}" }
  }
}
