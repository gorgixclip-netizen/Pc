package com.example.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DesktopPreferences
import com.example.model.AppLaunchMode
import com.example.model.AppLaunchResult
import com.example.model.DesktopAppType
import com.example.model.ExplorerEntry
import com.example.model.InstalledAppInfo
import com.example.model.MainUiState
import com.example.model.PermissionId
import com.example.model.RecycleBinEntry
import com.example.model.SnapLayout
import com.example.model.WallpaperOption
import com.example.model.WindowBounds
import com.example.model.WindowState
import com.example.system.DesktopOverlayService
import com.example.system.FileSystemManager
import com.example.system.InstalledAppsManager
import com.example.system.PermissionStatusManager
import com.example.system.SystemTelemetryManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

data class FileExplorerState(
    val currentLocalDir: File,
    val activeSafUri: Uri? = null,
    val safFolderLabel: String? = null,
    val entries: List<ExplorerEntry> = emptyList(),
    val isLoading: Boolean = false,
    val previewFileName: String? = null,
    val previewFileContent: String? = null,
    val statusMessage: String? = null,
)

class DesktopViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = DesktopPreferences(application)
    val permissionManager = PermissionStatusManager(application)
    private val telemetryManager = SystemTelemetryManager(application)
    private val appsManager = InstalledAppsManager(application)
    val fileSystemManager = FileSystemManager(application)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _explorerState = MutableStateFlow(
        FileExplorerState(currentLocalDir = fileSystemManager.workspaceRoot)
    )
    val explorerState: StateFlow<FileExplorerState> = _explorerState.asStateFlow()

    private val _recycleBinEntries = MutableStateFlow<List<RecycleBinEntry>>(emptyList())
    val recycleBinEntries: StateFlow<List<RecycleBinEntry>> = _recycleBinEntries.asStateFlow()

    private var nextZIndex = 10
    private val receiverRegistered = MutableStateFlow(false)

    private val systemReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshTelemetry()
        }
    }

    init {
        viewModelScope.launch {
            val saved = prefs.settingsFlow.first()
            val canOverlay = Settings.canDrawOverlays(getApplication())
            _uiState.update {
                it.copy(
                    isPrefsLoaded = true,
                    isPcMode = saved.isPcMode,
                    wallpaper = saved.wallpaper,
                    launchMode = saved.launchMode,
                    compactTaskbar = saved.compactTaskbar,
                    snapEnabled = saved.snapEnabled,
                    rotationLocked = saved.rotationLocked,
                    forceSystemLandscape = saved.forceSystemLandscape,
                    showFloatingOverlayBar = saved.showFloatingOverlayBar,
                    canDrawOverlays = canOverlay,
                    pinnedPackages = saved.pinnedPackages,
                    notepadText = saved.notepadText,
                    browserUrl = saved.lastBrowserUrl,
                )
            }
            if (saved.isPcMode && _uiState.value.windows.isEmpty()) {
                openWindow(DesktopAppType.THIS_PC)
            }
            syncOverlayService()
            if (!saved.lastTreeUri.isNullOrBlank()) {
                val uri = runCatching { Uri.parse(saved.lastTreeUri) }.getOrNull()
                if (uri != null) {
                    _explorerState.update { it.copy(activeSafUri = null) }
                }
            }
        }

        refreshTelemetry()
        loadInstalledApps()
        refreshExplorerLocal(fileSystemManager.workspaceRoot)
        refreshRecycleBin()
        registerSystemBroadcasts()
        startClockLoop()
    }

    private fun syncOverlayService() {
        val st = _uiState.value
        DesktopOverlayService.syncState(
            context = getApplication(),
            isPcMode = st.isPcMode,
            showFloatingBar = st.showFloatingOverlayBar,
            forceLandscape = st.forceSystemLandscape,
            rotationLocked = st.rotationLocked,
        )
    }

    private fun registerSystemBroadcasts() {
        if (receiverRegistered.value) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        runCatching {
            getApplication<Application>().registerReceiver(systemReceiver, filter)
            receiverRegistered.value = true
        }
    }

    private fun startClockLoop() {
        viewModelScope.launch {
            while (isActive) {
                delay(15_000L)
                refreshTelemetry()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        if (receiverRegistered.value) {
            runCatching { getApplication<Application>().unregisterReceiver(systemReceiver) }
            receiverRegistered.value = false
        }
    }

    fun onResumeRefresh() {
        val canOverlay = Settings.canDrawOverlays(getApplication())
        _uiState.update { it.copy(canDrawOverlays = canOverlay) }
        refreshTelemetry()
        refreshPermissions()
        refreshRecycleBin()
        if (_uiState.value.isPcMode) {
            syncOverlayService()
        }
    }

    fun refreshTelemetry() {
        val snap = telemetryManager.readSnapshot()
        _uiState.update { it.copy(telemetry = snap) }
    }

    fun refreshPermissions() {
        val count = _uiState.value.installedApps.size
        val perms = permissionManager.checkAllPermissions(count)
        _uiState.update { it.copy(permissions = perms) }
    }

    fun loadInstalledApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApps = true) }
            val apps = appsManager.loadInstalledApps()
            val perms = permissionManager.checkAllPermissions(apps.size)
            _uiState.update {
                it.copy(
                    installedApps = apps,
                    isLoadingApps = false,
                    permissions = perms,
                )
            }
        }
    }

    fun setPcMode(enabled: Boolean) {
        viewModelScope.launch { prefs.setPcMode(enabled) }
        _uiState.update { state ->
            state.copy(
                isPcMode = enabled,
                isStartMenuOpen = false,
                isControlPanelOpen = false,
                isSearchOpen = false,
                isExitPcModeDialogOpen = false,
            )
        }
        if (enabled && _uiState.value.windows.isEmpty()) {
            openWindow(DesktopAppType.THIS_PC)
        }
        syncOverlayService()
    }

    fun requestExitPcMode() {
        _uiState.update {
            it.copy(
                isExitPcModeDialogOpen = true,
                isStartMenuOpen = false,
                isControlPanelOpen = false,
                isSearchOpen = false,
            )
        }
    }

    fun dismissExitPcModeDialog() {
        _uiState.update { it.copy(isExitPcModeDialogOpen = false) }
    }

    fun toggleRotationLock() {
        val newVal = !_uiState.value.rotationLocked
        viewModelScope.launch { prefs.setRotationLocked(newVal) }
        _uiState.update { it.copy(rotationLocked = newVal) }
        syncOverlayService()
    }

    fun toggleForceSystemLandscape() {
        val newVal = !_uiState.value.forceSystemLandscape
        viewModelScope.launch { prefs.setForceSystemLandscape(newVal) }
        _uiState.update { it.copy(forceSystemLandscape = newVal) }
        syncOverlayService()
    }

    fun toggleShowFloatingOverlayBar() {
        val newVal = !_uiState.value.showFloatingOverlayBar
        viewModelScope.launch { prefs.setShowFloatingOverlayBar(newVal) }
        _uiState.update { it.copy(showFloatingOverlayBar = newVal) }
        syncOverlayService()
    }

    fun setWallpaper(option: WallpaperOption) {
        viewModelScope.launch { prefs.setWallpaper(option) }
        _uiState.update { it.copy(wallpaper = option) }
    }

    fun setLaunchMode(mode: AppLaunchMode) {
        viewModelScope.launch { prefs.setLaunchMode(mode) }
        _uiState.update { it.copy(launchMode = mode) }
    }

    fun setCompactTaskbar(compact: Boolean) {
        viewModelScope.launch { prefs.setCompactTaskbar(compact) }
        _uiState.update { it.copy(compactTaskbar = compact) }
    }

    fun setSnapEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setSnapEnabled(enabled) }
        _uiState.update { it.copy(snapEnabled = enabled) }
    }

    fun setVolumeFraction(fraction: Float) {
        telemetryManager.setMediaVolumeFraction(fraction)
        refreshTelemetry()
    }

    fun setBrightnessFraction(fraction: Float): Boolean {
        val ok = telemetryManager.setSystemBrightnessFraction(fraction)
        if (ok) refreshTelemetry()
        return ok
    }

    fun openPermissionSettings(id: PermissionId) {
        permissionManager.openPermissionSettings(id)
    }

    fun openDeveloperOptions() {
        permissionManager.openDeveloperOptions()
    }

    fun openWifiSettings() {
        permissionManager.openWifiSettings()
    }

    fun openBluetoothSettings() {
        permissionManager.openBluetoothSettings()
    }

    fun openDisplaySettings() {
        permissionManager.openDisplaySettings()
    }

    fun openAppInfo(packageName: String) {
        permissionManager.openAppInfo(packageName)
    }

    fun togglePinPackage(packageName: String) {
        viewModelScope.launch { prefs.togglePinnedPackage(packageName) }
        _uiState.update { state ->
            val next = state.pinnedPackages.toMutableSet()
            if (!next.add(packageName)) next.remove(packageName)
            state.copy(pinnedPackages = next)
        }
    }

    fun launchInstalledApp(app: InstalledAppInfo) {
        // Ensure persistent overlay service & landscape lock are running before switching app
        if (_uiState.value.isPcMode) {
            syncOverlayService()
        }
        val mode = _uiState.value.launchMode
        val result = appsManager.launchApp(app, mode)
        _uiState.update { state ->
            val updatedRecent = (listOf(app) + state.recentExternalApps.filterNot { it.packageName == app.packageName }).take(5)
            state.copy(
                launchFeedback = result,
                lastLaunchedAppLabel = app.label,
                recentExternalApps = updatedRecent,
                isStartMenuOpen = false,
                isSearchOpen = false,
            )
        }
    }

    fun dismissLaunchFeedback() {
        _uiState.update { it.copy(launchFeedback = null) }
    }

    /**
     * Opens any website, web app, or HTML5 game inside its own draggable Windows 11 Browser window.
     */
    fun openWebWindow(title: String, url: String) {
        _uiState.update { state ->
            val offsetIndex = state.windows.size % 6
            val x = (0.10f + offsetIndex * 0.04f).coerceIn(0.05f, 0.34f)
            val y = (0.04f + offsetIndex * 0.05f).coerceIn(0.02f, 0.22f)
            val z = ++nextZIndex
            val newWin = WindowState(
                id = "BROWSER_${System.currentTimeMillis()}_${state.windows.size}",
                type = DesktopAppType.BROWSER,
                title = title,
                xFraction = x,
                yFraction = y,
                widthFraction = DesktopAppType.BROWSER.defaultWidthFraction,
                heightFraction = DesktopAppType.BROWSER.defaultHeightFraction,
                zIndex = z,
                initialUrl = url,
            )
            val baseList = if (state.windows.size >= 8) state.windows.drop(1) else state.windows
            state.copy(
                windows = baseList + newWin,
                activeWindowId = newWin.id,
                isStartMenuOpen = false,
                isControlPanelOpen = false,
                isSearchOpen = false,
            )
        }
    }

    // Window Management (supports 8 concurrent windows smoothly)
    fun openWindow(type: DesktopAppType) {
        if (type == DesktopAppType.BROWSER) {
            val existingCount = _uiState.value.windows.count { it.type == DesktopAppType.BROWSER }
            val title = if (existingCount == 0) "Browser" else "Browser ${existingCount + 1}"
            openWebWindow(title, _uiState.value.browserUrl)
            return
        }
        _uiState.update { state ->
            val existing = if (!type.allowMultiple) state.windows.firstOrNull { it.type == type } else null
            if (existing != null) {
                val z = ++nextZIndex
                val updated = state.windows.map {
                    if (it.id == existing.id) it.copy(isMinimized = false, zIndex = z) else it
                }
                return@update state.copy(
                    windows = updated,
                    activeWindowId = existing.id,
                    isStartMenuOpen = false,
                    isControlPanelOpen = false,
                    isSearchOpen = false,
                )
            }

            val offsetIndex = state.windows.size % 6
            val x = (0.11f + offsetIndex * 0.045f).coerceIn(0.06f, 0.35f)
            val y = (0.04f + offsetIndex * 0.055f).coerceIn(0.02f, 0.24f)
            val z = ++nextZIndex
            val newWin = WindowState(
                id = "${type.name}_${System.currentTimeMillis()}",
                type = type,
                title = type.title,
                xFraction = x,
                yFraction = y,
                widthFraction = type.defaultWidthFraction,
                heightFraction = type.defaultHeightFraction,
                zIndex = z,
            )
            val baseList = if (state.windows.size >= 8) state.windows.drop(1) else state.windows
            state.copy(
                windows = baseList + newWin,
                activeWindowId = newWin.id,
                isStartMenuOpen = false,
                isControlPanelOpen = false,
                isSearchOpen = false,
            )
        }
        if (type == DesktopAppType.PERMISSIONS) refreshPermissions()
        if (type == DesktopAppType.THIS_PC) refreshTelemetry()
        if (type == DesktopAppType.RECYCLE_BIN) refreshRecycleBin()
        if (type == DesktopAppType.FILE_EXPLORER) refreshExplorerCurrent()
    }

    fun focusWindow(windowId: String) {
        _uiState.update { state ->
            val z = ++nextZIndex
            state.copy(
                windows = state.windows.map {
                    if (it.id == windowId) it.copy(isMinimized = false, zIndex = z) else it
                },
                activeWindowId = windowId,
                isStartMenuOpen = false,
                isControlPanelOpen = false,
                isSearchOpen = false,
            )
        }
    }

    fun onTaskbarAppClicked(type: DesktopAppType) {
        val existing = _uiState.value.windows.firstOrNull { it.type == type }
        when {
            existing == null -> openWindow(type)
            existing.isMinimized -> focusWindow(existing.id)
            _uiState.value.activeWindowId == existing.id -> minimizeWindow(existing.id)
            else -> focusWindow(existing.id)
        }
    }

    fun minimizeWindow(windowId: String) {
        _uiState.update { state ->
            val updated = state.windows.map {
                if (it.id == windowId) it.copy(isMinimized = true) else it
            }
            val nextActive = updated
                .filter { !it.isMinimized }
                .maxByOrNull { it.zIndex }?.id
            state.copy(windows = updated, activeWindowId = nextActive)
        }
    }

    fun toggleMaximizeWindow(windowId: String) {
        _uiState.update { state ->
            val z = ++nextZIndex
            val updated = state.windows.map { win ->
                if (win.id != windowId) return@map win
                if (win.isMaximized || win.snapLayout == SnapLayout.MAXIMIZE) {
                    val restore = win.restoreBounds ?: WindowBounds(
                        xFraction = 0.14f,
                        yFraction = 0.06f,
                        widthFraction = win.type.defaultWidthFraction,
                        heightFraction = win.type.defaultHeightFraction,
                    )
                    win.copy(
                        xFraction = restore.xFraction,
                        yFraction = restore.yFraction,
                        widthFraction = restore.widthFraction,
                        heightFraction = restore.heightFraction,
                        isMaximized = false,
                        snapLayout = null,
                        restoreBounds = null,
                        zIndex = z,
                    )
                } else {
                    win.copy(
                        restoreBounds = WindowBounds(
                            win.xFraction, win.yFraction, win.widthFraction, win.heightFraction
                        ),
                        xFraction = 0.01f,
                        yFraction = 0.01f,
                        widthFraction = 0.98f,
                        heightFraction = 0.98f,
                        isMaximized = true,
                        snapLayout = SnapLayout.MAXIMIZE,
                        zIndex = z,
                    )
                }
            }
            state.copy(windows = updated, activeWindowId = windowId)
        }
    }

    fun snapWindow(windowId: String, layout: SnapLayout) {
        _uiState.update { state ->
            val z = ++nextZIndex
            val updated = state.windows.map { win ->
                if (win.id != windowId) return@map win
                val restore = win.restoreBounds ?: if (!win.isMaximized && win.snapLayout == null) {
                    WindowBounds(win.xFraction, win.yFraction, win.widthFraction, win.heightFraction)
                } else win.restoreBounds
                val (x, y, w, h) = when (layout) {
                    SnapLayout.LEFT_HALF -> listOf(0.01f, 0.01f, 0.485f, 0.98f)
                    SnapLayout.RIGHT_HALF -> listOf(0.505f, 0.01f, 0.485f, 0.98f)
                    SnapLayout.TOP_LEFT -> listOf(0.01f, 0.01f, 0.485f, 0.485f)
                    SnapLayout.TOP_RIGHT -> listOf(0.505f, 0.01f, 0.485f, 0.485f)
                    SnapLayout.BOTTOM_LEFT -> listOf(0.01f, 0.505f, 0.485f, 0.485f)
                    SnapLayout.BOTTOM_RIGHT -> listOf(0.505f, 0.505f, 0.485f, 0.485f)
                    SnapLayout.MAXIMIZE -> listOf(0.01f, 0.01f, 0.98f, 0.98f)
                    SnapLayout.CENTER -> listOf(
                        (1f - win.type.defaultWidthFraction) / 2f,
                        (1f - win.type.defaultHeightFraction) / 2f,
                        win.type.defaultWidthFraction,
                        win.type.defaultHeightFraction,
                    )
                }
                win.copy(
                    xFraction = x,
                    yFraction = y,
                    widthFraction = w,
                    heightFraction = h,
                    isMaximized = layout == SnapLayout.MAXIMIZE,
                    snapLayout = layout,
                    restoreBounds = restore,
                    zIndex = z,
                )
            }
            state.copy(windows = updated, activeWindowId = windowId)
        }
    }

    fun moveWindowBy(windowId: String, dxFraction: Float, dyFraction: Float) {
        _uiState.update { state ->
            val updated = state.windows.map { win ->
                if (win.id != windowId) return@map win
                val newX = (win.xFraction + dxFraction).coerceIn(-0.15f, 1f - 0.18f)
                val newY = (win.yFraction + dyFraction).coerceIn(0f, 1f - 0.14f)
                win.copy(
                    xFraction = newX,
                    yFraction = newY,
                    isMaximized = false,
                    snapLayout = null,
                )
            }
            state.copy(windows = updated)
        }
    }

    fun resizeWindowBy(windowId: String, dwFraction: Float, dhFraction: Float) {
        _uiState.update { state ->
            val updated = state.windows.map { win ->
                if (win.id != windowId) return@map win
                val newW = (win.widthFraction + dwFraction).coerceIn(0.32f, 0.98f)
                val newH = (win.heightFraction + dhFraction).coerceIn(0.36f, 0.98f)
                win.copy(
                    widthFraction = newW,
                    heightFraction = newH,
                    isMaximized = false,
                    snapLayout = null,
                )
            }
            state.copy(windows = updated)
        }
    }

    fun closeWindow(windowId: String) {
        _uiState.update { state ->
            val remaining = state.windows.filterNot { it.id == windowId }
            val nextActive = remaining.filter { !it.isMinimized }.maxByOrNull { it.zIndex }?.id
            state.copy(windows = remaining, activeWindowId = nextActive)
        }
    }

    fun minimizeAllWindows() {
        _uiState.update { state ->
            state.copy(
                windows = state.windows.map { it.copy(isMinimized = true) },
                activeWindowId = null,
                isStartMenuOpen = false,
                isControlPanelOpen = false,
                isSearchOpen = false,
            )
        }
    }

    fun toggleStartMenu() {
        _uiState.update {
            it.copy(
                isStartMenuOpen = !it.isStartMenuOpen,
                isControlPanelOpen = false,
                isSearchOpen = false,
            )
        }
    }

    fun toggleControlPanel() {
        refreshTelemetry()
        _uiState.update {
            it.copy(
                isControlPanelOpen = !it.isControlPanelOpen,
                isStartMenuOpen = false,
                isSearchOpen = false,
            )
        }
    }

    fun toggleSearchOverlay() {
        _uiState.update {
            it.copy(
                isSearchOpen = !it.isSearchOpen,
                isStartMenuOpen = false,
                isControlPanelOpen = false,
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun closeOverlays() {
        _uiState.update {
            it.copy(
                isStartMenuOpen = false,
                isControlPanelOpen = false,
                isSearchOpen = false,
            )
        }
    }

    fun updateNotepadText(text: String) {
        _uiState.update { it.copy(notepadText = text) }
        viewModelScope.launch { prefs.setNotepadText(text) }
    }

    fun saveNotepadToFile(fileName: String) {
        val text = _uiState.value.notepadText
        viewModelScope.launch {
            val docsDir = File(fileSystemManager.workspaceRoot, "Documents").apply { mkdirs() }
            val saved = fileSystemManager.saveTextFile(docsDir, fileName, text)
            if (saved != null) {
                refreshExplorerLocal(docsDir)
                _explorerState.update {
                    it.copy(statusMessage = "Saved ${saved.name} to Documents")
                }
            }
        }
    }

    fun updateBrowserUrl(url: String) {
        _uiState.update { it.copy(browserUrl = url) }
        viewModelScope.launch { prefs.setLastBrowserUrl(url) }
    }

    // File Explorer & Recycle Bin
    fun refreshExplorerCurrent() {
        val safUri = _explorerState.value.activeSafUri
        if (safUri != null) {
            openSafTree(safUri, _explorerState.value.safFolderLabel)
        } else {
            refreshExplorerLocal(_explorerState.value.currentLocalDir)
        }
    }

    fun refreshExplorerLocal(dir: File) {
        viewModelScope.launch {
            _explorerState.update { it.copy(isLoading = true, activeSafUri = null, safFolderLabel = null) }
            val items = fileSystemManager.listLocalDirectory(dir)
            _explorerState.update {
                it.copy(
                    currentLocalDir = dir,
                    entries = items,
                    isLoading = false,
                    previewFileName = null,
                    previewFileContent = null,
                )
            }
        }
    }

    fun openSafTree(uri: Uri, label: String? = null) {
        fileSystemManager.takePersistableReadPermission(uri)
        viewModelScope.launch {
            prefs.setLastTreeUri(uri.toString())
            _explorerState.update { it.copy(isLoading = true, activeSafUri = uri, safFolderLabel = label ?: "Phone Folder") }
            val items = fileSystemManager.listSafTree(uri)
            _explorerState.update {
                it.copy(entries = items, isLoading = false, previewFileName = null, previewFileContent = null)
            }
        }
    }

    fun explorerNavigateUp() {
        val state = _explorerState.value
        if (state.activeSafUri != null) {
            refreshExplorerLocal(fileSystemManager.workspaceRoot)
            return
        }
        val root = fileSystemManager.workspaceRoot
        val parent = state.currentLocalDir.parentFile
        if (parent != null && state.currentLocalDir.absolutePath != root.absolutePath) {
            refreshExplorerLocal(parent)
        }
    }

    fun createExplorerFolder(name: String) {
        val dir = _explorerState.value.currentLocalDir
        viewModelScope.launch {
            val ok = fileSystemManager.createFolder(dir, name)
            _explorerState.update {
                it.copy(statusMessage = if (ok) "Folder created" else "Could not create folder")
            }
            refreshExplorerLocal(dir)
        }
    }

    fun createExplorerNoteFile(name: String, content: String) {
        val dir = _explorerState.value.currentLocalDir
        viewModelScope.launch {
            val saved = fileSystemManager.saveTextFile(dir, name, content)
            _explorerState.update {
                it.copy(statusMessage = if (saved != null) "Created ${saved.name}" else "Failed to create file")
            }
            refreshExplorerLocal(dir)
        }
    }

    fun previewLocalFile(entry: ExplorerEntry) {
        viewModelScope.launch {
            val content = fileSystemManager.readTextFile(File(entry.path))
            _explorerState.update {
                it.copy(
                    previewFileName = entry.name,
                    previewFileContent = content ?: "Binary or large file — open externally or check file details.",
                )
            }
        }
    }

    fun closeExplorerPreview() {
        _explorerState.update { it.copy(previewFileName = null, previewFileContent = null) }
    }

    fun moveExplorerEntryToTrash(entry: ExplorerEntry) {
        if (entry.contentUriString != null) return
        viewModelScope.launch {
            val ok = fileSystemManager.moveToRecycleBin(File(entry.path))
            _explorerState.update {
                it.copy(statusMessage = if (ok) "Moved to Recycle Bin" else "Could not move item")
            }
            refreshExplorerCurrent()
            refreshRecycleBin()
        }
    }

    fun clearExplorerMessage() {
        _explorerState.update { it.copy(statusMessage = null) }
    }

    fun refreshRecycleBin() {
        viewModelScope.launch {
            val list = fileSystemManager.listRecycleBin()
            _recycleBinEntries.value = list
        }
    }

    fun restoreRecycleEntry(entry: RecycleBinEntry) {
        viewModelScope.launch {
            fileSystemManager.restoreFromRecycleBin(entry)
            refreshRecycleBin()
            refreshExplorerCurrent()
        }
    }

    fun deleteRecycleEntryPermanently(entry: RecycleBinEntry) {
        viewModelScope.launch {
            fileSystemManager.deletePermanently(entry)
            refreshRecycleBin()
        }
    }

    fun emptyRecycleBin() {
        viewModelScope.launch {
            fileSystemManager.emptyRecycleBin()
            refreshRecycleBin()
        }
    }
}
