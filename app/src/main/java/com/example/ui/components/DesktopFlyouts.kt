package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DesktopAppType
import com.example.model.InstalledAppInfo
import com.example.model.SystemTelemetry
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.WinAccentBlue
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinAccentCyanSoft
import com.example.ui.theme.WinBorderStrong
import com.example.ui.theme.WinBorderSubtle
import com.example.ui.theme.WinDanger
import com.example.ui.theme.WinFlyoutSurface
import com.example.ui.theme.WinSurfaceCard
import com.example.ui.theme.WinTextMuted
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary

@Composable
fun CompactStartMenu(
    installedApps: List<InstalledAppInfo>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpenDesktopApp: (DesktopAppType) -> Unit,
    onLaunchInstalledApp: (InstalledAppInfo) -> Unit,
    onExitPcMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAllApps by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)

    val filteredApps = remember(installedApps, searchQuery) {
        if (searchQuery.isBlank()) installedApps
        else installedApps.filter { it.label.contains(searchQuery, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .width(360.dp)
            .heightIn(max = 310.dp)
            .shadow(20.dp, shape)
            .clip(shape)
            .background(WinFlyoutSurface)
            .border(0.9.dp, WinBorderStrong, shape)
            .padding(12.dp)
            .testTag("start_menu_flyout"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0x44000000))
                .border(0.7.dp, WinBorderSubtle, RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = WinAccentCyan, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text("Search apps, tools & settings…", style = MaterialTheme.typography.labelMedium, color = WinTextMuted)
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = {
                        onSearchQueryChange(it)
                        if (it.isNotBlank()) showAllApps = true
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.labelMedium.copy(color = WinTextPrimary),
                    cursorBrush = SolidColor(WinAccentCyan),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (showAllApps) "All Installed Apps (${filteredApps.size})" else "Pinned",
                style = MaterialTheme.typography.labelLarge,
                color = WinTextPrimary,
            )
            Surface(
                onClick = { showAllApps = !showAllApps },
                color = WinSurfaceCard,
                shape = RoundedCornerShape(6.dp),
            ) {
                Text(
                    text = if (showAllApps) "Back" else "All Apps >",
                    style = MaterialTheme.typography.labelSmall,
                    color = WinAccentCyan,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }

        if (!showAllApps) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .heightIn(max = 175.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(DesktopAppType.entries.filter { it.isDesktopIcon }) { app ->
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenDesktopApp(app) }
                            .padding(vertical = 6.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        DesktopAppBadge(type = app, size = 28.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = app.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = WinTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .heightIn(max = 175.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                items(filteredApps, key = { "${it.packageName}/${it.activityName}" }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onLaunchInstalledApp(app) }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (app.iconBitmap != null) {
                            Image(
                                bitmap = app.iconBitmap.asImageBitmap(),
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                            )
                        } else {
                            Icon(Icons.Rounded.Apps, contentDescription = null, tint = WinAccentCyan, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = WinTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = WinBorderSubtle)

        // Footer: Turn Off PC Mode button (triggers confirmation dialog)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Win11LogoMark(size = 14.dp)
                Spacer(Modifier.width(6.dp))
                Text("Win11 Phone Desktop", style = MaterialTheme.typography.labelSmall, color = WinTextSecondary)
            }
            Surface(
                onClick = onExitPcMode,
                color = WinDanger.copy(alpha = 0.16f),
                shape = RoundedCornerShape(7.dp),
                modifier = Modifier.testTag("start_exit_pc_mode"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, tint = WinDanger, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Turn Off PC", style = MaterialTheme.typography.labelSmall, color = WinDanger)
                }
            }
        }
    }
}

@Composable
fun CompactControlPanel(
    telemetry: SystemTelemetry,
    rotationLocked: Boolean,
    forceSystemLandscape: Boolean,
    showFloatingOverlayBar: Boolean,
    onOpenWifiSettings: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onToggleRotationLock: () -> Unit,
    onToggleForceSystemLandscape: () -> Unit,
    onToggleFloatingBar: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPermissions: () -> Unit,
    onExitPcMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .width(284.dp)
            .shadow(20.dp, shape)
            .clip(shape)
            .background(WinFlyoutSurface)
            .border(0.9.dp, WinBorderStrong, shape)
            .padding(10.dp)
            .testTag("control_panel_flyout"),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        // Quick toggle grid (3x2 compact tiles)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            QuickTile(
                modifier = Modifier.weight(1f),
                icon = if (telemetry.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                label = "Wi-Fi",
                active = telemetry.isWifiConnected,
                onClick = onOpenWifiSettings,
            )
            QuickTile(
                modifier = Modifier.weight(1f),
                icon = if (telemetry.isBluetoothEnabled) Icons.Rounded.Bluetooth else Icons.Rounded.BluetoothDisabled,
                label = "Bluetooth",
                active = telemetry.isBluetoothEnabled,
                onClick = onOpenBluetoothSettings,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            QuickTile(
                modifier = Modifier.weight(1f),
                icon = if (forceSystemLandscape) Icons.Rounded.ScreenLockRotation else Icons.Rounded.ScreenRotation,
                label = if (forceSystemLandscape) "Force Land" else "Free Rot.",
                active = forceSystemLandscape,
                onClick = onToggleForceSystemLandscape,
            )
            QuickTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Apps,
                label = if (showFloatingOverlayBar) "Float Bar" else "Bar OFF",
                active = showFloatingOverlayBar,
                onClick = onToggleFloatingBar,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            QuickTile(
                modifier = Modifier.weight(1f),
                icon = if (rotationLocked) Icons.Rounded.ScreenLockRotation else Icons.Rounded.ScreenRotation,
                label = if (rotationLocked) "Side Lock" else "Sensor",
                active = rotationLocked,
                onClick = onToggleRotationLock,
            )
            QuickTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.PowerSettingsNew,
                label = "Turn Off PC",
                active = false,
                onClick = onExitPcMode,
            )
        }

        // Volume Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = WinAccentCyan, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Slider(
                value = telemetry.volumePercent / 100f,
                onValueChange = onVolumeChange,
                modifier = Modifier
                    .weight(1f)
                    .height(26.dp),
                colors = SliderDefaults.colors(
                    thumbColor = WinAccentCyan,
                    activeTrackColor = WinAccentBlue,
                ),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "${telemetry.volumePercent}%",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = WinTextSecondary,
                modifier = Modifier.width(30.dp),
            )
        }

        // Brightness Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.BrightnessMedium, contentDescription = null, tint = WinAccentCyan, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Slider(
                value = telemetry.brightnessPercent / 100f,
                onValueChange = { onBrightnessChange(it) },
                enabled = telemetry.canWriteBrightness,
                modifier = Modifier
                    .weight(1f)
                    .height(26.dp),
                colors = SliderDefaults.colors(
                    thumbColor = WinAccentCyan,
                    activeTrackColor = WinAccentBlue,
                ),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "${telemetry.brightnessPercent}%",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = WinTextSecondary,
                modifier = Modifier.width(30.dp),
            )
        }
        if (!telemetry.canWriteBrightness) {
            Text(
                text = "Brightness needs Orientation/Write Settings permission",
                style = MaterialTheme.typography.labelSmall,
                color = WinTextMuted,
            )
        }

        HorizontalDivider(color = WinBorderSubtle)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Battery ${telemetry.batteryPercent}%",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = WinTextSecondary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    onClick = onOpenPermissions,
                    color = WinSurfaceCard,
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Icon(
                        Icons.Rounded.Shield,
                        contentDescription = "Permissions",
                        tint = WinAccentCyan,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(15.dp),
                    )
                }
                Surface(
                    onClick = onOpenSettings,
                    color = WinSurfaceCard,
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Icon(
                        Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = WinTextPrimary,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(15.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(9.dp)
    Surface(
        onClick = onClick,
        color = if (active) WinAccentBlue else WinSurfaceCard,
        shape = shape,
        modifier = modifier.border(0.6.dp, if (active) WinAccentCyan.copy(alpha = 0.5f) else WinBorderSubtle, shape),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.White else WinTextPrimary,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) Color.White else WinTextPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun CompactSearchFlyout(
    query: String,
    installedApps: List<InstalledAppInfo>,
    onQueryChange: (String) -> Unit,
    onOpenDesktopApp: (DesktopAppType) -> Unit,
    onLaunchInstalledApp: (InstalledAppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    val matchingDesktop = remember(query) {
        DesktopAppType.entries.filter {
            query.isBlank() || it.title.contains(query, ignoreCase = true) || it.titleBn.contains(query, ignoreCase = true)
        }
    }
    val matchingAndroid = remember(query, installedApps) {
        if (query.isBlank()) installedApps.take(6)
        else installedApps.filter { it.label.contains(query, ignoreCase = true) }.take(12)
    }

    Column(
        modifier = modifier
            .width(340.dp)
            .heightIn(max = 280.dp)
            .shadow(20.dp, shape)
            .clip(shape)
            .background(WinFlyoutSurface)
            .border(0.9.dp, WinBorderStrong, shape)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0x44000000))
                .border(0.7.dp, WinBorderSubtle, RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = WinAccentCyan, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text("Type to search desktop & apps…", style = MaterialTheme.typography.labelMedium, color = WinTextMuted)
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.labelMedium.copy(color = WinTextPrimary),
                    cursorBrush = SolidColor(WinAccentCyan),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 210.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (matchingDesktop.isNotEmpty()) {
                item {
                    Text("Desktop Tools", style = MaterialTheme.typography.labelSmall, color = WinTextSecondary, modifier = Modifier.padding(4.dp))
                }
                items(matchingDesktop) { tool ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(7.dp))
                            .clickable { onOpenDesktopApp(tool) }
                            .padding(horizontal = 6.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DesktopAppBadge(type = tool, size = 20.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(tool.title, style = MaterialTheme.typography.bodySmall, color = WinTextPrimary)
                    }
                }
            }
            if (matchingAndroid.isNotEmpty()) {
                item {
                    Text("Installed Apps", style = MaterialTheme.typography.labelSmall, color = WinTextSecondary, modifier = Modifier.padding(4.dp))
                }
                items(matchingAndroid, key = { "${it.packageName}/${it.activityName}" }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(7.dp))
                            .clickable { onLaunchInstalledApp(app) }
                            .padding(horizontal = 6.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (app.iconBitmap != null) {
                            Image(
                                bitmap = app.iconBitmap.asImageBitmap(),
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                            )
                        } else {
                            Icon(Icons.Rounded.Apps, contentDescription = null, tint = WinAccentCyan, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(app.label, style = MaterialTheme.typography.bodySmall, color = WinTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
