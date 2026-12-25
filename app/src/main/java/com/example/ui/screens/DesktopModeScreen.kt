package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.DesktopAppType
import com.example.model.MainUiState
import com.example.model.PermissionId
import com.example.model.RecycleBinEntry
import com.example.ui.DesktopViewModel
import com.example.ui.FileExplorerState
import com.example.ui.components.CompactControlPanel
import com.example.ui.components.CompactSearchFlyout
import com.example.ui.components.CompactStartMenu
import com.example.ui.components.DesktopAppBadge
import com.example.ui.components.DesktopTaskbar
import com.example.ui.components.GlassWindowFrame
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinCanvasDeep
import com.example.ui.theme.WinDanger
import com.example.ui.theme.WinSurfaceElevated
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary
import com.example.ui.theme.WinWarning
import com.example.ui.windows.BrowserWindow
import com.example.ui.windows.FileExplorerWindow
import com.example.ui.windows.Game2048Window
import com.example.ui.windows.GameSnakeWindow
import com.example.ui.windows.GameTicTacToeWindow
import com.example.ui.windows.GamesHubWindow
import com.example.ui.windows.InstalledAppsWindow
import com.example.ui.windows.NotepadWindow
import com.example.ui.windows.PermissionsWindow
import com.example.ui.windows.RecycleBinWindow
import com.example.ui.windows.SettingsWindow
import com.example.ui.windows.ThisPcWindow

@Composable
fun DesktopModeScreen(
    state: MainUiState,
    explorerState: FileExplorerState,
    recycleEntries: List<RecycleBinEntry>,
    viewModel: DesktopViewModel,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(state.wallpaper.resId)
    } else null

    val pinnedAndroidApps = remember(state.installedApps, state.pinnedPackages) {
        state.installedApps.filter { it.packageName in state.pinnedPackages }
    }

    // Persistent PC Mode: Back NEVER exits Windows 11!
    // User MUST explicitly turn PC Mode OFF via Start Menu / Control Panel / Notification / Floating Bar.
    BackHandler {
        when {
            state.isExitPcModeDialogOpen -> viewModel.dismissExitPcModeDialog()
            state.isStartMenuOpen || state.isControlPanelOpen || state.isSearchOpen -> viewModel.closeOverlays()
            state.activeWindowId != null -> viewModel.minimizeWindow(state.activeWindowId)
            else -> {
                // Intentionally keep Windows 11 PC Mode ON.
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WinCanvasDeep),
    ) {
        // Full-bleed Wallpaper
        AsyncImage(
            model = state.wallpaper.resId,
            contentDescription = "Windows 11 desktop wallpaper",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle scrim for crisp icon/text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x28070B14)),
        )

        // Safe-area wrapped Desktop Workspace + Taskbar
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            // Desktop Workspace area
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clickable(interactionSource = null, indication = null) {
                        viewModel.closeOverlays()
                    },
            ) {
                val density = LocalDensity.current
                val workspaceWidthPx = with(density) { maxWidth.toPx() }
                val workspaceHeightPx = with(density) { maxHeight.toPx() }

                // Desktop Icons column
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DesktopAppType.entries.filter { it.isDesktopIcon }.forEach { app ->
                        DesktopShortcutTile(
                            label = app.title,
                            onClick = { viewModel.openWindow(app) },
                            testTag = "desktop_icon_${app.name.lowercase()}",
                        ) {
                            DesktopAppBadge(type = app, size = 30.dp)
                        }
                    }

                    pinnedAndroidApps.forEach { androidApp ->
                        DesktopShortcutTile(
                            label = androidApp.label,
                            onClick = { viewModel.launchInstalledApp(androidApp) },
                            testTag = "desktop_pinned_${androidApp.packageName}",
                        ) {
                            if (androidApp.iconBitmap != null) {
                                Image(
                                    bitmap = androidApp.iconBitmap.asImageBitmap(),
                                    contentDescription = androidApp.label,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = androidApp.label,
                                    tint = WinAccentCyan,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }
                }

                // Slim honest Overlay permission reminder chip at top-right if user hasn't granted it yet
                if (!state.canDrawOverlays) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 8.dp, end = 10.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color(0xD91A2334))
                            .border(0.7.dp, WinWarning.copy(alpha = 0.5f), RoundedCornerShape(99.dp))
                            .clickable { viewModel.openPermissionSettings(PermissionId.OVERLAY) }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = null,
                            tint = WinWarning,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Enable Overlay for Floating Bar & Landscape Lock",
                            style = MaterialTheme.typography.labelSmall,
                            color = WinTextPrimary,
                        )
                    }
                }

                // Floating Draggable/Resizable/Snappable Windows Layer
                state.windows
                    .filter { !it.isMinimized }
                    .sortedBy { it.zIndex }
                    .forEach { window ->
                        key(window.id) {
                        GlassWindowFrame(
                            window = window,
                            isActive = window.id == state.activeWindowId,
                            desktopWidthPx = workspaceWidthPx,
                            desktopHeightPx = workspaceHeightPx,
                            snapEnabled = state.snapEnabled,
                            onFocus = { viewModel.focusWindow(window.id) },
                            onMinimize = { viewModel.minimizeWindow(window.id) },
                            onToggleMaximize = { viewModel.toggleMaximizeWindow(window.id) },
                            onClose = { viewModel.closeWindow(window.id) },
                            onSnap = { layout -> viewModel.snapWindow(window.id, layout) },
                            onMoveByFraction = { dx, dy -> viewModel.moveWindowBy(window.id, dx, dy) },
                            onResizeByFraction = { dw, dh -> viewModel.resizeWindowBy(window.id, dw, dh) },
                        ) {
                            when (window.type) {
                                DesktopAppType.THIS_PC -> ThisPcWindow(
                                    telemetry = state.telemetry,
                                    detectedAppsCount = state.installedApps.size,
                                    grantedPermissionsCount = state.permissions.count { it.isGranted },
                                    totalPermissionsCount = state.permissions.size,
                                    onRefresh = viewModel::refreshTelemetry,
                                    onOpenApp = viewModel::openWindow,
                                )
                                DesktopAppType.FILE_EXPLORER -> FileExplorerWindow(
                                    state = explorerState,
                                    onNavigateUp = viewModel::explorerNavigateUp,
                                    onRefresh = viewModel::refreshExplorerCurrent,
                                    onOpenLocalFolder = viewModel::refreshExplorerLocal,
                                    onOpenSafTree = viewModel::openSafTree,
                                    onCreateFolder = viewModel::createExplorerFolder,
                                    onCreateNoteFile = viewModel::createExplorerNoteFile,
                                    onPreviewLocalFile = viewModel::previewLocalFile,
                                    onClosePreview = viewModel::closeExplorerPreview,
                                    onMoveToTrash = viewModel::moveExplorerEntryToTrash,
                                )
                                DesktopAppType.RECYCLE_BIN -> RecycleBinWindow(
                                    entries = recycleEntries,
                                    onRestore = viewModel::restoreRecycleEntry,
                                    onDeletePermanently = viewModel::deleteRecycleEntryPermanently,
                                    onEmptyBin = viewModel::emptyRecycleBin,
                                )
                                DesktopAppType.BROWSER -> BrowserWindow(
                                    initialUrl = window.initialUrl ?: state.browserUrl,
                                    onUrlChanged = viewModel::updateBrowserUrl,
                                )
                                DesktopAppType.GAMES_HUB -> GamesHubWindow(
                                    onOpenWebWindow = viewModel::openWebWindow,
                                    onOpenBuiltInGame = viewModel::openWindow,
                                )
                                DesktopAppType.GAME_2048 -> Game2048Window()
                                DesktopAppType.GAME_SNAKE -> GameSnakeWindow()
                                DesktopAppType.GAME_TICTACTOE -> GameTicTacToeWindow()
                                DesktopAppType.INSTALLED_APPS -> InstalledAppsWindow(
                                    apps = state.installedApps,
                                    isLoading = state.isLoadingApps,
                                    launchMode = state.launchMode,
                                    pinnedPackages = state.pinnedPackages,
                                    onSelectLaunchMode = viewModel::setLaunchMode,
                                    onLaunchApp = viewModel::launchInstalledApp,
                                    onTogglePin = viewModel::togglePinPackage,
                                    onOpenAppInfo = viewModel::openAppInfo,
                                    onRefresh = viewModel::loadInstalledApps,
                                )
                                DesktopAppType.PERMISSIONS -> PermissionsWindow(
                                    permissions = state.permissions,
                                    onRefresh = viewModel::refreshPermissions,
                                    onOpenPermissionSettings = viewModel::openPermissionSettings,
                                    onOpenDeveloperOptions = viewModel::openDeveloperOptions,
                                )
                                DesktopAppType.SETTINGS -> SettingsWindow(
                                    wallpaper = state.wallpaper,
                                    launchMode = state.launchMode,
                                    compactTaskbar = state.compactTaskbar,
                                    snapEnabled = state.snapEnabled,
                                    rotationLocked = state.rotationLocked,
                                    forceSystemLandscape = state.forceSystemLandscape,
                                    showFloatingOverlayBar = state.showFloatingOverlayBar,
                                    canDrawOverlays = state.canDrawOverlays,
                                    onSelectWallpaper = viewModel::setWallpaper,
                                    onSelectLaunchMode = viewModel::setLaunchMode,
                                    onToggleCompactTaskbar = viewModel::setCompactTaskbar,
                                    onToggleSnapEnabled = viewModel::setSnapEnabled,
                                    onToggleRotationLock = viewModel::toggleRotationLock,
                                    onToggleForceSystemLandscape = viewModel::toggleForceSystemLandscape,
                                    onToggleShowFloatingOverlayBar = viewModel::toggleShowFloatingOverlayBar,
                                    onOpenOverlayPermission = { viewModel.openPermissionSettings(PermissionId.OVERLAY) },
                                    onOpenDeveloperOptions = viewModel::openDeveloperOptions,
                                    onOpenDisplaySettings = viewModel::openDisplaySettings,
                                )
                                DesktopAppType.NOTEPAD -> NotepadWindow(
                                    text = state.notepadText,
                                    onTextChange = viewModel::updateNotepadText,
                                    onSaveToFile = viewModel::saveNotepadToFile,
                                )
                            }
                        }
                        }
                    }

                // Floating Start Menu (centered above taskbar)
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.isStartMenuOpen,
                    enter = fadeIn() + slideInVertically { it / 6 },
                    exit = fadeOut() + slideOutVertically { it / 6 },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp),
                ) {
                    CompactStartMenu(
                        installedApps = state.installedApps,
                        searchQuery = state.searchQuery,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onOpenDesktopApp = viewModel::openWindow,
                        onLaunchInstalledApp = viewModel::launchInstalledApp,
                        onExitPcMode = viewModel::requestExitPcMode,
                    )
                }

                // Floating Search Flyout (centered above taskbar)
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.isSearchOpen,
                    enter = fadeIn() + slideInVertically { it / 6 },
                    exit = fadeOut() + slideOutVertically { it / 6 },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp),
                ) {
                    CompactSearchFlyout(
                        query = state.searchQuery,
                        installedApps = state.installedApps,
                        onQueryChange = viewModel::updateSearchQuery,
                        onOpenDesktopApp = viewModel::openWindow,
                        onLaunchInstalledApp = viewModel::launchInstalledApp,
                    )
                }

                // Floating Control Panel (bottom right above system tray)
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.isControlPanelOpen,
                    enter = fadeIn() + slideInVertically { it / 6 },
                    exit = fadeOut() + slideOutVertically { it / 6 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 8.dp, bottom = 8.dp),
                ) {
                    CompactControlPanel(
                        telemetry = state.telemetry,
                        rotationLocked = state.rotationLocked,
                        forceSystemLandscape = state.forceSystemLandscape,
                        showFloatingOverlayBar = state.showFloatingOverlayBar,
                        onOpenWifiSettings = viewModel::openWifiSettings,
                        onOpenBluetoothSettings = viewModel::openBluetoothSettings,
                        onToggleRotationLock = viewModel::toggleRotationLock,
                        onToggleForceSystemLandscape = viewModel::toggleForceSystemLandscape,
                        onToggleFloatingBar = viewModel::toggleShowFloatingOverlayBar,
                        onVolumeChange = viewModel::setVolumeFraction,
                        onBrightnessChange = { viewModel.setBrightnessFraction(it) },
                        onOpenSettings = { viewModel.openWindow(DesktopAppType.SETTINGS) },
                        onOpenPermissions = { viewModel.openWindow(DesktopAppType.PERMISSIONS) },
                        onExitPcMode = viewModel::requestExitPcMode,
                    )
                }
            }

            // Bottom Windows 11 Taskbar
            DesktopTaskbar(
                compact = state.compactTaskbar,
                windows = state.windows,
                recentExternalApps = state.recentExternalApps,
                activeWindowId = state.activeWindowId,
                isStartOpen = state.isStartMenuOpen,
                isSearchOpen = state.isSearchOpen,
                isControlPanelOpen = state.isControlPanelOpen,
                telemetry = state.telemetry,
                onToggleStart = viewModel::toggleStartMenu,
                onToggleSearch = viewModel::toggleSearchOverlay,
                onTaskbarAppClick = viewModel::onTaskbarAppClicked,
                onLaunchExternalApp = viewModel::launchInstalledApp,
                onToggleControlPanel = viewModel::toggleControlPanel,
                onShowDesktop = viewModel::minimizeAllWindows,
            )
        }
    }

    // Explicit PC Mode OFF Confirmation Dialog
    if (state.isExitPcModeDialogOpen) {
        AlertDialog(
            onDismissRequest = viewModel::dismissExitPcModeDialog,
            containerColor = WinSurfaceElevated,
            title = {
                Text(
                    text = "Turn Off Windows 11 PC Mode?",
                    color = WinTextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                )
            },
            text = {
                Text(
                    text = "PC Mode বন্ধ করলে ফ্লোটিং উইন্ডোজ বার ও Landscape লক বন্ধ হয়ে ফোন আবার স্বাভাবিক Portrait Phone Mode-এ ফিরে যাবে।",
                    color = WinTextSecondary,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = BengaliFontFamily),
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.setPcMode(false) }) {
                    Text("Turn Off PC", color = WinDanger)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissExitPcModeDialog) {
                    Text("Keep PC ON", color = WinAccentCyan)
                }
            },
        )
    }
}

@Composable
private fun DesktopShortcutTile(
    label: String,
    onClick: () -> Unit,
    testTag: String,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(66.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp, horizontal = 3.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.shadow(6.dp, RoundedCornerShape(8.dp)),
        ) {
            icon()
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = WinTextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
