package com.salvatorecodes.focuslauncher.data

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraMetadata
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class FlashlightState(
    val isAvailable: Boolean = false,
    val isOn: Boolean = false,
)

class FlashlightController(context: Context) {

    private val cameraManager = context.applicationContext.getSystemService(CameraManager::class.java)
    private val torchCameraId: String? = findTorchCameraId()
    private var registered = false

    private val _state = MutableStateFlow(
        FlashlightState(
            isAvailable = torchCameraId != null,
            isOn = false,
        ),
    )
    val state: StateFlow<FlashlightState> = _state.asStateFlow()

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchCameraId) {
                _state.value = _state.value.copy(
                    isAvailable = true,
                    isOn = enabled,
                )
            }
        }

        override fun onTorchModeUnavailable(cameraId: String) {
            if (cameraId == torchCameraId) {
                _state.value = _state.value.copy(isOn = false)
            }
        }
    }

    fun start() {
        if (registered || torchCameraId == null) return
        val manager = cameraManager ?: return
        runCatching {
            manager.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
            registered = true
        }
    }

    fun stop() {
        if (!registered) return
        val manager = cameraManager ?: return
        runCatching {
            manager.unregisterTorchCallback(torchCallback)
        }
        registered = false
    }

    fun toggle() {
        val manager = cameraManager ?: return
        val cameraId = torchCameraId ?: return
        val target = !_state.value.isOn
        runCatching {
            manager.setTorchMode(cameraId, target)
        }
    }

    private fun findTorchCameraId(): String? {
        val manager = cameraManager ?: return null
        val ids = runCatching { manager.cameraIdList }.getOrNull() ?: return null
        var fallbackId: String? = null
        for (id in ids) {
            val chars = runCatching { manager.getCameraCharacteristics(id) }.getOrNull() ?: continue
            val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            if (!hasFlash) continue
            val facing = chars.get(CameraCharacteristics.LENS_FACING)
            if (facing == CameraMetadata.LENS_FACING_BACK) {
                return id
            }
            if (fallbackId == null) {
                fallbackId = id
            }
        }
        return fallbackId
    }
}
