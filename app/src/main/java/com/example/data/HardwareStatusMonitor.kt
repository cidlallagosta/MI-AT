package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock
import android.view.KeyEvent
import androidx.core.content.ContextCompat
import com.example.model.BtDeviceItem
import com.example.model.DeviceTelemetry
import com.example.model.UsbDeviceItem

class HardwareStatusMonitor(
    private val context: Context,
    private val onExternalDeviceSignal: (source: String, detail: String) -> Unit,
) {
    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
    private val wifiManager =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private var receiversRegistered = false

    private val hardwareReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            when (action) {
                BluetoothDevice.ACTION_ACL_CONNECTED -> {
                    val deviceName = extractBtDeviceName(intent)
                    onExternalDeviceSignal(
                        "Bluetooth",
                        "Conexión BT detectada ($deviceName). Auto-inicio bloqueado."
                    )
                }
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                    val deviceName = extractBtDeviceName(intent)
                    onExternalDeviceSignal(
                        "Bluetooth",
                        "Dispositivo BT desconectado ($deviceName)."
                    )
                }
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    onExternalDeviceSignal("Bluetooth", "Estado de Bluetooth actualizado.")
                }
                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    onExternalDeviceSignal(
                        "USB",
                        "Cable/dispositivo USB detectado. Activación omitida (solo manual)."
                    )
                }
                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    onExternalDeviceSignal("USB", "Dispositivo USB desconectado.")
                }
            }
        }
    }

    fun startListening() {
        if (receiversRegistered) return
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        runCatching {
            ContextCompat.registerReceiver(
                context,
                hardwareReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED,
            )
            receiversRegistered = true
        }
    }

    fun stopListening() {
        if (!receiversRegistered) return
        runCatching {
            context.unregisterReceiver(hardwareReceiver)
        }
        receiversRegistered = false
    }

    fun hasBluetoothConnectPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun readTelemetry(selectedBtAddress: String): DeviceTelemetry {
        val hasBtPerm = hasBluetoothConnectPermission()
        val adapter = bluetoothManager?.adapter

        val btEnabled = runCatching { adapter?.isEnabled == true }.getOrDefault(false)
        val btAdapterName = if (adapter == null) {
            "No disponible"
        } else if (!hasBtPerm) {
            "Permiso requerido"
        } else {
            runCatching { adapter.name?.takeIf { it.isNotBlank() } ?: "Terminal Android" }
                .getOrDefault("Terminal Android")
        }

        val bondedDevices: List<BtDeviceItem> = if (adapter != null && hasBtPerm) {
            runCatching {
                adapter.bondedDevices.orEmpty()
                    .map { device ->
                        val name = runCatching { device.name }.getOrNull()
                            ?.takeIf { it.isNotBlank() } ?: "Dispositivo BT"
                        val address = runCatching { device.address }.getOrDefault("")
                        BtDeviceItem(
                            name = name,
                            address = address,
                            isSelectedCar = address.isNotEmpty() && address == selectedBtAddress,
                        )
                    }
                    .sortedByDescending { it.isSelectedCar }
            }.getOrDefault(emptyList())
        } else {
            emptyList()
        }

        val usbItems = readUsbDevices()
        val wifiStatus = readWifiStatus()
        val (batteryPct, charging) = readBatteryStatus()
        val mediaVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
        val mediaMax = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15

        return DeviceTelemetry(
            btAdapterName = btAdapterName,
            btEnabled = btEnabled,
            hasBtPermission = hasBtPerm,
            bondedDevices = bondedDevices,
            connectedBtName = bondedDevices.firstOrNull { it.isSelectedCar }?.name,
            usbDevices = usbItems,
            wifiConnected = wifiStatus.connected,
            wifiBandLabel = wifiStatus.bandLabel,
            isWifi5Ghz = wifiStatus.is5Ghz,
            wifiLinkSpeedMbps = wifiStatus.linkSpeedMbps,
            wifiSignalPercent = wifiStatus.signalPercent,
            batteryPercent = batteryPct,
            isCharging = charging,
            mediaVolume = mediaVol,
            mediaMaxVolume = mediaMax.coerceAtLeast(1),
        )
    }

    private fun readUsbDevices(): List<UsbDeviceItem> {
        val list = mutableListOf<UsbDeviceItem>()
        runCatching {
            usbManager?.deviceList?.values?.forEach { dev ->
                list.add(
                    UsbDeviceItem(
                        productName = dev.productName?.takeIf { it.isNotBlank() }
                            ?: "Dispositivo USB (${dev.vendorId}:${dev.productId})",
                        vendorId = dev.vendorId,
                        productId = dev.productId,
                        isAccessory = false,
                    )
                )
            }
            usbManager?.accessoryList?.forEach { acc ->
                list.add(
                    UsbDeviceItem(
                        productName = acc.model?.takeIf { it.isNotBlank() }
                            ?: "Accesorio USB",
                        vendorId = 0,
                        productId = 0,
                        isAccessory = true,
                    )
                )
            }
        }
        return list
    }

    private data class WifiSnapshot(
        val connected: Boolean,
        val bandLabel: String,
        val is5Ghz: Boolean,
        val linkSpeedMbps: Int,
        val signalPercent: Int,
    )

    @Suppress("DEPRECATION")
    private fun readWifiStatus(): WifiSnapshot {
        val cm = connectivityManager ?: return WifiSnapshot(false, "Sin Wi-Fi", false, 0, 0)
        val activeNetwork = cm.activeNetwork
        val caps = activeNetwork?.let { cm.getNetworkCapabilities(it) }
        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        if (!isWifi) {
            return WifiSnapshot(false, "Sin Wi-Fi", false, 0, 0)
        }

        val wifiInfo: WifiInfo? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            (caps?.transportInfo as? WifiInfo) ?: runCatching { wifiManager?.connectionInfo }.getOrNull()
        } else {
            runCatching { wifiManager?.connectionInfo }.getOrNull()
        }

        val freqMhz = wifiInfo?.frequency ?: 0
        val speedMbps = wifiInfo?.linkSpeed?.coerceAtLeast(0) ?: 0
        val rssi = wifiInfo?.rssi ?: -100
        val signalPct = when {
            rssi <= -100 -> 10
            rssi >= -50 -> 100
            else -> ((rssi + 100) * 2).coerceIn(10, 100)
        }
        val is5Ghz = freqMhz in 4900..5950
        val bandLabel = when {
            freqMhz in 4900..5950 -> "Wi-Fi 5 GHz"
            freqMhz in 5925..7125 -> "Wi-Fi 6 GHz"
            freqMhz in 2400..2500 -> "Wi-Fi 2.4 GHz"
            else -> "Wi-Fi conectado"
        }
        return WifiSnapshot(
            connected = true,
            bandLabel = bandLabel,
            is5Ghz = is5Ghz || freqMhz in 5925..7125,
            linkSpeedMbps = speedMbps,
            signalPercent = signalPct,
        )
    }

    private fun readBatteryStatus(): Pair<Int, Boolean> {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) (level * 100 / scale) else 0
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return percent to charging
    }

    fun setMediaVolume(volume: Int) {
        val am = audioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        am.setStreamVolume(AudioManager.STREAM_MUSIC, volume.coerceIn(0, max), 0)
    }

    fun dispatchMediaKey(keyCode: Int, targetPackage: String? = null) {
        val am = audioManager
        val eventTime = SystemClock.uptimeMillis()
        val downEvent = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0)
        val upEvent = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0)

        // 1. Standard system-wide media key dispatch (reaches active MediaSession owner)
        if (am != null) {
            runCatching {
                am.dispatchMediaKeyEvent(downEvent)
                am.dispatchMediaKeyEvent(upEvent)
            }
        }

        // 2. Targeted broadcast directly to the linked app when no NotificationListener session handled it
        if (!targetPackage.isNullOrBlank()) {
            runCatching {
                val downIntent = Intent(Intent.ACTION_MEDIA_BUTTON).apply {
                    setPackage(targetPackage)
                    putExtra(Intent.EXTRA_KEY_EVENT, downEvent)
                }
                context.sendBroadcast(downIntent)
                val upIntent = Intent(Intent.ACTION_MEDIA_BUTTON).apply {
                    setPackage(targetPackage)
                    putExtra(Intent.EXTRA_KEY_EVENT, upEvent)
                }
                context.sendBroadcast(upIntent)
            }
        }
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private fun extractBtDeviceName(intent: Intent): String {
        val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }
        return if (hasBluetoothConnectPermission() && device != null) {
            runCatching { device.name }.getOrNull()?.takeIf { it.isNotBlank() } ?: "Dispositivo BT"
        } else {
            "Dispositivo BT"
        }
    }
}
