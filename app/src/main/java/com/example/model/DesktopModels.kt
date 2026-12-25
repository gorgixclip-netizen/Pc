package com.example.model

import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import com.example.R

enum class DesktopAppType(
    val title: String,
    val titleBn: String,
    val defaultWidthFraction: Float,
    val defaultHeightFraction: Float,
    val isDesktopIcon: Boolean = true,
    val allowMultiple: Boolean = false,
) {
    THIS_PC("This PC", "দিস পিসি", 0.62f, 0.72f),
    FILE_EXPLORER("File Explorer", "ফাইল এক্সপ্লোরার", 0.68f, 0.74f),
    RECYCLE_BIN("Recycle Bin", "রিসাইকেল বিন", 0.56f, 0.66f),
    BROWSER("Browser", "ব্রাউজার", 0.72f, 0.78f, allowMultiple = true),
    GAMES_HUB("Games & Web", "গেমস ও ওয়েব", 0.70f, 0.78f),
    INSTALLED_APPS("Apps", "অ্যাপস", 0.66f, 0.76f),
    PERMISSIONS("Permissions", "পারমিশন", 0.66f, 0.78f),
    SETTINGS("Settings", "সেটিংস", 0.64f, 0.74f),
    NOTEPAD("Notepad", "নোটপ্যাড", 0.52f, 0.62f),
    GAME_2048("2048", "২০৪৮ গেম", 0.44f, 0.80f, isDesktopIcon = false),
    GAME_SNAKE("Snake", "স্নেক গেম", 0.48f, 0.80f, isDesktopIcon = false),
    GAME_TICTACTOE("Tic-Tac-Toe", "টিক-ট্যাক-টো", 0.42f, 0.76f, isDesktopIcon = false),
}

enum class SnapLayout(val label: String) {
    LEFT_HALF("Left"),
    RIGHT_HALF("Right"),
    TOP_LEFT("Top-L"),
    TOP_RIGHT("Top-R"),
    BOTTOM_LEFT("Bot-L"),
    BOTTOM_RIGHT("Bot-R"),
    MAXIMIZE("Max"),
    CENTER("Center"),
}

enum class AppLaunchMode(val label: String, val descBn: String) {
    FREEFORM_WINDOW(
        label = "Freeform Window",
        descBn = "Android Freeform bounds দিয়ে ছোট উইন্ডোতে খোলার চেষ্টা করবে (Developer Options প্রয়োজন হতে পারে)"
    ),
    SPLIT_ADJACENT(
        label = "Split / Adjacent",
        descBn = "Split-Screen / পাশাপাশি আলাদা উইন্ডোতে খোলার চেষ্টা করবে"
    ),
    STANDARD_TASK(
        label = "Full Window + Bar",
        descBn = "Landscape মোডে খুলবে এবং Floating Win11 Bar উপরে ভাসবে"
    ),
}

enum class WallpaperOption(
    val key: String,
    val label: String,
    @DrawableRes val resId: Int,
) {
    BLOOM("bloom", "Bloom Dark", R.drawable.img_wallpaper_bloom_dark),
    AURORA("aurora", "Aurora Dark", R.drawable.img_wallpaper_aurora_dark);

    companion object {
        fun fromKey(key: String?): WallpaperOption =
            entries.firstOrNull { it.key == key } ?: BLOOM
    }
}

data class WindowState(
    val id: String,
    val type: DesktopAppType,
    val title: String,
    val xFraction: Float,
    val yFraction: Float,
    val widthFraction: Float,
    val heightFraction: Float,
    val isMinimized: Boolean = false,
    val isMaximized: Boolean = false,
    val zIndex: Int = 1,
    val snapLayout: SnapLayout? = null,
    val restoreBounds: WindowBounds? = null,
    val initialUrl: String? = null,
)

data class WindowBounds(
    val xFraction: Float,
    val yFraction: Float,
    val widthFraction: Float,
    val heightFraction: Float,
)

data class InstalledAppInfo(
    val label: String,
    val packageName: String,
    val activityName: String,
    val iconBitmap: Bitmap?,
    val supportsResizeable: Boolean,
    val isSystemApp: Boolean,
)

sealed interface AppLaunchResult {
    data class Launched(val modeUsed: String, val noteBn: String, val showGuidance: Boolean) : AppLaunchResult
    data class Failed(val reasonBn: String) : AppLaunchResult
}

enum class PermissionId {
    OVERLAY,
    USAGE_ACCESS,
    ACCESSIBILITY,
    NOTIFICATION_ACCESS,
    WRITE_SETTINGS,
    APP_VISIBILITY,
    BATTERY_OPTIMIZATION,
}

data class PermissionItem(
    val id: PermissionId,
    val title: String,
    val subtitleBn: String,
    val isGranted: Boolean,
    val statusNoteBn: String,
    val actionLabel: String = "Settings",
)

data class SystemTelemetry(
    val batteryPercent: Int = 0,
    val isCharging: Boolean = false,
    val isWifiConnected: Boolean = false,
    val wifiLabel: String = "Offline",
    val isBluetoothAvailable: Boolean = false,
    val isBluetoothEnabled: Boolean = false,
    val hasBluetoothPermission: Boolean = false,
    val volumePercent: Int = 0,
    val maxVolume: Int = 15,
    val currentVolumeIndex: Int = 0,
    val brightnessPercent: Int = 50,
    val canWriteBrightness: Boolean = false,
    val totalStorageBytes: Long = 0L,
    val availableStorageBytes: Long = 0L,
    val totalRamBytes: Long = 0L,
    val availableRamBytes: Long = 0L,
    val cpuCores: Int = 0,
    val androidVersion: String = "",
    val sdkInt: Int = 0,
    val deviceModel: String = "",
    val manufacturer: String = "",
    val screenResolution: String = "",
    val refreshRateHz: Int = 60,
    val isAutoRotateSystemOn: Boolean = false,
    val clockTime: String = "",
    val clockDate: String = "",
)

data class ExplorerEntry(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModified: Long,
    val contentUriString: String? = null,
)

data class RecycleBinEntry(
    val id: String,
    val originalName: String,
    val originalPath: String,
    val storedFileName: String,
    val sizeBytes: Long,
    val deletedAtMillis: Long,
    val isDirectory: Boolean,
)

data class MainUiState(
    val isPrefsLoaded: Boolean = false,
    val isPcMode: Boolean = false,
    val rotationLocked: Boolean = false,
    val forceSystemLandscape: Boolean = true,
    val showFloatingOverlayBar: Boolean = true,
    val canDrawOverlays: Boolean = false,
    val wallpaper: WallpaperOption = WallpaperOption.BLOOM,
    val launchMode: AppLaunchMode = AppLaunchMode.FREEFORM_WINDOW,
    val compactTaskbar: Boolean = true,
    val snapEnabled: Boolean = true,
    val pinnedPackages: Set<String> = emptySet(),
    val windows: List<WindowState> = emptyList(),
    val activeWindowId: String? = null,
    val isStartMenuOpen: Boolean = false,
    val isControlPanelOpen: Boolean = false,
    val isSearchOpen: Boolean = false,
    val isExitPcModeDialogOpen: Boolean = false,
    val searchQuery: String = "",
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val recentExternalApps: List<InstalledAppInfo> = emptyList(),
    val isLoadingApps: Boolean = false,
    val permissions: List<PermissionItem> = emptyList(),
    val telemetry: SystemTelemetry = SystemTelemetry(),
    val launchFeedback: AppLaunchResult? = null,
    val lastLaunchedAppLabel: String? = null,
    val notepadText: String = "",
    val browserUrl: String = "https://www.google.com",
    val isDeveloperFreeformHintDismissed: Boolean = false,
)
