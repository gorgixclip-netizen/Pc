package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLaunchMode
import com.example.model.WallpaperOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.desktopDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "win11_desktop_prefs"
)

data class PersistedDesktopSettings(
    val isPcMode: Boolean = false,
    val wallpaper: WallpaperOption = WallpaperOption.BLOOM,
    val launchMode: AppLaunchMode = AppLaunchMode.FREEFORM_WINDOW,
    val compactTaskbar: Boolean = true,
    val snapEnabled: Boolean = true,
    val rotationLocked: Boolean = false,
    val forceSystemLandscape: Boolean = true,
    val showFloatingOverlayBar: Boolean = true,
    val pinnedPackages: Set<String> = emptySet(),
    val notepadText: String = "",
    val lastBrowserUrl: String = "https://www.google.com",
    val lastTreeUri: String? = null,
)

class DesktopPreferences(private val context: Context) {

    private object Keys {
        val PC_MODE = booleanPreferencesKey("pc_mode")
        val WALLPAPER = stringPreferencesKey("wallpaper")
        val LAUNCH_MODE = stringPreferencesKey("launch_mode")
        val COMPACT_TASKBAR = booleanPreferencesKey("compact_taskbar")
        val SNAP_ENABLED = booleanPreferencesKey("snap_enabled")
        val ROTATION_LOCKED = booleanPreferencesKey("rotation_locked")
        val FORCE_SYSTEM_LANDSCAPE = booleanPreferencesKey("force_system_landscape")
        val SHOW_FLOATING_OVERLAY_BAR = booleanPreferencesKey("show_floating_overlay_bar")
        val PINNED_PACKAGES = stringSetPreferencesKey("pinned_packages")
        val NOTEPAD_TEXT = stringPreferencesKey("notepad_text")
        val LAST_BROWSER_URL = stringPreferencesKey("last_browser_url")
        val LAST_TREE_URI = stringPreferencesKey("last_tree_uri")
    }

    val settingsFlow: Flow<PersistedDesktopSettings> = context.desktopDataStore.data.map { prefs ->
        PersistedDesktopSettings(
            isPcMode = prefs[Keys.PC_MODE] ?: false,
            wallpaper = WallpaperOption.fromKey(prefs[Keys.WALLPAPER]),
            launchMode = prefs[Keys.LAUNCH_MODE]?.let { raw ->
                AppLaunchMode.entries.firstOrNull { it.name == raw }
            } ?: AppLaunchMode.FREEFORM_WINDOW,
            compactTaskbar = prefs[Keys.COMPACT_TASKBAR] ?: true,
            snapEnabled = prefs[Keys.SNAP_ENABLED] ?: true,
            rotationLocked = prefs[Keys.ROTATION_LOCKED] ?: false,
            forceSystemLandscape = prefs[Keys.FORCE_SYSTEM_LANDSCAPE] ?: true,
            showFloatingOverlayBar = prefs[Keys.SHOW_FLOATING_OVERLAY_BAR] ?: true,
            pinnedPackages = prefs[Keys.PINNED_PACKAGES] ?: emptySet(),
            notepadText = prefs[Keys.NOTEPAD_TEXT] ?: "",
            lastBrowserUrl = prefs[Keys.LAST_BROWSER_URL] ?: "https://www.google.com",
            lastTreeUri = prefs[Keys.LAST_TREE_URI],
        )
    }

    suspend fun setPcMode(enabled: Boolean) {
        context.desktopDataStore.edit { it[Keys.PC_MODE] = enabled }
    }

    suspend fun setWallpaper(option: WallpaperOption) {
        context.desktopDataStore.edit { it[Keys.WALLPAPER] = option.key }
    }

    suspend fun setLaunchMode(mode: AppLaunchMode) {
        context.desktopDataStore.edit { it[Keys.LAUNCH_MODE] = mode.name }
    }

    suspend fun setCompactTaskbar(compact: Boolean) {
        context.desktopDataStore.edit { it[Keys.COMPACT_TASKBAR] = compact }
    }

    suspend fun setSnapEnabled(enabled: Boolean) {
        context.desktopDataStore.edit { it[Keys.SNAP_ENABLED] = enabled }
    }

    suspend fun setRotationLocked(locked: Boolean) {
        context.desktopDataStore.edit { it[Keys.ROTATION_LOCKED] = locked }
    }

    suspend fun setForceSystemLandscape(enabled: Boolean) {
        context.desktopDataStore.edit { it[Keys.FORCE_SYSTEM_LANDSCAPE] = enabled }
    }

    suspend fun setShowFloatingOverlayBar(show: Boolean) {
        context.desktopDataStore.edit { it[Keys.SHOW_FLOATING_OVERLAY_BAR] = show }
    }

    suspend fun togglePinnedPackage(packageName: String) {
        context.desktopDataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(packageName)) {
                current.remove(packageName)
            }
            prefs[Keys.PINNED_PACKAGES] = current
        }
    }

    suspend fun setNotepadText(text: String) {
        context.desktopDataStore.edit { it[Keys.NOTEPAD_TEXT] = text }
    }

    suspend fun setLastBrowserUrl(url: String) {
        context.desktopDataStore.edit { it[Keys.LAST_BROWSER_URL] = url }
    }

    suspend fun setLastTreeUri(uriString: String?) {
        context.desktopDataStore.edit { prefs ->
            if (uriString.isNullOrBlank()) {
                prefs.remove(Keys.LAST_TREE_URI)
            } else {
                prefs[Keys.LAST_TREE_URI] = uriString
            }
        }
    }
}
