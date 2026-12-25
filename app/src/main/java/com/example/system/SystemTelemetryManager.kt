package com.example.system

import android.Manifest
import android.annotation.SuppressLint
import android.app.ActivityManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.Display
import androidx.core.content.ContextCompat
import com.example.model.SystemTelemetry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class SystemTelemetryManager(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val wifiManager =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val activityManager =
        context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    private val displayManager =
        context.getSystemService(DisplayManager::class.java)

    fun readSnapshot(): SystemTelemetry {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPercent = if (level >= 0 && scale > 0) ((level * 100f) / scale).roundToInt() else 0
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val (wifiConnected, wifiLabel) = readNetworkStatus()
        val (btAvailable, btEnabled, btPerm) = readBluetoothStatus()

        val maxVol = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
        val curVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
        val volPercent = ((curVol * 100f) / maxVol).roundToInt().coerceIn(0, 100)

        val canWrite = Settings.System.canWrite(context)
        val rawBrightness = try {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
        } catch (_: Exception) {
            128
        }
        val brightnessPercent = ((rawBrightness * 100f) / 255f).roundToInt().coerceIn(0, 100)

        val (totalStorage, availStorage) = readStorageBytes()
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)

        val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        display?.getRealMetrics(metrics)
        val resolution = "${metrics.widthPixels} × ${metrics.heightPixels}"
        val refreshRate = display?.refreshRate?.roundToInt() ?: 60

        val isAutoRotate = try {
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                0,
            ) == 1
        } catch (_: Exception) {
            false
        }

        val now = Date()
        val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
        val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        return SystemTelemetry(
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            isWifiConnected = wifiConnected,
            wifiLabel = wifiLabel,
            isBluetoothAvailable = btAvailable,
            isBluetoothEnabled = btEnabled,
            hasBluetoothPermission = btPerm,
            volumePercent = volPercent,
            maxVolume = maxVol,
            currentVolumeIndex = curVol,
            brightnessPercent = brightnessPercent,
            canWriteBrightness = canWrite,
            totalStorageBytes = totalStorage,
            availableStorageBytes = availStorage,
            totalRamBytes = memInfo.totalMem,
            availableRamBytes = memInfo.availMem,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            androidVersion = Build.VERSION.RELEASE ?: "Unknown",
            sdkInt = Build.VERSION.SDK_INT,
            deviceModel = Build.MODEL ?: "Android Device",
            manufacturer = Build.MANUFACTURER?.replaceFirstChar { it.uppercase() } ?: "Android",
            screenResolution = resolution,
            refreshRateHz = refreshRate,
            isAutoRotateSystemOn = isAutoRotate,
            clockTime = timeFmt.format(now),
            clockDate = dateFmt.format(now),
        )
    }

    fun setMediaVolumeFraction(fraction: Float) {
        val manager = audioManager ?: return
        val max = manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * max).roundToInt()
        try {
            manager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        } catch (_: SecurityException) {
            // Do Not Disturb or OEM policy may restrict programmatic volume change.
        }
    }

    fun setSystemBrightnessFraction(fraction: Float): Boolean {
        if (!Settings.System.canWrite(context)) return false
        val value = (fraction.coerceIn(0.05f, 1f) * 255f).roundToInt()
        return try {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
            )
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                value,
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun readNetworkStatus(): Pair<Boolean, String> {
        val cm = connectivityManager ?: return false to "Offline"
        val network = cm.activeNetwork ?: return false to "Offline"
        val caps = cm.getNetworkCapabilities(network) ?: return false to "Offline"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                val rssi = try {
                    @Suppress("DEPRECATION")
                    wifiManager?.connectionInfo?.rssi ?: -60
                } catch (_: Exception) {
                    -60
                }
                val quality = when {
                    rssi >= -55 -> "Wi-Fi • Strong"
                    rssi >= -70 -> "Wi-Fi • Good"
                    else -> "Wi-Fi • Connected"
                }
                true to quality
            }
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true to "Ethernet"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true to "Mobile Data"
            else -> false to "Offline"
        }
    }

    @SuppressLint("MissingPermission")
    private fun readBluetoothStatus(): Triple<Boolean, Boolean, Boolean> {
        val adapter = bluetoothManager?.adapter ?: return Triple(false, false, false)
        val hasPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        val enabled = try {
            adapter.isEnabled
        } catch (_: SecurityException) {
            false
        }
        return Triple(true, enabled, hasPerm)
    }

    private fun readStorageBytes(): Pair<Long, Long> {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.blockCountLong * stat.blockSizeLong
            val available = stat.availableBlocksLong * stat.blockSizeLong
            total to available
        } catch (_: Exception) {
            0L to 0L
        }
    }
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = 1024.0
    val mb = kb * 1024.0
    val gb = mb * 1024.0
    return when {
        bytes >= gb -> String.format(Locale.getDefault(), "%.1f GB", bytes / gb)
        bytes >= mb -> String.format(Locale.getDefault(), "%.1f MB", bytes / mb)
        bytes >= kb -> String.format(Locale.getDefault(), "%.0f KB", bytes / kb)
        else -> "$bytes B"
    }
}
